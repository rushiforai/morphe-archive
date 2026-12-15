.class public final synthetic Lsxw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lsxx;

.field public final synthetic b:J


# direct methods
.method public synthetic constructor <init>(Lsxx;JI)V
    .locals 0

    .line 1
    iput p4, p0, Lsxw;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsxw;->a:Lsxx;

    .line 7
    .line 8
    iput-wide p2, p0, Lsxw;->b:J

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 6

    .line 1
    iget v0, p0, Lsxw;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Lsxw;->a:Lsxx;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-wide v2, p0, Lsxw;->b:J

    .line 8
    .line 9
    iget-object p0, v1, Lsxx;->e:Lsxy;

    .line 10
    .line 11
    iget-object p0, p0, Lsxy;->s:Lvon;

    .line 12
    .line 13
    new-instance v0, Lsxw;

    .line 14
    .line 15
    const/4 v4, 0x0

    .line 16
    invoke-direct {v0, v1, v2, v3, v4}, Lsxw;-><init>(Lsxx;JI)V

    .line 17
    .line 18
    .line 19
    const-string v1, "#delayedKeyboardEvent"

    .line 20
    .line 21
    invoke-virtual {p0, v1, v0}, Lvon;->i(Ljava/lang/Object;Lyag;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object v0, v1, Lsxx;->d:Ljava/util/concurrent/atomic/AtomicLong;

    .line 27
    .line 28
    iget-wide v2, p0, Lsxw;->b:J

    .line 29
    .line 30
    const-wide/16 v4, -0x1

    .line 31
    .line 32
    invoke-virtual {v0, v2, v3, v4, v5}, Ljava/util/concurrent/atomic/AtomicLong;->compareAndSet(JJ)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-nez p0, :cond_1

    .line 37
    .line 38
    sget-object p0, Lybx;->a:Lycb;

    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    :try_start_0
    iget-object p0, v1, Lsxx;->b:Lyag;

    .line 42
    .line 43
    invoke-interface {p0}, Lyag;->a()Lycb;

    .line 44
    .line 45
    .line 46
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 47
    goto :goto_0

    .line 48
    :catch_0
    move-exception p0

    .line 49
    new-instance v0, Lyco;

    .line 50
    .line 51
    invoke-direct {v0, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 52
    .line 53
    .line 54
    move-object p0, v0

    .line 55
    :goto_0
    return-object p0
.end method
