.class public final synthetic Lfga;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lomf;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcom/android/inputmethod/latin/spellcheck/AndroidSpellCheckerService;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfga;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfga;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 12
    iput p2, p0, Lfga;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfga;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final flagUpdated(Lomh;)V
    .locals 6

    .line 1
    iget v0, p0, Lfga;->$cid:I

    .line 2
    .line 3
    const-string v1, "InputMethodEntryManager.java"

    .line 4
    .line 5
    const-string v2, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    const/4 v4, 0x0

    .line 9
    packed-switch v0, :pswitch_data_0

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lrjd;

    .line 15
    .line 16
    invoke-virtual {p0, p1}, Lrjd;->g(Lomh;)Z

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :pswitch_0
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 21
    .line 22
    check-cast p0, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;

    .line 23
    .line 24
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/preferencewidgets/SystemFontAwareSliderPreference;->ax()V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :pswitch_1
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    check-cast p1, Ljava/lang/String;

    .line 33
    .line 34
    const-class v0, Lcom/google/android/libraries/inputmethod/pksimulator/settings/PkSimulatorToggleActivity;

    .line 35
    .line 36
    invoke-virtual {v0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    invoke-virtual {p1, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 41
    .line 42
    .line 43
    move-result p1

    .line 44
    if-nez p1, :cond_1

    .line 45
    .line 46
    invoke-static {}, Lmtw;->a()Z

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    if-eqz p1, :cond_1

    .line 51
    .line 52
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 53
    .line 54
    check-cast p0, Lqvk;

    .line 55
    .line 56
    invoke-virtual {p0}, Lqvk;->a()V

    .line 57
    .line 58
    .line 59
    return-void

    .line 60
    :pswitch_2
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 61
    .line 62
    new-instance p1, Lvj;

    .line 63
    .line 64
    check-cast p0, Lqdd;

    .line 65
    .line 66
    const/16 v0, 0xa

    .line 67
    .line 68
    invoke-direct {p1, p0, v4, v0}, Lvj;-><init>(Lqdd;Lacvx;I)V

    .line 69
    .line 70
    .line 71
    iget-object p0, p0, Lqdd;->d:Ladci;

    .line 72
    .line 73
    const/4 v0, 0x0

    .line 74
    const/4 v1, 0x3

    .line 75
    invoke-static {p0, v4, v0, p1, v1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :pswitch_3
    sget-object v0, Lpiq;->a:Lxhg;

    .line 80
    .line 81
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    check-cast v0, Lxhd;

    .line 86
    .line 87
    const-string v3, "initialize"

    .line 88
    .line 89
    const/16 v5, 0x21b

    .line 90
    .line 91
    invoke-interface {v0, v2, v3, v5, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    check-cast v0, Lxhd;

    .line 96
    .line 97
    const-string v1, "disabledLanguageVariantTuplesConfigFlag changed, updating disabledLanguageVariantTuples cache and resetting languages"

    .line 98
    .line 99
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    check-cast p1, Ljava/lang/String;

    .line 107
    .line 108
    invoke-static {p1}, Lpiq;->L(Ljava/lang/String;)Lxaf;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p0, Lpiq;

    .line 115
    .line 116
    iput-object p1, p0, Lpiq;->T:Lxaf;

    .line 117
    .line 118
    invoke-virtual {p0, v4, v4}, Lpiq;->ad(Ljava/util/Collection;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    return-void

    .line 122
    :pswitch_4
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 123
    .line 124
    check-cast p0, Lpiq;

    .line 125
    .line 126
    iget-object p1, p0, Lpiq;->j:Lphk;

    .line 127
    .line 128
    invoke-virtual {p1}, Lphk;->a()V

    .line 129
    .line 130
    .line 131
    iget-boolean p1, p0, Lpiq;->y:Z

    .line 132
    .line 133
    if-eqz p1, :cond_1

    .line 134
    .line 135
    iget-object p1, p0, Lpiq;->v:Lphv;

    .line 136
    .line 137
    if-eqz p1, :cond_1

    .line 138
    .line 139
    sget-object p1, Lpiq;->a:Lxhg;

    .line 140
    .line 141
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    check-cast p1, Lxhd;

    .line 146
    .line 147
    const-string v0, "onDefaultLayoutsChanged"

    .line 148
    .line 149
    const/16 v4, 0x27f

    .line 150
    .line 151
    invoke-interface {p1, v2, v0, v4, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    check-cast p1, Lxhd;

    .line 156
    .line 157
    const-string v0, "Reload input method entries on default layouts changed"

    .line 158
    .line 159
    invoke-interface {p1, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {p0}, Lpiq;->O()V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p0}, Lpiq;->K()Lxaf;

    .line 166
    .line 167
    .line 168
    move-result-object p1

    .line 169
    invoke-virtual {p0, p1}, Lpiq;->E(Lxaf;)Lpio;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    invoke-virtual {p0, p1, v3}, Lpiq;->ai(Lpio;Z)V

    .line 174
    .line 175
    .line 176
    return-void

    .line 177
    :pswitch_5
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 178
    .line 179
    invoke-static {}, Lmyx;->t()Lxaf;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    check-cast p0, Lmyx;

    .line 184
    .line 185
    iput-object p1, p0, Lmyx;->m:Lxaf;

    .line 186
    .line 187
    goto :goto_0

    .line 188
    :pswitch_6
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 189
    .line 190
    check-cast p0, Lmwu;

    .line 191
    .line 192
    invoke-virtual {p0}, Lmwu;->m()V

    .line 193
    .line 194
    .line 195
    goto :goto_0

    .line 196
    :pswitch_7
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 197
    .line 198
    check-cast p0, Ljyw;

    .line 199
    .line 200
    iput-boolean v3, p0, Ljyw;->c:Z

    .line 201
    .line 202
    sget-object p1, Ljyu;->h:Lomh;

    .line 203
    .line 204
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object p1

    .line 208
    check-cast p1, Ljava/lang/Boolean;

    .line 209
    .line 210
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 211
    .line 212
    .line 213
    move-result p1

    .line 214
    iput-boolean p1, p0, Ljyw;->d:Z

    .line 215
    .line 216
    goto :goto_0

    .line 217
    :pswitch_8
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 218
    .line 219
    check-cast p0, Lhun;

    .line 220
    .line 221
    invoke-virtual {p0, p1}, Lhun;->j(Lomh;)V

    .line 222
    .line 223
    .line 224
    goto :goto_0

    .line 225
    :pswitch_9
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 226
    .line 227
    check-cast p0, Lhtw;

    .line 228
    .line 229
    iget-object p1, p0, Lhtw;->c:Lmvh;

    .line 230
    .line 231
    if-eqz p1, :cond_1

    .line 232
    .line 233
    iget-object p1, p0, Lhtw;->a:Landroid/content/Context;

    .line 234
    .line 235
    iget-object v0, p0, Lhtw;->b:[I

    .line 236
    .line 237
    invoke-virtual {p0, p1, v0}, Lhtw;->d(Landroid/content/Context;[I)Lmvh;

    .line 238
    .line 239
    .line 240
    move-result-object p1

    .line 241
    iput-object p1, p0, Lhtw;->c:Lmvh;

    .line 242
    .line 243
    iget p1, p0, Lhtw;->j:I

    .line 244
    .line 245
    if-eq p1, v3, :cond_1

    .line 246
    .line 247
    invoke-virtual {p0}, Lhtw;->l()V

    .line 248
    .line 249
    .line 250
    goto :goto_0

    .line 251
    :pswitch_a
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 252
    .line 253
    check-cast p0, Lfsl;

    .line 254
    .line 255
    invoke-virtual {p0, p1}, Lfsl;->p(Lomh;)V

    .line 256
    .line 257
    .line 258
    goto :goto_0

    .line 259
    :pswitch_b
    sget-object p1, Lrhy;->b:Lomh;

    .line 260
    .line 261
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object p1

    .line 265
    check-cast p1, Ljava/lang/Boolean;

    .line 266
    .line 267
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 268
    .line 269
    .line 270
    move-result p1

    .line 271
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 272
    .line 273
    if-eqz p1, :cond_0

    .line 274
    .line 275
    check-cast p0, Lcom/android/inputmethod/latin/spellcheck/AndroidSpellCheckerService;

    .line 276
    .line 277
    iget-object p0, p0, Lcom/android/inputmethod/latin/spellcheck/AndroidSpellCheckerService;->a:Ldky;

    .line 278
    .line 279
    if-eqz p0, :cond_1

    .line 280
    .line 281
    invoke-virtual {p0}, Ldky;->b()V

    .line 282
    .line 283
    .line 284
    goto :goto_0

    .line 285
    :cond_0
    check-cast p0, Lcom/android/inputmethod/latin/spellcheck/AndroidSpellCheckerService;

    .line 286
    .line 287
    iget-object p0, p0, Lcom/android/inputmethod/latin/spellcheck/AndroidSpellCheckerService;->a:Ldky;

    .line 288
    .line 289
    if-eqz p0, :cond_1

    .line 290
    .line 291
    invoke-virtual {p0}, Ldky;->c()V

    .line 292
    .line 293
    .line 294
    goto :goto_0

    .line 295
    :pswitch_c
    iget-object p0, p0, Lfga;->a:Ljava/lang/Object;

    .line 296
    .line 297
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 298
    .line 299
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->e()V

    .line 300
    .line 301
    .line 302
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->invalidate()V

    .line 303
    .line 304
    .line 305
    :cond_1
    :goto_0
    return-void

    .line 306
    nop

    .line 307
    :pswitch_data_0
    .packed-switch 0x0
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
