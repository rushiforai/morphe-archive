"""Small transformations against the pinned runtime, with no new classes."""
import re
from draw import once


def apply(root):
    pkg = root / "helpers.mpe.src/e/e/a"

    # Only a PART tag can make the count nonzero. URI.getPath decodes escapes,
    # so percent-encoded playlists must go through the original blank detector.
    for name, token, target in [('Full', '#EXT-X-PART:', '86'), ('Blank', 'blank/', '93')]:
        file = pkg / f'Hls{name}SegmentPolicy.smali'
        anchor = f'    if-nez v1, :cond_{target}'
        check = f"""
    const-string v1, "{token}"
    invoke-virtual {{p0, v1}}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v1
"""
        if name == 'Blank':
            check += """    if-nez v1, :parse
    const/16 v1, 0x25
    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(I)I
    move-result v1
    if-ltz v1, :cond_93
    :parse
"""
        else:
            check += '    if-eqz v1, :cond_86\n'
        file.write_text(once(file.read_text(), anchor, anchor + check))

    # Match only adjacent literal calls, retaining the original register value.
    call = re.compile(r'(    const-string ([vp]\d+), "\[0-9\]\+"\n\n)'
                      r'    invoke-virtual \{([vp]\d+), \2\}, Ljava/lang/String;->matches\(Ljava/lang/String;\)Z')
    total = 0
    for file in sorted(pkg.glob('*.smali')):
        raw = file.read_text()
        updated, n = call.subn(r'\1    invoke-static {\3}, Le/e/a/VideoCountRules;->asciiDigits(Ljava/lang/String;)Z', raw)
        if n:
            file.write_text(updated)
            total += n
    if total != 27:
        raise ValueError(f'Unexpected numeric checks: {total}')
    with (pkg / 'VideoCountRules.smali').open('a') as out:
        out.write("""
.method public static asciiDigits(Ljava/lang/String;)Z
    .registers 4
    invoke-virtual {p0}, Ljava/lang/String;->length()I
    move-result v0
    if-eqz v0, :no
    :loop
    add-int/lit8 v0, v0, -0x1
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C
    move-result v1
    add-int/lit8 v1, v1, -0x30
    if-ltz v1, :no
    const/16 v2, 0xa
    if-ge v1, v2, :no
    if-nez v0, :loop
    const/4 v0, 0x1
    return v0
    :no
    const/4 v0, 0x0
    return v0
.end method
""")

    # Keep operation and exception class, never pass Throwable messages to logcat.
    diag = pkg / 'CrashDiagnostics.smali'
    signature = 'warnType(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V'
    with diag.open('a') as out:
        out.write(f"""
.method public static {signature}
    .registers 3
    if-eqz p2, :log
    invoke-virtual {{p2}}, Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object p2
    invoke-virtual {{p2}}, Ljava/lang/Class;->getName()Ljava/lang/String;
    move-result-object p2
    invoke-virtual {{p1, p2}}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;
    move-result-object p1
    :log
    invoke-static {{p0, p1}}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    return-void
.end method
""")
    for name, count in [('CacheComments', 1), ('AccountRemoval227', 2),
                        ('PopupNetwork212', 1), ('NicoliveService', 1)]:
        file = pkg / (name + '.smali')
        updated, n = re.subn(r'(    const-string ([pv]\d+), "[^"\n]+)"\n\n'
                             r'(    invoke-static \{[pv]\d+, \2, [pv]\d+\}, )'
                             r'Landroid/util/Log;->w\(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;\)I',
                             r'\1: "\n\n\3Le/e/a/CrashDiagnostics;->' + signature, file.read_text())
        if n != count:
            raise ValueError(name)
        file.write_text(updated)
    # NicoidModPatch inserts CacheSupport.failed immediately before this
    # printStackTrace call. Keep the exception as its first register and
    # land the cleanup loop's exit on the preceding move, before the hook.
    with diag.open('a') as out:
        out.write("""
.method public static printStackTrace(Ljava/lang/Throwable;)V
    .registers 2
    const-string v0, "nicoid-cache"
    invoke-static {p0}, Le/e/a/CrashDiagnostics;->trace(Ljava/lang/Throwable;)Ljava/lang/String;
    move-result-object p0
    invoke-static {v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I
    return-void
.end method
""")
    file = pkg / 'CacheHls.smali'
    file.write_text(once(file.read_text(), '    invoke-virtual {p0}, Ljava/lang/Exception;->printStackTrace()V',
                         """    move-object v0, p0
    invoke-static {v0}, Le/e/a/CrashDiagnostics;->printStackTrace(Ljava/lang/Throwable;)V"""))

    # Preserve API-gated Safe Browsing and existing WebView origin policy.
    file = pkg / 'Nicoad190.smali'
    anchor = '    invoke-virtual {v9, v5}, Landroid/webkit/WebSettings;->setAllowContentAccess(Z)V'
    file.write_text(once(file.read_text(), anchor, anchor + """
    invoke-virtual {v9, v5}, Landroid/webkit/WebSettings;->setAllowFileAccessFromFileURLs(Z)V
    invoke-virtual {v9, v5}, Landroid/webkit/WebSettings;->setAllowUniversalAccessFromFileURLs(Z)V"""))
