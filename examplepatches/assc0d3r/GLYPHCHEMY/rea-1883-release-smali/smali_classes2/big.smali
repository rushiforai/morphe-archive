.class public Lbig;
.super Landroidx/constraintlayout/widget/ConstraintLayout;
.source "PG"

# interfaces
.implements Lbnu;


# static fields
.field public static a:Z


# instance fields
.field protected A:Z

.field B:I

.field C:I

.field D:I

.field E:I

.field F:I

.field G:I

.field H:F

.field public I:Lbif;

.field public J:Ljava/lang/Runnable;

.field final K:Landroid/graphics/Rect;

.field final L:Lbid;

.field final M:Ljava/util/ArrayList;

.field N:I

.field private aa:J

.field private ab:J

.field private ac:Z

.field private ad:Lbic;

.field private ae:Z

.field private final af:Lbfs;

.field private final ag:Lbib;

.field private ah:Z

.field private ai:I

.field private aj:J

.field private ak:F

.field private al:I

.field private am:F

.field private an:Z

.field private ao:Z

.field private final ap:Landroid/graphics/RectF;

.field private aq:Landroid/view/View;

.field private ar:Landroid/graphics/Matrix;

.field private final as:Lcdy;

.field b:Lbil;

.field c:Landroid/view/animation/Interpolator;

.field d:Landroid/view/animation/Interpolator;

.field e:F

.field public f:I

.field public g:I

.field public h:I

.field public i:I

.field public j:I

.field public final k:Z

.field final l:Ljava/util/HashMap;

.field public m:F

.field n:F

.field public o:F

.field public p:F

.field q:Z

.field r:I

.field s:I

.field t:I

.field u:Z

.field v:F

.field w:F

.field x:J

.field y:F

.field public z:Ljava/util/concurrent/CopyOnWriteArrayList;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    invoke-direct {p0, p1}, Landroidx/constraintlayout/widget/ConstraintLayout;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    const/4 p1, 0x0

    .line 5
    iput-object p1, p0, Lbig;->d:Landroid/view/animation/Interpolator;

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    iput v0, p0, Lbig;->e:F

    .line 9
    .line 10
    const/4 v1, -0x1

    .line 11
    iput v1, p0, Lbig;->f:I

    .line 12
    .line 13
    iput v1, p0, Lbig;->g:I

    .line 14
    .line 15
    iput v1, p0, Lbig;->h:I

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    iput v1, p0, Lbig;->i:I

    .line 19
    .line 20
    iput v1, p0, Lbig;->j:I

    .line 21
    .line 22
    const/4 v2, 0x1

    .line 23
    iput-boolean v2, p0, Lbig;->k:Z

    .line 24
    .line 25
    new-instance v3, Ljava/util/HashMap;

    .line 26
    .line 27
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v3, p0, Lbig;->l:Ljava/util/HashMap;

    .line 31
    .line 32
    const-wide/16 v3, 0x0

    .line 33
    .line 34
    iput-wide v3, p0, Lbig;->aa:J

    .line 35
    .line 36
    const/high16 v3, 0x3f800000    # 1.0f

    .line 37
    .line 38
    iput v3, p0, Lbig;->m:F

    .line 39
    .line 40
    iput v0, p0, Lbig;->n:F

    .line 41
    .line 42
    iput v0, p0, Lbig;->o:F

    .line 43
    .line 44
    iput v0, p0, Lbig;->p:F

    .line 45
    .line 46
    iput-boolean v1, p0, Lbig;->q:Z

    .line 47
    .line 48
    iput v1, p0, Lbig;->r:I

    .line 49
    .line 50
    iput-boolean v1, p0, Lbig;->ae:Z

    .line 51
    .line 52
    new-instance v3, Lbfs;

    .line 53
    .line 54
    invoke-direct {v3}, Lbfs;-><init>()V

    .line 55
    .line 56
    .line 57
    iput-object v3, p0, Lbig;->af:Lbfs;

    .line 58
    .line 59
    new-instance v3, Lbib;

    .line 60
    .line 61
    invoke-direct {v3, p0}, Lbib;-><init>(Lbig;)V

    .line 62
    .line 63
    .line 64
    iput-object v3, p0, Lbig;->ag:Lbib;

    .line 65
    .line 66
    iput-boolean v1, p0, Lbig;->u:Z

    .line 67
    .line 68
    iput-boolean v1, p0, Lbig;->ah:Z

    .line 69
    .line 70
    iput-object p1, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 71
    .line 72
    iput v1, p0, Lbig;->ai:I

    .line 73
    .line 74
    const-wide/16 v3, -0x1

    .line 75
    .line 76
    iput-wide v3, p0, Lbig;->aj:J

    .line 77
    .line 78
    iput v0, p0, Lbig;->ak:F

    .line 79
    .line 80
    iput v1, p0, Lbig;->al:I

    .line 81
    .line 82
    iput v0, p0, Lbig;->am:F

    .line 83
    .line 84
    iput-boolean v1, p0, Lbig;->A:Z

    .line 85
    .line 86
    new-instance v0, Lcdy;

    .line 87
    .line 88
    invoke-direct {v0, p1, p1}, Lcdy;-><init>([B[B)V

    .line 89
    .line 90
    .line 91
    iput-object v0, p0, Lbig;->as:Lcdy;

    .line 92
    .line 93
    iput-boolean v1, p0, Lbig;->an:Z

    .line 94
    .line 95
    iput-object p1, p0, Lbig;->J:Ljava/lang/Runnable;

    .line 96
    .line 97
    new-instance v0, Landroid/graphics/Rect;

    .line 98
    .line 99
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 100
    .line 101
    .line 102
    iput-object v0, p0, Lbig;->K:Landroid/graphics/Rect;

    .line 103
    .line 104
    iput v2, p0, Lbig;->N:I

    .line 105
    .line 106
    new-instance v0, Lbid;

    .line 107
    .line 108
    invoke-direct {v0, p0}, Lbid;-><init>(Lbig;)V

    .line 109
    .line 110
    .line 111
    iput-object v0, p0, Lbig;->L:Lbid;

    .line 112
    .line 113
    iput-boolean v1, p0, Lbig;->ao:Z

    .line 114
    .line 115
    new-instance v0, Landroid/graphics/RectF;

    .line 116
    .line 117
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    .line 118
    .line 119
    .line 120
    iput-object v0, p0, Lbig;->ap:Landroid/graphics/RectF;

    .line 121
    .line 122
    iput-object p1, p0, Lbig;->aq:Landroid/view/View;

    .line 123
    .line 124
    iput-object p1, p0, Lbig;->ar:Landroid/graphics/Matrix;

    .line 125
    .line 126
    new-instance v0, Ljava/util/ArrayList;

    .line 127
    .line 128
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 129
    .line 130
    .line 131
    iput-object v0, p0, Lbig;->M:Ljava/util/ArrayList;

    .line 132
    .line 133
    invoke-direct {p0, p1}, Lbig;->L(Landroid/util/AttributeSet;)V

    .line 134
    .line 135
    .line 136
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;)V
    .locals 5

    .line 137
    invoke-direct {p0, p1, p2}, Landroidx/constraintlayout/widget/ConstraintLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;)V

    const/4 p1, 0x0

    iput-object p1, p0, Lbig;->d:Landroid/view/animation/Interpolator;

    const/4 v0, 0x0

    iput v0, p0, Lbig;->e:F

    const/4 v1, -0x1

    iput v1, p0, Lbig;->f:I

    iput v1, p0, Lbig;->g:I

    iput v1, p0, Lbig;->h:I

    const/4 v1, 0x0

    iput v1, p0, Lbig;->i:I

    iput v1, p0, Lbig;->j:I

    const/4 v2, 0x1

    iput-boolean v2, p0, Lbig;->k:Z

    new-instance v3, Ljava/util/HashMap;

    .line 138
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    iput-object v3, p0, Lbig;->l:Ljava/util/HashMap;

    const-wide/16 v3, 0x0

    iput-wide v3, p0, Lbig;->aa:J

    const/high16 v3, 0x3f800000    # 1.0f

    iput v3, p0, Lbig;->m:F

    iput v0, p0, Lbig;->n:F

    iput v0, p0, Lbig;->o:F

    iput v0, p0, Lbig;->p:F

    iput-boolean v1, p0, Lbig;->q:Z

    iput v1, p0, Lbig;->r:I

    iput-boolean v1, p0, Lbig;->ae:Z

    new-instance v3, Lbfs;

    invoke-direct {v3}, Lbfs;-><init>()V

    iput-object v3, p0, Lbig;->af:Lbfs;

    new-instance v3, Lbib;

    invoke-direct {v3, p0}, Lbib;-><init>(Lbig;)V

    iput-object v3, p0, Lbig;->ag:Lbib;

    iput-boolean v1, p0, Lbig;->u:Z

    iput-boolean v1, p0, Lbig;->ah:Z

    iput-object p1, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    iput v1, p0, Lbig;->ai:I

    const-wide/16 v3, -0x1

    iput-wide v3, p0, Lbig;->aj:J

    iput v0, p0, Lbig;->ak:F

    iput v1, p0, Lbig;->al:I

    iput v0, p0, Lbig;->am:F

    iput-boolean v1, p0, Lbig;->A:Z

    new-instance v0, Lcdy;

    .line 139
    invoke-direct {v0, p1, p1}, Lcdy;-><init>([B[B)V

    iput-object v0, p0, Lbig;->as:Lcdy;

    iput-boolean v1, p0, Lbig;->an:Z

    iput-object p1, p0, Lbig;->J:Ljava/lang/Runnable;

    .line 140
    new-instance v0, Landroid/graphics/Rect;

    .line 141
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    iput-object v0, p0, Lbig;->K:Landroid/graphics/Rect;

    iput v2, p0, Lbig;->N:I

    new-instance v0, Lbid;

    .line 142
    invoke-direct {v0, p0}, Lbid;-><init>(Lbig;)V

    iput-object v0, p0, Lbig;->L:Lbid;

    iput-boolean v1, p0, Lbig;->ao:Z

    new-instance v0, Landroid/graphics/RectF;

    .line 143
    invoke-direct {v0}, Landroid/graphics/RectF;-><init>()V

    iput-object v0, p0, Lbig;->ap:Landroid/graphics/RectF;

    iput-object p1, p0, Lbig;->aq:Landroid/view/View;

    iput-object p1, p0, Lbig;->ar:Landroid/graphics/Matrix;

    new-instance p1, Ljava/util/ArrayList;

    .line 144
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lbig;->M:Ljava/util/ArrayList;

    .line 145
    invoke-direct {p0, p2}, Lbig;->L(Landroid/util/AttributeSet;)V

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V
    .locals 4

    .line 146
    invoke-direct {p0, p1, p2, p3}, Landroidx/constraintlayout/widget/ConstraintLayout;-><init>(Landroid/content/Context;Landroid/util/AttributeSet;I)V

    const/4 p1, 0x0

    iput-object p1, p0, Lbig;->d:Landroid/view/animation/Interpolator;

    const/4 p3, 0x0

    iput p3, p0, Lbig;->e:F

    const/4 v0, -0x1

    iput v0, p0, Lbig;->f:I

    iput v0, p0, Lbig;->g:I

    iput v0, p0, Lbig;->h:I

    const/4 v0, 0x0

    iput v0, p0, Lbig;->i:I

    iput v0, p0, Lbig;->j:I

    const/4 v1, 0x1

    iput-boolean v1, p0, Lbig;->k:Z

    new-instance v2, Ljava/util/HashMap;

    .line 147
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    iput-object v2, p0, Lbig;->l:Ljava/util/HashMap;

    const-wide/16 v2, 0x0

    iput-wide v2, p0, Lbig;->aa:J

    const/high16 v2, 0x3f800000    # 1.0f

    iput v2, p0, Lbig;->m:F

    iput p3, p0, Lbig;->n:F

    iput p3, p0, Lbig;->o:F

    iput p3, p0, Lbig;->p:F

    iput-boolean v0, p0, Lbig;->q:Z

    iput v0, p0, Lbig;->r:I

    iput-boolean v0, p0, Lbig;->ae:Z

    new-instance v2, Lbfs;

    invoke-direct {v2}, Lbfs;-><init>()V

    iput-object v2, p0, Lbig;->af:Lbfs;

    new-instance v2, Lbib;

    invoke-direct {v2, p0}, Lbib;-><init>(Lbig;)V

    iput-object v2, p0, Lbig;->ag:Lbib;

    iput-boolean v0, p0, Lbig;->u:Z

    iput-boolean v0, p0, Lbig;->ah:Z

    iput-object p1, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    iput v0, p0, Lbig;->ai:I

    const-wide/16 v2, -0x1

    iput-wide v2, p0, Lbig;->aj:J

    iput p3, p0, Lbig;->ak:F

    iput v0, p0, Lbig;->al:I

    iput p3, p0, Lbig;->am:F

    iput-boolean v0, p0, Lbig;->A:Z

    new-instance p3, Lcdy;

    .line 148
    invoke-direct {p3, p1, p1}, Lcdy;-><init>([B[B)V

    iput-object p3, p0, Lbig;->as:Lcdy;

    iput-boolean v0, p0, Lbig;->an:Z

    iput-object p1, p0, Lbig;->J:Ljava/lang/Runnable;

    .line 149
    new-instance p3, Landroid/graphics/Rect;

    .line 150
    invoke-direct {p3}, Landroid/graphics/Rect;-><init>()V

    iput-object p3, p0, Lbig;->K:Landroid/graphics/Rect;

    iput v1, p0, Lbig;->N:I

    new-instance p3, Lbid;

    .line 151
    invoke-direct {p3, p0}, Lbid;-><init>(Lbig;)V

    iput-object p3, p0, Lbig;->L:Lbid;

    iput-boolean v0, p0, Lbig;->ao:Z

    new-instance p3, Landroid/graphics/RectF;

    .line 152
    invoke-direct {p3}, Landroid/graphics/RectF;-><init>()V

    iput-object p3, p0, Lbig;->ap:Landroid/graphics/RectF;

    iput-object p1, p0, Lbig;->aq:Landroid/view/View;

    iput-object p1, p0, Lbig;->ar:Landroid/graphics/Matrix;

    new-instance p1, Ljava/util/ArrayList;

    .line 153
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    iput-object p1, p0, Lbig;->M:Ljava/util/ArrayList;

    .line 154
    invoke-direct {p0, p2}, Lbig;->L(Landroid/util/AttributeSet;)V

    return-void
.end method

.method private final K()V
    .locals 4

    .line 1
    iget-object v0, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    iget v0, p0, Lbig;->am:F

    .line 12
    .line 13
    iget v1, p0, Lbig;->n:F

    .line 14
    .line 15
    cmpl-float v0, v0, v1

    .line 16
    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    iget v0, p0, Lbig;->al:I

    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    const/4 v2, -0x1

    .line 23
    if-eq v0, v2, :cond_0

    .line 24
    .line 25
    iget-object v0, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 26
    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 34
    .line 35
    .line 36
    move-result v3

    .line 37
    if-eqz v3, :cond_0

    .line 38
    .line 39
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lbhz;

    .line 44
    .line 45
    throw v1

    .line 46
    :cond_0
    iput v2, p0, Lbig;->al:I

    .line 47
    .line 48
    iget v0, p0, Lbig;->n:F

    .line 49
    .line 50
    iput v0, p0, Lbig;->am:F

    .line 51
    .line 52
    iget-object p0, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 53
    .line 54
    if-eqz p0, :cond_1

    .line 55
    .line 56
    invoke-virtual {p0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v0

    .line 64
    if-eqz v0, :cond_1

    .line 65
    .line 66
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    check-cast p0, Lbhz;

    .line 71
    .line 72
    throw v1

    .line 73
    :cond_1
    return-void
.end method

.method private final L(Landroid/util/AttributeSet;)V
    .locals 13

    .line 1
    invoke-virtual {p0}, Lbig;->isInEditMode()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    sput-boolean v0, Lbig;->a:Z

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    const/4 v1, 0x0

    .line 9
    const-string v2, "MotionLayout"

    .line 10
    .line 11
    if-eqz p1, :cond_9

    .line 12
    .line 13
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    sget-object v4, Lbjh;->l:[I

    .line 18
    .line 19
    invoke-virtual {v3, p1, v4}, Landroid/content/Context;->obtainStyledAttributes(Landroid/util/AttributeSet;[I)Landroid/content/res/TypedArray;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->getIndexCount()I

    .line 24
    .line 25
    .line 26
    move-result v3

    .line 27
    const/4 v4, 0x1

    .line 28
    move v5, v1

    .line 29
    move v6, v4

    .line 30
    :goto_0
    if-ge v5, v3, :cond_7

    .line 31
    .line 32
    invoke-virtual {p1, v5}, Landroid/content/res/TypedArray;->getIndex(I)I

    .line 33
    .line 34
    .line 35
    move-result v7

    .line 36
    const/4 v8, 0x2

    .line 37
    if-ne v7, v8, :cond_0

    .line 38
    .line 39
    invoke-virtual {p1, v8, v0}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 40
    .line 41
    .line 42
    move-result v7

    .line 43
    new-instance v8, Lbil;

    .line 44
    .line 45
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 46
    .line 47
    .line 48
    move-result-object v9

    .line 49
    invoke-direct {v8, v9, p0, v7}, Lbil;-><init>(Landroid/content/Context;Lbig;I)V

    .line 50
    .line 51
    .line 52
    iput-object v8, p0, Lbig;->b:Lbil;

    .line 53
    .line 54
    goto :goto_1

    .line 55
    :cond_0
    if-ne v7, v4, :cond_1

    .line 56
    .line 57
    invoke-virtual {p1, v4, v0}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 58
    .line 59
    .line 60
    move-result v7

    .line 61
    iput v7, p0, Lbig;->g:I

    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_1
    const/4 v9, 0x4

    .line 65
    if-ne v7, v9, :cond_2

    .line 66
    .line 67
    const/4 v7, 0x0

    .line 68
    invoke-virtual {p1, v9, v7}, Landroid/content/res/TypedArray;->getFloat(IF)F

    .line 69
    .line 70
    .line 71
    move-result v7

    .line 72
    iput v7, p0, Lbig;->p:F

    .line 73
    .line 74
    iput-boolean v4, p0, Lbig;->q:Z

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_2
    if-nez v7, :cond_3

    .line 78
    .line 79
    invoke-virtual {p1, v1, v6}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 80
    .line 81
    .line 82
    move-result v6

    .line 83
    goto :goto_1

    .line 84
    :cond_3
    const/4 v9, 0x5

    .line 85
    if-ne v7, v9, :cond_5

    .line 86
    .line 87
    iget v7, p0, Lbig;->r:I

    .line 88
    .line 89
    if-nez v7, :cond_6

    .line 90
    .line 91
    invoke-virtual {p1, v9, v1}, Landroid/content/res/TypedArray;->getBoolean(IZ)Z

    .line 92
    .line 93
    .line 94
    move-result v7

    .line 95
    if-eq v4, v7, :cond_4

    .line 96
    .line 97
    move v8, v1

    .line 98
    :cond_4
    iput v8, p0, Lbig;->r:I

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :cond_5
    const/4 v8, 0x3

    .line 102
    if-ne v7, v8, :cond_6

    .line 103
    .line 104
    invoke-virtual {p1, v8, v1}, Landroid/content/res/TypedArray;->getInt(II)I

    .line 105
    .line 106
    .line 107
    move-result v7

    .line 108
    iput v7, p0, Lbig;->r:I

    .line 109
    .line 110
    :cond_6
    :goto_1
    add-int/lit8 v5, v5, 0x1

    .line 111
    .line 112
    goto :goto_0

    .line 113
    :cond_7
    invoke-virtual {p1}, Landroid/content/res/TypedArray;->recycle()V

    .line 114
    .line 115
    .line 116
    iget-object p1, p0, Lbig;->b:Lbil;

    .line 117
    .line 118
    if-nez p1, :cond_8

    .line 119
    .line 120
    const-string p1, "WARNING NO app:layoutDescription tag"

    .line 121
    .line 122
    invoke-static {v2, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 123
    .line 124
    .line 125
    :cond_8
    if-nez v6, :cond_9

    .line 126
    .line 127
    const/4 p1, 0x0

    .line 128
    iput-object p1, p0, Lbig;->b:Lbil;

    .line 129
    .line 130
    :cond_9
    iget p1, p0, Lbig;->r:I

    .line 131
    .line 132
    if-eqz p1, :cond_18

    .line 133
    .line 134
    iget-object p1, p0, Lbig;->b:Lbil;

    .line 135
    .line 136
    if-nez p1, :cond_a

    .line 137
    .line 138
    const-string p1, "CHECK: motion scene not set! set \"app:layoutDescription=\"@xml/file\""

    .line 139
    .line 140
    invoke-static {v2, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 141
    .line 142
    .line 143
    goto/16 :goto_6

    .line 144
    .line 145
    :cond_a
    invoke-virtual {p1}, Lbil;->f()I

    .line 146
    .line 147
    .line 148
    move-result v3

    .line 149
    invoke-virtual {p1}, Lbil;->f()I

    .line 150
    .line 151
    .line 152
    move-result v4

    .line 153
    invoke-virtual {p1, v4}, Lbil;->m(I)Lbjd;

    .line 154
    .line 155
    .line 156
    move-result-object p1

    .line 157
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 158
    .line 159
    .line 160
    move-result-object v4

    .line 161
    invoke-static {v4, v3}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object v3

    .line 165
    invoke-virtual {p0}, Lbig;->getChildCount()I

    .line 166
    .line 167
    .line 168
    move-result v4

    .line 169
    move v5, v1

    .line 170
    :goto_2
    const-string v6, "CHECK: "

    .line 171
    .line 172
    if-ge v5, v4, :cond_d

    .line 173
    .line 174
    invoke-virtual {p0, v5}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 175
    .line 176
    .line 177
    move-result-object v7

    .line 178
    invoke-virtual {v7}, Landroid/view/View;->getId()I

    .line 179
    .line 180
    .line 181
    move-result v8

    .line 182
    if-ne v8, v0, :cond_b

    .line 183
    .line 184
    new-instance v8, Ljava/lang/StringBuilder;

    .line 185
    .line 186
    invoke-direct {v8, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 190
    .line 191
    .line 192
    const-string v9, " ALL VIEWS SHOULD HAVE ID\'s "

    .line 193
    .line 194
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 195
    .line 196
    .line 197
    invoke-virtual {v7}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 198
    .line 199
    .line 200
    move-result-object v9

    .line 201
    invoke-virtual {v9}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 202
    .line 203
    .line 204
    move-result-object v9

    .line 205
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 206
    .line 207
    .line 208
    const-string v9, " does not!"

    .line 209
    .line 210
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 211
    .line 212
    .line 213
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 214
    .line 215
    .line 216
    move-result-object v8

    .line 217
    invoke-static {v2, v8}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 218
    .line 219
    .line 220
    move v8, v0

    .line 221
    :cond_b
    invoke-virtual {p1, v8}, Lbjd;->e(I)Lbiy;

    .line 222
    .line 223
    .line 224
    move-result-object v8

    .line 225
    if-nez v8, :cond_c

    .line 226
    .line 227
    new-instance v8, Ljava/lang/StringBuilder;

    .line 228
    .line 229
    invoke-direct {v8, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 233
    .line 234
    .line 235
    const-string v6, " NO CONSTRAINTS for "

    .line 236
    .line 237
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 238
    .line 239
    .line 240
    invoke-static {v7}, Lbhi;->b(Landroid/view/View;)Ljava/lang/String;

    .line 241
    .line 242
    .line 243
    move-result-object v6

    .line 244
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 245
    .line 246
    .line 247
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 248
    .line 249
    .line 250
    move-result-object v6

    .line 251
    invoke-static {v2, v6}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 252
    .line 253
    .line 254
    :cond_c
    add-int/lit8 v5, v5, 0x1

    .line 255
    .line 256
    goto :goto_2

    .line 257
    :cond_d
    iget-object v4, p1, Lbjd;->g:Ljava/util/HashMap;

    .line 258
    .line 259
    invoke-virtual {v4}, Ljava/util/HashMap;->keySet()Ljava/util/Set;

    .line 260
    .line 261
    .line 262
    move-result-object v4

    .line 263
    new-array v5, v1, [Ljava/lang/Integer;

    .line 264
    .line 265
    invoke-interface {v4, v5}, Ljava/util/Set;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v4

    .line 269
    check-cast v4, [Ljava/lang/Integer;

    .line 270
    .line 271
    array-length v5, v4

    .line 272
    new-array v7, v5, [I

    .line 273
    .line 274
    move v8, v1

    .line 275
    :goto_3
    if-ge v8, v5, :cond_e

    .line 276
    .line 277
    aget-object v9, v4, v8

    .line 278
    .line 279
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 280
    .line 281
    .line 282
    move-result v9

    .line 283
    aput v9, v7, v8

    .line 284
    .line 285
    add-int/lit8 v8, v8, 0x1

    .line 286
    .line 287
    goto :goto_3

    .line 288
    :cond_e
    move v4, v1

    .line 289
    :goto_4
    if-ge v4, v5, :cond_12

    .line 290
    .line 291
    aget v8, v7, v4

    .line 292
    .line 293
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 294
    .line 295
    .line 296
    move-result-object v9

    .line 297
    invoke-static {v9, v8}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 298
    .line 299
    .line 300
    move-result-object v9

    .line 301
    aget v10, v7, v4

    .line 302
    .line 303
    invoke-virtual {p0, v10}, Lbig;->findViewById(I)Landroid/view/View;

    .line 304
    .line 305
    .line 306
    move-result-object v10

    .line 307
    if-nez v10, :cond_f

    .line 308
    .line 309
    const-string v10, " NO View matches id "

    .line 310
    .line 311
    invoke-static {v9, v3, v6, v10}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 312
    .line 313
    .line 314
    move-result-object v10

    .line 315
    invoke-static {v2, v10}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 316
    .line 317
    .line 318
    :cond_f
    invoke-virtual {p1, v8}, Lbjd;->a(I)I

    .line 319
    .line 320
    .line 321
    move-result v10

    .line 322
    const-string v11, ") no LAYOUT_HEIGHT"

    .line 323
    .line 324
    const/16 v12, 0x28

    .line 325
    .line 326
    if-ne v10, v0, :cond_10

    .line 327
    .line 328
    new-instance v10, Ljava/lang/StringBuilder;

    .line 329
    .line 330
    invoke-direct {v10, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    invoke-virtual {v10, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 334
    .line 335
    .line 336
    invoke-virtual {v10, v12}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 337
    .line 338
    .line 339
    invoke-virtual {v10, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 340
    .line 341
    .line 342
    invoke-virtual {v10, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 343
    .line 344
    .line 345
    invoke-virtual {v10}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 346
    .line 347
    .line 348
    move-result-object v10

    .line 349
    invoke-static {v2, v10}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 350
    .line 351
    .line 352
    :cond_10
    invoke-virtual {p1, v8}, Lbjd;->b(I)I

    .line 353
    .line 354
    .line 355
    move-result v8

    .line 356
    if-ne v8, v0, :cond_11

    .line 357
    .line 358
    new-instance v8, Ljava/lang/StringBuilder;

    .line 359
    .line 360
    invoke-direct {v8, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 361
    .line 362
    .line 363
    invoke-virtual {v8, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 364
    .line 365
    .line 366
    invoke-virtual {v8, v12}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 367
    .line 368
    .line 369
    invoke-virtual {v8, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 370
    .line 371
    .line 372
    invoke-virtual {v8, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 373
    .line 374
    .line 375
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 376
    .line 377
    .line 378
    move-result-object v8

    .line 379
    invoke-static {v2, v8}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 380
    .line 381
    .line 382
    :cond_11
    add-int/lit8 v4, v4, 0x1

    .line 383
    .line 384
    goto :goto_4

    .line 385
    :cond_12
    new-instance p1, Landroid/util/SparseIntArray;

    .line 386
    .line 387
    invoke-direct {p1}, Landroid/util/SparseIntArray;-><init>()V

    .line 388
    .line 389
    .line 390
    new-instance v3, Landroid/util/SparseIntArray;

    .line 391
    .line 392
    invoke-direct {v3}, Landroid/util/SparseIntArray;-><init>()V

    .line 393
    .line 394
    .line 395
    iget-object v4, p0, Lbig;->b:Lbil;

    .line 396
    .line 397
    iget-object v4, v4, Lbil;->c:Ljava/util/ArrayList;

    .line 398
    .line 399
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 400
    .line 401
    .line 402
    move-result v5

    .line 403
    :goto_5
    if-ge v1, v5, :cond_18

    .line 404
    .line 405
    invoke-interface {v4, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    move-result-object v6

    .line 409
    check-cast v6, Lbik;

    .line 410
    .line 411
    iget-object v7, p0, Lbig;->b:Lbil;

    .line 412
    .line 413
    iget-object v7, v7, Lbil;->b:Lbik;

    .line 414
    .line 415
    iget v7, v6, Lbik;->c:I

    .line 416
    .line 417
    iget v8, v6, Lbik;->b:I

    .line 418
    .line 419
    if-ne v7, v8, :cond_13

    .line 420
    .line 421
    const-string v7, "CHECK: start and end constraint set should not be the same!"

    .line 422
    .line 423
    invoke-static {v2, v7}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 424
    .line 425
    .line 426
    :cond_13
    iget v7, v6, Lbik;->c:I

    .line 427
    .line 428
    iget v6, v6, Lbik;->b:I

    .line 429
    .line 430
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 431
    .line 432
    .line 433
    move-result-object v8

    .line 434
    invoke-static {v8, v7}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 435
    .line 436
    .line 437
    move-result-object v8

    .line 438
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 439
    .line 440
    .line 441
    move-result-object v9

    .line 442
    invoke-static {v9, v6}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 443
    .line 444
    .line 445
    move-result-object v9

    .line 446
    invoke-virtual {p1, v7}, Landroid/util/SparseIntArray;->get(I)I

    .line 447
    .line 448
    .line 449
    move-result v10

    .line 450
    const-string v11, "->"

    .line 451
    .line 452
    if-ne v10, v6, :cond_14

    .line 453
    .line 454
    const-string v10, "CHECK: two transitions with the same start and end "

    .line 455
    .line 456
    invoke-static {v9, v8, v10, v11}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 457
    .line 458
    .line 459
    move-result-object v10

    .line 460
    invoke-static {v2, v10}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 461
    .line 462
    .line 463
    :cond_14
    invoke-virtual {v3, v6}, Landroid/util/SparseIntArray;->get(I)I

    .line 464
    .line 465
    .line 466
    move-result v10

    .line 467
    if-ne v10, v7, :cond_15

    .line 468
    .line 469
    const-string v10, "CHECK: you can\'t have reverse transitions"

    .line 470
    .line 471
    invoke-static {v9, v8, v10, v11}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 472
    .line 473
    .line 474
    move-result-object v9

    .line 475
    invoke-static {v2, v9}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 476
    .line 477
    .line 478
    :cond_15
    invoke-virtual {p1, v7, v6}, Landroid/util/SparseIntArray;->put(II)V

    .line 479
    .line 480
    .line 481
    invoke-virtual {v3, v6, v7}, Landroid/util/SparseIntArray;->put(II)V

    .line 482
    .line 483
    .line 484
    iget-object v9, p0, Lbig;->b:Lbil;

    .line 485
    .line 486
    invoke-virtual {v9, v7}, Lbil;->m(I)Lbjd;

    .line 487
    .line 488
    .line 489
    move-result-object v7

    .line 490
    if-nez v7, :cond_16

    .line 491
    .line 492
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v7

    .line 496
    const-string v9, " no such constraintSetStart "

    .line 497
    .line 498
    invoke-virtual {v9, v7}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 499
    .line 500
    .line 501
    move-result-object v7

    .line 502
    invoke-static {v2, v7}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 503
    .line 504
    .line 505
    :cond_16
    iget-object v7, p0, Lbig;->b:Lbil;

    .line 506
    .line 507
    invoke-virtual {v7, v6}, Lbil;->m(I)Lbjd;

    .line 508
    .line 509
    .line 510
    move-result-object v6

    .line 511
    if-nez v6, :cond_17

    .line 512
    .line 513
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 514
    .line 515
    .line 516
    move-result-object v6

    .line 517
    const-string v7, " no such constraintSetEnd "

    .line 518
    .line 519
    invoke-virtual {v7, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 520
    .line 521
    .line 522
    move-result-object v6

    .line 523
    invoke-static {v2, v6}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 524
    .line 525
    .line 526
    :cond_17
    add-int/lit8 v1, v1, 0x1

    .line 527
    .line 528
    goto :goto_5

    .line 529
    :cond_18
    :goto_6
    iget p1, p0, Lbig;->g:I

    .line 530
    .line 531
    if-ne p1, v0, :cond_19

    .line 532
    .line 533
    iget-object p1, p0, Lbig;->b:Lbil;

    .line 534
    .line 535
    if-eqz p1, :cond_19

    .line 536
    .line 537
    invoke-virtual {p1}, Lbil;->f()I

    .line 538
    .line 539
    .line 540
    move-result v0

    .line 541
    iput v0, p0, Lbig;->g:I

    .line 542
    .line 543
    invoke-virtual {p1}, Lbil;->f()I

    .line 544
    .line 545
    .line 546
    move-result v0

    .line 547
    iput v0, p0, Lbig;->f:I

    .line 548
    .line 549
    invoke-virtual {p1}, Lbil;->e()I

    .line 550
    .line 551
    .line 552
    move-result p1

    .line 553
    iput p1, p0, Lbig;->h:I

    .line 554
    .line 555
    :cond_19
    return-void
.end method

.method private final M()V
    .locals 6

    .line 1
    iget-object v0, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_2

    .line 10
    .line 11
    iget-object v0, p0, Lbig;->M:Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    const/4 v2, 0x0

    .line 18
    :goto_0
    if-ge v2, v1, :cond_1

    .line 19
    .line 20
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Ljava/lang/Integer;

    .line 25
    .line 26
    iget-object v4, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 27
    .line 28
    if-eqz v4, :cond_0

    .line 29
    .line 30
    invoke-virtual {v4}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v5

    .line 38
    if-eqz v5, :cond_0

    .line 39
    .line 40
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lbhz;

    .line 45
    .line 46
    invoke-virtual {v3}, Ljava/lang/Integer;->intValue()I

    .line 47
    .line 48
    .line 49
    const/4 p0, 0x0

    .line 50
    throw p0

    .line 51
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 55
    .line 56
    .line 57
    :cond_2
    return-void
.end method

.method private final N(FFLandroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 9

    .line 1
    instance-of v0, p3, Landroid/view/ViewGroup;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    move-object v0, p3

    .line 8
    check-cast v0, Landroid/view/ViewGroup;

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/view/ViewGroup;->getChildCount()I

    .line 11
    .line 12
    .line 13
    move-result v3

    .line 14
    add-int/lit8 v3, v3, -0x1

    .line 15
    .line 16
    :goto_0
    if-ltz v3, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0, v3}, Landroid/view/ViewGroup;->getChildAt(I)Landroid/view/View;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    invoke-virtual {v4}, Landroid/view/View;->getLeft()I

    .line 23
    .line 24
    .line 25
    move-result v5

    .line 26
    int-to-float v5, v5

    .line 27
    add-float/2addr v5, p1

    .line 28
    invoke-virtual {p3}, Landroid/view/View;->getScrollX()I

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    int-to-float v6, v6

    .line 33
    invoke-virtual {v4}, Landroid/view/View;->getTop()I

    .line 34
    .line 35
    .line 36
    move-result v7

    .line 37
    int-to-float v7, v7

    .line 38
    add-float/2addr v7, p2

    .line 39
    invoke-virtual {p3}, Landroid/view/View;->getScrollY()I

    .line 40
    .line 41
    .line 42
    move-result v8

    .line 43
    int-to-float v8, v8

    .line 44
    sub-float/2addr v5, v6

    .line 45
    sub-float/2addr v7, v8

    .line 46
    invoke-direct {p0, v5, v7, v4, p4}, Lbig;->N(FFLandroid/view/View;Landroid/view/MotionEvent;)Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    if-eqz v4, :cond_0

    .line 51
    .line 52
    move v2, v1

    .line 53
    goto :goto_1

    .line 54
    :cond_0
    add-int/lit8 v3, v3, -0x1

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_1
    :goto_1
    if-nez v2, :cond_5

    .line 58
    .line 59
    iget-object v0, p0, Lbig;->ap:Landroid/graphics/RectF;

    .line 60
    .line 61
    invoke-virtual {p3}, Landroid/view/View;->getRight()I

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    int-to-float v3, v3

    .line 66
    add-float/2addr v3, p1

    .line 67
    invoke-virtual {p3}, Landroid/view/View;->getLeft()I

    .line 68
    .line 69
    .line 70
    move-result v4

    .line 71
    int-to-float v4, v4

    .line 72
    invoke-virtual {p3}, Landroid/view/View;->getBottom()I

    .line 73
    .line 74
    .line 75
    move-result v5

    .line 76
    int-to-float v5, v5

    .line 77
    add-float/2addr v5, p2

    .line 78
    invoke-virtual {p3}, Landroid/view/View;->getTop()I

    .line 79
    .line 80
    .line 81
    move-result v6

    .line 82
    int-to-float v6, v6

    .line 83
    sub-float/2addr v3, v4

    .line 84
    sub-float/2addr v5, v6

    .line 85
    invoke-virtual {v0, p1, p2, v3, v5}, Landroid/graphics/RectF;->set(FFFF)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {p4}, Landroid/view/MotionEvent;->getAction()I

    .line 89
    .line 90
    .line 91
    move-result v3

    .line 92
    if-nez v3, :cond_2

    .line 93
    .line 94
    invoke-virtual {p4}, Landroid/view/MotionEvent;->getX()F

    .line 95
    .line 96
    .line 97
    move-result v3

    .line 98
    invoke-virtual {p4}, Landroid/view/MotionEvent;->getY()F

    .line 99
    .line 100
    .line 101
    move-result v4

    .line 102
    invoke-virtual {v0, v3, v4}, Landroid/graphics/RectF;->contains(FF)Z

    .line 103
    .line 104
    .line 105
    move-result v0

    .line 106
    if-eqz v0, :cond_5

    .line 107
    .line 108
    :cond_2
    neg-float p1, p1

    .line 109
    neg-float p2, p2

    .line 110
    invoke-virtual {p3}, Landroid/view/View;->getMatrix()Landroid/graphics/Matrix;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    invoke-virtual {v0}, Landroid/graphics/Matrix;->isIdentity()Z

    .line 115
    .line 116
    .line 117
    move-result v3

    .line 118
    if-eqz v3, :cond_3

    .line 119
    .line 120
    invoke-virtual {p4, p1, p2}, Landroid/view/MotionEvent;->offsetLocation(FF)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {p3, p4}, Landroid/view/View;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 124
    .line 125
    .line 126
    move-result p0

    .line 127
    neg-float p1, p1

    .line 128
    neg-float p2, p2

    .line 129
    invoke-virtual {p4, p1, p2}, Landroid/view/MotionEvent;->offsetLocation(FF)V

    .line 130
    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_3
    invoke-static {p4}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 134
    .line 135
    .line 136
    move-result-object p4

    .line 137
    invoke-virtual {p4, p1, p2}, Landroid/view/MotionEvent;->offsetLocation(FF)V

    .line 138
    .line 139
    .line 140
    iget-object p1, p0, Lbig;->ar:Landroid/graphics/Matrix;

    .line 141
    .line 142
    if-nez p1, :cond_4

    .line 143
    .line 144
    new-instance p1, Landroid/graphics/Matrix;

    .line 145
    .line 146
    invoke-direct {p1}, Landroid/graphics/Matrix;-><init>()V

    .line 147
    .line 148
    .line 149
    iput-object p1, p0, Lbig;->ar:Landroid/graphics/Matrix;

    .line 150
    .line 151
    :cond_4
    invoke-virtual {v0, p1}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 152
    .line 153
    .line 154
    iget-object p0, p0, Lbig;->ar:Landroid/graphics/Matrix;

    .line 155
    .line 156
    invoke-virtual {p4, p0}, Landroid/view/MotionEvent;->transform(Landroid/graphics/Matrix;)V

    .line 157
    .line 158
    .line 159
    invoke-virtual {p3, p4}, Landroid/view/View;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 160
    .line 161
    .line 162
    move-result p0

    .line 163
    invoke-virtual {p4}, Landroid/view/MotionEvent;->recycle()V

    .line 164
    .line 165
    .line 166
    :goto_2
    if-nez p0, :cond_6

    .line 167
    .line 168
    :cond_5
    move v1, v2

    .line 169
    :cond_6
    return v1
.end method


# virtual methods
.method public final A(I)V
    .locals 3

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-virtual {p0, v0}, Lbig;->z(I)V

    .line 3
    .line 4
    .line 5
    iput p1, p0, Lbig;->g:I

    .line 6
    .line 7
    const/4 v0, -0x1

    .line 8
    iput v0, p0, Lbig;->f:I

    .line 9
    .line 10
    iput v0, p0, Lbig;->h:I

    .line 11
    .line 12
    iget-object v1, p0, Lbig;->U:Lbiw;

    .line 13
    .line 14
    if-eqz v1, :cond_7

    .line 15
    .line 16
    iget p0, v1, Lbiw;->b:I

    .line 17
    .line 18
    if-ne p0, p1, :cond_4

    .line 19
    .line 20
    if-ne p1, v0, :cond_0

    .line 21
    .line 22
    iget-object p0, v1, Lbiw;->d:Landroid/util/SparseArray;

    .line 23
    .line 24
    const/4 p1, 0x0

    .line 25
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->valueAt(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Lbmp;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    iget-object p1, v1, Lbiw;->d:Landroid/util/SparseArray;

    .line 33
    .line 34
    invoke-virtual {p1, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lbmp;

    .line 39
    .line 40
    :goto_0
    iget p1, v1, Lbiw;->c:I

    .line 41
    .line 42
    if-eq p1, v0, :cond_1

    .line 43
    .line 44
    iget-object v2, p0, Lbmp;->d:Ljava/lang/Object;

    .line 45
    .line 46
    check-cast v2, Ljava/util/ArrayList;

    .line 47
    .line 48
    invoke-virtual {v2, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p1

    .line 52
    check-cast p1, Lbiv;

    .line 53
    .line 54
    invoke-virtual {p1}, Lbiv;->a()Z

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-nez p1, :cond_8

    .line 59
    .line 60
    :cond_1
    invoke-virtual {p0}, Lbmp;->a()I

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    iget v2, v1, Lbiw;->c:I

    .line 65
    .line 66
    if-eq v2, p1, :cond_8

    .line 67
    .line 68
    if-ne p1, v0, :cond_2

    .line 69
    .line 70
    const/4 v2, 0x0

    .line 71
    goto :goto_1

    .line 72
    :cond_2
    iget-object v2, p0, Lbmp;->d:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v2, Ljava/util/ArrayList;

    .line 75
    .line 76
    invoke-virtual {v2, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    check-cast v2, Lbiv;

    .line 81
    .line 82
    iget-object v2, v2, Lbiv;->f:Lbjd;

    .line 83
    .line 84
    :goto_1
    if-ne p1, v0, :cond_3

    .line 85
    .line 86
    iget p0, p0, Lbmp;->b:I

    .line 87
    .line 88
    goto :goto_2

    .line 89
    :cond_3
    iget-object p0, p0, Lbmp;->d:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p0, Ljava/util/ArrayList;

    .line 92
    .line 93
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    check-cast p0, Lbiv;

    .line 98
    .line 99
    iget p0, p0, Lbiv;->e:I

    .line 100
    .line 101
    :goto_2
    if-eqz v2, :cond_8

    .line 102
    .line 103
    iput p1, v1, Lbiw;->c:I

    .line 104
    .line 105
    iget-object p0, v1, Lbiw;->a:Landroidx/constraintlayout/widget/ConstraintLayout;

    .line 106
    .line 107
    invoke-virtual {v2, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 108
    .line 109
    .line 110
    goto :goto_5

    .line 111
    :cond_4
    iput p1, v1, Lbiw;->b:I

    .line 112
    .line 113
    iget-object p0, v1, Lbiw;->d:Landroid/util/SparseArray;

    .line 114
    .line 115
    invoke-virtual {p0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    check-cast p0, Lbmp;

    .line 120
    .line 121
    invoke-virtual {p0}, Lbmp;->a()I

    .line 122
    .line 123
    .line 124
    move-result p1

    .line 125
    if-ne p1, v0, :cond_5

    .line 126
    .line 127
    iget-object v2, p0, Lbmp;->c:Ljava/lang/Object;

    .line 128
    .line 129
    goto :goto_3

    .line 130
    :cond_5
    iget-object v2, p0, Lbmp;->d:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast v2, Ljava/util/ArrayList;

    .line 133
    .line 134
    invoke-virtual {v2, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object v2

    .line 138
    check-cast v2, Lbiv;

    .line 139
    .line 140
    iget-object v2, v2, Lbiv;->f:Lbjd;

    .line 141
    .line 142
    :goto_3
    if-ne p1, v0, :cond_6

    .line 143
    .line 144
    iget p0, p0, Lbmp;->b:I

    .line 145
    .line 146
    goto :goto_4

    .line 147
    :cond_6
    iget-object p0, p0, Lbmp;->d:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast p0, Ljava/util/ArrayList;

    .line 150
    .line 151
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    check-cast p0, Lbiv;

    .line 156
    .line 157
    iget p0, p0, Lbiv;->e:I

    .line 158
    .line 159
    :goto_4
    if-eqz v2, :cond_8

    .line 160
    .line 161
    iput p1, v1, Lbiw;->c:I

    .line 162
    .line 163
    iget-object p0, v1, Lbiw;->a:Landroidx/constraintlayout/widget/ConstraintLayout;

    .line 164
    .line 165
    check-cast v2, Lbjd;

    .line 166
    .line 167
    invoke-virtual {v2, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 168
    .line 169
    .line 170
    goto :goto_5

    .line 171
    :cond_7
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 172
    .line 173
    if-eqz v0, :cond_8

    .line 174
    .line 175
    invoke-virtual {v0, p1}, Lbil;->m(I)Lbjd;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-virtual {p1, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 180
    .line 181
    .line 182
    :cond_8
    :goto_5
    return-void
.end method

.method public final a(Lbev;)Landroid/graphics/Rect;
    .locals 2

    .line 1
    iget-object p0, p0, Lbig;->K:Landroid/graphics/Rect;

    .line 2
    .line 3
    invoke-virtual {p1}, Lbev;->m()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iput v0, p0, Landroid/graphics/Rect;->top:I

    .line 8
    .line 9
    invoke-virtual {p1}, Lbev;->l()I

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    iput v0, p0, Landroid/graphics/Rect;->left:I

    .line 14
    .line 15
    invoke-virtual {p1}, Lbev;->k()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iget v1, p0, Landroid/graphics/Rect;->left:I

    .line 20
    .line 21
    add-int/2addr v0, v1

    .line 22
    iput v0, p0, Landroid/graphics/Rect;->right:I

    .line 23
    .line 24
    invoke-virtual {p1}, Lbev;->i()I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    iget v0, p0, Landroid/graphics/Rect;->top:I

    .line 29
    .line 30
    add-int/2addr p1, v0

    .line 31
    iput p1, p0, Landroid/graphics/Rect;->bottom:I

    .line 32
    .line 33
    return-object p0
.end method

.method final b(I)Lbhy;
    .locals 1

    .line 1
    iget-object v0, p0, Lbig;->l:Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lbig;->findViewById(I)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lbhy;

    .line 12
    .line 13
    return-object p0
.end method

.method public final c(I)Lbjd;
    .locals 0

    .line 1
    iget-object p0, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    invoke-virtual {p0, p1}, Lbil;->m(I)Lbjd;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final d(Landroid/view/View;II[II)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    move/from16 v3, p3

    .line 8
    .line 9
    iget-object v4, v0, Lbig;->b:Lbil;

    .line 10
    .line 11
    if-eqz v4, :cond_12

    .line 12
    .line 13
    iget-object v5, v4, Lbil;->b:Lbik;

    .line 14
    .line 15
    if-eqz v5, :cond_12

    .line 16
    .line 17
    invoke-virtual {v5}, Lbik;->a()Z

    .line 18
    .line 19
    .line 20
    move-result v6

    .line 21
    if-eqz v6, :cond_12

    .line 22
    .line 23
    invoke-virtual {v5}, Lbik;->a()Z

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    const/4 v7, -0x1

    .line 28
    if-eqz v6, :cond_0

    .line 29
    .line 30
    iget-object v6, v5, Lbik;->k:Lbim;

    .line 31
    .line 32
    if-eqz v6, :cond_0

    .line 33
    .line 34
    iget v6, v6, Lbim;->c:I

    .line 35
    .line 36
    if-eq v6, v7, :cond_0

    .line 37
    .line 38
    invoke-virtual {v1}, Landroid/view/View;->getId()I

    .line 39
    .line 40
    .line 41
    move-result v8

    .line 42
    if-ne v8, v6, :cond_12

    .line 43
    .line 44
    :cond_0
    iget-object v6, v4, Lbil;->b:Lbik;

    .line 45
    .line 46
    const/high16 v8, 0x3f800000    # 1.0f

    .line 47
    .line 48
    const/4 v9, 0x0

    .line 49
    if-eqz v6, :cond_3

    .line 50
    .line 51
    iget-object v6, v6, Lbik;->k:Lbim;

    .line 52
    .line 53
    if-eqz v6, :cond_3

    .line 54
    .line 55
    iget-boolean v6, v6, Lbim;->t:Z

    .line 56
    .line 57
    if-eqz v6, :cond_3

    .line 58
    .line 59
    iget-object v6, v5, Lbik;->k:Lbim;

    .line 60
    .line 61
    if-eqz v6, :cond_1

    .line 62
    .line 63
    iget v6, v6, Lbim;->v:I

    .line 64
    .line 65
    and-int/lit8 v6, v6, 0x4

    .line 66
    .line 67
    if-eqz v6, :cond_1

    .line 68
    .line 69
    move v7, v3

    .line 70
    :cond_1
    iget v6, v0, Lbig;->n:F

    .line 71
    .line 72
    cmpl-float v10, v6, v8

    .line 73
    .line 74
    if-eqz v10, :cond_2

    .line 75
    .line 76
    cmpl-float v6, v6, v9

    .line 77
    .line 78
    if-nez v6, :cond_3

    .line 79
    .line 80
    :cond_2
    invoke-virtual {v1, v7}, Landroid/view/View;->canScrollVertically(I)Z

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    if-nez v6, :cond_12

    .line 85
    .line 86
    :cond_3
    int-to-float v6, v3

    .line 87
    int-to-float v7, v2

    .line 88
    iget-object v5, v5, Lbik;->k:Lbim;

    .line 89
    .line 90
    const/4 v10, 0x0

    .line 91
    const/4 v11, 0x1

    .line 92
    if-eqz v5, :cond_a

    .line 93
    .line 94
    iget v5, v5, Lbim;->v:I

    .line 95
    .line 96
    and-int/2addr v5, v11

    .line 97
    if-eqz v5, :cond_a

    .line 98
    .line 99
    iget-object v5, v4, Lbil;->b:Lbik;

    .line 100
    .line 101
    if-eqz v5, :cond_7

    .line 102
    .line 103
    iget-object v5, v5, Lbik;->k:Lbim;

    .line 104
    .line 105
    if-eqz v5, :cond_7

    .line 106
    .line 107
    iget-object v12, v5, Lbim;->q:Lbig;

    .line 108
    .line 109
    iget v14, v12, Lbig;->o:F

    .line 110
    .line 111
    iget v13, v5, Lbim;->b:I

    .line 112
    .line 113
    iget v15, v5, Lbim;->e:F

    .line 114
    .line 115
    move/from16 p5, v9

    .line 116
    .line 117
    iget v9, v5, Lbim;->d:F

    .line 118
    .line 119
    move/from16 v18, v8

    .line 120
    .line 121
    iget-object v8, v5, Lbim;->m:[F

    .line 122
    .line 123
    move-object/from16 v17, v8

    .line 124
    .line 125
    move/from16 v16, v9

    .line 126
    .line 127
    invoke-virtual/range {v12 .. v17}, Lbig;->m(IFFF[F)V

    .line 128
    .line 129
    .line 130
    iget v8, v5, Lbim;->j:F

    .line 131
    .line 132
    cmpl-float v9, v8, p5

    .line 133
    .line 134
    const v12, 0x33d6bf95    # 1.0E-7f

    .line 135
    .line 136
    .line 137
    if-eqz v9, :cond_5

    .line 138
    .line 139
    iget-object v5, v5, Lbim;->m:[F

    .line 140
    .line 141
    aget v9, v5, v10

    .line 142
    .line 143
    cmpl-float v13, v9, p5

    .line 144
    .line 145
    if-nez v13, :cond_4

    .line 146
    .line 147
    aput v12, v5, v10

    .line 148
    .line 149
    goto :goto_0

    .line 150
    :cond_4
    move v12, v9

    .line 151
    :goto_0
    mul-float/2addr v8, v7

    .line 152
    div-float/2addr v8, v12

    .line 153
    goto :goto_2

    .line 154
    :cond_5
    iget-object v8, v5, Lbim;->m:[F

    .line 155
    .line 156
    aget v9, v8, v11

    .line 157
    .line 158
    cmpl-float v13, v9, p5

    .line 159
    .line 160
    if-nez v13, :cond_6

    .line 161
    .line 162
    aput v12, v8, v11

    .line 163
    .line 164
    goto :goto_1

    .line 165
    :cond_6
    move v12, v9

    .line 166
    :goto_1
    iget v5, v5, Lbim;->k:F

    .line 167
    .line 168
    mul-float/2addr v5, v6

    .line 169
    div-float v8, v5, v12

    .line 170
    .line 171
    goto :goto_2

    .line 172
    :cond_7
    move/from16 v18, v8

    .line 173
    .line 174
    move/from16 p5, v9

    .line 175
    .line 176
    move/from16 v8, p5

    .line 177
    .line 178
    :goto_2
    iget v5, v0, Lbig;->o:F

    .line 179
    .line 180
    cmpg-float v9, v5, p5

    .line 181
    .line 182
    if-gtz v9, :cond_8

    .line 183
    .line 184
    cmpg-float v9, v8, p5

    .line 185
    .line 186
    if-ltz v9, :cond_9

    .line 187
    .line 188
    :cond_8
    cmpl-float v5, v5, v18

    .line 189
    .line 190
    if-ltz v5, :cond_b

    .line 191
    .line 192
    cmpl-float v5, v8, p5

    .line 193
    .line 194
    if-lez v5, :cond_b

    .line 195
    .line 196
    :cond_9
    invoke-virtual {v1, v10}, Landroid/view/View;->setNestedScrollingEnabled(Z)V

    .line 197
    .line 198
    .line 199
    new-instance v0, Lawn;

    .line 200
    .line 201
    const/16 v2, 0xc

    .line 202
    .line 203
    const/4 v3, 0x0

    .line 204
    invoke-direct {v0, v1, v2, v3}, Lawn;-><init>(Ljava/lang/Object;I[B)V

    .line 205
    .line 206
    .line 207
    invoke-virtual {v1, v0}, Landroid/view/View;->post(Ljava/lang/Runnable;)Z

    .line 208
    .line 209
    .line 210
    return-void

    .line 211
    :cond_a
    move/from16 v18, v8

    .line 212
    .line 213
    move/from16 p5, v9

    .line 214
    .line 215
    :cond_b
    iget v1, v0, Lbig;->n:F

    .line 216
    .line 217
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 218
    .line 219
    .line 220
    move-result-wide v8

    .line 221
    iput v7, v0, Lbig;->v:F

    .line 222
    .line 223
    iput v6, v0, Lbig;->w:F

    .line 224
    .line 225
    iget-wide v12, v0, Lbig;->x:J

    .line 226
    .line 227
    sub-long v12, v8, v12

    .line 228
    .line 229
    long-to-double v12, v12

    .line 230
    const-wide v14, 0x3e112e0be826d695L    # 1.0E-9

    .line 231
    .line 232
    .line 233
    .line 234
    .line 235
    mul-double/2addr v12, v14

    .line 236
    double-to-float v5, v12

    .line 237
    iput v5, v0, Lbig;->y:F

    .line 238
    .line 239
    iput-wide v8, v0, Lbig;->x:J

    .line 240
    .line 241
    iget-object v4, v4, Lbil;->b:Lbik;

    .line 242
    .line 243
    if-eqz v4, :cond_f

    .line 244
    .line 245
    iget-object v4, v4, Lbik;->k:Lbim;

    .line 246
    .line 247
    if-eqz v4, :cond_f

    .line 248
    .line 249
    iget-object v12, v4, Lbim;->q:Lbig;

    .line 250
    .line 251
    iget v14, v12, Lbig;->o:F

    .line 252
    .line 253
    iget-boolean v5, v4, Lbim;->l:Z

    .line 254
    .line 255
    if-nez v5, :cond_c

    .line 256
    .line 257
    iput-boolean v11, v4, Lbim;->l:Z

    .line 258
    .line 259
    invoke-virtual {v12, v14}, Lbig;->q(F)V

    .line 260
    .line 261
    .line 262
    :cond_c
    iget v13, v4, Lbim;->b:I

    .line 263
    .line 264
    iget v15, v4, Lbim;->e:F

    .line 265
    .line 266
    iget v5, v4, Lbim;->d:F

    .line 267
    .line 268
    iget-object v8, v4, Lbim;->m:[F

    .line 269
    .line 270
    move/from16 v16, v5

    .line 271
    .line 272
    move-object/from16 v17, v8

    .line 273
    .line 274
    invoke-virtual/range {v12 .. v17}, Lbig;->m(IFFF[F)V

    .line 275
    .line 276
    .line 277
    iget v5, v4, Lbim;->j:F

    .line 278
    .line 279
    iget-object v8, v4, Lbim;->m:[F

    .line 280
    .line 281
    aget v9, v8, v10

    .line 282
    .line 283
    mul-float/2addr v5, v9

    .line 284
    iget v9, v4, Lbim;->k:F

    .line 285
    .line 286
    aget v8, v8, v11

    .line 287
    .line 288
    mul-float/2addr v9, v8

    .line 289
    add-float/2addr v5, v9

    .line 290
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 291
    .line 292
    .line 293
    move-result v5

    .line 294
    float-to-double v8, v5

    .line 295
    const-wide v15, 0x3f847ae147ae147bL    # 0.01

    .line 296
    .line 297
    .line 298
    .line 299
    .line 300
    cmpg-double v5, v8, v15

    .line 301
    .line 302
    if-gez v5, :cond_d

    .line 303
    .line 304
    iget-object v5, v4, Lbim;->m:[F

    .line 305
    .line 306
    const v8, 0x3c23d70a    # 0.01f

    .line 307
    .line 308
    .line 309
    aput v8, v5, v10

    .line 310
    .line 311
    aput v8, v5, v11

    .line 312
    .line 313
    :cond_d
    iget v5, v4, Lbim;->j:F

    .line 314
    .line 315
    cmpl-float v8, v5, p5

    .line 316
    .line 317
    if-eqz v8, :cond_e

    .line 318
    .line 319
    mul-float/2addr v7, v5

    .line 320
    iget-object v4, v4, Lbim;->m:[F

    .line 321
    .line 322
    aget v4, v4, v10

    .line 323
    .line 324
    div-float/2addr v7, v4

    .line 325
    goto :goto_3

    .line 326
    :cond_e
    iget v5, v4, Lbim;->k:F

    .line 327
    .line 328
    mul-float/2addr v6, v5

    .line 329
    iget-object v4, v4, Lbim;->m:[F

    .line 330
    .line 331
    aget v4, v4, v11

    .line 332
    .line 333
    div-float v7, v6, v4

    .line 334
    .line 335
    :goto_3
    add-float/2addr v14, v7

    .line 336
    move/from16 v4, v18

    .line 337
    .line 338
    invoke-static {v14, v4}, Ljava/lang/Math;->min(FF)F

    .line 339
    .line 340
    .line 341
    move-result v4

    .line 342
    move/from16 v5, p5

    .line 343
    .line 344
    invoke-static {v4, v5}, Ljava/lang/Math;->max(FF)F

    .line 345
    .line 346
    .line 347
    move-result v4

    .line 348
    iget v5, v12, Lbig;->o:F

    .line 349
    .line 350
    cmpl-float v5, v4, v5

    .line 351
    .line 352
    if-eqz v5, :cond_f

    .line 353
    .line 354
    invoke-virtual {v12, v4}, Lbig;->q(F)V

    .line 355
    .line 356
    .line 357
    :cond_f
    iget v4, v0, Lbig;->n:F

    .line 358
    .line 359
    cmpl-float v1, v1, v4

    .line 360
    .line 361
    if-eqz v1, :cond_10

    .line 362
    .line 363
    aput v2, p4, v10

    .line 364
    .line 365
    aput v3, p4, v11

    .line 366
    .line 367
    :cond_10
    invoke-virtual {v0, v10}, Lbig;->k(Z)V

    .line 368
    .line 369
    .line 370
    aget v1, p4, v10

    .line 371
    .line 372
    if-nez v1, :cond_11

    .line 373
    .line 374
    aget v1, p4, v11

    .line 375
    .line 376
    if-eqz v1, :cond_12

    .line 377
    .line 378
    :cond_11
    iput-boolean v11, v0, Lbig;->u:Z

    .line 379
    .line 380
    :cond_12
    return-void
.end method

.method protected final dispatchDraw(Landroid/graphics/Canvas;)V
    .locals 38

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-virtual {v0, v2}, Lbig;->k(Z)V

    .line 7
    .line 8
    .line 9
    iget-object v3, v0, Lbig;->b:Lbil;

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v3, :cond_1

    .line 13
    .line 14
    iget-object v3, v3, Lbil;->m:Lbip;

    .line 15
    .line 16
    iget-object v5, v3, Lbip;->e:Ljava/util/ArrayList;

    .line 17
    .line 18
    if-eqz v5, :cond_1

    .line 19
    .line 20
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 21
    .line 22
    .line 23
    move-result v6

    .line 24
    move v7, v2

    .line 25
    :goto_0
    if-ge v7, v6, :cond_0

    .line 26
    .line 27
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v8

    .line 31
    check-cast v8, Lbin;

    .line 32
    .line 33
    invoke-virtual {v8}, Lbin;->a()V

    .line 34
    .line 35
    .line 36
    add-int/lit8 v7, v7, 0x1

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    iget-object v5, v3, Lbip;->e:Ljava/util/ArrayList;

    .line 40
    .line 41
    iget-object v6, v3, Lbip;->f:Ljava/util/ArrayList;

    .line 42
    .line 43
    invoke-virtual {v5, v6}, Ljava/util/ArrayList;->removeAll(Ljava/util/Collection;)Z

    .line 44
    .line 45
    .line 46
    invoke-virtual {v6}, Ljava/util/ArrayList;->clear()V

    .line 47
    .line 48
    .line 49
    iget-object v5, v3, Lbip;->e:Ljava/util/ArrayList;

    .line 50
    .line 51
    invoke-virtual {v5}, Ljava/util/ArrayList;->isEmpty()Z

    .line 52
    .line 53
    .line 54
    move-result v5

    .line 55
    if-eqz v5, :cond_1

    .line 56
    .line 57
    iput-object v4, v3, Lbip;->e:Ljava/util/ArrayList;

    .line 58
    .line 59
    :cond_1
    invoke-super/range {p0 .. p1}, Landroidx/constraintlayout/widget/ConstraintLayout;->dispatchDraw(Landroid/graphics/Canvas;)V

    .line 60
    .line 61
    .line 62
    iget-object v3, v0, Lbig;->b:Lbil;

    .line 63
    .line 64
    if-eqz v3, :cond_2b

    .line 65
    .line 66
    iget v3, v0, Lbig;->r:I

    .line 67
    .line 68
    const/4 v5, 0x1

    .line 69
    and-int/2addr v3, v5

    .line 70
    if-ne v3, v5, :cond_5

    .line 71
    .line 72
    invoke-virtual {v0}, Lbig;->isInEditMode()Z

    .line 73
    .line 74
    .line 75
    move-result v3

    .line 76
    if-nez v3, :cond_5

    .line 77
    .line 78
    iget v3, v0, Lbig;->ai:I

    .line 79
    .line 80
    add-int/2addr v3, v5

    .line 81
    iput v3, v0, Lbig;->ai:I

    .line 82
    .line 83
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 84
    .line 85
    .line 86
    move-result-wide v6

    .line 87
    iget-wide v8, v0, Lbig;->aj:J

    .line 88
    .line 89
    const-wide/16 v10, -0x1

    .line 90
    .line 91
    cmp-long v3, v8, v10

    .line 92
    .line 93
    if-eqz v3, :cond_2

    .line 94
    .line 95
    sub-long v8, v6, v8

    .line 96
    .line 97
    const-wide/32 v10, 0xbebc200

    .line 98
    .line 99
    .line 100
    cmp-long v3, v8, v10

    .line 101
    .line 102
    if-lez v3, :cond_3

    .line 103
    .line 104
    iget v3, v0, Lbig;->ai:I

    .line 105
    .line 106
    int-to-float v3, v3

    .line 107
    long-to-float v8, v8

    .line 108
    const v9, 0x3089705f    # 1.0E-9f

    .line 109
    .line 110
    .line 111
    mul-float/2addr v8, v9

    .line 112
    div-float/2addr v3, v8

    .line 113
    const/high16 v8, 0x42c80000    # 100.0f

    .line 114
    .line 115
    mul-float/2addr v3, v8

    .line 116
    float-to-int v3, v3

    .line 117
    int-to-float v3, v3

    .line 118
    div-float/2addr v3, v8

    .line 119
    iput v3, v0, Lbig;->ak:F

    .line 120
    .line 121
    iput v2, v0, Lbig;->ai:I

    .line 122
    .line 123
    iput-wide v6, v0, Lbig;->aj:J

    .line 124
    .line 125
    goto :goto_1

    .line 126
    :cond_2
    iput-wide v6, v0, Lbig;->aj:J

    .line 127
    .line 128
    :cond_3
    :goto_1
    new-instance v3, Landroid/graphics/Paint;

    .line 129
    .line 130
    invoke-direct {v3}, Landroid/graphics/Paint;-><init>()V

    .line 131
    .line 132
    .line 133
    const/high16 v6, 0x42280000    # 42.0f

    .line 134
    .line 135
    invoke-virtual {v3, v6}, Landroid/graphics/Paint;->setTextSize(F)V

    .line 136
    .line 137
    .line 138
    iget v6, v0, Lbig;->o:F

    .line 139
    .line 140
    const/high16 v7, 0x447a0000    # 1000.0f

    .line 141
    .line 142
    mul-float/2addr v6, v7

    .line 143
    new-instance v7, Ljava/lang/StringBuilder;

    .line 144
    .line 145
    invoke-direct {v7}, Ljava/lang/StringBuilder;-><init>()V

    .line 146
    .line 147
    .line 148
    iget v8, v0, Lbig;->ak:F

    .line 149
    .line 150
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 151
    .line 152
    .line 153
    const-string v8, " fps "

    .line 154
    .line 155
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 156
    .line 157
    .line 158
    iget v8, v0, Lbig;->f:I

    .line 159
    .line 160
    invoke-static {v0, v8}, Lbhi;->e(Lbig;I)Ljava/lang/String;

    .line 161
    .line 162
    .line 163
    move-result-object v8

    .line 164
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 165
    .line 166
    .line 167
    const-string v8, " -> "

    .line 168
    .line 169
    invoke-virtual {v7, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 170
    .line 171
    .line 172
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v7

    .line 176
    new-instance v8, Ljava/lang/StringBuilder;

    .line 177
    .line 178
    invoke-direct {v8}, Ljava/lang/StringBuilder;-><init>()V

    .line 179
    .line 180
    .line 181
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 182
    .line 183
    .line 184
    iget v7, v0, Lbig;->h:I

    .line 185
    .line 186
    invoke-static {v0, v7}, Lbhi;->e(Lbig;I)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object v7

    .line 190
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 191
    .line 192
    .line 193
    const-string v7, " (progress: "

    .line 194
    .line 195
    invoke-virtual {v8, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 196
    .line 197
    .line 198
    float-to-int v6, v6

    .line 199
    int-to-float v6, v6

    .line 200
    const/high16 v7, 0x41200000    # 10.0f

    .line 201
    .line 202
    div-float/2addr v6, v7

    .line 203
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    const-string v6, " ) state="

    .line 207
    .line 208
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 209
    .line 210
    .line 211
    iget v6, v0, Lbig;->g:I

    .line 212
    .line 213
    const/4 v9, -0x1

    .line 214
    if-ne v6, v9, :cond_4

    .line 215
    .line 216
    const-string v6, "undefined"

    .line 217
    .line 218
    goto :goto_2

    .line 219
    :cond_4
    invoke-static {v0, v6}, Lbhi;->e(Lbig;I)Ljava/lang/String;

    .line 220
    .line 221
    .line 222
    move-result-object v6

    .line 223
    :goto_2
    invoke-virtual {v8, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 224
    .line 225
    .line 226
    invoke-virtual {v8}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 227
    .line 228
    .line 229
    move-result-object v6

    .line 230
    const/high16 v8, -0x1000000

    .line 231
    .line 232
    invoke-virtual {v3, v8}, Landroid/graphics/Paint;->setColor(I)V

    .line 233
    .line 234
    .line 235
    invoke-virtual {v0}, Lbig;->getHeight()I

    .line 236
    .line 237
    .line 238
    move-result v8

    .line 239
    add-int/lit8 v8, v8, -0x1d

    .line 240
    .line 241
    int-to-float v8, v8

    .line 242
    const/high16 v9, 0x41300000    # 11.0f

    .line 243
    .line 244
    invoke-virtual {v1, v6, v9, v8, v3}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 245
    .line 246
    .line 247
    const v8, -0x77ff78

    .line 248
    .line 249
    .line 250
    invoke-virtual {v3, v8}, Landroid/graphics/Paint;->setColor(I)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v0}, Lbig;->getHeight()I

    .line 254
    .line 255
    .line 256
    move-result v8

    .line 257
    add-int/lit8 v8, v8, -0x1e

    .line 258
    .line 259
    int-to-float v8, v8

    .line 260
    invoke-virtual {v1, v6, v7, v8, v3}, Landroid/graphics/Canvas;->drawText(Ljava/lang/String;FFLandroid/graphics/Paint;)V

    .line 261
    .line 262
    .line 263
    :cond_5
    iget v3, v0, Lbig;->r:I

    .line 264
    .line 265
    if-le v3, v5, :cond_2b

    .line 266
    .line 267
    iget-object v3, v0, Lbig;->ad:Lbic;

    .line 268
    .line 269
    if-nez v3, :cond_6

    .line 270
    .line 271
    new-instance v3, Lbic;

    .line 272
    .line 273
    invoke-direct {v3, v0}, Lbic;-><init>(Lbig;)V

    .line 274
    .line 275
    .line 276
    iput-object v3, v0, Lbig;->ad:Lbic;

    .line 277
    .line 278
    :cond_6
    iget-object v6, v0, Lbig;->l:Ljava/util/HashMap;

    .line 279
    .line 280
    iget-object v7, v0, Lbig;->b:Lbil;

    .line 281
    .line 282
    invoke-virtual {v7}, Lbil;->d()I

    .line 283
    .line 284
    .line 285
    move-result v7

    .line 286
    iget v0, v0, Lbig;->r:I

    .line 287
    .line 288
    if-eqz v6, :cond_2b

    .line 289
    .line 290
    invoke-virtual {v6}, Ljava/util/HashMap;->size()I

    .line 291
    .line 292
    .line 293
    move-result v8

    .line 294
    if-eqz v8, :cond_2b

    .line 295
    .line 296
    invoke-virtual {v1}, Landroid/graphics/Canvas;->save()I

    .line 297
    .line 298
    .line 299
    iget-object v8, v3, Lbic;->o:Lbig;

    .line 300
    .line 301
    invoke-virtual {v8}, Lbig;->isInEditMode()Z

    .line 302
    .line 303
    .line 304
    invoke-virtual {v6}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 305
    .line 306
    .line 307
    move-result-object v6

    .line 308
    invoke-interface {v6}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 309
    .line 310
    .line 311
    move-result-object v6

    .line 312
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 313
    .line 314
    .line 315
    move-result v8

    .line 316
    if-eqz v8, :cond_2a

    .line 317
    .line 318
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 319
    .line 320
    .line 321
    move-result-object v8

    .line 322
    check-cast v8, Lbhy;

    .line 323
    .line 324
    iget-object v9, v8, Lbhy;->e:Lbih;

    .line 325
    .line 326
    iget v10, v9, Lbih;->c:I

    .line 327
    .line 328
    iget-object v11, v8, Lbhy;->q:Ljava/util/ArrayList;

    .line 329
    .line 330
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 331
    .line 332
    .line 333
    move-result v12

    .line 334
    move v13, v2

    .line 335
    :goto_4
    if-ge v13, v12, :cond_7

    .line 336
    .line 337
    invoke-interface {v11, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 338
    .line 339
    .line 340
    move-result-object v14

    .line 341
    check-cast v14, Lbih;

    .line 342
    .line 343
    iget v14, v14, Lbih;->c:I

    .line 344
    .line 345
    invoke-static {v10, v14}, Ljava/lang/Math;->max(II)I

    .line 346
    .line 347
    .line 348
    move-result v10

    .line 349
    add-int/lit8 v13, v13, 0x1

    .line 350
    .line 351
    goto :goto_4

    .line 352
    :cond_7
    iget-object v12, v8, Lbhy;->f:Lbih;

    .line 353
    .line 354
    iget v12, v12, Lbih;->c:I

    .line 355
    .line 356
    invoke-static {v10, v12}, Ljava/lang/Math;->max(II)I

    .line 357
    .line 358
    .line 359
    move-result v10

    .line 360
    if-lez v0, :cond_8

    .line 361
    .line 362
    if-nez v10, :cond_8

    .line 363
    .line 364
    move v10, v5

    .line 365
    :cond_8
    if-eqz v10, :cond_29

    .line 366
    .line 367
    iget-object v14, v3, Lbic;->c:[F

    .line 368
    .line 369
    iget-object v12, v3, Lbic;->b:[I

    .line 370
    .line 371
    iget-object v13, v8, Lbhy;->i:[Lbeb;

    .line 372
    .line 373
    aget-object v13, v13, v2

    .line 374
    .line 375
    invoke-virtual {v13}, Lbeb;->d()[D

    .line 376
    .line 377
    .line 378
    move-result-object v13

    .line 379
    invoke-interface {v11}, Ljava/util/List;->size()I

    .line 380
    .line 381
    .line 382
    move-result v15

    .line 383
    move/from16 v16, v2

    .line 384
    .line 385
    move/from16 v17, v16

    .line 386
    .line 387
    :goto_5
    if-ge v2, v15, :cond_9

    .line 388
    .line 389
    invoke-interface {v11, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 390
    .line 391
    .line 392
    move-result-object v18

    .line 393
    move-object/from16 v4, v18

    .line 394
    .line 395
    check-cast v4, Lbih;

    .line 396
    .line 397
    add-int/lit8 v18, v17, 0x1

    .line 398
    .line 399
    iget v4, v4, Lbih;->p:I

    .line 400
    .line 401
    aput v4, v12, v17

    .line 402
    .line 403
    add-int/lit8 v2, v2, 0x1

    .line 404
    .line 405
    move/from16 v17, v18

    .line 406
    .line 407
    goto :goto_5

    .line 408
    :cond_9
    move/from16 v2, v16

    .line 409
    .line 410
    move v15, v2

    .line 411
    :goto_6
    array-length v4, v13

    .line 412
    if-ge v2, v4, :cond_a

    .line 413
    .line 414
    iget-object v4, v8, Lbhy;->i:[Lbeb;

    .line 415
    .line 416
    aget-object v4, v4, v16

    .line 417
    .line 418
    move-object/from16 p0, v6

    .line 419
    .line 420
    aget-wide v5, v13, v2

    .line 421
    .line 422
    iget-object v12, v8, Lbhy;->o:[D

    .line 423
    .line 424
    invoke-virtual {v4, v5, v6, v12}, Lbeb;->a(D[D)V

    .line 425
    .line 426
    .line 427
    aget-wide v4, v13, v2

    .line 428
    .line 429
    iget-object v12, v8, Lbhy;->n:[I

    .line 430
    .line 431
    move-object v6, v13

    .line 432
    iget-object v13, v8, Lbhy;->o:[D

    .line 433
    .line 434
    move-wide/from16 v36, v4

    .line 435
    .line 436
    move v5, v10

    .line 437
    move-object v4, v11

    .line 438
    move-wide/from16 v10, v36

    .line 439
    .line 440
    invoke-virtual/range {v9 .. v15}, Lbih;->b(D[I[D[FI)V

    .line 441
    .line 442
    .line 443
    add-int/lit8 v15, v15, 0x2

    .line 444
    .line 445
    add-int/lit8 v2, v2, 0x1

    .line 446
    .line 447
    move-object v11, v4

    .line 448
    move v10, v5

    .line 449
    move-object v13, v6

    .line 450
    move-object/from16 v6, p0

    .line 451
    .line 452
    goto :goto_6

    .line 453
    :cond_a
    move-object/from16 p0, v6

    .line 454
    .line 455
    move v5, v10

    .line 456
    move-object v4, v11

    .line 457
    div-int/lit8 v15, v15, 0x2

    .line 458
    .line 459
    iput v15, v3, Lbic;->l:I

    .line 460
    .line 461
    if-lez v5, :cond_27

    .line 462
    .line 463
    div-int/lit8 v2, v7, 0x10

    .line 464
    .line 465
    iget-object v6, v3, Lbic;->a:[F

    .line 466
    .line 467
    shl-int/lit8 v10, v2, 0x1

    .line 468
    .line 469
    if-eqz v6, :cond_b

    .line 470
    .line 471
    array-length v6, v6

    .line 472
    if-eq v6, v10, :cond_c

    .line 473
    .line 474
    :cond_b
    new-array v6, v10, [F

    .line 475
    .line 476
    iput-object v6, v3, Lbic;->a:[F

    .line 477
    .line 478
    new-instance v6, Landroid/graphics/Path;

    .line 479
    .line 480
    invoke-direct {v6}, Landroid/graphics/Path;-><init>()V

    .line 481
    .line 482
    .line 483
    iput-object v6, v3, Lbic;->d:Landroid/graphics/Path;

    .line 484
    .line 485
    :cond_c
    iget v6, v3, Lbic;->n:I

    .line 486
    .line 487
    const/high16 v6, 0x3f800000    # 1.0f

    .line 488
    .line 489
    invoke-virtual {v1, v6, v6}, Landroid/graphics/Canvas;->translate(FF)V

    .line 490
    .line 491
    .line 492
    iget-object v10, v3, Lbic;->e:Landroid/graphics/Paint;

    .line 493
    .line 494
    const/high16 v11, 0x77000000

    .line 495
    .line 496
    invoke-virtual {v10, v11}, Landroid/graphics/Paint;->setColor(I)V

    .line 497
    .line 498
    .line 499
    iget-object v12, v3, Lbic;->i:Landroid/graphics/Paint;

    .line 500
    .line 501
    invoke-virtual {v12, v11}, Landroid/graphics/Paint;->setColor(I)V

    .line 502
    .line 503
    .line 504
    iget-object v13, v3, Lbic;->f:Landroid/graphics/Paint;

    .line 505
    .line 506
    invoke-virtual {v13, v11}, Landroid/graphics/Paint;->setColor(I)V

    .line 507
    .line 508
    .line 509
    iget-object v14, v3, Lbic;->g:Landroid/graphics/Paint;

    .line 510
    .line 511
    invoke-virtual {v14, v11}, Landroid/graphics/Paint;->setColor(I)V

    .line 512
    .line 513
    .line 514
    move-object v11, v14

    .line 515
    iget-object v14, v3, Lbic;->a:[F

    .line 516
    .line 517
    add-int/lit8 v15, v2, -0x1

    .line 518
    .line 519
    move/from16 v18, v6

    .line 520
    .line 521
    iget-object v6, v8, Lbhy;->t:Ljava/util/HashMap;

    .line 522
    .line 523
    move/from16 v19, v0

    .line 524
    .line 525
    const-string v0, "translationX"

    .line 526
    .line 527
    if-nez v6, :cond_d

    .line 528
    .line 529
    const/4 v6, 0x0

    .line 530
    goto :goto_7

    .line 531
    :cond_d
    invoke-virtual {v6, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 532
    .line 533
    .line 534
    move-result-object v6

    .line 535
    check-cast v6, Lbel;

    .line 536
    .line 537
    :goto_7
    move/from16 v20, v7

    .line 538
    .line 539
    iget-object v7, v8, Lbhy;->t:Ljava/util/HashMap;

    .line 540
    .line 541
    move-object/from16 v21, v10

    .line 542
    .line 543
    const-string v10, "translationY"

    .line 544
    .line 545
    if-nez v7, :cond_e

    .line 546
    .line 547
    const/4 v7, 0x0

    .line 548
    goto :goto_8

    .line 549
    :cond_e
    invoke-virtual {v7, v10}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 550
    .line 551
    .line 552
    move-result-object v7

    .line 553
    check-cast v7, Lbel;

    .line 554
    .line 555
    :goto_8
    move-object/from16 v22, v11

    .line 556
    .line 557
    iget-object v11, v8, Lbhy;->u:Ljava/util/HashMap;

    .line 558
    .line 559
    if-nez v11, :cond_f

    .line 560
    .line 561
    const/4 v0, 0x0

    .line 562
    goto :goto_9

    .line 563
    :cond_f
    invoke-virtual {v11, v0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 564
    .line 565
    .line 566
    move-result-object v0

    .line 567
    check-cast v0, Lbeg;

    .line 568
    .line 569
    :goto_9
    iget-object v11, v8, Lbhy;->u:Ljava/util/HashMap;

    .line 570
    .line 571
    if-nez v11, :cond_10

    .line 572
    .line 573
    const/4 v10, 0x0

    .line 574
    goto :goto_a

    .line 575
    :cond_10
    invoke-virtual {v11, v10}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 576
    .line 577
    .line 578
    move-result-object v10

    .line 579
    check-cast v10, Lbeg;

    .line 580
    .line 581
    :goto_a
    move/from16 v11, v16

    .line 582
    .line 583
    :goto_b
    const/16 v23, 0x0

    .line 584
    .line 585
    if-ge v11, v2, :cond_1f

    .line 586
    .line 587
    move/from16 v24, v2

    .line 588
    .line 589
    int-to-float v2, v15

    .line 590
    div-float v2, v18, v2

    .line 591
    .line 592
    move/from16 v25, v2

    .line 593
    .line 594
    iget v2, v8, Lbhy;->m:F

    .line 595
    .line 596
    move/from16 v26, v2

    .line 597
    .line 598
    int-to-float v2, v11

    .line 599
    cmpl-float v27, v26, v18

    .line 600
    .line 601
    mul-float v2, v2, v25

    .line 602
    .line 603
    if-eqz v27, :cond_12

    .line 604
    .line 605
    move/from16 v25, v2

    .line 606
    .line 607
    iget v2, v8, Lbhy;->l:F

    .line 608
    .line 609
    cmpg-float v27, v25, v2

    .line 610
    .line 611
    if-gez v27, :cond_11

    .line 612
    .line 613
    move/from16 v27, v2

    .line 614
    .line 615
    move/from16 v2, v23

    .line 616
    .line 617
    goto :goto_c

    .line 618
    :cond_11
    move/from16 v27, v2

    .line 619
    .line 620
    move/from16 v2, v25

    .line 621
    .line 622
    :goto_c
    cmpl-float v25, v2, v27

    .line 623
    .line 624
    if-lez v25, :cond_12

    .line 625
    .line 626
    move-object/from16 v28, v10

    .line 627
    .line 628
    move/from16 v29, v11

    .line 629
    .line 630
    float-to-double v10, v2

    .line 631
    const-wide/high16 v30, 0x3ff0000000000000L    # 1.0

    .line 632
    .line 633
    cmpg-double v10, v10, v30

    .line 634
    .line 635
    if-gez v10, :cond_13

    .line 636
    .line 637
    sub-float v2, v2, v27

    .line 638
    .line 639
    mul-float v2, v2, v26

    .line 640
    .line 641
    move/from16 v10, v18

    .line 642
    .line 643
    invoke-static {v2, v10}, Ljava/lang/Math;->min(FF)F

    .line 644
    .line 645
    .line 646
    move-result v2

    .line 647
    goto :goto_d

    .line 648
    :cond_12
    move-object/from16 v28, v10

    .line 649
    .line 650
    move/from16 v29, v11

    .line 651
    .line 652
    :cond_13
    :goto_d
    iget-object v11, v9, Lbih;->b:Lbed;

    .line 653
    .line 654
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 655
    .line 656
    .line 657
    move-result v10

    .line 658
    const/high16 v25, 0x7fc00000    # Float.NaN

    .line 659
    .line 660
    move-object/from16 v26, v9

    .line 661
    .line 662
    move/from16 v9, v16

    .line 663
    .line 664
    :goto_e
    if-ge v9, v10, :cond_16

    .line 665
    .line 666
    invoke-interface {v4, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 667
    .line 668
    .line 669
    move-result-object v27

    .line 670
    move-object/from16 v30, v4

    .line 671
    .line 672
    move-object/from16 v4, v27

    .line 673
    .line 674
    check-cast v4, Lbih;

    .line 675
    .line 676
    move/from16 v27, v9

    .line 677
    .line 678
    iget-object v9, v4, Lbih;->b:Lbed;

    .line 679
    .line 680
    if-eqz v9, :cond_15

    .line 681
    .line 682
    move-object/from16 v31, v9

    .line 683
    .line 684
    iget v9, v4, Lbih;->d:F

    .line 685
    .line 686
    cmpg-float v32, v9, v2

    .line 687
    .line 688
    if-gez v32, :cond_14

    .line 689
    .line 690
    move/from16 v23, v9

    .line 691
    .line 692
    move-object/from16 v11, v31

    .line 693
    .line 694
    goto :goto_f

    .line 695
    :cond_14
    invoke-static/range {v25 .. v25}, Ljava/lang/Float;->isNaN(F)Z

    .line 696
    .line 697
    .line 698
    move-result v9

    .line 699
    if-eqz v9, :cond_15

    .line 700
    .line 701
    iget v4, v4, Lbih;->d:F

    .line 702
    .line 703
    move/from16 v25, v4

    .line 704
    .line 705
    :cond_15
    :goto_f
    add-int/lit8 v9, v27, 0x1

    .line 706
    .line 707
    move-object/from16 v4, v30

    .line 708
    .line 709
    goto :goto_e

    .line 710
    :cond_16
    move-object/from16 v30, v4

    .line 711
    .line 712
    float-to-double v9, v2

    .line 713
    if-eqz v11, :cond_18

    .line 714
    .line 715
    invoke-static/range {v25 .. v25}, Ljava/lang/Float;->isNaN(F)Z

    .line 716
    .line 717
    .line 718
    move-result v4

    .line 719
    const/4 v9, 0x1

    .line 720
    if-ne v9, v4, :cond_17

    .line 721
    .line 722
    const/high16 v25, 0x3f800000    # 1.0f

    .line 723
    .line 724
    :cond_17
    sub-float v4, v2, v23

    .line 725
    .line 726
    sub-float v25, v25, v23

    .line 727
    .line 728
    div-float v4, v4, v25

    .line 729
    .line 730
    float-to-double v9, v4

    .line 731
    invoke-virtual {v11, v9, v10}, Lbed;->a(D)D

    .line 732
    .line 733
    .line 734
    move-result-wide v9

    .line 735
    double-to-float v4, v9

    .line 736
    mul-float v4, v4, v25

    .line 737
    .line 738
    add-float v4, v4, v23

    .line 739
    .line 740
    float-to-double v9, v4

    .line 741
    :cond_18
    move-wide v10, v9

    .line 742
    iget-object v4, v8, Lbhy;->i:[Lbeb;

    .line 743
    .line 744
    aget-object v4, v4, v16

    .line 745
    .line 746
    iget-object v9, v8, Lbhy;->o:[D

    .line 747
    .line 748
    invoke-virtual {v4, v10, v11, v9}, Lbeb;->a(D[D)V

    .line 749
    .line 750
    .line 751
    iget-object v4, v8, Lbhy;->j:Lbeb;

    .line 752
    .line 753
    if-eqz v4, :cond_19

    .line 754
    .line 755
    iget-object v9, v8, Lbhy;->o:[D

    .line 756
    .line 757
    move-object/from16 v25, v12

    .line 758
    .line 759
    array-length v12, v9

    .line 760
    if-lez v12, :cond_1a

    .line 761
    .line 762
    invoke-virtual {v4, v10, v11, v9}, Lbeb;->a(D[D)V

    .line 763
    .line 764
    .line 765
    goto :goto_10

    .line 766
    :cond_19
    move-object/from16 v25, v12

    .line 767
    .line 768
    :cond_1a
    :goto_10
    iget-object v12, v8, Lbhy;->n:[I

    .line 769
    .line 770
    move-object v4, v13

    .line 771
    iget-object v13, v8, Lbhy;->o:[D

    .line 772
    .line 773
    move v9, v15

    .line 774
    shl-int/lit8 v15, v29, 0x1

    .line 775
    .line 776
    move-object/from16 v34, v4

    .line 777
    .line 778
    move/from16 v18, v9

    .line 779
    .line 780
    move-object/from16 v35, v22

    .line 781
    .line 782
    move-object/from16 v33, v25

    .line 783
    .line 784
    move-object/from16 v9, v26

    .line 785
    .line 786
    move-object/from16 v4, v28

    .line 787
    .line 788
    const/high16 v22, 0x3f800000    # 1.0f

    .line 789
    .line 790
    invoke-virtual/range {v9 .. v15}, Lbih;->b(D[I[D[FI)V

    .line 791
    .line 792
    .line 793
    if-eqz v0, :cond_1b

    .line 794
    .line 795
    aget v10, v14, v15

    .line 796
    .line 797
    invoke-virtual {v0, v2}, Lbeg;->a(F)F

    .line 798
    .line 799
    .line 800
    move-result v11

    .line 801
    add-float/2addr v10, v11

    .line 802
    aput v10, v14, v15

    .line 803
    .line 804
    goto :goto_11

    .line 805
    :cond_1b
    if-eqz v6, :cond_1c

    .line 806
    .line 807
    aget v10, v14, v15

    .line 808
    .line 809
    invoke-virtual {v6, v2}, Lbel;->a(F)F

    .line 810
    .line 811
    .line 812
    move-result v11

    .line 813
    add-float/2addr v10, v11

    .line 814
    aput v10, v14, v15

    .line 815
    .line 816
    :cond_1c
    :goto_11
    if-eqz v4, :cond_1d

    .line 817
    .line 818
    add-int/lit8 v15, v15, 0x1

    .line 819
    .line 820
    aget v10, v14, v15

    .line 821
    .line 822
    invoke-virtual {v4, v2}, Lbeg;->a(F)F

    .line 823
    .line 824
    .line 825
    move-result v2

    .line 826
    add-float/2addr v10, v2

    .line 827
    aput v10, v14, v15

    .line 828
    .line 829
    goto :goto_12

    .line 830
    :cond_1d
    if-eqz v7, :cond_1e

    .line 831
    .line 832
    add-int/lit8 v15, v15, 0x1

    .line 833
    .line 834
    aget v10, v14, v15

    .line 835
    .line 836
    invoke-virtual {v7, v2}, Lbel;->a(F)F

    .line 837
    .line 838
    .line 839
    move-result v2

    .line 840
    add-float/2addr v10, v2

    .line 841
    aput v10, v14, v15

    .line 842
    .line 843
    :cond_1e
    :goto_12
    add-int/lit8 v11, v29, 0x1

    .line 844
    .line 845
    move-object v10, v4

    .line 846
    move/from16 v15, v18

    .line 847
    .line 848
    move/from16 v18, v22

    .line 849
    .line 850
    move/from16 v2, v24

    .line 851
    .line 852
    move-object/from16 v4, v30

    .line 853
    .line 854
    move-object/from16 v12, v33

    .line 855
    .line 856
    move-object/from16 v13, v34

    .line 857
    .line 858
    move-object/from16 v22, v35

    .line 859
    .line 860
    goto/16 :goto_b

    .line 861
    .line 862
    :cond_1f
    move-object/from16 v33, v12

    .line 863
    .line 864
    move-object/from16 v34, v13

    .line 865
    .line 866
    move-object/from16 v35, v22

    .line 867
    .line 868
    iget v0, v3, Lbic;->l:I

    .line 869
    .line 870
    invoke-virtual {v3, v1, v5, v0, v8}, Lbic;->a(Landroid/graphics/Canvas;IILbhy;)V

    .line 871
    .line 872
    .line 873
    const/16 v0, -0x55cd

    .line 874
    .line 875
    move-object/from16 v2, v21

    .line 876
    .line 877
    invoke-virtual {v2, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 878
    .line 879
    .line 880
    const v0, -0x1f8a66

    .line 881
    .line 882
    .line 883
    move-object/from16 v4, v34

    .line 884
    .line 885
    invoke-virtual {v4, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 886
    .line 887
    .line 888
    move-object/from16 v4, v33

    .line 889
    .line 890
    invoke-virtual {v4, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 891
    .line 892
    .line 893
    const v0, -0xcc5600

    .line 894
    .line 895
    .line 896
    move-object/from16 v11, v35

    .line 897
    .line 898
    invoke-virtual {v11, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 899
    .line 900
    .line 901
    const/high16 v0, -0x40800000    # -1.0f

    .line 902
    .line 903
    invoke-virtual {v1, v0, v0}, Landroid/graphics/Canvas;->translate(FF)V

    .line 904
    .line 905
    .line 906
    iget v0, v3, Lbic;->l:I

    .line 907
    .line 908
    invoke-virtual {v3, v1, v5, v0, v8}, Lbic;->a(Landroid/graphics/Canvas;IILbhy;)V

    .line 909
    .line 910
    .line 911
    const/4 v0, 0x5

    .line 912
    if-ne v5, v0, :cond_28

    .line 913
    .line 914
    iget-object v4, v3, Lbic;->d:Landroid/graphics/Path;

    .line 915
    .line 916
    invoke-virtual {v4}, Landroid/graphics/Path;->reset()V

    .line 917
    .line 918
    .line 919
    move/from16 v4, v16

    .line 920
    .line 921
    :goto_13
    const/16 v5, 0x32

    .line 922
    .line 923
    if-gt v4, v5, :cond_26

    .line 924
    .line 925
    int-to-float v5, v4

    .line 926
    iget-object v7, v3, Lbic;->j:[F

    .line 927
    .line 928
    const/high16 v10, 0x42480000    # 50.0f

    .line 929
    .line 930
    div-float/2addr v5, v10

    .line 931
    const/4 v10, 0x0

    .line 932
    invoke-virtual {v8, v5, v10}, Lbhy;->a(F[F)F

    .line 933
    .line 934
    .line 935
    move-result v5

    .line 936
    iget-object v11, v8, Lbhy;->i:[Lbeb;

    .line 937
    .line 938
    aget-object v11, v11, v16

    .line 939
    .line 940
    float-to-double v12, v5

    .line 941
    iget-object v5, v8, Lbhy;->o:[D

    .line 942
    .line 943
    invoke-virtual {v11, v12, v13, v5}, Lbeb;->a(D[D)V

    .line 944
    .line 945
    .line 946
    iget-object v5, v8, Lbhy;->n:[I

    .line 947
    .line 948
    iget-object v11, v8, Lbhy;->o:[D

    .line 949
    .line 950
    iget v12, v9, Lbih;->f:F

    .line 951
    .line 952
    iget v13, v9, Lbih;->g:F

    .line 953
    .line 954
    iget v14, v9, Lbih;->h:F

    .line 955
    .line 956
    iget v15, v9, Lbih;->i:F

    .line 957
    .line 958
    move/from16 v18, v0

    .line 959
    .line 960
    move/from16 v0, v16

    .line 961
    .line 962
    :goto_14
    array-length v10, v5

    .line 963
    const/high16 v21, 0x40000000    # 2.0f

    .line 964
    .line 965
    if-ge v0, v10, :cond_24

    .line 966
    .line 967
    move-object v10, v7

    .line 968
    aget-wide v6, v11, v0

    .line 969
    .line 970
    double-to-float v6, v6

    .line 971
    aget v7, v5, v0

    .line 972
    .line 973
    move/from16 v26, v0

    .line 974
    .line 975
    const/4 v0, 0x1

    .line 976
    if-eq v7, v0, :cond_22

    .line 977
    .line 978
    const/4 v0, 0x2

    .line 979
    if-eq v7, v0, :cond_21

    .line 980
    .line 981
    const/4 v0, 0x3

    .line 982
    if-eq v7, v0, :cond_20

    .line 983
    .line 984
    const/4 v0, 0x4

    .line 985
    if-ne v7, v0, :cond_23

    .line 986
    .line 987
    move v15, v6

    .line 988
    goto :goto_15

    .line 989
    :cond_20
    move v14, v6

    .line 990
    goto :goto_15

    .line 991
    :cond_21
    move v13, v6

    .line 992
    goto :goto_15

    .line 993
    :cond_22
    move v12, v6

    .line 994
    :cond_23
    :goto_15
    add-int/lit8 v0, v26, 0x1

    .line 995
    .line 996
    move-object v7, v10

    .line 997
    goto :goto_14

    .line 998
    :cond_24
    move-object v10, v7

    .line 999
    iget-object v0, v9, Lbih;->n:Lbhy;

    .line 1000
    .line 1001
    if-eqz v0, :cond_25

    .line 1002
    .line 1003
    float-to-double v5, v12

    .line 1004
    float-to-double v11, v13

    .line 1005
    invoke-static {v11, v12}, Ljava/lang/Math;->sin(D)D

    .line 1006
    .line 1007
    .line 1008
    move-result-wide v26

    .line 1009
    mul-double v26, v26, v5

    .line 1010
    .line 1011
    div-float v0, v14, v21

    .line 1012
    .line 1013
    invoke-static {v11, v12}, Ljava/lang/Math;->cos(D)D

    .line 1014
    .line 1015
    .line 1016
    move-result-wide v11

    .line 1017
    mul-double/2addr v5, v11

    .line 1018
    div-float v7, v15, v21

    .line 1019
    .line 1020
    neg-double v5, v5

    .line 1021
    float-to-double v11, v7

    .line 1022
    sub-double/2addr v5, v11

    .line 1023
    double-to-float v13, v5

    .line 1024
    const-wide/16 v5, 0x0

    .line 1025
    .line 1026
    add-double v26, v26, v5

    .line 1027
    .line 1028
    float-to-double v5, v0

    .line 1029
    sub-double v5, v26, v5

    .line 1030
    .line 1031
    double-to-float v12, v5

    .line 1032
    :cond_25
    add-float/2addr v14, v12

    .line 1033
    add-float/2addr v15, v13

    .line 1034
    add-float v12, v12, v23

    .line 1035
    .line 1036
    add-float v13, v13, v23

    .line 1037
    .line 1038
    add-float v14, v14, v23

    .line 1039
    .line 1040
    add-float v15, v15, v23

    .line 1041
    .line 1042
    aput v12, v10, v16

    .line 1043
    .line 1044
    const/16 v17, 0x1

    .line 1045
    .line 1046
    aput v13, v10, v17

    .line 1047
    .line 1048
    const/16 v25, 0x2

    .line 1049
    .line 1050
    aput v14, v10, v25

    .line 1051
    .line 1052
    const/16 v24, 0x3

    .line 1053
    .line 1054
    aput v13, v10, v24

    .line 1055
    .line 1056
    const/16 v22, 0x4

    .line 1057
    .line 1058
    aput v14, v10, v22

    .line 1059
    .line 1060
    aput v15, v10, v18

    .line 1061
    .line 1062
    const/4 v0, 0x6

    .line 1063
    aput v12, v10, v0

    .line 1064
    .line 1065
    const/4 v5, 0x7

    .line 1066
    aput v15, v10, v5

    .line 1067
    .line 1068
    iget-object v6, v3, Lbic;->d:Landroid/graphics/Path;

    .line 1069
    .line 1070
    aget v7, v10, v16

    .line 1071
    .line 1072
    aget v11, v10, v17

    .line 1073
    .line 1074
    invoke-virtual {v6, v7, v11}, Landroid/graphics/Path;->moveTo(FF)V

    .line 1075
    .line 1076
    .line 1077
    iget-object v6, v3, Lbic;->d:Landroid/graphics/Path;

    .line 1078
    .line 1079
    const/16 v25, 0x2

    .line 1080
    .line 1081
    aget v7, v10, v25

    .line 1082
    .line 1083
    const/16 v24, 0x3

    .line 1084
    .line 1085
    aget v11, v10, v24

    .line 1086
    .line 1087
    invoke-virtual {v6, v7, v11}, Landroid/graphics/Path;->lineTo(FF)V

    .line 1088
    .line 1089
    .line 1090
    iget-object v6, v3, Lbic;->d:Landroid/graphics/Path;

    .line 1091
    .line 1092
    const/16 v22, 0x4

    .line 1093
    .line 1094
    aget v7, v10, v22

    .line 1095
    .line 1096
    aget v11, v10, v18

    .line 1097
    .line 1098
    invoke-virtual {v6, v7, v11}, Landroid/graphics/Path;->lineTo(FF)V

    .line 1099
    .line 1100
    .line 1101
    iget-object v6, v3, Lbic;->d:Landroid/graphics/Path;

    .line 1102
    .line 1103
    aget v0, v10, v0

    .line 1104
    .line 1105
    aget v5, v10, v5

    .line 1106
    .line 1107
    invoke-virtual {v6, v0, v5}, Landroid/graphics/Path;->lineTo(FF)V

    .line 1108
    .line 1109
    .line 1110
    iget-object v0, v3, Lbic;->d:Landroid/graphics/Path;

    .line 1111
    .line 1112
    invoke-virtual {v0}, Landroid/graphics/Path;->close()V

    .line 1113
    .line 1114
    .line 1115
    add-int/lit8 v4, v4, 0x1

    .line 1116
    .line 1117
    move/from16 v0, v18

    .line 1118
    .line 1119
    goto/16 :goto_13

    .line 1120
    .line 1121
    :cond_26
    const/16 v17, 0x1

    .line 1122
    .line 1123
    const/high16 v21, 0x40000000    # 2.0f

    .line 1124
    .line 1125
    const/high16 v0, 0x44000000    # 512.0f

    .line 1126
    .line 1127
    invoke-virtual {v2, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 1128
    .line 1129
    .line 1130
    move/from16 v0, v21

    .line 1131
    .line 1132
    invoke-virtual {v1, v0, v0}, Landroid/graphics/Canvas;->translate(FF)V

    .line 1133
    .line 1134
    .line 1135
    iget-object v0, v3, Lbic;->d:Landroid/graphics/Path;

    .line 1136
    .line 1137
    invoke-virtual {v1, v0, v2}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 1138
    .line 1139
    .line 1140
    const/high16 v0, -0x40000000    # -2.0f

    .line 1141
    .line 1142
    invoke-virtual {v1, v0, v0}, Landroid/graphics/Canvas;->translate(FF)V

    .line 1143
    .line 1144
    .line 1145
    const/high16 v0, -0x10000

    .line 1146
    .line 1147
    invoke-virtual {v2, v0}, Landroid/graphics/Paint;->setColor(I)V

    .line 1148
    .line 1149
    .line 1150
    iget-object v0, v3, Lbic;->d:Landroid/graphics/Path;

    .line 1151
    .line 1152
    invoke-virtual {v1, v0, v2}, Landroid/graphics/Canvas;->drawPath(Landroid/graphics/Path;Landroid/graphics/Paint;)V

    .line 1153
    .line 1154
    .line 1155
    goto :goto_16

    .line 1156
    :cond_27
    move/from16 v19, v0

    .line 1157
    .line 1158
    move/from16 v20, v7

    .line 1159
    .line 1160
    :cond_28
    const/16 v17, 0x1

    .line 1161
    .line 1162
    goto :goto_16

    .line 1163
    :cond_29
    move/from16 v19, v0

    .line 1164
    .line 1165
    move/from16 v16, v2

    .line 1166
    .line 1167
    move/from16 v17, v5

    .line 1168
    .line 1169
    move-object/from16 p0, v6

    .line 1170
    .line 1171
    move/from16 v20, v7

    .line 1172
    .line 1173
    :goto_16
    move-object/from16 v6, p0

    .line 1174
    .line 1175
    move/from16 v2, v16

    .line 1176
    .line 1177
    move/from16 v5, v17

    .line 1178
    .line 1179
    move/from16 v0, v19

    .line 1180
    .line 1181
    move/from16 v7, v20

    .line 1182
    .line 1183
    goto/16 :goto_3

    .line 1184
    .line 1185
    :cond_2a
    invoke-virtual {v1}, Landroid/graphics/Canvas;->restore()V

    .line 1186
    .line 1187
    .line 1188
    :cond_2b
    return-void
.end method

.method public final e(Landroid/view/View;IIIII)V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Landroid/view/View;IIIII[I)V
    .locals 0

    .line 1
    iget-boolean p1, p0, Lbig;->u:Z

    .line 2
    .line 3
    const/4 p6, 0x0

    .line 4
    if-nez p1, :cond_0

    .line 5
    .line 6
    if-nez p2, :cond_0

    .line 7
    .line 8
    if-eqz p3, :cond_1

    .line 9
    .line 10
    :cond_0
    aget p1, p7, p6

    .line 11
    .line 12
    add-int/2addr p1, p4

    .line 13
    aput p1, p7, p6

    .line 14
    .line 15
    const/4 p1, 0x1

    .line 16
    aget p2, p7, p1

    .line 17
    .line 18
    add-int/2addr p2, p5

    .line 19
    aput p2, p7, p1

    .line 20
    .line 21
    :cond_1
    iput-boolean p6, p0, Lbig;->u:Z

    .line 22
    .line 23
    return-void
.end method

.method public final g(Landroid/view/View;Landroid/view/View;II)V
    .locals 0

    .line 1
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 2
    .line 3
    .line 4
    move-result-wide p1

    .line 5
    iput-wide p1, p0, Lbig;->x:J

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    iput p1, p0, Lbig;->y:F

    .line 9
    .line 10
    iput p1, p0, Lbig;->v:F

    .line 11
    .line 12
    iput p1, p0, Lbig;->w:F

    .line 13
    .line 14
    return-void
.end method

.method public final h(Landroid/view/View;I)V
    .locals 8

    .line 1
    iget-object p1, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-eqz p1, :cond_3

    .line 4
    .line 5
    iget p2, p0, Lbig;->y:F

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    cmpl-float v1, p2, v0

    .line 9
    .line 10
    if-eqz v1, :cond_3

    .line 11
    .line 12
    iget v1, p0, Lbig;->v:F

    .line 13
    .line 14
    div-float/2addr v1, p2

    .line 15
    iget p0, p0, Lbig;->w:F

    .line 16
    .line 17
    div-float/2addr p0, p2

    .line 18
    iget-object p1, p1, Lbil;->b:Lbik;

    .line 19
    .line 20
    if-eqz p1, :cond_3

    .line 21
    .line 22
    iget-object p1, p1, Lbik;->k:Lbim;

    .line 23
    .line 24
    if-eqz p1, :cond_3

    .line 25
    .line 26
    const/4 p2, 0x0

    .line 27
    iput-boolean p2, p1, Lbim;->l:Z

    .line 28
    .line 29
    iget-object v2, p1, Lbim;->q:Lbig;

    .line 30
    .line 31
    iget v4, v2, Lbig;->o:F

    .line 32
    .line 33
    iget v3, p1, Lbim;->b:I

    .line 34
    .line 35
    iget v5, p1, Lbim;->e:F

    .line 36
    .line 37
    iget v6, p1, Lbim;->d:F

    .line 38
    .line 39
    iget-object v7, p1, Lbim;->m:[F

    .line 40
    .line 41
    invoke-virtual/range {v2 .. v7}, Lbig;->m(IFFF[F)V

    .line 42
    .line 43
    .line 44
    iget-object v3, p1, Lbim;->m:[F

    .line 45
    .line 46
    aget p2, v3, p2

    .line 47
    .line 48
    const/4 v5, 0x1

    .line 49
    aget v3, v3, v5

    .line 50
    .line 51
    iget v5, p1, Lbim;->j:F

    .line 52
    .line 53
    cmpl-float v6, v5, v0

    .line 54
    .line 55
    if-eqz v6, :cond_0

    .line 56
    .line 57
    mul-float/2addr v1, v5

    .line 58
    div-float/2addr v1, p2

    .line 59
    goto :goto_0

    .line 60
    :cond_0
    iget p2, p1, Lbim;->k:F

    .line 61
    .line 62
    mul-float/2addr p0, p2

    .line 63
    div-float v1, p0, v3

    .line 64
    .line 65
    :goto_0
    invoke-static {v1}, Ljava/lang/Float;->isNaN(F)Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-nez p0, :cond_1

    .line 70
    .line 71
    const/high16 p0, 0x40400000    # 3.0f

    .line 72
    .line 73
    div-float p0, v1, p0

    .line 74
    .line 75
    add-float/2addr v4, p0

    .line 76
    :cond_1
    cmpl-float p0, v4, v0

    .line 77
    .line 78
    if-eqz p0, :cond_3

    .line 79
    .line 80
    const/high16 p0, 0x3f800000    # 1.0f

    .line 81
    .line 82
    cmpl-float p2, v4, p0

    .line 83
    .line 84
    if-eqz p2, :cond_3

    .line 85
    .line 86
    iget p1, p1, Lbim;->a:I

    .line 87
    .line 88
    const/4 p2, 0x3

    .line 89
    if-eq p1, p2, :cond_3

    .line 90
    .line 91
    float-to-double v3, v4

    .line 92
    const-wide/high16 v5, 0x3fe0000000000000L    # 0.5

    .line 93
    .line 94
    cmpg-double p2, v3, v5

    .line 95
    .line 96
    if-ltz p2, :cond_2

    .line 97
    .line 98
    move v0, p0

    .line 99
    :cond_2
    invoke-virtual {v2, p1, v0, v1}, Lbig;->u(IFF)V

    .line 100
    .line 101
    .line 102
    :cond_3
    return-void
.end method

.method public final i(F)V
    .locals 5

    .line 1
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget v1, p0, Lbig;->o:F

    .line 6
    .line 7
    iget v2, p0, Lbig;->n:F

    .line 8
    .line 9
    cmpl-float v3, v1, v2

    .line 10
    .line 11
    if-eqz v3, :cond_0

    .line 12
    .line 13
    iget-boolean v3, p0, Lbig;->ac:Z

    .line 14
    .line 15
    if-eqz v3, :cond_0

    .line 16
    .line 17
    iput v2, p0, Lbig;->o:F

    .line 18
    .line 19
    move v1, v2

    .line 20
    :cond_0
    cmpl-float v2, v1, p1

    .line 21
    .line 22
    if-eqz v2, :cond_1

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    iput-boolean v2, p0, Lbig;->ae:Z

    .line 26
    .line 27
    iput p1, p0, Lbig;->p:F

    .line 28
    .line 29
    invoke-virtual {v0}, Lbil;->d()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    int-to-float v0, v0

    .line 34
    const/high16 v3, 0x447a0000    # 1000.0f

    .line 35
    .line 36
    div-float/2addr v0, v3

    .line 37
    iput v0, p0, Lbig;->m:F

    .line 38
    .line 39
    invoke-virtual {p0, p1}, Lbig;->q(F)V

    .line 40
    .line 41
    .line 42
    const/4 p1, 0x0

    .line 43
    iput-object p1, p0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 44
    .line 45
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 46
    .line 47
    iget-object v3, v0, Lbil;->b:Lbik;

    .line 48
    .line 49
    iget v4, v3, Lbik;->d:I

    .line 50
    .line 51
    packed-switch v4, :pswitch_data_0

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :pswitch_0
    new-instance p1, Landroid/view/animation/AnticipateInterpolator;

    .line 56
    .line 57
    invoke-direct {p1}, Landroid/view/animation/AnticipateInterpolator;-><init>()V

    .line 58
    .line 59
    .line 60
    goto :goto_0

    .line 61
    :pswitch_1
    new-instance p1, Landroid/view/animation/OvershootInterpolator;

    .line 62
    .line 63
    invoke-direct {p1}, Landroid/view/animation/OvershootInterpolator;-><init>()V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :pswitch_2
    new-instance p1, Landroid/view/animation/BounceInterpolator;

    .line 68
    .line 69
    invoke-direct {p1}, Landroid/view/animation/BounceInterpolator;-><init>()V

    .line 70
    .line 71
    .line 72
    goto :goto_0

    .line 73
    :pswitch_3
    new-instance p1, Landroid/view/animation/DecelerateInterpolator;

    .line 74
    .line 75
    invoke-direct {p1}, Landroid/view/animation/DecelerateInterpolator;-><init>()V

    .line 76
    .line 77
    .line 78
    goto :goto_0

    .line 79
    :pswitch_4
    new-instance p1, Landroid/view/animation/AccelerateInterpolator;

    .line 80
    .line 81
    invoke-direct {p1}, Landroid/view/animation/AccelerateInterpolator;-><init>()V

    .line 82
    .line 83
    .line 84
    goto :goto_0

    .line 85
    :pswitch_5
    new-instance p1, Landroid/view/animation/AccelerateDecelerateInterpolator;

    .line 86
    .line 87
    invoke-direct {p1}, Landroid/view/animation/AccelerateDecelerateInterpolator;-><init>()V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :pswitch_6
    iget-object p1, v3, Lbik;->e:Ljava/lang/String;

    .line 92
    .line 93
    invoke-static {p1}, Lbed;->c(Ljava/lang/String;)Lbed;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    new-instance v0, Lbii;

    .line 98
    .line 99
    invoke-direct {v0, p1, v2}, Lbii;-><init>(Lbed;I)V

    .line 100
    .line 101
    .line 102
    move-object p1, v0

    .line 103
    goto :goto_0

    .line 104
    :pswitch_7
    iget-object p1, v0, Lbil;->a:Lbig;

    .line 105
    .line 106
    invoke-virtual {p1}, Lbig;->getContext()Landroid/content/Context;

    .line 107
    .line 108
    .line 109
    move-result-object p1

    .line 110
    iget-object v0, v0, Lbil;->b:Lbik;

    .line 111
    .line 112
    iget v0, v0, Lbik;->f:I

    .line 113
    .line 114
    invoke-static {p1, v0}, Landroid/view/animation/AnimationUtils;->loadInterpolator(Landroid/content/Context;I)Landroid/view/animation/Interpolator;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    :goto_0
    :pswitch_8
    iput-object p1, p0, Lbig;->d:Landroid/view/animation/Interpolator;

    .line 119
    .line 120
    iput-boolean v2, p0, Lbig;->ac:Z

    .line 121
    .line 122
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 123
    .line 124
    .line 125
    move-result-wide v2

    .line 126
    iput-wide v2, p0, Lbig;->aa:J

    .line 127
    .line 128
    const/4 p1, 0x1

    .line 129
    iput-boolean p1, p0, Lbig;->q:Z

    .line 130
    .line 131
    iput v1, p0, Lbig;->n:F

    .line 132
    .line 133
    iput v1, p0, Lbig;->o:F

    .line 134
    .line 135
    invoke-virtual {p0}, Lbig;->invalidate()V

    .line 136
    .line 137
    .line 138
    :cond_1
    return-void

    .line 139
    :pswitch_data_0
    .packed-switch -0x2
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_8
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method final j(Z)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lbig;->getChildCount()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    :goto_0
    if-ge v2, v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {p0, v2}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    iget-object v4, p0, Lbig;->l:Ljava/util/HashMap;

    .line 14
    .line 15
    invoke-virtual {v4, v3}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v3

    .line 19
    check-cast v3, Lbhy;

    .line 20
    .line 21
    if-eqz v3, :cond_1

    .line 22
    .line 23
    iget-object v4, v3, Lbhy;->b:Landroid/view/View;

    .line 24
    .line 25
    const-string v5, "button"

    .line 26
    .line 27
    invoke-static {v4}, Lbhi;->b(Landroid/view/View;)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v6

    .line 31
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    if-eqz v5, :cond_1

    .line 36
    .line 37
    iget-object v5, v3, Lbhy;->v:[Lbhw;

    .line 38
    .line 39
    if-eqz v5, :cond_1

    .line 40
    .line 41
    move v5, v1

    .line 42
    :goto_1
    iget-object v6, v3, Lbhy;->v:[Lbhw;

    .line 43
    .line 44
    array-length v7, v6

    .line 45
    if-ge v5, v7, :cond_1

    .line 46
    .line 47
    aget-object v6, v6, v5

    .line 48
    .line 49
    const/4 v7, 0x1

    .line 50
    if-eq v7, p1, :cond_0

    .line 51
    .line 52
    const/high16 v7, 0x42c80000    # 100.0f

    .line 53
    .line 54
    goto :goto_2

    .line 55
    :cond_0
    const/high16 v7, -0x3d380000    # -100.0f

    .line 56
    .line 57
    :goto_2
    invoke-virtual {v6, v7, v4}, Lbhw;->g(FLandroid/view/View;)V

    .line 58
    .line 59
    .line 60
    add-int/lit8 v5, v5, 0x1

    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_2
    return-void
.end method

.method final k(Z)V
    .locals 20

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-wide v1, v0, Lbig;->ab:J

    .line 4
    .line 5
    const-wide/16 v3, -0x1

    .line 6
    .line 7
    cmp-long v1, v1, v3

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    iput-wide v1, v0, Lbig;->ab:J

    .line 16
    .line 17
    :cond_0
    iget v1, v0, Lbig;->o:F

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    cmpl-float v3, v1, v2

    .line 21
    .line 22
    const/4 v4, -0x1

    .line 23
    const/high16 v5, 0x3f800000    # 1.0f

    .line 24
    .line 25
    if-lez v3, :cond_1

    .line 26
    .line 27
    cmpg-float v3, v1, v5

    .line 28
    .line 29
    if-gez v3, :cond_1

    .line 30
    .line 31
    iput v4, v0, Lbig;->g:I

    .line 32
    .line 33
    :cond_1
    iget-boolean v3, v0, Lbig;->ah:Z

    .line 34
    .line 35
    const/4 v6, 0x1

    .line 36
    const/4 v7, 0x0

    .line 37
    if-nez v3, :cond_3

    .line 38
    .line 39
    iget-boolean v3, v0, Lbig;->q:Z

    .line 40
    .line 41
    if-eqz v3, :cond_2

    .line 42
    .line 43
    if-nez p1, :cond_3

    .line 44
    .line 45
    iget v3, v0, Lbig;->p:F

    .line 46
    .line 47
    cmpl-float v3, v3, v1

    .line 48
    .line 49
    if-nez v3, :cond_3

    .line 50
    .line 51
    :cond_2
    move v3, v7

    .line 52
    goto/16 :goto_b

    .line 53
    .line 54
    :cond_3
    iget v3, v0, Lbig;->p:F

    .line 55
    .line 56
    sub-float/2addr v3, v1

    .line 57
    invoke-static {v3}, Ljava/lang/Math;->signum(F)F

    .line 58
    .line 59
    .line 60
    move-result v1

    .line 61
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 62
    .line 63
    .line 64
    move-result-wide v8

    .line 65
    iget-object v3, v0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 66
    .line 67
    instance-of v10, v3, Lbia;

    .line 68
    .line 69
    const v11, 0x3089705f    # 1.0E-9f

    .line 70
    .line 71
    .line 72
    if-nez v10, :cond_4

    .line 73
    .line 74
    iget-wide v12, v0, Lbig;->ab:J

    .line 75
    .line 76
    sub-long v12, v8, v12

    .line 77
    .line 78
    long-to-float v10, v12

    .line 79
    mul-float/2addr v10, v1

    .line 80
    mul-float/2addr v10, v11

    .line 81
    iget v12, v0, Lbig;->m:F

    .line 82
    .line 83
    div-float/2addr v10, v12

    .line 84
    goto :goto_0

    .line 85
    :cond_4
    move v10, v2

    .line 86
    :goto_0
    iget v12, v0, Lbig;->o:F

    .line 87
    .line 88
    add-float/2addr v12, v10

    .line 89
    iget-boolean v13, v0, Lbig;->ac:Z

    .line 90
    .line 91
    if-eqz v13, :cond_5

    .line 92
    .line 93
    iget v12, v0, Lbig;->p:F

    .line 94
    .line 95
    :cond_5
    cmpl-float v13, v1, v2

    .line 96
    .line 97
    if-lez v13, :cond_6

    .line 98
    .line 99
    iget v14, v0, Lbig;->p:F

    .line 100
    .line 101
    cmpl-float v15, v12, v14

    .line 102
    .line 103
    if-gez v15, :cond_7

    .line 104
    .line 105
    :cond_6
    cmpg-float v14, v1, v2

    .line 106
    .line 107
    if-gtz v14, :cond_8

    .line 108
    .line 109
    iget v14, v0, Lbig;->p:F

    .line 110
    .line 111
    cmpg-float v15, v12, v14

    .line 112
    .line 113
    if-gtz v15, :cond_8

    .line 114
    .line 115
    :cond_7
    move v12, v14

    .line 116
    iput-boolean v7, v0, Lbig;->q:Z

    .line 117
    .line 118
    move v14, v6

    .line 119
    goto :goto_1

    .line 120
    :cond_8
    move v14, v7

    .line 121
    :goto_1
    iput v12, v0, Lbig;->o:F

    .line 122
    .line 123
    iput v12, v0, Lbig;->n:F

    .line 124
    .line 125
    iput-wide v8, v0, Lbig;->ab:J

    .line 126
    .line 127
    const v15, 0x3727c5ac    # 1.0E-5f

    .line 128
    .line 129
    .line 130
    if-eqz v3, :cond_f

    .line 131
    .line 132
    if-nez v14, :cond_f

    .line 133
    .line 134
    iget-boolean v14, v0, Lbig;->ae:Z

    .line 135
    .line 136
    if-eqz v14, :cond_d

    .line 137
    .line 138
    move/from16 p1, v11

    .line 139
    .line 140
    iget-wide v11, v0, Lbig;->aa:J

    .line 141
    .line 142
    sub-long v11, v8, v11

    .line 143
    .line 144
    long-to-float v10, v11

    .line 145
    mul-float v10, v10, p1

    .line 146
    .line 147
    invoke-interface {v3, v10}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 148
    .line 149
    .line 150
    move-result v12

    .line 151
    iget-object v3, v0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 152
    .line 153
    iget-object v10, v0, Lbig;->af:Lbfs;

    .line 154
    .line 155
    const/4 v11, 0x2

    .line 156
    if-ne v3, v10, :cond_a

    .line 157
    .line 158
    iget-object v3, v10, Lbfs;->b:Lbeo;

    .line 159
    .line 160
    invoke-interface {v3}, Lbeo;->c()Z

    .line 161
    .line 162
    .line 163
    move-result v3

    .line 164
    if-eq v6, v3, :cond_9

    .line 165
    .line 166
    move v3, v6

    .line 167
    goto :goto_2

    .line 168
    :cond_9
    move v3, v11

    .line 169
    goto :goto_2

    .line 170
    :cond_a
    move v3, v7

    .line 171
    :goto_2
    iput v12, v0, Lbig;->o:F

    .line 172
    .line 173
    iput-wide v8, v0, Lbig;->ab:J

    .line 174
    .line 175
    iget-object v8, v0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 176
    .line 177
    instance-of v9, v8, Lbia;

    .line 178
    .line 179
    if-eqz v9, :cond_10

    .line 180
    .line 181
    check-cast v8, Lbia;

    .line 182
    .line 183
    invoke-virtual {v8}, Lbia;->a()F

    .line 184
    .line 185
    .line 186
    move-result v8

    .line 187
    iput v8, v0, Lbig;->e:F

    .line 188
    .line 189
    invoke-static {v8}, Ljava/lang/Math;->abs(F)F

    .line 190
    .line 191
    .line 192
    move-result v9

    .line 193
    iget v10, v0, Lbig;->m:F

    .line 194
    .line 195
    mul-float/2addr v9, v10

    .line 196
    cmpg-float v9, v9, v15

    .line 197
    .line 198
    if-gtz v9, :cond_b

    .line 199
    .line 200
    if-ne v3, v11, :cond_b

    .line 201
    .line 202
    iput-boolean v7, v0, Lbig;->q:Z

    .line 203
    .line 204
    :cond_b
    cmpl-float v9, v8, v2

    .line 205
    .line 206
    if-lez v9, :cond_c

    .line 207
    .line 208
    cmpl-float v9, v12, v5

    .line 209
    .line 210
    if-ltz v9, :cond_c

    .line 211
    .line 212
    iput v5, v0, Lbig;->o:F

    .line 213
    .line 214
    iput-boolean v7, v0, Lbig;->q:Z

    .line 215
    .line 216
    move v12, v5

    .line 217
    :cond_c
    cmpg-float v8, v8, v2

    .line 218
    .line 219
    if-gez v8, :cond_10

    .line 220
    .line 221
    cmpg-float v8, v12, v2

    .line 222
    .line 223
    if-gtz v8, :cond_10

    .line 224
    .line 225
    iput v2, v0, Lbig;->o:F

    .line 226
    .line 227
    iput-boolean v7, v0, Lbig;->q:Z

    .line 228
    .line 229
    move v12, v2

    .line 230
    goto :goto_5

    .line 231
    :cond_d
    invoke-interface {v3, v12}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 232
    .line 233
    .line 234
    move-result v3

    .line 235
    iget-object v8, v0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 236
    .line 237
    instance-of v9, v8, Lbia;

    .line 238
    .line 239
    if-eqz v9, :cond_e

    .line 240
    .line 241
    check-cast v8, Lbia;

    .line 242
    .line 243
    invoke-virtual {v8}, Lbia;->a()F

    .line 244
    .line 245
    .line 246
    move-result v8

    .line 247
    iput v8, v0, Lbig;->e:F

    .line 248
    .line 249
    goto :goto_3

    .line 250
    :cond_e
    add-float/2addr v12, v10

    .line 251
    invoke-interface {v8, v12}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 252
    .line 253
    .line 254
    move-result v8

    .line 255
    sub-float/2addr v8, v3

    .line 256
    mul-float/2addr v8, v1

    .line 257
    div-float/2addr v8, v10

    .line 258
    iput v8, v0, Lbig;->e:F

    .line 259
    .line 260
    :goto_3
    move v12, v3

    .line 261
    goto :goto_4

    .line 262
    :cond_f
    iput v10, v0, Lbig;->e:F

    .line 263
    .line 264
    :goto_4
    move v3, v7

    .line 265
    :cond_10
    :goto_5
    iget v8, v0, Lbig;->e:F

    .line 266
    .line 267
    invoke-static {v8}, Ljava/lang/Math;->abs(F)F

    .line 268
    .line 269
    .line 270
    move-result v8

    .line 271
    cmpl-float v8, v8, v15

    .line 272
    .line 273
    if-lez v8, :cond_11

    .line 274
    .line 275
    const/4 v8, 0x3

    .line 276
    invoke-virtual {v0, v8}, Lbig;->z(I)V

    .line 277
    .line 278
    .line 279
    :cond_11
    const/4 v8, 0x4

    .line 280
    if-eq v3, v6, :cond_16

    .line 281
    .line 282
    if-lez v13, :cond_12

    .line 283
    .line 284
    iget v3, v0, Lbig;->p:F

    .line 285
    .line 286
    cmpl-float v9, v12, v3

    .line 287
    .line 288
    if-gez v9, :cond_13

    .line 289
    .line 290
    :cond_12
    cmpg-float v3, v1, v2

    .line 291
    .line 292
    if-gtz v3, :cond_14

    .line 293
    .line 294
    iget v3, v0, Lbig;->p:F

    .line 295
    .line 296
    cmpg-float v9, v12, v3

    .line 297
    .line 298
    if-gtz v9, :cond_14

    .line 299
    .line 300
    :cond_13
    move v12, v3

    .line 301
    iput-boolean v7, v0, Lbig;->q:Z

    .line 302
    .line 303
    :cond_14
    cmpl-float v3, v12, v5

    .line 304
    .line 305
    if-gez v3, :cond_15

    .line 306
    .line 307
    cmpg-float v3, v12, v2

    .line 308
    .line 309
    if-gtz v3, :cond_16

    .line 310
    .line 311
    :cond_15
    iput-boolean v7, v0, Lbig;->q:Z

    .line 312
    .line 313
    invoke-virtual {v0, v8}, Lbig;->z(I)V

    .line 314
    .line 315
    .line 316
    :cond_16
    invoke-virtual {v0}, Lbig;->getChildCount()I

    .line 317
    .line 318
    .line 319
    move-result v3

    .line 320
    iput-boolean v7, v0, Lbig;->ah:Z

    .line 321
    .line 322
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 323
    .line 324
    .line 325
    move-result-wide v17

    .line 326
    iput v12, v0, Lbig;->H:F

    .line 327
    .line 328
    iget-object v9, v0, Lbig;->d:Landroid/view/animation/Interpolator;

    .line 329
    .line 330
    if-nez v9, :cond_17

    .line 331
    .line 332
    move/from16 v16, v12

    .line 333
    .line 334
    goto :goto_6

    .line 335
    :cond_17
    invoke-interface {v9, v12}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 336
    .line 337
    .line 338
    move-result v9

    .line 339
    move/from16 v16, v9

    .line 340
    .line 341
    :goto_6
    iget-object v9, v0, Lbig;->d:Landroid/view/animation/Interpolator;

    .line 342
    .line 343
    if-eqz v9, :cond_18

    .line 344
    .line 345
    iget v10, v0, Lbig;->m:F

    .line 346
    .line 347
    div-float v10, v1, v10

    .line 348
    .line 349
    add-float/2addr v10, v12

    .line 350
    invoke-interface {v9, v10}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 351
    .line 352
    .line 353
    move-result v9

    .line 354
    iput v9, v0, Lbig;->e:F

    .line 355
    .line 356
    iget-object v10, v0, Lbig;->d:Landroid/view/animation/Interpolator;

    .line 357
    .line 358
    invoke-interface {v10, v12}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 359
    .line 360
    .line 361
    move-result v10

    .line 362
    sub-float/2addr v9, v10

    .line 363
    iput v9, v0, Lbig;->e:F

    .line 364
    .line 365
    :cond_18
    move v9, v7

    .line 366
    :goto_7
    if-ge v9, v3, :cond_1a

    .line 367
    .line 368
    invoke-virtual {v0, v9}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 369
    .line 370
    .line 371
    move-result-object v15

    .line 372
    iget-object v10, v0, Lbig;->l:Ljava/util/HashMap;

    .line 373
    .line 374
    invoke-virtual {v10, v15}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 375
    .line 376
    .line 377
    move-result-object v10

    .line 378
    move-object v14, v10

    .line 379
    check-cast v14, Lbhy;

    .line 380
    .line 381
    if-eqz v14, :cond_19

    .line 382
    .line 383
    iget-boolean v10, v0, Lbig;->ah:Z

    .line 384
    .line 385
    iget-object v11, v0, Lbig;->as:Lcdy;

    .line 386
    .line 387
    move-object/from16 v19, v11

    .line 388
    .line 389
    invoke-virtual/range {v14 .. v19}, Lbhy;->j(Landroid/view/View;FJLcdy;)Z

    .line 390
    .line 391
    .line 392
    move-result v11

    .line 393
    or-int/2addr v10, v11

    .line 394
    iput-boolean v10, v0, Lbig;->ah:Z

    .line 395
    .line 396
    :cond_19
    add-int/lit8 v9, v9, 0x1

    .line 397
    .line 398
    goto :goto_7

    .line 399
    :cond_1a
    if-lez v13, :cond_1b

    .line 400
    .line 401
    iget v3, v0, Lbig;->p:F

    .line 402
    .line 403
    cmpl-float v3, v12, v3

    .line 404
    .line 405
    if-gez v3, :cond_1c

    .line 406
    .line 407
    :cond_1b
    cmpg-float v3, v1, v2

    .line 408
    .line 409
    if-gtz v3, :cond_1d

    .line 410
    .line 411
    iget v3, v0, Lbig;->p:F

    .line 412
    .line 413
    cmpg-float v3, v12, v3

    .line 414
    .line 415
    if-gtz v3, :cond_1d

    .line 416
    .line 417
    :cond_1c
    move v3, v6

    .line 418
    goto :goto_8

    .line 419
    :cond_1d
    move v3, v7

    .line 420
    :goto_8
    iget-boolean v9, v0, Lbig;->ah:Z

    .line 421
    .line 422
    if-nez v9, :cond_1e

    .line 423
    .line 424
    iget-boolean v9, v0, Lbig;->q:Z

    .line 425
    .line 426
    if-nez v9, :cond_1e

    .line 427
    .line 428
    if-eqz v3, :cond_1e

    .line 429
    .line 430
    invoke-virtual {v0, v8}, Lbig;->z(I)V

    .line 431
    .line 432
    .line 433
    :cond_1e
    iget-boolean v9, v0, Lbig;->A:Z

    .line 434
    .line 435
    if-eqz v9, :cond_1f

    .line 436
    .line 437
    invoke-virtual {v0}, Landroidx/constraintlayout/widget/ConstraintLayout;->requestLayout()V

    .line 438
    .line 439
    .line 440
    :cond_1f
    iget-boolean v9, v0, Lbig;->ah:Z

    .line 441
    .line 442
    xor-int/2addr v3, v6

    .line 443
    or-int/2addr v9, v3

    .line 444
    iput-boolean v9, v0, Lbig;->ah:Z

    .line 445
    .line 446
    cmpg-float v3, v12, v2

    .line 447
    .line 448
    if-gtz v3, :cond_20

    .line 449
    .line 450
    iget v3, v0, Lbig;->f:I

    .line 451
    .line 452
    if-eq v3, v4, :cond_20

    .line 453
    .line 454
    iget v4, v0, Lbig;->g:I

    .line 455
    .line 456
    if-eq v4, v3, :cond_20

    .line 457
    .line 458
    iput v3, v0, Lbig;->g:I

    .line 459
    .line 460
    iget-object v4, v0, Lbig;->b:Lbil;

    .line 461
    .line 462
    invoke-virtual {v4, v3}, Lbil;->m(I)Lbjd;

    .line 463
    .line 464
    .line 465
    move-result-object v3

    .line 466
    invoke-virtual {v3, v0}, Lbjd;->f(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 467
    .line 468
    .line 469
    invoke-virtual {v0, v8}, Lbig;->z(I)V

    .line 470
    .line 471
    .line 472
    move v3, v6

    .line 473
    goto :goto_9

    .line 474
    :cond_20
    move v3, v7

    .line 475
    :goto_9
    float-to-double v9, v12

    .line 476
    const-wide/high16 v14, 0x3ff0000000000000L    # 1.0

    .line 477
    .line 478
    cmpl-double v4, v9, v14

    .line 479
    .line 480
    if-ltz v4, :cond_21

    .line 481
    .line 482
    iget v4, v0, Lbig;->g:I

    .line 483
    .line 484
    iget v9, v0, Lbig;->h:I

    .line 485
    .line 486
    if-eq v4, v9, :cond_21

    .line 487
    .line 488
    iput v9, v0, Lbig;->g:I

    .line 489
    .line 490
    iget-object v3, v0, Lbig;->b:Lbil;

    .line 491
    .line 492
    invoke-virtual {v3, v9}, Lbil;->m(I)Lbjd;

    .line 493
    .line 494
    .line 495
    move-result-object v3

    .line 496
    invoke-virtual {v3, v0}, Lbjd;->f(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 497
    .line 498
    .line 499
    invoke-virtual {v0, v8}, Lbig;->z(I)V

    .line 500
    .line 501
    .line 502
    move v3, v6

    .line 503
    :cond_21
    iget-boolean v4, v0, Lbig;->ah:Z

    .line 504
    .line 505
    if-nez v4, :cond_24

    .line 506
    .line 507
    iget-boolean v4, v0, Lbig;->q:Z

    .line 508
    .line 509
    if-nez v4, :cond_24

    .line 510
    .line 511
    if-lez v13, :cond_22

    .line 512
    .line 513
    cmpl-float v4, v12, v5

    .line 514
    .line 515
    if-eqz v4, :cond_23

    .line 516
    .line 517
    :cond_22
    cmpg-float v4, v1, v2

    .line 518
    .line 519
    if-gez v4, :cond_25

    .line 520
    .line 521
    cmpl-float v4, v12, v2

    .line 522
    .line 523
    if-nez v4, :cond_25

    .line 524
    .line 525
    :cond_23
    invoke-virtual {v0, v8}, Lbig;->z(I)V

    .line 526
    .line 527
    .line 528
    goto :goto_a

    .line 529
    :cond_24
    invoke-virtual {v0}, Lbig;->invalidate()V

    .line 530
    .line 531
    .line 532
    :cond_25
    :goto_a
    iget-boolean v4, v0, Lbig;->ah:Z

    .line 533
    .line 534
    if-nez v4, :cond_28

    .line 535
    .line 536
    iget-boolean v4, v0, Lbig;->q:Z

    .line 537
    .line 538
    if-nez v4, :cond_28

    .line 539
    .line 540
    if-lez v13, :cond_26

    .line 541
    .line 542
    cmpl-float v4, v12, v5

    .line 543
    .line 544
    if-eqz v4, :cond_27

    .line 545
    .line 546
    :cond_26
    cmpg-float v1, v1, v2

    .line 547
    .line 548
    if-gez v1, :cond_28

    .line 549
    .line 550
    cmpl-float v1, v12, v2

    .line 551
    .line 552
    if-nez v1, :cond_28

    .line 553
    .line 554
    :cond_27
    invoke-virtual {v0}, Lbig;->n()V

    .line 555
    .line 556
    .line 557
    :cond_28
    :goto_b
    iget v1, v0, Lbig;->o:F

    .line 558
    .line 559
    cmpl-float v4, v1, v5

    .line 560
    .line 561
    if-ltz v4, :cond_2a

    .line 562
    .line 563
    iget v1, v0, Lbig;->g:I

    .line 564
    .line 565
    iget v2, v0, Lbig;->h:I

    .line 566
    .line 567
    if-ne v1, v2, :cond_29

    .line 568
    .line 569
    move v7, v6

    .line 570
    :cond_29
    xor-int/2addr v7, v6

    .line 571
    or-int/2addr v3, v7

    .line 572
    iput v2, v0, Lbig;->g:I

    .line 573
    .line 574
    goto :goto_c

    .line 575
    :cond_2a
    cmpg-float v1, v1, v2

    .line 576
    .line 577
    if-gtz v1, :cond_2c

    .line 578
    .line 579
    iget v1, v0, Lbig;->g:I

    .line 580
    .line 581
    iget v2, v0, Lbig;->f:I

    .line 582
    .line 583
    if-ne v1, v2, :cond_2b

    .line 584
    .line 585
    move v7, v6

    .line 586
    :cond_2b
    xor-int/2addr v7, v6

    .line 587
    or-int/2addr v3, v7

    .line 588
    iput v2, v0, Lbig;->g:I

    .line 589
    .line 590
    :cond_2c
    :goto_c
    iget-boolean v1, v0, Lbig;->ao:Z

    .line 591
    .line 592
    or-int/2addr v1, v3

    .line 593
    iput-boolean v1, v0, Lbig;->ao:Z

    .line 594
    .line 595
    if-eqz v3, :cond_2d

    .line 596
    .line 597
    iget-boolean v1, v0, Lbig;->an:Z

    .line 598
    .line 599
    if-nez v1, :cond_2d

    .line 600
    .line 601
    invoke-virtual {v0}, Landroidx/constraintlayout/widget/ConstraintLayout;->requestLayout()V

    .line 602
    .line 603
    .line 604
    :cond_2d
    iget v1, v0, Lbig;->o:F

    .line 605
    .line 606
    iput v1, v0, Lbig;->n:F

    .line 607
    .line 608
    return-void
.end method

.method protected final l()V
    .locals 4

    .line 1
    iget-object v0, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    iget v0, p0, Lbig;->al:I

    .line 12
    .line 13
    const/4 v1, -0x1

    .line 14
    if-ne v0, v1, :cond_1

    .line 15
    .line 16
    iget v0, p0, Lbig;->g:I

    .line 17
    .line 18
    iput v0, p0, Lbig;->al:I

    .line 19
    .line 20
    iget-object v0, p0, Lbig;->M:Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-nez v2, :cond_0

    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    add-int/2addr v2, v1

    .line 33
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Ljava/lang/Integer;

    .line 38
    .line 39
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    goto :goto_0

    .line 44
    :cond_0
    move v2, v1

    .line 45
    :goto_0
    iget v3, p0, Lbig;->g:I

    .line 46
    .line 47
    if-eq v2, v3, :cond_1

    .line 48
    .line 49
    if-eq v3, v1, :cond_1

    .line 50
    .line 51
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 56
    .line 57
    .line 58
    :cond_1
    invoke-direct {p0}, Lbig;->M()V

    .line 59
    .line 60
    .line 61
    iget-object v0, p0, Lbig;->J:Ljava/lang/Runnable;

    .line 62
    .line 63
    if-eqz v0, :cond_2

    .line 64
    .line 65
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 66
    .line 67
    .line 68
    const/4 v0, 0x0

    .line 69
    iput-object v0, p0, Lbig;->J:Ljava/lang/Runnable;

    .line 70
    .line 71
    :cond_2
    return-void
.end method

.method final m(IFFF[F)V
    .locals 12

    .line 1
    iget-object v0, p0, Lbig;->l:Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-virtual/range {p0 .. p1}, Landroidx/constraintlayout/widget/ConstraintLayout;->C(I)Landroid/view/View;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-virtual {v0, p0}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lbhy;

    .line 12
    .line 13
    if-eqz v0, :cond_4

    .line 14
    .line 15
    iget-object p1, v0, Lbhy;->r:[F

    .line 16
    .line 17
    invoke-virtual {v0, p2, p1}, Lbhy;->a(F[F)F

    .line 18
    .line 19
    .line 20
    move-result v1

    .line 21
    iget-object v2, v0, Lbhy;->i:[Lbeb;

    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    if-eqz v2, :cond_2

    .line 25
    .line 26
    aget-object v2, v2, v3

    .line 27
    .line 28
    float-to-double v4, v1

    .line 29
    iget-object v1, v0, Lbhy;->p:[D

    .line 30
    .line 31
    invoke-virtual {v2, v4, v5, v1}, Lbeb;->c(D[D)V

    .line 32
    .line 33
    .line 34
    iget-object v1, v0, Lbhy;->i:[Lbeb;

    .line 35
    .line 36
    aget-object v1, v1, v3

    .line 37
    .line 38
    iget-object v2, v0, Lbhy;->o:[D

    .line 39
    .line 40
    invoke-virtual {v1, v4, v5, v2}, Lbeb;->a(D[D)V

    .line 41
    .line 42
    .line 43
    aget p1, p1, v3

    .line 44
    .line 45
    :goto_0
    iget-object v10, v0, Lbhy;->p:[D

    .line 46
    .line 47
    array-length v1, v10

    .line 48
    if-ge v3, v1, :cond_0

    .line 49
    .line 50
    aget-wide v1, v10, v3

    .line 51
    .line 52
    float-to-double v6, p1

    .line 53
    mul-double/2addr v1, v6

    .line 54
    aput-wide v1, v10, v3

    .line 55
    .line 56
    add-int/lit8 v3, v3, 0x1

    .line 57
    .line 58
    goto :goto_0

    .line 59
    :cond_0
    iget-object p1, v0, Lbhy;->j:Lbeb;

    .line 60
    .line 61
    if-eqz p1, :cond_1

    .line 62
    .line 63
    iget-object v1, v0, Lbhy;->o:[D

    .line 64
    .line 65
    array-length v2, v1

    .line 66
    if-lez v2, :cond_3

    .line 67
    .line 68
    invoke-virtual {p1, v4, v5, v1}, Lbeb;->a(D[D)V

    .line 69
    .line 70
    .line 71
    iget-object p1, v0, Lbhy;->j:Lbeb;

    .line 72
    .line 73
    iget-object v1, v0, Lbhy;->p:[D

    .line 74
    .line 75
    invoke-virtual {p1, v4, v5, v1}, Lbeb;->c(D[D)V

    .line 76
    .line 77
    .line 78
    iget-object v4, v0, Lbhy;->n:[I

    .line 79
    .line 80
    iget-object v5, v0, Lbhy;->p:[D

    .line 81
    .line 82
    iget-object v6, v0, Lbhy;->o:[D

    .line 83
    .line 84
    move v1, p3

    .line 85
    move/from16 v2, p4

    .line 86
    .line 87
    move-object/from16 v3, p5

    .line 88
    .line 89
    invoke-static/range {v1 .. v6}, Lbih;->e(FF[F[I[D[D)V

    .line 90
    .line 91
    .line 92
    goto :goto_1

    .line 93
    :cond_1
    iget-object v9, v0, Lbhy;->n:[I

    .line 94
    .line 95
    iget-object v11, v0, Lbhy;->o:[D

    .line 96
    .line 97
    move v6, p3

    .line 98
    move/from16 v7, p4

    .line 99
    .line 100
    move-object/from16 v8, p5

    .line 101
    .line 102
    invoke-static/range {v6 .. v11}, Lbih;->e(FF[F[I[D[D)V

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :cond_2
    iget-object p1, v0, Lbhy;->f:Lbih;

    .line 107
    .line 108
    iget-object v0, v0, Lbhy;->e:Lbih;

    .line 109
    .line 110
    iget v1, p1, Lbih;->f:F

    .line 111
    .line 112
    iget v2, v0, Lbih;->f:F

    .line 113
    .line 114
    sub-float/2addr v1, v2

    .line 115
    iget v2, p1, Lbih;->g:F

    .line 116
    .line 117
    iget v4, v0, Lbih;->g:F

    .line 118
    .line 119
    sub-float/2addr v2, v4

    .line 120
    iget v4, p1, Lbih;->h:F

    .line 121
    .line 122
    iget v5, v0, Lbih;->h:F

    .line 123
    .line 124
    sub-float/2addr v4, v5

    .line 125
    iget p1, p1, Lbih;->i:F

    .line 126
    .line 127
    iget v0, v0, Lbih;->i:F

    .line 128
    .line 129
    sub-float/2addr p1, v0

    .line 130
    const/high16 v0, 0x3f800000    # 1.0f

    .line 131
    .line 132
    sub-float v5, v0, p3

    .line 133
    .line 134
    add-float/2addr v4, v1

    .line 135
    mul-float/2addr v4, p3

    .line 136
    mul-float/2addr v1, v5

    .line 137
    add-float/2addr v1, v4

    .line 138
    aput v1, p5, v3

    .line 139
    .line 140
    sub-float v0, v0, p4

    .line 141
    .line 142
    add-float/2addr p1, v2

    .line 143
    mul-float p1, p1, p4

    .line 144
    .line 145
    mul-float/2addr v2, v0

    .line 146
    add-float/2addr v2, p1

    .line 147
    const/4 p1, 0x1

    .line 148
    aput v2, p5, p1

    .line 149
    .line 150
    :cond_3
    :goto_1
    invoke-virtual {p0}, Landroid/view/View;->getY()F

    .line 151
    .line 152
    .line 153
    goto :goto_3

    .line 154
    :cond_4
    if-nez p0, :cond_5

    .line 155
    .line 156
    const-string p0, ""

    .line 157
    .line 158
    invoke-static {p1, p0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    goto :goto_2

    .line 163
    :cond_5
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 164
    .line 165
    .line 166
    move-result-object p0

    .line 167
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    invoke-virtual {p0, p1}, Landroid/content/res/Resources;->getResourceName(I)Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object p0

    .line 175
    :goto_2
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    const-string p1, "MotionLayout"

    .line 180
    .line 181
    const-string v0, "WARNING could not find view id "

    .line 182
    .line 183
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    invoke-static {p1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 188
    .line 189
    .line 190
    :goto_3
    return-void
.end method

.method final n()V
    .locals 12

    .line 1
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-eqz v0, :cond_b

    .line 4
    .line 5
    iget v1, p0, Lbig;->g:I

    .line 6
    .line 7
    invoke-virtual {v0, p0, v1}, Lbil;->k(Lbig;I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Landroidx/constraintlayout/widget/ConstraintLayout;->requestLayout()V

    .line 14
    .line 15
    .line 16
    return-void

    .line 17
    :cond_0
    iget v0, p0, Lbig;->g:I

    .line 18
    .line 19
    const/4 v1, -0x1

    .line 20
    if-eq v0, v1, :cond_8

    .line 21
    .line 22
    iget-object v2, p0, Lbig;->b:Lbil;

    .line 23
    .line 24
    iget-object v3, v2, Lbil;->c:Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 27
    .line 28
    .line 29
    move-result v4

    .line 30
    const/4 v5, 0x0

    .line 31
    move v6, v5

    .line 32
    :goto_0
    if-ge v6, v4, :cond_2

    .line 33
    .line 34
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v7

    .line 38
    check-cast v7, Lbik;

    .line 39
    .line 40
    iget-object v8, v7, Lbik;->l:Ljava/util/ArrayList;

    .line 41
    .line 42
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 43
    .line 44
    .line 45
    move-result v8

    .line 46
    if-lez v8, :cond_1

    .line 47
    .line 48
    iget-object v7, v7, Lbik;->l:Ljava/util/ArrayList;

    .line 49
    .line 50
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 51
    .line 52
    .line 53
    move-result v8

    .line 54
    move v9, v5

    .line 55
    :goto_1
    if-ge v9, v8, :cond_1

    .line 56
    .line 57
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v10

    .line 61
    check-cast v10, Lbij;

    .line 62
    .line 63
    invoke-virtual {v10, p0}, Lbij;->b(Lbig;)V

    .line 64
    .line 65
    .line 66
    add-int/lit8 v9, v9, 0x1

    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    add-int/lit8 v6, v6, 0x1

    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_2
    iget-object v2, v2, Lbil;->d:Ljava/util/ArrayList;

    .line 73
    .line 74
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    move v6, v5

    .line 79
    :goto_2
    if-ge v6, v4, :cond_4

    .line 80
    .line 81
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    check-cast v7, Lbik;

    .line 86
    .line 87
    iget-object v8, v7, Lbik;->l:Ljava/util/ArrayList;

    .line 88
    .line 89
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 90
    .line 91
    .line 92
    move-result v8

    .line 93
    if-lez v8, :cond_3

    .line 94
    .line 95
    iget-object v7, v7, Lbik;->l:Ljava/util/ArrayList;

    .line 96
    .line 97
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 98
    .line 99
    .line 100
    move-result v8

    .line 101
    move v9, v5

    .line 102
    :goto_3
    if-ge v9, v8, :cond_3

    .line 103
    .line 104
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v10

    .line 108
    check-cast v10, Lbij;

    .line 109
    .line 110
    invoke-virtual {v10, p0}, Lbij;->b(Lbig;)V

    .line 111
    .line 112
    .line 113
    add-int/lit8 v9, v9, 0x1

    .line 114
    .line 115
    goto :goto_3

    .line 116
    :cond_3
    add-int/lit8 v6, v6, 0x1

    .line 117
    .line 118
    goto :goto_2

    .line 119
    :cond_4
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    move v6, v5

    .line 124
    :goto_4
    if-ge v6, v4, :cond_6

    .line 125
    .line 126
    invoke-interface {v3, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v7

    .line 130
    check-cast v7, Lbik;

    .line 131
    .line 132
    iget-object v8, v7, Lbik;->l:Ljava/util/ArrayList;

    .line 133
    .line 134
    invoke-virtual {v8}, Ljava/util/ArrayList;->size()I

    .line 135
    .line 136
    .line 137
    move-result v8

    .line 138
    if-lez v8, :cond_5

    .line 139
    .line 140
    iget-object v8, v7, Lbik;->l:Ljava/util/ArrayList;

    .line 141
    .line 142
    invoke-interface {v8}, Ljava/util/List;->size()I

    .line 143
    .line 144
    .line 145
    move-result v9

    .line 146
    move v10, v5

    .line 147
    :goto_5
    if-ge v10, v9, :cond_5

    .line 148
    .line 149
    invoke-interface {v8, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v11

    .line 153
    check-cast v11, Lbij;

    .line 154
    .line 155
    invoke-virtual {v11, p0, v0, v7}, Lbij;->a(Lbig;ILbik;)V

    .line 156
    .line 157
    .line 158
    add-int/lit8 v10, v10, 0x1

    .line 159
    .line 160
    goto :goto_5

    .line 161
    :cond_5
    add-int/lit8 v6, v6, 0x1

    .line 162
    .line 163
    goto :goto_4

    .line 164
    :cond_6
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 165
    .line 166
    .line 167
    move-result v3

    .line 168
    move v4, v5

    .line 169
    :goto_6
    if-ge v4, v3, :cond_8

    .line 170
    .line 171
    invoke-interface {v2, v4}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v6

    .line 175
    check-cast v6, Lbik;

    .line 176
    .line 177
    iget-object v7, v6, Lbik;->l:Ljava/util/ArrayList;

    .line 178
    .line 179
    invoke-virtual {v7}, Ljava/util/ArrayList;->size()I

    .line 180
    .line 181
    .line 182
    move-result v7

    .line 183
    if-lez v7, :cond_7

    .line 184
    .line 185
    iget-object v7, v6, Lbik;->l:Ljava/util/ArrayList;

    .line 186
    .line 187
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    move v9, v5

    .line 192
    :goto_7
    if-ge v9, v8, :cond_7

    .line 193
    .line 194
    invoke-interface {v7, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object v10

    .line 198
    check-cast v10, Lbij;

    .line 199
    .line 200
    invoke-virtual {v10, p0, v0, v6}, Lbij;->a(Lbig;ILbik;)V

    .line 201
    .line 202
    .line 203
    add-int/lit8 v9, v9, 0x1

    .line 204
    .line 205
    goto :goto_7

    .line 206
    :cond_7
    add-int/lit8 v4, v4, 0x1

    .line 207
    .line 208
    goto :goto_6

    .line 209
    :cond_8
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 210
    .line 211
    invoke-virtual {v0}, Lbil;->l()Z

    .line 212
    .line 213
    .line 214
    move-result v0

    .line 215
    if-eqz v0, :cond_b

    .line 216
    .line 217
    iget-object p0, p0, Lbig;->b:Lbil;

    .line 218
    .line 219
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 220
    .line 221
    if-eqz p0, :cond_b

    .line 222
    .line 223
    iget-object p0, p0, Lbik;->k:Lbim;

    .line 224
    .line 225
    if-eqz p0, :cond_b

    .line 226
    .line 227
    iget v0, p0, Lbim;->b:I

    .line 228
    .line 229
    const/4 v2, 0x0

    .line 230
    if-eq v0, v1, :cond_9

    .line 231
    .line 232
    iget-object v1, p0, Lbim;->q:Lbig;

    .line 233
    .line 234
    invoke-virtual {v1, v0}, Lbig;->findViewById(I)Landroid/view/View;

    .line 235
    .line 236
    .line 237
    move-result-object v0

    .line 238
    if-nez v0, :cond_a

    .line 239
    .line 240
    invoke-virtual {v1}, Lbig;->getContext()Landroid/content/Context;

    .line 241
    .line 242
    .line 243
    move-result-object v1

    .line 244
    iget p0, p0, Lbim;->b:I

    .line 245
    .line 246
    invoke-static {v1, p0}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 251
    .line 252
    .line 253
    move-result-object p0

    .line 254
    const-string v1, "TouchResponse"

    .line 255
    .line 256
    const-string v3, "cannot find TouchAnchorId @id/"

    .line 257
    .line 258
    invoke-virtual {v3, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    invoke-static {v1, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 263
    .line 264
    .line 265
    goto :goto_8

    .line 266
    :cond_9
    move-object v0, v2

    .line 267
    :cond_a
    :goto_8
    instance-of p0, v0, Landroidx/core/widget/NestedScrollView;

    .line 268
    .line 269
    if-eqz p0, :cond_b

    .line 270
    .line 271
    check-cast v0, Landroidx/core/widget/NestedScrollView;

    .line 272
    .line 273
    new-instance p0, Ldtb;

    .line 274
    .line 275
    const/4 v1, 0x1

    .line 276
    invoke-direct {p0, v1}, Ldtb;-><init>(I)V

    .line 277
    .line 278
    .line 279
    invoke-virtual {v0, p0}, Landroidx/core/widget/NestedScrollView;->setOnTouchListener(Landroid/view/View$OnTouchListener;)V

    .line 280
    .line 281
    .line 282
    new-instance p0, Lbjl;

    .line 283
    .line 284
    invoke-direct {p0, v2}, Lbjl;-><init>([B)V

    .line 285
    .line 286
    .line 287
    iput-object p0, v0, Landroidx/core/widget/NestedScrollView;->f:Lbjl;

    .line 288
    .line 289
    :cond_b
    return-void
.end method

.method protected final o(I)V
    .locals 0

    .line 1
    const/4 p1, 0x0

    .line 2
    iput-object p1, p0, Lbig;->U:Lbiw;

    .line 3
    .line 4
    return-void
.end method

.method protected final onAttachedToWindow()V
    .locals 9

    .line 1
    invoke-super {p0}, Landroidx/constraintlayout/widget/ConstraintLayout;->onAttachedToWindow()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lbig;->getDisplay()Landroid/view/Display;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Landroid/view/Display;->getRotation()I

    .line 11
    .line 12
    .line 13
    :cond_0
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 14
    .line 15
    const/4 v1, -0x1

    .line 16
    if-eqz v0, :cond_5

    .line 17
    .line 18
    iget v2, p0, Lbig;->g:I

    .line 19
    .line 20
    if-eq v2, v1, :cond_5

    .line 21
    .line 22
    invoke-virtual {v0, v2}, Lbil;->m(I)Lbjd;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    iget-object v2, p0, Lbig;->b:Lbil;

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    :goto_0
    iget-object v4, v2, Lbil;->e:Landroid/util/SparseArray;

    .line 30
    .line 31
    invoke-virtual {v4}, Landroid/util/SparseArray;->size()I

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    if-ge v3, v5, :cond_3

    .line 36
    .line 37
    invoke-virtual {v4, v3}, Landroid/util/SparseArray;->keyAt(I)I

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    iget-object v5, v2, Lbil;->f:Landroid/util/SparseIntArray;

    .line 42
    .line 43
    invoke-virtual {v5, v4}, Landroid/util/SparseIntArray;->get(I)I

    .line 44
    .line 45
    .line 46
    move-result v6

    .line 47
    invoke-virtual {v5}, Landroid/util/SparseIntArray;->size()I

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    :goto_1
    if-lez v6, :cond_2

    .line 52
    .line 53
    if-eq v6, v4, :cond_1

    .line 54
    .line 55
    add-int/lit8 v8, v7, -0x1

    .line 56
    .line 57
    if-ltz v7, :cond_1

    .line 58
    .line 59
    invoke-virtual {v5, v6}, Landroid/util/SparseIntArray;->get(I)I

    .line 60
    .line 61
    .line 62
    move-result v6

    .line 63
    move v7, v8

    .line 64
    goto :goto_1

    .line 65
    :cond_1
    const-string v2, "MotionScene"

    .line 66
    .line 67
    const-string v3, "Cannot be derived from yourself"

    .line 68
    .line 69
    invoke-static {v2, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 70
    .line 71
    .line 72
    goto :goto_2

    .line 73
    :cond_2
    invoke-virtual {v2, v4, p0}, Lbil;->i(ILbig;)V

    .line 74
    .line 75
    .line 76
    add-int/lit8 v3, v3, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_3
    :goto_2
    if-eqz v0, :cond_4

    .line 80
    .line 81
    invoke-virtual {v0, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 82
    .line 83
    .line 84
    :cond_4
    iget v0, p0, Lbig;->g:I

    .line 85
    .line 86
    iput v0, p0, Lbig;->f:I

    .line 87
    .line 88
    :cond_5
    invoke-virtual {p0}, Lbig;->n()V

    .line 89
    .line 90
    .line 91
    iget-object v0, p0, Lbig;->I:Lbif;

    .line 92
    .line 93
    const/4 v2, 0x3

    .line 94
    const/4 v3, 0x2

    .line 95
    if-eqz v0, :cond_11

    .line 96
    .line 97
    iget p0, v0, Lbif;->c:I

    .line 98
    .line 99
    if-ne p0, v1, :cond_6

    .line 100
    .line 101
    iget p0, v0, Lbif;->d:I

    .line 102
    .line 103
    if-eq p0, v1, :cond_9

    .line 104
    .line 105
    move p0, v1

    .line 106
    :cond_6
    if-ne p0, v1, :cond_7

    .line 107
    .line 108
    iget-object p0, v0, Lbif;->e:Lbig;

    .line 109
    .line 110
    iget v4, v0, Lbif;->d:I

    .line 111
    .line 112
    invoke-virtual {p0, v4}, Lbig;->w(I)V

    .line 113
    .line 114
    .line 115
    goto :goto_3

    .line 116
    :cond_7
    iget v4, v0, Lbif;->d:I

    .line 117
    .line 118
    if-ne v4, v1, :cond_8

    .line 119
    .line 120
    iget-object v4, v0, Lbif;->e:Lbig;

    .line 121
    .line 122
    invoke-virtual {v4, p0}, Lbig;->A(I)V

    .line 123
    .line 124
    .line 125
    goto :goto_3

    .line 126
    :cond_8
    iget-object v5, v0, Lbif;->e:Lbig;

    .line 127
    .line 128
    invoke-virtual {v5, p0, v4}, Lbig;->s(II)V

    .line 129
    .line 130
    .line 131
    :goto_3
    iget-object p0, v0, Lbif;->e:Lbig;

    .line 132
    .line 133
    invoke-virtual {p0, v3}, Lbig;->z(I)V

    .line 134
    .line 135
    .line 136
    :cond_9
    iget p0, v0, Lbif;->b:F

    .line 137
    .line 138
    invoke-static {p0}, Ljava/lang/Float;->isNaN(F)Z

    .line 139
    .line 140
    .line 141
    move-result p0

    .line 142
    if-eqz p0, :cond_a

    .line 143
    .line 144
    iget p0, v0, Lbif;->a:F

    .line 145
    .line 146
    invoke-static {p0}, Ljava/lang/Float;->isNaN(F)Z

    .line 147
    .line 148
    .line 149
    move-result p0

    .line 150
    if-nez p0, :cond_12

    .line 151
    .line 152
    iget-object p0, v0, Lbif;->e:Lbig;

    .line 153
    .line 154
    iget v0, v0, Lbif;->a:F

    .line 155
    .line 156
    invoke-virtual {p0, v0}, Lbig;->q(F)V

    .line 157
    .line 158
    .line 159
    goto :goto_5

    .line 160
    :cond_a
    iget-object p0, v0, Lbif;->e:Lbig;

    .line 161
    .line 162
    iget v3, v0, Lbif;->a:F

    .line 163
    .line 164
    iget v4, v0, Lbif;->b:F

    .line 165
    .line 166
    invoke-virtual {p0}, Lbig;->isAttachedToWindow()Z

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    if-nez v5, :cond_c

    .line 171
    .line 172
    iget-object v2, p0, Lbig;->I:Lbif;

    .line 173
    .line 174
    if-nez v2, :cond_b

    .line 175
    .line 176
    new-instance v2, Lbif;

    .line 177
    .line 178
    invoke-direct {v2, p0}, Lbif;-><init>(Lbig;)V

    .line 179
    .line 180
    .line 181
    iput-object v2, p0, Lbig;->I:Lbif;

    .line 182
    .line 183
    :cond_b
    iput v3, v2, Lbif;->a:F

    .line 184
    .line 185
    iput v4, v2, Lbif;->b:F

    .line 186
    .line 187
    goto :goto_4

    .line 188
    :cond_c
    invoke-virtual {p0, v3}, Lbig;->q(F)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {p0, v2}, Lbig;->z(I)V

    .line 192
    .line 193
    .line 194
    iput v4, p0, Lbig;->e:F

    .line 195
    .line 196
    const/4 v2, 0x0

    .line 197
    cmpl-float v4, v4, v2

    .line 198
    .line 199
    const/high16 v5, 0x3f800000    # 1.0f

    .line 200
    .line 201
    if-eqz v4, :cond_e

    .line 202
    .line 203
    if-lez v4, :cond_d

    .line 204
    .line 205
    move v2, v5

    .line 206
    :cond_d
    invoke-virtual {p0, v2}, Lbig;->i(F)V

    .line 207
    .line 208
    .line 209
    goto :goto_4

    .line 210
    :cond_e
    cmpl-float v4, v3, v2

    .line 211
    .line 212
    if-eqz v4, :cond_10

    .line 213
    .line 214
    cmpl-float v4, v3, v5

    .line 215
    .line 216
    if-eqz v4, :cond_10

    .line 217
    .line 218
    const/high16 v4, 0x3f000000    # 0.5f

    .line 219
    .line 220
    cmpl-float v3, v3, v4

    .line 221
    .line 222
    if-lez v3, :cond_f

    .line 223
    .line 224
    move v2, v5

    .line 225
    :cond_f
    invoke-virtual {p0, v2}, Lbig;->i(F)V

    .line 226
    .line 227
    .line 228
    :cond_10
    :goto_4
    const/high16 p0, 0x7fc00000    # Float.NaN

    .line 229
    .line 230
    iput p0, v0, Lbif;->a:F

    .line 231
    .line 232
    iput p0, v0, Lbif;->b:F

    .line 233
    .line 234
    iput v1, v0, Lbif;->c:I

    .line 235
    .line 236
    iput v1, v0, Lbif;->d:I

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_11
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 240
    .line 241
    if-eqz v0, :cond_12

    .line 242
    .line 243
    iget-object v0, v0, Lbil;->b:Lbik;

    .line 244
    .line 245
    if-eqz v0, :cond_12

    .line 246
    .line 247
    iget v0, v0, Lbik;->m:I

    .line 248
    .line 249
    const/4 v1, 0x4

    .line 250
    if-ne v0, v1, :cond_12

    .line 251
    .line 252
    invoke-virtual {p0}, Lbig;->v()V

    .line 253
    .line 254
    .line 255
    invoke-virtual {p0, v3}, Lbig;->z(I)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {p0, v2}, Lbig;->z(I)V

    .line 259
    .line 260
    .line 261
    :cond_12
    :goto_5
    return-void
.end method

.method public final onInterceptTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-object v1, v0, Lbig;->b:Lbil;

    .line 4
    .line 5
    if-eqz v1, :cond_11

    .line 6
    .line 7
    iget-boolean v3, v0, Lbig;->k:Z

    .line 8
    .line 9
    if-eqz v3, :cond_11

    .line 10
    .line 11
    iget-object v4, v1, Lbil;->m:Lbip;

    .line 12
    .line 13
    iget-object v5, v4, Lbip;->a:Lbig;

    .line 14
    .line 15
    iget v6, v5, Lbig;->g:I

    .line 16
    .line 17
    const/4 v1, -0x1

    .line 18
    if-ne v6, v1, :cond_0

    .line 19
    .line 20
    const/16 v16, 0x0

    .line 21
    .line 22
    goto/16 :goto_8

    .line 23
    .line 24
    :cond_0
    iget-object v3, v4, Lbip;->c:Ljava/util/HashSet;

    .line 25
    .line 26
    if-nez v3, :cond_3

    .line 27
    .line 28
    new-instance v3, Ljava/util/HashSet;

    .line 29
    .line 30
    invoke-direct {v3}, Ljava/util/HashSet;-><init>()V

    .line 31
    .line 32
    .line 33
    iput-object v3, v4, Lbip;->c:Ljava/util/HashSet;

    .line 34
    .line 35
    iget-object v3, v4, Lbip;->b:Ljava/util/ArrayList;

    .line 36
    .line 37
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 38
    .line 39
    .line 40
    move-result v7

    .line 41
    const/4 v8, 0x0

    .line 42
    :goto_0
    if-ge v8, v7, :cond_3

    .line 43
    .line 44
    invoke-interface {v3, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v9

    .line 48
    check-cast v9, Lbio;

    .line 49
    .line 50
    invoke-virtual {v5}, Lbig;->getChildCount()I

    .line 51
    .line 52
    .line 53
    move-result v10

    .line 54
    const/4 v11, 0x0

    .line 55
    :goto_1
    add-int/lit8 v12, v8, 0x1

    .line 56
    .line 57
    if-ge v11, v10, :cond_2

    .line 58
    .line 59
    invoke-virtual {v5, v11}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 60
    .line 61
    .line 62
    move-result-object v12

    .line 63
    invoke-virtual {v9, v12}, Lbio;->c(Landroid/view/View;)Z

    .line 64
    .line 65
    .line 66
    move-result v13

    .line 67
    if-eqz v13, :cond_1

    .line 68
    .line 69
    invoke-virtual {v12}, Landroid/view/View;->getId()I

    .line 70
    .line 71
    .line 72
    iget-object v13, v4, Lbip;->c:Ljava/util/HashSet;

    .line 73
    .line 74
    invoke-virtual {v13, v12}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 75
    .line 76
    .line 77
    :cond_1
    add-int/lit8 v11, v11, 0x1

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :cond_2
    move v8, v12

    .line 81
    goto :goto_0

    .line 82
    :cond_3
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getX()F

    .line 83
    .line 84
    .line 85
    move-result v9

    .line 86
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getY()F

    .line 87
    .line 88
    .line 89
    move-result v10

    .line 90
    new-instance v11, Landroid/graphics/Rect;

    .line 91
    .line 92
    invoke-direct {v11}, Landroid/graphics/Rect;-><init>()V

    .line 93
    .line 94
    .line 95
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getAction()I

    .line 96
    .line 97
    .line 98
    move-result v12

    .line 99
    iget-object v3, v4, Lbip;->e:Ljava/util/ArrayList;

    .line 100
    .line 101
    const/4 v13, 0x2

    .line 102
    const/4 v14, 0x1

    .line 103
    if-eqz v3, :cond_6

    .line 104
    .line 105
    invoke-virtual {v3}, Ljava/util/ArrayList;->isEmpty()Z

    .line 106
    .line 107
    .line 108
    move-result v3

    .line 109
    if-nez v3, :cond_6

    .line 110
    .line 111
    iget-object v3, v4, Lbip;->e:Ljava/util/ArrayList;

    .line 112
    .line 113
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 114
    .line 115
    .line 116
    move-result v7

    .line 117
    const/4 v8, 0x0

    .line 118
    :goto_2
    if-ge v8, v7, :cond_6

    .line 119
    .line 120
    invoke-interface {v3, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object v15

    .line 124
    check-cast v15, Lbin;

    .line 125
    .line 126
    if-eq v12, v14, :cond_4

    .line 127
    .line 128
    if-ne v12, v13, :cond_5

    .line 129
    .line 130
    float-to-int v2, v10

    .line 131
    float-to-int v1, v9

    .line 132
    iget-object v13, v15, Lbin;->a:Lbhy;

    .line 133
    .line 134
    iget-object v13, v13, Lbhy;->b:Landroid/view/View;

    .line 135
    .line 136
    iget-object v14, v15, Lbin;->i:Landroid/graphics/Rect;

    .line 137
    .line 138
    invoke-virtual {v13, v14}, Landroid/view/View;->getHitRect(Landroid/graphics/Rect;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {v14, v1, v2}, Landroid/graphics/Rect;->contains(II)Z

    .line 142
    .line 143
    .line 144
    move-result v1

    .line 145
    if-nez v1, :cond_5

    .line 146
    .line 147
    iget-boolean v1, v15, Lbin;->e:Z

    .line 148
    .line 149
    if-nez v1, :cond_5

    .line 150
    .line 151
    invoke-virtual {v15}, Lbin;->b()V

    .line 152
    .line 153
    .line 154
    goto :goto_3

    .line 155
    :cond_4
    iget-boolean v1, v15, Lbin;->e:Z

    .line 156
    .line 157
    if-nez v1, :cond_5

    .line 158
    .line 159
    invoke-virtual {v15}, Lbin;->b()V

    .line 160
    .line 161
    .line 162
    :cond_5
    :goto_3
    add-int/lit8 v8, v8, 0x1

    .line 163
    .line 164
    const/4 v13, 0x2

    .line 165
    const/4 v14, 0x1

    .line 166
    goto :goto_2

    .line 167
    :cond_6
    const/16 v16, 0x0

    .line 168
    .line 169
    if-eqz v12, :cond_7

    .line 170
    .line 171
    const/4 v1, 0x1

    .line 172
    if-ne v12, v1, :cond_d

    .line 173
    .line 174
    :cond_7
    invoke-virtual {v5, v6}, Lbig;->c(I)Lbjd;

    .line 175
    .line 176
    .line 177
    move-result-object v7

    .line 178
    iget-object v1, v4, Lbip;->b:Ljava/util/ArrayList;

    .line 179
    .line 180
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 181
    .line 182
    .line 183
    move-result v2

    .line 184
    move/from16 v13, v16

    .line 185
    .line 186
    :goto_4
    if-ge v13, v2, :cond_d

    .line 187
    .line 188
    invoke-interface {v1, v13}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v3

    .line 192
    check-cast v3, Lbio;

    .line 193
    .line 194
    iget v8, v3, Lbio;->b:I

    .line 195
    .line 196
    const/4 v14, 0x1

    .line 197
    if-ne v8, v14, :cond_8

    .line 198
    .line 199
    if-nez v12, :cond_c

    .line 200
    .line 201
    goto :goto_5

    .line 202
    :cond_8
    const/4 v15, 0x2

    .line 203
    if-ne v8, v15, :cond_9

    .line 204
    .line 205
    if-ne v12, v14, :cond_c

    .line 206
    .line 207
    goto :goto_5

    .line 208
    :cond_9
    const/4 v14, 0x3

    .line 209
    if-ne v8, v14, :cond_c

    .line 210
    .line 211
    if-nez v12, :cond_c

    .line 212
    .line 213
    :goto_5
    iget-object v8, v4, Lbip;->c:Ljava/util/HashSet;

    .line 214
    .line 215
    invoke-virtual {v8}, Ljava/util/HashSet;->iterator()Ljava/util/Iterator;

    .line 216
    .line 217
    .line 218
    move-result-object v14

    .line 219
    :goto_6
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 220
    .line 221
    .line 222
    move-result v8

    .line 223
    if-eqz v8, :cond_c

    .line 224
    .line 225
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v8

    .line 229
    check-cast v8, Landroid/view/View;

    .line 230
    .line 231
    invoke-virtual {v3, v8}, Lbio;->c(Landroid/view/View;)Z

    .line 232
    .line 233
    .line 234
    move-result v17

    .line 235
    if-eqz v17, :cond_a

    .line 236
    .line 237
    float-to-int v15, v10

    .line 238
    move-object/from16 v18, v1

    .line 239
    .line 240
    float-to-int v1, v9

    .line 241
    invoke-virtual {v8, v11}, Landroid/view/View;->getHitRect(Landroid/graphics/Rect;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v11, v1, v15}, Landroid/graphics/Rect;->contains(II)Z

    .line 245
    .line 246
    .line 247
    move-result v1

    .line 248
    if-eqz v1, :cond_b

    .line 249
    .line 250
    move-object v15, v8

    .line 251
    const/4 v1, 0x1

    .line 252
    new-array v8, v1, [Landroid/view/View;

    .line 253
    .line 254
    aput-object v15, v8, v16

    .line 255
    .line 256
    invoke-virtual/range {v3 .. v8}, Lbio;->a(Lbip;Lbig;ILbjd;[Landroid/view/View;)V

    .line 257
    .line 258
    .line 259
    goto :goto_7

    .line 260
    :cond_a
    move-object/from16 v18, v1

    .line 261
    .line 262
    :cond_b
    :goto_7
    move-object/from16 v1, v18

    .line 263
    .line 264
    goto :goto_6

    .line 265
    :cond_c
    move-object/from16 v18, v1

    .line 266
    .line 267
    add-int/lit8 v13, v13, 0x1

    .line 268
    .line 269
    move-object/from16 v1, v18

    .line 270
    .line 271
    goto :goto_4

    .line 272
    :cond_d
    :goto_8
    iget-object v1, v0, Lbig;->b:Lbil;

    .line 273
    .line 274
    iget-object v1, v1, Lbil;->b:Lbik;

    .line 275
    .line 276
    if-eqz v1, :cond_12

    .line 277
    .line 278
    invoke-virtual {v1}, Lbik;->a()Z

    .line 279
    .line 280
    .line 281
    move-result v2

    .line 282
    if-eqz v2, :cond_12

    .line 283
    .line 284
    iget-object v1, v1, Lbik;->k:Lbim;

    .line 285
    .line 286
    if-eqz v1, :cond_12

    .line 287
    .line 288
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getAction()I

    .line 289
    .line 290
    .line 291
    move-result v2

    .line 292
    if-nez v2, :cond_e

    .line 293
    .line 294
    new-instance v2, Landroid/graphics/RectF;

    .line 295
    .line 296
    invoke-direct {v2}, Landroid/graphics/RectF;-><init>()V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v1, v0, v2}, Lbim;->b(Landroid/view/ViewGroup;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 300
    .line 301
    .line 302
    move-result-object v2

    .line 303
    if-eqz v2, :cond_e

    .line 304
    .line 305
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getX()F

    .line 306
    .line 307
    .line 308
    move-result v3

    .line 309
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getY()F

    .line 310
    .line 311
    .line 312
    move-result v4

    .line 313
    invoke-virtual {v2, v3, v4}, Landroid/graphics/RectF;->contains(FF)Z

    .line 314
    .line 315
    .line 316
    move-result v2

    .line 317
    if-eqz v2, :cond_12

    .line 318
    .line 319
    :cond_e
    iget v1, v1, Lbim;->c:I

    .line 320
    .line 321
    const/4 v2, -0x1

    .line 322
    if-eq v1, v2, :cond_12

    .line 323
    .line 324
    iget-object v2, v0, Lbig;->aq:Landroid/view/View;

    .line 325
    .line 326
    if-eqz v2, :cond_f

    .line 327
    .line 328
    invoke-virtual {v2}, Landroid/view/View;->getId()I

    .line 329
    .line 330
    .line 331
    move-result v2

    .line 332
    if-eq v2, v1, :cond_10

    .line 333
    .line 334
    :cond_f
    invoke-virtual {v0, v1}, Lbig;->findViewById(I)Landroid/view/View;

    .line 335
    .line 336
    .line 337
    move-result-object v1

    .line 338
    iput-object v1, v0, Lbig;->aq:Landroid/view/View;

    .line 339
    .line 340
    :cond_10
    iget-object v1, v0, Lbig;->aq:Landroid/view/View;

    .line 341
    .line 342
    if-eqz v1, :cond_12

    .line 343
    .line 344
    iget-object v2, v0, Lbig;->ap:Landroid/graphics/RectF;

    .line 345
    .line 346
    invoke-virtual {v1}, Landroid/view/View;->getLeft()I

    .line 347
    .line 348
    .line 349
    move-result v1

    .line 350
    int-to-float v1, v1

    .line 351
    iget-object v3, v0, Lbig;->aq:Landroid/view/View;

    .line 352
    .line 353
    invoke-virtual {v3}, Landroid/view/View;->getTop()I

    .line 354
    .line 355
    .line 356
    move-result v3

    .line 357
    int-to-float v3, v3

    .line 358
    iget-object v4, v0, Lbig;->aq:Landroid/view/View;

    .line 359
    .line 360
    invoke-virtual {v4}, Landroid/view/View;->getRight()I

    .line 361
    .line 362
    .line 363
    move-result v4

    .line 364
    int-to-float v4, v4

    .line 365
    iget-object v5, v0, Lbig;->aq:Landroid/view/View;

    .line 366
    .line 367
    invoke-virtual {v5}, Landroid/view/View;->getBottom()I

    .line 368
    .line 369
    .line 370
    move-result v5

    .line 371
    int-to-float v5, v5

    .line 372
    invoke-virtual {v2, v1, v3, v4, v5}, Landroid/graphics/RectF;->set(FFFF)V

    .line 373
    .line 374
    .line 375
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getX()F

    .line 376
    .line 377
    .line 378
    move-result v1

    .line 379
    invoke-virtual/range {p1 .. p1}, Landroid/view/MotionEvent;->getY()F

    .line 380
    .line 381
    .line 382
    move-result v3

    .line 383
    invoke-virtual {v2, v1, v3}, Landroid/graphics/RectF;->contains(FF)Z

    .line 384
    .line 385
    .line 386
    move-result v1

    .line 387
    if-eqz v1, :cond_12

    .line 388
    .line 389
    iget-object v1, v0, Lbig;->aq:Landroid/view/View;

    .line 390
    .line 391
    invoke-virtual {v1}, Landroid/view/View;->getLeft()I

    .line 392
    .line 393
    .line 394
    move-result v1

    .line 395
    int-to-float v1, v1

    .line 396
    iget-object v2, v0, Lbig;->aq:Landroid/view/View;

    .line 397
    .line 398
    invoke-virtual {v2}, Landroid/view/View;->getTop()I

    .line 399
    .line 400
    .line 401
    move-result v2

    .line 402
    int-to-float v2, v2

    .line 403
    iget-object v3, v0, Lbig;->aq:Landroid/view/View;

    .line 404
    .line 405
    move-object/from16 v4, p1

    .line 406
    .line 407
    invoke-direct {v0, v1, v2, v3, v4}, Lbig;->N(FFLandroid/view/View;Landroid/view/MotionEvent;)Z

    .line 408
    .line 409
    .line 410
    move-result v1

    .line 411
    if-nez v1, :cond_12

    .line 412
    .line 413
    invoke-virtual/range {p0 .. p1}, Lbig;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 414
    .line 415
    .line 416
    move-result v2

    .line 417
    goto :goto_9

    .line 418
    :cond_11
    const/16 v16, 0x0

    .line 419
    .line 420
    :cond_12
    move/from16 v2, v16

    .line 421
    .line 422
    :goto_9
    return v2
.end method

.method protected final onLayout(ZIIII)V
    .locals 3

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lbig;->an:Z

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    :try_start_0
    iget-object v2, p0, Lbig;->b:Lbil;

    .line 6
    .line 7
    if-nez v2, :cond_0

    .line 8
    .line 9
    invoke-super/range {p0 .. p5}, Landroidx/constraintlayout/widget/ConstraintLayout;->onLayout(ZIIII)V

    .line 10
    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_0
    sub-int/2addr p4, p2

    .line 14
    sub-int/2addr p5, p3

    .line 15
    iget p1, p0, Lbig;->s:I

    .line 16
    .line 17
    if-ne p1, p4, :cond_1

    .line 18
    .line 19
    iget p1, p0, Lbig;->t:I

    .line 20
    .line 21
    if-eq p1, p5, :cond_2

    .line 22
    .line 23
    :cond_1
    invoke-virtual {p0}, Lbig;->p()V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0, v0}, Lbig;->k(Z)V

    .line 27
    .line 28
    .line 29
    :cond_2
    iput p4, p0, Lbig;->s:I

    .line 30
    .line 31
    iput p5, p0, Lbig;->t:I
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    :goto_0
    iput-boolean v1, p0, Lbig;->an:Z

    .line 34
    .line 35
    return-void

    .line 36
    :catchall_0
    move-exception v0

    .line 37
    move-object p1, v0

    .line 38
    iput-boolean v1, p0, Lbig;->an:Z

    .line 39
    .line 40
    throw p1
.end method

.method protected onMeasure(II)V
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p2

    .line 6
    .line 7
    iget-object v3, v0, Lbig;->b:Lbil;

    .line 8
    .line 9
    if-nez v3, :cond_0

    .line 10
    .line 11
    invoke-super/range {p0 .. p2}, Landroidx/constraintlayout/widget/ConstraintLayout;->onMeasure(II)V

    .line 12
    .line 13
    .line 14
    return-void

    .line 15
    :cond_0
    iget v3, v0, Lbig;->i:I

    .line 16
    .line 17
    const/4 v4, 0x0

    .line 18
    const/4 v5, 0x1

    .line 19
    if-ne v3, v1, :cond_1

    .line 20
    .line 21
    iget v3, v0, Lbig;->j:I

    .line 22
    .line 23
    if-ne v3, v2, :cond_1

    .line 24
    .line 25
    move v3, v4

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    move v3, v5

    .line 28
    :goto_0
    iget-boolean v6, v0, Lbig;->ao:Z

    .line 29
    .line 30
    if-eqz v6, :cond_2

    .line 31
    .line 32
    iput-boolean v4, v0, Lbig;->ao:Z

    .line 33
    .line 34
    invoke-virtual {v0}, Lbig;->n()V

    .line 35
    .line 36
    .line 37
    invoke-direct {v0}, Lbig;->M()V

    .line 38
    .line 39
    .line 40
    move v3, v5

    .line 41
    :cond_2
    iget-boolean v6, v0, Lbig;->R:Z

    .line 42
    .line 43
    or-int/2addr v6, v3

    .line 44
    iput v1, v0, Lbig;->i:I

    .line 45
    .line 46
    iput v2, v0, Lbig;->j:I

    .line 47
    .line 48
    iget-object v3, v0, Lbig;->b:Lbil;

    .line 49
    .line 50
    invoke-virtual {v3}, Lbil;->f()I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    iget-object v7, v0, Lbig;->b:Lbil;

    .line 55
    .line 56
    invoke-virtual {v7}, Lbil;->e()I

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    if-nez v6, :cond_3

    .line 61
    .line 62
    iget-object v8, v0, Lbig;->L:Lbid;

    .line 63
    .line 64
    iget v9, v8, Lbid;->e:I

    .line 65
    .line 66
    if-ne v3, v9, :cond_3

    .line 67
    .line 68
    iget v8, v8, Lbid;->f:I

    .line 69
    .line 70
    if-eq v7, v8, :cond_5

    .line 71
    .line 72
    :cond_3
    iget v8, v0, Lbig;->f:I

    .line 73
    .line 74
    const/4 v9, -0x1

    .line 75
    if-eq v8, v9, :cond_4

    .line 76
    .line 77
    invoke-super/range {p0 .. p2}, Landroidx/constraintlayout/widget/ConstraintLayout;->onMeasure(II)V

    .line 78
    .line 79
    .line 80
    iget-object v1, v0, Lbig;->L:Lbid;

    .line 81
    .line 82
    iget-object v2, v0, Lbig;->b:Lbil;

    .line 83
    .line 84
    invoke-virtual {v2, v3}, Lbil;->m(I)Lbjd;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    iget-object v6, v0, Lbig;->b:Lbil;

    .line 89
    .line 90
    invoke-virtual {v6, v7}, Lbil;->m(I)Lbjd;

    .line 91
    .line 92
    .line 93
    move-result-object v6

    .line 94
    invoke-virtual {v1, v2, v6}, Lbid;->f(Lbjd;Lbjd;)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v1}, Lbid;->b()V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v1, v3, v7}, Lbid;->c(II)V

    .line 101
    .line 102
    .line 103
    move v1, v4

    .line 104
    goto :goto_1

    .line 105
    :cond_4
    if-eqz v6, :cond_5

    .line 106
    .line 107
    invoke-super/range {p0 .. p2}, Landroidx/constraintlayout/widget/ConstraintLayout;->onMeasure(II)V

    .line 108
    .line 109
    .line 110
    :cond_5
    move v1, v5

    .line 111
    :goto_1
    iget-boolean v2, v0, Lbig;->A:Z

    .line 112
    .line 113
    if-nez v2, :cond_6

    .line 114
    .line 115
    if-eqz v1, :cond_b

    .line 116
    .line 117
    :cond_6
    invoke-virtual {v0}, Lbig;->getPaddingTop()I

    .line 118
    .line 119
    .line 120
    move-result v1

    .line 121
    invoke-virtual {v0}, Lbig;->getPaddingBottom()I

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    add-int/2addr v1, v2

    .line 126
    invoke-virtual {v0}, Lbig;->getPaddingLeft()I

    .line 127
    .line 128
    .line 129
    move-result v2

    .line 130
    invoke-virtual {v0}, Lbig;->getPaddingRight()I

    .line 131
    .line 132
    .line 133
    move-result v3

    .line 134
    add-int/2addr v2, v3

    .line 135
    iget-object v3, v0, Lbig;->Q:Lbew;

    .line 136
    .line 137
    invoke-virtual {v3}, Lbev;->k()I

    .line 138
    .line 139
    .line 140
    move-result v6

    .line 141
    add-int/2addr v6, v2

    .line 142
    invoke-virtual {v3}, Lbev;->i()I

    .line 143
    .line 144
    .line 145
    move-result v2

    .line 146
    add-int/2addr v2, v1

    .line 147
    iget v1, v0, Lbig;->F:I

    .line 148
    .line 149
    const/high16 v3, -0x80000000

    .line 150
    .line 151
    if-eq v1, v3, :cond_7

    .line 152
    .line 153
    if-nez v1, :cond_8

    .line 154
    .line 155
    :cond_7
    iget v1, v0, Lbig;->B:I

    .line 156
    .line 157
    int-to-float v6, v1

    .line 158
    iget v7, v0, Lbig;->H:F

    .line 159
    .line 160
    iget v8, v0, Lbig;->D:I

    .line 161
    .line 162
    sub-int/2addr v8, v1

    .line 163
    int-to-float v1, v8

    .line 164
    mul-float/2addr v7, v1

    .line 165
    invoke-virtual {v0}, Landroidx/constraintlayout/widget/ConstraintLayout;->requestLayout()V

    .line 166
    .line 167
    .line 168
    add-float/2addr v6, v7

    .line 169
    float-to-int v6, v6

    .line 170
    :cond_8
    iget v1, v0, Lbig;->G:I

    .line 171
    .line 172
    if-eq v1, v3, :cond_9

    .line 173
    .line 174
    if-nez v1, :cond_a

    .line 175
    .line 176
    :cond_9
    iget v1, v0, Lbig;->C:I

    .line 177
    .line 178
    int-to-float v2, v1

    .line 179
    iget v3, v0, Lbig;->H:F

    .line 180
    .line 181
    iget v7, v0, Lbig;->E:I

    .line 182
    .line 183
    sub-int/2addr v7, v1

    .line 184
    int-to-float v1, v7

    .line 185
    mul-float/2addr v3, v1

    .line 186
    invoke-virtual {v0}, Landroidx/constraintlayout/widget/ConstraintLayout;->requestLayout()V

    .line 187
    .line 188
    .line 189
    add-float/2addr v2, v3

    .line 190
    float-to-int v2, v2

    .line 191
    :cond_a
    invoke-virtual {v0, v6, v2}, Lbig;->setMeasuredDimension(II)V

    .line 192
    .line 193
    .line 194
    :cond_b
    iget v1, v0, Lbig;->p:F

    .line 195
    .line 196
    iget v2, v0, Lbig;->o:F

    .line 197
    .line 198
    sub-float/2addr v1, v2

    .line 199
    invoke-static {v1}, Ljava/lang/Math;->signum(F)F

    .line 200
    .line 201
    .line 202
    move-result v1

    .line 203
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 204
    .line 205
    .line 206
    move-result-wide v2

    .line 207
    iget-object v6, v0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 208
    .line 209
    instance-of v7, v6, Lbfs;

    .line 210
    .line 211
    const v8, 0x3089705f    # 1.0E-9f

    .line 212
    .line 213
    .line 214
    const/4 v9, 0x0

    .line 215
    if-nez v7, :cond_c

    .line 216
    .line 217
    iget-wide v10, v0, Lbig;->ab:J

    .line 218
    .line 219
    sub-long v10, v2, v10

    .line 220
    .line 221
    long-to-float v7, v10

    .line 222
    mul-float/2addr v7, v1

    .line 223
    mul-float/2addr v7, v8

    .line 224
    iget v10, v0, Lbig;->m:F

    .line 225
    .line 226
    div-float/2addr v7, v10

    .line 227
    goto :goto_2

    .line 228
    :cond_c
    move v7, v9

    .line 229
    :goto_2
    iget v10, v0, Lbig;->o:F

    .line 230
    .line 231
    add-float/2addr v10, v7

    .line 232
    iget-boolean v7, v0, Lbig;->ac:Z

    .line 233
    .line 234
    if-eqz v7, :cond_d

    .line 235
    .line 236
    iget v10, v0, Lbig;->p:F

    .line 237
    .line 238
    :cond_d
    cmpl-float v7, v1, v9

    .line 239
    .line 240
    if-lez v7, :cond_e

    .line 241
    .line 242
    iget v11, v0, Lbig;->p:F

    .line 243
    .line 244
    cmpl-float v12, v10, v11

    .line 245
    .line 246
    if-gez v12, :cond_f

    .line 247
    .line 248
    :cond_e
    cmpg-float v11, v1, v9

    .line 249
    .line 250
    if-gtz v11, :cond_10

    .line 251
    .line 252
    iget v11, v0, Lbig;->p:F

    .line 253
    .line 254
    cmpg-float v12, v10, v11

    .line 255
    .line 256
    if-gtz v12, :cond_10

    .line 257
    .line 258
    :cond_f
    move v10, v11

    .line 259
    goto :goto_3

    .line 260
    :cond_10
    move v5, v4

    .line 261
    :goto_3
    if-eqz v6, :cond_12

    .line 262
    .line 263
    if-nez v5, :cond_12

    .line 264
    .line 265
    iget-boolean v5, v0, Lbig;->ae:Z

    .line 266
    .line 267
    if-eqz v5, :cond_11

    .line 268
    .line 269
    iget-wide v10, v0, Lbig;->aa:J

    .line 270
    .line 271
    sub-long/2addr v2, v10

    .line 272
    long-to-float v2, v2

    .line 273
    mul-float/2addr v2, v8

    .line 274
    invoke-interface {v6, v2}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 275
    .line 276
    .line 277
    move-result v10

    .line 278
    goto :goto_4

    .line 279
    :cond_11
    invoke-interface {v6, v10}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 280
    .line 281
    .line 282
    move-result v10

    .line 283
    :cond_12
    :goto_4
    if-lez v7, :cond_13

    .line 284
    .line 285
    iget v2, v0, Lbig;->p:F

    .line 286
    .line 287
    cmpl-float v3, v10, v2

    .line 288
    .line 289
    if-ltz v3, :cond_13

    .line 290
    .line 291
    move v10, v2

    .line 292
    goto :goto_5

    .line 293
    :cond_13
    cmpg-float v1, v1, v9

    .line 294
    .line 295
    if-gtz v1, :cond_14

    .line 296
    .line 297
    iget v1, v0, Lbig;->p:F

    .line 298
    .line 299
    cmpg-float v2, v10, v1

    .line 300
    .line 301
    if-gtz v2, :cond_14

    .line 302
    .line 303
    move v10, v1

    .line 304
    :cond_14
    :goto_5
    iput v10, v0, Lbig;->H:F

    .line 305
    .line 306
    invoke-virtual {v0}, Lbig;->getChildCount()I

    .line 307
    .line 308
    .line 309
    move-result v1

    .line 310
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 311
    .line 312
    .line 313
    move-result-wide v14

    .line 314
    iget-object v2, v0, Lbig;->d:Landroid/view/animation/Interpolator;

    .line 315
    .line 316
    if-eqz v2, :cond_15

    .line 317
    .line 318
    invoke-interface {v2, v10}, Landroid/view/animation/Interpolator;->getInterpolation(F)F

    .line 319
    .line 320
    .line 321
    move-result v10

    .line 322
    :cond_15
    move v13, v10

    .line 323
    :goto_6
    if-ge v4, v1, :cond_17

    .line 324
    .line 325
    invoke-virtual {v0, v4}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 326
    .line 327
    .line 328
    move-result-object v12

    .line 329
    iget-object v2, v0, Lbig;->l:Ljava/util/HashMap;

    .line 330
    .line 331
    invoke-virtual {v2, v12}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v2

    .line 335
    move-object v11, v2

    .line 336
    check-cast v11, Lbhy;

    .line 337
    .line 338
    if-eqz v11, :cond_16

    .line 339
    .line 340
    iget-object v2, v0, Lbig;->as:Lcdy;

    .line 341
    .line 342
    move-object/from16 v16, v2

    .line 343
    .line 344
    invoke-virtual/range {v11 .. v16}, Lbhy;->j(Landroid/view/View;FJLcdy;)Z

    .line 345
    .line 346
    .line 347
    :cond_16
    add-int/lit8 v4, v4, 0x1

    .line 348
    .line 349
    goto :goto_6

    .line 350
    :cond_17
    iget-boolean v1, v0, Lbig;->A:Z

    .line 351
    .line 352
    if-eqz v1, :cond_18

    .line 353
    .line 354
    invoke-virtual {v0}, Landroidx/constraintlayout/widget/ConstraintLayout;->requestLayout()V

    .line 355
    .line 356
    .line 357
    :cond_18
    return-void
.end method

.method public final onNestedFling(Landroid/view/View;FFZ)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final onNestedPreFling(Landroid/view/View;FF)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final onRtlPropertiesChanged(I)V
    .locals 0

    .line 1
    iget-object p1, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Landroidx/constraintlayout/widget/ConstraintLayout;->I()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    iput-boolean p0, p1, Lbil;->l:Z

    .line 10
    .line 11
    iget-object p1, p1, Lbil;->b:Lbik;

    .line 12
    .line 13
    if-eqz p1, :cond_0

    .line 14
    .line 15
    iget-object p1, p1, Lbik;->k:Lbim;

    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-virtual {p1, p0}, Lbim;->c(Z)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final onTouchEvent(Landroid/view/MotionEvent;)Z
    .locals 38

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lbig;->b:Lbil;

    .line 6
    .line 7
    if-eqz v2, :cond_50

    .line 8
    .line 9
    iget-boolean v3, v0, Lbig;->k:Z

    .line 10
    .line 11
    if-eqz v3, :cond_50

    .line 12
    .line 13
    invoke-virtual {v2}, Lbil;->l()Z

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    if-eqz v2, :cond_50

    .line 18
    .line 19
    iget-object v2, v0, Lbig;->b:Lbil;

    .line 20
    .line 21
    iget-object v3, v2, Lbil;->b:Lbik;

    .line 22
    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    invoke-virtual {v3}, Lbik;->a()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-nez v3, :cond_0

    .line 30
    .line 31
    invoke-super/range {p0 .. p1}, Landroidx/constraintlayout/widget/ConstraintLayout;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    return v0

    .line 36
    :cond_0
    iget v3, v0, Lbig;->g:I

    .line 37
    .line 38
    new-instance v4, Landroid/graphics/RectF;

    .line 39
    .line 40
    invoke-direct {v4}, Landroid/graphics/RectF;-><init>()V

    .line 41
    .line 42
    .line 43
    iget-object v5, v2, Lbil;->p:Lbie;

    .line 44
    .line 45
    if-nez v5, :cond_1

    .line 46
    .line 47
    iget-object v5, v2, Lbil;->a:Lbig;

    .line 48
    .line 49
    sget-object v5, Lbie;->a:Lbie;

    .line 50
    .line 51
    invoke-static {}, Landroid/view/VelocityTracker;->obtain()Landroid/view/VelocityTracker;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    iput-object v6, v5, Lbie;->b:Landroid/view/VelocityTracker;

    .line 56
    .line 57
    iput-object v5, v2, Lbil;->p:Lbie;

    .line 58
    .line 59
    :cond_1
    iget-object v5, v2, Lbil;->p:Lbie;

    .line 60
    .line 61
    invoke-virtual {v5, v1}, Lbie;->c(Landroid/view/MotionEvent;)V

    .line 62
    .line 63
    .line 64
    const/4 v5, 0x2

    .line 65
    const/4 v8, -0x1

    .line 66
    if-eq v3, v8, :cond_15

    .line 67
    .line 68
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getAction()I

    .line 69
    .line 70
    .line 71
    move-result v12

    .line 72
    if-eqz v12, :cond_12

    .line 73
    .line 74
    if-ne v12, v5, :cond_15

    .line 75
    .line 76
    iget-boolean v12, v2, Lbil;->j:Z

    .line 77
    .line 78
    if-nez v12, :cond_15

    .line 79
    .line 80
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 81
    .line 82
    .line 83
    move-result v12

    .line 84
    iget v13, v2, Lbil;->o:F

    .line 85
    .line 86
    sub-float/2addr v12, v13

    .line 87
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 88
    .line 89
    .line 90
    move-result v13

    .line 91
    iget v14, v2, Lbil;->n:F

    .line 92
    .line 93
    sub-float/2addr v13, v14

    .line 94
    float-to-double v14, v13

    .line 95
    const-wide/16 v16, 0x0

    .line 96
    .line 97
    cmpl-double v14, v14, v16

    .line 98
    .line 99
    if-nez v14, :cond_2

    .line 100
    .line 101
    float-to-double v14, v12

    .line 102
    cmpl-double v14, v14, v16

    .line 103
    .line 104
    if-eqz v14, :cond_16

    .line 105
    .line 106
    :cond_2
    iget-object v14, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 107
    .line 108
    if-eqz v14, :cond_16

    .line 109
    .line 110
    if-eq v3, v8, :cond_f

    .line 111
    .line 112
    iget-object v15, v2, Lbil;->q:Laejl;

    .line 113
    .line 114
    if-eqz v15, :cond_3

    .line 115
    .line 116
    invoke-virtual {v15, v3}, Laejl;->n(I)I

    .line 117
    .line 118
    .line 119
    move-result v15

    .line 120
    if-ne v15, v8, :cond_4

    .line 121
    .line 122
    :cond_3
    move v15, v3

    .line 123
    :cond_4
    new-instance v7, Ljava/util/ArrayList;

    .line 124
    .line 125
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 126
    .line 127
    .line 128
    iget-object v9, v2, Lbil;->c:Ljava/util/ArrayList;

    .line 129
    .line 130
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 131
    .line 132
    .line 133
    move-result v8

    .line 134
    const/4 v5, 0x0

    .line 135
    :goto_0
    if-ge v5, v8, :cond_7

    .line 136
    .line 137
    invoke-interface {v9, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object v19

    .line 141
    move-object/from16 v11, v19

    .line 142
    .line 143
    check-cast v11, Lbik;

    .line 144
    .line 145
    iget v6, v11, Lbik;->c:I

    .line 146
    .line 147
    if-eq v6, v15, :cond_5

    .line 148
    .line 149
    iget v6, v11, Lbik;->b:I

    .line 150
    .line 151
    if-ne v6, v15, :cond_6

    .line 152
    .line 153
    :cond_5
    invoke-virtual {v7, v11}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    :cond_6
    add-int/lit8 v5, v5, 0x1

    .line 157
    .line 158
    goto :goto_0

    .line 159
    :cond_7
    new-instance v5, Landroid/graphics/RectF;

    .line 160
    .line 161
    invoke-direct {v5}, Landroid/graphics/RectF;-><init>()V

    .line 162
    .line 163
    .line 164
    invoke-interface {v7}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 165
    .line 166
    .line 167
    move-result-object v6

    .line 168
    const/4 v7, 0x0

    .line 169
    const/4 v8, 0x0

    .line 170
    :goto_1
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 171
    .line 172
    .line 173
    move-result v9

    .line 174
    if-eqz v9, :cond_10

    .line 175
    .line 176
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v9

    .line 180
    check-cast v9, Lbik;

    .line 181
    .line 182
    iget-boolean v11, v9, Lbik;->n:Z

    .line 183
    .line 184
    if-nez v11, :cond_d

    .line 185
    .line 186
    iget-object v11, v9, Lbik;->k:Lbim;

    .line 187
    .line 188
    if-eqz v11, :cond_d

    .line 189
    .line 190
    iget-boolean v15, v2, Lbil;->l:Z

    .line 191
    .line 192
    invoke-virtual {v11, v15}, Lbim;->c(Z)V

    .line 193
    .line 194
    .line 195
    iget-object v11, v9, Lbik;->k:Lbim;

    .line 196
    .line 197
    iget-object v15, v2, Lbil;->a:Lbig;

    .line 198
    .line 199
    invoke-virtual {v11, v15, v5}, Lbim;->b(Landroid/view/ViewGroup;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 200
    .line 201
    .line 202
    move-result-object v11

    .line 203
    if-eqz v11, :cond_8

    .line 204
    .line 205
    invoke-virtual {v14}, Landroid/view/MotionEvent;->getX()F

    .line 206
    .line 207
    .line 208
    move-result v10

    .line 209
    move-object/from16 v22, v6

    .line 210
    .line 211
    invoke-virtual {v14}, Landroid/view/MotionEvent;->getY()F

    .line 212
    .line 213
    .line 214
    move-result v6

    .line 215
    invoke-virtual {v11, v10, v6}, Landroid/graphics/RectF;->contains(FF)Z

    .line 216
    .line 217
    .line 218
    move-result v6

    .line 219
    if-eqz v6, :cond_9

    .line 220
    .line 221
    goto :goto_2

    .line 222
    :cond_8
    move-object/from16 v22, v6

    .line 223
    .line 224
    :goto_2
    iget-object v6, v9, Lbik;->k:Lbim;

    .line 225
    .line 226
    invoke-virtual {v6, v15, v5}, Lbim;->a(Landroid/view/ViewGroup;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 227
    .line 228
    .line 229
    move-result-object v6

    .line 230
    if-eqz v6, :cond_a

    .line 231
    .line 232
    invoke-virtual {v14}, Landroid/view/MotionEvent;->getX()F

    .line 233
    .line 234
    .line 235
    move-result v10

    .line 236
    invoke-virtual {v14}, Landroid/view/MotionEvent;->getY()F

    .line 237
    .line 238
    .line 239
    move-result v11

    .line 240
    invoke-virtual {v6, v10, v11}, Landroid/graphics/RectF;->contains(FF)Z

    .line 241
    .line 242
    .line 243
    move-result v6

    .line 244
    if-nez v6, :cond_a

    .line 245
    .line 246
    :cond_9
    move-object/from16 v23, v5

    .line 247
    .line 248
    goto :goto_5

    .line 249
    :cond_a
    iget-object v6, v9, Lbik;->k:Lbim;

    .line 250
    .line 251
    iget v10, v6, Lbim;->j:F

    .line 252
    .line 253
    mul-float/2addr v10, v13

    .line 254
    iget v11, v6, Lbim;->k:F

    .line 255
    .line 256
    mul-float/2addr v11, v12

    .line 257
    iget-boolean v6, v6, Lbim;->i:Z

    .line 258
    .line 259
    if-eqz v6, :cond_b

    .line 260
    .line 261
    invoke-virtual {v14}, Landroid/view/MotionEvent;->getX()F

    .line 262
    .line 263
    .line 264
    move-result v6

    .line 265
    iget-object v10, v9, Lbik;->k:Lbim;

    .line 266
    .line 267
    iget v10, v10, Lbim;->f:F

    .line 268
    .line 269
    sub-float/2addr v6, v10

    .line 270
    invoke-virtual {v14}, Landroid/view/MotionEvent;->getY()F

    .line 271
    .line 272
    .line 273
    move-result v10

    .line 274
    iget-object v11, v9, Lbik;->k:Lbim;

    .line 275
    .line 276
    iget v11, v11, Lbim;->g:F

    .line 277
    .line 278
    sub-float/2addr v10, v11

    .line 279
    add-float v11, v13, v6

    .line 280
    .line 281
    add-float v15, v12, v10

    .line 282
    .line 283
    move-object/from16 v23, v5

    .line 284
    .line 285
    float-to-double v5, v6

    .line 286
    move/from16 v24, v7

    .line 287
    .line 288
    move-object/from16 v25, v8

    .line 289
    .line 290
    float-to-double v7, v10

    .line 291
    move/from16 v26, v12

    .line 292
    .line 293
    move/from16 v27, v13

    .line 294
    .line 295
    float-to-double v12, v15

    .line 296
    float-to-double v10, v11

    .line 297
    invoke-static {v12, v13, v10, v11}, Ljava/lang/Math;->atan2(DD)D

    .line 298
    .line 299
    .line 300
    move-result-wide v10

    .line 301
    invoke-static {v5, v6, v7, v8}, Ljava/lang/Math;->atan2(DD)D

    .line 302
    .line 303
    .line 304
    move-result-wide v5

    .line 305
    sub-double/2addr v10, v5

    .line 306
    double-to-float v5, v10

    .line 307
    const/high16 v6, 0x41200000    # 10.0f

    .line 308
    .line 309
    mul-float/2addr v5, v6

    .line 310
    goto :goto_3

    .line 311
    :cond_b
    move-object/from16 v23, v5

    .line 312
    .line 313
    move/from16 v24, v7

    .line 314
    .line 315
    move-object/from16 v25, v8

    .line 316
    .line 317
    move/from16 v26, v12

    .line 318
    .line 319
    move/from16 v27, v13

    .line 320
    .line 321
    add-float v5, v10, v11

    .line 322
    .line 323
    :goto_3
    iget v6, v9, Lbik;->b:I

    .line 324
    .line 325
    if-ne v6, v3, :cond_c

    .line 326
    .line 327
    neg-float v5, v5

    .line 328
    goto :goto_4

    .line 329
    :cond_c
    const v6, 0x3f8ccccd    # 1.1f

    .line 330
    .line 331
    .line 332
    mul-float/2addr v5, v6

    .line 333
    :goto_4
    cmpl-float v6, v5, v24

    .line 334
    .line 335
    if-lez v6, :cond_e

    .line 336
    .line 337
    move v7, v5

    .line 338
    move-object v8, v9

    .line 339
    goto :goto_6

    .line 340
    :cond_d
    move-object/from16 v23, v5

    .line 341
    .line 342
    move-object/from16 v22, v6

    .line 343
    .line 344
    :goto_5
    move/from16 v24, v7

    .line 345
    .line 346
    move-object/from16 v25, v8

    .line 347
    .line 348
    move/from16 v26, v12

    .line 349
    .line 350
    move/from16 v27, v13

    .line 351
    .line 352
    :cond_e
    move/from16 v7, v24

    .line 353
    .line 354
    move-object/from16 v8, v25

    .line 355
    .line 356
    :goto_6
    move-object/from16 v6, v22

    .line 357
    .line 358
    move-object/from16 v5, v23

    .line 359
    .line 360
    move/from16 v12, v26

    .line 361
    .line 362
    move/from16 v13, v27

    .line 363
    .line 364
    goto/16 :goto_1

    .line 365
    .line 366
    :cond_f
    iget-object v8, v2, Lbil;->b:Lbik;

    .line 367
    .line 368
    :cond_10
    if-eqz v8, :cond_15

    .line 369
    .line 370
    invoke-virtual {v0, v8}, Lbig;->r(Lbik;)V

    .line 371
    .line 372
    .line 373
    iget-object v3, v2, Lbil;->b:Lbik;

    .line 374
    .line 375
    iget-object v3, v3, Lbik;->k:Lbim;

    .line 376
    .line 377
    iget-object v5, v2, Lbil;->a:Lbig;

    .line 378
    .line 379
    invoke-virtual {v3, v5, v4}, Lbim;->b(Landroid/view/ViewGroup;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 380
    .line 381
    .line 382
    move-result-object v3

    .line 383
    if-eqz v3, :cond_11

    .line 384
    .line 385
    iget-object v4, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 386
    .line 387
    invoke-virtual {v4}, Landroid/view/MotionEvent;->getX()F

    .line 388
    .line 389
    .line 390
    move-result v4

    .line 391
    iget-object v5, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 392
    .line 393
    invoke-virtual {v5}, Landroid/view/MotionEvent;->getY()F

    .line 394
    .line 395
    .line 396
    move-result v5

    .line 397
    invoke-virtual {v3, v4, v5}, Landroid/graphics/RectF;->contains(FF)Z

    .line 398
    .line 399
    .line 400
    move-result v3

    .line 401
    if-nez v3, :cond_11

    .line 402
    .line 403
    const/4 v3, 0x1

    .line 404
    goto :goto_7

    .line 405
    :cond_11
    const/4 v3, 0x0

    .line 406
    :goto_7
    iput-boolean v3, v2, Lbil;->k:Z

    .line 407
    .line 408
    iget-object v3, v2, Lbil;->b:Lbik;

    .line 409
    .line 410
    iget-object v3, v3, Lbik;->k:Lbim;

    .line 411
    .line 412
    iget v4, v2, Lbil;->n:F

    .line 413
    .line 414
    iget v5, v2, Lbil;->o:F

    .line 415
    .line 416
    iput v4, v3, Lbim;->o:F

    .line 417
    .line 418
    iput v5, v3, Lbim;->p:F

    .line 419
    .line 420
    const/4 v5, 0x0

    .line 421
    iput-boolean v5, v3, Lbim;->l:Z

    .line 422
    .line 423
    goto :goto_9

    .line 424
    :cond_12
    const/4 v5, 0x0

    .line 425
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 426
    .line 427
    .line 428
    move-result v3

    .line 429
    iput v3, v2, Lbil;->n:F

    .line 430
    .line 431
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 432
    .line 433
    .line 434
    move-result v3

    .line 435
    iput v3, v2, Lbil;->o:F

    .line 436
    .line 437
    iput-object v1, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 438
    .line 439
    iput-boolean v5, v2, Lbil;->j:Z

    .line 440
    .line 441
    iget-object v1, v2, Lbil;->b:Lbik;

    .line 442
    .line 443
    iget-object v1, v1, Lbik;->k:Lbim;

    .line 444
    .line 445
    if-eqz v1, :cond_16

    .line 446
    .line 447
    iget-object v3, v2, Lbil;->a:Lbig;

    .line 448
    .line 449
    invoke-virtual {v1, v3, v4}, Lbim;->a(Landroid/view/ViewGroup;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 450
    .line 451
    .line 452
    move-result-object v1

    .line 453
    if-eqz v1, :cond_13

    .line 454
    .line 455
    iget-object v5, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 456
    .line 457
    invoke-virtual {v5}, Landroid/view/MotionEvent;->getX()F

    .line 458
    .line 459
    .line 460
    move-result v5

    .line 461
    iget-object v6, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 462
    .line 463
    invoke-virtual {v6}, Landroid/view/MotionEvent;->getY()F

    .line 464
    .line 465
    .line 466
    move-result v6

    .line 467
    invoke-virtual {v1, v5, v6}, Landroid/graphics/RectF;->contains(FF)Z

    .line 468
    .line 469
    .line 470
    move-result v1

    .line 471
    if-nez v1, :cond_13

    .line 472
    .line 473
    const/4 v1, 0x0

    .line 474
    iput-object v1, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 475
    .line 476
    const/4 v1, 0x1

    .line 477
    iput-boolean v1, v2, Lbil;->j:Z

    .line 478
    .line 479
    move v6, v1

    .line 480
    goto/16 :goto_22

    .line 481
    .line 482
    :cond_13
    iget-object v1, v2, Lbil;->b:Lbik;

    .line 483
    .line 484
    iget-object v1, v1, Lbik;->k:Lbim;

    .line 485
    .line 486
    invoke-virtual {v1, v3, v4}, Lbim;->b(Landroid/view/ViewGroup;Landroid/graphics/RectF;)Landroid/graphics/RectF;

    .line 487
    .line 488
    .line 489
    move-result-object v1

    .line 490
    if-eqz v1, :cond_14

    .line 491
    .line 492
    iget-object v3, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 493
    .line 494
    invoke-virtual {v3}, Landroid/view/MotionEvent;->getX()F

    .line 495
    .line 496
    .line 497
    move-result v3

    .line 498
    iget-object v4, v2, Lbil;->i:Landroid/view/MotionEvent;

    .line 499
    .line 500
    invoke-virtual {v4}, Landroid/view/MotionEvent;->getY()F

    .line 501
    .line 502
    .line 503
    move-result v4

    .line 504
    invoke-virtual {v1, v3, v4}, Landroid/graphics/RectF;->contains(FF)Z

    .line 505
    .line 506
    .line 507
    move-result v1

    .line 508
    if-nez v1, :cond_14

    .line 509
    .line 510
    const/4 v1, 0x1

    .line 511
    iput-boolean v1, v2, Lbil;->k:Z

    .line 512
    .line 513
    goto :goto_8

    .line 514
    :cond_14
    const/4 v5, 0x0

    .line 515
    iput-boolean v5, v2, Lbil;->k:Z

    .line 516
    .line 517
    :goto_8
    iget-object v1, v2, Lbil;->b:Lbik;

    .line 518
    .line 519
    iget-object v1, v1, Lbik;->k:Lbim;

    .line 520
    .line 521
    iget v3, v2, Lbil;->n:F

    .line 522
    .line 523
    iget v2, v2, Lbil;->o:F

    .line 524
    .line 525
    iput v3, v1, Lbim;->o:F

    .line 526
    .line 527
    iput v2, v1, Lbim;->p:F

    .line 528
    .line 529
    goto :goto_a

    .line 530
    :cond_15
    :goto_9
    iget-boolean v3, v2, Lbil;->j:Z

    .line 531
    .line 532
    if-eqz v3, :cond_17

    .line 533
    .line 534
    :cond_16
    :goto_a
    const/4 v6, 0x1

    .line 535
    goto/16 :goto_22

    .line 536
    .line 537
    :cond_17
    iget-object v3, v2, Lbil;->b:Lbik;

    .line 538
    .line 539
    if-eqz v3, :cond_4c

    .line 540
    .line 541
    iget-object v3, v3, Lbik;->k:Lbim;

    .line 542
    .line 543
    if-eqz v3, :cond_4c

    .line 544
    .line 545
    iget-boolean v4, v2, Lbil;->k:Z

    .line 546
    .line 547
    if-nez v4, :cond_4c

    .line 548
    .line 549
    iget-object v4, v2, Lbil;->p:Lbie;

    .line 550
    .line 551
    iget-boolean v5, v3, Lbim;->i:Z

    .line 552
    .line 553
    if-eqz v5, :cond_32

    .line 554
    .line 555
    invoke-virtual {v4, v1}, Lbie;->c(Landroid/view/MotionEvent;)V

    .line 556
    .line 557
    .line 558
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getAction()I

    .line 559
    .line 560
    .line 561
    move-result v5

    .line 562
    if-eqz v5, :cond_31

    .line 563
    .line 564
    const/high16 v22, 0x43b40000    # 360.0f

    .line 565
    .line 566
    const/high16 v23, 0x40000000    # 2.0f

    .line 567
    .line 568
    const/4 v6, 0x1

    .line 569
    const-wide/high16 v24, 0x3fe0000000000000L    # 0.5

    .line 570
    .line 571
    if-eq v5, v6, :cond_24

    .line 572
    .line 573
    const/4 v6, 0x2

    .line 574
    if-ne v5, v6, :cond_4c

    .line 575
    .line 576
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 577
    .line 578
    .line 579
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 580
    .line 581
    .line 582
    iget-object v5, v3, Lbim;->q:Lbig;

    .line 583
    .line 584
    invoke-virtual {v5}, Lbig;->getWidth()I

    .line 585
    .line 586
    .line 587
    move-result v6

    .line 588
    int-to-float v6, v6

    .line 589
    div-float v6, v6, v23

    .line 590
    .line 591
    invoke-virtual {v5}, Lbig;->getHeight()I

    .line 592
    .line 593
    .line 594
    move-result v7

    .line 595
    int-to-float v7, v7

    .line 596
    div-float v7, v7, v23

    .line 597
    .line 598
    iget v8, v3, Lbim;->h:I

    .line 599
    .line 600
    const/4 v11, -0x1

    .line 601
    if-eq v8, v11, :cond_18

    .line 602
    .line 603
    invoke-virtual {v5, v8}, Lbig;->findViewById(I)Landroid/view/View;

    .line 604
    .line 605
    .line 606
    move-result-object v6

    .line 607
    iget-object v7, v3, Lbim;->n:[I

    .line 608
    .line 609
    invoke-virtual {v5, v7}, Lbig;->getLocationOnScreen([I)V

    .line 610
    .line 611
    .line 612
    iget-object v7, v3, Lbim;->n:[I

    .line 613
    .line 614
    const/16 v21, 0x0

    .line 615
    .line 616
    aget v7, v7, v21

    .line 617
    .line 618
    int-to-float v7, v7

    .line 619
    invoke-virtual {v6}, Landroid/view/View;->getLeft()I

    .line 620
    .line 621
    .line 622
    move-result v8

    .line 623
    invoke-virtual {v6}, Landroid/view/View;->getRight()I

    .line 624
    .line 625
    .line 626
    move-result v11

    .line 627
    add-int/2addr v8, v11

    .line 628
    int-to-float v8, v8

    .line 629
    div-float v8, v8, v23

    .line 630
    .line 631
    iget-object v11, v3, Lbim;->n:[I

    .line 632
    .line 633
    const/16 v20, 0x1

    .line 634
    .line 635
    aget v11, v11, v20

    .line 636
    .line 637
    int-to-float v11, v11

    .line 638
    invoke-virtual {v6}, Landroid/view/View;->getTop()I

    .line 639
    .line 640
    .line 641
    move-result v12

    .line 642
    invoke-virtual {v6}, Landroid/view/View;->getBottom()I

    .line 643
    .line 644
    .line 645
    move-result v6

    .line 646
    add-int/2addr v12, v6

    .line 647
    int-to-float v6, v12

    .line 648
    div-float v6, v6, v23

    .line 649
    .line 650
    add-float/2addr v6, v11

    .line 651
    add-float/2addr v7, v8

    .line 652
    move/from16 v37, v7

    .line 653
    .line 654
    move v7, v6

    .line 655
    move/from16 v6, v37

    .line 656
    .line 657
    goto :goto_b

    .line 658
    :cond_18
    iget v8, v3, Lbim;->b:I

    .line 659
    .line 660
    const/4 v11, -0x1

    .line 661
    if-eq v8, v11, :cond_1a

    .line 662
    .line 663
    invoke-virtual {v5, v8}, Lbig;->b(I)Lbhy;

    .line 664
    .line 665
    .line 666
    move-result-object v8

    .line 667
    invoke-virtual {v8}, Lbhy;->d()I

    .line 668
    .line 669
    .line 670
    move-result v8

    .line 671
    invoke-virtual {v5, v8}, Lbig;->findViewById(I)Landroid/view/View;

    .line 672
    .line 673
    .line 674
    move-result-object v8

    .line 675
    if-nez v8, :cond_19

    .line 676
    .line 677
    const-string v8, "TouchResponse"

    .line 678
    .line 679
    const-string v11, "could not find view to animate to"

    .line 680
    .line 681
    invoke-static {v8, v11}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 682
    .line 683
    .line 684
    goto :goto_b

    .line 685
    :cond_19
    iget-object v6, v3, Lbim;->n:[I

    .line 686
    .line 687
    invoke-virtual {v5, v6}, Lbig;->getLocationOnScreen([I)V

    .line 688
    .line 689
    .line 690
    iget-object v6, v3, Lbim;->n:[I

    .line 691
    .line 692
    const/16 v21, 0x0

    .line 693
    .line 694
    aget v6, v6, v21

    .line 695
    .line 696
    int-to-float v6, v6

    .line 697
    invoke-virtual {v8}, Landroid/view/View;->getLeft()I

    .line 698
    .line 699
    .line 700
    move-result v7

    .line 701
    invoke-virtual {v8}, Landroid/view/View;->getRight()I

    .line 702
    .line 703
    .line 704
    move-result v11

    .line 705
    add-int/2addr v7, v11

    .line 706
    int-to-float v7, v7

    .line 707
    div-float v7, v7, v23

    .line 708
    .line 709
    iget-object v11, v3, Lbim;->n:[I

    .line 710
    .line 711
    const/16 v20, 0x1

    .line 712
    .line 713
    aget v11, v11, v20

    .line 714
    .line 715
    int-to-float v11, v11

    .line 716
    invoke-virtual {v8}, Landroid/view/View;->getTop()I

    .line 717
    .line 718
    .line 719
    move-result v12

    .line 720
    invoke-virtual {v8}, Landroid/view/View;->getBottom()I

    .line 721
    .line 722
    .line 723
    move-result v8

    .line 724
    add-int/2addr v12, v8

    .line 725
    int-to-float v8, v12

    .line 726
    div-float v8, v8, v23

    .line 727
    .line 728
    add-float/2addr v8, v11

    .line 729
    add-float/2addr v6, v7

    .line 730
    move v7, v8

    .line 731
    :cond_1a
    :goto_b
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 732
    .line 733
    .line 734
    move-result v8

    .line 735
    sub-float/2addr v8, v6

    .line 736
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 737
    .line 738
    .line 739
    move-result v11

    .line 740
    sub-float/2addr v11, v7

    .line 741
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 742
    .line 743
    .line 744
    move-result v12

    .line 745
    sub-float/2addr v12, v7

    .line 746
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 747
    .line 748
    .line 749
    move-result v13

    .line 750
    sub-float/2addr v13, v6

    .line 751
    const-wide v26, 0x3f847ae147ae147bL    # 0.01

    .line 752
    .line 753
    .line 754
    .line 755
    .line 756
    float-to-double v9, v12

    .line 757
    float-to-double v12, v13

    .line 758
    invoke-static {v9, v10, v12, v13}, Ljava/lang/Math;->atan2(DD)D

    .line 759
    .line 760
    .line 761
    move-result-wide v9

    .line 762
    iget v12, v3, Lbim;->p:F

    .line 763
    .line 764
    sub-float/2addr v12, v7

    .line 765
    iget v7, v3, Lbim;->o:F

    .line 766
    .line 767
    sub-float/2addr v7, v6

    .line 768
    float-to-double v12, v12

    .line 769
    float-to-double v6, v7

    .line 770
    invoke-static {v12, v13, v6, v7}, Ljava/lang/Math;->atan2(DD)D

    .line 771
    .line 772
    .line 773
    move-result-wide v6

    .line 774
    sub-double v6, v9, v6

    .line 775
    .line 776
    const-wide v12, 0x4066800000000000L    # 180.0

    .line 777
    .line 778
    .line 779
    .line 780
    .line 781
    mul-double/2addr v6, v12

    .line 782
    const-wide v12, 0x400921fb54442d18L    # Math.PI

    .line 783
    .line 784
    .line 785
    .line 786
    .line 787
    div-double/2addr v6, v12

    .line 788
    double-to-float v6, v6

    .line 789
    const/high16 v7, 0x43a50000    # 330.0f

    .line 790
    .line 791
    cmpl-float v7, v6, v7

    .line 792
    .line 793
    if-lez v7, :cond_1b

    .line 794
    .line 795
    const/high16 v7, -0x3c4c0000    # -360.0f

    .line 796
    .line 797
    add-float/2addr v6, v7

    .line 798
    goto :goto_c

    .line 799
    :cond_1b
    const/high16 v7, -0x3c5b0000    # -330.0f

    .line 800
    .line 801
    cmpg-float v7, v6, v7

    .line 802
    .line 803
    if-gez v7, :cond_1c

    .line 804
    .line 805
    add-float v6, v6, v22

    .line 806
    .line 807
    :cond_1c
    :goto_c
    invoke-static {v6}, Ljava/lang/Math;->abs(F)F

    .line 808
    .line 809
    .line 810
    move-result v7

    .line 811
    float-to-double v12, v7

    .line 812
    cmpl-double v7, v12, v26

    .line 813
    .line 814
    if-gtz v7, :cond_1d

    .line 815
    .line 816
    iget-boolean v7, v3, Lbim;->l:Z

    .line 817
    .line 818
    if-eqz v7, :cond_4c

    .line 819
    .line 820
    :cond_1d
    iget v7, v5, Lbig;->o:F

    .line 821
    .line 822
    iget-boolean v12, v3, Lbim;->l:Z

    .line 823
    .line 824
    if-nez v12, :cond_1e

    .line 825
    .line 826
    const/4 v12, 0x1

    .line 827
    iput-boolean v12, v3, Lbim;->l:Z

    .line 828
    .line 829
    invoke-virtual {v5, v7}, Lbig;->q(F)V

    .line 830
    .line 831
    .line 832
    goto :goto_d

    .line 833
    :cond_1e
    const/4 v12, 0x1

    .line 834
    :goto_d
    iget v13, v3, Lbim;->b:I

    .line 835
    .line 836
    move/from16 v20, v12

    .line 837
    .line 838
    const/4 v12, -0x1

    .line 839
    if-eq v13, v12, :cond_1f

    .line 840
    .line 841
    iget v12, v3, Lbim;->e:F

    .line 842
    .line 843
    iget v14, v3, Lbim;->d:F

    .line 844
    .line 845
    iget-object v15, v3, Lbim;->m:[F

    .line 846
    .line 847
    move-object/from16 v24, v5

    .line 848
    .line 849
    move/from16 v26, v7

    .line 850
    .line 851
    move/from16 v27, v12

    .line 852
    .line 853
    move/from16 v25, v13

    .line 854
    .line 855
    move/from16 v28, v14

    .line 856
    .line 857
    move-object/from16 v29, v15

    .line 858
    .line 859
    invoke-virtual/range {v24 .. v29}, Lbig;->m(IFFF[F)V

    .line 860
    .line 861
    .line 862
    iget-object v7, v3, Lbim;->m:[F

    .line 863
    .line 864
    aget v12, v7, v20

    .line 865
    .line 866
    float-to-double v12, v12

    .line 867
    invoke-static {v12, v13}, Ljava/lang/Math;->toDegrees(D)D

    .line 868
    .line 869
    .line 870
    move-result-wide v12

    .line 871
    double-to-float v12, v12

    .line 872
    aput v12, v7, v20

    .line 873
    .line 874
    goto :goto_e

    .line 875
    :cond_1f
    move/from16 v26, v7

    .line 876
    .line 877
    iget-object v7, v3, Lbim;->m:[F

    .line 878
    .line 879
    aput v22, v7, v20

    .line 880
    .line 881
    :goto_e
    iget v7, v3, Lbim;->u:F

    .line 882
    .line 883
    mul-float/2addr v6, v7

    .line 884
    iget-object v7, v3, Lbim;->m:[F

    .line 885
    .line 886
    aget v7, v7, v20

    .line 887
    .line 888
    div-float/2addr v6, v7

    .line 889
    add-float v7, v26, v6

    .line 890
    .line 891
    const/high16 v6, 0x3f800000    # 1.0f

    .line 892
    .line 893
    invoke-static {v7, v6}, Ljava/lang/Math;->min(FF)F

    .line 894
    .line 895
    .line 896
    move-result v7

    .line 897
    const/4 v12, 0x0

    .line 898
    invoke-static {v7, v12}, Ljava/lang/Math;->max(FF)F

    .line 899
    .line 900
    .line 901
    move-result v7

    .line 902
    iget v13, v5, Lbig;->o:F

    .line 903
    .line 904
    cmpl-float v14, v7, v13

    .line 905
    .line 906
    if-eqz v14, :cond_23

    .line 907
    .line 908
    cmpl-float v12, v13, v12

    .line 909
    .line 910
    if-eqz v12, :cond_20

    .line 911
    .line 912
    cmpl-float v6, v13, v6

    .line 913
    .line 914
    if-nez v6, :cond_22

    .line 915
    .line 916
    :cond_20
    if-nez v12, :cond_21

    .line 917
    .line 918
    const/4 v6, 0x1

    .line 919
    goto :goto_f

    .line 920
    :cond_21
    const/4 v6, 0x0

    .line 921
    :goto_f
    invoke-virtual {v5, v6}, Lbig;->j(Z)V

    .line 922
    .line 923
    .line 924
    :cond_22
    invoke-virtual {v5, v7}, Lbig;->q(F)V

    .line 925
    .line 926
    .line 927
    const/16 v6, 0x3e8

    .line 928
    .line 929
    invoke-virtual {v4, v6}, Lbie;->d(I)V

    .line 930
    .line 931
    .line 932
    invoke-virtual {v4}, Lbie;->a()F

    .line 933
    .line 934
    .line 935
    move-result v6

    .line 936
    invoke-virtual {v4}, Lbie;->b()F

    .line 937
    .line 938
    .line 939
    move-result v4

    .line 940
    float-to-double v12, v4

    .line 941
    float-to-double v6, v6

    .line 942
    invoke-static {v12, v13, v6, v7}, Ljava/lang/Math;->hypot(DD)D

    .line 943
    .line 944
    .line 945
    move-result-wide v14

    .line 946
    invoke-static {v12, v13, v6, v7}, Ljava/lang/Math;->atan2(DD)D

    .line 947
    .line 948
    .line 949
    move-result-wide v6

    .line 950
    sub-double/2addr v6, v9

    .line 951
    invoke-static {v6, v7}, Ljava/lang/Math;->sin(D)D

    .line 952
    .line 953
    .line 954
    move-result-wide v6

    .line 955
    mul-double/2addr v14, v6

    .line 956
    float-to-double v6, v8

    .line 957
    float-to-double v8, v11

    .line 958
    invoke-static {v6, v7, v8, v9}, Ljava/lang/Math;->hypot(DD)D

    .line 959
    .line 960
    .line 961
    move-result-wide v6

    .line 962
    div-double/2addr v14, v6

    .line 963
    double-to-float v4, v14

    .line 964
    float-to-double v6, v4

    .line 965
    invoke-static {v6, v7}, Ljava/lang/Math;->toDegrees(D)D

    .line 966
    .line 967
    .line 968
    move-result-wide v6

    .line 969
    double-to-float v4, v6

    .line 970
    iput v4, v5, Lbig;->e:F

    .line 971
    .line 972
    goto :goto_10

    .line 973
    :cond_23
    iput v12, v5, Lbig;->e:F

    .line 974
    .line 975
    :goto_10
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 976
    .line 977
    .line 978
    move-result v4

    .line 979
    iput v4, v3, Lbim;->o:F

    .line 980
    .line 981
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 982
    .line 983
    .line 984
    move-result v4

    .line 985
    iput v4, v3, Lbim;->p:F

    .line 986
    .line 987
    goto/16 :goto_20

    .line 988
    .line 989
    :cond_24
    const/4 v5, 0x0

    .line 990
    iput-boolean v5, v3, Lbim;->l:Z

    .line 991
    .line 992
    const/16 v5, 0x10

    .line 993
    .line 994
    invoke-virtual {v4, v5}, Lbie;->d(I)V

    .line 995
    .line 996
    .line 997
    invoke-virtual {v4}, Lbie;->a()F

    .line 998
    .line 999
    .line 1000
    move-result v5

    .line 1001
    invoke-virtual {v4}, Lbie;->b()F

    .line 1002
    .line 1003
    .line 1004
    move-result v4

    .line 1005
    iget-object v6, v3, Lbim;->q:Lbig;

    .line 1006
    .line 1007
    iget v7, v6, Lbig;->o:F

    .line 1008
    .line 1009
    invoke-virtual {v6}, Lbig;->getWidth()I

    .line 1010
    .line 1011
    .line 1012
    move-result v9

    .line 1013
    int-to-float v9, v9

    .line 1014
    div-float v9, v9, v23

    .line 1015
    .line 1016
    invoke-virtual {v6}, Lbig;->getHeight()I

    .line 1017
    .line 1018
    .line 1019
    move-result v10

    .line 1020
    int-to-float v10, v10

    .line 1021
    div-float v10, v10, v23

    .line 1022
    .line 1023
    iget v14, v3, Lbim;->h:I

    .line 1024
    .line 1025
    const/4 v15, -0x1

    .line 1026
    if-eq v14, v15, :cond_25

    .line 1027
    .line 1028
    invoke-virtual {v6, v14}, Lbig;->findViewById(I)Landroid/view/View;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v9

    .line 1032
    iget-object v10, v3, Lbim;->n:[I

    .line 1033
    .line 1034
    invoke-virtual {v6, v10}, Lbig;->getLocationOnScreen([I)V

    .line 1035
    .line 1036
    .line 1037
    iget-object v10, v3, Lbim;->n:[I

    .line 1038
    .line 1039
    const/16 v21, 0x0

    .line 1040
    .line 1041
    aget v10, v10, v21

    .line 1042
    .line 1043
    int-to-float v10, v10

    .line 1044
    invoke-virtual {v9}, Landroid/view/View;->getLeft()I

    .line 1045
    .line 1046
    .line 1047
    move-result v14

    .line 1048
    invoke-virtual {v9}, Landroid/view/View;->getRight()I

    .line 1049
    .line 1050
    .line 1051
    move-result v15

    .line 1052
    add-int/2addr v14, v15

    .line 1053
    int-to-float v14, v14

    .line 1054
    div-float v14, v14, v23

    .line 1055
    .line 1056
    iget-object v15, v3, Lbim;->n:[I

    .line 1057
    .line 1058
    const/16 v20, 0x1

    .line 1059
    .line 1060
    aget v15, v15, v20

    .line 1061
    .line 1062
    int-to-float v15, v15

    .line 1063
    invoke-virtual {v9}, Landroid/view/View;->getTop()I

    .line 1064
    .line 1065
    .line 1066
    move-result v18

    .line 1067
    invoke-virtual {v9}, Landroid/view/View;->getBottom()I

    .line 1068
    .line 1069
    .line 1070
    move-result v9

    .line 1071
    goto :goto_11

    .line 1072
    :cond_25
    iget v14, v3, Lbim;->b:I

    .line 1073
    .line 1074
    const/4 v15, -0x1

    .line 1075
    if-eq v14, v15, :cond_26

    .line 1076
    .line 1077
    invoke-virtual {v6, v14}, Lbig;->b(I)Lbhy;

    .line 1078
    .line 1079
    .line 1080
    move-result-object v9

    .line 1081
    invoke-virtual {v9}, Lbhy;->d()I

    .line 1082
    .line 1083
    .line 1084
    move-result v9

    .line 1085
    invoke-virtual {v6, v9}, Lbig;->findViewById(I)Landroid/view/View;

    .line 1086
    .line 1087
    .line 1088
    move-result-object v9

    .line 1089
    iget-object v10, v3, Lbim;->n:[I

    .line 1090
    .line 1091
    invoke-virtual {v6, v10}, Lbig;->getLocationOnScreen([I)V

    .line 1092
    .line 1093
    .line 1094
    iget-object v10, v3, Lbim;->n:[I

    .line 1095
    .line 1096
    const/16 v21, 0x0

    .line 1097
    .line 1098
    aget v10, v10, v21

    .line 1099
    .line 1100
    int-to-float v10, v10

    .line 1101
    invoke-virtual {v9}, Landroid/view/View;->getLeft()I

    .line 1102
    .line 1103
    .line 1104
    move-result v14

    .line 1105
    invoke-virtual {v9}, Landroid/view/View;->getRight()I

    .line 1106
    .line 1107
    .line 1108
    move-result v15

    .line 1109
    add-int/2addr v14, v15

    .line 1110
    int-to-float v14, v14

    .line 1111
    div-float v14, v14, v23

    .line 1112
    .line 1113
    iget-object v15, v3, Lbim;->n:[I

    .line 1114
    .line 1115
    const/16 v20, 0x1

    .line 1116
    .line 1117
    aget v15, v15, v20

    .line 1118
    .line 1119
    int-to-float v15, v15

    .line 1120
    invoke-virtual {v9}, Landroid/view/View;->getTop()I

    .line 1121
    .line 1122
    .line 1123
    move-result v18

    .line 1124
    invoke-virtual {v9}, Landroid/view/View;->getBottom()I

    .line 1125
    .line 1126
    .line 1127
    move-result v9

    .line 1128
    :goto_11
    add-int v9, v18, v9

    .line 1129
    .line 1130
    int-to-float v9, v9

    .line 1131
    div-float v9, v9, v23

    .line 1132
    .line 1133
    add-float/2addr v9, v15

    .line 1134
    add-float/2addr v10, v14

    .line 1135
    move/from16 v37, v10

    .line 1136
    .line 1137
    move v10, v9

    .line 1138
    move/from16 v9, v37

    .line 1139
    .line 1140
    :cond_26
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 1141
    .line 1142
    .line 1143
    move-result v14

    .line 1144
    sub-float/2addr v14, v9

    .line 1145
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 1146
    .line 1147
    .line 1148
    move-result v9

    .line 1149
    sub-float/2addr v9, v10

    .line 1150
    float-to-double v11, v9

    .line 1151
    move/from16 v18, v9

    .line 1152
    .line 1153
    float-to-double v8, v14

    .line 1154
    invoke-static {v11, v12, v8, v9}, Ljava/lang/Math;->atan2(DD)D

    .line 1155
    .line 1156
    .line 1157
    move-result-wide v8

    .line 1158
    invoke-static {v8, v9}, Ljava/lang/Math;->toDegrees(D)D

    .line 1159
    .line 1160
    .line 1161
    move-result-wide v8

    .line 1162
    iget v11, v3, Lbim;->b:I

    .line 1163
    .line 1164
    const/4 v12, -0x1

    .line 1165
    if-eq v11, v12, :cond_27

    .line 1166
    .line 1167
    iget v12, v3, Lbim;->e:F

    .line 1168
    .line 1169
    iget v10, v3, Lbim;->d:F

    .line 1170
    .line 1171
    const/high16 v28, 0x40400000    # 3.0f

    .line 1172
    .line 1173
    iget-object v13, v3, Lbim;->m:[F

    .line 1174
    .line 1175
    move-object/from16 v31, v6

    .line 1176
    .line 1177
    move/from16 v33, v7

    .line 1178
    .line 1179
    move/from16 v35, v10

    .line 1180
    .line 1181
    move/from16 v32, v11

    .line 1182
    .line 1183
    move/from16 v34, v12

    .line 1184
    .line 1185
    move-object/from16 v36, v13

    .line 1186
    .line 1187
    invoke-virtual/range {v31 .. v36}, Lbig;->m(IFFF[F)V

    .line 1188
    .line 1189
    .line 1190
    iget-object v7, v3, Lbim;->m:[F

    .line 1191
    .line 1192
    const/16 v20, 0x1

    .line 1193
    .line 1194
    aget v10, v7, v20

    .line 1195
    .line 1196
    float-to-double v10, v10

    .line 1197
    invoke-static {v10, v11}, Ljava/lang/Math;->toDegrees(D)D

    .line 1198
    .line 1199
    .line 1200
    move-result-wide v10

    .line 1201
    double-to-float v10, v10

    .line 1202
    aput v10, v7, v20

    .line 1203
    .line 1204
    goto :goto_12

    .line 1205
    :cond_27
    move/from16 v33, v7

    .line 1206
    .line 1207
    const/16 v20, 0x1

    .line 1208
    .line 1209
    const/high16 v28, 0x40400000    # 3.0f

    .line 1210
    .line 1211
    iget-object v7, v3, Lbim;->m:[F

    .line 1212
    .line 1213
    aput v22, v7, v20

    .line 1214
    .line 1215
    :goto_12
    add-float v4, v4, v18

    .line 1216
    .line 1217
    add-float/2addr v5, v14

    .line 1218
    float-to-double v10, v4

    .line 1219
    float-to-double v4, v5

    .line 1220
    invoke-static {v10, v11, v4, v5}, Ljava/lang/Math;->atan2(DD)D

    .line 1221
    .line 1222
    .line 1223
    move-result-wide v4

    .line 1224
    invoke-static {v4, v5}, Ljava/lang/Math;->toDegrees(D)D

    .line 1225
    .line 1226
    .line 1227
    move-result-wide v4

    .line 1228
    sub-double/2addr v4, v8

    .line 1229
    double-to-float v4, v4

    .line 1230
    const/high16 v5, 0x427a0000    # 62.5f

    .line 1231
    .line 1232
    mul-float/2addr v4, v5

    .line 1233
    invoke-static {v4}, Ljava/lang/Float;->isNaN(F)Z

    .line 1234
    .line 1235
    .line 1236
    move-result v5

    .line 1237
    if-nez v5, :cond_28

    .line 1238
    .line 1239
    mul-float v13, v4, v28

    .line 1240
    .line 1241
    iget v5, v3, Lbim;->u:F

    .line 1242
    .line 1243
    mul-float/2addr v13, v5

    .line 1244
    iget-object v5, v3, Lbim;->m:[F

    .line 1245
    .line 1246
    const/16 v20, 0x1

    .line 1247
    .line 1248
    aget v5, v5, v20

    .line 1249
    .line 1250
    div-float/2addr v13, v5

    .line 1251
    add-float v7, v33, v13

    .line 1252
    .line 1253
    goto :goto_13

    .line 1254
    :cond_28
    move/from16 v7, v33

    .line 1255
    .line 1256
    :goto_13
    const/16 v17, 0x0

    .line 1257
    .line 1258
    cmpl-float v5, v7, v17

    .line 1259
    .line 1260
    if-eqz v5, :cond_2f

    .line 1261
    .line 1262
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1263
    .line 1264
    cmpl-float v8, v7, v30

    .line 1265
    .line 1266
    if-eqz v8, :cond_2f

    .line 1267
    .line 1268
    iget v8, v3, Lbim;->a:I

    .line 1269
    .line 1270
    const/4 v9, 0x3

    .line 1271
    if-eq v8, v9, :cond_2f

    .line 1272
    .line 1273
    iget v5, v3, Lbim;->u:F

    .line 1274
    .line 1275
    mul-float/2addr v4, v5

    .line 1276
    iget-object v5, v3, Lbim;->m:[F

    .line 1277
    .line 1278
    const/16 v20, 0x1

    .line 1279
    .line 1280
    aget v5, v5, v20

    .line 1281
    .line 1282
    div-float/2addr v4, v5

    .line 1283
    float-to-double v9, v7

    .line 1284
    cmpg-double v5, v9, v24

    .line 1285
    .line 1286
    if-gez v5, :cond_29

    .line 1287
    .line 1288
    const/4 v5, 0x0

    .line 1289
    goto :goto_14

    .line 1290
    :cond_29
    const/high16 v5, 0x3f800000    # 1.0f

    .line 1291
    .line 1292
    :goto_14
    const/4 v15, 0x6

    .line 1293
    if-ne v8, v15, :cond_2b

    .line 1294
    .line 1295
    add-float v7, v33, v4

    .line 1296
    .line 1297
    const/16 v17, 0x0

    .line 1298
    .line 1299
    cmpg-float v5, v7, v17

    .line 1300
    .line 1301
    if-gez v5, :cond_2a

    .line 1302
    .line 1303
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 1304
    .line 1305
    .line 1306
    move-result v4

    .line 1307
    :cond_2a
    const/high16 v5, 0x3f800000    # 1.0f

    .line 1308
    .line 1309
    :cond_2b
    iget v7, v3, Lbim;->a:I

    .line 1310
    .line 1311
    const/4 v10, 0x7

    .line 1312
    if-ne v7, v10, :cond_2d

    .line 1313
    .line 1314
    add-float v7, v33, v4

    .line 1315
    .line 1316
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1317
    .line 1318
    cmpl-float v5, v7, v30

    .line 1319
    .line 1320
    if-lez v5, :cond_2c

    .line 1321
    .line 1322
    invoke-static {v4}, Ljava/lang/Math;->abs(F)F

    .line 1323
    .line 1324
    .line 1325
    move-result v4

    .line 1326
    neg-float v4, v4

    .line 1327
    :cond_2c
    const/4 v5, 0x0

    .line 1328
    :cond_2d
    iget v3, v3, Lbim;->a:I

    .line 1329
    .line 1330
    mul-float v4, v4, v28

    .line 1331
    .line 1332
    invoke-virtual {v6, v3, v5, v4}, Lbig;->u(IFF)V

    .line 1333
    .line 1334
    .line 1335
    const/16 v17, 0x0

    .line 1336
    .line 1337
    cmpl-float v3, v33, v17

    .line 1338
    .line 1339
    if-lez v3, :cond_2e

    .line 1340
    .line 1341
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1342
    .line 1343
    cmpg-float v3, v33, v30

    .line 1344
    .line 1345
    if-ltz v3, :cond_4c

    .line 1346
    .line 1347
    :cond_2e
    const/4 v3, 0x4

    .line 1348
    invoke-virtual {v6, v3}, Lbig;->z(I)V

    .line 1349
    .line 1350
    .line 1351
    goto/16 :goto_20

    .line 1352
    .line 1353
    :cond_2f
    const/4 v3, 0x4

    .line 1354
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1355
    .line 1356
    if-lez v5, :cond_30

    .line 1357
    .line 1358
    cmpg-float v4, v7, v30

    .line 1359
    .line 1360
    if-ltz v4, :cond_4c

    .line 1361
    .line 1362
    :cond_30
    invoke-virtual {v6, v3}, Lbig;->z(I)V

    .line 1363
    .line 1364
    .line 1365
    goto/16 :goto_20

    .line 1366
    .line 1367
    :cond_31
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 1368
    .line 1369
    .line 1370
    move-result v4

    .line 1371
    iput v4, v3, Lbim;->o:F

    .line 1372
    .line 1373
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 1374
    .line 1375
    .line 1376
    move-result v4

    .line 1377
    iput v4, v3, Lbim;->p:F

    .line 1378
    .line 1379
    const/4 v5, 0x0

    .line 1380
    iput-boolean v5, v3, Lbim;->l:Z

    .line 1381
    .line 1382
    goto/16 :goto_20

    .line 1383
    .line 1384
    :cond_32
    const-wide/high16 v24, 0x3fe0000000000000L    # 0.5

    .line 1385
    .line 1386
    const-wide v26, 0x3f847ae147ae147bL    # 0.01

    .line 1387
    .line 1388
    .line 1389
    .line 1390
    .line 1391
    const/high16 v28, 0x40400000    # 3.0f

    .line 1392
    .line 1393
    invoke-virtual {v4, v1}, Lbie;->c(Landroid/view/MotionEvent;)V

    .line 1394
    .line 1395
    .line 1396
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getAction()I

    .line 1397
    .line 1398
    .line 1399
    move-result v5

    .line 1400
    if-eqz v5, :cond_4b

    .line 1401
    .line 1402
    const/4 v6, 0x1

    .line 1403
    if-eq v5, v6, :cond_3f

    .line 1404
    .line 1405
    const/4 v6, 0x2

    .line 1406
    if-ne v5, v6, :cond_4c

    .line 1407
    .line 1408
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 1409
    .line 1410
    .line 1411
    move-result v5

    .line 1412
    iget v6, v3, Lbim;->p:F

    .line 1413
    .line 1414
    sub-float/2addr v5, v6

    .line 1415
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 1416
    .line 1417
    .line 1418
    move-result v6

    .line 1419
    iget v7, v3, Lbim;->o:F

    .line 1420
    .line 1421
    sub-float/2addr v6, v7

    .line 1422
    iget v7, v3, Lbim;->j:F

    .line 1423
    .line 1424
    mul-float/2addr v7, v6

    .line 1425
    iget v8, v3, Lbim;->k:F

    .line 1426
    .line 1427
    mul-float/2addr v8, v5

    .line 1428
    add-float/2addr v7, v8

    .line 1429
    invoke-static {v7}, Ljava/lang/Math;->abs(F)F

    .line 1430
    .line 1431
    .line 1432
    move-result v7

    .line 1433
    iget v8, v3, Lbim;->w:F

    .line 1434
    .line 1435
    cmpl-float v7, v7, v8

    .line 1436
    .line 1437
    if-gtz v7, :cond_33

    .line 1438
    .line 1439
    iget-boolean v7, v3, Lbim;->l:Z

    .line 1440
    .line 1441
    if-eqz v7, :cond_4c

    .line 1442
    .line 1443
    :cond_33
    iget-object v7, v3, Lbim;->q:Lbig;

    .line 1444
    .line 1445
    iget v8, v7, Lbig;->o:F

    .line 1446
    .line 1447
    iget-boolean v9, v3, Lbim;->l:Z

    .line 1448
    .line 1449
    if-nez v9, :cond_34

    .line 1450
    .line 1451
    const/4 v12, 0x1

    .line 1452
    iput-boolean v12, v3, Lbim;->l:Z

    .line 1453
    .line 1454
    invoke-virtual {v7, v8}, Lbig;->q(F)V

    .line 1455
    .line 1456
    .line 1457
    :cond_34
    iget v9, v3, Lbim;->b:I

    .line 1458
    .line 1459
    const/4 v11, -0x1

    .line 1460
    if-eq v9, v11, :cond_35

    .line 1461
    .line 1462
    iget v11, v3, Lbim;->e:F

    .line 1463
    .line 1464
    iget v12, v3, Lbim;->d:F

    .line 1465
    .line 1466
    iget-object v13, v3, Lbim;->m:[F

    .line 1467
    .line 1468
    move-object/from16 v31, v7

    .line 1469
    .line 1470
    move/from16 v33, v8

    .line 1471
    .line 1472
    move/from16 v32, v9

    .line 1473
    .line 1474
    move/from16 v34, v11

    .line 1475
    .line 1476
    move/from16 v35, v12

    .line 1477
    .line 1478
    move-object/from16 v36, v13

    .line 1479
    .line 1480
    invoke-virtual/range {v31 .. v36}, Lbig;->m(IFFF[F)V

    .line 1481
    .line 1482
    .line 1483
    const/16 v20, 0x1

    .line 1484
    .line 1485
    const/16 v21, 0x0

    .line 1486
    .line 1487
    goto :goto_15

    .line 1488
    :cond_35
    move/from16 v33, v8

    .line 1489
    .line 1490
    invoke-virtual {v7}, Lbig;->getWidth()I

    .line 1491
    .line 1492
    .line 1493
    move-result v8

    .line 1494
    invoke-virtual {v7}, Lbig;->getHeight()I

    .line 1495
    .line 1496
    .line 1497
    move-result v9

    .line 1498
    invoke-static {v8, v9}, Ljava/lang/Math;->min(II)I

    .line 1499
    .line 1500
    .line 1501
    move-result v8

    .line 1502
    int-to-float v8, v8

    .line 1503
    iget-object v9, v3, Lbim;->m:[F

    .line 1504
    .line 1505
    iget v11, v3, Lbim;->k:F

    .line 1506
    .line 1507
    mul-float/2addr v11, v8

    .line 1508
    const/16 v20, 0x1

    .line 1509
    .line 1510
    aput v11, v9, v20

    .line 1511
    .line 1512
    iget v11, v3, Lbim;->j:F

    .line 1513
    .line 1514
    mul-float/2addr v8, v11

    .line 1515
    const/16 v21, 0x0

    .line 1516
    .line 1517
    aput v8, v9, v21

    .line 1518
    .line 1519
    :goto_15
    iget v8, v3, Lbim;->j:F

    .line 1520
    .line 1521
    iget-object v9, v3, Lbim;->m:[F

    .line 1522
    .line 1523
    aget v11, v9, v21

    .line 1524
    .line 1525
    mul-float/2addr v8, v11

    .line 1526
    iget v11, v3, Lbim;->k:F

    .line 1527
    .line 1528
    aget v9, v9, v20

    .line 1529
    .line 1530
    mul-float/2addr v11, v9

    .line 1531
    iget v9, v3, Lbim;->u:F

    .line 1532
    .line 1533
    add-float/2addr v8, v11

    .line 1534
    mul-float/2addr v8, v9

    .line 1535
    invoke-static {v8}, Ljava/lang/Math;->abs(F)F

    .line 1536
    .line 1537
    .line 1538
    move-result v8

    .line 1539
    float-to-double v8, v8

    .line 1540
    cmpg-double v8, v8, v26

    .line 1541
    .line 1542
    const v9, 0x3c23d70a    # 0.01f

    .line 1543
    .line 1544
    .line 1545
    if-gez v8, :cond_36

    .line 1546
    .line 1547
    iget-object v8, v3, Lbim;->m:[F

    .line 1548
    .line 1549
    const/16 v21, 0x0

    .line 1550
    .line 1551
    aput v9, v8, v21

    .line 1552
    .line 1553
    const/16 v20, 0x1

    .line 1554
    .line 1555
    aput v9, v8, v20

    .line 1556
    .line 1557
    goto :goto_16

    .line 1558
    :cond_36
    const/16 v20, 0x1

    .line 1559
    .line 1560
    const/16 v21, 0x0

    .line 1561
    .line 1562
    :goto_16
    iget v8, v3, Lbim;->j:F

    .line 1563
    .line 1564
    const/16 v17, 0x0

    .line 1565
    .line 1566
    cmpl-float v8, v8, v17

    .line 1567
    .line 1568
    if-eqz v8, :cond_37

    .line 1569
    .line 1570
    iget-object v5, v3, Lbim;->m:[F

    .line 1571
    .line 1572
    aget v5, v5, v21

    .line 1573
    .line 1574
    div-float/2addr v6, v5

    .line 1575
    goto :goto_17

    .line 1576
    :cond_37
    iget-object v6, v3, Lbim;->m:[F

    .line 1577
    .line 1578
    aget v6, v6, v20

    .line 1579
    .line 1580
    div-float v6, v5, v6

    .line 1581
    .line 1582
    :goto_17
    add-float v8, v33, v6

    .line 1583
    .line 1584
    const/high16 v6, 0x3f800000    # 1.0f

    .line 1585
    .line 1586
    invoke-static {v8, v6}, Ljava/lang/Math;->min(FF)F

    .line 1587
    .line 1588
    .line 1589
    move-result v5

    .line 1590
    const/4 v12, 0x0

    .line 1591
    invoke-static {v5, v12}, Ljava/lang/Math;->max(FF)F

    .line 1592
    .line 1593
    .line 1594
    move-result v5

    .line 1595
    iget v6, v3, Lbim;->a:I

    .line 1596
    .line 1597
    const/4 v15, 0x6

    .line 1598
    if-ne v6, v15, :cond_38

    .line 1599
    .line 1600
    invoke-static {v5, v9}, Ljava/lang/Math;->max(FF)F

    .line 1601
    .line 1602
    .line 1603
    move-result v5

    .line 1604
    :cond_38
    iget v6, v3, Lbim;->a:I

    .line 1605
    .line 1606
    const/4 v10, 0x7

    .line 1607
    if-ne v6, v10, :cond_39

    .line 1608
    .line 1609
    const v6, 0x3f7d70a4    # 0.99f

    .line 1610
    .line 1611
    .line 1612
    invoke-static {v5, v6}, Ljava/lang/Math;->min(FF)F

    .line 1613
    .line 1614
    .line 1615
    move-result v5

    .line 1616
    :cond_39
    iget v6, v7, Lbig;->o:F

    .line 1617
    .line 1618
    cmpl-float v8, v5, v6

    .line 1619
    .line 1620
    if-eqz v8, :cond_3e

    .line 1621
    .line 1622
    const/16 v17, 0x0

    .line 1623
    .line 1624
    cmpl-float v8, v6, v17

    .line 1625
    .line 1626
    if-eqz v8, :cond_3a

    .line 1627
    .line 1628
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1629
    .line 1630
    cmpl-float v6, v6, v30

    .line 1631
    .line 1632
    if-nez v6, :cond_3c

    .line 1633
    .line 1634
    :cond_3a
    if-nez v8, :cond_3b

    .line 1635
    .line 1636
    const/4 v6, 0x1

    .line 1637
    goto :goto_18

    .line 1638
    :cond_3b
    const/4 v6, 0x0

    .line 1639
    :goto_18
    invoke-virtual {v7, v6}, Lbig;->j(Z)V

    .line 1640
    .line 1641
    .line 1642
    :cond_3c
    invoke-virtual {v7, v5}, Lbig;->q(F)V

    .line 1643
    .line 1644
    .line 1645
    const/16 v6, 0x3e8

    .line 1646
    .line 1647
    invoke-virtual {v4, v6}, Lbie;->d(I)V

    .line 1648
    .line 1649
    .line 1650
    invoke-virtual {v4}, Lbie;->a()F

    .line 1651
    .line 1652
    .line 1653
    move-result v5

    .line 1654
    invoke-virtual {v4}, Lbie;->b()F

    .line 1655
    .line 1656
    .line 1657
    move-result v4

    .line 1658
    iget v6, v3, Lbim;->j:F

    .line 1659
    .line 1660
    const/16 v17, 0x0

    .line 1661
    .line 1662
    cmpl-float v6, v6, v17

    .line 1663
    .line 1664
    if-eqz v6, :cond_3d

    .line 1665
    .line 1666
    iget-object v4, v3, Lbim;->m:[F

    .line 1667
    .line 1668
    const/16 v21, 0x0

    .line 1669
    .line 1670
    aget v4, v4, v21

    .line 1671
    .line 1672
    div-float/2addr v5, v4

    .line 1673
    goto :goto_19

    .line 1674
    :cond_3d
    iget-object v5, v3, Lbim;->m:[F

    .line 1675
    .line 1676
    const/16 v20, 0x1

    .line 1677
    .line 1678
    aget v5, v5, v20

    .line 1679
    .line 1680
    div-float v5, v4, v5

    .line 1681
    .line 1682
    :goto_19
    iput v5, v7, Lbig;->e:F

    .line 1683
    .line 1684
    goto :goto_1a

    .line 1685
    :cond_3e
    const/4 v12, 0x0

    .line 1686
    iput v12, v7, Lbig;->e:F

    .line 1687
    .line 1688
    :goto_1a
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 1689
    .line 1690
    .line 1691
    move-result v4

    .line 1692
    iput v4, v3, Lbim;->o:F

    .line 1693
    .line 1694
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 1695
    .line 1696
    .line 1697
    move-result v4

    .line 1698
    iput v4, v3, Lbim;->p:F

    .line 1699
    .line 1700
    goto/16 :goto_20

    .line 1701
    .line 1702
    :cond_3f
    const/4 v5, 0x0

    .line 1703
    iput-boolean v5, v3, Lbim;->l:Z

    .line 1704
    .line 1705
    const/16 v6, 0x3e8

    .line 1706
    .line 1707
    invoke-virtual {v4, v6}, Lbie;->d(I)V

    .line 1708
    .line 1709
    .line 1710
    invoke-virtual {v4}, Lbie;->a()F

    .line 1711
    .line 1712
    .line 1713
    move-result v5

    .line 1714
    invoke-virtual {v4}, Lbie;->b()F

    .line 1715
    .line 1716
    .line 1717
    move-result v4

    .line 1718
    iget-object v6, v3, Lbim;->q:Lbig;

    .line 1719
    .line 1720
    iget v7, v6, Lbig;->o:F

    .line 1721
    .line 1722
    iget v8, v3, Lbim;->b:I

    .line 1723
    .line 1724
    const/4 v11, -0x1

    .line 1725
    if-eq v8, v11, :cond_40

    .line 1726
    .line 1727
    iget v9, v3, Lbim;->e:F

    .line 1728
    .line 1729
    iget v11, v3, Lbim;->d:F

    .line 1730
    .line 1731
    iget-object v12, v3, Lbim;->m:[F

    .line 1732
    .line 1733
    move-object/from16 v31, v6

    .line 1734
    .line 1735
    move/from16 v33, v7

    .line 1736
    .line 1737
    move/from16 v32, v8

    .line 1738
    .line 1739
    move/from16 v34, v9

    .line 1740
    .line 1741
    move/from16 v35, v11

    .line 1742
    .line 1743
    move-object/from16 v36, v12

    .line 1744
    .line 1745
    invoke-virtual/range {v31 .. v36}, Lbig;->m(IFFF[F)V

    .line 1746
    .line 1747
    .line 1748
    const/16 v20, 0x1

    .line 1749
    .line 1750
    const/16 v21, 0x0

    .line 1751
    .line 1752
    goto :goto_1b

    .line 1753
    :cond_40
    move/from16 v33, v7

    .line 1754
    .line 1755
    invoke-virtual {v6}, Lbig;->getWidth()I

    .line 1756
    .line 1757
    .line 1758
    move-result v7

    .line 1759
    invoke-virtual {v6}, Lbig;->getHeight()I

    .line 1760
    .line 1761
    .line 1762
    move-result v8

    .line 1763
    invoke-static {v7, v8}, Ljava/lang/Math;->min(II)I

    .line 1764
    .line 1765
    .line 1766
    move-result v7

    .line 1767
    int-to-float v7, v7

    .line 1768
    iget-object v8, v3, Lbim;->m:[F

    .line 1769
    .line 1770
    iget v9, v3, Lbim;->k:F

    .line 1771
    .line 1772
    mul-float/2addr v9, v7

    .line 1773
    const/16 v20, 0x1

    .line 1774
    .line 1775
    aput v9, v8, v20

    .line 1776
    .line 1777
    iget v9, v3, Lbim;->j:F

    .line 1778
    .line 1779
    mul-float/2addr v7, v9

    .line 1780
    const/16 v21, 0x0

    .line 1781
    .line 1782
    aput v7, v8, v21

    .line 1783
    .line 1784
    :goto_1b
    iget-object v7, v3, Lbim;->m:[F

    .line 1785
    .line 1786
    aget v8, v7, v21

    .line 1787
    .line 1788
    aget v7, v7, v20

    .line 1789
    .line 1790
    iget v9, v3, Lbim;->j:F

    .line 1791
    .line 1792
    const/16 v17, 0x0

    .line 1793
    .line 1794
    cmpl-float v9, v9, v17

    .line 1795
    .line 1796
    if-eqz v9, :cond_41

    .line 1797
    .line 1798
    div-float/2addr v5, v8

    .line 1799
    goto :goto_1c

    .line 1800
    :cond_41
    div-float v5, v4, v7

    .line 1801
    .line 1802
    :goto_1c
    invoke-static {v5}, Ljava/lang/Float;->isNaN(F)Z

    .line 1803
    .line 1804
    .line 1805
    move-result v4

    .line 1806
    if-nez v4, :cond_42

    .line 1807
    .line 1808
    div-float v4, v5, v28

    .line 1809
    .line 1810
    add-float v7, v33, v4

    .line 1811
    .line 1812
    goto :goto_1d

    .line 1813
    :cond_42
    move/from16 v7, v33

    .line 1814
    .line 1815
    :goto_1d
    const/16 v17, 0x0

    .line 1816
    .line 1817
    cmpl-float v4, v7, v17

    .line 1818
    .line 1819
    if-eqz v4, :cond_49

    .line 1820
    .line 1821
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1822
    .line 1823
    cmpl-float v8, v7, v30

    .line 1824
    .line 1825
    if-eqz v8, :cond_49

    .line 1826
    .line 1827
    iget v8, v3, Lbim;->a:I

    .line 1828
    .line 1829
    const/4 v9, 0x3

    .line 1830
    if-eq v8, v9, :cond_49

    .line 1831
    .line 1832
    float-to-double v11, v7

    .line 1833
    cmpg-double v4, v11, v24

    .line 1834
    .line 1835
    if-gez v4, :cond_43

    .line 1836
    .line 1837
    const/4 v4, 0x0

    .line 1838
    goto :goto_1e

    .line 1839
    :cond_43
    const/high16 v4, 0x3f800000    # 1.0f

    .line 1840
    .line 1841
    :goto_1e
    const/4 v15, 0x6

    .line 1842
    if-ne v8, v15, :cond_45

    .line 1843
    .line 1844
    add-float v7, v33, v5

    .line 1845
    .line 1846
    const/16 v17, 0x0

    .line 1847
    .line 1848
    cmpg-float v4, v7, v17

    .line 1849
    .line 1850
    if-gez v4, :cond_44

    .line 1851
    .line 1852
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 1853
    .line 1854
    .line 1855
    move-result v4

    .line 1856
    move v5, v4

    .line 1857
    :cond_44
    const/high16 v4, 0x3f800000    # 1.0f

    .line 1858
    .line 1859
    :cond_45
    iget v7, v3, Lbim;->a:I

    .line 1860
    .line 1861
    const/4 v10, 0x7

    .line 1862
    if-ne v7, v10, :cond_47

    .line 1863
    .line 1864
    add-float v7, v33, v5

    .line 1865
    .line 1866
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1867
    .line 1868
    cmpl-float v4, v7, v30

    .line 1869
    .line 1870
    if-lez v4, :cond_46

    .line 1871
    .line 1872
    invoke-static {v5}, Ljava/lang/Math;->abs(F)F

    .line 1873
    .line 1874
    .line 1875
    move-result v4

    .line 1876
    neg-float v4, v4

    .line 1877
    move v5, v4

    .line 1878
    :cond_46
    const/4 v12, 0x0

    .line 1879
    goto :goto_1f

    .line 1880
    :cond_47
    move v12, v4

    .line 1881
    :goto_1f
    iget v3, v3, Lbim;->a:I

    .line 1882
    .line 1883
    invoke-virtual {v6, v3, v12, v5}, Lbig;->u(IFF)V

    .line 1884
    .line 1885
    .line 1886
    const/16 v17, 0x0

    .line 1887
    .line 1888
    cmpl-float v3, v33, v17

    .line 1889
    .line 1890
    if-lez v3, :cond_48

    .line 1891
    .line 1892
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1893
    .line 1894
    cmpg-float v3, v33, v30

    .line 1895
    .line 1896
    if-ltz v3, :cond_4c

    .line 1897
    .line 1898
    :cond_48
    const/4 v3, 0x4

    .line 1899
    invoke-virtual {v6, v3}, Lbig;->z(I)V

    .line 1900
    .line 1901
    .line 1902
    goto :goto_20

    .line 1903
    :cond_49
    const/4 v3, 0x4

    .line 1904
    const/high16 v30, 0x3f800000    # 1.0f

    .line 1905
    .line 1906
    if-lez v4, :cond_4a

    .line 1907
    .line 1908
    cmpg-float v4, v7, v30

    .line 1909
    .line 1910
    if-ltz v4, :cond_4c

    .line 1911
    .line 1912
    :cond_4a
    invoke-virtual {v6, v3}, Lbig;->z(I)V

    .line 1913
    .line 1914
    .line 1915
    goto :goto_20

    .line 1916
    :cond_4b
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 1917
    .line 1918
    .line 1919
    move-result v4

    .line 1920
    iput v4, v3, Lbim;->o:F

    .line 1921
    .line 1922
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 1923
    .line 1924
    .line 1925
    move-result v4

    .line 1926
    iput v4, v3, Lbim;->p:F

    .line 1927
    .line 1928
    const/4 v5, 0x0

    .line 1929
    iput-boolean v5, v3, Lbim;->l:Z

    .line 1930
    .line 1931
    :cond_4c
    :goto_20
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawX()F

    .line 1932
    .line 1933
    .line 1934
    move-result v3

    .line 1935
    iput v3, v2, Lbil;->n:F

    .line 1936
    .line 1937
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getRawY()F

    .line 1938
    .line 1939
    .line 1940
    move-result v3

    .line 1941
    iput v3, v2, Lbil;->o:F

    .line 1942
    .line 1943
    invoke-virtual {v1}, Landroid/view/MotionEvent;->getAction()I

    .line 1944
    .line 1945
    .line 1946
    move-result v1

    .line 1947
    const/4 v6, 0x1

    .line 1948
    if-ne v1, v6, :cond_4e

    .line 1949
    .line 1950
    iget-object v1, v2, Lbil;->p:Lbie;

    .line 1951
    .line 1952
    if-eqz v1, :cond_4e

    .line 1953
    .line 1954
    iget-object v3, v1, Lbie;->b:Landroid/view/VelocityTracker;

    .line 1955
    .line 1956
    if-eqz v3, :cond_4d

    .line 1957
    .line 1958
    invoke-virtual {v3}, Landroid/view/VelocityTracker;->recycle()V

    .line 1959
    .line 1960
    .line 1961
    const/4 v3, 0x0

    .line 1962
    iput-object v3, v1, Lbie;->b:Landroid/view/VelocityTracker;

    .line 1963
    .line 1964
    goto :goto_21

    .line 1965
    :cond_4d
    const/4 v3, 0x0

    .line 1966
    :goto_21
    iput-object v3, v2, Lbil;->p:Lbie;

    .line 1967
    .line 1968
    iget v1, v0, Lbig;->g:I

    .line 1969
    .line 1970
    const/4 v11, -0x1

    .line 1971
    if-eq v1, v11, :cond_4e

    .line 1972
    .line 1973
    invoke-virtual {v2, v0, v1}, Lbil;->k(Lbig;I)Z

    .line 1974
    .line 1975
    .line 1976
    :cond_4e
    :goto_22
    iget-object v1, v0, Lbig;->b:Lbil;

    .line 1977
    .line 1978
    iget-object v1, v1, Lbil;->b:Lbik;

    .line 1979
    .line 1980
    const/4 v3, 0x4

    .line 1981
    invoke-virtual {v1, v3}, Lbik;->b(I)Z

    .line 1982
    .line 1983
    .line 1984
    move-result v1

    .line 1985
    if-eqz v1, :cond_4f

    .line 1986
    .line 1987
    iget-object v0, v0, Lbig;->b:Lbil;

    .line 1988
    .line 1989
    iget-object v0, v0, Lbil;->b:Lbik;

    .line 1990
    .line 1991
    iget-object v0, v0, Lbik;->k:Lbim;

    .line 1992
    .line 1993
    iget-boolean v0, v0, Lbim;->l:Z

    .line 1994
    .line 1995
    goto :goto_23

    .line 1996
    :cond_4f
    move v0, v6

    .line 1997
    goto :goto_23

    .line 1998
    :cond_50
    invoke-super/range {p0 .. p1}, Landroidx/constraintlayout/widget/ConstraintLayout;->onTouchEvent(Landroid/view/MotionEvent;)Z

    .line 1999
    .line 2000
    .line 2001
    move-result v0

    .line 2002
    :goto_23
    return v0
.end method

.method public final onViewAdded(Landroid/view/View;)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Landroidx/constraintlayout/widget/ConstraintLayout;->onViewAdded(Landroid/view/View;)V

    .line 2
    .line 3
    .line 4
    instance-of v0, p1, Lbhz;

    .line 5
    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    check-cast p1, Lbhz;

    .line 9
    .line 10
    iget-object v0, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    new-instance v0, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 15
    .line 16
    invoke-direct {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 17
    .line 18
    .line 19
    iput-object v0, p0, Lbig;->z:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 20
    .line 21
    :cond_0
    invoke-virtual {v0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    const/4 p0, 0x0

    .line 25
    throw p0

    .line 26
    :cond_1
    return-void
.end method

.method public final p()V
    .locals 1

    .line 1
    iget-object v0, p0, Lbig;->L:Lbid;

    .line 2
    .line 3
    invoke-virtual {v0}, Lbid;->b()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lbig;->invalidate()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final q(F)V
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    cmpg-float v1, p1, v0

    .line 3
    .line 4
    const/high16 v2, 0x3f800000    # 1.0f

    .line 5
    .line 6
    if-ltz v1, :cond_0

    .line 7
    .line 8
    cmpl-float v3, p1, v2

    .line 9
    .line 10
    if-lez v3, :cond_1

    .line 11
    .line 12
    :cond_0
    const-string v3, "MotionLayout"

    .line 13
    .line 14
    const-string v4, "Warning! Progress is defined for values between 0.0 and 1.0 inclusive"

    .line 15
    .line 16
    invoke-static {v3, v4}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 17
    .line 18
    .line 19
    :cond_1
    invoke-virtual {p0}, Lbig;->isAttachedToWindow()Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-nez v3, :cond_3

    .line 24
    .line 25
    iget-object v0, p0, Lbig;->I:Lbif;

    .line 26
    .line 27
    if-nez v0, :cond_2

    .line 28
    .line 29
    new-instance v0, Lbif;

    .line 30
    .line 31
    invoke-direct {v0, p0}, Lbif;-><init>(Lbig;)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lbig;->I:Lbif;

    .line 35
    .line 36
    :cond_2
    iput p1, v0, Lbif;->a:F

    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_3
    const/4 v3, 0x4

    .line 40
    const/4 v4, 0x3

    .line 41
    if-gtz v1, :cond_5

    .line 42
    .line 43
    iget v1, p0, Lbig;->o:F

    .line 44
    .line 45
    cmpl-float v1, v1, v2

    .line 46
    .line 47
    if-nez v1, :cond_4

    .line 48
    .line 49
    iget v1, p0, Lbig;->g:I

    .line 50
    .line 51
    iget v2, p0, Lbig;->h:I

    .line 52
    .line 53
    if-ne v1, v2, :cond_4

    .line 54
    .line 55
    invoke-virtual {p0, v4}, Lbig;->z(I)V

    .line 56
    .line 57
    .line 58
    :cond_4
    iget v1, p0, Lbig;->f:I

    .line 59
    .line 60
    iput v1, p0, Lbig;->g:I

    .line 61
    .line 62
    iget v1, p0, Lbig;->o:F

    .line 63
    .line 64
    cmpl-float v0, v1, v0

    .line 65
    .line 66
    if-nez v0, :cond_8

    .line 67
    .line 68
    invoke-virtual {p0, v3}, Lbig;->z(I)V

    .line 69
    .line 70
    .line 71
    goto :goto_0

    .line 72
    :cond_5
    cmpl-float v1, p1, v2

    .line 73
    .line 74
    if-ltz v1, :cond_7

    .line 75
    .line 76
    iget v1, p0, Lbig;->o:F

    .line 77
    .line 78
    cmpl-float v0, v1, v0

    .line 79
    .line 80
    if-nez v0, :cond_6

    .line 81
    .line 82
    iget v0, p0, Lbig;->g:I

    .line 83
    .line 84
    iget v1, p0, Lbig;->f:I

    .line 85
    .line 86
    if-ne v0, v1, :cond_6

    .line 87
    .line 88
    invoke-virtual {p0, v4}, Lbig;->z(I)V

    .line 89
    .line 90
    .line 91
    :cond_6
    iget v0, p0, Lbig;->h:I

    .line 92
    .line 93
    iput v0, p0, Lbig;->g:I

    .line 94
    .line 95
    iget v0, p0, Lbig;->o:F

    .line 96
    .line 97
    cmpl-float v0, v0, v2

    .line 98
    .line 99
    if-nez v0, :cond_8

    .line 100
    .line 101
    invoke-virtual {p0, v3}, Lbig;->z(I)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_7
    const/4 v0, -0x1

    .line 106
    iput v0, p0, Lbig;->g:I

    .line 107
    .line 108
    invoke-virtual {p0, v4}, Lbig;->z(I)V

    .line 109
    .line 110
    .line 111
    :cond_8
    :goto_0
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 112
    .line 113
    if-eqz v0, :cond_9

    .line 114
    .line 115
    const/4 v0, 0x1

    .line 116
    iput-boolean v0, p0, Lbig;->ac:Z

    .line 117
    .line 118
    iput p1, p0, Lbig;->p:F

    .line 119
    .line 120
    iput p1, p0, Lbig;->n:F

    .line 121
    .line 122
    const-wide/16 v1, -0x1

    .line 123
    .line 124
    iput-wide v1, p0, Lbig;->ab:J

    .line 125
    .line 126
    iput-wide v1, p0, Lbig;->aa:J

    .line 127
    .line 128
    const/4 p1, 0x0

    .line 129
    iput-object p1, p0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 130
    .line 131
    iput-boolean v0, p0, Lbig;->q:Z

    .line 132
    .line 133
    invoke-virtual {p0}, Lbig;->invalidate()V

    .line 134
    .line 135
    .line 136
    :cond_9
    :goto_1
    return-void
.end method

.method protected final r(Lbik;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    iput-object p1, v0, Lbil;->b:Lbik;

    .line 4
    .line 5
    iget-object v1, v0, Lbil;->b:Lbik;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget-object v1, v1, Lbik;->k:Lbim;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget-boolean v0, v0, Lbil;->l:Z

    .line 14
    .line 15
    invoke-virtual {v1, v0}, Lbim;->c(Z)V

    .line 16
    .line 17
    .line 18
    :cond_0
    const/4 v0, 0x2

    .line 19
    invoke-virtual {p0, v0}, Lbig;->z(I)V

    .line 20
    .line 21
    .line 22
    iget v0, p0, Lbig;->g:I

    .line 23
    .line 24
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 25
    .line 26
    invoke-virtual {v1}, Lbil;->e()I

    .line 27
    .line 28
    .line 29
    move-result v1

    .line 30
    if-ne v0, v1, :cond_1

    .line 31
    .line 32
    const/high16 v0, 0x3f800000    # 1.0f

    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const/4 v0, 0x0

    .line 36
    :goto_0
    iput v0, p0, Lbig;->o:F

    .line 37
    .line 38
    iput v0, p0, Lbig;->n:F

    .line 39
    .line 40
    iput v0, p0, Lbig;->p:F

    .line 41
    .line 42
    const/4 v0, 0x1

    .line 43
    invoke-virtual {p1, v0}, Lbik;->b(I)Z

    .line 44
    .line 45
    .line 46
    move-result p1

    .line 47
    if-eqz p1, :cond_2

    .line 48
    .line 49
    const-wide/16 v0, -0x1

    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_2
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 53
    .line 54
    .line 55
    move-result-wide v0

    .line 56
    :goto_1
    iput-wide v0, p0, Lbig;->ab:J

    .line 57
    .line 58
    iget-object p1, p0, Lbig;->b:Lbil;

    .line 59
    .line 60
    invoke-virtual {p1}, Lbil;->f()I

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 65
    .line 66
    invoke-virtual {v0}, Lbil;->e()I

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    iget v1, p0, Lbig;->f:I

    .line 71
    .line 72
    if-ne p1, v1, :cond_3

    .line 73
    .line 74
    iget v1, p0, Lbig;->h:I

    .line 75
    .line 76
    if-eq v0, v1, :cond_4

    .line 77
    .line 78
    :cond_3
    iput p1, p0, Lbig;->f:I

    .line 79
    .line 80
    iput v0, p0, Lbig;->h:I

    .line 81
    .line 82
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 83
    .line 84
    invoke-virtual {v1, p1, v0}, Lbil;->j(II)V

    .line 85
    .line 86
    .line 87
    iget-object p1, p0, Lbig;->L:Lbid;

    .line 88
    .line 89
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 90
    .line 91
    iget v1, p0, Lbig;->f:I

    .line 92
    .line 93
    invoke-virtual {v0, v1}, Lbil;->m(I)Lbjd;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 98
    .line 99
    iget v2, p0, Lbig;->h:I

    .line 100
    .line 101
    invoke-virtual {v1, v2}, Lbil;->m(I)Lbjd;

    .line 102
    .line 103
    .line 104
    move-result-object v1

    .line 105
    invoke-virtual {p1, v0, v1}, Lbid;->f(Lbjd;Lbjd;)V

    .line 106
    .line 107
    .line 108
    iget v0, p0, Lbig;->f:I

    .line 109
    .line 110
    iget v1, p0, Lbig;->h:I

    .line 111
    .line 112
    invoke-virtual {p1, v0, v1}, Lbid;->c(II)V

    .line 113
    .line 114
    .line 115
    invoke-virtual {p1}, Lbid;->b()V

    .line 116
    .line 117
    .line 118
    invoke-virtual {p0}, Lbig;->p()V

    .line 119
    .line 120
    .line 121
    :cond_4
    return-void
.end method

.method public final requestLayout()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lbig;->A:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Lbig;->g:I

    .line 6
    .line 7
    const/4 v1, -0x1

    .line 8
    if-ne v0, v1, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, v0, Lbil;->b:Lbik;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget v0, v0, Lbik;->p:I

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    const/4 v1, 0x2

    .line 23
    if-ne v0, v1, :cond_0

    .line 24
    .line 25
    invoke-virtual {p0}, Lbig;->getChildCount()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    const/4 v1, 0x0

    .line 30
    :goto_0
    if-ge v1, v0, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0, v1}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    iget-object v3, p0, Lbig;->l:Ljava/util/HashMap;

    .line 37
    .line 38
    invoke-virtual {v3, v2}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lbhy;

    .line 43
    .line 44
    const/4 v3, 0x1

    .line 45
    iput-boolean v3, v2, Lbhy;->d:Z

    .line 46
    .line 47
    add-int/lit8 v1, v1, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    invoke-super {p0}, Landroidx/constraintlayout/widget/ConstraintLayout;->requestLayout()V

    .line 51
    .line 52
    .line 53
    :cond_1
    return-void
.end method

.method public final s(II)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lbig;->isAttachedToWindow()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lbig;->I:Lbif;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lbif;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lbif;-><init>(Lbig;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lbig;->I:Lbif;

    .line 17
    .line 18
    :cond_0
    iput p1, v0, Lbif;->c:I

    .line 19
    .line 20
    iput p2, v0, Lbif;->d:I

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_1
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    iput p1, p0, Lbig;->f:I

    .line 28
    .line 29
    iput p2, p0, Lbig;->h:I

    .line 30
    .line 31
    invoke-virtual {v0, p1, p2}, Lbil;->j(II)V

    .line 32
    .line 33
    .line 34
    iget-object v0, p0, Lbig;->L:Lbid;

    .line 35
    .line 36
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 37
    .line 38
    invoke-virtual {v1, p1}, Lbil;->m(I)Lbjd;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 43
    .line 44
    invoke-virtual {v1, p2}, Lbil;->m(I)Lbjd;

    .line 45
    .line 46
    .line 47
    move-result-object p2

    .line 48
    invoke-virtual {v0, p1, p2}, Lbid;->f(Lbjd;Lbjd;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0}, Lbig;->p()V

    .line 52
    .line 53
    .line 54
    const/4 p1, 0x0

    .line 55
    iput p1, p0, Lbig;->o:F

    .line 56
    .line 57
    invoke-virtual {p0, p1}, Lbig;->i(F)V

    .line 58
    .line 59
    .line 60
    :cond_2
    :goto_0
    return-void
.end method

.method public final t(Landroid/view/View;Landroid/view/View;II)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lbil;->b:Lbik;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lbik;->k:Lbim;

    .line 10
    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    iget p0, p0, Lbim;->v:I

    .line 14
    .line 15
    and-int/lit8 p0, p0, 0x2

    .line 16
    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lbig;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Ljava/lang/StringBuilder;

    .line 6
    .line 7
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 8
    .line 9
    .line 10
    iget v2, p0, Lbig;->f:I

    .line 11
    .line 12
    invoke-static {v0, v2}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 17
    .line 18
    .line 19
    const-string v2, "->"

    .line 20
    .line 21
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 22
    .line 23
    .line 24
    iget v2, p0, Lbig;->h:I

    .line 25
    .line 26
    invoke-static {v0, v2}, Lbhi;->c(Landroid/content/Context;I)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 31
    .line 32
    .line 33
    const-string v0, " (pos:"

    .line 34
    .line 35
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    iget v0, p0, Lbig;->o:F

    .line 39
    .line 40
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    const-string v0, " Dpos/Dt:"

    .line 44
    .line 45
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 46
    .line 47
    .line 48
    iget p0, p0, Lbig;->e:F

    .line 49
    .line 50
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    return-object p0
.end method

.method public final u(IFF)V
    .locals 12

    .line 1
    move v3, p3

    .line 2
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 3
    .line 4
    if-eqz v1, :cond_9

    .line 5
    .line 6
    iget v1, p0, Lbig;->o:F

    .line 7
    .line 8
    cmpl-float v1, v1, p2

    .line 9
    .line 10
    if-eqz v1, :cond_9

    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    iput-boolean v1, p0, Lbig;->ae:Z

    .line 14
    .line 15
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 16
    .line 17
    .line 18
    move-result-wide v4

    .line 19
    iput-wide v4, p0, Lbig;->aa:J

    .line 20
    .line 21
    iget-object v4, p0, Lbig;->b:Lbil;

    .line 22
    .line 23
    invoke-virtual {v4}, Lbil;->d()I

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    int-to-float v4, v4

    .line 28
    const/high16 v5, 0x447a0000    # 1000.0f

    .line 29
    .line 30
    div-float/2addr v4, v5

    .line 31
    iput v4, p0, Lbig;->m:F

    .line 32
    .line 33
    iput p2, p0, Lbig;->p:F

    .line 34
    .line 35
    iput-boolean v1, p0, Lbig;->q:Z

    .line 36
    .line 37
    const/4 v5, 0x7

    .line 38
    const/4 v6, 0x6

    .line 39
    const/4 v7, 0x2

    .line 40
    const/high16 v8, 0x3f800000    # 1.0f

    .line 41
    .line 42
    const/4 v9, 0x0

    .line 43
    if-eqz p1, :cond_4

    .line 44
    .line 45
    if-eq p1, v1, :cond_4

    .line 46
    .line 47
    if-eq p1, v7, :cond_4

    .line 48
    .line 49
    const/4 v10, 0x4

    .line 50
    if-eq p1, v10, :cond_3

    .line 51
    .line 52
    const/4 v10, 0x5

    .line 53
    if-eq p1, v10, :cond_0

    .line 54
    .line 55
    if-eq p1, v6, :cond_4

    .line 56
    .line 57
    if-eq p1, v5, :cond_4

    .line 58
    .line 59
    goto/16 :goto_3

    .line 60
    .line 61
    :cond_0
    iget v0, p0, Lbig;->o:F

    .line 62
    .line 63
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 64
    .line 65
    invoke-virtual {v1}, Lbil;->a()F

    .line 66
    .line 67
    .line 68
    move-result v1

    .line 69
    cmpl-float v4, v3, v9

    .line 70
    .line 71
    const/high16 v5, 0x40000000    # 2.0f

    .line 72
    .line 73
    if-lez v4, :cond_1

    .line 74
    .line 75
    div-float v4, v3, v1

    .line 76
    .line 77
    mul-float v6, v3, v4

    .line 78
    .line 79
    mul-float/2addr v1, v4

    .line 80
    mul-float/2addr v1, v4

    .line 81
    div-float/2addr v1, v5

    .line 82
    sub-float/2addr v6, v1

    .line 83
    add-float/2addr v0, v6

    .line 84
    cmpl-float v0, v0, v8

    .line 85
    .line 86
    if-lez v0, :cond_2

    .line 87
    .line 88
    goto :goto_0

    .line 89
    :cond_1
    neg-float v4, v3

    .line 90
    div-float/2addr v4, v1

    .line 91
    mul-float v6, v3, v4

    .line 92
    .line 93
    mul-float/2addr v1, v4

    .line 94
    mul-float/2addr v1, v4

    .line 95
    div-float/2addr v1, v5

    .line 96
    add-float/2addr v6, v1

    .line 97
    add-float/2addr v0, v6

    .line 98
    cmpg-float v0, v0, v9

    .line 99
    .line 100
    if-gez v0, :cond_2

    .line 101
    .line 102
    :goto_0
    iget-object v0, p0, Lbig;->ag:Lbib;

    .line 103
    .line 104
    iget v1, p0, Lbig;->o:F

    .line 105
    .line 106
    iget-object v2, p0, Lbig;->b:Lbil;

    .line 107
    .line 108
    invoke-virtual {v2}, Lbil;->a()F

    .line 109
    .line 110
    .line 111
    move-result v2

    .line 112
    invoke-virtual {v0, p3, v1, v2}, Lbib;->b(FFF)V

    .line 113
    .line 114
    .line 115
    iput-object v0, p0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 116
    .line 117
    goto/16 :goto_3

    .line 118
    .line 119
    :cond_2
    iget-object v0, p0, Lbig;->af:Lbfs;

    .line 120
    .line 121
    iget v1, p0, Lbig;->o:F

    .line 122
    .line 123
    iget v4, p0, Lbig;->m:F

    .line 124
    .line 125
    iget-object v5, p0, Lbig;->b:Lbil;

    .line 126
    .line 127
    invoke-virtual {v5}, Lbil;->a()F

    .line 128
    .line 129
    .line 130
    move-result v5

    .line 131
    iget-object v6, p0, Lbig;->b:Lbil;

    .line 132
    .line 133
    invoke-virtual {v6}, Lbil;->b()F

    .line 134
    .line 135
    .line 136
    move-result v6

    .line 137
    move v2, p2

    .line 138
    invoke-virtual/range {v0 .. v6}, Lbfs;->b(FFFFFF)V

    .line 139
    .line 140
    .line 141
    iput v9, p0, Lbig;->e:F

    .line 142
    .line 143
    iput p2, p0, Lbig;->p:F

    .line 144
    .line 145
    iput-object v0, p0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 146
    .line 147
    goto/16 :goto_3

    .line 148
    .line 149
    :cond_3
    iget-object v0, p0, Lbig;->ag:Lbib;

    .line 150
    .line 151
    iget v1, p0, Lbig;->o:F

    .line 152
    .line 153
    iget-object v2, p0, Lbig;->b:Lbil;

    .line 154
    .line 155
    invoke-virtual {v2}, Lbil;->a()F

    .line 156
    .line 157
    .line 158
    move-result v2

    .line 159
    invoke-virtual {v0, p3, v1, v2}, Lbib;->b(FFF)V

    .line 160
    .line 161
    .line 162
    iput-object v0, p0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 163
    .line 164
    goto/16 :goto_3

    .line 165
    .line 166
    :cond_4
    if-eq p1, v1, :cond_6

    .line 167
    .line 168
    if-eq p1, v5, :cond_6

    .line 169
    .line 170
    if-eq p1, v7, :cond_5

    .line 171
    .line 172
    if-eq p1, v6, :cond_5

    .line 173
    .line 174
    move v2, p2

    .line 175
    goto :goto_1

    .line 176
    :cond_5
    move v2, v8

    .line 177
    goto :goto_1

    .line 178
    :cond_6
    move v2, v9

    .line 179
    :goto_1
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 180
    .line 181
    iget-object v1, v0, Lbil;->b:Lbik;

    .line 182
    .line 183
    if-eqz v1, :cond_8

    .line 184
    .line 185
    iget-object v1, v1, Lbik;->k:Lbim;

    .line 186
    .line 187
    if-eqz v1, :cond_8

    .line 188
    .line 189
    iget v5, v1, Lbim;->C:I

    .line 190
    .line 191
    if-eqz v5, :cond_8

    .line 192
    .line 193
    iget-object v0, p0, Lbig;->af:Lbfs;

    .line 194
    .line 195
    iget v3, p0, Lbig;->o:F

    .line 196
    .line 197
    iget v4, v1, Lbim;->y:F

    .line 198
    .line 199
    iget v5, v1, Lbim;->z:F

    .line 200
    .line 201
    iget v6, v1, Lbim;->x:F

    .line 202
    .line 203
    iget v7, v1, Lbim;->A:F

    .line 204
    .line 205
    iget v1, v1, Lbim;->B:I

    .line 206
    .line 207
    iget-object v8, v0, Lbfs;->a:Lbem;

    .line 208
    .line 209
    if-nez v8, :cond_7

    .line 210
    .line 211
    new-instance v8, Lbem;

    .line 212
    .line 213
    invoke-direct {v8}, Lbem;-><init>()V

    .line 214
    .line 215
    .line 216
    iput-object v8, v0, Lbfs;->a:Lbem;

    .line 217
    .line 218
    :cond_7
    iget-object v8, v0, Lbfs;->a:Lbem;

    .line 219
    .line 220
    iput-object v8, v0, Lbfs;->b:Lbeo;

    .line 221
    .line 222
    float-to-double v10, v2

    .line 223
    iput-wide v10, v8, Lbem;->c:D

    .line 224
    .line 225
    float-to-double v10, v6

    .line 226
    iput-wide v10, v8, Lbem;->a:D

    .line 227
    .line 228
    iput v3, v8, Lbem;->e:F

    .line 229
    .line 230
    float-to-double v5, v5

    .line 231
    iput-wide v5, v8, Lbem;->b:D

    .line 232
    .line 233
    iput v4, v8, Lbem;->f:F

    .line 234
    .line 235
    iput v7, v8, Lbem;->g:F

    .line 236
    .line 237
    iput v1, v8, Lbem;->h:I

    .line 238
    .line 239
    iput v9, v8, Lbem;->d:F

    .line 240
    .line 241
    goto :goto_2

    .line 242
    :cond_8
    move-object v1, v0

    .line 243
    iget-object v0, p0, Lbig;->af:Lbfs;

    .line 244
    .line 245
    move-object v5, v1

    .line 246
    iget v1, p0, Lbig;->o:F

    .line 247
    .line 248
    invoke-virtual {v5}, Lbil;->a()F

    .line 249
    .line 250
    .line 251
    move-result v5

    .line 252
    iget-object v6, p0, Lbig;->b:Lbil;

    .line 253
    .line 254
    invoke-virtual {v6}, Lbil;->b()F

    .line 255
    .line 256
    .line 257
    move-result v6

    .line 258
    invoke-virtual/range {v0 .. v6}, Lbfs;->b(FFFFFF)V

    .line 259
    .line 260
    .line 261
    :goto_2
    iput v2, p0, Lbig;->p:F

    .line 262
    .line 263
    iget-object v0, p0, Lbig;->af:Lbfs;

    .line 264
    .line 265
    iput-object v0, p0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 266
    .line 267
    :goto_3
    const/4 v0, 0x0

    .line 268
    iput-boolean v0, p0, Lbig;->ac:Z

    .line 269
    .line 270
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 271
    .line 272
    .line 273
    move-result-wide v0

    .line 274
    iput-wide v0, p0, Lbig;->aa:J

    .line 275
    .line 276
    invoke-virtual {p0}, Lbig;->invalidate()V

    .line 277
    .line 278
    .line 279
    :cond_9
    return-void
.end method

.method public final v()V
    .locals 1

    .line 1
    const/high16 v0, 0x3f800000    # 1.0f

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lbig;->i(F)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lbig;->J:Ljava/lang/Runnable;

    .line 8
    .line 9
    return-void
.end method

.method public final w(I)V
    .locals 14

    .line 1
    invoke-virtual {p0}, Lbig;->isAttachedToWindow()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_1

    .line 6
    .line 7
    iget-object v0, p0, Lbig;->I:Lbif;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lbif;

    .line 12
    .line 13
    invoke-direct {v0, p0}, Lbif;-><init>(Lbig;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lbig;->I:Lbif;

    .line 17
    .line 18
    :cond_0
    iput p1, v0, Lbif;->d:I

    .line 19
    .line 20
    return-void

    .line 21
    :cond_1
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 22
    .line 23
    const/4 v1, -0x1

    .line 24
    const/4 v2, 0x0

    .line 25
    if-eqz v0, :cond_5

    .line 26
    .line 27
    iget-object v0, v0, Lbil;->q:Laejl;

    .line 28
    .line 29
    if-eqz v0, :cond_5

    .line 30
    .line 31
    iget v3, p0, Lbig;->g:I

    .line 32
    .line 33
    iget-object v0, v0, Laejl;->b:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v0, Landroid/util/SparseArray;

    .line 36
    .line 37
    invoke-virtual {v0, p1}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    check-cast v0, Ljyx;

    .line 42
    .line 43
    if-nez v0, :cond_2

    .line 44
    .line 45
    move v3, p1

    .line 46
    goto :goto_1

    .line 47
    :cond_2
    iget v4, v0, Ljyx;->b:I

    .line 48
    .line 49
    if-eq v4, v3, :cond_4

    .line 50
    .line 51
    iget-object v4, v0, Ljyx;->c:Ljava/lang/Object;

    .line 52
    .line 53
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 54
    .line 55
    .line 56
    move-result v5

    .line 57
    move v6, v2

    .line 58
    :goto_0
    if-ge v6, v5, :cond_3

    .line 59
    .line 60
    invoke-interface {v4, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    move-result-object v7

    .line 64
    check-cast v7, Lwlf;

    .line 65
    .line 66
    iget v7, v7, Lwlf;->c:I

    .line 67
    .line 68
    add-int/lit8 v6, v6, 0x1

    .line 69
    .line 70
    if-eq v3, v7, :cond_4

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_3
    iget v3, v0, Ljyx;->b:I

    .line 74
    .line 75
    :cond_4
    :goto_1
    if-eq v3, v1, :cond_5

    .line 76
    .line 77
    move p1, v3

    .line 78
    :cond_5
    iget v0, p0, Lbig;->g:I

    .line 79
    .line 80
    if-eq v0, p1, :cond_10

    .line 81
    .line 82
    iget v3, p0, Lbig;->f:I

    .line 83
    .line 84
    const/4 v4, 0x0

    .line 85
    if-ne v3, p1, :cond_6

    .line 86
    .line 87
    invoke-virtual {p0, v4}, Lbig;->i(F)V

    .line 88
    .line 89
    .line 90
    return-void

    .line 91
    :cond_6
    iget v3, p0, Lbig;->h:I

    .line 92
    .line 93
    const/high16 v5, 0x3f800000    # 1.0f

    .line 94
    .line 95
    if-ne v3, p1, :cond_7

    .line 96
    .line 97
    invoke-virtual {p0, v5}, Lbig;->i(F)V

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :cond_7
    iput p1, p0, Lbig;->h:I

    .line 102
    .line 103
    if-eq v0, v1, :cond_8

    .line 104
    .line 105
    invoke-virtual {p0, v0, p1}, Lbig;->s(II)V

    .line 106
    .line 107
    .line 108
    invoke-virtual {p0, v5}, Lbig;->i(F)V

    .line 109
    .line 110
    .line 111
    iput v4, p0, Lbig;->o:F

    .line 112
    .line 113
    invoke-virtual {p0}, Lbig;->v()V

    .line 114
    .line 115
    .line 116
    return-void

    .line 117
    :cond_8
    iput-boolean v2, p0, Lbig;->ae:Z

    .line 118
    .line 119
    iput v5, p0, Lbig;->p:F

    .line 120
    .line 121
    iput v4, p0, Lbig;->n:F

    .line 122
    .line 123
    iput v4, p0, Lbig;->o:F

    .line 124
    .line 125
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 126
    .line 127
    .line 128
    move-result-wide v6

    .line 129
    iput-wide v6, p0, Lbig;->ab:J

    .line 130
    .line 131
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 132
    .line 133
    .line 134
    move-result-wide v6

    .line 135
    iput-wide v6, p0, Lbig;->aa:J

    .line 136
    .line 137
    iput-boolean v2, p0, Lbig;->ac:Z

    .line 138
    .line 139
    const/4 v0, 0x0

    .line 140
    iput-object v0, p0, Lbig;->c:Landroid/view/animation/Interpolator;

    .line 141
    .line 142
    iget-object v3, p0, Lbig;->b:Lbil;

    .line 143
    .line 144
    invoke-virtual {v3}, Lbil;->d()I

    .line 145
    .line 146
    .line 147
    move-result v3

    .line 148
    int-to-float v3, v3

    .line 149
    const/high16 v6, 0x447a0000    # 1000.0f

    .line 150
    .line 151
    div-float/2addr v3, v6

    .line 152
    iput v3, p0, Lbig;->m:F

    .line 153
    .line 154
    iput v1, p0, Lbig;->f:I

    .line 155
    .line 156
    iget-object v3, p0, Lbig;->b:Lbil;

    .line 157
    .line 158
    iget v6, p0, Lbig;->h:I

    .line 159
    .line 160
    invoke-virtual {v3, v1, v6}, Lbil;->j(II)V

    .line 161
    .line 162
    .line 163
    new-instance v1, Landroid/util/SparseArray;

    .line 164
    .line 165
    invoke-direct {v1}, Landroid/util/SparseArray;-><init>()V

    .line 166
    .line 167
    .line 168
    invoke-virtual {p0}, Lbig;->getChildCount()I

    .line 169
    .line 170
    .line 171
    move-result v3

    .line 172
    iget-object v6, p0, Lbig;->l:Ljava/util/HashMap;

    .line 173
    .line 174
    invoke-virtual {v6}, Ljava/util/HashMap;->clear()V

    .line 175
    .line 176
    .line 177
    move v7, v2

    .line 178
    :goto_2
    if-ge v7, v3, :cond_9

    .line 179
    .line 180
    invoke-virtual {p0, v7}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 181
    .line 182
    .line 183
    move-result-object v8

    .line 184
    new-instance v9, Lbhy;

    .line 185
    .line 186
    invoke-direct {v9, v8}, Lbhy;-><init>(Landroid/view/View;)V

    .line 187
    .line 188
    .line 189
    invoke-virtual {v6, v8, v9}, Ljava/util/HashMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 190
    .line 191
    .line 192
    invoke-virtual {v8}, Landroid/view/View;->getId()I

    .line 193
    .line 194
    .line 195
    move-result v9

    .line 196
    invoke-virtual {v6, v8}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v8

    .line 200
    check-cast v8, Lbhy;

    .line 201
    .line 202
    invoke-virtual {v1, v9, v8}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 203
    .line 204
    .line 205
    add-int/lit8 v7, v7, 0x1

    .line 206
    .line 207
    goto :goto_2

    .line 208
    :cond_9
    const/4 v1, 0x1

    .line 209
    iput-boolean v1, p0, Lbig;->q:Z

    .line 210
    .line 211
    iget-object v7, p0, Lbig;->L:Lbid;

    .line 212
    .line 213
    iget-object v8, p0, Lbig;->b:Lbil;

    .line 214
    .line 215
    invoke-virtual {v8, p1}, Lbil;->m(I)Lbjd;

    .line 216
    .line 217
    .line 218
    move-result-object p1

    .line 219
    invoke-virtual {v7, v0, p1}, Lbid;->f(Lbjd;Lbjd;)V

    .line 220
    .line 221
    .line 222
    invoke-virtual {p0}, Lbig;->p()V

    .line 223
    .line 224
    .line 225
    invoke-virtual {v7}, Lbid;->a()V

    .line 226
    .line 227
    .line 228
    invoke-virtual {p0}, Lbig;->getChildCount()I

    .line 229
    .line 230
    .line 231
    move-result p1

    .line 232
    move v0, v2

    .line 233
    :goto_3
    if-ge v0, p1, :cond_b

    .line 234
    .line 235
    invoke-virtual {p0, v0}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 236
    .line 237
    .line 238
    move-result-object v7

    .line 239
    invoke-virtual {v6, v7}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v8

    .line 243
    check-cast v8, Lbhy;

    .line 244
    .line 245
    if-eqz v8, :cond_a

    .line 246
    .line 247
    iget-object v9, v8, Lbhy;->e:Lbih;

    .line 248
    .line 249
    iput v4, v9, Lbih;->d:F

    .line 250
    .line 251
    iput v4, v9, Lbih;->e:F

    .line 252
    .line 253
    invoke-virtual {v7}, Landroid/view/View;->getX()F

    .line 254
    .line 255
    .line 256
    move-result v10

    .line 257
    invoke-virtual {v7}, Landroid/view/View;->getY()F

    .line 258
    .line 259
    .line 260
    move-result v11

    .line 261
    invoke-virtual {v7}, Landroid/view/View;->getWidth()I

    .line 262
    .line 263
    .line 264
    move-result v12

    .line 265
    int-to-float v12, v12

    .line 266
    invoke-virtual {v7}, Landroid/view/View;->getHeight()I

    .line 267
    .line 268
    .line 269
    move-result v13

    .line 270
    int-to-float v13, v13

    .line 271
    invoke-virtual {v9, v10, v11, v12, v13}, Lbih;->c(FFFF)V

    .line 272
    .line 273
    .line 274
    iget-object v8, v8, Lbhy;->g:Lbhx;

    .line 275
    .line 276
    invoke-virtual {v8, v7}, Lbhx;->b(Landroid/view/View;)V

    .line 277
    .line 278
    .line 279
    :cond_a
    add-int/lit8 v0, v0, 0x1

    .line 280
    .line 281
    goto :goto_3

    .line 282
    :cond_b
    invoke-virtual {p0}, Lbig;->getWidth()I

    .line 283
    .line 284
    .line 285
    move-result p1

    .line 286
    invoke-virtual {p0}, Lbig;->getHeight()I

    .line 287
    .line 288
    .line 289
    move-result v0

    .line 290
    move v7, v2

    .line 291
    :goto_4
    if-ge v7, v3, :cond_d

    .line 292
    .line 293
    invoke-virtual {p0, v7}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 294
    .line 295
    .line 296
    move-result-object v8

    .line 297
    invoke-virtual {v6, v8}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 298
    .line 299
    .line 300
    move-result-object v8

    .line 301
    check-cast v8, Lbhy;

    .line 302
    .line 303
    if-eqz v8, :cond_c

    .line 304
    .line 305
    iget-object v9, p0, Lbig;->b:Lbil;

    .line 306
    .line 307
    invoke-virtual {v9, v8}, Lbil;->h(Lbhy;)V

    .line 308
    .line 309
    .line 310
    invoke-static {}, Ljava/lang/System;->nanoTime()J

    .line 311
    .line 312
    .line 313
    move-result-wide v9

    .line 314
    invoke-virtual {v8, p1, v0, v9, v10}, Lbhy;->i(IIJ)V

    .line 315
    .line 316
    .line 317
    :cond_c
    add-int/lit8 v7, v7, 0x1

    .line 318
    .line 319
    goto :goto_4

    .line 320
    :cond_d
    iget-object p1, p0, Lbig;->b:Lbil;

    .line 321
    .line 322
    invoke-virtual {p1}, Lbil;->c()F

    .line 323
    .line 324
    .line 325
    move-result p1

    .line 326
    cmpl-float v0, p1, v4

    .line 327
    .line 328
    if-eqz v0, :cond_f

    .line 329
    .line 330
    const v0, -0x800001

    .line 331
    .line 332
    .line 333
    const v7, 0x7f7fffff    # Float.MAX_VALUE

    .line 334
    .line 335
    .line 336
    move v8, v2

    .line 337
    :goto_5
    if-ge v8, v3, :cond_e

    .line 338
    .line 339
    invoke-virtual {p0, v8}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 340
    .line 341
    .line 342
    move-result-object v9

    .line 343
    invoke-virtual {v6, v9}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 344
    .line 345
    .line 346
    move-result-object v9

    .line 347
    check-cast v9, Lbhy;

    .line 348
    .line 349
    invoke-virtual {v9}, Lbhy;->b()F

    .line 350
    .line 351
    .line 352
    move-result v10

    .line 353
    invoke-virtual {v9}, Lbhy;->c()F

    .line 354
    .line 355
    .line 356
    move-result v9

    .line 357
    add-float/2addr v9, v10

    .line 358
    invoke-static {v7, v9}, Ljava/lang/Math;->min(FF)F

    .line 359
    .line 360
    .line 361
    move-result v7

    .line 362
    invoke-static {v0, v9}, Ljava/lang/Math;->max(FF)F

    .line 363
    .line 364
    .line 365
    move-result v0

    .line 366
    add-int/lit8 v8, v8, 0x1

    .line 367
    .line 368
    goto :goto_5

    .line 369
    :cond_e
    :goto_6
    if-ge v2, v3, :cond_f

    .line 370
    .line 371
    invoke-virtual {p0, v2}, Lbig;->getChildAt(I)Landroid/view/View;

    .line 372
    .line 373
    .line 374
    move-result-object v8

    .line 375
    invoke-virtual {v6, v8}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 376
    .line 377
    .line 378
    move-result-object v8

    .line 379
    check-cast v8, Lbhy;

    .line 380
    .line 381
    invoke-virtual {v8}, Lbhy;->b()F

    .line 382
    .line 383
    .line 384
    move-result v9

    .line 385
    invoke-virtual {v8}, Lbhy;->c()F

    .line 386
    .line 387
    .line 388
    move-result v10

    .line 389
    sub-float v11, v5, p1

    .line 390
    .line 391
    div-float v11, v5, v11

    .line 392
    .line 393
    iput v11, v8, Lbhy;->m:F

    .line 394
    .line 395
    add-float/2addr v9, v10

    .line 396
    sub-float/2addr v9, v7

    .line 397
    mul-float/2addr v9, p1

    .line 398
    sub-float v10, v0, v7

    .line 399
    .line 400
    div-float/2addr v9, v10

    .line 401
    sub-float v9, p1, v9

    .line 402
    .line 403
    iput v9, v8, Lbhy;->l:F

    .line 404
    .line 405
    add-int/lit8 v2, v2, 0x1

    .line 406
    .line 407
    goto :goto_6

    .line 408
    :cond_f
    iput v4, p0, Lbig;->n:F

    .line 409
    .line 410
    iput v4, p0, Lbig;->o:F

    .line 411
    .line 412
    iput-boolean v1, p0, Lbig;->q:Z

    .line 413
    .line 414
    invoke-virtual {p0}, Lbig;->invalidate()V

    .line 415
    .line 416
    .line 417
    :cond_10
    return-void
.end method

.method public final x(ILbjd;)V
    .locals 4

    .line 1
    iget-object v0, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lbil;->e:Landroid/util/SparseArray;

    .line 6
    .line 7
    invoke-virtual {v0, p1, p2}, Landroid/util/SparseArray;->put(ILjava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lbig;->L:Lbid;

    .line 11
    .line 12
    iget-object v1, p0, Lbig;->b:Lbil;

    .line 13
    .line 14
    iget v2, p0, Lbig;->f:I

    .line 15
    .line 16
    invoke-virtual {v1, v2}, Lbil;->m(I)Lbjd;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    iget-object v2, p0, Lbig;->b:Lbil;

    .line 21
    .line 22
    iget v3, p0, Lbig;->h:I

    .line 23
    .line 24
    invoke-virtual {v2, v3}, Lbil;->m(I)Lbjd;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {v0, v1, v2}, Lbid;->f(Lbjd;Lbjd;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0}, Lbig;->p()V

    .line 32
    .line 33
    .line 34
    iget v0, p0, Lbig;->g:I

    .line 35
    .line 36
    if-ne v0, p1, :cond_1

    .line 37
    .line 38
    invoke-virtual {p2, p0}, Lbjd;->g(Landroidx/constraintlayout/widget/ConstraintLayout;)V

    .line 39
    .line 40
    .line 41
    :cond_1
    return-void
.end method

.method public final varargs y(I[Landroid/view/View;)V
    .locals 11

    .line 1
    iget-object p0, p0, Lbig;->b:Lbil;

    .line 2
    .line 3
    if-eqz p0, :cond_7

    .line 4
    .line 5
    new-instance v0, Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v2, p0, Lbil;->m:Lbip;

    .line 11
    .line 12
    iget-object p0, v2, Lbip;->b:Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 15
    .line 16
    .line 17
    move-result v7

    .line 18
    const/4 v8, 0x0

    .line 19
    const/4 v1, 0x0

    .line 20
    move v9, v8

    .line 21
    :goto_0
    if-ge v9, v7, :cond_6

    .line 22
    .line 23
    invoke-interface {p0, v9}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Lbio;

    .line 28
    .line 29
    iget v4, v3, Lbio;->a:I

    .line 30
    .line 31
    if-ne v4, p1, :cond_5

    .line 32
    .line 33
    aget-object v1, p2, v8

    .line 34
    .line 35
    invoke-virtual {v3, v1}, Lbio;->b(Landroid/view/View;)Z

    .line 36
    .line 37
    .line 38
    move-result v4

    .line 39
    if-eqz v4, :cond_0

    .line 40
    .line 41
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    :cond_0
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    if-nez v1, :cond_4

    .line 49
    .line 50
    new-array v1, v8, [Landroid/view/View;

    .line 51
    .line 52
    invoke-virtual {v0, v1}, Ljava/util/ArrayList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v1

    .line 56
    move-object v6, v1

    .line 57
    check-cast v6, [Landroid/view/View;

    .line 58
    .line 59
    move-object v1, v3

    .line 60
    iget-object v3, v2, Lbip;->a:Lbig;

    .line 61
    .line 62
    iget v4, v3, Lbig;->g:I

    .line 63
    .line 64
    iget v5, v1, Lbio;->c:I

    .line 65
    .line 66
    const/4 v10, 0x2

    .line 67
    if-eq v5, v10, :cond_2

    .line 68
    .line 69
    const/4 v5, -0x1

    .line 70
    if-ne v4, v5, :cond_1

    .line 71
    .line 72
    iget-object v4, v2, Lbip;->d:Ljava/lang/String;

    .line 73
    .line 74
    invoke-virtual {v3}, Lbig;->toString()Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    const-string v5, "No support for ViewTransition within transition yet. Currently: "

    .line 79
    .line 80
    invoke-virtual {v5, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    invoke-static {v4, v3}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_1
    invoke-virtual {v3, v4}, Lbig;->c(I)Lbjd;

    .line 89
    .line 90
    .line 91
    move-result-object v5

    .line 92
    if-eqz v5, :cond_3

    .line 93
    .line 94
    invoke-virtual/range {v1 .. v6}, Lbio;->a(Lbip;Lbig;ILbjd;[Landroid/view/View;)V

    .line 95
    .line 96
    .line 97
    goto :goto_1

    .line 98
    :cond_2
    const/4 v5, 0x0

    .line 99
    invoke-virtual/range {v1 .. v6}, Lbio;->a(Lbip;Lbig;ILbjd;[Landroid/view/View;)V

    .line 100
    .line 101
    .line 102
    :cond_3
    :goto_1
    invoke-virtual {v0}, Ljava/util/ArrayList;->clear()V

    .line 103
    .line 104
    .line 105
    goto :goto_2

    .line 106
    :cond_4
    move-object v1, v3

    .line 107
    :cond_5
    :goto_2
    add-int/lit8 v9, v9, 0x1

    .line 108
    .line 109
    goto :goto_0

    .line 110
    :cond_6
    if-nez v1, :cond_8

    .line 111
    .line 112
    iget-object p0, v2, Lbip;->d:Ljava/lang/String;

    .line 113
    .line 114
    const-string p1, " Could not find ViewTransition"

    .line 115
    .line 116
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 117
    .line 118
    .line 119
    goto :goto_3

    .line 120
    :cond_7
    const-string p0, "MotionLayout"

    .line 121
    .line 122
    const-string p1, " no motionScene"

    .line 123
    .line 124
    invoke-static {p0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 125
    .line 126
    .line 127
    :cond_8
    :goto_3
    return-void
.end method

.method final z(I)V
    .locals 4

    .line 1
    const/4 v0, 0x4

    .line 2
    if-ne p1, v0, :cond_0

    .line 3
    .line 4
    iget v1, p0, Lbig;->g:I

    .line 5
    .line 6
    const/4 v2, -0x1

    .line 7
    if-eq v1, v2, :cond_5

    .line 8
    .line 9
    :cond_0
    iget v1, p0, Lbig;->N:I

    .line 10
    .line 11
    iput p1, p0, Lbig;->N:I

    .line 12
    .line 13
    const/4 v2, 0x3

    .line 14
    if-ne v1, v2, :cond_2

    .line 15
    .line 16
    if-ne p1, v2, :cond_1

    .line 17
    .line 18
    invoke-direct {p0}, Lbig;->K()V

    .line 19
    .line 20
    .line 21
    :cond_1
    move v1, v2

    .line 22
    :cond_2
    add-int/lit8 v3, v1, -0x1

    .line 23
    .line 24
    if-eqz v1, :cond_6

    .line 25
    .line 26
    if-eqz v3, :cond_3

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    if-eq v3, v1, :cond_3

    .line 30
    .line 31
    const/4 v1, 0x2

    .line 32
    if-ne v3, v1, :cond_5

    .line 33
    .line 34
    if-ne p1, v0, :cond_5

    .line 35
    .line 36
    invoke-virtual {p0}, Lbig;->l()V

    .line 37
    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_3
    if-ne p1, v2, :cond_4

    .line 41
    .line 42
    invoke-direct {p0}, Lbig;->K()V

    .line 43
    .line 44
    .line 45
    :cond_4
    if-ne p1, v0, :cond_5

    .line 46
    .line 47
    invoke-virtual {p0}, Lbig;->l()V

    .line 48
    .line 49
    .line 50
    :cond_5
    :goto_0
    return-void

    .line 51
    :cond_6
    const/4 p0, 0x0

    .line 52
    throw p0
.end method
