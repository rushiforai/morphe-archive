.class public final synthetic Lfco;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcgi;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfco;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfco;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final i(Ljava/lang/Object;)Z
    .locals 8

    .line 1
    iget v0, p0, Lfco;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_c

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eq v0, v1, :cond_a

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    const/4 v4, 0x0

    .line 11
    if-eq v0, v3, :cond_8

    .line 12
    .line 13
    const/4 v3, 0x3

    .line 14
    if-eq v0, v3, :cond_2

    .line 15
    .line 16
    check-cast p1, Ljava/lang/Boolean;

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 19
    .line 20
    .line 21
    move-result p1

    .line 22
    iget-object p0, p0, Lfco;->a:Ljava/lang/Object;

    .line 23
    .line 24
    if-eqz p1, :cond_0

    .line 25
    .line 26
    move-object v0, p0

    .line 27
    check-cast v0, Lihf;

    .line 28
    .line 29
    iget v3, v0, Lihf;->i:I

    .line 30
    .line 31
    add-int/2addr v3, v1

    .line 32
    iget v4, v0, Lihf;->h:I

    .line 33
    .line 34
    if-le v3, v4, :cond_0

    .line 35
    .line 36
    iget-object p0, v0, Lihf;->b:Landroidx/preference/PreferenceGroup;

    .line 37
    .line 38
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    new-array v0, v1, [Ljava/lang/Object;

    .line 43
    .line 44
    aput-object p1, v0, v2

    .line 45
    .line 46
    iget-object p0, p0, Landroidx/preference/Preference;->j:Landroid/content/Context;

    .line 47
    .line 48
    const p1, 0x7f140c29

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0, p1, v0}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    invoke-static {p0, v2, p1, v1}, Lnrp;->ak(Landroid/content/Context;ILjava/lang/CharSequence;Z)V

    .line 56
    .line 57
    .line 58
    goto/16 :goto_5

    .line 59
    .line 60
    :cond_0
    check-cast p0, Lihf;

    .line 61
    .line 62
    iput-boolean v1, p0, Lihf;->f:Z

    .line 63
    .line 64
    if-eqz p1, :cond_1

    .line 65
    .line 66
    iget p1, p0, Lihf;->i:I

    .line 67
    .line 68
    add-int/2addr p1, v1

    .line 69
    goto :goto_0

    .line 70
    :cond_1
    iget p1, p0, Lihf;->i:I

    .line 71
    .line 72
    add-int/lit8 p1, p1, -0x1

    .line 73
    .line 74
    :goto_0
    iput p1, p0, Lihf;->i:I

    .line 75
    .line 76
    return v1

    .line 77
    :cond_2
    check-cast p1, Lpho;

    .line 78
    .line 79
    if-eqz p1, :cond_b

    .line 80
    .line 81
    iget-object p0, p0, Lfco;->a:Ljava/lang/Object;

    .line 82
    .line 83
    move-object v0, p0

    .line 84
    check-cast v0, Lac;

    .line 85
    .line 86
    iget v3, v0, Lac;->h:I

    .line 87
    .line 88
    const/4 v5, 0x7

    .line 89
    if-lt v3, v5, :cond_b

    .line 90
    .line 91
    move-object v3, p0

    .line 92
    check-cast v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;

    .line 93
    .line 94
    iget-object v5, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->as:Ljava/util/List;

    .line 95
    .line 96
    invoke-interface {v5}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 97
    .line 98
    .line 99
    move-result-object v5

    .line 100
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 101
    .line 102
    .line 103
    move-result v6

    .line 104
    if-eqz v6, :cond_4

    .line 105
    .line 106
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v6

    .line 110
    check-cast v6, Ligq;

    .line 111
    .line 112
    iget-object v7, v6, Ligq;->a:Lpho;

    .line 113
    .line 114
    invoke-virtual {v7, p1}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 115
    .line 116
    .line 117
    move-result v7

    .line 118
    if-eqz v7, :cond_3

    .line 119
    .line 120
    move-object v4, v6

    .line 121
    goto :goto_2

    .line 122
    :cond_3
    goto :goto_1

    .line 123
    :cond_4
    :goto_2
    if-eqz v4, :cond_b

    .line 124
    .line 125
    iget-boolean p1, v4, Ligq;->c:Z

    .line 126
    .line 127
    if-eqz p1, :cond_6

    .line 128
    .line 129
    iget-boolean p1, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->an:Z

    .line 130
    .line 131
    if-nez p1, :cond_5

    .line 132
    .line 133
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aK()I

    .line 134
    .line 135
    .line 136
    move-result p1

    .line 137
    if-ne p1, v1, :cond_5

    .line 138
    .line 139
    invoke-virtual {v0}, Lac;->x()Landroid/content/Context;

    .line 140
    .line 141
    .line 142
    move-result-object p0

    .line 143
    const p1, 0x7f1411e5

    .line 144
    .line 145
    .line 146
    new-array v0, v2, [Ljava/lang/Object;

    .line 147
    .line 148
    invoke-static {p0, v2, p1, v0}, Lnrp;->aj(Landroid/content/Context;II[Ljava/lang/Object;)V

    .line 149
    .line 150
    .line 151
    goto/16 :goto_5

    .line 152
    .line 153
    :cond_5
    iput-boolean v2, v4, Ligq;->c:Z

    .line 154
    .line 155
    goto :goto_3

    .line 156
    :cond_6
    iput-boolean v1, v4, Ligq;->c:Z

    .line 157
    .line 158
    :goto_3
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aU()V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aV()V

    .line 162
    .line 163
    .line 164
    check-cast p0, Lcgs;

    .line 165
    .line 166
    invoke-virtual {p0}, Lcgs;->n()Landroidx/preference/PreferenceScreen;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    invoke-virtual {p0}, Landroidx/preference/PreferenceGroup;->k()I

    .line 171
    .line 172
    .line 173
    move-result p1

    .line 174
    :goto_4
    add-int/lit8 p1, p1, -0x1

    .line 175
    .line 176
    iget v0, v3, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->at:I

    .line 177
    .line 178
    if-lt p1, v0, :cond_7

    .line 179
    .line 180
    invoke-virtual {p0, p1}, Landroidx/preference/PreferenceGroup;->o(I)Landroidx/preference/Preference;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    invoke-virtual {p0, v0}, Landroidx/preference/PreferenceGroup;->ao(Landroidx/preference/Preference;)V

    .line 185
    .line 186
    .line 187
    goto :goto_4

    .line 188
    :cond_7
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/languageselection/preference/LanguageSpecificSettingFragment;->aP()V

    .line 189
    .line 190
    .line 191
    return v1

    .line 192
    :cond_8
    check-cast p1, Ljava/lang/Boolean;

    .line 193
    .line 194
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 195
    .line 196
    .line 197
    move-result p1

    .line 198
    const-string v0, "updateVoiceDonationPreference"

    .line 199
    .line 200
    const-string v1, "com/google/android/apps/inputmethod/libs/voiceime/VoiceDonationPromoManager"

    .line 201
    .line 202
    const-string v3, "VoiceDonationPromoManager.java"

    .line 203
    .line 204
    if-eqz p1, :cond_9

    .line 205
    .line 206
    iget-object p0, p0, Lfco;->a:Ljava/lang/Object;

    .line 207
    .line 208
    sget-object p1, Lkrd;->a:Lxhg;

    .line 209
    .line 210
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 211
    .line 212
    .line 213
    move-result-object p1

    .line 214
    check-cast p1, Lxhd;

    .line 215
    .line 216
    const/16 v5, 0x148

    .line 217
    .line 218
    invoke-interface {p1, v1, v0, v5, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 219
    .line 220
    .line 221
    move-result-object p1

    .line 222
    check-cast p1, Lxhd;

    .line 223
    .line 224
    const-string v0, "user toggles the voice donation setting"

    .line 225
    .line 226
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 227
    .line 228
    .line 229
    check-cast p0, Landroid/content/Context;

    .line 230
    .line 231
    invoke-static {p0, v4, v2}, Lkrd;->k(Landroid/content/Context;Lsmi;Z)V

    .line 232
    .line 233
    .line 234
    goto :goto_5

    .line 235
    :cond_9
    sget-object p0, Lkrd;->a:Lxhg;

    .line 236
    .line 237
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    check-cast p0, Lxhd;

    .line 242
    .line 243
    const/16 p1, 0x14b

    .line 244
    .line 245
    invoke-interface {p0, v1, v0, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 246
    .line 247
    .line 248
    move-result-object p0

    .line 249
    check-cast p0, Lxhd;

    .line 250
    .line 251
    const-string p1, "user opt-out voice donation"

    .line 252
    .line 253
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 254
    .line 255
    .line 256
    invoke-static {}, Laakf;->l()Lpho;

    .line 257
    .line 258
    .line 259
    move-result-object p0

    .line 260
    if-eqz p0, :cond_b

    .line 261
    .line 262
    invoke-interface {p0}, Lpho;->a()Landroid/content/Context;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    invoke-static {p0, v2}, Lkqd;->a(Landroid/content/Context;Z)Lycb;

    .line 267
    .line 268
    .line 269
    move-result-object p1

    .line 270
    new-instance v0, Ljap;

    .line 271
    .line 272
    const/16 v1, 0xc

    .line 273
    .line 274
    invoke-direct {v0, p0, v1}, Ljap;-><init>(Landroid/content/Context;I)V

    .line 275
    .line 276
    .line 277
    sget-object p0, Lnqi;->b:Lnqi;

    .line 278
    .line 279
    invoke-static {p1, v0, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 280
    .line 281
    .line 282
    goto :goto_5

    .line 283
    :cond_a
    check-cast p1, Ljava/lang/Boolean;

    .line 284
    .line 285
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 286
    .line 287
    .line 288
    move-result p1

    .line 289
    if-eqz p1, :cond_d

    .line 290
    .line 291
    iget-object p0, p0, Lfco;->a:Ljava/lang/Object;

    .line 292
    .line 293
    check-cast p0, Landroid/content/Context;

    .line 294
    .line 295
    invoke-static {p0}, Lftd;->j(Landroid/content/Context;)Z

    .line 296
    .line 297
    .line 298
    move-result p1

    .line 299
    if-eqz p1, :cond_d

    .line 300
    .line 301
    invoke-static {p0}, Lftd;->h(Landroid/content/Context;)V

    .line 302
    .line 303
    .line 304
    :cond_b
    :goto_5
    move v1, v2

    .line 305
    goto :goto_6

    .line 306
    :cond_c
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 307
    .line 308
    if-eqz v0, :cond_d

    .line 309
    .line 310
    check-cast p1, Ljava/lang/Boolean;

    .line 311
    .line 312
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 313
    .line 314
    .line 315
    move-result p1

    .line 316
    if-nez p1, :cond_d

    .line 317
    .line 318
    iget-object p0, p0, Lfco;->a:Ljava/lang/Object;

    .line 319
    .line 320
    sget-object p1, Ltli;->a:Lxhg;

    .line 321
    .line 322
    check-cast p0, Landroid/content/Context;

    .line 323
    .line 324
    invoke-static {p0}, Lswn;->e(Landroid/content/Context;)V

    .line 325
    .line 326
    .line 327
    :cond_d
    :goto_6
    return v1
.end method
