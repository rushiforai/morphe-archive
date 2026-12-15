.class final Limx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/Handler$Callback;


# static fields
.field static final a:Lmli;

.field private static final f:Lxaf;


# instance fields
.field public volatile b:Lpab;

.field c:J

.field volatile d:Z

.field e:Z

.field private final g:Lqhw;

.field private h:Z

.field private final i:Limo;


# direct methods
.method static constructor <clinit>()V
    .locals 9

    .line 1
    sget-object v0, Lmli;->a:Lmli;

    .line 2
    .line 3
    sput-object v0, Limx;->a:Lmli;

    .line 4
    .line 5
    const/16 v0, 0xe

    .line 6
    .line 7
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x7

    .line 12
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    const/4 v2, 0x6

    .line 17
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    const/16 v3, 0xb

    .line 22
    .line 23
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    const/16 v4, 0xc

    .line 28
    .line 29
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 30
    .line 31
    .line 32
    move-result-object v4

    .line 33
    const/16 v5, 0xa

    .line 34
    .line 35
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 36
    .line 37
    .line 38
    move-result-object v5

    .line 39
    const/16 v6, 0x20

    .line 40
    .line 41
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object v6

    .line 45
    const/4 v7, 0x5

    .line 46
    new-array v7, v7, [Ljava/lang/Integer;

    .line 47
    .line 48
    const/4 v8, 0x0

    .line 49
    aput-object v6, v7, v8

    .line 50
    .line 51
    const/16 v6, 0x8

    .line 52
    .line 53
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 54
    .line 55
    .line 56
    move-result-object v6

    .line 57
    const/4 v8, 0x1

    .line 58
    aput-object v6, v7, v8

    .line 59
    .line 60
    const/16 v6, 0x11

    .line 61
    .line 62
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    const/4 v8, 0x2

    .line 67
    aput-object v6, v7, v8

    .line 68
    .line 69
    const/16 v6, 0x1b

    .line 70
    .line 71
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 72
    .line 73
    .line 74
    move-result-object v6

    .line 75
    const/4 v8, 0x3

    .line 76
    aput-object v6, v7, v8

    .line 77
    .line 78
    const/16 v6, 0x1e

    .line 79
    .line 80
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 81
    .line 82
    .line 83
    move-result-object v6

    .line 84
    const/4 v8, 0x4

    .line 85
    aput-object v6, v7, v8

    .line 86
    .line 87
    move-object v6, v7

    .line 88
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 89
    .line 90
    .line 91
    move-result-object v0

    .line 92
    sput-object v0, Limx;->f:Lxaf;

    .line 93
    .line 94
    return-void
.end method

.method public constructor <init>(Limo;Lqhw;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Limx;->b:Lpab;

    .line 6
    .line 7
    const-wide/16 v0, 0x0

    .line 8
    .line 9
    iput-wide v0, p0, Limx;->c:J

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    iput-boolean v0, p0, Limx;->d:Z

    .line 13
    .line 14
    iput-object p1, p0, Limx;->i:Limo;

    .line 15
    .line 16
    iput-object p2, p0, Limx;->g:Lqhw;

    .line 17
    .line 18
    return-void
.end method

.method static a(Lmla;)Z
    .locals 2

    .line 1
    sget-object v0, Limx;->f:Lxaf;

    .line 2
    .line 3
    iget p0, p0, Lmla;->c:I

    .line 4
    .line 5
    invoke-static {p0}, Lkwf;->m(I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-nez p0, :cond_0

    .line 11
    .line 12
    move p0, v1

    .line 13
    :cond_0
    add-int/lit8 p0, p0, -0x1

    .line 14
    .line 15
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {v0, p0}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    :cond_1
    return v1
.end method

.method private final b(Lmla;)Lmkt;
    .locals 6

    .line 1
    const-string v0, "SessionExecutor$ExecutorMainCallback.evaluate"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    sget-object v0, Lmkt;->a:Lmkt;

    .line 7
    .line 8
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-virtual {v0}, Laawz;->O()V

    .line 13
    .line 14
    .line 15
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 16
    .line 17
    check-cast v1, Lmkt;

    .line 18
    .line 19
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    iput-object p1, v1, Lmkt;->c:Lmla;

    .line 23
    .line 24
    iget v2, v1, Lmkt;->b:I

    .line 25
    .line 26
    or-int/lit8 v2, v2, 0x1

    .line 27
    .line 28
    iput v2, v1, Lmkt;->b:I

    .line 29
    .line 30
    sget-object v1, Limx;->a:Lmli;

    .line 31
    .line 32
    invoke-virtual {v0}, Laawz;->O()V

    .line 33
    .line 34
    .line 35
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 36
    .line 37
    check-cast v2, Lmkt;

    .line 38
    .line 39
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    iput-object v1, v2, Lmkt;->d:Lmli;

    .line 43
    .line 44
    iget v1, v2, Lmkt;->b:I

    .line 45
    .line 46
    or-int/lit8 v1, v1, 0x2

    .line 47
    .line 48
    iput v1, v2, Lmkt;->b:I

    .line 49
    .line 50
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    check-cast v0, Lmkt;

    .line 55
    .line 56
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 57
    .line 58
    .line 59
    move-result-wide v1

    .line 60
    invoke-static {v0}, Limo;->a(Lmkt;)Lmkt;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 65
    .line 66
    .line 67
    move-result-wide v3

    .line 68
    iget p1, p1, Lmla;->c:I

    .line 69
    .line 70
    invoke-static {p1}, Lkwf;->m(I)I

    .line 71
    .line 72
    .line 73
    move-result p1

    .line 74
    if-eqz p1, :cond_0

    .line 75
    .line 76
    const/4 v5, 0x4

    .line 77
    if-ne p1, v5, :cond_0

    .line 78
    .line 79
    iget-object p0, p0, Limx;->g:Lqhw;

    .line 80
    .line 81
    sget-object p1, Limi;->a:Limi;

    .line 82
    .line 83
    sub-long/2addr v3, v1

    .line 84
    invoke-interface {p0, p1, v3, v4}, Lqhw;->p(Lqif;J)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 85
    .line 86
    .line 87
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 88
    .line 89
    .line 90
    return-object v0

    .line 91
    :catchall_0
    move-exception p0

    .line 92
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 93
    .line 94
    .line 95
    throw p0
.end method


# virtual methods
.method public final handleMessage(Landroid/os/Message;)Z
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget v2, v1, Landroid/os/Message;->what:I

    .line 6
    .line 7
    const/16 v3, 0x14

    .line 8
    .line 9
    const/16 v4, 0x11

    .line 10
    .line 11
    const/4 v5, 0x3

    .line 12
    const/4 v8, 0x2

    .line 13
    const-string v9, "SessionExecutor.java"

    .line 14
    .line 15
    const-string v10, "com/google/android/apps/inputmethod/libs/mozc/session/SessionExecutor$ExecutorMainCallback"

    .line 16
    .line 17
    const/4 v11, 0x0

    .line 18
    const/4 v12, 0x1

    .line 19
    packed-switch v2, :pswitch_data_0

    .line 20
    .line 21
    .line 22
    return v11

    .line 23
    :pswitch_0
    iget-object v0, v1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 24
    .line 25
    check-cast v0, Limy;

    .line 26
    .line 27
    iget-object v1, v0, Limy;->c:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v1, Landroid/os/Handler;

    .line 30
    .line 31
    invoke-virtual {v1, v8, v0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-virtual {v1, v0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 36
    .line 37
    .line 38
    goto/16 :goto_8

    .line 39
    .line 40
    :pswitch_1
    iget-object v0, v1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 41
    .line 42
    check-cast v0, Limy;

    .line 43
    .line 44
    iget-object v1, v0, Limy;->c:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast v1, Landroid/os/Handler;

    .line 47
    .line 48
    invoke-virtual {v1, v11, v0}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-virtual {v1, v0}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 53
    .line 54
    .line 55
    goto/16 :goto_8

    .line 56
    .line 57
    :pswitch_2
    iget-object v1, v1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast v1, Lmla;

    .line 60
    .line 61
    iget v2, v1, Lmla;->b:I

    .line 62
    .line 63
    and-int/lit16 v2, v2, 0x100

    .line 64
    .line 65
    if-eqz v2, :cond_1

    .line 66
    .line 67
    sget-object v2, Lmla;->a:Lmla;

    .line 68
    .line 69
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 70
    .line 71
    .line 72
    move-result-object v2

    .line 73
    invoke-virtual {v2}, Laawz;->O()V

    .line 74
    .line 75
    .line 76
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 77
    .line 78
    check-cast v3, Lmla;

    .line 79
    .line 80
    iput v4, v3, Lmla;->c:I

    .line 81
    .line 82
    iget v4, v3, Lmla;->b:I

    .line 83
    .line 84
    or-int/2addr v4, v12

    .line 85
    iput v4, v3, Lmla;->b:I

    .line 86
    .line 87
    iget-object v1, v1, Lmla;->j:Lmln;

    .line 88
    .line 89
    if-nez v1, :cond_0

    .line 90
    .line 91
    sget-object v1, Lmln;->a:Lmln;

    .line 92
    .line 93
    :cond_0
    invoke-virtual {v2}, Laawz;->O()V

    .line 94
    .line 95
    .line 96
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 97
    .line 98
    check-cast v3, Lmla;

    .line 99
    .line 100
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    iput-object v1, v3, Lmla;->j:Lmln;

    .line 104
    .line 105
    iget v1, v3, Lmla;->b:I

    .line 106
    .line 107
    or-int/lit16 v1, v1, 0x100

    .line 108
    .line 109
    iput v1, v3, Lmla;->b:I

    .line 110
    .line 111
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 112
    .line 113
    .line 114
    move-result-object v1

    .line 115
    check-cast v1, Lmla;

    .line 116
    .line 117
    invoke-direct {v0, v1}, Limx;->b(Lmla;)Lmkt;

    .line 118
    .line 119
    .line 120
    goto/16 :goto_8

    .line 121
    .line 122
    :cond_1
    sget-object v0, Limz;->a:Lxhg;

    .line 123
    .line 124
    sget-object v1, Lood;->a:Lood;

    .line 125
    .line 126
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    const-string v1, "setRequest"

    .line 131
    .line 132
    const/16 v2, 0x26b

    .line 133
    .line 134
    invoke-interface {v0, v10, v1, v2, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 135
    .line 136
    .line 137
    move-result-object v0

    .line 138
    check-cast v0, Lxhd;

    .line 139
    .line 140
    const-string v1, "There is no request."

    .line 141
    .line 142
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 143
    .line 144
    .line 145
    goto/16 :goto_8

    .line 146
    .line 147
    :pswitch_3
    iget-object v1, v1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast v1, Lacbx;

    .line 150
    .line 151
    iget-object v2, v1, Lacbx;->a:Ljava/lang/Object;

    .line 152
    .line 153
    check-cast v2, Lmla;

    .line 154
    .line 155
    invoke-static {v2}, Limx;->a(Lmla;)Z

    .line 156
    .line 157
    .line 158
    move-result v4

    .line 159
    if-eqz v4, :cond_9

    .line 160
    .line 161
    sget-object v0, Limz;->a:Lxhg;

    .line 162
    .line 163
    sget-object v1, Lood;->a:Lood;

    .line 164
    .line 165
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    const-string v1, "evaluateSynchronously"

    .line 170
    .line 171
    const/16 v4, 0x25a

    .line 172
    .line 173
    invoke-interface {v0, v10, v1, v4, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    check-cast v0, Lxhd;

    .line 178
    .line 179
    iget v1, v2, Lmla;->c:I

    .line 180
    .line 181
    invoke-static {v1}, Lkwf;->m(I)I

    .line 182
    .line 183
    .line 184
    move-result v1

    .line 185
    if-eqz v1, :cond_2

    .line 186
    .line 187
    const/16 v2, 0x12

    .line 188
    .line 189
    if-eq v1, v2, :cond_8

    .line 190
    .line 191
    if-eq v1, v3, :cond_7

    .line 192
    .line 193
    const/16 v2, 0x1c

    .line 194
    .line 195
    if-eq v1, v2, :cond_6

    .line 196
    .line 197
    const/16 v2, 0x1f

    .line 198
    .line 199
    if-eq v1, v2, :cond_5

    .line 200
    .line 201
    const/16 v2, 0x21

    .line 202
    .line 203
    if-eq v1, v2, :cond_4

    .line 204
    .line 205
    const/16 v2, 0x22

    .line 206
    .line 207
    if-eq v1, v2, :cond_3

    .line 208
    .line 209
    packed-switch v1, :pswitch_data_1

    .line 210
    .line 211
    .line 212
    const-string v1, "null"

    .line 213
    .line 214
    goto :goto_0

    .line 215
    :pswitch_4
    const-string v1, "RELOAD_AND_WAIT"

    .line 216
    .line 217
    goto :goto_0

    .line 218
    :pswitch_5
    const-string v1, "NO_OPERATION"

    .line 219
    .line 220
    goto :goto_0

    .line 221
    :pswitch_6
    const-string v1, "CLEANUP"

    .line 222
    .line 223
    goto :goto_0

    .line 224
    :pswitch_7
    const-string v1, "CLEAR_USER_PREDICTION"

    .line 225
    .line 226
    goto :goto_0

    .line 227
    :pswitch_8
    const-string v1, "CLEAR_USER_HISTORY"

    .line 228
    .line 229
    goto :goto_0

    .line 230
    :pswitch_9
    const-string v1, "RELOAD"

    .line 231
    .line 232
    goto :goto_0

    .line 233
    :pswitch_a
    const-string v1, "SHUTDOWN"

    .line 234
    .line 235
    goto :goto_0

    .line 236
    :pswitch_b
    const-string v1, "SYNC_DATA"

    .line 237
    .line 238
    goto :goto_0

    .line 239
    :pswitch_c
    const-string v1, "SET_CONFIG"

    .line 240
    .line 241
    goto :goto_0

    .line 242
    :pswitch_d
    const-string v1, "GET_CONFIG"

    .line 243
    .line 244
    goto :goto_0

    .line 245
    :pswitch_e
    const-string v1, "SEND_COMMAND"

    .line 246
    .line 247
    goto :goto_0

    .line 248
    :pswitch_f
    const-string v1, "TEST_SEND_KEY"

    .line 249
    .line 250
    goto :goto_0

    .line 251
    :pswitch_10
    const-string v1, "SEND_KEY"

    .line 252
    .line 253
    goto :goto_0

    .line 254
    :pswitch_11
    const-string v1, "DELETE_SESSION"

    .line 255
    .line 256
    goto :goto_0

    .line 257
    :pswitch_12
    const-string v1, "CREATE_SESSION"

    .line 258
    .line 259
    goto :goto_0

    .line 260
    :cond_2
    :pswitch_13
    const-string v1, "NONE"

    .line 261
    .line 262
    goto :goto_0

    .line 263
    :cond_3
    const-string v1, "NUM_OF_COMMANDS"

    .line 264
    .line 265
    goto :goto_0

    .line 266
    :cond_4
    const-string v1, "ADD_USER_HISTORY"

    .line 267
    .line 268
    goto :goto_0

    .line 269
    :cond_5
    const-string v1, "RELOAD_SUPPLEMENTAL_MODEL"

    .line 270
    .line 271
    goto :goto_0

    .line 272
    :cond_6
    const-string v1, "SEND_ENGINE_RELOAD_REQUEST"

    .line 273
    .line 274
    goto :goto_0

    .line 275
    :cond_7
    const-string v1, "GET_SERVER_VERSION"

    .line 276
    .line 277
    goto :goto_0

    .line 278
    :cond_8
    const-string v1, "SET_REQUEST"

    .line 279
    .line 280
    :goto_0
    const-string v2, "We expect only non-session-id-related input for synchronous evaluation: %s"

    .line 281
    .line 282
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 283
    .line 284
    .line 285
    goto/16 :goto_8

    .line 286
    .line 287
    :cond_9
    invoke-direct {v0, v2}, Limx;->b(Lmla;)Lmkt;

    .line 288
    .line 289
    .line 290
    move-result-object v0

    .line 291
    iput-object v0, v1, Lacbx;->c:Ljava/lang/Object;

    .line 292
    .line 293
    iget-object v0, v1, Lacbx;->b:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast v0, Ljava/util/concurrent/CountDownLatch;

    .line 296
    .line 297
    invoke-virtual {v0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 298
    .line 299
    .line 300
    goto/16 :goto_8

    .line 301
    .line 302
    :pswitch_14
    iget-object v2, v1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 303
    .line 304
    check-cast v2, Limt;

    .line 305
    .line 306
    invoke-virtual {v1}, Landroid/os/Message;->getTarget()Landroid/os/Handler;

    .line 307
    .line 308
    .line 309
    move-result-object v1

    .line 310
    iget-object v4, v2, Limt;->b:Lmla;

    .line 311
    .line 312
    iget v13, v4, Lmla;->b:I

    .line 313
    .line 314
    and-int/lit8 v13, v13, 0x4

    .line 315
    .line 316
    if-eqz v13, :cond_e

    .line 317
    .line 318
    iget-object v13, v4, Lmla;->e:Lmle;

    .line 319
    .line 320
    if-nez v13, :cond_a

    .line 321
    .line 322
    sget-object v13, Lmle;->b:Lmle;

    .line 323
    .line 324
    :cond_a
    iget v13, v13, Lmle;->c:I

    .line 325
    .line 326
    and-int/lit8 v13, v13, 0x4

    .line 327
    .line 328
    if-eqz v13, :cond_d

    .line 329
    .line 330
    iget-object v13, v4, Lmla;->e:Lmle;

    .line 331
    .line 332
    if-nez v13, :cond_b

    .line 333
    .line 334
    sget-object v13, Lmle;->b:Lmle;

    .line 335
    .line 336
    :cond_b
    iget v13, v13, Lmle;->e:I

    .line 337
    .line 338
    invoke-static {v13}, Lmld;->b(I)Lmld;

    .line 339
    .line 340
    .line 341
    move-result-object v13

    .line 342
    if-nez v13, :cond_c

    .line 343
    .line 344
    sget-object v13, Lmld;->a:Lmld;

    .line 345
    .line 346
    :cond_c
    sget-object v14, Lmld;->m:Lmld;

    .line 347
    .line 348
    if-ne v13, v14, :cond_e

    .line 349
    .line 350
    :cond_d
    invoke-virtual {v1, v5}, Landroid/os/Handler;->hasMessages(I)Z

    .line 351
    .line 352
    .line 353
    move-result v1

    .line 354
    if-eqz v1, :cond_e

    .line 355
    .line 356
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 357
    .line 358
    .line 359
    move-result-object v1

    .line 360
    invoke-virtual {v1}, Laawz;->O()V

    .line 361
    .line 362
    .line 363
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 364
    .line 365
    check-cast v4, Lmla;

    .line 366
    .line 367
    iget v13, v4, Lmla;->b:I

    .line 368
    .line 369
    or-int/lit16 v13, v13, 0x200

    .line 370
    .line 371
    iput v13, v4, Lmla;->b:I

    .line 372
    .line 373
    iput-boolean v11, v4, Lmla;->l:Z

    .line 374
    .line 375
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 376
    .line 377
    .line 378
    move-result-object v1

    .line 379
    move-object v4, v1

    .line 380
    check-cast v4, Lmla;

    .line 381
    .line 382
    :cond_e
    invoke-static {v4}, Limx;->a(Lmla;)Z

    .line 383
    .line 384
    .line 385
    move-result v1

    .line 386
    const/16 v13, 0xa

    .line 387
    .line 388
    const/4 v14, 0x5

    .line 389
    const/16 v15, 0x8

    .line 390
    .line 391
    if-eqz v1, :cond_1e

    .line 392
    .line 393
    const-wide/16 v16, 0x0

    .line 394
    .line 395
    iget-wide v6, v0, Limx;->c:J

    .line 396
    .line 397
    cmp-long v1, v6, v16

    .line 398
    .line 399
    if-eqz v1, :cond_f

    .line 400
    .line 401
    move/from16 v18, v8

    .line 402
    .line 403
    goto/16 :goto_3

    .line 404
    .line 405
    :cond_f
    sget-object v1, Lmla;->a:Lmla;

    .line 406
    .line 407
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 408
    .line 409
    .line 410
    move-result-object v1

    .line 411
    invoke-virtual {v1}, Laawz;->O()V

    .line 412
    .line 413
    .line 414
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 415
    .line 416
    check-cast v6, Lmla;

    .line 417
    .line 418
    iput v12, v6, Lmla;->c:I

    .line 419
    .line 420
    iget v7, v6, Lmla;->b:I

    .line 421
    .line 422
    or-int/2addr v7, v12

    .line 423
    iput v7, v6, Lmla;->b:I

    .line 424
    .line 425
    sget-object v6, Lmks;->a:Lmks;

    .line 426
    .line 427
    invoke-virtual {v6}, Laaxe;->n()Laawz;

    .line 428
    .line 429
    .line 430
    move-result-object v6

    .line 431
    invoke-virtual {v6}, Laawz;->O()V

    .line 432
    .line 433
    .line 434
    iget-object v7, v6, Laawz;->b:Laaxe;

    .line 435
    .line 436
    check-cast v7, Lmks;

    .line 437
    .line 438
    iput v12, v7, Lmks;->c:I

    .line 439
    .line 440
    move/from16 v18, v8

    .line 441
    .line 442
    iget v8, v7, Lmks;->b:I

    .line 443
    .line 444
    or-int/2addr v8, v12

    .line 445
    iput v8, v7, Lmks;->b:I

    .line 446
    .line 447
    invoke-virtual {v1}, Laawz;->O()V

    .line 448
    .line 449
    .line 450
    iget-object v7, v1, Laawz;->b:Laaxe;

    .line 451
    .line 452
    check-cast v7, Lmla;

    .line 453
    .line 454
    invoke-virtual {v6}, Laawz;->J()Laaxe;

    .line 455
    .line 456
    .line 457
    move-result-object v6

    .line 458
    check-cast v6, Lmks;

    .line 459
    .line 460
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 461
    .line 462
    .line 463
    iput-object v6, v7, Lmla;->i:Lmks;

    .line 464
    .line 465
    iget v6, v7, Lmla;->b:I

    .line 466
    .line 467
    or-int/lit8 v6, v6, 0x40

    .line 468
    .line 469
    iput v6, v7, Lmla;->b:I

    .line 470
    .line 471
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 472
    .line 473
    .line 474
    move-result-object v1

    .line 475
    check-cast v1, Lmla;

    .line 476
    .line 477
    invoke-direct {v0, v1}, Limx;->b(Lmla;)Lmkt;

    .line 478
    .line 479
    .line 480
    move-result-object v1

    .line 481
    iget-object v1, v1, Lmkt;->d:Lmli;

    .line 482
    .line 483
    if-nez v1, :cond_10

    .line 484
    .line 485
    sget-object v1, Lmli;->a:Lmli;

    .line 486
    .line 487
    :cond_10
    iget-wide v6, v1, Lmli;->c:J

    .line 488
    .line 489
    iput-wide v6, v0, Limx;->c:J

    .line 490
    .line 491
    iget v6, v1, Lmli;->b:I

    .line 492
    .line 493
    const/high16 v7, 0x10000

    .line 494
    .line 495
    and-int/2addr v6, v7

    .line 496
    if-eqz v6, :cond_1d

    .line 497
    .line 498
    iget-object v6, v1, Lmli;->l:Lmlz;

    .line 499
    .line 500
    if-nez v6, :cond_11

    .line 501
    .line 502
    sget-object v6, Lmlz;->a:Lmlz;

    .line 503
    .line 504
    :cond_11
    iget v6, v6, Lmlz;->b:I

    .line 505
    .line 506
    invoke-static {v6}, Lkwf;->l(I)I

    .line 507
    .line 508
    .line 509
    move-result v6

    .line 510
    if-nez v6, :cond_12

    .line 511
    .line 512
    move v6, v12

    .line 513
    :cond_12
    if-ne v6, v5, :cond_15

    .line 514
    .line 515
    iget-object v5, v1, Lmli;->l:Lmlz;

    .line 516
    .line 517
    if-nez v5, :cond_13

    .line 518
    .line 519
    sget-object v5, Lmlz;->a:Lmlz;

    .line 520
    .line 521
    :cond_13
    iget-object v5, v5, Lmlz;->c:Lmly;

    .line 522
    .line 523
    if-nez v5, :cond_14

    .line 524
    .line 525
    sget-object v5, Lmly;->a:Lmly;

    .line 526
    .line 527
    :cond_14
    iget-object v5, v5, Lmly;->c:Ljava/lang/String;

    .line 528
    .line 529
    invoke-static {v5}, Limp;->a(Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    iput-boolean v12, v0, Limx;->e:Z

    .line 533
    .line 534
    goto :goto_1

    .line 535
    :cond_15
    const/4 v5, 0x7

    .line 536
    if-eq v6, v5, :cond_16

    .line 537
    .line 538
    const/4 v5, 0x6

    .line 539
    if-eq v6, v5, :cond_16

    .line 540
    .line 541
    if-eq v6, v14, :cond_16

    .line 542
    .line 543
    if-eq v6, v15, :cond_16

    .line 544
    .line 545
    if-ne v6, v13, :cond_17

    .line 546
    .line 547
    :cond_16
    iput-boolean v11, v0, Limx;->e:Z

    .line 548
    .line 549
    :cond_17
    :goto_1
    sget-object v5, Limz;->a:Lxhg;

    .line 550
    .line 551
    iget-boolean v7, v0, Limx;->e:Z

    .line 552
    .line 553
    if-eqz v7, :cond_18

    .line 554
    .line 555
    sget-object v7, Lood;->INFO:Ljava/util/logging/Level;

    .line 556
    .line 557
    goto :goto_2

    .line 558
    :cond_18
    sget-object v7, Lood;->SEVERE:Ljava/util/logging/Level;

    .line 559
    .line 560
    :goto_2
    invoke-virtual {v5, v7}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 561
    .line 562
    .line 563
    move-result-object v5

    .line 564
    const-string v7, "ensureSession"

    .line 565
    .line 566
    const/16 v8, 0x1c3

    .line 567
    .line 568
    invoke-interface {v5, v10, v7, v8, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 569
    .line 570
    .line 571
    move-result-object v5

    .line 572
    check-cast v5, Lxhd;

    .line 573
    .line 574
    invoke-static {v6}, Lkwf;->k(I)Ljava/lang/String;

    .line 575
    .line 576
    .line 577
    move-result-object v6

    .line 578
    iget-object v7, v1, Lmli;->l:Lmlz;

    .line 579
    .line 580
    if-nez v7, :cond_19

    .line 581
    .line 582
    sget-object v7, Lmlz;->a:Lmlz;

    .line 583
    .line 584
    :cond_19
    iget-object v7, v7, Lmlz;->c:Lmly;

    .line 585
    .line 586
    if-nez v7, :cond_1a

    .line 587
    .line 588
    sget-object v7, Lmly;->a:Lmly;

    .line 589
    .line 590
    :cond_1a
    iget-object v7, v7, Lmly;->c:Ljava/lang/String;

    .line 591
    .line 592
    iget-object v1, v1, Lmli;->l:Lmlz;

    .line 593
    .line 594
    if-nez v1, :cond_1b

    .line 595
    .line 596
    sget-object v1, Lmlz;->a:Lmlz;

    .line 597
    .line 598
    :cond_1b
    iget-object v1, v1, Lmlz;->c:Lmly;

    .line 599
    .line 600
    if-nez v1, :cond_1c

    .line 601
    .line 602
    sget-object v1, Lmly;->a:Lmly;

    .line 603
    .line 604
    :cond_1c
    iget v1, v1, Lmly;->d:I

    .line 605
    .line 606
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 607
    .line 608
    .line 609
    move-result-object v1

    .line 610
    const-string v8, "Mozc engine reload status: %s\npath: %s\npriority: %s"

    .line 611
    .line 612
    invoke-interface {v5, v8, v6, v7, v1}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 613
    .line 614
    .line 615
    :cond_1d
    :goto_3
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 616
    .line 617
    .line 618
    move-result-object v1

    .line 619
    iget-wide v4, v0, Limx;->c:J

    .line 620
    .line 621
    invoke-virtual {v1}, Laawz;->O()V

    .line 622
    .line 623
    .line 624
    iget-object v6, v1, Laawz;->b:Laaxe;

    .line 625
    .line 626
    check-cast v6, Lmla;

    .line 627
    .line 628
    iget v7, v6, Lmla;->b:I

    .line 629
    .line 630
    or-int/lit8 v7, v7, 0x2

    .line 631
    .line 632
    iput v7, v6, Lmla;->b:I

    .line 633
    .line 634
    iput-wide v4, v6, Lmla;->d:J

    .line 635
    .line 636
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 637
    .line 638
    .line 639
    move-result-object v1

    .line 640
    move-object v4, v1

    .line 641
    check-cast v4, Lmla;

    .line 642
    .line 643
    :cond_1e
    invoke-direct {v0, v4}, Limx;->b(Lmla;)Lmkt;

    .line 644
    .line 645
    .line 646
    move-result-object v1

    .line 647
    iget-object v5, v1, Lmkt;->d:Lmli;

    .line 648
    .line 649
    if-nez v5, :cond_1f

    .line 650
    .line 651
    sget-object v5, Lmli;->a:Lmli;

    .line 652
    .line 653
    :cond_1f
    invoke-static {v5}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 654
    .line 655
    .line 656
    move-result-object v5

    .line 657
    new-instance v6, Lhyt;

    .line 658
    .line 659
    invoke-direct {v6, v3}, Lhyt;-><init>(I)V

    .line 660
    .line 661
    .line 662
    invoke-virtual {v5, v6}, Lwrk;->a(Lwqz;)Lwrk;

    .line 663
    .line 664
    .line 665
    move-result-object v3

    .line 666
    new-instance v5, Limw;

    .line 667
    .line 668
    invoke-direct {v5, v12}, Limw;-><init>(I)V

    .line 669
    .line 670
    .line 671
    invoke-virtual {v3, v5}, Lwrk;->a(Lwqz;)Lwrk;

    .line 672
    .line 673
    .line 674
    move-result-object v3

    .line 675
    new-instance v5, Limw;

    .line 676
    .line 677
    invoke-direct {v5, v11}, Limw;-><init>(I)V

    .line 678
    .line 679
    .line 680
    invoke-virtual {v3, v5}, Lwrk;->a(Lwqz;)Lwrk;

    .line 681
    .line 682
    .line 683
    move-result-object v3

    .line 684
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 685
    .line 686
    .line 687
    move-result-object v5

    .line 688
    check-cast v5, Lmlp;

    .line 689
    .line 690
    invoke-virtual {v5}, Lmlp;->ordinal()I

    .line 691
    .line 692
    .line 693
    move-result v5

    .line 694
    if-eqz v5, :cond_24

    .line 695
    .line 696
    if-eq v5, v15, :cond_21

    .line 697
    .line 698
    const/16 v6, 0x9

    .line 699
    .line 700
    if-eq v5, v6, :cond_20

    .line 701
    .line 702
    sget-object v4, Limz;->a:Lxhg;

    .line 703
    .line 704
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 705
    .line 706
    .line 707
    move-result-object v4

    .line 708
    check-cast v4, Lxhd;

    .line 709
    .line 710
    const-string v5, "evaluateWithCommunication"

    .line 711
    .line 712
    const/16 v6, 0x219

    .line 713
    .line 714
    invoke-interface {v4, v10, v5, v6, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v4

    .line 718
    check-cast v4, Lxhd;

    .line 719
    .line 720
    invoke-virtual {v3}, Lwrk;->b()Ljava/lang/Object;

    .line 721
    .line 722
    .line 723
    move-result-object v3

    .line 724
    check-cast v3, Lmlp;

    .line 725
    .line 726
    iget v3, v3, Lmlp;->x:I

    .line 727
    .line 728
    const-string v5, "Callback [%s] is unsupported"

    .line 729
    .line 730
    invoke-interface {v4, v5, v3}, Lxhd;->u(Ljava/lang/String;I)V

    .line 731
    .line 732
    .line 733
    goto/16 :goto_4

    .line 734
    .line 735
    :cond_20
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 736
    .line 737
    .line 738
    move-result-object v1

    .line 739
    invoke-virtual {v1}, Laawz;->O()V

    .line 740
    .line 741
    .line 742
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 743
    .line 744
    check-cast v3, Lmla;

    .line 745
    .line 746
    iput v14, v3, Lmla;->c:I

    .line 747
    .line 748
    iget v4, v3, Lmla;->b:I

    .line 749
    .line 750
    or-int/2addr v4, v12

    .line 751
    iput v4, v3, Lmla;->b:I

    .line 752
    .line 753
    sget-object v3, Lmlr;->a:Lmlr;

    .line 754
    .line 755
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 756
    .line 757
    .line 758
    move-result-object v3

    .line 759
    sget-object v4, Lmlp;->j:Lmlp;

    .line 760
    .line 761
    invoke-virtual {v3}, Laawz;->O()V

    .line 762
    .line 763
    .line 764
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 765
    .line 766
    check-cast v5, Lmlr;

    .line 767
    .line 768
    iget v4, v4, Lmlp;->x:I

    .line 769
    .line 770
    iput v4, v5, Lmlr;->c:I

    .line 771
    .line 772
    iget v4, v5, Lmlr;->b:I

    .line 773
    .line 774
    or-int/2addr v4, v12

    .line 775
    iput v4, v5, Lmlr;->b:I

    .line 776
    .line 777
    invoke-virtual {v1}, Laawz;->O()V

    .line 778
    .line 779
    .line 780
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 781
    .line 782
    check-cast v4, Lmla;

    .line 783
    .line 784
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 785
    .line 786
    .line 787
    move-result-object v3

    .line 788
    check-cast v3, Lmlr;

    .line 789
    .line 790
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 791
    .line 792
    .line 793
    iput-object v3, v4, Lmla;->f:Lmlr;

    .line 794
    .line 795
    iget v3, v4, Lmla;->b:I

    .line 796
    .line 797
    or-int/2addr v3, v15

    .line 798
    iput v3, v4, Lmla;->b:I

    .line 799
    .line 800
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 801
    .line 802
    .line 803
    move-result-object v1

    .line 804
    check-cast v1, Lmla;

    .line 805
    .line 806
    invoke-direct {v0, v1}, Limx;->b(Lmla;)Lmkt;

    .line 807
    .line 808
    .line 809
    move-result-object v1

    .line 810
    goto/16 :goto_4

    .line 811
    .line 812
    :cond_21
    iget-object v3, v0, Limx;->b:Lpab;

    .line 813
    .line 814
    if-eqz v3, :cond_24

    .line 815
    .line 816
    invoke-interface {v3, v11, v11, v11}, Lpab;->gq(III)Lpgo;

    .line 817
    .line 818
    .line 819
    move-result-object v3

    .line 820
    invoke-virtual {v3}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 821
    .line 822
    .line 823
    move-result-object v3

    .line 824
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 825
    .line 826
    .line 827
    move-result v5

    .line 828
    if-eqz v5, :cond_22

    .line 829
    .line 830
    invoke-interface {v3}, Ljava/lang/CharSequence;->length()I

    .line 831
    .line 832
    .line 833
    move-result v5

    .line 834
    const/16 v6, 0x64

    .line 835
    .line 836
    if-lt v5, v6, :cond_23

    .line 837
    .line 838
    :cond_22
    const-string v3, ""

    .line 839
    .line 840
    :cond_23
    invoke-virtual {v4}, Laaxe;->q()Laawz;

    .line 841
    .line 842
    .line 843
    move-result-object v4

    .line 844
    invoke-virtual {v4}, Laawz;->O()V

    .line 845
    .line 846
    .line 847
    iget-object v5, v4, Laawz;->b:Laaxe;

    .line 848
    .line 849
    check-cast v5, Lmla;

    .line 850
    .line 851
    iput v14, v5, Lmla;->c:I

    .line 852
    .line 853
    iget v6, v5, Lmla;->b:I

    .line 854
    .line 855
    or-int/2addr v6, v12

    .line 856
    iput v6, v5, Lmla;->b:I

    .line 857
    .line 858
    sget-object v5, Lmlr;->a:Lmlr;

    .line 859
    .line 860
    invoke-virtual {v5}, Laaxe;->n()Laawz;

    .line 861
    .line 862
    .line 863
    move-result-object v5

    .line 864
    sget-object v6, Lmlp;->i:Lmlp;

    .line 865
    .line 866
    invoke-virtual {v5}, Laawz;->O()V

    .line 867
    .line 868
    .line 869
    iget-object v7, v5, Laawz;->b:Laaxe;

    .line 870
    .line 871
    check-cast v7, Lmlr;

    .line 872
    .line 873
    iget v6, v6, Lmlp;->x:I

    .line 874
    .line 875
    iput v6, v7, Lmlr;->c:I

    .line 876
    .line 877
    iget v6, v7, Lmlr;->b:I

    .line 878
    .line 879
    or-int/2addr v6, v12

    .line 880
    iput v6, v7, Lmlr;->b:I

    .line 881
    .line 882
    invoke-interface {v3}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 883
    .line 884
    .line 885
    move-result-object v3

    .line 886
    invoke-virtual {v5}, Laawz;->O()V

    .line 887
    .line 888
    .line 889
    iget-object v6, v5, Laawz;->b:Laaxe;

    .line 890
    .line 891
    check-cast v6, Lmlr;

    .line 892
    .line 893
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 894
    .line 895
    .line 896
    iget v7, v6, Lmlr;->b:I

    .line 897
    .line 898
    or-int/2addr v7, v15

    .line 899
    iput v7, v6, Lmlr;->b:I

    .line 900
    .line 901
    iput-object v3, v6, Lmlr;->f:Ljava/lang/String;

    .line 902
    .line 903
    invoke-virtual {v4}, Laawz;->O()V

    .line 904
    .line 905
    .line 906
    iget-object v3, v4, Laawz;->b:Laaxe;

    .line 907
    .line 908
    check-cast v3, Lmla;

    .line 909
    .line 910
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 911
    .line 912
    .line 913
    move-result-object v5

    .line 914
    check-cast v5, Lmlr;

    .line 915
    .line 916
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 917
    .line 918
    .line 919
    iput-object v5, v3, Lmla;->f:Lmlr;

    .line 920
    .line 921
    iget v5, v3, Lmla;->b:I

    .line 922
    .line 923
    or-int/2addr v5, v15

    .line 924
    iput v5, v3, Lmla;->b:I

    .line 925
    .line 926
    invoke-virtual {v4}, Laawz;->J()Laaxe;

    .line 927
    .line 928
    .line 929
    move-result-object v3

    .line 930
    check-cast v3, Lmla;

    .line 931
    .line 932
    invoke-direct {v0, v3}, Limx;->b(Lmla;)Lmkt;

    .line 933
    .line 934
    .line 935
    move-result-object v3

    .line 936
    if-eqz v3, :cond_24

    .line 937
    .line 938
    move-object v1, v3

    .line 939
    :cond_24
    :goto_4
    iput-object v1, v2, Limt;->c:Lmkt;

    .line 940
    .line 941
    invoke-static {}, Laakf;->l()Lpho;

    .line 942
    .line 943
    .line 944
    move-result-object v3

    .line 945
    if-eqz v3, :cond_27

    .line 946
    .line 947
    invoke-interface {v3}, Lpho;->a()Landroid/content/Context;

    .line 948
    .line 949
    .line 950
    move-result-object v3

    .line 951
    iget-object v1, v1, Lmkt;->d:Lmli;

    .line 952
    .line 953
    if-nez v1, :cond_25

    .line 954
    .line 955
    sget-object v1, Lmli;->a:Lmli;

    .line 956
    .line 957
    :cond_25
    iget v4, v1, Lmli;->b:I

    .line 958
    .line 959
    and-int/lit16 v4, v4, 0x1000

    .line 960
    .line 961
    if-eqz v4, :cond_27

    .line 962
    .line 963
    iget-object v1, v1, Lmli;->i:Lmkk;

    .line 964
    .line 965
    if-nez v1, :cond_26

    .line 966
    .line 967
    sget-object v1, Lmkk;->a:Lmkk;

    .line 968
    .line 969
    :cond_26
    iget-object v1, v1, Lmkk;->d:Laaxu;

    .line 970
    .line 971
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 972
    .line 973
    .line 974
    move-result v1

    .line 975
    if-nez v1, :cond_27

    .line 976
    .line 977
    iget-boolean v1, v0, Limx;->e:Z

    .line 978
    .line 979
    if-nez v1, :cond_27

    .line 980
    .line 981
    sget-object v1, Limz;->a:Lxhg;

    .line 982
    .line 983
    invoke-virtual {v1}, Lxgw;->d()Lxhu;

    .line 984
    .line 985
    .line 986
    move-result-object v1

    .line 987
    check-cast v1, Lxhd;

    .line 988
    .line 989
    sget-object v4, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 990
    .line 991
    invoke-interface {v1, v13, v4}, Lxhd;->g(ILjava/util/concurrent/TimeUnit;)Lxhu;

    .line 992
    .line 993
    .line 994
    move-result-object v1

    .line 995
    check-cast v1, Lxhd;

    .line 996
    .line 997
    const-string v4, "maybeShowNoLmToastMessage"

    .line 998
    .line 999
    const/16 v5, 0x24b

    .line 1000
    .line 1001
    invoke-interface {v1, v10, v4, v5, v9}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1002
    .line 1003
    .line 1004
    move-result-object v1

    .line 1005
    check-cast v1, Lxhd;

    .line 1006
    .line 1007
    const-string v4, "Japanese language pack is not downloaded yet"

    .line 1008
    .line 1009
    invoke-interface {v1, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 1010
    .line 1011
    .line 1012
    iget-boolean v1, v0, Limx;->h:Z

    .line 1013
    .line 1014
    if-nez v1, :cond_27

    .line 1015
    .line 1016
    const v1, 0x7f1406aa

    .line 1017
    .line 1018
    .line 1019
    new-array v4, v11, [Ljava/lang/Object;

    .line 1020
    .line 1021
    invoke-static {v3, v12, v1, v4}, Lnrp;->ai(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 1022
    .line 1023
    .line 1024
    iput-boolean v12, v0, Limx;->h:Z

    .line 1025
    .line 1026
    :cond_27
    iget-object v0, v2, Limt;->f:Landroid/os/Handler;

    .line 1027
    .line 1028
    if-eqz v0, :cond_2e

    .line 1029
    .line 1030
    invoke-virtual {v0, v11, v2}, Landroid/os/Handler;->obtainMessage(ILjava/lang/Object;)Landroid/os/Message;

    .line 1031
    .line 1032
    .line 1033
    move-result-object v1

    .line 1034
    invoke-virtual {v0, v1}, Landroid/os/Handler;->sendMessage(Landroid/os/Message;)Z

    .line 1035
    .line 1036
    .line 1037
    goto/16 :goto_8

    .line 1038
    .line 1039
    :pswitch_15
    move/from16 v18, v8

    .line 1040
    .line 1041
    const-wide/16 v16, 0x0

    .line 1042
    .line 1043
    iget-wide v1, v0, Limx;->c:J

    .line 1044
    .line 1045
    cmp-long v1, v1, v16

    .line 1046
    .line 1047
    if-eqz v1, :cond_2e

    .line 1048
    .line 1049
    sget-object v1, Lmla;->a:Lmla;

    .line 1050
    .line 1051
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 1052
    .line 1053
    .line 1054
    move-result-object v1

    .line 1055
    invoke-virtual {v1}, Laawz;->O()V

    .line 1056
    .line 1057
    .line 1058
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 1059
    .line 1060
    check-cast v2, Lmla;

    .line 1061
    .line 1062
    move/from16 v3, v18

    .line 1063
    .line 1064
    iput v3, v2, Lmla;->c:I

    .line 1065
    .line 1066
    iget v4, v2, Lmla;->b:I

    .line 1067
    .line 1068
    or-int/2addr v4, v12

    .line 1069
    iput v4, v2, Lmla;->b:I

    .line 1070
    .line 1071
    iget-wide v4, v0, Limx;->c:J

    .line 1072
    .line 1073
    invoke-virtual {v1}, Laawz;->O()V

    .line 1074
    .line 1075
    .line 1076
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 1077
    .line 1078
    check-cast v2, Lmla;

    .line 1079
    .line 1080
    iget v6, v2, Lmla;->b:I

    .line 1081
    .line 1082
    or-int/2addr v6, v3

    .line 1083
    iput v6, v2, Lmla;->b:I

    .line 1084
    .line 1085
    iput-wide v4, v2, Lmla;->d:J

    .line 1086
    .line 1087
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 1088
    .line 1089
    .line 1090
    move-result-object v1

    .line 1091
    check-cast v1, Lmla;

    .line 1092
    .line 1093
    invoke-direct {v0, v1}, Limx;->b(Lmla;)Lmkt;

    .line 1094
    .line 1095
    .line 1096
    move-wide/from16 v1, v16

    .line 1097
    .line 1098
    iput-wide v1, v0, Limx;->c:J

    .line 1099
    .line 1100
    goto/16 :goto_8

    .line 1101
    .line 1102
    :pswitch_16
    iget-object v1, v1, Landroid/os/Message;->obj:Ljava/lang/Object;

    .line 1103
    .line 1104
    check-cast v1, Landroid/content/Context;

    .line 1105
    .line 1106
    sget-boolean v2, Lnio;->a:Z

    .line 1107
    .line 1108
    if-nez v2, :cond_2c

    .line 1109
    .line 1110
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Z

    .line 1111
    .line 1112
    .line 1113
    move-result v2

    .line 1114
    xor-int/2addr v2, v12

    .line 1115
    invoke-static {v2}, Lwcs;->bh(Z)V

    .line 1116
    .line 1117
    .line 1118
    invoke-virtual {v1}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 1119
    .line 1120
    .line 1121
    move-result-object v2

    .line 1122
    sget-object v3, Limn;->a:Lnik;

    .line 1123
    .line 1124
    new-instance v6, Lfue;

    .line 1125
    .line 1126
    invoke-direct {v6, v1, v4}, Lfue;-><init>(Ljava/lang/Object;I)V

    .line 1127
    .line 1128
    .line 1129
    invoke-virtual {v3, v6}, Lnik;->a(Lwsj;)Ljava/lang/Object;

    .line 1130
    .line 1131
    .line 1132
    move-result-object v1

    .line 1133
    check-cast v1, Limn;

    .line 1134
    .line 1135
    new-instance v3, Ljava/io/File;

    .line 1136
    .line 1137
    iget-object v2, v2, Landroid/content/pm/ApplicationInfo;->dataDir:Ljava/lang/String;

    .line 1138
    .line 1139
    const-string v4, ".mozc"

    .line 1140
    .line 1141
    invoke-direct {v3, v2, v4}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 1142
    .line 1143
    .line 1144
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 1145
    .line 1146
    .line 1147
    move-result v2

    .line 1148
    const-string v4, "initialize"

    .line 1149
    .line 1150
    const-string v6, "com/google/android/apps/inputmethod/libs/mozc/session/LocalSessionHandler"

    .line 1151
    .line 1152
    const-string v7, "LocalSessionHandler.java"

    .line 1153
    .line 1154
    if-nez v2, :cond_28

    .line 1155
    .line 1156
    invoke-virtual {v3}, Ljava/io/File;->mkdirs()Z

    .line 1157
    .line 1158
    .line 1159
    move-result v2

    .line 1160
    if-nez v2, :cond_28

    .line 1161
    .line 1162
    sget-object v2, Limo;->a:Lxhg;

    .line 1163
    .line 1164
    invoke-virtual {v2}, Lxgw;->c()Lxhu;

    .line 1165
    .line 1166
    .line 1167
    move-result-object v2

    .line 1168
    check-cast v2, Lxhd;

    .line 1169
    .line 1170
    const/16 v8, 0x2e

    .line 1171
    .line 1172
    invoke-interface {v2, v6, v4, v8, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1173
    .line 1174
    .line 1175
    move-result-object v2

    .line 1176
    check-cast v2, Lxhd;

    .line 1177
    .line 1178
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1179
    .line 1180
    .line 1181
    move-result-object v8

    .line 1182
    const-string v9, "Failed to create user profile directory: %s"

    .line 1183
    .line 1184
    invoke-interface {v2, v9, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1185
    .line 1186
    .line 1187
    :cond_28
    iget-object v2, v1, Limn;->b:Landroid/content/Context;

    .line 1188
    .line 1189
    new-instance v8, Ljava/io/File;

    .line 1190
    .line 1191
    invoke-virtual {v2}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 1192
    .line 1193
    .line 1194
    move-result-object v2

    .line 1195
    const-string v9, "mozc_downloaded.data"

    .line 1196
    .line 1197
    invoke-direct {v8, v2, v9}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 1198
    .line 1199
    .line 1200
    invoke-virtual {v8}, Ljava/io/File;->isFile()Z

    .line 1201
    .line 1202
    .line 1203
    move-result v2

    .line 1204
    if-eqz v2, :cond_2a

    .line 1205
    .line 1206
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1207
    .line 1208
    .line 1209
    move-result-object v2

    .line 1210
    invoke-virtual {v8}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1211
    .line 1212
    .line 1213
    move-result-object v9

    .line 1214
    invoke-static {v2, v9}, Lcom/google/android/apps/inputmethod/libs/mozc/session/MozcJni;->a(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1215
    .line 1216
    .line 1217
    move-result v2

    .line 1218
    if-eqz v2, :cond_29

    .line 1219
    .line 1220
    sget-object v1, Limo;->a:Lxhg;

    .line 1221
    .line 1222
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1223
    .line 1224
    .line 1225
    move-result-object v1

    .line 1226
    check-cast v1, Lxhd;

    .line 1227
    .line 1228
    const/16 v2, 0x37

    .line 1229
    .line 1230
    invoke-interface {v1, v6, v4, v2, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1231
    .line 1232
    .line 1233
    move-result-object v1

    .line 1234
    check-cast v1, Lxhd;

    .line 1235
    .line 1236
    invoke-virtual {v8}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1237
    .line 1238
    .line 1239
    move-result-object v2

    .line 1240
    const-string v3, "Loaded JNI with a downloaded LM:%s"

    .line 1241
    .line 1242
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1243
    .line 1244
    .line 1245
    goto :goto_7

    .line 1246
    :cond_29
    sget-object v2, Limo;->a:Lxhg;

    .line 1247
    .line 1248
    invoke-virtual {v2}, Lxgw;->d()Lxhu;

    .line 1249
    .line 1250
    .line 1251
    move-result-object v2

    .line 1252
    check-cast v2, Lxhd;

    .line 1253
    .line 1254
    const/16 v9, 0x3a

    .line 1255
    .line 1256
    invoke-interface {v2, v6, v4, v9, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1257
    .line 1258
    .line 1259
    move-result-object v2

    .line 1260
    check-cast v2, Lxhd;

    .line 1261
    .line 1262
    const-string v9, "Failed to load %s"

    .line 1263
    .line 1264
    invoke-interface {v2, v9, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 1265
    .line 1266
    .line 1267
    :cond_2a
    move v2, v11

    .line 1268
    :goto_5
    if-ge v2, v5, :cond_30

    .line 1269
    .line 1270
    invoke-virtual {v1}, Limn;->b()V

    .line 1271
    .line 1272
    .line 1273
    invoke-virtual {v1}, Limn;->a()Ljava/io/File;

    .line 1274
    .line 1275
    .line 1276
    move-result-object v8

    .line 1277
    invoke-virtual {v8}, Ljava/io/File;->isFile()Z

    .line 1278
    .line 1279
    .line 1280
    move-result v9

    .line 1281
    if-eqz v9, :cond_2b

    .line 1282
    .line 1283
    invoke-virtual {v8}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1284
    .line 1285
    .line 1286
    move-result-object v9

    .line 1287
    goto :goto_6

    .line 1288
    :cond_2b
    const/4 v9, 0x0

    .line 1289
    :goto_6
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 1290
    .line 1291
    .line 1292
    move-result-object v10

    .line 1293
    invoke-static {v10, v9}, Lcom/google/android/apps/inputmethod/libs/mozc/session/MozcJni;->a(Ljava/lang/String;Ljava/lang/String;)Z

    .line 1294
    .line 1295
    .line 1296
    move-result v10

    .line 1297
    if-eqz v10, :cond_2f

    .line 1298
    .line 1299
    sget-object v1, Limo;->a:Lxhg;

    .line 1300
    .line 1301
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 1302
    .line 1303
    .line 1304
    move-result-object v1

    .line 1305
    check-cast v1, Lxhd;

    .line 1306
    .line 1307
    const/16 v3, 0x43

    .line 1308
    .line 1309
    invoke-interface {v1, v6, v4, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1310
    .line 1311
    .line 1312
    move-result-object v1

    .line 1313
    check-cast v1, Lxhd;

    .line 1314
    .line 1315
    const-string v3, "Loaded JNI by trial #%d with LM:%s"

    .line 1316
    .line 1317
    invoke-interface {v1, v3, v2, v9}, Lxhd;->B(Ljava/lang/String;ILjava/lang/Object;)V

    .line 1318
    .line 1319
    .line 1320
    if-eqz v9, :cond_2d

    .line 1321
    .line 1322
    :cond_2c
    :goto_7
    move v11, v12

    .line 1323
    :cond_2d
    iput-boolean v11, v0, Limx;->e:Z

    .line 1324
    .line 1325
    :cond_2e
    :goto_8
    move v11, v12

    .line 1326
    goto :goto_9

    .line 1327
    :cond_2f
    sget-object v9, Limo;->a:Lxhg;

    .line 1328
    .line 1329
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 1330
    .line 1331
    .line 1332
    move-result-object v9

    .line 1333
    check-cast v9, Lxhd;

    .line 1334
    .line 1335
    const/16 v10, 0x47

    .line 1336
    .line 1337
    invoke-interface {v9, v6, v4, v10, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 1338
    .line 1339
    .line 1340
    move-result-object v9

    .line 1341
    check-cast v9, Lxhd;

    .line 1342
    .line 1343
    const-string v10, "Deleting and re-creating data file"

    .line 1344
    .line 1345
    invoke-interface {v9, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 1346
    .line 1347
    .line 1348
    invoke-virtual {v8}, Ljava/io/File;->delete()Z

    .line 1349
    .line 1350
    .line 1351
    add-int/lit8 v2, v2, 0x1

    .line 1352
    .line 1353
    goto :goto_5

    .line 1354
    :cond_30
    new-instance v0, Lwsr;

    .line 1355
    .line 1356
    const-string v1, "Failed in loading JNI"

    .line 1357
    .line 1358
    invoke-direct {v0, v1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 1359
    .line 1360
    .line 1361
    throw v0

    .line 1362
    :goto_9
    return v11

    .line 1363
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_14
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
        :pswitch_14
        :pswitch_14
        :pswitch_14
    .end packed-switch

    .line 1364
    .line 1365
    .line 1366
    .line 1367
    .line 1368
    .line 1369
    .line 1370
    .line 1371
    .line 1372
    .line 1373
    .line 1374
    .line 1375
    .line 1376
    .line 1377
    .line 1378
    .line 1379
    .line 1380
    .line 1381
    .line 1382
    .line 1383
    .line 1384
    .line 1385
    .line 1386
    .line 1387
    .line 1388
    .line 1389
    :pswitch_data_1
    .packed-switch 0x1
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
    .end packed-switch
.end method
