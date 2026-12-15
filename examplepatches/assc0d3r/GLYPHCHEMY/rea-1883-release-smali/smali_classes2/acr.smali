.class public final Lacr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/lang/AutoCloseable;


# instance fields
.field public final a:Ljava/util/concurrent/CopyOnWriteArrayList;

.field private final b:Ladci;


# direct methods
.method public constructor <init>(Lcsv;Ljava/lang/String;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iget-object v0, p1, Lcsv;->b:Ljava/lang/Object;

    .line 5
    .line 6
    check-cast v0, Lzpm;

    .line 7
    .line 8
    iget-object v0, v0, Lzpm;->b:Ljava/lang/Object;

    .line 9
    .line 10
    iget-object v1, p1, Lcsv;->a:Ljava/lang/Object;

    .line 11
    .line 12
    new-instance v2, Ladfb;

    .line 13
    .line 14
    invoke-direct {v2, v1}, Laddu;-><init>(Ladds;)V

    .line 15
    .line 16
    .line 17
    check-cast v0, Lacvs;

    .line 18
    .line 19
    invoke-virtual {v0, v2}, Lacvs;->plus(Lacwc;)Lacwc;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Ladcl;->g(Lacwc;)Ladci;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iput-object v0, p0, Lacr;->b:Ladci;

    .line 28
    .line 29
    new-instance v1, Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 30
    .line 31
    invoke-direct {v1}, Ljava/util/concurrent/CopyOnWriteArrayList;-><init>()V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lacr;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 35
    .line 36
    new-instance v1, Laeq;

    .line 37
    .line 38
    const/4 v5, 0x0

    .line 39
    const/4 v6, 0x1

    .line 40
    move-object v4, p0

    .line 41
    move-object v2, p1

    .line 42
    move-object v3, p2

    .line 43
    invoke-direct/range {v1 .. v6}, Laeq;-><init>(Lcsv;Ljava/lang/String;Lacr;Lacvx;I)V

    .line 44
    .line 45
    .line 46
    const/4 p0, 0x3

    .line 47
    const/4 p1, 0x0

    .line 48
    const/4 p2, 0x0

    .line 49
    invoke-static {v0, p1, p2, v1, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 50
    .line 51
    .line 52
    return-void
.end method


# virtual methods
.method public final a(JLadco;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p4, Lacp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lacp;

    .line 7
    .line 8
    iget v1, v0, Lacp;->f:I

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
    iput v1, v0, Lacp;->f:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lacp;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Lacp;-><init>(Lacr;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p4, v0, Lacp;->d:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lacp;->f:I

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    if-eqz v2, :cond_2

    .line 33
    .line 34
    if-ne v2, v3, :cond_1

    .line 35
    .line 36
    iget-wide p1, v0, Lacp;->a:J

    .line 37
    .line 38
    iget-object p1, v0, Lacp;->c:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object p1, v0, Lacp;->g:Ladby;

    .line 41
    .line 42
    iget-object p2, v0, Lacp;->b:Ljava/lang/Object;

    .line 43
    .line 44
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    goto :goto_1

    .line 48
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 49
    .line 50
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 51
    .line 52
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 53
    .line 54
    .line 55
    throw p0

    .line 56
    :cond_2
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    new-instance p4, Ladby;

    .line 60
    .line 61
    invoke-direct {p4}, Ladby;-><init>()V

    .line 62
    .line 63
    .line 64
    iget-object v2, p0, Lacr;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 65
    .line 66
    invoke-virtual {v2, p4}, Ljava/util/concurrent/CopyOnWriteArrayList;->add(Ljava/lang/Object;)Z

    .line 67
    .line 68
    .line 69
    new-instance v2, Ladnk;

    .line 70
    .line 71
    invoke-interface {v0}, Lacvx;->dm()Lacwc;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    invoke-direct {v2, v4}, Ladnk;-><init>(Lacwc;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p4}, Ladef;->U()Ladng;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    new-instance v5, Ljdo;

    .line 83
    .line 84
    const/4 v6, 0x0

    .line 85
    invoke-direct {v5, v6, v3, v6}, Ljdo;-><init>(Lacvx;I[B)V

    .line 86
    .line 87
    .line 88
    invoke-virtual {v2, v4, v5}, Ladnk;->h(Ladng;Lacxw;)V

    .line 89
    .line 90
    .line 91
    invoke-interface {p3}, Ladco;->jQ()Lzzx;

    .line 92
    .line 93
    .line 94
    move-result-object p3

    .line 95
    new-instance v4, Lacq;

    .line 96
    .line 97
    invoke-direct {v4, v6, v3, v6}, Lacq;-><init>(Lacvx;I[B)V

    .line 98
    .line 99
    .line 100
    invoke-virtual {v2, p3, v4}, Ladnk;->i(Lzzx;Lacxs;)V

    .line 101
    .line 102
    .line 103
    new-instance p3, Lacq;

    .line 104
    .line 105
    const/4 v4, 0x0

    .line 106
    invoke-direct {p3, v6, v4}, Lacq;-><init>(Lacvx;I)V

    .line 107
    .line 108
    .line 109
    invoke-static {p1, p2}, Lacyo;->aR(J)J

    .line 110
    .line 111
    .line 112
    move-result-wide v4

    .line 113
    new-instance v7, Ladnf;

    .line 114
    .line 115
    invoke-direct {v7, v4, v5}, Ladnf;-><init>(J)V

    .line 116
    .line 117
    .line 118
    new-instance v4, Lzzx;

    .line 119
    .line 120
    sget-object v5, Ladne;->a:Ladne;

    .line 121
    .line 122
    const/4 v8, 0x3

    .line 123
    invoke-static {v5, v8}, Lacyz;->d(Ljava/lang/Object;I)V

    .line 124
    .line 125
    .line 126
    invoke-direct {v4, v7, v5}, Lzzx;-><init>(Ljava/lang/Object;Lacxx;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {v2, v4, p3}, Ladnk;->i(Lzzx;Lacxs;)V

    .line 130
    .line 131
    .line 132
    iput-object v6, v0, Lacp;->b:Ljava/lang/Object;

    .line 133
    .line 134
    iput-object p4, v0, Lacp;->g:Ladby;

    .line 135
    .line 136
    iput-object v6, v0, Lacp;->c:Ljava/lang/Object;

    .line 137
    .line 138
    iput-wide p1, v0, Lacp;->a:J

    .line 139
    .line 140
    iput v3, v0, Lacp;->f:I

    .line 141
    .line 142
    invoke-static {v2, v0}, Ladnk;->c(Ladnk;Lacvx;)Ljava/lang/Object;

    .line 143
    .line 144
    .line 145
    move-result-object p1

    .line 146
    if-eq p1, v1, :cond_3

    .line 147
    .line 148
    move-object v9, p4

    .line 149
    move-object p4, p1

    .line 150
    move-object p1, v9

    .line 151
    :goto_1
    move-object v1, p4

    .line 152
    check-cast v1, Ljava/lang/Boolean;

    .line 153
    .line 154
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 155
    .line 156
    .line 157
    iget-object p0, p0, Lacr;->a:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 158
    .line 159
    invoke-virtual {p0, p1}, Ljava/util/concurrent/CopyOnWriteArrayList;->remove(Ljava/lang/Object;)Z

    .line 160
    .line 161
    .line 162
    :cond_3
    return-object v1
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object p0, p0, Lacr;->b:Ladci;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    invoke-static {p0, v0}, Ladcl;->i(Ladci;Ljava/util/concurrent/CancellationException;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method
