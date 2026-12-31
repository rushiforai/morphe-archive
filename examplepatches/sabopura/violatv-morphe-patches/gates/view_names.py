"""Gate V1: every view a feature hides by its resource name is in Twitch.

Features that hide Twitch's views by their resource names do it through the extension's NamedViews: a name Twitch
drops makes that part hide nothing, with no error anywhere. This reads those names from the extension's sources (each
`new NamedViews(...)`: string literals, `new String[] {...}` of string literals, and String or String[] constants of
the same file or, as `Other.NAME`, of another one; comments and the text of strings are not read) and the ids each
Twitch APKM in a folder has (its resources.arsc). It fails when a name is missing from a version ViolaTV supports (the
versions Core.kt's supportedTwitch declares), when a supported version has no APKM, or when a NamedViews is given
something it can't read: anything else in its arguments or in an array, no names at all, or a NamedViews made by a
static method (which would hand on names this can't see). Other versions are reported, not judged.

usage: python -I gates/view_names.py <extension-sources-dir> <apks-dir> <Core.kt>
"""
import io
import pathlib
import re
import struct
import sys
import zipfile

sys.path.insert(0, str(pathlib.Path(__file__).resolve().parent))
from retry import strip  # noqa: E402  (comments and string literals blanked, offsets kept)

MADE = re.compile(r"(?<![\w.])new\s+NamedViews\s*\(")
FACTORY = re.compile(r"(?<![\w.])NamedViews\s*\.\s*([A-Za-z_]\w*)\s*\(")
LITERAL = re.compile(r'\s*"((?:[^"\\]|\\.)*)"')
ARRAY = re.compile(r"\s*new\s+String\s*\[\s*\]\s*\{")
WORD = re.compile(r"\s*([A-Za-z_][\w.]*)")
COMMA = re.compile(r"\s*,")
END = re.compile(r"\s*$")
CONSTANT = r'String(\[\])?\s+{}\s*=\s*(?:new\s+String\s*\[\s*\]\s*)?(\{{[^}}]*\}}|"(?:[^"\\]|\\.)*")'
SUPPORTED = re.compile(r"val\s+supportedTwitch\s*=\s*listOf\((.*?)^\)", re.S | re.M)


class Unreadable(Exception):
    """A NamedViews is given something this gate can't read as names."""


def _arguments(kept, blanked, at):
    """The text of [kept] between the parenthesis before [at] and the one that closes it ([blanked] finds it, so a
    parenthesis in a string doesn't count)."""
    depth = 1
    for end in range(at, len(blanked)):
        if blanked[end] == "(":
            depth += 1
        elif blanked[end] == ")":
            depth -= 1
            if depth == 0:
                return kept[at:end]
    raise Unreadable("a NamedViews call that never closes")


def _literals(text, what):
    """The string literals of an array's [text]: nothing else, and at least one."""
    listed, at = [], 0
    while not END.match(text, at):
        found = LITERAL.match(text, at)
        if not found:
            raise Unreadable(f"can't read {text[at:].strip()!r} in the array of {what}")
        listed.append(found.group(1))
        at = found.end()
        comma = COMMA.match(text, at)
        if comma:
            at = comma.end()
        elif not END.match(text, at):
            raise Unreadable(f"can't read {text[at:].strip()!r} in the array of {what}")
    if not listed:
        raise Unreadable(f"the array of {what} has no names")
    return listed


def _text(path):
    """[path]'s source with its comments blanked."""
    return strip(path.read_text(encoding="utf-8"))[0]


def _constant(files, path, name):
    """The names a String or String[] constant [name] holds, looked for in [path] (or, for Other.NAME, Other.java)."""
    owner, _, field = name.rpartition(".")
    if owner:
        found = files.get(owner.rsplit(".", 1)[-1] + ".java")
        if found is None:
            raise Unreadable(f"{name}: no {owner}.java in the extension")
        path = found
    else:
        field = name
    match = re.search(CONSTANT.format(re.escape(field)), _text(path))
    if not match:
        raise Unreadable(f"{name}: not a String or String[] constant of {path.name}")
    value = match.group(2)
    return _literals(value[1:-1], f"{name} in {path.name}") if value.startswith("{") else [LITERAL.match(value).group(1)]


