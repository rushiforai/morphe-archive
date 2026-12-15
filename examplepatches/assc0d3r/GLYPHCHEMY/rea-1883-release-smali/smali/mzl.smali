.class public final Lmzl;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Lqhw;

.field public final b:Lpgl;

.field public c:J

.field public d:Z

.field public e:Z

.field public f:Lj$/time/Instant;

.field public g:Z


# direct methods
.method public constructor <init>(Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const-wide/16 v0, -0x1

    .line 5
    .line 6
    iput-wide v0, p0, Lmzl;->c:J

    .line 7
    .line 8
    iput-object p1, p0, Lmzl;->a:Lqhw;

    .line 9
    .line 10
    new-instance p1, Lmzk;

    .line 11
    .line 12
    invoke-direct {p1, p0}, Lmzk;-><init>(Lmzl;)V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Lmzl;->b:Lpgl;

    .line 16
    .line 17
    sget-object p0, Lnqi;->a:Lnqi;

    .line 18
    .line 19
    invoke-virtual {p1, p0}, Lpgl;->h(Ljava/util/concurrent/Executor;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public static b()Z
    .locals 1

    .line 1
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lpfx;->n()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    :goto_0
    return v0
.end method


# virtual methods
.method public final a()Lj$/time/Duration;
    .locals 4

    .line 1
    iget-wide v0, p0, Lmzl;->c:J

    .line 2
    .line 3
    const-wide/16 v2, -0x1

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lj$/time/Duration;->ZERO:Lj$/time/Duration;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 13
    .line 14
    .line 15
    move-result-wide v0

    .line 16
    iget-wide v2, p0, Lmzl;->c:J

    .line 17
    .line 18
    sub-long/2addr v0, v2

    .line 19
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    :goto_0
    return-object p0
.end method
