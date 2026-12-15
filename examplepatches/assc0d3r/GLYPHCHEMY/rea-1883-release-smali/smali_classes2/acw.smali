.class public final Lacw;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxh;


# instance fields
.field private final synthetic $cid:I

.field final synthetic a:Lacx;


# direct methods
.method public constructor <init>(Lacx;I)V
    .locals 0

    .line 1
    iput p2, p0, Lacw;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lacw;->a:Lacx;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic a()Ljava/lang/Object;
    .locals 7

    .line 1
    iget v0, p0, Lacw;->$cid:I

    .line 2
    .line 3
    const/16 v1, 0x21

    .line 4
    .line 5
    const-string v2, "! Caching {} and ignoring exception."

    .line 6
    .line 7
    const-string v3, "CXCP"

    .line 8
    .line 9
    const-string v4, "Failed to get "

    .line 10
    .line 11
    if-eqz v0, :cond_9

    .line 12
    .line 13
    const/4 v5, 0x1

    .line 14
    if-eq v0, v5, :cond_6

    .line 15
    .line 16
    const/4 v5, 0x2

    .line 17
    if-eq v0, v5, :cond_3

    .line 18
    .line 19
    iget-object p0, p0, Lacw;->a:Lacx;

    .line 20
    .line 21
    const-string v1, "! Caching false and ignoring exception."

    .line 22
    .line 23
    const/16 v2, 0x22

    .line 24
    .line 25
    const/4 v5, 0x0

    .line 26
    const/4 v6, 0x3

    .line 27
    if-eq v0, v6, :cond_1

    .line 28
    .line 29
    iget-object v0, p0, Lacx;->a:Ljava/lang/String;

    .line 30
    .line 31
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    const-string v6, "#isCaptureProgressSupported"

    .line 36
    .line 37
    invoke-virtual {v0, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    :try_start_0
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 45
    .line 46
    if-lt v6, v2, :cond_0

    .line 47
    .line 48
    iget-object v2, p0, Lacx;->c:Landroid/hardware/camera2/CameraExtensionCharacteristics;

    .line 49
    .line 50
    iget p0, p0, Lacx;->b:I

    .line 51
    .line 52
    invoke-static {v2, p0}, Labq$$ExternalSyntheticApiModelOutline7;->m(Landroid/hardware/camera2/CameraExtensionCharacteristics;I)Z

    .line 53
    .line 54
    .line 55
    move-result p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 56
    goto :goto_0

    .line 57
    :cond_0
    move p0, v5

    .line 58
    :goto_0
    :try_start_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 59
    .line 60
    .line 61
    move v5, p0

    .line 62
    goto :goto_1

    .line 63
    :catchall_0
    move-exception p0

    .line 64
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 65
    .line 66
    .line 67
    throw p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 68
    :catchall_1
    move-exception p0

    .line 69
    invoke-static {v0, v4, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    invoke-static {v3, v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 74
    .line 75
    .line 76
    :goto_1
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    return-object p0

    .line 81
    :cond_1
    iget-object v0, p0, Lacx;->a:Ljava/lang/String;

    .line 82
    .line 83
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    const-string v6, "#isPostviewSupported"

    .line 88
    .line 89
    invoke-virtual {v0, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    :try_start_2
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 94
    .line 95
    .line 96
    sget v6, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 97
    .line 98
    if-lt v6, v2, :cond_2

    .line 99
    .line 100
    iget-object v2, p0, Lacx;->c:Landroid/hardware/camera2/CameraExtensionCharacteristics;

    .line 101
    .line 102
    iget p0, p0, Lacx;->b:I

    .line 103
    .line 104
    invoke-static {v2, p0}, Labq$$ExternalSyntheticApiModelOutline7;->m$1(Landroid/hardware/camera2/CameraExtensionCharacteristics;I)Z

    .line 105
    .line 106
    .line 107
    move-result p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 108
    goto :goto_2

    .line 109
    :cond_2
    move p0, v5

    .line 110
    :goto_2
    :try_start_3
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 111
    .line 112
    .line 113
    move v5, p0

    .line 114
    goto :goto_3

    .line 115
    :catchall_2
    move-exception p0

    .line 116
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 117
    .line 118
    .line 119
    throw p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_3

    .line 120
    :catchall_3
    move-exception p0

    .line 121
    invoke-static {v0, v4, v1}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    invoke-static {v3, v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 126
    .line 127
    .line 128
    :goto_3
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    return-object p0

    .line 133
    :cond_3
    iget-object p0, p0, Lacw;->a:Lacx;

    .line 134
    .line 135
    iget-object v0, p0, Lacx;->a:Ljava/lang/String;

    .line 136
    .line 137
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v0

    .line 141
    const-string v5, "#availableCaptureResultKeys"

    .line 142
    .line 143
    invoke-virtual {v0, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object v0

    .line 147
    :try_start_4
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 151
    .line 152
    if-lt v5, v1, :cond_4

    .line 153
    .line 154
    iget-object v1, p0, Lacx;->c:Landroid/hardware/camera2/CameraExtensionCharacteristics;

    .line 155
    .line 156
    iget p0, p0, Lacx;->b:I

    .line 157
    .line 158
    invoke-static {v1, p0}, Lan$$ExternalSyntheticApiModelOutline0;->m(Landroid/hardware/camera2/CameraExtensionCharacteristics;I)Ljava/util/Set;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    const-string v1, "getAvailableCaptureResultKeys(...)"

    .line 163
    .line 164
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 165
    .line 166
    .line 167
    invoke-static {p0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 168
    .line 169
    .line 170
    move-result-object p0

    .line 171
    goto :goto_4

    .line 172
    :cond_4
    sget-object p0, Lacuq;->a:Lacuq;

    .line 173
    .line 174
    :goto_4
    if-nez p0, :cond_5

    .line 175
    .line 176
    sget-object p0, Lacuq;->a:Lacuq;
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 177
    .line 178
    :cond_5
    :try_start_5
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 179
    .line 180
    .line 181
    return-object p0

    .line 182
    :catchall_4
    move-exception p0

    .line 183
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 184
    .line 185
    .line 186
    throw p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_5

    .line 187
    :catchall_5
    move-exception p0

    .line 188
    invoke-static {v0, v4, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    invoke-static {v3, v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 193
    .line 194
    .line 195
    sget-object p0, Lacuq;->a:Lacuq;

    .line 196
    .line 197
    return-object p0

    .line 198
    :cond_6
    iget-object p0, p0, Lacw;->a:Lacx;

    .line 199
    .line 200
    iget-object v0, p0, Lacx;->a:Ljava/lang/String;

    .line 201
    .line 202
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object v0

    .line 206
    const-string v1, "#extensionKeys"

    .line 207
    .line 208
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 209
    .line 210
    .line 211
    move-result-object v0

    .line 212
    :try_start_6
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 213
    .line 214
    .line 215
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 216
    .line 217
    const/16 v5, 0x23

    .line 218
    .line 219
    if-lt v1, v5, :cond_7

    .line 220
    .line 221
    iget-object v1, p0, Lacx;->c:Landroid/hardware/camera2/CameraExtensionCharacteristics;

    .line 222
    .line 223
    iget p0, p0, Lacx;->b:I

    .line 224
    .line 225
    invoke-static {v1, p0}, Lmr$$ExternalSyntheticApiModelOutline1;->m(Landroid/hardware/camera2/CameraExtensionCharacteristics;I)Ljava/util/Set;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    const-string v1, "getKeys(...)"

    .line 230
    .line 231
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 232
    .line 233
    .line 234
    goto :goto_5

    .line 235
    :cond_7
    sget-object p0, Lacuq;->a:Lacuq;

    .line 236
    .line 237
    :goto_5
    if-nez p0, :cond_8

    .line 238
    .line 239
    sget-object p0, Lacuq;->a:Lacuq;
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_6

    .line 240
    .line 241
    :cond_8
    :try_start_7
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 242
    .line 243
    .line 244
    goto :goto_7

    .line 245
    :catchall_6
    move-exception p0

    .line 246
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 247
    .line 248
    .line 249
    throw p0
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_7

    .line 250
    :catchall_7
    move-exception p0

    .line 251
    invoke-static {v0, v4, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 252
    .line 253
    .line 254
    move-result-object v0

    .line 255
    invoke-static {v3, v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 256
    .line 257
    .line 258
    sget-object p0, Lacuq;->a:Lacuq;

    .line 259
    .line 260
    goto :goto_7

    .line 261
    :cond_9
    iget-object p0, p0, Lacw;->a:Lacx;

    .line 262
    .line 263
    iget-object v0, p0, Lacx;->a:Ljava/lang/String;

    .line 264
    .line 265
    invoke-static {v0}, Laju;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 266
    .line 267
    .line 268
    move-result-object v0

    .line 269
    const-string v5, "#availableCaptureRequestKeys"

    .line 270
    .line 271
    invoke-virtual {v0, v5}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 272
    .line 273
    .line 274
    move-result-object v0

    .line 275
    :try_start_8
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 276
    .line 277
    .line 278
    sget v5, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 279
    .line 280
    if-lt v5, v1, :cond_a

    .line 281
    .line 282
    iget-object v1, p0, Lacx;->c:Landroid/hardware/camera2/CameraExtensionCharacteristics;

    .line 283
    .line 284
    iget p0, p0, Lacx;->b:I

    .line 285
    .line 286
    invoke-static {v1, p0}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/hardware/camera2/CameraExtensionCharacteristics;I)Ljava/util/Set;

    .line 287
    .line 288
    .line 289
    move-result-object p0

    .line 290
    const-string v1, "getAvailableCaptureRequestKeys(...)"

    .line 291
    .line 292
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 293
    .line 294
    .line 295
    invoke-static {p0}, Lzws;->bj(Ljava/lang/Iterable;)Ljava/util/Set;

    .line 296
    .line 297
    .line 298
    move-result-object p0

    .line 299
    goto :goto_6

    .line 300
    :cond_a
    sget-object p0, Lacuq;->a:Lacuq;

    .line 301
    .line 302
    :goto_6
    if-nez p0, :cond_b

    .line 303
    .line 304
    sget-object p0, Lacuq;->a:Lacuq;
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_8

    .line 305
    .line 306
    :cond_b
    :try_start_9
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 307
    .line 308
    .line 309
    goto :goto_7

    .line 310
    :catchall_8
    move-exception p0

    .line 311
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 312
    .line 313
    .line 314
    throw p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_9

    .line 315
    :catchall_9
    move-exception p0

    .line 316
    invoke-static {v0, v4, v2}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v0

    .line 320
    invoke-static {v3, v0, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 321
    .line 322
    .line 323
    sget-object p0, Lacuq;->a:Lacuq;

    .line 324
    .line 325
    :goto_7
    return-object p0
.end method
