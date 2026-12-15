.class public final Lfme;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:[F


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/4 v0, 0x4

    .line 2
    new-array v0, v0, [F

    .line 3
    .line 4
    fill-array-data v0, :array_0

    .line 5
    .line 6
    .line 7
    sput-object v0, Lfme;->a:[F

    .line 8
    .line 9
    return-void

    .line 10
    nop

    .line 11
    :array_0
    .array-data 4
        0x0
        0x0
        0x0
        0x0
    .end array-data
.end method

.method public static a()F
    .locals 1

    .line 1
    sget-object v0, Lndf;->az:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/high16 v0, 0x3fc00000    # 1.5f

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    :goto_0
    return v0
.end method

.method public static b()F
    .locals 1

    .line 1
    sget-object v0, Lndf;->aw:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    const/high16 v0, 0x3f800000    # 1.0f

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    :goto_0
    return v0
.end method

.method public static c(FJ)Lwyx;
    .locals 4

    .line 1
    sget-object v0, Lwly;->a:Lwlp;

    .line 2
    .line 3
    new-instance v0, Lylb;

    .line 4
    .line 5
    sget-object v1, Lwly;->bf:Lwlp;

    .line 6
    .line 7
    new-instance v2, Lowg;

    .line 8
    .line 9
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v3, 0x0

    .line 14
    invoke-direct {v2, p0, p1, p2, v3}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 15
    .line 16
    .line 17
    invoke-static {v2}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-direct {v0, v1, p0}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 22
    .line 23
    .line 24
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    return-object p0
.end method

.method public static d(FLandroid/view/View;J)Lwyx;
    .locals 7

    .line 1
    sget-object v0, Lwly;->a:Lwlp;

    .line 2
    .line 3
    invoke-virtual {p1}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-virtual {v0}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    iget v0, v0, Landroid/util/DisplayMetrics;->density:F

    .line 16
    .line 17
    invoke-virtual {p1}, Landroid/view/View;->getWidth()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    int-to-float p1, p1

    .line 22
    const/4 v1, 0x0

    .line 23
    cmpl-float v1, p1, v1

    .line 24
    .line 25
    if-lez v1, :cond_0

    .line 26
    .line 27
    const/high16 v1, 0x42a00000    # 80.0f

    .line 28
    .line 29
    mul-float/2addr v1, v0

    .line 30
    add-float/2addr v1, p1

    .line 31
    const/high16 v2, 0x40400000    # 3.0f

    .line 32
    .line 33
    div-float v2, p0, v2

    .line 34
    .line 35
    add-float/2addr v1, v2

    .line 36
    div-float/2addr v1, p1

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/high16 v1, 0x3f800000    # 1.0f

    .line 39
    .line 40
    :goto_0
    const/high16 p1, 0x43260000    # 166.0f

    .line 41
    .line 42
    mul-float/2addr p1, v0

    .line 43
    new-instance v2, Lylb;

    .line 44
    .line 45
    sget-object v3, Lwly;->p:Lwlm;

    .line 46
    .line 47
    new-instance v4, Lowg;

    .line 48
    .line 49
    invoke-static {p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    const/4 v5, 0x0

    .line 54
    invoke-direct {v4, p1, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 55
    .line 56
    .line 57
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 58
    .line 59
    .line 60
    move-result-object p1

    .line 61
    invoke-direct {v2, v3, p1}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 62
    .line 63
    .line 64
    new-instance p1, Lylb;

    .line 65
    .line 66
    sget-object v3, Lwly;->v:Lwlm;

    .line 67
    .line 68
    new-instance v4, Lowg;

    .line 69
    .line 70
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 71
    .line 72
    .line 73
    move-result-object v6

    .line 74
    invoke-direct {v4, v6, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 75
    .line 76
    .line 77
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    invoke-direct {p1, v3, v4}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 82
    .line 83
    .line 84
    const/high16 v3, 0x42200000    # 40.0f

    .line 85
    .line 86
    mul-float/2addr v0, v3

    .line 87
    add-float/2addr p0, v0

    .line 88
    new-instance v0, Lylb;

    .line 89
    .line 90
    sget-object v3, Lwly;->y:Lwlm;

    .line 91
    .line 92
    new-instance v4, Lowg;

    .line 93
    .line 94
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    invoke-direct {v4, p0, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 99
    .line 100
    .line 101
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-direct {v0, v3, p0}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 106
    .line 107
    .line 108
    new-instance p0, Lylb;

    .line 109
    .line 110
    sget-object v3, Lowb;->b:Lwlp;

    .line 111
    .line 112
    new-instance v4, Lowg;

    .line 113
    .line 114
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    invoke-direct {v4, v1, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 119
    .line 120
    .line 121
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 122
    .line 123
    .line 124
    move-result-object p2

    .line 125
    invoke-direct {p0, v3, p2}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 126
    .line 127
    .line 128
    invoke-static {v2, p1, v0, p0}, Lwyx;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    return-object p0
.end method

.method public static e(FFJ)Lwyx;
    .locals 7

    .line 1
    sget-object v0, Lwly;->a:Lwlp;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    cmpl-float v1, p1, v0

    .line 5
    .line 6
    if-lez v1, :cond_0

    .line 7
    .line 8
    div-float v0, p0, p1

    .line 9
    .line 10
    :cond_0
    const/high16 v2, 0x3f000000    # 0.5f

    .line 11
    .line 12
    if-lez v1, :cond_1

    .line 13
    .line 14
    const/high16 v1, 0x40000000    # 2.0f

    .line 15
    .line 16
    div-float v3, p1, v1

    .line 17
    .line 18
    sub-float v4, p1, p0

    .line 19
    .line 20
    div-float/2addr v4, v1

    .line 21
    add-float/2addr v3, v4

    .line 22
    div-float/2addr v3, p1

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    move v3, v2

    .line 25
    :goto_0
    new-instance p1, Lylb;

    .line 26
    .line 27
    sget-object v1, Lowb;->c:Lwlp;

    .line 28
    .line 29
    new-instance v4, Lowg;

    .line 30
    .line 31
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const/4 v5, 0x0

    .line 36
    invoke-direct {v4, v0, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 37
    .line 38
    .line 39
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    invoke-direct {p1, v1, v0}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 44
    .line 45
    .line 46
    new-instance v0, Lylb;

    .line 47
    .line 48
    sget-object v1, Lowb;->e:Lwlp;

    .line 49
    .line 50
    new-instance v4, Lowg;

    .line 51
    .line 52
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 53
    .line 54
    .line 55
    move-result-object v3

    .line 56
    invoke-direct {v4, v3, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 57
    .line 58
    .line 59
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    invoke-direct {v0, v1, v3}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 64
    .line 65
    .line 66
    new-instance v1, Lylb;

    .line 67
    .line 68
    sget-object v3, Lwly;->p:Lwlm;

    .line 69
    .line 70
    new-instance v4, Lowg;

    .line 71
    .line 72
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 73
    .line 74
    .line 75
    move-result-object v6

    .line 76
    invoke-direct {v4, v6, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 77
    .line 78
    .line 79
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    invoke-direct {v1, v3, v4}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 84
    .line 85
    .line 86
    mul-float/2addr p0, v2

    .line 87
    new-instance v2, Lylb;

    .line 88
    .line 89
    sget-object v3, Lwly;->C:Lwlm;

    .line 90
    .line 91
    new-instance v4, Lowg;

    .line 92
    .line 93
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    invoke-direct {v4, p0, p2, p3, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 98
    .line 99
    .line 100
    invoke-static {v4}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    invoke-direct {v2, v3, p0}, Lylb;-><init>(Lwma;Ljava/util/List;)V

    .line 105
    .line 106
    .line 107
    invoke-static {p1, v0, v1, v2}, Lwyx;->t(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    return-object p0
.end method

.method public static f(ILflw;Landroid/view/View;)V
    .locals 9

    .line 1
    iget-object v0, p1, Lflw;->e:Lflx;

    .line 2
    .line 3
    iget-boolean v0, v0, Lflx;->h:Z

    .line 4
    .line 5
    if-nez v0, :cond_6

    .line 6
    .line 7
    int-to-long v0, p0

    .line 8
    invoke-static {}, Lfme;->a()F

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    sget-object v3, Lndf;->aj:Lomh;

    .line 13
    .line 14
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object v3

    .line 18
    check-cast v3, Ljava/lang/Long;

    .line 19
    .line 20
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 21
    .line 22
    .line 23
    move-result-wide v3

    .line 24
    cmp-long v0, v0, v3

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    if-gez v0, :cond_0

    .line 28
    .line 29
    const/4 p0, 0x0

    .line 30
    move v2, v1

    .line 31
    :cond_0
    iget-object v0, p1, Lflw;->d:Lowb;

    .line 32
    .line 33
    if-eqz v0, :cond_1

    .line 34
    .line 35
    const/4 v3, 0x1

    .line 36
    invoke-virtual {p1, v3}, Lflw;->c(Z)V

    .line 37
    .line 38
    .line 39
    :cond_1
    iget-object v3, p1, Lflw;->f:Lfmb;

    .line 40
    .line 41
    const-wide/16 v4, 0x12c

    .line 42
    .line 43
    invoke-virtual {v3, v1, v4, v5}, Lfmb;->c(FJ)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p2}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    .line 59
    .line 60
    int-to-float p0, p0

    .line 61
    const/high16 v4, 0x42000000    # 32.0f

    .line 62
    .line 63
    mul-float/2addr v4, p0

    .line 64
    const/high16 v5, 0x42c80000    # 100.0f

    .line 65
    .line 66
    div-float/2addr v4, v5

    .line 67
    const v6, 0x4019999a    # 2.4f

    .line 68
    .line 69
    .line 70
    add-float/2addr v4, v6

    .line 71
    mul-float/2addr v1, v4

    .line 72
    iget-object v4, p1, Lflw;->a:Lowb;

    .line 73
    .line 74
    const-wide/16 v6, 0xc8

    .line 75
    .line 76
    if-eqz v4, :cond_2

    .line 77
    .line 78
    invoke-static {v1, p2, v6, v7}, Lfme;->d(FLandroid/view/View;J)Lwyx;

    .line 79
    .line 80
    .line 81
    move-result-object v8

    .line 82
    invoke-virtual {v4, v8}, Lowb;->a(Ljava/util/List;)V

    .line 83
    .line 84
    .line 85
    :cond_2
    sget-object v4, Lndf;->al:Lomh;

    .line 86
    .line 87
    invoke-interface {v4}, Lomh;->g()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v4

    .line 91
    check-cast v4, Ljava/lang/Boolean;

    .line 92
    .line 93
    invoke-virtual {v4}, Ljava/lang/Boolean;->booleanValue()Z

    .line 94
    .line 95
    .line 96
    move-result v4

    .line 97
    if-eqz v4, :cond_3

    .line 98
    .line 99
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 100
    .line 101
    .line 102
    move-result v1

    .line 103
    int-to-float v1, v1

    .line 104
    div-float v4, p0, v5

    .line 105
    .line 106
    const/high16 v8, 0x40400000    # 3.0f

    .line 107
    .line 108
    div-float/2addr v1, v8

    .line 109
    const/high16 v8, 0x3f800000    # 1.0f

    .line 110
    .line 111
    add-float/2addr v4, v8

    .line 112
    mul-float/2addr v1, v4

    .line 113
    :cond_3
    iget-object v4, p1, Lflw;->b:Lowb;

    .line 114
    .line 115
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 116
    .line 117
    .line 118
    move-result v8

    .line 119
    int-to-float v8, v8

    .line 120
    invoke-static {v1, v8, v6, v7}, Lfme;->e(FFJ)Lwyx;

    .line 121
    .line 122
    .line 123
    move-result-object v8

    .line 124
    invoke-virtual {v4, v8}, Lowb;->a(Ljava/util/List;)V

    .line 125
    .line 126
    .line 127
    iget-object p1, p1, Lflw;->c:Lowb;

    .line 128
    .line 129
    if-eqz p1, :cond_4

    .line 130
    .line 131
    const/high16 v4, 0x40000000    # 2.0f

    .line 132
    .line 133
    div-float/2addr v1, v4

    .line 134
    invoke-virtual {p2}, Landroid/view/View;->getHeight()I

    .line 135
    .line 136
    .line 137
    move-result p2

    .line 138
    int-to-float p2, p2

    .line 139
    invoke-static {v1, p2, v6, v7}, Lfme;->e(FFJ)Lwyx;

    .line 140
    .line 141
    .line 142
    move-result-object p2

    .line 143
    invoke-virtual {p1, p2}, Lowb;->a(Ljava/util/List;)V

    .line 144
    .line 145
    .line 146
    :cond_4
    if-eqz v0, :cond_5

    .line 147
    .line 148
    invoke-static {v2, v6, v7}, Lfme;->c(FJ)Lwyx;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    invoke-virtual {v0, p1}, Lowb;->a(Ljava/util/List;)V

    .line 153
    .line 154
    .line 155
    :cond_5
    div-float/2addr p0, v5

    .line 156
    invoke-virtual {v3, p0}, Lfmb;->d(F)V

    .line 157
    .line 158
    .line 159
    :cond_6
    return-void
.end method

.method public static g(FFFLfmd;)Lwyx;
    .locals 16

    .line 1
    sget-object v0, Lwly;->a:Lwlp;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    cmpl-float v1, p1, v0

    .line 5
    .line 6
    if-lez v1, :cond_0

    .line 7
    .line 8
    div-float v2, v0, p1

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v2, v0

    .line 12
    :goto_0
    const/high16 v3, 0x3f000000    # 0.5f

    .line 13
    .line 14
    if-lez v1, :cond_1

    .line 15
    .line 16
    const/high16 v1, 0x40000000    # 2.0f

    .line 17
    .line 18
    div-float v4, p1, v1

    .line 19
    .line 20
    add-float v5, p1, v0

    .line 21
    .line 22
    div-float/2addr v5, v1

    .line 23
    add-float/2addr v4, v5

    .line 24
    div-float v4, v4, p1

    .line 25
    .line 26
    goto :goto_1

    .line 27
    :cond_1
    move v4, v3

    .line 28
    :goto_1
    const/high16 v1, 0x41b00000    # 22.0f

    .line 29
    .line 30
    mul-float v1, v1, p0

    .line 31
    .line 32
    new-instance v5, Lylb;

    .line 33
    .line 34
    sget-object v6, Lowb;->b:Lwlp;

    .line 35
    .line 36
    const/high16 v7, 0x3f800000    # 1.0f

    .line 37
    .line 38
    invoke-static {v7}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 39
    .line 40
    .line 41
    move-result-object v7

    .line 42
    invoke-direct {v5, v6, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 43
    .line 44
    .line 45
    new-instance v6, Lylb;

    .line 46
    .line 47
    sget-object v7, Lowb;->c:Lwlp;

    .line 48
    .line 49
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    invoke-direct {v6, v7, v2}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    new-instance v7, Lylb;

    .line 57
    .line 58
    sget-object v2, Lowb;->d:Lwlp;

    .line 59
    .line 60
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    invoke-direct {v7, v2, v3}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 65
    .line 66
    .line 67
    new-instance v8, Lylb;

    .line 68
    .line 69
    sget-object v2, Lowb;->e:Lwlp;

    .line 70
    .line 71
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 72
    .line 73
    .line 74
    move-result-object v3

    .line 75
    invoke-direct {v8, v2, v3}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    new-instance v9, Lylb;

    .line 79
    .line 80
    sget-object v2, Lwly;->g:Lwll;

    .line 81
    .line 82
    const/4 v3, 0x4

    .line 83
    new-array v3, v3, [F

    .line 84
    .line 85
    const/4 v4, 0x0

    .line 86
    aput v1, v3, v4

    .line 87
    .line 88
    const/4 v4, 0x1

    .line 89
    aput v1, v3, v4

    .line 90
    .line 91
    const/4 v10, 0x2

    .line 92
    aput v1, v3, v10

    .line 93
    .line 94
    const/4 v10, 0x3

    .line 95
    aput v1, v3, v10

    .line 96
    .line 97
    invoke-direct {v9, v2, v3}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    new-instance v10, Lylb;

    .line 101
    .line 102
    sget-object v1, Lwly;->n:Lwlr;

    .line 103
    .line 104
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    invoke-direct {v10, v1, v2}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 109
    .line 110
    .line 111
    new-instance v11, Lylb;

    .line 112
    .line 113
    sget-object v1, Lwly;->p:Lwlm;

    .line 114
    .line 115
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    invoke-direct {v11, v1, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    invoke-virtual/range {p3 .. p3}, Lfmd;->m()F

    .line 123
    .line 124
    .line 125
    move-result v1

    .line 126
    new-instance v12, Lylb;

    .line 127
    .line 128
    sget-object v2, Lwly;->o:Lwlp;

    .line 129
    .line 130
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    invoke-direct {v12, v2, v1}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    new-instance v13, Lylb;

    .line 138
    .line 139
    sget-object v1, Lwly;->A:Lwlp;

    .line 140
    .line 141
    invoke-static/range {p2 .. p2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 142
    .line 143
    .line 144
    move-result-object v2

    .line 145
    invoke-direct {v13, v1, v2}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 146
    .line 147
    .line 148
    new-instance v14, Lylb;

    .line 149
    .line 150
    sget-object v1, Lwly;->B:Lwlm;

    .line 151
    .line 152
    invoke-direct {v14, v1, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 153
    .line 154
    .line 155
    new-instance v15, Lylb;

    .line 156
    .line 157
    sget-object v1, Lwly;->C:Lwlm;

    .line 158
    .line 159
    invoke-direct {v15, v1, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 160
    .line 161
    .line 162
    invoke-static/range {v5 .. v15}, Lwyx;->A(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    return-object v0
.end method
