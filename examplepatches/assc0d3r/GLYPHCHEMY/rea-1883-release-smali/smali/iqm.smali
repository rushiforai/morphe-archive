.class public final Liqm;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Runnable;

.field public b:J

.field public c:Z

.field public d:Z

.field private final e:Ljava/util/function/Supplier;

.field private f:Lkto;


# direct methods
.method public constructor <init>(Ljava/lang/Runnable;Ljava/util/function/Supplier;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Liqm;->d:Z

    .line 6
    .line 7
    iput-object p1, p0, Liqm;->a:Ljava/lang/Runnable;

    .line 8
    .line 9
    iput-object p2, p0, Liqm;->e:Ljava/util/function/Supplier;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method final a(J)V
    .locals 6

    .line 1
    iget-object v0, p0, Liqm;->e:Ljava/util/function/Supplier;

    .line 2
    .line 3
    invoke-static {v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lipm;

    .line 8
    .line 9
    iget-boolean v0, v0, Lipm;->f:Z

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    iget-wide v0, p0, Liqm;->b:J

    .line 14
    .line 15
    const-wide/16 v2, 0x1

    .line 16
    .line 17
    add-long/2addr v0, v2

    .line 18
    iput-wide v0, p0, Liqm;->b:J

    .line 19
    .line 20
    new-instance v2, Lkto;

    .line 21
    .line 22
    sget-object v3, Lnqi;->a:Lnqi;

    .line 23
    .line 24
    new-instance v4, Leqf;

    .line 25
    .line 26
    const/4 v5, 0x3

    .line 27
    invoke-direct {v4, p0, v0, v1, v5}, Leqf;-><init>(Ljava/lang/Object;JI)V

    .line 28
    .line 29
    .line 30
    invoke-static {p1, p2}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    invoke-direct {v2, v3, v4, p1}, Lkto;-><init>(Ljava/util/concurrent/ScheduledExecutorService;Ljava/lang/Runnable;Lj$/time/Duration;)V

    .line 35
    .line 36
    .line 37
    iput-object v2, p0, Liqm;->f:Lkto;

    .line 38
    .line 39
    invoke-virtual {v2}, Lkto;->b()V

    .line 40
    .line 41
    .line 42
    :cond_0
    return-void
.end method

.method public final b()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Liqm;->d:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Liqm;->c:Z

    .line 5
    .line 6
    iget-wide v0, p0, Liqm;->b:J

    .line 7
    .line 8
    const-wide/16 v2, 0x1

    .line 9
    .line 10
    add-long/2addr v0, v2

    .line 11
    iput-wide v0, p0, Liqm;->b:J

    .line 12
    .line 13
    iget-object p0, p0, Liqm;->f:Lkto;

    .line 14
    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0}, Lkto;->c()V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method
