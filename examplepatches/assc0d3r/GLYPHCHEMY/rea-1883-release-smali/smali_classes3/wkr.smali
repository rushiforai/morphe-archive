.class public final synthetic Lwkr;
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
    iput p1, p0, Lwkr;->$cid:I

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
    .locals 3

    .line 1
    iget p0, p0, Lwkr;->$cid:I

    .line 2
    .line 3
    const/high16 v0, 0x42000000    # 32.0f

    .line 4
    .line 5
    const-string v1, "$this$transition"

    .line 6
    .line 7
    const-string v2, "$this$copy"

    .line 8
    .line 9
    packed-switch p0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    check-cast p1, Lwky;

    .line 13
    .line 14
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1}, Lwky;->h()V

    .line 18
    .line 19
    .line 20
    sget-object p0, Lactx;->a:Lactx;

    .line 21
    .line 22
    return-object p0

    .line 23
    :pswitch_0
    check-cast p1, Lwld;

    .line 24
    .line 25
    const-string p0, "$this$layoutConfig"

    .line 26
    .line 27
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    invoke-static {v0}, Lwmc;->e(F)[F

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    iput-object p0, p1, Lwld;->a:[F

    .line 35
    .line 36
    invoke-virtual {p1}, Lwld;->b()V

    .line 37
    .line 38
    .line 39
    const/high16 p0, 0x41a00000    # 20.0f

    .line 40
    .line 41
    iput p0, p1, Lwld;->b:F

    .line 42
    .line 43
    invoke-virtual {p1}, Lwld;->c()V

    .line 44
    .line 45
    .line 46
    sget-object p0, Lactx;->a:Lactx;

    .line 47
    .line 48
    return-object p0

    .line 49
    :pswitch_1
    check-cast p1, Lwlg;

    .line 50
    .line 51
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p1}, Lwlg;->c()V

    .line 55
    .line 56
    .line 57
    sget-object p0, Lactx;->a:Lactx;

    .line 58
    .line 59
    return-object p0

    .line 60
    :pswitch_2
    check-cast p1, Lwkv;

    .line 61
    .line 62
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    const p0, 0x3ecccccd    # 0.4f

    .line 66
    .line 67
    .line 68
    iput p0, p1, Lwkv;->a:F

    .line 69
    .line 70
    sget-object p0, Lactx;->a:Lactx;

    .line 71
    .line 72
    return-object p0

    .line 73
    :pswitch_3
    check-cast p1, Lwli;

    .line 74
    .line 75
    invoke-static {p1}, Lwkm;->c(Lwli;)Lactx;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    return-object p0

    .line 80
    :pswitch_4
    check-cast p1, Lwlf;

    .line 81
    .line 82
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    const/4 p0, 0x0

    .line 86
    iput p0, p1, Lwlf;->a:F

    .line 87
    .line 88
    iput p0, p1, Lwlf;->b:F

    .line 89
    .line 90
    sget-object p0, Lactx;->a:Lactx;

    .line 91
    .line 92
    return-object p0

    .line 93
    :pswitch_5
    check-cast p1, Lwli;

    .line 94
    .line 95
    invoke-static {p1}, Lwkm;->c(Lwli;)Lactx;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    return-object p0

    .line 100
    :pswitch_6
    check-cast p1, Lwkv;

    .line 101
    .line 102
    invoke-static {p1}, Lwkm;->b(Lwkv;)Lactx;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    return-object p0

    .line 107
    :pswitch_7
    check-cast p1, Lwli;

    .line 108
    .line 109
    invoke-static {p1}, Lwkm;->c(Lwli;)Lactx;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    return-object p0

    .line 114
    :pswitch_8
    check-cast p1, Lwkv;

    .line 115
    .line 116
    invoke-static {p1}, Lwkm;->b(Lwkv;)Lactx;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    return-object p0

    .line 121
    :pswitch_9
    check-cast p1, Lwkm;

    .line 122
    .line 123
    invoke-static {p1}, Lwkm;->d(Lwkm;)Lactx;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    return-object p0

    .line 128
    :pswitch_a
    check-cast p1, Lwlf;

    .line 129
    .line 130
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {p1}, Lwlf;->b()V

    .line 134
    .line 135
    .line 136
    sget-object p0, Lactx;->a:Lactx;

    .line 137
    .line 138
    return-object p0

    .line 139
    :pswitch_b
    check-cast p1, Lwky;

    .line 140
    .line 141
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {p1}, Lwky;->e()Lwjy;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    new-instance v0, Lwkr;

    .line 149
    .line 150
    const/16 v1, 0x9

    .line 151
    .line 152
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 153
    .line 154
    .line 155
    invoke-static {p0, v0}, Lswn;->y(Lwjy;Lacxs;)Lwjy;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    iput-object p0, p1, Lwky;->b:Lwjy;

    .line 160
    .line 161
    invoke-virtual {p1}, Lwky;->a()Lwjj;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    new-instance v0, Lwkr;

    .line 166
    .line 167
    const/16 v1, 0xa

    .line 168
    .line 169
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 170
    .line 171
    .line 172
    invoke-static {p0, v0}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    iput-object p0, p1, Lwky;->f:Lwjj;

    .line 177
    .line 178
    invoke-virtual {p1}, Lwky;->b()Lwjl;

    .line 179
    .line 180
    .line 181
    move-result-object p0

    .line 182
    new-instance v0, Lwkr;

    .line 183
    .line 184
    const/16 v1, 0xb

    .line 185
    .line 186
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 187
    .line 188
    .line 189
    invoke-static {p0, v0}, Lswn;->r(Lwjl;Lacxs;)Lwjl;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    iput-object p0, p1, Lwky;->j:Lwjl;

    .line 194
    .line 195
    invoke-virtual {p1}, Lwky;->g()Lwkd;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    new-instance v0, Lwkr;

    .line 200
    .line 201
    const/16 v1, 0xc

    .line 202
    .line 203
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 204
    .line 205
    .line 206
    invoke-static {p0, v0}, Lswn;->E(Lwkd;Lacxs;)Lwkd;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    iput-object p0, p1, Lwky;->e:Lwkd;

    .line 211
    .line 212
    sget-object p0, Lactx;->a:Lactx;

    .line 213
    .line 214
    goto :goto_0

    .line 215
    :pswitch_c
    check-cast p1, Lwkl;

    .line 216
    .line 217
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 218
    .line 219
    .line 220
    sget-object p0, Lactx;->a:Lactx;

    .line 221
    .line 222
    goto :goto_0

    .line 223
    :pswitch_d
    check-cast p1, Lwli;

    .line 224
    .line 225
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    iput v0, p1, Lwli;->a:F

    .line 229
    .line 230
    invoke-virtual {p1}, Lwli;->b()V

    .line 231
    .line 232
    .line 233
    const p0, 0x3f19999a    # 0.6f

    .line 234
    .line 235
    .line 236
    iput p0, p1, Lwli;->c:F

    .line 237
    .line 238
    sget-object p0, Lactx;->a:Lactx;

    .line 239
    .line 240
    goto :goto_0

    .line 241
    :pswitch_e
    check-cast p1, Lwkl;

    .line 242
    .line 243
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 244
    .line 245
    .line 246
    const-wide/16 v0, 0x190

    .line 247
    .line 248
    iput-wide v0, p1, Lwkj;->a:J

    .line 249
    .line 250
    sget-object p0, Lactx;->a:Lactx;

    .line 251
    .line 252
    goto :goto_0

    .line 253
    :pswitch_f
    check-cast p1, Lwkl;

    .line 254
    .line 255
    invoke-static {p1}, Lwkm;->e(Lwkl;)Lactx;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    goto :goto_0

    .line 260
    :pswitch_10
    check-cast p1, Lwky;

    .line 261
    .line 262
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 263
    .line 264
    .line 265
    invoke-virtual {p1}, Lwky;->e()Lwjy;

    .line 266
    .line 267
    .line 268
    move-result-object p0

    .line 269
    new-instance v0, Lwkp;

    .line 270
    .line 271
    const/16 v1, 0x14

    .line 272
    .line 273
    invoke-direct {v0, v1}, Lwkp;-><init>(I)V

    .line 274
    .line 275
    .line 276
    invoke-static {p0, v0}, Lswn;->y(Lwjy;Lacxs;)Lwjy;

    .line 277
    .line 278
    .line 279
    move-result-object p0

    .line 280
    iput-object p0, p1, Lwky;->b:Lwjy;

    .line 281
    .line 282
    invoke-virtual {p1}, Lwky;->a()Lwjj;

    .line 283
    .line 284
    .line 285
    move-result-object p0

    .line 286
    new-instance v0, Lwkr;

    .line 287
    .line 288
    const/4 v1, 0x1

    .line 289
    invoke-direct {v0, v1}, Lwkr;-><init>(I)V

    .line 290
    .line 291
    .line 292
    invoke-static {p0, v0}, Lswn;->q(Lwjj;Lacxs;)Lwjj;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    iput-object p0, p1, Lwky;->f:Lwjj;

    .line 297
    .line 298
    sget-object p0, Lactx;->a:Lactx;

    .line 299
    .line 300
    goto :goto_0

    .line 301
    :pswitch_11
    check-cast p1, Lwkl;

    .line 302
    .line 303
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    const-wide/16 v0, 0xfa0

    .line 307
    .line 308
    iput-wide v0, p1, Lwkj;->b:J

    .line 309
    .line 310
    const-wide/16 v0, 0x4b0

    .line 311
    .line 312
    iput-wide v0, p1, Lwkj;->a:J

    .line 313
    .line 314
    sget-object p0, Lactx;->a:Lactx;

    .line 315
    .line 316
    goto :goto_0

    .line 317
    :pswitch_12
    check-cast p1, Lwkm;

    .line 318
    .line 319
    invoke-static {p1}, Lwkm;->d(Lwkm;)Lactx;

    .line 320
    .line 321
    .line 322
    move-result-object p0

    .line 323
    goto :goto_0

    .line 324
    :pswitch_13
    check-cast p1, Lwky;

    .line 325
    .line 326
    invoke-static {p1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    invoke-virtual {p1}, Lwky;->h()V

    .line 330
    .line 331
    .line 332
    sget-object p0, Lactx;->a:Lactx;

    .line 333
    .line 334
    :goto_0
    return-object p0

    .line 335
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
