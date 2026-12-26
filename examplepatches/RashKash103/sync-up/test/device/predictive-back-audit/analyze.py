"""analyze.py <log> <complete|cancel>: judges one gesture's animation from the pbaudit lines."""
import re
import sys

path, mode = sys.argv[1], sys.argv[2]
lines = [l.split('pbaudit ', 1)[1].strip() for l in open(path) if 'pbaudit ' in l]
problems = []
starts = [i for i, l in enumerate(lines) if l.startswith('start')]
shown = [l for l in lines if l.startswith('shown')]
if not starts:
    print('NO-GESTURE-OF-OURS', '|', '; '.join(shown) or 'no window given a gesture')
    sys.exit(0)
if len(starts) > 1:
    problems.append(f'{len(starts)} starts')
start = lines[starts[-1]]
body = lines[starts[-1]:]
h = int(re.search(r' h=(\d+)', start).group(1)) if ' h=' in start else 1000


def frame(l):
    d = dict(re.findall(r'(\w+)=([-\w.]+)', l))
    return {k: (float(v) if re.match(r'^-?[\d.]+(E-?\d+)?$', v) else v) for k, v in d.items()}


marks = {}
frames = []
for l in body:
    if l.startswith('frame'):
        frames.append(frame(l))
    else:
        marks.setdefault(l.split()[0], len(frames))
drag = frames[:marks.get('invoked', marks.get('cancelled', len(frames)))]
after = frames[len(drag):]
if not drag:
    problems.append('no frames while dragging')


def delta(a, b):
    return {'s': b['sx'] - a['sx'], 'a': b['a'] - a['a'], 'y': (b['ty'] - a['ty']) / h,
            'x': (b['tx'] - a['tx']) / h, 'd': (b['dim'] - a['dim']) if a['dim'] >= 0 else 0}


def size(d):
    return max(abs(d['s']), abs(d['a']), abs(d['y']), abs(d['x']), abs(d['d']))


# moving frames only: drop the frames that repeat the last one
def moving(fs):
    out = []
    for f in fs:
        if not out or size(delta(out[-1], f)) > 1e-4:
            out.append(f)
    return out


dm = moving(drag)
am = moving(([drag[-1]] if drag else []) + after)
dragsteps = [size(delta(a, b)) for a, b in zip(dm, dm[1:])]
biggest_drag = max(dragsteps, default=0.0)
steps = [delta(a, b) for a, b in zip(am, am[1:])]
if steps:
    first = size(steps[0])
    nxt = max((size(s) for s in steps[1:4]), default=0)
    if first > 0.05 and first > 1.6 * max(nxt, biggest_drag):
        problems.append(f'jump at release {first:.3f} (next {nxt:.3f}, drag {biggest_drag:.3f})')
for key in ('s', 'a', 'y', 'x', 'd'):
    signs = [1 if s[key] > 1e-4 else -1 if s[key] < -1e-4 else 0 for s in steps]
    signs = [x for x in signs if x]
    flips = sum(1 for a, b in zip(signs, signs[1:]) if a != b)
    if flips:
        problems.append(f'{key} turns back {flips}x after release')
if mode == 'complete':
    if 'invoked' not in marks:
        problems.append('never invoked')
    last = after[-1] if after else (drag[-1] if drag else None)
    if last and last['shown'] == 'true' and last['attached'] == 'true' and last['a'] > 0.02 \
            and abs(last['ty']) < h * 0.9:
        problems.append(f'still on screen at the end (a={last["a"]:.2f} ty={last["ty"]:.0f})')
    if 'putBack' in marks:
        problems.append('put back after completing')
else:
    if 'cancelled' not in marks:
        problems.append('never cancelled')
    end = after[-1] if after else None
    if end is None or abs(end['sx'] - 1) > 1e-3 or abs(end['a'] - 1) > 1e-3 or abs(end['ty']) > 0.5:
        problems.append(f'not back where it was: {end}')
    if drag and end and drag[0]['dim'] >= 0 and abs(end['dim'] - drag[0]['dim']) > 1e-3:
        problems.append(f'dim {end["dim"]} not back to {drag[0]["dim"]}')
kind = re.search(r'kind=(\d)', start).group(1)
names = {'0': 'sheet', '1': 'top sheet', '2': 'dropdown', '3': 'dialog', '4': 'popup'}
view = re.search(r'view=(\S+)', start).group(1)
desc = f'{names[kind]} {view} drag={len(drag)} after={len(after)} maxdrag={biggest_drag:.3f}'
print('OK' if not problems else 'PROBLEM', '|', desc, '|', '; '.join(problems))
