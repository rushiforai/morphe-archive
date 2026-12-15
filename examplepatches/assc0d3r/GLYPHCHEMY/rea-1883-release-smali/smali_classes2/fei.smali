.class public final Lfei;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/view/View$OnTouchListener;


# instance fields
.field public final a:Landroid/util/SparseArray;

.field final b:Landroid/graphics/Rect;

.field public c:F

.field public d:F

.field public e:F

.field public f:Z

.field public g:Z

.field public h:J

.field public final i:Lfgp;

.field public final j:Ljava/lang/Runnable;

.field public k:I

.field private l:F

.field private m:F


# direct methods
.method public constructor <init>(Lfgp;Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/util/SparseArray;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/util/SparseArray;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lfei;->a:Landroid/util/SparseArray;

    .line 10
    .line 11
    new-instance v0, Landroid/graphics/Rect;

    .line 12
    .line 13
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lfei;->b:Landroid/graphics/Rect;

    .line 17
    .line 18
    const/high16 v0, 0x3f800000    # 1.0f

    .line 19
    .line 20
    iput v0, p0, Lfei;->c:F

    .line 21
    .line 22
    const v0, 0x3e99999a    # 0.3f

    .line 23
    .line 24
    .line 25
    iput v0, p0, Lfei;->l:F

    .line 26
    .line 27
    const/high16 v0, 0x41200000    # 10.0f

    .line 28
    .line 29
    iput v0, p0, Lfei;->m:F

    .line 30
    .line 31
    const-wide/16 v0, -0x1

    .line 32
    .line 33
    iput-wide v0, p0, Lfei;->h:J

    .line 34
    .line 35
    const/4 v0, 0x1

    .line 36
    iput v0, p0, Lfei;->k:I

    .line 37
    .line 38
    new-instance v0, Lfcw;

    .line 39
    .line 40
    const/4 v1, 0x4

    .line 41
    invoke-direct {v0, p0, v1}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Lfei;->j:Ljava/lang/Runnable;

    .line 45
    .line 46
    iput-object p1, p0, Lfei;->i:Lfgp;

    .line 47
    .line 48
    new-instance p1, Lga;

    .line 49
    .line 50
    const/16 v0, 0xc

    .line 51
    .line 52
    const/4 v1, 0x0

    .line 53
    invoke-direct {p1, p0, v0, v1}, Lga;-><init>(Ljava/lang/Object;I[B)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p2, p1}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p2, p0}, Landroid/view/View;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 60
    .line 61
    .line 62
    instance-of p1, p2, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 63
    .line 64
    if-eqz p1, :cond_0

    .line 65
    .line 66
    check-cast p2, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 67
    .line 68
    iput-object p0, p2, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->q:Lfei;

    .line 69
    .line 70
    :cond_0
    return-void
.end method

.method public static c(Landroid/view/MotionEvent;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0, v0}, Landroid/view/MotionEvent;->getToolType(I)I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x3

    .line 10
    if-eq v0, v1, :cond_0

    .line 11
    .line 12
    const/16 v0, 0x2002

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Landroid/view/MotionEvent;->isFromSource(I)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p0, 0x1

    .line 23
    :goto_0
    return p0
.end method

.method public static d(Landroid/view/View;FFIF)Z
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    invoke-virtual {p0}, Landroid/view/View;->getVisibility()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-lez v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-lez v1, :cond_0

    .line 21
    .line 22
    const/high16 v1, 0x41000000    # 8.0f

    .line 23
    .line 24
    mul-float/2addr v1, p4

    .line 25
    cmpg-float v2, p1, v1

    .line 26
    .line 27
    if-ltz v2, :cond_0

    .line 28
    .line 29
    int-to-float p3, p3

    .line 30
    sub-float/2addr p3, v1

    .line 31
    cmpl-float p3, p1, p3

    .line 32
    .line 33
    if-gtz p3, :cond_0

    .line 34
    .line 35
    cmpg-float p3, p2, v1

    .line 36
    .line 37
    if-ltz p3, :cond_0

    .line 38
    .line 39
    invoke-virtual {p0}, Landroid/view/View;->getLeft()I

    .line 40
    .line 41
    .line 42
    move-result p3

    .line 43
    invoke-virtual {p0}, Landroid/view/View;->getRight()I

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    add-int/2addr p3, v1

    .line 48
    invoke-virtual {p0}, Landroid/view/View;->getTop()I

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    invoke-virtual {p0}, Landroid/view/View;->getBottom()I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    add-int/2addr v1, p0

    .line 57
    const/high16 p0, 0x41800000    # 16.0f

    .line 58
    .line 59
    mul-float/2addr p4, p0

    .line 60
    int-to-float p0, p3

    .line 61
    const/high16 p3, 0x40000000    # 2.0f

    .line 62
    .line 63
    div-float/2addr p0, p3

    .line 64
    sub-float/2addr p1, p0

    .line 65
    int-to-float p0, v1

    .line 66
    div-float/2addr p0, p3

    .line 67
    sub-float/2addr p2, p0

    .line 68
    float-to-double p0, p1

    .line 69
    float-to-double p2, p2

    .line 70
    invoke-static {p0, p1, p2, p3}, Ljava/lang/Math;->hypot(DD)D

    .line 71
    .line 72
    .line 73
    move-result-wide p0

    .line 74
    float-to-double p2, p4

    .line 75
    cmpg-double p0, p0, p2

    .line 76
    .line 77
    if-gtz p0, :cond_0

    .line 78
    .line 79
    const/4 v0, 0x1

    .line 80
    :cond_0
    return v0
.end method

.method public static f(Landroid/view/View;I)Landroid/view/PointerIcon;
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_2

    .line 3
    .line 4
    add-int/lit8 p1, p1, -0x1

    .line 5
    .line 6
    if-eqz p1, :cond_1

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p1, v0, :cond_0

    .line 13
    .line 14
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    const/16 p1, 0x3f9

    .line 19
    .line 20
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;I)Landroid/view/PointerIcon;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const/16 p1, 0x3f8

    .line 30
    .line 31
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;I)Landroid/view/PointerIcon;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    :cond_1
    :goto_0
    return-object v0

    .line 36
    :cond_2
    throw v0
.end method

