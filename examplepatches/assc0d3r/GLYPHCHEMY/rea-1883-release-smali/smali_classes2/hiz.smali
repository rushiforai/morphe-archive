.class public final synthetic Lhiz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lhiz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lhiz;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 5

    .line 1
    iget v0, p0, Lhiz;->$cid:I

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
    check-cast p1, Lozm;

    .line 9
    .line 10
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p0, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;

    .line 13
    .line 14
    invoke-virtual {p0, p1, v2}, Lcom/google/android/libraries/inputmethod/ime/AbstractIme;->t(Lozm;Z)V

    .line 15
    .line 16
    .line 17
    return-void

    .line 18
    :pswitch_0
    check-cast p1, Lojj;

    .line 19
    .line 20
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lozz;->h(Lojj;)V

    .line 23
    .line 24
    .line 25
    return-void

    .line 26
    :pswitch_1
    check-cast p1, Lzhw;

    .line 27
    .line 28
    sget-object v0, Lsbl;->l:Lsbl;

    .line 29
    .line 30
    new-array v2, v2, [Ljava/lang/Object;

    .line 31
    .line 32
    aput-object p1, v2, v1

    .line 33
    .line 34
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast p0, Lihp;

    .line 37
    .line 38
    invoke-virtual {p0, v0, v2}, Lihp;->c(Lqic;[Ljava/lang/Object;)V

    .line 39
    .line 40
    .line 41
    return-void

    .line 42
    :pswitch_2
    check-cast p1, Loyr;

    .line 43
    .line 44
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast p0, Lify;

    .line 47
    .line 48
    iput-boolean v1, p0, Lify;->h:Z

    .line 49
    .line 50
    iget-object p0, p0, Lify;->f:Lifm;

    .line 51
    .line 52
    if-eqz p0, :cond_2

    .line 53
    .line 54
    invoke-virtual {p0}, Lifm;->e()V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :pswitch_3
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 59
    .line 60
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/korean/HmmKoreanDecodeProcessor;

    .line 63
    .line 64
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/korean/HmmKoreanDecodeProcessor;->c:Lhkq;

    .line 65
    .line 66
    iget-object v0, p0, Lhkq;->b:[Ljava/lang/String;

    .line 67
    .line 68
    iget-object v1, p0, Lhkq;->c:[I

    .line 69
    .line 70
    iget-object p0, p0, Lhkq;->a:Ljava/lang/String;

    .line 71
    .line 72
    invoke-virtual {p1, v0, v1, p0}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->c([Ljava/lang/String;[ILjava/lang/String;)V

    .line 73
    .line 74
    .line 75
    return-void

    .line 76
    :pswitch_4
    check-cast p1, Lfyv;

    .line 77
    .line 78
    if-eqz p1, :cond_2

    .line 79
    .line 80
    invoke-virtual {p1}, Lfyv;->i()Z

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    if-nez v0, :cond_2

    .line 85
    .line 86
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast p0, Liee;

    .line 89
    .line 90
    iget-object p0, p0, Liee;->f:Ljava/util/concurrent/atomic/AtomicReference;

    .line 91
    .line 92
    invoke-virtual {p0, p1}, Ljava/util/concurrent/atomic/AtomicReference;->getAndSet(Ljava/lang/Object;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    check-cast p0, Lfyv;

    .line 97
    .line 98
    invoke-virtual {p1, p0}, Lfyv;->equals(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result v0

    .line 102
    if-nez v0, :cond_0

    .line 103
    .line 104
    sput-boolean v2, Liee;->d:Z

    .line 105
    .line 106
    :cond_0
    if-eqz p0, :cond_2

    .line 107
    .line 108
    if-eq p0, p1, :cond_2

    .line 109
    .line 110
    invoke-virtual {p0}, Lfyv;->close()V

    .line 111
    .line 112
    .line 113
    return-void

    .line 114
    :pswitch_5
    check-cast p1, Lojj;

    .line 115
    .line 116
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-interface {p0, p1}, Lkbf;->e(Lojj;)V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :pswitch_6
    check-cast p1, Loyr;

    .line 123
    .line 124
    sget-object p1, Lhzu;->a:Lxhg;

    .line 125
    .line 126
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, Lxhd;

    .line 131
    .line 132
    const/16 v0, 0x5c

    .line 133
    .line 134
    const-string v1, "JarvisPromptNoticeBanner.java"

    .line 135
    .line 136
    const-string v2, "com/google/android/apps/inputmethod/libs/jarvis/prompt/JarvisPromptNoticeBanner"

    .line 137
    .line 138
    const-string v3, "maybeShowNoticeBanner"

    .line 139
    .line 140
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 141
    .line 142
    .line 143
    move-result-object p1

    .line 144
    check-cast p1, Lxhd;

    .line 145
    .line 146
    const-string v0, "JarvisPromptNotice banner view dismissed."

    .line 147
    .line 148
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 152
    .line 153
    check-cast p0, Lhzu;

    .line 154
    .line 155
    iget p1, p0, Lhzu;->d:I

    .line 156
    .line 157
    iget-object p0, p0, Lhzu;->c:Lhyv;

    .line 158
    .line 159
    invoke-interface {p0, p1}, Lhyv;->c(I)V

    .line 160
    .line 161
    .line 162
    return-void

    .line 163
    :pswitch_7
    check-cast p1, Lojj;

    .line 164
    .line 165
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 166
    .line 167
    check-cast p0, Loki;

    .line 168
    .line 169
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 170
    .line 171
    .line 172
    return-void

    .line 173
    :pswitch_8
    check-cast p1, Lojj;

    .line 174
    .line 175
    const-string v0, "p0"

    .line 176
    .line 177
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 181
    .line 182
    invoke-interface {p0, p1}, Lrmn;->c(Lojj;)V

    .line 183
    .line 184
    .line 185
    return-void

    .line 186
    :pswitch_9
    check-cast p1, Loyr;

    .line 187
    .line 188
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 189
    .line 190
    sget-object p1, Lhup;->a:Lj$/time/Duration;

    .line 191
    .line 192
    move-object p1, p0

    .line 193
    check-cast p1, Lqzm;

    .line 194
    .line 195
    const-string v0, "jarvis_access_point_cooperative_mode_tooltip_show_timestamp"

    .line 196
    .line 197
    invoke-virtual {p1, v0}, Lqzm;->al(Ljava/lang/String;)Z

    .line 198
    .line 199
    .line 200
    move-result v3

    .line 201
    if-eqz v3, :cond_2

    .line 202
    .line 203
    check-cast p0, Lcgm;

    .line 204
    .line 205
    const-wide/16 v3, 0x0

    .line 206
    .line 207
    invoke-virtual {p0, v0, v3, v4}, Lcgm;->c(Ljava/lang/String;J)J

    .line 208
    .line 209
    .line 210
    move-result-wide v3

    .line 211
    invoke-static {p1, v3, v4}, Lhup;->b(Lqzm;J)Z

    .line 212
    .line 213
    .line 214
    move-result p1

    .line 215
    if-eqz p1, :cond_2

    .line 216
    .line 217
    sget-object p1, Lhup;->a:Lj$/time/Duration;

    .line 218
    .line 219
    invoke-static {v3, v4, p1}, Lhup;->a(JLj$/time/Duration;)Z

    .line 220
    .line 221
    .line 222
    move-result p1

    .line 223
    const-string v0, "times_jarvis_access_point_cooperative_mode_tooltip_shown"

    .line 224
    .line 225
    if-eqz p1, :cond_1

    .line 226
    .line 227
    const/4 p1, 0x2

    .line 228
    invoke-virtual {p0, v0, p1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 229
    .line 230
    .line 231
    goto :goto_0

    .line 232
    :cond_1
    invoke-virtual {p0, v0, v1}, Lcgm;->b(Ljava/lang/String;I)I

    .line 233
    .line 234
    .line 235
    move-result p1

    .line 236
    add-int/2addr p1, v2

    .line 237
    invoke-virtual {p0, v0, p1}, Lcgm;->g(Ljava/lang/String;I)V

    .line 238
    .line 239
    .line 240
    goto :goto_0

    .line 241
    :pswitch_a
    check-cast p1, Landroid/view/View;

    .line 242
    .line 243
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 244
    .line 245
    check-cast p0, Lhtz;

    .line 246
    .line 247
    invoke-virtual {p0, p1}, Lhtz;->d(Landroid/view/View;)V

    .line 248
    .line 249
    .line 250
    goto :goto_0

    .line 251
    :pswitch_b
    check-cast p1, Lojj;

    .line 252
    .line 253
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 254
    .line 255
    check-cast p0, Lhsn;

    .line 256
    .line 257
    invoke-virtual {p0, p1}, Lhsn;->j(Lojj;)V

    .line 258
    .line 259
    .line 260
    goto :goto_0

    .line 261
    :pswitch_c
    check-cast p1, Lojj;

    .line 262
    .line 263
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast p0, Lhsn;

    .line 266
    .line 267
    invoke-virtual {p0, p1}, Lhsn;->j(Lojj;)V

    .line 268
    .line 269
    .line 270
    goto :goto_0

    .line 271
    :pswitch_d
    check-cast p1, Lojj;

    .line 272
    .line 273
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast p0, Lhqg;

    .line 276
    .line 277
    invoke-virtual {p0, p1}, Lhqg;->c(Lojj;)V

    .line 278
    .line 279
    .line 280
    goto :goto_0

    .line 281
    :pswitch_e
    check-cast p1, Lojj;

    .line 282
    .line 283
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast p0, Loki;

    .line 286
    .line 287
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 288
    .line 289
    .line 290
    goto :goto_0

    .line 291
    :pswitch_f
    check-cast p1, Lojj;

    .line 292
    .line 293
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 294
    .line 295
    check-cast p0, Loki;

    .line 296
    .line 297
    invoke-virtual {p0, p1}, Loki;->O(Lojj;)V

    .line 298
    .line 299
    .line 300
    goto :goto_0

    .line 301
    :pswitch_10
    check-cast p1, Lojj;

    .line 302
    .line 303
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 304
    .line 305
    check-cast p0, Lhpg;

    .line 306
    .line 307
    iget-object p0, p0, Lhpg;->g:Lhqg;

    .line 308
    .line 309
    if-eqz p0, :cond_2

    .line 310
    .line 311
    invoke-virtual {p0, p1}, Lhqg;->c(Lojj;)V

    .line 312
    .line 313
    .line 314
    goto :goto_0

    .line 315
    :pswitch_11
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;

    .line 316
    .line 317
    sget-object v0, Lcom/google/android/apps/inputmethod/libs/hmmhandwriting/HmmHandwritingIme;->u:Lxhg;

    .line 318
    .line 319
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 320
    .line 321
    check-cast p0, Ljava/lang/String;

    .line 322
    .line 323
    const/4 v0, 0x0

    .line 324
    invoke-virtual {p1, v0, v0, p0}, Lcom/google/android/apps/inputmethod/libs/hmm/MutableDictionaryAccessorImpl;->c([Ljava/lang/String;[ILjava/lang/String;)V

    .line 325
    .line 326
    .line 327
    goto :goto_0

    .line 328
    :pswitch_12
    check-cast p1, Ljava/util/Set;

    .line 329
    .line 330
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 331
    .line 332
    check-cast p0, Lhix;

    .line 333
    .line 334
    invoke-virtual {p0}, Lhix;->d()V

    .line 335
    .line 336
    .line 337
    goto :goto_0

    .line 338
    :pswitch_13
    check-cast p1, Lxaf;

    .line 339
    .line 340
    iget-object p0, p0, Lhiz;->a:Ljava/lang/Object;

    .line 341
    .line 342
    check-cast p0, Lhjf;

    .line 343
    .line 344
    invoke-virtual {p0, p1}, Lhjf;->a(Lxaf;)V

    .line 345
    .line 346
    .line 347
    :cond_2
    :goto_0
    return-void

    .line 348
    nop

    .line 349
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

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 1

    .line 1
    iget v0, p0, Lhiz;->$cid:I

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
