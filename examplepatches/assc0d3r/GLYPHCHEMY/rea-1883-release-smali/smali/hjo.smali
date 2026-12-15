.class public Lhjo;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lphq;

.field public final c:Lqhw;

.field public d:Lwyx;

.field public e:Z

.field private final f:Lmvh;

.field private final g:Lphm;

.field private final h:Lomf;

.field private final i:Lqpd;

.field private final j:Lndy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/handwritingpromo/HandwritingPromoExtension"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhjo;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lphq;Lqhw;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lhjl;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lhjl;-><init>(Lhjo;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lhjo;->g:Lphm;

    .line 10
    .line 11
    new-instance v0, Lfhl;

    .line 12
    .line 13
    const/4 v1, 0x6

    .line 14
    invoke-direct {v0, p0, v1}, Lfhl;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lhjo;->h:Lomf;

    .line 18
    .line 19
    new-instance v0, Lgjt;

    .line 20
    .line 21
    const/4 v1, 0x4

    .line 22
    invoke-direct {v0, p0, v1}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 23
    .line 24
    .line 25
    new-instance v1, Lgjt;

    .line 26
    .line 27
    const/4 v2, 0x5

    .line 28
    invoke-direct {v1, p0, v2}, Lgjt;-><init>(Ljava/lang/Object;I)V

    .line 29
    .line 30
    .line 31
    sget-object v2, Lrjb;->a:Lqpc;

    .line 32
    .line 33
    invoke-virtual {v2}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    sget-object v3, Lqpg;->a:Ljava/util/Map;

    .line 38
    .line 39
    new-instance v3, Lqpf;

    .line 40
    .line 41
    const/4 v4, 0x0

    .line 42
    invoke-direct {v3, v4, v0, v1, v2}, Lqpf;-><init>(ZLjava/lang/Runnable;Ljava/lang/Runnable;Ljava/lang/Class;)V

    .line 43
    .line 44
    .line 45
    iput-object v3, p0, Lhjo;->i:Lqpd;

    .line 46
    .line 47
    sget-object v0, Lxed;->a:Lwyx;

    .line 48
    .line 49
    iput-object v0, p0, Lhjo;->d:Lwyx;

    .line 50
    .line 51
    invoke-static {}, Lmvd;->c()Lmuy;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    const v1, 0x7f1404a6

    .line 56
    .line 57
    .line 58
    invoke-virtual {p1, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    invoke-virtual {v0, v1}, Lmuy;->l(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    const v1, 0x7f0806bd

    .line 66
    .line 67
    .line 68
    invoke-virtual {v0, v1}, Lmuy;->i(I)V

    .line 69
    .line 70
    .line 71
    const v1, 0x7f140471

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, v1}, Lmuy;->j(I)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v0, v1}, Lmuy;->h(I)V

    .line 78
    .line 79
    .line 80
    new-instance v1, Lbwq;

    .line 81
    .line 82
    const/16 v2, 0x9

    .line 83
    .line 84
    invoke-direct {v1, p0, p3, v2}, Lbwq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v0, v1}, Lmuy;->q(Ljava/lang/Runnable;)V

    .line 88
    .line 89
    .line 90
    new-instance v1, Lhjk;

    .line 91
    .line 92
    invoke-direct {v1, p0, p1}, Lhjk;-><init>(Lhjo;Landroid/content/Context;)V

    .line 93
    .line 94
    .line 95
    iput-object v1, v0, Lmuy;->i:Lmvc;

    .line 96
    .line 97
    invoke-virtual {v0}, Lmuy;->n()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v0}, Lmuy;->a()Lmvd;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    new-instance v0, Lmvh;

    .line 105
    .line 106
    iget-object v1, p1, Lmvd;->b:Ljava/lang/String;

    .line 107
    .line 108
    new-instance v2, Llhc;

    .line 109
    .line 110
    const/4 v3, 0x0

    .line 111
    invoke-direct {v2, v3}, Llhc;-><init>([B)V

    .line 112
    .line 113
    .line 114
    const/4 v3, 0x2

    .line 115
    invoke-virtual {v2, v3, p1}, Llhc;->i(ILmvd;)V

    .line 116
    .line 117
    .line 118
    invoke-direct {v0, v4, v1, v2}, Lmvh;-><init>(ILjava/lang/String;Llhc;)V

    .line 119
    .line 120
    .line 121
    iput-object v0, p0, Lhjo;->f:Lmvh;

    .line 122
    .line 123
    iput-object p2, p0, Lhjo;->b:Lphq;

    .line 124
    .line 125
    new-instance p1, Lhjn;

    .line 126
    .line 127
    invoke-direct {p1, p0}, Lhjn;-><init>(Lhjo;)V

    .line 128
    .line 129
    .line 130
    iput-object p1, p0, Lhjo;->j:Lndy;

    .line 131
    .line 132
    iput-object p3, p0, Lhjo;->c:Lqhw;

    .line 133
    .line 134
    return-void
.end method

.method public static e(Ljava/util/List;)Lwyx;
    .locals 8

    .line 1
    :try_start_0
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lfdt;

    .line 6
    .line 7
    const/4 v2, 0x6

    .line 8
    invoke-direct {v1, v2}, Lfdt;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sget-object v1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 16
    .line 17
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lwyx;
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :catch_0
    move-exception v0

    .line 25
    move-object v7, v0

    .line 26
    sget-object v0, Lhjo;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    const/16 v5, 0x154

    .line 33
    .line 34
    const-string v6, "HandwritingPromoExtension.java"

    .line 35
    .line 36
    const-string v1, "Failed to parse handwriting promo enabled language tag list: %s."

    .line 37
    .line 38
    const-string v3, "com/google/android/apps/inputmethod/libs/handwritingpromo/HandwritingPromoExtension"

    .line 39
    .line 40
    const-string v4, "parseLanguageTags"

    .line 41
    .line 42
    move-object v2, p0

    .line 43
    invoke-static/range {v0 .. v7}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 44
    .line 45
    .line 46
    sget-object v0, Lxed;->a:Lwyx;

    .line 47
    .line 48
    :goto_0
    return-object v0
.end method

.method public static t(Lskw;)Ljava/lang/String;
    .locals 1

    .line 1
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "handwriting_promo_last_used_time_"

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public static u(Landroid/content/Context;Lskw;)V
    .locals 2

    .line 1
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p1}, Lhjo;->t(Lskw;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 14
    .line 15
    .line 16
    move-result-wide v0

    .line 17
    invoke-virtual {p0, p1, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method private final w(Z)V
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    shl-int/2addr v0, p1

    .line 3
    iget-object v1, p0, Lhjo;->f:Lmvh;

    .line 4
    .line 5
    invoke-virtual {v1, v0}, Lmvh;->b(I)V

    .line 6
    .line 7
    .line 8
    if-eqz p1, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Lhjo;->c:Lqhw;

    .line 11
    .line 12
    sget-object p1, Lhjq;->a:Lhjq;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    new-array v0, v0, [Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {p0, p1, v0}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 2

    .line 1
    sget-object v0, Lhjp;->a:Lona;

    .line 2
    .line 3
    iget-object v1, p0, Lhjo;->h:Lomf;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lona;->k(Lomf;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lhjo;->g:Lphm;

    .line 9
    .line 10
    invoke-virtual {v0}, Lphm;->f()V

    .line 11
    .line 12
    .line 13
    iget-object v0, p0, Lhjo;->j:Lndy;

    .line 14
    .line 15
    invoke-virtual {v0}, Lndy;->h()V

    .line 16
    .line 17
    .line 18
    iget-object v0, p0, Lhjo;->i:Lqpd;

    .line 19
    .line 20
    invoke-virtual {v0}, Lqpd;->g()V

    .line 21
    .line 22
    .line 23
    sget-object v0, Lxed;->a:Lwyx;

    .line 24
    .line 25
    iput-object v0, p0, Lhjo;->d:Lwyx;

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    iput-boolean v0, p0, Lhjo;->e:Z

    .line 29
    .line 30
    invoke-direct {p0, v0}, Lhjo;->w(Z)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 0

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-interface {p1}, Lpho;->i()Lskw;

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Lhjo;->v()V

    .line 8
    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    return p0
.end method

.method public final hp()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhjo;->v()V

    .line 2
    .line 3
    .line 4
    invoke-super {p0}, Lojv;->hp()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final if()V
    .locals 2

    .line 1
    sget-object v0, Lhjp;->a:Lona;

    .line 2
    .line 3
    invoke-virtual {v0}, Lona;->l()Laayi;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Labaq;

    .line 8
    .line 9
    iget-object v1, v1, Labaq;->b:Laaxu;

    .line 10
    .line 11
    invoke-static {v1}, Lhjo;->e(Ljava/util/List;)Lwyx;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iput-object v1, p0, Lhjo;->d:Lwyx;

    .line 16
    .line 17
    iget-object v1, p0, Lhjo;->j:Lndy;

    .line 18
    .line 19
    invoke-virtual {v1}, Lndy;->g()V

    .line 20
    .line 21
    .line 22
    iget-object v1, p0, Lhjo;->h:Lomf;

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Lona;->i(Lomf;)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lhjo;->g:Lphm;

    .line 28
    .line 29
    sget-object v1, Lnqi;->b:Lnqi;

    .line 30
    .line 31
    invoke-virtual {v0, v1}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Lhjo;->i:Lqpd;

    .line 35
    .line 36
    sget-object v0, Lnqi;->a:Lnqi;

    .line 37
    .line 38
    invoke-virtual {p0, v0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final v()V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lhjo;->e:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    iget-object v0, p0, Lojv;->O:Lpho;

    .line 7
    .line 8
    iget-object v2, p0, Lhjo;->d:Lwyx;

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    const-string v3, "handwriting"

    .line 13
    .line 14
    invoke-interface {v0}, Lpho;->q()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-nez v3, :cond_1

    .line 23
    .line 24
    invoke-interface {v0}, Lpho;->h()Lskw;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    invoke-virtual {v3, v2}, Lskw;->i(Ljava/util/Collection;)Lskw;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    if-eqz v2, :cond_1

    .line 33
    .line 34
    invoke-interface {v0}, Lpho;->a()Landroid/content/Context;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    invoke-static {v2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    invoke-interface {v0}, Lpho;->i()Lskw;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-static {v0}, Lhjo;->t(Lskw;)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    const-wide/16 v3, 0x0

    .line 51
    .line 52
    invoke-virtual {v2, v0, v3, v4}, Lcgm;->c(Ljava/lang/String;J)J

    .line 53
    .line 54
    .line 55
    move-result-wide v5

    .line 56
    cmp-long v0, v5, v3

    .line 57
    .line 58
    const/4 v2, 0x1

    .line 59
    if-lez v0, :cond_0

    .line 60
    .line 61
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 66
    .line 67
    .line 68
    move-result-wide v3

    .line 69
    sub-long/2addr v3, v5

    .line 70
    sget-object v0, Lhjp;->c:Lomh;

    .line 71
    .line 72
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    check-cast v0, Ljava/lang/Long;

    .line 77
    .line 78
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 79
    .line 80
    .line 81
    move-result-wide v5

    .line 82
    invoke-static {v5, v6}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    invoke-virtual {v0}, Lj$/time/Duration;->toMillis()J

    .line 87
    .line 88
    .line 89
    move-result-wide v5

    .line 90
    cmp-long v0, v3, v5

    .line 91
    .line 92
    if-gez v0, :cond_1

    .line 93
    .line 94
    :cond_0
    move v1, v2

    .line 95
    :cond_1
    invoke-direct {p0, v1}, Lhjo;->w(Z)V

    .line 96
    .line 97
    .line 98
    return-void
.end method
