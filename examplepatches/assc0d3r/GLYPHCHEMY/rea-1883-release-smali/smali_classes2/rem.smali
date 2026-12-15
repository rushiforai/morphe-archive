.class public final Lrem;
.super Ljz;
.source "PG"


# instance fields
.field private final a:I


# direct methods
.method public constructor <init>(I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    iput p1, p0, Lrem;->a:I

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V
    .locals 6

    .line 1
    invoke-virtual {p2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object p4

    .line 5
    instance-of v0, p4, Lld;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x1

    .line 9
    const/4 v3, -0x1

    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    check-cast p4, Lld;

    .line 13
    .line 14
    iget-object v0, p3, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 15
    .line 16
    instance-of v4, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 17
    .line 18
    if-eqz v4, :cond_2

    .line 19
    .line 20
    check-cast v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;

    .line 21
    .line 22
    iget-boolean p2, p4, Lld;->b:Z

    .line 23
    .line 24
    if-eqz p2, :cond_0

    .line 25
    .line 26
    invoke-virtual {p1}, Landroid/graphics/Rect;->setEmpty()V

    .line 27
    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_0
    invoke-virtual {p4}, Lld;->e()I

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    iget p3, v0, Landroid/support/v7/widget/StaggeredGridLayoutManager;->a:I

    .line 35
    .line 36
    if-eq p2, v3, :cond_1

    .line 37
    .line 38
    if-gt p3, v2, :cond_7

    .line 39
    .line 40
    :cond_1
    iget p0, p0, Lrem;->a:I

    .line 41
    .line 42
    invoke-virtual {p1, v1, p0, v1, p0}, Landroid/graphics/Rect;->set(IIII)V

    .line 43
    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_2
    invoke-virtual {p2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 47
    .line 48
    .line 49
    move-result-object p4

    .line 50
    instance-of v0, p4, Ljb;

    .line 51
    .line 52
    if-eqz v0, :cond_9

    .line 53
    .line 54
    check-cast p4, Ljb;

    .line 55
    .line 56
    iget-object v0, p3, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 57
    .line 58
    instance-of v4, v0, Landroid/support/v7/widget/GridLayoutManager;

    .line 59
    .line 60
    if-eqz v4, :cond_9

    .line 61
    .line 62
    check-cast v0, Landroid/support/v7/widget/GridLayoutManager;

    .line 63
    .line 64
    iget v4, v0, Landroid/support/v7/widget/GridLayoutManager;->b:I

    .line 65
    .line 66
    iget v5, p4, Ljb;->b:I

    .line 67
    .line 68
    iget p4, p4, Ljb;->a:I

    .line 69
    .line 70
    if-ne p4, v3, :cond_4

    .line 71
    .line 72
    invoke-virtual {p3, p2}, Landroid/support/v7/widget/RecyclerView;->ih(Landroid/view/View;)I

    .line 73
    .line 74
    .line 75
    move-result p2

    .line 76
    if-eq p2, v3, :cond_3

    .line 77
    .line 78
    iget-object p4, v0, Landroid/support/v7/widget/GridLayoutManager;->g:Ljc;

    .line 79
    .line 80
    invoke-virtual {p4, p2}, Ljc;->b(I)I

    .line 81
    .line 82
    .line 83
    move-result v5

    .line 84
    invoke-virtual {p4, p2, v4}, Ljc;->a(II)I

    .line 85
    .line 86
    .line 87
    move-result p2

    .line 88
    goto :goto_0

    .line 89
    :cond_3
    move p2, v3

    .line 90
    goto :goto_0

    .line 91
    :cond_4
    move p2, p4

    .line 92
    :goto_0
    if-lt v5, v4, :cond_5

    .line 93
    .line 94
    invoke-virtual {p1}, Landroid/graphics/Rect;->setEmpty()V

    .line 95
    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_5
    if-eq p2, v3, :cond_8

    .line 99
    .line 100
    if-le v4, v2, :cond_8

    .line 101
    .line 102
    invoke-virtual {p3}, Landroid/support/v7/widget/RecyclerView;->getLayoutDirection()I

    .line 103
    .line 104
    .line 105
    move-result p3

    .line 106
    if-ne p3, v2, :cond_6

    .line 107
    .line 108
    sub-int p2, v4, p2

    .line 109
    .line 110
    sub-int/2addr p2, v5

    .line 111
    :cond_6
    move p3, v4

    .line 112
    move v2, v5

    .line 113
    :cond_7
    iget p0, p0, Lrem;->a:I

    .line 114
    .line 115
    sub-int p4, p3, v2

    .line 116
    .line 117
    shl-int/lit8 v0, p0, 0x1

    .line 118
    .line 119
    mul-int/2addr p2, v0

    .line 120
    mul-int/2addr p4, v0

    .line 121
    div-int/2addr p4, p3

    .line 122
    div-int/2addr p2, p3

    .line 123
    sub-int/2addr p4, p2

    .line 124
    invoke-virtual {p1, p2, p0, p4, p0}, Landroid/graphics/Rect;->set(IIII)V

    .line 125
    .line 126
    .line 127
    goto :goto_1

    .line 128
    :cond_8
    iget p0, p0, Lrem;->a:I

    .line 129
    .line 130
    invoke-virtual {p1, v1, p0, v1, p0}, Landroid/graphics/Rect;->set(IIII)V

    .line 131
    .line 132
    .line 133
    goto :goto_1

    .line 134
    :cond_9
    invoke-virtual {p1}, Landroid/graphics/Rect;->setEmpty()V

    .line 135
    .line 136
    .line 137
    :goto_1
    return-void
.end method
