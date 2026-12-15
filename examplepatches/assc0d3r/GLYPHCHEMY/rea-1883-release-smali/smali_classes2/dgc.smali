.class public final Ldgc;
.super Ldgf;
.source "PG"


# direct methods
.method public constructor <init>(Ljava/util/List;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Ldgf;-><init>(Ljava/util/List;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final bridge synthetic f(Ldko;F)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Ldgc;->l(Ldko;F)F

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final k()F
    .locals 2

    .line 1
    invoke-virtual {p0}, Ldfy;->d()Ldko;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Ldfy;->b()F

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p0, v0, v1}, Ldgc;->l(Ldko;F)F

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    return p0
.end method

.method final l(Ldko;F)F
    .locals 9

    .line 1
    iget-object v0, p1, Ldko;->b:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_4

    .line 4
    .line 5
    iget-object v1, p1, Ldko;->c:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_4

    .line 8
    .line 9
    iget-object v1, p0, Ldgc;->d:Ldkq;

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    iget v2, p1, Ldko;->g:F

    .line 14
    .line 15
    iget-object v3, p1, Ldko;->h:Ljava/lang/Float;

    .line 16
    .line 17
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    move-object v4, v0

    .line 22
    check-cast v4, Ljava/lang/Float;

    .line 23
    .line 24
    iget-object v5, p1, Ldko;->c:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast v5, Ljava/lang/Float;

    .line 27
    .line 28
    invoke-virtual {p0}, Ldfy;->c()F

    .line 29
    .line 30
    .line 31
    move-result v7

    .line 32
    iget v8, p0, Ldfy;->c:F

    .line 33
    .line 34
    move v6, p2

    .line 35
    invoke-virtual/range {v1 .. v8}, Ldkq;->b(FFLjava/lang/Object;Ljava/lang/Object;FFF)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    check-cast p0, Ljava/lang/Float;

    .line 40
    .line 41
    if-eqz p0, :cond_1

    .line 42
    .line 43
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    move v6, p2

    .line 49
    :cond_1
    iget p0, p1, Ldko;->i:F

    .line 50
    .line 51
    const p2, -0x358c9d09

    .line 52
    .line 53
    .line 54
    cmpl-float v1, p0, p2

    .line 55
    .line 56
    if-nez v1, :cond_2

    .line 57
    .line 58
    check-cast v0, Ljava/lang/Float;

    .line 59
    .line 60
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 61
    .line 62
    .line 63
    move-result p0

    .line 64
    iput p0, p1, Ldko;->i:F

    .line 65
    .line 66
    :cond_2
    iget v0, p1, Ldko;->j:F

    .line 67
    .line 68
    cmpl-float p2, v0, p2

    .line 69
    .line 70
    if-nez p2, :cond_3

    .line 71
    .line 72
    iget-object p2, p1, Ldko;->c:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p2, Ljava/lang/Float;

    .line 75
    .line 76
    invoke-virtual {p2}, Ljava/lang/Float;->floatValue()F

    .line 77
    .line 78
    .line 79
    move-result v0

    .line 80
    iput v0, p1, Ldko;->j:F

    .line 81
    .line 82
    :cond_3
    sget p1, Ldki;->a:I

    .line 83
    .line 84
    sub-float/2addr v0, p0

    .line 85
    mul-float p2, v6, v0

    .line 86
    .line 87
    add-float/2addr p0, p2

    .line 88
    :goto_0
    return p0

    .line 89
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 90
    .line 91
    const-string p1, "Missing values for keyframe."

    .line 92
    .line 93
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    throw p0
.end method
