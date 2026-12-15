.class public final Lwcx;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Ljava/lang/Object;

.field public b:Ljava/lang/Object;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Landroid/graphics/PointF;)V
    .locals 1

    .line 16
    sget-object v0, Lcar;->a:Lcar;

    invoke-direct {p0, p1, v0}, Lwcx;-><init>(Landroid/graphics/PointF;Lcar;)V

    return-void
.end method

.method public constructor <init>(Landroid/graphics/PointF;Lcar;)V
    .locals 0

    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lwcx;->a:Ljava/lang/Object;

    iput-object p2, p0, Lwcx;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([C[B)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p1, Lpse;

    .line 5
    .line 6
    const/16 p2, 0x9

    .line 7
    .line 8
    invoke-direct {p1, p2}, Lpse;-><init>(I)V

    .line 9
    .line 10
    .line 11
    iput-object p1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Lxaf;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null removedExtras"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final b()Ltoi;
    .locals 2

    .line 1
    iget-object v0, p0, Lwcx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    new-instance v1, Ltoi;

    .line 6
    .line 7
    iget-object p0, p0, Lwcx;->a:Ljava/lang/Object;

    .line 8
    .line 9
    check-cast p0, Ltoh;

    .line 10
    .line 11
    check-cast v0, Lozm;

    .line 12
    .line 13
    invoke-direct {v1, v0, p0}, Ltoi;-><init>(Lozm;Ltoh;)V

    .line 14
    .line 15
    .line 16
    return-object v1

    .line 17
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 18
    .line 19
    const-string v0, "Missing required properties: candidate"

    .line 20
    .line 21
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0
.end method

.method public final c(Lozm;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null candidate"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final declared-synchronized d(Ljava/lang/String;)V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lwcx;->b:Ljava/lang/Object;

    .line 3
    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    check-cast v0, Ljava/lang/String;

    .line 7
    .line 8
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 9
    .line 10
    .line 11
    move-result p1

    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    iput-object p1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 16
    .line 17
    iput-object p1, p0, Lwcx;->a:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 18
    .line 19
    :cond_0
    monitor-exit p0

    .line 20
    return-void

    .line 21
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 22
    throw p1

    .line 23
    :catchall_0
    move-exception p1

    .line 24
    goto :goto_0
.end method

.method public final declared-synchronized e(Ljava/lang/String;Lwyx;)V
    .locals 5

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lwcx;->a:Ljava/lang/Object;

    .line 3
    .line 4
    iget-object v1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 5
    .line 6
    sget-object v2, Lsnk;->J:Lomh;

    .line 7
    .line 8
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    check-cast v2, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    if-eqz v2, :cond_2

    .line 19
    .line 20
    if-eqz v1, :cond_2

    .line 21
    .line 22
    if-eqz v0, :cond_2

    .line 23
    .line 24
    check-cast v0, Lacjv;

    .line 25
    .line 26
    iget-object v0, v0, Lacjv;->a:Ljava/lang/Object;

    .line 27
    .line 28
    move-object v2, v0

    .line 29
    check-cast v2, Ltfk;

    .line 30
    .line 31
    iget-object v2, v2, Ltfk;->n:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 32
    .line 33
    invoke-virtual {v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    if-eqz v2, :cond_0

    .line 38
    .line 39
    sget-object p1, Ltfk;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p1}, Lxgw;->b()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Lxhd;

    .line 46
    .line 47
    const-string p2, "com/google/android/libraries/inputmethod/voice/smartdictation/service/oration/AsrSession$AsrClientCallbacks"

    .line 48
    .line 49
    const-string v0, "updateBiasingPhrasesWithStatus"

    .line 50
    .line 51
    const-string v2, "AsrSession.java"

    .line 52
    .line 53
    const/16 v3, 0x18f

    .line 54
    .line 55
    invoke-interface {p1, p2, v0, v3, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Lxhd;

    .line 60
    .line 61
    const-string p2, "%s stopped ignoring updateBiasingPhrasesWithStatus [SD]"

    .line 62
    .line 63
    invoke-interface {p1, p2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 64
    .line 65
    .line 66
    monitor-exit p0

    .line 67
    goto :goto_0

    .line 68
    :cond_0
    :try_start_1
    invoke-virtual {p2}, Lwyx;->size()I

    .line 69
    .line 70
    .line 71
    check-cast v0, Ltfk;

    .line 72
    .line 73
    iget-object v0, v0, Ltfk;->d:Lacsc;

    .line 74
    .line 75
    sget-object v2, Lkza;->a:Lkza;

    .line 76
    .line 77
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    sget-object v3, Lkxo;->a:Lkxo;

    .line 82
    .line 83
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    invoke-virtual {v3}, Laawz;->O()V

    .line 88
    .line 89
    .line 90
    iget-object v4, v3, Laawz;->b:Laaxe;

    .line 91
    .line 92
    check-cast v4, Lkxo;

    .line 93
    .line 94
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    check-cast v1, Ljava/lang/String;

    .line 98
    .line 99
    iput-object v1, v4, Lkxo;->b:Ljava/lang/String;

    .line 100
    .line 101
    invoke-virtual {v3}, Laawz;->O()V

    .line 102
    .line 103
    .line 104
    iget-object v1, v3, Laawz;->b:Laaxe;

    .line 105
    .line 106
    check-cast v1, Lkxo;

    .line 107
    .line 108
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 109
    .line 110
    .line 111
    iput-object p1, v1, Lkxo;->c:Ljava/lang/String;

    .line 112
    .line 113
    invoke-virtual {v3}, Laawz;->O()V

    .line 114
    .line 115
    .line 116
    iget-object p1, v3, Laawz;->b:Laaxe;

    .line 117
    .line 118
    check-cast p1, Lkxo;

    .line 119
    .line 120
    iget-object v1, p1, Lkxo;->d:Laaxu;

    .line 121
    .line 122
    invoke-interface {v1}, Laaxu;->c()Z

    .line 123
    .line 124
    .line 125
    move-result v4

    .line 126
    if-nez v4, :cond_1

    .line 127
    .line 128
    invoke-static {v1}, Laaxe;->E(Laaxu;)Laaxu;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    iput-object v1, p1, Lkxo;->d:Laaxu;

    .line 133
    .line 134
    :cond_1
    iget-object p1, p1, Lkxo;->d:Laaxu;

    .line 135
    .line 136
    invoke-static {p2, p1}, Laavo;->C(Ljava/lang/Iterable;Ljava/util/List;)V

    .line 137
    .line 138
    .line 139
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 140
    .line 141
    .line 142
    move-result-object p1

    .line 143
    check-cast p1, Lkxo;

    .line 144
    .line 145
    invoke-virtual {v2}, Laawz;->O()V

    .line 146
    .line 147
    .line 148
    iget-object p2, v2, Laawz;->b:Laaxe;

    .line 149
    .line 150
    check-cast p2, Lkza;

    .line 151
    .line 152
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 153
    .line 154
    .line 155
    iput-object p1, p2, Lkza;->d:Ljava/lang/Object;

    .line 156
    .line 157
    const/16 p1, 0x9

    .line 158
    .line 159
    iput p1, p2, Lkza;->c:I

    .line 160
    .line 161
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    check-cast p1, Lkza;

    .line 166
    .line 167
    invoke-interface {v0, p1}, Lacsc;->c(Ljava/lang/Object;)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 168
    .line 169
    .line 170
    :cond_2
    monitor-exit p0

    .line 171
    :goto_0
    return-void

    .line 172
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 173
    throw p1

    .line 174
    :catchall_0
    move-exception p1

    .line 175
    goto :goto_1
.end method

.method public final f()Lrqn;
    .locals 2

    .line 1
    iget-object v0, p0, Lwcx;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 6
    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    new-instance p0, Lrqn;

    .line 10
    .line 11
    check-cast v0, Lrqm;

    .line 12
    .line 13
    invoke-direct {p0, v0, v1}, Lrqn;-><init>(Lrqm;Ljava/lang/CharSequence;)V

    .line 14
    .line 15
    .line 16
    return-object p0

    .line 17
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 18
    .line 19
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 20
    .line 21
    .line 22
    iget-object v1, p0, Lwcx;->a:Ljava/lang/Object;

    .line 23
    .line 24
    if-nez v1, :cond_1

    .line 25
    .line 26
    const-string v1, " operation"

    .line 27
    .line 28
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 29
    .line 30
    .line 31
    :cond_1
    iget-object p0, p0, Lwcx;->b:Ljava/lang/Object;

    .line 32
    .line 33
    if-nez p0, :cond_2

    .line 34
    .line 35
    const-string p0, " text"

    .line 36
    .line 37
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 41
    .line 42
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    const-string v1, "Missing required properties:"

    .line 47
    .line 48
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v0

    .line 52
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw p0
.end method

.method public final g(Ljava/lang/CharSequence;)V
    .locals 0

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iput-object p1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    new-instance p0, Ljava/lang/NullPointerException;

    .line 7
    .line 8
    const-string p1, "Null text"

    .line 9
    .line 10
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public final h()Lmrd;
    .locals 0

    .line 1
    iget-object p0, p0, Lwcx;->b:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lmrd;

    .line 8
    .line 9
    return-object p0
.end method

.method public final i()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lwcx;->h()Lmrd;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-interface {p0}, Lmrd;->v()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    return p0
.end method

.method public final declared-synchronized j(Ljava/lang/String;Lacjv;)V
    .locals 0

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iput-object p1, p0, Lwcx;->b:Ljava/lang/Object;

    .line 3
    .line 4
    iput-object p2, p0, Lwcx;->a:Ljava/lang/Object;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    monitor-exit p0

    .line 7
    return-void

    .line 8
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 9
    throw p1

    .line 10
    :catchall_0
    move-exception p1

    .line 11
    goto :goto_0
.end method
