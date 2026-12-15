.class public final Lkar;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lkaq;

.field private c:Lcom/google/android/libraries/inputmethod/inputview/InputView;

.field private d:Landroid/view/View;

.field private e:Landroid/view/View;

.field private final f:Ljava/util/ArrayList;

.field private g:Z

.field private h:Z

.field private i:Lqxf;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/stylus/HandwritingInitiator"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkar;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lkaq;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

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
    iput-object v0, p0, Lkar;->f:Ljava/util/ArrayList;

    .line 10
    .line 11
    iput-object p1, p0, Lkar;->b:Lkaq;

    .line 12
    .line 13
    return-void
.end method

.method static final f(Landroid/view/MotionEvent;)Z
    .locals 1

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
    move-result p0

    .line 9
    const/4 v0, 0x2

    .line 10
    if-ne p0, v0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    return p0
.end method

.method static final g(Landroid/graphics/Rect;Landroid/view/View;)V
    .locals 7

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x22

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    :try_start_0
    iget v0, p0, Landroid/graphics/Rect;->left:I

    .line 8
    .line 9
    invoke-static {p1}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/View;)F

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    float-to-int v1, v1

    .line 14
    sub-int/2addr v0, v1

    .line 15
    iput v0, p0, Landroid/graphics/Rect;->left:I

    .line 16
    .line 17
    iget v0, p0, Landroid/graphics/Rect;->top:I

    .line 18
    .line 19
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/View;)F

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    float-to-int v1, v1

    .line 24
    sub-int/2addr v0, v1

    .line 25
    iput v0, p0, Landroid/graphics/Rect;->top:I

    .line 26
    .line 27
    iget v0, p0, Landroid/graphics/Rect;->right:I

    .line 28
    .line 29
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/view/View;)F

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    float-to-int v1, v1

    .line 34
    add-int/2addr v0, v1

    .line 35
    iput v0, p0, Landroid/graphics/Rect;->right:I

    .line 36
    .line 37
    iget v0, p0, Landroid/graphics/Rect;->bottom:I

    .line 38
    .line 39
    invoke-static {p1}, Low$$ExternalSyntheticApiModelOutline1;->m$2(Landroid/view/View;)F

    .line 40
    .line 41
    .line 42
    move-result p1

    .line 43
    float-to-int p1, p1

    .line 44
    add-int/2addr v0, p1

    .line 45
    iput v0, p0, Landroid/graphics/Rect;->bottom:I
    :try_end_0
    .catch Ljava/lang/NoSuchMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :catch_0
    move-exception v0

    .line 49
    move-object p0, v0

    .line 50
    move-object v6, p0

    .line 51
    sget-object p0, Lkar;->a:Lxhg;

    .line 52
    .line 53
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    const/16 v4, 0xf0

    .line 58
    .line 59
    const-string v5, "HandwritingInitiator.java"

    .line 60
    .line 61
    const-string v1, "error extending handwriting bounds"

    .line 62
    .line 63
    const-string v2, "com/google/android/apps/inputmethod/libs/stylus/HandwritingInitiator"

    .line 64
    .line 65
    const-string v3, "extendHandwritingBounds"

    .line 66
    .line 67
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 68
    .line 69
    .line 70
    :cond_0
    :goto_0
    return-void
.end method

