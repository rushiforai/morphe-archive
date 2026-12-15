.class public final Lavj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lakj;


# instance fields
.field public final a:Laph;

.field public final b:Laph;

.field public final c:Lakr;

.field public final d:Ljava/util/List;

.field public final e:Lapt;

.field public final f:Ljava/lang/Object;

.field private final g:Lato;

.field private final h:Ljava/util/List;

.field private i:Ljava/util/List;

.field private j:Landroid/util/Range;

.field private k:Z

.field private l:Laqz;

.field private m:Laqz;

.field private n:Lans;

.field private o:Laxs;

.field private final p:Lale;

.field private final q:Lale;

.field private final r:Lavp;

.field private final s:Lpd;

.field private final t:Laxn;


# direct methods
.method public constructor <init>(Laqf;Laqf;Lapg;Lapg;Lale;Lale;Lpd;Lavp;Lato;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lavj;->d:Ljava/util/List;

    .line 10
    .line 11
    new-instance v0, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lavj;->h:Ljava/util/List;

    .line 17
    .line 18
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 19
    .line 20
    iput-object v0, p0, Lavj;->i:Ljava/util/List;

    .line 21
    .line 22
    sget-object v0, Lasz;->a:Landroid/util/Range;

    .line 23
    .line 24
    iput-object v0, p0, Lavj;->j:Landroid/util/Range;

    .line 25
    .line 26
    new-instance v0, Ljava/lang/Object;

    .line 27
    .line 28
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    iput-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 32
    .line 33
    const/4 v0, 0x1

    .line 34
    iput-boolean v0, p0, Lavj;->k:Z

    .line 35
    .line 36
    const/4 v0, 0x0

    .line 37
    iput-object v0, p0, Lavj;->l:Laqz;

    .line 38
    .line 39
    iput-object v0, p0, Lavj;->m:Laqz;

    .line 40
    .line 41
    new-instance v1, Laxn;

    .line 42
    .line 43
    invoke-direct {v1}, Laxn;-><init>()V

    .line 44
    .line 45
    .line 46
    iput-object v1, p0, Lavj;->t:Laxn;

    .line 47
    .line 48
    iget-object v1, p3, Lapg;->b:Lapt;

    .line 49
    .line 50
    iput-object v1, p0, Lavj;->e:Lapt;

    .line 51
    .line 52
    new-instance v1, Laph;

    .line 53
    .line 54
    invoke-direct {v1, p1, p3}, Laph;-><init>(Laqf;Lapg;)V

    .line 55
    .line 56
    .line 57
    iput-object v1, p0, Lavj;->a:Laph;

    .line 58
    .line 59
    iget-object p1, v1, Laph;->b:Lape;

    .line 60
    .line 61
    new-instance v1, Lacjv;

    .line 62
    .line 63
    invoke-direct {v1, p0, v0}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 64
    .line 65
    .line 66
    iput-object v1, p1, Lape;->a:Lacjv;

    .line 67
    .line 68
    if-eqz p2, :cond_0

    .line 69
    .line 70
    if-eqz p4, :cond_0

    .line 71
    .line 72
    new-instance p1, Laph;

    .line 73
    .line 74
    invoke-direct {p1, p2, p4}, Laph;-><init>(Laqf;Lapg;)V

    .line 75
    .line 76
    .line 77
    iput-object p1, p0, Lavj;->b:Laph;

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_0
    iput-object v0, p0, Lavj;->b:Laph;

    .line 81
    .line 82
    :goto_0
    iput-object p5, p0, Lavj;->p:Lale;

    .line 83
    .line 84
    iput-object p6, p0, Lavj;->q:Lale;

    .line 85
    .line 86
    iput-object p7, p0, Lavj;->s:Lpd;

    .line 87
    .line 88
    iput-object p9, p0, Lavj;->g:Lato;

    .line 89
    .line 90
    invoke-static {p3, p4}, Laki;->f(Lapg;Lapg;)Lakr;

    .line 91
    .line 92
    .line 93
    move-result-object p1

    .line 94
    iput-object p1, p0, Lavj;->c:Lakr;

    .line 95
    .line 96
    iput-object p8, p0, Lavj;->r:Lavp;

    .line 97
    .line 98
    return-void
.end method

.method public static c(Ljava/util/List;Ljava/util/Collection;Ljava/util/Collection;)Ljava/util/Map;
    .locals 2

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_0

    .line 11
    .line 12
    new-instance v1, Ljava/util/ArrayList;

    .line 13
    .line 14
    invoke-direct {v1, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0, p1}, Lavj;->t(Ljava/util/List;Ljava/util/Collection;)V

    .line 18
    .line 19
    .line 20
    new-instance p0, Ljava/util/ArrayList;

    .line 21
    .line 22
    invoke-direct {p0, p2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 23
    .line 24
    .line 25
    invoke-interface {p0, p1}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 26
    .line 27
    .line 28
    new-instance p1, Ljava/util/ArrayList;

    .line 29
    .line 30
    invoke-direct {p1, v1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 31
    .line 32
    .line 33
    invoke-static {p1, p0}, Lavj;->t(Ljava/util/List;Ljava/util/Collection;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    return-object v0
.end method

.method static n(Ljava/util/Collection;Lato;Lato;Landroid/util/Range;Ljava/util/Map;)Ljava/util/Map;
    .locals 7

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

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
    if-eqz v1, :cond_5

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Lans;

    .line 21
    .line 22
    instance-of v2, v1, Laxs;

    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    if-eqz v2, :cond_1

    .line 26
    .line 27
    move-object v2, v1

    .line 28
    check-cast v2, Laxs;

    .line 29
    .line 30
    new-instance v4, Lamu;

    .line 31
    .line 32
    invoke-direct {v4}, Lamu;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v4}, Lamu;->c()Lamx;

    .line 36
    .line 37
    .line 38
    move-result-object v4

    .line 39
    invoke-virtual {v4, v3, p1}, Lamx;->d(ZLato;)Latk;

    .line 40
    .line 41
    .line 42
    move-result-object v4

    .line 43
    if-nez v4, :cond_0

    .line 44
    .line 45
    const/4 v2, 0x0

    .line 46
    goto :goto_1

    .line 47
    :cond_0
    invoke-static {v4}, Larz;->b(Laqz;)Larz;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    sget-object v5, Lavs;->G:Laqw;

    .line 52
    .line 53
    invoke-virtual {v4, v5}, Larz;->e(Laqw;)V

    .line 54
    .line 55
    .line 56
    invoke-virtual {v2, v4}, Laxs;->c(Laqz;)Latj;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    check-cast v2, Laxt;

    .line 61
    .line 62
    invoke-virtual {v2}, Laxt;->a()Laxu;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    goto :goto_1

    .line 67
    :cond_1
    invoke-virtual {v1, v3, p1}, Lans;->d(ZLato;)Latk;

    .line 68
    .line 69
    .line 70
    move-result-object v2

    .line 71
    :goto_1
    const/4 v4, 0x1

    .line 72
    invoke-virtual {v1, v4, p2}, Lans;->d(ZLato;)Latk;

    .line 73
    .line 74
    .line 75
    move-result-object v4

    .line 76
    invoke-interface {p4, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    move-result-object v5

    .line 80
    check-cast v5, Lbmy;

    .line 81
    .line 82
    if-eqz v4, :cond_2

    .line 83
    .line 84
    invoke-static {v4}, Larz;->b(Laqz;)Larz;

    .line 85
    .line 86
    .line 87
    move-result-object v4

    .line 88
    goto :goto_2

    .line 89
    :cond_2
    invoke-static {}, Larz;->a()Larz;

    .line 90
    .line 91
    .line 92
    move-result-object v4

    .line 93
    :goto_2
    sget-object v6, Latk;->t:Laqw;

    .line 94
    .line 95
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    invoke-virtual {v4, v6, v3}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    sget-object v3, Lasz;->a:Landroid/util/Range;

    .line 103
    .line 104
    invoke-virtual {v3, p3}, Landroid/util/Range;->equals(Ljava/lang/Object;)Z

    .line 105
    .line 106
    .line 107
    move-result v3

    .line 108
    if-nez v3, :cond_3

    .line 109
    .line 110
    sget-object v3, Latk;->u:Laqw;

    .line 111
    .line 112
    sget-object v6, Laqy;->b:Laqy;

    .line 113
    .line 114
    invoke-virtual {v4, v3, v6, p3}, Larz;->d(Laqw;Laqy;Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    sget-object v3, Latk;->v:Laqw;

    .line 118
    .line 119
    sget-object v6, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 120
    .line 121
    invoke-virtual {v4, v3, v6}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    :cond_3
    if-eqz v5, :cond_4

    .line 125
    .line 126
    sget-object v3, Latk;->w:Laqw;

    .line 127
    .line 128
    invoke-virtual {v4, v3, v5}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 129
    .line 130
    .line 131
    :cond_4
    invoke-virtual {v1, v4}, Lans;->c(Laqz;)Latj;

    .line 132
    .line 133
    .line 134
    move-result-object v3

    .line 135
    invoke-interface {v3}, Latj;->b()Latk;

    .line 136
    .line 137
    .line 138
    move-result-object v3

    .line 139
    new-instance v4, Lbxi;

    .line 140
    .line 141
    invoke-direct {v4, v2, v3}, Lbxi;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 142
    .line 143
    .line 144
    invoke-interface {v0, v1, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 145
    .line 146
    .line 147
    goto/16 :goto_0

    .line 148
    .line 149
    :cond_5
    return-object v0
.end method

.method private final q()V
    .locals 2

    .line 1
    iget-object v0, p0, Lavj;->a:Laph;

    .line 2
    .line 3
    iget-object v1, p0, Lavj;->m:Laqz;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Laph;->q(Laqz;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lavj;->b:Laph;

    .line 9
    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Lavj;->m:Laqz;

    .line 13
    .line 14
    invoke-virtual {v0, p0}, Laph;->q(Laqz;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method private final r()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lavj;->e:Lapt;

    .line 5
    .line 6
    invoke-interface {p0}, Lapt;->b()Lasv;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x1

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    const/4 p0, 0x0

    .line 15
    :goto_0
    monitor-exit v0

    .line 16
    return p0

    .line 17
    :goto_1
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    throw p0

    .line 19
    :catchall_0
    move-exception p0

    .line 20
    goto :goto_1
.end method

.method private static s(Ljava/util/Collection;)Z
    .locals 3

    .line 1
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lans;

    .line 16
    .line 17
    instance-of v1, v0, Lame;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v0, v0, Lans;->j:Latk;

    .line 22
    .line 23
    sget-object v1, Larn;->e:Laqw;

    .line 24
    .line 25
    invoke-interface {v0, v1}, Latk;->v(Laqw;)Z

    .line 26
    .line 27
    .line 28
    move-result v2

    .line 29
    if-eqz v2, :cond_0

    .line 30
    .line 31
    invoke-interface {v0, v1}, Latk;->m(Laqw;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Ljava/lang/Integer;

    .line 36
    .line 37
    invoke-static {v0}, Lbou;->m(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    const/4 v1, 0x2

    .line 45
    if-ne v0, v1, :cond_0

    .line 46
    .line 47
    const/4 p0, 0x1

    .line 48
    goto :goto_1

    .line 49
    :cond_0
    goto :goto_0

    .line 50
    :cond_1
    const/4 p0, 0x0

    .line 51
    :goto_1
    return p0
.end method

.method private static t(Ljava/util/List;Ljava/util/Collection;)V
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lans;

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    if-nez v1, :cond_0

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Lakm;

    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    throw p0

    .line 36
    :cond_1
    return-void
.end method

.method private final u()V
    .locals 1

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-object p0, p0, Lavj;->s:Lpd;

    .line 5
    .line 6
    invoke-virtual {p0}, Lpd;->b()V

    .line 7
    .line 8
    .line 9
    monitor-exit v0

    .line 10
    return-void

    .line 11
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 12
    throw p0

    .line 13
    :catchall_0
    move-exception p0

    .line 14
    goto :goto_0
.end method

.method private final v()V
    .locals 1

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    invoke-direct {p0}, Lavj;->q()V

    .line 5
    .line 6
    .line 7
    iget-object p0, p0, Lavj;->a:Laph;

    .line 8
    .line 9
    invoke-virtual {p0}, Laph;->u()Lycb;

    .line 10
    .line 11
    .line 12
    monitor-exit v0

    .line 13
    return-void

    .line 14
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    throw p0

    .line 16
    :catchall_0
    move-exception p0

    .line 17
    goto :goto_0
.end method


# virtual methods
.method public final a()Laks;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b()Ljava/util/List;
    .locals 2

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    new-instance v1, Ljava/util/ArrayList;

    .line 5
    .line 6
    iget-object p0, p0, Lavj;->d:Ljava/util/List;

    .line 7
    .line 8
    invoke-direct {v1, p0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 9
    .line 10
    .line 11
    monitor-exit v0

    .line 12
    return-object v1

    .line 13
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    throw p0

    .line 15
    :catchall_0
    move-exception p0

    .line 16
    goto :goto_0
.end method

.method public final d(Lavf;)V
    .locals 14

    .line 1
    iget-object v0, p1, Lavf;->i:Lavo;

    .line 2
    .line 3
    iget-object v0, v0, Lavo;->a:Ljava/util/Map;

    .line 4
    .line 5
    iget-object v1, p0, Lavj;->f:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v2, p1, Lavf;->b:Ljava/util/Collection;

    .line 8
    .line 9
    monitor-enter v1

    .line 10
    :try_start_0
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v3

    .line 18
    if-eqz v3, :cond_1

    .line 19
    .line 20
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    check-cast v3, Lans;

    .line 25
    .line 26
    iget-object v4, p0, Lavj;->a:Laph;

    .line 27
    .line 28
    iget-object v4, v4, Laph;->a:Lapg;

    .line 29
    .line 30
    invoke-interface {v4}, Laqd;->e()Landroid/graphics/Rect;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    invoke-interface {v0, v3}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    check-cast v5, Lasz;

    .line 39
    .line 40
    invoke-static {v5}, Lbou;->m(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    iget-object v5, v5, Lasz;->b:Landroid/util/Size;

    .line 44
    .line 45
    invoke-virtual {v4}, Landroid/graphics/Rect;->width()I

    .line 46
    .line 47
    .line 48
    move-result v6

    .line 49
    const/4 v7, 0x0

    .line 50
    if-lez v6, :cond_0

    .line 51
    .line 52
    invoke-virtual {v4}, Landroid/graphics/Rect;->height()I

    .line 53
    .line 54
    .line 55
    move-result v6

    .line 56
    if-lez v6, :cond_0

    .line 57
    .line 58
    const/4 v7, 0x1

    .line 59
    :cond_0
    const-string v6, "Cannot compute viewport crop rects zero sized sensor rect."

    .line 60
    .line 61
    invoke-static {v7, v6}, Lbou;->h(ZLjava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    new-instance v6, Landroid/graphics/RectF;

    .line 65
    .line 66
    invoke-direct {v6, v4}, Landroid/graphics/RectF;-><init>(Landroid/graphics/Rect;)V

    .line 67
    .line 68
    .line 69
    new-instance v4, Landroid/graphics/Matrix;

    .line 70
    .line 71
    invoke-direct {v4}, Landroid/graphics/Matrix;-><init>()V

    .line 72
    .line 73
    .line 74
    new-instance v7, Landroid/graphics/RectF;

    .line 75
    .line 76
    invoke-virtual {v5}, Landroid/util/Size;->getWidth()I

    .line 77
    .line 78
    .line 79
    move-result v8

    .line 80
    int-to-float v8, v8

    .line 81
    invoke-virtual {v5}, Landroid/util/Size;->getHeight()I

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    int-to-float v5, v5

    .line 86
    const/4 v9, 0x0

    .line 87
    invoke-direct {v7, v9, v9, v8, v5}, Landroid/graphics/RectF;-><init>(FFFF)V

    .line 88
    .line 89
    .line 90
    sget-object v5, Landroid/graphics/Matrix$ScaleToFit;->CENTER:Landroid/graphics/Matrix$ScaleToFit;

    .line 91
    .line 92
    invoke-virtual {v4, v7, v6, v5}, Landroid/graphics/Matrix;->setRectToRect(Landroid/graphics/RectF;Landroid/graphics/RectF;Landroid/graphics/Matrix$ScaleToFit;)Z

    .line 93
    .line 94
    .line 95
    invoke-virtual {v4, v4}, Landroid/graphics/Matrix;->invert(Landroid/graphics/Matrix;)Z

    .line 96
    .line 97
    .line 98
    invoke-virtual {v3, v4}, Lans;->j(Landroid/graphics/Matrix;)V

    .line 99
    .line 100
    .line 101
    goto :goto_0

    .line 102
    :cond_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 103
    iget-object v0, p0, Lavj;->i:Ljava/util/List;

    .line 104
    .line 105
    iget-object v1, p1, Lavf;->b:Ljava/util/Collection;

    .line 106
    .line 107
    iget-object v2, p1, Lavf;->a:Ljava/util/Collection;

    .line 108
    .line 109
    invoke-static {v0, v1, v2}, Lavj;->c(Ljava/util/List;Ljava/util/Collection;Ljava/util/Collection;)Ljava/util/Map;

    .line 110
    .line 111
    .line 112
    move-result-object v3

    .line 113
    new-instance v4, Ljava/util/LinkedHashSet;

    .line 114
    .line 115
    invoke-direct {v4, v1}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V

    .line 116
    .line 117
    .line 118
    invoke-interface {v4, v2}, Ljava/util/Set;->addAll(Ljava/util/Collection;)Z

    .line 119
    .line 120
    .line 121
    invoke-interface {v4}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 122
    .line 123
    .line 124
    move-result-object v4

    .line 125
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 126
    .line 127
    .line 128
    move-result v5

    .line 129
    const/4 v6, 0x0

    .line 130
    if-eqz v5, :cond_3

    .line 131
    .line 132
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object v5

    .line 136
    check-cast v5, Lans;

    .line 137
    .line 138
    invoke-interface {v3, v5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v5

    .line 142
    check-cast v5, Lakm;

    .line 143
    .line 144
    if-nez v5, :cond_2

    .line 145
    .line 146
    goto :goto_1

    .line 147
    :cond_2
    throw v6

    .line 148
    :cond_3
    new-instance v4, Ljava/util/ArrayList;

    .line 149
    .line 150
    invoke-direct {v4, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 151
    .line 152
    .line 153
    invoke-interface {v3}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 154
    .line 155
    .line 156
    move-result-object v0

    .line 157
    invoke-interface {v4, v0}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 158
    .line 159
    .line 160
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    if-nez v0, :cond_4

    .line 165
    .line 166
    const-string v0, "Unused effects: "

    .line 167
    .line 168
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    invoke-virtual {v4}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 172
    .line 173
    .line 174
    move-result-object v3

    .line 175
    invoke-virtual {v0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    const-string v3, "CameraUseCaseAdapter"

    .line 180
    .line 181
    invoke-static {v3, v0}, Lamq;->d(Ljava/lang/String;Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    :cond_4
    iget-object v0, p0, Lavj;->d:Ljava/util/List;

    .line 185
    .line 186
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 187
    .line 188
    .line 189
    move-result-object v3

    .line 190
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 191
    .line 192
    .line 193
    move-result v4

    .line 194
    if-eqz v4, :cond_5

    .line 195
    .line 196
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v4

    .line 200
    check-cast v4, Lans;

    .line 201
    .line 202
    invoke-interface {v2, v4}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    goto :goto_2

    .line 206
    :cond_5
    iget-object v3, p1, Lavf;->e:Ljava/util/List;

    .line 207
    .line 208
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 209
    .line 210
    .line 211
    move-result-object v4

    .line 212
    :goto_3
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    if-eqz v5, :cond_6

    .line 217
    .line 218
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v5

    .line 222
    check-cast v5, Lans;

    .line 223
    .line 224
    iget-object v7, p0, Lavj;->a:Laph;

    .line 225
    .line 226
    invoke-virtual {v5, v7}, Lans;->O(Laqf;)V

    .line 227
    .line 228
    .line 229
    goto :goto_3

    .line 230
    :cond_6
    iget-object v4, p0, Lavj;->a:Laph;

    .line 231
    .line 232
    invoke-virtual {v4, v3}, Laph;->h(Ljava/util/Collection;)V

    .line 233
    .line 234
    .line 235
    iget-object v5, p0, Lavj;->b:Laph;

    .line 236
    .line 237
    if-eqz v5, :cond_8

    .line 238
    .line 239
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 240
    .line 241
    .line 242
    move-result-object v7

    .line 243
    :goto_4
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 244
    .line 245
    .line 246
    move-result v8

    .line 247
    if-eqz v8, :cond_7

    .line 248
    .line 249
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 250
    .line 251
    .line 252
    move-result-object v8

    .line 253
    check-cast v8, Lans;

    .line 254
    .line 255
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 256
    .line 257
    .line 258
    move-result-object v9

    .line 259
    check-cast v9, Laqf;

    .line 260
    .line 261
    invoke-virtual {v8, v9}, Lans;->O(Laqf;)V

    .line 262
    .line 263
    .line 264
    goto :goto_4

    .line 265
    :cond_7
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 266
    .line 267
    .line 268
    move-result-object v7

    .line 269
    check-cast v7, Laph;

    .line 270
    .line 271
    invoke-virtual {v7, v3}, Laph;->h(Ljava/util/Collection;)V

    .line 272
    .line 273
    .line 274
    :cond_8
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 275
    .line 276
    .line 277
    move-result v7

    .line 278
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 279
    .line 280
    .line 281
    move-result v8

    .line 282
    if-eqz v8, :cond_9

    .line 283
    .line 284
    iput-object v6, p0, Lavj;->m:Laqz;

    .line 285
    .line 286
    iget-boolean v8, p0, Lavj;->k:Z

    .line 287
    .line 288
    if-eqz v8, :cond_9

    .line 289
    .line 290
    if-nez v7, :cond_9

    .line 291
    .line 292
    invoke-direct {p0}, Lavj;->q()V

    .line 293
    .line 294
    .line 295
    invoke-direct {p0}, Lavj;->v()V

    .line 296
    .line 297
    .line 298
    :cond_9
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 299
    .line 300
    .line 301
    move-result v3

    .line 302
    if-eqz v3, :cond_c

    .line 303
    .line 304
    iget-object v3, p1, Lavf;->d:Ljava/util/List;

    .line 305
    .line 306
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 307
    .line 308
    .line 309
    move-result-object v3

    .line 310
    :goto_5
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 311
    .line 312
    .line 313
    move-result v7

    .line 314
    if-eqz v7, :cond_c

    .line 315
    .line 316
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 317
    .line 318
    .line 319
    move-result-object v7

    .line 320
    check-cast v7, Lans;

    .line 321
    .line 322
    iget-object v8, p1, Lavf;->i:Lavo;

    .line 323
    .line 324
    iget-object v8, v8, Lavo;->a:Ljava/util/Map;

    .line 325
    .line 326
    invoke-interface {v8, v7}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 327
    .line 328
    .line 329
    move-result v9

    .line 330
    if-eqz v9, :cond_b

    .line 331
    .line 332
    invoke-interface {v8, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object v8

    .line 336
    check-cast v8, Lasz;

    .line 337
    .line 338
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 339
    .line 340
    .line 341
    move-result-object v9

    .line 342
    check-cast v9, Lasz;

    .line 343
    .line 344
    iget-object v9, v9, Lasz;->g:Laqz;

    .line 345
    .line 346
    if-eqz v9, :cond_b

    .line 347
    .line 348
    iget-object v10, v7, Lans;->q:Lasu;

    .line 349
    .line 350
    iget-object v8, v8, Lasz;->g:Laqz;

    .line 351
    .line 352
    invoke-virtual {v10}, Lasu;->d()Laqz;

    .line 353
    .line 354
    .line 355
    move-result-object v11

    .line 356
    invoke-static {v8}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 357
    .line 358
    .line 359
    move-result-object v12

    .line 360
    check-cast v12, Laqz;

    .line 361
    .line 362
    invoke-interface {v12}, Laqz;->t()Ljava/util/Set;

    .line 363
    .line 364
    .line 365
    move-result-object v12

    .line 366
    invoke-interface {v12}, Ljava/util/Set;->size()I

    .line 367
    .line 368
    .line 369
    move-result v12

    .line 370
    invoke-virtual {v10}, Lasu;->d()Laqz;

    .line 371
    .line 372
    .line 373
    move-result-object v10

    .line 374
    invoke-interface {v10}, Laqz;->t()Ljava/util/Set;

    .line 375
    .line 376
    .line 377
    move-result-object v10

    .line 378
    invoke-interface {v10}, Ljava/util/Set;->size()I

    .line 379
    .line 380
    .line 381
    move-result v10

    .line 382
    if-ne v12, v10, :cond_a

    .line 383
    .line 384
    invoke-static {v8}, Lauh;->H(Lask;)Ljava/util/Set;

    .line 385
    .line 386
    .line 387
    move-result-object v10

    .line 388
    invoke-interface {v10}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 389
    .line 390
    .line 391
    move-result-object v10

    .line 392
    :goto_6
    invoke-interface {v10}, Ljava/util/Iterator;->hasNext()Z

    .line 393
    .line 394
    .line 395
    move-result v12

    .line 396
    if-eqz v12, :cond_b

    .line 397
    .line 398
    invoke-interface {v10}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 399
    .line 400
    .line 401
    move-result-object v12

    .line 402
    check-cast v12, Laqw;

    .line 403
    .line 404
    invoke-interface {v11, v12}, Laqz;->v(Laqw;)Z

    .line 405
    .line 406
    .line 407
    move-result v13

    .line 408
    if-eqz v13, :cond_a

    .line 409
    .line 410
    invoke-interface {v11, v12}, Laqz;->m(Laqw;)Ljava/lang/Object;

    .line 411
    .line 412
    .line 413
    move-result-object v13

    .line 414
    invoke-static {v8, v12}, Lauh;->D(Lask;Laqw;)Ljava/lang/Object;

    .line 415
    .line 416
    .line 417
    move-result-object v12

    .line 418
    invoke-static {v13, v12}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 419
    .line 420
    .line 421
    move-result v12

    .line 422
    if-eqz v12, :cond_a

    .line 423
    .line 424
    goto :goto_6

    .line 425
    :cond_a
    invoke-virtual {v7, v9}, Lans;->Z(Laqz;)Lasz;

    .line 426
    .line 427
    .line 428
    move-result-object v8

    .line 429
    iput-object v8, v7, Lans;->k:Lasz;

    .line 430
    .line 431
    iget-boolean v8, p0, Lavj;->k:Z

    .line 432
    .line 433
    if-eqz v8, :cond_b

    .line 434
    .line 435
    invoke-virtual {v4, v7}, Laph;->m(Lans;)V

    .line 436
    .line 437
    .line 438
    if-eqz v5, :cond_b

    .line 439
    .line 440
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 441
    .line 442
    .line 443
    move-result-object v8

    .line 444
    check-cast v8, Laph;

    .line 445
    .line 446
    invoke-virtual {v8, v7}, Laph;->m(Lans;)V

    .line 447
    .line 448
    .line 449
    :cond_b
    goto/16 :goto_5

    .line 450
    .line 451
    :cond_c
    iget-object v3, p1, Lavf;->c:Ljava/util/List;

    .line 452
    .line 453
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 454
    .line 455
    .line 456
    move-result-object v7

    .line 457
    :goto_7
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 458
    .line 459
    .line 460
    move-result v8

    .line 461
    if-eqz v8, :cond_e

    .line 462
    .line 463
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 464
    .line 465
    .line 466
    move-result-object v8

    .line 467
    check-cast v8, Lans;

    .line 468
    .line 469
    iget-object v9, p1, Lavf;->h:Ljava/util/Map;

    .line 470
    .line 471
    invoke-interface {v9, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 472
    .line 473
    .line 474
    move-result-object v9

    .line 475
    check-cast v9, Lbxi;

    .line 476
    .line 477
    invoke-static {v9}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 478
    .line 479
    .line 480
    move-result-object v9

    .line 481
    check-cast v9, Lbxi;

    .line 482
    .line 483
    if-eqz v5, :cond_d

    .line 484
    .line 485
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 486
    .line 487
    .line 488
    move-result-object v10

    .line 489
    check-cast v10, Laqf;

    .line 490
    .line 491
    iget-object v11, v9, Lbxi;->b:Ljava/lang/Object;

    .line 492
    .line 493
    iget-object v9, v9, Lbxi;->a:Ljava/lang/Object;

    .line 494
    .line 495
    invoke-virtual {v8, v4, v10, v11, v9}, Lans;->I(Laqf;Laqf;Latk;Latk;)V

    .line 496
    .line 497
    .line 498
    iget-object v9, p1, Lavf;->i:Lavo;

    .line 499
    .line 500
    iget-object v9, v9, Lavo;->a:Ljava/util/Map;

    .line 501
    .line 502
    invoke-interface {v9, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 503
    .line 504
    .line 505
    move-result-object v9

    .line 506
    check-cast v9, Lasz;

    .line 507
    .line 508
    invoke-static {v9}, Lbou;->m(Ljava/lang/Object;)V

    .line 509
    .line 510
    .line 511
    iget-object v10, p1, Lavf;->j:Lavo;

    .line 512
    .line 513
    invoke-static {v10}, Lbou;->m(Ljava/lang/Object;)V

    .line 514
    .line 515
    .line 516
    iget-object v10, v10, Lavo;->a:Ljava/util/Map;

    .line 517
    .line 518
    invoke-interface {v10, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 519
    .line 520
    .line 521
    move-result-object v10

    .line 522
    check-cast v10, Lasz;

    .line 523
    .line 524
    invoke-virtual {v8, v9, v10}, Lans;->Q(Lasz;Lasz;)V

    .line 525
    .line 526
    .line 527
    goto :goto_8

    .line 528
    :cond_d
    iget-object v10, v9, Lbxi;->b:Ljava/lang/Object;

    .line 529
    .line 530
    iget-object v9, v9, Lbxi;->a:Ljava/lang/Object;

    .line 531
    .line 532
    invoke-virtual {v8, v4, v6, v10, v9}, Lans;->I(Laqf;Laqf;Latk;Latk;)V

    .line 533
    .line 534
    .line 535
    iget-object v9, p1, Lavf;->i:Lavo;

    .line 536
    .line 537
    iget-object v9, v9, Lavo;->a:Ljava/util/Map;

    .line 538
    .line 539
    invoke-interface {v9, v8}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 540
    .line 541
    .line 542
    move-result-object v9

    .line 543
    check-cast v9, Lasz;

    .line 544
    .line 545
    invoke-static {v9}, Lbou;->m(Ljava/lang/Object;)V

    .line 546
    .line 547
    .line 548
    invoke-virtual {v8, v9, v6}, Lans;->Q(Lasz;Lasz;)V

    .line 549
    .line 550
    .line 551
    :goto_8
    goto :goto_7

    .line 552
    :cond_e
    iget-boolean v6, p0, Lavj;->k:Z

    .line 553
    .line 554
    if-eqz v6, :cond_10

    .line 555
    .line 556
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 557
    .line 558
    .line 559
    move-result v6

    .line 560
    if-nez v6, :cond_f

    .line 561
    .line 562
    invoke-direct {p0}, Lavj;->v()V

    .line 563
    .line 564
    .line 565
    :cond_f
    invoke-virtual {v4, v3}, Laph;->g(Ljava/util/Collection;)V

    .line 566
    .line 567
    .line 568
    if-eqz v5, :cond_10

    .line 569
    .line 570
    invoke-static {v5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 571
    .line 572
    .line 573
    move-result-object v4

    .line 574
    check-cast v4, Laph;

    .line 575
    .line 576
    invoke-virtual {v4, v3}, Laph;->g(Ljava/util/Collection;)V

    .line 577
    .line 578
    .line 579
    :cond_10
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 580
    .line 581
    .line 582
    move-result-object v3

    .line 583
    :goto_9
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 584
    .line 585
    .line 586
    move-result v4

    .line 587
    if-eqz v4, :cond_11

    .line 588
    .line 589
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 590
    .line 591
    .line 592
    move-result-object v4

    .line 593
    check-cast v4, Lans;

    .line 594
    .line 595
    invoke-virtual {v4}, Lans;->L()V

    .line 596
    .line 597
    .line 598
    goto :goto_9

    .line 599
    :cond_11
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 600
    .line 601
    .line 602
    invoke-interface {v0, v2}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 603
    .line 604
    .line 605
    iget-object v0, p0, Lavj;->h:Ljava/util/List;

    .line 606
    .line 607
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 608
    .line 609
    .line 610
    invoke-interface {v0, v1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 611
    .line 612
    .line 613
    iget-object v0, p1, Lavf;->g:Lans;

    .line 614
    .line 615
    iput-object v0, p0, Lavj;->n:Lans;

    .line 616
    .line 617
    iget-object p1, p1, Lavf;->f:Laxs;

    .line 618
    .line 619
    iput-object p1, p0, Lavj;->o:Laxs;

    .line 620
    .line 621
    return-void

    .line 622
    :goto_a
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 623
    throw p0

    .line 624
    :catchall_0
    move-exception p0

    .line 625
    goto :goto_a
.end method

.method public final e()V
    .locals 4

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lavj;->k:Z

    .line 5
    .line 6
    if-nez v1, :cond_5

    .line 7
    .line 8
    iget-object v1, p0, Lavj;->h:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_1

    .line 15
    .line 16
    iget-object v2, p0, Lavj;->a:Laph;

    .line 17
    .line 18
    iget-object v3, p0, Lavj;->e:Lapt;

    .line 19
    .line 20
    invoke-virtual {v2, v3}, Laph;->o(Lapt;)V

    .line 21
    .line 22
    .line 23
    iget-object v2, p0, Lavj;->b:Laph;

    .line 24
    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    invoke-virtual {v2, v3}, Laph;->o(Lapt;)V

    .line 28
    .line 29
    .line 30
    :cond_0
    invoke-direct {p0}, Lavj;->v()V

    .line 31
    .line 32
    .line 33
    :cond_1
    iget-object v2, p0, Lavj;->a:Laph;

    .line 34
    .line 35
    invoke-virtual {v2, v1}, Laph;->g(Ljava/util/Collection;)V

    .line 36
    .line 37
    .line 38
    iget-object v3, p0, Lavj;->b:Laph;

    .line 39
    .line 40
    if-eqz v3, :cond_2

    .line 41
    .line 42
    invoke-virtual {v3, v1}, Laph;->g(Ljava/util/Collection;)V

    .line 43
    .line 44
    .line 45
    :cond_2
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 46
    :try_start_1
    iget-object v1, p0, Lavj;->l:Laqz;

    .line 47
    .line 48
    if-eqz v1, :cond_3

    .line 49
    .line 50
    iget-object v2, v2, Laph;->b:Lape;

    .line 51
    .line 52
    invoke-interface {v2, v1}, Lapz;->d(Laqz;)V

    .line 53
    .line 54
    .line 55
    :cond_3
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 56
    :try_start_2
    iget-object v1, p0, Lavj;->h:Ljava/util/List;

    .line 57
    .line 58
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-eqz v2, :cond_4

    .line 67
    .line 68
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v2

    .line 72
    check-cast v2, Lans;

    .line 73
    .line 74
    invoke-virtual {v2}, Lans;->L()V

    .line 75
    .line 76
    .line 77
    goto :goto_0

    .line 78
    :cond_4
    const/4 v1, 0x1

    .line 79
    iput-boolean v1, p0, Lavj;->k:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 80
    .line 81
    goto :goto_2

    .line 82
    :goto_1
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 83
    :try_start_4
    throw p0

    .line 84
    :catchall_0
    move-exception p0

    .line 85
    goto :goto_1

    .line 86
    :cond_5
    :goto_2
    monitor-exit v0

    .line 87
    return-void

    .line 88
    :goto_3
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 89
    throw p0

    .line 90
    :catchall_1
    move-exception p0

    .line 91
    goto :goto_3
.end method

.method public final f()V
    .locals 5

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lavj;->k:Z

    .line 5
    .line 6
    if-eqz v1, :cond_1

    .line 7
    .line 8
    iget-object v1, p0, Lavj;->a:Laph;

    .line 9
    .line 10
    new-instance v2, Ljava/util/ArrayList;

    .line 11
    .line 12
    iget-object v3, p0, Lavj;->h:Ljava/util/List;

    .line 13
    .line 14
    invoke-direct {v2, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v1, v2}, Laph;->h(Ljava/util/Collection;)V

    .line 18
    .line 19
    .line 20
    iget-object v2, p0, Lavj;->b:Laph;

    .line 21
    .line 22
    if-eqz v2, :cond_0

    .line 23
    .line 24
    new-instance v4, Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-direct {v4, v3}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2, v4}, Laph;->h(Ljava/util/Collection;)V

    .line 30
    .line 31
    .line 32
    :cond_0
    monitor-enter v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 33
    :try_start_1
    iget-object v1, v1, Laph;->b:Lape;

    .line 34
    .line 35
    invoke-interface {v1}, Lapz;->a()Laqz;

    .line 36
    .line 37
    .line 38
    move-result-object v2

    .line 39
    iput-object v2, p0, Lavj;->l:Laqz;

    .line 40
    .line 41
    invoke-interface {v1}, Lapz;->e()V

    .line 42
    .line 43
    .line 44
    monitor-exit v0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 45
    const/4 v1, 0x0

    .line 46
    :try_start_2
    iput-boolean v1, p0, Lavj;->k:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 47
    .line 48
    goto :goto_1

    .line 49
    :goto_0
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 50
    :try_start_4
    throw p0

    .line 51
    :catchall_0
    move-exception p0

    .line 52
    goto :goto_0

    .line 53
    :cond_1
    :goto_1
    monitor-exit v0

    .line 54
    return-void

    .line 55
    :goto_2
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 56
    throw p0

    .line 57
    :catchall_1
    move-exception p0

    .line 58
    goto :goto_2
.end method

.method public final g(Z)V
    .locals 0

    .line 1
    iget-object p0, p0, Lavj;->a:Laph;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Laph;->n(Z)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final h(Ljava/util/List;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lavj;->i:Ljava/util/List;

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    throw p0

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    goto :goto_0
.end method

.method public final i(Landroid/util/Range;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lavj;->j:Landroid/util/Range;

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    throw p0

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    goto :goto_0
.end method

.method public final j(Laqz;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iput-object p1, p0, Lavj;->m:Laqz;

    .line 5
    .line 6
    monitor-exit v0

    .line 7
    return-void

    .line 8
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 9
    throw p0

    .line 10
    :catchall_0
    move-exception p0

    .line 11
    goto :goto_0
.end method

.method public final k()Z
    .locals 2

    .line 1
    iget-object v0, p0, Lavj;->a:Laph;

    .line 2
    .line 3
    invoke-virtual {v0}, Laph;->t()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez v0, :cond_1

    .line 9
    .line 10
    iget-object p0, p0, Lavj;->b:Laph;

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Laph;->t()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_1

    .line 20
    .line 21
    :cond_0
    move v1, v0

    .line 22
    :cond_1
    return v1
.end method

.method public final l(Ljava/util/Collection;Z)Lavf;
    .locals 27

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p1

    .line 4
    .line 5
    move/from16 v3, p2

    .line 6
    .line 7
    invoke-direct {v1}, Lavj;->r()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v5, 0x1

    .line 12
    if-eqz v0, :cond_3

    .line 13
    .line 14
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v6

    .line 22
    if-eqz v6, :cond_2

    .line 23
    .line 24
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v6

    .line 28
    check-cast v6, Lans;

    .line 29
    .line 30
    iget-object v6, v6, Lans;->j:Latk;

    .line 31
    .line 32
    invoke-interface {v6}, Latk;->g()Lalf;

    .line 33
    .line 34
    .line 35
    move-result-object v6

    .line 36
    iget v7, v6, Lalf;->j:I

    .line 37
    .line 38
    iget v6, v6, Lalf;->i:I

    .line 39
    .line 40
    if-eq v6, v5, :cond_0

    .line 41
    .line 42
    if-eqz v6, :cond_0

    .line 43
    .line 44
    move v6, v5

    .line 45
    goto :goto_1

    .line 46
    :cond_0
    const/4 v6, 0x0

    .line 47
    :goto_1
    const/16 v8, 0xa

    .line 48
    .line 49
    if-eq v7, v8, :cond_1

    .line 50
    .line 51
    if-nez v6, :cond_1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 55
    .line 56
    const-string v1, "Extensions are only supported for use with standard dynamic range."

    .line 57
    .line 58
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw v0

    .line 62
    :cond_2
    invoke-static {v2}, Lavj;->s(Ljava/util/Collection;)Z

    .line 63
    .line 64
    .line 65
    move-result v0

    .line 66
    if-eqz v0, :cond_3

    .line 67
    .line 68
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 69
    .line 70
    const-string v1, "Extensions are not supported for use with Raw image capture."

    .line 71
    .line 72
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 73
    .line 74
    .line 75
    throw v0

    .line 76
    :cond_3
    iget-object v6, v1, Lavj;->f:Ljava/lang/Object;

    .line 77
    .line 78
    monitor-enter v6

    .line 79
    :try_start_0
    iget-object v0, v1, Lavj;->i:Ljava/util/List;

    .line 80
    .line 81
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-nez v0, :cond_7

    .line 86
    .line 87
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 88
    .line 89
    .line 90
    move-result-object v0

    .line 91
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 92
    .line 93
    .line 94
    move-result v7

    .line 95
    if-eqz v7, :cond_5

    .line 96
    .line 97
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 98
    .line 99
    .line 100
    move-result-object v7

    .line 101
    check-cast v7, Lans;

    .line 102
    .line 103
    instance-of v8, v7, Lame;

    .line 104
    .line 105
    if-eqz v8, :cond_4

    .line 106
    .line 107
    iget-object v7, v7, Lans;->j:Latk;

    .line 108
    .line 109
    sget-object v8, Larn;->e:Laqw;

    .line 110
    .line 111
    invoke-interface {v7, v8}, Latk;->v(Laqw;)Z

    .line 112
    .line 113
    .line 114
    move-result v9

    .line 115
    if-eqz v9, :cond_4

    .line 116
    .line 117
    invoke-interface {v7, v8}, Latk;->m(Laqw;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object v7

    .line 121
    check-cast v7, Ljava/lang/Integer;

    .line 122
    .line 123
    invoke-static {v7}, Lbou;->m(Ljava/lang/Object;)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 127
    .line 128
    .line 129
    move-result v7

    .line 130
    if-eq v7, v5, :cond_6

    .line 131
    .line 132
    :cond_4
    goto :goto_2

    .line 133
    :cond_5
    invoke-static {v2}, Lavj;->s(Ljava/util/Collection;)Z

    .line 134
    .line 135
    .line 136
    move-result v0

    .line 137
    if-eqz v0, :cond_7

    .line 138
    .line 139
    :cond_6
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 140
    .line 141
    const-string v1, "Ultra HDR image and Raw capture does not support for use with CameraEffect."

    .line 142
    .line 143
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    throw v0

    .line 147
    :cond_7
    monitor-exit v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_4

    .line 148
    const/4 v0, 0x3

    .line 149
    const/4 v6, 0x2

    .line 150
    if-nez v3, :cond_14

    .line 151
    .line 152
    invoke-direct {v1}, Lavj;->r()Z

    .line 153
    .line 154
    .line 155
    move-result v7

    .line 156
    if-eqz v7, :cond_8

    .line 157
    .line 158
    invoke-static {v2}, Laus;->c(Ljava/util/Collection;)Z

    .line 159
    .line 160
    .line 161
    move-result v7

    .line 162
    if-nez v7, :cond_12

    .line 163
    .line 164
    :cond_8
    iget-object v7, v1, Lavj;->t:Laxn;

    .line 165
    .line 166
    iget-object v8, v1, Lavj;->a:Laph;

    .line 167
    .line 168
    iget-object v8, v8, Laph;->a:Lapg;

    .line 169
    .line 170
    invoke-interface {v8}, Laqd;->l()Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v8

    .line 174
    iget-object v9, v7, Laxn;->c:Ljava/lang/Object;

    .line 175
    .line 176
    if-eqz v9, :cond_b

    .line 177
    .line 178
    invoke-static {}, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;->a()Z

    .line 179
    .line 180
    .line 181
    move-result v7

    .line 182
    if-eqz v7, :cond_9

    .line 183
    .line 184
    const-string v7, "1"

    .line 185
    .line 186
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 187
    .line 188
    .line 189
    move-result v7

    .line 190
    if-eqz v7, :cond_14

    .line 191
    .line 192
    invoke-static {v2}, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;->d(Ljava/util/Collection;)Z

    .line 193
    .line 194
    .line 195
    move-result v7

    .line 196
    if-eqz v7, :cond_14

    .line 197
    .line 198
    goto/16 :goto_8

    .line 199
    .line 200
    :cond_9
    invoke-static {}, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;->b()Z

    .line 201
    .line 202
    .line 203
    move-result v7

    .line 204
    if-eqz v7, :cond_a

    .line 205
    .line 206
    const-string v7, "1"

    .line 207
    .line 208
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result v7

    .line 212
    if-eqz v7, :cond_14

    .line 213
    .line 214
    invoke-static {v2}, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;->d(Ljava/util/Collection;)Z

    .line 215
    .line 216
    .line 217
    move-result v7

    .line 218
    if-eqz v7, :cond_14

    .line 219
    .line 220
    goto/16 :goto_8

    .line 221
    .line 222
    :cond_a
    invoke-static {}, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;->c()Z

    .line 223
    .line 224
    .line 225
    move-result v7

    .line 226
    if-eqz v7, :cond_14

    .line 227
    .line 228
    const-string v7, "0"

    .line 229
    .line 230
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v7

    .line 234
    if-eqz v7, :cond_14

    .line 235
    .line 236
    invoke-static {v2}, Landroidx/camera/core/internal/compat/quirk/ImageCaptureFailedForSpecificCombinationQuirk;->d(Ljava/util/Collection;)Z

    .line 237
    .line 238
    .line 239
    move-result v7

    .line 240
    if-eqz v7, :cond_14

    .line 241
    .line 242
    goto/16 :goto_8

    .line 243
    .line 244
    :cond_b
    iget-object v9, v7, Laxn;->b:Ljava/lang/Object;

    .line 245
    .line 246
    if-eqz v9, :cond_10

    .line 247
    .line 248
    const-string v7, "cameraId"

    .line 249
    .line 250
    invoke-static {v8, v7}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    invoke-static {}, Landroidx/camera/core/internal/compat/quirk/PreviewGreenTintQuirk;->a()Z

    .line 254
    .line 255
    .line 256
    move-result v7

    .line 257
    if-eqz v7, :cond_14

    .line 258
    .line 259
    const-string v7, "0"

    .line 260
    .line 261
    invoke-static {v8, v7}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 262
    .line 263
    .line 264
    move-result v7

    .line 265
    if-eqz v7, :cond_14

    .line 266
    .line 267
    invoke-interface {v2}, Ljava/util/Collection;->size()I

    .line 268
    .line 269
    .line 270
    move-result v7

    .line 271
    if-ne v7, v6, :cond_14

    .line 272
    .line 273
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 274
    .line 275
    .line 276
    move-result v7

    .line 277
    if-nez v7, :cond_d

    .line 278
    .line 279
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 280
    .line 281
    .line 282
    move-result-object v7

    .line 283
    :goto_3
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 284
    .line 285
    .line 286
    move-result v8

    .line 287
    if-eqz v8, :cond_d

    .line 288
    .line 289
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 290
    .line 291
    .line 292
    move-result-object v8

    .line 293
    check-cast v8, Lans;

    .line 294
    .line 295
    instance-of v8, v8, Lamx;

    .line 296
    .line 297
    if-eqz v8, :cond_c

    .line 298
    .line 299
    move v7, v5

    .line 300
    goto :goto_4

    .line 301
    :cond_c
    goto :goto_3

    .line 302
    :cond_d
    const/4 v7, 0x0

    .line 303
    :goto_4
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 304
    .line 305
    .line 306
    move-result v8

    .line 307
    if-nez v8, :cond_f

    .line 308
    .line 309
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 310
    .line 311
    .line 312
    move-result-object v8

    .line 313
    :goto_5
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 314
    .line 315
    .line 316
    move-result v9

    .line 317
    if-eqz v9, :cond_f

    .line 318
    .line 319
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 320
    .line 321
    .line 322
    move-result-object v9

    .line 323
    check-cast v9, Lans;

    .line 324
    .line 325
    iget-object v10, v9, Lans;->j:Latk;

    .line 326
    .line 327
    sget-object v11, Latk;->A:Laqw;

    .line 328
    .line 329
    invoke-interface {v10, v11}, Latk;->v(Laqw;)Z

    .line 330
    .line 331
    .line 332
    move-result v10

    .line 333
    if-eqz v10, :cond_e

    .line 334
    .line 335
    iget-object v9, v9, Lans;->j:Latk;

    .line 336
    .line 337
    invoke-interface {v9}, Latk;->l()Latm;

    .line 338
    .line 339
    .line 340
    move-result-object v9

    .line 341
    sget-object v10, Latm;->d:Latm;

    .line 342
    .line 343
    if-ne v9, v10, :cond_e

    .line 344
    .line 345
    move v8, v5

    .line 346
    goto :goto_6

    .line 347
    :cond_e
    goto :goto_5

    .line 348
    :cond_f
    const/4 v8, 0x0

    .line 349
    :goto_6
    if-eqz v7, :cond_14

    .line 350
    .line 351
    if-eqz v8, :cond_14

    .line 352
    .line 353
    goto :goto_8

    .line 354
    :cond_10
    iget-object v7, v7, Laxn;->a:Ljava/lang/Object;

    .line 355
    .line 356
    if-eqz v7, :cond_14

    .line 357
    .line 358
    invoke-static {}, Landroidx/camera/core/internal/compat/quirk/AbnormalStreamWhenHlg10WithStabilizationQuirk;->a()Z

    .line 359
    .line 360
    .line 361
    move-result v7

    .line 362
    if-eqz v7, :cond_14

    .line 363
    .line 364
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 365
    .line 366
    .line 367
    move-result v7

    .line 368
    if-nez v7, :cond_14

    .line 369
    .line 370
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 371
    .line 372
    .line 373
    move-result-object v7

    .line 374
    :goto_7
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 375
    .line 376
    .line 377
    move-result v8

    .line 378
    if-eqz v8, :cond_14

    .line 379
    .line 380
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 381
    .line 382
    .line 383
    move-result-object v8

    .line 384
    check-cast v8, Lans;

    .line 385
    .line 386
    invoke-static {v8}, Laus;->d(Lans;)Z

    .line 387
    .line 388
    .line 389
    move-result v9

    .line 390
    if-eqz v9, :cond_13

    .line 391
    .line 392
    iget-object v8, v8, Lans;->j:Latk;

    .line 393
    .line 394
    invoke-interface {v8}, Latk;->g()Lalf;

    .line 395
    .line 396
    .line 397
    move-result-object v8

    .line 398
    sget-object v9, Lalf;->d:Lalf;

    .line 399
    .line 400
    invoke-static {v8, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 401
    .line 402
    .line 403
    move-result v9

    .line 404
    if-nez v9, :cond_11

    .line 405
    .line 406
    sget-object v9, Lalf;->c:Lalf;

    .line 407
    .line 408
    invoke-static {v8, v9}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 409
    .line 410
    .line 411
    move-result v8

    .line 412
    if-eqz v8, :cond_13

    .line 413
    .line 414
    :cond_11
    new-instance v7, Lpl;

    .line 415
    .line 416
    const/16 v8, 0xb

    .line 417
    .line 418
    invoke-direct {v7, v8}, Lpl;-><init>(I)V

    .line 419
    .line 420
    .line 421
    invoke-static {v2, v7}, Laus;->b(Ljava/util/Collection;Lacxs;)Latp;

    .line 422
    .line 423
    .line 424
    move-result-object v7

    .line 425
    invoke-virtual {v7}, Latp;->ordinal()I

    .line 426
    .line 427
    .line 428
    move-result v7

    .line 429
    if-eqz v7, :cond_14

    .line 430
    .line 431
    if-eq v7, v5, :cond_14

    .line 432
    .line 433
    if-eq v7, v6, :cond_12

    .line 434
    .line 435
    if-eq v7, v0, :cond_12

    .line 436
    .line 437
    new-instance v0, Lacti;

    .line 438
    .line 439
    invoke-direct {v0}, Lacti;-><init>()V

    .line 440
    .line 441
    .line 442
    throw v0

    .line 443
    :cond_12
    :goto_8
    invoke-virtual {v1, v2, v5}, Lavj;->l(Ljava/util/Collection;Z)Lavf;

    .line 444
    .line 445
    .line 446
    move-result-object v0

    .line 447
    return-object v0

    .line 448
    :cond_13
    goto :goto_7

    .line 449
    :cond_14
    iget-object v7, v1, Lavj;->f:Ljava/lang/Object;

    .line 450
    .line 451
    monitor-enter v7

    .line 452
    :try_start_1
    new-instance v13, Ljava/util/HashSet;

    .line 453
    .line 454
    invoke-direct {v13}, Ljava/util/HashSet;-><init>()V

    .line 455
    .line 456
    .line 457
    monitor-enter v7
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_3

    .line 458
    :try_start_2
    iget-object v8, v1, Lavj;->i:Ljava/util/List;

    .line 459
    .line 460
    invoke-interface {v8}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 461
    .line 462
    .line 463
    move-result-object v8

    .line 464
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 465
    .line 466
    .line 467
    move-result v9

    .line 468
    const/4 v10, 0x0

    .line 469
    if-nez v9, :cond_41

    .line 470
    .line 471
    if-eq v5, v3, :cond_15

    .line 472
    .line 473
    const/4 v8, 0x0

    .line 474
    goto :goto_9

    .line 475
    :cond_15
    move v8, v0

    .line 476
    :goto_9
    monitor-exit v7
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 477
    :try_start_3
    invoke-interface {v2}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 478
    .line 479
    .line 480
    move-result-object v9

    .line 481
    :goto_a
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 482
    .line 483
    .line 484
    move-result v11

    .line 485
    if-eqz v11, :cond_17

    .line 486
    .line 487
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 488
    .line 489
    .line 490
    move-result-object v11

    .line 491
    check-cast v11, Lans;

    .line 492
    .line 493
    instance-of v12, v11, Laxs;

    .line 494
    .line 495
    xor-int/2addr v12, v5

    .line 496
    const-string v14, "Only support one level of sharing for now."

    .line 497
    .line 498
    invoke-static {v12, v14}, Lbou;->h(ZLjava/lang/Object;)V

    .line 499
    .line 500
    .line 501
    invoke-virtual {v11, v8}, Lans;->R(I)Z

    .line 502
    .line 503
    .line 504
    move-result v12

    .line 505
    if-eqz v12, :cond_16

    .line 506
    .line 507
    invoke-interface {v13, v11}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 508
    .line 509
    .line 510
    :cond_16
    goto :goto_a

    .line 511
    :cond_17
    invoke-interface {v13}, Ljava/util/Set;->size()I

    .line 512
    .line 513
    .line 514
    move-result v8

    .line 515
    if-ge v8, v6, :cond_19

    .line 516
    .line 517
    invoke-direct {v1}, Lavj;->r()Z

    .line 518
    .line 519
    .line 520
    move-result v8

    .line 521
    if-eqz v8, :cond_18

    .line 522
    .line 523
    invoke-static {v13}, Laus;->c(Ljava/util/Collection;)Z

    .line 524
    .line 525
    .line 526
    move-result v8

    .line 527
    if-nez v8, :cond_19

    .line 528
    .line 529
    :cond_18
    monitor-exit v7

    .line 530
    move-object v4, v10

    .line 531
    move-object v6, v4

    .line 532
    const/16 v16, 0x0

    .line 533
    .line 534
    goto/16 :goto_12

    .line 535
    .line 536
    :cond_19
    move-object v8, v10

    .line 537
    iget-object v10, v1, Lavj;->b:Laph;

    .line 538
    .line 539
    if-nez v10, :cond_1b

    .line 540
    .line 541
    invoke-interface {v13}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 542
    .line 543
    .line 544
    move-result-object v9

    .line 545
    move-object v11, v8

    .line 546
    :goto_b
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 547
    .line 548
    .line 549
    move-result v12

    .line 550
    if-eqz v12, :cond_1d

    .line 551
    .line 552
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 553
    .line 554
    .line 555
    move-result-object v12

    .line 556
    check-cast v12, Lans;

    .line 557
    .line 558
    iget-object v12, v12, Lans;->o:Ljava/lang/String;

    .line 559
    .line 560
    if-eqz v12, :cond_1b

    .line 561
    .line 562
    if-nez v11, :cond_1a

    .line 563
    .line 564
    move-object v11, v12

    .line 565
    goto :goto_c

    .line 566
    :cond_1a
    invoke-virtual {v11, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 567
    .line 568
    .line 569
    move-result v12

    .line 570
    if-nez v12, :cond_1c

    .line 571
    .line 572
    :cond_1b
    move-object v9, v8

    .line 573
    goto :goto_d

    .line 574
    :cond_1c
    :goto_c
    goto :goto_b

    .line 575
    :cond_1d
    move-object v9, v11

    .line 576
    :goto_d
    iget-object v11, v1, Lavj;->o:Laxs;

    .line 577
    .line 578
    if-eqz v11, :cond_20

    .line 579
    .line 580
    invoke-virtual {v11}, Laxs;->h()Ljava/util/Set;

    .line 581
    .line 582
    .line 583
    move-result-object v11

    .line 584
    invoke-interface {v11, v13}, Ljava/util/Set;->equals(Ljava/lang/Object;)Z

    .line 585
    .line 586
    .line 587
    move-result v11

    .line 588
    if-eqz v11, :cond_20

    .line 589
    .line 590
    iget-object v11, v1, Lavj;->o:Laxs;

    .line 591
    .line 592
    iget-object v11, v11, Lans;->o:Ljava/lang/String;

    .line 593
    .line 594
    invoke-static {v11, v9}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 595
    .line 596
    .line 597
    move-result v11

    .line 598
    if-eqz v11, :cond_20

    .line 599
    .line 600
    iget-object v11, v1, Lavj;->o:Laxs;

    .line 601
    .line 602
    iget-object v12, v1, Lavj;->i:Ljava/util/List;

    .line 603
    .line 604
    iget-object v14, v11, Laxs;->a:Laxx;

    .line 605
    .line 606
    invoke-virtual {v11}, Laxs;->h()Ljava/util/Set;

    .line 607
    .line 608
    .line 609
    move-result-object v15

    .line 610
    invoke-virtual {v11, v15, v12}, Laxs;->a(Ljava/util/Set;Ljava/util/List;)Ljava/util/Map;

    .line 611
    .line 612
    .line 613
    move-result-object v11

    .line 614
    iget-object v12, v14, Laxx;->a:Ljava/util/Set;

    .line 615
    .line 616
    invoke-interface {v12}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 617
    .line 618
    .line 619
    move-result-object v12

    .line 620
    :goto_e
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 621
    .line 622
    .line 623
    move-result v15

    .line 624
    if-eqz v15, :cond_1f

    .line 625
    .line 626
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 627
    .line 628
    .line 629
    move-result-object v15

    .line 630
    check-cast v15, Lans;

    .line 631
    .line 632
    const/16 v16, 0x0

    .line 633
    .line 634
    iget-object v4, v14, Laxx;->j:Ljava/util/Map;

    .line 635
    .line 636
    invoke-interface {v4, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 637
    .line 638
    .line 639
    move-result-object v4

    .line 640
    check-cast v4, Latk;

    .line 641
    .line 642
    if-eqz v4, :cond_1e

    .line 643
    .line 644
    invoke-interface {v4}, Latk;->z()Lbmy;

    .line 645
    .line 646
    .line 647
    move-result-object v4

    .line 648
    goto :goto_f

    .line 649
    :cond_1e
    move-object v4, v8

    .line 650
    :goto_f
    invoke-interface {v11, v15}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 651
    .line 652
    .line 653
    move-result-object v15

    .line 654
    invoke-static {v4, v15}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 655
    .line 656
    .line 657
    move-result v4

    .line 658
    if-eqz v4, :cond_21

    .line 659
    .line 660
    goto :goto_e

    .line 661
    :cond_1f
    const/16 v16, 0x0

    .line 662
    .line 663
    iget-object v4, v1, Lavj;->o:Laxs;

    .line 664
    .line 665
    invoke-virtual {v4, v13}, Laxs;->q(Ljava/util/Set;)V

    .line 666
    .line 667
    .line 668
    iget-object v4, v1, Lavj;->o:Laxs;

    .line 669
    .line 670
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 671
    .line 672
    .line 673
    move-result-object v4

    .line 674
    check-cast v4, Laxs;

    .line 675
    .line 676
    monitor-exit v7

    .line 677
    move-object v6, v4

    .line 678
    move-object v4, v8

    .line 679
    goto :goto_12

    .line 680
    :cond_20
    const/16 v16, 0x0

    .line 681
    .line 682
    :cond_21
    const/4 v4, 0x4

    .line 683
    filled-new-array {v5, v6, v4}, [I

    .line 684
    .line 685
    .line 686
    move-result-object v4

    .line 687
    new-instance v11, Ljava/util/HashSet;

    .line 688
    .line 689
    invoke-direct {v11}, Ljava/util/HashSet;-><init>()V

    .line 690
    .line 691
    .line 692
    invoke-interface {v13}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 693
    .line 694
    .line 695
    move-result-object v12

    .line 696
    :goto_10
    invoke-interface {v12}, Ljava/util/Iterator;->hasNext()Z

    .line 697
    .line 698
    .line 699
    move-result v14

    .line 700
    if-eqz v14, :cond_25

    .line 701
    .line 702
    invoke-interface {v12}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 703
    .line 704
    .line 705
    move-result-object v14

    .line 706
    check-cast v14, Lans;

    .line 707
    .line 708
    move/from16 v15, v16

    .line 709
    .line 710
    :goto_11
    if-ge v15, v0, :cond_24

    .line 711
    .line 712
    aget v8, v4, v15

    .line 713
    .line 714
    invoke-virtual {v14, v8}, Lans;->R(I)Z

    .line 715
    .line 716
    .line 717
    move-result v18

    .line 718
    if-eqz v18, :cond_23

    .line 719
    .line 720
    if-eq v8, v5, :cond_22

    .line 721
    .line 722
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 723
    .line 724
    .line 725
    move-result-object v6

    .line 726
    invoke-interface {v11, v6}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 727
    .line 728
    .line 729
    move-result v6

    .line 730
    if-eqz v6, :cond_22

    .line 731
    .line 732
    monitor-exit v7

    .line 733
    const/4 v4, 0x0

    .line 734
    const/4 v6, 0x0

    .line 735
    goto :goto_12

    .line 736
    :cond_22
    invoke-static {v8}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 737
    .line 738
    .line 739
    move-result-object v6

    .line 740
    invoke-interface {v11, v6}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 741
    .line 742
    .line 743
    :cond_23
    add-int/lit8 v15, v15, 0x1

    .line 744
    .line 745
    goto :goto_11

    .line 746
    :cond_24
    goto :goto_10

    .line 747
    :cond_25
    new-instance v8, Laxs;

    .line 748
    .line 749
    move-object v11, v9

    .line 750
    iget-object v9, v1, Lavj;->a:Laph;

    .line 751
    .line 752
    move-object v4, v11

    .line 753
    iget-object v11, v1, Lavj;->p:Lale;

    .line 754
    .line 755
    iget-object v12, v1, Lavj;->q:Lale;

    .line 756
    .line 757
    iget-object v14, v1, Lavj;->i:Ljava/util/List;

    .line 758
    .line 759
    iget-object v15, v1, Lavj;->g:Lato;

    .line 760
    .line 761
    move-object v6, v4

    .line 762
    const/4 v4, 0x0

    .line 763
    invoke-direct/range {v8 .. v15}, Laxs;-><init>(Laqf;Laqf;Lale;Lale;Ljava/util/Set;Ljava/util/List;Lato;)V

    .line 764
    .line 765
    .line 766
    if-eqz v6, :cond_26

    .line 767
    .line 768
    iput-object v6, v8, Lans;->o:Ljava/lang/String;

    .line 769
    .line 770
    :cond_26
    monitor-exit v7
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 771
    move-object v6, v8

    .line 772
    :goto_12
    monitor-enter v7

    .line 773
    :try_start_4
    new-instance v8, Ljava/util/ArrayList;

    .line 774
    .line 775
    invoke-direct {v8, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 776
    .line 777
    .line 778
    if-eqz v6, :cond_27

    .line 779
    .line 780
    invoke-interface {v8, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 781
    .line 782
    .line 783
    invoke-virtual {v6}, Laxs;->h()Ljava/util/Set;

    .line 784
    .line 785
    .line 786
    move-result-object v9

    .line 787
    invoke-interface {v8, v9}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 788
    .line 789
    .line 790
    :cond_27
    monitor-enter v7
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 791
    :try_start_5
    iget-object v9, v1, Lavj;->e:Lapt;

    .line 792
    .line 793
    sget v10, Lapr;->a:I

    .line 794
    .line 795
    sget-object v10, Lapt;->b:Laqw;

    .line 796
    .line 797
    invoke-static/range {v16 .. v16}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 798
    .line 799
    .line 800
    move-result-object v11

    .line 801
    invoke-static {v9, v10, v11}, Lauh;->E(Lask;Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 802
    .line 803
    .line 804
    move-result-object v9

    .line 805
    check-cast v9, Ljava/lang/Integer;

    .line 806
    .line 807
    invoke-virtual {v9}, Ljava/lang/Integer;->intValue()I

    .line 808
    .line 809
    .line 810
    move-result v9

    .line 811
    monitor-exit v7
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_0

    .line 812
    if-ne v9, v5, :cond_36

    .line 813
    .line 814
    :try_start_6
    invoke-interface {v8}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 815
    .line 816
    .line 817
    move-result-object v9

    .line 818
    move/from16 v10, v16

    .line 819
    .line 820
    move v11, v10

    .line 821
    :goto_13
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 822
    .line 823
    .line 824
    move-result v12

    .line 825
    if-eqz v12, :cond_2a

    .line 826
    .line 827
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 828
    .line 829
    .line 830
    move-result-object v12

    .line 831
    check-cast v12, Lans;

    .line 832
    .line 833
    instance-of v13, v12, Lamx;

    .line 834
    .line 835
    if-nez v13, :cond_28

    .line 836
    .line 837
    instance-of v13, v12, Laxs;

    .line 838
    .line 839
    if-nez v13, :cond_28

    .line 840
    .line 841
    instance-of v12, v12, Lame;

    .line 842
    .line 843
    if-eqz v12, :cond_29

    .line 844
    .line 845
    move v10, v5

    .line 846
    goto :goto_14

    .line 847
    :cond_28
    move v11, v5

    .line 848
    :cond_29
    :goto_14
    goto :goto_13

    .line 849
    :cond_2a
    if-eqz v10, :cond_2b

    .line 850
    .line 851
    if-nez v11, :cond_2b

    .line 852
    .line 853
    iget-object v10, v1, Lavj;->n:Lans;

    .line 854
    .line 855
    instance-of v0, v10, Lamx;

    .line 856
    .line 857
    if-nez v0, :cond_37

    .line 858
    .line 859
    new-instance v0, Lamu;

    .line 860
    .line 861
    invoke-direct {v0}, Lamu;-><init>()V

    .line 862
    .line 863
    .line 864
    const-string v8, "Preview-Extra"

    .line 865
    .line 866
    invoke-virtual {v0, v8}, Lamu;->g(Ljava/lang/String;)V

    .line 867
    .line 868
    .line 869
    invoke-virtual {v0}, Lamu;->c()Lamx;

    .line 870
    .line 871
    .line 872
    move-result-object v10

    .line 873
    new-instance v0, Lavh;

    .line 874
    .line 875
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 876
    .line 877
    .line 878
    invoke-virtual {v10, v0}, Lamx;->a(Lamw;)V

    .line 879
    .line 880
    .line 881
    goto/16 :goto_18

    .line 882
    .line 883
    :cond_2b
    invoke-interface {v8}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 884
    .line 885
    .line 886
    move-result-object v8

    .line 887
    move/from16 v9, v16

    .line 888
    .line 889
    move v10, v9

    .line 890
    :goto_15
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 891
    .line 892
    .line 893
    move-result v11

    .line 894
    if-eqz v11, :cond_2e

    .line 895
    .line 896
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 897
    .line 898
    .line 899
    move-result-object v11

    .line 900
    check-cast v11, Lans;

    .line 901
    .line 902
    instance-of v12, v11, Lamx;

    .line 903
    .line 904
    if-nez v12, :cond_2c

    .line 905
    .line 906
    instance-of v12, v11, Laxs;

    .line 907
    .line 908
    if-nez v12, :cond_2c

    .line 909
    .line 910
    instance-of v11, v11, Lame;

    .line 911
    .line 912
    if-eqz v11, :cond_2d

    .line 913
    .line 914
    move v10, v5

    .line 915
    goto :goto_16

    .line 916
    :cond_2c
    move v9, v5

    .line 917
    :cond_2d
    :goto_16
    goto :goto_15

    .line 918
    :cond_2e
    if-eqz v9, :cond_36

    .line 919
    .line 920
    if-nez v10, :cond_36

    .line 921
    .line 922
    iget-object v10, v1, Lavj;->n:Lans;

    .line 923
    .line 924
    instance-of v8, v10, Lame;

    .line 925
    .line 926
    if-nez v8, :cond_37

    .line 927
    .line 928
    new-instance v8, Laly;

    .line 929
    .line 930
    invoke-direct {v8}, Laly;-><init>()V

    .line 931
    .line 932
    .line 933
    const-string v9, "ImageCapture-Extra"

    .line 934
    .line 935
    invoke-virtual {v8, v9}, Laly;->e(Ljava/lang/String;)V

    .line 936
    .line 937
    .line 938
    iget-object v9, v8, Laly;->a:Larz;

    .line 939
    .line 940
    sget-object v10, Larn;->d:Laqw;

    .line 941
    .line 942
    invoke-virtual {v9, v10, v4}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 943
    .line 944
    .line 945
    move-result-object v10

    .line 946
    check-cast v10, Ljava/lang/Integer;

    .line 947
    .line 948
    if-eqz v10, :cond_2f

    .line 949
    .line 950
    sget-object v11, Laro;->l:Laqw;

    .line 951
    .line 952
    invoke-virtual {v9, v11, v10}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 953
    .line 954
    .line 955
    goto :goto_17

    .line 956
    :cond_2f
    invoke-static {v9}, Lame;->s(Larz;)Z

    .line 957
    .line 958
    .line 959
    move-result v10

    .line 960
    const/16 v11, 0x20

    .line 961
    .line 962
    if-eqz v10, :cond_30

    .line 963
    .line 964
    sget-object v10, Laro;->l:Laqw;

    .line 965
    .line 966
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 967
    .line 968
    .line 969
    move-result-object v11

    .line 970
    invoke-virtual {v9, v10, v11}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 971
    .line 972
    .line 973
    goto :goto_17

    .line 974
    :cond_30
    invoke-static {v9}, Lame;->t(Larz;)Z

    .line 975
    .line 976
    .line 977
    move-result v10

    .line 978
    const/16 v12, 0x100

    .line 979
    .line 980
    if-eqz v10, :cond_31

    .line 981
    .line 982
    sget-object v10, Laro;->l:Laqw;

    .line 983
    .line 984
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 985
    .line 986
    .line 987
    move-result-object v11

    .line 988
    invoke-virtual {v9, v10, v11}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 989
    .line 990
    .line 991
    sget-object v10, Laro;->m:Laqw;

    .line 992
    .line 993
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 994
    .line 995
    .line 996
    move-result-object v11

    .line 997
    invoke-virtual {v9, v10, v11}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 998
    .line 999
    .line 1000
    goto :goto_17

    .line 1001
    :cond_31
    invoke-static {v9}, Lame;->u(Larz;)Z

    .line 1002
    .line 1003
    .line 1004
    move-result v10

    .line 1005
    if-eqz v10, :cond_32

    .line 1006
    .line 1007
    sget-object v10, Laro;->l:Laqw;

    .line 1008
    .line 1009
    const/16 v11, 0x1005

    .line 1010
    .line 1011
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1012
    .line 1013
    .line 1014
    move-result-object v11

    .line 1015
    invoke-virtual {v9, v10, v11}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 1016
    .line 1017
    .line 1018
    sget-object v10, Laro;->n:Laqw;

    .line 1019
    .line 1020
    sget-object v11, Lalf;->a:Lalf;

    .line 1021
    .line 1022
    invoke-virtual {v9, v10, v11}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 1023
    .line 1024
    .line 1025
    goto :goto_17

    .line 1026
    :cond_32
    sget-object v10, Laro;->l:Laqw;

    .line 1027
    .line 1028
    invoke-static {v12}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 1029
    .line 1030
    .line 1031
    move-result-object v11

    .line 1032
    invoke-virtual {v9, v10, v11}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 1033
    .line 1034
    .line 1035
    :goto_17
    invoke-virtual {v8}, Laly;->c()Larn;

    .line 1036
    .line 1037
    .line 1038
    move-result-object v8

    .line 1039
    invoke-static {v8}, Larp;->c(Larq;)V

    .line 1040
    .line 1041
    .line 1042
    new-instance v10, Lame;

    .line 1043
    .line 1044
    invoke-direct {v10, v8}, Lame;-><init>(Larn;)V

    .line 1045
    .line 1046
    .line 1047
    sget-object v8, Larn;->M:Laqw;

    .line 1048
    .line 1049
    invoke-virtual {v9, v8, v4}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v8

    .line 1053
    check-cast v8, Landroid/util/Size;

    .line 1054
    .line 1055
    if-eqz v8, :cond_33

    .line 1056
    .line 1057
    new-instance v11, Landroid/util/Rational;

    .line 1058
    .line 1059
    invoke-virtual {v8}, Landroid/util/Size;->getWidth()I

    .line 1060
    .line 1061
    .line 1062
    move-result v12

    .line 1063
    invoke-virtual {v8}, Landroid/util/Size;->getHeight()I

    .line 1064
    .line 1065
    .line 1066
    move-result v8

    .line 1067
    invoke-direct {v11, v12, v8}, Landroid/util/Rational;-><init>(II)V

    .line 1068
    .line 1069
    .line 1070
    :cond_33
    sget-object v8, Larn;->S:Laqw;

    .line 1071
    .line 1072
    invoke-static {}, Laur;->a()Ljava/util/concurrent/Executor;

    .line 1073
    .line 1074
    .line 1075
    move-result-object v11

    .line 1076
    invoke-virtual {v9, v8, v11}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1077
    .line 1078
    .line 1079
    move-result-object v8

    .line 1080
    check-cast v8, Ljava/util/concurrent/Executor;

    .line 1081
    .line 1082
    const-string v11, "The IO executor can\'t be null"

    .line 1083
    .line 1084
    invoke-static {v8, v11}, Lbou;->n(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 1085
    .line 1086
    .line 1087
    sget-object v8, Larn;->b:Laqw;

    .line 1088
    .line 1089
    invoke-virtual {v9, v8}, Lasc;->v(Laqw;)Z

    .line 1090
    .line 1091
    .line 1092
    move-result v11

    .line 1093
    if-eqz v11, :cond_37

    .line 1094
    .line 1095
    invoke-virtual {v9, v8}, Lasc;->m(Laqw;)Ljava/lang/Object;

    .line 1096
    .line 1097
    .line 1098
    move-result-object v8

    .line 1099
    check-cast v8, Ljava/lang/Integer;

    .line 1100
    .line 1101
    if-eqz v8, :cond_35

    .line 1102
    .line 1103
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 1104
    .line 1105
    .line 1106
    move-result v11

    .line 1107
    if-eqz v11, :cond_34

    .line 1108
    .line 1109
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 1110
    .line 1111
    .line 1112
    move-result v11

    .line 1113
    if-eq v11, v5, :cond_34

    .line 1114
    .line 1115
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 1116
    .line 1117
    .line 1118
    move-result v11

    .line 1119
    if-eq v11, v0, :cond_34

    .line 1120
    .line 1121
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 1122
    .line 1123
    .line 1124
    move-result v11

    .line 1125
    const/4 v12, 0x2

    .line 1126
    if-ne v11, v12, :cond_35

    .line 1127
    .line 1128
    :cond_34
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 1129
    .line 1130
    .line 1131
    move-result v8

    .line 1132
    if-ne v8, v0, :cond_37

    .line 1133
    .line 1134
    sget-object v0, Larn;->i:Laqw;

    .line 1135
    .line 1136
    invoke-virtual {v9, v0, v4}, Lasc;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1137
    .line 1138
    .line 1139
    move-result-object v0

    .line 1140
    if-nez v0, :cond_37

    .line 1141
    .line 1142
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1143
    .line 1144
    const-string v1, "A ScreenFlash instance is required for FLASH_MODE_SCREEN but was not found. If value from PreviewView.getScreenFlash() is set to ImageCapture.setScreenFlash(), ensure PreviewView.setScreenFlashWindow() is invoked first."

    .line 1145
    .line 1146
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1147
    .line 1148
    .line 1149
    throw v0

    .line 1150
    :cond_35
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 1151
    .line 1152
    const-string v1, "The flash mode is not allowed to set: "

    .line 1153
    .line 1154
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 1155
    .line 1156
    .line 1157
    move-result-object v2

    .line 1158
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 1159
    .line 1160
    .line 1161
    move-result-object v1

    .line 1162
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 1163
    .line 1164
    .line 1165
    throw v0

    .line 1166
    :cond_36
    move-object v10, v4

    .line 1167
    :cond_37
    :goto_18
    monitor-exit v7
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_1

    .line 1168
    new-instance v0, Ljava/util/ArrayList;

    .line 1169
    .line 1170
    invoke-direct {v0, v2}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 1171
    .line 1172
    .line 1173
    if-eqz v10, :cond_38

    .line 1174
    .line 1175
    invoke-interface {v0, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1176
    .line 1177
    .line 1178
    :cond_38
    if-eqz v6, :cond_39

    .line 1179
    .line 1180
    invoke-interface {v0, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1181
    .line 1182
    .line 1183
    invoke-virtual {v6}, Laxs;->h()Ljava/util/Set;

    .line 1184
    .line 1185
    .line 1186
    move-result-object v7

    .line 1187
    invoke-interface {v0, v7}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 1188
    .line 1189
    .line 1190
    :cond_39
    new-instance v7, Ljava/util/ArrayList;

    .line 1191
    .line 1192
    invoke-direct {v7, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 1193
    .line 1194
    .line 1195
    iget-object v8, v1, Lavj;->h:Ljava/util/List;

    .line 1196
    .line 1197
    invoke-interface {v7, v8}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 1198
    .line 1199
    .line 1200
    new-instance v9, Ljava/util/ArrayList;

    .line 1201
    .line 1202
    invoke-direct {v9, v0}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 1203
    .line 1204
    .line 1205
    invoke-interface {v9, v8}, Ljava/util/List;->retainAll(Ljava/util/Collection;)Z

    .line 1206
    .line 1207
    .line 1208
    move v11, v5

    .line 1209
    new-instance v5, Ljava/util/ArrayList;

    .line 1210
    .line 1211
    invoke-direct {v5, v8}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 1212
    .line 1213
    .line 1214
    invoke-interface {v5, v0}, Ljava/util/List;->removeAll(Ljava/util/Collection;)Z

    .line 1215
    .line 1216
    .line 1217
    iget-object v8, v1, Lavj;->i:Ljava/util/List;

    .line 1218
    .line 1219
    new-instance v12, Ljava/util/HashMap;

    .line 1220
    .line 1221
    invoke-direct {v12}, Ljava/util/HashMap;-><init>()V

    .line 1222
    .line 1223
    .line 1224
    invoke-static {v8, v0, v2}, Lavj;->c(Ljava/util/List;Ljava/util/Collection;Ljava/util/Collection;)Ljava/util/Map;

    .line 1225
    .line 1226
    .line 1227
    move-result-object v8

    .line 1228
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 1229
    .line 1230
    .line 1231
    move-result-object v13

    .line 1232
    :goto_19
    invoke-interface {v13}, Ljava/util/Iterator;->hasNext()Z

    .line 1233
    .line 1234
    .line 1235
    move-result v14

    .line 1236
    if-eqz v14, :cond_3b

    .line 1237
    .line 1238
    invoke-interface {v13}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1239
    .line 1240
    .line 1241
    move-result-object v14

    .line 1242
    check-cast v14, Lans;

    .line 1243
    .line 1244
    invoke-interface {v8, v14}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1245
    .line 1246
    .line 1247
    move-result-object v14

    .line 1248
    check-cast v14, Lakm;

    .line 1249
    .line 1250
    if-nez v14, :cond_3a

    .line 1251
    .line 1252
    goto :goto_19

    .line 1253
    :cond_3a
    throw v4

    .line 1254
    :cond_3b
    iget-object v8, v1, Lavj;->e:Lapt;

    .line 1255
    .line 1256
    iget-object v13, v1, Lavj;->g:Lato;

    .line 1257
    .line 1258
    invoke-interface {v8}, Lapt;->a()Lato;

    .line 1259
    .line 1260
    .line 1261
    move-result-object v14

    .line 1262
    iget-object v15, v1, Lavj;->j:Landroid/util/Range;

    .line 1263
    .line 1264
    invoke-static {v7, v14, v13, v15, v12}, Lavj;->n(Ljava/util/Collection;Lato;Lato;Landroid/util/Range;Ljava/util/Map;)Ljava/util/Map;

    .line 1265
    .line 1266
    .line 1267
    move-result-object v13

    .line 1268
    const/4 v14, 0x2

    .line 1269
    new-array v15, v14, [Ljava/util/List;

    .line 1270
    .line 1271
    aput-object v7, v15, v16

    .line 1272
    .line 1273
    aput-object v9, v15, v11

    .line 1274
    .line 1275
    move-object/from16 v17, v4

    .line 1276
    .line 1277
    move/from16 v4, v16

    .line 1278
    .line 1279
    :goto_1a
    if-ge v4, v14, :cond_3e

    .line 1280
    .line 1281
    aget-object v18, v15, v4

    .line 1282
    .line 1283
    invoke-interface/range {v18 .. v18}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1284
    .line 1285
    .line 1286
    move-result-object v18

    .line 1287
    :goto_1b
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->hasNext()Z

    .line 1288
    .line 1289
    .line 1290
    move-result v19

    .line 1291
    if-eqz v19, :cond_3d

    .line 1292
    .line 1293
    invoke-interface/range {v18 .. v18}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1294
    .line 1295
    .line 1296
    move-result-object v19

    .line 1297
    move-object/from16 v14, v19

    .line 1298
    .line 1299
    check-cast v14, Lans;

    .line 1300
    .line 1301
    iget-object v14, v14, Lans;->i:Ljava/util/Set;

    .line 1302
    .line 1303
    if-eqz v14, :cond_3c

    .line 1304
    .line 1305
    move/from16 v16, v11

    .line 1306
    .line 1307
    goto :goto_1c

    .line 1308
    :cond_3c
    goto :goto_1b

    .line 1309
    :cond_3d
    :goto_1c
    if-nez v16, :cond_3e

    .line 1310
    .line 1311
    add-int/lit8 v4, v4, 0x1

    .line 1312
    .line 1313
    const/4 v14, 0x2

    .line 1314
    goto :goto_1a

    .line 1315
    :cond_3e
    move/from16 v25, v16

    .line 1316
    .line 1317
    :try_start_7
    iget-object v4, v1, Lavj;->r:Lavp;

    .line 1318
    .line 1319
    invoke-direct {v1}, Lavj;->u()V

    .line 1320
    .line 1321
    .line 1322
    iget-object v14, v1, Lavj;->a:Laph;

    .line 1323
    .line 1324
    iget-object v14, v14, Laph;->a:Lapg;

    .line 1325
    .line 1326
    iget-object v15, v1, Lavj;->j:Landroid/util/Range;

    .line 1327
    .line 1328
    move-object/from16 v19, v4

    .line 1329
    .line 1330
    move-object/from16 v21, v7

    .line 1331
    .line 1332
    move-object/from16 v23, v8

    .line 1333
    .line 1334
    move-object/from16 v22, v9

    .line 1335
    .line 1336
    move-object/from16 v26, v12

    .line 1337
    .line 1338
    move-object/from16 v20, v14

    .line 1339
    .line 1340
    move-object/from16 v24, v15

    .line 1341
    .line 1342
    invoke-interface/range {v19 .. v26}, Lavp;->a(Laqd;Ljava/util/List;Ljava/util/List;Lapt;Landroid/util/Range;ZLjava/util/Map;)Lavo;

    .line 1343
    .line 1344
    .line 1345
    move-result-object v9

    .line 1346
    iget-object v4, v1, Lavj;->b:Laph;

    .line 1347
    .line 1348
    if-eqz v4, :cond_3f

    .line 1349
    .line 1350
    invoke-direct {v1}, Lavj;->u()V

    .line 1351
    .line 1352
    .line 1353
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1354
    .line 1355
    .line 1356
    move-result-object v4

    .line 1357
    check-cast v4, Laph;

    .line 1358
    .line 1359
    iget-object v4, v4, Laph;->a:Lapg;

    .line 1360
    .line 1361
    iget-object v7, v1, Lavj;->j:Landroid/util/Range;

    .line 1362
    .line 1363
    move-object/from16 v20, v4

    .line 1364
    .line 1365
    move-object/from16 v24, v7

    .line 1366
    .line 1367
    invoke-interface/range {v19 .. v26}, Lavp;->a(Laqd;Ljava/util/List;Ljava/util/List;Lapt;Landroid/util/Range;ZLjava/util/Map;)Lavo;

    .line 1368
    .line 1369
    .line 1370
    move-result-object v1
    :try_end_7
    .catch Ljava/lang/IllegalArgumentException; {:try_start_7 .. :try_end_7} :catch_0

    .line 1371
    move-object v7, v10

    .line 1372
    move-object v10, v1

    .line 1373
    goto :goto_1d

    .line 1374
    :cond_3f
    move-object v7, v10

    .line 1375
    move-object/from16 v10, v17

    .line 1376
    .line 1377
    :goto_1d
    move-object v2, v0

    .line 1378
    new-instance v0, Lavf;

    .line 1379
    .line 1380
    move-object/from16 v1, p1

    .line 1381
    .line 1382
    move-object v8, v13

    .line 1383
    move-object/from16 v3, v21

    .line 1384
    .line 1385
    move-object/from16 v4, v22

    .line 1386
    .line 1387
    invoke-direct/range {v0 .. v10}, Lavf;-><init>(Ljava/util/Collection;Ljava/util/Collection;Ljava/util/List;Ljava/util/List;Ljava/util/List;Laxs;Lans;Ljava/util/Map;Lavo;Lavo;)V

    .line 1388
    .line 1389
    .line 1390
    goto :goto_1e

    .line 1391
    :catch_0
    move-exception v0

    .line 1392
    if-nez v3, :cond_40

    .line 1393
    .line 1394
    invoke-direct {v1}, Lavj;->r()Z

    .line 1395
    .line 1396
    .line 1397
    move-result v3

    .line 1398
    if-nez v3, :cond_40

    .line 1399
    .line 1400
    iget-object v3, v1, Lavj;->b:Laph;

    .line 1401
    .line 1402
    if-nez v3, :cond_40

    .line 1403
    .line 1404
    invoke-virtual {v1, v2, v11}, Lavj;->l(Ljava/util/Collection;Z)Lavf;

    .line 1405
    .line 1406
    .line 1407
    move-result-object v0

    .line 1408
    :goto_1e
    return-object v0

    .line 1409
    :cond_40
    throw v0

    .line 1410
    :goto_1f
    :try_start_8
    monitor-exit v7
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 1411
    :try_start_9
    throw v0

    .line 1412
    :catchall_0
    move-exception v0

    .line 1413
    goto :goto_1f

    .line 1414
    :goto_20
    monitor-exit v7
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_1

    .line 1415
    throw v0

    .line 1416
    :catchall_1
    move-exception v0

    .line 1417
    goto :goto_20

    .line 1418
    :cond_41
    move-object/from16 v17, v10

    .line 1419
    .line 1420
    :try_start_a
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1421
    .line 1422
    .line 1423
    move-result-object v0

    .line 1424
    check-cast v0, Lakm;

    .line 1425
    .line 1426
    throw v17

    .line 1427
    :goto_21
    monitor-exit v7
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_2

    .line 1428
    :try_start_b
    throw v0

    .line 1429
    :catchall_2
    move-exception v0

    .line 1430
    goto :goto_21

    .line 1431
    :goto_22
    monitor-exit v7
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_3

    .line 1432
    throw v0

    .line 1433
    :catchall_3
    move-exception v0

    .line 1434
    goto :goto_22

    .line 1435
    :goto_23
    :try_start_c
    monitor-exit v6
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_4

    .line 1436
    throw v0

    .line 1437
    :catchall_4
    move-exception v0

    .line 1438
    goto :goto_23
.end method

.method public final m()V
    .locals 2

    .line 1
    iget-object v0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget-boolean v1, p0, Lavj;->k:Z

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    iget-object v1, p0, Lavj;->h:Ljava/util/List;

    .line 9
    .line 10
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    invoke-direct {p0}, Lavj;->v()V

    .line 17
    .line 18
    .line 19
    :cond_0
    monitor-exit v0

    .line 20
    return-void

    .line 21
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    throw p0

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    goto :goto_0
.end method

.method public final o()V
    .locals 1

    .line 1
    iget-object p0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method

.method public final p()V
    .locals 1

    .line 1
    iget-object p0, p0, Lavj;->f:Ljava/lang/Object;

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    monitor-exit p0

    .line 5
    return-void

    .line 6
    :goto_0
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 7
    throw v0

    .line 8
    :catchall_0
    move-exception v0

    .line 9
    goto :goto_0
.end method
