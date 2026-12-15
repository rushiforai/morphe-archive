.class public final synthetic Lkka;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lkka;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    iget p0, p0, Lkka;->$cid:I

    .line 2
    .line 3
    const/16 v0, 0xd

    .line 4
    .line 5
    const/4 v1, 0x2

    .line 6
    const/4 v2, 0x0

    .line 7
    const/4 v3, 0x0

    .line 8
    const/4 v4, 0x1

    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    check-cast p1, Lnxc;

    .line 13
    .line 14
    invoke-virtual {p1}, Lnxc;->b()Lnst;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    iget-object v2, p0, Lnst;->a:Lozf;

    .line 19
    .line 20
    return-object v2

    .line 21
    :pswitch_0
    check-cast p1, Lnxc;

    .line 22
    .line 23
    invoke-virtual {p1}, Lnxc;->d()Lnst;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    iget-object v2, p0, Lnst;->a:Lozf;

    .line 28
    .line 29
    return-object v2

    .line 30
    :pswitch_1
    check-cast p1, Lnxc;

    .line 31
    .line 32
    invoke-virtual {p1}, Lnxc;->b()Lnst;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    iget-object v2, p0, Lnst;->a:Lozf;

    .line 37
    .line 38
    return-object v2

    .line 39
    :pswitch_2
    new-instance v2, Lnre;

    .line 40
    .line 41
    check-cast p1, Landroid/view/View;

    .line 42
    .line 43
    invoke-direct {v2, p1}, Lnre;-><init>(Landroid/view/View;)V

    .line 44
    .line 45
    .line 46
    return-object v2

    .line 47
    :pswitch_3
    new-instance v2, Lrfb;

    .line 48
    .line 49
    check-cast p1, Landroid/view/View;

    .line 50
    .line 51
    invoke-direct {v2, p1}, Lku;-><init>(Landroid/view/View;)V

    .line 52
    .line 53
    .line 54
    return-object v2

    .line 55
    :pswitch_4
    check-cast p1, Lnxc;

    .line 56
    .line 57
    invoke-virtual {p1}, Lnxc;->a()Lnxb;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-virtual {p0}, Lnxb;->ordinal()I

    .line 62
    .line 63
    .line 64
    move-result p0

    .line 65
    if-eqz p0, :cond_0

    .line 66
    .line 67
    if-eq p0, v1, :cond_0

    .line 68
    .line 69
    const/4 v0, 0x3

    .line 70
    if-eq p0, v0, :cond_0

    .line 71
    .line 72
    new-instance p0, Lwsr;

    .line 73
    .line 74
    const-string p1, "Unsupported type"

    .line 75
    .line 76
    invoke-direct {p0, p1}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    throw p0

    .line 80
    :cond_0
    invoke-virtual {p1}, Lnxc;->a()Lnxb;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    return-object v2

    .line 85
    :pswitch_5
    check-cast p1, Lnxc;

    .line 86
    .line 87
    invoke-virtual {p1}, Lnxc;->a()Lnxb;

    .line 88
    .line 89
    .line 90
    move-result-object p0

    .line 91
    sget-object p1, Lnxb;->d:Lnxb;

    .line 92
    .line 93
    if-ne p0, p1, :cond_1

    .line 94
    .line 95
    const/4 v4, -0x1

    .line 96
    :cond_1
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    return-object v2

    .line 101
    :pswitch_6
    check-cast p1, Lmvd;

    .line 102
    .line 103
    iget-object v2, p1, Lmvd;->b:Ljava/lang/String;

    .line 104
    .line 105
    return-object v2

    .line 106
    :pswitch_7
    check-cast p1, Lmzu;

    .line 107
    .line 108
    iget-object v2, p1, Lmzu;->a:Lmvd;

    .line 109
    .line 110
    return-object v2

    .line 111
    :pswitch_8
    check-cast p1, Lmzu;

    .line 112
    .line 113
    iget-object v2, p1, Lmzu;->a:Lmvd;

    .line 114
    .line 115
    return-object v2

    .line 116
    :pswitch_9
    check-cast p1, Lmvd;

    .line 117
    .line 118
    iget-object v2, p1, Lmvd;->b:Ljava/lang/String;

    .line 119
    .line 120
    return-object v2

    .line 121
    :pswitch_a
    move-object v2, p1

    .line 122
    check-cast v2, Ljava/lang/String;

    .line 123
    .line 124
    sget p0, Lmwr;->b:I

    .line 125
    .line 126
    if-eqz v2, :cond_6

    .line 127
    .line 128
    const-string p0, "access_point_"

    .line 129
    .line 130
    invoke-virtual {v2, p0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 131
    .line 132
    .line 133
    move-result p0

    .line 134
    if-eqz p0, :cond_6

    .line 135
    .line 136
    invoke-virtual {v2, v0}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    return-object v2

    .line 141
    :pswitch_b
    check-cast p1, Lsft;

    .line 142
    .line 143
    sget-object p0, Lmwq;->a:Lxhg;

    .line 144
    .line 145
    if-eqz p1, :cond_6

    .line 146
    .line 147
    invoke-virtual {p1}, Lsft;->f()Lj$/time/Instant;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    return-object v2

    .line 152
    :pswitch_c
    check-cast p1, Lsft;

    .line 153
    .line 154
    sget-object p0, Lmwq;->a:Lxhg;

    .line 155
    .line 156
    if-eqz p1, :cond_2

    .line 157
    .line 158
    invoke-virtual {p1}, Lsft;->b()I

    .line 159
    .line 160
    .line 161
    move-result v3

    .line 162
    :cond_2
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 163
    .line 164
    .line 165
    move-result-object v2

    .line 166
    return-object v2

    .line 167
    :pswitch_d
    check-cast p1, Ljava/lang/Integer;

    .line 168
    .line 169
    sget-object p0, Lmwq;->a:Lxhg;

    .line 170
    .line 171
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 172
    .line 173
    .line 174
    move-result p0

    .line 175
    if-le p0, v0, :cond_3

    .line 176
    .line 177
    move v3, v4

    .line 178
    :cond_3
    if-eqz v3, :cond_4

    .line 179
    .line 180
    sget-object p0, Lmwq;->a:Lxhg;

    .line 181
    .line 182
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    check-cast p0, Lxhd;

    .line 187
    .line 188
    const/16 p1, 0x13b

    .line 189
    .line 190
    const-string v0, "AccessPointsCustomizationHintHandlerModule.java"

    .line 191
    .line 192
    const-string v1, "com/google/android/libraries/inputmethod/accesspoint/hint/AccessPointsCustomizationHintHandlerModule"

    .line 193
    .line 194
    const-string v2, "checkPanelShownTimesToShowCustomizationBanner"

    .line 195
    .line 196
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    check-cast p0, Lxhd;

    .line 201
    .line 202
    const-string p1, "Show customization banner for frequent user"

    .line 203
    .line 204
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    :cond_4
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 208
    .line 209
    .line 210
    move-result-object v2

    .line 211
    return-object v2

    .line 212
    :pswitch_e
    check-cast p1, Lqgr;

    .line 213
    .line 214
    iget-object v2, p1, Lqgr;->e:Ljava/lang/String;

    .line 215
    .line 216
    return-object v2

    .line 217
    :pswitch_f
    check-cast p1, Lmos;

    .line 218
    .line 219
    return-object v2

    .line 220
    :pswitch_10
    check-cast p1, Lmos;

    .line 221
    .line 222
    iget-object v2, p1, Lmos;->b:Laaxu;

    .line 223
    .line 224
    goto :goto_0

    .line 225
    :pswitch_11
    check-cast p1, Lhgd;

    .line 226
    .line 227
    sget-object p0, Lkpa;->a:Lxhg;

    .line 228
    .line 229
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    check-cast p0, Lxhd;

    .line 234
    .line 235
    const/16 v0, 0x37

    .line 236
    .line 237
    const-string v2, "VoiceChipTooltipManager.java"

    .line 238
    .line 239
    const-string v5, "com/google/android/apps/inputmethod/libs/universaldictation/ui/suggestions/VoiceChipTooltipManager"

    .line 240
    .line 241
    const-string v6, "canShowTooltip"

    .line 242
    .line 243
    invoke-interface {p0, v5, v6, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 244
    .line 245
    .line 246
    move-result-object p0

    .line 247
    check-cast p0, Lxhd;

    .line 248
    .line 249
    const-string v0, "canShowTooltip promoInfo: %s"

    .line 250
    .line 251
    invoke-interface {p0, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 252
    .line 253
    .line 254
    iget p0, p1, Lhgd;->b:I

    .line 255
    .line 256
    and-int/2addr p0, v1

    .line 257
    if-nez p0, :cond_5

    .line 258
    .line 259
    iget-object p0, p1, Lhgd;->e:Laaxu;

    .line 260
    .line 261
    invoke-interface {p0}, Laaxu;->size()I

    .line 262
    .line 263
    .line 264
    move-result p0

    .line 265
    int-to-long p0, p0

    .line 266
    sget-object v0, Lovx;->M:Lomh;

    .line 267
    .line 268
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 269
    .line 270
    .line 271
    move-result-object v0

    .line 272
    check-cast v0, Ljava/lang/Long;

    .line 273
    .line 274
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 275
    .line 276
    .line 277
    move-result-wide v0

    .line 278
    cmp-long p0, p0, v0

    .line 279
    .line 280
    if-gez p0, :cond_5

    .line 281
    .line 282
    move v3, v4

    .line 283
    :cond_5
    invoke-static {v3}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 284
    .line 285
    .line 286
    move-result-object v2

    .line 287
    goto :goto_0

    .line 288
    :pswitch_12
    check-cast p1, Lzhy;

    .line 289
    .line 290
    sget-object p0, Lkis;->a:Lxhg;

    .line 291
    .line 292
    sget-object p0, Lzcs;->a:Lzcs;

    .line 293
    .line 294
    invoke-virtual {p0}, Laaxe;->n()Laawz;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    iget-object v0, p1, Lzhy;->b:Laawg;

    .line 299
    .line 300
    invoke-virtual {p0}, Laawz;->O()V

    .line 301
    .line 302
    .line 303
    iget-object v2, p0, Laawz;->b:Laaxe;

    .line 304
    .line 305
    check-cast v2, Lzcs;

    .line 306
    .line 307
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 308
    .line 309
    .line 310
    iget v3, v2, Lzcs;->b:I

    .line 311
    .line 312
    or-int/2addr v3, v4

    .line 313
    iput v3, v2, Lzcs;->b:I

    .line 314
    .line 315
    iput-object v0, v2, Lzcs;->c:Laawg;

    .line 316
    .line 317
    iget-wide v2, p1, Lzhy;->c:J

    .line 318
    .line 319
    invoke-virtual {p0}, Laawz;->O()V

    .line 320
    .line 321
    .line 322
    iget-object p1, p0, Laawz;->b:Laaxe;

    .line 323
    .line 324
    check-cast p1, Lzcs;

    .line 325
    .line 326
    iget v0, p1, Lzcs;->b:I

    .line 327
    .line 328
    or-int/2addr v0, v1

    .line 329
    iput v0, p1, Lzcs;->b:I

    .line 330
    .line 331
    iput-wide v2, p1, Lzcs;->d:J

    .line 332
    .line 333
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 334
    .line 335
    .line 336
    move-result-object p0

    .line 337
    move-object v2, p0

    .line 338
    check-cast v2, Lzcs;

    .line 339
    .line 340
    goto :goto_0

    .line 341
    :pswitch_13
    check-cast p1, Lwyx;

    .line 342
    .line 343
    sget-object p0, Lkkj;->a:Lxhg;

    .line 344
    .line 345
    new-instance p0, Lkkh;

    .line 346
    .line 347
    invoke-direct {p0, p1, v2}, Lkkh;-><init>(Lwyx;Lovw;)V

    .line 348
    .line 349
    .line 350
    move-object v2, p0

    .line 351
    :cond_6
    :goto_0
    return-object v2

    .line 352
    nop

    .line 353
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
