.class public final Lsqf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lspy;

.field public final c:Ltgb;

.field public final d:Ltad;

.field public final e:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public final f:Ltjz;

.field public final g:Lssp;

.field public final h:Ljava/util/concurrent/Executor;

.field public final i:Ltea;

.field public final j:Ltfm;

.field public final k:Ltkw;

.field public final l:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public m:Ltjn;

.field public n:Lbdi;

.field public final o:Ljava/lang/String;

.field public final p:Ltfc;

.field public final q:Lswf;

.field public final r:Lacjv;

.field private final s:Lycb;

.field private final t:Ltkn;

.field private final u:Lmph;

.field private final v:Luci;

.field private final w:Llhc;

.field private final x:Lacjv;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lsqf;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Ltjn;Lacjv;Lswf;Ltad;Luci;Llhc;Lspy;Ltea;Ltfc;Lucg;Ltkn;Lssp;Lucg;Lycf;Lmph;Ltkw;)V
    .locals 10

    move-object/from16 v0, p14

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v2, 0x0

    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v1, p0, Lsqf;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    new-instance v1, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    invoke-direct {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    iput-object v1, p0, Lsqf;->l:Ljava/util/concurrent/atomic/AtomicBoolean;

    const/4 v1, 0x0

    iput-object v1, p0, Lsqf;->n:Lbdi;

    iput-object p1, p0, Lsqf;->m:Ltjn;

    iput-object p2, p0, Lsqf;->x:Lacjv;

    iput-object p3, p0, Lsqf;->q:Lswf;

    move-object/from16 p2, p11

    iput-object p2, p0, Lsqf;->t:Ltkn;

    move-object/from16 p2, p12

    iput-object p2, p0, Lsqf;->g:Lssp;

    move-object/from16 p2, p8

    iput-object p2, p0, Lsqf;->i:Ltea;

    move-object/from16 p2, p9

    iput-object p2, p0, Lsqf;->p:Ltfc;

    move-object/from16 p2, p15

    iput-object p2, p0, Lsqf;->u:Lmph;

    iget-object p2, p1, Ltjn;->e:Lj$/time/Duration;

    new-instance p3, Lsbh;

    const/16 v2, 0x8

    .line 3
    invoke-direct {p3, p0, v2}, Lsbh;-><init>(Ljava/lang/Object;I)V

    new-instance v2, Ltjz;

    .line 4
    invoke-direct {v2, p2, p3, v0}, Ltjz;-><init>(Lj$/time/Duration;Ljava/lang/Runnable;Lycf;)V

    iput-object v2, p0, Lsqf;->f:Ltjz;

    move-object/from16 v8, p7

    iput-object v8, p0, Lsqf;->b:Lspy;

    new-instance p2, Lacjv;

    .line 5
    invoke-direct {p2, p0}, Lacjv;-><init>(Lsqf;)V

    iput-object p2, p0, Lsqf;->r:Lacjv;

    move-object/from16 p3, p16

    iput-object p3, p0, Lsqf;->k:Ltkw;

    iput-object v0, p0, Lsqf;->h:Ljava/util/concurrent/Executor;

    .line 6
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    new-instance v9, Lacjv;

    invoke-direct {v9, p2}, Lacjv;-><init>(Ljava/lang/Object;)V

    move-object/from16 p3, p13

    iget-object p3, p3, Lucg;->a:Ljava/lang/Object;

    check-cast p3, Lysr;

    iget-object v2, p3, Lysr;->b:Ljava/lang/Object;

    check-cast v2, Labuc;

    iget-object v2, v2, Labuc;->a:Ljava/lang/Object;

    .line 7
    move-object v3, v2

    check-cast v3, Lucg;

    iget-object v2, p3, Lysr;->c:Ljava/lang/Object;

    invoke-interface {v2}, Labug;->get()Ljava/lang/Object;

    move-result-object v2

    move-object v4, v2

    check-cast v4, Luci;

    new-instance v5, Lsqc;

    .line 8
    invoke-direct {v5}, Lsqc;-><init>()V

    .line 9
    invoke-static {}, Lppx;->a()Lqhw;

    move-result-object v6

    iget-object p3, p3, Lysr;->a:Ljava/lang/Object;

    .line 10
    invoke-interface {p3}, Labug;->get()Ljava/lang/Object;

    move-result-object p3

    move-object v7, p3

    check-cast v7, Lmph;

    new-instance v2, Ltfm;

    .line 11
    invoke-direct/range {v2 .. v9}, Ltfm;-><init>(Lucg;Luci;Lsqc;Lqhw;Lmph;Ltfo;Lacjv;)V

    iput-object v2, p0, Lsqf;->j:Ltfm;

    iget-object p3, p1, Ltjn;->g:Ljava/lang/String;

    move-object/from16 v3, p10

    iget-object v3, v3, Lucg;->a:Ljava/lang/Object;

    check-cast v3, Lucg;

    iget-object v3, v3, Lucg;->a:Ljava/lang/Object;

    check-cast v3, Labuc;

    iget-object v3, v3, Labuc;->a:Ljava/lang/Object;

    .line 12
    check-cast v3, Lucg;

    .line 13
    invoke-static {}, Lnqj;->c()Lycf;

    move-result-object v4

    new-instance v5, Ltgb;

    move-object/from16 p9, p2

    move-object/from16 p8, p3

    move-object/from16 p12, v2

    move-object/from16 p10, v3

    move-object/from16 p11, v4

    move-object/from16 p7, v5

    .line 14
    invoke-direct/range {p7 .. p12}, Ltgb;-><init>(Ljava/lang/String;Lacjv;Lucg;Lycf;Ltfm;)V

    move-object/from16 p2, p7

    iput-object p2, p0, Lsqf;->c:Ltgb;

    iput-object p4, p0, Lsqf;->d:Ltad;

    iput-object p5, p0, Lsqf;->v:Luci;

    move-object/from16 p2, p6

    iput-object p2, p0, Lsqf;->w:Llhc;

    new-instance p2, Lpx;

    const/16 p3, 0xf

    invoke-direct {p2, p0, p1, p3, v1}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 15
    invoke-static {p2}, Lbou;->C(Lbdk;)Lycb;

    move-result-object p2

    new-instance p3, Llax;

    const/16 v1, 0x10

    invoke-direct {p3, v1}, Llax;-><init>(I)V

    const-class v1, Ljava/lang/Throwable;

    .line 16
    invoke-static {p2, v1, p3, v0}, Lxzi;->g(Lycb;Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object p2

    iput-object p2, p0, Lsqf;->s:Lycb;

    const-string p2, "Dictation#"

    iget-object p1, p1, Ltjn;->g:Ljava/lang/String;

    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    move-result-object p1

    iput-object p1, p0, Lsqf;->o:Ljava/lang/String;

    return-void
.end method


# virtual methods
.method final declared-synchronized a()Lycb;
    .locals 13

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    sget-object v0, Lsqf;->a:Lxhg;

    .line 3
    .line 4
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    check-cast v0, Lxhd;

    .line 9
    .line 10
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 11
    .line 12
    const-string v2, "start"

    .line 13
    .line 14
    const-string v3, "Dictation.java"

    .line 15
    .line 16
    const/16 v4, 0xa6

    .line 17
    .line 18
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "Starting %s [SD]"

    .line 25
    .line 26
    iget-object v2, p0, Lsqf;->o:Ljava/lang/String;

    .line 27
    .line 28
    invoke-interface {v0, v1, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lsqf;->c()V

    .line 32
    .line 33
    .line 34
    new-instance v0, Lsqe;

    .line 35
    .line 36
    invoke-direct {v0, p0}, Lsqe;-><init>(Ljava/lang/Object;)V

    .line 37
    .line 38
    .line 39
    iget-object v1, p0, Lsqf;->m:Ltjn;

    .line 40
    .line 41
    iget-object v1, v1, Ltjn;->h:Lkyd;

    .line 42
    .line 43
    sget-object v2, Lspy;->a:Lxhg;

    .line 44
    .line 45
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 50
    .line 51
    const-string v4, "start"

    .line 52
    .line 53
    const-string v5, "AudioSession.kt"

    .line 54
    .line 55
    const/16 v6, 0x4d

    .line 56
    .line 57
    invoke-interface {v2, v3, v4, v6, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    check-cast v2, Lxhd;

    .line 62
    .line 63
    const-string v3, "Starting: %s [SD]"

    .line 64
    .line 65
    iget-object v4, p0, Lsqf;->b:Lspy;

    .line 66
    .line 67
    iget-object v6, v4, Lspy;->o:Ljava/lang/String;

    .line 68
    .line 69
    invoke-interface {v2, v3, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    iget-object v2, v4, Lspy;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 73
    .line 74
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    if-nez v3, :cond_3

    .line 79
    .line 80
    iget-object v3, v4, Lspy;->k:Ljava/util/concurrent/atomic/AtomicReference;

    .line 81
    .line 82
    invoke-virtual {v3, v1}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 83
    .line 84
    .line 85
    iget-object v1, v4, Lspy;->m:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 86
    .line 87
    const/4 v3, 0x0

    .line 88
    invoke-virtual {v1, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 89
    .line 90
    .line 91
    iget-object v1, v4, Lspy;->p:Lsqt;

    .line 92
    .line 93
    iget-object v7, v1, Lsqt;->g:Ljava/io/InputStream;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 94
    .line 95
    if-nez v7, :cond_2

    .line 96
    .line 97
    :try_start_1
    const-string v7, "MicrophoneInputStreamWrapperImpl.kt"
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 98
    .line 99
    :try_start_2
    sget-object v8, Lsqt;->a:Lxhg;

    .line 100
    .line 101
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 102
    .line 103
    .line 104
    move-result-object v9

    .line 105
    const-string v10, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/MicrophoneInputStreamWrapperImpl"

    .line 106
    .line 107
    const-string v11, "open"

    .line 108
    .line 109
    const/16 v12, 0x40

    .line 110
    .line 111
    invoke-interface {v9, v10, v11, v12, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v9

    .line 115
    check-cast v9, Lxhd;

    .line 116
    .line 117
    const-string v10, "Attempting to open mic [SD]"

    .line 118
    .line 119
    invoke-interface {v9, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    iget-object v9, v1, Lsqt;->g:Ljava/io/InputStream;

    .line 123
    .line 124
    if-eqz v9, :cond_0

    .line 125
    .line 126
    invoke-virtual {v8}, Lxgw;->d()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/MicrophoneInputStreamWrapperImpl"

    .line 131
    .line 132
    const-string v6, "open"

    .line 133
    .line 134
    const/16 v8, 0x42

    .line 135
    .line 136
    invoke-interface {v1, v2, v6, v8, v7}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    check-cast v1, Lxhd;

    .line 141
    .line 142
    const-string v2, "inputStream is already open, Ignoring call to open [SD]"

    .line 143
    .line 144
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_0
    invoke-static {}, Lswj;->b()Ljava/io/InputStream;

    .line 149
    .line 150
    .line 151
    move-result-object v7

    .line 152
    iput-object v7, v1, Lsqt;->g:Ljava/io/InputStream;

    .line 153
    .line 154
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 155
    .line 156
    .line 157
    move-result-wide v7

    .line 158
    iput-wide v7, v1, Lsqt;->m:J

    .line 159
    .line 160
    iput-object v6, v1, Lsqt;->h:Ljava/lang/String;

    .line 161
    .line 162
    iput-object v2, v1, Lsqt;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 163
    .line 164
    const/16 v2, 0x3e80

    .line 165
    .line 166
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    iput-object v2, v1, Lsqt;->j:Ljava/lang/Integer;
    :try_end_2
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 171
    .line 172
    :goto_0
    :try_start_3
    iget-object v1, v4, Lspy;->d:Ltea;

    .line 173
    .line 174
    invoke-interface {v1}, Ltea;->G()V

    .line 175
    .line 176
    .line 177
    new-instance v1, Ltli;

    .line 178
    .line 179
    iget-object v2, v4, Lspy;->f:Landroid/content/Context;

    .line 180
    .line 181
    invoke-direct {v1, v2}, Ltli;-><init>(Landroid/content/Context;)V

    .line 182
    .line 183
    .line 184
    const-string v2, "audio/wav"

    .line 185
    .line 186
    const/4 v5, 0x0

    .line 187
    invoke-virtual {v1, v2, v5}, Ltli;->c(Ljava/lang/String;Ltln;)V

    .line 188
    .line 189
    .line 190
    invoke-virtual {v1}, Ltli;->f()Z

    .line 191
    .line 192
    .line 193
    move-result v2

    .line 194
    if-eqz v2, :cond_1

    .line 195
    .line 196
    iput-object v1, v4, Lspy;->n:Ltli;

    .line 197
    .line 198
    :cond_1
    iget-object v1, v4, Lspy;->e:Ladci;

    .line 199
    .line 200
    new-instance v2, Lqk;

    .line 201
    .line 202
    const/16 v6, 0x14

    .line 203
    .line 204
    invoke-direct {v2, v4, v0, v5, v6}, Lqk;-><init>(Lspy;Lsqe;Lacvx;I)V

    .line 205
    .line 206
    .line 207
    const/4 v0, 0x3

    .line 208
    invoke-static {v1, v5, v3, v2, v0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 209
    .line 210
    .line 211
    sget-object v0, Lvgp;->a:Lvgp;

    .line 212
    .line 213
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    invoke-static {v0}, Lvge;->f(Laawz;)Lcdy;

    .line 218
    .line 219
    .line 220
    move-result-object v0

    .line 221
    iget-object v1, v0, Lcdy;->a:Ljava/lang/Object;

    .line 222
    .line 223
    sget-object v2, Lvgq;->b:Lvgq;

    .line 224
    .line 225
    move-object v4, v1

    .line 226
    check-cast v4, Laawz;

    .line 227
    .line 228
    invoke-virtual {v4}, Laawz;->O()V

    .line 229
    .line 230
    .line 231
    check-cast v1, Laawz;

    .line 232
    .line 233
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 234
    .line 235
    check-cast v1, Lvgp;

    .line 236
    .line 237
    iget v2, v2, Lvgq;->e:I

    .line 238
    .line 239
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 240
    .line 241
    .line 242
    move-result-object v2

    .line 243
    iput-object v2, v1, Lvgp;->c:Ljava/lang/Object;

    .line 244
    .line 245
    const/4 v2, 0x1

    .line 246
    iput v2, v1, Lvgp;->b:I

    .line 247
    .line 248
    invoke-virtual {v0}, Lcdy;->J()Lvgp;

    .line 249
    .line 250
    .line 251
    move-result-object v0

    .line 252
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 253
    .line 254
    .line 255
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 256
    goto :goto_1

    .line 257
    :catch_0
    move-exception v0

    .line 258
    :try_start_4
    throw v0
    :try_end_4
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_0

    .line 259
    :catch_1
    move-exception v0

    .line 260
    :try_start_5
    sget-object v1, Lspy;->a:Lxhg;

    .line 261
    .line 262
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    check-cast v1, Lxhd;

    .line 267
    .line 268
    invoke-interface {v1, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    const-string v1, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 273
    .line 274
    const-string v2, "start"

    .line 275
    .line 276
    const/16 v4, 0x5b

    .line 277
    .line 278
    invoke-interface {v0, v1, v2, v4, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 279
    .line 280
    .line 281
    move-result-object v0

    .line 282
    check-cast v0, Lxhd;

    .line 283
    .line 284
    const-string v1, "Failed to open audio source [SD]"

    .line 285
    .line 286
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    sget-object v0, Lvgp;->a:Lvgp;

    .line 290
    .line 291
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    invoke-static {v0}, Lvge;->f(Laawz;)Lcdy;

    .line 296
    .line 297
    .line 298
    move-result-object v0

    .line 299
    iget-object v1, v0, Lcdy;->a:Ljava/lang/Object;

    .line 300
    .line 301
    sget-object v2, Lvgo;->b:Lvgo;

    .line 302
    .line 303
    move-object v4, v1

    .line 304
    check-cast v4, Laawz;

    .line 305
    .line 306
    invoke-virtual {v4}, Laawz;->O()V

    .line 307
    .line 308
    .line 309
    check-cast v1, Laawz;

    .line 310
    .line 311
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 312
    .line 313
    check-cast v1, Lvgp;

    .line 314
    .line 315
    iget v2, v2, Lvgo;->aq:I

    .line 316
    .line 317
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 318
    .line 319
    .line 320
    move-result-object v2

    .line 321
    iput-object v2, v1, Lvgp;->c:Ljava/lang/Object;

    .line 322
    .line 323
    const/4 v2, 0x2

    .line 324
    iput v2, v1, Lvgp;->b:I

    .line 325
    .line 326
    invoke-virtual {v0}, Lcdy;->J()Lvgp;

    .line 327
    .line 328
    .line 329
    move-result-object v0

    .line 330
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 331
    .line 332
    .line 333
    move-result-object v0

    .line 334
    :goto_1
    new-instance v1, Lrvg;

    .line 335
    .line 336
    const/4 v2, 0x5

    .line 337
    invoke-direct {v1, p0, v2}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 338
    .line 339
    .line 340
    new-instance v2, Lrvg;

    .line 341
    .line 342
    const/4 v4, 0x6

    .line 343
    invoke-direct {v2, p0, v4}, Lrvg;-><init>(Ljava/lang/Object;I)V

    .line 344
    .line 345
    .line 346
    new-instance v4, Ltjr;

    .line 347
    .line 348
    invoke-direct {v4, v1, v2}, Ltjr;-><init>(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V

    .line 349
    .line 350
    .line 351
    iget-object v1, p0, Lsqf;->h:Ljava/util/concurrent/Executor;

    .line 352
    .line 353
    invoke-static {v0, v4, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 354
    .line 355
    .line 356
    iget-object v0, p0, Lsqf;->p:Ltfc;

    .line 357
    .line 358
    sget-object v1, Ltfc;->a:Lxhg;

    .line 359
    .line 360
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 361
    .line 362
    .line 363
    move-result-object v1

    .line 364
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/multilang/MultilangConditionManagerImpl"

    .line 365
    .line 366
    const-string v4, "reset"

    .line 367
    .line 368
    const-string v5, "MultilangConditionManagerImpl.kt"

    .line 369
    .line 370
    const/16 v6, 0x77

    .line 371
    .line 372
    invoke-interface {v1, v2, v4, v6, v5}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 373
    .line 374
    .line 375
    move-result-object v1

    .line 376
    check-cast v1, Lxhd;

    .line 377
    .line 378
    const-string v2, "Resetting multilang condition state [SD]"

    .line 379
    .line 380
    invoke-interface {v1, v2}, Lxhd;->t(Ljava/lang/String;)V

    .line 381
    .line 382
    .line 383
    iget-object v0, v0, Ltfc;->b:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 384
    .line 385
    invoke-virtual {v0, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 386
    .line 387
    .line 388
    iget-object v0, p0, Lsqf;->r:Lacjv;

    .line 389
    .line 390
    new-instance v1, Ltjo;

    .line 391
    .line 392
    sget-object v2, Labat;->b:Labat;

    .line 393
    .line 394
    invoke-direct {v1, v2, v0}, Ltjo;-><init>(Labat;Lacjv;)V

    .line 395
    .line 396
    .line 397
    invoke-static {v1}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 398
    .line 399
    .line 400
    move-result-object v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 401
    monitor-exit p0

    .line 402
    return-object v0

    .line 403
    :cond_2
    :try_start_6
    new-instance v0, Ljava/lang/Exception;

    .line 404
    .line 405
    const-string v1, "duplicate call to AudioSession.start()"

    .line 406
    .line 407
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 408
    .line 409
    .line 410
    throw v0

    .line 411
    :cond_3
    new-instance v0, Ljava/lang/Exception;

    .line 412
    .line 413
    const-string v1, "start() after stop()"

    .line 414
    .line 415
    invoke-direct {v0, v1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 416
    .line 417
    .line 418
    throw v0

    .line 419
    :goto_2
    monitor-exit p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 420
    throw v0

    .line 421
    :catchall_0
    move-exception v0

    .line 422
    goto :goto_2
.end method

.method public final declared-synchronized b(Labat;)Lycb;
    .locals 14

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lsqf;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 3
    .line 4
    const/4 v1, 0x1

    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-virtual {v0, v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 7
    .line 8
    .line 9
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    :try_start_1
    iget-object p1, p0, Lsqf;->s:Lycb;

    .line 13
    .line 14
    invoke-static {p1}, Ltjs;->b(Lycb;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 18
    monitor-exit p0

    .line 19
    return-object p1

    .line 20
    :cond_0
    :try_start_2
    sget-object v0, Lsqf;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    check-cast v3, Lxhd;

    .line 27
    .line 28
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 29
    .line 30
    const-string v5, "stop"

    .line 31
    .line 32
    const-string v6, "Dictation.java"

    .line 33
    .line 34
    const/16 v7, 0x14b

    .line 35
    .line 36
    invoke-interface {v3, v4, v5, v7, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lxhd;

    .line 41
    .line 42
    iget-object v4, p0, Lsqf;->o:Ljava/lang/String;

    .line 43
    .line 44
    new-instance v5, Luuk;

    .line 45
    .line 46
    invoke-direct {v5, p1}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 47
    .line 48
    .line 49
    const-string v7, "Stopping %s with status %s [SD]"

    .line 50
    .line 51
    invoke-interface {v3, v7, v4, v5}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    new-instance v3, Lwys;

    .line 55
    .line 56
    const/4 v4, 0x4

    .line 57
    invoke-direct {v3, v4}, Lwym;-><init>(I)V

    .line 58
    .line 59
    .line 60
    iget-object v5, p0, Lsqf;->f:Ltjz;

    .line 61
    .line 62
    const/4 v7, 0x0

    .line 63
    invoke-virtual {v5, v7}, Ltjz;->c(Lycb;)V

    .line 64
    .line 65
    .line 66
    iget-object v5, p0, Lsqf;->b:Lspy;

    .line 67
    .line 68
    sget-object v8, Lspy;->a:Lxhg;

    .line 69
    .line 70
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object v9

    .line 74
    const-string v10, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 75
    .line 76
    const-string v11, "stop"

    .line 77
    .line 78
    const-string v12, "AudioSession.kt"

    .line 79
    .line 80
    const/16 v13, 0x7e

    .line 81
    .line 82
    invoke-interface {v9, v10, v11, v13, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object v9

    .line 86
    check-cast v9, Lxhd;

    .line 87
    .line 88
    const-string v10, "Stopping: %s [SD]"

    .line 89
    .line 90
    iget-object v11, v5, Lspy;->o:Ljava/lang/String;

    .line 91
    .line 92
    invoke-interface {v9, v10, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 93
    .line 94
    .line 95
    iget-object v9, v5, Lspy;->i:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 96
    .line 97
    invoke-virtual {v9, v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 98
    .line 99
    .line 100
    move-result v9
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 101
    if-eqz v9, :cond_1

    .line 102
    .line 103
    :try_start_3
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v8

    .line 107
    const-string v9, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/AudioSession"

    .line 108
    .line 109
    const-string v10, "stop"

    .line 110
    .line 111
    const/16 v13, 0x80

    .line 112
    .line 113
    invoke-interface {v8, v9, v10, v13, v12}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v8

    .line 117
    check-cast v8, Lxhd;

    .line 118
    .line 119
    const-string v9, "Stopping the audio capture for: %s [SD]"

    .line 120
    .line 121
    invoke-interface {v8, v9, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v5}, Lspy;->a()Lycb;

    .line 125
    .line 126
    .line 127
    move-result-object v5
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 128
    goto :goto_0

    .line 129
    :cond_1
    :try_start_4
    invoke-static {v7}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    :goto_0
    invoke-virtual {v3, v5}, Lwys;->h(Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    iget-object v5, p0, Lsqf;->c:Ltgb;

    .line 137
    .line 138
    new-instance v8, Lryv;

    .line 139
    .line 140
    invoke-direct {v8, v5, v4}, Lryv;-><init>(Ljava/lang/Object;I)V

    .line 141
    .line 142
    .line 143
    iget-object v4, v5, Ltgb;->b:Ljava/util/concurrent/Executor;

    .line 144
    .line 145
    invoke-static {v8, v4}, Lxku;->am(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    .line 146
    .line 147
    .line 148
    move-result-object v4

    .line 149
    invoke-virtual {v3, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 150
    .line 151
    .line 152
    iget-object v4, p0, Lsqf;->j:Ltfm;

    .line 153
    .line 154
    sget-object v5, Lspt;->a:Lspt;

    .line 155
    .line 156
    invoke-virtual {v4, v5}, Ltfm;->b(Lspt;)V

    .line 157
    .line 158
    .line 159
    iget-object v4, p0, Lsqf;->x:Lacjv;

    .line 160
    .line 161
    new-instance v5, Lsqg;

    .line 162
    .line 163
    iget-object v4, v4, Lacjv;->a:Ljava/lang/Object;

    .line 164
    .line 165
    invoke-direct {v5, v4, p0, v1}, Lsqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 166
    .line 167
    .line 168
    check-cast v4, Lsqi;

    .line 169
    .line 170
    invoke-virtual {v4, v5}, Lsqi;->a(Ljava/lang/Runnable;)Lycb;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    new-array v2, v2, [Ljava/lang/Object;

    .line 175
    .line 176
    const-string v4, "Forgetting dictation failed. [SD]"

    .line 177
    .line 178
    invoke-static {v1, v4, v2}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    iget-object v1, p0, Lsqf;->d:Ltad;

    .line 182
    .line 183
    invoke-interface {v1, p1}, Ltad;->e(Labat;)V

    .line 184
    .line 185
    .line 186
    sget-object v1, Labat;->z:Labat;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 187
    .line 188
    if-ne p1, v1, :cond_2

    .line 189
    .line 190
    :try_start_5
    iget-object v1, p0, Lsqf;->p:Ltfc;

    .line 191
    .line 192
    invoke-virtual {v1}, Ltfc;->c()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 193
    .line 194
    .line 195
    :cond_2
    :try_start_6
    iget-object v10, p0, Lsqf;->n:Lbdi;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 196
    .line 197
    if-nez v10, :cond_3

    .line 198
    .line 199
    :try_start_7
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    check-cast p1, Lxhd;

    .line 204
    .line 205
    const-string v0, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 206
    .line 207
    const-string v1, "stop"

    .line 208
    .line 209
    const/16 v2, 0x160

    .line 210
    .line 211
    invoke-interface {p1, v0, v1, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 212
    .line 213
    .line 214
    move-result-object p1

    .line 215
    check-cast p1, Lxhd;

    .line 216
    .line 217
    const-string v0, "Completer is null. [SD]"

    .line 218
    .line 219
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 220
    .line 221
    .line 222
    iget-object p1, p0, Lsqf;->s:Lycb;

    .line 223
    .line 224
    invoke-static {p1}, Ltjs;->b(Lycb;)Lycb;

    .line 225
    .line 226
    .line 227
    move-result-object p1
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_0

    .line 228
    monitor-exit p0

    .line 229
    goto :goto_1

    .line 230
    :catchall_0
    move-exception v0

    .line 231
    move-object p1, v0

    .line 232
    move-object v9, p0

    .line 233
    goto :goto_2

    .line 234
    :cond_3
    :try_start_8
    invoke-virtual {v3}, Lwys;->g()Lwyx;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    invoke-static {v0}, Ltjs;->e(Ljava/lang/Iterable;)Lycb;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    new-instance v8, Lgnr;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 243
    .line 244
    const/16 v12, 0x13

    .line 245
    .line 246
    const/4 v13, 0x0

    .line 247
    move-object v9, p0

    .line 248
    move-object v11, p1

    .line 249
    :try_start_9
    invoke-direct/range {v8 .. v13}, Lgnr;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 250
    .line 251
    .line 252
    new-instance p0, Lrve;

    .line 253
    .line 254
    const/4 p1, 0x5

    .line 255
    invoke-direct {p0, v9, v10, p1, v7}, Lrve;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 256
    .line 257
    .line 258
    new-instance p1, Ltjr;

    .line 259
    .line 260
    invoke-direct {p1, v8, p0}, Ltjr;-><init>(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V

    .line 261
    .line 262
    .line 263
    iget-object p0, v9, Lsqf;->h:Ljava/util/concurrent/Executor;

    .line 264
    .line 265
    invoke-static {v0, p1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 266
    .line 267
    .line 268
    iget-object p0, v9, Lsqf;->s:Lycb;

    .line 269
    .line 270
    invoke-static {p0}, Ltjs;->b(Lycb;)Lycb;

    .line 271
    .line 272
    .line 273
    move-result-object p1
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 274
    monitor-exit v9

    .line 275
    :goto_1
    return-object p1

    .line 276
    :catchall_1
    move-exception v0

    .line 277
    move-object v9, p0

    .line 278
    move-object p1, v0

    .line 279
    :goto_2
    :try_start_a
    monitor-exit v9
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 280
    throw p1

    .line 281
    :catchall_2
    move-exception v0

    .line 282
    move-object p1, v0

    .line 283
    goto :goto_2
.end method

.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lsqf;->f:Ltjz;

    .line 2
    .line 3
    invoke-virtual {p0}, Ltjz;->a()Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ltjz;->b()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final d(Lbdi;Labat;)V
    .locals 3

    .line 1
    invoke-virtual {p1, p2}, Lbdi;->b(Ljava/lang/Object;)Z

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Lsqf;->m:Ltjn;

    .line 5
    .line 6
    iget-object v0, p1, Ltjn;->g:Ljava/lang/String;

    .line 7
    .line 8
    iget-object v1, p0, Lsqf;->i:Ltea;

    .line 9
    .line 10
    iget-object v2, p0, Lsqf;->p:Ltfc;

    .line 11
    .line 12
    invoke-virtual {v2}, Ltfc;->a()Ltfd;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    invoke-interface {v1, v0, p2, p1, v2}, Ltea;->p(Ljava/lang/String;Labat;Ltjn;Ltfd;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lsqf;->g:Lssp;

    .line 20
    .line 21
    const/4 p2, 0x0

    .line 22
    iput-boolean p2, p1, Lssp;->c:Z

    .line 23
    .line 24
    iget-object p1, p0, Lsqf;->w:Llhc;

    .line 25
    .line 26
    sget-object p2, Lkxw;->a:Lkxw;

    .line 27
    .line 28
    invoke-virtual {p1, p2}, Llhc;->T(Lkxw;)V

    .line 29
    .line 30
    .line 31
    iget-object p0, p0, Lsqf;->t:Ltkn;

    .line 32
    .line 33
    iget-object p0, p0, Ltkn;->b:Ltje;

    .line 34
    .line 35
    invoke-virtual {p0}, Ltje;->b()V

    .line 36
    .line 37
    .line 38
    return-void
.end method

.method public final declared-synchronized e(Lvgp;)V
    .locals 11

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lsqf;->e:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 3
    .line 4
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_8

    .line 9
    .line 10
    iget v0, p1, Lvgp;->b:I

    .line 11
    .line 12
    const-string v1, "Dictation.java"

    .line 13
    .line 14
    const/4 v2, 0x1

    .line 15
    const/4 v3, 0x2

    .line 16
    if-ne v0, v2, :cond_2

    .line 17
    .line 18
    iget-object v0, p0, Lsqf;->i:Ltea;

    .line 19
    .line 20
    iget-object v4, p0, Lsqf;->m:Ltjn;

    .line 21
    .line 22
    iget-object v5, v4, Ltjn;->g:Ljava/lang/String;

    .line 23
    .line 24
    iget-object v4, v4, Ltjn;->h:Lkyd;

    .line 25
    .line 26
    invoke-interface {v0, v5, v4}, Ltea;->u(Ljava/lang/String;Lkyd;)V

    .line 27
    .line 28
    .line 29
    sget-object v0, Lsqf;->a:Lxhg;

    .line 30
    .line 31
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const-string v4, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 38
    .line 39
    const-string v5, "onStartAudioSessionDone"

    .line 40
    .line 41
    const/16 v6, 0xca

    .line 42
    .line 43
    invoke-interface {v0, v4, v5, v6, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Lxhd;

    .line 48
    .line 49
    iget-object v1, p0, Lsqf;->b:Lspy;

    .line 50
    .line 51
    iget v4, p1, Lvgp;->b:I

    .line 52
    .line 53
    if-ne v4, v2, :cond_0

    .line 54
    .line 55
    iget-object p1, p1, Lvgp;->c:Ljava/lang/Object;

    .line 56
    .line 57
    check-cast p1, Ljava/lang/Integer;

    .line 58
    .line 59
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    invoke-static {p1}, Lvgq;->b(I)Lvgq;

    .line 64
    .line 65
    .line 66
    move-result-object p1

    .line 67
    if-nez p1, :cond_1

    .line 68
    .line 69
    sget-object p1, Lvgq;->a:Lvgq;

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_0
    sget-object p1, Lvgq;->a:Lvgq;

    .line 73
    .line 74
    :cond_1
    :goto_0
    iget-object v1, v1, Lspy;->o:Ljava/lang/String;

    .line 75
    .line 76
    new-instance v2, Luuk;

    .line 77
    .line 78
    invoke-direct {v2, p1}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 79
    .line 80
    .line 81
    const-string p1, "%s started with %s [SD]"

    .line 82
    .line 83
    invoke-interface {v0, p1, v1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    iget-object p1, p0, Lsqf;->d:Ltad;

    .line 87
    .line 88
    iget-object v0, p0, Lsqf;->m:Ltjn;

    .line 89
    .line 90
    invoke-interface {p1, v0}, Ltad;->h(Ltjn;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {p0}, Lsqf;->i()V

    .line 94
    .line 95
    .line 96
    sget-object p1, Lkyz;->a:Lkyz;

    .line 97
    .line 98
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    iget-object v0, p0, Lsqf;->u:Lmph;

    .line 103
    .line 104
    invoke-interface {v0}, Lmph;->a()J

    .line 105
    .line 106
    .line 107
    move-result-wide v0

    .line 108
    invoke-virtual {p1}, Laawz;->O()V

    .line 109
    .line 110
    .line 111
    iget-object v2, p1, Laawz;->b:Laaxe;

    .line 112
    .line 113
    check-cast v2, Lkyz;

    .line 114
    .line 115
    iput v3, v2, Lkyz;->b:I

    .line 116
    .line 117
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 118
    .line 119
    .line 120
    move-result-object v0

    .line 121
    iput-object v0, v2, Lkyz;->c:Ljava/lang/Object;

    .line 122
    .line 123
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    check-cast p1, Lkyz;

    .line 128
    .line 129
    iget-object v0, p0, Lsqf;->c:Ltgb;

    .line 130
    .line 131
    iget-object v1, p0, Lsqf;->m:Ltjn;

    .line 132
    .line 133
    iget-object v3, v1, Ltjn;->b:Ljava/util/Locale;

    .line 134
    .line 135
    iget-object v4, v1, Ltjn;->c:Ljava/lang/String;

    .line 136
    .line 137
    iget-object v5, p0, Lsqf;->r:Lacjv;

    .line 138
    .line 139
    iget-object v10, v1, Ltjn;->h:Lkyd;

    .line 140
    .line 141
    new-instance v2, Ltjy;

    .line 142
    .line 143
    const/4 v8, 0x0

    .line 144
    const/4 v9, 0x0

    .line 145
    const/4 v6, 0x0

    .line 146
    const/4 v7, 0x0

    .line 147
    invoke-direct/range {v2 .. v10}, Ltjy;-><init>(Ljava/util/Locale;Ljava/lang/String;Lacjv;ZZZZLkyd;)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v0, v2}, Ltgb;->a(Ltjy;)Lycb;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    new-instance v1, Lrve;

    .line 155
    .line 156
    const/4 v2, 0x6

    .line 157
    const/4 v3, 0x0

    .line 158
    invoke-direct {v1, p0, p1, v2, v3}, Lrve;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 159
    .line 160
    .line 161
    new-instance p1, Lmta;

    .line 162
    .line 163
    const/16 v2, 0xc

    .line 164
    .line 165
    invoke-direct {p1, v2}, Lmta;-><init>(I)V

    .line 166
    .line 167
    .line 168
    new-instance v2, Ltjr;

    .line 169
    .line 170
    invoke-direct {v2, v1, p1}, Ltjr;-><init>(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)V

    .line 171
    .line 172
    .line 173
    iget-object p1, p0, Lsqf;->h:Ljava/util/concurrent/Executor;

    .line 174
    .line 175
    invoke-static {v0, v2, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 176
    .line 177
    .line 178
    monitor-exit p0

    .line 179
    goto :goto_3

    .line 180
    :cond_2
    :try_start_1
    sget-object v0, Lsqf;->a:Lxhg;

    .line 181
    .line 182
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    check-cast v0, Lxhd;

    .line 187
    .line 188
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 189
    .line 190
    const-string v4, "onStartAudioSessionDone"

    .line 191
    .line 192
    const/16 v5, 0xbd

    .line 193
    .line 194
    invoke-interface {v0, v2, v4, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 195
    .line 196
    .line 197
    move-result-object v0

    .line 198
    check-cast v0, Lxhd;

    .line 199
    .line 200
    iget-object v1, p0, Lsqf;->b:Lspy;

    .line 201
    .line 202
    iget v2, p1, Lvgp;->b:I

    .line 203
    .line 204
    if-ne v2, v3, :cond_3

    .line 205
    .line 206
    iget-object v2, p1, Lvgp;->c:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast v2, Ljava/lang/Integer;

    .line 209
    .line 210
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 211
    .line 212
    .line 213
    move-result v2

    .line 214
    invoke-static {v2}, Lvgo;->b(I)Lvgo;

    .line 215
    .line 216
    .line 217
    move-result-object v2

    .line 218
    if-nez v2, :cond_4

    .line 219
    .line 220
    sget-object v2, Lvgo;->a:Lvgo;

    .line 221
    .line 222
    goto :goto_1

    .line 223
    :cond_3
    sget-object v2, Lvgo;->a:Lvgo;

    .line 224
    .line 225
    :cond_4
    :goto_1
    iget-object v1, v1, Lspy;->o:Ljava/lang/String;

    .line 226
    .line 227
    new-instance v4, Luuk;

    .line 228
    .line 229
    invoke-direct {v4, v2}, Luuk;-><init>(Ljava/lang/Enum;)V

    .line 230
    .line 231
    .line 232
    const-string v2, "%s failed to start with %s [SD]"

    .line 233
    .line 234
    invoke-interface {v0, v2, v1, v4}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 235
    .line 236
    .line 237
    sget-object v0, Lsnk;->ae:Lomh;

    .line 238
    .line 239
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v0

    .line 243
    check-cast v0, Ljava/lang/Boolean;

    .line 244
    .line 245
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 246
    .line 247
    .line 248
    move-result v0

    .line 249
    if-eqz v0, :cond_7

    .line 250
    .line 251
    iget v0, p1, Lvgp;->b:I

    .line 252
    .line 253
    if-ne v0, v3, :cond_5

    .line 254
    .line 255
    iget-object p1, p1, Lvgp;->c:Ljava/lang/Object;

    .line 256
    .line 257
    check-cast p1, Ljava/lang/Integer;

    .line 258
    .line 259
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 260
    .line 261
    .line 262
    move-result p1

    .line 263
    invoke-static {p1}, Lvgo;->b(I)Lvgo;

    .line 264
    .line 265
    .line 266
    move-result-object p1

    .line 267
    if-nez p1, :cond_6

    .line 268
    .line 269
    sget-object p1, Lvgo;->a:Lvgo;

    .line 270
    .line 271
    goto :goto_2

    .line 272
    :cond_5
    sget-object p1, Lvgo;->a:Lvgo;

    .line 273
    .line 274
    :cond_6
    :goto_2
    sget-object v0, Lvgo;->b:Lvgo;

    .line 275
    .line 276
    if-ne p1, v0, :cond_7

    .line 277
    .line 278
    iget-object p1, p0, Lsqf;->d:Ltad;

    .line 279
    .line 280
    invoke-interface {p1}, Ltad;->p()V

    .line 281
    .line 282
    .line 283
    :cond_7
    sget-object p1, Labat;->s:Labat;

    .line 284
    .line 285
    invoke-virtual {p0, p1}, Lsqf;->g(Labat;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 286
    .line 287
    .line 288
    :cond_8
    monitor-exit p0

    .line 289
    :goto_3
    return-void

    .line 290
    :goto_4
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 291
    throw p1

    .line 292
    :catchall_0
    move-exception v0

    .line 293
    move-object p1, v0

    .line 294
    goto :goto_4
.end method

.method public final f(Ljava/util/Locale;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lsqf;->v:Luci;

    .line 2
    .line 3
    invoke-virtual {v0}, Luci;->n()Lszc;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v0, v0, Lszc;->c:Lesx;

    .line 8
    .line 9
    iget-boolean v0, v0, Lesx;->H:Z

    .line 10
    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    iget-object v0, p0, Lsqf;->m:Ltjn;

    .line 14
    .line 15
    iget-object v0, v0, Ltjn;->h:Lkyd;

    .line 16
    .line 17
    invoke-static {v0}, Lvki;->be(Lkyd;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v1, 0x0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    sget-object v0, Lsnk;->N:Lomh;

    .line 25
    .line 26
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Ljava/lang/Boolean;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    iget-object v0, p0, Lsqf;->t:Ltkn;

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Ltkn;->a(Ljava/util/Locale;)Lycb;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    new-array v2, v1, [Ljava/lang/Object;

    .line 45
    .line 46
    const-string v3, "Pre-warming speech alternatives cache failed. [SD]"

    .line 47
    .line 48
    invoke-static {v0, v3, v2}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    iget-object v0, p0, Lsqf;->m:Ltjn;

    .line 52
    .line 53
    iget-object v0, v0, Ltjn;->h:Lkyd;

    .line 54
    .line 55
    invoke-static {v0}, Lvki;->bf(Lkyd;)Z

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    if-eqz v0, :cond_1

    .line 60
    .line 61
    iget-object p0, p0, Lsqf;->g:Lssp;

    .line 62
    .line 63
    invoke-virtual {p0, p1}, Lssp;->a(Ljava/util/Locale;)Lycb;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    new-array p1, v1, [Ljava/lang/Object;

    .line 68
    .line 69
    const-string v0, "Pre-warming formatter cache failed. [SD]"

    .line 70
    .line 71
    invoke-static {p0, v0, p1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    :cond_1
    return-void
.end method

.method public final g(Labat;)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Lsqf;->b(Labat;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p1, 0x0

    .line 6
    new-array p1, p1, [Ljava/lang/Object;

    .line 7
    .line 8
    const-string v0, "Failed to stop dictation. [SD]"

    .line 9
    .line 10
    invoke-static {p0, v0, p1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final declared-synchronized h(Lkxd;)V
    .locals 2

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lsqf;->m:Ltjn;

    .line 3
    .line 4
    new-instance v1, Lyjr;

    .line 5
    .line 6
    invoke-direct {v1, v0}, Lyjr;-><init>(Ltjn;)V

    .line 7
    .line 8
    .line 9
    iput-object p1, v1, Lyjr;->e:Ljava/lang/Object;

    .line 10
    .line 11
    invoke-virtual {v1}, Lyjr;->b()Ltjn;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lsqf;->m:Ltjn;

    .line 16
    .line 17
    iget-object v0, p0, Lsqf;->d:Ltad;

    .line 18
    .line 19
    invoke-interface {v0, p1}, Ltad;->w(Ltjn;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 20
    .line 21
    .line 22
    monitor-exit p0

    .line 23
    return-void

    .line 24
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 25
    throw p1

    .line 26
    :catchall_0
    move-exception p1

    .line 27
    goto :goto_0
.end method

.method public final i()V
    .locals 4

    .line 1
    iget-object v0, p0, Lsqf;->v:Luci;

    .line 2
    .line 3
    invoke-virtual {v0}, Luci;->n()Lszc;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v0, v0, Lszc;->c:Lesx;

    .line 8
    .line 9
    iget-object v0, v0, Lesx;->c:Laaxu;

    .line 10
    .line 11
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Lsqm;

    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    invoke-direct {v1, v2}, Lsqm;-><init>(I)V

    .line 19
    .line 20
    .line 21
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    new-instance v1, Lonv;

    .line 26
    .line 27
    const/4 v2, 0x6

    .line 28
    invoke-direct {v1, v2}, Lonv;-><init>(I)V

    .line 29
    .line 30
    .line 31
    invoke-static {v1}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Ljava/util/List;

    .line 40
    .line 41
    const-string v1, "locales"

    .line 42
    .line 43
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    new-instance v1, Lthk;

    .line 47
    .line 48
    iget-object p0, p0, Lsqf;->k:Ltkw;

    .line 49
    .line 50
    const/4 v2, 0x0

    .line 51
    const/4 v3, 0x3

    .line 52
    invoke-direct {v1, p0, v0, v2, v3}, Lthk;-><init>(Ltkw;Ljava/util/Collection;Lacvx;I)V

    .line 53
    .line 54
    .line 55
    iget-object p0, p0, Ltkw;->a:Ladci;

    .line 56
    .line 57
    const/4 v0, 0x0

    .line 58
    invoke-static {p0, v0, v1, v3}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    const-string v1, "Tracking dictation usage failed. [SD]"

    .line 63
    .line 64
    new-array v0, v0, [Ljava/lang/Object;

    .line 65
    .line 66
    invoke-static {p0, v1, v0}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 67
    .line 68
    .line 69
    return-void
.end method

.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Lsqf;->m:Ltjn;

    .line 2
    .line 3
    iget-object p0, p0, Ltjn;->g:Ljava/lang/String;

    .line 4
    .line 5
    const-string v0, "Dictation#"

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method
