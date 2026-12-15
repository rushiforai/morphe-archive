"""Packs the Kotlin classes (build-linux/kout), the resources and classes.dex into the .mpp. usage: pack_mpp.py out.mpp [version]"""
import os
import sys
import time
import zipfile

CRLF = chr(13) + chr(10)
out_path = sys.argv[1]
version = sys.argv[2] if len(sys.argv) > 2 else "1.1.0"
res = "patches/src/main/resources"
desc = "Hide sponsored listings, remove barcode scanning from search, hide home promos, dark mode, outside reviews, zero sugar tag and more for PC Express."


def fold(s):
    """Manifest lines are at most 72 bytes; longer ones continue on a line that starts with a space."""
    out, line, first = [], "", True
    for ch in s:
        if len(line.encode()) >= (69 if first else 68):
            out.append(line)
            line, first = " ", False
        line += ch
    out.append(line)
    return CRLF.join(out)


mf = ["Manifest-Version: 1.0", "Name: PC Express patches", fold("Description: " + desc), "Version: " + version, "Timestamp: %d" % int(time.time() * 1000),
      "Source: local", "Author: local", "Contact: local", "Website: local", "License: GPLv3", "Patcher-Version: 1.13.0"]
z = zipfile.ZipFile(out_path, "w", zipfile.ZIP_DEFLATED)
z.writestr("META-INF/MANIFEST.MF", CRLF.join(mf) + CRLF + CRLF)
for root, _, files in os.walk("build-linux/kout"):
    for f in sorted(files):
        p = os.path.join(root, f)
        z.write(p, os.path.relpath(p, "build-linux/kout").replace(os.sep, "/"))
for root, _, files in os.walk(res):
    for f in sorted(files):
        p = os.path.join(root, f)
        z.write(p, os.path.relpath(p, res).replace(os.sep, "/"))
z.write("build-linux/kdex/classes.dex", "classes.dex")
z.close()
