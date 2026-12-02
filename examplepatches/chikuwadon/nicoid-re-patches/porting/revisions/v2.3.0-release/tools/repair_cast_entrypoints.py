"""Surgical, versioned repair of the reviewed v2.3.0 Cast entrypoint DEX."""
from pathlib import Path
import re
import subprocess
import tempfile
from zipfile import ZipFile, ZIP_DEFLATED

SENDER = "com/sauzask/nicoid/NicoidChormecastSenderService.smali"
CALL = r"invoke-virtual \{[^\n]+\}, Lapp/nicoid/castmigration/NicoidCastServiceConnection;->send\(Ljava/lang/String;Ljava/lang/String;\)V"
BAD = re.compile(r"(?m)^([ \t]*" + CALL + r")[ \t]*\n(?:[ \t]*\n)*[ \t]*move-result-object v0[ \t]*\n(?:[ \t]*\n)*[ \t]*invoke-static \{v0\}, Le/e/a/CastDiagnostics;->sent\(Ljava/lang/Object;\)V[ \t]*$")
METHOD = re.compile(r"(?ms)^\.method [^\n]* e\(\)V\n.*?^\.end method")
VOID_RESULT = re.compile(r"(?m)^[ \t]*invoke-\S+ [^\n]+\)V[ \t]*\n(?:[ \t]*(?:\.[^\n]*|#[^\n]*)?\n)*[ \t]*move-result(?:-object|-wide)?\b")

def repair_text(source):
    matches = list(METHOD.finditer(source))
    if len(matches) != 1:
        raise ValueError("Expected one sender e()V")
    m = matches[0]
    fixed, count = BAD.subn(r"\1", m.group())
    if count != 1:
        raise ValueError("Expected exactly one stale Cast send result and diagnostic")
    result = source[:m.start()] + fixed + source[m.end():]
    if len(re.findall(CALL, result)) != 3:
        raise ValueError("Cast send inventory changed")
    if VOID_RESULT.search(result):
        raise ValueError("Remaining void invocation followed by move-result")
    return result

def repair_sdk(archive, cp):
    with tempfile.TemporaryDirectory() as tmp:
        work = Path(tmp)
        with ZipFile(archive) as z:
            if z.namelist() != ["entrypoints.dex", "sdk-1.dex", "sdk-2.dex", "sdk-3.dex"]:
                raise ValueError("Unexpected Cast archive inventory")
            if z.testzip() is not None:
                raise ValueError("Cast archive CRC failure")
            parts = {name: z.read(name) for name in z.namelist()}
        original = work / "entrypoints.dex"
        original.write_bytes(parts["entrypoints.dex"])
        smali = work / "smali"
        subprocess.run(["java", "-Xmx850m", "-cp", cp, "org.jf.baksmali.Main",
                        "disassemble", "-a", "28", "-o", str(smali), str(original)], check=True)
        target = smali / SENDER
        before = target.read_text()
        target.write_text(repair_text(before))
        for p in smali.rglob("*.smali"):
            if VOID_RESULT.search(p.read_text()):
                raise ValueError("Invalid void result: " + str(p))
        fixed = work / "fixed.dex"
        subprocess.run(["java", "-Xmx850m", "-cp", cp, "org.jf.smali.Main",
                        "assemble", "-a", "28", "-j", "1", "-o", str(fixed), str(smali)], check=True)
        # Disassemble the emitted DEX again; verify the actual instructions.
        check = work / "check"
        subprocess.run(["java", "-Xmx850m", "-cp", cp, "org.jf.baksmali.Main",
                        "disassemble", "-a", "28", "-o", str(check), str(fixed)], check=True)
        emitted = (check / SENDER).read_text()
        if VOID_RESULT.search(emitted) or len(re.findall(CALL, emitted)) != 3:
            raise ValueError("Emitted sender failed Cast result audit")
        parts["entrypoints.dex"] = fixed.read_bytes()
        with ZipFile(archive, "w", compression=ZIP_DEFLATED, compresslevel=9) as z:
            from zipfile import ZipInfo
            for name, data in parts.items():
                item = ZipInfo(name, (2026, 12, 2, 0, 0, 0))
                item.compress_type = ZIP_DEFLATED
                item.external_attr = 0o100644 << 16
                z.writestr(item, data, compresslevel=9)
        print("PASS Cast sender: removed stale result/diagnostic; retained three sends and all SDK DEX bytes")
