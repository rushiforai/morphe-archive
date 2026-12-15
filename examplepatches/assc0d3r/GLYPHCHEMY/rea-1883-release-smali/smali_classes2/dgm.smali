.class public final Ldgm;
.super Ldkq;
.source "PG"


# instance fields
.field final synthetic a:Ldkp;

.field final synthetic b:Ldkq;

.field final synthetic c:Ldgt;


# direct methods
.method public constructor <init>(Ldgn;Ldkp;Ldkq;Ldgt;)V
    .locals 0

    .line 1
    iput-object p2, p0, Ldgm;->a:Ldkp;

    .line 2
    .line 3
    iput-object p3, p0, Ldgm;->b:Ldkq;

    .line 4
    .line 5
    iput-object p4, p0, Ldgm;->c:Ldgt;

    .line 6
    .line 7
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Ldkq;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ldkp;)Ljava/lang/Object;
    .locals 14

    .line 1
    iget v1, p1, Ldkp;->a:F

    .line 2
    .line 3
    iget v2, p1, Ldkp;->b:F

    .line 4
    .line 5
    iget-object v0, p1, Ldkp;->c:Ljava/lang/Object;

    .line 6
    .line 7
    check-cast v0, Ldgt;

    .line 8
    .line 9
    iget-object v3, v0, Ldgt;->a:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v0, p1, Ldkp;->d:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Ldgt;

    .line 14
    .line 15
    iget-object v4, v0, Ldgt;->a:Ljava/lang/String;

    .line 16
    .line 17
    iget-object v0, p0, Ldgm;->a:Ldkp;

    .line 18
    .line 19
    iget v5, p1, Ldkp;->e:F

    .line 20
    .line 21
    iget v6, p1, Ldkp;->f:F

    .line 22
    .line 23
    iget v7, p1, Ldkp;->g:F

    .line 24
    .line 25
    invoke-virtual/range {v0 .. v7}, Ldkp;->a(FFLjava/lang/Object;Ljava/lang/Object;FFF)V

    .line 26
    .line 27
    .line 28
    iget-object v1, p0, Ldgm;->b:Ldkq;

    .line 29
    .line 30
    invoke-virtual {v1, v0}, Ldkq;->a(Ldkp;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    move-object v1, v0

    .line 35
    check-cast v1, Ljava/lang/String;

    .line 36
    .line 37
    iget v0, p1, Ldkp;->f:F

    .line 38
    .line 39
    const/high16 v2, 0x3f800000    # 1.0f

    .line 40
    .line 41
    cmpl-float v0, v0, v2

    .line 42
    .line 43
    if-nez v0, :cond_0

    .line 44
    .line 45
    iget-object p1, p1, Ldkp;->d:Ljava/lang/Object;

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    iget-object p1, p1, Ldkp;->c:Ljava/lang/Object;

    .line 49
    .line 50
    :goto_0
    check-cast p1, Ldgt;

    .line 51
    .line 52
    iget-object v0, p0, Ldgm;->c:Ldgt;

    .line 53
    .line 54
    iget-object v2, p1, Ldgt;->b:Ljava/lang/String;

    .line 55
    .line 56
    iget v3, p1, Ldgt;->c:F

    .line 57
    .line 58
    iget v4, p1, Ldgt;->m:I

    .line 59
    .line 60
    iget v5, p1, Ldgt;->d:I

    .line 61
    .line 62
    iget v6, p1, Ldgt;->e:F

    .line 63
    .line 64
    iget v7, p1, Ldgt;->f:F

    .line 65
    .line 66
    iget v8, p1, Ldgt;->g:I

    .line 67
    .line 68
    iget v9, p1, Ldgt;->h:I

    .line 69
    .line 70
    iget v10, p1, Ldgt;->i:F

    .line 71
    .line 72
    iget-boolean v11, p1, Ldgt;->j:Z

    .line 73
    .line 74
    iget-object v12, p1, Ldgt;->k:Landroid/graphics/PointF;

    .line 75
    .line 76
    iget-object v13, p1, Ldgt;->l:Landroid/graphics/PointF;

    .line 77
    .line 78
    invoke-virtual/range {v0 .. v13}, Ldgt;->a(Ljava/lang/String;Ljava/lang/String;FIIFFIIFZLandroid/graphics/PointF;Landroid/graphics/PointF;)V

    .line 79
    .line 80
    .line 81
    return-object v0
.end method
