.class public final Lnef;
.super Lned;
.source "PG"


# static fields
.field private static final f:Lbnb;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lnee;

    .line 2
    .line 3
    invoke-direct {v0}, Lbnb;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lnef;->f:Lbnb;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;I)V
    .locals 2

    .line 1
    new-instance v0, Lvxr;

    .line 2
    .line 3
    invoke-direct {v0, p1, p2}, Lvxr;-><init>(Landroid/content/Context;I)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0, v0, p2}, Lned;-><init>(Lcg;I)V

    .line 7
    .line 8
    .line 9
    iget-object p1, p0, Lnef;->e:Lcg;

    .line 10
    .line 11
    check-cast p1, Lvxr;

    .line 12
    .line 13
    iget-object p1, p1, Lvxr;->b:Landroid/graphics/drawable/Drawable;

    .line 14
    .line 15
    invoke-virtual {p0}, Lned;->p()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    new-instance p2, Landroid/util/TypedValue;

    .line 24
    .line 25
    invoke-direct {p2}, Landroid/util/TypedValue;-><init>()V

    .line 26
    .line 27
    .line 28
    const v0, 0x7f04048f

    .line 29
    .line 30
    .line 31
    const/4 v1, 0x1

    .line 32
    invoke-virtual {p0, v0, p2, v1}, Landroid/content/res/Resources$Theme;->resolveAttribute(ILandroid/util/TypedValue;Z)Z

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-eqz p0, :cond_0

    .line 37
    .line 38
    iget p0, p2, Landroid/util/TypedValue;->data:I

    .line 39
    .line 40
    invoke-static {p0}, Landroid/content/res/ColorStateList;->valueOf(I)Landroid/content/res/ColorStateList;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p1, Lwcw;

    .line 45
    .line 46
    invoke-virtual {p1, p0}, Lwcw;->K(Landroid/content/res/ColorStateList;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    return-void
.end method

.method private static F(Landroid/widget/TextView;)V
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-static {p0}, Lswa;->m(Landroid/widget/TextView;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lnef;->f:Lbnb;

    .line 7
    .line 8
    invoke-static {p0, v0}, Lboz;->q(Landroid/view/View;Lbnb;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method


# virtual methods
.method protected final b()Landroid/app/Dialog;
    .locals 10

    .line 1
    invoke-super {p0}, Lned;->b()Landroid/app/Dialog;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Landroid/app/Dialog;->create()V

    .line 6
    .line 7
    .line 8
    const v0, 0x7f0b00ff

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, v0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    instance-of v1, v0, Landroid/widget/TextView;

    .line 16
    .line 17
    const/4 v2, -0x1

    .line 18
    const/4 v3, -0x2

    .line 19
    if-eqz v1, :cond_1

    .line 20
    .line 21
    move-object v1, v0

    .line 22
    check-cast v1, Landroid/widget/TextView;

    .line 23
    .line 24
    invoke-virtual {v1}, Landroid/widget/TextView;->getText()Ljava/lang/CharSequence;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    if-nez v5, :cond_1

    .line 33
    .line 34
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    if-eqz v5, :cond_0

    .line 39
    .line 40
    iget v6, v5, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 41
    .line 42
    if-ne v6, v3, :cond_0

    .line 43
    .line 44
    iput v2, v5, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 45
    .line 46
    invoke-virtual {v0, v5}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 47
    .line 48
    .line 49
    :cond_0
    const v0, 0x7f0b0205

    .line 50
    .line 51
    .line 52
    invoke-virtual {p0, v0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    if-eqz v0, :cond_1

    .line 57
    .line 58
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_1

    .line 63
    .line 64
    const v0, 0x7f0b01e1

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, v0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    if-eqz v0, :cond_1

    .line 72
    .line 73
    invoke-virtual {v0}, Landroid/view/View;->getVisibility()I

    .line 74
    .line 75
    .line 76
    move-result v5

    .line 77
    const/16 v6, 0x8

    .line 78
    .line 79
    if-ne v5, v6, :cond_1

    .line 80
    .line 81
    const v5, 0x102000b

    .line 82
    .line 83
    .line 84
    invoke-virtual {v0, v5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 85
    .line 86
    .line 87
    move-result-object v5

    .line 88
    if-eqz v5, :cond_1

    .line 89
    .line 90
    invoke-virtual {v1}, Landroid/widget/TextView;->getParent()Landroid/view/ViewParent;

    .line 91
    .line 92
    .line 93
    move-result-object v6

    .line 94
    check-cast v6, Landroid/view/ViewGroup;

    .line 95
    .line 96
    invoke-virtual {v6, v1}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I

    .line 97
    .line 98
    .line 99
    move-result v7

    .line 100
    invoke-virtual {v6, v7}, Landroid/view/ViewGroup;->removeViewAt(I)V

    .line 101
    .line 102
    .line 103
    new-instance v6, Lcom/google/android/material/textview/MaterialTextView;

    .line 104
    .line 105
    invoke-virtual {v1}, Landroid/widget/TextView;->getContext()Landroid/content/Context;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    const/4 v7, 0x0

    .line 110
    const v8, 0x7f0407bc

    .line 111
    .line 112
    .line 113
    invoke-direct {v6, v1, v7, v8}, Lcom/google/android/material/textview/MaterialTextView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v6, v4}, Lcom/google/android/material/textview/MaterialTextView;->setText(Ljava/lang/CharSequence;)V

    .line 117
    .line 118
    .line 119
    const v1, 0x7fffffff

    .line 120
    .line 121
    .line 122
    invoke-virtual {v6, v1}, Lcom/google/android/material/textview/MaterialTextView;->setMaxLines(I)V

    .line 123
    .line 124
    .line 125
    const/4 v1, 0x0

    .line 126
    invoke-virtual {v6, v1}, Lcom/google/android/material/textview/MaterialTextView;->setSingleLine(Z)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v5}, Landroid/view/View;->getPaddingLeft()I

    .line 130
    .line 131
    .line 132
    move-result v4

    .line 133
    invoke-virtual {v5}, Landroid/view/View;->getPaddingTop()I

    .line 134
    .line 135
    .line 136
    move-result v7

    .line 137
    invoke-virtual {v5}, Landroid/view/View;->getPaddingRight()I

    .line 138
    .line 139
    .line 140
    move-result v8

    .line 141
    invoke-virtual {v5}, Landroid/view/View;->getPaddingBottom()I

    .line 142
    .line 143
    .line 144
    move-result v9

    .line 145
    invoke-virtual {v6, v4, v7, v8, v9}, Lcom/google/android/material/textview/MaterialTextView;->setPadding(IIII)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {v5}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    check-cast v4, Landroid/view/ViewGroup;

    .line 153
    .line 154
    invoke-virtual {v4, v5}, Landroid/view/ViewGroup;->indexOfChild(Landroid/view/View;)I

    .line 155
    .line 156
    .line 157
    move-result v5

    .line 158
    invoke-virtual {v4, v5}, Landroid/view/ViewGroup;->removeViewAt(I)V

    .line 159
    .line 160
    .line 161
    invoke-virtual {v4, v6, v5}, Landroid/view/ViewGroup;->addView(Landroid/view/View;I)V

    .line 162
    .line 163
    .line 164
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 165
    .line 166
    .line 167
    :cond_1
    invoke-static {p0, v3}, Lppj;->u(Landroid/app/Dialog;I)Landroid/widget/Button;

    .line 168
    .line 169
    .line 170
    move-result-object v0

    .line 171
    invoke-static {v0}, Lnef;->F(Landroid/widget/TextView;)V

    .line 172
    .line 173
    .line 174
    const/4 v0, -0x3

    .line 175
    invoke-static {p0, v0}, Lppj;->u(Landroid/app/Dialog;I)Landroid/widget/Button;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    invoke-static {v0}, Lnef;->F(Landroid/widget/TextView;)V

    .line 180
    .line 181
    .line 182
    invoke-static {p0, v2}, Lppj;->u(Landroid/app/Dialog;I)Landroid/widget/Button;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    invoke-static {v0}, Lnef;->F(Landroid/widget/TextView;)V

    .line 187
    .line 188
    .line 189
    return-object p0
.end method

.method protected final e(Landroid/app/Dialog;)V
    .locals 1

    .line 1
    const p0, 0x7f0b014e

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/app/Dialog;->findViewById(I)Landroid/view/View;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    instance-of p1, p0, Landroid/widget/ScrollView;

    .line 9
    .line 10
    if-eqz p1, :cond_0

    .line 11
    .line 12
    check-cast p0, Landroid/widget/ScrollView;

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    invoke-virtual {p0, p1}, Landroid/widget/ScrollView;->getChildAt(I)Landroid/view/View;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    if-eqz p1, :cond_0

    .line 20
    .line 21
    invoke-virtual {p1}, Landroid/view/View;->getHeight()I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    invoke-virtual {p0}, Landroid/widget/ScrollView;->getHeight()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-ge v0, p1, :cond_0

    .line 30
    .line 31
    invoke-virtual {p0, p1}, Landroid/widget/ScrollView;->setMinimumHeight(I)V

    .line 32
    .line 33
    .line 34
    :cond_0
    return-void
.end method

.method protected final g(Ljava/lang/String;Landroid/app/Activity;)V
    .locals 1

    .line 1
    instance-of v0, p2, Lck;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p2, Lck;

    .line 6
    .line 7
    new-instance v0, Lneh;

    .line 8
    .line 9
    invoke-direct {v0}, Lneh;-><init>()V

    .line 10
    .line 11
    .line 12
    iget p0, p0, Lnef;->b:I

    .line 13
    .line 14
    invoke-virtual {v0, p2, p1, p0}, Lnec;->az(Laf;Ljava/lang/String;I)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-super {p0, p1, p2}, Lned;->g(Ljava/lang/String;Landroid/app/Activity;)V

    .line 19
    .line 20
    .line 21
    :goto_0
    return-void
.end method
