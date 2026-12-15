.class public final enum Lacja;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lacja;

.field public static final enum b:Lacja;

.field public static final enum c:Lacja;

.field public static final enum d:Lacja;

.field public static final enum e:Lacja;

.field public static final enum f:Lacja;

.field public static final enum g:Lacja;

.field public static final enum h:Lacja;

.field public static final enum i:Lacja;

.field public static final enum j:Lacja;

.field public static final enum k:Lacja;

.field public static final enum l:Lacja;

.field public static final enum m:Lacja;

.field public static final enum n:Lacja;

.field private static final p:[Lacja;

.field private static final synthetic q:[Lacja;


# instance fields
.field public final o:Lacdg;

.field private final r:I


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    new-instance v0, Lacja;

    .line 2
    .line 3
    sget-object v1, Lacdg;->l:Lacdg;

    .line 4
    .line 5
    const-string v2, "NO_ERROR"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v0, v2, v3, v3, v1}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lacja;->a:Lacja;

    .line 12
    .line 13
    const/16 v1, 0xe

    .line 14
    .line 15
    new-array v1, v1, [Lacja;

    .line 16
    .line 17
    aput-object v0, v1, v3

    .line 18
    .line 19
    new-instance v0, Lacja;

    .line 20
    .line 21
    sget-object v2, Lacdg;->k:Lacdg;

    .line 22
    .line 23
    const-string v4, "PROTOCOL_ERROR"

    .line 24
    .line 25
    const/4 v5, 0x1

    .line 26
    invoke-direct {v0, v4, v5, v5, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lacja;->b:Lacja;

    .line 30
    .line 31
    aput-object v0, v1, v5

    .line 32
    .line 33
    new-instance v0, Lacja;

    .line 34
    .line 35
    sget-object v2, Lacdg;->k:Lacdg;

    .line 36
    .line 37
    const-string v4, "INTERNAL_ERROR"

    .line 38
    .line 39
    const/4 v6, 0x2

    .line 40
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lacja;->c:Lacja;

    .line 44
    .line 45
    aput-object v0, v1, v6

    .line 46
    .line 47
    new-instance v0, Lacja;

    .line 48
    .line 49
    sget-object v2, Lacdg;->k:Lacdg;

    .line 50
    .line 51
    const-string v4, "FLOW_CONTROL_ERROR"

    .line 52
    .line 53
    const/4 v6, 0x3

    .line 54
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lacja;->d:Lacja;

    .line 58
    .line 59
    aput-object v0, v1, v6

    .line 60
    .line 61
    new-instance v0, Lacja;

    .line 62
    .line 63
    sget-object v2, Lacdg;->k:Lacdg;

    .line 64
    .line 65
    const-string v4, "SETTINGS_TIMEOUT"

    .line 66
    .line 67
    const/4 v6, 0x4

    .line 68
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lacja;->e:Lacja;

    .line 72
    .line 73
    aput-object v0, v1, v6

    .line 74
    .line 75
    new-instance v0, Lacja;

    .line 76
    .line 77
    sget-object v2, Lacdg;->k:Lacdg;

    .line 78
    .line 79
    const-string v4, "STREAM_CLOSED"

    .line 80
    .line 81
    const/4 v6, 0x5

    .line 82
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lacja;->f:Lacja;

    .line 86
    .line 87
    aput-object v0, v1, v6

    .line 88
    .line 89
    new-instance v0, Lacja;

    .line 90
    .line 91
    sget-object v2, Lacdg;->k:Lacdg;

    .line 92
    .line 93
    const-string v4, "FRAME_SIZE_ERROR"

    .line 94
    .line 95
    const/4 v6, 0x6

    .line 96
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lacja;->g:Lacja;

    .line 100
    .line 101
    aput-object v0, v1, v6

    .line 102
    .line 103
    new-instance v0, Lacja;

    .line 104
    .line 105
    sget-object v2, Lacdg;->l:Lacdg;

    .line 106
    .line 107
    const-string v4, "REFUSED_STREAM"

    .line 108
    .line 109
    const/4 v6, 0x7

    .line 110
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Lacja;->h:Lacja;

    .line 114
    .line 115
    aput-object v0, v1, v6

    .line 116
    .line 117
    new-instance v0, Lacja;

    .line 118
    .line 119
    sget-object v2, Lacdg;->c:Lacdg;

    .line 120
    .line 121
    const-string v4, "CANCEL"

    .line 122
    .line 123
    const/16 v6, 0x8

    .line 124
    .line 125
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 126
    .line 127
    .line 128
    sput-object v0, Lacja;->i:Lacja;

    .line 129
    .line 130
    aput-object v0, v1, v6

    .line 131
    .line 132
    new-instance v0, Lacja;

    .line 133
    .line 134
    sget-object v2, Lacdg;->k:Lacdg;

    .line 135
    .line 136
    const-string v4, "COMPRESSION_ERROR"

    .line 137
    .line 138
    const/16 v6, 0x9

    .line 139
    .line 140
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 141
    .line 142
    .line 143
    sput-object v0, Lacja;->j:Lacja;

    .line 144
    .line 145
    aput-object v0, v1, v6

    .line 146
    .line 147
    new-instance v0, Lacja;

    .line 148
    .line 149
    sget-object v2, Lacdg;->k:Lacdg;

    .line 150
    .line 151
    const-string v4, "CONNECT_ERROR"

    .line 152
    .line 153
    const/16 v6, 0xa

    .line 154
    .line 155
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 156
    .line 157
    .line 158
    sput-object v0, Lacja;->k:Lacja;

    .line 159
    .line 160
    aput-object v0, v1, v6

    .line 161
    .line 162
    new-instance v0, Lacja;

    .line 163
    .line 164
    sget-object v2, Lacdg;->h:Lacdg;

    .line 165
    .line 166
    const-string v4, "Bandwidth exhausted"

    .line 167
    .line 168
    invoke-virtual {v2, v4}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 169
    .line 170
    .line 171
    move-result-object v2

    .line 172
    const-string v4, "ENHANCE_YOUR_CALM"

    .line 173
    .line 174
    const/16 v6, 0xb

    .line 175
    .line 176
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 177
    .line 178
    .line 179
    sput-object v0, Lacja;->l:Lacja;

    .line 180
    .line 181
    aput-object v0, v1, v6

    .line 182
    .line 183
    new-instance v0, Lacja;

    .line 184
    .line 185
    sget-object v2, Lacdg;->f:Lacdg;

    .line 186
    .line 187
    const-string v4, "Permission denied as protocol is not secure enough to call"

    .line 188
    .line 189
    invoke-virtual {v2, v4}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 190
    .line 191
    .line 192
    move-result-object v2

    .line 193
    const-string v4, "INADEQUATE_SECURITY"

    .line 194
    .line 195
    const/16 v6, 0xc

    .line 196
    .line 197
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 198
    .line 199
    .line 200
    sput-object v0, Lacja;->m:Lacja;

    .line 201
    .line 202
    aput-object v0, v1, v6

    .line 203
    .line 204
    new-instance v0, Lacja;

    .line 205
    .line 206
    sget-object v2, Lacdg;->d:Lacdg;

    .line 207
    .line 208
    const-string v4, "HTTP_1_1_REQUIRED"

    .line 209
    .line 210
    const/16 v6, 0xd

    .line 211
    .line 212
    invoke-direct {v0, v4, v6, v6, v2}, Lacja;-><init>(Ljava/lang/String;IILacdg;)V

    .line 213
    .line 214
    .line 215
    sput-object v0, Lacja;->n:Lacja;

    .line 216
    .line 217
    aput-object v0, v1, v6

    .line 218
    .line 219
    sput-object v1, Lacja;->q:[Lacja;

    .line 220
    .line 221
    invoke-static {}, Lacja;->values()[Lacja;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    array-length v1, v0

    .line 226
    add-int/lit8 v2, v1, -0x1

    .line 227
    .line 228
    aget-object v2, v0, v2

    .line 229
    .line 230
    invoke-virtual {v2}, Lacja;->a()J

    .line 231
    .line 232
    .line 233
    move-result-wide v6

    .line 234
    long-to-int v2, v6

    .line 235
    add-int/2addr v2, v5

    .line 236
    new-array v2, v2, [Lacja;

    .line 237
    .line 238
    :goto_0
    if-ge v3, v1, :cond_0

    .line 239
    .line 240
    aget-object v4, v0, v3

    .line 241
    .line 242
    invoke-virtual {v4}, Lacja;->a()J

    .line 243
    .line 244
    .line 245
    move-result-wide v5

    .line 246
    long-to-int v5, v5

    .line 247
    aput-object v4, v2, v5

    .line 248
    .line 249
    add-int/lit8 v3, v3, 0x1

    .line 250
    .line 251
    goto :goto_0

    .line 252
    :cond_0
    sput-object v2, Lacja;->p:[Lacja;

    .line 253
    .line 254
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IILacdg;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lacja;->r:I

    .line 5
    .line 6
    invoke-virtual {p0}, Lacja;->name()Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    const-string p2, "HTTP/2 error code: "

    .line 15
    .line 16
    invoke-virtual {p2, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iget-object p2, p4, Lacdg;->p:Ljava/lang/String;

    .line 21
    .line 22
    if-eqz p2, :cond_0

    .line 23
    .line 24
    new-instance p3, Ljava/lang/StringBuilder;

    .line 25
    .line 26
    invoke-direct {p3}, Ljava/lang/StringBuilder;-><init>()V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 30
    .line 31
    .line 32
    const-string p1, " ("

    .line 33
    .line 34
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 35
    .line 36
    .line 37
    invoke-virtual {p3, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    const/16 p1, 0x29

    .line 41
    .line 42
    invoke-virtual {p3, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    invoke-virtual {p3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    :cond_0
    invoke-virtual {p4, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    iput-object p1, p0, Lacja;->o:Lacdg;

    .line 54
    .line 55
    return-void
.end method

.method public static b(J)Lacja;
    .locals 3

    .line 1
    sget-object v0, Lacja;->p:[Lacja;

    .line 2
    .line 3
    array-length v1, v0

    .line 4
    int-to-long v1, v1

    .line 5
    cmp-long v1, p0, v1

    .line 6
    .line 7
    if-gez v1, :cond_0

    .line 8
    .line 9
    const-wide/16 v1, 0x0

    .line 10
    .line 11
    cmp-long v1, p0, v1

    .line 12
    .line 13
    if-ltz v1, :cond_0

    .line 14
    .line 15
    long-to-int p0, p0

    .line 16
    aget-object p0, v0, p0

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return-object p0
.end method

.method public static values()[Lacja;
    .locals 1

    .line 1
    sget-object v0, Lacja;->q:[Lacja;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lacja;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lacja;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()J
    .locals 2

    .line 1
    iget p0, p0, Lacja;->r:I

    .line 2
    .line 3
    int-to-long v0, p0

    .line 4
    return-wide v0
.end method
