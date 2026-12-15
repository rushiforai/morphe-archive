.class public final synthetic Ltbb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Ltbk;

.field public final synthetic b:J

.field public final synthetic c:Lyag;

.field public final synthetic d:Ljava/util/function/Function;


# direct methods
.method public synthetic constructor <init>(Ltbk;JLyag;Ljava/util/function/Function;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltbb;->a:Ltbk;

    .line 5
    .line 6
    iput-wide p2, p0, Ltbb;->b:J

    .line 7
    .line 8
    iput-object p4, p0, Ltbb;->c:Lyag;

    .line 9
    .line 10
    iput-object p5, p0, Ltbb;->d:Ljava/util/function/Function;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget-object v0, p0, Ltbb;->a:Ltbk;

    .line 2
    .line 3
    iget-wide v1, p0, Ltbb;->b:J

    .line 4
    .line 5
    iget-object v3, v0, Ltbk;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 6
    .line 7
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 8
    .line 9
    .line 10
    move-result-wide v3

    .line 11
    cmp-long v3, v1, v3

    .line 12
    .line 13
    if-nez v3, :cond_0

    .line 14
    .line 15
    iget-object v3, p0, Ltbb;->d:Ljava/util/function/Function;

    .line 16
    .line 17
    iget-object p0, p0, Ltbb;->c:Lyag;

    .line 18
    .line 19
    invoke-static {p0}, Ltbk;->o(Lyag;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    new-instance v4, Ltbi;

    .line 24
    .line 25
    invoke-direct {v4, v0, v1, v2, v3}, Ltbi;-><init>(Ltbk;JLjava/util/function/Function;)V

    .line 26
    .line 27
    .line 28
    iget-object v0, v0, Ltbk;->b:Lycf;

    .line 29
    .line 30
    invoke-static {p0, v4, v0}, Lyab;->g(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    const/4 v0, 0x0

    .line 35
    new-array v0, v0, [Ljava/lang/Object;

    .line 36
    .line 37
    const-string v1, "resolving idle UI update failed [SD]"

    .line 38
    .line 39
    invoke-static {p0, v1, v0}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method
