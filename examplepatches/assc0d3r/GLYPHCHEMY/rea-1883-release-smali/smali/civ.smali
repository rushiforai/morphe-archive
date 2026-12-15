.class public final Lciv;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field a:I

.field final synthetic b:Lcjd;

.field final synthetic c:[I

.field final synthetic d:[Ljava/lang/String;

.field private synthetic e:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lcjd;[I[Ljava/lang/String;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lciv;->b:Lcjd;

    .line 2
    .line 3
    iput-object p2, p0, Lciv;->c:[I

    .line 4
    .line 5
    iput-object p3, p0, Lciv;->d:[Ljava/lang/String;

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
    check-cast p1, Ladhe;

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
    check-cast p0, Lciv;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lciv;->b(Ljava/lang/Object;)Ljava/lang/Object;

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
    sget-object v0, Lacwf;->a:Lacwf;

    .line 2
    .line 3
    iget v1, p0, Lciv;->a:I

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    const/4 v4, 0x0

    .line 8
    const/4 v5, 0x1

    .line 9
    if-eqz v1, :cond_2

    .line 10
    .line 11
    if-eq v1, v5, :cond_1

    .line 12
    .line 13
    if-ne v1, v3, :cond_0

    .line 14
    .line 15
    iget-object v1, p0, Lciv;->e:Ljava/lang/Object;

    .line 16
    .line 17
    check-cast v1, Ladhe;

    .line 18
    .line 19
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 20
    .line 21
    .line 22
    goto :goto_1

    .line 23
    :cond_0
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 24
    .line 25
    .line 26
    goto :goto_2

    .line 27
    :cond_1
    iget-object v1, p0, Lciv;->e:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast v1, Ladhe;

    .line 30
    .line 31
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_2
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    iget-object p1, p0, Lciv;->e:Ljava/lang/Object;

    .line 39
    .line 40
    move-object v1, p1

    .line 41
    check-cast v1, Ladhe;

    .line 42
    .line 43
    iget-object p1, p0, Lciv;->b:Lcjd;

    .line 44
    .line 45
    iget-object v6, p0, Lciv;->c:[I

    .line 46
    .line 47
    iget-object v7, p1, Lcjd;->c:Lchv;

    .line 48
    .line 49
    invoke-virtual {v7, v6}, Lchv;->a([I)Z

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-eqz v6, :cond_3

    .line 54
    .line 55
    iget-object p1, p1, Lcjd;->a:Lcig;

    .line 56
    .line 57
    iput-object v1, p0, Lciv;->e:Ljava/lang/Object;

    .line 58
    .line 59
    iput v5, p0, Lciv;->a:I

    .line 60
    .line 61
    invoke-static {p1, v4, p0}, Lcii;->j(Lcig;ZLacvx;)Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    if-eq p1, v0, :cond_4

    .line 66
    .line 67
    :goto_0
    iget-object v6, p0, Lciv;->b:Lcjd;

    .line 68
    .line 69
    check-cast p1, Lacwc;

    .line 70
    .line 71
    new-instance v7, Lbtr;

    .line 72
    .line 73
    const/4 v8, 0x4

    .line 74
    invoke-direct {v7, v6, v2, v8}, Lbtr;-><init>(Lcjd;Lacvx;I)V

    .line 75
    .line 76
    .line 77
    iput-object v1, p0, Lciv;->e:Ljava/lang/Object;

    .line 78
    .line 79
    iput v3, p0, Lciv;->a:I

    .line 80
    .line 81
    invoke-static {p1, v7, p0}, Lacyz;->j(Lacwc;Lacxw;Lacvx;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    if-eq p1, v0, :cond_4

    .line 86
    .line 87
    :cond_3
    :goto_1
    :try_start_1
    new-instance p1, Lacyx;

    .line 88
    .line 89
    invoke-direct {p1}, Ljava/lang/Object;-><init>()V

    .line 90
    .line 91
    .line 92
    iget-object v3, p0, Lciv;->b:Lcjd;

    .line 93
    .line 94
    iget-object v3, v3, Lcjd;->e:Llhc;

    .line 95
    .line 96
    new-instance v6, Lciu;

    .line 97
    .line 98
    iget-object v7, p0, Lciv;->d:[Ljava/lang/String;

    .line 99
    .line 100
    iget-object v8, p0, Lciv;->c:[I

    .line 101
    .line 102
    invoke-direct {v6, p1, v1, v7, v8}, Lciu;-><init>(Lacyx;Ladhe;[Ljava/lang/String;[I)V

    .line 103
    .line 104
    .line 105
    iput-object v2, p0, Lciv;->e:Ljava/lang/Object;

    .line 106
    .line 107
    const/4 p1, 0x3

    .line 108
    iput p1, p0, Lciv;->a:I

    .line 109
    .line 110
    invoke-virtual {v3, v6, p0}, Llhc;->t(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 111
    .line 112
    .line 113
    move-result-object p1

    .line 114
    if-ne p1, v0, :cond_5

    .line 115
    .line 116
    :cond_4
    return-object v0

    .line 117
    :cond_5
    :goto_2
    new-instance p1, Lactg;

    .line 118
    .line 119
    invoke-direct {p1}, Lactg;-><init>()V

    .line 120
    .line 121
    .line 122
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 123
    :catchall_0
    move-exception p1

    .line 124
    iget-object v0, p0, Lciv;->b:Lcjd;

    .line 125
    .line 126
    iget-object p0, p0, Lciv;->c:[I

    .line 127
    .line 128
    if-nez p0, :cond_6

    .line 129
    .line 130
    const-string v1, "tableIds"

    .line 131
    .line 132
    invoke-static {v1}, Lacyo;->i(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    :cond_6
    iget-object v0, v0, Lcjd;->c:Lchv;

    .line 136
    .line 137
    iget-object v1, v0, Lchv;->a:Ljava/util/concurrent/locks/ReentrantLock;

    .line 138
    .line 139
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->lock()V

    .line 140
    .line 141
    .line 142
    :try_start_2
    array-length v2, p0

    .line 143
    move v3, v4

    .line 144
    :goto_3
    if-ge v4, v2, :cond_8

    .line 145
    .line 146
    aget v6, p0, v4

    .line 147
    .line 148
    iget-object v7, v0, Lchv;->b:[J

    .line 149
    .line 150
    aget-wide v8, v7, v6

    .line 151
    .line 152
    const-wide/16 v10, -0x1

    .line 153
    .line 154
    add-long/2addr v10, v8

    .line 155
    aput-wide v10, v7, v6

    .line 156
    .line 157
    const-wide/16 v6, 0x1

    .line 158
    .line 159
    cmp-long v6, v8, v6

    .line 160
    .line 161
    if-nez v6, :cond_7

    .line 162
    .line 163
    iput-boolean v5, v0, Lchv;->d:Z

    .line 164
    .line 165
    move v3, v5

    .line 166
    :cond_7
    add-int/lit8 v4, v4, 0x1

    .line 167
    .line 168
    goto :goto_3

    .line 169
    :cond_8
    if-nez v3, :cond_9

    .line 170
    .line 171
    iget-boolean p0, v0, Lchv;->d:Z

    .line 172
    .line 173
    if-nez p0, :cond_9

    .line 174
    .line 175
    iget-boolean p0, v0, Lchv;->f:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 176
    .line 177
    :cond_9
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 178
    .line 179
    .line 180
    throw p1

    .line 181
    :catchall_1
    move-exception p0

    .line 182
    invoke-virtual {v1}, Ljava/util/concurrent/locks/ReentrantLock;->unlock()V

    .line 183
    .line 184
    .line 185
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    new-instance v0, Lciv;

    .line 2
    .line 3
    iget-object v1, p0, Lciv;->b:Lcjd;

    .line 4
    .line 5
    iget-object v2, p0, Lciv;->c:[I

    .line 6
    .line 7
    iget-object p0, p0, Lciv;->d:[Ljava/lang/String;

    .line 8
    .line 9
    invoke-direct {v0, v1, v2, p0, p2}, Lciv;-><init>(Lcjd;[I[Ljava/lang/String;Lacvx;)V

    .line 10
    .line 11
    .line 12
    iput-object p1, v0, Lciv;->e:Ljava/lang/Object;

    .line 13
    .line 14
    return-object v0
.end method
