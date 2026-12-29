"""Guarded follow-up of the accepted 2.6.7-dev.1 effective definitions."""
from pathlib import Path
import re

def once(text,a,b):
    if text.count(a)!=1:raise ValueError('unexpected source: '+repr(a[:120]))
    return text.replace(a,b)

def inside(text,sig,change):
    hits=re.findall(r'^\.method (?:[^\n]* )?'+re.escape(sig)+r'\n[\s\S]*?^\.end method',text,re.M)
    if len(hits)!=1:raise ValueError('unexpected method: '+sig)
    return once(text,hits[0],change(hits[0]))

def motion(text):
    return text+'''
.method public static relativePositionPrecise(Ljava/lang/Object;)D
    .registers 3
    invoke-static {p0}, Le/e/a/CommentMotion;->state(Ljava/lang/Object;)Le/e/a/CommentMotionRules;
    move-result-object p0
    invoke-virtual {p0}, Le/e/a/CommentMotionRules;->relativePositionPrecise()D
    move-result-wide v0
    return-wide v0
.end method

.method static configuredFps(Landroid/content/SharedPreferences;)I
    .registers 4
    :try_start_cfg
    const-string v0, "comment_fps"
    const-string v1, "60"
    invoke-interface {p0, v0, v1}, Landroid/content/SharedPreferences;->getString(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    move-result-object v0
    const-string v1, "0"
    invoke-virtual {v1, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z
    move-result v1
    if-eqz v1, :cfg_numeric
    const/4 v0, 0x0
    return v0
    :cfg_numeric
    invoke-static {v0}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I
    move-result v0
    const/16 v1, 0x78
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I
    move-result v0
    const/4 v1, 0x1
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I
    move-result v0
    return v0
    :try_end_cfg
    .catch Ljava/lang/Exception; {:try_start_cfg .. :try_end_cfg} :cfg_invalid
    :cfg_invalid
    move-exception v0
    const/16 v0, 0x3c
    return v0
.end method

.method public static surfaceFps(Ljava/lang/Object;)I
    .registers 7
    :try_start_selection
    check-cast p0,Landroid/view/View;
    invoke-virtual {p0},Landroid/view/View;->getContext()Landroid/content/Context;
    move-result-object v0
    invoke-static {v0},Landroid/preference/PreferenceManager;->getDefaultSharedPreferences(Landroid/content/Context;)Landroid/content/SharedPreferences;
    move-result-object v1
    invoke-static {v1},Le/e/a/CommentMotion;->configuredFps(Landroid/content/SharedPreferences;)I
    move-result v2
    invoke-virtual {v0},Ljava/lang/Object;->getClass()Ljava/lang/Class;
    move-result-object v3
    invoke-virtual {v3},Ljava/lang/Class;->getName()Ljava/lang/String;
    move-result-object v3
    const-string v4,"ChormecastSenderService"
    invoke-virtual {v3,v4},Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z
    move-result v3
    if-eqz v3,:selection_done
    const-string v3,"comment_cast_min"
    const/4 v4,1
    invoke-interface {v1,v3,v4},Landroid/content/SharedPreferences;->getBoolean(Ljava/lang/String;Z)Z
    move-result v3
    if-eqz v3,:selection_done
    const/16 v3,30
    if-nez v2,:selection_capped
    move v2,v3
    goto :selection_done
    :selection_capped
    invoke-static {v2,v3},Ljava/lang/Math;->min(II)I
    move-result v2
    :selection_done
    return v2
    :try_end_selection
    .catch Ljava/lang/Exception; {:try_start_selection .. :try_end_selection} :selection_invalid
    :selection_invalid
    move-exception v0
    const/16 v0,60
    return v0
.end method

.method public static requestSurfaceRate(Ljava/lang/Object;I)V
    .registers 3
    :hint_try
    check-cast p0,Landroid/view/View;
    invoke-static {p0,p1},Le/e/a/CommentDisplay;->request(Landroid/view/View;I)V
    :hint_end
    .catch Ljava/lang/Exception; {:hint_try .. :hint_end} :hint_error
    return-void
    :hint_error
    move-exception v0
    return-void
.end method

.method public static adaptiveSurface(Ljava/lang/Object;)Z
    .registers 2
    invoke-static {p0},Le/e/a/CommentMotion;->surfaceFps(Ljava/lang/Object;)I
    move-result v0
    if-nez v0,:surface_not_adaptive
    const/4 v0,1
    return v0
    :surface_not_adaptive
    const/4 v0,0
    return v0
.end method

.method public static surfacePeriod(Ljava/lang/Object;)J
    .registers 4
    invoke-static {p0},Le/e/a/CommentMotion;->surfaceFps(Ljava/lang/Object;)I
    move-result v0
    invoke-static {p0,v0},Le/e/a/CommentMotion;->surfacePeriodFor(Ljava/lang/Object;I)J
    move-result-wide v0
    return-wide v0
.end method

.method public static surfacePeriodFor(Ljava/lang/Object;I)J
    .registers 8
    if-nez p1,:surface_fixed
    :try_start_hz
    check-cast p0,Landroid/view/View;
    invoke-virtual {p0},Landroid/view/View;->getDisplay()Landroid/view/Display;
    move-result-object v0
    if-eqz v0,:surface_default
    invoke-virtual {v0},Landroid/view/Display;->getRefreshRate()F
    move-result v0
    const/high16 v1,0x3f800000
    cmpl-float v2,v0,v1
    if-ltz v2,:surface_default
    const/high16 v1,0x447a0000
    cmpg-float v2,v0,v1
    if-gtz v2,:surface_default
    float-to-double v0,v0
    const-wide v2,0x418f400000000000L
    div-double/2addr v2,v0
    invoke-static {v2,v3},Ljava/lang/Math;->round(D)J
    move-result-wide v0
    return-wide v0
    :try_end_hz
    .catch Ljava/lang/Exception; {:try_start_hz .. :try_end_hz} :surface_error
    :surface_error
    move-exception v0
    :surface_default
    const-wide/32 v0,0x10aaaa
    return-wide v0
    :surface_fixed
    int-to-long v2,p1
    const-wide/32 v0,0x3e80000
    div-long/2addr v0,v2
    return-wide v0
.end method
'''

