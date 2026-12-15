.class public abstract Lqxa;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/animation/Animator$AnimatorListener;
.implements Lqxf;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lbar;

.field public final c:Lbar;

.field protected final d:Lqxp;

.field public e:Landroid/view/View;

.field public f:Landroid/view/View;

.field private final g:Lbar;

.field private final h:Lbar;

.field private final i:Ljava/util/ArrayList;

.field private final j:Lazq;

.field private k:I

.field private l:Z

.field private final m:Landroid/graphics/Rect;

.field private final n:Lqww;

.field private final o:Lqwx;

.field private final p:Landroid/view/View$OnLayoutChangeListener;

.field private final q:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/popupviewmanager/AbstractPopupViewManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqxa;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqxp;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbar;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lqxa;->b:Lbar;

    .line 11
    .line 12
    new-instance v0, Lbar;

    .line 13
    .line 14
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Lqxa;->g:Lbar;

    .line 18
    .line 19
    new-instance v0, Lbar;

    .line 20
    .line 21
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 22
    .line 23
    .line 24
    iput-object v0, p0, Lqxa;->h:Lbar;

    .line 25
    .line 26
    new-instance v0, Ljava/util/ArrayList;

    .line 27
    .line 28
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lqxa;->i:Ljava/util/ArrayList;

    .line 32
    .line 33
    new-instance v0, Lbar;

    .line 34
    .line 35
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 36
    .line 37
    .line 38
    iput-object v0, p0, Lqxa;->c:Lbar;

    .line 39
    .line 40
    new-instance v0, Lazq;

    .line 41
    .line 42
    invoke-direct {v0, v1}, Lazq;-><init>(I)V

    .line 43
    .line 44
    .line 45
    iput-object v0, p0, Lqxa;->j:Lazq;

    .line 46
    .line 47
    iput v1, p0, Lqxa;->k:I

    .line 48
    .line 49
    new-instance v0, Landroid/graphics/Rect;

    .line 50
    .line 51
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 52
    .line 53
    .line 54
    iput-object v0, p0, Lqxa;->m:Landroid/graphics/Rect;

    .line 55
    .line 56
    new-instance v0, Lqww;

    .line 57
    .line 58
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 59
    .line 60
    .line 61
    iput-object v0, p0, Lqxa;->n:Lqww;

    .line 62
    .line 63
    new-instance v0, Lqwx;

    .line 64
    .line 65
    invoke-direct {v0}, Lqwx;-><init>()V

    .line 66
    .line 67
    .line 68
    iput-object v0, p0, Lqxa;->o:Lqwx;

    .line 69
    .line 70
    new-instance v0, Lmxz;

    .line 71
    .line 72
    const/4 v1, 0x2

    .line 73
    invoke-direct {v0, p0, v1}, Lmxz;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    iput-object v0, p0, Lqxa;->p:Landroid/view/View$OnLayoutChangeListener;

    .line 77
    .line 78
    new-instance v0, Lqwv;

    .line 79
    .line 80
    invoke-direct {v0, p0}, Lqwv;-><init>(Lqxa;)V

    .line 81
    .line 82
    .line 83
    iput-object v0, p0, Lqxa;->q:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 84
    .line 85
    iput-object p1, p0, Lqxa;->d:Lqxp;

    .line 86
    .line 87
    return-void
.end method

.method public static F(Lqyf;FFFFFFFFFZ)F
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpl-float v1, p9, v0

    .line 3
    .line 4
    const/high16 v2, 0x3f800000    # 1.0f

    .line 5
    .line 6
    if-lez v1, :cond_5

    .line 7
    .line 8
    cmpg-float p1, p3, v0

    .line 9
    .line 10
    if-lez p1, :cond_0

    .line 11
    .line 12
    cmpl-float p1, p3, v2

    .line 13
    .line 14
    if-nez p1, :cond_1

    .line 15
    .line 16
    :cond_0
    cmpg-float p1, p5, v0

    .line 17
    .line 18
    if-lez p1, :cond_4

    .line 19
    .line 20
    cmpl-float p1, p5, v2

    .line 21
    .line 22
    if-eqz p1, :cond_4

    .line 23
    .line 24
    :cond_1
    mul-float/2addr p2, p3

    .line 25
    mul-float/2addr p2, p9

    .line 26
    float-to-int p1, p2

    .line 27
    int-to-float p2, p1

    .line 28
    div-float/2addr p2, p5

    .line 29
    invoke-static {p2}, Ljava/lang/Math;->round(F)I

    .line 30
    .line 31
    .line 32
    move-result p2

    .line 33
    int-to-float p3, p2

    .line 34
    mul-float p9, p3, p5

    .line 35
    .line 36
    invoke-static {p9}, Ljava/lang/Math;->round(F)I

    .line 37
    .line 38
    .line 39
    move-result v1

    .line 40
    if-ne v1, p1, :cond_2

    .line 41
    .line 42
    move p1, p3

    .line 43
    goto :goto_1

    .line 44
    :cond_2
    invoke-static {p9}, Ljava/lang/Math;->round(F)I

    .line 45
    .line 46
    .line 47
    move-result p3

    .line 48
    if-ge p3, p1, :cond_3

    .line 49
    .line 50
    add-int/lit8 p2, p2, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_3
    add-int/lit8 p2, p2, -0x1

    .line 54
    .line 55
    :goto_0
    int-to-float p1, p2

    .line 56
    goto :goto_1

    .line 57
    :cond_4
    move p1, p2

    .line 58
    :cond_5
    :goto_1
    if-eqz p10, :cond_6

    .line 59
    .line 60
    sub-float p2, p7, p6

    .line 61
    .line 62
    div-float/2addr p2, p5

    .line 63
    cmpl-float p3, p1, p2

    .line 64
    .line 65
    if-lez p3, :cond_6

    .line 66
    .line 67
    move p1, p2

    .line 68
    :cond_6
    sget-object p2, Lqyf;->c:Lqyf;

    .line 69
    .line 70
    if-ne p0, p2, :cond_8

    .line 71
    .line 72
    mul-float p0, p1, p8

    .line 73
    .line 74
    mul-float/2addr p0, p5

    .line 75
    sub-float/2addr p4, p0

    .line 76
    cmpg-float p0, p4, p6

    .line 77
    .line 78
    if-gez p0, :cond_7

    .line 79
    .line 80
    cmpl-float p0, p8, v0

    .line 81
    .line 82
    if-lez p0, :cond_7

    .line 83
    .line 84
    sub-float/2addr p6, p4

    .line 85
    mul-float p0, p8, p5

    .line 86
    .line 87
    div-float/2addr p6, p0

    .line 88
    sub-float/2addr p1, p6

    .line 89
    :cond_7
    mul-float p0, p1, p5

    .line 90
    .line 91
    add-float/2addr p4, p0

    .line 92
    cmpl-float p0, p4, p7

    .line 93
    .line 94
    if-lez p0, :cond_8

    .line 95
    .line 96
    cmpg-float p0, p8, v2

    .line 97
    .line 98
    if-gez p0, :cond_8

    .line 99
    .line 100
    sub-float/2addr p4, p7

    .line 101
    sub-float/2addr v2, p8

    .line 102
    div-float/2addr p4, v2

    .line 103
    div-float/2addr p4, p5

    .line 104
    sub-float/2addr p1, p4

    .line 105
    :cond_8
    return p1
.end method

.method static L(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Landroid/view/ViewGroup;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast v0, Landroid/view/ViewGroup;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Landroid/view/ViewGroup;->removeView(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method protected static final R(Landroid/widget/FrameLayout;)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Landroid/widget/FrameLayout;->setFocusable(Z)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0, v0}, Landroid/widget/FrameLayout;->setFocusableInTouchMode(Z)V

    .line 6
    .line 7
    .line 8
    invoke-static {p0, v0}, Lk$$ExternalSyntheticApiModelOutline1;->m(Landroid/widget/FrameLayout;Z)V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-static {p0, v0}, Lk$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/widget/FrameLayout;Z)V

    .line 13
    .line 14
    .line 15
    const/high16 v0, 0x20000

    .line 16
    .line 17
    invoke-virtual {p0, v0}, Landroid/widget/FrameLayout;->setDescendantFocusability(I)V

    .line 18
    .line 19
    .line 20
    const/4 v0, 0x2

    .line 21
    invoke-virtual {p0, v0}, Landroid/widget/FrameLayout;->setImportantForAccessibility(I)V

    .line 22
    .line 23
    .line 24
    return-void
.end method

.method private static V(Lqyf;FFFFFF)F
    .locals 9

    .line 1
    sget-object v0, Lqyf;->b:Lqyf;

    .line 2
    .line 3
    if-ne p0, v0, :cond_3

    .line 4
    .line 5
    mul-float p0, p4, p5

    .line 6
    .line 7
    sget-object v0, Lobc;->c:Lomh;

    .line 8
    .line 9
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    sub-float v0, p3, p2

    .line 22
    .line 23
    float-to-double v1, p0

    .line 24
    sget v3, Lxyq;->a:I

    .line 25
    .line 26
    float-to-double v3, v0

    .line 27
    sub-double v5, v1, v3

    .line 28
    .line 29
    const-wide/high16 v7, 0x3ff0000000000000L    # 1.0

    .line 30
    .line 31
    invoke-static {v5, v6, v7, v8}, Ljava/lang/Math;->copySign(DD)D

    .line 32
    .line 33
    .line 34
    move-result-wide v5

    .line 35
    const-wide v7, 0x3ee4f8b580000000L    # 9.999999747378752E-6

    .line 36
    .line 37
    .line 38
    .line 39
    .line 40
    cmpg-double v0, v5, v7

    .line 41
    .line 42
    if-lez v0, :cond_1

    .line 43
    .line 44
    cmpl-double v0, v1, v3

    .line 45
    .line 46
    if-eqz v0, :cond_1

    .line 47
    .line 48
    invoke-static {v1, v2}, Ljava/lang/Double;->isNaN(D)Z

    .line 49
    .line 50
    .line 51
    move-result v5

    .line 52
    if-eqz v5, :cond_0

    .line 53
    .line 54
    invoke-static {v3, v4}, Ljava/lang/Double;->isNaN(D)Z

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    if-nez v5, :cond_1

    .line 59
    .line 60
    :cond_0
    cmpg-double v5, v1, v3

    .line 61
    .line 62
    if-ltz v5, :cond_1

    .line 63
    .line 64
    if-gtz v0, :cond_3

    .line 65
    .line 66
    invoke-static {v1, v2}, Ljava/lang/Double;->isNaN(D)Z

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    invoke-static {v3, v4}, Ljava/lang/Double;->isNaN(D)Z

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    invoke-static {v0, v1}, Ljava/lang/Boolean;->compare(ZZ)I

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    if-gtz v0, :cond_3

    .line 79
    .line 80
    :cond_1
    mul-float/2addr p4, p6

    .line 81
    add-float v0, p1, p4

    .line 82
    .line 83
    const/high16 v1, 0x3f800000    # 1.0f

    .line 84
    .line 85
    sub-float/2addr v1, p6

    .line 86
    mul-float/2addr p0, v1

    .line 87
    add-float/2addr v0, p0

    .line 88
    cmpl-float p0, v0, p3

    .line 89
    .line 90
    if-lez p0, :cond_2

    .line 91
    .line 92
    sub-float/2addr v0, p3

    .line 93
    sub-float/2addr p1, v0

    .line 94
    :cond_2
    mul-float/2addr p5, p4

    .line 95
    add-float/2addr p4, p1

    .line 96
    sub-float/2addr p4, p5

    .line 97
    cmpg-float p0, p4, p2

    .line 98
    .line 99
    if-gez p0, :cond_3

    .line 100
    .line 101
    sub-float/2addr p2, p4

    .line 102
    add-float/2addr p1, p2

    .line 103
    :cond_3
    return p1
.end method

.method private static W(Lqyi;Lqyh;)F
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqyi;->z()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    const/high16 p0, 0x3f800000    # 1.0f

    .line 8
    .line 9
    iget p1, p1, Lqyh;->b:F

    .line 10
    .line 11
    sub-float/2addr p0, p1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget p0, p1, Lqyh;->b:F

    .line 14
    .line 15
    :goto_0
    return p0
.end method

.method private static X(Landroid/view/View;Landroid/graphics/Rect;II)Landroid/util/Size;
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 8
    .line 9
    if-ne v1, p2, :cond_0

    .line 10
    .line 11
    iget v0, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 12
    .line 13
    if-ne v0, p3, :cond_0

    .line 14
    .line 15
    invoke-static {p0, p1}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_1

    .line 20
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    instance-of v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 25
    .line 26
    const/4 v2, 0x0

    .line 27
    if-eqz v1, :cond_1

    .line 28
    .line 29
    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 30
    .line 31
    iget v1, v0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 32
    .line 33
    iget v3, v0, Landroid/view/ViewGroup$MarginLayoutParams;->bottomMargin:I

    .line 34
    .line 35
    add-int/2addr v1, v3

    .line 36
    iget v3, v0, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 37
    .line 38
    iget v0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->rightMargin:I

    .line 39
    .line 40
    add-int/2addr v3, v0

    .line 41
    goto :goto_0

    .line 42
    :cond_1
    move v1, v2

    .line 43
    move v3, v1

    .line 44
    :goto_0
    invoke-virtual {p1}, Landroid/graphics/Rect;->width()I

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    sub-int/2addr v0, v3

    .line 49
    const/high16 v3, -0x80000000

    .line 50
    .line 51
    invoke-static {v0, v3}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    invoke-static {v0, v2, p2}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 56
    .line 57
    .line 58
    move-result p2

    .line 59
    invoke-virtual {p1}, Landroid/graphics/Rect;->height()I

    .line 60
    .line 61
    .line 62
    move-result p1

    .line 63
    sub-int/2addr p1, v1

    .line 64
    invoke-static {p1, v3}, Landroid/view/View$MeasureSpec;->makeMeasureSpec(II)I

    .line 65
    .line 66
    .line 67
    move-result p1

    .line 68
    invoke-static {p1, v2, p3}, Landroid/view/ViewGroup;->getChildMeasureSpec(III)I

    .line 69
    .line 70
    .line 71
    move-result p1

    .line 72
    invoke-virtual {p0, p2, p1}, Landroid/view/View;->measure(II)V

    .line 73
    .line 74
    .line 75
    new-instance p1, Landroid/util/Size;

    .line 76
    .line 77
    invoke-virtual {p0}, Landroid/view/View;->getMeasuredWidth()I

    .line 78
    .line 79
    .line 80
    move-result p2

    .line 81
    invoke-virtual {p0}, Landroid/view/View;->getMeasuredHeight()I

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    invoke-direct {p1, p2, p0}, Landroid/util/Size;-><init>(II)V

    .line 86
    .line 87
    .line 88
    move-object p0, p1

    .line 89
    :goto_1
    return-object p0
.end method

.method private final Y(Landroid/view/View;)Landroid/view/View;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqxa;->a()Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p1, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p1}, Landroid/view/View;->getRootView()Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    :cond_0
    return-object p1
.end method