.method public static g(Landroid/view/View;FF)I
    .locals 8

    .line 1
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-lez v0, :cond_0

    .line 10
    .line 11
    if-gtz v1, :cond_1

    .line 12
    .line 13
    :cond_0
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    if-eqz v2, :cond_1

    .line 18
    .line 19
    iget v0, v2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 20
    .line 21
    iget v1, v2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 22
    .line 23
    :cond_1
    const/4 v2, 0x1

    .line 24
    if-lez v0, :cond_9

    .line 25
    .line 26
    if-lez v1, :cond_9

    .line 27
    .line 28
    invoke-virtual {p0}, Landroid/view/View;->getResources()Landroid/content/res/Resources;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    iget p0, p0, Landroid/util/DisplayMetrics;->density:F

    .line 37
    .line 38
    const/high16 v3, 0x41c00000    # 24.0f

    .line 39
    .line 40
    mul-float/2addr p0, v3

    .line 41
    invoke-static {v0, v1}, Ljava/lang/Math;->min(II)I

    .line 42
    .line 43
    .line 44
    move-result v3

    .line 45
    const/4 v4, 0x3

    .line 46
    div-int/2addr v3, v4

    .line 47
    const/4 v5, 0x0

    .line 48
    cmpl-float v6, p1, v5

    .line 49
    .line 50
    float-to-int p0, p0

    .line 51
    invoke-static {p0, v3}, Ljava/lang/Math;->min(II)I

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    const/4 v3, 0x0

    .line 56
    if-ltz v6, :cond_2

    .line 57
    .line 58
    int-to-float v6, p0

    .line 59
    cmpg-float v6, p1, v6

    .line 60
    .line 61
    if-gez v6, :cond_2

    .line 62
    .line 63
    move v6, v2

    .line 64
    goto :goto_0

    .line 65
    :cond_2
    move v6, v3

    .line 66
    :goto_0
    int-to-float v7, v0

    .line 67
    cmpg-float v7, p1, v7

    .line 68
    .line 69
    if-gtz v7, :cond_3

    .line 70
    .line 71
    sub-int/2addr v0, p0

    .line 72
    int-to-float v0, v0

    .line 73
    cmpl-float p1, p1, v0

    .line 74
    .line 75
    if-ltz p1, :cond_3

    .line 76
    .line 77
    move p1, v2

    .line 78
    goto :goto_1

    .line 79
    :cond_3
    move p1, v3

    .line 80
    :goto_1
    cmpl-float v0, p2, v5

    .line 81
    .line 82
    if-ltz v0, :cond_4

    .line 83
    .line 84
    int-to-float v0, p0

    .line 85
    cmpg-float v0, p2, v0

    .line 86
    .line 87
    if-gez v0, :cond_4

    .line 88
    .line 89
    move v0, v2

    .line 90
    goto :goto_2

    .line 91
    :cond_4
    move v0, v3

    .line 92
    :goto_2
    int-to-float v5, v1

    .line 93
    cmpg-float v5, p2, v5

    .line 94
    .line 95
    if-gtz v5, :cond_5

    .line 96
    .line 97
    sub-int/2addr v1, p0

    .line 98
    int-to-float p0, v1

    .line 99
    cmpl-float p0, p2, p0

    .line 100
    .line 101
    if-ltz p0, :cond_5

    .line 102
    .line 103
    move v3, v2

    .line 104
    :cond_5
    if-eqz v0, :cond_7

    .line 105
    .line 106
    if-nez v6, :cond_6

    .line 107
    .line 108
    if-eqz p1, :cond_7

    .line 109
    .line 110
    move v2, v4

    .line 111
    goto :goto_3

    .line 112
    :cond_6
    const/4 v2, 0x2

    .line 113
    goto :goto_3

    .line 114
    :cond_7
    if-eqz v3, :cond_9

    .line 115
    .line 116
    if-nez v6, :cond_8

    .line 117
    .line 118
    if-eqz p1, :cond_9

    .line 119
    .line 120
    const/4 v2, 0x5

    .line 121
    goto :goto_3

    .line 122
    :cond_8
    const/4 v2, 0x4

    .line 123
    :cond_9
    :goto_3
    return v2
.end method

