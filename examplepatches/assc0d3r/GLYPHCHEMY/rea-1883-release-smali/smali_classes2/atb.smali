.class public final enum Latb;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Latb;

.field public static final enum b:Latb;

.field public static final enum c:Latb;

.field public static final enum d:Latb;

.field public static final enum e:Latb;

.field public static final enum f:Latb;

.field public static final enum g:Latb;

.field public static final enum h:Latb;

.field public static final enum i:Latb;

.field public static final enum j:Latb;

.field public static final enum k:Latb;

.field public static final enum l:Latb;

.field public static final enum m:Latb;

.field public static final enum n:Latb;

.field public static final enum o:Latb;

.field public static final synthetic p:Lacwt;

.field private static final synthetic s:[Latb;


# instance fields
.field public final q:I

.field public final r:Landroid/util/Size;


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    new-instance v0, Latb;

    .line 2
    .line 3
    new-instance v1, Landroid/util/Size;

    .line 4
    .line 5
    const/16 v2, 0x280

    .line 6
    .line 7
    const/16 v3, 0x1e0

    .line 8
    .line 9
    invoke-direct {v1, v2, v3}, Landroid/util/Size;-><init>(II)V

    .line 10
    .line 11
    .line 12
    const-string v2, "VGA"

    .line 13
    .line 14
    const/4 v3, 0x0

    .line 15
    invoke-direct {v0, v2, v3, v3, v1}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 16
    .line 17
    .line 18
    sput-object v0, Latb;->a:Latb;

    .line 19
    .line 20
    const/16 v1, 0xf

    .line 21
    .line 22
    new-array v1, v1, [Latb;

    .line 23
    .line 24
    aput-object v0, v1, v3

    .line 25
    .line 26
    new-instance v0, Latb;

    .line 27
    .line 28
    new-instance v2, Landroid/util/Size;

    .line 29
    .line 30
    const/16 v3, 0x400

    .line 31
    .line 32
    const/16 v4, 0x300

    .line 33
    .line 34
    invoke-direct {v2, v3, v4}, Landroid/util/Size;-><init>(II)V

    .line 35
    .line 36
    .line 37
    const-string v3, "X_VGA"

    .line 38
    .line 39
    const/4 v4, 0x1

    .line 40
    invoke-direct {v0, v3, v4, v4, v2}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Latb;->b:Latb;

    .line 44
    .line 45
    aput-object v0, v1, v4

    .line 46
    .line 47
    new-instance v0, Latb;

    .line 48
    .line 49
    new-instance v2, Landroid/util/Size;

    .line 50
    .line 51
    const/16 v3, 0x500

    .line 52
    .line 53
    const/16 v4, 0x2d0

    .line 54
    .line 55
    invoke-direct {v2, v3, v4}, Landroid/util/Size;-><init>(II)V

    .line 56
    .line 57
    .line 58
    const-string v3, "S720P_16_9"

    .line 59
    .line 60
    const/4 v4, 0x2

    .line 61
    invoke-direct {v0, v3, v4, v4, v2}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 62
    .line 63
    .line 64
    sput-object v0, Latb;->c:Latb;

    .line 65
    .line 66
    aput-object v0, v1, v4

    .line 67
    .line 68
    new-instance v0, Latb;

    .line 69
    .line 70
    const-string v2, "PREVIEW"

    .line 71
    .line 72
    const/4 v3, 0x3

    .line 73
    const/4 v4, 0x0

    .line 74
    invoke-direct {v0, v2, v3, v3, v4}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 75
    .line 76
    .line 77
    sput-object v0, Latb;->d:Latb;

    .line 78
    .line 79
    aput-object v0, v1, v3

    .line 80
    .line 81
    new-instance v0, Latb;

    .line 82
    .line 83
    new-instance v2, Landroid/util/Size;

    .line 84
    .line 85
    const/16 v3, 0x5a0

    .line 86
    .line 87
    const/16 v5, 0x438

    .line 88
    .line 89
    invoke-direct {v2, v3, v5}, Landroid/util/Size;-><init>(II)V

    .line 90
    .line 91
    .line 92
    const-string v6, "S1080P_4_3"

    .line 93
    .line 94
    const/4 v7, 0x4

    .line 95
    invoke-direct {v0, v6, v7, v7, v2}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 96
    .line 97
    .line 98
    sput-object v0, Latb;->e:Latb;

    .line 99
    .line 100
    aput-object v0, v1, v7

    .line 101
    .line 102
    new-instance v0, Latb;

    .line 103
    .line 104
    new-instance v2, Landroid/util/Size;

    .line 105
    .line 106
    const/16 v6, 0x780

    .line 107
    .line 108
    invoke-direct {v2, v6, v5}, Landroid/util/Size;-><init>(II)V

    .line 109
    .line 110
    .line 111
    const-string v5, "S1080P_16_9"

    .line 112
    .line 113
    const/4 v7, 0x5

    .line 114
    invoke-direct {v0, v5, v7, v7, v2}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 115
    .line 116
    .line 117
    sput-object v0, Latb;->f:Latb;

    .line 118
    .line 119
    aput-object v0, v1, v7

    .line 120
    .line 121
    new-instance v0, Latb;

    .line 122
    .line 123
    new-instance v2, Landroid/util/Size;

    .line 124
    .line 125
    invoke-direct {v2, v6, v3}, Landroid/util/Size;-><init>(II)V

    .line 126
    .line 127
    .line 128
    const-string v5, "S1440P_4_3"

    .line 129
    .line 130
    const/4 v6, 0x6

    .line 131
    invoke-direct {v0, v5, v6, v6, v2}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 132
    .line 133
    .line 134
    sput-object v0, Latb;->g:Latb;

    .line 135
    .line 136
    aput-object v0, v1, v6

    .line 137
    .line 138
    new-instance v0, Latb;

    .line 139
    .line 140
    new-instance v2, Landroid/util/Size;

    .line 141
    .line 142
    const/16 v5, 0xa00

    .line 143
    .line 144
    invoke-direct {v2, v5, v3}, Landroid/util/Size;-><init>(II)V

    .line 145
    .line 146
    .line 147
    const-string v3, "S1440P_16_9"

    .line 148
    .line 149
    const/4 v5, 0x7

    .line 150
    invoke-direct {v0, v3, v5, v5, v2}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 151
    .line 152
    .line 153
    sput-object v0, Latb;->h:Latb;

    .line 154
    .line 155
    aput-object v0, v1, v5

    .line 156
    .line 157
    new-instance v0, Latb;

    .line 158
    .line 159
    new-instance v2, Landroid/util/Size;

    .line 160
    .line 161
    const/16 v3, 0xf00

    .line 162
    .line 163
    const/16 v5, 0x870

    .line 164
    .line 165
    invoke-direct {v2, v3, v5}, Landroid/util/Size;-><init>(II)V

    .line 166
    .line 167
    .line 168
    const-string v3, "UHD"

    .line 169
    .line 170
    const/16 v5, 0x8

    .line 171
    .line 172
    invoke-direct {v0, v3, v5, v5, v2}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 173
    .line 174
    .line 175
    sput-object v0, Latb;->i:Latb;

    .line 176
    .line 177
    aput-object v0, v1, v5

    .line 178
    .line 179
    new-instance v0, Latb;

    .line 180
    .line 181
    const-string v2, "RECORD"

    .line 182
    .line 183
    const/16 v3, 0x9

    .line 184
    .line 185
    invoke-direct {v0, v2, v3, v3, v4}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 186
    .line 187
    .line 188
    sput-object v0, Latb;->j:Latb;

    .line 189
    .line 190
    aput-object v0, v1, v3

    .line 191
    .line 192
    new-instance v0, Latb;

    .line 193
    .line 194
    const-string v2, "MAXIMUM"

    .line 195
    .line 196
    const/16 v3, 0xa

    .line 197
    .line 198
    invoke-direct {v0, v2, v3, v3, v4}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 199
    .line 200
    .line 201
    sput-object v0, Latb;->k:Latb;

    .line 202
    .line 203
    aput-object v0, v1, v3

    .line 204
    .line 205
    new-instance v0, Latb;

    .line 206
    .line 207
    const-string v2, "MAXIMUM_4_3"

    .line 208
    .line 209
    const/16 v3, 0xb

    .line 210
    .line 211
    invoke-direct {v0, v2, v3, v3, v4}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 212
    .line 213
    .line 214
    sput-object v0, Latb;->l:Latb;

    .line 215
    .line 216
    aput-object v0, v1, v3

    .line 217
    .line 218
    new-instance v0, Latb;

    .line 219
    .line 220
    const-string v2, "MAXIMUM_16_9"

    .line 221
    .line 222
    const/16 v3, 0xc

    .line 223
    .line 224
    invoke-direct {v0, v2, v3, v3, v4}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 225
    .line 226
    .line 227
    sput-object v0, Latb;->m:Latb;

    .line 228
    .line 229
    aput-object v0, v1, v3

    .line 230
    .line 231
    new-instance v0, Latb;

    .line 232
    .line 233
    const-string v2, "ULTRA_MAXIMUM"

    .line 234
    .line 235
    const/16 v3, 0xd

    .line 236
    .line 237
    invoke-direct {v0, v2, v3, v3, v4}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 238
    .line 239
    .line 240
    sput-object v0, Latb;->n:Latb;

    .line 241
    .line 242
    aput-object v0, v1, v3

    .line 243
    .line 244
    new-instance v0, Latb;

    .line 245
    .line 246
    const-string v2, "NOT_SUPPORT"

    .line 247
    .line 248
    const/16 v3, 0xe

    .line 249
    .line 250
    invoke-direct {v0, v2, v3, v3, v4}, Latb;-><init>(Ljava/lang/String;IILandroid/util/Size;)V

    .line 251
    .line 252
    .line 253
    sput-object v0, Latb;->o:Latb;

    .line 254
    .line 255
    aput-object v0, v1, v3

    .line 256
    .line 257
    sput-object v1, Latb;->s:[Latb;

    .line 258
    .line 259
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 260
    .line 261
    .line 262
    move-result-object v0

    .line 263
    sput-object v0, Latb;->p:Lacwt;

    .line 264
    .line 265
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IILandroid/util/Size;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Latb;->q:I

    .line 5
    .line 6
    iput-object p4, p0, Latb;->r:Landroid/util/Size;

    .line 7
    .line 8
    return-void
.end method

.method public static values()[Latb;
    .locals 1

    .line 1
    sget-object v0, Latb;->s:[Latb;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Latb;

    .line 8
    .line 9
    return-object v0
.end method
