.class public final Lacgc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/Runnable;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Ljava/lang/Object;

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Laate;Laatf;Laame;Ljava/lang/String;I)V
    .locals 0

    .line 18
    iput p5, p0, Lacgc;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lacgc;->a:Ljava/lang/Object;

    iput-object p2, p0, Lacgc;->d:Ljava/lang/Object;

    iput-object p3, p0, Lacgc;->c:Ljava/lang/Object;

    iput-object p4, p0, Lacgc;->b:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lacgf;Lacdg;Lachc;Lacca;I)V
    .locals 0

    .line 1
    iput p5, p0, Lacgc;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lacgc;->a:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p3, p0, Lacgc;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p4, p0, Lacgc;->c:Ljava/lang/Object;

    .line 8
    .line 9
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    iput-object p1, p0, Lacgc;->d:Ljava/lang/Object;

    .line 13
    .line 14
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public constructor <init>(Lacnz;Lacnx;Lacny;Ljava/lang/Object;I)V
    .locals 0

    .line 19
    iput p5, p0, Lacgc;->$cid:I

    iput-object p2, p0, Lacgc;->c:Ljava/lang/Object;

    iput-object p3, p0, Lacgc;->a:Ljava/lang/Object;

    iput-object p4, p0, Lacgc;->b:Ljava/lang/Object;

    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    iput-object p1, p0, Lacgc;->d:Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method


