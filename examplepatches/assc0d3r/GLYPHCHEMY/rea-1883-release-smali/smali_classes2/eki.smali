.class final Leki;
.super Lekj;
.source "PG"


# instance fields
.field final synthetic a:Lekp;

.field private final e:Landroid/graphics/Path;


# direct methods
.method public constructor <init>(Lekp;Landroid/graphics/Path;F)V
    .locals 1

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leki;->a:Lekp;

    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-direct {p0, p1, p3, v0}, Lekj;-><init>(Lekp;FF)V

    .line 8
    .line 9
    .line 10
    iput-object p2, p0, Leki;->e:Landroid/graphics/Path;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 8

    .line 1
    iget-object v0, p0, Leki;->a:Lekp;

    .line 2
    .line 3
    invoke-virtual {v0}, Lekp;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, v0, Lekp;->f:Lekl;

    .line 10
    .line 11
    iget-boolean v2, v1, Lekl;->b:Z

    .line 12
    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    iget-object v2, v0, Lekp;->a:Landroid/graphics/Canvas;

    .line 16
    .line 17
    iget-object v4, p0, Leki;->e:Landroid/graphics/Path;

    .line 18
    .line 19
    iget v5, p0, Leki;->b:F

    .line 20
    .line 21
    iget v6, p0, Leki;->c:F

    .line 22
    .line 23
    iget-object v7, v1, Lekl;->d:Landroid/graphics/Paint;

    .line 24
    .line 25
    move-object v3, p1

    .line 26
    invoke-virtual/range {v2 .. v7}, Landroid/graphics/Canvas;->drawTextOnPath(Ljava/lang/String;Landroid/graphics/Path;FFLandroid/graphics/Paint;)V

    .line 27
    .line 28
    .line 29
    move-object v2, v3

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    move-object v2, p1

    .line 32
    :goto_0
    iget-object p1, v0, Lekp;->f:Lekl;

    .line 33
    .line 34
    iget-boolean v1, p1, Lekl;->c:Z

    .line 35
    .line 36
    if-eqz v1, :cond_2

    .line 37
    .line 38
    iget-object v1, v0, Lekp;->a:Landroid/graphics/Canvas;

    .line 39
    .line 40
    iget-object v3, p0, Leki;->e:Landroid/graphics/Path;

    .line 41
    .line 42
    iget v4, p0, Leki;->b:F

    .line 43
    .line 44
    iget v5, p0, Leki;->c:F

    .line 45
    .line 46
    iget-object v6, p1, Lekl;->e:Landroid/graphics/Paint;

    .line 47
    .line 48
    invoke-virtual/range {v1 .. v6}, Landroid/graphics/Canvas;->drawTextOnPath(Ljava/lang/String;Landroid/graphics/Path;FFLandroid/graphics/Paint;)V

    .line 49
    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_1
    move-object v2, p1

    .line 53
    :cond_2
    :goto_1
    iget p1, p0, Leki;->b:F

    .line 54
    .line 55
    iget-object v0, v0, Lekp;->f:Lekl;

    .line 56
    .line 57
    iget-object v0, v0, Lekl;->d:Landroid/graphics/Paint;

    .line 58
    .line 59
    invoke-virtual {v0, v2}, Landroid/graphics/Paint;->measureText(Ljava/lang/String;)F

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    add-float/2addr p1, v0

    .line 64
    iput p1, p0, Leki;->b:F

    .line 65
    .line 66
    return-void
.end method
