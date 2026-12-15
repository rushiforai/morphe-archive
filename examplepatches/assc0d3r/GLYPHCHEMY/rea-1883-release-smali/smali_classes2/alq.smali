.class public final Lalq;
.super Lans;
.source "PG"


# static fields
.field public static final synthetic f:I


# instance fields
.field public final a:Ljava/lang/Object;

.field public b:Lals;

.field public c:Ljava/util/concurrent/Executor;

.field public d:Lall;

.field e:Lasn;

.field private t:Landroid/graphics/Rect;

.field private u:Landroid/graphics/Matrix;

.field private v:Lard;

.field private w:Laso;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    sget-object v0, Lalo;->a:Larm;

    .line 2
    .line 3
    return-void
.end method

.method public constructor <init>(Larm;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1}, Lans;-><init>(Latk;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Ljava/lang/Object;

    .line 5
    .line 6
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lalq;->a:Ljava/lang/Object;

    .line 10
    .line 11
    return-void
.end method

.method private static final q(Larm;Landroid/util/Size;IIJ)Lane;
    .locals 6

    .line 1
    invoke-virtual {p0}, Larm;->G()Lamn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance p2, Lane;

    .line 8
    .line 9
    invoke-virtual {p0}, Larm;->G()Lamn;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 17
    .line 18
    .line 19
    invoke-interface {p0}, Lamn;->a()Lars;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-direct {p2, p0}, Lane;-><init>(Lars;)V

    .line 24
    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    new-instance p0, Lane;

    .line 28
    .line 29
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 34
    .line 35
    .line 36
    move-result v1

    .line 37
    move v2, p2

    .line 38
    move v3, p3

    .line 39
    move-wide v4, p4

    .line 40
    invoke-static/range {v0 .. v5}, Laki;->p(IIIIJ)Lars;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    invoke-direct {p0, p1}, Lane;-><init>(Lars;)V

    .line 45
    .line 46
    .line 47
    move-object p2, p0

    .line 48
    :goto_0
    return-object p2
.end method


# virtual methods
.method public final Z(Laqz;)Lasz;
    .locals 1

    .line 1
    iget-object v0, p0, Lalq;->e:Lasn;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lasn;->g(Laqz;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lalq;->e:Lasn;

    .line 7
    .line 8
    invoke-virtual {v0}, Lasn;->a()Lasu;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-static {v0}, Laakf;->r(Ljava/lang/Object;)Ljava/util/List;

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
    new-instance v0, Laaqb;

    .line 22
    .line 23
    invoke-direct {v0, p0}, Laaqb;-><init>(Lasz;)V

    .line 24
    .line 25
    .line 26
    iput-object p1, v0, Laaqb;->c:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v0}, Laaqb;->b()Lasz;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0
.end method

.method public final a()I
    .locals 0

    .line 1
    iget-object p0, p0, Lans;->j:Latk;

    .line 2
    .line 3
    check-cast p0, Larm;

    .line 4
    .line 5
    invoke-virtual {p0}, Larm;->Q()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method protected final aa(Laqd;Latj;)Latk;
    .locals 0

    .line 1
    iget-object p0, p0, Lalq;->a:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    invoke-interface {p2}, Latj;->b()Latk;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw p1

    .line 12
    :catchall_0
    move-exception p1

    .line 13
    goto :goto_0
.end method

.method protected final b(Lasz;Lasz;)Lasz;
    .locals 1

    .line 1
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    invoke-static {p2}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    const-string p2, "ImageAnalysis"

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    invoke-static {p2, v0}, Lamq;->f(Ljava/lang/String;I)Z

    .line 11
    .line 12
    .line 13
    iget-object p2, p0, Lans;->j:Latk;

    .line 14
    .line 15
    check-cast p2, Larm;

    .line 16
    .line 17
    invoke-virtual {p0}, Lans;->F()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, p2, p1}, Lalq;->n(Larm;Lasz;)Lasn;

    .line 21
    .line 22
    .line 23
    move-result-object p2

    .line 24
    iput-object p2, p0, Lalq;->e:Lasn;

    .line 25
    .line 26
    invoke-virtual {p2}, Lasn;->a()Lasu;

    .line 27
    .line 28
    .line 29
    move-result-object p2

    .line 30
    invoke-static {p2}, Laakf;->r(Ljava/lang/Object;)Ljava/util/List;

    .line 31
    .line 32
    .line 33
    move-result-object p2

    .line 34
    invoke-virtual {p0, p2}, Lans;->P(Ljava/util/List;)V

    .line 35
    .line 36
    .line 37
    return-object p1
