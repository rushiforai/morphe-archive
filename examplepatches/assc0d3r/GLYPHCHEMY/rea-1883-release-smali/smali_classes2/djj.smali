.class public final Ldjj;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lgna;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "k"

    .line 2
    .line 3
    filled-new-array {v0}, [Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Lgna;->K([Ljava/lang/String;)Lgna;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    sput-object v0, Ldjj;->a:Lgna;

    .line 12
    .line 13
    return-void
.end method

.method public static a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;
    .locals 7

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ldka;->p()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    const/4 v2, 0x6

    .line 11
    if-ne v1, v2, :cond_0

    .line 12
    .line 13
    const-string p0, "Lottie doesn\'t support expressions."

    .line 14
    .line 15
    invoke-virtual {p1, p0}, Ldec;->e(Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    goto :goto_4

    .line 19
    :cond_0
    invoke-virtual {p0}, Ldka;->h()V

    .line 20
    .line 21
    .line 22
    :goto_0
    invoke-virtual {p0}, Ldka;->n()Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-eqz v1, :cond_5

    .line 27
    .line 28
    sget-object v1, Ldjj;->a:Lgna;

    .line 29
    .line 30
    invoke-virtual {p0, v1}, Ldka;->q(Lgna;)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Ldka;->m()V

    .line 37
    .line 38
    .line 39
    move-object v1, p0

    .line 40
    move-object v2, p1

    .line 41
    move v3, p2

    .line 42
    move-object v4, p3

    .line 43
    move v6, p4

    .line 44
    goto/16 :goto_3

    .line 45
    .line 46
    :cond_1
    invoke-virtual {p0}, Ldka;->p()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    const/4 v2, 0x1

    .line 51
    if-ne v1, v2, :cond_4

    .line 52
    .line 53
    invoke-virtual {p0}, Ldka;->g()V

    .line 54
    .line 55
    .line 56
    invoke-virtual {p0}, Ldka;->p()I

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    const/4 v2, 0x7

    .line 61
    if-eq v1, v2, :cond_3

    .line 62
    .line 63
    :goto_1
    invoke-virtual {p0}, Ldka;->n()Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_2

    .line 68
    .line 69
    const/4 v5, 0x1

    .line 70
    move-object v1, p0

    .line 71
    move-object v2, p1

    .line 72
    move v3, p2

    .line 73
    move-object v4, p3

    .line 74
    move v6, p4

    .line 75
    invoke-static/range {v1 .. v6}, Ldji;->a(Ldka;Ldec;FLdjx;ZZ)Ldko;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    invoke-interface {v0, p0}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-object p0, v1

    .line 83
    goto :goto_1

    .line 84
    :cond_2
    move-object v1, p0

    .line 85
    move-object v2, p1

    .line 86
    move v3, p2

    .line 87
    move-object v4, p3

    .line 88
    move v6, p4

    .line 89
    goto :goto_2

    .line 90
    :cond_3
    move-object v1, p0

    .line 91
    move-object v2, p1

    .line 92
    move v3, p2

    .line 93
    move-object v4, p3

    .line 94
    move v6, p4

    .line 95
    sget p0, Ldji;->c:I

    .line 96
    .line 97
    invoke-interface {v4, v1, v3}, Ldjx;->a(Ldka;F)Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    new-instance p1, Ldko;

    .line 102
    .line 103
    invoke-direct {p1, p0}, Ldko;-><init>(Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    :goto_2
    invoke-virtual {v1}, Ldka;->i()V

    .line 110
    .line 111
    .line 112
    goto :goto_3

    .line 113
    :cond_4
    move-object v1, p0

    .line 114
    move-object v2, p1

    .line 115
    move v3, p2

    .line 116
    move-object v4, p3

    .line 117
    move v6, p4

    .line 118
    sget p0, Ldji;->c:I

    .line 119
    .line 120
    invoke-interface {v4, v1, v3}, Ldjx;->a(Ldka;F)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    new-instance p1, Ldko;

    .line 125
    .line 126
    invoke-direct {p1, p0}, Ldko;-><init>(Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 130
    .line 131
    .line 132
    :goto_3
    move-object p0, v1

    .line 133
    move-object p1, v2

    .line 134
    move p2, v3

    .line 135
    move-object p3, v4

    .line 136
    move p4, v6

    .line 137
    goto :goto_0

    .line 138
    :cond_5
    move-object v1, p0

    .line 139
    invoke-virtual {v1}, Ldka;->j()V

    .line 140
    .line 141
    .line 142
    invoke-static {v0}, Ldjj;->b(Ljava/util/List;)V

    .line 143
    .line 144
    .line 145
    :goto_4
    return-object v0
.end method

.method public static b(Ljava/util/List;)V
    .locals 5

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    add-int/lit8 v2, v0, -0x1

    .line 7
    .line 8
    if-ge v1, v2, :cond_1

    .line 9
    .line 10
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    check-cast v2, Ldko;

    .line 15
    .line 16
    add-int/lit8 v1, v1, 0x1

    .line 17
    .line 18
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    check-cast v3, Ldko;

    .line 23
    .line 24
    iget v4, v3, Ldko;->g:F

    .line 25
    .line 26
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 27
    .line 28
    .line 29
    move-result-object v4

    .line 30
    iput-object v4, v2, Ldko;->h:Ljava/lang/Float;

    .line 31
    .line 32
    iget-object v4, v2, Ldko;->c:Ljava/lang/Object;

    .line 33
    .line 34
    if-nez v4, :cond_0

    .line 35
    .line 36
    iget-object v3, v3, Ldko;->b:Ljava/lang/Object;

    .line 37
    .line 38
    if-eqz v3, :cond_0

    .line 39
    .line 40
    iput-object v3, v2, Ldko;->c:Ljava/lang/Object;

    .line 41
    .line 42
    instance-of v3, v2, Ldgg;

    .line 43
    .line 44
    if-eqz v3, :cond_0

    .line 45
    .line 46
    check-cast v2, Ldgg;

    .line 47
    .line 48
    invoke-virtual {v2}, Ldgg;->a()V

    .line 49
    .line 50
    .line 51
    :cond_0
    goto :goto_0

    .line 52
    :cond_1
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    check-cast v0, Ldko;

    .line 57
    .line 58
    iget-object v1, v0, Ldko;->b:Ljava/lang/Object;

    .line 59
    .line 60
    if-eqz v1, :cond_2

    .line 61
    .line 62
    iget-object v1, v0, Ldko;->c:Ljava/lang/Object;

    .line 63
    .line 64
    if-nez v1, :cond_3

    .line 65
    .line 66
    :cond_2
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    const/4 v2, 0x1

    .line 71
    if-le v1, v2, :cond_3

    .line 72
    .line 73
    invoke-interface {p0, v0}, Ljava/util/List;->remove(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    :cond_3
    return-void
.end method
