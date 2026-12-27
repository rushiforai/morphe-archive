import argparse
import re
from pathlib import Path
from zipfile import ZipFile

SKU_STRINGS = {
    "monthly_1",
    "monthly_2",
    "monthly_3",
    "yearly_1",
    "yearly_2",
    "yearly_3",
}
DEBUG_DIRECTIVES = (
    ".line",
    ".local",
    ".param",
    ".prologue",
    ".end local",
    ".restart local",
)
PREFIX = (
    "new-instance v0, {subscription_type}",
    'const-string v1, "yearly_3"',
    "invoke-direct {{v0, v1}}, {subscription_type}-><init>(Ljava/lang/String;)V",
    "return-object v0",
)


def classes(directory):
    result = {}
    for dex in directory.glob("smali*"):
        for path in dex.rglob("*.smali"):
            text = path.read_text()
            match = re.search(r"(?m)^\.class (?:.* )?(L[^;]+;)$", text)
            assert match is not None, f"Missing class descriptor: {path}"
            descriptor = match.group(1)
            assert descriptor not in result, f"Duplicate class: {descriptor}"
            result[descriptor] = text
    assert result, f"No disassembled classes in {directory}"
    return result


def methods(text):
    found = re.findall(r"(?ms)^\.method (.*?)\n(.*?)^\.end method$", text)
    result = {}
    for header, body in found:
        lines = [
            line.strip()
            for line in body.splitlines()
            if line.strip() and not line.strip().startswith(DEBUG_DIRECTIVES)
        ]
        result[header] = lines
    return result


def resolver_candidates(original):
    candidates = []
    for descriptor, text in original.items():
        initializer = re.search(
            r"(?ms)^\.method static constructor <clinit>\(\)V\n(.*?)^\.end method$",
            text,
        )
        if initializer is None:
            continue
        strings = set(re.findall(r'const-string(?:/jumbo)? \w+, "([^"]+)"', initializer.group(1)))
        if not SKU_STRINGS.issubset(strings):
            continue
        for header, body in methods(text).items():
            match = re.fullmatch(
                r"public static \w+\(Ljava/util/List;Ljava/util/List;\)(L[^;]+;)",
                header,
            )
            if match is None:
                continue
            joined = "\n".join(body)
            constructors = re.findall(
                r"invoke-direct \{[^}]*\}, (L[^;]+;)-><init>\(Ljava/lang/String;\)V",
                joined,
            )
            has_sku_list = re.search(
                rf"sget-object \w+, {re.escape(descriptor)}->\w+:Ljava/util/List;",
                joined,
            )
            has_coupon_clock = "Lj$/time/LocalDate;->now()Lj$/time/LocalDate;" in joined
            if len(constructors) == 1 and has_sku_list and has_coupon_clock:
                candidates.append((descriptor, header, match.group(1), constructors[0], body))
    assert len(candidates) == 1, f"Expected one entitlement resolver, found {len(candidates)}"
    return candidates[0]


def class_skeleton(text):
    return re.sub(r"(?ms)^\.method .*?^\.end method$", "", text)


def main():
    parser = argparse.ArgumentParser(description="Verify the APKMirror entitlement resolver rewrite.")
    parser.add_argument("original", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("apk", type=Path)
    arguments = parser.parse_args()

    original = classes(arguments.original)
    patched = classes(arguments.patched)
    assert original.keys() == patched.keys(), "Patched APK added or removed classes"

    descriptor, header, return_type, subscription_type, original_body = resolver_candidates(original)
    subscription_class = original[subscription_type]
    assert f".implements {return_type}" in subscription_class, (
        "Resolved subscription class does not implement the entitlement interface"
    )

    prefix = [line.format(subscription_type=subscription_type) for line in PREFIX]
    expected = original_body.copy()
    register_index = 0 if expected[0].startswith((".locals ", ".registers ")) else None
    if register_index is None:
        expected = prefix + expected
    else:
        expected[register_index + 1:register_index + 1] = prefix

    for class_descriptor, original_text in original.items():
        patched_text = patched[class_descriptor]
        assert class_skeleton(original_text) == class_skeleton(patched_text), (
            f"Class declaration or fields changed: {class_descriptor}"
        )
        original_methods = methods(original_text)
        patched_methods = methods(patched_text)
        assert original_methods.keys() == patched_methods.keys(), (
            f"Method signatures changed: {class_descriptor}"
        )
        for method_header, original_method in original_methods.items():
            if class_descriptor == descriptor and method_header == header:
                assert patched_methods[method_header] == expected, (
                    "Entitlement resolver does not have the exact yearly_3 prefix "
                    "followed by its unchanged original body"
                )
            else:
                assert patched_methods[method_header] == original_method, (
                    f"Unexpected method change: {class_descriptor}->{method_header}"
                )

    with ZipFile(arguments.apk) as archive:
        assert not any(Path(name).name == "libyrf.so" for name in archive.namelist()), (
            "Injected native helper found"
        )
    print(
        f"PASS: {descriptor}->{header} returns {subscription_type}(yearly_3); "
        f"original resolver body and {len(original)} classes retained"
    )


if __name__ == "__main__":
    main()
