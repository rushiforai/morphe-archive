.class public final Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;
.super Lmzt;
.source "PG"

# interfaces
.implements Lmus;
.implements Ltpe;


# static fields
.field private static final i:Landroid/util/Property;


# instance fields
.field public e:Landroid/animation/Animator;

.field public f:Landroid/animation/Animator;

.field public g:I

.field public h:Lacjv;

.field private j:I

.field private final k:Lmzq;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lnbb;

    .line 2
    .line 3
    const-class v1, Ljava/lang/Integer;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lnbb;-><init>(Ljava/lang/Class;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->i:Landroid/util/Property;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    const/4 v0, 0x0

    .line 53
    invoke-direct {p0, p1, p2, v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, p1, p2, p3, v0}, Lmzt;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;IZ)V

    .line 3
    .line 4
    .line 5
    const/4 p3, -0x1

    .line 6
    iput p3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 7
    .line 8
    :try_start_0
    sget-object p3, Lnbi;->d:[I

    .line 9
    .line 10
    invoke-virtual {p1, p2, p3, v0, v0}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[III)Landroid/content/res/TypedArray;

    .line 11
    .line 12
    .line 13
    move-result-object p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 14
    const/4 v1, 0x2

    .line 15
    :try_start_1
    invoke-virtual {p3, v0, v1}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    iput v1, p0, Lmzt;->b:I
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 20
    .line 21
    if-eqz p3, :cond_0

    .line 22
    .line 23
    invoke-virtual {p3}, Landroid/content/res/TypedArray;->recycle()V

    .line 24
    .line 25
    .line 26
    :cond_0
    new-instance p3, Lmzq;

    .line 27
    .line 28
    sget-object v1, Lmvg;->b:Lmvg;

    .line 29
    .line 30
    invoke-direct {p3, p1, v1, p2, v0}, Lmzq;-><init>(Landroid/content/Context;Lmvg;Landroid/util/AttributeSet;Z)V

    .line 31
    .line 32
    .line 33
    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 34
    .line 35
    const/4 p0, 0x1

    .line 36
    invoke-virtual {p3, p0}, Lmzq;->h(Z)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {p3, p0}, Lmzq;->i(Z)V

    .line 40
    .line 41
    .line 42
    return-void

    .line 43
    :catchall_0
    move-exception p0

    .line 44
    goto :goto_0

    .line 45
    :catchall_1
    move-exception p0

    .line 46
    const/4 p3, 0x0

    .line 47
    :goto_0
    if-eqz p3, :cond_1

    .line 48
    .line 49
    invoke-virtual {p3}, Landroid/content/res/TypedArray;->recycle()V

    .line 50
    .line 51
    .line 52
    :cond_1
    throw p0
.end method

.method private final C()V
    .locals 8

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->h:Lacjv;

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    new-instance v1, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getChildCount()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    const/4 v3, 0x0

    .line 15
    :goto_0
    if-ge v3, v2, :cond_2

    .line 16
    .line 17
    invoke-virtual {p0, v3}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getChildAt(I)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object v4

    .line 21
    iget-object v5, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->a:Lazo;

    .line 22
    .line 23
    invoke-virtual {v5}, Lazo;->values()Ljava/util/Collection;

    .line 24
    .line 25
    .line 26
    move-result-object v5

    .line 27
    invoke-interface {v5}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 28
    .line 29
    .line 30
    move-result-object v5

    .line 31
    :goto_1
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 32
    .line 33
    .line 34
    move-result v6

    .line 35
    if-eqz v6, :cond_1

    .line 36
    .line 37
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v6

    .line 41
    check-cast v6, Lmzu;

    .line 42
    .line 43
    iget-object v7, v6, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 44
    .line 45
    invoke-virtual {v7, v4}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 46
    .line 47
    .line 48
    move-result v7

    .line 49
    if-eqz v7, :cond_0

    .line 50
    .line 51
    iget-object v4, v6, Lmzu;->a:Lmvd;

    .line 52
    .line 53
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    goto :goto_2

    .line 57
    :cond_0
    goto :goto_1

    .line 58
    :cond_1
    :goto_2
    add-int/lit8 v3, v3, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    iget-object p0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;

    .line 64
    .line 65
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelV2;->a:Ljava/util/List;

    .line 66
    .line 67
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 68
    .line 69
    .line 70
    invoke-interface {p0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 71
    .line 72
    .line 73
    :cond_3
    return-void
.end method

.method private final D()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->F()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->E()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method private final E()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->f:Landroid/animation/Animator;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->f:Landroid/animation/Animator;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private final F()V
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->e:Landroid/animation/Animator;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/animation/Animator;->cancel()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->e:Landroid/animation/Animator;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private static k(IIII)I
    .locals 0

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    if-lt p3, p1, :cond_0

    .line 4
    .line 5
    mul-int/2addr p3, p2

    .line 6
    sub-int p2, p0, p3

    .line 7
    .line 8
    :cond_0
    return p2
.end method

.method private final l(Z)I
    .locals 3

    .line 1
    iget v0, p0, Lmzt;->c:I

    .line 2
    .line 3
    iget v1, p0, Lmzt;->b:I

    .line 4
    .line 5
    mul-int v2, v1, v0

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getWidth()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    sub-int/2addr p0, v2

    .line 12
    div-int/lit8 p0, p0, 0x2

    .line 13
    .line 14
    if-eqz p1, :cond_0

    .line 15
    .line 16
    add-int/lit8 v1, v1, -0x1

    .line 17
    .line 18
    mul-int/2addr v1, v0

    .line 19
    add-int/2addr p0, v1

    .line 20
    :cond_0
    return p0
.end method

.method private static m(Landroid/view/View;I)Landroid/animation/Animator;
    .locals 3

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getScrollY()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ne v0, p1, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    sget-object v1, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->i:Landroid/util/Property;

    .line 10
    .line 11
    filled-new-array {v0, p1}, [I

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-static {p0, v1, v2}, Landroid/animation/ObjectAnimator;->ofInt(Ljava/lang/Object;Landroid/util/Property;[I)Landroid/animation/ObjectAnimator;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    sub-int/2addr p1, v0

    .line 20
    invoke-static {p1}, Ljava/lang/Math;->abs(I)I

    .line 21
    .line 22
    .line 23
    move-result p1

    .line 24
    int-to-long v0, p1

    .line 25
    const/4 p1, 0x2

    .line 26
    shl-long/2addr v0, p1

    .line 27
    invoke-virtual {p0, v0, v1}, Landroid/animation/Animator;->setDuration(J)Landroid/animation/Animator;

    .line 28
    .line 29
    .line 30
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final A(I)V
    .locals 1

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iput p1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->requestLayout()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final B(Lmvd;I)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-ltz p2, :cond_1

    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->c()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-ge p2, v1, :cond_1

    .line 9
    .line 10
    iget-object p1, p1, Lmvd;->b:Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->p(Ljava/lang/String;)I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-ltz v1, :cond_1

    .line 17
    .line 18
    if-eq v1, p2, :cond_1

    .line 19
    .line 20
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->a:Lazo;

    .line 21
    .line 22
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    check-cast p1, Lmzu;

    .line 27
    .line 28
    if-eqz p1, :cond_0

    .line 29
    .line 30
    iget-object p1, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->removeView(Landroid/view/View;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->addView(Landroid/view/View;I)V

    .line 36
    .line 37
    .line 38
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->C()V

    .line 39
    .line 40
    .line 41
    :cond_0
    const/4 v0, 0x1

    .line 42
    :cond_1
    return v0
.end method

.method protected final a(I)I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->g:I

    .line 2
    .line 3
    return p0
.end method

.method protected final b()I
    .locals 0

    .line 1
    iget p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 2
    .line 3
    return p0
.end method

.method public final c()I
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->a:Lazo;

    .line 2
    .line 3
    iget p0, p0, Lbar;->d:I

    .line 4
    .line 5
    return p0
.end method

.method protected final g(III)V
    .locals 5

    .line 1
    iget v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    add-int/lit8 p3, p3, 0x1

    .line 7
    .line 8
    :cond_0
    iget v0, p0, Lmzt;->b:I

    .line 9
    .line 10
    if-lez v0, :cond_1

    .line 11
    .line 12
    int-to-double v1, p3

    .line 13
    int-to-double v3, v0

    .line 14
    div-double/2addr v1, v3

    .line 15
    invoke-static {v1, v2}, Ljava/lang/Math;->ceil(D)D

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    double-to-int p3, v0

    .line 20
    goto :goto_0

    .line 21
    :cond_1
    const/4 p3, 0x0

    .line 22
    :goto_0
    iget v0, p0, Lmzt;->d:I

    .line 23
    .line 24
    mul-int/2addr p3, v0

    .line 25
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getPaddingTop()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    add-int/2addr p3, v0

    .line 30
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getPaddingBottom()I

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    add-int/2addr p3, v0

    .line 35
    invoke-static {p2, p3}, Ljava/lang/Math;->max(II)I

    .line 36
    .line 37
    .line 38
    move-result p2

    .line 39
    invoke-virtual {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->setMeasuredDimension(II)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method protected final h()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->isShown()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method protected final i()Lmzq;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic n(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final o(Lwsj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 2
    .line 3
    iput-object p1, p0, Lmzq;->b:Lwsj;

    .line 4
    .line 5
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 0

    .line 1
    invoke-super {p0}, Lmzt;->onDetachedFromWindow()V

    .line 2
    .line 3
    .line 4
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->D()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method protected final onVisibilityChanged(Landroid/view/View;I)V
    .locals 0

    .line 1
    invoke-super {p0, p1, p2}, Lmzt;->onVisibilityChanged(Landroid/view/View;I)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->isShown()Z

    .line 5
    .line 6
    .line 7
    move-result p1

    .line 8
    if-nez p1, :cond_0

    .line 9
    .line 10
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->D()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public final p(Ljava/lang/String;)I
    .locals 1

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->a:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lmzu;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object p1, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->indexOfChild(Landroid/view/View;)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, -0x1

    .line 19
    :goto_0
    return p0
.end method

.method public final q(Ljava/lang/String;)I
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->a:Lazo;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Lmzu;

    .line 8
    .line 9
    if-eqz p1, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 12
    .line 13
    iget-object v1, p1, Lmzu;->a:Lmvd;

    .line 14
    .line 15
    invoke-virtual {v0, v1}, Lmzq;->f(Lmvd;)V

    .line 16
    .line 17
    .line 18
    iget-object p1, p1, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 19
    .line 20
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->indexOfChild(Landroid/view/View;)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->removeView(Landroid/view/View;)V

    .line 25
    .line 26
    .line 27
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->C()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 v0, -0x1

    .line 32
    :goto_0
    return v0
.end method

.method public final r(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 2
    .line 3
    iput-boolean p1, p0, Lmzq;->d:Z

    .line 4
    .line 5
    return-void
.end method

.method public final s(I)Landroid/view/View;
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getChildAt(I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final t(FF)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 2
    .line 3
    mul-float/2addr p1, p2

    .line 4
    iput p1, p0, Lmzq;->c:F

    .line 5
    .line 6
    return-void
.end method

.method public final u(Ltqj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 2
    .line 3
    iput-object p1, p0, Lmzq;->a:Ltqj;

    .line 4
    .line 5
    return-void
.end method

.method public final v(II)Lmuu;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getParent()Landroid/view/ViewParent;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Landroid/view/View;

    .line 8
    .line 9
    if-eqz v1, :cond_1c

    .line 10
    .line 11
    move/from16 v3, p1

    .line 12
    .line 13
    int-to-float v3, v3

    .line 14
    invoke-static {v1}, Ltrw;->a(Landroid/view/View;)F

    .line 15
    .line 16
    .line 17
    move-result v4

    .line 18
    div-float/2addr v3, v4

    .line 19
    move/from16 v4, p2

    .line 20
    .line 21
    int-to-float v4, v4

    .line 22
    invoke-static {v1}, Ltrw;->b(Landroid/view/View;)F

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    div-float/2addr v4, v5

    .line 27
    float-to-int v3, v3

    .line 28
    if-ltz v3, :cond_1b

    .line 29
    .line 30
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getWidth()I

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    if-gt v3, v5, :cond_1b

    .line 35
    .line 36
    float-to-int v4, v4

    .line 37
    iget v5, v0, Lmzt;->d:I

    .line 38
    .line 39
    div-int/lit8 v5, v5, 0x2

    .line 40
    .line 41
    const/4 v6, 0x0

    .line 42
    if-gez v4, :cond_1

    .line 43
    .line 44
    neg-int v7, v5

    .line 45
    if-lt v4, v7, :cond_1

    .line 46
    .line 47
    instance-of v3, v1, Landroid/widget/ScrollView;

    .line 48
    .line 49
    if-eqz v3, :cond_1c

    .line 50
    .line 51
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->E()V

    .line 52
    .line 53
    .line 54
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->e:Landroid/animation/Animator;

    .line 55
    .line 56
    if-eqz v3, :cond_0

    .line 57
    .line 58
    invoke-virtual {v3}, Landroid/animation/Animator;->isRunning()Z

    .line 59
    .line 60
    .line 61
    move-result v3

    .line 62
    if-nez v3, :cond_1c

    .line 63
    .line 64
    :cond_0
    invoke-static {v1, v6}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->m(Landroid/view/View;I)Landroid/animation/Animator;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->e:Landroid/animation/Animator;

    .line 69
    .line 70
    if-eqz v1, :cond_1c

    .line 71
    .line 72
    new-instance v3, Lnbc;

    .line 73
    .line 74
    invoke-direct {v3, v0}, Lnbc;-><init>(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;)V

    .line 75
    .line 76
    .line 77
    invoke-virtual {v1, v3}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 78
    .line 79
    .line 80
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->e:Landroid/animation/Animator;

    .line 81
    .line 82
    invoke-virtual {v0}, Landroid/animation/Animator;->start()V

    .line 83
    .line 84
    .line 85
    goto/16 :goto_a

    .line 86
    .line 87
    :cond_1
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 88
    .line 89
    .line 90
    move-result v7

    .line 91
    if-le v4, v7, :cond_3

    .line 92
    .line 93
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 94
    .line 95
    .line 96
    move-result v7

    .line 97
    add-int/2addr v7, v5

    .line 98
    if-gt v4, v7, :cond_3

    .line 99
    .line 100
    instance-of v3, v1, Landroid/widget/ScrollView;

    .line 101
    .line 102
    if-eqz v3, :cond_1c

    .line 103
    .line 104
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->F()V

    .line 105
    .line 106
    .line 107
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->f:Landroid/animation/Animator;

    .line 108
    .line 109
    if-eqz v3, :cond_2

    .line 110
    .line 111
    invoke-virtual {v3}, Landroid/animation/Animator;->isRunning()Z

    .line 112
    .line 113
    .line 114
    move-result v3

    .line 115
    if-nez v3, :cond_1c

    .line 116
    .line 117
    :cond_2
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getMeasuredHeight()I

    .line 118
    .line 119
    .line 120
    move-result v3

    .line 121
    invoke-virtual {v1}, Landroid/view/View;->getMeasuredHeight()I

    .line 122
    .line 123
    .line 124
    move-result v4

    .line 125
    sub-int/2addr v3, v4

    .line 126
    invoke-static {v3, v6}, Ljava/lang/Math;->max(II)I

    .line 127
    .line 128
    .line 129
    move-result v3

    .line 130
    invoke-static {v1, v3}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->m(Landroid/view/View;I)Landroid/animation/Animator;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->f:Landroid/animation/Animator;

    .line 135
    .line 136
    if-eqz v1, :cond_1c

    .line 137
    .line 138
    new-instance v3, Lnbd;

    .line 139
    .line 140
    invoke-direct {v3, v0}, Lnbd;-><init>(Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v1, v3}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 144
    .line 145
    .line 146
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->f:Landroid/animation/Animator;

    .line 147
    .line 148
    invoke-virtual {v0}, Landroid/animation/Animator;->start()V

    .line 149
    .line 150
    .line 151
    goto/16 :goto_a

    .line 152
    .line 153
    :cond_3
    neg-int v7, v5

    .line 154
    if-lt v4, v7, :cond_1a

    .line 155
    .line 156
    invoke-virtual {v1}, Landroid/view/View;->getHeight()I

    .line 157
    .line 158
    .line 159
    move-result v7

    .line 160
    add-int/2addr v7, v5

    .line 161
    if-gt v4, v7, :cond_1a

    .line 162
    .line 163
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->D()V

    .line 164
    .line 165
    .line 166
    invoke-virtual {v1}, Landroid/view/View;->getScrollY()I

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    add-int/2addr v4, v1

    .line 171
    iget v1, v0, Lmzt;->c:I

    .line 172
    .line 173
    iget v5, v0, Lmzt;->d:I

    .line 174
    .line 175
    iget v7, v0, Lmzt;->b:I

    .line 176
    .line 177
    if-lez v5, :cond_1c

    .line 178
    .line 179
    if-lez v1, :cond_1c

    .line 180
    .line 181
    if-lez v7, :cond_1c

    .line 182
    .line 183
    iget-object v8, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->a:Lazo;

    .line 184
    .line 185
    invoke-virtual {v8}, Lazo;->values()Ljava/util/Collection;

    .line 186
    .line 187
    .line 188
    move-result-object v8

    .line 189
    invoke-interface {v8}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 190
    .line 191
    .line 192
    move-result-object v8

    .line 193
    move v9, v6

    .line 194
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 195
    .line 196
    .line 197
    move-result v10

    .line 198
    if-eqz v10, :cond_5

    .line 199
    .line 200
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 201
    .line 202
    .line 203
    move-result-object v10

    .line 204
    check-cast v10, Lmzu;

    .line 205
    .line 206
    iget-object v10, v10, Lmzu;->b:Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 207
    .line 208
    invoke-virtual {v10}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getVisibility()I

    .line 209
    .line 210
    .line 211
    move-result v10

    .line 212
    const/16 v11, 0x8

    .line 213
    .line 214
    if-eq v10, v11, :cond_4

    .line 215
    .line 216
    add-int/lit8 v9, v9, 0x1

    .line 217
    .line 218
    :cond_4
    goto :goto_0

    .line 219
    :cond_5
    iget v8, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 220
    .line 221
    if-ltz v8, :cond_6

    .line 222
    .line 223
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getChildCount()I

    .line 224
    .line 225
    .line 226
    move-result v10

    .line 227
    if-gt v8, v10, :cond_6

    .line 228
    .line 229
    add-int/lit8 v9, v9, 0x1

    .line 230
    .line 231
    :cond_6
    if-nez v9, :cond_7

    .line 232
    .line 233
    new-instance v2, Lmuu;

    .line 234
    .line 235
    new-instance v1, Landroid/graphics/Point;

    .line 236
    .line 237
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getWidth()I

    .line 238
    .line 239
    .line 240
    move-result v3

    .line 241
    div-int/lit8 v3, v3, 0x2

    .line 242
    .line 243
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getHeight()I

    .line 244
    .line 245
    .line 246
    move-result v0

    .line 247
    div-int/lit8 v0, v0, 0x2

    .line 248
    .line 249
    invoke-direct {v1, v3, v0}, Landroid/graphics/Point;-><init>(II)V

    .line 250
    .line 251
    .line 252
    invoke-direct {v2, v6, v1}, Lmuu;-><init>(ILandroid/graphics/Point;)V

    .line 253
    .line 254
    .line 255
    return-object v2

    .line 256
    :cond_7
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getPaddingTop()I

    .line 257
    .line 258
    .line 259
    move-result v8

    .line 260
    if-lt v4, v8, :cond_1c

    .line 261
    .line 262
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getLayoutDirection()I

    .line 263
    .line 264
    .line 265
    move-result v10

    .line 266
    const/4 v11, 0x1

    .line 267
    if-ne v10, v11, :cond_8

    .line 268
    .line 269
    move v12, v11

    .line 270
    goto :goto_1

    .line 271
    :cond_8
    move v12, v6

    .line 272
    :goto_1
    int-to-double v13, v9

    .line 273
    move/from16 p1, v3

    .line 274
    .line 275
    int-to-double v2, v7

    .line 276
    div-double/2addr v13, v2

    .line 277
    invoke-static {v13, v14}, Ljava/lang/Math;->ceil(D)D

    .line 278
    .line 279
    .line 280
    move-result-wide v2

    .line 281
    double-to-int v2, v2

    .line 282
    sub-int/2addr v4, v8

    .line 283
    int-to-double v3, v4

    .line 284
    int-to-double v13, v5

    .line 285
    div-double/2addr v3, v13

    .line 286
    invoke-static {v3, v4}, Ljava/lang/Math;->floor(D)D

    .line 287
    .line 288
    .line 289
    move-result-wide v3

    .line 290
    double-to-int v3, v3

    .line 291
    if-lt v3, v2, :cond_d

    .line 292
    .line 293
    iget v1, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 294
    .line 295
    if-gez v1, :cond_9

    .line 296
    .line 297
    move v3, v9

    .line 298
    goto :goto_2

    .line 299
    :cond_9
    add-int/lit8 v3, v9, -0x1

    .line 300
    .line 301
    :goto_2
    int-to-float v4, v2

    .line 302
    add-int/lit8 v5, v2, -0x1

    .line 303
    .line 304
    invoke-static {v9, v2, v7, v5}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k(IIII)I

    .line 305
    .line 306
    .line 307
    move-result v2

    .line 308
    iget v5, v0, Lmzt;->c:I

    .line 309
    .line 310
    if-lt v2, v7, :cond_a

    .line 311
    .line 312
    if-gez v1, :cond_a

    .line 313
    .line 314
    invoke-direct {v0, v12}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->l(Z)I

    .line 315
    .line 316
    .line 317
    move-result v1

    .line 318
    div-int/lit8 v5, v5, 0x2

    .line 319
    .line 320
    add-int/2addr v1, v5

    .line 321
    const/high16 v2, 0x3f000000    # 0.5f

    .line 322
    .line 323
    add-float/2addr v4, v2

    .line 324
    iget v0, v0, Lmzt;->d:I

    .line 325
    .line 326
    int-to-float v0, v0

    .line 327
    mul-float/2addr v4, v0

    .line 328
    float-to-int v0, v4

    .line 329
    goto :goto_4

    .line 330
    :cond_a
    if-ltz v1, :cond_b

    .line 331
    .line 332
    add-int/lit8 v2, v2, -0x1

    .line 333
    .line 334
    :cond_b
    invoke-direct {v0, v12}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->l(Z)I

    .line 335
    .line 336
    .line 337
    move-result v1

    .line 338
    if-eqz v12, :cond_c

    .line 339
    .line 340
    neg-int v6, v5

    .line 341
    goto :goto_3

    .line 342
    :cond_c
    move v6, v5

    .line 343
    :goto_3
    mul-int/2addr v2, v6

    .line 344
    add-int/2addr v1, v2

    .line 345
    div-int/lit8 v5, v5, 0x2

    .line 346
    .line 347
    const/high16 v2, -0x41000000    # -0.5f

    .line 348
    .line 349
    add-float/2addr v4, v2

    .line 350
    iget v0, v0, Lmzt;->d:I

    .line 351
    .line 352
    int-to-float v0, v0

    .line 353
    mul-float/2addr v4, v0

    .line 354
    float-to-int v0, v4

    .line 355
    add-int/2addr v1, v5

    .line 356
    :goto_4
    new-instance v2, Lmuu;

    .line 357
    .line 358
    new-instance v4, Landroid/graphics/Point;

    .line 359
    .line 360
    invoke-direct {v4, v1, v0}, Landroid/graphics/Point;-><init>(II)V

    .line 361
    .line 362
    .line 363
    invoke-direct {v2, v3, v4}, Lmuu;-><init>(ILandroid/graphics/Point;)V

    .line 364
    .line 365
    .line 366
    goto :goto_b

    .line 367
    :cond_d
    iget v4, v0, Lmzt;->c:I

    .line 368
    .line 369
    if-ge v3, v2, :cond_e

    .line 370
    .line 371
    invoke-static {v9, v2, v7, v3}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k(IIII)I

    .line 372
    .line 373
    .line 374
    move-result v5

    .line 375
    goto :goto_5

    .line 376
    :cond_e
    move v5, v6

    .line 377
    :goto_5
    invoke-direct {v0, v12}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->l(Z)I

    .line 378
    .line 379
    .line 380
    move-result v8

    .line 381
    move v9, v6

    .line 382
    :goto_6
    const/4 v6, -0x1

    .line 383
    move/from16 v15, p1

    .line 384
    .line 385
    if-ge v9, v5, :cond_11

    .line 386
    .line 387
    if-lt v15, v8, :cond_f

    .line 388
    .line 389
    add-int v11, v8, v4

    .line 390
    .line 391
    if-le v15, v11, :cond_12

    .line 392
    .line 393
    :cond_f
    if-eqz v12, :cond_10

    .line 394
    .line 395
    sub-int/2addr v8, v4

    .line 396
    goto :goto_7

    .line 397
    :cond_10
    add-int/2addr v8, v4

    .line 398
    :goto_7
    add-int/lit8 v9, v9, 0x1

    .line 399
    .line 400
    move/from16 p1, v15

    .line 401
    .line 402
    goto :goto_6

    .line 403
    :cond_11
    move v9, v6

    .line 404
    :cond_12
    if-ne v9, v6, :cond_18

    .line 405
    .line 406
    add-int/2addr v2, v6

    .line 407
    if-ne v3, v2, :cond_17

    .line 408
    .line 409
    if-ge v5, v7, :cond_17

    .line 410
    .line 411
    if-eqz v12, :cond_14

    .line 412
    .line 413
    add-int/2addr v8, v4

    .line 414
    if-gt v15, v8, :cond_13

    .line 415
    .line 416
    const/4 v2, 0x1

    .line 417
    goto :goto_8

    .line 418
    :cond_13
    move v5, v6

    .line 419
    const/4 v12, 0x1

    .line 420
    goto :goto_9

    .line 421
    :cond_14
    if-le v15, v8, :cond_16

    .line 422
    .line 423
    const/4 v2, 0x0

    .line 424
    :goto_8
    iget v4, v0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j:I

    .line 425
    .line 426
    if-ltz v4, :cond_15

    .line 427
    .line 428
    add-int/lit8 v5, v5, -0x1

    .line 429
    .line 430
    :cond_15
    move v12, v2

    .line 431
    goto :goto_9

    .line 432
    :cond_16
    move v5, v6

    .line 433
    const/4 v12, 0x0

    .line 434
    goto :goto_9

    .line 435
    :cond_17
    move v5, v6

    .line 436
    goto :goto_9

    .line 437
    :cond_18
    move v5, v9

    .line 438
    :goto_9
    if-eq v5, v6, :cond_1c

    .line 439
    .line 440
    invoke-direct {v0, v12}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->l(Z)I

    .line 441
    .line 442
    .line 443
    move-result v0

    .line 444
    const/4 v2, 0x1

    .line 445
    if-eq v10, v2, :cond_19

    .line 446
    .line 447
    move v6, v2

    .line 448
    :cond_19
    mul-int v4, v1, v5

    .line 449
    .line 450
    mul-int/2addr v4, v6

    .line 451
    add-int/2addr v0, v4

    .line 452
    mul-int/2addr v7, v3

    .line 453
    shr-int/2addr v1, v2

    .line 454
    int-to-double v2, v3

    .line 455
    const-wide/high16 v8, 0x3fe0000000000000L    # 0.5

    .line 456
    .line 457
    add-double/2addr v2, v8

    .line 458
    mul-double/2addr v2, v13

    .line 459
    new-instance v4, Lmuu;

    .line 460
    .line 461
    new-instance v6, Landroid/graphics/Point;

    .line 462
    .line 463
    add-int/2addr v0, v1

    .line 464
    double-to-int v1, v2

    .line 465
    invoke-direct {v6, v0, v1}, Landroid/graphics/Point;-><init>(II)V

    .line 466
    .line 467
    .line 468
    add-int/2addr v7, v5

    .line 469
    invoke-direct {v4, v7, v6}, Lmuu;-><init>(ILandroid/graphics/Point;)V

    .line 470
    .line 471
    .line 472
    move-object v2, v4

    .line 473
    goto :goto_b

    .line 474
    :cond_1a
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->D()V

    .line 475
    .line 476
    .line 477
    goto :goto_a

    .line 478
    :cond_1b
    invoke-direct {v0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->D()V

    .line 479
    .line 480
    .line 481
    :cond_1c
    :goto_a
    const/4 v2, 0x0

    .line 482
    :goto_b
    return-object v2
.end method

.method public final w(Lmvd;I)Lmvd;
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    if-ltz p2, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->c()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-gt p2, v1, :cond_0

    .line 9
    .line 10
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->k:Lmzq;

    .line 11
    .line 12
    invoke-virtual {v1, p0}, Lmzq;->e(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->a:Lazo;

    .line 17
    .line 18
    iget-object v4, p1, Lmvd;->b:Ljava/lang/String;

    .line 19
    .line 20
    new-instance v5, Lmzu;

    .line 21
    .line 22
    invoke-direct {v5, p1, v2}, Lmzu;-><init>(Lmvd;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v3, v4, v5}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getChildCount()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    invoke-static {p2, v3}, Ljava/lang/Math;->min(II)I

    .line 33
    .line 34
    .line 35
    move-result p2

    .line 36
    invoke-virtual {p0, v2, p2}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->addView(Landroid/view/View;I)V

    .line 37
    .line 38
    .line 39
    invoke-static {v1, v2, p1}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->j(Lmzq;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;)V

    .line 40
    .line 41
    .line 42
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->C()V

    .line 43
    .line 44
    .line 45
    :cond_0
    return-object v0
.end method

.method public final x()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->D()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final y(Landroid/graphics/Rect;Landroid/graphics/Point;)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/accesspoint/widget/AccessPointsPanelEditPage;->getParent()Landroid/view/ViewParent;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    instance-of v1, v0, Landroid/view/View;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast v0, Landroid/view/View;

    .line 10
    .line 11
    invoke-static {v0, p1, p2}, Ltrw;->u(Landroid/view/View;Landroid/graphics/Rect;Landroid/graphics/Point;)V

    .line 12
    .line 13
    .line 14
    iget p0, p0, Lmzt;->d:I

    .line 15
    .line 16
    div-int/lit8 p0, p0, 0x2

    .line 17
    .line 18
    if-lez p0, :cond_0

    .line 19
    .line 20
    iget p2, p1, Landroid/graphics/Rect;->top:I

    .line 21
    .line 22
    sub-int/2addr p2, p0

    .line 23
    iput p2, p1, Landroid/graphics/Rect;->top:I

    .line 24
    .line 25
    iget p2, p1, Landroid/graphics/Rect;->bottom:I

    .line 26
    .line 27
    add-int/2addr p2, p0

    .line 28
    iput p2, p1, Landroid/graphics/Rect;->bottom:I

    .line 29
    .line 30
    :cond_0
    return-void
.end method

.method public final synthetic z(F)V
    .locals 0

    .line 1
    return-void
.end method
