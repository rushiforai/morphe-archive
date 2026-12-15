.class public final Lmg;
.super Ljz;
.source "PG"

# interfaces
.implements Lkf;


# instance fields
.field private A:Lmc;

.field private final B:Lkh;

.field public final a:Ljava/util/List;

.field public b:Lku;

.field public c:F

.field public d:F

.field public e:F

.field public f:F

.field public g:F

.field public h:F

.field public i:I

.field public final j:Lmb;

.field public k:I

.field public final l:Ljava/util/List;

.field public m:Landroid/support/v7/widget/RecyclerView;

.field public final n:Ljava/lang/Runnable;

.field public o:Landroid/view/VelocityTracker;

.field p:Landroid/view/View;

.field public q:Landroid/view/GestureDetector;

.field public r:Landroid/graphics/Rect;

.field public s:J

.field private final t:[F

.field private u:F

.field private v:F

.field private w:I

.field private x:I

.field private y:Ljava/util/List;

.field private z:Ljava/util/List;


# direct methods
.method public constructor <init>(Lmb;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljz;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lmg;->a:Ljava/util/List;

    .line 10
    .line 11
    const/4 v0, 0x2

    .line 12
    new-array v0, v0, [F

    .line 13
    .line 14
    iput-object v0, p0, Lmg;->t:[F

    .line 15
    .line 16
    const/4 v0, 0x0

    .line 17
    iput-object v0, p0, Lmg;->b:Lku;

    .line 18
    .line 19
    const/4 v1, -0x1

    .line 20
    iput v1, p0, Lmg;->i:I

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    iput v1, p0, Lmg;->w:I

    .line 24
    .line 25
    new-instance v1, Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v1, p0, Lmg;->l:Ljava/util/List;

    .line 31
    .line 32
    new-instance v1, Lan;

    .line 33
    .line 34
    const/16 v2, 0x14

    .line 35
    .line 36
    invoke-direct {v1, p0, v2, v0}, Lan;-><init>(Ljava/lang/Object;I[B)V

    .line 37
    .line 38
    .line 39
    iput-object v1, p0, Lmg;->n:Ljava/lang/Runnable;

    .line 40
    .line 41
    iput-object v0, p0, Lmg;->p:Landroid/view/View;

    .line 42
    .line 43
    new-instance v0, Ljgy;

    .line 44
    .line 45
    const/4 v1, 0x1

    .line 46
    invoke-direct {v0, p0, v1}, Ljgy;-><init>(Lmg;I)V

    .line 47
    .line 48
    .line 49
    iput-object v0, p0, Lmg;->B:Lkh;

    .line 50
    .line 51
    iput-object p1, p0, Lmg;->j:Lmb;

    .line 52
    .line 53
    return-void
.end method

.method private final ae([F)V
    .locals 3

    .line 1
    iget v0, p0, Lmg;->k:I

    .line 2
    .line 3
    and-int/lit8 v0, v0, 0xc

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget v0, p0, Lmg;->g:F

    .line 9
    .line 10
    iget v2, p0, Lmg;->e:F

    .line 11
    .line 12
    add-float/2addr v0, v2

    .line 13
    iget-object v2, p0, Lmg;->b:Lku;

    .line 14
    .line 15
    iget-object v2, v2, Lku;->a:Landroid/view/View;

    .line 16
    .line 17
    invoke-virtual {v2}, Landroid/view/View;->getLeft()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    int-to-float v2, v2

    .line 22
    sub-float/2addr v0, v2

    .line 23
    aput v0, p1, v1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    iget-object v0, p0, Lmg;->b:Lku;

    .line 27
    .line 28
    iget-object v0, v0, Lku;->a:Landroid/view/View;

    .line 29
    .line 30
    invoke-virtual {v0}, Landroid/view/View;->getTranslationX()F

    .line 31
    .line 32
    .line 33
    move-result v0

    .line 34
    aput v0, p1, v1

    .line 35
    .line 36
    :goto_0
    iget v0, p0, Lmg;->k:I

    .line 37
    .line 38
    and-int/lit8 v0, v0, 0x3

    .line 39
    .line 40
    const/4 v1, 0x1

    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    iget v0, p0, Lmg;->h:F

    .line 44
    .line 45
    iget v2, p0, Lmg;->f:F

    .line 46
    .line 47
    add-float/2addr v0, v2

    .line 48
    iget-object p0, p0, Lmg;->b:Lku;

    .line 49
    .line 50
    iget-object p0, p0, Lku;->a:Landroid/view/View;

    .line 51
    .line 52
    invoke-virtual {p0}, Landroid/view/View;->getTop()I

    .line 53
    .line 54
    .line 55
    move-result p0

    .line 56
    int-to-float p0, p0

    .line 57
    sub-float/2addr v0, p0

    .line 58
    aput v0, p1, v1

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_1
    iget-object p0, p0, Lmg;->b:Lku;

    .line 62
    .line 63
    iget-object p0, p0, Lku;->a:Landroid/view/View;

    .line 64
    .line 65
    invoke-virtual {p0}, Landroid/view/View;->getTranslationY()F

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    aput p0, p1, v1

    .line 70
    .line 71
    :goto_1
    return-void
.end method

.method private final af()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/VelocityTracker;->recycle()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method private static ag(Landroid/view/View;FFFF)Z
    .locals 1

    .line 1
    cmpl-float v0, p1, p3

    .line 2
    .line 3
    if-ltz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getWidth()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    int-to-float v0, v0

    .line 10
    add-float/2addr p3, v0

    .line 11
    cmpg-float p1, p1, p3

    .line 12
    .line 13
    if-gtz p1, :cond_0

    .line 14
    .line 15
    cmpl-float p1, p2, p4

    .line 16
    .line 17
    if-ltz p1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p0}, Landroid/view/View;->getHeight()I

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    int-to-float p0, p0

    .line 24
    add-float/2addr p4, p0

    .line 25
    cmpg-float p0, p2, p4

    .line 26
    .line 27
    if-gtz p0, :cond_0

    .line 28
    .line 29
    const/4 p0, 0x1

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    const/4 p0, 0x0

    .line 32
    :goto_0
    return p0
.end method

.method private final ah(I)I
    .locals 7

    .line 1
    and-int/lit8 v0, p1, 0xc

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget v0, p0, Lmg;->e:F

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    cmpl-float v0, v0, v1

    .line 9
    .line 10
    const/16 v2, 0x8

    .line 11
    .line 12
    const/4 v3, 0x4

    .line 13
    if-lez v0, :cond_0

    .line 14
    .line 15
    move v0, v2

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    move v0, v3

    .line 18
    :goto_0
    iget-object v4, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 19
    .line 20
    if-eqz v4, :cond_2

    .line 21
    .line 22
    iget v5, p0, Lmg;->i:I

    .line 23
    .line 24
    if-ltz v5, :cond_2

    .line 25
    .line 26
    const/16 v5, 0x3e8

    .line 27
    .line 28
    iget v6, p0, Lmg;->v:F

    .line 29
    .line 30
    invoke-virtual {v4, v5, v6}, Landroid/view/VelocityTracker;->computeCurrentVelocity(IF)V

    .line 31
    .line 32
    .line 33
    iget-object v4, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 34
    .line 35
    iget v5, p0, Lmg;->i:I

    .line 36
    .line 37
    invoke-virtual {v4, v5}, Landroid/view/VelocityTracker;->getXVelocity(I)F

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    iget-object v5, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 42
    .line 43
    iget v6, p0, Lmg;->i:I

    .line 44
    .line 45
    invoke-virtual {v5, v6}, Landroid/view/VelocityTracker;->getYVelocity(I)F

    .line 46
    .line 47
    .line 48
    move-result v5

    .line 49
    cmpl-float v1, v4, v1

    .line 50
    .line 51
    if-gtz v1, :cond_1

    .line 52
    .line 53
    move v2, v3

    .line 54
    :cond_1
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 55
    .line 56
    .line 57
    move-result v1

    .line 58
    and-int v3, v2, p1

    .line 59
    .line 60
    if-eqz v3, :cond_2

    .line 61
    .line 62
    if-ne v0, v2, :cond_2

    .line 63
    .line 64
    iget v3, p0, Lmg;->u:F

    .line 65
    .line 66
    cmpl-float v3, v1, v3

    .line 67
    .line 68
    if-ltz v3, :cond_2

    .line 69
    .line 70
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 71
    .line 72
    .line 73
    move-result v3

    .line 74
    cmpl-float v1, v1, v3

    .line 75
    .line 76
    if-lez v1, :cond_2

    .line 77
    .line 78
    move v0, v2

    .line 79
    goto :goto_1

    .line 80
    :cond_2
    iget-object v1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 81
    .line 82
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 83
    .line 84
    .line 85
    move-result v1

    .line 86
    int-to-float v1, v1

    .line 87
    and-int/2addr p1, v0

    .line 88
    if-eqz p1, :cond_3

    .line 89
    .line 90
    const/high16 p1, 0x3f000000    # 0.5f

    .line 91
    .line 92
    mul-float/2addr v1, p1

    .line 93
    iget p0, p0, Lmg;->e:F

    .line 94
    .line 95
    invoke-static {p0}, Ljava/lang/Math;->abs(F)F

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    cmpl-float p0, p0, v1

    .line 100
    .line 101
    if-gtz p0, :cond_4

    .line 102
    .line 103
    :cond_3
    const/4 v0, 0x0

    .line 104
    :cond_4
    :goto_1
    return v0
.end method

.method private final ai(I)I
    .locals 7

    .line 1
    and-int/lit8 v0, p1, 0x3

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    iget v0, p0, Lmg;->f:F

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    cmpl-float v0, v0, v1

    .line 9
    .line 10
    const/4 v2, 0x2

    .line 11
    const/4 v3, 0x1

    .line 12
    if-lez v0, :cond_0

    .line 13
    .line 14
    move v0, v2

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    move v0, v3

    .line 17
    :goto_0
    iget-object v4, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 18
    .line 19
    if-eqz v4, :cond_2

    .line 20
    .line 21
    iget v5, p0, Lmg;->i:I

    .line 22
    .line 23
    if-ltz v5, :cond_2

    .line 24
    .line 25
    const/16 v5, 0x3e8

    .line 26
    .line 27
    iget v6, p0, Lmg;->v:F

    .line 28
    .line 29
    invoke-virtual {v4, v5, v6}, Landroid/view/VelocityTracker;->computeCurrentVelocity(IF)V

    .line 30
    .line 31
    .line 32
    iget-object v4, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 33
    .line 34
    iget v5, p0, Lmg;->i:I

    .line 35
    .line 36
    invoke-virtual {v4, v5}, Landroid/view/VelocityTracker;->getXVelocity(I)F

    .line 37
    .line 38
    .line 39
    move-result v4

    .line 40
    iget-object v5, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 41
    .line 42
    iget v6, p0, Lmg;->i:I

    .line 43
    .line 44
    invoke-virtual {v5, v6}, Landroid/view/VelocityTracker;->getYVelocity(I)F

    .line 45
    .line 46
    .line 47
    move-result v5

    .line 48
    cmpl-float v1, v5, v1

    .line 49
    .line 50
    if-gtz v1, :cond_1

    .line 51
    .line 52
    move v2, v3

    .line 53
    :cond_1
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    and-int v3, v2, p1

    .line 58
    .line 59
    if-eqz v3, :cond_2

    .line 60
    .line 61
    if-ne v2, v0, :cond_2

    .line 62
    .line 63
    iget v3, p0, Lmg;->u:F

    .line 64
    .line 65
    cmpl-float v3, v1, v3

    .line 66
    .line 67
    if-ltz v3, :cond_2

    .line 68
    .line 69
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    cmpl-float v1, v1, v3

    .line 74
    .line 75
    if-lez v1, :cond_2

    .line 76
    .line 77
    move v0, v2

    .line 78
    goto :goto_1

    .line 79
    :cond_2
    iget-object v1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 80
    .line 81
    invoke-virtual {v1}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 82
    .line 83
    .line 84
    move-result v1

    .line 85
    int-to-float v1, v1

    .line 86
    and-int/2addr p1, v0

    .line 87
    if-eqz p1, :cond_3

    .line 88
    .line 89
    const/high16 p1, 0x3f000000    # 0.5f

    .line 90
    .line 91
    mul-float/2addr v1, p1

    .line 92
    iget p0, p0, Lmg;->f:F

    .line 93
    .line 94
    invoke-static {p0}, Ljava/lang/Math;->abs(F)F

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    cmpl-float p0, p0, v1

    .line 99
    .line 100
    if-gtz p0, :cond_4

    .line 101
    .line 102
    :cond_3
    const/4 v0, 0x0

    .line 103
    :cond_4
    :goto_1
    return v0
.end method


# virtual methods
.method public final a(Landroid/graphics/Rect;Landroid/view/View;Landroid/support/v7/widget/RecyclerView;Lkr;)V
    .locals 0

    .line 1
    invoke-virtual {p1}, Landroid/graphics/Rect;->setEmpty()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final ab(Lku;I)V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v10, p1

    .line 4
    .line 5
    move/from16 v11, p2

    .line 6
    .line 7
    iget-object v0, v1, Lmg;->b:Lku;

    .line 8
    .line 9
    if-ne v10, v0, :cond_0

    .line 10
    .line 11
    iget v0, v1, Lmg;->w:I

    .line 12
    .line 13
    if-eq v11, v0, :cond_13

    .line 14
    .line 15
    :cond_0
    const-wide/high16 v2, -0x8000000000000000L

    .line 16
    .line 17
    iput-wide v2, v1, Lmg;->s:J

    .line 18
    .line 19
    iget v3, v1, Lmg;->w:I

    .line 20
    .line 21
    const/4 v12, 0x1

    .line 22
    invoke-virtual {v1, v10, v12}, Lmg;->h(Lku;Z)V

    .line 23
    .line 24
    .line 25
    iput v11, v1, Lmg;->w:I

    .line 26
    .line 27
    const/4 v13, 0x2

    .line 28
    if-ne v11, v13, :cond_2

    .line 29
    .line 30
    if-eqz v10, :cond_1

    .line 31
    .line 32
    iget-object v0, v10, Lku;->a:Landroid/view/View;

    .line 33
    .line 34
    iput-object v0, v1, Lmg;->p:Landroid/view/View;

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 38
    .line 39
    const-string v1, "Must pass a ViewHolder when dragging"

    .line 40
    .line 41
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    throw v0

    .line 45
    :cond_2
    :goto_0
    shl-int/lit8 v0, v11, 0x3

    .line 46
    .line 47
    const/16 v14, 0x8

    .line 48
    .line 49
    add-int/2addr v0, v14

    .line 50
    shl-int v15, v12, v0

    .line 51
    .line 52
    iget-object v2, v1, Lmg;->b:Lku;

    .line 53
    .line 54
    const/4 v0, 0x0

    .line 55
    if-eqz v2, :cond_e

    .line 56
    .line 57
    iget-object v4, v2, Lku;->a:Landroid/view/View;

    .line 58
    .line 59
    invoke-virtual {v4}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 60
    .line 61
    .line 62
    move-result-object v5

    .line 63
    if-eqz v5, :cond_d

    .line 64
    .line 65
    if-eq v3, v13, :cond_6

    .line 66
    .line 67
    iget v4, v1, Lmg;->w:I

    .line 68
    .line 69
    if-eq v4, v13, :cond_6

    .line 70
    .line 71
    iget-object v4, v1, Lmg;->j:Lmb;

    .line 72
    .line 73
    iget-object v5, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 74
    .line 75
    invoke-virtual {v4, v5, v2}, Lmb;->c(Landroid/support/v7/widget/RecyclerView;Lku;)I

    .line 76
    .line 77
    .line 78
    move-result v4

    .line 79
    iget-object v5, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 80
    .line 81
    invoke-virtual {v5}, Landroid/support/v7/widget/RecyclerView;->getLayoutDirection()I

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    invoke-static {v4, v5}, Lmb;->n(II)I

    .line 86
    .line 87
    .line 88
    move-result v5

    .line 89
    shr-int/2addr v5, v14

    .line 90
    and-int/lit16 v5, v5, 0xff

    .line 91
    .line 92
    if-eqz v5, :cond_6

    .line 93
    .line 94
    shr-int/2addr v4, v14

    .line 95
    and-int/lit16 v4, v4, 0xff

    .line 96
    .line 97
    iget v6, v1, Lmg;->e:F

    .line 98
    .line 99
    invoke-static {v6}, Ljava/lang/Math;->abs(F)F

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    iget v7, v1, Lmg;->f:F

    .line 104
    .line 105
    invoke-static {v7}, Ljava/lang/Math;->abs(F)F

    .line 106
    .line 107
    .line 108
    move-result v7

    .line 109
    cmpl-float v6, v6, v7

    .line 110
    .line 111
    if-lez v6, :cond_4

    .line 112
    .line 113
    invoke-direct {v1, v5}, Lmg;->ah(I)I

    .line 114
    .line 115
    .line 116
    move-result v6

    .line 117
    if-lez v6, :cond_3

    .line 118
    .line 119
    and-int/2addr v4, v6

    .line 120
    if-nez v4, :cond_5

    .line 121
    .line 122
    iget-object v4, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 123
    .line 124
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getLayoutDirection()I

    .line 125
    .line 126
    .line 127
    move-result v4

    .line 128
    invoke-static {v6, v4}, Lmb;->a(II)I

    .line 129
    .line 130
    .line 131
    move-result v6

    .line 132
    goto :goto_1

    .line 133
    :cond_3
    invoke-direct {v1, v5}, Lmg;->ai(I)I

    .line 134
    .line 135
    .line 136
    move-result v6

    .line 137
    if-gtz v6, :cond_5

    .line 138
    .line 139
    goto :goto_2

    .line 140
    :cond_4
    invoke-direct {v1, v5}, Lmg;->ai(I)I

    .line 141
    .line 142
    .line 143
    move-result v6

    .line 144
    if-gtz v6, :cond_5

    .line 145
    .line 146
    invoke-direct {v1, v5}, Lmg;->ah(I)I

    .line 147
    .line 148
    .line 149
    move-result v6

    .line 150
    if-lez v6, :cond_6

    .line 151
    .line 152
    and-int/2addr v4, v6

    .line 153
    if-nez v4, :cond_5

    .line 154
    .line 155
    iget-object v4, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 156
    .line 157
    invoke-virtual {v4}, Landroid/support/v7/widget/RecyclerView;->getLayoutDirection()I

    .line 158
    .line 159
    .line 160
    move-result v4

    .line 161
    invoke-static {v6, v4}, Lmb;->a(II)I

    .line 162
    .line 163
    .line 164
    move-result v6

    .line 165
    :cond_5
    :goto_1
    move v8, v6

    .line 166
    goto :goto_3

    .line 167
    :cond_6
    :goto_2
    move v8, v0

    .line 168
    :goto_3
    invoke-direct {v1}, Lmg;->af()V

    .line 169
    .line 170
    .line 171
    const/4 v4, 0x4

    .line 172
    const/4 v5, 0x0

    .line 173
    if-eq v8, v12, :cond_8

    .line 174
    .line 175
    if-eq v8, v13, :cond_8

    .line 176
    .line 177
    if-eq v8, v4, :cond_7

    .line 178
    .line 179
    if-eq v8, v14, :cond_7

    .line 180
    .line 181
    const/16 v6, 0x10

    .line 182
    .line 183
    if-eq v8, v6, :cond_7

    .line 184
    .line 185
    const/16 v6, 0x20

    .line 186
    .line 187
    if-eq v8, v6, :cond_7

    .line 188
    .line 189
    move v6, v5

    .line 190
    move v7, v6

    .line 191
    goto :goto_4

    .line 192
    :cond_7
    iget v6, v1, Lmg;->e:F

    .line 193
    .line 194
    invoke-static {v6}, Ljava/lang/Math;->signum(F)F

    .line 195
    .line 196
    .line 197
    move-result v6

    .line 198
    iget-object v7, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 199
    .line 200
    invoke-virtual {v7}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 201
    .line 202
    .line 203
    move-result v7

    .line 204
    int-to-float v7, v7

    .line 205
    mul-float/2addr v6, v7

    .line 206
    move v7, v5

    .line 207
    goto :goto_4

    .line 208
    :cond_8
    iget v6, v1, Lmg;->f:F

    .line 209
    .line 210
    invoke-static {v6}, Ljava/lang/Math;->signum(F)F

    .line 211
    .line 212
    .line 213
    move-result v6

    .line 214
    iget-object v7, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 215
    .line 216
    invoke-virtual {v7}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 217
    .line 218
    .line 219
    move-result v7

    .line 220
    int-to-float v7, v7

    .line 221
    mul-float/2addr v6, v7

    .line 222
    move v7, v6

    .line 223
    move v6, v5

    .line 224
    :goto_4
    if-ne v3, v13, :cond_9

    .line 225
    .line 226
    move v4, v14

    .line 227
    goto :goto_5

    .line 228
    :cond_9
    if-lez v8, :cond_a

    .line 229
    .line 230
    move v4, v13

    .line 231
    :cond_a
    :goto_5
    iget-object v5, v1, Lmg;->t:[F

    .line 232
    .line 233
    invoke-direct {v1, v5}, Lmg;->ae([F)V

    .line 234
    .line 235
    .line 236
    move v9, v4

    .line 237
    aget v4, v5, v0

    .line 238
    .line 239
    aget v5, v5, v12

    .line 240
    .line 241
    move/from16 v16, v0

    .line 242
    .line 243
    new-instance v0, Lma;

    .line 244
    .line 245
    move/from16 v17, v9

    .line 246
    .line 247
    move-object v9, v2

    .line 248
    move/from16 v12, v16

    .line 249
    .line 250
    move/from16 v13, v17

    .line 251
    .line 252
    invoke-direct/range {v0 .. v9}, Lma;-><init>(Lmg;Lku;IFFFFILku;)V

    .line 253
    .line 254
    .line 255
    iget-object v2, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 256
    .line 257
    iget-object v2, v2, Landroid/support/v7/widget/RecyclerView;->B:Lka;

    .line 258
    .line 259
    const-wide/16 v3, 0xfa

    .line 260
    .line 261
    if-nez v2, :cond_b

    .line 262
    .line 263
    if-ne v13, v14, :cond_c

    .line 264
    .line 265
    const-wide/16 v3, 0xc8

    .line 266
    .line 267
    goto :goto_6

    .line 268
    :cond_b
    if-eq v13, v14, :cond_c

    .line 269
    .line 270
    const-wide/16 v3, 0x78

    .line 271
    .line 272
    :cond_c
    :goto_6
    iget-object v2, v0, Lme;->j:Landroid/animation/ValueAnimator;

    .line 273
    .line 274
    invoke-virtual {v2, v3, v4}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 275
    .line 276
    .line 277
    iget-object v3, v1, Lmg;->l:Ljava/util/List;

    .line 278
    .line 279
    invoke-interface {v3, v0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 280
    .line 281
    .line 282
    iget-object v0, v0, Lme;->h:Lku;

    .line 283
    .line 284
    invoke-virtual {v0, v12}, Lku;->n(Z)V

    .line 285
    .line 286
    .line 287
    invoke-virtual {v2}, Landroid/animation/ValueAnimator;->start()V

    .line 288
    .line 289
    .line 290
    const/4 v0, 0x1

    .line 291
    goto :goto_7

    .line 292
    :cond_d
    move v12, v0

    .line 293
    invoke-virtual {v1, v4}, Lmg;->l(Landroid/view/View;)V

    .line 294
    .line 295
    .line 296
    iget-object v0, v1, Lmg;->j:Lmb;

    .line 297
    .line 298
    iget-object v3, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 299
    .line 300
    invoke-virtual {v0, v3, v2}, Lmb;->d(Landroid/support/v7/widget/RecyclerView;Lku;)V

    .line 301
    .line 302
    .line 303
    move v0, v12

    .line 304
    :goto_7
    const/4 v2, 0x0

    .line 305
    iput-object v2, v1, Lmg;->b:Lku;

    .line 306
    .line 307
    goto :goto_8

    .line 308
    :cond_e
    move v12, v0

    .line 309
    :goto_8
    if-eqz v10, :cond_f

    .line 310
    .line 311
    add-int/lit8 v15, v15, -0x1

    .line 312
    .line 313
    iget-object v2, v1, Lmg;->j:Lmb;

    .line 314
    .line 315
    iget-object v3, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 316
    .line 317
    invoke-virtual {v2, v3, v10}, Lmb;->b(Landroid/support/v7/widget/RecyclerView;Lku;)I

    .line 318
    .line 319
    .line 320
    move-result v2

    .line 321
    and-int/2addr v2, v15

    .line 322
    iget v3, v1, Lmg;->w:I

    .line 323
    .line 324
    shl-int/lit8 v3, v3, 0x3

    .line 325
    .line 326
    shr-int/2addr v2, v3

    .line 327
    iput v2, v1, Lmg;->k:I

    .line 328
    .line 329
    iget-object v2, v10, Lku;->a:Landroid/view/View;

    .line 330
    .line 331
    invoke-virtual {v2}, Landroid/view/View;->getLeft()I

    .line 332
    .line 333
    .line 334
    move-result v3

    .line 335
    int-to-float v3, v3

    .line 336
    iput v3, v1, Lmg;->g:F

    .line 337
    .line 338
    invoke-virtual {v2}, Landroid/view/View;->getTop()I

    .line 339
    .line 340
    .line 341
    move-result v2

    .line 342
    int-to-float v2, v2

    .line 343
    iput v2, v1, Lmg;->h:F

    .line 344
    .line 345
    iput-object v10, v1, Lmg;->b:Lku;

    .line 346
    .line 347
    const/4 v2, 0x2

    .line 348
    if-ne v11, v2, :cond_f

    .line 349
    .line 350
    iget-object v2, v10, Lku;->a:Landroid/view/View;

    .line 351
    .line 352
    invoke-virtual {v2, v12}, Landroid/view/View;->performHapticFeedback(I)Z

    .line 353
    .line 354
    .line 355
    :cond_f
    iget-object v2, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 356
    .line 357
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->getParent()Landroid/view/ViewParent;

    .line 358
    .line 359
    .line 360
    move-result-object v2

    .line 361
    if-eqz v2, :cond_11

    .line 362
    .line 363
    iget-object v3, v1, Lmg;->b:Lku;

    .line 364
    .line 365
    if-eqz v3, :cond_10

    .line 366
    .line 367
    const/4 v12, 0x1

    .line 368
    :cond_10
    invoke-interface {v2, v12}, Landroid/view/ViewParent;->requestDisallowInterceptTouchEvent(Z)V

    .line 369
    .line 370
    .line 371
    :cond_11
    if-nez v0, :cond_12

    .line 372
    .line 373
    iget-object v0, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 374
    .line 375
    iget-object v0, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 376
    .line 377
    invoke-virtual {v0}, Lkd;->bl()V

    .line 378
    .line 379
    .line 380
    :cond_12
    iget-object v0, v1, Lmg;->j:Lmb;

    .line 381
    .line 382
    iget-object v2, v1, Lmg;->b:Lku;

    .line 383
    .line 384
    iget v3, v1, Lmg;->w:I

    .line 385
    .line 386
    invoke-virtual {v0, v2, v3}, Lmb;->f(Lku;I)V

    .line 387
    .line 388
    .line 389
    iget-object v0, v1, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 390
    .line 391
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 392
    .line 393
    .line 394
    :cond_13
    return-void
.end method

.method public final ac(Lku;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lmg;->j:Lmb;

    .line 2
    .line 3
    iget-object v1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 4
    .line 5
    invoke-virtual {v0, v1, p1}, Lmb;->g(Landroid/support/v7/widget/RecyclerView;Lku;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const-string v1, "ItemTouchHelper"

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    const-string p0, "Start drag has been called but dragging is not enabled"

    .line 14
    .line 15
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    iget-object v0, p1, Lku;->a:Landroid/view/View;

    .line 20
    .line 21
    invoke-virtual {v0}, Landroid/view/View;->getParent()Landroid/view/ViewParent;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iget-object v2, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 26
    .line 27
    if-eq v0, v2, :cond_1

    .line 28
    .line 29
    const-string p0, "Start drag has been called with a view holder which is not a child of the RecyclerView which is controlled by this ItemTouchHelper."

    .line 30
    .line 31
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    invoke-virtual {p0}, Lmg;->k()V

    .line 36
    .line 37
    .line 38
    const/4 v0, 0x0

    .line 39
    iput v0, p0, Lmg;->f:F

    .line 40
    .line 41
    iput v0, p0, Lmg;->e:F

    .line 42
    .line 43
    const/4 v0, 0x2

    .line 44
    invoke-virtual {p0, p1, v0}, Lmg;->ab(Lku;I)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method public final ad(Landroid/view/MotionEvent;II)V
    .locals 1

    .line 1
    invoke-virtual {p1, p3}, Landroid/view/MotionEvent;->getX(I)F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1, p3}, Landroid/view/MotionEvent;->getY(I)F

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    iget p3, p0, Lmg;->c:F

    .line 10
    .line 11
    sub-float/2addr v0, p3

    .line 12
    iput v0, p0, Lmg;->e:F

    .line 13
    .line 14
    iget p3, p0, Lmg;->d:F

    .line 15
    .line 16
    sub-float/2addr p1, p3

    .line 17
    iput p1, p0, Lmg;->f:F

    .line 18
    .line 19
    and-int/lit8 p1, p2, 0x4

    .line 20
    .line 21
    const/4 p3, 0x0

    .line 22
    if-nez p1, :cond_0

    .line 23
    .line 24
    invoke-static {p3, v0}, Ljava/lang/Math;->max(FF)F

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    iput v0, p0, Lmg;->e:F

    .line 29
    .line 30
    :cond_0
    and-int/lit8 p1, p2, 0x8

    .line 31
    .line 32
    if-nez p1, :cond_1

    .line 33
    .line 34
    invoke-static {p3, v0}, Ljava/lang/Math;->min(FF)F

    .line 35
    .line 36
    .line 37
    move-result p1

    .line 38
    iput p1, p0, Lmg;->e:F

    .line 39
    .line 40
    :cond_1
    and-int/lit8 p1, p2, 0x1

    .line 41
    .line 42
    if-nez p1, :cond_2

    .line 43
    .line 44
    iget p1, p0, Lmg;->f:F

    .line 45
    .line 46
    invoke-static {p3, p1}, Ljava/lang/Math;->max(FF)F

    .line 47
    .line 48
    .line 49
    move-result p1

    .line 50
    iput p1, p0, Lmg;->f:F

    .line 51
    .line 52
    :cond_2
    and-int/lit8 p2, p2, 0x2

    .line 53
    .line 54
    if-nez p2, :cond_3

    .line 55
    .line 56
    iget p1, p0, Lmg;->f:F

    .line 57
    .line 58
    invoke-static {p3, p1}, Ljava/lang/Math;->min(FF)F

    .line 59
    .line 60
    .line 61
    move-result p1

    .line 62
    iput p1, p0, Lmg;->f:F

    .line 63
    .line 64
    :cond_3
    return-void
.end method

.method public final b(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lmg;->b:Lku;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v1, v0, Lmg;->t:[F

    .line 9
    .line 10
    invoke-direct {v0, v1}, Lmg;->ae([F)V

    .line 11
    .line 12
    .line 13
    aget v3, v1, v2

    .line 14
    .line 15
    const/4 v4, 0x1

    .line 16
    aget v1, v1, v4

    .line 17
    .line 18
    move v8, v1

    .line 19
    move v9, v3

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 v3, 0x0

    .line 22
    move v8, v3

    .line 23
    move v9, v8

    .line 24
    :goto_0
    iget-object v1, v0, Lmg;->j:Lmb;

    .line 25
    .line 26
    iget-object v10, v0, Lmg;->b:Lku;

    .line 27
    .line 28
    iget-object v11, v0, Lmg;->l:Ljava/util/List;

    .line 29
    .line 30
    iget v12, v0, Lmg;->w:I

    .line 31
    .line 32
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 33
    .line 34
    .line 35
    move-result v13

    .line 36
    move v14, v2

    .line 37
    :goto_1
    if-ge v14, v13, :cond_3

    .line 38
    .line 39
    invoke-interface {v11, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lme;

    .line 44
    .line 45
    iget v2, v0, Lme;->d:F

    .line 46
    .line 47
    iget v3, v0, Lme;->f:F

    .line 48
    .line 49
    cmpl-float v4, v2, v3

    .line 50
    .line 51
    if-nez v4, :cond_1

    .line 52
    .line 53
    iget-object v2, v0, Lme;->h:Lku;

    .line 54
    .line 55
    iget-object v2, v2, Lku;->a:Landroid/view/View;

    .line 56
    .line 57
    invoke-virtual {v2}, Landroid/view/View;->getTranslationX()F

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    iput v2, v0, Lme;->l:F

    .line 62
    .line 63
    goto :goto_2

    .line 64
    :cond_1
    iget v4, v0, Lme;->p:F

    .line 65
    .line 66
    sub-float/2addr v3, v2

    .line 67
    mul-float/2addr v4, v3

    .line 68
    add-float/2addr v2, v4

    .line 69
    iput v2, v0, Lme;->l:F

    .line 70
    .line 71
    :goto_2
    iget v2, v0, Lme;->e:F

    .line 72
    .line 73
    iget v3, v0, Lme;->g:F

    .line 74
    .line 75
    cmpl-float v4, v2, v3

    .line 76
    .line 77
    if-nez v4, :cond_2

    .line 78
    .line 79
    iget-object v2, v0, Lme;->h:Lku;

    .line 80
    .line 81
    iget-object v2, v2, Lku;->a:Landroid/view/View;

    .line 82
    .line 83
    invoke-virtual {v2}, Landroid/view/View;->getTranslationY()F

    .line 84
    .line 85
    .line 86
    move-result v2

    .line 87
    iput v2, v0, Lme;->m:F

    .line 88
    .line 89
    goto :goto_3

    .line 90
    :cond_2
    iget v4, v0, Lme;->p:F

    .line 91
    .line 92
    sub-float/2addr v3, v2

    .line 93
    mul-float/2addr v4, v3

    .line 94
    add-float/2addr v2, v4

    .line 95
    iput v2, v0, Lme;->m:F

    .line 96
    .line 97
    :goto_3
    invoke-virtual/range {p1 .. p1}, Landroid/graphics/Canvas;->save()I

    .line 98
    .line 99
    .line 100
    move-result v15

    .line 101
    iget-object v3, v0, Lme;->h:Lku;

    .line 102
    .line 103
    iget v4, v0, Lme;->l:F

    .line 104
    .line 105
    iget v5, v0, Lme;->m:F

    .line 106
    .line 107
    iget v6, v0, Lme;->i:I

    .line 108
    .line 109
    const/4 v7, 0x0

    .line 110
    move-object/from16 v2, p2

    .line 111
    .line 112
    move-object v0, v1

    .line 113
    move-object/from16 v1, p1

    .line 114
    .line 115
    invoke-virtual/range {v0 .. v7}, Lmb;->e(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;Lku;FFIZ)V

    .line 116
    .line 117
    .line 118
    invoke-virtual {v1, v15}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 119
    .line 120
    .line 121
    add-int/lit8 v14, v14, 0x1

    .line 122
    .line 123
    move-object v1, v0

    .line 124
    goto :goto_1

    .line 125
    :cond_3
    move-object v0, v1

    .line 126
    move-object/from16 v1, p1

    .line 127
    .line 128
    if-eqz v10, :cond_4

    .line 129
    .line 130
    invoke-virtual {v1}, Landroid/graphics/Canvas;->save()I

    .line 131
    .line 132
    .line 133
    move-result v11

    .line 134
    const/4 v7, 0x1

    .line 135
    move-object/from16 v2, p2

    .line 136
    .line 137
    move v5, v8

    .line 138
    move v4, v9

    .line 139
    move-object v3, v10

    .line 140
    move v6, v12

    .line 141
    invoke-virtual/range {v0 .. v7}, Lmb;->e(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;Lku;FFIZ)V

    .line 142
    .line 143
    .line 144
    invoke-virtual {v1, v11}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 145
    .line 146
    .line 147
    :cond_4
    return-void
.end method

.method public final c(Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final d(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Lmg;->l(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 5
    .line 6
    invoke-virtual {v0, p1}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    if-eqz p1, :cond_1

    .line 11
    .line 12
    iget-object v0, p0, Lmg;->b:Lku;

    .line 13
    .line 14
    const/4 v1, 0x0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    if-ne p1, v0, :cond_0

    .line 18
    .line 19
    const/4 p1, 0x0

    .line 20
    invoke-virtual {p0, p1, v1}, Lmg;->ab(Lku;I)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-virtual {p0, p1, v1}, Lmg;->h(Lku;Z)V

    .line 25
    .line 26
    .line 27
    iget-object v0, p0, Lmg;->a:Ljava/util/List;

    .line 28
    .line 29
    iget-object v1, p1, Lku;->a:Landroid/view/View;

    .line 30
    .line 31
    invoke-interface {v0, v1}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    iget-object v0, p0, Lmg;->j:Lmb;

    .line 38
    .line 39
    iget-object p0, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 40
    .line 41
    invoke-virtual {v0, p0, p1}, Lmb;->d(Landroid/support/v7/widget/RecyclerView;Lku;)V

    .line 42
    .line 43
    .line 44
    :cond_1
    :goto_0
    return-void
.end method

.method public final e(Landroid/view/MotionEvent;)Landroid/view/View;
    .locals 6

    .line 1
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 6
    .line 7
    .line 8
    move-result p1

    .line 9
    iget-object v1, p0, Lmg;->b:Lku;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget v2, p0, Lmg;->g:F

    .line 14
    .line 15
    iget v3, p0, Lmg;->e:F

    .line 16
    .line 17
    add-float/2addr v2, v3

    .line 18
    iget v3, p0, Lmg;->h:F

    .line 19
    .line 20
    iget v4, p0, Lmg;->f:F

    .line 21
    .line 22
    add-float/2addr v3, v4

    .line 23
    iget-object v1, v1, Lku;->a:Landroid/view/View;

    .line 24
    .line 25
    invoke-static {v1, v0, p1, v2, v3}, Lmg;->ag(Landroid/view/View;FFFF)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-nez v2, :cond_5

    .line 30
    .line 31
    :cond_0
    iget-object v1, p0, Lmg;->l:Ljava/util/List;

    .line 32
    .line 33
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    add-int/lit8 v2, v2, -0x1

    .line 38
    .line 39
    :goto_0
    if-ltz v2, :cond_2

    .line 40
    .line 41
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    check-cast v3, Lme;

    .line 46
    .line 47
    iget-object v4, v3, Lme;->h:Lku;

    .line 48
    .line 49
    iget-object v4, v4, Lku;->a:Landroid/view/View;

    .line 50
    .line 51
    iget v5, v3, Lme;->l:F

    .line 52
    .line 53
    iget v3, v3, Lme;->m:F

    .line 54
    .line 55
    invoke-static {v4, v0, p1, v5, v3}, Lmg;->ag(Landroid/view/View;FFFF)Z

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    if-eqz v3, :cond_1

    .line 60
    .line 61
    move-object v1, v4

    .line 62
    goto :goto_2

    .line 63
    :cond_1
    add-int/lit8 v2, v2, -0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    iget-object p0, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 67
    .line 68
    iget-object v1, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 69
    .line 70
    invoke-virtual {v1}, Lid;->a()I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    add-int/lit8 v1, v1, -0x1

    .line 75
    .line 76
    :goto_1
    if-ltz v1, :cond_4

    .line 77
    .line 78
    iget-object v2, p0, Landroid/support/v7/widget/RecyclerView;->g:Lid;

    .line 79
    .line 80
    invoke-virtual {v2, v1}, Lid;->d(I)Landroid/view/View;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    invoke-virtual {v2}, Landroid/view/View;->getTranslationX()F

    .line 85
    .line 86
    .line 87
    move-result v3

    .line 88
    invoke-virtual {v2}, Landroid/view/View;->getTranslationY()F

    .line 89
    .line 90
    .line 91
    move-result v4

    .line 92
    invoke-virtual {v2}, Landroid/view/View;->getLeft()I

    .line 93
    .line 94
    .line 95
    move-result v5

    .line 96
    int-to-float v5, v5

    .line 97
    add-float/2addr v5, v3

    .line 98
    cmpl-float v5, v0, v5

    .line 99
    .line 100
    if-ltz v5, :cond_3

    .line 101
    .line 102
    invoke-virtual {v2}, Landroid/view/View;->getRight()I

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    int-to-float v5, v5

    .line 107
    add-float/2addr v5, v3

    .line 108
    cmpg-float v3, v0, v5

    .line 109
    .line 110
    if-gtz v3, :cond_3

    .line 111
    .line 112
    invoke-virtual {v2}, Landroid/view/View;->getTop()I

    .line 113
    .line 114
    .line 115
    move-result v3

    .line 116
    int-to-float v3, v3

    .line 117
    add-float/2addr v3, v4

    .line 118
    cmpl-float v3, p1, v3

    .line 119
    .line 120
    if-ltz v3, :cond_3

    .line 121
    .line 122
    invoke-virtual {v2}, Landroid/view/View;->getBottom()I

    .line 123
    .line 124
    .line 125
    move-result v3

    .line 126
    int-to-float v3, v3

    .line 127
    add-float/2addr v3, v4

    .line 128
    cmpg-float v3, p1, v3

    .line 129
    .line 130
    if-gtz v3, :cond_3

    .line 131
    .line 132
    move-object v1, v2

    .line 133
    goto :goto_2

    .line 134
    :cond_3
    add-int/lit8 v1, v1, -0x1

    .line 135
    .line 136
    goto :goto_1

    .line 137
    :cond_4
    const/4 v1, 0x0

    .line 138
    :cond_5
    :goto_2
    return-object v1
.end method

.method public final f(Landroid/support/v7/widget/RecyclerView;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 2
    .line 3
    if-eq v0, p1, :cond_3

    .line 4
    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->aF(Ljz;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 11
    .line 12
    iget-object v1, p0, Lmg;->B:Lkh;

    .line 13
    .line 14
    invoke-virtual {v0, v1}, Landroid/support/v7/widget/RecyclerView;->ab(Lkh;)V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Landroid/support/v7/widget/RecyclerView;->aa(Lkf;)V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Lmg;->l:Ljava/util/List;

    .line 23
    .line 24
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    add-int/lit8 v1, v1, -0x1

    .line 29
    .line 30
    :goto_0
    const/4 v2, 0x0

    .line 31
    if-ltz v1, :cond_0

    .line 32
    .line 33
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Lme;

    .line 38
    .line 39
    invoke-virtual {v2}, Lme;->a()V

    .line 40
    .line 41
    .line 42
    iget-object v3, p0, Lmg;->j:Lmb;

    .line 43
    .line 44
    iget-object v4, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 45
    .line 46
    iget-object v2, v2, Lme;->h:Lku;

    .line 47
    .line 48
    invoke-virtual {v3, v4, v2}, Lmb;->d(Landroid/support/v7/widget/RecyclerView;Lku;)V

    .line 49
    .line 50
    .line 51
    add-int/lit8 v1, v1, -0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 55
    .line 56
    .line 57
    const/4 v0, 0x0

    .line 58
    iput-object v0, p0, Lmg;->p:Landroid/view/View;

    .line 59
    .line 60
    invoke-direct {p0}, Lmg;->af()V

    .line 61
    .line 62
    .line 63
    iget-object v1, p0, Lmg;->A:Lmc;

    .line 64
    .line 65
    if-eqz v1, :cond_1

    .line 66
    .line 67
    iput-boolean v2, v1, Lmc;->a:Z

    .line 68
    .line 69
    iput-object v0, p0, Lmg;->A:Lmc;

    .line 70
    .line 71
    :cond_1
    iget-object v1, p0, Lmg;->q:Landroid/view/GestureDetector;

    .line 72
    .line 73
    if-eqz v1, :cond_2

    .line 74
    .line 75
    iput-object v0, p0, Lmg;->q:Landroid/view/GestureDetector;

    .line 76
    .line 77
    :cond_2
    iput-object p1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 78
    .line 79
    if-eqz p1, :cond_3

    .line 80
    .line 81
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getResources()Landroid/content/res/Resources;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    const v0, 0x7f07036f

    .line 86
    .line 87
    .line 88
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 89
    .line 90
    .line 91
    move-result v0

    .line 92
    iput v0, p0, Lmg;->u:F

    .line 93
    .line 94
    const v0, 0x7f07036e

    .line 95
    .line 96
    .line 97
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimension(I)F

    .line 98
    .line 99
    .line 100
    move-result p1

    .line 101
    iput p1, p0, Lmg;->v:F

    .line 102
    .line 103
    iget-object p1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 104
    .line 105
    invoke-virtual {p1}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 106
    .line 107
    .line 108
    move-result-object p1

    .line 109
    invoke-static {p1}, Landroid/view/ViewConfiguration;->get(Landroid/content/Context;)Landroid/view/ViewConfiguration;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-virtual {p1}, Landroid/view/ViewConfiguration;->getScaledTouchSlop()I

    .line 114
    .line 115
    .line 116
    move-result p1

    .line 117
    iput p1, p0, Lmg;->x:I

    .line 118
    .line 119
    iget-object p1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 120
    .line 121
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 122
    .line 123
    .line 124
    iget-object p1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 125
    .line 126
    iget-object v0, p0, Lmg;->B:Lkh;

    .line 127
    .line 128
    invoke-virtual {p1, v0}, Landroid/support/v7/widget/RecyclerView;->is(Lkh;)V

    .line 129
    .line 130
    .line 131
    iget-object p1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 132
    .line 133
    invoke-virtual {p1, p0}, Landroid/support/v7/widget/RecyclerView;->hf(Lkf;)V

    .line 134
    .line 135
    .line 136
    new-instance p1, Lmc;

    .line 137
    .line 138
    invoke-direct {p1, p0}, Lmc;-><init>(Lmg;)V

    .line 139
    .line 140
    .line 141
    iput-object p1, p0, Lmg;->A:Lmc;

    .line 142
    .line 143
    new-instance p1, Landroid/view/GestureDetector;

    .line 144
    .line 145
    iget-object v0, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 146
    .line 147
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getContext()Landroid/content/Context;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    iget-object v1, p0, Lmg;->A:Lmc;

    .line 152
    .line 153
    invoke-direct {p1, v0, v1}, Landroid/view/GestureDetector;-><init>(Landroid/content/Context;Landroid/view/GestureDetector$OnGestureListener;)V

    .line 154
    .line 155
    .line 156
    iput-object p1, p0, Lmg;->q:Landroid/view/GestureDetector;

    .line 157
    .line 158
    :cond_3
    return-void
.end method

.method public final g(ILandroid/view/MotionEvent;I)V
    .locals 8

    .line 1
    iget-object v0, p0, Lmg;->b:Lku;

    .line 2
    .line 3
    if-nez v0, :cond_9

    .line 4
    .line 5
    const/4 v0, 0x2

    .line 6
    if-ne p1, v0, :cond_9

    .line 7
    .line 8
    iget p1, p0, Lmg;->w:I

    .line 9
    .line 10
    if-eq p1, v0, :cond_9

    .line 11
    .line 12
    iget-object p1, p0, Lmg;->j:Lmb;

    .line 13
    .line 14
    invoke-virtual {p1}, Lmb;->h()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_9

    .line 19
    .line 20
    iget-object v1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 21
    .line 22
    iget v2, v1, Landroid/support/v7/widget/RecyclerView;->C:I

    .line 23
    .line 24
    const/4 v3, 0x1

    .line 25
    if-eq v2, v3, :cond_9

    .line 26
    .line 27
    iget-object v1, v1, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 28
    .line 29
    iget v2, p0, Lmg;->i:I

    .line 30
    .line 31
    const/4 v4, -0x1

    .line 32
    const/4 v5, 0x0

    .line 33
    if-eq v2, v4, :cond_3

    .line 34
    .line 35
    invoke-virtual {p2, v2}, Landroid/view/MotionEvent;->findPointerIndex(I)I

    .line 36
    .line 37
    .line 38
    move-result v2

    .line 39
    invoke-virtual {p2, v2}, Landroid/view/MotionEvent;->getX(I)F

    .line 40
    .line 41
    .line 42
    move-result v4

    .line 43
    iget v6, p0, Lmg;->c:F

    .line 44
    .line 45
    sub-float/2addr v4, v6

    .line 46
    invoke-virtual {p2, v2}, Landroid/view/MotionEvent;->getY(I)F

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    iget v6, p0, Lmg;->d:F

    .line 51
    .line 52
    sub-float/2addr v2, v6

    .line 53
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    invoke-static {v2}, Ljava/lang/Math;->abs(F)F

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    iget v6, p0, Lmg;->x:I

    .line 62
    .line 63
    int-to-float v6, v6

    .line 64
    cmpg-float v7, v4, v6

    .line 65
    .line 66
    if-gez v7, :cond_0

    .line 67
    .line 68
    cmpg-float v6, v2, v6

    .line 69
    .line 70
    if-ltz v6, :cond_3

    .line 71
    .line 72
    :cond_0
    cmpl-float v6, v4, v2

    .line 73
    .line 74
    if-lez v6, :cond_1

    .line 75
    .line 76
    invoke-virtual {v1}, Lkd;->an()Z

    .line 77
    .line 78
    .line 79
    move-result v6

    .line 80
    if-nez v6, :cond_3

    .line 81
    .line 82
    :cond_1
    cmpl-float v2, v2, v4

    .line 83
    .line 84
    if-lez v2, :cond_2

    .line 85
    .line 86
    invoke-virtual {v1}, Lkd;->ao()Z

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-nez v1, :cond_3

    .line 91
    .line 92
    :cond_2
    invoke-virtual {p0, p2}, Lmg;->e(Landroid/view/MotionEvent;)Landroid/view/View;

    .line 93
    .line 94
    .line 95
    move-result-object v1

    .line 96
    if-eqz v1, :cond_3

    .line 97
    .line 98
    iget-object v2, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 99
    .line 100
    invoke-virtual {v2, v1}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 101
    .line 102
    .line 103
    move-result-object v5

    .line 104
    :cond_3
    if-eqz v5, :cond_9

    .line 105
    .line 106
    iget-object v1, p0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 107
    .line 108
    invoke-virtual {p1, v1, v5}, Lmb;->b(Landroid/support/v7/widget/RecyclerView;Lku;)I

    .line 109
    .line 110
    .line 111
    move-result p1

    .line 112
    shr-int/lit8 p1, p1, 0x8

    .line 113
    .line 114
    and-int/lit16 v1, p1, 0xff

    .line 115
    .line 116
    if-eqz v1, :cond_9

    .line 117
    .line 118
    invoke-virtual {p2, p3}, Landroid/view/MotionEvent;->getX(I)F

    .line 119
    .line 120
    .line 121
    move-result v1

    .line 122
    invoke-virtual {p2, p3}, Landroid/view/MotionEvent;->getY(I)F

    .line 123
    .line 124
    .line 125
    move-result p3

    .line 126
    iget v2, p0, Lmg;->c:F

    .line 127
    .line 128
    sub-float/2addr v1, v2

    .line 129
    iget v2, p0, Lmg;->d:F

    .line 130
    .line 131
    sub-float/2addr p3, v2

    .line 132
    invoke-static {v1}, Ljava/lang/Math;->abs(F)F

    .line 133
    .line 134
    .line 135
    move-result v2

    .line 136
    invoke-static {p3}, Ljava/lang/Math;->abs(F)F

    .line 137
    .line 138
    .line 139
    move-result v4

    .line 140
    iget v6, p0, Lmg;->x:I

    .line 141
    .line 142
    int-to-float v6, v6

    .line 143
    cmpg-float v7, v2, v6

    .line 144
    .line 145
    if-gez v7, :cond_4

    .line 146
    .line 147
    cmpg-float v6, v4, v6

    .line 148
    .line 149
    if-ltz v6, :cond_9

    .line 150
    .line 151
    :cond_4
    cmpl-float v2, v2, v4

    .line 152
    .line 153
    const/4 v4, 0x0

    .line 154
    if-lez v2, :cond_6

    .line 155
    .line 156
    cmpg-float p3, v1, v4

    .line 157
    .line 158
    if-gez p3, :cond_5

    .line 159
    .line 160
    and-int/lit8 p3, p1, 0x4

    .line 161
    .line 162
    if-eqz p3, :cond_9

    .line 163
    .line 164
    :cond_5
    cmpl-float p3, v1, v4

    .line 165
    .line 166
    if-lez p3, :cond_8

    .line 167
    .line 168
    and-int/lit8 p1, p1, 0x8

    .line 169
    .line 170
    if-eqz p1, :cond_9

    .line 171
    .line 172
    goto :goto_0

    .line 173
    :cond_6
    cmpg-float v1, p3, v4

    .line 174
    .line 175
    if-gez v1, :cond_7

    .line 176
    .line 177
    and-int/lit8 v1, p1, 0x1

    .line 178
    .line 179
    if-eqz v1, :cond_9

    .line 180
    .line 181
    :cond_7
    cmpl-float p3, p3, v4

    .line 182
    .line 183
    if-lez p3, :cond_8

    .line 184
    .line 185
    and-int/2addr p1, v0

    .line 186
    if-eqz p1, :cond_9

    .line 187
    .line 188
    :cond_8
    :goto_0
    iput v4, p0, Lmg;->f:F

    .line 189
    .line 190
    iput v4, p0, Lmg;->e:F

    .line 191
    .line 192
    const/4 p1, 0x0

    .line 193
    invoke-virtual {p2, p1}, Landroid/view/MotionEvent;->getPointerId(I)I

    .line 194
    .line 195
    .line 196
    move-result p1

    .line 197
    iput p1, p0, Lmg;->i:I

    .line 198
    .line 199
    invoke-virtual {p0, v5, v3}, Lmg;->ab(Lku;I)V

    .line 200
    .line 201
    .line 202
    :cond_9
    return-void
.end method

.method public final h(Lku;Z)V
    .locals 3

    .line 1
    iget-object p0, p0, Lmg;->l:Ljava/util/List;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    add-int/lit8 v0, v0, -0x1

    .line 8
    .line 9
    :goto_0
    if-ltz v0, :cond_2

    .line 10
    .line 11
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    check-cast v1, Lme;

    .line 16
    .line 17
    iget-object v2, v1, Lme;->h:Lku;

    .line 18
    .line 19
    if-ne v2, p1, :cond_1

    .line 20
    .line 21
    iget-boolean p1, v1, Lme;->n:Z

    .line 22
    .line 23
    or-int/2addr p1, p2

    .line 24
    iput-boolean p1, v1, Lme;->n:Z

    .line 25
    .line 26
    iget-boolean p1, v1, Lme;->o:Z

    .line 27
    .line 28
    if-nez p1, :cond_0

    .line 29
    .line 30
    invoke-virtual {v1}, Lme;->a()V

    .line 31
    .line 32
    .line 33
    :cond_0
    invoke-interface {p0, v0}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    goto :goto_1

    .line 37
    :cond_1
    add-int/lit8 v0, v0, -0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_2
    :goto_1
    return-void
.end method

.method public final i(Lku;)V
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    invoke-virtual {v2}, Landroid/support/v7/widget/RecyclerView;->isLayoutRequested()Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-nez v2, :cond_14

    .line 12
    .line 13
    iget v2, v0, Lmg;->w:I

    .line 14
    .line 15
    const/4 v3, 0x2

    .line 16
    if-ne v2, v3, :cond_14

    .line 17
    .line 18
    iget v2, v0, Lmg;->g:F

    .line 19
    .line 20
    iget v4, v0, Lmg;->e:F

    .line 21
    .line 22
    add-float/2addr v2, v4

    .line 23
    iget v4, v0, Lmg;->h:F

    .line 24
    .line 25
    iget v5, v0, Lmg;->f:F

    .line 26
    .line 27
    add-float/2addr v4, v5

    .line 28
    iget-object v5, v1, Lku;->a:Landroid/view/View;

    .line 29
    .line 30
    float-to-int v4, v4

    .line 31
    invoke-virtual {v5}, Landroid/view/View;->getTop()I

    .line 32
    .line 33
    .line 34
    move-result v6

    .line 35
    sub-int v6, v4, v6

    .line 36
    .line 37
    invoke-static {v6}, Ljava/lang/Math;->abs(I)I

    .line 38
    .line 39
    .line 40
    move-result v6

    .line 41
    int-to-float v6, v6

    .line 42
    invoke-virtual {v5}, Landroid/view/View;->getHeight()I

    .line 43
    .line 44
    .line 45
    move-result v7

    .line 46
    int-to-float v7, v7

    .line 47
    const/high16 v8, 0x3f000000    # 0.5f

    .line 48
    .line 49
    mul-float/2addr v7, v8

    .line 50
    cmpg-float v6, v6, v7

    .line 51
    .line 52
    float-to-int v2, v2

    .line 53
    if-gez v6, :cond_0

    .line 54
    .line 55
    invoke-virtual {v5}, Landroid/view/View;->getLeft()I

    .line 56
    .line 57
    .line 58
    move-result v6

    .line 59
    sub-int v6, v2, v6

    .line 60
    .line 61
    invoke-static {v6}, Ljava/lang/Math;->abs(I)I

    .line 62
    .line 63
    .line 64
    move-result v6

    .line 65
    int-to-float v6, v6

    .line 66
    invoke-virtual {v5}, Landroid/view/View;->getWidth()I

    .line 67
    .line 68
    .line 69
    move-result v7

    .line 70
    int-to-float v7, v7

    .line 71
    mul-float/2addr v7, v8

    .line 72
    cmpg-float v6, v6, v7

    .line 73
    .line 74
    if-ltz v6, :cond_14

    .line 75
    .line 76
    :cond_0
    iget-object v6, v0, Lmg;->y:Ljava/util/List;

    .line 77
    .line 78
    if-nez v6, :cond_1

    .line 79
    .line 80
    new-instance v6, Ljava/util/ArrayList;

    .line 81
    .line 82
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 83
    .line 84
    .line 85
    iput-object v6, v0, Lmg;->y:Ljava/util/List;

    .line 86
    .line 87
    new-instance v6, Ljava/util/ArrayList;

    .line 88
    .line 89
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 90
    .line 91
    .line 92
    iput-object v6, v0, Lmg;->z:Ljava/util/List;

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_1
    invoke-interface {v6}, Ljava/util/List;->clear()V

    .line 96
    .line 97
    .line 98
    iget-object v6, v0, Lmg;->z:Ljava/util/List;

    .line 99
    .line 100
    invoke-interface {v6}, Ljava/util/List;->clear()V

    .line 101
    .line 102
    .line 103
    :goto_0
    iget v6, v0, Lmg;->g:F

    .line 104
    .line 105
    iget v7, v0, Lmg;->e:F

    .line 106
    .line 107
    add-float/2addr v6, v7

    .line 108
    invoke-static {v6}, Ljava/lang/Math;->round(F)I

    .line 109
    .line 110
    .line 111
    move-result v6

    .line 112
    iget v7, v0, Lmg;->h:F

    .line 113
    .line 114
    iget v8, v0, Lmg;->f:F

    .line 115
    .line 116
    add-float/2addr v7, v8

    .line 117
    invoke-static {v7}, Ljava/lang/Math;->round(F)I

    .line 118
    .line 119
    .line 120
    move-result v7

    .line 121
    invoke-virtual {v5}, Landroid/view/View;->getWidth()I

    .line 122
    .line 123
    .line 124
    move-result v8

    .line 125
    add-int/2addr v8, v6

    .line 126
    invoke-virtual {v5}, Landroid/view/View;->getHeight()I

    .line 127
    .line 128
    .line 129
    move-result v9

    .line 130
    add-int/2addr v9, v7

    .line 131
    add-int v10, v6, v8

    .line 132
    .line 133
    div-int/2addr v10, v3

    .line 134
    add-int v11, v7, v9

    .line 135
    .line 136
    div-int/2addr v11, v3

    .line 137
    iget-object v12, v0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 138
    .line 139
    iget-object v12, v12, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 140
    .line 141
    invoke-virtual {v12}, Lkd;->aA()I

    .line 142
    .line 143
    .line 144
    move-result v13

    .line 145
    const/4 v15, 0x0

    .line 146
    :goto_1
    if-ge v15, v13, :cond_5

    .line 147
    .line 148
    move/from16 v16, v3

    .line 149
    .line 150
    invoke-virtual {v12, v15}, Lkd;->aP(I)Landroid/view/View;

    .line 151
    .line 152
    .line 153
    move-result-object v3

    .line 154
    if-eq v3, v5, :cond_3

    .line 155
    .line 156
    invoke-virtual {v3}, Landroid/view/View;->getBottom()I

    .line 157
    .line 158
    .line 159
    move-result v14

    .line 160
    if-lt v14, v7, :cond_3

    .line 161
    .line 162
    invoke-virtual {v3}, Landroid/view/View;->getTop()I

    .line 163
    .line 164
    .line 165
    move-result v14

    .line 166
    if-gt v14, v9, :cond_3

    .line 167
    .line 168
    invoke-virtual {v3}, Landroid/view/View;->getRight()I

    .line 169
    .line 170
    .line 171
    move-result v14

    .line 172
    if-lt v14, v6, :cond_3

    .line 173
    .line 174
    invoke-virtual {v3}, Landroid/view/View;->getLeft()I

    .line 175
    .line 176
    .line 177
    move-result v14

    .line 178
    if-gt v14, v8, :cond_3

    .line 179
    .line 180
    iget-object v14, v0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 181
    .line 182
    invoke-virtual {v14, v3}, Landroid/support/v7/widget/RecyclerView;->in(Landroid/view/View;)Lku;

    .line 183
    .line 184
    .line 185
    move-result-object v14

    .line 186
    move/from16 v17, v2

    .line 187
    .line 188
    iget-object v2, v0, Lmg;->j:Lmb;

    .line 189
    .line 190
    move-object/from16 v18, v3

    .line 191
    .line 192
    iget-object v3, v0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 193
    .line 194
    invoke-virtual {v2, v3, v14}, Lmb;->k(Landroid/support/v7/widget/RecyclerView;Lku;)Z

    .line 195
    .line 196
    .line 197
    move-result v2

    .line 198
    if-eqz v2, :cond_4

    .line 199
    .line 200
    invoke-virtual/range {v18 .. v18}, Landroid/view/View;->getLeft()I

    .line 201
    .line 202
    .line 203
    move-result v2

    .line 204
    invoke-virtual/range {v18 .. v18}, Landroid/view/View;->getRight()I

    .line 205
    .line 206
    .line 207
    move-result v3

    .line 208
    add-int/2addr v2, v3

    .line 209
    div-int/lit8 v2, v2, 0x2

    .line 210
    .line 211
    sub-int v2, v10, v2

    .line 212
    .line 213
    invoke-static {v2}, Ljava/lang/Math;->abs(I)I

    .line 214
    .line 215
    .line 216
    move-result v2

    .line 217
    invoke-virtual/range {v18 .. v18}, Landroid/view/View;->getTop()I

    .line 218
    .line 219
    .line 220
    move-result v3

    .line 221
    invoke-virtual/range {v18 .. v18}, Landroid/view/View;->getBottom()I

    .line 222
    .line 223
    .line 224
    move-result v18

    .line 225
    add-int v3, v3, v18

    .line 226
    .line 227
    div-int/lit8 v3, v3, 0x2

    .line 228
    .line 229
    sub-int v3, v11, v3

    .line 230
    .line 231
    mul-int/2addr v2, v2

    .line 232
    invoke-static {v3}, Ljava/lang/Math;->abs(I)I

    .line 233
    .line 234
    .line 235
    move-result v3

    .line 236
    mul-int/2addr v3, v3

    .line 237
    move/from16 v18, v2

    .line 238
    .line 239
    iget-object v2, v0, Lmg;->y:Ljava/util/List;

    .line 240
    .line 241
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 242
    .line 243
    .line 244
    move-result v2

    .line 245
    move/from16 v19, v3

    .line 246
    .line 247
    move/from16 v20, v4

    .line 248
    .line 249
    move/from16 v21, v6

    .line 250
    .line 251
    const/4 v3, 0x0

    .line 252
    const/4 v4, 0x0

    .line 253
    :goto_2
    add-int v6, v18, v19

    .line 254
    .line 255
    if-ge v3, v2, :cond_2

    .line 256
    .line 257
    move/from16 v22, v2

    .line 258
    .line 259
    iget-object v2, v0, Lmg;->z:Ljava/util/List;

    .line 260
    .line 261
    invoke-interface {v2, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v2

    .line 265
    check-cast v2, Ljava/lang/Integer;

    .line 266
    .line 267
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 268
    .line 269
    .line 270
    move-result v2

    .line 271
    if-le v6, v2, :cond_2

    .line 272
    .line 273
    add-int/lit8 v4, v4, 0x1

    .line 274
    .line 275
    add-int/lit8 v3, v3, 0x1

    .line 276
    .line 277
    move/from16 v2, v22

    .line 278
    .line 279
    goto :goto_2

    .line 280
    :cond_2
    iget-object v2, v0, Lmg;->y:Ljava/util/List;

    .line 281
    .line 282
    invoke-interface {v2, v4, v14}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 283
    .line 284
    .line 285
    iget-object v2, v0, Lmg;->z:Ljava/util/List;

    .line 286
    .line 287
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 288
    .line 289
    .line 290
    move-result-object v3

    .line 291
    invoke-interface {v2, v4, v3}, Ljava/util/List;->add(ILjava/lang/Object;)V

    .line 292
    .line 293
    .line 294
    goto :goto_3

    .line 295
    :cond_3
    move/from16 v17, v2

    .line 296
    .line 297
    :cond_4
    move/from16 v20, v4

    .line 298
    .line 299
    move/from16 v21, v6

    .line 300
    .line 301
    :goto_3
    add-int/lit8 v15, v15, 0x1

    .line 302
    .line 303
    move/from16 v3, v16

    .line 304
    .line 305
    move/from16 v2, v17

    .line 306
    .line 307
    move/from16 v4, v20

    .line 308
    .line 309
    move/from16 v6, v21

    .line 310
    .line 311
    goto/16 :goto_1

    .line 312
    .line 313
    :cond_5
    move/from16 v17, v2

    .line 314
    .line 315
    move/from16 v20, v4

    .line 316
    .line 317
    iget-object v2, v0, Lmg;->y:Ljava/util/List;

    .line 318
    .line 319
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 320
    .line 321
    .line 322
    move-result v3

    .line 323
    if-eqz v3, :cond_14

    .line 324
    .line 325
    invoke-virtual {v5}, Landroid/view/View;->getWidth()I

    .line 326
    .line 327
    .line 328
    move-result v3

    .line 329
    add-int v3, v17, v3

    .line 330
    .line 331
    invoke-virtual {v5}, Landroid/view/View;->getHeight()I

    .line 332
    .line 333
    .line 334
    move-result v4

    .line 335
    add-int v4, v20, v4

    .line 336
    .line 337
    invoke-virtual {v5}, Landroid/view/View;->getLeft()I

    .line 338
    .line 339
    .line 340
    move-result v6

    .line 341
    sub-int v6, v17, v6

    .line 342
    .line 343
    invoke-virtual {v5}, Landroid/view/View;->getTop()I

    .line 344
    .line 345
    .line 346
    move-result v7

    .line 347
    sub-int v7, v20, v7

    .line 348
    .line 349
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 350
    .line 351
    .line 352
    move-result v8

    .line 353
    const/4 v10, 0x0

    .line 354
    const/4 v11, -0x1

    .line 355
    const/4 v14, 0x0

    .line 356
    :goto_4
    if-ge v14, v8, :cond_a

    .line 357
    .line 358
    invoke-interface {v2, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object v12

    .line 362
    check-cast v12, Lku;

    .line 363
    .line 364
    if-lez v6, :cond_6

    .line 365
    .line 366
    iget-object v13, v12, Lku;->a:Landroid/view/View;

    .line 367
    .line 368
    invoke-virtual {v13}, Landroid/view/View;->getRight()I

    .line 369
    .line 370
    .line 371
    move-result v15

    .line 372
    sub-int/2addr v15, v3

    .line 373
    if-gez v15, :cond_6

    .line 374
    .line 375
    invoke-virtual {v13}, Landroid/view/View;->getRight()I

    .line 376
    .line 377
    .line 378
    move-result v13

    .line 379
    invoke-virtual {v5}, Landroid/view/View;->getRight()I

    .line 380
    .line 381
    .line 382
    move-result v9

    .line 383
    if-le v13, v9, :cond_6

    .line 384
    .line 385
    invoke-static {v15}, Ljava/lang/Math;->abs(I)I

    .line 386
    .line 387
    .line 388
    move-result v9

    .line 389
    if-le v9, v11, :cond_6

    .line 390
    .line 391
    move v11, v9

    .line 392
    move-object v10, v12

    .line 393
    :cond_6
    if-gez v6, :cond_7

    .line 394
    .line 395
    iget-object v9, v12, Lku;->a:Landroid/view/View;

    .line 396
    .line 397
    invoke-virtual {v9}, Landroid/view/View;->getLeft()I

    .line 398
    .line 399
    .line 400
    move-result v13

    .line 401
    sub-int v13, v13, v17

    .line 402
    .line 403
    if-lez v13, :cond_7

    .line 404
    .line 405
    invoke-virtual {v9}, Landroid/view/View;->getLeft()I

    .line 406
    .line 407
    .line 408
    move-result v9

    .line 409
    invoke-virtual {v5}, Landroid/view/View;->getLeft()I

    .line 410
    .line 411
    .line 412
    move-result v15

    .line 413
    if-ge v9, v15, :cond_7

    .line 414
    .line 415
    invoke-static {v13}, Ljava/lang/Math;->abs(I)I

    .line 416
    .line 417
    .line 418
    move-result v9

    .line 419
    if-le v9, v11, :cond_7

    .line 420
    .line 421
    move v11, v9

    .line 422
    move-object v10, v12

    .line 423
    :cond_7
    if-gez v7, :cond_8

    .line 424
    .line 425
    iget-object v9, v12, Lku;->a:Landroid/view/View;

    .line 426
    .line 427
    invoke-virtual {v9}, Landroid/view/View;->getTop()I

    .line 428
    .line 429
    .line 430
    move-result v13

    .line 431
    sub-int v13, v13, v20

    .line 432
    .line 433
    if-lez v13, :cond_8

    .line 434
    .line 435
    invoke-virtual {v9}, Landroid/view/View;->getTop()I

    .line 436
    .line 437
    .line 438
    move-result v9

    .line 439
    invoke-virtual {v5}, Landroid/view/View;->getTop()I

    .line 440
    .line 441
    .line 442
    move-result v15

    .line 443
    if-ge v9, v15, :cond_8

    .line 444
    .line 445
    invoke-static {v13}, Ljava/lang/Math;->abs(I)I

    .line 446
    .line 447
    .line 448
    move-result v9

    .line 449
    if-le v9, v11, :cond_8

    .line 450
    .line 451
    move v11, v9

    .line 452
    move-object v10, v12

    .line 453
    :cond_8
    if-lez v7, :cond_9

    .line 454
    .line 455
    iget-object v9, v12, Lku;->a:Landroid/view/View;

    .line 456
    .line 457
    invoke-virtual {v9}, Landroid/view/View;->getBottom()I

    .line 458
    .line 459
    .line 460
    move-result v13

    .line 461
    sub-int/2addr v13, v4

    .line 462
    if-gez v13, :cond_9

    .line 463
    .line 464
    invoke-virtual {v9}, Landroid/view/View;->getBottom()I

    .line 465
    .line 466
    .line 467
    move-result v9

    .line 468
    invoke-virtual {v5}, Landroid/view/View;->getBottom()I

    .line 469
    .line 470
    .line 471
    move-result v15

    .line 472
    if-le v9, v15, :cond_9

    .line 473
    .line 474
    invoke-static {v13}, Ljava/lang/Math;->abs(I)I

    .line 475
    .line 476
    .line 477
    move-result v9

    .line 478
    if-le v9, v11, :cond_9

    .line 479
    .line 480
    move v11, v9

    .line 481
    move-object v10, v12

    .line 482
    :cond_9
    add-int/lit8 v14, v14, 0x1

    .line 483
    .line 484
    goto :goto_4

    .line 485
    :cond_a
    if-nez v10, :cond_b

    .line 486
    .line 487
    iget-object v1, v0, Lmg;->y:Ljava/util/List;

    .line 488
    .line 489
    invoke-interface {v1}, Ljava/util/List;->clear()V

    .line 490
    .line 491
    .line 492
    iget-object v0, v0, Lmg;->z:Ljava/util/List;

    .line 493
    .line 494
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 495
    .line 496
    .line 497
    return-void

    .line 498
    :cond_b
    invoke-virtual {v10}, Lku;->a()I

    .line 499
    .line 500
    .line 501
    move-result v2

    .line 502
    invoke-virtual {v1}, Lku;->a()I

    .line 503
    .line 504
    .line 505
    iget-object v3, v0, Lmg;->j:Lmb;

    .line 506
    .line 507
    iget-object v4, v0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 508
    .line 509
    invoke-virtual {v3, v4, v1, v10}, Lmb;->j(Landroid/support/v7/widget/RecyclerView;Lku;Lku;)Z

    .line 510
    .line 511
    .line 512
    move-result v1

    .line 513
    if-eqz v1, :cond_14

    .line 514
    .line 515
    iget-object v0, v0, Lmg;->m:Landroid/support/v7/widget/RecyclerView;

    .line 516
    .line 517
    iget-object v1, v0, Landroid/support/v7/widget/RecyclerView;->l:Lkd;

    .line 518
    .line 519
    instance-of v3, v1, Landroid/support/v7/widget/LinearLayoutManager;

    .line 520
    .line 521
    if-eqz v3, :cond_10

    .line 522
    .line 523
    check-cast v1, Landroid/support/v7/widget/LinearLayoutManager;

    .line 524
    .line 525
    iget-object v0, v10, Lku;->a:Landroid/view/View;

    .line 526
    .line 527
    const-string v2, "Cannot drop a view during a scroll or layout calculation"

    .line 528
    .line 529
    invoke-virtual {v1, v2}, Lkd;->ab(Ljava/lang/String;)V

    .line 530
    .line 531
    .line 532
    invoke-virtual {v1}, Landroid/support/v7/widget/LinearLayoutManager;->ad()V

    .line 533
    .line 534
    .line 535
    invoke-virtual {v1}, Landroid/support/v7/widget/LinearLayoutManager;->ai()V

    .line 536
    .line 537
    .line 538
    invoke-static {v5}, Landroid/support/v7/widget/LinearLayoutManager;->bz(Landroid/view/View;)I

    .line 539
    .line 540
    .line 541
    move-result v2

    .line 542
    invoke-static {v0}, Landroid/support/v7/widget/LinearLayoutManager;->bz(Landroid/view/View;)I

    .line 543
    .line 544
    .line 545
    move-result v3

    .line 546
    iget-boolean v4, v1, Landroid/support/v7/widget/LinearLayoutManager;->m:Z

    .line 547
    .line 548
    const/4 v6, 0x1

    .line 549
    if-ge v2, v3, :cond_c

    .line 550
    .line 551
    move v2, v6

    .line 552
    goto :goto_5

    .line 553
    :cond_c
    const/4 v2, -0x1

    .line 554
    :goto_5
    if-eqz v4, :cond_e

    .line 555
    .line 556
    if-ne v2, v6, :cond_d

    .line 557
    .line 558
    iget-object v2, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 559
    .line 560
    invoke-virtual {v2}, Ljs;->f()I

    .line 561
    .line 562
    .line 563
    move-result v2

    .line 564
    iget-object v4, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 565
    .line 566
    invoke-virtual {v4, v0}, Ljs;->d(Landroid/view/View;)I

    .line 567
    .line 568
    .line 569
    move-result v0

    .line 570
    iget-object v4, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 571
    .line 572
    invoke-virtual {v4, v5}, Ljs;->b(Landroid/view/View;)I

    .line 573
    .line 574
    .line 575
    move-result v4

    .line 576
    add-int/2addr v0, v4

    .line 577
    sub-int/2addr v2, v0

    .line 578
    invoke-virtual {v1, v3, v2}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 579
    .line 580
    .line 581
    goto :goto_6

    .line 582
    :cond_d
    iget-object v2, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 583
    .line 584
    invoke-virtual {v2}, Ljs;->f()I

    .line 585
    .line 586
    .line 587
    move-result v2

    .line 588
    iget-object v4, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 589
    .line 590
    invoke-virtual {v4, v0}, Ljs;->a(Landroid/view/View;)I

    .line 591
    .line 592
    .line 593
    move-result v0

    .line 594
    sub-int/2addr v2, v0

    .line 595
    invoke-virtual {v1, v3, v2}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 596
    .line 597
    .line 598
    goto :goto_6

    .line 599
    :cond_e
    const/4 v4, -0x1

    .line 600
    if-ne v2, v4, :cond_f

    .line 601
    .line 602
    iget-object v2, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 603
    .line 604
    invoke-virtual {v2, v0}, Ljs;->d(Landroid/view/View;)I

    .line 605
    .line 606
    .line 607
    move-result v0

    .line 608
    invoke-virtual {v1, v3, v0}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 609
    .line 610
    .line 611
    goto :goto_6

    .line 612
    :cond_f
    iget-object v2, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 613
    .line 614
    invoke-virtual {v2, v0}, Ljs;->a(Landroid/view/View;)I

    .line 615
    .line 616
    .line 617
    move-result v0

    .line 618
    iget-object v2, v1, Landroid/support/v7/widget/LinearLayoutManager;->l:Ljs;

    .line 619
    .line 620
    invoke-virtual {v2, v5}, Ljs;->b(Landroid/view/View;)I

    .line 621
    .line 622
    .line 623
    move-result v2

    .line 624
    sub-int/2addr v0, v2

    .line 625
    invoke-virtual {v1, v3, v0}, Landroid/support/v7/widget/LinearLayoutManager;->ak(II)V

    .line 626
    .line 627
    .line 628
    goto :goto_6

    .line 629
    :cond_10
    invoke-virtual {v1}, Lkd;->an()Z

    .line 630
    .line 631
    .line 632
    move-result v3

    .line 633
    if-eqz v3, :cond_12

    .line 634
    .line 635
    iget-object v3, v10, Lku;->a:Landroid/view/View;

    .line 636
    .line 637
    invoke-static {v3}, Lkd;->bK(Landroid/view/View;)I

    .line 638
    .line 639
    .line 640
    move-result v4

    .line 641
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getPaddingLeft()I

    .line 642
    .line 643
    .line 644
    move-result v5

    .line 645
    if-gt v4, v5, :cond_11

    .line 646
    .line 647
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 648
    .line 649
    .line 650
    :cond_11
    invoke-static {v3}, Lkd;->bL(Landroid/view/View;)I

    .line 651
    .line 652
    .line 653
    move-result v3

    .line 654
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getWidth()I

    .line 655
    .line 656
    .line 657
    move-result v4

    .line 658
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getPaddingRight()I

    .line 659
    .line 660
    .line 661
    move-result v5

    .line 662
    sub-int/2addr v4, v5

    .line 663
    if-lt v3, v4, :cond_12

    .line 664
    .line 665
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 666
    .line 667
    .line 668
    :cond_12
    invoke-virtual {v1}, Lkd;->ao()Z

    .line 669
    .line 670
    .line 671
    move-result v1

    .line 672
    if-eqz v1, :cond_14

    .line 673
    .line 674
    iget-object v1, v10, Lku;->a:Landroid/view/View;

    .line 675
    .line 676
    invoke-static {v1}, Lkd;->bM(Landroid/view/View;)I

    .line 677
    .line 678
    .line 679
    move-result v3

    .line 680
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getPaddingTop()I

    .line 681
    .line 682
    .line 683
    move-result v4

    .line 684
    if-gt v3, v4, :cond_13

    .line 685
    .line 686
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 687
    .line 688
    .line 689
    :cond_13
    invoke-static {v1}, Lkd;->bJ(Landroid/view/View;)I

    .line 690
    .line 691
    .line 692
    move-result v1

    .line 693
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getHeight()I

    .line 694
    .line 695
    .line 696
    move-result v3

    .line 697
    invoke-virtual {v0}, Landroid/support/v7/widget/RecyclerView;->getPaddingBottom()I

    .line 698
    .line 699
    .line 700
    move-result v4

    .line 701
    sub-int/2addr v3, v4

    .line 702
    if-lt v1, v3, :cond_14

    .line 703
    .line 704
    invoke-virtual {v0, v2}, Landroid/support/v7/widget/RecyclerView;->ad(I)V

    .line 705
    .line 706
    .line 707
    :cond_14
    :goto_6
    return-void
.end method

.method public final j(Landroid/graphics/Canvas;Landroid/support/v7/widget/RecyclerView;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lmg;->b:Lku;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lmg;->t:[F

    .line 6
    .line 7
    invoke-direct {p0, v0}, Lmg;->ae([F)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lmg;->b:Lku;

    .line 11
    .line 12
    iget-object p0, p0, Lmg;->l:Ljava/util/List;

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    const/4 v2, 0x0

    .line 19
    move v3, v2

    .line 20
    :goto_0
    if-ge v3, v1, :cond_1

    .line 21
    .line 22
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v4

    .line 26
    check-cast v4, Lme;

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    iget-object v6, v4, Lme;->h:Lku;

    .line 33
    .line 34
    iget v6, v4, Lme;->l:F

    .line 35
    .line 36
    iget v6, v4, Lme;->m:F

    .line 37
    .line 38
    iget v4, v4, Lme;->i:I

    .line 39
    .line 40
    invoke-virtual {p1, v5}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 41
    .line 42
    .line 43
    add-int/lit8 v3, v3, 0x1

    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_1
    if-eqz v0, :cond_3

    .line 47
    .line 48
    invoke-virtual {p1}, Landroid/graphics/Canvas;->save()I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    invoke-virtual {p1, v0}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 53
    .line 54
    .line 55
    goto :goto_2

    .line 56
    :goto_1
    if-ltz v1, :cond_4

    .line 57
    .line 58
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p1

    .line 62
    check-cast p1, Lme;

    .line 63
    .line 64
    iget-boolean v0, p1, Lme;->o:Z

    .line 65
    .line 66
    if-eqz v0, :cond_2

    .line 67
    .line 68
    iget-boolean p1, p1, Lme;->k:Z

    .line 69
    .line 70
    if-nez p1, :cond_3

    .line 71
    .line 72
    invoke-interface {p0, v1}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    goto :goto_2

    .line 76
    :cond_2
    const/4 p1, 0x1

    .line 77
    move v2, p1

    .line 78
    :cond_3
    :goto_2
    add-int/lit8 v1, v1, -0x1

    .line 79
    .line 80
    goto :goto_1

    .line 81
    :cond_4
    if-eqz v2, :cond_5

    .line 82
    .line 83
    invoke-virtual {p2}, Landroid/support/v7/widget/RecyclerView;->invalidate()V

    .line 84
    .line 85
    .line 86
    :cond_5
    return-void
.end method

.method public final k()V
    .locals 1

    .line 1
    iget-object v0, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/view/VelocityTracker;->recycle()V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lmg;->o:Landroid/view/VelocityTracker;

    .line 13
    .line 14
    return-void
.end method

.method final l(Landroid/view/View;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lmg;->p:Landroid/view/View;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    const/4 p1, 0x0

    .line 6
    iput-object p1, p0, Lmg;->p:Landroid/view/View;

    .line 7
    .line 8
    :cond_0
    return-void
.end method
