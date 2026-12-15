.class public final Lqur;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lqup;

.field public b:J

.field public c:Z

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public f:Ljava/lang/String;

.field public g:Ljava/lang/String;

.field public h:B

.field private i:Z

.field private j:I

.field private k:I

.field private l:Z

.field private m:Z

.field private n:J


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


# virtual methods
.method public final a()Lqus;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-byte v1, v0, Lqur;->h:B

    .line 4
    .line 5
    const/4 v2, -0x1

    .line 6
    if-ne v1, v2, :cond_0

    .line 7
    .line 8
    iget-object v1, v0, Lqur;->a:Lqup;

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    new-instance v1, Lqus;

    .line 13
    .line 14
    move-object v2, v1

    .line 15
    iget-object v1, v0, Lqur;->a:Lqup;

    .line 16
    .line 17
    move-object v4, v2

    .line 18
    iget-wide v2, v0, Lqur;->b:J

    .line 19
    .line 20
    move-object v5, v4

    .line 21
    iget-boolean v4, v0, Lqur;->c:Z

    .line 22
    .line 23
    move-object v6, v5

    .line 24
    iget-boolean v5, v0, Lqur;->i:Z

    .line 25
    .line 26
    move-object v7, v6

    .line 27
    iget v6, v0, Lqur;->j:I

    .line 28
    .line 29
    move-object v8, v7

    .line 30
    iget v7, v0, Lqur;->k:I

    .line 31
    .line 32
    move-object v9, v8

    .line 33
    iget-boolean v8, v0, Lqur;->l:Z

    .line 34
    .line 35
    move-object v10, v9

    .line 36
    iget-boolean v9, v0, Lqur;->m:Z

    .line 37
    .line 38
    move-object v12, v10

    .line 39
    iget-wide v10, v0, Lqur;->n:J

    .line 40
    .line 41
    move-object v13, v12

    .line 42
    iget-object v12, v0, Lqur;->d:Ljava/lang/String;

    .line 43
    .line 44
    move-object v14, v13

    .line 45
    iget-object v13, v0, Lqur;->e:Ljava/lang/String;

    .line 46
    .line 47
    move-object v15, v14

    .line 48
    iget-object v14, v0, Lqur;->f:Ljava/lang/String;

    .line 49
    .line 50
    move-object/from16 v16, v15

    .line 51
    .line 52
    iget-object v15, v0, Lqur;->g:Ljava/lang/String;

    .line 53
    .line 54
    move-object/from16 v0, v16

    .line 55
    .line 56
    invoke-direct/range {v0 .. v15}, Lqus;-><init>(Lqup;JZZIIZZJLjava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    return-object v0

    .line 60
    :cond_0
    new-instance v1, Ljava/lang/StringBuilder;

    .line 61
    .line 62
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 63
    .line 64
    .line 65
    iget-object v2, v0, Lqur;->a:Lqup;

    .line 66
    .line 67
    if-nez v2, :cond_1

    .line 68
    .line 69
    const-string v2, " reason"

    .line 70
    .line 71
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 72
    .line 73
    .line 74
    :cond_1
    iget-byte v2, v0, Lqur;->h:B

    .line 75
    .line 76
    and-int/lit8 v2, v2, 0x1

    .line 77
    .line 78
    if-nez v2, :cond_2

    .line 79
    .line 80
    const-string v2, " timestamp"

    .line 81
    .line 82
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 83
    .line 84
    .line 85
    :cond_2
    iget-byte v2, v0, Lqur;->h:B

    .line 86
    .line 87
    and-int/lit8 v2, v2, 0x2

    .line 88
    .line 89
    if-nez v2, :cond_3

    .line 90
    .line 91
    const-string v2, " isFullFetch"

    .line 92
    .line 93
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 94
    .line 95
    .line 96
    :cond_3
    iget-byte v2, v0, Lqur;->h:B

    .line 97
    .line 98
    and-int/lit8 v2, v2, 0x4

    .line 99
    .line 100
    if-nez v2, :cond_4

    .line 101
    .line 102
    const-string v2, " success"

    .line 103
    .line 104
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    :cond_4
    iget-byte v2, v0, Lqur;->h:B

    .line 108
    .line 109
    and-int/lit8 v2, v2, 0x8

    .line 110
    .line 111
    if-nez v2, :cond_5

    .line 112
    .line 113
    const-string v2, " fetchedFlagsCount"

    .line 114
    .line 115
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 116
    .line 117
    .line 118
    :cond_5
    iget-byte v2, v0, Lqur;->h:B

    .line 119
    .line 120
    and-int/lit8 v2, v2, 0x10

    .line 121
    .line 122
    if-nez v2, :cond_6

    .line 123
    .line 124
    const-string v2, " deletedFlagsCount"

    .line 125
    .line 126
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 127
    .line 128
    .line 129
    :cond_6
    iget-byte v2, v0, Lqur;->h:B

    .line 130
    .line 131
    and-int/lit8 v2, v2, 0x20

    .line 132
    .line 133
    if-nez v2, :cond_7

    .line 134
    .line 135
    const-string v2, " isEmpty"

    .line 136
    .line 137
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 138
    .line 139
    .line 140
    :cond_7
    iget-byte v2, v0, Lqur;->h:B

    .line 141
    .line 142
    and-int/lit8 v2, v2, 0x40

    .line 143
    .line 144
    if-nez v2, :cond_8

    .line 145
    .line 146
    const-string v2, " isDelta"

    .line 147
    .line 148
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    :cond_8
    iget-byte v0, v0, Lqur;->h:B

    .line 152
    .line 153
    and-int/lit16 v0, v0, 0x80

    .line 154
    .line 155
    if-nez v0, :cond_9

    .line 156
    .line 157
    const-string v0, " totalTime"

    .line 158
    .line 159
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 160
    .line 161
    .line 162
    :cond_9
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 163
    .line 164
    invoke-virtual {v1}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v1

    .line 168
    const-string v2, "Missing required properties:"

    .line 169
    .line 170
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 171
    .line 172
    .line 173
    move-result-object v1

    .line 174
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    throw v0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    iput p1, p0, Lqur;->k:I

    .line 2
    .line 3
    iget-byte p1, p0, Lqur;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x10

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lqur;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final c(I)V
    .locals 0

    .line 1
    iput p1, p0, Lqur;->j:I

    .line 2
    .line 3
    iget-byte p1, p0, Lqur;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x8

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lqur;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final d(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lqur;->m:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lqur;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x40

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lqur;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final e(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lqur;->l:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lqur;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x20

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lqur;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final f(Z)V
    .locals 0

    .line 1
    iput-boolean p1, p0, Lqur;->i:Z

    .line 2
    .line 3
    iget-byte p1, p0, Lqur;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, 0x4

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lqur;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final g(J)V
    .locals 0

    .line 1
    iput-wide p1, p0, Lqur;->n:J

    .line 2
    .line 3
    iget-byte p1, p0, Lqur;->h:B

    .line 4
    .line 5
    or-int/lit8 p1, p1, -0x80

    .line 6
    .line 7
    int-to-byte p1, p1

    .line 8
    iput-byte p1, p0, Lqur;->h:B

    .line 9
    .line 10
    return-void
.end method

.method public final h(Lmeh;)V
    .locals 1

    .line 1
    sget-object v0, Lqus;->a:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/String;

    .line 8
    .line 9
    iput-object v0, p0, Lqur;->f:Ljava/lang/String;

    .line 10
    .line 11
    if-nez p1, :cond_0

    .line 12
    .line 13
    const/4 p1, 0x1

    .line 14
    invoke-virtual {p0, p1}, Lqur;->e(Z)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/4 v0, 0x0

    .line 19
    invoke-virtual {p0, v0}, Lqur;->e(Z)V

    .line 20
    .line 21
    .line 22
    iget-boolean v0, p1, Lmeh;->f:Z

    .line 23
    .line 24
    invoke-virtual {p0, v0}, Lqur;->d(Z)V

    .line 25
    .line 26
    .line 27
    iget-object p1, p1, Lmeh;->c:Ljava/lang/String;

    .line 28
    .line 29
    iput-object p1, p0, Lqur;->g:Ljava/lang/String;

    .line 30
    .line 31
    :goto_0
    return-void
.end method
