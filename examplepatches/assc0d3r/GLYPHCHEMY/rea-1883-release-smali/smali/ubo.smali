.class public final Lubo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lubx;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lvki;

.field private final c:Ljava/util/concurrent/Executor;

.field private final d:Ltxg;

.field private final e:Lvow;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lvki;Lvow;Ljava/util/concurrent/Executor;Ltxg;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lubo;->a:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lubo;->b:Lvki;

    .line 7
    .line 8
    iput-object p3, p0, Lubo;->e:Lvow;

    .line 9
    .line 10
    iput-object p4, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    iput-object p5, p0, Lubo;->d:Ltxg;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a()Lycb;
    .locals 2

    .line 1
    new-instance v0, Lubl;

    .line 2
    .line 3
    const/16 v1, 0xe

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iget-object p0, p0, Lubo;->e:Lvow;

    .line 11
    .line 12
    invoke-virtual {p0, v0, v1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final b(Lubd;I)Lycb;
    .locals 6

    .line 1
    iget v0, p1, Lubd;->d:I

    .line 2
    .line 3
    if-gt p2, v0, :cond_2

    .line 4
    .line 5
    invoke-static {p2}, Lubd;->a(I)Lubd;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Lubd;->ordinal()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    const-class v2, Ljava/io/IOException;

    .line 14
    .line 15
    const/4 v3, 0x7

    .line 16
    const/4 v4, 0x1

    .line 17
    if-eq v1, v4, :cond_1

    .line 18
    .line 19
    const/4 v4, 0x2

    .line 20
    if-eq v1, v4, :cond_0

    .line 21
    .line 22
    new-instance v1, Ljava/lang/UnsupportedOperationException;

    .line 23
    .line 24
    invoke-virtual {v0}, Lubd;->name()Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    new-instance v2, Ljava/lang/StringBuilder;

    .line 29
    .line 30
    const-string v4, "Upgrade to version "

    .line 31
    .line 32
    invoke-direct {v2, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    const-string v0, "not supported!"

    .line 39
    .line 40
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    invoke-direct {v1, v0}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-static {v1}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    goto :goto_0

    .line 55
    :cond_0
    iget-object v0, p0, Lubo;->e:Lvow;

    .line 56
    .line 57
    new-instance v1, Luam;

    .line 58
    .line 59
    const/16 v4, 0x13

    .line 60
    .line 61
    invoke-direct {v1, p0, v4}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 62
    .line 63
    .line 64
    iget-object v4, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 65
    .line 66
    invoke-virtual {v0, v1, v4}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 67
    .line 68
    .line 69
    move-result-object v0

    .line 70
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    new-instance v1, Lubl;

    .line 75
    .line 76
    const/16 v5, 0xc

    .line 77
    .line 78
    invoke-direct {v1, v5}, Lubl;-><init>(I)V

    .line 79
    .line 80
    .line 81
    invoke-virtual {v0, v1, v4}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 82
    .line 83
    .line 84
    move-result-object v0

    .line 85
    new-instance v1, Lubl;

    .line 86
    .line 87
    const/16 v5, 0xd

    .line 88
    .line 89
    invoke-direct {v1, v5}, Lubl;-><init>(I)V

    .line 90
    .line 91
    .line 92
    invoke-virtual {v0, v2, v1, v4}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 93
    .line 94
    .line 95
    move-result-object v0

    .line 96
    goto :goto_0

    .line 97
    :cond_1
    iget-object v0, p0, Lubo;->e:Lvow;

    .line 98
    .line 99
    new-instance v1, Lubq;

    .line 100
    .line 101
    invoke-direct {v1, p0, v4}, Lubq;-><init>(Ljava/lang/Object;I)V

    .line 102
    .line 103
    .line 104
    iget-object v4, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 105
    .line 106
    invoke-virtual {v0, v1, v4}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 107
    .line 108
    .line 109
    move-result-object v0

    .line 110
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    new-instance v1, Lubl;

    .line 115
    .line 116
    const/16 v5, 0xf

    .line 117
    .line 118
    invoke-direct {v1, v5}, Lubl;-><init>(I)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0, v1, v4}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    new-instance v1, Lubl;

    .line 126
    .line 127
    invoke-direct {v1, v3}, Lubl;-><init>(I)V

    .line 128
    .line 129
    .line 130
    invoke-virtual {v0, v2, v1, v4}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 131
    .line 132
    .line 133
    move-result-object v0

    .line 134
    :goto_0
    new-instance v1, Lgae;

    .line 135
    .line 136
    invoke-direct {v1, p0, p2, p1, v3}, Lgae;-><init>(Lubo;ILubd;I)V

    .line 137
    .line 138
    .line 139
    iget-object p0, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 140
    .line 141
    invoke-static {v0, v1, p0}, Lwcs;->I(Lycb;Lyah;Ljava/util/concurrent/Executor;)Lycb;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    goto :goto_1

    .line 146
    :cond_2
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 147
    .line 148
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    :goto_1
    return-object p0
.end method

.method public final c()Lycb;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    new-instance v1, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicReference;-><init>(Ljava/lang/Object;)V

    .line 9
    .line 10
    .line 11
    new-instance v1, Ltci;

    .line 12
    .line 13
    const/16 v2, 0xc

    .line 14
    .line 15
    invoke-direct {v1, p0, v0, v2}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    iget-object v2, p0, Lubo;->e:Lvow;

    .line 19
    .line 20
    iget-object p0, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 21
    .line 22
    invoke-virtual {v2, v1, p0}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 23
    .line 24
    .line 25
    move-result-object v1

    .line 26
    new-instance v2, Luam;

    .line 27
    .line 28
    const/16 v3, 0x14

    .line 29
    .line 30
    invoke-direct {v2, v0, v3}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 31
    .line 32
    .line 33
    invoke-static {v1, v2, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    return-object p0
.end method

.method public final d()Lycb;
    .locals 7

    .line 1
    iget-object v0, p0, Lubo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {v0}, Lvki;->ap(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x2

    .line 8
    if-eqz v1, :cond_2

    .line 9
    .line 10
    iget-object v1, p0, Lubo;->d:Ltxg;

    .line 11
    .line 12
    invoke-interface {v1}, Ltxg;->z()V

    .line 13
    .line 14
    .line 15
    invoke-static {v2}, Lubd;->a(I)Lubd;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-static {v0}, Lvki;->as(Landroid/content/Context;)Lubd;

    .line 20
    .line 21
    .line 22
    move-result-object v3

    .line 23
    iget v4, v1, Lubd;->d:I

    .line 24
    .line 25
    iget v5, v3, Lubd;->d:I

    .line 26
    .line 27
    if-ne v4, v5, :cond_0

    .line 28
    .line 29
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 30
    .line 31
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0

    .line 36
    :cond_0
    const/4 v6, 0x1

    .line 37
    if-ge v4, v5, :cond_1

    .line 38
    .line 39
    const/4 p0, 0x3

    .line 40
    new-array p0, p0, [Ljava/lang/Object;

    .line 41
    .line 42
    const-string v4, "ProtoDataStoreSharedFilesMetadata"

    .line 43
    .line 44
    const/4 v5, 0x0

    .line 45
    aput-object v4, p0, v5

    .line 46
    .line 47
    aput-object v3, p0, v6

    .line 48
    .line 49
    aput-object v1, p0, v2

    .line 50
    .line 51
    const-string v2, "%s Cannot migrate back from value %s to %s. Clear everything!"

    .line 52
    .line 53
    invoke-static {v2, p0}, Lucy;->d(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    new-instance p0, Ljava/lang/Exception;

    .line 57
    .line 58
    invoke-virtual {v3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object v3

    .line 66
    new-instance v4, Ljava/lang/StringBuilder;

    .line 67
    .line 68
    const-string v5, "Downgraded file key from "

    .line 69
    .line 70
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 74
    .line 75
    .line 76
    const-string v2, " to "

    .line 77
    .line 78
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 82
    .line 83
    .line 84
    const/16 v2, 0x2e

    .line 85
    .line 86
    invoke-virtual {v4, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v2

    .line 93
    invoke-direct {p0, v2}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    invoke-static {v0, v1}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 97
    .line 98
    .line 99
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 100
    .line 101
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    goto :goto_0

    .line 106
    :cond_1
    add-int/2addr v5, v6

    .line 107
    invoke-virtual {p0, v1, v5}, Lubo;->b(Lubd;I)Lycb;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    invoke-static {v0}, Luds;->d(Lycb;)Luds;

    .line 112
    .line 113
    .line 114
    move-result-object v0

    .line 115
    new-instance v2, Luba;

    .line 116
    .line 117
    const/16 v3, 0xa

    .line 118
    .line 119
    const/4 v4, 0x0

    .line 120
    invoke-direct {v2, p0, v1, v3, v4}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 121
    .line 122
    .line 123
    iget-object v3, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 124
    .line 125
    const-class v5, Ljava/lang/Exception;

    .line 126
    .line 127
    invoke-virtual {v0, v5, v2, v3}, Luds;->c(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 128
    .line 129
    .line 130
    move-result-object v0

    .line 131
    new-instance v2, Luba;

    .line 132
    .line 133
    const/16 v5, 0xb

    .line 134
    .line 135
    invoke-direct {v2, p0, v1, v5, v4}, Luba;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 136
    .line 137
    .line 138
    invoke-virtual {v0, v2, v3}, Luds;->g(Lyah;Ljava/util/concurrent/Executor;)Luds;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    goto :goto_0

    .line 143
    :cond_2
    sget v1, Lucy;->a:I

    .line 144
    .line 145
    invoke-static {v0}, Lvki;->ar(Landroid/content/Context;)V

    .line 146
    .line 147
    .line 148
    iget-object p0, p0, Lubo;->d:Ltxg;

    .line 149
    .line 150
    invoke-interface {p0}, Ltxg;->z()V

    .line 151
    .line 152
    .line 153
    invoke-static {v2}, Lubd;->a(I)Lubd;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    invoke-static {v0, p0}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 158
    .line 159
    .line 160
    sget-object p0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 161
    .line 162
    invoke-static {p0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    :goto_0
    return-object p0
.end method

.method public final e(Ltya;)Lycb;
    .locals 2

    .line 1
    new-instance v0, Lxev;

    .line 2
    .line 3
    invoke-direct {v0, p1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0, v0}, Lubo;->f(Lxaf;)Lycb;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    new-instance v0, Luam;

    .line 11
    .line 12
    const/16 v1, 0x11

    .line 13
    .line 14
    invoke-direct {v0, p1, v1}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 15
    .line 16
    .line 17
    sget-object p1, Lyav;->a:Lyav;

    .line 18
    .line 19
    invoke-static {p0, v0, p1}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    return-object p0
.end method

.method public final f(Lxaf;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lubo;->e:Lvow;

    .line 2
    .line 3
    invoke-virtual {v0}, Lvow;->d()Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    new-instance v1, Ltci;

    .line 8
    .line 9
    const/16 v2, 0xa

    .line 10
    .line 11
    invoke-direct {v1, p0, p1, v2}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    sget-object p0, Lyav;->a:Lyav;

    .line 15
    .line 16
    invoke-static {v0, v1, p0}, Lwcs;->H(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    return-object p0
.end method

.method public final g(Ltya;)Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Lubo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lvki;->S(Ltya;Landroid/content/Context;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance v0, Luam;

    .line 8
    .line 9
    const/16 v1, 0x12

    .line 10
    .line 11
    invoke-direct {v0, p1, v1}, Luam;-><init>(Ljava/lang/Object;I)V

    .line 12
    .line 13
    .line 14
    iget-object p1, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 15
    .line 16
    iget-object p0, p0, Lubo;->e:Lvow;

    .line 17
    .line 18
    invoke-virtual {p0, v0, p1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    new-instance v0, Lubl;

    .line 27
    .line 28
    const/16 v1, 0xa

    .line 29
    .line 30
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p0, v0, p1}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    new-instance v0, Lubl;

    .line 38
    .line 39
    const/16 v1, 0xb

    .line 40
    .line 41
    invoke-direct {v0, v1}, Lubl;-><init>(I)V

    .line 42
    .line 43
    .line 44
    const-class v1, Ljava/io/IOException;

    .line 45
    .line 46
    invoke-virtual {p0, v1, v0, p1}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0
.end method

.method public final h(Ltya;Ltyb;)Lycb;
    .locals 3

    .line 1
    iget-object v0, p0, Lubo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p1, v0}, Lvki;->S(Ltya;Landroid/content/Context;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    new-instance v0, Ltci;

    .line 8
    .line 9
    const/16 v1, 0xb

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-direct {v0, p1, p2, v1, v2}, Ltci;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 13
    .line 14
    .line 15
    iget-object p1, p0, Lubo;->c:Ljava/util/concurrent/Executor;

    .line 16
    .line 17
    iget-object p0, p0, Lubo;->e:Lvow;

    .line 18
    .line 19
    invoke-virtual {p0, v0, p1}, Lvow;->a(Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    invoke-static {p0}, Luds;->d(Lycb;)Luds;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    new-instance p2, Lubl;

    .line 28
    .line 29
    const/16 v0, 0x8

    .line 30
    .line 31
    invoke-direct {p2, v0}, Lubl;-><init>(I)V

    .line 32
    .line 33
    .line 34
    invoke-virtual {p0, p2, p1}, Luds;->e(Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    new-instance p2, Lubl;

    .line 39
    .line 40
    const/16 v0, 0x9

    .line 41
    .line 42
    invoke-direct {p2, v0}, Lubl;-><init>(I)V

    .line 43
    .line 44
    .line 45
    const-class v0, Ljava/io/IOException;

    .line 46
    .line 47
    invoke-virtual {p0, v0, p2, p1}, Luds;->a(Ljava/lang/Class;Lwqz;Ljava/util/concurrent/Executor;)Luds;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0
.end method

.method public final i(Lubd;)V
    .locals 2

    .line 1
    iget-object p0, p0, Lubo;->a:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lvki;->as(Landroid/content/Context;)Lubd;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget v0, v0, Lubd;->d:I

    .line 8
    .line 9
    iget v1, p1, Lubd;->d:I

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    invoke-static {p0, p1}, Lvki;->aq(Landroid/content/Context;Lubd;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-nez p0, :cond_0

    .line 18
    .line 19
    const-string p0, "Failed to commit migration version to disk. Fail to set target version to "

    .line 20
    .line 21
    const/16 v0, 0x2e

    .line 22
    .line 23
    invoke-static {v0, p1, p0}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-static {p0}, Lucy;->a(Ljava/lang/String;)V

    .line 28
    .line 29
    .line 30
    new-instance p0, Ljava/lang/Exception;

    .line 31
    .line 32
    const-string v1, "Fail to set target version "

    .line 33
    .line 34
    invoke-static {v0, p1, v1}, Ldkc;->e(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    invoke-direct {p0, p1}, Ljava/lang/Exception;-><init>(Ljava/lang/String;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method