# 65,536,000 is Q16 milliseconds per second. The encoded double above is
# checked by a host test on fractional rates (59.94 and 119.88 Hz).

def entry(text):
    return once(text,'.field final waitOrigin:F','.field waitOrigin:F')+'''
.method shiftClock(F)V
    .registers 3
    iget v0,p0,Le/e/a/ScrollingTimeline267$Entry;->start:F
    sub-float/2addr v0,p1
    iput v0,p0,Le/e/a/ScrollingTimeline267$Entry;->start:F
    iget v0,p0,Le/e/a/ScrollingTimeline267$Entry;->waitOrigin:F
    sub-float/2addr v0,p1
    iput v0,p0,Le/e/a/ScrollingTimeline267$Entry;->waitOrigin:F
    return-void
.end method
'''

def state(text):
    return once(text,'.field generation:J','.field generation:J\n\n.field private visualBase:D')+'''
.method visual(Ljava/lang/Object;)F
    .registers 12
    invoke-static {p1},Le/e/a/CommentMotion;->generation(Ljava/lang/Object;)J
    move-result-wide v0
    invoke-static {p1},Le/e/a/CommentMotion;->relativePositionPrecise(Ljava/lang/Object;)D
    move-result-wide v2
    invoke-virtual {p0,v2,v3,v0,v1},Le/e/a/ScrollingComments267$State;->rebase(DJ)F
    move-result v0
    return v0
.end method

.method rebase(DJ)F
    .registers 13
    iget-wide v0,p0,Le/e/a/ScrollingComments267$State;->generation:J
    cmp-long v2,v0,p3
    const-wide v3,0x40c0000000000000L
    if-eqz v2,:same_generation
    # Existing generation-reset code discards old active and pending owners.
    # No stale entry receives a clock shift on seek/video change.
    div-double v0,p1,v3
    invoke-static {v0,v1},Ljava/lang/Math;->floor(D)D
    move-result-wide v0
    mul-double/2addr v0,v3
    iput-wide v0,p0,Le/e/a/ScrollingComments267$State;->visualBase:D
    sub-double v0,p1,v0
    double-to-float v0,v0
    return v0
    :same_generation
    iget-wide v0,p0,Le/e/a/ScrollingComments267$State;->visualBase:D
    sub-double v5,p1,v0
    cmpl-double v2,v5,v3
    if-ltz v2,:relative_result
    div-double v5,v5,v3
    invoke-static {v5,v6},Ljava/lang/Math;->floor(D)D
    move-result-wide v5
    mul-double/2addr v5,v3
    add-double/2addr v0,v5
    iput-wide v0,p0,Le/e/a/ScrollingComments267$State;->visualBase:D
    double-to-float v2,v5
    invoke-direct {p0,v2},Le/e/a/ScrollingComments267$State;->shiftOwners(F)V
    sub-double v5,p1,v0
    :relative_result
    double-to-float v0,v5
    return v0
.end method

.method private shiftOwners(F)V
    .registers 7
    # admit adds each Entry to either active or waiting, and showWaiting
    # removes it from waiting before active.add. Source queues contain
    # CommentSource280.Item timestamps, not visual-clock Entry objects.
    iget-object v0,p0,Le/e/a/ScrollingComments267$State;->timeline:Le/e/a/ScrollingTimeline267;
    iget-object v0,v0,Le/e/a/ScrollingTimeline267;->active:Ljava/util/ArrayList;
    invoke-virtual {v0},Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;
    move-result-object v0
    :shift_active
    invoke-interface {v0},Ljava/util/Iterator;->hasNext()Z
    move-result v1
    if-eqz v1,:shift_waiting_begin
    invoke-interface {v0},Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v1
    check-cast v1,Le/e/a/ScrollingTimeline267$Entry;
    invoke-virtual {v1,p1},Le/e/a/ScrollingTimeline267$Entry;->shiftClock(F)V
    goto :shift_active
    :shift_waiting_begin
    iget-object v0,p0,Le/e/a/ScrollingComments267$State;->waiting:Ljava/util/ArrayDeque;
    invoke-virtual {v0},Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;
    move-result-object v0
    :shift_waiting
    invoke-interface {v0},Ljava/util/Iterator;->hasNext()Z
    move-result v1
    if-eqz v1,:shift_channels_begin
    invoke-interface {v0},Ljava/util/Iterator;->next()Ljava/lang/Object;
    move-result-object v1
    check-cast v1,Le/e/a/ScrollingTimeline267$Entry;
    invoke-virtual {v1,p1},Le/e/a/ScrollingTimeline267$Entry;->shiftClock(F)V
    goto :shift_waiting
    :shift_channels_begin
    iget-object v0,p0,Le/e/a/ScrollingComments267$State;->channels:[Le/e/a/ScrollingComments267$Channel;
    array-length v1,v0
    const/4 v2,0
    :shift_channels
    if-ge v2,v1,:shift_done
    aget-object v3,v0,v2
    iget v4,v3,Le/e/a/ScrollingComments267$Channel;->batchVisual:F
    sub-float/2addr v4,p1
    iput v4,v3,Le/e/a/ScrollingComments267$Channel;->batchVisual:F
    add-int/lit8 v2,v2,1
    goto :shift_channels
    :shift_done
    return-void
.end method
'''

