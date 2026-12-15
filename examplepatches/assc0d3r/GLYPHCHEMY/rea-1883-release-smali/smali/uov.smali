.class public final synthetic Luov;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Lycb;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Lycb;Lyah;Ljava/util/concurrent/Executor;I)V
    .locals 0

    .line 1
    iput p5, p0, Luov;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Luov;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Luov;->a:Lycb;

    .line 9
    .line 10
    iput-object p3, p0, Luov;->d:Ljava/lang/Object;

    .line 11
    .line 12
    iput-object p4, p0, Luov;->c:Ljava/lang/Object;

    .line 13
    .line 14
    return-void
.end method

.method public synthetic constructor <init>(Lupa;Ljava/lang/String;Lupf;Lycb;I)V
    .locals 0

    .line 15
    iput p5, p0, Luov;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luov;->b:Ljava/lang/Object;

    iput-object p2, p0, Luov;->c:Ljava/lang/Object;

    iput-object p3, p0, Luov;->d:Ljava/lang/Object;

    iput-object p4, p0, Luov;->a:Lycb;

    return-void
.end method

.method public synthetic constructor <init>(Lysr;Ljava/lang/Object;Lula;Lycb;I)V
    .locals 0

    .line 16
    iput p5, p0, Luov;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Luov;->d:Ljava/lang/Object;

    iput-object p2, p0, Luov;->c:Ljava/lang/Object;

    iput-object p3, p0, Luov;->b:Ljava/lang/Object;

    iput-object p4, p0, Luov;->a:Lycb;

    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 8

    .line 1
    iget v0, p0, Luov;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_3

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Luov;->c:Ljava/lang/Object;

    .line 12
    .line 13
    iget-object v2, p0, Luov;->d:Ljava/lang/Object;

    .line 14
    .line 15
    new-instance v3, Lupc;

    .line 16
    .line 17
    iget-object v4, p0, Luov;->b:Ljava/lang/Object;

    .line 18
    .line 19
    const/4 v5, 0x3

    .line 20
    invoke-direct {v3, v4, v2, v0, v5}, Lupc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 21
    .line 22
    .line 23
    sget v0, Lwnx;->a:I

    .line 24
    .line 25
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    new-instance v2, Lyaj;

    .line 30
    .line 31
    invoke-direct {v2, v0, v3, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 32
    .line 33
    .line 34
    sget-object v0, Lyav;->a:Lyav;

    .line 35
    .line 36
    sget v1, Lyab;->c:I

    .line 37
    .line 38
    new-instance v1, Lxzz;

    .line 39
    .line 40
    iget-object p0, p0, Luov;->a:Lycb;

    .line 41
    .line 42
    invoke-direct {v1, p0, v2}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 43
    .line 44
    .line 45
    invoke-static {v0, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    invoke-interface {p0, v1, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    return-object v1

    .line 53
    :cond_0
    new-instance v0, Luby;

    .line 54
    .line 55
    iget-object v3, p0, Luov;->b:Ljava/lang/Object;

    .line 56
    .line 57
    const/4 v4, 0x7

    .line 58
    invoke-direct {v0, v3, v4}, Luby;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    iget-object v4, p0, Luov;->c:Ljava/lang/Object;

    .line 62
    .line 63
    sget-object v5, Lyav;->a:Lyav;

    .line 64
    .line 65
    sget v6, Lyab;->c:I

    .line 66
    .line 67
    new-instance v6, Lxzz;

    .line 68
    .line 69
    iget-object v7, p0, Luov;->a:Lycb;

    .line 70
    .line 71
    invoke-direct {v6, v7, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 72
    .line 73
    .line 74
    invoke-static {v5, v6}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-interface {v7, v6, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 79
    .line 80
    .line 81
    iget-object p0, p0, Luov;->d:Ljava/lang/Object;

    .line 82
    .line 83
    new-instance v0, Lxzz;

    .line 84
    .line 85
    invoke-direct {v0, v6, p0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 86
    .line 87
    .line 88
    invoke-static {v4, v0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-interface {v6, v0, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 93
    .line 94
    .line 95
    new-instance p0, Lupc;

    .line 96
    .line 97
    invoke-direct {p0, v3, v6, v0, v2}, Lupc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 98
    .line 99
    .line 100
    sget v2, Lwnx;->a:I

    .line 101
    .line 102
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 103
    .line 104
    .line 105
    move-result-object v2

    .line 106
    new-instance v3, Lyaj;

    .line 107
    .line 108
    invoke-direct {v3, v2, p0, v1}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 109
    .line 110
    .line 111
    new-instance v1, Lxzz;

    .line 112
    .line 113
    invoke-direct {v1, v0, v3}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 114
    .line 115
    .line 116
    invoke-static {v5, v1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    invoke-interface {v0, v1, p0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 121
    .line 122
    .line 123
    goto :goto_2

    .line 124
    :cond_1
    sget-object v0, Lujt;->a:Lxin;

    .line 125
    .line 126
    iget-object v0, p0, Luov;->c:Ljava/lang/Object;

    .line 127
    .line 128
    iget-object v1, p0, Luov;->d:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast v1, Lysr;

    .line 131
    .line 132
    invoke-virtual {v1, v0}, Lysr;->t(Ljava/lang/Object;)V

    .line 133
    .line 134
    .line 135
    iget-object v1, v1, Lysr;->a:Ljava/lang/Object;

    .line 136
    .line 137
    iget-object v2, p0, Luov;->b:Ljava/lang/Object;

    .line 138
    .line 139
    monitor-enter v1

    .line 140
    :try_start_0
    invoke-interface {v1, v0}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 144
    monitor-enter v2

    .line 145
    :try_start_1
    move-object v0, v2

    .line 146
    check-cast v0, Lula;

    .line 147
    .line 148
    iget-object v0, v0, Lula;->b:Lyco;

    .line 149
    .line 150
    if-eqz v0, :cond_2

    .line 151
    .line 152
    const/4 v1, 0x0

    .line 153
    invoke-virtual {v0, v1}, Lyco;->n(Ljava/lang/Object;)Z

    .line 154
    .line 155
    .line 156
    :cond_2
    monitor-exit v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 157
    iget-object v1, p0, Luov;->a:Lycb;

    .line 158
    .line 159
    goto :goto_2

    .line 160
    :goto_0
    :try_start_2
    monitor-exit v2
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 161
    throw p0

    .line 162
    :catchall_0
    move-exception p0

    .line 163
    goto :goto_0

    .line 164
    :goto_1
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 165
    throw p0

    .line 166
    :catchall_1
    move-exception p0

    .line 167
    goto :goto_1

    .line 168
    :cond_3
    iget-object v0, p0, Luov;->d:Ljava/lang/Object;

    .line 169
    .line 170
    iget-object v1, p0, Luov;->c:Ljava/lang/Object;

    .line 171
    .line 172
    iget-object v2, p0, Luov;->b:Ljava/lang/Object;

    .line 173
    .line 174
    check-cast v2, Lupa;

    .line 175
    .line 176
    check-cast v1, Ljava/lang/String;

    .line 177
    .line 178
    check-cast v0, Lupf;

    .line 179
    .line 180
    invoke-virtual {v2, v1, v0}, Lupa;->f(Ljava/lang/String;Lupf;)V

    .line 181
    .line 182
    .line 183
    iget-object v1, p0, Luov;->a:Lycb;

    .line 184
    .line 185
    :goto_2
    return-object v1
.end method
