"""Coalesced, main-thread wake for live overlays. Keep the original periodic worker."""
from hashlib import sha256
from pathlib import Path


def once(text, a, b):
    if text.count(a) != 1:
        raise ValueError('Unexpected live implementation: ' + a)
    return text.replace(a, b)


def apply(root):
    folder = root / 'helpers.mpe.src/e/e/a'
    service, pulse, listener = [folder / ('NicoliveService' + suffix + '.smali')
                                 for suffix in ('', '$2', '$5')]
    for path, digest in [(pulse, '4b4b2f058d0d8b295ffbb68621bd9729efb1f4c587797ed97a208b0bed021b42'),
                         (listener, '42a6ddcb8e5cfb15c370a6c1d9dbc18bd26875dbf41d098f3cb18917afd0eeed')]:
        if sha256(path.read_bytes()).hexdigest() != digest:
            raise ValueError(path.name)
    field = '.field final tick:Ljava/lang/Runnable;'
    s = once(service.read_text(), field, field + """
.field final commentWake:Ljava/lang/Runnable;
.field volatile wakePosted:Z
.field historyDirty:Z""")
    init = '    iput-object v0, p0, Le/e/a/NicoliveService;->tick:Ljava/lang/Runnable;'
    s = once(s, init, init + """
    new-instance v0, Le/e/a/NicoliveService$2;
    invoke-direct {v0, p0}, Le/e/a/NicoliveService$2;-><init>(Le/e/a/NicoliveService;)V
    iput-object v0, p0, Le/e/a/NicoliveService;->commentWake:Ljava/lang/Runnable;""")
    reset = '    iput-wide v2, p0, Le/e/a/NicoliveService;->deliveredCount:J'
    s = once(s, reset, reset + """
    iput-boolean v1, p0, Le/e/a/NicoliveService;->historyDirty:Z""")
    # Called by the producer while holding incoming, only on empty -> nonempty.
    # Main clears the volatile marker before draining. No payload is captured.
    s += """
.method requestCommentWake()V
    .registers 5
    iget-boolean v0, p0, Le/e/a/NicoliveService;->wakePosted:Z
    if-nez v0, :done
    const/4 v0, 0x1
    iput-boolean v0, p0, Le/e/a/NicoliveService;->wakePosted:Z
    iget-object v0, p0, Le/e/a/NicoliveService;->main:Landroid/os/Handler;
    iget-object v1, p0, Le/e/a/NicoliveService;->commentWake:Ljava/lang/Runnable;
    const-wide/16 v2, 0x20
    invoke-virtual {v0, v1, v2, v3}, Landroid/os/Handler;->postDelayed(Ljava/lang/Runnable;J)Z
    move-result v0
    if-nez v0, :done
    iput-boolean v0, p0, Le/e/a/NicoliveService;->wakePosted:Z
    :done
    return-void
.end method
"""
    add = '    invoke-virtual {v1, p1}, Ljava/util/ArrayDeque;->addLast(Ljava/lang/Object;)V'
    l = once(listener.read_text(), add, add + """
    invoke-virtual {v1}, Ljava/util/ArrayDeque;->size()I
    move-result v2
    const/4 v1, 0x1
    if-ne v2, v1, :goto_32
    iget-object v1, p0, Le/e/a/NicoliveService$5;->this$0:Le/e/a/NicoliveService;
    invoke-virtual {v1}, Le/e/a/NicoliveService;->requestCommentWake()V""")
    gate = '    :cond_7\n    iget-object v0, p0, Le/e/a/NicoliveService$2;->this$0:Le/e/a/NicoliveService;'
    r = once(pulse.read_text(), gate, gate + """
    iget-object v1, v0, Le/e/a/NicoliveService;->tick:Ljava/lang/Runnable;
    if-eq v1, p0, :regular
    const/4 v1, 0x0
    iput-boolean v1, v0, Le/e/a/NicoliveService;->wakePosted:Z
    iget-object v1, v0, Le/e/a/NicoliveService;->frame:Le/e/a/NicolivePlayerFrame;
    if-eqz v1, :skip
    iget-boolean v1, v0, Le/e/a/NicoliveService;->commentVisible:Z
    if-eqz v1, :skip
    iget-boolean v1, v0, Le/e/a/NicoliveService;->audioOnly:Z
    if-nez v1, :skip
    invoke-virtual {v0}, Le/e/a/NicoliveService;->commentPlaying()Z
    move-result v1
    if-nez v1, :regular
    :skip
    return-void
    :regular""")
    # The additional drain never promotes an already-full queue into overflow.
    # Holding incoming excludes concurrent additions during the size test.
    r = once(r, '    :cond_12\n    :try_start_12', """    :try_start_12
    iget-object v3, p0, Le/e/a/NicoliveService$2;->this$0:Le/e/a/NicoliveService;
    iget-object v4, v3, Le/e/a/NicoliveService;->tick:Ljava/lang/Runnable;
    if-eq v4, p0, :cond_12
    invoke-virtual {v2}, Ljava/util/ArrayDeque;->size()I
    move-result v4
    if-eqz v4, :skip_locked
    iget-object v3, v3, Le/e/a/NicoliveService;->scheduled:Ljava/util/PriorityQueue;
    invoke-virtual {v3}, Ljava/util/PriorityQueue;->size()I
    move-result v3
    add-int/2addr v3, v4
    const/16 v4, 0x7d0
    if-gt v3, v4, :skip_locked
    :cond_12""")
    r = once(r, '    :cond_fd', """    :skip_locked
    monitor-exit v2
    return-void

    :cond_fd""")
    r = once(r, '    :cond_b6\n    if-eqz v2, :cond_bd', """    :cond_b6
    iget-object v0, p0, Le/e/a/NicoliveService$2;->this$0:Le/e/a/NicoliveService;
    iget-object v1, v0, Le/e/a/NicoliveService;->tick:Ljava/lang/Runnable;
    if-eq v1, p0, :full_tick
    if-eqz v2, :wake_done
    iput-boolean v2, v0, Le/e/a/NicoliveService;->historyDirty:Z
    :wake_done
    return-void
    :full_tick
    iget-boolean v1, v0, Le/e/a/NicoliveService;->historyDirty:Z
    iput-boolean v3, v0, Le/e/a/NicoliveService;->historyDirty:Z
    or-int/2addr v2, v1
    if-eqz v2, :cond_bd""")
    for path, text in [(service,s), (listener,l), (pulse,r)]:
        path.write_text(text)


