.class public final Lubv;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/Object;

.field public final b:Ljava/lang/Object;

.field public final c:Ljava/lang/Object;

.field public final d:Ljava/lang/Object;

.field public final e:Ljava/lang/Object;

.field public final f:Ljava/lang/Object;

.field public final g:Ljava/lang/Object;

.field public final h:Ljava/lang/Object;

.field public final i:Ljava/lang/Object;

.field public final j:Ljava/lang/Object;

.field public final k:Ljava/lang/Object;

.field public final l:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;Labug;)V
    .locals 0

    .line 35
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lubv;->d:Ljava/lang/Object;

    iput-object p2, p0, Lubv;->b:Ljava/lang/Object;

    iput-object p3, p0, Lubv;->f:Ljava/lang/Object;

    iput-object p4, p0, Lubv;->l:Ljava/lang/Object;

    iput-object p5, p0, Lubv;->j:Ljava/lang/Object;

    iput-object p6, p0, Lubv;->c:Ljava/lang/Object;

    iput-object p7, p0, Lubv;->a:Ljava/lang/Object;

    iput-object p8, p0, Lubv;->e:Ljava/lang/Object;

    iput-object p9, p0, Lubv;->h:Ljava/lang/Object;

    iput-object p10, p0, Lubv;->g:Ljava/lang/Object;

    iput-object p11, p0, Lubv;->i:Ljava/lang/Object;

    iput-object p12, p0, Lubv;->k:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lvki;Luau;Lubv;Lucg;Ljava/util/concurrent/Executor;Lwrk;Lysr;Lwrk;Ltxg;Ljava/util/concurrent/Executor;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lucg;

    .line 5
    .line 6
    invoke-direct {v0}, Lucg;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lubv;->d:Ljava/lang/Object;

    .line 10
    .line 11
    iput-object p1, p0, Lubv;->g:Ljava/lang/Object;

    .line 12
    .line 13
    iput-object p2, p0, Lubv;->b:Ljava/lang/Object;

    .line 14
    .line 15
    iput-object p3, p0, Lubv;->j:Ljava/lang/Object;

    .line 16
    .line 17
    iput-object p4, p0, Lubv;->f:Ljava/lang/Object;

    .line 18
    .line 19
    iput-object p5, p0, Lubv;->i:Ljava/lang/Object;

    .line 20
    .line 21
    iput-object p6, p0, Lubv;->e:Ljava/lang/Object;

    .line 22
    .line 23
    iput-object p11, p0, Lubv;->a:Ljava/lang/Object;

    .line 24
    .line 25
    iput-object p7, p0, Lubv;->k:Ljava/lang/Object;

    .line 26
    .line 27
    iput-object p8, p0, Lubv;->c:Ljava/lang/Object;

    .line 28
    .line 29
    iput-object p9, p0, Lubv;->h:Ljava/lang/Object;

    .line 30
    .line 31
    iput-object p10, p0, Lubv;->l:Ljava/lang/Object;

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lvki;Lubx;Lysr;Lucv;Lwrk;Lwrk;Lvki;Ltxg;Lwrk;Ljava/util/concurrent/Executor;Lvki;)V
    .locals 0

    .line 34
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lubv;->a:Ljava/lang/Object;

    iput-object p2, p0, Lubv;->j:Ljava/lang/Object;

    iput-object p3, p0, Lubv;->b:Ljava/lang/Object;

    iput-object p4, p0, Lubv;->d:Ljava/lang/Object;

    iput-object p5, p0, Lubv;->c:Ljava/lang/Object;

    iput-object p6, p0, Lubv;->e:Ljava/lang/Object;

    iput-object p7, p0, Lubv;->f:Ljava/lang/Object;

    iput-object p8, p0, Lubv;->l:Ljava/lang/Object;

    iput-object p9, p0, Lubv;->g:Ljava/lang/Object;

    iput-object p10, p0, Lubv;->h:Ljava/lang/Object;

    iput-object p11, p0, Lubv;->i:Ljava/lang/Object;

    iput-object p12, p0, Lubv;->k:Ljava/lang/Object;

    return-void
.end method

.method public static C(Ltyb;J)Z
    .locals 2

    .line 1
    iget-wide v0, p0, Ltyb;->f:J

    .line 2
    .line 3
    cmp-long p0, p1, v0

    .line 4
    .line 5
    if-lez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    const/4 p0, 0x0

    .line 10
    :goto_0
    return p0
.end method

