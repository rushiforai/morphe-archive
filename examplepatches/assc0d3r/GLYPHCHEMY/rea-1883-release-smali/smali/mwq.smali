.class public final Lmwq;
.super Lojv;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lj$/time/Duration;

.field public static final c:Lj$/time/Duration;

.field public static final d:Lj$/time/Duration;

.field public static final e:Lj$/time/Duration;

.field private static final p:Lj$/time/Duration;


# instance fields
.field public final f:Lsfv;

.field public final g:Lycf;

.field public final h:Lycf;

.field public i:Lycb;

.field public j:Lycb;

.field public k:Lycb;

.field public l:Lmwa;

.field public m:Lj$/time/Instant;

.field public n:Lj$/time/Instant;

.field public o:Lj$/time/Instant;

.field private final q:Lojl;

.field private r:Lmvl;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accesspoint/hint/AccessPointsCustomizationHintHandlerModule"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmwq;->a:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1e

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lmwq;->b:Lj$/time/Duration;

    .line 16
    .line 17
    const-wide/16 v0, 0x2

    .line 18
    .line 19
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lmwq;->p:Lj$/time/Duration;

    .line 24
    .line 25
    const-wide/16 v0, 0x64

    .line 26
    .line 27
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    sput-object v2, Lmwq;->c:Lj$/time/Duration;

    .line 32
    .line 33
    const-wide/16 v2, 0x5

    .line 34
    .line 35
    invoke-static {v2, v3}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    sput-object v2, Lmwq;->d:Lj$/time/Duration;

    .line 40
    .line 41
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    sput-object v0, Lmwq;->e:Lj$/time/Duration;

    .line 46
    .line 47
    return-void
.end method

