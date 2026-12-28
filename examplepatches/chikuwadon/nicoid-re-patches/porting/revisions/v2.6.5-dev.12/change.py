"""Non-overlapping method changes are composed against the version-pinned dev.11 input."""
import queue_anchors, registration_anchors, indicator_anchors, draw_anchors
OWNED=set(queue_anchors.OWNED)|set(indicator_anchors.OWNED)|set(draw_anchors.OWNED)|{"LocalPlaylists","AccountLists","BulkVideoActions215","PatchVersion237"}

def apply(helpers):
    root=helpers/"e/e/a"
    queue_anchors.change(root)
    registration_anchors.apply(root)
    indicator_anchors.change(root)
    draw_anchors.change(root)
    v=root/"PatchVersion237.smali";s=v.read_text()
    # The actual dev.11 helper still reported dev.10, independently verified on the applied APK.
    old='const-string v0, "2.6.5-dev.10"'
    if s.count(old)!=1: raise ValueError("unexpected app display version")
    v.write_text(s.replace(old,'const-string v0, "2.6.5-dev.12"'))
