.class public final Lrtp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lruw;


# instance fields
.field private final a:Landroid/content/res/ColorStateList;


# direct methods
.method public constructor <init>(Landroid/content/res/ColorStateList;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic b()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic c()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final synthetic d(Landroid/content/Context;)Landroid/graphics/drawable/Drawable;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final e(Landroid/view/View;)V
    .locals 6

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    instance-of v0, p1, Lcom/google/android/material/button/MaterialButton;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    check-cast p1, Lcom/google/android/material/button/MaterialButton;

    .line 9
    .line 10
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 11
    .line 12
    invoke-virtual {p1, p0}, Lcom/google/android/material/button/MaterialButton;->z(Landroid/content/res/ColorStateList;)V

    .line 13
    .line 14
    .line 15
    return-void

    .line 16
    :cond_0
    instance-of v0, p1, Landroidx/cardview/widget/CardView;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    check-cast p1, Landroidx/cardview/widget/CardView;

    .line 21
    .line 22
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 23
    .line 24
    invoke-virtual {p1, p0}, Landroidx/cardview/widget/CardView;->c(Landroid/content/res/ColorStateList;)V

    .line 25
    .line 26
    .line 27
    return-void

    .line 28
    :cond_1
    instance-of v0, p1, Ltoz;

    .line 29
    .line 30
    if-eqz v0, :cond_2

    .line 31
    .line 32
    check-cast p1, Ltoz;

    .line 33
    .line 34
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 35
    .line 36
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    invoke-interface {p1, p0}, Ltoz;->setBackgroundColor(I)V

    .line 41
    .line 42
    .line 43
    return-void

    .line 44
    :cond_2
    instance-of v0, p1, Lwat;

    .line 45
    .line 46
    if-eqz v0, :cond_3

    .line 47
    .line 48
    check-cast p1, Lwat;

    .line 49
    .line 50
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 51
    .line 52
    iget-object v0, p1, Lwat;->a:Lwau;

    .line 53
    .line 54
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    iget v1, v0, Lwau;->f:I

    .line 59
    .line 60
    if-eq v1, p0, :cond_c

    .line 61
    .line 62
    iput p0, v0, Lwau;->f:I

    .line 63
    .line 64
    invoke-virtual {p1}, Lwat;->invalidate()V

    .line 65
    .line 66
    .line 67
    return-void

    .line 68
    :cond_3
    invoke-virtual {p1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 69
    .line 70
    .line 71
    move-result-object v0

    .line 72
    invoke-static {v0}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 73
    .line 74
    .line 75
    move-result-object v1

    .line 76
    if-eqz v1, :cond_c

    .line 77
    .line 78
    instance-of v2, v1, Lrvi;

    .line 79
    .line 80
    const/4 v3, 0x1

    .line 81
    if-eqz v2, :cond_4

    .line 82
    .line 83
    check-cast v1, Lrvi;

    .line 84
    .line 85
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 86
    .line 87
    iget-object p1, v1, Lrvi;->a:Landroid/graphics/drawable/GradientDrawable;

    .line 88
    .line 89
    invoke-virtual {p1, p0}, Landroid/graphics/drawable/GradientDrawable;->setColor(Landroid/content/res/ColorStateList;)V

    .line 90
    .line 91
    .line 92
    iput-boolean v3, v1, Lrvi;->h:Z

    .line 93
    .line 94
    invoke-virtual {v1}, Lrvi;->invalidateSelf()V

    .line 95
    .line 96
    .line 97
    return-void

    .line 98
    :cond_4
    instance-of v2, v1, Lrtk;

    .line 99
    .line 100
    if-eqz v2, :cond_5

    .line 101
    .line 102
    check-cast v1, Lrtk;

    .line 103
    .line 104
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 105
    .line 106
    iget-object p1, v1, Lrtk;->b:Landroid/graphics/drawable/GradientDrawable;

    .line 107
    .line 108
    invoke-virtual {p1, p0}, Landroid/graphics/drawable/GradientDrawable;->setColor(Landroid/content/res/ColorStateList;)V

    .line 109
    .line 110
    .line 111
    iput-boolean v3, v1, Lrtk;->j:Z

    .line 112
    .line 113
    invoke-virtual {v1}, Lrtk;->invalidateSelf()V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :cond_5
    instance-of v2, v1, Landroid/graphics/drawable/RippleDrawable;

    .line 118
    .line 119
    if-eqz v2, :cond_9

    .line 120
    .line 121
    check-cast v1, Landroid/graphics/drawable/RippleDrawable;

    .line 122
    .line 123
    invoke-virtual {p1}, Landroid/view/View;->getTag()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    const/high16 v0, 0x1020000

    .line 128
    .line 129
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/RippleDrawable;->findIndexByLayerId(I)I

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    const/4 v2, -0x1

    .line 134
    if-eq v0, v2, :cond_c

    .line 135
    .line 136
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 137
    .line 138
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->isStateful()Z

    .line 139
    .line 140
    .line 141
    move-result v2

    .line 142
    if-eqz v2, :cond_8

    .line 143
    .line 144
    sget-object v2, Lnih;->b:[I

    .line 145
    .line 146
    const/4 v4, 0x0

    .line 147
    invoke-virtual {p0, v2, v4}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 148
    .line 149
    .line 150
    move-result v2

    .line 151
    sget-object v5, Lruk;->a:[I

    .line 152
    .line 153
    invoke-virtual {p0, v5, v2}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 154
    .line 155
    .line 156
    move-result v5

    .line 157
    if-ne v5, v2, :cond_6

    .line 158
    .line 159
    sget-object v5, Lruk;->e:[I

    .line 160
    .line 161
    invoke-virtual {p0, v5, v2}, Landroid/content/res/ColorStateList;->getColorForState([II)I

    .line 162
    .line 163
    .line 164
    move-result v5

    .line 165
    if-eq v5, v2, :cond_8

    .line 166
    .line 167
    :cond_6
    if-nez p1, :cond_7

    .line 168
    .line 169
    const-string p1, "null"

    .line 170
    .line 171
    :cond_7
    new-array p0, v3, [Ljava/lang/Object;

    .line 172
    .line 173
    aput-object p1, p0, v4

    .line 174
    .line 175
    const-string p1, "Pressed / hovered colors conflict with ripple color. Use RIPPLE_COLOR instead: %s"

    .line 176
    .line 177
    invoke-static {p1, p0}, Lrvl;->l(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    goto :goto_0

    .line 181
    :cond_8
    invoke-virtual {v1}, Landroid/graphics/drawable/RippleDrawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 182
    .line 183
    .line 184
    new-instance p1, Lrtm;

    .line 185
    .line 186
    invoke-virtual {v1, v0}, Landroid/graphics/drawable/RippleDrawable;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 187
    .line 188
    .line 189
    move-result-object v2

    .line 190
    invoke-direct {p1, v2, p0}, Lrtm;-><init>(Landroid/graphics/drawable/Drawable;Landroid/content/res/ColorStateList;)V

    .line 191
    .line 192
    .line 193
    invoke-virtual {v1}, Landroid/graphics/drawable/RippleDrawable;->getState()[I

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    invoke-virtual {p1, p0}, Lrtm;->setState([I)Z

    .line 198
    .line 199
    .line 200
    invoke-virtual {v1, v0, p1}, Landroid/graphics/drawable/RippleDrawable;->setDrawable(ILandroid/graphics/drawable/Drawable;)V

    .line 201
    .line 202
    .line 203
    goto :goto_0

    .line 204
    :cond_9
    instance-of v2, v1, Ltpt;

    .line 205
    .line 206
    if-eqz v2, :cond_b

    .line 207
    .line 208
    check-cast v1, Ltpt;

    .line 209
    .line 210
    if-ne v0, v1, :cond_c

    .line 211
    .line 212
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 213
    .line 214
    iget-object v0, v1, Ltpt;->a:Ltps;

    .line 215
    .line 216
    iget v2, v0, Ltps;->g:I

    .line 217
    .line 218
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 219
    .line 220
    .line 221
    move-result v3

    .line 222
    if-eq v2, v3, :cond_a

    .line 223
    .line 224
    new-instance v2, Ltpt;

    .line 225
    .line 226
    invoke-virtual {v0}, Ltps;->b()Ltpr;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 231
    .line 232
    .line 233
    move-result p0

    .line 234
    invoke-virtual {v0, p0}, Ltpr;->e(I)V

    .line 235
    .line 236
    .line 237
    invoke-virtual {v0}, Ltpr;->a()Ltps;

    .line 238
    .line 239
    .line 240
    move-result-object p0

    .line 241
    invoke-direct {v2, p0}, Ltpt;-><init>(Ltps;)V

    .line 242
    .line 243
    .line 244
    iget p0, v1, Ltpt;->b:F

    .line 245
    .line 246
    invoke-virtual {v2, p0}, Ltpt;->e(F)V

    .line 247
    .line 248
    .line 249
    iget p0, v1, Ltpt;->c:F

    .line 250
    .line 251
    invoke-virtual {v2, p0}, Ltpt;->f(F)V

    .line 252
    .line 253
    .line 254
    move-object v1, v2

    .line 255
    :cond_a
    invoke-virtual {p1, v1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 256
    .line 257
    .line 258
    goto :goto_0

    .line 259
    :cond_b
    const/4 v1, 0x0

    .line 260
    invoke-virtual {p1, v1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 261
    .line 262
    .line 263
    iget-object p0, p0, Lrtp;->a:Landroid/content/res/ColorStateList;

    .line 264
    .line 265
    new-instance v1, Lrtm;

    .line 266
    .line 267
    invoke-direct {v1, v0, p0}, Lrtm;-><init>(Landroid/graphics/drawable/Drawable;Landroid/content/res/ColorStateList;)V

    .line 268
    .line 269
    .line 270
    invoke-virtual {p1, v1}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 271
    .line 272
    .line 273
    :cond_c
    :goto_0
    return-void
.end method
