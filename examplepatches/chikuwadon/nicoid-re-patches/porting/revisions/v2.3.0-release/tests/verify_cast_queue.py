"""Run the emitted queue-selection branch with modeled Android and data dependencies."""
from pathlib import Path
import re
import sys


owner = "Lcom/sauzask/nicoid/NicoidChormecastSenderService;"
method_paths = list(Path(sys.argv[1]).glob("*/com/sauzask/nicoid/NicoidChormecastSenderService.smali"))
assert len(method_paths) == 1
text = method_paths[0].read_text()
body = re.search(r"(?ms)^\.method public final a\(Z\)Z\n(.*?)^\.end method", text)[1]
assert "http://www.nicovideo.jp/watch/" not in body
assert "https://www.nicovideo.jp/watch/" in body
assert f"{owner}->a(Z)Z" not in body
instructions = []
labels = {}
for line in body.splitlines():
    line = line.strip()
    if line.startswith(":"):
        labels[line] = len(instructions)
    elif line and not line.startswith((".", "#")):
        instructions.append(line)

start_load = instructions.index('const-string v4, "videourl"') - 3
assert instructions[start_load] == "invoke-virtual {v3, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;"
assert instructions[start_load - 1] == "const/4 v0, 0x1"


def run(items, current, direction, enabled=True):
    values = {"p0": None, "p1": direction}
    fields = {"F": items, "G": enabled, "H": current, "TRUE": True}
    checks = 0
    pc = 0
    result = None
    max_steps = (len(items or []) + 1) * 25
    for _ in range(max_steps):
        if pc == start_load:
            return values["v2"], checks
        instruction = instructions[pc]
        pc += 1
        op, operands = instruction.split(" ", maxsplit=1)
        args = operands.split(", ")
        if op.startswith("sget"):
            values[args[0]] = fields[args[1].split("->")[1].split(":")[0]]
        elif op.startswith("const/"):
            values[args[0]] = int(args[1], 0)
        elif op.startswith("move-result"):
            values[args[0]] = result
        elif op in ("move", "move-object"):
            values[args[0]] = values[args[1]]
        elif op == "add-int/lit8":
            values[args[0]] = values[args[1]] + int(args[2], 0)
        elif op == "if-lt":
            if values[args[0]] < values[args[1]]:
                pc = labels[args[2]]
        elif op.startswith("if-"):
            value = values[args[0]]
            condition = {
                "if-lez": lambda: value <= 0,
                "if-ltz": lambda: value < 0,
                "if-gez": lambda: value >= 0,
                "if-eqz": lambda: value is None or value == 0,
                "if-nez": lambda: value is not None and value != 0,
            }[op]
            if condition():
                pc = labels[args[1]]
        elif op == "goto":
            pc = labels[args[0]]
        elif op == "check-cast":
            pass
        elif op == "iget-object":
            assert args[2] == "Le/e/a/x1;->j:Ljava/lang/Boolean;"
            values[args[0]] = values[args[1]][0]
        elif op == "invoke-virtual":
            register_list, target = operands.split("}, ")
            registers = register_list.strip("{}").split(", ")
            receiver = values[registers[0]]
            if target == "Ljava/util/ArrayList;->size()I":
                result = len(receiver)
            elif target == "Ljava/util/ArrayList;->get(I)Ljava/lang/Object;":
                index = values[registers[1]]
                assert 0 <= index < len(receiver)
                result = receiver[index]
                checks += 1
            elif target == "Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z":
                result = receiver is values[registers[1]]
            else:
                raise AssertionError(instruction)
        elif op == "return":
            assert values[args[0]] == 0
            return None, checks
        else:
            raise AssertionError(instruction)
    raise AssertionError("Cast queue did not terminate")


cases = [
    (None, 0, True, True, (None, 0)),
    ([], 0, True, True, (None, 0)),
    ([(False,)], 0, True, False, (None, 0)),
    ([(True,)] * 128, 0, True, True, (None, 128)),
    ([(True,)] * 128, 0, False, True, (None, 128)),
    ([(False,), (True,), (False,)], 0, True, True, (2, 2)),
    ([(False,), (True,), (False,)], 2, False, True, (0, 2)),
    ([(False,), (True,), (False,)], 2, True, True, (0, 1)),
    ([(False,), (True,), (False,)], 0, False, True, (2, 1)),
    ([(False,), None, (None,)], 0, True, True, (2, 2)),
    ([(False,), (False,)], -123, True, True, (0, 1)),
    ([(False,), (False,)], 123, False, True, (1, 1)),
]
for items, current, direction, enabled, expected in cases:
    assert run(items, current, direction, enabled) == expected
print(f"PASS {len(cases)} Cast queue cases through the emitted selection branch")
