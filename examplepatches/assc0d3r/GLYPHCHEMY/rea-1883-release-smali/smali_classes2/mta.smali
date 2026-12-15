.class public final synthetic Lmta;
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
    iput p1, p0, Lmta;->$cid:I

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
    iget p0, p0, Lmta;->$cid:I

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
    check-cast p1, Ljava/lang/Runnable;

    .line 9
    .line 10
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 11
    .line 12
    .line 13
    return-void

    .line 14
    :pswitch_0
    check-cast p1, Ltkm;

    .line 15
    .line 16
    return-void

    .line 17
    :pswitch_1
    check-cast p1, Ljava/lang/AutoCloseable;

    .line 18
    .line 19
    :try_start_0
    instance-of p0, p1, Ljava/lang/AutoCloseable;

    .line 20
    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-interface {p1}, Ljava/lang/AutoCloseable;->close()V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :cond_0
    instance-of p0, p1, Ljava/util/concurrent/ExecutorService;

    .line 28
    .line 29
    if-eqz p0, :cond_1

    .line 30
    .line 31
    check-cast p1, Ljava/util/concurrent/ExecutorService;

    .line 32
    .line 33
    invoke-static {p1}, La;->r(Ljava/util/concurrent/ExecutorService;)V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_1
    instance-of p0, p1, Landroid/content/res/TypedArray;

    .line 38
    .line 39
    if-eqz p0, :cond_2

    .line 40
    .line 41
    check-cast p1, Landroid/content/res/TypedArray;

    .line 42
    .line 43
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :cond_2
    instance-of p0, p1, Landroid/media/MediaMetadataRetriever;

    .line 48
    .line 49
    if-eqz p0, :cond_3

    .line 50
    .line 51
    check-cast p1, Landroid/media/MediaMetadataRetriever;

    .line 52
    .line 53
    invoke-virtual {p1}, Landroid/media/MediaMetadataRetriever;->release()V

    .line 54
    .line 55
    .line 56
    return-void

    .line 57
    :cond_3
    instance-of p0, p1, Landroid/media/MediaDrm;

    .line 58
    .line 59
    if-eqz p0, :cond_4

    .line 60
    .line 61
    check-cast p1, Landroid/media/MediaDrm;

    .line 62
    .line 63
    invoke-virtual {p1}, Landroid/media/MediaDrm;->release()V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :cond_4
    instance-of p0, p1, Landroid/drm/DrmManagerClient;

    .line 68
    .line 69
    if-eqz p0, :cond_5

    .line 70
    .line 71
    check-cast p1, Landroid/drm/DrmManagerClient;

    .line 72
    .line 73
    invoke-virtual {p1}, Landroid/drm/DrmManagerClient;->release()V

    .line 74
    .line 75
    .line 76
    return-void

    .line 77
    :cond_5
    instance-of p0, p1, Landroid/content/ContentProviderClient;

    .line 78
    .line 79
    if-eqz p0, :cond_6

    .line 80
    .line 81
    check-cast p1, Landroid/content/ContentProviderClient;

    .line 82
    .line 83
    invoke-virtual {p1}, Landroid/content/ContentProviderClient;->release()Z

    .line 84
    .line 85
    .line 86
    return-void

    .line 87
    :cond_6
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 88
    .line 89
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 90
    .line 91
    .line 92
    throw p0
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 93
    :catch_0
    move-exception v0

    .line 94
    move-object p0, v0

    .line 95
    move-object v6, p0

    .line 96
    sget-object p0, Ltje;->a:Lxhg;

    .line 97
    .line 98
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    const/16 v4, 0x5e

    .line 103
    .line 104
    const-string v5, "AsyncLoadingCache.java"

    .line 105
    .line 106
    const-string v1, "Failed to close element [SD]"

    .line 107
    .line 108
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/shared/AsyncLoadingCache"

    .line 109
    .line 110
    const-string v3, "closeWhenLoaded"

    .line 111
    .line 112
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 113
    .line 114
    .line 115
    return-void

    .line 116
    :pswitch_2
    check-cast p1, Lacjv;

    .line 117
    .line 118
    invoke-virtual {p1}, Lacjv;->t()V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :pswitch_3
    check-cast p1, Lacjv;

    .line 123
    .line 124
    invoke-virtual {p1}, Lacjv;->t()V

    .line 125
    .line 126
    .line 127
    return-void

    .line 128
    :pswitch_4
    check-cast p1, Ljava/lang/Throwable;

    .line 129
    .line 130
    return-void

    .line 131
    :pswitch_5
    check-cast p1, Ljava/lang/Throwable;

    .line 132
    .line 133
    sget-object p0, Ltai;->a:Lxhg;

    .line 134
    .line 135
    return-void

    .line 136
    :pswitch_6
    move-object v6, p1

    .line 137
    check-cast v6, Ljava/lang/Throwable;

    .line 138
    .line 139
    instance-of p0, v6, Ljava/util/concurrent/CancellationException;

    .line 140
    .line 141
    if-nez p0, :cond_7

    .line 142
    .line 143
    sget-object p0, Lsqf;->a:Lxhg;

    .line 144
    .line 145
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v0

    .line 149
    const/16 v4, 0xe8

    .line 150
    .line 151
    const-string v5, "Dictation.java"

    .line 152
    .line 153
    const-string v1, "Failed to start dictation because starting Oration failed [SD]"

    .line 154
    .line 155
    const-string v2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/dictation/Dictation"

    .line 156
    .line 157
    const-string v3, "onStartAudioSessionDone"

    .line 158
    .line 159
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_7
    check-cast p1, Lqxf;

    .line 164
    .line 165
    invoke-interface {p1}, Lqxf;->g()V

    .line 166
    .line 167
    .line 168
    return-void

    .line 169
    :pswitch_8
    check-cast p1, Lqxf;

    .line 170
    .line 171
    invoke-interface {p1}, Lqxf;->j()V

    .line 172
    .line 173
    .line 174
    return-void

    .line 175
    :pswitch_9
    sget-object p0, Lqrw;->a:Lxhg;

    .line 176
    .line 177
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    const/16 v5, 0xb3

    .line 182
    .line 183
    const-string v6, "OnDeviceScamScorer.java"

    .line 184
    .line 185
    const-string v2, "Failed to findMostSimilar"

    .line 186
    .line 187
    const-string v3, "com/google/android/libraries/inputmethod/ondevicescam/OnDeviceScamScorer"

    .line 188
    .line 189
    const-string v4, "findMostSimilarInternal"

    .line 190
    .line 191
    move-object v1, p1

    .line 192
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 193
    .line 194
    .line 195
    return-void

    .line 196
    :pswitch_a
    move-object v1, p1

    .line 197
    sget-object p0, Lqrw;->a:Lxhg;

    .line 198
    .line 199
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    const/16 v5, 0x50

    .line 204
    .line 205
    const-string v6, "OnDeviceScamScorer.java"

    .line 206
    .line 207
    const-string v2, "Failed to initialize OnDeviceScamScorer"

    .line 208
    .line 209
    const-string v3, "com/google/android/libraries/inputmethod/ondevicescam/OnDeviceScamScorer"

    .line 210
    .line 211
    const-string v4, "initializeInternal"

    .line 212
    .line 213
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 214
    .line 215
    .line 216
    goto :goto_0

    .line 217
    :pswitch_b
    move-object v1, p1

    .line 218
    sget-object p0, Lqro;->a:Lxhg;

    .line 219
    .line 220
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    const/16 v5, 0xd3

    .line 225
    .line 226
    const-string v6, "DelegatedPartitionLoader.java"

    .line 227
    .line 228
    const-string v2, "Failed to preload partitions"

    .line 229
    .line 230
    const-string v3, "com/google/android/libraries/inputmethod/ondevicescam/DelegatedPartitionLoader"

    .line 231
    .line 232
    const-string v4, "maybePreloadPartitions"

    .line 233
    .line 234
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 235
    .line 236
    .line 237
    goto :goto_0

    .line 238
    :pswitch_c
    move-object v1, p1

    .line 239
    move-object p1, v1

    .line 240
    check-cast p1, Lpsv;

    .line 241
    .line 242
    const/4 p0, 0x0

    .line 243
    invoke-interface {p1, p0}, Lpsv;->v(Landroid/view/View;)V

    .line 244
    .line 245
    .line 246
    invoke-interface {p1}, Lpsv;->e()V

    .line 247
    .line 248
    .line 249
    goto :goto_0

    .line 250
    :pswitch_d
    move-object v1, p1

    .line 251
    sget-object p0, Lnws;->a:Lxhg;

    .line 252
    .line 253
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    const/16 v5, 0x110

    .line 258
    .line 259
    const-string v6, "EmojiKitchenShareConfirmationPopupView.java"

    .line 260
    .line 261
    const-string v2, "Failed to update favorite"

    .line 262
    .line 263
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/ui/EmojiKitchenShareConfirmationPopupView"

    .line 264
    .line 265
    const-string v4, "getFavoriteImageViewOnClickListener"

    .line 266
    .line 267
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 268
    .line 269
    .line 270
    goto :goto_0

    .line 271
    :pswitch_e
    move-object v1, p1

    .line 272
    sget-object p0, Lnws;->a:Lxhg;

    .line 273
    .line 274
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 275
    .line 276
    .line 277
    move-result-object v0

    .line 278
    const/16 v5, 0xe5

    .line 279
    .line 280
    const-string v6, "EmojiKitchenShareConfirmationPopupView.java"

    .line 281
    .line 282
    const-string v2, "Failed to get isFavorite or not"

    .line 283
    .line 284
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/ui/EmojiKitchenShareConfirmationPopupView"

    .line 285
    .line 286
    const-string v4, "setupFavoriteImage"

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
    check-cast p1, Landroid/content/Context;

    .line 295
    .line 296
    goto :goto_0

    .line 297
    :pswitch_10
    move-object v1, p1

    .line 298
    sget-object p0, Lnvl;->a:Lxhg;

    .line 299
    .line 300
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 301
    .line 302
    .line 303
    move-result-object v0

    .line 304
    const/16 v5, 0x80

    .line 305
    .line 306
    const-string v6, "ContentSuggestionQueriesDispatcher.java"

    .line 307
    .line 308
    const-string v2, "Failed to get content suggestion queries"

    .line 309
    .line 310
    const-string v3, "com/google/android/libraries/inputmethod/contentsuggestion/data/ContentSuggestionQueriesDispatcher"

    .line 311
    .line 312
    const-string v4, "onTextBeforeCursorChangedInternal"

    .line 313
    .line 314
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 315
    .line 316
    .line 317
    goto :goto_0

    .line 318
    :pswitch_11
    move-object v1, p1

    .line 319
    move-object p1, v1

    .line 320
    check-cast p1, Landroid/view/View;

    .line 321
    .line 322
    invoke-virtual {p1}, Landroid/view/View;->performLongClick()Z

    .line 323
    .line 324
    .line 325
    goto :goto_0

    .line 326
    :pswitch_12
    move-object v1, p1

    .line 327
    move-object p1, v1

    .line 328
    check-cast p1, Landroid/view/View;

    .line 329
    .line 330
    invoke-virtual {p1}, Landroid/view/View;->performClick()Z

    .line 331
    .line 332
    .line 333
    :cond_7
    :goto_0
    :pswitch_13
    return-void

    .line 334
    nop

    .line 335
    :pswitch_data_0
    .packed-switch 0x0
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
        :pswitch_13
        :pswitch_0
    .end packed-switch
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lmta;->$cid:I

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
