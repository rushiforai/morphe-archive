.class public final Lfbu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrft;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lfbu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method static synthetic d(Landroid/content/Context;)V
    .locals 2

    .line 1
    new-instance v0, Landroid/content/Intent;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "com.google.android.libraries.inputmethod.usagestore.devutil.UsageStoreDevActivity"

    .line 7
    .line 8
    invoke-virtual {v0, p0, v1}, Landroid/content/Intent;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;

    .line 9
    .line 10
    .line 11
    const/high16 v1, 0x10000000

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 14
    .line 15
    .line 16
    :try_start_0
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Landroid/content/ActivityNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :catch_0
    const-string v0, "Feature not available in this build"

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-void
.end method

.method static synthetic e(Landroid/content/Context;)V
    .locals 2

    .line 1
    new-instance v0, Landroid/content/Intent;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "com.google.android.libraries.inputmethod.preferences.devutil.PreferencesDevActivity"

    .line 7
    .line 8
    invoke-virtual {v0, p0, v1}, Landroid/content/Intent;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;

    .line 9
    .line 10
    .line 11
    const/high16 v1, 0x10000000

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 14
    .line 15
    .line 16
    :try_start_0
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Landroid/content/ActivityNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :catch_0
    const-string v0, "Feature not available in this build"

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-void
.end method

