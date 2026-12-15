.class public final Lfop;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lokk;
.implements Lojl;


# static fields
.field public static final a:Lj$/time/Duration;

.field private static final f:Lj$/time/Duration;

.field private static final g:Lj$/time/Duration;

.field private static final h:Lomh;


# instance fields
.field public final b:Lqhw;

.field public final c:Lmph;

.field public d:Lqzm;

.field public e:Lj$/time/Instant;

.field private final i:Lqhs;

.field private j:Lqzm;

.field private k:Lj$/time/Instant;

.field private l:Lfor;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-wide/16 v0, 0x5dc

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofMillis(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lfop;->f:Lj$/time/Duration;

    .line 8
    .line 9
    const-wide/16 v0, 0x5

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lfop;->g:Lj$/time/Duration;

    .line 16
    .line 17
    const-wide/16 v0, 0x1

    .line 18
    .line 19
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lfop;->a:Lj$/time/Duration;

    .line 24
    .line 25
    const-string v0, "apostrophe_behavior_promo_feature_launch_timestamp"

    .line 26
    .line 27
    const-wide v1, 0x19c01e65c00L

    .line 28
    .line 29
    .line 30
    .line 31
    .line 32
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    sput-object v0, Lfop;->h:Lomh;

    .line 37
    .line 38
    return-void
.end method

.method public constructor <init>(Lqhw;Lqhs;Lmph;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfop;->b:Lqhw;

    .line 5
    .line 6
    iput-object p2, p0, Lfop;->i:Lqhs;

    .line 7
    .line 8
    iput-object p3, p0, Lfop;->c:Lmph;

    .line 9
    .line 10
    return-void
.end method

.method private final e()Z
    .locals 6

    .line 1
    invoke-virtual {p0}, Lfop;->b()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-nez v0, :cond_1

    .line 7
    .line 8
    invoke-static {}, Lpjh;->be()J

    .line 9
    .line 10
    .line 11
    move-result-wide v2

    .line 12
    const-wide/16 v4, 0x0

    .line 13
    .line 14
    cmp-long v0, v2, v4

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    sget-object v0, Lfop;->h:Lomh;

    .line 19
    .line 20
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Ljava/lang/Long;

    .line 25
    .line 26
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 27
    .line 28
    .line 29
    move-result-wide v4

    .line 30
    cmp-long v0, v2, v4

    .line 31
    .line 32
    if-ltz v0, :cond_0

    .line 33
    .line 34
    const/4 v0, 0x4

    .line 35
    invoke-virtual {p0, v0}, Lfop;->c(I)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    const/4 v1, 0x1

    .line 40
    :cond_1
    :goto_0
    return v1
.end method


# virtual methods
.method public final b()I
    .locals 2

    .line 1
    iget-object p0, p0, Lfop;->j:Lqzm;

    .line 2
    .line 3
    const v0, 0x7f1408f6

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-virtual {p0, v0, v1}, Lcgm;->l(II)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public final c(I)V
    .locals 1

    .line 1
    iget-object p0, p0, Lfop;->j:Lqzm;

    .line 2
    .line 3
    const v0, 0x7f1408f6

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0, p1}, Lcgm;->r(II)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final fH(Lpho;Landroid/view/inputmethod/EditorInfo;ZLjava/util/Map;Lojw;)Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic ga()V
    .locals 0

    .line 1
    return-void
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p2, "ApostropheBehaviorPromoModule.onCreate"

    .line 2
    .line 3
    invoke-static {p2}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p2, 0x0

    .line 7
    :try_start_0
    invoke-static {p1, p2}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    iput-object p2, p0, Lfop;->j:Lqzm;

    .line 12
    .line 13
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    iput-object p1, p0, Lfop;->d:Lqzm;

    .line 18
    .line 19
    new-instance p1, Lfor;

    .line 20
    .line 21
    iget-object p2, p0, Lfop;->i:Lqhs;

    .line 22
    .line 23
    invoke-direct {p1, p2}, Lfor;-><init>(Lqhs;)V

    .line 24
    .line 25
    .line 26
    iput-object p1, p0, Lfop;->l:Lfor;

    .line 27
    .line 28
    iget-object p0, p0, Lfop;->b:Lqhw;

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lqhw;->a(Lqhv;)Lqhw;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 31
    .line 32
    .line 33
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :catchall_0
    move-exception p0

    .line 38
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 39
    .line 40
    .line 41
    throw p0
.end method

.method public final gc()V
    .locals 2

    .line 1
    const-string v0, "ApostropheBehaviorPromoModule.onDestroy"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lfop;->l:Lfor;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lfop;->b:Lqhw;

    .line 11
    .line 12
    invoke-virtual {v0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-interface {v1, v0}, Lqhw;->c(Ljava/lang/Class;)Lqhw;

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-object v0, p0, Lfop;->l:Lfor;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 23
    .line 24
    .line 25
    return-void

    .line 26
    :catchall_0
    move-exception p0

    .line 27
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 28
    .line 29
    .line 30
    throw p0
.end method

.method public final synthetic gd(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic ge()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final synthetic gk(Lpho;Landroid/view/inputmethod/EditorInfo;)J
    .locals 0

    .line 1
    const-wide/16 p0, 0x0

    .line 2
    .line 3
    return-wide p0
.end method

.method public final synthetic gy(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hD(Lpho;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hE()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic hF()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic hG(Loki;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic hH()V
    .locals 0

    .line 1
    return-void
.end method

.method public final hp()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic k(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 8

    .line 1
    invoke-virtual {p1}, Lojj;->a()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, -0x27e6

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    const/4 v3, 0x0

    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    if-eqz p1, :cond_8

    .line 16
    .line 17
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 18
    .line 19
    instance-of v0, p1, Lqey;

    .line 20
    .line 21
    if-eqz v0, :cond_8

    .line 22
    .line 23
    check-cast p1, Lqey;

    .line 24
    .line 25
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 26
    .line 27
    instance-of v0, p1, Ljava/lang/CharSequence;

    .line 28
    .line 29
    if-eqz v0, :cond_8

    .line 30
    .line 31
    check-cast p1, Ljava/lang/CharSequence;

    .line 32
    .line 33
    const-string v0, "\'"

    .line 34
    .line 35
    invoke-static {p1, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-eqz p1, :cond_8

    .line 40
    .line 41
    iget-object p1, p0, Lfop;->b:Lqhw;

    .line 42
    .line 43
    sget-object v0, Lfot;->a:Lfot;

    .line 44
    .line 45
    new-array v1, v3, [Ljava/lang/Object;

    .line 46
    .line 47
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    iget-object p1, p0, Lfop;->c:Lmph;

    .line 51
    .line 52
    invoke-interface {p1}, Lmph;->e()Lj$/time/Instant;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    iput-object p1, p0, Lfop;->k:Lj$/time/Instant;

    .line 57
    .line 58
    return v2

    .line 59
    :cond_0
    iget-object v0, p0, Lfop;->k:Lj$/time/Instant;

    .line 60
    .line 61
    if-eqz v0, :cond_7

    .line 62
    .line 63
    iget-object v1, p0, Lfop;->c:Lmph;

    .line 64
    .line 65
    invoke-interface {v1}, Lmph;->e()Lj$/time/Instant;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    sget-object v4, Lfop;->g:Lj$/time/Duration;

    .line 70
    .line 71
    invoke-virtual {v0, v4}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-virtual {v1, v4}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    const/4 v5, 0x0

    .line 80
    const/4 v6, 0x4

    .line 81
    if-nez v4, :cond_5

    .line 82
    .line 83
    iget v4, p1, Lojj;->w:I

    .line 84
    .line 85
    if-eq v4, v6, :cond_5

    .line 86
    .line 87
    invoke-virtual {p1}, Lojj;->a()I

    .line 88
    .line 89
    .line 90
    move-result v4

    .line 91
    sget-object v7, Lqfa;->a:Lqez;

    .line 92
    .line 93
    invoke-static {v4}, Lqez;->e(I)Z

    .line 94
    .line 95
    .line 96
    move-result v7

    .line 97
    if-nez v7, :cond_5

    .line 98
    .line 99
    if-lez v4, :cond_1

    .line 100
    .line 101
    invoke-static {v4}, Lqfa;->b(I)Z

    .line 102
    .line 103
    .line 104
    move-result v7

    .line 105
    if-eqz v7, :cond_5

    .line 106
    .line 107
    :cond_1
    const/16 v7, -0x2722

    .line 108
    .line 109
    if-eq v4, v7, :cond_5

    .line 110
    .line 111
    const/16 v7, -0x272c

    .line 112
    .line 113
    if-eq v4, v7, :cond_5

    .line 114
    .line 115
    const/16 v7, -0x272d

    .line 116
    .line 117
    if-eq v4, v7, :cond_5

    .line 118
    .line 119
    invoke-virtual {p1}, Lojj;->a()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    const/16 v7, -0x272e

    .line 124
    .line 125
    if-eq v4, v7, :cond_2

    .line 126
    .line 127
    invoke-virtual {p1}, Lojj;->a()I

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    const/16 v7, -0x2714

    .line 132
    .line 133
    if-ne v4, v7, :cond_7

    .line 134
    .line 135
    :cond_2
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    if-eqz p1, :cond_7

    .line 140
    .line 141
    iget-object p1, p1, Lqey;->e:Ljava/lang/Object;

    .line 142
    .line 143
    sget-object v4, Lqge;->a:Lxhg;

    .line 144
    .line 145
    invoke-static {p1}, Lqev;->q(Ljava/lang/Object;)Lqge;

    .line 146
    .line 147
    .line 148
    move-result-object p1

    .line 149
    sget-object v4, Lqge;->d:Lqge;

    .line 150
    .line 151
    if-ne p1, v4, :cond_7

    .line 152
    .line 153
    sget-object p1, Lfop;->f:Lj$/time/Duration;

    .line 154
    .line 155
    invoke-virtual {v0, p1}, Lj$/time/Instant;->plus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    invoke-virtual {v1, p1}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 160
    .line 161
    .line 162
    move-result p1

    .line 163
    if-nez p1, :cond_3

    .line 164
    .line 165
    iget-object p1, p0, Lfop;->b:Lqhw;

    .line 166
    .line 167
    sget-object v0, Lfot;->b:Lfot;

    .line 168
    .line 169
    new-array v1, v3, [Ljava/lang/Object;

    .line 170
    .line 171
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 172
    .line 173
    .line 174
    :cond_3
    invoke-direct {p0}, Lfop;->e()Z

    .line 175
    .line 176
    .line 177
    move-result p1

    .line 178
    if-eqz p1, :cond_4

    .line 179
    .line 180
    invoke-static {}, Lnrp;->I()Loyq;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    const-string v0, "apostrophe_behavior_promo_banner"

    .line 185
    .line 186
    invoke-virtual {p1, v0}, Loyq;->s(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    const v0, 0x7f0e0073

    .line 190
    .line 191
    .line 192
    invoke-virtual {p1, v0}, Loyq;->A(I)V

    .line 193
    .line 194
    .line 195
    new-instance v0, Lffj;

    .line 196
    .line 197
    invoke-direct {v0, p0, v6}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 198
    .line 199
    .line 200
    iput-object v0, p1, Loyq;->b:Loyy;

    .line 201
    .line 202
    new-instance v0, Lfll;

    .line 203
    .line 204
    const/16 v1, 0xe

    .line 205
    .line 206
    invoke-direct {v0, p0, v1}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 207
    .line 208
    .line 209
    iput-object v0, p1, Loyq;->k:Ljava/lang/Runnable;

    .line 210
    .line 211
    new-instance v0, Lfbg;

    .line 212
    .line 213
    const/16 v1, 0x10

    .line 214
    .line 215
    invoke-direct {v0, p0, v1}, Lfbg;-><init>(Ljava/lang/Object;I)V

    .line 216
    .line 217
    .line 218
    iput-object v0, p1, Loyq;->j:Ljava/util/function/Consumer;

    .line 219
    .line 220
    invoke-virtual {p1, v2}, Loyq;->l(Z)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {p1, v2}, Loyq;->m(Z)V

    .line 224
    .line 225
    .line 226
    invoke-virtual {p1}, Loyq;->a()Loyz;

    .line 227
    .line 228
    .line 229
    move-result-object p1

    .line 230
    invoke-static {p1}, Loyi;->a(Loyz;)V

    .line 231
    .line 232
    .line 233
    :cond_4
    iput-object v5, p0, Lfop;->k:Lj$/time/Instant;

    .line 234
    .line 235
    goto :goto_0

    .line 236
    :cond_5
    invoke-direct {p0}, Lfop;->e()Z

    .line 237
    .line 238
    .line 239
    move-result p1

    .line 240
    if-eqz p1, :cond_6

    .line 241
    .line 242
    invoke-virtual {p0, v6}, Lfop;->c(I)V

    .line 243
    .line 244
    .line 245
    :cond_6
    iput-object v5, p0, Lfop;->k:Lj$/time/Instant;

    .line 246
    .line 247
    :cond_7
    :goto_0
    move v2, v3

    .line 248
    :cond_8
    return v2
.end method

.method public final n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
