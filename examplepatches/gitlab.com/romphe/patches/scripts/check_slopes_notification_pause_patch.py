import argparse
import re
from pathlib import Path
from zipfile import ZipFile

RECORDING_SERVICE = "Lcom/consumedbycode/slopes/recording/RecordingService;"
REQUIRED_COMMANDS = ('"command_pause"', '"command_resume"', '"command_end"')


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


def normalized_instructions(body):
    # Ignore debug directives (.line, .local, ...) and label names (:cond_X, :goto_X)
    # so we can verify that only the 6-instruction Pause block was removed.
    result = []
    for raw in body.splitlines():
        line = raw.strip()
        if not line or line.startswith((".", ":")):
            continue
        result.append(re.sub(r"\s+", " ", line))
    return result


def find_notification_builder(original):
    found = []
    for descriptor, text in original.items():
        for header, body in methods(text):
            if header.endswith(")Landroid/app/Notification;") and all(
                cmd in body for cmd in REQUIRED_COMMANDS
            ):
                found.append((descriptor, header, body))
    assert len(found) == 1, f"Expected one notification builder, found {len(found)}: {[f[:2] for f in found]}"
    return found[0]


def main():
    parser = argparse.ArgumentParser(
        description="Verify the Slopes recording notification Pause action removal."
    )
    parser.add_argument("original", type=Path)
    parser.add_argument("patched", type=Path)
    parser.add_argument("apk", type=Path)
    arguments = parser.parse_args()

    original = classes(arguments.original)
    patched = classes(arguments.patched)
    assert original.keys() == patched.keys(), "Patched APK added or removed classes"

    descriptor, header, orig_body = find_notification_builder(original)
    pat_body = dict(methods(patched[descriptor])).get(header)
    assert pat_body is not None, f"Patched notification builder {descriptor}->{header} missing"

    assert '"command_pause"' not in pat_body, "command_pause still present in notification builder"
    for expected in ('"command_resume"', '"command_end"', '"android.requestPromotedOngoing"'):
        assert expected in pat_body, f"Expected {expected} missing from patched notification builder"

    orig_insns = normalized_instructions(orig_body)
    pat_insns = normalized_instructions(pat_body)
    pause_indices = [i for i, insn in enumerate(orig_insns) if '"command_pause"' in insn]
    assert len(pause_indices) == 1, f"Expected one command_pause instruction, found {pause_indices}"
    idx = pause_indices[0]
    expected_insns = orig_insns[:idx] + orig_insns[idx + 6 :]
    assert pat_insns == expected_insns, (
        "Notification builder changed outside the 6-instruction Pause action block"
    )

    assert RECORDING_SERVICE in patched, "RecordingService missing from patched smali"
    assert '"command_pause"' in patched[RECORDING_SERVICE], (
        "command_pause missing from RecordingService (in-app pause should remain intact)"
    )

    with ZipFile(arguments.apk) as archive:
        names = archive.namelist()
        assert not any(Path(name).name.startswith("libyrf") for name in names), (
            "Injected native helper found"
        )

    print(
        f"PASS: {descriptor}->{header} removed Pause action only; "
        f"Resume/End/Live Update and RecordingService intact; {len(original)} original classes retained"
    )


if __name__ == "__main__":
    main()
