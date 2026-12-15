.class final Lrts;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lruw;


# instance fields
.field private final a:Landroid/content/res/ColorStateList;

.field private final b:I


# direct methods
.method public constructor <init>(Landroid/content/res/ColorStateList;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrts;->a:Landroid/content/res/ColorStateList;

    .line 5
    .line 6
    iput p2, p0, Lrts;->b:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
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
    .locals 3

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
    iget-object p0, p0, Lrts;->a:Landroid/content/res/ColorStateList;

    .line 11
    .line 12
    invoke-virtual {p1}, Lcom/google/android/material/button/MaterialButton;->F()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_7

    .line 17
    .line 18
    iget-object p1, p1, Lcom/google/android/material/button/MaterialButton;->b:Lvwh;

    .line 19
    .line 20
    iget-object v0, p1, Lvwh;->l:Landroid/content/res/ColorStateList;

    .line 21
    .line 22
    if-eq v0, p0, :cond_7

    .line 23
    .line 24
    iput-object p0, p1, Lvwh;->l:Landroid/content/res/ColorStateList;

    .line 25
    .line 26
    invoke-virtual {p1}, Lvwh;->g()V

    .line 27
    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    instance-of v0, p1, Lcom/google/android/material/card/MaterialCardView;

    .line 31
    .line 32
    if-eqz v0, :cond_3

    .line 33
    .line 34
    check-cast p1, Lcom/google/android/material/card/MaterialCardView;

    .line 35
    .line 36
    iget v0, p0, Lrts;->b:I

    .line 37
    .line 38
    iget-object v1, p1, Lcom/google/android/material/card/MaterialCardView;->f:Lvwm;

    .line 39
    .line 40
    iget v2, v1, Lvwm;->j:I

    .line 41
    .line 42
    if-eq v0, v2, :cond_1

    .line 43
    .line 44
    iput v0, v1, Lvwm;->j:I

    .line 45
    .line 46
    invoke-virtual {v1}, Lvwm;->l()V

    .line 47
    .line 48
    .line 49
    :cond_1
    invoke-virtual {p1}, Lcom/google/android/material/card/MaterialCardView;->invalidate()V

    .line 50
    .line 51
    .line 52
    iget-object p0, p0, Lrts;->a:Landroid/content/res/ColorStateList;

    .line 53
    .line 54
    iget-object v0, v1, Lvwm;->p:Landroid/content/res/ColorStateList;

    .line 55
    .line 56
    if-eq v0, p0, :cond_2

    .line 57
    .line 58
    iput-object p0, v1, Lvwm;->p:Landroid/content/res/ColorStateList;

    .line 59
    .line 60
    invoke-virtual {v1}, Lvwm;->l()V

    .line 61
    .line 62
    .line 63
    :cond_2
    invoke-virtual {p1}, Lcom/google/android/material/card/MaterialCardView;->invalidate()V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_3
    invoke-virtual {p1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 68
    .line 69
    .line 70
    move-result-object p1

    .line 71
    invoke-static {p1}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    if-eqz p1, :cond_7

    .line 76
    .line 77
    instance-of v0, p1, Lrvi;

    .line 78
    .line 79
    const/4 v1, 0x1

    .line 80
    if-eqz v0, :cond_4

    .line 81
    .line 82
    check-cast p1, Lrvi;

    .line 83
    .line 84
    iget v0, p0, Lrts;->b:I

    .line 85
    .line 86
    iget-object p0, p0, Lrts;->a:Landroid/content/res/ColorStateList;

    .line 87
    .line 88
    iget-object v2, p1, Lrvi;->a:Landroid/graphics/drawable/GradientDrawable;

    .line 89
    .line 90
    invoke-virtual {v2, v0, p0}, Landroid/graphics/drawable/GradientDrawable;->setStroke(ILandroid/content/res/ColorStateList;)V

    .line 91
    .line 92
    .line 93
    iput-boolean v1, p1, Lrvi;->h:Z

    .line 94
    .line 95
    invoke-virtual {p1}, Lrvi;->invalidateSelf()V

    .line 96
    .line 97
    .line 98
    goto :goto_0

    .line 99
    :cond_4
    instance-of v0, p1, Lrtk;

    .line 100
    .line 101
    if-eqz v0, :cond_6

    .line 102
    .line 103
    check-cast p1, Lrtk;

    .line 104
    .line 105
    iget v0, p0, Lrts;->b:I

    .line 106
    .line 107
    iget-object p0, p0, Lrts;->a:Landroid/content/res/ColorStateList;

    .line 108
    .line 109
    iput v0, p1, Lrtk;->g:I

    .line 110
    .line 111
    iget-object v2, p1, Lrtk;->c:Landroid/graphics/drawable/Drawable;

    .line 112
    .line 113
    if-gtz v0, :cond_5

    .line 114
    .line 115
    sget-object p0, Lrtk;->a:Landroid/content/res/ColorStateList;

    .line 116
    .line 117
    :cond_5
    invoke-virtual {v2, p0}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 118
    .line 119
    .line 120
    iget-object p0, p1, Lrtk;->e:Ljava/util/function/Consumer;

    .line 121
    .line 122
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    invoke-static {p0, v0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    iput-boolean v1, p1, Lrtk;->j:Z

    .line 130
    .line 131
    invoke-virtual {p1}, Lrtk;->invalidateSelf()V

    .line 132
    .line 133
    .line 134
    goto :goto_0

    .line 135
    :cond_6
    instance-of v0, p1, Landroid/graphics/drawable/GradientDrawable;

    .line 136
    .line 137
    if-eqz v0, :cond_7

    .line 138
    .line 139
    check-cast p1, Landroid/graphics/drawable/GradientDrawable;

    .line 140
    .line 141
    iget v0, p0, Lrts;->b:I

    .line 142
    .line 143
    iget-object p0, p0, Lrts;->a:Landroid/content/res/ColorStateList;

    .line 144
    .line 145
    invoke-virtual {p1, v0, p0}, Landroid/graphics/drawable/GradientDrawable;->setStroke(ILandroid/content/res/ColorStateList;)V

    .line 146
    .line 147
    .line 148
    :cond_7
    :goto_0
    return-void
.end method