.method public constructor <init>(Lsfv;Lycf;Lycf;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Lojv;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmwf;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lmwf;-><init>(Lmwq;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmwq;->q:Lojl;

    .line 10
    .line 11
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 12
    .line 13
    iput-object v0, p0, Lmwq;->n:Lj$/time/Instant;

    .line 14
    .line 15
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 16
    .line 17
    iput-object v0, p0, Lmwq;->o:Lj$/time/Instant;

    .line 18
    .line 19
    iput-object p1, p0, Lmwq;->f:Lsfv;

    .line 20
    .line 21
    iput-object p2, p0, Lmwq;->g:Lycf;

    .line 22
    .line 23
    iput-object p3, p0, Lmwq;->h:Lycf;

    .line 24
    .line 25
    return-void
.end method

.method static bridge synthetic A(Lmwq;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmwq;->j:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method static bridge synthetic B(Lmwq;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmwq;->i:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method static bridge synthetic C(Lmwq;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lmwq;->k:Lycb;

    .line 3
    .line 4
    return-void
.end method

.method public static e(Lsfv;)Lycb;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lsfv;->b()Lsgf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "access_point_customization_hint"

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Lsgf;->b(Ljava/lang/String;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method


# virtual methods
.method protected final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmwq;->o:Lj$/time/Instant;

    .line 2
    .line 3
    sget-object v1, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lj$/time/Instant;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lojv;->hp()V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 4

    .line 1
    invoke-super/range {p0 .. p5}, Lojv;->fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    iput-object p1, p0, Lmwq;->o:Lj$/time/Instant;

    .line 9
    .line 10
    iget-object p2, p0, Lmwq;->n:Lj$/time/Instant;

    .line 11
    .line 12
    sget-object p4, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 13
    .line 14
    invoke-virtual {p2, p4}, Lj$/time/Instant;->equals(Ljava/lang/Object;)Z

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    if-eqz p2, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    invoke-static {p2}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    const-string p4, "access_points_customization_hint_first_activated_time"

    .line 29
    .line 30
    const-wide/16 v0, 0x0

    .line 31
    .line 32
    invoke-virtual {p2, p4, v0, v1}, Lcgm;->c(Ljava/lang/String;J)J

    .line 33
    .line 34
    .line 35
    move-result-wide v2

    .line 36
    cmp-long p5, v2, v0

    .line 37
    .line 38
    if-gtz p5, :cond_0

    .line 39
    .line 40
    iput-object p1, p0, Lmwq;->n:Lj$/time/Instant;

    .line 41
    .line 42
    invoke-virtual {p1}, Lj$/time/Instant;->toEpochMilli()J

    .line 43
    .line 44
    .line 45
    move-result-wide v0

    .line 46
    invoke-virtual {p2, p4, v0, v1}, Lcgm;->h(Ljava/lang/String;J)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    invoke-static {v2, v3}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    iput-object p1, p0, Lmwq;->n:Lj$/time/Instant;

    .line 55
    .line 56
    :cond_1
    :goto_0
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    iget-object p2, p0, Lmwq;->q:Lojl;

    .line 61
    .line 62
    const/16 p4, 0x63

    .line 63
    .line 64
    invoke-virtual {p1, p2, p4}, Loki;->Y(Lojl;I)V

    .line 65
    .line 66
    .line 67
    if-eqz p3, :cond_2

    .line 68
    .line 69
    new-instance p1, Lmwm;

    .line 70
    .line 71
    invoke-direct {p1, p0}, Lmwm;-><init>(Lmwq;)V

    .line 72
    .line 73
    .line 74
    iput-object p1, p0, Lmwq;->r:Lmvl;

    .line 75
    .line 76
    iget-object p0, p0, Lmwq;->h:Lycf;

    .line 77
    .line 78
    invoke-virtual {p1, p0}, Lmvl;->h(Ljava/util/concurrent/Executor;)V

    .line 79
    .line 80
    .line 81
    :cond_2
    const/4 p0, 0x1

    .line 82
    return p0
.end method

.method public final hp()V
    .locals 2

    .line 1
    invoke-super {p0}, Lojv;->hp()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 5
    .line 6
    iput-object v0, p0, Lmwq;->o:Lj$/time/Instant;

    .line 7
    .line 8
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object v1, p0, Lmwq;->q:Lojl;

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Loki;->ak(Lojl;)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lmwq;->r:Lmvl;

    .line 18
    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-virtual {v0}, Lmvl;->i()V

    .line 22
    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-object v0, p0, Lmwq;->r:Lmvl;

    .line 26
    .line 27
    :cond_0
    invoke-virtual {p0}, Lmwq;->t()V

    .line 28
    .line 29
    .line 30
    invoke-virtual {p0}, Lmwq;->u()V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0}, Lmwq;->v()V

    .line 34
    .line 35
    .line 36
    const/4 v0, 0x0

    .line 37
    invoke-virtual {p0, v0}, Lmwq;->w(Z)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final t()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmwq;->j:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lmwq;->j:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final u()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmwq;->i:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lmwq;->i:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final v()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmwq;->k:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lmwq;->k:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public final w(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lmwq;->l:Lmwa;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lmwa;->a(Z)V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final x(Lmwa;Z)V
    .locals 7

    .line 1
    sget-object v0, Lmwq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x19e

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/accesspoint/hint/AccessPointsCustomizationHintHandlerModule"

    .line 12
    .line 13
    const-string v4, "onCustomizationBannerDismissed"

    .line 14
    .line 15
    const-string v5, "AccessPointsCustomizationHintHandlerModule.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    const-string v2, "The customization banner is dismissed: accept is %b"

    .line 24
    .line 25
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 26
    .line 27
    .line 28
    move-result-object v6

    .line 29
    invoke-interface {v1, v2, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Lmwq;->l:Lmwa;

    .line 33
    .line 34
    if-ne v1, p1, :cond_2

    .line 35
    .line 36
    const/4 p1, 0x0

    .line 37
    iput-object p1, p0, Lmwq;->l:Lmwa;

    .line 38
    .line 39
    iget-object v1, p0, Lmwq;->m:Lj$/time/Instant;

    .line 40
    .line 41
    iput-object p1, p0, Lmwq;->m:Lj$/time/Instant;

    .line 42
    .line 43
    if-eqz p2, :cond_0

    .line 44
    .line 45
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    check-cast p1, Lxhd;

    .line 50
    .line 51
    const/16 p2, 0x1a7

    .line 52
    .line 53
    invoke-interface {p1, v3, v4, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lxhd;

    .line 58
    .line 59
    const-string p2, "The banner is accepted, don\'t show the banner forever"

    .line 60
    .line 61
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0}, Lmwq;->z()V

    .line 65
    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_0
    if-eqz v1, :cond_2

    .line 69
    .line 70
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    invoke-static {v1, p1}, Lj$/time/Duration;->between(Lj$/time/temporal/Temporal;Lj$/time/temporal/Temporal;)Lj$/time/Duration;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    sget-object p2, Lmwq;->p:Lj$/time/Duration;

    .line 79
    .line 80
    invoke-virtual {p1, p2}, Lj$/time/Duration;->compareTo(Lj$/time/Duration;)I

    .line 81
    .line 82
    .line 83
    move-result p1

    .line 84
    if-ltz p1, :cond_1

    .line 85
    .line 86
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Lxhd;

    .line 91
    .line 92
    const/16 p2, 0x1b0

    .line 93
    .line 94
    invoke-interface {p1, v3, v4, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    check-cast p1, Lxhd;

    .line 99
    .line 100
    const-string p2, "Banner is shown for enough time, don\'t show the banner forever"

    .line 101
    .line 102
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {p0}, Lmwq;->z()V

    .line 106
    .line 107
    .line 108
    goto :goto_0

    .line 109
    :cond_1
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    check-cast p1, Lxhd;

    .line 114
    .line 115
    const/16 p2, 0x1b4

    .line 116
    .line 117
    invoke-interface {p1, v3, v4, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    check-cast p1, Lxhd;

    .line 122
    .line 123
    const-string p2, "Banner is shown in short time"

    .line 124
    .line 125
    invoke-interface {p1, p2}, Lxhd;->t(Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    iget-object p1, p0, Lmwq;->f:Lsfv;

    .line 129
    .line 130
    invoke-static {p1}, Lmwq;->e(Lsfv;)Lycb;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    new-instance p2, Lkka;

    .line 135
    .line 136
    const/4 v0, 0x7

    .line 137
    invoke-direct {p2, v0}, Lkka;-><init>(I)V

    .line 138
    .line 139
    .line 140
    sget-object v0, Lyav;->a:Lyav;

    .line 141
    .line 142
    invoke-static {p1, p2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    new-instance p2, Lmwh;

    .line 147
    .line 148
    invoke-direct {p2, p0}, Lmwh;-><init>(Lmwq;)V

    .line 149
    .line 150
    .line 151
    invoke-static {p1, p2, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 152
    .line 153
    .line 154
    :cond_2
    :goto_0
    return-void
.end method

.method public final y(Lmwa;Z)V
    .locals 4

    .line 1
    iget-object v0, p0, Lmwq;->l:Lmwa;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    sget-object p1, Lmwq;->a:Lxhg;

    .line 6
    .line 7
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    check-cast p1, Lxhd;

    .line 12
    .line 13
    const/16 v0, 0x195

    .line 14
    .line 15
    const-string v1, "AccessPointsCustomizationHintHandlerModule.java"

    .line 16
    .line 17
    const-string v2, "com/google/android/libraries/inputmethod/accesspoint/hint/AccessPointsCustomizationHintHandlerModule"

    .line 18
    .line 19
    const-string v3, "onCustomizationBannerShown"

    .line 20
    .line 21
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Lxhd;

    .line 26
    .line 27
    const-string v0, "The customization banner is shown"

    .line 28
    .line 29
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iput-object p1, p0, Lmwq;->m:Lj$/time/Instant;

    .line 37
    .line 38
    if-eqz p2, :cond_0

    .line 39
    .line 40
    iget-object p0, p0, Lmwq;->f:Lsfv;

    .line 41
    .line 42
    invoke-virtual {p0}, Lsfv;->b()Lsgf;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    const-string p1, "access_point_customization_hint"

    .line 47
    .line 48
    invoke-virtual {p0, p1}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 49
    .line 50
    .line 51
    :cond_0
    return-void
.end method

.method public final z()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lojv;->ah()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lojv;->af()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-static {p0}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const-string v0, "stop_showing_access_points_customization_hint"

    .line 16
    .line 17
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {p0, v0, v1}, Lqzm;->U(Ljava/lang/String;Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method
