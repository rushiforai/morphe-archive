.class public final Lpzk;
.super Landroid/view/View;
.source "PG"


# instance fields
.field public a:Z

.field public b:Lni;

.field public c:Lni;

.field private final d:Landroid/graphics/Paint;

.field private final e:Landroid/graphics/Paint;

.field private final f:Landroid/graphics/Paint;

.field private final g:Landroid/graphics/Point;

.field private final h:Landroid/graphics/Point;

.field private final i:F


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 5

    .line 1
    invoke-direct {p0, p1}, Landroid/view/View;-><init>(Landroid/content/Context;)V

    .line 2
    .line 3
    .line 4
    new-instance v0, Landroid/graphics/Paint;

    .line 5
    .line 6
    invoke-direct {v0}, Landroid/graphics/Paint;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lpzk;->d:Landroid/graphics/Paint;

    .line 10
    .line 11
    new-instance v1, Landroid/graphics/Paint;

    .line 12
    .line 13
    invoke-direct {v1}, Landroid/graphics/Paint;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lpzk;->e:Landroid/graphics/Paint;

    .line 17
    .line 18
    new-instance v2, Landroid/graphics/Paint;

    .line 19
    .line 20
    invoke-direct {v2}, Landroid/graphics/Paint;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v2, p0, Lpzk;->f:Landroid/graphics/Paint;

    .line 24
    .line 25
    new-instance v3, Landroid/graphics/Point;

    .line 26
    .line 27
    invoke-direct {v3}, Landroid/graphics/Point;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v3, p0, Lpzk;->g:Landroid/graphics/Point;

    .line 31
    .line 32
    new-instance v3, Landroid/graphics/Point;

    .line 33
    .line 34
    invoke-direct {v3}, Landroid/graphics/Point;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object v3, p0, Lpzk;->h:Landroid/graphics/Point;

    .line 38
    .line 39
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    const/high16 v3, -0x10000

    .line 44
    .line 45
    invoke-virtual {v0, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 46
    .line 47
    .line 48
    sget-object v4, Landroid/graphics/Paint$Style;->FILL_AND_STROKE:Landroid/graphics/Paint$Style;

    .line 49
    .line 50
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 51
    .line 52
    .line 53
    const/high16 v4, 0x3f800000    # 1.0f

    .line 54
    .line 55
    invoke-virtual {v0, v4}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 56
    .line 57
    .line 58
    invoke-virtual {v1, v3}, Landroid/graphics/Paint;->setColor(I)V

    .line 59
    .line 60
    .line 61
    sget-object v0, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 62
    .line 63
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 64
    .line 65
    .line 66
    const/high16 v0, 0x40000000    # 2.0f

    .line 67
    .line 68
    invoke-virtual {v1, v0}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 69
    .line 70
    .line 71
    const v1, 0x7f06060b

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1, v1}, Landroid/content/res/Resources;->getColor(I)I

    .line 75
    .line 76
    .line 77
    move-result v1

    .line 78
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setColor(I)V

    .line 79
    .line 80
    .line 81
    sget-object v1, Landroid/graphics/Paint$Style;->STROKE:Landroid/graphics/Paint$Style;

    .line 82
    .line 83
    invoke-virtual {v2, v1}, Landroid/graphics/Paint;->setStyle(Landroid/graphics/Paint$Style;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v2, v0}, Landroid/graphics/Paint;->setStrokeWidth(F)V

    .line 87
    .line 88
    .line 89
    const v0, 0x7f07040d

    .line 90
    .line 91
    .line 92
    invoke-virtual {p1, v0}, Landroid/content/res/Resources;->getDimensionPixelSize(I)I

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    int-to-float p1, p1

    .line 97
    iput p1, p0, Lpzk;->i:F

    .line 98
    .line 99
    return-void
.end method

.method private final b(Landroid/graphics/Canvas;Lni;Landroid/graphics/Paint;)V
    .locals 10

    .line 1
    iget v0, p2, Lni;->a:I

    .line 2
    .line 3
    invoke-virtual {p2}, Lni;->f()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    sub-int v1, v0, v1

    .line 8
    .line 9
    invoke-virtual {p2}, Lni;->h()I

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    int-to-float v3, v2

    .line 14
    invoke-virtual {p2}, Lni;->g()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    sub-int v0, v2, v0

    .line 19
    .line 20
    invoke-virtual {p2}, Lni;->i()I

    .line 21
    .line 22
    .line 23
    move-result p2

    .line 24
    int-to-float p2, p2

    .line 25
    invoke-virtual {p0}, Lpzk;->getHeight()I

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    int-to-float v8, v2

    .line 30
    const/4 v6, 0x0

    .line 31
    int-to-float v5, v1

    .line 32
    move v7, v5

    .line 33
    move-object v4, p1

    .line 34
    move-object v9, p3

    .line 35
    invoke-virtual/range {v4 .. v9}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Lpzk;->getHeight()I

    .line 39
    .line 40
    .line 41
    move-result p1

    .line 42
    int-to-float v6, p1

    .line 43
    move-object v2, v4

    .line 44
    const/4 v4, 0x0

    .line 45
    move v5, v3

    .line 46
    move-object v7, v9

    .line 47
    invoke-virtual/range {v2 .. v7}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 48
    .line 49
    .line 50
    move-object v4, v2

    .line 51
    invoke-virtual {p0}, Lpzk;->getHeight()I

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    int-to-float v8, p1

    .line 56
    const/4 v6, 0x0

    .line 57
    int-to-float v5, v0

    .line 58
    move v7, v5

    .line 59
    invoke-virtual/range {v4 .. v9}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 60
    .line 61
    .line 62
    invoke-virtual {p0}, Lpzk;->getHeight()I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    int-to-float v8, p0

    .line 67
    move v7, p2

    .line 68
    move v5, p2

    .line 69
    invoke-virtual/range {v4 .. v9}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 70
    .line 71
    .line 72
    return-void
