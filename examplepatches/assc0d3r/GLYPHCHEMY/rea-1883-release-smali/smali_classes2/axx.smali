.class public final Laxx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lanr;


# instance fields
.field public final a:Ljava/util/Set;

.field final b:Ljava/util/Map;

.field public final c:Ljava/util/Map;

.field public final d:Ljava/util/Map;

.field public e:Z

.field public final f:Lato;

.field public final g:Laqf;

.field public final h:Laqf;

.field public final i:Ljava/util/Set;

.field public final j:Ljava/util/Map;

.field public final k:Ljava/util/Map;

.field public l:Z

.field public final m:Laxq;

.field public n:Laxq;

.field public final o:Laki;

.field public final p:Lacjv;


# direct methods
.method public constructor <init>(Laqf;Laqf;Ljava/util/Set;Lato;Ljava/util/Map;Lacjv;)V
    .locals 5

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/HashMap;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Laxx;->b:Ljava/util/Map;

    .line 10
    .line 11
    new-instance v0, Ljava/util/HashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Laxx;->c:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v0, Ljava/util/HashMap;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Laxx;->d:Ljava/util/Map;

    .line 24
    .line 25
    const/4 v0, 0x0

    .line 26
    iput-boolean v0, p0, Laxx;->e:Z

    .line 27
    .line 28
    new-instance v1, Laxw;

    .line 29
    .line 30
    invoke-direct {v1, p0}, Laxw;-><init>(Laxx;)V

    .line 31
    .line 32
    .line 33
    iput-object v1, p0, Laxx;->o:Laki;

    .line 34
    .line 35
    new-instance v1, Ljava/util/HashMap;

    .line 36
    .line 37
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 38
    .line 39
    .line 40
    iput-object v1, p0, Laxx;->k:Ljava/util/Map;

    .line 41
    .line 42
    iput-boolean v0, p0, Laxx;->l:Z

    .line 43
    .line 44
    iput-object p1, p0, Laxx;->g:Laqf;

    .line 45
    .line 46
    iput-object p2, p0, Laxx;->h:Laqf;

    .line 47
    .line 48
    iput-object p4, p0, Laxx;->f:Lato;

    .line 49
    .line 50
    iput-object p6, p0, Laxx;->p:Lacjv;

    .line 51
    .line 52
    iput-object p3, p0, Laxx;->a:Ljava/util/Set;

    .line 53
    .line 54
    new-instance p2, Ljava/util/HashMap;

    .line 55
    .line 56
    invoke-direct {p2}, Ljava/util/HashMap;-><init>()V

    .line 57
    .line 58
    .line 59
    invoke-interface {p3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_2

    .line 68
    .line 69
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    check-cast v1, Lans;

    .line 74
    .line 75
    invoke-interface {p5, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    check-cast v2, Lbmy;

    .line 80
    .line 81
    const/4 v3, 0x1

    .line 82
    invoke-virtual {v1, v3, p4}, Lans;->d(ZLato;)Latk;

    .line 83
    .line 84
    .line 85
    move-result-object v3

    .line 86
    if-eqz v2, :cond_1

    .line 87
    .line 88
    if-eqz v3, :cond_0

    .line 89
    .line 90
    invoke-static {v3}, Larz;->b(Laqz;)Larz;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    goto :goto_1

    .line 95
    :cond_0
    invoke-static {}, Larz;->a()Larz;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    :goto_1
    sget-object v4, Latk;->w:Laqw;

    .line 100
    .line 101
    invoke-virtual {v3, v4, v2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    invoke-virtual {v1, v3}, Lans;->c(Laqz;)Latj;

    .line 105
    .line 106
    .line 107
    move-result-object v2

    .line 108
    invoke-interface {v2}, Latj;->b()Latk;

    .line 109
    .line 110
    .line 111
    move-result-object v3

    .line 112
    :cond_1
    move-object v2, p1

    .line 113
    check-cast v2, Laph;

    .line 114
    .line 115
    iget-object v2, v2, Laph;->a:Lapg;

    .line 116
    .line 117
    const/4 v4, 0x0

    .line 118
    invoke-virtual {v1, v2, v4, v3}, Lans;->E(Laqd;Latk;Latk;)Latk;

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    invoke-interface {p2, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_2
    iput-object p2, p0, Laxx;->j:Ljava/util/Map;

    .line 127
    .line 128
    iget-object p4, p0, Laxx;->k:Ljava/util/Map;

    .line 129
    .line 130
    invoke-interface {p4, p2}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 131
    .line 132
    .line 133
    new-instance p4, Ljava/util/HashSet;

    .line 134
    .line 135
    invoke-interface {p2}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 136
    .line 137
    .line 138
    move-result-object p2

    .line 139
    invoke-direct {p4, p2}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 140
    .line 141
    .line 142
    iput-object p4, p0, Laxx;->i:Ljava/util/Set;

    .line 143
    .line 144
    new-instance p2, Laxq;

    .line 145
    .line 146
    invoke-direct {p2, p1, p4}, Laxq;-><init>(Laqf;Ljava/util/Set;)V

    .line 147
    .line 148
    .line 149
    iput-object p2, p0, Laxx;->m:Laxq;

    .line 150
    .line 151
    iget-object p2, p0, Laxx;->h:Laqf;

    .line 152
    .line 153
    if-eqz p2, :cond_3

    .line 154
    .line 155
    new-instance p5, Laxq;

    .line 156
    .line 157
    invoke-direct {p5, p2, p4}, Laxq;-><init>(Laqf;Ljava/util/Set;)V

    .line 158
    .line 159
    .line 160
    iput-object p5, p0, Laxx;->n:Laxq;

    .line 161
    .line 162
    :cond_3
    invoke-interface {p3}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 163
    .line 164
    .line 165
    move-result-object p2

    .line 166
    :goto_2
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 167
    .line 168
    .line 169
    move-result p3

    .line 170
    if-eqz p3, :cond_4

    .line 171
    .line 172
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 173
    .line 174
    .line 175
    move-result-object p3

    .line 176
    check-cast p3, Lans;

    .line 177
    .line 178
    iget-object p4, p0, Laxx;->d:Ljava/util/Map;

    .line 179
    .line 180
    sget-object p5, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 181
    .line 182
    invoke-interface {p4, p3, p5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    iget-object p4, p0, Laxx;->c:Ljava/util/Map;

    .line 186
    .line 187
    new-instance p5, Laxv;

    .line 188
    .line 189
    invoke-direct {p5, p1, p0, p6}, Laxv;-><init>(Laqf;Lanr;Lacjv;)V

    .line 190
    .line 191
    .line 192
    invoke-interface {p4, p3, p5}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 193
    .line 194
    .line 195
    goto :goto_2

    .line 196
    :cond_4
    return-void
.end method

.method public static a(Lans;)Lard;
    .locals 4

    .line 1
    instance-of v0, p0, Lame;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lans;->q:Lasu;

    .line 6
    .line 7
    invoke-virtual {p0}, Lasu;->g()Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Lans;->q:Lasu;

    .line 13
    .line 14
    iget-object p0, p0, Lasu;->g:Laqv;

    .line 15
    .line 16
    invoke-virtual {p0}, Laqv;->d()Ljava/util/List;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    :goto_0
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    const/4 v1, 0x0

    .line 25
    const/4 v2, 0x1

    .line 26
    if-gt v0, v2, :cond_1

    .line 27
    .line 28
    move v0, v2

    .line 29
    goto :goto_1

    .line 30
    :cond_1
    move v0, v1

    .line 31
    :goto_1
    const/4 v3, 0x0

    .line 32
    invoke-static {v0, v3}, Lbou;->i(ZLjava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-ne v0, v2, :cond_2

    .line 40
    .line 41
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    move-object v3, p0

    .line 46
    check-cast v3, Lard;

    .line 47
    .line 48
    :cond_2
    return-object v3
.end method

.method private static p(Latk;)I
    .locals 1

    .line 1
    instance-of v0, p0, Larq;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Larq;

    .line 6
    .line 7
    invoke-interface {p0}, Larq;->P()I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, -0x1

    .line 13
    :goto_0
    return p0
.end method

.method private static final q(Lans;Laqf;)I
    .locals 0

    .line 1
    iget-object p0, p0, Lans;->j:Latk;

    .line 2
    .line 3
    check-cast p0, Larq;

    .line 4
    .line 5
    invoke-interface {p0}, Larq;->U()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-interface {p1}, Laqf;->a()Laks;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-interface {p1, p0}, Laks;->d(I)I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method


# virtual methods
.method public final b(Lans;)Lawp;
    .locals 0

    .line 1
    iget-object p0, p0, Laxx;->b:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lawp;

    .line 8
    .line 9
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lawp;

    .line 14
    .line 15
    return-object p0
.end method

.method final c(Lawp;Z)Ljava/util/Map;
    .locals 7

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Laxx;->a:Ljava/util/Set;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lans;

    .line 23
    .line 24
    iget-object v3, p0, Laxx;->m:Laxq;

    .line 25
    .line 26
    iget-object v4, p0, Laxx;->j:Ljava/util/Map;

    .line 27
    .line 28
    invoke-interface {v4, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v4

    .line 32
    check-cast v4, Latk;

    .line 33
    .line 34
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v4

    .line 38
    check-cast v4, Latk;

    .line 39
    .line 40
    iget-object v5, p1, Lawp;->d:Landroid/graphics/Rect;

    .line 41
    .line 42
    iget-object v6, p1, Lawp;->b:Landroid/graphics/Matrix;

    .line 43
    .line 44
    invoke-static {v6}, Lauk;->a(Landroid/graphics/Matrix;)I

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    invoke-virtual {v3, v4, v5, v6, p2}, Laxq;->d(Latk;Landroid/graphics/Rect;IZ)Laxp;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    iget-object v3, v3, Laxp;->c:Landroid/util/Size;

    .line 53
    .line 54
    invoke-interface {v0, v2, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    invoke-static {v2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    const-string v2, "VirtualCameraAdapter"

    .line 64
    .line 65
    const/4 v3, 0x3

    .line 66
    invoke-static {v2, v3}, Lamq;->f(Ljava/lang/String;I)Z

    .line 67
    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_0
    return-object v0
.end method

.method public final d(Lawp;Lard;Lans;)V
    .locals 6

    .line 1
    invoke-virtual {p1}, Lawp;->h()V

    .line 2
    .line 3
    .line 4
    :try_start_0
    invoke-static {}, Laus;->h()V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1}, Lawp;->e()V

    .line 8
    .line 9
    .line 10
    iget-object p1, p1, Lawp;->j:Lawo;

    .line 11
    .line 12
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    new-instance v0, Laos;

    .line 16
    .line 17
    const/16 v1, 0x13

    .line 18
    .line 19
    invoke-direct {v0, p1, v1}, Laos;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {p1, p2, v0}, Lawo;->i(Lard;Ljava/lang/Runnable;)Z
    :try_end_0
    .catch Larb; {:try_start_0 .. :try_end_0} :catch_0

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :catch_0
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    new-instance v0, Lpf;

    .line 31
    .line 32
    const/16 v4, 0xb

    .line 33
    .line 34
    const/4 v5, 0x0

    .line 35
    move-object v1, p0

    .line 36
    move-object v3, p2

    .line 37
    move-object v2, p3

    .line 38
    invoke-direct/range {v0 .. v5}, Lpf;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 39
    .line 40
    .line 41
    invoke-interface {p1, v0}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 42
    .line 43
    .line 44
    :goto_0
    return-void
.end method

.method public final e()V
    .locals 3

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-boolean v0, p0, Laxx;->l:Z

    .line 5
    .line 6
    if-nez v0, :cond_0

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    iput-boolean v0, p0, Laxx;->l:Z

    .line 10
    .line 11
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    new-instance v1, Lawn;

    .line 16
    .line 17
    const/16 v2, 0x9

    .line 18
    .line 19
    invoke-direct {v1, p0, v2}, Lawn;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-interface {v0, v1}, Ljava/util/concurrent/ScheduledExecutorService;->execute(Ljava/lang/Runnable;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final f()V
    .locals 2

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Laxx;->a:Ljava/util/Set;

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lans;

    .line 21
    .line 22
    invoke-virtual {p0, v1}, Laxx;->l(Lans;)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_0
    return-void
.end method

.method final g(Ljava/util/Map;Ljava/util/Map;)V
    .locals 3

    .line 1
    iget-object v0, p0, Laxx;->b:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 4
    .line 5
    .line 6
    invoke-interface {v0, p1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 7
    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_2

    .line 22
    .line 23
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Ljava/util/Map$Entry;

    .line 28
    .line 29
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Lans;

    .line 34
    .line 35
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    check-cast v0, Lawp;

    .line 40
    .line 41
    iget-object v2, v0, Lawp;->d:Landroid/graphics/Rect;

    .line 42
    .line 43
    invoke-virtual {v1, v2}, Lans;->k(Landroid/graphics/Rect;)V

    .line 44
    .line 45
    .line 46
    iget-object v2, v0, Lawp;->b:Landroid/graphics/Matrix;

    .line 47
    .line 48
    invoke-virtual {v1, v2}, Lans;->j(Landroid/graphics/Matrix;)V

    .line 49
    .line 50
    .line 51
    iget-object v0, v0, Lawp;->g:Lasz;

    .line 52
    .line 53
    new-instance v2, Laaqb;

    .line 54
    .line 55
    invoke-direct {v2, v0}, Laaqb;-><init>(Lasz;)V

    .line 56
    .line 57
    .line 58
    invoke-interface {p2, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    check-cast v0, Landroid/util/Size;

    .line 63
    .line 64
    if-eqz v0, :cond_0

    .line 65
    .line 66
    invoke-virtual {v2, v0}, Laaqb;->d(Landroid/util/Size;)V

    .line 67
    .line 68
    .line 69
    :cond_0
    invoke-virtual {v2}, Laaqb;->b()Lasz;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    const/4 v2, 0x0

    .line 74
    invoke-virtual {v1, v0, v2}, Lans;->Q(Lasz;Lasz;)V

    .line 75
    .line 76
    .line 77
    iget-boolean v0, p0, Laxx;->e:Z

    .line 78
    .line 79
    if-eqz v0, :cond_1

    .line 80
    .line 81
    invoke-virtual {v1}, Lans;->L()V

    .line 82
    .line 83
    .line 84
    :cond_1
    goto :goto_0

    .line 85
    :cond_2
    return-void
.end method

.method public final h(Lans;)V
    .locals 1

    .line 1
    iget-object v0, p0, Laxx;->c:Ljava/util/Map;

    .line 2
    .line 3
    iget-object p0, p0, Laxx;->g:Laqf;

    .line 4
    .line 5
    invoke-static {p1, p0}, Laxx;->q(Lans;Laqf;)I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    invoke-interface {v0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    check-cast p1, Laxv;

    .line 14
    .line 15
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Laxv;

    .line 20
    .line 21
    iget-object p1, p1, Laxv;->a:Layc;

    .line 22
    .line 23
    iput p0, p1, Layc;->a:I

    .line 24
    .line 25
    return-void
.end method

.method public final i(Lans;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Laxx;->d:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public final j(Lans;)V
    .locals 2

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1}, Laxx;->i(Lans;)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Laxx;->d:Ljava/util/Map;

    .line 11
    .line 12
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-interface {v0, p1, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, p1}, Laxx;->n(Lans;)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0}, Laxx;->e()V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    invoke-static {p1}, Laxx;->a(Lans;)Lard;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    if-eqz v0, :cond_1

    .line 32
    .line 33
    invoke-virtual {p0, p1}, Laxx;->b(Lans;)Lawp;

    .line 34
    .line 35
    .line 36
    move-result-object v1

    .line 37
    invoke-virtual {p0, v1, v0, p1}, Laxx;->d(Lawp;Lard;Lans;)V

    .line 38
    .line 39
    .line 40
    :cond_1
    :goto_0
    return-void
.end method

.method public final k(Lans;)V
    .locals 2

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1}, Laxx;->i(Lans;)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    iget-object v0, p0, Laxx;->d:Ljava/util/Map;

    .line 11
    .line 12
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-interface {v0, p1, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    invoke-virtual {p0, p1}, Laxx;->b(Lans;)Lawp;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    invoke-virtual {p0}, Lawp;->g()V

    .line 22
    .line 23
    .line 24
    :cond_0
    return-void
.end method

.method public final l(Lans;)V
    .locals 2

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0, p1}, Laxx;->i(Lans;)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_1

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Laxx;->n(Lans;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p0}, Laxx;->e()V

    .line 17
    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    invoke-static {p1}, Laxx;->a(Lans;)Lard;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Laxx;->b(Lans;)Lawp;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-virtual {p0, v1, v0, p1}, Laxx;->d(Lawp;Lard;Lans;)V

    .line 31
    .line 32
    .line 33
    :cond_1
    :goto_0
    return-void
.end method

.method public final m(Lans;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final n(Lans;)Z
    .locals 1

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Laxx;->k:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    check-cast p0, Latk;

    .line 11
    .line 12
    const/4 v0, 0x1

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    iget-object p1, p1, Lans;->j:Latk;

    .line 16
    .line 17
    invoke-static {p0}, Laxx;->p(Latk;)I

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    invoke-static {p1}, Laxx;->p(Latk;)I

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-ne p0, p1, :cond_0

    .line 26
    .line 27
    const/4 v0, 0x0

    .line 28
    :cond_0
    return v0
.end method

.method public final o(Lans;Laxq;Laqf;Lawp;IZ)Laxi;
    .locals 13

    .line 1
    move-object/from16 v0, p3

    .line 2
    .line 3
    move-object/from16 v1, p4

    .line 4
    .line 5
    invoke-interface {v0}, Laqf;->a()Laks;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    move/from16 v3, p5

    .line 10
    .line 11
    invoke-interface {v2, v3}, Laks;->d(I)I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    iget-object v3, v1, Lawp;->b:Landroid/graphics/Matrix;

    .line 16
    .line 17
    invoke-static {v3}, Lauk;->k(Landroid/graphics/Matrix;)Z

    .line 18
    .line 19
    .line 20
    move-result v4

    .line 21
    iget-object p0, p0, Laxx;->j:Ljava/util/Map;

    .line 22
    .line 23
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Latk;

    .line 28
    .line 29
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Latk;

    .line 34
    .line 35
    invoke-static {v3}, Lauk;->a(Landroid/graphics/Matrix;)I

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    iget-object v5, v1, Lawp;->d:Landroid/graphics/Rect;

    .line 40
    .line 41
    move/from16 v7, p6

    .line 42
    .line 43
    invoke-virtual {p2, p0, v5, v3, v7}, Laxq;->d(Latk;Landroid/graphics/Rect;IZ)Laxp;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    iget-object v9, p0, Laxp;->a:Landroid/graphics/Rect;

    .line 48
    .line 49
    iget-object p0, p0, Laxp;->b:Landroid/util/Size;

    .line 50
    .line 51
    invoke-static {p1, v0}, Laxx;->q(Lans;Laqf;)I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    iget v1, v1, Lawp;->i:I

    .line 56
    .line 57
    add-int/2addr v1, v3

    .line 58
    sub-int/2addr v1, v2

    .line 59
    invoke-virtual {p1, v0}, Lans;->S(Laqf;)Z

    .line 60
    .line 61
    .line 62
    move-result v0

    .line 63
    xor-int v12, v0, v4

    .line 64
    .line 65
    instance-of v0, p1, Lamx;

    .line 66
    .line 67
    const/4 v2, 0x1

    .line 68
    if-eqz v0, :cond_0

    .line 69
    .line 70
    move v7, v2

    .line 71
    goto :goto_1

    .line 72
    :cond_0
    instance-of v0, p1, Lame;

    .line 73
    .line 74
    if-eqz v0, :cond_1

    .line 75
    .line 76
    const/4 v0, 0x4

    .line 77
    goto :goto_0

    .line 78
    :cond_1
    const/4 v0, 0x2

    .line 79
    :goto_0
    move v7, v0

    .line 80
    :goto_1
    instance-of p1, p1, Lame;

    .line 81
    .line 82
    rem-int/lit16 v1, v1, 0x168

    .line 83
    .line 84
    add-int/lit16 v1, v1, 0x168

    .line 85
    .line 86
    rem-int/lit16 v11, v1, 0x168

    .line 87
    .line 88
    invoke-static {p0, v11}, Lauk;->h(Landroid/util/Size;I)Landroid/util/Size;

    .line 89
    .line 90
    .line 91
    move-result-object v10

    .line 92
    new-instance v5, Laxi;

    .line 93
    .line 94
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 95
    .line 96
    .line 97
    move-result-object v6

    .line 98
    if-eq v2, p1, :cond_2

    .line 99
    .line 100
    const/16 p0, 0x22

    .line 101
    .line 102
    goto :goto_2

    .line 103
    :cond_2
    const/16 p0, 0x100

    .line 104
    .line 105
    :goto_2
    move v8, p0

    .line 106
    invoke-direct/range {v5 .. v12}, Laxi;-><init>(Ljava/util/UUID;IILandroid/graphics/Rect;Landroid/util/Size;IZ)V

    .line 107
    .line 108
    .line 109
    return-object v5
.end method
