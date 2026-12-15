.class public final synthetic Lhvy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field public final synthetic a:Lhwb;


# direct methods
.method public synthetic constructor <init>(Lhwb;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhvy;->a:Lhwb;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 13

    .line 1
    iget-object p0, p0, Lhvy;->a:Lhwb;

    .line 2
    .line 3
    check-cast p1, Lfhf;

    .line 4
    .line 5
    iget-object v0, p0, Lhwb;->d:Ljava/util/concurrent/ScheduledFuture;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledFuture;->cancel(Z)Z

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lhwb;->f:Landroid/view/View;

    .line 14
    .line 15
    if-eqz v0, :cond_14

    .line 16
    .line 17
    instance-of v2, p1, Lhvt;

    .line 18
    .line 19
    iget-boolean v3, p0, Lhwb;->i:Z

    .line 20
    .line 21
    xor-int/lit8 v4, v3, 0x1

    .line 22
    .line 23
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    sget-object v5, Loum;->c:Lomh;

    .line 28
    .line 29
    invoke-interface {v5}, Lomh;->g()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v5

    .line 33
    check-cast v5, Ljava/lang/Long;

    .line 34
    .line 35
    invoke-virtual {v5}, Ljava/lang/Long;->intValue()I

    .line 36
    .line 37
    .line 38
    move-result v5

    .line 39
    invoke-static {v0, v5}, Lrme;->c(Landroid/content/Context;I)Z

    .line 40
    .line 41
    .line 42
    move-result v6

    .line 43
    const/4 v7, 0x1

    .line 44
    if-nez v3, :cond_1

    .line 45
    .line 46
    iput-boolean v7, p0, Lhwb;->i:Z

    .line 47
    .line 48
    :cond_1
    const-string v8, "onConsentResultChanged"

    .line 49
    .line 50
    const-string v9, "com/google/android/apps/inputmethod/libs/jarvis/consent/JarvisConsentToggleController"

    .line 51
    .line 52
    const-string v10, "JarvisConsentToggleController.java"

    .line 53
    .line 54
    if-eq v6, v2, :cond_3

    .line 55
    .line 56
    if-nez v3, :cond_2

    .line 57
    .line 58
    sget-object v6, Lhwb;->a:Lxhg;

    .line 59
    .line 60
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 61
    .line 62
    .line 63
    move-result-object v6

    .line 64
    check-cast v6, Lxhd;

    .line 65
    .line 66
    const/16 v11, 0x1da

    .line 67
    .line 68
    invoke-interface {v6, v9, v8, v11, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object v6

    .line 72
    check-cast v6, Lxhd;

    .line 73
    .line 74
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 75
    .line 76
    .line 77
    move-result-object v11

    .line 78
    const-string v12, "Syncing local preference to service state: %s"

    .line 79
    .line 80
    invoke-interface {v6, v12, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_2
    sget-object v6, Lhwb;->a:Lxhg;

    .line 85
    .line 86
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v6

    .line 90
    check-cast v6, Lxhd;

    .line 91
    .line 92
    const/16 v11, 0x1dc

    .line 93
    .line 94
    invoke-interface {v6, v9, v8, v11, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 95
    .line 96
    .line 97
    move-result-object v6

    .line 98
    check-cast v6, Lxhd;

    .line 99
    .line 100
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 101
    .line 102
    .line 103
    move-result-object v11

    .line 104
    const-string v12, "Updating local preference due to toggle: %s"

    .line 105
    .line 106
    invoke-interface {v6, v12, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    :goto_0
    invoke-static {v0, v2, v5}, Lpjh;->bV(Landroid/content/Context;ZI)V

    .line 110
    .line 111
    .line 112
    :cond_3
    if-eqz v3, :cond_4

    .line 113
    .line 114
    iget-object v0, p0, Lhwb;->j:Ljava/lang/Boolean;

    .line 115
    .line 116
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 117
    .line 118
    .line 119
    move-result-object v5

    .line 120
    invoke-static {v0, v5}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 121
    .line 122
    .line 123
    move-result v0

    .line 124
    if-nez v0, :cond_4

    .line 125
    .line 126
    move v0, v7

    .line 127
    goto :goto_1

    .line 128
    :cond_4
    move v0, v1

    .line 129
    :goto_1
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 130
    .line 131
    .line 132
    move-result-object v5

    .line 133
    iput-object v5, p0, Lhwb;->j:Ljava/lang/Boolean;

    .line 134
    .line 135
    if-eqz v0, :cond_5

    .line 136
    .line 137
    iput-boolean v7, p0, Lhwb;->o:Z

    .line 138
    .line 139
    :cond_5
    iget-object v6, p0, Lhwb;->g:Landroid/widget/FrameLayout;

    .line 140
    .line 141
    if-eqz v0, :cond_7

    .line 142
    .line 143
    if-eqz v6, :cond_7

    .line 144
    .line 145
    const/16 v11, 0x800

    .line 146
    .line 147
    invoke-virtual {v6, v11}, Landroid/widget/FrameLayout;->sendAccessibilityEvent(I)V

    .line 148
    .line 149
    .line 150
    if-eq v7, v2, :cond_6

    .line 151
    .line 152
    const v6, 0x7f140559

    .line 153
    .line 154
    .line 155
    goto :goto_2

    .line 156
    :cond_6
    const v6, 0x7f14055a

    .line 157
    .line 158
    .line 159
    :goto_2
    iget-object v11, p0, Lhwb;->c:Lmrd;

    .line 160
    .line 161
    invoke-interface {v11, v6}, Lmrd;->f(I)V

    .line 162
    .line 163
    .line 164
    :cond_7
    if-eqz v0, :cond_8

    .line 165
    .line 166
    sget-object v6, Lhwb;->a:Lxhg;

    .line 167
    .line 168
    invoke-virtual {v6}, Lxgw;->b()Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    check-cast v6, Lxhd;

    .line 173
    .line 174
    const/16 v11, 0x1f4

    .line 175
    .line 176
    invoke-interface {v6, v9, v8, v11, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 177
    .line 178
    .line 179
    move-result-object v6

    .line 180
    check-cast v6, Lxhd;

    .line 181
    .line 182
    const-string v8, "Consent toggle clicked or state changed: optedIn=%s"

    .line 183
    .line 184
    invoke-interface {v6, v8, v5}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    :cond_8
    const v5, 0x7f14055b

    .line 188
    .line 189
    .line 190
    if-eqz v2, :cond_12

    .line 191
    .line 192
    check-cast p1, Lhvt;

    .line 193
    .line 194
    iget-object p1, p1, Lhvt;->c:Lrmc;

    .line 195
    .line 196
    iget-object v2, p0, Lhwb;->k:Lrmc;

    .line 197
    .line 198
    invoke-static {v2, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 199
    .line 200
    .line 201
    move-result v2

    .line 202
    iput-object p1, p0, Lhwb;->k:Lrmc;

    .line 203
    .line 204
    if-nez v0, :cond_a

    .line 205
    .line 206
    if-eqz v3, :cond_9

    .line 207
    .line 208
    move v4, v1

    .line 209
    if-nez v2, :cond_b

    .line 210
    .line 211
    goto :goto_3

    .line 212
    :cond_9
    move v4, v7

    .line 213
    goto :goto_4

    .line 214
    :cond_a
    :goto_3
    iget-object v2, p0, Lhwb;->q:Lhzh;

    .line 215
    .line 216
    invoke-virtual {v2, p1}, Lhzh;->u(Lrmc;)V

    .line 217
    .line 218
    .line 219
    :cond_b
    :goto_4
    if-eqz v0, :cond_c

    .line 220
    .line 221
    iget-object v0, p0, Lhwb;->q:Lhzh;

    .line 222
    .line 223
    const-string v2, "Granted (Toggle)"

    .line 224
    .line 225
    invoke-virtual {v0, v2}, Lhzh;->q(Ljava/lang/String;)V

    .line 226
    .line 227
    .line 228
    invoke-virtual {v0, v7}, Lhzh;->n(Z)V

    .line 229
    .line 230
    .line 231
    :cond_c
    invoke-virtual {p0}, Lhwb;->j()Z

    .line 232
    .line 233
    .line 234
    move-result v0

    .line 235
    if-eqz v4, :cond_d

    .line 236
    .line 237
    invoke-virtual {p0}, Lhwb;->h()Z

    .line 238
    .line 239
    .line 240
    move-result p1

    .line 241
    goto :goto_5

    .line 242
    :cond_d
    iget-object p1, p1, Lrmc;->a:Ljava/util/List;

    .line 243
    .line 244
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 245
    .line 246
    .line 247
    move-result p1

    .line 248
    if-eqz p1, :cond_e

    .line 249
    .line 250
    invoke-virtual {p0}, Lhwb;->i()Z

    .line 251
    .line 252
    .line 253
    move-result p1

    .line 254
    if-nez p1, :cond_e

    .line 255
    .line 256
    move p1, v1

    .line 257
    goto :goto_5

    .line 258
    :cond_e
    move p1, v7

    .line 259
    :goto_5
    if-nez v0, :cond_f

    .line 260
    .line 261
    invoke-static {}, Lhwb;->c()I

    .line 262
    .line 263
    .line 264
    move-result v1

    .line 265
    goto :goto_6

    .line 266
    :cond_f
    if-nez p1, :cond_10

    .line 267
    .line 268
    invoke-static {}, Lhwb;->b()I

    .line 269
    .line 270
    .line 271
    move-result v1

    .line 272
    :goto_6
    move v5, v1

    .line 273
    move v1, v7

    .line 274
    goto :goto_7

    .line 275
    :cond_10
    if-eqz v4, :cond_11

    .line 276
    .line 277
    iget-boolean p1, p0, Lhwb;->o:Z

    .line 278
    .line 279
    if-nez p1, :cond_11

    .line 280
    .line 281
    move v5, v1

    .line 282
    goto :goto_7

    .line 283
    :cond_11
    iget-boolean v1, p0, Lhwb;->o:Z

    .line 284
    .line 285
    :goto_7
    invoke-virtual {p0, v1, v5}, Lhwb;->g(ZI)V

    .line 286
    .line 287
    .line 288
    goto :goto_8

    .line 289
    :cond_12
    instance-of p1, p1, Lhvu;

    .line 290
    .line 291
    if-eqz p1, :cond_14

    .line 292
    .line 293
    const/4 p1, 0x0

    .line 294
    iput-object p1, p0, Lhwb;->k:Lrmc;

    .line 295
    .line 296
    if-eqz v0, :cond_13

    .line 297
    .line 298
    iget-object v0, p0, Lhwb;->q:Lhzh;

    .line 299
    .line 300
    invoke-virtual {v0, p1}, Lhzh;->u(Lrmc;)V

    .line 301
    .line 302
    .line 303
    invoke-virtual {v0, p1}, Lhzh;->v(Landroid/graphics/Bitmap;)V

    .line 304
    .line 305
    .line 306
    const-string p1, "Revoked (Toggle)"

    .line 307
    .line 308
    invoke-virtual {v0, p1}, Lhzh;->q(Ljava/lang/String;)V

    .line 309
    .line 310
    .line 311
    invoke-virtual {v0, v1}, Lhzh;->n(Z)V

    .line 312
    .line 313
    .line 314
    :cond_13
    iget-boolean p1, p0, Lhwb;->o:Z

    .line 315
    .line 316
    invoke-virtual {p0, p1, v5}, Lhwb;->g(ZI)V

    .line 317
    .line 318
    .line 319
    :cond_14
    :goto_8
    sget-object p0, Lactx;->a:Lactx;

    .line 320
    .line 321
    return-object p0
.end method