.method static synthetic f(Landroid/content/Context;)V
    .locals 2

    .line 1
    new-instance v0, Landroid/content/Intent;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/content/Intent;-><init>()V

    .line 4
    .line 5
    .line 6
    const-string v1, "com.google.android.libraries.inputmethod.trainingcache.localcomputation.devutil.LocalComputationDevActivity"

    .line 7
    .line 8
    invoke-virtual {v0, p0, v1}, Landroid/content/Intent;->setClassName(Landroid/content/Context;Ljava/lang/String;)Landroid/content/Intent;

    .line 9
    .line 10
    .line 11
    const/high16 v1, 0x10000000

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 14
    .line 15
    .line 16
    :try_start_0
    invoke-virtual {p0, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Landroid/content/ActivityNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :catch_0
    const-string v0, "Feature not available in this build"

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-static {p0, v0, v1}, Landroid/widget/Toast;->makeText(Landroid/content/Context;Ljava/lang/CharSequence;I)Landroid/widget/Toast;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {p0}, Landroid/widget/Toast;->show()V

    .line 28
    .line 29
    .line 30
    :goto_0
    return-void
.end method

.method private static g(Landroid/content/Context;Lrfs;I)V
    .locals 1

    .line 1
    invoke-static {p0}, Lpvr;->t(Landroid/content/Context;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p1, p2}, Lrfs;->g(I)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-static {p0}, Lpvr;->s(Landroid/content/Context;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_1

    .line 16
    .line 17
    invoke-virtual {p1, p2}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    invoke-static {p0}, Lnrp;->u(Landroidx/preference/Preference;)V

    .line 24
    .line 25
    .line 26
    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final synthetic a(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Landroid/content/Context;Lrfs;)V
    .locals 10

    .line 1
    iget p0, p0, Lfbu;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    const/4 v2, 0x0

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    sget-object p0, Ljky;->a:Lomh;

    .line 10
    .line 11
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    const p1, 0x7f140941

    .line 22
    .line 23
    .line 24
    if-nez p0, :cond_11

    .line 25
    .line 26
    invoke-virtual {p2, p1}, Lrfs;->g(I)V

    .line 27
    .line 28
    .line 29
    return-void

    .line 30
    :pswitch_0
    invoke-static {}, Loaq;->g()Z

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    const v0, 0x7f140989

    .line 35
    .line 36
    .line 37
    const v1, 0x7f140a3d

    .line 38
    .line 39
    .line 40
    if-nez p0, :cond_1

    .line 41
    .line 42
    invoke-static {p1}, Lpvr;->v(Landroid/content/Context;)Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-eqz p0, :cond_1

    .line 47
    .line 48
    invoke-static {}, Loaq;->c()Z

    .line 49
    .line 50
    .line 51
    move-result p0

    .line 52
    if-eqz p0, :cond_0

    .line 53
    .line 54
    invoke-virtual {p2, v1}, Lrfs;->g(I)V

    .line 55
    .line 56
    .line 57
    invoke-static {p1, p2, v0}, Lfbu;->g(Landroid/content/Context;Lrfs;I)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :cond_0
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 62
    .line 63
    .line 64
    invoke-static {p1, p2, v1}, Lfbu;->g(Landroid/content/Context;Lrfs;I)V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :cond_1
    invoke-virtual {p2, v1}, Lrfs;->g(I)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 72
    .line 73
    .line 74
    return-void

    .line 75
    :pswitch_1
    const p0, 0x7f140a7e

    .line 76
    .line 77
    .line 78
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    if-eqz p0, :cond_4

    .line 83
    .line 84
    iget-object v0, p0, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 85
    .line 86
    if-eqz v0, :cond_4

    .line 87
    .line 88
    const-string v1, "toolbar_type"

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Landroid/os/Bundle;->getString(Ljava/lang/String;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    const-string v1, "pk"

    .line 95
    .line 96
    invoke-virtual {v1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 97
    .line 98
    .line 99
    move-result v1

    .line 100
    if-nez v1, :cond_2

    .line 101
    .line 102
    const-string v1, "voice"

    .line 103
    .line 104
    invoke-virtual {v1, v0}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 105
    .line 106
    .line 107
    move-result v0

    .line 108
    if-eqz v0, :cond_4

    .line 109
    .line 110
    :cond_2
    invoke-static {p1}, Loaq;->a(Landroid/content/Context;)Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    if-eqz p1, :cond_3

    .line 115
    .line 116
    const p1, 0x7f140c89

    .line 117
    .line 118
    .line 119
    invoke-virtual {p0, p1}, Landroidx/preference/Preference;->S(I)V

    .line 120
    .line 121
    .line 122
    goto :goto_0

    .line 123
    :cond_3
    invoke-static {}, Loaq;->f()Z

    .line 124
    .line 125
    .line 126
    move-result p1

    .line 127
    if-eqz p1, :cond_4

    .line 128
    .line 129
    invoke-virtual {p0, v2}, Landroidx/preference/Preference;->W(Z)V

    .line 130
    .line 131
    .line 132
    :cond_4
    :goto_0
    const p0, 0x7f140a21

    .line 133
    .line 134
    .line 135
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    if-eqz p1, :cond_12

    .line 140
    .line 141
    sget-object p1, Lihw;->cI:Lomh;

    .line 142
    .line 143
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    check-cast p1, Ljava/lang/Boolean;

    .line 148
    .line 149
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 150
    .line 151
    .line 152
    move-result p1

    .line 153
    if-eqz p1, :cond_12

    .line 154
    .line 155
    const p1, 0x7f140a22

    .line 156
    .line 157
    .line 158
    invoke-virtual {p2, p0, p1}, Lrfs;->h(II)V

    .line 159
    .line 160
    .line 161
    return-void

    .line 162
    :pswitch_2
    invoke-static {p1}, Lqvr;->a(Landroid/content/Context;)Z

    .line 163
    .line 164
    .line 165
    move-result p0

    .line 166
    const p1, 0x7f14096c

    .line 167
    .line 168
    .line 169
    const v0, 0x7f14096b

    .line 170
    .line 171
    .line 172
    if-eqz p0, :cond_5

    .line 173
    .line 174
    const p0, 0x7f14095f

    .line 175
    .line 176
    .line 177
    invoke-virtual {p2, v0, p0}, Lrfs;->h(II)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {p2, p1, p0}, Lrfs;->h(II)V

    .line 181
    .line 182
    .line 183
    :cond_5
    invoke-virtual {p2, v0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    invoke-virtual {p2, p1}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 188
    .line 189
    .line 190
    move-result-object p1

    .line 191
    instance-of p2, p0, Landroidx/preference/TwoStatePreference;

    .line 192
    .line 193
    if-eqz p2, :cond_12

    .line 194
    .line 195
    check-cast p0, Landroidx/preference/TwoStatePreference;

    .line 196
    .line 197
    instance-of p2, p1, Landroidx/preference/TwoStatePreference;

    .line 198
    .line 199
    if-eqz p2, :cond_12

    .line 200
    .line 201
    check-cast p1, Landroidx/preference/TwoStatePreference;

    .line 202
    .line 203
    new-instance p2, Lfda;

    .line 204
    .line 205
    invoke-direct {p2, p0, p1, v2}, Lfda;-><init>(Landroidx/preference/TwoStatePreference;Landroidx/preference/TwoStatePreference;I)V

    .line 206
    .line 207
    .line 208
    iput-object p2, p0, Landroidx/preference/Preference;->o:Lcgj;

    .line 209
    .line 210
    iput-object p2, p1, Landroidx/preference/Preference;->o:Lcgj;

    .line 211
    .line 212
    return-void

    .line 213
    :pswitch_3
    const p0, 0x7f140a41

    .line 214
    .line 215
    .line 216
    invoke-virtual {p2, p0}, Lrfs;->b(I)Ljava/lang/CharSequence;

    .line 217
    .line 218
    .line 219
    move-result-object v1

    .line 220
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 221
    .line 222
    .line 223
    move-result v3

    .line 224
    if-nez v3, :cond_12

    .line 225
    .line 226
    instance-of v3, v1, Landroid/text/Spanned;

    .line 227
    .line 228
    if-nez v3, :cond_12

    .line 229
    .line 230
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v1

    .line 234
    new-instance v3, Ltrj;

    .line 235
    .line 236
    new-instance v4, Lfcr;

    .line 237
    .line 238
    invoke-direct {v4, p1, v2}, Lfcr;-><init>(Ljava/lang/Object;I)V

    .line 239
    .line 240
    .line 241
    invoke-direct {v3, v4}, Ltrj;-><init>(Ltrk;)V

    .line 242
    .line 243
    .line 244
    invoke-static {v1, v0, v3}, Landroid/text/Html;->fromHtml(Ljava/lang/String;Landroid/text/Html$ImageGetter;Landroid/text/Html$TagHandler;)Landroid/text/Spanned;

    .line 245
    .line 246
    .line 247
    move-result-object p1

    .line 248
    invoke-virtual {p2, p0, p1}, Lrfs;->d(ILjava/lang/CharSequence;)V

    .line 249
    .line 250
    .line 251
    return-void

    .line 252
    :pswitch_4
    const p0, 0x7f140aa9

    .line 253
    .line 254
    .line 255
    invoke-virtual {p2, p0}, Lrfs;->b(I)Ljava/lang/CharSequence;

    .line 256
    .line 257
    .line 258
    move-result-object v2

    .line 259
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 260
    .line 261
    .line 262
    move-result v3

    .line 263
    if-nez v3, :cond_12

    .line 264
    .line 265
    instance-of v3, v2, Landroid/text/Spanned;

    .line 266
    .line 267
    if-nez v3, :cond_12

    .line 268
    .line 269
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 270
    .line 271
    .line 272
    move-result-object v2

    .line 273
    new-instance v3, Ltrj;

    .line 274
    .line 275
    new-instance v4, Lfcr;

    .line 276
    .line 277
    invoke-direct {v4, p1, v1}, Lfcr;-><init>(Ljava/lang/Object;I)V

    .line 278
    .line 279
    .line 280
    invoke-direct {v3, v4}, Ltrj;-><init>(Ltrk;)V

    .line 281
    .line 282
    .line 283
    invoke-static {v2, v0, v3}, Landroid/text/Html;->fromHtml(Ljava/lang/String;Landroid/text/Html$ImageGetter;Landroid/text/Html$TagHandler;)Landroid/text/Spanned;

    .line 284
    .line 285
    .line 286
    move-result-object p1

    .line 287
    invoke-virtual {p2, p0, p1}, Lrfs;->d(ILjava/lang/CharSequence;)V

    .line 288
    .line 289
    .line 290
    return-void

    .line 291
    :pswitch_5
    const p0, 0x7f14090a

    .line 292
    .line 293
    .line 294
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 295
    .line 296
    .line 297
    move-result-object p0

    .line 298
    instance-of v0, p0, Landroidx/preference/Preference;

    .line 299
    .line 300
    if-eqz v0, :cond_6

    .line 301
    .line 302
    new-instance v0, Lfca;

    .line 303
    .line 304
    invoke-direct {v0, p1, v1}, Lfca;-><init>(Ljava/lang/Object;I)V

    .line 305
    .line 306
    .line 307
    iput-object v0, p0, Landroidx/preference/Preference;->o:Lcgj;

    .line 308
    .line 309
    :cond_6
    const p0, 0x7f140aac

    .line 310
    .line 311
    .line 312
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 313
    .line 314
    .line 315
    move-result-object p0

    .line 316
    instance-of v0, p0, Landroidx/preference/Preference;

    .line 317
    .line 318
    if-eqz v0, :cond_7

    .line 319
    .line 320
    new-instance v0, Lfca;

    .line 321
    .line 322
    invoke-direct {v0, p1, v2}, Lfca;-><init>(Ljava/lang/Object;I)V

    .line 323
    .line 324
    .line 325
    iput-object v0, p0, Landroidx/preference/Preference;->o:Lcgj;

    .line 326
    .line 327
    :cond_7
    const p0, 0x7f140a26

    .line 328
    .line 329
    .line 330
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 331
    .line 332
    .line 333
    move-result-object p0

    .line 334
    instance-of v0, p0, Landroidx/preference/Preference;

    .line 335
    .line 336
    if-eqz v0, :cond_8

    .line 337
    .line 338
    new-instance v0, Lfca;

    .line 339
    .line 340
    const/4 v1, 0x2

    .line 341
    invoke-direct {v0, p1, v1}, Lfca;-><init>(Ljava/lang/Object;I)V

    .line 342
    .line 343
    .line 344
    iput-object v0, p0, Landroidx/preference/Preference;->o:Lcgj;

    .line 345
    .line 346
    :cond_8
    const p0, 0x7f140906

    .line 347
    .line 348
    .line 349
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 350
    .line 351
    .line 352
    move-result-object p0

    .line 353
    instance-of v0, p0, Landroidx/preference/Preference;

    .line 354
    .line 355
    if-eqz v0, :cond_9

    .line 356
    .line 357
    new-instance v0, Lfca;

    .line 358
    .line 359
    const/4 v1, 0x3

    .line 360
    invoke-direct {v0, p1, v1}, Lfca;-><init>(Ljava/lang/Object;I)V

    .line 361
    .line 362
    .line 363
    iput-object v0, p0, Landroidx/preference/Preference;->o:Lcgj;

    .line 364
    .line 365
    :cond_9
    const p0, 0x7f140907

    .line 366
    .line 367
    .line 368
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 369
    .line 370
    .line 371
    move-result-object p0

    .line 372
    instance-of p2, p0, Landroidx/preference/Preference;

    .line 373
    .line 374
    if-eqz p2, :cond_12

    .line 375
    .line 376
    new-instance p2, Lfca;

    .line 377
    .line 378
    const/4 v0, 0x4

    .line 379
    invoke-direct {p2, p1, v0}, Lfca;-><init>(Ljava/lang/Object;I)V

    .line 380
    .line 381
    .line 382
    iput-object p2, p0, Landroidx/preference/Preference;->o:Lcgj;

    .line 383
    .line 384
    return-void

    .line 385
    :pswitch_6
    const p0, 0x7f140a7f

    .line 386
    .line 387
    .line 388
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 389
    .line 390
    .line 391
    move-result-object p0

    .line 392
    instance-of v0, p0, Landroidx/preference/TwoStatePreference;

    .line 393
    .line 394
    const v3, 0x7f140a82

    .line 395
    .line 396
    .line 397
    invoke-virtual {p2, v3}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 398
    .line 399
    .line 400
    move-result-object p2

    .line 401
    if-eqz v0, :cond_12

    .line 402
    .line 403
    check-cast p0, Landroidx/preference/TwoStatePreference;

    .line 404
    .line 405
    instance-of v0, p2, Landroidx/preference/TwoStatePreference;

    .line 406
    .line 407
    if-eqz v0, :cond_12

    .line 408
    .line 409
    check-cast p2, Landroidx/preference/TwoStatePreference;

    .line 410
    .line 411
    invoke-static {p1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    invoke-virtual {v0, v1}, Lpiq;->p(Z)Z

    .line 416
    .line 417
    .line 418
    move-result v0

    .line 419
    if-eqz v0, :cond_a

    .line 420
    .line 421
    invoke-virtual {p2, v1}, Landroidx/preference/Preference;->W(Z)V

    .line 422
    .line 423
    .line 424
    goto :goto_1

    .line 425
    :cond_a
    invoke-virtual {p2, v2}, Landroidx/preference/Preference;->W(Z)V

    .line 426
    .line 427
    .line 428
    :goto_1
    invoke-static {}, Loaq;->e()Z

    .line 429
    .line 430
    .line 431
    move-result v0

    .line 432
    if-eqz v0, :cond_b

    .line 433
    .line 434
    const v0, 0x7f140c8f

    .line 435
    .line 436
    .line 437
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 438
    .line 439
    .line 440
    move-result-object v0

    .line 441
    invoke-virtual {p2, v0}, Landroidx/preference/Preference;->n(Ljava/lang/CharSequence;)V

    .line 442
    .line 443
    .line 444
    const p2, 0x7f140c8c

    .line 445
    .line 446
    .line 447
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 448
    .line 449
    .line 450
    move-result-object p1

    .line 451
    invoke-virtual {p0, p1}, Landroidx/preference/Preference;->n(Ljava/lang/CharSequence;)V

    .line 452
    .line 453
    .line 454
    :cond_b
    invoke-static {}, Lojp;->b()Z

    .line 455
    .line 456
    .line 457
    move-result p1

    .line 458
    if-eqz p1, :cond_12

    .line 459
    .line 460
    invoke-virtual {p0, v2}, Landroidx/preference/Preference;->W(Z)V

    .line 461
    .line 462
    .line 463
    return-void

    .line 464
    :pswitch_7
    sget-object p0, Lftu;->g:Lomh;

    .line 465
    .line 466
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 467
    .line 468
    .line 469
    move-result-object p0

    .line 470
    check-cast p0, Ljava/lang/Boolean;

    .line 471
    .line 472
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 473
    .line 474
    .line 475
    move-result p0

    .line 476
    const v0, 0x7f14090c

    .line 477
    .line 478
    .line 479
    if-nez p0, :cond_c

    .line 480
    .line 481
    invoke-virtual {p2, v0}, Lrfs;->g(I)V

    .line 482
    .line 483
    .line 484
    goto/16 :goto_3

    .line 485
    .line 486
    :cond_c
    invoke-virtual {p2, v0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 487
    .line 488
    .line 489
    move-result-object p0

    .line 490
    instance-of v0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;

    .line 491
    .line 492
    if-eqz v0, :cond_f

    .line 493
    .line 494
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;

    .line 495
    .line 496
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 497
    .line 498
    .line 499
    move-result-object v0

    .line 500
    const v3, 0x7f03004c

    .line 501
    .line 502
    .line 503
    invoke-virtual {v0, v3}, Landroid/content/res/Resources;->getTextArray(I)[Ljava/lang/CharSequence;

    .line 504
    .line 505
    .line 506
    move-result-object v0

    .line 507
    array-length v3, v0

    .line 508
    new-array v4, v3, [Ljava/lang/CharSequence;

    .line 509
    .line 510
    move v5, v2

    .line 511
    :goto_2
    if-ge v5, v3, :cond_d

    .line 512
    .line 513
    aget-object v6, v0, v5

    .line 514
    .line 515
    invoke-interface {v6}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 516
    .line 517
    .line 518
    move-result-object v6

    .line 519
    invoke-static {v6}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 520
    .line 521
    .line 522
    move-result v6

    .line 523
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 524
    .line 525
    .line 526
    move-result-object v7

    .line 527
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 528
    .line 529
    .line 530
    move-result-object v8

    .line 531
    new-array v9, v1, [Ljava/lang/Object;

    .line 532
    .line 533
    aput-object v8, v9, v2

    .line 534
    .line 535
    const v8, 0x7f120007

    .line 536
    .line 537
    .line 538
    invoke-virtual {v7, v8, v6, v9}, Landroid/content/res/Resources;->getQuantityString(II[Ljava/lang/Object;)Ljava/lang/String;

    .line 539
    .line 540
    .line 541
    move-result-object v6

    .line 542
    aput-object v6, v4, v5

    .line 543
    .line 544
    add-int/lit8 v5, v5, 0x1

    .line 545
    .line 546
    goto :goto_2

    .line 547
    :cond_d
    invoke-static {v4}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 548
    .line 549
    .line 550
    move-result-object v2

    .line 551
    invoke-static {v0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 552
    .line 553
    .line 554
    move-result-object v0

    .line 555
    if-eqz v2, :cond_e

    .line 556
    .line 557
    if-eqz v0, :cond_e

    .line 558
    .line 559
    invoke-static {v2}, Lwcs;->as(Ljava/lang/Iterable;)I

    .line 560
    .line 561
    .line 562
    move-result v3

    .line 563
    invoke-static {v0}, Lwcs;->as(Ljava/lang/Iterable;)I

    .line 564
    .line 565
    .line 566
    move-result v4

    .line 567
    if-ne v3, v4, :cond_e

    .line 568
    .line 569
    const-class v3, Ljava/lang/CharSequence;

    .line 570
    .line 571
    invoke-static {v2, v3}, Lwcs;->aH(Ljava/lang/Iterable;Ljava/lang/Class;)[Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    move-result-object v2

    .line 575
    check-cast v2, [Ljava/lang/CharSequence;

    .line 576
    .line 577
    iput-object v2, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;->K:[Ljava/lang/CharSequence;

    .line 578
    .line 579
    invoke-static {v0, v3}, Lwcs;->aH(Ljava/lang/Iterable;Ljava/lang/Class;)[Ljava/lang/Object;

    .line 580
    .line 581
    .line 582
    move-result-object v0

    .line 583
    check-cast v0, [Ljava/lang/CharSequence;

    .line 584
    .line 585
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;->L:[Ljava/lang/CharSequence;

    .line 586
    .line 587
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/LabelSummarySliderPreference;->L:[Ljava/lang/CharSequence;

    .line 588
    .line 589
    array-length v0, v0

    .line 590
    add-int/lit8 v0, v0, -0x1

    .line 591
    .line 592
    invoke-virtual {p0, v0}, Lcom/android/settingslib/widget/SliderPreference;->al(I)V

    .line 593
    .line 594
    .line 595
    invoke-virtual {p0}, Landroidx/preference/Preference;->d()V

    .line 596
    .line 597
    .line 598
    goto :goto_3

    .line 599
    :cond_e
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 600
    .line 601
    const-string p1, "entries and entryValues must be non-null and of the same length"

    .line 602
    .line 603
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 604
    .line 605
    .line 606
    throw p0

    .line 607
    :cond_f
    :goto_3
    const p0, 0x7f140966

    .line 608
    .line 609
    .line 610
    invoke-virtual {p2, p0}, Lrfs;->a(I)Landroidx/preference/Preference;

    .line 611
    .line 612
    .line 613
    move-result-object v0

    .line 614
    if-eqz v0, :cond_12

    .line 615
    .line 616
    invoke-static {p1}, Lttq;->i(Landroid/content/Context;)Llbv;

    .line 617
    .line 618
    .line 619
    move-result-object v2

    .line 620
    invoke-virtual {v2}, Llbv;->g()Llhc;

    .line 621
    .line 622
    .line 623
    move-result-object v2

    .line 624
    invoke-virtual {v2}, Llhc;->c()Z

    .line 625
    .line 626
    .line 627
    move-result v2

    .line 628
    if-eqz v2, :cond_10

    .line 629
    .line 630
    invoke-virtual {p2, p0}, Lrfs;->g(I)V

    .line 631
    .line 632
    .line 633
    :cond_10
    new-instance p0, Lfco;

    .line 634
    .line 635
    invoke-direct {p0, p1, v1}, Lfco;-><init>(Ljava/lang/Object;I)V

    .line 636
    .line 637
    .line 638
    iput-object p0, v0, Landroidx/preference/Preference;->n:Lcgi;

    .line 639
    .line 640
    goto :goto_4

    .line 641
    :cond_11
    invoke-virtual {p2, p1}, Lrfs;->j(I)V

    .line 642
    .line 643
    .line 644
    :cond_12
    :goto_4
    return-void

    .line 645
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final synthetic c(Lrfs;)V
    .locals 0

    .line 1
    return-void
.end method