.method public static final D(Ljava/util/List;Ltxx;)V
    .locals 6

    .line 1
    iget-object v0, p1, Ltxx;->c:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p1, Ltxx;->d:Ljava/lang/String;

    .line 4
    .line 5
    const/4 v2, 0x3

    .line 6
    new-array v2, v2, [Ljava/lang/Object;

    .line 7
    .line 8
    const/4 v3, 0x0

    .line 9
    const-string v4, "FileGroupManager"

    .line 10
    .line 11
    aput-object v4, v2, v3

    .line 12
    .line 13
    const/4 v5, 0x1

    .line 14
    aput-object v0, v2, v5

    .line 15
    .line 16
    const/4 v0, 0x2

    .line 17
    aput-object v1, v2, v0

    .line 18
    .line 19
    const-string v1, "%s downloadFileGroup %s %s can\'t finish!"

    .line 20
    .line 21
    invoke-static {v1, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object p1, p1, Ltxx;->c:Ljava/lang/String;

    .line 25
    .line 26
    new-array v1, v5, [Ljava/lang/Object;

    .line 27
    .line 28
    aput-object p1, v1, v3

    .line 29
    .line 30
    const-string p1, "Failed to download file group %s"

    .line 31
    .line 32
    invoke-static {p0, p1, v1}, Ltwo;->b(Ljava/util/Collection;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    const-string p0, "%s: An unknown error has occurred during download"

    .line 36
    .line 37
    invoke-static {p0, v4}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    new-instance p0, Ltxc;

    .line 41
    .line 42
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 43
    .line 44
    .line 45
    iput v0, p0, Ltxc;->d:I

    .line 46
    .line 47
    sget-object p1, Ltxd;->c:Ltxd;

    .line 48
    .line 49
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 50
    .line 51
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    throw p0
.end method

.method public static final H(Ltxq;)V
    .locals 5

    .line 1
    sget-object v0, Lxyj;->a:Lxyj;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Ltxq;->d:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v2, Lxyj;

    .line 15
    .line 16
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    iget v3, v2, Lxyj;->b:I

    .line 20
    .line 21
    or-int/lit8 v3, v3, 0x1

    .line 22
    .line 23
    iput v3, v2, Lxyj;->b:I

    .line 24
    .line 25
    iput-object v1, v2, Lxyj;->c:Ljava/lang/String;

    .line 26
    .line 27
    iget-object v1, p0, Ltxq;->e:Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {v0}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v2, Lxyj;

    .line 35
    .line 36
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    iget v3, v2, Lxyj;->b:I

    .line 40
    .line 41
    or-int/lit8 v3, v3, 0x4

    .line 42
    .line 43
    iput v3, v2, Lxyj;->b:I

    .line 44
    .line 45
    iput-object v1, v2, Lxyj;->e:Ljava/lang/String;

    .line 46
    .line 47
    iget v1, p0, Ltxq;->f:I

    .line 48
    .line 49
    invoke-virtual {v0}, Laawz;->O()V

    .line 50
    .line 51
    .line 52
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 53
    .line 54
    check-cast v2, Lxyj;

    .line 55
    .line 56
    iget v3, v2, Lxyj;->b:I

    .line 57
    .line 58
    or-int/lit8 v3, v3, 0x2

    .line 59
    .line 60
    iput v3, v2, Lxyj;->b:I

    .line 61
    .line 62
    iput v1, v2, Lxyj;->d:I

    .line 63
    .line 64
    iget-wide v1, p0, Ltxq;->s:J

    .line 65
    .line 66
    invoke-virtual {v0}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object v3, v0, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast v3, Lxyj;

    .line 72
    .line 73
    iget v4, v3, Lxyj;->b:I

    .line 74
    .line 75
    or-int/lit8 v4, v4, 0x40

    .line 76
    .line 77
    iput v4, v3, Lxyj;->b:I

    .line 78
    .line 79
    iput-wide v1, v3, Lxyj;->h:J

    .line 80
    .line 81
    iget-object p0, p0, Ltxq;->t:Ljava/lang/String;

    .line 82
    .line 83
    invoke-virtual {v0}, Laawz;->O()V

    .line 84
    .line 85
    .line 86
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 87
    .line 88
    check-cast v1, Lxyj;

    .line 89
    .line 90
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    iget v2, v1, Lxyj;->b:I

    .line 94
    .line 95
    or-int/lit16 v2, v2, 0x80

    .line 96
    .line 97
    iput v2, v1, Lxyj;->b:I

    .line 98
    .line 99
    iput-object p0, v1, Lxyj;->i:Ljava/lang/String;

    .line 100
    .line 101
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    check-cast p0, Lxyj;

    .line 106
    .line 107
    return-void
.end method

.method public static I(Ltxq;)V
    .locals 2

    .line 1
    iget-object v0, p0, Ltxq;->d:Ljava/lang/String;

    .line 2
    .line 3
    iget v0, p0, Ltxq;->f:I

    .line 4
    .line 5
    iget-wide v0, p0, Ltxq;->s:J

    .line 6
    .line 7
    iget-object p0, p0, Ltxq;->t:Ljava/lang/String;

    .line 8
    .line 9
    return-void
.end method

.method public static J(Ltxq;Ltxn;I)V
    .locals 4

    .line 1
    sget-object v0, Lxyk;->a:Lxyk;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lxyk;

    .line 13
    .line 14
    invoke-static {p2}, Lswv;->k(I)I

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    iput p2, v1, Lxyk;->c:I

    .line 19
    .line 20
    iget p2, v1, Lxyk;->b:I

    .line 21
    .line 22
    or-int/lit8 p2, p2, 0x1

    .line 23
    .line 24
    iput p2, v1, Lxyk;->b:I

    .line 25
    .line 26
    iget-object p2, p0, Ltxq;->d:Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v0}, Laawz;->O()V

    .line 29
    .line 30
    .line 31
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 32
    .line 33
    check-cast v1, Lxyk;

    .line 34
    .line 35
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    iget v2, v1, Lxyk;->b:I

    .line 39
    .line 40
    or-int/lit8 v2, v2, 0x2

    .line 41
    .line 42
    iput v2, v1, Lxyk;->b:I

    .line 43
    .line 44
    iput-object p2, v1, Lxyk;->d:Ljava/lang/String;

    .line 45
    .line 46
    iget p2, p0, Ltxq;->f:I

    .line 47
    .line 48
    invoke-virtual {v0}, Laawz;->O()V

    .line 49
    .line 50
    .line 51
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 52
    .line 53
    check-cast v1, Lxyk;

    .line 54
    .line 55
    iget v2, v1, Lxyk;->b:I

    .line 56
    .line 57
    or-int/lit8 v2, v2, 0x4

    .line 58
    .line 59
    iput v2, v1, Lxyk;->b:I

    .line 60
    .line 61
    iput p2, v1, Lxyk;->e:I

    .line 62
    .line 63
    iget-wide v1, p0, Ltxq;->s:J

    .line 64
    .line 65
    invoke-virtual {v0}, Laawz;->O()V

    .line 66
    .line 67
    .line 68
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 69
    .line 70
    check-cast p2, Lxyk;

    .line 71
    .line 72
    iget v3, p2, Lxyk;->b:I

    .line 73
    .line 74
    or-int/lit16 v3, v3, 0x80

    .line 75
    .line 76
    iput v3, p2, Lxyk;->b:I

    .line 77
    .line 78
    iput-wide v1, p2, Lxyk;->i:J

    .line 79
    .line 80
    iget-object p0, p0, Ltxq;->t:Ljava/lang/String;

    .line 81
    .line 82
    invoke-virtual {v0}, Laawz;->O()V

    .line 83
    .line 84
    .line 85
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 86
    .line 87
    check-cast p2, Lxyk;

    .line 88
    .line 89
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    iget v1, p2, Lxyk;->b:I

    .line 93
    .line 94
    or-int/lit16 v1, v1, 0x100

    .line 95
    .line 96
    iput v1, p2, Lxyk;->b:I

    .line 97
    .line 98
    iput-object p0, p2, Lxyk;->j:Ljava/lang/String;

    .line 99
    .line 100
    iget-object p0, p1, Ltxn;->c:Ljava/lang/String;

    .line 101
    .line 102
    invoke-virtual {v0}, Laawz;->O()V

    .line 103
    .line 104
    .line 105
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 106
    .line 107
    check-cast p1, Lxyk;

    .line 108
    .line 109
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    iget p2, p1, Lxyk;->b:I

    .line 113
    .line 114
    or-int/lit8 p2, p2, 0x8

    .line 115
    .line 116
    iput p2, p1, Lxyk;->b:I

    .line 117
    .line 118
    iput-object p0, p1, Lxyk;->f:Ljava/lang/String;

    .line 119
    .line 120
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    check-cast p0, Lxyk;

    .line 125
    .line 126
    return-void
.end method

.method public static k(Ltxq;Ltxq;)Lwrk;
    .locals 4

    .line 1
    iget-wide v0, p1, Ltxq;->s:J

    .line 2
    .line 3
    iget-wide v2, p0, Ltxq;->s:J

    .line 4
    .line 5
    cmp-long v0, v0, v2

    .line 6
    .line 7
    if-nez v0, :cond_14

    .line 8
    .line 9
    iget-object v0, p1, Ltxq;->t:Ljava/lang/String;

    .line 10
    .line 11
    iget-object v1, p0, Ltxq;->t:Ljava/lang/String;

    .line 12
    .line 13
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_13

    .line 18
    .line 19
    iget v0, p1, Ltxq;->f:I

    .line 20
    .line 21
    iget v1, p0, Ltxq;->f:I

    .line 22
    .line 23
    if-ne v0, v1, :cond_12

    .line 24
    .line 25
    iget-object v0, p0, Ltxq;->o:Laaxu;

    .line 26
    .line 27
    iget-object v1, p1, Ltxq;->o:Laaxu;

    .line 28
    .line 29
    invoke-interface {v0, v1}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    if-eqz v0, :cond_11

    .line 34
    .line 35
    iget-object v0, p1, Ltxq;->h:Laavs;

    .line 36
    .line 37
    if-nez v0, :cond_0

    .line 38
    .line 39
    sget-object v0, Laavs;->a:Laavs;

    .line 40
    .line 41
    :cond_0
    iget-object v1, p0, Ltxq;->h:Laavs;

    .line 42
    .line 43
    if-nez v1, :cond_1

    .line 44
    .line 45
    sget-object v1, Laavs;->a:Laavs;

    .line 46
    .line 47
    :cond_1
    invoke-virtual {v0, v1}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_10

    .line 52
    .line 53
    iget-wide v0, p1, Ltxq;->k:J

    .line 54
    .line 55
    iget-wide v2, p0, Ltxq;->k:J

    .line 56
    .line 57
    cmp-long v0, v0, v2

    .line 58
    .line 59
    if-nez v0, :cond_f

    .line 60
    .line 61
    iget-wide v0, p1, Ltxq;->l:J

    .line 62
    .line 63
    iget-wide v2, p0, Ltxq;->l:J

    .line 64
    .line 65
    cmp-long v0, v0, v2

    .line 66
    .line 67
    if-nez v0, :cond_e

    .line 68
    .line 69
    iget-object v0, p1, Ltxq;->m:Ltxs;

    .line 70
    .line 71
    if-nez v0, :cond_2

    .line 72
    .line 73
    sget-object v0, Ltxs;->a:Ltxs;

    .line 74
    .line 75
    :cond_2
    iget-object v1, p0, Ltxq;->m:Ltxs;

    .line 76
    .line 77
    if-nez v1, :cond_3

    .line 78
    .line 79
    sget-object v1, Ltxs;->a:Ltxs;

    .line 80
    .line 81
    :cond_3
    invoke-virtual {v0, v1}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_d

    .line 86
    .line 87
    iget v0, p1, Ltxq;->j:I

    .line 88
    .line 89
    invoke-static {v0}, La;->at(I)I

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    const/4 v1, 0x1

    .line 94
    if-nez v0, :cond_4

    .line 95
    .line 96
    move v0, v1

    .line 97
    :cond_4
    iget v2, p0, Ltxq;->j:I

    .line 98
    .line 99
    invoke-static {v2}, La;->at(I)I

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    if-nez v2, :cond_5

    .line 104
    .line 105
    move v2, v1

    .line 106
    :cond_5
    if-ne v0, v2, :cond_c

    .line 107
    .line 108
    iget v0, p1, Ltxq;->r:I

    .line 109
    .line 110
    invoke-static {v0}, Lvki;->I(I)I

    .line 111
    .line 112
    .line 113
    move-result v0

    .line 114
    if-nez v0, :cond_6

    .line 115
    .line 116
    move v0, v1

    .line 117
    :cond_6
    iget v2, p0, Ltxq;->r:I

    .line 118
    .line 119
    invoke-static {v2}, Lvki;->I(I)I

    .line 120
    .line 121
    .line 122
    move-result v2

    .line 123
    if-eqz v2, :cond_7

    .line 124
    .line 125
    move v1, v2

    .line 126
    :cond_7
    if-ne v0, v1, :cond_b

    .line 127
    .line 128
    iget-object p1, p1, Ltxq;->v:Ladrn;

    .line 129
    .line 130
    if-nez p1, :cond_8

    .line 131
    .line 132
    sget-object p1, Ladrn;->a:Ladrn;

    .line 133
    .line 134
    :cond_8
    iget-object p0, p0, Ltxq;->v:Ladrn;

    .line 135
    .line 136
    if-nez p0, :cond_9

    .line 137
    .line 138
    sget-object p0, Ladrn;->a:Ladrn;

    .line 139
    .line 140
    :cond_9
    invoke-virtual {p1, p0}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-nez p0, :cond_a

    .line 145
    .line 146
    sget-object p0, Lxyo;->l:Lxyo;

    .line 147
    .line 148
    new-instance p1, Lwrt;

    .line 149
    .line 150
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_a
    sget-object p1, Lwpr;->a:Lwpr;

    .line 155
    .line 156
    goto :goto_0

    .line 157
    :cond_b
    sget-object p0, Lxyo;->k:Lxyo;

    .line 158
    .line 159
    new-instance p1, Lwrt;

    .line 160
    .line 161
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 162
    .line 163
    .line 164
    goto :goto_0

    .line 165
    :cond_c
    sget-object p0, Lxyo;->j:Lxyo;

    .line 166
    .line 167
    new-instance p1, Lwrt;

    .line 168
    .line 169
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 170
    .line 171
    .line 172
    goto :goto_0

    .line 173
    :cond_d
    sget-object p0, Lxyo;->i:Lxyo;

    .line 174
    .line 175
    new-instance p1, Lwrt;

    .line 176
    .line 177
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    goto :goto_0

    .line 181
    :cond_e
    sget-object p0, Lxyo;->h:Lxyo;

    .line 182
    .line 183
    new-instance p1, Lwrt;

    .line 184
    .line 185
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    goto :goto_0

    .line 189
    :cond_f
    sget-object p0, Lxyo;->g:Lxyo;

    .line 190
    .line 191
    new-instance p1, Lwrt;

    .line 192
    .line 193
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 194
    .line 195
    .line 196
    goto :goto_0

    .line 197
    :cond_10
    sget-object p0, Lxyo;->m:Lxyo;

    .line 198
    .line 199
    new-instance p1, Lwrt;

    .line 200
    .line 201
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    goto :goto_0

    .line 205
    :cond_11
    sget-object p0, Lxyo;->f:Lxyo;

    .line 206
    .line 207
    new-instance p1, Lwrt;

    .line 208
    .line 209
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 210
    .line 211
    .line 212
    goto :goto_0

    .line 213
    :cond_12
    sget-object p0, Lxyo;->e:Lxyo;

    .line 214
    .line 215
    new-instance p1, Lwrt;

    .line 216
    .line 217
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 218
    .line 219
    .line 220
    goto :goto_0

    .line 221
    :cond_13
    sget-object p0, Lxyo;->d:Lxyo;

    .line 222
    .line 223
    new-instance p1, Lwrt;

    .line 224
    .line 225
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 226
    .line 227
    .line 228
    goto :goto_0

    .line 229
    :cond_14
    sget-object p0, Lxyo;->c:Lxyo;

    .line 230
    .line 231
    new-instance p1, Lwrt;

    .line 232
    .line 233
    invoke-direct {p1, p0}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    :goto_0
    return-object p1
.end method


# virtual methods
.method public final A(Ltxq;Ltxn;Ltya;J)Lycb;
    .locals 8

    .line 1
    iget-object v1, p0, Lubv;->f:Ljava/lang/Object;

    .line 2
    .line 3
    move-object v6, v1

    .line 4
    check-cast v6, Lubv;

    .line 5
    .line 6
    invoke-virtual {v6, p3}, Lubv;->f(Ltya;)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object v7

    .line 10
    new-instance v0, Lvnm;

    .line 11
    .line 12
    const/4 v5, 0x1

    .line 13
    move-object v4, p3

    .line 14
    move-wide v2, p4

    .line 15
    invoke-direct/range {v0 .. v5}, Lvnm;-><init>(Ljava/lang/Object;JLjava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    sget p3, Lwnx;->a:I

    .line 19
    .line 20
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 21
    .line 22
    .line 23
    move-result-object p3

    .line 24
    new-instance p4, Lyaj;

    .line 25
    .line 26
    const/4 p5, 0x1

    .line 27
    invoke-direct {p4, p3, v0, p5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 28
    .line 29
    .line 30
    new-instance p3, Lxzz;

    .line 31
    .line 32
    invoke-direct {p3, v7, p4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 33
    .line 34
    .line 35
    iget-object p4, v6, Lubv;->i:Ljava/lang/Object;

    .line 36
    .line 37
    invoke-static {p4, p3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 38
    .line 39
    .line 40
    move-result-object p4

    .line 41
    invoke-interface {v7, p3, p4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 42
    .line 43
    .line 44
    new-instance p4, Llay;

    .line 45
    .line 46
    const/16 p5, 0xd

    .line 47
    .line 48
    invoke-direct {p4, p0, p2, p1, p5}, Llay;-><init>(Lubv;Laaxe;Laaxe;I)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {p0, p3, p4}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    return-object p0
.end method

.method public final B(Ljava/lang/String;)Z
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    :try_start_0
    iget-object p0, p0, Lubv;->g:Ljava/lang/Object;

    .line 3
    .line 4
    check-cast p0, Landroid/content/Context;

    .line 5
    .line 6
    invoke-virtual {p0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0, p1, v0}, Landroid/content/pm/PackageManager;->getApplicationInfo(Ljava/lang/String;I)Landroid/content/pm/ApplicationInfo;
    :try_end_0
    .catch Landroid/content/pm/PackageManager$NameNotFoundException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    :catch_0
    return v0
.end method

.method public final E(Ltxq;Ltxn;Ltya;Ltyb;I)Lycb;
    .locals 9

    .line 1
    iget-object v5, p2, Ltxn;->o:Ljava/lang/String;

    .line 2
    .line 3
    iget-wide v6, p1, Ltxq;->l:J

    .line 4
    .line 5
    move-object v0, p0

    .line 6
    move-object v1, p1

    .line 7
    move-object v2, p2

    .line 8
    move-object v4, p3

    .line 9
    move-object v3, p4

    .line 10
    move v8, p5

    .line 11
    invoke-virtual/range {v0 .. v8}, Lubv;->G(Ltxq;Ltxn;Ltyb;Ltya;Ljava/lang/String;JI)Lycb;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    new-instance p1, Luao;

    .line 16
    .line 17
    move-object v3, v1

    .line 18
    move-object v5, v4

    .line 19
    move-object v1, v0

    .line 20
    move-object v4, v2

    .line 21
    move v2, v8

    .line 22
    move-object v0, p1

    .line 23
    invoke-direct/range {v0 .. v5}, Luao;-><init>(Lubv;ILtxq;Ltxn;Ltya;)V

    .line 24
    .line 25
    .line 26
    move-object v0, v1

    .line 27
    invoke-virtual {v0, p0, p1}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public final F(Ltxq;Ltxn;Ltya;Ltyb;I)Lycb;
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v3, p2

    .line 4
    .line 5
    iget-object v4, v3, Ltxn;->o:Ljava/lang/String;

    .line 6
    .line 7
    move-object/from16 v2, p1

    .line 8
    .line 9
    iget-wide v10, v2, Ltxq;->l:J

    .line 10
    .line 11
    move-object/from16 v0, p3

    .line 12
    .line 13
    iget v5, v0, Ltya;->f:I

    .line 14
    .line 15
    invoke-static {v5}, La;->at(I)I

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    if-nez v5, :cond_0

    .line 20
    .line 21
    const/4 v5, 0x1

    .line 22
    :cond_0
    move v13, v5

    .line 23
    iget-object v5, v1, Lubv;->g:Ljava/lang/Object;

    .line 24
    .line 25
    move-object/from16 v6, p4

    .line 26
    .line 27
    iget-object v14, v6, Ltyb;->c:Ljava/lang/String;

    .line 28
    .line 29
    iget-object v15, v3, Ltxn;->g:Ljava/lang/String;

    .line 30
    .line 31
    iget-object v7, v1, Lubv;->k:Ljava/lang/Object;

    .line 32
    .line 33
    move-object/from16 v16, v7

    .line 34
    .line 35
    check-cast v16, Lwrk;

    .line 36
    .line 37
    move-object v12, v5

    .line 38
    check-cast v12, Landroid/content/Context;

    .line 39
    .line 40
    const/16 v17, 0x0

    .line 41
    .line 42
    invoke-static/range {v12 .. v17}, Lvki;->ai(Landroid/content/Context;ILjava/lang/String;Ljava/lang/String;Lwrk;Z)Landroid/net/Uri;

    .line 43
    .line 44
    .line 45
    move-result-object v5

    .line 46
    if-eqz v5, :cond_1

    .line 47
    .line 48
    iget-object v7, v1, Lubv;->c:Ljava/lang/Object;

    .line 49
    .line 50
    iget-object v13, v1, Lubv;->a:Ljava/lang/Object;

    .line 51
    .line 52
    new-instance v2, Ludd;

    .line 53
    .line 54
    check-cast v7, Lysr;

    .line 55
    .line 56
    const/4 v9, 0x0

    .line 57
    move-object/from16 v8, p1

    .line 58
    .line 59
    move-object v6, v5

    .line 60
    move-object v5, v7

    .line 61
    move-object v7, v3

    .line 62
    move-object v3, v12

    .line 63
    invoke-direct/range {v2 .. v9}, Ludd;-><init>(Landroid/content/Context;Ljava/lang/String;Lysr;Landroid/net/Uri;Ltxn;Ltxq;I)V

    .line 64
    .line 65
    .line 66
    invoke-static {v2, v13}, Lwcs;->G(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    .line 71
    .line 72
    .line 73
    move-result-object v12

    .line 74
    new-instance v0, Luak;

    .line 75
    .line 76
    move-object/from16 v2, p1

    .line 77
    .line 78
    move-object/from16 v3, p2

    .line 79
    .line 80
    move-object/from16 v5, p3

    .line 81
    .line 82
    move/from16 v9, p5

    .line 83
    .line 84
    move-object v6, v4

    .line 85
    move-wide v7, v10

    .line 86
    move-object/from16 v4, p4

    .line 87
    .line 88
    invoke-direct/range {v0 .. v9}, Luak;-><init>(Lubv;Ltxq;Ltxn;Ltyb;Ltya;Ljava/lang/String;JI)V

    .line 89
    .line 90
    .line 91
    iget-object v1, v1, Lubv;->e:Ljava/lang/Object;

    .line 92
    .line 93
    invoke-virtual {v12, v0, v1}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 94
    .line 95
    .line 96
    move-result-object v0

    .line 97
    return-object v0

    .line 98
    :cond_1
    const-string v0, "%s: Failed to get file uri!"

    .line 99
    .line 100
    const-string v1, "FileGroupManager"

    .line 101
    .line 102
    invoke-static {v0, v1}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    new-instance v0, Ludf;

    .line 106
    .line 107
    const/16 v1, 0x1c

    .line 108
    .line 109
    const-string v2, "Failed to get local file uri"

    .line 110
    .line 111
    invoke-direct {v0, v1, v2}, Ludf;-><init>(ILjava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw v0
.end method

.method public final G(Ltxq;Ltxn;Ltyb;Ltya;Ljava/lang/String;JI)Lycb;
    .locals 10

    .line 1
    move-wide/from16 v0, p6

    .line 2
    .line 3
    iget-boolean v2, p3, Ltyb;->e:Z

    .line 4
    .line 5
    if-eqz v2, :cond_0

    .line 6
    .line 7
    invoke-static {p3, v0, v1}, Lubv;->C(Ltyb;J)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-nez v2, :cond_0

    .line 12
    .line 13
    move/from16 v8, p8

    .line 14
    .line 15
    invoke-static {p1, p2, v8}, Lubv;->J(Ltxq;Ltxn;I)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 19
    .line 20
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_0

    .line 25
    :cond_0
    move/from16 v8, p8

    .line 26
    .line 27
    iget-wide v2, p3, Ltyb;->f:J

    .line 28
    .line 29
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->max(JJ)J

    .line 30
    .line 31
    .line 32
    move-result-wide v3

    .line 33
    iget-object p3, p0, Lubv;->g:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v0, p0, Lubv;->c:Ljava/lang/Object;

    .line 36
    .line 37
    iget-object v9, p0, Lubv;->a:Ljava/lang/Object;

    .line 38
    .line 39
    move-object v1, v0

    .line 40
    new-instance v0, Ludc;

    .line 41
    .line 42
    move-object v5, v1

    .line 43
    check-cast v5, Lysr;

    .line 44
    .line 45
    move-object v1, p3

    .line 46
    check-cast v1, Landroid/content/Context;

    .line 47
    .line 48
    move-object v7, p1

    .line 49
    move-object v6, p2

    .line 50
    move-object v2, p5

    .line 51
    invoke-direct/range {v0 .. v7}, Ludc;-><init>(Landroid/content/Context;Ljava/lang/String;JLysr;Ltxn;Ltxq;)V

    .line 52
    .line 53
    .line 54
    invoke-static {v0, v9}, Lwcs;->G(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 55
    .line 56
    .line 57
    move-result-object p3

    .line 58
    new-instance v0, Luaf;

    .line 59
    .line 60
    move-object v1, p0

    .line 61
    move-object v2, p4

    .line 62
    move-wide v4, v3

    .line 63
    move-object v3, p5

    .line 64
    invoke-direct/range {v0 .. v8}, Luaf;-><init>(Lubv;Ltya;Ljava/lang/String;JLtxn;Ltxq;I)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, p3, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    :goto_0
    return-object p0
.end method

.method public final K(Ltxx;Ltxq;Lyah;Lvki;)Lycb;
    .locals 11

    .line 1
    sget v2, Lucy;->a:I

    .line 2
    .line 3
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v2

    .line 7
    invoke-virtual {v2}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v3, Ltxx;

    .line 13
    .line 14
    iget v4, v3, Ltxx;->b:I

    .line 15
    .line 16
    or-int/lit8 v4, v4, 0x8

    .line 17
    .line 18
    iput v4, v3, Ltxx;->b:I

    .line 19
    .line 20
    const/4 v4, 0x1

    .line 21
    iput-boolean v4, v3, Ltxx;->f:Z

    .line 22
    .line 23
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    move-object v6, v2

    .line 28
    check-cast v6, Ltxx;

    .line 29
    .line 30
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-virtual {v2}, Laawz;->O()V

    .line 35
    .line 36
    .line 37
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 38
    .line 39
    check-cast v3, Ltxx;

    .line 40
    .line 41
    iget v5, v3, Ltxx;->b:I

    .line 42
    .line 43
    or-int/lit8 v5, v5, 0x8

    .line 44
    .line 45
    iput v5, v3, Ltxx;->b:I

    .line 46
    .line 47
    const/4 v5, 0x0

    .line 48
    iput-boolean v5, v3, Ltxx;->f:Z

    .line 49
    .line 50
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 51
    .line 52
    .line 53
    move-result-object v2

    .line 54
    move-object v7, v2

    .line 55
    check-cast v7, Ltxx;

    .line 56
    .line 57
    iget-object v2, p2, Ltxq;->c:Ltxo;

    .line 58
    .line 59
    if-nez v2, :cond_0

    .line 60
    .line 61
    sget-object v2, Ltxo;->a:Ltxo;

    .line 62
    .line 63
    :cond_0
    iget v2, v2, Ltxo;->b:I

    .line 64
    .line 65
    and-int/lit8 v2, v2, 0x4

    .line 66
    .line 67
    if-eqz v2, :cond_1

    .line 68
    .line 69
    move v8, v4

    .line 70
    goto :goto_0

    .line 71
    :cond_1
    move v8, v5

    .line 72
    :goto_0
    iget-object v2, p0, Lubv;->i:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast v2, Lucg;

    .line 75
    .line 76
    invoke-virtual {v2}, Lucg;->d()J

    .line 77
    .line 78
    .line 79
    move-result-wide v2

    .line 80
    iget-object v5, p2, Ltxq;->c:Ltxo;

    .line 81
    .line 82
    if-nez v5, :cond_2

    .line 83
    .line 84
    sget-object v5, Ltxo;->a:Ltxo;

    .line 85
    .line 86
    :cond_2
    invoke-virtual {v5}, Laaxe;->q()Laawz;

    .line 87
    .line 88
    .line 89
    move-result-object v5

    .line 90
    invoke-virtual {v5}, Laawz;->O()V

    .line 91
    .line 92
    .line 93
    iget-object v9, v5, Laawz;->b:Laaxe;

    .line 94
    .line 95
    check-cast v9, Ltxo;

    .line 96
    .line 97
    iget v10, v9, Ltxo;->b:I

    .line 98
    .line 99
    or-int/lit8 v10, v10, 0x4

    .line 100
    .line 101
    iput v10, v9, Ltxo;->b:I

    .line 102
    .line 103
    iput-wide v2, v9, Ltxo;->e:J

    .line 104
    .line 105
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    check-cast v2, Ltxo;

    .line 110
    .line 111
    invoke-virtual {p2}, Laaxe;->q()Laawz;

    .line 112
    .line 113
    .line 114
    move-result-object v3

    .line 115
    invoke-virtual {v3}, Laawz;->O()V

    .line 116
    .line 117
    .line 118
    iget-object v5, v3, Laawz;->b:Laaxe;

    .line 119
    .line 120
    check-cast v5, Ltxq;

    .line 121
    .line 122
    invoke-static {v2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    iput-object v2, v5, Ltxq;->c:Ltxo;

    .line 126
    .line 127
    iget v2, v5, Ltxq;->b:I

    .line 128
    .line 129
    or-int/2addr v2, v4

    .line 130
    iput v2, v5, Ltxq;->b:I

    .line 131
    .line 132
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 133
    .line 134
    .line 135
    move-result-object v2

    .line 136
    move-object v9, v2

    .line 137
    check-cast v9, Ltxq;

    .line 138
    .line 139
    iget-object v2, p2, Ltxq;->o:Laaxu;

    .line 140
    .line 141
    invoke-interface {v2}, Laaxu;->size()I

    .line 142
    .line 143
    .line 144
    move-result v5

    .line 145
    const/4 v2, 0x0

    .line 146
    const/4 v3, 0x0

    .line 147
    const/4 v4, 0x0

    .line 148
    move-object v0, p0

    .line 149
    move-object v1, p2

    .line 150
    invoke-virtual/range {v0 .. v5}, Lubv;->r(Ltxq;ZZII)Lycb;

    .line 151
    .line 152
    .line 153
    move-result-object v2

    .line 154
    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    .line 155
    .line 156
    .line 157
    move-result-object v10

    .line 158
    new-instance v0, Luap;

    .line 159
    .line 160
    move-object v1, p0

    .line 161
    move-object v3, p2

    .line 162
    move-object v5, p3

    .line 163
    move-object v2, p4

    .line 164
    move-object v4, v7

    .line 165
    move-object v7, v9

    .line 166
    invoke-direct/range {v0 .. v8}, Luap;-><init>(Lubv;Lvki;Ltxq;Ltxx;Lyah;Ltxx;Ltxq;Z)V

    .line 167
    .line 168
    .line 169
    move-object v1, v0

    .line 170
    iget-object v2, p0, Lubv;->e:Ljava/lang/Object;

    .line 171
    .line 172
    invoke-virtual {v10, v1, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 173
    .line 174
    .line 175
    move-result-object v1

    .line 176
    new-instance v3, Ltgh;

    .line 177
    .line 178
    const/16 v4, 0x14

    .line 179
    .line 180
    invoke-direct {v3, p0, v4}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 181
    .line 182
    .line 183
    invoke-virtual {v1, v3, v2}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 184
    .line 185
    .line 186
    move-result-object v0

    .line 187
    return-object v0
.end method

.method public final a(Ltya;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lubv;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lubx;->e(Ltya;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Luba;

    .line 8
    .line 9
    const/16 v2, 0xc

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    invoke-direct {v1, p0, p1, v2, v3}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 13
    .line 14
    .line 15
    sget p1, Lwnx;->a:I

    .line 16
    .line 17
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    new-instance v2, Lyaj;

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    invoke-direct {v2, p1, v1, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 25
    .line 26
    .line 27
    sget p1, Lyab;->c:I

    .line 28
    .line 29
    iget-object p0, p0, Lubv;->i:Ljava/lang/Object;

    .line 30
    .line 31
    new-instance p1, Lxzz;

    .line 32
    .line 33
    invoke-direct {p1, v0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 34
    .line 35
    .line 36
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 41
    .line 42
    .line 43
    return-object p1
.end method

.method public final b()Lycb;
    .locals 4

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    :try_start_0
    iget-object v0, p0, Lubv;->a:Ljava/lang/Object;

    .line 8
    .line 9
    sget v1, Lvmr;->a:I

    .line 10
    .line 11
    check-cast v0, Landroid/content/Context;

    .line 12
    .line 13
    invoke-virtual {v0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const-string v1, "*.lease"

    .line 18
    .line 19
    const-wide/16 v2, 0x0

    .line 20
    .line 21
    invoke-static {v1, v0, v2, v3}, Lswf;->j(Ljava/lang/String;Ljava/lang/String;J)Landroid/net/Uri;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    iget-object v1, p0, Lubv;->d:Ljava/lang/Object;

    .line 26
    .line 27
    check-cast v1, Lysr;

    .line 28
    .line 29
    invoke-virtual {v1, v0}, Lysr;->l(Landroid/net/Uri;)V
    :try_end_0
    .catch Lvna; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :catch_0
    move-exception v0

    .line 34
    const/4 v1, 0x1

    .line 35
    new-array v1, v1, [Ljava/lang/Object;

    .line 36
    .line 37
    const-string v2, "SharedFileManager"

    .line 38
    .line 39
    const/4 v3, 0x0

    .line 40
    aput-object v2, v1, v3

    .line 41
    .line 42
    const-string v2, "%s: Failed to release the leases in the android shared storage"

    .line 43
    .line 44
    invoke-static {v0, v2, v1}, Lucy;->f(Ljava/lang/Throwable;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    goto :goto_0

    .line 48
    :catch_1
    sget v0, Lucy;->a:I

    .line 49
    .line 50
    :cond_0
    :goto_0
    :try_start_1
    iget-object v0, p0, Lubv;->d:Ljava/lang/Object;

    .line 51
    .line 52
    iget-object v1, p0, Lubv;->a:Ljava/lang/Object;

    .line 53
    .line 54
    iget-object p0, p0, Lubv;->h:Ljava/lang/Object;

    .line 55
    .line 56
    check-cast p0, Lwrk;

    .line 57
    .line 58
    check-cast v1, Landroid/content/Context;

    .line 59
    .line 60
    invoke-static {v1, p0}, Lvki;->ae(Landroid/content/Context;Lwrk;)Landroid/net/Uri;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    check-cast v0, Lysr;

    .line 65
    .line 66
    invoke-virtual {v0, p0}, Lysr;->p(Landroid/net/Uri;)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_2

    .line 67
    .line 68
    .line 69
    :catch_2
    sget-object p0, Lybx;->a:Lycb;

    .line 70
    .line 71
    return-object p0
.end method

.method public final c(Ltya;Ljava/lang/String;IJLjava/lang/String;Ltxx;Ltxn;Ltxr;Ltxs;ILjava/util/List;Laavs;)Lycb;
    .locals 17

    .line 1
    invoke-virtual/range {p0 .. p1}, Lubv;->f(Ltya;)Lycb;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lubp;

    .line 6
    .line 7
    const/16 v16, 0x1

    .line 8
    .line 9
    move-object/from16 v2, p0

    .line 10
    .line 11
    move-object/from16 v3, p1

    .line 12
    .line 13
    move-object/from16 v4, p2

    .line 14
    .line 15
    move/from16 v8, p3

    .line 16
    .line 17
    move-wide/from16 v9, p4

    .line 18
    .line 19
    move-object/from16 v11, p6

    .line 20
    .line 21
    move-object/from16 v7, p7

    .line 22
    .line 23
    move-object/from16 v5, p8

    .line 24
    .line 25
    move-object/from16 v6, p9

    .line 26
    .line 27
    move-object/from16 v12, p10

    .line 28
    .line 29
    move/from16 v13, p11

    .line 30
    .line 31
    move-object/from16 v14, p12

    .line 32
    .line 33
    move-object/from16 v15, p13

    .line 34
    .line 35
    invoke-direct/range {v1 .. v16}, Lubp;-><init>(Lubv;Ltya;Ljava/lang/String;Ltxn;Ltxr;Ltxx;IJLjava/lang/String;Ltxs;ILjava/util/List;Laavs;I)V

    .line 36
    .line 37
    .line 38
    sget v2, Lwnx;->a:I

    .line 39
    .line 40
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    new-instance v3, Lyaj;

    .line 45
    .line 46
    const/4 v4, 0x1

    .line 47
    invoke-direct {v3, v2, v1, v4}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 48
    .line 49
    .line 50
    new-instance v1, Lxzz;

    .line 51
    .line 52
    invoke-direct {v1, v0, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 53
    .line 54
    .line 55
    move-object/from16 v2, p0

    .line 56
    .line 57
    iget-object v2, v2, Lubv;->i:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-static {v2, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 60
    .line 61
    .line 62
    move-result-object v2

    .line 63
    invoke-interface {v0, v1, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 64
    .line 65
    .line 66
    return-object v1
.end method

.method public final d(Ltya;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lxev;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lubv;->e(Lxaf;)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    new-instance v0, Lubq;

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-direct {v0, p1, v1}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    sget-object p1, Lyav;->a:Lyav;

    .line 17
    .line 18
    invoke-static {p0, v0, p1}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    return-object p0
.end method

.method final e(Lxaf;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lubv;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lubx;->f(Lxaf;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    new-instance v1, Luba;

    .line 12
    .line 13
    const/16 v2, 0xe

    .line 14
    .line 15
    invoke-direct {v1, p0, p1, v2}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Lubv;->i:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-virtual {v0, v1, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method final f(Ltya;)Lycb;
    .locals 4

    .line 1
    iget-object v0, p0, Lubv;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0, p1}, Lubx;->e(Ltya;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lubi;

    .line 8
    .line 9
    const/4 v2, 0x3

    .line 10
    invoke-direct {v1, p1, v2}, Lubi;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    sget p1, Lwnx;->a:I

    .line 14
    .line 15
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    new-instance v2, Lyaj;

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v2, p1, v1, v3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 23
    .line 24
    .line 25
    sget p1, Lyab;->c:I

    .line 26
    .line 27
    iget-object p0, p0, Lubv;->i:Ljava/lang/Object;

    .line 28
    .line 29
    new-instance p1, Lxzz;

    .line 30
    .line 31
    invoke-direct {p1, v0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 32
    .line 33
    .line 34
    invoke-static {p0, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-interface {v0, p1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 39
    .line 40
    .line 41
    return-object p1
.end method

.method public final g(Ltxx;IJLjava/lang/String;Ltxn;Ltya;Ltxs;ILjava/util/List;Laavs;)Lycb;
    .locals 19

    move-object/from16 v1, p0

    move-object/from16 v6, p6

    move-object/from16 v8, p7

    .line 1
    iget-object v0, v6, Ltxn;->d:Ljava/lang/String;

    sget v0, Lucy;->a:I

    iget-object v0, v6, Ltxn;->d:Ljava/lang/String;

    const-string v2, "inlinefile"

    .line 2
    invoke-virtual {v0, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    move-result v0

    const/4 v2, 0x2

    if-eqz v0, :cond_0

    new-instance v0, Ltxc;

    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    iput v2, v0, Ltxc;->d:I

    sget-object v1, Ltxd;->Q:Ltxd;

    iput-object v1, v0, Ltxc;->a:Ltxd;

    const-string v1, "downloading a file with an inlinefile scheme is not supported, use importFiles instead."

    iput-object v1, v0, Ltxc;->b:Ljava/lang/String;

    .line 3
    invoke-virtual {v0}, Ltxc;->a()Ltxe;

    move-result-object v0

    .line 4
    new-instance v1, Lyco;

    invoke-direct {v1, v0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    return-object v1

    .line 5
    :cond_0
    invoke-virtual {v1, v8}, Lubv;->f(Ltya;)Lycb;

    move-result-object v0

    iget v3, v8, Ltya;->f:I

    invoke-static {v3}, La;->at(I)I

    move-result v3

    const/4 v4, 0x1

    if-nez v3, :cond_1

    move v3, v4

    :cond_1
    iget-object v5, v1, Lubv;->a:Ljava/lang/Object;

    check-cast v5, Landroid/content/Context;

    .line 6
    invoke-static {v5}, Lvki;->as(Landroid/content/Context;)Lubd;

    move-result-object v5

    iget v5, v5, Lubd;->d:I

    sget-object v7, Lubd;->c:Lubd;

    iget v7, v7, Lubd;->d:I

    const/4 v9, 0x0

    if-lt v5, v7, :cond_2

    iget-object v5, v1, Lubv;->e:Ljava/lang/Object;

    check-cast v5, Lwrk;

    .line 7
    invoke-virtual {v5}, Lwrk;->f()Z

    move-result v7

    if-eqz v7, :cond_2

    .line 8
    invoke-virtual {v5}, Lwrk;->b()Ljava/lang/Object;

    move-result-object v5

    check-cast v5, Ltzc;

    invoke-interface {v5}, Ltzc;->b()I

    move-result v5

    if-eq v5, v4, :cond_2

    .line 9
    iget-object v5, v6, Ltxn;->l:Laaxu;

    .line 10
    invoke-virtual {v1, v5, v9, v3}, Lubv;->i(Ljava/util/List;II)Lycb;

    move-result-object v3

    goto :goto_0

    .line 11
    :cond_2
    sget-object v3, Lybx;->a:Lycb;

    :goto_0
    new-array v5, v2, [Lycb;

    aput-object v0, v5, v9

    aput-object v3, v5, v4

    new-instance v7, Lucg;

    new-instance v10, Laccp;

    .line 12
    invoke-static {v5}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    move-result-object v5

    invoke-direct {v10, v4, v5}, Laccp;-><init>(ZLwyx;)V

    invoke-direct {v7, v10}, Lucg;-><init>(Ljava/lang/Object;)V

    new-instance v5, Lgkv;

    const/4 v10, 0x6

    invoke-direct {v5, v0, v3, v6, v10}, Lgkv;-><init>(Lycb;Lycb;Ltxn;I)V

    sget-object v10, Lyav;->a:Lyav;

    .line 13
    invoke-virtual {v7, v5, v10}, Lucg;->x(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v5

    new-instance v7, Luaw;

    const/16 v11, 0xa

    invoke-direct {v7, v1, v8, v6, v11}, Luaw;-><init>(Ljava/lang/Object;Laaxe;Laaxe;I)V

    iget-object v11, v1, Lubv;->i:Ljava/lang/Object;

    .line 14
    sget v12, Lwnx;->a:I

    .line 15
    invoke-static {}, Lwmz;->b()Lwnp;

    move-result-object v12

    new-instance v13, Lyaj;

    invoke-direct {v13, v12, v7, v4}, Lyaj;-><init>(Lwnp;Lyah;I)V

    new-instance v7, Lxzz;

    .line 16
    invoke-direct {v7, v5, v13}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 17
    invoke-static {v11, v7}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    move-result-object v12

    invoke-interface {v5, v7, v12}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    const/4 v12, 0x4

    new-array v12, v12, [Lycb;

    aput-object v0, v12, v9

    aput-object v3, v12, v4

    aput-object v5, v12, v2

    const/4 v2, 0x3

    aput-object v7, v12, v2

    new-instance v2, Lucg;

    new-instance v9, Laccp;

    .line 18
    invoke-static {v12}, Lwyx;->p([Ljava/lang/Object;)Lwyx;

    move-result-object v12

    invoke-direct {v9, v4, v12}, Laccp;-><init>(ZLwyx;)V

    invoke-direct {v2, v9}, Lucg;-><init>(Ljava/lang/Object;)V

    new-instance v4, Lubr;

    invoke-direct {v4}, Ljava/lang/Object;-><init>()V

    .line 19
    invoke-virtual {v2, v4, v10}, Lucg;->y(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    move-result-object v2

    .line 20
    invoke-static {v2}, Luds;->d(Lycb;)Luds;

    move-result-object v2

    move-object v4, v2

    move-object v2, v0

    new-instance v0, Lubs;

    move/from16 v9, p2

    move-object/from16 v12, p5

    move-object/from16 v13, p8

    move/from16 v14, p9

    move-object/from16 v15, p10

    move-object/from16 v16, p11

    move-object/from16 v18, v4

    move-object v4, v5

    move-object v5, v7

    move-object/from16 v17, v11

    move-object/from16 v7, p1

    move-wide/from16 v10, p3

    invoke-direct/range {v0 .. v16}, Lubs;-><init>(Lubv;Lycb;Lycb;Lycb;Lycb;Ltxn;Ltxx;Ltya;IJLjava/lang/String;Ltxs;ILjava/util/List;Laavs;)V

    move-object v1, v0

    move-object/from16 v0, v17

    move-object/from16 v4, v18

    .line 21
    invoke-virtual {v4, v1, v0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v1

    new-instance v2, Lubi;

    const/4 v3, 0x5

    invoke-direct {v2, v8, v3}, Lubi;-><init>(Ljava/lang/Object;I)V

    const-class v3, Lubw;

    .line 22
    invoke-virtual {v1, v3, v2, v0}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    move-result-object v1

    return-object v1
.end method

.method public final h(Ltxx;Landroid/net/Uri;)V
    .locals 5

    .line 1
    iget-object v0, p0, Lubv;->f:Ljava/lang/Object;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lwrk;

    .line 5
    .line 6
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    :try_start_0
    iget-object p0, p0, Lubv;->d:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast p0, Lysr;

    .line 15
    .line 16
    invoke-virtual {p0, p2}, Lysr;->g(Landroid/net/Uri;)J

    .line 17
    .line 18
    .line 19
    move-result-wide v1

    .line 20
    const-wide/16 v3, 0x0

    .line 21
    .line 22
    cmp-long p0, v1, v3

    .line 23
    .line 24
    if-lez p0, :cond_0

    .line 25
    .line 26
    check-cast v0, Lwrk;

    .line 27
    .line 28
    invoke-virtual {v0}, Lwrk;->b()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    check-cast p0, Ludo;

    .line 33
    .line 34
    iget-object p1, p1, Ltxx;->c:Ljava/lang/String;

    .line 35
    .line 36
    invoke-virtual {p0, p1, v1, v2}, Ludo;->g(Ljava/lang/String;J)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 37
    .line 38
    .line 39
    :catch_0
    :cond_0
    return-void
.end method

.method public final i(Ljava/util/List;II)Lycb;
    .locals 8

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ne p2, v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    invoke-interface {p1, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    move-object v3, v0

    .line 18
    check-cast v3, Ltxr;

    .line 19
    .line 20
    iget v0, v3, Ltxr;->f:I

    .line 21
    .line 22
    invoke-static {v0}, La;->aH(I)I

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    const/4 v1, 0x1

    .line 27
    if-nez v0, :cond_1

    .line 28
    .line 29
    move v0, v1

    .line 30
    :cond_1
    iget-object v2, p0, Lubv;->e:Ljava/lang/Object;

    .line 31
    .line 32
    check-cast v2, Lwrk;

    .line 33
    .line 34
    invoke-virtual {v2}, Lwrk;->b()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    check-cast v2, Ltzc;

    .line 39
    .line 40
    invoke-interface {v2}, Ltzc;->b()I

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-eq v0, v2, :cond_2

    .line 45
    .line 46
    add-int/2addr p2, v1

    .line 47
    invoke-virtual {p0, p1, p2, p3}, Lubv;->i(Ljava/util/List;II)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    goto :goto_0

    .line 52
    :cond_2
    sget-object v0, Ltya;->a:Ltya;

    .line 53
    .line 54
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    iget-object v1, v3, Ltxr;->g:Ltxm;

    .line 59
    .line 60
    if-nez v1, :cond_3

    .line 61
    .line 62
    sget-object v1, Ltxm;->a:Ltxm;

    .line 63
    .line 64
    :cond_3
    iget-object v1, v1, Ltxm;->b:Ljava/lang/String;

    .line 65
    .line 66
    invoke-virtual {v0}, Laawz;->O()V

    .line 67
    .line 68
    .line 69
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 70
    .line 71
    check-cast v2, Ltya;

    .line 72
    .line 73
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    iget v4, v2, Ltya;->b:I

    .line 77
    .line 78
    or-int/lit8 v4, v4, 0x4

    .line 79
    .line 80
    iput v4, v2, Ltya;->b:I

    .line 81
    .line 82
    iput-object v1, v2, Ltya;->e:Ljava/lang/String;

    .line 83
    .line 84
    invoke-virtual {v0}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast v1, Ltya;

    .line 90
    .line 91
    add-int/lit8 v2, p3, -0x1

    .line 92
    .line 93
    iput v2, v1, Ltya;->f:I

    .line 94
    .line 95
    iget v2, v1, Ltya;->b:I

    .line 96
    .line 97
    or-int/lit8 v2, v2, 0x8

    .line 98
    .line 99
    iput v2, v1, Ltya;->b:I

    .line 100
    .line 101
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    move-object v2, v0

    .line 106
    check-cast v2, Ltya;

    .line 107
    .line 108
    iget-object v0, p0, Lubv;->b:Ljava/lang/Object;

    .line 109
    .line 110
    invoke-interface {v0, v2}, Lubx;->e(Ltya;)Lycb;

    .line 111
    .line 112
    .line 113
    move-result-object v7

    .line 114
    new-instance v0, Lubt;

    .line 115
    .line 116
    move-object v1, p0

    .line 117
    move-object v4, p1

    .line 118
    move v5, p2

    .line 119
    move v6, p3

    .line 120
    invoke-direct/range {v0 .. v6}, Lubt;-><init>(Lubv;Ltya;Ltxr;Ljava/util/List;II)V

    .line 121
    .line 122
    .line 123
    iget-object p0, v1, Lubv;->i:Ljava/lang/Object;

    .line 124
    .line 125
    invoke-static {v7, v0, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 126
    .line 127
    .line 128
    move-result-object p0

    .line 129
    :goto_0
    return-object p0
.end method

.method public final j(ILjava/lang/String;Ljava/lang/String;)Lycb;
    .locals 6

    .line 1
    iget-object v0, p0, Lubv;->h:Ljava/lang/Object;

    .line 2
    .line 3
    move-object v4, v0

    .line 4
    check-cast v4, Lwrk;

    .line 5
    .line 6
    iget-object p0, p0, Lubv;->a:Ljava/lang/Object;

    .line 7
    .line 8
    move-object v0, p0

    .line 9
    check-cast v0, Landroid/content/Context;

    .line 10
    .line 11
    const/4 v5, 0x0

    .line 12
    move v1, p1

    .line 13
    move-object v2, p2

    .line 14
    move-object v3, p3

    .line 15
    invoke-static/range {v0 .. v5}, Lvki;->ai(Landroid/content/Context;ILjava/lang/String;Ljava/lang/String;Lwrk;Z)Landroid/net/Uri;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-nez p0, :cond_0

    .line 20
    .line 21
    const-string p0, "%s: Failed to get file uri!"

    .line 22
    .line 23
    const-string p1, "SharedFileManager"

    .line 24
    .line 25
    invoke-static {p0, p1}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    new-instance p0, Ltxc;

    .line 29
    .line 30
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 31
    .line 32
    .line 33
    const/4 p1, 0x2

    .line 34
    iput p1, p0, Ltxc;->d:I

    .line 35
    .line 36
    sget-object p1, Ltxd;->v:Ltxd;

    .line 37
    .line 38
    iput-object p1, p0, Ltxc;->a:Ltxd;

    .line 39
    .line 40
    invoke-virtual {p0}, Ltxc;->a()Ltxe;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    new-instance p1, Lyco;

    .line 45
    .line 46
    invoke-direct {p1, p0}, Lyco;-><init>(Ljava/lang/Throwable;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    new-instance p1, Lybx;

    .line 51
    .line 52
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :goto_0
    return-object p1
.end method

.method public final l(Ltxq;)Lwze;
    .locals 3

    .line 1
    iget-object v0, p0, Lubv;->l:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {v0}, Ltxg;->x()V

    .line 4
    .line 5
    .line 6
    new-instance v0, Lwza;

    .line 7
    .line 8
    const/4 v1, 0x4

    .line 9
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p0, Lubv;->g:Ljava/lang/Object;

    .line 13
    .line 14
    check-cast v1, Landroid/content/Context;

    .line 15
    .line 16
    iget-object p0, p0, Lubv;->k:Ljava/lang/Object;

    .line 17
    .line 18
    check-cast p0, Lwrk;

    .line 19
    .line 20
    invoke-static {v1, p0, p1}, Lvki;->ad(Landroid/content/Context;Lwrk;Ltxq;)Landroid/net/Uri;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    iget-object p1, p1, Ltxq;->o:Laaxu;

    .line 25
    .line 26
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-eqz v1, :cond_0

    .line 35
    .line 36
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    check-cast v1, Ltxn;

    .line 41
    .line 42
    invoke-static {p0, v1}, Lvki;->ac(Landroid/net/Uri;Ltxn;)Landroid/net/Uri;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/4 p0, 0x0

    .line 51
    invoke-virtual {v0, p0}, Lwza;->f(Z)Lwze;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    return-object p0
.end method

.method public final m(Lwze;Lwze;)Lwze;
    .locals 11

    .line 1
    const-string v0, "FileGroupManager"

    .line 2
    .line 3
    new-instance v1, Lwza;

    .line 4
    .line 5
    const/4 v2, 0x4

    .line 6
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p2}, Lwze;->js()Lxaf;

    .line 10
    .line 11
    .line 12
    move-result-object p2

    .line 13
    invoke-virtual {p2}, Lxaf;->k()Lxfo;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    :goto_0
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const/4 v3, 0x0

    .line 22
    if-eqz v2, :cond_3

    .line 23
    .line 24
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Ljava/util/Map$Entry;

    .line 29
    .line 30
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    if-eqz v4, :cond_2

    .line 35
    .line 36
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-virtual {p1, v4}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    if-eqz v4, :cond_2

    .line 45
    .line 46
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    invoke-virtual {p1, v4}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    move-result-object v4

    .line 54
    check-cast v4, Landroid/net/Uri;

    .line 55
    .line 56
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    check-cast v5, Landroid/net/Uri;

    .line 61
    .line 62
    const/4 v6, 0x2

    .line 63
    const/4 v7, 0x1

    .line 64
    const/4 v8, 0x3

    .line 65
    :try_start_0
    iget-object v9, p0, Lubv;->c:Ljava/lang/Object;

    .line 66
    .line 67
    check-cast v9, Lysr;

    .line 68
    .line 69
    invoke-virtual {v9, v4}, Lysr;->n(Landroid/net/Uri;)Z

    .line 70
    .line 71
    .line 72
    move-result v9

    .line 73
    if-nez v9, :cond_0

    .line 74
    .line 75
    const-string v2, "%s verifyIsolatedFileUris isolated uri does not exist -- unable to verify it matches the expected target! %s %s"

    .line 76
    .line 77
    new-array v9, v8, [Ljava/lang/Object;

    .line 78
    .line 79
    aput-object v0, v9, v3

    .line 80
    .line 81
    aput-object v4, v9, v7

    .line 82
    .line 83
    aput-object v5, v9, v6

    .line 84
    .line 85
    invoke-static {v2, v9}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1

    .line 86
    .line 87
    .line 88
    goto :goto_1

    .line 89
    :cond_0
    :try_start_1
    iget-object v9, p0, Lubv;->g:Ljava/lang/Object;

    .line 90
    .line 91
    iget-object v10, p0, Lubv;->l:Ljava/lang/Object;

    .line 92
    .line 93
    invoke-interface {v10}, Ltxg;->x()V

    .line 94
    .line 95
    .line 96
    check-cast v9, Landroid/content/Context;

    .line 97
    .line 98
    invoke-static {v9, v4}, Lswv;->e(Landroid/content/Context;Landroid/net/Uri;)Landroid/net/Uri;

    .line 99
    .line 100
    .line 101
    move-result-object v9
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_0

    .line 102
    invoke-virtual {v9}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v9

    .line 106
    invoke-virtual {v5}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v10

    .line 110
    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v9

    .line 114
    if-nez v9, :cond_1

    .line 115
    .line 116
    new-array v2, v8, [Ljava/lang/Object;

    .line 117
    .line 118
    aput-object v0, v2, v3

    .line 119
    .line 120
    aput-object v4, v2, v7

    .line 121
    .line 122
    aput-object v5, v2, v6

    .line 123
    .line 124
    const-string v3, "%s verifyIsolatedFileUris isolated file uri does match expected on-device uri! %s %s"

    .line 125
    .line 126
    invoke-static {v3, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_1
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    check-cast v2, Ltxn;

    .line 135
    .line 136
    invoke-virtual {v1, v2, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    goto :goto_1

    .line 140
    :catch_0
    new-array v2, v8, [Ljava/lang/Object;

    .line 141
    .line 142
    aput-object v0, v2, v3

    .line 143
    .line 144
    aput-object v4, v2, v7

    .line 145
    .line 146
    aput-object v5, v2, v6

    .line 147
    .line 148
    const-string v3, "%s verifyIsolatedFileUris unable to read symlink using isolated file uri! %s %s"

    .line 149
    .line 150
    invoke-static {v3, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 151
    .line 152
    .line 153
    goto :goto_1

    .line 154
    :catch_1
    new-array v2, v8, [Ljava/lang/Object;

    .line 155
    .line 156
    aput-object v0, v2, v3

    .line 157
    .line 158
    aput-object v4, v2, v7

    .line 159
    .line 160
    aput-object v5, v2, v6

    .line 161
    .line 162
    const-string v3, "%s verifyIsolatedFileUris unable to check if isolated uri exists! %s %s"

    .line 163
    .line 164
    invoke-static {v3, v2}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    :cond_2
    :goto_1
    goto/16 :goto_0

    .line 168
    .line 169
    :cond_3
    invoke-virtual {v1, v3}, Lwza;->f(Z)Lwze;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    return-object p0
.end method

.method public final n(Ltxq;)Lycb;
    .locals 5

    .line 1
    iget-boolean v0, p1, Ltxq;->n:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lybx;->a:Lycb;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    :try_start_0
    iget-object v0, p0, Lubv;->g:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object v1, p0, Lubv;->k:Ljava/lang/Object;

    .line 11
    .line 12
    iget-object v2, p0, Lubv;->c:Ljava/lang/Object;

    .line 13
    .line 14
    iget-object v3, p0, Lubv;->l:Ljava/lang/Object;

    .line 15
    .line 16
    invoke-interface {v3}, Ltxg;->x()V

    .line 17
    .line 18
    .line 19
    check-cast v2, Lysr;

    .line 20
    .line 21
    check-cast v1, Lwrk;

    .line 22
    .line 23
    check-cast v0, Landroid/content/Context;

    .line 24
    .line 25
    invoke-static {v0, v1, p1, v2}, Lvki;->au(Landroid/content/Context;Lwrk;Ltxq;Lysr;)V
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 26
    .line 27
    .line 28
    iget-object v0, p1, Ltxq;->o:Laaxu;

    .line 29
    .line 30
    new-instance v1, Loej;

    .line 31
    .line 32
    const/16 v2, 0xd

    .line 33
    .line 34
    invoke-direct {v1, v2}, Loej;-><init>(I)V

    .line 35
    .line 36
    .line 37
    invoke-interface {v0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 38
    .line 39
    .line 40
    move-result-object v2

    .line 41
    invoke-static {v2, v1}, Lwcs;->ai(Ljava/util/Iterator;Lwrm;)Lwrk;

    .line 42
    .line 43
    .line 44
    move-result-object v1

    .line 45
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 46
    .line 47
    .line 48
    move-result v1

    .line 49
    if-eqz v1, :cond_1

    .line 50
    .line 51
    new-instance p0, Ljava/lang/UnsupportedOperationException;

    .line 52
    .line 53
    const-string p1, "Preserve File Paths is invalid with Android Blob Sharing"

    .line 54
    .line 55
    invoke-direct {p0, p1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    goto :goto_0

    .line 63
    :cond_1
    iget-object v1, p0, Lubv;->l:Ljava/lang/Object;

    .line 64
    .line 65
    invoke-interface {v1}, Ltxg;->x()V

    .line 66
    .line 67
    .line 68
    iget-object v1, p0, Lubv;->g:Ljava/lang/Object;

    .line 69
    .line 70
    iget-object v2, p0, Lubv;->k:Ljava/lang/Object;

    .line 71
    .line 72
    check-cast v2, Lwrk;

    .line 73
    .line 74
    check-cast v1, Landroid/content/Context;

    .line 75
    .line 76
    invoke-static {v1, v2, p1}, Lvki;->ad(Landroid/content/Context;Lwrk;Ltxq;)Landroid/net/Uri;

    .line 77
    .line 78
    .line 79
    invoke-virtual {p0, p1}, Lubv;->l(Ltxq;)Lwze;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    invoke-virtual {p0, p1}, Lubv;->t(Ltxq;)Lycb;

    .line 84
    .line 85
    .line 86
    move-result-object v2

    .line 87
    new-instance v3, Lqbl;

    .line 88
    .line 89
    const/4 v4, 0x7

    .line 90
    invoke-direct {v3, p0, v0, v1, v4}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 91
    .line 92
    .line 93
    iget-object v0, p0, Lubv;->e:Ljava/lang/Object;

    .line 94
    .line 95
    invoke-static {v2, v3, v0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    new-instance v2, Liwe;

    .line 100
    .line 101
    const/16 v3, 0x13

    .line 102
    .line 103
    invoke-direct {v2, p0, p1, v3}, Liwe;-><init>(Lubv;Ltxq;I)V

    .line 104
    .line 105
    .line 106
    invoke-static {v1, v2, v0}, Lwcs;->J(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 107
    .line 108
    .line 109
    move-object p0, v1

    .line 110
    goto :goto_0

    .line 111
    :catch_0
    move-exception p0

    .line 112
    invoke-static {}, Ltxe;->a()Ltxc;

    .line 113
    .line 114
    .line 115
    move-result-object p1

    .line 116
    sget-object v0, Ltxd;->N:Ltxd;

    .line 117
    .line 118
    iput-object v0, p1, Ltxc;->a:Ltxd;

    .line 119
    .line 120
    const-string v0, "Unable to cleanup symlink structure"

    .line 121
    .line 122
    iput-object v0, p1, Ltxc;->b:Ljava/lang/String;

    .line 123
    .line 124
    iput-object p0, p1, Ltxc;->c:Ljava/lang/Throwable;

    .line 125
    .line 126
    invoke-virtual {p1}, Ltxc;->a()Ltxe;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    invoke-static {p0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 131
    .line 132
    .line 133
    move-result-object p0

    .line 134
    :goto_0
    return-object p0

    .line 135
    :catch_1
    move-exception p1

    .line 136
    iget-object p0, p0, Lubv;->l:Ljava/lang/Object;

    .line 137
    .line 138
    invoke-interface {p0}, Ltxg;->x()V

    .line 139
    .line 140
    .line 141
    throw p1
.end method

.method public final o(Ltxx;Ltxs;Lyah;)Lycb;
    .locals 9

    .line 1
    new-instance v2, Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    invoke-direct {v2}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    invoke-virtual {p0, p1, v0}, Lubv;->q(Ltxx;Z)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object v7

    .line 11
    new-instance v0, Lhzd;

    .line 12
    .line 13
    const/16 v6, 0xc

    .line 14
    .line 15
    move-object v1, p0

    .line 16
    move-object v4, p2

    .line 17
    move-object v5, p3

    .line 18
    move-object v3, v2

    .line 19
    move-object v2, p1

    .line 20
    invoke-direct/range {v0 .. v6}, Lhzd;-><init>(Lubv;Ltxx;Ljava/util/concurrent/atomic/AtomicReference;Ltxs;Lyah;I)V

    .line 21
    .line 22
    .line 23
    invoke-virtual {v1, v7, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    new-instance v0, Llay;

    .line 28
    .line 29
    const/16 v4, 0xf

    .line 30
    .line 31
    const/4 v5, 0x0

    .line 32
    move-object v8, v3

    .line 33
    move-object v3, v2

    .line 34
    move-object v2, v8

    .line 35
    invoke-direct/range {v0 .. v5}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 36
    .line 37
    .line 38
    sget p1, Lwnx;->a:I

    .line 39
    .line 40
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    new-instance p2, Lyaj;

    .line 45
    .line 46
    const/4 p3, 0x1

    .line 47
    invoke-direct {p2, p1, v0, p3}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 48
    .line 49
    .line 50
    sget p1, Lxzi;->d:I

    .line 51
    .line 52
    iget-object p1, v1, Lubv;->e:Ljava/lang/Object;

    .line 53
    .line 54
    new-instance p3, Lxzg;

    .line 55
    .line 56
    const-class v0, Ljava/lang/Exception;

    .line 57
    .line 58
    invoke-direct {p3, p0, v0, p2}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 59
    .line 60
    .line 61
    invoke-static {p1, p3}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    invoke-interface {p0, p3, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 66
    .line 67
    .line 68
    return-object p3
.end method

.method public final p(Ltyb;Ltxn;Ltxq;)Lycb;
    .locals 8

    .line 1
    iget-boolean p1, p1, Ltyb;->e:Z

    .line 2
    .line 3
    if-nez p1, :cond_1

    .line 4
    .line 5
    iget-object p1, p2, Ltxn;->o:Ljava/lang/String;

    .line 6
    .line 7
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    sget-object p0, Luas;->c:Luas;

    .line 14
    .line 15
    new-instance p1, Lybx;

    .line 16
    .line 17
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    iget-object p1, p0, Lubv;->g:Ljava/lang/Object;

    .line 22
    .line 23
    iget-object v2, p2, Ltxn;->o:Ljava/lang/String;

    .line 24
    .line 25
    iget-object v0, p0, Lubv;->c:Ljava/lang/Object;

    .line 26
    .line 27
    iget-object v7, p0, Lubv;->a:Ljava/lang/Object;

    .line 28
    .line 29
    move-object v1, v0

    .line 30
    new-instance v0, Lude;

    .line 31
    .line 32
    move-object v3, v1

    .line 33
    check-cast v3, Lysr;

    .line 34
    .line 35
    move-object v1, p1

    .line 36
    check-cast v1, Landroid/content/Context;

    .line 37
    .line 38
    const/4 v6, 0x0

    .line 39
    move-object v4, p2

    .line 40
    move-object v5, p3

    .line 41
    invoke-direct/range {v0 .. v6}, Lude;-><init>(Landroid/content/Context;Ljava/lang/String;Lysr;Ltxn;Ltxq;I)V

    .line 42
    .line 43
    .line 44
    invoke-static {v0, v7}, Lwcs;->G(Lyag;Ljava/util/concurrent/Executor;)Lycb;

    .line 45
    .line 46
    .line 47
    move-result-object p1

    .line 48
    new-instance p2, Ltyp;

    .line 49
    .line 50
    const/4 p3, 0x4

    .line 51
    invoke-direct {p2, p3}, Ltyp;-><init>(I)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0, p1, p2}, Lubv;->y(Lycb;Lwqz;)Lycb;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    goto :goto_0

    .line 59
    :cond_1
    sget-object p0, Luas;->b:Luas;

    .line 60
    .line 61
    new-instance p1, Lybx;

    .line 62
    .line 63
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    :goto_0
    return-object p1
.end method

.method public final q(Ltxx;Z)Lycb;
    .locals 2

    .line 1
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p1}, Laawz;->O()V

    .line 6
    .line 7
    .line 8
    iget-object v0, p1, Laawz;->b:Laaxe;

    .line 9
    .line 10
    check-cast v0, Ltxx;

    .line 11
    .line 12
    iget v1, v0, Ltxx;->b:I

    .line 13
    .line 14
    or-int/lit8 v1, v1, 0x8

    .line 15
    .line 16
    iput v1, v0, Ltxx;->b:I

    .line 17
    .line 18
    iput-boolean p2, v0, Ltxx;->f:Z

    .line 19
    .line 20
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Ltxx;

    .line 25
    .line 26
    iget-object p0, p0, Lubv;->j:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-interface {p0, p1}, Luau;->g(Ltxx;)Lycb;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    return-object p0
.end method

.method public final r(Ltxq;ZZII)Lycb;
    .locals 9

    .line 1
    if-ge p4, p5, :cond_1

    .line 2
    .line 3
    iget-object v0, p1, Ltxq;->o:Laaxu;

    .line 4
    .line 5
    invoke-interface {v0, p4}, Laaxu;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    move-object v2, v0

    .line 10
    check-cast v2, Ltxn;

    .line 11
    .line 12
    iget-object v0, v2, Ltxn;->d:Ljava/lang/String;

    .line 13
    .line 14
    const-string v1, "file"

    .line 15
    .line 16
    const-string v3, "asset"

    .line 17
    .line 18
    invoke-static {v1, v3}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-static {v0, v1}, Lvki;->aa(Ljava/lang/String;Lxaf;)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    if-eqz v0, :cond_0

    .line 27
    .line 28
    add-int/lit8 p4, p4, 0x1

    .line 29
    .line 30
    invoke-virtual/range {p0 .. p5}, Lubv;->r(Ltxq;ZZII)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_1

    .line 35
    :cond_0
    invoke-virtual {p0, v2, p1}, Lubv;->s(Ltxn;Ltxq;)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 40
    .line 41
    .line 42
    move-result-object v8

    .line 43
    new-instance v0, Luar;

    .line 44
    .line 45
    move-object v1, p0

    .line 46
    move-object v3, p1

    .line 47
    move v4, p2

    .line 48
    move v5, p3

    .line 49
    move v6, p4

    .line 50
    move v7, p5

    .line 51
    invoke-direct/range {v0 .. v7}, Luar;-><init>(Lubv;Ltxn;Ltxq;ZZII)V

    .line 52
    .line 53
    .line 54
    iget-object p0, p0, Lubv;->e:Ljava/lang/Object;

    .line 55
    .line 56
    invoke-virtual {v8, v0, p0}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    goto :goto_1

    .line 61
    :cond_1
    if-eqz p2, :cond_2

    .line 62
    .line 63
    sget-object p0, Luat;->c:Luat;

    .line 64
    .line 65
    new-instance p1, Lybx;

    .line 66
    .line 67
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    goto :goto_0

    .line 71
    :cond_2
    if-eqz p3, :cond_3

    .line 72
    .line 73
    sget-object p0, Luat;->a:Luat;

    .line 74
    .line 75
    new-instance p1, Lybx;

    .line 76
    .line 77
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 78
    .line 79
    .line 80
    goto :goto_0

    .line 81
    :cond_3
    sget-object p0, Luat;->b:Luat;

    .line 82
    .line 83
    new-instance p1, Lybx;

    .line 84
    .line 85
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    :goto_0
    move-object p0, p1

    .line 89
    :goto_1
    return-object p0
.end method

.method public final s(Ltxn;Ltxq;)Lycb;
    .locals 5

    .line 1
    iget v0, p2, Ltxq;->j:I

    .line 2
    .line 3
    invoke-static {v0}, La;->at(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    move v0, v1

    .line 11
    :cond_0
    invoke-static {p1, v0}, Lvki;->an(Ltxn;I)Ltya;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iget-object v0, p0, Lubv;->f:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v0, Lubv;

    .line 18
    .line 19
    invoke-virtual {v0, p1}, Lubv;->f(Ltya;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    new-instance v2, Lsdc;

    .line 24
    .line 25
    const/16 v3, 0xa

    .line 26
    .line 27
    invoke-direct {v2, v3}, Lsdc;-><init>(I)V

    .line 28
    .line 29
    .line 30
    sget v3, Lwnx;->a:I

    .line 31
    .line 32
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    new-instance v4, Lyaj;

    .line 37
    .line 38
    invoke-direct {v4, v3, v2, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 39
    .line 40
    .line 41
    new-instance v1, Lxzz;

    .line 42
    .line 43
    invoke-direct {v1, p1, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 44
    .line 45
    .line 46
    iget-object v0, v0, Lubv;->i:Ljava/lang/Object;

    .line 47
    .line 48
    invoke-static {v0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-interface {p1, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 53
    .line 54
    .line 55
    invoke-static {v1}, Luds;->d(Lycb;)Luds;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    new-instance v0, Ltgh;

    .line 60
    .line 61
    const/16 v1, 0xc

    .line 62
    .line 63
    invoke-direct {v0, p2, v1}, Ltgh;-><init>(Ljava/lang/Object;I)V

    .line 64
    .line 65
    .line 66
    iget-object p0, p0, Lubv;->e:Ljava/lang/Object;

    .line 67
    .line 68
    const-class p2, Lubw;

    .line 69
    .line 70
    invoke-virtual {p1, p2, v0, p0}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    return-object p0
.end method

.method public final t(Ltxq;)Lycb;
    .locals 7

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    new-instance v2, Lwza;

    .line 8
    .line 9
    invoke-direct {v2, v1}, Lwza;-><init>(I)V

    .line 10
    .line 11
    .line 12
    iget-object v1, p1, Ltxq;->o:Laaxu;

    .line 13
    .line 14
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v3

    .line 22
    if-eqz v3, :cond_2

    .line 23
    .line 24
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    check-cast v3, Ltxn;

    .line 29
    .line 30
    iget-object v4, v3, Ltxn;->d:Ljava/lang/String;

    .line 31
    .line 32
    const-string v5, "file"

    .line 33
    .line 34
    const-string v6, "asset"

    .line 35
    .line 36
    invoke-static {v5, v6}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 37
    .line 38
    .line 39
    move-result-object v5

    .line 40
    invoke-static {v4, v5}, Lvki;->aa(Ljava/lang/String;Lxaf;)Z

    .line 41
    .line 42
    .line 43
    move-result v4

    .line 44
    if-eqz v4, :cond_0

    .line 45
    .line 46
    iget-object v4, v3, Ltxn;->d:Ljava/lang/String;

    .line 47
    .line 48
    invoke-static {v4}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    invoke-virtual {v0, v3, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    goto :goto_1

    .line 56
    :cond_0
    iget v4, p1, Ltxq;->j:I

    .line 57
    .line 58
    invoke-static {v4}, La;->at(I)I

    .line 59
    .line 60
    .line 61
    move-result v4

    .line 62
    if-nez v4, :cond_1

    .line 63
    .line 64
    const/4 v4, 0x1

    .line 65
    :cond_1
    invoke-static {v3, v4}, Lvki;->an(Ltxn;I)Ltya;

    .line 66
    .line 67
    .line 68
    move-result-object v4

    .line 69
    invoke-virtual {v2, v3, v4}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    :goto_1
    goto :goto_0

    .line 73
    :cond_2
    const/4 p1, 0x0

    .line 74
    invoke-virtual {v2, p1}, Lwza;->f(Z)Lwze;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    iget-object v1, p0, Lubv;->f:Ljava/lang/Object;

    .line 79
    .line 80
    invoke-virtual {p1}, Lwze;->d()Lwyn;

    .line 81
    .line 82
    .line 83
    move-result-object v2

    .line 84
    invoke-static {v2}, Lxaf;->n(Ljava/util/Collection;)Lxaf;

    .line 85
    .line 86
    .line 87
    move-result-object v2

    .line 88
    check-cast v1, Lubv;

    .line 89
    .line 90
    invoke-virtual {v1, v2}, Lubv;->e(Lxaf;)Lycb;

    .line 91
    .line 92
    .line 93
    move-result-object v1

    .line 94
    invoke-static {v1}, Luds;->d(Lycb;)Luds;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    new-instance v2, Ltci;

    .line 99
    .line 100
    const/16 v3, 0x8

    .line 101
    .line 102
    const/4 v4, 0x0

    .line 103
    invoke-direct {v2, p1, v0, v3, v4}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 104
    .line 105
    .line 106
    iget-object p0, p0, Lubv;->e:Ljava/lang/Object;

    .line 107
    .line 108
    invoke-virtual {v1, v2, p0}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    return-object p0
.end method

.method public final u(Ltxq;Ltxn;Ltya;)Lycb;
    .locals 7

    .line 1
    iget-object v0, p0, Lubv;->f:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Lubv;

    .line 4
    .line 5
    invoke-virtual {v0, p3}, Lubv;->f(Ltya;)Lycb;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    new-instance v1, Lgaa;

    .line 10
    .line 11
    const/16 v6, 0x11

    .line 12
    .line 13
    move-object v2, p0

    .line 14
    move-object v4, p1

    .line 15
    move-object v5, p2

    .line 16
    move-object v3, p3

    .line 17
    invoke-direct/range {v1 .. v6}, Lgaa;-><init>(Lubv;Ltya;Ltxq;Ltxn;I)V

    .line 18
    .line 19
    .line 20
    sget p0, Lwnx;->a:I

    .line 21
    .line 22
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    new-instance p1, Lyaj;

    .line 27
    .line 28
    const/4 p2, 0x1

    .line 29
    invoke-direct {p1, p0, v1, p2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 30
    .line 31
    .line 32
    sget p0, Lxzi;->d:I

    .line 33
    .line 34
    iget-object p0, v2, Lubv;->e:Ljava/lang/Object;

    .line 35
    .line 36
    new-instance p2, Lxzg;

    .line 37
    .line 38
    const-class p3, Lubw;

    .line 39
    .line 40
    invoke-direct {p2, v0, p3, p1}, Lxzg;-><init>(Lycb;Ljava/lang/Class;Lyah;)V

    .line 41
    .line 42
    .line 43
    invoke-static {p0, p2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-interface {v0, p2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 48
    .line 49
    .line 50
    return-object p2
.end method

.method public final v(Lyah;)Lycb;
    .locals 7

    .line 1
    new-instance v2, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lubv;->j:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-interface {v0}, Luau;->d()Lycb;

    .line 9
    .line 10
    .line 11
    move-result-object v6

    .line 12
    new-instance v0, Llay;

    .line 13
    .line 14
    const/16 v4, 0x13

    .line 15
    .line 16
    const/4 v5, 0x0

    .line 17
    move-object v1, p0

    .line 18
    move-object v3, p1

    .line 19
    invoke-direct/range {v0 .. v5}, Llay;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v1, v6, v0}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0
.end method

.method public final w(Ltxx;Ltxe;JLjava/lang/String;)Lycb;
    .locals 4

    .line 1
    sget-object v0, Lxyj;->a:Lxyj;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p1, Ltxx;->c:Ljava/lang/String;

    .line 8
    .line 9
    invoke-virtual {v0}, Laawz;->O()V

    .line 10
    .line 11
    .line 12
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 13
    .line 14
    check-cast v2, Lxyj;

    .line 15
    .line 16
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    iget v3, v2, Lxyj;->b:I

    .line 20
    .line 21
    or-int/lit8 v3, v3, 0x1

    .line 22
    .line 23
    iput v3, v2, Lxyj;->b:I

    .line 24
    .line 25
    iput-object v1, v2, Lxyj;->c:Ljava/lang/String;

    .line 26
    .line 27
    iget-object v1, p1, Ltxx;->d:Ljava/lang/String;

    .line 28
    .line 29
    invoke-virtual {v0}, Laawz;->O()V

    .line 30
    .line 31
    .line 32
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 33
    .line 34
    check-cast v2, Lxyj;

    .line 35
    .line 36
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    iget v3, v2, Lxyj;->b:I

    .line 40
    .line 41
    or-int/lit8 v3, v3, 0x4

    .line 42
    .line 43
    iput v3, v2, Lxyj;->b:I

    .line 44
    .line 45
    iput-object v1, v2, Lxyj;->e:Ljava/lang/String;

    .line 46
    .line 47
    invoke-virtual {v0}, Laawz;->O()V

    .line 48
    .line 49
    .line 50
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 51
    .line 52
    check-cast v1, Lxyj;

    .line 53
    .line 54
    iget v2, v1, Lxyj;->b:I

    .line 55
    .line 56
    or-int/lit8 v2, v2, 0x40

    .line 57
    .line 58
    iput v2, v1, Lxyj;->b:I

    .line 59
    .line 60
    iput-wide p3, v1, Lxyj;->h:J

    .line 61
    .line 62
    invoke-virtual {v0}, Laawz;->O()V

    .line 63
    .line 64
    .line 65
    iget-object p3, v0, Laawz;->b:Laaxe;

    .line 66
    .line 67
    check-cast p3, Lxyj;

    .line 68
    .line 69
    invoke-static {p5}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    iget p4, p3, Lxyj;->b:I

    .line 73
    .line 74
    or-int/lit16 p4, p4, 0x80

    .line 75
    .line 76
    iput p4, p3, Lxyj;->b:I

    .line 77
    .line 78
    iput-object p5, p3, Lxyj;->i:Ljava/lang/String;

    .line 79
    .line 80
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    invoke-virtual {p1}, Laawz;->O()V

    .line 85
    .line 86
    .line 87
    iget-object p3, p1, Laawz;->b:Laaxe;

    .line 88
    .line 89
    check-cast p3, Ltxx;

    .line 90
    .line 91
    iget p4, p3, Ltxx;->b:I

    .line 92
    .line 93
    or-int/lit8 p4, p4, 0x8

    .line 94
    .line 95
    iput p4, p3, Ltxx;->b:I

    .line 96
    .line 97
    const/4 p4, 0x0

    .line 98
    iput-boolean p4, p3, Ltxx;->f:Z

    .line 99
    .line 100
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 101
    .line 102
    .line 103
    move-result-object p1

    .line 104
    check-cast p1, Ltxx;

    .line 105
    .line 106
    iget-object p3, p0, Lubv;->j:Ljava/lang/Object;

    .line 107
    .line 108
    invoke-interface {p3, p1}, Luau;->g(Ltxx;)Lycb;

    .line 109
    .line 110
    .line 111
    move-result-object p1

    .line 112
    new-instance p3, Lfyd;

    .line 113
    .line 114
    const/16 p4, 0x10

    .line 115
    .line 116
    const/4 p5, 0x0

    .line 117
    invoke-direct {p3, v0, p2, p4, p5}, Lfyd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 118
    .line 119
    .line 120
    invoke-virtual {p0, p1, p3}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    return-object p0
.end method

.method public final x(Ltxq;II)Lycb;
    .locals 9

    .line 1
    if-ge p2, p3, :cond_2

    .line 2
    .line 3
    iget-object v0, p1, Ltxq;->o:Laaxu;

    .line 4
    .line 5
    invoke-interface {v0, p2}, Laaxu;->get(I)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ltxn;

    .line 10
    .line 11
    iget-object v1, v0, Ltxn;->d:Ljava/lang/String;

    .line 12
    .line 13
    const-string v2, "file"

    .line 14
    .line 15
    const-string v3, "asset"

    .line 16
    .line 17
    invoke-static {v2, v3}, Lxaf;->q(Ljava/lang/Object;Ljava/lang/Object;)Lxaf;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-static {v1, v2}, Lvki;->aa(Ljava/lang/String;Lxaf;)Z

    .line 22
    .line 23
    .line 24
    move-result v1

    .line 25
    const/4 v2, 0x1

    .line 26
    if-nez v1, :cond_1

    .line 27
    .line 28
    iget v1, p1, Ltxq;->j:I

    .line 29
    .line 30
    invoke-static {v1}, La;->at(I)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-nez v1, :cond_0

    .line 35
    .line 36
    move v1, v2

    .line 37
    :cond_0
    invoke-static {v0, v1}, Lvki;->an(Ltxn;I)Ltya;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    iget-object v1, p0, Lubv;->f:Ljava/lang/Object;

    .line 42
    .line 43
    move-object v3, v1

    .line 44
    check-cast v3, Lubv;

    .line 45
    .line 46
    iget-object v4, v3, Lubv;->b:Ljava/lang/Object;

    .line 47
    .line 48
    invoke-interface {v4, v0}, Lubx;->e(Ltya;)Lycb;

    .line 49
    .line 50
    .line 51
    move-result-object v4

    .line 52
    new-instance v5, Luba;

    .line 53
    .line 54
    const/16 v6, 0xd

    .line 55
    .line 56
    const/4 v7, 0x0

    .line 57
    invoke-direct {v5, v1, v0, v6, v7}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 58
    .line 59
    .line 60
    sget v0, Lwnx;->a:I

    .line 61
    .line 62
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    new-instance v1, Lyaj;

    .line 67
    .line 68
    invoke-direct {v1, v0, v5, v2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 69
    .line 70
    .line 71
    iget-object v0, v3, Lubv;->i:Ljava/lang/Object;

    .line 72
    .line 73
    sget v2, Lyab;->c:I

    .line 74
    .line 75
    new-instance v2, Lxzz;

    .line 76
    .line 77
    invoke-direct {v2, v4, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 78
    .line 79
    .line 80
    invoke-static {v0, v2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-interface {v4, v2, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 85
    .line 86
    .line 87
    new-instance v3, Luai;

    .line 88
    .line 89
    const/4 v8, 0x0

    .line 90
    move-object v4, p0

    .line 91
    move-object v5, p1

    .line 92
    move v6, p2

    .line 93
    move v7, p3

    .line 94
    invoke-direct/range {v3 .. v8}, Luai;-><init>(Lubv;Ltxq;III)V

    .line 95
    .line 96
    .line 97
    invoke-virtual {v4, v2, v3}, Lubv;->z(Lycb;Lyah;)Lycb;

    .line 98
    .line 99
    .line 100
    move-result-object p0

    .line 101
    goto :goto_0

    .line 102
    :cond_1
    move-object v4, p0

    .line 103
    move-object v5, p1

    .line 104
    move v6, p2

    .line 105
    move v7, p3

    .line 106
    add-int/lit8 p2, v6, 0x1

    .line 107
    .line 108
    invoke-virtual {v4, v5, p2, v7}, Lubv;->x(Ltxq;II)Lycb;

    .line 109
    .line 110
    .line 111
    move-result-object p0

    .line 112
    goto :goto_0

    .line 113
    :cond_2
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 114
    .line 115
    new-instance p1, Lybx;

    .line 116
    .line 117
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 118
    .line 119
    .line 120
    move-object p0, p1

    .line 121
    :goto_0
    return-object p0
.end method

.method public final y(Lycb;Lwqz;)Lycb;
    .locals 2

    .line 1
    sget v0, Lwnx;->a:I

    .line 2
    .line 3
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lwnv;

    .line 8
    .line 9
    invoke-direct {v1, v0, p2}, Lwnv;-><init>(Lwnp;Lwqz;)V

    .line 10
    .line 11
    .line 12
    sget p2, Lyab;->c:I

    .line 13
    .line 14
    iget-object p0, p0, Lubv;->e:Ljava/lang/Object;

    .line 15
    .line 16
    new-instance p2, Lyaa;

    .line 17
    .line 18
    invoke-direct {p2, p1, v1}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 19
    .line 20
    .line 21
    invoke-static {p0, p2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-interface {p1, p2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 26
    .line 27
    .line 28
    return-object p2
.end method

.method public final z(Lycb;Lyah;)Lycb;
    .locals 3

    .line 1
    sget v0, Lwnx;->a:I

    .line 2
    .line 3
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Lyaj;

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    invoke-direct {v1, v0, p2, v2}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 11
    .line 12
    .line 13
    sget p2, Lyab;->c:I

    .line 14
    .line 15
    iget-object p0, p0, Lubv;->e:Ljava/lang/Object;

    .line 16
    .line 17
    new-instance p2, Lxzz;

    .line 18
    .line 19
    invoke-direct {p2, p1, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 20
    .line 21
    .line 22
    invoke-static {p0, p2}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-interface {p1, p2, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 27
    .line 28
    .line 29
    return-object p2
.end method
