.class public final Likp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# static fields
.field private static final i:J


# instance fields
.field public final a:Lpac;

.field public final b:Lqhw;

.field public final c:Liko;

.field public final d:Likn;

.field public final e:Likr;

.field public final f:Landroid/content/Context;

.field public g:Z

.field public h:I

.field private final j:Lmph;

.field private final k:Lqjx;

.field private l:Z

.field private m:Z

.field private n:Z

.field private o:J


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 2
    .line 3
    const-wide/16 v0, 0x61a8

    .line 4
    .line 5
    sput-wide v0, Likp;->i:J

    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lqhw;Lpac;ZLmph;Lqjx;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    iput v0, p0, Likp;->h:I

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    iput-boolean v0, p0, Likp;->g:Z

    .line 9
    .line 10
    const-wide/16 v0, 0x0

    .line 11
    .line 12
    iput-wide v0, p0, Likp;->o:J

    .line 13
    .line 14
    iput-object p1, p0, Likp;->f:Landroid/content/Context;

    .line 15
    .line 16
    iput-object p2, p0, Likp;->b:Lqhw;

    .line 17
    .line 18
    iput-object p3, p0, Likp;->a:Lpac;

    .line 19
    .line 20
    new-instance v0, Liko;

    .line 21
    .line 22
    invoke-direct {v0, p3, p2}, Liko;-><init>(Lpac;Lqhw;)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Likp;->c:Liko;

    .line 26
    .line 27
    new-instance p2, Likn;

    .line 28
    .line 29
    invoke-interface {p3}, Lpac;->dB()Lmrd;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-direct {p2, p3, p4, v0}, Likn;-><init>(Lpac;ZLmrd;)V

    .line 34
    .line 35
    .line 36
    iput-object p2, p0, Likp;->d:Likn;

    .line 37
    .line 38
    const/4 p2, 0x0

    .line 39
    iput-boolean p2, p0, Likp;->l:Z

    .line 40
    .line 41
    iput-boolean p2, p0, Likp;->m:Z

    .line 42
    .line 43
    iput-object p5, p0, Likp;->j:Lmph;

    .line 44
    .line 45
    iput-object p6, p0, Likp;->k:Lqjx;

    .line 46
    .line 47
    new-instance p2, Likq;

    .line 48
    .line 49
    invoke-direct {p2}, Likq;-><init>()V

    .line 50
    .line 51
    .line 52
    iput-object p2, p0, Likp;->e:Likr;

    .line 53
    .line 54
    invoke-interface {p2, p1}, Likr;->b(Landroid/content/Context;)V

    .line 55
    .line 56
    .line 57
    return-void
.end method

