.class public final synthetic Lqbx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;

.field public final synthetic f:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;Lwyz;Ljava/util/Map;ILwyz;Lwze;I)V
    .locals 0

    .line 1
    iput p7, p0, Lqbx;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lqbx;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lqbx;->f:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Lqbx;->e:Ljava/lang/Object;

    .line 11
    .line 12
    iput p4, p0, Lqbx;->a:I

    .line 13
    .line 14
    iput-object p5, p0, Lqbx;->b:Ljava/lang/Object;

    .line 15
    .line 16
    iput-object p6, p0, Lqbx;->d:Ljava/lang/Object;

    .line 17
    .line 18
    return-void
.end method

.method public synthetic constructor <init>(Lqbz;Lqbp;Ljava/lang/String;Ljava/lang/String;ILqby;I)V
    .locals 0

    .line 19
    iput p7, p0, Lqbx;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lqbx;->b:Ljava/lang/Object;

    iput-object p2, p0, Lqbx;->c:Ljava/lang/Object;

    iput-object p3, p0, Lqbx;->d:Ljava/lang/Object;

    iput-object p4, p0, Lqbx;->e:Ljava/lang/Object;

    iput p5, p0, Lqbx;->a:I

    iput-object p6, p0, Lqbx;->f:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Lycb;
    .locals 10

    .line 1
    iget v0, p0, Lqbx;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ljava/util/concurrent/CancellationException;

    .line 6
    .line 7
    iget-object p1, p0, Lqbx;->d:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v0, p0, Lqbx;->b:Ljava/lang/Object;

    .line 10
    .line 11
    iget v4, p0, Lqbx;->a:I

    .line 12
    .line 13
    iget-object v3, p0, Lqbx;->e:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object v1, p0, Lqbx;->f:Ljava/lang/Object;

    .line 16
    .line 17
    iget-object p0, p0, Lqbx;->c:Ljava/lang/Object;

    .line 18
    .line 19
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;

    .line 20
    .line 21
    move-object v2, v1

    .line 22
    check-cast v2, Lwyz;

    .line 23
    .line 24
    move-object v5, v0

    .line 25
    check-cast v5, Lwyz;

    .line 26
    .line 27
    move-object v6, p1

    .line 28
    check-cast v6, Lwze;

    .line 29
    .line 30
    const/4 v7, 0x0

    .line 31
    move-object v1, p0

    .line 32
    invoke-virtual/range {v1 .. v7}, Lcom/google/android/apps/inputmethod/libs/expression/contentcache/ContentDownloadWorker;->l(Lwyz;Ljava/util/Map;ILwyz;Lwze;Z)Lycb;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move-object v2, p1

    .line 38
    check-cast v2, Ltwu;

    .line 39
    .line 40
    sget-object p1, Lqbz;->b:Ltwu;

    .line 41
    .line 42
    if-ne v2, p1, :cond_2

    .line 43
    .line 44
    sget-object p0, Lqbz;->c:Ltwi;

    .line 45
    .line 46
    if-nez p0, :cond_1

    .line 47
    .line 48
    sget-object p0, Lybx;->a:Lycb;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_1
    new-instance p1, Lybx;

    .line 52
    .line 53
    invoke-direct {p1, p0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    move-object p0, p1

    .line 57
    goto :goto_0

    .line 58
    :cond_2
    iget-object v3, p0, Lqbx;->c:Ljava/lang/Object;

    .line 59
    .line 60
    iget-object v1, p0, Lqbx;->b:Ljava/lang/Object;

    .line 61
    .line 62
    iget p1, v2, Ltwu;->b:I

    .line 63
    .line 64
    and-int/lit8 p1, p1, 0x1

    .line 65
    .line 66
    if-eqz p1, :cond_3

    .line 67
    .line 68
    move-object p0, v1

    .line 69
    check-cast p0, Lqbz;

    .line 70
    .line 71
    iget-object p1, p0, Lqbz;->d:Lqbo;

    .line 72
    .line 73
    iget-object v0, v2, Ltwu;->c:Ljava/lang/String;

    .line 74
    .line 75
    invoke-virtual {p1, v0}, Lqbo;->g(Ljava/lang/String;)Lycb;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 80
    .line 81
    .line 82
    move-result-object p1

    .line 83
    new-instance v0, Lqbl;

    .line 84
    .line 85
    const/4 v4, 0x2

    .line 86
    const/4 v5, 0x0

    .line 87
    invoke-direct/range {v0 .. v5}, Lqbl;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[C)V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Lqbz;->e:Lyce;

    .line 91
    .line 92
    invoke-virtual {p1, v0, p0}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    goto :goto_0

    .line 97
    :cond_3
    iget v7, p0, Lqbx;->a:I

    .line 98
    .line 99
    iget-object p1, p0, Lqbx;->e:Ljava/lang/Object;

    .line 100
    .line 101
    iget-object v0, p0, Lqbx;->d:Ljava/lang/Object;

    .line 102
    .line 103
    move-object v4, v1

    .line 104
    check-cast v4, Lqbz;

    .line 105
    .line 106
    iget-object v1, v4, Lqbz;->d:Lqbo;

    .line 107
    .line 108
    move-object v6, v0

    .line 109
    check-cast v6, Ljava/lang/String;

    .line 110
    .line 111
    invoke-virtual {v1, v6}, Lqbo;->p(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    iget-object v0, v4, Lqbz;->f:Lj$/util/concurrent/ConcurrentHashMap;

    .line 115
    .line 116
    new-instance v1, Ljava/lang/StringBuilder;

    .line 117
    .line 118
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 119
    .line 120
    .line 121
    move-object v5, p1

    .line 122
    check-cast v5, Ljava/lang/String;

    .line 123
    .line 124
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 125
    .line 126
    .line 127
    invoke-virtual {v1, v7}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 128
    .line 129
    .line 130
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 131
    .line 132
    .line 133
    move-result-object v1

    .line 134
    new-instance v2, Lhch;

    .line 135
    .line 136
    const/16 v8, 0xa

    .line 137
    .line 138
    invoke-direct {v2, v8}, Lhch;-><init>(I)V

    .line 139
    .line 140
    .line 141
    invoke-static {v0, v1, v2}, Lj$/util/concurrent/ConcurrentMap$-EL;->compute(Ljava/util/concurrent/ConcurrentMap;Ljava/lang/Object;Ljava/util/function/BiFunction;)Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object v0

    .line 145
    check-cast v0, Ljava/lang/Integer;

    .line 146
    .line 147
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 148
    .line 149
    .line 150
    move-result v0

    .line 151
    const/4 v1, 0x3

    .line 152
    if-ge v0, v1, :cond_4

    .line 153
    .line 154
    iget-object v8, p0, Lqbx;->f:Ljava/lang/Object;

    .line 155
    .line 156
    move-object v9, v3

    .line 157
    check-cast v9, Lqbp;

    .line 158
    .line 159
    invoke-virtual/range {v4 .. v9}, Lqbz;->a(Ljava/lang/String;Ljava/lang/String;ILqby;Lqbp;)Lybv;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    :goto_0
    return-object p0

    .line 164
    :cond_4
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 169
    .line 170
    const-string v0, "failed to parse manifest for"

    .line 171
    .line 172
    invoke-virtual {v0, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    invoke-direct {p1, p0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    throw p1
.end method
