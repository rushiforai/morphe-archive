"""Exact changes against the verified dev.44 DEX, preserving all other instructions."""
import re
P="Le/e/a/Playback214;"
def constant(body,register):
    old="    const/4 "+register+", 0x5"
    if body.count(old)!=1:raise ValueError("Unexpected Auto operand "+register)
    return body.replace(old,"    const/4 "+register+", 0x6",1)
def configure(body):
    # Old reflective fallback shares the cap policy via the public helper.
    # Normalize the restored historical high mode 5 to legacy high alias 2.
    if ".registers 7" not in body or body.count("    const/4 v4, 0x2")!=1:
        raise ValueError("Legacy configure ABI changed")
    a="    const/4 v4, 0x2"
    return body.replace(a,"    const/4 v4, 0x5\n\n    if-ne p1, v4, :mode272\n\n    const/4 p1, 0x2\n\n    :mode272\n"+a,1)
def target_video(body):
    # v0 is the requested mode, v1 is overwritten with the cap constants.
    a="    const/4 v1, 0x4"
    if body.count(a)!=1 or body.count(P+"->choose(")!=1:raise ValueError("Target video ABI changed")
    return body.replace(a,"    const/4 v1, 0x5\n\n    if-ne v0, v1, :mode272\n\n    const/4 v0, 0x2\n\n    :mode272\n"+a,1)
def test():
    for reg in ("v4","v5","v0"):
        a="    const/4 "+reg+", 0x5\n"
        assert constant(a,reg)=="    const/4 "+reg+", 0x6\n"
        for bad in (a+a,""):
            try:constant(bad,reg)
            except ValueError:pass
            else:raise AssertionError("Changed ABI accepted")
    print("PASS exact Auto operands")
if __name__=="__main__":test()