def scrolling(text):
    return once(text,'invoke-static {v1}, Le/e/a/CommentMotion;->relativePosition(Ljava/lang/Object;)F',
        'invoke-virtual {v8, v1}, Le/e/a/ScrollingComments267$State;->visual(Ljava/lang/Object;)F')

def description(text):
    new='コメントの描画フレームレートを選択します。無制限の場合は、ディスプレイのリフレッシュレートに合わせて描画します。'
    old_settings='コメントの描画フレームレートを選択します。無制限: ディスプレイのリフレッシュレートに合わせて描画'
    old_review='コメント描画の上限を選択します。無制限: ディスプレイのリフレッシュレートに合わせて描画。実際のフレームレートは端末性能に依存します。'
    encode=lambda s: s.encode('unicode_escape').decode()
    old=old_review if 'Le/e/a/Review181;' in text else old_settings
    return once(text,encode(old),encode(new))

def live(text):
    text=once(text,'.super Landroid/view/View;','.super Landroid/view/View;\n\n.implements Ljava/lang/Runnable;')
    text=once(text,'.field durationMs:J','.field durationMs:J\n\n.field private pacedFps:I\n\n.field private nextCommentNs:J\n\n.field private framePending:Z')
    text=inside(text,'refreshSettings()V',lambda m:once(m,'iput-wide v0, p0, Le/e/a/NicoliveCommentsView;->settingsAt:J',
        '''iput-wide v0, p0, Le/e/a/NicoliveCommentsView;->settingsAt:J

    iget-object v0,p0,Le/e/a/NicoliveCommentsView;->prefs:Landroid/content/SharedPreferences;
    invoke-static {v0},Le/e/a/CommentMotion;->configuredFps(Landroid/content/SharedPreferences;)I
    move-result v0
    iget v1,p0,Le/e/a/NicoliveCommentsView;->pacedFps:I
    if-eq v0,v1,:fps_unchanged
    iput v0,p0,Le/e/a/NicoliveCommentsView;->pacedFps:I
    const-wide/16 v1,0
    iput-wide v1,p0,Le/e/a/NicoliveCommentsView;->nextCommentNs:J
    :fps_unchanged'''))
    text=inside(text,'add(Le/e/a/NicoliveData$Chat;JZ)Z',lambda m:once(m,
        'invoke-virtual {p0}, Le/e/a/NicoliveCommentsView;->postInvalidateOnAnimation()V',
        'invoke-direct {p0},Le/e/a/NicoliveCommentsView;->scheduleComments()V'))
    text=inside(text,'clear()V',lambda m:once(m,'.registers 7','.registers 7\n\n    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->cancelCommentFrame()V'))
    def draw(m):
        m=once(m,'move-object/from16 v0, p0','move-object/from16 v0, p0\n\n    invoke-direct {v0},Le/e/a/NicoliveCommentsView;->removePendingFrame()V')
        m=once(m,'invoke-virtual {v0}, Le/e/a/NicoliveCommentsView;->refreshSettings()V',
            'invoke-virtual {v0}, Le/e/a/NicoliveCommentsView;->refreshSettings()V\n\n    invoke-direct {v0},Le/e/a/NicoliveCommentsView;->commentDrawn()V')
        m=once(m,'invoke-virtual {v0}, Le/e/a/NicoliveCommentsView;->postInvalidateOnAnimation()V',
            'invoke-direct {v0},Le/e/a/NicoliveCommentsView;->scheduleComments()V')
        return once(m,':cond_134\n    return-void',':cond_134\n    invoke-direct {v0},Le/e/a/NicoliveCommentsView;->cancelCommentFrame()V\n    return-void')
    text=inside(text,'onDraw(Landroid/graphics/Canvas;)V',draw)
    return text+'''
.method private commentVisible()Z
    .registers 3
    iget-boolean v0,p0,Le/e/a/NicoliveCommentsView;->enabled:Z
    if-eqz v0,:comment_inactive
    invoke-virtual {p0},Landroid/view/View;->isAttachedToWindow()Z
    move-result v0
    if-eqz v0,:comment_inactive
    invoke-virtual {p0},Landroid/view/View;->isShown()Z
    move-result v0
    if-eqz v0,:comment_inactive
    invoke-virtual {p0},Landroid/view/View;->getWindowVisibility()I
    move-result v0
    if-nez v0,:comment_inactive
    iget-object v0,p0,Le/e/a/NicoliveCommentsView;->service:Le/e/a/NicoliveService;
    if-eqz v0,:comment_inactive
    invoke-virtual {v0},Le/e/a/NicoliveService;->commentPlaying()Z
    move-result v0
    if-eqz v0,:comment_inactive
    iget-object v0,p0,Le/e/a/NicoliveCommentsView;->items:Ljava/util/ArrayList;
    invoke-virtual {v0},Ljava/util/ArrayList;->isEmpty()Z
    move-result v0
    if-nez v0,:comment_inactive
    const/4 v0,1
    return v0
    :comment_inactive
    const/4 v0,0
    return v0
.end method

.method private scheduleComments()V
    .registers 2
    iget-boolean v0,p0,Le/e/a/NicoliveCommentsView;->framePending:Z
    if-nez v0,:schedule_done
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->commentVisible()Z
    move-result v0
    if-eqz v0,:schedule_done
    const/4 v0,1
    iput-boolean v0,p0,Le/e/a/NicoliveCommentsView;->framePending:Z
    invoke-virtual {p0,p0},Landroid/view/View;->postOnAnimation(Ljava/lang/Runnable;)V
    :schedule_done
    return-void
.end method

.method private removePendingFrame()V
    .registers 2
    iget-boolean v0,p0,Le/e/a/NicoliveCommentsView;->framePending:Z
    if-eqz v0,:remove_done
    invoke-virtual {p0,p0},Landroid/view/View;->removeCallbacks(Ljava/lang/Runnable;)Z
    const/4 v0,0
    iput-boolean v0,p0,Le/e/a/NicoliveCommentsView;->framePending:Z
    :remove_done
    return-void
.end method

.method private cancelCommentFrame()V
    .registers 3
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->removePendingFrame()V
    const-wide/16 v0,0
    iput-wide v0,p0,Le/e/a/NicoliveCommentsView;->nextCommentNs:J
    return-void
.end method

.method protected onDetachedFromWindow()V
    .registers 1
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->cancelCommentFrame()V
    invoke-super {p0},Landroid/view/View;->onDetachedFromWindow()V
    return-void
.end method

.method protected onAttachedToWindow()V
    .registers 1
    invoke-super {p0},Landroid/view/View;->onAttachedToWindow()V
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->scheduleComments()V
    return-void
.end method

.method protected onWindowVisibilityChanged(I)V
    .registers 2
    invoke-super {p0,p1},Landroid/view/View;->onWindowVisibilityChanged(I)V
    if-nez p1,:hidden_window
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->scheduleComments()V
    return-void
    :hidden_window
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->cancelCommentFrame()V
    return-void
.end method

.method protected onVisibilityChanged(Landroid/view/View;I)V
    .registers 3
    invoke-super {p0,p1,p2},Landroid/view/View;->onVisibilityChanged(Landroid/view/View;I)V
    if-nez p2,:hidden_view
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->scheduleComments()V
    return-void
    :hidden_view
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->cancelCommentFrame()V
    return-void
.end method

.method public run()V
    .registers 8
    const/4 v0,0
    iput-boolean v0,p0,Le/e/a/NicoliveCommentsView;->framePending:Z
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->commentVisible()Z
    move-result v0
    if-eqz v0,:run_inactive
    invoke-virtual {p0},Le/e/a/NicoliveCommentsView;->refreshSettings()V
    iget-wide v0,p0,Le/e/a/NicoliveCommentsView;->nextCommentNs:J
    const-wide/16 v2,0
    cmp-long v4,v0,v2
    if-eqz v4,:run_due
    invoke-static {},Ljava/lang/System;->nanoTime()J
    move-result-wide v2
    const-wide/32 v4,0x7a120
    add-long/2addr v2,v4
    cmp-long v4,v2,v0
    if-gez v4,:run_due
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->scheduleComments()V
    return-void
    :run_due
    invoke-virtual {p0},Landroid/view/View;->invalidate()V
    return-void
    :run_inactive
    invoke-direct {p0},Le/e/a/NicoliveCommentsView;->cancelCommentFrame()V
    return-void
.end method

.method private commentDrawn()V
    .registers 9
    iget v0,p0,Le/e/a/NicoliveCommentsView;->pacedFps:I
    if-nez v0,:fixed_live
    const-wide/16 v0,0
    iput-wide v0,p0,Le/e/a/NicoliveCommentsView;->nextCommentNs:J
    return-void
    :fixed_live
    int-to-long v4,v0
    const-wide/32 v6,0x3b9aca00
    div-long v4,v6,v4
    invoke-static {},Ljava/lang/System;->nanoTime()J
    move-result-wide v2
    iget-wide v0,p0,Le/e/a/NicoliveCommentsView;->nextCommentNs:J
    # If Android itself drew early, base the next deadline on that
    # actual redraw instead of queueing another immediately.
    const-wide/32 v6,0x7a120
    add-long/2addr v6,v2
    cmp-long v6,v6,v0
    if-gez v6,:live_deadline
    const-wide/16 v0,0
    :live_deadline
    invoke-static/range {v0 .. v5},Le/e/a/CommentFrames;->nextDeadline(JJJ)J
    move-result-wide v0
    iput-wide v0,p0,Le/e/a/NicoliveCommentsView;->nextCommentNs:J
    return-void
.end method
'''