.method private final Z(Landroid/view/View;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lqxa;->g:Lbar;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Laatf;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-direct {p0, p1, v0, v1}, Lqxa;->ah(Landroid/view/View;Laatf;Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private final aa(Landroid/view/View;Lqwz;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqxa;->c:Lbar;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lqwy;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p2}, Lqwy;->b(Lqwz;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method private final ab(ILandroid/view/View;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p1, Lqwz;->c:Lqwz;

    .line 4
    .line 5
    invoke-direct {p0, p2, p1}, Lqxa;->aa(Landroid/view/View;Lqwz;)V

    .line 6
    .line 7
    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 v0, 0x2

    .line 10
    if-ne p1, v0, :cond_1

    .line 11
    .line 12
    const/16 p1, 0x8

    .line 13
    .line 14
    invoke-virtual {p2, p1}, Landroid/view/View;->setVisibility(I)V

    .line 15
    .line 16
    .line 17
    sget-object p1, Lqwz;->e:Lqwz;

    .line 18
    .line 19
    invoke-direct {p0, p2, p1}, Lqxa;->aa(Landroid/view/View;Lqwz;)V

    .line 20
    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    invoke-virtual {p0, p2}, Lqxa;->K(Landroid/view/View;)V

    .line 24
    .line 25
    .line 26
    sget-object p1, Lqwz;->e:Lqwz;

    .line 27
    .line 28
    invoke-direct {p0, p2, p1}, Lqxa;->aa(Landroid/view/View;Lqwz;)V

    .line 29
    .line 30
    .line 31
    sget-object p1, Lqwz;->f:Lqwz;

    .line 32
    .line 33
    invoke-direct {p0, p2, p1}, Lqxa;->aa(Landroid/view/View;Lqwz;)V

    .line 34
    .line 35
    .line 36
    iget-object p0, p0, Lqxa;->c:Lbar;

    .line 37
    .line 38
    invoke-virtual {p0, p2}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    :goto_0
    return-void
.end method

.method private final ac(Landroid/view/View;Landroid/animation/Animator;ZZ)V
    .locals 1

    .line 1
    if-eqz p1, :cond_4

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lqxa;->M(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lqxa;->j:Lazq;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Lazq;->remove(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Lqxa;->p:Landroid/view/View$OnLayoutChangeListener;

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    if-eqz p3, :cond_1

    .line 20
    .line 21
    invoke-direct {p0, p1}, Lqxa;->Z(Landroid/view/View;)V

    .line 22
    .line 23
    .line 24
    :cond_1
    const/4 p3, 0x1

    .line 25
    if-eq p3, p4, :cond_2

    .line 26
    .line 27
    const/4 p4, 0x2

    .line 28
    goto :goto_0

    .line 29
    :cond_2
    move p4, p3

    .line 30
    :goto_0
    iget-object v0, p0, Lqxa;->g:Lbar;

    .line 31
    .line 32
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Laatf;

    .line 37
    .line 38
    invoke-static {v0}, Lqxa;->ag(Laatf;)Laatf;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    if-eqz v0, :cond_3

    .line 43
    .line 44
    iget v0, v0, Laatf;->a:I

    .line 45
    .line 46
    if-eq v0, p3, :cond_4

    .line 47
    .line 48
    :cond_3
    iget-object p3, p0, Lqxa;->c:Lbar;

    .line 49
    .line 50
    invoke-virtual {p3, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object p3

    .line 54
    check-cast p3, Lqwy;

    .line 55
    .line 56
    if-eqz p3, :cond_4

    .line 57
    .line 58
    iget-object p3, p3, Lqwy;->b:Lqwz;

    .line 59
    .line 60
    sget-object v0, Lqwz;->f:Lqwz;

    .line 61
    .line 62
    if-eq p3, v0, :cond_4

    .line 63
    .line 64
    sget-object p3, Lqwz;->d:Lqwz;

    .line 65
    .line 66
    invoke-direct {p0, p1, p3}, Lqxa;->aa(Landroid/view/View;Lqwz;)V

    .line 67
    .line 68
    .line 69
    invoke-direct {p0, p1, p2, p4}, Lqxa;->ae(Landroid/view/View;Landroid/animation/Animator;I)V

    .line 70
    .line 71
    .line 72
    :cond_4
    return-void
.end method

.method private final ad()V
    .locals 5

    .line 1
    new-instance v0, Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    move v2, v1

    .line 8
    :goto_0
    iget-object v3, p0, Lqxa;->b:Lbar;

    .line 9
    .line 10
    iget v4, v3, Lbar;->d:I

    .line 11
    .line 12
    if-ge v2, v4, :cond_1

    .line 13
    .line 14
    invoke-virtual {v3, v2}, Lbar;->d(I)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v4

    .line 18
    check-cast v4, Landroid/view/View;

    .line 19
    .line 20
    invoke-virtual {p0, v4}, Lqxa;->A(Landroid/view/View;)Z

    .line 21
    .line 22
    .line 23
    move-result v4

    .line 24
    if-eqz v4, :cond_0

    .line 25
    .line 26
    invoke-virtual {v3, v2}, Lbar;->g(I)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    check-cast v3, Lwex;

    .line 31
    .line 32
    invoke-virtual {p0, v3, v0, v1}, Lqxa;->T(Lwex;Landroid/graphics/Rect;Z)V

    .line 33
    .line 34
    .line 35
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_1
    return-void
.end method

.method private final ae(Landroid/view/View;Landroid/animation/Animator;I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lqxa;->g:Lbar;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Laatf;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    if-nez p2, :cond_0

    .line 12
    .line 13
    invoke-direct {p0, p3, p1}, Lqxa;->ab(ILandroid/view/View;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    if-eqz p2, :cond_1

    .line 18
    .line 19
    invoke-virtual {p2, p0}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 20
    .line 21
    .line 22
    iget-object p0, p0, Lqxa;->h:Lbar;

    .line 23
    .line 24
    invoke-virtual {p0, p2, p1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    :cond_1
    new-instance p0, Laatf;

    .line 28
    .line 29
    invoke-direct {p0, p2, p3}, Laatf;-><init>(Landroid/animation/Animator;I)V

    .line 30
    .line 31
    .line 32
    if-nez v1, :cond_2

    .line 33
    .line 34
    invoke-virtual {v0, p1, p0}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    invoke-virtual {p2}, Landroid/animation/Animator;->start()V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_2
    invoke-static {v1}, Lqxa;->ag(Laatf;)Laatf;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    iput-object p0, p1, Laatf;->c:Ljava/lang/Object;

    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method private final af(Lqwy;)V
    .locals 9

    .line 1
    iget-object v0, p1, Lqwy;->a:Lqyi;

    .line 2
    .line 3
    iget-object v1, v0, Lqyi;->b:Landroid/view/View;

    .line 4
    .line 5
    invoke-virtual {p0, v1}, Lqxa;->M(Landroid/view/View;)V

    .line 6
    .line 7
    .line 8
    iget-boolean v2, v0, Lqyi;->E:Z

    .line 9
    .line 10
    if-eqz v2, :cond_1

    .line 11
    .line 12
    iget-object v2, v0, Lqyi;->c:Landroid/view/View;

    .line 13
    .line 14
    new-instance v7, Lwex;

    .line 15
    .line 16
    invoke-direct {p0, v2}, Lqxa;->Y(Landroid/view/View;)Landroid/view/View;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-direct {v7, v0, v2}, Lwex;-><init>(Lqyi;Landroid/view/View;)V

    .line 21
    .line 22
    .line 23
    iget-object v0, p0, Lqxa;->b:Lbar;

    .line 24
    .line 25
    invoke-virtual {v0, v1, v7}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    iget-object v0, v7, Lwex;->b:Ljava/lang/Object;

    .line 29
    .line 30
    iget-object v1, v7, Lwex;->a:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v1, Lqyi;

    .line 33
    .line 34
    iget-boolean v2, v1, Lqyi;->u:Z

    .line 35
    .line 36
    if-eqz v2, :cond_1

    .line 37
    .line 38
    iget-object v1, v1, Lqyi;->c:Landroid/view/View;

    .line 39
    .line 40
    invoke-direct {p0, v1}, Lqxa;->Y(Landroid/view/View;)Landroid/view/View;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    iget-object v1, v7, Lwex;->c:Ljava/lang/Object;

    .line 45
    .line 46
    if-nez v1, :cond_0

    .line 47
    .line 48
    new-instance v3, Lqwu;

    .line 49
    .line 50
    move-object v6, v0

    .line 51
    check-cast v6, Landroid/graphics/Rect;

    .line 52
    .line 53
    move-object v4, p0

    .line 54
    move-object v8, p1

    .line 55
    invoke-direct/range {v3 .. v8}, Lqwu;-><init>(Lqxa;Landroid/view/View;Landroid/graphics/Rect;Lwex;Lqwy;)V

    .line 56
    .line 57
    .line 58
    iput-object v3, v7, Lwex;->c:Ljava/lang/Object;

    .line 59
    .line 60
    move-object v1, v3

    .line 61
    :cond_0
    invoke-virtual {v5}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    iput-object p0, v7, Lwex;->d:Ljava/lang/Object;

    .line 66
    .line 67
    invoke-virtual {p0, v1}, Landroid/view/ViewTreeObserver;->addOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 68
    .line 69
    .line 70
    :cond_1
    return-void
.end method

.method private static ag(Laatf;)Laatf;
    .locals 1

    .line 1
    :goto_0
    if-eqz p0, :cond_0

    .line 2
    .line 3
    move-object v0, p0

    .line 4
    check-cast v0, Laatf;

    .line 5
    .line 6
    iget-object v0, v0, Laatf;->c:Ljava/lang/Object;

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    move-object p0, v0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    check-cast p0, Laatf;

    .line 13
    .line 14
    return-object p0
.end method

.method private final ah(Landroid/view/View;Laatf;Z)V
    .locals 2

    .line 1
    :goto_0
    if-eqz p2, :cond_2

    .line 2
    .line 3
    check-cast p2, Laatf;

    .line 4
    .line 5
    iget-object v0, p2, Laatf;->b:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    move-object v1, v0

    .line 10
    check-cast v1, Landroid/animation/Animator;

    .line 11
    .line 12
    invoke-virtual {v1, p0}, Landroid/animation/Animator;->removeListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v1}, Landroid/animation/Animator;->end()V

    .line 16
    .line 17
    .line 18
    iget-object v1, p0, Lqxa;->h:Lbar;

    .line 19
    .line 20
    invoke-virtual {v1, v0}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    :cond_0
    if-eqz p3, :cond_1

    .line 24
    .line 25
    iget v0, p2, Laatf;->a:I

    .line 26
    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    invoke-direct {p0, v0, p1}, Lqxa;->ab(ILandroid/view/View;)V

    .line 30
    .line 31
    .line 32
    :cond_1
    iget-object p2, p2, Laatf;->c:Ljava/lang/Object;

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_2
    return-void
.end method


# virtual methods
.method public A(Landroid/view/View;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    iget-object p0, p0, Lqxa;->c:Lbar;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Lqwy;

    .line 11
    .line 12
    if-eqz p0, :cond_1

    .line 13
    .line 14
    iget-object p0, p0, Lqwy;->b:Lqwz;

    .line 15
    .line 16
    sget-object p1, Lqwz;->b:Lqwz;

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    if-eq p0, p1, :cond_0

    .line 20
    .line 21
    sget-object p1, Lqwz;->c:Lqwz;

    .line 22
    .line 23
    if-ne p0, p1, :cond_1

    .line 24
    .line 25
    :cond_0
    move v0, v1

    .line 26
    :cond_1
    return v0
.end method

.method public final B(Landroid/graphics/Rect;)Z
    .locals 5

    .line 1
    iget-object p0, p0, Lqxa;->c:Lbar;

    .line 2
    .line 3
    invoke-virtual {p0}, Lbar;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    new-instance v0, Landroid/graphics/Rect;

    .line 11
    .line 12
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 13
    .line 14
    .line 15
    move v2, v1

    .line 16
    :goto_0
    iget v3, p0, Lbar;->d:I

    .line 17
    .line 18
    if-ge v2, v3, :cond_1

    .line 19
    .line 20
    invoke-virtual {p0, v2}, Lbar;->g(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Lqwy;

    .line 25
    .line 26
    iget-object v3, v3, Lqwy;->a:Lqyi;

    .line 27
    .line 28
    iget-boolean v4, v3, Lqyi;->t:Z

    .line 29
    .line 30
    if-eqz v4, :cond_0

    .line 31
    .line 32
    iget-object v3, v3, Lqyi;->b:Landroid/view/View;

    .line 33
    .line 34
    invoke-static {v3, v0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {v0, p1}, Landroid/graphics/Rect;->intersect(Landroid/graphics/Rect;)Z

    .line 38
    .line 39
    .line 40
    move-result v3

    .line 41
    if-eqz v3, :cond_0

    .line 42
    .line 43
    const/4 v1, 0x1

    .line 44
    goto :goto_1

    .line 45
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_1
    :goto_1
    return v1
.end method

.method public synthetic C(Lkar;)V
    .locals 0

    .line 1
    return-void
.end method

.method public synthetic D(Lkar;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic E(Landroid/view/View;Landroid/view/View;III)V
    .locals 7

    .line 1
    const/4 v6, 0x0

    .line 2
    move-object v0, p0

    .line 3
    move-object v1, p1

    .line 4
    move-object v2, p2

    .line 5
    move v3, p3

    .line 6
    move v4, p4

    .line 7
    move v5, p5

    .line 8
    invoke-static/range {v0 .. v6}, Lrfl;->i(Lqxf;Landroid/view/View;Landroid/view/View;IIILandroid/animation/Animator;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final G()I
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    const v1, 0x7fffffff

    .line 3
    .line 4
    .line 5
    :goto_0
    iget-object v2, p0, Lqxa;->c:Lbar;

    .line 6
    .line 7
    iget v3, v2, Lbar;->d:I

    .line 8
    .line 9
    if-ge v0, v3, :cond_1

    .line 10
    .line 11
    invoke-virtual {v2, v0}, Lbar;->g(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    check-cast v2, Lqwy;

    .line 16
    .line 17
    new-instance v3, Landroid/graphics/Rect;

    .line 18
    .line 19
    invoke-direct {v3}, Landroid/graphics/Rect;-><init>()V

    .line 20
    .line 21
    .line 22
    iget-object v4, v2, Lqwy;->a:Lqyi;

    .line 23
    .line 24
    iget-boolean v5, v4, Lqyi;->q:Z

    .line 25
    .line 26
    if-eqz v5, :cond_0

    .line 27
    .line 28
    iget-object v4, v4, Lqyi;->b:Landroid/view/View;

    .line 29
    .line 30
    invoke-virtual {v4}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    instance-of v5, v4, Landroid/view/View;

    .line 35
    .line 36
    if-eqz v5, :cond_0

    .line 37
    .line 38
    check-cast v4, Landroid/view/View;

    .line 39
    .line 40
    iget-object v2, v2, Lqwy;->a:Lqyi;

    .line 41
    .line 42
    iget-object v2, v2, Lqyi;->r:Landroid/view/View;

    .line 43
    .line 44
    invoke-virtual {v4, v3}, Landroid/view/View;->getGlobalVisibleRect(Landroid/graphics/Rect;)Z

    .line 45
    .line 46
    .line 47
    invoke-virtual {v3}, Landroid/graphics/Rect;->isEmpty()Z

    .line 48
    .line 49
    .line 50
    move-result v2

    .line 51
    if-nez v2, :cond_0

    .line 52
    .line 53
    iget v2, v3, Landroid/graphics/Rect;->top:I

    .line 54
    .line 55
    invoke-static {v1, v2}, Ljava/lang/Math;->min(II)I

    .line 56
    .line 57
    .line 58
    move-result v1

    .line 59
    :cond_0
    add-int/lit8 v0, v0, 0x1

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_1
    return v1
.end method

.method final H()Ljava/util/List;
    .locals 1

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    iget-object p0, p0, Lqxa;->i:Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v0, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 6
    .line 7
    .line 8
    return-object v0
.end method

.method public synthetic I()Ljava/util/List;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final J(Lqwy;ZZ)V
    .locals 49

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    iget-object v2, v0, Lqwy;->a:Lqyi;

    .line 6
    .line 7
    iget-object v3, v2, Lqyi;->b:Landroid/view/View;

    .line 8
    .line 9
    iget-object v4, v2, Lqyi;->c:Landroid/view/View;

    .line 10
    .line 11
    iget-boolean v5, v2, Lqyi;->s:Z

    .line 12
    .line 13
    const/4 v6, 0x2

    .line 14
    new-array v7, v6, [F

    .line 15
    .line 16
    if-eqz v5, :cond_0

    .line 17
    .line 18
    invoke-virtual {v4}, Landroid/view/View;->getPaddingLeft()I

    .line 19
    .line 20
    .line 21
    move-result v5

    .line 22
    invoke-virtual {v4}, Landroid/view/View;->getPaddingTop()I

    .line 23
    .line 24
    .line 25
    move-result v8

    .line 26
    invoke-virtual {v4}, Landroid/view/View;->getPaddingRight()I

    .line 27
    .line 28
    .line 29
    move-result v9

    .line 30
    invoke-virtual {v4}, Landroid/view/View;->getPaddingBottom()I

    .line 31
    .line 32
    .line 33
    move-result v10

    .line 34
    invoke-virtual {v3, v5, v8, v9, v10}, Landroid/view/View;->setPadding(IIII)V

    .line 35
    .line 36
    .line 37
    :cond_0
    iget-boolean v5, v2, Lqyi;->M:Z

    .line 38
    .line 39
    if-eqz v5, :cond_1

    .line 40
    .line 41
    iget v5, v1, Lqxa;->k:I

    .line 42
    .line 43
    invoke-virtual {v3, v5}, Landroid/view/View;->setLayoutDirection(I)V

    .line 44
    .line 45
    .line 46
    :cond_1
    iget-object v5, v0, Lqwy;->a:Lqyi;

    .line 47
    .line 48
    iget-object v8, v5, Lqyi;->b:Landroid/view/View;

    .line 49
    .line 50
    iget-object v9, v5, Lqyi;->c:Landroid/view/View;

    .line 51
    .line 52
    invoke-direct {v1, v9}, Lqxa;->Y(Landroid/view/View;)Landroid/view/View;

    .line 53
    .line 54
    .line 55
    move-result-object v10

    .line 56
    invoke-virtual {v5}, Lqyi;->w()Z

    .line 57
    .line 58
    .line 59
    move-result v11

    .line 60
    const/4 v12, 0x1

    .line 61
    if-nez v11, :cond_2

    .line 62
    .line 63
    iget-object v11, v1, Lqxa;->f:Landroid/view/View;

    .line 64
    .line 65
    if-eq v10, v11, :cond_2

    .line 66
    .line 67
    const/4 v11, 0x0

    .line 68
    goto :goto_0

    .line 69
    :cond_2
    move v11, v12

    .line 70
    :goto_0
    iget-object v14, v5, Lqyi;->N:Lqyg;

    .line 71
    .line 72
    invoke-virtual {v14}, Lqyg;->ordinal()I

    .line 73
    .line 74
    .line 75
    move-result v14

    .line 76
    if-eqz v14, :cond_5

    .line 77
    .line 78
    if-eq v14, v12, :cond_4

    .line 79
    .line 80
    if-ne v14, v6, :cond_3

    .line 81
    .line 82
    const/4 v14, 0x0

    .line 83
    goto :goto_1

    .line 84
    :cond_3
    new-instance v0, Ljava/lang/RuntimeException;

    .line 85
    .line 86
    const/4 v1, 0x0

    .line 87
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 88
    .line 89
    .line 90
    throw v0

    .line 91
    :cond_4
    move v14, v12

    .line 92
    goto :goto_1

    .line 93
    :cond_5
    move v14, v11

    .line 94
    :goto_1
    iget-object v15, v0, Lqwy;->f:Landroid/graphics/Rect;

    .line 95
    .line 96
    if-eqz v14, :cond_6

    .line 97
    .line 98
    invoke-static {v15}, Ltsh;->z(Landroid/graphics/Rect;)V

    .line 99
    .line 100
    .line 101
    goto :goto_2

    .line 102
    :cond_6
    invoke-static {v15}, Ltsh;->A(Landroid/graphics/Rect;)V

    .line 103
    .line 104
    .line 105
    :goto_2
    new-instance v14, Landroid/graphics/Matrix;

    .line 106
    .line 107
    invoke-direct {v14}, Landroid/graphics/Matrix;-><init>()V

    .line 108
    .line 109
    .line 110
    move/from16 v16, v12

    .line 111
    .line 112
    new-instance v12, Landroid/graphics/RectF;

    .line 113
    .line 114
    invoke-direct {v12}, Landroid/graphics/RectF;-><init>()V

    .line 115
    .line 116
    .line 117
    const/16 v17, 0x0

    .line 118
    .line 119
    const/4 v13, 0x0

    .line 120
    if-eqz v11, :cond_7

    .line 121
    .line 122
    invoke-virtual {v15}, Landroid/graphics/Rect;->width()I

    .line 123
    .line 124
    .line 125
    move-result v9

    .line 126
    int-to-float v9, v9

    .line 127
    invoke-virtual {v15}, Landroid/graphics/Rect;->height()I

    .line 128
    .line 129
    .line 130
    move-result v11

    .line 131
    int-to-float v11, v11

    .line 132
    invoke-virtual {v12, v13, v13, v9, v11}, Landroid/graphics/RectF;->set(FFFF)V

    .line 133
    .line 134
    .line 135
    iget v9, v15, Landroid/graphics/Rect;->left:I

    .line 136
    .line 137
    int-to-float v9, v9

    .line 138
    iget v11, v15, Landroid/graphics/Rect;->top:I

    .line 139
    .line 140
    int-to-float v11, v11

    .line 141
    invoke-virtual {v14, v9, v11}, Landroid/graphics/Matrix;->postTranslate(FF)Z

    .line 142
    .line 143
    .line 144
    move/from16 v18, v13

    .line 145
    .line 146
    goto :goto_4

    .line 147
    :cond_7
    invoke-virtual {v10}, Landroid/view/View;->getWidth()I

    .line 148
    .line 149
    .line 150
    move-result v11

    .line 151
    int-to-float v11, v11

    .line 152
    invoke-virtual {v10}, Landroid/view/View;->getHeight()I

    .line 153
    .line 154
    .line 155
    move-result v6

    .line 156
    int-to-float v6, v6

    .line 157
    invoke-virtual {v12, v13, v13, v11, v6}, Landroid/graphics/RectF;->set(FFFF)V

    .line 158
    .line 159
    .line 160
    invoke-static {v14, v10}, Ltrw;->t(Landroid/graphics/Matrix;Landroid/view/View;)V

    .line 161
    .line 162
    .line 163
    iget v6, v12, Landroid/graphics/RectF;->left:F

    .line 164
    .line 165
    invoke-virtual {v5}, Lqyi;->u()I

    .line 166
    .line 167
    .line 168
    move-result v11

    .line 169
    int-to-float v11, v11

    .line 170
    add-float/2addr v6, v11

    .line 171
    iput v6, v12, Landroid/graphics/RectF;->left:F

    .line 172
    .line 173
    iget v6, v12, Landroid/graphics/RectF;->right:F

    .line 174
    .line 175
    invoke-virtual {v5}, Lqyi;->z()Z

    .line 176
    .line 177
    .line 178
    move-result v11

    .line 179
    move/from16 v18, v13

    .line 180
    .line 181
    iget-boolean v13, v5, Lqyi;->k:Z

    .line 182
    .line 183
    if-eqz v13, :cond_9

    .line 184
    .line 185
    if-eqz v11, :cond_8

    .line 186
    .line 187
    invoke-virtual {v9}, Landroid/view/View;->getPaddingLeft()I

    .line 188
    .line 189
    .line 190
    move-result v9

    .line 191
    goto :goto_3

    .line 192
    :cond_8
    move/from16 v11, v17

    .line 193
    .line 194
    :cond_9
    iget-boolean v13, v5, Lqyi;->l:Z

    .line 195
    .line 196
    if-eqz v13, :cond_a

    .line 197
    .line 198
    if-nez v11, :cond_a

    .line 199
    .line 200
    invoke-virtual {v9}, Landroid/view/View;->getPaddingRight()I

    .line 201
    .line 202
    .line 203
    move-result v9

    .line 204
    goto :goto_3

    .line 205
    :cond_a
    move/from16 v9, v17

    .line 206
    .line 207
    :goto_3
    int-to-float v9, v9

    .line 208
    sub-float/2addr v6, v9

    .line 209
    iput v6, v12, Landroid/graphics/RectF;->right:F

    .line 210
    .line 211
    iget-boolean v6, v5, Lqyi;->m:Z

    .line 212
    .line 213
    if-eqz v6, :cond_b

    .line 214
    .line 215
    iget v6, v12, Landroid/graphics/RectF;->top:F

    .line 216
    .line 217
    invoke-virtual {v10}, Landroid/view/View;->getPaddingTop()I

    .line 218
    .line 219
    .line 220
    move-result v9

    .line 221
    int-to-float v9, v9

    .line 222
    add-float/2addr v6, v9

    .line 223
    iput v6, v12, Landroid/graphics/RectF;->top:F

    .line 224
    .line 225
    :cond_b
    iget-boolean v6, v5, Lqyi;->n:Z

    .line 226
    .line 227
    if-eqz v6, :cond_c

    .line 228
    .line 229
    iget v6, v12, Landroid/graphics/RectF;->bottom:F

    .line 230
    .line 231
    invoke-virtual {v10}, Landroid/view/View;->getPaddingBottom()I

    .line 232
    .line 233
    .line 234
    move-result v9

    .line 235
    int-to-float v9, v9

    .line 236
    sub-float/2addr v6, v9

    .line 237
    iput v6, v12, Landroid/graphics/RectF;->bottom:F

    .line 238
    .line 239
    :cond_c
    :goto_4
    const/16 v6, 0x9

    .line 240
    .line 241
    new-array v9, v6, [F

    .line 242
    .line 243
    invoke-virtual {v14, v9}, Landroid/graphics/Matrix;->getValues([F)V

    .line 244
    .line 245
    .line 246
    aget v11, v9, v17

    .line 247
    .line 248
    move-object v13, v7

    .line 249
    float-to-double v6, v11

    .line 250
    aget v11, v9, v16

    .line 251
    .line 252
    move-object/from16 v21, v9

    .line 253
    .line 254
    move-object/from16 v20, v10

    .line 255
    .line 256
    float-to-double v9, v11

    .line 257
    invoke-static {v6, v7, v9, v10}, Ljava/lang/Math;->hypot(DD)D

    .line 258
    .line 259
    .line 260
    move-result-wide v6

    .line 261
    double-to-float v6, v6

    .line 262
    const/4 v7, 0x3

    .line 263
    aget v9, v21, v7

    .line 264
    .line 265
    float-to-double v9, v9

    .line 266
    const/4 v11, 0x4

    .line 267
    move/from16 v22, v7

    .line 268
    .line 269
    aget v7, v21, v11

    .line 270
    .line 271
    move/from16 v23, v11

    .line 272
    .line 273
    move-object/from16 v21, v12

    .line 274
    .line 275
    float-to-double v11, v7

    .line 276
    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->hypot(DD)D

    .line 277
    .line 278
    .line 279
    move-result-wide v9

    .line 280
    double-to-float v7, v9

    .line 281
    const/4 v9, 0x2

    .line 282
    new-array v10, v9, [F

    .line 283
    .line 284
    aput v6, v10, v17

    .line 285
    .line 286
    aput v7, v10, v16

    .line 287
    .line 288
    iget-boolean v6, v5, Lqyi;->A:Z

    .line 289
    .line 290
    if-eqz v6, :cond_d

    .line 291
    .line 292
    invoke-virtual {v8}, Landroid/view/View;->getScaleX()F

    .line 293
    .line 294
    .line 295
    move-result v6

    .line 296
    invoke-virtual {v8}, Landroid/view/View;->getScaleY()F

    .line 297
    .line 298
    .line 299
    move-result v7

    .line 300
    goto :goto_5

    .line 301
    :cond_d
    aget v6, v10, v17

    .line 302
    .line 303
    aget v7, v10, v16

    .line 304
    .line 305
    :goto_5
    invoke-virtual {v5}, Lqyi;->t()F

    .line 306
    .line 307
    .line 308
    move-result v9

    .line 309
    cmpl-float v9, v9, v18

    .line 310
    .line 311
    if-eqz v9, :cond_e

    .line 312
    .line 313
    invoke-virtual {v5}, Lqyi;->a()F

    .line 314
    .line 315
    .line 316
    move-result v9

    .line 317
    cmpl-float v9, v9, v18

    .line 318
    .line 319
    if-eqz v9, :cond_e

    .line 320
    .line 321
    iget-object v9, v5, Lqyi;->C:Lqyf;

    .line 322
    .line 323
    sget-object v11, Lqyf;->c:Lqyf;

    .line 324
    .line 325
    if-eq v9, v11, :cond_e

    .line 326
    .line 327
    iget-object v9, v5, Lqyi;->D:Lqyf;

    .line 328
    .line 329
    if-eq v9, v11, :cond_e

    .line 330
    .line 331
    iget-boolean v9, v5, Lqyi;->P:Z

    .line 332
    .line 333
    if-nez v9, :cond_e

    .line 334
    .line 335
    new-instance v9, Landroid/util/Size;

    .line 336
    .line 337
    move/from16 v11, v17

    .line 338
    .line 339
    invoke-direct {v9, v11, v11}, Landroid/util/Size;-><init>(II)V

    .line 340
    .line 341
    .line 342
    goto :goto_6

    .line 343
    :cond_e
    iget v9, v0, Lqwy;->c:I

    .line 344
    .line 345
    iget v11, v0, Lqwy;->d:I

    .line 346
    .line 347
    invoke-static {v8, v15, v9, v11}, Lqxa;->X(Landroid/view/View;Landroid/graphics/Rect;II)Landroid/util/Size;

    .line 348
    .line 349
    .line 350
    move-result-object v9

    .line 351
    :goto_6
    invoke-virtual {v9}, Landroid/util/Size;->getWidth()I

    .line 352
    .line 353
    .line 354
    move-result v11

    .line 355
    int-to-float v11, v11

    .line 356
    invoke-virtual {v9}, Landroid/util/Size;->getHeight()I

    .line 357
    .line 358
    .line 359
    move-result v9

    .line 360
    int-to-float v9, v9

    .line 361
    iget-object v12, v5, Lqyi;->e:Lqyh;

    .line 362
    .line 363
    move-object/from16 v24, v4

    .line 364
    .line 365
    iget-object v4, v5, Lqyi;->f:Lqyh;

    .line 366
    .line 367
    move-object/from16 v25, v8

    .line 368
    .line 369
    iget-object v8, v1, Lqxa;->o:Lqwx;

    .line 370
    .line 371
    move-object/from16 v26, v13

    .line 372
    .line 373
    iget-object v13, v1, Lqxa;->n:Lqww;

    .line 374
    .line 375
    iput-object v5, v8, Lqwx;->a:Lqyi;

    .line 376
    .line 377
    iput-object v15, v8, Lqwx;->b:Landroid/graphics/Rect;

    .line 378
    .line 379
    move-object/from16 v27, v2

    .line 380
    .line 381
    move-object/from16 v2, v21

    .line 382
    .line 383
    iput-object v2, v8, Lqwx;->c:Landroid/graphics/RectF;

    .line 384
    .line 385
    iput-object v14, v8, Lqwx;->d:Landroid/graphics/Matrix;

    .line 386
    .line 387
    iput-object v10, v8, Lqwx;->e:[F

    .line 388
    .line 389
    iput v6, v8, Lqwx;->f:F

    .line 390
    .line 391
    iput v7, v8, Lqwx;->g:F

    .line 392
    .line 393
    iput v11, v8, Lqwx;->h:F

    .line 394
    .line 395
    iput v9, v8, Lqwx;->i:F

    .line 396
    .line 397
    iput-object v13, v8, Lqwx;->j:Lqww;

    .line 398
    .line 399
    :try_start_0
    iget-boolean v9, v5, Lqyi;->O:Z

    .line 400
    .line 401
    if-eqz v9, :cond_16

    .line 402
    .line 403
    const/4 v9, 0x2

    .line 404
    new-array v10, v9, [F

    .line 405
    .line 406
    new-array v11, v9, [Lqyh;

    .line 407
    .line 408
    const/16 v17, 0x0

    .line 409
    .line 410
    aput-object v12, v11, v17

    .line 411
    .line 412
    aput-object v4, v11, v16

    .line 413
    .line 414
    iget-object v4, v8, Lqwx;->a:Lqyi;

    .line 415
    .line 416
    iget-object v9, v4, Lqyi;->e:Lqyh;

    .line 417
    .line 418
    iget-object v4, v4, Lqyi;->f:Lqyh;

    .line 419
    .line 420
    new-instance v12, Lqww;

    .line 421
    .line 422
    invoke-direct {v12}, Ljava/lang/Object;-><init>()V

    .line 423
    .line 424
    .line 425
    invoke-virtual {v8, v9, v12}, Lqwx;->c(Lqyh;Lqww;)V

    .line 426
    .line 427
    .line 428
    move/from16 v13, v16

    .line 429
    .line 430
    invoke-virtual {v8, v12, v13}, Lqwx;->a(Lqww;Z)F

    .line 431
    .line 432
    .line 433
    move-result v21

    .line 434
    new-instance v13, Lqww;

    .line 435
    .line 436
    invoke-direct {v13}, Ljava/lang/Object;-><init>()V

    .line 437
    .line 438
    .line 439
    invoke-virtual {v8, v4, v13}, Lqwx;->d(Lqyh;Lqww;)V

    .line 440
    .line 441
    .line 442
    move-object/from16 v28, v2

    .line 443
    .line 444
    const/4 v2, 0x0

    .line 445
    invoke-virtual {v8, v13, v2}, Lqwx;->a(Lqww;Z)F

    .line 446
    .line 447
    .line 448
    move-result v17

    .line 449
    cmpl-float v21, v21, v18

    .line 450
    .line 451
    if-nez v21, :cond_f

    .line 452
    .line 453
    cmpl-float v17, v17, v18

    .line 454
    .line 455
    if-nez v17, :cond_f

    .line 456
    .line 457
    aput-object v9, v11, v2

    .line 458
    .line 459
    const/16 v16, 0x1

    .line 460
    .line 461
    aput-object v4, v11, v16

    .line 462
    .line 463
    iget v4, v12, Lqww;->d:F

    .line 464
    .line 465
    aput v4, v10, v2

    .line 466
    .line 467
    iget v2, v13, Lqww;->d:F

    .line 468
    .line 469
    aput v2, v10, v16

    .line 470
    .line 471
    iget-object v2, v8, Lqwx;->j:Lqww;

    .line 472
    .line 473
    invoke-virtual {v2, v13}, Lqww;->a(Lqww;)V

    .line 474
    .line 475
    .line 476
    move/from16 v30, v6

    .line 477
    .line 478
    move/from16 v31, v7

    .line 479
    .line 480
    move-object/from16 v34, v10

    .line 481
    .line 482
    move-object/from16 v35, v11

    .line 483
    .line 484
    const/16 v16, 0x1

    .line 485
    .line 486
    const/16 v17, 0x0

    .line 487
    .line 488
    goto/16 :goto_c

    .line 489
    .line 490
    :cond_f
    const/4 v2, 0x1

    .line 491
    invoke-virtual {v8, v12, v2}, Lqwx;->a(Lqww;Z)F

    .line 492
    .line 493
    .line 494
    move-result v21

    .line 495
    const/4 v2, 0x0

    .line 496
    invoke-virtual {v8, v13, v2}, Lqwx;->a(Lqww;Z)F

    .line 497
    .line 498
    .line 499
    move-result v29

    .line 500
    add-float v21, v21, v29

    .line 501
    .line 502
    iget-object v2, v8, Lqwx;->a:Lqyi;

    .line 503
    .line 504
    move-object/from16 v29, v4

    .line 505
    .line 506
    iget-object v4, v2, Lqyi;->g:Lwyx;

    .line 507
    .line 508
    check-cast v4, Lxed;

    .line 509
    .line 510
    iget v4, v4, Lxed;->d:I

    .line 511
    .line 512
    iget-object v2, v2, Lqyi;->h:Lwyx;

    .line 513
    .line 514
    check-cast v2, Lxed;

    .line 515
    .line 516
    iget v2, v2, Lxed;->d:I

    .line 517
    .line 518
    invoke-static {v4, v2}, Ljava/lang/Math;->max(II)I

    .line 519
    .line 520
    .line 521
    move-result v2

    .line 522
    move/from16 v30, v6

    .line 523
    .line 524
    move/from16 v31, v7

    .line 525
    .line 526
    move-object v6, v9

    .line 527
    move-object/from16 v7, v29

    .line 528
    .line 529
    const/4 v4, 0x0

    .line 530
    :goto_7
    if-ge v4, v2, :cond_14

    .line 531
    .line 532
    move/from16 v32, v2

    .line 533
    .line 534
    iget-object v2, v8, Lqwx;->a:Lqyi;

    .line 535
    .line 536
    move-object/from16 v33, v9

    .line 537
    .line 538
    iget-object v9, v2, Lqyi;->g:Lwyx;

    .line 539
    .line 540
    move-object/from16 v34, v10

    .line 541
    .line 542
    move-object v10, v9

    .line 543
    check-cast v10, Lxed;

    .line 544
    .line 545
    iget v10, v10, Lxed;->d:I

    .line 546
    .line 547
    if-ge v4, v10, :cond_10

    .line 548
    .line 549
    invoke-virtual {v9, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v2

    .line 553
    check-cast v2, Lqyh;

    .line 554
    .line 555
    goto :goto_8

    .line 556
    :cond_10
    iget-object v2, v2, Lqyi;->e:Lqyh;

    .line 557
    .line 558
    :goto_8
    iget-object v9, v8, Lqwx;->a:Lqyi;

    .line 559
    .line 560
    iget-object v10, v9, Lqyi;->h:Lwyx;

    .line 561
    .line 562
    move-object/from16 v35, v11

    .line 563
    .line 564
    move-object v11, v10

    .line 565
    check-cast v11, Lxed;

    .line 566
    .line 567
    iget v11, v11, Lxed;->d:I

    .line 568
    .line 569
    if-ge v4, v11, :cond_11

    .line 570
    .line 571
    invoke-virtual {v10, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 572
    .line 573
    .line 574
    move-result-object v9

    .line 575
    check-cast v9, Lqyh;

    .line 576
    .line 577
    goto :goto_9

    .line 578
    :cond_11
    iget-object v9, v9, Lqyi;->f:Lqyh;

    .line 579
    .line 580
    :goto_9
    invoke-virtual {v8, v2, v12}, Lqwx;->c(Lqyh;Lqww;)V

    .line 581
    .line 582
    .line 583
    const/4 v10, 0x1

    .line 584
    invoke-virtual {v8, v12, v10}, Lqwx;->a(Lqww;Z)F

    .line 585
    .line 586
    .line 587
    move-result v11

    .line 588
    invoke-virtual {v8, v9, v13}, Lqwx;->d(Lqyh;Lqww;)V

    .line 589
    .line 590
    .line 591
    const/4 v10, 0x0

    .line 592
    invoke-virtual {v8, v13, v10}, Lqwx;->a(Lqww;Z)F

    .line 593
    .line 594
    .line 595
    move-result v17

    .line 596
    cmpl-float v11, v11, v18

    .line 597
    .line 598
    if-nez v11, :cond_12

    .line 599
    .line 600
    cmpl-float v11, v17, v18

    .line 601
    .line 602
    if-nez v11, :cond_12

    .line 603
    .line 604
    move-object v4, v9

    .line 605
    move-object v9, v2

    .line 606
    const/4 v2, 0x1

    .line 607
    goto :goto_a

    .line 608
    :cond_12
    const/4 v11, 0x1

    .line 609
    invoke-virtual {v8, v12, v11}, Lqwx;->a(Lqww;Z)F

    .line 610
    .line 611
    .line 612
    move-result v36

    .line 613
    invoke-virtual {v8, v13, v10}, Lqwx;->a(Lqww;Z)F

    .line 614
    .line 615
    .line 616
    move-result v11

    .line 617
    add-float v36, v36, v11

    .line 618
    .line 619
    cmpg-float v10, v36, v21

    .line 620
    .line 621
    if-gez v10, :cond_13

    .line 622
    .line 623
    move-object v6, v2

    .line 624
    move-object v7, v9

    .line 625
    move/from16 v21, v36

    .line 626
    .line 627
    :cond_13
    add-int/lit8 v4, v4, 0x1

    .line 628
    .line 629
    move/from16 v2, v32

    .line 630
    .line 631
    move-object/from16 v9, v33

    .line 632
    .line 633
    move-object/from16 v10, v34

    .line 634
    .line 635
    move-object/from16 v11, v35

    .line 636
    .line 637
    goto :goto_7

    .line 638
    :cond_14
    move-object/from16 v34, v10

    .line 639
    .line 640
    move-object/from16 v35, v11

    .line 641
    .line 642
    move-object/from16 v4, v29

    .line 643
    .line 644
    const/4 v2, 0x0

    .line 645
    :goto_a
    if-nez v2, :cond_15

    .line 646
    .line 647
    invoke-virtual {v8, v6, v12}, Lqwx;->c(Lqyh;Lqww;)V

    .line 648
    .line 649
    .line 650
    invoke-virtual {v8, v7, v13}, Lqwx;->d(Lqyh;Lqww;)V

    .line 651
    .line 652
    .line 653
    goto :goto_b

    .line 654
    :cond_15
    move-object v7, v4

    .line 655
    move-object v6, v9

    .line 656
    :goto_b
    const/16 v17, 0x0

    .line 657
    .line 658
    aput-object v6, v35, v17

    .line 659
    .line 660
    const/16 v16, 0x1

    .line 661
    .line 662
    aput-object v7, v35, v16

    .line 663
    .line 664
    iget v2, v12, Lqww;->d:F

    .line 665
    .line 666
    aput v2, v34, v17

    .line 667
    .line 668
    iget v2, v13, Lqww;->d:F

    .line 669
    .line 670
    aput v2, v34, v16

    .line 671
    .line 672
    iget-object v2, v8, Lqwx;->j:Lqww;

    .line 673
    .line 674
    invoke-virtual {v2, v13}, Lqww;->a(Lqww;)V

    .line 675
    .line 676
    .line 677
    :goto_c
    aget-object v2, v35, v17

    .line 678
    .line 679
    aget-object v4, v35, v16

    .line 680
    .line 681
    aget v6, v34, v17

    .line 682
    .line 683
    aget v7, v34, v16

    .line 684
    .line 685
    const/4 v10, 0x0

    .line 686
    goto :goto_d

    .line 687
    :cond_16
    move-object/from16 v28, v2

    .line 688
    .line 689
    move/from16 v30, v6

    .line 690
    .line 691
    move/from16 v31, v7

    .line 692
    .line 693
    iget-object v2, v5, Lqyi;->g:Lwyx;

    .line 694
    .line 695
    const/4 v10, 0x1

    .line 696
    invoke-virtual {v8, v12, v2, v10}, Lqwx;->b(Lqyh;Lwyx;Z)Lqyh;

    .line 697
    .line 698
    .line 699
    move-result-object v2

    .line 700
    iget v6, v13, Lqww;->d:F

    .line 701
    .line 702
    iget-object v7, v5, Lqyi;->h:Lwyx;

    .line 703
    .line 704
    const/4 v10, 0x0

    .line 705
    invoke-virtual {v8, v4, v7, v10}, Lqwx;->b(Lqyh;Lwyx;Z)Lqyh;

    .line 706
    .line 707
    .line 708
    move-result-object v4

    .line 709
    iget v7, v13, Lqww;->d:F
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 710
    .line 711
    :goto_d
    invoke-virtual {v8}, Lqwx;->e()V

    .line 712
    .line 713
    .line 714
    const/4 v9, 0x2

    .line 715
    new-array v8, v9, [F

    .line 716
    .line 717
    aput v6, v8, v10

    .line 718
    .line 719
    const/16 v16, 0x1

    .line 720
    .line 721
    aput v7, v8, v16

    .line 722
    .line 723
    new-array v6, v9, [F

    .line 724
    .line 725
    new-array v7, v9, [F

    .line 726
    .line 727
    aput v30, v7, v10

    .line 728
    .line 729
    aput v31, v7, v16

    .line 730
    .line 731
    iget-object v9, v0, Lqwy;->a:Lqyi;

    .line 732
    .line 733
    invoke-virtual/range {v20 .. v20}, Landroid/view/View;->getWidth()I

    .line 734
    .line 735
    .line 736
    move-result v10

    .line 737
    if-nez v10, :cond_17

    .line 738
    .line 739
    invoke-virtual/range {v20 .. v20}, Landroid/view/View;->getHeight()I

    .line 740
    .line 741
    .line 742
    move-result v10

    .line 743
    if-nez v10, :cond_17

    .line 744
    .line 745
    iget-boolean v10, v9, Lqyi;->E:Z

    .line 746
    .line 747
    if-eqz v10, :cond_17

    .line 748
    .line 749
    move-object/from16 v19, v6

    .line 750
    .line 751
    move-object/from16 v20, v7

    .line 752
    .line 753
    const/16 v16, 0x1

    .line 754
    .line 755
    goto/16 :goto_13

    .line 756
    .line 757
    :cond_17
    iget v10, v2, Lqyh;->d:F

    .line 758
    .line 759
    cmpl-float v11, v10, v18

    .line 760
    .line 761
    if-eqz v11, :cond_18

    .line 762
    .line 763
    iget v11, v4, Lqyh;->d:F

    .line 764
    .line 765
    cmpl-float v11, v11, v18

    .line 766
    .line 767
    if-eqz v11, :cond_18

    .line 768
    .line 769
    iget-object v11, v9, Lqyi;->C:Lqyf;

    .line 770
    .line 771
    sget-object v12, Lqyf;->c:Lqyf;

    .line 772
    .line 773
    if-eq v11, v12, :cond_18

    .line 774
    .line 775
    iget-object v11, v9, Lqyi;->D:Lqyf;

    .line 776
    .line 777
    if-eq v11, v12, :cond_18

    .line 778
    .line 779
    iget-boolean v11, v9, Lqyi;->P:Z

    .line 780
    .line 781
    if-nez v11, :cond_18

    .line 782
    .line 783
    new-instance v0, Landroid/util/Size;

    .line 784
    .line 785
    const/4 v11, 0x0

    .line 786
    invoke-direct {v0, v11, v11}, Landroid/util/Size;-><init>(II)V

    .line 787
    .line 788
    .line 789
    goto :goto_e

    .line 790
    :cond_18
    iget-object v11, v9, Lqyi;->b:Landroid/view/View;

    .line 791
    .line 792
    iget v12, v0, Lqwy;->c:I

    .line 793
    .line 794
    iget v0, v0, Lqwy;->d:I

    .line 795
    .line 796
    invoke-static {v11, v15, v12, v0}, Lqxa;->X(Landroid/view/View;Landroid/graphics/Rect;II)Landroid/util/Size;

    .line 797
    .line 798
    .line 799
    move-result-object v0

    .line 800
    :goto_e
    invoke-virtual {v9}, Lqyi;->w()Z

    .line 801
    .line 802
    .line 803
    move-result v11

    .line 804
    if-eqz v11, :cond_19

    .line 805
    .line 806
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 807
    .line 808
    .line 809
    move-result v11

    .line 810
    int-to-float v11, v11

    .line 811
    const/16 v17, 0x0

    .line 812
    .line 813
    aput v11, v6, v17

    .line 814
    .line 815
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 816
    .line 817
    .line 818
    move-result v11

    .line 819
    int-to-float v11, v11

    .line 820
    const/16 v16, 0x1

    .line 821
    .line 822
    aput v11, v6, v16

    .line 823
    .line 824
    iget-object v11, v9, Lqyi;->b:Landroid/view/View;

    .line 825
    .line 826
    invoke-virtual {v11}, Landroid/view/View;->getScaleX()F

    .line 827
    .line 828
    .line 829
    move-result v12

    .line 830
    aput v12, v7, v17

    .line 831
    .line 832
    invoke-virtual {v11}, Landroid/view/View;->getScaleY()F

    .line 833
    .line 834
    .line 835
    move-result v11

    .line 836
    aput v11, v7, v16

    .line 837
    .line 838
    goto :goto_f

    .line 839
    :cond_19
    const/16 v16, 0x1

    .line 840
    .line 841
    const/16 v17, 0x0

    .line 842
    .line 843
    :goto_f
    const/16 v11, 0x9

    .line 844
    .line 845
    new-array v11, v11, [F

    .line 846
    .line 847
    invoke-virtual {v14, v11}, Landroid/graphics/Matrix;->getValues([F)V

    .line 848
    .line 849
    .line 850
    aget v12, v11, v17

    .line 851
    .line 852
    float-to-double v12, v12

    .line 853
    aget v14, v11, v16

    .line 854
    .line 855
    move-object/from16 v19, v6

    .line 856
    .line 857
    move-object/from16 v20, v7

    .line 858
    .line 859
    float-to-double v6, v14

    .line 860
    invoke-static {v12, v13, v6, v7}, Ljava/lang/Math;->hypot(DD)D

    .line 861
    .line 862
    .line 863
    move-result-wide v6

    .line 864
    double-to-float v6, v6

    .line 865
    aget v7, v11, v22

    .line 866
    .line 867
    float-to-double v12, v7

    .line 868
    aget v7, v11, v23

    .line 869
    .line 870
    move v11, v6

    .line 871
    float-to-double v6, v7

    .line 872
    invoke-static {v12, v13, v6, v7}, Ljava/lang/Math;->hypot(DD)D

    .line 873
    .line 874
    .line 875
    move-result-wide v6

    .line 876
    double-to-float v6, v6

    .line 877
    const/4 v7, 0x2

    .line 878
    new-array v12, v7, [F

    .line 879
    .line 880
    const/16 v17, 0x0

    .line 881
    .line 882
    aput v11, v12, v17

    .line 883
    .line 884
    const/16 v16, 0x1

    .line 885
    .line 886
    aput v6, v12, v16

    .line 887
    .line 888
    iget-boolean v7, v9, Lqyi;->A:Z

    .line 889
    .line 890
    if-eqz v7, :cond_1a

    .line 891
    .line 892
    iget-object v6, v9, Lqyi;->b:Landroid/view/View;

    .line 893
    .line 894
    invoke-virtual {v6}, Landroid/view/View;->getScaleX()F

    .line 895
    .line 896
    .line 897
    move-result v7

    .line 898
    aput v7, v20, v17

    .line 899
    .line 900
    invoke-virtual {v6}, Landroid/view/View;->getScaleY()F

    .line 901
    .line 902
    .line 903
    move-result v6

    .line 904
    aput v6, v20, v16

    .line 905
    .line 906
    goto :goto_10

    .line 907
    :cond_1a
    aget v7, v12, v17

    .line 908
    .line 909
    aput v7, v20, v17

    .line 910
    .line 911
    aput v6, v20, v16

    .line 912
    .line 913
    iget-object v6, v9, Lqyi;->b:Landroid/view/View;

    .line 914
    .line 915
    aget v7, v20, v17

    .line 916
    .line 917
    invoke-virtual {v6, v7}, Landroid/view/View;->setScaleX(F)V

    .line 918
    .line 919
    .line 920
    aget v7, v20, v16

    .line 921
    .line 922
    invoke-virtual {v6, v7}, Landroid/view/View;->setScaleY(F)V

    .line 923
    .line 924
    .line 925
    :goto_10
    iget-object v6, v9, Lqyi;->C:Lqyf;

    .line 926
    .line 927
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 928
    .line 929
    .line 930
    move-result v7

    .line 931
    int-to-float v7, v7

    .line 932
    invoke-virtual/range {v28 .. v28}, Landroid/graphics/RectF;->width()F

    .line 933
    .line 934
    .line 935
    move-result v31

    .line 936
    aget v32, v12, v17

    .line 937
    .line 938
    aget v33, v8, v17

    .line 939
    .line 940
    aget v34, v20, v17

    .line 941
    .line 942
    iget v11, v15, Landroid/graphics/Rect;->left:I

    .line 943
    .line 944
    int-to-float v11, v11

    .line 945
    iget v13, v15, Landroid/graphics/Rect;->right:I

    .line 946
    .line 947
    int-to-float v13, v13

    .line 948
    invoke-static {v9, v2}, Lqxa;->W(Lqyi;Lqyh;)F

    .line 949
    .line 950
    .line 951
    move-result v37

    .line 952
    iget-boolean v14, v9, Lqyi;->P:Z

    .line 953
    .line 954
    move-object/from16 v29, v6

    .line 955
    .line 956
    move/from16 v30, v7

    .line 957
    .line 958
    move/from16 v38, v10

    .line 959
    .line 960
    move/from16 v35, v11

    .line 961
    .line 962
    move/from16 v36, v13

    .line 963
    .line 964
    move/from16 v39, v14

    .line 965
    .line 966
    invoke-static/range {v29 .. v39}, Lqxa;->F(Lqyf;FFFFFFFFFZ)F

    .line 967
    .line 968
    .line 969
    move-result v6

    .line 970
    move/from16 v48, v39

    .line 971
    .line 972
    aput v6, v19, v17

    .line 973
    .line 974
    iget-object v6, v9, Lqyi;->D:Lqyf;

    .line 975
    .line 976
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 977
    .line 978
    .line 979
    move-result v7

    .line 980
    int-to-float v7, v7

    .line 981
    invoke-virtual/range {v28 .. v28}, Landroid/graphics/RectF;->height()F

    .line 982
    .line 983
    .line 984
    move-result v40

    .line 985
    const/16 v16, 0x1

    .line 986
    .line 987
    aget v41, v12, v16

    .line 988
    .line 989
    aget v42, v8, v16

    .line 990
    .line 991
    aget v43, v20, v16

    .line 992
    .line 993
    iget v10, v15, Landroid/graphics/Rect;->top:I

    .line 994
    .line 995
    int-to-float v10, v10

    .line 996
    iget v11, v15, Landroid/graphics/Rect;->bottom:I

    .line 997
    .line 998
    int-to-float v11, v11

    .line 999
    iget v12, v4, Lqyh;->b:F

    .line 1000
    .line 1001
    iget v13, v4, Lqyh;->d:F

    .line 1002
    .line 1003
    move-object/from16 v38, v6

    .line 1004
    .line 1005
    move/from16 v39, v7

    .line 1006
    .line 1007
    move/from16 v44, v10

    .line 1008
    .line 1009
    move/from16 v45, v11

    .line 1010
    .line 1011
    move/from16 v46, v12

    .line 1012
    .line 1013
    move/from16 v47, v13

    .line 1014
    .line 1015
    invoke-static/range {v38 .. v48}, Lqxa;->F(Lqyf;FFFFFFFFFZ)F

    .line 1016
    .line 1017
    .line 1018
    move-result v6

    .line 1019
    aput v6, v19, v16

    .line 1020
    .line 1021
    iget-object v6, v9, Lqyi;->b:Landroid/view/View;

    .line 1022
    .line 1023
    invoke-virtual {v6}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1024
    .line 1025
    .line 1026
    move-result-object v7

    .line 1027
    if-nez v7, :cond_1b

    .line 1028
    .line 1029
    new-instance v7, Landroid/view/ViewGroup$LayoutParams;

    .line 1030
    .line 1031
    const/16 v17, 0x0

    .line 1032
    .line 1033
    aget v9, v19, v17

    .line 1034
    .line 1035
    float-to-int v9, v9

    .line 1036
    aget v10, v19, v16

    .line 1037
    .line 1038
    float-to-int v10, v10

    .line 1039
    invoke-direct {v7, v9, v10}, Landroid/view/ViewGroup$LayoutParams;-><init>(II)V

    .line 1040
    .line 1041
    .line 1042
    goto :goto_11

    .line 1043
    :cond_1b
    const/16 v17, 0x0

    .line 1044
    .line 1045
    :goto_11
    aget v9, v19, v17

    .line 1046
    .line 1047
    float-to-int v9, v9

    .line 1048
    aget v10, v19, v16

    .line 1049
    .line 1050
    float-to-int v10, v10

    .line 1051
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 1052
    .line 1053
    .line 1054
    move-result v11

    .line 1055
    if-ne v9, v11, :cond_1d

    .line 1056
    .line 1057
    iget v11, v7, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 1058
    .line 1059
    if-lez v11, :cond_1c

    .line 1060
    .line 1061
    iget v11, v7, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 1062
    .line 1063
    if-ne v11, v9, :cond_1d

    .line 1064
    .line 1065
    :cond_1c
    const/4 v9, 0x0

    .line 1066
    goto :goto_12

    .line 1067
    :cond_1d
    const/16 v17, 0x0

    .line 1068
    .line 1069
    aget v9, v19, v17

    .line 1070
    .line 1071
    float-to-int v9, v9

    .line 1072
    iput v9, v7, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 1073
    .line 1074
    const/4 v9, 0x1

    .line 1075
    :goto_12
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 1076
    .line 1077
    .line 1078
    move-result v0

    .line 1079
    if-ne v10, v0, :cond_1f

    .line 1080
    .line 1081
    iget v0, v7, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 1082
    .line 1083
    if-lez v0, :cond_1e

    .line 1084
    .line 1085
    iget v0, v7, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 1086
    .line 1087
    if-ne v0, v10, :cond_1f

    .line 1088
    .line 1089
    :cond_1e
    const/16 v16, 0x1

    .line 1090
    .line 1091
    if-nez v9, :cond_20

    .line 1092
    .line 1093
    :goto_13
    const/16 v17, 0x0

    .line 1094
    .line 1095
    goto :goto_14

    .line 1096
    :cond_1f
    const/16 v16, 0x1

    .line 1097
    .line 1098
    aget v0, v19, v16

    .line 1099
    .line 1100
    float-to-int v0, v0

    .line 1101
    iput v0, v7, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 1102
    .line 1103
    :cond_20
    invoke-virtual {v6, v7}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 1104
    .line 1105
    .line 1106
    invoke-static {v6, v15}, Ltrw;->e(Landroid/view/View;Landroid/graphics/Rect;)Landroid/util/Size;

    .line 1107
    .line 1108
    .line 1109
    move-result-object v0

    .line 1110
    invoke-virtual {v0}, Landroid/util/Size;->getWidth()I

    .line 1111
    .line 1112
    .line 1113
    move-result v6

    .line 1114
    int-to-float v6, v6

    .line 1115
    const/16 v17, 0x0

    .line 1116
    .line 1117
    aput v6, v19, v17

    .line 1118
    .line 1119
    invoke-virtual {v0}, Landroid/util/Size;->getHeight()I

    .line 1120
    .line 1121
    .line 1122
    move-result v0

    .line 1123
    int-to-float v0, v0

    .line 1124
    aput v0, v19, v16

    .line 1125
    .line 1126
    :goto_14
    aget v0, v8, v17

    .line 1127
    .line 1128
    aget v6, v19, v17

    .line 1129
    .line 1130
    invoke-static {v5, v2}, Lqxa;->W(Lqyi;Lqyh;)F

    .line 1131
    .line 1132
    .line 1133
    move-result v7

    .line 1134
    mul-float/2addr v6, v7

    .line 1135
    sub-float/2addr v0, v6

    .line 1136
    aput v0, v26, v17

    .line 1137
    .line 1138
    aget v0, v8, v16

    .line 1139
    .line 1140
    aget v6, v19, v16

    .line 1141
    .line 1142
    iget v13, v4, Lqyh;->b:F

    .line 1143
    .line 1144
    mul-float/2addr v6, v13

    .line 1145
    sub-float/2addr v0, v6

    .line 1146
    aput v0, v26, v16

    .line 1147
    .line 1148
    iget-object v6, v5, Lqyi;->C:Lqyf;

    .line 1149
    .line 1150
    aget v7, v26, v17

    .line 1151
    .line 1152
    iget v0, v15, Landroid/graphics/Rect;->left:I

    .line 1153
    .line 1154
    int-to-float v8, v0

    .line 1155
    iget v0, v15, Landroid/graphics/Rect;->right:I

    .line 1156
    .line 1157
    int-to-float v9, v0

    .line 1158
    aget v10, v19, v17

    .line 1159
    .line 1160
    aget v11, v20, v17

    .line 1161
    .line 1162
    invoke-static {v5, v2}, Lqxa;->W(Lqyi;Lqyh;)F

    .line 1163
    .line 1164
    .line 1165
    move-result v12

    .line 1166
    invoke-static/range {v6 .. v12}, Lqxa;->V(Lqyf;FFFFFF)F

    .line 1167
    .line 1168
    .line 1169
    move-result v0

    .line 1170
    aput v0, v26, v17

    .line 1171
    .line 1172
    iget-object v7, v5, Lqyi;->D:Lqyf;

    .line 1173
    .line 1174
    const/16 v16, 0x1

    .line 1175
    .line 1176
    aget v8, v26, v16

    .line 1177
    .line 1178
    iget v0, v15, Landroid/graphics/Rect;->top:I

    .line 1179
    .line 1180
    int-to-float v9, v0

    .line 1181
    iget v0, v15, Landroid/graphics/Rect;->bottom:I

    .line 1182
    .line 1183
    int-to-float v10, v0

    .line 1184
    aget v11, v19, v16

    .line 1185
    .line 1186
    aget v12, v20, v16

    .line 1187
    .line 1188
    invoke-static/range {v7 .. v13}, Lqxa;->V(Lqyf;FFFFFF)F

    .line 1189
    .line 1190
    .line 1191
    move-result v0

    .line 1192
    aput v0, v26, v16

    .line 1193
    .line 1194
    invoke-virtual {v5}, Lqyi;->x()Z

    .line 1195
    .line 1196
    .line 1197
    move-result v0

    .line 1198
    if-eqz v0, :cond_21

    .line 1199
    .line 1200
    invoke-virtual/range {v25 .. v25}, Landroid/view/View;->getPivotX()F

    .line 1201
    .line 1202
    .line 1203
    move-result v0

    .line 1204
    goto :goto_15

    .line 1205
    :cond_21
    invoke-static {v5, v2}, Lqxa;->W(Lqyi;Lqyh;)F

    .line 1206
    .line 1207
    .line 1208
    move-result v0

    .line 1209
    const/16 v17, 0x0

    .line 1210
    .line 1211
    aget v6, v19, v17

    .line 1212
    .line 1213
    mul-float/2addr v0, v6

    .line 1214
    :goto_15
    iget v2, v2, Lqyh;->a:I

    .line 1215
    .line 1216
    int-to-float v2, v2

    .line 1217
    sub-float/2addr v0, v2

    .line 1218
    invoke-virtual {v5}, Lqyi;->y()Z

    .line 1219
    .line 1220
    .line 1221
    move-result v2

    .line 1222
    if-eqz v2, :cond_22

    .line 1223
    .line 1224
    invoke-virtual/range {v25 .. v25}, Landroid/view/View;->getPivotY()F

    .line 1225
    .line 1226
    .line 1227
    move-result v2

    .line 1228
    const/16 v16, 0x1

    .line 1229
    .line 1230
    goto :goto_16

    .line 1231
    :cond_22
    const/16 v16, 0x1

    .line 1232
    .line 1233
    aget v2, v19, v16

    .line 1234
    .line 1235
    mul-float/2addr v13, v2

    .line 1236
    iget v2, v4, Lqyh;->a:I

    .line 1237
    .line 1238
    int-to-float v2, v2

    .line 1239
    sub-float v2, v13, v2

    .line 1240
    .line 1241
    :goto_16
    const/4 v9, 0x2

    .line 1242
    new-array v4, v9, [F

    .line 1243
    .line 1244
    const/16 v17, 0x0

    .line 1245
    .line 1246
    aput v0, v4, v17

    .line 1247
    .line 1248
    aput v2, v4, v16

    .line 1249
    .line 1250
    invoke-virtual/range {v25 .. v25}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 1251
    .line 1252
    .line 1253
    move-result-object v0

    .line 1254
    if-eqz v0, :cond_24

    .line 1255
    .line 1256
    instance-of v2, v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 1257
    .line 1258
    if-eqz v2, :cond_24

    .line 1259
    .line 1260
    check-cast v0, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 1261
    .line 1262
    invoke-virtual {v5}, Lqyi;->x()Z

    .line 1263
    .line 1264
    .line 1265
    move-result v2

    .line 1266
    if-nez v2, :cond_23

    .line 1267
    .line 1268
    aget v2, v26, v17

    .line 1269
    .line 1270
    iget v6, v0, Landroid/view/ViewGroup$MarginLayoutParams;->leftMargin:I

    .line 1271
    .line 1272
    int-to-float v6, v6

    .line 1273
    sub-float/2addr v2, v6

    .line 1274
    aput v2, v26, v17

    .line 1275
    .line 1276
    :cond_23
    invoke-virtual {v5}, Lqyi;->y()Z

    .line 1277
    .line 1278
    .line 1279
    move-result v2

    .line 1280
    if-nez v2, :cond_24

    .line 1281
    .line 1282
    const/16 v16, 0x1

    .line 1283
    .line 1284
    aget v2, v26, v16

    .line 1285
    .line 1286
    iget v0, v0, Landroid/view/ViewGroup$MarginLayoutParams;->topMargin:I

    .line 1287
    .line 1288
    int-to-float v0, v0

    .line 1289
    sub-float/2addr v2, v0

    .line 1290
    aput v2, v26, v16

    .line 1291
    .line 1292
    goto :goto_17

    .line 1293
    :cond_24
    const/16 v16, 0x1

    .line 1294
    .line 1295
    :goto_17
    iget-object v0, v5, Lqyi;->x:Lqxe;

    .line 1296
    .line 1297
    const/16 v17, 0x0

    .line 1298
    .line 1299
    if-eqz v0, :cond_29

    .line 1300
    .line 1301
    aget v0, v19, v17

    .line 1302
    .line 1303
    float-to-int v0, v0

    .line 1304
    aget v2, v19, v16

    .line 1305
    .line 1306
    float-to-int v2, v2

    .line 1307
    aget v5, v20, v17

    .line 1308
    .line 1309
    aget v6, v20, v16

    .line 1310
    .line 1311
    aget v7, v26, v17

    .line 1312
    .line 1313
    aget v8, v4, v17

    .line 1314
    .line 1315
    add-float/2addr v7, v8

    .line 1316
    mul-float/2addr v8, v5

    .line 1317
    int-to-float v0, v0

    .line 1318
    mul-float/2addr v0, v5

    .line 1319
    aget v5, v26, v16

    .line 1320
    .line 1321
    aget v9, v4, v16

    .line 1322
    .line 1323
    add-float/2addr v5, v9

    .line 1324
    mul-float/2addr v9, v6

    .line 1325
    int-to-float v2, v2

    .line 1326
    mul-float/2addr v2, v6

    .line 1327
    sub-float/2addr v5, v9

    .line 1328
    add-float/2addr v2, v5

    .line 1329
    sub-float/2addr v7, v8

    .line 1330
    add-float/2addr v0, v7

    .line 1331
    new-instance v6, Landroid/graphics/Rect;

    .line 1332
    .line 1333
    float-to-int v7, v7

    .line 1334
    float-to-int v5, v5

    .line 1335
    float-to-int v0, v0

    .line 1336
    float-to-int v2, v2

    .line 1337
    invoke-direct {v6, v7, v5, v0, v2}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 1338
    .line 1339
    .line 1340
    iget-object v0, v1, Lqxa;->c:Lbar;

    .line 1341
    .line 1342
    invoke-virtual {v0}, Lbar;->isEmpty()Z

    .line 1343
    .line 1344
    .line 1345
    move-result v2

    .line 1346
    if-eqz v2, :cond_25

    .line 1347
    .line 1348
    sget-object v0, Lxed;->a:Lwyx;

    .line 1349
    .line 1350
    goto :goto_18

    .line 1351
    :cond_25
    new-instance v2, Lnic;

    .line 1352
    .line 1353
    invoke-direct {v2, v0}, Lnic;-><init>(Lbar;)V

    .line 1354
    .line 1355
    .line 1356
    invoke-static {v2}, Lj$/lang/Iterable$-EL;->spliterator(Ljava/lang/Iterable;)Lj$/util/Spliterator;

    .line 1357
    .line 1358
    .line 1359
    move-result-object v0

    .line 1360
    const/4 v2, 0x0

    .line 1361
    invoke-static {v0, v2}, Lj$/util/stream/StreamSupport;->stream(Lj$/util/Spliterator;Z)Lj$/util/stream/Stream;

    .line 1362
    .line 1363
    .line 1364
    move-result-object v0

    .line 1365
    new-instance v2, Lpwx;

    .line 1366
    .line 1367
    const/4 v5, 0x5

    .line 1368
    invoke-direct {v2, v5}, Lpwx;-><init>(I)V

    .line 1369
    .line 1370
    .line 1371
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 1372
    .line 1373
    .line 1374
    move-result-object v0

    .line 1375
    new-instance v2, Lovl;

    .line 1376
    .line 1377
    const/16 v5, 0xc

    .line 1378
    .line 1379
    invoke-direct {v2, v5}, Lovl;-><init>(I)V

    .line 1380
    .line 1381
    .line 1382
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 1383
    .line 1384
    .line 1385
    move-result-object v0

    .line 1386
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 1387
    .line 1388
    invoke-interface {v0, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 1389
    .line 1390
    .line 1391
    move-result-object v0

    .line 1392
    check-cast v0, Lwyx;

    .line 1393
    .line 1394
    :goto_18
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 1395
    .line 1396
    .line 1397
    move-result-object v2

    .line 1398
    new-instance v5, Lndx;

    .line 1399
    .line 1400
    const/16 v7, 0x12

    .line 1401
    .line 1402
    invoke-direct {v5, v6, v7}, Lndx;-><init>(Ljava/lang/Object;I)V

    .line 1403
    .line 1404
    .line 1405
    invoke-interface {v2, v5}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 1406
    .line 1407
    .line 1408
    move-result v2

    .line 1409
    if-eqz v2, :cond_28

    .line 1410
    .line 1411
    const/4 v9, 0x2

    .line 1412
    new-array v2, v9, [F

    .line 1413
    .line 1414
    new-instance v5, Lica;

    .line 1415
    .line 1416
    const/16 v7, 0xd

    .line 1417
    .line 1418
    invoke-direct {v5, v7}, Lica;-><init>(I)V

    .line 1419
    .line 1420
    .line 1421
    invoke-static {v5, v0}, Lwyx;->D(Ljava/util/Comparator;Ljava/lang/Iterable;)Lwyx;

    .line 1422
    .line 1423
    .line 1424
    move-result-object v0

    .line 1425
    move-object v5, v0

    .line 1426
    check-cast v5, Lxed;

    .line 1427
    .line 1428
    iget v5, v5, Lxed;->d:I

    .line 1429
    .line 1430
    const/4 v11, 0x0

    .line 1431
    :goto_19
    if-ge v11, v5, :cond_26

    .line 1432
    .line 1433
    invoke-interface {v0, v11}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 1434
    .line 1435
    .line 1436
    move-result-object v7

    .line 1437
    check-cast v7, Landroid/graphics/Rect;

    .line 1438
    .line 1439
    invoke-static {v7, v6}, Landroid/graphics/Rect;->intersects(Landroid/graphics/Rect;Landroid/graphics/Rect;)Z

    .line 1440
    .line 1441
    .line 1442
    move-result v8

    .line 1443
    if-eqz v8, :cond_26

    .line 1444
    .line 1445
    iget v8, v6, Landroid/graphics/Rect;->bottom:I

    .line 1446
    .line 1447
    iget v7, v7, Landroid/graphics/Rect;->top:I

    .line 1448
    .line 1449
    sub-int/2addr v8, v7

    .line 1450
    neg-int v7, v8

    .line 1451
    const/4 v10, 0x0

    .line 1452
    invoke-virtual {v6, v10, v7}, Landroid/graphics/Rect;->offset(II)V

    .line 1453
    .line 1454
    .line 1455
    const/16 v16, 0x1

    .line 1456
    .line 1457
    aget v7, v2, v16

    .line 1458
    .line 1459
    int-to-float v8, v8

    .line 1460
    sub-float/2addr v7, v8

    .line 1461
    aput v7, v2, v16

    .line 1462
    .line 1463
    add-int/lit8 v11, v11, 0x1

    .line 1464
    .line 1465
    goto :goto_19

    .line 1466
    :cond_26
    const/16 v16, 0x1

    .line 1467
    .line 1468
    iget v0, v6, Landroid/graphics/Rect;->top:I

    .line 1469
    .line 1470
    if-gez v0, :cond_27

    .line 1471
    .line 1472
    aput v18, v2, v16

    .line 1473
    .line 1474
    :cond_27
    const/16 v17, 0x0

    .line 1475
    .line 1476
    aget v0, v26, v17

    .line 1477
    .line 1478
    aget v5, v2, v17

    .line 1479
    .line 1480
    add-float/2addr v0, v5

    .line 1481
    aput v0, v26, v17

    .line 1482
    .line 1483
    aget v0, v26, v16

    .line 1484
    .line 1485
    aget v2, v2, v16

    .line 1486
    .line 1487
    add-float/2addr v0, v2

    .line 1488
    aput v0, v26, v16

    .line 1489
    .line 1490
    goto :goto_1a

    .line 1491
    :cond_28
    const/16 v16, 0x1

    .line 1492
    .line 1493
    const/16 v17, 0x0

    .line 1494
    .line 1495
    :cond_29
    :goto_1a
    aget v0, v4, v17

    .line 1496
    .line 1497
    invoke-virtual {v3, v0}, Landroid/view/View;->setPivotX(F)V

    .line 1498
    .line 1499
    .line 1500
    aget v0, v4, v16

    .line 1501
    .line 1502
    invoke-virtual {v3, v0}, Landroid/view/View;->setPivotY(F)V

    .line 1503
    .line 1504
    .line 1505
    invoke-virtual/range {v27 .. v27}, Lqyi;->t()F

    .line 1506
    .line 1507
    .line 1508
    move-result v0

    .line 1509
    const/high16 v2, 0x3f800000    # 1.0f

    .line 1510
    .line 1511
    cmpl-float v0, v0, v2

    .line 1512
    .line 1513
    if-nez v0, :cond_2a

    .line 1514
    .line 1515
    invoke-virtual/range {v27 .. v27}, Lqyi;->a()F

    .line 1516
    .line 1517
    .line 1518
    move-result v0

    .line 1519
    cmpl-float v0, v0, v2

    .line 1520
    .line 1521
    if-nez v0, :cond_2a

    .line 1522
    .line 1523
    move-object/from16 v0, v27

    .line 1524
    .line 1525
    iget-object v2, v0, Lqyi;->e:Lqyh;

    .line 1526
    .line 1527
    iget v2, v2, Lqyh;->b:F

    .line 1528
    .line 1529
    invoke-virtual {v0}, Lqyi;->r()F

    .line 1530
    .line 1531
    .line 1532
    move-result v4

    .line 1533
    cmpl-float v2, v2, v4

    .line 1534
    .line 1535
    if-nez v2, :cond_2b

    .line 1536
    .line 1537
    iget-object v2, v0, Lqyi;->f:Lqyh;

    .line 1538
    .line 1539
    iget v2, v2, Lqyh;->b:F

    .line 1540
    .line 1541
    invoke-virtual {v0}, Lqyi;->s()F

    .line 1542
    .line 1543
    .line 1544
    move-result v4

    .line 1545
    cmpl-float v2, v2, v4

    .line 1546
    .line 1547
    if-nez v2, :cond_2b

    .line 1548
    .line 1549
    invoke-virtual/range {v24 .. v24}, Landroid/view/View;->getOutlineProvider()Landroid/view/ViewOutlineProvider;

    .line 1550
    .line 1551
    .line 1552
    move-result-object v2

    .line 1553
    invoke-virtual {v3, v2}, Landroid/view/View;->setOutlineProvider(Landroid/view/ViewOutlineProvider;)V

    .line 1554
    .line 1555
    .line 1556
    invoke-virtual/range {v24 .. v24}, Landroid/view/View;->getClipToOutline()Z

    .line 1557
    .line 1558
    .line 1559
    move-result v2

    .line 1560
    invoke-virtual {v3, v2}, Landroid/view/View;->setClipToOutline(Z)V

    .line 1561
    .line 1562
    .line 1563
    goto :goto_1b

    .line 1564
    :cond_2a
    move-object/from16 v0, v27

    .line 1565
    .line 1566
    :cond_2b
    :goto_1b
    move/from16 v2, p3

    .line 1567
    .line 1568
    move-object/from16 v13, v26

    .line 1569
    .line 1570
    invoke-virtual {v1, v3, v13, v0, v2}, Lqxa;->S(Landroid/view/View;[FLqyi;Z)V

    .line 1571
    .line 1572
    .line 1573
    if-eqz p2, :cond_2c

    .line 1574
    .line 1575
    iget-object v0, v0, Lqyi;->p:Lqxc;

    .line 1576
    .line 1577
    if-eqz v0, :cond_2c

    .line 1578
    .line 1579
    invoke-interface {v0, v3}, Lqxc;->g(Landroid/view/View;)V

    .line 1580
    .line 1581
    .line 1582
    :cond_2c
    return-void

    .line 1583
    :catchall_0
    move-exception v0

    .line 1584
    iget-object v1, v1, Lqxa;->o:Lqwx;

    .line 1585
    .line 1586
    invoke-virtual {v1}, Lqwx;->e()V

    .line 1587
    .line 1588
    .line 1589
    throw v0
.end method

.method protected abstract K(Landroid/view/View;)V
.end method

.method public final M(Landroid/view/View;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lqxa;->b:Lbar;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lwex;

    .line 8
    .line 9
    if-eqz v1, :cond_2

    .line 10
    .line 11
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    iget-object v0, v1, Lwex;->c:Ljava/lang/Object;

    .line 15
    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    iget-object v2, v1, Lwex;->d:Ljava/lang/Object;

    .line 19
    .line 20
    if-eqz v2, :cond_0

    .line 21
    .line 22
    check-cast v2, Landroid/view/ViewTreeObserver;

    .line 23
    .line 24
    invoke-virtual {v2}, Landroid/view/ViewTreeObserver;->isAlive()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v3, :cond_0

    .line 29
    .line 30
    invoke-virtual {v2, v0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget-object v2, v1, Lwex;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v2, Lqyi;

    .line 37
    .line 38
    iget-object v2, v2, Lqyi;->c:Landroid/view/View;

    .line 39
    .line 40
    invoke-virtual {v2}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    invoke-virtual {v2, v0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 45
    .line 46
    .line 47
    iget-object p0, p0, Lqxa;->e:Landroid/view/View;

    .line 48
    .line 49
    if-eqz p0, :cond_1

    .line 50
    .line 51
    invoke-virtual {p0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    invoke-virtual {p0, v0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 56
    .line 57
    .line 58
    :cond_1
    :goto_0
    const/4 p0, 0x0

    .line 59
    iput-object p0, v1, Lwex;->d:Ljava/lang/Object;

    .line 60
    .line 61
    invoke-virtual {p1}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-virtual {p0, v0}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 66
    .line 67
    .line 68
    :cond_2
    return-void
.end method

.method protected N()V
    .locals 0

    .line 1
    return-void
.end method

.method protected abstract O()Z
.end method

.method protected P()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method protected Q(Landroid/view/View;Landroid/view/View;Lqyi;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lqxa;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getWindowToken()Landroid/os/IBinder;

    .line 6
    .line 7
    .line 8
    move-result-object p0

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

.method protected abstract S(Landroid/view/View;[FLqyi;Z)V
.end method

.method public final T(Lwex;Landroid/graphics/Rect;Z)V
    .locals 2

    .line 1
    iget-object v0, p1, Lwex;->a:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lqyi;

    .line 4
    .line 5
    iget-object v1, v0, Lqyi;->c:Landroid/view/View;

    .line 6
    .line 7
    invoke-direct {p0, v1}, Lqxa;->Y(Landroid/view/View;)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-static {v1, p2}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 12
    .line 13
    .line 14
    iget-object v0, v0, Lqyi;->b:Landroid/view/View;

    .line 15
    .line 16
    iget-object v1, p0, Lqxa;->c:Lbar;

    .line 17
    .line 18
    invoke-virtual {v1, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lqwy;

    .line 23
    .line 24
    if-nez p3, :cond_0

    .line 25
    .line 26
    iget-object p3, p1, Lwex;->b:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {p2, p3}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result p3

    .line 32
    if-nez p3, :cond_1

    .line 33
    .line 34
    :cond_0
    invoke-virtual {p0, p1, p2, v0}, Lqxa;->U(Lwex;Landroid/graphics/Rect;Lqwy;)V

    .line 35
    .line 36
    .line 37
    :cond_1
    return-void
.end method

.method public final U(Lwex;Landroid/graphics/Rect;Lqwy;)V
    .locals 0

    .line 1
    iget-object p1, p1, Lwex;->b:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast p1, Landroid/graphics/Rect;

    .line 4
    .line 5
    invoke-virtual {p1, p2}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 6
    .line 7
    .line 8
    if-eqz p3, :cond_0

    .line 9
    .line 10
    const/4 p1, 0x1

    .line 11
    const/4 p2, 0x0

    .line 12
    invoke-virtual {p0, p3, p1, p2}, Lqxa;->J(Lqwy;ZZ)V

    .line 13
    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public synthetic a()Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b()Landroid/view/View;
    .locals 0

    .line 1
    iget-object p0, p0, Lqxa;->f:Landroid/view/View;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(I)Landroid/view/View;
    .locals 1

    .line 1
    iget-object v0, p0, Lqxa;->d:Lqxp;

    .line 2
    .line 3
    invoke-interface {v0}, Lqxp;->T()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p0, v0, p1}, Lqxa;->d(Landroid/content/Context;I)Landroid/view/View;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method public final d(Landroid/content/Context;I)Landroid/view/View;
    .locals 1

    .line 1
    invoke-static {p1}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Landroid/widget/FrameLayout;

    .line 6
    .line 7
    invoke-direct {v0, p1}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    const/4 p1, 0x0

    .line 11
    invoke-virtual {p0, p2, v0, p1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-virtual {p0, p1}, Landroid/view/View;->setEnabled(Z)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, p1}, Landroid/view/View;->setClickable(Z)V

    .line 19
    .line 20
    .line 21
    return-object p0
.end method

.method public final e(Landroid/view/View;)Lqyi;
    .locals 0

    .line 1
    iget-object p0, p0, Lqxa;->c:Lbar;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lqwy;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lqwy;->a:Lqyi;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final f(Lqxc;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lqxa;->i:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->contains(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method public g()V
    .locals 9

    .line 1
    iget-object v0, p0, Lqxa;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/view/ViewTreeObserver;->isAlive()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object v1, p0, Lqxa;->q:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->removeOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    const/4 v0, 0x1

    .line 23
    iput-boolean v0, p0, Lqxa;->l:Z

    .line 24
    .line 25
    const/4 v1, 0x0

    .line 26
    const/4 v2, 0x0

    .line 27
    :try_start_0
    new-instance v3, Lbar;

    .line 28
    .line 29
    invoke-direct {v3, v2}, Lbar;-><init>(I)V

    .line 30
    .line 31
    .line 32
    iget-object v4, p0, Lqxa;->g:Lbar;

    .line 33
    .line 34
    invoke-virtual {v3, v4}, Lbar;->i(Lbar;)V

    .line 35
    .line 36
    .line 37
    iget v5, v3, Lbar;->d:I

    .line 38
    .line 39
    move v6, v2

    .line 40
    :goto_0
    if-ge v6, v5, :cond_1

    .line 41
    .line 42
    invoke-virtual {v3, v6}, Lbar;->d(I)Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v7

    .line 46
    check-cast v7, Landroid/view/View;

    .line 47
    .line 48
    invoke-virtual {v3, v6}, Lbar;->g(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v8

    .line 52
    check-cast v8, Laatf;

    .line 53
    .line 54
    invoke-direct {p0, v7, v8, v0}, Lqxa;->ah(Landroid/view/View;Laatf;Z)V

    .line 55
    .line 56
    .line 57
    add-int/lit8 v6, v6, 0x1

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    invoke-virtual {v4}, Lbar;->clear()V

    .line 61
    .line 62
    .line 63
    iget-object v0, p0, Lqxa;->h:Lbar;

    .line 64
    .line 65
    invoke-virtual {v0}, Lbar;->clear()V

    .line 66
    .line 67
    .line 68
    iget-object v0, p0, Lqxa;->c:Lbar;

    .line 69
    .line 70
    iget v3, v0, Lbar;->d:I

    .line 71
    .line 72
    move v4, v2

    .line 73
    :goto_1
    if-ge v4, v3, :cond_3

    .line 74
    .line 75
    invoke-virtual {v0, v4}, Lbar;->g(I)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v5

    .line 79
    check-cast v5, Lqwy;

    .line 80
    .line 81
    iget-object v6, v5, Lqwy;->a:Lqyi;

    .line 82
    .line 83
    iget-object v7, v6, Lqyi;->p:Lqxc;

    .line 84
    .line 85
    if-eqz v7, :cond_2

    .line 86
    .line 87
    iget-object v6, v6, Lqyi;->b:Landroid/view/View;

    .line 88
    .line 89
    invoke-interface {v7}, Lqxc;->h()V

    .line 90
    .line 91
    .line 92
    :cond_2
    sget-object v6, Lqwz;->d:Lqwz;

    .line 93
    .line 94
    invoke-virtual {v5, v6}, Lqwy;->b(Lqwz;)V

    .line 95
    .line 96
    .line 97
    sget-object v6, Lqwz;->e:Lqwz;

    .line 98
    .line 99
    invoke-virtual {v5, v6}, Lqwy;->b(Lqwz;)V

    .line 100
    .line 101
    .line 102
    sget-object v6, Lqwz;->f:Lqwz;

    .line 103
    .line 104
    invoke-virtual {v5, v6}, Lqwy;->b(Lqwz;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 105
    .line 106
    .line 107
    add-int/lit8 v4, v4, 0x1

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_3
    iget-object v3, p0, Lqxa;->b:Lbar;

    .line 111
    .line 112
    invoke-virtual {v3}, Lbar;->clear()V

    .line 113
    .line 114
    .line 115
    invoke-virtual {v0}, Lbar;->clear()V

    .line 116
    .line 117
    .line 118
    iput-boolean v2, p0, Lqxa;->l:Z

    .line 119
    .line 120
    iget-object v0, p0, Lqxa;->j:Lazq;

    .line 121
    .line 122
    new-instance v2, Lazp;

    .line 123
    .line 124
    invoke-direct {v2, v0}, Lazp;-><init>(Lazq;)V

    .line 125
    .line 126
    .line 127
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 128
    .line 129
    .line 130
    move-result v3

    .line 131
    if-eqz v3, :cond_4

    .line 132
    .line 133
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    check-cast v3, Landroid/view/View;

    .line 138
    .line 139
    iget-object v4, p0, Lqxa;->p:Landroid/view/View$OnLayoutChangeListener;

    .line 140
    .line 141
    invoke-virtual {v3, v4}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 142
    .line 143
    .line 144
    goto :goto_2

    .line 145
    :cond_4
    invoke-virtual {v0}, Lazq;->clear()V

    .line 146
    .line 147
    .line 148
    iput-object v1, p0, Lqxa;->e:Landroid/view/View;

    .line 149
    .line 150
    return-void

    .line 151
    :catchall_0
    move-exception v0

    .line 152
    iget-object v3, p0, Lqxa;->b:Lbar;

    .line 153
    .line 154
    invoke-virtual {v3}, Lbar;->clear()V

    .line 155
    .line 156
    .line 157
    iget-object v3, p0, Lqxa;->c:Lbar;

    .line 158
    .line 159
    invoke-virtual {v3}, Lbar;->clear()V

    .line 160
    .line 161
    .line 162
    iput-boolean v2, p0, Lqxa;->l:Z

    .line 163
    .line 164
    iget-object v2, p0, Lqxa;->j:Lazq;

    .line 165
    .line 166
    new-instance v3, Lazp;

    .line 167
    .line 168
    invoke-direct {v3, v2}, Lazp;-><init>(Lazq;)V

    .line 169
    .line 170
    .line 171
    :goto_3
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 172
    .line 173
    .line 174
    move-result v4

    .line 175
    if-eqz v4, :cond_5

    .line 176
    .line 177
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v4

    .line 181
    check-cast v4, Landroid/view/View;

    .line 182
    .line 183
    iget-object v5, p0, Lqxa;->p:Landroid/view/View$OnLayoutChangeListener;

    .line 184
    .line 185
    invoke-virtual {v4, v5}, Landroid/view/View;->removeOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 186
    .line 187
    .line 188
    goto :goto_3

    .line 189
    :cond_5
    invoke-virtual {v2}, Lazq;->clear()V

    .line 190
    .line 191
    .line 192
    iput-object v1, p0, Lqxa;->e:Landroid/view/View;

    .line 193
    .line 194
    throw v0
.end method

.method public final synthetic h(Landroid/view/View;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x0

    .line 3
    invoke-interface {p0, p1, v0, v1}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final i(Landroid/view/View;Landroid/animation/Animator;Z)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lqxa;->l:Z

    .line 7
    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x1

    .line 11
    invoke-direct {p0, p1, p2, p3, v0}, Lqxa;->ac(Landroid/view/View;Landroid/animation/Animator;ZZ)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final j()V
    .locals 3

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lqxa;->I()Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_1

    .line 19
    .line 20
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    check-cast v2, Landroid/view/View;

    .line 25
    .line 26
    invoke-virtual {p0, v2}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    iget-object v2, v2, Lqyi;->z:Lqxg;

    .line 33
    .line 34
    if-eqz v2, :cond_0

    .line 35
    .line 36
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 37
    .line 38
    .line 39
    :cond_0
    goto :goto_0

    .line 40
    :cond_1
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 41
    .line 42
    .line 43
    move-result p0

    .line 44
    const/4 v1, 0x0

    .line 45
    :goto_1
    if-ge v1, p0, :cond_2

    .line 46
    .line 47
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    check-cast v2, Lqxg;

    .line 52
    .line 53
    invoke-interface {v2}, Lqxg;->c()V

    .line 54
    .line 55
    .line 56
    add-int/lit8 v1, v1, 0x1

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_2
    return-void
.end method

.method public final synthetic k(Landroid/view/View;)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    const/4 v1, 0x0

    .line 3
    invoke-interface {p0, p1, v0, v1}, Lqxf;->l(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final l(Landroid/view/View;Landroid/animation/Animator;Z)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-direct {p0, p1, p2, p3, v0}, Lqxa;->ac(Landroid/view/View;Landroid/animation/Animator;ZZ)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final m(Landroid/view/View;III)V
    .locals 2

    .line 1
    iget-object v0, p0, Lqxa;->c:Lbar;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqwy;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lqxa;->A(Landroid/view/View;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object p1, v0, Lqwy;->a:Lqyi;

    .line 18
    .line 19
    new-instance v1, Lqye;

    .line 20
    .line 21
    invoke-direct {v1, p1}, Lqye;-><init>(Lqyi;)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v1, p2}, Lqye;->w(I)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1, p3}, Lqye;->K(I)V

    .line 28
    .line 29
    .line 30
    invoke-virtual {v1, p4}, Lqye;->L(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1}, Lqye;->c()Lqyi;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-virtual {v0, p1}, Lqwy;->c(Lqyi;)V

    .line 38
    .line 39
    .line 40
    const/4 p1, 0x1

    .line 41
    const/4 p2, 0x0

    .line 42
    invoke-virtual {p0, v0, p1, p2}, Lqxa;->J(Lqwy;ZZ)V

    .line 43
    .line 44
    .line 45
    invoke-direct {p0}, Lqxa;->ad()V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    sget-object p0, Lqxa;->a:Lxhg;

    .line 50
    .line 51
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Lxhd;

    .line 56
    .line 57
    const/16 p2, 0x180

    .line 58
    .line 59
    const-string p3, "AbstractPopupViewManager.java"

    .line 60
    .line 61
    const-string p4, "com/google/android/libraries/inputmethod/popupviewmanager/AbstractPopupViewManager"

    .line 62
    .line 63
    const-string v0, "movePopupView"

    .line 64
    .line 65
    invoke-interface {p0, p4, v0, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    check-cast p0, Lxhd;

    .line 70
    .line 71
    const-string p2, "popup view %s is not shown!"

    .line 72
    .line 73
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    :goto_0
    return-void
.end method

.method public final n(Landroid/view/View;I)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqyi;->z:Lqxg;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1, p2}, Lqxg;->a(Landroid/view/View;I)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public final o(Landroid/view/View;Landroid/view/View;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqxa;->e(Landroid/view/View;)Lqyi;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqyi;->z:Lqxg;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p2}, Lqxg;->b(Landroid/view/View;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public onAnimationCancel(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onAnimationEnd(Landroid/animation/Animator;)V
    .locals 8

    .line 1
    invoke-virtual {p1, p0}, Landroid/animation/Animator;->removeListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lqxa;->h:Lbar;

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    check-cast v1, Landroid/view/View;

    .line 11
    .line 12
    const-string v2, "onAnimationEnd"

    .line 13
    .line 14
    const-string v3, "com/google/android/libraries/inputmethod/popupviewmanager/AbstractPopupViewManager"

    .line 15
    .line 16
    const-string v4, "AbstractPopupViewManager.java"

    .line 17
    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    sget-object p0, Lqxa;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const/16 p1, 0x4aa

    .line 29
    .line 30
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    check-cast p0, Lxhd;

    .line 35
    .line 36
    const-string p1, "onAnimationEnd() : Animator with no View"

    .line 37
    .line 38
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_0
    iget-object v5, p0, Lqxa;->g:Lbar;

    .line 43
    .line 44
    invoke-virtual {v5, v1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v6

    .line 48
    check-cast v6, Laatf;

    .line 49
    .line 50
    if-nez v6, :cond_1

    .line 51
    .line 52
    sget-object p0, Lqxa;->a:Lxhg;

    .line 53
    .line 54
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lxhd;

    .line 59
    .line 60
    const/16 p1, 0x4af

    .line 61
    .line 62
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Lxhd;

    .line 67
    .line 68
    const-string p1, "onAnimationEnd() : View with no AnimatorInfo"

    .line 69
    .line 70
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    goto :goto_0

    .line 74
    :cond_1
    iget-object v7, v6, Laatf;->b:Ljava/lang/Object;

    .line 75
    .line 76
    if-eq v7, p1, :cond_2

    .line 77
    .line 78
    sget-object p0, Lqxa;->a:Lxhg;

    .line 79
    .line 80
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Lxhd;

    .line 85
    .line 86
    const/16 p1, 0x4b3

    .line 87
    .line 88
    invoke-interface {p0, v3, v2, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    check-cast p0, Lxhd;

    .line 93
    .line 94
    const-string p1, "onAnimationEnd() : AnimatorInfo for the wrong Animator"

    .line 95
    .line 96
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    goto :goto_0

    .line 100
    :cond_2
    iget-object p1, v6, Laatf;->c:Ljava/lang/Object;

    .line 101
    .line 102
    if-nez p1, :cond_3

    .line 103
    .line 104
    iget p1, v6, Laatf;->a:I

    .line 105
    .line 106
    invoke-direct {p0, p1, v1}, Lqxa;->ab(ILandroid/view/View;)V

    .line 107
    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_3
    move-object v2, p1

    .line 111
    check-cast v2, Laatf;

    .line 112
    .line 113
    iget-object v3, v2, Laatf;->b:Ljava/lang/Object;

    .line 114
    .line 115
    if-eqz v3, :cond_4

    .line 116
    .line 117
    invoke-virtual {v5, v1, p1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    invoke-virtual {v0, v3, v1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    check-cast v3, Landroid/animation/Animator;

    .line 124
    .line 125
    invoke-virtual {v3}, Landroid/animation/Animator;->start()V

    .line 126
    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_4
    iget p1, v2, Laatf;->a:I

    .line 130
    .line 131
    invoke-direct {p0, p1, v1}, Lqxa;->ab(ILandroid/view/View;)V

    .line 132
    .line 133
    .line 134
    :goto_0
    return-void
.end method

.method public onAnimationRepeat(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public onAnimationStart(Landroid/animation/Animator;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic p(Lqxj;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final q(Lqxc;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lqxa;->i:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->remove(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final r(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lqxa;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eq p1, v0, :cond_2

    .line 4
    .line 5
    invoke-virtual {p0}, Lqxa;->P()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Lqxa;->g()V

    .line 12
    .line 13
    .line 14
    :cond_0
    iput-object p1, p0, Lqxa;->e:Landroid/view/View;

    .line 15
    .line 16
    if-eqz p1, :cond_1

    .line 17
    .line 18
    invoke-virtual {p1}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    if-eqz p1, :cond_1

    .line 23
    .line 24
    invoke-virtual {p1}, Landroid/view/ViewTreeObserver;->isAlive()Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_1

    .line 29
    .line 30
    iget-object v0, p0, Lqxa;->q:Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;

    .line 31
    .line 32
    invoke-virtual {p1, v0}, Landroid/view/ViewTreeObserver;->addOnGlobalLayoutListener(Landroid/view/ViewTreeObserver$OnGlobalLayoutListener;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    invoke-virtual {p0}, Lqxa;->N()V

    .line 36
    .line 37
    .line 38
    :cond_2
    return-void
.end method

.method public final s(I)V
    .locals 0

    .line 1
    iput p1, p0, Lqxa;->k:I

    .line 2
    .line 3
    return-void
.end method

.method public final t(Landroid/view/View;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lqxa;->f:Landroid/view/View;

    .line 2
    .line 3
    return-void
.end method

.method public final u(Landroid/graphics/Rect;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lqxa;->m:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Landroid/graphics/Rect;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_4

    .line 8
    .line 9
    invoke-virtual {v0, p1}, Landroid/graphics/Rect;->set(Landroid/graphics/Rect;)V

    .line 10
    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    const/4 v0, 0x0

    .line 14
    move v1, p1

    .line 15
    :goto_0
    iget-object v2, p0, Lqxa;->c:Lbar;

    .line 16
    .line 17
    iget v3, v2, Lbar;->d:I

    .line 18
    .line 19
    if-ge v1, v3, :cond_3

    .line 20
    .line 21
    invoke-virtual {v2, v1}, Lbar;->g(I)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Lqwy;

    .line 26
    .line 27
    iget-object v3, v2, Lqwy;->a:Lqyi;

    .line 28
    .line 29
    invoke-virtual {v3}, Lqyi;->w()Z

    .line 30
    .line 31
    .line 32
    move-result v3

    .line 33
    if-nez v3, :cond_0

    .line 34
    .line 35
    iget-object v3, v2, Lqwy;->a:Lqyi;

    .line 36
    .line 37
    iget-object v3, v3, Lqyi;->c:Landroid/view/View;

    .line 38
    .line 39
    iget-object v4, p0, Lqxa;->f:Landroid/view/View;

    .line 40
    .line 41
    invoke-static {v3, v4}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    if-eqz v3, :cond_2

    .line 46
    .line 47
    :cond_0
    iget-object v3, v2, Lqwy;->a:Lqyi;

    .line 48
    .line 49
    iget-object v3, v3, Lqyi;->b:Landroid/view/View;

    .line 50
    .line 51
    invoke-virtual {p0, v3}, Lqxa;->A(Landroid/view/View;)Z

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    if-eqz v3, :cond_2

    .line 56
    .line 57
    if-nez v0, :cond_1

    .line 58
    .line 59
    new-instance v0, Ljava/util/ArrayList;

    .line 60
    .line 61
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 62
    .line 63
    .line 64
    :cond_1
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    :cond_2
    add-int/lit8 v1, v1, 0x1

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_3
    if-eqz v0, :cond_4

    .line 71
    .line 72
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    move v2, p1

    .line 77
    :goto_1
    if-ge v2, v1, :cond_4

    .line 78
    .line 79
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v3

    .line 83
    check-cast v3, Lqwy;

    .line 84
    .line 85
    const/4 v4, 0x1

    .line 86
    invoke-virtual {p0, v3, v4, p1}, Lqxa;->J(Lqwy;ZZ)V

    .line 87
    .line 88
    .line 89
    add-int/lit8 v2, v2, 0x1

    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_4
    return-void
.end method

.method public final v(Lqyi;)V
    .locals 8

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Lqxa;->l:Z

    .line 7
    .line 8
    if-nez v0, :cond_6

    .line 9
    .line 10
    iget-object v0, p1, Lqyi;->b:Landroid/view/View;

    .line 11
    .line 12
    iget-object v1, p1, Lqyi;->c:Landroid/view/View;

    .line 13
    .line 14
    invoke-virtual {p0, v0, v1, p1}, Lqxa;->Q(Landroid/view/View;Landroid/view/View;Lqyi;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_6

    .line 19
    .line 20
    iget-object v1, p0, Lqxa;->e:Landroid/view/View;

    .line 21
    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-virtual {v1}, Landroid/view/View;->getFilterTouchesWhenObscured()Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    invoke-virtual {v0, v1}, Landroid/view/View;->setFilterTouchesWhenObscured(Z)V

    .line 29
    .line 30
    .line 31
    :cond_0
    invoke-virtual {p0, v0}, Lqxa;->A(Landroid/view/View;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    const/4 v2, 0x0

    .line 36
    invoke-virtual {v0, v2}, Landroid/view/View;->setVisibility(I)V

    .line 37
    .line 38
    .line 39
    invoke-direct {p0, v0}, Lqxa;->Z(Landroid/view/View;)V

    .line 40
    .line 41
    .line 42
    iget-object v3, p0, Lqxa;->c:Lbar;

    .line 43
    .line 44
    invoke-virtual {v3, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    check-cast v4, Lqwy;

    .line 49
    .line 50
    if-nez v4, :cond_1

    .line 51
    .line 52
    new-instance v4, Lqwy;

    .line 53
    .line 54
    invoke-direct {v4, p0, p1}, Lqwy;-><init>(Lqxa;Lqyi;)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {v3, v0, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move v7, v2

    .line 61
    goto :goto_0

    .line 62
    :cond_1
    iget-object v3, v4, Lqwy;->a:Lqyi;

    .line 63
    .line 64
    iget-object v5, v3, Lqyi;->H:Lqyd;

    .line 65
    .line 66
    iget-object v6, p1, Lqyi;->H:Lqyd;

    .line 67
    .line 68
    const/4 v7, 0x1

    .line 69
    if-ne v5, v6, :cond_2

    .line 70
    .line 71
    iget v3, v3, Lqyi;->d:I

    .line 72
    .line 73
    iget v5, p1, Lqyi;->d:I

    .line 74
    .line 75
    if-ne v3, v5, :cond_2

    .line 76
    .line 77
    move v7, v2

    .line 78
    :cond_2
    invoke-virtual {v4, p1}, Lqwy;->c(Lqyi;)V

    .line 79
    .line 80
    .line 81
    :goto_0
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 82
    .line 83
    .line 84
    move-result-object v3

    .line 85
    if-eqz v3, :cond_3

    .line 86
    .line 87
    iget v5, v3, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 88
    .line 89
    iput v5, v4, Lqwy;->c:I

    .line 90
    .line 91
    iget v3, v3, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 92
    .line 93
    iput v3, v4, Lqwy;->d:I

    .line 94
    .line 95
    :cond_3
    invoke-virtual {p0, v4, v1, v7}, Lqxa;->J(Lqwy;ZZ)V

    .line 96
    .line 97
    .line 98
    sget-object v3, Lqwz;->b:Lqwz;

    .line 99
    .line 100
    invoke-virtual {v4, v3}, Lqwy;->b(Lqwz;)V

    .line 101
    .line 102
    .line 103
    iget-object v3, p1, Lqyi;->o:Landroid/animation/Animator;

    .line 104
    .line 105
    if-eqz v3, :cond_4

    .line 106
    .line 107
    invoke-direct {p0, v0, v3, v2}, Lqxa;->ae(Landroid/view/View;Landroid/animation/Animator;I)V

    .line 108
    .line 109
    .line 110
    goto :goto_1

    .line 111
    :cond_4
    invoke-virtual {v4}, Lqwy;->a()V

    .line 112
    .line 113
    .line 114
    new-instance v2, Lqsb;

    .line 115
    .line 116
    const/16 v3, 0x8

    .line 117
    .line 118
    invoke-direct {v2, v4, v3}, Lqsb;-><init>(Ljava/lang/Object;I)V

    .line 119
    .line 120
    .line 121
    iput-object v2, v4, Lqwy;->e:Ljava/lang/Runnable;

    .line 122
    .line 123
    iget-object v2, v4, Lqwy;->e:Ljava/lang/Runnable;

    .line 124
    .line 125
    invoke-static {v2}, Lvmf;->e(Ljava/lang/Runnable;)V

    .line 126
    .line 127
    .line 128
    :goto_1
    invoke-direct {p0, v4}, Lqxa;->af(Lqwy;)V

    .line 129
    .line 130
    .line 131
    iget-boolean p1, p1, Lqyi;->j:Z

    .line 132
    .line 133
    if-eqz p1, :cond_5

    .line 134
    .line 135
    iget-object p1, p0, Lqxa;->j:Lazq;

    .line 136
    .line 137
    invoke-virtual {p1, v0}, Lazq;->add(Ljava/lang/Object;)Z

    .line 138
    .line 139
    .line 140
    move-result p1

    .line 141
    if-eqz p1, :cond_5

    .line 142
    .line 143
    iget-object p1, p0, Lqxa;->p:Landroid/view/View$OnLayoutChangeListener;

    .line 144
    .line 145
    invoke-virtual {v0, p1}, Landroid/view/View;->addOnLayoutChangeListener(Landroid/view/View$OnLayoutChangeListener;)V

    .line 146
    .line 147
    .line 148
    :cond_5
    if-eqz v1, :cond_6

    .line 149
    .line 150
    invoke-direct {p0}, Lqxa;->ad()V

    .line 151
    .line 152
    .line 153
    :cond_6
    return-void
.end method

.method public final synthetic w(Lqxj;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final x(Landroid/view/View;Ljava/util/function/Consumer;Z)V
    .locals 2

    .line 1
    iget-object v0, p0, Lqxa;->c:Lbar;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lqwy;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lqxa;->A(Landroid/view/View;)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    iget-object p1, v0, Lqwy;->a:Lqyi;

    .line 18
    .line 19
    new-instance v1, Lqye;

    .line 20
    .line 21
    invoke-direct {v1, p1}, Lqye;-><init>(Lqyi;)V

    .line 22
    .line 23
    .line 24
    invoke-static {p2, v1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v1}, Lqye;->c()Lqyi;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-virtual {v0, p1}, Lqwy;->c(Lqyi;)V

    .line 32
    .line 33
    .line 34
    const/4 p1, 0x1

    .line 35
    invoke-virtual {p0, v0, p1, p3}, Lqxa;->J(Lqwy;ZZ)V

    .line 36
    .line 37
    .line 38
    invoke-direct {p0, v0}, Lqxa;->af(Lqwy;)V

    .line 39
    .line 40
    .line 41
    invoke-direct {p0}, Lqxa;->ad()V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    sget-object p0, Lqxa;->a:Lxhg;

    .line 46
    .line 47
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    check-cast p0, Lxhd;

    .line 52
    .line 53
    const/16 p2, 0x18d

    .line 54
    .line 55
    const-string p3, "AbstractPopupViewManager.java"

    .line 56
    .line 57
    const-string v0, "com/google/android/libraries/inputmethod/popupviewmanager/AbstractPopupViewManager"

    .line 58
    .line 59
    const-string v1, "updatePopupView"

    .line 60
    .line 61
    invoke-interface {p0, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    check-cast p0, Lxhd;

    .line 66
    .line 67
    const-string p2, "popup view %s is not shown!"

    .line 68
    .line 69
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    :goto_0
    return-void
.end method

.method public synthetic y(Landroid/view/View;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final z()Z
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    move v1, v0

    .line 3
    :goto_0
    iget-object v2, p0, Lqxa;->c:Lbar;

    .line 4
    .line 5
    iget v3, v2, Lbar;->d:I

    .line 6
    .line 7
    if-ge v1, v3, :cond_1

    .line 8
    .line 9
    invoke-virtual {v2, v1}, Lbar;->g(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    check-cast v2, Lqwy;

    .line 14
    .line 15
    iget-object v2, v2, Lqwy;->b:Lqwz;

    .line 16
    .line 17
    sget-object v3, Lqwz;->c:Lqwz;

    .line 18
    .line 19
    if-eq v2, v3, :cond_0

    .line 20
    .line 21
    sget-object v3, Lqwz;->b:Lqwz;

    .line 22
    .line 23
    if-eq v2, v3, :cond_0

    .line 24
    .line 25
    add-int/lit8 v1, v1, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const/4 v0, 0x1

    .line 29
    :cond_1
    return v0
.end method
