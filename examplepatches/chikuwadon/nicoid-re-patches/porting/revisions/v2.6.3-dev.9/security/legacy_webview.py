"""Existing stock h WebView class: keep full field declaration and replace onCreateView only."""
from pathlib import Path
import sys
p=Path(sys.argv[1])/'e/e/a/h.smali'
assert not p.exists()
s=(Path(__file__).resolve().parent/'legacy-h-base.smali.inc').read_text()
def once(a,b):
 global s
 assert s.count(a)==1,(a,s.count(a))
 s=s.replace(a,b)
once("    iput-object p1, p0, Le/e/a/h;->Z:Landroid/webkit/WebView;",
     "    iput-object p1, p0, Le/e/a/h;->Z:Landroid/webkit/WebView;\n\n    invoke-static {p1}, Le/e/a/WebViewSecurityPolicy;->apply(Landroid/webkit/WebView;)V")
once("    iget-object p2, p0, Le/e/a/h;->a0:Ljava/lang/String;\n\n    invoke-virtual {p1, p2}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V",
     "    iget-object p2, p0, Le/e/a/h;->a0:Ljava/lang/String;\n\n    invoke-static {p2}, Le/e/a/LegacyRelay9;->browserLink(Ljava/lang/String;)Z\n\n    move-result p3\n\n    if-nez p3, :secure_url\n\n    const-string p2, \"about:blank\"\n\n    :secure_url\n    invoke-virtual {p1, p2}, Landroid/webkit/WebView;->loadUrl(Ljava/lang/String;)V")
p.write_text(s)
