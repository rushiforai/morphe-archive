.class public final Llkn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lgj;Lgi;I)V
    .locals 0

    .line 14
    iput p3, p0, Llkn;->$cid:I

    iput-object p1, p0, Llkn;->a:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p2, p0, Llkn;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Llko;Laekn;I)V
    .locals 0

    .line 1
    iput p3, p0, Llkn;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Llkn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p2, p0, Llkn;->b:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final run()V
    .locals 14

    .line 1
    iget v0, p0, Llkn;->$cid:I

    .line 2
    .line 3
    iget-object v5, p0, Llkn;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    check-cast v5, Lgj;

    .line 9
    .line 10
    iget-object v0, v5, Lgj;->c:Lfe;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v2, v0, Lfe;->b:Lfc;

    .line 15
    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-interface {v2, v0}, Lfc;->F(Lfe;)V

    .line 19
    .line 20
    .line 21
    :cond_0
    iget-object v0, v5, Lgj;->f:Lfr;

    .line 22
    .line 23
    check-cast v0, Landroid/view/View;

    .line 24
    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    iget-object p0, p0, Llkn;->b:Ljava/lang/Object;

    .line 34
    .line 35
    move-object v0, p0

    .line 36
    check-cast v0, Lfn;

    .line 37
    .line 38
    invoke-virtual {v0}, Lfn;->i()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-eqz v0, :cond_1

    .line 43
    .line 44
    check-cast p0, Lgi;

    .line 45
    .line 46
    iput-object p0, v5, Lgj;->i:Lgi;

    .line 47
    .line 48
    :cond_1
    iput-object v1, v5, Lgj;->k:Llkn;

    .line 49
    .line 50
    return-void

    .line 51
    :cond_2
    move-object v0, v5

    .line 52
    check-cast v0, Llko;

    .line 53
    .line 54
    iget-boolean v2, v0, Llko;->a:Z

    .line 55
    .line 56
    if-eqz v2, :cond_e

    .line 57
    .line 58
    iget-object v2, p0, Llkn;->b:Ljava/lang/Object;

    .line 59
    .line 60
    move-object v3, v1

    .line 61
    iget-object v1, v0, Llko;->d:Llic;

    .line 62
    .line 63
    check-cast v2, Laekn;

    .line 64
    .line 65
    iget-object v4, v2, Laekn;->b:Ljava/lang/Object;

    .line 66
    .line 67
    move-object v7, v4

    .line 68
    check-cast v7, Llhx;

    .line 69
    .line 70
    move-object v6, v3

    .line 71
    iget v3, v7, Llhx;->c:I

    .line 72
    .line 73
    invoke-virtual {v1, v3}, Llic;->e(I)Z

    .line 74
    .line 75
    .line 76
    move-result v8

    .line 77
    iget v9, v2, Laekn;->a:I

    .line 78
    .line 79
    if-eqz v8, :cond_d

    .line 80
    .line 81
    move-object v2, v6

    .line 82
    iget-object v6, v7, Llhx;->f:Landroid/os/Bundle;

    .line 83
    .line 84
    const/4 v4, 0x0

    .line 85
    if-eqz v6, :cond_3

    .line 86
    .line 87
    const-string v8, "resolutionHandling"

    .line 88
    .line 89
    invoke-virtual {v6, v8, v4}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 90
    .line 91
    .line 92
    move-result v8

    .line 93
    goto :goto_0

    .line 94
    :cond_3
    move v8, v4

    .line 95
    :goto_0
    const/4 v10, 0x1

    .line 96
    if-ne v8, v10, :cond_4

    .line 97
    .line 98
    invoke-virtual {v0, v7, v9}, Llko;->a(Llhx;I)V

    .line 99
    .line 100
    .line 101
    return-void

    .line 102
    :cond_4
    invoke-virtual {v7}, Llhx;->c()Z

    .line 103
    .line 104
    .line 105
    move-result v11

    .line 106
    const-string v12, "GooglePlayServicesErrorDialog"

    .line 107
    .line 108
    const/4 v13, 0x2

    .line 109
    if-eqz v11, :cond_8

    .line 110
    .line 111
    invoke-virtual {v7}, Llhx;->a()Landroid/app/PendingIntent;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-static {p0}, Llqe;->av(Ljava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    if-eqz v8, :cond_7

    .line 119
    .line 120
    if-eq v8, v13, :cond_5

    .line 121
    .line 122
    const/4 v1, 0x3

    .line 123
    if-eq v8, v1, :cond_7

    .line 124
    .line 125
    invoke-virtual {v0, v7, v9}, Llko;->a(Llhx;I)V

    .line 126
    .line 127
    .line 128
    return-void

    .line 129
    :cond_5
    move-object p0, v5

    .line 130
    check-cast p0, Lllj;

    .line 131
    .line 132
    invoke-virtual {p0}, Lllj;->k()Landroid/app/Activity;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    iget-object p0, v0, Llko;->f:Lllk;

    .line 137
    .line 138
    invoke-virtual {v7}, Llhx;->c()Z

    .line 139
    .line 140
    .line 141
    move-result v4

    .line 142
    if-eqz v4, :cond_6

    .line 143
    .line 144
    invoke-virtual {v7}, Llhx;->a()Landroid/app/PendingIntent;

    .line 145
    .line 146
    .line 147
    move-result-object v4

    .line 148
    invoke-static {v4}, Llqe;->av(Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    move-object v8, v4

    .line 152
    new-instance v4, Llmx;

    .line 153
    .line 154
    invoke-direct {v4, p0, v8}, Llmx;-><init>(Lllk;Landroid/app/PendingIntent;)V

    .line 155
    .line 156
    .line 157
    invoke-virtual/range {v1 .. v6}, Llic;->f(Landroid/content/Context;ILlmy;Landroid/content/DialogInterface$OnCancelListener;Landroid/os/Bundle;)Landroid/app/Dialog;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    if-eqz p0, :cond_6

    .line 162
    .line 163
    invoke-virtual {v1, v2, p0, v12, v5}, Llic;->d(Landroid/app/Activity;Landroid/app/Dialog;Ljava/lang/String;Landroid/content/DialogInterface$OnCancelListener;)V

    .line 164
    .line 165
    .line 166
    return-void

    .line 167
    :cond_6
    invoke-virtual {v0, v7, v9}, Llko;->a(Llhx;I)V

    .line 168
    .line 169
    .line 170
    return-void

    .line 171
    :cond_7
    iget-object v0, v0, Llko;->f:Lllk;

    .line 172
    .line 173
    check-cast v5, Lllj;

    .line 174
    .line 175
    invoke-virtual {v5}, Lllj;->k()Landroid/app/Activity;

    .line 176
    .line 177
    .line 178
    move-result-object v1

    .line 179
    invoke-static {v1, p0, v9, v4}, Lcom/google/android/gms/common/api/GoogleApiActivity;->a(Landroid/content/Context;Landroid/app/PendingIntent;IZ)Landroid/content/Intent;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    invoke-interface {v0, p0, v10}, Lllk;->startActivityForResult(Landroid/content/Intent;I)V

    .line 184
    .line 185
    .line 186
    return-void

    .line 187
    :cond_8
    move-object v8, v5

    .line 188
    check-cast v8, Lllj;

    .line 189
    .line 190
    invoke-virtual {v8}, Lllj;->k()Landroid/app/Activity;

    .line 191
    .line 192
    .line 193
    move-result-object v6

    .line 194
    invoke-virtual {v1, v6, v3, v2}, Llid;->l(Landroid/content/Context;ILjava/lang/String;)Landroid/content/Intent;

    .line 195
    .line 196
    .line 197
    move-result-object v6

    .line 198
    if-eqz v6, :cond_a

    .line 199
    .line 200
    invoke-virtual {v8}, Lllj;->k()Landroid/app/Activity;

    .line 201
    .line 202
    .line 203
    move-result-object v2

    .line 204
    iget-object p0, v0, Llko;->f:Lllk;

    .line 205
    .line 206
    const-string v0, "d"

    .line 207
    .line 208
    invoke-virtual {v1, v2, v3, v0}, Llid;->l(Landroid/content/Context;ILjava/lang/String;)Landroid/content/Intent;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    if-eqz v0, :cond_9

    .line 213
    .line 214
    new-instance v4, Llmw;

    .line 215
    .line 216
    invoke-direct {v4, v0, p0}, Llmw;-><init>(Landroid/content/Intent;Lllk;)V

    .line 217
    .line 218
    .line 219
    const/4 v6, 0x0

    .line 220
    invoke-virtual/range {v1 .. v6}, Llic;->f(Landroid/content/Context;ILlmy;Landroid/content/DialogInterface$OnCancelListener;Landroid/os/Bundle;)Landroid/app/Dialog;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    if-eqz p0, :cond_9

    .line 225
    .line 226
    invoke-virtual {v1, v2, p0, v12, v5}, Llic;->d(Landroid/app/Activity;Landroid/app/Dialog;Ljava/lang/String;Landroid/content/DialogInterface$OnCancelListener;)V

    .line 227
    .line 228
    .line 229
    :cond_9
    invoke-virtual {v8}, Lllj;->k()Landroid/app/Activity;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    invoke-virtual {p0}, Landroid/app/Activity;->getApplicationContext()Landroid/content/Context;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    invoke-virtual {v1, p0, v7, v10}, Llic;->c(Landroid/content/Context;Llhx;Z)V

    .line 238
    .line 239
    .line 240
    return-void

    .line 241
    :cond_a
    const/16 v6, 0x12

    .line 242
    .line 243
    if-ne v3, v6, :cond_c

    .line 244
    .line 245
    invoke-virtual {v8}, Lllj;->k()Landroid/app/Activity;

    .line 246
    .line 247
    .line 248
    move-result-object v0

    .line 249
    new-instance v3, Landroid/widget/ProgressBar;

    .line 250
    .line 251
    const v9, 0x101007a

    .line 252
    .line 253
    .line 254
    invoke-direct {v3, v0, v2, v9}, Landroid/widget/ProgressBar;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 255
    .line 256
    .line 257
    invoke-virtual {v3, v10}, Landroid/widget/ProgressBar;->setIndeterminate(Z)V

    .line 258
    .line 259
    .line 260
    invoke-virtual {v3, v4}, Landroid/widget/ProgressBar;->setVisibility(I)V

    .line 261
    .line 262
    .line 263
    new-instance v4, Landroid/app/AlertDialog$Builder;

    .line 264
    .line 265
    invoke-direct {v4, v0}, Landroid/app/AlertDialog$Builder;-><init>(Landroid/content/Context;)V

    .line 266
    .line 267
    .line 268
    invoke-virtual {v4, v3}, Landroid/app/AlertDialog$Builder;->setView(Landroid/view/View;)Landroid/app/AlertDialog$Builder;

    .line 269
    .line 270
    .line 271
    invoke-static {v0, v6}, Llmr;->b(Landroid/content/Context;I)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v3

    .line 275
    invoke-virtual {v4, v3}, Landroid/app/AlertDialog$Builder;->setMessage(Ljava/lang/CharSequence;)Landroid/app/AlertDialog$Builder;

    .line 276
    .line 277
    .line 278
    const-string v3, ""

    .line 279
    .line 280
    invoke-virtual {v4, v3, v2}, Landroid/app/AlertDialog$Builder;->setPositiveButton(Ljava/lang/CharSequence;Landroid/content/DialogInterface$OnClickListener;)Landroid/app/AlertDialog$Builder;

    .line 281
    .line 282
    .line 283
    invoke-virtual {v4}, Landroid/app/AlertDialog$Builder;->create()Landroid/app/AlertDialog;

    .line 284
    .line 285
    .line 286
    move-result-object v3

    .line 287
    const-string v4, "GooglePlayServicesUpdatingDialog"

    .line 288
    .line 289
    invoke-virtual {v1, v0, v3, v4, v5}, Llic;->d(Landroid/app/Activity;Landroid/app/Dialog;Ljava/lang/String;Landroid/content/DialogInterface$OnCancelListener;)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v8}, Lllj;->k()Landroid/app/Activity;

    .line 293
    .line 294
    .line 295
    move-result-object v0

    .line 296
    invoke-virtual {v0}, Landroid/app/Activity;->getApplicationContext()Landroid/content/Context;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    new-instance v4, Lnrb;

    .line 301
    .line 302
    invoke-direct {v4, p0, v3}, Lnrb;-><init>(Llkn;Landroid/app/Dialog;)V

    .line 303
    .line 304
    .line 305
    new-instance p0, Landroid/content/IntentFilter;

    .line 306
    .line 307
    const-string v3, "android.intent.action.PACKAGE_ADDED"

    .line 308
    .line 309
    invoke-direct {p0, v3}, Landroid/content/IntentFilter;-><init>(Ljava/lang/String;)V

    .line 310
    .line 311
    .line 312
    const-string v3, "package"

    .line 313
    .line 314
    invoke-virtual {p0, v3}, Landroid/content/IntentFilter;->addDataScheme(Ljava/lang/String;)V

    .line 315
    .line 316
    .line 317
    new-instance v3, Lllf;

    .line 318
    .line 319
    invoke-direct {v3, v4}, Lllf;-><init>(Lnrb;)V

    .line 320
    .line 321
    .line 322
    invoke-static {v0, v3, p0, v2, v13}, Lbkj;->f(Landroid/content/Context;Landroid/content/BroadcastReceiver;Landroid/content/IntentFilter;Ljava/lang/String;I)Landroid/content/Intent;

    .line 323
    .line 324
    .line 325
    iput-object v0, v3, Lllf;->a:Landroid/content/Context;

    .line 326
    .line 327
    invoke-static {v0}, Lliu;->e(Landroid/content/Context;)Z

    .line 328
    .line 329
    .line 330
    move-result p0

    .line 331
    if-nez p0, :cond_b

    .line 332
    .line 333
    invoke-virtual {v4}, Lnrb;->h()V

    .line 334
    .line 335
    .line 336
    invoke-virtual {v3}, Lllf;->a()V

    .line 337
    .line 338
    .line 339
    :cond_b
    invoke-virtual {v8}, Lllj;->k()Landroid/app/Activity;

    .line 340
    .line 341
    .line 342
    move-result-object p0

    .line 343
    invoke-virtual {p0}, Landroid/app/Activity;->getApplicationContext()Landroid/content/Context;

    .line 344
    .line 345
    .line 346
    move-result-object p0

    .line 347
    invoke-virtual {v1, p0, v7, v10}, Llic;->c(Landroid/content/Context;Llhx;Z)V

    .line 348
    .line 349
    .line 350
    goto :goto_1

    .line 351
    :cond_c
    invoke-virtual {v0, v7, v9}, Llko;->a(Llhx;I)V

    .line 352
    .line 353
    .line 354
    goto :goto_1

    .line 355
    :cond_d
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object p0

    .line 359
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 360
    .line 361
    .line 362
    move-result-object p0

    .line 363
    const-string v1, "BaseLifecycleHelper"

    .line 364
    .line 365
    const-string v2, "Not showing dialog since ConnectionResult is not user-facing: "

    .line 366
    .line 367
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 368
    .line 369
    .line 370
    move-result-object p0

    .line 371
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 372
    .line 373
    .line 374
    invoke-virtual {v0, v7, v9}, Llko;->a(Llhx;I)V

    .line 375
    .line 376
    .line 377
    :cond_e
    :goto_1
    return-void
.end method
