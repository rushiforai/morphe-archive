.class public final synthetic Ltyk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyag;


# instance fields
.field public final synthetic a:Ltyt;

.field public final synthetic b:Lycb;

.field public final synthetic c:Lycb;

.field public final synthetic d:Ltxx;

.field public final synthetic e:Z

.field public final synthetic f:Ltxf;

.field public final synthetic g:Ljava/lang/String;


# direct methods
.method public synthetic constructor <init>(Ltyt;Lycb;Lycb;Ltxx;ZLtxf;Ljava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ltyk;->a:Ltyt;

    .line 5
    .line 6
    iput-object p2, p0, Ltyk;->b:Lycb;

    .line 7
    .line 8
    iput-object p3, p0, Ltyk;->c:Lycb;

    .line 9
    .line 10
    iput-object p4, p0, Ltyk;->d:Ltxx;

    .line 11
    .line 12
    iput-boolean p5, p0, Ltyk;->e:Z

    .line 13
    .line 14
    iput-object p6, p0, Ltyk;->f:Ltxf;

    .line 15
    .line 16
    iput-object p7, p0, Ltyk;->g:Ljava/lang/String;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 10

    .line 1
    iget-object v0, p0, Ltyk;->b:Lycb;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const-string v2, "Future was expected to be done: %s"

    .line 8
    .line 9
    invoke-static {v1, v2, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    check-cast v1, Lwrk;

    .line 17
    .line 18
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    invoke-static {p0, v2, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 29
    .line 30
    .line 31
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lwrk;

    .line 36
    .line 37
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lycb;

    .line 42
    .line 43
    new-instance v0, Ltzy;

    .line 44
    .line 45
    invoke-direct {v0, p0}, Ltzy;-><init>(Lycb;)V

    .line 46
    .line 47
    .line 48
    new-instance p0, Lybx;

    .line 49
    .line 50
    invoke-direct {p0, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    return-object p0

    .line 54
    :cond_0
    iget-object v0, p0, Ltyk;->c:Lycb;

    .line 55
    .line 56
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 57
    .line 58
    .line 59
    move-result v1

    .line 60
    invoke-static {v1, v2, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v1

    .line 67
    check-cast v1, Lwrk;

    .line 68
    .line 69
    invoke-virtual {v1}, Lwrk;->f()Z

    .line 70
    .line 71
    .line 72
    move-result v1

    .line 73
    if-eqz v1, :cond_1

    .line 74
    .line 75
    invoke-interface {v0}, Ljava/util/concurrent/Future;->isDone()Z

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    invoke-static {p0, v2, v0}, Lwcs;->bx(ZLjava/lang/String;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    invoke-static {v0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lwrk;

    .line 87
    .line 88
    invoke-virtual {p0}, Lwrk;->b()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    check-cast p0, Lycb;

    .line 93
    .line 94
    new-instance v0, Ltzy;

    .line 95
    .line 96
    invoke-direct {v0, p0}, Ltzy;-><init>(Lycb;)V

    .line 97
    .line 98
    .line 99
    new-instance p0, Lybx;

    .line 100
    .line 101
    invoke-direct {p0, v0}, Lybx;-><init>(Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_1
    iget-object v5, p0, Ltyk;->g:Ljava/lang/String;

    .line 106
    .line 107
    iget-object v4, p0, Ltyk;->f:Ltxf;

    .line 108
    .line 109
    iget-boolean v3, p0, Ltyk;->e:Z

    .line 110
    .line 111
    iget-object v2, p0, Ltyk;->d:Ltxx;

    .line 112
    .line 113
    iget-object v1, p0, Ltyk;->a:Ltyt;

    .line 114
    .line 115
    iget-object p0, v1, Ltyt;->c:Lubk;

    .line 116
    .line 117
    const/4 v0, 0x0

    .line 118
    invoke-virtual {p0, v2, v0}, Lubk;->d(Ltxx;Z)Lycb;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    new-instance v0, Ltcc;

    .line 123
    .line 124
    const/4 v6, 0x7

    .line 125
    const/4 v7, 0x0

    .line 126
    invoke-direct {v0, v1, v2, v6, v7}, Ltcc;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 127
    .line 128
    .line 129
    sget v6, Lwnx;->a:I

    .line 130
    .line 131
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 132
    .line 133
    .line 134
    move-result-object v6

    .line 135
    new-instance v7, Lyaj;

    .line 136
    .line 137
    const/4 v8, 0x1

    .line 138
    invoke-direct {v7, v6, v0, v8}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 139
    .line 140
    .line 141
    new-instance v9, Lxzz;

    .line 142
    .line 143
    invoke-direct {v9, p0, v7}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 144
    .line 145
    .line 146
    iget-object v7, v1, Ltyt;->e:Ljava/util/concurrent/Executor;

    .line 147
    .line 148
    invoke-static {v7, v9}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 149
    .line 150
    .line 151
    move-result-object v0

    .line 152
    invoke-interface {p0, v9, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 153
    .line 154
    .line 155
    new-instance v0, Lhnc;

    .line 156
    .line 157
    const/4 v6, 0x3

    .line 158
    invoke-direct/range {v0 .. v6}, Lhnc;-><init>(Ltyt;Ltxx;ZLtxf;Ljava/lang/String;I)V

    .line 159
    .line 160
    .line 161
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    new-instance v1, Lyaj;

    .line 166
    .line 167
    invoke-direct {v1, p0, v0, v8}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 168
    .line 169
    .line 170
    new-instance p0, Lxzz;

    .line 171
    .line 172
    invoke-direct {p0, v9, v1}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 173
    .line 174
    .line 175
    invoke-static {v7, p0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 176
    .line 177
    .line 178
    move-result-object v0

    .line 179
    invoke-interface {v9, p0, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 180
    .line 181
    .line 182
    :goto_0
    return-object p0
.end method
