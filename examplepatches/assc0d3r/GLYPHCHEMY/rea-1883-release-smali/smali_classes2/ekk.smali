.class final Lekk;
.super Lekn;
.source "PG"


# instance fields
.field public a:F

.field public final b:F

.field public final c:Landroid/graphics/Path;

.field final synthetic d:Lekp;


# direct methods
.method public constructor <init>(Lekp;FFLandroid/graphics/Path;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lekk;->d:Lekp;

    .line 5
    .line 6
    invoke-direct {p0, p1}, Lekn;-><init>(Lekp;)V

    .line 7
    .line 8
    .line 9
    iput p2, p0, Lekk;->a:F

    .line 10
    .line 11
    iput p3, p0, Lekk;->b:F

    .line 12
    .line 13
    iput-object p4, p0, Lekk;->c:Landroid/graphics/Path;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;)V
    .locals 8

    .line 1
    iget-object v0, p0, Lekk;->d:Lekp;

    .line 2
    .line 3
    invoke-virtual {v0}, Lekp;->i()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    new-instance v7, Landroid/graphics/Path;

    .line 10
    .line 11
    invoke-direct {v7}, Landroid/graphics/Path;-><init>()V

    .line 12
    .line 13
    .line 14
    iget-object v1, v0, Lekp;->f:Lekl;

    .line 15
    .line 16
    iget-object v1, v1, Lekl;->d:Landroid/graphics/Paint;

    .line 17
    .line 18
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    iget v5, p0, Lekk;->a:F

    .line 23
    .line 24
    iget v6, p0, Lekk;->b:F

    .line 25
    .line 26
    const/4 v3, 0x0

    .line 27
    move-object v2, p1

    .line 28
    invoke-virtual/range {v1 .. v7}, Landroid/graphics/Paint;->getTextPath(Ljava/lang/String;IIFFLandroid/graphics/Path;)V

    .line 29
    .line 30
    .line 31
    iget-object p1, p0, Lekk;->c:Landroid/graphics/Path;

    .line 32
    .line 33
    invoke-virtual {p1, v7}, Landroid/graphics/Path;->addPath(Landroid/graphics/Path;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move-object v2, p1

    .line 38
    :goto_0
    iget p1, p0, Lekk;->a:F

    .line 39
    .line 40
    iget-object v0, v0, Lekp;->f:Lekl;

    .line 41
    .line 42
    iget-object v0, v0, Lekl;->d:Landroid/graphics/Paint;

    .line 43
    .line 44
    invoke-virtual {v0, v2}, Landroid/graphics/Paint;->measureText(Ljava/lang/String;)F

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    add-float/2addr p1, v0

    .line 49
    iput p1, p0, Lekk;->a:F

    .line 50
    .line 51
    return-void
.end method

.method public final b(Lejy;)Z
    .locals 1

    .line 1
    instance-of p0, p1, Lejz;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const-string p0, "Using <textPath> elements in a clip path is not supported."

    .line 6
    .line 7
    const/4 p1, 0x0

    .line 8
    new-array v0, p1, [Ljava/lang/Object;

    .line 9
    .line 10
    invoke-static {p0, v0}, Lekp;->h(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p1, 0x1

    .line 15
    :goto_0
    return p1
.end method
