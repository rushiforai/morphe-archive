.class public final synthetic Lhoc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loyy;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lhoc;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;)V
    .locals 7

    .line 1
    iget p0, p0, Lhoc;->$cid:I

    .line 2
    .line 3
    if-eqz p0, :cond_4

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_2

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq p0, v1, :cond_1

    .line 10
    .line 11
    const p0, 0x7f0b2a2d

    .line 12
    .line 13
    .line 14
    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    new-instance v1, Lkhb;

    .line 19
    .line 20
    const/16 v2, 0x8

    .line 21
    .line 22
    invoke-direct {v1, v2}, Lkhb;-><init>(I)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 26
    .line 27
    .line 28
    const p0, 0x7f0b2a57

    .line 29
    .line 30
    .line 31
    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;

    .line 36
    .line 37
    sget-object v1, Lndf;->a:Lomh;

    .line 38
    .line 39
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v1

    .line 43
    check-cast v1, Ljava/lang/Boolean;

    .line 44
    .line 45
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eq v0, v1, :cond_0

    .line 50
    .line 51
    const v0, 0x7f140a79

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    const v0, 0x7f140a77

    .line 56
    .line 57
    .line 58
    :goto_0
    new-instance v1, Lksg;

    .line 59
    .line 60
    invoke-direct {v1, p1, v0}, Lksg;-><init>(Landroid/view/View;I)V

    .line 61
    .line 62
    .line 63
    iput-object v1, p0, Lcom/google/android/libraries/inputmethod/widgets/text/LinkableTextView;->a:Ltrk;

    .line 64
    .line 65
    return-void

    .line 66
    :cond_1
    sget-object p0, Lkqw;->a:Lj$/time/Duration;

    .line 67
    .line 68
    new-instance p0, Loza;

    .line 69
    .line 70
    invoke-direct {p0}, Loza;-><init>()V

    .line 71
    .line 72
    .line 73
    const v0, 0x7f14169f

    .line 74
    .line 75
    .line 76
    iput v0, p0, Loza;->b:I

    .line 77
    .line 78
    new-instance v0, Lfep;

    .line 79
    .line 80
    const/16 v1, 0x14

    .line 81
    .line 82
    invoke-direct {v0, v1}, Lfep;-><init>(I)V

    .line 83
    .line 84
    .line 85
    iput-object v0, p0, Loza;->i:Landroid/view/View$OnClickListener;

    .line 86
    .line 87
    invoke-virtual {p0, p1}, Loza;->a(Landroid/view/View;)V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :cond_2
    sget-object p0, Lhjr;->a:Lxhg;

    .line 92
    .line 93
    const p0, 0x7f0b29d5

    .line 94
    .line 95
    .line 96
    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Landroid/widget/TextView;

    .line 101
    .line 102
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 107
    .line 108
    .line 109
    move-result-object v1

    .line 110
    const v2, 0x7f04018b

    .line 111
    .line 112
    .line 113
    filled-new-array {v2}, [I

    .line 114
    .line 115
    .line 116
    move-result-object v2

    .line 117
    invoke-virtual {v1, v2}, Landroid/content/res/Resources$Theme;->obtainStyledAttributes([I)Landroid/content/res/TypedArray;

    .line 118
    .line 119
    .line 120
    move-result-object v1

    .line 121
    const/4 v2, 0x0

    .line 122
    invoke-virtual {v1, v2}, Landroid/content/res/TypedArray;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 123
    .line 124
    .line 125
    move-result-object v3

    .line 126
    invoke-virtual {v1}, Landroid/content/res/TypedArray;->recycle()V

    .line 127
    .line 128
    .line 129
    if-nez v3, :cond_3

    .line 130
    .line 131
    sget-object p0, Lhjr;->a:Lxhg;

    .line 132
    .line 133
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    check-cast p0, Lxhd;

    .line 138
    .line 139
    const/16 p1, 0x34

    .line 140
    .line 141
    const-string v0, "SwitchKeyboardToast.java"

    .line 142
    .line 143
    const-string v1, "com/google/android/apps/inputmethod/libs/handwritingpromo/SwitchKeyboardToast"

    .line 144
    .line 145
    const-string v2, "updateToastView"

    .line 146
    .line 147
    invoke-interface {p0, v1, v2, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 148
    .line 149
    .line 150
    move-result-object p0

    .line 151
    check-cast p0, Lxhd;

    .line 152
    .line 153
    const-string p1, "Failed to get globe icon."

    .line 154
    .line 155
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 156
    .line 157
    .line 158
    goto :goto_1

    .line 159
    :cond_3
    const v1, 0x7f140474

    .line 160
    .line 161
    .line 162
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 163
    .line 164
    .line 165
    move-result-object v1

    .line 166
    invoke-virtual {p0}, Landroid/widget/TextView;->getLineHeight()I

    .line 167
    .line 168
    .line 169
    move-result v4

    .line 170
    invoke-virtual {p0}, Landroid/widget/TextView;->getLineHeight()I

    .line 171
    .line 172
    .line 173
    move-result v5

    .line 174
    new-instance v6, Landroid/text/SpannableStringBuilder;

    .line 175
    .line 176
    invoke-direct {v6, v1}, Landroid/text/SpannableStringBuilder;-><init>(Ljava/lang/CharSequence;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v3}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 180
    .line 181
    .line 182
    invoke-virtual {v3, v2, v2, v4, v5}, Landroid/graphics/drawable/Drawable;->setBounds(IIII)V

    .line 183
    .line 184
    .line 185
    const-string v2, "GLOBE_ICON"

    .line 186
    .line 187
    invoke-virtual {v1, v2}, Ljava/lang/String;->indexOf(Ljava/lang/String;)I

    .line 188
    .line 189
    .line 190
    move-result v1

    .line 191
    new-instance v2, Ltrp;

    .line 192
    .line 193
    invoke-direct {v2, v3}, Landroid/text/style/ImageSpan;-><init>(Landroid/graphics/drawable/Drawable;)V

    .line 194
    .line 195
    .line 196
    add-int/lit8 v3, v1, 0xa

    .line 197
    .line 198
    const/16 v4, 0x11

    .line 199
    .line 200
    invoke-virtual {v6, v2, v1, v3, v4}, Landroid/text/SpannableStringBuilder;->setSpan(Ljava/lang/Object;III)V

    .line 201
    .line 202
    .line 203
    invoke-virtual {p0, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 204
    .line 205
    .line 206
    const v1, 0x7f140472

    .line 207
    .line 208
    .line 209
    invoke-virtual {v0, v1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 214
    .line 215
    .line 216
    const p0, 0x7f0b29d3

    .line 217
    .line 218
    .line 219
    invoke-virtual {p1, p0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    check-cast p0, Landroid/widget/Button;

    .line 224
    .line 225
    if-eqz p0, :cond_5

    .line 226
    .line 227
    const p1, 0x7f140473

    .line 228
    .line 229
    .line 230
    invoke-virtual {p0, p1}, Landroid/widget/Button;->setText(I)V

    .line 231
    .line 232
    .line 233
    new-instance p1, Lfep;

    .line 234
    .line 235
    const/16 v0, 0xa

    .line 236
    .line 237
    invoke-direct {p1, v0}, Lfep;-><init>(I)V

    .line 238
    .line 239
    .line 240
    invoke-virtual {p0, p1}, Landroid/widget/Button;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 241
    .line 242
    .line 243
    goto :goto_1

    .line 244
    :cond_4
    new-instance p0, Loza;

    .line 245
    .line 246
    invoke-direct {p0}, Loza;-><init>()V

    .line 247
    .line 248
    .line 249
    const v0, 0x7f0805ce

    .line 250
    .line 251
    .line 252
    iput v0, p0, Loza;->a:I

    .line 253
    .line 254
    const v0, 0x7f1411f4

    .line 255
    .line 256
    .line 257
    iput v0, p0, Loza;->b:I

    .line 258
    .line 259
    new-instance v0, Lfep;

    .line 260
    .line 261
    const/16 v1, 0xd

    .line 262
    .line 263
    invoke-direct {v0, v1}, Lfep;-><init>(I)V

    .line 264
    .line 265
    .line 266
    iput-object v0, p0, Loza;->g:Landroid/view/View$OnClickListener;

    .line 267
    .line 268
    invoke-virtual {p0, p1}, Loza;->a(Landroid/view/View;)V

    .line 269
    .line 270
    .line 271
    :cond_5
    :goto_1
    return-void
.end method
