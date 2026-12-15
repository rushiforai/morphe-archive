.class public final Lbay;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lbax;

.field public static final b:Lbax;


# direct methods
.method static constructor <clinit>()V
    .locals 12

    .line 1
    new-instance v0, Lbaw;

    .line 2
    .line 3
    const/high16 v1, 0x3e800000    # 0.25f

    .line 4
    .line 5
    const v2, 0x3dcccccd    # 0.1f

    .line 6
    .line 7
    .line 8
    const/high16 v3, 0x3f800000    # 1.0f

    .line 9
    .line 10
    invoke-direct {v0, v1, v2, v1, v3}, Lbaw;-><init>(FFFF)V

    .line 11
    .line 12
    .line 13
    new-instance v0, Lbaw;

    .line 14
    .line 15
    const/4 v2, 0x0

    .line 16
    const v4, 0x3f147ae1    # 0.58f

    .line 17
    .line 18
    .line 19
    invoke-direct {v0, v2, v2, v4, v3}, Lbaw;-><init>(FFFF)V

    .line 20
    .line 21
    .line 22
    new-instance v0, Lbaw;

    .line 23
    .line 24
    const v5, 0x3ed70a3d    # 0.42f

    .line 25
    .line 26
    .line 27
    invoke-direct {v0, v5, v2, v3, v3}, Lbaw;-><init>(FFFF)V

    .line 28
    .line 29
    .line 30
    new-instance v0, Lbaw;

    .line 31
    .line 32
    invoke-direct {v0, v5, v2, v4, v3}, Lbaw;-><init>(FFFF)V

    .line 33
    .line 34
    .line 35
    new-instance v0, Lbaw;

    .line 36
    .line 37
    const v4, 0x3df5c28f    # 0.12f

    .line 38
    .line 39
    .line 40
    const v5, 0x3ec7ae14    # 0.39f

    .line 41
    .line 42
    .line 43
    invoke-direct {v0, v4, v2, v5, v2}, Lbaw;-><init>(FFFF)V

    .line 44
    .line 45
    .line 46
    new-instance v0, Lbaw;

    .line 47
    .line 48
    const v4, 0x3f1c28f6    # 0.61f

    .line 49
    .line 50
    .line 51
    const v5, 0x3f6147ae    # 0.88f

    .line 52
    .line 53
    .line 54
    invoke-direct {v0, v4, v3, v5, v3}, Lbaw;-><init>(FFFF)V

    .line 55
    .line 56
    .line 57
    new-instance v0, Lbaw;

    .line 58
    .line 59
    const v4, 0x3ebd70a4    # 0.37f

    .line 60
    .line 61
    .line 62
    const v5, 0x3f2147ae    # 0.63f

    .line 63
    .line 64
    .line 65
    invoke-direct {v0, v4, v2, v5, v3}, Lbaw;-><init>(FFFF)V

    .line 66
    .line 67
    .line 68
    new-instance v0, Lbaw;

    .line 69
    .line 70
    const v4, 0x3f2b851f    # 0.67f

    .line 71
    .line 72
    .line 73
    const v5, 0x3ea3d70a    # 0.32f

    .line 74
    .line 75
    .line 76
    invoke-direct {v0, v5, v2, v4, v2}, Lbaw;-><init>(FFFF)V

    .line 77
    .line 78
    .line 79
    sput-object v0, Lbay;->a:Lbax;

    .line 80
    .line 81
    new-instance v0, Lbaw;

    .line 82
    .line 83
    const v4, 0x3ea8f5c3    # 0.33f

    .line 84
    .line 85
    .line 86
    const v6, 0x3f2e147b    # 0.68f

    .line 87
    .line 88
    .line 89
    invoke-direct {v0, v4, v3, v6, v3}, Lbaw;-><init>(FFFF)V

    .line 90
    .line 91
    .line 92
    sput-object v0, Lbay;->b:Lbax;

    .line 93
    .line 94
    new-instance v0, Lbaw;

    .line 95
    .line 96
    const v4, 0x3f266666    # 0.65f

    .line 97
    .line 98
    .line 99
    const v7, 0x3eb33333    # 0.35f

    .line 100
    .line 101
    .line 102
    invoke-direct {v0, v4, v2, v7, v3}, Lbaw;-><init>(FFFF)V

    .line 103
    .line 104
    .line 105
    new-instance v0, Lbaw;

    .line 106
    .line 107
    const v4, 0x3f47ae14    # 0.78f

    .line 108
    .line 109
    .line 110
    const v7, 0x3f23d70a    # 0.64f

    .line 111
    .line 112
    .line 113
    invoke-direct {v0, v7, v2, v4, v2}, Lbaw;-><init>(FFFF)V

    .line 114
    .line 115
    .line 116
    new-instance v0, Lbaw;

    .line 117
    .line 118
    const v4, 0x3e6147ae    # 0.22f

    .line 119
    .line 120
    .line 121
    const v8, 0x3eb851ec    # 0.36f

    .line 122
    .line 123
    .line 124
    invoke-direct {v0, v4, v3, v8, v3}, Lbaw;-><init>(FFFF)V

    .line 125
    .line 126
    .line 127
    new-instance v0, Lbaw;

    .line 128
    .line 129
    const v4, 0x3f547ae1    # 0.83f

    .line 130
    .line 131
    .line 132
    const v9, 0x3e2e147b    # 0.17f

    .line 133
    .line 134
    .line 135
    invoke-direct {v0, v4, v2, v9, v3}, Lbaw;-><init>(FFFF)V

    .line 136
    .line 137
    .line 138
    new-instance v0, Lbaw;

    .line 139
    .line 140
    const v4, 0x3f0ccccd    # 0.55f

    .line 141
    .line 142
    .line 143
    const v9, 0x3ee66666    # 0.45f

    .line 144
    .line 145
    .line 146
    invoke-direct {v0, v4, v2, v3, v9}, Lbaw;-><init>(FFFF)V

    .line 147
    .line 148
    .line 149
    new-instance v0, Lbaw;

    .line 150
    .line 151
    invoke-direct {v0, v2, v4, v9, v3}, Lbaw;-><init>(FFFF)V

    .line 152
    .line 153
    .line 154
    new-instance v0, Lbaw;

    .line 155
    .line 156
    const v10, 0x3f59999a    # 0.85f

    .line 157
    .line 158
    .line 159
    const v11, 0x3e19999a    # 0.15f

    .line 160
    .line 161
    .line 162
    invoke-direct {v0, v10, v2, v11, v3}, Lbaw;-><init>(FFFF)V

    .line 163
    .line 164
    .line 165
    new-instance v0, Lbaw;

    .line 166
    .line 167
    const v10, 0x3de147ae    # 0.11f

    .line 168
    .line 169
    .line 170
    const/high16 v11, 0x3f000000    # 0.5f

    .line 171
    .line 172
    invoke-direct {v0, v10, v2, v11, v2}, Lbaw;-><init>(FFFF)V

    .line 173
    .line 174
    .line 175
    new-instance v0, Lbaw;

    .line 176
    .line 177
    const v10, 0x3f63d70a    # 0.89f

    .line 178
    .line 179
    .line 180
    invoke-direct {v0, v11, v3, v10, v3}, Lbaw;-><init>(FFFF)V

    .line 181
    .line 182
    .line 183
    new-instance v0, Lbaw;

    .line 184
    .line 185
    invoke-direct {v0, v9, v2, v4, v3}, Lbaw;-><init>(FFFF)V

    .line 186
    .line 187
    .line 188
    new-instance v0, Lbaw;

    .line 189
    .line 190
    const/high16 v4, 0x3f400000    # 0.75f

    .line 191
    .line 192
    invoke-direct {v0, v11, v2, v4, v2}, Lbaw;-><init>(FFFF)V

    .line 193
    .line 194
    .line 195
    new-instance v0, Lbaw;

    .line 196
    .line 197
    invoke-direct {v0, v1, v3, v11, v3}, Lbaw;-><init>(FFFF)V

    .line 198
    .line 199
    .line 200
    new-instance v0, Lbaw;

    .line 201
    .line 202
    const v1, 0x3f428f5c    # 0.76f

    .line 203
    .line 204
    .line 205
    const v4, 0x3e75c28f    # 0.24f

    .line 206
    .line 207
    .line 208
    invoke-direct {v0, v1, v2, v4, v3}, Lbaw;-><init>(FFFF)V

    .line 209
    .line 210
    .line 211
    new-instance v0, Lbaw;

    .line 212
    .line 213
    const v1, 0x3f333333    # 0.7f

    .line 214
    .line 215
    .line 216
    const v4, 0x3f570a3d    # 0.84f

    .line 217
    .line 218
    .line 219
    invoke-direct {v0, v1, v2, v4, v2}, Lbaw;-><init>(FFFF)V

    .line 220
    .line 221
    .line 222
    new-instance v0, Lbaw;

    .line 223
    .line 224
    const v1, 0x3e23d70a    # 0.16f

    .line 225
    .line 226
    .line 227
    const v4, 0x3e99999a    # 0.3f

    .line 228
    .line 229
    .line 230
    invoke-direct {v0, v1, v3, v4, v3}, Lbaw;-><init>(FFFF)V

    .line 231
    .line 232
    .line 233
    new-instance v0, Lbaw;

    .line 234
    .line 235
    const v1, 0x3f5eb852    # 0.87f

    .line 236
    .line 237
    .line 238
    const v4, 0x3e051eb8    # 0.13f

    .line 239
    .line 240
    .line 241
    invoke-direct {v0, v1, v2, v4, v3}, Lbaw;-><init>(FFFF)V

    .line 242
    .line 243
    .line 244
    new-instance v0, Lbaw;

    .line 245
    .line 246
    const v1, 0x3f28f5c3    # 0.66f

    .line 247
    .line 248
    .line 249
    const v4, -0x40f0a3d7    # -0.56f

    .line 250
    .line 251
    .line 252
    invoke-direct {v0, v8, v2, v1, v4}, Lbaw;-><init>(FFFF)V

    .line 253
    .line 254
    .line 255
    new-instance v0, Lbaw;

    .line 256
    .line 257
    const v1, 0x3eae147b    # 0.34f

    .line 258
    .line 259
    .line 260
    const v2, 0x3fc7ae14    # 1.56f

    .line 261
    .line 262
    .line 263
    invoke-direct {v0, v1, v2, v7, v3}, Lbaw;-><init>(FFFF)V

    .line 264
    .line 265
    .line 266
    new-instance v0, Lbaw;

    .line 267
    .line 268
    const v1, -0x40e66666    # -0.6f

    .line 269
    .line 270
    .line 271
    const v2, 0x3fcccccd    # 1.6f

    .line 272
    .line 273
    .line 274
    invoke-direct {v0, v6, v1, v5, v2}, Lbaw;-><init>(FFFF)V

    .line 275
    .line 276
    .line 277
    return-void
.end method
