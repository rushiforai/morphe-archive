.class public final synthetic Lfbl;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnClickListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;II)V
    .locals 0

    .line 1
    iput p3, p0, Lfbl;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput p2, p0, Lfbl;->a:I

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/view/View;)V
    .locals 6

    .line 1
    iget v0, p0, Lfbl;->$cid:I

    .line 2
    .line 3
    const/high16 v1, -0x80000000

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x0

    .line 7
    packed-switch v0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast p1, Lcom/google/android/libraries/inputmethod/widgets/PageIndicatorView;

    .line 13
    .line 14
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/widgets/PageIndicatorView;->b:Ljava/util/function/IntConsumer;

    .line 15
    .line 16
    if-eqz p1, :cond_4

    .line 17
    .line 18
    iget p0, p0, Lfbl;->a:I

    .line 19
    .line 20
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/IntConsumer;I)V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :pswitch_0
    const-string p1, "font_size_banner"

    .line 25
    .line 26
    invoke-static {p1, v2, v2}, Loyh;->a(Ljava/lang/String;ZZ)V

    .line 27
    .line 28
    .line 29
    iget p1, p0, Lfbl;->a:I

    .line 30
    .line 31
    sget-object v0, Lqow;->b:Lqow;

    .line 32
    .line 33
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    new-array v1, v2, [Ljava/lang/Object;

    .line 38
    .line 39
    aput-object p1, v1, v3

    .line 40
    .line 41
    iget-object p0, p0, Lfbl;->b:Ljava/lang/Object;

    .line 42
    .line 43
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    return-void

    .line 47
    :pswitch_1
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 48
    .line 49
    check-cast p1, Logo;

    .line 50
    .line 51
    iget-object p1, p1, Logo;->f:Lacjv;

    .line 52
    .line 53
    iget-object p1, p1, Lacjv;->a:Ljava/lang/Object;

    .line 54
    .line 55
    iget p0, p0, Lfbl;->a:I

    .line 56
    .line 57
    invoke-interface {p1, p0}, Logj;->a(I)V

    .line 58
    .line 59
    .line 60
    return-void

    .line 61
    :pswitch_2
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;

    .line 64
    .line 65
    iget-object v0, p1, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->b:Landroid/support/v7/widget/RecyclerView;

    .line 66
    .line 67
    if-eqz v0, :cond_0

    .line 68
    .line 69
    iget p0, p0, Lfbl;->a:I

    .line 70
    .line 71
    invoke-virtual {v0, p0, v3}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 72
    .line 73
    .line 74
    :cond_0
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->l()V

    .line 75
    .line 76
    .line 77
    return-void

    .line 78
    :pswitch_3
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 79
    .line 80
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;

    .line 81
    .line 82
    iget-object v0, p1, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->b:Landroid/support/v7/widget/RecyclerView;

    .line 83
    .line 84
    if-eqz v0, :cond_1

    .line 85
    .line 86
    iget p0, p0, Lfbl;->a:I

    .line 87
    .line 88
    neg-int p0, p0

    .line 89
    invoke-virtual {v0, p0, v3}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 90
    .line 91
    .line 92
    :cond_1
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/search/richsymbol/AccessorySymbolKeyboard;->l()V

    .line 93
    .line 94
    .line 95
    return-void

    .line 96
    :pswitch_4
    iget-object v0, p0, Lfbl;->b:Ljava/lang/Object;

    .line 97
    .line 98
    check-cast v0, Liul;

    .line 99
    .line 100
    iget-object v0, v0, Liul;->b:Lium;

    .line 101
    .line 102
    iget-object v1, v0, Lium;->e:Ljava/util/List;

    .line 103
    .line 104
    iget p0, p0, Lfbl;->a:I

    .line 105
    .line 106
    invoke-interface {v1, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    if-eq p1, v4, :cond_4

    .line 111
    .line 112
    invoke-interface {v1, p0, p1}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    iget-object v1, v0, Lium;->d:Ljava/util/List;

    .line 116
    .line 117
    invoke-interface {v1, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    check-cast v1, Ljava/util/List;

    .line 122
    .line 123
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    if-eqz v4, :cond_3

    .line 132
    .line 133
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v4

    .line 137
    check-cast v4, Landroid/view/View;

    .line 138
    .line 139
    if-ne v4, p1, :cond_2

    .line 140
    .line 141
    move v5, v2

    .line 142
    goto :goto_1

    .line 143
    :cond_2
    move v5, v3

    .line 144
    :goto_1
    invoke-virtual {v4, v5}, Landroid/view/View;->setSelected(Z)V

    .line 145
    .line 146
    .line 147
    goto :goto_0

    .line 148
    :cond_3
    if-nez p0, :cond_4

    .line 149
    .line 150
    invoke-virtual {v0, v3}, Lium;->h(I)V

    .line 151
    .line 152
    .line 153
    return-void

    .line 154
    :pswitch_5
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 155
    .line 156
    check-cast p1, Lhsn;

    .line 157
    .line 158
    iget-object v0, p1, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 159
    .line 160
    invoke-virtual {p1, v0}, Lhsn;->K(Landroid/support/v7/widget/RecyclerView;)Z

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    if-eqz v0, :cond_4

    .line 165
    .line 166
    iget-object p1, p1, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 167
    .line 168
    if-eqz p1, :cond_4

    .line 169
    .line 170
    iget p0, p0, Lfbl;->a:I

    .line 171
    .line 172
    invoke-virtual {p1, p0, v3}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 173
    .line 174
    .line 175
    return-void

    .line 176
    :pswitch_6
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 177
    .line 178
    check-cast p1, Lhsn;

    .line 179
    .line 180
    iget-object v0, p1, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 181
    .line 182
    invoke-virtual {p1, v0}, Lhsn;->I(Landroid/support/v7/widget/RecyclerView;)Z

    .line 183
    .line 184
    .line 185
    move-result v0

    .line 186
    if-eqz v0, :cond_4

    .line 187
    .line 188
    iget-object p1, p1, Lhsn;->x:Landroid/support/v7/widget/RecyclerView;

    .line 189
    .line 190
    if-eqz p1, :cond_4

    .line 191
    .line 192
    iget p0, p0, Lfbl;->a:I

    .line 193
    .line 194
    neg-int p0, p0

    .line 195
    invoke-virtual {p1, p0, v3}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 196
    .line 197
    .line 198
    goto :goto_2

    .line 199
    :pswitch_7
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 200
    .line 201
    check-cast p1, Lhsa;

    .line 202
    .line 203
    iget-object v0, p1, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 204
    .line 205
    invoke-virtual {p1, v0}, Lhsa;->s(Landroid/support/v7/widget/RecyclerView;)Z

    .line 206
    .line 207
    .line 208
    move-result v0

    .line 209
    if-eqz v0, :cond_4

    .line 210
    .line 211
    iget-object p1, p1, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 212
    .line 213
    if-eqz p1, :cond_4

    .line 214
    .line 215
    iget p0, p0, Lfbl;->a:I

    .line 216
    .line 217
    invoke-virtual {p1, p0, v3}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 218
    .line 219
    .line 220
    goto :goto_2

    .line 221
    :pswitch_8
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 222
    .line 223
    check-cast p1, Lhsa;

    .line 224
    .line 225
    iget-object v0, p1, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 226
    .line 227
    invoke-virtual {p1, v0}, Lhsa;->p(Landroid/support/v7/widget/RecyclerView;)Z

    .line 228
    .line 229
    .line 230
    move-result v0

    .line 231
    if-eqz v0, :cond_4

    .line 232
    .line 233
    iget-object p1, p1, Lhsa;->e:Landroid/support/v7/widget/RecyclerView;

    .line 234
    .line 235
    if-eqz p1, :cond_4

    .line 236
    .line 237
    iget p0, p0, Lfbl;->a:I

    .line 238
    .line 239
    neg-int p0, p0

    .line 240
    invoke-virtual {p1, p0, v3}, Landroid/support/v7/widget/RecyclerView;->scrollBy(II)V

    .line 241
    .line 242
    .line 243
    goto :goto_2

    .line 244
    :pswitch_9
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 245
    .line 246
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;

    .line 247
    .line 248
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;->c()Z

    .line 249
    .line 250
    .line 251
    move-result v0

    .line 252
    if-eqz v0, :cond_4

    .line 253
    .line 254
    iget p0, p0, Lfbl;->a:I

    .line 255
    .line 256
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;->a:Landroid/support/v7/widget/RecyclerView;

    .line 257
    .line 258
    invoke-virtual {p1, p0, v3, v1, v3}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 259
    .line 260
    .line 261
    goto :goto_2

    .line 262
    :pswitch_a
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 263
    .line 264
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;

    .line 265
    .line 266
    invoke-virtual {p1}, Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;->b()Z

    .line 267
    .line 268
    .line 269
    move-result v0

    .line 270
    if-eqz v0, :cond_4

    .line 271
    .line 272
    iget p0, p0, Lfbl;->a:I

    .line 273
    .line 274
    iget-object p1, p1, Lcom/google/android/apps/inputmethod/libs/expression/navbar/ScrollableNavigationView;->a:Landroid/support/v7/widget/RecyclerView;

    .line 275
    .line 276
    neg-int p0, p0

    .line 277
    invoke-virtual {p1, p0, v3, v1, v3}, Landroid/support/v7/widget/RecyclerView;->az(IIIZ)V

    .line 278
    .line 279
    .line 280
    goto :goto_2

    .line 281
    :pswitch_b
    iget p1, p0, Lfbl;->a:I

    .line 282
    .line 283
    iget-object p0, p0, Lfbl;->b:Ljava/lang/Object;

    .line 284
    .line 285
    check-cast p0, Lfbs;

    .line 286
    .line 287
    invoke-virtual {p0, p1}, Lfbs;->aD(I)V

    .line 288
    .line 289
    .line 290
    goto :goto_2

    .line 291
    :pswitch_c
    iget-object p1, p0, Lfbl;->b:Ljava/lang/Object;

    .line 292
    .line 293
    check-cast p1, Lfbs;

    .line 294
    .line 295
    iget-object v0, p1, Lfbs;->ai:Ljava/util/ArrayList;

    .line 296
    .line 297
    iget p0, p0, Lfbl;->a:I

    .line 298
    .line 299
    invoke-virtual {v0, p0}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 300
    .line 301
    .line 302
    invoke-virtual {p1}, Lfbs;->aB()V

    .line 303
    .line 304
    .line 305
    :cond_4
    :goto_2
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
