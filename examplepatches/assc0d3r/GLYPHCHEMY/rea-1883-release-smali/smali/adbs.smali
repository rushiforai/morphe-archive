.class public Ladbs;
.super Ladcv;
.source "PG"

# interfaces
.implements Ladbr;
.implements Lacwp;
.implements Ladfk;


# instance fields
.field public final a:Lacvx;

.field public final b:Lacwc;

.field public final c:Ladbe;

.field public final d:Ladbg;

.field private final f:Ladbg;


# direct methods
.method public constructor <init>(Lacvx;I)V
    .locals 1

    .line 1
    invoke-direct {p0, p2}, Ladcv;-><init>(I)V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladbs;->a:Lacvx;

    .line 5
    .line 6
    sget-boolean p2, Ladck;->a:Z

    .line 7
    .line 8
    invoke-interface {p1}, Lacvx;->dm()Lacwc;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iput-object p1, p0, Ladbs;->b:Lacwc;

    .line 13
    .line 14
    sget-object p1, Ladbh;->a:Ladbh;

    .line 15
    .line 16
    new-instance p2, Ladbe;

    .line 17
    .line 18
    const v0, 0x1fffffff

    .line 19
    .line 20
    .line 21
    invoke-direct {p2, v0, p1}, Ladbe;-><init>(ILacyz;)V

    .line 22
    .line 23
    .line 24
    iput-object p2, p0, Ladbs;->c:Ladbe;

    .line 25
    .line 26
    sget-object p2, Ladbj;->a:Ladbj;

    .line 27
    .line 28
    new-instance v0, Ladbg;

    .line 29
    .line 30
    invoke-direct {v0, p2, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 31
    .line 32
    .line 33
    iput-object v0, p0, Ladbs;->d:Ladbg;

    .line 34
    .line 35
    new-instance p2, Ladbg;

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    invoke-direct {p2, v0, p1}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 39
    .line 40
    .line 41
    iput-object p2, p0, Ladbs;->f:Ladbg;

    .line 42
    .line 43
    return-void
.end method

.method private final J()Ladcz;
    .locals 4

    .line 1
    iget-object v0, p0, Ladbs;->b:Lacwc;

    .line 2
    .line 3
    sget-object v1, Ladds;->d:Lcin;

    .line 4
    .line 5
    invoke-interface {v0, v1}, Lacwc;->get(Lacwb;)Lacwa;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ladds;

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    new-instance v2, Ladbv;

    .line 15
    .line 16
    invoke-direct {v2, p0}, Ladbv;-><init>(Ladbs;)V

    .line 17
    .line 18
    .line 19
    const/4 v3, 0x1

    .line 20
    invoke-static {v0, v3, v2}, Lacyz;->A(Ladds;ZLaddv;)Ladcz;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    iget-object p0, p0, Ladbs;->f:Ladbg;

    .line 25
    .line 26
    invoke-virtual {p0, v1, v0}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 27
    .line 28
    .line 29
    move-object v1, v0

    .line 30
    :cond_0
    return-object v1
.end method

.method private final K(I)V
    .locals 4

    .line 1
    :goto_0
    iget-object v0, p0, Ladbs;->c:Ladbe;

    .line 2
    .line 3
    iget v1, v0, Ladbe;->b:I

    .line 4
    .line 5
    shr-int/lit8 v2, v1, 0x1d

    .line 6
    .line 7
    if-eqz v2, :cond_6

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    if-ne v2, v0, :cond_5

    .line 11
    .line 12
    sget-boolean v1, Ladck;->a:Z

    .line 13
    .line 14
    invoke-virtual {p0}, Ladcv;->u()Lacvx;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const/4 v2, 0x4

    .line 19
    if-ne p1, v2, :cond_0

    .line 20
    .line 21
    move v2, v0

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    const/4 v2, 0x0

    .line 24
    :goto_1
    if-nez v2, :cond_4

    .line 25
    .line 26
    instance-of v3, v1, Ladlf;

    .line 27
    .line 28
    if-eqz v3, :cond_4

    .line 29
    .line 30
    invoke-static {p1}, Lacyo;->aQ(I)Z

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    iget v3, p0, Ladcv;->e:I

    .line 35
    .line 36
    invoke-static {v3}, Lacyo;->aQ(I)Z

    .line 37
    .line 38
    .line 39
    move-result v3

    .line 40
    if-ne p1, v3, :cond_4

    .line 41
    .line 42
    check-cast v1, Ladlf;

    .line 43
    .line 44
    iget-object p1, v1, Ladlf;->a:Ladcf;

    .line 45
    .line 46
    invoke-virtual {v1}, Ladlf;->dm()Lacwc;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    :try_start_0
    invoke-virtual {p1, v1}, Ladcf;->b(Lacwc;)Z

    .line 51
    .line 52
    .line 53
    move-result v2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_3

    .line 54
    if-eqz v2, :cond_1

    .line 55
    .line 56
    :try_start_1
    invoke-virtual {p1, v1, p0}, Ladcf;->a(Lacwc;Ljava/lang/Runnable;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 57
    .line 58
    .line 59
    goto :goto_3

    .line 60
    :catchall_0
    move-exception p0

    .line 61
    new-instance v0, Ladct;

    .line 62
    .line 63
    invoke-direct {v0, p0, p1, v1}, Ladct;-><init>(Ljava/lang/Throwable;Ladcf;Lacwc;)V

    .line 64
    .line 65
    .line 66
    throw v0

    .line 67
    :cond_1
    sget-object p1, Ladfd;->a:Ljava/lang/ThreadLocal;

    .line 68
    .line 69
    invoke-static {}, Ladfd;->a()Laddd;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    invoke-virtual {p1}, Laddd;->o()Z

    .line 74
    .line 75
    .line 76
    move-result v1

    .line 77
    if-eqz v1, :cond_2

    .line 78
    .line 79
    invoke-virtual {p1, p0}, Laddd;->m(Ladcv;)V

    .line 80
    .line 81
    .line 82
    goto :goto_3

    .line 83
    :cond_2
    invoke-virtual {p1, v0}, Laddd;->n(Z)V

    .line 84
    .line 85
    .line 86
    :try_start_2
    invoke-virtual {p0}, Ladcv;->u()Lacvx;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    invoke-static {p0, v1, v0}, Lacyo;->aP(Ladcv;Lacvx;Z)V

    .line 91
    .line 92
    .line 93
    :goto_2
    invoke-virtual {p1}, Laddd;->q()Z

    .line 94
    .line 95
    .line 96
    move-result v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 97
    if-eqz v1, :cond_3

    .line 98
    .line 99
    goto :goto_2

    .line 100
    :catchall_1
    move-exception v1

    .line 101
    :try_start_3
    invoke-virtual {p0, v1}, Ladcv;->I(Ljava/lang/Throwable;)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 102
    .line 103
    .line 104
    :cond_3
    invoke-virtual {p1, v0}, Laddd;->l(Z)V

    .line 105
    .line 106
    .line 107
    goto :goto_3

    .line 108
    :catchall_2
    move-exception p0

    .line 109
    invoke-virtual {p1, v0}, Laddd;->l(Z)V

    .line 110
    .line 111
    .line 112
    throw p0

    .line 113
    :catchall_3
    move-exception p0

    .line 114
    new-instance v0, Ladct;

    .line 115
    .line 116
    invoke-direct {v0, p0, p1, v1}, Ladct;-><init>(Ljava/lang/Throwable;Ladcf;Lacwc;)V

    .line 117
    .line 118
    .line 119
    throw v0

    .line 120
    :cond_4
    invoke-static {p0, v1, v2}, Lacyo;->aP(Ladcv;Lacvx;Z)V

    .line 121
    .line 122
    .line 123
    goto :goto_3

    .line 124
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 125
    .line 126
    const-string p1, "Already resumed"

    .line 127
    .line 128
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 129
    .line 130
    .line 131
    throw p0

    .line 132
    :cond_6
    const v2, 0x1fffffff

    .line 133
    .line 134
    .line 135
    and-int/2addr v2, v1

    .line 136
    const/high16 v3, 0x40000000    # 2.0f

    .line 137
    .line 138
    add-int/2addr v2, v3

    .line 139
    invoke-virtual {v0, v1, v2}, Ladbe;->d(II)Z

    .line 140
    .line 141
    .line 142
    move-result v0

    .line 143
    if-eqz v0, :cond_7

    .line 144
    .line 145
    :goto_3
    return-void

    .line 146
    :cond_7
    goto/16 :goto_0
.end method

.method private static final L(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 3

    .line 1
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 2
    .line 3
    const-string v1, "It\'s prohibited to register multiple handlers, tried to register "

    .line 4
    .line 5
    const-string v2, ", already has "

    .line 6
    .line 7
    invoke-static {p1, p0, v1, v2}, La;->cj(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    invoke-direct {v0, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    throw v0
.end method

.method private static final M(Laden;Ljava/lang/Object;ILacxx;)Ljava/lang/Object;
    .locals 2

    .line 1
    instance-of v0, p1, Ladca;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-boolean p0, Ladck;->a:Z

    .line 6
    .line 7
    goto :goto_1

    .line 8
    :cond_0
    invoke-static {p2}, Lacyo;->aQ(I)Z

    .line 9
    .line 10
    .line 11
    move-result p2

    .line 12
    if-eqz p2, :cond_3

    .line 13
    .line 14
    const/4 p2, 0x0

    .line 15
    if-nez p3, :cond_1

    .line 16
    .line 17
    instance-of p3, p0, Ladbq;

    .line 18
    .line 19
    if-eqz p3, :cond_3

    .line 20
    .line 21
    move-object p3, p2

    .line 22
    :cond_1
    instance-of v0, p0, Ladbq;

    .line 23
    .line 24
    new-instance v1, Ladbz;

    .line 25
    .line 26
    if-eqz v0, :cond_2

    .line 27
    .line 28
    check-cast p0, Ladbq;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_2
    move-object p0, p2

    .line 32
    :goto_0
    invoke-direct {v1, p1, p0, p3, p2}, Ladbz;-><init>(Ljava/lang/Object;Ladbq;Lacxx;Ljava/lang/Throwable;)V

    .line 33
    .line 34
    .line 35
    move-object p1, v1

    .line 36
    :cond_3
    :goto_1
    return-object p1
.end method

.method private final N(Ladla;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ladbs;->c:Ladbe;

    .line 2
    .line 3
    iget v0, v0, Ladbe;->b:I

    .line 4
    .line 5
    const v1, 0x1fffffff

    .line 6
    .line 7
    .line 8
    and-int/2addr v0, v1

    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    :try_start_0
    iget-object v1, p0, Ladbs;->b:Lacwc;

    .line 12
    .line 13
    invoke-virtual {p1, v0, v1}, Ladla;->k(ILacwc;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :catchall_0
    move-exception p1

    .line 18
    iget-object v0, p0, Ladbs;->b:Lacwc;

    .line 19
    .line 20
    new-instance v1, Ladcb;

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    const-string v2, "Exception in invokeOnCancellation handler for "

    .line 30
    .line 31
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-direct {v1, p0, p1}, Ladcb;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 36
    .line 37
    .line 38
    invoke-static {v0, v1}, Ladcl;->n(Lacwc;Ljava/lang/Throwable;)V

    .line 39
    .line 40
    .line 41
    :goto_0
    return-void

    .line 42
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 43
    .line 44
    const-string p1, "The index for Segment.onCancellation(..) is broken"

    .line 45
    .line 46
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw p0
.end method


# virtual methods
.method public final A()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ladbs;->J()Ladcz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ladbs;->k()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-interface {v0}, Ladcz;->jA()V

    .line 14
    .line 15
    .line 16
    iget-object p0, p0, Ladbs;->f:Ladbg;

    .line 17
    .line 18
    sget-object v0, Ladem;->a:Ladem;

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Ladbg;->c(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    :cond_0
    return-void
.end method

.method public final B(Ljava/lang/Object;)V
    .locals 6

    .line 1
    sget-boolean v0, Ladck;->a:Z

    .line 2
    .line 3
    :goto_0
    iget-object v0, p0, Ladbs;->d:Ladbg;

    .line 4
    .line 5
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    const-string v2, "null cannot be cast to non-null type kotlinx.coroutines.CancelHandler"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    if-eqz v1, :cond_8

    .line 11
    .line 12
    instance-of v4, v1, Ladbj;

    .line 13
    .line 14
    if-eqz v4, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0, v1, p1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_c

    .line 21
    .line 22
    return-void

    .line 23
    :cond_0
    instance-of v4, v1, Ladbq;

    .line 24
    .line 25
    if-nez v4, :cond_b

    .line 26
    .line 27
    instance-of v4, v1, Ladla;

    .line 28
    .line 29
    if-nez v4, :cond_b

    .line 30
    .line 31
    instance-of v4, v1, Ladca;

    .line 32
    .line 33
    if-eqz v4, :cond_4

    .line 34
    .line 35
    move-object v0, v1

    .line 36
    check-cast v0, Ladca;

    .line 37
    .line 38
    invoke-virtual {v0}, Ladca;->a()Z

    .line 39
    .line 40
    .line 41
    move-result v2

    .line 42
    if-nez v2, :cond_1

    .line 43
    .line 44
    invoke-static {p1, v1}, Ladbs;->L(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :cond_1
    instance-of v1, v1, Ladbu;

    .line 48
    .line 49
    if-eqz v1, :cond_a

    .line 50
    .line 51
    iget-object v0, v0, Ladca;->b:Ljava/lang/Throwable;

    .line 52
    .line 53
    instance-of v1, p1, Ladbq;

    .line 54
    .line 55
    if-eqz v1, :cond_2

    .line 56
    .line 57
    check-cast p1, Ladbq;

    .line 58
    .line 59
    invoke-virtual {p0, p1, v0}, Ladbs;->w(Ladbq;Ljava/lang/Throwable;)V

    .line 60
    .line 61
    .line 62
    goto :goto_3

    .line 63
    :cond_2
    if-nez p1, :cond_3

    .line 64
    .line 65
    const-string p1, "null cannot be cast to non-null type kotlinx.coroutines.internal.Segment<*>"

    .line 66
    .line 67
    invoke-static {p1}, Lacyo;->h(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    move-object p1, v3

    .line 71
    :cond_3
    check-cast p1, Ladla;

    .line 72
    .line 73
    invoke-direct {p0, p1}, Ladbs;->N(Ladla;)V

    .line 74
    .line 75
    .line 76
    goto :goto_3

    .line 77
    :cond_4
    instance-of v4, v1, Ladbz;

    .line 78
    .line 79
    if-eqz v4, :cond_8

    .line 80
    .line 81
    move-object v4, v1

    .line 82
    check-cast v4, Ladbz;

    .line 83
    .line 84
    iget-object v5, v4, Ladbz;->b:Ladbq;

    .line 85
    .line 86
    if-eqz v5, :cond_5

    .line 87
    .line 88
    invoke-static {p1, v1}, Ladbs;->L(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    :cond_5
    instance-of v5, p1, Ladla;

    .line 92
    .line 93
    if-nez v5, :cond_a

    .line 94
    .line 95
    if-nez p1, :cond_6

    .line 96
    .line 97
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 98
    .line 99
    .line 100
    move-object v2, v3

    .line 101
    goto :goto_1

    .line 102
    :cond_6
    move-object v2, p1

    .line 103
    :goto_1
    check-cast v2, Ladbq;

    .line 104
    .line 105
    invoke-virtual {v4}, Ladbz;->a()Z

    .line 106
    .line 107
    .line 108
    move-result v5

    .line 109
    if-eqz v5, :cond_7

    .line 110
    .line 111
    iget-object p1, v4, Ladbz;->e:Ljava/lang/Throwable;

    .line 112
    .line 113
    invoke-virtual {p0, v2, p1}, Ladbs;->w(Ladbq;Ljava/lang/Throwable;)V

    .line 114
    .line 115
    .line 116
    goto :goto_3

    .line 117
    :cond_7
    const/16 v5, 0x1d

    .line 118
    .line 119
    invoke-static {v4, v2, v3, v5}, Ladbz;->b(Ladbz;Ladbq;Ljava/lang/Throwable;I)Ladbz;

    .line 120
    .line 121
    .line 122
    move-result-object v2

    .line 123
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 124
    .line 125
    .line 126
    move-result v0

    .line 127
    if-eqz v0, :cond_c

    .line 128
    .line 129
    goto :goto_3

    .line 130
    :cond_8
    instance-of v4, p1, Ladla;

    .line 131
    .line 132
    if-nez v4, :cond_a

    .line 133
    .line 134
    if-nez p1, :cond_9

    .line 135
    .line 136
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 137
    .line 138
    .line 139
    move-object v2, v3

    .line 140
    goto :goto_2

    .line 141
    :cond_9
    move-object v2, p1

    .line 142
    :goto_2
    check-cast v2, Ladbq;

    .line 143
    .line 144
    new-instance v4, Ladbz;

    .line 145
    .line 146
    invoke-direct {v4, v1, v2, v3, v3}, Ladbz;-><init>(Ljava/lang/Object;Ladbq;Lacxx;Ljava/lang/Throwable;)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v0, v1, v4}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 150
    .line 151
    .line 152
    move-result v0

    .line 153
    if-eqz v0, :cond_c

    .line 154
    .line 155
    :cond_a
    :goto_3
    return-void

    .line 156
    :cond_b
    invoke-static {p1, v1}, Ladbs;->L(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    :cond_c
    goto/16 :goto_0
.end method

.method public final C()V
    .locals 5

    .line 1
    iget-object v0, p0, Ladbs;->a:Lacvx;

    .line 2
    .line 3
    instance-of v1, v0, Ladlf;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    check-cast v0, Ladlf;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move-object v0, v2

    .line 12
    :goto_0
    if-eqz v0, :cond_5

    .line 13
    .line 14
    :goto_1
    iget-object v1, v0, Ladlf;->f:Ladbg;

    .line 15
    .line 16
    iget-object v3, v1, Ladbg;->a:Ljava/lang/Object;

    .line 17
    .line 18
    sget-object v4, Ladlg;->b:Ladme;

    .line 19
    .line 20
    if-ne v3, v4, :cond_1

    .line 21
    .line 22
    invoke-virtual {v1, v4, p0}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-nez v1, :cond_2

    .line 27
    .line 28
    goto :goto_1

    .line 29
    :cond_1
    instance-of v0, v3, Ljava/lang/Throwable;

    .line 30
    .line 31
    if-eqz v0, :cond_4

    .line 32
    .line 33
    invoke-virtual {v1, v3, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_3

    .line 38
    .line 39
    move-object v2, v3

    .line 40
    check-cast v2, Ljava/lang/Throwable;

    .line 41
    .line 42
    :cond_2
    if-eqz v2, :cond_5

    .line 43
    .line 44
    invoke-virtual {p0}, Ladbs;->y()V

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, v2}, Ladbs;->m(Ljava/lang/Throwable;)V

    .line 48
    .line 49
    .line 50
    goto :goto_2

    .line 51
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 52
    .line 53
    const-string v0, "Failed requirement."

    .line 54
    .line 55
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    throw p0

    .line 59
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 60
    .line 61
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    const-string v1, "Inconsistent state "

    .line 69
    .line 70
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 75
    .line 76
    .line 77
    throw p0

    .line 78
    :cond_5
    :goto_2
    return-void
.end method

.method public final D(Ljava/lang/Object;ILacxx;)V
    .locals 3

    .line 1
    :goto_0
    iget-object v0, p0, Ladbs;->d:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-static {v1}, Ladcl;->t(Ljava/lang/Object;)I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    const/4 p2, 0x1

    .line 12
    if-ne v2, p2, :cond_0

    .line 13
    .line 14
    check-cast v1, Ladbu;

    .line 15
    .line 16
    iget-object p2, v1, Ladbu;->a:Ladbd;

    .line 17
    .line 18
    invoke-virtual {p2}, Ladbd;->b()Z

    .line 19
    .line 20
    .line 21
    move-result p2

    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    if-eqz p3, :cond_2

    .line 25
    .line 26
    iget-object p2, v1, Ladbu;->b:Ljava/lang/Throwable;

    .line 27
    .line 28
    invoke-virtual {p0, p3, p2, p1}, Ladbs;->x(Lacxx;Ljava/lang/Throwable;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 33
    .line 34
    invoke-static {p1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const-string p2, "Already resumed, but proposed with update "

    .line 42
    .line 43
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_1
    move-object v2, v1

    .line 52
    check-cast v2, Laden;

    .line 53
    .line 54
    invoke-static {v2, p1, p2, p3}, Ladbs;->M(Laden;Ljava/lang/Object;ILacxx;)Ljava/lang/Object;

    .line 55
    .line 56
    .line 57
    move-result-object v2

    .line 58
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v0

    .line 62
    if-eqz v0, :cond_3

    .line 63
    .line 64
    invoke-virtual {p0}, Ladbs;->z()V

    .line 65
    .line 66
    .line 67
    invoke-direct {p0, p2}, Ladbs;->K(I)V

    .line 68
    .line 69
    .line 70
    :cond_2
    :goto_1
    return-void

    .line 71
    :cond_3
    goto :goto_0
.end method

.method public final E()Z
    .locals 2

    .line 1
    iget v0, p0, Ladbs;->e:I

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne v0, v1, :cond_1

    .line 5
    .line 6
    iget-object p0, p0, Ladbs;->a:Lacvx;

    .line 7
    .line 8
    if-nez p0, :cond_0

    .line 9
    .line 10
    const-string v0, "null cannot be cast to non-null type kotlinx.coroutines.internal.DispatchedContinuation<*>"

    .line 11
    .line 12
    invoke-static {v0}, Lacyo;->h(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    :cond_0
    check-cast p0, Ladlf;

    .line 16
    .line 17
    iget-object p0, p0, Ladlf;->f:Ladbg;

    .line 18
    .line 19
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 20
    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final F(Ladla;I)V
    .locals 4

    .line 1
    :goto_0
    iget-object v0, p0, Ladbs;->c:Ladbe;

    .line 2
    .line 3
    iget v1, v0, Ladbe;->b:I

    .line 4
    .line 5
    const v2, 0x1fffffff

    .line 6
    .line 7
    .line 8
    and-int v3, v1, v2

    .line 9
    .line 10
    if-ne v3, v2, :cond_1

    .line 11
    .line 12
    shr-int/lit8 v2, v1, 0x1d

    .line 13
    .line 14
    shl-int/lit8 v2, v2, 0x1d

    .line 15
    .line 16
    add-int/2addr v2, p2

    .line 17
    invoke-virtual {v0, v1, v2}, Ladbe;->d(II)Z

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    invoke-virtual {p0, p1}, Ladbs;->B(Ljava/lang/Object;)V

    .line 24
    .line 25
    .line 26
    return-void

    .line 27
    :cond_0
    goto :goto_0

    .line 28
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 29
    .line 30
    const-string p1, "invokeOnCancellation should be called at most once"

    .line 31
    .line 32
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    throw p0
.end method

.method public final G(Ljava/lang/Throwable;)V
    .locals 5

    .line 1
    :goto_0
    iget-object v0, p0, Ladbs;->d:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_2

    .line 7
    .line 8
    instance-of v3, v1, Laden;

    .line 9
    .line 10
    if-nez v3, :cond_5

    .line 11
    .line 12
    instance-of v3, v1, Ladca;

    .line 13
    .line 14
    if-nez v3, :cond_4

    .line 15
    .line 16
    instance-of v3, v1, Ladbz;

    .line 17
    .line 18
    if-eqz v3, :cond_2

    .line 19
    .line 20
    move-object v3, v1

    .line 21
    check-cast v3, Ladbz;

    .line 22
    .line 23
    invoke-virtual {v3}, Ladbz;->a()Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    if-nez v4, :cond_1

    .line 28
    .line 29
    const/16 v4, 0xf

    .line 30
    .line 31
    invoke-static {v3, v2, p1, v4}, Ladbz;->b(Ladbz;Ladbq;Ljava/lang/Throwable;I)Ladbz;

    .line 32
    .line 33
    .line 34
    move-result-object v2

    .line 35
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_3

    .line 40
    .line 41
    iget-object v0, v3, Ladbz;->b:Ladbq;

    .line 42
    .line 43
    if-eqz v0, :cond_0

    .line 44
    .line 45
    invoke-virtual {p0, v0, p1}, Ladbs;->w(Ladbq;Ljava/lang/Throwable;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    iget-object v0, v3, Ladbz;->c:Lacxx;

    .line 49
    .line 50
    if-eqz v0, :cond_4

    .line 51
    .line 52
    iget-object v1, v3, Ladbz;->a:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-virtual {p0, v0, p1, v1}, Ladbs;->x(Lacxx;Ljava/lang/Throwable;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 59
    .line 60
    const-string p1, "Must be called at most once"

    .line 61
    .line 62
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    throw p0

    .line 66
    :cond_2
    new-instance v3, Ladbz;

    .line 67
    .line 68
    invoke-direct {v3, v1, v2, v2, p1}, Ladbz;-><init>(Ljava/lang/Object;Ladbq;Lacxx;Ljava/lang/Throwable;)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v0, v1, v3}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 72
    .line 73
    .line 74
    move-result v0

    .line 75
    if-nez v0, :cond_4

    .line 76
    .line 77
    :cond_3
    goto :goto_0

    .line 78
    :cond_4
    :goto_1
    return-void

    .line 79
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 80
    .line 81
    const-string p1, "Not completed"

    .line 82
    .line 83
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    throw p0
.end method

.method public final H(Ljava/lang/Object;Lacxx;)Ladme;
    .locals 4

    .line 1
    :goto_0
    iget-object v0, p0, Ladbs;->d:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v1, :cond_1

    .line 6
    .line 7
    instance-of v2, v1, Laden;

    .line 8
    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    move-object v2, v1

    .line 12
    check-cast v2, Laden;

    .line 13
    .line 14
    iget v3, p0, Ladbs;->e:I

    .line 15
    .line 16
    invoke-static {v2, p1, v3, p2}, Ladbs;->M(Laden;Ljava/lang/Object;ILacxx;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    invoke-virtual {p0}, Ladbs;->z()V

    .line 27
    .line 28
    .line 29
    sget-object p0, Ladbt;->a:Ladme;

    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_0
    goto :goto_0

    .line 33
    :cond_1
    const/4 p0, 0x0

    .line 34
    :goto_1
    return-object p0
.end method

.method public final dm()Lacwc;
    .locals 0

    .line 1
    iget-object p0, p0, Ladbs;->b:Lacwc;

    .line 2
    .line 3
    return-object p0
.end method

.method public final dn()Ljava/lang/StackTraceElement;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final do()Lacwp;
    .locals 1

    .line 1
    iget-object p0, p0, Ladbs;->a:Lacvx;

    .line 2
    .line 3
    instance-of v0, p0, Lacwp;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lacwp;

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

.method public final dp(Ljava/lang/Object;)V
    .locals 2

    .line 1
    invoke-static {p1}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_1

    .line 6
    .line 7
    new-instance p1, Ladca;

    .line 8
    .line 9
    sget-boolean v1, Ladck;->b:Z

    .line 10
    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    invoke-static {v0, p0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    :cond_0
    const/4 v1, 0x0

    .line 18
    invoke-direct {p1, v0, v1}, Ladca;-><init>(Ljava/lang/Throwable;Z)V

    .line 19
    .line 20
    .line 21
    :cond_1
    iget v0, p0, Ladbs;->e:I

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-virtual {p0, p1, v0, v1}, Ladbs;->D(Ljava/lang/Object;ILacxx;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final e(Ljava/lang/Object;)V
    .locals 0

    .line 1
    sget-boolean p1, Ladck;->a:Z

    .line 2
    .line 3
    iget p1, p0, Ladbs;->e:I

    .line 4
    .line 5
    invoke-direct {p0, p1}, Ladbs;->K(I)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public final f(Lacxs;)V
    .locals 2

    .line 1
    new-instance v0, Ladda;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p1, v1}, Ladda;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ladbs;->B(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final g(Ljava/lang/Object;Lacxs;)V
    .locals 3

    .line 1
    iget v0, p0, Ladbs;->e:I

    .line 2
    .line 3
    new-instance v1, Ladnm;

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    invoke-direct {v1, p2, v2}, Ladnm;-><init>(Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p0, p1, v0, v1}, Ladbs;->D(Ljava/lang/Object;ILacxx;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final h(Ljava/lang/Object;Lacxx;)V
    .locals 1

    .line 1
    iget v0, p0, Ladbs;->e:I

    .line 2
    .line 3
    invoke-virtual {p0, p1, v0, p2}, Ladbs;->D(Ljava/lang/Object;ILacxx;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final i(Ladcf;Ljava/lang/Object;)V
    .locals 3

    .line 1
    iget-object v0, p0, Ladbs;->a:Lacvx;

    .line 2
    .line 3
    instance-of v1, v0, Ladlf;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    check-cast v0, Ladlf;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move-object v0, v2

    .line 12
    :goto_0
    if-eqz v0, :cond_1

    .line 13
    .line 14
    iget-object v0, v0, Ladlf;->a:Ladcf;

    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_1
    move-object v0, v2

    .line 18
    :goto_1
    if-ne v0, p1, :cond_2

    .line 19
    .line 20
    const/4 p1, 0x4

    .line 21
    goto :goto_2

    .line 22
    :cond_2
    iget p1, p0, Ladbs;->e:I

    .line 23
    .line 24
    :goto_2
    invoke-virtual {p0, p2, p1, v2}, Ladbs;->D(Ljava/lang/Object;ILacxx;)V

    .line 25
    .line 26
    .line 27
    return-void
.end method

.method public final j()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Ladbs;->o()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p0, p0, Laden;

    .line 6
    .line 7
    return p0
.end method

.method public final k()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Ladbs;->o()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    instance-of p0, p0, Laden;

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x1

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x0

    .line 12
    :goto_0
    return p0
.end method

.method public final l(Ljava/lang/Object;Lacxx;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Ladbs;->H(Ljava/lang/Object;Lacxx;)Ladme;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final m(Ljava/lang/Throwable;)V
    .locals 5

    .line 1
    :goto_0
    iget-object v0, p0, Ladbs;->d:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    instance-of v2, v1, Laden;

    .line 6
    .line 7
    if-eqz v2, :cond_3

    .line 8
    .line 9
    instance-of v2, v1, Ladbq;

    .line 10
    .line 11
    new-instance v3, Ladbu;

    .line 12
    .line 13
    const/4 v4, 0x1

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    instance-of v2, v1, Ladla;

    .line 17
    .line 18
    if-nez v2, :cond_0

    .line 19
    .line 20
    const/4 v4, 0x0

    .line 21
    :cond_0
    invoke-direct {v3, p0, p1, v4}, Ladbu;-><init>(Lacvx;Ljava/lang/Throwable;Z)V

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v1, v3}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 25
    .line 26
    .line 27
    move-result v0

    .line 28
    if-eqz v0, :cond_4

    .line 29
    .line 30
    move-object v0, v1

    .line 31
    check-cast v0, Laden;

    .line 32
    .line 33
    if-eqz v0, :cond_2

    .line 34
    .line 35
    instance-of v2, v0, Ladbq;

    .line 36
    .line 37
    if-eqz v2, :cond_1

    .line 38
    .line 39
    check-cast v1, Ladbq;

    .line 40
    .line 41
    invoke-virtual {p0, v1, p1}, Ladbs;->w(Ladbq;Ljava/lang/Throwable;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_1
    instance-of p1, v0, Ladla;

    .line 46
    .line 47
    if-eqz p1, :cond_2

    .line 48
    .line 49
    check-cast v1, Ladla;

    .line 50
    .line 51
    invoke-direct {p0, v1}, Ladbs;->N(Ladla;)V

    .line 52
    .line 53
    .line 54
    :cond_2
    :goto_1
    invoke-virtual {p0}, Ladbs;->z()V

    .line 55
    .line 56
    .line 57
    iget p1, p0, Ladbs;->e:I

    .line 58
    .line 59
    invoke-direct {p0, p1}, Ladbs;->K(I)V

    .line 60
    .line 61
    .line 62
    :cond_3
    return-void

    .line 63
    :cond_4
    goto :goto_0
.end method

.method public final n()Ljava/lang/Object;
    .locals 5

    .line 1
    invoke-virtual {p0}, Ladbs;->E()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    :goto_0
    iget-object v1, p0, Ladbs;->c:Ladbe;

    .line 6
    .line 7
    iget v2, v1, Ladbe;->b:I

    .line 8
    .line 9
    shr-int/lit8 v3, v2, 0x1d

    .line 10
    .line 11
    if-eqz v3, :cond_6

    .line 12
    .line 13
    const/4 v1, 0x2

    .line 14
    if-ne v3, v1, :cond_5

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-virtual {p0}, Ladbs;->C()V

    .line 19
    .line 20
    .line 21
    :cond_0
    invoke-virtual {p0}, Ladbs;->o()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    instance-of v1, v0, Ladca;

    .line 26
    .line 27
    if-eqz v1, :cond_2

    .line 28
    .line 29
    check-cast v0, Ladca;

    .line 30
    .line 31
    iget-object v0, v0, Ladca;->b:Ljava/lang/Throwable;

    .line 32
    .line 33
    sget-boolean v1, Ladck;->b:Z

    .line 34
    .line 35
    if-eqz v1, :cond_1

    .line 36
    .line 37
    invoke-static {v0, p0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    throw p0

    .line 42
    :cond_1
    throw v0

    .line 43
    :cond_2
    iget v1, p0, Ladbs;->e:I

    .line 44
    .line 45
    invoke-static {v1}, Lacyo;->aQ(I)Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_4

    .line 50
    .line 51
    iget-object v1, p0, Ladbs;->b:Lacwc;

    .line 52
    .line 53
    sget-object v2, Ladds;->d:Lcin;

    .line 54
    .line 55
    invoke-interface {v1, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 56
    .line 57
    .line 58
    move-result-object v1

    .line 59
    check-cast v1, Ladds;

    .line 60
    .line 61
    if-eqz v1, :cond_4

    .line 62
    .line 63
    invoke-interface {v1}, Ladds;->jO()Z

    .line 64
    .line 65
    .line 66
    move-result v2

    .line 67
    if-nez v2, :cond_4

    .line 68
    .line 69
    invoke-interface {v1}, Ladds;->p()Ljava/util/concurrent/CancellationException;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-virtual {p0, v0}, Ladcv;->G(Ljava/lang/Throwable;)V

    .line 74
    .line 75
    .line 76
    sget-boolean v1, Ladck;->b:Z

    .line 77
    .line 78
    if-eqz v1, :cond_3

    .line 79
    .line 80
    invoke-static {v0, p0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    throw p0

    .line 85
    :cond_3
    throw v0

    .line 86
    :cond_4
    invoke-virtual {p0, v0}, Ladcv;->p(Ljava/lang/Object;)Ljava/lang/Object;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    goto :goto_1

    .line 91
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 92
    .line 93
    const-string v0, "Already suspended"

    .line 94
    .line 95
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    throw p0

    .line 99
    :cond_6
    const v3, 0x1fffffff

    .line 100
    .line 101
    .line 102
    and-int/2addr v3, v2

    .line 103
    const/high16 v4, 0x20000000

    .line 104
    .line 105
    add-int/2addr v3, v4

    .line 106
    invoke-virtual {v1, v2, v3}, Ladbe;->d(II)Z

    .line 107
    .line 108
    .line 109
    move-result v1

    .line 110
    if-eqz v1, :cond_9

    .line 111
    .line 112
    invoke-virtual {p0}, Ladbs;->v()Ladcz;

    .line 113
    .line 114
    .line 115
    move-result-object v1

    .line 116
    if-nez v1, :cond_7

    .line 117
    .line 118
    invoke-direct {p0}, Ladbs;->J()Ladcz;

    .line 119
    .line 120
    .line 121
    :cond_7
    if-eqz v0, :cond_8

    .line 122
    .line 123
    invoke-virtual {p0}, Ladbs;->C()V

    .line 124
    .line 125
    .line 126
    :cond_8
    sget-object p0, Lacwf;->a:Lacwf;

    .line 127
    .line 128
    :goto_1
    return-object p0

    .line 129
    :cond_9
    goto :goto_0
.end method

.method public final o()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Ladbs;->d:Ladbg;

    .line 2
    .line 3
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    return-object p0
.end method

.method public final p(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    instance-of p0, p1, Ladbz;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladbz;

    .line 6
    .line 7
    iget-object p1, p1, Ladbz;->a:Ljava/lang/Object;

    .line 8
    .line 9
    :cond_0
    return-object p1
.end method

.method public final q()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ladbs;->o()Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method protected r()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "CancellableContinuation"

    .line 2
    .line 3
    return-object p0
.end method

.method public s(Ladds;)Ljava/lang/Throwable;
    .locals 0

    .line 1
    invoke-interface {p1}, Ladds;->p()Ljava/util/concurrent/CancellationException;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final t(Ljava/lang/Object;)Ljava/lang/Throwable;
    .locals 1

    .line 1
    invoke-super {p0, p1}, Ladcv;->t(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Ladbs;->a:Lacvx;

    .line 8
    .line 9
    sget-boolean v0, Ladck;->b:Z

    .line 10
    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    instance-of v0, p0, Lacwp;

    .line 14
    .line 15
    if-eqz v0, :cond_1

    .line 16
    .line 17
    check-cast p0, Lacwp;

    .line 18
    .line 19
    invoke-static {p1, p0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p1, 0x0

    .line 25
    :cond_1
    :goto_0
    return-object p1
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    iget-object v0, p0, Ladbs;->a:Lacvx;

    .line 2
    .line 3
    invoke-static {v0}, Ladcl;->c(Lacvx;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {p0}, Ladbs;->o()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-static {v1}, Ladcl;->t(Ljava/lang/Object;)I

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    const/4 v2, 0x1

    .line 18
    if-eq v1, v2, :cond_0

    .line 19
    .line 20
    const-string v1, "Completed"

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const-string v1, "Cancelled"

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    const-string v1, "Active"

    .line 27
    .line 28
    :goto_0
    invoke-virtual {p0}, Ladbs;->r()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-static {p0}, Ladcl;->b(Ljava/lang/Object;)Ljava/lang/String;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    new-instance v3, Ljava/lang/StringBuilder;

    .line 37
    .line 38
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 39
    .line 40
    .line 41
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 42
    .line 43
    .line 44
    const/16 v2, 0x28

    .line 45
    .line 46
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 50
    .line 51
    .line 52
    const-string v0, "){"

    .line 53
    .line 54
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 55
    .line 56
    .line 57
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    const-string v0, "}@"

    .line 61
    .line 62
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 63
    .line 64
    .line 65
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 66
    .line 67
    .line 68
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0
.end method

.method public final u()Lacvx;
    .locals 0

    .line 1
    iget-object p0, p0, Ladbs;->a:Lacvx;

    .line 2
    .line 3
    return-object p0
.end method

.method public final v()Ladcz;
    .locals 0

    .line 1
    iget-object p0, p0, Ladbs;->f:Ladbg;

    .line 2
    .line 3
    iget-object p0, p0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Ladcz;

    .line 6
    .line 7
    return-object p0
.end method

.method public final w(Ladbq;Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    :try_start_0
    invoke-interface {p1, p2}, Ladbq;->b(Ljava/lang/Throwable;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 2
    .line 3
    .line 4
    goto :goto_0

    .line 5
    :catchall_0
    move-exception p1

    .line 6
    iget-object p2, p0, Ladbs;->b:Lacwc;

    .line 7
    .line 8
    new-instance v0, Ladcb;

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const-string v1, "Exception in invokeOnCancellation handler for "

    .line 18
    .line 19
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-direct {v0, p0, p1}, Ladcb;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    invoke-static {p2, v0}, Ladcl;->n(Lacwc;Ljava/lang/Throwable;)V

    .line 27
    .line 28
    .line 29
    :goto_0
    return-void
.end method

.method public final x(Lacxx;Ljava/lang/Throwable;Ljava/lang/Object;)V
    .locals 1

    .line 1
    :try_start_0
    iget-object v0, p0, Ladbs;->b:Lacwc;

    .line 2
    .line 3
    invoke-interface {p1, p2, p3, v0}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 4
    .line 5
    .line 6
    goto :goto_0

    .line 7
    :catchall_0
    move-exception p1

    .line 8
    iget-object p2, p0, Ladbs;->b:Lacwc;

    .line 9
    .line 10
    new-instance p3, Ladcb;

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const-string v0, "Exception in resume onCancellation handler for "

    .line 20
    .line 21
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-direct {p3, p0, p1}, Ladcb;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 26
    .line 27
    .line 28
    invoke-static {p2, p3}, Ladcl;->n(Lacwc;Ljava/lang/Throwable;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method

.method public final y()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Ladbs;->v()Ladcz;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0}, Ladcz;->jA()V

    .line 8
    .line 9
    .line 10
    iget-object p0, p0, Ladbs;->f:Ladbg;

    .line 11
    .line 12
    sget-object v0, Ladem;->a:Ladem;

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Ladbg;->c(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final z()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Ladbs;->E()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Ladbs;->y()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method
