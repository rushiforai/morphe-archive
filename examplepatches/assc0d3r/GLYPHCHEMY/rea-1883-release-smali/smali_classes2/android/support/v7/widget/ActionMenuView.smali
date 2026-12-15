.class public Landroid/support/v7/widget/ActionMenuView;
.super Ljf;
.source "PG"

# interfaces
.implements Lfd;
.implements Lfr;


# instance fields
.field public a:Lfe;

.field public b:Z

.field public c:Lgj;

.field public d:Lfc;

.field public e:Lacjv;

.field private i:Landroid/content/Context;

.field private j:I

.field private k:Lfo;

.field private l:Z

.field private m:I

.field private n:I

.field private o:I


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    const/4 v0, 0x0

    .line 35
    invoke-direct {p0, p1, v0}, Landroid/support/v7/widget/ActionMenuView;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1, p2}, Ljf;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Ljf;->t()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    invoke-virtual {p2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    iget p2, p2, Landroid/util/DisplayMetrics;->density:F

    .line 16
    .line 17
    const/high16 v0, 0x42600000    # 56.0f

    .line 18
    .line 19
    mul-float/2addr v0, p2

    .line 20
    float-to-int v0, v0

    .line 21
    iput v0, p0, Landroid/support/v7/widget/ActionMenuView;->n:I

    .line 22
    .line 23
    const/high16 v0, 0x40800000    # 4.0f

    .line 24
    .line 25
    mul-float/2addr p2, v0

    .line 26
    float-to-int p2, p2

    .line 27
    iput p2, p0, Landroid/support/v7/widget/ActionMenuView;->o:I

    .line 28
    .line 29
    iput-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->i:Landroid/content/Context;

    .line 30
    .line 31
    const/4 p1, 0x0

    .line 32
    iput p1, p0, Landroid/support/v7/widget/ActionMenuView;->j:I

    .line 33
    .line 34
    return-void
.end method

.method public static final n()Lgm;
    .locals 2

    .line 1
    new-instance v0, Lgm;

    .line 2
    .line 3
    invoke-direct {v0}, Lgm;-><init>()V

    .line 4
    .line 5
    .line 6
    const/16 v1, 0x10

    .line 7
    .line 8
    iput v1, v0, Lgm;->gravity:I

    .line 9
    .line 10
    return-object v0
.end method

.method public static final o(Landroid/view/ViewGroup$LayoutParams;)Lgm;
    .locals 1

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    instance-of v0, p0, Lgm;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v0, Lgm;

    .line 8
    .line 9
    check-cast p0, Lgm;

    .line 10
    .line 11
    invoke-direct {v0, p0}, Lgm;-><init>(Lgm;)V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    new-instance v0, Lgm;

    .line 16
    .line 17
    invoke-direct {v0, p0}, Landroid/widget/LinearLayout$LayoutParams;-><init>(Landroid/view/ViewGroup$LayoutParams;)V

    .line 18
    .line 19
    .line 20
    :goto_0
    iget p0, v0, Lgm;->gravity:I

    .line 21
    .line 22
    if-gtz p0, :cond_2

    .line 23
    .line 24
    const/16 p0, 0x10

    .line 25
    .line 26
    iput p0, v0, Lgm;->gravity:I

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    invoke-static {}, Landroid/support/v7/widget/ActionMenuView;->n()Lgm;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    :cond_2
    :goto_1
    return-object v0
.end method


# virtual methods
.method public final a(Lfe;)V
    .locals 0

    .line 1
    iput-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 2
    .line 3
    return-void
.end method

.method public final b(Lfg;)Z
    .locals 2

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x0

    .line 5
    invoke-virtual {p0, p1, v0, v1}, Lfe;->z(Landroid/view/MenuItem;Lfp;I)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final c(Landroid/util/AttributeSet;)Lgm;
    .locals 1

    .line 1
    new-instance v0, Lgm;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-direct {v0, p0, p1}, Landroid/widget/LinearLayout$LayoutParams;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 8
    .line 9
    .line 10
    return-object v0
.end method

.method protected final checkLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Z
    .locals 0

    .line 1
    instance-of p0, p1, Lgm;

    .line 2
    .line 3
    return p0
.end method

.method protected final bridge synthetic d()Lje;
    .locals 0

    .line 1
    invoke-static {}, Landroid/support/v7/widget/ActionMenuView;->n()Lgm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final dispatchPopulateAccessibilityEvent(Landroid/view/accessibility/AccessibilityEvent;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final g()Landroid/view/Menu;
    .locals 4

    .line 1
    iget-object v0, p0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 2
    .line 3
    if-nez v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Lfe;

    .line 10
    .line 11
    invoke-direct {v1, v0}, Lfe;-><init>(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 15
    .line 16
    new-instance v2, Lgn;

    .line 17
    .line 18
    const/4 v3, 0x0

    .line 19
    invoke-direct {v2, p0, v3}, Lgn;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1, v2}, Lfe;->p(Lfc;)V

    .line 23
    .line 24
    .line 25
    new-instance v1, Lgj;

    .line 26
    .line 27
    invoke-direct {v1, v0}, Lgj;-><init>(Landroid/content/Context;)V

    .line 28
    .line 29
    .line 30
    iput-object v1, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 31
    .line 32
    invoke-virtual {v1}, Lgj;->p()V

    .line 33
    .line 34
    .line 35
    iget-object v0, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 36
    .line 37
    iget-object v1, p0, Landroid/support/v7/widget/ActionMenuView;->k:Lfo;

    .line 38
    .line 39
    if-nez v1, :cond_0

    .line 40
    .line 41
    new-instance v1, Lgl;

    .line 42
    .line 43
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 44
    .line 45
    .line 46
    :cond_0
    iput-object v1, v0, Let;->e:Lfo;

    .line 47
    .line 48
    iget-object v0, p0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 49
    .line 50
    iget-object v1, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 51
    .line 52
    iget-object v2, p0, Landroid/support/v7/widget/ActionMenuView;->i:Landroid/content/Context;

    .line 53
    .line 54
    invoke-virtual {v0, v1, v2}, Lfe;->h(Lfp;Landroid/content/Context;)V

    .line 55
    .line 56
    .line 57
    iget-object v0, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 58
    .line 59
    invoke-virtual {v0, p0}, Lgj;->j(Landroid/support/v7/widget/ActionMenuView;)V

    .line 60
    .line 61
    .line 62
    :cond_1
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 63
    .line 64
    return-object p0
.end method

.method protected final bridge synthetic generateDefaultLayoutParams()Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 1
    invoke-static {}, Landroid/support/v7/widget/ActionMenuView;->n()Lgm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final bridge synthetic generateLayoutParams(Landroid/util/AttributeSet;)Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/ActionMenuView;->c(Landroid/util/AttributeSet;)Lgm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method protected final bridge synthetic generateLayoutParams(Landroid/view/ViewGroup$LayoutParams;)Landroid/view/ViewGroup$LayoutParams;
    .locals 0

    .line 6
    invoke-static {p1}, Landroid/support/v7/widget/ActionMenuView;->o(Landroid/view/ViewGroup$LayoutParams;)Lgm;

    move-result-object p0

    return-object p0
.end method

.method public final h()V
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lgj;->n()V

    .line 6
    .line 7
    .line 8
    :cond_0
    return-void
.end method

.method public final i(Lfo;Lfc;)V
    .locals 0

    .line 1
    iput-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->k:Lfo;

    .line 2
    .line 3
    iput-object p2, p0, Landroid/support/v7/widget/ActionMenuView;->d:Lfc;

    .line 4
    .line 5
    return-void
.end method

.method public final j(I)V
    .locals 2

    .line 1
    iget v0, p0, Landroid/support/v7/widget/ActionMenuView;->j:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_1

    .line 4
    .line 5
    iput p1, p0, Landroid/support/v7/widget/ActionMenuView;->j:I

    .line 6
    .line 7
    if-nez p1, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->getContext()Landroid/content/Context;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iput-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->i:Landroid/content/Context;

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance v0, Landroid/view/ContextThemeWrapper;

    .line 17
    .line 18
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->getContext()Landroid/content/Context;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-direct {v0, v1, p1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Landroid/support/v7/widget/ActionMenuView;->i:Landroid/content/Context;

    .line 26
    .line 27
    :cond_1
    :goto_0
    return-void
.end method

.method public final bridge synthetic jm(Landroid/util/AttributeSet;)Lje;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/ActionMenuView;->c(Landroid/util/AttributeSet;)Lgm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method protected final bridge synthetic jn(Landroid/view/ViewGroup$LayoutParams;)Lje;
    .locals 0

    .line 1
    invoke-static {p1}, Landroid/support/v7/widget/ActionMenuView;->o(Landroid/view/ViewGroup$LayoutParams;)Lgm;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final k(Lgj;)V
    .locals 0

    .line 1
    iput-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 2
    .line 3
    invoke-virtual {p1, p0}, Lgj;->j(Landroid/support/v7/widget/ActionMenuView;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method protected final l(I)Z
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    add-int/lit8 v1, p1, -0x1

    .line 5
    .line 6
    invoke-virtual {p0, v1}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-virtual {p0, p1}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->getChildCount()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-ge p1, p0, :cond_0

    .line 19
    .line 20
    instance-of p0, v1, Lgk;

    .line 21
    .line 22
    if-eqz p0, :cond_0

    .line 23
    .line 24
    check-cast v1, Lgk;

    .line 25
    .line 26
    invoke-interface {v1}, Lgk;->c()Z

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    :cond_0
    if-lez p1, :cond_1

    .line 31
    .line 32
    instance-of p0, v2, Lgk;

    .line 33
    .line 34
    if-eqz p0, :cond_1

    .line 35
    .line 36
    check-cast v2, Lgk;

    .line 37
    .line 38
    invoke-interface {v2}, Lgk;->d()Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    or-int/2addr v0, p0

    .line 43
    :cond_1
    return v0
.end method

.method public final m()Z
    .locals 0

    .line 1
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lgj;->l()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final onConfigurationChanged(Landroid/content/res/Configuration;)V
    .locals 0

    .line 1
    invoke-super {p0, p1}, Ljf;->onConfigurationChanged(Landroid/content/res/Configuration;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1}, Let;->i()V

    .line 9
    .line 10
    .line 11
    iget-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 12
    .line 13
    invoke-virtual {p1}, Lgj;->l()Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    iget-object p1, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 20
    .line 21
    invoke-virtual {p1}, Lgj;->k()Z

    .line 22
    .line 23
    .line 24
    iget-object p0, p0, Landroid/support/v7/widget/ActionMenuView;->c:Lgj;

    .line 25
    .line 26
    invoke-virtual {p0}, Lgj;->m()Z

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final onDetachedFromWindow()V
    .locals 0

    .line 1
    invoke-super {p0}, Ljf;->onDetachedFromWindow()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/support/v7/widget/ActionMenuView;->h()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method protected final onLayout(ZIIII)V
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Landroid/support/v7/widget/ActionMenuView;->l:Z

    .line 4
    .line 5
    if-nez v1, :cond_0

    .line 6
    .line 7
    invoke-super/range {p0 .. p5}, Ljf;->onLayout(ZIIII)V

    .line 8
    .line 9
    .line 10
    return-void

    .line 11
    :cond_0
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getChildCount()I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    sub-int v2, p5, p3

    .line 16
    .line 17
    iget v3, v0, Ljf;->h:I

    .line 18
    .line 19
    sub-int v4, p4, p2

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingRight()I

    .line 22
    .line 23
    .line 24
    move-result v5

    .line 25
    sub-int v5, v4, v5

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingLeft()I

    .line 28
    .line 29
    .line 30
    move-result v6

    .line 31
    sub-int/2addr v5, v6

    .line 32
    invoke-static {v0}, Lly;->a(Landroid/view/View;)Z

    .line 33
    .line 34
    .line 35
    move-result v6

    .line 36
    const/4 v8, 0x0

    .line 37
    const/4 v9, 0x0

    .line 38
    const/4 v10, 0x0

    .line 39
    :goto_0
    div-int/lit8 v11, v2, 0x2

    .line 40
    .line 41
    const/16 v12, 0x8

    .line 42
    .line 43
    const/4 v13, 0x1

    .line 44
    if-ge v8, v1, :cond_5

    .line 45
    .line 46
    invoke-virtual {v0, v8}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 47
    .line 48
    .line 49
    move-result-object v14

    .line 50
    invoke-virtual {v14}, Landroid/view/View;->getVisibility()I

    .line 51
    .line 52
    .line 53
    move-result v15

    .line 54
    if-eq v15, v12, :cond_4

    .line 55
    .line 56
    invoke-virtual {v14}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 57
    .line 58
    .line 59
    move-result-object v12

    .line 60
    check-cast v12, Lgm;

    .line 61
    .line 62
    iget-boolean v15, v12, Lgm;->a:Z

    .line 63
    .line 64
    if-eqz v15, :cond_3

    .line 65
    .line 66
    invoke-virtual {v14}, Landroid/view/View;->getMeasuredWidth()I

    .line 67
    .line 68
    .line 69
    move-result v9

    .line 70
    invoke-virtual {v0, v8}, Landroid/support/v7/widget/ActionMenuView;->l(I)Z

    .line 71
    .line 72
    .line 73
    move-result v15

    .line 74
    if-eqz v15, :cond_1

    .line 75
    .line 76
    add-int/2addr v9, v3

    .line 77
    :cond_1
    invoke-virtual {v14}, Landroid/view/View;->getMeasuredHeight()I

    .line 78
    .line 79
    .line 80
    move-result v15

    .line 81
    if-eqz v6, :cond_2

    .line 82
    .line 83
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingLeft()I

    .line 84
    .line 85
    .line 86
    move-result v16

    .line 87
    iget v12, v12, Lgm;->leftMargin:I

    .line 88
    .line 89
    add-int v16, v16, v12

    .line 90
    .line 91
    add-int v12, v16, v9

    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_2
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getWidth()I

    .line 95
    .line 96
    .line 97
    move-result v16

    .line 98
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingRight()I

    .line 99
    .line 100
    .line 101
    move-result v17

    .line 102
    sub-int v16, v16, v17

    .line 103
    .line 104
    iget v12, v12, Lgm;->rightMargin:I

    .line 105
    .line 106
    sub-int v12, v16, v12

    .line 107
    .line 108
    sub-int v16, v12, v9

    .line 109
    .line 110
    :goto_1
    move/from16 v7, v16

    .line 111
    .line 112
    div-int/lit8 v16, v15, 0x2

    .line 113
    .line 114
    sub-int v11, v11, v16

    .line 115
    .line 116
    add-int/2addr v15, v11

    .line 117
    invoke-virtual {v14, v7, v11, v12, v15}, Landroid/view/View;->layout(IIII)V

    .line 118
    .line 119
    .line 120
    sub-int/2addr v5, v9

    .line 121
    move v9, v13

    .line 122
    goto :goto_2

    .line 123
    :cond_3
    invoke-virtual {v14}, Landroid/view/View;->getMeasuredWidth()I

    .line 124
    .line 125
    .line 126
    move-result v7

    .line 127
    iget v11, v12, Lgm;->leftMargin:I

    .line 128
    .line 129
    add-int/2addr v7, v11

    .line 130
    iget v11, v12, Lgm;->rightMargin:I

    .line 131
    .line 132
    add-int/2addr v7, v11

    .line 133
    sub-int/2addr v5, v7

    .line 134
    invoke-virtual {v0, v8}, Landroid/support/v7/widget/ActionMenuView;->l(I)Z

    .line 135
    .line 136
    .line 137
    add-int/lit8 v10, v10, 0x1

    .line 138
    .line 139
    :cond_4
    :goto_2
    add-int/lit8 v8, v8, 0x1

    .line 140
    .line 141
    goto :goto_0

    .line 142
    :cond_5
    if-ne v1, v13, :cond_7

    .line 143
    .line 144
    if-eqz v9, :cond_6

    .line 145
    .line 146
    move v1, v13

    .line 147
    goto :goto_3

    .line 148
    :cond_6
    const/4 v1, 0x0

    .line 149
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredWidth()I

    .line 154
    .line 155
    .line 156
    move-result v1

    .line 157
    invoke-virtual {v0}, Landroid/view/View;->getMeasuredHeight()I

    .line 158
    .line 159
    .line 160
    move-result v2

    .line 161
    div-int/lit8 v4, v4, 0x2

    .line 162
    .line 163
    div-int/lit8 v3, v1, 0x2

    .line 164
    .line 165
    div-int/lit8 v5, v2, 0x2

    .line 166
    .line 167
    sub-int/2addr v11, v5

    .line 168
    sub-int/2addr v4, v3

    .line 169
    add-int/2addr v1, v4

    .line 170
    add-int/2addr v2, v11

    .line 171
    invoke-virtual {v0, v4, v11, v1, v2}, Landroid/view/View;->layout(IIII)V

    .line 172
    .line 173
    .line 174
    return-void

    .line 175
    :cond_7
    :goto_3
    xor-int/2addr v9, v13

    .line 176
    sub-int/2addr v10, v9

    .line 177
    if-lez v10, :cond_8

    .line 178
    .line 179
    div-int v2, v5, v10

    .line 180
    .line 181
    goto :goto_4

    .line 182
    :cond_8
    const/4 v2, 0x0

    .line 183
    :goto_4
    const/4 v3, 0x0

    .line 184
    invoke-static {v3, v2}, Ljava/lang/Math;->max(II)I

    .line 185
    .line 186
    .line 187
    move-result v2

    .line 188
    if-eqz v6, :cond_a

    .line 189
    .line 190
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getWidth()I

    .line 191
    .line 192
    .line 193
    move-result v4

    .line 194
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingRight()I

    .line 195
    .line 196
    .line 197
    move-result v5

    .line 198
    sub-int/2addr v4, v5

    .line 199
    move v7, v3

    .line 200
    :goto_5
    if-ge v7, v1, :cond_c

    .line 201
    .line 202
    invoke-virtual {v0, v7}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 203
    .line 204
    .line 205
    move-result-object v3

    .line 206
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 207
    .line 208
    .line 209
    move-result-object v5

    .line 210
    check-cast v5, Lgm;

    .line 211
    .line 212
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 213
    .line 214
    .line 215
    move-result v6

    .line 216
    if-eq v6, v12, :cond_9

    .line 217
    .line 218
    iget-boolean v6, v5, Lgm;->a:Z

    .line 219
    .line 220
    if-nez v6, :cond_9

    .line 221
    .line 222
    iget v6, v5, Lgm;->rightMargin:I

    .line 223
    .line 224
    sub-int/2addr v4, v6

    .line 225
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredWidth()I

    .line 226
    .line 227
    .line 228
    move-result v6

    .line 229
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredHeight()I

    .line 230
    .line 231
    .line 232
    move-result v8

    .line 233
    div-int/lit8 v9, v8, 0x2

    .line 234
    .line 235
    sub-int v9, v11, v9

    .line 236
    .line 237
    sub-int v10, v4, v6

    .line 238
    .line 239
    add-int/2addr v8, v9

    .line 240
    invoke-virtual {v3, v10, v9, v4, v8}, Landroid/view/View;->layout(IIII)V

    .line 241
    .line 242
    .line 243
    iget v3, v5, Lgm;->leftMargin:I

    .line 244
    .line 245
    add-int/2addr v6, v3

    .line 246
    add-int/2addr v6, v2

    .line 247
    sub-int/2addr v4, v6

    .line 248
    :cond_9
    add-int/lit8 v7, v7, 0x1

    .line 249
    .line 250
    goto :goto_5

    .line 251
    :cond_a
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingLeft()I

    .line 252
    .line 253
    .line 254
    move-result v4

    .line 255
    move v7, v3

    .line 256
    :goto_6
    if-ge v7, v1, :cond_c

    .line 257
    .line 258
    invoke-virtual {v0, v7}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 259
    .line 260
    .line 261
    move-result-object v3

    .line 262
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 263
    .line 264
    .line 265
    move-result-object v5

    .line 266
    check-cast v5, Lgm;

    .line 267
    .line 268
    invoke-virtual {v3}, Landroid/view/View;->getVisibility()I

    .line 269
    .line 270
    .line 271
    move-result v6

    .line 272
    if-eq v6, v12, :cond_b

    .line 273
    .line 274
    iget-boolean v6, v5, Lgm;->a:Z

    .line 275
    .line 276
    if-nez v6, :cond_b

    .line 277
    .line 278
    iget v6, v5, Lgm;->leftMargin:I

    .line 279
    .line 280
    add-int/2addr v4, v6

    .line 281
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredWidth()I

    .line 282
    .line 283
    .line 284
    move-result v6

    .line 285
    invoke-virtual {v3}, Landroid/view/View;->getMeasuredHeight()I

    .line 286
    .line 287
    .line 288
    move-result v8

    .line 289
    div-int/lit8 v9, v8, 0x2

    .line 290
    .line 291
    sub-int v9, v11, v9

    .line 292
    .line 293
    add-int v10, v4, v6

    .line 294
    .line 295
    add-int/2addr v8, v9

    .line 296
    invoke-virtual {v3, v4, v9, v10, v8}, Landroid/view/View;->layout(IIII)V

    .line 297
    .line 298
    .line 299
    iget v3, v5, Lgm;->rightMargin:I

    .line 300
    .line 301
    add-int/2addr v6, v3

    .line 302
    add-int/2addr v6, v2

    .line 303
    add-int/2addr v4, v6

    .line 304
    :cond_b
    add-int/lit8 v7, v7, 0x1

    .line 305
    .line 306
    goto :goto_6

    .line 307
    :cond_c
    return-void
.end method

.method protected final onMeasure(II)V
    .locals 29

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Landroid/support/v7/widget/ActionMenuView;->l:Z

    .line 4
    .line 5
    invoke-static/range {p1 .. p1}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    const/4 v3, 0x1

    .line 10
    const/4 v4, 0x0

    .line 11
    const/high16 v5, 0x40000000    # 2.0f

    .line 12
    .line 13
    if-ne v2, v5, :cond_0

    .line 14
    .line 15
    move v2, v3

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v2, v4

    .line 18
    :goto_0
    iput-boolean v2, v0, Landroid/support/v7/widget/ActionMenuView;->l:Z

    .line 19
    .line 20
    if-eq v1, v2, :cond_1

    .line 21
    .line 22
    iput v4, v0, Landroid/support/v7/widget/ActionMenuView;->m:I

    .line 23
    .line 24
    :cond_1
    invoke-static/range {p1 .. p1}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    iget-boolean v2, v0, Landroid/support/v7/widget/ActionMenuView;->l:Z

    .line 29
    .line 30
    if-eqz v2, :cond_2

    .line 31
    .line 32
    iget-object v2, v0, Landroid/support/v7/widget/ActionMenuView;->a:Lfe;

    .line 33
    .line 34
    if-eqz v2, :cond_2

    .line 35
    .line 36
    iget v6, v0, Landroid/support/v7/widget/ActionMenuView;->m:I

    .line 37
    .line 38
    if-eq v1, v6, :cond_2

    .line 39
    .line 40
    iput v1, v0, Landroid/support/v7/widget/ActionMenuView;->m:I

    .line 41
    .line 42
    invoke-virtual {v2, v3}, Lfe;->l(Z)V

    .line 43
    .line 44
    .line 45
    :cond_2
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getChildCount()I

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    iget-boolean v2, v0, Landroid/support/v7/widget/ActionMenuView;->l:Z

    .line 50
    .line 51
    if-eqz v2, :cond_2c

    .line 52
    .line 53
    if-lez v1, :cond_2c

    .line 54
    .line 55
    invoke-static/range {p2 .. p2}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    invoke-static/range {p1 .. p1}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 60
    .line 61
    .line 62
    move-result v2

    .line 63
    invoke-static/range {p2 .. p2}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 64
    .line 65
    .line 66
    move-result v6

    .line 67
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingLeft()I

    .line 68
    .line 69
    .line 70
    move-result v7

    .line 71
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingRight()I

    .line 72
    .line 73
    .line 74
    move-result v8

    .line 75
    add-int/2addr v7, v8

    .line 76
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingTop()I

    .line 77
    .line 78
    .line 79
    move-result v8

    .line 80
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getPaddingBottom()I

    .line 81
    .line 82
    .line 83
    move-result v9

    .line 84
    add-int/2addr v8, v9

    .line 85
    const/4 v9, -0x2

    .line 86
    move/from16 v10, p2

    .line 87
    .line 88
    invoke-static {v10, v8, v9}, Landroid/support/v7/widget/ActionMenuView;->getChildMeasureSpec(III)I

    .line 89
    .line 90
    .line 91
    move-result v9

    .line 92
    sub-int/2addr v2, v7

    .line 93
    iget v7, v0, Landroid/support/v7/widget/ActionMenuView;->n:I

    .line 94
    .line 95
    div-int v10, v2, v7

    .line 96
    .line 97
    rem-int v11, v2, v7

    .line 98
    .line 99
    if-nez v10, :cond_3

    .line 100
    .line 101
    invoke-virtual {v0, v2, v4}, Landroid/support/v7/widget/ActionMenuView;->setMeasuredDimension(II)V

    .line 102
    .line 103
    .line 104
    return-void

    .line 105
    :cond_3
    div-int/2addr v11, v10

    .line 106
    add-int/2addr v7, v11

    .line 107
    invoke-virtual {v0}, Landroid/support/v7/widget/ActionMenuView;->getChildCount()I

    .line 108
    .line 109
    .line 110
    move-result v11

    .line 111
    move v12, v4

    .line 112
    move v13, v12

    .line 113
    move v14, v13

    .line 114
    move v15, v14

    .line 115
    move/from16 v18, v15

    .line 116
    .line 117
    move/from16 v19, v18

    .line 118
    .line 119
    const-wide/16 p1, 0x0

    .line 120
    .line 121
    const-wide/16 v16, 0x0

    .line 122
    .line 123
    :goto_1
    if-ge v14, v11, :cond_11

    .line 124
    .line 125
    invoke-virtual {v0, v14}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 126
    .line 127
    .line 128
    move-result-object v5

    .line 129
    invoke-virtual {v5}, Landroid/view/View;->getVisibility()I

    .line 130
    .line 131
    .line 132
    move-result v3

    .line 133
    const/16 v4, 0x8

    .line 134
    .line 135
    if-ne v3, v4, :cond_4

    .line 136
    .line 137
    move/from16 v24, v6

    .line 138
    .line 139
    move/from16 v26, v7

    .line 140
    .line 141
    move/from16 v25, v8

    .line 142
    .line 143
    goto/16 :goto_9

    .line 144
    .line 145
    :cond_4
    instance-of v3, v5, Landroid/support/v7/view/menu/ActionMenuItemView;

    .line 146
    .line 147
    add-int/lit8 v12, v12, 0x1

    .line 148
    .line 149
    if-eqz v3, :cond_5

    .line 150
    .line 151
    iget v4, v0, Landroid/support/v7/widget/ActionMenuView;->o:I

    .line 152
    .line 153
    move/from16 v23, v3

    .line 154
    .line 155
    const/4 v3, 0x0

    .line 156
    invoke-virtual {v5, v4, v3, v4, v3}, Landroid/view/View;->setPadding(IIII)V

    .line 157
    .line 158
    .line 159
    const/4 v4, 0x1

    .line 160
    goto :goto_2

    .line 161
    :cond_5
    move/from16 v23, v3

    .line 162
    .line 163
    const/4 v3, 0x0

    .line 164
    move v4, v3

    .line 165
    :goto_2
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 166
    .line 167
    .line 168
    move-result-object v22

    .line 169
    move/from16 v24, v4

    .line 170
    .line 171
    move-object/from16 v4, v22

    .line 172
    .line 173
    check-cast v4, Lgm;

    .line 174
    .line 175
    iput-boolean v3, v4, Lgm;->f:Z

    .line 176
    .line 177
    iput v3, v4, Lgm;->c:I

    .line 178
    .line 179
    iput v3, v4, Lgm;->b:I

    .line 180
    .line 181
    iput-boolean v3, v4, Lgm;->d:Z

    .line 182
    .line 183
    iput v3, v4, Lgm;->leftMargin:I

    .line 184
    .line 185
    iput v3, v4, Lgm;->rightMargin:I

    .line 186
    .line 187
    if-eqz v24, :cond_6

    .line 188
    .line 189
    move-object v3, v5

    .line 190
    check-cast v3, Landroid/support/v7/view/menu/ActionMenuItemView;

    .line 191
    .line 192
    invoke-virtual {v3}, Landroid/support/v7/view/menu/ActionMenuItemView;->b()Z

    .line 193
    .line 194
    .line 195
    move-result v3

    .line 196
    if-eqz v3, :cond_6

    .line 197
    .line 198
    const/4 v3, 0x1

    .line 199
    goto :goto_3

    .line 200
    :cond_6
    const/4 v3, 0x0

    .line 201
    :goto_3
    iput-boolean v3, v4, Lgm;->e:Z

    .line 202
    .line 203
    iget-boolean v3, v4, Lgm;->a:Z

    .line 204
    .line 205
    move/from16 v24, v6

    .line 206
    .line 207
    const/4 v6, 0x1

    .line 208
    if-eq v6, v3, :cond_7

    .line 209
    .line 210
    move v3, v10

    .line 211
    goto :goto_4

    .line 212
    :cond_7
    const/4 v3, 0x1

    .line 213
    :goto_4
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 214
    .line 215
    .line 216
    move-result-object v6

    .line 217
    check-cast v6, Lgm;

    .line 218
    .line 219
    invoke-static {v9}, Landroid/view/View$MeasureSpec;->getSize(I)I

    .line 220
    .line 221
    .line 222
    move-result v25

    .line 223
    move/from16 v26, v7

    .line 224
    .line 225
    sub-int v7, v25, v8

    .line 226
    .line 227
    move/from16 v25, v8

    .line 228
    .line 229
    invoke-static {v9}, Landroid/view/View$MeasureSpec;->getMode(I)I

    .line 230
    .line 231
    .line 232
    move-result v8

    .line 233
    invoke-static {v7, v8}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 234
    .line 235
    .line 236
    move-result v7

    .line 237
    if-eqz v23, :cond_8

    .line 238
    .line 239
    move-object v8, v5

    .line 240
    check-cast v8, Landroid/support/v7/view/menu/ActionMenuItemView;

    .line 241
    .line 242
    goto :goto_5

    .line 243
    :cond_8
    const/4 v8, 0x0

    .line 244
    :goto_5
    if-eqz v8, :cond_9

    .line 245
    .line 246
    invoke-virtual {v8}, Landroid/support/v7/view/menu/ActionMenuItemView;->b()Z

    .line 247
    .line 248
    .line 249
    move-result v8

    .line 250
    if-eqz v8, :cond_9

    .line 251
    .line 252
    const/4 v8, 0x1

    .line 253
    goto :goto_6

    .line 254
    :cond_9
    const/4 v8, 0x0

    .line 255
    :goto_6
    move/from16 v23, v8

    .line 256
    .line 257
    if-lez v3, :cond_c

    .line 258
    .line 259
    if-eqz v8, :cond_a

    .line 260
    .line 261
    const/4 v8, 0x2

    .line 262
    if-lt v3, v8, :cond_c

    .line 263
    .line 264
    :cond_a
    mul-int v3, v3, v26

    .line 265
    .line 266
    const/high16 v8, -0x80000000

    .line 267
    .line 268
    invoke-static {v3, v8}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 269
    .line 270
    .line 271
    move-result v3

    .line 272
    invoke-virtual {v5, v3, v7}, Landroid/view/View;->measure(II)V

    .line 273
    .line 274
    .line 275
    invoke-virtual {v5}, Landroid/view/View;->getMeasuredWidth()I

    .line 276
    .line 277
    .line 278
    move-result v3

    .line 279
    div-int v8, v3, v26

    .line 280
    .line 281
    rem-int v3, v3, v26

    .line 282
    .line 283
    if-eqz v3, :cond_b

    .line 284
    .line 285
    add-int/lit8 v8, v8, 0x1

    .line 286
    .line 287
    :cond_b
    if-eqz v23, :cond_d

    .line 288
    .line 289
    const/4 v3, 0x2

    .line 290
    if-ge v8, v3, :cond_d

    .line 291
    .line 292
    const/4 v8, 0x2

    .line 293
    goto :goto_7

    .line 294
    :cond_c
    const/4 v8, 0x0

    .line 295
    :cond_d
    :goto_7
    iget-boolean v3, v6, Lgm;->a:Z

    .line 296
    .line 297
    if-nez v3, :cond_e

    .line 298
    .line 299
    if-eqz v23, :cond_e

    .line 300
    .line 301
    const/4 v3, 0x1

    .line 302
    goto :goto_8

    .line 303
    :cond_e
    const/4 v3, 0x0

    .line 304
    :goto_8
    iput-boolean v3, v6, Lgm;->d:Z

    .line 305
    .line 306
    iput v8, v6, Lgm;->b:I

    .line 307
    .line 308
    mul-int v3, v8, v26

    .line 309
    .line 310
    const/high16 v6, 0x40000000    # 2.0f

    .line 311
    .line 312
    invoke-static {v3, v6}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 313
    .line 314
    .line 315
    move-result v3

    .line 316
    invoke-virtual {v5, v3, v7}, Landroid/view/View;->measure(II)V

    .line 317
    .line 318
    .line 319
    move/from16 v3, v18

    .line 320
    .line 321
    invoke-static {v3, v8}, Ljava/lang/Math;->max(II)I

    .line 322
    .line 323
    .line 324
    move-result v18

    .line 325
    iget-boolean v3, v4, Lgm;->d:Z

    .line 326
    .line 327
    if-eqz v3, :cond_f

    .line 328
    .line 329
    add-int/lit8 v13, v13, 0x1

    .line 330
    .line 331
    :cond_f
    iget-boolean v3, v4, Lgm;->a:Z

    .line 332
    .line 333
    or-int/2addr v15, v3

    .line 334
    sub-int/2addr v10, v8

    .line 335
    invoke-virtual {v5}, Landroid/view/View;->getMeasuredHeight()I

    .line 336
    .line 337
    .line 338
    move-result v3

    .line 339
    move/from16 v4, v19

    .line 340
    .line 341
    invoke-static {v4, v3}, Ljava/lang/Math;->max(II)I

    .line 342
    .line 343
    .line 344
    move-result v19

    .line 345
    const/4 v6, 0x1

    .line 346
    if-ne v8, v6, :cond_10

    .line 347
    .line 348
    shl-int v3, v6, v14

    .line 349
    .line 350
    int-to-long v3, v3

    .line 351
    or-long v16, v16, v3

    .line 352
    .line 353
    :cond_10
    :goto_9
    add-int/lit8 v14, v14, 0x1

    .line 354
    .line 355
    move/from16 v6, v24

    .line 356
    .line 357
    move/from16 v8, v25

    .line 358
    .line 359
    move/from16 v7, v26

    .line 360
    .line 361
    goto/16 :goto_1

    .line 362
    .line 363
    :cond_11
    move/from16 v24, v6

    .line 364
    .line 365
    move/from16 v26, v7

    .line 366
    .line 367
    move/from16 v3, v18

    .line 368
    .line 369
    move/from16 v4, v19

    .line 370
    .line 371
    if-eqz v15, :cond_12

    .line 372
    .line 373
    const/4 v8, 0x2

    .line 374
    if-ne v12, v8, :cond_12

    .line 375
    .line 376
    const/4 v5, 0x1

    .line 377
    const/4 v12, 0x2

    .line 378
    goto :goto_a

    .line 379
    :cond_12
    const/4 v5, 0x0

    .line 380
    :goto_a
    const/4 v6, 0x0

    .line 381
    :goto_b
    if-lez v13, :cond_1c

    .line 382
    .line 383
    if-lez v10, :cond_1c

    .line 384
    .line 385
    const v14, 0x7fffffff

    .line 386
    .line 387
    .line 388
    move-wide/from16 v27, p1

    .line 389
    .line 390
    const/4 v7, 0x0

    .line 391
    const/4 v8, 0x0

    .line 392
    const-wide/16 v18, 0x1

    .line 393
    .line 394
    :goto_c
    if-ge v8, v11, :cond_15

    .line 395
    .line 396
    invoke-virtual {v0, v8}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 397
    .line 398
    .line 399
    move-result-object v23

    .line 400
    invoke-virtual/range {v23 .. v23}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 401
    .line 402
    .line 403
    move-result-object v23

    .line 404
    move/from16 v25, v4

    .line 405
    .line 406
    move-object/from16 v4, v23

    .line 407
    .line 408
    check-cast v4, Lgm;

    .line 409
    .line 410
    move/from16 v23, v5

    .line 411
    .line 412
    iget-boolean v5, v4, Lgm;->d:Z

    .line 413
    .line 414
    if-eqz v5, :cond_14

    .line 415
    .line 416
    iget v4, v4, Lgm;->b:I

    .line 417
    .line 418
    if-ge v4, v14, :cond_13

    .line 419
    .line 420
    shl-long v27, v18, v8

    .line 421
    .line 422
    move v14, v4

    .line 423
    const/4 v7, 0x1

    .line 424
    goto :goto_d

    .line 425
    :cond_13
    if-ne v4, v14, :cond_14

    .line 426
    .line 427
    shl-long v4, v18, v8

    .line 428
    .line 429
    or-long v27, v27, v4

    .line 430
    .line 431
    add-int/lit8 v4, v7, 0x1

    .line 432
    .line 433
    move v7, v4

    .line 434
    :cond_14
    :goto_d
    add-int/lit8 v8, v8, 0x1

    .line 435
    .line 436
    move/from16 v5, v23

    .line 437
    .line 438
    move/from16 v4, v25

    .line 439
    .line 440
    goto :goto_c

    .line 441
    :cond_15
    move/from16 v25, v4

    .line 442
    .line 443
    move/from16 v23, v5

    .line 444
    .line 445
    or-long v16, v16, v27

    .line 446
    .line 447
    if-le v7, v10, :cond_16

    .line 448
    .line 449
    const/4 v7, 0x1

    .line 450
    goto :goto_11

    .line 451
    :cond_16
    add-int/lit8 v14, v14, 0x1

    .line 452
    .line 453
    const/4 v4, 0x0

    .line 454
    :goto_e
    if-ge v4, v11, :cond_1b

    .line 455
    .line 456
    invoke-virtual {v0, v4}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 457
    .line 458
    .line 459
    move-result-object v5

    .line 460
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 461
    .line 462
    .line 463
    move-result-object v6

    .line 464
    check-cast v6, Lgm;

    .line 465
    .line 466
    const/16 v21, 0x1

    .line 467
    .line 468
    shl-int v7, v21, v4

    .line 469
    .line 470
    int-to-long v7, v7

    .line 471
    and-long v18, v27, v7

    .line 472
    .line 473
    cmp-long v18, v18, p1

    .line 474
    .line 475
    if-nez v18, :cond_17

    .line 476
    .line 477
    iget v5, v6, Lgm;->b:I

    .line 478
    .line 479
    if-ne v5, v14, :cond_1a

    .line 480
    .line 481
    or-long v16, v16, v7

    .line 482
    .line 483
    goto :goto_10

    .line 484
    :cond_17
    if-eqz v23, :cond_19

    .line 485
    .line 486
    iget-boolean v7, v6, Lgm;->e:Z

    .line 487
    .line 488
    if-eqz v7, :cond_19

    .line 489
    .line 490
    const/4 v7, 0x1

    .line 491
    if-ne v10, v7, :cond_18

    .line 492
    .line 493
    iget v8, v0, Landroid/support/v7/widget/ActionMenuView;->o:I

    .line 494
    .line 495
    add-int v10, v8, v26

    .line 496
    .line 497
    move/from16 v21, v7

    .line 498
    .line 499
    const/4 v7, 0x0

    .line 500
    invoke-virtual {v5, v10, v7, v8, v7}, Landroid/view/View;->setPadding(IIII)V

    .line 501
    .line 502
    .line 503
    move/from16 v10, v21

    .line 504
    .line 505
    goto :goto_f

    .line 506
    :cond_18
    move/from16 v21, v7

    .line 507
    .line 508
    goto :goto_f

    .line 509
    :cond_19
    const/16 v21, 0x1

    .line 510
    .line 511
    :goto_f
    iget v5, v6, Lgm;->b:I

    .line 512
    .line 513
    add-int/lit8 v5, v5, 0x1

    .line 514
    .line 515
    iput v5, v6, Lgm;->b:I

    .line 516
    .line 517
    move/from16 v7, v21

    .line 518
    .line 519
    iput-boolean v7, v6, Lgm;->f:Z

    .line 520
    .line 521
    add-int/lit8 v10, v10, -0x1

    .line 522
    .line 523
    :cond_1a
    :goto_10
    add-int/lit8 v4, v4, 0x1

    .line 524
    .line 525
    goto :goto_e

    .line 526
    :cond_1b
    const/4 v7, 0x1

    .line 527
    move v6, v7

    .line 528
    move/from16 v5, v23

    .line 529
    .line 530
    move/from16 v4, v25

    .line 531
    .line 532
    goto/16 :goto_b

    .line 533
    .line 534
    :cond_1c
    move/from16 v25, v4

    .line 535
    .line 536
    const/4 v7, 0x1

    .line 537
    const-wide/16 v18, 0x1

    .line 538
    .line 539
    :goto_11
    if-nez v15, :cond_1d

    .line 540
    .line 541
    if-ne v12, v7, :cond_1d

    .line 542
    .line 543
    move v4, v7

    .line 544
    move/from16 v21, v4

    .line 545
    .line 546
    goto :goto_12

    .line 547
    :cond_1d
    move/from16 v21, v12

    .line 548
    .line 549
    const/4 v4, 0x0

    .line 550
    :goto_12
    if-lez v10, :cond_28

    .line 551
    .line 552
    cmp-long v5, v16, p1

    .line 553
    .line 554
    if-eqz v5, :cond_28

    .line 555
    .line 556
    add-int/lit8 v5, v21, -0x1

    .line 557
    .line 558
    if-lt v10, v5, :cond_1e

    .line 559
    .line 560
    if-nez v4, :cond_1e

    .line 561
    .line 562
    if-le v3, v7, :cond_28

    .line 563
    .line 564
    :cond_1e
    invoke-static/range {v16 .. v17}, Ljava/lang/Long;->bitCount(J)I

    .line 565
    .line 566
    .line 567
    move-result v3

    .line 568
    int-to-float v3, v3

    .line 569
    if-nez v4, :cond_20

    .line 570
    .line 571
    add-int/lit8 v4, v11, -0x1

    .line 572
    .line 573
    and-long v7, v16, v18

    .line 574
    .line 575
    cmp-long v5, v7, p1

    .line 576
    .line 577
    const/high16 v7, -0x41000000    # -0.5f

    .line 578
    .line 579
    if-eqz v5, :cond_1f

    .line 580
    .line 581
    const/4 v5, 0x0

    .line 582
    invoke-virtual {v0, v5}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 583
    .line 584
    .line 585
    move-result-object v8

    .line 586
    invoke-virtual {v8}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 587
    .line 588
    .line 589
    move-result-object v5

    .line 590
    check-cast v5, Lgm;

    .line 591
    .line 592
    iget-boolean v5, v5, Lgm;->e:Z

    .line 593
    .line 594
    if-nez v5, :cond_1f

    .line 595
    .line 596
    add-float/2addr v3, v7

    .line 597
    :cond_1f
    const/16 v21, 0x1

    .line 598
    .line 599
    shl-int v5, v21, v4

    .line 600
    .line 601
    int-to-long v12, v5

    .line 602
    and-long v12, v16, v12

    .line 603
    .line 604
    cmp-long v5, v12, p1

    .line 605
    .line 606
    if-eqz v5, :cond_20

    .line 607
    .line 608
    invoke-virtual {v0, v4}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 609
    .line 610
    .line 611
    move-result-object v4

    .line 612
    invoke-virtual {v4}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 613
    .line 614
    .line 615
    move-result-object v4

    .line 616
    check-cast v4, Lgm;

    .line 617
    .line 618
    iget-boolean v4, v4, Lgm;->e:Z

    .line 619
    .line 620
    if-nez v4, :cond_20

    .line 621
    .line 622
    add-float/2addr v3, v7

    .line 623
    :cond_20
    const/4 v4, 0x0

    .line 624
    cmpl-float v4, v3, v4

    .line 625
    .line 626
    if-lez v4, :cond_21

    .line 627
    .line 628
    mul-int v10, v10, v26

    .line 629
    .line 630
    int-to-float v4, v10

    .line 631
    div-float/2addr v4, v3

    .line 632
    float-to-int v3, v4

    .line 633
    goto :goto_13

    .line 634
    :cond_21
    const/4 v3, 0x0

    .line 635
    :goto_13
    const/4 v4, 0x0

    .line 636
    :goto_14
    if-ge v4, v11, :cond_28

    .line 637
    .line 638
    const/4 v7, 0x1

    .line 639
    shl-int v5, v7, v4

    .line 640
    .line 641
    int-to-long v12, v5

    .line 642
    and-long v12, v16, v12

    .line 643
    .line 644
    cmp-long v5, v12, p1

    .line 645
    .line 646
    if-eqz v5, :cond_27

    .line 647
    .line 648
    invoke-virtual {v0, v4}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 649
    .line 650
    .line 651
    move-result-object v5

    .line 652
    invoke-virtual {v5}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 653
    .line 654
    .line 655
    move-result-object v8

    .line 656
    check-cast v8, Lgm;

    .line 657
    .line 658
    instance-of v5, v5, Landroid/support/v7/view/menu/ActionMenuItemView;

    .line 659
    .line 660
    if-eqz v5, :cond_23

    .line 661
    .line 662
    iput v3, v8, Lgm;->c:I

    .line 663
    .line 664
    iput-boolean v7, v8, Lgm;->f:Z

    .line 665
    .line 666
    if-nez v4, :cond_24

    .line 667
    .line 668
    iget-boolean v4, v8, Lgm;->e:Z

    .line 669
    .line 670
    if-nez v4, :cond_22

    .line 671
    .line 672
    neg-int v4, v3

    .line 673
    const/16 v20, 0x2

    .line 674
    .line 675
    div-int/lit8 v4, v4, 0x2

    .line 676
    .line 677
    iput v4, v8, Lgm;->leftMargin:I

    .line 678
    .line 679
    :cond_22
    const/4 v4, 0x0

    .line 680
    goto :goto_15

    .line 681
    :cond_23
    const/16 v20, 0x2

    .line 682
    .line 683
    iget-boolean v5, v8, Lgm;->a:Z

    .line 684
    .line 685
    if-eqz v5, :cond_25

    .line 686
    .line 687
    neg-int v5, v3

    .line 688
    iput v3, v8, Lgm;->c:I

    .line 689
    .line 690
    const/4 v7, 0x1

    .line 691
    iput-boolean v7, v8, Lgm;->f:Z

    .line 692
    .line 693
    div-int/lit8 v5, v5, 0x2

    .line 694
    .line 695
    iput v5, v8, Lgm;->rightMargin:I

    .line 696
    .line 697
    :cond_24
    :goto_15
    const/4 v6, 0x1

    .line 698
    goto :goto_16

    .line 699
    :cond_25
    add-int/lit8 v5, v11, -0x1

    .line 700
    .line 701
    if-eqz v4, :cond_26

    .line 702
    .line 703
    div-int/lit8 v7, v3, 0x2

    .line 704
    .line 705
    iput v7, v8, Lgm;->leftMargin:I

    .line 706
    .line 707
    :cond_26
    if-eq v4, v5, :cond_27

    .line 708
    .line 709
    div-int/lit8 v5, v3, 0x2

    .line 710
    .line 711
    iput v5, v8, Lgm;->rightMargin:I

    .line 712
    .line 713
    :cond_27
    :goto_16
    const/16 v21, 0x1

    .line 714
    .line 715
    add-int/lit8 v4, v4, 0x1

    .line 716
    .line 717
    goto :goto_14

    .line 718
    :cond_28
    if-eqz v6, :cond_2a

    .line 719
    .line 720
    const/4 v4, 0x0

    .line 721
    :goto_17
    if-ge v4, v11, :cond_2a

    .line 722
    .line 723
    invoke-virtual {v0, v4}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 724
    .line 725
    .line 726
    move-result-object v3

    .line 727
    invoke-virtual {v3}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 728
    .line 729
    .line 730
    move-result-object v5

    .line 731
    check-cast v5, Lgm;

    .line 732
    .line 733
    iget-boolean v6, v5, Lgm;->f:Z

    .line 734
    .line 735
    if-eqz v6, :cond_29

    .line 736
    .line 737
    iget v6, v5, Lgm;->b:I

    .line 738
    .line 739
    mul-int v6, v6, v26

    .line 740
    .line 741
    iget v5, v5, Lgm;->c:I

    .line 742
    .line 743
    add-int/2addr v6, v5

    .line 744
    const/high16 v5, 0x40000000    # 2.0f

    .line 745
    .line 746
    invoke-static {v6, v5}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 747
    .line 748
    .line 749
    move-result v6

    .line 750
    invoke-virtual {v3, v6, v9}, Landroid/view/View;->measure(II)V

    .line 751
    .line 752
    .line 753
    :cond_29
    add-int/lit8 v4, v4, 0x1

    .line 754
    .line 755
    goto :goto_17

    .line 756
    :cond_2a
    const/high16 v5, 0x40000000    # 2.0f

    .line 757
    .line 758
    if-ne v1, v5, :cond_2b

    .line 759
    .line 760
    move/from16 v6, v24

    .line 761
    .line 762
    goto :goto_18

    .line 763
    :cond_2b
    move/from16 v6, v25

    .line 764
    .line 765
    :goto_18
    invoke-virtual {v0, v2, v6}, Landroid/support/v7/widget/ActionMenuView;->setMeasuredDimension(II)V

    .line 766
    .line 767
    .line 768
    goto :goto_1a

    .line 769
    :cond_2c
    move/from16 v10, p2

    .line 770
    .line 771
    const/4 v3, 0x0

    .line 772
    :goto_19
    if-ge v3, v1, :cond_2d

    .line 773
    .line 774
    invoke-virtual {v0, v3}, Landroid/support/v7/widget/ActionMenuView;->getChildAt(I)Landroid/view/View;

    .line 775
    .line 776
    .line 777
    move-result-object v2

    .line 778
    invoke-virtual {v2}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 779
    .line 780
    .line 781
    move-result-object v2

    .line 782
    check-cast v2, Lgm;

    .line 783
    .line 784
    const/4 v5, 0x0

    .line 785
    iput v5, v2, Lgm;->rightMargin:I

    .line 786
    .line 787
    iput v5, v2, Lgm;->leftMargin:I

    .line 788
    .line 789
    add-int/lit8 v3, v3, 0x1

    .line 790
    .line 791
    goto :goto_19

    .line 792
    :cond_2d
    invoke-super/range {p0 .. p2}, Ljf;->onMeasure(II)V

    .line 793
    .line 794
    .line 795
    :goto_1a
    return-void
.end method
