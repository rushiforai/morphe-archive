.class public final synthetic Lffk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lffk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget p0, p0, Lffk;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    move-object v1, p1

    .line 7
    move-object p1, v1

    .line 8
    check-cast p1, Ltpi;

    .line 9
    .line 10
    iget-object p0, p1, Ltpi;->d:Ljava/lang/Object;

    .line 11
    .line 12
    sget-object p0, Lide;->a:Lxhg;

    .line 13
    .line 14
    return-void

    .line 15
    :pswitch_0
    check-cast p1, Ljava/lang/Throwable;

    .line 16
    .line 17
    sget-object p0, Libl;->a:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const/16 p1, 0x66

    .line 26
    .line 27
    const-string v0, "PersonalizationDebugController.java"

    .line 28
    .line 29
    const-string v1, "com/google/android/apps/inputmethod/libs/jarvis/prompt/PersonalizationDebugController"

    .line 30
    .line 31
    const-string v2, "onActivate"

    .line 32
    .line 33
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string p1, "History future cancelled."

    .line 40
    .line 41
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    return-void

    .line 45
    :pswitch_1
    check-cast p1, Landroid/view/View;

    .line 46
    .line 47
    sget-object p0, Lhup;->a:Lj$/time/Duration;

    .line 48
    .line 49
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;

    .line 50
    .line 51
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/widgets/BubbleHintView;->c()V

    .line 52
    .line 53
    .line 54
    return-void

    .line 55
    :pswitch_2
    check-cast p1, Ljava/lang/Runnable;

    .line 56
    .line 57
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :pswitch_3
    check-cast p1, Loyr;

    .line 62
    .line 63
    sget-object p0, Lhgh;->a:Lxhg;

    .line 64
    .line 65
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Lxhd;

    .line 70
    .line 71
    const/16 p1, 0x105

    .line 72
    .line 73
    const-string v0, "PromoUiManager.java"

    .line 74
    .line 75
    const-string v1, "com/google/android/apps/inputmethod/libs/genaivoice/smartedit/PromoUiManager"

    .line 76
    .line 77
    const-string v2, "createPromoBanner"

    .line 78
    .line 79
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    check-cast p0, Lxhd;

    .line 84
    .line 85
    const-string p1, "SmartEdit promo banner dismissed"

    .line 86
    .line 87
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :pswitch_4
    sget-object p0, Lgyw;->a:Lxhg;

    .line 92
    .line 93
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    const/16 v5, 0x24c

    .line 98
    .line 99
    const-string v6, "ExpressionMetricsProcessor.java"

    .line 100
    .line 101
    const-string v2, "Failed to handle increment share response."

    .line 102
    .line 103
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/metrics/impl/ExpressionMetricsProcessor"

    .line 104
    .line 105
    const-string v4, "processImageShare"

    .line 106
    .line 107
    move-object v1, p1

    .line 108
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 109
    .line 110
    .line 111
    return-void

    .line 112
    :pswitch_5
    move-object v1, p1

    .line 113
    move-object p1, v1

    .line 114
    check-cast p1, Ljava/lang/Void;

    .line 115
    .line 116
    return-void

    .line 117
    :pswitch_6
    move-object v1, p1

    .line 118
    sget-object p0, Lgqk;->a:Lxhg;

    .line 119
    .line 120
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 121
    .line 122
    .line 123
    move-result-object v0

    .line 124
    const/16 v5, 0x188

    .line 125
    .line 126
    const-string v6, "ExpressionMomentKeyboardPeer.java"

    .line 127
    .line 128
    const-string v2, "Failed to get the proactive emoji kitchen results"

    .line 129
    .line 130
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/expressionmoment/impl/ExpressionMomentKeyboardPeer"

    .line 131
    .line 132
    const-string v4, "updateCandidates"

    .line 133
    .line 134
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 135
    .line 136
    .line 137
    return-void

    .line 138
    :pswitch_7
    move-object v1, p1

    .line 139
    move-object p1, v1

    .line 140
    check-cast p1, Ljava/lang/Throwable;

    .line 141
    .line 142
    return-void

    .line 143
    :pswitch_8
    move-object v1, p1

    .line 144
    sget-object p0, Lgnv;->a:Lxhg;

    .line 145
    .line 146
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    const/16 v5, 0x2ee

    .line 151
    .line 152
    const-string v6, "EmojifyExtensionImpl.java"

    .line 153
    .line 154
    const-string v2, "Failed to get emojify suggestions"

    .line 155
    .line 156
    const-string v3, "com/google/android/apps/inputmethod/libs/expression/emojify/impl/EmojifyExtensionImpl"

    .line 157
    .line 158
    const-string v4, "emojifyInputText"

    .line 159
    .line 160
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 161
    .line 162
    .line 163
    return-void

    .line 164
    :pswitch_9
    move-object v1, p1

    .line 165
    move-object p1, v1

    .line 166
    check-cast p1, Lrnu;

    .line 167
    .line 168
    const-string p0, "Expected in UI thread, but not."

    .line 169
    .line 170
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    iget-object p0, p1, Lrnu;->b:Lrnt;

    .line 174
    .line 175
    invoke-interface {p0}, Lrnt;->c()V

    .line 176
    .line 177
    .line 178
    iget-object p0, p1, Lrnu;->a:Landroid/view/SurfaceView;

    .line 179
    .line 180
    invoke-virtual {p0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    invoke-interface {v0, p1}, Landroid/view/SurfaceHolder;->addCallback(Landroid/view/SurfaceHolder$Callback;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {p0}, Landroid/view/SurfaceView;->getHolder()Landroid/view/SurfaceHolder;

    .line 188
    .line 189
    .line 190
    move-result-object p0

    .line 191
    invoke-interface {p0}, Landroid/view/SurfaceHolder;->getSurface()Landroid/view/Surface;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    if-eqz p0, :cond_0

    .line 196
    .line 197
    invoke-virtual {p0}, Landroid/view/Surface;->isValid()Z

    .line 198
    .line 199
    .line 200
    move-result p0

    .line 201
    if-eqz p0, :cond_0

    .line 202
    .line 203
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    invoke-virtual {p0, p1}, Landroid/view/Choreographer;->postFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 208
    .line 209
    .line 210
    return-void

    .line 211
    :pswitch_a
    move-object v1, p1

    .line 212
    move-object p1, v1

    .line 213
    check-cast p1, Landroid/view/ViewPropertyAnimator;

    .line 214
    .line 215
    invoke-virtual {p1}, Landroid/view/ViewPropertyAnimator;->start()V

    .line 216
    .line 217
    .line 218
    return-void

    .line 219
    :pswitch_b
    move-object v1, p1

    .line 220
    move-object p1, v1

    .line 221
    check-cast p1, Lrnu;

    .line 222
    .line 223
    invoke-virtual {p1}, Lrnu;->a()V

    .line 224
    .line 225
    .line 226
    return-void

    .line 227
    :pswitch_c
    move-object v1, p1

    .line 228
    move-object p1, v1

    .line 229
    check-cast p1, Landroid/view/ViewPropertyAnimator;

    .line 230
    .line 231
    invoke-virtual {p1}, Landroid/view/ViewPropertyAnimator;->cancel()V

    .line 232
    .line 233
    .line 234
    return-void

    .line 235
    :pswitch_d
    move-object v1, p1

    .line 236
    move-object p1, v1

    .line 237
    check-cast p1, Ljava/lang/Throwable;

    .line 238
    .line 239
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 240
    .line 241
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 242
    .line 243
    .line 244
    move-result-object p0

    .line 245
    check-cast p0, Lxhd;

    .line 246
    .line 247
    invoke-interface {p0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object p0

    .line 251
    check-cast p0, Lxhd;

    .line 252
    .line 253
    const/16 p1, 0x27b

    .line 254
    .line 255
    const-string v0, "Delight5Facilitator.java"

    .line 256
    .line 257
    const-string v1, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator"

    .line 258
    .line 259
    const-string v2, "updateExpectedKLPVersion"

    .line 260
    .line 261
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 262
    .line 263
    .line 264
    move-result-object p0

    .line 265
    check-cast p0, Lxhd;

    .line 266
    .line 267
    invoke-interface {p0}, Lxhd;->r()V

    .line 268
    .line 269
    .line 270
    goto :goto_0

    .line 271
    :pswitch_e
    move-object v1, p1

    .line 272
    sget-object p0, Lfxi;->c:Lxhg;

    .line 273
    .line 274
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    const/16 v5, 0x13d

    .line 279
    .line 280
    const-string v6, "CrankFacilitator.java"

    .line 281
    .line 282
    const-string v2, "Delete packs failed."

    .line 283
    .line 284
    const-string v3, "com/google/android/apps/inputmethod/libs/crank/CrankFacilitator"

    .line 285
    .line 286
    const-string v4, "deletePacks"

    .line 287
    .line 288
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 289
    .line 290
    .line 291
    goto :goto_0

    .line 292
    :pswitch_f
    move-object v1, p1

    .line 293
    move-object p1, v1

    .line 294
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 295
    .line 296
    iget-object p0, p1, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->a:Lnjw;

    .line 297
    .line 298
    invoke-virtual {p0}, Lnjw;->a()J

    .line 299
    .line 300
    .line 301
    move-result-wide p0

    .line 302
    invoke-static {p0, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->nativeRefreshData(J)V

    .line 303
    .line 304
    .line 305
    goto :goto_0

    .line 306
    :pswitch_10
    move-object v1, p1

    .line 307
    move-object p1, v1

    .line 308
    check-cast p1, Lacca;

    .line 309
    .line 310
    sget-object p0, Lfgp;->a:Lxhg;

    .line 311
    .line 312
    sget-object p0, Lacca;->c:Lacbr;

    .line 313
    .line 314
    sget v0, Lacbv;->d:I

    .line 315
    .line 316
    new-instance v0, Lacbq;

    .line 317
    .line 318
    const-string v1, "X-Goog-Api-Key"

    .line 319
    .line 320
    invoke-direct {v0, v1, p0}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 321
    .line 322
    .line 323
    const-string v1, "AIzaSyDUZdHhKbT1Qx65h4Y1oSUogU4IQRWYGPM"

    .line 324
    .line 325
    invoke-virtual {p1, v0, v1}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 326
    .line 327
    .line 328
    new-instance v0, Lacbq;

    .line 329
    .line 330
    const-string v1, "X-Android-Package"

    .line 331
    .line 332
    invoke-direct {v0, v1, p0}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 333
    .line 334
    .line 335
    const-string v1, "com.google.android.inputmethod.latin"

    .line 336
    .line 337
    invoke-virtual {p1, v0, v1}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 338
    .line 339
    .line 340
    new-instance v0, Lacbq;

    .line 341
    .line 342
    const-string v1, "X-Android-Cert"

    .line 343
    .line 344
    invoke-direct {v0, v1, p0}, Lacbq;-><init>(Ljava/lang/String;Lacbr;)V

    .line 345
    .line 346
    .line 347
    const-string p0, "58E1C4133F7441EC3D2C270270A14802DA47BA0E"

    .line 348
    .line 349
    invoke-virtual {p1, v0, p0}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 350
    .line 351
    .line 352
    goto :goto_0

    .line 353
    :pswitch_11
    move-object v1, p1

    .line 354
    move-object p1, v1

    .line 355
    check-cast p1, Lwim;

    .line 356
    .line 357
    sget-object p0, Lffr;->a:Lxhg;

    .line 358
    .line 359
    goto :goto_0

    .line 360
    :pswitch_12
    move-object v1, p1

    .line 361
    move-object p1, v1

    .line 362
    check-cast p1, Loyr;

    .line 363
    .line 364
    sget-object p0, Lffr;->a:Lxhg;

    .line 365
    .line 366
    :cond_0
    :goto_0
    :pswitch_13
    return-void

    .line 367
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_13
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lffk;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :pswitch_c
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    goto :goto_0

    .line 76
    :pswitch_d
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_0

    .line 81
    :pswitch_e
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :pswitch_f
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_0

    .line 91
    :pswitch_10
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 92
    .line 93
    .line 94
    move-result-object p0

    .line 95
    goto :goto_0

    .line 96
    :pswitch_11
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    goto :goto_0

    .line 101
    :pswitch_12
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :pswitch_13
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 107
    .line 108
    .line 109
    move-result-object p0

    .line 110
    :goto_0
    return-object p0

    .line 111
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
