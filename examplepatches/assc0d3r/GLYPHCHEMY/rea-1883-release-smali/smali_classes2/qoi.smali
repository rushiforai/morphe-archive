.class final Lqoi;
.super Labzz;
.source "PG"


# instance fields
.field private final a:Lqof;

.field private final c:J


# direct methods
.method public constructor <init>(Lacce;Labyz;Labza;)V
    .locals 0

    .line 1
    invoke-virtual {p3, p1, p2}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-direct {p0, p1}, Labzz;-><init>(Lzwz;)V

    .line 6
    .line 7
    .line 8
    sget-object p1, Lqol;->a:Labyy;

    .line 9
    .line 10
    invoke-virtual {p2, p1}, Labyz;->f(Labyy;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Lqof;

    .line 15
    .line 16
    iput-object p1, p0, Lqoi;->a:Lqof;

    .line 17
    .line 18
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 19
    .line 20
    .line 21
    move-result-wide p1

    .line 22
    iput-wide p1, p0, Lqoi;->c:J

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method public final b(Lzwz;Lacca;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lqoi;->a:Lqof;

    .line 2
    .line 3
    iget-wide v1, p0, Lqoi;->c:J

    .line 4
    .line 5
    new-instance v3, Lqoh;

    .line 6
    .line 7
    invoke-direct {v3, p1, v0, v1, v2}, Lqoh;-><init>(Lzwz;Lqof;J)V

    .line 8
    .line 9
    .line 10
    invoke-super {p0, v3, p2}, Labzz;->b(Lzwz;Lacca;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
