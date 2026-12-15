.class public final Lhqv;
.super Lwkt;
.source "PG"


# instance fields
.field public final a:Landroid/animation/TimeInterpolator;

.field public final b:F

.field private final f:F

.field private final g:F

.field private final h:F


# direct methods
.method public constructor <init>(ILwmj;FFFLandroid/animation/TimeInterpolator;F)V
    .locals 2

    .line 1
    const-string v0, "emphasizedEasingInterpolator"

    .line 2
    .line 3
    invoke-static {p6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    sget-object v0, Lwkn;->a:Lwkn;

    .line 11
    .line 12
    const/16 v1, 0x38

    .line 13
    .line 14
    invoke-direct {p0, p1, p2, v0, v1}, Lwkt;-><init>(Ljava/lang/Integer;Lwmj;Lwkn;I)V

    .line 15
    .line 16
    .line 17
    iput p3, p0, Lhqv;->f:F

    .line 18
    .line 19
    iput p4, p0, Lhqv;->g:F

    .line 20
    .line 21
    iput p5, p0, Lhqv;->h:F

    .line 22
    .line 23
    iput-object p6, p0, Lhqv;->a:Landroid/animation/TimeInterpolator;

    .line 24
    .line 25
    iput p7, p0, Lhqv;->b:F

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final a()Lwjn;
    .locals 33

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget v1, v0, Lhqv;->g:F

    .line 4
    .line 5
    invoke-super {v0}, Lwkt;->a()Lwjn;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    new-instance v3, Lwjw;

    .line 10
    .line 11
    iget v4, v0, Lhqv;->f:F

    .line 12
    .line 13
    iget v5, v0, Lhqv;->h:F

    .line 14
    .line 15
    div-float/2addr v1, v5

    .line 16
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    div-float/2addr v4, v5

    .line 21
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 22
    .line 23
    .line 24
    move-result-object v5

    .line 25
    const/high16 v4, 0x41e00000    # 28.0f

    .line 26
    .line 27
    invoke-static {v4}, Lwmc;->e(F)[F

    .line 28
    .line 29
    .line 30
    move-result-object v6

    .line 31
    const/high16 v10, 0x42200000    # 40.0f

    .line 32
    .line 33
    const/16 v11, 0x100

    .line 34
    .line 35
    const/high16 v7, 0x3f000000    # 0.5f

    .line 36
    .line 37
    const/4 v9, 0x1

    .line 38
    move v8, v7

    .line 39
    move-object v4, v1

    .line 40
    invoke-direct/range {v3 .. v11}, Lwjw;-><init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZFI)V

    .line 41
    .line 42
    .line 43
    iget-object v1, v2, Lwjn;->b:Lwjy;

    .line 44
    .line 45
    const/4 v4, 0x0

    .line 46
    if-eqz v1, :cond_0

    .line 47
    .line 48
    iget v0, v0, Lhqv;->b:F

    .line 49
    .line 50
    invoke-static {v1, v0}, Lwjy;->a(Lwjy;F)Lwjy;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    move-object v0, v4

    .line 56
    :goto_0
    sget-object v1, Lhqs;->b:Lomh;

    .line 57
    .line 58
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    check-cast v1, Ljava/lang/Boolean;

    .line 63
    .line 64
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-eqz v1, :cond_1

    .line 69
    .line 70
    new-instance v4, Lwjp;

    .line 71
    .line 72
    const/high16 v31, 0x3f000000    # 0.5f

    .line 73
    .line 74
    const/high16 v32, 0x40000000    # 2.0f

    .line 75
    .line 76
    const v5, 0x3f19999a    # 0.6f

    .line 77
    .line 78
    .line 79
    const/high16 v6, 0x3f800000    # 1.0f

    .line 80
    .line 81
    const/high16 v7, 0x3f800000    # 1.0f

    .line 82
    .line 83
    const/high16 v8, 0x41f00000    # 30.0f

    .line 84
    .line 85
    const/4 v9, 0x0

    .line 86
    const/4 v10, 0x0

    .line 87
    const/high16 v11, 0x3f800000    # 1.0f

    .line 88
    .line 89
    const/4 v12, 0x1

    .line 90
    const/4 v13, 0x0

    .line 91
    const/4 v14, 0x0

    .line 92
    const/4 v15, 0x0

    .line 93
    const/16 v16, 0x0

    .line 94
    .line 95
    const/16 v17, 0x0

    .line 96
    .line 97
    const/16 v18, 0x0

    .line 98
    .line 99
    const/high16 v19, 0x41f00000    # 30.0f

    .line 100
    .line 101
    const/high16 v20, 0x3f800000    # 1.0f

    .line 102
    .line 103
    const/high16 v21, 0x41a00000    # 20.0f

    .line 104
    .line 105
    const/high16 v23, 0x3f000000    # 0.5f

    .line 106
    .line 107
    const/high16 v24, 0x42400000    # 48.0f

    .line 108
    .line 109
    const/high16 v25, 0x41800000    # 16.0f

    .line 110
    .line 111
    const v26, 0x3d4ccccd    # 0.05f

    .line 112
    .line 113
    .line 114
    const/high16 v27, 0x41000000    # 8.0f

    .line 115
    .line 116
    const v28, 0x3f99999a    # 1.2f

    .line 117
    .line 118
    .line 119
    const/high16 v29, 0x3fc00000    # 1.5f

    .line 120
    .line 121
    const/high16 v30, 0x40c00000    # 6.0f

    .line 122
    .line 123
    move/from16 v22, v21

    .line 124
    .line 125
    invoke-direct/range {v4 .. v32}, Lwjp;-><init>(FFFFZFFZFFFFFFFFFFFFFFFFFFFF)V

    .line 126
    .line 127
    .line 128
    :cond_1
    move-object v8, v4

    .line 129
    const/4 v9, 0x0

    .line 130
    const/16 v10, 0xefc

    .line 131
    .line 132
    const/4 v5, 0x0

    .line 133
    const/4 v6, 0x0

    .line 134
    const/4 v7, 0x0

    .line 135
    move-object v4, v0

    .line 136
    invoke-static/range {v2 .. v10}, Lwjn;->b(Lwjn;Lwjw;Lwjy;Lwkd;Lwjj;Lwkb;Lwjp;Lwjl;I)Lwjn;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    return-object v0
.end method

.method public final b()Lwjn;
    .locals 31

    .line 1
    invoke-super/range {p0 .. p0}, Lwkt;->b()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lwjn;->a:Lwjw;

    .line 6
    .line 7
    const/high16 v2, 0x3f000000    # 0.5f

    .line 8
    .line 9
    const/16 v3, 0xfbf

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    invoke-static {v1, v4, v2, v3}, Lwjw;->a(Lwjw;[FFI)Lwjw;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    sget-object v2, Lhqs;->b:Lomh;

    .line 17
    .line 18
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Ljava/lang/Boolean;

    .line 23
    .line 24
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 25
    .line 26
    .line 27
    move-result v2

    .line 28
    if-eqz v2, :cond_0

    .line 29
    .line 30
    new-instance v2, Lwjp;

    .line 31
    .line 32
    const/high16 v29, 0x3f000000    # 0.5f

    .line 33
    .line 34
    const/high16 v30, 0x40000000    # 2.0f

    .line 35
    .line 36
    const v3, 0x3f19999a    # 0.6f

    .line 37
    .line 38
    .line 39
    const/high16 v4, 0x3f800000    # 1.0f

    .line 40
    .line 41
    const/high16 v5, 0x3f800000    # 1.0f

    .line 42
    .line 43
    const/high16 v6, 0x41f00000    # 30.0f

    .line 44
    .line 45
    const/4 v7, 0x0

    .line 46
    const/4 v8, 0x0

    .line 47
    const/high16 v9, 0x3f800000    # 1.0f

    .line 48
    .line 49
    const/4 v10, 0x1

    .line 50
    const/high16 v11, 0x41600000    # 14.0f

    .line 51
    .line 52
    const/4 v13, 0x0

    .line 53
    const/4 v14, 0x0

    .line 54
    const/4 v15, 0x0

    .line 55
    const/16 v16, 0x0

    .line 56
    .line 57
    const/high16 v17, 0x41f00000    # 30.0f

    .line 58
    .line 59
    const/high16 v18, 0x3f800000    # 1.0f

    .line 60
    .line 61
    const/high16 v19, 0x41a00000    # 20.0f

    .line 62
    .line 63
    const/high16 v21, 0x3f000000    # 0.5f

    .line 64
    .line 65
    const/high16 v22, 0x42400000    # 48.0f

    .line 66
    .line 67
    const/high16 v23, 0x41800000    # 16.0f

    .line 68
    .line 69
    const v24, 0x3d4ccccd    # 0.05f

    .line 70
    .line 71
    .line 72
    const/high16 v25, 0x41000000    # 8.0f

    .line 73
    .line 74
    const v26, 0x3f99999a    # 1.2f

    .line 75
    .line 76
    .line 77
    const/high16 v27, 0x3fc00000    # 1.5f

    .line 78
    .line 79
    const/high16 v28, 0x40c00000    # 6.0f

    .line 80
    .line 81
    move v12, v11

    .line 82
    move/from16 v20, v19

    .line 83
    .line 84
    invoke-direct/range {v2 .. v30}, Lwjp;-><init>(FFFFZFFZFFFFFFFFFFFFFFFFFFFF)V

    .line 85
    .line 86
    .line 87
    move-object v6, v2

    .line 88
    goto :goto_0

    .line 89
    :cond_0
    move-object v6, v4

    .line 90
    :goto_0
    const/4 v7, 0x0

    .line 91
    const/16 v8, 0xefe

    .line 92
    .line 93
    const/4 v2, 0x0

    .line 94
    const/4 v3, 0x0

    .line 95
    const/4 v4, 0x0

    .line 96
    const/4 v5, 0x0

    .line 97
    invoke-static/range {v0 .. v8}, Lwjn;->b(Lwjn;Lwjw;Lwjy;Lwkd;Lwjj;Lwkb;Lwjp;Lwjl;I)Lwjn;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    return-object v0
.end method

.method public final c()Lwjn;
    .locals 3

    .line 1
    invoke-virtual {p0}, Lwkt;->a()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lhqt;

    .line 6
    .line 7
    const/4 v2, 0x3

    .line 8
    invoke-direct {v1, p0, v2}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-static {v0, v1}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final d()Lwjn;
    .locals 15

    .line 1
    const/high16 v0, 0x418c0000    # 17.5f

    .line 2
    .line 3
    iget v1, p0, Lhqv;->g:F

    .line 4
    .line 5
    div-float v5, v0, v1

    .line 6
    .line 7
    invoke-super {p0}, Lwkt;->d()Lwjn;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance v0, Lwjw;

    .line 12
    .line 13
    const/high16 v1, 0x420c0000    # 35.0f

    .line 14
    .line 15
    invoke-static {v1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    const/high16 v2, 0x42200000    # 40.0f

    .line 20
    .line 21
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    const/high16 v3, 0x41e00000    # 28.0f

    .line 26
    .line 27
    invoke-static {v3}, Lwmc;->e(F)[F

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    const/high16 v7, 0x42200000    # 40.0f

    .line 32
    .line 33
    const/16 v8, 0x100

    .line 34
    .line 35
    const/high16 v4, 0x3f000000    # 0.5f

    .line 36
    .line 37
    const/4 v6, 0x1

    .line 38
    invoke-direct/range {v0 .. v8}, Lwjw;-><init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZFI)V

    .line 39
    .line 40
    .line 41
    const/4 v13, 0x0

    .line 42
    const/16 v14, 0xffe

    .line 43
    .line 44
    const/4 v8, 0x0

    .line 45
    const/4 v9, 0x0

    .line 46
    const/4 v10, 0x0

    .line 47
    const/4 v11, 0x0

    .line 48
    const/4 v12, 0x0

    .line 49
    move-object v6, p0

    .line 50
    move-object v7, v0

    .line 51
    invoke-static/range {v6 .. v14}, Lwjn;->b(Lwjn;Lwjw;Lwjy;Lwkd;Lwjj;Lwkb;Lwjp;Lwjl;I)Lwjn;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    return-object p0
.end method

.method public final e()Lwjn;
    .locals 3

    .line 1
    invoke-super {p0}, Lwkt;->e()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lwkt;->d()Lwjn;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    iget-object p0, p0, Lwjn;->a:Lwjw;

    .line 10
    .line 11
    new-instance v1, Lhqt;

    .line 12
    .line 13
    const/4 v2, 0x2

    .line 14
    invoke-direct {v1, p0, v2}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-static {v0, v1}, Lswn;->t(Lwjn;Lacxs;)Lwjn;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final f()Lylb;
    .locals 5

    .line 1
    invoke-super {p0}, Lwkt;->f()Lylb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, v0, Lylb;->b:Ljava/lang/Object;

    .line 6
    .line 7
    sget-object v2, Lwjm;->b:Lwjm;

    .line 8
    .line 9
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Lwkh;

    .line 14
    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-virtual {v1}, Lwkh;->a()Ljava/util/List;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    if-nez v2, :cond_0

    .line 26
    .line 27
    const/4 v2, 0x0

    .line 28
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    check-cast v1, Lwkl;

    .line 33
    .line 34
    const-wide/16 v3, 0x5dc

    .line 35
    .line 36
    iput-wide v3, v1, Lwkj;->a:J

    .line 37
    .line 38
    new-instance v3, Lhqu;

    .line 39
    .line 40
    const/4 v4, 0x1

    .line 41
    invoke-direct {v3, p0, v4}, Lhqu;-><init>(Ljava/lang/Object;I)V

    .line 42
    .line 43
    .line 44
    new-instance v4, Lhqu;

    .line 45
    .line 46
    invoke-direct {v4, p0, v2}, Lhqu;-><init>(Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    iget-object p0, v1, Lwkl;->f:Ljava/util/Map;

    .line 50
    .line 51
    sget-object v1, Lwly;->a:Lwlp;

    .line 52
    .line 53
    sget-object v1, Lwly;->f:Lwlm;

    .line 54
    .line 55
    invoke-interface {p0, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    sget-object v1, Lwly;->e:Lwlm;

    .line 59
    .line 60
    invoke-interface {p0, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 61
    .line 62
    .line 63
    sget-object v1, Lwly;->d:Lwlm;

    .line 64
    .line 65
    invoke-interface {p0, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    :cond_0
    return-object v0
.end method
