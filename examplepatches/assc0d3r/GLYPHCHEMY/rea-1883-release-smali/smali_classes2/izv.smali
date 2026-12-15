.class public final Lizv;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;

.field private static final b:Lrfe;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/ContentSuggestionFeatureConfig"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lizv;->a:Lxhg;

    .line 8
    .line 9
    sget-object v0, Ljas;->b:Lomh;

    .line 10
    .line 11
    invoke-static {v0}, Lrfe;->a(Lomh;)Lrfe;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lizv;->b:Lrfe;

    .line 16
    .line 17
    return-void
.end method

.method public static a(Landroid/content/Context;)I
    .locals 2

    .line 1
    const v0, 0x7f0400dd

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-static {p0, v0, v1}, Lslw;->j(Landroid/content/Context;II)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static b(Landroid/content/Context;)Z
    .locals 1

    .line 1
    sget-object v0, Lhaa;->a:Lhaa;

    .line 2
    .line 3
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-class v0, Lcom/google/android/apps/inputmethod/libs/expression/extension/IEmojiKitchenBrowseExtension;

    .line 8
    .line 9
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->l(Ljava/lang/Class;)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public static c(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)Z
    .locals 7

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->z()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const v1, 0x7f0400a0

    .line 10
    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-static {p0, v1, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    mul-int/lit8 p0, p0, 0x3

    .line 18
    .line 19
    if-ge v0, p0, :cond_0

    .line 20
    .line 21
    const/4 v2, 0x1

    .line 22
    :cond_0
    if-eqz v2, :cond_1

    .line 23
    .line 24
    sget-object v1, Lizv;->a:Lxhg;

    .line 25
    .line 26
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    check-cast v1, Lxhd;

    .line 31
    .line 32
    const/16 v3, 0x6e

    .line 33
    .line 34
    const-string v4, "ContentSuggestionFeatureConfig.java"

    .line 35
    .line 36
    const-string v5, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/ContentSuggestionFeatureConfig"

    .line 37
    .line 38
    const-string v6, "isKeyboardHeightLimited"

    .line 39
    .line 40
    invoke-interface {v1, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Lxhd;

    .line 45
    .line 46
    const-string v3, "Emoji Kitchen is disabled due to height limitations: bodyHeight=%s; minHeight=%s"

    .line 47
    .line 48
    invoke-interface {v1, v3, v0, p0}, Lxhd;->z(Ljava/lang/String;II)V

    .line 49
    .line 50
    .line 51
    :cond_1
    return v2
.end method

.method public static d()Z
    .locals 1

    .line 1
    invoke-static {}, Lriw;->f()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Loaq;->g()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Loaq;->b()Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-nez v0, :cond_0

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v0, 0x1

    .line 22
    :goto_0
    return v0
.end method

.method public static e(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;Landroid/view/inputmethod/EditorInfo;Lqhw;ZZ)Z
    .locals 7

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lnvz;->a(Landroid/content/Context;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    const-string v2, "shouldDisplayContentSuggestions"

    .line 10
    .line 11
    const-string v3, "com/google/android/apps/inputmethod/libs/search/contentsuggestion/ContentSuggestionFeatureConfig"

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    const/4 v5, 0x0

    .line 15
    const-string v6, "ContentSuggestionFeatureConfig.java"

    .line 16
    .line 17
    if-nez v1, :cond_0

    .line 18
    .line 19
    sget-object p0, Lgyq;->q:Lgyq;

    .line 20
    .line 21
    new-array p1, v4, [Ljava/lang/Object;

    .line 22
    .line 23
    sget-object p3, Lgyh;->a:Lgyh;

    .line 24
    .line 25
    aput-object p3, p1, v5

    .line 26
    .line 27
    invoke-interface {p2, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    sget-object p0, Lizv;->a:Lxhg;

    .line 31
    .line 32
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    check-cast p0, Lxhd;

    .line 37
    .line 38
    const/16 p1, 0x28

    .line 39
    .line 40
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lxhd;

    .line 45
    .line 46
    const-string p1, "Emoji Kitchen is not enabled."

    .line 47
    .line 48
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    goto/16 :goto_0

    .line 52
    .line 53
    :cond_0
    invoke-static {v0, p1}, Lodi;->aa(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    if-eqz v1, :cond_1

    .line 58
    .line 59
    sget-object p0, Lgyq;->q:Lgyq;

    .line 60
    .line 61
    new-array p1, v4, [Ljava/lang/Object;

    .line 62
    .line 63
    sget-object p3, Lgyh;->h:Lgyh;

    .line 64
    .line 65
    aput-object p3, p1, v5

    .line 66
    .line 67
    invoke-interface {p2, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    sget-object p0, Lizv;->a:Lxhg;

    .line 71
    .line 72
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    check-cast p0, Lxhd;

    .line 77
    .line 78
    const/16 p1, 0x2f

    .line 79
    .line 80
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Lxhd;

    .line 85
    .line 86
    const-string p1, "Emoji Kitchen is enabled in visual editor field."

    .line 87
    .line 88
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    return v4

    .line 92
    :cond_1
    if-eqz p3, :cond_2

    .line 93
    .line 94
    sget-object p0, Lgyq;->q:Lgyq;

    .line 95
    .line 96
    new-array p1, v4, [Ljava/lang/Object;

    .line 97
    .line 98
    sget-object p3, Lgyh;->b:Lgyh;

    .line 99
    .line 100
    aput-object p3, p1, v5

    .line 101
    .line 102
    invoke-interface {p2, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    sget-object p0, Lizv;->a:Lxhg;

    .line 106
    .line 107
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    check-cast p0, Lxhd;

    .line 112
    .line 113
    const/16 p1, 0x36

    .line 114
    .line 115
    invoke-interface {p0, v3, v2, p1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Lxhd;

    .line 120
    .line 121
    const-string p1, "Emoji Kitchen is disabled in full-screen mode because committed images are not visible"

    .line 122
    .line 123
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 124
    .line 125
    .line 126
    goto/16 :goto_0

    .line 127
    .line 128
    :cond_2
    sget-object p3, Lizv;->b:Lrfe;

    .line 129
    .line 130
    invoke-static {p3, p1}, Lodi;->y(Lrfe;Landroid/view/inputmethod/EditorInfo;)Z

    .line 131
    .line 132
    .line 133
    move-result p3

    .line 134
    if-nez p3, :cond_3

    .line 135
    .line 136
    sget-object p0, Lgyq;->q:Lgyq;

    .line 137
    .line 138
    new-array p3, v4, [Ljava/lang/Object;

    .line 139
    .line 140
    sget-object p4, Lgyh;->c:Lgyh;

    .line 141
    .line 142
    aput-object p4, p3, v5

    .line 143
    .line 144
    invoke-interface {p2, p0, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    sget-object p0, Lizv;->a:Lxhg;

    .line 148
    .line 149
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object p0

    .line 153
    check-cast p0, Lxhd;

    .line 154
    .line 155
    const/16 p2, 0x3e

    .line 156
    .line 157
    invoke-interface {p0, v3, v2, p2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object p0

    .line 161
    check-cast p0, Lxhd;

    .line 162
    .line 163
    iget-object p1, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 164
    .line 165
    const-string p2, "Emoji Kitchen is not allowed by the editor: %s"

    .line 166
    .line 167
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    goto/16 :goto_0

    .line 171
    .line 172
    :cond_3
    const-string p3, "image/png"

    .line 173
    .line 174
    invoke-static {p1, p3}, Lodi;->r(Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;)Z

    .line 175
    .line 176
    .line 177
    move-result p3

    .line 178
    if-eqz p3, :cond_7

    .line 179
    .line 180
    const p1, 0x7f0400c2

    .line 181
    .line 182
    .line 183
    invoke-static {v0, p1}, Lslw;->k(Landroid/content/Context;I)I

    .line 184
    .line 185
    .line 186
    move-result p1

    .line 187
    const p3, 0x7f17087c

    .line 188
    .line 189
    .line 190
    if-eq p1, p3, :cond_4

    .line 191
    .line 192
    const p3, 0x7f17087a

    .line 193
    .line 194
    .line 195
    if-eq p1, p3, :cond_6

    .line 196
    .line 197
    const p3, 0x7f170879

    .line 198
    .line 199
    .line 200
    if-eq p1, p3, :cond_6

    .line 201
    .line 202
    const p3, 0x7f17087b

    .line 203
    .line 204
    .line 205
    if-eq p1, p3, :cond_4

    .line 206
    .line 207
    const-string p1, "Unknown R.attr.EmojiKeyboardDef value"

    .line 208
    .line 209
    invoke-static {v5, p1}, Lskj;->j(ZLjava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    :cond_4
    if-nez p4, :cond_5

    .line 213
    .line 214
    invoke-static {p0}, Lizv;->c(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)Z

    .line 215
    .line 216
    .line 217
    move-result p0

    .line 218
    if-eqz p0, :cond_5

    .line 219
    .line 220
    sget-object p0, Lgyq;->q:Lgyq;

    .line 221
    .line 222
    new-array p1, v4, [Ljava/lang/Object;

    .line 223
    .line 224
    sget-object p3, Lgyh;->e:Lgyh;

    .line 225
    .line 226
    aput-object p3, p1, v5

    .line 227
    .line 228
    invoke-interface {p2, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 229
    .line 230
    .line 231
    goto :goto_0

    .line 232
    :cond_5
    sget-object p0, Lgyq;->q:Lgyq;

    .line 233
    .line 234
    new-array p1, v4, [Ljava/lang/Object;

    .line 235
    .line 236
    sget-object p3, Lgyh;->g:Lgyh;

    .line 237
    .line 238
    aput-object p3, p1, v5

    .line 239
    .line 240
    invoke-interface {p2, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 241
    .line 242
    .line 243
    goto :goto_1

    .line 244
    :cond_6
    sget-object p0, Lgyq;->q:Lgyq;

    .line 245
    .line 246
    new-array p1, v4, [Ljava/lang/Object;

    .line 247
    .line 248
    sget-object p3, Lgyh;->f:Lgyh;

    .line 249
    .line 250
    aput-object p3, p1, v5

    .line 251
    .line 252
    invoke-interface {p2, p0, p1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 253
    .line 254
    .line 255
    goto :goto_1

    .line 256
    :cond_7
    sget-object p0, Lgyq;->q:Lgyq;

    .line 257
    .line 258
    new-array p3, v4, [Ljava/lang/Object;

    .line 259
    .line 260
    sget-object p4, Lgyh;->d:Lgyh;

    .line 261
    .line 262
    aput-object p4, p3, v5

    .line 263
    .line 264
    invoke-interface {p2, p0, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 265
    .line 266
    .line 267
    sget-object p0, Lizv;->a:Lxhg;

    .line 268
    .line 269
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 270
    .line 271
    .line 272
    move-result-object p0

    .line 273
    check-cast p0, Lxhd;

    .line 274
    .line 275
    const/16 p2, 0x46

    .line 276
    .line 277
    invoke-interface {p0, v3, v2, p2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 278
    .line 279
    .line 280
    move-result-object p0

    .line 281
    check-cast p0, Lxhd;

    .line 282
    .line 283
    iget-object p2, p1, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 284
    .line 285
    invoke-static {p1}, Lodi;->o(Landroid/view/inputmethod/EditorInfo;)Ljava/util/List;

    .line 286
    .line 287
    .line 288
    move-result-object p1

    .line 289
    const-string p3, "Emoji Kitchen is not supported by the editor: packageName=%s contentMimeTypes=%s"

    .line 290
    .line 291
    invoke-interface {p0, p3, p2, p1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 292
    .line 293
    .line 294
    :goto_0
    move v4, v5

    .line 295
    :goto_1
    return v4
.end method

.method public static f(Lmrd;)Z
    .locals 1

    .line 1
    sget-object v0, Ljas;->o:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-static {}, Lskm;->h()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_0

    .line 20
    .line 21
    invoke-interface {p0}, Lmrd;->v()Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_0

    .line 26
    .line 27
    const/4 p0, 0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 p0, 0x0

    .line 30
    :goto_0
    return p0
.end method
