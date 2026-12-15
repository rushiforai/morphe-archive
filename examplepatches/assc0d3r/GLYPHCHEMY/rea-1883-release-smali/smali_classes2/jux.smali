.class public final Ljux;
.super Lrek;
.source "PG"


# instance fields
.field private final A:Ldis;

.field public final s:Ljava/util/function/BiConsumer;

.field public final t:Ljava/util/function/BiConsumer;

.field private final u:Landroid/content/Context;

.field private final v:Landroid/widget/TextView;

.field private final w:Landroid/widget/ImageView;

.field private final x:Lcom/google/android/material/button/MaterialButton;

.field private final y:Landroid/widget/ImageView;

.field private final z:Lwyx;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/view/View;Ldis;Ljava/util/function/BiConsumer;Ljava/util/function/BiConsumer;)V
    .locals 1

    .line 1
    invoke-direct {p0, p2}, Lrek;-><init>(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljux;->u:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p3, p0, Ljux;->A:Ldis;

    .line 7
    .line 8
    sget-object p1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 9
    .line 10
    const p3, 0x7f0b0697

    .line 11
    .line 12
    .line 13
    invoke-virtual {p2, p3, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    const p3, 0x7f0b0699

    .line 17
    .line 18
    .line 19
    invoke-virtual {p2, p3, p1}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    const p1, 0x7f0b06d4

    .line 23
    .line 24
    .line 25
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    check-cast p1, Landroid/widget/TextView;

    .line 30
    .line 31
    iput-object p1, p0, Ljux;->v:Landroid/widget/TextView;

    .line 32
    .line 33
    const p1, 0x7f0b28fe

    .line 34
    .line 35
    .line 36
    invoke-static {p2, p1}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Landroid/widget/ImageView;

    .line 41
    .line 42
    iput-object p1, p0, Ljux;->w:Landroid/widget/ImageView;

    .line 43
    .line 44
    const p3, 0x7f0b28fa

    .line 45
    .line 46
    .line 47
    invoke-static {p2, p3}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 48
    .line 49
    .line 50
    move-result-object p3

    .line 51
    check-cast p3, Lcom/google/android/material/button/MaterialButton;

    .line 52
    .line 53
    iput-object p3, p0, Ljux;->x:Lcom/google/android/material/button/MaterialButton;

    .line 54
    .line 55
    const p3, 0x7f0b031a

    .line 56
    .line 57
    .line 58
    invoke-static {p2, p3}, Lboz;->b(Landroid/view/View;I)Landroid/view/View;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    check-cast p2, Landroid/widget/ImageView;

    .line 63
    .line 64
    iput-object p2, p0, Ljux;->y:Landroid/widget/ImageView;

    .line 65
    .line 66
    new-instance p2, Lwys;

    .line 67
    .line 68
    const/4 p3, 0x4

    .line 69
    invoke-direct {p2, p3}, Lwym;-><init>(I)V

    .line 70
    .line 71
    .line 72
    new-instance p3, Lowj;

    .line 73
    .line 74
    const/4 v0, 0x0

    .line 75
    invoke-direct {p3, p1, v0}, Lowj;-><init>(Landroid/widget/ImageView;Z)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p2, p3}, Lwys;->h(Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {p2}, Lwys;->g()Lwyx;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    iput-object p1, p0, Ljux;->z:Lwyx;

    .line 86
    .line 87
    iput-object p4, p0, Ljux;->s:Ljava/util/function/BiConsumer;

    .line 88
    .line 89
    iput-object p5, p0, Ljux;->t:Ljava/util/function/BiConsumer;

    .line 90
    .line 91
    return-void
.end method


# virtual methods
.method public final synthetic G(Ljava/lang/Object;I)V
    .locals 8

    .line 1
    check-cast p1, Ljro;

    .line 2
    .line 3
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    iget-object v0, p0, Ljux;->v:Landroid/widget/TextView;

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    new-array v2, v1, [Landroid/widget/TextView;

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    aput-object v0, v2, v3

    .line 14
    .line 15
    iget-object v4, p0, Ljux;->a:Landroid/view/View;

    .line 16
    .line 17
    invoke-static {v4, v2}, Ljvi;->b(Landroid/view/View;[Landroid/widget/TextView;)V

    .line 18
    .line 19
    .line 20
    iget-object v2, p2, Lhbk;->h:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0, p1}, Ljux;->J(Ljro;)V

    .line 26
    .line 27
    .line 28
    iget-object v2, p2, Lhbk;->d:Ljava/lang/String;

    .line 29
    .line 30
    invoke-virtual {v4, v2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 31
    .line 32
    .line 33
    new-instance v2, Ljdi;

    .line 34
    .line 35
    const/16 v5, 0xe

    .line 36
    .line 37
    invoke-direct {v2, p0, p1, v5}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v4, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 44
    .line 45
    .line 46
    new-array v0, v1, [Lhbh;

    .line 47
    .line 48
    aput-object p2, v0, v3

    .line 49
    .line 50
    invoke-static {v0}, Lwcs;->aa([Ljava/lang/Object;)Ljava/util/ArrayList;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    iget-object v1, p2, Lhbk;->g:Lwyx;

    .line 55
    .line 56
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 57
    .line 58
    .line 59
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 60
    .line 61
    .line 62
    move-result v1

    .line 63
    iget-object v2, p0, Ljux;->z:Lwyx;

    .line 64
    .line 65
    move-object v4, v2

    .line 66
    check-cast v4, Lxed;

    .line 67
    .line 68
    iget v4, v4, Lxed;->d:I

    .line 69
    .line 70
    invoke-static {v1, v4}, Ljava/lang/Math;->min(II)I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    move v4, v3

    .line 75
    :goto_0
    if-ge v4, v1, :cond_0

    .line 76
    .line 77
    iget-object v5, p0, Ljux;->u:Landroid/content/Context;

    .line 78
    .line 79
    invoke-static {v5}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    invoke-virtual {v5}, Lduw;->c()Ldut;

    .line 84
    .line 85
    .line 86
    move-result-object v5

    .line 87
    invoke-interface {v0, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v6

    .line 91
    check-cast v6, Lhbh;

    .line 92
    .line 93
    invoke-interface {v6}, Lhbh;->a()Landroid/net/Uri;

    .line 94
    .line 95
    .line 96
    move-result-object v6

    .line 97
    iget-object v7, p2, Lhbk;->e:Lqnz;

    .line 98
    .line 99
    invoke-static {v6, v7}, Lowi;->c(Landroid/net/Uri;Lqnz;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v6

    .line 103
    invoke-virtual {v5, v6}, Ldut;->k(Ljava/lang/Object;)Ldut;

    .line 104
    .line 105
    .line 106
    move-result-object v5

    .line 107
    invoke-virtual {v2, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v6

    .line 111
    check-cast v6, Lowj;

    .line 112
    .line 113
    invoke-virtual {v5, v6}, Ldut;->t(Legn;)V

    .line 114
    .line 115
    .line 116
    add-int/lit8 v4, v4, 0x1

    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_0
    invoke-virtual {p1}, Ljro;->b()I

    .line 120
    .line 121
    .line 122
    move-result p1

    .line 123
    const/4 p2, 0x2

    .line 124
    if-ne p1, p2, :cond_1

    .line 125
    .line 126
    iget-object p1, p0, Ljux;->y:Landroid/widget/ImageView;

    .line 127
    .line 128
    iget-object p0, p0, Ljux;->u:Landroid/content/Context;

    .line 129
    .line 130
    const p2, 0x7f0805fc

    .line 131
    .line 132
    .line 133
    invoke-virtual {p0, p2}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 134
    .line 135
    .line 136
    move-result-object p0

    .line 137
    invoke-virtual {p1, p0}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 138
    .line 139
    .line 140
    invoke-virtual {p1, v3}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 141
    .line 142
    .line 143
    :cond_1
    return-void
.end method

.method public final I()V
    .locals 3

    .line 1
    iget-object v0, p0, Ljux;->v:Landroid/widget/TextView;

    .line 2
    .line 3
    const-string v1, ""

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Landroid/widget/TextView;->setText(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    invoke-virtual {v0, v2}, Landroid/widget/TextView;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Ljux;->a:Landroid/view/View;

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Ljux;->x:Lcom/google/android/material/button/MaterialButton;

    .line 21
    .line 22
    invoke-virtual {v0, v2}, Lcom/google/android/material/button/MaterialButton;->o(Landroid/graphics/drawable/Drawable;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0, v1}, Lcom/google/android/material/button/MaterialButton;->setText(Ljava/lang/CharSequence;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, v2}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 29
    .line 30
    .line 31
    iget-object v0, p0, Ljux;->y:Landroid/widget/ImageView;

    .line 32
    .line 33
    invoke-virtual {v0, v2}, Landroid/widget/ImageView;->setImageDrawable(Landroid/graphics/drawable/Drawable;)V

    .line 34
    .line 35
    .line 36
    const/16 v1, 0x8

    .line 37
    .line 38
    invoke-virtual {v0, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 39
    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    :goto_0
    iget-object v1, p0, Ljux;->z:Lwyx;

    .line 43
    .line 44
    move-object v2, v1

    .line 45
    check-cast v2, Lxed;

    .line 46
    .line 47
    iget v2, v2, Lxed;->d:I

    .line 48
    .line 49
    if-ge v0, v2, :cond_0

    .line 50
    .line 51
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Lowj;

    .line 56
    .line 57
    iget-object v2, p0, Ljux;->u:Landroid/content/Context;

    .line 58
    .line 59
    invoke-static {v2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-virtual {v2, v1}, Lduw;->l(Legn;)V

    .line 64
    .line 65
    .line 66
    add-int/lit8 v0, v0, 0x1

    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_0
    return-void
.end method

.method public final J(Ljro;)V
    .locals 5

    .line 1
    iget-object v0, p0, Ljux;->a:Landroid/view/View;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Ljux;->A:Ldis;

    .line 8
    .line 9
    invoke-virtual {p1}, Ljro;->d()Lhbk;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v1, v2}, Ldis;->n(Lhbk;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    iget-object v2, p0, Ljux;->x:Lcom/google/android/material/button/MaterialButton;

    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    const/4 v4, 0x0

    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    invoke-virtual {v2, v3}, Lcom/google/android/material/button/MaterialButton;->setSelected(Z)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {v2, v4}, Lcom/google/android/material/button/MaterialButton;->setText(Ljava/lang/CharSequence;)V

    .line 27
    .line 28
    .line 29
    const v1, 0x7f140dad

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    invoke-virtual {v2, v0}, Lcom/google/android/material/button/MaterialButton;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 37
    .line 38
    .line 39
    iget-object v0, p0, Ljux;->u:Landroid/content/Context;

    .line 40
    .line 41
    const v1, 0x7f080442

    .line 42
    .line 43
    .line 44
    invoke-virtual {v0, v1}, Landroid/content/Context;->getDrawable(I)Landroid/graphics/drawable/Drawable;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    invoke-virtual {v2, v0}, Lcom/google/android/material/button/MaterialButton;->o(Landroid/graphics/drawable/Drawable;)V

    .line 49
    .line 50
    .line 51
    new-instance v0, Ljdi;

    .line 52
    .line 53
    const/16 v1, 0xc

    .line 54
    .line 55
    invoke-direct {v0, p0, p1, v1}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v2, v0}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 59
    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_0
    const/4 v1, 0x0

    .line 63
    invoke-virtual {v2, v1}, Lcom/google/android/material/button/MaterialButton;->setSelected(Z)V

    .line 64
    .line 65
    .line 66
    invoke-virtual {v2, v4}, Lcom/google/android/material/button/MaterialButton;->o(Landroid/graphics/drawable/Drawable;)V

    .line 67
    .line 68
    .line 69
    invoke-virtual {v2, v4}, Lcom/google/android/material/button/MaterialButton;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 70
    .line 71
    .line 72
    const v1, 0x7f1404e9

    .line 73
    .line 74
    .line 75
    invoke-virtual {v0, v1}, Landroid/content/res/Resources;->getString(I)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-virtual {v2, v0}, Lcom/google/android/material/button/MaterialButton;->setText(Ljava/lang/CharSequence;)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v2, v3}, Lgr;->setAllCaps(Z)V

    .line 83
    .line 84
    .line 85
    new-instance v0, Ljdi;

    .line 86
    .line 87
    const/16 v1, 0xd

    .line 88
    .line 89
    invoke-direct {v0, p0, p1, v1}, Ljdi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v2, v0}, Lcom/google/android/material/button/MaterialButton;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 93
    .line 94
    .line 95
    :goto_0
    return-void
.end method