.end method


# virtual methods
.method public final a(IILandroid/graphics/Point;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lpzk;->g:Landroid/graphics/Point;

    .line 2
    .line 3
    invoke-virtual {v0, p1, p2}, Landroid/graphics/Point;->set(II)V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lpzk;->h:Landroid/graphics/Point;

    .line 7
    .line 8
    iget p2, p3, Landroid/graphics/Point;->x:I

    .line 9
    .line 10
    iget p3, p3, Landroid/graphics/Point;->y:I

    .line 11
    .line 12
    invoke-virtual {p1, p2, p3}, Landroid/graphics/Point;->set(II)V

    .line 13
    .line 14
    .line 15
    const/4 p1, 0x1

    .line 16
    iput-boolean p1, p0, Lpzk;->a:Z

    .line 17
    .line 18
    invoke-virtual {p0}, Lpzk;->invalidate()V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method protected final onDraw(Landroid/graphics/Canvas;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lpzk;->b:Lni;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lpzk;->f:Landroid/graphics/Paint;

    .line 6
    .line 7
    invoke-direct {p0, p1, v0, v1}, Lpzk;->b(Landroid/graphics/Canvas;Lni;Landroid/graphics/Paint;)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object v0, p0, Lpzk;->c:Lni;

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    iget-object v1, p0, Lpzk;->e:Landroid/graphics/Paint;

    .line 15
    .line 16
    invoke-direct {p0, p1, v0, v1}, Lpzk;->b(Landroid/graphics/Canvas;Lni;Landroid/graphics/Paint;)V

    .line 17
    .line 18
    .line 19
    :cond_1
    iget-boolean v0, p0, Lpzk;->a:Z

    .line 20
    .line 21
    if-eqz v0, :cond_2

    .line 22
    .line 23
    iget-object v0, p0, Lpzk;->g:Landroid/graphics/Point;

    .line 24
    .line 25
    iget v1, v0, Landroid/graphics/Point;->x:I

    .line 26
    .line 27
    int-to-float v2, v1

    .line 28
    iget v1, v0, Landroid/graphics/Point;->y:I

    .line 29
    .line 30
    int-to-float v3, v1

    .line 31
    iget-object v7, p0, Lpzk;->h:Landroid/graphics/Point;

    .line 32
    .line 33
    iget v1, v7, Landroid/graphics/Point;->x:I

    .line 34
    .line 35
    int-to-float v4, v1

    .line 36
    iget v1, v7, Landroid/graphics/Point;->y:I

    .line 37
    .line 38
    int-to-float v5, v1

    .line 39
    iget-object v6, p0, Lpzk;->d:Landroid/graphics/Paint;

    .line 40
    .line 41
    move-object v1, p1

    .line 42
    invoke-virtual/range {v1 .. v6}, Landroid/graphics/Canvas;->drawLine(FFFFLandroid/graphics/Paint;)V

    .line 43
    .line 44
    .line 45
    iget p1, v0, Landroid/graphics/Point;->x:I

    .line 46
    .line 47
    int-to-float p1, p1

    .line 48
    iget v0, v0, Landroid/graphics/Point;->y:I

    .line 49
    .line 50
    int-to-float v0, v0

    .line 51
    iget p0, p0, Lpzk;->i:F

    .line 52
    .line 53
    invoke-virtual {v1, p1, v0, p0, v6}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 54
    .line 55
    .line 56
    iget p1, v7, Landroid/graphics/Point;->x:I

    .line 57
    .line 58
    int-to-float p1, p1

    .line 59
    iget v0, v7, Landroid/graphics/Point;->y:I

    .line 60
    .line 61
    int-to-float v0, v0

    .line 62
    invoke-virtual {v1, p1, v0, p0, v6}, Landroid/graphics/Canvas;->drawCircle(FFFLandroid/graphics/Paint;)V

    .line 63
    .line 64
    .line 65
    :cond_2
    return-void
.end method
