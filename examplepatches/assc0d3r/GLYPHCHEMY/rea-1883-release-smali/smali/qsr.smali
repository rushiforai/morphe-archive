.class public final Lqsr;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lqsq;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lqsv;->a:Lqsv;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    sget-object v2, Lqsv;->c:Lqsv;

    .line 11
    .line 12
    aput-object v2, v0, v1

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    sget-object v2, Lqsv;->b:Lqsv;

    .line 16
    .line 17
    aput-object v2, v0, v1

    .line 18
    .line 19
    sput-object v0, Lqsr;->a:[Lqic;

    .line 20
    .line 21
    const-string v0, "com/google/android/libraries/inputmethod/perfetto/PerfettoTriggerMetricsProcessorHelper"

    .line 22
    .line 23
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sput-object v0, Lqsr;->f:Lxhg;

    .line 28
    .line 29
    return-void
.end method

.method public constructor <init>(Lqsq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqsr;->g:Lqsq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lqsr;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 3

    .line 1
    sget-object p2, Lqsv;->a:Lqsv;

    .line 2
    .line 3
    if-ne p2, p1, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lqsr;->g:Lqsq;

    .line 6
    .line 7
    invoke-virtual {p0}, Lqsq;->c()V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object p2, Lqsv;->c:Lqsv;

    .line 12
    .line 13
    if-ne p2, p1, :cond_1

    .line 14
    .line 15
    iget-object p0, p0, Lqsr;->g:Lqsq;

    .line 16
    .line 17
    invoke-virtual {p0}, Lqsq;->c()V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_1
    sget-object p2, Lqsv;->b:Lqsv;

    .line 22
    .line 23
    if-ne p2, p1, :cond_2

    .line 24
    .line 25
    iget-object p0, p0, Lqsr;->g:Lqsq;

    .line 26
    .line 27
    invoke-virtual {p0}, Lqsq;->c()V

    .line 28
    .line 29
    .line 30
    :goto_0
    const/4 p0, 0x1

    .line 31
    goto :goto_1

    .line 32
    :cond_2
    sget-object p0, Lqsr;->f:Lxhg;

    .line 33
    .line 34
    sget-object p2, Lood;->a:Lood;

    .line 35
    .line 36
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    const/16 p2, 0x24

    .line 41
    .line 42
    const-string v0, "PerfettoTriggerMetricsProcessorHelper.java"

    .line 43
    .line 44
    const-string v1, "com/google/android/libraries/inputmethod/perfetto/PerfettoTriggerMetricsProcessorHelper"

    .line 45
    .line 46
    const-string v2, "doProcessMetrics"

    .line 47
    .line 48
    invoke-interface {p0, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const-string p2, "unhandled metricsType: %s"

    .line 55
    .line 56
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    const/4 p0, 0x0

    .line 60
    :goto_1
    return p0
.end method
