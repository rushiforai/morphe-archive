.class public final Lapg;
.super Lark;
.source "PG"

# interfaces
.implements Lakd;


# instance fields
.field public final a:Lasv;

.field public final b:Lapt;

.field public final c:Ljava/lang/String;

.field private final d:Laqd;

.field private final e:Laks;

.field private f:Lcdo;


# direct methods
.method public constructor <init>(Laqd;Ljava/lang/String;Lapt;)V
    .locals 4

    .line 1
    invoke-direct {p0, p1}, Lark;-><init>(Laqd;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lapg;->f:Lcdo;

    .line 6
    .line 7
    iput-object p1, p0, Lapg;->d:Laqd;

    .line 8
    .line 9
    iput-object p3, p0, Lapg;->b:Lapt;

    .line 10
    .line 11
    invoke-interface {p3}, Lapt;->b()Lasv;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    iput-object v1, p0, Lapg;->a:Lasv;

    .line 16
    .line 17
    iput-object p2, p0, Lapg;->c:Ljava/lang/String;

    .line 18
    .line 19
    if-eqz p2, :cond_3

    .line 20
    .line 21
    invoke-interface {p1}, Laqd;->p()Ljava/util/Set;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_1

    .line 34
    .line 35
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Laks;

    .line 40
    .line 41
    invoke-interface {v2}, Laks;->f()Laku;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    iget-object v3, v3, Laku;->d:Ljava/lang/String;

    .line 46
    .line 47
    invoke-virtual {p2, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    if-eqz v3, :cond_0

    .line 52
    .line 53
    move-object v0, v2

    .line 54
    goto :goto_1

    .line 55
    :cond_0
    goto :goto_0

    .line 56
    :cond_1
    :goto_1
    if-eqz v0, :cond_2

    .line 57
    .line 58
    const/4 v1, 0x1

    .line 59
    goto :goto_2

    .line 60
    :cond_2
    const/4 v1, 0x0

    .line 61
    :goto_2
    new-instance v2, Ljava/lang/StringBuilder;

    .line 62
    .line 63
    const-string v3, "Physical camera id "

    .line 64
    .line 65
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 69
    .line 70
    .line 71
    const-string p2, " not found in logical camera "

    .line 72
    .line 73
    invoke-virtual {v2, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    invoke-interface {p1}, Laqd;->l()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    invoke-virtual {v2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p1

    .line 87
    invoke-static {v1, p1}, Lbou;->h(ZLjava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    iput-object v0, p0, Lapg;->e:Laks;

    .line 91
    .line 92
    goto :goto_3

    .line 93
    :cond_3
    iput-object v0, p0, Lapg;->e:Laks;

    .line 94
    .line 95
    :goto_3
    sget p0, Lapr;->a:I

    .line 96
    .line 97
    sget-object p0, Lapt;->d:Laqw;

    .line 98
    .line 99
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 100
    .line 101
    invoke-static {p3, p0, p1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Ljava/lang/Boolean;

    .line 106
    .line 107
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 108
    .line 109
    .line 110
    sget-object p0, Lapt;->f:Laqw;

    .line 111
    .line 112
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 113
    .line 114
    invoke-static {p3, p0, p1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object p0

    .line 118
    check-cast p0, Ljava/lang/Boolean;

    .line 119
    .line 120
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 121
    .line 122
    .line 123
    return-void
.end method


# virtual methods
.method public final a()F
    .locals 1

    .line 1
    iget-object v0, p0, Lapg;->e:Laks;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Laks;->a()F

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0}, Lark;->a()F

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 1

    .line 1
    iget-object v0, p0, Lapg;->e:Laks;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Laks;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0}, Lark;->b()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final c()I
    .locals 1

    .line 1
    iget-object v0, p0, Lapg;->e:Laks;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Laks;->c()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0}, Lark;->c()I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final d(I)I
    .locals 1

    .line 1
    iget-object v0, p0, Lapg;->e:Laks;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0, p1}, Laks;->d(I)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0, p1}, Lark;->d(I)I

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    :goto_0
    return p0
.end method

.method public final f()Laku;
    .locals 1

    .line 1
    iget-object v0, p0, Lapg;->e:Laks;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-interface {v0}, Laks;->f()Laku;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-super {p0}, Lark;->f()Laku;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final g()Laqd;
    .locals 0

    .line 1
    iget-object p0, p0, Lapg;->d:Laqd;

    .line 2
    .line 3
    return-object p0
.end method

.method public final i()Lcdo;
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    filled-new-array {v0}, [I

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    iget-object v2, p0, Lapg;->a:Lasv;

    .line 7
    .line 8
    invoke-static {v2, v1}, Laus;->j(Lasv;[I)Z

    .line 9
    .line 10
    .line 11
    move-result v1

    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    new-instance p0, Lcdr;

    .line 15
    .line 16
    new-instance v0, Lavk;

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    const/high16 v2, 0x3f800000    # 1.0f

    .line 20
    .line 21
    invoke-direct {v0, v2, v2, v2, v1}, Lavk;-><init>(FFFF)V

    .line 22
    .line 23
    .line 24
    invoke-direct {p0, v0}, Lcdo;-><init>(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    if-eqz v2, :cond_3

    .line 29
    .line 30
    iget-object v1, p0, Lapg;->d:Laqd;

    .line 31
    .line 32
    invoke-interface {v1}, Laqd;->i()Lcdo;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    invoke-virtual {v3}, Lcdo;->c()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    check-cast v3, Lant;

    .line 41
    .line 42
    invoke-interface {v2}, Lasv;->b()Landroid/util/Range;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    if-eqz v2, :cond_3

    .line 47
    .line 48
    invoke-virtual {v2}, Landroid/util/Range;->getLower()Ljava/lang/Comparable;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    check-cast v4, Ljava/lang/Float;

    .line 53
    .line 54
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 55
    .line 56
    .line 57
    move-result v4

    .line 58
    invoke-interface {v3}, Lant;->c()F

    .line 59
    .line 60
    .line 61
    move-result v5

    .line 62
    cmpl-float v4, v4, v5

    .line 63
    .line 64
    if-nez v4, :cond_1

    .line 65
    .line 66
    invoke-virtual {v2}, Landroid/util/Range;->getUpper()Ljava/lang/Comparable;

    .line 67
    .line 68
    .line 69
    move-result-object v4

    .line 70
    check-cast v4, Ljava/lang/Float;

    .line 71
    .line 72
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    invoke-interface {v3}, Lant;->b()F

    .line 77
    .line 78
    .line 79
    move-result v3

    .line 80
    cmpl-float v3, v4, v3

    .line 81
    .line 82
    if-eqz v3, :cond_3

    .line 83
    .line 84
    :cond_1
    iget-object v3, p0, Lapg;->f:Lcdo;

    .line 85
    .line 86
    if-nez v3, :cond_2

    .line 87
    .line 88
    invoke-interface {v1}, Laqd;->i()Lcdo;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    new-instance v1, Lapf;

    .line 93
    .line 94
    invoke-direct {v1, v2, v0}, Lapf;-><init>(Ljava/lang/Object;I)V

    .line 95
    .line 96
    .line 97
    const-string v0, "source"

    .line 98
    .line 99
    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    new-instance v5, Lauj;

    .line 103
    .line 104
    invoke-virtual {v6}, Lcdo;->c()Ljava/lang/Object;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-interface {v1, v0}, Loo;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    invoke-direct {v5, v0, v1}, Lauj;-><init>(Ljava/lang/Object;Loo;)V

    .line 113
    .line 114
    .line 115
    const-string v0, "liveDataSource"

    .line 116
    .line 117
    invoke-static {v6, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    iget-object v4, v5, Lauj;->b:Lcdo;

    .line 121
    .line 122
    iput-object v6, v5, Lauj;->b:Lcdo;

    .line 123
    .line 124
    new-instance v3, Lpf;

    .line 125
    .line 126
    const/4 v7, 0x7

    .line 127
    const/4 v8, 0x0

    .line 128
    invoke-direct/range {v3 .. v8}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 129
    .line 130
    .line 131
    invoke-static {v3}, Laus;->i(Ljava/lang/Runnable;)V

    .line 132
    .line 133
    .line 134
    iput-object v5, p0, Lapg;->f:Lcdo;

    .line 135
    .line 136
    :cond_2
    iget-object p0, p0, Lapg;->f:Lcdo;

    .line 137
    .line 138
    goto :goto_0

    .line 139
    :cond_3
    iget-object p0, p0, Lapg;->d:Laqd;

    .line 140
    .line 141
    invoke-interface {p0}, Laqd;->i()Lcdo;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    :goto_0
    return-object p0
.end method

.method public final k(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Lapg;->e:Laks;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    instance-of p0, v0, Lakd;

    .line 6
    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    check-cast v0, Lakd;

    .line 10
    .line 11
    invoke-interface {v0, p1}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    iget-object p0, p0, Lapg;->d:Laqd;

    .line 17
    .line 18
    instance-of v0, p0, Lakd;

    .line 19
    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    check-cast p0, Lakd;

    .line 23
    .line 24
    invoke-interface {p0, p1}, Lakd;->k(Ljava/lang/Class;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const/4 p0, 0x0

    .line 30
    :goto_0
    return-object p0
.end method

.method public final p()Ljava/util/Set;
    .locals 1

    .line 1
    iget-object v0, p0, Lapg;->e:Laks;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Ljava/util/Collections;->EMPTY_SET:Ljava/util/Set;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    invoke-super {p0}, Lark;->p()Ljava/util/Set;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    :goto_0
    return-object p0
.end method
