.class public final Lfbs;
.super Lq;
.source "PG"


# static fields
.field public static final synthetic am:I

.field private static final an:[F


# instance fields
.field public final ai:Ljava/util/ArrayList;

.field public aj:I

.field public ak:Landroid/widget/EditText;

.field public al:Landroid/widget/TextView;

.field private final ao:Lndy;

.field private ap:Landroid/widget/TextView;

.field private aq:Landroid/view/View;

.field private ar:Landroid/view/View;

.field private as:Landroid/view/MenuItem;

.field private at:Landroid/widget/LinearLayout;

.field private au:Landroid/view/View;

.field private av:Landroid/view/View;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    new-array v0, v0, [F

    .line 3
    .line 4
    fill-array-data v0, :array_0

    .line 5
    .line 6
    .line 7
    sput-object v0, Lfbs;->an:[F

    .line 8
    .line 9
    return-void

    .line 10
    nop

    .line 11
    :array_0
    .array-data 4
        0x42100000    # 36.0f
        0x42000000    # 32.0f
        0x41e00000    # 28.0f
    .end array-data
.end method

.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lq;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 10
    .line 11
    const/4 v0, -0x1

    .line 12
    iput v0, p0, Lfbs;->aj:I

    .line 13
    .line 14
    new-instance v0, Lfbr;

    .line 15
    .line 16
    invoke-direct {v0, p0}, Lfbr;-><init>(Lfbs;)V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lfbs;->ao:Lndy;

    .line 20
    .line 21
    return-void
.end method


# virtual methods
.method public final J(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
    .locals 6

    .line 1
    const v0, 0x7f0e0809

    .line 2
    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {p1, v0, p2, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-virtual {p2}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    const v0, 0x7f0404e4

    .line 18
    .line 19
    .line 20
    invoke-static {p2, v1, v0}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    invoke-virtual {p1, p2}, Landroid/view/View;->setBackgroundColor(I)V

    .line 25
    .line 26
    .line 27
    const p2, 0x7f0b2a36

    .line 28
    .line 29
    .line 30
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 31
    .line 32
    .line 33
    move-result-object p2

    .line 34
    check-cast p2, Lcom/google/android/material/appbar/MaterialToolbar;

    .line 35
    .line 36
    new-instance v0, Lga;

    .line 37
    .line 38
    const/16 v2, 0xa

    .line 39
    .line 40
    const/4 v3, 0x0

    .line 41
    invoke-direct {v0, p0, v2, v3}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p2, v0}, Landroid/support/v7/widget/Toolbar;->q(Landroid/view/View$OnClickListener;)V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p2}, Landroid/support/v7/widget/Toolbar;->f()Landroid/view/Menu;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    const v2, 0x7f140c56

    .line 52
    .line 53
    .line 54
    const/4 v4, 0x1

    .line 55
    invoke-interface {v0, v1, v4, v1, v2}, Landroid/view/Menu;->add(IIII)Landroid/view/MenuItem;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    const v2, 0x7f080422

    .line 60
    .line 61
    .line 62
    invoke-interface {v0, v2}, Landroid/view/MenuItem;->setIcon(I)Landroid/view/MenuItem;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    invoke-interface {v0, v4}, Landroid/view/MenuItem;->setShowAsActionFlags(I)Landroid/view/MenuItem;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    iput-object v0, p0, Lfbs;->as:Landroid/view/MenuItem;

    .line 71
    .line 72
    new-instance v0, Lfbn;

    .line 73
    .line 74
    invoke-direct {v0, p0, v1}, Lfbn;-><init>(Lfbs;I)V

    .line 75
    .line 76
    .line 77
    iput-object v0, p2, Landroid/support/v7/widget/Toolbar;->w:Llp;

    .line 78
    .line 79
    const p2, 0x7f0b2a34

    .line 80
    .line 81
    .line 82
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 83
    .line 84
    .line 85
    move-result-object p2

    .line 86
    check-cast p2, Landroid/widget/EditText;

    .line 87
    .line 88
    iput-object p2, p0, Lfbs;->ak:Landroid/widget/EditText;

    .line 89
    .line 90
    const/4 v0, 0x2

    .line 91
    new-array v0, v0, [Landroid/text/InputFilter;

    .line 92
    .line 93
    new-instance v2, Landroid/text/InputFilter$LengthFilter;

    .line 94
    .line 95
    const/16 v5, 0x40

    .line 96
    .line 97
    invoke-direct {v2, v5}, Landroid/text/InputFilter$LengthFilter;-><init>(I)V

    .line 98
    .line 99
    .line 100
    aput-object v2, v0, v1

    .line 101
    .line 102
    new-instance v2, Lfbo;

    .line 103
    .line 104
    invoke-direct {v2}, Ljava/lang/Object;-><init>()V

    .line 105
    .line 106
    .line 107
    aput-object v2, v0, v4

    .line 108
    .line 109
    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setFilters([Landroid/text/InputFilter;)V

    .line 110
    .line 111
    .line 112
    const v0, 0x7f0b2a35

    .line 113
    .line 114
    .line 115
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    check-cast v0, Landroid/widget/TextView;

    .line 120
    .line 121
    iput-object v0, p0, Lfbs;->ap:Landroid/widget/TextView;

    .line 122
    .line 123
    const v0, 0x7f0b2a37

    .line 124
    .line 125
    .line 126
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    iput-object v0, p0, Lfbs;->ar:Landroid/view/View;

    .line 131
    .line 132
    const v0, 0x7f0b2a33

    .line 133
    .line 134
    .line 135
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    check-cast v0, Landroid/widget/TextView;

    .line 140
    .line 141
    iput-object v0, p0, Lfbs;->al:Landroid/widget/TextView;

    .line 142
    .line 143
    const v0, 0x7f0b2a32

    .line 144
    .line 145
    .line 146
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    iput-object v0, p0, Lfbs;->aq:Landroid/view/View;

    .line 151
    .line 152
    new-instance v2, Lfbp;

    .line 153
    .line 154
    invoke-direct {v2, p0, p2, v1}, Lfbp;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 155
    .line 156
    .line 157
    invoke-virtual {v0, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 158
    .line 159
    .line 160
    new-instance v0, Lgqj;

    .line 161
    .line 162
    invoke-direct {v0, p0, v4}, Lgqj;-><init>(Ljava/lang/Object;I)V

    .line 163
    .line 164
    .line 165
    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setOnFocusChangeListener(Landroid/view/View$OnFocusChangeListener;)V

    .line 166
    .line 167
    .line 168
    new-instance v0, Lfbq;

    .line 169
    .line 170
    invoke-direct {v0, p0, v1}, Lfbq;-><init>(Ljava/lang/Object;I)V

    .line 171
    .line 172
    .line 173
    invoke-virtual {p2, v0}, Landroid/widget/EditText;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 174
    .line 175
    .line 176
    new-instance v0, Liah;

    .line 177
    .line 178
    invoke-direct {v0, p0, v4}, Liah;-><init>(Lfbs;I)V

    .line 179
    .line 180
    .line 181
    invoke-virtual {p2, v0}, Landroid/widget/EditText;->addTextChangedListener(Landroid/text/TextWatcher;)V

    .line 182
    .line 183
    .line 184
    new-instance v0, Lhzx;

    .line 185
    .line 186
    invoke-direct {v0, p0, v4}, Lhzx;-><init>(Ljava/lang/Object;I)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {p2, v0}, Landroid/widget/EditText;->setOnEditorActionListener(Landroid/widget/TextView$OnEditorActionListener;)V

    .line 190
    .line 191
    .line 192
    const v0, 0x7f0b2a3b

    .line 193
    .line 194
    .line 195
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 196
    .line 197
    .line 198
    move-result-object v0

    .line 199
    check-cast v0, Landroid/widget/LinearLayout;

    .line 200
    .line 201
    iput-object v0, p0, Lfbs;->at:Landroid/widget/LinearLayout;

    .line 202
    .line 203
    const v0, 0x7f0b2a30

    .line 204
    .line 205
    .line 206
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 207
    .line 208
    .line 209
    move-result-object v0

    .line 210
    iput-object v0, p0, Lfbs;->au:Landroid/view/View;

    .line 211
    .line 212
    new-instance v2, Lga;

    .line 213
    .line 214
    const/16 v4, 0x8

    .line 215
    .line 216
    invoke-direct {v2, p0, v4, v3}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 217
    .line 218
    .line 219
    invoke-virtual {v0, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 220
    .line 221
    .line 222
    const v0, 0x7f0b2a31

    .line 223
    .line 224
    .line 225
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 226
    .line 227
    .line 228
    move-result-object v0

    .line 229
    iput-object v0, p0, Lfbs;->av:Landroid/view/View;

    .line 230
    .line 231
    new-instance v2, Lga;

    .line 232
    .line 233
    const/16 v4, 0x9

    .line 234
    .line 235
    invoke-direct {v2, p0, v4, v3}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 236
    .line 237
    .line 238
    invoke-virtual {v0, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 239
    .line 240
    .line 241
    const v0, 0x7f0b2a3d

    .line 242
    .line 243
    .line 244
    invoke-virtual {p1, v0}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 245
    .line 246
    .line 247
    move-result-object v0

    .line 248
    invoke-virtual {v0, v1}, Landroid/view/View;->setEnabled(Z)V

    .line 249
    .line 250
    .line 251
    invoke-virtual {v0, v1}, Landroid/view/View;->setClickable(Z)V

    .line 252
    .line 253
    .line 254
    invoke-virtual {p0}, Lfbs;->aB()V

    .line 255
    .line 256
    .line 257
    invoke-virtual {p0}, Lfbs;->aA()V

    .line 258
    .line 259
    .line 260
    if-nez p3, :cond_0

    .line 261
    .line 262
    invoke-virtual {p2}, Landroid/widget/EditText;->requestFocus()Z

    .line 263
    .line 264
    .line 265
    :cond_0
    return-object p1
.end method

.method public final Z()V
    .locals 1

    .line 1
    iget-object v0, p0, Lfbs;->ao:Lndy;

    .line 2
    .line 3
    invoke-virtual {v0}, Lndy;->h()V

    .line 4
    .line 5
    .line 6
    invoke-super {p0}, Lq;->Z()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final aA()V
    .locals 10

    .line 1
    iget-object v0, p0, Lfbs;->ak:Landroid/widget/EditText;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Landroid/widget/EditText;->hasFocus()Z

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    if-eqz v3, :cond_0

    .line 12
    .line 13
    move v3, v1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    move v3, v2

    .line 16
    :goto_0
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0}, Landroid/widget/EditText;->length()I

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    if-lez v4, :cond_1

    .line 23
    .line 24
    move v4, v1

    .line 25
    goto :goto_1

    .line 26
    :cond_1
    move v4, v2

    .line 27
    :goto_1
    iget-object v5, p0, Lfbs;->al:Landroid/widget/TextView;

    .line 28
    .line 29
    if-eqz v5, :cond_2

    .line 30
    .line 31
    invoke-virtual {v5}, Landroid/widget/TextView;->getVisibility()I

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    if-nez v5, :cond_2

    .line 36
    .line 37
    move v5, v1

    .line 38
    goto :goto_2

    .line 39
    :cond_2
    move v5, v2

    .line 40
    :goto_2
    iget-object v6, p0, Lfbs;->aq:Landroid/view/View;

    .line 41
    .line 42
    if-eqz v6, :cond_4

    .line 43
    .line 44
    const/16 v7, 0x8

    .line 45
    .line 46
    if-eqz v3, :cond_3

    .line 47
    .line 48
    if-eqz v4, :cond_3

    .line 49
    .line 50
    move v7, v2

    .line 51
    :cond_3
    invoke-virtual {v6, v7}, Landroid/view/View;->setVisibility(I)V

    .line 52
    .line 53
    .line 54
    :cond_4
    iget-object v4, p0, Lfbs;->ap:Landroid/widget/TextView;

    .line 55
    .line 56
    iget-object v6, p0, Lfbs;->ar:Landroid/view/View;

    .line 57
    .line 58
    if-eqz v0, :cond_a

    .line 59
    .line 60
    if-eqz v4, :cond_a

    .line 61
    .line 62
    if-eqz v6, :cond_a

    .line 63
    .line 64
    invoke-virtual {v0}, Landroid/widget/EditText;->getContext()Landroid/content/Context;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 69
    .line 70
    .line 71
    move-result-object v7

    .line 72
    const v8, 0x7f0404bd

    .line 73
    .line 74
    .line 75
    invoke-static {v7, v2, v8}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 76
    .line 77
    .line 78
    move-result v7

    .line 79
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 80
    .line 81
    .line 82
    move-result-object v8

    .line 83
    if-eqz v5, :cond_5

    .line 84
    .line 85
    const v9, 0x7f04049a

    .line 86
    .line 87
    .line 88
    goto :goto_3

    .line 89
    :cond_5
    const v9, 0x7f0404c8

    .line 90
    .line 91
    .line 92
    :goto_3
    invoke-static {v8, v2, v9}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 93
    .line 94
    .line 95
    move-result v8

    .line 96
    if-nez v3, :cond_6

    .line 97
    .line 98
    if-nez v5, :cond_6

    .line 99
    .line 100
    move v3, v2

    .line 101
    goto :goto_4

    .line 102
    :cond_6
    move v3, v1

    .line 103
    :goto_4
    if-eq v1, v3, :cond_7

    .line 104
    .line 105
    move v5, v7

    .line 106
    goto :goto_5

    .line 107
    :cond_7
    move v5, v8

    .line 108
    :goto_5
    invoke-virtual {v4, v5}, Landroid/widget/TextView;->setTextColor(I)V

    .line 109
    .line 110
    .line 111
    if-nez v3, :cond_8

    .line 112
    .line 113
    const v4, 0xffffff

    .line 114
    .line 115
    .line 116
    and-int/2addr v7, v4

    .line 117
    const/high16 v4, 0x66000000

    .line 118
    .line 119
    or-int v8, v7, v4

    .line 120
    .line 121
    :cond_8
    invoke-virtual {v6, v8}, Landroid/view/View;->setBackgroundColor(I)V

    .line 122
    .line 123
    .line 124
    if-eq v1, v3, :cond_9

    .line 125
    .line 126
    move v3, v1

    .line 127
    goto :goto_6

    .line 128
    :cond_9
    const/4 v3, 0x2

    .line 129
    :goto_6
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 138
    .line 139
    int-to-float v3, v3

    .line 140
    mul-float/2addr v3, v0

    .line 141
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 142
    .line 143
    .line 144
    move-result v0

    .line 145
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    if-eqz v3, :cond_a

    .line 150
    .line 151
    iget v4, v3, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 152
    .line 153
    if-eq v4, v0, :cond_a

    .line 154
    .line 155
    iput v0, v3, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 156
    .line 157
    invoke-virtual {v6, v3}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 158
    .line 159
    .line 160
    :cond_a
    iget-object v0, p0, Lfbs;->as:Landroid/view/MenuItem;

    .line 161
    .line 162
    if-eqz v0, :cond_d

    .line 163
    .line 164
    invoke-virtual {p0}, Lfbs;->ay()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    if-nez p0, :cond_b

    .line 169
    .line 170
    move v1, v2

    .line 171
    :cond_b
    invoke-interface {v0, v1}, Landroid/view/MenuItem;->setEnabled(Z)Landroid/view/MenuItem;

    .line 172
    .line 173
    .line 174
    invoke-interface {v0}, Landroid/view/MenuItem;->getIcon()Landroid/graphics/drawable/Drawable;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    if-eqz v0, :cond_d

    .line 179
    .line 180
    if-eqz p0, :cond_c

    .line 181
    .line 182
    const/16 p0, 0xff

    .line 183
    .line 184
    goto :goto_7

    .line 185
    :cond_c
    const/16 p0, 0x61

    .line 186
    .line 187
    :goto_7
    invoke-virtual {v0}, Landroid/graphics/drawable/Drawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    invoke-virtual {v0, p0}, Landroid/graphics/drawable/Drawable;->setAlpha(I)V

    .line 192
    .line 193
    .line 194
    :cond_d
    return-void
.end method

.method public final aB()V
    .locals 10

    .line 1
    iget-object v0, p0, Lfbs;->at:Landroid/widget/LinearLayout;

    .line 2
    .line 3
    iget-object v1, p0, Lfbs;->au:Landroid/view/View;

    .line 4
    .line 5
    iget-object v2, p0, Lfbs;->av:Landroid/view/View;

    .line 6
    .line 7
    if-eqz v0, :cond_3

    .line 8
    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    if-eqz v2, :cond_3

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/widget/LinearLayout;->removeAllViews()V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lac;->H()Landroid/view/LayoutInflater;

    .line 17
    .line 18
    .line 19
    move-result-object v3

    .line 20
    const/4 v4, 0x0

    .line 21
    move v5, v4

    .line 22
    :goto_0
    iget-object v6, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 23
    .line 24
    invoke-virtual {v6}, Ljava/util/ArrayList;->size()I

    .line 25
    .line 26
    .line 27
    move-result v7

    .line 28
    const/4 v8, 0x1

    .line 29
    if-ge v5, v7, :cond_0

    .line 30
    .line 31
    const v7, 0x7f0e080a

    .line 32
    .line 33
    .line 34
    invoke-virtual {v3, v7, v0, v4}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 35
    .line 36
    .line 37
    move-result-object v7

    .line 38
    const v9, 0x7f0b2a3c

    .line 39
    .line 40
    .line 41
    invoke-virtual {v7, v9}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 42
    .line 43
    .line 44
    move-result-object v9

    .line 45
    check-cast v9, Landroid/widget/TextView;

    .line 46
    .line 47
    invoke-virtual {v6, v5}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v6

    .line 51
    check-cast v6, Ljava/lang/CharSequence;

    .line 52
    .line 53
    invoke-virtual {v9, v6}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 54
    .line 55
    .line 56
    const v6, 0x7f0b2a3a

    .line 57
    .line 58
    .line 59
    invoke-virtual {v7, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object v6

    .line 63
    new-instance v9, Lfbl;

    .line 64
    .line 65
    invoke-direct {v9, p0, v5, v8}, Lfbl;-><init>(Ljava/lang/Object;II)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v6, v9}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 69
    .line 70
    .line 71
    const v6, 0x7f0b2a39

    .line 72
    .line 73
    .line 74
    invoke-virtual {v7, v6}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 75
    .line 76
    .line 77
    move-result-object v6

    .line 78
    new-instance v8, Lfbl;

    .line 79
    .line 80
    invoke-direct {v8, p0, v5, v4}, Lfbl;-><init>(Ljava/lang/Object;II)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v6, v8}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v0, v7}, Landroid/widget/LinearLayout;->addView(Landroid/view/View;)V

    .line 87
    .line 88
    .line 89
    add-int/lit8 v5, v5, 0x1

    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_0
    invoke-virtual {v6}, Ljava/util/ArrayList;->isEmpty()Z

    .line 93
    .line 94
    .line 95
    move-result p0

    .line 96
    const/16 v0, 0x8

    .line 97
    .line 98
    if-eq v8, p0, :cond_1

    .line 99
    .line 100
    move v3, v0

    .line 101
    goto :goto_1

    .line 102
    :cond_1
    move v3, v4

    .line 103
    :goto_1
    invoke-virtual {v1, v3}, Landroid/view/View;->setVisibility(I)V

    .line 104
    .line 105
    .line 106
    if-ne v8, p0, :cond_2

    .line 107
    .line 108
    move v4, v0

    .line 109
    :cond_2
    invoke-virtual {v2, v4}, Landroid/view/View;->setVisibility(I)V

    .line 110
    .line 111
    .line 112
    :cond_3
    return-void
.end method

.method public final aC()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Lfbs;->ay()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    iget-object v1, p0, Lfbs;->ak:Landroid/widget/EditText;

    .line 8
    .line 9
    if-eqz v1, :cond_3

    .line 10
    .line 11
    iget-object v1, p0, Lac;->n:Landroid/os/Bundle;

    .line 12
    .line 13
    if-nez v1, :cond_0

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const-string v2, "existing_words"

    .line 18
    .line 19
    invoke-virtual {v1, v2}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    :goto_0
    const/4 v2, 0x0

    .line 24
    if-eqz v1, :cond_2

    .line 25
    .line 26
    invoke-interface {v1, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-eqz v1, :cond_2

    .line 31
    .line 32
    iget-object v1, p0, Lfbs;->al:Landroid/widget/TextView;

    .line 33
    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    const/4 v3, 0x1

    .line 37
    new-array v3, v3, [Ljava/lang/Object;

    .line 38
    .line 39
    aput-object v0, v3, v2

    .line 40
    .line 41
    const v0, 0x7f140c69

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0, v0, v3}, Lac;->T(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-virtual {v1, v0}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v1, v2}, Landroid/widget/TextView;->setVisibility(I)V

    .line 52
    .line 53
    .line 54
    :cond_1
    invoke-virtual {p0}, Lfbs;->aA()V

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_2
    new-instance v1, Landroid/os/Bundle;

    .line 59
    .line 60
    invoke-direct {v1}, Landroid/os/Bundle;-><init>()V

    .line 61
    .line 62
    .line 63
    const-string v3, "word"

    .line 64
    .line 65
    invoke-virtual {v1, v3, v0}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    iget-object v0, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 69
    .line 70
    new-instance v3, Ljava/util/ArrayList;

    .line 71
    .line 72
    invoke-direct {v3, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 73
    .line 74
    .line 75
    const-string v0, "phrases"

    .line 76
    .line 77
    invoke-virtual {v1, v0, v3}, Landroid/os/Bundle;->putStringArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {p0}, Lac;->G()Laz;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    const-string v3, "add_voice_correction_word"

    .line 85
    .line 86
    invoke-virtual {v0, v3, v1}, Laz;->Q(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 87
    .line 88
    .line 89
    invoke-super {p0, v2, v2}, Lq;->p(ZZ)V

    .line 90
    .line 91
    .line 92
    :cond_3
    :goto_1
    return-void
.end method

.method public final aD(I)V
    .locals 1

    .line 1
    iput p1, p0, Lfbs;->aj:I

    .line 2
    .line 3
    sget-object p1, Lnds;->a:Lndt;

    .line 4
    .line 5
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "VoiceCorrectionPhraseExample"

    .line 10
    .line 11
    invoke-interface {p1, p0, v0}, Lndt;->a(Landroid/content/Context;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final ay()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object p0, p0, Lfbs;->ak:Landroid/widget/EditText;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-virtual {p0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const-string v1, "\\s+"

    .line 19
    .line 20
    const-string v2, " "

    .line 21
    .line 22
    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {p0}, Ljava/lang/String;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-nez v1, :cond_0

    .line 31
    .line 32
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 33
    .line 34
    .line 35
    move-result v1

    .line 36
    const/16 v2, 0x40

    .line 37
    .line 38
    if-gt v1, v2, :cond_0

    .line 39
    .line 40
    const/16 v1, 0x2c

    .line 41
    .line 42
    invoke-virtual {p0, v1}, Ljava/lang/String;->indexOf(I)I

    .line 43
    .line 44
    .line 45
    move-result v1

    .line 46
    if-gez v1, :cond_0

    .line 47
    .line 48
    invoke-static {p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/String;)Ljava/util/stream/IntStream;

    .line 49
    .line 50
    .line 51
    move-result-object v1

    .line 52
    invoke-static {v1}, Lj$/util/stream/IntStream$VivifiedWrapper;->convert(Ljava/util/stream/IntStream;)Lj$/util/stream/IntStream;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    new-instance v2, Lrrk;

    .line 57
    .line 58
    const/4 v3, 0x1

    .line 59
    invoke-direct {v2, v3}, Lrrk;-><init>(I)V

    .line 60
    .line 61
    .line 62
    invoke-interface {v1, v2}, Lj$/util/stream/IntStream;->anyMatch(Ljava/util/function/IntPredicate;)Z

    .line 63
    .line 64
    .line 65
    move-result v1

    .line 66
    if-nez v1, :cond_0

    .line 67
    .line 68
    move-object v0, p0

    .line 69
    :cond_0
    return-object v0
.end method

.method public final az()V
    .locals 14

    .line 1
    iget-object p0, p0, Lfbs;->ak:Landroid/widget/EditText;

    .line 2
    .line 3
    if-eqz p0, :cond_5

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/widget/EditText;->getWidth()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    invoke-virtual {p0}, Landroid/widget/EditText;->getCompoundPaddingLeft()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    sub-int/2addr v0, v1

    .line 14
    invoke-virtual {p0}, Landroid/widget/EditText;->getCompoundPaddingRight()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    sub-int/2addr v0, v1

    .line 19
    if-lez v0, :cond_5

    .line 20
    .line 21
    invoke-virtual {p0}, Landroid/widget/EditText;->length()I

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-lez v1, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/widget/EditText;->getText()Landroid/text/Editable;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {p0}, Landroid/widget/EditText;->getHint()Ljava/lang/CharSequence;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    :goto_0
    if-nez v1, :cond_1

    .line 37
    .line 38
    const-string v1, ""

    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_1
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    :goto_1
    invoke-virtual {p0}, Landroid/widget/EditText;->getResources()Landroid/content/res/Resources;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    invoke-virtual {v2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    invoke-virtual {p0}, Landroid/widget/EditText;->getTextSize()F

    .line 54
    .line 55
    .line 56
    move-result v3

    .line 57
    new-instance v4, Landroid/text/TextPaint;

    .line 58
    .line 59
    invoke-virtual {p0}, Landroid/widget/EditText;->getPaint()Landroid/text/TextPaint;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    invoke-direct {v4, v5}, Landroid/text/TextPaint;-><init>(Landroid/graphics/Paint;)V

    .line 64
    .line 65
    .line 66
    sget-object v5, Lfbs;->an:[F

    .line 67
    .line 68
    const/4 v6, 0x2

    .line 69
    aget v7, v5, v6

    .line 70
    .line 71
    invoke-static {v6, v7, v2}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 72
    .line 73
    .line 74
    move-result v7

    .line 75
    const/4 v8, 0x0

    .line 76
    move v9, v8

    .line 77
    :goto_2
    const/4 v10, 0x3

    .line 78
    const/high16 v11, 0x3f000000    # 0.5f

    .line 79
    .line 80
    if-ge v9, v10, :cond_4

    .line 81
    .line 82
    aget v10, v5, v9

    .line 83
    .line 84
    invoke-static {v6, v10, v2}, Landroid/util/TypedValue;->applyDimension(IFLandroid/util/DisplayMetrics;)F

    .line 85
    .line 86
    .line 87
    move-result v10

    .line 88
    invoke-virtual {v4, v10}, Landroid/text/TextPaint;->setTextSize(F)V

    .line 89
    .line 90
    .line 91
    add-float v12, v3, v11

    .line 92
    .line 93
    int-to-float v13, v0

    .line 94
    cmpl-float v12, v10, v12

    .line 95
    .line 96
    if-lez v12, :cond_2

    .line 97
    .line 98
    const v12, 0x3f666666    # 0.9f

    .line 99
    .line 100
    .line 101
    mul-float/2addr v13, v12

    .line 102
    :cond_2
    invoke-virtual {v4, v1}, Landroid/text/TextPaint;->measureText(Ljava/lang/String;)F

    .line 103
    .line 104
    .line 105
    move-result v12

    .line 106
    cmpg-float v12, v12, v13

    .line 107
    .line 108
    if-gtz v12, :cond_3

    .line 109
    .line 110
    move v7, v10

    .line 111
    goto :goto_3

    .line 112
    :cond_3
    add-int/lit8 v9, v9, 0x1

    .line 113
    .line 114
    goto :goto_2

    .line 115
    :cond_4
    :goto_3
    sub-float v0, v7, v3

    .line 116
    .line 117
    invoke-static {v0}, Ljava/lang/Math;->abs(F)F

    .line 118
    .line 119
    .line 120
    move-result v0

    .line 121
    cmpl-float v0, v0, v11

    .line 122
    .line 123
    if-lez v0, :cond_5

    .line 124
    .line 125
    invoke-virtual {p0, v8, v7}, Landroid/widget/EditText;->setTextSize(IF)V

    .line 126
    .line 127
    .line 128
    :cond_5
    return-void
.end method

.method public final e(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lq;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    invoke-static {v0}, Laz;->Z(I)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    :cond_0
    const/4 v0, 0x1

    .line 15
    iput v0, p0, Lq;->b:I

    .line 16
    .line 17
    if-eqz p1, :cond_2

    .line 18
    .line 19
    const-string v0, "phrases"

    .line 20
    .line 21
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getStringArrayList(Ljava/lang/String;)Ljava/util/ArrayList;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-eqz v0, :cond_1

    .line 26
    .line 27
    iget-object v1, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 28
    .line 29
    invoke-virtual {v1, v0}, Ljava/util/ArrayList;->addAll(Ljava/util/Collection;)Z

    .line 30
    .line 31
    .line 32
    :cond_1
    const-string v0, "phrase_dialog_index"

    .line 33
    .line 34
    const/4 v1, -0x1

    .line 35
    invoke-virtual {p1, v0, v1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;I)I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    iput p1, p0, Lfbs;->aj:I

    .line 40
    .line 41
    :cond_2
    iget-object p0, p0, Lfbs;->ao:Lndy;

    .line 42
    .line 43
    invoke-virtual {p0}, Lndy;->g()V

    .line 44
    .line 45
    .line 46
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lfbs;->ak:Landroid/widget/EditText;

    .line 3
    .line 4
    iput-object v0, p0, Lfbs;->ap:Landroid/widget/TextView;

    .line 5
    .line 6
    iput-object v0, p0, Lfbs;->aq:Landroid/view/View;

    .line 7
    .line 8
    iput-object v0, p0, Lfbs;->ar:Landroid/view/View;

    .line 9
    .line 10
    iput-object v0, p0, Lfbs;->al:Landroid/widget/TextView;

    .line 11
    .line 12
    iput-object v0, p0, Lfbs;->as:Landroid/view/MenuItem;

    .line 13
    .line 14
    iput-object v0, p0, Lfbs;->at:Landroid/widget/LinearLayout;

    .line 15
    .line 16
    iput-object v0, p0, Lfbs;->au:Landroid/view/View;

    .line 17
    .line 18
    iput-object v0, p0, Lfbs;->av:Landroid/view/View;

    .line 19
    .line 20
    invoke-super {p0}, Lq;->f()V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final h(Landroid/os/Bundle;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lq;->h(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    iget-object v1, p0, Lfbs;->ai:Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 9
    .line 10
    .line 11
    const-string v1, "phrases"

    .line 12
    .line 13
    invoke-virtual {p1, v1, v0}, Landroid/os/Bundle;->putStringArrayList(Ljava/lang/String;Ljava/util/ArrayList;)V

    .line 14
    .line 15
    .line 16
    const-string v0, "phrase_dialog_index"

    .line 17
    .line 18
    iget p0, p0, Lfbs;->aj:I

    .line 19
    .line 20
    invoke-virtual {p1, v0, p0}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public final i()V
    .locals 2

    .line 1
    invoke-super {p0}, Lq;->i()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lq;->e:Landroid/app/Dialog;

    .line 5
    .line 6
    if-nez p0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {p0}, Landroid/app/Dialog;->getWindow()Landroid/view/Window;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    if-eqz p0, :cond_1

    .line 15
    .line 16
    const/4 v0, -0x1

    .line 17
    invoke-virtual {p0, v0, v0}, Landroid/view/Window;->setLayout(II)V

    .line 18
    .line 19
    .line 20
    new-instance v0, Landroid/graphics/drawable/ColorDrawable;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {v0, v1}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, v0}, Landroid/view/Window;->setBackgroundDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 27
    .line 28
    .line 29
    const/16 v0, 0x14

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Landroid/view/Window;->setSoftInputMode(I)V

    .line 32
    .line 33
    .line 34
    :cond_1
    return-void
.end method
