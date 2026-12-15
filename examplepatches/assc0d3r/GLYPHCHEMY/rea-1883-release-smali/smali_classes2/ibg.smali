.class public final synthetic Libg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbdk;


# instance fields
.field public final synthetic a:Libi;

.field public final synthetic b:Ljava/util/concurrent/Executor;

.field public final synthetic c:Ljava/util/function/Supplier;

.field public final synthetic d:Ljava/util/concurrent/ScheduledExecutorService;


# direct methods
.method public synthetic constructor <init>(Libi;Ljava/util/concurrent/Executor;Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Libg;->a:Libi;

    .line 5
    .line 6
    iput-object p2, p0, Libg;->b:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    iput-object p3, p0, Libg;->c:Ljava/util/function/Supplier;

    .line 9
    .line 10
    iput-object p4, p0, Libg;->d:Ljava/util/concurrent/ScheduledExecutorService;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Lbdi;)Ljava/lang/Object;
    .locals 12

    .line 1
    new-instance v4, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-direct {v4, v0}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 5
    .line 6
    .line 7
    new-instance v0, Lhzy;

    .line 8
    .line 9
    const/4 v1, 0x6

    .line 10
    invoke-direct {v0, v4, v1}, Lhzy;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    iget-object v2, p0, Libg;->b:Ljava/util/concurrent/Executor;

    .line 14
    .line 15
    invoke-virtual {p1, v0, v2}, Lbdi;->a(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Libg;->a:Libi;

    .line 19
    .line 20
    iget-wide v6, v0, Libi;->b:J

    .line 21
    .line 22
    move-object v1, v0

    .line 23
    iget-object v0, p0, Libg;->c:Ljava/util/function/Supplier;

    .line 24
    .line 25
    iget-wide v8, v1, Libi;->c:J

    .line 26
    .line 27
    iget-object p0, p0, Libg;->d:Ljava/util/concurrent/ScheduledExecutorService;

    .line 28
    .line 29
    const/4 v5, 0x1

    .line 30
    iget-wide v10, v1, Libi;->d:D

    .line 31
    .line 32
    move-object v1, p0

    .line 33
    move-object v3, p1

    .line 34
    invoke-static/range {v0 .. v11}, Libi;->a(Ljava/util/function/Supplier;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/Executor;Lbdi;Ljava/util/concurrent/atomic/AtomicBoolean;IJJD)V

    .line 35
    .line 36
    .line 37
    const-string p0, "JarvisPromptRetryHelper.runWithRetry"

    .line 38
    .line 39
    return-object p0
.end method
