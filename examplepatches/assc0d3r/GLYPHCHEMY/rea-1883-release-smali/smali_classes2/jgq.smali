.class public final synthetic Ljgq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lgpm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Ljgq;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljgq;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(I)V
    .locals 6

    .line 1
    iget v0, p0, Ljgq;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_9

    .line 6
    .line 7
    const-string v3, ""

    .line 8
    .line 9
    const/4 v4, 0x2

    .line 10
    if-eq v0, v2, :cond_5

    .line 11
    .line 12
    if-eq v0, v4, :cond_0

    .line 13
    .line 14
    new-instance v0, Ljuo;

    .line 15
    .line 16
    invoke-direct {v0, v2}, Ljuo;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Ljgq;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Ljto;

    .line 22
    .line 23
    invoke-virtual {p0, p1, v0}, Ljto;->o(ILjava/lang/Runnable;)V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :cond_0
    iget-object p0, p0, Ljgq;->a:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p0, Ljmo;

    .line 30
    .line 31
    iput-boolean v2, p0, Ljmo;->p:Z

    .line 32
    .line 33
    add-int/lit8 p1, p1, -0x1

    .line 34
    .line 35
    if-eqz p1, :cond_4

    .line 36
    .line 37
    if-eq p1, v2, :cond_3

    .line 38
    .line 39
    if-eq p1, v4, :cond_2

    .line 40
    .line 41
    if-eq p1, v1, :cond_1

    .line 42
    .line 43
    iget-object p1, p0, Ljmo;->z:Lmbk;

    .line 44
    .line 45
    invoke-virtual {p1}, Lmbk;->p()V

    .line 46
    .line 47
    .line 48
    sget-object p1, Lxqm;->D:Lxqm;

    .line 49
    .line 50
    invoke-virtual {p0, p1}, Ljmo;->l(Lxqm;)V

    .line 51
    .line 52
    .line 53
    return-void

    .line 54
    :cond_1
    sget-object p1, Lxqm;->N:Lxqm;

    .line 55
    .line 56
    invoke-virtual {p0, p1}, Ljmo;->l(Lxqm;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p0}, Ljmo;->x()V

    .line 60
    .line 61
    .line 62
    return-void

    .line 63
    :cond_2
    iget-object p1, p0, Ljmo;->u:Ljava/lang/String;

    .line 64
    .line 65
    sget-object v0, Lxqm;->P:Lxqm;

    .line 66
    .line 67
    invoke-virtual {p0, p1, v0}, Ljmo;->q(Ljava/lang/String;Lxqm;)V

    .line 68
    .line 69
    .line 70
    return-void

    .line 71
    :cond_3
    sget-object p1, Lxqm;->Q:Lxqm;

    .line 72
    .line 73
    invoke-virtual {p0, v3, p1}, Ljmo;->q(Ljava/lang/String;Lxqm;)V

    .line 74
    .line 75
    .line 76
    return-void

    .line 77
    :cond_4
    sget-object p1, Lxqm;->O:Lxqm;

    .line 78
    .line 79
    invoke-virtual {p0, v3, p1}, Ljmo;->q(Ljava/lang/String;Lxqm;)V

    .line 80
    .line 81
    .line 82
    return-void

    .line 83
    :cond_5
    add-int/lit8 p1, p1, -0x1

    .line 84
    .line 85
    iget-object p0, p0, Ljgq;->a:Ljava/lang/Object;

    .line 86
    .line 87
    if-eqz p1, :cond_8

    .line 88
    .line 89
    if-eq p1, v2, :cond_7

    .line 90
    .line 91
    if-eq p1, v4, :cond_6

    .line 92
    .line 93
    if-ne p1, v1, :cond_c

    .line 94
    .line 95
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 96
    .line 97
    iget-object p1, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->b:Lqhw;

    .line 98
    .line 99
    sget-object v0, Lgyn;->D:Lgyn;

    .line 100
    .line 101
    sget-object v1, Lxqp;->a:Lxqp;

    .line 102
    .line 103
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 104
    .line 105
    .line 106
    move-result-object v1

    .line 107
    invoke-virtual {v1}, Laawz;->O()V

    .line 108
    .line 109
    .line 110
    iget-object v3, v1, Laawz;->b:Laaxe;

    .line 111
    .line 112
    check-cast v3, Lxqp;

    .line 113
    .line 114
    iput v2, v3, Lxqp;->c:I

    .line 115
    .line 116
    iget v5, v3, Lxqp;->b:I

    .line 117
    .line 118
    or-int/2addr v5, v2

    .line 119
    iput v5, v3, Lxqp;->b:I

    .line 120
    .line 121
    sget-object v3, Lxqo;->c:Lxqo;

    .line 122
    .line 123
    invoke-virtual {v1}, Laawz;->O()V

    .line 124
    .line 125
    .line 126
    iget-object v5, v1, Laawz;->b:Laaxe;

    .line 127
    .line 128
    check-cast v5, Lxqp;

    .line 129
    .line 130
    iget v3, v3, Lxqo;->w:I

    .line 131
    .line 132
    iput v3, v5, Lxqp;->d:I

    .line 133
    .line 134
    iget v3, v5, Lxqp;->b:I

    .line 135
    .line 136
    or-int/2addr v3, v4

    .line 137
    iput v3, v5, Lxqp;->b:I

    .line 138
    .line 139
    sget-object v3, Lxqm;->N:Lxqm;

    .line 140
    .line 141
    invoke-virtual {v1}, Laawz;->O()V

    .line 142
    .line 143
    .line 144
    iget-object v4, v1, Laawz;->b:Laaxe;

    .line 145
    .line 146
    check-cast v4, Lxqp;

    .line 147
    .line 148
    iget v3, v3, Lxqm;->T:I

    .line 149
    .line 150
    iput v3, v4, Lxqp;->g:I

    .line 151
    .line 152
    iget v3, v4, Lxqp;->b:I

    .line 153
    .line 154
    or-int/lit8 v3, v3, 0x20

    .line 155
    .line 156
    iput v3, v4, Lxqp;->b:I

    .line 157
    .line 158
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 159
    .line 160
    .line 161
    move-result-object v1

    .line 162
    new-array v2, v2, [Ljava/lang/Object;

    .line 163
    .line 164
    const/4 v3, 0x0

    .line 165
    aput-object v1, v2, v3

    .line 166
    .line 167
    invoke-interface {p1, v0, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->z:Lpnq;

    .line 171
    .line 172
    new-instance p1, Lqey;

    .line 173
    .line 174
    new-instance v0, Lqgf;

    .line 175
    .line 176
    sget-object v1, Lqge;->e:Lqge;

    .line 177
    .line 178
    sget-object v2, Lojw;->c:Lojw;

    .line 179
    .line 180
    const-string v3, "activation_source"

    .line 181
    .line 182
    invoke-static {v3, v2}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    invoke-direct {v0, v1, v2}, Lqgf;-><init>(Lqge;Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    const v1, 0x7fffffff

    .line 190
    .line 191
    .line 192
    const/16 v2, -0x2778

    .line 193
    .line 194
    const/4 v3, 0x0

    .line 195
    invoke-direct {p1, v2, v3, v0, v1}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 196
    .line 197
    .line 198
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 199
    .line 200
    .line 201
    move-result-object p1

    .line 202
    invoke-interface {p0, p1}, Lpnq;->O(Lojj;)V

    .line 203
    .line 204
    .line 205
    goto :goto_0

    .line 206
    :cond_6
    move-object p1, p0

    .line 207
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;

    .line 208
    .line 209
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/search/keyboard/AbstractSearchResultKeyboard;->R()Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object p1

    .line 213
    sget-object v0, Lxqm;->P:Lxqm;

    .line 214
    .line 215
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 216
    .line 217
    invoke-virtual {p0, p1, v0}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->L(Ljava/lang/String;Lxqm;)V

    .line 218
    .line 219
    .line 220
    goto :goto_0

    .line 221
    :cond_7
    sget-object p1, Lxqm;->Q:Lxqm;

    .line 222
    .line 223
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 224
    .line 225
    invoke-virtual {p0, v3, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->L(Ljava/lang/String;Lxqm;)V

    .line 226
    .line 227
    .line 228
    goto :goto_0

    .line 229
    :cond_8
    sget-object p1, Lxqm;->O:Lxqm;

    .line 230
    .line 231
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;

    .line 232
    .line 233
    invoke-virtual {p0, v3, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/search/EmojiSearchResultSimplifiedKeyboard;->L(Ljava/lang/String;Lxqm;)V

    .line 234
    .line 235
    .line 236
    goto :goto_0

    .line 237
    :cond_9
    add-int/lit8 p1, p1, -0x1

    .line 238
    .line 239
    iget-object p0, p0, Ljgq;->a:Ljava/lang/Object;

    .line 240
    .line 241
    if-eqz p1, :cond_b

    .line 242
    .line 243
    if-eq p1, v2, :cond_a

    .line 244
    .line 245
    if-ne p1, v1, :cond_c

    .line 246
    .line 247
    sget-object p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerSimplifiedKeyboard;->a:Lxhg;

    .line 248
    .line 249
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    check-cast p0, Lxhd;

    .line 254
    .line 255
    const/16 p1, 0x22d

    .line 256
    .line 257
    const-string v0, "EmojiPickerSimplifiedKeyboard.java"

    .line 258
    .line 259
    const-string v1, "com/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerSimplifiedKeyboard"

    .line 260
    .line 261
    const-string v2, "displayHeader"

    .line 262
    .line 263
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 264
    .line 265
    .line 266
    move-result-object p0

    .line 267
    check-cast p0, Lxhd;

    .line 268
    .line 269
    const-string p1, "Clicking back icon in emoji picker shouldn\'t happen"

    .line 270
    .line 271
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 272
    .line 273
    .line 274
    goto :goto_0

    .line 275
    :cond_a
    sget-object p1, Lxqm;->Q:Lxqm;

    .line 276
    .line 277
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerSimplifiedKeyboard;

    .line 278
    .line 279
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerSimplifiedKeyboard;->H(Lxqm;)V

    .line 280
    .line 281
    .line 282
    goto :goto_0

    .line 283
    :cond_b
    sget-object p1, Lxqm;->O:Lxqm;

    .line 284
    .line 285
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerSimplifiedKeyboard;

    .line 286
    .line 287
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/search/emoji/standard/EmojiPickerSimplifiedKeyboard;->H(Lxqm;)V

    .line 288
    .line 289
    .line 290
    :cond_c
    :goto_0
    return-void
.end method
