.class public final Lpzs;
.super Landroid/view/GestureDetector$SimpleOnGestureListener;
.source "PG"


# instance fields
.field public final a:Landroid/view/GestureDetector;

.field public b:Z

.field public final c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

.field public final synthetic d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

.field private e:I


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lpzs;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 5
    .line 6
    invoke-direct {p0}, Landroid/view/GestureDetector$SimpleOnGestureListener;-><init>()V

    .line 7
    .line 8
    .line 9
    const/4 p1, 0x1

    .line 10
    iput p1, p0, Lpzs;->e:I

    .line 11
    .line 12
    iput-object p2, p0, Lpzs;->c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 13
    .line 14
    new-instance p1, Landroid/view/GestureDetector;

    .line 15
    .line 16
    invoke-direct {p1, p3, p0}, Landroid/view/GestureDetector;-><init>(Landroid/content/Context;Landroid/view/GestureDetector$OnGestureListener;)V

    .line 17
    .line 18
    .line 19
    iput-object p1, p0, Lpzs;->a:Landroid/view/GestureDetector;

    .line 20
    .line 21
    return-void
.end method

.method private final d(Landroid/view/MotionEvent;I)Z
    .locals 8

    .line 1
    iget-object p0, p0, Lpzs;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p0, :cond_8

    .line 7
    .line 8
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    float-to-int v1, v1

    .line 13
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    float-to-int p1, p1

    .line 18
    iget-object v2, p0, Lpzr;->f:Labql;

    .line 19
    .line 20
    iget-object v2, v2, Labql;->a:Ljava/lang/Object;

    .line 21
    .line 22
    if-eqz v2, :cond_8

    .line 23
    .line 24
    check-cast v2, Ljov;

    .line 25
    .line 26
    iget-object v2, v2, Ljov;->a:Landroid/util/SparseArray;

    .line 27
    .line 28
    invoke-virtual {v2}, Landroid/util/SparseArray;->size()I

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_8

    .line 33
    .line 34
    iget-object v2, p0, Lpzr;->f:Labql;

    .line 35
    .line 36
    invoke-virtual {v2}, Labql;->p()Landroid/util/SparseArray;

    .line 37
    .line 38
    .line 39
    move-result-object v2

    .line 40
    invoke-static {v2, v1, p1}, Lpzl;->f(Landroid/util/SparseArray;II)Lpzl;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    if-eqz p1, :cond_8

    .line 45
    .line 46
    const/4 v1, 0x2

    .line 47
    const/4 v2, 0x1

    .line 48
    if-eq p2, v1, :cond_7

    .line 49
    .line 50
    iget-object v3, p0, Lpzr;->a:Lpzh;

    .line 51
    .line 52
    iget-object v4, p0, Lpzr;->b:Lpzh;

    .line 53
    .line 54
    const/4 v5, 0x3

    .line 55
    if-eqz v3, :cond_3

    .line 56
    .line 57
    iget-object v6, p1, Lpzl;->b:Lpzh;

    .line 58
    .line 59
    iget v7, v3, Lpzh;->f:I

    .line 60
    .line 61
    iget v6, v6, Lpzh;->f:I

    .line 62
    .line 63
    if-lt v6, v7, :cond_3

    .line 64
    .line 65
    if-eqz v4, :cond_0

    .line 66
    .line 67
    iget v7, v4, Lpzh;->f:I

    .line 68
    .line 69
    if-gt v6, v7, :cond_3

    .line 70
    .line 71
    :cond_0
    if-eqz v4, :cond_2

    .line 72
    .line 73
    iget v7, v4, Lpzh;->f:I

    .line 74
    .line 75
    if-gt v6, v7, :cond_2

    .line 76
    .line 77
    if-ne v3, v4, :cond_1

    .line 78
    .line 79
    move v3, v5

    .line 80
    goto :goto_0

    .line 81
    :cond_1
    move v3, v1

    .line 82
    goto :goto_0

    .line 83
    :cond_2
    move v3, v0

    .line 84
    goto :goto_0

    .line 85
    :cond_3
    move v3, v2

    .line 86
    :goto_0
    iget-object p1, p1, Lpzl;->b:Lpzh;

    .line 87
    .line 88
    if-ne p2, v5, :cond_4

    .line 89
    .line 90
    iget-object p2, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 91
    .line 92
    invoke-virtual {p2, v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g(I)V

    .line 93
    .line 94
    .line 95
    goto :goto_1

    .line 96
    :cond_4
    iget-object p2, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 97
    .line 98
    invoke-virtual {p2, v2}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g(I)V

    .line 99
    .line 100
    .line 101
    :goto_1
    iget p2, p1, Lpzh;->f:I

    .line 102
    .line 103
    if-ne v3, v2, :cond_5

    .line 104
    .line 105
    iget-object p1, p0, Lpzr;->f:Labql;

    .line 106
    .line 107
    iget-object v0, p0, Lpzr;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 108
    .line 109
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->getContext()Landroid/content/Context;

    .line 110
    .line 111
    .line 112
    iget-object p1, p1, Labql;->a:Ljava/lang/Object;

    .line 113
    .line 114
    if-eqz p1, :cond_7

    .line 115
    .line 116
    check-cast p1, Ljov;

    .line 117
    .line 118
    iget-object p1, p1, Ljov;->a:Landroid/util/SparseArray;

    .line 119
    .line 120
    invoke-virtual {p1}, Landroid/util/SparseArray;->size()I

    .line 121
    .line 122
    .line 123
    move-result p1

    .line 124
    if-ge p2, p1, :cond_7

    .line 125
    .line 126
    iget-object p1, p0, Lpzr;->f:Labql;

    .line 127
    .line 128
    invoke-virtual {p1, p2, p2}, Labql;->q(II)Lwyx;

    .line 129
    .line 130
    .line 131
    move-result-object p1

    .line 132
    if-eqz p1, :cond_7

    .line 133
    .line 134
    invoke-virtual {p1}, Lwyx;->isEmpty()Z

    .line 135
    .line 136
    .line 137
    move-result p2

    .line 138
    if-nez p2, :cond_7

    .line 139
    .line 140
    invoke-virtual {p0, p1, v2, v2}, Lpzr;->b(Lwyx;ZI)V

    .line 141
    .line 142
    .line 143
    goto :goto_2

    .line 144
    :cond_5
    if-eq v3, v1, :cond_6

    .line 145
    .line 146
    if-ne v3, v5, :cond_7

    .line 147
    .line 148
    :cond_6
    invoke-static {p1}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    invoke-virtual {p0, p1, v2, v2}, Lpzr;->b(Lwyx;ZI)V

    .line 153
    .line 154
    .line 155
    :cond_7
    :goto_2
    move v0, v2

    .line 156
    :cond_8
    return v0
.end method


# virtual methods
.method public final a(Landroid/graphics/Point;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lpzs;->c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 2
    .line 3
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 4
    .line 5
    invoke-virtual {v0, p1}, Lpzo;->e(Landroid/graphics/Point;)V

    .line 6
    .line 7
    .line 8
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lpzo;->e(Landroid/graphics/Point;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final b()Z
    .locals 5

    .line 1
    iget-boolean v0, p0, Lpzs;->b:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_2

    .line 6
    .line 7
    iget-object v0, p0, Lpzs;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 8
    .line 9
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->d()V

    .line 10
    .line 11
    .line 12
    iget-boolean v3, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->j:Z

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    iget-object v3, p0, Lpzs;->c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 17
    .line 18
    iget-object v4, v3, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 19
    .line 20
    invoke-virtual {v4, v2}, Lpzo;->f(Z)V

    .line 21
    .line 22
    .line 23
    iget-object v3, v3, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 24
    .line 25
    invoke-virtual {v3, v2}, Lpzo;->f(Z)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0}, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->f()V

    .line 29
    .line 30
    .line 31
    :cond_0
    iput-boolean v1, p0, Lpzs;->b:Z

    .line 32
    .line 33
    iput v2, p0, Lpzs;->e:I

    .line 34
    .line 35
    iget-object v3, p0, Lpzs;->c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 36
    .line 37
    iget-object v3, v3, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->i:Lpzk;

    .line 38
    .line 39
    iput-boolean v1, v3, Lpzk;->a:Z

    .line 40
    .line 41
    invoke-virtual {v3}, Lpzk;->invalidate()V

    .line 42
    .line 43
    .line 44
    new-instance v1, Landroid/graphics/Point;

    .line 45
    .line 46
    invoke-direct {v1}, Landroid/graphics/Point;-><init>()V

    .line 47
    .line 48
    .line 49
    invoke-virtual {p0, v1}, Lpzs;->a(Landroid/graphics/Point;)V

    .line 50
    .line 51
    .line 52
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 53
    .line 54
    if-eqz v0, :cond_1

    .line 55
    .line 56
    iget-object v0, v0, Lpzr;->e:Ljot;

    .line 57
    .line 58
    invoke-virtual {v0}, Ljot;->a()V

    .line 59
    .line 60
    .line 61
    :cond_1
    move v1, v2

    .line 62
    :cond_2
    iget-object p0, p0, Lpzs;->a:Landroid/view/GestureDetector;

    .line 63
    .line 64
    invoke-virtual {p0, v2}, Landroid/view/GestureDetector;->setIsLongpressEnabled(Z)V

    .line 65
    .line 66
    .line 67
    return v1
.end method

.method public final c(I)V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lpzs;->b:Z

    .line 3
    .line 4
    iput p1, p0, Lpzs;->e:I

    .line 5
    .line 6
    iget-object p0, p0, Lpzs;->a:Landroid/view/GestureDetector;

    .line 7
    .line 8
    const/4 p1, 0x0

    .line 9
    invoke-virtual {p0, p1}, Landroid/view/GestureDetector;->setIsLongpressEnabled(Z)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final onDown(Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpzs;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x2

    .line 8
    invoke-direct {p0, p1, v0}, Lpzs;->d(Landroid/view/MotionEvent;I)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    :goto_0
    return p0
.end method

.method public final onLongPress(Landroid/view/MotionEvent;)V
    .locals 1

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-direct {p0, p1, v0}, Lpzs;->d(Landroid/view/MotionEvent;I)Z

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final onScroll(Landroid/view/MotionEvent;Landroid/view/MotionEvent;FF)Z
    .locals 2

    .line 1
    iget-boolean p1, p0, Lpzs;->b:Z

    .line 2
    .line 3
    const/4 p3, 0x0

    .line 4
    if-eqz p1, :cond_3

    .line 5
    .line 6
    iget p1, p0, Lpzs;->e:I

    .line 7
    .line 8
    const/4 p4, 0x1

    .line 9
    if-eq p1, p4, :cond_3

    .line 10
    .line 11
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    float-to-int p1, p1

    .line 16
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getY()F

    .line 17
    .line 18
    .line 19
    move-result p2

    .line 20
    float-to-int p2, p2

    .line 21
    iget v0, p0, Lpzs;->e:I

    .line 22
    .line 23
    add-int/lit8 v1, v0, -0x1

    .line 24
    .line 25
    if-eqz v0, :cond_2

    .line 26
    .line 27
    if-eq v1, p4, :cond_1

    .line 28
    .line 29
    const/4 v0, 0x2

    .line 30
    if-eq v1, v0, :cond_0

    .line 31
    .line 32
    invoke-static {p3}, Lwcs;->bt(Z)V

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :cond_0
    new-instance p3, Landroid/graphics/Point;

    .line 37
    .line 38
    invoke-direct {p3}, Landroid/graphics/Point;-><init>()V

    .line 39
    .line 40
    .line 41
    iget-object v0, p0, Lpzs;->c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 42
    .line 43
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->h:Lpzo;

    .line 44
    .line 45
    invoke-virtual {v1, p3, p1, p2}, Lpzo;->c(Landroid/graphics/Point;II)V

    .line 46
    .line 47
    .line 48
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->i:Lpzk;

    .line 49
    .line 50
    invoke-virtual {v0, p1, p2, p3}, Lpzk;->a(IILandroid/graphics/Point;)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Lpzs;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 54
    .line 55
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 56
    .line 57
    iget p1, p3, Landroid/graphics/Point;->x:I

    .line 58
    .line 59
    iget p2, p3, Landroid/graphics/Point;->y:I

    .line 60
    .line 61
    invoke-virtual {p0, p1, p2}, Lpzr;->a(II)V

    .line 62
    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_1
    new-instance p3, Landroid/graphics/Point;

    .line 66
    .line 67
    invoke-direct {p3}, Landroid/graphics/Point;-><init>()V

    .line 68
    .line 69
    .line 70
    iget-object v0, p0, Lpzs;->c:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 71
    .line 72
    iget-object v1, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->g:Lpzo;

    .line 73
    .line 74
    invoke-virtual {v1, p3, p1, p2}, Lpzo;->c(Landroid/graphics/Point;II)V

    .line 75
    .line 76
    .line 77
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->i:Lpzk;

    .line 78
    .line 79
    invoke-virtual {v0, p1, p2, p3}, Lpzk;->a(IILandroid/graphics/Point;)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lpzs;->d:Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;

    .line 83
    .line 84
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/lens/selection/ui/TextSelectionView;->m:Lpzr;

    .line 85
    .line 86
    iget p1, p3, Landroid/graphics/Point;->x:I

    .line 87
    .line 88
    iget p2, p3, Landroid/graphics/Point;->y:I

    .line 89
    .line 90
    invoke-virtual {p0, p1, p2}, Lpzr;->a(II)V

    .line 91
    .line 92
    .line 93
    :goto_0
    move p3, p4

    .line 94
    goto :goto_1

    .line 95
    :cond_2
    const/4 p0, 0x0

    .line 96
    throw p0

    .line 97
    :cond_3
    :goto_1
    return p3
.end method

.method public final onSingleTapUp(Landroid/view/MotionEvent;)Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lpzs;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 v0, 0x4

    .line 8
    invoke-direct {p0, p1, v0}, Lpzs;->d(Landroid/view/MotionEvent;I)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    :goto_0
    return p0
.end method
