"""Edit three established clock types; keep the generic reflective provider ABI."""
from pathlib import Path
import re, sys
ROOT = Path(sys.argv[1]) / "e/e/a"
CC = 'Le/e/a/CommentClock;'
RULE = 'Le/e/a/CommentClockRules;'
STATE = 'Le/e/a/CommentClock$State;'
N = 'Le/e/a/n0;'
V = 'Lcom/devbrackets/android/exomedia/ui/widget/VideoView;'
FIELD = 'Ljava/lang/reflect/Field;'
METHOD = 'Ljava/lang/reflect/Method;'
OBJ = 'Ljava/lang/Object;'

def replace(s, a, b, n=1):
    if s.count(a) != n:
        raise ValueError(f'Unexpected anchor ({s.count(a)} not {n}): {a}')
    return s.replace(a, b)

def write(name, edit):
    path = ROOT / (name + '.smali')
    s = path.read_text()
    changed = edit(s)
    if s == changed:
        raise ValueError(f'No changes for {name}')
    path.write_text(changed)

def rules(s):
    # Existing reset destination also handles seek/rate/timestamp anomalies. Keep the
    # current synchronized call's prior flag until that call updates its other state.
    s = replace(s, '.field private anchor:J', '.field private wasPlaying264:Z\n\n.field private anchor:J')
    m = re.search(r'(?m)^    if-eqz p3, (:cond_[0-9a-f]+)$', s)
    if not m: raise ValueError('Missing playing gate')
    s = replace(s, m[0], m[0]+'\n\n    iget-boolean v10, v1, '+RULE+'->wasPlaying264:Z\n    if-eqz v10, '+m[1])
    end = '    iput v0, v1, '+RULE+'->speed:F'
    return replace(s, end, end+'\n    move/from16 v4, p3\n    iput-boolean v4, v1, '+RULE+'->wasPlaying264:Z')

def state(s):
    # Restrict specialization to the exact stock n0 runtime type. The original
    # path still supports foreign/derived providers and declared-member lookup.
    anchor = re.search(r'(?m)^    if-nez p1, :cond_[0-9a-f]+$', s)
    if not anchor: raise ValueError('Missing rate gate')
    direct = f"""    if-eqz p1, :fallback264
    invoke-virtual {{p1}}, {OBJ}->getClass()Ljava/lang/Class;
    move-result-object v0
    const-class v1, {N}
    if-ne v0, v1, :fallback264
    check-cast p1, {N}
    iget-object p1, p1, {N}->a:{V}
    if-eqz p1, :native264
    invoke-virtual {{p1}}, {V}->getPlaybackSpeed()F
    move-result v0
    return v0
    :native264
    iget v0, p0, {STATE}->speed:F
    return v0
    :fallback264
"""
    return replace(s, anchor[0], direct + anchor[0])

def clock(s):
    # Read the stock renderer's public provider field without reflection; keep
    # reflective selection for all unknown/derived renderers (shadowing safe).
    field_get = rf'invoke-virtual \{{(v[12]), p0\}}, {FIELD}->get\(Ljava/lang/Object;\)Ljava/lang/Object;'
    s,n = re.subn(field_get,lambda m:f'invoke-static {{p0, {m[1]}}}, {CC}->provider264({OBJ}{FIELD}){OBJ}',s)
    if n != 4: raise ValueError('Unexpected provider access count: '+str(n))
    first = f'    sget-object v3, {CC}->NO_ARGS:[Ljava/lang/Object;'
    last = '    move-result-wide v3'
    p = re.compile(rf'{re.escape(first)}\s+invoke-virtual \{{v2, p0, v3\}}, {re.escape(METHOD)}->invoke\(Ljava/lang/Object;\[Ljava/lang/Object;\)Ljava/lang/Object;\s+move-result-object v2\s+check-cast v2, Ljava/lang/Number;\s+invoke-virtual \{{v2\}}, Ljava/lang/Number;->longValue\(\)J\s+{re.escape(last.strip())}')
    s,n = p.subn(f'    invoke-static {{p0, v2}}, {CC}->raw264({OBJ}{METHOD})J\n\n'+last,s)
    if n != 2: raise ValueError('Unexpected raw access count: '+str(n))
    return s+f"""
.method private static provider264({OBJ}{FIELD}){OBJ}
    .registers 4
    invoke-virtual {{p0}}, {OBJ}->getClass()Ljava/lang/Class;
    move-result-object v0
    const-class v1, Le/e/a/u;
    if-ne v0, v1, :surface264
    check-cast p0, Le/e/a/u;
    iget-object v0, p0, Le/e/a/u;->D:{N}
    return-object v0
    :surface264
    const-class v1, Le/e/a/t;
    if-ne v0, v1, :foreign264
    check-cast p0, Le/e/a/t;
    iget-object v0, p0, Le/e/a/t;->E:{N}
    return-object v0
    :foreign264
    invoke-virtual {{p1, p0}}, {FIELD}->get({OBJ}){OBJ}
    move-result-object v0
    return-object v0
.end method

.method private static raw264({OBJ}{METHOD})J
    .registers 4
    invoke-virtual {{p0}}, {OBJ}->getClass()Ljava/lang/Class;
    move-result-object v0
    const-class v1, {N}
    if-ne v0, v1, :other264
    check-cast p0, {N}
    invoke-virtual {{p0}}, {N}->a()I
    move-result v0
    int-to-long v0, v0
    return-wide v0
    :other264
    sget-object v0, {CC}->NO_ARGS:[Ljava/lang/Object;
    invoke-virtual {{p1, p0, v0}}, {METHOD}->invoke({OBJ}[Ljava/lang/Object;){OBJ}
    move-result-object v0
    check-cast v0, Ljava/lang/Number;
    invoke-virtual {{v0}}, Ljava/lang/Number;->longValue()J
    move-result-wide v0
    return-wide v0
.end method
"""

write('CommentClockRules', rules)
write('CommentClock$State', state)
write('CommentClock', clock)
