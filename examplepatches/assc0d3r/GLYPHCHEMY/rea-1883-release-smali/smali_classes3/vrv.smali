.class public final Lvrv;
.super Landroid/widget/LinearLayout;
.source "PG"


# instance fields
.field public a:[Z

.field public b:Ljava/lang/String;

.field public c:Lvru;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Landroid/widget/LinearLayout;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x1

    .line 5
    invoke-virtual {p0, p1}, Lvrv;->setOrientation(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Labfn;[Z)V
    .locals 8

    .line 1
    if-nez p2, :cond_1

    .line 2
    .line 3
    iget-object p2, p1, Labfn;->c:Laben;

    .line 4
    .line 5
    if-nez p2, :cond_0

    .line 6
    .line 7
    sget-object p2, Laben;->a:Laben;

    .line 8
    .line 9
    :cond_0
    iget-object p2, p2, Laben;->b:Laaxu;

    .line 10
    .line 11
    invoke-interface {p2}, Laaxu;->size()I

    .line 12
    .line 13
    .line 14
    move-result p2

    .line 15
    new-array p2, p2, [Z

    .line 16
    .line 17
    iput-object p2, p0, Lvrv;->a:[Z

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    iput-object p2, p0, Lvrv;->a:[Z

    .line 21
    .line 22
    :goto_0
    iget-object p1, p1, Labfn;->c:Laben;

    .line 23
    .line 24
    if-nez p1, :cond_2

    .line 25
    .line 26
    sget-object p1, Laben;->a:Laben;

    .line 27
    .line 28
    :cond_2
    iget-object p1, p1, Laben;->b:Laaxu;

    .line 29
    .line 30
    const/4 p2, 0x0

    .line 31
    move v2, p2

    .line 32
    :goto_1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-ge v2, v0, :cond_7

    .line 37
    .line 38
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Labem;

    .line 43
    .line 44
    iget v0, v0, Labem;->c:I

    .line 45
    .line 46
    invoke-static {v0}, La;->aw(I)I

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    const v1, 0x7f0b293a

    .line 51
    .line 52
    .line 53
    const/4 v3, 0x1

    .line 54
    if-eqz v0, :cond_3

    .line 55
    .line 56
    const/4 v4, 0x4

    .line 57
    if-ne v0, v4, :cond_3

    .line 58
    .line 59
    invoke-virtual {p0}, Lvrv;->getContext()Landroid/content/Context;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    invoke-static {v0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    const v4, 0x7f0e07c9

    .line 68
    .line 69
    .line 70
    invoke-virtual {v0, v4, p0, v3}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 71
    .line 72
    .line 73
    invoke-virtual {p0, v2}, Lvrv;->getChildAt(I)Landroid/view/View;

    .line 74
    .line 75
    .line 76
    move-result-object v0

    .line 77
    check-cast v0, Landroid/widget/LinearLayout;

    .line 78
    .line 79
    invoke-virtual {v0, v1}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    check-cast v1, Landroid/widget/CheckBox;

    .line 84
    .line 85
    invoke-virtual {p0}, Lvrv;->getResources()Landroid/content/res/Resources;

    .line 86
    .line 87
    .line 88
    move-result-object v4

    .line 89
    const v5, 0x7f1410e6

    .line 90
    .line 91
    .line 92
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    invoke-virtual {v1, v4}, Landroid/widget/CheckBox;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 97
    .line 98
    .line 99
    iget-object v4, p0, Lvrv;->a:[Z

    .line 100
    .line 101
    aget-boolean v4, v4, v2

    .line 102
    .line 103
    invoke-virtual {v1, v4}, Landroid/widget/CheckBox;->setChecked(Z)V

    .line 104
    .line 105
    .line 106
    new-instance v4, Lvrt;

    .line 107
    .line 108
    invoke-direct {v4, p0, v2}, Lvrt;-><init>(Lvrv;I)V

    .line 109
    .line 110
    .line 111
    invoke-virtual {v1, v4}, Landroid/widget/CheckBox;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V

    .line 112
    .line 113
    .line 114
    const-string v4, "OtherPleaseSpecify"

    .line 115
    .line 116
    invoke-virtual {v1, v4}, Landroid/widget/CheckBox;->setTag(Ljava/lang/Object;)V

    .line 117
    .line 118
    .line 119
    const v4, 0x7f0b293e

    .line 120
    .line 121
    .line 122
    invoke-virtual {v0, v4}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 123
    .line 124
    .line 125
    move-result-object v4

    .line 126
    check-cast v4, Landroid/widget/EditText;

    .line 127
    .line 128
    const v5, 0x7f0b2a04

    .line 129
    .line 130
    .line 131
    invoke-virtual {v0, v5}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 132
    .line 133
    .line 134
    move-result-object v5

    .line 135
    check-cast v5, Landroid/widget/TextView;

    .line 136
    .line 137
    invoke-static {v4, v5}, Lswj;->o(Landroid/widget/EditText;Landroid/widget/TextView;)V

    .line 138
    .line 139
    .line 140
    const v5, 0x7f0b293f

    .line 141
    .line 142
    .line 143
    invoke-virtual {v0, v5}, Landroid/widget/LinearLayout;->findViewById(I)Landroid/view/View;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    new-instance v5, Lvsn;

    .line 148
    .line 149
    invoke-direct {v5, v1, v0, v4, v3}, Lvsn;-><init>(Landroid/widget/CheckBox;Landroid/view/View;Landroid/widget/EditText;I)V

    .line 150
    .line 151
    .line 152
    invoke-virtual {v0, v5}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 153
    .line 154
    .line 155
    new-instance v0, Lvsy;

    .line 156
    .line 157
    invoke-direct {v0, p0, v2, v1, v3}, Lvsy;-><init>(Lvrv;ILandroid/widget/CheckBox;I)V

    .line 158
    .line 159
    .line 160
    invoke-virtual {v4, v0}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 161
    .line 162
    .line 163
    new-instance v0, Lvsx;

    .line 164
    .line 165
    const/4 v5, 0x1

    .line 166
    move-object v3, v1

    .line 167
    move-object v1, p0

    .line 168
    invoke-direct/range {v0 .. v5}, Lvsx;-><init>(Lvrv;ILandroid/widget/CheckBox;Landroid/widget/EditText;I)V

    .line 169
    .line 170
    .line 171
    invoke-virtual {v4, v0}, Landroid/widget/EditText;->setOnFocusChangeListener(Landroid/view/View$OnFocusChangeListener;)V

    .line 172
    .line 173
    .line 174
    sget-object v0, Lvri;->c:Lswj;

    .line 175
    .line 176
    invoke-virtual {p0}, Lvrv;->getContext()Landroid/content/Context;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    sget-object v1, Labxt;->a:Labxt;

    .line 181
    .line 182
    iget-object v1, v1, Labxt;->b:Labxu;

    .line 183
    .line 184
    sget-object v1, Labxu;->a:Lveg;

    .line 185
    .line 186
    invoke-virtual {v1, v0}, Lveg;->k(Landroid/content/Context;)Z

    .line 187
    .line 188
    .line 189
    move-result v0

    .line 190
    if-eqz v0, :cond_6

    .line 191
    .line 192
    invoke-virtual {v4, p2}, Landroid/widget/EditText;->setFocusable(Z)V

    .line 193
    .line 194
    .line 195
    new-instance v0, Lviy;

    .line 196
    .line 197
    const/16 v1, 0xa

    .line 198
    .line 199
    invoke-direct {v0, v4, v1}, Lviy;-><init>(Ljava/lang/Object;I)V

    .line 200
    .line 201
    .line 202
    const-wide/16 v5, 0x1f4

    .line 203
    .line 204
    invoke-virtual {v4, v0, v5, v6}, Landroid/widget/EditText;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 205
    .line 206
    .line 207
    goto :goto_3

    .line 208
    :cond_3
    iget-object v0, p0, Lvrv;->a:[Z

    .line 209
    .line 210
    aget-boolean v0, v0, v2

    .line 211
    .line 212
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 213
    .line 214
    .line 215
    move-result-object v4

    .line 216
    check-cast v4, Labem;

    .line 217
    .line 218
    iget v4, v4, Labem;->c:I

    .line 219
    .line 220
    invoke-static {v4}, La;->aw(I)I

    .line 221
    .line 222
    .line 223
    move-result v4

    .line 224
    if-nez v4, :cond_4

    .line 225
    .line 226
    move v4, v3

    .line 227
    :cond_4
    const/4 v5, 0x5

    .line 228
    if-ne v4, v5, :cond_5

    .line 229
    .line 230
    const-string v4, "NoneOfTheAbove"

    .line 231
    .line 232
    goto :goto_2

    .line 233
    :cond_5
    const/4 v4, 0x0

    .line 234
    :goto_2
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object v5

    .line 238
    check-cast v5, Labem;

    .line 239
    .line 240
    iget-object v5, v5, Labem;->e:Ljava/lang/String;

    .line 241
    .line 242
    invoke-virtual {p0}, Lvrv;->getContext()Landroid/content/Context;

    .line 243
    .line 244
    .line 245
    move-result-object v6

    .line 246
    invoke-static {v6}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 247
    .line 248
    .line 249
    move-result-object v6

    .line 250
    const v7, 0x7f0e07c8

    .line 251
    .line 252
    .line 253
    invoke-virtual {v6, v7, p0, v3}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 254
    .line 255
    .line 256
    invoke-virtual {p0, v2}, Lvrv;->getChildAt(I)Landroid/view/View;

    .line 257
    .line 258
    .line 259
    move-result-object v3

    .line 260
    check-cast v3, Landroid/widget/FrameLayout;

    .line 261
    .line 262
    invoke-virtual {v3, v1}, Landroid/widget/FrameLayout;->findViewById(I)Landroid/view/View;

    .line 263
    .line 264
    .line 265
    move-result-object v1

    .line 266
    check-cast v1, Landroid/widget/CheckBox;

    .line 267
    .line 268
    invoke-virtual {v1, v5}, Landroid/widget/CheckBox;->setText(Ljava/lang/CharSequence;)V

    .line 269
    .line 270
    .line 271
    invoke-virtual {v1, v5}, Landroid/widget/CheckBox;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 272
    .line 273
    .line 274
    invoke-virtual {v1, v0}, Landroid/widget/CheckBox;->setChecked(Z)V

    .line 275
    .line 276
    .line 277
    new-instance v0, Lvrt;

    .line 278
    .line 279
    invoke-direct {v0, p0, v2}, Lvrt;-><init>(Lvrv;I)V

    .line 280
    .line 281
    .line 282
    invoke-virtual {v1, v0}, Landroid/widget/CheckBox;->setOnCheckedChangeListener(Landroid/widget/CompoundButton$OnCheckedChangeListener;)V

    .line 283
    .line 284
    .line 285
    new-instance v0, Lrao;

    .line 286
    .line 287
    const/16 v5, 0xc

    .line 288
    .line 289
    invoke-direct {v0, v1, v5}, Lrao;-><init>(Ljava/lang/Object;I)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {v3, v0}, Landroid/widget/FrameLayout;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 293
    .line 294
    .line 295
    if-eqz v4, :cond_6

    .line 296
    .line 297
    invoke-virtual {v1, v4}, Landroid/widget/CheckBox;->setTag(Ljava/lang/Object;)V

    .line 298
    .line 299
    .line 300
    :cond_6
    :goto_3
    add-int/lit8 v2, v2, 0x1

    .line 301
    .line 302
    goto/16 :goto_1

    .line 303
    .line 304
    :cond_7
    return-void
.end method
