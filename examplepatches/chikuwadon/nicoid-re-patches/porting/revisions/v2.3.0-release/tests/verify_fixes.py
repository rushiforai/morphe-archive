from pathlib import Path
from re import split, search
import sys

before, after = (Path(x) / 'e/e/a' for x in sys.argv[1:3])

def method(path, name):
    text = path.read_text()
    found = search(r'(?m)^\.method [^\n]*\b' + name + r'\([^\n]*\n', text)
    if not found: raise ValueError(name)
    return text[found.end():text.index('.end method', found.end())]


def timestamp(path, now, at, live):
    # Execute only the integer/control-flow instructions of the rebuilt timestamp method.
    values = {'p2': now}
    fields = {'atMs': at, 'vposBase': 100, 'vpos': 45, 'program': 'program'}
    code = [line.strip() for line in method(path, 'commentTimestamp').splitlines() if line.strip()]
    labels = {line: i for i, line in enumerate(code) if line.startswith(':')}
    index = 0
    while index < len(code):
        line = code[index]
        index += 1
        if line.startswith((':', '.', '#')): continue
        op, *args = split(r'[ ,]+', line)
        if op == 'invoke-virtual' and line.endswith('->realtimeJikkyo()Z'): continue
        if op == 'move-result': values[args[0]] = int(live)
        elif op == 'if-eqz' and values[args[0]] == 0: index = labels[args[1]]
        elif op == 'if-lez' and values[args[0]] <= 0: index = labels[args[1]]
        elif op.startswith('if-'): continue
        elif op.startswith('iget-'): values[args[0]] = fields[args[-1].split('->')[-1].split(':')[0]]
        elif op.startswith('const-wide'): values[args[0]] = int(args[1],16)
        elif op == 'cmp-long': values[args[0]] = (values[args[1]] > values[args[2]]) - (values[args[1]] < values[args[2]])
        elif op == 'move-wide': values[args[0]] = values[args[1]]
        elif op == 'return-wide': return values[args[0]]
        elif op == 'mul-long/2addr': values[args[0]] *= values[args[1]]
        elif op == 'add-long/2addr': values[args[0]] += values[args[1]]
        else: raise ValueError(f'Unhandled instruction {line}')
    raise ValueError('Unterminated method')

service = 'NicoliveService.smali'
now = 300_000
for event in (now-20_000, now-15_001, now-15_000, now-1, now+150, now+151, 0):
    expected = min(event, now) if event else 100_450
    assert timestamp(before/service, now, event, True)==expected, event
    assert timestamp(after/service, now, event, True)==expected, event
    assert timestamp(after/service, now, event, False)==100_450, event
    assert timestamp(before/service, now, event, False)==100_450, event
base_tick=(before/'NicoliveService$2.smali').read_bytes()
candidate_tick=(after/'NicoliveService$2.smali').read_bytes()
assert base_tick==candidate_tick
assert (before/service).read_bytes()==(after/service).read_bytes()
assert b'0x3a98' in candidate_tick and b'0x96' in candidate_tick
assert '->duration()J' in method(after/service, 'toggleComments')
print('PASS old event rejected by 15 s filter, future events clamped, VPOS unchanged; two classes identical')
