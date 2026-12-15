.class public final Lvup;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvun;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;I)V
    .locals 0

    .line 12
    iput p2, p0, Lvup;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lvup;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lcom/google/android/material/appbar/CollapsingToolbarLayout;I)V
    .locals 0

    .line 1
    iput p2, p0, Lvup;->$cid:I

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lvup;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/material/appbar/AppBarLayout;I)V
    .locals 8

    .line 1
    iget v0, p0, Lvup;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lvup;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;

    .line 8
    .line 9
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/preference/VoiceCorrectionListFragment;->as:Landroid/view/View;

    .line 10
    .line 11
    if-eqz p0, :cond_6

    .line 12
    .line 13
    invoke-virtual {p1}, Lcom/google/android/material/appbar/AppBarLayout;->f()I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    add-int/2addr p1, p2

    .line 18
    neg-int p1, p1

    .line 19
    int-to-float p1, p1

    .line 20
    invoke-virtual {p0, p1}, Landroid/view/View;->setTranslationY(F)V

    .line 21
    .line 22
    .line 23
    return-void

    .line 24
    :cond_0
    check-cast p0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;

    .line 25
    .line 26
    iput p2, p0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->e:I

    .line 27
    .line 28
    iget-object p1, p0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->f:Lbqj;

    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    invoke-virtual {p1}, Lbqj;->d()I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    goto :goto_0

    .line 38
    :cond_1
    move p1, v0

    .line 39
    :goto_0
    invoke-virtual {p0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->getChildCount()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    move v2, v0

    .line 44
    :goto_1
    if-ge v2, v1, :cond_4

    .line 45
    .line 46
    invoke-virtual {p0, v2}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->getChildAt(I)Landroid/view/View;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    check-cast v4, Lvuo;

    .line 55
    .line 56
    invoke-static {v3}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->j(Landroid/view/View;)Laekv;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    iget v6, v4, Lvuo;->a:I

    .line 61
    .line 62
    const/4 v7, 0x1

    .line 63
    if-eq v6, v7, :cond_2

    .line 64
    .line 65
    const/4 v3, 0x2

    .line 66
    if-ne v6, v3, :cond_3

    .line 67
    .line 68
    neg-int v3, p2

    .line 69
    iget v4, v4, Lvuo;->b:F

    .line 70
    .line 71
    int-to-float v3, v3

    .line 72
    mul-float/2addr v3, v4

    .line 73
    invoke-static {v3}, Ljava/lang/Math;->round(F)I

    .line 74
    .line 75
    .line 76
    move-result v3

    .line 77
    invoke-virtual {v5, v3}, Laekv;->g(I)Z

    .line 78
    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_2
    neg-int v4, p2

    .line 82
    invoke-virtual {p0, v3}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->a(Landroid/view/View;)I

    .line 83
    .line 84
    .line 85
    move-result v3

    .line 86
    invoke-static {v4, v0, v3}, Lbou;->r(III)I

    .line 87
    .line 88
    .line 89
    move-result v3

    .line 90
    invoke-virtual {v5, v3}, Laekv;->g(I)Z

    .line 91
    .line 92
    .line 93
    :cond_3
    :goto_2
    add-int/lit8 v2, v2, 0x1

    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_4
    invoke-virtual {p0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->h()V

    .line 97
    .line 98
    .line 99
    iget-object v0, p0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->d:Landroid/graphics/drawable/Drawable;

    .line 100
    .line 101
    if-eqz v0, :cond_5

    .line 102
    .line 103
    if-lez p1, :cond_5

    .line 104
    .line 105
    invoke-virtual {p0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->postInvalidateOnAnimation()V

    .line 106
    .line 107
    .line 108
    :cond_5
    invoke-virtual {p0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->getHeight()I

    .line 109
    .line 110
    .line 111
    move-result v0

    .line 112
    invoke-virtual {p0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->getMinimumHeight()I

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    sub-int v1, v0, v1

    .line 117
    .line 118
    invoke-virtual {p0}, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->b()I

    .line 119
    .line 120
    .line 121
    move-result v2

    .line 122
    sub-int/2addr v0, v2

    .line 123
    iget v2, p0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->e:I

    .line 124
    .line 125
    sub-int/2addr v1, p1

    .line 126
    add-int/2addr v2, v1

    .line 127
    invoke-static {p2}, Ljava/lang/Math;->abs(I)I

    .line 128
    .line 129
    .line 130
    move-result p1

    .line 131
    int-to-float p1, p1

    .line 132
    iget-object p2, p0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->a:Lvzi;

    .line 133
    .line 134
    int-to-float v0, v0

    .line 135
    int-to-float v1, v1

    .line 136
    div-float/2addr v0, v1

    .line 137
    const/high16 v3, 0x3f800000    # 1.0f

    .line 138
    .line 139
    invoke-static {v3, v0}, Ljava/lang/Math;->min(FF)F

    .line 140
    .line 141
    .line 142
    move-result v4

    .line 143
    invoke-virtual {p2, v4}, Lvzi;->A(F)V

    .line 144
    .line 145
    .line 146
    iput v2, p2, Lvzi;->d:I

    .line 147
    .line 148
    div-float/2addr p1, v1

    .line 149
    invoke-virtual {p2, p1}, Lvzi;->z(F)V

    .line 150
    .line 151
    .line 152
    iget-object p0, p0, Lcom/google/android/material/appbar/CollapsingToolbarLayout;->b:Lvzi;

    .line 153
    .line 154
    invoke-static {v3, v0}, Ljava/lang/Math;->min(FF)F

    .line 155
    .line 156
    .line 157
    move-result p2

    .line 158
    invoke-virtual {p0, p2}, Lvzi;->A(F)V

    .line 159
    .line 160
    .line 161
    iput v2, p0, Lvzi;->d:I

    .line 162
    .line 163
    invoke-virtual {p0, p1}, Lvzi;->z(F)V

    .line 164
    .line 165
    .line 166
    :cond_6
    return-void
.end method
