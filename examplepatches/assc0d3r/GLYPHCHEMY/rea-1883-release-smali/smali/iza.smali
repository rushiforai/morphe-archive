.class public final synthetic Liza;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Liza;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Liza;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a()Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Liza;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Lsfv;

    .line 12
    .line 13
    iget-object p0, p0, Lsfv;->b:Landroid/content/Context;

    .line 14
    .line 15
    new-instance v0, Ljava/io/File;

    .line 16
    .line 17
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const-string v1, "usage_store/shared/usage_store_private.pb"

    .line 26
    .line 27
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    return-object v0

    .line 31
    :pswitch_0
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Lsfv;

    .line 34
    .line 35
    iget-object p0, p0, Lsfv;->b:Landroid/content/Context;

    .line 36
    .line 37
    new-instance v0, Ljava/io/File;

    .line 38
    .line 39
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    const-string v1, "usage_store/shared/usage_store_private_peer_profile_cache.pb"

    .line 48
    .line 49
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    return-object v0

    .line 53
    :pswitch_1
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Lrom;

    .line 56
    .line 57
    const-string v0, "ime_switcher_in_navbar_enabled"

    .line 58
    .line 59
    invoke-virtual {p0, v2, v0, v3}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    return-object v0

    .line 64
    :pswitch_2
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p0, Lrom;

    .line 67
    .line 68
    const-string v0, "high_text_contrast_enabled"

    .line 69
    .line 70
    invoke-virtual {p0, v2, v0, v1}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    return-object v0

    .line 75
    :pswitch_3
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 76
    .line 77
    check-cast p0, Lrom;

    .line 78
    .line 79
    const-string v0, "haptic_feedback_enabled"

    .line 80
    .line 81
    invoke-virtual {p0, v3, v0, v3}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    return-object v0

    .line 86
    :pswitch_4
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast p0, Lrom;

    .line 89
    .line 90
    const/4 v0, 0x3

    .line 91
    const-string v2, "device_provisioned"

    .line 92
    .line 93
    invoke-virtual {p0, v0, v2, v1}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    return-object v0

    .line 98
    :pswitch_5
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 99
    .line 100
    check-cast p0, Lrom;

    .line 101
    .line 102
    const-string v0, "device_font_scale"

    .line 103
    .line 104
    invoke-virtual {p0, v0}, Lrom;->r(Ljava/lang/String;)Lomh;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    return-object v0

    .line 109
    :pswitch_6
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast p0, Lrom;

    .line 112
    .line 113
    const-string v0, "accessibility_shortcut_target_service"

    .line 114
    .line 115
    invoke-virtual {p0, v0}, Lrom;->s(Ljava/lang/String;)Lomh;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    return-object v0

    .line 120
    :pswitch_7
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 121
    .line 122
    check-cast p0, Lrom;

    .line 123
    .line 124
    const-string v0, "accessibility_display_magnification_enabled"

    .line 125
    .line 126
    invoke-virtual {p0, v2, v0, v1}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    return-object v0

    .line 131
    :pswitch_8
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 132
    .line 133
    check-cast p0, Lrom;

    .line 134
    .line 135
    const-string v0, "vibrate_on"

    .line 136
    .line 137
    invoke-virtual {p0, v3, v0, v3}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    return-object v0

    .line 142
    :pswitch_9
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 143
    .line 144
    check-cast p0, Lrom;

    .line 145
    .line 146
    const-string v0, "user_setup_complete"

    .line 147
    .line 148
    invoke-virtual {p0, v2, v0, v1}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    return-object v0

    .line 153
    :pswitch_a
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 154
    .line 155
    check-cast p0, Lrom;

    .line 156
    .line 157
    const-string v0, "stylus_handwriting_enabled"

    .line 158
    .line 159
    invoke-virtual {p0, v2, v0, v3}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    return-object v0

    .line 164
    :pswitch_b
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 165
    .line 166
    check-cast p0, Lrom;

    .line 167
    .line 168
    const-string v0, "navigation_mode"

    .line 169
    .line 170
    const-wide/16 v3, 0x2

    .line 171
    .line 172
    invoke-virtual {p0, v2, v0, v3, v4}, Lrom;->p(ILjava/lang/String;J)Lomh;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    return-object v0

    .line 177
    :pswitch_c
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 178
    .line 179
    check-cast p0, Lrom;

    .line 180
    .line 181
    const-string v0, "keyboard_vibration_intensity"

    .line 182
    .line 183
    const-wide/16 v1, -0x1

    .line 184
    .line 185
    invoke-virtual {p0, v3, v0, v1, v2}, Lrom;->p(ILjava/lang/String;J)Lomh;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    return-object v0

    .line 190
    :pswitch_d
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 191
    .line 192
    check-cast p0, Lrom;

    .line 193
    .line 194
    const-string v0, "keyboard_vibration_enabled"

    .line 195
    .line 196
    invoke-virtual {p0, v3, v0, v3}, Lrom;->o(ILjava/lang/String;Z)Lomh;

    .line 197
    .line 198
    .line 199
    move-result-object v0

    .line 200
    return-object v0

    .line 201
    :pswitch_e
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 202
    .line 203
    check-cast p0, Lrom;

    .line 204
    .line 205
    const-string v0, "accessibility_button_targets"

    .line 206
    .line 207
    invoke-virtual {p0, v0}, Lrom;->s(Ljava/lang/String;)Lomh;

    .line 208
    .line 209
    .line 210
    move-result-object v0

    .line 211
    return-object v0

    .line 212
    :pswitch_f
    sget-object v0, Lkng;->a:Lxhg;

    .line 213
    .line 214
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 215
    .line 216
    instance-of p0, p0, Lkmy;

    .line 217
    .line 218
    if-nez p0, :cond_0

    .line 219
    .line 220
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    new-instance v0, Lkmt;

    .line 225
    .line 226
    invoke-direct {v0, v3}, Lkmt;-><init>(Z)V

    .line 227
    .line 228
    .line 229
    const-string v1, "UndoStripNotification$Companion.notifyShownByAccesspoint->NotificationCenter.notify"

    .line 230
    .line 231
    invoke-static {v1}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    :try_start_0
    invoke-virtual {p0, v0}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 235
    .line 236
    .line 237
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 238
    .line 239
    .line 240
    goto :goto_0

    .line 241
    :catchall_0
    move-exception p0

    .line 242
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 243
    .line 244
    .line 245
    throw p0

    .line 246
    :cond_0
    :goto_0
    sget-object v0, Lactx;->a:Lactx;

    .line 247
    .line 248
    goto :goto_1

    .line 249
    :pswitch_10
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 250
    .line 251
    new-instance v0, Lkmk;

    .line 252
    .line 253
    check-cast p0, Lkmj;

    .line 254
    .line 255
    invoke-direct {v0, p0}, Lkmk;-><init>(Lkmj;)V

    .line 256
    .line 257
    .line 258
    goto :goto_1

    .line 259
    :pswitch_11
    invoke-static {}, Lnrp;->I()Loyq;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    const-string v1, "undo_access_point_promotion_banner"

    .line 264
    .line 265
    invoke-virtual {v0, v1}, Loyq;->s(Ljava/lang/String;)V

    .line 266
    .line 267
    .line 268
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 269
    .line 270
    move-object v1, p0

    .line 271
    check-cast v1, Lkmh;

    .line 272
    .line 273
    iget-object v1, v1, Lkmh;->a:Landroid/content/Context;

    .line 274
    .line 275
    const v2, 0x7f141217

    .line 276
    .line 277
    .line 278
    invoke-virtual {v1, v2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v1

    .line 282
    invoke-virtual {v0, v1}, Loyq;->h(Ljava/lang/CharSequence;)V

    .line 283
    .line 284
    .line 285
    invoke-virtual {v0, v3}, Loyq;->l(Z)V

    .line 286
    .line 287
    .line 288
    invoke-virtual {v0, v3}, Loyq;->m(Z)V

    .line 289
    .line 290
    .line 291
    new-instance v1, Lffj;

    .line 292
    .line 293
    const/16 v2, 0x12

    .line 294
    .line 295
    invoke-direct {v1, p0, v2}, Lffj;-><init>(Ljava/lang/Object;I)V

    .line 296
    .line 297
    .line 298
    iput-object v1, v0, Loyq;->b:Loyy;

    .line 299
    .line 300
    new-instance v1, Lkak;

    .line 301
    .line 302
    const/16 v2, 0xe

    .line 303
    .line 304
    invoke-direct {v1, p0, v2}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 305
    .line 306
    .line 307
    iput-object v1, v0, Loyq;->j:Ljava/util/function/Consumer;

    .line 308
    .line 309
    invoke-virtual {v0}, Loyq;->a()Loyz;

    .line 310
    .line 311
    .line 312
    move-result-object v0

    .line 313
    goto :goto_1

    .line 314
    :pswitch_12
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 315
    .line 316
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    sget-object v0, Lactx;->a:Lactx;

    .line 320
    .line 321
    goto :goto_1

    .line 322
    :pswitch_13
    iget-object p0, p0, Liza;->a:Ljava/lang/Object;

    .line 323
    .line 324
    const-string v0, "keyboardViewType"

    .line 325
    .line 326
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    sget-object v0, Lrbm;->b:Lomh;

    .line 330
    .line 331
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v0

    .line 335
    check-cast v0, Ljava/lang/Boolean;

    .line 336
    .line 337
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 338
    .line 339
    .line 340
    move-result v0

    .line 341
    if-eqz v0, :cond_1

    .line 342
    .line 343
    sget-object v0, Lqgi;->a:Lqgi;

    .line 344
    .line 345
    if-ne p0, v0, :cond_1

    .line 346
    .line 347
    move v1, v3

    .line 348
    :cond_1
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 349
    .line 350
    .line 351
    move-result-object v0

    .line 352
    :goto_1
    return-object v0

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
