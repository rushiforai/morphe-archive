.class public final Lpr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lasq;


# static fields
.field public static final a:Lpr;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lpr;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lpr;->a:Lpr;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Landroid/util/Size;Latk;Lasn;)V
    .locals 3

    .line 1
    const-string p0, "resolution"

    .line 2
    .line 3
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "config"

    .line 7
    .line 8
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p2}, Latk;->y()Lasu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sget-object v1, Lasc;->b:Lasc;

    .line 16
    .line 17
    const-string v2, "emptyBundle(...)"

    .line 18
    .line 19
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 20
    .line 21
    .line 22
    invoke-static {}, Lasu;->e()Lasu;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-virtual {v2}, Lasu;->b()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v0, :cond_0

    .line 31
    .line 32
    iget-object v1, v0, Lasu;->c:Ljava/util/List;

    .line 33
    .line 34
    invoke-virtual {v0}, Lasu;->b()I

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    invoke-virtual {p3, v1}, Lasn;->c(Ljava/util/Collection;)V

    .line 39
    .line 40
    .line 41
    iget-object v1, v0, Lasu;->d:Ljava/util/List;

    .line 42
    .line 43
    invoke-virtual {p3, v1}, Lasn;->e(Ljava/util/List;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Lasu;->f()Ljava/util/List;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    invoke-virtual {p3, v1}, Lasn;->d(Ljava/util/Collection;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v0}, Lasu;->d()Laqz;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    const-string v0, "getImplementationOptions(...)"

    .line 58
    .line 59
    invoke-static {v1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 60
    .line 61
    .line 62
    :cond_0
    iget-object v0, p3, Lasn;->i:Lrdr;

    .line 63
    .line 64
    invoke-virtual {v0, v1}, Lrdr;->n(Laqz;)V

    .line 65
    .line 66
    .line 67
    instance-of v0, p2, Lasd;

    .line 68
    .line 69
    if-eqz v0, :cond_1

    .line 70
    .line 71
    sget-object v0, Lsb;->a:Landroid/util/Rational;

    .line 72
    .line 73
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    sget-object p0, Lro;->a:Lya;

    .line 77
    .line 78
    const-class p0, Landroidx/camera/camera2/compat/quirk/PreviewPixelHDRnetQuirk;

    .line 79
    .line 80
    invoke-static {p0}, Lro;->a(Ljava/lang/Class;)Lase;

    .line 81
    .line 82
    .line 83
    move-result-object p0

    .line 84
    check-cast p0, Landroidx/camera/camera2/compat/quirk/PreviewPixelHDRnetQuirk;

    .line 85
    .line 86
    if-eqz p0, :cond_1

    .line 87
    .line 88
    sget-object p0, Lsb;->a:Landroid/util/Rational;

    .line 89
    .line 90
    new-instance v0, Landroid/util/Rational;

    .line 91
    .line 92
    invoke-virtual {p1}, Landroid/util/Size;->getWidth()I

    .line 93
    .line 94
    .line 95
    move-result v1

    .line 96
    invoke-virtual {p1}, Landroid/util/Size;->getHeight()I

    .line 97
    .line 98
    .line 99
    move-result p1

    .line 100
    invoke-direct {v0, v1, p1}, Landroid/util/Rational;-><init>(II)V

    .line 101
    .line 102
    .line 103
    invoke-static {p0, v0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result p0

    .line 107
    if-nez p0, :cond_1

    .line 108
    .line 109
    new-instance p0, Lsx;

    .line 110
    .line 111
    invoke-direct {p0}, Lsx;-><init>()V

    .line 112
    .line 113
    .line 114
    sget-object p1, Landroid/hardware/camera2/CaptureRequest;->TONEMAP_MODE:Landroid/hardware/camera2/CaptureRequest$Key;

    .line 115
    .line 116
    const-string v0, "TONEMAP_MODE"

    .line 117
    .line 118
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    const/4 v0, 0x2

    .line 122
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 123
    .line 124
    .line 125
    move-result-object v0

    .line 126
    invoke-virtual {p0, p1, v0}, Lsx;->c(Landroid/hardware/camera2/CaptureRequest$Key;Ljava/lang/Object;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p0}, Lsx;->a()Lsy;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    invoke-virtual {p3, p0}, Lasn;->g(Laqz;)V

    .line 134
    .line 135
    .line 136
    :cond_1
    new-instance p0, Lsy;

    .line 137
    .line 138
    invoke-direct {p0, p2}, Lsy;-><init>(Laqz;)V

    .line 139
    .line 140
    .line 141
    invoke-virtual {p0, v2}, Lsy;->a(I)I

    .line 142
    .line 143
    .line 144
    move-result p1

    .line 145
    invoke-virtual {p3, p1}, Lasn;->m(I)V

    .line 146
    .line 147
    .line 148
    invoke-virtual {p0}, Lsy;->e()Landroid/hardware/camera2/CameraDevice$StateCallback;

    .line 149
    .line 150
    .line 151
    move-result-object p1

    .line 152
    if-eqz p1, :cond_2

    .line 153
    .line 154
    invoke-virtual {p3, p1}, Lasn;->f(Landroid/hardware/camera2/CameraDevice$StateCallback;)V

    .line 155
    .line 156
    .line 157
    :cond_2
    invoke-virtual {p0}, Lsy;->j()Landroid/hardware/camera2/CameraCaptureSession$StateCallback;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    if-eqz p1, :cond_3

    .line 162
    .line 163
    invoke-virtual {p3, p1}, Lasn;->i(Landroid/hardware/camera2/CameraCaptureSession$StateCallback;)V

    .line 164
    .line 165
    .line 166
    :cond_3
    invoke-virtual {p0}, Lsy;->h()Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 167
    .line 168
    .line 169
    move-result-object p1

    .line 170
    if-eqz p1, :cond_4

    .line 171
    .line 172
    new-instance v0, Lpp;

    .line 173
    .line 174
    invoke-direct {v0, p1}, Lpp;-><init>(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)V

    .line 175
    .line 176
    .line 177
    invoke-virtual {p3, v0}, Lasn;->o(Laki;)V

    .line 178
    .line 179
    .line 180
    :cond_4
    invoke-virtual {p0}, Lsy;->i()Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;

    .line 181
    .line 182
    .line 183
    move-result-object p1

    .line 184
    if-eqz p1, :cond_5

    .line 185
    .line 186
    new-instance v0, Lpp;

    .line 187
    .line 188
    invoke-direct {v0, p1}, Lpp;-><init>(Landroid/hardware/camera2/CameraCaptureSession$CaptureCallback;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {p3, v0}, Lasn;->p(Laki;)V

    .line 192
    .line 193
    .line 194
    :cond_5
    invoke-interface {p2}, Latk;->c()I

    .line 195
    .line 196
    .line 197
    move-result p1

    .line 198
    invoke-virtual {p3, p1}, Lasn;->l(I)V

    .line 199
    .line 200
    .line 201
    invoke-interface {p2}, Latk;->e()I

    .line 202
    .line 203
    .line 204
    move-result p1

    .line 205
    invoke-virtual {p3, p1}, Lasn;->n(I)V

    .line 206
    .line 207
    .line 208
    invoke-static {}, Larz;->a()Larz;

    .line 209
    .line 210
    .line 211
    move-result-object p1

    .line 212
    invoke-virtual {p0}, Lsy;->f()Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object p2

    .line 216
    if-eqz p2, :cond_6

    .line 217
    .line 218
    sget-object v0, Lsy;->h:Laqw;

    .line 219
    .line 220
    invoke-virtual {p1, v0, p2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 221
    .line 222
    .line 223
    :cond_6
    iget-object p2, p0, Lyf;->q:Laqz;

    .line 224
    .line 225
    sget-object v0, Lsy;->f:Laqw;

    .line 226
    .line 227
    const/4 v1, 0x0

    .line 228
    invoke-interface {p2, v0, v1}, Laqz;->n(Laqw;Ljava/lang/Object;)Ljava/lang/Object;

    .line 229
    .line 230
    .line 231
    move-result-object p2

    .line 232
    check-cast p2, Ljava/lang/Long;

    .line 233
    .line 234
    if-eqz p2, :cond_7

    .line 235
    .line 236
    invoke-virtual {p2}, Ljava/lang/Number;->longValue()J

    .line 237
    .line 238
    .line 239
    move-result-wide v1

    .line 240
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 241
    .line 242
    .line 243
    move-result-object p2

    .line 244
    invoke-virtual {p1, v0, p2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 245
    .line 246
    .line 247
    :cond_7
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 248
    .line 249
    const/16 v0, 0x1f

    .line 250
    .line 251
    if-lt p2, v0, :cond_8

    .line 252
    .line 253
    invoke-virtual {p0}, Lsy;->g()Ljava/util/Set;

    .line 254
    .line 255
    .line 256
    move-result-object p2

    .line 257
    if-eqz p2, :cond_8

    .line 258
    .line 259
    sget-object v0, Lsy;->p:Laqw;

    .line 260
    .line 261
    invoke-virtual {p1, v0, p2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 262
    .line 263
    .line 264
    :cond_8
    sget p2, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 265
    .line 266
    const/16 v0, 0x22

    .line 267
    .line 268
    if-lt p2, v0, :cond_9

    .line 269
    .line 270
    invoke-virtual {p0}, Lsy;->d()Ljava/lang/Integer;

    .line 271
    .line 272
    .line 273
    move-result-object p2

    .line 274
    if-eqz p2, :cond_9

    .line 275
    .line 276
    invoke-virtual {p2}, Ljava/lang/Number;->intValue()I

    .line 277
    .line 278
    .line 279
    move-result p2

    .line 280
    sget-object v0, Lsy;->m:Laqw;

    .line 281
    .line 282
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 283
    .line 284
    .line 285
    move-result-object p2

    .line 286
    invoke-virtual {p1, v0, p2}, Larz;->c(Laqw;Ljava/lang/Object;)V

    .line 287
    .line 288
    .line 289
    :cond_9
    invoke-virtual {p3, p1}, Lasn;->g(Laqz;)V

    .line 290
    .line 291
    .line 292
    invoke-virtual {p0}, Lsy;->b()Lyf;

    .line 293
    .line 294
    .line 295
    move-result-object p0

    .line 296
    invoke-virtual {p3, p0}, Lasn;->g(Laqz;)V

    .line 297
    .line 298
    .line 299
    return-void
.end method
