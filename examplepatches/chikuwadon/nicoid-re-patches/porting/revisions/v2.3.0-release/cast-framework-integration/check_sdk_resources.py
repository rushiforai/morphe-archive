"""Build a CAF resource payload by linking its dependencies at the installed IDs."""
from argparse import ArgumentParser
from collections import Counter
from pathlib import Path
import re
import subprocess
import struct
from zipfile import ZIP_DEFLATED, ZipFile

p = ArgumentParser()
p.add_argument("aapt2", type=lambda name: Path(name).resolve())
p.add_argument("patcher", type=Path)
p.add_argument("baseline", type=Path)
p.add_argument("donor", type=Path)
p.add_argument("stable_ids", type=Path)
p.add_argument("framework_aar", type=Path)
p.add_argument("output", type=Path)
a = p.parse_args()

def dump(apk):
    text = subprocess.check_output([a.aapt2, "dump", "resources", apk], text=True)
    blocks = re.split(r"(?m)(?:^    resource |^  type )", text)
    return {block.split()[1]: block.rstrip() for block in blocks if block.startswith("0x7f")}

old = dump(a.baseline)
donor = dump(a.donor)
assert len(old) == 2832
pinned = {name.split(":", 1)[1]: value for name, value in
          (line.split(" = ") for line in a.stable_ids.read_text().splitlines())}
assert pinned == {name: definition.split()[0] for name, definition in old.items()}

common = set(old) & set(donor)
for name in common:
    assert old[name].split()[0] == donor[name].split()[0], name
additions = set(donor) - set(old)
old_ids = {block.split()[0] for block in old.values()}
assert not any(donor[name].split()[0] in old_ids for name in additions)

files = sorted({path for name in additions
                for path in re.findall(r"\(file\) (res/\S+)", donor[name])})
a.output.mkdir(parents=True)
a.output = a.output.resolve()
ids_path = a.output / "new-ids.txt"
ids_path.write_text("".join(
    f"com.sauzask.nicoid.hls:{name} = {donor[name].split()[0]}\n" for name in sorted(additions)
))
for apk, name in [(a.baseline, "original"), (a.donor, "donor")]:
    with ZipFile(apk) as archive:
        (a.output / f"{name}.arsc").write_bytes(archive.read("resources.arsc"))
source = Path(__file__).with_name("MergeCastResourceTable.java")
subprocess.run(["java", "-m", "jdk.compiler/com.sun.tools.javac.Main",
                "-cp", a.patcher, "-d", a.output, source], check=True)
subprocess.run(["java", "-cp", f"{a.patcher}:{a.output}", "MergeCastResourceTable",
                a.output / "original.arsc", a.output / "donor.arsc", ids_path,
                a.output / "merged.arsc"], check=True)

# ARSCLib 1.3's table writer may omit the styled-offset array from the
# stringsStart calculation after merging styled donor entries.
table_path = a.output / "merged.arsc"
table = bytearray(table_path.read_bytes())
table_type, table_header, table_size = struct.unpack_from("<HHI", table)
assert table_type == 0x0002 and table_size == len(table)
pool = table_header
pool_type, pool_header, pool_size = struct.unpack_from("<HHI", table, pool)
assert pool_type == 0x0001 and pool_header == 28
strings, styles, flags, start, style_start = struct.unpack_from("<IIIII", table, pool + 8)
assert flags & 0x100
expected_start = pool_header + 4 * (strings + styles)
if start != expected_start:
    assert styles and start + styles * 4 == expected_start
    assert expected_start < style_start < pool_size
    offsets = struct.unpack_from(f"<{styles}I", table, pool + start)
    assert all(offset == 0xffffffff or offset < pool_size - style_start for offset in offsets)
    struct.pack_into("<I", table, pool + 20, expected_start)
    table_path.write_bytes(table)
    print(f"Reconciled global styled-string offset array ({styles} entries)")

target = a.output / "cast-resources-only.apk"
with ZipFile(a.baseline) as original, ZipFile(a.donor) as added, ZipFile(target, "x") as merged:
    original_names = set(original.namelist())
    assert not (set(files) & original_names)
    for item in original.infolist():
        data = ((a.output / "merged.arsc").read_bytes() if item.filename == "resources.arsc"
                else original.read(item))
        merged.writestr(item, data)
    for name in files:
        merged.writestr(name, added.read(name), ZIP_DEFLATED)

result = dump(target)
for name, definition in old.items():
    assert result[name] == definition, name
assert result.keys() == old.keys() | donor.keys()
for name in additions:
    assert result[name] == donor[name], name
with ZipFile(a.framework_aar) as framework:
    symbols = {f"{ty}/{name}" for kind, ty, name, _ in
               (row.split(maxsplit=3) for row in framework.read("R.txt").decode().splitlines())
               if kind == "int" and ty != "styleable"}
actual_symbols = {name.replace(".", "_") if name.startswith("style/") else name for name in result}
missing = symbols - actual_symbols
assert not missing, sorted(missing)
with ZipFile(a.baseline) as original, ZipFile(target) as merged:
    assert merged.testzip() is None
    assert all(original.read(name) == merged.read(name) for name in original.namelist()
               if name != "resources.arsc")
print(f"PASS {len(old)} prior resources unchanged, {len(additions)} new IDs, {len(files)} new files")
print(f"PASS {len(symbols)} Cast Framework scalar resource declarations present")
(a.output / "added-resource-files.txt").write_text("\n".join(files) + "\n")
