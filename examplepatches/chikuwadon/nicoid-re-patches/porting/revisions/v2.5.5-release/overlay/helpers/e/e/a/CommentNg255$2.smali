.class Le/e/a/CommentNg255$2;
.super Ljava/lang/Object;
.source "CommentNg255.java"

# interfaces
.implements Ljava/lang/Runnable;


# annotations
.annotation system Ldalvik/annotation/EnclosingClass;
    value = Le/e/a/CommentNg255;
.end annotation

.annotation system Ldalvik/annotation/InnerClass;
    accessFlags = 0x0
    name = null
.end annotation


# direct methods
.method constructor <init>()V
    .registers 1

    .line 72
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public run()V
    .registers 7

    .line 74
    const-class v0, Le/e/a/CommentNg255;

    monitor-enter v0

    :try_start_0
    new-instance v1, Ljava/util/ArrayList;

    # getter for: Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;
    invoke-static {}, Le/e/a/CommentNg255;->access$1()Ljava/util/WeakHashMap;

    move-result-object v2

    invoke-virtual {v2}, Ljava/util/WeakHashMap;->keySet()Ljava/util/Set;

    move-result-object v2

    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 75
    invoke-virtual {v1}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    move-result-object v0

    :cond_0
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    move-result v1

    if-nez v1, :cond_6

    .line 81
    sget-object v0, Le/e/a/NicoliveService;->active:Le/e/a/NicoliveService;

    .line 82
    if-eqz v0, :cond_5

    iget-object v1, v0, Le/e/a/NicoliveService;->ng:Le/e/a/NicoliveNg;

    if-eqz v1, :cond_5

    .line 83
    iget-object v1, v0, Le/e/a/NicoliveService;->ng:Le/e/a/NicoliveNg;

    invoke-virtual {v1}, Le/e/a/NicoliveNg;->reload()V

    .line 84
    nop

    .line 85
    iget-object v1, v0, Le/e/a/NicoliveService;->history:Ljava/util/ArrayDeque;

    invoke-virtual {v1}, Ljava/util/ArrayDeque;->iterator()Ljava/util/Iterator;

    move-result-object v1

    const/4 v2, 0x0

    :cond_1
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    move-result v3

    const/4 v4, 0x1

    if-nez v3, :cond_4

    .line 86
    iget-object v1, v0, Le/e/a/NicoliveService;->frame:Le/e/a/NicolivePlayerFrame;

    iget-object v3, v0, Le/e/a/NicoliveService;->ng:Le/e/a/NicoliveNg;

    # invokes: Le/e/a/CommentNg255;->prune(Le/e/a/NicolivePlayerFrame;Le/e/a/NicoliveNg;)V
    invoke-static {v1, v3}, Le/e/a/CommentNg255;->access$3(Le/e/a/NicolivePlayerFrame;Le/e/a/NicoliveNg;)V

    .line 87
    iget-object v1, v0, Le/e/a/NicoliveService;->popup:Le/e/a/NicolivePlayerFrame;

    iget-object v3, v0, Le/e/a/NicoliveService;->frame:Le/e/a/NicolivePlayerFrame;

    if-eq v1, v3, :cond_2

    iget-object v1, v0, Le/e/a/NicoliveService;->popup:Le/e/a/NicolivePlayerFrame;

    iget-object v3, v0, Le/e/a/NicoliveService;->ng:Le/e/a/NicoliveNg;

    # invokes: Le/e/a/CommentNg255;->prune(Le/e/a/NicolivePlayerFrame;Le/e/a/NicoliveNg;)V
    invoke-static {v1, v3}, Le/e/a/CommentNg255;->access$3(Le/e/a/NicolivePlayerFrame;Le/e/a/NicoliveNg;)V

    .line 88
    :cond_2
    if-eqz v2, :cond_3

    .line 89
    iput-boolean v4, v0, Le/e/a/NicoliveService;->historyDirty:Z

    invoke-virtual {v0}, Le/e/a/NicoliveService;->notifyObservers()V

    .line 91
    :cond_3
    return-void

    .line 85
    :cond_4
    iget-object v3, v0, Le/e/a/NicoliveService;->ng:Le/e/a/NicoliveNg;

    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Le/e/a/NicoliveData$Chat;

    invoke-virtual {v3, v5}, Le/e/a/NicoliveNg;->blocked(Le/e/a/NicoliveData$Chat;)Z

    move-result v3

    if-eqz v3, :cond_1

    invoke-interface {v1}, Ljava/util/Iterator;->remove()V

    const/4 v2, 0x1

    goto :goto_1

    .line 82
    :cond_5
    return-void

    .line 75
    :cond_6
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    move-result-object v1

    .line 76
    const-class v2, Le/e/a/CommentNg255;

    monitor-enter v2

    :try_start_1
    # getter for: Le/e/a/CommentNg255;->batches:Ljava/util/WeakHashMap;
    invoke-static {}, Le/e/a/CommentNg255;->access$1()Ljava/util/WeakHashMap;

    move-result-object v3

    invoke-virtual {v3, v1}, Ljava/util/WeakHashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    move-result-object v3

    check-cast v3, Le/e/a/CommentNg255$Batch;

    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 77
    if-eqz v1, :cond_0

    if-eqz v3, :cond_0

    iget-object v2, v3, Le/e/a/CommentNg255$Batch;->ticket:Ljava/lang/Object;

    invoke-static {v2}, Le/e/a/Dev121;->valid(Ljava/lang/Object;)Z

    move-result v2

    if-eqz v2, :cond_0

    .line 78
    # invokes: Le/e/a/CommentNg255;->refilter(Ljava/lang/Object;Le/e/a/CommentNg255$Batch;)Le/e/a/CommentNg255$Batch;
    invoke-static {v1, v3}, Le/e/a/CommentNg255;->access$2(Ljava/lang/Object;Le/e/a/CommentNg255$Batch;)Le/e/a/CommentNg255$Batch;

    move-result-object v2

    .line 79
    if-eqz v2, :cond_0

    iget-object v3, v2, Le/e/a/CommentNg255$Batch;->visible:Ljava/util/ArrayList;

    iget-object v2, v2, Le/e/a/CommentNg255$Batch;->ticket:Ljava/lang/Object;

    invoke-static {v1, v3, v2}, Le/e/a/CommentUi;->publish(Ljava/lang/Object;Ljava/util/ArrayList;Ljava/lang/Object;)V

    goto :goto_0

    .line 76
    :goto_2
    :try_start_2
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    throw v0

    :catchall_0
    move-exception v0

    goto :goto_2

    .line 74
    :goto_3
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    throw v1

    :catchall_1
    move-exception v1

    goto :goto_3
.end method
