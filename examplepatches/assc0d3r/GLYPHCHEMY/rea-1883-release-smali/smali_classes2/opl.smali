.class public final Lopl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static a:I

.field private static final b:Lj$/time/Duration;

.field private static final c:Lj$/time/Duration;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-wide/16 v0, 0x1e

    .line 2
    .line 3
    invoke-static {v0, v1}, Lj$/time/Duration;->ofDays(J)Lj$/time/Duration;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const-string v1, "ofDays(...)"

    .line 8
    .line 9
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    sput-object v0, Lopl;->b:Lj$/time/Duration;

    .line 13
    .line 14
    const-wide/16 v0, 0xa

    .line 15
    .line 16
    invoke-static {v0, v1}, Lj$/time/Duration;->ofSeconds(J)Lj$/time/Duration;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const-string v1, "ofSeconds(...)"

    .line 21
    .line 22
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lopl;->c:Lj$/time/Duration;

    .line 26
    .line 27
    return-void
.end method

.method public static final a(Lxqv;)Z
    .locals 1

    .line 1
    sget-object v0, Lxqv;->b:Lxqv;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lxqv;->e:Lxqv;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Lxqv;->f:Lxqv;

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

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

.method public static final b(Landroid/content/Context;Lmph;Lsgf;Lxqv;Lacvx;)Ljava/lang/Object;
    .locals 11

    .line 1
    instance-of v0, p4, Lopk;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lopk;

    .line 7
    .line 8
    iget v1, v0, Lopk;->c:I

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
    iput v1, v0, Lopk;->c:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lopk;

    .line 21
    .line 22
    invoke-direct {v0, p4}, Lacwo;-><init>(Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p4, v0, Lopk;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lopk;->c:I

    .line 30
    .line 31
    const-string v3, "free_cursor_longpress_migration_banner_shown"

    .line 32
    .line 33
    const/4 v4, 0x2

    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v2, :cond_3

    .line 36
    .line 37
    if-eq v2, v5, :cond_2

    .line 38
    .line 39
    if-ne v2, v4, :cond_1

    .line 40
    .line 41
    iget-object p0, v0, Lopk;->e:Lsgf;

    .line 42
    .line 43
    iget-object p1, v0, Lopk;->a:Ljava/lang/Object;

    .line 44
    .line 45
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 46
    .line 47
    .line 48
    goto :goto_2

    .line 49
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 50
    .line 51
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 52
    .line 53
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw p0

    .line 57
    :cond_2
    iget-object p0, v0, Lopk;->d:Lj$/time/Instant;

    .line 58
    .line 59
    iget-object p2, v0, Lopk;->e:Lsgf;

    .line 60
    .line 61
    iget-object p1, v0, Lopk;->a:Ljava/lang/Object;

    .line 62
    .line 63
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto :goto_1

    .line 67
    :cond_3
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    invoke-static {p3}, Lopl;->a(Lxqv;)Z

    .line 71
    .line 72
    .line 73
    move-result p3

    .line 74
    if-eqz p3, :cond_7

    .line 75
    .line 76
    invoke-interface {p1}, Lmph;->e()Lj$/time/Instant;

    .line 77
    .line 78
    .line 79
    move-result-object p1

    .line 80
    sget-object p3, Lopl;->b:Lj$/time/Duration;

    .line 81
    .line 82
    invoke-virtual {p1, p3}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    const-string p3, "minus(...)"

    .line 87
    .line 88
    invoke-static {p1, p3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 89
    .line 90
    .line 91
    iput-object p0, v0, Lopk;->a:Ljava/lang/Object;

    .line 92
    .line 93
    iput-object p2, v0, Lopk;->e:Lsgf;

    .line 94
    .line 95
    iput-object p1, v0, Lopk;->d:Lj$/time/Instant;

    .line 96
    .line 97
    iput v5, v0, Lopk;->c:I

    .line 98
    .line 99
    const-string p3, "space_long_press_ime_picker"

    .line 100
    .line 101
    invoke-virtual {p2, p3, v0}, Lsgf;->f(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    move-result-object p4

    .line 105
    if-eq p4, v1, :cond_8

    .line 106
    .line 107
    move-object v10, p1

    .line 108
    move-object p1, p0

    .line 109
    move-object p0, v10

    .line 110
    :goto_1
    check-cast p4, Lsft;

    .line 111
    .line 112
    if-eqz p4, :cond_7

    .line 113
    .line 114
    invoke-virtual {p4}, Lsft;->f()Lj$/time/Instant;

    .line 115
    .line 116
    .line 117
    move-result-object p3

    .line 118
    if-eqz p3, :cond_7

    .line 119
    .line 120
    invoke-virtual {p3, p0}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 121
    .line 122
    .line 123
    move-result p0

    .line 124
    if-eqz p0, :cond_7

    .line 125
    .line 126
    iput-object p1, v0, Lopk;->a:Ljava/lang/Object;

    .line 127
    .line 128
    iput-object p2, v0, Lopk;->e:Lsgf;

    .line 129
    .line 130
    const/4 p0, 0x0

    .line 131
    iput-object p0, v0, Lopk;->d:Lj$/time/Instant;

    .line 132
    .line 133
    iput v4, v0, Lopk;->c:I

    .line 134
    .line 135
    invoke-virtual {p2, v3, v0}, Lsgf;->f(Ljava/lang/String;Lacvx;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object p4

    .line 139
    if-eq p4, v1, :cond_8

    .line 140
    .line 141
    move-object p0, p2

    .line 142
    :goto_2
    check-cast p4, Lsft;

    .line 143
    .line 144
    const/4 p2, 0x0

    .line 145
    if-eqz p4, :cond_4

    .line 146
    .line 147
    invoke-virtual {p4}, Lsft;->b()I

    .line 148
    .line 149
    .line 150
    move-result p3

    .line 151
    goto :goto_3

    .line 152
    :cond_4
    move p3, p2

    .line 153
    :goto_3
    sget-object p4, Loou;->S:Lomh;

    .line 154
    .line 155
    invoke-interface {p4}, Lomh;->g()Ljava/lang/Object;

    .line 156
    .line 157
    .line 158
    move-result-object p4

    .line 159
    const-string v0, "getValue(...)"

    .line 160
    .line 161
    invoke-static {p4, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 162
    .line 163
    .line 164
    check-cast p4, Ljava/lang/Number;

    .line 165
    .line 166
    invoke-virtual {p4}, Ljava/lang/Number;->longValue()J

    .line 167
    .line 168
    .line 169
    move-result-wide v1

    .line 170
    int-to-long p3, p3

    .line 171
    cmp-long v1, p3, v1

    .line 172
    .line 173
    if-gez v1, :cond_7

    .line 174
    .line 175
    sget-object v1, Loou;->R:Lomh;

    .line 176
    .line 177
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 178
    .line 179
    .line 180
    move-result-object v1

    .line 181
    invoke-static {v1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    check-cast v1, Ljava/lang/Number;

    .line 185
    .line 186
    invoke-virtual {v1}, Ljava/lang/Number;->longValue()J

    .line 187
    .line 188
    .line 189
    move-result-wide v0

    .line 190
    const-wide/16 v6, 0x0

    .line 191
    .line 192
    cmp-long v2, v0, v6

    .line 193
    .line 194
    if-lez v2, :cond_5

    .line 195
    .line 196
    sget v2, Lopl;->a:I

    .line 197
    .line 198
    int-to-long v8, v2

    .line 199
    cmp-long v0, v8, v0

    .line 200
    .line 201
    if-ltz v0, :cond_5

    .line 202
    .line 203
    move v0, v5

    .line 204
    goto :goto_4

    .line 205
    :cond_5
    move v0, p2

    .line 206
    :goto_4
    cmp-long p3, p3, v6

    .line 207
    .line 208
    if-eqz p3, :cond_6

    .line 209
    .line 210
    if-eqz v0, :cond_7

    .line 211
    .line 212
    :cond_6
    invoke-virtual {p0, v3}, Lsgf;->c(Ljava/lang/String;)Lycb;

    .line 213
    .line 214
    .line 215
    sput p2, Lopl;->a:I

    .line 216
    .line 217
    invoke-static {}, Lnrp;->I()Loyq;

    .line 218
    .line 219
    .line 220
    move-result-object p0

    .line 221
    const-string p2, "free_cursor_longpress_migration_promotion_banner"

    .line 222
    .line 223
    invoke-virtual {p0, p2}, Loyq;->s(Ljava/lang/String;)V

    .line 224
    .line 225
    .line 226
    const p2, 0x7f140408

    .line 227
    .line 228
    .line 229
    invoke-virtual {p0, p2}, Loyq;->i(I)V

    .line 230
    .line 231
    .line 232
    invoke-virtual {p0, v5}, Loyq;->l(Z)V

    .line 233
    .line 234
    .line 235
    invoke-virtual {p0, v5}, Loyq;->m(Z)V

    .line 236
    .line 237
    .line 238
    sget-object p2, Lopl;->c:Lj$/time/Duration;

    .line 239
    .line 240
    invoke-virtual {p0, p2}, Loyq;->p(Lj$/time/Duration;)V

    .line 241
    .line 242
    .line 243
    new-instance p2, Lkrb;

    .line 244
    .line 245
    const/4 p3, 0x6

    .line 246
    invoke-direct {p2, p1, p3}, Lkrb;-><init>(Ljava/lang/Object;I)V

    .line 247
    .line 248
    .line 249
    iput-object p2, p0, Loyq;->b:Loyy;

    .line 250
    .line 251
    invoke-virtual {p0}, Loyq;->a()Loyz;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    invoke-static {p0}, Loyi;->a(Loyz;)V

    .line 256
    .line 257
    .line 258
    :cond_7
    sget-object v1, Lactx;->a:Lactx;

    .line 259
    .line 260
    :cond_8
    return-object v1
.end method