def _read(files, path, arguments):
    """The names in the arguments of one NamedViews call: each a literal, an array of literals or a constant."""
    listed, at = [], 0
    what = f"{path.name}: NamedViews({' '.join(arguments.split())})"
    while True:
        literal, array, word = LITERAL.match(arguments, at), ARRAY.match(arguments, at), WORD.match(arguments, at)
        if literal:
            listed.append(literal.group(1))
            at = literal.end()
        elif array:
            close = arguments.find("}", array.end())
            if close < 0:
                raise Unreadable(f"an array that never closes in {what}")
            listed += _literals(arguments[array.end():close], what)
            at = close + 1
        elif word and not array:
            listed += _constant(files, path, word.group(1))
            at = word.end()
        else:
            raise Unreadable(f"can't read {arguments[at:].strip()!r} in {what}")
        comma = COMMA.match(arguments, at)
        if comma:
            at = comma.end()
        elif END.match(arguments, at):
            break
        else:
            raise Unreadable(f"can't read {arguments[at:].strip()!r} in {what}")
    return listed


def names(sources):
    """{name: [files]} of the names the extension's NamedViews hide. Raises Unreadable for what it can't read."""
    paths = sorted(pathlib.Path(sources).rglob("*.java"))
    files = {path.name: path for path in paths}
    found = {}
    for path in paths:
        if path.name == "NamedViews.java":
            continue  # its own constructors hand on what they are given
        kept, blanked = strip(path.read_text(encoding="utf-8"))
        factory = FACTORY.search(blanked)
        if factory:
            raise Unreadable(f"{path.name}: a NamedViews made by NamedViews.{factory.group(1)}(...), which this gate can't read")
        for made in MADE.finditer(blanked):
            arguments = _arguments(kept, blanked, made.end())
            if not arguments.strip():
                # React Native names its views through a keyed tag, not through individual Android ids.
                tagged = re.compile(r"\s*\.\s*testIds\s*\(").match(blanked, made.end() + len(arguments) + 1)
                if not tagged:
                    raise Unreadable(f"{path.name}: a NamedViews with no names")
                tags = _literals(_arguments(kept, blanked, tagged.end()), path.name)
                if not all(tags):
                    raise Unreadable(f"{path.name}: an empty React Native test id")
                found.setdefault("react_test_id", []).append(path.name)
                continue
            for name in _read(files, path, arguments):
                found.setdefault(name, []).append(path.name)
    return found


def supported(core):
    """The Twitch versions Core.kt's supportedTwitch declares, newest first."""
    if not pathlib.Path(core).is_file():
        return []
    block = SUPPORTED.search(pathlib.Path(core).read_text(encoding="utf-8"))
    declared = re.findall(r'TwitchVersion\(\s*"(\d+\.\d+\.\d+)"', block.group(1)) if block else []
    return [tuple(int(part) for part in version.split(".")) for version in declared]


def _pool(data, at):
    """The strings of the string pool chunk at [at]."""
    _, header, _, count, _, flags, start, _ = struct.unpack_from("<HHIIIIII", data, at)
    utf8 = flags & 0x100
    strings = []
    for i in range(count):
        offset = at + start + struct.unpack_from("<I", data, at + header + 4 * i)[0]
        if utf8:
            offset += 2 if data[offset] & 0x80 else 1  # its length in characters
            length = data[offset]
            if length & 0x80:
                length = ((length & 0x7F) << 8) | data[offset + 1]
                offset += 1
            offset += 1
            strings.append(data[offset:offset + length].decode("utf-8", "replace"))
        else:
            length = struct.unpack_from("<H", data, offset)[0]
            if length & 0x8000:
                length = ((length & 0x7FFF) << 16) | struct.unpack_from("<H", data, offset + 2)[0]
                offset += 2
            offset += 2
            strings.append(data[offset:offset + 2 * length].decode("utf-16-le", "replace"))
    return strings


