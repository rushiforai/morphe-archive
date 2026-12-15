.class public Lfhf;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static volatile a:Ldis;

.field public static volatile b:Ldir;


# direct methods
.method public constructor <init>()V
    .locals 0

    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>(Leai;)V
    .locals 0

    .line 13
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([B[C[B)V
    .locals 0

    .line 11
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    return-void
.end method

.method public constructor <init>([I)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance p1, Lix;

    .line 5
    .line 6
    const/4 v0, 0x7

    .line 7
    invoke-direct {p1, p0, v0}, Lix;-><init>(Lfhf;I)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public static A(Ldwb;)Z
    .locals 4

    .line 1
    sget-object v0, Ledr;->a:Ldwa;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Long;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 12
    .line 13
    .line 14
    move-result-wide v0

    .line 15
    const-wide/16 v2, 0x0

    .line 16
    .line 17
    cmp-long p0, v0, v2

    .line 18
    .line 19
    if-lez p0, :cond_0

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    goto :goto_0

    .line 23
    :cond_0
    const/4 p0, 0x0

    .line 24
    :goto_0
    return p0
.end method

.method public static B(Landroid/os/ParcelFileDescriptor;)Z
    .locals 6

    .line 1
    const-string v0, "HUAWEI"

    .line 2
    .line 3
    sget-object v1, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    const/4 v1, 0x1

    .line 10
    if-nez v0, :cond_0

    .line 11
    .line 12
    const-string v0, "HONOR"

    .line 13
    .line 14
    sget-object v2, Landroid/os/Build;->MANUFACTURER:Ljava/lang/String;

    .line 15
    .line 16
    invoke-virtual {v0, v2}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    :cond_0
    invoke-virtual {p0}, Landroid/os/ParcelFileDescriptor;->getStatSize()J

    .line 23
    .line 24
    .line 25
    move-result-wide v2

    .line 26
    const-wide/32 v4, 0x20000000

    .line 27
    .line 28
    .line 29
    cmp-long p0, v2, v4

    .line 30
    .line 31
    if-lez p0, :cond_1

    .line 32
    .line 33
    const/4 v1, 0x0

    .line 34
    :cond_1
    return v1
.end method

.method public static C(Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;)Z
    .locals 1

    .line 1
    sget-object v0, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->UNKNOWN:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public static D([BIILandroid/graphics/BitmapFactory$Options;Leda;)Landroid/graphics/Bitmap;
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x22

    .line 4
    .line 5
    if-ne v0, v1, :cond_3

    .line 6
    .line 7
    invoke-static {p3}, Lecw;->a(Landroid/graphics/BitmapFactory$Options;)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    invoke-static {p4}, Lfhf;->G(Leda;)Z

    .line 14
    .line 15
    .line 16
    move-result p4

    .line 17
    if-eqz p4, :cond_3

    .line 18
    .line 19
    iget-object p4, p3, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 20
    .line 21
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-ne p4, v0, :cond_0

    .line 26
    .line 27
    const/4 p4, 0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 p4, 0x0

    .line 30
    :goto_0
    const-string v0, ""

    .line 31
    .line 32
    invoke-static {p4, v0}, Ldtk;->n(ZLjava/lang/String;)V

    .line 33
    .line 34
    .line 35
    sget-object p4, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 36
    .line 37
    iput-object p4, p3, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 38
    .line 39
    const/4 p4, 0x0

    .line 40
    :try_start_0
    invoke-static {p0, p1, p2, p3}, Landroid/graphics/BitmapFactory;->decodeByteArray([BIILandroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 41
    .line 42
    .line 43
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 44
    if-nez p0, :cond_1

    .line 45
    .line 46
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    :try_start_1
    invoke-static {p0}, Lfhf;->F(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;

    .line 52
    .line 53
    .line 54
    move-result-object p4
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 55
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->recycle()V

    .line 56
    .line 57
    .line 58
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_1
    iput-object p0, p3, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 63
    .line 64
    goto :goto_3

    .line 65
    :catchall_0
    move-exception p1

    .line 66
    move-object p4, p0

    .line 67
    goto :goto_2

    .line 68
    :catchall_1
    move-exception p1

    .line 69
    :goto_2
    if-eqz p4, :cond_2

    .line 70
    .line 71
    invoke-virtual {p4}, Landroid/graphics/Bitmap;->recycle()V

    .line 72
    .line 73
    .line 74
    :cond_2
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    iput-object p0, p3, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 79
    .line 80
    throw p1

    .line 81
    :cond_3
    invoke-static {p0, p1, p2, p3}, Landroid/graphics/BitmapFactory;->decodeByteArray([BIILandroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 82
    .line 83
    .line 84
    move-result-object p4

    .line 85
    :goto_3
    return-object p4
.end method

.method public static E(Ljava/io/InputStream;Landroid/graphics/BitmapFactory$Options;Leda;)Landroid/graphics/Bitmap;
    .locals 3

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x22

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-ne v0, v1, :cond_3

    .line 7
    .line 8
    invoke-static {p1}, Lecw;->a(Landroid/graphics/BitmapFactory$Options;)Z

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-eqz v0, :cond_3

    .line 13
    .line 14
    invoke-static {p2}, Lfhf;->G(Leda;)Z

    .line 15
    .line 16
    .line 17
    move-result p2

    .line 18
    if-eqz p2, :cond_3

    .line 19
    .line 20
    iget-object p2, p1, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 21
    .line 22
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    if-ne p2, v0, :cond_0

    .line 27
    .line 28
    const/4 p2, 0x1

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 p2, 0x0

    .line 31
    :goto_0
    const-string v0, ""

    .line 32
    .line 33
    invoke-static {p2, v0}, Ldtk;->n(ZLjava/lang/String;)V

    .line 34
    .line 35
    .line 36
    sget-object p2, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 37
    .line 38
    iput-object p2, p1, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 39
    .line 40
    :try_start_0
    invoke-static {p0, v2, p1}, Landroid/graphics/BitmapFactory;->decodeStream(Ljava/io/InputStream;Landroid/graphics/Rect;Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 41
    .line 42
    .line 43
    move-result-object p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 44
    if-nez p0, :cond_1

    .line 45
    .line 46
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    goto :goto_1

    .line 51
    :cond_1
    :try_start_1
    invoke-static {p0}, Lfhf;->F(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;

    .line 52
    .line 53
    .line 54
    move-result-object v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 55
    invoke-virtual {p0}, Landroid/graphics/Bitmap;->recycle()V

    .line 56
    .line 57
    .line 58
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    :goto_1
    iput-object p0, p1, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 63
    .line 64
    goto :goto_3

    .line 65
    :catchall_0
    move-exception p2

    .line 66
    move-object v2, p0

    .line 67
    goto :goto_2

    .line 68
    :catchall_1
    move-exception p2

    .line 69
    :goto_2
    if-eqz v2, :cond_2

    .line 70
    .line 71
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->recycle()V

    .line 72
    .line 73
    .line 74
    :cond_2
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    iput-object p0, p1, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 79
    .line 80
    throw p2

    .line 81
    :cond_3
    invoke-static {p0, v2, p1}, Landroid/graphics/BitmapFactory;->decodeStream(Ljava/io/InputStream;Landroid/graphics/Rect;Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    :goto_3
    return-object v2
.end method

.method public static F(Landroid/graphics/Bitmap;)Landroid/graphics/Bitmap;
    .locals 8

    .line 1
    invoke-static {p0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Bitmap;)Landroid/graphics/Gainmap;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_2

    .line 7
    .line 8
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Gainmap;)Landroid/graphics/Bitmap;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getConfig()Landroid/graphics/Bitmap$Config;

    .line 13
    .line 14
    .line 15
    move-result-object v2

    .line 16
    sget-object v3, Landroid/graphics/Bitmap$Config;->ALPHA_8:Landroid/graphics/Bitmap$Config;

    .line 17
    .line 18
    if-ne v2, v3, :cond_2

    .line 19
    .line 20
    sget-object v2, Lecu;->a:Landroid/graphics/ColorMatrixColorFilter;

    .line 21
    .line 22
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Gainmap;)Landroid/graphics/Bitmap;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getConfig()Landroid/graphics/Bitmap$Config;

    .line 27
    .line 28
    .line 29
    move-result-object v3

    .line 30
    sget-object v4, Landroid/graphics/Bitmap$Config;->ALPHA_8:Landroid/graphics/Bitmap$Config;

    .line 31
    .line 32
    if-ne v3, v4, :cond_1

    .line 33
    .line 34
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getConfig()Landroid/graphics/Bitmap$Config;

    .line 35
    .line 36
    .line 37
    move-result-object v3

    .line 38
    sget-object v4, Landroid/graphics/Bitmap$Config;->ALPHA_8:Landroid/graphics/Bitmap$Config;

    .line 39
    .line 40
    const/4 v5, 0x1

    .line 41
    if-ne v3, v4, :cond_0

    .line 42
    .line 43
    move v3, v5

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move v3, v1

    .line 46
    :goto_0
    const-string v4, ""

    .line 47
    .line 48
    invoke-static {v3, v4}, Ldtk;->n(ZLjava/lang/String;)V

    .line 49
    .line 50
    .line 51
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getWidth()I

    .line 52
    .line 53
    .line 54
    move-result v3

    .line 55
    invoke-virtual {v2}, Landroid/graphics/Bitmap;->getHeight()I

    .line 56
    .line 57
    .line 58
    move-result v4

    .line 59
    sget-object v6, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 60
    .line 61
    invoke-static {v3, v4, v6}, Landroid/graphics/Bitmap;->createBitmap(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    new-instance v4, Landroid/graphics/Canvas;

    .line 66
    .line 67
    invoke-direct {v4, v3}, Landroid/graphics/Canvas;-><init>(Landroid/graphics/Bitmap;)V

    .line 68
    .line 69
    .line 70
    new-instance v6, Landroid/graphics/Paint;

    .line 71
    .line 72
    invoke-direct {v6}, Landroid/graphics/Paint;-><init>()V

    .line 73
    .line 74
    .line 75
    sget-object v7, Lecu;->a:Landroid/graphics/ColorMatrixColorFilter;

    .line 76
    .line 77
    invoke-virtual {v6, v7}, Landroid/graphics/Paint;->setColorFilter(Landroid/graphics/ColorFilter;)Landroid/graphics/ColorFilter;

    .line 78
    .line 79
    .line 80
    const/4 v7, 0x0

    .line 81
    invoke-virtual {v4, v2, v7, v7, v6}, Landroid/graphics/Canvas;->drawBitmap(Landroid/graphics/Bitmap;FFLandroid/graphics/Paint;)V

    .line 82
    .line 83
    .line 84
    const/4 v2, 0x0

    .line 85
    invoke-virtual {v4, v2}, Landroid/graphics/Canvas;->setBitmap(Landroid/graphics/Bitmap;)V

    .line 86
    .line 87
    .line 88
    new-instance v2, Landroid/graphics/Gainmap;

    .line 89
    .line 90
    invoke-direct {v2, v3}, Landroid/graphics/Gainmap;-><init>(Landroid/graphics/Bitmap;)V

    .line 91
    .line 92
    .line 93
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/graphics/Gainmap;)[F

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    aget v4, v3, v1

    .line 98
    .line 99
    aget v6, v3, v5

    .line 100
    .line 101
    const/4 v7, 0x2

    .line 102
    aget v3, v3, v7

    .line 103
    .line 104
    invoke-static {v2, v4, v6, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/graphics/Gainmap;FFF)V

    .line 105
    .line 106
    .line 107
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m$4(Landroid/graphics/Gainmap;)[F

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    aget v4, v3, v1

    .line 112
    .line 113
    aget v6, v3, v5

    .line 114
    .line 115
    aget v3, v3, v7

    .line 116
    .line 117
    invoke-static {v2, v4, v6, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/Gainmap;FFF)V

    .line 118
    .line 119
    .line 120
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Gainmap;)[F

    .line 121
    .line 122
    .line 123
    move-result-object v3

    .line 124
    aget v4, v3, v1

    .line 125
    .line 126
    aget v6, v3, v5

    .line 127
    .line 128
    aget v3, v3, v7

    .line 129
    .line 130
    invoke-static {v2, v4, v6, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/graphics/Gainmap;FFF)V

    .line 131
    .line 132
    .line 133
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/Gainmap;)[F

    .line 134
    .line 135
    .line 136
    move-result-object v3

    .line 137
    aget v4, v3, v1

    .line 138
    .line 139
    aget v6, v3, v5

    .line 140
    .line 141
    aget v3, v3, v7

    .line 142
    .line 143
    invoke-static {v2, v4, v6, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m$3(Landroid/graphics/Gainmap;FFF)V

    .line 144
    .line 145
    .line 146
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m$2(Landroid/graphics/Gainmap;)[F

    .line 147
    .line 148
    .line 149
    move-result-object v3

    .line 150
    aget v4, v3, v1

    .line 151
    .line 152
    aget v5, v3, v5

    .line 153
    .line 154
    aget v3, v3, v7

    .line 155
    .line 156
    invoke-static {v2, v4, v5, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Gainmap;FFF)V

    .line 157
    .line 158
    .line 159
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Gainmap;)F

    .line 160
    .line 161
    .line 162
    move-result v3

    .line 163
    invoke-static {v2, v3}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Gainmap;F)V

    .line 164
    .line 165
    .line 166
    invoke-static {v0}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/Gainmap;)F

    .line 167
    .line 168
    .line 169
    move-result v0

    .line 170
    invoke-static {v2, v0}, Laov$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/graphics/Gainmap;F)V

    .line 171
    .line 172
    .line 173
    move-object v0, v2

    .line 174
    :cond_1
    invoke-static {p0, v0}, Laov$$ExternalSyntheticApiModelOutline0;->m(Landroid/graphics/Bitmap;Landroid/graphics/Gainmap;)V

    .line 175
    .line 176
    .line 177
    :cond_2
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 178
    .line 179
    .line 180
    move-result-object v0

    .line 181
    invoke-virtual {p0, v0, v1}, Landroid/graphics/Bitmap;->copy(Landroid/graphics/Bitmap$Config;Z)Landroid/graphics/Bitmap;

    .line 182
    .line 183
    .line 184
    move-result-object p0

    .line 185
    return-object p0
.end method

.method public static G(Leda;)Z
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p0}, Leda;->e()Z

    .line 2
    .line 3
    .line 4
    move-result p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    const/4 p0, 0x0

    .line 7
    :goto_0
    return p0
.end method

.method public static H(ILjava/nio/ByteBuffer;)I
    .locals 1

    .line 1
    const/4 v0, 0x4

    .line 2
    invoke-static {p0, v0, p1}, Lfhf;->bR(IILjava/nio/ByteBuffer;)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, -0x1

    .line 14
    :goto_0
    return p0
.end method

.method public static I(ILjava/nio/ByteBuffer;)S
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    invoke-static {p0, v0, p1}, Lfhf;->bR(IILjava/nio/ByteBuffer;)Z

    .line 3
    .line 4
    .line 5
    move-result v0

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, -0x1

    .line 14
    :goto_0
    return p0
.end method

.method public static synthetic J(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_4

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_3

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p0, v0, :cond_2

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    const/4 v0, 0x5

    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    const-string p0, "FINISHED"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const-string p0, "ENCODE"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const-string p0, "SOURCE"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_2
    const-string p0, "DATA_CACHE"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_3
    const-string p0, "RESOURCE_CACHE"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_4
    const-string p0, "INITIALIZE"

    .line 32
    .line 33
    :goto_0
    return-object p0
.end method

.method public static K(Landroid/net/Uri;Landroid/content/ContentResolver;)Landroid/content/res/AssetFileDescriptor;
    .locals 2

    .line 1
    const-string v0, "r"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-static {p1, p0, v0, v1}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/content/ContentResolver;Landroid/net/Uri;Ljava/lang/String;Landroid/os/CancellationSignal;)Landroid/content/res/AssetFileDescriptor;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public static L()Z
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x1e

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline0;->m(I)I

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/16 v1, 0x11

    .line 12
    .line 13
    if-lt v0, v1, :cond_0

    .line 14
    .line 15
    const/4 v0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 v0, 0x0

    .line 18
    :goto_0
    return v0
.end method

.method public static M(Landroid/net/Uri;)Z
    .locals 2

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    const-string v0, "content"

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/net/Uri;->getScheme()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0}, Landroid/net/Uri;->getAuthority()Ljava/lang/String;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    const-string v0, "media"

    .line 20
    .line 21
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-eqz p0, :cond_0

    .line 26
    .line 27
    const/4 p0, 0x1

    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const/4 p0, 0x0

    .line 30
    :goto_0
    return p0
.end method

.method public static N(II)Z
    .locals 1

    .line 1
    const/high16 v0, -0x80000000

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    if-eq p1, v0, :cond_0

    .line 6
    .line 7
    const/16 v0, 0x200

    .line 8
    .line 9
    if-gt p0, v0, :cond_0

    .line 10
    .line 11
    const/16 p0, 0x180

    .line 12
    .line 13
    if-gt p1, p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method

.method public static O(Landroid/net/Uri;)Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Landroid/net/Uri;->getPathSegments()Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    const-string v0, "video"

    .line 6
    .line 7
    invoke-interface {p0, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public static P(Ljava/util/List;Ljava/nio/ByteBuffer;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->UNKNOWN:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    new-instance v0, Ldvq;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    invoke-direct {v0, p1, v1}, Ldvq;-><init>(Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-static {p0, v0}, Lfhf;->bT(Ljava/util/List;Ldvw;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    :goto_0
    return-object p0
.end method

.method public static Q(Ljava/util/List;Ldvu;)Z
    .locals 4

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    :goto_0
    if-ge v2, v0, :cond_1

    .line 8
    .line 9
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    check-cast v3, Ldvp;

    .line 14
    .line 15
    invoke-interface {p1, v3}, Ldvu;->a(Ldvp;)Z

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-eqz v3, :cond_0

    .line 20
    .line 21
    const/4 v1, 0x1

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    :goto_1
    return v1
.end method

.method public static R(Ljava/util/List;Ldwy;Ldyz;)I
    .locals 2

    .line 1
    new-instance v0, Ldvs;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    invoke-direct {v0, p1, p2, v1}, Ldvs;-><init>(Ldwy;Ldyz;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p0, v0}, Lfhf;->bS(Ljava/util/List;Ldvv;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    return p0
.end method

.method public static S(Ljava/util/List;Ljava/io/InputStream;Ldyz;)I
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, -0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-virtual {p1}, Ljava/io/InputStream;->markSupported()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_1

    .line 10
    .line 11
    new-instance v0, Ledg;

    .line 12
    .line 13
    invoke-direct {v0, p1, p2}, Ledg;-><init>(Ljava/io/InputStream;Ldyz;)V

    .line 14
    .line 15
    .line 16
    move-object p1, v0

    .line 17
    :cond_1
    const/high16 v0, 0x500000

    .line 18
    .line 19
    invoke-virtual {p1, v0}, Ljava/io/InputStream;->mark(I)V

    .line 20
    .line 21
    .line 22
    new-instance v0, Ldvs;

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    invoke-direct {v0, p1, p2, v1}, Ldvs;-><init>(Ljava/lang/Object;Ldyz;I)V

    .line 26
    .line 27
    .line 28
    invoke-static {p0, v0}, Lfhf;->bS(Ljava/util/List;Ldvv;)I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    :goto_0
    return p0
.end method

.method public static T(Ljava/util/List;Ljava/nio/ByteBuffer;Ldyz;)I
    .locals 2

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const/4 p0, -0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    new-instance v0, Ldvs;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-direct {v0, p1, p2, v1}, Ldvs;-><init>(Ljava/lang/Object;Ldyz;I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, v0}, Lfhf;->bS(Ljava/util/List;Ldvv;)I

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    :goto_0
    return p0
.end method

.method public static U(Ljava/util/List;Ldwy;Ldyz;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;
    .locals 1

    .line 1
    new-instance v0, Ldvr;

    .line 2
    .line 3
    invoke-direct {v0, p1, p2}, Ldvr;-><init>(Ldwy;Ldyz;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0, v0}, Lfhf;->bT(Ljava/util/List;Ldvw;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    return-object p0
.end method

.method public static V(Ljava/util/List;Ljava/io/InputStream;Ldyz;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    sget-object p0, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->UNKNOWN:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 4
    .line 5
    goto :goto_0

    .line 6
    :cond_0
    invoke-virtual {p1}, Ljava/io/InputStream;->markSupported()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_1

    .line 11
    .line 12
    new-instance v0, Ledg;

    .line 13
    .line 14
    invoke-direct {v0, p1, p2}, Ledg;-><init>(Ljava/io/InputStream;Ldyz;)V

    .line 15
    .line 16
    .line 17
    move-object p1, v0

    .line 18
    :cond_1
    const/high16 p2, 0x500000

    .line 19
    .line 20
    invoke-virtual {p1, p2}, Ljava/io/InputStream;->mark(I)V

    .line 21
    .line 22
    .line 23
    new-instance p2, Ldvq;

    .line 24
    .line 25
    const/4 v0, 0x1

    .line 26
    invoke-direct {p2, p1, v0}, Ldvq;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-static {p0, p2}, Lfhf;->bT(Ljava/util/List;Ldvw;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    :goto_0
    return-object p0
.end method

.method public static synthetic W(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_4

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_3

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p0, v0, :cond_2

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    const/4 v0, 0x5

    .line 14
    if-eq p0, v0, :cond_0

    .line 15
    .line 16
    const-string p0, "null"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const-string p0, "MEMORY_CACHE"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const-string p0, "RESOURCE_DISK_CACHE"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_2
    const-string p0, "DATA_DISK_CACHE"

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_3
    const-string p0, "REMOTE"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_4
    const-string p0, "LOCAL"

    .line 32
    .line 33
    :goto_0
    return-object p0
.end method

.method public static X(Landroid/os/Bundle;Ljava/lang/String;)Landroid/os/Bundle;
    .locals 1

    .line 1
    const-string v0, "packageName"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Landroid/os/Bundle;

    .line 7
    .line 8
    if-nez p0, :cond_0

    .line 9
    .line 10
    sget-object p0, Landroid/os/Bundle;->EMPTY:Landroid/os/Bundle;

    .line 11
    .line 12
    :cond_0
    invoke-direct {v0, p0}, Landroid/os/Bundle;-><init>(Landroid/os/Bundle;)V

    .line 13
    .line 14
    .line 15
    const-string p0, "com.android.personalcontext.ace.extra.CLIENT_PACKAGE"

    .line 16
    .line 17
    invoke-virtual {v0, p0, p1}, Landroid/os/Bundle;->putString(Ljava/lang/String;Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    return-object v0
.end method

.method public static Y(Ljava/util/Collection;Lacxs;)Ljava/lang/String;
    .locals 6

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v4, Ldmu;

    .line 7
    .line 8
    const/16 v0, 0x11

    .line 9
    .line 10
    invoke-direct {v4, p1, v0}, Ldmu;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    const/4 v3, 0x0

    .line 14
    const/16 v5, 0x1e

    .line 15
    .line 16
    const-string v1, ", "

    .line 17
    .line 18
    const/4 v2, 0x0

    .line 19
    move-object v0, p0

    .line 20
    invoke-static/range {v0 .. v5}, Lzws;->br(Ljava/lang/Iterable;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Ljava/lang/CharSequence;Lacxs;I)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public static Z(Landroid/service/personalcontext/insight/ContextInsight;Ljava/lang/String;)Ldsc;
    .locals 1

    .line 1
    const-string v0, "label"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ldsc;

    .line 7
    .line 8
    invoke-direct {v0, p1, p0}, Ldsc;-><init>(Ljava/lang/String;Landroid/service/personalcontext/insight/ContextInsight;)V

    .line 9
    .line 10
    .line 11
    return-object v0
.end method

.method public static a(Ljava/util/List;Ljava/util/Set;)Lwyx;
    .locals 3

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {v0}, Lwyx;->f(I)Lwys;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_1

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    check-cast v1, Lsib;

    .line 24
    .line 25
    iget-object v2, v1, Lsib;->c:Ljava/lang/String;

    .line 26
    .line 27
    invoke-interface {p1, v2}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 28
    .line 29
    .line 30
    move-result v2

    .line 31
    if-nez v2, :cond_0

    .line 32
    .line 33
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    :cond_0
    goto :goto_0

    .line 37
    :cond_1
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0
.end method

.method public static aA(Lddu;Ljava/lang/Object;)Lddu;
    .locals 3

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    new-instance p0, Lddu;

    .line 4
    .line 5
    invoke-direct {p0}, Lddu;-><init>()V

    .line 6
    .line 7
    .line 8
    :cond_0
    const/16 v0, 0x1000

    .line 9
    .line 10
    invoke-virtual {p0, v0}, Ldds;->g(I)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const/16 v1, 0x800

    .line 15
    .line 16
    const/4 v2, 0x1

    .line 17
    if-eqz v0, :cond_1

    .line 18
    .line 19
    invoke-virtual {p0, v1, v2}, Ldds;->e(IZ)V

    .line 20
    .line 21
    .line 22
    :cond_1
    invoke-virtual {p0, v1}, Ldds;->g(I)Z

    .line 23
    .line 24
    .line 25
    move-result v0

    .line 26
    const/16 v1, 0x400

    .line 27
    .line 28
    if-eqz v0, :cond_2

    .line 29
    .line 30
    invoke-virtual {p0, v1, v2}, Ldds;->e(IZ)V

    .line 31
    .line 32
    .line 33
    :cond_2
    invoke-virtual {p0, v1}, Ldds;->g(I)Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-eqz v0, :cond_3

    .line 38
    .line 39
    const/16 v0, 0x200

    .line 40
    .line 41
    invoke-virtual {p0, v0, v2}, Ldds;->e(IZ)V

    .line 42
    .line 43
    .line 44
    :cond_3
    invoke-virtual {p0}, Lddu;->c()Z

    .line 45
    .line 46
    .line 47
    move-result v0

    .line 48
    if-eqz v0, :cond_4

    .line 49
    .line 50
    if-eqz p1, :cond_4

    .line 51
    .line 52
    check-cast p1, Ljava/lang/String;

    .line 53
    .line 54
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 55
    .line 56
    .line 57
    move-result p1

    .line 58
    if-lez p1, :cond_4

    .line 59
    .line 60
    new-instance p0, Ldda;

    .line 61
    .line 62
    const-string p1, "Structs and arrays can\'t have values"

    .line 63
    .line 64
    const/16 v0, 0x67

    .line 65
    .line 66
    invoke-direct {p0, p1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 67
    .line 68
    .line 69
    throw p0

    .line 70
    :cond_4
    iget p1, p0, Ldds;->a:I

    .line 71
    .line 72
    invoke-virtual {p0, p1}, Lddu;->d(I)V

    .line 73
    .line 74
    .line 75
    return-object p0
.end method

.method public static aB(Lddl;Ljava/lang/String;Ljava/lang/String;)V
    .locals 3

    .line 1
    new-instance v0, Lddl;

    .line 2
    .line 3
    const-string v1, "[]"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, p2, v2}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 7
    .line 8
    .line 9
    new-instance p2, Lddl;

    .line 10
    .line 11
    const-string v1, "xml:lang"

    .line 12
    .line 13
    invoke-direct {p2, v1, p1, v2}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0, p2}, Lddl;->l(Lddl;)V

    .line 17
    .line 18
    .line 19
    iget-object p1, p2, Lddl;->b:Ljava/lang/String;

    .line 20
    .line 21
    const-string p2, "x-default"

    .line 22
    .line 23
    invoke-virtual {p2, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result p1

    .line 27
    if-nez p1, :cond_0

    .line 28
    .line 29
    invoke-virtual {p0, v0}, Lddl;->k(Lddl;)V

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    invoke-virtual {p0, v0}, Lddl;->u(Lddl;)V

    .line 34
    .line 35
    .line 36
    :goto_0
    return-void
.end method

.method static aC(Lddl;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lddl;->c:Lddl;

    .line 2
    .line 3
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/16 v2, 0x20

    .line 8
    .line 9
    invoke-virtual {v1, v2}, Ldds;->g(I)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0, p0}, Lddl;->p(Lddl;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    invoke-virtual {v0, p0}, Lddl;->n(Lddl;)V

    .line 20
    .line 21
    .line 22
    :goto_0
    invoke-virtual {v0}, Lddl;->s()Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-nez p0, :cond_1

    .line 27
    .line 28
    invoke-virtual {v0}, Lddl;->g()Lddu;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    const/high16 v1, -0x80000000

    .line 33
    .line 34
    invoke-virtual {p0, v1}, Ldds;->g(I)Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    if-eqz p0, :cond_1

    .line 39
    .line 40
    iget-object p0, v0, Lddl;->c:Lddl;

    .line 41
    .line 42
    invoke-virtual {p0, v0}, Lddl;->n(Lddl;)V

    .line 43
    .line 44
    .line 45
    :cond_1
    return-void
.end method

.method public static aD(Lddl;)V
    .locals 5

    .line 1
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/16 v1, 0x1000

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ldds;->g(I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    const/4 v0, 0x2

    .line 14
    move v1, v0

    .line 15
    :goto_0
    invoke-virtual {p0}, Lddl;->a()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-gt v1, v2, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0, v1}, Lddl;->e(I)Lddl;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v2}, Lddl;->t()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_0

    .line 30
    .line 31
    const/4 v3, 0x1

    .line 32
    invoke-virtual {v2, v3}, Lddl;->f(I)Lddl;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    iget-object v3, v3, Lddl;->b:Ljava/lang/String;

    .line 37
    .line 38
    const-string v4, "x-default"

    .line 39
    .line 40
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 41
    .line 42
    .line 43
    move-result v3

    .line 44
    if-eqz v3, :cond_0

    .line 45
    .line 46
    :try_start_0
    invoke-virtual {p0}, Lddl;->j()Ljava/util/List;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    add-int/lit8 v4, v1, -0x1

    .line 51
    .line 52
    invoke-interface {v3, v4}, Ljava/util/List;->remove(I)Ljava/lang/Object;

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0}, Lddl;->m()V

    .line 56
    .line 57
    .line 58
    invoke-virtual {p0, v2}, Lddl;->u(Lddl;)V
    :try_end_0
    .catch Ldda; {:try_start_0 .. :try_end_0} :catch_0

    .line 59
    .line 60
    .line 61
    :catch_0
    if-ne v1, v0, :cond_1

    .line 62
    .line 63
    invoke-virtual {p0, v0}, Lddl;->e(I)Lddl;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    iget-object v0, v2, Lddl;->b:Ljava/lang/String;

    .line 68
    .line 69
    iput-object v0, p0, Lddl;->b:Ljava/lang/String;

    .line 70
    .line 71
    goto :goto_1

    .line 72
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_1
    :goto_1
    return-void
.end method

.method public static aE(Lddi;Lddl;Lorg/w3c/dom/Node;ZLddt;)V
    .locals 8

    .line 1
    invoke-static {p2}, Lfhf;->cj(Lorg/w3c/dom/Node;)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, 0x8

    .line 6
    .line 7
    const/16 v2, 0xca

    .line 8
    .line 9
    if-eq v0, v1, :cond_0

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    new-instance p0, Ldda;

    .line 14
    .line 15
    const-string p1, "Node element must be rdf:Description or typed node"

    .line 16
    .line 17
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 18
    .line 19
    .line 20
    throw p0

    .line 21
    :cond_0
    const/16 v1, 0xcb

    .line 22
    .line 23
    if-eqz p3, :cond_1

    .line 24
    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    new-instance p0, Ldda;

    .line 28
    .line 29
    const-string p1, "Top level typed node not allowed"

    .line 30
    .line 31
    invoke-direct {p0, p1, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 32
    .line 33
    .line 34
    throw p0

    .line 35
    :cond_1
    const/4 v0, 0x0

    .line 36
    move v3, v0

    .line 37
    :goto_0
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 38
    .line 39
    .line 40
    move-result-object v4

    .line 41
    invoke-interface {v4}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 42
    .line 43
    .line 44
    move-result v4

    .line 45
    if-ge v0, v4, :cond_8

    .line 46
    .line 47
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    invoke-interface {v4, v0}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    const-string v6, "xmlns"

    .line 60
    .line 61
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result v5

    .line 65
    if-nez v5, :cond_7

    .line 66
    .line 67
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    if-nez v5, :cond_2

    .line 72
    .line 73
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v5

    .line 77
    invoke-virtual {v6, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 78
    .line 79
    .line 80
    move-result v5

    .line 81
    if-nez v5, :cond_7

    .line 82
    .line 83
    :cond_2
    invoke-static {v4}, Lfhf;->cj(Lorg/w3c/dom/Node;)I

    .line 84
    .line 85
    .line 86
    move-result v5

    .line 87
    if-eqz v5, :cond_6

    .line 88
    .line 89
    const/4 v6, 0x6

    .line 90
    const/4 v7, 0x3

    .line 91
    if-eq v5, v6, :cond_3

    .line 92
    .line 93
    const/4 v6, 0x2

    .line 94
    if-eq v5, v6, :cond_3

    .line 95
    .line 96
    if-eq v5, v7, :cond_3

    .line 97
    .line 98
    new-instance p0, Ldda;

    .line 99
    .line 100
    const-string p1, "Invalid nodeElement attribute"

    .line 101
    .line 102
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 103
    .line 104
    .line 105
    throw p0

    .line 106
    :cond_3
    if-gtz v3, :cond_5

    .line 107
    .line 108
    const/4 v3, 0x1

    .line 109
    if-eqz p3, :cond_7

    .line 110
    .line 111
    if-ne v5, v7, :cond_7

    .line 112
    .line 113
    iget-object v5, p1, Lddl;->a:Ljava/lang/String;

    .line 114
    .line 115
    if-eqz v5, :cond_4

    .line 116
    .line 117
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 118
    .line 119
    .line 120
    move-result v6

    .line 121
    if-lez v6, :cond_4

    .line 122
    .line 123
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object v4

    .line 127
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 128
    .line 129
    .line 130
    move-result v4

    .line 131
    if-nez v4, :cond_7

    .line 132
    .line 133
    new-instance p0, Ldda;

    .line 134
    .line 135
    const-string p1, "Mismatched top level rdf:about values"

    .line 136
    .line 137
    invoke-direct {p0, p1, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 138
    .line 139
    .line 140
    throw p0

    .line 141
    :cond_4
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object v4

    .line 145
    iput-object v4, p1, Lddl;->a:Ljava/lang/String;

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_5
    new-instance p0, Ldda;

    .line 149
    .line 150
    const-string p1, "Mutally exclusive about, ID, nodeID attributes"

    .line 151
    .line 152
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 153
    .line 154
    .line 155
    throw p0

    .line 156
    :cond_6
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v5

    .line 160
    invoke-static {p0, p1, v4, v5, p3}, Lfhf;->ck(Lddi;Lddl;Lorg/w3c/dom/Node;Ljava/lang/String;Z)Lddl;

    .line 161
    .line 162
    .line 163
    :cond_7
    :goto_1
    add-int/lit8 v0, v0, 0x1

    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_8
    invoke-static {p0, p1, p2, p3, p4}, Lfhf;->co(Lddi;Lddl;Lorg/w3c/dom/Node;ZLddt;)V

    .line 167
    .line 168
    .line 169
    return-void
.end method

.method public static aF(Lorg/w3c/dom/Node;)Z
    .locals 3

    .line 1
    invoke-interface {p0}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x3

    .line 6
    const/4 v2, 0x0

    .line 7
    if-ne v0, v1, :cond_1

    .line 8
    .line 9
    invoke-interface {p0}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    move v0, v2

    .line 14
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-ge v0, v1, :cond_0

    .line 19
    .line 20
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 21
    .line 22
    .line 23
    move-result v1

    .line 24
    invoke-static {v1}, Ljava/lang/Character;->isWhitespace(C)Z

    .line 25
    .line 26
    .line 27
    move-result v1

    .line 28
    if-eqz v1, :cond_1

    .line 29
    .line 30
    add-int/lit8 v0, v0, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/4 v2, 0x1

    .line 34
    :cond_1
    return v2
.end method

.method public static aG(Ljava/lang/String;)V
    .locals 2

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    return-void

    .line 10
    :cond_0
    new-instance p0, Ldda;

    .line 11
    .line 12
    const-string v0, "Empty schema namespace URI"

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    invoke-direct {p0, v0, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 16
    .line 17
    .line 18
    throw p0
.end method

.method public static aH(B)[B
    .locals 5

    .line 1
    and-int/lit16 v0, p0, 0xff

    .line 2
    .line 3
    const/16 v1, 0x80

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    if-lt v0, v1, :cond_1

    .line 8
    .line 9
    const/16 v1, 0x81

    .line 10
    .line 11
    if-eq v0, v1, :cond_0

    .line 12
    .line 13
    const/16 v1, 0x8d

    .line 14
    .line 15
    if-eq v0, v1, :cond_0

    .line 16
    .line 17
    const/16 v1, 0x8f

    .line 18
    .line 19
    if-eq v0, v1, :cond_0

    .line 20
    .line 21
    const/16 v1, 0x90

    .line 22
    .line 23
    if-eq v0, v1, :cond_0

    .line 24
    .line 25
    const/16 v1, 0x9d

    .line 26
    .line 27
    if-eq v0, v1, :cond_0

    .line 28
    .line 29
    :try_start_0
    new-instance v0, Ljava/lang/String;

    .line 30
    .line 31
    new-array v1, v3, [B

    .line 32
    .line 33
    aput-byte p0, v1, v2

    .line 34
    .line 35
    const-string v4, "cp1252"

    .line 36
    .line 37
    invoke-direct {v0, v1, v4}, Ljava/lang/String;-><init>([BLjava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const-string v1, "UTF-8"

    .line 41
    .line 42
    invoke-virtual {v0, v1}, Ljava/lang/String;->getBytes(Ljava/lang/String;)[B

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0

    .line 47
    :cond_0
    new-array v0, v3, [B

    .line 48
    .line 49
    const/16 v1, 0x20

    .line 50
    .line 51
    aput-byte v1, v0, v2
    :try_end_0
    .catch Ljava/io/UnsupportedEncodingException; {:try_start_0 .. :try_end_0} :catch_0

    .line 52
    .line 53
    return-object v0

    .line 54
    :catch_0
    :cond_1
    new-array v0, v3, [B

    .line 55
    .line 56
    aput-byte p0, v0, v2

    .line 57
    .line 58
    return-object v0
.end method

.method public static aI(Lddh;)Ljava/lang/String;
    .locals 9

    .line 1
    new-instance v0, Ljava/lang/StringBuffer;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuffer;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-boolean v1, p0, Lddh;->i:Z

    .line 7
    .line 8
    if-eqz v1, :cond_3

    .line 9
    .line 10
    new-instance v1, Ljava/text/DecimalFormat;

    .line 11
    .line 12
    new-instance v2, Ljava/text/DecimalFormatSymbols;

    .line 13
    .line 14
    sget-object v3, Ljava/util/Locale;->ENGLISH:Ljava/util/Locale;

    .line 15
    .line 16
    invoke-direct {v2, v3}, Ljava/text/DecimalFormatSymbols;-><init>(Ljava/util/Locale;)V

    .line 17
    .line 18
    .line 19
    const-string v3, "0000"

    .line 20
    .line 21
    invoke-direct {v1, v3, v2}, Ljava/text/DecimalFormat;-><init>(Ljava/lang/String;Ljava/text/DecimalFormatSymbols;)V

    .line 22
    .line 23
    .line 24
    iget v2, p0, Lddh;->a:I

    .line 25
    .line 26
    int-to-long v2, v2

    .line 27
    invoke-virtual {v1, v2, v3}, Ljava/text/DecimalFormat;->format(J)Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v2

    .line 31
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 32
    .line 33
    .line 34
    iget v2, p0, Lddh;->b:I

    .line 35
    .line 36
    if-eqz v2, :cond_3

    .line 37
    .line 38
    const-string v2, "\'-\'00"

    .line 39
    .line 40
    invoke-virtual {v1, v2}, Ljava/text/DecimalFormat;->applyPattern(Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    iget v2, p0, Lddh;->b:I

    .line 44
    .line 45
    int-to-long v2, v2

    .line 46
    invoke-virtual {v1, v2, v3}, Ljava/text/DecimalFormat;->format(J)Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 51
    .line 52
    .line 53
    iget v2, p0, Lddh;->c:I

    .line 54
    .line 55
    if-eqz v2, :cond_3

    .line 56
    .line 57
    int-to-long v2, v2

    .line 58
    invoke-virtual {v1, v2, v3}, Ljava/text/DecimalFormat;->format(J)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object v2

    .line 62
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 63
    .line 64
    .line 65
    iget-boolean v2, p0, Lddh;->j:Z

    .line 66
    .line 67
    if-eqz v2, :cond_3

    .line 68
    .line 69
    const/16 v2, 0x54

    .line 70
    .line 71
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(C)Ljava/lang/StringBuffer;

    .line 72
    .line 73
    .line 74
    const-string v2, "00"

    .line 75
    .line 76
    invoke-virtual {v1, v2}, Ljava/text/DecimalFormat;->applyPattern(Ljava/lang/String;)V

    .line 77
    .line 78
    .line 79
    iget v2, p0, Lddh;->d:I

    .line 80
    .line 81
    int-to-long v2, v2

    .line 82
    invoke-virtual {v1, v2, v3}, Ljava/text/DecimalFormat;->format(J)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 87
    .line 88
    .line 89
    const/16 v2, 0x3a

    .line 90
    .line 91
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(C)Ljava/lang/StringBuffer;

    .line 92
    .line 93
    .line 94
    iget v2, p0, Lddh;->e:I

    .line 95
    .line 96
    int-to-long v2, v2

    .line 97
    invoke-virtual {v1, v2, v3}, Ljava/text/DecimalFormat;->format(J)Ljava/lang/String;

    .line 98
    .line 99
    .line 100
    move-result-object v2

    .line 101
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 102
    .line 103
    .line 104
    iget v2, p0, Lddh;->f:I

    .line 105
    .line 106
    if-nez v2, :cond_0

    .line 107
    .line 108
    iget v2, p0, Lddh;->h:I

    .line 109
    .line 110
    if-eqz v2, :cond_1

    .line 111
    .line 112
    const/4 v2, 0x0

    .line 113
    :cond_0
    iget v3, p0, Lddh;->h:I

    .line 114
    .line 115
    int-to-double v3, v3

    .line 116
    const-string v5, ":00.#########"

    .line 117
    .line 118
    invoke-virtual {v1, v5}, Ljava/text/DecimalFormat;->applyPattern(Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    int-to-double v5, v2

    .line 122
    const-wide v7, 0x41cdcd6500000000L    # 1.0E9

    .line 123
    .line 124
    .line 125
    .line 126
    .line 127
    div-double/2addr v3, v7

    .line 128
    add-double/2addr v5, v3

    .line 129
    invoke-virtual {v1, v5, v6}, Ljava/text/DecimalFormat;->format(D)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v2

    .line 133
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 134
    .line 135
    .line 136
    :cond_1
    iget-boolean v2, p0, Lddh;->k:Z

    .line 137
    .line 138
    if-eqz v2, :cond_3

    .line 139
    .line 140
    invoke-virtual {p0}, Lddh;->a()Ljava/util/Calendar;

    .line 141
    .line 142
    .line 143
    move-result-object v2

    .line 144
    invoke-virtual {v2}, Ljava/util/Calendar;->getTimeInMillis()J

    .line 145
    .line 146
    .line 147
    move-result-wide v2

    .line 148
    iget-object p0, p0, Lddh;->g:Ljava/util/TimeZone;

    .line 149
    .line 150
    invoke-virtual {p0, v2, v3}, Ljava/util/TimeZone;->getOffset(J)I

    .line 151
    .line 152
    .line 153
    move-result p0

    .line 154
    if-nez p0, :cond_2

    .line 155
    .line 156
    const/16 p0, 0x5a

    .line 157
    .line 158
    invoke-virtual {v0, p0}, Ljava/lang/StringBuffer;->append(C)Ljava/lang/StringBuffer;

    .line 159
    .line 160
    .line 161
    goto :goto_0

    .line 162
    :cond_2
    const v2, 0x36ee80

    .line 163
    .line 164
    .line 165
    div-int v3, p0, v2

    .line 166
    .line 167
    rem-int/2addr p0, v2

    .line 168
    const v2, 0xea60

    .line 169
    .line 170
    .line 171
    div-int/2addr p0, v2

    .line 172
    invoke-static {p0}, Ljava/lang/Math;->abs(I)I

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    const-string v2, "+00;-00"

    .line 177
    .line 178
    invoke-virtual {v1, v2}, Ljava/text/DecimalFormat;->applyPattern(Ljava/lang/String;)V

    .line 179
    .line 180
    .line 181
    int-to-long v2, v3

    .line 182
    invoke-virtual {v1, v2, v3}, Ljava/text/DecimalFormat;->format(J)Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v2

    .line 186
    invoke-virtual {v0, v2}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 187
    .line 188
    .line 189
    const-string v2, ":00"

    .line 190
    .line 191
    invoke-virtual {v1, v2}, Ljava/text/DecimalFormat;->applyPattern(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    int-to-long v2, p0

    .line 195
    invoke-virtual {v1, v2, v3}, Ljava/text/DecimalFormat;->format(J)Ljava/lang/String;

    .line 196
    .line 197
    .line 198
    move-result-object p0

    .line 199
    invoke-virtual {v0, p0}, Ljava/lang/StringBuffer;->append(Ljava/lang/String;)Ljava/lang/StringBuffer;

    .line 200
    .line 201
    .line 202
    :cond_3
    :goto_0
    invoke-virtual {v0}, Ljava/lang/StringBuffer;->toString()Ljava/lang/String;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    return-object p0
.end method

.method public static aJ(Ljava/lang/String;)Lddh;
    .locals 14

    .line 1
    const/4 v0, 0x5

    .line 2
    if-eqz p0, :cond_18

    .line 3
    .line 4
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-eqz v1, :cond_18

    .line 9
    .line 10
    new-instance v1, Lddh;

    .line 11
    .line 12
    invoke-direct {v1}, Lddh;-><init>()V

    .line 13
    .line 14
    .line 15
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_17

    .line 20
    .line 21
    new-instance v2, Laejl;

    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    invoke-direct {v2, p0, v3}, Laejl;-><init>(Ljava/lang/String;[B)V

    .line 25
    .line 26
    .line 27
    const/4 p0, 0x0

    .line 28
    invoke-virtual {v2, p0}, Laejl;->j(I)C

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    const/16 v4, 0x2d

    .line 33
    .line 34
    if-ne v3, v4, :cond_0

    .line 35
    .line 36
    invoke-virtual {v2}, Laejl;->l()V

    .line 37
    .line 38
    .line 39
    :cond_0
    const-string v3, "Invalid year in date string"

    .line 40
    .line 41
    const/16 v5, 0x270f

    .line 42
    .line 43
    invoke-virtual {v2, v3, v5}, Laejl;->k(Ljava/lang/String;I)I

    .line 44
    .line 45
    .line 46
    move-result v3

    .line 47
    invoke-virtual {v2}, Laejl;->m()Z

    .line 48
    .line 49
    .line 50
    move-result v6

    .line 51
    if-eqz v6, :cond_1

    .line 52
    .line 53
    invoke-virtual {v2}, Laejl;->i()C

    .line 54
    .line 55
    .line 56
    move-result v6

    .line 57
    if-eq v6, v4, :cond_1

    .line 58
    .line 59
    new-instance p0, Ldda;

    .line 60
    .line 61
    const-string v1, "Invalid date string, after year"

    .line 62
    .line 63
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 64
    .line 65
    .line 66
    throw p0

    .line 67
    :cond_1
    invoke-virtual {v2, p0}, Laejl;->j(I)C

    .line 68
    .line 69
    .line 70
    move-result v6

    .line 71
    if-ne v6, v4, :cond_2

    .line 72
    .line 73
    neg-int v3, v3

    .line 74
    :cond_2
    invoke-static {v3}, Ljava/lang/Math;->abs(I)I

    .line 75
    .line 76
    .line 77
    move-result v3

    .line 78
    invoke-static {v3, v5}, Ljava/lang/Math;->min(II)I

    .line 79
    .line 80
    .line 81
    move-result v3

    .line 82
    iput v3, v1, Lddh;->a:I

    .line 83
    .line 84
    const/4 v3, 0x1

    .line 85
    iput-boolean v3, v1, Lddh;->i:Z

    .line 86
    .line 87
    invoke-virtual {v2}, Laejl;->m()Z

    .line 88
    .line 89
    .line 90
    move-result v5

    .line 91
    if-eqz v5, :cond_17

    .line 92
    .line 93
    invoke-virtual {v2}, Laejl;->l()V

    .line 94
    .line 95
    .line 96
    const-string v5, "Invalid month in date string"

    .line 97
    .line 98
    const/16 v6, 0xc

    .line 99
    .line 100
    invoke-virtual {v2, v5, v6}, Laejl;->k(Ljava/lang/String;I)I

    .line 101
    .line 102
    .line 103
    move-result v5

    .line 104
    invoke-virtual {v2}, Laejl;->m()Z

    .line 105
    .line 106
    .line 107
    move-result v7

    .line 108
    if-eqz v7, :cond_3

    .line 109
    .line 110
    invoke-virtual {v2}, Laejl;->i()C

    .line 111
    .line 112
    .line 113
    move-result v7

    .line 114
    if-eq v7, v4, :cond_3

    .line 115
    .line 116
    new-instance p0, Ldda;

    .line 117
    .line 118
    const-string v1, "Invalid date string, after month"

    .line 119
    .line 120
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 121
    .line 122
    .line 123
    throw p0

    .line 124
    :cond_3
    if-gtz v5, :cond_4

    .line 125
    .line 126
    iput v3, v1, Lddh;->b:I

    .line 127
    .line 128
    goto :goto_0

    .line 129
    :cond_4
    if-le v5, v6, :cond_5

    .line 130
    .line 131
    iput v6, v1, Lddh;->b:I

    .line 132
    .line 133
    goto :goto_0

    .line 134
    :cond_5
    iput v5, v1, Lddh;->b:I

    .line 135
    .line 136
    :goto_0
    iput-boolean v3, v1, Lddh;->i:Z

    .line 137
    .line 138
    invoke-virtual {v2}, Laejl;->m()Z

    .line 139
    .line 140
    .line 141
    move-result v5

    .line 142
    if-eqz v5, :cond_17

    .line 143
    .line 144
    invoke-virtual {v2}, Laejl;->l()V

    .line 145
    .line 146
    .line 147
    const-string v5, "Invalid day in date string"

    .line 148
    .line 149
    const/16 v6, 0x1f

    .line 150
    .line 151
    invoke-virtual {v2, v5, v6}, Laejl;->k(Ljava/lang/String;I)I

    .line 152
    .line 153
    .line 154
    move-result v5

    .line 155
    invoke-virtual {v2}, Laejl;->m()Z

    .line 156
    .line 157
    .line 158
    move-result v7

    .line 159
    if-eqz v7, :cond_6

    .line 160
    .line 161
    invoke-virtual {v2}, Laejl;->i()C

    .line 162
    .line 163
    .line 164
    move-result v7

    .line 165
    const/16 v8, 0x54

    .line 166
    .line 167
    if-eq v7, v8, :cond_6

    .line 168
    .line 169
    new-instance p0, Ldda;

    .line 170
    .line 171
    const-string v1, "Invalid date string, after day"

    .line 172
    .line 173
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 174
    .line 175
    .line 176
    throw p0

    .line 177
    :cond_6
    if-gtz v5, :cond_7

    .line 178
    .line 179
    iput v3, v1, Lddh;->c:I

    .line 180
    .line 181
    goto :goto_1

    .line 182
    :cond_7
    if-le v5, v6, :cond_8

    .line 183
    .line 184
    iput v6, v1, Lddh;->c:I

    .line 185
    .line 186
    goto :goto_1

    .line 187
    :cond_8
    iput v5, v1, Lddh;->c:I

    .line 188
    .line 189
    :goto_1
    iput-boolean v3, v1, Lddh;->i:Z

    .line 190
    .line 191
    invoke-virtual {v2}, Laejl;->m()Z

    .line 192
    .line 193
    .line 194
    move-result v5

    .line 195
    if-eqz v5, :cond_17

    .line 196
    .line 197
    invoke-virtual {v2}, Laejl;->l()V

    .line 198
    .line 199
    .line 200
    const-string v5, "Invalid hour in date string"

    .line 201
    .line 202
    const/16 v6, 0x17

    .line 203
    .line 204
    invoke-virtual {v2, v5, v6}, Laejl;->k(Ljava/lang/String;I)I

    .line 205
    .line 206
    .line 207
    move-result v5

    .line 208
    invoke-static {v5}, Ljava/lang/Math;->abs(I)I

    .line 209
    .line 210
    .line 211
    move-result v5

    .line 212
    invoke-static {v5, v6}, Ljava/lang/Math;->min(II)I

    .line 213
    .line 214
    .line 215
    move-result v5

    .line 216
    iput v5, v1, Lddh;->d:I

    .line 217
    .line 218
    iput-boolean v3, v1, Lddh;->j:Z

    .line 219
    .line 220
    invoke-virtual {v2}, Laejl;->m()Z

    .line 221
    .line 222
    .line 223
    move-result v5

    .line 224
    if-eqz v5, :cond_17

    .line 225
    .line 226
    invoke-virtual {v2}, Laejl;->i()C

    .line 227
    .line 228
    .line 229
    move-result v5

    .line 230
    const/16 v7, 0x3a

    .line 231
    .line 232
    const/16 v8, 0x2b

    .line 233
    .line 234
    const/16 v9, 0x5a

    .line 235
    .line 236
    const/16 v10, 0x3b

    .line 237
    .line 238
    if-ne v5, v7, :cond_a

    .line 239
    .line 240
    invoke-virtual {v2}, Laejl;->l()V

    .line 241
    .line 242
    .line 243
    const-string v5, "Invalid minute in date string"

    .line 244
    .line 245
    invoke-virtual {v2, v5, v10}, Laejl;->k(Ljava/lang/String;I)I

    .line 246
    .line 247
    .line 248
    move-result v5

    .line 249
    invoke-virtual {v2}, Laejl;->m()Z

    .line 250
    .line 251
    .line 252
    move-result v11

    .line 253
    if-eqz v11, :cond_9

    .line 254
    .line 255
    invoke-virtual {v2}, Laejl;->i()C

    .line 256
    .line 257
    .line 258
    move-result v11

    .line 259
    if-eq v11, v7, :cond_9

    .line 260
    .line 261
    invoke-virtual {v2}, Laejl;->i()C

    .line 262
    .line 263
    .line 264
    move-result v11

    .line 265
    if-eq v11, v9, :cond_9

    .line 266
    .line 267
    invoke-virtual {v2}, Laejl;->i()C

    .line 268
    .line 269
    .line 270
    move-result v11

    .line 271
    if-eq v11, v8, :cond_9

    .line 272
    .line 273
    invoke-virtual {v2}, Laejl;->i()C

    .line 274
    .line 275
    .line 276
    move-result v11

    .line 277
    if-eq v11, v4, :cond_9

    .line 278
    .line 279
    new-instance p0, Ldda;

    .line 280
    .line 281
    const-string v1, "Invalid date string, after minute"

    .line 282
    .line 283
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 284
    .line 285
    .line 286
    throw p0

    .line 287
    :cond_9
    invoke-static {v5}, Ljava/lang/Math;->abs(I)I

    .line 288
    .line 289
    .line 290
    move-result v5

    .line 291
    invoke-static {v5, v10}, Ljava/lang/Math;->min(II)I

    .line 292
    .line 293
    .line 294
    move-result v5

    .line 295
    iput v5, v1, Lddh;->e:I

    .line 296
    .line 297
    iput-boolean v3, v1, Lddh;->j:Z

    .line 298
    .line 299
    :cond_a
    invoke-virtual {v2}, Laejl;->m()Z

    .line 300
    .line 301
    .line 302
    move-result v5

    .line 303
    if-eqz v5, :cond_17

    .line 304
    .line 305
    invoke-virtual {v2}, Laejl;->m()Z

    .line 306
    .line 307
    .line 308
    move-result v5

    .line 309
    if-eqz v5, :cond_f

    .line 310
    .line 311
    invoke-virtual {v2}, Laejl;->i()C

    .line 312
    .line 313
    .line 314
    move-result v5

    .line 315
    if-ne v5, v7, :cond_f

    .line 316
    .line 317
    invoke-virtual {v2}, Laejl;->l()V

    .line 318
    .line 319
    .line 320
    const-string v5, "Invalid whole seconds in date string"

    .line 321
    .line 322
    invoke-virtual {v2, v5, v10}, Laejl;->k(Ljava/lang/String;I)I

    .line 323
    .line 324
    .line 325
    move-result v5

    .line 326
    invoke-virtual {v2}, Laejl;->m()Z

    .line 327
    .line 328
    .line 329
    move-result v11

    .line 330
    const/16 v12, 0x2e

    .line 331
    .line 332
    if-eqz v11, :cond_b

    .line 333
    .line 334
    invoke-virtual {v2}, Laejl;->i()C

    .line 335
    .line 336
    .line 337
    move-result v11

    .line 338
    if-eq v11, v12, :cond_b

    .line 339
    .line 340
    invoke-virtual {v2}, Laejl;->i()C

    .line 341
    .line 342
    .line 343
    move-result v11

    .line 344
    if-eq v11, v9, :cond_b

    .line 345
    .line 346
    invoke-virtual {v2}, Laejl;->i()C

    .line 347
    .line 348
    .line 349
    move-result v11

    .line 350
    if-eq v11, v8, :cond_b

    .line 351
    .line 352
    invoke-virtual {v2}, Laejl;->i()C

    .line 353
    .line 354
    .line 355
    move-result v11

    .line 356
    if-eq v11, v4, :cond_b

    .line 357
    .line 358
    new-instance p0, Ldda;

    .line 359
    .line 360
    const-string v1, "Invalid date string, after whole seconds"

    .line 361
    .line 362
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 363
    .line 364
    .line 365
    throw p0

    .line 366
    :cond_b
    invoke-static {v5}, Ljava/lang/Math;->abs(I)I

    .line 367
    .line 368
    .line 369
    move-result v5

    .line 370
    invoke-static {v5, v10}, Ljava/lang/Math;->min(II)I

    .line 371
    .line 372
    .line 373
    move-result v5

    .line 374
    iput v5, v1, Lddh;->f:I

    .line 375
    .line 376
    iput-boolean v3, v1, Lddh;->j:Z

    .line 377
    .line 378
    invoke-virtual {v2}, Laejl;->i()C

    .line 379
    .line 380
    .line 381
    move-result v5

    .line 382
    if-ne v5, v12, :cond_10

    .line 383
    .line 384
    invoke-virtual {v2}, Laejl;->l()V

    .line 385
    .line 386
    .line 387
    iget v5, v2, Laejl;->a:I

    .line 388
    .line 389
    const-string v11, "Invalid fractional seconds in date string"

    .line 390
    .line 391
    const v12, 0x3b9ac9ff

    .line 392
    .line 393
    .line 394
    invoke-virtual {v2, v11, v12}, Laejl;->k(Ljava/lang/String;I)I

    .line 395
    .line 396
    .line 397
    move-result v11

    .line 398
    invoke-virtual {v2}, Laejl;->m()Z

    .line 399
    .line 400
    .line 401
    move-result v12

    .line 402
    if-eqz v12, :cond_c

    .line 403
    .line 404
    invoke-virtual {v2}, Laejl;->i()C

    .line 405
    .line 406
    .line 407
    move-result v12

    .line 408
    if-eq v12, v9, :cond_c

    .line 409
    .line 410
    invoke-virtual {v2}, Laejl;->i()C

    .line 411
    .line 412
    .line 413
    move-result v12

    .line 414
    if-eq v12, v8, :cond_c

    .line 415
    .line 416
    invoke-virtual {v2}, Laejl;->i()C

    .line 417
    .line 418
    .line 419
    move-result v12

    .line 420
    if-eq v12, v4, :cond_c

    .line 421
    .line 422
    new-instance p0, Ldda;

    .line 423
    .line 424
    const-string v1, "Invalid date string, after fractional second"

    .line 425
    .line 426
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 427
    .line 428
    .line 429
    throw p0

    .line 430
    :cond_c
    iget v12, v2, Laejl;->a:I

    .line 431
    .line 432
    sub-int/2addr v12, v5

    .line 433
    :goto_2
    const/16 v5, 0x9

    .line 434
    .line 435
    if-le v12, v5, :cond_d

    .line 436
    .line 437
    div-int/lit8 v11, v11, 0xa

    .line 438
    .line 439
    add-int/lit8 v12, v12, -0x1

    .line 440
    .line 441
    goto :goto_2

    .line 442
    :cond_d
    :goto_3
    if-ge v12, v5, :cond_e

    .line 443
    .line 444
    mul-int/lit8 v11, v11, 0xa

    .line 445
    .line 446
    add-int/lit8 v12, v12, 0x1

    .line 447
    .line 448
    goto :goto_3

    .line 449
    :cond_e
    iput v11, v1, Lddh;->h:I

    .line 450
    .line 451
    iput-boolean v3, v1, Lddh;->j:Z

    .line 452
    .line 453
    goto :goto_4

    .line 454
    :cond_f
    invoke-virtual {v2}, Laejl;->i()C

    .line 455
    .line 456
    .line 457
    move-result v5

    .line 458
    if-eq v5, v9, :cond_10

    .line 459
    .line 460
    invoke-virtual {v2}, Laejl;->i()C

    .line 461
    .line 462
    .line 463
    move-result v5

    .line 464
    if-eq v5, v8, :cond_10

    .line 465
    .line 466
    invoke-virtual {v2}, Laejl;->i()C

    .line 467
    .line 468
    .line 469
    move-result v5

    .line 470
    if-eq v5, v4, :cond_10

    .line 471
    .line 472
    new-instance p0, Ldda;

    .line 473
    .line 474
    const-string v1, "Invalid date string, after time"

    .line 475
    .line 476
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 477
    .line 478
    .line 479
    throw p0

    .line 480
    :cond_10
    :goto_4
    invoke-virtual {v2}, Laejl;->m()Z

    .line 481
    .line 482
    .line 483
    move-result v5

    .line 484
    if-eqz v5, :cond_17

    .line 485
    .line 486
    invoke-virtual {v2}, Laejl;->i()C

    .line 487
    .line 488
    .line 489
    move-result v5

    .line 490
    if-ne v5, v9, :cond_11

    .line 491
    .line 492
    invoke-virtual {v2}, Laejl;->l()V

    .line 493
    .line 494
    .line 495
    goto :goto_7

    .line 496
    :cond_11
    invoke-virtual {v2}, Laejl;->m()Z

    .line 497
    .line 498
    .line 499
    move-result v5

    .line 500
    if-eqz v5, :cond_16

    .line 501
    .line 502
    invoke-virtual {v2}, Laejl;->i()C

    .line 503
    .line 504
    .line 505
    move-result v5

    .line 506
    if-ne v5, v8, :cond_12

    .line 507
    .line 508
    move v4, v3

    .line 509
    goto :goto_5

    .line 510
    :cond_12
    invoke-virtual {v2}, Laejl;->i()C

    .line 511
    .line 512
    .line 513
    move-result v5

    .line 514
    if-ne v5, v4, :cond_15

    .line 515
    .line 516
    const/4 v4, -0x1

    .line 517
    :goto_5
    invoke-virtual {v2}, Laejl;->l()V

    .line 518
    .line 519
    .line 520
    const-string v5, "Invalid time zone hour in date string"

    .line 521
    .line 522
    invoke-virtual {v2, v5, v6}, Laejl;->k(Ljava/lang/String;I)I

    .line 523
    .line 524
    .line 525
    move-result v5

    .line 526
    invoke-virtual {v2}, Laejl;->m()Z

    .line 527
    .line 528
    .line 529
    move-result v6

    .line 530
    if-eqz v6, :cond_14

    .line 531
    .line 532
    invoke-virtual {v2}, Laejl;->i()C

    .line 533
    .line 534
    .line 535
    move-result p0

    .line 536
    if-ne p0, v7, :cond_13

    .line 537
    .line 538
    invoke-virtual {v2}, Laejl;->l()V

    .line 539
    .line 540
    .line 541
    const-string p0, "Invalid time zone minute in date string"

    .line 542
    .line 543
    invoke-virtual {v2, p0, v10}, Laejl;->k(Ljava/lang/String;I)I

    .line 544
    .line 545
    .line 546
    move-result p0

    .line 547
    goto :goto_6

    .line 548
    :cond_13
    new-instance p0, Ldda;

    .line 549
    .line 550
    const-string v1, "Invalid date string, after time zone hour"

    .line 551
    .line 552
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 553
    .line 554
    .line 555
    throw p0

    .line 556
    :cond_14
    :goto_6
    move v13, v4

    .line 557
    move v4, p0

    .line 558
    move p0, v5

    .line 559
    move v5, v13

    .line 560
    goto :goto_8

    .line 561
    :cond_15
    new-instance p0, Ldda;

    .line 562
    .line 563
    const-string v1, "Time zone must begin with \'Z\', \'+\', or \'-\'"

    .line 564
    .line 565
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 566
    .line 567
    .line 568
    throw p0

    .line 569
    :cond_16
    :goto_7
    move v4, p0

    .line 570
    move v5, v4

    .line 571
    :goto_8
    const v6, 0x36ee80

    .line 572
    .line 573
    .line 574
    mul-int/2addr p0, v6

    .line 575
    const v6, 0xea60

    .line 576
    .line 577
    .line 578
    mul-int/2addr v4, v6

    .line 579
    add-int/2addr p0, v4

    .line 580
    mul-int/2addr p0, v5

    .line 581
    new-instance v4, Ljava/util/SimpleTimeZone;

    .line 582
    .line 583
    const-string v5, ""

    .line 584
    .line 585
    invoke-direct {v4, p0, v5}, Ljava/util/SimpleTimeZone;-><init>(ILjava/lang/String;)V

    .line 586
    .line 587
    .line 588
    iput-object v4, v1, Lddh;->g:Ljava/util/TimeZone;

    .line 589
    .line 590
    iput-boolean v3, v1, Lddh;->j:Z

    .line 591
    .line 592
    iput-boolean v3, v1, Lddh;->k:Z

    .line 593
    .line 594
    invoke-virtual {v2}, Laejl;->m()Z

    .line 595
    .line 596
    .line 597
    move-result p0

    .line 598
    if-eqz p0, :cond_17

    .line 599
    .line 600
    new-instance p0, Ldda;

    .line 601
    .line 602
    const-string v1, "Invalid date string, extra chars at end"

    .line 603
    .line 604
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 605
    .line 606
    .line 607
    throw p0

    .line 608
    :cond_17
    return-object v1

    .line 609
    :cond_18
    new-instance p0, Ldda;

    .line 610
    .line 611
    const-string v1, "Empty convert-string"

    .line 612
    .line 613
    invoke-direct {p0, v1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 614
    .line 615
    .line 616
    throw p0
.end method

.method public static aK(Landroid/net/NetworkRequest;)[I
    .locals 7

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 7
    .line 8
    const/16 v1, 0x1f

    .line 9
    .line 10
    const-string v2, "request"

    .line 11
    .line 12
    if-lt v0, v1, :cond_0

    .line 13
    .line 14
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    invoke-static {p0}, Lht$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/net/NetworkRequest;)[I

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const-string v0, "getCapabilities(...)"

    .line 22
    .line 23
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    return-object p0

    .line 27
    :cond_0
    const/16 v0, 0x1e

    .line 28
    .line 29
    new-array v1, v0, [I

    .line 30
    .line 31
    fill-array-data v1, :array_0

    .line 32
    .line 33
    .line 34
    new-instance v3, Ljava/util/ArrayList;

    .line 35
    .line 36
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 37
    .line 38
    .line 39
    const/4 v4, 0x0

    .line 40
    :goto_0
    if-ge v4, v0, :cond_2

    .line 41
    .line 42
    aget v5, v1, v4

    .line 43
    .line 44
    sget-object v6, Ldca;->a:[I

    .line 45
    .line 46
    invoke-static {p0, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-static {p0, v5}, Lfe$$ExternalSyntheticApiModelOutline0;->m$1(Landroid/net/NetworkRequest;I)Z

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-eqz v6, :cond_1

    .line 54
    .line 55
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 56
    .line 57
    .line 58
    move-result-object v5

    .line 59
    invoke-interface {v3, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    invoke-static {v3}, Lzws;->bn(Ljava/util/Collection;)[I

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    return-object p0

    .line 70
    nop

    .line 71
    :array_0
    .array-data 4
        0x11
        0x5
        0x2
        0xa
        0x1d
        0x13
        0x3
        0x20
        0x7
        0x4
        0xc
        0x24
        0x17
        0x0
        0x21
        0x14
        0xb
        0xd
        0x12
        0x15
        0xf
        0x23
        0x22
        0x8
        0x1
        0x19
        0xe
        0x10
        0x6
        0x9
    .end array-data
.end method

.method public static aL(Ljava/util/concurrent/Executor;Lacxh;)Lycb;
    .locals 3

    .line 1
    new-instance v0, Lpx;

    .line 2
    .line 3
    const/16 v1, 0x9

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, p0, p1, v1, v2}, Lpx;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 7
    .line 8
    .line 9
    invoke-static {v0}, Lbou;->C(Lbdk;)Lycb;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public static aM(Ljava/lang/String;Lacxh;)Z
    .locals 1

    .line 1
    const-string v0, "ReflectionGuard"

    .line 2
    .line 3
    :try_start_0
    invoke-interface {p1}, Lacxh;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    check-cast p1, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-nez p1, :cond_0

    .line 14
    .line 15
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/lang/NoSuchFieldException; {:try_start_0 .. :try_end_0} :catch_0

    .line 16
    .line 17
    .line 18
    goto :goto_1

    .line 19
    :catch_0
    const-string p1, "NoSuchField: "

    .line 20
    .line 21
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 26
    .line 27
    .line 28
    goto :goto_0

    .line 29
    :catch_1
    const-string p1, "NoSuchMethod: "

    .line 30
    .line 31
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :catch_2
    const-string p1, "ClassNotFound: "

    .line 40
    .line 41
    invoke-virtual {p1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-static {v0, p0}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 46
    .line 47
    .line 48
    :goto_0
    const/4 p1, 0x0

    .line 49
    :cond_0
    :goto_1
    return p1
.end method

.method public static aN(Lacxh;)Z
    .locals 0

    .line 1
    :try_start_0
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/ClassNotFoundException; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_0 .. :try_end_0} :catch_0

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x1

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    const/4 p0, 0x0

    .line 7
    :goto_0
    return p0
.end method

.method public static aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "clazz"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/lang/reflect/Method;->getReturnType()Ljava/lang/Class;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-virtual {p0, p1}, Ljava/lang/Class;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    return p0
.end method

.method public static aP(Ljava/lang/reflect/Constructor;)Z
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/reflect/Constructor;->getModifiers()I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    invoke-static {p0}, Ljava/lang/reflect/Modifier;->isPublic(I)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public static aQ(Ljava/lang/reflect/Field;)Z
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/reflect/Field;->getModifiers()I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    invoke-static {p0}, Ljava/lang/reflect/Modifier;->isPublic(I)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public static aR(Ljava/lang/reflect/Method;)Z
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/reflect/Method;->getModifiers()I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    invoke-static {p0}, Ljava/lang/reflect/Modifier;->isPublic(I)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public static aS(Ljava/lang/reflect/Method;Laczr;)Z
    .locals 1

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p1}, Lzws;->t(Laczr;)Ljava/lang/Class;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-static {p0, p1}, Lfhf;->aO(Ljava/lang/reflect/Method;Ljava/lang/Class;)Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    return p0
.end method

.method public static aT()Lcvc;
    .locals 2

    .line 1
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 2
    .line 3
    const/16 v1, 0x22

    .line 4
    .line 5
    if-lt v0, v1, :cond_0

    .line 6
    .line 7
    sget-object v0, Lcvd;->a:Lcvd;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget v0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 11
    .line 12
    const/16 v1, 0x1e

    .line 13
    .line 14
    if-lt v0, v1, :cond_1

    .line 15
    .line 16
    sget-object v0, Lcvd;->b:Lcvd;

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    sget-object v0, Lcvd;->c:Lcvd;

    .line 20
    .line 21
    :goto_0
    return-object v0
.end method

.method public static aU(Landroid/view/Display;)Landroid/graphics/Point;
    .locals 1

    .line 1
    const-string v0, "display"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Landroid/graphics/Point;

    .line 7
    .line 8
    invoke-direct {v0}, Landroid/graphics/Point;-><init>()V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p0, v0}, Landroid/view/Display;->getRealSize(Landroid/graphics/Point;)V

    .line 12
    .line 13
    .line 14
    return-object v0
.end method

.method public static aV(Landroid/content/Context;Lpnq;Lcdh;Ljat;Lnvo;Ljava/util/function/Supplier;Ljava/util/function/Supplier;)Lnwj;
    .locals 19

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/4 v2, 0x5

    .line 8
    invoke-virtual {v0, v2}, Lnqa;->b(I)Lycf;

    .line 9
    .line 10
    .line 11
    move-result-object v9

    .line 12
    sget-object v0, Lnvz;->a:Lomh;

    .line 13
    .line 14
    invoke-static {v1}, Lojp;->c(Landroid/content/Context;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    new-instance v0, Ljar;

    .line 21
    .line 22
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    new-instance v2, Lnvc;

    .line 29
    .line 30
    invoke-direct {v2, v0}, Lnvc;-><init>(Ljava/util/function/Consumer;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    sget-object v2, Lnvb;->a:Lnvb;

    .line 35
    .line 36
    :goto_0
    move-object v11, v2

    .line 37
    sget-object v0, Ljas;->a:Lomh;

    .line 38
    .line 39
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Ljava/lang/Boolean;

    .line 44
    .line 45
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 46
    .line 47
    .line 48
    move-result v12

    .line 49
    sget-object v0, Ljas;->g:Lomh;

    .line 50
    .line 51
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Ljava/lang/Long;

    .line 56
    .line 57
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 58
    .line 59
    .line 60
    move-result v15

    .line 61
    sget-object v0, Ljas;->f:Lomh;

    .line 62
    .line 63
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v0

    .line 67
    check-cast v0, Ljava/lang/Long;

    .line 68
    .line 69
    invoke-virtual {v0}, Ljava/lang/Long;->intValue()I

    .line 70
    .line 71
    .line 72
    move-result v16

    .line 73
    new-instance v0, Lnoi;

    .line 74
    .line 75
    invoke-interface/range {p1 .. p1}, Lpnq;->D()Lqhw;

    .line 76
    .line 77
    .line 78
    move-result-object v2

    .line 79
    invoke-direct {v0, v2}, Lnoi;-><init>(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    invoke-interface/range {p1 .. p1}, Lpnq;->dB()Lmrd;

    .line 83
    .line 84
    .line 85
    move-result-object v2

    .line 86
    invoke-static {v2}, Lizv;->f(Lmrd;)Z

    .line 87
    .line 88
    .line 89
    move-result v13

    .line 90
    new-instance v10, Lnwl;

    .line 91
    .line 92
    move-object/from16 v14, p4

    .line 93
    .line 94
    move-object/from16 v18, p6

    .line 95
    .line 96
    move-object/from16 v17, v0

    .line 97
    .line 98
    invoke-direct/range {v10 .. v18}, Lnwl;-><init>(Lnvu;ZZLnvo;IILnoi;Ljava/util/function/Supplier;)V

    .line 99
    .line 100
    .line 101
    new-instance v11, Lnwj;

    .line 102
    .line 103
    invoke-interface/range {p1 .. p1}, Lpnq;->dB()Lmrd;

    .line 104
    .line 105
    .line 106
    move-result-object v12

    .line 107
    new-instance v0, Ljau;

    .line 108
    .line 109
    new-instance v4, Lgto;

    .line 110
    .line 111
    invoke-interface/range {p1 .. p1}, Lpnq;->D()Lqhw;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    invoke-direct {v4, v1, v2}, Lgto;-><init>(Landroid/content/Context;Lqhw;)V

    .line 116
    .line 117
    .line 118
    new-instance v5, Ljay;

    .line 119
    .line 120
    invoke-static/range {p1 .. p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 121
    .line 122
    .line 123
    new-instance v2, Lirf;

    .line 124
    .line 125
    const/16 v3, 0x11

    .line 126
    .line 127
    move-object/from16 v6, p1

    .line 128
    .line 129
    invoke-direct {v2, v6, v3}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 130
    .line 131
    .line 132
    invoke-direct {v5, v2}, Ljay;-><init>(Ljava/util/function/Consumer;)V

    .line 133
    .line 134
    .line 135
    invoke-interface/range {p1 .. p1}, Lpnq;->D()Lqhw;

    .line 136
    .line 137
    .line 138
    move-result-object v6

    .line 139
    const-string v13, "recent_content_suggestion_shared"

    .line 140
    .line 141
    invoke-static {v1, v13}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 142
    .line 143
    .line 144
    move-result-object v7

    .line 145
    move-object/from16 v2, p1

    .line 146
    .line 147
    move-object/from16 v3, p2

    .line 148
    .line 149
    move-object/from16 v8, p5

    .line 150
    .line 151
    invoke-direct/range {v0 .. v8}, Ljau;-><init>(Landroid/content/Context;Lpnq;Lcdh;Lgto;Ljay;Lqhw;Lgtt;Ljava/util/function/Supplier;)V

    .line 152
    .line 153
    .line 154
    move-object v8, v0

    .line 155
    new-instance v0, Ljba;

    .line 156
    .line 157
    invoke-interface/range {p1 .. p1}, Lpnq;->D()Lqhw;

    .line 158
    .line 159
    .line 160
    move-result-object v6

    .line 161
    invoke-static {v1, v13}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 162
    .line 163
    .line 164
    move-result-object v2

    .line 165
    invoke-static {v1, v6}, Lizp;->a(Landroid/content/Context;Lqhw;)Lizp;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    new-instance v4, Ldis;

    .line 170
    .line 171
    const/4 v5, 0x0

    .line 172
    invoke-direct {v4, v1, v5}, Ldis;-><init>(Ljava/lang/Object;[B)V

    .line 173
    .line 174
    .line 175
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 176
    .line 177
    .line 178
    move-result-object v5

    .line 179
    iget-object v5, v5, Lnqa;->b:Lycf;

    .line 180
    .line 181
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 182
    .line 183
    .line 184
    move-object v7, v10

    .line 185
    invoke-direct/range {v0 .. v7}, Ljba;-><init>(Landroid/content/Context;Lgtt;Lizp;Ldis;Ljava/util/concurrent/Executor;Lqhw;Lnwl;)V

    .line 186
    .line 187
    .line 188
    new-instance v7, Lnyp;

    .line 189
    .line 190
    invoke-direct {v7, v9}, Lnyp;-><init>(Ljava/util/concurrent/Executor;)V

    .line 191
    .line 192
    .line 193
    move-object v5, v8

    .line 194
    invoke-static {v1}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 195
    .line 196
    .line 197
    move-result-object v8

    .line 198
    invoke-interface/range {p1 .. p1}, Lpnq;->D()Lqhw;

    .line 199
    .line 200
    .line 201
    move-result-object v2

    .line 202
    invoke-static {v1, v2}, Lizp;->a(Landroid/content/Context;Lqhw;)Lizp;

    .line 203
    .line 204
    .line 205
    move-result-object v2

    .line 206
    new-instance v9, Ljax;

    .line 207
    .line 208
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 209
    .line 210
    .line 211
    move-result-object v3

    .line 212
    iget-object v3, v3, Lnqa;->b:Lycf;

    .line 213
    .line 214
    invoke-direct {v9, v2, v3}, Ljax;-><init>(Lntb;Ljava/util/concurrent/Executor;)V

    .line 215
    .line 216
    .line 217
    move-object/from16 v3, p2

    .line 218
    .line 219
    move-object/from16 v4, p3

    .line 220
    .line 221
    move-object v6, v0

    .line 222
    move-object v0, v11

    .line 223
    move-object v2, v12

    .line 224
    invoke-direct/range {v0 .. v10}, Lnwj;-><init>(Landroid/content/Context;Lmrd;Lcdh;Ljat;Lnvw;Lnvy;Lnyp;Loen;Lntb;Lnwl;)V

    .line 225
    .line 226
    .line 227
    return-object v0
.end method

.method public static aW(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p0, Ljava/util/Map;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Ljava/util/Map;

    .line 6
    .line 7
    const-string v0, "emoji_kitchen_browse_search_result_in_emoji_picker"

    .line 8
    .line 9
    invoke-interface {p0, v0}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    instance-of v0, p0, Ljava/lang/Boolean;

    .line 14
    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    check-cast p0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    goto :goto_0

    .line 24
    :cond_0
    const/4 p0, 0x0

    .line 25
    :goto_0
    return p0
.end method

.method public static aX(Lgtl;Lntn;)Lxrj;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lgtl;->a()Lxrj;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p1, :cond_4

    .line 6
    .line 7
    invoke-virtual {p0}, Laaxe;->q()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    sget-object v0, Lxuu;->a:Lxuu;

    .line 12
    .line 13
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget-object v1, p1, Lntn;->b:Ljava/lang/String;

    .line 18
    .line 19
    invoke-virtual {v0}, Laawz;->O()V

    .line 20
    .line 21
    .line 22
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 23
    .line 24
    check-cast v2, Lxuu;

    .line 25
    .line 26
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 27
    .line 28
    .line 29
    iget v3, v2, Lxuu;->b:I

    .line 30
    .line 31
    const/4 v4, 0x2

    .line 32
    or-int/2addr v3, v4

    .line 33
    iput v3, v2, Lxuu;->b:I

    .line 34
    .line 35
    iput-object v1, v2, Lxuu;->d:Ljava/lang/String;

    .line 36
    .line 37
    iget p1, p1, Lntn;->c:I

    .line 38
    .line 39
    invoke-static {p1}, Lntm;->b(I)Lntm;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    if-nez p1, :cond_0

    .line 44
    .line 45
    sget-object p1, Lntm;->g:Lntm;

    .line 46
    .line 47
    :cond_0
    invoke-virtual {p1}, Lntm;->ordinal()I

    .line 48
    .line 49
    .line 50
    move-result p1

    .line 51
    const/4 v1, 0x1

    .line 52
    if-eq p1, v1, :cond_3

    .line 53
    .line 54
    const/4 v2, 0x3

    .line 55
    if-eq p1, v4, :cond_2

    .line 56
    .line 57
    const/4 v4, 0x4

    .line 58
    if-eq p1, v2, :cond_3

    .line 59
    .line 60
    const/4 v2, 0x5

    .line 61
    if-eq p1, v4, :cond_2

    .line 62
    .line 63
    if-eq p1, v2, :cond_1

    .line 64
    .line 65
    move v4, v1

    .line 66
    goto :goto_0

    .line 67
    :cond_1
    const/4 v4, 0x6

    .line 68
    goto :goto_0

    .line 69
    :cond_2
    move v4, v2

    .line 70
    :cond_3
    :goto_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 71
    .line 72
    .line 73
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 74
    .line 75
    check-cast p1, Lxuu;

    .line 76
    .line 77
    add-int/lit8 v4, v4, -0x1

    .line 78
    .line 79
    iput v4, p1, Lxuu;->c:I

    .line 80
    .line 81
    iget v2, p1, Lxuu;->b:I

    .line 82
    .line 83
    or-int/2addr v2, v1

    .line 84
    iput v2, p1, Lxuu;->b:I

    .line 85
    .line 86
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 87
    .line 88
    .line 89
    move-result-object p1

    .line 90
    check-cast p1, Lxuu;

    .line 91
    .line 92
    invoke-virtual {p0}, Laawz;->O()V

    .line 93
    .line 94
    .line 95
    iget-object v0, p0, Laawz;->b:Laaxe;

    .line 96
    .line 97
    check-cast v0, Lxrj;

    .line 98
    .line 99
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    iput-object p1, v0, Lxrj;->j:Lxuu;

    .line 103
    .line 104
    iget p1, v0, Lxrj;->b:I

    .line 105
    .line 106
    or-int/lit16 p1, p1, 0x80

    .line 107
    .line 108
    iput p1, v0, Lxrj;->b:I

    .line 109
    .line 110
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Lxrj;

    .line 115
    .line 116
    :cond_4
    return-object p0
.end method

.method public static synthetic aY(Ljava/lang/Throwable;)I
    .locals 1

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, -0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    instance-of v0, p0, Lnvq;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_1
    instance-of p0, p0, Ljava/util/concurrent/CancellationException;

    .line 12
    .line 13
    if-eqz p0, :cond_2

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_2
    const/4 p0, -0x2

    .line 18
    :goto_0
    return p0
.end method

.method public static synthetic aZ(Lorm;Lorm;)Ljava/lang/Boolean;
    .locals 2

    .line 1
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz p0, :cond_0

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Lorm;->z(Ljava/lang/Object;)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Ljava/lang/Boolean;

    .line 21
    .line 22
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_0

    .line 27
    .line 28
    const/4 v1, 0x1

    .line 29
    :cond_0
    invoke-static {v1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    return-object p0
.end method

.method public static aa(Landroid/os/Bundle;Ljava/lang/String;)Ljava/lang/Integer;
    .locals 1

    .line 1
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return-object p0
.end method

.method public static ab(Ldos;)Landroid/service/personalcontext/insight/ContextInsight;
    .locals 6

    .line 1
    invoke-virtual {p0}, Ldos;->a()Ljava/util/Collection;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Ldse;

    .line 6
    .line 7
    new-instance v2, Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 8
    .line 9
    invoke-direct {v2}, Landroid/service/personalcontext/insight/BundleInsight$Builder;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-direct {v1, v2}, Ldse;-><init>(Landroid/service/personalcontext/insight/BundleInsight$Builder;)V

    .line 13
    .line 14
    .line 15
    iget-object v2, v1, Ldse;->e:Ldir;

    .line 16
    .line 17
    sget-object v3, Ldse;->a:[Laczx;

    .line 18
    .line 19
    const/4 v4, 0x1

    .line 20
    aget-object v3, v3, v4

    .line 21
    .line 22
    iget-object v4, p0, Ldos;->a:Ldov;

    .line 23
    .line 24
    iget-object v5, v4, Ldov;->o:Ljava/lang/String;

    .line 25
    .line 26
    invoke-virtual {v2, v3, v5}, Ldir;->f(Laczx;Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    iget-object v2, v1, Ldse;->c:Ldis;

    .line 30
    .line 31
    invoke-virtual {v2, v0}, Ldis;->a(Ljava/util/Collection;)V

    .line 32
    .line 33
    .line 34
    iget-object v0, v1, Ldse;->d:Ldis;

    .line 35
    .line 36
    iget-object v2, p0, Ldos;->b:Ljava/util/List;

    .line 37
    .line 38
    invoke-virtual {v0, v2}, Ldis;->a(Ljava/util/Collection;)V

    .line 39
    .line 40
    .line 41
    iget-object v0, v1, Ldse;->b:Landroid/service/personalcontext/insight/BundleInsight$Builder;

    .line 42
    .line 43
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/BundleInsight$Builder;->build()Landroid/service/personalcontext/insight/BundleInsight;

    .line 44
    .line 45
    .line 46
    move-result-object v0

    .line 47
    const-string v1, "build(...)"

    .line 48
    .line 49
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/BundleInsight;->getDataBundle()Landroid/os/Bundle;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    const-string v3, "getDataBundle(...)"

    .line 57
    .line 58
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0, v2}, Ldos;->b(Landroid/os/Bundle;)V

    .line 62
    .line 63
    .line 64
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/BundleInsight;->getDataBundle()Landroid/os/Bundle;

    .line 65
    .line 66
    .line 67
    move-result-object p0

    .line 68
    const-string v2, "prototype_insight_id_key"

    .line 69
    .line 70
    iget v3, v4, Ldov;->n:I

    .line 71
    .line 72
    invoke-virtual {p0, v2, v3}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 73
    .line 74
    .line 75
    sget-object p0, Lacuo;->a:Lacuo;

    .line 76
    .line 77
    new-instance v2, Ljava/util/ArrayList;

    .line 78
    .line 79
    const/16 v3, 0xa

    .line 80
    .line 81
    invoke-static {p0, v3}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 82
    .line 83
    .line 84
    move-result p0

    .line 85
    invoke-direct {v2, p0}, Ljava/util/ArrayList;-><init>(I)V

    .line 86
    .line 87
    .line 88
    invoke-static {v0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    invoke-static {p0, v2}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    new-instance v0, Landroid/service/personalcontext/insight/InsightCollection$Builder;

    .line 97
    .line 98
    invoke-direct {v0, p0}, Landroid/service/personalcontext/insight/InsightCollection$Builder;-><init>(Ljava/util/Collection;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/InsightCollection$Builder;->build()Landroid/service/personalcontext/insight/InsightCollection;

    .line 102
    .line 103
    .line 104
    move-result-object p0

    .line 105
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    return-object p0
.end method

.method public static ac(Landroid/service/personalcontext/insight/ContextInsight;)Ldos;
    .locals 8

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    instance-of v1, p0, Landroid/service/personalcontext/insight/InsightCollection;

    .line 7
    .line 8
    const/4 v2, 0x0

    .line 9
    if-eqz v1, :cond_5

    .line 10
    .line 11
    check-cast p0, Landroid/service/personalcontext/insight/InsightCollection;

    .line 12
    .line 13
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Landroid/service/personalcontext/insight/InsightCollection;->getInsights()Ljava/util/List;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const-string v1, "getInsights(...)"

    .line 21
    .line 22
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    invoke-static {v0}, Lzws;->aO(Ljava/util/List;)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    invoke-static {v0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    instance-of v3, v0, Landroid/service/personalcontext/insight/BundleInsight;

    .line 34
    .line 35
    if-eqz v3, :cond_5

    .line 36
    .line 37
    check-cast v0, Landroid/service/personalcontext/insight/BundleInsight;

    .line 38
    .line 39
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/BundleInsight;->getDataBundle()Landroid/os/Bundle;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    const-string v3, "prototype_insight_id_key"

    .line 44
    .line 45
    invoke-virtual {v0, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    if-lez v0, :cond_5

    .line 50
    .line 51
    invoke-virtual {p0}, Landroid/service/personalcontext/insight/InsightCollection;->getInsights()Ljava/util/List;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    invoke-static {v0}, Lzws;->aM(Ljava/util/List;)Ljava/lang/Object;

    .line 59
    .line 60
    .line 61
    move-result-object v0

    .line 62
    const-string v4, "null cannot be cast to non-null type android.service.personalcontext.insight.BundleInsight"

    .line 63
    .line 64
    invoke-static {v0, v4}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    check-cast v0, Landroid/service/personalcontext/insight/BundleInsight;

    .line 68
    .line 69
    invoke-virtual {p0}, Landroid/service/personalcontext/insight/InsightCollection;->getInsights()Ljava/util/List;

    .line 70
    .line 71
    .line 72
    move-result-object v4

    .line 73
    invoke-static {v4, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    const/4 v1, 0x1

    .line 77
    invoke-static {v4, v1}, Lzws;->aV(Ljava/lang/Iterable;I)Ljava/util/List;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    new-instance v5, Ljava/util/ArrayList;

    .line 82
    .line 83
    const/16 v6, 0xa

    .line 84
    .line 85
    invoke-static {v4, v6}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 86
    .line 87
    .line 88
    move-result v6

    .line 89
    invoke-direct {v5, v6}, Ljava/util/ArrayList;-><init>(I)V

    .line 90
    .line 91
    .line 92
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 93
    .line 94
    .line 95
    move-result-object v4

    .line 96
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    if-eqz v6, :cond_1

    .line 101
    .line 102
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object v6

    .line 106
    invoke-static {v6}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Ljava/lang/Object;)Landroid/service/personalcontext/insight/ContextInsight;

    .line 107
    .line 108
    .line 109
    move-result-object v6

    .line 110
    invoke-static {v6}, Lacyo;->c(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    invoke-static {v6}, Lfhf;->ac(Landroid/service/personalcontext/insight/ContextInsight;)Ldos;

    .line 114
    .line 115
    .line 116
    move-result-object v7

    .line 117
    instance-of v7, v7, Ldqi;

    .line 118
    .line 119
    if-ne v1, v7, :cond_0

    .line 120
    .line 121
    move-object v6, v2

    .line 122
    :cond_0
    invoke-interface {v5, v6}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 123
    .line 124
    .line 125
    goto :goto_0

    .line 126
    :cond_1
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/BundleInsight;->getDataBundle()Landroid/os/Bundle;

    .line 127
    .line 128
    .line 129
    move-result-object v1

    .line 130
    invoke-virtual {v1, v3}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 131
    .line 132
    .line 133
    move-result v1

    .line 134
    sget-object v3, Ldov;->m:Lacwt;

    .line 135
    .line 136
    new-instance v4, Lacub;

    .line 137
    .line 138
    check-cast v3, Lacue;

    .line 139
    .line 140
    invoke-direct {v4, v3}, Lacub;-><init>(Lacue;)V

    .line 141
    .line 142
    .line 143
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 144
    .line 145
    .line 146
    move-result v3

    .line 147
    if-eqz v3, :cond_2

    .line 148
    .line 149
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 150
    .line 151
    .line 152
    move-result-object v3

    .line 153
    move-object v6, v3

    .line 154
    check-cast v6, Ldov;

    .line 155
    .line 156
    iget v6, v6, Ldov;->n:I

    .line 157
    .line 158
    if-eq v6, v1, :cond_3

    .line 159
    .line 160
    goto :goto_1

    .line 161
    :cond_2
    move-object v3, v2

    .line 162
    :cond_3
    check-cast v3, Ldov;

    .line 163
    .line 164
    if-eqz v3, :cond_5

    .line 165
    .line 166
    invoke-virtual {v3}, Ldov;->ordinal()I

    .line 167
    .line 168
    .line 169
    move-result v1

    .line 170
    packed-switch v1, :pswitch_data_0

    .line 171
    .line 172
    .line 173
    new-instance p0, Lacti;

    .line 174
    .line 175
    invoke-direct {p0}, Lacti;-><init>()V

    .line 176
    .line 177
    .line 178
    throw p0

    .line 179
    :pswitch_0
    sget-object v1, Ldqq;->c:Ldqp;

    .line 180
    .line 181
    goto :goto_2

    .line 182
    :pswitch_1
    sget-object v1, Ldqz;->c:Ldqy;

    .line 183
    .line 184
    goto :goto_2

    .line 185
    :pswitch_2
    sget-object v1, Ldpy;->c:Ldpx;

    .line 186
    .line 187
    goto :goto_2

    .line 188
    :pswitch_3
    sget-object v1, Ldrh;->c:Ldrg;

    .line 189
    .line 190
    goto :goto_2

    .line 191
    :pswitch_4
    sget-object v1, Ldrn;->c:Ldrm;

    .line 192
    .line 193
    goto :goto_2

    .line 194
    :pswitch_5
    sget-object v1, Ldqx;->c:Ldqw;

    .line 195
    .line 196
    goto :goto_2

    .line 197
    :pswitch_6
    sget-object v1, Ldpe;->c:Ldpd;

    .line 198
    .line 199
    goto :goto_2

    .line 200
    :pswitch_7
    sget-object v1, Ldqi;->c:Ldqh;

    .line 201
    .line 202
    goto :goto_2

    .line 203
    :pswitch_8
    sget-object v1, Ldrx;->c:Ldrw;

    .line 204
    .line 205
    goto :goto_2

    .line 206
    :pswitch_9
    sget-object v1, Ldpg;->c:Ldpf;

    .line 207
    .line 208
    goto :goto_2

    .line 209
    :pswitch_a
    sget-object v1, Ldqg;->c:Ldqf;

    .line 210
    .line 211
    goto :goto_2

    .line 212
    :pswitch_b
    sget-object v1, Ldqn;->c:Ldqm;

    .line 213
    .line 214
    :goto_2
    invoke-virtual {v0}, Landroid/service/personalcontext/insight/BundleInsight;->getDataBundle()Landroid/os/Bundle;

    .line 215
    .line 216
    .line 217
    move-result-object v0

    .line 218
    const-string v2, "getDataBundle(...)"

    .line 219
    .line 220
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {p0}, Landroid/service/personalcontext/insight/InsightCollection;->getOriginHints()Ljava/util/Set;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    if-nez p0, :cond_4

    .line 228
    .line 229
    sget-object p0, Lacuq;->a:Lacuq;

    .line 230
    .line 231
    :cond_4
    invoke-interface {v1, v0, v5, p0}, Ldor;->b(Landroid/os/Bundle;Ljava/util/List;Ljava/util/Set;)Ldos;

    .line 232
    .line 233
    .line 234
    move-result-object v2

    .line 235
    :cond_5
    return-object v2

    .line 236
    nop

    .line 237
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static ad(Ldop;)Landroid/service/personalcontext/hint/ContextHint;
    .locals 5

    .line 1
    new-instance v0, Ldsd;

    .line 2
    .line 3
    new-instance v1, Landroid/service/personalcontext/hint/BundleHint$Builder;

    .line 4
    .line 5
    invoke-direct {v1}, Landroid/service/personalcontext/hint/BundleHint$Builder;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, v1}, Ldsd;-><init>(Landroid/service/personalcontext/hint/BundleHint$Builder;)V

    .line 9
    .line 10
    .line 11
    iget-object v1, v0, Ldsd;->c:Ldir;

    .line 12
    .line 13
    sget-object v2, Ldsd;->a:[Laczx;

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    aget-object v2, v2, v3

    .line 17
    .line 18
    iget-object v3, p0, Ldop;->a:Ldoq;

    .line 19
    .line 20
    iget-object v4, v3, Ldoq;->D:Ljava/lang/String;

    .line 21
    .line 22
    invoke-virtual {v1, v2, v4}, Ldir;->f(Laczx;Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iget-object v0, v0, Ldsd;->b:Landroid/service/personalcontext/hint/BundleHint$Builder;

    .line 26
    .line 27
    invoke-virtual {v0}, Landroid/service/personalcontext/hint/BundleHint$Builder;->build()Landroid/service/personalcontext/hint/BundleHint;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    const-string v1, "build(...)"

    .line 32
    .line 33
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v0}, Landroid/service/personalcontext/hint/BundleHint;->getDataBundle()Landroid/os/Bundle;

    .line 37
    .line 38
    .line 39
    move-result-object v1

    .line 40
    const-string v2, "getDataBundle(...)"

    .line 41
    .line 42
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    invoke-virtual {p0, v1}, Ldop;->a(Landroid/os/Bundle;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v0}, Landroid/service/personalcontext/hint/BundleHint;->getDataBundle()Landroid/os/Bundle;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    const-string v1, "prototype_hint_id_key"

    .line 53
    .line 54
    iget v2, v3, Ldoq;->C:I

    .line 55
    .line 56
    invoke-virtual {p0, v1, v2}, Landroid/os/Bundle;->putInt(Ljava/lang/String;I)V

    .line 57
    .line 58
    .line 59
    return-object v0
.end method

.method public static ae(Landroid/service/personalcontext/hint/ContextHint;)Ldop;
    .locals 5

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    instance-of v0, p0, Landroid/service/personalcontext/hint/BundleHint;

    .line 7
    .line 8
    const/4 v1, 0x0

    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    check-cast p0, Landroid/service/personalcontext/hint/BundleHint;

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/service/personalcontext/hint/BundleHint;->getDataBundle()Landroid/os/Bundle;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    const-string v2, "prototype_hint_id_key"

    .line 18
    .line 19
    invoke-virtual {v0, v2}, Landroid/os/Bundle;->getInt(Ljava/lang/String;)I

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    sget-object v2, Ldoq;->B:Lacwt;

    .line 24
    .line 25
    new-instance v3, Lacub;

    .line 26
    .line 27
    check-cast v2, Lacue;

    .line 28
    .line 29
    invoke-direct {v3, v2}, Lacub;-><init>(Lacue;)V

    .line 30
    .line 31
    .line 32
    :goto_0
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-eqz v2, :cond_0

    .line 37
    .line 38
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    move-object v4, v2

    .line 43
    check-cast v4, Ldoq;

    .line 44
    .line 45
    iget v4, v4, Ldoq;->C:I

    .line 46
    .line 47
    if-eq v4, v0, :cond_1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_0
    move-object v2, v1

    .line 51
    :cond_1
    check-cast v2, Ldoq;

    .line 52
    .line 53
    if-eqz v2, :cond_2

    .line 54
    .line 55
    invoke-virtual {v2}, Ldoq;->ordinal()I

    .line 56
    .line 57
    .line 58
    move-result v0

    .line 59
    packed-switch v0, :pswitch_data_0

    .line 60
    .line 61
    .line 62
    new-instance p0, Lacti;

    .line 63
    .line 64
    invoke-direct {p0}, Lacti;-><init>()V

    .line 65
    .line 66
    .line 67
    throw p0

    .line 68
    :pswitch_0
    sget-object v0, Ldqo;->b:Ldox;

    .line 69
    .line 70
    goto :goto_1

    .line 71
    :pswitch_1
    sget-object v0, Ldqe;->b:Ldox;

    .line 72
    .line 73
    goto :goto_1

    .line 74
    :pswitch_2
    sget-object v0, Ldoz;->b:Ldox;

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :pswitch_3
    sget-object v0, Ldro;->b:Ldrp;

    .line 78
    .line 79
    goto :goto_1

    .line 80
    :pswitch_4
    sget-object v0, Ldoy;->b:Ldox;

    .line 81
    .line 82
    goto :goto_1

    .line 83
    :pswitch_5
    sget-object v0, Ldqv;->b:Ldox;

    .line 84
    .line 85
    goto :goto_1

    .line 86
    :pswitch_6
    sget-object v0, Ldpc;->b:Ldox;

    .line 87
    .line 88
    goto :goto_1

    .line 89
    :pswitch_7
    sget-object v0, Ldrj;->b:Ldox;

    .line 90
    .line 91
    goto :goto_1

    .line 92
    :pswitch_8
    sget-object v0, Ldqu;->c:Ldox;

    .line 93
    .line 94
    goto :goto_1

    .line 95
    :pswitch_9
    sget-object v0, Ldrc;->b:Ldox;

    .line 96
    .line 97
    goto :goto_1

    .line 98
    :pswitch_a
    sget-object v0, Ldqd;->e:Ldox;

    .line 99
    .line 100
    goto :goto_1

    .line 101
    :pswitch_b
    sget-object v0, Ldrq;->b:Ldrp;

    .line 102
    .line 103
    goto :goto_1

    .line 104
    :pswitch_c
    sget-object v0, Ldra;->b:Ldox;

    .line 105
    .line 106
    goto :goto_1

    .line 107
    :pswitch_d
    sget-object v0, Ldri;->b:Ldox;

    .line 108
    .line 109
    goto :goto_1

    .line 110
    :pswitch_e
    sget-object v0, Ldrf;->b:Ldox;

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :pswitch_f
    sget-object v0, Ldrd;->b:Ldox;

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :pswitch_10
    sget-object v0, Ldpw;->b:Ldox;

    .line 117
    .line 118
    goto :goto_1

    .line 119
    :pswitch_11
    sget-object v0, Ldqk;->b:Ldqj;

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :pswitch_12
    sget-object v0, Ldqa;->b:Ldox;

    .line 123
    .line 124
    goto :goto_1

    .line 125
    :pswitch_13
    sget-object v0, Ldrl;->b:Ldox;

    .line 126
    .line 127
    goto :goto_1

    .line 128
    :pswitch_14
    sget-object v0, Ldrk;->b:Ldox;

    .line 129
    .line 130
    goto :goto_1

    .line 131
    :pswitch_15
    sget-object v0, Ldqb;->b:Ldox;

    .line 132
    .line 133
    goto :goto_1

    .line 134
    :pswitch_16
    move-object v0, v1

    .line 135
    goto :goto_1

    .line 136
    :pswitch_17
    sget-object v0, Ldow;->b:Ldox;

    .line 137
    .line 138
    goto :goto_1

    .line 139
    :pswitch_18
    sget-object v0, Ldru;->b:Ldrp;

    .line 140
    .line 141
    goto :goto_1

    .line 142
    :pswitch_19
    sget-object v0, Ldql;->b:Ldox;

    .line 143
    .line 144
    :goto_1
    if-eqz v0, :cond_2

    .line 145
    .line 146
    invoke-virtual {p0}, Landroid/service/personalcontext/hint/BundleHint;->getDataBundle()Landroid/os/Bundle;

    .line 147
    .line 148
    .line 149
    move-result-object p0

    .line 150
    const-string v1, "getDataBundle(...)"

    .line 151
    .line 152
    invoke-static {p0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    invoke-interface {v0, p0}, Ldoo;->a(Landroid/os/Bundle;)Ldop;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    :cond_2
    return-object v1

    .line 160
    nop

    .line 161
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_19
        :pswitch_18
        :pswitch_17
        :pswitch_16
        :pswitch_15
        :pswitch_14
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_16
        :pswitch_0
    .end packed-switch
.end method

.method public static af(Landroid/graphics/RectF;Ldol;)Ldol;
    .locals 6

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v1, "insets"

    .line 7
    .line 8
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    new-instance v0, Ldol;

    .line 15
    .line 16
    iget v2, p0, Landroid/graphics/RectF;->left:F

    .line 17
    .line 18
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    iget v3, p0, Landroid/graphics/RectF;->top:F

    .line 23
    .line 24
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    iget v4, p0, Landroid/graphics/RectF;->right:F

    .line 29
    .line 30
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    iget p0, p0, Landroid/graphics/RectF;->bottom:F

    .line 35
    .line 36
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-direct {v0, v2, v3, v4, p0}, Ldol;-><init>(Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;)V

    .line 41
    .line 42
    .line 43
    invoke-static {p1, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 44
    .line 45
    .line 46
    iget-object p0, v0, Ldol;->b:Ljava/lang/Float;

    .line 47
    .line 48
    new-instance v1, Ldol;

    .line 49
    .line 50
    const/4 v2, 0x0

    .line 51
    if-eqz p0, :cond_0

    .line 52
    .line 53
    iget-object v3, p1, Ldol;->b:Ljava/lang/Float;

    .line 54
    .line 55
    if-eqz v3, :cond_0

    .line 56
    .line 57
    invoke-virtual {p0}, Ljava/lang/Float;->floatValue()F

    .line 58
    .line 59
    .line 60
    move-result p0

    .line 61
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 62
    .line 63
    .line 64
    move-result v3

    .line 65
    add-float/2addr p0, v3

    .line 66
    invoke-static {p0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :cond_0
    move-object p0, v2

    .line 72
    :goto_0
    iget-object v3, v0, Ldol;->c:Ljava/lang/Float;

    .line 73
    .line 74
    if-eqz v3, :cond_1

    .line 75
    .line 76
    iget-object v4, p1, Ldol;->c:Ljava/lang/Float;

    .line 77
    .line 78
    if-eqz v4, :cond_1

    .line 79
    .line 80
    invoke-virtual {v3}, Ljava/lang/Float;->floatValue()F

    .line 81
    .line 82
    .line 83
    move-result v3

    .line 84
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 85
    .line 86
    .line 87
    move-result v4

    .line 88
    add-float/2addr v3, v4

    .line 89
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    goto :goto_1

    .line 94
    :cond_1
    move-object v3, v2

    .line 95
    :goto_1
    iget-object v4, v0, Ldol;->d:Ljava/lang/Float;

    .line 96
    .line 97
    if-eqz v4, :cond_2

    .line 98
    .line 99
    iget-object v5, p1, Ldol;->d:Ljava/lang/Float;

    .line 100
    .line 101
    if-eqz v5, :cond_2

    .line 102
    .line 103
    invoke-virtual {v4}, Ljava/lang/Float;->floatValue()F

    .line 104
    .line 105
    .line 106
    move-result v4

    .line 107
    invoke-virtual {v5}, Ljava/lang/Float;->floatValue()F

    .line 108
    .line 109
    .line 110
    move-result v5

    .line 111
    sub-float/2addr v4, v5

    .line 112
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 113
    .line 114
    .line 115
    move-result-object v4

    .line 116
    goto :goto_2

    .line 117
    :cond_2
    move-object v4, v2

    .line 118
    :goto_2
    iget-object v0, v0, Ldol;->e:Ljava/lang/Float;

    .line 119
    .line 120
    if-eqz v0, :cond_3

    .line 121
    .line 122
    iget-object p1, p1, Ldol;->e:Ljava/lang/Float;

    .line 123
    .line 124
    if-eqz p1, :cond_3

    .line 125
    .line 126
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 127
    .line 128
    .line 129
    move-result v0

    .line 130
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 131
    .line 132
    .line 133
    move-result p1

    .line 134
    sub-float/2addr v0, p1

    .line 135
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 136
    .line 137
    .line 138
    move-result-object v2

    .line 139
    :cond_3
    invoke-direct {v1, p0, v3, v4, v2}, Ldol;-><init>(Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;Ljava/lang/Float;)V

    .line 140
    .line 141
    .line 142
    return-object v1
.end method

.method public static ag(Landroid/graphics/RectF;Ldol;)Z
    .locals 2

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "other"

    .line 7
    .line 8
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p1, Ldol;->b:Ljava/lang/Float;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    iget v1, p0, Landroid/graphics/RectF;->left:F

    .line 20
    .line 21
    cmpg-float v0, v0, v1

    .line 22
    .line 23
    if-gtz v0, :cond_3

    .line 24
    .line 25
    :cond_0
    iget-object v0, p1, Ldol;->c:Ljava/lang/Float;

    .line 26
    .line 27
    if-eqz v0, :cond_1

    .line 28
    .line 29
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 30
    .line 31
    .line 32
    move-result v0

    .line 33
    iget v1, p0, Landroid/graphics/RectF;->top:F

    .line 34
    .line 35
    cmpg-float v0, v0, v1

    .line 36
    .line 37
    if-gtz v0, :cond_3

    .line 38
    .line 39
    :cond_1
    iget-object v0, p1, Ldol;->d:Ljava/lang/Float;

    .line 40
    .line 41
    if-eqz v0, :cond_2

    .line 42
    .line 43
    invoke-virtual {v0}, Ljava/lang/Float;->floatValue()F

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    iget v1, p0, Landroid/graphics/RectF;->right:F

    .line 48
    .line 49
    cmpl-float v0, v0, v1

    .line 50
    .line 51
    if-ltz v0, :cond_3

    .line 52
    .line 53
    :cond_2
    iget-object p1, p1, Ldol;->e:Ljava/lang/Float;

    .line 54
    .line 55
    if-eqz p1, :cond_4

    .line 56
    .line 57
    invoke-virtual {p1}, Ljava/lang/Float;->floatValue()F

    .line 58
    .line 59
    .line 60
    move-result p1

    .line 61
    iget p0, p0, Landroid/graphics/RectF;->bottom:F

    .line 62
    .line 63
    cmpl-float p0, p1, p0

    .line 64
    .line 65
    if-gez p0, :cond_4

    .line 66
    .line 67
    :cond_3
    const/4 p0, 0x1

    .line 68
    goto :goto_0

    .line 69
    :cond_4
    const/4 p0, 0x0

    .line 70
    :goto_0
    return p0
.end method

.method public static ah(Ljava/nio/ByteBuffer;I)J
    .locals 2

    .line 1
    invoke-virtual {p0, p1}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    int-to-long p0, p0

    .line 6
    const-wide v0, 0xffffffffL

    .line 7
    .line 8
    .line 9
    .line 10
    .line 11
    and-long/2addr p0, v0

    .line 12
    return-wide p0
.end method

.method public static ai(Ljava/io/RandomAccessFile;I)Landroid/util/Pair;
    .locals 8

    .line 1
    invoke-virtual {p0}, Ljava/io/RandomAccessFile;->length()J

    .line 2
    .line 3
    .line 4
    move-result-wide v0

    .line 5
    const-wide/16 v2, 0x16

    .line 6
    .line 7
    cmp-long v2, v0, v2

    .line 8
    .line 9
    if-ltz v2, :cond_3

    .line 10
    .line 11
    int-to-long v2, p1

    .line 12
    const-wide/16 v4, -0x16

    .line 13
    .line 14
    add-long/2addr v4, v0

    .line 15
    invoke-static {v2, v3, v4, v5}, Ljava/lang/Math;->min(JJ)J

    .line 16
    .line 17
    .line 18
    move-result-wide v2

    .line 19
    long-to-int p1, v2

    .line 20
    const/16 v2, 0x16

    .line 21
    .line 22
    add-int/2addr p1, v2

    .line 23
    invoke-static {p1}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    sget-object v3, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 28
    .line 29
    invoke-virtual {p1, v3}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 30
    .line 31
    .line 32
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->capacity()I

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    int-to-long v3, v3

    .line 37
    sub-long/2addr v0, v3

    .line 38
    invoke-virtual {p0, v0, v1}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->array()[B

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->capacity()I

    .line 50
    .line 51
    .line 52
    move-result v5

    .line 53
    invoke-virtual {p0, v3, v4, v5}, Ljava/io/RandomAccessFile;->readFully([BII)V

    .line 54
    .line 55
    .line 56
    invoke-static {p1}, Lrfl;->U(Ljava/nio/ByteBuffer;)V

    .line 57
    .line 58
    .line 59
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->capacity()I

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    const/4 v3, -0x1

    .line 64
    if-lt p0, v2, :cond_1

    .line 65
    .line 66
    add-int/lit8 p0, p0, -0x16

    .line 67
    .line 68
    const v2, 0xffff

    .line 69
    .line 70
    .line 71
    invoke-static {p0, v2}, Ljava/lang/Math;->min(II)I

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    const/4 v4, 0x0

    .line 76
    :goto_0
    if-ge v4, v2, :cond_1

    .line 77
    .line 78
    sub-int v5, p0, v4

    .line 79
    .line 80
    invoke-virtual {p1, v5}, Ljava/nio/ByteBuffer;->getInt(I)I

    .line 81
    .line 82
    .line 83
    move-result v6

    .line 84
    const v7, 0x6054b50

    .line 85
    .line 86
    .line 87
    if-ne v6, v7, :cond_0

    .line 88
    .line 89
    add-int/lit8 v6, v5, 0x14

    .line 90
    .line 91
    invoke-virtual {p1, v6}, Ljava/nio/ByteBuffer;->getShort(I)S

    .line 92
    .line 93
    .line 94
    move-result v6

    .line 95
    int-to-char v6, v6

    .line 96
    if-eq v6, v4, :cond_2

    .line 97
    .line 98
    :cond_0
    add-int/lit8 v4, v4, 0x1

    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_1
    move v5, v3

    .line 102
    :cond_2
    if-eq v5, v3, :cond_3

    .line 103
    .line 104
    invoke-virtual {p1, v5}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 105
    .line 106
    .line 107
    invoke-virtual {p1}, Ljava/nio/ByteBuffer;->slice()Ljava/nio/ByteBuffer;

    .line 108
    .line 109
    .line 110
    move-result-object p0

    .line 111
    sget-object p1, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 112
    .line 113
    invoke-virtual {p0, p1}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 114
    .line 115
    .line 116
    int-to-long v2, v5

    .line 117
    add-long/2addr v0, v2

    .line 118
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 119
    .line 120
    .line 121
    move-result-object p1

    .line 122
    invoke-static {p0, p1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    goto :goto_1

    .line 127
    :cond_3
    const/4 p0, 0x0

    .line 128
    :goto_1
    return-object p0
.end method

.method public static aj(Ljava/lang/String;)[[Ljava/security/cert/X509Certificate;
    .locals 18

    .line 1
    const-string v0, "end < start: "

    .line 2
    .line 3
    const-string v1, "APK Signing Block sizes in header and footer do not match: "

    .line 4
    .line 5
    const-string v2, "ZIP Central Directory offset out of range: "

    .line 6
    .line 7
    const-string v3, "Not an APK file: ZIP End of Central Directory record not found in file with "

    .line 8
    .line 9
    new-instance v4, Ljava/io/RandomAccessFile;

    .line 10
    .line 11
    const-string v5, "r"

    .line 12
    .line 13
    move-object/from16 v6, p0

    .line 14
    .line 15
    invoke-direct {v4, v6, v5}, Ljava/io/RandomAccessFile;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    :try_start_0
    invoke-virtual {v4}, Ljava/io/RandomAccessFile;->length()J

    .line 19
    .line 20
    .line 21
    move-result-wide v5

    .line 22
    const-wide/16 v7, 0x16

    .line 23
    .line 24
    cmp-long v5, v5, v7

    .line 25
    .line 26
    const/4 v6, 0x0

    .line 27
    if-gez v5, :cond_0

    .line 28
    .line 29
    const/4 v5, 0x0

    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-static {v4, v6}, Lfhf;->ai(Ljava/io/RandomAccessFile;I)Landroid/util/Pair;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    if-nez v5, :cond_1

    .line 36
    .line 37
    const v5, 0xffff

    .line 38
    .line 39
    .line 40
    invoke-static {v4, v5}, Lfhf;->ai(Ljava/io/RandomAccessFile;I)Landroid/util/Pair;

    .line 41
    .line 42
    .line 43
    move-result-object v5

    .line 44
    :cond_1
    :goto_0
    if-eqz v5, :cond_12

    .line 45
    .line 46
    iget-object v3, v5, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 47
    .line 48
    move-object v15, v3

    .line 49
    check-cast v15, Ljava/nio/ByteBuffer;

    .line 50
    .line 51
    iget-object v3, v5, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 52
    .line 53
    check-cast v3, Ljava/lang/Long;

    .line 54
    .line 55
    invoke-virtual {v3}, Ljava/lang/Long;->longValue()J

    .line 56
    .line 57
    .line 58
    move-result-wide v13

    .line 59
    const-wide/16 v7, -0x14

    .line 60
    .line 61
    add-long/2addr v7, v13

    .line 62
    const-wide/16 v9, 0x0

    .line 63
    .line 64
    cmp-long v3, v7, v9

    .line 65
    .line 66
    if-ltz v3, :cond_2

    .line 67
    .line 68
    invoke-virtual {v4, v7, v8}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v4}, Ljava/io/RandomAccessFile;->readInt()I

    .line 72
    .line 73
    .line 74
    move-result v3

    .line 75
    const v5, 0x504b0607

    .line 76
    .line 77
    .line 78
    if-eq v3, v5, :cond_11

    .line 79
    .line 80
    :cond_2
    invoke-static {v15}, Lrfl;->U(Ljava/nio/ByteBuffer;)V

    .line 81
    .line 82
    .line 83
    invoke-virtual {v15}, Ljava/nio/ByteBuffer;->position()I

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    const/16 v5, 0x10

    .line 88
    .line 89
    add-int/2addr v3, v5

    .line 90
    invoke-static {v15, v3}, Lfhf;->ah(Ljava/nio/ByteBuffer;I)J

    .line 91
    .line 92
    .line 93
    move-result-wide v11

    .line 94
    cmp-long v3, v11, v13

    .line 95
    .line 96
    if-gez v3, :cond_10

    .line 97
    .line 98
    invoke-static {v15}, Lrfl;->U(Ljava/nio/ByteBuffer;)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v15}, Ljava/nio/ByteBuffer;->position()I

    .line 102
    .line 103
    .line 104
    move-result v2

    .line 105
    add-int/lit8 v2, v2, 0xc

    .line 106
    .line 107
    invoke-static {v15, v2}, Lfhf;->ah(Ljava/nio/ByteBuffer;I)J

    .line 108
    .line 109
    .line 110
    move-result-wide v2

    .line 111
    add-long/2addr v2, v11

    .line 112
    cmp-long v2, v2, v13

    .line 113
    .line 114
    if-nez v2, :cond_f

    .line 115
    .line 116
    const-wide/16 v2, 0x20

    .line 117
    .line 118
    cmp-long v2, v11, v2

    .line 119
    .line 120
    if-ltz v2, :cond_e

    .line 121
    .line 122
    const/16 v2, 0x18

    .line 123
    .line 124
    invoke-static {v2}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 125
    .line 126
    .line 127
    move-result-object v2

    .line 128
    sget-object v3, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 129
    .line 130
    invoke-virtual {v2, v3}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 131
    .line 132
    .line 133
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 134
    .line 135
    .line 136
    move-result v3

    .line 137
    int-to-long v7, v3

    .line 138
    sub-long v7, v11, v7

    .line 139
    .line 140
    invoke-virtual {v4, v7, v8}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->array()[B

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 148
    .line 149
    .line 150
    move-result v7

    .line 151
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 152
    .line 153
    .line 154
    move-result v8

    .line 155
    invoke-virtual {v4, v3, v7, v8}, Ljava/io/RandomAccessFile;->readFully([BII)V

    .line 156
    .line 157
    .line 158
    const/16 v3, 0x8

    .line 159
    .line 160
    invoke-virtual {v2, v3}, Ljava/nio/ByteBuffer;->getLong(I)J

    .line 161
    .line 162
    .line 163
    move-result-wide v7

    .line 164
    const-wide v16, 0x20676953204b5041L

    .line 165
    .line 166
    .line 167
    .line 168
    .line 169
    cmp-long v7, v7, v16

    .line 170
    .line 171
    if-nez v7, :cond_d

    .line 172
    .line 173
    invoke-virtual {v2, v5}, Ljava/nio/ByteBuffer;->getLong(I)J

    .line 174
    .line 175
    .line 176
    move-result-wide v7

    .line 177
    const-wide v16, 0x3234206b636f6c42L    # 7.465385175170059E-67

    .line 178
    .line 179
    .line 180
    .line 181
    .line 182
    cmp-long v5, v7, v16

    .line 183
    .line 184
    if-nez v5, :cond_d

    .line 185
    .line 186
    invoke-virtual {v2, v6}, Ljava/nio/ByteBuffer;->getLong(I)J

    .line 187
    .line 188
    .line 189
    move-result-wide v7

    .line 190
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 191
    .line 192
    .line 193
    move-result v2

    .line 194
    move-wide/from16 v16, v9

    .line 195
    .line 196
    int-to-long v9, v2

    .line 197
    cmp-long v2, v7, v9

    .line 198
    .line 199
    if-ltz v2, :cond_c

    .line 200
    .line 201
    const-wide/32 v9, 0x7ffffff7

    .line 202
    .line 203
    .line 204
    cmp-long v2, v7, v9

    .line 205
    .line 206
    if-gtz v2, :cond_c

    .line 207
    .line 208
    const-wide/16 v9, 0x8

    .line 209
    .line 210
    add-long/2addr v9, v7

    .line 211
    long-to-int v2, v9

    .line 212
    int-to-long v9, v2

    .line 213
    sub-long v9, v11, v9

    .line 214
    .line 215
    cmp-long v5, v9, v16

    .line 216
    .line 217
    if-ltz v5, :cond_b

    .line 218
    .line 219
    invoke-static {v2}, Ljava/nio/ByteBuffer;->allocate(I)Ljava/nio/ByteBuffer;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    sget-object v5, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 224
    .line 225
    invoke-virtual {v2, v5}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 226
    .line 227
    .line 228
    invoke-virtual {v4, v9, v10}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->array()[B

    .line 232
    .line 233
    .line 234
    move-result-object v5

    .line 235
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->arrayOffset()I

    .line 236
    .line 237
    .line 238
    move-result v3

    .line 239
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 240
    .line 241
    .line 242
    move-result v6

    .line 243
    invoke-virtual {v4, v5, v3, v6}, Ljava/io/RandomAccessFile;->readFully([BII)V

    .line 244
    .line 245
    .line 246
    const/4 v3, 0x0

    .line 247
    invoke-virtual {v2, v3}, Ljava/nio/ByteBuffer;->getLong(I)J

    .line 248
    .line 249
    .line 250
    move-result-wide v5

    .line 251
    cmp-long v3, v5, v7

    .line 252
    .line 253
    if-nez v3, :cond_a

    .line 254
    .line 255
    invoke-static {v9, v10}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 256
    .line 257
    .line 258
    move-result-object v1

    .line 259
    invoke-static {v2, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 260
    .line 261
    .line 262
    move-result-object v1

    .line 263
    iget-object v2, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 264
    .line 265
    check-cast v2, Ljava/nio/ByteBuffer;

    .line 266
    .line 267
    iget-object v1, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 268
    .line 269
    check-cast v1, Ljava/lang/Long;

    .line 270
    .line 271
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 272
    .line 273
    .line 274
    move-result-wide v9

    .line 275
    invoke-static {v2}, Lrfl;->U(Ljava/nio/ByteBuffer;)V

    .line 276
    .line 277
    .line 278
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 279
    .line 280
    .line 281
    move-result v1

    .line 282
    add-int/lit8 v1, v1, -0x18

    .line 283
    .line 284
    const-string v3, " < 8"

    .line 285
    .line 286
    const/16 v5, 0x8

    .line 287
    .line 288
    if-lt v1, v5, :cond_9

    .line 289
    .line 290
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 291
    .line 292
    .line 293
    move-result v0

    .line 294
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->capacity()I

    .line 295
    .line 296
    .line 297
    move-result v3

    .line 298
    if-gt v1, v3, :cond_8

    .line 299
    .line 300
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->limit()I

    .line 301
    .line 302
    .line 303
    move-result v3

    .line 304
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->position()I

    .line 305
    .line 306
    .line 307
    move-result v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 308
    const/4 v6, 0x0

    .line 309
    :try_start_1
    invoke-virtual {v2, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 310
    .line 311
    .line 312
    invoke-virtual {v2, v1}, Ljava/nio/ByteBuffer;->limit(I)Ljava/nio/Buffer;

    .line 313
    .line 314
    .line 315
    const/16 v0, 0x8

    .line 316
    .line 317
    invoke-virtual {v2, v0}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 318
    .line 319
    .line 320
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->slice()Ljava/nio/ByteBuffer;

    .line 321
    .line 322
    .line 323
    move-result-object v0

    .line 324
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->order()Ljava/nio/ByteOrder;

    .line 325
    .line 326
    .line 327
    move-result-object v1

    .line 328
    invoke-virtual {v0, v1}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 329
    .line 330
    .line 331
    const/4 v6, 0x0

    .line 332
    :try_start_2
    invoke-virtual {v2, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 333
    .line 334
    .line 335
    invoke-virtual {v2, v3}, Ljava/nio/ByteBuffer;->limit(I)Ljava/nio/Buffer;

    .line 336
    .line 337
    .line 338
    invoke-virtual {v2, v5}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 339
    .line 340
    .line 341
    const/4 v6, 0x0

    .line 342
    :goto_1
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->hasRemaining()Z

    .line 343
    .line 344
    .line 345
    move-result v1

    .line 346
    if-eqz v1, :cond_7

    .line 347
    .line 348
    add-int/lit8 v6, v6, 0x1

    .line 349
    .line 350
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 351
    .line 352
    .line 353
    move-result v1

    .line 354
    const/16 v5, 0x8

    .line 355
    .line 356
    if-lt v1, v5, :cond_6

    .line 357
    .line 358
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getLong()J

    .line 359
    .line 360
    .line 361
    move-result-wide v1
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 362
    const-wide/16 v7, 0x4

    .line 363
    .line 364
    cmp-long v3, v1, v7

    .line 365
    .line 366
    const-string v7, " size out of range: "

    .line 367
    .line 368
    const-string v8, "APK Signing Block entry #"

    .line 369
    .line 370
    if-ltz v3, :cond_5

    .line 371
    .line 372
    const-wide/32 v16, 0x7fffffff

    .line 373
    .line 374
    .line 375
    cmp-long v3, v1, v16

    .line 376
    .line 377
    if-gtz v3, :cond_5

    .line 378
    .line 379
    :try_start_3
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->position()I

    .line 380
    .line 381
    .line 382
    move-result v3

    .line 383
    long-to-int v1, v1

    .line 384
    add-int/2addr v3, v1

    .line 385
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 386
    .line 387
    .line 388
    move-result v2

    .line 389
    if-gt v1, v2, :cond_4

    .line 390
    .line 391
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 392
    .line 393
    .line 394
    move-result v2

    .line 395
    const v7, 0x7109871a

    .line 396
    .line 397
    .line 398
    if-ne v2, v7, :cond_3

    .line 399
    .line 400
    add-int/lit8 v1, v1, -0x4

    .line 401
    .line 402
    invoke-static {v0, v1}, Lrfl;->V(Ljava/nio/ByteBuffer;I)Ljava/nio/ByteBuffer;

    .line 403
    .line 404
    .line 405
    move-result-object v8

    .line 406
    new-instance v7, Ldlk;

    .line 407
    .line 408
    invoke-direct/range {v7 .. v15}, Ldlk;-><init>(Ljava/nio/ByteBuffer;JJJLjava/nio/ByteBuffer;)V

    .line 409
    .line 410
    .line 411
    invoke-virtual {v4}, Ljava/io/RandomAccessFile;->getChannel()Ljava/nio/channels/FileChannel;

    .line 412
    .line 413
    .line 414
    move-result-object v0

    .line 415
    invoke-static {v0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 416
    .line 417
    .line 418
    move-result-object v0

    .line 419
    invoke-static {v0, v7}, Lfhf;->cc(Ljava/nio/channels/FileChannel;Ldlk;)[[Ljava/security/cert/X509Certificate;

    .line 420
    .line 421
    .line 422
    move-result-object v0

    .line 423
    invoke-virtual {v4}, Ljava/io/RandomAccessFile;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 424
    .line 425
    .line 426
    :try_start_4
    invoke-virtual {v4}, Ljava/io/RandomAccessFile;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 427
    .line 428
    .line 429
    :catch_0
    return-object v0

    .line 430
    :cond_3
    :try_start_5
    invoke-virtual {v0, v3}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 431
    .line 432
    .line 433
    goto :goto_1

    .line 434
    :cond_4
    new-instance v2, Ldll;

    .line 435
    .line 436
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 437
    .line 438
    .line 439
    move-result v0

    .line 440
    new-instance v3, Ljava/lang/StringBuilder;

    .line 441
    .line 442
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 446
    .line 447
    .line 448
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 449
    .line 450
    .line 451
    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 452
    .line 453
    .line 454
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 455
    .line 456
    .line 457
    const-string v1, ", available: "

    .line 458
    .line 459
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 460
    .line 461
    .line 462
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 463
    .line 464
    .line 465
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 466
    .line 467
    .line 468
    move-result-object v0

    .line 469
    invoke-direct {v2, v0}, Ldll;-><init>(Ljava/lang/String;)V

    .line 470
    .line 471
    .line 472
    throw v2

    .line 473
    :cond_5
    new-instance v0, Ldll;

    .line 474
    .line 475
    new-instance v3, Ljava/lang/StringBuilder;

    .line 476
    .line 477
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 478
    .line 479
    .line 480
    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 481
    .line 482
    .line 483
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 484
    .line 485
    .line 486
    invoke-virtual {v3, v7}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 487
    .line 488
    .line 489
    invoke-virtual {v3, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 490
    .line 491
    .line 492
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 493
    .line 494
    .line 495
    move-result-object v1

    .line 496
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 497
    .line 498
    .line 499
    throw v0

    .line 500
    :cond_6
    new-instance v0, Ldll;

    .line 501
    .line 502
    const-string v1, "Insufficient data to read size of APK Signing Block entry #"

    .line 503
    .line 504
    invoke-static {v6, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 505
    .line 506
    .line 507
    move-result-object v1

    .line 508
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 509
    .line 510
    .line 511
    throw v0

    .line 512
    :cond_7
    new-instance v0, Ldll;

    .line 513
    .line 514
    const-string v1, "No APK Signature Scheme v2 block in APK Signing Block"

    .line 515
    .line 516
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 517
    .line 518
    .line 519
    throw v0

    .line 520
    :catchall_0
    move-exception v0

    .line 521
    const/4 v6, 0x0

    .line 522
    invoke-virtual {v2, v6}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 523
    .line 524
    .line 525
    invoke-virtual {v2, v3}, Ljava/nio/ByteBuffer;->limit(I)Ljava/nio/Buffer;

    .line 526
    .line 527
    .line 528
    invoke-virtual {v2, v5}, Ljava/nio/ByteBuffer;->position(I)Ljava/nio/Buffer;

    .line 529
    .line 530
    .line 531
    throw v0

    .line 532
    :cond_8
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 533
    .line 534
    const-string v3, "end > capacity: "

    .line 535
    .line 536
    const-string v5, " > "

    .line 537
    .line 538
    invoke-static {v0, v1, v3, v5}, La;->cc(IILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 539
    .line 540
    .line 541
    move-result-object v0

    .line 542
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 543
    .line 544
    .line 545
    throw v2

    .line 546
    :cond_9
    new-instance v2, Ljava/lang/IllegalArgumentException;

    .line 547
    .line 548
    new-instance v5, Ljava/lang/StringBuilder;

    .line 549
    .line 550
    invoke-direct {v5, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 551
    .line 552
    .line 553
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 554
    .line 555
    .line 556
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 557
    .line 558
    .line 559
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 560
    .line 561
    .line 562
    move-result-object v0

    .line 563
    invoke-direct {v2, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 564
    .line 565
    .line 566
    throw v2

    .line 567
    :cond_a
    new-instance v0, Ldll;

    .line 568
    .line 569
    new-instance v2, Ljava/lang/StringBuilder;

    .line 570
    .line 571
    invoke-direct {v2, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 572
    .line 573
    .line 574
    invoke-virtual {v2, v5, v6}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 575
    .line 576
    .line 577
    const-string v1, " vs "

    .line 578
    .line 579
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 580
    .line 581
    .line 582
    invoke-virtual {v2, v7, v8}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 583
    .line 584
    .line 585
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 586
    .line 587
    .line 588
    move-result-object v1

    .line 589
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 590
    .line 591
    .line 592
    throw v0

    .line 593
    :cond_b
    new-instance v0, Ldll;

    .line 594
    .line 595
    const-string v1, "APK Signing Block offset out of range: "

    .line 596
    .line 597
    invoke-static {v9, v10, v1}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 598
    .line 599
    .line 600
    move-result-object v1

    .line 601
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 602
    .line 603
    .line 604
    throw v0

    .line 605
    :cond_c
    new-instance v0, Ldll;

    .line 606
    .line 607
    const-string v1, "APK Signing Block size out of range: "

    .line 608
    .line 609
    invoke-static {v7, v8, v1}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 610
    .line 611
    .line 612
    move-result-object v1

    .line 613
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 614
    .line 615
    .line 616
    throw v0

    .line 617
    :cond_d
    new-instance v0, Ldll;

    .line 618
    .line 619
    const-string v1, "No APK Signing Block before ZIP Central Directory"

    .line 620
    .line 621
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 622
    .line 623
    .line 624
    throw v0

    .line 625
    :cond_e
    new-instance v0, Ldll;

    .line 626
    .line 627
    const-string v1, "APK too small for APK Signing Block. ZIP Central Directory offset: "

    .line 628
    .line 629
    invoke-static {v11, v12, v1}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 630
    .line 631
    .line 632
    move-result-object v1

    .line 633
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 634
    .line 635
    .line 636
    throw v0

    .line 637
    :cond_f
    new-instance v0, Ldll;

    .line 638
    .line 639
    const-string v1, "ZIP Central Directory is not immediately followed by End of Central Directory"

    .line 640
    .line 641
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 642
    .line 643
    .line 644
    throw v0

    .line 645
    :cond_10
    new-instance v0, Ldll;

    .line 646
    .line 647
    new-instance v1, Ljava/lang/StringBuilder;

    .line 648
    .line 649
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 650
    .line 651
    .line 652
    invoke-virtual {v1, v11, v12}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 653
    .line 654
    .line 655
    const-string v2, ". ZIP End of Central Directory offset: "

    .line 656
    .line 657
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 658
    .line 659
    .line 660
    invoke-virtual {v1, v13, v14}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 661
    .line 662
    .line 663
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 664
    .line 665
    .line 666
    move-result-object v1

    .line 667
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 668
    .line 669
    .line 670
    throw v0

    .line 671
    :cond_11
    new-instance v0, Ldll;

    .line 672
    .line 673
    const-string v1, "ZIP64 APK not supported"

    .line 674
    .line 675
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 676
    .line 677
    .line 678
    throw v0

    .line 679
    :cond_12
    new-instance v0, Ldll;

    .line 680
    .line 681
    invoke-virtual {v4}, Ljava/io/RandomAccessFile;->length()J

    .line 682
    .line 683
    .line 684
    move-result-wide v1

    .line 685
    new-instance v5, Ljava/lang/StringBuilder;

    .line 686
    .line 687
    invoke-direct {v5, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 688
    .line 689
    .line 690
    invoke-virtual {v5, v1, v2}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 691
    .line 692
    .line 693
    const-string v1, " bytes"

    .line 694
    .line 695
    invoke-virtual {v5, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 696
    .line 697
    .line 698
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 699
    .line 700
    .line 701
    move-result-object v1

    .line 702
    invoke-direct {v0, v1}, Ldll;-><init>(Ljava/lang/String;)V

    .line 703
    .line 704
    .line 705
    throw v0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 706
    :catchall_1
    move-exception v0

    .line 707
    :try_start_6
    invoke-virtual {v4}, Ljava/io/RandomAccessFile;->close()V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1

    .line 708
    .line 709
    .line 710
    :catch_1
    throw v0
.end method

.method public static ak(Ljava/lang/String;)V
    .locals 2

    .line 1
    const/4 v0, 0x5

    .line 2
    const-string v1, "InstallReferrerClient"

    .line 3
    .line 4
    invoke-static {v1, v0}, Landroid/util/Log;->isLoggable(Ljava/lang/String;I)Z

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    invoke-static {v1, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method

.method public static synthetic al([Ljava/lang/CharSequence;)Ljava/lang/String;
    .locals 4

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    array-length v1, p0

    .line 7
    if-lez v1, :cond_0

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    aget-object v2, p0, v2

    .line 11
    .line 12
    invoke-virtual {v0, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    :goto_0
    if-ge v2, v1, :cond_0

    .line 17
    .line 18
    const-string v3, "#"

    .line 19
    .line 20
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 21
    .line 22
    .line 23
    aget-object v3, p0, v2

    .line 24
    .line 25
    invoke-virtual {v0, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 26
    .line 27
    .line 28
    add-int/lit8 v2, v2, 0x1

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    return-object p0
.end method

.method public static am(FII)I
    .locals 7

    .line 1
    if-eq p1, p2, :cond_1

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    cmpg-float v0, p0, v0

    .line 5
    .line 6
    if-lez v0, :cond_1

    .line 7
    .line 8
    const/high16 v0, 0x3f800000    # 1.0f

    .line 9
    .line 10
    cmpl-float v0, p0, v0

    .line 11
    .line 12
    if-ltz v0, :cond_0

    .line 13
    .line 14
    move p1, p2

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    shr-int/lit8 v0, p1, 0x18

    .line 17
    .line 18
    shr-int/lit8 v1, p1, 0x10

    .line 19
    .line 20
    shr-int/lit8 v2, p1, 0x8

    .line 21
    .line 22
    and-int/lit16 p1, p1, 0xff

    .line 23
    .line 24
    shr-int/lit8 v3, p2, 0x18

    .line 25
    .line 26
    shr-int/lit8 v4, p2, 0x10

    .line 27
    .line 28
    shr-int/lit8 v5, p2, 0x8

    .line 29
    .line 30
    and-int/lit16 p2, p2, 0xff

    .line 31
    .line 32
    and-int/lit16 v3, v3, 0xff

    .line 33
    .line 34
    int-to-float v3, v3

    .line 35
    const/high16 v6, 0x437f0000    # 255.0f

    .line 36
    .line 37
    div-float/2addr v3, v6

    .line 38
    and-int/lit16 v0, v0, 0xff

    .line 39
    .line 40
    int-to-float v0, v0

    .line 41
    div-float/2addr v0, v6

    .line 42
    sub-float/2addr v3, v0

    .line 43
    mul-float/2addr v3, p0

    .line 44
    and-int/lit16 v1, v1, 0xff

    .line 45
    .line 46
    int-to-float v1, v1

    .line 47
    div-float/2addr v1, v6

    .line 48
    invoke-static {v1}, Lfhf;->ce(F)F

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    and-int/lit16 v2, v2, 0xff

    .line 53
    .line 54
    int-to-float v2, v2

    .line 55
    div-float/2addr v2, v6

    .line 56
    invoke-static {v2}, Lfhf;->ce(F)F

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    int-to-float p1, p1

    .line 61
    div-float/2addr p1, v6

    .line 62
    invoke-static {p1}, Lfhf;->ce(F)F

    .line 63
    .line 64
    .line 65
    move-result p1

    .line 66
    and-int/lit16 v4, v4, 0xff

    .line 67
    .line 68
    int-to-float v4, v4

    .line 69
    div-float/2addr v4, v6

    .line 70
    invoke-static {v4}, Lfhf;->ce(F)F

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    sub-float/2addr v4, v1

    .line 75
    mul-float/2addr v4, p0

    .line 76
    add-float/2addr v1, v4

    .line 77
    and-int/lit16 v5, v5, 0xff

    .line 78
    .line 79
    int-to-float v4, v5

    .line 80
    div-float/2addr v4, v6

    .line 81
    invoke-static {v4}, Lfhf;->ce(F)F

    .line 82
    .line 83
    .line 84
    move-result v4

    .line 85
    sub-float/2addr v4, v2

    .line 86
    mul-float/2addr v4, p0

    .line 87
    add-float/2addr v2, v4

    .line 88
    int-to-float p2, p2

    .line 89
    div-float/2addr p2, v6

    .line 90
    invoke-static {p2}, Lfhf;->ce(F)F

    .line 91
    .line 92
    .line 93
    move-result p2

    .line 94
    sub-float/2addr p2, p1

    .line 95
    mul-float/2addr p0, p2

    .line 96
    add-float/2addr p1, p0

    .line 97
    invoke-static {v1}, Lfhf;->cf(F)F

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    mul-float/2addr p0, v6

    .line 102
    invoke-static {v2}, Lfhf;->cf(F)F

    .line 103
    .line 104
    .line 105
    move-result p2

    .line 106
    mul-float/2addr p2, v6

    .line 107
    invoke-static {p1}, Lfhf;->cf(F)F

    .line 108
    .line 109
    .line 110
    move-result p1

    .line 111
    mul-float/2addr p1, v6

    .line 112
    add-float/2addr v0, v3

    .line 113
    mul-float/2addr v0, v6

    .line 114
    invoke-static {v0}, Ljava/lang/Math;->round(F)I

    .line 115
    .line 116
    .line 117
    move-result v0

    .line 118
    shl-int/lit8 v0, v0, 0x18

    .line 119
    .line 120
    invoke-static {p0}, Ljava/lang/Math;->round(F)I

    .line 121
    .line 122
    .line 123
    move-result p0

    .line 124
    shl-int/lit8 p0, p0, 0x10

    .line 125
    .line 126
    invoke-static {p2}, Ljava/lang/Math;->round(F)I

    .line 127
    .line 128
    .line 129
    move-result p2

    .line 130
    shl-int/lit8 p2, p2, 0x8

    .line 131
    .line 132
    or-int/2addr v0, p0

    .line 133
    or-int/2addr v0, p2

    .line 134
    invoke-static {p1}, Ljava/lang/Math;->round(F)I

    .line 135
    .line 136
    .line 137
    move-result p0

    .line 138
    or-int p1, v0, p0

    .line 139
    .line 140
    :cond_1
    :goto_0
    return p1
.end method

.method public static an(Ldka;Ldec;)Ldha;
    .locals 4

    .line 1
    new-instance v0, Ldha;

    .line 2
    .line 3
    sget-object v1, Ldjb;->b:Ldjb;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/high16 v3, 0x3f800000    # 1.0f

    .line 7
    .line 8
    invoke-static {p0, p1, v3, v1, v2}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-direct {v0, p0}, Ldhm;-><init>(Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public static ao(Ldka;Ldec;Z)Ldhb;
    .locals 3

    .line 1
    new-instance v0, Ldhb;

    .line 2
    .line 3
    if-eqz p2, :cond_0

    .line 4
    .line 5
    sget-object p2, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 6
    .line 7
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    invoke-virtual {p2}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    iget p2, p2, Landroid/util/DisplayMetrics;->density:F

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    const/high16 p2, 0x3f800000    # 1.0f

    .line 19
    .line 20
    :goto_0
    sget-object v1, Ldjb;->a:Ldjb;

    .line 21
    .line 22
    const/4 v2, 0x0

    .line 23
    invoke-static {p0, p1, p2, v1, v2}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    invoke-direct {v0, p0}, Ldhm;-><init>(Ljava/util/List;)V

    .line 28
    .line 29
    .line 30
    return-object v0
.end method

.method public static ap(Ldka;Ldec;I)Ldhc;
    .locals 3

    .line 1
    new-instance v0, Ldhc;

    .line 2
    .line 3
    new-instance v1, Ldje;

    .line 4
    .line 5
    invoke-direct {v1, p2}, Ldje;-><init>(I)V

    .line 6
    .line 7
    .line 8
    const/4 p2, 0x0

    .line 9
    const/high16 v2, 0x3f800000    # 1.0f

    .line 10
    .line 11
    invoke-static {p0, p1, v2, v1, p2}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    invoke-direct {v0, p0}, Ldhc;-><init>(Ljava/util/List;)V

    .line 16
    .line 17
    .line 18
    return-object v0
.end method

.method public static aq(Ldka;Ldec;)Ldhd;
    .locals 4

    .line 1
    new-instance v0, Ldhd;

    .line 2
    .line 3
    sget-object v1, Ldjb;->c:Ldjb;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/high16 v3, 0x3f800000    # 1.0f

    .line 7
    .line 8
    invoke-static {p0, p1, v3, v1, v2}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-direct {v0, p0}, Ldhm;-><init>(Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    return-object v0
.end method

.method public static ar(Ldka;Ldec;)Ldhf;
    .locals 4

    .line 1
    new-instance v0, Ldhf;

    .line 2
    .line 3
    sget-object v1, Ldkn;->a:Ljava/lang/ThreadLocal;

    .line 4
    .line 5
    invoke-static {}, Landroid/content/res/Resources;->getSystem()Landroid/content/res/Resources;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    .line 14
    .line 15
    sget-object v2, Ldjb;->e:Ldjb;

    .line 16
    .line 17
    const/4 v3, 0x1

    .line 18
    invoke-static {p0, p1, v1, v2, v3}, Ldjj;->a(Ldka;Ldec;FLdjx;Z)Ljava/util/List;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    invoke-direct {v0, p0}, Ldhm;-><init>(Ljava/util/List;)V

    .line 23
    .line 24
    .line 25
    return-object v0
.end method

.method public static as(I)Landroid/graphics/Paint$Join;
    .locals 1

    .line 1
    add-int/lit8 p0, p0, -0x1

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    sget-object p0, Landroid/graphics/Paint$Join;->BEVEL:Landroid/graphics/Paint$Join;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object p0, Landroid/graphics/Paint$Join;->ROUND:Landroid/graphics/Paint$Join;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_1
    sget-object p0, Landroid/graphics/Paint$Join;->MITER:Landroid/graphics/Paint$Join;

    .line 15
    .line 16
    :goto_0
    return-object p0
.end method

.method public static at(I)Landroid/graphics/Paint$Cap;
    .locals 1

    .line 1
    add-int/lit8 p0, p0, -0x1

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p0, v0, :cond_0

    .line 7
    .line 8
    sget-object p0, Landroid/graphics/Paint$Cap;->SQUARE:Landroid/graphics/Paint$Cap;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    sget-object p0, Landroid/graphics/Paint$Cap;->ROUND:Landroid/graphics/Paint$Cap;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_1
    sget-object p0, Landroid/graphics/Paint$Cap;->BUTT:Landroid/graphics/Paint$Cap;

    .line 15
    .line 16
    :goto_0
    return-object p0
.end method

.method public static au()[I
    .locals 1

    .line 1
    const/16 v0, 0x12

    .line 2
    .line 3
    new-array v0, v0, [I

    .line 4
    .line 5
    fill-array-data v0, :array_0

    .line 6
    .line 7
    .line 8
    return-object v0

    .line 9
    :array_0
    .array-data 4
        0x1
        0x2
        0x3
        0x4
        0x5
        0x6
        0x7
        0x8
        0x9
        0xa
        0xb
        0xc
        0xd
        0xe
        0xf
        0x10
        0x11
        0x12
    .end array-data
.end method

.method public static av(Ljava/lang/String;Ljava/lang/String;)Lddp;
    .locals 18

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    new-instance v2, Lddp;

    .line 6
    .line 7
    invoke-direct {v2}, Lddp;-><init>()V

    .line 8
    .line 9
    .line 10
    const/4 v3, 0x0

    .line 11
    move v4, v3

    .line 12
    :goto_0
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 13
    .line 14
    .line 15
    move-result v5

    .line 16
    const-string v6, "/[*"

    .line 17
    .line 18
    if-ge v4, v5, :cond_0

    .line 19
    .line 20
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    .line 21
    .line 22
    .line 23
    move-result v5

    .line 24
    invoke-virtual {v6, v5}, Ljava/lang/String;->indexOf(I)I

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    if-gez v5, :cond_0

    .line 29
    .line 30
    add-int/lit8 v4, v4, 0x1

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const/16 v5, 0x66

    .line 34
    .line 35
    if-eqz v4, :cond_1b

    .line 36
    .line 37
    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object v7

    .line 41
    invoke-static {v0, v7}, Lfhf;->cg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    sget-object v8, Lddc;->a:Lcsv;

    .line 46
    .line 47
    invoke-virtual {v8, v7}, Lcsv;->n(Ljava/lang/String;)Lddn;

    .line 48
    .line 49
    .line 50
    move-result-object v8

    .line 51
    const/4 v9, 0x3

    .line 52
    const/4 v10, 0x5

    .line 53
    const/high16 v11, -0x80000000

    .line 54
    .line 55
    const/4 v12, 0x1

    .line 56
    if-nez v8, :cond_1

    .line 57
    .line 58
    new-instance v8, Lddq;

    .line 59
    .line 60
    invoke-direct {v8, v0, v11}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 61
    .line 62
    .line 63
    invoke-virtual {v2, v8}, Lddp;->c(Lddq;)V

    .line 64
    .line 65
    .line 66
    new-instance v0, Lddq;

    .line 67
    .line 68
    invoke-direct {v0, v7, v12}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 69
    .line 70
    .line 71
    invoke-virtual {v2, v0}, Lddp;->c(Lddq;)V

    .line 72
    .line 73
    .line 74
    goto :goto_1

    .line 75
    :cond_1
    iget-object v0, v8, Lddn;->a:Ljava/lang/String;

    .line 76
    .line 77
    new-instance v7, Lddq;

    .line 78
    .line 79
    invoke-direct {v7, v0, v11}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 80
    .line 81
    .line 82
    invoke-virtual {v2, v7}, Lddp;->c(Lddq;)V

    .line 83
    .line 84
    .line 85
    iget-object v7, v8, Lddn;->c:Ljava/lang/String;

    .line 86
    .line 87
    new-instance v11, Lddq;

    .line 88
    .line 89
    invoke-static {v0, v7}, Lfhf;->cg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    invoke-direct {v11, v0, v12}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 94
    .line 95
    .line 96
    invoke-virtual {v11}, Lddq;->a()V

    .line 97
    .line 98
    .line 99
    iget-object v0, v8, Lddn;->d:Lddr;

    .line 100
    .line 101
    iget v7, v0, Ldds;->a:I

    .line 102
    .line 103
    iput v7, v11, Lddq;->d:I

    .line 104
    .line 105
    invoke-virtual {v2, v11}, Lddp;->c(Lddq;)V

    .line 106
    .line 107
    .line 108
    const/16 v7, 0x1000

    .line 109
    .line 110
    invoke-virtual {v0, v7}, Ldds;->g(I)Z

    .line 111
    .line 112
    .line 113
    move-result v7

    .line 114
    if-eqz v7, :cond_2

    .line 115
    .line 116
    new-instance v7, Lddq;

    .line 117
    .line 118
    const-string v8, "[?xml:lang=\'x-default\']"

    .line 119
    .line 120
    invoke-direct {v7, v8, v10}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 121
    .line 122
    .line 123
    invoke-virtual {v7}, Lddq;->a()V

    .line 124
    .line 125
    .line 126
    iget v0, v0, Ldds;->a:I

    .line 127
    .line 128
    iput v0, v7, Lddq;->d:I

    .line 129
    .line 130
    invoke-virtual {v2, v7}, Lddp;->c(Lddq;)V

    .line 131
    .line 132
    .line 133
    goto :goto_1

    .line 134
    :cond_2
    const/16 v7, 0x200

    .line 135
    .line 136
    invoke-virtual {v0, v7}, Ldds;->g(I)Z

    .line 137
    .line 138
    .line 139
    move-result v7

    .line 140
    if-eqz v7, :cond_3

    .line 141
    .line 142
    new-instance v7, Lddq;

    .line 143
    .line 144
    const-string v8, "[1]"

    .line 145
    .line 146
    invoke-direct {v7, v8, v9}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 147
    .line 148
    .line 149
    invoke-virtual {v7}, Lddq;->a()V

    .line 150
    .line 151
    .line 152
    iget v0, v0, Ldds;->a:I

    .line 153
    .line 154
    iput v0, v7, Lddq;->d:I

    .line 155
    .line 156
    invoke-virtual {v2, v7}, Lddp;->c(Lddq;)V

    .line 157
    .line 158
    .line 159
    :cond_3
    :goto_1
    move v0, v3

    .line 160
    move v7, v0

    .line 161
    :goto_2
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 162
    .line 163
    .line 164
    move-result v8

    .line 165
    if-ge v4, v8, :cond_1a

    .line 166
    .line 167
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    .line 168
    .line 169
    .line 170
    move-result v8

    .line 171
    const/16 v11, 0x2f

    .line 172
    .line 173
    const-string v13, "Empty XMPPath segment"

    .line 174
    .line 175
    if-ne v8, v11, :cond_4

    .line 176
    .line 177
    add-int/lit8 v4, v4, 0x1

    .line 178
    .line 179
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 180
    .line 181
    .line 182
    move-result v8

    .line 183
    if-lt v4, v8, :cond_4

    .line 184
    .line 185
    new-instance v0, Ldda;

    .line 186
    .line 187
    invoke-direct {v0, v13, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 188
    .line 189
    .line 190
    throw v0

    .line 191
    :cond_4
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    .line 192
    .line 193
    .line 194
    move-result v8

    .line 195
    const/16 v11, 0x2a

    .line 196
    .line 197
    const/16 v14, 0x5b

    .line 198
    .line 199
    if-ne v8, v11, :cond_6

    .line 200
    .line 201
    add-int/lit8 v4, v4, 0x1

    .line 202
    .line 203
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 204
    .line 205
    .line 206
    move-result v8

    .line 207
    if-ge v4, v8, :cond_5

    .line 208
    .line 209
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    .line 210
    .line 211
    .line 212
    move-result v8

    .line 213
    if-eq v8, v14, :cond_6

    .line 214
    .line 215
    :cond_5
    new-instance v0, Ldda;

    .line 216
    .line 217
    const-string v1, "Missing \'[\' after \'*\'"

    .line 218
    .line 219
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 220
    .line 221
    .line 222
    throw v0

    .line 223
    :cond_6
    invoke-virtual {v1, v4}, Ljava/lang/String;->charAt(I)C

    .line 224
    .line 225
    .line 226
    move-result v8

    .line 227
    const/4 v11, 0x6

    .line 228
    if-eq v8, v14, :cond_9

    .line 229
    .line 230
    move v0, v4

    .line 231
    :goto_3
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 232
    .line 233
    .line 234
    move-result v7

    .line 235
    if-ge v0, v7, :cond_7

    .line 236
    .line 237
    invoke-virtual {v1, v0}, Ljava/lang/String;->charAt(I)C

    .line 238
    .line 239
    .line 240
    move-result v7

    .line 241
    invoke-virtual {v6, v7}, Ljava/lang/String;->indexOf(I)I

    .line 242
    .line 243
    .line 244
    move-result v7

    .line 245
    if-gez v7, :cond_7

    .line 246
    .line 247
    add-int/lit8 v0, v0, 0x1

    .line 248
    .line 249
    goto :goto_3

    .line 250
    :cond_7
    if-eq v0, v4, :cond_8

    .line 251
    .line 252
    new-instance v7, Lddq;

    .line 253
    .line 254
    invoke-virtual {v1, v4, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 255
    .line 256
    .line 257
    move-result-object v8

    .line 258
    invoke-direct {v7, v8, v12}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 259
    .line 260
    .line 261
    move v3, v0

    .line 262
    goto/16 :goto_8

    .line 263
    .line 264
    :cond_8
    new-instance v0, Ldda;

    .line 265
    .line 266
    invoke-direct {v0, v13, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 267
    .line 268
    .line 269
    throw v0

    .line 270
    :cond_9
    add-int/lit8 v8, v4, 0x1

    .line 271
    .line 272
    invoke-virtual {v1, v8}, Ljava/lang/String;->charAt(I)C

    .line 273
    .line 274
    .line 275
    move-result v13

    .line 276
    const/16 v14, 0x30

    .line 277
    .line 278
    const/4 v15, 0x0

    .line 279
    const/16 v10, 0x5d

    .line 280
    .line 281
    if-lt v13, v14, :cond_b

    .line 282
    .line 283
    invoke-virtual {v1, v8}, Ljava/lang/String;->charAt(I)C

    .line 284
    .line 285
    .line 286
    move-result v13

    .line 287
    const/16 v3, 0x39

    .line 288
    .line 289
    if-gt v13, v3, :cond_b

    .line 290
    .line 291
    :goto_4
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 292
    .line 293
    .line 294
    move-result v13

    .line 295
    if-ge v8, v13, :cond_a

    .line 296
    .line 297
    invoke-virtual {v1, v8}, Ljava/lang/String;->charAt(I)C

    .line 298
    .line 299
    .line 300
    move-result v13

    .line 301
    if-lt v13, v14, :cond_a

    .line 302
    .line 303
    invoke-virtual {v1, v8}, Ljava/lang/String;->charAt(I)C

    .line 304
    .line 305
    .line 306
    move-result v13

    .line 307
    if-gt v13, v3, :cond_a

    .line 308
    .line 309
    add-int/lit8 v8, v8, 0x1

    .line 310
    .line 311
    goto :goto_4

    .line 312
    :cond_a
    new-instance v3, Lddq;

    .line 313
    .line 314
    invoke-direct {v3, v15, v9}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 315
    .line 316
    .line 317
    move/from16 v17, v7

    .line 318
    .line 319
    move-object v7, v3

    .line 320
    move v3, v8

    .line 321
    move/from16 v8, v17

    .line 322
    .line 323
    goto/16 :goto_7

    .line 324
    .line 325
    :cond_b
    move v3, v8

    .line 326
    :goto_5
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 327
    .line 328
    .line 329
    move-result v13

    .line 330
    if-ge v3, v13, :cond_c

    .line 331
    .line 332
    invoke-virtual {v1, v3}, Ljava/lang/String;->charAt(I)C

    .line 333
    .line 334
    .line 335
    move-result v13

    .line 336
    if-eq v13, v10, :cond_c

    .line 337
    .line 338
    invoke-virtual {v1, v3}, Ljava/lang/String;->charAt(I)C

    .line 339
    .line 340
    .line 341
    move-result v13

    .line 342
    const/16 v14, 0x3d

    .line 343
    .line 344
    if-eq v13, v14, :cond_c

    .line 345
    .line 346
    add-int/lit8 v3, v3, 0x1

    .line 347
    .line 348
    goto :goto_5

    .line 349
    :cond_c
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 350
    .line 351
    .line 352
    move-result v13

    .line 353
    if-ge v3, v13, :cond_19

    .line 354
    .line 355
    invoke-virtual {v1, v3}, Ljava/lang/String;->charAt(I)C

    .line 356
    .line 357
    .line 358
    move-result v13

    .line 359
    if-ne v13, v10, :cond_e

    .line 360
    .line 361
    invoke-virtual {v1, v4, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 362
    .line 363
    .line 364
    move-result-object v8

    .line 365
    const-string v13, "[last()"

    .line 366
    .line 367
    invoke-virtual {v13, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 368
    .line 369
    .line 370
    move-result v8

    .line 371
    if-eqz v8, :cond_d

    .line 372
    .line 373
    new-instance v8, Lddq;

    .line 374
    .line 375
    const/4 v13, 0x4

    .line 376
    invoke-direct {v8, v15, v13}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 377
    .line 378
    .line 379
    move-object/from16 v17, v8

    .line 380
    .line 381
    move v8, v7

    .line 382
    move-object/from16 v7, v17

    .line 383
    .line 384
    goto :goto_7

    .line 385
    :cond_d
    new-instance v0, Ldda;

    .line 386
    .line 387
    const-string v1, "Invalid non-numeric array index"

    .line 388
    .line 389
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 390
    .line 391
    .line 392
    throw v0

    .line 393
    :cond_e
    add-int/lit8 v0, v3, 0x1

    .line 394
    .line 395
    invoke-virtual {v1, v0}, Ljava/lang/String;->charAt(I)C

    .line 396
    .line 397
    .line 398
    move-result v0

    .line 399
    const/16 v7, 0x27

    .line 400
    .line 401
    if-eq v0, v7, :cond_f

    .line 402
    .line 403
    const/16 v7, 0x22

    .line 404
    .line 405
    if-eq v0, v7, :cond_f

    .line 406
    .line 407
    new-instance v0, Ldda;

    .line 408
    .line 409
    const-string v1, "Invalid quote in array selector"

    .line 410
    .line 411
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 412
    .line 413
    .line 414
    throw v0

    .line 415
    :cond_f
    add-int/lit8 v7, v3, 0x2

    .line 416
    .line 417
    :goto_6
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 418
    .line 419
    .line 420
    move-result v13

    .line 421
    if-ge v7, v13, :cond_11

    .line 422
    .line 423
    invoke-virtual {v1, v7}, Ljava/lang/String;->charAt(I)C

    .line 424
    .line 425
    .line 426
    move-result v13

    .line 427
    if-ne v13, v0, :cond_10

    .line 428
    .line 429
    add-int/lit8 v13, v7, 0x1

    .line 430
    .line 431
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 432
    .line 433
    .line 434
    move-result v14

    .line 435
    if-ge v13, v14, :cond_11

    .line 436
    .line 437
    invoke-virtual {v1, v13}, Ljava/lang/String;->charAt(I)C

    .line 438
    .line 439
    .line 440
    move-result v14

    .line 441
    if-ne v14, v0, :cond_11

    .line 442
    .line 443
    move v7, v13

    .line 444
    :cond_10
    add-int/2addr v7, v12

    .line 445
    goto :goto_6

    .line 446
    :cond_11
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 447
    .line 448
    .line 449
    move-result v0

    .line 450
    if-ge v7, v0, :cond_18

    .line 451
    .line 452
    add-int/lit8 v0, v7, 0x1

    .line 453
    .line 454
    new-instance v7, Lddq;

    .line 455
    .line 456
    invoke-direct {v7, v15, v11}, Lddq;-><init>(Ljava/lang/String;I)V

    .line 457
    .line 458
    .line 459
    move/from16 v17, v3

    .line 460
    .line 461
    move v3, v0

    .line 462
    move/from16 v0, v17

    .line 463
    .line 464
    :goto_7
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 465
    .line 466
    .line 467
    move-result v13

    .line 468
    if-ge v3, v13, :cond_17

    .line 469
    .line 470
    invoke-virtual {v1, v3}, Ljava/lang/String;->charAt(I)C

    .line 471
    .line 472
    .line 473
    move-result v13

    .line 474
    if-ne v13, v10, :cond_17

    .line 475
    .line 476
    add-int/lit8 v3, v3, 0x1

    .line 477
    .line 478
    invoke-virtual {v1, v4, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 479
    .line 480
    .line 481
    move-result-object v4

    .line 482
    iput-object v4, v7, Lddq;->a:Ljava/lang/String;

    .line 483
    .line 484
    move v4, v8

    .line 485
    :goto_8
    iget v8, v7, Lddq;->b:I

    .line 486
    .line 487
    const-string v10, "Only xml:lang allowed with \'@\'"

    .line 488
    .line 489
    const/16 v13, 0x3f

    .line 490
    .line 491
    const/16 v14, 0x40

    .line 492
    .line 493
    const/4 v15, 0x2

    .line 494
    if-ne v8, v12, :cond_14

    .line 495
    .line 496
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 497
    .line 498
    const/4 v11, 0x0

    .line 499
    invoke-virtual {v8, v11}, Ljava/lang/String;->charAt(I)C

    .line 500
    .line 501
    .line 502
    move-result v8

    .line 503
    if-ne v8, v14, :cond_12

    .line 504
    .line 505
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 506
    .line 507
    invoke-virtual {v8, v12}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 508
    .line 509
    .line 510
    move-result-object v8

    .line 511
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 512
    .line 513
    .line 514
    move-result-object v8

    .line 515
    const-string v11, "?"

    .line 516
    .line 517
    invoke-virtual {v11, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 518
    .line 519
    .line 520
    move-result-object v8

    .line 521
    iput-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 522
    .line 523
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 524
    .line 525
    const-string v11, "?xml:lang"

    .line 526
    .line 527
    invoke-virtual {v11, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 528
    .line 529
    .line 530
    move-result v8

    .line 531
    if-nez v8, :cond_12

    .line 532
    .line 533
    new-instance v0, Ldda;

    .line 534
    .line 535
    invoke-direct {v0, v10, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 536
    .line 537
    .line 538
    throw v0

    .line 539
    :cond_12
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 540
    .line 541
    const/4 v10, 0x0

    .line 542
    invoke-virtual {v8, v10}, Ljava/lang/String;->charAt(I)C

    .line 543
    .line 544
    .line 545
    move-result v8

    .line 546
    if-ne v8, v13, :cond_13

    .line 547
    .line 548
    iput v15, v7, Lddq;->b:I

    .line 549
    .line 550
    add-int/lit8 v4, v4, 0x1

    .line 551
    .line 552
    :cond_13
    invoke-virtual {v1, v4, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 553
    .line 554
    .line 555
    move-result-object v8

    .line 556
    invoke-static {v8}, Lfhf;->ch(Ljava/lang/String;)V

    .line 557
    .line 558
    .line 559
    goto :goto_9

    .line 560
    :cond_14
    if-ne v8, v11, :cond_16

    .line 561
    .line 562
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 563
    .line 564
    invoke-virtual {v8, v12}, Ljava/lang/String;->charAt(I)C

    .line 565
    .line 566
    .line 567
    move-result v8

    .line 568
    if-ne v8, v14, :cond_15

    .line 569
    .line 570
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 571
    .line 572
    invoke-virtual {v8, v15}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 573
    .line 574
    .line 575
    move-result-object v8

    .line 576
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 577
    .line 578
    .line 579
    move-result-object v8

    .line 580
    const-string v11, "[?"

    .line 581
    .line 582
    invoke-virtual {v11, v8}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 583
    .line 584
    .line 585
    move-result-object v8

    .line 586
    iput-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 587
    .line 588
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 589
    .line 590
    const-string v11, "[?xml:lang="

    .line 591
    .line 592
    invoke-virtual {v8, v11}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 593
    .line 594
    .line 595
    move-result v8

    .line 596
    if-nez v8, :cond_15

    .line 597
    .line 598
    new-instance v0, Ldda;

    .line 599
    .line 600
    invoke-direct {v0, v10, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 601
    .line 602
    .line 603
    throw v0

    .line 604
    :cond_15
    iget-object v8, v7, Lddq;->a:Ljava/lang/String;

    .line 605
    .line 606
    invoke-virtual {v8, v12}, Ljava/lang/String;->charAt(I)C

    .line 607
    .line 608
    .line 609
    move-result v8

    .line 610
    if-ne v8, v13, :cond_16

    .line 611
    .line 612
    add-int/lit8 v4, v4, 0x1

    .line 613
    .line 614
    const/4 v8, 0x5

    .line 615
    iput v8, v7, Lddq;->b:I

    .line 616
    .line 617
    invoke-virtual {v1, v4, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 618
    .line 619
    .line 620
    move-result-object v10

    .line 621
    invoke-static {v10}, Lfhf;->ch(Ljava/lang/String;)V

    .line 622
    .line 623
    .line 624
    :cond_16
    :goto_9
    invoke-virtual {v2, v7}, Lddp;->c(Lddq;)V

    .line 625
    .line 626
    .line 627
    move v7, v4

    .line 628
    move v4, v3

    .line 629
    goto/16 :goto_2

    .line 630
    .line 631
    :cond_17
    new-instance v0, Ldda;

    .line 632
    .line 633
    const-string v1, "Missing \']\' for array index"

    .line 634
    .line 635
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 636
    .line 637
    .line 638
    throw v0

    .line 639
    :cond_18
    new-instance v0, Ldda;

    .line 640
    .line 641
    const-string v1, "No terminating quote for array selector"

    .line 642
    .line 643
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 644
    .line 645
    .line 646
    throw v0

    .line 647
    :cond_19
    new-instance v0, Ldda;

    .line 648
    .line 649
    const-string v1, "Missing \']\' or \'=\' for array index"

    .line 650
    .line 651
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 652
    .line 653
    .line 654
    throw v0

    .line 655
    :cond_1a
    return-object v2

    .line 656
    :cond_1b
    new-instance v0, Ldda;

    .line 657
    .line 658
    const-string v1, "Empty initial XMPPath step"

    .line 659
    .line 660
    invoke-direct {v0, v1, v5}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 661
    .line 662
    .line 663
    throw v0
.end method

.method public static aw(Lddl;Ljava/lang/String;)I
    .locals 5

    .line 1
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/16 v1, 0x200

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ldds;->g(I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_3

    .line 12
    .line 13
    const/4 v0, 0x1

    .line 14
    move v1, v0

    .line 15
    :goto_0
    invoke-virtual {p0}, Lddl;->a()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-gt v1, v2, :cond_1

    .line 20
    .line 21
    invoke-virtual {p0, v1}, Lddl;->e(I)Lddl;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    invoke-virtual {v2}, Lddl;->t()Z

    .line 26
    .line 27
    .line 28
    move-result v3

    .line 29
    if-eqz v3, :cond_0

    .line 30
    .line 31
    invoke-virtual {v2, v0}, Lddl;->f(I)Lddl;

    .line 32
    .line 33
    .line 34
    move-result-object v3

    .line 35
    iget-object v3, v3, Lddl;->a:Ljava/lang/String;

    .line 36
    .line 37
    const-string v4, "xml:lang"

    .line 38
    .line 39
    invoke-virtual {v4, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v3

    .line 43
    if-eqz v3, :cond_0

    .line 44
    .line 45
    invoke-virtual {v2, v0}, Lddl;->f(I)Lddl;

    .line 46
    .line 47
    .line 48
    move-result-object v2

    .line 49
    iget-object v2, v2, Lddl;->b:Ljava/lang/String;

    .line 50
    .line 51
    invoke-virtual {p1, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v2

    .line 55
    if-nez v2, :cond_2

    .line 56
    .line 57
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    const/4 v1, -0x1

    .line 61
    :cond_2
    return v1

    .line 62
    :cond_3
    new-instance p0, Ldda;

    .line 63
    .line 64
    const-string p1, "Language item must be used on array"

    .line 65
    .line 66
    const/16 v0, 0x66

    .line 67
    .line 68
    invoke-direct {p0, p1, v0}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 69
    .line 70
    .line 71
    throw p0
.end method

.method public static ax(Lddl;Ljava/lang/String;Z)Lddl;
    .locals 5

    .line 1
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/high16 v1, -0x80000000

    .line 6
    .line 7
    invoke-virtual {v0, v1}, Ldds;->g(I)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const/4 v1, 0x1

    .line 12
    if-nez v0, :cond_2

    .line 13
    .line 14
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    const/16 v2, 0x100

    .line 19
    .line 20
    invoke-virtual {v0, v2}, Ldds;->g(I)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-nez v0, :cond_2

    .line 25
    .line 26
    iget-boolean v0, p0, Lddl;->e:Z

    .line 27
    .line 28
    const/16 v3, 0x66

    .line 29
    .line 30
    if-eqz v0, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    const/16 v4, 0x200

    .line 37
    .line 38
    invoke-virtual {v0, v4}, Ldds;->g(I)Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-nez v0, :cond_0

    .line 43
    .line 44
    if-eqz p2, :cond_2

    .line 45
    .line 46
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    invoke-virtual {v0, v2, v1}, Ldds;->e(IZ)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    new-instance p0, Ldda;

    .line 55
    .line 56
    const-string p1, "Named children not allowed for arrays"

    .line 57
    .line 58
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 59
    .line 60
    .line 61
    throw p0

    .line 62
    :cond_1
    new-instance p0, Ldda;

    .line 63
    .line 64
    const-string p1, "Named children only allowed for schemas and structs"

    .line 65
    .line 66
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 67
    .line 68
    .line 69
    throw p0

    .line 70
    :cond_2
    :goto_0
    invoke-virtual {p0, p1}, Lddl;->c(Ljava/lang/String;)Lddl;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    if-nez v0, :cond_3

    .line 75
    .line 76
    if-eqz p2, :cond_3

    .line 77
    .line 78
    new-instance p2, Lddu;

    .line 79
    .line 80
    invoke-direct {p2}, Lddu;-><init>()V

    .line 81
    .line 82
    .line 83
    new-instance v0, Lddl;

    .line 84
    .line 85
    const/4 v2, 0x0

    .line 86
    invoke-direct {v0, p1, v2, p2}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 87
    .line 88
    .line 89
    iput-boolean v1, v0, Lddl;->e:Z

    .line 90
    .line 91
    invoke-virtual {p0, v0}, Lddl;->k(Lddl;)V

    .line 92
    .line 93
    .line 94
    :cond_3
    return-object v0
.end method

.method public static ay(Lddl;Lddp;ZLddu;)Lddl;
    .locals 18

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move/from16 v1, p2

    .line 4
    .line 5
    const-string v2, "xml:lang"

    .line 6
    .line 7
    invoke-virtual {v0}, Lddp;->a()I

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    const/16 v4, 0x66

    .line 12
    .line 13
    if-eqz v3, :cond_22

    .line 14
    .line 15
    const/4 v3, 0x0

    .line 16
    invoke-virtual {v0, v3}, Lddp;->b(I)Lddq;

    .line 17
    .line 18
    .line 19
    move-result-object v5

    .line 20
    iget-object v5, v5, Lddq;->a:Ljava/lang/String;

    .line 21
    .line 22
    const/4 v6, 0x0

    .line 23
    move-object/from16 v7, p0

    .line 24
    .line 25
    invoke-static {v7, v5, v6, v1}, Lfhf;->az(Lddl;Ljava/lang/String;Ljava/lang/String;Z)Lddl;

    .line 26
    .line 27
    .line 28
    move-result-object v5

    .line 29
    if-eqz v5, :cond_20

    .line 30
    .line 31
    iget-boolean v7, v5, Lddl;->e:Z

    .line 32
    .line 33
    if-eqz v7, :cond_0

    .line 34
    .line 35
    iput-boolean v3, v5, Lddl;->e:Z

    .line 36
    .line 37
    move-object v7, v5

    .line 38
    goto :goto_0

    .line 39
    :cond_0
    move-object v7, v6

    .line 40
    :goto_0
    const/4 v8, 0x1

    .line 41
    move v9, v8

    .line 42
    :goto_1
    :try_start_0
    invoke-virtual {v0}, Lddp;->a()I

    .line 43
    .line 44
    .line 45
    move-result v10

    .line 46
    if-ge v9, v10, :cond_1e

    .line 47
    .line 48
    invoke-virtual {v0, v9}, Lddp;->b(I)Lddq;

    .line 49
    .line 50
    .line 51
    move-result-object v10

    .line 52
    iget v11, v10, Lddq;->b:I

    .line 53
    .line 54
    const/16 v12, 0x100

    .line 55
    .line 56
    const/4 v13, -0x1

    .line 57
    if-ne v11, v8, :cond_1

    .line 58
    .line 59
    iget-object v10, v10, Lddq;->a:Ljava/lang/String;

    .line 60
    .line 61
    invoke-static {v5, v10, v1}, Lfhf;->ax(Lddl;Ljava/lang/String;Z)Lddl;

    .line 62
    .line 63
    .line 64
    move-result-object v5

    .line 65
    move/from16 v17, v3

    .line 66
    .line 67
    move/from16 v16, v8

    .line 68
    .line 69
    move/from16 p0, v13

    .line 70
    .line 71
    move v8, v1

    .line 72
    goto/16 :goto_a

    .line 73
    .line 74
    :cond_1
    const/4 v14, 0x2

    .line 75
    if-ne v11, v14, :cond_4

    .line 76
    .line 77
    iget-object v10, v10, Lddq;->a:Ljava/lang/String;

    .line 78
    .line 79
    invoke-virtual {v10, v8}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v10

    .line 83
    invoke-virtual {v5, v10}, Lddl;->d(Ljava/lang/String;)Lddl;

    .line 84
    .line 85
    .line 86
    move-result-object v11

    .line 87
    if-nez v11, :cond_3

    .line 88
    .line 89
    if-eqz v1, :cond_2

    .line 90
    .line 91
    new-instance v11, Lddl;

    .line 92
    .line 93
    invoke-direct {v11, v10, v6, v6}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 94
    .line 95
    .line 96
    iput-boolean v8, v11, Lddl;->e:Z

    .line 97
    .line 98
    invoke-virtual {v5, v11}, Lddl;->l(Lddl;)V

    .line 99
    .line 100
    .line 101
    move/from16 v17, v3

    .line 102
    .line 103
    move/from16 v16, v8

    .line 104
    .line 105
    move-object v5, v11

    .line 106
    move/from16 p0, v13

    .line 107
    .line 108
    goto/16 :goto_a

    .line 109
    .line 110
    :cond_2
    move v5, v3

    .line 111
    goto :goto_2

    .line 112
    :cond_3
    move v5, v1

    .line 113
    :goto_2
    move/from16 v17, v3

    .line 114
    .line 115
    move/from16 v16, v8

    .line 116
    .line 117
    move/from16 p0, v13

    .line 118
    .line 119
    move v8, v5

    .line 120
    move-object v5, v11

    .line 121
    goto/16 :goto_a

    .line 122
    .line 123
    :cond_4
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 124
    .line 125
    .line 126
    move-result-object v14

    .line 127
    const/16 v15, 0x200

    .line 128
    .line 129
    invoke-virtual {v14, v15}, Ldds;->g(I)Z

    .line 130
    .line 131
    .line 132
    move-result v14
    :try_end_0
    .catch Ldda; {:try_start_0 .. :try_end_0} :catch_1

    .line 133
    if-eqz v14, :cond_1d

    .line 134
    .line 135
    const/4 v14, 0x3

    .line 136
    const-string v15, "[]"

    .line 137
    .line 138
    if-ne v11, v14, :cond_8

    .line 139
    .line 140
    :try_start_1
    iget-object v10, v10, Lddq;->a:Ljava/lang/String;
    :try_end_1
    .catch Ldda; {:try_start_1 .. :try_end_1} :catch_1

    .line 141
    .line 142
    :try_start_2
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 143
    .line 144
    .line 145
    move-result v11

    .line 146
    add-int/2addr v11, v13

    .line 147
    invoke-virtual {v10, v8, v11}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 148
    .line 149
    .line 150
    move-result-object v10

    .line 151
    invoke-static {v10}, Ljava/lang/Integer;->parseInt(Ljava/lang/String;)I

    .line 152
    .line 153
    .line 154
    move-result v10
    :try_end_2
    .catch Ljava/lang/NumberFormatException; {:try_start_2 .. :try_end_2} :catch_0
    .catch Ldda; {:try_start_2 .. :try_end_2} :catch_1

    .line 155
    if-lez v10, :cond_7

    .line 156
    .line 157
    if-eqz v1, :cond_6

    .line 158
    .line 159
    :try_start_3
    invoke-virtual {v5}, Lddl;->a()I

    .line 160
    .line 161
    .line 162
    move-result v11

    .line 163
    add-int/2addr v11, v8

    .line 164
    if-ne v10, v11, :cond_5

    .line 165
    .line 166
    new-instance v11, Lddl;

    .line 167
    .line 168
    invoke-direct {v11, v15, v6, v6}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 169
    .line 170
    .line 171
    iput-boolean v8, v11, Lddl;->e:Z

    .line 172
    .line 173
    invoke-virtual {v5, v11}, Lddl;->k(Lddl;)V
    :try_end_3
    .catch Ldda; {:try_start_3 .. :try_end_3} :catch_1

    .line 174
    .line 175
    .line 176
    :cond_5
    move/from16 v17, v3

    .line 177
    .line 178
    move/from16 v16, v8

    .line 179
    .line 180
    move/from16 p0, v13

    .line 181
    .line 182
    goto/16 :goto_9

    .line 183
    .line 184
    :cond_6
    move/from16 v17, v3

    .line 185
    .line 186
    move/from16 v16, v8

    .line 187
    .line 188
    move/from16 p0, v13

    .line 189
    .line 190
    move/from16 v8, v17

    .line 191
    .line 192
    goto/16 :goto_9

    .line 193
    .line 194
    :cond_7
    :try_start_4
    new-instance v0, Ldda;

    .line 195
    .line 196
    const-string v1, "Array index must be larger than zero"

    .line 197
    .line 198
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 199
    .line 200
    .line 201
    throw v0
    :try_end_4
    .catch Ljava/lang/NumberFormatException; {:try_start_4 .. :try_end_4} :catch_0
    .catch Ldda; {:try_start_4 .. :try_end_4} :catch_1

    .line 202
    :catch_0
    :try_start_5
    new-instance v0, Ldda;

    .line 203
    .line 204
    const-string v1, "Array index not digits."

    .line 205
    .line 206
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 207
    .line 208
    .line 209
    throw v0

    .line 210
    :cond_8
    const/4 v14, 0x4

    .line 211
    if-ne v11, v14, :cond_9

    .line 212
    .line 213
    invoke-virtual {v5}, Lddl;->a()I

    .line 214
    .line 215
    .line 216
    move-result v10

    .line 217
    move/from16 v17, v3

    .line 218
    .line 219
    move/from16 v16, v8

    .line 220
    .line 221
    move/from16 p0, v13

    .line 222
    .line 223
    goto/16 :goto_8

    .line 224
    .line 225
    :cond_9
    const/4 v14, 0x6

    .line 226
    if-ne v11, v14, :cond_e

    .line 227
    .line 228
    iget-object v10, v10, Lddq;->a:Ljava/lang/String;

    .line 229
    .line 230
    invoke-static {v10}, Lddg;->f(Ljava/lang/String;)[Ljava/lang/String;

    .line 231
    .line 232
    .line 233
    move-result-object v10

    .line 234
    aget-object v11, v10, v3

    .line 235
    .line 236
    aget-object v10, v10, v8

    .line 237
    .line 238
    move v15, v8

    .line 239
    move/from16 p0, v13

    .line 240
    .line 241
    move/from16 v14, p0

    .line 242
    .line 243
    :goto_3
    invoke-virtual {v5}, Lddl;->a()I

    .line 244
    .line 245
    .line 246
    move-result v13

    .line 247
    if-gt v15, v13, :cond_d

    .line 248
    .line 249
    if-gez v14, :cond_d

    .line 250
    .line 251
    invoke-virtual {v5, v15}, Lddl;->e(I)Lddl;

    .line 252
    .line 253
    .line 254
    move-result-object v13

    .line 255
    move/from16 v16, v8

    .line 256
    .line 257
    invoke-virtual {v13}, Lddl;->g()Lddu;

    .line 258
    .line 259
    .line 260
    move-result-object v8

    .line 261
    invoke-virtual {v8, v12}, Ldds;->g(I)Z

    .line 262
    .line 263
    .line 264
    move-result v8

    .line 265
    if-eqz v8, :cond_c

    .line 266
    .line 267
    move/from16 v8, v16

    .line 268
    .line 269
    :goto_4
    invoke-virtual {v13}, Lddl;->a()I

    .line 270
    .line 271
    .line 272
    move-result v12

    .line 273
    if-gt v8, v12, :cond_b

    .line 274
    .line 275
    invoke-virtual {v13, v8}, Lddl;->e(I)Lddl;

    .line 276
    .line 277
    .line 278
    move-result-object v12

    .line 279
    move/from16 v17, v3

    .line 280
    .line 281
    iget-object v3, v12, Lddl;->a:Ljava/lang/String;

    .line 282
    .line 283
    invoke-virtual {v11, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 284
    .line 285
    .line 286
    move-result v3

    .line 287
    if-eqz v3, :cond_a

    .line 288
    .line 289
    iget-object v3, v12, Lddl;->b:Ljava/lang/String;

    .line 290
    .line 291
    invoke-virtual {v10, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 292
    .line 293
    .line 294
    move-result v3

    .line 295
    if-eqz v3, :cond_a

    .line 296
    .line 297
    move v14, v15

    .line 298
    goto :goto_5

    .line 299
    :cond_a
    add-int/lit8 v8, v8, 0x1

    .line 300
    .line 301
    move/from16 v3, v17

    .line 302
    .line 303
    goto :goto_4

    .line 304
    :cond_b
    move/from16 v17, v3

    .line 305
    .line 306
    :goto_5
    add-int/lit8 v15, v15, 0x1

    .line 307
    .line 308
    move/from16 v8, v16

    .line 309
    .line 310
    move/from16 v3, v17

    .line 311
    .line 312
    const/16 v12, 0x100

    .line 313
    .line 314
    goto :goto_3

    .line 315
    :cond_c
    new-instance v0, Ldda;

    .line 316
    .line 317
    const-string v1, "Field selector must be used on array of struct"

    .line 318
    .line 319
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 320
    .line 321
    .line 322
    throw v0

    .line 323
    :cond_d
    move/from16 v17, v3

    .line 324
    .line 325
    move/from16 v16, v8

    .line 326
    .line 327
    move v8, v1

    .line 328
    move v10, v14

    .line 329
    goto/16 :goto_9

    .line 330
    .line 331
    :cond_e
    move/from16 v17, v3

    .line 332
    .line 333
    move/from16 v16, v8

    .line 334
    .line 335
    move/from16 p0, v13

    .line 336
    .line 337
    const/4 v3, 0x5

    .line 338
    if-ne v11, v3, :cond_1c

    .line 339
    .line 340
    iget-object v3, v10, Lddq;->a:Ljava/lang/String;

    .line 341
    .line 342
    invoke-static {v3}, Lddg;->f(Ljava/lang/String;)[Ljava/lang/String;

    .line 343
    .line 344
    .line 345
    move-result-object v3

    .line 346
    aget-object v8, v3, v17

    .line 347
    .line 348
    aget-object v3, v3, v16

    .line 349
    .line 350
    iget v10, v10, Lddq;->d:I

    .line 351
    .line 352
    invoke-virtual {v2, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 353
    .line 354
    .line 355
    move-result v11

    .line 356
    if-eqz v11, :cond_10

    .line 357
    .line 358
    invoke-static {v3}, Lddg;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 359
    .line 360
    .line 361
    move-result-object v3

    .line 362
    invoke-static {v5, v3}, Lfhf;->aw(Lddl;Ljava/lang/String;)I

    .line 363
    .line 364
    .line 365
    move-result v3

    .line 366
    if-gez v3, :cond_f

    .line 367
    .line 368
    and-int/lit16 v10, v10, 0x1000

    .line 369
    .line 370
    if-lez v10, :cond_f

    .line 371
    .line 372
    new-instance v3, Lddl;

    .line 373
    .line 374
    invoke-direct {v3, v15, v6, v6}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 375
    .line 376
    .line 377
    new-instance v8, Lddl;

    .line 378
    .line 379
    const-string v10, "x-default"

    .line 380
    .line 381
    invoke-direct {v8, v2, v10, v6}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 382
    .line 383
    .line 384
    invoke-virtual {v3, v8}, Lddl;->l(Lddl;)V

    .line 385
    .line 386
    .line 387
    invoke-virtual {v5, v3}, Lddl;->u(Lddl;)V

    .line 388
    .line 389
    .line 390
    move/from16 v10, v16

    .line 391
    .line 392
    goto :goto_8

    .line 393
    :cond_f
    move v10, v3

    .line 394
    goto :goto_8

    .line 395
    :cond_10
    move/from16 v10, v16

    .line 396
    .line 397
    :goto_6
    invoke-virtual {v5}, Lddl;->a()I

    .line 398
    .line 399
    .line 400
    move-result v11

    .line 401
    if-ge v10, v11, :cond_13

    .line 402
    .line 403
    invoke-virtual {v5, v10}, Lddl;->e(I)Lddl;

    .line 404
    .line 405
    .line 406
    move-result-object v11

    .line 407
    invoke-virtual {v11}, Lddl;->i()Ljava/util/Iterator;

    .line 408
    .line 409
    .line 410
    move-result-object v11

    .line 411
    :goto_7
    invoke-interface {v11}, Ljava/util/Iterator;->hasNext()Z

    .line 412
    .line 413
    .line 414
    move-result v12

    .line 415
    if-eqz v12, :cond_12

    .line 416
    .line 417
    invoke-interface {v11}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 418
    .line 419
    .line 420
    move-result-object v12

    .line 421
    check-cast v12, Lddl;

    .line 422
    .line 423
    iget-object v13, v12, Lddl;->a:Ljava/lang/String;

    .line 424
    .line 425
    invoke-virtual {v8, v13}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 426
    .line 427
    .line 428
    move-result v13

    .line 429
    if-eqz v13, :cond_11

    .line 430
    .line 431
    iget-object v12, v12, Lddl;->b:Ljava/lang/String;

    .line 432
    .line 433
    invoke-virtual {v3, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 434
    .line 435
    .line 436
    move-result v12

    .line 437
    if-nez v12, :cond_14

    .line 438
    .line 439
    :cond_11
    goto :goto_7

    .line 440
    :cond_12
    add-int/lit8 v10, v10, 0x1

    .line 441
    .line 442
    goto :goto_6

    .line 443
    :cond_13
    move/from16 v10, p0

    .line 444
    .line 445
    :cond_14
    :goto_8
    move v8, v1

    .line 446
    :goto_9
    if-lez v10, :cond_15

    .line 447
    .line 448
    invoke-virtual {v5}, Lddl;->a()I

    .line 449
    .line 450
    .line 451
    move-result v3

    .line 452
    if-gt v10, v3, :cond_15

    .line 453
    .line 454
    invoke-virtual {v5, v10}, Lddl;->e(I)Lddl;

    .line 455
    .line 456
    .line 457
    move-result-object v3

    .line 458
    move-object v5, v3

    .line 459
    goto :goto_a

    .line 460
    :cond_15
    move-object v5, v6

    .line 461
    :goto_a
    if-nez v5, :cond_16

    .line 462
    .line 463
    if-eqz v8, :cond_20

    .line 464
    .line 465
    invoke-static {v7}, Lfhf;->aC(Lddl;)V

    .line 466
    .line 467
    .line 468
    return-object v6

    .line 469
    :cond_16
    iget-boolean v3, v5, Lddl;->e:Z

    .line 470
    .line 471
    if-eqz v3, :cond_1a

    .line 472
    .line 473
    move/from16 v3, v17

    .line 474
    .line 475
    iput-boolean v3, v5, Lddl;->e:Z

    .line 476
    .line 477
    move/from16 v8, v16

    .line 478
    .line 479
    if-ne v9, v8, :cond_18

    .line 480
    .line 481
    invoke-virtual {v0, v8}, Lddp;->b(I)Lddq;

    .line 482
    .line 483
    .line 484
    move-result-object v9

    .line 485
    iget-boolean v9, v9, Lddq;->c:Z

    .line 486
    .line 487
    if-eqz v9, :cond_17

    .line 488
    .line 489
    invoke-virtual {v0, v8}, Lddp;->b(I)Lddq;

    .line 490
    .line 491
    .line 492
    move-result-object v9

    .line 493
    iget v9, v9, Lddq;->d:I

    .line 494
    .line 495
    if-eqz v9, :cond_17

    .line 496
    .line 497
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 498
    .line 499
    .line 500
    move-result-object v9

    .line 501
    invoke-virtual {v0, v8}, Lddp;->b(I)Lddq;

    .line 502
    .line 503
    .line 504
    move-result-object v10

    .line 505
    iget v10, v10, Lddq;->d:I

    .line 506
    .line 507
    invoke-virtual {v9, v10, v8}, Ldds;->e(IZ)V

    .line 508
    .line 509
    .line 510
    const/4 v9, 0x1

    .line 511
    goto :goto_b

    .line 512
    :cond_17
    const/4 v9, 0x1

    .line 513
    :cond_18
    invoke-virtual {v0}, Lddp;->a()I

    .line 514
    .line 515
    .line 516
    move-result v8

    .line 517
    add-int/lit8 v8, v8, -0x1

    .line 518
    .line 519
    if-ge v9, v8, :cond_19

    .line 520
    .line 521
    invoke-virtual {v0, v9}, Lddp;->b(I)Lddq;

    .line 522
    .line 523
    .line 524
    move-result-object v8

    .line 525
    iget v8, v8, Lddq;->b:I

    .line 526
    .line 527
    const/4 v10, 0x1

    .line 528
    if-ne v8, v10, :cond_19

    .line 529
    .line 530
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 531
    .line 532
    .line 533
    move-result-object v8

    .line 534
    invoke-virtual {v8}, Lddu;->c()Z

    .line 535
    .line 536
    .line 537
    move-result v8

    .line 538
    if-nez v8, :cond_19

    .line 539
    .line 540
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 541
    .line 542
    .line 543
    move-result-object v8

    .line 544
    const/16 v11, 0x100

    .line 545
    .line 546
    invoke-virtual {v8, v11, v10}, Ldds;->e(IZ)V

    .line 547
    .line 548
    .line 549
    :cond_19
    :goto_b
    if-nez v7, :cond_1b

    .line 550
    .line 551
    move-object v7, v5

    .line 552
    goto :goto_c

    .line 553
    :cond_1a
    move/from16 v3, v17

    .line 554
    .line 555
    :cond_1b
    :goto_c
    const/16 v16, 0x1

    .line 556
    .line 557
    add-int/lit8 v9, v9, 0x1

    .line 558
    .line 559
    move/from16 v8, v16

    .line 560
    .line 561
    goto/16 :goto_1

    .line 562
    .line 563
    :cond_1c
    new-instance v0, Ldda;

    .line 564
    .line 565
    const-string v1, "Unknown array indexing step in FollowXPathStep"

    .line 566
    .line 567
    const/16 v2, 0x9

    .line 568
    .line 569
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 570
    .line 571
    .line 572
    throw v0

    .line 573
    :cond_1d
    new-instance v0, Ldda;

    .line 574
    .line 575
    const-string v1, "Indexing applied to non-array"

    .line 576
    .line 577
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 578
    .line 579
    .line 580
    throw v0
    :try_end_5
    .catch Ldda; {:try_start_5 .. :try_end_5} :catch_1

    .line 581
    :cond_1e
    if-eqz v7, :cond_1f

    .line 582
    .line 583
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 584
    .line 585
    .line 586
    move-result-object v0

    .line 587
    move-object/from16 v1, p3

    .line 588
    .line 589
    invoke-virtual {v0, v1}, Lddu;->b(Lddu;)V

    .line 590
    .line 591
    .line 592
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 593
    .line 594
    .line 595
    move-result-object v0

    .line 596
    iput-object v0, v5, Lddl;->d:Lddu;

    .line 597
    .line 598
    :cond_1f
    move-object v6, v5

    .line 599
    :cond_20
    return-object v6

    .line 600
    :catch_1
    move-exception v0

    .line 601
    if-eqz v7, :cond_21

    .line 602
    .line 603
    invoke-static {v7}, Lfhf;->aC(Lddl;)V

    .line 604
    .line 605
    .line 606
    :cond_21
    throw v0

    .line 607
    :cond_22
    new-instance v0, Ldda;

    .line 608
    .line 609
    const-string v1, "Empty XMPPath"

    .line 610
    .line 611
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 612
    .line 613
    .line 614
    throw v0
.end method

.method public static az(Lddl;Ljava/lang/String;Ljava/lang/String;Z)Lddl;
    .locals 3

    .line 1
    invoke-virtual {p0, p1}, Lddl;->c(Ljava/lang/String;)Lddl;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    if-eqz p3, :cond_2

    .line 8
    .line 9
    new-instance v0, Lddl;

    .line 10
    .line 11
    new-instance p3, Lddu;

    .line 12
    .line 13
    invoke-direct {p3}, Lddu;-><init>()V

    .line 14
    .line 15
    .line 16
    const/high16 v1, -0x80000000

    .line 17
    .line 18
    const/4 v2, 0x1

    .line 19
    invoke-virtual {p3, v1, v2}, Ldds;->e(IZ)V

    .line 20
    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    invoke-direct {v0, p1, v1, p3}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 24
    .line 25
    .line 26
    iput-boolean v2, v0, Lddl;->e:Z

    .line 27
    .line 28
    sget-object p3, Lddc;->a:Lcsv;

    .line 29
    .line 30
    invoke-virtual {p3, p1}, Lcsv;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v1

    .line 34
    if-nez v1, :cond_1

    .line 35
    .line 36
    if-eqz p2, :cond_0

    .line 37
    .line 38
    invoke-virtual {p3, p1, p2}, Lcsv;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    goto :goto_0

    .line 43
    :cond_0
    new-instance p0, Ldda;

    .line 44
    .line 45
    const-string p1, "Unregistered schema namespace URI"

    .line 46
    .line 47
    const/16 p2, 0x65

    .line 48
    .line 49
    invoke-direct {p0, p1, p2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_1
    :goto_0
    iput-object v1, v0, Lddl;->b:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {p0, v0}, Lddl;->k(Lddl;)V

    .line 56
    .line 57
    .line 58
    :cond_2
    return-object v0
.end method

.method public static b(Lsic;)Lwyx;
    .locals 2

    .line 1
    iget-object p0, p0, Lsic;->j:Laaxu;

    .line 2
    .line 3
    invoke-static {p0}, Lwcs;->ac(Ljava/util/List;)Ljava/util/List;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    new-instance v0, Leqt;

    .line 12
    .line 13
    const/16 v1, 0x12

    .line 14
    .line 15
    invoke-direct {v0, v1}, Leqt;-><init>(I)V

    .line 16
    .line 17
    .line 18
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    new-instance v0, Lequ;

    .line 23
    .line 24
    const/4 v1, 0x6

    .line 25
    invoke-direct {v0, v1}, Lequ;-><init>(I)V

    .line 26
    .line 27
    .line 28
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    invoke-interface {p0}, Lj$/util/stream/Stream;->distinct()Lj$/util/stream/Stream;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    sget-object v0, Lwwd;->a:Lj$/util/stream/Collector;

    .line 37
    .line 38
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Lwyx;

    .line 43
    .line 44
    return-object p0
.end method

.method public static bA(Lojw;Lrco;ZLovu;)Lwze;
    .locals 2

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    const-string v1, "activation_source"

    .line 8
    .line 9
    invoke-virtual {v0, v1, p0}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 10
    .line 11
    .line 12
    const-string p0, "from_more_fixes"

    .line 13
    .line 14
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 15
    .line 16
    .line 17
    move-result-object p2

    .line 18
    invoke-virtual {v0, p0, p2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    const-string p0, "trigger_info"

    .line 24
    .line 25
    invoke-virtual {v0, p0, p1}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    :cond_0
    if-eqz p3, :cond_1

    .line 29
    .line 30
    const-string p0, "writing_tool_style"

    .line 31
    .line 32
    invoke-virtual {v0, p0, p3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    :cond_1
    const/4 p0, 0x0

    .line 36
    invoke-virtual {v0, p0}, Lwza;->f(Z)Lwze;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    return-object p0
.end method

.method public static bB(Landroid/content/Context;Z)Ljava/lang/String;
    .locals 7

    .line 1
    invoke-static {}, Lrji;->a()Lrjh;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lrjh;->d:Lrjh;

    .line 6
    .line 7
    const-string v2, ""

    .line 8
    .line 9
    const/4 v3, 0x5

    .line 10
    const/4 v4, 0x4

    .line 11
    const/4 v5, 0x2

    .line 12
    if-ne v0, v1, :cond_2

    .line 13
    .line 14
    invoke-static {}, Losq;->c()Losq;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-virtual {p1}, Losq;->a()Losd;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-virtual {p1}, Losd;->ordinal()I

    .line 23
    .line 24
    .line 25
    move-result p1

    .line 26
    const v0, 0x7f140075

    .line 27
    .line 28
    .line 29
    if-eqz p1, :cond_1

    .line 30
    .line 31
    if-eq p1, v5, :cond_1

    .line 32
    .line 33
    if-eq p1, v4, :cond_1

    .line 34
    .line 35
    if-ne p1, v3, :cond_5

    .line 36
    .line 37
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 38
    .line 39
    .line 40
    move-result-object p1

    .line 41
    const-class v1, Liuu;

    .line 42
    .line 43
    invoke-virtual {p1, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    check-cast p1, Liuu;

    .line 48
    .line 49
    if-eqz p1, :cond_0

    .line 50
    .line 51
    iget-wide v1, p1, Liuu;->b:J

    .line 52
    .line 53
    const-wide/16 v3, -0x1

    .line 54
    .line 55
    cmp-long v5, v1, v3

    .line 56
    .line 57
    if-eqz v5, :cond_0

    .line 58
    .line 59
    iget-wide v5, p1, Liuu;->c:J

    .line 60
    .line 61
    cmp-long p1, v5, v3

    .line 62
    .line 63
    if-eqz p1, :cond_0

    .line 64
    .line 65
    invoke-virtual {p0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 66
    .line 67
    .line 68
    move-result-object p1

    .line 69
    invoke-virtual {p1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    iget-object p1, p1, Landroid/content/res/Configuration;->locale:Ljava/util/Locale;

    .line 74
    .line 75
    invoke-static {p1}, Ljava/text/NumberFormat;->getPercentInstance(Ljava/util/Locale;)Ljava/text/NumberFormat;

    .line 76
    .line 77
    .line 78
    move-result-object p1

    .line 79
    const-wide/16 v3, 0x64

    .line 80
    .line 81
    mul-long/2addr v5, v3

    .line 82
    div-long/2addr v5, v1

    .line 83
    const-wide/16 v0, 0x5f

    .line 84
    .line 85
    invoke-static {v0, v1, v5, v6}, Ljava/lang/Math;->min(JJ)J

    .line 86
    .line 87
    .line 88
    move-result-wide v0

    .line 89
    long-to-double v0, v0

    .line 90
    const-wide/high16 v2, 0x4059000000000000L    # 100.0

    .line 91
    .line 92
    div-double/2addr v0, v2

    .line 93
    invoke-virtual {p1, v0, v1}, Ljava/text/NumberFormat;->format(D)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object p1

    .line 97
    const/4 v0, 0x1

    .line 98
    new-array v0, v0, [Ljava/lang/Object;

    .line 99
    .line 100
    const/4 v1, 0x0

    .line 101
    aput-object p1, v0, v1

    .line 102
    .line 103
    const p1, 0x7f140073

    .line 104
    .line 105
    .line 106
    invoke-virtual {p0, p1, v0}, Landroid/content/Context;->getString(I[Ljava/lang/Object;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    goto :goto_0

    .line 111
    :cond_0
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object v2

    .line 115
    goto :goto_0

    .line 116
    :cond_1
    invoke-virtual {p0, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    goto :goto_0

    .line 121
    :cond_2
    invoke-static {}, Losq;->c()Losq;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    invoke-virtual {v0}, Losq;->a()Losd;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    invoke-virtual {v0}, Losd;->ordinal()I

    .line 130
    .line 131
    .line 132
    move-result v0

    .line 133
    if-eqz v0, :cond_3

    .line 134
    .line 135
    if-eq v0, v5, :cond_3

    .line 136
    .line 137
    if-eq v0, v4, :cond_3

    .line 138
    .line 139
    if-ne v0, v3, :cond_5

    .line 140
    .line 141
    :cond_3
    if-eqz p1, :cond_4

    .line 142
    .line 143
    const p1, 0x7f1416f4

    .line 144
    .line 145
    .line 146
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v2

    .line 150
    goto :goto_0

    .line 151
    :cond_4
    const p1, 0x7f140074

    .line 152
    .line 153
    .line 154
    invoke-virtual {p0, p1}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    :cond_5
    :goto_0
    return-object v2
.end method

.method public static bC(Landroid/view/View;IZ)V
    .locals 3

    .line 1
    if-eqz p2, :cond_2

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    instance-of v0, p2, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 8
    .line 9
    if-eqz v0, :cond_2

    .line 10
    .line 11
    check-cast p2, Landroid/view/ViewGroup$MarginLayoutParams;

    .line 12
    .line 13
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Landroid/content/res/Configuration;->getLayoutDirection()I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    const/4 v2, 0x1

    .line 30
    if-eq v1, v2, :cond_0

    .line 31
    .line 32
    const/4 v2, 0x0

    .line 33
    :cond_0
    if-eqz v2, :cond_1

    .line 34
    .line 35
    invoke-static {v0}, Lpnw;->f(Landroid/content/Context;)I

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    invoke-static {v0}, Lpnw;->d(Landroid/content/Context;)I

    .line 40
    .line 41
    .line 42
    move-result v0

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    invoke-static {v0}, Lpnw;->d(Landroid/content/Context;)I

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    invoke-static {v0}, Lpnw;->f(Landroid/content/Context;)I

    .line 49
    .line 50
    .line 51
    move-result v0

    .line 52
    :goto_0
    add-int/2addr v1, p1

    .line 53
    invoke-virtual {p2, v1}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginStart(I)V

    .line 54
    .line 55
    .line 56
    add-int/2addr p1, v0

    .line 57
    invoke-virtual {p2, p1}, Landroid/view/ViewGroup$MarginLayoutParams;->setMarginEnd(I)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p0, p2}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 61
    .line 62
    .line 63
    :cond_2
    return-void
.end method

.method public static bD(Landroid/view/View;)V
    .locals 2

    .line 1
    invoke-static {}, Lpxk;->a()Lpxm;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, p0, v1}, Lpxm;->d(Landroid/view/View;I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public static bE(Ljava/lang/Object;Ljava/util/function/Consumer;)V
    .locals 4

    .line 1
    new-instance v0, Lqey;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const v2, 0x7fffffff

    .line 5
    .line 6
    .line 7
    const/16 v3, -0x27ef

    .line 8
    .line 9
    invoke-direct {v0, v3, v1, p0, v2}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 10
    .line 11
    .line 12
    invoke-static {v0}, Lojj;->d(Lqey;)Lojj;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p1, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method public static bF(Lojw;Lrco;ZLovu;Ljava/util/function/Consumer;)V
    .locals 0

    .line 1
    invoke-static {p0, p1, p2, p3}, Lfhf;->bA(Lojw;Lrco;ZLovu;)Lwze;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0, p4}, Lfhf;->bE(Ljava/lang/Object;Ljava/util/function/Consumer;)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public static bG(Lojw;Lrco;ZLovu;Ljava/util/function/Consumer;)V
    .locals 1

    .line 1
    invoke-static {p0, p1, p2, p3}, Lfhf;->bA(Lojw;Lrco;ZLovu;)Lwze;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance p1, Lqey;

    .line 6
    .line 7
    const/4 p2, 0x0

    .line 8
    const p3, 0x7fffffff

    .line 9
    .line 10
    .line 11
    const/16 v0, -0x27c8

    .line 12
    .line 13
    invoke-direct {p1, v0, p2, p0, p3}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-static {p1}, Lojj;->d(Lqey;)Lojj;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-static {p4, p0}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Consumer;Ljava/lang/Object;)V

    .line 21
    .line 22
    .line 23
    return-void
.end method

.method public static bH()Z
    .locals 1

    .line 1
    invoke-static {}, Losq;->c()Losq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Losq;->a()Losd;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-virtual {v0}, Losd;->b()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    return v0
.end method

.method public static bI(Z)Z
    .locals 1

    .line 1
    invoke-static {}, Losq;->c()Losq;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Losq;->k()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    if-nez p0, :cond_0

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

.method public static bJ(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_0

    .line 3
    .line 4
    invoke-static {p0}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    invoke-static {p0}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-nez v1, :cond_0

    .line 15
    .line 16
    invoke-static {p0}, Lodi;->N(Landroid/view/inputmethod/EditorInfo;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-nez v1, :cond_0

    .line 21
    .line 22
    invoke-static {p0}, Lodi;->S(Landroid/view/inputmethod/EditorInfo;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-nez p0, :cond_0

    .line 27
    .line 28
    const/4 v0, 0x1

    .line 29
    :cond_0
    return v0
.end method

.method public static bK(Landroid/view/View;Z)V
    .locals 3

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    const v0, 0x7f040357

    .line 8
    .line 9
    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-static {p1, v0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-virtual {v1}, Landroid/content/res/Configuration;->getLayoutDirection()I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    const/4 v2, 0x1

    .line 28
    if-ne v1, v2, :cond_0

    .line 29
    .line 30
    invoke-static {p1}, Lpnw;->d(Landroid/content/Context;)I

    .line 31
    .line 32
    .line 33
    move-result p1

    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-static {p1}, Lpnw;->f(Landroid/content/Context;)I

    .line 36
    .line 37
    .line 38
    move-result p1

    .line 39
    :goto_0
    invoke-virtual {p0}, Landroid/view/View;->getPaddingStart()I

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    .line 44
    .line 45
    .line 46
    move-result v2

    .line 47
    add-int/2addr v0, p1

    .line 48
    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    .line 49
    .line 50
    .line 51
    move-result p1

    .line 52
    invoke-virtual {p0, v1, v2, v0, p1}, Landroid/view/View;->setPaddingRelative(IIII)V

    .line 53
    .line 54
    .line 55
    :cond_1
    return-void
.end method

.method public static bL(Landroid/view/View;Z)V
    .locals 3

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const v1, 0x7f040357

    .line 8
    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    invoke-static {v0, v1, v2}, Lslw;->g(Landroid/content/Context;II)I

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-static {p0, v0, p1}, Lfhf;->bC(Landroid/view/View;IZ)V

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public static bM(Landroid/view/View;Z)V
    .locals 3

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    if-eqz p1, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    const v0, 0x7f040357

    .line 10
    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    invoke-static {p1, v0, v1}, Lslw;->g(Landroid/content/Context;II)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-virtual {p1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    invoke-virtual {v1}, Landroid/content/res/Resources;->getConfiguration()Landroid/content/res/Configuration;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Landroid/content/res/Configuration;->getLayoutDirection()I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    const/4 v2, 0x1

    .line 30
    if-ne v1, v2, :cond_0

    .line 31
    .line 32
    invoke-static {p1}, Lpnw;->f(Landroid/content/Context;)I

    .line 33
    .line 34
    .line 35
    move-result p1

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-static {p1}, Lpnw;->d(Landroid/content/Context;)I

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    :goto_0
    add-int/2addr v0, p1

    .line 42
    invoke-virtual {p0}, Landroid/view/View;->getPaddingTop()I

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    invoke-virtual {p0}, Landroid/view/View;->getPaddingEnd()I

    .line 47
    .line 48
    .line 49
    move-result v1

    .line 50
    invoke-virtual {p0}, Landroid/view/View;->getPaddingBottom()I

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    invoke-virtual {p0, v0, p1, v1, v2}, Landroid/view/View;->setPaddingRelative(IIII)V

    .line 55
    .line 56
    .line 57
    :cond_1
    return-void
.end method

.method public static synthetic bN(I)Ljava/lang/String;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_3

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p0, v0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const-string p0, "null"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const-string p0, "SMART_REPLY"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_1
    const-string p0, "ZERO_STATE"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_2
    const-string p0, "WRITING_TOOLS_FOR_NGA"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_3
    const-string p0, "WRITING_TOOLS_FOR_TEXT"

    .line 26
    .line 27
    :goto_0
    return-object p0
.end method

.method public static synthetic bO(Ljava/lang/Object;[Lpfz;[ZILjava/lang/String;)Z
    .locals 2

    .line 1
    aget-boolean v0, p2, p3

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    :try_start_0
    const-class v0, Lpfz;

    .line 7
    .line 8
    invoke-static {v0, p4}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 9
    .line 10
    .line 11
    move-result-object p4

    .line 12
    check-cast p4, Lpfz;

    .line 13
    .line 14
    aput-object p4, p1, p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    :catchall_0
    aput-boolean v1, p2, p3

    .line 17
    .line 18
    :cond_0
    const/4 p2, 0x0

    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    aget-object p1, p1, p3

    .line 22
    .line 23
    if-eq p0, p1, :cond_2

    .line 24
    .line 25
    :cond_1
    move v1, p2

    .line 26
    :cond_2
    return v1
.end method

.method public static synthetic bP(Lhsm;[Lhsm;[ZILjava/lang/String;)Z
    .locals 2

    .line 1
    aget-boolean v0, p2, p3

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    if-nez v0, :cond_0

    .line 5
    .line 6
    :try_start_0
    const-class v0, Lhsm;

    .line 7
    .line 8
    invoke-static {v0, p4}, Ljava/lang/Enum;->valueOf(Ljava/lang/Class;Ljava/lang/String;)Ljava/lang/Enum;

    .line 9
    .line 10
    .line 11
    move-result-object p4

    .line 12
    check-cast p4, Lhsm;

    .line 13
    .line 14
    aput-object p4, p1, p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 15
    .line 16
    :catchall_0
    aput-boolean v1, p2, p3

    .line 17
    .line 18
    :cond_0
    const/4 p2, 0x0

    .line 19
    if-eqz p1, :cond_1

    .line 20
    .line 21
    aget-object p1, p1, p3

    .line 22
    .line 23
    if-eq p0, p1, :cond_2

    .line 24
    .line 25
    :cond_1
    move v1, p2

    .line 26
    :cond_2
    return v1
.end method

.method public static bQ(Ljava/lang/String;Lj$/time/Instant;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/CharSequence;ILovu;Lovr;Lhpp;Z)Lhpq;
    .locals 11

    .line 1
    new-instance v0, Lhpq;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    move-object v1, p0

    .line 8
    check-cast v1, Ljava/lang/String;

    .line 9
    .line 10
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    move-object v2, p0

    .line 15
    check-cast v2, Lj$/time/Instant;

    .line 16
    .line 17
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    move-object v3, p0

    .line 22
    check-cast v3, Ljava/lang/String;

    .line 23
    .line 24
    invoke-static/range {p6 .. p6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    move-object v7, p0

    .line 29
    check-cast v7, Lovu;

    .line 30
    .line 31
    move-object v4, p3

    .line 32
    move-object v5, p4

    .line 33
    move/from16 v6, p5

    .line 34
    .line 35
    move-object/from16 v8, p7

    .line 36
    .line 37
    move-object/from16 v9, p8

    .line 38
    .line 39
    move/from16 v10, p9

    .line 40
    .line 41
    invoke-direct/range {v0 .. v10}, Lhpq;-><init>(Ljava/lang/String;Lj$/time/Instant;Ljava/lang/String;Lj$/util/Optional;Ljava/lang/CharSequence;ILovu;Lovr;Lhpp;Z)V

    .line 42
    .line 43
    .line 44
    return-object v0
.end method

.method private static bR(IILjava/nio/ByteBuffer;)Z
    .locals 0

    .line 1
    invoke-virtual {p2}, Ljava/nio/ByteBuffer;->remaining()I

    .line 2
    .line 3
    .line 4
    move-result p2

    .line 5
    sub-int/2addr p2, p0

    .line 6
    if-lt p2, p1, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method

.method private static bS(Ljava/util/List;Ldvv;)I
    .locals 4

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    const/4 v2, -0x1

    .line 7
    if-ge v1, v0, :cond_1

    .line 8
    .line 9
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v3

    .line 13
    check-cast v3, Ldvp;

    .line 14
    .line 15
    invoke-interface {p1, v3}, Ldvv;->a(Ldvp;)I

    .line 16
    .line 17
    .line 18
    move-result v3

    .line 19
    if-eq v3, v2, :cond_0

    .line 20
    .line 21
    move v2, v3

    .line 22
    goto :goto_1

    .line 23
    :cond_0
    add-int/lit8 v1, v1, 0x1

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    :goto_1
    return v2
.end method

.method private static bT(Ljava/util/List;Ldvw;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;
    .locals 4

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    :goto_0
    if-ge v1, v0, :cond_0

    .line 7
    .line 8
    invoke-interface {p0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v2

    .line 12
    check-cast v2, Ldvp;

    .line 13
    .line 14
    invoke-interface {p1, v2}, Ldvw;->a(Ldvp;)Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    sget-object v3, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->UNKNOWN:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 19
    .line 20
    if-ne v2, v3, :cond_1

    .line 21
    .line 22
    add-int/lit8 v1, v1, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    sget-object v2, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->UNKNOWN:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 26
    .line 27
    :cond_1
    return-object v2
.end method

.method private static bU(I)I
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-ne p0, v0, :cond_0

    .line 6
    .line 7
    const/16 p0, 0x40

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 11
    .line 12
    const-string v1, "Unknown content digest algorthm: "

    .line 13
    .line 14
    invoke-static {p0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :cond_1
    const/16 p0, 0x20

    .line 23
    .line 24
    :goto_0
    return p0
.end method

.method private static bV(I)I
    .locals 2

    .line 1
    const/16 v0, 0x201

    .line 2
    .line 3
    if-eq p0, v0, :cond_1

    .line 4
    .line 5
    const/16 v0, 0x202

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    const/16 v0, 0x301

    .line 10
    .line 11
    if-eq p0, v0, :cond_1

    .line 12
    .line 13
    packed-switch p0, :pswitch_data_0

    .line 14
    .line 15
    .line 16
    int-to-long v0, p0

    .line 17
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 18
    .line 19
    invoke-static {v0, v1}, Ljava/lang/Long;->toHexString(J)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    const-string v1, "Unknown signature algorithm: 0x"

    .line 28
    .line 29
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    throw p0

    .line 37
    :cond_0
    :pswitch_0
    const/4 p0, 0x2

    .line 38
    goto :goto_0

    .line 39
    :cond_1
    :pswitch_1
    const/4 p0, 0x1

    .line 40
    :goto_0
    return p0

    .line 41
    :pswitch_data_0
    .packed-switch 0x101
        :pswitch_1
        :pswitch_0
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method private static bW(I)Ljava/lang/String;
    .locals 2

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_1

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-ne p0, v0, :cond_0

    .line 6
    .line 7
    const-string p0, "SHA-512"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 11
    .line 12
    const-string v1, "Unknown content digest algorthm: "

    .line 13
    .line 14
    invoke-static {p0, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    invoke-direct {v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 19
    .line 20
    .line 21
    throw v0

    .line 22
    :cond_1
    const-string p0, "SHA-256"

    .line 23
    .line 24
    :goto_0
    return-object p0
.end method

.method private static bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;
    .locals 4

    .line 1
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x4

    .line 6
    if-lt v0, v1, :cond_2

    .line 7
    .line 8
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 9
    .line 10
    .line 11
    move-result v0

    .line 12
    if-ltz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-gt v0, v1, :cond_0

    .line 19
    .line 20
    invoke-static {p0, v0}, Lrfl;->V(Ljava/nio/ByteBuffer;I)Ljava/nio/ByteBuffer;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0

    .line 25
    :cond_0
    new-instance v1, Ljava/io/IOException;

    .line 26
    .line 27
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    new-instance v2, Ljava/lang/StringBuilder;

    .line 32
    .line 33
    const-string v3, "Length-prefixed field longer than remaining buffer. Field length: "

    .line 34
    .line 35
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 39
    .line 40
    .line 41
    const-string v0, ", remaining: "

    .line 42
    .line 43
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-direct {v1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    throw v1

    .line 57
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 58
    .line 59
    const-string v0, "Negative length"

    .line 60
    .line 61
    invoke-direct {p0, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    throw p0

    .line 65
    :cond_2
    new-instance v0, Ljava/io/IOException;

    .line 66
    .line 67
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 68
    .line 69
    .line 70
    move-result p0

    .line 71
    new-instance v1, Ljava/lang/StringBuilder;

    .line 72
    .line 73
    const-string v2, "Remaining buffer too short to contain length of length-prefixed field. Remaining: "

    .line 74
    .line 75
    invoke-direct {v1, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {v1, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 79
    .line 80
    .line 81
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    invoke-direct {v0, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    throw v0
.end method

.method private static bY(Ljava/util/Map;Ljava/nio/channels/FileChannel;JJJLjava/nio/ByteBuffer;)V
    .locals 6

    .line 1
    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_4

    .line 6
    .line 7
    new-instance v0, Ldlj;

    .line 8
    .line 9
    const-wide/16 v2, 0x0

    .line 10
    .line 11
    move-object v1, p1

    .line 12
    move-wide v4, p2

    .line 13
    invoke-direct/range {v0 .. v5}, Ldlj;-><init>(Ljava/nio/channels/FileChannel;JJ)V

    .line 14
    .line 15
    .line 16
    move-object p2, v1

    .line 17
    sub-long/2addr p6, p4

    .line 18
    new-instance p1, Ldlj;

    .line 19
    .line 20
    move-wide p3, p4

    .line 21
    move-wide p5, p6

    .line 22
    invoke-direct/range {p1 .. p6}, Ldlj;-><init>(Ljava/nio/channels/FileChannel;JJ)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {p8}, Ljava/nio/ByteBuffer;->duplicate()Ljava/nio/ByteBuffer;

    .line 26
    .line 27
    .line 28
    move-result-object p2

    .line 29
    sget-object p3, Ljava/nio/ByteOrder;->LITTLE_ENDIAN:Ljava/nio/ByteOrder;

    .line 30
    .line 31
    invoke-virtual {p2, p3}, Ljava/nio/ByteBuffer;->order(Ljava/nio/ByteOrder;)Ljava/nio/ByteBuffer;

    .line 32
    .line 33
    .line 34
    invoke-static {p2}, Lrfl;->U(Ljava/nio/ByteBuffer;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p2}, Ljava/nio/ByteBuffer;->position()I

    .line 38
    .line 39
    .line 40
    move-result p3

    .line 41
    add-int/lit8 p3, p3, 0x10

    .line 42
    .line 43
    const-wide/16 p4, 0x0

    .line 44
    .line 45
    cmp-long p4, v4, p4

    .line 46
    .line 47
    if-ltz p4, :cond_3

    .line 48
    .line 49
    const-wide p4, 0xffffffffL

    .line 50
    .line 51
    .line 52
    .line 53
    .line 54
    cmp-long p4, v4, p4

    .line 55
    .line 56
    if-gtz p4, :cond_3

    .line 57
    .line 58
    invoke-virtual {p2}, Ljava/nio/ByteBuffer;->position()I

    .line 59
    .line 60
    .line 61
    move-result p4

    .line 62
    add-int/2addr p4, p3

    .line 63
    long-to-int p3, v4

    .line 64
    invoke-virtual {p2, p4, p3}, Ljava/nio/ByteBuffer;->putInt(II)Ljava/nio/ByteBuffer;

    .line 65
    .line 66
    .line 67
    new-instance p3, Ldlh;

    .line 68
    .line 69
    invoke-direct {p3, p2}, Ldlh;-><init>(Ljava/nio/ByteBuffer;)V

    .line 70
    .line 71
    .line 72
    invoke-interface {p0}, Ljava/util/Map;->size()I

    .line 73
    .line 74
    .line 75
    move-result p2

    .line 76
    new-array p4, p2, [I

    .line 77
    .line 78
    invoke-interface {p0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 79
    .line 80
    .line 81
    move-result-object p5

    .line 82
    invoke-interface {p5}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 83
    .line 84
    .line 85
    move-result-object p5

    .line 86
    const/4 p6, 0x0

    .line 87
    move p7, p6

    .line 88
    :goto_0
    invoke-interface {p5}, Ljava/util/Iterator;->hasNext()Z

    .line 89
    .line 90
    .line 91
    move-result p8

    .line 92
    const/4 v1, 0x1

    .line 93
    if-eqz p8, :cond_0

    .line 94
    .line 95
    invoke-interface {p5}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    move-result-object p8

    .line 99
    check-cast p8, Ljava/lang/Integer;

    .line 100
    .line 101
    invoke-virtual {p8}, Ljava/lang/Integer;->intValue()I

    .line 102
    .line 103
    .line 104
    move-result p8

    .line 105
    aput p8, p4, p7

    .line 106
    .line 107
    add-int/2addr p7, v1

    .line 108
    goto :goto_0

    .line 109
    :cond_0
    const/4 p5, 0x3

    .line 110
    :try_start_0
    new-array p5, p5, [Ldli;

    .line 111
    .line 112
    aput-object v0, p5, p6

    .line 113
    .line 114
    aput-object p1, p5, v1

    .line 115
    .line 116
    const/4 p1, 0x2

    .line 117
    aput-object p3, p5, p1

    .line 118
    .line 119
    invoke-static {p4, p5}, Lfhf;->cb([I[Ldli;)[[B

    .line 120
    .line 121
    .line 122
    move-result-object p1
    :try_end_0
    .catch Ljava/security/DigestException; {:try_start_0 .. :try_end_0} :catch_0

    .line 123
    :goto_1
    if-ge p6, p2, :cond_2

    .line 124
    .line 125
    aget p3, p4, p6

    .line 126
    .line 127
    invoke-static {p3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 128
    .line 129
    .line 130
    move-result-object p5

    .line 131
    invoke-interface {p0, p5}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    move-result-object p5

    .line 135
    check-cast p5, [B

    .line 136
    .line 137
    aget-object p7, p1, p6

    .line 138
    .line 139
    invoke-static {p5, p7}, Ljava/security/MessageDigest;->isEqual([B[B)Z

    .line 140
    .line 141
    .line 142
    move-result p5

    .line 143
    if-eqz p5, :cond_1

    .line 144
    .line 145
    add-int/lit8 p6, p6, 0x1

    .line 146
    .line 147
    goto :goto_1

    .line 148
    :cond_1
    new-instance p0, Ljava/lang/SecurityException;

    .line 149
    .line 150
    invoke-static {p3}, Lfhf;->bW(I)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object p1

    .line 154
    const-string p2, " digest of contents did not verify"

    .line 155
    .line 156
    invoke-virtual {p1, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object p1

    .line 160
    invoke-direct {p0, p1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw p0

    .line 164
    :cond_2
    return-void

    .line 165
    :catch_0
    move-exception v0

    .line 166
    move-object p0, v0

    .line 167
    new-instance p1, Ljava/lang/SecurityException;

    .line 168
    .line 169
    const-string p2, "Failed to compute digest(s) of contents"

    .line 170
    .line 171
    invoke-direct {p1, p2, p0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 172
    .line 173
    .line 174
    throw p1

    .line 175
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 176
    .line 177
    const-string p1, "uint32 value of out range: "

    .line 178
    .line 179
    invoke-static {v4, v5, p1}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 184
    .line 185
    .line 186
    throw p0

    .line 187
    :cond_4
    new-instance p0, Ljava/lang/SecurityException;

    .line 188
    .line 189
    const-string p1, "No digests provided"

    .line 190
    .line 191
    invoke-direct {p0, p1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 192
    .line 193
    .line 194
    throw p0
.end method

.method private static bZ(Ljava/nio/ByteBuffer;)[B
    .locals 4

    .line 1
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->getInt()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ltz v0, :cond_1

    .line 6
    .line 7
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    if-gt v0, v1, :cond_0

    .line 12
    .line 13
    new-array v0, v0, [B

    .line 14
    .line 15
    invoke-virtual {p0, v0}, Ljava/nio/ByteBuffer;->get([B)Ljava/nio/ByteBuffer;

    .line 16
    .line 17
    .line 18
    return-object v0

    .line 19
    :cond_0
    new-instance v1, Ljava/io/IOException;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/nio/ByteBuffer;->remaining()I

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    new-instance v2, Ljava/lang/StringBuilder;

    .line 26
    .line 27
    const-string v3, "Underflow while reading length-prefixed value. Length: "

    .line 28
    .line 29
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 33
    .line 34
    .line 35
    const-string v0, ", available: "

    .line 36
    .line 37
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 38
    .line 39
    .line 40
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    invoke-direct {v1, p0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    throw v1

    .line 51
    :cond_1
    new-instance p0, Ljava/io/IOException;

    .line 52
    .line 53
    const-string v0, "Negative length"

    .line 54
    .line 55
    invoke-direct {p0, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    throw p0
.end method

.method public static ba(Lrbk;)V
    .locals 1

    .line 1
    const-string v0, "suggestions"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lrbk;->h:Lacxh;

    .line 7
    .line 8
    invoke-interface {p0}, Lacxh;->a()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public static bb(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;JLcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;)Lqey;
    .locals 0

    .line 1
    iget-object p3, p3, Lcom/google/android/libraries/inputmethod/metadata/KeyMappingDef;->b:Landroid/util/SparseArray;

    .line 2
    .line 3
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;->getId()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    invoke-virtual {p3, p0}, Landroid/util/SparseArray;->get(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lqhc;

    .line 12
    .line 13
    if-eqz p0, :cond_0

    .line 14
    .line 15
    invoke-virtual {p0, p1, p2}, Lqhc;->a(J)Lqhb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    if-eqz p0, :cond_0

    .line 20
    .line 21
    iget-object p0, p0, Lqhb;->a:Ljava/lang/Object;

    .line 22
    .line 23
    check-cast p0, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 24
    .line 25
    sget-object p1, Lqdz;->a:Lqdz;

    .line 26
    .line 27
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;->a(Lqdz;)Lcom/google/android/libraries/inputmethod/metadata/ActionDef;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    if-eqz p0, :cond_0

    .line 32
    .line 33
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/metadata/ActionDef;->b()Lqey;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    goto :goto_0

    .line 38
    :cond_0
    const/4 p0, 0x0

    .line 39
    :goto_0
    return-object p0
.end method

.method public static synthetic bc(Landroid/view/View;)V
    .locals 4

    .line 1
    instance-of v0, p0, Ldmy;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    check-cast p0, Ldmy;

    .line 6
    .line 7
    const/high16 v0, 0x42400000    # 48.0f

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-static {p0, v0, v1}, Lixh;->b(Landroid/view/View;FI)V

    .line 11
    .line 12
    .line 13
    sget v0, Lixj;->b:I

    .line 14
    .line 15
    const v0, 0x7f0b2920

    .line 16
    .line 17
    .line 18
    invoke-virtual {p0, v0}, Ldmy;->getTag(I)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    instance-of v2, v1, Lixj;

    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    if-eqz v2, :cond_0

    .line 26
    .line 27
    check-cast v1, Lixj;

    .line 28
    .line 29
    invoke-virtual {p0, v1}, Ldmy;->removeOnAttachStateChangeListener(Landroid/view/View$OnAttachStateChangeListener;)V

    .line 30
    .line 31
    .line 32
    iget-object v2, v1, Lixj;->a:Lqxf;

    .line 33
    .line 34
    invoke-interface {v2, v1}, Lqxf;->w(Lqxj;)V

    .line 35
    .line 36
    .line 37
    const/4 v2, 0x1

    .line 38
    invoke-virtual {v1, v2}, Lixj;->f(Z)V

    .line 39
    .line 40
    .line 41
    invoke-virtual {p0, v0, v3}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    const v0, 0x7f0b035a

    .line 45
    .line 46
    .line 47
    invoke-virtual {p0, v0, v3}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    :cond_0
    iput-object v3, p0, Ldmy;->h:Ldmv;

    .line 51
    .line 52
    const v0, 0x7f0b0294

    .line 53
    .line 54
    .line 55
    invoke-virtual {p0, v0, v3}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    const v0, 0x7f0b0359

    .line 59
    .line 60
    .line 61
    invoke-virtual {p0, v0, v3}, Ldmy;->setTag(ILjava/lang/Object;)V

    .line 62
    .line 63
    .line 64
    :cond_1
    return-void
.end method

.method public static bd(Landroid/content/Context;)Ljava/io/File;
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-nez p0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    new-instance v0, Ljava/io/File;

    .line 10
    .line 11
    const-string v1, "pcv2_cache"

    .line 12
    .line 13
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    move-object p0, v0

    .line 17
    :goto_0
    return-object p0
.end method

.method public static be(Ljava/lang/String;Lote;Ljava/lang/Object;Liwi;Ljava/util/concurrent/ScheduledExecutorService;Lj$/time/Duration;Ljava/lang/String;)Lybv;
    .locals 17

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    move-object/from16 v2, p3

    .line 6
    .line 7
    move-object/from16 v11, p4

    .line 8
    .line 9
    const/4 v13, 0x0

    .line 10
    if-nez p1, :cond_0

    .line 11
    .line 12
    invoke-interface {v2, v0, v13, v1}, Liwi;->a(Ljava/lang/String;Lote;Ljava/lang/Object;)Lybv;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    move-object/from16 v14, p5

    .line 17
    .line 18
    invoke-virtual {v0, v14, v11}, Lybv;->y(Lj$/time/Duration;Ljava/util/concurrent/ScheduledExecutorService;)Lybv;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    return-object v0

    .line 23
    :cond_0
    move-object/from16 v14, p5

    .line 24
    .line 25
    new-instance v5, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 26
    .line 27
    const/4 v3, 0x0

    .line 28
    invoke-direct {v5, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 29
    .line 30
    .line 31
    new-instance v4, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 32
    .line 33
    const/4 v15, 0x1

    .line 34
    invoke-direct {v4, v15}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 35
    .line 36
    .line 37
    new-instance v6, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 38
    .line 39
    invoke-direct {v6, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 40
    .line 41
    .line 42
    new-instance v12, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 43
    .line 44
    invoke-direct {v12, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 45
    .line 46
    .line 47
    new-instance v9, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 48
    .line 49
    invoke-direct {v9, v3}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 50
    .line 51
    .line 52
    new-instance v7, Ljava/lang/StringBuffer;

    .line 53
    .line 54
    invoke-direct {v7}, Ljava/lang/StringBuffer;-><init>()V

    .line 55
    .line 56
    .line 57
    new-instance v10, Ljava/util/concurrent/atomic/AtomicReference;

    .line 58
    .line 59
    invoke-direct {v10}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 60
    .line 61
    .line 62
    new-instance v8, Ljava/util/concurrent/atomic/AtomicReference;

    .line 63
    .line 64
    invoke-direct {v8}, Ljava/util/concurrent/atomic/AtomicReference;-><init>()V

    .line 65
    .line 66
    .line 67
    new-instance v3, Liwg;

    .line 68
    .line 69
    move-object/from16 v16, v6

    .line 70
    .line 71
    move-object/from16 v6, p1

    .line 72
    .line 73
    invoke-direct/range {v3 .. v12}, Liwg;-><init>(Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;Lote;Ljava/lang/StringBuffer;Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicReference;Ljava/util/concurrent/ScheduledExecutorService;Ljava/util/concurrent/atomic/AtomicBoolean;)V

    .line 74
    .line 75
    .line 76
    move-object v6, v4

    .line 77
    new-instance v4, Lotr;

    .line 78
    .line 79
    invoke-direct {v4, v11, v3, v15}, Lotr;-><init>(Ljava/lang/Object;Lote;I)V

    .line 80
    .line 81
    .line 82
    invoke-interface {v2, v0, v4, v1}, Liwi;->a(Ljava/lang/String;Lote;Ljava/lang/Object;)Lybv;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    invoke-virtual {v10, v0}, Ljava/util/concurrent/atomic/AtomicReference;->set(Ljava/lang/Object;)V

    .line 87
    .line 88
    .line 89
    new-instance v0, Lhrg;

    .line 90
    .line 91
    const/16 v4, 0x10

    .line 92
    .line 93
    move-object v1, v5

    .line 94
    const/4 v5, 0x0

    .line 95
    move-object v3, v10

    .line 96
    move-object/from16 v2, v16

    .line 97
    .line 98
    invoke-direct/range {v0 .. v5}, Lhrg;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;I[S)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {v14}, Lj$/time/Duration;->toMillis()J

    .line 102
    .line 103
    .line 104
    move-result-wide v1

    .line 105
    sget-object v3, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 106
    .line 107
    move-object v4, v11

    .line 108
    check-cast v4, Lnpy;

    .line 109
    .line 110
    invoke-virtual {v4, v0, v1, v2, v3}, Lnpy;->a(Ljava/lang/Runnable;JLjava/util/concurrent/TimeUnit;)Lycd;

    .line 111
    .line 112
    .line 113
    invoke-virtual {v10}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    check-cast v0, Lybv;

    .line 118
    .line 119
    new-instance v1, Lfnv;

    .line 120
    .line 121
    const/16 v2, 0x14

    .line 122
    .line 123
    invoke-direct {v1, v6, v8, v2, v13}, Lfnv;-><init>(Ljava/lang/Object;Ljava/lang/Object;I[B)V

    .line 124
    .line 125
    .line 126
    invoke-virtual {v0, v1, v11}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    new-instance v1, Liwh;

    .line 131
    .line 132
    move-object v3, v9

    .line 133
    const/4 v9, 0x0

    .line 134
    move-object v2, v6

    .line 135
    move-object v5, v7

    .line 136
    move-object v4, v12

    .line 137
    move-object v8, v14

    .line 138
    move-object/from16 v7, v16

    .line 139
    .line 140
    move-object/from16 v6, p6

    .line 141
    .line 142
    invoke-direct/range {v1 .. v9}, Liwh;-><init>(Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/util/concurrent/atomic/AtomicBoolean;Ljava/lang/StringBuffer;Ljava/lang/String;Ljava/util/concurrent/atomic/AtomicBoolean;Lj$/time/Duration;I)V

    .line 143
    .line 144
    .line 145
    const-class v2, Ljava/lang/Throwable;

    .line 146
    .line 147
    invoke-virtual {v0, v2, v1, v11}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 148
    .line 149
    .line 150
    move-result-object v0

    .line 151
    return-object v0
.end method

.method public static bf()Lycb;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    const-string v1, "LLM inference is not supported in the service."

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    return-object v0
.end method

.method public static bg()Lycb;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 2
    .line 3
    const-string v1, "LLM tunable inference is not supported in the service."

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    invoke-static {v0}, Lxku;->ah(Ljava/lang/Throwable;)Lycb;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    return-object v0
.end method

.method public static bh(Ljava/lang/Object;Litq;Lkza;)V
    .locals 1

    .line 1
    invoke-virtual {p1, p2}, Litq;->g(Lkza;)V

    .line 2
    .line 3
    .line 4
    check-cast p0, Ljava/lang/Boolean;

    .line 5
    .line 6
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    sget-object p2, Lkyp;->g:Lkyp;

    .line 11
    .line 12
    if-eqz p0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lacdg;->b:Lacdg;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object p0, Lacdg;->k:Lacdg;

    .line 18
    .line 19
    const-string v0, "keyboard action failed"

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    :goto_0
    invoke-virtual {p1, p2, p0}, Litq;->f(Lkyp;Lacdg;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p1, Litq;->k:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 29
    .line 30
    invoke-virtual {p0}, Ljava/util/concurrent/atomic/AtomicInteger;->decrementAndGet()I

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public static bi(Labhx;)Z
    .locals 2

    .line 1
    iget-object p0, p0, Labhx;->b:Laaxu;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance v0, Lipi;

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    invoke-direct {v0, v1}, Lipi;-><init>(I)V

    .line 11
    .line 12
    .line 13
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    return p0
.end method

.method public static synthetic bj(Ljava/lang/CharSequence;Ljava/lang/Iterable;)Ljava/lang/String;
    .locals 2

    .line 1
    new-instance v0, Ljava/lang/StringBuilder;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    check-cast v1, Ljava/lang/CharSequence;

    .line 21
    .line 22
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 23
    .line 24
    .line 25
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 32
    .line 33
    .line 34
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    check-cast v1, Ljava/lang/CharSequence;

    .line 39
    .line 40
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/CharSequence;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_0
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    return-object p0
.end method

.method public static bk(Lqey;)Z
    .locals 3

    .line 1
    iget-object v0, p0, Lqey;->e:Ljava/lang/Object;

    .line 2
    .line 3
    instance-of v1, v0, Ljava/lang/String;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    check-cast v0, Ljava/lang/String;

    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0, v2}, Ljava/lang/String;->charAt(I)C

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    iget-object p0, p0, Lqey;->d:Lqex;

    .line 21
    .line 22
    sget-object v1, Lqex;->b:Lqex;

    .line 23
    .line 24
    if-ne p0, v1, :cond_0

    .line 25
    .line 26
    invoke-static {v0}, Lfhf;->bl(C)Z

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    const/4 v2, 0x1

    .line 33
    :cond_0
    return v2
.end method

.method public static bl(C)Z
    .locals 2

    .line 1
    invoke-static {p0}, Lifa;->b(C)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-ne v0, v1, :cond_0

    .line 7
    .line 8
    add-int/lit16 p0, p0, -0x3131

    .line 9
    .line 10
    sget-object v0, Lifa;->a:[I

    .line 11
    .line 12
    aget p0, v0, p0

    .line 13
    .line 14
    const/4 v0, -0x1

    .line 15
    if-ne p0, v0, :cond_1

    .line 16
    .line 17
    move v0, v1

    .line 18
    :cond_0
    const/4 p0, 0x2

    .line 19
    if-eq v0, p0, :cond_1

    .line 20
    .line 21
    const/4 p0, 0x4

    .line 22
    if-eq v0, p0, :cond_1

    .line 23
    .line 24
    const/4 v1, 0x0

    .line 25
    :cond_1
    return v1
.end method

.method public static bm(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;)I
    .locals 4

    .line 1
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 2
    .line 3
    iget-boolean v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->l:Z

    .line 4
    .line 5
    iget-boolean v1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->k:Z

    .line 6
    .line 7
    iget p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->i:I

    .line 8
    .line 9
    invoke-static {p0}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    const/4 v3, 0x1

    .line 14
    invoke-static {p0, v2, v3, p1}, Lfhf;->bo(Landroid/content/Context;Lrrp;II)Lidi;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-virtual {v2}, Lidi;->a()Lrvr;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-static {p0, v2, p1}, Lfhf;->bn(Landroid/content/Context;Lrrc;I)Landroid/view/ContextThemeWrapper;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {p0, v0, v1}, Lpvr;->f(Landroid/content/Context;ZZ)I

    .line 27
    .line 28
    .line 29
    move-result p0

    .line 30
    const/4 p1, 0x4

    .line 31
    if-ne p0, p1, :cond_0

    .line 32
    .line 33
    move v3, p1

    .line 34
    :cond_0
    return v3
.end method

.method public static bn(Landroid/content/Context;Lrrc;I)Landroid/view/ContextThemeWrapper;
    .locals 2

    .line 1
    new-instance v0, Lrsk;

    .line 2
    .line 3
    new-instance v1, Lrrx;

    .line 4
    .line 5
    invoke-direct {v1, p1}, Lrrx;-><init>(Lrrc;)V

    .line 6
    .line 7
    .line 8
    invoke-direct {v0, p0, v1}, Lrsk;-><init>(Landroid/content/Context;Lrrz;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Landroid/view/ContextThemeWrapper;

    .line 12
    .line 13
    const v1, 0x7f1502a7

    .line 14
    .line 15
    .line 16
    invoke-direct {p0, v0, v1}, Landroid/view/ContextThemeWrapper;-><init>(Landroid/content/Context;I)V

    .line 17
    .line 18
    .line 19
    invoke-static {p1, p0}, Lnrp;->am(Lrrc;Landroid/content/Context;)V

    .line 20
    .line 21
    .line 22
    sget-object p1, Lrrh;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Landroid/view/ContextThemeWrapper;->getTheme()Landroid/content/res/Resources$Theme;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    if-nez p2, :cond_0

    .line 29
    .line 30
    const p2, 0x7f1503ad

    .line 31
    .line 32
    .line 33
    :cond_0
    const/4 v0, 0x1

    .line 34
    invoke-virtual {p1, p2, v0}, Landroid/content/res/Resources$Theme;->applyStyle(IZ)V

    .line 35
    .line 36
    .line 37
    return-object p0
.end method

.method public static bo(Landroid/content/Context;Lrrp;II)Lidi;
    .locals 2

    .line 1
    invoke-static {}, Loap;->a()Loam;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lidi;

    .line 6
    .line 7
    invoke-direct {v1, p0, p1, p2, v0}, Lidi;-><init>(Landroid/content/Context;Lrrp;ILoam;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v1, p3}, Lidi;->d(I)V

    .line 11
    .line 12
    .line 13
    invoke-static {}, Ltsh;->D()Z

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-static {}, Ltsh;->x()Ltsh;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    iput-object p0, v1, Lidi;->a:Ltsh;

    .line 24
    .line 25
    :cond_0
    return-object v1
.end method

.method public static bp(Landroid/content/Context;Lrrp;IFI)Lieb;
    .locals 6

    .line 1
    invoke-static {p0, p1, p2, p4}, Lfhf;->bo(Landroid/content/Context;Lrrp;II)Lidi;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    invoke-virtual {p1}, Lidi;->a()Lrvr;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-static {p0, p2}, Lpvr;->e(Landroid/content/Context;I)I

    .line 10
    .line 11
    .line 12
    move-result v4

    .line 13
    move-object v0, p0

    .line 14
    move v1, p2

    .line 15
    move v3, p3

    .line 16
    move v5, p4

    .line 17
    invoke-static/range {v0 .. v5}, Lfhf;->bq(Landroid/content/Context;ILrrc;FII)Lieb;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public static bq(Landroid/content/Context;ILrrc;FII)Lieb;
    .locals 11

    .line 1
    move/from16 v0, p5

    .line 2
    .line 3
    invoke-static {p0, p2, v0}, Lfhf;->bn(Landroid/content/Context;Lrrc;I)Landroid/view/ContextThemeWrapper;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-static {}, Ltsh;->D()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    invoke-static {}, Ltsh;->w()I

    .line 14
    .line 15
    .line 16
    move-result p0

    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-static {v1}, Lnig;->c(Landroid/content/Context;)Landroid/util/DisplayMetrics;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    iget p0, p0, Landroid/util/DisplayMetrics;->widthPixels:I

    .line 23
    .line 24
    :goto_0
    move v5, p0

    .line 25
    invoke-static {p1}, Lpod;->a(I)F

    .line 26
    .line 27
    .line 28
    move-result v6

    .line 29
    new-instance v7, Lnja;

    .line 30
    .line 31
    const-string p0, "keyboard_preview"

    .line 32
    .line 33
    invoke-static {v1, p0}, Lniy;->a(Landroid/content/Context;Ljava/lang/String;)Lniv;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    invoke-virtual {p0}, Lniv;->c()V

    .line 38
    .line 39
    .line 40
    invoke-virtual {p0}, Lniv;->b()V

    .line 41
    .line 42
    .line 43
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    new-instance p1, Lhpt;

    .line 47
    .line 48
    const/4 v0, 0x3

    .line 49
    invoke-direct {p1, p0, v0}, Lhpt;-><init>(Ljava/lang/Object;I)V

    .line 50
    .line 51
    .line 52
    sget-object p0, Lniz;->a:Lniz;

    .line 53
    .line 54
    invoke-direct {v7, p1, p0}, Lnja;-><init>(Ljava/util/function/Supplier;Lnjb;)V

    .line 55
    .line 56
    .line 57
    sget-object p0, Lrjb;->b:Lqpc;

    .line 58
    .line 59
    invoke-static {p0}, Lqpg;->f(Lqpc;)Z

    .line 60
    .line 61
    .line 62
    move-result p0

    .line 63
    const/4 p1, 0x0

    .line 64
    invoke-static {v1, p1, p0}, Lvki;->aG(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    const/4 p1, 0x1

    .line 69
    xor-int/lit8 v8, p0, 0x1

    .line 70
    .line 71
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    const v0, 0x7f140a7f

    .line 76
    .line 77
    .line 78
    const/4 v2, 0x0

    .line 79
    invoke-virtual {p0, v0, v2}, Lcgm;->x(IZ)Z

    .line 80
    .line 81
    .line 82
    move-result v9

    .line 83
    invoke-static {v1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    invoke-virtual {p0, p1}, Lpiq;->p(Z)Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-eqz p0, :cond_1

    .line 92
    .line 93
    invoke-static {v1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    const v0, 0x7f140a82

    .line 98
    .line 99
    .line 100
    invoke-virtual {p0, v0, v2}, Lcgm;->x(IZ)Z

    .line 101
    .line 102
    .line 103
    move-result p0

    .line 104
    if-eqz p0, :cond_1

    .line 105
    .line 106
    move v10, p1

    .line 107
    goto :goto_1

    .line 108
    :cond_1
    move v10, v2

    .line 109
    :goto_1
    new-instance v0, Lieb;

    .line 110
    .line 111
    move-object v2, p2

    .line 112
    move v3, p3

    .line 113
    move v4, p4

    .line 114
    invoke-direct/range {v0 .. v10}, Lieb;-><init>(Landroid/content/Context;Lrrc;FIIFLnja;ZZZ)V

    .line 115
    .line 116
    .line 117
    return-object v0
.end method

.method public static br(Landroid/view/View;II)V
    .locals 2

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/view/View;->getLayoutParams()Landroid/view/ViewGroup$LayoutParams;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 10
    .line 11
    if-ne v1, p1, :cond_0

    .line 12
    .line 13
    iget v1, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 14
    .line 15
    if-eq v1, p2, :cond_1

    .line 16
    .line 17
    :cond_0
    iput p1, v0, Landroid/view/ViewGroup$LayoutParams;->width:I

    .line 18
    .line 19
    iput p2, v0, Landroid/view/ViewGroup$LayoutParams;->height:I

    .line 20
    .line 21
    invoke-virtual {p0, v0}, Landroid/view/View;->setLayoutParams(Landroid/view/ViewGroup$LayoutParams;)V

    .line 22
    .line 23
    .line 24
    :cond_1
    return-void
.end method

.method public static bs(Lyxd;)Ljava/util/List;
    .locals 10

    .line 1
    const-string v0, "inputModalityAnnotations"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 7
    .line 8
    invoke-direct {v0}, Ljava/util/LinkedHashMap;-><init>()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lyxd;->d:Laaxu;

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    const/4 v1, 0x0

    .line 18
    move v2, v1

    .line 19
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    const/4 v4, 0x2

    .line 24
    const/4 v5, 0x1

    .line 25
    if-eqz v3, :cond_3

    .line 26
    .line 27
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    check-cast v3, Lyxe;

    .line 32
    .line 33
    iget v6, v3, Lyxe;->d:I

    .line 34
    .line 35
    iget v7, v3, Lyxe;->c:I

    .line 36
    .line 37
    sub-int/2addr v6, v7

    .line 38
    iget v3, v3, Lyxe;->e:I

    .line 39
    .line 40
    invoke-static {v3}, Lyxf;->b(I)Lyxf;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    if-nez v3, :cond_0

    .line 45
    .line 46
    sget-object v3, Lyxf;->a:Lyxf;

    .line 47
    .line 48
    :cond_0
    invoke-virtual {v3}, Lyxf;->ordinal()I

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    if-eq v3, v5, :cond_2

    .line 53
    .line 54
    if-eq v3, v4, :cond_1

    .line 55
    .line 56
    sget-object v3, Lxrp;->a:Lxrp;

    .line 57
    .line 58
    goto :goto_1

    .line 59
    :cond_1
    sget-object v3, Lxrp;->d:Lxrp;

    .line 60
    .line 61
    goto :goto_1

    .line 62
    :cond_2
    sget-object v3, Lxrp;->b:Lxrp;

    .line 63
    .line 64
    :goto_1
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    invoke-static {v0, v3, v4}, Lj$/util/Map$-EL;->getOrDefault(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    move-result-object v4

    .line 72
    check-cast v4, Ljava/lang/Number;

    .line 73
    .line 74
    invoke-virtual {v4}, Ljava/lang/Number;->intValue()I

    .line 75
    .line 76
    .line 77
    move-result v4

    .line 78
    add-int/2addr v4, v6

    .line 79
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 80
    .line 81
    .line 82
    move-result-object v4

    .line 83
    invoke-interface {v0, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    add-int/2addr v2, v6

    .line 87
    goto :goto_0

    .line 88
    :cond_3
    if-nez v2, :cond_4

    .line 89
    .line 90
    sget-object p0, Lacuo;->a:Lacuo;

    .line 91
    .line 92
    goto :goto_3

    .line 93
    :cond_4
    new-instance p0, Ljava/util/ArrayList;

    .line 94
    .line 95
    invoke-direct {p0}, Ljava/util/ArrayList;-><init>()V

    .line 96
    .line 97
    .line 98
    invoke-interface {v0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 99
    .line 100
    .line 101
    move-result-object v0

    .line 102
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 103
    .line 104
    .line 105
    move-result-object v0

    .line 106
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    if-eqz v3, :cond_5

    .line 111
    .line 112
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v3

    .line 116
    check-cast v3, Ljava/util/Map$Entry;

    .line 117
    .line 118
    invoke-interface {v3}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 119
    .line 120
    .line 121
    move-result-object v6

    .line 122
    check-cast v6, Lxrp;

    .line 123
    .line 124
    invoke-interface {v3}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v3

    .line 128
    check-cast v3, Ljava/lang/Number;

    .line 129
    .line 130
    invoke-virtual {v3}, Ljava/lang/Number;->intValue()I

    .line 131
    .line 132
    .line 133
    move-result v3

    .line 134
    sget-object v7, Lxrv;->a:Lxrv;

    .line 135
    .line 136
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    invoke-virtual {v7}, Laawz;->O()V

    .line 141
    .line 142
    .line 143
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 144
    .line 145
    check-cast v8, Lxrv;

    .line 146
    .line 147
    iget v6, v6, Lxrp;->f:I

    .line 148
    .line 149
    iput v6, v8, Lxrv;->c:I

    .line 150
    .line 151
    iget v6, v8, Lxrv;->b:I

    .line 152
    .line 153
    or-int/2addr v6, v5

    .line 154
    iput v6, v8, Lxrv;->b:I

    .line 155
    .line 156
    int-to-float v3, v3

    .line 157
    int-to-float v6, v2

    .line 158
    invoke-virtual {v7}, Laawz;->O()V

    .line 159
    .line 160
    .line 161
    iget-object v8, v7, Laawz;->b:Laaxe;

    .line 162
    .line 163
    check-cast v8, Lxrv;

    .line 164
    .line 165
    iget v9, v8, Lxrv;->b:I

    .line 166
    .line 167
    or-int/2addr v9, v4

    .line 168
    iput v9, v8, Lxrv;->b:I

    .line 169
    .line 170
    div-float/2addr v3, v6

    .line 171
    iput v3, v8, Lxrv;->d:F

    .line 172
    .line 173
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 174
    .line 175
    .line 176
    move-result-object v3

    .line 177
    const-string v6, "build(...)"

    .line 178
    .line 179
    invoke-static {v3, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 180
    .line 181
    .line 182
    invoke-interface {p0, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 183
    .line 184
    .line 185
    goto :goto_2

    .line 186
    :cond_5
    new-instance v0, Lica;

    .line 187
    .line 188
    invoke-direct {v0, v1}, Lica;-><init>(I)V

    .line 189
    .line 190
    .line 191
    invoke-static {p0, v0}, Lzws;->ba(Ljava/lang/Iterable;Ljava/util/Comparator;)Ljava/util/List;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    :goto_3
    return-object p0
.end method

.method public static bt(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZZZLxtv;ZLxru;Louk;Ljava/lang/Integer;)Liay;
    .locals 12

    .line 1
    new-instance v0, Liay;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    move-object v2, p1

    .line 8
    check-cast v2, Ljava/lang/CharSequence;

    .line 9
    .line 10
    invoke-static {p2}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    move-object v3, p1

    .line 15
    check-cast v3, Ljava/lang/CharSequence;

    .line 16
    .line 17
    invoke-static/range {p6 .. p6}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    move-object v7, p1

    .line 22
    check-cast v7, Lxtv;

    .line 23
    .line 24
    move-object v1, p0

    .line 25
    move v4, p3

    .line 26
    move/from16 v5, p4

    .line 27
    .line 28
    move/from16 v6, p5

    .line 29
    .line 30
    move/from16 v8, p7

    .line 31
    .line 32
    move-object/from16 v9, p8

    .line 33
    .line 34
    move-object/from16 v10, p9

    .line 35
    .line 36
    move-object/from16 v11, p10

    .line 37
    .line 38
    invoke-direct/range {v0 .. v11}, Liay;-><init>(Ljava/lang/String;Ljava/lang/CharSequence;Ljava/lang/CharSequence;ZZZLxtv;ZLxru;Louk;Ljava/lang/Integer;)V

    .line 39
    .line 40
    .line 41
    return-object v0
.end method

.method public static bu(Landroid/content/Context;Lqhw;)Lotf;
    .locals 4

    .line 1
    invoke-static {}, Loum;->c()Louy;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {v0}, Louy;->a()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    int-to-long v0, v0

    .line 10
    invoke-static {}, Losq;->c()Losq;

    .line 11
    .line 12
    .line 13
    move-result-object v2

    .line 14
    invoke-virtual {v2}, Losq;->l()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    const/4 v3, 0x3

    .line 19
    if-ne v2, v3, :cond_0

    .line 20
    .line 21
    invoke-static {}, Losq;->c()Losq;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-virtual {p0, p1}, Losq;->d(Lqhw;)Lotg;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    goto :goto_1

    .line 30
    :cond_0
    const-wide/16 v2, 0x2

    .line 31
    .line 32
    cmp-long v2, v0, v2

    .line 33
    .line 34
    if-nez v2, :cond_1

    .line 35
    .line 36
    new-instance v0, Losv;

    .line 37
    .line 38
    invoke-direct {v0, p0, p1}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    const-wide/16 v2, 0x3

    .line 43
    .line 44
    cmp-long v2, v0, v2

    .line 45
    .line 46
    if-nez v2, :cond_2

    .line 47
    .line 48
    invoke-static {p0, p1}, Losz;->h(Landroid/content/Context;Lqhw;)Losz;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    goto :goto_1

    .line 53
    :cond_2
    const-wide/16 v2, 0x4

    .line 54
    .line 55
    cmp-long v0, v0, v2

    .line 56
    .line 57
    if-nez v0, :cond_3

    .line 58
    .line 59
    new-instance v0, Losk;

    .line 60
    .line 61
    invoke-static {p0, p1}, Losz;->h(Landroid/content/Context;Lqhw;)Losz;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    new-instance v2, Losv;

    .line 66
    .line 67
    invoke-direct {v2, p0, p1}, Losv;-><init>(Landroid/content/Context;Lqhw;)V

    .line 68
    .line 69
    .line 70
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 75
    .line 76
    invoke-direct {v0, v1, v2, p0, p1}, Losk;-><init>(Lotg;Lotg;Ljava/util/concurrent/Executor;Lqhw;)V

    .line 77
    .line 78
    .line 79
    :goto_0
    move-object p0, v0

    .line 80
    goto :goto_1

    .line 81
    :cond_3
    new-instance p0, Loso;

    .line 82
    .line 83
    invoke-direct {p0, p1}, Loso;-><init>(Lqhw;)V

    .line 84
    .line 85
    .line 86
    :goto_1
    return-object p0
.end method

.method public static bv(Ljava/lang/CharSequence;)I
    .locals 2

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_1

    .line 3
    .line 4
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-gtz v1, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x0

    .line 11
    :cond_0
    if-eqz p0, :cond_1

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    invoke-static {p0, v0, v1}, Ljava/lang/Character;->codePointCount(Ljava/lang/CharSequence;II)I

    .line 18
    .line 19
    .line 20
    move-result v0

    .line 21
    :cond_1
    return v0
.end method

.method public static bw(Ljava/lang/String;)Lxpt;
    .locals 4

    .line 1
    const-string v0, "conversationHistory"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {p0}, Lotx;->a(Ljava/lang/String;)I

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    const/4 v1, 0x0

    .line 11
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 12
    .line 13
    .line 14
    move-result v2

    .line 15
    invoke-virtual {p0, v1, v2}, Ljava/lang/String;->codePointCount(II)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    sget-object v1, Lxpt;->a:Lxpt;

    .line 20
    .line 21
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-virtual {v1}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast v2, Lxpt;

    .line 31
    .line 32
    iget v3, v2, Lxpt;->b:I

    .line 33
    .line 34
    or-int/lit8 v3, v3, 0x1

    .line 35
    .line 36
    iput v3, v2, Lxpt;->b:I

    .line 37
    .line 38
    iput v0, v2, Lxpt;->c:I

    .line 39
    .line 40
    invoke-virtual {v1}, Laawz;->O()V

    .line 41
    .line 42
    .line 43
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 44
    .line 45
    check-cast v0, Lxpt;

    .line 46
    .line 47
    iget v2, v0, Lxpt;->b:I

    .line 48
    .line 49
    or-int/lit8 v2, v2, 0x2

    .line 50
    .line 51
    iput v2, v0, Lxpt;->b:I

    .line 52
    .line 53
    iput p0, v0, Lxpt;->d:I

    .line 54
    .line 55
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    const-string v0, "build(...)"

    .line 60
    .line 61
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 62
    .line 63
    .line 64
    check-cast p0, Lxpt;

    .line 65
    .line 66
    return-object p0
.end method

.method public static bx(Lrmc;Z)Lxuo;
    .locals 8

    .line 1
    const-string v0, "conversationData"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lxuo;->a:Lxuo;

    .line 7
    .line 8
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const-string v1, "builder"

    .line 13
    .line 14
    invoke-static {v0, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lrmc;->a:Ljava/util/List;

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    invoke-virtual {v0}, Laawz;->O()V

    .line 24
    .line 25
    .line 26
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 27
    .line 28
    check-cast v2, Lxuo;

    .line 29
    .line 30
    iget v3, v2, Lxuo;->b:I

    .line 31
    .line 32
    const/4 v4, 0x1

    .line 33
    or-int/2addr v3, v4

    .line 34
    iput v3, v2, Lxuo;->b:I

    .line 35
    .line 36
    iput v1, v2, Lxuo;->c:I

    .line 37
    .line 38
    instance-of v1, p0, Ljava/util/Collection;

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    if-eqz v1, :cond_0

    .line 42
    .line 43
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 44
    .line 45
    .line 46
    move-result v1

    .line 47
    if-eqz v1, :cond_0

    .line 48
    .line 49
    move v3, v2

    .line 50
    goto :goto_1

    .line 51
    :cond_0
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    move v3, v2

    .line 56
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 57
    .line 58
    .line 59
    move-result v5

    .line 60
    if-eqz v5, :cond_2

    .line 61
    .line 62
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 63
    .line 64
    .line 65
    move-result-object v5

    .line 66
    check-cast v5, Lrmd;

    .line 67
    .line 68
    iget-boolean v5, v5, Lrmd;->a:Z

    .line 69
    .line 70
    if-eqz v5, :cond_1

    .line 71
    .line 72
    add-int/lit8 v3, v3, 0x1

    .line 73
    .line 74
    if-gez v3, :cond_1

    .line 75
    .line 76
    invoke-static {}, Lzws;->ar()V

    .line 77
    .line 78
    .line 79
    :cond_1
    goto :goto_0

    .line 80
    :cond_2
    :goto_1
    invoke-virtual {v0}, Laawz;->O()V

    .line 81
    .line 82
    .line 83
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 84
    .line 85
    check-cast v1, Lxuo;

    .line 86
    .line 87
    iget v5, v1, Lxuo;->b:I

    .line 88
    .line 89
    const/4 v6, 0x2

    .line 90
    or-int/2addr v5, v6

    .line 91
    iput v5, v1, Lxuo;->b:I

    .line 92
    .line 93
    iput v3, v1, Lxuo;->d:I

    .line 94
    .line 95
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 96
    .line 97
    .line 98
    move-result-object v1

    .line 99
    move v3, v2

    .line 100
    :goto_2
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 101
    .line 102
    .line 103
    move-result v5

    .line 104
    if-eqz v5, :cond_3

    .line 105
    .line 106
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    check-cast v5, Lrmd;

    .line 111
    .line 112
    iget-object v5, v5, Lrmd;->d:Ljava/lang/String;

    .line 113
    .line 114
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 115
    .line 116
    .line 117
    move-result v7

    .line 118
    invoke-virtual {v5, v2, v7}, Ljava/lang/String;->codePointCount(II)I

    .line 119
    .line 120
    .line 121
    move-result v5

    .line 122
    add-int/2addr v3, v5

    .line 123
    goto :goto_2

    .line 124
    :cond_3
    invoke-virtual {v0}, Laawz;->O()V

    .line 125
    .line 126
    .line 127
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 128
    .line 129
    check-cast v1, Lxuo;

    .line 130
    .line 131
    iget v5, v1, Lxuo;->b:I

    .line 132
    .line 133
    or-int/lit8 v5, v5, 0x4

    .line 134
    .line 135
    iput v5, v1, Lxuo;->b:I

    .line 136
    .line 137
    iput v3, v1, Lxuo;->e:I

    .line 138
    .line 139
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    move v3, v2

    .line 144
    :goto_3
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 145
    .line 146
    .line 147
    move-result v5

    .line 148
    if-eqz v5, :cond_5

    .line 149
    .line 150
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 151
    .line 152
    .line 153
    move-result-object v5

    .line 154
    check-cast v5, Lrmd;

    .line 155
    .line 156
    iget-boolean v7, v5, Lrmd;->a:Z

    .line 157
    .line 158
    if-eqz v7, :cond_4

    .line 159
    .line 160
    iget-object v5, v5, Lrmd;->d:Ljava/lang/String;

    .line 161
    .line 162
    invoke-virtual {v5}, Ljava/lang/String;->length()I

    .line 163
    .line 164
    .line 165
    move-result v7

    .line 166
    invoke-virtual {v5, v2, v7}, Ljava/lang/String;->codePointCount(II)I

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    goto :goto_4

    .line 171
    :cond_4
    move v5, v2

    .line 172
    :goto_4
    add-int/2addr v3, v5

    .line 173
    goto :goto_3

    .line 174
    :cond_5
    invoke-virtual {v0}, Laawz;->O()V

    .line 175
    .line 176
    .line 177
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 178
    .line 179
    check-cast v1, Lxuo;

    .line 180
    .line 181
    iget v2, v1, Lxuo;->b:I

    .line 182
    .line 183
    or-int/lit8 v2, v2, 0x8

    .line 184
    .line 185
    iput v2, v1, Lxuo;->b:I

    .line 186
    .line 187
    iput v3, v1, Lxuo;->f:I

    .line 188
    .line 189
    invoke-virtual {v0}, Laawz;->O()V

    .line 190
    .line 191
    .line 192
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 193
    .line 194
    check-cast v1, Lxuo;

    .line 195
    .line 196
    iget v2, v1, Lxuo;->b:I

    .line 197
    .line 198
    or-int/lit8 v2, v2, 0x10

    .line 199
    .line 200
    iput v2, v1, Lxuo;->b:I

    .line 201
    .line 202
    iput-boolean p1, v1, Lxuo;->g:Z

    .line 203
    .line 204
    invoke-static {p0}, Lzws;->aR(Ljava/util/List;)Ljava/lang/Object;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    check-cast p0, Lrmd;

    .line 209
    .line 210
    if-eqz p0, :cond_7

    .line 211
    .line 212
    iget-boolean p0, p0, Lrmd;->a:Z

    .line 213
    .line 214
    if-eq v4, p0, :cond_6

    .line 215
    .line 216
    const/4 v6, 0x3

    .line 217
    :cond_6
    invoke-virtual {v0}, Laawz;->O()V

    .line 218
    .line 219
    .line 220
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 221
    .line 222
    check-cast p0, Lxuo;

    .line 223
    .line 224
    add-int/lit8 v6, v6, -0x1

    .line 225
    .line 226
    iput v6, p0, Lxuo;->h:I

    .line 227
    .line 228
    iget p1, p0, Lxuo;->b:I

    .line 229
    .line 230
    or-int/lit8 p1, p1, 0x20

    .line 231
    .line 232
    iput p1, p0, Lxuo;->b:I

    .line 233
    .line 234
    :cond_7
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    const-string p1, "build(...)"

    .line 239
    .line 240
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    check-cast p0, Lxuo;

    .line 244
    .line 245
    return-object p0
.end method

.method public static by(Landroid/content/Context;Z)Laawz;
    .locals 2

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object v0, Lxqz;->a:Lxqz;

    .line 7
    .line 8
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    const-string v1, "newBuilder(...)"

    .line 13
    .line 14
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    if-eqz p1, :cond_0

    .line 18
    .line 19
    invoke-static {p0}, Lqjq;->a(Landroid/content/Context;)Lqjq;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    iget-object p0, p0, Lqjq;->a:Lxtr;

    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast p1, Lxqz;

    .line 31
    .line 32
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    iput-object p0, p1, Lxqz;->E:Lxtr;

    .line 36
    .line 37
    iget p0, p1, Lxqz;->b:I

    .line 38
    .line 39
    const/high16 v1, 0x40000000    # 2.0f

    .line 40
    .line 41
    or-int/2addr p0, v1

    .line 42
    iput p0, p1, Lxqz;->b:I

    .line 43
    .line 44
    :cond_0
    return-object v0
.end method

.method public static bz(Landroid/content/Context;)[I
    .locals 5

    .line 1
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Landroid/widget/FrameLayout;

    .line 6
    .line 7
    invoke-direct {v1, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    const v2, 0x7f0e015a

    .line 11
    .line 12
    .line 13
    invoke-virtual {v0, v2, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;)Landroid/view/View;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const v2, 0x7f04008b

    .line 22
    .line 23
    .line 24
    const/4 v3, 0x0

    .line 25
    invoke-static {v1, v3, v2}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 30
    .line 31
    .line 32
    move-result-object v2

    .line 33
    const v4, 0x7f040089

    .line 34
    .line 35
    .line 36
    invoke-static {v2, v3, v4}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 37
    .line 38
    .line 39
    move-result v2

    .line 40
    invoke-virtual {p0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    const v4, 0x7f04008a

    .line 45
    .line 46
    .line 47
    invoke-static {p0, v3, v4}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 48
    .line 49
    .line 50
    move-result p0

    .line 51
    filled-new-array {v1, v2, p0}, [I

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    const v1, 0x7f0b0426

    .line 56
    .line 57
    .line 58
    invoke-static {v0, v1, p0, v3}, Lfhf;->cq(Landroid/view/View;I[II)V

    .line 59
    .line 60
    .line 61
    const/4 v1, 0x1

    .line 62
    const v2, 0x7f0b0427

    .line 63
    .line 64
    .line 65
    invoke-static {v0, v2, p0, v1}, Lfhf;->cq(Landroid/view/View;I[II)V

    .line 66
    .line 67
    .line 68
    const/4 v1, 0x2

    .line 69
    const v2, 0x7f0b0428

    .line 70
    .line 71
    .line 72
    invoke-static {v0, v2, p0, v1}, Lfhf;->cq(Landroid/view/View;I[II)V

    .line 73
    .line 74
    .line 75
    return-object p0
.end method

.method public static c(Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;I)V
    .locals 2

    .line 1
    invoke-virtual {p0}, Lac;->D()Laf;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    :try_start_0
    invoke-static {v0}, Ldir;->j(Landroid/content/Context;)Ldir;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1, v0}, Ldir;->i(Landroid/app/Activity;)Z

    .line 12
    .line 13
    .line 14
    move-result v0
    :try_end_0
    .catch Ljava/lang/NoSuchMethodError; {:try_start_0 .. :try_end_0} :catch_0
    .catch Ljava/lang/NoClassDefFoundError; {:try_start_0 .. :try_end_0} :catch_0

    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    :catch_0
    :cond_0
    invoke-virtual {p0, p1}, Lcom/google/android/libraries/inputmethod/preferencewidgets/CommonPreferenceFragment;->aX(I)Landroidx/preference/Preference;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    iget-object p0, p0, Landroidx/preference/Preference;->s:Landroid/content/Intent;

    .line 24
    .line 25
    if-eqz p0, :cond_1

    .line 26
    .line 27
    const/high16 p1, 0x10000000

    .line 28
    .line 29
    invoke-virtual {p0, p1}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 30
    .line 31
    .line 32
    :cond_1
    return-void
.end method

.method private static ca(Ljava/nio/ByteBuffer;Ljava/util/Map;Ljava/security/cert/CertificateFactory;)[Ljava/security/cert/X509Certificate;
    .locals 22

    .line 1
    invoke-static/range {p0 .. p0}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static/range {p0 .. p0}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static/range {p0 .. p0}, Lfhf;->bZ(Ljava/nio/ByteBuffer;)[B

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    new-instance v3, Ljava/util/ArrayList;

    .line 14
    .line 15
    invoke-direct {v3}, Ljava/util/ArrayList;-><init>()V

    .line 16
    .line 17
    .line 18
    const/4 v4, 0x0

    .line 19
    const/4 v5, -0x1

    .line 20
    move-object v9, v4

    .line 21
    move v7, v5

    .line 22
    const/4 v8, 0x0

    .line 23
    :goto_0
    invoke-virtual {v1}, Ljava/nio/ByteBuffer;->hasRemaining()Z

    .line 24
    .line 25
    .line 26
    move-result v10

    .line 27
    const/16 v11, 0x8

    .line 28
    .line 29
    const/16 v12, 0x301

    .line 30
    .line 31
    const/16 v13, 0x202

    .line 32
    .line 33
    const/16 v14, 0x201

    .line 34
    .line 35
    const/4 v15, 0x1

    .line 36
    if-eqz v10, :cond_4

    .line 37
    .line 38
    add-int/lit8 v8, v8, 0x1

    .line 39
    .line 40
    :try_start_0
    invoke-static {v1}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 41
    .line 42
    .line 43
    move-result-object v10

    .line 44
    invoke-virtual {v10}, Ljava/nio/ByteBuffer;->remaining()I

    .line 45
    .line 46
    .line 47
    move-result v6

    .line 48
    if-lt v6, v11, :cond_3

    .line 49
    .line 50
    invoke-virtual {v10}, Ljava/nio/ByteBuffer;->getInt()I

    .line 51
    .line 52
    .line 53
    move-result v6

    .line 54
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v11

    .line 58
    invoke-interface {v3, v11}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    if-eq v6, v14, :cond_0

    .line 62
    .line 63
    if-eq v6, v13, :cond_0

    .line 64
    .line 65
    if-eq v6, v12, :cond_0

    .line 66
    .line 67
    packed-switch v6, :pswitch_data_0

    .line 68
    .line 69
    .line 70
    goto :goto_1

    .line 71
    :cond_0
    :pswitch_0
    if-eq v7, v5, :cond_1

    .line 72
    .line 73
    invoke-static {v6}, Lfhf;->bV(I)I

    .line 74
    .line 75
    .line 76
    move-result v11

    .line 77
    invoke-static {v7}, Lfhf;->bV(I)I

    .line 78
    .line 79
    .line 80
    move-result v12

    .line 81
    if-eq v11, v15, :cond_2

    .line 82
    .line 83
    if-ne v12, v15, :cond_2

    .line 84
    .line 85
    :cond_1
    invoke-static {v10}, Lfhf;->bZ(Ljava/nio/ByteBuffer;)[B

    .line 86
    .line 87
    .line 88
    move-result-object v9

    .line 89
    move v7, v6

    .line 90
    :cond_2
    :goto_1
    goto :goto_0

    .line 91
    :cond_3
    new-instance v0, Ljava/lang/SecurityException;

    .line 92
    .line 93
    const-string v1, "Signature record too short"

    .line 94
    .line 95
    invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 96
    .line 97
    .line 98
    throw v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/nio/BufferUnderflowException; {:try_start_0 .. :try_end_0} :catch_0

    .line 99
    :catch_0
    move-exception v0

    .line 100
    goto :goto_2

    .line 101
    :catch_1
    move-exception v0

    .line 102
    :goto_2
    new-instance v1, Ljava/lang/SecurityException;

    .line 103
    .line 104
    const-string v2, "Failed to parse signature record #"

    .line 105
    .line 106
    invoke-static {v8, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object v2

    .line 110
    invoke-direct {v1, v2, v0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 111
    .line 112
    .line 113
    throw v1

    .line 114
    :cond_4
    if-ne v7, v5, :cond_6

    .line 115
    .line 116
    if-nez v8, :cond_5

    .line 117
    .line 118
    new-instance v0, Ljava/lang/SecurityException;

    .line 119
    .line 120
    const-string v1, "No signatures found"

    .line 121
    .line 122
    invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 123
    .line 124
    .line 125
    throw v0

    .line 126
    :cond_5
    new-instance v0, Ljava/lang/SecurityException;

    .line 127
    .line 128
    const-string v1, "No supported signatures found"

    .line 129
    .line 130
    invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    throw v0

    .line 134
    :cond_6
    const-string v1, "Unknown signature algorithm: 0x"

    .line 135
    .line 136
    if-eq v7, v14, :cond_8

    .line 137
    .line 138
    if-eq v7, v13, :cond_8

    .line 139
    .line 140
    if-eq v7, v12, :cond_7

    .line 141
    .line 142
    packed-switch v7, :pswitch_data_1

    .line 143
    .line 144
    .line 145
    int-to-long v2, v7

    .line 146
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 147
    .line 148
    invoke-static {v2, v3}, Ljava/lang/Long;->toHexString(J)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    move-result-object v2

    .line 152
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v2

    .line 156
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v1

    .line 160
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    throw v0

    .line 164
    :pswitch_1
    const-string v5, "RSA"

    .line 165
    .line 166
    goto :goto_3

    .line 167
    :cond_7
    const-string v5, "DSA"

    .line 168
    .line 169
    goto :goto_3

    .line 170
    :cond_8
    const-string v5, "EC"

    .line 171
    .line 172
    :goto_3
    if-eq v7, v14, :cond_b

    .line 173
    .line 174
    if-eq v7, v13, :cond_a

    .line 175
    .line 176
    if-eq v7, v12, :cond_9

    .line 177
    .line 178
    packed-switch v7, :pswitch_data_2

    .line 179
    .line 180
    .line 181
    int-to-long v2, v7

    .line 182
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 183
    .line 184
    invoke-static {v2, v3}, Ljava/lang/Long;->toHexString(J)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v2

    .line 188
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v1

    .line 196
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 197
    .line 198
    .line 199
    throw v0

    .line 200
    :pswitch_2
    const-string v1, "SHA512withRSA"

    .line 201
    .line 202
    invoke-static {v1, v4}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 203
    .line 204
    .line 205
    move-result-object v1

    .line 206
    goto :goto_4

    .line 207
    :pswitch_3
    const-string v1, "SHA256withRSA"

    .line 208
    .line 209
    invoke-static {v1, v4}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    goto :goto_4

    .line 214
    :pswitch_4
    new-instance v16, Ljava/security/spec/PSSParameterSpec;

    .line 215
    .line 216
    sget-object v19, Ljava/security/spec/MGF1ParameterSpec;->SHA512:Ljava/security/spec/MGF1ParameterSpec;

    .line 217
    .line 218
    const/16 v20, 0x40

    .line 219
    .line 220
    const/16 v21, 0x1

    .line 221
    .line 222
    const-string v17, "SHA-512"

    .line 223
    .line 224
    const-string v18, "MGF1"

    .line 225
    .line 226
    invoke-direct/range {v16 .. v21}, Ljava/security/spec/PSSParameterSpec;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/security/spec/AlgorithmParameterSpec;II)V

    .line 227
    .line 228
    .line 229
    move-object/from16 v1, v16

    .line 230
    .line 231
    const-string v6, "SHA512withRSA/PSS"

    .line 232
    .line 233
    invoke-static {v6, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    goto :goto_4

    .line 238
    :pswitch_5
    new-instance v16, Ljava/security/spec/PSSParameterSpec;

    .line 239
    .line 240
    sget-object v19, Ljava/security/spec/MGF1ParameterSpec;->SHA256:Ljava/security/spec/MGF1ParameterSpec;

    .line 241
    .line 242
    const/16 v20, 0x20

    .line 243
    .line 244
    const/16 v21, 0x1

    .line 245
    .line 246
    const-string v17, "SHA-256"

    .line 247
    .line 248
    const-string v18, "MGF1"

    .line 249
    .line 250
    invoke-direct/range {v16 .. v21}, Ljava/security/spec/PSSParameterSpec;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/security/spec/AlgorithmParameterSpec;II)V

    .line 251
    .line 252
    .line 253
    move-object/from16 v1, v16

    .line 254
    .line 255
    const-string v6, "SHA256withRSA/PSS"

    .line 256
    .line 257
    invoke-static {v6, v1}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 258
    .line 259
    .line 260
    move-result-object v1

    .line 261
    goto :goto_4

    .line 262
    :cond_9
    const-string v1, "SHA256withDSA"

    .line 263
    .line 264
    invoke-static {v1, v4}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 265
    .line 266
    .line 267
    move-result-object v1

    .line 268
    goto :goto_4

    .line 269
    :cond_a
    const-string v1, "SHA512withECDSA"

    .line 270
    .line 271
    invoke-static {v1, v4}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 272
    .line 273
    .line 274
    move-result-object v1

    .line 275
    goto :goto_4

    .line 276
    :cond_b
    const-string v1, "SHA256withECDSA"

    .line 277
    .line 278
    invoke-static {v1, v4}, Landroid/util/Pair;->create(Ljava/lang/Object;Ljava/lang/Object;)Landroid/util/Pair;

    .line 279
    .line 280
    .line 281
    move-result-object v1

    .line 282
    :goto_4
    iget-object v6, v1, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 283
    .line 284
    check-cast v6, Ljava/lang/String;

    .line 285
    .line 286
    iget-object v1, v1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 287
    .line 288
    check-cast v1, Ljava/security/spec/AlgorithmParameterSpec;

    .line 289
    .line 290
    :try_start_1
    invoke-static {v5}, Ljava/security/KeyFactory;->getInstance(Ljava/lang/String;)Ljava/security/KeyFactory;

    .line 291
    .line 292
    .line 293
    move-result-object v5

    .line 294
    new-instance v8, Ljava/security/spec/X509EncodedKeySpec;

    .line 295
    .line 296
    invoke-direct {v8, v2}, Ljava/security/spec/X509EncodedKeySpec;-><init>([B)V

    .line 297
    .line 298
    .line 299
    invoke-virtual {v5, v8}, Ljava/security/KeyFactory;->generatePublic(Ljava/security/spec/KeySpec;)Ljava/security/PublicKey;

    .line 300
    .line 301
    .line 302
    move-result-object v5

    .line 303
    invoke-static {v6}, Ljava/security/Signature;->getInstance(Ljava/lang/String;)Ljava/security/Signature;

    .line 304
    .line 305
    .line 306
    move-result-object v8

    .line 307
    invoke-virtual {v8, v5}, Ljava/security/Signature;->initVerify(Ljava/security/PublicKey;)V

    .line 308
    .line 309
    .line 310
    if-eqz v1, :cond_c

    .line 311
    .line 312
    invoke-virtual {v8, v1}, Ljava/security/Signature;->setParameter(Ljava/security/spec/AlgorithmParameterSpec;)V

    .line 313
    .line 314
    .line 315
    :cond_c
    invoke-virtual {v8, v0}, Ljava/security/Signature;->update(Ljava/nio/ByteBuffer;)V

    .line 316
    .line 317
    .line 318
    invoke-virtual {v8, v9}, Ljava/security/Signature;->verify([B)Z

    .line 319
    .line 320
    .line 321
    move-result v1
    :try_end_1
    .catch Ljava/security/NoSuchAlgorithmException; {:try_start_1 .. :try_end_1} :catch_9
    .catch Ljava/security/spec/InvalidKeySpecException; {:try_start_1 .. :try_end_1} :catch_8
    .catch Ljava/security/InvalidKeyException; {:try_start_1 .. :try_end_1} :catch_7
    .catch Ljava/security/InvalidAlgorithmParameterException; {:try_start_1 .. :try_end_1} :catch_6
    .catch Ljava/security/SignatureException; {:try_start_1 .. :try_end_1} :catch_5

    .line 322
    if-eqz v1, :cond_15

    .line 323
    .line 324
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->clear()Ljava/nio/Buffer;

    .line 325
    .line 326
    .line 327
    invoke-static {v0}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 328
    .line 329
    .line 330
    move-result-object v1

    .line 331
    new-instance v5, Ljava/util/ArrayList;

    .line 332
    .line 333
    invoke-direct {v5}, Ljava/util/ArrayList;-><init>()V

    .line 334
    .line 335
    .line 336
    const/4 v6, 0x0

    .line 337
    :goto_5
    invoke-virtual {v1}, Ljava/nio/ByteBuffer;->hasRemaining()Z

    .line 338
    .line 339
    .line 340
    move-result v8

    .line 341
    if-eqz v8, :cond_f

    .line 342
    .line 343
    add-int/2addr v6, v15

    .line 344
    :try_start_2
    invoke-static {v1}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 345
    .line 346
    .line 347
    move-result-object v8

    .line 348
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->remaining()I

    .line 349
    .line 350
    .line 351
    move-result v9

    .line 352
    if-lt v9, v11, :cond_e

    .line 353
    .line 354
    invoke-virtual {v8}, Ljava/nio/ByteBuffer;->getInt()I

    .line 355
    .line 356
    .line 357
    move-result v9

    .line 358
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 359
    .line 360
    .line 361
    move-result-object v10

    .line 362
    invoke-interface {v5, v10}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 363
    .line 364
    .line 365
    if-ne v9, v7, :cond_d

    .line 366
    .line 367
    invoke-static {v8}, Lfhf;->bZ(Ljava/nio/ByteBuffer;)[B

    .line 368
    .line 369
    .line 370
    move-result-object v4

    .line 371
    :cond_d
    goto :goto_5

    .line 372
    :cond_e
    new-instance v0, Ljava/io/IOException;

    .line 373
    .line 374
    const-string v1, "Record too short"

    .line 375
    .line 376
    invoke-direct {v0, v1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 377
    .line 378
    .line 379
    throw v0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_3
    .catch Ljava/nio/BufferUnderflowException; {:try_start_2 .. :try_end_2} :catch_2

    .line 380
    :catch_2
    move-exception v0

    .line 381
    goto :goto_6

    .line 382
    :catch_3
    move-exception v0

    .line 383
    :goto_6
    new-instance v1, Ljava/io/IOException;

    .line 384
    .line 385
    const-string v2, "Failed to parse digest record #"

    .line 386
    .line 387
    invoke-static {v6, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 388
    .line 389
    .line 390
    move-result-object v2

    .line 391
    invoke-direct {v1, v2, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 392
    .line 393
    .line 394
    throw v1

    .line 395
    :cond_f
    invoke-interface {v3, v5}, Ljava/util/List;->equals(Ljava/lang/Object;)Z

    .line 396
    .line 397
    .line 398
    move-result v1

    .line 399
    if-eqz v1, :cond_14

    .line 400
    .line 401
    invoke-static {v7}, Lfhf;->bV(I)I

    .line 402
    .line 403
    .line 404
    move-result v1

    .line 405
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 406
    .line 407
    .line 408
    move-result-object v3

    .line 409
    move-object/from16 v5, p1

    .line 410
    .line 411
    invoke-interface {v5, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 412
    .line 413
    .line 414
    move-result-object v3

    .line 415
    check-cast v3, [B

    .line 416
    .line 417
    if-eqz v3, :cond_10

    .line 418
    .line 419
    invoke-static {v3, v4}, Ljava/security/MessageDigest;->isEqual([B[B)Z

    .line 420
    .line 421
    .line 422
    move-result v3

    .line 423
    if-nez v3, :cond_10

    .line 424
    .line 425
    new-instance v0, Ljava/lang/SecurityException;

    .line 426
    .line 427
    invoke-static {v1}, Lfhf;->bW(I)Ljava/lang/String;

    .line 428
    .line 429
    .line 430
    move-result-object v1

    .line 431
    const-string v2, " contents digest does not match the digest specified by a preceding signer"

    .line 432
    .line 433
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 434
    .line 435
    .line 436
    move-result-object v1

    .line 437
    invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 438
    .line 439
    .line 440
    throw v0

    .line 441
    :cond_10
    invoke-static {v0}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 442
    .line 443
    .line 444
    move-result-object v0

    .line 445
    new-instance v1, Ljava/util/ArrayList;

    .line 446
    .line 447
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 448
    .line 449
    .line 450
    const/4 v3, 0x0

    .line 451
    :goto_7
    invoke-virtual {v0}, Ljava/nio/ByteBuffer;->hasRemaining()Z

    .line 452
    .line 453
    .line 454
    move-result v4

    .line 455
    if-eqz v4, :cond_11

    .line 456
    .line 457
    add-int/2addr v3, v15

    .line 458
    invoke-static {v0}, Lfhf;->bZ(Ljava/nio/ByteBuffer;)[B

    .line 459
    .line 460
    .line 461
    move-result-object v4

    .line 462
    :try_start_3
    new-instance v5, Ljava/io/ByteArrayInputStream;

    .line 463
    .line 464
    invoke-direct {v5, v4}, Ljava/io/ByteArrayInputStream;-><init>([B)V

    .line 465
    .line 466
    .line 467
    move-object/from16 v6, p2

    .line 468
    .line 469
    invoke-virtual {v6, v5}, Ljava/security/cert/CertificateFactory;->generateCertificate(Ljava/io/InputStream;)Ljava/security/cert/Certificate;

    .line 470
    .line 471
    .line 472
    move-result-object v5

    .line 473
    check-cast v5, Ljava/security/cert/X509Certificate;
    :try_end_3
    .catch Ljava/security/cert/CertificateException; {:try_start_3 .. :try_end_3} :catch_4

    .line 474
    .line 475
    new-instance v7, Ldlm;

    .line 476
    .line 477
    invoke-direct {v7, v5, v4}, Ldlm;-><init>(Ljava/security/cert/X509Certificate;[B)V

    .line 478
    .line 479
    .line 480
    invoke-interface {v1, v7}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 481
    .line 482
    .line 483
    goto :goto_7

    .line 484
    :catch_4
    move-exception v0

    .line 485
    new-instance v1, Ljava/lang/SecurityException;

    .line 486
    .line 487
    const-string v2, "Failed to decode certificate #"

    .line 488
    .line 489
    invoke-static {v3, v2}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 490
    .line 491
    .line 492
    move-result-object v2

    .line 493
    invoke-direct {v1, v2, v0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 494
    .line 495
    .line 496
    throw v1

    .line 497
    :cond_11
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 498
    .line 499
    .line 500
    move-result v0

    .line 501
    if-nez v0, :cond_13

    .line 502
    .line 503
    const/4 v0, 0x0

    .line 504
    invoke-interface {v1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    check-cast v0, Ljava/security/cert/X509Certificate;

    .line 509
    .line 510
    invoke-virtual {v0}, Ljava/security/cert/X509Certificate;->getPublicKey()Ljava/security/PublicKey;

    .line 511
    .line 512
    .line 513
    move-result-object v0

    .line 514
    invoke-interface {v0}, Ljava/security/PublicKey;->getEncoded()[B

    .line 515
    .line 516
    .line 517
    move-result-object v0

    .line 518
    invoke-static {v2, v0}, Ljava/util/Arrays;->equals([B[B)Z

    .line 519
    .line 520
    .line 521
    move-result v0

    .line 522
    if-eqz v0, :cond_12

    .line 523
    .line 524
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 525
    .line 526
    .line 527
    move-result v0

    .line 528
    new-array v0, v0, [Ljava/security/cert/X509Certificate;

    .line 529
    .line 530
    invoke-interface {v1, v0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 531
    .line 532
    .line 533
    move-result-object v0

    .line 534
    check-cast v0, [Ljava/security/cert/X509Certificate;

    .line 535
    .line 536
    return-object v0

    .line 537
    :cond_12
    new-instance v0, Ljava/lang/SecurityException;

    .line 538
    .line 539
    const-string v1, "Public key mismatch between certificate and signature record"

    .line 540
    .line 541
    invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 542
    .line 543
    .line 544
    throw v0

    .line 545
    :cond_13
    new-instance v0, Ljava/lang/SecurityException;

    .line 546
    .line 547
    const-string v1, "No certificates listed"

    .line 548
    .line 549
    invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    throw v0

    .line 553
    :cond_14
    new-instance v0, Ljava/lang/SecurityException;

    .line 554
    .line 555
    const-string v1, "Signature algorithms don\'t match between digests and signatures records"

    .line 556
    .line 557
    invoke-direct {v0, v1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 558
    .line 559
    .line 560
    throw v0

    .line 561
    :cond_15
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 562
    .line 563
    .line 564
    move-result-object v0

    .line 565
    new-instance v1, Ljava/lang/SecurityException;

    .line 566
    .line 567
    const-string v2, " signature did not verify"

    .line 568
    .line 569
    invoke-virtual {v0, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 570
    .line 571
    .line 572
    move-result-object v0

    .line 573
    invoke-direct {v1, v0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 574
    .line 575
    .line 576
    throw v1

    .line 577
    :catch_5
    move-exception v0

    .line 578
    goto :goto_8

    .line 579
    :catch_6
    move-exception v0

    .line 580
    goto :goto_8

    .line 581
    :catch_7
    move-exception v0

    .line 582
    goto :goto_8

    .line 583
    :catch_8
    move-exception v0

    .line 584
    goto :goto_8

    .line 585
    :catch_9
    move-exception v0

    .line 586
    :goto_8
    new-instance v1, Ljava/lang/SecurityException;

    .line 587
    .line 588
    const-string v2, "Failed to verify "

    .line 589
    .line 590
    const-string v3, " signature"

    .line 591
    .line 592
    invoke-static {v6, v2, v3}, La;->cf(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 593
    .line 594
    .line 595
    move-result-object v2

    .line 596
    invoke-direct {v1, v2, v0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 597
    .line 598
    .line 599
    throw v1

    .line 600
    nop

    :pswitch_data_0
    .packed-switch 0x101
        :pswitch_0
        :pswitch_0
        :pswitch_0
        :pswitch_0
    .end packed-switch

    :pswitch_data_1
    .packed-switch 0x101
        :pswitch_1
        :pswitch_1
        :pswitch_1
        :pswitch_1
    .end packed-switch

    :pswitch_data_2
    .packed-switch 0x101
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
    .end packed-switch
.end method

.method private static cb([I[Ldli;)[[B
    .locals 23

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    move v4, v1

    .line 5
    const-wide/16 v5, 0x0

    .line 6
    .line 7
    :goto_0
    const-wide/32 v7, 0x100000

    .line 8
    .line 9
    .line 10
    const/4 v9, 0x3

    .line 11
    if-ge v4, v9, :cond_0

    .line 12
    .line 13
    aget-object v9, p1, v4

    .line 14
    .line 15
    invoke-interface {v9}, Ldli;->a()J

    .line 16
    .line 17
    .line 18
    move-result-wide v9

    .line 19
    const-wide/32 v11, 0xfffff

    .line 20
    .line 21
    .line 22
    add-long/2addr v9, v11

    .line 23
    div-long/2addr v9, v7

    .line 24
    add-long/2addr v5, v9

    .line 25
    add-int/lit8 v4, v4, 0x1

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    const-wide/32 v10, 0x1fffff

    .line 29
    .line 30
    .line 31
    cmp-long v4, v5, v10

    .line 32
    .line 33
    if-gez v4, :cond_9

    .line 34
    .line 35
    array-length v4, v0

    .line 36
    new-array v10, v4, [[B

    .line 37
    .line 38
    move v11, v1

    .line 39
    :goto_1
    const/4 v12, 0x5

    .line 40
    if-ge v11, v4, :cond_1

    .line 41
    .line 42
    long-to-int v13, v5

    .line 43
    aget v14, v0, v11

    .line 44
    .line 45
    invoke-static {v14}, Lfhf;->bU(I)I

    .line 46
    .line 47
    .line 48
    move-result v14

    .line 49
    mul-int/2addr v14, v13

    .line 50
    add-int/2addr v14, v12

    .line 51
    new-array v12, v14, [B

    .line 52
    .line 53
    const/16 v14, 0x5a

    .line 54
    .line 55
    aput-byte v14, v12, v1

    .line 56
    .line 57
    invoke-static {v13, v12}, Lfhf;->cd(I[B)V

    .line 58
    .line 59
    .line 60
    aput-object v12, v10, v11

    .line 61
    .line 62
    add-int/lit8 v11, v11, 0x1

    .line 63
    .line 64
    goto :goto_1

    .line 65
    :cond_1
    new-array v5, v12, [B

    .line 66
    .line 67
    const/16 v6, -0x5b

    .line 68
    .line 69
    aput-byte v6, v5, v1

    .line 70
    .line 71
    new-array v6, v4, [Ljava/security/MessageDigest;

    .line 72
    .line 73
    move v11, v1

    .line 74
    :goto_2
    const-string v13, " digest not supported"

    .line 75
    .line 76
    if-ge v11, v4, :cond_2

    .line 77
    .line 78
    aget v14, v0, v11

    .line 79
    .line 80
    invoke-static {v14}, Lfhf;->bW(I)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v14

    .line 84
    :try_start_0
    invoke-static {v14}, Ljava/security/MessageDigest;->getInstance(Ljava/lang/String;)Ljava/security/MessageDigest;

    .line 85
    .line 86
    .line 87
    move-result-object v15

    .line 88
    aput-object v15, v6, v11
    :try_end_0
    .catch Ljava/security/NoSuchAlgorithmException; {:try_start_0 .. :try_end_0} :catch_0

    .line 89
    .line 90
    add-int/lit8 v11, v11, 0x1

    .line 91
    .line 92
    goto :goto_2

    .line 93
    :catch_0
    move-exception v0

    .line 94
    invoke-virtual {v14, v13}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v1

    .line 98
    new-instance v2, Ljava/lang/RuntimeException;

    .line 99
    .line 100
    invoke-direct {v2, v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 101
    .line 102
    .line 103
    throw v2

    .line 104
    :cond_2
    move v11, v1

    .line 105
    move v14, v11

    .line 106
    move v15, v14

    .line 107
    :goto_3
    if-ge v11, v9, :cond_7

    .line 108
    .line 109
    aget-object v1, p1, v11

    .line 110
    .line 111
    invoke-interface {v1}, Ldli;->a()J

    .line 112
    .line 113
    .line 114
    move-result-wide v16

    .line 115
    move-object/from16 v18, v10

    .line 116
    .line 117
    move-wide/from16 v2, v16

    .line 118
    .line 119
    const-wide/16 v9, 0x0

    .line 120
    .line 121
    const-wide/16 v16, 0x0

    .line 122
    .line 123
    :goto_4
    cmp-long v19, v2, v16

    .line 124
    .line 125
    if-lez v19, :cond_6

    .line 126
    .line 127
    move/from16 v19, v12

    .line 128
    .line 129
    move-object/from16 v20, v13

    .line 130
    .line 131
    invoke-static {v2, v3, v7, v8}, Ljava/lang/Math;->min(JJ)J

    .line 132
    .line 133
    .line 134
    move-result-wide v12

    .line 135
    long-to-int v12, v12

    .line 136
    invoke-static {v12, v5}, Lfhf;->cd(I[B)V

    .line 137
    .line 138
    .line 139
    const/4 v13, 0x0

    .line 140
    :goto_5
    if-ge v13, v4, :cond_3

    .line 141
    .line 142
    aget-object v7, v6, v13

    .line 143
    .line 144
    invoke-virtual {v7, v5}, Ljava/security/MessageDigest;->update([B)V

    .line 145
    .line 146
    .line 147
    add-int/lit8 v13, v13, 0x1

    .line 148
    .line 149
    goto :goto_5

    .line 150
    :cond_3
    :try_start_1
    invoke-interface {v1, v6, v9, v10, v12}, Ldli;->b([Ljava/security/MessageDigest;JI)V
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1

    .line 151
    .line 152
    .line 153
    const/4 v7, 0x0

    .line 154
    :goto_6
    if-ge v7, v4, :cond_5

    .line 155
    .line 156
    aget v8, v0, v7

    .line 157
    .line 158
    aget-object v13, v18, v7

    .line 159
    .line 160
    invoke-static {v8}, Lfhf;->bU(I)I

    .line 161
    .line 162
    .line 163
    move-result v8

    .line 164
    aget-object v0, v6, v7

    .line 165
    .line 166
    mul-int v21, v14, v8

    .line 167
    .line 168
    move-object/from16 v22, v1

    .line 169
    .line 170
    add-int/lit8 v1, v21, 0x5

    .line 171
    .line 172
    invoke-virtual {v0, v13, v1, v8}, Ljava/security/MessageDigest;->digest([BII)I

    .line 173
    .line 174
    .line 175
    move-result v1

    .line 176
    if-ne v1, v8, :cond_4

    .line 177
    .line 178
    add-int/lit8 v7, v7, 0x1

    .line 179
    .line 180
    move-object/from16 v0, p0

    .line 181
    .line 182
    move-object/from16 v1, v22

    .line 183
    .line 184
    goto :goto_6

    .line 185
    :cond_4
    new-instance v2, Ljava/lang/RuntimeException;

    .line 186
    .line 187
    invoke-virtual {v0}, Ljava/security/MessageDigest;->getAlgorithm()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v0

    .line 191
    new-instance v3, Ljava/lang/StringBuilder;

    .line 192
    .line 193
    const-string v4, "Unexpected output size of "

    .line 194
    .line 195
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 199
    .line 200
    .line 201
    const-string v0, " digest: "

    .line 202
    .line 203
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 204
    .line 205
    .line 206
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 207
    .line 208
    .line 209
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    invoke-direct {v2, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    throw v2

    .line 217
    :cond_5
    move-object/from16 v22, v1

    .line 218
    .line 219
    int-to-long v0, v12

    .line 220
    add-long/2addr v9, v0

    .line 221
    sub-long/2addr v2, v0

    .line 222
    add-int/lit8 v14, v14, 0x1

    .line 223
    .line 224
    move-object/from16 v0, p0

    .line 225
    .line 226
    move/from16 v12, v19

    .line 227
    .line 228
    move-object/from16 v13, v20

    .line 229
    .line 230
    move-object/from16 v1, v22

    .line 231
    .line 232
    const-wide/32 v7, 0x100000

    .line 233
    .line 234
    .line 235
    goto :goto_4

    .line 236
    :catch_1
    move-exception v0

    .line 237
    new-instance v1, Ljava/security/DigestException;

    .line 238
    .line 239
    const-string v2, "Failed to digest chunk #"

    .line 240
    .line 241
    const-string v3, " of section #"

    .line 242
    .line 243
    invoke-static {v15, v14, v2, v3}, La;->cc(IILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 244
    .line 245
    .line 246
    move-result-object v2

    .line 247
    invoke-direct {v1, v2, v0}, Ljava/security/DigestException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 248
    .line 249
    .line 250
    throw v1

    .line 251
    :cond_6
    add-int/lit8 v15, v15, 0x1

    .line 252
    .line 253
    add-int/lit8 v11, v11, 0x1

    .line 254
    .line 255
    move-object/from16 v0, p0

    .line 256
    .line 257
    move-object/from16 v10, v18

    .line 258
    .line 259
    const-wide/32 v7, 0x100000

    .line 260
    .line 261
    .line 262
    const/4 v9, 0x3

    .line 263
    goto/16 :goto_3

    .line 264
    .line 265
    :cond_7
    move-object/from16 v18, v10

    .line 266
    .line 267
    move-object/from16 v20, v13

    .line 268
    .line 269
    new-array v0, v4, [[B

    .line 270
    .line 271
    const/4 v1, 0x0

    .line 272
    :goto_7
    if-ge v1, v4, :cond_8

    .line 273
    .line 274
    aget v2, p0, v1

    .line 275
    .line 276
    aget-object v3, v18, v1

    .line 277
    .line 278
    invoke-static {v2}, Lfhf;->bW(I)Ljava/lang/String;

    .line 279
    .line 280
    .line 281
    move-result-object v2

    .line 282
    :try_start_2
    invoke-static {v2}, Ljava/security/MessageDigest;->getInstance(Ljava/lang/String;)Ljava/security/MessageDigest;

    .line 283
    .line 284
    .line 285
    move-result-object v2
    :try_end_2
    .catch Ljava/security/NoSuchAlgorithmException; {:try_start_2 .. :try_end_2} :catch_2

    .line 286
    invoke-virtual {v2, v3}, Ljava/security/MessageDigest;->digest([B)[B

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    aput-object v2, v0, v1

    .line 291
    .line 292
    add-int/lit8 v1, v1, 0x1

    .line 293
    .line 294
    goto :goto_7

    .line 295
    :catch_2
    move-exception v0

    .line 296
    move-object/from16 v1, v20

    .line 297
    .line 298
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object v1

    .line 302
    new-instance v2, Ljava/lang/RuntimeException;

    .line 303
    .line 304
    invoke-direct {v2, v1, v0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 305
    .line 306
    .line 307
    throw v2

    .line 308
    :cond_8
    return-object v0

    .line 309
    :cond_9
    new-instance v0, Ljava/security/DigestException;

    .line 310
    .line 311
    const-string v1, "Too many chunks: "

    .line 312
    .line 313
    invoke-static {v5, v6, v1}, La;->co(JLjava/lang/String;)Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    invoke-direct {v0, v1}, Ljava/security/DigestException;-><init>(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    throw v0
.end method

.method private static cc(Ljava/nio/channels/FileChannel;Ldlk;)[[Ljava/security/cert/X509Certificate;
    .locals 10

    .line 1
    new-instance v0, Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashMap;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance v9, Ljava/util/ArrayList;

    .line 7
    .line 8
    invoke-direct {v9}, Ljava/util/ArrayList;-><init>()V

    .line 9
    .line 10
    .line 11
    :try_start_0
    const-string v1, "X.509"

    .line 12
    .line 13
    invoke-static {v1}, Ljava/security/cert/CertificateFactory;->getInstance(Ljava/lang/String;)Ljava/security/cert/CertificateFactory;

    .line 14
    .line 15
    .line 16
    move-result-object v1
    :try_end_0
    .catch Ljava/security/cert/CertificateException; {:try_start_0 .. :try_end_0} :catch_4

    .line 17
    :try_start_1
    iget-object v2, p1, Ldlk;->a:Ljava/nio/ByteBuffer;

    .line 18
    .line 19
    invoke-static {v2}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 20
    .line 21
    .line 22
    move-result-object v2
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_3

    .line 23
    const/4 v3, 0x0

    .line 24
    :goto_0
    invoke-virtual {v2}, Ljava/nio/ByteBuffer;->hasRemaining()Z

    .line 25
    .line 26
    .line 27
    move-result v4

    .line 28
    if-eqz v4, :cond_0

    .line 29
    .line 30
    add-int/lit8 v3, v3, 0x1

    .line 31
    .line 32
    :try_start_2
    invoke-static {v2}, Lfhf;->bX(Ljava/nio/ByteBuffer;)Ljava/nio/ByteBuffer;

    .line 33
    .line 34
    .line 35
    move-result-object v4

    .line 36
    invoke-static {v4, v0, v1}, Lfhf;->ca(Ljava/nio/ByteBuffer;Ljava/util/Map;Ljava/security/cert/CertificateFactory;)[Ljava/security/cert/X509Certificate;

    .line 37
    .line 38
    .line 39
    move-result-object v4

    .line 40
    invoke-interface {v9, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_2
    .catch Ljava/nio/BufferUnderflowException; {:try_start_2 .. :try_end_2} :catch_1
    .catch Ljava/lang/SecurityException; {:try_start_2 .. :try_end_2} :catch_0

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :catch_0
    move-exception v0

    .line 45
    goto :goto_1

    .line 46
    :catch_1
    move-exception v0

    .line 47
    goto :goto_1

    .line 48
    :catch_2
    move-exception v0

    .line 49
    :goto_1
    move-object p0, v0

    .line 50
    new-instance p1, Ljava/lang/SecurityException;

    .line 51
    .line 52
    const-string v0, "Failed to parse/verify signer #"

    .line 53
    .line 54
    const-string v1, " block"

    .line 55
    .line 56
    invoke-static {v3, v0, v1}, La;->cb(ILjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    invoke-direct {p1, v0, p0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 61
    .line 62
    .line 63
    throw p1

    .line 64
    :cond_0
    if-lez v3, :cond_2

    .line 65
    .line 66
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 67
    .line 68
    .line 69
    move-result v1

    .line 70
    if-nez v1, :cond_1

    .line 71
    .line 72
    iget-wide v2, p1, Ldlk;->b:J

    .line 73
    .line 74
    iget-wide v4, p1, Ldlk;->c:J

    .line 75
    .line 76
    iget-wide v6, p1, Ldlk;->d:J

    .line 77
    .line 78
    iget-object v8, p1, Ldlk;->e:Ljava/nio/ByteBuffer;

    .line 79
    .line 80
    move-object v1, p0

    .line 81
    invoke-static/range {v0 .. v8}, Lfhf;->bY(Ljava/util/Map;Ljava/nio/channels/FileChannel;JJJLjava/nio/ByteBuffer;)V

    .line 82
    .line 83
    .line 84
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 85
    .line 86
    .line 87
    move-result p0

    .line 88
    new-array p0, p0, [[Ljava/security/cert/X509Certificate;

    .line 89
    .line 90
    invoke-interface {v9, p0}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    move-result-object p0

    .line 94
    check-cast p0, [[Ljava/security/cert/X509Certificate;

    .line 95
    .line 96
    return-object p0

    .line 97
    :cond_1
    new-instance p0, Ljava/lang/SecurityException;

    .line 98
    .line 99
    const-string p1, "No content digests found"

    .line 100
    .line 101
    invoke-direct {p0, p1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 102
    .line 103
    .line 104
    throw p0

    .line 105
    :cond_2
    new-instance p0, Ljava/lang/SecurityException;

    .line 106
    .line 107
    const-string p1, "No signers found"

    .line 108
    .line 109
    invoke-direct {p0, p1}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    throw p0

    .line 113
    :catch_3
    move-exception v0

    .line 114
    move-object p0, v0

    .line 115
    new-instance p1, Ljava/lang/SecurityException;

    .line 116
    .line 117
    const-string v0, "Failed to read list of signers"

    .line 118
    .line 119
    invoke-direct {p1, v0, p0}, Ljava/lang/SecurityException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 120
    .line 121
    .line 122
    throw p1

    .line 123
    :catch_4
    move-exception v0

    .line 124
    move-object p0, v0

    .line 125
    new-instance p1, Ljava/lang/RuntimeException;

    .line 126
    .line 127
    const-string v0, "Failed to obtain X.509 CertificateFactory"

    .line 128
    .line 129
    invoke-direct {p1, v0, p0}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 130
    .line 131
    .line 132
    throw p1
.end method

.method private static cd(I[B)V
    .locals 2

    .line 1
    and-int/lit16 v0, p0, 0xff

    .line 2
    .line 3
    int-to-byte v0, v0

    .line 4
    const/4 v1, 0x1

    .line 5
    aput-byte v0, p1, v1

    .line 6
    .line 7
    ushr-int/lit8 v0, p0, 0x8

    .line 8
    .line 9
    and-int/lit16 v0, v0, 0xff

    .line 10
    .line 11
    int-to-byte v0, v0

    .line 12
    const/4 v1, 0x2

    .line 13
    aput-byte v0, p1, v1

    .line 14
    .line 15
    ushr-int/lit8 v0, p0, 0x10

    .line 16
    .line 17
    and-int/lit16 v0, v0, 0xff

    .line 18
    .line 19
    int-to-byte v0, v0

    .line 20
    const/4 v1, 0x3

    .line 21
    aput-byte v0, p1, v1

    .line 22
    .line 23
    shr-int/lit8 p0, p0, 0x18

    .line 24
    .line 25
    int-to-byte p0, p0

    .line 26
    const/4 v0, 0x4

    .line 27
    aput-byte p0, p1, v0

    .line 28
    .line 29
    return-void
.end method

.method private static ce(F)F
    .locals 4

    .line 1
    const v0, 0x3d25aee6    # 0.04045f

    .line 2
    .line 3
    .line 4
    cmpg-float v0, p0, v0

    .line 5
    .line 6
    if-gtz v0, :cond_0

    .line 7
    .line 8
    const v0, 0x414eb852    # 12.92f

    .line 9
    .line 10
    .line 11
    div-float/2addr p0, v0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const v0, 0x3d6147ae    # 0.055f

    .line 14
    .line 15
    .line 16
    add-float/2addr p0, v0

    .line 17
    const v0, 0x3f870a3d    # 1.055f

    .line 18
    .line 19
    .line 20
    div-float/2addr p0, v0

    .line 21
    float-to-double v0, p0

    .line 22
    const-wide v2, 0x4003333340000000L    # 2.4000000953674316

    .line 23
    .line 24
    .line 25
    .line 26
    .line 27
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->pow(DD)D

    .line 28
    .line 29
    .line 30
    move-result-wide v0

    .line 31
    double-to-float p0, v0

    .line 32
    :goto_0
    return p0
.end method

.method private static cf(F)F
    .locals 4

    .line 1
    const v0, 0x3b4d2e1c    # 0.0031308f

    .line 2
    .line 3
    .line 4
    cmpg-float v0, p0, v0

    .line 5
    .line 6
    if-gtz v0, :cond_0

    .line 7
    .line 8
    const v0, 0x414eb852    # 12.92f

    .line 9
    .line 10
    .line 11
    mul-float/2addr p0, v0

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    float-to-double v0, p0

    .line 14
    const-wide v2, 0x3fdaaaaaa0000000L    # 0.4166666567325592

    .line 15
    .line 16
    .line 17
    .line 18
    .line 19
    invoke-static {v0, v1, v2, v3}, Ljava/lang/Math;->pow(DD)D

    .line 20
    .line 21
    .line 22
    move-result-wide v0

    .line 23
    const-wide v2, 0x3ff0e147a0000000L    # 1.0549999475479126

    .line 24
    .line 25
    .line 26
    .line 27
    .line 28
    mul-double/2addr v0, v2

    .line 29
    const-wide v2, -0x4053d70a40000000L    # -0.054999999701976776

    .line 30
    .line 31
    .line 32
    .line 33
    .line 34
    add-double/2addr v0, v2

    .line 35
    double-to-float p0, v0

    .line 36
    :goto_0
    return p0
.end method

.method private static cg(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;
    .locals 5

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-virtual {p1, v0}, Ljava/lang/String;->charAt(I)C

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    const/16 v2, 0x3f

    .line 7
    .line 8
    const/16 v3, 0x66

    .line 9
    .line 10
    if-eq v1, v2, :cond_5

    .line 11
    .line 12
    invoke-virtual {p1, v0}, Ljava/lang/String;->charAt(I)C

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    const/16 v2, 0x40

    .line 17
    .line 18
    if-eq v1, v2, :cond_5

    .line 19
    .line 20
    const/16 v1, 0x2f

    .line 21
    .line 22
    invoke-virtual {p1, v1}, Ljava/lang/String;->indexOf(I)I

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    if-gez v1, :cond_4

    .line 27
    .line 28
    const/16 v1, 0x5b

    .line 29
    .line 30
    invoke-virtual {p1, v1}, Ljava/lang/String;->indexOf(I)I

    .line 31
    .line 32
    .line 33
    move-result v1

    .line 34
    if-gez v1, :cond_4

    .line 35
    .line 36
    sget-object v1, Lddc;->a:Lcsv;

    .line 37
    .line 38
    invoke-virtual {v1, p0}, Lcsv;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v2

    .line 42
    const/16 v3, 0x65

    .line 43
    .line 44
    if-eqz v2, :cond_3

    .line 45
    .line 46
    const/16 v4, 0x3a

    .line 47
    .line 48
    invoke-virtual {p1, v4}, Ljava/lang/String;->indexOf(I)I

    .line 49
    .line 50
    .line 51
    move-result v4

    .line 52
    if-gez v4, :cond_0

    .line 53
    .line 54
    invoke-static {p1}, Lfhf;->ci(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-virtual {v2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p1

    .line 65
    goto :goto_0

    .line 66
    :cond_0
    invoke-virtual {p1, v0, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    invoke-static {v2}, Lfhf;->ci(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    invoke-virtual {p1, v4}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    invoke-static {v2}, Lfhf;->ci(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    add-int/lit8 v4, v4, 0x1

    .line 81
    .line 82
    invoke-virtual {p1, v0, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    invoke-virtual {v1, p0}, Lcsv;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    if-eqz p0, :cond_2

    .line 91
    .line 92
    invoke-virtual {v0, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 93
    .line 94
    .line 95
    move-result p0

    .line 96
    if-eqz p0, :cond_1

    .line 97
    .line 98
    :goto_0
    return-object p1

    .line 99
    :cond_1
    new-instance p0, Ldda;

    .line 100
    .line 101
    const-string p1, "Schema namespace URI and prefix mismatch"

    .line 102
    .line 103
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 104
    .line 105
    .line 106
    throw p0

    .line 107
    :cond_2
    new-instance p0, Ldda;

    .line 108
    .line 109
    const-string p1, "Unknown schema namespace prefix"

    .line 110
    .line 111
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 112
    .line 113
    .line 114
    throw p0

    .line 115
    :cond_3
    new-instance p0, Ldda;

    .line 116
    .line 117
    const-string p1, "Unregistered schema namespace URI"

    .line 118
    .line 119
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 120
    .line 121
    .line 122
    throw p0

    .line 123
    :cond_4
    new-instance p0, Ldda;

    .line 124
    .line 125
    const-string p1, "Top level name must be simple"

    .line 126
    .line 127
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 128
    .line 129
    .line 130
    throw p0

    .line 131
    :cond_5
    new-instance p0, Ldda;

    .line 132
    .line 133
    const-string p1, "Top level name must not be a qualifier"

    .line 134
    .line 135
    invoke-direct {p0, p1, v3}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 136
    .line 137
    .line 138
    throw p0
.end method

.method private static ch(Ljava/lang/String;)V
    .locals 3

    .line 1
    const/16 v0, 0x3a

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->indexOf(I)I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/16 v1, 0x66

    .line 8
    .line 9
    if-lez v0, :cond_1

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    invoke-virtual {p0, v2, v0}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-static {p0}, Lddg;->e(Ljava/lang/String;)Z

    .line 17
    .line 18
    .line 19
    move-result v0

    .line 20
    if-eqz v0, :cond_1

    .line 21
    .line 22
    sget-object v0, Lddc;->a:Lcsv;

    .line 23
    .line 24
    invoke-virtual {v0, p0}, Lcsv;->k(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    if-eqz p0, :cond_0

    .line 29
    .line 30
    return-void

    .line 31
    :cond_0
    new-instance p0, Ldda;

    .line 32
    .line 33
    const-string v0, "Unknown namespace prefix for qualified name"

    .line 34
    .line 35
    invoke-direct {p0, v0, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 36
    .line 37
    .line 38
    throw p0

    .line 39
    :cond_1
    new-instance p0, Ldda;

    .line 40
    .line 41
    const-string v0, "Ill-formed qualified name"

    .line 42
    .line 43
    invoke-direct {p0, v0, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 44
    .line 45
    .line 46
    throw p0
.end method

.method private static ci(Ljava/lang/String;)V
    .locals 2

    .line 1
    sget v0, Lddg;->a:I

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x1

    .line 8
    if-lez v0, :cond_0

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->charAt(I)C

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    invoke-static {v0}, Lddg;->d(C)Z

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    if-eqz v0, :cond_1

    .line 20
    .line 21
    :cond_0
    :goto_0
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 22
    .line 23
    .line 24
    move-result v0

    .line 25
    if-ge v1, v0, :cond_2

    .line 26
    .line 27
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    invoke-static {v0}, Lddg;->c(C)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    add-int/lit8 v1, v1, 0x1

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    new-instance p0, Ldda;

    .line 41
    .line 42
    const-string v0, "Bad XML name"

    .line 43
    .line 44
    const/16 v1, 0x66

    .line 45
    .line 46
    invoke-direct {p0, v0, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    throw p0

    .line 50
    :cond_2
    return-void
.end method

.method private static cj(Lorg/w3c/dom/Node;)I
    .locals 6

    .line 1
    invoke-interface {p0}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-interface {p0}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const-string v2, "ID"

    .line 10
    .line 11
    const-string v3, "about"

    .line 12
    .line 13
    const-string v4, "http://www.w3.org/1999/02/22-rdf-syntax-ns#"

    .line 14
    .line 15
    if-nez v1, :cond_1

    .line 16
    .line 17
    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 18
    .line 19
    .line 20
    move-result v5

    .line 21
    if-nez v5, :cond_0

    .line 22
    .line 23
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 24
    .line 25
    .line 26
    move-result v5

    .line 27
    if-eqz v5, :cond_1

    .line 28
    .line 29
    :cond_0
    instance-of v5, p0, Lorg/w3c/dom/Attr;

    .line 30
    .line 31
    if-eqz v5, :cond_1

    .line 32
    .line 33
    check-cast p0, Lorg/w3c/dom/Attr;

    .line 34
    .line 35
    invoke-interface {p0}, Lorg/w3c/dom/Attr;->getOwnerElement()Lorg/w3c/dom/Element;

    .line 36
    .line 37
    .line 38
    move-result-object p0

    .line 39
    invoke-interface {p0}, Lorg/w3c/dom/Element;->getNamespaceURI()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    invoke-virtual {v4, p0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 44
    .line 45
    .line 46
    move-result p0

    .line 47
    if-eqz p0, :cond_1

    .line 48
    .line 49
    move-object v1, v4

    .line 50
    :cond_1
    invoke-virtual {v4, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result p0

    .line 54
    if-eqz p0, :cond_d

    .line 55
    .line 56
    const-string p0, "li"

    .line 57
    .line 58
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result p0

    .line 62
    if-eqz p0, :cond_2

    .line 63
    .line 64
    const/16 p0, 0x9

    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_2
    const-string p0, "parseType"

    .line 68
    .line 69
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 70
    .line 71
    .line 72
    move-result p0

    .line 73
    if-eqz p0, :cond_3

    .line 74
    .line 75
    const/4 p0, 0x4

    .line 76
    goto :goto_0

    .line 77
    :cond_3
    const-string p0, "Description"

    .line 78
    .line 79
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 80
    .line 81
    .line 82
    move-result p0

    .line 83
    if-eqz p0, :cond_4

    .line 84
    .line 85
    const/16 p0, 0x8

    .line 86
    .line 87
    goto :goto_0

    .line 88
    :cond_4
    invoke-virtual {v3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result p0

    .line 92
    if-eqz p0, :cond_5

    .line 93
    .line 94
    const/4 p0, 0x3

    .line 95
    goto :goto_0

    .line 96
    :cond_5
    const-string p0, "resource"

    .line 97
    .line 98
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 99
    .line 100
    .line 101
    move-result p0

    .line 102
    if-eqz p0, :cond_6

    .line 103
    .line 104
    const/4 p0, 0x5

    .line 105
    goto :goto_0

    .line 106
    :cond_6
    const-string p0, "RDF"

    .line 107
    .line 108
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 109
    .line 110
    .line 111
    move-result p0

    .line 112
    if-eqz p0, :cond_7

    .line 113
    .line 114
    const/4 p0, 0x1

    .line 115
    goto :goto_0

    .line 116
    :cond_7
    invoke-virtual {v2, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 117
    .line 118
    .line 119
    move-result p0

    .line 120
    if-eqz p0, :cond_8

    .line 121
    .line 122
    const/4 p0, 0x2

    .line 123
    goto :goto_0

    .line 124
    :cond_8
    const-string p0, "nodeID"

    .line 125
    .line 126
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 127
    .line 128
    .line 129
    move-result p0

    .line 130
    if-eqz p0, :cond_9

    .line 131
    .line 132
    const/4 p0, 0x6

    .line 133
    goto :goto_0

    .line 134
    :cond_9
    const-string p0, "datatype"

    .line 135
    .line 136
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 137
    .line 138
    .line 139
    move-result p0

    .line 140
    if-eqz p0, :cond_a

    .line 141
    .line 142
    const/4 p0, 0x7

    .line 143
    goto :goto_0

    .line 144
    :cond_a
    const-string p0, "aboutEach"

    .line 145
    .line 146
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 147
    .line 148
    .line 149
    move-result p0

    .line 150
    if-eqz p0, :cond_b

    .line 151
    .line 152
    const/16 p0, 0xa

    .line 153
    .line 154
    goto :goto_0

    .line 155
    :cond_b
    const-string p0, "aboutEachPrefix"

    .line 156
    .line 157
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    if-eqz p0, :cond_c

    .line 162
    .line 163
    const/16 p0, 0xb

    .line 164
    .line 165
    goto :goto_0

    .line 166
    :cond_c
    const-string p0, "bagID"

    .line 167
    .line 168
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 169
    .line 170
    .line 171
    move-result p0

    .line 172
    if-eqz p0, :cond_d

    .line 173
    .line 174
    const/16 p0, 0xc

    .line 175
    .line 176
    goto :goto_0

    .line 177
    :cond_d
    const/4 p0, 0x0

    .line 178
    :goto_0
    return p0
.end method

.method private static ck(Lddi;Lddl;Lorg/w3c/dom/Node;Ljava/lang/String;Z)Lddl;
    .locals 7

    .line 1
    sget-object v0, Lddc;->a:Lcsv;

    .line 2
    .line 3
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/16 v2, 0xca

    .line 8
    .line 9
    if-eqz v1, :cond_c

    .line 10
    .line 11
    const-string v3, "http://purl.org/dc/1.1/"

    .line 12
    .line 13
    invoke-virtual {v3, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v3

    .line 17
    const/4 v4, 0x1

    .line 18
    if-ne v4, v3, :cond_0

    .line 19
    .line 20
    const-string v1, "http://purl.org/dc/elements/1.1/"

    .line 21
    .line 22
    :cond_0
    invoke-virtual {v0, v1}, Lcsv;->j(Ljava/lang/String;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    const-string v5, "_dflt"

    .line 27
    .line 28
    if-nez v3, :cond_2

    .line 29
    .line 30
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    if-eqz v3, :cond_1

    .line 35
    .line 36
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v3

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    move-object v3, v5

    .line 42
    :goto_0
    invoke-virtual {v0, v1, v3}, Lcsv;->l(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v3

    .line 46
    :cond_2
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p2

    .line 50
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    new-instance v6, Lddu;

    .line 55
    .line 56
    invoke-direct {v6}, Lddu;-><init>()V

    .line 57
    .line 58
    .line 59
    invoke-virtual {v3, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object p2

    .line 63
    const/4 v3, 0x0

    .line 64
    if-eqz p4, :cond_3

    .line 65
    .line 66
    iget-object p0, p0, Lddi;->a:Lddl;

    .line 67
    .line 68
    invoke-static {p0, v1, v5, v4}, Lfhf;->az(Lddl;Ljava/lang/String;Ljava/lang/String;Z)Lddl;

    .line 69
    .line 70
    .line 71
    move-result-object p1

    .line 72
    iput-boolean v3, p1, Lddl;->e:Z

    .line 73
    .line 74
    invoke-virtual {v0, p2}, Lcsv;->n(Ljava/lang/String;)Lddn;

    .line 75
    .line 76
    .line 77
    move-result-object v0

    .line 78
    if-eqz v0, :cond_3

    .line 79
    .line 80
    iput-boolean v4, p0, Lddl;->f:Z

    .line 81
    .line 82
    iput-boolean v4, p1, Lddl;->f:Z

    .line 83
    .line 84
    move p0, v4

    .line 85
    goto :goto_1

    .line 86
    :cond_3
    move p0, v3

    .line 87
    :goto_1
    const-string v0, "rdf:li"

    .line 88
    .line 89
    invoke-virtual {v0, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v0

    .line 93
    const-string v1, "rdf:_"

    .line 94
    .line 95
    invoke-virtual {p2, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 96
    .line 97
    .line 98
    move-result v1

    .line 99
    if-eqz v1, :cond_6

    .line 100
    .line 101
    const/4 v0, 0x5

    .line 102
    move v1, v4

    .line 103
    :goto_2
    invoke-virtual {p2}, Ljava/lang/String;->length()I

    .line 104
    .line 105
    .line 106
    move-result v5

    .line 107
    if-ge v0, v5, :cond_5

    .line 108
    .line 109
    if-eqz v1, :cond_4

    .line 110
    .line 111
    invoke-virtual {p2, v0}, Ljava/lang/String;->charAt(I)C

    .line 112
    .line 113
    .line 114
    move-result v1

    .line 115
    const/16 v5, 0x30

    .line 116
    .line 117
    if-lt v1, v5, :cond_4

    .line 118
    .line 119
    invoke-virtual {p2, v0}, Ljava/lang/String;->charAt(I)C

    .line 120
    .line 121
    .line 122
    move-result v1

    .line 123
    const/16 v5, 0x39

    .line 124
    .line 125
    if-gt v1, v5, :cond_4

    .line 126
    .line 127
    move v1, v4

    .line 128
    goto :goto_3

    .line 129
    :cond_4
    move v1, v3

    .line 130
    :goto_3
    add-int/lit8 v0, v0, 0x1

    .line 131
    .line 132
    goto :goto_2

    .line 133
    :cond_5
    move v0, v1

    .line 134
    :cond_6
    const-string v1, "rdf:value"

    .line 135
    .line 136
    invoke-virtual {v1, p2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 137
    .line 138
    .line 139
    move-result v1

    .line 140
    new-instance v3, Lddl;

    .line 141
    .line 142
    invoke-direct {v3, p2, p3, v6}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 143
    .line 144
    .line 145
    iput-boolean p0, v3, Lddl;->g:Z

    .line 146
    .line 147
    if-nez v1, :cond_7

    .line 148
    .line 149
    invoke-virtual {p1, v3}, Lddl;->k(Lddl;)V

    .line 150
    .line 151
    .line 152
    goto :goto_4

    .line 153
    :cond_7
    invoke-virtual {p1, v3}, Lddl;->u(Lddl;)V

    .line 154
    .line 155
    .line 156
    if-nez p4, :cond_b

    .line 157
    .line 158
    invoke-virtual {p1}, Lddl;->g()Lddu;

    .line 159
    .line 160
    .line 161
    move-result-object p0

    .line 162
    const/16 p2, 0x100

    .line 163
    .line 164
    invoke-virtual {p0, p2}, Ldds;->g(I)Z

    .line 165
    .line 166
    .line 167
    move-result p0

    .line 168
    if-eqz p0, :cond_b

    .line 169
    .line 170
    iput-boolean v4, p1, Lddl;->h:Z

    .line 171
    .line 172
    :goto_4
    invoke-virtual {p1}, Lddl;->g()Lddu;

    .line 173
    .line 174
    .line 175
    move-result-object p0

    .line 176
    const/16 p1, 0x200

    .line 177
    .line 178
    invoke-virtual {p0, p1}, Ldds;->g(I)Z

    .line 179
    .line 180
    .line 181
    move-result p0

    .line 182
    if-eqz p0, :cond_9

    .line 183
    .line 184
    if-eqz v0, :cond_8

    .line 185
    .line 186
    const-string p0, "[]"

    .line 187
    .line 188
    iput-object p0, v3, Lddl;->a:Ljava/lang/String;

    .line 189
    .line 190
    goto :goto_5

    .line 191
    :cond_8
    new-instance p0, Ldda;

    .line 192
    .line 193
    const-string p1, "Arrays cannot have arbitrary child names"

    .line 194
    .line 195
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 196
    .line 197
    .line 198
    throw p0

    .line 199
    :cond_9
    if-nez v0, :cond_a

    .line 200
    .line 201
    :goto_5
    return-object v3

    .line 202
    :cond_a
    new-instance p0, Ldda;

    .line 203
    .line 204
    const-string p1, "Misplaced rdf:li element"

    .line 205
    .line 206
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 207
    .line 208
    .line 209
    throw p0

    .line 210
    :cond_b
    new-instance p0, Ldda;

    .line 211
    .line 212
    const-string p1, "Misplaced rdf:value element"

    .line 213
    .line 214
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 215
    .line 216
    .line 217
    throw p0

    .line 218
    :cond_c
    new-instance p0, Ldda;

    .line 219
    .line 220
    const-string p1, "XML namespace required for all elements and attributes"

    .line 221
    .line 222
    invoke-direct {p0, p1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 223
    .line 224
    .line 225
    throw p0
.end method

.method private static cl(Lddl;)V
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    invoke-virtual {p0, v0}, Lddl;->e(I)Lddl;

    .line 3
    .line 4
    .line 5
    move-result-object v1

    .line 6
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 7
    .line 8
    .line 9
    move-result-object v2

    .line 10
    const/16 v3, 0x40

    .line 11
    .line 12
    invoke-virtual {v2, v3}, Ldds;->g(I)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_1

    .line 17
    .line 18
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-virtual {v2, v3}, Ldds;->g(I)Z

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    if-nez v2, :cond_0

    .line 27
    .line 28
    invoke-virtual {v1, v0}, Lddl;->f(I)Lddl;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    invoke-virtual {v1, v2}, Lddl;->p(Lddl;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {p0, v2}, Lddl;->l(Lddl;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    new-instance p0, Ldda;

    .line 40
    .line 41
    const-string v0, "Redundant xml:lang for rdf:value element"

    .line 42
    .line 43
    const/16 v1, 0xcb

    .line 44
    .line 45
    invoke-direct {p0, v0, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    throw p0

    .line 49
    :cond_1
    :goto_0
    invoke-virtual {v1}, Lddl;->b()I

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-gt v0, v2, :cond_2

    .line 54
    .line 55
    invoke-virtual {v1, v0}, Lddl;->f(I)Lddl;

    .line 56
    .line 57
    .line 58
    move-result-object v2

    .line 59
    invoke-virtual {p0, v2}, Lddl;->l(Lddl;)V

    .line 60
    .line 61
    .line 62
    add-int/lit8 v0, v0, 0x1

    .line 63
    .line 64
    goto :goto_0

    .line 65
    :cond_2
    const/4 v0, 0x2

    .line 66
    :goto_1
    invoke-virtual {p0}, Lddl;->a()I

    .line 67
    .line 68
    .line 69
    move-result v2

    .line 70
    if-gt v0, v2, :cond_3

    .line 71
    .line 72
    invoke-virtual {p0, v0}, Lddl;->e(I)Lddl;

    .line 73
    .line 74
    .line 75
    move-result-object v2

    .line 76
    invoke-virtual {p0, v2}, Lddl;->l(Lddl;)V

    .line 77
    .line 78
    .line 79
    add-int/lit8 v0, v0, 0x1

    .line 80
    .line 81
    goto :goto_1

    .line 82
    :cond_3
    const/4 v0, 0x0

    .line 83
    iput-boolean v0, p0, Lddl;->h:Z

    .line 84
    .line 85
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 86
    .line 87
    .line 88
    move-result-object v2

    .line 89
    const/16 v3, 0x100

    .line 90
    .line 91
    invoke-virtual {v2, v3, v0}, Ldds;->e(IZ)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {p0}, Lddl;->g()Lddu;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    invoke-virtual {v0, v2}, Lddu;->b(Lddu;)V

    .line 103
    .line 104
    .line 105
    iget-object v0, v1, Lddl;->b:Ljava/lang/String;

    .line 106
    .line 107
    iput-object v0, p0, Lddl;->b:Ljava/lang/String;

    .line 108
    .line 109
    invoke-virtual {p0}, Lddl;->o()V

    .line 110
    .line 111
    .line 112
    invoke-virtual {v1}, Lddl;->h()Ljava/util/Iterator;

    .line 113
    .line 114
    .line 115
    move-result-object v0

    .line 116
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 117
    .line 118
    .line 119
    move-result v1

    .line 120
    if-eqz v1, :cond_4

    .line 121
    .line 122
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object v1

    .line 126
    check-cast v1, Lddl;

    .line 127
    .line 128
    invoke-virtual {p0, v1}, Lddl;->k(Lddl;)V

    .line 129
    .line 130
    .line 131
    goto :goto_2

    .line 132
    :cond_4
    return-void
.end method

.method private static cm(Lddi;Lddl;Lorg/w3c/dom/Node;Z)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    invoke-interface/range {p2 .. p2}, Lorg/w3c/dom/Node;->hasChildNodes()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/16 v2, 0xca

    .line 8
    .line 9
    if-nez v1, :cond_15

    .line 10
    .line 11
    const/4 v3, 0x0

    .line 12
    const/4 v4, 0x0

    .line 13
    const/4 v5, 0x0

    .line 14
    const/4 v6, 0x0

    .line 15
    const/4 v7, 0x0

    .line 16
    const/4 v8, 0x0

    .line 17
    :goto_0
    invoke-interface/range {p2 .. p2}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 18
    .line 19
    .line 20
    move-result-object v9

    .line 21
    invoke-interface {v9}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 22
    .line 23
    .line 24
    move-result v9

    .line 25
    const-string v10, "Unrecognized attribute of empty property element"

    .line 26
    .line 27
    const/4 v11, 0x6

    .line 28
    const/4 v12, 0x5

    .line 29
    const-string v13, "xml:lang"

    .line 30
    .line 31
    const/4 v14, 0x2

    .line 32
    const-string v15, "xmlns"

    .line 33
    .line 34
    if-ge v4, v9, :cond_a

    .line 35
    .line 36
    invoke-interface/range {p2 .. p2}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 37
    .line 38
    .line 39
    move-result-object v9

    .line 40
    invoke-interface {v9, v4}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 41
    .line 42
    .line 43
    move-result-object v9

    .line 44
    invoke-interface {v9}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    invoke-virtual {v15, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 49
    .line 50
    .line 51
    move-result v1

    .line 52
    if-nez v1, :cond_9

    .line 53
    .line 54
    invoke-interface {v9}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object v1

    .line 58
    if-nez v1, :cond_0

    .line 59
    .line 60
    invoke-interface {v9}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v1

    .line 64
    invoke-virtual {v15, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result v1

    .line 68
    if-nez v1, :cond_9

    .line 69
    .line 70
    :cond_0
    invoke-static {v9}, Lfhf;->cj(Lorg/w3c/dom/Node;)I

    .line 71
    .line 72
    .line 73
    move-result v1

    .line 74
    const-string v15, "Empty property element can\'t have both rdf:value and rdf:resource"

    .line 75
    .line 76
    if-eqz v1, :cond_6

    .line 77
    .line 78
    if-eq v1, v14, :cond_9

    .line 79
    .line 80
    const-string v13, "Empty property element can\'t have both rdf:resource and rdf:nodeID"

    .line 81
    .line 82
    if-eq v1, v12, :cond_3

    .line 83
    .line 84
    if-ne v1, v11, :cond_2

    .line 85
    .line 86
    if-nez v6, :cond_1

    .line 87
    .line 88
    const/4 v6, 0x0

    .line 89
    const/4 v8, 0x1

    .line 90
    goto :goto_1

    .line 91
    :cond_1
    new-instance v0, Ldda;

    .line 92
    .line 93
    invoke-direct {v0, v13, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 94
    .line 95
    .line 96
    throw v0

    .line 97
    :cond_2
    new-instance v0, Ldda;

    .line 98
    .line 99
    invoke-direct {v0, v10, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 100
    .line 101
    .line 102
    throw v0

    .line 103
    :cond_3
    if-nez v8, :cond_5

    .line 104
    .line 105
    if-nez v5, :cond_4

    .line 106
    .line 107
    move-object v3, v9

    .line 108
    const/4 v5, 0x0

    .line 109
    const/4 v6, 0x1

    .line 110
    goto :goto_1

    .line 111
    :cond_4
    new-instance v0, Ldda;

    .line 112
    .line 113
    const/16 v1, 0xcb

    .line 114
    .line 115
    invoke-direct {v0, v15, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 116
    .line 117
    .line 118
    throw v0

    .line 119
    :cond_5
    new-instance v0, Ldda;

    .line 120
    .line 121
    invoke-direct {v0, v13, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 122
    .line 123
    .line 124
    throw v0

    .line 125
    :cond_6
    invoke-interface {v9}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    const-string v10, "value"

    .line 130
    .line 131
    invoke-virtual {v10, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v1

    .line 135
    if-eqz v1, :cond_8

    .line 136
    .line 137
    invoke-interface {v9}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v1

    .line 141
    const-string v10, "http://www.w3.org/1999/02/22-rdf-syntax-ns#"

    .line 142
    .line 143
    invoke-virtual {v10, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    if-eqz v1, :cond_8

    .line 148
    .line 149
    if-nez v6, :cond_7

    .line 150
    .line 151
    move-object v3, v9

    .line 152
    const/4 v5, 0x1

    .line 153
    const/4 v6, 0x0

    .line 154
    goto :goto_1

    .line 155
    :cond_7
    new-instance v0, Ldda;

    .line 156
    .line 157
    const/16 v1, 0xcb

    .line 158
    .line 159
    invoke-direct {v0, v15, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 160
    .line 161
    .line 162
    throw v0

    .line 163
    :cond_8
    invoke-interface {v9}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    invoke-virtual {v13, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 168
    .line 169
    .line 170
    move-result v1

    .line 171
    if-nez v1, :cond_9

    .line 172
    .line 173
    const/4 v7, 0x1

    .line 174
    :cond_9
    :goto_1
    add-int/lit8 v4, v4, 0x1

    .line 175
    .line 176
    goto/16 :goto_0

    .line 177
    .line 178
    :cond_a
    const-string v1, ""

    .line 179
    .line 180
    move-object/from16 v4, p1

    .line 181
    .line 182
    move-object/from16 v8, p2

    .line 183
    .line 184
    move/from16 v9, p3

    .line 185
    .line 186
    invoke-static {v0, v4, v8, v1, v9}, Lfhf;->ck(Lddi;Lddl;Lorg/w3c/dom/Node;Ljava/lang/String;Z)Lddl;

    .line 187
    .line 188
    .line 189
    move-result-object v4

    .line 190
    if-nez v5, :cond_b

    .line 191
    .line 192
    if-nez v6, :cond_b

    .line 193
    .line 194
    if-eqz v7, :cond_d

    .line 195
    .line 196
    invoke-virtual {v4}, Lddl;->g()Lddu;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    const/16 v5, 0x100

    .line 201
    .line 202
    const/4 v6, 0x1

    .line 203
    invoke-virtual {v1, v5, v6}, Ldds;->e(IZ)V

    .line 204
    .line 205
    .line 206
    move v1, v6

    .line 207
    goto :goto_2

    .line 208
    :cond_b
    const/4 v6, 0x1

    .line 209
    if-eqz v3, :cond_c

    .line 210
    .line 211
    invoke-interface {v3}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 212
    .line 213
    .line 214
    move-result-object v1

    .line 215
    :cond_c
    iput-object v1, v4, Lddl;->b:Ljava/lang/String;

    .line 216
    .line 217
    if-nez v5, :cond_d

    .line 218
    .line 219
    invoke-virtual {v4}, Lddl;->g()Lddu;

    .line 220
    .line 221
    .line 222
    move-result-object v1

    .line 223
    invoke-virtual {v1, v14, v6}, Ldds;->e(IZ)V

    .line 224
    .line 225
    .line 226
    :cond_d
    const/4 v1, 0x0

    .line 227
    :goto_2
    const/4 v5, 0x0

    .line 228
    :goto_3
    invoke-interface {v8}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 229
    .line 230
    .line 231
    move-result-object v6

    .line 232
    invoke-interface {v6}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 233
    .line 234
    .line 235
    move-result v6

    .line 236
    if-ge v5, v6, :cond_14

    .line 237
    .line 238
    invoke-interface {v8}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 239
    .line 240
    .line 241
    move-result-object v6

    .line 242
    invoke-interface {v6, v5}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 243
    .line 244
    .line 245
    move-result-object v6

    .line 246
    if-eq v6, v3, :cond_13

    .line 247
    .line 248
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object v7

    .line 252
    invoke-virtual {v15, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    move-result v7

    .line 256
    if-nez v7, :cond_13

    .line 257
    .line 258
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 259
    .line 260
    .line 261
    move-result-object v7

    .line 262
    if-nez v7, :cond_e

    .line 263
    .line 264
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 265
    .line 266
    .line 267
    move-result-object v7

    .line 268
    invoke-virtual {v15, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 269
    .line 270
    .line 271
    move-result v7

    .line 272
    if-nez v7, :cond_13

    .line 273
    .line 274
    :cond_e
    invoke-static {v6}, Lfhf;->cj(Lorg/w3c/dom/Node;)I

    .line 275
    .line 276
    .line 277
    move-result v7

    .line 278
    if-eqz v7, :cond_10

    .line 279
    .line 280
    if-eq v7, v14, :cond_13

    .line 281
    .line 282
    if-eq v7, v12, :cond_f

    .line 283
    .line 284
    if-eq v7, v11, :cond_13

    .line 285
    .line 286
    new-instance v0, Ldda;

    .line 287
    .line 288
    invoke-direct {v0, v10, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 289
    .line 290
    .line 291
    throw v0

    .line 292
    :cond_f
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v6

    .line 296
    const-string v7, "rdf:resource"

    .line 297
    .line 298
    invoke-static {v4, v7, v6}, Lfhf;->cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    goto :goto_4

    .line 302
    :cond_10
    if-nez v1, :cond_11

    .line 303
    .line 304
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 305
    .line 306
    .line 307
    move-result-object v7

    .line 308
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 309
    .line 310
    .line 311
    move-result-object v6

    .line 312
    invoke-static {v4, v7, v6}, Lfhf;->cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 313
    .line 314
    .line 315
    goto :goto_4

    .line 316
    :cond_11
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 317
    .line 318
    .line 319
    move-result-object v7

    .line 320
    invoke-virtual {v13, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 321
    .line 322
    .line 323
    move-result v7

    .line 324
    if-eqz v7, :cond_12

    .line 325
    .line 326
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 327
    .line 328
    .line 329
    move-result-object v6

    .line 330
    invoke-static {v4, v13, v6}, Lfhf;->cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 331
    .line 332
    .line 333
    goto :goto_4

    .line 334
    :cond_12
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 335
    .line 336
    .line 337
    move-result-object v7

    .line 338
    const/4 v9, 0x0

    .line 339
    invoke-static {v0, v4, v6, v7, v9}, Lfhf;->ck(Lddi;Lddl;Lorg/w3c/dom/Node;Ljava/lang/String;Z)Lddl;

    .line 340
    .line 341
    .line 342
    :cond_13
    :goto_4
    add-int/lit8 v5, v5, 0x1

    .line 343
    .line 344
    goto :goto_3

    .line 345
    :cond_14
    return-void

    .line 346
    :cond_15
    new-instance v0, Ldda;

    .line 347
    .line 348
    const-string v1, "Nested content not allowed with rdf:resource or property attributes"

    .line 349
    .line 350
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 351
    .line 352
    .line 353
    throw v0
.end method

.method private static cn(Lddi;Lddl;Lorg/w3c/dom/Node;Z)V
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-static {p0, p1, p2, v0, p3}, Lfhf;->ck(Lddi;Lddl;Lorg/w3c/dom/Node;Ljava/lang/String;Z)Lddl;

    .line 3
    .line 4
    .line 5
    move-result-object p0

    .line 6
    const/4 p1, 0x0

    .line 7
    move p3, p1

    .line 8
    :goto_0
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    invoke-interface {v0}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    const/16 v1, 0xca

    .line 17
    .line 18
    if-ge p3, v0, :cond_4

    .line 19
    .line 20
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    invoke-interface {v0, p3}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 25
    .line 26
    .line 27
    move-result-object v0

    .line 28
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    const-string v3, "xmlns"

    .line 33
    .line 34
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    if-nez v2, :cond_3

    .line 39
    .line 40
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v2

    .line 44
    if-nez v2, :cond_0

    .line 45
    .line 46
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v2

    .line 50
    invoke-virtual {v3, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    if-nez v2, :cond_3

    .line 55
    .line 56
    :cond_0
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v2

    .line 60
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 61
    .line 62
    .line 63
    move-result-object v3

    .line 64
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v4

    .line 68
    const-string v5, "xml:lang"

    .line 69
    .line 70
    invoke-virtual {v5, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v4

    .line 74
    if-eqz v4, :cond_1

    .line 75
    .line 76
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    invoke-static {p0, v5, v0}, Lfhf;->cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 81
    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_1
    const-string v0, "http://www.w3.org/1999/02/22-rdf-syntax-ns#"

    .line 85
    .line 86
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    if-eqz v0, :cond_2

    .line 91
    .line 92
    const-string v0, "ID"

    .line 93
    .line 94
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 95
    .line 96
    .line 97
    move-result v0

    .line 98
    if-nez v0, :cond_3

    .line 99
    .line 100
    const-string v0, "datatype"

    .line 101
    .line 102
    invoke-virtual {v0, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v0

    .line 106
    if-nez v0, :cond_3

    .line 107
    .line 108
    :cond_2
    new-instance p0, Ldda;

    .line 109
    .line 110
    const-string p1, "Invalid attribute for literal property element"

    .line 111
    .line 112
    invoke-direct {p0, p1, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 113
    .line 114
    .line 115
    throw p0

    .line 116
    :cond_3
    :goto_1
    add-int/lit8 p3, p3, 0x1

    .line 117
    .line 118
    goto :goto_0

    .line 119
    :cond_4
    const-string p3, ""

    .line 120
    .line 121
    :goto_2
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 122
    .line 123
    .line 124
    move-result-object v0

    .line 125
    invoke-interface {v0}, Lorg/w3c/dom/NodeList;->getLength()I

    .line 126
    .line 127
    .line 128
    move-result v0

    .line 129
    if-ge p1, v0, :cond_6

    .line 130
    .line 131
    invoke-interface {p2}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 132
    .line 133
    .line 134
    move-result-object v0

    .line 135
    invoke-interface {v0, p1}, Lorg/w3c/dom/NodeList;->item(I)Lorg/w3c/dom/Node;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    const/4 v3, 0x3

    .line 144
    if-ne v2, v3, :cond_5

    .line 145
    .line 146
    invoke-interface {v0}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 147
    .line 148
    .line 149
    move-result-object v0

    .line 150
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object v0

    .line 154
    invoke-virtual {p3, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object p3

    .line 158
    add-int/lit8 p1, p1, 0x1

    .line 159
    .line 160
    goto :goto_2

    .line 161
    :cond_5
    new-instance p0, Ldda;

    .line 162
    .line 163
    const-string p1, "Invalid child of literal property element"

    .line 164
    .line 165
    invoke-direct {p0, p1, v1}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 166
    .line 167
    .line 168
    throw p0

    .line 169
    :cond_6
    iput-object p3, p0, Lddl;->b:Ljava/lang/String;

    .line 170
    .line 171
    return-void
.end method

.method private static co(Lddi;Lddl;Lorg/w3c/dom/Node;ZLddt;)V
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    move-object/from16 v3, p4

    .line 8
    .line 9
    const/4 v5, 0x0

    .line 10
    :goto_0
    invoke-interface/range {p2 .. p2}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 11
    .line 12
    .line 13
    move-result-object v6

    .line 14
    invoke-interface {v6}, Lorg/w3c/dom/NodeList;->getLength()I

    .line 15
    .line 16
    .line 17
    move-result v6

    .line 18
    if-ge v5, v6, :cond_31

    .line 19
    .line 20
    invoke-interface/range {p2 .. p2}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 21
    .line 22
    .line 23
    move-result-object v6

    .line 24
    invoke-interface {v6, v5}, Lorg/w3c/dom/NodeList;->item(I)Lorg/w3c/dom/Node;

    .line 25
    .line 26
    .line 27
    move-result-object v6

    .line 28
    invoke-static {v6}, Lfhf;->aF(Lorg/w3c/dom/Node;)Z

    .line 29
    .line 30
    .line 31
    move-result v7

    .line 32
    if-nez v7, :cond_7

    .line 33
    .line 34
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 35
    .line 36
    .line 37
    move-result v7

    .line 38
    const/4 v9, 0x1

    .line 39
    if-ne v7, v9, :cond_30

    .line 40
    .line 41
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 42
    .line 43
    .line 44
    move-result-object v7

    .line 45
    iget v7, v7, Lddu;->b:I

    .line 46
    .line 47
    const/4 v10, -0x1

    .line 48
    if-eq v7, v10, :cond_0

    .line 49
    .line 50
    invoke-virtual {v1}, Lddl;->g()Lddu;

    .line 51
    .line 52
    .line 53
    move-result-object v7

    .line 54
    iget v7, v7, Lddu;->b:I

    .line 55
    .line 56
    if-gt v5, v7, :cond_31

    .line 57
    .line 58
    :cond_0
    invoke-static {v6}, Lfhf;->cj(Lorg/w3c/dom/Node;)I

    .line 59
    .line 60
    .line 61
    move-result v7

    .line 62
    const/16 v10, 0x8

    .line 63
    .line 64
    if-eq v7, v10, :cond_2f

    .line 65
    .line 66
    const/16 v10, 0xa

    .line 67
    .line 68
    if-ge v7, v10, :cond_2f

    .line 69
    .line 70
    if-lez v7, :cond_1

    .line 71
    .line 72
    const/4 v10, 0x7

    .line 73
    if-le v7, v10, :cond_2f

    .line 74
    .line 75
    :cond_1
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 76
    .line 77
    .line 78
    move-result-object v7

    .line 79
    const/4 v10, 0x0

    .line 80
    const/4 v11, 0x0

    .line 81
    :goto_1
    invoke-interface {v7}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 82
    .line 83
    .line 84
    move-result v12

    .line 85
    const-string v13, "xmlns"

    .line 86
    .line 87
    if-ge v11, v12, :cond_5

    .line 88
    .line 89
    invoke-interface {v7, v11}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 90
    .line 91
    .line 92
    move-result-object v12

    .line 93
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v14

    .line 97
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v14

    .line 101
    if-nez v14, :cond_2

    .line 102
    .line 103
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 104
    .line 105
    .line 106
    move-result-object v14

    .line 107
    if-nez v14, :cond_4

    .line 108
    .line 109
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v14

    .line 113
    invoke-virtual {v13, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 114
    .line 115
    .line 116
    move-result v13

    .line 117
    if-eqz v13, :cond_4

    .line 118
    .line 119
    :cond_2
    if-nez v10, :cond_3

    .line 120
    .line 121
    new-instance v10, Ljava/util/ArrayList;

    .line 122
    .line 123
    invoke-direct {v10}, Ljava/util/ArrayList;-><init>()V

    .line 124
    .line 125
    .line 126
    :cond_3
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 127
    .line 128
    .line 129
    move-result-object v12

    .line 130
    invoke-interface {v10, v12}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 131
    .line 132
    .line 133
    :cond_4
    add-int/lit8 v11, v11, 0x1

    .line 134
    .line 135
    goto :goto_1

    .line 136
    :cond_5
    if-eqz v10, :cond_6

    .line 137
    .line 138
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 139
    .line 140
    .line 141
    move-result v11

    .line 142
    const/4 v12, 0x0

    .line 143
    :goto_2
    if-ge v12, v11, :cond_6

    .line 144
    .line 145
    invoke-interface {v10, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 146
    .line 147
    .line 148
    move-result-object v14

    .line 149
    check-cast v14, Ljava/lang/String;

    .line 150
    .line 151
    invoke-interface {v7, v14}, Lorg/w3c/dom/NamedNodeMap;->removeNamedItem(Ljava/lang/String;)Lorg/w3c/dom/Node;

    .line 152
    .line 153
    .line 154
    add-int/lit8 v12, v12, 0x1

    .line 155
    .line 156
    goto :goto_2

    .line 157
    :cond_6
    invoke-interface {v7}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 158
    .line 159
    .line 160
    move-result v10

    .line 161
    const/4 v11, 0x3

    .line 162
    if-le v10, v11, :cond_8

    .line 163
    .line 164
    invoke-static {v0, v1, v6, v2}, Lfhf;->cm(Lddi;Lddl;Lorg/w3c/dom/Node;Z)V

    .line 165
    .line 166
    .line 167
    :cond_7
    move/from16 v18, v5

    .line 168
    .line 169
    goto/16 :goto_e

    .line 170
    .line 171
    :cond_8
    const/4 v10, 0x0

    .line 172
    :goto_3
    invoke-interface {v7}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 173
    .line 174
    .line 175
    move-result v12

    .line 176
    const-string v15, ""

    .line 177
    .line 178
    const-string v11, "ID"

    .line 179
    .line 180
    const-string v4, "xml:lang"

    .line 181
    .line 182
    const-string v8, "http://www.w3.org/1999/02/22-rdf-syntax-ns#"

    .line 183
    .line 184
    if-ge v10, v12, :cond_15

    .line 185
    .line 186
    invoke-interface {v7, v10}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 187
    .line 188
    .line 189
    move-result-object v12

    .line 190
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 191
    .line 192
    .line 193
    move-result-object v9

    .line 194
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v14

    .line 198
    move/from16 v18, v5

    .line 199
    .line 200
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    invoke-interface {v12}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 205
    .line 206
    .line 207
    move-result-object v12

    .line 208
    invoke-virtual {v4, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result v12

    .line 212
    if-eqz v12, :cond_a

    .line 213
    .line 214
    invoke-virtual {v11, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result v12

    .line 218
    if-eqz v12, :cond_9

    .line 219
    .line 220
    invoke-virtual {v8, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 221
    .line 222
    .line 223
    move-result v12

    .line 224
    if-nez v12, :cond_a

    .line 225
    .line 226
    :cond_9
    add-int/lit8 v10, v10, 0x1

    .line 227
    .line 228
    move/from16 v5, v18

    .line 229
    .line 230
    goto :goto_3

    .line 231
    :cond_a
    const-string v7, "datatype"

    .line 232
    .line 233
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 234
    .line 235
    .line 236
    move-result v7

    .line 237
    if-eqz v7, :cond_b

    .line 238
    .line 239
    invoke-virtual {v8, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 240
    .line 241
    .line 242
    move-result v7

    .line 243
    if-eqz v7, :cond_b

    .line 244
    .line 245
    invoke-static {v0, v1, v6, v2}, Lfhf;->cn(Lddi;Lddl;Lorg/w3c/dom/Node;Z)V

    .line 246
    .line 247
    .line 248
    goto/16 :goto_e

    .line 249
    .line 250
    :cond_b
    const-string v7, "parseType"

    .line 251
    .line 252
    invoke-virtual {v7, v9}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 253
    .line 254
    .line 255
    move-result v9

    .line 256
    if-eqz v9, :cond_14

    .line 257
    .line 258
    invoke-virtual {v8, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 259
    .line 260
    .line 261
    move-result v9

    .line 262
    if-eqz v9, :cond_14

    .line 263
    .line 264
    const-string v9, "Literal"

    .line 265
    .line 266
    invoke-virtual {v9, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 267
    .line 268
    .line 269
    move-result v9

    .line 270
    if-nez v9, :cond_13

    .line 271
    .line 272
    const-string v9, "Resource"

    .line 273
    .line 274
    invoke-virtual {v9, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 275
    .line 276
    .line 277
    move-result v9

    .line 278
    if-eqz v9, :cond_11

    .line 279
    .line 280
    invoke-static {v0, v1, v6, v15, v2}, Lfhf;->ck(Lddi;Lddl;Lorg/w3c/dom/Node;Ljava/lang/String;Z)Lddl;

    .line 281
    .line 282
    .line 283
    move-result-object v5

    .line 284
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 285
    .line 286
    .line 287
    move-result-object v9

    .line 288
    const/16 v10, 0x100

    .line 289
    .line 290
    const/4 v12, 0x1

    .line 291
    invoke-virtual {v9, v10, v12}, Ldds;->e(IZ)V

    .line 292
    .line 293
    .line 294
    const/4 v9, 0x0

    .line 295
    :goto_4
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 296
    .line 297
    .line 298
    move-result-object v10

    .line 299
    invoke-interface {v10}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 300
    .line 301
    .line 302
    move-result v10

    .line 303
    if-ge v9, v10, :cond_10

    .line 304
    .line 305
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 306
    .line 307
    .line 308
    move-result-object v10

    .line 309
    invoke-interface {v10, v9}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 310
    .line 311
    .line 312
    move-result-object v10

    .line 313
    invoke-interface {v10}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v12

    .line 317
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 318
    .line 319
    .line 320
    move-result v12

    .line 321
    if-nez v12, :cond_f

    .line 322
    .line 323
    invoke-interface {v10}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 324
    .line 325
    .line 326
    move-result-object v12

    .line 327
    if-nez v12, :cond_c

    .line 328
    .line 329
    invoke-interface {v10}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v12

    .line 333
    invoke-virtual {v13, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 334
    .line 335
    .line 336
    move-result v12

    .line 337
    if-nez v12, :cond_f

    .line 338
    .line 339
    :cond_c
    invoke-interface {v10}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 340
    .line 341
    .line 342
    move-result-object v12

    .line 343
    invoke-interface {v10}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 344
    .line 345
    .line 346
    move-result-object v14

    .line 347
    invoke-interface {v10}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 348
    .line 349
    .line 350
    move-result-object v15

    .line 351
    invoke-virtual {v4, v15}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 352
    .line 353
    .line 354
    move-result v15

    .line 355
    if-eqz v15, :cond_d

    .line 356
    .line 357
    invoke-interface {v10}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 358
    .line 359
    .line 360
    move-result-object v10

    .line 361
    invoke-static {v5, v4, v10}, Lfhf;->cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    goto :goto_5

    .line 365
    :cond_d
    invoke-virtual {v8, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 366
    .line 367
    .line 368
    move-result v10

    .line 369
    if-eqz v10, :cond_e

    .line 370
    .line 371
    invoke-virtual {v11, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 372
    .line 373
    .line 374
    move-result v10

    .line 375
    if-nez v10, :cond_f

    .line 376
    .line 377
    invoke-virtual {v7, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 378
    .line 379
    .line 380
    move-result v10

    .line 381
    if-nez v10, :cond_f

    .line 382
    .line 383
    :cond_e
    new-instance v0, Ldda;

    .line 384
    .line 385
    const-string v1, "Invalid attribute for ParseTypeResource property element"

    .line 386
    .line 387
    const/16 v2, 0xca

    .line 388
    .line 389
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 390
    .line 391
    .line 392
    throw v0

    .line 393
    :cond_f
    :goto_5
    add-int/lit8 v9, v9, 0x1

    .line 394
    .line 395
    goto :goto_4

    .line 396
    :cond_10
    const/4 v9, 0x0

    .line 397
    invoke-static {v0, v5, v6, v9, v3}, Lfhf;->co(Lddi;Lddl;Lorg/w3c/dom/Node;ZLddt;)V

    .line 398
    .line 399
    .line 400
    iget-boolean v4, v5, Lddl;->h:Z

    .line 401
    .line 402
    if-eqz v4, :cond_2e

    .line 403
    .line 404
    invoke-static {v5}, Lfhf;->cl(Lddl;)V

    .line 405
    .line 406
    .line 407
    goto/16 :goto_e

    .line 408
    .line 409
    :cond_11
    const-string v0, "Collection"

    .line 410
    .line 411
    invoke-virtual {v0, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 412
    .line 413
    .line 414
    move-result v0

    .line 415
    if-eqz v0, :cond_12

    .line 416
    .line 417
    new-instance v0, Ldda;

    .line 418
    .line 419
    const-string v1, "ParseTypeCollection property element not allowed"

    .line 420
    .line 421
    const/16 v2, 0xcb

    .line 422
    .line 423
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 424
    .line 425
    .line 426
    throw v0

    .line 427
    :cond_12
    const/16 v2, 0xcb

    .line 428
    .line 429
    new-instance v0, Ldda;

    .line 430
    .line 431
    const-string v1, "ParseTypeOther property element not allowed"

    .line 432
    .line 433
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 434
    .line 435
    .line 436
    throw v0

    .line 437
    :cond_13
    const/16 v2, 0xcb

    .line 438
    .line 439
    new-instance v0, Ldda;

    .line 440
    .line 441
    const-string v1, "ParseTypeLiteral property element not allowed"

    .line 442
    .line 443
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 444
    .line 445
    .line 446
    throw v0

    .line 447
    :cond_14
    invoke-static {v0, v1, v6, v2}, Lfhf;->cm(Lddi;Lddl;Lorg/w3c/dom/Node;Z)V

    .line 448
    .line 449
    .line 450
    goto/16 :goto_e

    .line 451
    .line 452
    :cond_15
    move/from16 v18, v5

    .line 453
    .line 454
    invoke-interface {v6}, Lorg/w3c/dom/Node;->hasChildNodes()Z

    .line 455
    .line 456
    .line 457
    move-result v5

    .line 458
    if-eqz v5, :cond_2d

    .line 459
    .line 460
    const/4 v9, 0x0

    .line 461
    :goto_6
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 462
    .line 463
    .line 464
    move-result-object v5

    .line 465
    invoke-interface {v5}, Lorg/w3c/dom/NodeList;->getLength()I

    .line 466
    .line 467
    .line 468
    move-result v5

    .line 469
    if-ge v9, v5, :cond_2c

    .line 470
    .line 471
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 472
    .line 473
    .line 474
    move-result-object v5

    .line 475
    invoke-interface {v5, v9}, Lorg/w3c/dom/NodeList;->item(I)Lorg/w3c/dom/Node;

    .line 476
    .line 477
    .line 478
    move-result-object v5

    .line 479
    invoke-interface {v5}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 480
    .line 481
    .line 482
    move-result v5

    .line 483
    const/4 v7, 0x3

    .line 484
    if-eq v5, v7, :cond_2b

    .line 485
    .line 486
    if-eqz v2, :cond_16

    .line 487
    .line 488
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v5

    .line 492
    const-string v7, "iX:changes"

    .line 493
    .line 494
    invoke-virtual {v7, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 495
    .line 496
    .line 497
    move-result v5

    .line 498
    if-nez v5, :cond_2e

    .line 499
    .line 500
    :cond_16
    invoke-static {v0, v1, v6, v15, v2}, Lfhf;->ck(Lddi;Lddl;Lorg/w3c/dom/Node;Ljava/lang/String;Z)Lddl;

    .line 501
    .line 502
    .line 503
    move-result-object v5

    .line 504
    const/4 v9, 0x0

    .line 505
    :goto_7
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 506
    .line 507
    .line 508
    move-result-object v7

    .line 509
    invoke-interface {v7}, Lorg/w3c/dom/NamedNodeMap;->getLength()I

    .line 510
    .line 511
    .line 512
    move-result v7

    .line 513
    if-ge v9, v7, :cond_1b

    .line 514
    .line 515
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getAttributes()Lorg/w3c/dom/NamedNodeMap;

    .line 516
    .line 517
    .line 518
    move-result-object v7

    .line 519
    invoke-interface {v7, v9}, Lorg/w3c/dom/NamedNodeMap;->item(I)Lorg/w3c/dom/Node;

    .line 520
    .line 521
    .line 522
    move-result-object v7

    .line 523
    invoke-interface {v7}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 524
    .line 525
    .line 526
    move-result-object v10

    .line 527
    invoke-virtual {v13, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 528
    .line 529
    .line 530
    move-result v10

    .line 531
    if-nez v10, :cond_1a

    .line 532
    .line 533
    invoke-interface {v7}, Lorg/w3c/dom/Node;->getPrefix()Ljava/lang/String;

    .line 534
    .line 535
    .line 536
    move-result-object v10

    .line 537
    if-nez v10, :cond_17

    .line 538
    .line 539
    invoke-interface {v7}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 540
    .line 541
    .line 542
    move-result-object v10

    .line 543
    invoke-virtual {v13, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 544
    .line 545
    .line 546
    move-result v10

    .line 547
    if-nez v10, :cond_1a

    .line 548
    .line 549
    :cond_17
    invoke-interface {v7}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 550
    .line 551
    .line 552
    move-result-object v10

    .line 553
    invoke-interface {v7}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 554
    .line 555
    .line 556
    move-result-object v12

    .line 557
    invoke-interface {v7}, Lorg/w3c/dom/Node;->getNodeName()Ljava/lang/String;

    .line 558
    .line 559
    .line 560
    move-result-object v14

    .line 561
    invoke-virtual {v4, v14}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 562
    .line 563
    .line 564
    move-result v14

    .line 565
    if-eqz v14, :cond_18

    .line 566
    .line 567
    invoke-interface {v7}, Lorg/w3c/dom/Node;->getNodeValue()Ljava/lang/String;

    .line 568
    .line 569
    .line 570
    move-result-object v7

    .line 571
    invoke-static {v5, v4, v7}, Lfhf;->cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 572
    .line 573
    .line 574
    goto :goto_8

    .line 575
    :cond_18
    invoke-virtual {v11, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 576
    .line 577
    .line 578
    move-result v7

    .line 579
    if-eqz v7, :cond_19

    .line 580
    .line 581
    invoke-virtual {v8, v12}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 582
    .line 583
    .line 584
    move-result v7

    .line 585
    if-nez v7, :cond_1a

    .line 586
    .line 587
    :cond_19
    new-instance v0, Ldda;

    .line 588
    .line 589
    const-string v1, "Invalid attribute for resource property element"

    .line 590
    .line 591
    const/16 v2, 0xca

    .line 592
    .line 593
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 594
    .line 595
    .line 596
    throw v0

    .line 597
    :cond_1a
    :goto_8
    add-int/lit8 v9, v9, 0x1

    .line 598
    .line 599
    goto :goto_7

    .line 600
    :cond_1b
    const/4 v9, 0x0

    .line 601
    const/4 v12, 0x0

    .line 602
    :goto_9
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 603
    .line 604
    .line 605
    move-result-object v4

    .line 606
    invoke-interface {v4}, Lorg/w3c/dom/NodeList;->getLength()I

    .line 607
    .line 608
    .line 609
    move-result v4

    .line 610
    if-ge v9, v4, :cond_2a

    .line 611
    .line 612
    invoke-interface {v6}, Lorg/w3c/dom/Node;->getChildNodes()Lorg/w3c/dom/NodeList;

    .line 613
    .line 614
    .line 615
    move-result-object v4

    .line 616
    invoke-interface {v4, v9}, Lorg/w3c/dom/NodeList;->item(I)Lorg/w3c/dom/Node;

    .line 617
    .line 618
    .line 619
    move-result-object v4

    .line 620
    invoke-static {v4}, Lfhf;->aF(Lorg/w3c/dom/Node;)Z

    .line 621
    .line 622
    .line 623
    move-result v7

    .line 624
    if-nez v7, :cond_29

    .line 625
    .line 626
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getNodeType()S

    .line 627
    .line 628
    .line 629
    move-result v7

    .line 630
    const/4 v10, 0x1

    .line 631
    if-ne v7, v10, :cond_26

    .line 632
    .line 633
    if-nez v12, :cond_27

    .line 634
    .line 635
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 636
    .line 637
    .line 638
    move-result-object v7

    .line 639
    invoke-virtual {v8, v7}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 640
    .line 641
    .line 642
    move-result v7

    .line 643
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getLocalName()Ljava/lang/String;

    .line 644
    .line 645
    .line 646
    move-result-object v10

    .line 647
    const/16 v11, 0x800

    .line 648
    .line 649
    const/16 v12, 0x200

    .line 650
    .line 651
    if-eqz v7, :cond_1e

    .line 652
    .line 653
    const-string v13, "Bag"

    .line 654
    .line 655
    invoke-virtual {v13, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 656
    .line 657
    .line 658
    move-result v13

    .line 659
    if-eqz v13, :cond_1c

    .line 660
    .line 661
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 662
    .line 663
    .line 664
    move-result-object v7

    .line 665
    const/4 v13, 0x1

    .line 666
    invoke-virtual {v7, v12, v13}, Ldds;->e(IZ)V

    .line 667
    .line 668
    .line 669
    goto :goto_a

    .line 670
    :cond_1c
    const/4 v13, 0x1

    .line 671
    const-string v14, "Seq"

    .line 672
    .line 673
    invoke-virtual {v14, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 674
    .line 675
    .line 676
    move-result v14

    .line 677
    const/16 v15, 0x400

    .line 678
    .line 679
    if-eqz v14, :cond_1d

    .line 680
    .line 681
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 682
    .line 683
    .line 684
    move-result-object v7

    .line 685
    invoke-virtual {v7, v12, v13}, Ldds;->e(IZ)V

    .line 686
    .line 687
    .line 688
    invoke-virtual {v7, v15, v13}, Ldds;->e(IZ)V

    .line 689
    .line 690
    .line 691
    goto :goto_a

    .line 692
    :cond_1d
    const-string v14, "Alt"

    .line 693
    .line 694
    invoke-virtual {v14, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 695
    .line 696
    .line 697
    move-result v14

    .line 698
    if-eqz v14, :cond_1f

    .line 699
    .line 700
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 701
    .line 702
    .line 703
    move-result-object v7

    .line 704
    invoke-virtual {v7, v12, v13}, Ldds;->e(IZ)V

    .line 705
    .line 706
    .line 707
    invoke-virtual {v7, v15, v13}, Ldds;->e(IZ)V

    .line 708
    .line 709
    .line 710
    invoke-virtual {v7, v11, v13}, Ldds;->e(IZ)V

    .line 711
    .line 712
    .line 713
    goto :goto_a

    .line 714
    :cond_1e
    const/4 v13, 0x1

    .line 715
    :cond_1f
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 716
    .line 717
    .line 718
    move-result-object v14

    .line 719
    const/16 v15, 0x100

    .line 720
    .line 721
    invoke-virtual {v14, v15, v13}, Ldds;->e(IZ)V

    .line 722
    .line 723
    .line 724
    if-nez v7, :cond_21

    .line 725
    .line 726
    const-string v7, "Description"

    .line 727
    .line 728
    invoke-virtual {v7, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 729
    .line 730
    .line 731
    move-result v7

    .line 732
    if-nez v7, :cond_21

    .line 733
    .line 734
    invoke-interface {v4}, Lorg/w3c/dom/Node;->getNamespaceURI()Ljava/lang/String;

    .line 735
    .line 736
    .line 737
    move-result-object v7

    .line 738
    if-eqz v7, :cond_20

    .line 739
    .line 740
    const/16 v13, 0x3a

    .line 741
    .line 742
    invoke-static {v10, v13, v7}, La;->ct(Ljava/lang/String;BLjava/lang/String;)Ljava/lang/String;

    .line 743
    .line 744
    .line 745
    move-result-object v7

    .line 746
    const-string v10, "rdf:type"

    .line 747
    .line 748
    invoke-static {v5, v10, v7}, Lfhf;->cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V

    .line 749
    .line 750
    .line 751
    goto :goto_a

    .line 752
    :cond_20
    new-instance v0, Ldda;

    .line 753
    .line 754
    const-string v1, "All XML elements must be in a namespace"

    .line 755
    .line 756
    const/16 v10, 0xcb

    .line 757
    .line 758
    invoke-direct {v0, v1, v10}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 759
    .line 760
    .line 761
    throw v0

    .line 762
    :cond_21
    :goto_a
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 763
    .line 764
    .line 765
    move-result-object v7

    .line 766
    invoke-virtual {v7, v12}, Ldds;->g(I)Z

    .line 767
    .line 768
    .line 769
    move-result v7

    .line 770
    if-eqz v7, :cond_22

    .line 771
    .line 772
    iget-object v7, v3, Lddt;->b:Ljava/util/Map;

    .line 773
    .line 774
    invoke-static {v7}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 775
    .line 776
    .line 777
    move-result-object v7

    .line 778
    iget-object v12, v5, Lddl;->a:Ljava/lang/String;

    .line 779
    .line 780
    invoke-interface {v7, v12}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 781
    .line 782
    .line 783
    move-result-object v7

    .line 784
    check-cast v7, Ljava/lang/Integer;

    .line 785
    .line 786
    if-eqz v7, :cond_22

    .line 787
    .line 788
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 789
    .line 790
    .line 791
    move-result-object v12

    .line 792
    invoke-virtual {v7}, Ljava/lang/Integer;->intValue()I

    .line 793
    .line 794
    .line 795
    move-result v7

    .line 796
    iput v7, v12, Lddu;->b:I

    .line 797
    .line 798
    :cond_22
    const/4 v14, 0x0

    .line 799
    invoke-static {v0, v5, v4, v14, v3}, Lfhf;->aE(Lddi;Lddl;Lorg/w3c/dom/Node;ZLddt;)V

    .line 800
    .line 801
    .line 802
    iget-boolean v4, v5, Lddl;->h:Z

    .line 803
    .line 804
    if-eqz v4, :cond_23

    .line 805
    .line 806
    invoke-static {v5}, Lfhf;->cl(Lddl;)V

    .line 807
    .line 808
    .line 809
    const/4 v12, 0x1

    .line 810
    goto :goto_d

    .line 811
    :cond_23
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 812
    .line 813
    .line 814
    move-result-object v4

    .line 815
    invoke-virtual {v4, v11}, Ldds;->g(I)Z

    .line 816
    .line 817
    .line 818
    move-result v4

    .line 819
    if-eqz v4, :cond_25

    .line 820
    .line 821
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 822
    .line 823
    .line 824
    move-result-object v4

    .line 825
    invoke-virtual {v4, v11}, Ldds;->g(I)Z

    .line 826
    .line 827
    .line 828
    move-result v4

    .line 829
    if-eqz v4, :cond_25

    .line 830
    .line 831
    invoke-virtual {v5}, Lddl;->s()Z

    .line 832
    .line 833
    .line 834
    move-result v4

    .line 835
    if-eqz v4, :cond_25

    .line 836
    .line 837
    invoke-virtual {v5}, Lddl;->h()Ljava/util/Iterator;

    .line 838
    .line 839
    .line 840
    move-result-object v4

    .line 841
    :goto_b
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 842
    .line 843
    .line 844
    move-result v7

    .line 845
    if-eqz v7, :cond_25

    .line 846
    .line 847
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 848
    .line 849
    .line 850
    move-result-object v7

    .line 851
    check-cast v7, Lddl;

    .line 852
    .line 853
    invoke-virtual {v7}, Lddl;->g()Lddu;

    .line 854
    .line 855
    .line 856
    move-result-object v7

    .line 857
    const/16 v11, 0x40

    .line 858
    .line 859
    invoke-virtual {v7, v11}, Ldds;->g(I)Z

    .line 860
    .line 861
    .line 862
    move-result v7

    .line 863
    if-eqz v7, :cond_24

    .line 864
    .line 865
    invoke-virtual {v5}, Lddl;->g()Lddu;

    .line 866
    .line 867
    .line 868
    move-result-object v4

    .line 869
    const/16 v7, 0x1000

    .line 870
    .line 871
    const/4 v11, 0x1

    .line 872
    invoke-virtual {v4, v7, v11}, Ldds;->e(IZ)V

    .line 873
    .line 874
    .line 875
    invoke-static {v5}, Lfhf;->aD(Lddl;)V

    .line 876
    .line 877
    .line 878
    goto :goto_c

    .line 879
    :cond_24
    goto :goto_b

    .line 880
    :cond_25
    const/4 v11, 0x1

    .line 881
    :goto_c
    move v12, v11

    .line 882
    goto :goto_d

    .line 883
    :cond_26
    if-eqz v12, :cond_28

    .line 884
    .line 885
    :cond_27
    new-instance v0, Ldda;

    .line 886
    .line 887
    const-string v1, "Invalid child of resource property element"

    .line 888
    .line 889
    const/16 v4, 0xca

    .line 890
    .line 891
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 892
    .line 893
    .line 894
    throw v0

    .line 895
    :cond_28
    const/16 v4, 0xca

    .line 896
    .line 897
    new-instance v0, Ldda;

    .line 898
    .line 899
    const-string v1, "Children of resource property element must be XML elements"

    .line 900
    .line 901
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 902
    .line 903
    .line 904
    throw v0

    .line 905
    :cond_29
    :goto_d
    add-int/lit8 v9, v9, 0x1

    .line 906
    .line 907
    goto/16 :goto_9

    .line 908
    .line 909
    :cond_2a
    const/16 v4, 0xca

    .line 910
    .line 911
    if-nez v12, :cond_2e

    .line 912
    .line 913
    new-instance v0, Ldda;

    .line 914
    .line 915
    const-string v1, "Missing child of resource property element"

    .line 916
    .line 917
    invoke-direct {v0, v1, v4}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 918
    .line 919
    .line 920
    throw v0

    .line 921
    :cond_2b
    add-int/lit8 v9, v9, 0x1

    .line 922
    .line 923
    goto/16 :goto_6

    .line 924
    .line 925
    :cond_2c
    invoke-static {v0, v1, v6, v2}, Lfhf;->cn(Lddi;Lddl;Lorg/w3c/dom/Node;Z)V

    .line 926
    .line 927
    .line 928
    goto :goto_e

    .line 929
    :cond_2d
    invoke-static {v0, v1, v6, v2}, Lfhf;->cm(Lddi;Lddl;Lorg/w3c/dom/Node;Z)V

    .line 930
    .line 931
    .line 932
    :cond_2e
    :goto_e
    add-int/lit8 v5, v18, 0x1

    .line 933
    .line 934
    goto/16 :goto_0

    .line 935
    .line 936
    :cond_2f
    new-instance v0, Ldda;

    .line 937
    .line 938
    const-string v1, "Invalid property element name"

    .line 939
    .line 940
    const/16 v2, 0xca

    .line 941
    .line 942
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 943
    .line 944
    .line 945
    throw v0

    .line 946
    :cond_30
    const/16 v2, 0xca

    .line 947
    .line 948
    new-instance v0, Ldda;

    .line 949
    .line 950
    const-string v1, "Expected property element node not found"

    .line 951
    .line 952
    invoke-direct {v0, v1, v2}, Ldda;-><init>(Ljava/lang/String;I)V

    .line 953
    .line 954
    .line 955
    throw v0

    .line 956
    :cond_31
    return-void
.end method

.method private static cp(Lddl;Ljava/lang/String;Ljava/lang/String;)V
    .locals 2

    .line 1
    const-string v0, "xml:lang"

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    new-instance v1, Lddl;

    .line 8
    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-static {p2}, Lddg;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 12
    .line 13
    .line 14
    move-result-object p2

    .line 15
    :cond_0
    const/4 v0, 0x0

    .line 16
    invoke-direct {v1, p1, p2, v0}, Lddl;-><init>(Ljava/lang/String;Ljava/lang/String;Lddu;)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p0, v1}, Lddl;->l(Lddl;)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method private static cq(Landroid/view/View;I[II)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    check-cast p0, Landroid/widget/TextView;

    .line 6
    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    invoke-virtual {p0}, Landroid/widget/TextView;->getCurrentTextColor()I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    aput p0, p2, p3

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public static d(I)I
    .locals 1

    .line 1
    if-ltz p0, :cond_0

    .line 2
    .line 3
    const/16 v0, 0xf

    .line 4
    .line 5
    if-gt p0, v0, :cond_0

    .line 6
    .line 7
    add-int/lit8 p0, p0, 0x1

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    packed-switch p0, :pswitch_data_0

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :pswitch_0
    const/16 p0, 0x14

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :pswitch_1
    const/16 p0, 0x13

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    const/16 p0, 0x12

    .line 22
    .line 23
    :goto_0
    return p0

    .line 24
    nop

    .line 25
    :pswitch_data_0
    .packed-switch 0x11
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static e(I)I
    .locals 2

    .line 1
    const/4 v0, 0x5

    .line 2
    const/4 v1, 0x1

    .line 3
    if-lt p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x11

    .line 6
    .line 7
    if-gt p0, v0, :cond_0

    .line 8
    .line 9
    add-int/2addr v1, p0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    if-eqz p0, :cond_3

    .line 12
    .line 13
    if-eq p0, v1, :cond_2

    .line 14
    .line 15
    const/4 v0, 0x3

    .line 16
    if-eq p0, v0, :cond_1

    .line 17
    .line 18
    const/4 v1, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_1
    const/4 v1, 0x4

    .line 21
    goto :goto_0

    .line 22
    :cond_2
    const/4 v1, 0x2

    .line 23
    :cond_3
    :goto_0
    return v1
.end method

.method public static f(IIJIIII)V
    .locals 8

    .line 1
    sget-object v0, Lesn;->a:Lesm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    :try_start_0
    iget-object v1, v0, Lesm;->d:Ljava/lang/reflect/Method;

    .line 6
    .line 7
    iget-object v2, v0, Lesm;->b:Ljava/lang/Class;

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    invoke-virtual {v1, v2, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    if-eqz v1, :cond_0

    .line 15
    .line 16
    iget-object v2, v0, Lesm;->e:Ljava/lang/reflect/Method;

    .line 17
    .line 18
    const v4, 0x336b8

    .line 19
    .line 20
    .line 21
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 22
    .line 23
    .line 24
    move-result-object v4

    .line 25
    const/4 v5, 0x1

    .line 26
    new-array v6, v5, [Ljava/lang/Object;

    .line 27
    .line 28
    const/4 v7, 0x0

    .line 29
    aput-object v4, v6, v7

    .line 30
    .line 31
    invoke-virtual {v2, v1, v6}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iget-object v2, v0, Lesm;->f:Ljava/lang/reflect/Method;

    .line 35
    .line 36
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    new-array v4, v5, [Ljava/lang/Object;

    .line 41
    .line 42
    aput-object p0, v4, v7

    .line 43
    .line 44
    invoke-virtual {v2, v1, v4}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    new-array p1, v5, [Ljava/lang/Object;

    .line 52
    .line 53
    aput-object p0, p1, v7

    .line 54
    .line 55
    invoke-virtual {v2, v1, p1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 56
    .line 57
    .line 58
    iget-object p0, v0, Lesm;->g:Ljava/lang/reflect/Method;

    .line 59
    .line 60
    invoke-static {p2, p3}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 61
    .line 62
    .line 63
    move-result-object p1

    .line 64
    new-array p2, v5, [Ljava/lang/Object;

    .line 65
    .line 66
    aput-object p1, p2, v7

    .line 67
    .line 68
    invoke-virtual {p0, v1, p2}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 69
    .line 70
    .line 71
    invoke-static {p4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 72
    .line 73
    .line 74
    move-result-object p0

    .line 75
    new-array p1, v5, [Ljava/lang/Object;

    .line 76
    .line 77
    aput-object p0, p1, v7

    .line 78
    .line 79
    invoke-virtual {v2, v1, p1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    invoke-static {p5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    new-array p1, v5, [Ljava/lang/Object;

    .line 87
    .line 88
    aput-object p0, p1, v7

    .line 89
    .line 90
    invoke-virtual {v2, v1, p1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 91
    .line 92
    .line 93
    invoke-static {p6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 94
    .line 95
    .line 96
    move-result-object p0

    .line 97
    new-array p1, v5, [Ljava/lang/Object;

    .line 98
    .line 99
    aput-object p0, p1, v7

    .line 100
    .line 101
    invoke-virtual {v2, v1, p1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 102
    .line 103
    .line 104
    invoke-static {p7}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    new-array p1, v5, [Ljava/lang/Object;

    .line 109
    .line 110
    aput-object p0, p1, v7

    .line 111
    .line 112
    invoke-virtual {v2, v1, p1}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    iget-object p0, v0, Lesm;->h:Ljava/lang/reflect/Method;

    .line 116
    .line 117
    invoke-virtual {p0, v1, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    iget-object p0, v0, Lesm;->i:Ljava/lang/reflect/Method;

    .line 121
    .line 122
    invoke-virtual {p0, v1, v3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;

    .line 123
    .line 124
    .line 125
    move-result-object p0

    .line 126
    if-eqz p0, :cond_0

    .line 127
    .line 128
    iget-object p1, v0, Lesm;->c:Ljava/lang/reflect/Method;

    .line 129
    .line 130
    iget-object p2, v0, Lesm;->a:Ljava/lang/Class;

    .line 131
    .line 132
    new-array p3, v5, [Ljava/lang/Object;

    .line 133
    .line 134
    aput-object p0, p3, v7

    .line 135
    .line 136
    invoke-virtual {p1, p2, p3}, Ljava/lang/reflect/Method;->invoke(Ljava/lang/Object;[Ljava/lang/Object;)Ljava/lang/Object;
    :try_end_0
    .catch Ljava/lang/ReflectiveOperationException; {:try_start_0 .. :try_end_0} :catch_0

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :catch_0
    move-exception p0

    .line 141
    const-string p1, "StatsLogReflector"

    .line 142
    .line 143
    const-string p2, "Failed to write stats reflectively. Telemetry is disabled."

    .line 144
    .line 145
    invoke-static {p1, p2, p0}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;Ljava/lang/Throwable;)I

    .line 146
    .line 147
    .line 148
    :cond_0
    :goto_0
    return-void
.end method

.method public static g(IIILj$/time/Duration;ZII)V
    .locals 8

    .line 1
    invoke-static {p2}, La;->an(I)I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-static {p5}, La;->aq(I)I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    invoke-virtual {p3}, Lj$/time/Duration;->toMillis()J

    .line 10
    .line 11
    .line 12
    move-result-wide p2

    .line 13
    invoke-static {p2, p3}, Lesi;->a(J)J

    .line 14
    .line 15
    .line 16
    move-result-wide v2

    .line 17
    const/4 p2, 0x1

    .line 18
    if-eq p2, p4, :cond_0

    .line 19
    .line 20
    const/4 p2, 0x4

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 p2, 0x3

    .line 23
    :goto_0
    add-int/lit8 v4, p0, -0x2

    .line 24
    .line 25
    invoke-static {p2}, La;->ap(I)I

    .line 26
    .line 27
    .line 28
    move-result v6

    .line 29
    move v5, p1

    .line 30
    move v7, p6

    .line 31
    invoke-static/range {v0 .. v7}, Lfhf;->f(IIJIIII)V

    .line 32
    .line 33
    .line 34
    return-void
.end method

.method public static h(Lj$/time/Duration;II)V
    .locals 9

    .line 1
    const/4 v0, 0x3

    .line 2
    invoke-static {v0}, La;->an(I)I

    .line 3
    .line 4
    .line 5
    move-result v1

    .line 6
    invoke-static {p1}, La;->aq(I)I

    .line 7
    .line 8
    .line 9
    move-result v2

    .line 10
    invoke-virtual {p0}, Lj$/time/Duration;->toMillis()J

    .line 11
    .line 12
    .line 13
    move-result-wide v3

    .line 14
    invoke-static {v3, v4}, Lesi;->a(J)J

    .line 15
    .line 16
    .line 17
    move-result-wide v3

    .line 18
    const/4 p0, 0x5

    .line 19
    if-ne p1, p0, :cond_0

    .line 20
    .line 21
    const/4 v0, 0x4

    .line 22
    :cond_0
    const/4 v6, 0x0

    .line 23
    invoke-static {v0}, La;->ap(I)I

    .line 24
    .line 25
    .line 26
    move-result v7

    .line 27
    const/4 v5, 0x0

    .line 28
    move v8, p2

    .line 29
    invoke-static/range {v1 .. v8}, Lfhf;->f(IIJIIII)V

    .line 30
    .line 31
    .line 32
    return-void
.end method

.method public static i(Lfuw;Ljava/lang/String;Lacxw;)Z
    .locals 3

    .line 1
    const-string v0, "<this>"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "word"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    iget-object v0, p0, Lfuw;->b:Ljava/lang/String;

    .line 12
    .line 13
    invoke-interface {p2, v0, p1}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Ljava/lang/Boolean;

    .line 18
    .line 19
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    const/4 v1, 0x1

    .line 24
    if-nez v0, :cond_2

    .line 25
    .line 26
    iget-object p0, p0, Lfuw;->d:Ljava/util/List;

    .line 27
    .line 28
    instance-of v0, p0, Ljava/util/Collection;

    .line 29
    .line 30
    const/4 v2, 0x0

    .line 31
    if-eqz v0, :cond_0

    .line 32
    .line 33
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-nez v0, :cond_1

    .line 38
    .line 39
    :cond_0
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_1

    .line 48
    .line 49
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Lfwq;

    .line 54
    .line 55
    iget-object v0, v0, Lfwq;->a:Ljava/lang/String;

    .line 56
    .line 57
    invoke-interface {p2, v0, p1}, Lacxw;->a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Ljava/lang/Boolean;

    .line 62
    .line 63
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-nez v0, :cond_2

    .line 68
    .line 69
    goto :goto_0

    .line 70
    :cond_1
    move v1, v2

    .line 71
    :cond_2
    return v1
.end method

.method public static j(Lj$/time/Instant;Ljava/lang/String;I)Ljava/lang/String;
    .locals 3

    .line 1
    sget-object v0, Lfqz;->a:Lfqz;

    .line 2
    .line 3
    new-instance v0, Lfqy;

    .line 4
    .line 5
    invoke-direct {v0}, Lfqy;-><init>()V

    .line 6
    .line 7
    .line 8
    invoke-virtual {p0}, Lj$/time/Instant;->toEpochMilli()J

    .line 9
    .line 10
    .line 11
    move-result-wide v1

    .line 12
    iput-wide v1, v0, Lfqy;->a:J

    .line 13
    .line 14
    iput-object p0, v0, Lfqy;->b:Lj$/time/Instant;

    .line 15
    .line 16
    const-string p0, "\'"

    .line 17
    .line 18
    const-string v1, "\'\'"

    .line 19
    .line 20
    invoke-virtual {p1, p0, v1}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {v0, p0}, Lfqy;->f(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0, p2}, Lfqy;->d(I)V

    .line 28
    .line 29
    .line 30
    new-instance p0, Lfqz;

    .line 31
    .line 32
    invoke-direct {p0, v0}, Lfqz;-><init>(Lfqy;)V

    .line 33
    .line 34
    .line 35
    sget-object p1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 36
    .line 37
    iget-wide v0, p0, Lfqz;->d:J

    .line 38
    .line 39
    invoke-static {v0, v1}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    const/16 v0, 0xd

    .line 44
    .line 45
    new-array v0, v0, [Ljava/lang/Object;

    .line 46
    .line 47
    const/4 v1, 0x7

    .line 48
    aput-object p2, v0, v1

    .line 49
    .line 50
    invoke-virtual {p0}, Lfqz;->i()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p2

    .line 54
    const/16 v1, 0x8

    .line 55
    .line 56
    aput-object p2, v0, v1

    .line 57
    .line 58
    iget-object p2, p0, Lfqz;->e:Lj$/time/Instant;

    .line 59
    .line 60
    invoke-virtual {p2}, Lj$/time/Instant;->toEpochMilli()J

    .line 61
    .line 62
    .line 63
    move-result-wide v1

    .line 64
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 65
    .line 66
    .line 67
    move-result-object p2

    .line 68
    const/16 v1, 0x9

    .line 69
    .line 70
    aput-object p2, v0, v1

    .line 71
    .line 72
    invoke-virtual {p0}, Lfqz;->e()I

    .line 73
    .line 74
    .line 75
    move-result p2

    .line 76
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 77
    .line 78
    .line 79
    move-result-object p2

    .line 80
    const/16 v1, 0xa

    .line 81
    .line 82
    aput-object p2, v0, v1

    .line 83
    .line 84
    invoke-virtual {p0}, Lfqz;->d()I

    .line 85
    .line 86
    .line 87
    move-result p2

    .line 88
    invoke-static {p2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 89
    .line 90
    .line 91
    move-result-object p2

    .line 92
    const/16 v1, 0xb

    .line 93
    .line 94
    aput-object p2, v0, v1

    .line 95
    .line 96
    invoke-virtual {p0}, Lfqz;->j()Ljava/lang/String;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    const-string p2, "clips"

    .line 101
    .line 102
    const/4 v1, 0x0

    .line 103
    aput-object p2, v0, v1

    .line 104
    .line 105
    const-string p2, "_id"

    .line 106
    .line 107
    const/4 v1, 0x1

    .line 108
    aput-object p2, v0, v1

    .line 109
    .line 110
    const-string p2, "text"

    .line 111
    .line 112
    const/4 v1, 0x2

    .line 113
    aput-object p2, v0, v1

    .line 114
    .line 115
    const-string p2, "timestamp"

    .line 116
    .line 117
    const/4 v1, 0x3

    .line 118
    aput-object p2, v0, v1

    .line 119
    .line 120
    const-string p2, "item_type"

    .line 121
    .line 122
    const/4 v1, 0x4

    .line 123
    aput-object p2, v0, v1

    .line 124
    .line 125
    const-string p2, "entity_type"

    .line 126
    .line 127
    const/4 v1, 0x5

    .line 128
    aput-object p2, v0, v1

    .line 129
    .line 130
    const-string p2, "uri"

    .line 131
    .line 132
    const/4 v1, 0x6

    .line 133
    aput-object p2, v0, v1

    .line 134
    .line 135
    const/16 p2, 0xc

    .line 136
    .line 137
    aput-object p0, v0, p2

    .line 138
    .line 139
    const-string p0, "insert or replace into %s (%s, %s, %s, %s, %s, %s) values (%d, \'%s\', %d, %d, %d, \'%s\')"

    .line 140
    .line 141
    invoke-static {p1, p0, v0}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    return-object p0
.end method

.method public static k()Ljava/lang/String;
    .locals 8

    .line 1
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 2
    .line 3
    const/16 v1, 0x16

    .line 4
    .line 5
    new-array v1, v1, [Ljava/lang/Object;

    .line 6
    .line 7
    const-string v2, "clips"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    aput-object v2, v1, v3

    .line 11
    .line 12
    const-string v2, "_id"

    .line 13
    .line 14
    const/4 v3, 0x1

    .line 15
    aput-object v2, v1, v3

    .line 16
    .line 17
    const/4 v2, 0x2

    .line 18
    const-string v3, "integer"

    .line 19
    .line 20
    aput-object v3, v1, v2

    .line 21
    .line 22
    const/4 v2, 0x3

    .line 23
    const-string v4, "text"

    .line 24
    .line 25
    aput-object v4, v1, v2

    .line 26
    .line 27
    const/4 v2, 0x4

    .line 28
    aput-object v4, v1, v2

    .line 29
    .line 30
    const/4 v2, 0x5

    .line 31
    const-string v5, "html_text"

    .line 32
    .line 33
    aput-object v5, v1, v2

    .line 34
    .line 35
    const/4 v2, 0x6

    .line 36
    aput-object v4, v1, v2

    .line 37
    .line 38
    const-string v2, "item_type"

    .line 39
    .line 40
    const/4 v6, 0x7

    .line 41
    aput-object v2, v1, v6

    .line 42
    .line 43
    const/16 v2, 0x8

    .line 44
    .line 45
    aput-object v3, v1, v2

    .line 46
    .line 47
    const-string v2, "entity_type"

    .line 48
    .line 49
    const/16 v6, 0x9

    .line 50
    .line 51
    aput-object v2, v1, v6

    .line 52
    .line 53
    const/16 v2, 0xa

    .line 54
    .line 55
    aput-object v3, v1, v2

    .line 56
    .line 57
    const-string v2, "timestamp"

    .line 58
    .line 59
    const/16 v6, 0xb

    .line 60
    .line 61
    aput-object v2, v1, v6

    .line 62
    .line 63
    const/16 v2, 0xc

    .line 64
    .line 65
    aput-object v3, v1, v2

    .line 66
    .line 67
    const-string v2, "sensitive"

    .line 68
    .line 69
    const/16 v6, 0xd

    .line 70
    .line 71
    aput-object v2, v1, v6

    .line 72
    .line 73
    const-string v2, "bool"

    .line 74
    .line 75
    const/16 v6, 0xe

    .line 76
    .line 77
    aput-object v2, v1, v6

    .line 78
    .line 79
    const/16 v2, 0xf

    .line 80
    .line 81
    const-string v6, "uri"

    .line 82
    .line 83
    aput-object v6, v1, v2

    .line 84
    .line 85
    const/16 v2, 0x10

    .line 86
    .line 87
    aput-object v4, v1, v2

    .line 88
    .line 89
    const-string v2, "group_id"

    .line 90
    .line 91
    const/16 v7, 0x11

    .line 92
    .line 93
    aput-object v2, v1, v7

    .line 94
    .line 95
    const/16 v2, 0x12

    .line 96
    .line 97
    aput-object v3, v1, v2

    .line 98
    .line 99
    const/16 v2, 0x13

    .line 100
    .line 101
    aput-object v4, v1, v2

    .line 102
    .line 103
    const/16 v2, 0x14

    .line 104
    .line 105
    aput-object v5, v1, v2

    .line 106
    .line 107
    const/16 v2, 0x15

    .line 108
    .line 109
    aput-object v6, v1, v2

    .line 110
    .line 111
    const-string v2, "create table if not exists %s (%s %s primary key NOT NULL, %s %s, %s %s, %s %s NOT NULL, %s %s NOT NULL, %s %s, %s %s, %s %s, %s %s, UNIQUE(%s, %s, %s) ON CONFLICT REPLACE)"

    .line 112
    .line 113
    invoke-static {v0, v2, v1}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object v0

    .line 117
    return-object v0
.end method

.method public static l(Landroid/view/View;F)Lflw;
    .locals 17

    .line 1
    invoke-static/range {p0 .. p1}, Lfhf;->m(Landroid/view/View;F)Lflw;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lfme;->a:[F

    .line 6
    .line 7
    invoke-virtual/range {p0 .. p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget v1, v1, Landroid/util/DisplayMetrics;->density:F

    .line 20
    .line 21
    invoke-virtual/range {p0 .. p0}, Landroid/view/View;->getHeight()I

    .line 22
    .line 23
    .line 24
    move-result v2

    .line 25
    int-to-float v2, v2

    .line 26
    iget-object v3, v0, Lflw;->a:Lowb;

    .line 27
    .line 28
    const-wide/16 v4, 0x14d

    .line 29
    .line 30
    if-eqz v3, :cond_0

    .line 31
    .line 32
    const/high16 v6, 0x40a00000    # 5.0f

    .line 33
    .line 34
    mul-float/2addr v1, v6

    .line 35
    move-object/from16 v6, p0

    .line 36
    .line 37
    invoke-static {v1, v6, v4, v5}, Lfme;->d(FLandroid/view/View;J)Lwyx;

    .line 38
    .line 39
    .line 40
    move-result-object v1

    .line 41
    invoke-virtual {v3, v1}, Lowb;->a(Ljava/util/List;)V

    .line 42
    .line 43
    .line 44
    :cond_0
    iget-object v1, v0, Lflw;->f:Lfmb;

    .line 45
    .line 46
    invoke-static {}, Lfme;->b()F

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    const-wide/16 v6, 0x0

    .line 51
    .line 52
    invoke-virtual {v1, v3, v6, v7}, Lfmb;->c(FJ)V

    .line 53
    .line 54
    .line 55
    iget-object v3, v0, Lflw;->b:Lowb;

    .line 56
    .line 57
    const/high16 v8, 0x40400000    # 3.0f

    .line 58
    .line 59
    div-float v8, v2, v8

    .line 60
    .line 61
    invoke-static {v8, v2, v4, v5}, Lfme;->e(FFJ)Lwyx;

    .line 62
    .line 63
    .line 64
    move-result-object v8

    .line 65
    invoke-virtual {v3, v8}, Lowb;->a(Ljava/util/List;)V

    .line 66
    .line 67
    .line 68
    iget-object v3, v0, Lflw;->c:Lowb;

    .line 69
    .line 70
    if-eqz v3, :cond_1

    .line 71
    .line 72
    const/high16 v8, 0x40c00000    # 6.0f

    .line 73
    .line 74
    div-float v8, v2, v8

    .line 75
    .line 76
    invoke-static {v8, v2, v4, v5}, Lfme;->e(FFJ)Lwyx;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-virtual {v3, v2}, Lowb;->a(Ljava/util/List;)V

    .line 81
    .line 82
    .line 83
    :cond_1
    iget-object v2, v0, Lflw;->d:Lowb;

    .line 84
    .line 85
    const/4 v8, 0x0

    .line 86
    const/4 v9, 0x0

    .line 87
    if-eqz v2, :cond_7

    .line 88
    .line 89
    invoke-static {}, Lfme;->a()F

    .line 90
    .line 91
    .line 92
    move-result v10

    .line 93
    const-wide/16 v11, 0xa6

    .line 94
    .line 95
    invoke-static {v10, v11, v12}, Lfme;->c(FJ)Lwyx;

    .line 96
    .line 97
    .line 98
    move-result-object v10

    .line 99
    invoke-virtual {v2, v10}, Lowb;->a(Ljava/util/List;)V

    .line 100
    .line 101
    .line 102
    invoke-static {v8, v4, v5}, Lfme;->c(FJ)Lwyx;

    .line 103
    .line 104
    .line 105
    move-result-object v4

    .line 106
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 107
    .line 108
    .line 109
    move-result-object v5

    .line 110
    invoke-virtual {v5}, Lj$/time/Instant;->toEpochMilli()J

    .line 111
    .line 112
    .line 113
    move-result-wide v13

    .line 114
    invoke-virtual {v4, v9}, Lwyx;->E(I)Lxfp;

    .line 115
    .line 116
    .line 117
    move-result-object v4

    .line 118
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 119
    .line 120
    .line 121
    move-result v5

    .line 122
    if-eqz v5, :cond_7

    .line 123
    .line 124
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 125
    .line 126
    .line 127
    move-result-object v5

    .line 128
    check-cast v5, Lylb;

    .line 129
    .line 130
    iget-object v11, v5, Lylb;->a:Ljava/lang/Object;

    .line 131
    .line 132
    invoke-interface {v11}, Lwma;->a()Ljava/lang/String;

    .line 133
    .line 134
    .line 135
    move-result-object v10

    .line 136
    iget-object v12, v2, Lowb;->h:Ljava/util/Map;

    .line 137
    .line 138
    invoke-interface {v12, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    move-result-object v15

    .line 142
    check-cast v15, Lowc;

    .line 143
    .line 144
    move-object/from16 p1, v4

    .line 145
    .line 146
    if-eqz v15, :cond_2

    .line 147
    .line 148
    iget-wide v3, v15, Lowc;->c:J

    .line 149
    .line 150
    sub-long v3, v13, v3

    .line 151
    .line 152
    iget-wide v6, v15, Lowc;->d:J

    .line 153
    .line 154
    cmp-long v3, v3, v6

    .line 155
    .line 156
    if-lez v3, :cond_2

    .line 157
    .line 158
    const/4 v3, 0x1

    .line 159
    goto :goto_1

    .line 160
    :cond_2
    move v3, v9

    .line 161
    :goto_1
    if-eqz v15, :cond_5

    .line 162
    .line 163
    if-eqz v3, :cond_3

    .line 164
    .line 165
    invoke-virtual {v15, v13, v14}, Lowc;->a(J)Ljava/lang/Object;

    .line 166
    .line 167
    .line 168
    move-result-object v3

    .line 169
    goto :goto_3

    .line 170
    :cond_3
    iget-object v3, v5, Lylb;->b:Ljava/lang/Object;

    .line 171
    .line 172
    new-instance v4, Ljava/util/ArrayList;

    .line 173
    .line 174
    const/16 v5, 0xa

    .line 175
    .line 176
    invoke-static {v3, v5}, Lzws;->aw(Ljava/lang/Iterable;I)I

    .line 177
    .line 178
    .line 179
    move-result v5

    .line 180
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 181
    .line 182
    .line 183
    check-cast v3, Lwyx;

    .line 184
    .line 185
    invoke-virtual {v3, v9}, Lwyx;->E(I)Lxfp;

    .line 186
    .line 187
    .line 188
    move-result-object v3

    .line 189
    :goto_2
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 190
    .line 191
    .line 192
    move-result v5

    .line 193
    if-eqz v5, :cond_4

    .line 194
    .line 195
    iget-wide v5, v15, Lowc;->d:J

    .line 196
    .line 197
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v7

    .line 201
    check-cast v7, Lowg;

    .line 202
    .line 203
    new-instance v11, Lowg;

    .line 204
    .line 205
    iget-object v9, v7, Lowg;->a:Ljava/lang/Object;

    .line 206
    .line 207
    move-object/from16 v16, v9

    .line 208
    .line 209
    iget-wide v8, v7, Lowg;->b:J

    .line 210
    .line 211
    add-long/2addr v8, v5

    .line 212
    iget-object v5, v7, Lowg;->c:Lbax;

    .line 213
    .line 214
    move-object/from16 v6, v16

    .line 215
    .line 216
    invoke-direct {v11, v6, v8, v9, v5}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 217
    .line 218
    .line 219
    invoke-interface {v4, v11}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 220
    .line 221
    .line 222
    goto :goto_2

    .line 223
    :cond_4
    iget-object v3, v15, Lowc;->b:Ljava/util/List;

    .line 224
    .line 225
    invoke-static {v3, v4}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 226
    .line 227
    .line 228
    move-result-object v5

    .line 229
    invoke-static {v5}, Lzws;->aQ(Ljava/util/List;)Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v3

    .line 233
    check-cast v3, Lowg;

    .line 234
    .line 235
    iget-wide v8, v3, Lowg;->b:J

    .line 236
    .line 237
    new-instance v3, Lowc;

    .line 238
    .line 239
    iget-object v4, v15, Lowc;->a:Lwma;

    .line 240
    .line 241
    iget-wide v6, v15, Lowc;->c:J

    .line 242
    .line 243
    invoke-direct/range {v3 .. v9}, Lowc;-><init>(Lwma;Ljava/util/List;JJ)V

    .line 244
    .line 245
    .line 246
    invoke-interface {v12, v10, v3}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 247
    .line 248
    .line 249
    goto :goto_4

    .line 250
    :cond_5
    iget-object v3, v2, Lowb;->i:Ljava/util/Map;

    .line 251
    .line 252
    invoke-interface {v3, v10}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 253
    .line 254
    .line 255
    move-result-object v3

    .line 256
    if-eqz v3, :cond_6

    .line 257
    .line 258
    check-cast v3, Lylb;

    .line 259
    .line 260
    iget-object v3, v3, Lylb;->b:Ljava/lang/Object;

    .line 261
    .line 262
    :goto_3
    new-instance v4, Lowg;

    .line 263
    .line 264
    const/4 v6, 0x0

    .line 265
    const-wide/16 v7, 0x0

    .line 266
    .line 267
    invoke-direct {v4, v3, v7, v8, v6}, Lowg;-><init>(Ljava/lang/Object;JLbax;)V

    .line 268
    .line 269
    .line 270
    invoke-static {v4}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 271
    .line 272
    .line 273
    move-result-object v3

    .line 274
    iget-object v4, v5, Lylb;->b:Ljava/lang/Object;

    .line 275
    .line 276
    invoke-static {v3, v4}, Lzws;->aW(Ljava/util/Collection;Ljava/lang/Iterable;)Ljava/util/List;

    .line 277
    .line 278
    .line 279
    move-result-object v3

    .line 280
    invoke-static {v3}, Lzws;->aQ(Ljava/util/List;)Ljava/lang/Object;

    .line 281
    .line 282
    .line 283
    move-result-object v4

    .line 284
    check-cast v4, Lowg;

    .line 285
    .line 286
    iget-wide v4, v4, Lowg;->b:J

    .line 287
    .line 288
    move-object v6, v10

    .line 289
    new-instance v10, Lowc;

    .line 290
    .line 291
    const-string v9, "null cannot be cast to non-null type com.google.android.shaderlib.energyeffects.shader.Uniform<kotlin.Any?>"

    .line 292
    .line 293
    invoke-static {v11, v9}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 294
    .line 295
    .line 296
    move-object v15, v12

    .line 297
    move-object v12, v3

    .line 298
    move-object v3, v15

    .line 299
    move-wide v15, v4

    .line 300
    invoke-direct/range {v10 .. v16}, Lowc;-><init>(Lwma;Ljava/util/List;JJ)V

    .line 301
    .line 302
    .line 303
    invoke-interface {v3, v6, v10}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 304
    .line 305
    .line 306
    :goto_4
    move-object/from16 v4, p1

    .line 307
    .line 308
    const/4 v8, 0x0

    .line 309
    const/4 v9, 0x0

    .line 310
    goto/16 :goto_0

    .line 311
    .line 312
    :cond_6
    move-object v6, v10

    .line 313
    new-instance v0, Ljava/lang/StringBuilder;

    .line 314
    .line 315
    const-string v1, "Uniform with key "

    .line 316
    .line 317
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    invoke-virtual {v0, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 321
    .line 322
    .line 323
    const-string v1, " not found in uniformMap"

    .line 324
    .line 325
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 326
    .line 327
    .line 328
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 329
    .line 330
    .line 331
    move-result-object v0

    .line 332
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 333
    .line 334
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 335
    .line 336
    .line 337
    throw v1

    .line 338
    :cond_7
    move v2, v8

    .line 339
    invoke-virtual {v1, v2}, Lfmb;->d(F)V

    .line 340
    .line 341
    .line 342
    const-string v2, "in_noiseRatio"

    .line 343
    .line 344
    const v3, 0x3e99999a    # 0.3f

    .line 345
    .line 346
    .line 347
    invoke-static {v1, v2, v3}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 348
    .line 349
    .line 350
    iget-object v1, v0, Lflw;->e:Lflx;

    .line 351
    .line 352
    new-instance v2, Lfll;

    .line 353
    .line 354
    const/4 v3, 0x3

    .line 355
    invoke-direct {v2, v0, v3}, Lfll;-><init>(Ljava/lang/Object;I)V

    .line 356
    .line 357
    .line 358
    iput-object v2, v1, Lflx;->g:Ljava/lang/Runnable;

    .line 359
    .line 360
    const/4 v2, 0x1

    .line 361
    iput-boolean v2, v1, Lflx;->h:Z

    .line 362
    .line 363
    const/4 v2, 0x0

    .line 364
    iput-boolean v2, v1, Lflx;->i:Z

    .line 365
    .line 366
    iput-boolean v2, v1, Lflx;->j:Z

    .line 367
    .line 368
    const/high16 v3, 0x3f800000    # 1.0f

    .line 369
    .line 370
    iput v3, v1, Lflx;->o:F

    .line 371
    .line 372
    iput-boolean v2, v1, Lflx;->k:Z

    .line 373
    .line 374
    iput-boolean v2, v1, Lflx;->l:Z

    .line 375
    .line 376
    invoke-static {}, Landroid/view/animation/AnimationUtils;->currentAnimationTimeMillis()J

    .line 377
    .line 378
    .line 379
    move-result-wide v2

    .line 380
    iput-wide v2, v1, Lflx;->f:J

    .line 381
    .line 382
    iget-object v1, v1, Lflx;->q:Landroid/view/Choreographer$FrameCallback;

    .line 383
    .line 384
    invoke-static {}, Landroid/view/Choreographer;->getInstance()Landroid/view/Choreographer;

    .line 385
    .line 386
    .line 387
    move-result-object v2

    .line 388
    invoke-virtual {v2, v1}, Landroid/view/Choreographer;->postFrameCallback(Landroid/view/Choreographer$FrameCallback;)V

    .line 389
    .line 390
    .line 391
    return-object v0
.end method

.method public static m(Landroid/view/View;F)Lflw;
    .locals 39

    .line 1
    invoke-virtual/range {p0 .. p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Lrrp;->r(Landroid/content/Context;)Lrrp;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-virtual {v0}, Landroid/content/Context;->getTheme()Landroid/content/res/Resources$Theme;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    const v3, 0x7f0404e4

    .line 14
    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    invoke-static {v2, v4, v3}, Lslw;->n(Landroid/content/res/Resources$Theme;II)I

    .line 18
    .line 19
    .line 20
    move-result v2

    .line 21
    const v3, 0x106003e

    .line 22
    .line 23
    .line 24
    invoke-virtual {v0, v3}, Landroid/content/Context;->getColor(I)I

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    invoke-virtual {v1, v0}, Lrrp;->z(Landroid/content/Context;)Z

    .line 29
    .line 30
    .line 31
    move-result v1

    .line 32
    if-nez v1, :cond_0

    .line 33
    .line 34
    invoke-static {v0}, Lpjh;->aD(Landroid/content/Context;)Lnin;

    .line 35
    .line 36
    .line 37
    move-result-object v1

    .line 38
    const-string v5, ".keytop.for-action-key"

    .line 39
    .line 40
    invoke-interface {v1, v5}, Lnin;->a(Ljava/lang/String;)Landroid/content/res/ColorStateList;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    if-eqz v1, :cond_0

    .line 45
    .line 46
    invoke-virtual {v1}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    :cond_0
    const/4 v1, 0x4

    .line 51
    invoke-static {v2, v0, v1}, Lowe;->a(ILandroid/content/Context;I)[I

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    const/4 v5, 0x1

    .line 56
    invoke-static {v3, v0, v5}, Lowe;->a(ILandroid/content/Context;I)[I

    .line 57
    .line 58
    .line 59
    move-result-object v0

    .line 60
    aget v0, v0, v5

    .line 61
    .line 62
    int-to-long v6, v0

    .line 63
    sget-object v0, Lfme;->a:[F

    .line 64
    .line 65
    invoke-static {}, Lfmd;->r()Lfmd;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    sget-object v3, Lwly;->a:Lwlp;

    .line 70
    .line 71
    new-instance v3, Lflw;

    .line 72
    .line 73
    invoke-direct {v3, v0}, Lflw;-><init>(Lfmd;)V

    .line 74
    .line 75
    .line 76
    move/from16 v8, p1

    .line 77
    .line 78
    iput v8, v3, Lflw;->h:F

    .line 79
    .line 80
    sget-object v8, Lndf;->al:Lomh;

    .line 81
    .line 82
    invoke-interface {v8}, Lomh;->g()Ljava/lang/Object;

    .line 83
    .line 84
    .line 85
    move-result-object v8

    .line 86
    check-cast v8, Ljava/lang/Boolean;

    .line 87
    .line 88
    invoke-virtual {v8}, Ljava/lang/Boolean;->booleanValue()Z

    .line 89
    .line 90
    .line 91
    move-result v8

    .line 92
    iput-boolean v8, v3, Lflw;->j:Z

    .line 93
    .line 94
    invoke-virtual/range {p0 .. p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 95
    .line 96
    .line 97
    move-result-object v8

    .line 98
    invoke-virtual {v8}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 99
    .line 100
    .line 101
    move-result-object v8

    .line 102
    invoke-virtual {v8}, Landroid/content/res/Resources;->getDisplayMetrics()Landroid/util/DisplayMetrics;

    .line 103
    .line 104
    .line 105
    move-result-object v8

    .line 106
    iget v8, v8, Landroid/util/DisplayMetrics;->density:F

    .line 107
    .line 108
    iget-object v9, v3, Lflw;->f:Lfmb;

    .line 109
    .line 110
    iput v8, v9, Lfmb;->d:F

    .line 111
    .line 112
    const/high16 v10, -0x3e900000    # -15.0f

    .line 113
    .line 114
    mul-float/2addr v10, v8

    .line 115
    const-string v11, "in_Inset"

    .line 116
    .line 117
    invoke-static {v9, v11, v10}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 118
    .line 119
    .line 120
    const/high16 v10, 0x42180000    # 38.0f

    .line 121
    .line 122
    mul-float/2addr v10, v8

    .line 123
    const-string v11, "in_CornerRadius"

    .line 124
    .line 125
    invoke-static {v9, v11, v10}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 126
    .line 127
    .line 128
    const/high16 v10, 0x40c00000    # 6.0f

    .line 129
    .line 130
    mul-float/2addr v10, v8

    .line 131
    const-string v11, "in_FeatherRadius"

    .line 132
    .line 133
    invoke-static {v9, v11, v10}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 134
    .line 135
    .line 136
    const v10, -0xff198a

    .line 137
    .line 138
    .line 139
    const-string v11, "in_color_start"

    .line 140
    .line 141
    invoke-static {v9, v11, v10}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;I)V

    .line 142
    .line 143
    .line 144
    const v10, 0xb0ff

    .line 145
    .line 146
    .line 147
    const-string v12, "in_color_end"

    .line 148
    .line 149
    invoke-static {v9, v12, v10}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;I)V

    .line 150
    .line 151
    .line 152
    const-string v10, "in_use_turbulence"

    .line 153
    .line 154
    invoke-static {v9, v10, v5}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Lfmb;Ljava/lang/String;I)V

    .line 155
    .line 156
    .line 157
    const-string v10, "in_single_noise"

    .line 158
    .line 159
    invoke-static {v9, v10, v4}, Lan$$ExternalSyntheticApiModelOutline0;->m$1(Lfmb;Ljava/lang/String;I)V

    .line 160
    .line 161
    .line 162
    const-string v10, "in_gridNum"

    .line 163
    .line 164
    iget v13, v9, Lfmb;->a:F

    .line 165
    .line 166
    invoke-static {v9, v10, v13}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 167
    .line 168
    .line 169
    const-string v10, "in_noise_threshold_min"

    .line 170
    .line 171
    const/4 v13, 0x0

    .line 172
    invoke-static {v9, v10, v13}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 173
    .line 174
    .line 175
    const-string v10, "in_noise_threshold_max"

    .line 176
    .line 177
    const/high16 v14, 0x3f800000    # 1.0f

    .line 178
    .line 179
    invoke-static {v9, v10, v14}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 180
    .line 181
    .line 182
    const-string v10, "in_noiseRatio"

    .line 183
    .line 184
    const v15, 0x3e99999a    # 0.3f

    .line 185
    .line 186
    .line 187
    invoke-static {v9, v10, v15}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 188
    .line 189
    .line 190
    const-string v10, "in_gradient_alpha"

    .line 191
    .line 192
    iget v15, v9, Lfmb;->m:F

    .line 193
    .line 194
    invoke-static {v9, v10, v15}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;F)V

    .line 195
    .line 196
    .line 197
    const-string v10, "in_gradient_lut"

    .line 198
    .line 199
    invoke-virtual {v9}, Lfmb;->a()Landroid/graphics/BitmapShader;

    .line 200
    .line 201
    .line 202
    move-result-object v15

    .line 203
    invoke-static {v9, v10, v15}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;Landroid/graphics/Shader;)V

    .line 204
    .line 205
    .line 206
    invoke-virtual {v9, v13}, Lfmb;->e(F)V

    .line 207
    .line 208
    .line 209
    invoke-virtual/range {p0 .. p0}, Landroid/view/View;->getContext()Landroid/content/Context;

    .line 210
    .line 211
    .line 212
    move-result-object v10

    .line 213
    const v15, 0x7f0401c0

    .line 214
    .line 215
    .line 216
    invoke-static {v10, v15}, Lslw;->z(Landroid/content/Context;I)Z

    .line 217
    .line 218
    .line 219
    move-result v10

    .line 220
    if-eqz v9, :cond_2

    .line 221
    .line 222
    if-eqz v10, :cond_1

    .line 223
    .line 224
    long-to-int v15, v6

    .line 225
    goto :goto_0

    .line 226
    :cond_1
    aget v15, v2, v5

    .line 227
    .line 228
    :goto_0
    invoke-static {v9, v11, v15}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;I)V

    .line 229
    .line 230
    .line 231
    const v11, 0xffffff

    .line 232
    .line 233
    .line 234
    and-int/2addr v15, v11

    .line 235
    invoke-static {v9, v12, v15}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfmb;Ljava/lang/String;I)V

    .line 236
    .line 237
    .line 238
    :cond_2
    const/high16 v9, 0x430a0000    # 138.0f

    .line 239
    .line 240
    mul-float/2addr v9, v8

    .line 241
    invoke-virtual/range {p0 .. p0}, Landroid/view/View;->getHeight()I

    .line 242
    .line 243
    .line 244
    move-result v11

    .line 245
    int-to-float v11, v11

    .line 246
    invoke-virtual/range {p0 .. p0}, Landroid/view/View;->getWidth()I

    .line 247
    .line 248
    .line 249
    move-result v12

    .line 250
    int-to-float v12, v12

    .line 251
    cmpl-float v15, v12, v13

    .line 252
    .line 253
    if-lez v15, :cond_3

    .line 254
    .line 255
    const/high16 v15, 0x42a00000    # 80.0f

    .line 256
    .line 257
    mul-float/2addr v15, v8

    .line 258
    add-float/2addr v15, v12

    .line 259
    div-float/2addr v15, v12

    .line 260
    goto :goto_1

    .line 261
    :cond_3
    move v15, v14

    .line 262
    :goto_1
    cmpl-float v12, v11, v13

    .line 263
    .line 264
    if-lez v12, :cond_4

    .line 265
    .line 266
    div-float v16, v9, v11

    .line 267
    .line 268
    goto :goto_2

    .line 269
    :cond_4
    move/from16 v16, v14

    .line 270
    .line 271
    :goto_2
    const/high16 v17, 0x3f000000    # 0.5f

    .line 272
    .line 273
    if-lez v12, :cond_5

    .line 274
    .line 275
    const/high16 v12, 0x40000000    # 2.0f

    .line 276
    .line 277
    div-float v18, v11, v12

    .line 278
    .line 279
    sub-float/2addr v9, v11

    .line 280
    const/high16 v19, 0x41200000    # 10.0f

    .line 281
    .line 282
    mul-float v19, v19, v8

    .line 283
    .line 284
    div-float/2addr v9, v12

    .line 285
    sub-float v18, v18, v9

    .line 286
    .line 287
    add-float v18, v18, v19

    .line 288
    .line 289
    div-float v18, v18, v11

    .line 290
    .line 291
    goto :goto_3

    .line 292
    :cond_5
    move/from16 v18, v17

    .line 293
    .line 294
    :goto_3
    if-eqz v10, :cond_6

    .line 295
    .line 296
    long-to-int v9, v6

    .line 297
    goto :goto_4

    .line 298
    :cond_6
    move v9, v4

    .line 299
    :goto_4
    iput v9, v3, Lflw;->i:I

    .line 300
    .line 301
    iget-object v12, v3, Lflw;->k:Lfma;

    .line 302
    .line 303
    move/from16 p1, v13

    .line 304
    .line 305
    const-string v13, "color"

    .line 306
    .line 307
    invoke-static {v12, v13, v9}, Lan$$ExternalSyntheticApiModelOutline0;->m(Lfma;Ljava/lang/String;I)V

    .line 308
    .line 309
    .line 310
    invoke-virtual {v3}, Lflw;->invalidateSelf()V

    .line 311
    .line 312
    .line 313
    iget-object v9, v3, Lflw;->a:Lowb;

    .line 314
    .line 315
    const/4 v12, 0x3

    .line 316
    if-eqz v9, :cond_7

    .line 317
    .line 318
    move/from16 v19, v14

    .line 319
    .line 320
    sget-object v14, Lwly;->q:Lwlk;

    .line 321
    .line 322
    move/from16 v20, v4

    .line 323
    .line 324
    aget v4, v2, v5

    .line 325
    .line 326
    move/from16 v21, v5

    .line 327
    .line 328
    move-wide/from16 v22, v6

    .line 329
    .line 330
    int-to-long v5, v4

    .line 331
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 332
    .line 333
    .line 334
    move-result-object v4

    .line 335
    sget-object v5, Lwly;->r:Lwlk;

    .line 336
    .line 337
    aget v6, v2, v20

    .line 338
    .line 339
    int-to-long v6, v6

    .line 340
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 341
    .line 342
    .line 343
    move-result-object v6

    .line 344
    invoke-static {v14, v4, v5, v6}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 345
    .line 346
    .line 347
    move-result-object v4

    .line 348
    invoke-virtual {v9, v4}, Lowb;->b(Ljava/util/Map;)V

    .line 349
    .line 350
    .line 351
    new-instance v4, Lylb;

    .line 352
    .line 353
    sget-object v5, Lowb;->b:Lwlp;

    .line 354
    .line 355
    invoke-static {v15}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 356
    .line 357
    .line 358
    move-result-object v6

    .line 359
    invoke-direct {v4, v5, v6}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 360
    .line 361
    .line 362
    new-instance v5, Lylb;

    .line 363
    .line 364
    sget-object v6, Lowb;->c:Lwlp;

    .line 365
    .line 366
    invoke-static/range {v16 .. v16}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 367
    .line 368
    .line 369
    move-result-object v7

    .line 370
    invoke-direct {v5, v6, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 371
    .line 372
    .line 373
    new-instance v6, Lylb;

    .line 374
    .line 375
    sget-object v7, Lowb;->d:Lwlp;

    .line 376
    .line 377
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 378
    .line 379
    .line 380
    move-result-object v14

    .line 381
    invoke-direct {v6, v7, v14}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 382
    .line 383
    .line 384
    new-instance v7, Lylb;

    .line 385
    .line 386
    sget-object v14, Lowb;->e:Lwlp;

    .line 387
    .line 388
    invoke-static/range {v18 .. v18}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 389
    .line 390
    .line 391
    move-result-object v15

    .line 392
    invoke-direct {v7, v14, v15}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 393
    .line 394
    .line 395
    new-instance v14, Lylb;

    .line 396
    .line 397
    sget-object v15, Lwly;->g:Lwll;

    .line 398
    .line 399
    const/high16 v16, 0x42700000    # 60.0f

    .line 400
    .line 401
    mul-float v16, v16, v8

    .line 402
    .line 403
    const/16 v18, 0x2

    .line 404
    .line 405
    new-array v13, v1, [F

    .line 406
    .line 407
    aput v16, v13, v20

    .line 408
    .line 409
    aput v16, v13, v21

    .line 410
    .line 411
    aput v16, v13, v18

    .line 412
    .line 413
    aput v16, v13, v12

    .line 414
    .line 415
    invoke-direct {v14, v15, v13}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 416
    .line 417
    .line 418
    new-instance v13, Lylb;

    .line 419
    .line 420
    sget-object v15, Lwly;->n:Lwlr;

    .line 421
    .line 422
    move/from16 v16, v1

    .line 423
    .line 424
    invoke-static/range {v21 .. v21}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 425
    .line 426
    .line 427
    move-result-object v1

    .line 428
    invoke-direct {v13, v15, v1}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 429
    .line 430
    .line 431
    new-instance v1, Lylb;

    .line 432
    .line 433
    sget-object v15, Lwly;->p:Lwlm;

    .line 434
    .line 435
    invoke-static/range {p1 .. p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 436
    .line 437
    .line 438
    move-result-object v12

    .line 439
    invoke-direct {v1, v15, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 440
    .line 441
    .line 442
    new-instance v15, Lylb;

    .line 443
    .line 444
    move-object/from16 v30, v1

    .line 445
    .line 446
    sget-object v1, Lwly;->o:Lwlp;

    .line 447
    .line 448
    const v24, 0x3e2e147b    # 0.17f

    .line 449
    .line 450
    .line 451
    move-object/from16 v38, v2

    .line 452
    .line 453
    invoke-static/range {v24 .. v24}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 454
    .line 455
    .line 456
    move-result-object v2

    .line 457
    invoke-direct {v15, v1, v2}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 458
    .line 459
    .line 460
    new-instance v1, Lylb;

    .line 461
    .line 462
    sget-object v2, Lwly;->s:Lwlp;

    .line 463
    .line 464
    move-object/from16 v24, v4

    .line 465
    .line 466
    invoke-static/range {v19 .. v19}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 467
    .line 468
    .line 469
    move-result-object v4

    .line 470
    invoke-direct {v1, v2, v4}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 471
    .line 472
    .line 473
    mul-float v2, v8, p1

    .line 474
    .line 475
    new-instance v4, Lylb;

    .line 476
    .line 477
    move-object/from16 v32, v1

    .line 478
    .line 479
    sget-object v1, Lwly;->t:Lwlm;

    .line 480
    .line 481
    invoke-static {v2}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 482
    .line 483
    .line 484
    move-result-object v2

    .line 485
    invoke-direct {v4, v1, v2}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 486
    .line 487
    .line 488
    const/high16 v1, 0x41400000    # 12.0f

    .line 489
    .line 490
    mul-float/2addr v1, v8

    .line 491
    new-instance v2, Lylb;

    .line 492
    .line 493
    move/from16 v25, v1

    .line 494
    .line 495
    sget-object v1, Lwly;->u:Lwlm;

    .line 496
    .line 497
    move-object/from16 v33, v4

    .line 498
    .line 499
    invoke-static/range {v25 .. v25}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 500
    .line 501
    .line 502
    move-result-object v4

    .line 503
    invoke-direct {v2, v1, v4}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 504
    .line 505
    .line 506
    new-instance v1, Lylb;

    .line 507
    .line 508
    sget-object v4, Lwly;->v:Lwlm;

    .line 509
    .line 510
    invoke-direct {v1, v4, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 511
    .line 512
    .line 513
    move-object/from16 v35, v1

    .line 514
    .line 515
    const/4 v4, 0x3

    .line 516
    new-array v1, v4, [Lylb;

    .line 517
    .line 518
    new-instance v4, Lylb;

    .line 519
    .line 520
    move-object/from16 v36, v1

    .line 521
    .line 522
    sget-object v1, Lwly;->y:Lwlm;

    .line 523
    .line 524
    invoke-direct {v4, v1, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 525
    .line 526
    .line 527
    aput-object v4, v36, v20

    .line 528
    .line 529
    new-instance v1, Lylb;

    .line 530
    .line 531
    sget-object v4, Lwly;->w:Lwlp;

    .line 532
    .line 533
    const v12, 0x3b2a64c3    # 0.0026f

    .line 534
    .line 535
    .line 536
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 537
    .line 538
    .line 539
    move-result-object v12

    .line 540
    invoke-direct {v1, v4, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 541
    .line 542
    .line 543
    aput-object v1, v36, v21

    .line 544
    .line 545
    new-instance v1, Lylb;

    .line 546
    .line 547
    sget-object v4, Lwly;->x:Lwlp;

    .line 548
    .line 549
    const v12, 0x3f333333    # 0.7f

    .line 550
    .line 551
    .line 552
    invoke-static {v12}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 553
    .line 554
    .line 555
    move-result-object v12

    .line 556
    invoke-direct {v1, v4, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 557
    .line 558
    .line 559
    aput-object v1, v36, v18

    .line 560
    .line 561
    move-object/from16 v34, v2

    .line 562
    .line 563
    move-object/from16 v25, v5

    .line 564
    .line 565
    move-object/from16 v26, v6

    .line 566
    .line 567
    move-object/from16 v27, v7

    .line 568
    .line 569
    move-object/from16 v29, v13

    .line 570
    .line 571
    move-object/from16 v28, v14

    .line 572
    .line 573
    move-object/from16 v31, v15

    .line 574
    .line 575
    invoke-static/range {v24 .. v36}, Lwyx;->B(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lwyx;

    .line 576
    .line 577
    .line 578
    move-result-object v1

    .line 579
    invoke-virtual {v9, v1}, Lowb;->c(Ljava/util/List;)V

    .line 580
    .line 581
    .line 582
    goto :goto_5

    .line 583
    :cond_7
    move/from16 v16, v1

    .line 584
    .line 585
    move-object/from16 v38, v2

    .line 586
    .line 587
    move/from16 v20, v4

    .line 588
    .line 589
    move/from16 v21, v5

    .line 590
    .line 591
    move-wide/from16 v22, v6

    .line 592
    .line 593
    move/from16 v19, v14

    .line 594
    .line 595
    const/16 v18, 0x2

    .line 596
    .line 597
    :goto_5
    iget-object v1, v3, Lflw;->b:Lowb;

    .line 598
    .line 599
    sget-object v2, Lwly;->q:Lwlk;

    .line 600
    .line 601
    invoke-static/range {v22 .. v23}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 602
    .line 603
    .line 604
    move-result-object v4

    .line 605
    sget-object v5, Lwly;->r:Lwlk;

    .line 606
    .line 607
    aget v6, v38, v20

    .line 608
    .line 609
    int-to-long v6, v6

    .line 610
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 611
    .line 612
    .line 613
    move-result-object v6

    .line 614
    invoke-static {v2, v4, v5, v6}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 615
    .line 616
    .line 617
    move-result-object v6

    .line 618
    invoke-virtual {v1, v6}, Lowb;->b(Ljava/util/Map;)V

    .line 619
    .line 620
    .line 621
    const v6, 0x3f666666    # 0.9f

    .line 622
    .line 623
    .line 624
    invoke-static {v8, v11, v6, v0}, Lfme;->g(FFFLfmd;)Lwyx;

    .line 625
    .line 626
    .line 627
    move-result-object v6

    .line 628
    invoke-virtual {v1, v6}, Lowb;->c(Ljava/util/List;)V

    .line 629
    .line 630
    .line 631
    iget-object v1, v3, Lflw;->c:Lowb;

    .line 632
    .line 633
    if-eqz v1, :cond_8

    .line 634
    .line 635
    const-wide v6, 0xffffffffL

    .line 636
    .line 637
    .line 638
    .line 639
    .line 640
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 641
    .line 642
    .line 643
    move-result-object v6

    .line 644
    invoke-static {v2, v6, v5, v4}, Lwze;->l(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 645
    .line 646
    .line 647
    move-result-object v2

    .line 648
    invoke-virtual {v1, v2}, Lowb;->b(Ljava/util/Map;)V

    .line 649
    .line 650
    .line 651
    const v2, 0x3f19999a    # 0.6f

    .line 652
    .line 653
    .line 654
    invoke-static {v8, v11, v2, v0}, Lfme;->g(FFFLfmd;)Lwyx;

    .line 655
    .line 656
    .line 657
    move-result-object v2

    .line 658
    invoke-virtual {v1, v2}, Lowb;->c(Ljava/util/List;)V

    .line 659
    .line 660
    .line 661
    :cond_8
    iget-object v1, v3, Lflw;->d:Lowb;

    .line 662
    .line 663
    if-eqz v1, :cond_a

    .line 664
    .line 665
    move-wide/from16 v4, v22

    .line 666
    .line 667
    long-to-int v2, v4

    .line 668
    move/from16 v4, v21

    .line 669
    .line 670
    if-eq v4, v10, :cond_9

    .line 671
    .line 672
    const v4, 0x3f4ccccd    # 0.8f

    .line 673
    .line 674
    .line 675
    goto :goto_6

    .line 676
    :cond_9
    move/from16 v4, p1

    .line 677
    .line 678
    :goto_6
    sget v5, Lbky;->a:I

    .line 679
    .line 680
    const/4 v5, -0x1

    .line 681
    invoke-static {v5, v2, v4}, Lrfl;->R(IIF)I

    .line 682
    .line 683
    .line 684
    move-result v2

    .line 685
    int-to-long v4, v2

    .line 686
    sget-object v2, Lwly;->bg:Lwlk;

    .line 687
    .line 688
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 689
    .line 690
    .line 691
    move-result-object v4

    .line 692
    invoke-static {v2, v4}, Lwze;->k(Ljava/lang/Object;Ljava/lang/Object;)Lwze;

    .line 693
    .line 694
    .line 695
    move-result-object v2

    .line 696
    invoke-virtual {v1, v2}, Lowb;->b(Ljava/util/Map;)V

    .line 697
    .line 698
    .line 699
    new-instance v2, Lylb;

    .line 700
    .line 701
    sget-object v4, Lowb;->b:Lwlp;

    .line 702
    .line 703
    invoke-static/range {v19 .. v19}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 704
    .line 705
    .line 706
    move-result-object v5

    .line 707
    invoke-direct {v2, v4, v5}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 708
    .line 709
    .line 710
    new-instance v4, Lylb;

    .line 711
    .line 712
    sget-object v6, Lowb;->c:Lwlp;

    .line 713
    .line 714
    invoke-direct {v4, v6, v5}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 715
    .line 716
    .line 717
    new-instance v5, Lylb;

    .line 718
    .line 719
    sget-object v6, Lowb;->d:Lwlp;

    .line 720
    .line 721
    invoke-static/range {v17 .. v17}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 722
    .line 723
    .line 724
    move-result-object v7

    .line 725
    invoke-direct {v5, v6, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 726
    .line 727
    .line 728
    new-instance v6, Lylb;

    .line 729
    .line 730
    sget-object v9, Lowb;->e:Lwlp;

    .line 731
    .line 732
    invoke-direct {v6, v9, v7}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 733
    .line 734
    .line 735
    new-instance v7, Lylb;

    .line 736
    .line 737
    sget-object v9, Lwly;->g:Lwll;

    .line 738
    .line 739
    sget-object v10, Lfme;->a:[F

    .line 740
    .line 741
    invoke-direct {v7, v9, v10}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 742
    .line 743
    .line 744
    new-instance v9, Lylb;

    .line 745
    .line 746
    sget-object v10, Lwly;->bf:Lwlp;

    .line 747
    .line 748
    invoke-static {}, Lfme;->a()F

    .line 749
    .line 750
    .line 751
    move-result v11

    .line 752
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 753
    .line 754
    .line 755
    move-result-object v11

    .line 756
    invoke-direct {v9, v10, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 757
    .line 758
    .line 759
    new-instance v10, Lylb;

    .line 760
    .line 761
    sget-object v11, Lwly;->bc:Lwlp;

    .line 762
    .line 763
    invoke-static/range {p1 .. p1}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 764
    .line 765
    .line 766
    move-result-object v12

    .line 767
    invoke-direct {v10, v11, v12}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 768
    .line 769
    .line 770
    const v11, 0x41cfc28f    # 25.97f

    .line 771
    .line 772
    .line 773
    mul-float/2addr v11, v8

    .line 774
    new-instance v12, Lylb;

    .line 775
    .line 776
    sget-object v13, Lwly;->bd:Lwlm;

    .line 777
    .line 778
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 779
    .line 780
    .line 781
    move-result-object v11

    .line 782
    invoke-direct {v12, v13, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 783
    .line 784
    .line 785
    invoke-virtual {v0}, Lfmd;->p()F

    .line 786
    .line 787
    .line 788
    move-result v11

    .line 789
    new-instance v13, Lylb;

    .line 790
    .line 791
    sget-object v14, Lwly;->be:Lwlp;

    .line 792
    .line 793
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 794
    .line 795
    .line 796
    move-result-object v11

    .line 797
    invoke-direct {v13, v14, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 798
    .line 799
    .line 800
    const v11, 0x42696666    # 58.35f

    .line 801
    .line 802
    .line 803
    mul-float/2addr v11, v8

    .line 804
    new-instance v14, Lylb;

    .line 805
    .line 806
    sget-object v15, Lwly;->ba:Lwlm;

    .line 807
    .line 808
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 809
    .line 810
    .line 811
    move-result-object v11

    .line 812
    invoke-direct {v14, v15, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 813
    .line 814
    .line 815
    invoke-virtual {v0}, Lfmd;->n()F

    .line 816
    .line 817
    .line 818
    move-result v11

    .line 819
    mul-float/2addr v11, v8

    .line 820
    new-instance v15, Lylb;

    .line 821
    .line 822
    move-object/from16 v17, v0

    .line 823
    .line 824
    sget-object v0, Lwly;->bb:Lwlm;

    .line 825
    .line 826
    invoke-static {v11}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 827
    .line 828
    .line 829
    move-result-object v11

    .line 830
    invoke-direct {v15, v0, v11}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 831
    .line 832
    .line 833
    invoke-virtual/range {v17 .. v17}, Lfmd;->c()F

    .line 834
    .line 835
    .line 836
    move-result v0

    .line 837
    move/from16 p1, v0

    .line 838
    .line 839
    move/from16 v11, v18

    .line 840
    .line 841
    new-array v0, v11, [F

    .line 842
    .line 843
    aput p1, v0, v20

    .line 844
    .line 845
    new-instance v11, Lylb;

    .line 846
    .line 847
    move-object/from16 v22, v2

    .line 848
    .line 849
    sget-object v2, Lwly;->aP:Lwlo;

    .line 850
    .line 851
    invoke-virtual/range {v17 .. v17}, Lfmd;->d()F

    .line 852
    .line 853
    .line 854
    move-result v19

    .line 855
    const/16 v21, 0x1

    .line 856
    .line 857
    aput v19, v0, v21

    .line 858
    .line 859
    invoke-direct {v11, v2, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 860
    .line 861
    .line 862
    const/16 v0, 0xd

    .line 863
    .line 864
    new-array v0, v0, [Lylb;

    .line 865
    .line 866
    new-instance v2, Lylb;

    .line 867
    .line 868
    move-object/from16 v34, v0

    .line 869
    .line 870
    sget-object v0, Lwly;->aQ:Lwlo;

    .line 871
    .line 872
    move-object/from16 v23, v4

    .line 873
    .line 874
    move-object/from16 v24, v5

    .line 875
    .line 876
    const/4 v4, 0x3

    .line 877
    new-array v5, v4, [F

    .line 878
    .line 879
    fill-array-data v5, :array_0

    .line 880
    .line 881
    .line 882
    invoke-direct {v2, v0, v5}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 883
    .line 884
    .line 885
    aput-object v2, v34, v20

    .line 886
    .line 887
    new-instance v0, Lylb;

    .line 888
    .line 889
    sget-object v2, Lwly;->aR:Lwlo;

    .line 890
    .line 891
    invoke-virtual/range {v17 .. v17}, Lfmd;->g()F

    .line 892
    .line 893
    .line 894
    move-result v4

    .line 895
    move/from16 p1, v4

    .line 896
    .line 897
    const/4 v5, 0x2

    .line 898
    new-array v4, v5, [F

    .line 899
    .line 900
    aput p1, v4, v20

    .line 901
    .line 902
    invoke-virtual/range {v17 .. v17}, Lfmd;->h()F

    .line 903
    .line 904
    .line 905
    move-result v5

    .line 906
    const/16 v21, 0x1

    .line 907
    .line 908
    aput v5, v4, v21

    .line 909
    .line 910
    invoke-direct {v0, v2, v4}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 911
    .line 912
    .line 913
    aput-object v0, v34, v21

    .line 914
    .line 915
    const v0, -0x4270a3d7    # -0.07f

    .line 916
    .line 917
    .line 918
    mul-float/2addr v0, v8

    .line 919
    new-instance v2, Lylb;

    .line 920
    .line 921
    sget-object v4, Lwly;->aV:Lwlm;

    .line 922
    .line 923
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 924
    .line 925
    .line 926
    move-result-object v0

    .line 927
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 928
    .line 929
    .line 930
    const/16 v18, 0x2

    .line 931
    .line 932
    aput-object v2, v34, v18

    .line 933
    .line 934
    invoke-virtual/range {v17 .. v17}, Lfmd;->b()F

    .line 935
    .line 936
    .line 937
    move-result v0

    .line 938
    mul-float/2addr v0, v8

    .line 939
    new-instance v2, Lylb;

    .line 940
    .line 941
    sget-object v4, Lwly;->aU:Lwlm;

    .line 942
    .line 943
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 944
    .line 945
    .line 946
    move-result-object v0

    .line 947
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 948
    .line 949
    .line 950
    const/16 v37, 0x3

    .line 951
    .line 952
    aput-object v2, v34, v37

    .line 953
    .line 954
    invoke-virtual/range {v17 .. v17}, Lfmd;->a()F

    .line 955
    .line 956
    .line 957
    move-result v0

    .line 958
    mul-float/2addr v0, v8

    .line 959
    new-instance v2, Lylb;

    .line 960
    .line 961
    sget-object v4, Lwly;->aX:Lwlm;

    .line 962
    .line 963
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 964
    .line 965
    .line 966
    move-result-object v0

    .line 967
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 968
    .line 969
    .line 970
    aput-object v2, v34, v16

    .line 971
    .line 972
    const v0, 0x3dcccccd    # 0.1f

    .line 973
    .line 974
    .line 975
    mul-float/2addr v8, v0

    .line 976
    new-instance v2, Lylb;

    .line 977
    .line 978
    sget-object v4, Lwly;->aW:Lwlm;

    .line 979
    .line 980
    invoke-static {v8}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 981
    .line 982
    .line 983
    move-result-object v5

    .line 984
    invoke-direct {v2, v4, v5}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 985
    .line 986
    .line 987
    const/4 v4, 0x5

    .line 988
    aput-object v2, v34, v4

    .line 989
    .line 990
    new-instance v2, Lylb;

    .line 991
    .line 992
    sget-object v4, Lwly;->aZ:Lwlp;

    .line 993
    .line 994
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 995
    .line 996
    .line 997
    move-result-object v0

    .line 998
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 999
    .line 1000
    .line 1001
    const/4 v0, 0x6

    .line 1002
    aput-object v2, v34, v0

    .line 1003
    .line 1004
    invoke-virtual/range {v17 .. v17}, Lfmd;->f()F

    .line 1005
    .line 1006
    .line 1007
    move-result v0

    .line 1008
    new-instance v2, Lylb;

    .line 1009
    .line 1010
    sget-object v4, Lwly;->bj:Lwlm;

    .line 1011
    .line 1012
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1013
    .line 1014
    .line 1015
    move-result-object v0

    .line 1016
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1017
    .line 1018
    .line 1019
    const/4 v0, 0x7

    .line 1020
    aput-object v2, v34, v0

    .line 1021
    .line 1022
    invoke-virtual/range {v17 .. v17}, Lfmd;->o()F

    .line 1023
    .line 1024
    .line 1025
    move-result v0

    .line 1026
    new-instance v2, Lylb;

    .line 1027
    .line 1028
    sget-object v4, Lwly;->bk:Lwlp;

    .line 1029
    .line 1030
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1031
    .line 1032
    .line 1033
    move-result-object v0

    .line 1034
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1035
    .line 1036
    .line 1037
    const/16 v0, 0x8

    .line 1038
    .line 1039
    aput-object v2, v34, v0

    .line 1040
    .line 1041
    invoke-virtual/range {v17 .. v17}, Lfmd;->j()F

    .line 1042
    .line 1043
    .line 1044
    move-result v0

    .line 1045
    new-instance v2, Lylb;

    .line 1046
    .line 1047
    sget-object v4, Lwly;->aS:Lwlp;

    .line 1048
    .line 1049
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1050
    .line 1051
    .line 1052
    move-result-object v0

    .line 1053
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1054
    .line 1055
    .line 1056
    const/16 v0, 0x9

    .line 1057
    .line 1058
    aput-object v2, v34, v0

    .line 1059
    .line 1060
    invoke-virtual/range {v17 .. v17}, Lfmd;->i()F

    .line 1061
    .line 1062
    .line 1063
    move-result v0

    .line 1064
    new-instance v2, Lylb;

    .line 1065
    .line 1066
    sget-object v4, Lwly;->aT:Lwlp;

    .line 1067
    .line 1068
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1069
    .line 1070
    .line 1071
    move-result-object v0

    .line 1072
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1073
    .line 1074
    .line 1075
    const/16 v0, 0xa

    .line 1076
    .line 1077
    aput-object v2, v34, v0

    .line 1078
    .line 1079
    invoke-virtual/range {v17 .. v17}, Lfmd;->e()F

    .line 1080
    .line 1081
    .line 1082
    move-result v0

    .line 1083
    new-instance v2, Lylb;

    .line 1084
    .line 1085
    sget-object v4, Lwly;->aY:Lwlp;

    .line 1086
    .line 1087
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1088
    .line 1089
    .line 1090
    move-result-object v0

    .line 1091
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1092
    .line 1093
    .line 1094
    const/16 v0, 0xb

    .line 1095
    .line 1096
    aput-object v2, v34, v0

    .line 1097
    .line 1098
    invoke-virtual/range {v17 .. v17}, Lfmd;->q()F

    .line 1099
    .line 1100
    .line 1101
    move-result v0

    .line 1102
    new-instance v2, Lylb;

    .line 1103
    .line 1104
    sget-object v4, Lwly;->bh:Lwlp;

    .line 1105
    .line 1106
    invoke-static {v0}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 1107
    .line 1108
    .line 1109
    move-result-object v0

    .line 1110
    invoke-direct {v2, v4, v0}, Lylb;-><init>(Lwma;Ljava/lang/Object;)V

    .line 1111
    .line 1112
    .line 1113
    const/16 v0, 0xc

    .line 1114
    .line 1115
    aput-object v2, v34, v0

    .line 1116
    .line 1117
    move-object/from16 v25, v6

    .line 1118
    .line 1119
    move-object/from16 v26, v7

    .line 1120
    .line 1121
    move-object/from16 v27, v9

    .line 1122
    .line 1123
    move-object/from16 v28, v10

    .line 1124
    .line 1125
    move-object/from16 v33, v11

    .line 1126
    .line 1127
    move-object/from16 v29, v12

    .line 1128
    .line 1129
    move-object/from16 v30, v13

    .line 1130
    .line 1131
    move-object/from16 v31, v14

    .line 1132
    .line 1133
    move-object/from16 v32, v15

    .line 1134
    .line 1135
    invoke-static/range {v22 .. v34}, Lwyx;->B(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lwyx;

    .line 1136
    .line 1137
    .line 1138
    move-result-object v0

    .line 1139
    invoke-virtual {v1, v0}, Lowb;->c(Ljava/util/List;)V

    .line 1140
    .line 1141
    .line 1142
    :cond_a
    move/from16 v0, v20

    .line 1143
    .line 1144
    invoke-virtual {v3, v0}, Lflw;->c(Z)V

    .line 1145
    .line 1146
    .line 1147
    move-object/from16 v0, p0

    .line 1148
    .line 1149
    invoke-virtual {v0, v3}, Landroid/view/View;->setBackground(Landroid/graphics/drawable/Drawable;)V

    .line 1150
    .line 1151
    .line 1152
    invoke-virtual {v3}, Lflw;->d()V

    .line 1153
    .line 1154
    .line 1155
    return-object v3

    .line 1156
    nop

    .line 1157
    :array_0
    .array-data 4
        0x3f19999a    # 0.6f
        0x3f666666    # 0.9f
        -0x401ae148    # -1.79f
    .end array-data
.end method

.method public static synthetic n(FFF)F
    .locals 1

    .line 1
    invoke-static {p1}, Ljava/lang/Float;->isNaN(F)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_2

    .line 6
    .line 7
    invoke-static {p2}, Ljava/lang/Float;->isNaN(F)Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-nez v0, :cond_1

    .line 12
    .line 13
    invoke-static {p1, p2}, Ljava/lang/Float;->compare(FF)I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-gtz v0, :cond_0

    .line 18
    .line 19
    invoke-static {p0, p1}, Ljava/lang/Math;->max(FF)F

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    invoke-static {p2, p0}, Ljava/lang/Math;->min(FF)F

    .line 24
    .line 25
    .line 26
    move-result p0

    .line 27
    return p0

    .line 28
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 29
    .line 30
    new-instance v0, Ljava/lang/StringBuilder;

    .line 31
    .line 32
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    const-string p1, " > "

    .line 39
    .line 40
    invoke-virtual {v0, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    throw p0

    .line 54
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 55
    .line 56
    const-string p1, "max is NaN"

    .line 57
    .line 58
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw p0

    .line 62
    :cond_2
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 63
    .line 64
    const-string p1, "min is NaN"

    .line 65
    .line 66
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    throw p0
.end method

.method public static synthetic o(I)Ljava/lang/String;
    .locals 0

    .line 1
    packed-switch p0, :pswitch_data_0

    .line 2
    .line 3
    .line 4
    const-string p0, "MAPVALUE"

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :pswitch_0
    const-string p0, "LONGVALUE"

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :pswitch_1
    const-string p0, "LISTVALUE"

    .line 11
    .line 12
    goto :goto_0

    .line 13
    :pswitch_2
    const-string p0, "DOUBLEVALUE"

    .line 14
    .line 15
    goto :goto_0

    .line 16
    :pswitch_3
    const-string p0, "INTVALUE"

    .line 17
    .line 18
    goto :goto_0

    .line 19
    :pswitch_4
    const-string p0, "BOOLVALUE"

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :pswitch_5
    const-string p0, "STRINGVALUE"

    .line 23
    .line 24
    :goto_0
    return-object p0

    .line 25
    :pswitch_data_0
    .packed-switch 0x1
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method

.method public static p(Lwsp;IILeqd;II)V
    .locals 7

    .line 1
    new-instance v0, Leso;

    .line 2
    .line 3
    invoke-direct {v0, p0}, Leso;-><init>(Lwsp;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p3, Leqd;->a:Leso;

    .line 7
    .line 8
    invoke-static {p0, v0}, Leso;->a(Leso;Leso;)Lj$/time/Duration;

    .line 9
    .line 10
    .line 11
    move-result-object v3

    .line 12
    iget-boolean v4, p3, Leqd;->b:Z

    .line 13
    .line 14
    const/4 v2, 0x5

    .line 15
    move v0, p1

    .line 16
    move v1, p2

    .line 17
    move v5, p4

    .line 18
    move v6, p5

    .line 19
    invoke-static/range {v0 .. v6}, Lfhf;->g(IIILj$/time/Duration;ZII)V

    .line 20
    .line 21
    .line 22
    return-void
.end method

.method public static q(Ljava/lang/AutoCloseable;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    :try_start_0
    invoke-interface {p0}, Ljava/lang/AutoCloseable;->close()V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    :catch_0
    :cond_0
    return-void
.end method

.method public static r(Ljava/lang/Iterable;)V
    .locals 2

    .line 1
    if-eqz p0, :cond_1

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_1

    .line 12
    .line 13
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    instance-of v1, v0, Ljava/lang/AutoCloseable;

    .line 18
    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    check-cast v0, Ljava/lang/AutoCloseable;

    .line 22
    .line 23
    invoke-static {v0}, Lfhf;->q(Ljava/lang/AutoCloseable;)V

    .line 24
    .line 25
    .line 26
    :cond_0
    goto :goto_0

    .line 27
    :cond_1
    return-void
.end method

.method public static s(Landroid/os/Bundle;Ljava/lang/String;)Lemt;
    .locals 3

    .line 1
    sget-object v0, Lemt;->CREATOR:Landroid/os/Parcelable$Creator;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Landroid/os/Bundle;->getByteArray(Ljava/lang/String;)[B

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-static {p0}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 8
    .line 9
    .line 10
    invoke-static {}, Landroid/os/Parcel;->obtain()Landroid/os/Parcel;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    :try_start_0
    array-length v1, p0

    .line 15
    const/4 v2, 0x0

    .line 16
    invoke-virtual {p1, p0, v2, v1}, Landroid/os/Parcel;->unmarshall([BII)V

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, v2}, Landroid/os/Parcel;->setDataPosition(I)V

    .line 20
    .line 21
    .line 22
    invoke-interface {v0, p1}, Landroid/os/Parcelable$Creator;->createFromParcel(Landroid/os/Parcel;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lemp;
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    invoke-virtual {p1}, Landroid/os/Parcel;->recycle()V

    .line 29
    .line 30
    .line 31
    check-cast p0, Lemt;

    .line 32
    .line 33
    return-object p0

    .line 34
    :catchall_0
    move-exception p0

    .line 35
    invoke-virtual {p1}, Landroid/os/Parcel;->recycle()V

    .line 36
    .line 37
    .line 38
    throw p0
.end method

.method public static synthetic t(Landroid/os/Bundle;)Lwze;
    .locals 4

    .line 1
    new-instance v0, Lwza;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p0}, Landroid/os/Bundle;->keySet()Ljava/util/Set;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-eqz v2, :cond_1

    .line 20
    .line 21
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 22
    .line 23
    .line 24
    move-result-object v2

    .line 25
    check-cast v2, Ljava/lang/String;

    .line 26
    .line 27
    sget-object v3, Lemt;->a:Leol;

    .line 28
    .line 29
    invoke-static {p0, v2}, Lfhf;->s(Landroid/os/Bundle;Ljava/lang/String;)Lemt;

    .line 30
    .line 31
    .line 32
    move-result-object v3

    .line 33
    if-eqz v3, :cond_0

    .line 34
    .line 35
    invoke-virtual {v0, v2, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    :cond_0
    goto :goto_0

    .line 39
    :cond_1
    const/4 p0, 0x1

    .line 40
    invoke-virtual {v0, p0}, Lwza;->f(Z)Lwze;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method

.method public static u(Ljava/lang/CharSequence;)Z
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    const/4 p0, 0x1

    .line 12
    :goto_0
    return p0
.end method

.method public static v(Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    const-string v0, "lib"

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const-string v0, ".so"

    .line 10
    .line 11
    invoke-virtual {p0, v0}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    :cond_0
    invoke-static {p0}, Ljava/lang/System;->mapLibraryName(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    :cond_1
    return-object p0
.end method

.method public static w(Ljava/io/Closeable;)V
    .locals 0

    .line 1
    if-eqz p0, :cond_0

    .line 2
    .line 3
    :try_start_0
    invoke-interface {p0}, Ljava/io/Closeable;->close()V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 4
    .line 5
    .line 6
    :catch_0
    :cond_0
    return-void
.end method

.method public static x(Landroid/content/Context;)[Ljava/lang/String;
    .locals 4

    .line 1
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationInfo()Landroid/content/pm/ApplicationInfo;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    iget-object v0, p0, Landroid/content/pm/ApplicationInfo;->splitSourceDirs:[Ljava/lang/String;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object v0, p0, Landroid/content/pm/ApplicationInfo;->splitSourceDirs:[Ljava/lang/String;

    .line 10
    .line 11
    array-length v0, v0

    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Landroid/content/pm/ApplicationInfo;->splitSourceDirs:[Ljava/lang/String;

    .line 15
    .line 16
    array-length v0, v0

    .line 17
    const/4 v1, 0x1

    .line 18
    add-int/2addr v0, v1

    .line 19
    new-array v0, v0, [Ljava/lang/String;

    .line 20
    .line 21
    iget-object v2, p0, Landroid/content/pm/ApplicationInfo;->sourceDir:Ljava/lang/String;

    .line 22
    .line 23
    const/4 v3, 0x0

    .line 24
    aput-object v2, v0, v3

    .line 25
    .line 26
    iget-object v2, p0, Landroid/content/pm/ApplicationInfo;->splitSourceDirs:[Ljava/lang/String;

    .line 27
    .line 28
    iget-object p0, p0, Landroid/content/pm/ApplicationInfo;->splitSourceDirs:[Ljava/lang/String;

    .line 29
    .line 30
    array-length p0, p0

    .line 31
    invoke-static {v2, v3, v0, v1, p0}, Ljava/lang/System;->arraycopy(Ljava/lang/Object;ILjava/lang/Object;II)V

    .line 32
    .line 33
    .line 34
    return-object v0

    .line 35
    :cond_0
    iget-object p0, p0, Landroid/content/pm/ApplicationInfo;->sourceDir:Ljava/lang/String;

    .line 36
    .line 37
    filled-new-array {p0}, [Ljava/lang/String;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    return-object p0
.end method

.method public static y(Ljava/lang/String;)I
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, -0x28779bbb    # -2.9992847E14f

    .line 6
    .line 7
    .line 8
    if-eq v0, v1, :cond_7

    .line 9
    .line 10
    const/16 v1, 0xc6a

    .line 11
    .line 12
    if-eq v0, v1, :cond_6

    .line 13
    .line 14
    const/16 v1, 0xca8

    .line 15
    .line 16
    if-eq v0, v1, :cond_5

    .line 17
    .line 18
    const/16 v1, 0xcb3

    .line 19
    .line 20
    if-eq v0, v1, :cond_4

    .line 21
    .line 22
    const/16 v1, 0xd25

    .line 23
    .line 24
    if-eq v0, v1, :cond_3

    .line 25
    .line 26
    const/16 v1, 0xda0

    .line 27
    .line 28
    if-eq v0, v1, :cond_2

    .line 29
    .line 30
    const/16 v1, 0xdf3

    .line 31
    .line 32
    if-eq v0, v1, :cond_1

    .line 33
    .line 34
    const/16 v1, 0xe04

    .line 35
    .line 36
    if-eq v0, v1, :cond_0

    .line 37
    .line 38
    const/16 v1, 0xe08

    .line 39
    .line 40
    if-ne v0, v1, :cond_8

    .line 41
    .line 42
    const-string v0, "px"

    .line 43
    .line 44
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 45
    .line 46
    .line 47
    move-result p0

    .line 48
    if-eqz p0, :cond_8

    .line 49
    .line 50
    const/4 p0, 0x1

    .line 51
    goto :goto_0

    .line 52
    :cond_0
    const-string v0, "pt"

    .line 53
    .line 54
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result p0

    .line 58
    if-eqz p0, :cond_8

    .line 59
    .line 60
    const/4 p0, 0x7

    .line 61
    goto :goto_0

    .line 62
    :cond_1
    const-string v0, "pc"

    .line 63
    .line 64
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    move-result p0

    .line 68
    if-eqz p0, :cond_8

    .line 69
    .line 70
    const/16 p0, 0x8

    .line 71
    .line 72
    goto :goto_0

    .line 73
    :cond_2
    const-string v0, "mm"

    .line 74
    .line 75
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 76
    .line 77
    .line 78
    move-result p0

    .line 79
    if-eqz p0, :cond_8

    .line 80
    .line 81
    const/4 p0, 0x6

    .line 82
    goto :goto_0

    .line 83
    :cond_3
    const-string v0, "in"

    .line 84
    .line 85
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    if-eqz p0, :cond_8

    .line 90
    .line 91
    const/4 p0, 0x4

    .line 92
    goto :goto_0

    .line 93
    :cond_4
    const-string v0, "ex"

    .line 94
    .line 95
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 96
    .line 97
    .line 98
    move-result p0

    .line 99
    if-eqz p0, :cond_8

    .line 100
    .line 101
    const/4 p0, 0x3

    .line 102
    goto :goto_0

    .line 103
    :cond_5
    const-string v0, "em"

    .line 104
    .line 105
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 106
    .line 107
    .line 108
    move-result p0

    .line 109
    if-eqz p0, :cond_8

    .line 110
    .line 111
    const/4 p0, 0x2

    .line 112
    goto :goto_0

    .line 113
    :cond_6
    const-string v0, "cm"

    .line 114
    .line 115
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 116
    .line 117
    .line 118
    move-result p0

    .line 119
    if-eqz p0, :cond_8

    .line 120
    .line 121
    const/4 p0, 0x5

    .line 122
    goto :goto_0

    .line 123
    :cond_7
    const-string v0, "percent"

    .line 124
    .line 125
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result p0

    .line 129
    if-eqz p0, :cond_8

    .line 130
    .line 131
    const/16 p0, 0x9

    .line 132
    .line 133
    :goto_0
    return p0

    .line 134
    :cond_8
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 135
    .line 136
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 137
    .line 138
    .line 139
    throw p0
.end method

.method public static synthetic z(Ljava/io/RandomAccessFile;)Ljava/nio/channels/FileChannel;
    .locals 0

    .line 1
    invoke-virtual {p0}, Ljava/io/RandomAccessFile;->getChannel()Ljava/nio/channels/FileChannel;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lj$/nio/channels/DesugarChannels;->convertMaybeLegacyFileChannelFromLibrary(Ljava/nio/channels/FileChannel;)Ljava/nio/channels/FileChannel;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method