.method static f(Lmla;Lmkk;)Z
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    const/4 v1, 0x0

    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget p1, p1, Lmkk;->b:I

    .line 6
    .line 7
    and-int/2addr p1, v0

    .line 8
    if-nez p1, :cond_9

    .line 9
    .line 10
    :cond_0
    if-eqz p0, :cond_9

    .line 11
    .line 12
    iget p1, p0, Lmla;->c:I

    .line 13
    .line 14
    invoke-static {p1}, Lkwf;->m(I)I

    .line 15
    .line 16
    .line 17
    move-result p1

    .line 18
    if-eqz p1, :cond_9

    .line 19
    .line 20
    const/4 v2, 0x4

    .line 21
    if-ne p1, v2, :cond_9

    .line 22
    .line 23
    iget p1, p0, Lmla;->b:I

    .line 24
    .line 25
    and-int/2addr p1, v2

    .line 26
    if-eqz p1, :cond_9

    .line 27
    .line 28
    iget-object p1, p0, Lmla;->e:Lmle;

    .line 29
    .line 30
    if-nez p1, :cond_1

    .line 31
    .line 32
    sget-object p1, Lmle;->b:Lmle;

    .line 33
    .line 34
    :cond_1
    iget p1, p1, Lmle;->c:I

    .line 35
    .line 36
    and-int/2addr p1, v2

    .line 37
    iget-object p0, p0, Lmla;->e:Lmle;

    .line 38
    .line 39
    if-eqz p1, :cond_4

    .line 40
    .line 41
    if-nez p0, :cond_2

    .line 42
    .line 43
    sget-object p0, Lmle;->b:Lmle;

    .line 44
    .line 45
    :cond_2
    iget p0, p0, Lmle;->e:I

    .line 46
    .line 47
    invoke-static {p0}, Lmld;->b(I)Lmld;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    if-nez p0, :cond_3

    .line 52
    .line 53
    sget-object p0, Lmld;->a:Lmld;

    .line 54
    .line 55
    :cond_3
    sget-object p1, Lmld;->m:Lmld;

    .line 56
    .line 57
    if-eq p0, p1, :cond_a

    .line 58
    .line 59
    sget-object p1, Lmld;->l:Lmld;

    .line 60
    .line 61
    if-ne p0, p1, :cond_9

    .line 62
    .line 63
    goto :goto_2

    .line 64
    :cond_4
    if-nez p0, :cond_5

    .line 65
    .line 66
    sget-object p1, Lmle;->b:Lmle;

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_5
    move-object p1, p0

    .line 70
    :goto_0
    iget p1, p1, Lmle;->c:I

    .line 71
    .line 72
    and-int/2addr p1, v0

    .line 73
    if-eqz p1, :cond_9

    .line 74
    .line 75
    if-nez p0, :cond_6

    .line 76
    .line 77
    sget-object p1, Lmle;->b:Lmle;

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_6
    move-object p1, p0

    .line 81
    :goto_1
    iget p1, p1, Lmle;->d:I

    .line 82
    .line 83
    const/16 v2, 0x67

    .line 84
    .line 85
    if-eq p1, v2, :cond_7

    .line 86
    .line 87
    const/16 v2, 0x68

    .line 88
    .line 89
    if-ne p1, v2, :cond_9

    .line 90
    .line 91
    :cond_7
    if-nez p0, :cond_8

    .line 92
    .line 93
    sget-object p0, Lmle;->b:Lmle;

    .line 94
    .line 95
    :cond_8
    new-instance p1, Laaxn;

    .line 96
    .line 97
    iget-object p0, p0, Lmle;->f:Laaxl;

    .line 98
    .line 99
    sget-object v2, Lmle;->a:Laaxm;

    .line 100
    .line 101
    invoke-direct {p1, p0, v2}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 102
    .line 103
    .line 104
    sget-object p0, Lmlb;->a:Lmlb;

    .line 105
    .line 106
    invoke-interface {p1, p0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    if-nez p0, :cond_a

    .line 111
    .line 112
    :cond_9
    move v0, v1

    .line 113
    :cond_a
    :goto_2
    return v0
.end method

.method private final h(Lmkt;Limb;Ljava/lang/String;Lmkk;Ljava/lang/String;Ljava/lang/String;ZZLwyx;)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p4

    .line 6
    .line 7
    const/16 v3, 0x8

    .line 8
    .line 9
    const/4 v4, 0x2

    .line 10
    const/4 v5, 0x0

    .line 11
    const/4 v6, 0x6

    .line 12
    const/4 v7, -0x1

    .line 13
    const/4 v8, 0x1

    .line 14
    if-eqz v2, :cond_b

    .line 15
    .line 16
    if-eqz v1, :cond_a

    .line 17
    .line 18
    iget v9, v1, Lmkt;->b:I

    .line 19
    .line 20
    and-int/2addr v9, v8

    .line 21
    if-eqz v9, :cond_a

    .line 22
    .line 23
    iget-object v9, v1, Lmkt;->c:Lmla;

    .line 24
    .line 25
    if-nez v9, :cond_0

    .line 26
    .line 27
    sget-object v9, Lmla;->a:Lmla;

    .line 28
    .line 29
    :cond_0
    iget v9, v9, Lmla;->c:I

    .line 30
    .line 31
    invoke-static {v9}, Lkwf;->m(I)I

    .line 32
    .line 33
    .line 34
    move-result v9

    .line 35
    if-eqz v9, :cond_a

    .line 36
    .line 37
    if-ne v9, v6, :cond_a

    .line 38
    .line 39
    iget-object v9, v1, Lmkt;->c:Lmla;

    .line 40
    .line 41
    if-nez v9, :cond_1

    .line 42
    .line 43
    sget-object v10, Lmla;->a:Lmla;

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    move-object v10, v9

    .line 47
    :goto_0
    iget v10, v10, Lmla;->b:I

    .line 48
    .line 49
    and-int/2addr v10, v3

    .line 50
    if-eqz v10, :cond_a

    .line 51
    .line 52
    if-nez v9, :cond_2

    .line 53
    .line 54
    sget-object v9, Lmla;->a:Lmla;

    .line 55
    .line 56
    :cond_2
    iget-object v9, v9, Lmla;->f:Lmlr;

    .line 57
    .line 58
    if-nez v9, :cond_3

    .line 59
    .line 60
    sget-object v9, Lmlr;->a:Lmlr;

    .line 61
    .line 62
    :cond_3
    iget v9, v9, Lmlr;->c:I

    .line 63
    .line 64
    invoke-static {v9}, Lmlp;->b(I)Lmlp;

    .line 65
    .line 66
    .line 67
    move-result-object v9

    .line 68
    if-nez v9, :cond_4

    .line 69
    .line 70
    sget-object v9, Lmlp;->a:Lmlp;

    .line 71
    .line 72
    :cond_4
    sget-object v10, Lmlp;->h:Lmlp;

    .line 73
    .line 74
    if-ne v9, v10, :cond_a

    .line 75
    .line 76
    iget-object v1, v1, Lmkt;->c:Lmla;

    .line 77
    .line 78
    if-nez v1, :cond_5

    .line 79
    .line 80
    sget-object v9, Lmla;->a:Lmla;

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :cond_5
    move-object v9, v1

    .line 84
    :goto_1
    iget-object v9, v9, Lmla;->f:Lmlr;

    .line 85
    .line 86
    if-nez v9, :cond_6

    .line 87
    .line 88
    sget-object v9, Lmlr;->a:Lmlr;

    .line 89
    .line 90
    :cond_6
    iget v9, v9, Lmlr;->b:I

    .line 91
    .line 92
    and-int/2addr v9, v4

    .line 93
    if-eqz v9, :cond_a

    .line 94
    .line 95
    if-nez v1, :cond_7

    .line 96
    .line 97
    sget-object v1, Lmla;->a:Lmla;

    .line 98
    .line 99
    :cond_7
    iget-object v1, v1, Lmla;->f:Lmlr;

    .line 100
    .line 101
    if-nez v1, :cond_8

    .line 102
    .line 103
    sget-object v1, Lmlr;->a:Lmlr;

    .line 104
    .line 105
    :cond_8
    iget v1, v1, Lmlr;->d:I

    .line 106
    .line 107
    iget-object v9, v2, Lmkk;->d:Laaxu;

    .line 108
    .line 109
    invoke-interface {v9}, Laaxu;->size()I

    .line 110
    .line 111
    .line 112
    move-result v9

    .line 113
    if-eqz v9, :cond_b

    .line 114
    .line 115
    move v9, v5

    .line 116
    :goto_2
    iget-object v10, v2, Lmkk;->d:Laaxu;

    .line 117
    .line 118
    invoke-interface {v10}, Laaxu;->size()I

    .line 119
    .line 120
    .line 121
    move-result v10

    .line 122
    if-ge v9, v10, :cond_b

    .line 123
    .line 124
    iget-object v10, v2, Lmkk;->d:Laaxu;

    .line 125
    .line 126
    invoke-interface {v10, v9}, Laaxu;->get(I)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v10

    .line 130
    check-cast v10, Lmkn;

    .line 131
    .line 132
    iget v11, v10, Lmkn;->c:I

    .line 133
    .line 134
    and-int/2addr v11, v8

    .line 135
    if-eqz v11, :cond_9

    .line 136
    .line 137
    iget v10, v10, Lmkn;->d:I

    .line 138
    .line 139
    if-eq v10, v1, :cond_c

    .line 140
    .line 141
    :cond_9
    add-int/lit8 v9, v9, 0x1

    .line 142
    .line 143
    goto :goto_2

    .line 144
    :cond_a
    iget v1, v2, Lmkk;->b:I

    .line 145
    .line 146
    and-int/2addr v1, v8

    .line 147
    if-eqz v1, :cond_b

    .line 148
    .line 149
    iget v9, v2, Lmkk;->c:I

    .line 150
    .line 151
    goto :goto_3

    .line 152
    :cond_b
    move v9, v7

    .line 153
    :cond_c
    :goto_3
    iget-wide v10, v0, Likp;->o:J

    .line 154
    .line 155
    const-wide/16 v12, 0x0

    .line 156
    .line 157
    cmp-long v1, v10, v12

    .line 158
    .line 159
    if-eqz v1, :cond_d

    .line 160
    .line 161
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 162
    .line 163
    .line 164
    move-result-wide v10

    .line 165
    iget-wide v14, v0, Likp;->o:J

    .line 166
    .line 167
    sub-long/2addr v10, v14

    .line 168
    iput-wide v12, v0, Likp;->o:J

    .line 169
    .line 170
    move-wide v12, v10

    .line 171
    :cond_d
    iget-object v1, v0, Likp;->k:Lqjx;

    .line 172
    .line 173
    invoke-static {v1}, Lqua;->g(Lqjx;)Lxwg;

    .line 174
    .line 175
    .line 176
    move-result-object v1

    .line 177
    iget-object v0, v0, Likp;->b:Lqhw;

    .line 178
    .line 179
    const/4 v10, 0x5

    .line 180
    const/4 v11, 0x4

    .line 181
    const/4 v14, 0x3

    .line 182
    const/4 v15, 0x7

    .line 183
    if-eq v9, v7, :cond_e

    .line 184
    .line 185
    sget-object v7, Lime;->a:Lime;

    .line 186
    .line 187
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 188
    .line 189
    .line 190
    move-result-object v9

    .line 191
    move/from16 v16, v3

    .line 192
    .line 193
    const/16 v3, 0xb

    .line 194
    .line 195
    new-array v3, v3, [Ljava/lang/Object;

    .line 196
    .line 197
    aput-object v9, v3, v14

    .line 198
    .line 199
    invoke-static/range {p7 .. p7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 200
    .line 201
    .line 202
    move-result-object v9

    .line 203
    aput-object v9, v3, v6

    .line 204
    .line 205
    invoke-static/range {p8 .. p8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 206
    .line 207
    .line 208
    move-result-object v6

    .line 209
    aput-object v6, v3, v15

    .line 210
    .line 211
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 212
    .line 213
    .line 214
    move-result-object v6

    .line 215
    aput-object p2, v3, v5

    .line 216
    .line 217
    aput-object p3, v3, v8

    .line 218
    .line 219
    aput-object v2, v3, v4

    .line 220
    .line 221
    aput-object p5, v3, v11

    .line 222
    .line 223
    aput-object p6, v3, v10

    .line 224
    .line 225
    aput-object v6, v3, v16

    .line 226
    .line 227
    const/16 v2, 0x9

    .line 228
    .line 229
    aput-object p9, v3, v2

    .line 230
    .line 231
    const/16 v2, 0xa

    .line 232
    .line 233
    aput-object v1, v3, v2

    .line 234
    .line 235
    invoke-interface {v0, v7, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 236
    .line 237
    .line 238
    goto :goto_4

    .line 239
    :cond_e
    sget-object v3, Lime;->b:Lime;

    .line 240
    .line 241
    invoke-static/range {p7 .. p7}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 242
    .line 243
    .line 244
    move-result-object v7

    .line 245
    new-array v9, v15, [Ljava/lang/Object;

    .line 246
    .line 247
    aput-object v7, v9, v14

    .line 248
    .line 249
    invoke-static/range {p8 .. p8}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 250
    .line 251
    .line 252
    move-result-object v7

    .line 253
    aput-object v7, v9, v11

    .line 254
    .line 255
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 256
    .line 257
    .line 258
    move-result-object v7

    .line 259
    aput-object p2, v9, v5

    .line 260
    .line 261
    aput-object p3, v9, v8

    .line 262
    .line 263
    aput-object v2, v9, v4

    .line 264
    .line 265
    aput-object v7, v9, v10

    .line 266
    .line 267
    aput-object v1, v9, v6

    .line 268
    .line 269
    invoke-interface {v0, v3, v9}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 270
    .line 271
    .line 272
    :goto_4
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Likp;->c:Liko;

    .line 2
    .line 3
    iget-object p0, p0, Liko;->i:Ljava/lang/String;

    .line 4
    .line 5
    return-object p0
.end method

.method public final b()V
    .locals 13

    .line 1
    iget-object v0, p0, Likp;->d:Likn;

    .line 2
    .line 3
    iget-object v1, p0, Likp;->c:Liko;

    .line 4
    .line 5
    iget-object v5, v1, Liko;->i:Ljava/lang/String;

    .line 6
    .line 7
    iget-object v6, v0, Likn;->e:Lmkk;

    .line 8
    .line 9
    const/4 v12, 0x0

    .line 10
    if-eqz v6, :cond_0

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    iput-object v2, v0, Likn;->e:Lmkk;

    .line 14
    .line 15
    iget-object v2, v0, Likn;->b:Lpac;

    .line 16
    .line 17
    invoke-interface {v2, v12}, Lpac;->x(Z)V

    .line 18
    .line 19
    .line 20
    :cond_0
    iget-object v0, v0, Likn;->f:Ljava/util/Map;

    .line 21
    .line 22
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 23
    .line 24
    .line 25
    const-string v0, ""

    .line 26
    .line 27
    iput-object v0, v1, Liko;->i:Ljava/lang/String;

    .line 28
    .line 29
    sget-object v0, Lsex;->a:Ljava/util/EnumSet;

    .line 30
    .line 31
    sget-object v0, Lsew;->a:Lsew;

    .line 32
    .line 33
    invoke-static {v0, v12}, Lqev;->M(Lsew;Z)V

    .line 34
    .line 35
    .line 36
    iget-object v0, v1, Liko;->h:Lpac;

    .line 37
    .line 38
    invoke-interface {v0}, Lpac;->j()V

    .line 39
    .line 40
    .line 41
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-nez v0, :cond_1

    .line 46
    .line 47
    sget-object v4, Limb;->a:Limb;

    .line 48
    .line 49
    iget-boolean v9, p0, Likp;->l:Z

    .line 50
    .line 51
    iget-boolean v10, p0, Likp;->m:Z

    .line 52
    .line 53
    invoke-static {}, Lilz;->a()Lwyx;

    .line 54
    .line 55
    .line 56
    move-result-object v11

    .line 57
    const-string v8, ""

    .line 58
    .line 59
    const/4 v3, 0x0

    .line 60
    move-object v7, v5

    .line 61
    move-object v2, p0

    .line 62
    invoke-direct/range {v2 .. v11}, Likp;->h(Lmkt;Limb;Ljava/lang/String;Lmkk;Ljava/lang/String;Ljava/lang/String;ZZLwyx;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    move-object v2, p0

    .line 67
    :goto_0
    const-wide/16 v0, 0x0

    .line 68
    .line 69
    iput-wide v0, v2, Likp;->o:J

    .line 70
    .line 71
    iput-boolean v12, v2, Likp;->n:Z

    .line 72
    .line 73
    iput-boolean v12, v2, Likp;->l:Z

    .line 74
    .line 75
    iput-boolean v12, v2, Likp;->m:Z

    .line 76
    .line 77
    iget-object p0, v2, Likp;->b:Lqhw;

    .line 78
    .line 79
    sget-object v0, Lime;->g:Lime;

    .line 80
    .line 81
    new-array v1, v12, [Ljava/lang/Object;

    .line 82
    .line 83
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    return-void
.end method

.method public final c(Lmkt;Lojj;Ljava/lang/String;Ljava/lang/String;Lmkk;Lmkk;Ljava/lang/String;Lwyx;)V
    .locals 15

    .line 1
    move-object/from16 v1, p1

    .line 2
    .line 3
    move-object/from16 v0, p2

    .line 4
    .line 5
    move-object/from16 v4, p5

    .line 6
    .line 7
    move-object/from16 v10, p6

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Limb;->a:Limb;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {v0}, Lojj;->k()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-nez v2, :cond_1

    .line 19
    .line 20
    sget-object v0, Limb;->a:Limb;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    iget v0, v0, Lojj;->r:I

    .line 24
    .line 25
    invoke-static {v0}, Landroid/view/InputDevice;->getDevice(I)Landroid/view/InputDevice;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    if-eqz v0, :cond_2

    .line 30
    .line 31
    invoke-virtual {v0}, Landroid/view/InputDevice;->getSources()I

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    const/16 v2, 0x101

    .line 36
    .line 37
    and-int/2addr v0, v2

    .line 38
    if-ne v0, v2, :cond_2

    .line 39
    .line 40
    sget-object v0, Limb;->b:Limb;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    sget-object v0, Limb;->a:Limb;

    .line 44
    .line 45
    :goto_0
    move-object v2, v0

    .line 46
    iget-boolean v0, p0, Likp;->l:Z

    .line 47
    .line 48
    iget-object v3, v1, Lmkt;->c:Lmla;

    .line 49
    .line 50
    if-nez v3, :cond_3

    .line 51
    .line 52
    sget-object v3, Lmla;->a:Lmla;

    .line 53
    .line 54
    :cond_3
    invoke-static {v3, v4}, Likp;->f(Lmla;Lmkk;)Z

    .line 55
    .line 56
    .line 57
    move-result v3

    .line 58
    or-int/2addr v0, v3

    .line 59
    iput-boolean v0, p0, Likp;->l:Z

    .line 60
    .line 61
    invoke-static/range {p7 .. p7}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 62
    .line 63
    .line 64
    move-result v11

    .line 65
    const/4 v12, 0x0

    .line 66
    if-nez v11, :cond_4

    .line 67
    .line 68
    invoke-static/range {p7 .. p7}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    iget-boolean v7, p0, Likp;->l:Z

    .line 72
    .line 73
    iget-boolean v8, p0, Likp;->m:Z

    .line 74
    .line 75
    move-object v0, p0

    .line 76
    move-object/from16 v5, p3

    .line 77
    .line 78
    move-object/from16 v6, p4

    .line 79
    .line 80
    move-object/from16 v3, p7

    .line 81
    .line 82
    move-object/from16 v9, p8

    .line 83
    .line 84
    invoke-direct/range {v0 .. v9}, Likp;->h(Lmkt;Limb;Ljava/lang/String;Lmkk;Ljava/lang/String;Ljava/lang/String;ZZLwyx;)V

    .line 85
    .line 86
    .line 87
    iput-boolean v12, p0, Likp;->m:Z

    .line 88
    .line 89
    sget-object v3, Likh;->aj:Lomh;

    .line 90
    .line 91
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    check-cast v3, Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    if-eqz v3, :cond_6

    .line 102
    .line 103
    iput-boolean v12, p0, Likp;->l:Z

    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_4
    invoke-static/range {p3 .. p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    if-eqz v3, :cond_6

    .line 111
    .line 112
    invoke-static/range {p4 .. p4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 113
    .line 114
    .line 115
    move-result v3

    .line 116
    if-nez v3, :cond_6

    .line 117
    .line 118
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 119
    .line 120
    .line 121
    move-result-wide v5

    .line 122
    iget-wide v7, p0, Likp;->o:J

    .line 123
    .line 124
    const-wide/16 v13, 0x0

    .line 125
    .line 126
    cmp-long v3, v7, v13

    .line 127
    .line 128
    if-eqz v3, :cond_5

    .line 129
    .line 130
    sub-long v7, v5, v7

    .line 131
    .line 132
    sget-wide v13, Likp;->i:J

    .line 133
    .line 134
    cmp-long v3, v7, v13

    .line 135
    .line 136
    if-lez v3, :cond_6

    .line 137
    .line 138
    :cond_5
    iput-wide v5, p0, Likp;->o:J

    .line 139
    .line 140
    :cond_6
    :goto_1
    invoke-static/range {p4 .. p4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 141
    .line 142
    .line 143
    move-result v3

    .line 144
    const/4 v5, 0x1

    .line 145
    if-eqz v3, :cond_8

    .line 146
    .line 147
    if-eqz v10, :cond_7

    .line 148
    .line 149
    iget-object v3, v10, Lmkk;->d:Laaxu;

    .line 150
    .line 151
    invoke-interface {v3}, Laaxu;->size()I

    .line 152
    .line 153
    .line 154
    move-result v3

    .line 155
    if-lez v3, :cond_7

    .line 156
    .line 157
    iget-object v3, p0, Likp;->b:Lqhw;

    .line 158
    .line 159
    sget-object v6, Lime;->e:Lime;

    .line 160
    .line 161
    new-array v7, v5, [Ljava/lang/Object;

    .line 162
    .line 163
    aput-object v10, v7, v12

    .line 164
    .line 165
    invoke-interface {v3, v6, v7}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    :cond_7
    sget-object v3, Likh;->aj:Lomh;

    .line 169
    .line 170
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 171
    .line 172
    .line 173
    move-result-object v3

    .line 174
    check-cast v3, Ljava/lang/Boolean;

    .line 175
    .line 176
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 177
    .line 178
    .line 179
    move-result v3

    .line 180
    if-nez v3, :cond_8

    .line 181
    .line 182
    iput-boolean v12, p0, Likp;->l:Z

    .line 183
    .line 184
    :cond_8
    iget-boolean v3, p0, Likp;->n:Z

    .line 185
    .line 186
    if-eqz v3, :cond_a

    .line 187
    .line 188
    iget-object v3, v1, Lmkt;->c:Lmla;

    .line 189
    .line 190
    if-nez v3, :cond_9

    .line 191
    .line 192
    sget-object v3, Lmla;->a:Lmla;

    .line 193
    .line 194
    :cond_9
    invoke-static {v3, v4}, Likp;->f(Lmla;Lmkk;)Z

    .line 195
    .line 196
    .line 197
    move-result v3

    .line 198
    if-eqz v3, :cond_a

    .line 199
    .line 200
    iget-object v1, p0, Likp;->b:Lqhw;

    .line 201
    .line 202
    sget-object v3, Lime;->f:Lime;

    .line 203
    .line 204
    new-array v4, v5, [Ljava/lang/Object;

    .line 205
    .line 206
    aput-object v2, v4, v12

    .line 207
    .line 208
    invoke-interface {v1, v3, v4}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 209
    .line 210
    .line 211
    goto :goto_2

    .line 212
    :cond_a
    if-eqz v11, :cond_d

    .line 213
    .line 214
    iget-boolean v2, p0, Likp;->n:Z

    .line 215
    .line 216
    if-eqz v2, :cond_e

    .line 217
    .line 218
    iget-object v1, v1, Lmkt;->c:Lmla;

    .line 219
    .line 220
    if-nez v1, :cond_b

    .line 221
    .line 222
    sget-object v1, Lmla;->a:Lmla;

    .line 223
    .line 224
    :cond_b
    if-eqz v1, :cond_d

    .line 225
    .line 226
    iget v2, v1, Lmla;->c:I

    .line 227
    .line 228
    invoke-static {v2}, Lkwf;->m(I)I

    .line 229
    .line 230
    .line 231
    move-result v2

    .line 232
    const/4 v3, 0x4

    .line 233
    if-eqz v2, :cond_c

    .line 234
    .line 235
    if-eq v2, v3, :cond_e

    .line 236
    .line 237
    :cond_c
    iget v1, v1, Lmla;->b:I

    .line 238
    .line 239
    and-int/2addr v1, v3

    .line 240
    if-nez v1, :cond_e

    .line 241
    .line 242
    :cond_d
    :goto_2
    move v12, v5

    .line 243
    :cond_e
    iput-boolean v12, p0, Likp;->n:Z

    .line 244
    .line 245
    if-eqz v11, :cond_f

    .line 246
    .line 247
    invoke-static/range {p3 .. p3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 248
    .line 249
    .line 250
    move-result v1

    .line 251
    if-nez v1, :cond_f

    .line 252
    .line 253
    invoke-static/range {p4 .. p4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 254
    .line 255
    .line 256
    move-result v1

    .line 257
    if-eqz v1, :cond_f

    .line 258
    .line 259
    iput-boolean v5, p0, Likp;->m:Z

    .line 260
    .line 261
    iput-boolean v5, p0, Likp;->l:Z

    .line 262
    .line 263
    :cond_f
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    iget-object p0, p0, Likp;->e:Likr;

    .line 2
    .line 3
    invoke-interface {p0}, Likr;->close()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Lj$/time/Duration;)V
    .locals 3

    .line 1
    iget-object v0, p0, Likp;->j:Lmph;

    .line 2
    .line 3
    invoke-interface {v0}, Lmph;->d()Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0, p1}, Lj$/time/Duration;->minus(Lj$/time/Duration;)Lj$/time/Duration;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p1}, Lj$/time/Duration;->toMillis()J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    iget-object p1, p0, Likp;->b:Lqhw;

    .line 16
    .line 17
    sget-object v2, Lqik;->g:Lqik;

    .line 18
    .line 19
    invoke-interface {p1, v2, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Likp;->k:Lqjx;

    .line 23
    .line 24
    invoke-virtual {p0, v0, v1}, Lqjx;->a(J)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final e(Lwyx;)V
    .locals 6

    .line 1
    sget-object v0, Lmkk;->a:Lmkk;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lmkk;

    .line 13
    .line 14
    invoke-virtual {v1}, Lmkk;->b()V

    .line 15
    .line 16
    .line 17
    iget-object v1, v1, Lmkk;->d:Laaxu;

    .line 18
    .line 19
    invoke-static {p1, v1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    move-object v1, v0

    .line 27
    check-cast v1, Lmkk;

    .line 28
    .line 29
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 30
    .line 31
    .line 32
    move-result p1

    .line 33
    xor-int/lit8 v3, p1, 0x1

    .line 34
    .line 35
    iget-object v0, p0, Likp;->d:Likn;

    .line 36
    .line 37
    const/4 v4, 0x0

    .line 38
    const/4 v5, 0x1

    .line 39
    const/4 v2, 0x0

    .line 40
    invoke-virtual/range {v0 .. v5}, Likn;->a(Lmkk;Lmkl;ZIZ)Z

    .line 41
    .line 42
    .line 43
    return-void
.end method

.method public final g()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Likp;->n:Z

    .line 3
    .line 4
    return-void
.end method
