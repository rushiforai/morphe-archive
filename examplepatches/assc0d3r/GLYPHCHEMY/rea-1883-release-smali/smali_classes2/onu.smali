.class public final Lonu;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lonu;

.field private static final b:Ljava/lang/String;

.field private static final c:Ljava/util/Map;

.field private static final d:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lonu;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lonu;->a:Lonu;

    .line 7
    .line 8
    new-instance v0, Laday;

    .line 9
    .line 10
    const-string v1, "^\\[/?[^\\]=]+ #[0-9a-fA-F]+\\].*"

    .line 11
    .line 12
    invoke-direct {v0, v1}, Laday;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    sget-object v0, Lont;->a:Lacwt;

    .line 16
    .line 17
    new-instance v4, Lmot;

    .line 18
    .line 19
    const/4 v1, 0x5

    .line 20
    invoke-direct {v4, v1}, Lmot;-><init>(I)V

    .line 21
    .line 22
    .line 23
    const-string v3, "=|\\}$"

    .line 24
    .line 25
    const/16 v5, 0x18

    .line 26
    .line 27
    const-string v1, "=|, "

    .line 28
    .line 29
    const-string v2, "\\{type=|, finalValue=|, "

    .line 30
    .line 31
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    sput-object v0, Lonu;->b:Ljava/lang/String;

    .line 36
    .line 37
    invoke-static {v0}, Lwsg;->f(Ljava/lang/String;)Lwsg;

    .line 38
    .line 39
    .line 40
    const/4 v0, 0x4

    .line 41
    new-array v0, v0, [Lactk;

    .line 42
    .line 43
    sget-object v1, Lonp;->a:Lonp;

    .line 44
    .line 45
    new-instance v2, Lactk;

    .line 46
    .line 47
    const-string v3, "defaultValue"

    .line 48
    .line 49
    invoke-direct {v2, v1, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 50
    .line 51
    .line 52
    const/4 v1, 0x0

    .line 53
    aput-object v2, v0, v1

    .line 54
    .line 55
    sget-object v1, Lonp;->c:Lonp;

    .line 56
    .line 57
    new-instance v2, Lactk;

    .line 58
    .line 59
    const-string v3, "flagValue"

    .line 60
    .line 61
    invoke-direct {v2, v1, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    const/4 v1, 0x1

    .line 65
    aput-object v2, v0, v1

    .line 66
    .line 67
    sget-object v1, Lonp;->f:Lonp;

    .line 68
    .line 69
    new-instance v2, Lactk;

    .line 70
    .line 71
    const-string v3, "overrideValue"

    .line 72
    .line 73
    invoke-direct {v2, v1, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 74
    .line 75
    .line 76
    const/4 v1, 0x2

    .line 77
    aput-object v2, v0, v1

    .line 78
    .line 79
    sget-object v1, Lonp;->g:Lonp;

    .line 80
    .line 81
    new-instance v2, Lactk;

    .line 82
    .line 83
    const-string v3, "hermeticFileOverrideVale"

    .line 84
    .line 85
    invoke-direct {v2, v1, v3}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 86
    .line 87
    .line 88
    const/4 v1, 0x3

    .line 89
    aput-object v2, v0, v1

    .line 90
    .line 91
    invoke-static {v0}, Lzws;->aa([Lactk;)Ljava/util/Map;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    sput-object v0, Lonu;->c:Ljava/util/Map;

    .line 96
    .line 97
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 98
    .line 99
    .line 100
    move-result-object v0

    .line 101
    const/4 v4, 0x0

    .line 102
    const/16 v5, 0x38

    .line 103
    .line 104
    const-string v1, "=|, "

    .line 105
    .line 106
    const-string v2, "\\{type=|, finalValue=|, "

    .line 107
    .line 108
    const-string v3, "=|\\}$"

    .line 109
    .line 110
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object v0

    .line 114
    sput-object v0, Lonu;->d:Ljava/lang/String;

    .line 115
    .line 116
    invoke-static {v0}, Lwsg;->f(Ljava/lang/String;)Lwsg;

    .line 117
    .line 118
    .line 119
    return-void
.end method

.method public static final a(Ljava/lang/Object;)Lonr;
    .locals 3

    .line 1
    if-eqz p0, :cond_6

    .line 2
    .line 3
    instance-of v0, p0, Ljava/lang/Boolean;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Lonr;->a:Lonr;

    .line 8
    .line 9
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0}, Lkwf;->s(Laawz;)Lons;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast p0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    iget-object v1, v0, Lons;->a:Laawz;

    .line 23
    .line 24
    invoke-virtual {v1}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v1, Lonr;

    .line 30
    .line 31
    const/4 v2, 0x1

    .line 32
    iput v2, v1, Lonr;->b:I

    .line 33
    .line 34
    iput-object p0, v1, Lonr;->c:Ljava/lang/Object;

    .line 35
    .line 36
    invoke-virtual {v0}, Lons;->a()Lonr;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0

    .line 41
    :cond_0
    instance-of v0, p0, Ljava/lang/Long;

    .line 42
    .line 43
    if-eqz v0, :cond_1

    .line 44
    .line 45
    sget-object v0, Lonr;->a:Lonr;

    .line 46
    .line 47
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    invoke-static {v0}, Lkwf;->s(Laawz;)Lons;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast p0, Ljava/lang/Number;

    .line 56
    .line 57
    invoke-virtual {p0}, Ljava/lang/Number;->longValue()J

    .line 58
    .line 59
    .line 60
    move-result-wide v1

    .line 61
    invoke-virtual {v0, v1, v2}, Lons;->c(J)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v0}, Lons;->a()Lonr;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    return-object p0

    .line 69
    :cond_1
    instance-of v0, p0, Ljava/lang/Integer;

    .line 70
    .line 71
    if-eqz v0, :cond_2

    .line 72
    .line 73
    sget-object v0, Lonr;->a:Lonr;

    .line 74
    .line 75
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    invoke-static {v0}, Lkwf;->s(Laawz;)Lons;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    check-cast p0, Ljava/lang/Number;

    .line 84
    .line 85
    invoke-virtual {p0}, Ljava/lang/Number;->intValue()I

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    int-to-long v1, p0

    .line 90
    invoke-virtual {v0, v1, v2}, Lons;->c(J)V

    .line 91
    .line 92
    .line 93
    invoke-virtual {v0}, Lons;->a()Lonr;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    return-object p0

    .line 98
    :cond_2
    instance-of v0, p0, Ljava/lang/Double;

    .line 99
    .line 100
    if-eqz v0, :cond_3

    .line 101
    .line 102
    sget-object v0, Lonr;->a:Lonr;

    .line 103
    .line 104
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 105
    .line 106
    .line 107
    move-result-object v0

    .line 108
    invoke-static {v0}, Lkwf;->s(Laawz;)Lons;

    .line 109
    .line 110
    .line 111
    move-result-object v0

    .line 112
    check-cast p0, Ljava/lang/Number;

    .line 113
    .line 114
    invoke-virtual {p0}, Ljava/lang/Number;->doubleValue()D

    .line 115
    .line 116
    .line 117
    move-result-wide v1

    .line 118
    invoke-virtual {v0, v1, v2}, Lons;->b(D)V

    .line 119
    .line 120
    .line 121
    invoke-virtual {v0}, Lons;->a()Lonr;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    goto :goto_0

    .line 126
    :cond_3
    instance-of v0, p0, Ljava/lang/Float;

    .line 127
    .line 128
    if-eqz v0, :cond_4

    .line 129
    .line 130
    sget-object v0, Lonr;->a:Lonr;

    .line 131
    .line 132
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    invoke-static {v0}, Lkwf;->s(Laawz;)Lons;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    check-cast p0, Ljava/lang/Number;

    .line 141
    .line 142
    invoke-virtual {p0}, Ljava/lang/Number;->floatValue()F

    .line 143
    .line 144
    .line 145
    move-result p0

    .line 146
    float-to-double v1, p0

    .line 147
    invoke-virtual {v0, v1, v2}, Lons;->b(D)V

    .line 148
    .line 149
    .line 150
    invoke-virtual {v0}, Lons;->a()Lonr;

    .line 151
    .line 152
    .line 153
    move-result-object p0

    .line 154
    goto :goto_0

    .line 155
    :cond_4
    instance-of v0, p0, Ljava/lang/String;

    .line 156
    .line 157
    if-eqz v0, :cond_5

    .line 158
    .line 159
    sget-object v0, Lonr;->a:Lonr;

    .line 160
    .line 161
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 162
    .line 163
    .line 164
    move-result-object v0

    .line 165
    invoke-static {v0}, Lkwf;->s(Laawz;)Lons;

    .line 166
    .line 167
    .line 168
    move-result-object v0

    .line 169
    check-cast p0, Ljava/lang/String;

    .line 170
    .line 171
    iget-object v1, v0, Lons;->a:Laawz;

    .line 172
    .line 173
    invoke-virtual {v1}, Laawz;->O()V

    .line 174
    .line 175
    .line 176
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 177
    .line 178
    check-cast v1, Lonr;

    .line 179
    .line 180
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 181
    .line 182
    .line 183
    const/4 v2, 0x4

    .line 184
    iput v2, v1, Lonr;->b:I

    .line 185
    .line 186
    iput-object p0, v1, Lonr;->c:Ljava/lang/Object;

    .line 187
    .line 188
    invoke-virtual {v0}, Lons;->a()Lonr;

    .line 189
    .line 190
    .line 191
    move-result-object p0

    .line 192
    goto :goto_0

    .line 193
    :cond_5
    instance-of v0, p0, [B

    .line 194
    .line 195
    if-eqz v0, :cond_6

    .line 196
    .line 197
    sget-object v0, Lonr;->a:Lonr;

    .line 198
    .line 199
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 200
    .line 201
    .line 202
    move-result-object v0

    .line 203
    invoke-static {v0}, Lkwf;->s(Laawz;)Lons;

    .line 204
    .line 205
    .line 206
    move-result-object v0

    .line 207
    check-cast p0, [B

    .line 208
    .line 209
    invoke-static {p0}, Laawg;->s([B)Laawg;

    .line 210
    .line 211
    .line 212
    move-result-object p0

    .line 213
    const-string v1, "copyFrom(...)"

    .line 214
    .line 215
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 216
    .line 217
    .line 218
    const-string v1, "value"

    .line 219
    .line 220
    invoke-static {p0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    iget-object v1, v0, Lons;->a:Laawz;

    .line 224
    .line 225
    invoke-virtual {v1}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object v1, v1, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast v1, Lonr;

    .line 231
    .line 232
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    const/4 v2, 0x5

    .line 236
    iput v2, v1, Lonr;->b:I

    .line 237
    .line 238
    iput-object p0, v1, Lonr;->c:Ljava/lang/Object;

    .line 239
    .line 240
    invoke-virtual {v0}, Lons;->a()Lonr;

    .line 241
    .line 242
    .line 243
    move-result-object p0

    .line 244
    goto :goto_0

    .line 245
    :cond_6
    const/4 p0, 0x0

    .line 246
    :goto_0
    return-object p0
.end method
