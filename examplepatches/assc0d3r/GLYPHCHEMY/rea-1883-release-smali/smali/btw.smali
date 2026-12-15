.class final Lbtw;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lbua;

.field final synthetic c:Lacxw;

.field final synthetic d:Lair;

.field private synthetic e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbua;Lacxw;Lair;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbtw;->b:Lbua;

    .line 2
    .line 3
    iput-object p2, p0, Lbtw;->c:Lacxw;

    .line 4
    .line 5
    iput-object p3, p0, Lbtw;->d:Lair;

    .line 6
    .line 7
    const/4 p1, 0x2

    .line 8
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Lbtw;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lbtw;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 8

    .line 1
    iget-object v0, p0, Lbtw;->e:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ladci;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Lbtw;->a:I

    .line 8
    .line 9
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    if-nez v2, :cond_4

    .line 13
    .line 14
    new-instance v4, Ladby;

    .line 15
    .line 16
    invoke-direct {v4}, Ladby;-><init>()V

    .line 17
    .line 18
    .line 19
    iget-object p1, p0, Lbtw;->b:Lbua;

    .line 20
    .line 21
    iget-object v3, p0, Lbtw;->c:Lacxw;

    .line 22
    .line 23
    iget-object v7, p0, Lbtw;->d:Lair;

    .line 24
    .line 25
    iget-object v2, p1, Lbua;->i:Llhc;

    .line 26
    .line 27
    invoke-virtual {v2}, Llhc;->v()Lbut;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    instance-of v5, v2, Lbsi;

    .line 32
    .line 33
    if-eqz v5, :cond_0

    .line 34
    .line 35
    new-instance v5, Lbum;

    .line 36
    .line 37
    check-cast v2, Lbsi;

    .line 38
    .line 39
    iget v2, v2, Lbut;->c:I

    .line 40
    .line 41
    invoke-direct {v5, v2}, Lbut;-><init>(I)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move-object v5, v2

    .line 46
    :goto_0
    new-instance v2, Lvet;

    .line 47
    .line 48
    invoke-interface {v0}, Ladci;->jF()Lacwc;

    .line 49
    .line 50
    .line 51
    move-result-object v6

    .line 52
    invoke-direct/range {v2 .. v7}, Lvet;-><init>(Lacxw;Ladby;Lbut;Lacwc;Lair;)V

    .line 53
    .line 54
    .line 55
    iget-object p1, p1, Lbua;->h:Lbwv;

    .line 56
    .line 57
    iget-object v0, p1, Lbwv;->a:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-interface {v0, v2}, Ladgf;->j(Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    instance-of v2, v0, Ladgh;

    .line 64
    .line 65
    if-eqz v2, :cond_2

    .line 66
    .line 67
    invoke-static {v0}, Ladgj;->b(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    if-nez p0, :cond_1

    .line 72
    .line 73
    new-instance p0, Ladgm;

    .line 74
    .line 75
    const-string p1, "Channel was closed normally"

    .line 76
    .line 77
    invoke-direct {p0, p1}, Ladgm;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    throw p0

    .line 81
    :cond_1
    throw p0

    .line 82
    :cond_2
    instance-of v0, v0, Ladgi;

    .line 83
    .line 84
    if-nez v0, :cond_5

    .line 85
    .line 86
    iget-object v0, p1, Lbwv;->c:Ljava/lang/Object;

    .line 87
    .line 88
    check-cast v0, Llhc;

    .line 89
    .line 90
    iget-object v0, v0, Llhc;->a:Ljava/lang/Object;

    .line 91
    .line 92
    check-cast v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 93
    .line 94
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicInteger;->getAndIncrement()I

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    const/4 v2, 0x1

    .line 99
    const/4 v3, 0x0

    .line 100
    if-nez v0, :cond_3

    .line 101
    .line 102
    iget-object v0, p1, Lbwv;->d:Ljava/lang/Object;

    .line 103
    .line 104
    new-instance v5, Lsys;

    .line 105
    .line 106
    invoke-direct {v5, p1, v3, v2}, Lsys;-><init>(Lbwv;Lacvx;I)V

    .line 107
    .line 108
    .line 109
    const/4 p1, 0x3

    .line 110
    const/4 v6, 0x0

    .line 111
    invoke-static {v0, v3, v6, v5, p1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 112
    .line 113
    .line 114
    :cond_3
    iput-object v3, p0, Lbtw;->e:Ljava/lang/Object;

    .line 115
    .line 116
    iput v2, p0, Lbtw;->a:I

    .line 117
    .line 118
    invoke-virtual {v4, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    if-ne p1, v1, :cond_4

    .line 123
    .line 124
    move-object p1, v1

    .line 125
    :cond_4
    return-object p1

    .line 126
    :cond_5
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 127
    .line 128
    const-string p1, "Check failed."

    .line 129
    .line 130
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lbtw;

    .line 2
    .line 3
    iget-object v1, p0, Lbtw;->b:Lbua;

    .line 4
    .line 5
    iget-object v2, p0, Lbtw;->c:Lacxw;

    .line 6
    .line 7
    iget-object p0, p0, Lbtw;->d:Lair;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Lbtw;-><init>(Lbua;Lacxw;Lair;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Lbtw;->e:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
