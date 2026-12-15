.class public final Lqdi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lqdi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public static b(Lqzm;)Z
    .locals 6

    .line 1
    sget-object v0, Lqpb;->b:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Long;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    const-wide/16 v2, 0x0

    .line 14
    .line 15
    cmp-long v2, v0, v2

    .line 16
    .line 17
    if-ltz v2, :cond_0

    .line 18
    .line 19
    const-string v2, "font_size_emoji_scaling_banner_shown_times"

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    invoke-virtual {p0, v2, v3}, Lcgm;->b(Ljava/lang/String;I)I

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    int-to-long v4, p0

    .line 27
    cmp-long p0, v4, v0

    .line 28
    .line 29
    if-gez p0, :cond_1

    .line 30
    .line 31
    :cond_0
    const/4 v3, 0x1

    .line 32
    :cond_1
    return v3
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 10

    .line 1
    iget p0, p0, Lqdi;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    new-instance p0, Lrhx;

    .line 7
    .line 8
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-direct {p0, p1}, Lrhx;-><init>(Lqhw;)V

    .line 13
    .line 14
    .line 15
    return-object p0

    .line 16
    :pswitch_0
    new-instance p0, Lrhs;

    .line 17
    .line 18
    invoke-direct {p0}, Lrhs;-><init>()V

    .line 19
    .line 20
    .line 21
    return-object p0

    .line 22
    :pswitch_1
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    const-class p1, Lrhl;

    .line 27
    .line 28
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lrhl;

    .line 33
    .line 34
    invoke-interface {p0}, Lrhl;->au()Lrhk;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0

    .line 39
    :pswitch_2
    new-instance p0, Lrgj;

    .line 40
    .line 41
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Landroid/app/Application;

    .line 46
    .line 47
    invoke-direct {p0, p1}, Lrgj;-><init>(Landroid/app/Application;)V

    .line 48
    .line 49
    .line 50
    return-object p0

    .line 51
    :pswitch_3
    new-instance p0, Lrfz;

    .line 52
    .line 53
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 54
    .line 55
    .line 56
    return-object p0

    .line 57
    :pswitch_4
    new-instance p0, Lqvn;

    .line 58
    .line 59
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    invoke-direct {p0, p1}, Lqvn;-><init>(Landroid/content/Context;)V

    .line 64
    .line 65
    .line 66
    return-object p0

    .line 67
    :pswitch_5
    new-instance p0, Lqvk;

    .line 68
    .line 69
    invoke-direct {p0}, Lqvk;-><init>()V

    .line 70
    .line 71
    .line 72
    return-object p0

    .line 73
    :pswitch_6
    new-instance p0, Lqvg;

    .line 74
    .line 75
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    invoke-direct {p0, v0, p1}, Lqvg;-><init>(Landroid/content/Context;Lqhw;)V

    .line 84
    .line 85
    .line 86
    return-object p0

    .line 87
    :pswitch_7
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 88
    .line 89
    new-instance v1, Lqvd;

    .line 90
    .line 91
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 92
    .line 93
    .line 94
    move-result-object p1

    .line 95
    const/16 v0, 0x24

    .line 96
    .line 97
    const/4 v2, 0x0

    .line 98
    const-string v8, "VirtualKeyboardWrapper.java"

    .line 99
    .line 100
    if-ge p0, v0, :cond_0

    .line 101
    .line 102
    sget-object p0, Lqve;->a:Lxhg;

    .line 103
    .line 104
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    check-cast p0, Lxhd;

    .line 109
    .line 110
    const-string p1, "getVirtualKeyboard"

    .line 111
    .line 112
    const/16 v0, 0x29

    .line 113
    .line 114
    const-string v3, "com/google/android/libraries/inputmethod/pksimulator/VirtualKeyboardWrapper"

    .line 115
    .line 116
    invoke-interface {p0, v3, p1, v0, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p0, Lxhd;

    .line 121
    .line 122
    const-string p1, "Failed to create virtual keyboard: SDK_INT < BAKLAVA"

    .line 123
    .line 124
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 125
    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_0
    :try_start_0
    new-instance p0, Landroid/hardware/input/VirtualKeyboardConfig$Builder;

    .line 129
    .line 130
    invoke-direct {p0}, Landroid/hardware/input/VirtualKeyboardConfig$Builder;-><init>()V

    .line 131
    .line 132
    .line 133
    invoke-static {p1}, Lskm;->t(Landroid/content/Context;)Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-eqz v0, :cond_1

    .line 138
    .line 139
    const-string v0, "gboard-vdm-keyboard-wk"

    .line 140
    .line 141
    goto :goto_0

    .line 142
    :cond_1
    const-string v0, "gboard-vdm-keyboard"

    .line 143
    .line 144
    :goto_0
    invoke-virtual {p0, v0}, Landroid/hardware/input/VirtualKeyboardConfig$Builder;->setInputDeviceName(Ljava/lang/String;)Landroid/hardware/input/VirtualInputDeviceConfig$Builder;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    check-cast p0, Landroid/hardware/input/VirtualKeyboardConfig$Builder;

    .line 149
    .line 150
    const/4 v0, -0x1

    .line 151
    invoke-virtual {p0, v0}, Landroid/hardware/input/VirtualKeyboardConfig$Builder;->setAssociatedDisplayId(I)Landroid/hardware/input/VirtualInputDeviceConfig$Builder;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    check-cast p0, Landroid/hardware/input/VirtualKeyboardConfig$Builder;

    .line 156
    .line 157
    invoke-virtual {p0}, Landroid/hardware/input/VirtualKeyboardConfig$Builder;->build()Landroid/hardware/input/VirtualKeyboardConfig;

    .line 158
    .line 159
    .line 160
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 161
    const-string v0, "input"

    .line 162
    .line 163
    invoke-virtual {p1, v0}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object p1

    .line 167
    move-object v6, p1

    .line 168
    check-cast v6, Landroid/hardware/input/InputManager;

    .line 169
    .line 170
    if-eqz v6, :cond_2

    .line 171
    .line 172
    const/4 p1, 0x1

    .line 173
    new-array v7, p1, [Ljava/lang/Object;

    .line 174
    .line 175
    const/4 v0, 0x0

    .line 176
    aput-object p0, v7, v0

    .line 177
    .line 178
    new-array v8, p1, [Ljava/lang/Class;

    .line 179
    .line 180
    const-class p0, Landroid/hardware/input/VirtualKeyboardConfig;

    .line 181
    .line 182
    aput-object p0, v8, v0

    .line 183
    .line 184
    const-string v4, "createVirtualKeyboard"

    .line 185
    .line 186
    const/4 v5, 0x1

    .line 187
    const-class v3, Landroid/hardware/input/InputManager;

    .line 188
    .line 189
    invoke-static/range {v3 .. v8}, Lslw;->s(Ljava/lang/Class;Ljava/lang/String;ZLjava/lang/Object;[Ljava/lang/Object;[Ljava/lang/Class;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    instance-of p1, p0, Landroid/hardware/input/VirtualKeyboard;

    .line 194
    .line 195
    if-eqz p1, :cond_2

    .line 196
    .line 197
    check-cast p0, Landroid/hardware/input/VirtualKeyboard;

    .line 198
    .line 199
    goto :goto_2

    .line 200
    :catch_0
    move-exception v0

    .line 201
    move-object p0, v0

    .line 202
    move-object v9, p0

    .line 203
    sget-object p0, Lqve;->a:Lxhg;

    .line 204
    .line 205
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object v3

    .line 209
    const-string v6, "getVirtualKeyboard"

    .line 210
    .line 211
    const/16 v7, 0x39

    .line 212
    .line 213
    const-string v4, "Failed to create virtual keyboard for error"

    .line 214
    .line 215
    const-string v5, "com/google/android/libraries/inputmethod/pksimulator/VirtualKeyboardWrapper"

    .line 216
    .line 217
    invoke-static/range {v3 .. v9}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 218
    .line 219
    .line 220
    :cond_2
    :goto_1
    move-object p0, v2

    .line 221
    :goto_2
    if-eqz p0, :cond_3

    .line 222
    .line 223
    new-instance v2, Lqve;

    .line 224
    .line 225
    invoke-direct {v2, p0}, Lqve;-><init>(Landroid/hardware/input/VirtualKeyboard;)V

    .line 226
    .line 227
    .line 228
    :cond_3
    invoke-direct {v1, v2}, Lqvd;-><init>(Lqve;)V

    .line 229
    .line 230
    .line 231
    move-object p0, v1

    .line 232
    return-object p0

    .line 233
    :pswitch_8
    new-instance p0, Lqvc;

    .line 234
    .line 235
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 236
    .line 237
    .line 238
    move-result-object p1

    .line 239
    invoke-direct {p0, p1}, Lqvc;-><init>(Landroid/content/Context;)V

    .line 240
    .line 241
    .line 242
    goto :goto_3

    .line 243
    :pswitch_9
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    new-instance v0, Lqva;

    .line 248
    .line 249
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    const-class v1, Lony;

    .line 254
    .line 255
    invoke-static {p0, v1}, Laats;->a(Ljava/lang/Object;Ljava/lang/Class;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    check-cast v1, Lony;

    .line 260
    .line 261
    invoke-interface {v1}, Lony;->bl()V

    .line 262
    .line 263
    .line 264
    invoke-direct {v0, p0, p1}, Lqva;-><init>(Landroid/content/Context;Lqhw;)V

    .line 265
    .line 266
    .line 267
    move-object p0, v0

    .line 268
    goto :goto_3

    .line 269
    :pswitch_a
    new-instance p0, Lqtp;

    .line 270
    .line 271
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 272
    .line 273
    .line 274
    move-result-object p1

    .line 275
    invoke-direct {p0, p1}, Lqtp;-><init>(Landroid/content/Context;)V

    .line 276
    .line 277
    .line 278
    goto :goto_3

    .line 279
    :pswitch_b
    new-instance p0, Lqsh;

    .line 280
    .line 281
    invoke-direct {p0, p1}, Lqsh;-><init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)V

    .line 282
    .line 283
    .line 284
    goto :goto_3

    .line 285
    :pswitch_c
    new-instance p0, Lqrd;

    .line 286
    .line 287
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 288
    .line 289
    .line 290
    goto :goto_3

    .line 291
    :pswitch_d
    new-instance p0, Lqqn;

    .line 292
    .line 293
    new-instance p1, Lpjr;

    .line 294
    .line 295
    invoke-direct {p1}, Lpjq;-><init>()V

    .line 296
    .line 297
    .line 298
    invoke-direct {p0, p1}, Lqqn;-><init>(Lpjq;)V

    .line 299
    .line 300
    .line 301
    goto :goto_3

    .line 302
    :pswitch_e
    new-instance p0, Lqpa;

    .line 303
    .line 304
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 305
    .line 306
    .line 307
    move-result-object v0

    .line 308
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 309
    .line 310
    .line 311
    move-result-object p1

    .line 312
    invoke-direct {p0, v0, p1}, Lqpa;-><init>(Landroid/content/Context;Lqhw;)V

    .line 313
    .line 314
    .line 315
    goto :goto_3

    .line 316
    :pswitch_f
    new-instance p0, Lqkf;

    .line 317
    .line 318
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 319
    .line 320
    .line 321
    goto :goto_3

    .line 322
    :pswitch_10
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 323
    .line 324
    .line 325
    move-result-object p0

    .line 326
    const-class p1, Lqjz;

    .line 327
    .line 328
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    check-cast p0, Lqjz;

    .line 333
    .line 334
    invoke-interface {p0}, Lqjz;->aq()Lqjy;

    .line 335
    .line 336
    .line 337
    move-result-object p0

    .line 338
    goto :goto_3

    .line 339
    :pswitch_11
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getApplicationContext()Landroid/content/Context;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    const-class p1, Lqix;

    .line 344
    .line 345
    invoke-static {p0, p1}, Lzws;->n(Landroid/content/Context;Ljava/lang/Class;)Ljava/lang/Object;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    check-cast p0, Lqix;

    .line 350
    .line 351
    invoke-interface {p0}, Lqix;->ap()Lqiw;

    .line 352
    .line 353
    .line 354
    move-result-object p0

    .line 355
    goto :goto_3

    .line 356
    :pswitch_12
    new-instance p0, Lqcn;

    .line 357
    .line 358
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 359
    .line 360
    .line 361
    goto :goto_3

    .line 362
    :pswitch_13
    new-instance p0, Lqdh;

    .line 363
    .line 364
    invoke-direct {p0}, Lqdh;-><init>()V

    .line 365
    .line 366
    .line 367
    :goto_3
    return-object p0

    .line 368
    nop

    .line 369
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

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 6

    .line 1
    iget p0, p0, Lqdi;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0x24

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x1

    .line 8
    packed-switch p0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    sget-object p0, Lqkq;->a:Lxhg;

    .line 12
    .line 13
    new-instance p0, Lqkn;

    .line 14
    .line 15
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 16
    .line 17
    .line 18
    new-array p1, v3, [Lqpc;

    .line 19
    .line 20
    sget-object v0, Lpmd;->c:Lqpc;

    .line 21
    .line 22
    aput-object v0, p1, v2

    .line 23
    .line 24
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 25
    .line 26
    .line 27
    sget-object p1, Lrhy;->a:Lomh;

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 30
    .line 31
    .line 32
    const-class p1, Lrhu;

    .line 33
    .line 34
    const-class v0, Lrhx;

    .line 35
    .line 36
    sget-object v1, Lqku;->b:Lqku;

    .line 37
    .line 38
    new-instance v2, Lqkt;

    .line 39
    .line 40
    const/16 v3, 0xc3

    .line 41
    .line 42
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 43
    .line 44
    .line 45
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 46
    .line 47
    new-instance p0, Lqkv;

    .line 48
    .line 49
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 50
    .line 51
    .line 52
    return-object p0

    .line 53
    :pswitch_0
    const-class p0, Lrhs;

    .line 54
    .line 55
    sget-object p1, Lqku;->b:Lqku;

    .line 56
    .line 57
    new-instance v0, Lqkt;

    .line 58
    .line 59
    const/16 v4, 0xc2

    .line 60
    .line 61
    invoke-direct {v0, v4, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 62
    .line 63
    .line 64
    sget-object p0, Lqkq;->a:Lxhg;

    .line 65
    .line 66
    new-instance p0, Lqkn;

    .line 67
    .line 68
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 69
    .line 70
    .line 71
    new-array p1, v1, [Lqpc;

    .line 72
    .line 73
    sget-object v1, Lnfk;->a:Lqpc;

    .line 74
    .line 75
    aput-object v1, p1, v2

    .line 76
    .line 77
    sget-object v1, Lqqj;->a:Lqpc;

    .line 78
    .line 79
    aput-object v1, p1, v3

    .line 80
    .line 81
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 82
    .line 83
    .line 84
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 85
    .line 86
    new-instance p0, Lqkv;

    .line 87
    .line 88
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 89
    .line 90
    .line 91
    return-object p0

    .line 92
    :pswitch_1
    const-class p0, Lrhk;

    .line 93
    .line 94
    sget-object p1, Lqku;->b:Lqku;

    .line 95
    .line 96
    new-instance v0, Lqkt;

    .line 97
    .line 98
    const/16 v1, 0x5f

    .line 99
    .line 100
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 101
    .line 102
    .line 103
    sget-object p0, Lqkq;->a:Lxhg;

    .line 104
    .line 105
    new-instance p0, Lqkn;

    .line 106
    .line 107
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 108
    .line 109
    .line 110
    new-array p1, v3, [Lqpc;

    .line 111
    .line 112
    sget-object v1, Lnfk;->a:Lqpc;

    .line 113
    .line 114
    aput-object v1, p1, v2

    .line 115
    .line 116
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 117
    .line 118
    .line 119
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 120
    .line 121
    new-instance p0, Lqkv;

    .line 122
    .line 123
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 124
    .line 125
    .line 126
    return-object p0

    .line 127
    :pswitch_2
    const-class p0, Lrgj;

    .line 128
    .line 129
    sget-object p1, Lqku;->b:Lqku;

    .line 130
    .line 131
    new-instance v0, Lqkt;

    .line 132
    .line 133
    const/16 v1, 0xaa

    .line 134
    .line 135
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 136
    .line 137
    .line 138
    new-instance p0, Lqkv;

    .line 139
    .line 140
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 141
    .line 142
    .line 143
    return-object p0

    .line 144
    :pswitch_3
    const-class p0, Lrfz;

    .line 145
    .line 146
    sget-object p1, Lqku;->b:Lqku;

    .line 147
    .line 148
    new-instance v0, Lqkt;

    .line 149
    .line 150
    const/16 v1, 0xba

    .line 151
    .line 152
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 153
    .line 154
    .line 155
    sget-object p0, Lqkq;->a:Lxhg;

    .line 156
    .line 157
    new-instance p0, Lqkn;

    .line 158
    .line 159
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 160
    .line 161
    .line 162
    sget-object p1, Lrfw;->a:Lomh;

    .line 163
    .line 164
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 165
    .line 166
    .line 167
    new-array p1, v3, [Lqpc;

    .line 168
    .line 169
    sget-object v1, Lmvj;->a:Lqpc;

    .line 170
    .line 171
    aput-object v1, p1, v2

    .line 172
    .line 173
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 174
    .line 175
    .line 176
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 177
    .line 178
    new-instance p0, Lqkv;

    .line 179
    .line 180
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 181
    .line 182
    .line 183
    return-object p0

    .line 184
    :pswitch_4
    const-class p0, Lqvn;

    .line 185
    .line 186
    sget-object p1, Lqku;->d:Lqku;

    .line 187
    .line 188
    new-instance v0, Lqkt;

    .line 189
    .line 190
    const/16 v1, 0xa9

    .line 191
    .line 192
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 193
    .line 194
    .line 195
    new-instance p0, Lqkv;

    .line 196
    .line 197
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 198
    .line 199
    .line 200
    return-object p0

    .line 201
    :pswitch_5
    const-class p0, Lqvk;

    .line 202
    .line 203
    sget-object v0, Lqku;->d:Lqku;

    .line 204
    .line 205
    new-instance v1, Lqkt;

    .line 206
    .line 207
    const/16 v2, 0xa8

    .line 208
    .line 209
    invoke-direct {v1, v2, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 210
    .line 211
    .line 212
    sget-object p0, Lqkq;->a:Lxhg;

    .line 213
    .line 214
    new-instance p0, Lqkn;

    .line 215
    .line 216
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 217
    .line 218
    .line 219
    sget-object v0, Lqvr;->a:Lomd;

    .line 220
    .line 221
    invoke-virtual {v0, p1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 222
    .line 223
    .line 224
    move-result-object p1

    .line 225
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 226
    .line 227
    .line 228
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 229
    .line 230
    new-instance p0, Lqkv;

    .line 231
    .line 232
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 233
    .line 234
    .line 235
    return-object p0

    .line 236
    :pswitch_6
    const-class p0, Lqvg;

    .line 237
    .line 238
    sget-object v0, Lqku;->b:Lqku;

    .line 239
    .line 240
    new-instance v4, Lqkt;

    .line 241
    .line 242
    const/16 v5, 0xa7

    .line 243
    .line 244
    invoke-direct {v4, v5, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 245
    .line 246
    .line 247
    sget-object p0, Lqkq;->a:Lxhg;

    .line 248
    .line 249
    new-instance p0, Lqkn;

    .line 250
    .line 251
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 252
    .line 253
    .line 254
    sget-object v0, Lqvr;->a:Lomd;

    .line 255
    .line 256
    invoke-virtual {v0, p1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 257
    .line 258
    .line 259
    move-result-object p1

    .line 260
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 261
    .line 262
    .line 263
    new-array p1, v1, [Lqpc;

    .line 264
    .line 265
    sget-object v0, Lpmd;->a:Lqpc;

    .line 266
    .line 267
    aput-object v0, p1, v2

    .line 268
    .line 269
    sget-object v0, Lrjb;->a:Lqpc;

    .line 270
    .line 271
    aput-object v0, p1, v3

    .line 272
    .line 273
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 274
    .line 275
    .line 276
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 277
    .line 278
    new-instance p0, Lqkv;

    .line 279
    .line 280
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 281
    .line 282
    .line 283
    return-object p0

    .line 284
    :pswitch_7
    const-class p0, Lqvd;

    .line 285
    .line 286
    sget-object v1, Lqku;->b:Lqku;

    .line 287
    .line 288
    new-instance v4, Lqkt;

    .line 289
    .line 290
    const/16 v5, 0xa6

    .line 291
    .line 292
    invoke-direct {v4, v5, p0, p0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 293
    .line 294
    .line 295
    sget-object p0, Lqkq;->a:Lxhg;

    .line 296
    .line 297
    new-instance p0, Lqkn;

    .line 298
    .line 299
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 300
    .line 301
    .line 302
    new-array v1, v3, [Lqpc;

    .line 303
    .line 304
    sget-object v3, Lpmd;->a:Lqpc;

    .line 305
    .line 306
    aput-object v3, v1, v2

    .line 307
    .line 308
    invoke-virtual {p0, v1}, Lqkn;->h([Lqpc;)V

    .line 309
    .line 310
    .line 311
    sget-object v1, Lqvr;->a:Lomd;

    .line 312
    .line 313
    invoke-virtual {v1, p1}, Lomd;->d(Landroid/content/Context;)Lomh;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    invoke-virtual {p0, v1}, Lqkn;->k(Lomh;)V

    .line 318
    .line 319
    .line 320
    iput v0, p0, Lqkn;->d:I

    .line 321
    .line 322
    const v0, 0x7f14095f

    .line 323
    .line 324
    .line 325
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object p1

    .line 329
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 330
    .line 331
    .line 332
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 333
    .line 334
    new-instance p0, Lqkv;

    .line 335
    .line 336
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 337
    .line 338
    .line 339
    return-object p0

    .line 340
    :pswitch_8
    const-class p0, Lqvc;

    .line 341
    .line 342
    sget-object p1, Lqku;->c:Lqku;

    .line 343
    .line 344
    new-instance v1, Lqkt;

    .line 345
    .line 346
    const/16 v4, 0xa5

    .line 347
    .line 348
    invoke-direct {v1, v4, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 349
    .line 350
    .line 351
    sget-object p0, Lqkq;->a:Lxhg;

    .line 352
    .line 353
    new-instance p0, Lqkn;

    .line 354
    .line 355
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 356
    .line 357
    .line 358
    new-array p1, v3, [Lqpc;

    .line 359
    .line 360
    sget-object v3, Lpmd;->b:Lqpc;

    .line 361
    .line 362
    aput-object v3, p1, v2

    .line 363
    .line 364
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 365
    .line 366
    .line 367
    iput v0, p0, Lqkn;->d:I

    .line 368
    .line 369
    const-string p1, "Google"

    .line 370
    .line 371
    filled-new-array {p1}, [Ljava/lang/String;

    .line 372
    .line 373
    .line 374
    move-result-object p1

    .line 375
    new-instance v0, Lndx;

    .line 376
    .line 377
    const/16 v2, 0xd

    .line 378
    .line 379
    invoke-direct {v0, p1, v2}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 380
    .line 381
    .line 382
    iput-object v0, p0, Lqkn;->l:Ljava/util/function/Predicate;

    .line 383
    .line 384
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 385
    .line 386
    new-instance p0, Lqkv;

    .line 387
    .line 388
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 389
    .line 390
    .line 391
    return-object p0

    .line 392
    :pswitch_9
    sget-object p0, Lqkq;->a:Lxhg;

    .line 393
    .line 394
    new-instance p0, Lqkn;

    .line 395
    .line 396
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 397
    .line 398
    .line 399
    new-instance v0, Lpwx;

    .line 400
    .line 401
    const/4 v1, 0x4

    .line 402
    invoke-direct {v0, v1}, Lpwx;-><init>(I)V

    .line 403
    .line 404
    .line 405
    iput-object v0, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 406
    .line 407
    new-array v0, v3, [Lqpc;

    .line 408
    .line 409
    invoke-static {p1}, Lslh;->b(Landroid/content/Context;)Z

    .line 410
    .line 411
    .line 412
    move-result p1

    .line 413
    if-eqz p1, :cond_0

    .line 414
    .line 415
    sget-object p1, Lskh;->b:Lqpc;

    .line 416
    .line 417
    goto :goto_0

    .line 418
    :cond_0
    sget-object p1, Lskh;->a:Lqpc;

    .line 419
    .line 420
    :goto_0
    aput-object p1, v0, v2

    .line 421
    .line 422
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 423
    .line 424
    .line 425
    const-class p1, Lquq;

    .line 426
    .line 427
    const-class v0, Lqva;

    .line 428
    .line 429
    sget-object v1, Lqku;->b:Lqku;

    .line 430
    .line 431
    new-instance v2, Lqkt;

    .line 432
    .line 433
    const/16 v3, 0x116

    .line 434
    .line 435
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 436
    .line 437
    .line 438
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 439
    .line 440
    new-instance p0, Lqkv;

    .line 441
    .line 442
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 443
    .line 444
    .line 445
    return-object p0

    .line 446
    :pswitch_a
    const-class p0, Lqtp;

    .line 447
    .line 448
    sget-object p1, Lqku;->a:Lqku;

    .line 449
    .line 450
    new-instance v0, Lqkt;

    .line 451
    .line 452
    const/16 v1, 0xa3

    .line 453
    .line 454
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 455
    .line 456
    .line 457
    sget-object p0, Lqkq;->a:Lxhg;

    .line 458
    .line 459
    new-instance p0, Lqkn;

    .line 460
    .line 461
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 462
    .line 463
    .line 464
    new-array p1, v3, [Lqpc;

    .line 465
    .line 466
    sget-object v1, Lnfk;->b:Lnfj;

    .line 467
    .line 468
    aput-object v1, p1, v2

    .line 469
    .line 470
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 471
    .line 472
    .line 473
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 474
    .line 475
    new-instance p0, Lqkv;

    .line 476
    .line 477
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 478
    .line 479
    .line 480
    return-object p0

    .line 481
    :pswitch_b
    const-class p0, Lqsh;

    .line 482
    .line 483
    sget-object p1, Lqku;->b:Lqku;

    .line 484
    .line 485
    new-instance v0, Lqkt;

    .line 486
    .line 487
    const/16 v1, 0x148

    .line 488
    .line 489
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 490
    .line 491
    .line 492
    sget-object p0, Lqkq;->a:Lxhg;

    .line 493
    .line 494
    new-instance p0, Lqkn;

    .line 495
    .line 496
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 497
    .line 498
    .line 499
    sget-object p1, Lqse;->a:Lomh;

    .line 500
    .line 501
    invoke-virtual {p0, p1}, Lqkn;->j(Lomh;)V

    .line 502
    .line 503
    .line 504
    new-array p1, v3, [Lqpc;

    .line 505
    .line 506
    sget-object v1, Lpmd;->b:Lqpc;

    .line 507
    .line 508
    aput-object v1, p1, v2

    .line 509
    .line 510
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 511
    .line 512
    .line 513
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 514
    .line 515
    new-instance p0, Lqkv;

    .line 516
    .line 517
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 518
    .line 519
    .line 520
    return-object p0

    .line 521
    :pswitch_c
    const-class p0, Lqrd;

    .line 522
    .line 523
    sget-object p1, Lqku;->a:Lqku;

    .line 524
    .line 525
    new-instance v0, Lqkt;

    .line 526
    .line 527
    const/16 v1, 0x18e

    .line 528
    .line 529
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 530
    .line 531
    .line 532
    sget-object p0, Lqkq;->a:Lxhg;

    .line 533
    .line 534
    new-instance p0, Lqkn;

    .line 535
    .line 536
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 537
    .line 538
    .line 539
    new-array p1, v3, [Lqpc;

    .line 540
    .line 541
    sget-object v1, Lnfk;->b:Lnfj;

    .line 542
    .line 543
    aput-object v1, p1, v2

    .line 544
    .line 545
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 546
    .line 547
    .line 548
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 549
    .line 550
    new-instance p0, Lqkv;

    .line 551
    .line 552
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 553
    .line 554
    .line 555
    return-object p0

    .line 556
    :pswitch_d
    const-class p0, Lqqn;

    .line 557
    .line 558
    sget-object p1, Lqku;->b:Lqku;

    .line 559
    .line 560
    new-instance v0, Lqkt;

    .line 561
    .line 562
    const/16 v4, 0x9c

    .line 563
    .line 564
    invoke-direct {v0, v4, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 565
    .line 566
    .line 567
    sget-object p0, Lqkq;->a:Lxhg;

    .line 568
    .line 569
    new-instance p0, Lqkn;

    .line 570
    .line 571
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 572
    .line 573
    .line 574
    new-array p1, v1, [Lqpc;

    .line 575
    .line 576
    sget-object v1, Lpmd;->a:Lqpc;

    .line 577
    .line 578
    aput-object v1, p1, v2

    .line 579
    .line 580
    sget-object v1, Lqqj;->b:Lqpc;

    .line 581
    .line 582
    aput-object v1, p1, v3

    .line 583
    .line 584
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 585
    .line 586
    .line 587
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 588
    .line 589
    new-instance p0, Lqkv;

    .line 590
    .line 591
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 592
    .line 593
    .line 594
    return-object p0

    .line 595
    :pswitch_e
    const-class p0, Lqpa;

    .line 596
    .line 597
    sget-object v0, Lqku;->b:Lqku;

    .line 598
    .line 599
    new-instance v4, Lqkt;

    .line 600
    .line 601
    const/16 v5, 0x50

    .line 602
    .line 603
    invoke-direct {v4, v5, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 604
    .line 605
    .line 606
    sget-object p0, Lqkq;->a:Lxhg;

    .line 607
    .line 608
    new-instance p0, Lqkn;

    .line 609
    .line 610
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 611
    .line 612
    .line 613
    const/4 v0, 0x3

    .line 614
    new-array v0, v0, [Lqpc;

    .line 615
    .line 616
    sget-object v5, Lpmd;->b:Lqpc;

    .line 617
    .line 618
    aput-object v5, v0, v2

    .line 619
    .line 620
    sget-object v2, Lrjp;->a:Lrjp;

    .line 621
    .line 622
    aput-object v2, v0, v3

    .line 623
    .line 624
    sget-object v2, Lrjb;->a:Lqpc;

    .line 625
    .line 626
    aput-object v2, v0, v1

    .line 627
    .line 628
    invoke-virtual {p0, v0}, Lqkn;->h([Lqpc;)V

    .line 629
    .line 630
    .line 631
    sget-object v0, Lqpb;->b:Lomh;

    .line 632
    .line 633
    new-instance v1, Lrzo;

    .line 634
    .line 635
    invoke-direct {v1, p1, v3}, Lrzo;-><init>(Landroid/content/Context;I)V

    .line 636
    .line 637
    .line 638
    invoke-virtual {p0, v0, v1}, Lqkn;->c(Lomh;Loms;)V

    .line 639
    .line 640
    .line 641
    new-instance p1, Lfuv;

    .line 642
    .line 643
    const/16 v0, 0x9

    .line 644
    .line 645
    invoke-direct {p1, v0}, Lfuv;-><init>(I)V

    .line 646
    .line 647
    .line 648
    const-string v0, "font_size_emoji_scaling_banner_shown_times"

    .line 649
    .line 650
    invoke-virtual {p0, v0, p1}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 651
    .line 652
    .line 653
    iput-object p0, v4, Lqkt;->f:Lqkn;

    .line 654
    .line 655
    new-instance p0, Lqkv;

    .line 656
    .line 657
    invoke-direct {p0, v4}, Lqkv;-><init>(Lqkt;)V

    .line 658
    .line 659
    .line 660
    return-object p0

    .line 661
    :pswitch_f
    const-class p0, Lqkd;

    .line 662
    .line 663
    const-class p1, Lqkf;

    .line 664
    .line 665
    sget-object v0, Lqku;->a:Lqku;

    .line 666
    .line 667
    new-instance v1, Lqkt;

    .line 668
    .line 669
    const/16 v4, 0x8a

    .line 670
    .line 671
    invoke-direct {v1, v4, p0, p1, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 672
    .line 673
    .line 674
    sget-object p0, Lqkq;->a:Lxhg;

    .line 675
    .line 676
    new-instance p0, Lqkn;

    .line 677
    .line 678
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 679
    .line 680
    .line 681
    new-array p1, v3, [Lqpc;

    .line 682
    .line 683
    sget-object v0, Lpmd;->c:Lqpc;

    .line 684
    .line 685
    aput-object v0, p1, v2

    .line 686
    .line 687
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 688
    .line 689
    .line 690
    sget-object p1, Lqke;->a:Lomh;

    .line 691
    .line 692
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 693
    .line 694
    .line 695
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 696
    .line 697
    new-instance p0, Lqkv;

    .line 698
    .line 699
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 700
    .line 701
    .line 702
    return-object p0

    .line 703
    :pswitch_10
    const-class p0, Lqjy;

    .line 704
    .line 705
    sget-object p1, Lqku;->b:Lqku;

    .line 706
    .line 707
    new-instance v0, Lqkt;

    .line 708
    .line 709
    const/16 v1, 0xfe

    .line 710
    .line 711
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 712
    .line 713
    .line 714
    new-instance p0, Lqkv;

    .line 715
    .line 716
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 717
    .line 718
    .line 719
    return-object p0

    .line 720
    :pswitch_11
    const-class p0, Lqiw;

    .line 721
    .line 722
    sget-object v0, Lqku;->c:Lqku;

    .line 723
    .line 724
    new-instance v1, Lqkt;

    .line 725
    .line 726
    const/16 v4, 0x14d

    .line 727
    .line 728
    invoke-direct {v1, v4, p0, p0, v0}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 729
    .line 730
    .line 731
    sget-object p0, Lqkq;->a:Lxhg;

    .line 732
    .line 733
    new-instance p0, Lqkn;

    .line 734
    .line 735
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 736
    .line 737
    .line 738
    const v0, 0x7f140976

    .line 739
    .line 740
    .line 741
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 742
    .line 743
    .line 744
    move-result-object p1

    .line 745
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 746
    .line 747
    .line 748
    new-array p1, v3, [Lqpc;

    .line 749
    .line 750
    sget-object v0, Lnfk;->b:Lnfj;

    .line 751
    .line 752
    aput-object v0, p1, v2

    .line 753
    .line 754
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 755
    .line 756
    .line 757
    iput-object p0, v1, Lqkt;->f:Lqkn;

    .line 758
    .line 759
    new-instance p0, Lqkv;

    .line 760
    .line 761
    invoke-direct {p0, v1}, Lqkv;-><init>(Lqkt;)V

    .line 762
    .line 763
    .line 764
    goto :goto_1

    .line 765
    :pswitch_12
    const-class p0, Lqcn;

    .line 766
    .line 767
    sget-object p1, Lqku;->c:Lqku;

    .line 768
    .line 769
    new-instance v0, Lqkt;

    .line 770
    .line 771
    const/16 v1, 0x17b

    .line 772
    .line 773
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 774
    .line 775
    .line 776
    sget-object p0, Lqkq;->a:Lxhg;

    .line 777
    .line 778
    new-instance p0, Lqkn;

    .line 779
    .line 780
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 781
    .line 782
    .line 783
    new-array p1, v3, [Lqpc;

    .line 784
    .line 785
    sget-object v1, Lnfk;->b:Lnfj;

    .line 786
    .line 787
    aput-object v1, p1, v2

    .line 788
    .line 789
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 790
    .line 791
    .line 792
    sget-object p1, Lqcn;->a:Lomh;

    .line 793
    .line 794
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 795
    .line 796
    .line 797
    new-instance p1, Lfuv;

    .line 798
    .line 799
    const/4 v1, 0x7

    .line 800
    invoke-direct {p1, v1}, Lfuv;-><init>(I)V

    .line 801
    .line 802
    .line 803
    const-string v1, "mdd_cleanup_done"

    .line 804
    .line 805
    invoke-virtual {p0, v1, p1}, Lqkn;->e(Ljava/lang/String;Ljava/util/function/BiPredicate;)V

    .line 806
    .line 807
    .line 808
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 809
    .line 810
    new-instance p0, Lqkv;

    .line 811
    .line 812
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 813
    .line 814
    .line 815
    goto :goto_1

    .line 816
    :pswitch_13
    const-class p0, Lqdh;

    .line 817
    .line 818
    sget-object p1, Lqku;->b:Lqku;

    .line 819
    .line 820
    new-instance v0, Lqkt;

    .line 821
    .line 822
    const/16 v1, 0x193

    .line 823
    .line 824
    invoke-direct {v0, v1, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 825
    .line 826
    .line 827
    sget-object p0, Lqkq;->a:Lxhg;

    .line 828
    .line 829
    new-instance p0, Lqkn;

    .line 830
    .line 831
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 832
    .line 833
    .line 834
    new-array p1, v3, [Lqpc;

    .line 835
    .line 836
    sget-object v1, Lnfk;->a:Lqpc;

    .line 837
    .line 838
    aput-object v1, p1, v2

    .line 839
    .line 840
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 841
    .line 842
    .line 843
    iput-object p0, v0, Lqkt;->f:Lqkn;

    .line 844
    .line 845
    new-instance p0, Lqkv;

    .line 846
    .line 847
    invoke-direct {p0, v0}, Lqkv;-><init>(Lqkt;)V

    .line 848
    .line 849
    .line 850
    :goto_1
    return-object p0

    .line 851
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
