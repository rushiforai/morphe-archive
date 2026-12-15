.class public final synthetic Lms;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lms;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lms;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget v0, p0, Lms;->$cid:I

    .line 2
    .line 3
    const-wide/16 v1, 0x1

    .line 4
    .line 5
    const/4 v3, 0x0

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 10
    .line 11
    if-eqz p0, :cond_4

    .line 12
    .line 13
    check-cast p0, Lane;

    .line 14
    .line 15
    invoke-virtual {p0}, Lane;->k()V

    .line 16
    .line 17
    .line 18
    return-void

    .line 19
    :pswitch_0
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 20
    .line 21
    if-eqz p0, :cond_4

    .line 22
    .line 23
    check-cast p0, Lane;

    .line 24
    .line 25
    invoke-virtual {p0}, Lane;->k()V

    .line 26
    .line 27
    .line 28
    return-void

    .line 29
    :pswitch_1
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 30
    .line 31
    check-cast p0, Lane;

    .line 32
    .line 33
    invoke-virtual {p0}, Lane;->k()V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :pswitch_2
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 38
    .line 39
    check-cast p0, Lanq;

    .line 40
    .line 41
    iget-object p0, p0, Lanq;->f:Lycb;

    .line 42
    .line 43
    const/4 v0, 0x1

    .line 44
    invoke-interface {p0, v0}, Lycb;->cancel(Z)Z

    .line 45
    .line 46
    .line 47
    return-void

    .line 48
    :pswitch_3
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast p0, Lans;

    .line 51
    .line 52
    invoke-virtual {p0}, Lans;->K()V

    .line 53
    .line 54
    .line 55
    return-void

    .line 56
    :pswitch_4
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 57
    .line 58
    move-object v0, p0

    .line 59
    check-cast v0, Lalw;

    .line 60
    .line 61
    iget-object v0, v0, Lalw;->o:Ljava/lang/Object;

    .line 62
    .line 63
    monitor-enter v0

    .line 64
    :try_start_0
    move-object v1, p0

    .line 65
    check-cast v1, Lalw;

    .line 66
    .line 67
    iput-object v3, v1, Lalw;->q:Lalv;

    .line 68
    .line 69
    move-object v1, p0

    .line 70
    check-cast v1, Lalw;

    .line 71
    .line 72
    iget-object v1, v1, Lalw;->p:Lamm;

    .line 73
    .line 74
    if-eqz v1, :cond_0

    .line 75
    .line 76
    move-object v2, p0

    .line 77
    check-cast v2, Lalw;

    .line 78
    .line 79
    iput-object v3, v2, Lalw;->p:Lamm;

    .line 80
    .line 81
    check-cast p0, Lalw;

    .line 82
    .line 83
    invoke-virtual {p0, v1}, Lalw;->i(Lamm;)V

    .line 84
    .line 85
    .line 86
    :cond_0
    monitor-exit v0

    .line 87
    return-void

    .line 88
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 89
    throw p0

    .line 90
    :catchall_0
    move-exception p0

    .line 91
    goto :goto_0

    .line 92
    :pswitch_5
    const/4 v0, -0x3

    .line 93
    invoke-static {v0}, Landroid/os/Process;->setThreadPriority(I)V

    .line 94
    .line 95
    .line 96
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 97
    .line 98
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 99
    .line 100
    .line 101
    return-void

    .line 102
    :pswitch_6
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 103
    .line 104
    check-cast p0, Laalt;

    .line 105
    .line 106
    iget-object v0, p0, Laalt;->e:Ljava/lang/Object;

    .line 107
    .line 108
    invoke-interface {v0, v3}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 109
    .line 110
    .line 111
    iget-object p0, p0, Laalt;->f:Ljava/lang/Object;

    .line 112
    .line 113
    invoke-static {p0, v3}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :pswitch_7
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 118
    .line 119
    new-instance v0, Laha;

    .line 120
    .line 121
    check-cast p0, Lmbk;

    .line 122
    .line 123
    const/4 v1, 0x5

    .line 124
    invoke-direct {v0, p0, v3, v1}, Laha;-><init>(Lmbk;Lacvx;I)V

    .line 125
    .line 126
    .line 127
    invoke-static {v0}, Lacyz;->o(Lacxw;)Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    return-void

    .line 131
    :pswitch_8
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 132
    .line 133
    invoke-interface {p0}, Ljava/util/concurrent/ExecutorService;->shutdownNow()Ljava/util/List;

    .line 134
    .line 135
    .line 136
    sget-object v0, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 137
    .line 138
    invoke-interface {p0, v1, v2, v0}, Ljava/util/concurrent/ExecutorService;->awaitTermination(JLjava/util/concurrent/TimeUnit;)Z

    .line 139
    .line 140
    .line 141
    return-void

    .line 142
    :pswitch_9
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 143
    .line 144
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 149
    .line 150
    .line 151
    move-result v3

    .line 152
    if-eqz v3, :cond_1

    .line 153
    .line 154
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v3

    .line 158
    check-cast v3, Ljava/util/concurrent/ExecutorService;

    .line 159
    .line 160
    invoke-interface {v3}, Ljava/util/concurrent/ExecutorService;->shutdownNow()Ljava/util/List;

    .line 161
    .line 162
    .line 163
    goto :goto_1

    .line 164
    :cond_1
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    :goto_2
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 169
    .line 170
    .line 171
    move-result v0

    .line 172
    if-eqz v0, :cond_4

    .line 173
    .line 174
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    check-cast v0, Ljava/util/concurrent/ExecutorService;

    .line 179
    .line 180
    sget-object v3, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 181
    .line 182
    invoke-interface {v0, v1, v2, v3}, Ljava/util/concurrent/ExecutorService;->awaitTermination(JLjava/util/concurrent/TimeUnit;)Z

    .line 183
    .line 184
    .line 185
    goto :goto_2

    .line 186
    :pswitch_a
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 187
    .line 188
    check-cast p0, Landroid/os/HandlerThread;

    .line 189
    .line 190
    invoke-virtual {p0}, Landroid/os/HandlerThread;->quit()Z

    .line 191
    .line 192
    .line 193
    const-wide/16 v0, 0x3e8

    .line 194
    .line 195
    invoke-virtual {p0, v0, v1}, Landroid/os/HandlerThread;->join(J)V

    .line 196
    .line 197
    .line 198
    return-void

    .line 199
    :pswitch_b
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast p0, Ladl;

    .line 202
    .line 203
    iget-object p0, p0, Ladl;->d:Ladci;

    .line 204
    .line 205
    invoke-static {p0, v3}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 206
    .line 207
    .line 208
    return-void

    .line 209
    :pswitch_c
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 210
    .line 211
    check-cast p0, Lmbk;

    .line 212
    .line 213
    iget-object p0, p0, Lmbk;->c:Ljava/lang/Object;

    .line 214
    .line 215
    invoke-static {p0, v3}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 216
    .line 217
    .line 218
    goto :goto_3

    .line 219
    :pswitch_d
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 220
    .line 221
    check-cast p0, Lxv;

    .line 222
    .line 223
    iget-object v0, p0, Lxv;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 224
    .line 225
    invoke-virtual {p0}, Lxv;->d()Lcdr;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    invoke-virtual {p0, v0}, Lcdr;->i(Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    goto :goto_3

    .line 237
    :pswitch_e
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 238
    .line 239
    check-cast p0, Lvx;

    .line 240
    .line 241
    iget-object v0, p0, Lvx;->c:Lvw;

    .line 242
    .line 243
    iget-object p0, p0, Lvx;->b:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 244
    .line 245
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 246
    .line 247
    .line 248
    move-result p0

    .line 249
    invoke-virtual {v0}, Lcdo;->c()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v1

    .line 253
    check-cast v1, Ljava/lang/Integer;

    .line 254
    .line 255
    if-eqz v1, :cond_2

    .line 256
    .line 257
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 258
    .line 259
    .line 260
    move-result v1

    .line 261
    if-eq v1, p0, :cond_4

    .line 262
    .line 263
    :cond_2
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 264
    .line 265
    .line 266
    move-result-object p0

    .line 267
    invoke-virtual {v0, p0}, Lcdr;->i(Ljava/lang/Object;)V

    .line 268
    .line 269
    .line 270
    goto :goto_3

    .line 271
    :pswitch_f
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 272
    .line 273
    check-cast p0, Lvp;

    .line 274
    .line 275
    iget-object v0, p0, Lvp;->g:Lcdr;

    .line 276
    .line 277
    iget-object p0, p0, Lvp;->h:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 278
    .line 279
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 280
    .line 281
    .line 282
    move-result p0

    .line 283
    invoke-virtual {v0}, Lcdo;->c()Ljava/lang/Object;

    .line 284
    .line 285
    .line 286
    move-result-object v1

    .line 287
    check-cast v1, Ljava/lang/Integer;

    .line 288
    .line 289
    if-eqz v1, :cond_3

    .line 290
    .line 291
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 292
    .line 293
    .line 294
    move-result v1

    .line 295
    if-eq v1, p0, :cond_4

    .line 296
    .line 297
    :cond_3
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 298
    .line 299
    .line 300
    move-result-object p0

    .line 301
    invoke-virtual {v0, p0}, Lcdr;->i(Ljava/lang/Object;)V

    .line 302
    .line 303
    .line 304
    goto :goto_3

    .line 305
    :pswitch_10
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 306
    .line 307
    check-cast p0, Lane;

    .line 308
    .line 309
    invoke-virtual {p0}, Lane;->k()V

    .line 310
    .line 311
    .line 312
    goto :goto_3

    .line 313
    :pswitch_11
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 314
    .line 315
    check-cast p0, Lpe;

    .line 316
    .line 317
    iget-object p0, p0, Lpe;->i:Lagb;

    .line 318
    .line 319
    invoke-virtual {p0}, Lagb;->b()V

    .line 320
    .line 321
    .line 322
    goto :goto_3

    .line 323
    :pswitch_12
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 324
    .line 325
    check-cast p0, Lmo;

    .line 326
    .line 327
    iget-object v0, p0, Lmo;->a:Ljava/lang/Runnable;

    .line 328
    .line 329
    if-eqz v0, :cond_4

    .line 330
    .line 331
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 332
    .line 333
    .line 334
    iput-object v3, p0, Lmo;->a:Ljava/lang/Runnable;

    .line 335
    .line 336
    goto :goto_3

    .line 337
    :pswitch_13
    iget-object p0, p0, Lms;->a:Ljava/lang/Object;

    .line 338
    .line 339
    check-cast p0, Lmt;

    .line 340
    .line 341
    invoke-static {p0}, Lmt;->h(Lmt;)V

    .line 342
    .line 343
    .line 344
    :cond_4
    :goto_3
    return-void

    .line 345
    :pswitch_data_0
    .packed-switch 0x0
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
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
