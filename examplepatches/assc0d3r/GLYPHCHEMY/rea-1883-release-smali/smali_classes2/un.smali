.class public final Lun;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:J

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lachy;JI)V
    .locals 0

    .line 1
    iput p4, p0, Lun;->$cid:I

    .line 2
    .line 3
    iput-wide p2, p0, Lun;->a:J

    .line 4
    .line 5
    const-string p2, "CallOptions"

    .line 6
    .line 7
    iput-object p2, p0, Lun;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lun;->b:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public synthetic constructor <init>(Laki;Landroid/hardware/camera2/CameraCaptureSession;JI)V
    .locals 0

    .line 20
    iput p5, p0, Lun;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lun;->c:Ljava/lang/Object;

    iput-object p2, p0, Lun;->b:Ljava/lang/Object;

    iput-wide p3, p0, Lun;->a:J

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;JLjava/lang/Object;I)V
    .locals 0

    .line 18
    iput p5, p0, Lun;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lun;->b:Ljava/lang/Object;

    iput-wide p2, p0, Lun;->a:J

    iput-object p4, p0, Lun;->c:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lryf;Labf;JI)V
    .locals 0

    .line 19
    iput p5, p0, Lun;->$cid:I

    iput-object p1, p0, Lun;->b:Ljava/lang/Object;

    iput-object p2, p0, Lun;->c:Ljava/lang/Object;

    iput-wide p3, p0, Lun;->a:J

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget v0, p0, Lun;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_7

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_6

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_5

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    const/4 v3, 0x4

    .line 13
    const/4 v4, 0x0

    .line 14
    if-eq v0, v2, :cond_3

    .line 15
    .line 16
    const/4 v2, 0x5

    .line 17
    if-eq v0, v3, :cond_2

    .line 18
    .line 19
    if-eq v0, v2, :cond_1

    .line 20
    .line 21
    iget-wide v2, p0, Lun;->a:J

    .line 22
    .line 23
    invoke-static {v2, v3}, Ljava/lang/Math;->abs(J)J

    .line 24
    .line 25
    .line 26
    move-result-wide v5

    .line 27
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 28
    .line 29
    const-wide/32 v7, 0x3b9aca00

    .line 30
    .line 31
    .line 32
    div-long/2addr v5, v7

    .line 33
    invoke-static {v2, v3}, Ljava/lang/Math;->abs(J)J

    .line 34
    .line 35
    .line 36
    move-result-wide v9

    .line 37
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 38
    .line 39
    rem-long/2addr v9, v7

    .line 40
    new-instance v0, Ljava/lang/StringBuilder;

    .line 41
    .line 42
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 43
    .line 44
    .line 45
    const-wide/16 v7, 0x0

    .line 46
    .line 47
    cmp-long v2, v2, v7

    .line 48
    .line 49
    if-gez v2, :cond_0

    .line 50
    .line 51
    const-string v2, "ClientCall started after "

    .line 52
    .line 53
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    iget-object v2, p0, Lun;->c:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v2, Ljava/lang/String;

    .line 59
    .line 60
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 61
    .line 62
    .line 63
    const-string v2, " deadline was exceeded. Deadline has been exceeded for "

    .line 64
    .line 65
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_0
    const-string v2, "Deadline "

    .line 70
    .line 71
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    iget-object v2, p0, Lun;->c:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast v2, Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    const-string v2, " was exceeded after "

    .line 82
    .line 83
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    :goto_0
    invoke-virtual {v0, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 90
    .line 91
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 92
    .line 93
    .line 94
    move-result-object v3

    .line 95
    new-array v5, v1, [Ljava/lang/Object;

    .line 96
    .line 97
    aput-object v3, v5, v4

    .line 98
    .line 99
    const-string v3, ".%09d"

    .line 100
    .line 101
    invoke-static {v2, v3, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 102
    .line 103
    .line 104
    move-result-object v2

    .line 105
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    const-string v2, "s waiting for "

    .line 109
    .line 110
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 111
    .line 112
    .line 113
    iget-object p0, p0, Lun;->b:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast p0, Lachy;

    .line 116
    .line 117
    iget-object v2, p0, Lachy;->b:Ljava/lang/String;

    .line 118
    .line 119
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 120
    .line 121
    .line 122
    sget-object v2, Lacdg;->e:Lacdg;

    .line 123
    .line 124
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    invoke-virtual {v2, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    invoke-virtual {p0, v0, v1}, Lachy;->l(Lacdg;Z)V

    .line 133
    .line 134
    .line 135
    return-void

    .line 136
    :cond_1
    iget-object v0, p0, Lun;->c:Ljava/lang/Object;

    .line 137
    .line 138
    iget-wide v1, p0, Lun;->a:J

    .line 139
    .line 140
    iget-object p0, p0, Lun;->b:Ljava/lang/Object;

    .line 141
    .line 142
    new-instance v3, Lvra;

    .line 143
    .line 144
    check-cast p0, Lvrb;

    .line 145
    .line 146
    check-cast v0, Label;

    .line 147
    .line 148
    invoke-direct {v3, p0, v1, v2, v0}, Lvra;-><init>(Lvrb;JLabel;)V

    .line 149
    .line 150
    .line 151
    invoke-virtual {v3}, Lvra;->start()Landroid/os/CountDownTimer;

    .line 152
    .line 153
    .line 154
    return-void

    .line 155
    :cond_2
    iget-object v0, p0, Lun;->b:Ljava/lang/Object;

    .line 156
    .line 157
    move-object v1, v0

    .line 158
    check-cast v1, Ltbk;

    .line 159
    .line 160
    iget-object v3, v1, Ltbk;->c:Ljava/util/concurrent/atomic/AtomicLong;

    .line 161
    .line 162
    iget-wide v5, p0, Lun;->a:J

    .line 163
    .line 164
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicLong;->get()J

    .line 165
    .line 166
    .line 167
    move-result-wide v7

    .line 168
    cmp-long v3, v5, v7

    .line 169
    .line 170
    if-nez v3, :cond_8

    .line 171
    .line 172
    iget-object p0, p0, Lun;->c:Ljava/lang/Object;

    .line 173
    .line 174
    invoke-static {p0}, Ltbk;->o(Lyag;)Lycb;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    new-instance v3, Lhzg;

    .line 179
    .line 180
    invoke-direct {v3, v0, v5, v6, v2}, Lhzg;-><init>(Ljava/lang/Object;JI)V

    .line 181
    .line 182
    .line 183
    iget-object v0, v1, Ltbk;->b:Lycf;

    .line 184
    .line 185
    invoke-static {p0, v3, v0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    const-string v0, "resolving idle UI update failed [SD]"

    .line 190
    .line 191
    new-array v1, v4, [Ljava/lang/Object;

    .line 192
    .line 193
    invoke-static {p0, v0, v1}, Ltjs;->k(Lycb;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    goto :goto_2

    .line 197
    :cond_3
    iget-object v0, p0, Lun;->b:Ljava/lang/Object;

    .line 198
    .line 199
    check-cast v0, Lkox;

    .line 200
    .line 201
    iget-wide v1, v0, Lkox;->d:J

    .line 202
    .line 203
    iget-wide v5, p0, Lun;->a:J

    .line 204
    .line 205
    cmp-long v1, v5, v1

    .line 206
    .line 207
    if-nez v1, :cond_8

    .line 208
    .line 209
    move v1, v4

    .line 210
    :goto_1
    if-ge v1, v3, :cond_4

    .line 211
    .line 212
    iget-object v2, v0, Lkox;->a:[I

    .line 213
    .line 214
    aput v4, v2, v1

    .line 215
    .line 216
    add-int/lit8 v1, v1, 0x1

    .line 217
    .line 218
    goto :goto_1

    .line 219
    :cond_4
    iget-object p0, p0, Lun;->c:Ljava/lang/Object;

    .line 220
    .line 221
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 222
    .line 223
    .line 224
    goto :goto_2

    .line 225
    :cond_5
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 226
    .line 227
    .line 228
    move-result-wide v0

    .line 229
    iget-wide v2, p0, Lun;->a:J

    .line 230
    .line 231
    sub-long/2addr v0, v2

    .line 232
    sget-object v2, Lhat;->a:Lxhg;

    .line 233
    .line 234
    invoke-virtual {v2}, Lxgw;->b()Lxhu;

    .line 235
    .line 236
    .line 237
    move-result-object v2

    .line 238
    check-cast v2, Lxhd;

    .line 239
    .line 240
    const/16 v3, 0x1a2

    .line 241
    .line 242
    const-string v4, "ExpressiveStickerClientSupplier.java"

    .line 243
    .line 244
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/sticker/ExpressiveStickerClientSupplier$ExpressiveStickerClients"

    .line 245
    .line 246
    const-string v6, "sync"

    .line 247
    .line 248
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    check-cast v2, Lxhd;

    .line 253
    .line 254
    iget-object p0, p0, Lun;->c:Ljava/lang/Object;

    .line 255
    .line 256
    const-string v3, "sync(): Completed in %dms for %s"

    .line 257
    .line 258
    invoke-interface {v2, v3, v0, v1, p0}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 259
    .line 260
    .line 261
    invoke-static {}, Lqht;->b()Lqhw;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    sget-object v2, Lgyr;->o:Lgyr;

    .line 266
    .line 267
    invoke-interface {p0, v2, v0, v1}, Lqhw;->p(Lqif;J)V

    .line 268
    .line 269
    .line 270
    goto :goto_2

    .line 271
    :cond_6
    iget-object v0, p0, Lun;->c:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast v0, Lpp;

    .line 274
    .line 275
    iget-object v0, v0, Lpp;->a:Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 276
    .line 277
    iget-wide v1, p0, Lun;->a:J

    .line 278
    .line 279
    iget-object p0, p0, Lun;->b:Ljava/lang/Object;

    .line 280
    .line 281
    check-cast p0, Landroid/hardware/camera2/CameraCaptureSession;

    .line 282
    .line 283
    const/4 v3, -0x1

    .line 284
    invoke-virtual {v0, p0, v3, v1, v2}, Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;->onCaptureSequenceCompleted(Landroid/hardware/camera2/CameraCaptureSession;IJ)V

    .line 285
    .line 286
    .line 287
    goto :goto_2

    .line 288
    :cond_7
    iget-object v0, p0, Lun;->b:Ljava/lang/Object;

    .line 289
    .line 290
    check-cast v0, Lryf;

    .line 291
    .line 292
    iget-object v0, v0, Lryf;->b:Ljava/lang/Object;

    .line 293
    .line 294
    iget-object v1, p0, Lun;->c:Ljava/lang/Object;

    .line 295
    .line 296
    iget-wide v2, p0, Lun;->a:J

    .line 297
    .line 298
    invoke-interface {v0, v1, v2, v3}, Labc;->i(Labf;J)V

    .line 299
    .line 300
    .line 301
    :cond_8
    :goto_2
    return-void
.end method
