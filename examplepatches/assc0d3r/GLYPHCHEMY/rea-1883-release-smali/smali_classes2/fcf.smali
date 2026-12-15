.class public final Lfcf;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;


# instance fields
.field private a:Lphm;

.field private b:Lqpd;

.field private c:Lqpd;

.field private d:Lnbj;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public static d(Landroidx/preference/Preference;Lnbl;)V
    .locals 4

    .line 1
    iget-object v0, p1, Lnbl;->b:Lnbk;

    .line 2
    .line 3
    sget-object v1, Lnbk;->a:Lnbk;

    .line 4
    .line 5
    const v2, 0x7f0803fa

    .line 6
    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    invoke-static {v3}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, v3}, Landroidx/preference/Preference;->V(Ljava/lang/CharSequence;)V

    .line 18
    .line 19
    .line 20
    const v0, 0x7f140bcd

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0, v0}, Landroidx/preference/Preference;->S(I)V

    .line 24
    .line 25
    .line 26
    iget-object p1, p1, Lnbl;->c:Landroid/graphics/drawable/Drawable;

    .line 27
    .line 28
    invoke-virtual {p0, v2}, Landroidx/preference/Preference;->M(I)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    const p1, 0x7f140c9e

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0, p1}, Landroidx/preference/Preference;->U(I)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0, v3}, Landroidx/preference/Preference;->n(Ljava/lang/CharSequence;)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0, v2}, Landroidx/preference/Preference;->M(I)V

    .line 42
    .line 43
    .line 44
    :goto_0
    return-void
.end method

.method public static e(Lrfs;)V
    .locals 2

    .line 1
    sget-object v0, Lrjk;->a:Lqpc;

    .line 2
    .line 3
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const v1, 0x7f140a70

    .line 8
    .line 9
    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    sget-object v0, Lmsb;->g:Lomh;

    .line 13
    .line 14
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    check-cast v0, Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-nez v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0, v1}, Lrfs;->g(I)V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    invoke-virtual {p0, v1}, Lrfs;->j(I)V

    .line 31
    .line 32
    .line 33
    :goto_0
    return-void
.end method