SURFACE_CALLBACKS='''
.method public surfaceCreated(Landroid/view/SurfaceHolder;)V
    .registers 3
    invoke-direct {p0},Le/e/a/t;->stopCommentWorker()V
    invoke-virtual {p0},Landroid/view/SurfaceView;->getWidth()I
    move-result p1
    int-to-float p1,p1
    invoke-virtual {p0},Landroid/view/SurfaceView;->getHeight()I
    move-result v0
    int-to-float v0,v0
    invoke-virtual {p0,p1,v0},Le/e/a/t;->a(FF)V
    new-instance p1,Ljava/lang/Thread;
    invoke-direct {p1,p0},Ljava/lang/Thread;-><init>(Ljava/lang/Runnable;)V
    iput-object p1,p0,Le/e/a/t;->u:Ljava/lang/Thread;
    const/4 v0,0
    iput-boolean v0,p0,Le/e/a/t;->v:Z
    invoke-virtual {p1},Ljava/lang/Thread;->start()V
    return-void
.end method

.method public surfaceDestroyed(Landroid/view/SurfaceHolder;)V
    .registers 2
    invoke-direct {p0},Le/e/a/t;->stopCommentWorker()V
    return-void
.end method

.method public d()V
    .registers 1
    invoke-direct {p0},Le/e/a/t;->stopCommentWorker()V
    return-void
.end method

.method private stopCommentWorker()V
    .registers 4
    iget-object v0,p0,Le/e/a/t;->u:Ljava/lang/Thread;
    if-eqz v0,:no_worker
    # The monitor is held only for the two ownership stores, never for
    # sleep/draw/SurfaceHolder. Old workers cannot mark a new owner failed.
    monitor-enter v0
    :stop_try
    const/4 v1,1
    iput-boolean v1,p0,Le/e/a/t;->v:Z
    const/4 v1,0
    iput-object v1,p0,Le/e/a/t;->u:Ljava/lang/Thread;
    monitor-exit v0
    :stop_try_end
    .catchall {:stop_try .. :stop_try_end} :stop_error
    invoke-virtual {v0},Ljava/lang/Thread;->interrupt()V
    return-void
    :stop_error
    move-exception v1
    monitor-exit v0
    throw v1
    :no_worker
    const/4 v0,1
    iput-boolean v0,p0,Le/e/a/t;->v:Z
    return-void
.end method

.method private markCommentWorkerFailed()V
    .registers 4
    invoke-static {},Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;
    move-result-object v0
    monitor-enter v0
    :fail_try
    invoke-direct {p0},Le/e/a/t;->ownsCommentSurface()Z
    move-result v1
    if-eqz v1,:failure_done
    const/4 v1,1
    iput-boolean v1,p0,Le/e/a/t;->v:Z
    :failure_done
    monitor-exit v0
    :fail_end
    .catchall {:fail_try .. :fail_end} :fail_error
    return-void
    :fail_error
    move-exception v1
    monitor-exit v0
    throw v1
.end method

.method private ownsCommentSurface()Z
    .registers 3
    iget-boolean v0,p0,Le/e/a/t;->v:Z
    if-nez v0,:not_owner
    iget-object v0,p0,Le/e/a/t;->u:Ljava/lang/Thread;
    invoke-static {},Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;
    move-result-object v1
    if-ne v0,v1,:not_owner
    const/4 v0,1
    return v0
    :not_owner
    const/4 v0,0
    return v0
.end method
'''

