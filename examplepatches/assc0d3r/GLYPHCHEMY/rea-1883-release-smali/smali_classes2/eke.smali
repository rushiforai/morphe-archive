.class public final Leke;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final f:Lgna;


# instance fields
.field public a:Lejf;

.field public final b:F

.field public final c:Lehv;

.field final d:Ljava/util/Map;

.field public e:F


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lgna;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lgna;-><init>([C)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Leke;->f:Lgna;

    .line 8
    .line 9
    return-void
.end method

.method protected constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Leke;->a:Lejf;

    .line 6
    .line 7
    const/high16 v0, 0x42c00000    # 96.0f

    .line 8
    .line 9
    iput v0, p0, Leke;->b:F

    .line 10
    .line 11
    new-instance v0, Lehv;

    .line 12
    .line 13
    invoke-direct {v0}, Lehv;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Leke;->c:Lehv;

    .line 17
    .line 18
    new-instance v0, Ljava/util/HashMap;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Leke;->d:Ljava/util/Map;

    .line 24
    .line 25
    const/high16 v0, 0x3f800000    # 1.0f

    .line 26
    .line 27
    iput v0, p0, Leke;->e:F

    .line 28
    .line 29
    return-void
.end method

.method public static a(Landroid/content/res/Resources;)F
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget p0, p0, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 6
    .line 7
    int-to-float p0, p0

    .line 8
    const/high16 v0, 0x43200000    # 160.0f

    .line 9
    .line 10
    div-float/2addr p0, v0

    .line 11
    return p0
.end method

.method private final g(Lejj;Ljava/lang/String;)Lejl;
    .locals 3

    .line 1
    move-object v0, p1

    .line 2
    check-cast v0, Lejl;

    .line 3
    .line 4
    iget-object v1, v0, Lejl;->o:Ljava/lang/String;

    .line 5
    .line 6
    invoke-virtual {p2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_3

    .line 11
    .line 12
    invoke-interface {p1}, Lejj;->n()Ljava/util/List;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    check-cast v0, Lejn;

    .line 31
    .line 32
    instance-of v1, v0, Lejl;

    .line 33
    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    move-object v1, v0

    .line 37
    check-cast v1, Lejl;

    .line 38
    .line 39
    iget-object v2, v1, Lejl;->o:Ljava/lang/String;

    .line 40
    .line 41
    invoke-virtual {p2, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 42
    .line 43
    .line 44
    move-result v2

    .line 45
    if-eqz v2, :cond_0

    .line 46
    .line 47
    move-object v0, v1

    .line 48
    goto :goto_1

    .line 49
    :cond_0
    instance-of v1, v0, Lejj;

    .line 50
    .line 51
    if-eqz v1, :cond_1

    .line 52
    .line 53
    check-cast v0, Lejj;

    .line 54
    .line 55
    invoke-direct {p0, v0, p2}, Leke;->g(Lejj;Ljava/lang/String;)Lejl;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    if-nez v0, :cond_3

    .line 60
    .line 61
    :cond_1
    goto :goto_0

    .line 62
    :cond_2
    const/4 v0, 0x0

    .line 63
    :cond_3
    :goto_1
    return-object v0
.end method

.method private final h()Leid;
    .locals 6

    .line 1
    iget-object p0, p0, Leke;->a:Lejf;

    .line 2
    .line 3
    iget-object v0, p0, Lejf;->c:Leip;

    .line 4
    .line 5
    iget-object v1, p0, Lejf;->d:Leip;

    .line 6
    .line 7
    if-eqz v0, :cond_2

    .line 8
    .line 9
    invoke-virtual {v0}, Leip;->f()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-nez v2, :cond_2

    .line 14
    .line 15
    iget v2, v0, Leip;->b:I

    .line 16
    .line 17
    const/16 v3, 0x9

    .line 18
    .line 19
    if-eq v2, v3, :cond_2

    .line 20
    .line 21
    const/4 v4, 0x2

    .line 22
    if-eq v2, v4, :cond_2

    .line 23
    .line 24
    const/4 v5, 0x3

    .line 25
    if-eq v2, v5, :cond_2

    .line 26
    .line 27
    invoke-virtual {v0}, Leip;->g()F

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-eqz v1, :cond_0

    .line 32
    .line 33
    invoke-virtual {v1}, Leip;->f()Z

    .line 34
    .line 35
    .line 36
    move-result p0

    .line 37
    if-nez p0, :cond_2

    .line 38
    .line 39
    iget p0, v1, Leip;->b:I

    .line 40
    .line 41
    if-eq p0, v3, :cond_2

    .line 42
    .line 43
    if-eq p0, v4, :cond_2

    .line 44
    .line 45
    if-eq p0, v5, :cond_2

    .line 46
    .line 47
    invoke-virtual {v1}, Leip;->g()F

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    iget-object p0, p0, Lejf;->w:Leid;

    .line 53
    .line 54
    if-eqz p0, :cond_1

    .line 55
    .line 56
    iget v1, p0, Leid;->d:F

    .line 57
    .line 58
    mul-float/2addr v1, v0

    .line 59
    iget p0, p0, Leid;->c:F

    .line 60
    .line 61
    div-float p0, v1, p0

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    move p0, v0

    .line 65
    :goto_0
    new-instance v1, Leid;

    .line 66
    .line 67
    const/4 v2, 0x0

    .line 68
    invoke-direct {v1, v2, v2, v0, p0}, Leid;-><init>(FFFF)V

    .line 69
    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_2
    new-instance v1, Leid;

    .line 73
    .line 74
    const/high16 p0, -0x40800000    # -1.0f

    .line 75
    .line 76
    invoke-direct {v1, p0, p0, p0, p0}, Leid;-><init>(FFFF)V

    .line 77
    .line 78
    .line 79
    :goto_1
    return-object v1
.end method


# virtual methods
.method public final b()F
    .locals 1

    .line 1
    iget-object v0, p0, Leke;->a:Lejf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Leke;->h()Leid;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget p0, p0, Leid;->d:F

    .line 10
    .line 11
    return p0

    .line 12
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 13
    .line 14
    const-string v0, "SVG document is empty"

    .line 15
    .line 16
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final c()F
    .locals 1

    .line 1
    iget-object v0, p0, Leke;->a:Lejf;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-direct {p0}, Leke;->h()Leid;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget p0, p0, Leid;->c:F

    .line 10
    .line 11
    return p0

    .line 12
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 13
    .line 14
    const-string v0, "SVG document is empty"

    .line 15
    .line 16
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method protected final d(Ljava/lang/String;)Lejn;
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    const/4 v2, 0x1

    .line 9
    if-le v1, v2, :cond_1

    .line 10
    .line 11
    const-string v1, "#"

    .line 12
    .line 13
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-virtual {p1, v2}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    if-eqz p1, :cond_1

    .line 24
    .line 25
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_1

    .line 30
    .line 31
    iget-object v0, p0, Leke;->a:Lejf;

    .line 32
    .line 33
    iget-object v1, v0, Lejf;->o:Ljava/lang/String;

    .line 34
    .line 35
    invoke-virtual {p1, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-nez v1, :cond_1

    .line 40
    .line 41
    iget-object v0, p0, Leke;->d:Ljava/util/Map;

    .line 42
    .line 43
    invoke-interface {v0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_0

    .line 48
    .line 49
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    move-object v0, p0

    .line 54
    check-cast v0, Lejn;

    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    iget-object v1, p0, Leke;->a:Lejf;

    .line 58
    .line 59
    invoke-direct {p0, v1, p1}, Leke;->g(Lejj;Ljava/lang/String;)Lejl;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-interface {v0, p1, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-object v0, p0

    .line 67
    :cond_1
    :goto_0
    return-object v0
.end method

.method public final e(F)V
    .locals 4

    .line 1
    invoke-virtual {p0}, Leke;->b()F

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    cmpg-float v2, v0, v1

    .line 7
    .line 8
    invoke-virtual {p0}, Leke;->c()F

    .line 9
    .line 10
    .line 11
    move-result v3

    .line 12
    if-lez v2, :cond_1

    .line 13
    .line 14
    cmpg-float v1, v3, v1

    .line 15
    .line 16
    if-lez v1, :cond_1

    .line 17
    .line 18
    mul-float/2addr v0, p1

    .line 19
    iget-object v1, p0, Leke;->a:Lejf;

    .line 20
    .line 21
    if-eqz v1, :cond_0

    .line 22
    .line 23
    new-instance v2, Leip;

    .line 24
    .line 25
    invoke-direct {v2, v0}, Leip;-><init>(F)V

    .line 26
    .line 27
    .line 28
    iput-object v2, v1, Lejf;->d:Leip;

    .line 29
    .line 30
    mul-float/2addr v3, p1

    .line 31
    new-instance v0, Leip;

    .line 32
    .line 33
    invoke-direct {v0, v3}, Leip;-><init>(F)V

    .line 34
    .line 35
    .line 36
    iput-object v0, v1, Lejf;->c:Leip;

    .line 37
    .line 38
    iget v0, p0, Leke;->e:F

    .line 39
    .line 40
    mul-float/2addr v0, p1

    .line 41
    iput v0, p0, Leke;->e:F

    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 45
    .line 46
    const-string p1, "SVG document is empty"

    .line 47
    .line 48
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 49
    .line 50
    .line 51
    throw p0

    .line 52
    :cond_1
    :goto_0
    return-void
.end method

.method public final f(IILfuc;)Landroid/graphics/Picture;
    .locals 9

    .line 1
    new-instance v0, Landroid/graphics/Picture;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/graphics/Picture;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {v0, p1, p2}, Landroid/graphics/Picture;->beginRecording(II)Landroid/graphics/Canvas;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    new-instance v2, Leid;

    .line 11
    .line 12
    int-to-float p1, p1

    .line 13
    int-to-float p2, p2

    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-direct {v2, v3, v3, p1, p2}, Leid;-><init>(FFFF)V

    .line 16
    .line 17
    .line 18
    new-instance v3, Lekp;

    .line 19
    .line 20
    invoke-direct {v3, v1, v2}, Lekp;-><init>(Landroid/graphics/Canvas;Leid;)V

    .line 21
    .line 22
    .line 23
    if-eqz p3, :cond_0

    .line 24
    .line 25
    iget-object p1, p3, Lfuc;->a:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast p1, Leig;

    .line 28
    .line 29
    iput-object p1, v3, Lekp;->c:Leig;

    .line 30
    .line 31
    iget-object p1, p3, Lfuc;->b:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p1, Leig;

    .line 34
    .line 35
    iput-object p1, v3, Lekp;->d:Leig;

    .line 36
    .line 37
    :cond_0
    iput-object p0, v3, Lekp;->e:Leke;

    .line 38
    .line 39
    iget-object v4, p0, Leke;->a:Lejf;

    .line 40
    .line 41
    const/4 p0, 0x0

    .line 42
    if-nez v4, :cond_1

    .line 43
    .line 44
    new-array p0, p0, [Ljava/lang/Object;

    .line 45
    .line 46
    const-string p1, "Nothing to render. Document is empty."

    .line 47
    .line 48
    invoke-static {p1, p0}, Lekp;->h(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    new-instance p1, Lekl;

    .line 53
    .line 54
    invoke-direct {p1, v3}, Lekl;-><init>(Lekp;)V

    .line 55
    .line 56
    .line 57
    iput-object p1, v3, Lekp;->f:Lekl;

    .line 58
    .line 59
    new-instance p1, Ljava/util/Stack;

    .line 60
    .line 61
    invoke-direct {p1}, Ljava/util/Stack;-><init>()V

    .line 62
    .line 63
    .line 64
    iput-object p1, v3, Lekp;->g:Ljava/util/Stack;

    .line 65
    .line 66
    iget-object p1, v3, Lekp;->f:Lekl;

    .line 67
    .line 68
    invoke-static {}, Leje;->a()Leje;

    .line 69
    .line 70
    .line 71
    move-result-object p2

    .line 72
    invoke-virtual {v3, p1, p2}, Lekp;->g(Lekl;Leje;)V

    .line 73
    .line 74
    .line 75
    iget-object p1, v3, Lekp;->f:Lekl;

    .line 76
    .line 77
    iget-object p2, v3, Lekp;->b:Leid;

    .line 78
    .line 79
    iput-object p2, p1, Lekl;->f:Leid;

    .line 80
    .line 81
    iput-boolean p0, p1, Lekl;->h:Z

    .line 82
    .line 83
    iput-boolean p0, p1, Lekl;->i:Z

    .line 84
    .line 85
    iget-object p0, v3, Lekp;->g:Ljava/util/Stack;

    .line 86
    .line 87
    invoke-virtual {p1}, Lekl;->clone()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object p1

    .line 91
    invoke-virtual {p0, p1}, Ljava/util/Stack;->push(Ljava/lang/Object;)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    new-instance p0, Ljava/util/Stack;

    .line 95
    .line 96
    invoke-direct {p0}, Ljava/util/Stack;-><init>()V

    .line 97
    .line 98
    .line 99
    new-instance p0, Ljava/util/Stack;

    .line 100
    .line 101
    invoke-direct {p0}, Ljava/util/Stack;-><init>()V

    .line 102
    .line 103
    .line 104
    new-instance p0, Ljava/util/Stack;

    .line 105
    .line 106
    invoke-direct {p0}, Ljava/util/Stack;-><init>()V

    .line 107
    .line 108
    .line 109
    iput-object p0, v3, Lekp;->i:Ljava/util/Stack;

    .line 110
    .line 111
    new-instance p0, Ljava/util/Stack;

    .line 112
    .line 113
    invoke-direct {p0}, Ljava/util/Stack;-><init>()V

    .line 114
    .line 115
    .line 116
    iput-object p0, v3, Lekp;->h:Ljava/util/Stack;

    .line 117
    .line 118
    invoke-virtual {v3, v4}, Lekp;->d(Lejn;)V

    .line 119
    .line 120
    .line 121
    iget-object v5, v4, Lejf;->c:Leip;

    .line 122
    .line 123
    iget-object v6, v4, Lejf;->d:Leip;

    .line 124
    .line 125
    iget-object v7, v4, Lejf;->w:Leid;

    .line 126
    .line 127
    iget-object v8, v4, Lejf;->v:Leib;

    .line 128
    .line 129
    invoke-virtual/range {v3 .. v8}, Lekp;->f(Lejf;Leip;Leip;Leid;Leib;)V

    .line 130
    .line 131
    .line 132
    :goto_0
    invoke-virtual {v0}, Landroid/graphics/Picture;->endRecording()V

    .line 133
    .line 134
    .line 135
    return-object v0
.end method
