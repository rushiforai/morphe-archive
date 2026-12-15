.class public final Ldct;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:Ljava/lang/Object;

.field d:I

.field final synthetic e:Lcvx;

.field final synthetic f:Ldbg;

.field final synthetic g:Llut;

.field private synthetic h:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcvx;Llut;Ldbg;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldct;->e:Lcvx;

    .line 2
    .line 3
    iput-object p2, p0, Ldct;->g:Llut;

    .line 4
    .line 5
    iput-object p3, p0, Ldct;->f:Ldbg;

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
    check-cast p0, Ldct;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ldct;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 12

    .line 1
    iget-object v0, p0, Ldct;->h:Ljava/lang/Object;

    .line 2
    .line 3
    check-cast v0, Ladci;

    .line 4
    .line 5
    sget-object v1, Lacwf;->a:Lacwf;

    .line 6
    .line 7
    iget v2, p0, Ldct;->d:I

    .line 8
    .line 9
    const/16 v3, -0x100

    .line 10
    .line 11
    const/4 v4, 0x0

    .line 12
    if-eqz v2, :cond_0

    .line 13
    .line 14
    iget-object v1, p0, Ldct;->c:Ljava/lang/Object;

    .line 15
    .line 16
    iget-object v2, p0, Ldct;->b:Ljava/lang/Object;

    .line 17
    .line 18
    iget-object v5, p0, Ldct;->a:Ljava/lang/Object;

    .line 19
    .line 20
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    new-instance v8, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 28
    .line 29
    invoke-direct {v8, v3}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 30
    .line 31
    .line 32
    iget-object p1, p0, Ldct;->e:Lcvx;

    .line 33
    .line 34
    invoke-virtual {p1}, Lcvx;->b()Lycb;

    .line 35
    .line 36
    .line 37
    move-result-object v9

    .line 38
    const-string p1, "startWork(...)"

    .line 39
    .line 40
    invoke-static {v9, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget-object v6, p0, Ldct;->g:Llut;

    .line 44
    .line 45
    iget-object v7, p0, Ldct;->f:Ldbg;

    .line 46
    .line 47
    new-instance v5, Ldcs;

    .line 48
    .line 49
    const/4 v10, 0x0

    .line 50
    const/4 v11, 0x0

    .line 51
    invoke-direct/range {v5 .. v11}, Ldcs;-><init>(Llut;Ldbg;Ljava/util/concurrent/atomic/AtomicInteger;Lycb;Lacvx;I)V

    .line 52
    .line 53
    .line 54
    const/4 p1, 0x3

    .line 55
    const/4 v2, 0x0

    .line 56
    invoke-static {v0, v4, v2, v5, p1}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    :try_start_1
    iput-object v4, p0, Ldct;->h:Ljava/lang/Object;

    .line 61
    .line 62
    iput-object v8, p0, Ldct;->a:Ljava/lang/Object;

    .line 63
    .line 64
    iput-object v9, p0, Ldct;->b:Ljava/lang/Object;

    .line 65
    .line 66
    iput-object p1, p0, Ldct;->c:Ljava/lang/Object;

    .line 67
    .line 68
    const/4 v0, 0x1

    .line 69
    iput v0, p0, Ldct;->d:I

    .line 70
    .line 71
    invoke-static {v9, p0}, Lbbc;->k(Lycb;Lacvx;)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0
    :try_end_1
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 75
    if-eq v0, v1, :cond_1

    .line 76
    .line 77
    move-object v1, p1

    .line 78
    move-object p1, v0

    .line 79
    move-object v5, v8

    .line 80
    move-object v2, v9

    .line 81
    :goto_0
    :try_start_2
    check-cast p1, Lbou;
    :try_end_2
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 82
    .line 83
    invoke-interface {v1, v4}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 84
    .line 85
    .line 86
    move-object v1, p1

    .line 87
    goto :goto_1

    .line 88
    :catchall_0
    move-exception v0

    .line 89
    goto :goto_2

    .line 90
    :catch_0
    move-exception v0

    .line 91
    move-object p1, v0

    .line 92
    goto :goto_3

    .line 93
    :cond_1
    :goto_1
    return-object v1

    .line 94
    :catchall_1
    move-exception v0

    .line 95
    move-object v1, p1

    .line 96
    :goto_2
    move-object p1, v0

    .line 97
    :try_start_3
    sget-object v0, Ldcy;->a:Ljava/lang/String;

    .line 98
    .line 99
    iget-object p0, p0, Ldct;->e:Lcvx;

    .line 100
    .line 101
    invoke-static {}, Lcvy;->b()V

    .line 102
    .line 103
    .line 104
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    throw p1

    .line 112
    :catch_1
    move-exception v0

    .line 113
    move-object v1, p1

    .line 114
    move-object p1, v0

    .line 115
    move-object v5, v8

    .line 116
    move-object v2, v9

    .line 117
    :goto_3
    sget-object v0, Ldcy;->a:Ljava/lang/String;

    .line 118
    .line 119
    iget-object p0, p0, Ldct;->e:Lcvx;

    .line 120
    .line 121
    invoke-static {}, Lcvy;->b()V

    .line 122
    .line 123
    .line 124
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    invoke-static {p0}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-object p0, v5

    .line 132
    check-cast p0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 133
    .line 134
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    invoke-interface {v2}, Lycb;->isCancelled()Z

    .line 139
    .line 140
    .line 141
    move-result v0

    .line 142
    if-eqz v0, :cond_2

    .line 143
    .line 144
    if-eq p0, v3, :cond_2

    .line 145
    .line 146
    new-instance p0, Ldcq;

    .line 147
    .line 148
    check-cast v5, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 149
    .line 150
    invoke-virtual {v5}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 151
    .line 152
    .line 153
    move-result p1

    .line 154
    invoke-direct {p0, p1}, Ldcq;-><init>(I)V

    .line 155
    .line 156
    .line 157
    throw p0

    .line 158
    :cond_2
    throw p1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 159
    :catchall_2
    move-exception v0

    .line 160
    move-object p0, v0

    .line 161
    invoke-interface {v1, v4}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 162
    .line 163
    .line 164
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Ldct;

    .line 2
    .line 3
    iget-object v1, p0, Ldct;->e:Lcvx;

    .line 4
    .line 5
    iget-object v2, p0, Ldct;->g:Llut;

    .line 6
    .line 7
    iget-object p0, p0, Ldct;->f:Ldbg;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Ldct;-><init>(Lcvx;Llut;Ldbg;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Ldct;->h:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