# virtual methods
.method public final run()V
    .locals 5

    .line 1
    iget v0, p0, Lacgc;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    iget-object v1, p0, Lacgc;->d:Ljava/lang/Object;

    .line 6
    .line 7
    const/4 v2, 0x1

    .line 8
    if-eq v0, v2, :cond_2

    .line 9
    .line 10
    monitor-enter v1

    .line 11
    :try_start_0
    iget-object v0, p0, Lacgc;->c:Ljava/lang/Object;

    .line 12
    .line 13
    check-cast v0, Lacnx;

    .line 14
    .line 15
    iget v0, v0, Lacnx;->b:I

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    monitor-exit v1

    .line 20
    return-void

    .line 21
    :cond_0
    move-object v0, v1

    .line 22
    check-cast v0, Lacnz;

    .line 23
    .line 24
    iget-object v0, v0, Lacnz;->a:Ljava/util/IdentityHashMap;

    .line 25
    .line 26
    iget-object v2, p0, Lacgc;->a:Ljava/lang/Object;

    .line 27
    .line 28
    invoke-virtual {v0, v2}, Ljava/util/IdentityHashMap;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    invoke-virtual {v0}, Ljava/util/IdentityHashMap;->isEmpty()Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    move-object v0, v1

    .line 38
    check-cast v0, Lacnz;

    .line 39
    .line 40
    iget-object v0, v0, Lacnz;->b:Ljava/util/concurrent/ScheduledExecutorService;

    .line 41
    .line 42
    invoke-interface {v0}, Ljava/util/concurrent/ScheduledExecutorService;->shutdown()V

    .line 43
    .line 44
    .line 45
    move-object v0, v1

    .line 46
    check-cast v0, Lacnz;

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    iput-object v3, v0, Lacnz;->b:Ljava/util/concurrent/ScheduledExecutorService;

    .line 50
    .line 51
    :cond_1
    monitor-exit v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 52
    iget-object p0, p0, Lacgc;->b:Ljava/lang/Object;

    .line 53
    .line 54
    invoke-interface {v2, p0}, Lacny;->b(Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    return-void

    .line 58
    :goto_0
    :try_start_1
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 59
    throw p0

    .line 60
    :catchall_0
    move-exception p0

    .line 61
    goto :goto_0

    .line 62
    :cond_2
    check-cast v1, Laatf;

    .line 63
    .line 64
    iget-object v0, v1, Laatf;->b:Ljava/lang/Object;

    .line 65
    .line 66
    iget-object v2, p0, Lacgc;->c:Ljava/lang/Object;

    .line 67
    .line 68
    check-cast v2, Laame;

    .line 69
    .line 70
    check-cast v0, Laamg;

    .line 71
    .line 72
    iput-object v2, v0, Laamg;->b:Laame;

    .line 73
    .line 74
    new-instance v2, Laamh;

    .line 75
    .line 76
    invoke-direct {v2, v0}, Laamh;-><init>(Laamg;)V

    .line 77
    .line 78
    .line 79
    iget-object v0, v2, Laamh;->a:Laarq;

    .line 80
    .line 81
    if-eqz v0, :cond_3

    .line 82
    .line 83
    iget-object v0, v0, Laarq;->e:Ljava/lang/String;

    .line 84
    .line 85
    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-nez v2, :cond_3

    .line 90
    .line 91
    invoke-static {v0}, Llqe;->av(Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    goto :goto_1

    .line 95
    :cond_3
    const-string v0, "NA"

    .line 96
    .line 97
    :goto_1
    iget-object v2, p0, Lacgc;->b:Ljava/lang/Object;

    .line 98
    .line 99
    iget-object p0, p0, Lacgc;->a:Ljava/lang/Object;

    .line 100
    .line 101
    new-instance v3, Laarp;

    .line 102
    .line 103
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 104
    .line 105
    .line 106
    check-cast p0, Laate;

    .line 107
    .line 108
    iget-object v4, p0, Laate;->a:Ljava/lang/String;

    .line 109
    .line 110
    iput-object v4, v3, Laarp;->a:Ljava/lang/String;

    .line 111
    .line 112
    iget-object v4, p0, Laate;->b:Ljava/lang/String;

    .line 113
    .line 114
    iput-object v4, v3, Laarp;->b:Ljava/lang/String;

    .line 115
    .line 116
    invoke-static {}, Laate;->b()Lwyx;

    .line 117
    .line 118
    .line 119
    move-result-object v4

    .line 120
    iput-object v4, v3, Laarp;->e:Lwyx;

    .line 121
    .line 122
    sget-object v4, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 123
    .line 124
    iput-object v4, v3, Laarp;->h:Ljava/lang/Boolean;

    .line 125
    .line 126
    iput-object v0, v3, Laarp;->d:Ljava/lang/String;

    .line 127
    .line 128
    check-cast v2, Ljava/lang/String;

    .line 129
    .line 130
    iput-object v2, v3, Laarp;->c:Ljava/lang/String;

    .line 131
    .line 132
    iget-object v0, p0, Laate;->e:Lmgt;

    .line 133
    .line 134
    invoke-virtual {v0}, Lmgt;->g()Z

    .line 135
    .line 136
    .line 137
    move-result v2

    .line 138
    if-eqz v2, :cond_4

    .line 139
    .line 140
    invoke-virtual {v0}, Lmgt;->e()Ljava/lang/Object;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    check-cast v0, Ljava/lang/String;

    .line 145
    .line 146
    goto :goto_2

    .line 147
    :cond_4
    iget-object v0, p0, Laate;->d:Lzxp;

    .line 148
    .line 149
    invoke-virtual {v0}, Lzxp;->b()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object v0

    .line 153
    :goto_2
    iput-object v0, v3, Laarp;->f:Ljava/lang/String;

    .line 154
    .line 155
    const/16 v0, 0xa

    .line 156
    .line 157
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 158
    .line 159
    .line 160
    move-result-object v0

    .line 161
    iput-object v0, v3, Laarp;->j:Ljava/lang/Integer;

    .line 162
    .line 163
    iget v0, p0, Laate;->g:I

    .line 164
    .line 165
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    iput-object v0, v3, Laarp;->k:Ljava/lang/Integer;

    .line 170
    .line 171
    iput-object v3, v1, Laatf;->c:Ljava/lang/Object;

    .line 172
    .line 173
    iget-object p0, p0, Laate;->c:Laata;

    .line 174
    .line 175
    invoke-interface {p0, v1}, Laata;->a(Laatf;)V

    .line 176
    .line 177
    .line 178
    goto :goto_3

    .line 179
    :cond_5
    iget-object v0, p0, Lacgc;->c:Ljava/lang/Object;

    .line 180
    .line 181
    iget-object v1, p0, Lacgc;->b:Ljava/lang/Object;

    .line 182
    .line 183
    iget-object v2, p0, Lacgc;->a:Ljava/lang/Object;

    .line 184
    .line 185
    iget-object p0, p0, Lacgc;->d:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p0, Lacgf;

    .line 188
    .line 189
    check-cast v2, Lacdg;

    .line 190
    .line 191
    check-cast v1, Lachc;

    .line 192
    .line 193
    check-cast v0, Lacca;

    .line 194
    .line 195
    invoke-virtual {p0, v2, v1, v0}, Lacgf;->j(Lacdg;Lachc;Lacca;)V

    .line 196
    .line 197
    .line 198
    :goto_3
    return-void
.end method