.end method

.method public final c(Laqz;)Latj;
    .locals 0

    .line 1
    invoke-static {p1}, Laln;->a(Laqz;)Laln;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final d(ZLato;)Latk;
    .locals 2

    .line 1
    sget-object p0, Lalo;->a:Larm;

    .line 2
    .line 3
    invoke-static {p0}, Lauh;->o(Latk;)Latm;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-interface {p2, v0, v1}, Lato;->a(Latm;I)Laqz;

    .line 9
    .line 10
    .line 11
    move-result-object p2

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    invoke-static {p2, p0}, Lauh;->N(Laqz;Laqz;)Laqz;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    :cond_0
    if-nez p2, :cond_1

    .line 19
    .line 20
    const/4 p0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    invoke-static {p2}, Laln;->a(Laqz;)Laln;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-virtual {p0}, Laln;->c()Larm;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    :goto_0
    return-object p0
.end method

.method public final e()V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lalq;->i()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lalq;->a:Ljava/lang/Object;

    .line 5
    .line 6
    monitor-enter v0

    .line 7
    :try_start_0
    iget-object v1, p0, Lalq;->b:Lals;

    .line 8
    .line 9
    invoke-virtual {v1}, Lals;->g()V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    iput-object v1, p0, Lalq;->b:Lals;

    .line 14
    .line 15
    monitor-exit v0

    .line 16
    return-void

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_0
.end method

.method public final h()Ljava/lang/Boolean;
    .locals 2

    .line 1
    iget-object p0, p0, Lans;->j:Latk;

    .line 2
    .line 3
    check-cast p0, Larm;

    .line 4
    .line 5
    sget-object v0, Larm;->e:Laqw;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-static {p0, v0, v1}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Boolean;

    .line 13
    .line 14
    return-object p0
.end method

.method final i()V
    .locals 2

    .line 1
    invoke-static {}, Laus;->h()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lalq;->w:Laso;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-virtual {v0}, Laso;->b()V

    .line 10
    .line 11
    .line 12
    iput-object v1, p0, Lalq;->w:Laso;

    .line 13
    .line 14
    :cond_0
    iget-object v0, p0, Lalq;->v:Lard;

    .line 15
    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-virtual {v0}, Lard;->d()V

    .line 19
    .line 20
    .line 21
    iput-object v1, p0, Lalq;->v:Lard;

    .line 22
    .line 23
    :cond_1
    return-void
.end method

.method public final j(Landroid/graphics/Matrix;)V
    .locals 2

    .line 1
    invoke-super {p0, p1}, Lans;->j(Landroid/graphics/Matrix;)V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lalq;->a:Ljava/lang/Object;

    .line 5
    .line 6
    monitor-enter v0

    .line 7
    :try_start_0
    iget-object v1, p0, Lalq;->b:Lals;

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    invoke-virtual {v1, p1}, Lals;->k(Landroid/graphics/Matrix;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    iput-object p1, p0, Lalq;->u:Landroid/graphics/Matrix;

    .line 15
    .line 16
    monitor-exit v0

    .line 17
    return-void

    .line 18
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 19
    throw p0

    .line 20
    :catchall_0
    move-exception p0

    .line 21
    goto :goto_0
.end method

.method public final k(Landroid/graphics/Rect;)V
    .locals 2

    .line 1
    iput-object p1, p0, Lans;->m:Landroid/graphics/Rect;

    .line 2
    .line 3
    iget-object v0, p0, Lalq;->a:Ljava/lang/Object;

    .line 4
    .line 5
    monitor-enter v0

    .line 6
    :try_start_0
    iget-object v1, p0, Lalq;->b:Lals;

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v1, p1}, Lals;->l(Landroid/graphics/Rect;)V

    .line 11
    .line 12
    .line 13
    :cond_0
    iput-object p1, p0, Lalq;->t:Landroid/graphics/Rect;

    .line 14
    .line 15
    monitor-exit v0

    .line 16
    return-void

    .line 17
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_0
.end method

.method public final l()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final m()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lans;->j:Latk;

    .line 2
    .line 3
    check-cast p0, Larm;

    .line 4
    .line 5
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Larm;->I(Ljava/lang/Boolean;)Ljava/lang/Boolean;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    return p0
.end method

