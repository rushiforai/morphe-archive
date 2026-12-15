.class public final Legp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static a:Ljava/lang/Integer;


# instance fields
.field public final b:Ljava/util/List;

.field public final c:Ljava/lang/Object;

.field public d:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lbbz;

    .line 5
    .line 6
    const/4 v4, 0x0

    .line 7
    const/4 v5, 0x1

    .line 8
    const v2, 0x7f7fffff    # Float.MAX_VALUE

    .line 9
    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    move-object v1, p0

    .line 13
    invoke-direct/range {v0 .. v5}, Lbbz;-><init>(Legp;FFLjava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    iput-object v0, v1, Legp;->c:Ljava/lang/Object;

    .line 17
    .line 18
    iput-object v0, v1, Legp;->d:Ljava/lang/Object;

    .line 19
    .line 20
    new-instance p0, Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 23
    .line 24
    .line 25
    iput-object p0, v1, Legp;->b:Ljava/util/List;

    .line 26
    .line 27
    return-void
.end method

.method public constructor <init>(Landroid/view/View;)V
    .locals 1

    .line 28
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance v0, Ljava/util/ArrayList;

    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    iput-object v0, p0, Legp;->b:Ljava/util/List;

    iput-object p1, p0, Legp;->c:Ljava/lang/Object;

    return-void
.end method

.method public static final d(II)Z
    .locals 0

    .line 1
    invoke-static {p0}, Legp;->k(I)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {p1}, Legp;->k(I)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method private final j(III)I
    .locals 1

    .line 1
    sub-int v0, p2, p3

    .line 2
    .line 3
    if-gtz v0, :cond_3

    .line 4
    .line 5
    sub-int v0, p1, p3

    .line 6
    .line 7
    if-gtz v0, :cond_3

    .line 8
    .line 9
    iget-object p0, p0, Legp;->c:Ljava/lang/Object;

    .line 10
    .line 11
    check-cast p0, Landroid/view/View;

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/view/View;->isLayoutRequested()Z

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    if-nez p1, :cond_2

    .line 18
    .line 19
    const/4 p1, -0x2

    .line 20
    if-ne p2, p1, :cond_2

    .line 21
    .line 22
    const/4 p1, 0x4

    .line 23
    const-string p2, "ViewTarget"

    .line 24
    .line 25
    invoke-static {p2, p1}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_0

    .line 30
    .line 31
    const-string p1, "Glide treats LayoutParams.WRAP_CONTENT as a request for an image the size of this device\'s screen dimensions. If you want to load the original image and are ok with the corresponding memory cost and OOMs (depending on the input size), use override(Target.SIZE_ORIGINAL). Otherwise, use LayoutParams.MATCH_PARENT, set layout_width and layout_height to fixed dimension, or use .override() with fixed dimensions."

    .line 32
    .line 33
    invoke-static {p2, p1}, Landroid/util/Log;->i(Ljava/lang/String;Ljava/lang/String;)I

    .line 34
    .line 35
    .line 36
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    sget-object p1, Legp;->a:Ljava/lang/Integer;

    .line 41
    .line 42
    if-nez p1, :cond_1

    .line 43
    .line 44
    const-string p1, "window"

    .line 45
    .line 46
    invoke-virtual {p0, p1}, Landroid/content/Context;->getSystemService(Ljava/lang/String;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    check-cast p0, Landroid/view/WindowManager;

    .line 51
    .line 52
    invoke-static {p0}, Ldtk;->q(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    invoke-interface {p0}, Landroid/view/WindowManager;->getDefaultDisplay()Landroid/view/Display;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    new-instance p1, Landroid/graphics/Point;

    .line 60
    .line 61
    invoke-direct {p1}, Landroid/graphics/Point;-><init>()V

    .line 62
    .line 63
    .line 64
    invoke-virtual {p0, p1}, Landroid/view/Display;->getSize(Landroid/graphics/Point;)V

    .line 65
    .line 66
    .line 67
    iget p0, p1, Landroid/graphics/Point;->x:I

    .line 68
    .line 69
    iget p1, p1, Landroid/graphics/Point;->y:I

    .line 70
    .line 71
    invoke-static {p0, p1}, Ljava/lang/Math;->max(II)I

    .line 72
    .line 73
    .line 74
    move-result p0

    .line 75
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    sput-object p1, Legp;->a:Ljava/lang/Integer;

    .line 80
    .line 81
    :cond_1
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    goto :goto_0

    .line 86
    :cond_2
    const/4 v0, 0x0

    .line 87
    :cond_3
    :goto_0
    return v0
.end method

.method private static final k(I)Z
    .locals 1

    .line 1
    if-gtz p0, :cond_0

    .line 2
    .line 3
    const/high16 v0, -0x80000000

    .line 4
    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x1

    .line 10
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()I
    .locals 3

    .line 1
    iget-object v0, p0, Legp;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Landroid/view/View;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getPaddingTop()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {v0}, Landroid/view/View;->getPaddingBottom()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    add-int/2addr v1, v2

    .line 14
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    iget v2, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 v2, 0x0

    .line 24
    :goto_0
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    invoke-direct {p0, v0, v2, v1}, Legp;->j(III)I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    return p0
.end method

.method public final b()I
    .locals 3

    .line 1
    iget-object v0, p0, Legp;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Landroid/view/View;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getPaddingLeft()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {v0}, Landroid/view/View;->getPaddingRight()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    add-int/2addr v1, v2

    .line 14
    invoke-virtual {v0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    if-eqz v2, :cond_0

    .line 19
    .line 20
    iget v2, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 v2, 0x0

    .line 24
    :goto_0
    invoke-virtual {v0}, Landroid/view/View;->getWidth()I

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    invoke-direct {p0, v0, v2, v1}, Legp;->j(III)I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    return p0
.end method

.method final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Legp;->c:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Landroid/view/View;

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/View;->getViewTreeObserver()Landroid/view/ViewTreeObserver;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Landroid/view/ViewTreeObserver;->isAlive()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Legp;->d:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-virtual {v0, v1}, Landroid/view/ViewTreeObserver;->removeOnPreDrawListener(Landroid/view/ViewTreeObserver$OnPreDrawListener;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    const/4 v0, 0x0

    .line 21
    iput-object v0, p0, Legp;->d:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object p0, p0, Legp;->b:Ljava/util/List;

    .line 24
    .line 25
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 26
    .line 27
    .line 28
    return-void
.end method

.method public final e(FF)Lbby;
    .locals 4

    .line 1
    iget-object v0, p0, Legp;->d:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v1, p0, Legp;->c:Ljava/lang/Object;

    .line 4
    .line 5
    if-eq v0, v1, :cond_4

    .line 6
    .line 7
    if-eq v0, v1, :cond_4

    .line 8
    .line 9
    iget-object p0, p0, Legp;->b:Ljava/util/List;

    .line 10
    .line 11
    check-cast p0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    :goto_0
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-lez v0, :cond_3

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    add-int/lit8 v0, v0, -0x1

    .line 27
    .line 28
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lbbz;

    .line 33
    .line 34
    iget v2, v0, Lbby;->a:F

    .line 35
    .line 36
    cmpg-float v2, v2, p2

    .line 37
    .line 38
    if-gtz v2, :cond_0

    .line 39
    .line 40
    iget v2, v0, Lbby;->b:F

    .line 41
    .line 42
    cmpl-float v2, v2, p1

    .line 43
    .line 44
    if-gez v2, :cond_5

    .line 45
    .line 46
    :cond_0
    iget-object v2, v0, Lbbz;->g:Lbbz;

    .line 47
    .line 48
    if-eq v2, v1, :cond_1

    .line 49
    .line 50
    iget v3, v2, Lbbz;->f:F

    .line 51
    .line 52
    cmpl-float v3, v3, p1

    .line 53
    .line 54
    if-ltz v3, :cond_1

    .line 55
    .line 56
    invoke-virtual {p0, v2}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    :cond_1
    iget-object v0, v0, Lbbz;->h:Lbbz;

    .line 60
    .line 61
    if-eq v0, v1, :cond_2

    .line 62
    .line 63
    iget v2, v0, Lbbz;->e:F

    .line 64
    .line 65
    cmpg-float v2, v2, p2

    .line 66
    .line 67
    if-gtz v2, :cond_2

    .line 68
    .line 69
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    :cond_2
    goto :goto_0

    .line 73
    :cond_3
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 74
    .line 75
    .line 76
    :cond_4
    sget-object v0, Lbca;->a:Lbby;

    .line 77
    .line 78
    :cond_5
    return-object v0
.end method

.method public final f(Lbbz;)V
    .locals 3

    .line 1
    iget-object v0, p1, Lbbz;->h:Lbbz;

    .line 2
    .line 3
    iget-object v1, v0, Lbbz;->g:Lbbz;

    .line 4
    .line 5
    iput-object v1, p1, Lbbz;->h:Lbbz;

    .line 6
    .line 7
    iget-object v2, p0, Legp;->c:Ljava/lang/Object;

    .line 8
    .line 9
    if-eq v1, v2, :cond_0

    .line 10
    .line 11
    iput-object p1, v1, Lbbz;->i:Lbbz;

    .line 12
    .line 13
    :cond_0
    iget-object v1, p1, Lbbz;->i:Lbbz;

    .line 14
    .line 15
    iput-object v1, v0, Lbbz;->i:Lbbz;

    .line 16
    .line 17
    iget-object v1, p1, Lbbz;->i:Lbbz;

    .line 18
    .line 19
    if-ne v1, v2, :cond_1

    .line 20
    .line 21
    iput-object v0, p0, Legp;->d:Ljava/lang/Object;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iget-object v2, v1, Lbbz;->g:Lbbz;

    .line 25
    .line 26
    if-ne v2, p1, :cond_2

    .line 27
    .line 28
    iput-object v0, v1, Lbbz;->g:Lbbz;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    iput-object v0, v1, Lbbz;->h:Lbbz;

    .line 32
    .line 33
    :goto_0
    iput-object p1, v0, Lbbz;->g:Lbbz;

    .line 34
    .line 35
    iput-object v0, p1, Lbbz;->i:Lbbz;

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Legp;->h(Lbbz;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final g(Lbbz;)V
    .locals 3

    .line 1
    iget-object v0, p1, Lbbz;->g:Lbbz;

    .line 2
    .line 3
    iget-object v1, v0, Lbbz;->h:Lbbz;

    .line 4
    .line 5
    iput-object v1, p1, Lbbz;->g:Lbbz;

    .line 6
    .line 7
    iget-object v2, p0, Legp;->c:Ljava/lang/Object;

    .line 8
    .line 9
    if-eq v1, v2, :cond_0

    .line 10
    .line 11
    iput-object p1, v1, Lbbz;->i:Lbbz;

    .line 12
    .line 13
    :cond_0
    iget-object v1, p1, Lbbz;->i:Lbbz;

    .line 14
    .line 15
    iput-object v1, v0, Lbbz;->i:Lbbz;

    .line 16
    .line 17
    iget-object v1, p1, Lbbz;->i:Lbbz;

    .line 18
    .line 19
    if-ne v1, v2, :cond_1

    .line 20
    .line 21
    iput-object v0, p0, Legp;->d:Ljava/lang/Object;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    iget-object v2, v1, Lbbz;->h:Lbbz;

    .line 25
    .line 26
    if-ne v2, p1, :cond_2

    .line 27
    .line 28
    iput-object v0, v1, Lbbz;->h:Lbbz;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    iput-object v0, v1, Lbbz;->g:Lbbz;

    .line 32
    .line 33
    :goto_0
    iput-object p1, v0, Lbbz;->h:Lbbz;

    .line 34
    .line 35
    iput-object v0, p1, Lbbz;->i:Lbbz;

    .line 36
    .line 37
    invoke-virtual {p0, p1}, Legp;->h(Lbbz;)V

    .line 38
    .line 39
    .line 40
    return-void
.end method

.method public final h(Lbbz;)V
    .locals 3

    .line 1
    :goto_0
    iget-object v0, p0, Legp;->c:Ljava/lang/Object;

    .line 2
    .line 3
    if-eq p1, v0, :cond_0

    .line 4
    .line 5
    iget v0, p1, Lbby;->a:F

    .line 6
    .line 7
    iget-object v1, p1, Lbbz;->g:Lbbz;

    .line 8
    .line 9
    iget v1, v1, Lbbz;->e:F

    .line 10
    .line 11
    iget-object v2, p1, Lbbz;->h:Lbbz;

    .line 12
    .line 13
    iget v2, v2, Lbbz;->e:F

    .line 14
    .line 15
    invoke-static {v1, v2}, Ljava/lang/Math;->min(FF)F

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-static {v0, v1}, Ljava/lang/Math;->min(FF)F

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    iput v0, p1, Lbbz;->e:F

    .line 24
    .line 25
    iget v0, p1, Lbby;->b:F

    .line 26
    .line 27
    iget-object v1, p1, Lbbz;->g:Lbbz;

    .line 28
    .line 29
    iget v1, v1, Lbbz;->f:F

    .line 30
    .line 31
    iget-object v2, p1, Lbbz;->h:Lbbz;

    .line 32
    .line 33
    iget v2, v2, Lbbz;->f:F

    .line 34
    .line 35
    invoke-static {v1, v2}, Ljava/lang/Math;->max(FF)F

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    invoke-static {v0, v1}, Ljava/lang/Math;->max(FF)F

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    iput v0, p1, Lbbz;->f:F

    .line 44
    .line 45
    iget-object p1, p1, Lbbz;->i:Lbbz;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    return-void
.end method

.method public final i(F)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p1}, Legp;->e(FF)Lbby;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    sget-object p1, Lbca;->a:Lbby;

    .line 6
    .line 7
    if-eq p0, p1, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method
