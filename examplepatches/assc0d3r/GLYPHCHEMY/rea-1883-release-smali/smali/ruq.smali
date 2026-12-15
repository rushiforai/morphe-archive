.class final Lruq;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field private final a:[F


# direct methods
.method public constructor <init>(F)V
    .locals 2

    .line 54
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    const/4 v0, 0x1

    new-array v0, v0, [F

    const/4 v1, 0x0

    aput p1, v0, v1

    iput-object v0, p0, Lruq;->a:[F

    return-void
.end method

.method public constructor <init>(FFFF)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    cmpl-float v0, p1, p2

    .line 5
    .line 6
    const/4 v1, 0x1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    cmpl-float v0, p1, p3

    .line 11
    .line 12
    if-nez v0, :cond_0

    .line 13
    .line 14
    cmpl-float v0, p1, p4

    .line 15
    .line 16
    if-nez v0, :cond_0

    .line 17
    .line 18
    new-array p2, v1, [F

    .line 19
    .line 20
    aput p1, p2, v2

    .line 21
    .line 22
    iput-object p2, p0, Lruq;->a:[F

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/16 v0, 0x8

    .line 26
    .line 27
    new-array v0, v0, [F

    .line 28
    .line 29
    aput p1, v0, v2

    .line 30
    .line 31
    aput p1, v0, v1

    .line 32
    .line 33
    const/4 p1, 0x2

    .line 34
    aput p2, v0, p1

    .line 35
    .line 36
    const/4 p1, 0x3

    .line 37
    aput p2, v0, p1

    .line 38
    .line 39
    const/4 p1, 0x4

    .line 40
    aput p3, v0, p1

    .line 41
    .line 42
    const/4 p1, 0x5

    .line 43
    aput p3, v0, p1

    .line 44
    .line 45
    const/4 p1, 0x6

    .line 46
    aput p4, v0, p1

    .line 47
    .line 48
    const/4 p1, 0x7

    .line 49
    aput p4, v0, p1

    .line 50
    .line 51
    iput-object v0, p0, Lruq;->a:[F

    .line 52
    .line 53
    :goto_0
    return-void
.end method

.method private constructor <init>([F)V
    .locals 0

    .line 55
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lruq;->a:[F

    return-void
.end method


# virtual methods
.method final a()F
    .locals 1

    .line 1
    invoke-virtual {p0}, Lruq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    iget-object p0, p0, Lruq;->a:[F

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    aget p0, p0, v0

    .line 13
    .line 14
    :goto_0
    return p0
.end method

.method final b(F)Lruq;
    .locals 8

    .line 1
    iget-object v0, p0, Lruq;->a:[F

    .line 2
    .line 3
    array-length v1, v0

    .line 4
    const/4 v2, 0x0

    .line 5
    const/4 v3, 0x1

    .line 6
    if-ne v1, v3, :cond_0

    .line 7
    .line 8
    aget v0, v0, v2

    .line 9
    .line 10
    cmpg-float v0, v0, p1

    .line 11
    .line 12
    if-lez v0, :cond_4

    .line 13
    .line 14
    new-instance p0, Lruq;

    .line 15
    .line 16
    invoke-direct {p0, p1}, Lruq;-><init>(F)V

    .line 17
    .line 18
    .line 19
    goto :goto_2

    .line 20
    :cond_0
    new-array p0, v1, [F

    .line 21
    .line 22
    aget v4, v0, v2

    .line 23
    .line 24
    invoke-static {p1, v4}, Ljava/lang/Math;->min(FF)F

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    aput v4, p0, v2

    .line 29
    .line 30
    move v5, v3

    .line 31
    move v6, v5

    .line 32
    :goto_0
    if-ge v5, v1, :cond_2

    .line 33
    .line 34
    aget v7, v0, v5

    .line 35
    .line 36
    invoke-static {p1, v7}, Ljava/lang/Math;->min(FF)F

    .line 37
    .line 38
    .line 39
    move-result v7

    .line 40
    aput v7, p0, v5

    .line 41
    .line 42
    cmpl-float v7, v4, v7

    .line 43
    .line 44
    if-nez v7, :cond_1

    .line 45
    .line 46
    move v7, v3

    .line 47
    goto :goto_1

    .line 48
    :cond_1
    move v7, v2

    .line 49
    :goto_1
    and-int/2addr v6, v7

    .line 50
    add-int/lit8 v5, v5, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_2
    if-eqz v6, :cond_3

    .line 54
    .line 55
    new-instance p0, Lruq;

    .line 56
    .line 57
    invoke-direct {p0, v4}, Lruq;-><init>(F)V

    .line 58
    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_3
    new-instance p1, Lruq;

    .line 62
    .line 63
    invoke-direct {p1, p0}, Lruq;-><init>([F)V

    .line 64
    .line 65
    .line 66
    move-object p0, p1

    .line 67
    :cond_4
    :goto_2
    return-object p0
.end method

.method final c(Landroid/graphics/Path;FFFF)V
    .locals 8

    .line 1
    invoke-virtual {p0}, Lruq;->e()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    iget-object v6, p0, Lruq;->a:[F

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    aget v5, v6, p0

    .line 11
    .line 12
    sget-object v7, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 13
    .line 14
    move v6, v5

    .line 15
    move-object v0, p1

    .line 16
    move v1, p2

    .line 17
    move v2, p3

    .line 18
    move v3, p4

    .line 19
    move v4, p5

    .line 20
    invoke-virtual/range {v0 .. v7}, Landroid/graphics/Path;->addRoundRect(FFFFFFLandroid/graphics/Path$Direction;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    move-object v0, p1

    .line 25
    move v1, p2

    .line 26
    move v2, p3

    .line 27
    move v3, p4

    .line 28
    move v4, p5

    .line 29
    sget-object v7, Landroid/graphics/Path$Direction;->CW:Landroid/graphics/Path$Direction;

    .line 30
    .line 31
    move v5, v4

    .line 32
    move v4, v3

    .line 33
    move v3, v2

    .line 34
    move v2, v1

    .line 35
    move-object v1, v0

    .line 36
    invoke-virtual/range {v1 .. v7}, Landroid/graphics/Path;->addRoundRect(FFFF[FLandroid/graphics/Path$Direction;)V

    .line 37
    .line 38
    .line 39
    :goto_0
    return-void
.end method

.method final d(Landroid/graphics/drawable/GradientDrawable;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    invoke-virtual {p0}, Lruq;->e()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    iget-object p0, p0, Lruq;->a:[F

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    aget p0, p0, v0

    .line 13
    .line 14
    invoke-virtual {p1, p0}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadius(F)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p1, p0}, Landroid/graphics/drawable/GradientDrawable;->setCornerRadii([F)V

    .line 19
    .line 20
    .line 21
    :cond_1
    :goto_0
    return-void
.end method

.method final e()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lruq;->a:[F

    .line 2
    .line 3
    array-length p0, p0

    .line 4
    const/4 v0, 0x1

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    :cond_0
    return v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 2

    .line 1
    iget-object p0, p0, Lruq;->a:[F

    .line 2
    .line 3
    invoke-static {p0}, Ljava/util/Arrays;->toString([F)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    const-string v1, "Radii("

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 15
    .line 16
    .line 17
    const/16 p0, 0x29

    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method
