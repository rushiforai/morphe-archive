.class public final Lpde;
.super Lqhj;
.source "PG"


# static fields
.field public static final a:[Lqic;

.field private static final f:Lxhg;


# instance fields
.field private final g:Lpdd;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    new-array v0, v0, [Lqic;

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    sget-object v2, Lpdh;->a:Lpdh;

    .line 6
    .line 7
    aput-object v2, v0, v1

    .line 8
    .line 9
    sput-object v0, Lpde;->a:[Lqic;

    .line 10
    .line 11
    const-string v0, "com/google/android/libraries/inputmethod/inlinesuggestion/InlineSuggestionMetricsProcessorHelper"

    .line 12
    .line 13
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lpde;->f:Lxhg;

    .line 18
    .line 19
    return-void
.end method

.method public constructor <init>(Lpdd;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Lqhj;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpde;->g:Lpdd;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()[Lqic;
    .locals 0

    .line 1
    sget-object p0, Lpde;->a:[Lqic;

    .line 2
    .line 3
    return-object p0
.end method

.method protected final b(Lqic;[Ljava/lang/Object;)Z
    .locals 6

    .line 1
    sget-object v0, Lpdh;->a:Lpdh;

    .line 2
    .line 3
    const-string v1, "doProcessMetrics"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/inlinesuggestion/InlineSuggestionMetricsProcessorHelper"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    const-string v4, "InlineSuggestionMetricsProcessorHelper.java"

    .line 9
    .line 10
    if-ne v0, p1, :cond_2

    .line 11
    .line 12
    const/4 p1, 0x1

    .line 13
    aget-object v5, p2, p1

    .line 14
    .line 15
    if-nez v5, :cond_0

    .line 16
    .line 17
    sget-object p0, Lpde;->f:Lxhg;

    .line 18
    .line 19
    sget-object p1, Lood;->a:Lood;

    .line 20
    .line 21
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const/16 p1, 0x1c

    .line 26
    .line 27
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    check-cast p0, Lxhd;

    .line 32
    .line 33
    const-string p1, "the 1th argument is null!"

    .line 34
    .line 35
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object p0, p0, Lpde;->g:Lpdd;

    .line 40
    .line 41
    aget-object p2, p2, v3

    .line 42
    .line 43
    check-cast p2, Ljava/lang/String;

    .line 44
    .line 45
    check-cast v5, Ljava/lang/Number;

    .line 46
    .line 47
    invoke-virtual {v5}, Ljava/lang/Number;->intValue()I

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz p2, :cond_1

    .line 52
    .line 53
    sget-object v2, Lpdd;->a:Lwze;

    .line 54
    .line 55
    invoke-virtual {v2, p2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    move-result-object p2

    .line 59
    check-cast p2, Ljava/lang/String;

    .line 60
    .line 61
    if-eqz p2, :cond_1

    .line 62
    .line 63
    iget-object v0, v0, Lpdh;->b:Ljava/lang/String;

    .line 64
    .line 65
    new-instance v2, Ljava/lang/StringBuilder;

    .line 66
    .line 67
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 68
    .line 69
    .line 70
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 71
    .line 72
    .line 73
    const/16 v0, 0x2e

    .line 74
    .line 75
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 76
    .line 77
    .line 78
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p2

    .line 85
    iget-object p0, p0, Lpdd;->b:Lqhs;

    .line 86
    .line 87
    invoke-interface {p0, p2, v1}, Lqhs;->d(Ljava/lang/String;I)V

    .line 88
    .line 89
    .line 90
    :cond_1
    move v3, p1

    .line 91
    goto :goto_0

    .line 92
    :cond_2
    sget-object p0, Lpde;->f:Lxhg;

    .line 93
    .line 94
    sget-object p2, Lood;->a:Lood;

    .line 95
    .line 96
    invoke-virtual {p0, p2}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    const/16 p2, 0x22

    .line 101
    .line 102
    invoke-interface {p0, v2, v1, p2, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Lxhd;

    .line 107
    .line 108
    const-string p2, "unhandled metricsType: %s"

    .line 109
    .line 110
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    :goto_0
    return v3
.end method
