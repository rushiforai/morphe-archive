.class public final Luel;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lued;

.field public final c:Ljava/lang/Object;

.field public final d:Lj$/util/concurrent/ConcurrentHashMap;

.field public final e:Lj$/util/concurrent/ConcurrentHashMap;

.field public f:Lwrk;

.field public final g:Ladci;

.field public final h:Ljava/util/concurrent/atomic/AtomicReference;

.field public final i:Ljava/util/concurrent/atomic/AtomicReference;

.field public final j:Ladjd;

.field private final k:Lyce;

.field private final l:Ljava/lang/Object;

.field private final m:Ljava/lang/Object;

.field private n:Ladds;

.field private final o:Ludx;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Luel;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lued;Ludx;Lyce;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Luel;->b:Lued;

    .line 5
    .line 6
    iput-object p2, p0, Luel;->o:Ludx;

    .line 7
    .line 8
    iput-object p3, p0, Luel;->k:Lyce;

    .line 9
    .line 10
    new-instance p1, Ljava/lang/Object;

    .line 11
    .line 12
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    iput-object p1, p0, Luel;->l:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance p1, Ljava/lang/Object;

    .line 18
    .line 19
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object p1, p0, Luel;->c:Ljava/lang/Object;

    .line 23
    .line 24
    new-instance p1, Ljava/lang/Object;

    .line 25
    .line 26
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object p1, p0, Luel;->m:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 32
    .line 33
    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object p1, p0, Luel;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 37
    .line 38
    new-instance p1, Lj$/util/concurrent/ConcurrentHashMap;

    .line 39
    .line 40
    invoke-direct {p1}, Lj$/util/concurrent/ConcurrentHashMap;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object p1, p0, Luel;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 44
    .line 45
    sget-object p1, Lwpr;->a:Lwpr;

    .line 46
    .line 47
    iput-object p1, p0, Luel;->f:Lwrk;

    .line 48
    .line 49
    sget-object p1, Lueb;->a:Lueb;

    .line 50
    .line 51
    invoke-static {p1}, Ladje;->a(Ljava/lang/Object;)Ladjd;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    iput-object p1, p0, Luel;->j:Ladjd;

    .line 56
    .line 57
    new-instance p1, Laddl;

    .line 58
    .line 59
    invoke-direct {p1, p3}, Laddl;-><init>(Ljava/util/concurrent/Executor;)V

    .line 60
    .line 61
    .line 62
    new-instance p2, Ladfb;

    .line 63
    .line 64
    const/4 p3, 0x0

    .line 65
    invoke-direct {p2, p3}, Laddu;-><init>(Ladds;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p1, p2}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    invoke-static {p1}, Ladcl;->g(Lacwc;)Ladci;

    .line 73
    .line 74
    .line 75
    move-result-object p1

    .line 76
    iput-object p1, p0, Luel;->g:Ladci;

    .line 77
    .line 78
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 79
    .line 80
    invoke-direct {p1, p3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    iput-object p1, p0, Luel;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 84
    .line 85
    new-instance p1, Ljava/util/concurrent/atomic/AtomicReference;

    .line 86
    .line 87
    invoke-direct {p1, p3}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    iput-object p1, p0, Luel;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 91
    .line 92
    return-void
.end method

.method public static synthetic b(Luel;Luea;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p2, Lueh;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lueh;

    .line 7
    .line 8
    iget v1, v0, Lueh;->e:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lueh;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lueh;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lueh;-><init>(Luel;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lueh;->c:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lueh;->e:I

    .line 30
    .line 31
    const-string v3, "PrivateArateaClientImpl.kt"

    .line 32
    .line 33
    const/4 v4, 0x0

    .line 34
    const/4 v5, 0x0

    .line 35
    packed-switch v2, :pswitch_data_0

    .line 36
    .line 37
    .line 38
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 39
    .line 40
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 41
    .line 42
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    throw p0

    .line 46
    :pswitch_0
    iget-object p0, v0, Lueh;->f:Luel;

    .line 47
    .line 48
    check-cast p0, Ljava/lang/Throwable;

    .line 49
    .line 50
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    goto/16 :goto_7

    .line 54
    .line 55
    :pswitch_1
    iget-object p0, v0, Lueh;->a:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p0, Ljava/util/concurrent/CancellationException;

    .line 58
    .line 59
    iget-object p1, v0, Lueh;->f:Luel;

    .line 60
    .line 61
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 62
    .line 63
    .line 64
    goto/16 :goto_5

    .line 65
    .line 66
    :pswitch_2
    iget-object v1, v0, Lueh;->f:Luel;

    .line 67
    .line 68
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    return-object v1

    .line 72
    :pswitch_3
    iget p0, v0, Lueh;->b:I

    .line 73
    .line 74
    iget-object p1, v0, Lueh;->f:Luel;

    .line 75
    .line 76
    :try_start_1
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 77
    .line 78
    .line 79
    goto/16 :goto_3

    .line 80
    .line 81
    :pswitch_4
    iget p0, v0, Lueh;->b:I

    .line 82
    .line 83
    iget-object p1, v0, Lueh;->f:Luel;

    .line 84
    .line 85
    :try_start_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 86
    .line 87
    .line 88
    goto :goto_2

    .line 89
    :pswitch_5
    iget-object p0, v0, Lueh;->a:Ljava/lang/Object;

    .line 90
    .line 91
    move-object p1, p0

    .line 92
    check-cast p1, Luea;

    .line 93
    .line 94
    iget-object p0, v0, Lueh;->f:Luel;

    .line 95
    .line 96
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :pswitch_6
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 101
    .line 102
    .line 103
    iget-object p2, p1, Luea;->a:Labhf;

    .line 104
    .line 105
    iget v2, p2, Labhf;->e:I

    .line 106
    .line 107
    invoke-static {v2}, Lzzl;->b(I)I

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    if-eqz v2, :cond_4

    .line 112
    .line 113
    const/16 v6, 0x192

    .line 114
    .line 115
    if-ne v2, v6, :cond_4

    .line 116
    .line 117
    iget v2, p2, Labhf;->f:I

    .line 118
    .line 119
    if-lez v2, :cond_3

    .line 120
    .line 121
    iget-object v6, p0, Luel;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 122
    .line 123
    new-instance v7, Ljava/lang/Integer;

    .line 124
    .line 125
    invoke-direct {v7, v2}, Ljava/lang/Integer;-><init>(I)V

    .line 126
    .line 127
    .line 128
    invoke-virtual {v6, v7}, Lj$/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 129
    .line 130
    .line 131
    move-result v2

    .line 132
    if-nez v2, :cond_2

    .line 133
    .line 134
    iget-object v2, p0, Luel;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 135
    .line 136
    iget p2, p2, Labhf;->f:I

    .line 137
    .line 138
    new-instance v6, Ljava/lang/Integer;

    .line 139
    .line 140
    invoke-direct {v6, p2}, Ljava/lang/Integer;-><init>(I)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v2, v6}, Lj$/util/concurrent/ConcurrentHashMap;->containsKey(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result p2

    .line 147
    if-nez p2, :cond_2

    .line 148
    .line 149
    iput-object p0, v0, Lueh;->f:Luel;

    .line 150
    .line 151
    iput-object p1, v0, Lueh;->a:Ljava/lang/Object;

    .line 152
    .line 153
    const/4 p2, 0x1

    .line 154
    iput p2, v0, Lueh;->e:I

    .line 155
    .line 156
    invoke-virtual {p0, v4, v0}, Luel;->a(ZLacvx;)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    move-result-object p2

    .line 160
    if-eq p2, v1, :cond_1

    .line 161
    .line 162
    :goto_1
    iget-object p2, p1, Luea;->a:Labhf;

    .line 163
    .line 164
    iget p2, p2, Labhf;->f:I

    .line 165
    .line 166
    :try_start_3
    iput-object p0, v0, Lueh;->f:Luel;

    .line 167
    .line 168
    iput-object v5, v0, Lueh;->a:Ljava/lang/Object;

    .line 169
    .line 170
    iput p2, v0, Lueh;->b:I

    .line 171
    .line 172
    const/4 v2, 0x2

    .line 173
    iput v2, v0, Lueh;->e:I

    .line 174
    .line 175
    invoke-virtual {p0, p1, v0}, Luel;->c(Luea;Lacvx;)Ljava/lang/Object;

    .line 176
    .line 177
    .line 178
    move-result-object p1
    :try_end_3
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_1
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 179
    if-eq p1, v1, :cond_1

    .line 180
    .line 181
    move-object v9, p1

    .line 182
    move-object p1, p0

    .line 183
    move p0, p2

    .line 184
    move-object p2, v9

    .line 185
    :goto_2
    :try_start_4
    check-cast p2, Ladby;

    .line 186
    .line 187
    iput-object p1, v0, Lueh;->f:Luel;

    .line 188
    .line 189
    iput p0, v0, Lueh;->b:I

    .line 190
    .line 191
    const/4 v2, 0x3

    .line 192
    iput v2, v0, Lueh;->e:I

    .line 193
    .line 194
    invoke-virtual {p2, v0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object p2
    :try_end_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 198
    if-eq p2, v1, :cond_1

    .line 199
    .line 200
    :goto_3
    iget-object p0, p1, Luel;->b:Lued;

    .line 201
    .line 202
    move-object v1, p2

    .line 203
    goto :goto_8

    .line 204
    :catch_0
    move-exception p2

    .line 205
    move-object v9, p2

    .line 206
    move p2, p0

    .line 207
    goto :goto_4

    .line 208
    :catchall_0
    move-exception p1

    .line 209
    move-object v9, p1

    .line 210
    move-object p1, p0

    .line 211
    move-object p0, v9

    .line 212
    goto :goto_6

    .line 213
    :catch_1
    move-exception p1

    .line 214
    move-object v9, p1

    .line 215
    move-object p1, p0

    .line 216
    :goto_4
    move-object p0, v9

    .line 217
    :try_start_5
    sget-object v2, Luel;->a:Lxhg;

    .line 218
    .line 219
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    check-cast v2, Lxhd;

    .line 224
    .line 225
    invoke-interface {v2, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object v2

    .line 229
    const-string v6, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl"

    .line 230
    .line 231
    const-string v7, "send"

    .line 232
    .line 233
    const/16 v8, 0x72

    .line 234
    .line 235
    invoke-interface {v2, v6, v7, v8, v3}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 236
    .line 237
    .line 238
    move-result-object v2

    .line 239
    check-cast v2, Lxhd;

    .line 240
    .line 241
    const-string v3, "PrivateArateaClient request was cancelled."

    .line 242
    .line 243
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    sget-object v2, Ladel;->a:Ladel;

    .line 247
    .line 248
    new-instance v3, Luei;

    .line 249
    .line 250
    invoke-direct {v3, p1, p2, v5, v4}, Luei;-><init>(Luel;ILacvx;I)V

    .line 251
    .line 252
    .line 253
    iput-object p1, v0, Lueh;->f:Luel;

    .line 254
    .line 255
    iput-object p0, v0, Lueh;->a:Ljava/lang/Object;

    .line 256
    .line 257
    const/4 p2, 0x5

    .line 258
    iput p2, v0, Lueh;->e:I

    .line 259
    .line 260
    invoke-static {v2, v3, v0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 261
    .line 262
    .line 263
    move-result-object p2

    .line 264
    if-eq p2, v1, :cond_1

    .line 265
    .line 266
    :goto_5
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 267
    :catchall_1
    move-exception p0

    .line 268
    :goto_6
    iget-object p1, p1, Luel;->b:Lued;

    .line 269
    .line 270
    :goto_7
    throw p0

    .line 271
    :cond_1
    :goto_8
    return-object v1

    .line 272
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 273
    .line 274
    const-string p1, "Request ID must be unique in request to PrivateArateaClient."

    .line 275
    .line 276
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 277
    .line 278
    .line 279
    throw p0

    .line 280
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 281
    .line 282
    const-string p1, "Request ID must be set in request to PrivateArateaClient."

    .line 283
    .line 284
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 285
    .line 286
    .line 287
    throw p0

    .line 288
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 289
    .line 290
    const-string p1, "Feature name in PrivateArateaClient request does not match feature name in the session\'s connection strategy."

    .line 291
    .line 292
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    throw p0

    .line 296
    nop

    .line 297
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private final h(Lacvx;)Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Luel;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ladby;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    sget-object p1, Lacwf;->a:Lacwf;

    .line 16
    .line 17
    if-eq p0, p1, :cond_1

    .line 18
    .line 19
    :cond_0
    sget-object p0, Lactx;->a:Lactx;

    .line 20
    .line 21
    :cond_1
    return-object p0
.end method


# virtual methods
.method public final a(ZLacvx;)Ljava/lang/Object;
    .locals 20

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    instance-of v3, v2, Luef;

    .line 8
    .line 9
    const-string v4, "PrivateArateaClientImpl.kt"

    .line 10
    .line 11
    if-eqz v3, :cond_0

    .line 12
    .line 13
    move-object v3, v2

    .line 14
    check-cast v3, Luef;

    .line 15
    .line 16
    iget v5, v3, Luef;->d:I

    .line 17
    .line 18
    const/high16 v6, -0x80000000

    .line 19
    .line 20
    and-int v7, v5, v6

    .line 21
    .line 22
    if-eqz v7, :cond_0

    .line 23
    .line 24
    sub-int/2addr v5, v6

    .line 25
    iput v5, v3, Luef;->d:I

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    new-instance v3, Luef;

    .line 29
    .line 30
    invoke-direct {v3, v1, v2}, Luef;-><init>(Luel;Lacvx;)V

    .line 31
    .line 32
    .line 33
    :goto_0
    iget-object v2, v3, Luef;->b:Ljava/lang/Object;

    .line 34
    .line 35
    sget-object v5, Lacwf;->a:Lacwf;

    .line 36
    .line 37
    iget v6, v3, Luef;->d:I

    .line 38
    .line 39
    const/4 v8, 0x3

    .line 40
    const/4 v9, 0x2

    .line 41
    const/4 v10, 0x1

    .line 42
    if-eqz v6, :cond_4

    .line 43
    .line 44
    if-eq v6, v10, :cond_3

    .line 45
    .line 46
    if-eq v6, v9, :cond_2

    .line 47
    .line 48
    if-ne v6, v8, :cond_1

    .line 49
    .line 50
    :try_start_0
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_2
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 51
    .line 52
    .line 53
    goto/16 :goto_b

    .line 54
    .line 55
    :cond_1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 56
    .line 57
    const-string v1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 58
    .line 59
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    throw v0

    .line 63
    :cond_2
    iget-boolean v0, v3, Luef;->a:Z

    .line 64
    .line 65
    :try_start_1
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_2
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 66
    .line 67
    .line 68
    move/from16 v16, v8

    .line 69
    .line 70
    goto/16 :goto_a

    .line 71
    .line 72
    :cond_3
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_4
    invoke-static {v2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    invoke-virtual {v1}, Luel;->d()Ladjb;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    invoke-interface {v2}, Ladjb;->c()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    sget-object v6, Lueb;->c:Lueb;

    .line 88
    .line 89
    if-eq v2, v6, :cond_5

    .line 90
    .line 91
    new-instance v2, Ladby;

    .line 92
    .line 93
    invoke-direct {v2}, Ladby;-><init>()V

    .line 94
    .line 95
    .line 96
    iget-object v6, v1, Luel;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 97
    .line 98
    invoke-static {v6, v2}, La;->x(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result v2

    .line 102
    if-nez v2, :cond_6

    .line 103
    .line 104
    iput v10, v3, Luef;->d:I

    .line 105
    .line 106
    invoke-direct {v1, v3}, Luel;->h(Lacvx;)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    if-eq v0, v5, :cond_22

    .line 111
    .line 112
    :cond_5
    :goto_1
    sget-object v5, Lactx;->a:Lactx;

    .line 113
    .line 114
    return-object v5

    .line 115
    :cond_6
    :try_start_2
    iget-object v2, v1, Luel;->m:Ljava/lang/Object;

    .line 116
    .line 117
    monitor-enter v2
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 118
    :try_start_3
    invoke-virtual {v1}, Luel;->d()Ladjb;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    invoke-interface {v6}, Ladjb;->c()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v6

    .line 126
    sget-object v11, Lueb;->a:Lueb;

    .line 127
    .line 128
    if-eq v6, v11, :cond_7

    .line 129
    .line 130
    invoke-virtual {v1}, Luel;->d()Ladjb;

    .line 131
    .line 132
    .line 133
    move-result-object v6

    .line 134
    invoke-interface {v6}, Ladjb;->c()Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v6

    .line 138
    sget-object v11, Lueb;->d:Lueb;

    .line 139
    .line 140
    if-eq v6, v11, :cond_7

    .line 141
    .line 142
    move/from16 v16, v8

    .line 143
    .line 144
    goto/16 :goto_9

    .line 145
    .line 146
    :cond_7
    if-eqz v0, :cond_8

    .line 147
    .line 148
    iget-object v6, v1, Luel;->l:Ljava/lang/Object;

    .line 149
    .line 150
    monitor-enter v6

    .line 151
    monitor-exit v6

    .line 152
    :cond_8
    iget-object v6, v1, Luel;->j:Ladjd;

    .line 153
    .line 154
    :goto_2
    invoke-virtual {v6}, Ladjd;->c()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v11

    .line 158
    move-object v12, v11

    .line 159
    check-cast v12, Lueb;

    .line 160
    .line 161
    sget-object v12, Lueb;->b:Lueb;

    .line 162
    .line 163
    invoke-virtual {v6, v11, v12}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 164
    .line 165
    .line 166
    move-result v11

    .line 167
    if-eqz v11, :cond_23

    .line 168
    .line 169
    new-instance v6, Luee;

    .line 170
    .line 171
    invoke-direct {v6, v1}, Luee;-><init>(Luel;)V

    .line 172
    .line 173
    .line 174
    iget-object v11, v1, Luel;->i:Ljava/util/concurrent/atomic/AtomicReference;

    .line 175
    .line 176
    invoke-virtual {v11, v6}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    iget-object v11, v1, Luel;->o:Ludx;

    .line 180
    .line 181
    iget-object v12, v1, Luel;->b:Lued;

    .line 182
    .line 183
    const/16 v13, 0x192

    .line 184
    .line 185
    invoke-static {v13}, Lzzl;->a(I)I

    .line 186
    .line 187
    .line 188
    move-result v14

    .line 189
    const/4 v15, 0x4

    .line 190
    if-eqz v14, :cond_1a

    .line 191
    .line 192
    if-eq v14, v10, :cond_19

    .line 193
    .line 194
    if-eq v14, v9, :cond_18

    .line 195
    .line 196
    const/4 v7, 0x5

    .line 197
    move/from16 v16, v8

    .line 198
    .line 199
    if-eq v14, v8, :cond_17

    .line 200
    .line 201
    const/4 v8, 0x6

    .line 202
    move/from16 v17, v15

    .line 203
    .line 204
    if-eq v14, v15, :cond_16

    .line 205
    .line 206
    const/4 v15, 0x7

    .line 207
    if-eq v14, v7, :cond_15

    .line 208
    .line 209
    if-eq v14, v8, :cond_14

    .line 210
    .line 211
    if-eq v14, v15, :cond_13

    .line 212
    .line 213
    const/16 v7, 0xc8

    .line 214
    .line 215
    if-eq v14, v7, :cond_12

    .line 216
    .line 217
    const/16 v7, 0xc9

    .line 218
    .line 219
    if-eq v14, v7, :cond_11

    .line 220
    .line 221
    const/16 v7, 0x1f4

    .line 222
    .line 223
    if-eq v14, v7, :cond_10

    .line 224
    .line 225
    const/16 v7, 0x1f5

    .line 226
    .line 227
    if-eq v14, v7, :cond_f

    .line 228
    .line 229
    const/16 v7, 0x258

    .line 230
    .line 231
    if-eq v14, v7, :cond_e

    .line 232
    .line 233
    const/16 v7, 0x259

    .line 234
    .line 235
    if-eq v14, v7, :cond_d

    .line 236
    .line 237
    const/16 v7, 0x3e8

    .line 238
    .line 239
    if-eq v14, v7, :cond_c

    .line 240
    .line 241
    const/16 v7, 0x3e9

    .line 242
    .line 243
    if-eq v14, v7, :cond_b

    .line 244
    .line 245
    const/16 v7, 0x514

    .line 246
    .line 247
    if-eq v14, v7, :cond_a

    .line 248
    .line 249
    const/16 v7, 0x515

    .line 250
    .line 251
    if-eq v14, v7, :cond_9

    .line 252
    .line 253
    sparse-switch v14, :sswitch_data_0

    .line 254
    .line 255
    .line 256
    packed-switch v14, :pswitch_data_0

    .line 257
    .line 258
    .line 259
    packed-switch v14, :pswitch_data_1

    .line 260
    .line 261
    .line 262
    packed-switch v14, :pswitch_data_2

    .line 263
    .line 264
    .line 265
    packed-switch v14, :pswitch_data_3

    .line 266
    .line 267
    .line 268
    const/4 v7, 0x0

    .line 269
    goto/16 :goto_3

    .line 270
    .line 271
    :pswitch_0
    const/16 v7, 0x38b

    .line 272
    .line 273
    goto/16 :goto_3

    .line 274
    .line 275
    :pswitch_1
    const/16 v7, 0x38a

    .line 276
    .line 277
    goto/16 :goto_3

    .line 278
    .line 279
    :pswitch_2
    const/16 v7, 0x389

    .line 280
    .line 281
    goto/16 :goto_3

    .line 282
    .line 283
    :pswitch_3
    const/16 v7, 0x388

    .line 284
    .line 285
    goto/16 :goto_3

    .line 286
    .line 287
    :pswitch_4
    const/16 v7, 0x387

    .line 288
    .line 289
    goto/16 :goto_3

    .line 290
    .line 291
    :pswitch_5
    const/16 v7, 0x386

    .line 292
    .line 293
    goto/16 :goto_3

    .line 294
    .line 295
    :pswitch_6
    const/16 v7, 0x2c2

    .line 296
    .line 297
    goto/16 :goto_3

    .line 298
    .line 299
    :pswitch_7
    const/16 v7, 0x2c1

    .line 300
    .line 301
    goto/16 :goto_3

    .line 302
    .line 303
    :pswitch_8
    const/16 v7, 0x2c0

    .line 304
    .line 305
    goto/16 :goto_3

    .line 306
    .line 307
    :pswitch_9
    const/16 v7, 0x2bf

    .line 308
    .line 309
    goto/16 :goto_3

    .line 310
    .line 311
    :pswitch_a
    const/16 v7, 0x2be

    .line 312
    .line 313
    goto/16 :goto_3

    .line 314
    .line 315
    :pswitch_b
    const/16 v7, 0x195

    .line 316
    .line 317
    goto/16 :goto_3

    .line 318
    .line 319
    :pswitch_c
    const/16 v7, 0x194

    .line 320
    .line 321
    goto/16 :goto_3

    .line 322
    .line 323
    :pswitch_d
    const/16 v7, 0x193

    .line 324
    .line 325
    goto/16 :goto_3

    .line 326
    .line 327
    :pswitch_e
    const/16 v7, 0x192

    .line 328
    .line 329
    goto/16 :goto_3

    .line 330
    .line 331
    :pswitch_f
    const/16 v7, 0x6a

    .line 332
    .line 333
    goto/16 :goto_3

    .line 334
    .line 335
    :pswitch_10
    const/16 v7, 0x69

    .line 336
    .line 337
    goto/16 :goto_3

    .line 338
    .line 339
    :pswitch_11
    const/16 v7, 0x68

    .line 340
    .line 341
    goto/16 :goto_3

    .line 342
    .line 343
    :pswitch_12
    const/16 v7, 0x67

    .line 344
    .line 345
    goto/16 :goto_3

    .line 346
    .line 347
    :pswitch_13
    const/16 v7, 0x66

    .line 348
    .line 349
    goto/16 :goto_3

    .line 350
    .line 351
    :sswitch_0
    const/16 v7, 0x76e

    .line 352
    .line 353
    goto/16 :goto_3

    .line 354
    .line 355
    :sswitch_1
    const/16 v7, 0x70b

    .line 356
    .line 357
    goto/16 :goto_3

    .line 358
    .line 359
    :sswitch_2
    const/16 v7, 0x70a

    .line 360
    .line 361
    goto/16 :goto_3

    .line 362
    .line 363
    :sswitch_3
    const/16 v7, 0x642

    .line 364
    .line 365
    goto/16 :goto_3

    .line 366
    .line 367
    :sswitch_4
    const/16 v7, 0x5de

    .line 368
    .line 369
    goto/16 :goto_3

    .line 370
    .line 371
    :sswitch_5
    const/16 v7, 0x57b

    .line 372
    .line 373
    goto/16 :goto_3

    .line 374
    .line 375
    :sswitch_6
    const/16 v7, 0x57a

    .line 376
    .line 377
    goto/16 :goto_3

    .line 378
    .line 379
    :sswitch_7
    const/16 v7, 0x4b2

    .line 380
    .line 381
    goto :goto_3

    .line 382
    :sswitch_8
    const/16 v7, 0x322

    .line 383
    .line 384
    goto :goto_3

    .line 385
    :sswitch_9
    const/16 v7, 0x12e

    .line 386
    .line 387
    goto :goto_3

    .line 388
    :cond_9
    const/16 v7, 0x517

    .line 389
    .line 390
    goto :goto_3

    .line 391
    :cond_a
    const/16 v7, 0x516

    .line 392
    .line 393
    goto :goto_3

    .line 394
    :cond_b
    const/16 v7, 0x3eb

    .line 395
    .line 396
    goto :goto_3

    .line 397
    :cond_c
    const/16 v7, 0x3ea

    .line 398
    .line 399
    goto :goto_3

    .line 400
    :cond_d
    const/16 v7, 0x25b

    .line 401
    .line 402
    goto :goto_3

    .line 403
    :cond_e
    const/16 v7, 0x25a

    .line 404
    .line 405
    goto :goto_3

    .line 406
    :cond_f
    const/16 v7, 0x1f7

    .line 407
    .line 408
    goto :goto_3

    .line 409
    :cond_10
    const/16 v7, 0x1f6

    .line 410
    .line 411
    goto :goto_3

    .line 412
    :cond_11
    const/16 v7, 0xcb

    .line 413
    .line 414
    goto :goto_3

    .line 415
    :cond_12
    const/16 v7, 0xca

    .line 416
    .line 417
    goto :goto_3

    .line 418
    :cond_13
    :sswitch_a
    const/16 v7, 0x9

    .line 419
    .line 420
    goto :goto_3

    .line 421
    :cond_14
    const/16 v7, 0x8

    .line 422
    .line 423
    goto :goto_3

    .line 424
    :cond_15
    move v7, v15

    .line 425
    goto :goto_3

    .line 426
    :cond_16
    move v7, v8

    .line 427
    goto :goto_3

    .line 428
    :cond_17
    move/from16 v17, v15

    .line 429
    .line 430
    goto :goto_3

    .line 431
    :cond_18
    move/from16 v16, v8

    .line 432
    .line 433
    move/from16 v17, v15

    .line 434
    .line 435
    move/from16 v7, v17

    .line 436
    .line 437
    goto :goto_3

    .line 438
    :cond_19
    move/from16 v16, v8

    .line 439
    .line 440
    move/from16 v17, v15

    .line 441
    .line 442
    move/from16 v7, v16

    .line 443
    .line 444
    goto :goto_3

    .line 445
    :cond_1a
    move/from16 v16, v8

    .line 446
    .line 447
    move/from16 v17, v15

    .line 448
    .line 449
    move v7, v9

    .line 450
    :goto_3
    if-nez v7, :cond_1b

    .line 451
    .line 452
    move v7, v9

    .line 453
    :cond_1b
    if-eq v7, v9, :cond_1c

    .line 454
    .line 455
    new-instance v8, Lueg;

    .line 456
    .line 457
    invoke-direct {v8, v12, v7}, Lueg;-><init>(Lued;I)V

    .line 458
    .line 459
    .line 460
    goto :goto_4

    .line 461
    :cond_1c
    iget-object v8, v12, Lued;->a:Lkvi;

    .line 462
    .line 463
    :goto_4
    invoke-interface {v8}, Lkvi;->b()Lnoi;

    .line 464
    .line 465
    .line 466
    move-result-object v7

    .line 467
    iget-object v7, v7, Lnoi;->b:Ljava/lang/Object;

    .line 468
    .line 469
    check-cast v7, Lj$/util/Optional;

    .line 470
    .line 471
    invoke-virtual {v7}, Lj$/util/Optional;->isEmpty()Z

    .line 472
    .line 473
    .line 474
    move-result v7

    .line 475
    if-eqz v7, :cond_1d

    .line 476
    .line 477
    invoke-interface {v8}, Lkvi;->b()Lnoi;

    .line 478
    .line 479
    .line 480
    move-result-object v7

    .line 481
    iget-object v7, v7, Lnoi;->a:Ljava/lang/Object;

    .line 482
    .line 483
    check-cast v7, Lj$/util/Optional;

    .line 484
    .line 485
    invoke-virtual {v7}, Lj$/util/Optional;->isEmpty()Z

    .line 486
    .line 487
    .line 488
    move-result v7

    .line 489
    if-eqz v7, :cond_1d

    .line 490
    .line 491
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 492
    .line 493
    const-string v3, "api key or spatula header must be set."

    .line 494
    .line 495
    invoke-direct {v0, v3}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 496
    .line 497
    .line 498
    throw v0

    .line 499
    :cond_1d
    invoke-static {}, Landroid/os/ParcelFileDescriptor;->createReliablePipe()[Landroid/os/ParcelFileDescriptor;

    .line 500
    .line 501
    .line 502
    move-result-object v7

    .line 503
    new-instance v12, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;

    .line 504
    .line 505
    aget-object v14, v7, v10

    .line 506
    .line 507
    invoke-direct {v12, v14}, Landroid/os/ParcelFileDescriptor$AutoCloseOutputStream;-><init>(Landroid/os/ParcelFileDescriptor;)V

    .line 508
    .line 509
    .line 510
    new-instance v14, Lacca;

    .line 511
    .line 512
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 513
    .line 514
    .line 515
    sget-object v15, Lkvj;->a:Lacbv;

    .line 516
    .line 517
    const/16 p2, 0x0

    .line 518
    .line 519
    aget-object v13, v7, p2

    .line 520
    .line 521
    invoke-virtual {v14, v15, v13}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 522
    .line 523
    .line 524
    iget-object v13, v11, Ludx;->a:Labza;

    .line 525
    .line 526
    new-instance v15, Lkwd;

    .line 527
    .line 528
    invoke-direct {v15, v10}, Lkwd;-><init>(I)V

    .line 529
    .line 530
    .line 531
    invoke-static {v15, v13}, Lkvk;->d(Lacrr;Labza;)Lacrs;

    .line 532
    .line 533
    .line 534
    move-result-object v13

    .line 535
    check-cast v13, Lkvk;

    .line 536
    .line 537
    new-array v15, v9, [Labzc;

    .line 538
    .line 539
    move/from16 v18, v10

    .line 540
    .line 541
    new-instance v10, Ludw;

    .line 542
    .line 543
    aget-object v9, v7, p2

    .line 544
    .line 545
    invoke-direct {v10, v9, v12}, Ludw;-><init>(Ljava/io/Closeable;Ljava/io/Closeable;)V

    .line 546
    .line 547
    .line 548
    aput-object v10, v15, p2

    .line 549
    .line 550
    new-instance v9, Lacsb;

    .line 551
    .line 552
    move/from16 v10, p2

    .line 553
    .line 554
    invoke-direct {v9, v14, v10}, Lacsb;-><init>(Ljava/lang/Object;I)V

    .line 555
    .line 556
    .line 557
    aput-object v9, v15, v18

    .line 558
    .line 559
    invoke-virtual {v13, v15}, Lacrs;->g([Labzc;)Lacrs;

    .line 560
    .line 561
    .line 562
    move-result-object v9

    .line 563
    check-cast v9, Lkvk;

    .line 564
    .line 565
    new-instance v10, Ludt;

    .line 566
    .line 567
    invoke-direct {v10, v6}, Ludt;-><init>(Luee;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 568
    .line 569
    .line 570
    :try_start_4
    iget-object v6, v9, Lacrs;->a:Labza;

    .line 571
    .line 572
    sget-object v13, Lkvl;->a:Lacce;

    .line 573
    .line 574
    if-nez v13, :cond_1f

    .line 575
    .line 576
    const-class v13, Lkvl;

    .line 577
    .line 578
    monitor-enter v13
    :try_end_4
    .catch Ljava/lang/RuntimeException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 579
    :try_start_5
    sget-object v14, Lkvl;->a:Lacce;

    .line 580
    .line 581
    if-nez v14, :cond_1e

    .line 582
    .line 583
    invoke-static {}, Lacce;->c()Laccb;

    .line 584
    .line 585
    .line 586
    move-result-object v14

    .line 587
    sget-object v15, Laccd;->d:Laccd;

    .line 588
    .line 589
    iput-object v15, v14, Laccb;->c:Laccd;

    .line 590
    .line 591
    const-string v15, "com.google.android.apps.miphone.astrea.privateinference.service.api.PcsPrivateInferenceService"
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 592
    .line 593
    move-object/from16 v19, v7

    .line 594
    .line 595
    :try_start_6
    const-string v7, "StartInferenceSession"

    .line 596
    .line 597
    invoke-static {v15, v7}, Lacce;->b(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 598
    .line 599
    .line 600
    move-result-object v7

    .line 601
    iput-object v7, v14, Laccb;->d:Ljava/lang/String;

    .line 602
    .line 603
    invoke-virtual {v14}, Laccb;->b()V

    .line 604
    .line 605
    .line 606
    sget-object v7, Lkvo;->a:Lkvo;

    .line 607
    .line 608
    sget-object v15, Lacro;->a:Laawt;

    .line 609
    .line 610
    new-instance v15, Lacrm;

    .line 611
    .line 612
    invoke-direct {v15, v7}, Lacrm;-><init>(Laayi;)V

    .line 613
    .line 614
    .line 615
    iput-object v15, v14, Laccb;->a:Laccc;

    .line 616
    .line 617
    sget-object v7, Lkvp;->a:Lkvp;

    .line 618
    .line 619
    new-instance v15, Lacrm;

    .line 620
    .line 621
    invoke-direct {v15, v7}, Lacrm;-><init>(Laayi;)V

    .line 622
    .line 623
    .line 624
    iput-object v15, v14, Laccb;->b:Laccc;

    .line 625
    .line 626
    invoke-virtual {v14}, Laccb;->a()Lacce;

    .line 627
    .line 628
    .line 629
    move-result-object v7

    .line 630
    sput-object v7, Lkvl;->a:Lacce;

    .line 631
    .line 632
    move-object v14, v7

    .line 633
    goto :goto_5

    .line 634
    :cond_1e
    move-object/from16 v19, v7

    .line 635
    .line 636
    :goto_5
    monitor-exit v13

    .line 637
    move-object v13, v14

    .line 638
    goto :goto_7

    .line 639
    :catchall_0
    move-exception v0

    .line 640
    move-object/from16 v19, v7

    .line 641
    .line 642
    :goto_6
    monitor-exit v13
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 643
    :try_start_7
    throw v0

    .line 644
    :catchall_1
    move-exception v0

    .line 645
    goto :goto_6

    .line 646
    :cond_1f
    move-object/from16 v19, v7

    .line 647
    .line 648
    :goto_7
    iget-object v7, v9, Lacrs;->b:Labyz;

    .line 649
    .line 650
    invoke-virtual {v6, v13, v7}, Labza;->b(Lacce;Labyz;)Lzwz;

    .line 651
    .line 652
    .line 653
    move-result-object v6

    .line 654
    invoke-static {v6, v10}, Lacrz;->b(Lzwz;Lacsc;)Lacsc;

    .line 655
    .line 656
    .line 657
    move-result-object v6
    :try_end_7
    .catch Ljava/lang/RuntimeException; {:try_start_7 .. :try_end_7} :catch_0
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 658
    :try_start_8
    new-instance v7, Ludz;

    .line 659
    .line 660
    iget-object v9, v11, Ludx;->b:Ljava/util/concurrent/Executor;

    .line 661
    .line 662
    invoke-direct {v7, v6, v9, v12}, Ludz;-><init>(Lacsc;Ljava/util/concurrent/Executor;Ljava/io/OutputStream;)V

    .line 663
    .line 664
    .line 665
    iput-object v7, v10, Ludt;->a:Ludz;

    .line 666
    .line 667
    sget-object v7, Lkvr;->a:Lkvr;

    .line 668
    .line 669
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 670
    .line 671
    .line 672
    move-result-object v7

    .line 673
    invoke-interface {v8}, Lkvi;->a()I

    .line 674
    .line 675
    .line 676
    move-result v9

    .line 677
    invoke-virtual {v7}, Laawz;->O()V

    .line 678
    .line 679
    .line 680
    iget-object v10, v7, Laawz;->b:Laaxe;

    .line 681
    .line 682
    check-cast v10, Lkvr;

    .line 683
    .line 684
    add-int/lit8 v9, v9, -0x2

    .line 685
    .line 686
    iput v9, v10, Lkvr;->e:I

    .line 687
    .line 688
    iget v9, v10, Lkvr;->b:I

    .line 689
    .line 690
    or-int/lit8 v9, v9, 0x1

    .line 691
    .line 692
    iput v9, v10, Lkvr;->b:I

    .line 693
    .line 694
    sget-object v9, Lkvq;->a:Lkvq;

    .line 695
    .line 696
    invoke-virtual {v9}, Laaxe;->n()Laawz;

    .line 697
    .line 698
    .line 699
    move-result-object v9

    .line 700
    invoke-virtual {v9}, Laawz;->O()V

    .line 701
    .line 702
    .line 703
    iget-object v10, v9, Laawz;->b:Laaxe;

    .line 704
    .line 705
    check-cast v10, Lkvq;

    .line 706
    .line 707
    invoke-static/range {v16 .. v16}, La;->ap(I)I

    .line 708
    .line 709
    .line 710
    move-result v11

    .line 711
    iput v11, v10, Lkvq;->c:I

    .line 712
    .line 713
    iget v11, v10, Lkvq;->b:I

    .line 714
    .line 715
    or-int/lit8 v11, v11, 0x1

    .line 716
    .line 717
    iput v11, v10, Lkvq;->b:I

    .line 718
    .line 719
    invoke-virtual {v7}, Laawz;->O()V

    .line 720
    .line 721
    .line 722
    iget-object v10, v7, Laawz;->b:Laaxe;

    .line 723
    .line 724
    check-cast v10, Lkvr;

    .line 725
    .line 726
    invoke-virtual {v9}, Laawz;->J()Laaxe;

    .line 727
    .line 728
    .line 729
    move-result-object v9

    .line 730
    check-cast v9, Lkvq;

    .line 731
    .line 732
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 733
    .line 734
    .line 735
    iput-object v9, v10, Lkvr;->f:Lkvq;

    .line 736
    .line 737
    iget v9, v10, Lkvr;->b:I

    .line 738
    .line 739
    or-int/lit8 v9, v9, 0x4

    .line 740
    .line 741
    iput v9, v10, Lkvr;->b:I

    .line 742
    .line 743
    invoke-interface {v8}, Lkvi;->b()Lnoi;

    .line 744
    .line 745
    .line 746
    move-result-object v9

    .line 747
    iget-object v9, v9, Lnoi;->b:Ljava/lang/Object;

    .line 748
    .line 749
    check-cast v9, Lj$/util/Optional;

    .line 750
    .line 751
    invoke-virtual {v9}, Lj$/util/Optional;->isPresent()Z

    .line 752
    .line 753
    .line 754
    move-result v9

    .line 755
    if-eqz v9, :cond_20

    .line 756
    .line 757
    invoke-interface {v8}, Lkvi;->b()Lnoi;

    .line 758
    .line 759
    .line 760
    move-result-object v8

    .line 761
    iget-object v8, v8, Lnoi;->b:Ljava/lang/Object;

    .line 762
    .line 763
    check-cast v8, Lj$/util/Optional;

    .line 764
    .line 765
    invoke-virtual {v8}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 766
    .line 767
    .line 768
    move-result-object v8

    .line 769
    invoke-virtual {v7}, Laawz;->O()V

    .line 770
    .line 771
    .line 772
    iget-object v9, v7, Laawz;->b:Laaxe;

    .line 773
    .line 774
    check-cast v9, Lkvr;

    .line 775
    .line 776
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 777
    .line 778
    .line 779
    const/4 v10, 0x2

    .line 780
    iput v10, v9, Lkvr;->c:I

    .line 781
    .line 782
    iput-object v8, v9, Lkvr;->d:Ljava/lang/Object;

    .line 783
    .line 784
    goto :goto_8

    .line 785
    :cond_20
    invoke-interface {v8}, Lkvi;->b()Lnoi;

    .line 786
    .line 787
    .line 788
    move-result-object v8

    .line 789
    iget-object v8, v8, Lnoi;->a:Ljava/lang/Object;

    .line 790
    .line 791
    check-cast v8, Lj$/util/Optional;

    .line 792
    .line 793
    invoke-virtual {v8}, Lj$/util/Optional;->isPresent()Z

    .line 794
    .line 795
    .line 796
    :goto_8
    sget-object v8, Lkvo;->a:Lkvo;

    .line 797
    .line 798
    invoke-virtual {v8}, Laaxe;->n()Laawz;

    .line 799
    .line 800
    .line 801
    move-result-object v8

    .line 802
    invoke-virtual {v8}, Laawz;->O()V

    .line 803
    .line 804
    .line 805
    iget-object v9, v8, Laawz;->b:Laaxe;

    .line 806
    .line 807
    check-cast v9, Lkvo;

    .line 808
    .line 809
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 810
    .line 811
    .line 812
    move-result-object v7

    .line 813
    check-cast v7, Lkvr;

    .line 814
    .line 815
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 816
    .line 817
    .line 818
    iput-object v7, v9, Lkvo;->c:Ljava/lang/Object;

    .line 819
    .line 820
    move/from16 v7, v18

    .line 821
    .line 822
    iput v7, v9, Lkvo;->b:I

    .line 823
    .line 824
    invoke-virtual {v8}, Laawz;->J()Laaxe;

    .line 825
    .line 826
    .line 827
    move-result-object v7

    .line 828
    check-cast v7, Lkvo;

    .line 829
    .line 830
    invoke-interface {v6, v7}, Lacsc;->c(Ljava/lang/Object;)V
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 831
    .line 832
    .line 833
    :goto_9
    :try_start_9
    monitor-exit v2

    .line 834
    iput-boolean v0, v3, Luef;->a:Z

    .line 835
    .line 836
    const/4 v10, 0x2

    .line 837
    iput v10, v3, Luef;->d:I

    .line 838
    .line 839
    invoke-direct {v1, v3}, Luel;->h(Lacvx;)Ljava/lang/Object;

    .line 840
    .line 841
    .line 842
    move-result-object v2

    .line 843
    if-eq v2, v5, :cond_22

    .line 844
    .line 845
    :goto_a
    if-eqz v0, :cond_21

    .line 846
    .line 847
    move/from16 v8, v16

    .line 848
    .line 849
    iput v8, v3, Luef;->d:I

    .line 850
    .line 851
    invoke-virtual {v1}, Luel;->g()Ljava/lang/Object;

    .line 852
    .line 853
    .line 854
    move-result-object v0
    :try_end_9
    .catch Ljava/lang/Exception; {:try_start_9 .. :try_end_9} :catch_2
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 855
    if-eq v0, v5, :cond_22

    .line 856
    .line 857
    :cond_21
    :goto_b
    iget-object v0, v1, Luel;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 858
    .line 859
    const/4 v1, 0x0

    .line 860
    invoke-virtual {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 861
    .line 862
    .line 863
    sget-object v5, Lactx;->a:Lactx;

    .line 864
    .line 865
    :cond_22
    return-object v5

    .line 866
    :catch_0
    move-exception v0

    .line 867
    goto :goto_c

    .line 868
    :catch_1
    move-exception v0

    .line 869
    move-object/from16 v19, v7

    .line 870
    .line 871
    :goto_c
    :try_start_a
    invoke-static {v12}, Ludx;->a(Ljava/io/Closeable;)V

    .line 872
    .line 873
    .line 874
    const/4 v10, 0x0

    .line 875
    aget-object v3, v19, v10

    .line 876
    .line 877
    invoke-static {v3}, Ludx;->a(Ljava/io/Closeable;)V

    .line 878
    .line 879
    .line 880
    throw v0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 881
    :cond_23
    goto/16 :goto_2

    .line 882
    .line 883
    :catchall_2
    move-exception v0

    .line 884
    :try_start_b
    monitor-exit v2

    .line 885
    throw v0
    :try_end_b
    .catch Ljava/lang/Exception; {:try_start_b .. :try_end_b} :catch_2
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 886
    :catch_2
    move-exception v0

    .line 887
    :try_start_c
    sget-object v2, Luel;->a:Lxhg;

    .line 888
    .line 889
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 890
    .line 891
    .line 892
    move-result-object v2

    .line 893
    check-cast v2, Lxhd;

    .line 894
    .line 895
    invoke-interface {v2, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 896
    .line 897
    .line 898
    move-result-object v2

    .line 899
    const-string v3, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl"

    .line 900
    .line 901
    const-string v5, "establishSession"

    .line 902
    .line 903
    const/16 v6, 0x16a

    .line 904
    .line 905
    invoke-interface {v2, v3, v5, v6, v4}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 906
    .line 907
    .line 908
    move-result-object v2

    .line 909
    check-cast v2, Lxhd;

    .line 910
    .line 911
    const-string v3, "Failed to start PrivateArateaClient session."

    .line 912
    .line 913
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 914
    .line 915
    .line 916
    invoke-virtual {v1, v0}, Luel;->e(Ljava/lang/Exception;)V

    .line 917
    .line 918
    .line 919
    throw v0
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_3

    .line 920
    :catchall_3
    move-exception v0

    .line 921
    iget-object v1, v1, Luel;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 922
    .line 923
    const/4 v2, 0x0

    .line 924
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 925
    .line 926
    .line 927
    throw v0

    .line 928
    nop

    .line 929
    :sswitch_data_0
    .sparse-switch
        0x7 -> :sswitch_a
        0x12c -> :sswitch_9
        0x320 -> :sswitch_8
        0x4b0 -> :sswitch_7
        0x578 -> :sswitch_6
        0x579 -> :sswitch_5
        0x5dc -> :sswitch_4
        0x640 -> :sswitch_3
        0x708 -> :sswitch_2
        0x709 -> :sswitch_1
        0x76c -> :sswitch_0
    .end sparse-switch

    .line 930
    .line 931
    .line 932
    .line 933
    .line 934
    .line 935
    .line 936
    .line 937
    .line 938
    .line 939
    .line 940
    .line 941
    .line 942
    .line 943
    .line 944
    .line 945
    .line 946
    .line 947
    .line 948
    .line 949
    .line 950
    .line 951
    .line 952
    .line 953
    .line 954
    .line 955
    .line 956
    .line 957
    .line 958
    .line 959
    .line 960
    .line 961
    .line 962
    .line 963
    .line 964
    .line 965
    .line 966
    .line 967
    .line 968
    .line 969
    .line 970
    .line 971
    .line 972
    .line 973
    .line 974
    .line 975
    :pswitch_data_0
    .packed-switch 0x64
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
    .end packed-switch

    .line 976
    .line 977
    .line 978
    .line 979
    .line 980
    .line 981
    .line 982
    .line 983
    .line 984
    .line 985
    .line 986
    .line 987
    .line 988
    .line 989
    :pswitch_data_1
    .packed-switch 0x190
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
    .end packed-switch

    .line 990
    .line 991
    .line 992
    .line 993
    .line 994
    .line 995
    .line 996
    .line 997
    .line 998
    .line 999
    .line 1000
    .line 1001
    :pswitch_data_2
    .packed-switch 0x2bc
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
    .end packed-switch

    .line 1002
    .line 1003
    .line 1004
    .line 1005
    .line 1006
    .line 1007
    .line 1008
    .line 1009
    .line 1010
    .line 1011
    .line 1012
    .line 1013
    .line 1014
    .line 1015
    :pswitch_data_3
    .packed-switch 0x384
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public final c(Luea;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p2, Luej;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Luej;

    .line 7
    .line 8
    iget v1, v0, Luej;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Luej;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Luej;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Luej;-><init>(Luel;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Luej;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Luej;->c:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-object p1, v0, Luej;->d:Luea;

    .line 37
    .line 38
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    goto :goto_1

    .line 42
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    iput-object p1, v0, Luej;->d:Luea;

    .line 54
    .line 55
    iput v3, v0, Luej;->c:I

    .line 56
    .line 57
    invoke-virtual {p0}, Luel;->g()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    if-eq p2, v1, :cond_3

    .line 62
    .line 63
    :goto_1
    iget-object p2, p1, Luea;->a:Labhf;

    .line 64
    .line 65
    iget p2, p2, Labhf;->f:I

    .line 66
    .line 67
    new-instance v1, Ladby;

    .line 68
    .line 69
    invoke-direct {v1}, Ladby;-><init>()V

    .line 70
    .line 71
    .line 72
    iget-object v0, p0, Luel;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 73
    .line 74
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object p2

    .line 78
    invoke-interface {v0, p2, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    iget-object p2, p0, Luel;->c:Ljava/lang/Object;

    .line 82
    .line 83
    monitor-enter p2

    .line 84
    :try_start_0
    iget-object p0, p0, Luel;->f:Lwrk;

    .line 85
    .line 86
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Ludz;

    .line 91
    .line 92
    invoke-virtual {p0, p1}, Ludz;->c(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 93
    .line 94
    .line 95
    monitor-exit p2

    .line 96
    goto :goto_2

    .line 97
    :catchall_0
    move-exception p0

    .line 98
    monitor-exit p2

    .line 99
    throw p0

    .line 100
    :cond_3
    :goto_2
    return-object v1
.end method

.method public final d()Ladjb;
    .locals 2

    .line 1
    new-instance v0, Ladin;

    .line 2
    .line 3
    iget-object p0, p0, Luel;->j:Ladjd;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-direct {v0, p0, v1}, Ladin;-><init>(Ladjb;Ladds;)V

    .line 7
    .line 8
    .line 9
    return-object v0
.end method

.method public final e(Ljava/lang/Exception;)V
    .locals 3

    .line 1
    iget-object v0, p0, Luel;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    const-string v2, "next(...)"

    .line 16
    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    check-cast v1, Ladby;

    .line 27
    .line 28
    invoke-virtual {v1, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object v0, p0, Luel;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 33
    .line 34
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    check-cast v1, Ladgf;

    .line 56
    .line 57
    invoke-interface {v1, p1}, Ladgf;->u(Ljava/lang/Throwable;)Z

    .line 58
    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_1
    iget-object v0, p0, Luel;->j:Ladjd;

    .line 62
    .line 63
    :goto_2
    invoke-virtual {v0}, Ladjd;->c()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    move-object v2, v1

    .line 68
    check-cast v2, Lueb;

    .line 69
    .line 70
    sget-object v2, Lueb;->d:Lueb;

    .line 71
    .line 72
    invoke-virtual {v0, v1, v2}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    if-eqz v1, :cond_3

    .line 77
    .line 78
    invoke-virtual {p0}, Luel;->f()V

    .line 79
    .line 80
    .line 81
    iget-object p0, p0, Luel;->h:Ljava/util/concurrent/atomic/AtomicReference;

    .line 82
    .line 83
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    check-cast p0, Ladby;

    .line 88
    .line 89
    if-eqz p0, :cond_2

    .line 90
    .line 91
    invoke-virtual {p0, p1}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 92
    .line 93
    .line 94
    :cond_2
    return-void

    .line 95
    :cond_3
    goto :goto_2
.end method

.method public final f()V
    .locals 7

    .line 1
    iget-object v0, p0, Luel;->c:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object v1, p0, Luel;->f:Lwrk;

    .line 5
    .line 6
    invoke-virtual {v1}, Lwrk;->e()Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Ludz;

    .line 11
    .line 12
    sget-object v2, Lwpr;->a:Lwpr;

    .line 13
    .line 14
    iput-object v2, p0, Luel;->f:Lwrk;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    :try_start_1
    invoke-virtual {v1}, Ludz;->a()V
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :catch_0
    move-exception v0

    .line 24
    sget-object v1, Luel;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Lxhd;

    .line 31
    .line 32
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    const-string v2, "com/google/android/libraries/mdi/privatearatea/client/PrivateArateaClientImpl"

    .line 37
    .line 38
    const-string v3, "syncCooldown"

    .line 39
    .line 40
    const/16 v4, 0xd1

    .line 41
    .line 42
    const-string v5, "PrivateArateaClientImpl.kt"

    .line 43
    .line 44
    invoke-interface {v1, v2, v3, v4, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    check-cast v1, Lxhd;

    .line 49
    .line 50
    const-string v2, "Error closing request observer"

    .line 51
    .line 52
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :cond_0
    :goto_0
    iget-object v1, p0, Luel;->j:Ladjd;

    .line 56
    .line 57
    :goto_1
    invoke-virtual {v1}, Ladjd;->c()Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    move-object v2, v0

    .line 62
    check-cast v2, Lueb;

    .line 63
    .line 64
    sget-object v3, Lueb;->d:Lueb;

    .line 65
    .line 66
    if-eq v2, v3, :cond_1

    .line 67
    .line 68
    sget-object v2, Lueb;->a:Lueb;

    .line 69
    .line 70
    :cond_1
    invoke-virtual {v1, v0, v2}, Ladjd;->f(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v0

    .line 74
    if-eqz v0, :cond_4

    .line 75
    .line 76
    iget-object v0, p0, Luel;->l:Ljava/lang/Object;

    .line 77
    .line 78
    monitor-enter v0

    .line 79
    monitor-exit v0

    .line 80
    iget-object v0, p0, Luel;->d:Lj$/util/concurrent/ConcurrentHashMap;

    .line 81
    .line 82
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 83
    .line 84
    .line 85
    move-result-object v1

    .line 86
    invoke-interface {v1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 91
    .line 92
    .line 93
    move-result v2

    .line 94
    const/4 v3, 0x0

    .line 95
    if-eqz v2, :cond_2

    .line 96
    .line 97
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    const-string v4, "next(...)"

    .line 102
    .line 103
    invoke-static {v2, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 104
    .line 105
    .line 106
    check-cast v2, Ladby;

    .line 107
    .line 108
    new-instance v4, Lacdh;

    .line 109
    .line 110
    sget-object v5, Lacdg;->c:Lacdg;

    .line 111
    .line 112
    const-string v6, "Session cooled down or closed due to idle timeout"

    .line 113
    .line 114
    invoke-virtual {v5, v6}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    invoke-direct {v4, v5, v3}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v2, v4}, Ladby;->c(Ljava/lang/Throwable;)Z

    .line 122
    .line 123
    .line 124
    goto :goto_2

    .line 125
    :cond_2
    invoke-virtual {v0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 126
    .line 127
    .line 128
    iget-object p0, p0, Luel;->e:Lj$/util/concurrent/ConcurrentHashMap;

    .line 129
    .line 130
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->values()Ljava/util/Collection;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 139
    .line 140
    .line 141
    move-result v1

    .line 142
    if-eqz v1, :cond_3

    .line 143
    .line 144
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    const-string v2, "next(...)"

    .line 149
    .line 150
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    check-cast v1, Ladgf;

    .line 154
    .line 155
    new-instance v2, Lacdh;

    .line 156
    .line 157
    sget-object v4, Lacdg;->c:Lacdg;

    .line 158
    .line 159
    const-string v5, "Session cooled down or closed due to idle timeout"

    .line 160
    .line 161
    invoke-virtual {v4, v5}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 162
    .line 163
    .line 164
    move-result-object v4

    .line 165
    invoke-direct {v2, v4, v3}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 166
    .line 167
    .line 168
    invoke-interface {v1, v2}, Ladgf;->u(Ljava/lang/Throwable;)Z

    .line 169
    .line 170
    .line 171
    goto :goto_3

    .line 172
    :cond_3
    invoke-virtual {p0}, Lj$/util/concurrent/ConcurrentHashMap;->clear()V

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :cond_4
    goto :goto_1

    .line 177
    :catchall_0
    move-exception p0

    .line 178
    monitor-exit v0

    .line 179
    throw p0
.end method

.method public final g()Ljava/lang/Object;
    .locals 6

    .line 1
    iget-object v0, p0, Luel;->b:Lued;

    .line 2
    .line 3
    iget-object v0, v0, Lued;->b:Luec;

    .line 4
    .line 5
    iget-object v1, p0, Luel;->l:Ljava/lang/Object;

    .line 6
    .line 7
    monitor-enter v1

    .line 8
    :try_start_0
    iget-object v0, v0, Luec;->a:Lj$/time/Duration;

    .line 9
    .line 10
    iget-object v2, p0, Luel;->n:Ladds;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    invoke-interface {v2, v3}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    iget-object v2, p0, Luel;->g:Ladci;

    .line 19
    .line 20
    new-instance v4, Lthk;

    .line 21
    .line 22
    const/4 v5, 0x4

    .line 23
    invoke-direct {v4, v0, p0, v3, v5}, Lthk;-><init>(Lj$/time/Duration;Luel;Lacvx;I)V

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    const/4 v5, 0x3

    .line 28
    invoke-static {v2, v3, v0, v4, v5}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    iput-object v0, p0, Luel;->n:Ladds;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    monitor-exit v1

    .line 35
    sget-object p0, Lactx;->a:Lactx;

    .line 36
    .line 37
    return-object p0

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    monitor-exit v1

    .line 40
    throw p0
.end method
