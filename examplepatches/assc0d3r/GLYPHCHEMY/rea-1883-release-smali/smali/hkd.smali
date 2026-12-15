.class public final Lhkd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpvx;
.implements Lpvv;


# instance fields
.field public final a:Lhkf;

.field public b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

.field public final c:Lpvz;

.field public d:Ljava/lang/String;

.field public final e:Lmtr;

.field private f:Z

.field private final g:Loki;


# direct methods
.method public constructor <init>(Loki;Lpvz;Lhkf;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lhkd;->f:Z

    .line 6
    .line 7
    new-instance v0, Lmtr;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    invoke-direct {v0, p0, v1}, Lmtr;-><init>(Lhkd;I)V

    .line 11
    .line 12
    .line 13
    iput-object v0, p0, Lhkd;->e:Lmtr;

    .line 14
    .line 15
    iput-object p1, p0, Lhkd;->g:Loki;

    .line 16
    .line 17
    iput-object p2, p0, Lhkd;->c:Lpvz;

    .line 18
    .line 19
    iput-object p3, p0, Lhkd;->a:Lhkf;

    .line 20
    .line 21
    sget-object p1, Lqge;->b:Lqge;

    .line 22
    .line 23
    sget-object p3, Lqgi;->a:Lqgi;

    .line 24
    .line 25
    invoke-interface {p2, p1, p3, p0}, Lpvz;->m(Lqge;Lqgi;Lpvx;)V

    .line 26
    .line 27
    .line 28
    sget-object v1, Lqge;->d:Lqge;

    .line 29
    .line 30
    invoke-interface {p2, v1, p3, p0}, Lpvz;->m(Lqge;Lqgi;Lpvx;)V

    .line 31
    .line 32
    .line 33
    check-cast p2, Lpwo;

    .line 34
    .line 35
    const v2, 0x7f0b04fe

    .line 36
    .line 37
    .line 38
    invoke-virtual {p2, p1, p3, v2, p0}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 39
    .line 40
    .line 41
    invoke-virtual {p2, v1, p3, v2, p0}, Lpwo;->z(Lqge;Lqgi;ILpvv;)Z

    .line 42
    .line 43
    .line 44
    const-class p0, Lhkg;

    .line 45
    .line 46
    sget-object p1, Lnqi;->b:Lnqi;

    .line 47
    .line 48
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 49
    .line 50
    .line 51
    move-result-object p2

    .line 52
    invoke-virtual {p2, v0, p0, p1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 53
    .line 54
    .line 55
    return-void
.end method

.method private final l()Z
    .locals 7

    .line 1
    iget-object v0, p0, Lhkd;->c:Lpvz;

    .line 2
    .line 3
    sget-object v1, Lqgi;->a:Lqgi;

    .line 4
    .line 5
    sget-object v4, Lpvy;->a:Lpvy;

    .line 6
    .line 7
    const/4 v5, 0x1

    .line 8
    const/4 v6, 0x0

    .line 9
    const v2, 0x7f0b04fe

    .line 10
    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    invoke-interface/range {v0 .. v6}, Lpvz;->p(Lqgi;IZLpvy;ZZ)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method


# virtual methods
.method public final synthetic a(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic d(Lqgi;Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic e(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lqgi;Landroid/view/View;Z)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-boolean p1, p0, Lhkd;->f:Z

    .line 3
    .line 4
    iget-object p2, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 5
    .line 6
    if-eqz p2, :cond_0

    .line 7
    .line 8
    invoke-virtual {p2}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->getVisibility()I

    .line 9
    .line 10
    .line 11
    move-result p2

    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0, p1}, Lhkd;->j(Z)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final g(Lqgi;Landroid/view/View;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, p1, p2, v0}, Lhkd;->f(Lqgi;Landroid/view/View;Z)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0}, Lhkd;->h()V

    .line 6
    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    iput-object p1, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 10
    .line 11
    return-void
.end method

.method public final gw(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    const/4 p1, 0x1

    .line 2
    iput-boolean p1, p0, Lhkd;->f:Z

    .line 3
    .line 4
    invoke-virtual {p0}, Lhkd;->k()Z

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final synthetic gx(Lqge;Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final h()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->removeAllViews()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lhkd;->d:Ljava/lang/String;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final synthetic i(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final j(Z)V
    .locals 6

    .line 1
    iget-object v0, p0, Lhkd;->c:Lpvz;

    .line 2
    .line 3
    sget-object v1, Lqgi;->a:Lqgi;

    .line 4
    .line 5
    const/4 v3, 0x0

    .line 6
    const/4 v4, 0x0

    .line 7
    const v2, 0x7f0b04fe

    .line 8
    .line 9
    .line 10
    move v5, p1

    .line 11
    invoke-interface/range {v0 .. v5}, Lpvz;->g(Lqgi;IZZZ)Z

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final k()Z
    .locals 11

    .line 1
    iget-boolean v0, p0, Lhkd;->f:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_c

    .line 5
    .line 6
    iget-object v0, p0, Lhkd;->a:Lhkf;

    .line 7
    .line 8
    iget-object v2, p0, Lhkd;->g:Loki;

    .line 9
    .line 10
    invoke-virtual {v2}, Loki;->j()Landroid/content/Context;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    invoke-virtual {v0, v3}, Lhkf;->a(Landroid/content/Context;)Loyl;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    if-eqz v3, :cond_b

    .line 19
    .line 20
    invoke-virtual {v2}, Loki;->j()Landroid/content/Context;

    .line 21
    .line 22
    .line 23
    move-result-object v4

    .line 24
    invoke-static {v4}, Lskm;->i(Landroid/content/Context;)Z

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-nez v4, :cond_b

    .line 29
    .line 30
    iget-object v4, p0, Lhkd;->d:Ljava/lang/String;

    .line 31
    .line 32
    iget-object v5, v3, Loyl;->g:Ljava/lang/String;

    .line 33
    .line 34
    invoke-static {v4, v5}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 35
    .line 36
    .line 37
    move-result v4

    .line 38
    const/4 v5, 0x1

    .line 39
    if-eqz v4, :cond_0

    .line 40
    .line 41
    iget-object v4, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 42
    .line 43
    if-eqz v4, :cond_0

    .line 44
    .line 45
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->isShown()Z

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    if-nez v4, :cond_a

    .line 50
    .line 51
    :cond_0
    iget-object v4, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 52
    .line 53
    if-nez v4, :cond_1

    .line 54
    .line 55
    iget-object v4, p0, Lhkd;->c:Lpvz;

    .line 56
    .line 57
    sget-object v6, Lqgi;->a:Lqgi;

    .line 58
    .line 59
    invoke-interface {v4, v6}, Lpvz;->a(Lqgi;)Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    instance-of v6, v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 64
    .line 65
    if-eqz v6, :cond_1

    .line 66
    .line 67
    check-cast v4, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 68
    .line 69
    const v6, 0x7f0b04fe

    .line 70
    .line 71
    .line 72
    invoke-virtual {v4, v6, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->B(IZ)Landroid/view/View;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    check-cast v4, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 77
    .line 78
    iput-object v4, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 79
    .line 80
    :cond_1
    iget-object v4, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 81
    .line 82
    if-eqz v4, :cond_c

    .line 83
    .line 84
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->removeAllViews()V

    .line 85
    .line 86
    .line 87
    invoke-virtual {v2}, Loki;->dB()Lmrd;

    .line 88
    .line 89
    .line 90
    move-result-object v2

    .line 91
    sget-boolean v6, Lmqs;->a:Z

    .line 92
    .line 93
    if-eqz v6, :cond_3

    .line 94
    .line 95
    iget v6, v3, Loyl;->j:I

    .line 96
    .line 97
    if-eqz v6, :cond_2

    .line 98
    .line 99
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->getContext()Landroid/content/Context;

    .line 100
    .line 101
    .line 102
    move-result-object v7

    .line 103
    invoke-virtual {v7, v6}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    goto :goto_0

    .line 108
    :cond_2
    iget-object v6, v3, Loyl;->i:Ljava/lang/CharSequence;

    .line 109
    .line 110
    :goto_0
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 111
    .line 112
    .line 113
    move-result v7

    .line 114
    if-nez v7, :cond_5

    .line 115
    .line 116
    invoke-virtual {v4, v5}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->setAccessibilityLiveRegion(I)V

    .line 117
    .line 118
    .line 119
    invoke-interface {v2, v6}, Lmrd;->b(Ljava/lang/CharSequence;)Ljava/lang/CharSequence;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    invoke-virtual {v4, v2}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 124
    .line 125
    .line 126
    goto :goto_1

    .line 127
    :cond_3
    iget v6, v3, Loyl;->j:I

    .line 128
    .line 129
    if-eqz v6, :cond_4

    .line 130
    .line 131
    invoke-interface {v2, v6}, Lmrd;->a(I)Lycb;

    .line 132
    .line 133
    .line 134
    goto :goto_1

    .line 135
    :cond_4
    iget-object v6, v3, Loyl;->i:Ljava/lang/CharSequence;

    .line 136
    .line 137
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 138
    .line 139
    .line 140
    move-result v7

    .line 141
    if-nez v7, :cond_5

    .line 142
    .line 143
    invoke-interface {v2, v6}, Lmrd;->x(Ljava/lang/CharSequence;)V

    .line 144
    .line 145
    .line 146
    :cond_5
    :goto_1
    iget-object v2, v3, Loyl;->f:Lj$/time/Instant;

    .line 147
    .line 148
    sget-object v6, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 149
    .line 150
    invoke-virtual {v2, v6}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 151
    .line 152
    .line 153
    move-result v6

    .line 154
    if-nez v6, :cond_6

    .line 155
    .line 156
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    :cond_6
    new-instance v6, Loyj;

    .line 161
    .line 162
    invoke-direct {v6, v3}, Loyj;-><init>(Loyl;)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {v6, v2}, Loyj;->c(Lj$/time/Instant;)V

    .line 166
    .line 167
    .line 168
    invoke-virtual {v6, v5}, Loyj;->b(Z)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v6}, Loyj;->a()Loyl;

    .line 172
    .line 173
    .line 174
    move-result-object v2

    .line 175
    invoke-virtual {v0, v2}, Lhkf;->c(Loyl;)V

    .line 176
    .line 177
    .line 178
    iget-object v0, v2, Loyl;->g:Ljava/lang/String;

    .line 179
    .line 180
    iput-object v0, p0, Lhkd;->d:Ljava/lang/String;

    .line 181
    .line 182
    new-instance v6, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 183
    .line 184
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->getContext()Landroid/content/Context;

    .line 185
    .line 186
    .line 187
    move-result-object v7

    .line 188
    invoke-direct {v6, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;-><init>(Landroid/content/Context;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 192
    .line 193
    .line 194
    move-result-object v7

    .line 195
    const/4 v8, -0x2

    .line 196
    const/4 v9, -0x1

    .line 197
    if-nez v7, :cond_7

    .line 198
    .line 199
    new-instance v7, Landroid/view/ViewGroup$LayoutParams;

    .line 200
    .line 201
    invoke-direct {v7, v8, v9}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 202
    .line 203
    .line 204
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 205
    .line 206
    .line 207
    goto :goto_2

    .line 208
    :cond_7
    iput v8, v7, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 209
    .line 210
    iput v9, v7, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 211
    .line 212
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->requestLayout()V

    .line 213
    .line 214
    .line 215
    :goto_2
    invoke-virtual {v6, v5}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setFocusableInTouchMode(Z)V

    .line 216
    .line 217
    .line 218
    invoke-virtual {v6, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setSelected(Z)V

    .line 219
    .line 220
    .line 221
    invoke-virtual {v6, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPressed(Z)V

    .line 222
    .line 223
    .line 224
    invoke-virtual {v6, v1, v1, v1, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->setPadding(IIII)V

    .line 225
    .line 226
    .line 227
    iget-object v7, v4, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->a:Ltqj;

    .line 228
    .line 229
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->n(Ltqj;)V

    .line 230
    .line 231
    .line 232
    iget-object v7, v4, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->b:Lwsj;

    .line 233
    .line 234
    iput-object v7, v6, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->c:Lwsj;

    .line 235
    .line 236
    iget v7, v4, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->c:F

    .line 237
    .line 238
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->o(F)V

    .line 239
    .line 240
    .line 241
    iget-boolean v7, v4, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->d:Z

    .line 242
    .line 243
    invoke-virtual {v6, v7}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->m(Z)V

    .line 244
    .line 245
    .line 246
    new-instance v7, Lqea;

    .line 247
    .line 248
    invoke-direct {v7}, Lqea;-><init>()V

    .line 249
    .line 250
    .line 251
    sget-object v8, Lqdz;->a:Lqdz;

    .line 252
    .line 253
    iput-object v8, v7, Lqea;->a:Lqdz;

    .line 254
    .line 255
    new-instance v8, Lhke;

    .line 256
    .line 257
    invoke-direct {v8, v0}, Lhke;-><init>(Ljava/lang/String;)V

    .line 258
    .line 259
    .line 260
    const/16 v0, -0x2748

    .line 261
    .line 262
    const/4 v10, 0x0

    .line 263
    invoke-virtual {v7, v0, v10, v8}, Lqea;->n(ILqex;Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    invoke-virtual {v7}, Lqea;->b()Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 267
    .line 268
    .line 269
    move-result-object v0

    .line 270
    if-eqz v0, :cond_8

    .line 271
    .line 272
    new-instance v7, Lqgs;

    .line 273
    .line 274
    invoke-direct {v7}, Lqgs;-><init>()V

    .line 275
    .line 276
    .line 277
    invoke-virtual {v7, v0}, Lqgs;->q(Lcom/google/android/libraries/inputmethod/metadata/ActionDef;)V

    .line 278
    .line 279
    .line 280
    iget-object v0, v2, Loyl;->i:Ljava/lang/CharSequence;

    .line 281
    .line 282
    invoke-virtual {v7, v1, v0}, Lqgs;->j(ILjava/lang/CharSequence;)V

    .line 283
    .line 284
    .line 285
    const v0, 0x7f0b03c6

    .line 286
    .line 287
    .line 288
    invoke-virtual {v7, v0, v1}, Lqgs;->z(II)V

    .line 289
    .line 290
    .line 291
    const v0, 0x7f0e075b

    .line 292
    .line 293
    .line 294
    iput v0, v7, Lqgs;->h:I

    .line 295
    .line 296
    invoke-virtual {v7}, Lqgs;->b()Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 297
    .line 298
    .line 299
    move-result-object v10

    .line 300
    :cond_8
    const-wide/16 v0, 0x0

    .line 301
    .line 302
    invoke-virtual {v6, v10, v0, v1}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->s(Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;J)Z

    .line 303
    .line 304
    .line 305
    invoke-virtual {v4, v6}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->addView(Landroid/view/View;)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getImportantForAccessibility()I

    .line 309
    .line 310
    .line 311
    move-result v0

    .line 312
    const/4 v1, 0x2

    .line 313
    if-eq v0, v1, :cond_9

    .line 314
    .line 315
    invoke-virtual {v4}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->getContentDescription()Ljava/lang/CharSequence;

    .line 316
    .line 317
    .line 318
    move-result-object v0

    .line 319
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getContentDescription()Ljava/lang/CharSequence;

    .line 320
    .line 321
    .line 322
    move-result-object v2

    .line 323
    invoke-static {v0, v2}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 324
    .line 325
    .line 326
    move-result v0

    .line 327
    if-eqz v0, :cond_9

    .line 328
    .line 329
    invoke-virtual {v4, v1}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->setImportantForAccessibility(I)V

    .line 330
    .line 331
    .line 332
    :cond_9
    invoke-virtual {v6}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 333
    .line 334
    .line 335
    move-result-object v0

    .line 336
    iput v9, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 337
    .line 338
    invoke-direct {p0}, Lhkd;->l()Z

    .line 339
    .line 340
    .line 341
    move-result v1

    .line 342
    if-eqz v1, :cond_c

    .line 343
    .line 344
    iget-object p0, v3, Loyl;->d:Ljava/lang/Runnable;

    .line 345
    .line 346
    if-eqz p0, :cond_c

    .line 347
    .line 348
    invoke-interface {p0}, Ljava/lang/Runnable;->run()V

    .line 349
    .line 350
    .line 351
    :cond_a
    move v1, v5

    .line 352
    goto :goto_3

    .line 353
    :cond_b
    invoke-virtual {p0}, Lhkd;->h()V

    .line 354
    .line 355
    .line 356
    :cond_c
    :goto_3
    return v1
.end method

.method public final synthetic o()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic p()Landroid/animation/Animator;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final s()V
    .locals 1

    .line 1
    iget-object v0, p0, Lhkd;->b:Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/hint/notice/NoticeHolderView;->getChildCount()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-lez v0, :cond_0

    .line 10
    .line 11
    invoke-direct {p0}, Lhkd;->l()Z

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method
