#!/usr/bin/env python3
"""Narrow v2.3.2-dev.1 ambient readback pacing overlay. No comment code changes."""
import difflib
import re
from pathlib import Path

NAME = "Le/e/a/AmbientLight$Layer;"
METHOD = re.compile(r"(?ms)^\.method [^\n]*\n.*?^\.end method[ \t]*$")
CAPTURE = re.compile(r"(?m)^([ \t]*)invoke-virtual(/range)? (\{[^\n]+\}), Landroid/view/TextureView;->getBitmap\(Landroid/graphics/Bitmap;\)Landroid/graphics/Bitmap;[ \t]*$")
DELAY = re.compile(r"(?m)^([ \t]*)invoke-virtual(/range)? (\{[^\n]+\}), Landroid/os/Handler;->postDelayed\(Ljava/lang/Runnable;J\)Z[ \t]*$")
FIELD = ".field private static ambient232DelayMs:J\n\n"
HELPERS = """
# Measure synchronous readback on its existing UI thread. Preserve its return value.
# Slow captures back off quickly; healthy captures recover by 50 ms per sample.
.method private static ambient232Read(Landroid/view/TextureView;Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
    .locals 8
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v0
    invoke-virtual {p0, p1}, Landroid/view/TextureView;->getBitmap(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
    move-result-object v2
    invoke-static {}, Landroid/os/SystemClock;->uptimeMillis()J
    move-result-wide v3
    sub-long/2addr v3, v0
    const-wide/16 v5, 0x10
    cmp-long v7, v3, v5
    if-ltz v7, :ambient232_medium
    const-wide/16 v5, 0x3e8
    goto :ambient232_recover
    :ambient232_medium
    const-wide/16 v5, 0x8
    cmp-long v7, v3, v5
    if-ltz v7, :ambient232_light
    const-wide/16 v5, 0x1f4
    goto :ambient232_recover
    :ambient232_light
    const-wide/16 v5, 0x4
    cmp-long v7, v3, v5
    if-ltz v7, :ambient232_fast
    const-wide/16 v5, 0xfa
    goto :ambient232_recover
    :ambient232_fast
    const-wide/16 v5, 0x7d
    :ambient232_recover
    sget-wide v3, Le/e/a/AmbientLight$Layer;->ambient232DelayMs:J
    const-wide/16 v0, 0x32
    sub-long/2addr v3, v0
    cmp-long v7, v3, v5
    if-lez v7, :ambient232_save
    move-wide v5, v3
    :ambient232_save
    sput-wide v5, Le/e/a/AmbientLight$Layer;->ambient232DelayMs:J
    return-object v2
.end method

# Clamp only the next successful sample interval, never retry / cancellation delays.
# Retain a user's slower configured update interval.
.method private static ambient232Schedule(Landroid/os/Handler;Ljava/lang/Runnable;J)Z
    .locals 3
    sget-wide v0, Le/e/a/AmbientLight$Layer;->ambient232DelayMs:J
    cmp-long v2, p2, v0
    if-gez v2, :ambient232_original
    invoke-virtual {p0, p1, v0, v1}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    move-result v2
    return v2
    :ambient232_original
    invoke-virtual {p0, p1, p2, p3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    move-result v2
    return v2
.end method
"""


def require(condition, message):
    if not condition:
        raise ValueError(message)