def ids(arsc):
    """The names of every id resource in a resources.arsc."""
    found = set()
    _, header, _ = struct.unpack_from("<HHI", arsc, 0)
    at = header
    while at < len(arsc):
        kind, header, size = struct.unpack_from("<HHI", arsc, at)
        if kind == 0x0200:  # a package
            type_strings, _, key_strings = struct.unpack_from("<III", arsc, at + 268)
            types = _pool(arsc, at + type_strings)
            keys = _pool(arsc, at + key_strings)
            inner = at + header
            while inner < at + size:
                chunk, chunk_header, chunk_size = struct.unpack_from("<HHI", arsc, inner)
                if chunk == 0x0201 and types[arsc[inner + 8] - 1] == "id":
                    found.update(keys[key] for key in _entry_keys(arsc, inner, chunk_header))
                inner += chunk_size
        at += size
    return found


def _entry_keys(arsc, at, header):
    """The key indexes of the entries of the type chunk at [at]."""
    flags = arsc[at + 9]
    count, start = struct.unpack_from("<II", arsc, at + 12)
    offsets = []
    for i in range(count):
        if flags & 0x01:  # sparse: (index, offset / 4) pairs
            offsets.append(struct.unpack_from("<HH", arsc, at + header + 4 * i)[1] * 4)
        elif flags & 0x02:  # 16-bit offsets / 4
            offset = struct.unpack_from("<H", arsc, at + header + 2 * i)[0]
            offsets.append(None if offset == 0xFFFF else offset * 4)
        else:
            offset = struct.unpack_from("<I", arsc, at + header + 4 * i)[0]
            offsets.append(None if offset == 0xFFFFFFFF else offset)
    for offset in offsets:
        if offset is None:
            continue
        entry = at + start + offset
        first, entry_flags = struct.unpack_from("<HH", arsc, entry)
        yield first if entry_flags & 0x0008 else struct.unpack_from("<I", arsc, entry + 4)[0]


def version_of(name):
    found = re.search(r"(\d+)\.(\d+)\.(\d+)", name)
    return tuple(int(part) for part in found.groups()) if found else None


def apk_ids(apkm):
    """The id names of an APKM's base.apk (or of an APK)."""
    with zipfile.ZipFile(apkm) as outer:
        if "resources.arsc" in outer.namelist():
            return ids(outer.read("resources.arsc"))
        with zipfile.ZipFile(io.BytesIO(outer.read("base.apk"))) as base:
            return ids(base.read("resources.arsc"))


def main(argv):
    if len(argv) != 3:
        print(__doc__)
        return 2
    try:
        wanted = names(argv[0])
    except Unreadable as error:
        print(f"V1 FAIL: {error}")
        return 1
    declared = supported(argv[2])
    apkms = sorted(((version_of(p.name), p) for p in pathlib.Path(argv[1]).glob("twitch-*.apkm") if version_of(p.name)), reverse=True)
    if not wanted or not apkms or not declared:
        print("V1: nothing to check (no names, no APKMs or no supported versions)")
        return 2
    failed = False
    for version in declared:
        if not any(found == version for found, _ in apkms):
            failed = True
            print(f"V1 {'.'.join(map(str, version))}: supported, but there is no APKM of it")
    for version, path in apkms:
        missing = sorted(set(wanted) - apk_ids(path))
        judged = version in declared
        failed |= judged and bool(missing)
        label = ".".join(map(str, version))
        detail = ", ".join(f"{name} ({'/'.join(wanted[name])})" for name in missing) or "all present"
        print(f"V1 {label}{'' if judged else ' (reported only)'}: {detail}")
    print(f"V1 {len(wanted)} names checked in {len(apkms)} versions: {'FAIL' if failed else 'PASS'}")
    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main(sys.argv[1:]))
