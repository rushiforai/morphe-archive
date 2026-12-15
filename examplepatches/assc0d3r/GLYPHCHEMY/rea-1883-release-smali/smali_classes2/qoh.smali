.class final Lqoh;
.super Laccw;
.source "PG"


# instance fields
.field private final a:Lqof;

.field private final b:J


# direct methods
.method public constructor <init>(Lzwz;Lqof;J)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Laccw;-><init>(Lzwz;)V

    .line 2
    .line 3
    .line 4
    iput-object p2, p0, Lqoh;->a:Lqof;

    .line 5
    .line 6
    iput-wide p3, p0, Lqoh;->b:J

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lacdg;Lacca;)V
    .locals 4

    .line 1
    invoke-super {p0, p1, p2}, Laccw;->a(Lacdg;Lacca;)V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 5
    .line 6
    .line 7
    move-result-wide v0

    .line 8
    iget-wide v2, p0, Lqoh;->b:J

    .line 9
    .line 10
    sub-long/2addr v0, v2

    .line 11
    iget-object p0, p0, Lqoh;->a:Lqof;

    .line 12
    .line 13
    invoke-interface {p0, v0, v1}, Lqof;->e(J)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0, p1}, Lqof;->c(Lacdg;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method
