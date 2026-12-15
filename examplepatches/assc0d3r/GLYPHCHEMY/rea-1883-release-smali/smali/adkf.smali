.class public final Ladkf;
.super Lacwo;
.source "PG"

# interfaces
.implements Ladhe;
.implements Lacwp;


# instance fields
.field public final a:Ladhe;

.field public final b:Lacwc;

.field private c:Lacwc;

.field private d:Lacvx;


# direct methods
.method public constructor <init>(Ladhe;Lacwc;)V
    .locals 2

    .line 1
    sget-object v0, Ladkc;->a:Ladkc;

    .line 2
    .line 3
    sget-object v1, Lacwd;->a:Lacwd;

    .line 4
    .line 5
    invoke-direct {p0, v0, v1}, Lacwo;-><init>(Lacvx;Lacwc;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Ladkf;->a:Ladhe;

    .line 9
    .line 10
    iput-object p2, p0, Ladkf;->b:Lacwc;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    const-string v0, "\n            Flow exception transparency is violated:\n                Previous \'emit\' call has thrown exception "

    .line 2
    .line 3
    :try_start_0
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {v1}, Lacyz;->D(Lacwc;)V

    .line 8
    .line 9
    .line 10
    iget-object v2, p0, Ladkf;->c:Lacwc;

    .line 11
    .line 12
    if-eq v2, v1, :cond_3

    .line 13
    .line 14
    instance-of v3, v2, Ladjz;

    .line 15
    .line 16
    if-nez v3, :cond_2

    .line 17
    .line 18
    iget-object v0, p0, Ladkf;->b:Lacwc;

    .line 19
    .line 20
    if-eq v1, v0, :cond_0

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    new-instance v3, Lkmx;

    .line 28
    .line 29
    const/16 v4, 0xd

    .line 30
    .line 31
    invoke-direct {v3, p0, v4}, Lkmx;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v1, v2, v3}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    check-cast v3, Ljava/lang/Number;

    .line 39
    .line 40
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    new-instance v4, Lfvq;

    .line 45
    .line 46
    const/16 v5, 0x9

    .line 47
    .line 48
    invoke-direct {v4, v5}, Lfvq;-><init>(I)V

    .line 49
    .line 50
    .line 51
    invoke-interface {v0, v2, v4}, Lacwc;->fold(Ljava/lang/Object;Lacxw;)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    check-cast v2, Ljava/lang/Number;

    .line 56
    .line 57
    invoke-virtual {v2}, Ljava/lang/Number;->intValue()I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-ne v3, v2, :cond_1

    .line 62
    .line 63
    :cond_0
    iput-object v1, p0, Ladkf;->c:Lacwc;

    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    new-instance p1, Ljava/lang/IllegalStateException;

    .line 67
    .line 68
    const-string v2, "Flow invariant is violated:\n\t\tFlow was collected in "

    .line 69
    .line 70
    const-string v3, ",\n\t\tbut emission happened in "

    .line 71
    .line 72
    const-string v4, ".\n\t\tPlease refer to \'flow\' documentation or use \'flowOn\' instead"

    .line 73
    .line 74
    invoke-static {v1, v0, v2, v3, v4}, La;->cg(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    invoke-direct {p1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    throw p1

    .line 82
    :cond_2
    check-cast v2, Ladjz;

    .line 83
    .line 84
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 85
    .line 86
    iget-object v2, v2, Ladjz;->a:Ljava/lang/Throwable;

    .line 87
    .line 88
    new-instance v3, Ljava/lang/StringBuilder;

    .line 89
    .line 90
    invoke-direct {v3, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    const-string v0, ", but then emission attempt of value \'"

    .line 97
    .line 98
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    const-string p1, "\' has been detected.\n                Emissions from \'catch\' blocks are prohibited in order to avoid unspecified behaviour, \'Flow.catch\' operator can be used instead.\n                For a more detailed explanation, please refer to Flow documentation.\n            "

    .line 105
    .line 106
    invoke-virtual {v3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 107
    .line 108
    .line 109
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p1

    .line 113
    invoke-static {p1}, Lacyo;->P(Ljava/lang/String;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    invoke-direct {v1, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 118
    .line 119
    .line 120
    throw v1

    .line 121
    :cond_3
    :goto_0
    iput-object p2, p0, Ladkf;->d:Lacvx;

    .line 122
    .line 123
    sget-object v0, Ladkh;->a:Lacxx;

    .line 124
    .line 125
    iget-object v1, p0, Ladkf;->a:Ladhe;

    .line 126
    .line 127
    const-string v2, "null cannot be cast to non-null type kotlinx.coroutines.flow.FlowCollector<kotlin.Any?>"

    .line 128
    .line 129
    if-nez v1, :cond_4

    .line 130
    .line 131
    invoke-static {v2}, Lacyo;->h(Ljava/lang/String;)V

    .line 132
    .line 133
    .line 134
    :cond_4
    invoke-interface {v0, v1, p1, p0}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p1

    .line 138
    sget-object v0, Lacwf;->a:Lacwf;

    .line 139
    .line 140
    invoke-static {p1, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    if-nez v0, :cond_5

    .line 145
    .line 146
    const/4 v0, 0x0

    .line 147
    iput-object v0, p0, Ladkf;->d:Lacvx;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 148
    .line 149
    :cond_5
    sget-object p0, Lacwf;->a:Lacwf;

    .line 150
    .line 151
    if-ne p1, p0, :cond_6

    .line 152
    .line 153
    if-nez p2, :cond_6

    .line 154
    .line 155
    const-string p2, "frame"

    .line 156
    .line 157
    invoke-static {p2}, Lacyo;->i(Ljava/lang/String;)V

    .line 158
    .line 159
    .line 160
    :cond_6
    if-eq p1, p0, :cond_7

    .line 161
    .line 162
    sget-object p1, Lactx;->a:Lactx;

    .line 163
    .line 164
    :cond_7
    return-object p1

    .line 165
    :catchall_0
    move-exception p1

    .line 166
    new-instance v0, Ladjz;

    .line 167
    .line 168
    invoke-interface {p2}, Lacvx;->dm()Lacwc;

    .line 169
    .line 170
    .line 171
    move-result-object p2

    .line 172
    invoke-direct {v0, p1, p2}, Ladjz;-><init>(Ljava/lang/Throwable;Lacwc;)V

    .line 173
    .line 174
    .line 175
    iput-object v0, p0, Ladkf;->c:Lacwc;

    .line 176
    .line 177
    throw p1
.end method

.method protected final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    invoke-static {p1}, Lactm;->a(Ljava/lang/Object;)Ljava/lang/Throwable;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    new-instance v1, Ladjz;

    .line 8
    .line 9
    invoke-virtual {p0}, Lacwo;->dm()Lacwc;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-direct {v1, v0, v2}, Ladjz;-><init>(Ljava/lang/Throwable;Lacwc;)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Ladkf;->c:Lacwc;

    .line 17
    .line 18
    :cond_0
    iget-object p0, p0, Ladkf;->d:Lacvx;

    .line 19
    .line 20
    if-eqz p0, :cond_1

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    :cond_1
    sget-object p0, Lacwf;->a:Lacwf;

    .line 26
    .line 27
    return-object p0
.end method

.method public final dm()Lacwc;
    .locals 0

    .line 1
    iget-object p0, p0, Ladkf;->c:Lacwc;

    .line 2
    .line 3
    if-nez p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lacwd;->a:Lacwd;

    .line 6
    .line 7
    :cond_0
    return-object p0
.end method

.method public final dn()Ljava/lang/StackTraceElement;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final do()Lacwp;
    .locals 1

    .line 1
    iget-object p0, p0, Ladkf;->d:Lacvx;

    .line 2
    .line 3
    instance-of v0, p0, Lacwp;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p0, Lacwp;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final e()V
    .locals 0

    .line 1
    invoke-super {p0}, Lacwo;->e()V

    .line 2
    .line 3
    .line 4
    return-void
.end method
