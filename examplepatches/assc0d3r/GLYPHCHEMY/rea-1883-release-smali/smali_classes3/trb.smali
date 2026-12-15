.class public Ltrb;
.super Landroid/widget/FrameLayout;
.source "PG"


# instance fields
.field private a:Lbwe;

.field public b:I

.field public c:I

.field public d:I

.field public e:Z

.field protected f:Z

.field public g:Lbwe;

.field public h:Lokq;

.field public i:Landroid/view/View;

.field public j:Ljava/lang/Runnable;

.field public final k:Ljava/util/ArrayDeque;

.field public l:Z

.field private final m:Landroid/view/Choreographer$FrameCallback;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 1

    .line 1
    invoke-direct {p0, p1, p2}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    .line 2
    .line 3
    .line 4
    const/4 p2, 0x0

    .line 5
    iput-boolean p2, p0, Ltrb;->f:Z

    .line 6
    .line 7
    new-instance p2, Ljava/util/ArrayDeque;

    .line 8
    .line 9
    invoke-direct {p2}, Ljava/util/ArrayDeque;-><init>()V

    .line 10
    .line 11
    .line 12
    iput-object p2, p0, Ltrb;->k:Ljava/util/ArrayDeque;

    .line 13
    .line 14
    new-instance p2, Lflv;

    .line 15
    .line 16
    const/16 v0, 0xa

    .line 17
    .line 18
    invoke-direct {p2, p0, v0}, Lflv;-><init>(Ltrb;I)V

    .line 19
    .line 20
    .line 21
    iput-object p2, p0, Ltrb;->m:Landroid/view/Choreographer$FrameCallback;

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 24
    .line 25
    .line 26
    move-result-object p2

    .line 27
    const v0, 0x7f07086f

    .line 28
    .line 29
    .line 30
    invoke-virtual {p2, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 31
    .line 32
    .line 33
    move-result p2

    .line 34
    iput p2, p0, Ltrb;->b:I

    .line 35
    .line 36
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    const p2, 0x7f07086e

    .line 41
    .line 42
    .line 43
    invoke-virtual {p1, p2}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    iput p1, p0, Ltrb;->c:I

    .line 48
    .line 49
    iput p1, p0, Ltrb;->d:I

    .line 50
    .line 51
    return-void
.end method


# virtual methods
.method public final c()I
    .locals 0

    .line 1
    iget-object p0, p0, Ltrb;->h:Lokq;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lokq;->c()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, -0x1

    .line 11
    :goto_0
    return p0
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-boolean v0, p0, Ltrb;->l:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ltrb;->m:Landroid/view/Choreographer$FrameCallback;

    .line 6
    .line 7
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1, v0}, Landroid/view/Choreographer;->postFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x1

    .line 15
    iput-boolean v0, p0, Ltrb;->l:Z

    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final e(I)V
    .locals 2

    .line 1
    iget-object v0, p0, Ltrb;->a:Lbwe;

    .line 2
    .line 3
    int-to-float p1, p1

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Lbwe;->p(F)V

    .line 7
    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget-object v0, p0, Ltrb;->h:Lokq;

    .line 11
    .line 12
    invoke-interface {v0}, Lokq;->b()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    int-to-float v0, v0

    .line 17
    new-instance v1, Ltqx;

    .line 18
    .line 19
    invoke-direct {v1, p0}, Ltqx;-><init>(Ltrb;)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p0, v0, p1, v1}, Ltrb;->i(FFLbwc;)Lbwe;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    iput-object p1, p0, Ltrb;->a:Lbwe;

    .line 27
    .line 28
    invoke-virtual {p1}, Lbvz;->j()V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method

.method public final f()V
    .locals 1

    .line 1
    iget-object v0, p0, Ltrb;->h:Lokq;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-virtual {p0, v0}, Ltrb;->e(I)V

    .line 7
    .line 8
    .line 9
    :cond_0
    return-void
.end method

