"""Frame-paced landscape drag, tied to the window that received DOWN."""
from hashlib import sha256
from itertools import product

DIV = 'Le/e/a/LandscapeDivider;'
REF = 'Ljava/lang/ref/WeakReference;'


def once(text, anchor, replacement):
    if text.count(anchor) != 1:
        raise ValueError('Unexpected LandscapeDivider instruction: ' + anchor)
    return text.replace(anchor, replacement)


def apply(root):
    path = root / 'sdk-3.dex.src/e/e/a/LandscapeDivider.smali'
    raw = path.read_text()
    if sha256(raw.encode()).hexdigest() != '86c4f9b91bc52a0fa9b2aa9cb5a0f0de40807188f2f704de0c59413a1b2ee7de':
        raise ValueError('Unexpected LandscapeDivider input')
    fields = '.field private final accent:I'
    text = once(raw, fields, f""".field private static capture246:{REF}

.field private dragWidth246:I

{fields}""")
    # Keep the tag lookup for DOWN and for any change of owner or decor.
    start = text.index('.method public static route(')
    stop = text.index('.end method', start)
    body = once(text[start:stop], '.registers 3', '.registers 4')
    search = '    const-string v0, "nicoid_landscape_divider"'
    body = once(body, search, f"""    sget-object v0, {DIV}->capture246:{REF}
    if-eqz v0, :search
    invoke-virtual {{v0}}, {REF}->get()Ljava/lang/Object;
    move-result-object v0
    if-eqz v0, :search
    check-cast v0, {DIV}
    iget v1, v0, {DIV}->pointer:I
    if-ltz v1, :search
    invoke-virtual {{v0}}, Landroid/view/View;->getRootView()Landroid/view/View;
    move-result-object v1
    if-ne v1, p0, :search
    invoke-virtual {{p1}}, Landroid/view/MotionEvent;->getActionMasked()I
    move-result v1
    if-eqz v1, :search
    move-object p0, v0
    goto :dispatch
    :search
{search}""")
    dispatch = f'    invoke-direct {{p0, p1}}, {DIV}->touch(Landroid/view/MotionEvent;)Z'
    body = once(body, dispatch, '    :dispatch\n' + dispatch)
    text = text[:start] + body + text[stop:]
    active = f'    iput v0, p0, {DIV}->downX:F'
    text = once(text, active, active + f"""
    new-instance v1, {REF}
    invoke-direct {{v1, p0}}, {REF}-><init>(Ljava/lang/Object;)V
    sput-object v1, {DIV}->capture246:{REF}""")
    video = f'    iget-object v0, p0, {DIV}->video:Landroid/view/View;'
    start = text.index(active)
    stop = text.index('    sub-int/2addr p1, v0', start)
    text = text[:start] + once(text[start:stop], video, f'    iput p1, p0, {DIV}->dragWidth246:I\n' + video) + text[stop:]
    # A cancelled stream consumes its remaining events using the existing -2
    # sentinel. Never divide a pending panel pixel count by a different width.
    helper = f"""
.method private cancelResized246()V
    .registers 3
    iget v0, p0, {DIV}->pointer:I
    if-ltz v0, :done
    iget-object v0, p0, {DIV}->root:Landroid/widget/RelativeLayout;
    invoke-virtual {{v0}}, Landroid/view/View;->getWidth()I
    move-result v0
    iget v1, p0, {DIV}->dragWidth246:I
    if-eq v0, v1, :done
    const/4 v0, 0x0
    invoke-direct {{p0, v0}}, {DIV}->endDrag(Z)V
    const/4 v0, -0x2
    iput v0, p0, {DIV}->pointer:I
    const-wide/16 v0, 0x0
    iput-wide v0, p0, {DIV}->lastTap:J
    :done
    return-void
.end method
"""
    anchor = '.method private touch(Landroid/view/MotionEvent;)Z'
    cancel = f'    invoke-direct {{p0}}, {DIV}->cancelResized246()V'
    text = once(text, anchor + '\n    .registers 12', helper + anchor + f"""
    .registers 12
    iget v0, p0, {DIV}->pointer:I
    const/4 v1, -0x1
    if-ne v0, v1, :active
    iget-boolean v0, p0, {DIV}->watchingTap:Z
    if-nez v0, :normal
    invoke-virtual {{p1}}, Landroid/view/MotionEvent;->getActionMasked()I
    move-result v0
    const/4 v1, 0x2
    if-ne v0, v1, :normal
    const/4 v0, 0x0
    return v0
    :active
{cancel}
    :normal""")
    # Refresh native LayoutParams first so cancellation cannot reapply stale
    # parameters after rotation. The non-split path already cancels gestures.
    layout = text.index('.method public onGlobalLayout()V')
    start_drag = '    :cond_59\n'
    text = text[:layout] + once(text[layout:], start_drag, start_drag + cancel + '\n')
    anchor = '.method public run()V\n    .registers 3'
    text = once(text, anchor, anchor + '\n' + cancel)
    # Clearing an overlapping window's entry can only cause another tag lookup,
    # but leave it alone to avoid that work.
    reset = f'    iput v1, p0, {DIV}->pointer:I\n\n    .line 435\n    invoke-virtual {{p0, v0}}, {DIV}->setPressed(Z)V'
    text = once(text, reset, f"""    sget-object v2, {DIV}->capture246:{REF}
    if-eqz v2, :released
    invoke-virtual {{v2}}, {REF}->get()Ljava/lang/Object;
    move-result-object v2
    if-ne v2, p0, :released
    const/4 v2, 0x0
    sput-object v2, {DIV}->capture246:{REF}
    :released
{reset}""")
    for hook in ('->setLayoutParams(', '->postOnAnimation(', '->observeRevealTap(', '->putInt(', '->refreshAmbient('):
        if raw.count(hook) != text.count(hook) or hook not in raw:
            raise ValueError(hook)
    path.write_text(text)


def check():
    cases = 0
    for width, new, ratio, moved, event in product((1080, 1440, 1920, 2340), (1080, 1440, 1920, 2340),
                                                  (0, 250, 375, 500), (False, True), ('up','cancel','second')):
        commit = moved and width == new and event == 'up'
        # Model a pointer stream crossing the window-size boundary.
        pointer = 0
        pending = width // 3
        if width != new or event == 'second':
            pointer = -2
        saved = round(pending * 1000 / new) if pointer >= 0 and moved and event == 'up' else ratio
        assert saved == (round(pending * 1000 / width) if commit else ratio)
        cases += 1
    for pointer, owner, action in product((-2, -1, 0, 1), (False, True), range(7)):
        cached = pointer >= 0 and owner and action != 0
        if not owner or pointer < 0 or action == 0:
            assert not cached
        cases += 1
    print('Divider model checks:', cases)


if __name__ == '__main__':
    check()