.method private final h(ILandroid/view/ViewGroup$LayoutParams;)V
    .locals 4

    .line 1
    int-to-float v0, p1

    .line 2
    iget-object p0, p0, Lfei;->i:Lfgp;

    .line 3
    .line 4
    iget-boolean v1, p0, Lfgp;->x:Z

    .line 5
    .line 6
    const/high16 v2, 0x40400000    # 3.0f

    .line 7
    .line 8
    const/high16 v3, 0x40800000    # 4.0f

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    iput p1, p0, Lfgp;->w:I

    .line 13
    .line 14
    mul-float/2addr v0, v2

    .line 15
    div-float/2addr v0, v3

    .line 16
    float-to-int p1, v0

    .line 17
    iput p1, p0, Lfgp;->v:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iput p1, p0, Lfgp;->v:I

    .line 21
    .line 22
    mul-float/2addr v0, v3

    .line 23
    div-float/2addr v0, v2

    .line 24
    float-to-int p1, v0

    .line 25
    iput p1, p0, Lfgp;->w:I

    .line 26
    .line 27
    :goto_0
    invoke-virtual {p0}, Lfgp;->b()I

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    iput p1, p2, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 32
    .line 33
    invoke-virtual {p0}, Lfgp;->a()I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    iput p1, p2, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 38
    .line 39
    iget-object p0, p0, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 40
    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    invoke-virtual {p0, p2}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 44
    .line 45
    .line 46
    :cond_1
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 4

    .line 1
    iget-object p0, p0, Lfei;->i:Lfgp;

    .line 2
    .line 3
    iget-object v0, p0, Lfgp;->f:Landroid/view/View;

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lfgp;->O:Ljava/lang/Runnable;

    .line 12
    .line 13
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lfgp;->B()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-nez v2, :cond_0

    .line 21
    .line 22
    invoke-virtual {p0}, Lfgp;->D()J

    .line 23
    .line 24
    .line 25
    move-result-wide v2

    .line 26
    invoke-static {v0, v2, v3}, Lvmf;->d(Ljava/lang/Runnable;J)V

    .line 27
    .line 28
    .line 29
    :cond_0
    iget-object v0, p0, Lfgp;->g:Landroid/view/View;

    .line 30
    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 34
    .line 35
    .line 36
    :cond_1
    iget-object p0, p0, Lfgp;->h:Landroid/view/View;

    .line 37
    .line 38
    if-eqz p0, :cond_2

    .line 39
    .line 40
    invoke-virtual {p0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 41
    .line 42
    .line 43
    :cond_2
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lfei;->j:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-static {v0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lfei;->i:Lfgp;

    .line 7
    .line 8
    iget-object v0, p0, Lfgp;->f:Landroid/view/View;

    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget-object v0, p0, Lfgp;->g:Landroid/view/View;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 21
    .line 22
    .line 23
    :cond_1
    iget-object v0, p0, Lfgp;->h:Landroid/view/View;

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    invoke-virtual {v0, v1}, Landroid/view/View;->setVisibility(I)V

    .line 28
    .line 29
    .line 30
    :cond_2
    iget-object p0, p0, Lfgp;->O:Ljava/lang/Runnable;

    .line 31
    .line 32
    if-eqz p0, :cond_3

    .line 33
    .line 34
    invoke-static {p0}, Lvmf;->f(Ljava/lang/Runnable;)V

    .line 35
    .line 36
    .line 37
    :cond_3
    return-void
.end method

.method public final e()Z
    .locals 3

    .line 1
    invoke-static {}, Ltsh;->w()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-lez v0, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Lfei;->i:Lfgp;

    .line 9
    .line 10
    invoke-virtual {p0}, Lfgp;->b()I

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    div-int/lit8 v2, v2, 0x2

    .line 15
    .line 16
    iget p0, p0, Lfgp;->r:I

    .line 17
    .line 18
    add-int/2addr p0, v2

    .line 19
    if-ltz p0, :cond_0

    .line 20
    .line 21
    if-le p0, v0, :cond_1

    .line 22
    .line 23
    :cond_0
    const/4 v1, 0x1

    .line 24
    :cond_1
    return v1
.end method

.method public final onTouch(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 30

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move-object/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Lfei;->i:Lfgp;

    .line 8
    .line 9
    iget-object v4, v3, Lfgp;->Y:Ldir;

    .line 10
    .line 11
    invoke-virtual {v4}, Ldir;->l()V

    .line 12
    .line 13
    .line 14
    iget-object v4, v3, Lfgp;->e:Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;

    .line 15
    .line 16
    const/4 v5, 0x0

    .line 17
    if-eqz v4, :cond_32

    .line 18
    .line 19
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 20
    .line 21
    .line 22
    move-result-object v6

    .line 23
    if-eqz v6, :cond_32

    .line 24
    .line 25
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 26
    .line 27
    .line 28
    move-result v7

    .line 29
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 30
    .line 31
    .line 32
    move-result v8

    .line 33
    invoke-virtual {v2, v8}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 34
    .line 35
    .line 36
    move-result v9

    .line 37
    const/4 v10, 0x2

    .line 38
    new-array v11, v10, [I

    .line 39
    .line 40
    invoke-virtual {v4, v11}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getLocationOnScreen([I)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2, v8}, Landroid/view/MotionEvent;->getX(I)F

    .line 44
    .line 45
    .line 46
    move-result v12

    .line 47
    aget v13, v11, v5

    .line 48
    .line 49
    int-to-float v13, v13

    .line 50
    add-float/2addr v12, v13

    .line 51
    invoke-virtual {v2, v8}, Landroid/view/MotionEvent;->getY(I)F

    .line 52
    .line 53
    .line 54
    move-result v13

    .line 55
    const/4 v14, 0x1

    .line 56
    aget v15, v11, v14

    .line 57
    .line 58
    int-to-float v15, v15

    .line 59
    add-float/2addr v13, v15

    .line 60
    iget v15, v0, Lfei;->k:I

    .line 61
    .line 62
    if-ne v15, v14, :cond_0

    .line 63
    .line 64
    iget-object v15, v0, Lfei;->a:Landroid/util/SparseArray;

    .line 65
    .line 66
    invoke-virtual {v15}, Landroid/util/SparseArray;->size()I

    .line 67
    .line 68
    .line 69
    move-result v15

    .line 70
    if-ge v15, v10, :cond_0

    .line 71
    .line 72
    move v15, v5

    .line 73
    goto :goto_0

    .line 74
    :cond_0
    move v15, v14

    .line 75
    :goto_0
    const/high16 v10, 0x3f800000    # 1.0f

    .line 76
    .line 77
    const/16 v18, 0x6

    .line 78
    .line 79
    const/4 v14, 0x0

    .line 80
    if-nez v7, :cond_3

    .line 81
    .line 82
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getDownTime()J

    .line 83
    .line 84
    .line 85
    move-result-wide v15

    .line 86
    move-object/from16 v20, v6

    .line 87
    .line 88
    iget-wide v5, v0, Lfei;->h:J

    .line 89
    .line 90
    cmp-long v1, v15, v5

    .line 91
    .line 92
    if-eqz v1, :cond_2e

    .line 93
    .line 94
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getDownTime()J

    .line 95
    .line 96
    .line 97
    move-result-wide v5

    .line 98
    iput-wide v5, v0, Lfei;->h:J

    .line 99
    .line 100
    iput v14, v0, Lfei;->d:F

    .line 101
    .line 102
    iput v14, v0, Lfei;->e:F

    .line 103
    .line 104
    iput v10, v0, Lfei;->c:F

    .line 105
    .line 106
    iget-object v1, v0, Lfei;->a:Landroid/util/SparseArray;

    .line 107
    .line 108
    invoke-virtual {v1}, Landroid/util/SparseArray;->clear()V

    .line 109
    .line 110
    .line 111
    const/4 v5, 0x0

    .line 112
    iput-boolean v5, v0, Lfei;->f:Z

    .line 113
    .line 114
    invoke-static {v2}, Lfei;->c(Landroid/view/MotionEvent;)Z

    .line 115
    .line 116
    .line 117
    move-result v5

    .line 118
    if-eqz v5, :cond_1

    .line 119
    .line 120
    invoke-virtual {v0}, Lfei;->e()Z

    .line 121
    .line 122
    .line 123
    move-result v5

    .line 124
    if-nez v5, :cond_1

    .line 125
    .line 126
    invoke-virtual {v2, v8}, Landroid/view/MotionEvent;->getX(I)F

    .line 127
    .line 128
    .line 129
    move-result v5

    .line 130
    invoke-virtual {v2, v8}, Landroid/view/MotionEvent;->getY(I)F

    .line 131
    .line 132
    .line 133
    move-result v6

    .line 134
    invoke-static {v4, v5, v6}, Lfei;->g(Landroid/view/View;FF)I

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    goto :goto_1

    .line 139
    :cond_1
    const/4 v5, 0x1

    .line 140
    :goto_1
    iput v5, v0, Lfei;->k:I

    .line 141
    .line 142
    const/4 v6, 0x1

    .line 143
    if-eq v5, v6, :cond_2

    .line 144
    .line 145
    const/4 v15, 0x1

    .line 146
    goto :goto_2

    .line 147
    :cond_2
    const/4 v15, 0x0

    .line 148
    :goto_2
    new-instance v5, Lfeh;

    .line 149
    .line 150
    new-instance v6, Landroid/graphics/PointF;

    .line 151
    .line 152
    invoke-direct {v6, v12, v13}, Landroid/graphics/PointF;-><init>(FF)V

    .line 153
    .line 154
    .line 155
    invoke-direct {v5, v9, v6}, Lfeh;-><init>(ILandroid/graphics/PointF;)V

    .line 156
    .line 157
    .line 158
    invoke-virtual {v1, v9, v5}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    iget-object v1, v0, Lfei;->b:Landroid/graphics/Rect;

    .line 162
    .line 163
    iget v5, v3, Lfgp;->r:I

    .line 164
    .line 165
    iget v6, v3, Lfgp;->s:I

    .line 166
    .line 167
    move-object/from16 v8, v20

    .line 168
    .line 169
    iget v7, v8, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 170
    .line 171
    iget v9, v3, Lfgp;->r:I

    .line 172
    .line 173
    add-int/2addr v7, v9

    .line 174
    iget v8, v8, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 175
    .line 176
    iget v9, v3, Lfgp;->s:I

    .line 177
    .line 178
    add-int/2addr v8, v9

    .line 179
    invoke-virtual {v1, v5, v6, v7, v8}, Landroid/graphics/Rect;->set(IIII)V

    .line 180
    .line 181
    .line 182
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getRootView()Landroid/view/View;

    .line 183
    .line 184
    .line 185
    move-result-object v5

    .line 186
    invoke-virtual {v5}, Landroid/view/View;->getWidth()I

    .line 187
    .line 188
    .line 189
    move-result v5

    .line 190
    invoke-static {}, Ltsh;->w()I

    .line 191
    .line 192
    .line 193
    move-result v6

    .line 194
    invoke-static {v5, v6}, Ljava/lang/Math;->max(II)I

    .line 195
    .line 196
    .line 197
    move-result v5

    .line 198
    invoke-virtual {v4}, Lcom/google/android/apps/inputmethod/latin/signboard/SignboardPiPFrame;->getRootView()Landroid/view/View;

    .line 199
    .line 200
    .line 201
    move-result-object v4

    .line 202
    invoke-virtual {v4}, Landroid/view/View;->getHeight()I

    .line 203
    .line 204
    .line 205
    move-result v4

    .line 206
    invoke-static {}, Ltsh;->u()I

    .line 207
    .line 208
    .line 209
    move-result v6

    .line 210
    invoke-static {v4, v6}, Ljava/lang/Math;->max(II)I

    .line 211
    .line 212
    .line 213
    move-result v4

    .line 214
    iget v6, v3, Lfgp;->y:I

    .line 215
    .line 216
    mul-int/lit8 v6, v6, 0x6

    .line 217
    .line 218
    sub-int/2addr v5, v6

    .line 219
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 220
    .line 221
    .line 222
    move-result v6

    .line 223
    int-to-float v6, v6

    .line 224
    iget v7, v3, Lfgp;->y:I

    .line 225
    .line 226
    mul-int/lit8 v7, v7, 0x6

    .line 227
    .line 228
    sub-int/2addr v4, v7

    .line 229
    invoke-virtual {v1}, Landroid/graphics/Rect;->height()I

    .line 230
    .line 231
    .line 232
    move-result v7

    .line 233
    int-to-float v7, v7

    .line 234
    iget v8, v3, Lfgp;->u:I

    .line 235
    .line 236
    int-to-float v8, v8

    .line 237
    invoke-virtual {v1}, Landroid/graphics/Rect;->width()I

    .line 238
    .line 239
    .line 240
    move-result v1

    .line 241
    int-to-float v1, v1

    .line 242
    div-float/2addr v8, v1

    .line 243
    iput v8, v0, Lfei;->l:F

    .line 244
    .line 245
    int-to-float v1, v4

    .line 246
    int-to-float v4, v5

    .line 247
    div-float/2addr v4, v6

    .line 248
    div-float/2addr v1, v7

    .line 249
    invoke-static {v4, v1}, Ljava/lang/Math;->min(FF)F

    .line 250
    .line 251
    .line 252
    move-result v1

    .line 253
    invoke-static {v8, v1}, Ljava/lang/Math;->max(FF)F

    .line 254
    .line 255
    .line 256
    move-result v1

    .line 257
    iput v1, v0, Lfei;->m:F

    .line 258
    .line 259
    goto :goto_3

    .line 260
    :cond_3
    move-object v8, v6

    .line 261
    const/4 v4, 0x5

    .line 262
    if-ne v7, v4, :cond_4

    .line 263
    .line 264
    const/4 v6, 0x1

    .line 265
    iput v6, v0, Lfei;->k:I

    .line 266
    .line 267
    iget-object v1, v0, Lfei;->a:Landroid/util/SparseArray;

    .line 268
    .line 269
    new-instance v4, Lfeh;

    .line 270
    .line 271
    new-instance v5, Landroid/graphics/PointF;

    .line 272
    .line 273
    invoke-direct {v5, v12, v13}, Landroid/graphics/PointF;-><init>(FF)V

    .line 274
    .line 275
    .line 276
    invoke-direct {v4, v9, v5}, Lfeh;-><init>(ILandroid/graphics/PointF;)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {v1, v9, v4}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 280
    .line 281
    .line 282
    move v4, v14

    .line 283
    const/4 v15, 0x1

    .line 284
    goto/16 :goto_f

    .line 285
    .line 286
    :cond_4
    move/from16 v4, v18

    .line 287
    .line 288
    if-ne v7, v4, :cond_5

    .line 289
    .line 290
    iget-object v1, v0, Lfei;->a:Landroid/util/SparseArray;

    .line 291
    .line 292
    invoke-virtual {v1, v9}, Landroid/util/SparseArray;->remove(I)V

    .line 293
    .line 294
    .line 295
    :goto_3
    move v4, v14

    .line 296
    goto/16 :goto_f

    .line 297
    .line 298
    :cond_5
    const/4 v4, 0x2

    .line 299
    if-ne v7, v4, :cond_22

    .line 300
    .line 301
    iget-object v4, v0, Lfei;->a:Landroid/util/SparseArray;

    .line 302
    .line 303
    invoke-virtual {v4}, Landroid/util/SparseArray;->size()I

    .line 304
    .line 305
    .line 306
    move-result v5

    .line 307
    const/4 v6, 0x1

    .line 308
    if-ne v5, v6, :cond_1c

    .line 309
    .line 310
    const/4 v5, 0x0

    .line 311
    invoke-virtual {v4, v5}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 312
    .line 313
    .line 314
    move-result-object v6

    .line 315
    check-cast v6, Lfeh;

    .line 316
    .line 317
    iget v5, v0, Lfei;->d:F

    .line 318
    .line 319
    iget-object v6, v6, Lfeh;->a:Landroid/graphics/PointF;

    .line 320
    .line 321
    iget v7, v6, Landroid/graphics/PointF;->x:F

    .line 322
    .line 323
    sub-float/2addr v12, v7

    .line 324
    add-float/2addr v5, v12

    .line 325
    iput v5, v0, Lfei;->d:F

    .line 326
    .line 327
    iget v5, v0, Lfei;->e:F

    .line 328
    .line 329
    iget v6, v6, Landroid/graphics/PointF;->y:F

    .line 330
    .line 331
    sub-float/2addr v13, v6

    .line 332
    add-float/2addr v5, v13

    .line 333
    iput v5, v0, Lfei;->e:F

    .line 334
    .line 335
    iget v5, v0, Lfei;->k:I

    .line 336
    .line 337
    iget-object v6, v0, Lfei;->b:Landroid/graphics/Rect;

    .line 338
    .line 339
    const/4 v7, 0x1

    .line 340
    if-eq v5, v7, :cond_1b

    .line 341
    .line 342
    invoke-virtual {v6}, Landroid/graphics/Rect;->width()I

    .line 343
    .line 344
    .line 345
    move-result v5

    .line 346
    int-to-float v5, v5

    .line 347
    invoke-virtual {v6}, Landroid/graphics/Rect;->height()I

    .line 348
    .line 349
    .line 350
    move-result v9

    .line 351
    int-to-float v9, v9

    .line 352
    iget v12, v0, Lfei;->k:I

    .line 353
    .line 354
    add-int/lit8 v13, v12, -0x1

    .line 355
    .line 356
    if-eqz v12, :cond_1a

    .line 357
    .line 358
    const/4 v12, 0x4

    .line 359
    if-eqz v13, :cond_8

    .line 360
    .line 361
    if-eq v13, v7, :cond_7

    .line 362
    .line 363
    const/4 v7, 0x2

    .line 364
    if-eq v13, v7, :cond_6

    .line 365
    .line 366
    const/4 v7, 0x3

    .line 367
    if-eq v13, v7, :cond_7

    .line 368
    .line 369
    if-eq v13, v12, :cond_6

    .line 370
    .line 371
    new-instance v0, Ljava/lang/RuntimeException;

    .line 372
    .line 373
    const/4 v1, 0x0

    .line 374
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 375
    .line 376
    .line 377
    throw v0

    .line 378
    :cond_6
    iget v7, v0, Lfei;->d:F

    .line 379
    .line 380
    goto :goto_4

    .line 381
    :cond_7
    iget v7, v0, Lfei;->d:F

    .line 382
    .line 383
    neg-float v7, v7

    .line 384
    goto :goto_4

    .line 385
    :cond_8
    move v7, v14

    .line 386
    :goto_4
    move/from16 v20, v10

    .line 387
    .line 388
    if-eqz v13, :cond_b

    .line 389
    .line 390
    const/4 v10, 0x1

    .line 391
    if-eq v13, v10, :cond_a

    .line 392
    .line 393
    const/4 v10, 0x2

    .line 394
    if-eq v13, v10, :cond_a

    .line 395
    .line 396
    const/4 v10, 0x3

    .line 397
    if-eq v13, v10, :cond_9

    .line 398
    .line 399
    if-eq v13, v12, :cond_9

    .line 400
    .line 401
    new-instance v0, Ljava/lang/RuntimeException;

    .line 402
    .line 403
    const/4 v1, 0x0

    .line 404
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 405
    .line 406
    .line 407
    throw v0

    .line 408
    :cond_9
    iget v10, v0, Lfei;->e:F

    .line 409
    .line 410
    goto :goto_5

    .line 411
    :cond_a
    iget v10, v0, Lfei;->e:F

    .line 412
    .line 413
    neg-float v10, v10

    .line 414
    goto :goto_5

    .line 415
    :cond_b
    move v10, v14

    .line 416
    :goto_5
    iget v13, v0, Lfei;->m:F

    .line 417
    .line 418
    invoke-static {}, Ltsh;->w()I

    .line 419
    .line 420
    .line 421
    move-result v18

    .line 422
    invoke-static {}, Ltsh;->u()I

    .line 423
    .line 424
    .line 425
    move-result v22

    .line 426
    if-lez v18, :cond_14

    .line 427
    .line 428
    if-lez v22, :cond_14

    .line 429
    .line 430
    move/from16 v23, v14

    .line 431
    .line 432
    iget v14, v3, Lfgp;->y:I

    .line 433
    .line 434
    sub-int v18, v18, v14

    .line 435
    .line 436
    sub-int v22, v22, v14

    .line 437
    .line 438
    iget v12, v0, Lfei;->k:I

    .line 439
    .line 440
    move/from16 v25, v5

    .line 441
    .line 442
    add-int/lit8 v5, v12, -0x1

    .line 443
    .line 444
    if-eqz v12, :cond_13

    .line 445
    .line 446
    if-eqz v5, :cond_e

    .line 447
    .line 448
    const/4 v12, 0x1

    .line 449
    if-eq v5, v12, :cond_d

    .line 450
    .line 451
    const/4 v12, 0x2

    .line 452
    if-eq v5, v12, :cond_c

    .line 453
    .line 454
    const/4 v12, 0x3

    .line 455
    if-eq v5, v12, :cond_d

    .line 456
    .line 457
    const/4 v12, 0x4

    .line 458
    if-eq v5, v12, :cond_c

    .line 459
    .line 460
    new-instance v0, Ljava/lang/RuntimeException;

    .line 461
    .line 462
    const/4 v1, 0x0

    .line 463
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 464
    .line 465
    .line 466
    throw v0

    .line 467
    :cond_c
    iget v5, v6, Landroid/graphics/Rect;->left:I

    .line 468
    .line 469
    sub-int v5, v18, v5

    .line 470
    .line 471
    goto :goto_6

    .line 472
    :cond_d
    iget v5, v6, Landroid/graphics/Rect;->right:I

    .line 473
    .line 474
    sub-int/2addr v5, v14

    .line 475
    :goto_6
    int-to-float v5, v5

    .line 476
    goto :goto_7

    .line 477
    :cond_e
    const v5, 0x7f7fffff    # Float.MAX_VALUE

    .line 478
    .line 479
    .line 480
    :goto_7
    iget v12, v0, Lfei;->k:I

    .line 481
    .line 482
    move/from16 v18, v5

    .line 483
    .line 484
    add-int/lit8 v5, v12, -0x1

    .line 485
    .line 486
    if-eqz v12, :cond_12

    .line 487
    .line 488
    if-eqz v5, :cond_11

    .line 489
    .line 490
    const/4 v12, 0x1

    .line 491
    if-eq v5, v12, :cond_10

    .line 492
    .line 493
    const/4 v12, 0x2

    .line 494
    if-eq v5, v12, :cond_10

    .line 495
    .line 496
    const/4 v12, 0x3

    .line 497
    if-eq v5, v12, :cond_f

    .line 498
    .line 499
    const/4 v12, 0x4

    .line 500
    if-eq v5, v12, :cond_f

    .line 501
    .line 502
    new-instance v0, Ljava/lang/RuntimeException;

    .line 503
    .line 504
    const/4 v1, 0x0

    .line 505
    invoke-direct {v0, v1, v1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 506
    .line 507
    .line 508
    throw v0

    .line 509
    :cond_f
    iget v5, v6, Landroid/graphics/Rect;->top:I

    .line 510
    .line 511
    sub-int v5, v22, v5

    .line 512
    .line 513
    goto :goto_8

    .line 514
    :cond_10
    iget v5, v6, Landroid/graphics/Rect;->bottom:I

    .line 515
    .line 516
    sub-int/2addr v5, v14

    .line 517
    :goto_8
    int-to-float v12, v5

    .line 518
    goto :goto_9

    .line 519
    :cond_11
    const v12, 0x7f7fffff    # Float.MAX_VALUE

    .line 520
    .line 521
    .line 522
    :goto_9
    cmpl-float v5, v18, v23

    .line 523
    .line 524
    if-lez v5, :cond_15

    .line 525
    .line 526
    cmpl-float v5, v12, v23

    .line 527
    .line 528
    if-lez v5, :cond_15

    .line 529
    .line 530
    div-float v5, v18, v25

    .line 531
    .line 532
    div-float/2addr v12, v9

    .line 533
    invoke-static {v5, v12}, Ljava/lang/Math;->min(FF)F

    .line 534
    .line 535
    .line 536
    move-result v5

    .line 537
    invoke-static {v13, v5}, Ljava/lang/Math;->min(FF)F

    .line 538
    .line 539
    .line 540
    move-result v13

    .line 541
    goto :goto_a

    .line 542
    :cond_12
    const/16 v21, 0x0

    .line 543
    .line 544
    throw v21

    .line 545
    :cond_13
    const/16 v21, 0x0

    .line 546
    .line 547
    throw v21

    .line 548
    :cond_14
    move/from16 v25, v5

    .line 549
    .line 550
    move/from16 v23, v14

    .line 551
    .line 552
    :cond_15
    :goto_a
    iget v5, v0, Lfei;->l:F

    .line 553
    .line 554
    invoke-static {v5, v13}, Ljava/lang/Math;->max(FF)F

    .line 555
    .line 556
    .line 557
    move-result v5

    .line 558
    mul-float v7, v7, v25

    .line 559
    .line 560
    mul-float/2addr v10, v9

    .line 561
    mul-float v12, v25, v25

    .line 562
    .line 563
    mul-float/2addr v9, v9

    .line 564
    add-float/2addr v7, v10

    .line 565
    add-float/2addr v12, v9

    .line 566
    div-float/2addr v7, v12

    .line 567
    add-float v7, v7, v20

    .line 568
    .line 569
    iget v9, v0, Lfei;->l:F

    .line 570
    .line 571
    invoke-static {v7, v9, v5}, Lbou;->q(FFF)F

    .line 572
    .line 573
    .line 574
    move-result v5

    .line 575
    iput v5, v0, Lfei;->c:F

    .line 576
    .line 577
    mul-float v5, v5, v25

    .line 578
    .line 579
    float-to-int v5, v5

    .line 580
    invoke-direct {v0, v5, v8}, Lfei;->h(ILandroid/view/ViewGroup$LayoutParams;)V

    .line 581
    .line 582
    .line 583
    invoke-virtual {v3}, Lfgp;->b()I

    .line 584
    .line 585
    .line 586
    move-result v5

    .line 587
    invoke-virtual {v3}, Lfgp;->a()I

    .line 588
    .line 589
    .line 590
    move-result v7

    .line 591
    iget v8, v0, Lfei;->k:I

    .line 592
    .line 593
    add-int/lit8 v9, v8, -0x1

    .line 594
    .line 595
    if-eqz v8, :cond_19

    .line 596
    .line 597
    const/4 v12, 0x1

    .line 598
    if-eq v9, v12, :cond_18

    .line 599
    .line 600
    const/4 v12, 0x2

    .line 601
    if-eq v9, v12, :cond_17

    .line 602
    .line 603
    const/4 v12, 0x3

    .line 604
    if-eq v9, v12, :cond_16

    .line 605
    .line 606
    const/4 v12, 0x4

    .line 607
    if-ne v9, v12, :cond_1d

    .line 608
    .line 609
    iget v5, v6, Landroid/graphics/Rect;->left:I

    .line 610
    .line 611
    iput v5, v3, Lfgp;->r:I

    .line 612
    .line 613
    iget v5, v6, Landroid/graphics/Rect;->top:I

    .line 614
    .line 615
    iput v5, v3, Lfgp;->s:I

    .line 616
    .line 617
    goto/16 :goto_b

    .line 618
    .line 619
    :cond_16
    iget v7, v6, Landroid/graphics/Rect;->right:I

    .line 620
    .line 621
    sub-int/2addr v7, v5

    .line 622
    iput v7, v3, Lfgp;->r:I

    .line 623
    .line 624
    iget v5, v6, Landroid/graphics/Rect;->top:I

    .line 625
    .line 626
    iput v5, v3, Lfgp;->s:I

    .line 627
    .line 628
    goto/16 :goto_b

    .line 629
    .line 630
    :cond_17
    iget v5, v6, Landroid/graphics/Rect;->left:I

    .line 631
    .line 632
    iput v5, v3, Lfgp;->r:I

    .line 633
    .line 634
    iget v5, v6, Landroid/graphics/Rect;->bottom:I

    .line 635
    .line 636
    sub-int/2addr v5, v7

    .line 637
    iput v5, v3, Lfgp;->s:I

    .line 638
    .line 639
    goto/16 :goto_b

    .line 640
    .line 641
    :cond_18
    iget v8, v6, Landroid/graphics/Rect;->right:I

    .line 642
    .line 643
    sub-int/2addr v8, v5

    .line 644
    iput v8, v3, Lfgp;->r:I

    .line 645
    .line 646
    iget v5, v6, Landroid/graphics/Rect;->bottom:I

    .line 647
    .line 648
    sub-int/2addr v5, v7

    .line 649
    iput v5, v3, Lfgp;->s:I

    .line 650
    .line 651
    goto/16 :goto_b

    .line 652
    .line 653
    :cond_19
    const/16 v21, 0x0

    .line 654
    .line 655
    throw v21

    .line 656
    :cond_1a
    const/16 v21, 0x0

    .line 657
    .line 658
    throw v21

    .line 659
    :cond_1b
    move/from16 v23, v14

    .line 660
    .line 661
    iget v5, v6, Landroid/graphics/Rect;->left:I

    .line 662
    .line 663
    int-to-float v5, v5

    .line 664
    iget v7, v0, Lfei;->d:F

    .line 665
    .line 666
    add-float/2addr v5, v7

    .line 667
    float-to-int v5, v5

    .line 668
    iput v5, v3, Lfgp;->r:I

    .line 669
    .line 670
    iget v5, v6, Landroid/graphics/Rect;->top:I

    .line 671
    .line 672
    int-to-float v5, v5

    .line 673
    iget v6, v0, Lfei;->e:F

    .line 674
    .line 675
    add-float/2addr v5, v6

    .line 676
    float-to-int v5, v5

    .line 677
    iput v5, v3, Lfgp;->s:I

    .line 678
    .line 679
    goto/16 :goto_b

    .line 680
    .line 681
    :cond_1c
    move/from16 v20, v10

    .line 682
    .line 683
    move/from16 v23, v14

    .line 684
    .line 685
    invoke-virtual {v4}, Landroid/util/SparseArray;->size()I

    .line 686
    .line 687
    .line 688
    move-result v5

    .line 689
    const/4 v12, 0x2

    .line 690
    if-lt v5, v12, :cond_1d

    .line 691
    .line 692
    const/4 v5, 0x0

    .line 693
    invoke-virtual {v2, v5}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 694
    .line 695
    .line 696
    move-result v6

    .line 697
    invoke-virtual {v4, v6}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 698
    .line 699
    .line 700
    move-result-object v6

    .line 701
    check-cast v6, Lfeh;

    .line 702
    .line 703
    const/4 v12, 0x1

    .line 704
    invoke-virtual {v2, v12}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 705
    .line 706
    .line 707
    move-result v7

    .line 708
    invoke-virtual {v4, v7}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 709
    .line 710
    .line 711
    move-result-object v7

    .line 712
    check-cast v7, Lfeh;

    .line 713
    .line 714
    invoke-virtual {v2, v5}, Landroid/view/MotionEvent;->getX(I)F

    .line 715
    .line 716
    .line 717
    move-result v9

    .line 718
    aget v10, v11, v5

    .line 719
    .line 720
    int-to-float v10, v10

    .line 721
    add-float/2addr v9, v10

    .line 722
    invoke-virtual {v2, v5}, Landroid/view/MotionEvent;->getY(I)F

    .line 723
    .line 724
    .line 725
    move-result v10

    .line 726
    aget v13, v11, v12

    .line 727
    .line 728
    int-to-float v13, v13

    .line 729
    add-float/2addr v10, v13

    .line 730
    invoke-virtual {v2, v12}, Landroid/view/MotionEvent;->getX(I)F

    .line 731
    .line 732
    .line 733
    move-result v13

    .line 734
    aget v14, v11, v5

    .line 735
    .line 736
    int-to-float v5, v14

    .line 737
    add-float/2addr v13, v5

    .line 738
    invoke-virtual {v2, v12}, Landroid/view/MotionEvent;->getY(I)F

    .line 739
    .line 740
    .line 741
    move-result v5

    .line 742
    aget v14, v11, v12

    .line 743
    .line 744
    int-to-float v12, v14

    .line 745
    add-float/2addr v5, v12

    .line 746
    iget-object v6, v6, Lfeh;->a:Landroid/graphics/PointF;

    .line 747
    .line 748
    iget v12, v6, Landroid/graphics/PointF;->x:F

    .line 749
    .line 750
    iget-object v7, v7, Lfeh;->a:Landroid/graphics/PointF;

    .line 751
    .line 752
    iget v14, v7, Landroid/graphics/PointF;->x:F

    .line 753
    .line 754
    sub-float/2addr v12, v14

    .line 755
    iget v14, v6, Landroid/graphics/PointF;->y:F

    .line 756
    .line 757
    move/from16 v16, v5

    .line 758
    .line 759
    iget v5, v7, Landroid/graphics/PointF;->y:F

    .line 760
    .line 761
    sub-float/2addr v14, v5

    .line 762
    move v5, v9

    .line 763
    move/from16 v18, v10

    .line 764
    .line 765
    float-to-double v9, v12

    .line 766
    move-object/from16 v22, v11

    .line 767
    .line 768
    float-to-double v11, v14

    .line 769
    invoke-static {v9, v10, v11, v12}, Ljava/lang/Math;->hypot(DD)D

    .line 770
    .line 771
    .line 772
    move-result-wide v9

    .line 773
    double-to-float v9, v9

    .line 774
    sub-float v10, v18, v16

    .line 775
    .line 776
    sub-float v11, v5, v13

    .line 777
    .line 778
    float-to-double v11, v11

    .line 779
    move v14, v9

    .line 780
    float-to-double v9, v10

    .line 781
    invoke-static {v11, v12, v9, v10}, Ljava/lang/Math;->hypot(DD)D

    .line 782
    .line 783
    .line 784
    move-result-wide v9

    .line 785
    double-to-float v9, v9

    .line 786
    iget v10, v0, Lfei;->c:F

    .line 787
    .line 788
    div-float/2addr v9, v14

    .line 789
    mul-float/2addr v9, v10

    .line 790
    iget v11, v0, Lfei;->l:F

    .line 791
    .line 792
    iget v12, v0, Lfei;->m:F

    .line 793
    .line 794
    invoke-static {v9, v11, v12}, Lbou;->q(FFF)F

    .line 795
    .line 796
    .line 797
    move-result v9

    .line 798
    div-float v10, v9, v10

    .line 799
    .line 800
    iput v9, v0, Lfei;->c:F

    .line 801
    .line 802
    iget-object v9, v0, Lfei;->b:Landroid/graphics/Rect;

    .line 803
    .line 804
    invoke-virtual {v9}, Landroid/graphics/Rect;->width()I

    .line 805
    .line 806
    .line 807
    move-result v11

    .line 808
    int-to-float v11, v11

    .line 809
    iget v12, v0, Lfei;->c:F

    .line 810
    .line 811
    mul-float/2addr v11, v12

    .line 812
    iget v12, v0, Lfei;->d:F

    .line 813
    .line 814
    sub-float v10, v20, v10

    .line 815
    .line 816
    iget v14, v6, Landroid/graphics/PointF;->x:F

    .line 817
    .line 818
    move/from16 v24, v5

    .line 819
    .line 820
    iget v5, v7, Landroid/graphics/PointF;->x:F

    .line 821
    .line 822
    add-float/2addr v14, v5

    .line 823
    const/16 v19, 0x0

    .line 824
    .line 825
    aget v5, v22, v19

    .line 826
    .line 827
    const/16 v17, 0x1

    .line 828
    .line 829
    shl-int/lit8 v5, v5, 0x1

    .line 830
    .line 831
    move/from16 v20, v10

    .line 832
    .line 833
    iget v10, v6, Landroid/graphics/PointF;->x:F

    .line 834
    .line 835
    add-float v13, v24, v13

    .line 836
    .line 837
    sub-float/2addr v13, v10

    .line 838
    iget v10, v7, Landroid/graphics/PointF;->x:F

    .line 839
    .line 840
    sub-float/2addr v13, v10

    .line 841
    int-to-float v5, v5

    .line 842
    sub-float/2addr v14, v5

    .line 843
    mul-float v10, v20, v14

    .line 844
    .line 845
    const/high16 v5, 0x40000000    # 2.0f

    .line 846
    .line 847
    div-float/2addr v10, v5

    .line 848
    div-float/2addr v13, v5

    .line 849
    add-float/2addr v10, v13

    .line 850
    add-float/2addr v12, v10

    .line 851
    iput v12, v0, Lfei;->d:F

    .line 852
    .line 853
    iget v10, v0, Lfei;->e:F

    .line 854
    .line 855
    iget v12, v6, Landroid/graphics/PointF;->y:F

    .line 856
    .line 857
    iget v13, v7, Landroid/graphics/PointF;->y:F

    .line 858
    .line 859
    add-float/2addr v12, v13

    .line 860
    const/16 v17, 0x1

    .line 861
    .line 862
    aget v13, v22, v17

    .line 863
    .line 864
    shl-int/lit8 v13, v13, 0x1

    .line 865
    .line 866
    iget v6, v6, Landroid/graphics/PointF;->y:F

    .line 867
    .line 868
    add-float v14, v18, v16

    .line 869
    .line 870
    sub-float/2addr v14, v6

    .line 871
    iget v6, v7, Landroid/graphics/PointF;->y:F

    .line 872
    .line 873
    sub-float/2addr v14, v6

    .line 874
    int-to-float v6, v13

    .line 875
    sub-float/2addr v12, v6

    .line 876
    mul-float v6, v20, v12

    .line 877
    .line 878
    div-float/2addr v6, v5

    .line 879
    div-float/2addr v14, v5

    .line 880
    add-float/2addr v6, v14

    .line 881
    add-float/2addr v10, v6

    .line 882
    iput v10, v0, Lfei;->e:F

    .line 883
    .line 884
    iget v5, v9, Landroid/graphics/Rect;->left:I

    .line 885
    .line 886
    int-to-float v5, v5

    .line 887
    iget v6, v0, Lfei;->d:F

    .line 888
    .line 889
    add-float/2addr v5, v6

    .line 890
    float-to-int v5, v5

    .line 891
    iput v5, v3, Lfgp;->r:I

    .line 892
    .line 893
    iget v5, v9, Landroid/graphics/Rect;->top:I

    .line 894
    .line 895
    int-to-float v5, v5

    .line 896
    iget v6, v0, Lfei;->e:F

    .line 897
    .line 898
    add-float/2addr v5, v6

    .line 899
    float-to-int v5, v5

    .line 900
    iput v5, v3, Lfgp;->s:I

    .line 901
    .line 902
    float-to-int v5, v11

    .line 903
    invoke-direct {v0, v5, v8}, Lfei;->h(ILandroid/view/ViewGroup$LayoutParams;)V

    .line 904
    .line 905
    .line 906
    goto :goto_c

    .line 907
    :cond_1d
    :goto_b
    move-object/from16 v22, v11

    .line 908
    .line 909
    :goto_c
    const/4 v5, 0x0

    .line 910
    :goto_d
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getPointerCount()I

    .line 911
    .line 912
    .line 913
    move-result v6

    .line 914
    if-ge v5, v6, :cond_1e

    .line 915
    .line 916
    invoke-virtual {v2, v5}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 917
    .line 918
    .line 919
    move-result v6

    .line 920
    invoke-virtual {v4, v6}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 921
    .line 922
    .line 923
    move-result-object v6

    .line 924
    check-cast v6, Lfeh;

    .line 925
    .line 926
    iget-object v6, v6, Lfeh;->a:Landroid/graphics/PointF;

    .line 927
    .line 928
    invoke-virtual {v2, v5}, Landroid/view/MotionEvent;->getX(I)F

    .line 929
    .line 930
    .line 931
    move-result v7

    .line 932
    const/4 v8, 0x0

    .line 933
    aget v9, v22, v8

    .line 934
    .line 935
    int-to-float v9, v9

    .line 936
    add-float/2addr v7, v9

    .line 937
    invoke-virtual {v2, v5}, Landroid/view/MotionEvent;->getY(I)F

    .line 938
    .line 939
    .line 940
    move-result v9

    .line 941
    const/4 v12, 0x1

    .line 942
    aget v10, v22, v12

    .line 943
    .line 944
    int-to-float v10, v10

    .line 945
    add-float/2addr v9, v10

    .line 946
    invoke-virtual {v6, v7, v9}, Landroid/graphics/PointF;->set(FF)V

    .line 947
    .line 948
    .line 949
    add-int/lit8 v5, v5, 0x1

    .line 950
    .line 951
    goto :goto_d

    .line 952
    :cond_1e
    const/4 v8, 0x0

    .line 953
    const/4 v12, 0x1

    .line 954
    invoke-virtual {v3, v8}, Lfgp;->t(Z)V

    .line 955
    .line 956
    .line 957
    iget-boolean v4, v0, Lfei;->f:Z

    .line 958
    .line 959
    if-nez v4, :cond_23

    .line 960
    .line 961
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getPointerCount()I

    .line 962
    .line 963
    .line 964
    move-result v4

    .line 965
    if-gt v4, v12, :cond_21

    .line 966
    .line 967
    iget v4, v0, Lfei;->k:I

    .line 968
    .line 969
    if-eq v4, v12, :cond_1f

    .line 970
    .line 971
    iget v4, v0, Lfei;->d:F

    .line 972
    .line 973
    float-to-double v4, v4

    .line 974
    iget v6, v0, Lfei;->e:F

    .line 975
    .line 976
    float-to-double v6, v6

    .line 977
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->hypot(DD)D

    .line 978
    .line 979
    .line 980
    move-result-wide v4

    .line 981
    const-wide/high16 v6, 0x4000000000000000L    # 2.0

    .line 982
    .line 983
    cmpl-double v4, v4, v6

    .line 984
    .line 985
    if-gtz v4, :cond_20

    .line 986
    .line 987
    :cond_1f
    iget v4, v0, Lfei;->d:F

    .line 988
    .line 989
    float-to-double v4, v4

    .line 990
    iget v6, v0, Lfei;->e:F

    .line 991
    .line 992
    float-to-double v6, v6

    .line 993
    invoke-static {v4, v5, v6, v7}, Ljava/lang/Math;->hypot(DD)D

    .line 994
    .line 995
    .line 996
    move-result-wide v4

    .line 997
    const-wide/high16 v6, 0x4024000000000000L    # 10.0

    .line 998
    .line 999
    cmpl-double v4, v4, v6

    .line 1000
    .line 1001
    if-lez v4, :cond_23

    .line 1002
    .line 1003
    :cond_20
    const/4 v12, 0x1

    .line 1004
    :cond_21
    iput-boolean v12, v0, Lfei;->f:Z

    .line 1005
    .line 1006
    const/4 v4, 0x0

    .line 1007
    invoke-virtual {v1, v4}, Landroid/view/View;->setOnClickListener(Landroid/view/View$OnClickListener;)V

    .line 1008
    .line 1009
    .line 1010
    goto :goto_e

    .line 1011
    :cond_22
    move/from16 v20, v10

    .line 1012
    .line 1013
    move/from16 v23, v14

    .line 1014
    .line 1015
    const/4 v12, 0x1

    .line 1016
    if-eq v7, v12, :cond_24

    .line 1017
    .line 1018
    const/4 v10, 0x3

    .line 1019
    if-eq v7, v10, :cond_24

    .line 1020
    .line 1021
    :cond_23
    :goto_e
    move/from16 v4, v23

    .line 1022
    .line 1023
    goto :goto_f

    .line 1024
    :cond_24
    move/from16 v4, v23

    .line 1025
    .line 1026
    iput v4, v0, Lfei;->d:F

    .line 1027
    .line 1028
    iput v4, v0, Lfei;->e:F

    .line 1029
    .line 1030
    move/from16 v5, v20

    .line 1031
    .line 1032
    iput v5, v0, Lfei;->c:F

    .line 1033
    .line 1034
    const-wide/16 v5, -0x1

    .line 1035
    .line 1036
    iput-wide v5, v0, Lfei;->h:J

    .line 1037
    .line 1038
    iput v12, v0, Lfei;->k:I

    .line 1039
    .line 1040
    iget-object v5, v0, Lfei;->a:Landroid/util/SparseArray;

    .line 1041
    .line 1042
    invoke-virtual {v5}, Landroid/util/SparseArray;->clear()V

    .line 1043
    .line 1044
    .line 1045
    new-instance v5, Leqe;

    .line 1046
    .line 1047
    const/4 v6, 0x6

    .line 1048
    const/4 v7, 0x0

    .line 1049
    invoke-direct {v5, v0, v1, v6, v7}, Leqe;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 1050
    .line 1051
    .line 1052
    const-wide/16 v6, 0x64

    .line 1053
    .line 1054
    invoke-virtual {v1, v5, v6, v7}, Landroid/view/View;->postDelayed(Ljava/lang/Runnable;J)Z

    .line 1055
    .line 1056
    .line 1057
    :goto_f
    invoke-static {}, Ltsh;->w()I

    .line 1058
    .line 1059
    .line 1060
    move-result v1

    .line 1061
    invoke-virtual {v3}, Lfgp;->b()I

    .line 1062
    .line 1063
    .line 1064
    move-result v5

    .line 1065
    iget v7, v3, Lfgp;->r:I

    .line 1066
    .line 1067
    div-int/lit8 v6, v5, 0x2

    .line 1068
    .line 1069
    add-int/2addr v6, v7

    .line 1070
    iget v13, v3, Lfgp;->y:I

    .line 1071
    .line 1072
    sub-int v8, v1, v5

    .line 1073
    .line 1074
    sub-int/2addr v8, v13

    .line 1075
    iget v9, v3, Lfgp;->L:I

    .line 1076
    .line 1077
    if-gez v6, :cond_25

    .line 1078
    .line 1079
    sub-int v8, v9, v5

    .line 1080
    .line 1081
    goto :goto_10

    .line 1082
    :cond_25
    if-le v6, v1, :cond_26

    .line 1083
    .line 1084
    sub-int v8, v1, v9

    .line 1085
    .line 1086
    :goto_10
    move v11, v8

    .line 1087
    move v12, v11

    .line 1088
    goto :goto_11

    .line 1089
    :cond_26
    move v12, v8

    .line 1090
    move v11, v13

    .line 1091
    :goto_11
    iget-object v6, v3, Lfgp;->D:Lfeg;

    .line 1092
    .line 1093
    iget v8, v3, Lfgp;->s:I

    .line 1094
    .line 1095
    invoke-static {}, Ltsh;->u()I

    .line 1096
    .line 1097
    .line 1098
    move-result v1

    .line 1099
    invoke-virtual {v3}, Lfgp;->a()I

    .line 1100
    .line 1101
    .line 1102
    move-result v5

    .line 1103
    sub-int/2addr v1, v5

    .line 1104
    iget v3, v3, Lfgp;->y:I

    .line 1105
    .line 1106
    sub-int v14, v1, v3

    .line 1107
    .line 1108
    iget-boolean v0, v0, Lfei;->f:Z

    .line 1109
    .line 1110
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 1111
    .line 1112
    .line 1113
    move-result v1

    .line 1114
    if-nez v1, :cond_27

    .line 1115
    .line 1116
    const/16 v17, 0x1

    .line 1117
    .line 1118
    xor-int/lit8 v15, v15, 0x1

    .line 1119
    .line 1120
    iput-boolean v15, v6, Lfeg;->f:Z

    .line 1121
    .line 1122
    goto :goto_12

    .line 1123
    :cond_27
    const/4 v3, 0x5

    .line 1124
    if-eq v1, v3, :cond_28

    .line 1125
    .line 1126
    if-eqz v15, :cond_29

    .line 1127
    .line 1128
    :cond_28
    const/4 v5, 0x0

    .line 1129
    iput-boolean v5, v6, Lfeg;->f:Z

    .line 1130
    .line 1131
    :cond_29
    :goto_12
    iget-boolean v3, v6, Lfeg;->f:Z

    .line 1132
    .line 1133
    if-nez v3, :cond_2a

    .line 1134
    .line 1135
    iget-object v3, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1136
    .line 1137
    if-eqz v3, :cond_2a

    .line 1138
    .line 1139
    invoke-virtual {v3}, Landroid/view/VelocityTracker;->recycle()V

    .line 1140
    .line 1141
    .line 1142
    const/4 v3, 0x0

    .line 1143
    iput-object v3, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1144
    .line 1145
    :cond_2a
    iget-boolean v3, v6, Lfeg;->f:Z

    .line 1146
    .line 1147
    if-eqz v3, :cond_2c

    .line 1148
    .line 1149
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getDownTime()J

    .line 1150
    .line 1151
    .line 1152
    move-result-wide v22

    .line 1153
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getEventTime()J

    .line 1154
    .line 1155
    .line 1156
    move-result-wide v24

    .line 1157
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getAction()I

    .line 1158
    .line 1159
    .line 1160
    move-result v26

    .line 1161
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getRawX()F

    .line 1162
    .line 1163
    .line 1164
    move-result v27

    .line 1165
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getRawY()F

    .line 1166
    .line 1167
    .line 1168
    move-result v28

    .line 1169
    invoke-virtual {v2}, Landroid/view/MotionEvent;->getMetaState()I

    .line 1170
    .line 1171
    .line 1172
    move-result v29

    .line 1173
    invoke-static/range {v22 .. v29}, Landroid/view/MotionEvent;->obtain(JJIFFI)Landroid/view/MotionEvent;

    .line 1174
    .line 1175
    .line 1176
    move-result-object v2

    .line 1177
    iget-object v3, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1178
    .line 1179
    if-nez v3, :cond_2b

    .line 1180
    .line 1181
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v3

    .line 1185
    iput-object v3, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1186
    .line 1187
    :cond_2b
    iget-object v3, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1188
    .line 1189
    invoke-virtual {v3, v2}, Landroid/view/VelocityTracker;->addMovement(Landroid/view/MotionEvent;)V

    .line 1190
    .line 1191
    .line 1192
    invoke-virtual {v2}, Landroid/view/MotionEvent;->recycle()V

    .line 1193
    .line 1194
    .line 1195
    :cond_2c
    if-nez v1, :cond_2d

    .line 1196
    .line 1197
    invoke-virtual {v6}, Lfeg;->a()V

    .line 1198
    .line 1199
    .line 1200
    goto :goto_13

    .line 1201
    :cond_2d
    const/4 v10, 0x1

    .line 1202
    if-eq v1, v10, :cond_2f

    .line 1203
    .line 1204
    const/4 v10, 0x3

    .line 1205
    if-eq v1, v10, :cond_2f

    .line 1206
    .line 1207
    :cond_2e
    :goto_13
    const/4 v5, 0x0

    .line 1208
    goto :goto_15

    .line 1209
    :cond_2f
    iget-object v1, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1210
    .line 1211
    if-eqz v1, :cond_30

    .line 1212
    .line 1213
    const/16 v2, 0x3e8

    .line 1214
    .line 1215
    invoke-virtual {v1, v2}, Landroid/view/VelocityTracker;->computeCurrentVelocity(I)V

    .line 1216
    .line 1217
    .line 1218
    iget-object v1, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1219
    .line 1220
    invoke-virtual {v1}, Landroid/view/VelocityTracker;->getXVelocity()F

    .line 1221
    .line 1222
    .line 1223
    move-result v1

    .line 1224
    iget-object v2, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1225
    .line 1226
    invoke-virtual {v2}, Landroid/view/VelocityTracker;->getYVelocity()F

    .line 1227
    .line 1228
    .line 1229
    move-result v2

    .line 1230
    iget-object v3, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1231
    .line 1232
    invoke-virtual {v3}, Landroid/view/VelocityTracker;->recycle()V

    .line 1233
    .line 1234
    .line 1235
    const/4 v3, 0x0

    .line 1236
    iput-object v3, v6, Lfeg;->d:Landroid/view/VelocityTracker;

    .line 1237
    .line 1238
    move v9, v1

    .line 1239
    move v10, v2

    .line 1240
    goto :goto_14

    .line 1241
    :cond_30
    move v9, v4

    .line 1242
    move v10, v9

    .line 1243
    :goto_14
    if-eqz v0, :cond_31

    .line 1244
    .line 1245
    invoke-virtual/range {v6 .. v14}, Lfeg;->b(IIFFIIII)V

    .line 1246
    .line 1247
    .line 1248
    :cond_31
    const/4 v5, 0x0

    .line 1249
    iput-boolean v5, v6, Lfeg;->f:Z

    .line 1250
    .line 1251
    :cond_32
    :goto_15
    return v5
.end method
