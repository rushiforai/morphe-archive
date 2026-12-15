.class public final Ladnk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ladbq;
.implements Ladfk;


# instance fields
.field public final a:Lacwc;

.field public final b:Ladbg;

.field public c:Ljava/lang/Object;

.field public d:I

.field public e:Ljava/lang/Object;

.field private f:Ljava/util/List;


# direct methods
.method public constructor <init>(Lacwc;)V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ladnk;->a:Lacwc;

    .line 5
    .line 6
    sget-object p1, Ladnl;->b:Ladme;

    .line 7
    .line 8
    sget-object v0, Ladbh;->a:Ladbh;

    .line 9
    .line 10
    new-instance v1, Ladbg;

    .line 11
    .line 12
    invoke-direct {v1, p1, v0}, Ladbg;-><init>(Ljava/lang/Object;Lacyz;)V

    .line 13
    .line 14
    .line 15
    iput-object v1, p0, Ladnk;->b:Ladbg;

    .line 16
    .line 17
    new-instance p1, Ljava/util/ArrayList;

    .line 18
    .line 19
    const/4 v0, 0x2

    .line 20
    invoke-direct {p1, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Ladnk;->f:Ljava/util/List;

    .line 24
    .line 25
    const/4 p1, -0x1

    .line 26
    iput p1, p0, Ladnk;->d:I

    .line 27
    .line 28
    sget-object p1, Ladnl;->e:Ladme;

    .line 29
    .line 30
    iput-object p1, p0, Ladnk;->e:Ljava/lang/Object;

    .line 31
    .line 32
    return-void
.end method

.method public static synthetic c(Ladnk;Lacvx;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Ladnk;->b:Ladbg;

    .line 2
    .line 3
    iget-object v0, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    instance-of v0, v0, Ladnh;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    invoke-direct {p0, p1}, Ladnk;->j(Lacvx;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    invoke-virtual {p0, p1}, Ladnk;->d(Lacvx;)Ljava/lang/Object;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    :goto_0
    return-object p0
.end method

.method private final j(Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-boolean v0, Ladck;->a:Z

    .line 2
    .line 3
    iget-object v0, p0, Ladnk;->b:Ladbg;

    .line 4
    .line 5
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    const-string v2, "null cannot be cast to non-null type kotlinx.coroutines.selects.SelectImplementation.ClauseData<R of kotlinx.coroutines.selects.SelectImplementation>"

    .line 8
    .line 9
    invoke-static {v1, v2}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    check-cast v1, Ladnh;

    .line 13
    .line 14
    iget-object v2, p0, Ladnk;->e:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v3, p0, Ladnk;->f:Ljava/util/List;

    .line 17
    .line 18
    if-eqz v3, :cond_2

    .line 19
    .line 20
    invoke-interface {v3}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-eqz v4, :cond_1

    .line 29
    .line 30
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    check-cast v4, Ladnh;

    .line 35
    .line 36
    if-eq v4, v1, :cond_0

    .line 37
    .line 38
    invoke-virtual {v4}, Ladnh;->c()V

    .line 39
    .line 40
    .line 41
    :cond_0
    goto :goto_0

    .line 42
    :cond_1
    sget-object v3, Ladnl;->c:Ladme;

    .line 43
    .line 44
    invoke-virtual {v0, v3}, Ladbg;->c(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    sget-object v0, Ladnl;->e:Ladme;

    .line 48
    .line 49
    iput-object v0, p0, Ladnk;->e:Ljava/lang/Object;

    .line 50
    .line 51
    const/4 v0, 0x0

    .line 52
    iput-object v0, p0, Ladnk;->f:Ljava/util/List;

    .line 53
    .line 54
    :cond_2
    sget-boolean v0, Ladck;->b:Z

    .line 55
    .line 56
    if-nez v0, :cond_3

    .line 57
    .line 58
    invoke-virtual {v1, v2}, Ladnh;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    invoke-virtual {v1, p0, p1}, Ladnh;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_1

    .line 67
    :cond_3
    invoke-virtual {p0, v1, v2, p1}, Ladnk;->e(Ladnh;Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    :goto_1
    return-object p0
.end method

.method private final k(Ljava/lang/Object;)Ladnh;
    .locals 3

    .line 1
    iget-object p0, p0, Ladnk;->f:Ljava/util/List;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_2

    .line 5
    .line 6
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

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
    if-eqz v1, :cond_1

    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    move-object v2, v1

    .line 21
    check-cast v2, Ladnh;

    .line 22
    .line 23
    iget-object v2, v2, Ladnh;->a:Ljava/lang/Object;

    .line 24
    .line 25
    if-ne v2, p1, :cond_0

    .line 26
    .line 27
    move-object v0, v1

    .line 28
    goto :goto_1

    .line 29
    :cond_0
    goto :goto_0

    .line 30
    :cond_1
    :goto_1
    check-cast v0, Ladnh;

    .line 31
    .line 32
    if-eqz v0, :cond_3

    .line 33
    .line 34
    :cond_2
    return-object v0

    .line 35
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 36
    .line 37
    const-string v0, "Clause with object "

    .line 38
    .line 39
    const-string v1, " is not found"

    .line 40
    .line 41
    invoke-static {p1, v0, v1}, La;->ce(Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p0
.end method


# virtual methods
.method public final F(Ladla;I)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final a(Ljava/lang/Object;Ljava/lang/Object;)I
    .locals 5

    .line 1
    :goto_0
    iget-object v0, p0, Ladnk;->b:Ladbg;

    .line 2
    .line 3
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    instance-of v2, v1, Ladbr;

    .line 6
    .line 7
    const/4 v3, 0x2

    .line 8
    if-eqz v2, :cond_1

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ladnk;->k(Ljava/lang/Object;)Ladnh;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    if-eqz v2, :cond_3

    .line 15
    .line 16
    invoke-virtual {v2, p0, p2}, Ladnh;->d(Ladnk;Ljava/lang/Object;)Lacxx;

    .line 17
    .line 18
    .line 19
    move-result-object v4

    .line 20
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_3

    .line 25
    .line 26
    check-cast v1, Ladbr;

    .line 27
    .line 28
    iput-object p2, p0, Ladnk;->e:Ljava/lang/Object;

    .line 29
    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    invoke-interface {v1, p1, v4}, Ladbr;->l(Ljava/lang/Object;Lacxx;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    if-nez p1, :cond_0

    .line 37
    .line 38
    sget-object p1, Ladnl;->e:Ladme;

    .line 39
    .line 40
    iput-object p1, p0, Ladnk;->e:Ljava/lang/Object;

    .line 41
    .line 42
    goto :goto_1

    .line 43
    :cond_0
    invoke-interface {v1, p1}, Ladbr;->e(Ljava/lang/Object;)V

    .line 44
    .line 45
    .line 46
    const/4 v3, 0x0

    .line 47
    goto :goto_1

    .line 48
    :cond_1
    sget-object v2, Ladnl;->c:Ladme;

    .line 49
    .line 50
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    if-nez v2, :cond_5

    .line 55
    .line 56
    instance-of v2, v1, Ladnh;

    .line 57
    .line 58
    if-nez v2, :cond_5

    .line 59
    .line 60
    sget-object v2, Ladnl;->d:Ladme;

    .line 61
    .line 62
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 63
    .line 64
    .line 65
    move-result v2

    .line 66
    if-nez v2, :cond_6

    .line 67
    .line 68
    sget-object v2, Ladnl;->b:Ladme;

    .line 69
    .line 70
    invoke-static {v1, v2}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v2

    .line 74
    const/4 v3, 0x1

    .line 75
    if-eqz v2, :cond_2

    .line 76
    .line 77
    invoke-static {p1}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    if-eqz v0, :cond_3

    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_2
    instance-of v2, v1, Ljava/util/List;

    .line 89
    .line 90
    if-eqz v2, :cond_4

    .line 91
    .line 92
    move-object v2, v1

    .line 93
    check-cast v2, Ljava/util/Collection;

    .line 94
    .line 95
    invoke-static {v2, p1}, Lzws;->aX(Ljava/util/Collection;Ljava/lang/Object;)Ljava/util/List;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    invoke-virtual {v0, v1, v2}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 100
    .line 101
    .line 102
    move-result v0

    .line 103
    if-nez v0, :cond_6

    .line 104
    .line 105
    :cond_3
    goto :goto_0

    .line 106
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 107
    .line 108
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    const-string p2, "Unexpected state: "

    .line 116
    .line 117
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    throw p0

    .line 125
    :cond_5
    const/4 v3, 0x3

    .line 126
    :cond_6
    :goto_1
    return v3
.end method

.method public final b(Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    :goto_0
    iget-object p1, p0, Ladnk;->b:Ladbg;

    .line 2
    .line 3
    iget-object v0, p1, Ladbg;->a:Ljava/lang/Object;

    .line 4
    .line 5
    sget-object v1, Ladnl;->c:Ladme;

    .line 6
    .line 7
    if-eq v0, v1, :cond_1

    .line 8
    .line 9
    sget-object v1, Ladnl;->d:Ladme;

    .line 10
    .line 11
    invoke-virtual {p1, v0, v1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eqz p1, :cond_2

    .line 16
    .line 17
    iget-object p1, p0, Ladnk;->f:Ljava/util/List;

    .line 18
    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    :goto_1
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v0

    .line 29
    if-eqz v0, :cond_0

    .line 30
    .line 31
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Ladnh;

    .line 36
    .line 37
    invoke-virtual {v0}, Ladnh;->c()V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_0
    sget-object p1, Ladnl;->e:Ladme;

    .line 42
    .line 43
    iput-object p1, p0, Ladnk;->e:Ljava/lang/Object;

    .line 44
    .line 45
    const/4 p1, 0x0

    .line 46
    iput-object p1, p0, Ladnk;->f:Ljava/util/List;

    .line 47
    .line 48
    :cond_1
    return-void

    .line 49
    :cond_2
    goto :goto_0
.end method

.method public final d(Lacvx;)Ljava/lang/Object;
    .locals 8

    .line 1
    instance-of v0, p1, Ladni;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p1

    .line 6
    check-cast v0, Ladni;

    .line 7
    .line 8
    iget v1, v0, Ladni;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ladni;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladni;

    .line 21
    .line 22
    invoke-direct {v0, p0, p1}, Ladni;-><init>(Ladnk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p1, v0, Ladni;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Ladni;->c:I

    .line 30
    .line 31
    const/4 v3, 0x2

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_3

    .line 34
    .line 35
    if-eq v2, v4, :cond_2

    .line 36
    .line 37
    if-ne v2, v3, :cond_1

    .line 38
    .line 39
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    return-object p1

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 44
    .line 45
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 46
    .line 47
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw p0

    .line 51
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    goto/16 :goto_5

    .line 55
    .line 56
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    iput v4, v0, Ladni;->c:I

    .line 60
    .line 61
    new-instance p1, Ladbs;

    .line 62
    .line 63
    invoke-static {v0}, Lzws;->D(Lacvx;)Lacvx;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    invoke-direct {p1, v2, v4}, Ladbs;-><init>(Lacvx;I)V

    .line 68
    .line 69
    .line 70
    invoke-virtual {p1}, Ladbs;->A()V

    .line 71
    .line 72
    .line 73
    iget-object v2, p0, Ladnk;->b:Ladbg;

    .line 74
    .line 75
    :goto_1
    iget-object v5, v2, Ladbg;->a:Ljava/lang/Object;

    .line 76
    .line 77
    sget-object v6, Ladnl;->b:Ladme;

    .line 78
    .line 79
    if-ne v5, v6, :cond_4

    .line 80
    .line 81
    invoke-virtual {v2, v5, p1}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 82
    .line 83
    .line 84
    move-result v5

    .line 85
    if-eqz v5, :cond_5

    .line 86
    .line 87
    invoke-virtual {p1, p0}, Ladbs;->B(Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    goto :goto_3

    .line 91
    :cond_4
    instance-of v7, v5, Ljava/util/List;

    .line 92
    .line 93
    if-eqz v7, :cond_6

    .line 94
    .line 95
    invoke-virtual {v2, v5, v6}, Ladbg;->d(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result v6

    .line 99
    if-eqz v6, :cond_5

    .line 100
    .line 101
    move-object v6, v5

    .line 102
    check-cast v6, Ljava/util/List;

    .line 103
    .line 104
    check-cast v5, Ljava/lang/Iterable;

    .line 105
    .line 106
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    :goto_2
    invoke-interface {v5}, Ljava/util/Iterator;->hasNext()Z

    .line 111
    .line 112
    .line 113
    move-result v6

    .line 114
    if-eqz v6, :cond_5

    .line 115
    .line 116
    invoke-interface {v5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object v6

    .line 120
    invoke-direct {p0, v6}, Ladnk;->k(Ljava/lang/Object;)Ladnh;

    .line 121
    .line 122
    .line 123
    move-result-object v6

    .line 124
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    const/4 v7, 0x0

    .line 128
    iput-object v7, v6, Ladnh;->e:Ljava/lang/Object;

    .line 129
    .line 130
    const/4 v7, -0x1

    .line 131
    iput v7, v6, Ladnh;->f:I

    .line 132
    .line 133
    invoke-virtual {p0, v6, v4}, Ladnk;->f(Ladnh;Z)V

    .line 134
    .line 135
    .line 136
    goto :goto_2

    .line 137
    :cond_5
    goto :goto_1

    .line 138
    :cond_6
    instance-of v2, v5, Ladnh;

    .line 139
    .line 140
    if-eqz v2, :cond_a

    .line 141
    .line 142
    sget-object v2, Lactx;->a:Lactx;

    .line 143
    .line 144
    check-cast v5, Ladnh;

    .line 145
    .line 146
    iget-object v4, p0, Ladnk;->e:Ljava/lang/Object;

    .line 147
    .line 148
    invoke-virtual {v5, p0, v4}, Ladnh;->d(Ladnk;Ljava/lang/Object;)Lacxx;

    .line 149
    .line 150
    .line 151
    move-result-object v4

    .line 152
    invoke-interface {p1, v2, v4}, Ladbr;->h(Ljava/lang/Object;Lacxx;)V

    .line 153
    .line 154
    .line 155
    :goto_3
    invoke-virtual {p1}, Ladbs;->n()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    if-ne p1, v1, :cond_7

    .line 160
    .line 161
    const-string v2, "frame"

    .line 162
    .line 163
    invoke-static {v0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 164
    .line 165
    .line 166
    goto :goto_4

    .line 167
    :cond_7
    sget-object p1, Lactx;->a:Lactx;

    .line 168
    .line 169
    :goto_4
    if-eq p1, v1, :cond_8

    .line 170
    .line 171
    :goto_5
    iput v3, v0, Ladni;->c:I

    .line 172
    .line 173
    invoke-direct {p0, v0}, Ladnk;->j(Lacvx;)Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    if-ne p1, v1, :cond_9

    .line 178
    .line 179
    :cond_8
    move-object p1, v1

    .line 180
    :cond_9
    return-object p1

    .line 181
    :cond_a
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 182
    .line 183
    invoke-static {v5}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 184
    .line 185
    .line 186
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 187
    .line 188
    .line 189
    move-result-object p1

    .line 190
    const-string v0, "unexpected state: "

    .line 191
    .line 192
    invoke-virtual {v0, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object p1

    .line 196
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    throw p0
.end method

.method public final e(Ladnh;Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    instance-of v0, p3, Ladnj;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Ladnj;

    .line 7
    .line 8
    iget v1, v0, Ladnj;->c:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Ladnj;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ladnj;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Ladnj;-><init>(Ladnk;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p0, v0, Ladnj;->a:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object p3, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v1, v0, Ladnj;->c:I

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    if-ne v1, v2, :cond_1

    .line 35
    .line 36
    :try_start_0
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 37
    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 43
    .line 44
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 45
    .line 46
    .line 47
    throw p0

    .line 48
    :cond_2
    invoke-static {p0}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    :try_start_1
    invoke-virtual {p1, p2}, Ladnh;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    iput v2, v0, Ladnj;->c:I

    .line 56
    .line 57
    invoke-virtual {p1, p0, v0}, Ladnh;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 61
    if-ne p0, p3, :cond_3

    .line 62
    .line 63
    move-object p0, p3

    .line 64
    :cond_3
    :goto_1
    return-object p0

    .line 65
    :catchall_0
    move-exception p0

    .line 66
    sget-boolean p1, Ladck;->b:Z

    .line 67
    .line 68
    if-eqz p1, :cond_5

    .line 69
    .line 70
    instance-of p1, v0, Lacwp;

    .line 71
    .line 72
    if-nez p1, :cond_4

    .line 73
    .line 74
    throw p0

    .line 75
    :cond_4
    invoke-static {p0, v0}, Ladmd;->a(Ljava/lang/Throwable;Lacwp;)Ljava/lang/Throwable;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    throw p0

    .line 80
    :cond_5
    throw p0
.end method

.method public final f(Ladnh;Z)V
    .locals 4

    .line 1
    sget-boolean v0, Ladck;->a:Z

    .line 2
    .line 3
    iget-object v0, p0, Ladnk;->b:Ladbg;

    .line 4
    .line 5
    iget-object v1, v0, Ladbg;->a:Ljava/lang/Object;

    .line 6
    .line 7
    instance-of v1, v1, Ladnh;

    .line 8
    .line 9
    if-nez v1, :cond_5

    .line 10
    .line 11
    if-nez p2, :cond_2

    .line 12
    .line 13
    iget-object v1, p1, Ladnh;->a:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v2, p0, Ladnk;->f:Ljava/util/List;

    .line 16
    .line 17
    invoke-static {v2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    instance-of v3, v2, Ljava/util/Collection;

    .line 21
    .line 22
    if-eqz v3, :cond_0

    .line 23
    .line 24
    invoke-interface {v2}, Ljava/util/Collection;->isEmpty()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-nez v3, :cond_2

    .line 29
    .line 30
    :cond_0
    invoke-interface {v2}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-eqz v3, :cond_2

    .line 39
    .line 40
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    check-cast v3, Ladnh;

    .line 45
    .line 46
    iget-object v3, v3, Ladnh;->a:Ljava/lang/Object;

    .line 47
    .line 48
    if-eq v3, v1, :cond_1

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    invoke-static {v1}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    const-string p1, "Cannot use select clauses on the same object: "

    .line 59
    .line 60
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object p0

    .line 64
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 65
    .line 66
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p1

    .line 70
    :cond_2
    iget-object v1, p1, Ladnh;->b:Lacxx;

    .line 71
    .line 72
    iget-object v2, p1, Ladnh;->a:Ljava/lang/Object;

    .line 73
    .line 74
    iget-object v3, p1, Ladnh;->c:Ljava/lang/Object;

    .line 75
    .line 76
    invoke-interface {v1, v2, p0, v3}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 77
    .line 78
    .line 79
    iget-object v1, p0, Ladnk;->e:Ljava/lang/Object;

    .line 80
    .line 81
    sget-object v2, Ladnl;->e:Ladme;

    .line 82
    .line 83
    if-ne v1, v2, :cond_4

    .line 84
    .line 85
    if-nez p2, :cond_3

    .line 86
    .line 87
    iget-object p2, p0, Ladnk;->f:Ljava/util/List;

    .line 88
    .line 89
    invoke-static {p2}, Lacyo;->c(Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    invoke-interface {p2, p1}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    :cond_3
    iget-object p2, p0, Ladnk;->c:Ljava/lang/Object;

    .line 96
    .line 97
    iput-object p2, p1, Ladnh;->e:Ljava/lang/Object;

    .line 98
    .line 99
    iget p2, p0, Ladnk;->d:I

    .line 100
    .line 101
    iput p2, p1, Ladnh;->f:I

    .line 102
    .line 103
    const/4 p1, 0x0

    .line 104
    iput-object p1, p0, Ladnk;->c:Ljava/lang/Object;

    .line 105
    .line 106
    const/4 p1, -0x1

    .line 107
    iput p1, p0, Ladnk;->d:I

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :cond_4
    invoke-virtual {v0, p1}, Ladbg;->c(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    :cond_5
    :goto_1
    return-void
.end method

.method public final g(Ljava/lang/Object;Ljava/lang/Object;)Z
    .locals 0

    .line 1
    invoke-virtual {p0, p1, p2}, Ladnk;->a(Ljava/lang/Object;Ljava/lang/Object;)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-nez p0, :cond_0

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

.method public final h(Ladng;Lacxw;)V
    .locals 8

    .line 1
    iget-object v2, p1, Ladng;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v3, p1, Ladng;->b:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v4, p1, Ladng;->c:Ljava/lang/Object;

    .line 6
    .line 7
    new-instance v0, Ladnh;

    .line 8
    .line 9
    const/4 v5, 0x0

    .line 10
    iget-object v7, p1, Ladng;->d:Ljava/lang/Object;

    .line 11
    .line 12
    move-object v1, p0

    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v7}, Ladnh;-><init>(Ladnk;Ljava/lang/Object;Lacxx;Lacxx;Ljava/lang/Object;Ljava/lang/Object;Lacxx;)V

    .line 15
    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    invoke-virtual {v1, v0, p0}, Ladnk;->f(Ladnh;Z)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final i(Lzzx;Lacxs;)V
    .locals 8

    .line 1
    iget-object v2, p1, Lzzx;->a:Ljava/lang/Object;

    .line 2
    .line 3
    iget-object v3, p1, Lzzx;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iget-object v4, p1, Lzzx;->b:Ljava/lang/Object;

    .line 6
    .line 7
    new-instance v0, Ladnh;

    .line 8
    .line 9
    sget-object v5, Ladnl;->f:Ladme;

    .line 10
    .line 11
    const/4 v7, 0x0

    .line 12
    move-object v1, p0

    .line 13
    move-object v6, p2

    .line 14
    invoke-direct/range {v0 .. v7}, Ladnh;-><init>(Ladnk;Ljava/lang/Object;Lacxx;Lacxx;Ljava/lang/Object;Ljava/lang/Object;Lacxx;)V

    .line 15
    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    invoke-virtual {v1, v0, p0}, Ladnk;->f(Ladnh;Z)V

    .line 19
    .line 20
    .line 21
    return-void
.end method
