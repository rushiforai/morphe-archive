.class public final Lsys;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:I

.field final synthetic c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lbwv;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lsys;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lsys;->c:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lsyv;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lsys;->$cid:I

    iput-object p1, p0, Lsys;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lsys;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladci;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lsys;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lsys;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladci;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lsys;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lsys;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    iget v0, p0, Lsys;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-eqz v0, :cond_4

    .line 5
    .line 6
    sget-object v0, Lacwf;->a:Lacwf;

    .line 7
    .line 8
    iget v2, p0, Lsys;->b:I

    .line 9
    .line 10
    if-eqz v2, :cond_1

    .line 11
    .line 12
    if-eq v2, v1, :cond_0

    .line 13
    .line 14
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 15
    .line 16
    .line 17
    goto :goto_2

    .line 18
    :cond_0
    iget-object v2, p0, Lsys;->a:Ljava/lang/Object;

    .line 19
    .line 20
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    iget-object p1, p0, Lsys;->c:Ljava/lang/Object;

    .line 28
    .line 29
    check-cast p1, Lbwv;

    .line 30
    .line 31
    iget-object p1, p1, Lbwv;->c:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p1, Llhc;

    .line 34
    .line 35
    invoke-virtual {p1}, Llhc;->x()I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    if-lez p1, :cond_3

    .line 40
    .line 41
    :goto_0
    iget-object p1, p0, Lsys;->c:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p1, Lbwv;

    .line 44
    .line 45
    iget-object v2, p1, Lbwv;->d:Ljava/lang/Object;

    .line 46
    .line 47
    check-cast v2, Ladlb;

    .line 48
    .line 49
    iget-object v2, v2, Ladlb;->a:Lacwc;

    .line 50
    .line 51
    invoke-static {v2}, Lacyz;->D(Lacwc;)V

    .line 52
    .line 53
    .line 54
    iget-object v2, p1, Lbwv;->b:Ljava/lang/Object;

    .line 55
    .line 56
    iput-object v2, p0, Lsys;->a:Ljava/lang/Object;

    .line 57
    .line 58
    iput v1, p0, Lsys;->b:I

    .line 59
    .line 60
    iget-object p1, p1, Lbwv;->a:Ljava/lang/Object;

    .line 61
    .line 62
    invoke-interface {p1, p0}, Ladgf;->d(Lacvx;)Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    if-eq p1, v0, :cond_a

    .line 67
    .line 68
    :goto_1
    const/4 v3, 0x0

    .line 69
    iput-object v3, p0, Lsys;->a:Ljava/lang/Object;

    .line 70
    .line 71
    const/4 v3, 0x2

    .line 72
    iput v3, p0, Lsys;->b:I

    .line 73
    .line 74
    invoke-interface {v2, p1, p0}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 75
    .line 76
    .line 77
    move-result-object p1

    .line 78
    if-eq p1, v0, :cond_a

    .line 79
    .line 80
    :goto_2
    iget-object p1, p0, Lsys;->c:Ljava/lang/Object;

    .line 81
    .line 82
    check-cast p1, Lbwv;

    .line 83
    .line 84
    iget-object p1, p1, Lbwv;->c:Ljava/lang/Object;

    .line 85
    .line 86
    check-cast p1, Llhc;

    .line 87
    .line 88
    iget-object p1, p1, Llhc;->a:Ljava/lang/Object;

    .line 89
    .line 90
    check-cast p1, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 91
    .line 92
    invoke-virtual {p1}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    if-nez p1, :cond_2

    .line 97
    .line 98
    sget-object v0, Lactx;->a:Lactx;

    .line 99
    .line 100
    return-object v0

    .line 101
    :cond_2
    goto :goto_0

    .line 102
    :cond_3
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 103
    .line 104
    const-string p1, "Check failed."

    .line 105
    .line 106
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 107
    .line 108
    .line 109
    throw p0

    .line 110
    :cond_4
    sget-object v0, Lacwf;->a:Lacwf;

    .line 111
    .line 112
    iget v2, p0, Lsys;->b:I

    .line 113
    .line 114
    if-eqz v2, :cond_5

    .line 115
    .line 116
    iget-object p0, p0, Lsys;->a:Ljava/lang/Object;

    .line 117
    .line 118
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 119
    .line 120
    .line 121
    goto :goto_3

    .line 122
    :cond_5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    iget-object p1, p0, Lsys;->c:Ljava/lang/Object;

    .line 126
    .line 127
    check-cast p1, Lsyv;

    .line 128
    .line 129
    iget-object p1, p1, Lsyv;->c:Labso;

    .line 130
    .line 131
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p1

    .line 135
    const-string v2, "get(...)"

    .line 136
    .line 137
    invoke-static {p1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 138
    .line 139
    .line 140
    check-cast p1, Ltix;

    .line 141
    .line 142
    iput-object p1, p0, Lsys;->a:Ljava/lang/Object;

    .line 143
    .line 144
    iput v1, p0, Lsys;->b:I

    .line 145
    .line 146
    invoke-virtual {p1, p0}, Ltix;->a(Lacvx;)Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    if-eq p0, v0, :cond_a

    .line 151
    .line 152
    move-object v4, p1

    .line 153
    move-object p1, p0

    .line 154
    move-object p0, v4

    .line 155
    :goto_3
    check-cast p1, Ljava/lang/Boolean;

    .line 156
    .line 157
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 158
    .line 159
    .line 160
    move-result p1

    .line 161
    if-eqz p1, :cond_9

    .line 162
    .line 163
    check-cast p0, Ltix;

    .line 164
    .line 165
    iget-object p0, p0, Ltix;->a:Lvkh;

    .line 166
    .line 167
    sget-object p1, Lvkr;->a:Lvkr;

    .line 168
    .line 169
    invoke-virtual {p1}, Laaxe;->n()Laawz;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    check-cast p1, Laaxb;

    .line 174
    .line 175
    const-string v0, "builder"

    .line 176
    .line 177
    if-nez p1, :cond_6

    .line 178
    .line 179
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    :cond_6
    sget-object v2, Lvjt;->a:Lvjt;

    .line 183
    .line 184
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    if-nez v2, :cond_7

    .line 189
    .line 190
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 191
    .line 192
    .line 193
    :cond_7
    invoke-virtual {v2}, Laawz;->O()V

    .line 194
    .line 195
    .line 196
    iget-object v0, v2, Laawz;->b:Laaxe;

    .line 197
    .line 198
    check-cast v0, Lvjt;

    .line 199
    .line 200
    iget v3, v0, Lvjt;->b:I

    .line 201
    .line 202
    or-int/2addr v3, v1

    .line 203
    iput v3, v0, Lvjt;->b:I

    .line 204
    .line 205
    const/16 v1, 0x10c

    .line 206
    .line 207
    iput v1, v0, Lvjt;->c:I

    .line 208
    .line 209
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    const-string v1, "build(...)"

    .line 214
    .line 215
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    check-cast v0, Lvjt;

    .line 219
    .line 220
    if-nez v0, :cond_8

    .line 221
    .line 222
    const-string v2, "value"

    .line 223
    .line 224
    invoke-static {v2}, Lacyo;->i(Ljava/lang/String;)V

    .line 225
    .line 226
    .line 227
    :cond_8
    invoke-virtual {p1}, Laawz;->O()V

    .line 228
    .line 229
    .line 230
    iget-object v2, p1, Laaxb;->b:Laaxe;

    .line 231
    .line 232
    check-cast v2, Lvkr;

    .line 233
    .line 234
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    iput-object v0, v2, Lvkr;->d:Ljava/lang/Object;

    .line 238
    .line 239
    const/16 v0, 0x8

    .line 240
    .line 241
    iput v0, v2, Lvkr;->c:I

    .line 242
    .line 243
    invoke-virtual {p1}, Laawz;->J()Laaxe;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 248
    .line 249
    .line 250
    check-cast p1, Lvkr;

    .line 251
    .line 252
    new-instance v0, Ltiv;

    .line 253
    .line 254
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 255
    .line 256
    .line 257
    invoke-virtual {p0, p1, v0}, Lvkh;->c(Lvkr;Lacsc;)V

    .line 258
    .line 259
    .line 260
    :cond_9
    sget-object v0, Lactx;->a:Lactx;

    .line 261
    .line 262
    :cond_a
    return-object v0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    iget p1, p0, Lsys;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lsys;->c:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    new-instance p1, Lsys;

    .line 8
    .line 9
    check-cast p0, Lbwv;

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    invoke-direct {p1, p0, p2, v0}, Lsys;-><init>(Lbwv;Lacvx;I)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance p1, Lsys;

    .line 17
    .line 18
    check-cast p0, Lsyv;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    invoke-direct {p1, p0, p2, v0}, Lsys;-><init>(Lsyv;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-object p1
.end method
