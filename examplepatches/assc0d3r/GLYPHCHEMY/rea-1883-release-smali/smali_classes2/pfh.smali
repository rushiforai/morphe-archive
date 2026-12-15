.class public final synthetic Lpfh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Landroid/view/inputmethod/InputConnection;

.field public final synthetic b:Landroid/view/inputmethod/HandwritingGesture;

.field public final synthetic c:Ljava/util/concurrent/Executor;

.field public final synthetic d:Ljava/util/function/IntConsumer;


# direct methods
.method public synthetic constructor <init>(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpfh;->a:Landroid/view/inputmethod/InputConnection;

    .line 5
    .line 6
    iput-object p2, p0, Lpfh;->b:Landroid/view/inputmethod/HandwritingGesture;

    .line 7
    .line 8
    iput-object p3, p0, Lpfh;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iput-object p4, p0, Lpfh;->d:Ljava/util/function/IntConsumer;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    sget-object v0, Lpfp;->a:Lxhg;

    .line 2
    .line 3
    sget-object v0, Lpfu;->a:Lxhg;

    .line 4
    .line 5
    const-string v0, "InputConnectionUtil.performHandwritingGesture"

    .line 6
    .line 7
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lpfh;->a:Landroid/view/inputmethod/InputConnection;

    .line 11
    .line 12
    iget-object v1, p0, Lpfh;->b:Landroid/view/inputmethod/HandwritingGesture;

    .line 13
    .line 14
    iget-object v2, p0, Lpfh;->c:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    iget-object p0, p0, Lpfh;->d:Ljava/util/function/IntConsumer;

    .line 17
    .line 18
    :try_start_0
    sget v3, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 19
    .line 20
    const/16 v4, 0x22

    .line 21
    .line 22
    if-lt v3, v4, :cond_0

    .line 23
    .line 24
    sget-object v3, Lpfu;->b:Locc;

    .line 25
    .line 26
    const-string v4, "performHandwritingGesture(gesture)"

    .line 27
    .line 28
    invoke-virtual {v3, v4}, Locc;->a(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0, v1, v2, p0}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputConnection;Landroid/view/inputmethod/HandwritingGesture;Ljava/util/concurrent/Executor;Ljava/util/function/IntConsumer;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 40
    .line 41
    .line 42
    throw p0
.end method