# virtual methods
.method public final a(Lrfs;)V
    .locals 3

    .line 1
    iget-object p1, p0, Lfcf;->a:Lphm;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    invoke-virtual {p1}, Lphm;->f()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfcf;->a:Lphm;

    .line 10
    .line 11
    :cond_0
    iget-object p1, p0, Lfcf;->b:Lqpd;

    .line 12
    .line 13
    if-eqz p1, :cond_1

    .line 14
    .line 15
    invoke-virtual {p1}, Lqpd;->g()V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lfcf;->b:Lqpd;

    .line 19
    .line 20
    :cond_1
    iget-object p1, p0, Lfcf;->c:Lqpd;

    .line 21
    .line 22
    if-eqz p1, :cond_2

    .line 23
    .line 24
    invoke-virtual {p1}, Lqpd;->g()V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lfcf;->c:Lqpd;

    .line 28
    .line 29
    :cond_2
    iget-object p1, p0, Lfcf;->d:Lnbj;

    .line 30
    .line 31
    if-eqz p1, :cond_3

    .line 32
    .line 33
    const-class v1, Lnbl;

    .line 34
    .line 35
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    invoke-virtual {v2, p1, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lfcf;->d:Lnbj;

    .line 43
    .line 44
    :cond_3
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 5

    .line 1
    const v0, 0x7f140a6d

    .line 2
    .line 3
    .line 4
    invoke-virtual {p2, v0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-static {}, La;->ak()Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-eqz v1, :cond_0

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance v1, Lfce;

    .line 17
    .line 18
    invoke-direct {v1, p0, v0, p1}, Lfce;-><init>(Lfcf;Landroidx/preference/Preference;Landroid/content/Context;)V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Lfcf;->a:Lphm;

    .line 22
    .line 23
    sget-object v0, Lyav;->a:Lyav;

    .line 24
    .line 25
    invoke-virtual {v1, v0}, Lphm;->e(Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    invoke-static {p1}, Lmrb;->s(Landroid/content/Context;)Z

    .line 29
    .line 30
    .line 31
    move-result p1

    .line 32
    if-eqz p1, :cond_1

    .line 33
    .line 34
    const p1, 0x7f140a6a

    .line 35
    .line 36
    .line 37
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 38
    .line 39
    .line 40
    :cond_1
    const p1, 0x7f140a73

    .line 41
    .line 42
    .line 43
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    if-eqz v0, :cond_3

    .line 48
    .line 49
    invoke-static {}, Losa;->a()Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_2

    .line 54
    .line 55
    invoke-static {}, Lqht;->b()Lqhw;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    sget-object v0, Lrec;->a:Lrec;

    .line 60
    .line 61
    const/4 v1, 0x1

    .line 62
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    const/4 v3, 0x2

    .line 67
    new-array v3, v3, [Ljava/lang/Object;

    .line 68
    .line 69
    const/4 v4, 0x0

    .line 70
    aput-object v2, v3, v4

    .line 71
    .line 72
    new-instance v2, Lreb;

    .line 73
    .line 74
    invoke-direct {v2}, Lreb;-><init>()V

    .line 75
    .line 76
    .line 77
    aput-object v2, v3, v1

    .line 78
    .line 79
    invoke-interface {p1, v0, v3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_2
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 84
    .line 85
    .line 86
    :cond_3
    :goto_0
    const p1, 0x7f140a74

    .line 87
    .line 88
    .line 89
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    if-eqz v0, :cond_5

    .line 94
    .line 95
    sget-object v1, Ljxp;->a:Lomh;

    .line 96
    .line 97
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v1

    .line 101
    check-cast v1, Ljava/lang/Boolean;

    .line 102
    .line 103
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 104
    .line 105
    .line 106
    move-result v1

    .line 107
    if-eqz v1, :cond_4

    .line 108
    .line 109
    new-instance p1, Lfcd;

    .line 110
    .line 111
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 112
    .line 113
    .line 114
    iput-object p1, v0, Landroidx/preference/Preference;->o:Lcgj;

    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_4
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 118
    .line 119
    .line 120
    :cond_5
    :goto_1
    const p1, 0x7f140a78

    .line 121
    .line 122
    .line 123
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 124
    .line 125
    .line 126
    move-result-object v0

    .line 127
    if-eqz v0, :cond_7

    .line 128
    .line 129
    sget-object v0, Lfou;->a:Lomh;

    .line 130
    .line 131
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    check-cast v0, Ljava/lang/Boolean;

    .line 136
    .line 137
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 138
    .line 139
    .line 140
    move-result v0

    .line 141
    if-eqz v0, :cond_6

    .line 142
    .line 143
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 144
    .line 145
    const/16 v1, 0x1f

    .line 146
    .line 147
    if-ge v0, v1, :cond_7

    .line 148
    .line 149
    :cond_6
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 150
    .line 151
    .line 152
    :cond_7
    const p1, 0x7f140a62

    .line 153
    .line 154
    .line 155
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 156
    .line 157
    .line 158
    move-result-object v0

    .line 159
    if-eqz v0, :cond_a

    .line 160
    .line 161
    sget-object v1, Lnbm;->a:Lomh;

    .line 162
    .line 163
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    check-cast v1, Ljava/lang/Boolean;

    .line 168
    .line 169
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 170
    .line 171
    .line 172
    move-result v1

    .line 173
    if-nez v1, :cond_8

    .line 174
    .line 175
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 176
    .line 177
    .line 178
    goto :goto_2

    .line 179
    :cond_8
    sget-object p1, Lnbl;->a:Lnbl;

    .line 180
    .line 181
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 182
    .line 183
    .line 184
    move-result-object p1

    .line 185
    const-class v1, Lnbl;

    .line 186
    .line 187
    invoke-virtual {p1, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    check-cast p1, Lnbl;

    .line 192
    .line 193
    if-nez p1, :cond_9

    .line 194
    .line 195
    sget-object p1, Lnbl;->a:Lnbl;

    .line 196
    .line 197
    :cond_9
    invoke-static {v0, p1}, Lfcf;->d(Landroidx/preference/Preference;Lnbl;)V

    .line 198
    .line 199
    .line 200
    invoke-static {}, La;->ak()Z

    .line 201
    .line 202
    .line 203
    move-result p1

    .line 204
    if-eqz p1, :cond_a

    .line 205
    .line 206
    new-instance p1, Lnbj;

    .line 207
    .line 208
    invoke-direct {p1, p0, v0}, Lnbj;-><init>(Lfcf;Landroidx/preference/Preference;)V

    .line 209
    .line 210
    .line 211
    iput-object p1, p0, Lfcf;->d:Lnbj;

    .line 212
    .line 213
    sget-object v0, Lyav;->a:Lyav;

    .line 214
    .line 215
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 216
    .line 217
    .line 218
    move-result-object v2

    .line 219
    invoke-virtual {v2, p1, v1, v0}, Lqpm;->e(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)V

    .line 220
    .line 221
    .line 222
    :cond_a
    :goto_2
    const p1, 0x7f140a75

    .line 223
    .line 224
    .line 225
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    if-eqz v0, :cond_d

    .line 230
    .line 231
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 232
    .line 233
    const/16 v1, 0x22

    .line 234
    .line 235
    if-ge v0, v1, :cond_b

    .line 236
    .line 237
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 238
    .line 239
    .line 240
    goto :goto_3

    .line 241
    :cond_b
    invoke-static {}, Lrjw;->a()Z

    .line 242
    .line 243
    .line 244
    move-result v0

    .line 245
    if-nez v0, :cond_c

    .line 246
    .line 247
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 248
    .line 249
    .line 250
    :cond_c
    invoke-static {}, La;->ak()Z

    .line 251
    .line 252
    .line 253
    move-result p1

    .line 254
    if-eqz p1, :cond_d

    .line 255
    .line 256
    new-instance p1, Ldsw;

    .line 257
    .line 258
    const/16 v0, 0x10

    .line 259
    .line 260
    invoke-direct {p1, p2, v0}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 261
    .line 262
    .line 263
    new-instance v0, Ldsw;

    .line 264
    .line 265
    const/16 v1, 0x11

    .line 266
    .line 267
    invoke-direct {v0, p2, v1}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 268
    .line 269
    .line 270
    sget-object v1, Lrjw;->a:Lqpc;

    .line 271
    .line 272
    invoke-static {p1, v0, v1}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 273
    .line 274
    .line 275
    move-result-object p1

    .line 276
    iput-object p1, p0, Lfcf;->b:Lqpd;

    .line 277
    .line 278
    sget-object v0, Lnqi;->a:Lnqi;

    .line 279
    .line 280
    invoke-virtual {p1, v0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 281
    .line 282
    .line 283
    :cond_d
    :goto_3
    const p1, 0x7f140a70

    .line 284
    .line 285
    .line 286
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 287
    .line 288
    .line 289
    move-result-object p1

    .line 290
    if-eqz p1, :cond_e

    .line 291
    .line 292
    invoke-static {p2}, Lfcf;->e(Lrfs;)V

    .line 293
    .line 294
    .line 295
    invoke-static {}, La;->ak()Z

    .line 296
    .line 297
    .line 298
    move-result p1

    .line 299
    if-eqz p1, :cond_e

    .line 300
    .line 301
    new-instance p1, Ldsw;

    .line 302
    .line 303
    const/16 v0, 0x12

    .line 304
    .line 305
    invoke-direct {p1, p2, v0}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 306
    .line 307
    .line 308
    new-instance v0, Ldsw;

    .line 309
    .line 310
    const/16 v1, 0x13

    .line 311
    .line 312
    invoke-direct {v0, p2, v1}, Ldsw;-><init>(Ljava/lang/Object;I)V

    .line 313
    .line 314
    .line 315
    sget-object p2, Lrjk;->a:Lqpc;

    .line 316
    .line 317
    invoke-static {p1, v0, p2}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 318
    .line 319
    .line 320
    move-result-object p1

    .line 321
    iput-object p1, p0, Lfcf;->c:Lqpd;

    .line 322
    .line 323
    sget-object p0, Lnqi;->a:Lnqi;

    .line 324
    .line 325
    invoke-virtual {p1, p0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 326
    .line 327
    .line 328
    :cond_e
    return-void
.end method

.method public final c(Lrfs;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lfcf;->e(Lrfs;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
