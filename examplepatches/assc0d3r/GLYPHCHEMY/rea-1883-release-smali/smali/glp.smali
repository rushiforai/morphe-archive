.class public final synthetic Lglp;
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
    iput p1, p0, Lglp;->$cid:I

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
    .locals 9

    .line 1
    iget p0, p0, Lglp;->$cid:I

    .line 2
    .line 3
    const-string v0, "MozcInputMethodEntryActivationContentObserver.java"

    .line 4
    .line 5
    const-string v1, "com/google/android/apps/inputmethod/libs/mozc/ime/MozcInputMethodEntryActivationContentObserver"

    .line 6
    .line 7
    move-object v3, p1

    .line 8
    packed-switch p0, :pswitch_data_0

    .line 9
    .line 10
    .line 11
    move-object p1, v3

    .line 12
    check-cast p1, Ljava/lang/Throwable;

    .line 13
    .line 14
    return-void

    .line 15
    :pswitch_0
    check-cast p1, Ljava/lang/Integer;

    .line 16
    .line 17
    invoke-static {}, Lrvc;->b()V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_1
    check-cast p1, Ljava/lang/Integer;

    .line 22
    .line 23
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    invoke-static {p0}, Lqju;->b(I)V

    .line 28
    .line 29
    .line 30
    return-void

    .line 31
    :pswitch_2
    check-cast p1, Lqhs;

    .line 32
    .line 33
    invoke-interface {p1}, Lqhs;->a()V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :pswitch_3
    check-cast p1, Landroid/view/View;

    .line 38
    .line 39
    invoke-virtual {p1}, Landroid/view/View;->forceLayout()V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_4
    check-cast p1, Ljava/lang/Boolean;

    .line 44
    .line 45
    return-void

    .line 46
    :pswitch_5
    sget-object p0, Ljjv;->a:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    const/16 v5, 0xc9

    .line 53
    .line 54
    const-string v6, "EmoticonDescriptionSuperpacksManager.java"

    .line 55
    .line 56
    const-string v2, "Failed to get packs"

    .line 57
    .line 58
    const-string v3, "com/google/android/apps/inputmethod/libs/search/emoticon/accessibility/EmoticonDescriptionSuperpacksManager"

    .line 59
    .line 60
    const-string v4, "triggerSync"

    .line 61
    .line 62
    move-object v1, p1

    .line 63
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 64
    .line 65
    .line 66
    return-void

    .line 67
    :pswitch_6
    move-object p1, v3

    .line 68
    check-cast p1, Ljava/io/File;

    .line 69
    .line 70
    invoke-static {}, Limz;->a()Limz;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    const-string v2, "reloadSpellcheckerEngine"

    .line 75
    .line 76
    if-nez p1, :cond_0

    .line 77
    .line 78
    sget-object p1, Lmly;->a:Lmly;

    .line 79
    .line 80
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-virtual {p1}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v3, p1, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast v3, Lmly;

    .line 90
    .line 91
    const-string v4, ""

    .line 92
    .line 93
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    iget v5, v3, Lmly;->b:I

    .line 97
    .line 98
    or-int/lit8 v5, v5, 0x1

    .line 99
    .line 100
    iput v5, v3, Lmly;->b:I

    .line 101
    .line 102
    iput-object v4, v3, Lmly;->c:Ljava/lang/String;

    .line 103
    .line 104
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 105
    .line 106
    .line 107
    move-result-object p1

    .line 108
    check-cast p1, Lmly;

    .line 109
    .line 110
    const/4 v3, 0x0

    .line 111
    invoke-static {v3}, Limp;->c(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p0, p1}, Limz;->o(Lmly;)V

    .line 115
    .line 116
    .line 117
    sget-object p0, Lilb;->a:Lxhg;

    .line 118
    .line 119
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object p0

    .line 123
    check-cast p0, Lxhd;

    .line 124
    .line 125
    const/16 p1, 0xa7

    .line 126
    .line 127
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object p0

    .line 131
    check-cast p0, Lxhd;

    .line 132
    .line 133
    const-string p1, "mozc spellchecker is unloaded"

    .line 134
    .line 135
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 136
    .line 137
    .line 138
    return-void

    .line 139
    :cond_0
    sget-object v3, Lmly;->a:Lmly;

    .line 140
    .line 141
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 142
    .line 143
    .line 144
    move-result-object v3

    .line 145
    invoke-virtual {p1}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 146
    .line 147
    .line 148
    move-result-object v4

    .line 149
    invoke-virtual {v3}, Laawz;->O()V

    .line 150
    .line 151
    .line 152
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 153
    .line 154
    check-cast v5, Lmly;

    .line 155
    .line 156
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 157
    .line 158
    .line 159
    iget v6, v5, Lmly;->b:I

    .line 160
    .line 161
    or-int/lit8 v6, v6, 0x1

    .line 162
    .line 163
    iput v6, v5, Lmly;->b:I

    .line 164
    .line 165
    iput-object v4, v5, Lmly;->c:Ljava/lang/String;

    .line 166
    .line 167
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 168
    .line 169
    .line 170
    move-result-object v3

    .line 171
    check-cast v3, Lmly;

    .line 172
    .line 173
    iget-object v4, v3, Lmly;->c:Ljava/lang/String;

    .line 174
    .line 175
    invoke-static {v4}, Limp;->c(Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    invoke-virtual {p0, v3}, Limz;->o(Lmly;)V

    .line 179
    .line 180
    .line 181
    sget-object p0, Lilb;->a:Lxhg;

    .line 182
    .line 183
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    check-cast p0, Lxhd;

    .line 188
    .line 189
    const/16 v3, 0xaa

    .line 190
    .line 191
    invoke-interface {p0, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    check-cast p0, Lxhd;

    .line 196
    .line 197
    const-string v0, "mozc spellchecker data file downloaded and installed. path = %s"

    .line 198
    .line 199
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 200
    .line 201
    .line 202
    return-void

    .line 203
    :pswitch_7
    move-object p1, v3

    .line 204
    check-cast p1, Lils;

    .line 205
    .line 206
    iget p0, p1, Lils;->b:I

    .line 207
    .line 208
    invoke-static {}, Limz;->a()Limz;

    .line 209
    .line 210
    .line 211
    move-result-object v2

    .line 212
    sget-object v3, Lmly;->a:Lmly;

    .line 213
    .line 214
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 215
    .line 216
    .line 217
    move-result-object v3

    .line 218
    iget-object v4, p1, Lils;->a:Ljava/io/File;

    .line 219
    .line 220
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 221
    .line 222
    .line 223
    move-result-object v4

    .line 224
    invoke-virtual {v3}, Laawz;->O()V

    .line 225
    .line 226
    .line 227
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 228
    .line 229
    check-cast v5, Lmly;

    .line 230
    .line 231
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    iget v6, v5, Lmly;->b:I

    .line 235
    .line 236
    or-int/lit8 v6, v6, 0x1

    .line 237
    .line 238
    iput v6, v5, Lmly;->b:I

    .line 239
    .line 240
    iput-object v4, v5, Lmly;->c:Ljava/lang/String;

    .line 241
    .line 242
    invoke-virtual {v3}, Laawz;->O()V

    .line 243
    .line 244
    .line 245
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 246
    .line 247
    check-cast v4, Lmly;

    .line 248
    .line 249
    iget v5, v4, Lmly;->b:I

    .line 250
    .line 251
    or-int/lit8 v5, v5, 0x4

    .line 252
    .line 253
    iput v5, v4, Lmly;->b:I

    .line 254
    .line 255
    iput p0, v4, Lmly;->d:I

    .line 256
    .line 257
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 258
    .line 259
    .line 260
    move-result-object p0

    .line 261
    check-cast p0, Lmly;

    .line 262
    .line 263
    invoke-virtual {v2, p0}, Limz;->l(Lmly;)V

    .line 264
    .line 265
    .line 266
    sget-object p0, Lilb;->a:Lxhg;

    .line 267
    .line 268
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 269
    .line 270
    .line 271
    move-result-object p0

    .line 272
    check-cast p0, Lxhd;

    .line 273
    .line 274
    const-string v2, "reloadEngine"

    .line 275
    .line 276
    const/16 v3, 0xa0

    .line 277
    .line 278
    invoke-interface {p0, v1, v2, v3, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 279
    .line 280
    .line 281
    move-result-object p0

    .line 282
    check-cast p0, Lxhd;

    .line 283
    .line 284
    const-string v0, "mozc decoder is reloaded with LM:%s"

    .line 285
    .line 286
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    goto :goto_0

    .line 290
    :pswitch_8
    move-object p1, v3

    .line 291
    check-cast p1, Ljava/lang/String;

    .line 292
    .line 293
    goto :goto_0

    .line 294
    :pswitch_9
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator;->a:Lxhg;

    .line 295
    .line 296
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 297
    .line 298
    .line 299
    move-result-object v2

    .line 300
    const/16 v7, 0x5fe

    .line 301
    .line 302
    const-string v8, "Delight5Facilitator.java"

    .line 303
    .line 304
    const-string v4, "Failed to delete p13n models"

    .line 305
    .line 306
    const-string v5, "com/google/android/apps/inputmethod/libs/delight5/Delight5Facilitator"

    .line 307
    .line 308
    const-string v6, "deleteP13nModels"

    .line 309
    .line 310
    invoke-static/range {v2 .. v8}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 311
    .line 312
    .line 313
    goto :goto_0

    .line 314
    :pswitch_a
    sget-object p0, Lglr;->a:Lxhg;

    .line 315
    .line 316
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 317
    .line 318
    .line 319
    move-result-object v2

    .line 320
    const/16 v7, 0x8f

    .line 321
    .line 322
    const-string v8, "ContentCacheSuperpacksManager.java"

    .line 323
    .line 324
    const-string v4, "Failed to get packs."

    .line 325
    .line 326
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheSuperpacksManager"

    .line 327
    .line 328
    const-string v6, "triggerSync"

    .line 329
    .line 330
    invoke-static/range {v2 .. v8}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 331
    .line 332
    .line 333
    :goto_0
    return-void

    .line 334
    nop

    .line 335
    :pswitch_data_0
    .packed-switch 0x0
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
    iget v0, p0, Lglp;->$cid:I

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
    :goto_0
    return-object p0

    .line 66
    nop

    .line 67
    :pswitch_data_0
    .packed-switch 0x0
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
