.class public final Lyik;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lydb;

.field public static final b:Lydb;

.field private static final c:Lyin;

.field private static final d:Lyio;


# direct methods
.method static constructor <clinit>()V
    .locals 16

    .line 1
    new-instance v0, Lyin;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lyik;->c:Lyin;

    .line 7
    .line 8
    new-instance v1, Lyio;

    .line 9
    .line 10
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    sput-object v1, Lyik;->d:Lyio;

    .line 14
    .line 15
    new-instance v2, Ljava/util/HashMap;

    .line 16
    .line 17
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 18
    .line 19
    .line 20
    new-instance v3, Ljava/util/HashMap;

    .line 21
    .line 22
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    .line 23
    .line 24
    .line 25
    new-instance v4, Ljava/util/HashMap;

    .line 26
    .line 27
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 28
    .line 29
    .line 30
    new-instance v5, Ljava/util/HashMap;

    .line 31
    .line 32
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 33
    .line 34
    .line 35
    new-instance v6, Ljava/util/HashMap;

    .line 36
    .line 37
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 38
    .line 39
    .line 40
    new-instance v7, Ljava/util/HashMap;

    .line 41
    .line 42
    invoke-direct {v7}, Ljava/util/HashMap;-><init>()V

    .line 43
    .line 44
    .line 45
    new-instance v8, Ljava/util/HashMap;

    .line 46
    .line 47
    invoke-direct {v8}, Ljava/util/HashMap;-><init>()V

    .line 48
    .line 49
    .line 50
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    new-instance v0, Lyii;

    .line 54
    .line 55
    const/4 v9, 0x0

    .line 56
    invoke-direct {v0, v9}, Lyii;-><init>(I)V

    .line 57
    .line 58
    .line 59
    const-class v10, Lydd;

    .line 60
    .line 61
    invoke-static {v10, v10, v0, v4}, Ltre;->A(Ljava/lang/Class;Ljava/lang/Class;Lyll;Ljava/util/Map;)V

    .line 62
    .line 63
    .line 64
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 65
    .line 66
    .line 67
    new-instance v0, Lyii;

    .line 68
    .line 69
    const/4 v1, 0x2

    .line 70
    invoke-direct {v0, v1}, Lyii;-><init>(I)V

    .line 71
    .line 72
    .line 73
    const-class v11, Lyde;

    .line 74
    .line 75
    invoke-static {v11, v11, v0, v4}, Ltre;->A(Ljava/lang/Class;Ljava/lang/Class;Lyll;Ljava/util/Map;)V

    .line 76
    .line 77
    .line 78
    new-instance v0, Lyij;

    .line 79
    .line 80
    const/4 v12, 0x1

    .line 81
    invoke-direct {v0, v12}, Lyij;-><init>(I)V

    .line 82
    .line 83
    .line 84
    const-class v12, Lyhx;

    .line 85
    .line 86
    invoke-static {v0, v12, v10, v3}, Ltre;->z(Lyky;Ljava/lang/Class;Ljava/lang/Class;Ljava/util/Map;)V

    .line 87
    .line 88
    .line 89
    new-instance v0, Lyij;

    .line 90
    .line 91
    invoke-direct {v0, v9}, Lyij;-><init>(I)V

    .line 92
    .line 93
    .line 94
    const-class v9, Lyhy;

    .line 95
    .line 96
    invoke-static {v0, v9, v11, v3}, Ltre;->z(Lyky;Ljava/lang/Class;Ljava/lang/Class;Ljava/util/Map;)V

    .line 97
    .line 98
    .line 99
    new-instance v0, Lyef;

    .line 100
    .line 101
    const/4 v13, 0x7

    .line 102
    invoke-direct {v0, v13}, Lyef;-><init>(I)V

    .line 103
    .line 104
    .line 105
    invoke-static {v12, v0, v5}, Ltre;->w(Ljava/lang/Class;Lylh;Ljava/util/Map;)V

    .line 106
    .line 107
    .line 108
    new-instance v0, Lyef;

    .line 109
    .line 110
    const/16 v12, 0x8

    .line 111
    .line 112
    invoke-direct {v0, v12}, Lyef;-><init>(I)V

    .line 113
    .line 114
    .line 115
    invoke-static {v9, v0, v5}, Ltre;->w(Ljava/lang/Class;Lylh;Ljava/util/Map;)V

    .line 116
    .line 117
    .line 118
    new-instance v0, Lyeg;

    .line 119
    .line 120
    invoke-direct {v0, v13}, Lyeg;-><init>(I)V

    .line 121
    .line 122
    .line 123
    const-class v9, Lyhw;

    .line 124
    .line 125
    invoke-static {v9, v0, v6}, Ltre;->y(Ljava/lang/Class;Lylj;Ljava/util/Map;)V

    .line 126
    .line 127
    .line 128
    new-instance v0, Lyeh;

    .line 129
    .line 130
    invoke-direct {v0, v13}, Lyeh;-><init>(I)V

    .line 131
    .line 132
    .line 133
    const-string v14, "type.googleapis.com/google.crypto.tink.EciesAeadHkdfPrivateKey"

    .line 134
    .line 135
    invoke-static {v14, v0, v7}, Ltre;->v(Ljava/lang/String;Lylg;Ljava/util/Map;)V

    .line 136
    .line 137
    .line 138
    new-instance v0, Lyeh;

    .line 139
    .line 140
    invoke-direct {v0, v12}, Lyeh;-><init>(I)V

    .line 141
    .line 142
    .line 143
    const-string v15, "type.googleapis.com/google.crypto.tink.EciesAeadHkdfPublicKey"

    .line 144
    .line 145
    invoke-static {v15, v0, v7}, Ltre;->v(Ljava/lang/String;Lylg;Ljava/util/Map;)V

    .line 146
    .line 147
    .line 148
    new-instance v0, Lyed;

    .line 149
    .line 150
    const/16 v15, 0x12

    .line 151
    .line 152
    invoke-direct {v0, v15}, Lyed;-><init>(I)V

    .line 153
    .line 154
    .line 155
    invoke-static {v9, v0, v2}, Ltre;->u(Ljava/lang/Class;Lykb;Ljava/util/Map;)V

    .line 156
    .line 157
    .line 158
    new-instance v0, Lyei;

    .line 159
    .line 160
    invoke-direct {v0, v12}, Lyei;-><init>(I)V

    .line 161
    .line 162
    .line 163
    invoke-static {v14, v0, v8}, Ltre;->x(Ljava/lang/String;Lyli;Ljava/util/Map;)V

    .line 164
    .line 165
    .line 166
    new-instance v0, Lyij;

    .line 167
    .line 168
    invoke-direct {v0, v1}, Lyij;-><init>(I)V

    .line 169
    .line 170
    .line 171
    const-class v1, Lyif;

    .line 172
    .line 173
    invoke-static {v0, v1, v10, v3}, Ltre;->z(Lyky;Ljava/lang/Class;Ljava/lang/Class;Ljava/util/Map;)V

    .line 174
    .line 175
    .line 176
    new-instance v0, Lyij;

    .line 177
    .line 178
    const/4 v9, 0x3

    .line 179
    invoke-direct {v0, v9}, Lyij;-><init>(I)V

    .line 180
    .line 181
    .line 182
    const-class v9, Lyih;

    .line 183
    .line 184
    invoke-static {v0, v9, v11, v3}, Ltre;->z(Lyky;Ljava/lang/Class;Ljava/lang/Class;Ljava/util/Map;)V

    .line 185
    .line 186
    .line 187
    new-instance v0, Lyef;

    .line 188
    .line 189
    const/16 v10, 0x9

    .line 190
    .line 191
    invoke-direct {v0, v10}, Lyef;-><init>(I)V

    .line 192
    .line 193
    .line 194
    invoke-static {v1, v0, v5}, Ltre;->w(Ljava/lang/Class;Lylh;Ljava/util/Map;)V

    .line 195
    .line 196
    .line 197
    new-instance v0, Lyef;

    .line 198
    .line 199
    const/16 v1, 0xa

    .line 200
    .line 201
    invoke-direct {v0, v1}, Lyef;-><init>(I)V

    .line 202
    .line 203
    .line 204
    invoke-static {v9, v0, v5}, Ltre;->w(Ljava/lang/Class;Lylh;Ljava/util/Map;)V

    .line 205
    .line 206
    .line 207
    new-instance v0, Lyeg;

    .line 208
    .line 209
    invoke-direct {v0, v12}, Lyeg;-><init>(I)V

    .line 210
    .line 211
    .line 212
    const-class v9, Lyie;

    .line 213
    .line 214
    invoke-static {v9, v0, v6}, Ltre;->y(Ljava/lang/Class;Lylj;Ljava/util/Map;)V

    .line 215
    .line 216
    .line 217
    new-instance v0, Lyeh;

    .line 218
    .line 219
    invoke-direct {v0, v10}, Lyeh;-><init>(I)V

    .line 220
    .line 221
    .line 222
    const-string v10, "type.googleapis.com/google.crypto.tink.HpkePrivateKey"

    .line 223
    .line 224
    invoke-static {v10, v0, v7}, Ltre;->v(Ljava/lang/String;Lylg;Ljava/util/Map;)V

    .line 225
    .line 226
    .line 227
    new-instance v0, Lyeh;

    .line 228
    .line 229
    invoke-direct {v0, v1}, Lyeh;-><init>(I)V

    .line 230
    .line 231
    .line 232
    const-string v1, "type.googleapis.com/google.crypto.tink.HpkePublicKey"

    .line 233
    .line 234
    invoke-static {v1, v0, v7}, Ltre;->v(Ljava/lang/String;Lylg;Ljava/util/Map;)V

    .line 235
    .line 236
    .line 237
    new-instance v0, Lyed;

    .line 238
    .line 239
    const/16 v1, 0x13

    .line 240
    .line 241
    invoke-direct {v0, v1}, Lyed;-><init>(I)V

    .line 242
    .line 243
    .line 244
    invoke-static {v9, v0, v2}, Ltre;->u(Ljava/lang/Class;Lykb;Ljava/util/Map;)V

    .line 245
    .line 246
    .line 247
    new-instance v0, Lyei;

    .line 248
    .line 249
    invoke-direct {v0, v13}, Lyei;-><init>(I)V

    .line 250
    .line 251
    .line 252
    invoke-static {v10, v0, v8}, Ltre;->x(Ljava/lang/String;Lyli;Ljava/util/Map;)V

    .line 253
    .line 254
    .line 255
    invoke-static/range {v2 .. v8}, Ltre;->t(Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;)Lydb;

    .line 256
    .line 257
    .line 258
    move-result-object v0

    .line 259
    sput-object v0, Lyik;->a:Lydb;

    .line 260
    .line 261
    new-instance v0, Ljava/util/HashMap;

    .line 262
    .line 263
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 264
    .line 265
    .line 266
    new-instance v1, Ljava/util/HashMap;

    .line 267
    .line 268
    invoke-direct {v1}, Ljava/util/HashMap;-><init>()V

    .line 269
    .line 270
    .line 271
    new-instance v2, Ljava/util/HashMap;

    .line 272
    .line 273
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 274
    .line 275
    .line 276
    new-instance v3, Ljava/util/HashMap;

    .line 277
    .line 278
    invoke-direct {v3}, Ljava/util/HashMap;-><init>()V

    .line 279
    .line 280
    .line 281
    new-instance v4, Ljava/util/HashMap;

    .line 282
    .line 283
    invoke-direct {v4}, Ljava/util/HashMap;-><init>()V

    .line 284
    .line 285
    .line 286
    new-instance v5, Ljava/util/HashMap;

    .line 287
    .line 288
    invoke-direct {v5}, Ljava/util/HashMap;-><init>()V

    .line 289
    .line 290
    .line 291
    new-instance v6, Ljava/util/HashMap;

    .line 292
    .line 293
    invoke-direct {v6}, Ljava/util/HashMap;-><init>()V

    .line 294
    .line 295
    .line 296
    invoke-static/range {v0 .. v6}, Ltre;->t(Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;Ljava/util/Map;)Lydb;

    .line 297
    .line 298
    .line 299
    move-result-object v0

    .line 300
    sput-object v0, Lyik;->b:Lydb;

    .line 301
    .line 302
    return-void
.end method
