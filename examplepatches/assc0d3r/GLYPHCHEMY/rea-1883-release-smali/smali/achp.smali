.class public final Lachp;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public volatile a:Ljava/lang/Object;

.field private b:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 1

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
    iput-object v0, p0, Lachp;->b:Ljava/lang/Object;

    .line 10
    .line 11
    sget-object v0, Labzl;->d:Labzl;

    .line 12
    .line 13
    iput-object v0, p0, Lachp;->a:Ljava/lang/Object;

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lvev;)V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lachp;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method final a(Labzl;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lachp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eq v0, p1, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lachp;->a:Ljava/lang/Object;

    .line 6
    .line 7
    sget-object v1, Labzl;->e:Labzl;

    .line 8
    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    iput-object p1, p0, Lachp;->a:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object p1, p0, Lachp;->b:Ljava/lang/Object;

    .line 14
    .line 15
    check-cast p1, Ljava/util/ArrayList;

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    if-nez p1, :cond_0

    .line 22
    .line 23
    iget-object p1, p0, Lachp;->b:Ljava/lang/Object;

    .line 24
    .line 25
    new-instance v0, Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lachp;->b:Ljava/lang/Object;

    .line 31
    .line 32
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 33
    .line 34
    .line 35
    move-result p0

    .line 36
    if-lez p0, :cond_0

    .line 37
    .line 38
    const/4 p0, 0x0

    .line 39
    invoke-interface {p1, p0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    check-cast p0, Lacfk;

    .line 44
    .line 45
    const/4 p0, 0x0

    .line 46
    throw p0

    .line 47
    :cond_0
    return-void
.end method

.method public final b(Lvcz;)Lvfa;
    .locals 9

    .line 1
    iget-object v0, p0, Lachp;->a:Ljava/lang/Object;

    .line 2
    .line 3
    sget-object v1, Lvfa;->a:Lvev;

    .line 4
    .line 5
    if-eq v0, v1, :cond_4

    .line 6
    .line 7
    iget-object v2, p1, Lvcz;->c:Landroid/content/Context;

    .line 8
    .line 9
    sget-object v3, Lvfa;->g:Lybg;

    .line 10
    .line 11
    iget-object v4, v3, Lybg;->a:Ljava/lang/Object;

    .line 12
    .line 13
    const/4 v5, 0x1

    .line 14
    new-array v5, v5, [Z

    .line 15
    .line 16
    check-cast v0, Lvev;

    .line 17
    .line 18
    invoke-virtual {v0, v2}, Lvev;->a(Landroid/content/Context;)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v6

    .line 22
    new-instance v7, Lvez;

    .line 23
    .line 24
    invoke-direct {v7, p1, v0, v5}, Lvez;-><init>(Lvcz;Lvev;[Z)V

    .line 25
    .line 26
    .line 27
    invoke-static {v4, v6, v7}, Lj$/util/concurrent/ConcurrentMap$-EL;->computeIfAbsent(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    check-cast v4, Lzww;

    .line 32
    .line 33
    const/4 v6, 0x0

    .line 34
    aget-boolean v5, v5, v6

    .line 35
    .line 36
    if-eqz v5, :cond_3

    .line 37
    .line 38
    iget-object p1, p1, Lvcz;->f:Lvfx;

    .line 39
    .line 40
    iget-boolean v5, v0, Lvev;->a:Z

    .line 41
    .line 42
    sget-object v6, Lyqc;->d:Lyqc;

    .line 43
    .line 44
    invoke-static {}, Lvcw;->d()Z

    .line 45
    .line 46
    .line 47
    move-result v7

    .line 48
    if-nez v7, :cond_1

    .line 49
    .line 50
    if-eqz v5, :cond_0

    .line 51
    .line 52
    invoke-virtual {p1}, Lvfx;->b()Lvdy;

    .line 53
    .line 54
    .line 55
    move-result-object p1

    .line 56
    iget-boolean v5, p1, Lvdy;->e:Z

    .line 57
    .line 58
    if-eqz v5, :cond_2

    .line 59
    .line 60
    new-instance v5, Laaxn;

    .line 61
    .line 62
    iget-object v7, p1, Lvdy;->i:Laaxl;

    .line 63
    .line 64
    sget-object v8, Lvdy;->a:Laaxm;

    .line 65
    .line 66
    invoke-direct {v5, v7, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 67
    .line 68
    .line 69
    invoke-interface {v5, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result v5

    .line 73
    if-eqz v5, :cond_2

    .line 74
    .line 75
    iget-boolean p1, p1, Lvdy;->n:Z

    .line 76
    .line 77
    if-nez p1, :cond_1

    .line 78
    .line 79
    goto :goto_0

    .line 80
    :cond_0
    invoke-virtual {p1}, Lvfx;->a()Lvdx;

    .line 81
    .line 82
    .line 83
    move-result-object p1

    .line 84
    iget-boolean v5, p1, Lvdx;->e:Z

    .line 85
    .line 86
    if-eqz v5, :cond_2

    .line 87
    .line 88
    new-instance v5, Laaxn;

    .line 89
    .line 90
    iget-object v7, p1, Lvdx;->j:Laaxl;

    .line 91
    .line 92
    sget-object v8, Lvdx;->a:Laaxm;

    .line 93
    .line 94
    invoke-direct {v5, v7, v8}, Laaxn;-><init>(Laaxl;Laaxm;)V

    .line 95
    .line 96
    .line 97
    invoke-interface {v5, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v5

    .line 101
    if-eqz v5, :cond_2

    .line 102
    .line 103
    iget-boolean p1, p1, Lvdx;->o:Z

    .line 104
    .line 105
    if-eqz p1, :cond_2

    .line 106
    .line 107
    :cond_1
    new-instance p1, Ladxy;

    .line 108
    .line 109
    invoke-direct {p1, v3}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 110
    .line 111
    .line 112
    const/4 v3, 0x0

    .line 113
    invoke-static {v2, v3, p1}, Lvfo;->a(Landroid/content/Context;Lvfn;Ladxy;)V

    .line 114
    .line 115
    .line 116
    goto :goto_1

    .line 117
    :cond_2
    :goto_0
    new-instance p1, Lvex;

    .line 118
    .line 119
    invoke-direct {p1, v3}, Lvex;-><init>(Lybg;)V

    .line 120
    .line 121
    .line 122
    new-instance v5, Ladxy;

    .line 123
    .line 124
    invoke-direct {v5, v3}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    invoke-static {v2, p1, v5}, Lvfo;->a(Landroid/content/Context;Lvfn;Ladxy;)V

    .line 128
    .line 129
    .line 130
    :goto_1
    iget-boolean p1, v0, Lvev;->b:Z

    .line 131
    .line 132
    :cond_3
    iget-object p1, v4, Lzww;->a:Ljava/lang/Object;

    .line 133
    .line 134
    iput-object p1, p0, Lachp;->b:Ljava/lang/Object;

    .line 135
    .line 136
    iput-object v1, p0, Lachp;->a:Ljava/lang/Object;

    .line 137
    .line 138
    :cond_4
    iget-object p0, p0, Lachp;->b:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p0, Lvfa;

    .line 141
    .line 142
    return-object p0
.end method
