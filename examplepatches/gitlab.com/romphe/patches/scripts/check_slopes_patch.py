import argparse
import re
from pathlib import Path
from zipfile import ZipFile

INJECTED_EXPIRATION = (
    "invoke-static { }, Ljava/time/Instant;->now()Ljava/time/Instant;",
    "move-result-object v0",
    "const-wide/32 v1, 0x77359400",
    "invoke-virtual { v0, v1, v2 }, Ljava/time/Instant;->plusSeconds(J)Ljava/time/Instant;",
    "move-result-object v0",
    "return-object v0",
)
INJECTED_TRUE = ("const/4 v0, 0x1", "return v0")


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
    return re.findall(r"(?ms)^\.method (.*?)\n(.*?)^\.end method$", text)


def ordered(lines, needles):
    index = 0
    for line in lines:
        if index < len(needles) and needles[index] in line:
            index += 1
    return index == len(needles)


def instant_call(name):
    return f"Ljava/time/Instant;->{name}"


def find_gates(original):
    expiration, active, any_pass = [], [], []
    for descriptor, text in original.items():
        for header, body in methods(text):
            lines = [line.strip() for line in body.splitlines()]
            if header.endswith("()Ljava/time/Instant;") and ordered(
                lines,
                (
                    instant_call("now"),
                    instant_call("plusSeconds"),
                    "Lcom/consumedbycode/slopes/data/AccountPurchases;",
                ),
            ):
                expiration.append((descriptor, header))
            elif header.endswith("()Z") and ordered(
                lines, (instant_call("now"), instant_call("isAfter"))
            ):
                active.append((descriptor, header))
            elif header.endswith("()Z") and ordered(
                lines,
                (
                    "iget-object",
                    "Lcom/consumedbycode/slopes/vo/UnusedPass;",
                ),
            ) and "Lcom/consumedbycode/slopes/data/AccountPurchases;" in body:
                any_pass.append((descriptor, header))
    assert len(expiration) == 1, f"Expected one expiration getter, found {expiration}"
    assert len(active) == 1, f"Expected one active-pass gate, found {active}"
    assert len(any_pass) == 1, f"Expected one has-any-pass gate, found {any_pass}"
    return expiration[0], active[0], any_pass[0]


def patched_body(patched, descriptor, header):
    return dict(methods(patched[descriptor])).get(header)


def main():
    parser = argparse.ArgumentParser(description="Verify the Slopes premium gate rewrite.")
    parser.add_argument("original", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("apk", type=Path)
    arguments = parser.parse_args()
    original = classes(arguments.original)
    patched = classes(arguments.patched)
    assert original.keys() == patched.keys(), "Patched APK added or removed classes"
    expiration, active, any_pass = find_gates(original)

    def instructions_of(body):
        return [
            line.strip().replace(" ", "")
            for line in body.splitlines()
            if line.strip() and not line.strip().startswith(".")
        ]

    body = patched_body(patched, expiration[0], expiration[1])
    assert body is not None, "Patched expiration getter missing"
    stripped = instructions_of(body)
    expected = [line.replace(" ", "") for line in INJECTED_EXPIRATION]
    assert stripped[: len(expected)] == expected, (
        "Expiration getter does not start with the injected far-future instant"
    )

    for descriptor, header in (active, any_pass):
        body = patched_body(patched, descriptor, header)
        assert body is not None, f"Patched gate {header} missing"
        stripped = instructions_of(body)
        expected = [line.replace(" ", "") for line in INJECTED_TRUE]
        assert stripped[: len(expected)] == expected, (
            f"Gate {header} does not start with the injected true return"
        )

    with ZipFile(arguments.apk) as archive:
        names = archive.namelist()
        assert not any(Path(name).name.startswith("libyrf") for name in names), "Injected native helper found"
    print(
        f"PASS: {expiration[0]} returns a far-future instant; {active[1]} and "
        f"{any_pass[1]} return true; {len(original)} original classes retained"
    )


if __name__ == "__main__":
    main()
