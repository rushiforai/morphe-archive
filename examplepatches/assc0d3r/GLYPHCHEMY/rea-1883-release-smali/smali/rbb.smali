.class public final Lrbb;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqhz;


# static fields
.field public static final a:Lomh;

.field public static final b:Lpjh;


# instance fields
.field private final c:Lusi;

.field private final d:Lqia;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    new-instance v0, Lpjh;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lrbb;->b:Lpjh;

    .line 7
    .line 8
    const-string v0, "memory_budget_over_budget_primes_sample_rate"

    .line 9
    .line 10
    const-wide/high16 v1, 0x3ff0000000000000L    # 1.0

    .line 11
    .line 12
    invoke-static {v0, v1, v2}, Lomk;->b(Ljava/lang/String;D)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lrbb;->a:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Lusi;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrbb;->c:Lusi;

    .line 5
    .line 6
    new-instance p1, Lrbc;

    .line 7
    .line 8
    invoke-direct {p1, p0}, Lrbc;-><init>(Lrbb;)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lrbb;->d:Lqia;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 0

    .line 1
    iget-object p0, p0, Lrbb;->c:Lusi;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lusi;->a:Lusj;

    .line 6
    .line 7
    invoke-interface {p0}, Lusj;->a()V

    .line 8
    .line 9
    .line 10
    invoke-interface {p0}, Lusj;->c()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final synthetic b()V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Lusg;D)V
    .locals 2

    .line 1
    iget-object p0, p0, Lrbb;->c:Lusi;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Ljava/lang/Math;->random()D

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    cmpg-double p2, v0, p2

    .line 10
    .line 11
    if-gez p2, :cond_0

    .line 12
    .line 13
    iget-object p0, p0, Lusi;->a:Lusj;

    .line 14
    .line 15
    invoke-interface {p0, p1}, Lusj;->d(Lusg;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final f(Lqic;Lqii;JJ[Ljava/lang/Object;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "sessionInfo"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lrbb;->d:Lqia;

    .line 9
    .line 10
    invoke-interface/range {p0 .. p7}, Lqia;->g(Lqic;Lqii;JJ[Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final synthetic g(Lqhy;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final i()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lrbc;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method
