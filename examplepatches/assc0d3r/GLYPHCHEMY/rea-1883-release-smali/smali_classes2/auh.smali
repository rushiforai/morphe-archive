.class public Lauh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile b:Landroid/os/Handler;


# direct methods
.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([B)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static synthetic A(Latc;Latb;)Latd;
    .locals 1

    .line 1
    sget-object v0, Latd;->a:Lata;

    .line 2
    .line 3
    invoke-static {p0, p1, v0}, Lauh;->y(Latc;Latb;Lata;)Latd;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public static B(ILandroid/util/Size;Late;ILata;)Latd;
    .locals 4

    .line 1
    const-string v0, "size"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "surfaceSizeDefinition"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "streamUseCase"

    .line 12
    .line 13
    invoke-static {p4, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-static {p0}, Lauh;->z(I)Latc;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    sget-object v1, Latb;->o:Latb;

    .line 21
    .line 22
    invoke-static {p1}, Lavx;->a(Landroid/util/Size;)I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    const/4 v3, 0x1

    .line 27
    if-ne p3, v3, :cond_3

    .line 28
    .line 29
    invoke-virtual {p2, p0}, Late;->a(I)Landroid/util/Size;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    sget-object p2, Latd;->b:[Latb;

    .line 34
    .line 35
    array-length p3, p2

    .line 36
    const/4 p3, 0x0

    .line 37
    :goto_0
    const/4 v2, 0x6

    .line 38
    if-ge p3, v2, :cond_0

    .line 39
    .line 40
    aget-object v2, p2, p3

    .line 41
    .line 42
    iget-object v3, v2, Latb;->r:Landroid/util/Size;

    .line 43
    .line 44
    invoke-static {p1, v3}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-nez v3, :cond_1

    .line 49
    .line 50
    add-int/lit8 p3, p3, 0x1

    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_0
    move-object v2, v1

    .line 54
    :cond_1
    if-ne v2, v1, :cond_2

    .line 55
    .line 56
    invoke-static {p1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-eqz p0, :cond_2

    .line 61
    .line 62
    sget-object v1, Latb;->k:Latb;

    .line 63
    .line 64
    goto/16 :goto_1

    .line 65
    .line 66
    :cond_2
    move-object v1, v2

    .line 67
    goto/16 :goto_1

    .line 68
    .line 69
    :cond_3
    const/4 p1, 0x3

    .line 70
    if-ne p3, p1, :cond_7

    .line 71
    .line 72
    iget-object p1, p2, Late;->d:Ljava/util/Map;

    .line 73
    .line 74
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 75
    .line 76
    .line 77
    move-result-object p3

    .line 78
    invoke-interface {p1, p3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Landroid/util/Size;

    .line 83
    .line 84
    invoke-virtual {p2, p0}, Late;->a(I)Landroid/util/Size;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    iget-object p2, p2, Late;->c:Landroid/util/Size;

    .line 89
    .line 90
    invoke-static {p2}, Lavx;->a(Landroid/util/Size;)I

    .line 91
    .line 92
    .line 93
    move-result p2

    .line 94
    if-gt v2, p2, :cond_4

    .line 95
    .line 96
    sget-object v1, Latb;->d:Latb;

    .line 97
    .line 98
    goto :goto_1

    .line 99
    :cond_4
    if-eqz p1, :cond_5

    .line 100
    .line 101
    invoke-static {p1}, Lavx;->a(Landroid/util/Size;)I

    .line 102
    .line 103
    .line 104
    move-result p1

    .line 105
    if-gt v2, p1, :cond_5

    .line 106
    .line 107
    sget-object v1, Latb;->g:Latb;

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_5
    if-eqz p0, :cond_6

    .line 111
    .line 112
    invoke-static {p0}, Lavx;->a(Landroid/util/Size;)I

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    if-gt v2, p0, :cond_c

    .line 117
    .line 118
    :cond_6
    sget-object v1, Latb;->k:Latb;

    .line 119
    .line 120
    goto :goto_1

    .line 121
    :cond_7
    iget-object p1, p2, Late;->a:Landroid/util/Size;

    .line 122
    .line 123
    invoke-static {p1}, Lavx;->a(Landroid/util/Size;)I

    .line 124
    .line 125
    .line 126
    move-result p1

    .line 127
    if-gt v2, p1, :cond_8

    .line 128
    .line 129
    sget-object v1, Latb;->a:Latb;

    .line 130
    .line 131
    goto :goto_1

    .line 132
    :cond_8
    iget-object p1, p2, Late;->c:Landroid/util/Size;

    .line 133
    .line 134
    invoke-static {p1}, Lavx;->a(Landroid/util/Size;)I

    .line 135
    .line 136
    .line 137
    move-result p1

    .line 138
    if-gt v2, p1, :cond_9

    .line 139
    .line 140
    sget-object v1, Latb;->d:Latb;

    .line 141
    .line 142
    goto :goto_1

    .line 143
    :cond_9
    iget-object p1, p2, Late;->e:Landroid/util/Size;

    .line 144
    .line 145
    invoke-static {p1}, Lavx;->a(Landroid/util/Size;)I

    .line 146
    .line 147
    .line 148
    move-result p1

    .line 149
    if-gt v2, p1, :cond_a

    .line 150
    .line 151
    sget-object v1, Latb;->j:Latb;

    .line 152
    .line 153
    goto :goto_1

    .line 154
    :cond_a
    invoke-virtual {p2, p0}, Late;->a(I)Landroid/util/Size;

    .line 155
    .line 156
    .line 157
    move-result-object p1

    .line 158
    invoke-virtual {p2, p0}, Late;->b(I)Landroid/util/Size;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    if-eqz p1, :cond_b

    .line 163
    .line 164
    invoke-static {p1}, Lavx;->a(Landroid/util/Size;)I

    .line 165
    .line 166
    .line 167
    move-result p1

    .line 168
    if-le v2, p1, :cond_b

    .line 169
    .line 170
    if-eqz p0, :cond_c

    .line 171
    .line 172
    invoke-static {p0}, Lavx;->a(Landroid/util/Size;)I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    if-gt v2, p0, :cond_c

    .line 177
    .line 178
    sget-object v1, Latb;->n:Latb;

    .line 179
    .line 180
    goto :goto_1

    .line 181
    :cond_b
    sget-object v1, Latb;->k:Latb;

    .line 182
    .line 183
    :cond_c
    :goto_1
    invoke-static {v0, v1, p4}, Lauh;->y(Latc;Latb;Lata;)Latd;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    return-object p0
.end method

.method public static C(Lask;Laqw;)Laqy;
    .locals 0

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Laqz;->V(Laqw;)Laqy;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static D(Lask;Laqw;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1, p2}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static F(Lask;Laqw;Laqy;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1, p2}, Laqz;->o(Laqw;Laqy;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static G(Lask;Laqw;)Ljava/util/Set;
    .locals 0

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Laqz;->s(Laqw;)Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static H(Lask;)Ljava/util/Set;
    .locals 0

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Laqz;->t()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public static I(Lask;Laqw;)Z
    .locals 0

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0, p1}, Laqz;->v(Laqw;)Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public static J(Lask;Laqx;)V
    .locals 1

    .line 1
    invoke-interface {p0}, Lask;->W()Laqz;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "camera2.captureRequest.option."

    .line 6
    .line 7
    invoke-interface {p0, v0, p1}, Laqz;->u(Ljava/lang/String;Laqx;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public static K(Laro;)I
    .locals 2

    .line 1
    sget-object v0, Laro;->m:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-interface {p0, v0, v1}, Laro;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public static L(Laro;)Lalf;
    .locals 2

    .line 1
    sget-object v0, Laro;->n:Laqw;

    .line 2
    .line 3
    sget-object v1, Lalf;->a:Lalf;

    .line 4
    .line 5
    invoke-interface {p0, v0, v1}, Laro;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lalf;

    .line 10
    .line 11
    invoke-static {p0}, Lbou;->m(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    return-object p0
.end method

.method public static M(Laro;)Ljava/util/List;
    .locals 3

    .line 1
    invoke-interface {p0}, Laro;->d()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0}, Laro;->b()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    const/4 v1, 0x2

    .line 16
    new-array v1, v1, [Ljava/lang/Integer;

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    aput-object p0, v1, v2

    .line 20
    .line 21
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    const/4 v0, 0x1

    .line 26
    aput-object p0, v1, v0

    .line 27
    .line 28
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableList(Ljava/util/List;)Ljava/util/List;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-interface {p0}, Laro;->b()I

    .line 38
    .line 39
    .line 40
    move-result p0

    .line 41
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-static {p0}, Ljava/util/Collections;->singletonList(Ljava/lang/Object;)Ljava/util/List;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :goto_0
    return-object p0
.end method

.method public static N(Laqz;Laqz;)Laqz;
    .locals 3

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    if-nez p1, :cond_0

    .line 4
    .line 5
    sget-object p0, Lasc;->b:Lasc;

    .line 6
    .line 7
    goto :goto_2

    .line 8
    :cond_0
    if-eqz p1, :cond_1

    .line 9
    .line 10
    invoke-static {p1}, Larz;->b(Laqz;)Larz;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    goto :goto_0

    .line 15
    :cond_1
    invoke-static {}, Larz;->a()Larz;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    :goto_0
    if-eqz p0, :cond_2

    .line 20
    .line 21
    invoke-interface {p0}, Laqz;->t()Ljava/util/Set;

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
    :goto_1
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 30
    .line 31
    .line 32
    move-result v2

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    check-cast v2, Laqw;

    .line 40
    .line 41
    invoke-static {v0, p1, p0, v2}, Lauh;->O(Larz;Laqz;Laqz;Laqw;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_2
    invoke-static {v0}, Lasc;->f(Laqz;)Lasc;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :goto_2
    return-object p0
.end method

.method public static O(Larz;Laqz;Laqz;Laqw;)V
    .locals 2

    .line 1
    sget-object v0, Larq;->Q:Laqw;

    .line 2
    .line 3
    invoke-static {p3, v0}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_3

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-interface {p2, p3, v0}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Laxn;

    .line 15
    .line 16
    invoke-interface {p1, p3, v0}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Laxn;

    .line 21
    .line 22
    invoke-interface {p2, p3}, Laqz;->V(Laqw;)Laqy;

    .line 23
    .line 24
    .line 25
    move-result-object p2

    .line 26
    if-eqz v1, :cond_1

    .line 27
    .line 28
    if-eqz p1, :cond_2

    .line 29
    .line 30
    iget-object v0, v1, Laxn;->a:Ljava/lang/Object;

    .line 31
    .line 32
    iget-object v1, v1, Laxn;->b:Ljava/lang/Object;

    .line 33
    .line 34
    iget-object p1, p1, Laxn;->b:Ljava/lang/Object;

    .line 35
    .line 36
    if-nez v1, :cond_0

    .line 37
    .line 38
    move-object v1, p1

    .line 39
    :cond_0
    new-instance p1, Laxn;

    .line 40
    .line 41
    check-cast v1, Laxo;

    .line 42
    .line 43
    check-cast v0, Laxm;

    .line 44
    .line 45
    invoke-direct {p1, v0, v1}, Laxn;-><init>(Laxm;Laxo;)V

    .line 46
    .line 47
    .line 48
    :cond_1
    move-object v1, p1

    .line 49
    :cond_2
    invoke-virtual {p0, p3, p2, v1}, Larz;->d(Laqw;Laqy;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_3
    invoke-interface {p2, p3}, Laqz;->V(Laqw;)Laqy;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    invoke-interface {p2, p3}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    invoke-virtual {p0, p3, p1, p2}, Larz;->d(Laqw;Laqy;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    :goto_0
    return-void
.end method

.method public static P(Laqf;)Z
    .locals 0

    .line 1
    invoke-interface {p0}, Laqf;->a()Laks;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Laks;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-nez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public static Q(Lamg;)Lapp;
    .locals 1

    .line 1
    instance-of v0, p0, Lavg;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lavg;

    .line 6
    .line 7
    iget-object p0, p0, Lavg;->a:Lapp;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public static R(Lapp;Lauc;)V
    .locals 2

    .line 1
    invoke-interface {p0}, Lapp;->h()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_3

    .line 7
    .line 8
    add-int/lit8 p0, p0, -0x1

    .line 9
    .line 10
    if-eq p0, v0, :cond_1

    .line 11
    .line 12
    const/4 v1, 0x2

    .line 13
    if-eq p0, v1, :cond_0

    .line 14
    .line 15
    move p0, v0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const/16 p0, 0x20

    .line 20
    .line 21
    :goto_0
    and-int/lit8 v1, p0, 0x1

    .line 22
    .line 23
    if-ne v1, v0, :cond_2

    .line 24
    .line 25
    const-string v0, "LightSource"

    .line 26
    .line 27
    const-string v1, "4"

    .line 28
    .line 29
    invoke-virtual {p1, v0, v1}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    :cond_2
    invoke-static {p0}, Ljava/lang/String;->valueOf(I)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    const-string v0, "Flash"

    .line 37
    .line 38
    invoke-virtual {p1, v0, p0}, Lauc;->b(Ljava/lang/String;Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    :cond_3
    return-void
.end method

.method public static varargs S([Laki;)Laki;
    .locals 2

    .line 1
    invoke-static {p0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    new-instance p0, Lapk;

    .line 12
    .line 13
    invoke-direct {p0}, Lapk;-><init>()V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    const/4 v1, 0x1

    .line 22
    if-ne v0, v1, :cond_1

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    invoke-interface {p0, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    check-cast p0, Laki;

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    new-instance v0, Lapj;

    .line 33
    .line 34
    invoke-direct {v0, p0}, Lapj;-><init>(Ljava/util/List;)V

    .line 35
    .line 36
    .line 37
    move-object p0, v0

    .line 38
    :goto_0
    return-object p0
.end method

.method public static c([FF)V
    .locals 9

    .line 1
    const/4 v0, 0x0

    .line 2
    const/high16 v1, 0x3f000000    # 0.5f

    .line 3
    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-static {p0, v0, v1, v1, v2}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 6
    .line 7
    .line 8
    const/4 v7, 0x0

    .line 9
    const/high16 v8, 0x3f800000    # 1.0f

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    const/4 v6, 0x0

    .line 13
    move-object v3, p0

    .line 14
    move v5, p1

    .line 15
    invoke-static/range {v3 .. v8}, Landroid/opengl/Matrix;->rotateM([FIFFFF)V

    .line 16
    .line 17
    .line 18
    const/high16 p0, -0x41000000    # -0.5f

    .line 19
    .line 20
    invoke-static {v3, v0, p0, p0, v2}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public static d([F)V
    .locals 4

    .line 1
    const/high16 v0, 0x3f000000    # 0.5f

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x0

    .line 5
    invoke-static {p0, v1, v2, v0, v2}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 6
    .line 7
    .line 8
    const/high16 v0, 0x3f800000    # 1.0f

    .line 9
    .line 10
    const/high16 v3, -0x40800000    # -1.0f

    .line 11
    .line 12
    invoke-static {p0, v1, v0, v3, v0}, Landroid/opengl/Matrix;->scaleM([FIFFF)V

    .line 13
    .line 14
    .line 15
    const/high16 v0, -0x41000000    # -0.5f

    .line 16
    .line 17
    invoke-static {p0, v1, v2, v0, v2}, Landroid/opengl/Matrix;->translateM([FIFFF)V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public static e(IIZ)I
    .locals 5

    .line 1
    if-eqz p2, :cond_0

    .line 2
    .line 3
    sub-int v0, p1, p0

    .line 4
    .line 5
    add-int/lit16 v0, v0, 0x168

    .line 6
    .line 7
    rem-int/lit16 v0, v0, 0x168

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    add-int v0, p1, p0

    .line 11
    .line 12
    rem-int/lit16 v0, v0, 0x168

    .line 13
    .line 14
    :goto_0
    const-string v1, "CameraOrientationUtil"

    .line 15
    .line 16
    const/4 v2, 0x2

    .line 17
    invoke-static {v1, v2}, Lamq;->f(Ljava/lang/String;I)Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-eqz v3, :cond_1

    .line 22
    .line 23
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    const/4 v3, 0x4

    .line 28
    new-array v3, v3, [Ljava/lang/Object;

    .line 29
    .line 30
    const/4 v4, 0x0

    .line 31
    aput-object p0, v3, v4

    .line 32
    .line 33
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    const/4 p1, 0x1

    .line 38
    aput-object p0, v3, p1

    .line 39
    .line 40
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    aput-object p0, v3, v2

    .line 45
    .line 46
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    const/4 p1, 0x3

    .line 51
    aput-object p0, v3, p1

    .line 52
    .line 53
    const-string p0, "getRelativeImageRotation: destRotationDegrees=%s, sourceRotationDegrees=%s, isOppositeFacing=%s, result=%s"

    .line 54
    .line 55
    invoke-static {p0, v3}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    invoke-static {v1, p1}, Lamq;->f(Ljava/lang/String;I)Z

    .line 59
    .line 60
    .line 61
    :cond_1
    return v0
.end method

.method public static f(I)I
    .locals 2

    .line 1
    if-eqz p0, :cond_3

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p0, v0, :cond_1

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    if-ne p0, v0, :cond_0

    .line 11
    .line 12
    const/16 p0, 0x10e

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 16
    .line 17
    const-string v1, "Unsupported surface rotation: "

    .line 18
    .line 19
    invoke-static {p0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    throw v0

    .line 27
    :cond_1
    const/16 p0, 0xb4

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    const/16 p0, 0x5a

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_3
    const/4 p0, 0x0

    .line 34
    :goto_0
    return p0
.end method

.method public static g(II)Latp;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_2

    .line 3
    .line 4
    if-eq p1, v0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-ne p0, v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Latp;->d:Latp;

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    if-ne p1, v0, :cond_1

    .line 13
    .line 14
    sget-object p0, Latp;->c:Latp;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Latp;->a:Latp;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_2
    sget-object p0, Latp;->b:Latp;

    .line 21
    .line 22
    :goto_0
    return-object p0
.end method

.method public static synthetic h(Ljava/util/List;)Ljava/util/List;
    .locals 9

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/media/EncoderProfiles$AudioProfile;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles$AudioProfile;)I

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/media/EncoderProfiles$AudioProfile;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/media/EncoderProfiles$AudioProfile;)I

    .line 33
    .line 34
    .line 35
    move-result v5

    .line 36
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/media/EncoderProfiles$AudioProfile;)I

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/media/EncoderProfiles$AudioProfile;)I

    .line 41
    .line 42
    .line 43
    move-result v7

    .line 44
    invoke-static {v1}, Lht$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/media/EncoderProfiles$AudioProfile;)I

    .line 45
    .line 46
    .line 47
    move-result v8

    .line 48
    new-instance v2, Larf;

    .line 49
    .line 50
    invoke-direct/range {v2 .. v8}, Larf;-><init>(ILjava/lang/String;IIII)V

    .line 51
    .line 52
    .line 53
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :cond_0
    return-object v0
.end method

.method public static i(Latk;Landroid/util/Size;)I
    .locals 2

    .line 1
    sget-object v0, Latk;->x:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Ljava/util/Map;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    invoke-interface {p0, p1}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    check-cast p0, Ljava/lang/Integer;

    .line 23
    .line 24
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Ljava/lang/Integer;

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 31
    .line 32
    .line 33
    move-result p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    const p0, 0x7fffffff

    .line 36
    .line 37
    .line 38
    :goto_0
    return p0
.end method

.method public static j(Latk;)I
    .locals 2

    .line 1
    sget-object v0, Latk;->B:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public static k(Latk;)I
    .locals 2

    .line 1
    sget-object v0, Latk;->C:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public static l(Latk;Landroid/util/Range;)Landroid/util/Range;
    .locals 1

    .line 1
    sget-object v0, Latk;->u:Laqw;

    .line 2
    .line 3
    invoke-interface {p0, v0, p1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Landroid/util/Range;

    .line 8
    .line 9
    return-object p0
.end method

.method public static m(Latk;)Laoz;
    .locals 2

    .line 1
    sget-object v0, Latk;->D:Laqw;

    .line 2
    .line 3
    new-instance v1, Lati;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Laoz;

    .line 13
    .line 14
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Laoz;

    .line 19
    .line 20
    return-object p0
.end method

.method public static n(Latk;)Lata;
    .locals 2

    .line 1
    sget-object v0, Latk;->E:Laqw;

    .line 2
    .line 3
    sget-object v1, Lata;->a:Lata;

    .line 4
    .line 5
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lata;

    .line 10
    .line 11
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lata;

    .line 16
    .line 17
    return-object p0
.end method

.method public static o(Latk;)Latm;
    .locals 1

    .line 1
    sget-object v0, Latk;->A:Laqw;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Latk;->m(Laqw;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Latm;

    .line 8
    .line 9
    return-object p0
.end method

.method public static p(Latk;)Z
    .locals 1

    .line 1
    sget-object v0, Latk;->u:Laqw;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Latk;->v(Laqw;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public static q(Latk;)Z
    .locals 2

    .line 1
    sget-object v0, Latk;->v:Laqw;

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Ljava/lang/Boolean;

    .line 16
    .line 17
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    return p0
.end method

.method public static r(Latk;)Lasu;
    .locals 2

    .line 1
    sget-object v0, Latk;->o:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lasu;

    .line 9
    .line 10
    return-object p0
.end method

.method public static s(Latk;)Lbmy;
    .locals 2

    .line 1
    sget-object v0, Latk;->w:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lbmy;

    .line 9
    .line 10
    return-object p0
.end method

.method public static t(Latk;)Lasq;
    .locals 2

    .line 1
    sget-object v0, Latk;->q:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    check-cast p0, Lasq;

    .line 9
    .line 10
    return-object p0
.end method

.method public static u(Latk;)I
    .locals 2

    .line 1
    sget-object v0, Latk;->t:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public static v(Latk;)I
    .locals 2

    .line 1
    sget-object v0, Latk;->s:Laqw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 5
    .line 6
    .line 7
    move-result-object v1

    .line 8
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Integer;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    return p0
.end method

.method public static w(Latk;)Z
    .locals 2

    .line 1
    sget-object v0, Latk;->z:Laqw;

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public static x(Latk;)Z
    .locals 2

    .line 1
    sget-object v0, Latk;->y:Laqw;

    .line 2
    .line 3
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 4
    .line 5
    invoke-interface {p0, v0, v1}, Latk;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method public static y(Latc;Latb;Lata;)Latd;
    .locals 1

    .line 1
    const-string v0, "type"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "size"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const-string v0, "streamUseCase"

    .line 12
    .line 13
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    new-instance v0, Latd;

    .line 17
    .line 18
    invoke-direct {v0, p0, p1, p2}, Latd;-><init>(Latc;Latb;Lata;)V

    .line 19
    .line 20
    .line 21
    return-object v0
.end method

.method public static z(I)Latc;
    .locals 1

    .line 1
    sget-object v0, Latd;->c:Ljava/util/Map;

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {v0, p0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Latc;

    .line 12
    .line 13
    if-nez p0, :cond_0

    .line 14
    .line 15
    sget-object p0, Latc;->a:Latc;

    .line 16
    .line 17
    :cond_0
    return-object p0
.end method


# virtual methods
.method public a()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public b()V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
