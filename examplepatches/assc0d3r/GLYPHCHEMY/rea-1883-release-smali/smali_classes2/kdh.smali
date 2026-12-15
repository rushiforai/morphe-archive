.class public final Lkdh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkbk;


# instance fields
.field final synthetic a:I

.field final synthetic b:Ljava/util/List;

.field final synthetic c:Ljava/util/List;

.field final synthetic d:Ljava/util/List;


# direct methods
.method public constructor <init>(ILjava/util/List;Ljava/util/List;Ljava/util/List;)V
    .locals 0

    .line 1
    iput p1, p0, Lkdh;->a:I

    .line 2
    .line 3
    iput-object p2, p0, Lkdh;->b:Ljava/util/List;

    .line 4
    .line 5
    iput-object p3, p0, Lkdh;->c:Ljava/util/List;

    .line 6
    .line 7
    iput-object p4, p0, Lkdh;->d:Ljava/util/List;

    .line 8
    .line 9
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method private final i(ILandroid/view/View;IIII)V
    .locals 4

    .line 1
    invoke-virtual {p2, p3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p3

    .line 5
    iget-object v0, p0, Lkdh;->b:Ljava/util/List;

    .line 6
    .line 7
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    if-ge p6, v1, :cond_3

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    invoke-virtual {p3, v1}, Landroid/view/View;->setVisibility(I)V

    .line 16
    .line 17
    .line 18
    const/4 v3, 0x1

    .line 19
    invoke-virtual {p3, v3}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p2, p4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 23
    .line 24
    .line 25
    move-result-object p4

    .line 26
    check-cast p4, Landroid/widget/ImageView;

    .line 27
    .line 28
    invoke-virtual {p2, p5}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 29
    .line 30
    .line 31
    move-result-object p5

    .line 32
    check-cast p5, Landroid/widget/ImageView;

    .line 33
    .line 34
    invoke-virtual {p5, p1}, Landroid/widget/ImageView;->setImageResource(I)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p5, v1}, Landroid/widget/ImageView;->setVisibility(I)V

    .line 38
    .line 39
    .line 40
    invoke-interface {v0, p6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/lang/Object;)Ljava/util/function/Supplier;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Landroid/net/Uri;

    .line 53
    .line 54
    if-eqz p1, :cond_0

    .line 55
    .line 56
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 57
    .line 58
    .line 59
    move-result-object p2

    .line 60
    invoke-static {p2}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 61
    .line 62
    .line 63
    move-result-object p2

    .line 64
    invoke-virtual {p2, p1}, Lduw;->f(Landroid/net/Uri;)Ldut;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    invoke-virtual {p1, p4}, Ldut;->r(Landroid/widget/ImageView;)V

    .line 69
    .line 70
    .line 71
    :cond_0
    iget-object p1, p0, Lkdh;->c:Ljava/util/List;

    .line 72
    .line 73
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 74
    .line 75
    .line 76
    move-result p2

    .line 77
    if-ge p6, p2, :cond_1

    .line 78
    .line 79
    invoke-interface {p1, p6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    check-cast p1, Ljava/lang/CharSequence;

    .line 84
    .line 85
    invoke-virtual {p3, p1}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 86
    .line 87
    .line 88
    :cond_1
    iget-object p0, p0, Lkdh;->d:Ljava/util/List;

    .line 89
    .line 90
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 91
    .line 92
    .line 93
    move-result p1

    .line 94
    const p2, 0x7f0b035a

    .line 95
    .line 96
    .line 97
    if-ge p6, p1, :cond_2

    .line 98
    .line 99
    invoke-interface {p0, p6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object p0

    .line 103
    check-cast p0, Landroid/view/View$OnClickListener;

    .line 104
    .line 105
    invoke-virtual {p3, p0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 106
    .line 107
    .line 108
    const p0, 0x7f1502eb

    .line 109
    .line 110
    .line 111
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-virtual {p3, p2, p0}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 116
    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_2
    invoke-virtual {p3, v2}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {p3, v1}, Landroid/view/View;->setClickable(Z)V

    .line 123
    .line 124
    .line 125
    invoke-virtual {p3, p2, v2}, Landroid/view/View;->setTag(ILjava/lang/Object;)V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_3
    const/4 p0, 0x4

    .line 130
    invoke-virtual {p3, p0}, Landroid/view/View;->setVisibility(I)V

    .line 131
    .line 132
    .line 133
    invoke-virtual {p3, v2}, Landroid/view/View;->setContentDescription(Ljava/lang/CharSequence;)V

    .line 134
    .line 135
    .line 136
    const/4 p0, 0x2

    .line 137
    invoke-virtual {p3, p0}, Landroid/view/View;->setImportantForAccessibility(I)V

    .line 138
    .line 139
    .line 140
    :goto_0
    return-void
.end method

.method private static final j(Landroid/view/View;II)V
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p1, v0}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p1, v0}, Landroid/view/View;->setClickable(Z)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    check-cast p1, Landroid/widget/ImageView;

    .line 18
    .line 19
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-static {p0}, Lowi;->b(Landroid/content/Context;)Lduw;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-virtual {p0, p1}, Lduw;->k(Landroid/view/View;)V

    .line 28
    .line 29
    .line 30
    return-void
.end method


# virtual methods
.method public final synthetic a(Landroid/view/ViewGroup;)Landroid/view/View;
    .locals 0

    .line 1
    invoke-static {}, Lkvl;->J()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final b()Ljava/util/function/Function;
    .locals 0

    .line 1
    sget-object p0, Lkdl;->h:Ljava/util/function/Function;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Landroid/view/View;)V
    .locals 7

    .line 1
    iget v1, p0, Lkdh;->a:I

    .line 2
    .line 3
    const v5, 0x7f0b03da

    .line 4
    .line 5
    .line 6
    const/4 v6, 0x0

    .line 7
    const v3, 0x7f0b03dd

    .line 8
    .line 9
    .line 10
    const v4, 0x7f0b03d7

    .line 11
    .line 12
    .line 13
    move-object v0, p0

    .line 14
    move-object v2, p1

    .line 15
    invoke-direct/range {v0 .. v6}, Lkdh;->i(ILandroid/view/View;IIII)V

    .line 16
    .line 17
    .line 18
    const v5, 0x7f0b03db

    .line 19
    .line 20
    .line 21
    const/4 v6, 0x1

    .line 22
    const v3, 0x7f0b03de

    .line 23
    .line 24
    .line 25
    const v4, 0x7f0b03d8

    .line 26
    .line 27
    .line 28
    invoke-direct/range {v0 .. v6}, Lkdh;->i(ILandroid/view/View;IIII)V

    .line 29
    .line 30
    .line 31
    const v5, 0x7f0b03dc

    .line 32
    .line 33
    .line 34
    const/4 v6, 0x2

    .line 35
    const v3, 0x7f0b03df

    .line 36
    .line 37
    .line 38
    const v4, 0x7f0b03d9

    .line 39
    .line 40
    .line 41
    invoke-direct/range {v0 .. v6}, Lkdh;->i(ILandroid/view/View;IIII)V

    .line 42
    .line 43
    .line 44
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 1

    .line 1
    const p0, 0x7f0b03dd

    .line 2
    .line 3
    .line 4
    const v0, 0x7f0b03d7

    .line 5
    .line 6
    .line 7
    invoke-static {p1, p0, v0}, Lkdh;->j(Landroid/view/View;II)V

    .line 8
    .line 9
    .line 10
    const p0, 0x7f0b03de

    .line 11
    .line 12
    .line 13
    const v0, 0x7f0b03d8

    .line 14
    .line 15
    .line 16
    invoke-static {p1, p0, v0}, Lkdh;->j(Landroid/view/View;II)V

    .line 17
    .line 18
    .line 19
    const p0, 0x7f0b03df

    .line 20
    .line 21
    .line 22
    const v0, 0x7f0b03d9

    .line 23
    .line 24
    .line 25
    invoke-static {p1, p0, v0}, Lkdh;->j(Landroid/view/View;II)V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final synthetic e()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic f()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic g()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic h()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
