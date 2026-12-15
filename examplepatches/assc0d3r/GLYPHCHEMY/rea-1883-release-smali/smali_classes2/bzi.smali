.class public final synthetic Lbzi;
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
    iput p2, p0, Lbzi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lbzi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Ljava/lang/Object;I[B)V
    .locals 0

    .line 9
    iput p2, p0, Lbzi;->$cid:I

    iput-object p1, p0, Lbzi;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 4

    .line 1
    iget v0, p0, Lbzi;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 9
    .line 10
    check-cast p0, Ldky;

    .line 11
    .line 12
    invoke-virtual {p0}, Ldky;->c()V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :pswitch_0
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Ljyw;

    .line 19
    .line 20
    invoke-virtual {p0}, Ljyw;->c()V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :pswitch_1
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Ldky;

    .line 27
    .line 28
    invoke-virtual {p0}, Ldky;->b()V

    .line 29
    .line 30
    .line 31
    return-void

    .line 32
    :pswitch_2
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 33
    .line 34
    check-cast p0, Ldev;

    .line 35
    .line 36
    invoke-virtual {p0}, Ldev;->a()V

    .line 37
    .line 38
    .line 39
    return-void

    .line 40
    :pswitch_3
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 41
    .line 42
    move-object v0, p0

    .line 43
    check-cast v0, Lden;

    .line 44
    .line 45
    iget-object v1, v0, Lden;->l:Ldig;

    .line 46
    .line 47
    if-eqz v1, :cond_1

    .line 48
    .line 49
    :try_start_0
    move-object v2, p0

    .line 50
    check-cast v2, Lden;

    .line 51
    .line 52
    iget-object v2, v2, Lden;->p:Ljava/util/concurrent/Semaphore;

    .line 53
    .line 54
    invoke-virtual {v2}, Ljava/util/concurrent/Semaphore;->acquire()V

    .line 55
    .line 56
    .line 57
    check-cast p0, Lden;

    .line 58
    .line 59
    iget-object p0, p0, Lden;->b:Ldkh;

    .line 60
    .line 61
    invoke-virtual {p0}, Ldkh;->c()F

    .line 62
    .line 63
    .line 64
    move-result p0

    .line 65
    invoke-virtual {v1, p0}, Ldif;->m(F)V
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 66
    .line 67
    .line 68
    iget-object p0, v0, Lden;->p:Ljava/util/concurrent/Semaphore;

    .line 69
    .line 70
    goto :goto_0

    .line 71
    :catchall_0
    move-exception p0

    .line 72
    iget-object v0, v0, Lden;->p:Ljava/util/concurrent/Semaphore;

    .line 73
    .line 74
    invoke-virtual {v0}, Ljava/util/concurrent/Semaphore;->release()V

    .line 75
    .line 76
    .line 77
    throw p0

    .line 78
    :catch_0
    iget-object p0, v0, Lden;->p:Ljava/util/concurrent/Semaphore;

    .line 79
    .line 80
    :goto_0
    invoke-virtual {p0}, Ljava/util/concurrent/Semaphore;->release()V

    .line 81
    .line 82
    .line 83
    return-void

    .line 84
    :pswitch_4
    sget-object v0, Ldeg;->a:Ljava/util/Map;

    .line 85
    .line 86
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 87
    .line 88
    sget-object v0, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 89
    .line 90
    invoke-static {p0}, Lrfl;->W(Ljava/io/Closeable;)V

    .line 91
    .line 92
    .line 93
    return-void

    .line 94
    :pswitch_5
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 95
    .line 96
    move-object v0, p0

    .line 97
    check-cast v0, Lcxc;

    .line 98
    .line 99
    iget-object v1, v0, Lcxc;->l:Ljava/lang/Object;

    .line 100
    .line 101
    monitor-enter v1

    .line 102
    :try_start_1
    move-object v2, p0

    .line 103
    check-cast v2, Lcxc;

    .line 104
    .line 105
    iget-object v2, v2, Lcxc;->f:Ljava/util/Map;

    .line 106
    .line 107
    invoke-interface {v2}, Ljava/util/Map;->isEmpty()Z

    .line 108
    .line 109
    .line 110
    move-result v2

    .line 111
    if-eqz v2, :cond_0

    .line 112
    .line 113
    move-object v2, p0

    .line 114
    check-cast v2, Lcxc;

    .line 115
    .line 116
    iget-object v2, v2, Lcxc;->b:Landroid/os/PowerManager$WakeLock;

    .line 117
    .line 118
    if-eqz v2, :cond_0

    .line 119
    .line 120
    check-cast p0, Lcxc;

    .line 121
    .line 122
    const/4 v3, 0x0

    .line 123
    iput-object v3, p0, Lcxc;->b:Landroid/os/PowerManager$WakeLock;

    .line 124
    .line 125
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 126
    iget-object p0, v0, Lcxc;->c:Landroid/content/Context;

    .line 127
    .line 128
    sget v0, Ldak;->k:I

    .line 129
    .line 130
    const-class v0, Landroidx/work/impl/foreground/SystemForegroundService;

    .line 131
    .line 132
    new-instance v1, Landroid/content/Intent;

    .line 133
    .line 134
    invoke-direct {v1, p0, v0}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 135
    .line 136
    .line 137
    const-string v0, "ACTION_STOP_FOREGROUND"

    .line 138
    .line 139
    invoke-virtual {v1, v0}, Landroid/content/Intent;->setAction(Ljava/lang/String;)Landroid/content/Intent;

    .line 140
    .line 141
    .line 142
    :try_start_2
    invoke-virtual {p0, v1}, Landroid/content/Context;->startService(Landroid/content/Intent;)Landroid/content/ComponentName;
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 143
    .line 144
    .line 145
    goto :goto_1

    .line 146
    :catchall_1
    move-exception p0

    .line 147
    :try_start_3
    invoke-static {}, Lcvy;->b()V

    .line 148
    .line 149
    .line 150
    sget-object v0, Lcxc;->a:Ljava/lang/String;

    .line 151
    .line 152
    const-string v1, "Unable to stop foreground service"

    .line 153
    .line 154
    invoke-static {v0, v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 155
    .line 156
    .line 157
    :goto_1
    invoke-virtual {v2}, Landroid/os/PowerManager$WakeLock;->release()V

    .line 158
    .line 159
    .line 160
    return-void

    .line 161
    :catchall_2
    move-exception p0

    .line 162
    invoke-virtual {v2}, Landroid/os/PowerManager$WakeLock;->release()V

    .line 163
    .line 164
    .line 165
    throw p0

    .line 166
    :cond_0
    :try_start_4
    monitor-exit v1

    .line 167
    return-void

    .line 168
    :goto_2
    monitor-exit v1
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 169
    throw p0

    .line 170
    :catchall_3
    move-exception p0

    .line 171
    goto :goto_2

    .line 172
    :pswitch_6
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 175
    .line 176
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 177
    .line 178
    .line 179
    return-void

    .line 180
    :pswitch_7
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast p0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 183
    .line 184
    invoke-virtual {p0, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->set(Z)V

    .line 185
    .line 186
    .line 187
    return-void

    .line 188
    :pswitch_8
    new-instance v0, Lcty;

    .line 189
    .line 190
    sget-object v1, Lacuo;->a:Lacuo;

    .line 191
    .line 192
    invoke-direct {v0, v1}, Lcty;-><init>(Ljava/util/List;)V

    .line 193
    .line 194
    .line 195
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 196
    .line 197
    invoke-interface {p0, v0}, Lbmr;->accept(Ljava/lang/Object;)V

    .line 198
    .line 199
    .line 200
    return-void

    .line 201
    :pswitch_9
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p0, Lcql;

    .line 204
    .line 205
    invoke-virtual {p0, v1}, Lcql;->hJ(I)V

    .line 206
    .line 207
    .line 208
    invoke-virtual {p0}, Lcql;->i()V

    .line 209
    .line 210
    .line 211
    return-void

    .line 212
    :pswitch_a
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 213
    .line 214
    check-cast p0, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;

    .line 215
    .line 216
    invoke-virtual {p0}, Landroidx/swiperefreshlayout/widget/SwipeRefreshLayout;->b()V

    .line 217
    .line 218
    .line 219
    return-void

    .line 220
    :pswitch_b
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 221
    .line 222
    check-cast p0, Lcgv;

    .line 223
    .line 224
    invoke-virtual {p0}, Lcgv;->B()V

    .line 225
    .line 226
    .line 227
    return-void

    .line 228
    :pswitch_c
    monitor-enter p0

    .line 229
    :try_start_5
    iget-object v0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 230
    .line 231
    check-cast v0, Landroidx/preference/PreferenceGroup;

    .line 232
    .line 233
    iget-object v0, v0, Landroidx/preference/PreferenceGroup;->a:Lbar;

    .line 234
    .line 235
    invoke-virtual {v0}, Lbar;->clear()V

    .line 236
    .line 237
    .line 238
    monitor-exit p0

    .line 239
    goto :goto_5

    .line 240
    :goto_3
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 241
    throw v0

    .line 242
    :catchall_4
    move-exception v0

    .line 243
    goto :goto_3

    .line 244
    :pswitch_d
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 245
    .line 246
    check-cast p0, Lcgs;

    .line 247
    .line 248
    iget-object p0, p0, Lcgs;->c:Landroid/support/v7/widget/RecyclerView;

    .line 249
    .line 250
    invoke-virtual {p0, p0}, Landroid/support/v7/widget/RecyclerView;->focusableViewAvailable(Landroid/view/View;)V

    .line 251
    .line 252
    .line 253
    goto :goto_5

    .line 254
    :pswitch_e
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 255
    .line 256
    check-cast p0, Lcfz;

    .line 257
    .line 258
    invoke-virtual {p0}, Lcfz;->aB()V

    .line 259
    .line 260
    .line 261
    goto :goto_5

    .line 262
    :pswitch_f
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p0, Lcac;

    .line 265
    .line 266
    invoke-virtual {p0}, Lcac;->a()Lcah;

    .line 267
    .line 268
    .line 269
    goto :goto_5

    .line 270
    :pswitch_10
    sget-object v0, Lbzy;->a:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 271
    .line 272
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 273
    .line 274
    check-cast p0, Ljava/util/ArrayList;

    .line 275
    .line 276
    invoke-virtual {p0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    const-string v0, "iterator(...)"

    .line 281
    .line 282
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 283
    .line 284
    .line 285
    :goto_4
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 286
    .line 287
    .line 288
    move-result v0

    .line 289
    if-eqz v0, :cond_1

    .line 290
    .line 291
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 292
    .line 293
    .line 294
    move-result-object v0

    .line 295
    check-cast v0, Lbzx;

    .line 296
    .line 297
    invoke-virtual {v0}, Lbzx;->a()V

    .line 298
    .line 299
    .line 300
    iget-object v0, v0, Lbzx;->b:Lacxh;

    .line 301
    .line 302
    goto :goto_4

    .line 303
    :pswitch_11
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 304
    .line 305
    invoke-interface {p0}, Lbzq;->a()V

    .line 306
    .line 307
    .line 308
    goto :goto_5

    .line 309
    :pswitch_12
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 310
    .line 311
    check-cast p0, Lbzl;

    .line 312
    .line 313
    iget-object v0, p0, Lbzl;->j:Lbzm;

    .line 314
    .line 315
    if-eqz v0, :cond_1

    .line 316
    .line 317
    iget-object v3, p0, Lbzl;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 318
    .line 319
    invoke-virtual {v3, v2, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;->compareAndSet(ZZ)Z

    .line 320
    .line 321
    .line 322
    move-result v1

    .line 323
    if-eqz v1, :cond_1

    .line 324
    .line 325
    iget-boolean v1, v0, Lbzm;->b:Z

    .line 326
    .line 327
    if-nez v1, :cond_1

    .line 328
    .line 329
    invoke-virtual {v0}, Lbzm;->a()V

    .line 330
    .line 331
    .line 332
    invoke-virtual {p0}, Lbzl;->d()V

    .line 333
    .line 334
    .line 335
    iget-object p0, v0, Lbzm;->a:Landroid/hardware/HardwareBuffer;

    .line 336
    .line 337
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/HardwareBuffer;)I

    .line 338
    .line 339
    .line 340
    move-result v0

    .line 341
    invoke-static {p0}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/hardware/HardwareBuffer;)I

    .line 342
    .line 343
    .line 344
    move-result p0

    .line 345
    invoke-static {v0, p0}, Lbzl;->f(II)V

    .line 346
    .line 347
    .line 348
    goto :goto_5

    .line 349
    :pswitch_13
    iget-object p0, p0, Lbzi;->a:Ljava/lang/Object;

    .line 350
    .line 351
    check-cast p0, Ljava/util/concurrent/CountDownLatch;

    .line 352
    .line 353
    invoke-virtual {p0}, Ljava/util/concurrent/CountDownLatch;->countDown()V

    .line 354
    .line 355
    .line 356
    :cond_1
    :goto_5
    return-void

    .line 357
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
