.class public final Ljvb;
.super Lrek;
.source "PG"


# instance fields
.field public final s:Ljava/util/function/BiConsumer;

.field private final t:Landroid/content/Context;

.field private final u:Lowj;

.field private final v:I


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/view/View;Ljava/util/function/BiConsumer;)V
    .locals 1

    .line 1
    invoke-direct {p0, p2}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljvb;->t:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p3, p0, Ljvb;->s:Ljava/util/function/BiConsumer;

    .line 7
    .line 8
    const p3, 0x7f0b28fc

    .line 9
    .line 10
    .line 11
    invoke-static {p2, p3}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    check-cast p2, Landroid/widget/ImageView;

    .line 16
    .line 17
    new-instance p3, Lowj;

    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    invoke-direct {p3, p2, v0}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 21
    .line 22
    .line 23
    iput-object p3, p0, Ljvb;->u:Lowj;

    .line 24
    .line 25
    invoke-static {p1}, Lppj;->q(Landroid/content/Context;)I

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    iput p1, p0, Ljvb;->v:I

    .line 30
    .line 31
    return-void
.end method


# virtual methods
.method public final bridge synthetic G(Ljava/lang/Object;I)V
    .locals 4

    .line 1
    check-cast p1, Ljrz;

    .line 2
    .line 3
    iget-object p2, p0, Ljvb;->a:Landroid/view/View;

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
    const/16 v2, 0x11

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
    iget-object p0, p0, Ljvb;->u:Lowj;

    .line 44
    .line 45
    const p1, 0x7f0804c4

    .line 46
    .line 47
    .line 48
    invoke-virtual {p0, p1, v3}, Lowj;->s(IZ)V

    .line 49
    .line 50
    .line 51
    const p0, 0x7f140da5

    .line 52
    .line 53
    .line 54
    invoke-virtual {v0, p0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {p2, p0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 59
    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_1
    iget-object p0, p0, Ljvb;->u:Lowj;

    .line 63
    .line 64
    const p1, 0x7f0804ca

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, p1, v3}, Lowj;->s(IZ)V

    .line 68
    .line 69
    .line 70
    const p0, 0x7f1404ff

    .line 71
    .line 72
    .line 73
    invoke-virtual {v0, p0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    invoke-virtual {p2, p0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 78
    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_2
    iget-object p0, p0, Ljvb;->u:Lowj;

    .line 82
    .line 83
    const p1, 0x7f0803fc

    .line 84
    .line 85
    .line 86
    invoke-virtual {p0, p1, v3}, Lowj;->s(IZ)V

    .line 87
    .line 88
    .line 89
    const p0, 0x7f140da8

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0, p0}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    invoke-virtual {p2, p0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_3
    invoke-virtual {p1}, Ljrz;->a()Ljry;

    .line 101
    .line 102
    .line 103
    move-result-object v0

    .line 104
    sget-object v1, Ljry;->a:Ljry;

    .line 105
    .line 106
    if-ne v0, v1, :cond_4

    .line 107
    .line 108
    invoke-virtual {p1}, Ljrz;->c()Lhbk;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    goto :goto_0

    .line 113
    :cond_4
    invoke-virtual {p1}, Ljrz;->b()Lhbk;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    :goto_0
    iget-object v0, p1, Lhbk;->d:Ljava/lang/String;

    .line 118
    .line 119
    invoke-virtual {p2, v0}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 120
    .line 121
    .line 122
    iget-object p2, p0, Ljvb;->t:Landroid/content/Context;

    .line 123
    .line 124
    invoke-static {p2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 125
    .line 126
    .line 127
    move-result-object p2

    .line 128
    invoke-virtual {p2}, Lduw;->c()Ldut;

    .line 129
    .line 130
    .line 131
    move-result-object p2

    .line 132
    iget v0, p0, Ljvb;->v:I

    .line 133
    .line 134
    new-instance v1, Landroid/graphics/drawable/ColorDrawable;

    .line 135
    .line 136
    invoke-direct {v1, v0}, Landroid/graphics/drawable/ColorDrawable;-><init>(I)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {p2, v1}, Lefu;->L(Landroid/graphics/drawable/Drawable;)Lefu;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    check-cast p2, Ldut;

    .line 144
    .line 145
    const v0, 0x7f0805fd

    .line 146
    .line 147
    .line 148
    invoke-virtual {p2, v0}, Lefu;->A(I)Lefu;

    .line 149
    .line 150
    .line 151
    move-result-object p2

    .line 152
    check-cast p2, Ldut;

    .line 153
    .line 154
    iget-object v0, p1, Lhbk;->c:Landroid/net/Uri;

    .line 155
    .line 156
    iget-object p1, p1, Lhbk;->e:Lqnz;

    .line 157
    .line 158
    invoke-static {v0, p1}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object p1

    .line 162
    invoke-virtual {p2, p1}, Ldut;->k(Ljava/lang/Object;)Ldut;

    .line 163
    .line 164
    .line 165
    move-result-object p1

    .line 166
    iget-object p0, p0, Ljvb;->u:Lowj;

    .line 167
    .line 168
    invoke-virtual {p1, p0}, Ldut;->t(Legn;)V

    .line 169
    .line 170
    .line 171
    :goto_1
    return-void
.end method

.method public final I()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljvb;->t:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Ljvb;->u:Lowj;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lduw;->l(Legn;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Ljvb;->a:Landroid/view/View;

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
    iget-object p0, p0, Ljvb;->a:Landroid/view/View;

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
