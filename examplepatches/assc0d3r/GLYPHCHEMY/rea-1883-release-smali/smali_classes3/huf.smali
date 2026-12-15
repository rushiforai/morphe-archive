.class public final Lhuf;
.super Lwkq;
.source "PG"


# instance fields
.field public final a:J

.field private final b:[I

.field private final c:F


# direct methods
.method public constructor <init>(ILwmj;[IFJ)V
    .locals 1

    .line 1
    const-string v0, "energyPrimary"

    .line 2
    .line 3
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-direct {p0, p1, p2}, Lwkq;-><init>(Ljava/lang/Integer;Lwmj;)V

    .line 11
    .line 12
    .line 13
    iput-object p3, p0, Lhuf;->b:[I

    .line 14
    .line 15
    iput p4, p0, Lhuf;->c:F

    .line 16
    .line 17
    iput-wide p5, p0, Lhuf;->a:J

    .line 18
    .line 19
    return-void
.end method


# virtual methods
.method public final a()Lwjn;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwkq;->b()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final b()Lwjn;
    .locals 13

    .line 1
    invoke-super {p0}, Lwkq;->b()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget v1, p0, Lhuf;->c:F

    .line 6
    .line 7
    invoke-static {v1}, Lwmc;->e(F)[F

    .line 8
    .line 9
    .line 10
    move-result-object v4

    .line 11
    new-instance v1, Lwjw;

    .line 12
    .line 13
    const/4 v11, 0x0

    .line 14
    const/16 v12, 0x86f

    .line 15
    .line 16
    const/4 v2, 0x0

    .line 17
    const/4 v3, 0x0

    .line 18
    const/4 v5, 0x0

    .line 19
    const/4 v6, 0x0

    .line 20
    const/4 v7, 0x1

    .line 21
    const/4 v8, 0x1

    .line 22
    const/4 v9, 0x1

    .line 23
    const/4 v10, 0x0

    .line 24
    invoke-direct/range {v1 .. v12}, Lwjw;-><init>(Ljava/lang/Float;Ljava/lang/Float;[FFFZZZFLjava/lang/String;I)V

    .line 25
    .line 26
    .line 27
    iget-object v2, v0, Lwjn;->f:Lwjj;

    .line 28
    .line 29
    const/4 v9, 0x0

    .line 30
    if-eqz v2, :cond_0

    .line 31
    .line 32
    iget-object v3, p0, Lhuf;->b:[I

    .line 33
    .line 34
    aget v5, v3, v8

    .line 35
    .line 36
    const v6, 0x3f99999a    # 1.2f

    .line 37
    .line 38
    .line 39
    const/16 v7, 0x9eb

    .line 40
    .line 41
    const v3, 0x408ccccd    # 4.4f

    .line 42
    .line 43
    .line 44
    const v4, 0x3f333333    # 0.7f

    .line 45
    .line 46
    .line 47
    invoke-static/range {v2 .. v7}, Lwjj;->a(Lwjj;FFIFI)Lwjj;

    .line 48
    .line 49
    .line 50
    move-result-object v2

    .line 51
    move-object v4, v2

    .line 52
    goto :goto_0

    .line 53
    :cond_0
    move-object v4, v9

    .line 54
    :goto_0
    iget-object v2, v0, Lwjn;->j:Lwjl;

    .line 55
    .line 56
    const v3, 0x3f99999a    # 1.2f

    .line 57
    .line 58
    .line 59
    if-eqz v2, :cond_1

    .line 60
    .line 61
    iget-object v5, p0, Lhuf;->b:[I

    .line 62
    .line 63
    aget v5, v5, v8

    .line 64
    .line 65
    const v6, 0x3df5c28f    # 0.12f

    .line 66
    .line 67
    .line 68
    const v7, 0xf3f9

    .line 69
    .line 70
    .line 71
    invoke-static {v2, v3, v5, v6, v7}, Lwjl;->a(Lwjl;FIFI)Lwjl;

    .line 72
    .line 73
    .line 74
    move-result-object v2

    .line 75
    move-object v7, v2

    .line 76
    goto :goto_1

    .line 77
    :cond_1
    move-object v7, v9

    .line 78
    :goto_1
    iget-object v2, v0, Lwjn;->e:Lwkd;

    .line 79
    .line 80
    if-eqz v2, :cond_2

    .line 81
    .line 82
    const/high16 v5, 0x42000000    # 32.0f

    .line 83
    .line 84
    const/16 v6, 0x9

    .line 85
    .line 86
    invoke-static {v2, v5, v3, v6}, Lwkd;->a(Lwkd;FFI)Lwkd;

    .line 87
    .line 88
    .line 89
    move-result-object v2

    .line 90
    move-object v3, v2

    .line 91
    goto :goto_2

    .line 92
    :cond_2
    move-object v3, v9

    .line 93
    :goto_2
    iget-object v2, v0, Lwjn;->h:Lwkb;

    .line 94
    .line 95
    if-eqz v2, :cond_3

    .line 96
    .line 97
    iget-object p0, p0, Lhuf;->b:[I

    .line 98
    .line 99
    aget p0, p0, v8

    .line 100
    .line 101
    const/16 v5, 0xbe

    .line 102
    .line 103
    const v6, 0x3fa66666    # 1.3f

    .line 104
    .line 105
    .line 106
    invoke-static {v2, v6, p0, v5}, Lwkb;->a(Lwkb;FII)Lwkb;

    .line 107
    .line 108
    .line 109
    move-result-object v9

    .line 110
    :cond_3
    move-object v5, v9

    .line 111
    const/4 v6, 0x0

    .line 112
    const/16 v8, 0xd4e

    .line 113
    .line 114
    const/4 v2, 0x0

    .line 115
    invoke-static/range {v0 .. v8}, Lwjn;->b(Lwjn;Lwjw;Lwjy;Lwkd;Lwjj;Lwkb;Lwjp;Lwjl;I)Lwjn;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    return-object p0
.end method

.method public final c()Lwjn;
    .locals 9

    .line 1
    invoke-virtual {p0}, Lwkq;->b()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, v0, Lwjn;->b:Lwjy;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    const/high16 v2, 0x3f800000    # 1.0f

    .line 11
    .line 12
    invoke-static {p0, v2}, Lwjy;->a(Lwjy;F)Lwjy;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    move-object v2, p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move-object v2, v1

    .line 19
    :goto_0
    iget-object v3, v0, Lwjn;->f:Lwjj;

    .line 20
    .line 21
    if-eqz v3, :cond_1

    .line 22
    .line 23
    const/4 v7, 0x0

    .line 24
    const/16 v8, 0xbff

    .line 25
    .line 26
    const/4 v4, 0x0

    .line 27
    const/4 v5, 0x0

    .line 28
    const/4 v6, 0x0

    .line 29
    invoke-static/range {v3 .. v8}, Lwjj;->a(Lwjj;FFIFI)Lwjj;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    move-object v4, p0

    .line 34
    goto :goto_1

    .line 35
    :cond_1
    move-object v4, v1

    .line 36
    :goto_1
    iget-object p0, v0, Lwjn;->j:Lwjl;

    .line 37
    .line 38
    const/4 v3, 0x0

    .line 39
    const/4 v5, 0x0

    .line 40
    if-eqz p0, :cond_2

    .line 41
    .line 42
    const v6, 0xfffd

    .line 43
    .line 44
    .line 45
    invoke-static {p0, v5, v3, v5, v6}, Lwjl;->a(Lwjl;FIFI)Lwjl;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    move-object v7, p0

    .line 50
    goto :goto_2

    .line 51
    :cond_2
    move-object v7, v1

    .line 52
    :goto_2
    iget-object p0, v0, Lwjn;->e:Lwkd;

    .line 53
    .line 54
    if-eqz p0, :cond_3

    .line 55
    .line 56
    const/16 v6, 0xb

    .line 57
    .line 58
    invoke-static {p0, v5, v5, v6}, Lwkd;->a(Lwkd;FFI)Lwkd;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    goto :goto_3

    .line 63
    :cond_3
    move-object p0, v1

    .line 64
    :goto_3
    iget-object v6, v0, Lwjn;->h:Lwkb;

    .line 65
    .line 66
    if-eqz v6, :cond_4

    .line 67
    .line 68
    const/16 v1, 0xfe

    .line 69
    .line 70
    invoke-static {v6, v5, v3, v1}, Lwkb;->a(Lwkb;FII)Lwkb;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    :cond_4
    move-object v5, v1

    .line 75
    const/4 v6, 0x0

    .line 76
    const/16 v8, 0xd4d

    .line 77
    .line 78
    const/4 v1, 0x0

    .line 79
    move-object v3, p0

    .line 80
    invoke-static/range {v0 .. v8}, Lwjn;->b(Lwjn;Lwjw;Lwjy;Lwkd;Lwjj;Lwkb;Lwjp;Lwjl;I)Lwjn;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    return-object p0
.end method

.method public final d()Lwjn;
    .locals 9

    .line 1
    invoke-virtual {p0}, Lwkq;->b()Lwjn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object p0, v0, Lwjn;->b:Lwjy;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-static {p0, v2}, Lwjy;->a(Lwjy;F)Lwjy;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    move-object p0, v1

    .line 17
    :goto_0
    iget-object v3, v0, Lwjn;->f:Lwjj;

    .line 18
    .line 19
    if-eqz v3, :cond_1

    .line 20
    .line 21
    const/4 v7, 0x0

    .line 22
    const/16 v8, 0xbff

    .line 23
    .line 24
    const/4 v4, 0x0

    .line 25
    const/4 v5, 0x0

    .line 26
    const/4 v6, 0x0

    .line 27
    invoke-static/range {v3 .. v8}, Lwjj;->a(Lwjj;FFIFI)Lwjj;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    move-object v4, v3

    .line 32
    goto :goto_1

    .line 33
    :cond_1
    move-object v4, v1

    .line 34
    :goto_1
    iget-object v3, v0, Lwjn;->j:Lwjl;

    .line 35
    .line 36
    const/4 v5, 0x0

    .line 37
    if-eqz v3, :cond_2

    .line 38
    .line 39
    const v6, 0xfffd

    .line 40
    .line 41
    .line 42
    invoke-static {v3, v2, v5, v2, v6}, Lwjl;->a(Lwjl;FIFI)Lwjl;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    move-object v7, v3

    .line 47
    goto :goto_2

    .line 48
    :cond_2
    move-object v7, v1

    .line 49
    :goto_2
    iget-object v3, v0, Lwjn;->e:Lwkd;

    .line 50
    .line 51
    if-eqz v3, :cond_3

    .line 52
    .line 53
    const/16 v6, 0xb

    .line 54
    .line 55
    invoke-static {v3, v2, v2, v6}, Lwkd;->a(Lwkd;FFI)Lwkd;

    .line 56
    .line 57
    .line 58
    move-result-object v3

    .line 59
    goto :goto_3

    .line 60
    :cond_3
    move-object v3, v1

    .line 61
    :goto_3
    iget-object v6, v0, Lwjn;->h:Lwkb;

    .line 62
    .line 63
    if-eqz v6, :cond_4

    .line 64
    .line 65
    const/16 v1, 0xfe

    .line 66
    .line 67
    invoke-static {v6, v2, v5, v1}, Lwkb;->a(Lwkb;FII)Lwkb;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    :cond_4
    move-object v5, v1

    .line 72
    const/4 v6, 0x0

    .line 73
    const/16 v8, 0xd4d

    .line 74
    .line 75
    const/4 v1, 0x0

    .line 76
    move-object v2, p0

    .line 77
    invoke-static/range {v0 .. v8}, Lwjn;->b(Lwjn;Lwjw;Lwjy;Lwkd;Lwjj;Lwkb;Lwjp;Lwjl;I)Lwjn;

    .line 78
    .line 79
    .line 80
    move-result-object p0

    .line 81
    return-object p0
.end method

.method public final f()Lylb;
    .locals 5

    .line 1
    new-instance v0, Lylb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lylb;-><init>(Lwjn;)V

    .line 5
    .line 6
    .line 7
    iget-object v1, v0, Lylb;->b:Ljava/lang/Object;

    .line 8
    .line 9
    sget-object v2, Lwjm;->b:Lwjm;

    .line 10
    .line 11
    new-instance v3, Lhqt;

    .line 12
    .line 13
    const/4 v4, 0x4

    .line 14
    invoke-direct {v3, p0, v4}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 18
    .line 19
    .line 20
    move-result-object v3

    .line 21
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    sget-object v2, Lwjm;->c:Lwjm;

    .line 25
    .line 26
    new-instance v3, Lhqt;

    .line 27
    .line 28
    const/4 v4, 0x5

    .line 29
    invoke-direct {v3, p0, v4}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 30
    .line 31
    .line 32
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-interface {v1, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    sget-object v2, Lwjm;->d:Lwjm;

    .line 40
    .line 41
    new-instance v3, Lhqt;

    .line 42
    .line 43
    const/4 v4, 0x6

    .line 44
    invoke-direct {v3, p0, v4}, Lhqt;-><init>(Ljava/lang/Object;I)V

    .line 45
    .line 46
    .line 47
    invoke-static {v3}, Lswn;->G(Lacxs;)Lwkh;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-interface {v1, v2, p0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    return-object v0
.end method