.method final n(Larm;Lasz;)Lasn;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move-object/from16 v8, p2

    .line 6
    .line 7
    invoke-static {}, Laus;->h()V

    .line 8
    .line 9
    .line 10
    invoke-static {}, Laup;->a()Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v2, v0}, Laus;->k(Lavt;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    .line 17
    move-result-object v9

    .line 18
    invoke-static {v9}, Lbou;->m(Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    iget-object v0, v1, Lans;->j:Latk;

    .line 22
    .line 23
    check-cast v0, Larm;

    .line 24
    .line 25
    invoke-virtual {v0}, Larm;->L()I

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    const/4 v10, 0x1

    .line 30
    if-ne v0, v10, :cond_0

    .line 31
    .line 32
    iget-object v0, v1, Lans;->j:Latk;

    .line 33
    .line 34
    check-cast v0, Larm;

    .line 35
    .line 36
    sget-object v3, Larm;->b:Laqw;

    .line 37
    .line 38
    const/4 v4, 0x6

    .line 39
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    invoke-static {v0, v3, v4}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    check-cast v0, Ljava/lang/Integer;

    .line 48
    .line 49
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    goto :goto_0

    .line 54
    :cond_0
    const/4 v0, 0x4

    .line 55
    :goto_0
    move v5, v0

    .line 56
    iget-object v3, v8, Lasz;->b:Landroid/util/Size;

    .line 57
    .line 58
    invoke-virtual {v1}, Lans;->w()I

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    const/16 v11, 0x22

    .line 63
    .line 64
    if-ne v0, v11, :cond_2

    .line 65
    .line 66
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 67
    .line 68
    const/16 v4, 0x1d

    .line 69
    .line 70
    if-lt v0, v4, :cond_1

    .line 71
    .line 72
    :try_start_0
    invoke-virtual {v1}, Lans;->w()I

    .line 73
    .line 74
    .line 75
    move-result v4

    .line 76
    const-wide/16 v6, 0x100

    .line 77
    .line 78
    invoke-static/range {v2 .. v7}, Lalq;->q(Larm;Landroid/util/Size;IIJ)Lane;

    .line 79
    .line 80
    .line 81
    move-result-object v0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0

    .line 82
    move-object/from16 v2, p1

    .line 83
    .line 84
    goto :goto_2

    .line 85
    :catch_0
    move-exception v0

    .line 86
    const-string v2, "ImageAnalysis"

    .line 87
    .line 88
    const-string v4, "Failed to create ImageReader with USAGE_GPU_SAMPLED_IMAGE, falling back to default usage."

    .line 89
    .line 90
    invoke-static {v2, v4, v0}, Lamq;->e(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 91
    .line 92
    .line 93
    goto :goto_1

    .line 94
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 95
    .line 96
    const-string v1, "OUTPUT_IMAGE_FORMAT_PRIVATE is only supported on Android Q (API 29) or higher."

    .line 97
    .line 98
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 99
    .line 100
    .line 101
    throw v0

    .line 102
    :cond_2
    :goto_1
    :try_start_1
    invoke-virtual {v1}, Lans;->w()I

    .line 103
    .line 104
    .line 105
    move-result v4

    .line 106
    const-wide/16 v6, 0x0

    .line 107
    .line 108
    move-object/from16 v2, p1

    .line 109
    .line 110
    invoke-static/range {v2 .. v7}, Lalq;->q(Larm;Landroid/util/Size;IIJ)Lane;

    .line 111
    .line 112
    .line 113
    move-result-object v0
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_1

    .line 114
    :goto_2
    iget-object v4, v1, Lalq;->a:Ljava/lang/Object;

    .line 115
    .line 116
    monitor-enter v4

    .line 117
    :try_start_2
    monitor-enter v4
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_3

    .line 118
    :try_start_3
    iget-object v5, v1, Lalq;->b:Lals;

    .line 119
    .line 120
    if-eqz v5, :cond_3

    .line 121
    .line 122
    invoke-virtual {v5}, Lals;->g()V

    .line 123
    .line 124
    .line 125
    :cond_3
    iget-object v5, v1, Lans;->j:Latk;

    .line 126
    .line 127
    check-cast v5, Larm;

    .line 128
    .line 129
    invoke-virtual {v5}, Larm;->L()I

    .line 130
    .line 131
    .line 132
    move-result v6

    .line 133
    if-ne v6, v10, :cond_4

    .line 134
    .line 135
    new-instance v5, Lalt;

    .line 136
    .line 137
    invoke-direct {v5}, Lals;-><init>()V

    .line 138
    .line 139
    .line 140
    iput-object v5, v1, Lalq;->b:Lals;

    .line 141
    .line 142
    goto :goto_3

    .line 143
    :cond_4
    new-instance v6, Lalw;

    .line 144
    .line 145
    invoke-static {}, Laup;->a()Ljava/util/concurrent/Executor;

    .line 146
    .line 147
    .line 148
    move-result-object v7

    .line 149
    invoke-static {v5, v7}, Laus;->k(Lavt;Ljava/util/concurrent/Executor;)Ljava/util/concurrent/Executor;

    .line 150
    .line 151
    .line 152
    move-result-object v5

    .line 153
    invoke-direct {v6, v5}, Lalw;-><init>(Ljava/util/concurrent/Executor;)V

    .line 154
    .line 155
    .line 156
    iput-object v6, v1, Lalq;->b:Lals;

    .line 157
    .line 158
    :goto_3
    iget-object v5, v1, Lalq;->b:Lals;

    .line 159
    .line 160
    invoke-virtual {v1}, Lalq;->a()I

    .line 161
    .line 162
    .line 163
    move-result v6

    .line 164
    iput v6, v5, Lals;->b:I

    .line 165
    .line 166
    iget-object v5, v1, Lalq;->b:Lals;

    .line 167
    .line 168
    invoke-virtual {v1}, Lalq;->m()Z

    .line 169
    .line 170
    .line 171
    move-result v6

    .line 172
    iput-boolean v6, v5, Lals;->c:Z

    .line 173
    .line 174
    invoke-virtual {v1}, Lans;->C()Laqf;

    .line 175
    .line 176
    .line 177
    move-result-object v5

    .line 178
    invoke-virtual {v1}, Lalq;->h()Ljava/lang/Boolean;

    .line 179
    .line 180
    .line 181
    move-result-object v6

    .line 182
    const/4 v7, 0x0

    .line 183
    if-eqz v5, :cond_5

    .line 184
    .line 185
    invoke-interface {v5}, Laqf;->d()Laqd;

    .line 186
    .line 187
    .line 188
    move-result-object v11

    .line 189
    invoke-interface {v11}, Laqd;->v()Lya;

    .line 190
    .line 191
    .line 192
    move-result-object v11

    .line 193
    const-class v12, Landroidx/camera/core/internal/compat/quirk/OnePixelShiftQuirk;

    .line 194
    .line 195
    invoke-virtual {v11, v12}, Lya;->m(Ljava/lang/Class;)Z

    .line 196
    .line 197
    .line 198
    move-result v11

    .line 199
    goto :goto_4

    .line 200
    :cond_5
    move v11, v7

    .line 201
    :goto_4
    iget-object v12, v1, Lalq;->b:Lals;

    .line 202
    .line 203
    if-eqz v6, :cond_6

    .line 204
    .line 205
    invoke-virtual {v6}, Ljava/lang/Boolean;->booleanValue()Z

    .line 206
    .line 207
    .line 208
    move-result v11

    .line 209
    :cond_6
    iput-boolean v11, v12, Lals;->d:Z

    .line 210
    .line 211
    if-eqz v5, :cond_7

    .line 212
    .line 213
    iget-object v6, v1, Lalq;->b:Lals;

    .line 214
    .line 215
    invoke-virtual {v1, v5, v7}, Lans;->y(Laqf;Z)I

    .line 216
    .line 217
    .line 218
    move-result v5

    .line 219
    iput v5, v6, Lals;->a:I

    .line 220
    .line 221
    :cond_7
    iget-object v5, v1, Lalq;->t:Landroid/graphics/Rect;

    .line 222
    .line 223
    if-eqz v5, :cond_8

    .line 224
    .line 225
    iget-object v6, v1, Lalq;->b:Lals;

    .line 226
    .line 227
    invoke-virtual {v6, v5}, Lals;->l(Landroid/graphics/Rect;)V

    .line 228
    .line 229
    .line 230
    :cond_8
    iget-object v5, v1, Lalq;->u:Landroid/graphics/Matrix;

    .line 231
    .line 232
    if-eqz v5, :cond_9

    .line 233
    .line 234
    iget-object v6, v1, Lalq;->b:Lals;

    .line 235
    .line 236
    invoke-virtual {v6, v5}, Lals;->k(Landroid/graphics/Matrix;)V

    .line 237
    .line 238
    .line 239
    :cond_9
    iget-object v5, v1, Lalq;->c:Ljava/util/concurrent/Executor;

    .line 240
    .line 241
    if-eqz v5, :cond_a

    .line 242
    .line 243
    iget-object v6, v1, Lalq;->d:Lall;

    .line 244
    .line 245
    if-eqz v6, :cond_a

    .line 246
    .line 247
    iget-object v11, v1, Lalq;->b:Lals;

    .line 248
    .line 249
    invoke-virtual {v11, v5, v6}, Lals;->j(Ljava/util/concurrent/Executor;Lall;)V

    .line 250
    .line 251
    .line 252
    :cond_a
    monitor-exit v4
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 253
    :try_start_4
    iget-object v5, v1, Lalq;->b:Lals;

    .line 254
    .line 255
    monitor-exit v4
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_3

    .line 256
    invoke-virtual {v1}, Lans;->C()Laqf;

    .line 257
    .line 258
    .line 259
    move-result-object v4

    .line 260
    if-eqz v4, :cond_b

    .line 261
    .line 262
    invoke-virtual {v1}, Lans;->C()Laqf;

    .line 263
    .line 264
    .line 265
    move-result-object v4

    .line 266
    invoke-virtual {v1}, Lalq;->m()Z

    .line 267
    .line 268
    .line 269
    move-result v6

    .line 270
    if-eqz v6, :cond_b

    .line 271
    .line 272
    invoke-virtual {v1, v4, v7}, Lans;->y(Laqf;Z)I

    .line 273
    .line 274
    .line 275
    move-result v4

    .line 276
    rem-int/lit16 v4, v4, 0xb4

    .line 277
    .line 278
    if-eqz v4, :cond_b

    .line 279
    .line 280
    move v4, v10

    .line 281
    goto :goto_5

    .line 282
    :cond_b
    move v4, v7

    .line 283
    :goto_5
    if-eqz v4, :cond_c

    .line 284
    .line 285
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 286
    .line 287
    .line 288
    move-result v4

    .line 289
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 290
    .line 291
    .line 292
    move-result v6

    .line 293
    goto :goto_6

    .line 294
    :cond_c
    invoke-virtual {v3}, Landroid/util/Size;->getWidth()I

    .line 295
    .line 296
    .line 297
    move-result v4

    .line 298
    invoke-virtual {v3}, Landroid/util/Size;->getHeight()I

    .line 299
    .line 300
    .line 301
    move-result v6

    .line 302
    :goto_6
    move v11, v4

    .line 303
    move v12, v6

    .line 304
    invoke-virtual {v1}, Lalq;->a()I

    .line 305
    .line 306
    .line 307
    move-result v4

    .line 308
    const/4 v6, 0x2

    .line 309
    const/16 v13, 0x23

    .line 310
    .line 311
    if-ne v4, v6, :cond_d

    .line 312
    .line 313
    move v4, v10

    .line 314
    goto :goto_7

    .line 315
    :cond_d
    move v4, v13

    .line 316
    :goto_7
    invoke-virtual {v1}, Lans;->w()I

    .line 317
    .line 318
    .line 319
    move-result v14

    .line 320
    if-ne v14, v13, :cond_e

    .line 321
    .line 322
    invoke-virtual {v1}, Lalq;->a()I

    .line 323
    .line 324
    .line 325
    move-result v14

    .line 326
    if-ne v14, v6, :cond_e

    .line 327
    .line 328
    move v6, v10

    .line 329
    goto :goto_8

    .line 330
    :cond_e
    move v6, v7

    .line 331
    :goto_8
    invoke-virtual {v1}, Lans;->w()I

    .line 332
    .line 333
    .line 334
    move-result v14

    .line 335
    if-ne v14, v13, :cond_f

    .line 336
    .line 337
    invoke-virtual {v1}, Lalq;->a()I

    .line 338
    .line 339
    .line 340
    move-result v14

    .line 341
    const/4 v15, 0x3

    .line 342
    if-ne v14, v15, :cond_f

    .line 343
    .line 344
    move v14, v10

    .line 345
    goto :goto_9

    .line 346
    :cond_f
    move v14, v7

    .line 347
    :goto_9
    invoke-virtual {v1}, Lans;->w()I

    .line 348
    .line 349
    .line 350
    move-result v15

    .line 351
    if-ne v15, v13, :cond_10

    .line 352
    .line 353
    invoke-virtual {v1}, Lalq;->m()Z

    .line 354
    .line 355
    .line 356
    move-result v13

    .line 357
    if-nez v13, :cond_11

    .line 358
    .line 359
    sget-object v13, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 360
    .line 361
    invoke-virtual {v1}, Lalq;->h()Ljava/lang/Boolean;

    .line 362
    .line 363
    .line 364
    move-result-object v15

    .line 365
    invoke-virtual {v13, v15}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 366
    .line 367
    .line 368
    move-result v13

    .line 369
    if-nez v13, :cond_11

    .line 370
    .line 371
    :cond_10
    move v10, v7

    .line 372
    :cond_11
    const/4 v13, 0x0

    .line 373
    if-nez v6, :cond_13

    .line 374
    .line 375
    if-eqz v10, :cond_12

    .line 376
    .line 377
    if-eqz v14, :cond_13

    .line 378
    .line 379
    :cond_12
    move-object v4, v13

    .line 380
    goto :goto_a

    .line 381
    :cond_13
    new-instance v6, Lane;

    .line 382
    .line 383
    invoke-virtual {v0}, Lane;->c()I

    .line 384
    .line 385
    .line 386
    move-result v14

    .line 387
    const-wide/16 v15, 0x0

    .line 388
    .line 389
    move-object/from16 v17, v13

    .line 390
    .line 391
    move v13, v4

    .line 392
    move-object/from16 v4, v17

    .line 393
    .line 394
    invoke-static/range {v11 .. v16}, Laki;->p(IIIIJ)Lars;

    .line 395
    .line 396
    .line 397
    move-result-object v10

    .line 398
    invoke-direct {v6, v10}, Lane;-><init>(Lars;)V

    .line 399
    .line 400
    .line 401
    move-object v13, v6

    .line 402
    :goto_a
    if-eqz v13, :cond_14

    .line 403
    .line 404
    iget-object v6, v5, Lals;->l:Ljava/lang/Object;

    .line 405
    .line 406
    monitor-enter v6

    .line 407
    :try_start_5
    invoke-virtual {v5}, Lals;->e()V

    .line 408
    .line 409
    .line 410
    iput-object v13, v5, Lals;->e:Lane;

    .line 411
    .line 412
    monitor-exit v6

    .line 413
    goto :goto_c

    .line 414
    :goto_b
    monitor-exit v6
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 415
    throw v0

    .line 416
    :catchall_0
    move-exception v0

    .line 417
    goto :goto_b

    .line 418
    :cond_14
    :goto_c
    iget-object v6, v1, Lalq;->a:Ljava/lang/Object;

    .line 419
    .line 420
    monitor-enter v6

    .line 421
    :try_start_6
    invoke-virtual {v1}, Lans;->C()Laqf;

    .line 422
    .line 423
    .line 424
    move-result-object v10

    .line 425
    if-eqz v10, :cond_15

    .line 426
    .line 427
    iget-object v11, v1, Lalq;->b:Lals;

    .line 428
    .line 429
    invoke-virtual {v1, v10, v7}, Lans;->y(Laqf;Z)I

    .line 430
    .line 431
    .line 432
    move-result v7

    .line 433
    iput v7, v11, Lals;->a:I

    .line 434
    .line 435
    :cond_15
    monitor-exit v6
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 436
    invoke-virtual {v0, v5, v9}, Lane;->j(Larr;Ljava/util/concurrent/Executor;)V

    .line 437
    .line 438
    .line 439
    iget-object v6, v8, Lasz;->b:Landroid/util/Size;

    .line 440
    .line 441
    invoke-static {v2, v6}, Lasn;->b(Latk;Landroid/util/Size;)Lasn;

    .line 442
    .line 443
    .line 444
    move-result-object v2

    .line 445
    iget-object v6, v8, Lasz;->g:Laqz;

    .line 446
    .line 447
    if-eqz v6, :cond_16

    .line 448
    .line 449
    invoke-virtual {v2, v6}, Lasn;->g(Laqz;)V

    .line 450
    .line 451
    .line 452
    :cond_16
    iget-object v6, v1, Lalq;->v:Lard;

    .line 453
    .line 454
    if-eqz v6, :cond_17

    .line 455
    .line 456
    invoke-virtual {v6}, Lard;->d()V

    .line 457
    .line 458
    .line 459
    :cond_17
    new-instance v6, Lart;

    .line 460
    .line 461
    invoke-virtual {v0}, Lane;->e()Landroid/view/Surface;

    .line 462
    .line 463
    .line 464
    move-result-object v7

    .line 465
    invoke-virtual {v1}, Lans;->w()I

    .line 466
    .line 467
    .line 468
    move-result v9

    .line 469
    invoke-direct {v6, v7, v3, v9}, Lart;-><init>(Landroid/view/Surface;Landroid/util/Size;I)V

    .line 470
    .line 471
    .line 472
    iput-object v6, v1, Lalq;->v:Lard;

    .line 473
    .line 474
    invoke-virtual {v6}, Lard;->c()Lycb;

    .line 475
    .line 476
    .line 477
    move-result-object v3

    .line 478
    new-instance v6, Lvq;

    .line 479
    .line 480
    const/4 v7, 0x7

    .line 481
    invoke-direct {v6, v0, v13, v7, v4}, Lvq;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 482
    .line 483
    .line 484
    invoke-static {}, Laus;->a()Ljava/util/concurrent/ScheduledExecutorService;

    .line 485
    .line 486
    .line 487
    move-result-object v0

    .line 488
    invoke-interface {v3, v6, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 489
    .line 490
    .line 491
    iget v0, v8, Lasz;->e:I

    .line 492
    .line 493
    iput v0, v2, Lasn;->g:I

    .line 494
    .line 495
    invoke-virtual {v1, v2, v8}, Lans;->T(Lasn;Lasz;)V

    .line 496
    .line 497
    .line 498
    iget-object v0, v1, Lalq;->v:Lard;

    .line 499
    .line 500
    iget-object v3, v8, Lasz;->d:Lalf;

    .line 501
    .line 502
    iget-object v4, v1, Lans;->o:Ljava/lang/String;

    .line 503
    .line 504
    const/4 v6, -0x1

    .line 505
    invoke-virtual {v2, v0, v3, v4, v6}, Lasn;->j(Lard;Lalf;Ljava/lang/String;I)V

    .line 506
    .line 507
    .line 508
    iget-object v0, v1, Lalq;->w:Laso;

    .line 509
    .line 510
    if-eqz v0, :cond_18

    .line 511
    .line 512
    invoke-virtual {v0}, Laso;->b()V

    .line 513
    .line 514
    .line 515
    :cond_18
    new-instance v0, Laso;

    .line 516
    .line 517
    new-instance v3, Lalj;

    .line 518
    .line 519
    invoke-direct {v3, v1, v5}, Lalj;-><init>(Lalq;Lals;)V

    .line 520
    .line 521
    .line 522
    invoke-direct {v0, v3}, Laso;-><init>(Lasp;)V

    .line 523
    .line 524
    .line 525
    iput-object v0, v1, Lalq;->w:Laso;

    .line 526
    .line 527
    iput-object v0, v2, Lasn;->e:Lasp;

    .line 528
    .line 529
    return-object v2

    .line 530
    :goto_d
    :try_start_7
    monitor-exit v6
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_1

    .line 531
    throw v0

    .line 532
    :catchall_1
    move-exception v0

    .line 533
    goto :goto_d

    .line 534
    :goto_e
    :try_start_8
    monitor-exit v4
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_2

    .line 535
    :try_start_9
    throw v0

    .line 536
    :catchall_2
    move-exception v0

    .line 537
    goto :goto_e

    .line 538
    :goto_f
    monitor-exit v4
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_3

    .line 539
    throw v0

    .line 540
    :catchall_3
    move-exception v0

    .line 541
    goto :goto_f

    .line 542
    :catch_1
    move-exception v0

    .line 543
    invoke-virtual {v1}, Lans;->w()I

    .line 544
    .line 545
    .line 546
    move-result v1

    .line 547
    if-ne v1, v11, :cond_19

    .line 548
    .line 549
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 550
    .line 551
    const-string v2, "Failed to allocate ImageReader for OUTPUT_IMAGE_FORMAT_PRIVATE on the device."

    .line 552
    .line 553
    invoke-direct {v1, v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 554
    .line 555
    .line 556
    throw v1

    .line 557
    :cond_19
    throw v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lans;->G()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    const-string v0, "ImageAnalysis:"

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method
