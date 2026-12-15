.class public final Ldpf;
.super Ldom;
.source "PG"


# virtual methods
.method public final a(Landroid/os/Bundle;Ljava/util/Set;)Ldon;
    .locals 6

    .line 1
    const-string p0, "CLIENT_ACTION_PARAMS_KEY"

    .line 2
    .line 3
    const-string v0, "bundle"

    .line 4
    .line 5
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    const-string v0, "CLIENT_ACTION_PARAMS_BUNDLE_KEY"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz v0, :cond_3

    .line 16
    .line 17
    const-string v2, "PARAM_ID"

    .line 18
    .line 19
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 20
    .line 21
    .line 22
    move-result v2

    .line 23
    sget-object v3, Ldpi;->j:Lacwt;

    .line 24
    .line 25
    new-instance v4, Lacub;

    .line 26
    .line 27
    check-cast v3, Lacue;

    .line 28
    .line 29
    invoke-direct {v4, v3}, Lacub;-><init>(Lacue;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    if-eqz v3, :cond_0

    .line 37
    .line 38
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    move-object v5, v3

    .line 43
    check-cast v5, Ldpi;

    .line 44
    .line 45
    iget v5, v5, Ldpi;->k:I

    .line 46
    .line 47
    if-eq v5, v2, :cond_1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    move-object v3, v1

    .line 51
    :cond_1
    check-cast v3, Ldpi;

    .line 52
    .line 53
    if-nez v3, :cond_2

    .line 54
    .line 55
    sget-object v3, Ldpi;->a:Ldpi;

    .line 56
    .line 57
    :cond_2
    invoke-virtual {v3}, Ldpi;->ordinal()I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    packed-switch v2, :pswitch_data_0

    .line 62
    .line 63
    .line 64
    new-instance p0, Lacti;

    .line 65
    .line 66
    invoke-direct {p0}, Lacti;-><init>()V

    .line 67
    .line 68
    .line 69
    throw p0

    .line 70
    :pswitch_0
    sget-object v2, Ldpn;->a:Ldpm;

    .line 71
    .line 72
    goto :goto_1

    .line 73
    :pswitch_1
    sget-object v2, Ldpp;->a:Ldpm;

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :pswitch_2
    sget-object v2, Ldpr;->a:Ldpm;

    .line 77
    .line 78
    goto :goto_1

    .line 79
    :pswitch_3
    sget-object v2, Ldps;->a:Ldpm;

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :pswitch_4
    sget-object v2, Ldpv;->b:Ldpm;

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :pswitch_5
    sget-object v2, Ldpq;->a:Ldpm;

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :pswitch_6
    sget-object v2, Ldpu;->e:Ldpm;

    .line 89
    .line 90
    goto :goto_1

    .line 91
    :pswitch_7
    sget-object v2, Ldpt;->b:Ldpm;

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :pswitch_8
    sget-object v2, Ldpl;->a:Ldpm;

    .line 95
    .line 96
    :goto_1
    invoke-interface {v2, v0}, Ldpj;->a(Landroid/os/Bundle;)Ldpk;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    goto :goto_2

    .line 101
    :cond_3
    move-object v0, v1

    .line 102
    :goto_2
    if-nez v0, :cond_e

    .line 103
    .line 104
    const-class v0, Ldph;

    .line 105
    .line 106
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    invoke-virtual {p1, v2}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 111
    .line 112
    .line 113
    :try_start_0
    invoke-virtual {p1, p0}, Landroid/os/Bundle;->get(Ljava/lang/String;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    if-eqz v2, :cond_5

    .line 118
    .line 119
    instance-of v3, v2, Landroid/os/Bundle;

    .line 120
    .line 121
    if-eqz v3, :cond_4

    .line 122
    .line 123
    check-cast v2, Landroid/os/Bundle;

    .line 124
    .line 125
    invoke-virtual {v0}, Ljava/lang/Class;->getClassLoader()Ljava/lang/ClassLoader;

    .line 126
    .line 127
    .line 128
    move-result-object v3

    .line 129
    invoke-virtual {v2, v3}, Landroid/os/Bundle;->setClassLoader(Ljava/lang/ClassLoader;)V

    .line 130
    .line 131
    .line 132
    invoke-static {v2, p0, v0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    check-cast p0, Ldph;

    .line 137
    .line 138
    goto :goto_3

    .line 139
    :cond_4
    instance-of p0, v2, Ldph;

    .line 140
    .line 141
    if-eqz p0, :cond_5

    .line 142
    .line 143
    move-object p0, v2

    .line 144
    check-cast p0, Ldph;

    .line 145
    .line 146
    goto :goto_3

    .line 147
    :cond_5
    move-object p0, v1

    .line 148
    :goto_3
    if-nez p0, :cond_6

    .line 149
    .line 150
    const-string p0, "bundle.get(CLIENT_ACTION_PARAMS_LEGACY_KEY) is null"

    .line 151
    .line 152
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 153
    .line 154
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 155
    .line 156
    .line 157
    throw v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 158
    :catchall_0
    move-exception p0

    .line 159
    invoke-static {p0}, Lacsp;->O(Ljava/lang/Throwable;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    :cond_6
    invoke-static {p0}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 164
    .line 165
    .line 166
    move-result-object v0

    .line 167
    const-string v2, "ClientActionInsight"

    .line 168
    .line 169
    if-eqz v0, :cond_7

    .line 170
    .line 171
    const-string p0, "Failed to get Legacy ClientActionParams."

    .line 172
    .line 173
    invoke-static {v2, p0, v0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 174
    .line 175
    .line 176
    move-object p0, v1

    .line 177
    :cond_7
    check-cast p0, Ldph;

    .line 178
    .line 179
    if-nez p0, :cond_8

    .line 180
    .line 181
    move-object v0, v1

    .line 182
    goto :goto_5

    .line 183
    :cond_8
    const-string v0, "[parseParcelableParams] Received legacy Parcelable params, converting to Bundle params."

    .line 184
    .line 185
    invoke-static {v2, v0}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 186
    .line 187
    .line 188
    instance-of v0, p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/SharePhotoParams;

    .line 189
    .line 190
    if-eqz v0, :cond_9

    .line 191
    .line 192
    new-instance v0, Ldpt;

    .line 193
    .line 194
    check-cast p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/SharePhotoParams;

    .line 195
    .line 196
    invoke-virtual {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/SharePhotoParams;->getQuery()Ljava/lang/String;

    .line 197
    .line 198
    .line 199
    move-result-object p0

    .line 200
    invoke-direct {v0, p0}, Ldpt;-><init>(Ljava/lang/String;)V

    .line 201
    .line 202
    .line 203
    goto :goto_5

    .line 204
    :cond_9
    instance-of v0, p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;

    .line 205
    .line 206
    if-eqz v0, :cond_a

    .line 207
    .line 208
    new-instance v0, Ldpu;

    .line 209
    .line 210
    check-cast p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;

    .line 211
    .line 212
    invoke-virtual {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;->getClientSessionId()Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v2

    .line 216
    invoke-virtual {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;->getSelectedCardIds()Ljava/util/List;

    .line 217
    .line 218
    .line 219
    move-result-object v3

    .line 220
    invoke-virtual {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;->getLiveDataQueryBundle()Landroid/os/Bundle;

    .line 221
    .line 222
    .line 223
    move-result-object v4

    .line 224
    invoke-virtual {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShowCardsParams;->getLiveDataQueryIntent()Landroid/app/PendingIntent;

    .line 225
    .line 226
    .line 227
    move-result-object p0

    .line 228
    invoke-direct {v0, v2, v3, v4, p0}, Ldpu;-><init>(Ljava/lang/String;Ljava/util/List;Landroid/os/Bundle;Landroid/app/PendingIntent;)V

    .line 229
    .line 230
    .line 231
    goto :goto_5

    .line 232
    :cond_a
    instance-of v0, p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/FullScreenRequestParams;

    .line 233
    .line 234
    if-eqz v0, :cond_b

    .line 235
    .line 236
    new-instance p0, Ldpq;

    .line 237
    .line 238
    invoke-direct {p0}, Ldpq;-><init>()V

    .line 239
    .line 240
    .line 241
    goto :goto_4

    .line 242
    :cond_b
    instance-of v0, p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/TextPasteParams;

    .line 243
    .line 244
    if-eqz v0, :cond_c

    .line 245
    .line 246
    new-instance v0, Ldpv;

    .line 247
    .line 248
    check-cast p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/TextPasteParams;

    .line 249
    .line 250
    invoke-virtual {p0}, Lcom/android/personalcontext/ace/client/prototype/clientaction/TextPasteParams;->getText()Ljava/lang/String;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    invoke-direct {v0, p0}, Ldpv;-><init>(Ljava/lang/String;)V

    .line 255
    .line 256
    .line 257
    goto :goto_5

    .line 258
    :cond_c
    instance-of p0, p0, Lcom/android/personalcontext/ace/client/prototype/clientaction/ShareLiveLocationParams;

    .line 259
    .line 260
    if-eqz p0, :cond_d

    .line 261
    .line 262
    new-instance p0, Ldps;

    .line 263
    .line 264
    invoke-direct {p0}, Ldps;-><init>()V

    .line 265
    .line 266
    .line 267
    goto :goto_4

    .line 268
    :cond_d
    new-instance p0, Ldpl;

    .line 269
    .line 270
    invoke-direct {p0}, Ldpl;-><init>()V

    .line 271
    .line 272
    .line 273
    :goto_4
    move-object v0, p0

    .line 274
    :goto_5
    if-nez v0, :cond_e

    .line 275
    .line 276
    new-instance v0, Ldpl;

    .line 277
    .line 278
    invoke-direct {v0}, Ldpl;-><init>()V

    .line 279
    .line 280
    .line 281
    :cond_e
    const-string p0, "INSIGHT_DISPLAY_DETAILS_KEY"

    .line 282
    .line 283
    const-class v2, Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 284
    .line 285
    invoke-static {p1, p0, v2}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 286
    .line 287
    .line 288
    move-result-object p0

    .line 289
    if-eqz p0, :cond_10

    .line 290
    .line 291
    check-cast p0, Landroid/service/personalcontext/insight/InsightDisplayDetails;

    .line 292
    .line 293
    const-string v2, "INSIGHT_EXTENDED_DETAILS_KEY"

    .line 294
    .line 295
    invoke-virtual {p1, v2}, Landroid/os/Bundle;->getBundle(Ljava/lang/String;)Landroid/os/Bundle;

    .line 296
    .line 297
    .line 298
    move-result-object p1

    .line 299
    if-eqz p1, :cond_f

    .line 300
    .line 301
    new-instance v1, Ldrz;

    .line 302
    .line 303
    const-string v2, "trailing_icon"

    .line 304
    .line 305
    const-class v3, Landroid/graphics/drawable/Icon;

    .line 306
    .line 307
    invoke-static {p1, v2, v3}, Lbon;->t(Landroid/os/Bundle;Ljava/lang/String;Ljava/lang/Class;)Ljava/lang/Object;

    .line 308
    .line 309
    .line 310
    move-result-object p1

    .line 311
    check-cast p1, Landroid/graphics/drawable/Icon;

    .line 312
    .line 313
    invoke-direct {v1, p1}, Ldrz;-><init>(Landroid/graphics/drawable/Icon;)V

    .line 314
    .line 315
    .line 316
    :cond_f
    new-instance p1, Ldpg;

    .line 317
    .line 318
    invoke-direct {p1, v0, p0, v1, p2}, Ldpg;-><init>(Ldpk;Landroid/service/personalcontext/insight/InsightDisplayDetails;Ldrz;Ljava/util/Collection;)V

    .line 319
    .line 320
    .line 321
    return-object p1

    .line 322
    :cond_10
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 323
    .line 324
    const-string p1, "Required value was null."

    .line 325
    .line 326
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 327
    .line 328
    .line 329
    throw p0

    .line 330
    nop

    .line 331
    :pswitch_data_0
    .packed-switch 0x0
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