.method public final g()V
    .locals 3

    .line 1
    iget-object v0, p0, Ltrb;->h:Lokq;

    .line 2
    .line 3
    iget-boolean v1, p0, Ltrb;->f:Z

    .line 4
    .line 5
    if-eqz v1, :cond_1

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    invoke-interface {v0}, Lokq;->c()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-lez v1, :cond_1

    .line 14
    .line 15
    iget v1, p0, Ltrb;->c:I

    .line 16
    .line 17
    invoke-static {}, Ltsh;->u()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    invoke-interface {v0}, Lokq;->c()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    sub-int/2addr v2, v0

    .line 26
    invoke-static {v1, v2}, Ljava/lang/Math;->max(II)I

    .line 27
    .line 28
    .line 29
    move-result v0

    .line 30
    iget v1, p0, Ltrb;->d:I

    .line 31
    .line 32
    iget v2, p0, Ltrb;->c:I

    .line 33
    .line 34
    if-ne v1, v2, :cond_0

    .line 35
    .line 36
    iput v0, p0, Ltrb;->d:I

    .line 37
    .line 38
    :cond_0
    iput v0, p0, Ltrb;->c:I

    .line 39
    .line 40
    :cond_1
    return-void
.end method

.method public final h()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Ltrb;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lpvp;->a(Landroid/content/Context;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-static {p0}, Lpvr;->u(I)Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method public final i(FFLbwc;)Lbwe;
    .locals 1

    .line 1
    new-instance v0, Lbwe;

    .line 2
    .line 3
    invoke-direct {v0, p3}, Lbwe;-><init>(Lbwc;)V

    .line 4
    .line 5
    .line 6
    new-instance p3, Lbwf;

    .line 7
    .line 8
    invoke-direct {p3, p2}, Lbwf;-><init>(F)V

    .line 9
    .line 10
    .line 11
    const/high16 p2, 0x3f800000    # 1.0f

    .line 12
    .line 13
    invoke-virtual {p3, p2}, Lbwf;->c(F)V

    .line 14
    .line 15
    .line 16
    const/high16 p2, 0x442f0000    # 700.0f

    .line 17
    .line 18
    invoke-virtual {p3, p2}, Lbwf;->e(F)V

    .line 19
    .line 20
    .line 21
    iput-object p3, v0, Lbwe;->t:Lbwf;

    .line 22
    .line 23
    invoke-virtual {v0, p1}, Lbvz;->o(F)V

    .line 24
    .line 25
    .line 26
    const/4 p1, 0x0

    .line 27
    iput p1, v0, Lbvz;->l:F

    .line 28
    .line 29
    new-instance p1, Ltqy;

    .line 30
    .line 31
    invoke-direct {p1, p0}, Ltqy;-><init>(Ltrb;)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v0, p1}, Lbvz;->h(Lbwd;)V

    .line 35
    .line 36
    .line 37
    return-object v0
.end method

.method protected final j(I)V
    .locals 3

    .line 1
    iget v0, p0, Ltrb;->d:I

    .line 2
    .line 3
    add-int/2addr p1, v0

    .line 4
    iget v1, p0, Ltrb;->b:I

    .line 5
    .line 6
    iget v2, p0, Ltrb;->c:I

    .line 7
    .line 8
    invoke-static {p1, v1, v2}, Lbou;->r(III)I

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    iput p1, p0, Ltrb;->d:I

    .line 13
    .line 14
    sub-int/2addr p1, v0

    .line 15
    invoke-virtual {p0}, Ltrb;->d()V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0}, Ltrb;->requestLayout()V

    .line 19
    .line 20
    .line 21
    int-to-float p1, p1

    .line 22
    invoke-virtual {p0, p1}, Ltrb;->setTranslationY(F)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method protected final onAttachedToWindow()V
    .locals 2

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Ltrb;->e:Z

    .line 6
    .line 7
    iget v0, p0, Ltrb;->c:I

    .line 8
    .line 9
    iput v0, p0, Ltrb;->d:I

    .line 10
    .line 11
    invoke-virtual {p0}, Ltrb;->getRootView()Landroid/view/View;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const v1, 0x7f0b05bf

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Ltrb;->i:Landroid/view/View;

    .line 23
    .line 24
    invoke-virtual {p0}, Ltrb;->d()V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method protected final onDetachedFromWindow()V
    .locals 1

    .line 1
    invoke-super {p0}, Landroid/widget/FrameLayout;->onDetachedFromWindow()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Ltrb;->e:Z

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput-object v0, p0, Ltrb;->j:Ljava/lang/Runnable;

    .line 9
    .line 10
    return-void
.end method

.method protected onLayout(ZIIII)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p0, v0}, Ltrb;->setTranslationY(F)V

    .line 3
    .line 4
    .line 5
    invoke-virtual {p0}, Ltrb;->g()V

    .line 6
    .line 7
    .line 8
    invoke-super/range {p0 .. p5}, Landroid/widget/FrameLayout;->onLayout(ZIIII)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
