.class public final Lfor;
.super Lqhi;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lqhs;

.field private c:Lqia;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/apostrophebehaviorpromo/metrics/ApostropheBehaviorMetricsProcessor"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfor;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhs;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhi;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfor;->b:Lqhs;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final c()Lqia;
    .locals 1

    .line 1
    iget-object v0, p0, Lfor;->c:Lqia;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Lfos;

    .line 6
    .line 7
    invoke-direct {v0, p0}, Lfos;-><init>(Lfor;)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lfor;->c:Lqia;

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lfor;->c:Lqia;

    .line 13
    .line 14
    return-object p0
.end method

.method public final d()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lfor;->c()Lqia;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    check-cast v0, Lqhj;

    .line 6
    .line 7
    iget-object v0, v0, Lqhj;->b:Lqic;

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {v0}, Lqic;->b()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-static {v1}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-nez v2, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Lfor;->b:Lqhs;

    .line 22
    .line 23
    invoke-interface {p0, v1}, Lqhs;->c(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p0, Lfor;->a:Lxhg;

    .line 28
    .line 29
    sget-object v1, Lood;->a:Lood;

    .line 30
    .line 31
    invoke-virtual {p0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    const/16 v1, 0x2f

    .line 36
    .line 37
    const-string v2, "ApostropheBehaviorMetricsProcessor.java"

    .line 38
    .line 39
    const-string v3, "com/google/android/apps/inputmethod/libs/apostrophebehaviorpromo/metrics/ApostropheBehaviorMetricsProcessor"

    .line 40
    .line 41
    const-string v4, "processCounterMetrics"

    .line 42
    .line 43
    invoke-interface {p0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    const-string v1, "Failed to find counter name for metrics type: %s."

    .line 50
    .line 51
    invoke-interface {p0, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    :cond_1
    :goto_0
    return-void
.end method
