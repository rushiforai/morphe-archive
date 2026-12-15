.class public final Laxs;
.super Lans;
.source "PG"


# instance fields
.field public final a:Laxx;

.field public b:Lawt;

.field c:Lasn;

.field d:Lasn;

.field private final e:Laxu;

.field private final f:Lale;

.field private final t:Lale;

.field private u:Laxc;

.field private v:Lawp;

.field private w:Lawp;

.field private x:Lawp;

.field private y:Lawp;

.field private z:Laso;


# direct methods
.method public constructor <init>(Laqf;Laqf;Lale;Lale;Ljava/util/Set;Ljava/util/List;Lato;)V
    .locals 1

    .line 1
    invoke-static {p5}, Laxs;->t(Ljava/util/Set;)Laxu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-direct {p0, v0}, Lans;-><init>(Latk;)V

    .line 6
    .line 7
    .line 8
    invoke-static {p5}, Laxs;->t(Ljava/util/Set;)Laxu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Laxs;->e:Laxu;

    .line 13
    .line 14
    iput-object p3, p0, Laxs;->f:Lale;

    .line 15
    .line 16
    iput-object p4, p0, Laxs;->t:Lale;

    .line 17
    .line 18
    move-object p3, p2

    .line 19
    move-object p2, p1

    .line 20
    new-instance p1, Laxx;

    .line 21
    .line 22
    invoke-virtual {p0, p5, p6}, Laxs;->a(Ljava/util/Set;Ljava/util/List;)Ljava/util/Map;

    .line 23
    .line 24
    .line 25
    move-result-object p6

    .line 26
    move-object p4, p5

    .line 27
    move-object p5, p7

    .line 28
    new-instance p7, Lacjv;

    .line 29
    .line 30
    const/4 v0, 0x0

    .line 31
    invoke-direct {p7, p0, v0}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 32
    .line 33
    .line 34
    invoke-direct/range {p1 .. p7}, Laxx;-><init>(Laqf;Laqf;Ljava/util/Set;Lato;Ljava/util/Map;Lacjv;)V

    .line 35
    .line 36
    .line 37
    iput-object p1, p0, Laxs;->a:Laxx;

    .line 38
    .line 39
    invoke-virtual {p0, p4}, Laxs;->q(Ljava/util/Set;)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method private final U(Lawp;Latk;Lasz;)Lasn;
    .locals 9

    .line 1
    iget-object v0, p3, Lasz;->b:Landroid/util/Size;

    .line 2
    .line 3
    invoke-static {p2, v0}, Lasn;->b(Latk;Landroid/util/Size;)Lasn;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    new-instance v1, Ljava/util/ArrayList;

    .line 8
    .line 9
    invoke-virtual {p0}, Laxs;->h()Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-interface {v2}, Ljava/util/Set;->size()I

    .line 14
    .line 15
    .line 16
    move-result v2

    .line 17
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0}, Laxs;->h()Ljava/util/Set;

    .line 21
    .line 22
    .line 23
    move-result-object v2

    .line 24
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-eqz v3, :cond_0

    .line 33
    .line 34
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    check-cast v3, Lans;

    .line 39
    .line 40
    iget-object v3, v3, Lans;->j:Latk;

    .line 41
    .line 42
    invoke-interface {v1, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    goto :goto_0

    .line 46
    :cond_0
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    const/4 v2, -0x1

    .line 51
    move v3, v2

    .line 52
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-eqz v4, :cond_4

    .line 57
    .line 58
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    check-cast v4, Latk;

    .line 63
    .line 64
    invoke-interface {v4}, Latk;->y()Lasu;

    .line 65
    .line 66
    .line 67
    move-result-object v5

    .line 68
    if-eqz v5, :cond_1

    .line 69
    .line 70
    invoke-virtual {v5}, Lasu;->b()I

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    invoke-static {v3, v5}, Lasu;->a(II)I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    :cond_1
    invoke-static {v4, v0}, Lasn;->b(Latk;Landroid/util/Size;)Lasn;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    invoke-virtual {v4}, Lasn;->a()Lasu;

    .line 83
    .line 84
    .line 85
    move-result-object v4

    .line 86
    invoke-virtual {v4}, Lasu;->f()Ljava/util/List;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    invoke-virtual {p2, v5}, Lasn;->d(Ljava/util/Collection;)V

    .line 91
    .line 92
    .line 93
    iget-object v5, v4, Lasu;->e:Ljava/util/List;

    .line 94
    .line 95
    invoke-interface {v5}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 96
    .line 97
    .line 98
    move-result-object v5

    .line 99
    :goto_2
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    if-eqz v6, :cond_3

    .line 104
    .line 105
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v6

    .line 109
    check-cast v6, Laki;

    .line 110
    .line 111
    iget-object v7, p2, Lasn;->i:Lrdr;

    .line 112
    .line 113
    invoke-virtual {v7, v6}, Lrdr;->q(Laki;)V

    .line 114
    .line 115
    .line 116
    iget-object v7, p2, Lasn;->d:Ljava/util/List;

    .line 117
    .line 118
    invoke-interface {v7, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result v8

    .line 122
    if-nez v8, :cond_2

    .line 123
    .line 124
    invoke-interface {v7, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 125
    .line 126
    .line 127
    :cond_2
    goto :goto_2

    .line 128
    :cond_3
    iget-object v5, v4, Lasu;->d:Ljava/util/List;

    .line 129
    .line 130
    invoke-virtual {p2, v5}, Lasn;->e(Ljava/util/List;)V

    .line 131
    .line 132
    .line 133
    iget-object v5, v4, Lasu;->c:Ljava/util/List;

    .line 134
    .line 135
    invoke-virtual {p2, v5}, Lasn;->c(Ljava/util/Collection;)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v4}, Lasu;->d()Laqz;

    .line 139
    .line 140
    .line 141
    move-result-object v4

    .line 142
    invoke-virtual {p2, v4}, Lasn;->g(Laqz;)V

    .line 143
    .line 144
    .line 145
    goto :goto_1

    .line 146
    :cond_4
    if-eq v3, v2, :cond_5

    .line 147
    .line 148
    invoke-virtual {p2, v3}, Lasn;->m(I)V

    .line 149
    .line 150
    .line 151
    :cond_5
    invoke-static {}, Laus;->h()V

    .line 152
    .line 153
    .line 154
    invoke-virtual {p1}, Lawp;->e()V

    .line 155
    .line 156
    .line 157
    invoke-virtual {p1}, Lawp;->d()V

    .line 158
    .line 159
    .line 160
    iget-object p1, p1, Lawp;->j:Lawo;

    .line 161
    .line 162
    iget-object v0, p3, Lasz;->d:Lalf;

    .line 163
    .line 164
    iget-object v1, p0, Lans;->o:Ljava/lang/String;

    .line 165
    .line 166
    invoke-virtual {p2, p1, v0, v1, v2}, Lasn;->j(Lard;Lalf;Ljava/lang/String;I)V

    .line 167
    .line 168
    .line 169
    iget-object p1, p0, Laxs;->a:Laxx;

    .line 170
    .line 171
    iget-object p1, p1, Laxx;->o:Laki;

    .line 172
    .line 173
    invoke-virtual {p2, p1}, Lasn;->p(Laki;)V

    .line 174
    .line 175
    .line 176
    iget-object p1, p3, Lasz;->g:Laqz;

    .line 177
    .line 178
    if-eqz p1, :cond_6

    .line 179
    .line 180
    invoke-virtual {p2, p1}, Lasn;->g(Laqz;)V

    .line 181
    .line 182
    .line 183
    :cond_6
    iget p1, p3, Lasz;->e:I

    .line 184
    .line 185
    iput p1, p2, Lasn;->g:I

    .line 186
    .line 187
    invoke-virtual {p0, p2, p3}, Lans;->T(Lasn;Lasz;)V

    .line 188
    .line 189
    .line 190
    return-object p2
.end method

.method private final V(Lasn;Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V
    .locals 8

    .line 1
    iget-object v0, p0, Laxs;->z:Laso;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {v0}, Laso;->b()V

    .line 6
    .line 7
    .line 8
    :cond_0
    new-instance v0, Laso;

    .line 9
    .line 10
    new-instance v1, Laxr;

    .line 11
    .line 12
    move-object v2, p0

    .line 13
    move-object v3, p2

    .line 14
    move-object v4, p3

    .line 15
    move-object v5, p4

    .line 16
    move-object v6, p5

    .line 17
    move-object v7, p6

    .line 18
    invoke-direct/range {v1 .. v7}, Laxr;-><init>(Laxs;Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V

    .line 19
    .line 20
    .line 21
    invoke-direct {v0, v1}, Laso;-><init>(Lasp;)V

    .line 22
    .line 23
    .line 24
    iput-object v0, v2, Laxs;->z:Laso;

    .line 25
    .line 26
    iput-object v0, p1, Lasn;->e:Lasp;

    .line 27
    .line 28
    return-void
.end method

.method private final r(Landroid/util/Size;)Landroid/graphics/Rect;
    .locals 2

    .line 1
    iget-object p0, p0, Lans;->m:Landroid/graphics/Rect;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    new-instance p0, Landroid/graphics/Rect;

    .line 6
    .line 7
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    const/4 v1, 0x0

    .line 16
    invoke-direct {p0, v1, v1, v0, p1}, Landroid/graphics/Rect;-><init>(IIII)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-object p0
.end method

.method private final s(Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)Lawp;
    .locals 10

    .line 1
    new-instance v0, Lawp;

    .line 2
    .line 3
    iget-object v4, p0, Lans;->n:Landroid/graphics/Matrix;

    .line 4
    .line 5
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Laqf;

    .line 14
    .line 15
    invoke-interface {v1}, Laqf;->r()Z

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    iget-object v1, p4, Lasz;->b:Landroid/util/Size;

    .line 20
    .line 21
    invoke-direct {p0, v1}, Laxs;->r(Landroid/util/Size;)Landroid/graphics/Rect;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    move-object v6, v1

    .line 30
    check-cast v6, Landroid/graphics/Rect;

    .line 31
    .line 32
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 33
    .line 34
    .line 35
    move-result-object v1

    .line 36
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Laqf;

    .line 41
    .line 42
    const/4 v2, 0x0

    .line 43
    invoke-virtual {p0, v1, v2}, Lans;->y(Laqf;Z)I

    .line 44
    .line 45
    .line 46
    move-result v7

    .line 47
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    check-cast v1, Laqf;

    .line 56
    .line 57
    invoke-virtual {p0, v1}, Lans;->S(Laqf;)Z

    .line 58
    .line 59
    .line 60
    move-result v9

    .line 61
    const/4 v1, 0x3

    .line 62
    const/16 v2, 0x22

    .line 63
    .line 64
    const/4 v8, -0x1

    .line 65
    move-object v3, p4

    .line 66
    invoke-direct/range {v0 .. v9}, Lawp;-><init>(IILasz;Landroid/graphics/Matrix;ZLandroid/graphics/Rect;IIZ)V

    .line 67
    .line 68
    .line 69
    iput-object v0, p0, Laxs;->v:Lawp;

    .line 70
    .line 71
    invoke-virtual {p0}, Lans;->C()Laqf;

    .line 72
    .line 73
    .line 74
    move-result-object p4

    .line 75
    invoke-static {p4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object p4

    .line 79
    check-cast p4, Laqf;

    .line 80
    .line 81
    iput-object v0, p0, Laxs;->x:Lawp;

    .line 82
    .line 83
    iget-object p4, p0, Laxs;->v:Lawp;

    .line 84
    .line 85
    invoke-direct {p0, p4, p3, v3}, Laxs;->U(Lawp;Latk;Lasz;)Lasn;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    iput-object v1, p0, Laxs;->c:Lasn;

    .line 90
    .line 91
    move-object v0, p0

    .line 92
    move-object v2, p1

    .line 93
    move-object v4, p3

    .line 94
    move-object v6, p5

    .line 95
    move-object v5, v3

    .line 96
    move-object v3, p2

    .line 97
    invoke-direct/range {v0 .. v6}, Laxs;->V(Lasn;Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V

    .line 98
    .line 99
    .line 100
    iget-object p0, v0, Laxs;->x:Lawp;

    .line 101
    .line 102
    return-object p0
.end method

.method private static t(Ljava/util/Set;)Laxu;
    .locals 5

    .line 1
    new-instance v0, Laxt;

    .line 2
    .line 3
    invoke-static {}, Larz;->a()Larz;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-direct {v0, v1}, Laxt;-><init>(Larz;)V

    .line 8
    .line 9
    .line 10
    iget-object v0, v0, Laxt;->a:Larz;

    .line 11
    .line 12
    sget-object v1, Laro;->l:Laqw;

    .line 13
    .line 14
    const/16 v2, 0x22

    .line 15
    .line 16
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-virtual {v0, v1, v2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    new-instance v1, Ljava/util/ArrayList;

    .line 24
    .line 25
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 26
    .line 27
    .line 28
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-eqz v2, :cond_1

    .line 37
    .line 38
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    check-cast v2, Lans;

    .line 43
    .line 44
    iget-object v3, v2, Lans;->j:Latk;

    .line 45
    .line 46
    sget-object v4, Latk;->A:Laqw;

    .line 47
    .line 48
    invoke-interface {v3, v4}, Latk;->v(Laqw;)Z

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    if-eqz v3, :cond_0

    .line 53
    .line 54
    iget-object v2, v2, Lans;->j:Latk;

    .line 55
    .line 56
    invoke-interface {v2}, Latk;->l()Latm;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    invoke-interface {v1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    goto :goto_1

    .line 64
    :cond_0
    const-string v2, "StreamSharing"

    .line 65
    .line 66
    const-string v3, "A child does not have capture type."

    .line 67
    .line 68
    invoke-static {v2, v3}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 69
    .line 70
    .line 71
    :goto_1
    goto :goto_0

    .line 72
    :cond_1
    sget-object p0, Laxu;->a:Laqw;

    .line 73
    .line 74
    invoke-virtual {v0, p0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    sget-object p0, Larq;->L:Laqw;

    .line 78
    .line 79
    const/4 v1, 0x2

    .line 80
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    invoke-virtual {v0, p0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    sget-object p0, Latk;->E:Laqw;

    .line 88
    .line 89
    sget-object v1, Lata;->f:Lata;

    .line 90
    .line 91
    invoke-virtual {v0, p0, v1}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    new-instance p0, Laxu;

    .line 95
    .line 96
    invoke-static {v0}, Lasc;->f(Laqz;)Lasc;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    invoke-direct {p0, v0}, Laxu;-><init>(Lasc;)V

    .line 101
    .line 102
    .line 103
    return-object p0
.end method

.method private final u()V
    .locals 4

    .line 1
    iget-object v0, p0, Laxs;->z:Laso;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    invoke-virtual {v0}, Laso;->b()V

    .line 7
    .line 8
    .line 9
    iput-object v1, p0, Laxs;->z:Laso;

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Laxs;->a:Laxx;

    .line 12
    .line 13
    invoke-static {}, Laus;->h()V

    .line 14
    .line 15
    .line 16
    iget-object v0, v0, Laxx;->k:Ljava/util/Map;

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 19
    .line 20
    .line 21
    iget-object v0, p0, Laxs;->v:Lawp;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-virtual {v0}, Lawp;->f()V

    .line 26
    .line 27
    .line 28
    iput-object v1, p0, Laxs;->v:Lawp;

    .line 29
    .line 30
    :cond_1
    iget-object v0, p0, Laxs;->w:Lawp;

    .line 31
    .line 32
    if-eqz v0, :cond_2

    .line 33
    .line 34
    invoke-virtual {v0}, Lawp;->f()V

    .line 35
    .line 36
    .line 37
    iput-object v1, p0, Laxs;->w:Lawp;

    .line 38
    .line 39
    :cond_2
    iget-object v0, p0, Laxs;->x:Lawp;

    .line 40
    .line 41
    if-eqz v0, :cond_3

    .line 42
    .line 43
    invoke-virtual {v0}, Lawp;->f()V

    .line 44
    .line 45
    .line 46
    iput-object v1, p0, Laxs;->x:Lawp;

    .line 47
    .line 48
    :cond_3
    iget-object v0, p0, Laxs;->y:Lawp;

    .line 49
    .line 50
    if-eqz v0, :cond_4

    .line 51
    .line 52
    invoke-virtual {v0}, Lawp;->f()V

    .line 53
    .line 54
    .line 55
    iput-object v1, p0, Laxs;->y:Lawp;

    .line 56
    .line 57
    :cond_4
    iget-object v0, p0, Laxs;->b:Lawt;

    .line 58
    .line 59
    if-eqz v0, :cond_5

    .line 60
    .line 61
    iget-object v2, v0, Lawt;->a:Lawr;

    .line 62
    .line 63
    invoke-interface {v2}, Lawr;->d()V

    .line 64
    .line 65
    .line 66
    new-instance v2, Lawn;

    .line 67
    .line 68
    const/4 v3, 0x4

    .line 69
    invoke-direct {v2, v0, v3}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 70
    .line 71
    .line 72
    invoke-static {v2}, Laus;->i(Ljava/lang/Runnable;)V

    .line 73
    .line 74
    .line 75
    iput-object v1, p0, Laxs;->b:Lawt;

    .line 76
    .line 77
    :cond_5
    iget-object v0, p0, Laxs;->u:Laxc;

    .line 78
    .line 79
    if-eqz v0, :cond_6

    .line 80
    .line 81
    iget-object v2, v0, Laxc;->a:Lawr;

    .line 82
    .line 83
    invoke-interface {v2}, Lawr;->d()V

    .line 84
    .line 85
    .line 86
    new-instance v2, Lawn;

    .line 87
    .line 88
    const/16 v3, 0x8

    .line 89
    .line 90
    invoke-direct {v2, v0, v3}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    invoke-static {v2}, Laus;->i(Ljava/lang/Runnable;)V

    .line 94
    .line 95
    .line 96
    iput-object v1, p0, Laxs;->u:Laxc;

    .line 97
    .line 98
    :cond_6
    return-void
.end method


# virtual methods
.method public final M()V
    .locals 2

    .line 1
    iget-object p0, p0, Laxs;->a:Laxx;

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    iput-boolean v0, p0, Laxx;->e:Z

    .line 5
    .line 6
    iget-object p0, p0, Laxx;->a:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lans;

    .line 23
    .line 24
    invoke-virtual {v1}, Lans;->M()V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-eqz v0, :cond_1

    .line 37
    .line 38
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lans;

    .line 43
    .line 44
    invoke-virtual {v0}, Lans;->L()V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    return-void
.end method

.method public final Z(Laqz;)Lasz;
    .locals 1

    .line 1
    iget-object v0, p0, Laxs;->c:Lasn;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lasn;->g(Laqz;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Laxs;->c:Lasn;

    .line 7
    .line 8
    invoke-virtual {v0}, Lasn;->a()Lasu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-static {v0}, Laus;->y(Ljava/lang/Object;)Ljava/util/List;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    invoke-virtual {p0, v0}, Lans;->P(Ljava/util/List;)V

    .line 17
    .line 18
    .line 19
    iget-object p0, p0, Lans;->k:Lasz;

    .line 20
    .line 21
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p0, Lasz;

    .line 26
    .line 27
    new-instance v0, Laaqb;

    .line 28
    .line 29
    invoke-direct {v0, p0}, Laaqb;-><init>(Lasz;)V

    .line 30
    .line 31
    .line 32
    iput-object p1, v0, Laaqb;->c:Ljava/lang/Object;

    .line 33
    .line 34
    invoke-virtual {v0}, Laaqb;->b()Lasz;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    return-object p0
.end method

.method public final a(Ljava/util/Set;Ljava/util/List;)Ljava/util/Map;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-static {p2, v1, p1}, Lavj;->c(Ljava/util/List;Ljava/util/Collection;Ljava/util/Collection;)Ljava/util/Map;

    .line 11
    .line 12
    .line 13
    move-result-object p2

    .line 14
    invoke-interface {p2, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lakm;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    if-nez p0, :cond_2

    .line 22
    .line 23
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    check-cast p1, Lans;

    .line 38
    .line 39
    invoke-interface {p2, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    check-cast p1, Lakm;

    .line 44
    .line 45
    if-nez p1, :cond_0

    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    throw v1

    .line 49
    :cond_1
    return-object v0

    .line 50
    :cond_2
    throw v1
.end method

.method protected final aa(Laqd;Latj;)Latk;
    .locals 17

    .line 1
    invoke-interface/range {p2 .. p2}, Latj;->d()Larz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Latk;->w:Laqw;

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    invoke-virtual {v0, v1, v2}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v3

    .line 12
    check-cast v3, Lbmy;

    .line 13
    .line 14
    move-object/from16 v4, p0

    .line 15
    .line 16
    iget-object v4, v4, Laxs;->a:Laxx;

    .line 17
    .line 18
    iget-object v5, v4, Laxx;->m:Laxq;

    .line 19
    .line 20
    iput-object v3, v5, Laxq;->e:Lbmy;

    .line 21
    .line 22
    iget-object v3, v5, Laxq;->d:Laqd;

    .line 23
    .line 24
    const/16 v6, 0x22

    .line 25
    .line 26
    invoke-interface {v3, v6}, Laqd;->n(I)Ljava/util/List;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    iget-object v7, v5, Laxq;->c:Ljava/util/Set;

    .line 31
    .line 32
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 33
    .line 34
    .line 35
    move-result-object v8

    .line 36
    :goto_0
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 37
    .line 38
    .line 39
    move-result v9

    .line 40
    if-eqz v9, :cond_1

    .line 41
    .line 42
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v9

    .line 46
    check-cast v9, Latk;

    .line 47
    .line 48
    invoke-interface {v9}, Latk;->D()Z

    .line 49
    .line 50
    .line 51
    move-result v10

    .line 52
    if-nez v10, :cond_0

    .line 53
    .line 54
    instance-of v10, v9, Larq;

    .line 55
    .line 56
    if-eqz v10, :cond_0

    .line 57
    .line 58
    check-cast v9, Larq;

    .line 59
    .line 60
    invoke-interface {v9}, Larq;->R()Laxn;

    .line 61
    .line 62
    .line 63
    :cond_0
    goto :goto_0

    .line 64
    :cond_1
    sget-object v8, Larq;->P:Laqw;

    .line 65
    .line 66
    invoke-virtual {v0, v8, v2}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v8

    .line 70
    check-cast v8, Ljava/util/List;

    .line 71
    .line 72
    if-eqz v8, :cond_4

    .line 73
    .line 74
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 75
    .line 76
    .line 77
    move-result-object v3

    .line 78
    :goto_1
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 79
    .line 80
    .line 81
    move-result v8

    .line 82
    if-eqz v8, :cond_3

    .line 83
    .line 84
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object v8

    .line 88
    check-cast v8, Landroid/util/Pair;

    .line 89
    .line 90
    iget-object v9, v8, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v9, Ljava/lang/Integer;

    .line 93
    .line 94
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 95
    .line 96
    .line 97
    move-result-object v10

    .line 98
    invoke-virtual {v9, v10}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result v9

    .line 102
    if-eqz v9, :cond_2

    .line 103
    .line 104
    iget-object v3, v8, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 105
    .line 106
    check-cast v3, [Landroid/util/Size;

    .line 107
    .line 108
    invoke-static {v3}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    goto :goto_2

    .line 113
    :cond_2
    goto :goto_1

    .line 114
    :cond_3
    new-instance v3, Ljava/util/ArrayList;

    .line 115
    .line 116
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 117
    .line 118
    .line 119
    :cond_4
    :goto_2
    new-instance v6, Ljava/util/ArrayList;

    .line 120
    .line 121
    invoke-direct {v6}, Ljava/util/ArrayList;-><init>()V

    .line 122
    .line 123
    .line 124
    new-instance v8, Ljava/util/HashSet;

    .line 125
    .line 126
    invoke-direct {v8}, Ljava/util/HashSet;-><init>()V

    .line 127
    .line 128
    .line 129
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 130
    .line 131
    .line 132
    move-result-object v9

    .line 133
    :goto_3
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 134
    .line 135
    .line 136
    move-result v10

    .line 137
    if-eqz v10, :cond_5

    .line 138
    .line 139
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 140
    .line 141
    .line 142
    move-result-object v10

    .line 143
    check-cast v10, Latk;

    .line 144
    .line 145
    invoke-virtual {v5, v10}, Laxq;->e(Latk;)Ljava/util/List;

    .line 146
    .line 147
    .line 148
    move-result-object v10

    .line 149
    invoke-interface {v8, v10}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 150
    .line 151
    .line 152
    goto :goto_3

    .line 153
    :cond_5
    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 154
    .line 155
    .line 156
    move-result-object v8

    .line 157
    :goto_4
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 158
    .line 159
    .line 160
    move-result v9

    .line 161
    const/4 v10, 0x0

    .line 162
    if-eqz v9, :cond_7

    .line 163
    .line 164
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 165
    .line 166
    .line 167
    move-result-object v9

    .line 168
    check-cast v9, Landroid/util/Size;

    .line 169
    .line 170
    iget-object v11, v5, Laxq;->b:Landroid/util/Rational;

    .line 171
    .line 172
    invoke-static {v9, v11}, Latr;->a(Landroid/util/Size;Landroid/util/Rational;)Z

    .line 173
    .line 174
    .line 175
    move-result v9

    .line 176
    if-nez v9, :cond_6

    .line 177
    .line 178
    iget-object v8, v5, Laxq;->a:Landroid/util/Rational;

    .line 179
    .line 180
    invoke-virtual {v5, v8, v3, v10}, Laxq;->g(Landroid/util/Rational;Ljava/util/List;Z)Ljava/util/List;

    .line 181
    .line 182
    .line 183
    move-result-object v8

    .line 184
    invoke-interface {v6, v8}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 185
    .line 186
    .line 187
    goto :goto_5

    .line 188
    :cond_6
    goto :goto_4

    .line 189
    :cond_7
    :goto_5
    invoke-interface {v6}, Ljava/util/List;->size()I

    .line 190
    .line 191
    .line 192
    move-result v8

    .line 193
    invoke-interface {v7}, Ljava/util/Set;->isEmpty()Z

    .line 194
    .line 195
    .line 196
    move-result v9

    .line 197
    const/4 v11, 0x1

    .line 198
    if-nez v9, :cond_b

    .line 199
    .line 200
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 201
    .line 202
    .line 203
    move-result-object v7

    .line 204
    :goto_6
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 205
    .line 206
    .line 207
    move-result v9

    .line 208
    if-eqz v9, :cond_a

    .line 209
    .line 210
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 211
    .line 212
    .line 213
    move-result-object v9

    .line 214
    check-cast v9, Latk;

    .line 215
    .line 216
    invoke-virtual {v5, v9}, Laxq;->e(Latk;)Ljava/util/List;

    .line 217
    .line 218
    .line 219
    move-result-object v9

    .line 220
    invoke-interface {v9}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 221
    .line 222
    .line 223
    move-result-object v9

    .line 224
    move v12, v10

    .line 225
    move v13, v12

    .line 226
    :goto_7
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 227
    .line 228
    .line 229
    move-result v14

    .line 230
    if-eqz v14, :cond_9

    .line 231
    .line 232
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    move-result-object v14

    .line 236
    check-cast v14, Landroid/util/Size;

    .line 237
    .line 238
    iget-object v15, v5, Laxq;->b:Landroid/util/Rational;

    .line 239
    .line 240
    invoke-static {v14, v15}, Latr;->a(Landroid/util/Size;Landroid/util/Rational;)Z

    .line 241
    .line 242
    .line 243
    move-result v14

    .line 244
    or-int/2addr v12, v14

    .line 245
    if-eqz v13, :cond_8

    .line 246
    .line 247
    if-nez v14, :cond_b

    .line 248
    .line 249
    move v14, v10

    .line 250
    :cond_8
    xor-int/2addr v14, v11

    .line 251
    or-int/2addr v13, v14

    .line 252
    goto :goto_7

    .line 253
    :cond_9
    if-eqz v12, :cond_b

    .line 254
    .line 255
    goto :goto_6

    .line 256
    :cond_a
    move v8, v10

    .line 257
    :cond_b
    iget-object v7, v5, Laxq;->b:Landroid/util/Rational;

    .line 258
    .line 259
    invoke-virtual {v5, v7, v3, v10}, Laxq;->g(Landroid/util/Rational;Ljava/util/List;Z)Ljava/util/List;

    .line 260
    .line 261
    .line 262
    move-result-object v7

    .line 263
    invoke-interface {v6, v8, v7}, Ljava/util/List;->addAll(ILjava/util/Collection;)Z

    .line 264
    .line 265
    .line 266
    invoke-virtual {v5, v3, v10}, Laxq;->f(Ljava/util/List;Z)Ljava/util/List;

    .line 267
    .line 268
    .line 269
    move-result-object v7

    .line 270
    invoke-interface {v6, v7}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 271
    .line 272
    .line 273
    invoke-interface {v6}, Ljava/util/List;->isEmpty()Z

    .line 274
    .line 275
    .line 276
    move-result v7

    .line 277
    const-string v8, "ResolutionsMerger"

    .line 278
    .line 279
    if-eqz v7, :cond_c

    .line 280
    .line 281
    const-string v7, "Failed to find a parent resolution that does not result in double-cropping, this might due to camera not supporting 4:3 and 16:9resolutions or a strict ResolutionSelector settings. Starting resolution selection process with resolutions that might have a smaller FOV."

    .line 282
    .line 283
    invoke-static {v8, v7}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 284
    .line 285
    .line 286
    invoke-virtual {v5, v3, v11}, Laxq;->f(Ljava/util/List;Z)Ljava/util/List;

    .line 287
    .line 288
    .line 289
    move-result-object v3

    .line 290
    invoke-interface {v6, v3}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 291
    .line 292
    .line 293
    :cond_c
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 294
    .line 295
    .line 296
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 297
    .line 298
    .line 299
    const/4 v3, 0x3

    .line 300
    invoke-static {v8, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 301
    .line 302
    .line 303
    sget-object v5, Larq;->R:Laqw;

    .line 304
    .line 305
    invoke-virtual {v0, v5, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 306
    .line 307
    .line 308
    invoke-virtual {v0, v1}, Larz;->e(Laqw;)V

    .line 309
    .line 310
    .line 311
    iget-object v1, v4, Laxx;->i:Ljava/util/Set;

    .line 312
    .line 313
    sget-object v5, Latk;->s:Laqw;

    .line 314
    .line 315
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 316
    .line 317
    .line 318
    move-result-object v6

    .line 319
    move v7, v10

    .line 320
    :goto_8
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 321
    .line 322
    .line 323
    move-result v8

    .line 324
    if-eqz v8, :cond_d

    .line 325
    .line 326
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 327
    .line 328
    .line 329
    move-result-object v8

    .line 330
    check-cast v8, Latk;

    .line 331
    .line 332
    invoke-interface {v8}, Latk;->C()I

    .line 333
    .line 334
    .line 335
    move-result v8

    .line 336
    invoke-static {v7, v8}, Ljava/lang/Math;->max(II)I

    .line 337
    .line 338
    .line 339
    move-result v7

    .line 340
    goto :goto_8

    .line 341
    :cond_d
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 342
    .line 343
    .line 344
    move-result-object v6

    .line 345
    invoke-virtual {v0, v5, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 346
    .line 347
    .line 348
    new-instance v5, Ljava/util/ArrayList;

    .line 349
    .line 350
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 351
    .line 352
    .line 353
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 354
    .line 355
    .line 356
    move-result-object v6

    .line 357
    :goto_9
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 358
    .line 359
    .line 360
    move-result v7

    .line 361
    if-eqz v7, :cond_e

    .line 362
    .line 363
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object v7

    .line 367
    check-cast v7, Latk;

    .line 368
    .line 369
    invoke-interface {v7}, Latk;->g()Lalf;

    .line 370
    .line 371
    .line 372
    move-result-object v7

    .line 373
    invoke-interface {v5, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 374
    .line 375
    .line 376
    goto :goto_9

    .line 377
    :cond_e
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 378
    .line 379
    .line 380
    move-result v6

    .line 381
    if-nez v6, :cond_16

    .line 382
    .line 383
    invoke-interface {v5, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 384
    .line 385
    .line 386
    move-result-object v6

    .line 387
    check-cast v6, Lalf;

    .line 388
    .line 389
    iget v7, v6, Lalf;->i:I

    .line 390
    .line 391
    invoke-static {v7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 392
    .line 393
    .line 394
    move-result-object v7

    .line 395
    iget v6, v6, Lalf;->j:I

    .line 396
    .line 397
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 398
    .line 399
    .line 400
    move-result-object v6

    .line 401
    move v8, v11

    .line 402
    :goto_a
    invoke-interface {v5}, Ljava/util/List;->size()I

    .line 403
    .line 404
    .line 405
    move-result v9

    .line 406
    if-ge v8, v9, :cond_15

    .line 407
    .line 408
    invoke-interface {v5, v8}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 409
    .line 410
    .line 411
    move-result-object v9

    .line 412
    check-cast v9, Lalf;

    .line 413
    .line 414
    iget v12, v9, Lalf;->i:I

    .line 415
    .line 416
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 417
    .line 418
    .line 419
    move-result-object v12

    .line 420
    invoke-static {v10}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 421
    .line 422
    .line 423
    move-result-object v13

    .line 424
    invoke-virtual {v7, v13}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 425
    .line 426
    .line 427
    move-result v14

    .line 428
    if-nez v14, :cond_f

    .line 429
    .line 430
    invoke-virtual {v12, v13}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 431
    .line 432
    .line 433
    move-result v14

    .line 434
    if-nez v14, :cond_12

    .line 435
    .line 436
    const/4 v14, 0x2

    .line 437
    invoke-static {v14}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 438
    .line 439
    .line 440
    move-result-object v14

    .line 441
    invoke-virtual {v7, v14}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 442
    .line 443
    .line 444
    move-result v15

    .line 445
    const/16 v16, 0x3e9

    .line 446
    .line 447
    if-eqz v15, :cond_10

    .line 448
    .line 449
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 450
    .line 451
    .line 452
    move-result-object v15

    .line 453
    invoke-virtual {v12, v15}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 454
    .line 455
    .line 456
    move-result v15

    .line 457
    if-nez v15, :cond_10

    .line 458
    .line 459
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 460
    .line 461
    .line 462
    move-result-object v15

    .line 463
    invoke-virtual {v12, v15}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 464
    .line 465
    .line 466
    move-result v15

    .line 467
    if-nez v15, :cond_10

    .line 468
    .line 469
    :cond_f
    move-object v7, v12

    .line 470
    goto :goto_b

    .line 471
    :cond_10
    invoke-virtual {v12, v14}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 472
    .line 473
    .line 474
    move-result v14

    .line 475
    if-eqz v14, :cond_11

    .line 476
    .line 477
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 478
    .line 479
    .line 480
    move-result-object v14

    .line 481
    invoke-virtual {v7, v14}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 482
    .line 483
    .line 484
    move-result v14

    .line 485
    if-nez v14, :cond_11

    .line 486
    .line 487
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 488
    .line 489
    .line 490
    move-result-object v14

    .line 491
    invoke-virtual {v7, v14}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 492
    .line 493
    .line 494
    move-result v14

    .line 495
    if-eqz v14, :cond_12

    .line 496
    .line 497
    :cond_11
    invoke-virtual {v7, v12}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 498
    .line 499
    .line 500
    move-result v12

    .line 501
    if-nez v12, :cond_12

    .line 502
    .line 503
    move-object v7, v2

    .line 504
    :cond_12
    :goto_b
    iget v9, v9, Lalf;->j:I

    .line 505
    .line 506
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 507
    .line 508
    .line 509
    move-result-object v9

    .line 510
    invoke-virtual {v6, v13}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 511
    .line 512
    .line 513
    move-result v12

    .line 514
    if-eqz v12, :cond_13

    .line 515
    .line 516
    move-object v6, v9

    .line 517
    goto :goto_c

    .line 518
    :cond_13
    invoke-virtual {v9, v13}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 519
    .line 520
    .line 521
    move-result v12

    .line 522
    if-nez v12, :cond_14

    .line 523
    .line 524
    invoke-virtual {v6, v9}, Ljava/lang/Integer;->equals(Ljava/lang/Object;)Z

    .line 525
    .line 526
    .line 527
    move-result v9

    .line 528
    if-nez v9, :cond_14

    .line 529
    .line 530
    move-object v6, v2

    .line 531
    :cond_14
    :goto_c
    if-eqz v7, :cond_16

    .line 532
    .line 533
    if-eqz v6, :cond_16

    .line 534
    .line 535
    add-int/lit8 v8, v8, 0x1

    .line 536
    .line 537
    goto/16 :goto_a

    .line 538
    .line 539
    :cond_15
    new-instance v2, Lalf;

    .line 540
    .line 541
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 542
    .line 543
    .line 544
    move-result v5

    .line 545
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 546
    .line 547
    .line 548
    move-result v6

    .line 549
    invoke-direct {v2, v5, v6}, Lalf;-><init>(II)V

    .line 550
    .line 551
    .line 552
    :cond_16
    if-eqz v2, :cond_1e

    .line 553
    .line 554
    sget-object v5, Laro;->n:Laqw;

    .line 555
    .line 556
    invoke-virtual {v0, v5, v2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 557
    .line 558
    .line 559
    sget-object v2, Latk;->u:Laqw;

    .line 560
    .line 561
    sget-object v5, Lasz;->a:Landroid/util/Range;

    .line 562
    .line 563
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 564
    .line 565
    .line 566
    move-result-object v1

    .line 567
    move-object v6, v5

    .line 568
    :goto_d
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 569
    .line 570
    .line 571
    move-result v7

    .line 572
    if-eqz v7, :cond_18

    .line 573
    .line 574
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 575
    .line 576
    .line 577
    move-result-object v7

    .line 578
    check-cast v7, Latk;

    .line 579
    .line 580
    invoke-interface {v7, v6}, Latk;->f(Landroid/util/Range;)Landroid/util/Range;

    .line 581
    .line 582
    .line 583
    move-result-object v7

    .line 584
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 585
    .line 586
    .line 587
    move-result-object v7

    .line 588
    check-cast v7, Landroid/util/Range;

    .line 589
    .line 590
    invoke-virtual {v5, v6}, Landroid/util/Range;->equals(Ljava/lang/Object;)Z

    .line 591
    .line 592
    .line 593
    move-result v8

    .line 594
    if-eqz v8, :cond_17

    .line 595
    .line 596
    move-object v6, v7

    .line 597
    goto :goto_e

    .line 598
    :cond_17
    :try_start_0
    invoke-virtual {v6, v7}, Landroid/util/Range;->intersect(Landroid/util/Range;)Landroid/util/Range;

    .line 599
    .line 600
    .line 601
    move-result-object v6
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 602
    :goto_e
    goto :goto_d

    .line 603
    :catch_0
    invoke-static {v6}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 604
    .line 605
    .line 606
    invoke-static {v7}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 607
    .line 608
    .line 609
    const-string v1, "VirtualCameraAdapter"

    .line 610
    .line 611
    invoke-static {v1, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 612
    .line 613
    .line 614
    invoke-virtual {v6, v7}, Landroid/util/Range;->extend(Landroid/util/Range;)Landroid/util/Range;

    .line 615
    .line 616
    .line 617
    move-result-object v6

    .line 618
    :cond_18
    invoke-virtual {v0, v2, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 619
    .line 620
    .line 621
    iget-object v1, v4, Laxx;->a:Ljava/util/Set;

    .line 622
    .line 623
    new-instance v2, Ljava/util/ArrayList;

    .line 624
    .line 625
    invoke-interface {v1}, Ljava/util/Set;->size()I

    .line 626
    .line 627
    .line 628
    move-result v3

    .line 629
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(I)V

    .line 630
    .line 631
    .line 632
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 633
    .line 634
    .line 635
    move-result-object v1

    .line 636
    :goto_f
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 637
    .line 638
    .line 639
    move-result v3

    .line 640
    if-eqz v3, :cond_1c

    .line 641
    .line 642
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 643
    .line 644
    .line 645
    move-result-object v3

    .line 646
    check-cast v3, Lans;

    .line 647
    .line 648
    iget-object v5, v4, Laxx;->j:Ljava/util/Map;

    .line 649
    .line 650
    invoke-interface {v5, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 651
    .line 652
    .line 653
    move-result-object v3

    .line 654
    check-cast v3, Latk;

    .line 655
    .line 656
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 657
    .line 658
    .line 659
    move-result-object v3

    .line 660
    check-cast v3, Latk;

    .line 661
    .line 662
    invoke-interface {v2, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 663
    .line 664
    .line 665
    invoke-interface {v3}, Latk;->e()I

    .line 666
    .line 667
    .line 668
    move-result v5

    .line 669
    if-eqz v5, :cond_19

    .line 670
    .line 671
    sget-object v5, Latk;->C:Laqw;

    .line 672
    .line 673
    invoke-interface {v3}, Latk;->e()I

    .line 674
    .line 675
    .line 676
    move-result v6

    .line 677
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 678
    .line 679
    .line 680
    move-result-object v6

    .line 681
    invoke-virtual {v0, v5, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 682
    .line 683
    .line 684
    :cond_19
    invoke-interface {v3}, Latk;->c()I

    .line 685
    .line 686
    .line 687
    move-result v5

    .line 688
    if-eqz v5, :cond_1a

    .line 689
    .line 690
    sget-object v5, Latk;->B:Laqw;

    .line 691
    .line 692
    invoke-interface {v3}, Latk;->c()I

    .line 693
    .line 694
    .line 695
    move-result v6

    .line 696
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 697
    .line 698
    .line 699
    move-result-object v6

    .line 700
    invoke-virtual {v0, v5, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 701
    .line 702
    .line 703
    :cond_1a
    if-nez v10, :cond_1b

    .line 704
    .line 705
    invoke-interface {v3}, Latk;->E()Z

    .line 706
    .line 707
    .line 708
    move-result v3

    .line 709
    if-eqz v3, :cond_1b

    .line 710
    .line 711
    move v10, v11

    .line 712
    :cond_1b
    goto :goto_f

    .line 713
    :cond_1c
    if-eqz v10, :cond_1d

    .line 714
    .line 715
    sget-object v1, Latk;->y:Laqw;

    .line 716
    .line 717
    sget-object v3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 718
    .line 719
    invoke-virtual {v0, v1, v3}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 720
    .line 721
    .line 722
    :cond_1d
    sget-object v1, Laxu;->b:Laqw;

    .line 723
    .line 724
    invoke-virtual {v0, v1, v2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 725
    .line 726
    .line 727
    invoke-interface/range {p2 .. p2}, Latj;->b()Latk;

    .line 728
    .line 729
    .line 730
    move-result-object v0

    .line 731
    return-object v0

    .line 732
    :cond_1e
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 733
    .line 734
    const-string v1, "Failed to merge child dynamic ranges, can not find a dynamic range that satisfies all children."

    .line 735
    .line 736
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 737
    .line 738
    .line 739
    throw v0
.end method

.method public final ab()Ljava/util/Set;
    .locals 1

    .line 1
    new-instance p0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x1

    .line 7
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    invoke-interface {p0, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    const/4 v0, 0x3

    .line 15
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-interface {p0, v0}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 20
    .line 21
    .line 22
    return-object p0
.end method

.method public final ac()V
    .locals 5

    .line 1
    iget-object p0, p0, Laxs;->a:Laxx;

    .line 2
    .line 3
    iget-object v0, p0, Laxx;->a:Ljava/util/Set;

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    check-cast v1, Lans;

    .line 20
    .line 21
    iget-object v2, p0, Laxx;->c:Ljava/util/Map;

    .line 22
    .line 23
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    check-cast v2, Laxv;

    .line 28
    .line 29
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    check-cast v2, Laqf;

    .line 34
    .line 35
    const/4 v3, 0x1

    .line 36
    iget-object v4, p0, Laxx;->f:Lato;

    .line 37
    .line 38
    invoke-virtual {v1, v3, v4}, Lans;->d(ZLato;)Latk;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    const/4 v4, 0x0

    .line 43
    invoke-virtual {v1, v2, v4, v4, v3}, Lans;->I(Laqf;Laqf;Latk;Latk;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_0
    return-void
.end method

.method protected final b(Lasz;Lasz;)Lasz;
    .locals 6

    .line 1
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    const-string v0, "StreamSharing"

    .line 8
    .line 9
    const/4 v1, 0x3

    .line 10
    invoke-static {v0, v1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lans;->F()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    invoke-virtual {p0}, Lans;->H()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    iget-object v3, p0, Lans;->j:Latk;

    .line 22
    .line 23
    move-object v0, p0

    .line 24
    move-object v4, p1

    .line 25
    move-object v5, p2

    .line 26
    invoke-virtual/range {v0 .. v5}, Laxs;->m(Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v0}, Lans;->J()V

    .line 30
    .line 31
    .line 32
    return-object v4
.end method

.method public final c(Laqz;)Latj;
    .locals 0

    .line 1
    new-instance p0, Laxt;

    .line 2
    .line 3
    invoke-static {p1}, Larz;->b(Laqz;)Larz;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-direct {p0, p1}, Laxt;-><init>(Larz;)V

    .line 8
    .line 9
    .line 10
    return-object p0
.end method

.method public final d(ZLato;)Latk;
    .locals 3

    .line 1
    iget-object v0, p0, Laxs;->e:Laxu;

    .line 2
    .line 3
    invoke-static {v0}, Lauh;->o(Latk;)Latm;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v2, 0x1

    .line 8
    invoke-interface {p2, v1, v2}, Lato;->a(Latm;I)Laqz;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    iget-object p1, v0, Laxu;->c:Lasc;

    .line 15
    .line 16
    invoke-static {p2, p1}, Lauh;->N(Laqz;Laqz;)Laqz;

    .line 17
    .line 18
    .line 19
    move-result-object p2

    .line 20
    :cond_0
    if-nez p2, :cond_1

    .line 21
    .line 22
    const/4 p0, 0x0

    .line 23
    goto :goto_0

    .line 24
    :cond_1
    invoke-virtual {p0, p2}, Laxs;->c(Laqz;)Latj;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Laxt;

    .line 29
    .line 30
    invoke-virtual {p0}, Laxt;->a()Laxu;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    :goto_0
    return-object p0
.end method

.method public final e()V
    .locals 4

    .line 1
    invoke-direct {p0}, Laxs;->u()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laxs;->a:Laxx;

    .line 5
    .line 6
    iget-object v0, p0, Laxx;->a:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    if-eqz v1, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    check-cast v1, Lans;

    .line 23
    .line 24
    iget-object v2, p0, Laxx;->d:Ljava/util/Map;

    .line 25
    .line 26
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 27
    .line 28
    invoke-interface {v2, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    iget-object v2, p0, Laxx;->c:Ljava/util/Map;

    .line 32
    .line 33
    invoke-interface {v2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Laxv;

    .line 38
    .line 39
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    check-cast v2, Laqf;

    .line 44
    .line 45
    invoke-virtual {v1, v2}, Lans;->O(Laqf;)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_0
    return-void
.end method

.method public final h()Ljava/util/Set;
    .locals 0

    .line 1
    iget-object p0, p0, Laxs;->a:Laxx;

    .line 2
    .line 3
    iget-object p0, p0, Laxx;->a:Ljava/util/Set;

    .line 4
    .line 5
    return-object p0
.end method

.method public final m(Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V
    .locals 29

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v3, p5

    .line 4
    .line 5
    invoke-static {}, Laus;->h()V

    .line 6
    .line 7
    .line 8
    invoke-static {}, Laus;->h()V

    .line 9
    .line 10
    .line 11
    invoke-direct {v1}, Laxs;->u()V

    .line 12
    .line 13
    .line 14
    invoke-static {}, Laus;->h()V

    .line 15
    .line 16
    .line 17
    iget-object v7, v1, Laxs;->a:Laxx;

    .line 18
    .line 19
    iget-object v0, v7, Laxx;->k:Ljava/util/Map;

    .line 20
    .line 21
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 22
    .line 23
    .line 24
    iget-object v10, v7, Laxx;->a:Ljava/util/Set;

    .line 25
    .line 26
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v4

    .line 34
    if-eqz v4, :cond_0

    .line 35
    .line 36
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    check-cast v4, Lans;

    .line 41
    .line 42
    iget-object v5, v4, Lans;->j:Latk;

    .line 43
    .line 44
    invoke-interface {v0, v4, v5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :cond_0
    const-string v11, "] "

    .line 49
    .line 50
    const-string v12, "["

    .line 51
    .line 52
    const-string v13, "SurfaceProcessorNode"

    .line 53
    .line 54
    const/4 v14, 0x3

    .line 55
    if-nez v3, :cond_9

    .line 56
    .line 57
    const/4 v6, 0x0

    .line 58
    move-object/from16 v2, p1

    .line 59
    .line 60
    move-object/from16 v3, p2

    .line 61
    .line 62
    move-object/from16 v4, p3

    .line 63
    .line 64
    move-object/from16 v5, p4

    .line 65
    .line 66
    invoke-direct/range {v1 .. v6}, Laxs;->s(Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)Lawp;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    move-object v8, v1

    .line 71
    move-object v1, v5

    .line 72
    invoke-virtual {v8}, Lans;->C()Laqf;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v3

    .line 80
    check-cast v3, Laqf;

    .line 81
    .line 82
    iget-object v1, v1, Lasz;->d:Lalf;

    .line 83
    .line 84
    new-instance v9, Lawt;

    .line 85
    .line 86
    sget-object v4, Lawe;->a:Loo;

    .line 87
    .line 88
    invoke-interface {v4, v1}, Loo;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v1

    .line 92
    invoke-direct {v9, v3, v1}, Lawt;-><init>(Laqf;Lawr;)V

    .line 93
    .line 94
    .line 95
    iput-object v9, v8, Laxs;->b:Lawt;

    .line 96
    .line 97
    iget-object v1, v8, Lans;->m:Landroid/graphics/Rect;

    .line 98
    .line 99
    invoke-virtual {v8}, Lans;->z()I

    .line 100
    .line 101
    .line 102
    move-result v6

    .line 103
    new-instance v3, Ljava/util/HashMap;

    .line 104
    .line 105
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    .line 106
    .line 107
    .line 108
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 109
    .line 110
    .line 111
    move-result-object v10

    .line 112
    :goto_1
    if-eqz v1, :cond_1

    .line 113
    .line 114
    const/4 v4, 0x1

    .line 115
    goto :goto_2

    .line 116
    :cond_1
    const/4 v4, 0x0

    .line 117
    :goto_2
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 118
    .line 119
    .line 120
    move-result v5

    .line 121
    if-eqz v5, :cond_2

    .line 122
    .line 123
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v5

    .line 127
    check-cast v5, Lans;

    .line 128
    .line 129
    move-object/from16 v16, v3

    .line 130
    .line 131
    iget-object v3, v7, Laxx;->m:Laxq;

    .line 132
    .line 133
    move/from16 v17, v4

    .line 134
    .line 135
    iget-object v4, v7, Laxx;->g:Laqf;

    .line 136
    .line 137
    move-object v15, v5

    .line 138
    move-object v5, v2

    .line 139
    move-object v2, v15

    .line 140
    move-object/from16 v15, v16

    .line 141
    .line 142
    move-object/from16 v16, v1

    .line 143
    .line 144
    move-object v1, v7

    .line 145
    move/from16 v7, v17

    .line 146
    .line 147
    invoke-virtual/range {v1 .. v7}, Laxx;->o(Lans;Laxq;Laqf;Lawp;IZ)Laxi;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    move-object/from16 v28, v2

    .line 152
    .line 153
    move-object v2, v1

    .line 154
    move-object/from16 v1, v28

    .line 155
    .line 156
    invoke-virtual {v2, v1}, Laxx;->h(Lans;)V

    .line 157
    .line 158
    .line 159
    invoke-interface {v15, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-object v7, v2

    .line 163
    move-object v2, v5

    .line 164
    move-object v3, v15

    .line 165
    move-object/from16 v1, v16

    .line 166
    .line 167
    goto :goto_1

    .line 168
    :cond_2
    move-object v5, v2

    .line 169
    move-object v15, v3

    .line 170
    move-object v2, v7

    .line 171
    move v7, v4

    .line 172
    new-instance v1, Ljava/util/ArrayList;

    .line 173
    .line 174
    invoke-interface {v15}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 175
    .line 176
    .line 177
    move-result-object v3

    .line 178
    invoke-direct {v1, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 179
    .line 180
    .line 181
    new-instance v3, Laws;

    .line 182
    .line 183
    invoke-direct {v3, v5, v1}, Laws;-><init>(Lawp;Ljava/util/List;)V

    .line 184
    .line 185
    .line 186
    invoke-static {}, Laus;->h()V

    .line 187
    .line 188
    .line 189
    new-instance v1, Ljava/lang/StringBuilder;

    .line 190
    .line 191
    invoke-direct {v1, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    iget-object v4, v9, Lawt;->c:Ljava/lang/String;

    .line 195
    .line 196
    invoke-virtual {v1, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 197
    .line 198
    .line 199
    invoke-virtual {v1, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    iget-object v1, v9, Lawt;->a:Lawr;

    .line 203
    .line 204
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    iget-object v4, v3, Laws;->a:Lawp;

    .line 208
    .line 209
    invoke-static {v4}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    invoke-static {v13, v14}, Lamq;->f(Ljava/lang/String;I)Z

    .line 213
    .line 214
    .line 215
    iget-object v3, v3, Laws;->b:Ljava/util/List;

    .line 216
    .line 217
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 218
    .line 219
    .line 220
    move-result-object v6

    .line 221
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 222
    .line 223
    .line 224
    move-result v10

    .line 225
    if-eqz v10, :cond_3

    .line 226
    .line 227
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object v10

    .line 231
    check-cast v10, Laxi;

    .line 232
    .line 233
    invoke-static {v10}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    invoke-static {v13, v14}, Lamq;->f(Ljava/lang/String;I)Z

    .line 237
    .line 238
    .line 239
    goto :goto_3

    .line 240
    :cond_3
    new-instance v6, Laxb;

    .line 241
    .line 242
    const/4 v10, 0x0

    .line 243
    invoke-direct {v6, v10}, Laxb;-><init>([B)V

    .line 244
    .line 245
    .line 246
    iput-object v6, v9, Lawt;->d:Laxb;

    .line 247
    .line 248
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 249
    .line 250
    .line 251
    move-result-object v3

    .line 252
    :goto_4
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 253
    .line 254
    .line 255
    move-result v6

    .line 256
    if-eqz v6, :cond_5

    .line 257
    .line 258
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 259
    .line 260
    .line 261
    move-result-object v6

    .line 262
    check-cast v6, Laxi;

    .line 263
    .line 264
    iget-object v11, v9, Lawt;->d:Laxb;

    .line 265
    .line 266
    iget-object v12, v6, Laxi;->c:Landroid/graphics/Rect;

    .line 267
    .line 268
    iget v14, v6, Laxi;->e:I

    .line 269
    .line 270
    iget-boolean v10, v6, Laxi;->f:Z

    .line 271
    .line 272
    iget-object v0, v4, Lawp;->b:Landroid/graphics/Matrix;

    .line 273
    .line 274
    move-object/from16 p2, v3

    .line 275
    .line 276
    new-instance v3, Landroid/graphics/Matrix;

    .line 277
    .line 278
    invoke-direct {v3, v0}, Landroid/graphics/Matrix;-><init>(Landroid/graphics/Matrix;)V

    .line 279
    .line 280
    .line 281
    new-instance v0, Landroid/graphics/RectF;

    .line 282
    .line 283
    invoke-direct {v0, v12}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 284
    .line 285
    .line 286
    move-object/from16 p3, v15

    .line 287
    .line 288
    iget-object v15, v6, Laxi;->d:Landroid/util/Size;

    .line 289
    .line 290
    invoke-static {v15}, Lauk;->n(Landroid/util/Size;)Landroid/graphics/RectF;

    .line 291
    .line 292
    .line 293
    move-result-object v8

    .line 294
    invoke-static {v0, v8, v14, v10}, Lauk;->c(Landroid/graphics/RectF;Landroid/graphics/RectF;IZ)Landroid/graphics/Matrix;

    .line 295
    .line 296
    .line 297
    move-result-object v0

    .line 298
    invoke-virtual {v3, v0}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 299
    .line 300
    .line 301
    invoke-static {v12, v14}, Lauk;->e(Landroid/graphics/Rect;I)Landroid/util/Size;

    .line 302
    .line 303
    .line 304
    move-result-object v0

    .line 305
    const/4 v8, 0x0

    .line 306
    invoke-static {v0, v8, v15}, Lauk;->l(Landroid/util/Size;ZLandroid/util/Size;)Z

    .line 307
    .line 308
    .line 309
    move-result v0

    .line 310
    invoke-static {v0}, Lbou;->g(Z)V

    .line 311
    .line 312
    .line 313
    invoke-static {v15}, Lauk;->m(Landroid/util/Size;)Landroid/graphics/Rect;

    .line 314
    .line 315
    .line 316
    move-result-object v24

    .line 317
    iget-object v0, v4, Lawp;->g:Lasz;

    .line 318
    .line 319
    new-instance v8, Laaqb;

    .line 320
    .line 321
    invoke-direct {v8, v0}, Laaqb;-><init>(Lasz;)V

    .line 322
    .line 323
    .line 324
    invoke-virtual {v8, v15}, Laaqb;->e(Landroid/util/Size;)V

    .line 325
    .line 326
    .line 327
    invoke-virtual {v8}, Laaqb;->b()Lasz;

    .line 328
    .line 329
    .line 330
    move-result-object v21

    .line 331
    iget v0, v6, Laxi;->a:I

    .line 332
    .line 333
    iget v8, v6, Laxi;->b:I

    .line 334
    .line 335
    new-instance v18, Lawp;

    .line 336
    .line 337
    iget v12, v4, Lawp;->i:I

    .line 338
    .line 339
    sub-int v25, v12, v14

    .line 340
    .line 341
    iget-boolean v12, v4, Lawp;->e:Z

    .line 342
    .line 343
    if-eq v12, v10, :cond_4

    .line 344
    .line 345
    const/16 v27, 0x1

    .line 346
    .line 347
    goto :goto_5

    .line 348
    :cond_4
    const/16 v27, 0x0

    .line 349
    .line 350
    :goto_5
    const/16 v23, 0x0

    .line 351
    .line 352
    const/16 v26, -0x1

    .line 353
    .line 354
    move/from16 v19, v0

    .line 355
    .line 356
    move-object/from16 v22, v3

    .line 357
    .line 358
    move/from16 v20, v8

    .line 359
    .line 360
    invoke-direct/range {v18 .. v27}, Lawp;-><init>(IILasz;Landroid/graphics/Matrix;ZLandroid/graphics/Rect;IIZ)V

    .line 361
    .line 362
    .line 363
    move-object/from16 v0, v18

    .line 364
    .line 365
    invoke-virtual {v11, v6, v0}, Laxb;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 366
    .line 367
    .line 368
    move-object/from16 v3, p2

    .line 369
    .line 370
    move-object/from16 v15, p3

    .line 371
    .line 372
    goto :goto_4

    .line 373
    :cond_5
    move-object/from16 p3, v15

    .line 374
    .line 375
    :try_start_0
    iget-object v0, v9, Lawt;->b:Laqf;

    .line 376
    .line 377
    const/4 v3, 0x1

    .line 378
    invoke-virtual {v4, v0, v3}, Lawp;->a(Laqf;Z)Lanq;

    .line 379
    .line 380
    .line 381
    move-result-object v0

    .line 382
    move-object v3, v1

    .line 383
    check-cast v3, Lawg;

    .line 384
    .line 385
    iget-object v3, v3, Lawg;->f:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 386
    .line 387
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 388
    .line 389
    .line 390
    move-result v3

    .line 391
    if-eqz v3, :cond_6

    .line 392
    .line 393
    invoke-virtual {v0}, Lanq;->e()Z

    .line 394
    .line 395
    .line 396
    goto :goto_6

    .line 397
    :cond_6
    new-instance v3, Laqg;

    .line 398
    .line 399
    const/16 v6, 0xb

    .line 400
    .line 401
    const/4 v8, 0x0

    .line 402
    invoke-direct {v3, v1, v0, v6, v8}, Laqg;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 403
    .line 404
    .line 405
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 406
    .line 407
    .line 408
    new-instance v6, Laos;

    .line 409
    .line 410
    const/16 v8, 0xe

    .line 411
    .line 412
    invoke-direct {v6, v0, v8}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 413
    .line 414
    .line 415
    check-cast v1, Lawg;

    .line 416
    .line 417
    invoke-virtual {v1, v3, v6}, Lawg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;)V
    :try_end_0
    .catch Lamy; {:try_start_0 .. :try_end_0} :catch_0

    .line 418
    .line 419
    .line 420
    goto :goto_6

    .line 421
    :catch_0
    move-exception v0

    .line 422
    const-string v1, "Failed to send SurfaceRequest to SurfaceProcessor."

    .line 423
    .line 424
    invoke-static {v13, v1, v0}, Lamq;->b(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 425
    .line 426
    .line 427
    :goto_6
    iget-object v0, v9, Lawt;->d:Laxb;

    .line 428
    .line 429
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 434
    .line 435
    .line 436
    move-result-object v0

    .line 437
    :goto_7
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 438
    .line 439
    .line 440
    move-result v1

    .line 441
    if-eqz v1, :cond_7

    .line 442
    .line 443
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 444
    .line 445
    .line 446
    move-result-object v1

    .line 447
    check-cast v1, Ljava/util/Map$Entry;

    .line 448
    .line 449
    invoke-virtual {v9, v4, v1}, Lawt;->a(Lawp;Ljava/util/Map$Entry;)V

    .line 450
    .line 451
    .line 452
    invoke-interface {v1}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 453
    .line 454
    .line 455
    move-result-object v3

    .line 456
    check-cast v3, Lawp;

    .line 457
    .line 458
    new-instance v16, Lpf;

    .line 459
    .line 460
    const/16 v20, 0x9

    .line 461
    .line 462
    const/16 v21, 0x0

    .line 463
    .line 464
    move-object/from16 v19, v1

    .line 465
    .line 466
    move-object/from16 v18, v4

    .line 467
    .line 468
    move-object/from16 v17, v9

    .line 469
    .line 470
    invoke-direct/range {v16 .. v21}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 471
    .line 472
    .line 473
    move-object/from16 v6, v16

    .line 474
    .line 475
    move-object/from16 v1, v17

    .line 476
    .line 477
    invoke-virtual {v3, v6}, Lawp;->c(Ljava/lang/Runnable;)V

    .line 478
    .line 479
    .line 480
    move-object v9, v1

    .line 481
    goto :goto_7

    .line 482
    :cond_7
    move-object v1, v9

    .line 483
    iget-object v0, v1, Lawt;->d:Laxb;

    .line 484
    .line 485
    new-instance v3, Lgw;

    .line 486
    .line 487
    const/4 v6, 0x7

    .line 488
    invoke-direct {v3, v0, v6}, Lgw;-><init>(Ljava/lang/Object;I)V

    .line 489
    .line 490
    .line 491
    iget-object v0, v4, Lawp;->l:Ljava/util/List;

    .line 492
    .line 493
    invoke-interface {v0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 494
    .line 495
    .line 496
    iget-object v0, v1, Lawt;->d:Laxb;

    .line 497
    .line 498
    new-instance v1, Ljava/util/HashMap;

    .line 499
    .line 500
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 501
    .line 502
    .line 503
    invoke-interface/range {p3 .. p3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 504
    .line 505
    .line 506
    move-result-object v3

    .line 507
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 508
    .line 509
    .line 510
    move-result-object v3

    .line 511
    :goto_8
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 512
    .line 513
    .line 514
    move-result v4

    .line 515
    if-eqz v4, :cond_8

    .line 516
    .line 517
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 518
    .line 519
    .line 520
    move-result-object v4

    .line 521
    check-cast v4, Ljava/util/Map$Entry;

    .line 522
    .line 523
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 524
    .line 525
    .line 526
    move-result-object v6

    .line 527
    check-cast v6, Lans;

    .line 528
    .line 529
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 530
    .line 531
    .line 532
    move-result-object v4

    .line 533
    invoke-virtual {v0, v4}, Laxb;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 534
    .line 535
    .line 536
    move-result-object v4

    .line 537
    check-cast v4, Lawp;

    .line 538
    .line 539
    invoke-interface {v1, v6, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 540
    .line 541
    .line 542
    goto :goto_8

    .line 543
    :cond_8
    invoke-virtual {v2, v5, v7}, Laxx;->c(Lawp;Z)Ljava/util/Map;

    .line 544
    .line 545
    .line 546
    move-result-object v0

    .line 547
    invoke-virtual {v2, v1, v0}, Laxx;->g(Ljava/util/Map;Ljava/util/Map;)V

    .line 548
    .line 549
    .line 550
    move-object/from16 v8, p0

    .line 551
    .line 552
    iget-object v0, v8, Laxs;->c:Lasn;

    .line 553
    .line 554
    invoke-virtual {v0}, Lasn;->a()Lasu;

    .line 555
    .line 556
    .line 557
    move-result-object v0

    .line 558
    invoke-static {v0}, Laus;->y(Ljava/lang/Object;)Ljava/util/List;

    .line 559
    .line 560
    .line 561
    move-result-object v0

    .line 562
    move-object v1, v8

    .line 563
    goto/16 :goto_10

    .line 564
    .line 565
    :cond_9
    move-object v8, v1

    .line 566
    move-object v2, v7

    .line 567
    move-object/from16 v1, p4

    .line 568
    .line 569
    invoke-direct/range {p0 .. p5}, Laxs;->s(Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)Lawp;

    .line 570
    .line 571
    .line 572
    move-result-object v15

    .line 573
    new-instance v0, Lawp;

    .line 574
    .line 575
    iget-object v4, v8, Lans;->n:Landroid/graphics/Matrix;

    .line 576
    .line 577
    invoke-virtual {v8}, Lans;->D()Laqf;

    .line 578
    .line 579
    .line 580
    move-result-object v5

    .line 581
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 582
    .line 583
    .line 584
    move-result-object v5

    .line 585
    check-cast v5, Laqf;

    .line 586
    .line 587
    invoke-interface {v5}, Laqf;->r()Z

    .line 588
    .line 589
    .line 590
    move-result v5

    .line 591
    iget-object v6, v3, Lasz;->b:Landroid/util/Size;

    .line 592
    .line 593
    invoke-direct {v8, v6}, Laxs;->r(Landroid/util/Size;)Landroid/graphics/Rect;

    .line 594
    .line 595
    .line 596
    move-result-object v6

    .line 597
    invoke-static {v6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 598
    .line 599
    .line 600
    move-result-object v6

    .line 601
    check-cast v6, Landroid/graphics/Rect;

    .line 602
    .line 603
    invoke-virtual {v8}, Lans;->D()Laqf;

    .line 604
    .line 605
    .line 606
    move-result-object v7

    .line 607
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 608
    .line 609
    .line 610
    move-result-object v7

    .line 611
    check-cast v7, Laqf;

    .line 612
    .line 613
    const/4 v9, 0x0

    .line 614
    invoke-virtual {v8, v7, v9}, Lans;->y(Laqf;Z)I

    .line 615
    .line 616
    .line 617
    move-result v7

    .line 618
    invoke-virtual {v8}, Lans;->D()Laqf;

    .line 619
    .line 620
    .line 621
    move-result-object v16

    .line 622
    invoke-static/range {v16 .. v16}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 623
    .line 624
    .line 625
    move-result-object v16

    .line 626
    move-object/from16 v9, v16

    .line 627
    .line 628
    check-cast v9, Laqf;

    .line 629
    .line 630
    invoke-virtual {v8, v9}, Lans;->S(Laqf;)Z

    .line 631
    .line 632
    .line 633
    move-result v9

    .line 634
    const/4 v1, 0x3

    .line 635
    move-object/from16 v16, v2

    .line 636
    .line 637
    const/16 v2, 0x22

    .line 638
    .line 639
    const/4 v8, -0x1

    .line 640
    move-object/from16 v14, p0

    .line 641
    .line 642
    move-object/from16 v18, v10

    .line 643
    .line 644
    move-object/from16 v10, v16

    .line 645
    .line 646
    invoke-direct/range {v0 .. v9}, Lawp;-><init>(IILasz;Landroid/graphics/Matrix;ZLandroid/graphics/Rect;IIZ)V

    .line 647
    .line 648
    .line 649
    iput-object v0, v14, Laxs;->w:Lawp;

    .line 650
    .line 651
    invoke-virtual {v14}, Lans;->D()Laqf;

    .line 652
    .line 653
    .line 654
    move-result-object v1

    .line 655
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 656
    .line 657
    .line 658
    move-result-object v1

    .line 659
    check-cast v1, Laqf;

    .line 660
    .line 661
    iput-object v0, v14, Laxs;->y:Lawp;

    .line 662
    .line 663
    iget-object v0, v14, Laxs;->w:Lawp;

    .line 664
    .line 665
    move-object/from16 v4, p3

    .line 666
    .line 667
    invoke-direct {v14, v0, v4, v3}, Laxs;->U(Lawp;Latk;Lasz;)Lasn;

    .line 668
    .line 669
    .line 670
    move-result-object v2

    .line 671
    iput-object v2, v14, Laxs;->d:Lasn;

    .line 672
    .line 673
    move-object/from16 v6, p4

    .line 674
    .line 675
    move-object v7, v3

    .line 676
    move-object v5, v4

    .line 677
    move-object v1, v14

    .line 678
    move-object/from16 v3, p1

    .line 679
    .line 680
    move-object/from16 v4, p2

    .line 681
    .line 682
    invoke-direct/range {v1 .. v7}, Laxs;->V(Lasn;Ljava/lang/String;Ljava/lang/String;Latk;Lasz;Lasz;)V

    .line 683
    .line 684
    .line 685
    move-object v8, v1

    .line 686
    move-object v1, v6

    .line 687
    iget-object v0, v8, Laxs;->y:Lawp;

    .line 688
    .line 689
    invoke-virtual {v8}, Lans;->C()Laqf;

    .line 690
    .line 691
    .line 692
    move-result-object v2

    .line 693
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 694
    .line 695
    .line 696
    move-result-object v2

    .line 697
    check-cast v2, Laqf;

    .line 698
    .line 699
    invoke-virtual {v8}, Lans;->D()Laqf;

    .line 700
    .line 701
    .line 702
    move-result-object v3

    .line 703
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 704
    .line 705
    .line 706
    move-result-object v3

    .line 707
    check-cast v3, Laqf;

    .line 708
    .line 709
    iget-object v4, v8, Laxs;->f:Lale;

    .line 710
    .line 711
    iget-object v5, v8, Laxs;->t:Lale;

    .line 712
    .line 713
    iget-object v1, v1, Lasz;->d:Lalf;

    .line 714
    .line 715
    new-instance v6, Laxc;

    .line 716
    .line 717
    sget-object v7, Lawy;->a:Lacxx;

    .line 718
    .line 719
    invoke-interface {v7, v1, v4, v5}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 720
    .line 721
    .line 722
    move-result-object v1

    .line 723
    invoke-direct {v6, v2, v3, v1}, Laxc;-><init>(Laqf;Laqf;Lawr;)V

    .line 724
    .line 725
    .line 726
    iput-object v6, v8, Laxs;->u:Laxc;

    .line 727
    .line 728
    iget-object v1, v8, Lans;->m:Landroid/graphics/Rect;

    .line 729
    .line 730
    if-eqz v1, :cond_a

    .line 731
    .line 732
    const/4 v7, 0x1

    .line 733
    goto :goto_9

    .line 734
    :cond_a
    const/4 v7, 0x0

    .line 735
    :goto_9
    invoke-virtual {v8}, Lans;->z()I

    .line 736
    .line 737
    .line 738
    move-result v6

    .line 739
    new-instance v9, Ljava/util/HashMap;

    .line 740
    .line 741
    invoke-direct {v9}, Ljava/util/HashMap;-><init>()V

    .line 742
    .line 743
    .line 744
    invoke-interface/range {v18 .. v18}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 745
    .line 746
    .line 747
    move-result-object v14

    .line 748
    :goto_a
    invoke-interface {v14}, Ljava/util/Iterator;->hasNext()Z

    .line 749
    .line 750
    .line 751
    move-result v1

    .line 752
    if-eqz v1, :cond_b

    .line 753
    .line 754
    invoke-interface {v14}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 755
    .line 756
    .line 757
    move-result-object v1

    .line 758
    move-object v2, v1

    .line 759
    check-cast v2, Lans;

    .line 760
    .line 761
    iget-object v3, v10, Laxx;->m:Laxq;

    .line 762
    .line 763
    iget-object v4, v10, Laxx;->g:Laqf;

    .line 764
    .line 765
    move-object v1, v10

    .line 766
    move-object v5, v15

    .line 767
    invoke-virtual/range {v1 .. v7}, Laxx;->o(Lans;Laxq;Laqf;Lawp;IZ)Laxi;

    .line 768
    .line 769
    .line 770
    move-result-object v10

    .line 771
    iget-object v3, v1, Laxx;->n:Laxq;

    .line 772
    .line 773
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 774
    .line 775
    .line 776
    move-result-object v3

    .line 777
    check-cast v3, Laxq;

    .line 778
    .line 779
    iget-object v4, v1, Laxx;->h:Laqf;

    .line 780
    .line 781
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 782
    .line 783
    .line 784
    move-result-object v4

    .line 785
    check-cast v4, Laqf;

    .line 786
    .line 787
    move-object v5, v0

    .line 788
    invoke-virtual/range {v1 .. v7}, Laxx;->o(Lans;Laxq;Laqf;Lawp;IZ)Laxi;

    .line 789
    .line 790
    .line 791
    move-result-object v0

    .line 792
    invoke-virtual {v1, v2}, Laxx;->h(Lans;)V

    .line 793
    .line 794
    .line 795
    new-instance v3, Lawv;

    .line 796
    .line 797
    invoke-direct {v3, v10, v0}, Lawv;-><init>(Laxi;Laxi;)V

    .line 798
    .line 799
    .line 800
    invoke-interface {v9, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 801
    .line 802
    .line 803
    move-object v10, v1

    .line 804
    move-object v0, v5

    .line 805
    goto :goto_a

    .line 806
    :cond_b
    move-object v5, v0

    .line 807
    move-object v1, v10

    .line 808
    iget-object v0, v8, Laxs;->u:Laxc;

    .line 809
    .line 810
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 811
    .line 812
    .line 813
    move-result-object v0

    .line 814
    check-cast v0, Laxc;

    .line 815
    .line 816
    new-instance v2, Ljava/util/ArrayList;

    .line 817
    .line 818
    invoke-interface {v9}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 819
    .line 820
    .line 821
    move-result-object v3

    .line 822
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 823
    .line 824
    .line 825
    new-instance v3, Laxa;

    .line 826
    .line 827
    invoke-direct {v3, v15, v5, v2}, Laxa;-><init>(Lawp;Lawp;Ljava/util/List;)V

    .line 828
    .line 829
    .line 830
    invoke-static {}, Laus;->h()V

    .line 831
    .line 832
    .line 833
    new-instance v2, Ljava/lang/StringBuilder;

    .line 834
    .line 835
    invoke-direct {v2, v12}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 836
    .line 837
    .line 838
    iget-object v4, v0, Laxc;->f:Ljava/lang/String;

    .line 839
    .line 840
    invoke-virtual {v2, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 841
    .line 842
    .line 843
    invoke-virtual {v2, v11}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 844
    .line 845
    .line 846
    iget-object v2, v0, Laxc;->a:Lawr;

    .line 847
    .line 848
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 849
    .line 850
    .line 851
    iget-object v2, v3, Laxa;->a:Lawp;

    .line 852
    .line 853
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 854
    .line 855
    .line 856
    iget-object v2, v3, Laxa;->b:Lawp;

    .line 857
    .line 858
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 859
    .line 860
    .line 861
    const-string v2, "DualSurfaceProcessorNode"

    .line 862
    .line 863
    const/4 v4, 0x3

    .line 864
    invoke-static {v2, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 865
    .line 866
    .line 867
    iget-object v2, v3, Laxa;->c:Ljava/util/List;

    .line 868
    .line 869
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 870
    .line 871
    .line 872
    move-result-object v2

    .line 873
    :goto_b
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 874
    .line 875
    .line 876
    move-result v5

    .line 877
    if-eqz v5, :cond_c

    .line 878
    .line 879
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 880
    .line 881
    .line 882
    move-result-object v5

    .line 883
    check-cast v5, Lawv;

    .line 884
    .line 885
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 886
    .line 887
    .line 888
    invoke-static {v13, v4}, Lamq;->f(Ljava/lang/String;I)Z

    .line 889
    .line 890
    .line 891
    goto :goto_b

    .line 892
    :cond_c
    iput-object v3, v0, Laxc;->e:Laxa;

    .line 893
    .line 894
    new-instance v2, Laxb;

    .line 895
    .line 896
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 897
    .line 898
    .line 899
    iput-object v2, v0, Laxc;->d:Laxb;

    .line 900
    .line 901
    iget-object v2, v0, Laxc;->e:Laxa;

    .line 902
    .line 903
    iget-object v3, v2, Laxa;->a:Lawp;

    .line 904
    .line 905
    iget-object v4, v2, Laxa;->b:Lawp;

    .line 906
    .line 907
    iget-object v2, v2, Laxa;->c:Ljava/util/List;

    .line 908
    .line 909
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 910
    .line 911
    .line 912
    move-result-object v2

    .line 913
    :goto_c
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 914
    .line 915
    .line 916
    move-result v5

    .line 917
    if-eqz v5, :cond_e

    .line 918
    .line 919
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 920
    .line 921
    .line 922
    move-result-object v5

    .line 923
    check-cast v5, Lawv;

    .line 924
    .line 925
    iget-object v6, v0, Laxc;->d:Laxb;

    .line 926
    .line 927
    iget-object v10, v5, Lawv;->a:Laxi;

    .line 928
    .line 929
    iget-object v11, v10, Laxi;->c:Landroid/graphics/Rect;

    .line 930
    .line 931
    iget v12, v10, Laxi;->e:I

    .line 932
    .line 933
    iget-boolean v13, v10, Laxi;->f:Z

    .line 934
    .line 935
    iget-object v14, v3, Lawp;->b:Landroid/graphics/Matrix;

    .line 936
    .line 937
    move-object/from16 p1, v2

    .line 938
    .line 939
    new-instance v2, Landroid/graphics/Matrix;

    .line 940
    .line 941
    invoke-direct {v2, v14}, Landroid/graphics/Matrix;-><init>(Landroid/graphics/Matrix;)V

    .line 942
    .line 943
    .line 944
    new-instance v14, Landroid/graphics/RectF;

    .line 945
    .line 946
    invoke-direct {v14, v11}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 947
    .line 948
    .line 949
    move-object/from16 p2, v9

    .line 950
    .line 951
    iget-object v9, v10, Laxi;->d:Landroid/util/Size;

    .line 952
    .line 953
    invoke-static {v9}, Lauk;->n(Landroid/util/Size;)Landroid/graphics/RectF;

    .line 954
    .line 955
    .line 956
    move-result-object v8

    .line 957
    invoke-static {v14, v8, v12, v13}, Lauk;->c(Landroid/graphics/RectF;Landroid/graphics/RectF;IZ)Landroid/graphics/Matrix;

    .line 958
    .line 959
    .line 960
    move-result-object v8

    .line 961
    invoke-virtual {v2, v8}, Landroid/graphics/Matrix;->postConcat(Landroid/graphics/Matrix;)Z

    .line 962
    .line 963
    .line 964
    invoke-static {v11, v12}, Lauk;->e(Landroid/graphics/Rect;I)Landroid/util/Size;

    .line 965
    .line 966
    .line 967
    move-result-object v8

    .line 968
    const/4 v11, 0x0

    .line 969
    invoke-static {v8, v11, v9}, Lauk;->l(Landroid/util/Size;ZLandroid/util/Size;)Z

    .line 970
    .line 971
    .line 972
    move-result v8

    .line 973
    invoke-static {v8}, Lbou;->g(Z)V

    .line 974
    .line 975
    .line 976
    invoke-static {v9}, Lauk;->m(Landroid/util/Size;)Landroid/graphics/Rect;

    .line 977
    .line 978
    .line 979
    move-result-object v24

    .line 980
    iget-object v8, v3, Lawp;->g:Lasz;

    .line 981
    .line 982
    new-instance v14, Laaqb;

    .line 983
    .line 984
    invoke-direct {v14, v8}, Laaqb;-><init>(Lasz;)V

    .line 985
    .line 986
    .line 987
    invoke-virtual {v14, v9}, Laaqb;->e(Landroid/util/Size;)V

    .line 988
    .line 989
    .line 990
    invoke-virtual {v14}, Laaqb;->b()Lasz;

    .line 991
    .line 992
    .line 993
    move-result-object v21

    .line 994
    iget v8, v10, Laxi;->a:I

    .line 995
    .line 996
    iget v9, v10, Laxi;->b:I

    .line 997
    .line 998
    new-instance v18, Lawp;

    .line 999
    .line 1000
    iget v10, v3, Lawp;->i:I

    .line 1001
    .line 1002
    sub-int v25, v10, v12

    .line 1003
    .line 1004
    iget-boolean v10, v3, Lawp;->e:Z

    .line 1005
    .line 1006
    if-eq v10, v13, :cond_d

    .line 1007
    .line 1008
    const/16 v27, 0x1

    .line 1009
    .line 1010
    goto :goto_d

    .line 1011
    :cond_d
    move/from16 v27, v11

    .line 1012
    .line 1013
    :goto_d
    const/16 v23, 0x0

    .line 1014
    .line 1015
    const/16 v26, -0x1

    .line 1016
    .line 1017
    move-object/from16 v22, v2

    .line 1018
    .line 1019
    move/from16 v19, v8

    .line 1020
    .line 1021
    move/from16 v20, v9

    .line 1022
    .line 1023
    invoke-direct/range {v18 .. v27}, Lawp;-><init>(IILasz;Landroid/graphics/Matrix;ZLandroid/graphics/Rect;IIZ)V

    .line 1024
    .line 1025
    .line 1026
    move-object/from16 v2, v18

    .line 1027
    .line 1028
    invoke-virtual {v6, v5, v2}, Laxb;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1029
    .line 1030
    .line 1031
    move-object/from16 v2, p1

    .line 1032
    .line 1033
    move-object/from16 v9, p2

    .line 1034
    .line 1035
    goto :goto_c

    .line 1036
    :cond_e
    move-object/from16 p2, v9

    .line 1037
    .line 1038
    const/4 v11, 0x0

    .line 1039
    iget-object v2, v0, Laxc;->b:Laqf;

    .line 1040
    .line 1041
    const/4 v5, 0x1

    .line 1042
    invoke-virtual {v0, v2, v3, v5}, Laxc;->b(Laqf;Lawp;Z)V

    .line 1043
    .line 1044
    .line 1045
    iget-object v5, v0, Laxc;->c:Laqf;

    .line 1046
    .line 1047
    invoke-virtual {v0, v5, v4, v11}, Laxc;->b(Laqf;Lawp;Z)V

    .line 1048
    .line 1049
    .line 1050
    iget-object v6, v0, Laxc;->d:Laxb;

    .line 1051
    .line 1052
    invoke-interface {v6}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1053
    .line 1054
    .line 1055
    move-result-object v6

    .line 1056
    invoke-interface {v6}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1057
    .line 1058
    .line 1059
    move-result-object v6

    .line 1060
    :goto_e
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 1061
    .line 1062
    .line 1063
    move-result v8

    .line 1064
    if-eqz v8, :cond_f

    .line 1065
    .line 1066
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1067
    .line 1068
    .line 1069
    move-result-object v8

    .line 1070
    move-object/from16 v23, v8

    .line 1071
    .line 1072
    check-cast v23, Ljava/util/Map$Entry;

    .line 1073
    .line 1074
    move-object/from16 v18, v0

    .line 1075
    .line 1076
    move-object/from16 v19, v2

    .line 1077
    .line 1078
    move-object/from16 v21, v3

    .line 1079
    .line 1080
    move-object/from16 v22, v4

    .line 1081
    .line 1082
    move-object/from16 v20, v5

    .line 1083
    .line 1084
    invoke-virtual/range {v18 .. v23}, Laxc;->a(Laqf;Laqf;Lawp;Lawp;Ljava/util/Map$Entry;)V

    .line 1085
    .line 1086
    .line 1087
    invoke-interface/range {v23 .. v23}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1088
    .line 1089
    .line 1090
    move-result-object v0

    .line 1091
    check-cast v0, Lawp;

    .line 1092
    .line 1093
    move-object/from16 v24, v23

    .line 1094
    .line 1095
    move-object/from16 v23, v22

    .line 1096
    .line 1097
    move-object/from16 v22, v21

    .line 1098
    .line 1099
    move-object/from16 v21, v20

    .line 1100
    .line 1101
    move-object/from16 v20, v19

    .line 1102
    .line 1103
    move-object/from16 v19, v18

    .line 1104
    .line 1105
    new-instance v18, Lfkf;

    .line 1106
    .line 1107
    const/16 v25, 0x1

    .line 1108
    .line 1109
    invoke-direct/range {v18 .. v25}, Lfkf;-><init>(Laxc;Laqf;Laqf;Lawp;Lawp;Ljava/util/Map$Entry;I)V

    .line 1110
    .line 1111
    .line 1112
    move-object/from16 v3, v18

    .line 1113
    .line 1114
    move-object/from16 v2, v19

    .line 1115
    .line 1116
    move-object/from16 v19, v20

    .line 1117
    .line 1118
    move-object/from16 v20, v21

    .line 1119
    .line 1120
    move-object/from16 v21, v22

    .line 1121
    .line 1122
    move-object/from16 v22, v23

    .line 1123
    .line 1124
    invoke-virtual {v0, v3}, Lawp;->c(Ljava/lang/Runnable;)V

    .line 1125
    .line 1126
    .line 1127
    move-object v0, v2

    .line 1128
    move-object/from16 v2, v19

    .line 1129
    .line 1130
    move-object/from16 v5, v20

    .line 1131
    .line 1132
    move-object/from16 v3, v21

    .line 1133
    .line 1134
    move-object/from16 v4, v22

    .line 1135
    .line 1136
    goto :goto_e

    .line 1137
    :cond_f
    move-object v2, v0

    .line 1138
    iget-object v0, v2, Laxc;->d:Laxb;

    .line 1139
    .line 1140
    new-instance v2, Ljava/util/HashMap;

    .line 1141
    .line 1142
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 1143
    .line 1144
    .line 1145
    invoke-interface/range {p2 .. p2}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 1146
    .line 1147
    .line 1148
    move-result-object v3

    .line 1149
    invoke-interface {v3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 1150
    .line 1151
    .line 1152
    move-result-object v3

    .line 1153
    :goto_f
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1154
    .line 1155
    .line 1156
    move-result v4

    .line 1157
    if-eqz v4, :cond_10

    .line 1158
    .line 1159
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1160
    .line 1161
    .line 1162
    move-result-object v4

    .line 1163
    check-cast v4, Ljava/util/Map$Entry;

    .line 1164
    .line 1165
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 1166
    .line 1167
    .line 1168
    move-result-object v5

    .line 1169
    check-cast v5, Lans;

    .line 1170
    .line 1171
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 1172
    .line 1173
    .line 1174
    move-result-object v4

    .line 1175
    invoke-virtual {v0, v4}, Laxb;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1176
    .line 1177
    .line 1178
    move-result-object v4

    .line 1179
    check-cast v4, Lawp;

    .line 1180
    .line 1181
    invoke-interface {v2, v5, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1182
    .line 1183
    .line 1184
    goto :goto_f

    .line 1185
    :cond_10
    invoke-virtual {v1, v15, v7}, Laxx;->c(Lawp;Z)Ljava/util/Map;

    .line 1186
    .line 1187
    .line 1188
    move-result-object v0

    .line 1189
    invoke-virtual {v1, v2, v0}, Laxx;->g(Ljava/util/Map;Ljava/util/Map;)V

    .line 1190
    .line 1191
    .line 1192
    move-object/from16 v1, p0

    .line 1193
    .line 1194
    iget-object v0, v1, Laxs;->c:Lasn;

    .line 1195
    .line 1196
    invoke-virtual {v0}, Lasn;->a()Lasu;

    .line 1197
    .line 1198
    .line 1199
    move-result-object v0

    .line 1200
    const/4 v2, 0x2

    .line 1201
    new-array v2, v2, [Ljava/lang/Object;

    .line 1202
    .line 1203
    aput-object v0, v2, v11

    .line 1204
    .line 1205
    iget-object v0, v1, Laxs;->d:Lasn;

    .line 1206
    .line 1207
    invoke-virtual {v0}, Lasn;->a()Lasu;

    .line 1208
    .line 1209
    .line 1210
    move-result-object v0

    .line 1211
    const/16 v17, 0x1

    .line 1212
    .line 1213
    aput-object v0, v2, v17

    .line 1214
    .line 1215
    invoke-static {v2}, Laus;->x([Ljava/lang/Object;)Ljava/util/List;

    .line 1216
    .line 1217
    .line 1218
    move-result-object v0

    .line 1219
    :goto_10
    invoke-virtual {v1, v0}, Lans;->P(Ljava/util/List;)V

    .line 1220
    .line 1221
    .line 1222
    return-void
.end method

.method public final o()V
    .locals 1

    .line 1
    iget-object p0, p0, Laxs;->a:Laxx;

    .line 2
    .line 3
    iget-object p0, p0, Laxx;->a:Ljava/util/Set;

    .line 4
    .line 5
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    check-cast v0, Lans;

    .line 20
    .line 21
    invoke-virtual {v0}, Lans;->o()V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    return-void
.end method

.method public final p()V
    .locals 4

    .line 1
    iget-object p0, p0, Laxs;->a:Laxx;

    .line 2
    .line 3
    iget-object v0, p0, Laxx;->a:Ljava/util/Set;

    .line 4
    .line 5
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v2

    .line 13
    if-eqz v2, :cond_0

    .line 14
    .line 15
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    check-cast v2, Lans;

    .line 20
    .line 21
    invoke-virtual {v2}, Lans;->p()V

    .line 22
    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v1

    .line 33
    if-eqz v1, :cond_1

    .line 34
    .line 35
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    check-cast v1, Lans;

    .line 40
    .line 41
    iget-object v2, p0, Laxx;->d:Ljava/util/Map;

    .line 42
    .line 43
    sget-object v3, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 44
    .line 45
    invoke-interface {v2, v1, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    goto :goto_1

    .line 49
    :cond_1
    const/4 v0, 0x0

    .line 50
    iput-boolean v0, p0, Laxx;->e:Z

    .line 51
    .line 52
    return-void
.end method

.method public final q(Ljava/util/Set;)V
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    check-cast p1, Lans;

    .line 10
    .line 11
    iget-object p1, p1, Lans;->i:Ljava/util/Set;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lans;->N(Ljava/util/Set;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
