.class public final synthetic Liqn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/BiConsumer;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Liqn;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liqn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 6

    .line 1
    iget v0, p0, Liqn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    packed-switch v0, :pswitch_data_0

    .line 5
    .line 6
    .line 7
    instance-of v0, p2, Lqzf;

    .line 8
    .line 9
    check-cast p1, Ljava/lang/String;

    .line 10
    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p2, Lqzf;

    .line 16
    .line 17
    new-instance v0, Lqiz;

    .line 18
    .line 19
    const/4 v1, 0x5

    .line 20
    invoke-direct {v0, p0, p1, v1}, Lqiz;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    invoke-interface {p2, v0}, Lqzf;->c(Ljava/lang/Runnable;)V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :pswitch_0
    check-cast p1, Ljava/lang/Class;

    .line 28
    .line 29
    check-cast p2, Lxad;

    .line 30
    .line 31
    invoke-virtual {p2}, Lxad;->g()Lxaf;

    .line 32
    .line 33
    .line 34
    move-result-object p2

    .line 35
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 36
    .line 37
    check-cast p0, Lwza;

    .line 38
    .line 39
    invoke-virtual {p0, p1, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :pswitch_1
    check-cast p1, Ljava/lang/Class;

    .line 44
    .line 45
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast p0, Lpkt;

    .line 48
    .line 49
    invoke-virtual {p0, p2}, Lpkt;->c(Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    return-void

    .line 53
    :pswitch_2
    check-cast p1, Ljava/lang/Class;

    .line 54
    .line 55
    check-cast p2, Ljava/lang/Boolean;

    .line 56
    .line 57
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 58
    .line 59
    check-cast p0, Lpkt;

    .line 60
    .line 61
    invoke-virtual {p0, v1}, Lpkt;->c(Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    return-void

    .line 65
    :pswitch_3
    check-cast p1, Ljava/lang/Class;

    .line 66
    .line 67
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 68
    .line 69
    check-cast p0, Lpkt;

    .line 70
    .line 71
    invoke-virtual {p0, p2}, Lpkt;->c(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :pswitch_4
    check-cast p1, Ljava/util/concurrent/Executor;

    .line 76
    .line 77
    check-cast p2, Ljava/util/ArrayList;

    .line 78
    .line 79
    new-instance v0, Lmgh;

    .line 80
    .line 81
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 82
    .line 83
    const/16 v1, 0xb

    .line 84
    .line 85
    invoke-direct {v0, p0, p2, v1}, Lmgh;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 86
    .line 87
    .line 88
    invoke-interface {p1, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 89
    .line 90
    .line 91
    return-void

    .line 92
    :pswitch_5
    move-object v2, p1

    .line 93
    check-cast v2, Ljava/lang/Class;

    .line 94
    .line 95
    check-cast p2, Ljava/lang/Boolean;

    .line 96
    .line 97
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    iget-object v1, p0, Liqn;->a:Ljava/lang/Object;

    .line 102
    .line 103
    invoke-static {}, La;->ak()Z

    .line 104
    .line 105
    .line 106
    move-result p0

    .line 107
    if-eqz p0, :cond_0

    .line 108
    .line 109
    check-cast v1, Lokc;

    .line 110
    .line 111
    invoke-virtual {v1, v2, v3}, Lokc;->m(Ljava/lang/Class;Z)V

    .line 112
    .line 113
    .line 114
    return-void

    .line 115
    :cond_0
    sget-object p0, Lnqi;->a:Lnqi;

    .line 116
    .line 117
    new-instance v0, Lfjf;

    .line 118
    .line 119
    const/16 v4, 0x9

    .line 120
    .line 121
    const/4 v5, 0x0

    .line 122
    invoke-direct/range {v0 .. v5}, Lfjf;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI[B)V

    .line 123
    .line 124
    .line 125
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 126
    .line 127
    .line 128
    return-void

    .line 129
    :pswitch_6
    move-object v2, p1

    .line 130
    check-cast v2, Ljava/lang/Class;

    .line 131
    .line 132
    move-object v3, p2

    .line 133
    check-cast v3, Lokk;

    .line 134
    .line 135
    iget-object v1, p0, Liqn;->a:Ljava/lang/Object;

    .line 136
    .line 137
    invoke-static {}, La;->ak()Z

    .line 138
    .line 139
    .line 140
    move-result p0

    .line 141
    if-eqz p0, :cond_1

    .line 142
    .line 143
    check-cast v1, Lokc;

    .line 144
    .line 145
    invoke-virtual {v1, v2, v3}, Lokc;->l(Ljava/lang/Class;Lokk;)V

    .line 146
    .line 147
    .line 148
    return-void

    .line 149
    :cond_1
    sget-object p0, Lnqi;->a:Lnqi;

    .line 150
    .line 151
    new-instance v0, Lnwf;

    .line 152
    .line 153
    const/4 v4, 0x3

    .line 154
    const/4 v5, 0x0

    .line 155
    invoke-direct/range {v0 .. v5}, Lnwf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 156
    .line 157
    .line 158
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 159
    .line 160
    .line 161
    return-void

    .line 162
    :pswitch_7
    check-cast p1, Ljava/lang/Class;

    .line 163
    .line 164
    check-cast p2, Ljava/lang/Boolean;

    .line 165
    .line 166
    invoke-virtual {p2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 167
    .line 168
    .line 169
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 170
    .line 171
    check-cast p0, Lntd;

    .line 172
    .line 173
    iput-object v1, p0, Lntd;->a:Lnth;

    .line 174
    .line 175
    iget-object p0, p0, Lntd;->b:Lqkx;

    .line 176
    .line 177
    invoke-virtual {p0}, Lqkx;->c()V

    .line 178
    .line 179
    .line 180
    goto :goto_0

    .line 181
    :pswitch_8
    check-cast p1, Ljava/lang/Class;

    .line 182
    .line 183
    check-cast p2, Ljava/lang/Boolean;

    .line 184
    .line 185
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lirj;

    .line 188
    .line 189
    iget-object p1, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 190
    .line 191
    if-eqz p1, :cond_3

    .line 192
    .line 193
    iget-object p2, p0, Lirj;->i:Liqr;

    .line 194
    .line 195
    if-eqz p2, :cond_3

    .line 196
    .line 197
    invoke-virtual {p0, p1}, Lirj;->a(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;)V

    .line 198
    .line 199
    .line 200
    iget-object p0, p0, Lirj;->l:Lqkr;

    .line 201
    .line 202
    sget-object p1, Lnqi;->a:Lnqi;

    .line 203
    .line 204
    invoke-virtual {p0, p1}, Lqkr;->d(Ljava/util/concurrent/Executor;)V

    .line 205
    .line 206
    .line 207
    goto :goto_0

    .line 208
    :pswitch_9
    check-cast p1, Ljava/lang/Class;

    .line 209
    .line 210
    check-cast p2, Lhwe;

    .line 211
    .line 212
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 213
    .line 214
    check-cast p0, Lirj;

    .line 215
    .line 216
    iget-object p1, p0, Lirj;->h:Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;

    .line 217
    .line 218
    if-eqz p1, :cond_3

    .line 219
    .line 220
    invoke-virtual {p0, p1, p2}, Lirj;->c(Lcom/google/android/apps/inputmethod/libs/nga/impl/input/NgaInputManager;Lhwf;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {p0}, Lirj;->j()V

    .line 224
    .line 225
    .line 226
    goto :goto_0

    .line 227
    :pswitch_a
    check-cast p1, Ljava/lang/Class;

    .line 228
    .line 229
    check-cast p2, Lqkk;

    .line 230
    .line 231
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 232
    .line 233
    check-cast p0, Lgal;

    .line 234
    .line 235
    invoke-virtual {p0, p2}, Lgal;->a(Lqkk;)V

    .line 236
    .line 237
    .line 238
    goto :goto_0

    .line 239
    :pswitch_b
    check-cast p1, Ljava/lang/String;

    .line 240
    .line 241
    check-cast p2, Lkxh;

    .line 242
    .line 243
    invoke-static {p2}, Liqo;->a(Lkxh;)Lkxh;

    .line 244
    .line 245
    .line 246
    move-result-object p2

    .line 247
    invoke-static {p1}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    if-nez v0, :cond_2

    .line 252
    .line 253
    new-instance v0, Lsku;

    .line 254
    .line 255
    invoke-direct {v0}, Lsku;-><init>()V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v0, p1}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 259
    .line 260
    .line 261
    move-result-object v0

    .line 262
    :cond_2
    iget-object p0, p0, Liqn;->a:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p0, Lwza;

    .line 265
    .line 266
    invoke-virtual {p0, v0, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 267
    .line 268
    .line 269
    sget-object p0, Liqo;->a:Lxhg;

    .line 270
    .line 271
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 272
    .line 273
    .line 274
    move-result-object p0

    .line 275
    check-cast p0, Lxhd;

    .line 276
    .line 277
    const/16 v0, 0x17c

    .line 278
    .line 279
    const-string v1, "NgaStateManager.java"

    .line 280
    .line 281
    const-string v2, "com/google/android/apps/inputmethod/libs/nga/impl/NgaStateManager"

    .line 282
    .line 283
    const-string v3, "buildConfigEligibilityPerLanguageTag"

    .line 284
    .line 285
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    check-cast p0, Lxhd;

    .line 290
    .line 291
    invoke-virtual {p2}, Lkxh;->a()I

    .line 292
    .line 293
    .line 294
    move-result p2

    .line 295
    const-string v0, "AssistantDictationEligibility(config, %s) = %s [SDG]"

    .line 296
    .line 297
    invoke-interface {p0, v0, p1, p2}, Lxhd;->G(Ljava/lang/String;Ljava/lang/Object;I)V

    .line 298
    .line 299
    .line 300
    :cond_3
    :goto_0
    return-void

    .line 301
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final synthetic andThen(Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;
    .locals 1

    .line 1
    iget v0, p0, Liqn;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_0

    .line 51
    :pswitch_8
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    goto :goto_0

    .line 56
    :pswitch_9
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_0

    .line 61
    :pswitch_a
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    goto :goto_0

    .line 66
    :pswitch_b
    invoke-static {p0, p1}, Lj$/util/function/BiConsumer$-CC;->$default$andThen(Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)Ljava/util/function/BiConsumer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    :goto_0
    return-object p0

    .line 71
    :pswitch_data_0
    .packed-switch 0x0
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
