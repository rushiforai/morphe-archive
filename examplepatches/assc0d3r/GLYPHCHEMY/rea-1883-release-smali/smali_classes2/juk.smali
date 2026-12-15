.class public final Ljuk;
.super Lrek;
.source "PG"


# instance fields
.field public final s:Ljava/util/function/BiConsumer;

.field private final t:Landroid/content/Context;

.field private final u:Landroid/widget/ImageView;

.field private final v:Landroid/widget/TextView;

.field private final w:Lowj;

.field private final x:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/view/View;Ljava/util/function/BiConsumer;)V
    .locals 2

    .line 1
    invoke-direct {p0, p2}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljuk;->t:Landroid/content/Context;

    .line 5
    .line 6
    const v0, 0x7f0b0169

    .line 7
    .line 8
    .line 9
    invoke-static {p2, v0}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Landroid/widget/ImageView;

    .line 14
    .line 15
    iput-object v0, p0, Ljuk;->u:Landroid/widget/ImageView;

    .line 16
    .line 17
    const v1, 0x7f0b016c

    .line 18
    .line 19
    .line 20
    invoke-static {p2, v1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    check-cast p2, Landroid/widget/TextView;

    .line 25
    .line 26
    iput-object p2, p0, Ljuk;->v:Landroid/widget/TextView;

    .line 27
    .line 28
    iput-object p3, p0, Ljuk;->s:Ljava/util/function/BiConsumer;

    .line 29
    .line 30
    new-instance p2, Lowj;

    .line 31
    .line 32
    const/4 p3, 0x0

    .line 33
    invoke-direct {p2, v0, p3}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 34
    .line 35
    .line 36
    iput-object p2, p0, Ljuk;->w:Lowj;

    .line 37
    .line 38
    invoke-static {p1}, Lppj;->q(Landroid/content/Context;)I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    iput p1, p0, Ljuk;->x:I

    .line 43
    .line 44
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 4

    .line 1
    check-cast p1, Ljrz;

    .line 2
    .line 3
    iget-object p2, p0, Ljuk;->a:Landroid/view/View;

    .line 4
    .line 5
    invoke-virtual {p2}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Ljdi;

    .line 10
    .line 11
    const/16 v2, 0xb

    .line 12
    .line 13
    invoke-direct {v1, p0, p1, v2}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p2, v1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v1}, Ljry;->ordinal()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_3

    .line 28
    .line 29
    const/4 v2, 0x1

    .line 30
    const/4 v3, 0x0

    .line 31
    if-eq v1, v2, :cond_2

    .line 32
    .line 33
    const/4 v2, 0x2

    .line 34
    if-eq v1, v2, :cond_1

    .line 35
    .line 36
    const/4 v2, 0x3

    .line 37
    if-eq v1, v2, :cond_0

    .line 38
    .line 39
    const/4 v0, 0x5

    .line 40
    if-eq v1, v0, :cond_3

    .line 41
    .line 42
    return-void

    .line 43
    :cond_0
    iget-object p1, p0, Ljuk;->w:Lowj;

    .line 44
    .line 45
    const v1, 0x7f0804c4

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1, v1, v3}, Lowj;->s(IZ)V

    .line 49
    .line 50
    .line 51
    const p1, 0x7f140da5

    .line 52
    .line 53
    .line 54
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    invoke-virtual {p2, p1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 59
    .line 60
    .line 61
    iget-object p0, p0, Ljuk;->v:Landroid/widget/TextView;

    .line 62
    .line 63
    const p1, 0x7f140d9f

    .line 64
    .line 65
    .line 66
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 71
    .line 72
    .line 73
    return-void

    .line 74
    :cond_1
    iget-object p1, p0, Ljuk;->w:Lowj;

    .line 75
    .line 76
    const v1, 0x7f0804ca

    .line 77
    .line 78
    .line 79
    invoke-virtual {p1, v1, v3}, Lowj;->s(IZ)V

    .line 80
    .line 81
    .line 82
    const p1, 0x7f1404ff

    .line 83
    .line 84
    .line 85
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    invoke-virtual {p2, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 90
    .line 91
    .line 92
    iget-object p0, p0, Ljuk;->v:Landroid/widget/TextView;

    .line 93
    .line 94
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 99
    .line 100
    .line 101
    goto :goto_1

    .line 102
    :cond_2
    iget-object p1, p0, Ljuk;->w:Lowj;

    .line 103
    .line 104
    const v1, 0x7f0803fc

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1, v1, v3}, Lowj;->s(IZ)V

    .line 108
    .line 109
    .line 110
    const p1, 0x7f140da8

    .line 111
    .line 112
    .line 113
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-virtual {p2, p1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 118
    .line 119
    .line 120
    iget-object p0, p0, Ljuk;->v:Landroid/widget/TextView;

    .line 121
    .line 122
    const p1, 0x7f140da7

    .line 123
    .line 124
    .line 125
    invoke-virtual {v0, p1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object p1

    .line 129
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 130
    .line 131
    .line 132
    goto :goto_1

    .line 133
    :cond_3
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 134
    .line 135
    .line 136
    move-result-object v0

    .line 137
    sget-object v1, Ljry;->a:Ljry;

    .line 138
    .line 139
    if-ne v0, v1, :cond_4

    .line 140
    .line 141
    invoke-virtual {p1}, Ljrz;->c()Lhbk;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    goto :goto_0

    .line 146
    :cond_4
    invoke-virtual {p1}, Ljrz;->b()Lhbk;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    :goto_0
    iget-object v0, p1, Lhbk;->d:Ljava/lang/String;

    .line 151
    .line 152
    invoke-virtual {p2, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 153
    .line 154
    .line 155
    iget-object p2, p0, Ljuk;->t:Landroid/content/Context;

    .line 156
    .line 157
    invoke-static {p2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 158
    .line 159
    .line 160
    move-result-object p2

    .line 161
    invoke-virtual {p2}, Lduw;->c()Ldut;

    .line 162
    .line 163
    .line 164
    move-result-object p2

    .line 165
    iget v0, p0, Ljuk;->x:I

    .line 166
    .line 167
    new-instance v1, Landroid/graphics/drawable/ColorDrawable;

    .line 168
    .line 169
    invoke-direct {v1, v0}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 170
    .line 171
    .line 172
    invoke-virtual {p2, v1}, Lefu;->L(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 173
    .line 174
    .line 175
    move-result-object p2

    .line 176
    check-cast p2, Ldut;

    .line 177
    .line 178
    const v0, 0x7f0805fd

    .line 179
    .line 180
    .line 181
    invoke-virtual {p2, v0}, Lefu;->A(I)Lefu;

    .line 182
    .line 183
    .line 184
    move-result-object p2

    .line 185
    check-cast p2, Ldut;

    .line 186
    .line 187
    iget-object v0, p1, Lhbk;->c:Landroid/net/Uri;

    .line 188
    .line 189
    iget-object v1, p1, Lhbk;->e:Lqnz;

    .line 190
    .line 191
    invoke-static {v0, v1}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    move-result-object v0

    .line 195
    invoke-virtual {p2, v0}, Ldut;->k(Ljava/lang/Object;)Ldut;

    .line 196
    .line 197
    .line 198
    move-result-object p2

    .line 199
    iget-object v0, p0, Ljuk;->w:Lowj;

    .line 200
    .line 201
    invoke-virtual {p2, v0}, Ldut;->t(Legn;)V

    .line 202
    .line 203
    .line 204
    iget-object p0, p0, Ljuk;->v:Landroid/widget/TextView;

    .line 205
    .line 206
    iget-object p1, p1, Lhbk;->h:Ljava/lang/String;

    .line 207
    .line 208
    invoke-virtual {p0, p1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 209
    .line 210
    .line 211
    :goto_1
    return-void
.end method

.method public final I()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljuk;->t:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Ljuk;->w:Lowj;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lduw;->l(Legn;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Ljuk;->a:Landroid/view/View;

    .line 13
    .line 14
    const-string v0, ""

    .line 15
    .line 16
    invoke-virtual {p0, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    invoke-virtual {p0, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 21
    .line 22
    .line 23
    const/4 v0, 0x0

    .line 24
    invoke-virtual {p0, v0}, Landroid/view/View;->setSelected(Z)V

    .line 25
    .line 26
    .line 27
    const/4 v0, 0x1

    .line 28
    invoke-virtual {p0, v0}, Landroid/view/View;->setClickable(Z)V

    .line 29
    .line 30
    .line 31
    return-void
.end method

.method public final gA(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Ljava/lang/Boolean;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    iget-object p0, p0, Ljuk;->a:Landroid/view/View;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Landroid/view/View;->setSelected(Z)V

    .line 14
    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    xor-int/2addr p1, v0

    .line 18
    invoke-virtual {p0, p1}, Landroid/view/View;->setClickable(Z)V

    .line 19
    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 v0, 0x0

    .line 23
    :goto_0
    return v0
.end method
