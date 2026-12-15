.class public final Lprr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpud;


# instance fields
.field public final a:Lprq;

.field public b:Landroid/graphics/Rect;

.field private final c:Lprn;

.field private d:Landroid/view/View;

.field private e:Z

.field private f:Z


# direct methods
.method public constructor <init>(Lprq;Lprn;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Rect;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lprr;->b:Landroid/graphics/Rect;

    .line 10
    .line 11
    iput-object p1, p0, Lprr;->a:Lprq;

    .line 12
    .line 13
    iput-object p2, p0, Lprr;->c:Lprn;

    .line 14
    .line 15
    iput-object p0, p2, Lprn;->i:Lprr;

    .line 16
    .line 17
    return-void
.end method

.method private final g()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lprr;->f:Z

    .line 3
    .line 4
    iput-boolean v0, p0, Lprr;->e:Z

    .line 5
    .line 6
    iget-object p0, p0, Lprr;->d:Landroid/view/View;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    invoke-static {p0, v0}, Ltrw;->z(Landroid/view/View;Z)V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method private final h()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lprr;->d:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v0, Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lprr;->d:Landroid/view/View;

    .line 11
    .line 12
    invoke-static {v1, v0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lprr;->c:Lprn;

    .line 16
    .line 17
    iget-object p0, p0, Lprn;->c:Landroid/view/View;

    .line 18
    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    const v1, 0x7f0b03c6

    .line 22
    .line 23
    .line 24
    invoke-virtual {p0, v1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_0

    .line 29
    .line 30
    new-instance v1, Landroid/graphics/Rect;

    .line 31
    .line 32
    invoke-direct {v1}, Landroid/graphics/Rect;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-static {p0, v1}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v0, v1}, Landroid/graphics/Rect;->intersect(Landroid/graphics/Rect;)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    const/4 p0, 0x0

    .line 44
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()V
    .locals 1

    .line 1
    invoke-direct {p0}, Lprr;->g()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lprr;->a:Lprq;

    .line 5
    .line 6
    invoke-interface {v0}, Lprq;->h()V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lprr;->c:Lprn;

    .line 10
    .line 11
    invoke-virtual {p0}, Lprn;->b()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lprr;->a:Lprq;

    .line 2
    .line 3
    invoke-interface {v0}, Lprq;->c()Landroid/graphics/Rect;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    iput-object v1, p0, Lprr;->b:Landroid/graphics/Rect;

    .line 8
    .line 9
    invoke-interface {v0}, Lprq;->e()Landroid/view/View;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lprr;->d:Landroid/view/View;

    .line 14
    .line 15
    const/4 v1, 0x0

    .line 16
    iput-boolean v1, p0, Lprr;->e:Z

    .line 17
    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    invoke-static {v0, p0}, Ltrw;->z(Landroid/view/View;Z)V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 9

    .line 1
    invoke-direct {p0}, Lprr;->h()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lprr;->a:Lprq;

    .line 8
    .line 9
    invoke-interface {v0}, Lprq;->g()V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lprr;->c:Lprn;

    .line 13
    .line 14
    invoke-virtual {v0}, Lprn;->b()V

    .line 15
    .line 16
    .line 17
    goto :goto_1

    .line 18
    :cond_0
    iget-object v0, p0, Lprr;->c:Lprn;

    .line 19
    .line 20
    iget-object v1, v0, Lprn;->j:Lacnd;

    .line 21
    .line 22
    invoke-virtual {v1}, Lacnd;->d()V

    .line 23
    .line 24
    .line 25
    iget-object v1, v0, Lprn;->b:Lqxf;

    .line 26
    .line 27
    iget-object v2, v0, Lprn;->c:Landroid/view/View;

    .line 28
    .line 29
    invoke-interface {v1, v2}, Lqxf;->A(Landroid/view/View;)Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    const/4 v2, 0x2

    .line 36
    new-array v3, v2, [F

    .line 37
    .line 38
    fill-array-data v3, :array_0

    .line 39
    .line 40
    .line 41
    invoke-static {v3}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    const-wide/16 v4, 0xc8

    .line 46
    .line 47
    invoke-virtual {v3, v4, v5}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    iget-object v6, v0, Lprn;->d:Landroid/view/View;

    .line 52
    .line 53
    if-eqz v6, :cond_1

    .line 54
    .line 55
    iget-object v7, v0, Lprn;->e:Landroid/view/View;

    .line 56
    .line 57
    if-eqz v7, :cond_1

    .line 58
    .line 59
    sget-object v8, Lprn;->a:Landroid/util/Property;

    .line 60
    .line 61
    new-array v2, v2, [F

    .line 62
    .line 63
    fill-array-data v2, :array_1

    .line 64
    .line 65
    .line 66
    invoke-static {v6, v8, v2}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    invoke-virtual {v2, v4, v5}, Landroid/animation/Animator;->setDuration(J)Landroid/animation/Animator;

    .line 71
    .line 72
    .line 73
    new-instance v4, Lbwe;

    .line 74
    .line 75
    sget-object v5, Lbvz;->b:Lbvy;

    .line 76
    .line 77
    invoke-virtual {v6}, Landroid/view/View;->getHeight()I

    .line 78
    .line 79
    .line 80
    move-result v6

    .line 81
    int-to-float v6, v6

    .line 82
    invoke-direct {v4, v7, v5, v6}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;F)V

    .line 83
    .line 84
    .line 85
    iget-object v5, v4, Lbwe;->t:Lbwf;

    .line 86
    .line 87
    const/high16 v6, 0x43480000    # 200.0f

    .line 88
    .line 89
    invoke-virtual {v5, v6}, Lbwf;->e(F)V

    .line 90
    .line 91
    .line 92
    iget-object v5, v4, Lbwe;->t:Lbwf;

    .line 93
    .line 94
    const/high16 v6, 0x3f400000    # 0.75f

    .line 95
    .line 96
    invoke-virtual {v5, v6}, Lbwf;->c(F)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v2}, Landroid/animation/Animator;->start()V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v4}, Lbvz;->j()V

    .line 103
    .line 104
    .line 105
    :cond_1
    iget-object v0, v0, Lprn;->c:Landroid/view/View;

    .line 106
    .line 107
    const/4 v2, 0x1

    .line 108
    invoke-interface {v1, v0, v3, v2}, Lqxf;->i(Landroid/view/View;Landroid/animation/Animator;Z)V

    .line 109
    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_2
    invoke-virtual {v0}, Lprn;->b()V

    .line 113
    .line 114
    .line 115
    :goto_0
    iget-object v0, p0, Lprr;->a:Lprq;

    .line 116
    .line 117
    invoke-interface {v0}, Lprq;->o()V

    .line 118
    .line 119
    .line 120
    :goto_1
    invoke-direct {p0}, Lprr;->g()V

    .line 121
    .line 122
    .line 123
    return-void

    .line 124
    nop

    .line 125
    :array_0
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data

    .line 126
    .line 127
    .line 128
    .line 129
    .line 130
    .line 131
    .line 132
    .line 133
    :array_1
    .array-data 4
        0x3f800000    # 1.0f
        0x0
    .end array-data
.end method

.method public final d(II)V
    .locals 5

    .line 1
    iget-object v0, p0, Lprr;->d:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_6

    .line 4
    .line 5
    new-instance v0, Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/graphics/Rect;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lprr;->d:Landroid/view/View;

    .line 11
    .line 12
    invoke-static {v1, v0}, Ltrw;->H(Landroid/view/View;Landroid/graphics/Rect;)V

    .line 13
    .line 14
    .line 15
    iget v1, v0, Landroid/graphics/Rect;->left:I

    .line 16
    .line 17
    iget v0, v0, Landroid/graphics/Rect;->top:I

    .line 18
    .line 19
    iget-object v2, p0, Lprr;->d:Landroid/view/View;

    .line 20
    .line 21
    add-int/2addr p1, v1

    .line 22
    add-int/2addr p2, v0

    .line 23
    iget-object v3, p0, Lprr;->b:Landroid/graphics/Rect;

    .line 24
    .line 25
    const/4 v4, 0x0

    .line 26
    invoke-static {v2, p1, p2, v3, v4}, Lpvr;->i(Landroid/view/View;IILandroid/graphics/Rect;Z)Landroid/graphics/Point;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iget-object p2, p0, Lprr;->a:Lprq;

    .line 31
    .line 32
    iget v2, p1, Landroid/graphics/Point;->x:I

    .line 33
    .line 34
    sub-int/2addr v2, v1

    .line 35
    iget p1, p1, Landroid/graphics/Point;->y:I

    .line 36
    .line 37
    sub-int/2addr p1, v0

    .line 38
    const/4 v0, 0x1

    .line 39
    invoke-interface {p2, v2, p1, v0}, Lprq;->f(IIZ)V

    .line 40
    .line 41
    .line 42
    invoke-direct {p0}, Lprr;->h()Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    if-eqz p1, :cond_3

    .line 47
    .line 48
    iget-boolean p1, p0, Lprr;->e:Z

    .line 49
    .line 50
    if-nez p1, :cond_2

    .line 51
    .line 52
    iget-object p1, p0, Lprr;->d:Landroid/view/View;

    .line 53
    .line 54
    if-eqz p1, :cond_0

    .line 55
    .line 56
    invoke-virtual {p1, v4}, Landroid/view/View;->performHapticFeedback(I)Z

    .line 57
    .line 58
    .line 59
    :cond_0
    iget-object p1, p0, Lprr;->c:Lprn;

    .line 60
    .line 61
    iget-object p2, p1, Lprn;->e:Landroid/view/View;

    .line 62
    .line 63
    if-eqz p2, :cond_2

    .line 64
    .line 65
    iget-object p1, p1, Lprn;->g:Lbwe;

    .line 66
    .line 67
    if-eqz p1, :cond_2

    .line 68
    .line 69
    iget-object p2, p1, Lbwe;->t:Lbwf;

    .line 70
    .line 71
    invoke-virtual {p2}, Lbwf;->a()F

    .line 72
    .line 73
    .line 74
    move-result p2

    .line 75
    const/high16 v1, 0x3f800000    # 1.0f

    .line 76
    .line 77
    cmpl-float p2, p2, v1

    .line 78
    .line 79
    if-nez p2, :cond_1

    .line 80
    .line 81
    iget-boolean p2, p1, Lbvz;->q:Z

    .line 82
    .line 83
    if-nez p2, :cond_2

    .line 84
    .line 85
    :cond_1
    iget-object p2, p1, Lbwe;->t:Lbwf;

    .line 86
    .line 87
    invoke-virtual {p2, v1}, Lbwf;->d(F)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {p1}, Lbvz;->j()V

    .line 91
    .line 92
    .line 93
    :cond_2
    iput-boolean v0, p0, Lprr;->e:Z

    .line 94
    .line 95
    iput-boolean v0, p0, Lprr;->f:Z

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_3
    iput-boolean v4, p0, Lprr;->e:Z

    .line 99
    .line 100
    iget-boolean p1, p0, Lprr;->f:Z

    .line 101
    .line 102
    if-eqz p1, :cond_6

    .line 103
    .line 104
    iget-object p1, p0, Lprr;->c:Lprn;

    .line 105
    .line 106
    iget-object p1, p1, Lprn;->g:Lbwe;

    .line 107
    .line 108
    if-eqz p1, :cond_5

    .line 109
    .line 110
    iget-object p2, p1, Lbwe;->t:Lbwf;

    .line 111
    .line 112
    invoke-virtual {p2}, Lbwf;->a()F

    .line 113
    .line 114
    .line 115
    move-result p2

    .line 116
    const/4 v0, 0x0

    .line 117
    cmpl-float p2, p2, v0

    .line 118
    .line 119
    if-nez p2, :cond_4

    .line 120
    .line 121
    iget-boolean p2, p1, Lbvz;->q:Z

    .line 122
    .line 123
    if-nez p2, :cond_5

    .line 124
    .line 125
    :cond_4
    iget-object p2, p1, Lbwe;->t:Lbwf;

    .line 126
    .line 127
    invoke-virtual {p2, v0}, Lbwf;->d(F)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {p1}, Lbvz;->j()V

    .line 131
    .line 132
    .line 133
    :cond_5
    iput-boolean v4, p0, Lprr;->f:Z

    .line 134
    .line 135
    :cond_6
    :goto_0
    return-void
.end method

.method public final e()V
    .locals 9

    .line 1
    iget-object v0, p0, Lprr;->a:Lprq;

    .line 2
    .line 3
    invoke-interface {v0}, Lprq;->s()V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Lmtq;->a()Lmsa;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    if-nez v0, :cond_5

    .line 11
    .line 12
    iget-object v0, p0, Lprr;->d:Landroid/view/View;

    .line 13
    .line 14
    if-eqz v0, :cond_5

    .line 15
    .line 16
    iget-object v1, p0, Lprr;->c:Lprn;

    .line 17
    .line 18
    iget-object p0, v1, Lprn;->c:Landroid/view/View;

    .line 19
    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    iget-object v0, v1, Lprn;->b:Lqxf;

    .line 23
    .line 24
    invoke-interface {v0, p0}, Lqxf;->A(Landroid/view/View;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-nez p0, :cond_5

    .line 29
    .line 30
    :cond_0
    invoke-virtual {v1}, Lprn;->b()V

    .line 31
    .line 32
    .line 33
    iget-object p0, v1, Lprn;->b:Lqxf;

    .line 34
    .line 35
    const v0, 0x7f0e0136

    .line 36
    .line 37
    .line 38
    invoke-interface {p0, v0}, Lqxf;->c(I)Landroid/view/View;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    iput-object v0, v1, Lprn;->c:Landroid/view/View;

    .line 43
    .line 44
    iget-object v0, v1, Lprn;->c:Landroid/view/View;

    .line 45
    .line 46
    const v2, 0x7f0b034e

    .line 47
    .line 48
    .line 49
    invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    iput-object v0, v1, Lprn;->d:Landroid/view/View;

    .line 54
    .line 55
    iget-object v0, v1, Lprn;->c:Landroid/view/View;

    .line 56
    .line 57
    const v2, 0x7f0b034f

    .line 58
    .line 59
    .line 60
    invoke-virtual {v0, v2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 61
    .line 62
    .line 63
    move-result-object v0

    .line 64
    iput-object v0, v1, Lprn;->e:Landroid/view/View;

    .line 65
    .line 66
    iget-object v0, v1, Lprn;->d:Landroid/view/View;

    .line 67
    .line 68
    const/4 v6, 0x0

    .line 69
    if-eqz v0, :cond_3

    .line 70
    .line 71
    iget-object v2, v1, Lprn;->e:Landroid/view/View;

    .line 72
    .line 73
    if-eqz v2, :cond_3

    .line 74
    .line 75
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 76
    .line 77
    .line 78
    move-result v3

    .line 79
    int-to-float v3, v3

    .line 80
    invoke-virtual {v2, v3}, Landroid/view/View;->setTranslationY(F)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v0}, Landroid/view/View;->getHeight()I

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    iget-object v4, v1, Lprn;->i:Lprr;

    .line 88
    .line 89
    if-eqz v4, :cond_2

    .line 90
    .line 91
    iget-object v4, v4, Lprr;->a:Lprq;

    .line 92
    .line 93
    check-cast v4, Lpsd;

    .line 94
    .line 95
    invoke-virtual {v4}, Lpsd;->p()Z

    .line 96
    .line 97
    .line 98
    move-result v5

    .line 99
    if-eqz v5, :cond_1

    .line 100
    .line 101
    iget v4, v4, Lpsd;->k:I

    .line 102
    .line 103
    goto :goto_0

    .line 104
    :cond_1
    iget-object v4, v4, Lpsd;->l:Lptv;

    .line 105
    .line 106
    invoke-virtual {v4}, Lptv;->I()Landroid/content/Context;

    .line 107
    .line 108
    .line 109
    move-result-object v4

    .line 110
    invoke-virtual {v4}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 111
    .line 112
    .line 113
    move-result-object v4

    .line 114
    const v5, 0x7f0701a2

    .line 115
    .line 116
    .line 117
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 118
    .line 119
    .line 120
    move-result v4

    .line 121
    goto :goto_0

    .line 122
    :cond_2
    move v4, v6

    .line 123
    :goto_0
    sub-int/2addr v3, v4

    .line 124
    invoke-virtual {v2}, Landroid/view/View;->getHeight()I

    .line 125
    .line 126
    .line 127
    move-result v4

    .line 128
    sub-int/2addr v3, v4

    .line 129
    new-instance v4, Lbwe;

    .line 130
    .line 131
    sget-object v5, Lbvz;->b:Lbvy;

    .line 132
    .line 133
    int-to-float v3, v3

    .line 134
    invoke-direct {v4, v2, v5, v3}, Lbwe;-><init>(Ljava/lang/Object;Lbwb;F)V

    .line 135
    .line 136
    .line 137
    iget-object v2, v4, Lbwe;->t:Lbwf;

    .line 138
    .line 139
    const/high16 v3, 0x43480000    # 200.0f

    .line 140
    .line 141
    invoke-virtual {v2, v3}, Lbwf;->e(F)V

    .line 142
    .line 143
    .line 144
    iget-object v2, v4, Lbwe;->t:Lbwf;

    .line 145
    .line 146
    const/high16 v3, 0x3f400000    # 0.75f

    .line 147
    .line 148
    invoke-virtual {v2, v3}, Lbwf;->c(F)V

    .line 149
    .line 150
    .line 151
    sget-object v2, Lprn;->a:Landroid/util/Property;

    .line 152
    .line 153
    const/4 v3, 0x2

    .line 154
    new-array v3, v3, [F

    .line 155
    .line 156
    fill-array-data v3, :array_0

    .line 157
    .line 158
    .line 159
    invoke-static {v0, v2, v3}, Landroid/animation/ObjectAnimator;->ofFloat(Ljava/lang/Object;Landroid/util/Property;[F)Landroid/animation/ObjectAnimator;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    iput-object v0, v1, Lprn;->f:Landroid/animation/Animator;

    .line 164
    .line 165
    iget-object v0, v1, Lprn;->f:Landroid/animation/Animator;

    .line 166
    .line 167
    const-wide/16 v2, 0xc8

    .line 168
    .line 169
    invoke-virtual {v0, v2, v3}, Landroid/animation/Animator;->setDuration(J)Landroid/animation/Animator;

    .line 170
    .line 171
    .line 172
    iget-object v0, v1, Lprn;->f:Landroid/animation/Animator;

    .line 173
    .line 174
    new-instance v2, Lprl;

    .line 175
    .line 176
    invoke-direct {v2, v1, v4}, Lprl;-><init>(Lprn;Lbwe;)V

    .line 177
    .line 178
    .line 179
    invoke-virtual {v0, v2}, Landroid/animation/Animator;->addListener(Landroid/animation/Animator$AnimatorListener;)V

    .line 180
    .line 181
    .line 182
    iget-object v0, v1, Lprn;->e:Landroid/view/View;

    .line 183
    .line 184
    if-eqz v0, :cond_3

    .line 185
    .line 186
    iget-object v2, v1, Lprn;->i:Lprr;

    .line 187
    .line 188
    if-eqz v2, :cond_3

    .line 189
    .line 190
    invoke-virtual {v0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 191
    .line 192
    .line 193
    move-result-object v0

    .line 194
    iget-object v2, v1, Lprn;->e:Landroid/view/View;

    .line 195
    .line 196
    const v3, 0x7f0b030d

    .line 197
    .line 198
    .line 199
    invoke-virtual {v2, v3}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    const v3, 0x7f0404cb

    .line 204
    .line 205
    .line 206
    invoke-static {v0, v3, v6}, Lrrl;->a(Landroid/content/Context;II)I

    .line 207
    .line 208
    .line 209
    move-result v3

    .line 210
    invoke-static {v2, v3}, Lprn;->a(Landroid/view/View;I)I

    .line 211
    .line 212
    .line 213
    move-result v2

    .line 214
    iget-object v3, v1, Lprn;->e:Landroid/view/View;

    .line 215
    .line 216
    const v4, 0x7f0b030e

    .line 217
    .line 218
    .line 219
    invoke-virtual {v3, v4}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 220
    .line 221
    .line 222
    move-result-object v3

    .line 223
    const v4, 0x7f0404cc

    .line 224
    .line 225
    .line 226
    invoke-static {v0, v4, v6}, Lrrl;->a(Landroid/content/Context;II)I

    .line 227
    .line 228
    .line 229
    move-result v4

    .line 230
    invoke-static {v3, v4}, Lprn;->a(Landroid/view/View;I)I

    .line 231
    .line 232
    .line 233
    move-result v3

    .line 234
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 235
    .line 236
    .line 237
    move-result-object v4

    .line 238
    const v5, 0x7f0701a4

    .line 239
    .line 240
    .line 241
    invoke-virtual {v4, v5}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 242
    .line 243
    .line 244
    move-result v4

    .line 245
    iget-object v5, v1, Lprn;->i:Lprr;

    .line 246
    .line 247
    iget-object v5, v5, Lprr;->b:Landroid/graphics/Rect;

    .line 248
    .line 249
    invoke-virtual {v5}, Landroid/graphics/Rect;->width()I

    .line 250
    .line 251
    .line 252
    move-result v5

    .line 253
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 254
    .line 255
    .line 256
    move-result-object v7

    .line 257
    const v8, 0x7f0701a3

    .line 258
    .line 259
    .line 260
    invoke-virtual {v7, v8}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 261
    .line 262
    .line 263
    move-result v7

    .line 264
    shl-int/lit8 v7, v7, 0x1

    .line 265
    .line 266
    sub-int/2addr v5, v7

    .line 267
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    const v7, 0x7f0701a5

    .line 272
    .line 273
    .line 274
    invoke-virtual {v0, v7}, Landroid/content/res/Resources;->getDimensionPixelOffset(I)I

    .line 275
    .line 276
    .line 277
    move-result v0

    .line 278
    invoke-static {v5, v0}, Ljava/lang/Math;->min(II)I

    .line 279
    .line 280
    .line 281
    move-result v5

    .line 282
    new-instance v0, Lprj;

    .line 283
    .line 284
    invoke-direct/range {v0 .. v5}, Lprj;-><init>(Lprn;IIII)V

    .line 285
    .line 286
    .line 287
    iput-object v0, v1, Lprn;->h:Lbvx;

    .line 288
    .line 289
    new-instance v0, Lbwf;

    .line 290
    .line 291
    const/4 v2, 0x0

    .line 292
    invoke-direct {v0, v2}, Lbwf;-><init>(F)V

    .line 293
    .line 294
    .line 295
    const/high16 v2, 0x43be0000    # 380.0f

    .line 296
    .line 297
    invoke-virtual {v0, v2}, Lbwf;->e(F)V

    .line 298
    .line 299
    .line 300
    const v2, 0x3f4ccccd    # 0.8f

    .line 301
    .line 302
    .line 303
    invoke-virtual {v0, v2}, Lbwf;->c(F)V

    .line 304
    .line 305
    .line 306
    new-instance v2, Lbwe;

    .line 307
    .line 308
    new-instance v3, Lbwc;

    .line 309
    .line 310
    invoke-direct {v3}, Lbwc;-><init>()V

    .line 311
    .line 312
    .line 313
    invoke-direct {v2, v3}, Lbwe;-><init>(Lbwc;)V

    .line 314
    .line 315
    .line 316
    iput-object v2, v1, Lprn;->g:Lbwe;

    .line 317
    .line 318
    iget-object v2, v1, Lprn;->g:Lbwe;

    .line 319
    .line 320
    iput-object v0, v2, Lbwe;->t:Lbwf;

    .line 321
    .line 322
    iget-object v0, v1, Lprn;->h:Lbvx;

    .line 323
    .line 324
    invoke-virtual {v2, v0}, Lbvz;->m(Lbvx;)V

    .line 325
    .line 326
    .line 327
    :cond_3
    iget-object v0, v1, Lprn;->c:Landroid/view/View;

    .line 328
    .line 329
    if-eqz v0, :cond_5

    .line 330
    .line 331
    invoke-interface {p0, v0}, Lqxf;->A(Landroid/view/View;)Z

    .line 332
    .line 333
    .line 334
    move-result v0

    .line 335
    if-nez v0, :cond_5

    .line 336
    .line 337
    invoke-static {}, Lqyi;->v()Lqye;

    .line 338
    .line 339
    .line 340
    move-result-object v0

    .line 341
    iget-object v2, v1, Lprn;->c:Landroid/view/View;

    .line 342
    .line 343
    invoke-virtual {v0, v2}, Lqye;->F(Landroid/view/View;)V

    .line 344
    .line 345
    .line 346
    invoke-virtual {v0}, Lqye;->O()V

    .line 347
    .line 348
    .line 349
    invoke-virtual {v0}, Lqye;->a()Lqye;

    .line 350
    .line 351
    .line 352
    move-result-object v0

    .line 353
    iget-object v2, v1, Lprn;->i:Lprr;

    .line 354
    .line 355
    if-eqz v2, :cond_4

    .line 356
    .line 357
    iget-object v2, v2, Lprr;->a:Lprq;

    .line 358
    .line 359
    invoke-interface {v2}, Lprq;->p()Z

    .line 360
    .line 361
    .line 362
    move-result v2

    .line 363
    if-eqz v2, :cond_4

    .line 364
    .line 365
    sget-object v2, Lqyf;->a:Lqyf;

    .line 366
    .line 367
    goto :goto_1

    .line 368
    :cond_4
    sget-object v2, Lqyf;->b:Lqyf;

    .line 369
    .line 370
    :goto_1
    iput-object v2, v0, Lqye;->j:Lqyf;

    .line 371
    .line 372
    sget-object v2, Lqyd;->c:Lqyd;

    .line 373
    .line 374
    iput-object v2, v0, Lqye;->k:Lqyd;

    .line 375
    .line 376
    invoke-interface {p0}, Lqxf;->a()Landroid/view/View;

    .line 377
    .line 378
    .line 379
    move-result-object v2

    .line 380
    invoke-virtual {v0, v2}, Lqye;->e(Landroid/view/View;)V

    .line 381
    .line 382
    .line 383
    iget-object v2, v1, Lprn;->f:Landroid/animation/Animator;

    .line 384
    .line 385
    iput-object v2, v0, Lqye;->c:Landroid/animation/Animator;

    .line 386
    .line 387
    new-instance v2, Lprm;

    .line 388
    .line 389
    invoke-direct {v2, v1, v6}, Lprm;-><init>(Lprn;I)V

    .line 390
    .line 391
    .line 392
    iput-object v2, v0, Lqye;->d:Lqxc;

    .line 393
    .line 394
    invoke-virtual {v0}, Lqye;->c()Lqyi;

    .line 395
    .line 396
    .line 397
    move-result-object v0

    .line 398
    invoke-interface {p0, v0}, Lqxf;->v(Lqyi;)V

    .line 399
    .line 400
    .line 401
    :cond_5
    return-void

    .line 402
    nop

    .line 403
    :array_0
    .array-data 4
        0x0
        0x3f800000    # 1.0f
    .end array-data
.end method

.method public final f()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lprr;->a:Lprq;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lpsd;

    .line 5
    .line 6
    iget-boolean v1, v1, Lpsd;->t:Z

    .line 7
    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    check-cast v0, Lpux;

    .line 11
    .line 12
    invoke-virtual {v0}, Lpux;->t()V

    .line 13
    .line 14
    .line 15
    :cond_0
    iget-object p0, p0, Lprr;->c:Lprn;

    .line 16
    .line 17
    invoke-virtual {p0}, Lprn;->b()V

    .line 18
    .line 19
    .line 20
    const/4 p0, 0x1

    .line 21
    return p0
.end method
