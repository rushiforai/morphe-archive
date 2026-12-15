.class public final synthetic Lcsk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lcsk;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget p0, p0, Lcsk;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x0

    .line 5
    const-string v2, "$this$require"

    .line 6
    .line 7
    const-string v3, "$this$item"

    .line 8
    .line 9
    const-string v4, "it"

    .line 10
    .line 11
    const/4 v5, 0x1

    .line 12
    packed-switch p0, :pswitch_data_0

    .line 13
    .line 14
    .line 15
    check-cast p1, Lexx;

    .line 16
    .line 17
    if-nez p1, :cond_e

    .line 18
    .line 19
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    goto/16 :goto_0

    .line 23
    .line 24
    :pswitch_0
    check-cast p1, Lexx;

    .line 25
    .line 26
    if-nez p1, :cond_0

    .line 27
    .line 28
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    :cond_0
    iput-boolean v5, p1, Lexx;->c:Z

    .line 32
    .line 33
    const p0, 0x7f1702e7

    .line 34
    .line 35
    .line 36
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 37
    .line 38
    .line 39
    sget-object v0, Lactx;->a:Lactx;

    .line 40
    .line 41
    return-object v0

    .line 42
    :pswitch_1
    check-cast p1, Lexx;

    .line 43
    .line 44
    if-nez p1, :cond_1

    .line 45
    .line 46
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    :cond_1
    const p0, 0x7f17009d

    .line 50
    .line 51
    .line 52
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 53
    .line 54
    .line 55
    sget-object v0, Lactx;->a:Lactx;

    .line 56
    .line 57
    return-object v0

    .line 58
    :pswitch_2
    check-cast p1, Lexx;

    .line 59
    .line 60
    if-nez p1, :cond_2

    .line 61
    .line 62
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    :cond_2
    const p0, 0x7f1702c0

    .line 66
    .line 67
    .line 68
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 69
    .line 70
    .line 71
    sget-object v0, Lactx;->a:Lactx;

    .line 72
    .line 73
    return-object v0

    .line 74
    :pswitch_3
    check-cast p1, Lexx;

    .line 75
    .line 76
    if-nez p1, :cond_3

    .line 77
    .line 78
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    :cond_3
    const p0, 0x7f170218

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 85
    .line 86
    .line 87
    sget-object v0, Lactx;->a:Lactx;

    .line 88
    .line 89
    return-object v0

    .line 90
    :pswitch_4
    check-cast p1, Lexx;

    .line 91
    .line 92
    if-nez p1, :cond_4

    .line 93
    .line 94
    invoke-static {v3}, Lacyo;->i(Ljava/lang/String;)V

    .line 95
    .line 96
    .line 97
    :cond_4
    const p0, 0x7f17014b

    .line 98
    .line 99
    .line 100
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 101
    .line 102
    .line 103
    sget-object v0, Lactx;->a:Lactx;

    .line 104
    .line 105
    return-object v0

    .line 106
    :pswitch_5
    check-cast p1, Ldmx;

    .line 107
    .line 108
    sget-object p0, Ldmy;->a:[Laczx;

    .line 109
    .line 110
    sget-object v0, Lactx;->a:Lactx;

    .line 111
    .line 112
    return-object v0

    .line 113
    :pswitch_6
    check-cast p1, Landroid/service/personalcontext/hint/ContextHint;

    .line 114
    .line 115
    invoke-static {p1}, Lfhf;->ae(Landroid/service/personalcontext/hint/ContextHint;)Ldop;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    if-eqz p0, :cond_f

    .line 120
    .line 121
    iget-object p0, p0, Ldop;->a:Ldoq;

    .line 122
    .line 123
    iget-object v0, p0, Ldoq;->D:Ljava/lang/String;

    .line 124
    .line 125
    return-object v0

    .line 126
    :pswitch_7
    check-cast p1, Landroid/service/personalcontext/hint/ContextHint;

    .line 127
    .line 128
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    invoke-static {p1}, Lfhf;->ae(Landroid/service/personalcontext/hint/ContextHint;)Ldop;

    .line 132
    .line 133
    .line 134
    move-result-object p0

    .line 135
    if-eqz p0, :cond_f

    .line 136
    .line 137
    iget-object p0, p0, Ldop;->a:Ldoq;

    .line 138
    .line 139
    iget-object v0, p0, Ldoq;->D:Ljava/lang/String;

    .line 140
    .line 141
    return-object v0

    .line 142
    :pswitch_8
    invoke-static {p1}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    invoke-static {p0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 147
    .line 148
    .line 149
    sget-object v0, Lactx;->a:Lactx;

    .line 150
    .line 151
    return-object v0

    .line 152
    :pswitch_9
    check-cast p1, Ldmg;

    .line 153
    .line 154
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    sget-object v0, Lactx;->a:Lactx;

    .line 158
    .line 159
    return-object v0

    .line 160
    :pswitch_a
    check-cast p1, Landroid/service/personalcontext/hint/ContextHint;

    .line 161
    .line 162
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    invoke-static {p1}, Lfhf;->ae(Landroid/service/personalcontext/hint/ContextHint;)Ldop;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    if-eqz p0, :cond_f

    .line 170
    .line 171
    iget-object p0, p0, Ldop;->a:Ldoq;

    .line 172
    .line 173
    iget-object v0, p0, Ldoq;->D:Ljava/lang/String;

    .line 174
    .line 175
    return-object v0

    .line 176
    :pswitch_b
    check-cast p1, Lczo;

    .line 177
    .line 178
    invoke-static {p1, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    invoke-virtual {p0}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    const-string p0, "getSimpleName(...)"

    .line 190
    .line 191
    invoke-static {v0, p0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    return-object v0

    .line 195
    :pswitch_c
    check-cast p1, Ldbg;

    .line 196
    .line 197
    const-string p0, "spec"

    .line 198
    .line 199
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 200
    .line 201
    .line 202
    invoke-virtual {p1}, Ldbg;->e()Z

    .line 203
    .line 204
    .line 205
    move-result p0

    .line 206
    if-eq v5, p0, :cond_5

    .line 207
    .line 208
    const-string v0, "OneTime"

    .line 209
    .line 210
    return-object v0

    .line 211
    :cond_5
    const-string v0, "Periodic"

    .line 212
    .line 213
    return-object v0

    .line 214
    :pswitch_d
    check-cast p1, Landroidx/window/sidecar/SidecarDisplayFeature;

    .line 215
    .line 216
    sget p0, Lcup;->a:I

    .line 217
    .line 218
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 219
    .line 220
    .line 221
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getRect()Landroid/graphics/Rect;

    .line 222
    .line 223
    .line 224
    move-result-object p0

    .line 225
    iget p0, p0, Landroid/graphics/Rect;->left:I

    .line 226
    .line 227
    if-eqz p0, :cond_6

    .line 228
    .line 229
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getRect()Landroid/graphics/Rect;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    iget p0, p0, Landroid/graphics/Rect;->top:I

    .line 234
    .line 235
    if-nez p0, :cond_7

    .line 236
    .line 237
    :cond_6
    move v1, v5

    .line 238
    :cond_7
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 239
    .line 240
    .line 241
    move-result-object v0

    .line 242
    return-object v0

    .line 243
    :pswitch_e
    check-cast p1, Landroidx/window/sidecar/SidecarDisplayFeature;

    .line 244
    .line 245
    sget p0, Lcup;->a:I

    .line 246
    .line 247
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getType()I

    .line 251
    .line 252
    .line 253
    move-result p0

    .line 254
    if-ne p0, v5, :cond_8

    .line 255
    .line 256
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getRect()Landroid/graphics/Rect;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 261
    .line 262
    .line 263
    move-result p0

    .line 264
    if-eqz p0, :cond_8

    .line 265
    .line 266
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getRect()Landroid/graphics/Rect;

    .line 267
    .line 268
    .line 269
    move-result-object p0

    .line 270
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 271
    .line 272
    .line 273
    move-result p0

    .line 274
    if-nez p0, :cond_9

    .line 275
    .line 276
    :cond_8
    move v1, v5

    .line 277
    :cond_9
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 278
    .line 279
    .line 280
    move-result-object v0

    .line 281
    goto :goto_1

    .line 282
    :pswitch_f
    check-cast p1, Landroidx/window/sidecar/SidecarDisplayFeature;

    .line 283
    .line 284
    sget p0, Lcup;->a:I

    .line 285
    .line 286
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 287
    .line 288
    .line 289
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getRect()Landroid/graphics/Rect;

    .line 290
    .line 291
    .line 292
    move-result-object p0

    .line 293
    invoke-virtual {p0}, Landroid/graphics/Rect;->width()I

    .line 294
    .line 295
    .line 296
    move-result p0

    .line 297
    if-nez p0, :cond_a

    .line 298
    .line 299
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getRect()Landroid/graphics/Rect;

    .line 300
    .line 301
    .line 302
    move-result-object p0

    .line 303
    invoke-virtual {p0}, Landroid/graphics/Rect;->height()I

    .line 304
    .line 305
    .line 306
    move-result p0

    .line 307
    if-eqz p0, :cond_b

    .line 308
    .line 309
    :cond_a
    move v1, v5

    .line 310
    :cond_b
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 311
    .line 312
    .line 313
    move-result-object v0

    .line 314
    goto :goto_1

    .line 315
    :pswitch_10
    check-cast p1, Landroidx/window/sidecar/SidecarDisplayFeature;

    .line 316
    .line 317
    sget p0, Lcup;->a:I

    .line 318
    .line 319
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 320
    .line 321
    .line 322
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getType()I

    .line 323
    .line 324
    .line 325
    move-result p0

    .line 326
    if-eq p0, v5, :cond_c

    .line 327
    .line 328
    invoke-virtual {p1}, Landroidx/window/sidecar/SidecarDisplayFeature;->getType()I

    .line 329
    .line 330
    .line 331
    move-result p0

    .line 332
    const/4 p1, 0x2

    .line 333
    if-ne p0, p1, :cond_d

    .line 334
    .line 335
    :cond_c
    move v1, v5

    .line 336
    :cond_d
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 337
    .line 338
    .line 339
    move-result-object v0

    .line 340
    goto :goto_1

    .line 341
    :pswitch_11
    move-object v0, p1

    .line 342
    check-cast v0, Lcub;

    .line 343
    .line 344
    sget p0, Lcua;->b:I

    .line 345
    .line 346
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 347
    .line 348
    .line 349
    goto :goto_1

    .line 350
    :pswitch_12
    check-cast p1, Ljava/lang/String;

    .line 351
    .line 352
    sget-object p0, Lcnk;->a:Lcnk;

    .line 353
    .line 354
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 355
    .line 356
    goto :goto_1

    .line 357
    :pswitch_13
    move-object v0, p1

    .line 358
    check-cast v0, Lcsm;

    .line 359
    .line 360
    invoke-static {v0, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    goto :goto_1

    .line 364
    :cond_e
    :goto_0
    const p0, 0x7f170312

    .line 365
    .line 366
    .line 367
    invoke-virtual {p1, p0}, Lexx;->a(I)V

    .line 368
    .line 369
    .line 370
    sget-object v0, Lactx;->a:Lactx;

    .line 371
    .line 372
    :cond_f
    :goto_1
    return-object v0

    .line 373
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
