.class public final Lvok;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyah;


# instance fields
.field public final a:Ljava/util/List;

.field public final b:Ljava/util/concurrent/Executor;


# direct methods
.method public constructor <init>(Ljava/util/List;Ljava/util/concurrent/Executor;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvok;->a:Ljava/util/List;

    .line 5
    .line 6
    iput-object p2, p0, Lvok;->b:Ljava/util/concurrent/Executor;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;)Lycb;
    .locals 8

    .line 1
    iget-object v0, p0, Lvok;->a:Ljava/util/List;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lxed;

    .line 5
    .line 6
    iget v1, v1, Lxed;->d:I

    .line 7
    .line 8
    check-cast p1, Ladxy;

    .line 9
    .line 10
    new-instance v2, Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-direct {v2, v1}, Ljava/util/ArrayList;-><init>(I)V

    .line 13
    .line 14
    .line 15
    check-cast v0, Lwyx;

    .line 16
    .line 17
    const/4 v3, 0x0

    .line 18
    invoke-virtual {v0, v3}, Lwyx;->E(I)Lxfp;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    if-eqz v3, :cond_0

    .line 27
    .line 28
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v3

    .line 32
    check-cast v3, Lvoq;

    .line 33
    .line 34
    new-instance v4, Ltjq;

    .line 35
    .line 36
    const/16 v5, 0x8

    .line 37
    .line 38
    invoke-direct {v4, v3, v5}, Ltjq;-><init>(Ljava/lang/Object;I)V

    .line 39
    .line 40
    .line 41
    iget-object v3, v3, Lvoq;->b:Ljava/util/concurrent/Executor;

    .line 42
    .line 43
    new-instance v5, Lycw;

    .line 44
    .line 45
    invoke-direct {v5, v4}, Lycw;-><init>(Ljava/util/concurrent/Callable;)V

    .line 46
    .line 47
    .line 48
    invoke-interface {v3, v5}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 49
    .line 50
    .line 51
    invoke-interface {v2, v5}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    new-instance v0, Lgmq;

    .line 56
    .line 57
    const/4 v3, 0x3

    .line 58
    invoke-direct {v0, p0, v2, v1, v3}, Lgmq;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 59
    .line 60
    .line 61
    sget v3, Lwnx;->a:I

    .line 62
    .line 63
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 64
    .line 65
    .line 66
    move-result-object v3

    .line 67
    new-instance v4, Lyaj;

    .line 68
    .line 69
    const/4 v5, 0x1

    .line 70
    invoke-direct {v4, v3, v0, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 71
    .line 72
    .line 73
    iget-object v0, p1, Ladxy;->a:Ljava/lang/Object;

    .line 74
    .line 75
    check-cast v0, Lvow;

    .line 76
    .line 77
    iget-object v0, v0, Lvow;->b:Lwmp;

    .line 78
    .line 79
    sget-object v3, Lyav;->a:Lyav;

    .line 80
    .line 81
    invoke-virtual {v0}, Lwmp;->a()Lycb;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    invoke-static {v0}, Lxku;->aj(Lycb;)Lycb;

    .line 86
    .line 87
    .line 88
    move-result-object v0

    .line 89
    new-instance v6, Lupc;

    .line 90
    .line 91
    const/4 v7, 0x4

    .line 92
    invoke-direct {v6, p1, v4, v3, v7}, Lupc;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 93
    .line 94
    .line 95
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    new-instance v4, Lyaj;

    .line 100
    .line 101
    invoke-direct {v4, p1, v6, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 102
    .line 103
    .line 104
    sget p1, Lyab;->c:I

    .line 105
    .line 106
    new-instance p1, Lxzz;

    .line 107
    .line 108
    invoke-direct {p1, v0, v4}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 109
    .line 110
    .line 111
    invoke-static {v3, p1}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 112
    .line 113
    .line 114
    move-result-object v4

    .line 115
    invoke-interface {v0, p1, v4}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 116
    .line 117
    .line 118
    new-instance v0, Lwra;

    .line 119
    .line 120
    const/4 v4, 0x0

    .line 121
    invoke-direct {v0, v4}, Lwra;-><init>(Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    new-instance v4, Lyaa;

    .line 125
    .line 126
    invoke-direct {v4, p1, v0}, Lyaa;-><init>(Lycb;Lwqz;)V

    .line 127
    .line 128
    .line 129
    invoke-static {v3, v4}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 130
    .line 131
    .line 132
    move-result-object v0

    .line 133
    invoke-interface {p1, v4, v0}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 134
    .line 135
    .line 136
    new-instance p1, Lgmq;

    .line 137
    .line 138
    invoke-direct {p1, p0, v1, v2, v7}, Lgmq;-><init>(Ljava/lang/Object;ILjava/lang/Object;I)V

    .line 139
    .line 140
    .line 141
    invoke-static {}, Lwmz;->b()Lwnp;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    new-instance v0, Lyaj;

    .line 146
    .line 147
    invoke-direct {v0, p0, p1, v5}, Lyaj;-><init>(Lwnp;Lyah;I)V

    .line 148
    .line 149
    .line 150
    new-instance p0, Lxzz;

    .line 151
    .line 152
    invoke-direct {p0, v4, v0}, Lxzz;-><init>(Lycb;Lyah;)V

    .line 153
    .line 154
    .line 155
    invoke-static {v3, p0}, Lxku;->ab(Ljava/util/concurrent/Executor;Lxzq;)Ljava/util/concurrent/Executor;

    .line 156
    .line 157
    .line 158
    move-result-object p1

    .line 159
    invoke-interface {v4, p0, p1}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 160
    .line 161
    .line 162
    return-object p0
.end method
