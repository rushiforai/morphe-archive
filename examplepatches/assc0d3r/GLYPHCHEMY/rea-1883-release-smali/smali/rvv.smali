.class public final synthetic Lrvv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field public final synthetic a:Lrvz;

.field public final synthetic b:Z

.field public final synthetic c:Z

.field public final synthetic d:I


# direct methods
.method public synthetic constructor <init>(Lrvz;ZZI)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrvv;->a:Lrvz;

    .line 5
    .line 6
    iput-boolean p2, p0, Lrvv;->b:Z

    .line 7
    .line 8
    iput-boolean p3, p0, Lrvv;->c:Z

    .line 9
    .line 10
    iput p4, p0, Lrvv;->d:I

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 11

    .line 1
    iget-object v0, p0, Lrvv;->a:Lrvz;

    .line 2
    .line 3
    iget-object v1, v0, Lrvz;->c:Landroid/content/Context;

    .line 4
    .line 5
    iget-object v2, v0, Lrvz;->d:Landroid/view/Window;

    .line 6
    .line 7
    iget-object v3, v0, Lrvz;->g:Landroid/view/inputmethod/EditorInfo;

    .line 8
    .line 9
    if-eqz v2, :cond_e

    .line 10
    .line 11
    if-eqz v1, :cond_e

    .line 12
    .line 13
    if-eqz v3, :cond_e

    .line 14
    .line 15
    iget v4, p0, Lrvv;->d:I

    .line 16
    .line 17
    iget-boolean v5, p0, Lrvv;->b:Z

    .line 18
    .line 19
    const/16 v6, 0xff

    .line 20
    .line 21
    const/4 v7, 0x1

    .line 22
    const/4 v8, 0x0

    .line 23
    if-eqz v5, :cond_a

    .line 24
    .line 25
    invoke-static {v3}, Lrvz;->b(Landroid/view/inputmethod/EditorInfo;)I

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    new-instance v5, Lrvx;

    .line 30
    .line 31
    invoke-direct {v5}, Lrvx;-><init>()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v5, v8}, Lrvx;->b(I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v5, v8}, Lrvx;->c(Z)V

    .line 38
    .line 39
    .line 40
    const/high16 v9, -0x1000000

    .line 41
    .line 42
    if-eqz v3, :cond_9

    .line 43
    .line 44
    const v10, 0x7f0401c0

    .line 45
    .line 46
    .line 47
    if-eq v3, v7, :cond_6

    .line 48
    .line 49
    iget-boolean p0, p0, Lrvv;->c:Z

    .line 50
    .line 51
    invoke-static {v1, v10}, Lslw;->z(Landroid/content/Context;I)Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    invoke-static {v1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 56
    .line 57
    .line 58
    move-result-object v10

    .line 59
    invoke-static {v10, v4}, Lrvz;->a(Lnin;I)I

    .line 60
    .line 61
    .line 62
    move-result v4

    .line 63
    invoke-static {v4}, Landroid/graphics/Color;->alpha(I)I

    .line 64
    .line 65
    .line 66
    move-result v10

    .line 67
    if-eq v10, v6, :cond_4

    .line 68
    .line 69
    const-string v4, "layout_inflater"

    .line 70
    .line 71
    invoke-virtual {v1, v4}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v1

    .line 75
    instance-of v4, v1, Lnin;

    .line 76
    .line 77
    if-eqz v4, :cond_2

    .line 78
    .line 79
    check-cast v1, Lnin;

    .line 80
    .line 81
    if-eqz p0, :cond_0

    .line 82
    .line 83
    const v4, 0x7f06007d

    .line 84
    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_0
    const v4, 0x7f06007b

    .line 88
    .line 89
    .line 90
    :goto_0
    invoke-static {v1, v4}, Lrvz;->a(Lnin;I)I

    .line 91
    .line 92
    .line 93
    move-result v8

    .line 94
    if-nez v8, :cond_2

    .line 95
    .line 96
    if-eq v7, p0, :cond_1

    .line 97
    .line 98
    const p0, 0x7f06007e

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_1
    const p0, 0x7f06007f

    .line 103
    .line 104
    .line 105
    :goto_1
    invoke-static {v1, p0}, Lrvz;->a(Lnin;I)I

    .line 106
    .line 107
    .line 108
    move-result v8

    .line 109
    :cond_2
    invoke-static {v8}, Landroid/graphics/Color;->alpha(I)I

    .line 110
    .line 111
    .line 112
    move-result p0

    .line 113
    if-ne p0, v6, :cond_3

    .line 114
    .line 115
    invoke-virtual {v5, v8}, Lrvx;->d(I)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v5, v3}, Lrvx;->c(Z)V

    .line 119
    .line 120
    .line 121
    goto :goto_2

    .line 122
    :cond_3
    invoke-virtual {v5, v9}, Lrvx;->d(I)V

    .line 123
    .line 124
    .line 125
    goto :goto_2

    .line 126
    :cond_4
    new-instance v1, Lrvx;

    .line 127
    .line 128
    invoke-direct {v1}, Lrvx;-><init>()V

    .line 129
    .line 130
    .line 131
    invoke-virtual {v1, v8}, Lrvx;->b(I)V

    .line 132
    .line 133
    .line 134
    invoke-virtual {v1, v8}, Lrvx;->c(Z)V

    .line 135
    .line 136
    .line 137
    invoke-virtual {v1, v4}, Lrvx;->d(I)V

    .line 138
    .line 139
    .line 140
    invoke-static {v4}, Lj$/util/OptionalInt;->of(I)Lj$/util/OptionalInt;

    .line 141
    .line 142
    .line 143
    move-result-object v5

    .line 144
    iput-object v5, v1, Lrvx;->a:Lj$/util/OptionalInt;

    .line 145
    .line 146
    invoke-virtual {v1, v3}, Lrvx;->c(Z)V

    .line 147
    .line 148
    .line 149
    if-eqz p0, :cond_5

    .line 150
    .line 151
    invoke-static {v4}, Lj$/util/OptionalInt;->of(I)Lj$/util/OptionalInt;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    iput-object p0, v1, Lrvx;->b:Lj$/util/OptionalInt;

    .line 156
    .line 157
    :cond_5
    invoke-virtual {v1}, Lrvx;->a()Lrvy;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    invoke-virtual {v0, v2, p0}, Lrvz;->g(Landroid/view/Window;Lrvy;)V

    .line 162
    .line 163
    .line 164
    invoke-static {v2, v7}, Lrvz;->h(Landroid/view/Window;Z)V

    .line 165
    .line 166
    .line 167
    return-void

    .line 168
    :cond_6
    invoke-static {v1, v10}, Lslw;->z(Landroid/content/Context;I)Z

    .line 169
    .line 170
    .line 171
    move-result p0

    .line 172
    if-eqz p0, :cond_8

    .line 173
    .line 174
    invoke-static {v1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 175
    .line 176
    .line 177
    move-result-object p0

    .line 178
    const v1, 0x7f060080

    .line 179
    .line 180
    .line 181
    invoke-interface {p0, v1}, Lnin;->c(I)Landroid/content/res/ColorStateList;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    if-eqz p0, :cond_7

    .line 186
    .line 187
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 188
    .line 189
    .line 190
    move-result p0

    .line 191
    if-eqz p0, :cond_8

    .line 192
    .line 193
    :cond_7
    const/4 p0, -0x1

    .line 194
    invoke-virtual {v5, p0}, Lrvx;->d(I)V

    .line 195
    .line 196
    .line 197
    const p0, -0x1f1f20

    .line 198
    .line 199
    .line 200
    invoke-virtual {v5, p0}, Lrvx;->b(I)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {v5, v7}, Lrvx;->c(Z)V

    .line 204
    .line 205
    .line 206
    goto :goto_2

    .line 207
    :cond_8
    invoke-virtual {v5, v9}, Lrvx;->d(I)V

    .line 208
    .line 209
    .line 210
    goto :goto_2

    .line 211
    :cond_9
    invoke-virtual {v5, v9}, Lrvx;->d(I)V

    .line 212
    .line 213
    .line 214
    :goto_2
    invoke-virtual {v5}, Lrvx;->a()Lrvy;

    .line 215
    .line 216
    .line 217
    move-result-object p0

    .line 218
    invoke-virtual {v0, v2, p0}, Lrvz;->g(Landroid/view/Window;Lrvy;)V

    .line 219
    .line 220
    .line 221
    invoke-static {v2, v7}, Lrvz;->h(Landroid/view/Window;Z)V

    .line 222
    .line 223
    .line 224
    goto :goto_4

    .line 225
    :cond_a
    invoke-static {v3}, Lrvz;->b(Landroid/view/inputmethod/EditorInfo;)I

    .line 226
    .line 227
    .line 228
    move-result p0

    .line 229
    invoke-static {}, Lj$/util/OptionalInt;->empty()Lj$/util/OptionalInt;

    .line 230
    .line 231
    .line 232
    move-result-object v3

    .line 233
    const/4 v5, 0x2

    .line 234
    if-ne p0, v5, :cond_b

    .line 235
    .line 236
    invoke-static {v1}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 237
    .line 238
    .line 239
    move-result-object p0

    .line 240
    invoke-static {p0, v4}, Lrvz;->a(Lnin;I)I

    .line 241
    .line 242
    .line 243
    move-result p0

    .line 244
    invoke-static {p0}, Landroid/graphics/Color;->alpha(I)I

    .line 245
    .line 246
    .line 247
    move-result v1

    .line 248
    if-ne v1, v6, :cond_b

    .line 249
    .line 250
    invoke-static {p0}, Lj$/util/OptionalInt;->of(I)Lj$/util/OptionalInt;

    .line 251
    .line 252
    .line 253
    move-result-object v3

    .line 254
    :cond_b
    sget-object p0, Lrvz;->a:Lomh;

    .line 255
    .line 256
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    check-cast p0, Ljava/lang/Boolean;

    .line 261
    .line 262
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 263
    .line 264
    .line 265
    move-result p0

    .line 266
    if-eqz p0, :cond_d

    .line 267
    .line 268
    new-instance p0, Lrvx;

    .line 269
    .line 270
    invoke-direct {p0}, Lrvx;-><init>()V

    .line 271
    .line 272
    .line 273
    invoke-virtual {p0, v8}, Lrvx;->b(I)V

    .line 274
    .line 275
    .line 276
    invoke-virtual {p0, v8}, Lrvx;->c(Z)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {p0, v8}, Lrvx;->d(I)V

    .line 280
    .line 281
    .line 282
    if-eqz v3, :cond_c

    .line 283
    .line 284
    iput-object v3, p0, Lrvx;->a:Lj$/util/OptionalInt;

    .line 285
    .line 286
    invoke-virtual {p0}, Lrvx;->a()Lrvy;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    invoke-virtual {v0, v2, p0}, Lrvz;->g(Landroid/view/Window;Lrvy;)V

    .line 291
    .line 292
    .line 293
    goto :goto_3

    .line 294
    :cond_c
    new-instance p0, Ljava/lang/NullPointerException;

    .line 295
    .line 296
    const-string v0, "Null bottomFrameColor"

    .line 297
    .line 298
    invoke-direct {p0, v0}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    throw p0

    .line 302
    :cond_d
    invoke-static {v2, v8}, Lrvz;->i(Landroid/view/Window;Z)V

    .line 303
    .line 304
    .line 305
    iget-object p0, v0, Lrvz;->h:Lrvw;

    .line 306
    .line 307
    invoke-interface {p0, v8}, Lrvw;->H(Z)V

    .line 308
    .line 309
    .line 310
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 311
    .line 312
    .line 313
    new-instance v0, Lrvu;

    .line 314
    .line 315
    invoke-direct {v0, p0, v7}, Lrvu;-><init>(Lrvw;I)V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v3, v0}, Lj$/util/OptionalInt;->ifPresent(Ljava/util/function/IntConsumer;)V

    .line 319
    .line 320
    .line 321
    invoke-interface {p0, v8}, Lrvw;->z(I)V

    .line 322
    .line 323
    .line 324
    :goto_3
    invoke-static {v2, v8}, Lrvz;->h(Landroid/view/Window;Z)V

    .line 325
    .line 326
    .line 327
    :cond_e
    :goto_4
    return-void
.end method
