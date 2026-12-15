.class final Lruj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lruw;


# instance fields
.field private final a:Landroid/content/res/ColorStateList;


# direct methods
.method public constructor <init>(Landroid/content/res/ColorStateList;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lruj;->a:Landroid/content/res/ColorStateList;

    .line 5
    .line 6
    return-void
.end method

.method private final f(Landroid/graphics/drawable/RippleDrawable;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Landroid/graphics/drawable/RippleDrawable;->mutate()Landroid/graphics/drawable/Drawable;

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lruj;->a:Landroid/content/res/ColorStateList;

    .line 5
    .line 6
    invoke-virtual {p1, p0}, Landroid/graphics/drawable/RippleDrawable;->setColor(Landroid/content/res/ColorStateList;)V

    .line 7
    .line 8
    .line 9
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

.method public final c()Landroid/content/res/ColorStateList;
    .locals 0

    .line 1
    iget-object p0, p0, Lruj;->a:Landroid/content/res/ColorStateList;

    .line 2
    .line 3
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
    .locals 2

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
    iget-object p0, p0, Lruj;->a:Landroid/content/res/ColorStateList;

    .line 11
    .line 12
    invoke-virtual {p1, p0}, Lcom/google/android/material/button/MaterialButton;->v(Landroid/content/res/ColorStateList;)V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    instance-of v0, p1, Lcom/google/android/material/card/MaterialCardView;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    check-cast p1, Lcom/google/android/material/card/MaterialCardView;

    .line 21
    .line 22
    iget-object p0, p0, Lruj;->a:Landroid/content/res/ColorStateList;

    .line 23
    .line 24
    invoke-virtual {p1, p0}, Lcom/google/android/material/card/MaterialCardView;->g(Landroid/content/res/ColorStateList;)V

    .line 25
    .line 26
    .line 27
    goto :goto_1

    .line 28
    :cond_1
    instance-of v0, p1, Lcom/google/android/material/floatingactionbutton/FloatingActionButton;

    .line 29
    .line 30
    if-eqz v0, :cond_3

    .line 31
    .line 32
    check-cast p1, Lcom/google/android/material/floatingactionbutton/FloatingActionButton;

    .line 33
    .line 34
    iget-object p0, p0, Lruj;->a:Landroid/content/res/ColorStateList;

    .line 35
    .line 36
    iget-object v0, p1, Lcom/google/android/material/floatingactionbutton/FloatingActionButton;->a:Landroid/content/res/ColorStateList;

    .line 37
    .line 38
    if-eq v0, p0, :cond_6

    .line 39
    .line 40
    iput-object p0, p1, Lcom/google/android/material/floatingactionbutton/FloatingActionButton;->a:Landroid/content/res/ColorStateList;

    .line 41
    .line 42
    invoke-virtual {p1}, Lcom/google/android/material/floatingactionbutton/FloatingActionButton;->c()Lvyu;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    iget-object p1, p1, Lcom/google/android/material/floatingactionbutton/FloatingActionButton;->a:Landroid/content/res/ColorStateList;

    .line 47
    .line 48
    iget-object p0, p0, Lvyu;->n:Landroid/graphics/drawable/Drawable;

    .line 49
    .line 50
    instance-of v0, p0, Landroid/graphics/drawable/RippleDrawable;

    .line 51
    .line 52
    if-eqz v0, :cond_2

    .line 53
    .line 54
    invoke-static {p1}, Lwck;->a(Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p0, Landroid/graphics/drawable/RippleDrawable;

    .line 59
    .line 60
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/RippleDrawable;->setColor(Landroid/content/res/ColorStateList;)V

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_2
    if-eqz p0, :cond_6

    .line 65
    .line 66
    invoke-static {p1}, Lwck;->a(Landroid/content/res/ColorStateList;)Landroid/content/res/ColorStateList;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    invoke-virtual {p0, p1}, Landroid/graphics/drawable/Drawable;->setTintList(Landroid/content/res/ColorStateList;)V

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_3
    invoke-virtual {p1}, Landroid/view/View;->getBackground()Landroid/graphics/drawable/Drawable;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-static {v0}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    instance-of v1, v0, Landroid/graphics/drawable/RippleDrawable;

    .line 83
    .line 84
    if-eqz v1, :cond_4

    .line 85
    .line 86
    check-cast v0, Landroid/graphics/drawable/RippleDrawable;

    .line 87
    .line 88
    invoke-direct {p0, v0}, Lruj;->f(Landroid/graphics/drawable/RippleDrawable;)V

    .line 89
    .line 90
    .line 91
    goto :goto_0

    .line 92
    :cond_4
    instance-of v1, v0, Lrtk;

    .line 93
    .line 94
    if-eqz v1, :cond_5

    .line 95
    .line 96
    check-cast v0, Lrtk;

    .line 97
    .line 98
    iget-object v1, p0, Lruj;->a:Landroid/content/res/ColorStateList;

    .line 99
    .line 100
    iget-object v0, v0, Lrtk;->d:Landroid/graphics/drawable/RippleDrawable;

    .line 101
    .line 102
    invoke-virtual {v0, v1}, Landroid/graphics/drawable/RippleDrawable;->setColor(Landroid/content/res/ColorStateList;)V

    .line 103
    .line 104
    .line 105
    :cond_5
    :goto_0
    invoke-virtual {p1}, Landroid/view/View;->getForeground()Landroid/graphics/drawable/Drawable;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    invoke-static {p1}, Lrun;->a(Landroid/graphics/drawable/Drawable;)Landroid/graphics/drawable/Drawable;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    instance-of v0, p1, Landroid/graphics/drawable/RippleDrawable;

    .line 114
    .line 115
    if-eqz v0, :cond_6

    .line 116
    .line 117
    check-cast p1, Landroid/graphics/drawable/RippleDrawable;

    .line 118
    .line 119
    invoke-direct {p0, p1}, Lruj;->f(Landroid/graphics/drawable/RippleDrawable;)V

    .line 120
    .line 121
    .line 122
    :cond_6
    :goto_1
    return-void
.end method
