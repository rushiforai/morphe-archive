.class public Lacyz;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public constructor <init>([C)V
    .locals 0

    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public static A(Ladds;ZLaddv;)Ladcz;
    .locals 4

    .line 1
    instance-of v0, p0, Ladef;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Ladef;

    .line 6
    .line 7
    invoke-virtual {p0, p1, p2}, Ladef;->J(ZLaddv;)Ladcz;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-virtual {p2}, Laddv;->b()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    new-instance v1, Lsxd;

    .line 17
    .line 18
    const/16 v2, 0x8

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    invoke-direct {v1, p2, v2, v3}, Lsxd;-><init>(Ljava/lang/Object;I[[C)V

    .line 22
    .line 23
    .line 24
    invoke-interface {p0, v0, p1, v1}, Ladds;->jM(ZZLacxs;)Ladcz;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    :goto_0
    return-object p0
.end method

.method public static B(Lacwc;Ljava/util/concurrent/CancellationException;)V
    .locals 1

    .line 1
    sget-object v0, Ladds;->d:Lcin;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ladds;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-interface {p0, p1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public static C(Ladds;Ljava/lang/String;Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    invoke-static {p1, p2}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-interface {p0, p1}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static D(Lacwc;)V
    .locals 1

    .line 1
    sget-object v0, Ladds;->d:Lcin;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ladds;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-static {p0}, Lacyz;->E(Ladds;)V

    .line 12
    .line 13
    .line 14
    :cond_0
    return-void
.end method

.method public static E(Ladds;)V
    .locals 1

    .line 1
    invoke-interface {p0}, Ladds;->jO()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    invoke-interface {p0}, Ladds;->p()Ljava/util/concurrent/CancellationException;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    throw p0
.end method

.method public static a(Ljava/lang/Object;Ljava/lang/String;)V
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const-string p0, "null"

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 15
    .line 16
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 17
    .line 18
    .line 19
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 20
    .line 21
    .line 22
    const-string p0, " cannot be cast to "

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 28
    .line 29
    .line 30
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    new-instance p1, Ljava/lang/ClassCastException;

    .line 35
    .line 36
    invoke-direct {p1, p0}, Ljava/lang/ClassCastException;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    const-class p0, Lacyz;

    .line 40
    .line 41
    invoke-virtual {p0}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-static {p1, p0}, Lacyo;->l(Ljava/lang/Throwable;Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    throw p1
.end method

.method public static b(Ljava/lang/Object;I)Z
    .locals 3

    .line 1
    instance-of v0, p0, Lacte;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_18

    .line 5
    .line 6
    instance-of v0, p0, Lacym;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    check-cast p0, Lacym;

    .line 12
    .line 13
    invoke-interface {p0}, Lacym;->f()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    goto/16 :goto_0

    .line 18
    .line 19
    :cond_0
    instance-of v0, p0, Lacxh;

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    move p0, v1

    .line 24
    goto/16 :goto_0

    .line 25
    .line 26
    :cond_1
    instance-of v0, p0, Lacxs;

    .line 27
    .line 28
    if-eqz v0, :cond_2

    .line 29
    .line 30
    move p0, v2

    .line 31
    goto/16 :goto_0

    .line 32
    .line 33
    :cond_2
    instance-of v0, p0, Lacxw;

    .line 34
    .line 35
    if-eqz v0, :cond_3

    .line 36
    .line 37
    const/4 p0, 0x2

    .line 38
    goto/16 :goto_0

    .line 39
    .line 40
    :cond_3
    instance-of v0, p0, Lacxx;

    .line 41
    .line 42
    if-eqz v0, :cond_4

    .line 43
    .line 44
    const/4 p0, 0x3

    .line 45
    goto/16 :goto_0

    .line 46
    .line 47
    :cond_4
    instance-of v0, p0, Lacxy;

    .line 48
    .line 49
    if-eqz v0, :cond_5

    .line 50
    .line 51
    const/4 p0, 0x4

    .line 52
    goto/16 :goto_0

    .line 53
    .line 54
    :cond_5
    instance-of v0, p0, Lacxz;

    .line 55
    .line 56
    if-eqz v0, :cond_6

    .line 57
    .line 58
    const/4 p0, 0x5

    .line 59
    goto/16 :goto_0

    .line 60
    .line 61
    :cond_6
    instance-of v0, p0, Lacya;

    .line 62
    .line 63
    if-eqz v0, :cond_7

    .line 64
    .line 65
    const/4 p0, 0x6

    .line 66
    goto/16 :goto_0

    .line 67
    .line 68
    :cond_7
    instance-of v0, p0, Lacyb;

    .line 69
    .line 70
    if-eqz v0, :cond_8

    .line 71
    .line 72
    const/4 p0, 0x7

    .line 73
    goto/16 :goto_0

    .line 74
    .line 75
    :cond_8
    instance-of v0, p0, Lacyc;

    .line 76
    .line 77
    if-eqz v0, :cond_9

    .line 78
    .line 79
    const/16 p0, 0x8

    .line 80
    .line 81
    goto/16 :goto_0

    .line 82
    .line 83
    :cond_9
    instance-of v0, p0, Lacyd;

    .line 84
    .line 85
    if-eqz v0, :cond_a

    .line 86
    .line 87
    const/16 p0, 0x9

    .line 88
    .line 89
    goto/16 :goto_0

    .line 90
    .line 91
    :cond_a
    instance-of v0, p0, Lacxi;

    .line 92
    .line 93
    if-eqz v0, :cond_b

    .line 94
    .line 95
    const/16 p0, 0xa

    .line 96
    .line 97
    goto :goto_0

    .line 98
    :cond_b
    instance-of v0, p0, Lacxj;

    .line 99
    .line 100
    if-eqz v0, :cond_c

    .line 101
    .line 102
    const/16 p0, 0xb

    .line 103
    .line 104
    goto :goto_0

    .line 105
    :cond_c
    instance-of v0, p0, Lacxk;

    .line 106
    .line 107
    if-eqz v0, :cond_d

    .line 108
    .line 109
    const/16 p0, 0xc

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_d
    instance-of v0, p0, Lacxl;

    .line 113
    .line 114
    if-eqz v0, :cond_e

    .line 115
    .line 116
    const/16 p0, 0xd

    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_e
    instance-of v0, p0, Lacxm;

    .line 120
    .line 121
    if-eqz v0, :cond_f

    .line 122
    .line 123
    const/16 p0, 0xe

    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_f
    instance-of v0, p0, Lacxn;

    .line 127
    .line 128
    if-eqz v0, :cond_10

    .line 129
    .line 130
    const/16 p0, 0xf

    .line 131
    .line 132
    goto :goto_0

    .line 133
    :cond_10
    instance-of v0, p0, Lacxo;

    .line 134
    .line 135
    if-eqz v0, :cond_11

    .line 136
    .line 137
    const/16 p0, 0x10

    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_11
    instance-of v0, p0, Lacxp;

    .line 141
    .line 142
    if-eqz v0, :cond_12

    .line 143
    .line 144
    const/16 p0, 0x11

    .line 145
    .line 146
    goto :goto_0

    .line 147
    :cond_12
    instance-of v0, p0, Lacxq;

    .line 148
    .line 149
    if-eqz v0, :cond_13

    .line 150
    .line 151
    const/16 p0, 0x12

    .line 152
    .line 153
    goto :goto_0

    .line 154
    :cond_13
    instance-of v0, p0, Lacxr;

    .line 155
    .line 156
    if-eqz v0, :cond_14

    .line 157
    .line 158
    const/16 p0, 0x13

    .line 159
    .line 160
    goto :goto_0

    .line 161
    :cond_14
    instance-of v0, p0, Lacxt;

    .line 162
    .line 163
    if-eqz v0, :cond_15

    .line 164
    .line 165
    const/16 p0, 0x14

    .line 166
    .line 167
    goto :goto_0

    .line 168
    :cond_15
    instance-of v0, p0, Lacxu;

    .line 169
    .line 170
    if-eqz v0, :cond_16

    .line 171
    .line 172
    const/16 p0, 0x15

    .line 173
    .line 174
    goto :goto_0

    .line 175
    :cond_16
    instance-of p0, p0, Lacxv;

    .line 176
    .line 177
    if-eqz p0, :cond_17

    .line 178
    .line 179
    const/16 p0, 0x16

    .line 180
    .line 181
    goto :goto_0

    .line 182
    :cond_17
    const/4 p0, -0x1

    .line 183
    :goto_0
    if-ne p0, p1, :cond_18

    .line 184
    .line 185
    move v1, v2

    .line 186
    :cond_18
    return v1
.end method

.method public static c(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    instance-of v0, p0, Ljava/util/Map$Entry;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_1

    .line 5
    .line 6
    instance-of v0, p0, Lacza;

    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    instance-of p0, p0, Laczc;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    :cond_0
    move v1, v2

    .line 16
    :cond_1
    return v1
.end method

.method public static d(Ljava/lang/Object;I)V
    .locals 1

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-static {p0, p1}, Lacyz;->b(Ljava/lang/Object;I)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    const-string v0, "kotlin.jvm.functions.Function"

    .line 10
    .line 11
    invoke-static {p1, v0}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-static {p0, p1}, Lacyz;->a(Ljava/lang/Object;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public static e(I)I
    .locals 1

    .line 1
    and-int/lit8 v0, p0, 0x2

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    or-int/lit8 p0, p0, 0x40

    .line 6
    .line 7
    :cond_0
    return p0
.end method

.method public static f(C)Z
    .locals 1

    .line 1
    invoke-static {p0}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Ljava/lang/Character;->isSpaceChar(C)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-nez p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x1

    .line 16
    :goto_0
    return p0
.end method

.method public static g(CCZ)Z
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p2, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Ljava/lang/Character;->toUpperCase(C)C

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p1}, Ljava/lang/Character;->toUpperCase(C)C

    .line 12
    .line 13
    .line 14
    move-result p1

    .line 15
    if-eq p0, p1, :cond_1

    .line 16
    .line 17
    invoke-static {p0}, Ljava/lang/Character;->toLowerCase(C)C

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    invoke-static {p1}, Ljava/lang/Character;->toLowerCase(C)C

    .line 22
    .line 23
    .line 24
    move-result p1

    .line 25
    if-eq p0, p1, :cond_1

    .line 26
    .line 27
    :cond_0
    move v0, v1

    .line 28
    :cond_1
    return v0
.end method

.method public static h(Lacwc;Lacxw;)Ljava/lang/Object;
    .locals 5

    .line 1
    sget-object v0, Lacvy;->b:Lcin;

    .line 2
    .line 3
    invoke-interface {p0, v0}, Lacwc;->get(Lacwb;)Lacwa;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lacvy;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    sget-object v0, Ladfd;->a:Ljava/lang/ThreadLocal;

    .line 12
    .line 13
    invoke-static {}, Ladfd;->a()Laddd;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sget-object v1, Laddm;->a:Laddm;

    .line 18
    .line 19
    invoke-interface {p0, v0}, Lacwc;->plus(Lacwc;)Lacwc;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-static {v1, p0}, Ladce;->b(Ladci;Lacwc;)Lacwc;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    sget-object v0, Ladfd;->a:Ljava/lang/ThreadLocal;

    .line 29
    .line 30
    sget-object v0, Ladfd;->a:Ljava/lang/ThreadLocal;

    .line 31
    .line 32
    invoke-virtual {v0}, Ljava/lang/ThreadLocal;->get()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Laddd;

    .line 37
    .line 38
    sget-object v1, Laddm;->a:Laddm;

    .line 39
    .line 40
    invoke-static {v1, p0}, Ladce;->b(Ladci;Lacwc;)Lacwc;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    :goto_0
    new-instance v1, Ladbn;

    .line 45
    .line 46
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-direct {v1, p0, v2, v0}, Ladbn;-><init>(Lacwc;Ljava/lang/Thread;Laddd;)V

    .line 51
    .line 52
    .line 53
    const/4 p0, 0x1

    .line 54
    invoke-static {p0, p1, v1, v1}, Ladcl;->e(ILacxw;Ljava/lang/Object;Lacvx;)V

    .line 55
    .line 56
    .line 57
    iget-object p0, v1, Ladbn;->c:Laddd;

    .line 58
    .line 59
    const/4 p1, 0x0

    .line 60
    if-eqz p0, :cond_1

    .line 61
    .line 62
    invoke-virtual {p0, p1}, Laddd;->n(Z)V

    .line 63
    .line 64
    .line 65
    :cond_1
    :goto_1
    if-eqz p0, :cond_2

    .line 66
    .line 67
    :try_start_0
    invoke-virtual {p0}, Laddd;->k()J

    .line 68
    .line 69
    .line 70
    move-result-wide v2

    .line 71
    goto :goto_2

    .line 72
    :cond_2
    const-wide v2, 0x7fffffffffffffffL

    .line 73
    .line 74
    .line 75
    .line 76
    .line 77
    :goto_2
    invoke-virtual {v1}, Ladef;->w()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    const/4 v4, 0x0

    .line 82
    if-nez v0, :cond_4

    .line 83
    .line 84
    invoke-static {v1, v2, v3}, Ljava/util/concurrent/locks/LockSupport;->parkNanos(Ljava/lang/Object;J)V

    .line 85
    .line 86
    .line 87
    invoke-static {}, Ljava/lang/Thread;->interrupted()Z

    .line 88
    .line 89
    .line 90
    move-result v0

    .line 91
    if-eqz v0, :cond_3

    .line 92
    .line 93
    new-instance v0, Ljava/lang/InterruptedException;

    .line 94
    .line 95
    invoke-direct {v0}, Ljava/lang/InterruptedException;-><init>()V

    .line 96
    .line 97
    .line 98
    invoke-virtual {v1, v0, v4}, Ladef;->O(Ljava/lang/Object;Ladeq;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 99
    .line 100
    .line 101
    :cond_3
    goto :goto_1

    .line 102
    :cond_4
    iget-object p0, v1, Ladbn;->c:Laddd;

    .line 103
    .line 104
    if-eqz p0, :cond_5

    .line 105
    .line 106
    invoke-virtual {p0, p1}, Laddd;->l(Z)V

    .line 107
    .line 108
    .line 109
    :cond_5
    invoke-virtual {v1}, Ladef;->F()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    invoke-static {p0}, Ladeg;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    instance-of p1, p0, Ladca;

    .line 118
    .line 119
    if-eqz p1, :cond_6

    .line 120
    .line 121
    move-object v4, p0

    .line 122
    check-cast v4, Ladca;

    .line 123
    .line 124
    :cond_6
    if-nez v4, :cond_7

    .line 125
    .line 126
    return-object p0

    .line 127
    :cond_7
    iget-object p0, v4, Ladca;->b:Ljava/lang/Throwable;

    .line 128
    .line 129
    throw p0

    .line 130
    :catchall_0
    move-exception p0

    .line 131
    iget-object v0, v1, Ladbn;->c:Laddd;

    .line 132
    .line 133
    if-eqz v0, :cond_8

    .line 134
    .line 135
    invoke-virtual {v0, p1}, Laddd;->l(Z)V

    .line 136
    .line 137
    .line 138
    :cond_8
    throw p0
.end method

.method public static synthetic i(Lacxw;)Ljava/lang/Object;
    .locals 1

    .line 1
    sget-object v0, Lacwd;->a:Lacwd;

    .line 2
    .line 3
    invoke-static {v0, p0}, Lacyz;->h(Lacwc;Lacxw;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public static j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0, p0}, Ladce;->a(Lacwc;Lacwc;)Lacwc;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    invoke-static {p0}, Lacyz;->D(Lacwc;)V

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x1

    .line 13
    if-ne p0, v0, :cond_0

    .line 14
    .line 15
    new-instance v0, Ladmb;

    .line 16
    .line 17
    invoke-direct {v0, p0, p2}, Ladmb;-><init>(Lacwc;Lacvx;)V

    .line 18
    .line 19
    .line 20
    invoke-static {v0, v1, v0, p1}, Ladzx;->r(Ladmb;ZLjava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    goto :goto_1

    .line 25
    :cond_0
    sget-object v2, Lacvy;->b:Lcin;

    .line 26
    .line 27
    invoke-interface {p0, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    invoke-interface {v0, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    invoke-static {v3, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_1

    .line 40
    .line 41
    new-instance v0, Ladfi;

    .line 42
    .line 43
    invoke-direct {v0, p0, p2}, Ladfi;-><init>(Lacwc;Lacvx;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, v0, Ladbi;->a:Lacwc;

    .line 47
    .line 48
    const/4 v2, 0x0

    .line 49
    invoke-static {p0, v2}, Ladmg;->b(Lacwc;Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v2

    .line 53
    :try_start_0
    invoke-static {v0, v1, v0, p1}, Ladzx;->r(Ladmb;ZLjava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 54
    .line 55
    .line 56
    move-result-object p1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 57
    invoke-static {p0, v2}, Ladmg;->c(Lacwc;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    move-object p0, p1

    .line 61
    goto :goto_1

    .line 62
    :catchall_0
    move-exception p1

    .line 63
    invoke-static {p0, v2}, Ladmg;->c(Lacwc;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    throw p1

    .line 67
    :cond_1
    new-instance v0, Ladcu;

    .line 68
    .line 69
    invoke-direct {v0, p0, p2}, Ladcu;-><init>(Lacwc;Lacvx;)V

    .line 70
    .line 71
    .line 72
    invoke-static {p1, v0, v0}, Ladzx;->u(Lacxw;Ljava/lang/Object;Lacvx;)V

    .line 73
    .line 74
    .line 75
    iget-object p0, v0, Ladcu;->b:Ladbe;

    .line 76
    .line 77
    :goto_0
    iget p1, p0, Ladbe;->b:I

    .line 78
    .line 79
    if-eqz p1, :cond_3

    .line 80
    .line 81
    const/4 p0, 0x2

    .line 82
    if-ne p1, p0, :cond_2

    .line 83
    .line 84
    invoke-virtual {v0}, Ladef;->F()Ljava/lang/Object;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    invoke-static {p0}, Ladeg;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    instance-of p1, p0, Ladca;

    .line 93
    .line 94
    if-eqz p1, :cond_4

    .line 95
    .line 96
    check-cast p0, Ladca;

    .line 97
    .line 98
    iget-object p0, p0, Ladca;->b:Ljava/lang/Throwable;

    .line 99
    .line 100
    throw p0

    .line 101
    :cond_2
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 102
    .line 103
    const-string p1, "Already suspended"

    .line 104
    .line 105
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    throw p0

    .line 109
    :cond_3
    const/4 p1, 0x0

    .line 110
    invoke-virtual {p0, p1, v1}, Ladbe;->d(II)Z

    .line 111
    .line 112
    .line 113
    move-result p1

    .line 114
    if-eqz p1, :cond_6

    .line 115
    .line 116
    sget-object p0, Lacwf;->a:Lacwf;

    .line 117
    .line 118
    :cond_4
    :goto_1
    sget-object p1, Lacwf;->a:Lacwf;

    .line 119
    .line 120
    if-ne p0, p1, :cond_5

    .line 121
    .line 122
    if-nez p2, :cond_5

    .line 123
    .line 124
    const-string p1, "frame"

    .line 125
    .line 126
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    :cond_5
    return-object p0

    .line 130
    :cond_6
    goto :goto_0
.end method

.method public static k(Ladci;Lacwc;ILacxw;)Ladco;
    .locals 1

    .line 1
    invoke-static {p0, p1}, Ladce;->b(Ladci;Lacwc;)Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p1, 0x2

    .line 6
    if-ne p2, p1, :cond_0

    .line 7
    .line 8
    new-instance p1, Ladeh;

    .line 9
    .line 10
    invoke-direct {p1, p0, p3}, Ladeh;-><init>(Lacwc;Lacxw;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance p1, Ladcp;

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    invoke-direct {p1, p0, v0}, Ladcp;-><init>(Lacwc;Z)V

    .line 18
    .line 19
    .line 20
    :goto_0
    invoke-static {p2, p3, p1, p1}, Ladcl;->e(ILacxw;Ljava/lang/Object;Lacvx;)V

    .line 21
    .line 22
    .line 23
    return-object p1
.end method

.method public static l(Ladci;Lacwc;ILacxw;)Ladds;
    .locals 1

    .line 1
    invoke-static {p0, p1}, Ladce;->b(Ladci;Lacwc;)Lacwc;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const/4 p1, 0x2

    .line 6
    if-ne p2, p1, :cond_0

    .line 7
    .line 8
    new-instance p1, Ladei;

    .line 9
    .line 10
    invoke-direct {p1, p0, p3}, Ladei;-><init>(Lacwc;Lacxw;)V

    .line 11
    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance p1, Ladez;

    .line 15
    .line 16
    const/4 v0, 0x1

    .line 17
    invoke-direct {p1, p0, v0}, Ladez;-><init>(Lacwc;Z)V

    .line 18
    .line 19
    .line 20
    :goto_0
    invoke-static {p2, p3, p1, p1}, Ladcl;->e(ILacxw;Ljava/lang/Object;Lacvx;)V

    .line 21
    .line 22
    .line 23
    return-object p1
.end method

.method public static synthetic m(Ladci;Lacwc;ILacxw;I)Ladco;
    .locals 1

    .line 1
    and-int/lit8 v0, p4, 0x1

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p1, Lacwd;->a:Lacwd;

    .line 6
    .line 7
    :cond_0
    and-int/lit8 p4, p4, 0x2

    .line 8
    .line 9
    if-eqz p4, :cond_1

    .line 10
    .line 11
    const/4 p2, 0x1

    .line 12
    :cond_1
    invoke-static {p0, p1, p2, p3}, Lacyz;->k(Ladci;Lacwc;ILacxw;)Ladco;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static synthetic n(Ladci;Lacwc;ILacxw;I)Ladds;
    .locals 1

    .line 1
    and-int/lit8 v0, p4, 0x1

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p1, Lacwd;->a:Lacwd;

    .line 6
    .line 7
    :cond_0
    and-int/lit8 p4, p4, 0x2

    .line 8
    .line 9
    if-eqz p4, :cond_1

    .line 10
    .line 11
    const/4 p2, 0x1

    .line 12
    :cond_1
    invoke-static {p0, p1, p2, p3}, Lacyz;->l(Ladci;Lacwc;ILacxw;)Ladds;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public static synthetic o(Lacxw;)Ljava/lang/Object;
    .locals 1

    .line 1
    sget-object v0, Lacwd;->a:Lacwd;

    .line 2
    .line 3
    invoke-static {v0, p0}, Lacyz;->h(Lacwc;Lacxw;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public static p(Ladco;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Ladkt;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Ladkt;-><init>(Ladds;)V

    .line 4
    .line 5
    .line 6
    new-instance v1, Lrml;

    .line 7
    .line 8
    const/16 v2, 0x9

    .line 9
    .line 10
    invoke-direct {v1, v0, p0, v2}, Lrml;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-interface {p0, v1}, Ladco;->z(Lacxs;)V

    .line 14
    .line 15
    .line 16
    return-object v0
.end method

.method public static q(Lycb;Lacvx;)Ljava/lang/Object;
    .locals 4

    .line 1
    :try_start_0
    invoke-interface {p0}, Lycb;->isDone()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, La;->F(Ljava/util/concurrent/Future;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0
    :try_end_0
    .catch Ljava/util/concurrent/ExecutionException; {:try_start_0 .. :try_end_0} :catch_0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    new-instance v0, Ladbs;

    .line 13
    .line 14
    invoke-static {p1}, Lzws;->D(Lacvx;)Lacvx;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    const/4 v2, 0x1

    .line 19
    invoke-direct {v0, v1, v2}, Ladbs;-><init>(Lacvx;I)V

    .line 20
    .line 21
    .line 22
    invoke-virtual {v0}, Ladbs;->A()V

    .line 23
    .line 24
    .line 25
    new-instance v1, Ldcg;

    .line 26
    .line 27
    const/4 v2, 0x3

    .line 28
    const/4 v3, 0x0

    .line 29
    invoke-direct {v1, p0, v0, v2, v3}, Ldcg;-><init>(Lycb;Ladbr;I[B)V

    .line 30
    .line 31
    .line 32
    sget-object v2, Lyav;->a:Lyav;

    .line 33
    .line 34
    invoke-interface {p0, v1, v2}, Lycb;->b(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)V

    .line 35
    .line 36
    .line 37
    new-instance v1, Ladkv;

    .line 38
    .line 39
    const/4 v2, 0x0

    .line 40
    invoke-direct {v1, p0, v2}, Ladkv;-><init>(Ljava/lang/Object;I)V

    .line 41
    .line 42
    .line 43
    invoke-interface {v0, v1}, Ladbr;->f(Lacxs;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Ladbs;->n()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    sget-object v0, Lacwf;->a:Lacwf;

    .line 51
    .line 52
    if-ne p0, v0, :cond_1

    .line 53
    .line 54
    if-nez p1, :cond_1

    .line 55
    .line 56
    const-string p1, "frame"

    .line 57
    .line 58
    invoke-static {p1}, Lacyo;->i(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    :cond_1
    :goto_0
    return-object p0

    .line 62
    :catch_0
    move-exception p0

    .line 63
    invoke-static {p0}, Lacyz;->r(Ljava/util/concurrent/ExecutionException;)Ljava/lang/Throwable;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    throw p0
.end method

.method public static r(Ljava/util/concurrent/ExecutionException;)Ljava/lang/Throwable;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljava/util/concurrent/ExecutionException;->getCause()Ljava/lang/Throwable;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 6
    .line 7
    .line 8
    return-object p0
.end method

.method public static s(Ladci;Lacwc;ILacxw;)Lycb;
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    if-eq p2, v0, :cond_0

    .line 3
    .line 4
    invoke-static {p0, p1}, Ladce;->b(Ladci;Lacwc;)Lacwc;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    new-instance p1, Ladku;

    .line 9
    .line 10
    invoke-direct {p1, p0}, Ladku;-><init>(Lacwc;)V

    .line 11
    .line 12
    .line 13
    invoke-static {p2, p3, p1, p1}, Ladcl;->e(ILacxw;Ljava/lang/Object;Lacvx;)V

    .line 14
    .line 15
    .line 16
    iget-object p0, p1, Ladku;->b:Ladkt;

    .line 17
    .line 18
    return-object p0

    .line 19
    :cond_0
    invoke-static {v0}, Ladcl;->d(I)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    invoke-static {v0}, Ladcl;->d(I)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 27
    .line 28
    const-string p2, " start is not supported"

    .line 29
    .line 30
    invoke-virtual {p0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    throw p1
.end method

.method public static synthetic t(Ladci;ILacxw;I)Lycb;
    .locals 1

    .line 1
    and-int/lit8 v0, p3, 0x1

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lacwd;->a:Lacwd;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    :goto_0
    and-int/lit8 p3, p3, 0x2

    .line 10
    .line 11
    if-eqz p3, :cond_1

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    :cond_1
    invoke-static {p0, v0, p1, p2}, Lacyz;->s(Ladci;Lacwc;ILacxw;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public static synthetic u(Ladkb;Lacwc;II)Ladhd;
    .locals 1

    .line 1
    and-int/lit8 v0, p3, 0x1

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object p1, Lacwd;->a:Lacwd;

    .line 6
    .line 7
    :cond_0
    and-int/lit8 v0, p3, 0x2

    .line 8
    .line 9
    if-eqz v0, :cond_1

    .line 10
    .line 11
    const/4 v0, -0x3

    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const/4 v0, 0x0

    .line 14
    :goto_0
    and-int/lit8 p3, p3, 0x4

    .line 15
    .line 16
    if-eqz p3, :cond_2

    .line 17
    .line 18
    const/4 p2, 0x1

    .line 19
    :cond_2
    invoke-interface {p0, p1, v0, p2}, Ladkb;->jR(Lacwc;II)Ladhd;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public static v(Ladji;Ljava/lang/Object;)V
    .locals 1

    .line 1
    iget-object v0, p0, Ladji;->a:Ljava/lang/Object;

    .line 2
    .line 3
    if-ne v0, p1, :cond_0

    .line 4
    .line 5
    return-void

    .line 6
    :cond_0
    throw p0
.end method

.method public static w(Ladhe;[Ladhd;Lacxh;Lacxx;Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    new-instance v0, Ladjy;

    .line 2
    .line 3
    const/4 v5, 0x0

    .line 4
    move-object v4, p0

    .line 5
    move-object v1, p1

    .line 6
    move-object v2, p2

    .line 7
    move-object v3, p3

    .line 8
    invoke-direct/range {v0 .. v5}, Ladjy;-><init>([Ladhd;Lacxh;Lacxx;Ladhe;Lacvx;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Ladka;

    .line 12
    .line 13
    invoke-interface {p4}, Lacvx;->dm()Lacwc;

    .line 14
    .line 15
    .line 16
    move-result-object p1

    .line 17
    invoke-direct {p0, p1, p4}, Ladmb;-><init>(Lacwc;Lacvx;)V

    .line 18
    .line 19
    .line 20
    const/4 p1, 0x1

    .line 21
    invoke-static {p0, p1, p0, v0}, Ladzx;->r(Ladmb;ZLjava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    sget-object p1, Lacwf;->a:Lacwf;

    .line 26
    .line 27
    if-ne p0, p1, :cond_0

    .line 28
    .line 29
    if-nez p4, :cond_0

    .line 30
    .line 31
    const-string p2, "frame"

    .line 32
    .line 33
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    if-eq p0, p1, :cond_1

    .line 37
    .line 38
    sget-object p0, Lactx;->a:Lactx;

    .line 39
    .line 40
    :cond_1
    return-object p0
.end method

.method public static synthetic x(IILacxs;I)Ladgf;
    .locals 3

    .line 1
    and-int/lit8 v0, p3, 0x4

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 p2, 0x0

    .line 6
    :cond_0
    and-int/lit8 v0, p3, 0x1

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    const/4 v2, 0x1

    .line 10
    if-ne v2, v0, :cond_1

    .line 11
    .line 12
    move p0, v1

    .line 13
    :cond_1
    const/4 v0, 0x2

    .line 14
    and-int/2addr p3, v0

    .line 15
    if-eqz p3, :cond_2

    .line 16
    .line 17
    move p1, v2

    .line 18
    :cond_2
    const/4 p3, -0x2

    .line 19
    if-eq p0, p3, :cond_9

    .line 20
    .line 21
    const/4 p3, -0x1

    .line 22
    if-eq p0, p3, :cond_7

    .line 23
    .line 24
    if-eqz p0, :cond_5

    .line 25
    .line 26
    const p3, 0x7fffffff

    .line 27
    .line 28
    .line 29
    if-eq p0, p3, :cond_4

    .line 30
    .line 31
    if-ne p1, v2, :cond_3

    .line 32
    .line 33
    new-instance p1, Ladgb;

    .line 34
    .line 35
    invoke-direct {p1, p0, p2}, Ladgb;-><init>(ILacxs;)V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :cond_3
    new-instance p3, Ladgn;

    .line 40
    .line 41
    invoke-direct {p3, p0, p1, p2}, Ladgn;-><init>(IILacxs;)V

    .line 42
    .line 43
    .line 44
    move-object p1, p3

    .line 45
    goto :goto_1

    .line 46
    :cond_4
    new-instance p1, Ladgb;

    .line 47
    .line 48
    invoke-direct {p1, p3, p2}, Ladgb;-><init>(ILacxs;)V

    .line 49
    .line 50
    .line 51
    goto :goto_1

    .line 52
    :cond_5
    if-ne p1, v2, :cond_6

    .line 53
    .line 54
    new-instance p1, Ladgb;

    .line 55
    .line 56
    invoke-direct {p1, v1, p2}, Ladgb;-><init>(ILacxs;)V

    .line 57
    .line 58
    .line 59
    goto :goto_1

    .line 60
    :cond_6
    new-instance p0, Ladgn;

    .line 61
    .line 62
    invoke-direct {p0, v2, p1, p2}, Ladgn;-><init>(IILacxs;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_7
    if-ne p1, v2, :cond_8

    .line 67
    .line 68
    new-instance p1, Ladgn;

    .line 69
    .line 70
    invoke-direct {p1, v2, v0, p2}, Ladgn;-><init>(IILacxs;)V

    .line 71
    .line 72
    .line 73
    goto :goto_1

    .line 74
    :cond_8
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 75
    .line 76
    const-string p1, "CONFLATED capacity cannot be used with non-default onBufferOverflow"

    .line 77
    .line 78
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p0

    .line 82
    :cond_9
    if-ne p1, v2, :cond_a

    .line 83
    .line 84
    new-instance p1, Ladgb;

    .line 85
    .line 86
    sget p0, Ladge;->a:I

    .line 87
    .line 88
    invoke-direct {p1, p0, p2}, Ladgb;-><init>(ILacxs;)V

    .line 89
    .line 90
    .line 91
    goto :goto_1

    .line 92
    :cond_a
    new-instance p0, Ladgn;

    .line 93
    .line 94
    invoke-direct {p0, v2, p1, p2}, Ladgn;-><init>(IILacxs;)V

    .line 95
    .line 96
    .line 97
    :goto_0
    move-object p1, p0

    .line 98
    :goto_1
    return-object p1
.end method

.method public static synthetic y(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_0

    .line 6
    .line 7
    const-string p0, "null"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const-string p0, "DROP_OLDEST"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const-string p0, "SUSPEND"

    .line 14
    .line 15
    :goto_0
    return-object p0
.end method

.method public static synthetic z(Ljava/lang/Object;)I
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, -0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p0, Laddy;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_1
    instance-of v0, p0, Laddo;

    .line 12
    .line 13
    if-eqz v0, :cond_2

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_2
    instance-of p0, p0, Ladca;

    .line 18
    .line 19
    if-eqz p0, :cond_3

    .line 20
    .line 21
    const/4 p0, 0x2

    .line 22
    goto :goto_0

    .line 23
    :cond_3
    const/4 p0, -0x2

    .line 24
    :goto_0
    return p0
.end method