.method private final h()V
    .locals 7

    .line 1
    iget-object v0, p0, Lkar;->d:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    new-instance v0, Landroid/graphics/Matrix;

    .line 6
    .line 7
    invoke-direct {v0}, Landroid/graphics/Matrix;-><init>()V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lkar;->d:Landroid/view/View;

    .line 11
    .line 12
    invoke-static {v0, v1}, Ltrw;->t(Landroid/graphics/Matrix;Landroid/view/View;)V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lkar;->f:Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/4 v3, 0x0

    .line 22
    :goto_0
    if-ge v3, v2, :cond_0

    .line 23
    .line 24
    invoke-interface {v1, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v4

    .line 28
    check-cast v4, Landroid/view/MotionEvent;

    .line 29
    .line 30
    invoke-static {v4}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 31
    .line 32
    .line 33
    move-result-object v5

    .line 34
    invoke-virtual {v5, v0}, Landroid/view/MotionEvent;->transform(Landroid/graphics/Matrix;)V

    .line 35
    .line 36
    .line 37
    iget-object v6, p0, Lkar;->b:Lkaq;

    .line 38
    .line 39
    invoke-interface {v6, v5}, Lkaq;->d(Landroid/view/MotionEvent;)V

    .line 40
    .line 41
    .line 42
    invoke-virtual {v4}, Landroid/view/MotionEvent;->recycle()V

    .line 43
    .line 44
    .line 45
    invoke-virtual {v5}, Landroid/view/MotionEvent;->recycle()V

    .line 46
    .line 47
    .line 48
    add-int/lit8 v3, v3, 0x1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_0
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 52
    .line 53
    .line 54
    :cond_1
    return-void
.end method

.method private final i(Landroid/view/MotionEvent;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lkar;->e:Landroid/view/View;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lkar;->f:Ljava/util/ArrayList;

    .line 6
    .line 7
    invoke-static {p1}, Landroid/view/MotionEvent;->obtain(Landroid/view/MotionEvent;)Landroid/view/MotionEvent;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method


# virtual methods
.method public final a(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/PointerIcon;
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x22

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    iget-boolean v0, p0, Lkar;->g:Z

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-static {p2}, Lkar;->f(Landroid/view/MotionEvent;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-virtual {p0, p1, p2}, Lkar;->b(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/View;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const/16 p1, 0x3fe

    .line 28
    .line 29
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;I)Landroid/view/PointerIcon;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    const/4 p0, 0x0

    .line 35
    :goto_0
    return-object p0
.end method

.method final b(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/View;
    .locals 2

    .line 1
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p2, v0}, Landroid/view/MotionEvent;->getX(I)F

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    float-to-int v0, v0

    .line 10
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionIndex()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    invoke-virtual {p2, v1}, Landroid/view/MotionEvent;->getY(I)F

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    float-to-int p2, p2

    .line 19
    new-instance v1, Lkap;

    .line 20
    .line 21
    invoke-direct {v1, p0, p1, v0, p2}, Lkap;-><init>(Lkar;Landroid/view/View;II)V

    .line 22
    .line 23
    .line 24
    invoke-static {p1, v1}, Ltrw;->g(Landroid/view/View;Ljava/util/function/Predicate;)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method

.method final c(Landroid/view/View;Lqxf;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lkar;->c:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 2
    .line 3
    if-eq v0, p1, :cond_4

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iput-object v1, v0, Lcom/google/android/libraries/inputmethod/inputview/InputView;->j:Lkar;

    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lkar;->i:Lqxf;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-interface {v0, p0}, Lqxf;->D(Lkar;)V

    .line 15
    .line 16
    .line 17
    :cond_1
    iput-object p2, p0, Lkar;->i:Lqxf;

    .line 18
    .line 19
    iget-boolean v0, p0, Lkar;->g:Z

    .line 20
    .line 21
    if-eqz v0, :cond_2

    .line 22
    .line 23
    invoke-virtual {p0}, Lkar;->d()Z

    .line 24
    .line 25
    .line 26
    :cond_2
    iput-object v1, p0, Lkar;->e:Landroid/view/View;

    .line 27
    .line 28
    iput-object v1, p0, Lkar;->c:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 29
    .line 30
    instance-of v0, p1, Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 31
    .line 32
    if-eqz v0, :cond_3

    .line 33
    .line 34
    check-cast p1, Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 35
    .line 36
    iput-object p1, p0, Lkar;->c:Lcom/google/android/libraries/inputmethod/inputview/InputView;

    .line 37
    .line 38
    iput-object p0, p1, Lcom/google/android/libraries/inputmethod/inputview/InputView;->j:Lkar;

    .line 39
    .line 40
    :cond_3
    if-eqz p2, :cond_4

    .line 41
    .line 42
    invoke-interface {p2, p0}, Lqxf;->C(Lkar;)V

    .line 43
    .line 44
    .line 45
    :cond_4
    return-void
.end method

.method final d()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lkar;->e:Landroid/view/View;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lkar;->e:Landroid/view/View;

    .line 8
    .line 9
    iput-object v0, p0, Lkar;->d:Landroid/view/View;

    .line 10
    .line 11
    iput-boolean v1, p0, Lkar;->g:Z

    .line 12
    .line 13
    iget-object p0, p0, Lkar;->b:Lkaq;

    .line 14
    .line 15
    invoke-interface {p0}, Lkaq;->a()V

    .line 16
    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    :cond_0
    return v1
.end method

.method public final e(Landroid/view/View;Landroid/view/MotionEvent;)Z
    .locals 5

    .line 1
    iget-boolean v0, p0, Lkar;->h:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-nez v0, :cond_b

    .line 5
    .line 6
    if-eqz p1, :cond_b

    .line 7
    .line 8
    invoke-static {p2}, Lkar;->f(Landroid/view/MotionEvent;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_b

    .line 13
    .line 14
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    const/4 v2, 0x1

    .line 19
    if-eqz v0, :cond_6

    .line 20
    .line 21
    const/4 v3, 0x3

    .line 22
    if-eq v0, v2, :cond_3

    .line 23
    .line 24
    const/4 v4, 0x2

    .line 25
    if-eq v0, v4, :cond_0

    .line 26
    .line 27
    if-eq v0, v3, :cond_3

    .line 28
    .line 29
    return v1

    .line 30
    :cond_0
    iget-object v0, p0, Lkar;->e:Landroid/view/View;

    .line 31
    .line 32
    if-eqz v0, :cond_b

    .line 33
    .line 34
    iget-object v0, p0, Lkar;->d:Landroid/view/View;

    .line 35
    .line 36
    if-ne p1, v0, :cond_b

    .line 37
    .line 38
    invoke-direct {p0, p2}, Lkar;->i(Landroid/view/MotionEvent;)V

    .line 39
    .line 40
    .line 41
    iget-boolean p1, p0, Lkar;->g:Z

    .line 42
    .line 43
    if-nez p1, :cond_2

    .line 44
    .line 45
    iget-object p1, p0, Lkar;->f:Ljava/util/ArrayList;

    .line 46
    .line 47
    invoke-virtual {p1}, Ljava/util/ArrayList;->size()I

    .line 48
    .line 49
    .line 50
    move-result p2

    .line 51
    if-lt p2, v4, :cond_2

    .line 52
    .line 53
    invoke-virtual {p1, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p2

    .line 57
    check-cast p2, Landroid/view/MotionEvent;

    .line 58
    .line 59
    invoke-static {p1}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    check-cast p1, Landroid/view/MotionEvent;

    .line 64
    .line 65
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getX()F

    .line 66
    .line 67
    .line 68
    move-result v0

    .line 69
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getX()F

    .line 70
    .line 71
    .line 72
    move-result v3

    .line 73
    sub-float/2addr v0, v3

    .line 74
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getY()F

    .line 75
    .line 76
    .line 77
    move-result p2

    .line 78
    invoke-virtual {p1}, Landroid/view/MotionEvent;->getY()F

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    sub-float/2addr p2, p1

    .line 83
    float-to-double v3, v0

    .line 84
    float-to-double p1, p2

    .line 85
    invoke-static {v3, v4, p1, p2}, Ljava/lang/Math;->hypot(DD)D

    .line 86
    .line 87
    .line 88
    move-result-wide p1

    .line 89
    const-wide/high16 v3, 0x4024000000000000L    # 10.0

    .line 90
    .line 91
    cmpl-double p1, p1, v3

    .line 92
    .line 93
    if-lez p1, :cond_2

    .line 94
    .line 95
    iget-object p1, p0, Lkar;->e:Landroid/view/View;

    .line 96
    .line 97
    if-eqz p1, :cond_2

    .line 98
    .line 99
    invoke-virtual {p1}, Landroid/view/View;->requestFocus()Z

    .line 100
    .line 101
    .line 102
    iget-object p1, p0, Lkar;->b:Lkaq;

    .line 103
    .line 104
    sget-object p2, Lkbe;->b:Locc;

    .line 105
    .line 106
    const-string v0, "onStartStylusHandwriting()"

    .line 107
    .line 108
    invoke-virtual {p2, v0}, Locc;->a(Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    move-object p2, p1

    .line 112
    check-cast p2, Lojv;

    .line 113
    .line 114
    invoke-virtual {p2}, Lojv;->ah()Z

    .line 115
    .line 116
    .line 117
    move-result p2

    .line 118
    if-nez p2, :cond_1

    .line 119
    .line 120
    check-cast p1, Lkbe;

    .line 121
    .line 122
    iget-object p2, p1, Lkbe;->g:Lpfg;

    .line 123
    .line 124
    if-eqz p2, :cond_1

    .line 125
    .line 126
    iput-boolean v2, p1, Lkbe;->o:Z

    .line 127
    .line 128
    invoke-virtual {p1, p2}, Lkbe;->F(Lpfg;)Z

    .line 129
    .line 130
    .line 131
    move-result v1

    .line 132
    :cond_1
    iput-boolean v1, p0, Lkar;->g:Z

    .line 133
    .line 134
    :cond_2
    iget-boolean p1, p0, Lkar;->g:Z

    .line 135
    .line 136
    if-eqz p1, :cond_a

    .line 137
    .line 138
    invoke-direct {p0}, Lkar;->h()V

    .line 139
    .line 140
    .line 141
    goto :goto_2

    .line 142
    :cond_3
    iget-object v0, p0, Lkar;->e:Landroid/view/View;

    .line 143
    .line 144
    if-eqz v0, :cond_b

    .line 145
    .line 146
    iget-object v0, p0, Lkar;->d:Landroid/view/View;

    .line 147
    .line 148
    if-eqz v0, :cond_b

    .line 149
    .line 150
    if-ne v0, p1, :cond_b

    .line 151
    .line 152
    iget-boolean p1, p0, Lkar;->g:Z

    .line 153
    .line 154
    if-eqz p1, :cond_4

    .line 155
    .line 156
    invoke-direct {p0, p2}, Lkar;->i(Landroid/view/MotionEvent;)V

    .line 157
    .line 158
    .line 159
    invoke-direct {p0}, Lkar;->h()V

    .line 160
    .line 161
    .line 162
    goto :goto_2

    .line 163
    :cond_4
    invoke-virtual {p2}, Landroid/view/MotionEvent;->getActionMasked()I

    .line 164
    .line 165
    .line 166
    move-result p1

    .line 167
    if-eq p1, v3, :cond_b

    .line 168
    .line 169
    iput-boolean v2, p0, Lkar;->h:Z

    .line 170
    .line 171
    iget-object p1, p0, Lkar;->f:Ljava/util/ArrayList;

    .line 172
    .line 173
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 174
    .line 175
    .line 176
    move-result p2

    .line 177
    move v2, v1

    .line 178
    :goto_0
    if-ge v2, p2, :cond_5

    .line 179
    .line 180
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    move-result-object v3

    .line 184
    check-cast v3, Landroid/view/MotionEvent;

    .line 185
    .line 186
    invoke-virtual {v0, v3}, Landroid/view/View;->dispatchTouchEvent(Landroid/view/MotionEvent;)Z

    .line 187
    .line 188
    .line 189
    add-int/lit8 v2, v2, 0x1

    .line 190
    .line 191
    goto :goto_0

    .line 192
    :cond_5
    invoke-virtual {p1}, Ljava/util/ArrayList;->clear()V

    .line 193
    .line 194
    .line 195
    iput-boolean v1, p0, Lkar;->h:Z

    .line 196
    .line 197
    const/4 p1, 0x0

    .line 198
    iput-object p1, p0, Lkar;->e:Landroid/view/View;

    .line 199
    .line 200
    goto :goto_3

    .line 201
    :cond_6
    iget-object v0, p0, Lkar;->d:Landroid/view/View;

    .line 202
    .line 203
    if-eqz v0, :cond_7

    .line 204
    .line 205
    if-ne v0, p1, :cond_b

    .line 206
    .line 207
    :cond_7
    iget-boolean v0, p0, Lkar;->g:Z

    .line 208
    .line 209
    if-nez v0, :cond_8

    .line 210
    .line 211
    invoke-virtual {p0, p1, p2}, Lkar;->b(Landroid/view/View;Landroid/view/MotionEvent;)Landroid/view/View;

    .line 212
    .line 213
    .line 214
    move-result-object v0

    .line 215
    if-eqz v0, :cond_9

    .line 216
    .line 217
    invoke-virtual {p1, p2}, Landroid/view/View;->requestUnbufferedDispatch(Landroid/view/MotionEvent;)V

    .line 218
    .line 219
    .line 220
    iput-object v0, p0, Lkar;->e:Landroid/view/View;

    .line 221
    .line 222
    iput-object p1, p0, Lkar;->d:Landroid/view/View;

    .line 223
    .line 224
    invoke-direct {p0, p2}, Lkar;->i(Landroid/view/MotionEvent;)V

    .line 225
    .line 226
    .line 227
    goto :goto_1

    .line 228
    :cond_8
    invoke-virtual {p1, p2}, Landroid/view/View;->requestUnbufferedDispatch(Landroid/view/MotionEvent;)V

    .line 229
    .line 230
    .line 231
    invoke-direct {p0, p2}, Lkar;->i(Landroid/view/MotionEvent;)V

    .line 232
    .line 233
    .line 234
    invoke-direct {p0}, Lkar;->h()V

    .line 235
    .line 236
    .line 237
    :cond_9
    :goto_1
    iget-object p0, p0, Lkar;->e:Landroid/view/View;

    .line 238
    .line 239
    if-eqz p0, :cond_b

    .line 240
    .line 241
    :cond_a
    :goto_2
    move v1, v2

    .line 242
    :cond_b
    :goto_3
    return v1
.end method