def surface(text):
    text=once(text,'.field public u:Ljava/lang/Thread;','.field public volatile u:Ljava/lang/Thread;')
    text=once(text,'.field public v:Z','.field public volatile v:Z')
    def run(m):
        m=once(m,'''    invoke-static {p0}, Le/e/a/CommentMotion;->fps(Ljava/lang/Object;)I

    move-result v0

    const/high16 v1, 0x3e80000

    div-int/2addr v1, v0

    int-to-long v0, v1

    invoke-static {}, Le/e/a/CommentMotion;->nowQ16()J

    move-result-wide v2

    const/16 v4, 0x10

    const-wide/16 v5, 0x0''','''    invoke-static {},Le/e/a/CommentMotion;->nowQ16()J
    move-result-wide v2
    invoke-static {p0},Le/e/a/CommentMotion;->surfaceFps(Ljava/lang/Object;)I
    move-result v4
    invoke-static {p0,v4},Le/e/a/CommentMotion;->requestSurfaceRate(Ljava/lang/Object;I)V
    invoke-static {p0,v4},Le/e/a/CommentMotion;->surfacePeriodFor(Ljava/lang/Object;I)J
    move-result-wide v0
    const-wide/16 v5,0
    const-wide/32 v12,0x1f40000
    add-long/2addr v12,v2''')
        m=once(m,'''    :goto_10
    iget-object v7, p0, Le/e/a/t;->u:Ljava/lang/Thread;

    if-eqz v7, :cond_b2

    iget-boolean v7, p0, Le/e/a/t;->v:Z

    if-nez v7, :cond_b2''','''    :goto_10
    invoke-direct {p0},Le/e/a/t;->ownsCommentSurface()Z
    move-result v7
    if-eqz v7,:cond_b2
    invoke-static {},Le/e/a/CommentMotion;->nowQ16()J
    move-result-wide v8
    cmp-long v7,v8,v12
    if-ltz v7,:probe_done
    const-wide/32 v12,0x1f40000
    add-long/2addr v12,v8
    invoke-static {p0},Le/e/a/CommentMotion;->surfaceFps(Ljava/lang/Object;)I
    move-result v7
    if-eq v4,v7,:surface_mode_same
    move v4,v7
    # Refresh the existing display hint only on a changed selection,
    # never every frame or periodic probe for unchanged fixed FPS.
    invoke-static {p0,v4},Le/e/a/CommentMotion;->requestSurfaceRate(Ljava/lang/Object;I)V
    move-wide v2,v8
    const-wide/16 v5,0
    :surface_mode_same
    invoke-static {p0,v4},Le/e/a/CommentMotion;->surfacePeriodFor(Ljava/lang/Object;I)J
    move-result-wide v10
    cmp-long v7,v0,v10
    if-eqz v7,:probe_done
    move-wide v0,v10
    move-wide v2,v8
    const-wide/16 v5,0
    :probe_done''')
        m=once(m,'    :try_start_1d\n    iget-boolean v10, p0, Le/e/a/t;->w:Z',
            '    :try_start_1d\n    invoke-direct {p0},Le/e/a/t;->ownsCommentSurface()Z\n    move-result v10\n    if-eqz v10,:cond_62\n    iget-boolean v10, p0, Le/e/a/t;->w:Z')
        m=once(m,'    if-eqz v8, :cond_62\n\n    const/4 v10, 0x0',
            '    if-eqz v8, :cond_62\n\n    invoke-direct {p0},Le/e/a/t;->ownsCommentSurface()Z\n    move-result v10\n    if-eqz v10,:cond_62\n    const/4 v10, 0x0')
        for end in (':try_end_72',':try_end_7d'):
            m=once(m,'    iput-boolean v9, p0, Le/e/a/t;->v:Z\n    '+end,
                '    invoke-direct {p0},Le/e/a/t;->markCommentWorkerFailed()V\n    '+end)
        m=once(m,'    sub-long/2addr v2, v5','''    if-nez v4,:feedback_fixed
    const-wide/16 v5,0
    :feedback_fixed
    sub-long/2addr v2,v5''')
        m=once(m,'''    :catch_97
    move-exception v10

    :goto_98''','''    :catch_97
    move-exception v10
    return-void

    :goto_98''')
        m=once(m,'''    move-wide v12, v2

    move-wide v2, v5

    move-wide v5, v12''','''    move-wide v8,v2
    move-wide v2,v5
    move-wide v5,v8''')
        return m
    text=inside(text,'run()V',run)
    if ' surfaceCreated(Landroid/view/SurfaceHolder;)V' in text or ' surfaceDestroyed(Landroid/view/SurfaceHolder;)V' in text:
        raise ValueError('stock lifecycle unexpectedly already in delta')
    return text+SURFACE_CALLBACKS

def apply(roots):
    helpers=Path(roots['helper'])/'e/e/a'
    for n,fn in {'CommentMotion':motion,'ScrollingComments267':scrolling,'ScrollingComments267$State':state,
                 'ScrollingTimeline267$Entry':entry,'NicoliveCommentsView':live,'Review181':description,'SettingsDisplay216':description}.items():
        p=helpers/(n+'.smali');p.write_text(fn(p.read_text(encoding='utf8')),encoding='utf8')
    p=Path(roots['native'])/'e/e/a/t.smali';p.write_text(surface(p.read_text(encoding='utf8')),encoding='utf8')
