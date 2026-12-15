.class final Lxcf;
.super Lxbt;
.source "PG"


# static fields
.field private static final serialVersionUID:J = 0x3L


# direct methods
.method private readObject(Ljava/io/ObjectInputStream;)V
    .locals 8

    .line 1
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->defaultReadObject()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readInt()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    new-instance v1, Lxbr;

    .line 9
    .line 10
    invoke-direct {v1}, Lxbr;-><init>()V

    .line 11
    .line 12
    .line 13
    const/16 v2, 0x100

    .line 14
    .line 15
    invoke-static {v0, v2}, Ljava/lang/Math;->min(II)I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iget v2, v1, Lxbr;->b:I

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    const/4 v4, 0x1

    .line 23
    const/4 v5, -0x1

    .line 24
    if-ne v2, v5, :cond_0

    .line 25
    .line 26
    move v6, v4

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    move v6, v3

    .line 29
    :goto_0
    const-string v7, "initial capacity was already set to %s"

    .line 30
    .line 31
    invoke-static {v6, v7, v2}, Lwcs;->bv(ZLjava/lang/String;I)V

    .line 32
    .line 33
    .line 34
    not-int v2, v0

    .line 35
    ushr-int/lit8 v2, v2, 0x1f

    .line 36
    .line 37
    invoke-static {v2}, Lwcs;->bh(Z)V

    .line 38
    .line 39
    .line 40
    iput v0, v1, Lxbr;->b:I

    .line 41
    .line 42
    iget-object v0, p0, Lxbt;->a:Lxcg;

    .line 43
    .line 44
    invoke-virtual {v1, v0}, Lxbr;->f(Lxcg;)V

    .line 45
    .line 46
    .line 47
    iget-object v0, v1, Lxbr;->e:Lxcg;

    .line 48
    .line 49
    if-nez v0, :cond_1

    .line 50
    .line 51
    move v2, v4

    .line 52
    goto :goto_1

    .line 53
    :cond_1
    move v2, v3

    .line 54
    :goto_1
    const-string v6, "Value strength was already set to %s"

    .line 55
    .line 56
    invoke-static {v2, v6, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    iget-object v0, p0, Lxbt;->b:Lxcg;

    .line 60
    .line 61
    iput-object v0, v1, Lxbr;->e:Lxcg;

    .line 62
    .line 63
    sget-object v2, Lxcg;->a:Lxcg;

    .line 64
    .line 65
    if-eq v0, v2, :cond_2

    .line 66
    .line 67
    iput-boolean v4, v1, Lxbr;->a:Z

    .line 68
    .line 69
    :cond_2
    iget-object v0, p0, Lxbt;->c:Lwqq;

    .line 70
    .line 71
    iget-object v2, v1, Lxbr;->f:Lwqq;

    .line 72
    .line 73
    if-nez v2, :cond_3

    .line 74
    .line 75
    move v6, v4

    .line 76
    goto :goto_2

    .line 77
    :cond_3
    move v6, v3

    .line 78
    :goto_2
    const-string v7, "key equivalence was already set to %s"

    .line 79
    .line 80
    invoke-static {v6, v7, v2}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    iput-object v0, v1, Lxbr;->f:Lwqq;

    .line 84
    .line 85
    iput-boolean v4, v1, Lxbr;->a:Z

    .line 86
    .line 87
    iget v0, p0, Lxbt;->d:I

    .line 88
    .line 89
    const/16 v2, 0x400

    .line 90
    .line 91
    invoke-static {v0, v2}, Ljava/lang/Math;->min(II)I

    .line 92
    .line 93
    .line 94
    move-result v0

    .line 95
    iget v2, v1, Lxbr;->c:I

    .line 96
    .line 97
    if-ne v2, v5, :cond_4

    .line 98
    .line 99
    move v5, v4

    .line 100
    goto :goto_3

    .line 101
    :cond_4
    move v5, v3

    .line 102
    :goto_3
    const-string v6, "concurrency level was already set to %s"

    .line 103
    .line 104
    invoke-static {v5, v6, v2}, Lwcs;->bv(ZLjava/lang/String;I)V

    .line 105
    .line 106
    .line 107
    if-lez v0, :cond_5

    .line 108
    .line 109
    move v3, v4

    .line 110
    :cond_5
    invoke-static {v3}, Lwcs;->bh(Z)V

    .line 111
    .line 112
    .line 113
    iput v0, v1, Lxbr;->c:I

    .line 114
    .line 115
    invoke-virtual {v1}, Lxbr;->e()Ljava/util/concurrent/ConcurrentMap;

    .line 116
    .line 117
    .line 118
    move-result-object v0

    .line 119
    iput-object v0, p0, Lxcf;->e:Ljava/util/concurrent/ConcurrentMap;

    .line 120
    .line 121
    :goto_4
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    if-nez v0, :cond_6

    .line 126
    .line 127
    return-void

    .line 128
    :cond_6
    invoke-virtual {p1}, Ljava/io/ObjectInputStream;->readObject()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    iget-object v2, p0, Lxbt;->e:Ljava/util/concurrent/ConcurrentMap;

    .line 133
    .line 134
    invoke-interface {v2, v0, v1}, Ljava/util/concurrent/ConcurrentMap;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    goto :goto_4
.end method

.method private readResolve()Ljava/lang/Object;
    .locals 0

    .line 1
    iget-object p0, p0, Lxcf;->e:Ljava/util/concurrent/ConcurrentMap;

    .line 2
    .line 3
    return-object p0
.end method

.method private writeObject(Ljava/io/ObjectOutputStream;)V
    .locals 2

    .line 1
    invoke-virtual {p1}, Ljava/io/ObjectOutputStream;->defaultWriteObject()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Lxbt;->e:Ljava/util/concurrent/ConcurrentMap;

    .line 5
    .line 6
    invoke-interface {v0}, Ljava/util/concurrent/ConcurrentMap;->size()I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    invoke-virtual {p1, v0}, Ljava/io/ObjectOutputStream;->writeInt(I)V

    .line 11
    .line 12
    .line 13
    iget-object p0, p0, Lxbt;->e:Ljava/util/concurrent/ConcurrentMap;

    .line 14
    .line 15
    invoke-interface {p0}, Ljava/util/concurrent/ConcurrentMap;->entrySet()Ljava/util/Set;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v0

    .line 27
    if-eqz v0, :cond_0

    .line 28
    .line 29
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Ljava/util/Map$Entry;

    .line 34
    .line 35
    invoke-interface {v0}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-virtual {p1, v1}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    invoke-interface {v0}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    invoke-virtual {p1, v0}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    const/4 p0, 0x0

    .line 51
    invoke-virtual {p1, p0}, Ljava/io/ObjectOutputStream;->writeObject(Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    return-void
.end method
