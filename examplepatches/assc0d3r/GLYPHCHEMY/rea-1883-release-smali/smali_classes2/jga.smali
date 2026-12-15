.class public final synthetic Ljga;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Ljgd;

.field public final synthetic b:[F

.field public final synthetic c:I

.field public final synthetic d:F

.field public final synthetic e:Lorm;

.field public final synthetic f:Ljwm;


# direct methods
.method public synthetic constructor <init>(Ljgd;[FIFLorm;Ljwm;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljga;->a:Ljgd;

    .line 5
    .line 6
    iput-object p2, p0, Ljga;->b:[F

    .line 7
    .line 8
    iput p3, p0, Ljga;->c:I

    .line 9
    .line 10
    iput p4, p0, Ljga;->d:F

    .line 11
    .line 12
    iput-object p5, p0, Ljga;->e:Lorm;

    .line 13
    .line 14
    iput-object p6, p0, Ljga;->f:Ljwm;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 9

    .line 1
    iget-object v0, p0, Ljga;->a:Ljgd;

    .line 2
    .line 3
    iget-object v1, v0, Ljgd;->e:Lqhw;

    .line 4
    .line 5
    check-cast p1, Lwyx;

    .line 6
    .line 7
    sget-object v2, Lgyr;->ac:Lgyr;

    .line 8
    .line 9
    invoke-interface {v1, v2}, Lqhw;->e(Lqif;)Lqib;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object v2, v0, Ljgd;->b:Lmph;

    .line 14
    .line 15
    invoke-interface {v2}, Lmph;->e()Lj$/time/Instant;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    iget v4, p0, Ljga;->c:I

    .line 20
    .line 21
    if-gtz v4, :cond_0

    .line 22
    .line 23
    sget-object p1, Lxed;->a:Lwyx;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget v5, p0, Ljga;->d:F

    .line 27
    .line 28
    iget-object v6, p0, Ljga;->b:[F

    .line 29
    .line 30
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 31
    .line 32
    .line 33
    move-result-object p1

    .line 34
    new-instance v7, Livj;

    .line 35
    .line 36
    const/16 v8, 0xb

    .line 37
    .line 38
    invoke-direct {v7, v6, v8}, Livj;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    invoke-interface {p1, v7}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    new-instance v6, Lhsq;

    .line 46
    .line 47
    const/4 v7, 0x3

    .line 48
    invoke-direct {v6, v5, v7}, Lhsq;-><init>(FI)V

    .line 49
    .line 50
    .line 51
    invoke-interface {p1, v6}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-static {}, Lj$/util/Map$Entry$-CC;->comparingByValue()Ljava/util/Comparator;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    invoke-static {v4, v5}, Lswq;->o(ILjava/util/Comparator;)Lj$/util/stream/Collector;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    invoke-interface {p1, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    check-cast p1, Ljava/util/List;

    .line 68
    .line 69
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    new-instance v4, Ljae;

    .line 74
    .line 75
    const/16 v5, 0x14

    .line 76
    .line 77
    invoke-direct {v4, v5}, Ljae;-><init>(I)V

    .line 78
    .line 79
    .line 80
    invoke-interface {p1, v4}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    sget-object v4, Lwwd;->a:Lj$/util/stream/Collector;

    .line 85
    .line 86
    invoke-interface {p1, v4}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Lwyx;

    .line 91
    .line 92
    :goto_0
    iget-object v4, p0, Ljga;->e:Lorm;

    .line 93
    .line 94
    invoke-interface {v2}, Lmph;->e()Lj$/time/Instant;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    invoke-static {v3, v2}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 103
    .line 104
    .line 105
    iget-object v2, v0, Ljgd;->f:Lorm;

    .line 106
    .line 107
    if-ne v4, v2, :cond_1

    .line 108
    .line 109
    iget-object p0, p0, Ljga;->f:Ljwm;

    .line 110
    .line 111
    iget-object v0, v0, Ljgd;->d:Ljava/util/Map;

    .line 112
    .line 113
    invoke-interface {v0, p0, p1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    :cond_1
    invoke-interface {v1}, Lqib;->b()V

    .line 117
    .line 118
    .line 119
    return-object p1
.end method
