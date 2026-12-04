"""Strict entry hooks: never rewrite original seeking/control-flow instructions."""
import re
OWNER="Le/e/a/FlatUi191;"
SEEK="Le/e/a/Media3SeekPreview;"
ENTRIES={
    "attach(Landroid/widget/SeekBar;Landroid/widget/SeekBar$OnSeekBarChangeListener;Landroid/view/View;)V":(6,"p0 .. p0","hideSeek239(Landroid/view/View;)V"),
    "onStartTrackingTouch(Landroid/widget/SeekBar;)V":(5,"p1 .. p1","startSeek239(Landroid/widget/SeekBar;)V"),
    "onProgressChanged(Landroid/widget/SeekBar;IZ)V":(5,"p1 .. p3","progressSeek239(Landroid/widget/SeekBar;IZ)V"),
    "onStopTrackingTouch(Landroid/widget/SeekBar;)V":(8,"p1 .. p1","hideSeek239(Landroid/view/View;)V"),
    "onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z":(6,"p1 .. p2","touchSeek239(Landroid/view/View;Landroid/view/MotionEvent;)V"),
    "onViewDetachedFromWindow(Landroid/view/View;)V":(2,"p1 .. p1","hideSeek239(Landroid/view/View;)V"),
}
def entry(body,sig):
    registers,params,hook=ENTRIES[sig]
    marker=re.search(r"(?m)^    \.registers "+str(registers)+r"$",body)
    if marker is None or "->"+hook in body:raise ValueError("Unexpected seek callback ABI "+sig)
    # Insert before the first original instruction, after any method-level
    # debug/parameter annotation blocks. The current exact baseline has no
    # executable instruction before this insertion point.
    lines=body[marker.end():].splitlines(True)
    offset=marker.end()
    for line in lines:
        if re.match(r"^    [a-z][a-z0-9/-]*(?: |$)",line):break
        offset+=len(line)
    else:raise ValueError("No original instruction "+sig)
    return body[:offset]+"    invoke-static/range {"+params+"}, "+OWNER+"->"+hook+"\n\n"+body[offset:]
