import argparse
import re
from pathlib import Path
from zipfile import ZipFile

STATUS_NAMES = ("Free", "Lifetime", "Subscription")


def classes(directory):
    result = {}
    for dex in directory.glob("smali*"):
        for path in dex.rglob("*.smali"):
            text = path.read_text()
            descriptor = re.search(r"(?m)^\.class (?:.* )?(L[^;]+;)$", text).group(1)
            assert descriptor not in result, f"Duplicate class: {descriptor}"
            result[descriptor] = text
    assert result, f"No disassembled classes in {directory}"
    return result


def methods(text):
    found = re.findall(r"(?ms)^\.method (.*?)\n(.*?)^\.end method$", text)
    # Debug directives (.line, .local, ...) can be placed differently by the
    # patcher's smali writer without changing behavior; ignore them.
    return [
        (header, "\n".join(line for line in body.splitlines() if not line.strip().startswith((".line", ".local", ".param", ".prologue", ".end local", ".restart local"))))
        for header, body in found
    ]


def sget_fields(body):
    return re.findall(r"sget-object [^\n]+, (L[^;]+;)->(\w+):(L[^;]+;)", body)


def mapper_4130(descriptor, text):
    if ".implements Lkotlin/jvm/functions/Function1;" not in text:
        return None
    for header, body in methods(text):
        if header != "public final invoke(Ljava/lang/Object;)Ljava/lang/Object;":
            continue
        fields = [f for f in sget_fields(body) if f[1] in STATUS_NAMES]
        if len(fields) == 3 and {f[1] for f in fields} == set(STATUS_NAMES):
            enum_type = fields[0][0]
            if all(f[0] == f[2] == enum_type for f in fields):
                return header, body, enum_type
    return None


def mapper_4200(descriptor, text):
    for header, body in methods(text):
        match = re.match(r"public final \w+\((L[^;]+;)(L[^;]+;)\)(L[^;]+;)$", header)
        if match is None or match.group(2) != match.group(3):
            continue
        return_type = match.group(3)
        fields = [f for f in sget_fields(body) if f[0] == return_type and f[2] == return_type]
        if len(fields) == 3 and len({f[1] for f in fields}) == 3:
            return header, body, return_type
    return None


def status_fields(enum_text, enum_type):
    clinit = re.search(r"(?ms)^\.method static constructor <clinit>\(\)V\n(.*?)^\.end method$", enum_text)
    assert clinit is not None, "Pro-status enum has no static initializer"
    result = {}
    pending = None
    for line in clinit.group(1).splitlines():
        string = re.search(r'const-string \w+, "(\w+)"', line)
        if string:
            pending = string.group(1) if string.group(1) in STATUS_NAMES else None
            continue
        field = re.search(r"sput-object \w+, (L[^;]+;)->(\w+):(L[^;]+;)", line)
        if pending is not None and field and field.group(1) == field.group(3) == enum_type:
            result.setdefault(pending, field.group(2))
            pending = None
    assert set(result) == set(STATUS_NAMES), f"Could not resolve Pro-status enum fields: {result}"
    return result


def find_mapper(original):
    candidates = []
    for descriptor, text in original.items():
        found = mapper_4130(descriptor, text) or mapper_4200(descriptor, text)
        if found is not None:
            candidates.append((descriptor,) + found)
    assert len(candidates) == 1, f"Expected one original mapper, found {len(candidates)}"
    return candidates[0]


def main():
    parser = argparse.ArgumentParser(description="Verify the Bergfex premium mapper rewrite.")
    parser.add_argument("original", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("apk", type=Path)
    arguments = parser.parse_args()
    original = classes(arguments.original)
    patched = classes(arguments.patched)
    assert original.keys() == patched.keys(), "Patched APK added or removed classes"
    descriptor, header, body, enum_type = find_mapper(original)
    fields = status_fields(original[enum_type], enum_type)
    patched_method = dict((h, b) for h, b in methods(patched[descriptor])).get(header)
    assert patched_method is not None, "Patched mapper signature changed"
    expected = body
    for status in ("Free", "Lifetime"):
        expected = expected.replace(
            f"{enum_type}->{fields[status]}:{enum_type}",
            f"{enum_type}->{fields['Subscription']}:{enum_type}",
        )
    assert patched_method == expected, "Mapper changed outside the two intended status loads"
    assert original[enum_type] == patched[enum_type], "Pro enum changed"
    with ZipFile(arguments.apk) as archive:
        assert not any(Path(name).name == "libyrf.so" for name in archive.namelist()), "Injected native helper found"
    print(f"PASS: {descriptor} maps Free/Lifetime to Subscription; other branches unchanged; {len(original)} original classes retained; no libyrf.so")


if __name__ == "__main__":
    main()