def transform(source):
    require(re.search(r"(?m)^\.class [^\n]* " + re.escape(NAME) + r"$", source), "Unexpected ambient class")
    require("ambient232" not in source, "Already patched")
    methods = list(METHOD.finditer(source))
    run = [m for m in methods if m.group().splitlines()[0].endswith(" run()V")]
    publish = [m for m in methods if m.group().splitlines()[0].endswith(" publish()V")]
    require(len(run) == len(publish) == 1, "Expected one ambient run and publish")
    require(len(CAPTURE.findall(source)) == len(CAPTURE.findall(run[0].group())) == 1,
            "Unexpected synchronous TextureView capture inventory")
    # Retain original registers, including range form, and existing exception paths.
    changed_run = CAPTURE.sub(lambda m: m[1] + "invoke-static" + (m[2] or "") + " " + m[3] +
                             ", " + NAME + "->ambient232Read(Landroid/view/TextureView;Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;",
                             run[0].group())
    # Smali block ordering is not Java source ordering. Identify the retry
    # using its actual literal 350ms argument, not the first/last call.
    original_publish = publish[0].group()
    delays = list(DELAY.finditer(original_publish))
    require(len(delays) == 2, "Unexpected publish scheduling inventory:\n" + original_publish)
    retry = []
    for call in delays:
        regs = re.findall(r"[vp]\d+", call[3])
        if call[2]:
            require(len(regs) == 2 and regs[0][0] == regs[1][0]
                    and int(regs[1][1:]) - int(regs[0][1:]) == 3,
                    "Unexpected range for postDelayed: " + call[0])
            low = regs[0][0] + str(int(regs[0][1:]) + 2)
        else:
            require(len(regs) == 4, "Unexpected postDelayed register list: " + call[0])
            low = regs[2]
        # Read the most recent direct assignment to the low word. Recognize
        # literal wide constants and the int-to-long form of the same value.
        prefix = original_publish[:call.start()]
        writes = list(re.finditer(r"(?m)^\s*(?P<op>(?:const(?:-wide)?(?:/\w+)?|move(?:-wide)?(?:/\w+)?|move-result(?:-wide|-object)?|int-to-long|div-\S+|mul-\S+|add-\S+|sub-\S+|iget\S*|sget\S*|aget\S*))\s+" + re.escape(low) + r"(?=[,\s]|$)(?P<args>[^\n]*)$", prefix))
        if not writes:
            continue
        w = writes[-1]
        if w["op"].startswith("const-wide") and re.fullmatch(r",\s*(?:0x15e|350)(?:L)?\s*", w["args"]):
            retry.append(call)
        elif w["op"] == "int-to-long":
            operand = re.fullmatch(r",\s*([vp]\d+)\s*", w["args"])
            if operand:
                reg = operand[1]
                prev = list(re.finditer(r"(?m)^\s*(?P<op>const(?:/\w+)?|move\S*|aget\S*|iget\S*|sget\S*|div-\S+|add-\S+|sub-\S+|mul-\S+)\s+" + re.escape(reg) + r"(?=[,\s]|$)(?P<args>[^\n]*)$", prefix[:w.start()]))
                if prev and prev[-1]["op"].startswith("const") and re.fullmatch(r",\s*(?:0x15e|350)\s*", prev[-1]["args"]):
                    retry.append(call)
    require(len(retry) == 1, "Cannot identify unique literal 350ms retry:\n" + original_publish)
    last = next(call for call in delays if call is not retry[0])
    # A successful publication must still update its glow. Keep the actual
    # retry invocation untouched even when the compiler places it last.
    require("->invalidateSelf()V" in original_publish or re.search(r"(?m)^\s*div-(?:int|long)(?:/\S+)?\s", original_publish),
            "No successful publication marker:\n" + original_publish)
    call = last[1] + "invoke-static" + (last[2] or "") + " " + last[3] + ", " + NAME + "->ambient232Schedule(Landroid/os/Handler;Ljava/lang/Runnable;J)Z"
    changed_publish = original_publish[:last.start()] + call + original_publish[last.end():]
    changes = [(run[0], changed_run), (publish[0], changed_publish)]
    for old, new in sorted(changes, key=lambda x: x[0].start(), reverse=True):
        source = source[:old.start()] + new + source[old.end():]
    first = re.search(r"(?m)^\.method ", source)
    require(first is not None, "Missing methods")
    source = source[:first.start()] + FIELD + source[first.start():]
    return source.rstrip() + "\n" + HELPERS


def apply(root, report):
    path = root / "e/e/a/AmbientLight$Layer.smali"
    original = path.read_text(encoding="utf-8")
    updated = transform(original)
    path.write_text(updated, encoding="utf-8")
    report.write_text("".join(difflib.unified_diff(original.splitlines(True), updated.splitlines(True),
                     fromfile="v2.3.1/" + path.name, tofile="v2.3.2-dev.1/" + path.name)), encoding="utf-8")
    print("PASS ambient overlay: only Layer.run/publish call sites and two private pacing methods changed", flush=True)
