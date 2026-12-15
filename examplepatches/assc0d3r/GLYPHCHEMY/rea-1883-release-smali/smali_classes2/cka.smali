.class public final Lcka;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field private synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lacvx;Lacxs;I)V
    .locals 0

    .line 1
    iput p3, p0, Lcka;->$cid:I

    .line 2
    .line 3
    iput-object p2, p0, Lcka;->b:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p2, 0x2

    .line 6
    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lacvx;Lacxs;I[B)V
    .locals 0

    .line 10
    iput p3, p0, Lcka;->$cid:I

    iput-object p2, p0, Lcka;->b:Ljava/lang/Object;

    const/4 p2, 0x2

    invoke-direct {p0, p2, p1}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lacxs;Lacvx;I)V
    .locals 0

    .line 11
    iput p3, p0, Lcka;->$cid:I

    iput-object p1, p0, Lcka;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lacxw;Lacvx;I)V
    .locals 0

    .line 12
    iput p3, p0, Lcka;->$cid:I

    iput-object p1, p0, Lcka;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ladgp;Lacvx;I)V
    .locals 0

    .line 13
    iput p3, p0, Lcka;->$cid:I

    iput-object p1, p0, Lcka;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ladhe;Lacvx;I)V
    .locals 0

    .line 14
    iput p3, p0, Lcka;->$cid:I

    iput-object p1, p0, Lcka;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Ladjp;Lacvx;I)V
    .locals 0

    .line 15
    iput p3, p0, Lcka;->$cid:I

    iput-object p1, p0, Lcka;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lcka;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_4

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_3

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    check-cast p2, Lacvx;

    .line 21
    .line 22
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    sget-object p1, Lactx;->a:Lactx;

    .line 27
    .line 28
    check-cast p0, Lcka;

    .line 29
    .line 30
    invoke-virtual {p0, p1}, Lcka;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    check-cast p1, Ladhe;

    .line 36
    .line 37
    check-cast p2, Lacvx;

    .line 38
    .line 39
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    sget-object p1, Lactx;->a:Lactx;

    .line 44
    .line 45
    check-cast p0, Lcka;

    .line 46
    .line 47
    invoke-virtual {p0, p1}, Lcka;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    goto :goto_0

    .line 52
    :cond_1
    check-cast p1, [B

    .line 53
    .line 54
    check-cast p2, Lacvx;

    .line 55
    .line 56
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    sget-object p1, Lactx;->a:Lactx;

    .line 61
    .line 62
    check-cast p0, Lcka;

    .line 63
    .line 64
    invoke-virtual {p0, p1}, Lcka;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    goto :goto_0

    .line 69
    :cond_2
    check-cast p1, Ladci;

    .line 70
    .line 71
    check-cast p2, Lacvx;

    .line 72
    .line 73
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 74
    .line 75
    .line 76
    move-result-object p0

    .line 77
    sget-object p1, Lactx;->a:Lactx;

    .line 78
    .line 79
    check-cast p0, Lcka;

    .line 80
    .line 81
    invoke-virtual {p0, p1}, Lcka;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    goto :goto_0

    .line 86
    :cond_3
    check-cast p1, Lcji;

    .line 87
    .line 88
    check-cast p2, Lacvx;

    .line 89
    .line 90
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    sget-object p1, Lactx;->a:Lactx;

    .line 95
    .line 96
    check-cast p0, Lcka;

    .line 97
    .line 98
    invoke-virtual {p0, p1}, Lcka;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    goto :goto_0

    .line 103
    :cond_4
    check-cast p1, Ladci;

    .line 104
    .line 105
    check-cast p2, Lacvx;

    .line 106
    .line 107
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    sget-object p1, Lactx;->a:Lactx;

    .line 112
    .line 113
    check-cast p0, Lcka;

    .line 114
    .line 115
    invoke-virtual {p0, p1}, Lcka;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    goto :goto_0

    .line 120
    :cond_5
    check-cast p1, Lcji;

    .line 121
    .line 122
    check-cast p2, Lacvx;

    .line 123
    .line 124
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    sget-object p1, Lactx;->a:Lactx;

    .line 129
    .line 130
    check-cast p0, Lcka;

    .line 131
    .line 132
    invoke-virtual {p0, p1}, Lcka;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget v0, p0, Lcka;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_a

    .line 5
    .line 6
    if-eq v0, v1, :cond_8

    .line 7
    .line 8
    const/4 v2, 0x2

    .line 9
    if-eq v0, v2, :cond_7

    .line 10
    .line 11
    const/4 v2, 0x3

    .line 12
    if-eq v0, v2, :cond_5

    .line 13
    .line 14
    const/4 v2, 0x4

    .line 15
    if-eq v0, v2, :cond_3

    .line 16
    .line 17
    const/4 v2, 0x5

    .line 18
    if-eq v0, v2, :cond_1

    .line 19
    .line 20
    sget-object v0, Lacwf;->a:Lacwf;

    .line 21
    .line 22
    iget v2, p0, Lcka;->a:I

    .line 23
    .line 24
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    if-nez v2, :cond_0

    .line 28
    .line 29
    iget-object p1, p0, Lcka;->c:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object v2, p0, Lcka;->b:Ljava/lang/Object;

    .line 32
    .line 33
    iput v1, p0, Lcka;->a:I

    .line 34
    .line 35
    invoke-interface {v2, p1, p0}, Ladhe;->a(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    if-eq p0, v0, :cond_b

    .line 40
    .line 41
    :cond_0
    sget-object p1, Lactx;->a:Lactx;

    .line 42
    .line 43
    return-object p1

    .line 44
    :cond_1
    sget-object v0, Lacwf;->a:Lacwf;

    .line 45
    .line 46
    iget v2, p0, Lcka;->a:I

    .line 47
    .line 48
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    if-nez v2, :cond_2

    .line 52
    .line 53
    iget-object p1, p0, Lcka;->c:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p1, Ladhe;

    .line 56
    .line 57
    iget-object v2, p0, Lcka;->b:Ljava/lang/Object;

    .line 58
    .line 59
    iput v1, p0, Lcka;->a:I

    .line 60
    .line 61
    check-cast v2, Ladjp;

    .line 62
    .line 63
    invoke-virtual {v2, p1, p0}, Ladjp;->g(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    if-eq p0, v0, :cond_b

    .line 68
    .line 69
    :cond_2
    sget-object p1, Lactx;->a:Lactx;

    .line 70
    .line 71
    return-object p1

    .line 72
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 73
    .line 74
    iget v2, p0, Lcka;->a:I

    .line 75
    .line 76
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    if-nez v2, :cond_4

    .line 80
    .line 81
    iget-object p1, p0, Lcka;->c:Ljava/lang/Object;

    .line 82
    .line 83
    check-cast p1, [B

    .line 84
    .line 85
    array-length v2, p1

    .line 86
    if-eqz v2, :cond_4

    .line 87
    .line 88
    iget-object v2, p0, Lcka;->b:Ljava/lang/Object;

    .line 89
    .line 90
    iput v1, p0, Lcka;->a:I

    .line 91
    .line 92
    check-cast v2, Ladgg;

    .line 93
    .line 94
    invoke-virtual {v2, p1, p0}, Ladgg;->h(Ljava/lang/Object;Lacvx;)Ljava/lang/Object;

    .line 95
    .line 96
    .line 97
    move-result-object p0

    .line 98
    if-eq p0, v0, :cond_b

    .line 99
    .line 100
    :cond_4
    sget-object p1, Lactx;->a:Lactx;

    .line 101
    .line 102
    goto :goto_1

    .line 103
    :cond_5
    sget-object v0, Lacwf;->a:Lacwf;

    .line 104
    .line 105
    iget v2, p0, Lcka;->a:I

    .line 106
    .line 107
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 108
    .line 109
    .line 110
    if-nez v2, :cond_6

    .line 111
    .line 112
    iget-object p1, p0, Lcka;->c:Ljava/lang/Object;

    .line 113
    .line 114
    check-cast p1, Ladci;

    .line 115
    .line 116
    iget-object v2, p0, Lcka;->b:Ljava/lang/Object;

    .line 117
    .line 118
    iput v1, p0, Lcka;->a:I

    .line 119
    .line 120
    invoke-interface {v2, p1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    move-result-object p0

    .line 124
    if-eq p0, v0, :cond_b

    .line 125
    .line 126
    :cond_6
    sget-object p1, Lactx;->a:Lactx;

    .line 127
    .line 128
    goto :goto_1

    .line 129
    :cond_7
    sget-object v0, Lacwf;->a:Lacwf;

    .line 130
    .line 131
    iget v2, p0, Lcka;->a:I

    .line 132
    .line 133
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 134
    .line 135
    .line 136
    if-nez v2, :cond_c

    .line 137
    .line 138
    iget-object p1, p0, Lcka;->c:Ljava/lang/Object;

    .line 139
    .line 140
    check-cast p1, Lcji;

    .line 141
    .line 142
    iget-object p1, p0, Lcka;->b:Ljava/lang/Object;

    .line 143
    .line 144
    iput v1, p0, Lcka;->a:I

    .line 145
    .line 146
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object p1

    .line 150
    if-ne p1, v0, :cond_c

    .line 151
    .line 152
    goto :goto_0

    .line 153
    :cond_8
    sget-object v0, Lacwf;->a:Lacwf;

    .line 154
    .line 155
    iget v2, p0, Lcka;->a:I

    .line 156
    .line 157
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    if-nez v2, :cond_c

    .line 161
    .line 162
    iget-object p1, p0, Lcka;->c:Ljava/lang/Object;

    .line 163
    .line 164
    check-cast p1, Ladci;

    .line 165
    .line 166
    invoke-interface {p1}, Ladci;->jF()Lacwc;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    sget-object v2, Lcio;->a:Lcin;

    .line 171
    .line 172
    invoke-interface {p1, v2}, Lacwc;->get(Lacwb;)Lacwa;

    .line 173
    .line 174
    .line 175
    move-result-object p1

    .line 176
    if-eqz p1, :cond_9

    .line 177
    .line 178
    iget-object p1, p0, Lcka;->b:Ljava/lang/Object;

    .line 179
    .line 180
    iput v1, p0, Lcka;->a:I

    .line 181
    .line 182
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object p1

    .line 186
    if-ne p1, v0, :cond_c

    .line 187
    .line 188
    goto :goto_0

    .line 189
    :cond_9
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 190
    .line 191
    const-string p1, "Expected a TransactionElement in the CoroutineContext but none was found."

    .line 192
    .line 193
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 194
    .line 195
    .line 196
    throw p0

    .line 197
    :cond_a
    sget-object v0, Lacwf;->a:Lacwf;

    .line 198
    .line 199
    iget v2, p0, Lcka;->a:I

    .line 200
    .line 201
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 202
    .line 203
    .line 204
    if-nez v2, :cond_c

    .line 205
    .line 206
    iget-object p1, p0, Lcka;->c:Ljava/lang/Object;

    .line 207
    .line 208
    check-cast p1, Lcji;

    .line 209
    .line 210
    iget-object p1, p0, Lcka;->b:Ljava/lang/Object;

    .line 211
    .line 212
    iput v1, p0, Lcka;->a:I

    .line 213
    .line 214
    invoke-interface {p1, p0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 215
    .line 216
    .line 217
    move-result-object p1

    .line 218
    if-ne p1, v0, :cond_c

    .line 219
    .line 220
    :cond_b
    :goto_0
    move-object p1, v0

    .line 221
    :cond_c
    :goto_1
    return-object p1
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 3

    .line 1
    iget v0, p0, Lcka;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_4

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_3

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    new-instance v0, Lcka;

    .line 21
    .line 22
    iget-object p0, p0, Lcka;->b:Ljava/lang/Object;

    .line 23
    .line 24
    const/4 v1, 0x6

    .line 25
    invoke-direct {v0, p0, p2, v1}, Lcka;-><init>(Ladhe;Lacvx;I)V

    .line 26
    .line 27
    .line 28
    iput-object p1, v0, Lcka;->c:Ljava/lang/Object;

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    iget-object p0, p0, Lcka;->b:Ljava/lang/Object;

    .line 32
    .line 33
    new-instance v0, Lcka;

    .line 34
    .line 35
    check-cast p0, Ladjp;

    .line 36
    .line 37
    invoke-direct {v0, p0, p2, v1}, Lcka;-><init>(Ladjp;Lacvx;I)V

    .line 38
    .line 39
    .line 40
    iput-object p1, v0, Lcka;->c:Ljava/lang/Object;

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_1
    iget-object p0, p0, Lcka;->b:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance v0, Lcka;

    .line 46
    .line 47
    check-cast p0, Ladgp;

    .line 48
    .line 49
    invoke-direct {v0, p0, p2, v1}, Lcka;-><init>(Ladgp;Lacvx;I)V

    .line 50
    .line 51
    .line 52
    iput-object p1, v0, Lcka;->c:Ljava/lang/Object;

    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_2
    new-instance v0, Lcka;

    .line 56
    .line 57
    iget-object p0, p0, Lcka;->b:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-direct {v0, p0, p2, v1}, Lcka;-><init>(Lacxw;Lacvx;I)V

    .line 60
    .line 61
    .line 62
    iput-object p1, v0, Lcka;->c:Ljava/lang/Object;

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_3
    iget-object p0, p0, Lcka;->b:Ljava/lang/Object;

    .line 66
    .line 67
    new-instance v0, Lcka;

    .line 68
    .line 69
    const/4 v2, 0x0

    .line 70
    invoke-direct {v0, p2, p0, v1, v2}, Lcka;-><init>(Lacvx;Lacxs;I[B)V

    .line 71
    .line 72
    .line 73
    iput-object p1, v0, Lcka;->c:Ljava/lang/Object;

    .line 74
    .line 75
    goto :goto_0

    .line 76
    :cond_4
    new-instance v0, Lcka;

    .line 77
    .line 78
    iget-object p0, p0, Lcka;->b:Ljava/lang/Object;

    .line 79
    .line 80
    invoke-direct {v0, p0, p2, v1}, Lcka;-><init>(Lacxs;Lacvx;I)V

    .line 81
    .line 82
    .line 83
    iput-object p1, v0, Lcka;->c:Ljava/lang/Object;

    .line 84
    .line 85
    goto :goto_0

    .line 86
    :cond_5
    iget-object p0, p0, Lcka;->b:Ljava/lang/Object;

    .line 87
    .line 88
    new-instance v0, Lcka;

    .line 89
    .line 90
    const/4 v1, 0x0

    .line 91
    invoke-direct {v0, p2, p0, v1}, Lcka;-><init>(Lacvx;Lacxs;I)V

    .line 92
    .line 93
    .line 94
    iput-object p1, v0, Lcka;->c:Ljava/lang/Object;

    .line 95
    .line 96
    :goto_0
    return-object v0
.end method
