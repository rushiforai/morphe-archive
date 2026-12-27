"""Keep every pixel identical while avoiding repeated per-channel divisions for production blur radii."""
from pathlib import Path
import re
import sys


def edit(tree):
    path = tree/"e/e/a/PageGlass257.smali"
    text = path.read_text()
    sig = ".method static blur([I[IIII)V"
    prefix, rest = text.split(sig)
    method, tail = rest.split(".end method", 1)
    def once(old,new):
        nonlocal method
        if method.count(old)!=1:
            raise ValueError("unexpected input: "+old[:60])
        method=method.replace(old,new)
    once(".registers 24", ".registers 25")
    if "v19" in method: raise ValueError("unexpected use of scratch register")
    # W=2r+1 <=17. For s<=255W, error from ceil(2^17/W) < 255W/2^17 < 1/W;
    # the multiply never overflows signed int. This identity is true including exact multiples.
    head = "    move/from16 v0, p4\n\n    const/4 v1, 0x0\n\n    const/4 v2, 0x0"
    once(head, """    move/from16 v0, p4

    const/16 v19, 0x0
    if-ltz v0, :reciprocal_done
    const/16 v1, 0x8
    if-gt v0, v1, :reciprocal_done
    mul-int/lit8 v1, v0, 0x2
    const v19, 0x20000
    add-int v19, v19, v1
    add-int/lit8 v1, v1, 0x1
    div-int v19, v19, v1
    :reciprocal_done
    const/4 v1, 0x0

    const/4 v2, 0x0""")
    start=method.index("    div-int v17, v13, v9")
    end=method.index("    aput v17, v4, v16", start)
    block=method[start:end]
    pattern=r"    div-int (v1[78]), (v1[345]), v9"
    fast,n=re.subn(pattern,r"    mul-int \1, \2, v19\n    ushr-int/lit8 \1, \1, 0x11",block)
    if n!=3: raise ValueError("expected three RGB channels")
    method=(method[:start]+"    if-eqz v19, :generic_average\n"+fast+
            "    goto :write_average\n    :generic_average\n"+block+
            "    :write_average\n"+method[end:])
    path.write_text(prefix+sig+method+".end method"+tail)


if __name__=="__main__":
    edit(Path(sys.argv[1]))
