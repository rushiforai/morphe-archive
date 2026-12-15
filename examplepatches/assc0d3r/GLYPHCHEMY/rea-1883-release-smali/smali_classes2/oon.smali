.class public final Loon;
.super Landroid/view/View;
.source "PG"


# static fields
.field public static final i:Lkwf;


# instance fields
.field public final a:Lmph;

.field public b:Loop;

.field public final c:Lool;

.field public d:F

.field public e:Landroid/graphics/PointF;

.field public f:Landroid/graphics/PointF;

.field public g:J

.field public h:Landroid/animation/ValueAnimator;

.field private final j:Ljava/util/List;

.field private final k:[I

.field private final l:Landroid/graphics/Paint;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lkwf;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Loon;->i:Lkwf;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lmph;)V
    .locals 6

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "clock"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-direct {p0, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 12
    .line 13
    .line 14
    iput-object p2, p0, Loon;->a:Lmph;

    .line 15
    .line 16
    new-instance p2, Lool;

    .line 17
    .line 18
    sget-object v0, Loou;->z:Lomh;

    .line 19
    .line 20
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    const-string v1, "getValue(...)"

    .line 25
    .line 26
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 27
    .line 28
    .line 29
    check-cast v0, Ljava/lang/Number;

    .line 30
    .line 31
    invoke-virtual {v0}, Ljava/lang/Number;->doubleValue()D

    .line 32
    .line 33
    .line 34
    move-result-wide v2

    .line 35
    const/4 v0, 0x1

    .line 36
    invoke-static {v2, v3, p1, v0}, Loqe;->d(DLandroid/content/Context;I)D

    .line 37
    .line 38
    .line 39
    move-result-wide v2

    .line 40
    double-to-float v2, v2

    .line 41
    sget-object v3, Loou;->A:Lomh;

    .line 42
    .line 43
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v3

    .line 47
    invoke-static {v3, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    check-cast v3, Ljava/lang/Number;

    .line 51
    .line 52
    invoke-virtual {v3}, Ljava/lang/Number;->doubleValue()D

    .line 53
    .line 54
    .line 55
    move-result-wide v3

    .line 56
    invoke-static {v3, v4, p1, v0}, Loqe;->d(DLandroid/content/Context;I)D

    .line 57
    .line 58
    .line 59
    move-result-wide v3

    .line 60
    double-to-float v3, v3

    .line 61
    sget-object v4, Loou;->B:Lomh;

    .line 62
    .line 63
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v4

    .line 67
    invoke-static {v4, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    check-cast v4, Ljava/lang/Number;

    .line 71
    .line 72
    invoke-virtual {v4}, Ljava/lang/Number;->doubleValue()D

    .line 73
    .line 74
    .line 75
    move-result-wide v4

    .line 76
    invoke-static {v4, v5, p1, v0}, Loqe;->d(DLandroid/content/Context;I)D

    .line 77
    .line 78
    .line 79
    move-result-wide v0

    .line 80
    double-to-float p1, v0

    .line 81
    const/4 v0, 0x0

    .line 82
    invoke-direct {p2, v2, v3, p1, v0}, Lool;-><init>(FFFF)V

    .line 83
    .line 84
    .line 85
    invoke-virtual {p2, p0}, Lool;->setCallback(Landroid/graphics/drawable/Drawable$Callback;)V

    .line 86
    .line 87
    .line 88
    iput-object p2, p0, Loon;->c:Lool;

    .line 89
    .line 90
    new-instance p1, Ljava/util/ArrayList;

    .line 91
    .line 92
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 93
    .line 94
    .line 95
    iput-object p1, p0, Loon;->j:Ljava/util/List;

    .line 96
    .line 97
    const/4 p1, 0x2

    .line 98
    new-array p1, p1, [I

    .line 99
    .line 100
    iput-object p1, p0, Loon;->k:[I

    .line 101
    .line 102
    new-instance p1, Landroid/graphics/Paint;

    .line 103
    .line 104
    invoke-direct {p1}, Landroid/graphics/Paint;-><init>()V

    .line 105
    .line 106
    .line 107
    iput-object p1, p0, Loon;->l:Landroid/graphics/Paint;

    .line 108
    .line 109
    return-void
.end method

.method private final e(J)V
    .locals 11

    .line 1
    sget-object v0, Loou;->ax:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "getValue(...)"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast v0, Ljava/lang/Number;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 15
    .line 16
    .line 17
    move-result-wide v0

    .line 18
    const-wide/16 v2, 0x0

    .line 19
    .line 20
    cmp-long v2, v0, v2

    .line 21
    .line 22
    iget-object p0, p0, Loon;->j:Ljava/util/List;

    .line 23
    .line 24
    if-gtz v2, :cond_0

    .line 25
    .line 26
    invoke-interface {p0}, Ljava/util/List;->clear()V

    .line 27
    .line 28
    .line 29
    goto :goto_1

    .line 30
    :cond_0
    invoke-interface {p0}, Ljava/util/List;->listIterator()Ljava/util/ListIterator;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    :goto_0
    invoke-interface {v2}, Ljava/util/ListIterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-eqz v3, :cond_4

    .line 39
    .line 40
    invoke-interface {v2}, Ljava/util/ListIterator;->nextIndex()I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    invoke-interface {v2}, Ljava/util/ListIterator;->next()Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object v4

    .line 48
    check-cast v4, Loom;

    .line 49
    .line 50
    iget-wide v4, v4, Loom;->b:J

    .line 51
    .line 52
    sub-long v4, p1, v4

    .line 53
    .line 54
    const/4 v6, 0x1

    .line 55
    add-int/2addr v3, v6

    .line 56
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 57
    .line 58
    .line 59
    move-result v7

    .line 60
    const/4 v8, 0x0

    .line 61
    if-ge v3, v7, :cond_1

    .line 62
    .line 63
    invoke-interface {p0, v3}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    check-cast v3, Loom;

    .line 68
    .line 69
    iget-wide v9, v3, Loom;->b:J

    .line 70
    .line 71
    sub-long v9, p1, v9

    .line 72
    .line 73
    cmp-long v3, v9, v0

    .line 74
    .line 75
    if-lez v3, :cond_2

    .line 76
    .line 77
    :cond_1
    move v6, v8

    .line 78
    :cond_2
    cmp-long v3, v4, v0

    .line 79
    .line 80
    if-lez v3, :cond_3

    .line 81
    .line 82
    if-nez v6, :cond_3

    .line 83
    .line 84
    invoke-interface {v2}, Ljava/util/ListIterator;->remove()V

    .line 85
    .line 86
    .line 87
    :cond_3
    goto :goto_0

    .line 88
    :cond_4
    :goto_1
    return-void
.end method

.method private final f(FF)Z
    .locals 1

    .line 1
    iget p0, p0, Loon;->d:F

    .line 2
    .line 3
    const/high16 v0, 0x40000000    # 2.0f

    .line 4
    .line 5
    div-float/2addr p0, v0

    .line 6
    sub-float/2addr p1, p2

    .line 7
    invoke-static {p1}, Ljava/lang/Math;->abs(F)F

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    const/high16 p2, 0x3f800000    # 1.0f

    .line 12
    .line 13
    invoke-static {p0, p2}, Lacyo;->p(FF)F

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    cmpg-float p0, p1, p0

    .line 18
    .line 19
    if-gez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method


# virtual methods
.method public final a(Landroid/graphics/PointF;JLjava/lang/Double;)V
    .locals 5

    .line 1
    sget-object v0, Loou;->ax:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Number;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Number;->longValue()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    const-wide/16 v2, 0x0

    .line 14
    .line 15
    cmp-long v0, v0, v2

    .line 16
    .line 17
    if-lez v0, :cond_3

    .line 18
    .line 19
    invoke-direct {p0, p2, p3}, Loon;->e(J)V

    .line 20
    .line 21
    .line 22
    iget-object v0, p0, Loon;->f:Landroid/graphics/PointF;

    .line 23
    .line 24
    iget-object v1, p0, Loon;->j:Ljava/util/List;

    .line 25
    .line 26
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    if-eqz v0, :cond_0

    .line 33
    .line 34
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-nez v2, :cond_0

    .line 39
    .line 40
    new-instance v2, Loom;

    .line 41
    .line 42
    invoke-static {v0}, Loqe;->e(Landroid/graphics/PointF;)Landroid/graphics/PointF;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    iget-wide v3, p0, Loon;->g:J

    .line 47
    .line 48
    invoke-direct {v2, v0, v3, v4, p4}, Loom;-><init>(Landroid/graphics/PointF;JLjava/lang/Double;)V

    .line 49
    .line 50
    .line 51
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    :cond_0
    invoke-static {p1}, Loqe;->e(Landroid/graphics/PointF;)Landroid/graphics/PointF;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    iput-object v0, p0, Loon;->f:Landroid/graphics/PointF;

    .line 59
    .line 60
    iput-wide p2, p0, Loon;->g:J

    .line 61
    .line 62
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    new-instance v2, Loom;

    .line 67
    .line 68
    invoke-static {p1}, Loqe;->e(Landroid/graphics/PointF;)Landroid/graphics/PointF;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    invoke-direct {v2, v3, p2, p3, p4}, Loom;-><init>(Landroid/graphics/PointF;JLjava/lang/Double;)V

    .line 73
    .line 74
    .line 75
    if-lez v0, :cond_2

    .line 76
    .line 77
    add-int/lit8 p2, v0, -0x1

    .line 78
    .line 79
    invoke-interface {v1, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object p3

    .line 83
    check-cast p3, Loom;

    .line 84
    .line 85
    iget-object p3, p3, Loom;->a:Landroid/graphics/PointF;

    .line 86
    .line 87
    invoke-static {p3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result p3

    .line 91
    if-eqz p3, :cond_2

    .line 92
    .line 93
    const/4 p3, 0x1

    .line 94
    if-eq v0, p3, :cond_1

    .line 95
    .line 96
    add-int/lit8 v0, v0, -0x2

    .line 97
    .line 98
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p3

    .line 102
    check-cast p3, Loom;

    .line 103
    .line 104
    iget-object p3, p3, Loom;->a:Landroid/graphics/PointF;

    .line 105
    .line 106
    invoke-static {p3, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result p1

    .line 110
    if-eqz p1, :cond_2

    .line 111
    .line 112
    :cond_1
    invoke-interface {v1, p2, v2}, Ljava/util/List;->set(ILjava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    goto :goto_0

    .line 116
    :cond_2
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    :goto_0
    invoke-virtual {p0}, Loon;->invalidate()V

    .line 120
    .line 121
    .line 122
    :cond_3
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Loon;->f:Landroid/graphics/PointF;

    .line 3
    .line 4
    const-wide/16 v0, 0x0

    .line 5
    .line 6
    iput-wide v0, p0, Loon;->g:J

    .line 7
    .line 8
    iget-object v0, p0, Loon;->j:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0}, Loon;->invalidate()V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final c(FJ)V
    .locals 3

    .line 1
    iget-object v0, p0, Loon;->h:Landroid/animation/ValueAnimator;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Landroid/animation/ValueAnimator;->cancel()V

    .line 6
    .line 7
    .line 8
    :cond_0
    sget v0, Ladba;->b:I

    .line 9
    .line 10
    const-wide/16 v0, 0x0

    .line 11
    .line 12
    invoke-static {p2, p3, v0, v1}, La;->q(JJ)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    iget-object v1, p0, Loon;->c:Lool;

    .line 17
    .line 18
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-virtual {v1, p1}, Lool;->b(F)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {p0}, Loon;->invalidate()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget v0, v1, Lool;->a:F

    .line 28
    .line 29
    const/4 v1, 0x2

    .line 30
    new-array v1, v1, [F

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    aput v0, v1, v2

    .line 34
    .line 35
    const/4 v0, 0x1

    .line 36
    aput p1, v1, v0

    .line 37
    .line 38
    invoke-static {v1}, Landroid/animation/ValueAnimator;->ofFloat([F)Landroid/animation/ValueAnimator;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-static {p2, p3}, Ladba;->d(J)J

    .line 43
    .line 44
    .line 45
    move-result-wide p2

    .line 46
    invoke-virtual {p1, p2, p3}, Landroid/animation/ValueAnimator;->setDuration(J)Landroid/animation/ValueAnimator;

    .line 47
    .line 48
    .line 49
    new-instance p2, Lnxf;

    .line 50
    .line 51
    const/4 p3, 0x4

    .line 52
    invoke-direct {p2, p0, p3}, Lnxf;-><init>(Ljava/lang/Object;I)V

    .line 53
    .line 54
    .line 55
    invoke-virtual {p1, p2}, Landroid/animation/ValueAnimator;->addUpdateListener(Landroid/animation/ValueAnimator$AnimatorUpdateListener;)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p1}, Landroid/animation/ValueAnimator;->start()V

    .line 59
    .line 60
    .line 61
    iput-object p1, p0, Loon;->h:Landroid/animation/ValueAnimator;

    .line 62
    .line 63
    :goto_0
    return-void
.end method

.method public final d(Loop;)V
    .locals 1

    .line 1
    iget-object v0, p0, Loon;->b:Loop;

    .line 2
    .line 3
    invoke-static {v0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    iput-object p1, p0, Loon;->b:Loop;

    .line 10
    .line 11
    iget-object v0, p0, Loon;->c:Lool;

    .line 12
    .line 13
    iget p1, p1, Loop;->f:I

    .line 14
    .line 15
    invoke-virtual {v0, p1}, Lool;->a(I)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0}, Loon;->invalidate()V

    .line 19
    .line 20
    .line 21
    :cond_0
    return-void
.end method

.method protected final onDraw(Landroid/graphics/Canvas;)V
    .locals 50

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    const-string v2, "canvas"

    .line 6
    .line 7
    invoke-static {v1, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-super/range {p0 .. p1}, Landroid/view/View;->onDraw(Landroid/graphics/Canvas;)V

    .line 11
    .line 12
    .line 13
    iget-object v7, v0, Loon;->k:[I

    .line 14
    .line 15
    invoke-virtual {v0, v7}, Loon;->getLocationOnScreen([I)V

    .line 16
    .line 17
    .line 18
    iget-object v2, v0, Loon;->a:Lmph;

    .line 19
    .line 20
    invoke-interface {v2}, Lmph;->d()Lj$/time/Duration;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-virtual {v2}, Lj$/time/Duration;->toMillis()J

    .line 25
    .line 26
    .line 27
    move-result-wide v8

    .line 28
    sget-object v2, Loou;->ax:Lomh;

    .line 29
    .line 30
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    const-string v3, "getValue(...)"

    .line 35
    .line 36
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    check-cast v2, Ljava/lang/Number;

    .line 40
    .line 41
    invoke-virtual {v2}, Ljava/lang/Number;->longValue()J

    .line 42
    .line 43
    .line 44
    move-result-wide v10

    .line 45
    invoke-direct {v0, v8, v9}, Loon;->e(J)V

    .line 46
    .line 47
    .line 48
    iget-object v2, v0, Loon;->b:Loop;

    .line 49
    .line 50
    if-eqz v2, :cond_0

    .line 51
    .line 52
    iget v2, v2, Loop;->f:I

    .line 53
    .line 54
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    move-object v13, v2

    .line 59
    goto :goto_0

    .line 60
    :cond_0
    const/4 v13, 0x0

    .line 61
    :goto_0
    if-eqz v13, :cond_1

    .line 62
    .line 63
    invoke-virtual {v13}, Ljava/lang/Integer;->intValue()I

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    invoke-static {v2}, Landroid/graphics/Color;->alpha(I)I

    .line 68
    .line 69
    .line 70
    move-result v2

    .line 71
    int-to-double v4, v2

    .line 72
    sget-object v2, Loou;->aA:Lomh;

    .line 73
    .line 74
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    check-cast v2, Ljava/lang/Number;

    .line 82
    .line 83
    invoke-virtual {v2}, Ljava/lang/Number;->doubleValue()D

    .line 84
    .line 85
    .line 86
    move-result-wide v15

    .line 87
    const-wide/16 v17, 0x0

    .line 88
    .line 89
    const-wide/high16 v19, 0x3ff0000000000000L    # 1.0

    .line 90
    .line 91
    invoke-static/range {v15 .. v20}, Lacyo;->o(DDD)D

    .line 92
    .line 93
    .line 94
    move-result-wide v2

    .line 95
    mul-double/2addr v4, v2

    .line 96
    double-to-int v2, v4

    .line 97
    move v15, v2

    .line 98
    goto :goto_1

    .line 99
    :cond_1
    const/4 v15, 0x0

    .line 100
    :goto_1
    const-wide/16 v16, 0x0

    .line 101
    .line 102
    cmp-long v2, v10, v16

    .line 103
    .line 104
    const/4 v3, 0x1

    .line 105
    if-lez v2, :cond_13

    .line 106
    .line 107
    if-eqz v13, :cond_13

    .line 108
    .line 109
    if-lez v15, :cond_13

    .line 110
    .line 111
    iget-object v2, v0, Loon;->j:Ljava/util/List;

    .line 112
    .line 113
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 114
    .line 115
    .line 116
    move-result v4

    .line 117
    const/4 v5, 0x2

    .line 118
    if-lt v4, v5, :cond_13

    .line 119
    .line 120
    sget-object v4, Loou;->ay:Lomh;

    .line 121
    .line 122
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v4

    .line 126
    check-cast v4, Ljava/lang/Number;

    .line 127
    .line 128
    move/from16 v18, v5

    .line 129
    .line 130
    invoke-virtual {v4}, Ljava/lang/Number;->longValue()J

    .line 131
    .line 132
    .line 133
    move-result-wide v5

    .line 134
    long-to-double v4, v5

    .line 135
    invoke-virtual {v0}, Loon;->getContext()Landroid/content/Context;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    const-string v12, "getContext(...)"

    .line 140
    .line 141
    invoke-static {v6, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 142
    .line 143
    .line 144
    invoke-static {v4, v5, v6, v3}, Loqe;->d(DLandroid/content/Context;I)D

    .line 145
    .line 146
    .line 147
    move-result-wide v20

    .line 148
    const-string v4, "<this>"

    .line 149
    .line 150
    invoke-static {v2, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 151
    .line 152
    .line 153
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 154
    .line 155
    .line 156
    move-result-object v2

    .line 157
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 158
    .line 159
    .line 160
    move-result v4

    .line 161
    if-nez v4, :cond_2

    .line 162
    .line 163
    sget-object v2, Lacuo;->a:Lacuo;

    .line 164
    .line 165
    goto :goto_3

    .line 166
    :cond_2
    new-instance v4, Ljava/util/ArrayList;

    .line 167
    .line 168
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 169
    .line 170
    .line 171
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 172
    .line 173
    .line 174
    move-result-object v5

    .line 175
    :goto_2
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 176
    .line 177
    .line 178
    move-result v6

    .line 179
    if-eqz v6, :cond_3

    .line 180
    .line 181
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v6

    .line 185
    move/from16 v22, v3

    .line 186
    .line 187
    new-instance v3, Lactk;

    .line 188
    .line 189
    invoke-direct {v3, v5, v6}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    invoke-interface {v4, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 193
    .line 194
    .line 195
    move-object v5, v6

    .line 196
    move/from16 v3, v22

    .line 197
    .line 198
    goto :goto_2

    .line 199
    :cond_3
    move-object v2, v4

    .line 200
    :goto_3
    move/from16 v22, v3

    .line 201
    .line 202
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 203
    .line 204
    .line 205
    move-result-object v3

    .line 206
    const-wide/16 v23, 0x0

    .line 207
    .line 208
    move/from16 v26, v15

    .line 209
    .line 210
    move-wide/from16 v4, v16

    .line 211
    .line 212
    move-wide/from16 v14, v23

    .line 213
    .line 214
    const/16 v25, 0x0

    .line 215
    .line 216
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 217
    .line 218
    .line 219
    move-result v6

    .line 220
    const/16 v27, 0x0

    .line 221
    .line 222
    if-eqz v6, :cond_6

    .line 223
    .line 224
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v6

    .line 228
    check-cast v6, Lactk;

    .line 229
    .line 230
    iget-object v1, v6, Lactk;->a:Ljava/lang/Object;

    .line 231
    .line 232
    check-cast v1, Loom;

    .line 233
    .line 234
    iget-object v6, v6, Lactk;->b:Ljava/lang/Object;

    .line 235
    .line 236
    check-cast v6, Loom;

    .line 237
    .line 238
    move-object/from16 v28, v2

    .line 239
    .line 240
    iget-object v2, v1, Loom;->a:Landroid/graphics/PointF;

    .line 241
    .line 242
    move-object/from16 v29, v3

    .line 243
    .line 244
    iget v3, v2, Landroid/graphics/PointF;->y:F

    .line 245
    .line 246
    move-object/from16 v30, v7

    .line 247
    .line 248
    iget-object v7, v6, Loom;->a:Landroid/graphics/PointF;

    .line 249
    .line 250
    move-wide/from16 v31, v8

    .line 251
    .line 252
    iget v8, v7, Landroid/graphics/PointF;->y:F

    .line 253
    .line 254
    invoke-direct {v0, v3, v8}, Loon;->f(FF)Z

    .line 255
    .line 256
    .line 257
    move-result v3

    .line 258
    invoke-static {v2, v7}, Lkwf;->r(Landroid/graphics/PointF;Landroid/graphics/PointF;)F

    .line 259
    .line 260
    .line 261
    move-result v2

    .line 262
    iget-wide v6, v6, Loom;->b:J

    .line 263
    .line 264
    iget-wide v8, v1, Loom;->b:J

    .line 265
    .line 266
    sub-long/2addr v6, v8

    .line 267
    cmpl-float v1, v2, v27

    .line 268
    .line 269
    if-lez v1, :cond_5

    .line 270
    .line 271
    if-nez v3, :cond_4

    .line 272
    .line 273
    float-to-double v8, v2

    .line 274
    cmpg-double v1, v8, v20

    .line 275
    .line 276
    if-gtz v1, :cond_5

    .line 277
    .line 278
    :cond_4
    cmp-long v1, v6, v16

    .line 279
    .line 280
    if-ltz v1, :cond_5

    .line 281
    .line 282
    cmp-long v1, v6, v10

    .line 283
    .line 284
    if-gtz v1, :cond_5

    .line 285
    .line 286
    float-to-double v1, v2

    .line 287
    add-double/2addr v14, v1

    .line 288
    add-long/2addr v4, v6

    .line 289
    :cond_5
    move-object/from16 v2, v28

    .line 290
    .line 291
    move-object/from16 v3, v29

    .line 292
    .line 293
    move-object/from16 v7, v30

    .line 294
    .line 295
    move-wide/from16 v8, v31

    .line 296
    .line 297
    goto :goto_4

    .line 298
    :cond_6
    move-object/from16 v28, v2

    .line 299
    .line 300
    move-object/from16 v30, v7

    .line 301
    .line 302
    move-wide/from16 v31, v8

    .line 303
    .line 304
    cmp-long v1, v4, v16

    .line 305
    .line 306
    const-wide v33, 0x408f400000000000L    # 1000.0

    .line 307
    .line 308
    .line 309
    .line 310
    .line 311
    if-lez v1, :cond_7

    .line 312
    .line 313
    invoke-virtual {v0}, Loon;->getContext()Landroid/content/Context;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    invoke-static {v1, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    invoke-static {v14, v15, v1}, Loqe;->c(DLandroid/content/Context;)D

    .line 321
    .line 322
    .line 323
    move-result-wide v1

    .line 324
    mul-double v1, v1, v33

    .line 325
    .line 326
    long-to-double v3, v4

    .line 327
    div-double/2addr v1, v3

    .line 328
    goto :goto_5

    .line 329
    :cond_7
    cmpl-double v1, v14, v23

    .line 330
    .line 331
    if-lez v1, :cond_8

    .line 332
    .line 333
    const-wide/high16 v14, 0x7ff0000000000000L    # Double.POSITIVE_INFINITY

    .line 334
    .line 335
    goto :goto_6

    .line 336
    :cond_8
    move-wide/from16 v1, v23

    .line 337
    .line 338
    :goto_5
    move-wide v14, v1

    .line 339
    :goto_6
    invoke-interface/range {v28 .. v28}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 340
    .line 341
    .line 342
    move-result-object v9

    .line 343
    :goto_7
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 344
    .line 345
    .line 346
    move-result v1

    .line 347
    if-eqz v1, :cond_12

    .line 348
    .line 349
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v1

    .line 353
    check-cast v1, Lactk;

    .line 354
    .line 355
    iget-object v2, v1, Lactk;->a:Ljava/lang/Object;

    .line 356
    .line 357
    check-cast v2, Loom;

    .line 358
    .line 359
    iget-object v1, v1, Lactk;->b:Ljava/lang/Object;

    .line 360
    .line 361
    check-cast v1, Loom;

    .line 362
    .line 363
    iget-object v3, v2, Loom;->a:Landroid/graphics/PointF;

    .line 364
    .line 365
    invoke-virtual {v13}, Ljava/lang/Integer;->intValue()I

    .line 366
    .line 367
    .line 368
    move-result v4

    .line 369
    iget v5, v3, Landroid/graphics/PointF;->y:F

    .line 370
    .line 371
    iget-object v6, v1, Loom;->a:Landroid/graphics/PointF;

    .line 372
    .line 373
    iget v7, v6, Landroid/graphics/PointF;->y:F

    .line 374
    .line 375
    invoke-direct {v0, v5, v7}, Loon;->f(FF)Z

    .line 376
    .line 377
    .line 378
    move-result v5

    .line 379
    invoke-static {v3, v6}, Lkwf;->r(Landroid/graphics/PointF;Landroid/graphics/PointF;)F

    .line 380
    .line 381
    .line 382
    move-result v7

    .line 383
    cmpg-float v8, v7, v27

    .line 384
    .line 385
    move-object/from16 v35, v9

    .line 386
    .line 387
    if-eqz v8, :cond_10

    .line 388
    .line 389
    if-nez v5, :cond_9

    .line 390
    .line 391
    float-to-double v8, v7

    .line 392
    cmpl-double v8, v8, v20

    .line 393
    .line 394
    if-gtz v8, :cond_10

    .line 395
    .line 396
    :cond_9
    iget-wide v8, v1, Loom;->b:J

    .line 397
    .line 398
    move-wide/from16 v36, v8

    .line 399
    .line 400
    iget-wide v8, v2, Loom;->b:J

    .line 401
    .line 402
    move-object/from16 v38, v13

    .line 403
    .line 404
    move-wide/from16 v39, v14

    .line 405
    .line 406
    sub-long v13, v36, v8

    .line 407
    .line 408
    cmp-long v15, v13, v16

    .line 409
    .line 410
    if-lez v15, :cond_a

    .line 411
    .line 412
    move v15, v4

    .line 413
    move/from16 v41, v5

    .line 414
    .line 415
    float-to-double v4, v7

    .line 416
    invoke-virtual {v0}, Loon;->getContext()Landroid/content/Context;

    .line 417
    .line 418
    .line 419
    move-result-object v7

    .line 420
    invoke-static {v7, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 421
    .line 422
    .line 423
    invoke-static {v4, v5, v7}, Loqe;->c(DLandroid/content/Context;)D

    .line 424
    .line 425
    .line 426
    move-result-wide v4

    .line 427
    mul-double v4, v4, v33

    .line 428
    .line 429
    long-to-double v13, v13

    .line 430
    div-double/2addr v4, v13

    .line 431
    goto :goto_8

    .line 432
    :cond_a
    move v15, v4

    .line 433
    move/from16 v41, v5

    .line 434
    .line 435
    cmpl-float v4, v7, v27

    .line 436
    .line 437
    if-lez v4, :cond_b

    .line 438
    .line 439
    const-wide/high16 v4, 0x7ff0000000000000L    # Double.POSITIVE_INFINITY

    .line 440
    .line 441
    goto :goto_8

    .line 442
    :cond_b
    move-wide/from16 v4, v23

    .line 443
    .line 444
    :goto_8
    iget-object v2, v2, Loom;->c:Ljava/lang/Double;

    .line 445
    .line 446
    if-eqz v2, :cond_c

    .line 447
    .line 448
    invoke-virtual {v2}, Ljava/lang/Double;->doubleValue()D

    .line 449
    .line 450
    .line 451
    move-result-wide v13

    .line 452
    goto :goto_9

    .line 453
    :cond_c
    move-wide/from16 v13, v23

    .line 454
    .line 455
    :goto_9
    iget-object v1, v1, Loom;->c:Ljava/lang/Double;

    .line 456
    .line 457
    if-eqz v1, :cond_d

    .line 458
    .line 459
    invoke-virtual {v1}, Ljava/lang/Double;->doubleValue()D

    .line 460
    .line 461
    .line 462
    move-result-wide v1

    .line 463
    goto :goto_a

    .line 464
    :cond_d
    move-wide/from16 v1, v23

    .line 465
    .line 466
    :goto_a
    const/4 v7, 0x3

    .line 467
    move-wide/from16 v42, v1

    .line 468
    .line 469
    new-array v1, v7, [D

    .line 470
    .line 471
    aput-wide v42, v1, v25

    .line 472
    .line 473
    aput-wide v4, v1, v22

    .line 474
    .line 475
    aput-wide v39, v1, v18

    .line 476
    .line 477
    move/from16 v2, v25

    .line 478
    .line 479
    :goto_b
    if-ge v2, v7, :cond_e

    .line 480
    .line 481
    aget-wide v4, v1, v2

    .line 482
    .line 483
    invoke-static {v13, v14, v4, v5}, Ljava/lang/Math;->max(DD)D

    .line 484
    .line 485
    .line 486
    move-result-wide v13

    .line 487
    add-int/lit8 v2, v2, 0x1

    .line 488
    .line 489
    goto :goto_b

    .line 490
    :cond_e
    sget-object v1, Loou;->az:Lomh;

    .line 491
    .line 492
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 493
    .line 494
    .line 495
    move-result-object v1

    .line 496
    check-cast v1, Ljava/lang/Number;

    .line 497
    .line 498
    invoke-virtual {v1}, Ljava/lang/Number;->doubleValue()D

    .line 499
    .line 500
    .line 501
    move-result-wide v1

    .line 502
    cmpg-double v1, v13, v1

    .line 503
    .line 504
    if-ltz v1, :cond_11

    .line 505
    .line 506
    const-wide/16 v1, -0x19

    .line 507
    .line 508
    add-long v1, v36, v1

    .line 509
    .line 510
    invoke-static {v8, v9, v1, v2}, Lacyo;->v(JJ)J

    .line 511
    .line 512
    .line 513
    move-result-wide v1

    .line 514
    sub-long v8, v31, v1

    .line 515
    .line 516
    long-to-float v1, v10

    .line 517
    move/from16 v14, v26

    .line 518
    .line 519
    int-to-float v2, v14

    .line 520
    long-to-float v4, v8

    .line 521
    div-float/2addr v4, v1

    .line 522
    const/high16 v5, 0x3f800000    # 1.0f

    .line 523
    .line 524
    sub-float v4, v5, v4

    .line 525
    .line 526
    mul-float/2addr v4, v2

    .line 527
    float-to-int v4, v4

    .line 528
    const/16 v7, 0xff

    .line 529
    .line 530
    move/from16 v8, v25

    .line 531
    .line 532
    invoke-static {v4, v8, v7}, Lacyo;->u(III)I

    .line 533
    .line 534
    .line 535
    move-result v4

    .line 536
    move v13, v5

    .line 537
    move-object v9, v6

    .line 538
    sub-long v5, v31, v36

    .line 539
    .line 540
    long-to-float v5, v5

    .line 541
    div-float/2addr v5, v1

    .line 542
    sub-float v5, v13, v5

    .line 543
    .line 544
    mul-float/2addr v2, v5

    .line 545
    float-to-int v1, v2

    .line 546
    invoke-static {v1, v8, v7}, Lacyo;->u(III)I

    .line 547
    .line 548
    .line 549
    move-result v1

    .line 550
    iget v2, v3, Landroid/graphics/PointF;->x:F

    .line 551
    .line 552
    aget v5, v30, v8

    .line 553
    .line 554
    int-to-float v5, v5

    .line 555
    sub-float/2addr v2, v5

    .line 556
    iget v3, v3, Landroid/graphics/PointF;->y:F

    .line 557
    .line 558
    aget v5, v30, v22

    .line 559
    .line 560
    int-to-float v5, v5

    .line 561
    sub-float/2addr v3, v5

    .line 562
    iget v5, v9, Landroid/graphics/PointF;->x:F

    .line 563
    .line 564
    aget v6, v30, v8

    .line 565
    .line 566
    int-to-float v6, v6

    .line 567
    sub-float v45, v5, v6

    .line 568
    .line 569
    iget v5, v9, Landroid/graphics/PointF;->y:F

    .line 570
    .line 571
    aget v6, v30, v22

    .line 572
    .line 573
    int-to-float v6, v6

    .line 574
    sub-float v46, v5, v6

    .line 575
    .line 576
    iget-object v6, v0, Loon;->l:Landroid/graphics/Paint;

    .line 577
    .line 578
    new-instance v42, Landroid/graphics/LinearGradient;

    .line 579
    .line 580
    invoke-static {v15, v4}, Lbky;->d(II)I

    .line 581
    .line 582
    .line 583
    move-result v47

    .line 584
    invoke-static {v15, v1}, Lbky;->d(II)I

    .line 585
    .line 586
    .line 587
    move-result v48

    .line 588
    sget-object v49, Landroid/graphics/Shader$TileMode;->CLAMP:Landroid/graphics/Shader$TileMode;

    .line 589
    .line 590
    move/from16 v43, v2

    .line 591
    .line 592
    move/from16 v44, v3

    .line 593
    .line 594
    invoke-direct/range {v42 .. v49}, Landroid/graphics/LinearGradient;-><init>(FFFFIILandroid/graphics/Shader$TileMode;)V

    .line 595
    .line 596
    .line 597
    move-object/from16 v1, v42

    .line 598
    .line 599
    move/from16 v4, v45

    .line 600
    .line 601
    invoke-virtual {v6, v1}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 602
    .line 603
    .line 604
    iget v1, v0, Loon;->d:F

    .line 605
    .line 606
    if-nez v41, :cond_f

    .line 607
    .line 608
    const/high16 v5, 0x40800000    # 4.0f

    .line 609
    .line 610
    div-float/2addr v1, v5

    .line 611
    :cond_f
    invoke-virtual {v6, v1}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 612
    .line 613
    .line 614
    move-object/from16 v1, p1

    .line 615
    .line 616
    move/from16 v5, v46

    .line 617
    .line 618
    invoke-virtual/range {v1 .. v6}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 619
    .line 620
    .line 621
    goto :goto_c

    .line 622
    :cond_10
    move-object/from16 v38, v13

    .line 623
    .line 624
    move-wide/from16 v39, v14

    .line 625
    .line 626
    :cond_11
    move/from16 v14, v26

    .line 627
    .line 628
    :goto_c
    move/from16 v26, v14

    .line 629
    .line 630
    move-object/from16 v9, v35

    .line 631
    .line 632
    move-object/from16 v13, v38

    .line 633
    .line 634
    move-wide/from16 v14, v39

    .line 635
    .line 636
    const/16 v25, 0x0

    .line 637
    .line 638
    goto/16 :goto_7

    .line 639
    .line 640
    :cond_12
    move-object/from16 v1, p1

    .line 641
    .line 642
    iget-object v2, v0, Loon;->l:Landroid/graphics/Paint;

    .line 643
    .line 644
    const/4 v3, 0x0

    .line 645
    invoke-virtual {v2, v3}, Landroid/graphics/Paint;->setShader(Landroid/graphics/Shader;)Landroid/graphics/Shader;

    .line 646
    .line 647
    .line 648
    goto :goto_d

    .line 649
    :cond_13
    move/from16 v22, v3

    .line 650
    .line 651
    move-object/from16 v30, v7

    .line 652
    .line 653
    :goto_d
    iget-object v2, v0, Loon;->e:Landroid/graphics/PointF;

    .line 654
    .line 655
    if-eqz v2, :cond_14

    .line 656
    .line 657
    iget v3, v2, Landroid/graphics/PointF;->x:F

    .line 658
    .line 659
    const/16 v25, 0x0

    .line 660
    .line 661
    aget v4, v30, v25

    .line 662
    .line 663
    int-to-float v4, v4

    .line 664
    sub-float/2addr v3, v4

    .line 665
    iget v2, v2, Landroid/graphics/PointF;->y:F

    .line 666
    .line 667
    aget v4, v30, v22

    .line 668
    .line 669
    int-to-float v4, v4

    .line 670
    sub-float/2addr v2, v4

    .line 671
    invoke-virtual {v1}, Landroid/graphics/Canvas;->save()I

    .line 672
    .line 673
    .line 674
    move-result v4

    .line 675
    invoke-virtual {v1, v3, v2}, Landroid/graphics/Canvas;->translate(FF)V

    .line 676
    .line 677
    .line 678
    :try_start_0
    iget-object v2, v0, Loon;->c:Lool;

    .line 679
    .line 680
    invoke-virtual {v2, v1}, Lool;->draw(Landroid/graphics/Canvas;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 681
    .line 682
    .line 683
    invoke-virtual {v1, v4}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 684
    .line 685
    .line 686
    goto :goto_e

    .line 687
    :catchall_0
    move-exception v0

    .line 688
    invoke-virtual {v1, v4}, Landroid/graphics/Canvas;->restoreToCount(I)V

    .line 689
    .line 690
    .line 691
    throw v0

    .line 692
    :cond_14
    :goto_e
    iget-object v1, v0, Loon;->j:Ljava/util/List;

    .line 693
    .line 694
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 695
    .line 696
    .line 697
    move-result v1

    .line 698
    if-nez v1, :cond_15

    .line 699
    .line 700
    invoke-virtual {v0}, Loon;->postInvalidateOnAnimation()V

    .line 701
    .line 702
    .line 703
    :cond_15
    return-void
.end method

.method protected final verifyDrawable(Landroid/graphics/drawable/Drawable;)Z
    .locals 1

    .line 1
    const-string v0, "who"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-super {p0, p1}, Landroid/view/View;->verifyDrawable(Landroid/graphics/drawable/Drawable;)Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Loon;->c:Lool;

    .line 13
    .line 14
    if-eq p1, p0, :cond_0

    .line 15
    .line 16
    const/4 p0, 0x0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 p0, 0x1

    .line 19
    :goto_0
    return p0
.end method
