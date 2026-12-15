.class public final Lywc;
.super Lzwz;
.source "PG"


# instance fields
.field public final a:Ljava/util/concurrent/Executor;

.field public final b:Ljava/util/Set;

.field public final c:Ljava/util/Deque;

.field public d:I

.field public e:Lywb;

.field public f:Z

.field public final g:Lywa;

.field public h:Z

.field public i:Lzwz;

.field public j:Lzwz;

.field private final k:Labza;

.field private final l:Lacce;

.field private final m:Lwyx;

.field private final n:Ljava/util/LinkedHashMap;

.field private final o:Ljava/util/Set;

.field private final p:Ljava/util/Queue;

.field private q:Labyz;

.field private final r:Ljava/util/Queue;

.field private s:I

.field private t:Lacca;


# direct methods
.method public constructor <init>(Labza;Lacce;Labyz;Lwyx;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-direct {p0, v0}, Lzwz;-><init>([B)V

    .line 3
    .line 4
    .line 5
    invoke-static {}, Lxku;->q()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iput-object v0, p0, Lywc;->b:Ljava/util/Set;

    .line 10
    .line 11
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 12
    .line 13
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lywc;->n:Ljava/util/LinkedHashMap;

    .line 17
    .line 18
    invoke-static {}, Lxku;->q()Ljava/util/Set;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    iput-object v0, p0, Lywc;->o:Ljava/util/Set;

    .line 23
    .line 24
    const/4 v0, 0x0

    .line 25
    iput-boolean v0, p0, Lywc;->f:Z

    .line 26
    .line 27
    iput-boolean v0, p0, Lywc;->h:Z

    .line 28
    .line 29
    iput-object p1, p0, Lywc;->k:Labza;

    .line 30
    .line 31
    iput-object p2, p0, Lywc;->l:Lacce;

    .line 32
    .line 33
    iput-object p3, p0, Lywc;->q:Labyz;

    .line 34
    .line 35
    iput-object p4, p0, Lywc;->m:Lwyx;

    .line 36
    .line 37
    new-instance p1, Ljava/util/ArrayDeque;

    .line 38
    .line 39
    invoke-direct {p1}, Ljava/util/ArrayDeque;-><init>()V

    .line 40
    .line 41
    .line 42
    iput-object p1, p0, Lywc;->c:Ljava/util/Deque;

    .line 43
    .line 44
    new-instance p1, Ljava/util/ArrayDeque;

    .line 45
    .line 46
    invoke-direct {p1}, Ljava/util/ArrayDeque;-><init>()V

    .line 47
    .line 48
    .line 49
    iput-object p1, p0, Lywc;->r:Ljava/util/Queue;

    .line 50
    .line 51
    new-instance p1, Ljava/util/ArrayDeque;

    .line 52
    .line 53
    invoke-direct {p1}, Ljava/util/ArrayDeque;-><init>()V

    .line 54
    .line 55
    .line 56
    iput-object p1, p0, Lywc;->p:Ljava/util/Queue;

    .line 57
    .line 58
    check-cast p4, Lxed;

    .line 59
    .line 60
    iget p1, p4, Lxed;->d:I

    .line 61
    .line 62
    new-instance p2, Lywb;

    .line 63
    .line 64
    const/4 p4, 0x1

    .line 65
    invoke-direct {p2, p1, p4, v0, v0}, Lywb;-><init>(IIII)V

    .line 66
    .line 67
    .line 68
    iput-object p2, p0, Lywc;->e:Lywb;

    .line 69
    .line 70
    invoke-static {}, Labzq;->b()Labzq;

    .line 71
    .line 72
    .line 73
    iget-object p1, p3, Labyz;->c:Ljava/util/concurrent/Executor;

    .line 74
    .line 75
    new-instance p2, Lywa;

    .line 76
    .line 77
    if-nez p1, :cond_0

    .line 78
    .line 79
    sget-object p1, Lyav;->a:Lyav;

    .line 80
    .line 81
    :cond_0
    invoke-direct {p2, p1}, Lywa;-><init>(Ljava/util/concurrent/Executor;)V

    .line 82
    .line 83
    .line 84
    iput-object p2, p0, Lywc;->g:Lywa;

    .line 85
    .line 86
    new-instance p1, Lycn;

    .line 87
    .line 88
    invoke-direct {p1, p2}, Lycn;-><init>(Ljava/util/concurrent/Executor;)V

    .line 89
    .line 90
    .line 91
    new-instance p2, Laeei;

    .line 92
    .line 93
    invoke-direct {p2, p0, p1, p4}, Laeei;-><init>(Lywc;Ljava/util/concurrent/Executor;I)V

    .line 94
    .line 95
    .line 96
    iput-object p2, p0, Lywc;->a:Ljava/util/concurrent/Executor;

    .line 97
    .line 98
    return-void
.end method

.method private final A()V
    .locals 6

    .line 1
    iget-object v0, p0, Lywc;->e:Lywb;

    .line 2
    .line 3
    iget v1, v0, Lywb;->e:I

    .line 4
    .line 5
    const/4 v2, 0x1

    .line 6
    const/4 v3, 0x4

    .line 7
    if-eq v1, v3, :cond_0

    .line 8
    .line 9
    const/4 v4, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    move v4, v2

    .line 12
    :goto_0
    xor-int/2addr v4, v2

    .line 13
    const-string v5, "UNDERLYING_CALL_STARTED state is terminal, cannot transition"

    .line 14
    .line 15
    invoke-static {v4, v5}, Lwcs;->bu(ZLjava/lang/Object;)V

    .line 16
    .line 17
    .line 18
    const/4 v4, 0x3

    .line 19
    if-ne v1, v4, :cond_1

    .line 20
    .line 21
    iget v1, v0, Lywb;->a:I

    .line 22
    .line 23
    iget v2, v0, Lywb;->b:I

    .line 24
    .line 25
    iget v0, v0, Lywb;->c:I

    .line 26
    .line 27
    new-instance v4, Lywb;

    .line 28
    .line 29
    invoke-direct {v4, v1, v3, v2, v0}, Lywb;-><init>(IIII)V

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_1
    if-ne v1, v2, :cond_2

    .line 34
    .line 35
    iget-boolean v1, v0, Lywb;->d:Z

    .line 36
    .line 37
    :cond_2
    iget v1, v0, Lywb;->b:I

    .line 38
    .line 39
    add-int/lit8 v3, v1, 0x1

    .line 40
    .line 41
    iget v5, v0, Lywb;->a:I

    .line 42
    .line 43
    iget v0, v0, Lywb;->c:I

    .line 44
    .line 45
    if-ge v3, v5, :cond_3

    .line 46
    .line 47
    new-instance v4, Lywb;

    .line 48
    .line 49
    invoke-direct {v4, v5, v2, v3, v0}, Lywb;-><init>(IIII)V

    .line 50
    .line 51
    .line 52
    goto :goto_1

    .line 53
    :cond_3
    new-instance v2, Lywb;

    .line 54
    .line 55
    invoke-direct {v2, v5, v4, v1, v0}, Lywb;-><init>(IIII)V

    .line 56
    .line 57
    .line 58
    move-object v4, v2

    .line 59
    :goto_1
    iput-object v4, p0, Lywc;->e:Lywb;

    .line 60
    .line 61
    iget v0, v4, Lywb;->e:I

    .line 62
    .line 63
    add-int/lit8 v0, v0, -0x1

    .line 64
    .line 65
    if-eqz v0, :cond_8

    .line 66
    .line 67
    const/4 v1, 0x2

    .line 68
    if-eq v0, v1, :cond_4

    .line 69
    .line 70
    invoke-virtual {p0}, Lywc;->l()V

    .line 71
    .line 72
    .line 73
    goto :goto_3

    .line 74
    :cond_4
    iget-object v0, p0, Lywc;->k:Labza;

    .line 75
    .line 76
    iget-object v1, p0, Lywc;->l:Lacce;

    .line 77
    .line 78
    iget-object v2, p0, Lywc;->q:Labyz;

    .line 79
    .line 80
    invoke-static {v0, v1, v2}, Lyxc;->k(Labza;Lacce;Labyz;)Lzwz;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    iput-object v0, p0, Lywc;->i:Lzwz;

    .line 85
    .line 86
    iget-object v1, p0, Lywc;->j:Lzwz;

    .line 87
    .line 88
    iget-object v2, p0, Lywc;->t:Lacca;

    .line 89
    .line 90
    invoke-virtual {v0, v1, v2}, Lzwz;->b(Lzwz;Lacca;)V

    .line 91
    .line 92
    .line 93
    iget v0, p0, Lywc;->d:I

    .line 94
    .line 95
    if-lez v0, :cond_5

    .line 96
    .line 97
    iget-object v1, p0, Lywc;->i:Lzwz;

    .line 98
    .line 99
    invoke-virtual {v1, v0}, Lzwz;->f(I)V

    .line 100
    .line 101
    .line 102
    :cond_5
    iget-object v0, p0, Lywc;->p:Ljava/util/Queue;

    .line 103
    .line 104
    invoke-interface {v0}, Ljava/util/Queue;->iterator()Ljava/util/Iterator;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 109
    .line 110
    .line 111
    move-result v1

    .line 112
    if-eqz v1, :cond_6

    .line 113
    .line 114
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 115
    .line 116
    .line 117
    move-result-object v1

    .line 118
    iget-object v2, p0, Lywc;->i:Lzwz;

    .line 119
    .line 120
    invoke-virtual {v2, v1}, Lzwz;->g(Ljava/lang/Object;)V

    .line 121
    .line 122
    .line 123
    goto :goto_2

    .line 124
    :cond_6
    iget-boolean v0, p0, Lywc;->f:Z

    .line 125
    .line 126
    if-eqz v0, :cond_7

    .line 127
    .line 128
    iget-object v0, p0, Lywc;->c:Ljava/util/Deque;

    .line 129
    .line 130
    invoke-interface {v0}, Ljava/util/Deque;->isEmpty()Z

    .line 131
    .line 132
    .line 133
    move-result v0

    .line 134
    if-eqz v0, :cond_7

    .line 135
    .line 136
    iget-object v0, p0, Lywc;->i:Lzwz;

    .line 137
    .line 138
    invoke-virtual {v0}, Lzwz;->e()V

    .line 139
    .line 140
    .line 141
    :cond_7
    invoke-direct {p0}, Lywc;->A()V

    .line 142
    .line 143
    .line 144
    goto :goto_3

    .line 145
    :cond_8
    iget-object v0, p0, Lywc;->t:Lacca;

    .line 146
    .line 147
    invoke-virtual {p0, v0}, Lywc;->m(Lacca;)V

    .line 148
    .line 149
    .line 150
    :goto_3
    return-void
.end method

.method private final B(Lywg;)Z
    .locals 4

    .line 1
    iget-object p1, p1, Lywg;->b:Labyz;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p1, :cond_2

    .line 5
    .line 6
    iget-object v1, p0, Lywc;->e:Lywb;

    .line 7
    .line 8
    iget v1, v1, Lywb;->e:I

    .line 9
    .line 10
    const/4 v2, 0x1

    .line 11
    if-eq v1, v2, :cond_1

    .line 12
    .line 13
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 14
    .line 15
    const-string v0, "Cannot return *WithCallOptions() from message processing methods"

    .line 16
    .line 17
    invoke-direct {p1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    iget-object v0, p0, Lywc;->j:Lzwz;

    .line 21
    .line 22
    invoke-static {p1}, Lacdg;->c(Ljava/lang/Throwable;)Lacdg;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    new-instance v3, Lacca;

    .line 27
    .line 28
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0, v1, v3}, Lzwz;->a(Lacdg;Lacca;)V

    .line 32
    .line 33
    .line 34
    iget-object v0, p0, Lywc;->e:Lywb;

    .line 35
    .line 36
    iget v0, v0, Lywb;->e:I

    .line 37
    .line 38
    const/4 v1, 0x4

    .line 39
    if-ne v0, v1, :cond_0

    .line 40
    .line 41
    iget-object p0, p0, Lywc;->i:Lzwz;

    .line 42
    .line 43
    const-string v0, "Interceptor returned invalid outcome"

    .line 44
    .line 45
    invoke-virtual {p0, v0, p1}, Lzwz;->d(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    move v0, v2

    .line 49
    goto :goto_0

    .line 50
    :cond_1
    iput-object p1, p0, Lywc;->q:Labyz;

    .line 51
    .line 52
    :cond_2
    :goto_0
    return v0
.end method

.method private final C(Labyz;Lacca;Ljava/lang/String;)Ladng;
    .locals 1

    .line 1
    new-instance v0, Ladng;

    .line 2
    .line 3
    invoke-static {p1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p2}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 7
    .line 8
    .line 9
    invoke-static {p3}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    iget-object p0, p0, Lywc;->l:Lacce;

    .line 13
    .line 14
    invoke-direct {v0, p0, p1, p2, p3}, Ladng;-><init>(Lacce;Labyz;Lacca;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    return-object v0
.end method

.method private final z(Lyvz;II)V
    .locals 4

    .line 1
    iget-object v0, p1, Lyvz;->a:Ljava/lang/Object;

    .line 2
    .line 3
    const-string v1, "Request message cannot be null"

    .line 4
    .line 5
    invoke-static {v0, v1}, Lwcs;->bB(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    :goto_0
    if-ge p2, p3, :cond_1

    .line 9
    .line 10
    iget-object v0, p0, Lywc;->m:Lwyx;

    .line 11
    .line 12
    invoke-virtual {v0, p2}, Lwyx;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    check-cast v0, Lwyx;

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    const/4 v2, 0x0

    .line 23
    :goto_1
    if-ge v2, v1, :cond_0

    .line 24
    .line 25
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v3

    .line 29
    check-cast v3, Lyvw;

    .line 30
    .line 31
    invoke-interface {v3}, Lyvw;->a()Lywg;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    invoke-direct {p0, v3}, Lywc;->B(Lywg;)Z

    .line 36
    .line 37
    .line 38
    move-result v3

    .line 39
    add-int/lit8 v2, v2, 0x1

    .line 40
    .line 41
    if-nez v3, :cond_4

    .line 42
    .line 43
    goto :goto_1

    .line 44
    :cond_0
    add-int/lit8 p2, p2, 0x1

    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    iput p3, p1, Lyvz;->c:I

    .line 48
    .line 49
    iget-object p1, p1, Lyvz;->b:Ljava/util/LinkedHashMap;

    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/util/LinkedHashMap;->isEmpty()Z

    .line 52
    .line 53
    .line 54
    move-result p1

    .line 55
    if-eqz p1, :cond_4

    .line 56
    .line 57
    :goto_2
    iget-object p1, p0, Lywc;->c:Ljava/util/Deque;

    .line 58
    .line 59
    invoke-interface {p1}, Ljava/util/Deque;->isEmpty()Z

    .line 60
    .line 61
    .line 62
    move-result p2

    .line 63
    if-nez p2, :cond_3

    .line 64
    .line 65
    invoke-interface {p1}, Ljava/util/Deque;->peek()Ljava/lang/Object;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    check-cast p2, Lyvz;

    .line 70
    .line 71
    iget-object p3, p2, Lyvz;->b:Ljava/util/LinkedHashMap;

    .line 72
    .line 73
    invoke-virtual {p3}, Ljava/util/LinkedHashMap;->isEmpty()Z

    .line 74
    .line 75
    .line 76
    move-result p3

    .line 77
    if-eqz p3, :cond_3

    .line 78
    .line 79
    iget p3, p2, Lyvz;->c:I

    .line 80
    .line 81
    iget-object p2, p2, Lyvz;->d:Lywc;

    .line 82
    .line 83
    iget-object p2, p2, Lywc;->e:Lywb;

    .line 84
    .line 85
    iget p2, p2, Lywb;->a:I

    .line 86
    .line 87
    if-ne p3, p2, :cond_3

    .line 88
    .line 89
    invoke-interface {p1}, Ljava/util/Deque;->poll()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    check-cast p1, Lyvz;

    .line 94
    .line 95
    iget-object p1, p1, Lyvz;->a:Ljava/lang/Object;

    .line 96
    .line 97
    iget-object p2, p0, Lywc;->e:Lywb;

    .line 98
    .line 99
    iget p2, p2, Lywb;->e:I

    .line 100
    .line 101
    const/4 p3, 0x4

    .line 102
    if-ne p2, p3, :cond_2

    .line 103
    .line 104
    iget-object p2, p0, Lywc;->i:Lzwz;

    .line 105
    .line 106
    invoke-virtual {p2, p1}, Lzwz;->g(Ljava/lang/Object;)V

    .line 107
    .line 108
    .line 109
    goto :goto_3

    .line 110
    :cond_2
    iget-object p2, p0, Lywc;->p:Ljava/util/Queue;

    .line 111
    .line 112
    invoke-interface {p2, p1}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    :goto_3
    goto :goto_2

    .line 116
    :cond_3
    invoke-virtual {p0}, Lywc;->k()V

    .line 117
    .line 118
    .line 119
    :cond_4
    return-void
.end method


# virtual methods
.method public final b(Lzwz;Lacca;)V
    .locals 5

    .line 1
    new-instance v0, Lyvy;

    .line 2
    .line 3
    new-instance v1, Lywh;

    .line 4
    .line 5
    new-instance v2, Lywe;

    .line 6
    .line 7
    iget-object v3, p0, Lywc;->q:Labyz;

    .line 8
    .line 9
    invoke-static {v3}, Lyxc;->b(Labyz;)V

    .line 10
    .line 11
    .line 12
    iget-object v3, p0, Lywc;->m:Lwyx;

    .line 13
    .line 14
    iget-object v4, p0, Lywc;->o:Ljava/util/Set;

    .line 15
    .line 16
    invoke-direct {v2, p1, v3, v4}, Lywe;-><init>(Lzwz;Lwyx;Ljava/util/Set;)V

    .line 17
    .line 18
    .line 19
    invoke-direct {v1, v2}, Lywh;-><init>(Lzwz;)V

    .line 20
    .line 21
    .line 22
    invoke-direct {v0, p0, v1}, Lyvy;-><init>(Lywc;Lzwz;)V

    .line 23
    .line 24
    .line 25
    iput-object v0, p0, Lywc;->j:Lzwz;

    .line 26
    .line 27
    iput-object p2, p0, Lywc;->t:Lacca;

    .line 28
    .line 29
    new-instance p1, Lysi;

    .line 30
    .line 31
    const/16 v0, 0x9

    .line 32
    .line 33
    invoke-direct {p1, p0, p2, v0}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 34
    .line 35
    .line 36
    invoke-static {p1}, Lwnx;->c(Ljava/lang/Runnable;)Ljava/lang/Runnable;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    iget-object p0, p0, Lywc;->a:Ljava/util/concurrent/Executor;

    .line 41
    .line 42
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final d(Ljava/lang/String;Ljava/lang/Throwable;)V
    .locals 2

    .line 1
    new-instance v0, Lwhj;

    .line 2
    .line 3
    const/4 v1, 0x7

    .line 4
    invoke-direct {v0, p0, p1, p2, v1}, Lwhj;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {v0}, Lwnx;->c(Ljava/lang/Runnable;)Ljava/lang/Runnable;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    iget-object p0, p0, Lywc;->a:Ljava/util/concurrent/Executor;

    .line 12
    .line 13
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final e()V
    .locals 2

    .line 1
    new-instance v0, Lweo;

    .line 2
    .line 3
    const/16 v1, 0x10

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lweo;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lwnx;->c(Ljava/lang/Runnable;)Ljava/lang/Runnable;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iget-object p0, p0, Lywc;->a:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-interface {p0, v0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final f(I)V
    .locals 5

    .line 1
    iget-object v0, p0, Lywc;->r:Ljava/util/Queue;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    iget v1, p0, Lywc;->s:I

    .line 5
    .line 6
    add-int/2addr v1, p1

    .line 7
    iput v1, p0, Lywc;->s:I

    .line 8
    .line 9
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 10
    new-instance v0, Ljava/util/ArrayDeque;

    .line 11
    .line 12
    invoke-direct {v0}, Ljava/util/ArrayDeque;-><init>()V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lywc;->r:Ljava/util/Queue;

    .line 16
    .line 17
    monitor-enter v1

    .line 18
    :try_start_1
    invoke-interface {v1}, Ljava/util/Queue;->isEmpty()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-eqz v2, :cond_0

    .line 23
    .line 24
    monitor-exit v1

    .line 25
    goto :goto_2

    .line 26
    :cond_0
    iget v2, p0, Lywc;->s:I

    .line 27
    .line 28
    const/4 v3, 0x0

    .line 29
    :goto_0
    if-ge v3, v2, :cond_2

    .line 30
    .line 31
    invoke-interface {v1}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    if-eqz v4, :cond_1

    .line 36
    .line 37
    invoke-interface {v0, v4}, Ljava/util/Queue;->add(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    iget v4, p0, Lywc;->s:I

    .line 41
    .line 42
    add-int/lit8 v4, v4, -0x1

    .line 43
    .line 44
    iput v4, p0, Lywc;->s:I

    .line 45
    .line 46
    :cond_1
    add-int/lit8 v3, v3, 0x1

    .line 47
    .line 48
    goto :goto_0

    .line 49
    :cond_2
    invoke-interface {v1}, Ljava/util/Queue;->isEmpty()Z

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 54
    invoke-interface {v0}, Ljava/util/Queue;->iterator()Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    if-eqz v1, :cond_3

    .line 63
    .line 64
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object v1

    .line 68
    iget-object v3, p0, Lywc;->j:Lzwz;

    .line 69
    .line 70
    invoke-virtual {v3, v1}, Lzwz;->i(Ljava/lang/Object;)V

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_3
    if-eqz v2, :cond_4

    .line 75
    .line 76
    iget-object v0, p0, Lywc;->j:Lzwz;

    .line 77
    .line 78
    sget-object v1, Lacdg;->b:Lacdg;

    .line 79
    .line 80
    const/4 v2, 0x0

    .line 81
    invoke-virtual {v0, v1, v2}, Lzwz;->a(Lacdg;Lacca;)V

    .line 82
    .line 83
    .line 84
    :cond_4
    :goto_2
    iget-object v0, p0, Lywc;->a:Ljava/util/concurrent/Executor;

    .line 85
    .line 86
    new-instance v1, Lncs;

    .line 87
    .line 88
    const/16 v2, 0x13

    .line 89
    .line 90
    invoke-direct {v1, p0, p1, v2}, Lncs;-><init>(Ljava/lang/Object;II)V

    .line 91
    .line 92
    .line 93
    invoke-static {v1}, Lwnx;->c(Ljava/lang/Runnable;)Ljava/lang/Runnable;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    invoke-interface {v0, p0}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 98
    .line 99
    .line 100
    return-void

    .line 101
    :goto_3
    :try_start_2
    monitor-exit v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 102
    throw p0

    .line 103
    :catchall_0
    move-exception p0

    .line 104
    goto :goto_3

    .line 105
    :goto_4
    :try_start_3
    monitor-exit v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 106
    throw p0

    .line 107
    :catchall_1
    move-exception p0

    .line 108
    goto :goto_4
.end method

.method public final g(Ljava/lang/Object;)V
    .locals 2

    .line 1
    new-instance v0, Lysi;

    .line 2
    .line 3
    const/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {v0, p0, p1, v1}, Lysi;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lwnx;->c(Ljava/lang/Runnable;)Ljava/lang/Runnable;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    iget-object p0, p0, Lywc;->a:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final k()V
    .locals 3

    .line 1
    iget-boolean v0, p0, Lywc;->f:Z

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-object v0, p0, Lywc;->c:Ljava/util/Deque;

    .line 6
    .line 7
    invoke-interface {v0}, Ljava/util/Deque;->peekLast()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lyvz;

    .line 12
    .line 13
    iget-object v1, p0, Lywc;->e:Lywb;

    .line 14
    .line 15
    iget v1, v1, Lywb;->e:I

    .line 16
    .line 17
    add-int/lit8 v1, v1, -0x1

    .line 18
    .line 19
    const/4 v2, 0x1

    .line 20
    if-eq v1, v2, :cond_0

    .line 21
    .line 22
    const/4 v2, 0x3

    .line 23
    if-ne v1, v2, :cond_2

    .line 24
    .line 25
    if-nez v0, :cond_2

    .line 26
    .line 27
    iget-object p0, p0, Lywc;->i:Lzwz;

    .line 28
    .line 29
    invoke-virtual {p0}, Lzwz;->e()V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    if-eqz v0, :cond_1

    .line 34
    .line 35
    iget-object v1, v0, Lyvz;->b:Ljava/util/LinkedHashMap;

    .line 36
    .line 37
    invoke-virtual {v1}, Ljava/util/LinkedHashMap;->isEmpty()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    if-eqz v1, :cond_2

    .line 42
    .line 43
    iget v1, v0, Lyvz;->c:I

    .line 44
    .line 45
    iget-object v0, v0, Lyvz;->d:Lywc;

    .line 46
    .line 47
    iget-object v0, v0, Lywc;->e:Lywb;

    .line 48
    .line 49
    iget v0, v0, Lywb;->c:I

    .line 50
    .line 51
    add-int/2addr v0, v2

    .line 52
    if-ne v1, v0, :cond_2

    .line 53
    .line 54
    :cond_1
    invoke-direct {p0}, Lywc;->A()V

    .line 55
    .line 56
    .line 57
    :cond_2
    :goto_0
    return-void
.end method

.method public final l()V
    .locals 4

    .line 1
    iget-object v0, p0, Lywc;->e:Lywb;

    .line 2
    .line 3
    iget v0, v0, Lywb;->e:I

    .line 4
    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    const/4 v1, 0x3

    .line 11
    if-ne v0, v1, :cond_2

    .line 12
    .line 13
    iget-object v0, p0, Lywc;->c:Ljava/util/Deque;

    .line 14
    .line 15
    invoke-interface {v0}, Ljava/util/Deque;->iterator()Ljava/util/Iterator;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_2

    .line 24
    .line 25
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Lyvz;

    .line 30
    .line 31
    iget v2, v1, Lyvz;->c:I

    .line 32
    .line 33
    iget-object v3, p0, Lywc;->e:Lywb;

    .line 34
    .line 35
    iget v3, v3, Lywb;->a:I

    .line 36
    .line 37
    invoke-direct {p0, v1, v2, v3}, Lywc;->z(Lyvz;II)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_0
    iget-object v0, p0, Lywc;->c:Ljava/util/Deque;

    .line 42
    .line 43
    invoke-interface {v0}, Ljava/util/Deque;->iterator()Ljava/util/Iterator;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    :goto_1
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_2

    .line 52
    .line 53
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    check-cast v1, Lyvz;

    .line 58
    .line 59
    iget v2, v1, Lyvz;->c:I

    .line 60
    .line 61
    iget-object v3, p0, Lywc;->e:Lywb;

    .line 62
    .line 63
    iget v3, v3, Lywb;->c:I

    .line 64
    .line 65
    if-gt v2, v3, :cond_1

    .line 66
    .line 67
    add-int/lit8 v3, v3, 0x1

    .line 68
    .line 69
    invoke-direct {p0, v1, v2, v3}, Lywc;->z(Lyvz;II)V

    .line 70
    .line 71
    .line 72
    :cond_1
    goto :goto_1

    .line 73
    :cond_2
    return-void
.end method

.method public final m(Lacca;)V
    .locals 7

    .line 1
    iget-object v0, p0, Lywc;->q:Labyz;

    .line 2
    .line 3
    iget-object v1, p0, Lywc;->k:Labza;

    .line 4
    .line 5
    invoke-virtual {v1}, Labza;->a()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-direct {p0, v0, p1, v1}, Lywc;->C(Labyz;Lacca;Ljava/lang/String;)Ladng;

    .line 10
    .line 11
    .line 12
    move-result-object p1

    .line 13
    iget-object v0, p0, Lywc;->e:Lywb;

    .line 14
    .line 15
    iget v0, v0, Lywb;->b:I

    .line 16
    .line 17
    iget-object v1, p0, Lywc;->m:Lwyx;

    .line 18
    .line 19
    invoke-virtual {v1, v0}, Lwyx;->get(I)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lwyx;

    .line 24
    .line 25
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    const/4 v2, 0x0

    .line 30
    :goto_0
    if-ge v2, v1, :cond_1

    .line 31
    .line 32
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Lyvw;

    .line 37
    .line 38
    iget-object v4, p0, Lywc;->q:Labyz;

    .line 39
    .line 40
    iget-object v5, p1, Ladng;->d:Ljava/lang/Object;

    .line 41
    .line 42
    if-ne v4, v5, :cond_0

    .line 43
    .line 44
    move-object v4, p1

    .line 45
    goto :goto_1

    .line 46
    :cond_0
    iget-object v5, p1, Ladng;->b:Ljava/lang/Object;

    .line 47
    .line 48
    iget-object v6, p1, Ladng;->a:Ljava/lang/Object;

    .line 49
    .line 50
    check-cast v6, Ljava/lang/String;

    .line 51
    .line 52
    check-cast v5, Lacca;

    .line 53
    .line 54
    invoke-direct {p0, v4, v5, v6}, Lywc;->C(Labyz;Lacca;Ljava/lang/String;)Ladng;

    .line 55
    .line 56
    .line 57
    move-result-object v4

    .line 58
    :goto_1
    invoke-interface {v3, v4}, Lyvw;->e(Ladng;)Lywg;

    .line 59
    .line 60
    .line 61
    move-result-object v4

    .line 62
    invoke-direct {p0, v4}, Lywc;->B(Lywg;)Z

    .line 63
    .line 64
    .line 65
    move-result v4

    .line 66
    if-nez v4, :cond_2

    .line 67
    .line 68
    iget-object v4, p0, Lywc;->o:Ljava/util/Set;

    .line 69
    .line 70
    invoke-interface {v4, v3}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    add-int/lit8 v2, v2, 0x1

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_1
    iget-object p1, p0, Lywc;->n:Ljava/util/LinkedHashMap;

    .line 77
    .line 78
    invoke-virtual {p1}, Ljava/util/LinkedHashMap;->isEmpty()Z

    .line 79
    .line 80
    .line 81
    move-result p1

    .line 82
    if-eqz p1, :cond_2

    .line 83
    .line 84
    invoke-direct {p0}, Lywc;->A()V

    .line 85
    .line 86
    .line 87
    :cond_2
    return-void
.end method