def check():
    waits = [min(250-t,32) for t in range(250)]
    assert max(waits)==32 and sum(waits)==7504
    # Independent scheduler model. Keep one wake across an intervening tick.
    pending, scheduled, shown, notifications = [], [], [], []
    posted = dirty = False
    posts = 0

    def receive(timestamp, serial=1):
        nonlocal posted, posts
        if serial != 1:
            return
        pending.append(timestamp)
        if len(pending) == 1 and not posted:
            posted = True
            posts += 1

    def drain(now, fast, visible=True, playing=True):
        nonlocal posted, dirty
        if fast:
            assert posted
            posted = False
            if not (playing and visible and pending) or len(pending)+len(scheduled)>2000:
                return
        scheduled.extend(pending)
        pending.clear()
        scheduled.sort()
        while playing and scheduled and scheduled[0] <= now + 150:
            stamp = scheduled.pop(0)
            if stamp >= now-15000:
                shown.append(stamp)
                dirty = True
        if not fast and dirty:
            notifications.append(len(shown))
            dirty = False

    receive(99, serial=0)
    assert posts == 0
    for t in [-15001,-15000,151,150]+[0]*1000:
        receive(t)
    assert posts == 1
    drain(0, True)
    assert shown == [-15000]+[0]*1000+[150] and scheduled==[151] and not notifications
    receive(400)
    drain(250, False)
    receive(410)
    assert notifications == [1004] and posts == 2
    drain(260, True)
    drain(500, False)
    drain(750, False)
    assert notifications == [1004,1005]
    receive(800)
    drain(832, True, playing=False)
    assert pending == [800]
    drain(1000, False)
    receive(1100)
    drain(1132, True, visible=False)
    assert pending == [1100]
    drain(1250, False)
    scheduled.extend([9999]*2000)
    receive(1500)
    drain(1532, True)
    assert pending == [1500] and len(scheduled)==2000
    print('Live model: 250 phases, mean wait for immediate arrivals 125.5 -> 30.016 ms')


if __name__ == '__main__':
    check()
