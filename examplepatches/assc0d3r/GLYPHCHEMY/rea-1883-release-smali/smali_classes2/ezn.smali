.class public final synthetic Lezn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(ILqib;I)V
    .locals 0

    .line 13
    iput p3, p0, Lezn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput p1, p0, Lezn;->a:I

    iput-object p2, p0, Lezn;->b:Ljava/lang/Object;

    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 12
    iput p3, p0, Lezn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lezn;->b:Ljava/lang/Object;

    iput p2, p0, Lezn;->a:I

    return-void
.end method

.method public synthetic constructor <init>(Ljwc;I)V
    .locals 0

    .line 1
    iput p2, p0, Lezn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lezn;->b:Ljava/lang/Object;

    .line 7
    .line 8
    const/4 p1, 0x2

    .line 9
    iput p1, p0, Lezn;->a:I

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 7

    .line 1
    iget v0, p0, Lezn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    move-object v1, p1

    .line 8
    move-object p1, v1

    .line 9
    check-cast p1, Lwoh;

    .line 10
    .line 11
    sget-object v0, Ltai;->a:Lxhg;

    .line 12
    .line 13
    iget v0, p0, Lezn;->a:I

    .line 14
    .line 15
    iget-object p0, p0, Lezn;->b:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-interface {p0, p1, v0}, Lszv;->o(Lwoh;I)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :pswitch_0
    check-cast p1, Lwoh;

    .line 22
    .line 23
    sget-object v0, Ltai;->a:Lxhg;

    .line 24
    .line 25
    iget v0, p0, Lezn;->a:I

    .line 26
    .line 27
    iget-object p0, p0, Lezn;->b:Ljava/lang/Object;

    .line 28
    .line 29
    invoke-interface {p0, p1, v0}, Lszv;->o(Lwoh;I)V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :pswitch_1
    check-cast p1, Lgtl;

    .line 34
    .line 35
    sget-object v0, Lgyn;->y:Lgyn;

    .line 36
    .line 37
    sget-object v2, Lxqp;->a:Lxqp;

    .line 38
    .line 39
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    invoke-virtual {v2}, Laawz;->O()V

    .line 44
    .line 45
    .line 46
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 47
    .line 48
    check-cast v3, Lxqp;

    .line 49
    .line 50
    const/16 v4, 0xd

    .line 51
    .line 52
    iput v4, v3, Lxqp;->c:I

    .line 53
    .line 54
    iget v4, v3, Lxqp;->b:I

    .line 55
    .line 56
    or-int/2addr v4, v1

    .line 57
    iput v4, v3, Lxqp;->b:I

    .line 58
    .line 59
    const/4 v3, 0x2

    .line 60
    invoke-static {v3}, Ljwc;->p(I)Lxqo;

    .line 61
    .line 62
    .line 63
    move-result-object v4

    .line 64
    invoke-virtual {v2}, Laawz;->O()V

    .line 65
    .line 66
    .line 67
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 68
    .line 69
    check-cast v5, Lxqp;

    .line 70
    .line 71
    iget v4, v4, Lxqo;->w:I

    .line 72
    .line 73
    iput v4, v5, Lxqp;->d:I

    .line 74
    .line 75
    iget v4, v5, Lxqp;->b:I

    .line 76
    .line 77
    or-int/2addr v4, v3

    .line 78
    iput v4, v5, Lxqp;->b:I

    .line 79
    .line 80
    invoke-virtual {p1}, Lgtl;->a()Lxrj;

    .line 81
    .line 82
    .line 83
    move-result-object v4

    .line 84
    invoke-virtual {v2}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v5, v2, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast v5, Lxqp;

    .line 90
    .line 91
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    iput-object v4, v5, Lxqp;->i:Lxrj;

    .line 95
    .line 96
    iget v4, v5, Lxqp;->b:I

    .line 97
    .line 98
    or-int/lit16 v4, v4, 0x80

    .line 99
    .line 100
    iput v4, v5, Lxqp;->b:I

    .line 101
    .line 102
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    new-array v3, v3, [Ljava/lang/Object;

    .line 107
    .line 108
    const/4 v4, 0x0

    .line 109
    aput-object v2, v3, v4

    .line 110
    .line 111
    aput-object p1, v3, v1

    .line 112
    .line 113
    iget-object p0, p0, Lezn;->b:Ljava/lang/Object;

    .line 114
    .line 115
    check-cast p0, Ljwc;

    .line 116
    .line 117
    iget-object p0, p0, Ljwc;->b:Lqhw;

    .line 118
    .line 119
    invoke-interface {p0, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    return-void

    .line 123
    :pswitch_2
    iget v0, p0, Lezn;->a:I

    .line 124
    .line 125
    const-string v1, "EmojiKitchenOnDeviceScamEngine.Initialize"

    .line 126
    .line 127
    invoke-static {v1, v0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 128
    .line 129
    .line 130
    iget-object p0, p0, Lezn;->b:Ljava/lang/Object;

    .line 131
    .line 132
    invoke-interface {p0}, Lqib;->b()V

    .line 133
    .line 134
    .line 135
    sget-object p0, Ljbf;->a:Lxhg;

    .line 136
    .line 137
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    const/16 v5, 0x106

    .line 142
    .line 143
    const-string v6, "EmojiKitchenOnDeviceScamEngineImpl.java"

    .line 144
    .line 145
    const-string v2, "Failed to initialize EmojiKitchenOnDeviceScamEngine"

    .line 146
    .line 147
    const-string v3, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/scamindex/impl/EmojiKitchenOnDeviceScamEngineImpl"

    .line 148
    .line 149
    const-string v4, "initialize"

    .line 150
    .line 151
    move-object v1, p1

    .line 152
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 153
    .line 154
    .line 155
    return-void

    .line 156
    :pswitch_3
    check-cast p1, Ljava/lang/Throwable;

    .line 157
    .line 158
    sget-object p1, Ljbf;->a:Lxhg;

    .line 159
    .line 160
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object p1

    .line 164
    check-cast p1, Lxhd;

    .line 165
    .line 166
    const/16 v0, 0xaf

    .line 167
    .line 168
    const-string v1, "EmojiKitchenOnDeviceScamEngineImpl.java"

    .line 169
    .line 170
    const-string v2, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/scamindex/impl/EmojiKitchenOnDeviceScamEngineImpl"

    .line 171
    .line 172
    const-string v3, "findNearestNeighbors"

    .line 173
    .line 174
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 175
    .line 176
    .line 177
    move-result-object p1

    .line 178
    check-cast p1, Lxhd;

    .line 179
    .line 180
    const-string v0, "EmojiKitchenOnDeviceScamEngineImpl findNearestNeighbors failed."

    .line 181
    .line 182
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 183
    .line 184
    .line 185
    iget-object p1, p0, Lezn;->b:Ljava/lang/Object;

    .line 186
    .line 187
    invoke-interface {p1}, Lqib;->b()V

    .line 188
    .line 189
    .line 190
    const-string p1, "EmojiKitchenOnDeviceScamEngine.FindNearestNeighbors"

    .line 191
    .line 192
    iget p0, p0, Lezn;->a:I

    .line 193
    .line 194
    invoke-static {p1, p0}, Lrxk;->c(Ljava/lang/String;I)V

    .line 195
    .line 196
    .line 197
    goto :goto_0

    .line 198
    :pswitch_4
    iget-object v0, p0, Lezn;->b:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast v0, Lgqk;

    .line 201
    .line 202
    iget-object v0, v0, Lgqk;->f:Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;

    .line 203
    .line 204
    check-cast p1, Lwyx;

    .line 205
    .line 206
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/recyclerview/BindingRecyclerView;->a()Lreh;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    if-eqz v0, :cond_2

    .line 211
    .line 212
    iget p0, p0, Lezn;->a:I

    .line 213
    .line 214
    const-class v2, Lgkc;

    .line 215
    .line 216
    add-int/2addr p0, v1

    .line 217
    invoke-virtual {v0, v2, p0, p1}, Lreh;->I(Ljava/lang/Class;ILjava/util/Collection;)V

    .line 218
    .line 219
    .line 220
    goto :goto_0

    .line 221
    :pswitch_5
    check-cast p1, Lwyx;

    .line 222
    .line 223
    iget-object v0, p0, Lezn;->b:Ljava/lang/Object;

    .line 224
    .line 225
    move-object v1, v0

    .line 226
    check-cast v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;

    .line 227
    .line 228
    iget-object v2, v1, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 229
    .line 230
    if-eqz v2, :cond_0

    .line 231
    .line 232
    iget p0, p0, Lezn;->a:I

    .line 233
    .line 234
    invoke-virtual {v1, p1, p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->s(Lwyx;I)Lwyx;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    invoke-virtual {v2, p0}, Loiv;->d(Ljava/util/List;)V

    .line 239
    .line 240
    .line 241
    :cond_0
    check-cast v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 242
    .line 243
    iget-boolean p0, v0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 244
    .line 245
    if-eqz p0, :cond_2

    .line 246
    .line 247
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->A()V

    .line 248
    .line 249
    .line 250
    goto :goto_0

    .line 251
    :pswitch_6
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->a:Lxhg;

    .line 252
    .line 253
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 254
    .line 255
    .line 256
    move-result-object v0

    .line 257
    const/16 v5, 0x130

    .line 258
    .line 259
    const-string v6, "LatinSymbolsKeyboard.java"

    .line 260
    .line 261
    const-string v2, "Failed to fetch recent emojis"

    .line 262
    .line 263
    const-string v3, "com/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard"

    .line 264
    .line 265
    const-string v4, "maybeShowRecentEmojis"

    .line 266
    .line 267
    move-object v1, p1

    .line 268
    invoke-static/range {v0 .. v6}, Ldkc;->h(Lxhu;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;)V

    .line 269
    .line 270
    .line 271
    iget-object p1, p0, Lezn;->b:Ljava/lang/Object;

    .line 272
    .line 273
    move-object v0, p1

    .line 274
    check-cast v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;

    .line 275
    .line 276
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->c:Loiv;

    .line 277
    .line 278
    if-eqz v1, :cond_1

    .line 279
    .line 280
    iget p0, p0, Lezn;->a:I

    .line 281
    .line 282
    sget-object v2, Lxed;->a:Lwyx;

    .line 283
    .line 284
    invoke-virtual {v0, v2, p0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->s(Lwyx;I)Lwyx;

    .line 285
    .line 286
    .line 287
    move-result-object p0

    .line 288
    invoke-virtual {v1, p0}, Loiv;->d(Ljava/util/List;)V

    .line 289
    .line 290
    .line 291
    :cond_1
    check-cast p1, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;

    .line 292
    .line 293
    iget-boolean p0, p1, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->F:Z

    .line 294
    .line 295
    if-eqz p0, :cond_2

    .line 296
    .line 297
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/latin/keyboard/LatinSymbolsKeyboard;->A()V

    .line 298
    .line 299
    .line 300
    :cond_2
    :goto_0
    return-void

    .line 301
    :pswitch_data_0
    .packed-switch 0x0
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
    iget v0, p0, Lezn;->$cid:I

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
    :goto_0
    return-object p0

    .line 46
    nop

    .line 47
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
