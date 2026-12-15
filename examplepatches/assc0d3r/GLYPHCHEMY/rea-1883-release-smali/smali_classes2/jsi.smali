.class public final synthetic Ljsi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyy;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Ljsi;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ljsi;->a:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ljsi;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 6

    .line 1
    iget v0, p0, Ljsi;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x1

    .line 7
    if-eq v0, v2, :cond_4

    .line 8
    .line 9
    const/4 v3, 0x2

    .line 10
    if-eq v0, v3, :cond_3

    .line 11
    .line 12
    const/4 v4, 0x3

    .line 13
    if-eq v0, v4, :cond_2

    .line 14
    .line 15
    const/4 v4, 0x4

    .line 16
    if-eq v0, v4, :cond_1

    .line 17
    .line 18
    iget-object v0, p0, Ljsi;->b:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance v1, Looy;

    .line 21
    .line 22
    iget-object p0, p0, Ljsi;->a:Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v2, 0x7

    .line 25
    const/4 v3, 0x0

    .line 26
    invoke-direct {v1, p0, v0, v2, v3}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 27
    .line 28
    .line 29
    new-instance v2, Lpmp;

    .line 30
    .line 31
    const/16 v4, 0x12

    .line 32
    .line 33
    invoke-direct {v2, v0, v4}, Lpmp;-><init>(Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    new-instance v4, Looy;

    .line 37
    .line 38
    const/16 v5, 0x8

    .line 39
    .line 40
    invoke-direct {v4, p0, v0, v5, v3}, Looy;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 41
    .line 42
    .line 43
    new-instance v0, Loza;

    .line 44
    .line 45
    invoke-direct {v0}, Loza;-><init>()V

    .line 46
    .line 47
    .line 48
    const v3, 0x7f0803f9

    .line 49
    .line 50
    .line 51
    iput v3, v0, Loza;->a:I

    .line 52
    .line 53
    const v3, 0x7f14088e

    .line 54
    .line 55
    .line 56
    iput v3, v0, Loza;->b:I

    .line 57
    .line 58
    const v3, 0x7f14088d

    .line 59
    .line 60
    .line 61
    invoke-virtual {v0, v3, v1}, Loza;->b(ILandroid/view/View$OnClickListener;)V

    .line 62
    .line 63
    .line 64
    check-cast p0, Landroid/content/Context;

    .line 65
    .line 66
    const v1, 0x7f14088c

    .line 67
    .line 68
    .line 69
    invoke-virtual {p0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object p0

    .line 73
    iput-object p0, v0, Loza;->d:Ljava/lang/CharSequence;

    .line 74
    .line 75
    invoke-static {}, Lrjp;->a()Z

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    if-eqz p0, :cond_0

    .line 80
    .line 81
    const p0, 0x7f14088b

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0, p0, v4}, Loza;->c(ILandroid/view/View$OnClickListener;)V

    .line 85
    .line 86
    .line 87
    iput-object v2, v0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 88
    .line 89
    :cond_0
    invoke-virtual {v0, p1}, Loza;->a(Landroid/view/View;)V

    .line 90
    .line 91
    .line 92
    return-void

    .line 93
    :cond_1
    iget-object v0, p0, Ljsi;->a:Ljava/lang/Object;

    .line 94
    .line 95
    check-cast p1, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 96
    .line 97
    move-object v4, v0

    .line 98
    check-cast v4, Lnnz;

    .line 99
    .line 100
    iput-object p1, v4, Lnnz;->c:Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 101
    .line 102
    iget-object p1, v4, Lnnz;->c:Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 103
    .line 104
    invoke-virtual {p1, v2}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->setEnabled(Z)V

    .line 105
    .line 106
    .line 107
    iget-object p1, v4, Lnnz;->c:Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 108
    .line 109
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->d(I)V

    .line 110
    .line 111
    .line 112
    iget-object p1, v4, Lnnz;->c:Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 113
    .line 114
    new-instance v1, Lnme;

    .line 115
    .line 116
    invoke-direct {v1, v0, v3}, Lnme;-><init>(Ljava/lang/Object;I)V

    .line 117
    .line 118
    .line 119
    invoke-virtual {p1, v1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->f(Ljava/lang/Runnable;)V

    .line 120
    .line 121
    .line 122
    iget-object p1, v4, Lnnz;->c:Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 123
    .line 124
    iget-object p0, p0, Ljsi;->b:Ljava/lang/Object;

    .line 125
    .line 126
    check-cast p0, Lnod;

    .line 127
    .line 128
    iget-object v0, p0, Lnod;->d:Landroid/view/View;

    .line 129
    .line 130
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->a(Landroid/view/View;)V

    .line 131
    .line 132
    .line 133
    iget-object p1, v4, Lnnz;->c:Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;

    .line 134
    .line 135
    iget v0, p0, Lnod;->e:I

    .line 136
    .line 137
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->b(I)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->getContext()Landroid/content/Context;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    invoke-virtual {p0, v0}, Lnod;->b(Landroid/content/Context;)Ljava/lang/CharSequence;

    .line 145
    .line 146
    .line 147
    move-result-object v0

    .line 148
    invoke-virtual {p1, v0}, Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;->c(Ljava/lang/CharSequence;)V

    .line 149
    .line 150
    .line 151
    iget-object p0, p0, Lnod;->r:Lnoc;

    .line 152
    .line 153
    invoke-virtual {v4, p1, p0}, Lnnz;->g(Lcom/google/android/libraries/inputmethod/companionwidget/tooltip/WidgetTooltipView;Lnoc;)V

    .line 154
    .line 155
    .line 156
    return-void

    .line 157
    :cond_2
    const v0, 0x7f0b28e5

    .line 158
    .line 159
    .line 160
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    check-cast v0, Landroid/widget/TextView;

    .line 165
    .line 166
    iget-object v1, p0, Ljsi;->b:Ljava/lang/Object;

    .line 167
    .line 168
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 169
    .line 170
    .line 171
    sget-object v0, Ljzt;->c:Lomh;

    .line 172
    .line 173
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object v0

    .line 177
    check-cast v0, Ljava/lang/Boolean;

    .line 178
    .line 179
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 180
    .line 181
    .line 182
    move-result v0

    .line 183
    if-eqz v0, :cond_7

    .line 184
    .line 185
    iget-object p0, p0, Ljsi;->a:Ljava/lang/Object;

    .line 186
    .line 187
    new-instance v0, Ljxe;

    .line 188
    .line 189
    const/16 v1, 0x9

    .line 190
    .line 191
    invoke-direct {v0, p0, v1}, Ljxe;-><init>(Ljava/lang/Object;I)V

    .line 192
    .line 193
    .line 194
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 195
    .line 196
    .line 197
    goto :goto_0

    .line 198
    :cond_3
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 199
    .line 200
    .line 201
    move-result-object v0

    .line 202
    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 203
    .line 204
    iget-object v1, p0, Ljsi;->a:Ljava/lang/Object;

    .line 205
    .line 206
    check-cast v1, Ljuf;

    .line 207
    .line 208
    iget-object v1, v1, Ljuf;->d:Landroid/view/View;

    .line 209
    .line 210
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 211
    .line 212
    .line 213
    move-result v1

    .line 214
    iget v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 215
    .line 216
    sub-int/2addr v1, v2

    .line 217
    iget v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 218
    .line 219
    sub-int/2addr v1, v2

    .line 220
    iput v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 221
    .line 222
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 223
    .line 224
    .line 225
    check-cast p1, Landroid/widget/TextView;

    .line 226
    .line 227
    iget-object p0, p0, Ljsi;->b:Ljava/lang/Object;

    .line 228
    .line 229
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 230
    .line 231
    .line 232
    goto :goto_0

    .line 233
    :cond_4
    iget-object v0, p0, Ljsi;->b:Ljava/lang/Object;

    .line 234
    .line 235
    if-eqz v0, :cond_5

    .line 236
    .line 237
    invoke-interface {v0, p1}, Loyy;->a(Landroid/view/View;)V

    .line 238
    .line 239
    .line 240
    :cond_5
    iget-object p0, p0, Ljsi;->a:Ljava/lang/Object;

    .line 241
    .line 242
    invoke-virtual {p1, v2}, Landroid/view/View;->setEnabled(Z)V

    .line 243
    .line 244
    .line 245
    invoke-virtual {p1, v2}, Landroid/view/View;->setClickable(Z)V

    .line 246
    .line 247
    .line 248
    invoke-virtual {p1, v1}, Landroid/view/View;->setFocusable(Z)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {p1, v1}, Landroid/view/View;->setFocusableInTouchMode(Z)V

    .line 252
    .line 253
    .line 254
    const v0, 0x7f0b0699

    .line 255
    .line 256
    .line 257
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 258
    .line 259
    invoke-virtual {p1, v0, v1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 260
    .line 261
    .line 262
    const v0, 0x7f0b29d5

    .line 263
    .line 264
    .line 265
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 266
    .line 267
    .line 268
    move-result-object p1

    .line 269
    check-cast p1, Landroid/widget/TextView;

    .line 270
    .line 271
    check-cast p0, Lfeo;

    .line 272
    .line 273
    iput-object p1, p0, Lfeo;->b:Landroid/widget/TextView;

    .line 274
    .line 275
    invoke-virtual {p0}, Lfeo;->c()V

    .line 276
    .line 277
    .line 278
    goto :goto_0

    .line 279
    :cond_6
    invoke-virtual {p1}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 280
    .line 281
    .line 282
    move-result-object v0

    .line 283
    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 284
    .line 285
    iget-object v1, p0, Ljsi;->a:Ljava/lang/Object;

    .line 286
    .line 287
    check-cast v1, Ljso;

    .line 288
    .line 289
    iget-object v1, v1, Ljso;->d:Landroid/view/View;

    .line 290
    .line 291
    invoke-virtual {v1}, Landroid/view/View;->getWidth()I

    .line 292
    .line 293
    .line 294
    move-result v1

    .line 295
    iget v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 296
    .line 297
    sub-int/2addr v1, v2

    .line 298
    iget v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 299
    .line 300
    sub-int/2addr v1, v2

    .line 301
    iput v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->width:I

    .line 302
    .line 303
    invoke-virtual {p1, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 304
    .line 305
    .line 306
    check-cast p1, Landroid/widget/TextView;

    .line 307
    .line 308
    iget-object p0, p0, Ljsi;->b:Ljava/lang/Object;

    .line 309
    .line 310
    invoke-virtual {p1, p0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 311
    .line 312
    .line 313
    :cond_7
    :goto_0
    return-void
.end method
