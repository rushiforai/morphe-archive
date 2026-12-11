"""Check actual APK bytecode; APK inputs stay local (pip install androguard)."""
import argparse
from zipfile import ZipFile

from androguard.core.dex import DEX, Operand
from loguru import logger

logger.remove()


def find_scan(path):
    matches = []
    with ZipFile(path) as archive:
        for name in archive.namelist():
            if not (name.startswith("classes") and name.endswith(".dex")):
                continue
            for method in DEX(archive.read(name)).get_encoded_methods():
                if method.get_name() != "call" or method.get_descriptor() != "()Ljava/lang/Object;":
                    continue
                instructions = list(method.get_instructions())
                if any("Landroid/view/Display;->getFlags()I" in i.get_output() for i in instructions):
                    matches.append(instructions)
    assert len(matches) == 1, f"Expected unique mirroring scan, found {len(matches)}"
    return matches[0]


def offsets(instructions):
    result, cursor = {}, 0
    for index, instruction in enumerate(instructions):
        result[cursor] = index
        cursor += instruction.get_length()
    return result


def branch_target(instructions, index):
    positions = offsets(instructions)
    source = next(position for position, item in positions.items() if item == index)
    displacement = [operand[1] for operand in instructions[index].get_operands()
                    if operand[0] == Operand.OFFSET]
    assert len(displacement) == 1
    return positions[source + 2 * displacement[0]]


def verify(original, patched):
    original_flag = next(i for i, ins in enumerate(original)
                         if "Landroid/view/Display;->getFlags()I" in ins.get_output())
    patched_flag = next(i for i, ins in enumerate(patched)
                        if "Landroid/view/Display;->getFlags()I" in ins.get_output())
    assert patched_flag == original_flag + 3
    guard = patched[patched_flag - 3:patched_flag]
    assert [i.get_name() for i in guard] == ["invoke-virtual/range", "move-result", "if-eqz"]
    assert "Landroid/view/Display;->getDisplayId()I" in guard[0].get_output()
    assert guard[0].get_operands()[0][1] == patched[patched_flag].get_operands()[0][1]
    assert guard[1].get_operands()[0][1] == patched[patched_flag + 1].get_operands()[0][1]
    assert guard[2].get_operands()[0][1] == guard[1].get_operands()[0][1]
    original_next = branch_target(original, original_flag + 3)
    patched_next = branch_target(patched, patched_flag - 1)
    assert original[original_next].get_name() == "add-int/lit8"
    assert patched_next == original_next + 3
    assert patched_next == branch_target(patched, patched_flag + 3)
    assert original[original_next].get_output() == patched[patched_next].get_output()
    # Insertion only: every existing opcode and non-branch operand remains unchanged.
    without_guard = patched[:patched_flag - 3] + patched[patched_flag:]
    assert len(original) == len(without_guard)
    for before, after in zip(original, without_guard):
        assert before.get_name() == after.get_name()
        def stable_operands(ins):
            return [(op[0], op[2:] if op[0] >= Operand.KIND else op[1:])
                    for op in ins.get_operands() if op[0] != Operand.OFFSET]
        assert stable_operands(before) == stable_operands(after), before.get_name()
    print("PASS: default-display guard uses existing registers and next-display branch; "
          "all existing instructions retained")


if __name__ == "__main__":
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("original")
    parser.add_argument("patched")
    args = parser.parse_args()
    verify(find_scan(args.original), find_scan(args.patched))
