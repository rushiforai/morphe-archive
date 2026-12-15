.class public final Lvta;
.super Landroid/widget/LinearLayout;
.source "PG"


# static fields
.field public static final synthetic b:I

.field private static final c:Lwze;


# instance fields
.field public a:Lvsz;


# direct methods
.method static constructor <clinit>()V
    .locals 10

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    const v1, 0x7f080702

    .line 7
    .line 8
    .line 9
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    const/4 v2, 0x1

    .line 14
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    const v3, 0x7f0806fe

    .line 19
    .line 20
    .line 21
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v3

    .line 25
    const/4 v4, 0x2

    .line 26
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    const v5, 0x7f0806fc

    .line 31
    .line 32
    .line 33
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object v5

    .line 37
    const/4 v6, 0x3

    .line 38
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 39
    .line 40
    .line 41
    move-result-object v6

    .line 42
    const v7, 0x7f0806fa

    .line 43
    .line 44
    .line 45
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 46
    .line 47
    .line 48
    move-result-object v7

    .line 49
    const/4 v8, 0x4

    .line 50
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 51
    .line 52
    .line 53
    move-result-object v8

    .line 54
    const v9, 0x7f080700

    .line 55
    .line 56
    .line 57
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 58
    .line 59
    .line 60
    move-result-object v9

    .line 61
    invoke-static/range {v0 .. v9}, Lwze;->o(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    sput-object v0, Lvta;->c:Lwze;

    .line 66
    .line 67
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    invoke-virtual {p0, p1}, Lvta;->setOrientation(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Labgf;)V
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v6, p1

    .line 4
    .line 5
    iget-object v0, v6, Labgf;->c:Laben;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Laben;->a:Laben;

    .line 10
    .line 11
    :cond_0
    iget-object v0, v0, Laben;->b:Laaxu;

    .line 12
    .line 13
    invoke-interface {v0}, Laaxu;->size()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    new-array v7, v0, [Landroid/view/View;

    .line 18
    .line 19
    iget-object v0, v6, Labgf;->c:Laben;

    .line 20
    .line 21
    if-nez v0, :cond_1

    .line 22
    .line 23
    sget-object v0, Laben;->a:Laben;

    .line 24
    .line 25
    :cond_1
    iget-object v3, v0, Laben;->b:Laaxu;

    .line 26
    .line 27
    iget v0, v6, Labgf;->d:I

    .line 28
    .line 29
    invoke-static {v0}, La;->aw(I)I

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    const/4 v8, 0x4

    .line 34
    const/4 v9, 0x5

    .line 35
    const/4 v10, 0x1

    .line 36
    const/4 v11, 0x0

    .line 37
    if-eqz v2, :cond_2

    .line 38
    .line 39
    if-eq v2, v8, :cond_3

    .line 40
    .line 41
    :cond_2
    invoke-static {v0}, La;->aw(I)I

    .line 42
    .line 43
    .line 44
    move-result v0

    .line 45
    if-eqz v0, :cond_4

    .line 46
    .line 47
    if-ne v0, v9, :cond_4

    .line 48
    .line 49
    :cond_3
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-ne v0, v9, :cond_4

    .line 54
    .line 55
    move v12, v10

    .line 56
    goto :goto_0

    .line 57
    :cond_4
    move v12, v11

    .line 58
    :goto_0
    move v4, v11

    .line 59
    :goto_1
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    if-ge v4, v0, :cond_8

    .line 64
    .line 65
    add-int/lit8 v13, v4, 0x1

    .line 66
    .line 67
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    check-cast v0, Labem;

    .line 72
    .line 73
    iget v0, v0, Labem;->c:I

    .line 74
    .line 75
    invoke-static {v0}, La;->aw(I)I

    .line 76
    .line 77
    .line 78
    move-result v0

    .line 79
    if-eqz v0, :cond_5

    .line 80
    .line 81
    if-ne v0, v8, :cond_5

    .line 82
    .line 83
    invoke-virtual {v1}, Lvta;->getContext()Landroid/content/Context;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    const v2, 0x7f0e07d1

    .line 92
    .line 93
    .line 94
    invoke-virtual {v0, v2, v1, v10}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    check-cast v0, Landroid/widget/LinearLayout;

    .line 99
    .line 100
    const v2, 0x7f0b293e

    .line 101
    .line 102
    .line 103
    invoke-virtual {v0, v2}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 104
    .line 105
    .line 106
    move-result-object v2

    .line 107
    check-cast v2, Landroid/widget/EditText;

    .line 108
    .line 109
    const v5, 0x7f0b2940

    .line 110
    .line 111
    .line 112
    invoke-virtual {v0, v5}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 113
    .line 114
    .line 115
    move-result-object v5

    .line 116
    check-cast v5, Landroid/widget/TextView;

    .line 117
    .line 118
    invoke-static {v2, v5}, Lswj;->o(Landroid/widget/EditText;Landroid/widget/TextView;)V

    .line 119
    .line 120
    .line 121
    const v5, 0x7f0b293f

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0, v5}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    new-instance v5, Lrao;

    .line 129
    .line 130
    const/16 v14, 0x10

    .line 131
    .line 132
    invoke-direct {v5, v2, v14}, Lrao;-><init>(Ljava/lang/Object;I)V

    .line 133
    .line 134
    .line 135
    invoke-virtual {v0, v5}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 136
    .line 137
    .line 138
    new-instance v0, Lvsy;

    .line 139
    .line 140
    invoke-direct {v0, v1, v3, v4, v11}, Lvsy;-><init>(Lvta;Ljava/util/List;II)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v2, v0}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 144
    .line 145
    .line 146
    new-instance v0, Lvsx;

    .line 147
    .line 148
    const/4 v5, 0x0

    .line 149
    invoke-direct/range {v0 .. v5}, Lvsx;-><init>(Lvta;Landroid/widget/EditText;Ljava/util/List;II)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v2, v0}, Landroid/widget/EditText;->setOnFocusChangeListener(Landroid/view/View$OnFocusChangeListener;)V

    .line 153
    .line 154
    .line 155
    aput-object v2, v7, v4

    .line 156
    .line 157
    move-object v2, v7

    .line 158
    goto/16 :goto_4

    .line 159
    .line 160
    :cond_5
    invoke-virtual {v1}, Lvta;->getContext()Landroid/content/Context;

    .line 161
    .line 162
    .line 163
    move-result-object v0

    .line 164
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    const v2, 0x7f0e07d0

    .line 169
    .line 170
    .line 171
    invoke-virtual {v0, v2, v1, v10}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 172
    .line 173
    .line 174
    invoke-virtual {v1}, Lvta;->getChildCount()I

    .line 175
    .line 176
    .line 177
    move-result v0

    .line 178
    add-int/lit8 v0, v0, -0x1

    .line 179
    .line 180
    invoke-virtual {v1, v0}, Lvta;->getChildAt(I)Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v0

    .line 184
    aput-object v0, v7, v4

    .line 185
    .line 186
    const v2, 0x7f0b2939

    .line 187
    .line 188
    .line 189
    invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    check-cast v0, Landroid/widget/TextView;

    .line 194
    .line 195
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 196
    .line 197
    .line 198
    move-result-object v2

    .line 199
    check-cast v2, Labem;

    .line 200
    .line 201
    iget-object v2, v2, Labem;->e:Ljava/lang/String;

    .line 202
    .line 203
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 204
    .line 205
    .line 206
    invoke-interface {v3, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 207
    .line 208
    .line 209
    move-result-object v2

    .line 210
    check-cast v2, Labem;

    .line 211
    .line 212
    iget-object v2, v2, Labem;->e:Ljava/lang/String;

    .line 213
    .line 214
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 215
    .line 216
    .line 217
    aget-object v0, v7, v4

    .line 218
    .line 219
    const v2, 0x7f0b2938

    .line 220
    .line 221
    .line 222
    invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 223
    .line 224
    .line 225
    move-result-object v0

    .line 226
    check-cast v0, Landroid/widget/ImageView;

    .line 227
    .line 228
    if-eqz v12, :cond_7

    .line 229
    .line 230
    iget v2, v6, Labgf;->d:I

    .line 231
    .line 232
    invoke-static {v2}, La;->aw(I)I

    .line 233
    .line 234
    .line 235
    move-result v2

    .line 236
    if-eqz v2, :cond_6

    .line 237
    .line 238
    if-ne v2, v9, :cond_6

    .line 239
    .line 240
    sget-object v2, Lvta;->c:Lwze;

    .line 241
    .line 242
    check-cast v2, Lxei;

    .line 243
    .line 244
    iget v2, v2, Lxei;->d:I

    .line 245
    .line 246
    sub-int/2addr v2, v13

    .line 247
    goto :goto_2

    .line 248
    :cond_6
    move v2, v4

    .line 249
    :goto_2
    sget-object v5, Lvta;->c:Lwze;

    .line 250
    .line 251
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 252
    .line 253
    .line 254
    move-result-object v2

    .line 255
    invoke-virtual {v5, v2}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v2

    .line 259
    check-cast v2, Ljava/lang/Integer;

    .line 260
    .line 261
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 262
    .line 263
    .line 264
    move-result v2

    .line 265
    invoke-virtual {v1}, Lvta;->getContext()Landroid/content/Context;

    .line 266
    .line 267
    .line 268
    move-result-object v5

    .line 269
    invoke-static {v5, v2}, La;->bv(Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 270
    .line 271
    .line 272
    move-result-object v2

    .line 273
    invoke-virtual {v1}, Lvta;->getContext()Landroid/content/Context;

    .line 274
    .line 275
    .line 276
    move-result-object v5

    .line 277
    invoke-virtual {v1}, Lvta;->getContext()Landroid/content/Context;

    .line 278
    .line 279
    .line 280
    move-result-object v14

    .line 281
    const v15, 0x7f060b8d

    .line 282
    .line 283
    .line 284
    invoke-virtual {v14, v15}, Landroid/content/Context;->getColor(I)I

    .line 285
    .line 286
    .line 287
    move-result v14

    .line 288
    invoke-static {v2, v5, v14}, Lswj;->p(Landroid/graphics/drawable/Drawable;Landroid/content/Context;I)Landroid/graphics/drawable/Drawable;

    .line 289
    .line 290
    .line 291
    move-result-object v2

    .line 292
    invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 293
    .line 294
    .line 295
    goto :goto_3

    .line 296
    :cond_7
    const/16 v2, 0x8

    .line 297
    .line 298
    invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 299
    .line 300
    .line 301
    :goto_3
    aget-object v14, v7, v4

    .line 302
    .line 303
    new-instance v0, Lvsw;

    .line 304
    .line 305
    const/4 v5, 0x0

    .line 306
    move-object v2, v7

    .line 307
    invoke-direct/range {v0 .. v5}, Lvsw;-><init>(Lvta;[Landroid/view/View;Ljava/util/List;II)V

    .line 308
    .line 309
    .line 310
    invoke-virtual {v14, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 311
    .line 312
    .line 313
    :goto_4
    move-object/from16 v1, p0

    .line 314
    .line 315
    move-object v7, v2

    .line 316
    move v4, v13

    .line 317
    goto/16 :goto_1

    .line 318
    .line 319
    :cond_8
    return-void
.end method
