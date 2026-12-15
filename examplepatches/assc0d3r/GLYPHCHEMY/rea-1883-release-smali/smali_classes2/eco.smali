.class public final Leco;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Ldwa;

.field public static final b:Ldwa;

.field public static final c:Ldwa;

.field public static final d:Ldwa;

.field public static final e:Ldwa;

.field public static final f:Ldwa;

.field public static final g:Lecn;

.field private static final k:Ljava/util/Queue;


# instance fields
.field public final h:Ljava/util/List;

.field public final i:Ldyz;

.field public final j:Llhc;

.field private final l:Ldys;

.field private final m:Landroid/util/DisplayMetrics;

.field private final n:Lecx;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    sget-object v0, Ldvm;->c:Ldvm;

    .line 2
    .line 3
    new-instance v1, Ldwa;

    .line 4
    .line 5
    sget-object v2, Ldwa;->a:Ldvz;

    .line 6
    .line 7
    const-string v3, "com.bumptech.glide.load.resource.bitmap.Downsampler.DecodeFormat"

    .line 8
    .line 9
    invoke-direct {v1, v3, v0, v2}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 10
    .line 11
    .line 12
    sput-object v1, Leco;->a:Ldwa;

    .line 13
    .line 14
    new-instance v0, Ldwa;

    .line 15
    .line 16
    sget-object v1, Ldwa;->a:Ldvz;

    .line 17
    .line 18
    const-string v2, "com.bumptech.glide.load.resource.bitmap.Downsampler.PreferredColorSpace"

    .line 19
    .line 20
    const/4 v3, 0x0

    .line 21
    invoke-direct {v0, v2, v3, v1}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Leco;->b:Ldwa;

    .line 25
    .line 26
    sget-object v0, Lecl;->b:Lecl;

    .line 27
    .line 28
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 29
    .line 30
    new-instance v1, Ldwa;

    .line 31
    .line 32
    sget-object v2, Ldwa;->a:Ldvz;

    .line 33
    .line 34
    const-string v3, "com.bumptech.glide.load.resource.bitmap.Downsampler.FixBitmapSize"

    .line 35
    .line 36
    invoke-direct {v1, v3, v0, v2}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 37
    .line 38
    .line 39
    sput-object v1, Leco;->c:Ldwa;

    .line 40
    .line 41
    new-instance v1, Ldwa;

    .line 42
    .line 43
    sget-object v2, Ldwa;->a:Ldvz;

    .line 44
    .line 45
    const-string v3, "com.bumptech.glide.load.resource.bitmap.Downsampler.AllowHardwareDecode"

    .line 46
    .line 47
    invoke-direct {v1, v3, v0, v2}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 48
    .line 49
    .line 50
    sput-object v1, Leco;->d:Ldwa;

    .line 51
    .line 52
    new-instance v1, Ldwa;

    .line 53
    .line 54
    sget-object v2, Ldwa;->a:Ldvz;

    .line 55
    .line 56
    const-string v3, "com.bumptech.glide.load.resource.bitmap.Downsampler.BypassTransformationsForHardwareBitmaps"

    .line 57
    .line 58
    invoke-direct {v1, v3, v0, v2}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 59
    .line 60
    .line 61
    sput-object v1, Leco;->e:Ldwa;

    .line 62
    .line 63
    new-instance v1, Ldwa;

    .line 64
    .line 65
    sget-object v2, Ldwa;->a:Ldvz;

    .line 66
    .line 67
    const-string v3, "com.bumptech.glide.load.resource.bitmap.Downsampler.IsExifOrientationRequired"

    .line 68
    .line 69
    invoke-direct {v1, v3, v0, v2}, Ldwa;-><init>(Ljava/lang/String;Ljava/lang/Object;Ldvz;)V

    .line 70
    .line 71
    .line 72
    sput-object v1, Leco;->f:Ldwa;

    .line 73
    .line 74
    new-instance v0, Ljava/util/HashSet;

    .line 75
    .line 76
    const-string v1, "image/x-ico"

    .line 77
    .line 78
    const-string v2, "image/vnd.wap.wbmp"

    .line 79
    .line 80
    filled-new-array {v2, v1}, [Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v1

    .line 84
    invoke-static {v1}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    invoke-direct {v0, v1}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 89
    .line 90
    .line 91
    invoke-static {v0}, Lj$/util/DesugarCollections;->unmodifiableSet(Ljava/util/Set;)Ljava/util/Set;

    .line 92
    .line 93
    .line 94
    new-instance v0, Lecm;

    .line 95
    .line 96
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 97
    .line 98
    .line 99
    sput-object v0, Leco;->g:Lecn;

    .line 100
    .line 101
    sget-object v0, Lehk;->a:[C

    .line 102
    .line 103
    new-instance v0, Ljava/util/ArrayDeque;

    .line 104
    .line 105
    const/4 v1, 0x0

    .line 106
    invoke-direct {v0, v1}, Ljava/util/ArrayDeque;-><init>(I)V

    .line 107
    .line 108
    .line 109
    sput-object v0, Leco;->k:Ljava/util/Queue;

    .line 110
    .line 111
    return-void
.end method

.method public constructor <init>(Ljava/util/List;Landroid/util/DisplayMetrics;Ldys;Ldyz;Llhc;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lecx;->a()Lecx;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Leco;->n:Lecx;

    .line 9
    .line 10
    iput-object p1, p0, Leco;->h:Ljava/util/List;

    .line 11
    .line 12
    invoke-static {p2}, Ldtk;->q(Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    iput-object p2, p0, Leco;->m:Landroid/util/DisplayMetrics;

    .line 16
    .line 17
    invoke-static {p3}, Ldtk;->q(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    iput-object p3, p0, Leco;->l:Ldys;

    .line 21
    .line 22
    invoke-static {p4}, Ldtk;->q(Ljava/lang/Object;)V

    .line 23
    .line 24
    .line 25
    iput-object p4, p0, Leco;->i:Ldyz;

    .line 26
    .line 27
    iput-object p5, p0, Leco;->j:Llhc;

    .line 28
    .line 29
    return-void
.end method

.method private static b(D)I
    .locals 3

    .line 1
    const-wide/high16 v0, 0x3ff0000000000000L    # 1.0

    .line 2
    .line 3
    cmpg-double v2, p0, v0

    .line 4
    .line 5
    if-lez v2, :cond_0

    .line 6
    .line 7
    div-double p0, v0, p0

    .line 8
    .line 9
    :cond_0
    const-wide v0, 0x41dfffffffc00000L    # 2.147483647E9

    .line 10
    .line 11
    .line 12
    .line 13
    .line 14
    mul-double/2addr p0, v0

    .line 15
    invoke-static {p0, p1}, Ljava/lang/Math;->round(D)J

    .line 16
    .line 17
    .line 18
    move-result-wide p0

    .line 19
    long-to-int p0, p0

    .line 20
    return p0
.end method

.method private static c(D)I
    .locals 2

    .line 1
    const-wide/high16 v0, 0x3fe0000000000000L    # 0.5

    .line 2
    .line 3
    add-double/2addr p0, v0

    .line 4
    double-to-int p0, p0

    .line 5
    return p0
.end method

.method private static d(Leda;Landroid/graphics/BitmapFactory$Options;Lecn;Ldys;)Landroid/graphics/Bitmap;
    .locals 13

    .line 1
    const-string v1, "["

    .line 2
    .line 3
    const-string v2, "Exception decoding bitmap, outWidth: "

    .line 4
    .line 5
    const-string v3, " ("

    .line 6
    .line 7
    iget-boolean v0, p1, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p2}, Lecn;->b()V

    .line 12
    .line 13
    .line 14
    invoke-interface {p0}, Leda;->d()V

    .line 15
    .line 16
    .line 17
    :cond_0
    iget v4, p1, Landroid/graphics/BitmapFactory$Options;->outWidth:I

    .line 18
    .line 19
    iget v5, p1, Landroid/graphics/BitmapFactory$Options;->outHeight:I

    .line 20
    .line 21
    iget-object v6, p1, Landroid/graphics/BitmapFactory$Options;->outMimeType:Ljava/lang/String;

    .line 22
    .line 23
    sget-object v0, Ledk;->c:Ljava/util/concurrent/locks/Lock;

    .line 24
    .line 25
    invoke-interface {v0}, Ljava/util/concurrent/locks/Lock;->lock()V

    .line 26
    .line 27
    .line 28
    :try_start_0
    invoke-interface/range {p0 .. p1}, Leda;->b(Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap;

    .line 29
    .line 30
    .line 31
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    goto/16 :goto_1

    .line 33
    .line 34
    :catch_0
    move-exception v0

    .line 35
    :try_start_1
    new-instance v7, Ljava/io/IOException;

    .line 36
    .line 37
    iget-object v8, p1, Landroid/graphics/BitmapFactory$Options;->inBitmap:Landroid/graphics/Bitmap;

    .line 38
    .line 39
    const/4 v9, 0x0

    .line 40
    if-nez v8, :cond_1

    .line 41
    .line 42
    move-object v1, v9

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getAllocationByteCount()I

    .line 45
    .line 46
    .line 47
    move-result v10

    .line 48
    new-instance v11, Ljava/lang/StringBuilder;

    .line 49
    .line 50
    invoke-direct {v11, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-virtual {v11, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    const/16 v3, 0x29

    .line 57
    .line 58
    invoke-virtual {v11, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 59
    .line 60
    .line 61
    invoke-virtual {v11}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v3

    .line 65
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getWidth()I

    .line 66
    .line 67
    .line 68
    move-result v10

    .line 69
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getHeight()I

    .line 70
    .line 71
    .line 72
    move-result v11

    .line 73
    invoke-virtual {v8}, Landroid/graphics/Bitmap;->getConfig()Landroid/graphics/Bitmap$Config;

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    invoke-static {v8}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v8

    .line 81
    new-instance v12, Ljava/lang/StringBuilder;

    .line 82
    .line 83
    invoke-direct {v12, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 84
    .line 85
    .line 86
    invoke-virtual {v12, v10}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    const/16 v1, 0x78

    .line 90
    .line 91
    invoke-virtual {v12, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 92
    .line 93
    .line 94
    invoke-virtual {v12, v11}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    const-string v1, "] "

    .line 98
    .line 99
    invoke-virtual {v12, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {v12, v8}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {v12, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 106
    .line 107
    .line 108
    invoke-virtual {v12}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 109
    .line 110
    .line 111
    move-result-object v1

    .line 112
    :goto_0
    new-instance v3, Ljava/lang/StringBuilder;

    .line 113
    .line 114
    invoke-direct {v3, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 118
    .line 119
    .line 120
    const-string v2, ", outHeight: "

    .line 121
    .line 122
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 123
    .line 124
    .line 125
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 126
    .line 127
    .line 128
    const-string v2, ", outMimeType: "

    .line 129
    .line 130
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 131
    .line 132
    .line 133
    invoke-virtual {v3, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 134
    .line 135
    .line 136
    const-string v2, ", inBitmap: "

    .line 137
    .line 138
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 139
    .line 140
    .line 141
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 142
    .line 143
    .line 144
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v1

    .line 148
    invoke-direct {v7, v1, v0}, Ljava/io/IOException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 149
    .line 150
    .line 151
    iget-object v0, p1, Landroid/graphics/BitmapFactory$Options;->inBitmap:Landroid/graphics/Bitmap;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 152
    .line 153
    if-eqz v0, :cond_2

    .line 154
    .line 155
    :try_start_2
    iget-object v0, p1, Landroid/graphics/BitmapFactory$Options;->inBitmap:Landroid/graphics/Bitmap;

    .line 156
    .line 157
    move-object/from16 v1, p3

    .line 158
    .line 159
    invoke-interface {v1, v0}, Ldys;->d(Landroid/graphics/Bitmap;)V

    .line 160
    .line 161
    .line 162
    iput-object v9, p1, Landroid/graphics/BitmapFactory$Options;->inBitmap:Landroid/graphics/Bitmap;

    .line 163
    .line 164
    invoke-static/range {p0 .. p3}, Leco;->d(Leda;Landroid/graphics/BitmapFactory$Options;Lecn;Ldys;)Landroid/graphics/Bitmap;

    .line 165
    .line 166
    .line 167
    move-result-object p0
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 168
    :goto_1
    sget-object p1, Ledk;->c:Ljava/util/concurrent/locks/Lock;

    .line 169
    .line 170
    invoke-interface {p1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 171
    .line 172
    .line 173
    return-object p0

    .line 174
    :catch_1
    :try_start_3
    throw v7

    .line 175
    :cond_2
    throw v7
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 176
    :catchall_0
    move-exception v0

    .line 177
    move-object p0, v0

    .line 178
    sget-object p1, Ledk;->c:Ljava/util/concurrent/locks/Lock;

    .line 179
    .line 180
    invoke-interface {p1}, Ljava/util/concurrent/locks/Lock;->unlock()V

    .line 181
    .line 182
    .line 183
    throw p0
.end method

.method private static declared-synchronized e()Landroid/graphics/BitmapFactory$Options;
    .locals 3

    .line 1
    const-class v0, Leco;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Leco;->k:Ljava/util/Queue;

    .line 5
    .line 6
    monitor-enter v1
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 7
    :try_start_1
    invoke-interface {v1}, Ljava/util/Queue;->poll()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    check-cast v2, Landroid/graphics/BitmapFactory$Options;

    .line 12
    .line 13
    monitor-exit v1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    :try_start_2
    new-instance v2, Landroid/graphics/BitmapFactory$Options;

    .line 17
    .line 18
    invoke-direct {v2}, Landroid/graphics/BitmapFactory$Options;-><init>()V

    .line 19
    .line 20
    .line 21
    invoke-static {v2}, Leco;->g(Landroid/graphics/BitmapFactory$Options;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 22
    .line 23
    .line 24
    :cond_0
    monitor-exit v0

    .line 25
    return-object v2

    .line 26
    :goto_0
    :try_start_3
    monitor-exit v1
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 27
    :try_start_4
    throw v2

    .line 28
    :catchall_0
    move-exception v2

    .line 29
    goto :goto_0

    .line 30
    :goto_1
    monitor-exit v0
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 31
    throw v1

    .line 32
    :catchall_1
    move-exception v1

    .line 33
    goto :goto_1
.end method

.method private static f(Landroid/graphics/BitmapFactory$Options;)V
    .locals 1

    .line 1
    invoke-static {p0}, Leco;->g(Landroid/graphics/BitmapFactory$Options;)V

    .line 2
    .line 3
    .line 4
    sget-object v0, Leco;->k:Ljava/util/Queue;

    .line 5
    .line 6
    monitor-enter v0

    .line 7
    :try_start_0
    invoke-interface {v0, p0}, Ljava/util/Queue;->offer(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    monitor-exit v0

    .line 11
    return-void

    .line 12
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 13
    throw p0

    .line 14
    :catchall_0
    move-exception p0

    .line 15
    goto :goto_0
.end method

.method private static g(Landroid/graphics/BitmapFactory$Options;)V
    .locals 3

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Landroid/graphics/BitmapFactory$Options;->inTempStorage:[B

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    iput-boolean v1, p0, Landroid/graphics/BitmapFactory$Options;->inDither:Z

    .line 6
    .line 7
    iput-boolean v1, p0, Landroid/graphics/BitmapFactory$Options;->inScaled:Z

    .line 8
    .line 9
    const/4 v2, 0x1

    .line 10
    iput v2, p0, Landroid/graphics/BitmapFactory$Options;->inSampleSize:I

    .line 11
    .line 12
    iput-object v0, p0, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 13
    .line 14
    iput-boolean v1, p0, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 15
    .line 16
    iput v1, p0, Landroid/graphics/BitmapFactory$Options;->inDensity:I

    .line 17
    .line 18
    iput v1, p0, Landroid/graphics/BitmapFactory$Options;->inTargetDensity:I

    .line 19
    .line 20
    invoke-static {p0, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/BitmapFactory$Options;Landroid/graphics/ColorSpace;)V

    .line 21
    .line 22
    .line 23
    invoke-static {p0, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m$1(Landroid/graphics/BitmapFactory$Options;Landroid/graphics/ColorSpace;)V

    .line 24
    .line 25
    .line 26
    invoke-static {p0, v0}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/BitmapFactory$Options;Landroid/graphics/Bitmap$Config;)V

    .line 27
    .line 28
    .line 29
    iput v1, p0, Landroid/graphics/BitmapFactory$Options;->outWidth:I

    .line 30
    .line 31
    iput v1, p0, Landroid/graphics/BitmapFactory$Options;->outHeight:I

    .line 32
    .line 33
    iput-object v0, p0, Landroid/graphics/BitmapFactory$Options;->outMimeType:Ljava/lang/String;

    .line 34
    .line 35
    iput-object v0, p0, Landroid/graphics/BitmapFactory$Options;->inBitmap:Landroid/graphics/Bitmap;

    .line 36
    .line 37
    iput-boolean v2, p0, Landroid/graphics/BitmapFactory$Options;->inMutable:Z

    .line 38
    .line 39
    return-void
.end method

.method private static h(I)Z
    .locals 1

    .line 1
    const/16 v0, 0x5a

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    const/16 v0, 0x10e

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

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

.method private static i(Landroid/graphics/BitmapFactory$Options;)Z
    .locals 1

    .line 1
    iget v0, p0, Landroid/graphics/BitmapFactory$Options;->inTargetDensity:I

    .line 2
    .line 3
    if-lez v0, :cond_0

    .line 4
    .line 5
    iget v0, p0, Landroid/graphics/BitmapFactory$Options;->inDensity:I

    .line 6
    .line 7
    if-lez v0, :cond_0

    .line 8
    .line 9
    iget v0, p0, Landroid/graphics/BitmapFactory$Options;->inTargetDensity:I

    .line 10
    .line 11
    iget p0, p0, Landroid/graphics/BitmapFactory$Options;->inDensity:I

    .line 12
    .line 13
    if-eq v0, p0, :cond_0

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

.method private static j(Leda;Landroid/graphics/BitmapFactory$Options;Lecn;Ldys;)[I
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p1, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 3
    .line 4
    invoke-static {p0, p1, p2, p3}, Leco;->d(Leda;Landroid/graphics/BitmapFactory$Options;Lecn;Ldys;)Landroid/graphics/Bitmap;

    .line 5
    .line 6
    .line 7
    const/4 p0, 0x0

    .line 8
    iput-boolean p0, p1, Landroid/graphics/BitmapFactory$Options;->inJustDecodeBounds:Z

    .line 9
    .line 10
    iget p0, p1, Landroid/graphics/BitmapFactory$Options;->outWidth:I

    .line 11
    .line 12
    iget p1, p1, Landroid/graphics/BitmapFactory$Options;->outHeight:I

    .line 13
    .line 14
    filled-new-array {p0, p1}, [I

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method


# virtual methods
.method public final a(Leda;IILdwb;Lecn;)Ldyk;
    .locals 26

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v0, p1

    .line 4
    .line 5
    move-object/from16 v2, p4

    .line 6
    .line 7
    move-object/from16 v3, p5

    .line 8
    .line 9
    const-string v4, "Cannot scale with factor: "

    .line 10
    .line 11
    iget-object v5, v1, Leco;->i:Ldyz;

    .line 12
    .line 13
    const/high16 v6, 0x10000

    .line 14
    .line 15
    const-class v7, [B

    .line 16
    .line 17
    invoke-virtual {v5, v6, v7}, Ldyz;->a(ILjava/lang/Class;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v5

    .line 21
    check-cast v5, [B

    .line 22
    .line 23
    invoke-static {}, Leco;->e()Landroid/graphics/BitmapFactory$Options;

    .line 24
    .line 25
    .line 26
    move-result-object v6

    .line 27
    iput-object v5, v6, Landroid/graphics/BitmapFactory$Options;->inTempStorage:[B

    .line 28
    .line 29
    sget-object v7, Leco;->a:Ldwa;

    .line 30
    .line 31
    invoke-virtual {v2, v7}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    check-cast v7, Ldvm;

    .line 36
    .line 37
    sget-object v8, Leco;->b:Ldwa;

    .line 38
    .line 39
    invoke-virtual {v2, v8}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 40
    .line 41
    .line 42
    move-result-object v8

    .line 43
    check-cast v8, Ldwc;

    .line 44
    .line 45
    sget-object v9, Lecl;->g:Ldwa;

    .line 46
    .line 47
    invoke-virtual {v2, v9}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 48
    .line 49
    .line 50
    move-result-object v9

    .line 51
    check-cast v9, Lecl;

    .line 52
    .line 53
    sget-object v10, Lecl;->f:Lecl;

    .line 54
    .line 55
    if-ne v9, v10, :cond_0

    .line 56
    .line 57
    iget-object v10, v1, Leco;->j:Llhc;

    .line 58
    .line 59
    if-eqz v10, :cond_0

    .line 60
    .line 61
    const-class v11, Lduc;

    .line 62
    .line 63
    invoke-virtual {v10, v11}, Llhc;->s(Ljava/lang/Class;)Z

    .line 64
    .line 65
    .line 66
    move-result v10

    .line 67
    if-eqz v10, :cond_0

    .line 68
    .line 69
    sget-object v9, Lecl;->c:Lecl;

    .line 70
    .line 71
    :cond_0
    sget-object v10, Leco;->c:Ldwa;

    .line 72
    .line 73
    invoke-virtual {v2, v10}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v10

    .line 77
    check-cast v10, Ljava/lang/Boolean;

    .line 78
    .line 79
    invoke-virtual {v10}, Ljava/lang/Boolean;->booleanValue()Z

    .line 80
    .line 81
    .line 82
    move-result v10

    .line 83
    sget-object v11, Leco;->d:Ldwa;

    .line 84
    .line 85
    invoke-virtual {v2, v11}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object v12

    .line 89
    const/4 v13, 0x1

    .line 90
    const/4 v14, 0x0

    .line 91
    if-eqz v12, :cond_1

    .line 92
    .line 93
    invoke-virtual {v2, v11}, Ldwb;->b(Ldwa;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v2

    .line 97
    check-cast v2, Ljava/lang/Boolean;

    .line 98
    .line 99
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 100
    .line 101
    .line 102
    move-result v2

    .line 103
    if-eqz v2, :cond_1

    .line 104
    .line 105
    move v2, v13

    .line 106
    goto :goto_0

    .line 107
    :cond_1
    move v2, v14

    .line 108
    :goto_0
    :try_start_0
    sget-wide v11, Lehf;->a:D

    .line 109
    .line 110
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtimeNanos()J

    .line 111
    .line 112
    .line 113
    iget-object v11, v1, Leco;->l:Ldys;

    .line 114
    .line 115
    invoke-static {v0, v6, v3, v11}, Leco;->j(Leda;Landroid/graphics/BitmapFactory$Options;Lecn;Ldys;)[I

    .line 116
    .line 117
    .line 118
    move-result-object v12

    .line 119
    aget v15, v12, v14

    .line 120
    .line 121
    aget v12, v12, v13

    .line 122
    .line 123
    move/from16 v16, v14

    .line 124
    .line 125
    iget-object v14, v6, Landroid/graphics/BitmapFactory$Options;->outMimeType:Ljava/lang/String;

    .line 126
    .line 127
    const/4 v14, -0x1

    .line 128
    if-eq v15, v14, :cond_2

    .line 129
    .line 130
    if-ne v12, v14, :cond_3

    .line 131
    .line 132
    move v12, v14

    .line 133
    :cond_2
    move/from16 v2, v16

    .line 134
    .line 135
    :cond_3
    invoke-interface {v0}, Leda;->a()I

    .line 136
    .line 137
    .line 138
    move-result v14

    .line 139
    sget-object v17, Ledk;->a:Landroid/graphics/Paint;

    .line 140
    .line 141
    packed-switch v14, :pswitch_data_0

    .line 142
    .line 143
    .line 144
    move/from16 v17, v16

    .line 145
    .line 146
    goto :goto_1

    .line 147
    :pswitch_0
    const/16 v17, 0x10e

    .line 148
    .line 149
    goto :goto_1

    .line 150
    :pswitch_1
    const/16 v17, 0x5a

    .line 151
    .line 152
    goto :goto_1

    .line 153
    :pswitch_2
    const/16 v17, 0xb4

    .line 154
    .line 155
    :goto_1
    invoke-static {v14}, Ledk;->f(I)Z

    .line 156
    .line 157
    .line 158
    move-result v13

    .line 159
    move/from16 v19, v10

    .line 160
    .line 161
    const/high16 v10, -0x80000000

    .line 162
    .line 163
    move/from16 p4, v14

    .line 164
    .line 165
    move/from16 v14, p2

    .line 166
    .line 167
    if-ne v14, v10, :cond_5

    .line 168
    .line 169
    invoke-static/range {v17 .. v17}, Leco;->h(I)Z

    .line 170
    .line 171
    .line 172
    move-result v14
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 173
    move-object/from16 v20, v5

    .line 174
    .line 175
    if-eqz v14, :cond_4

    .line 176
    .line 177
    move v14, v12

    .line 178
    goto :goto_2

    .line 179
    :cond_4
    move v14, v15

    .line 180
    goto :goto_2

    .line 181
    :cond_5
    move-object/from16 v20, v5

    .line 182
    .line 183
    :goto_2
    move/from16 v5, p3

    .line 184
    .line 185
    if-ne v5, v10, :cond_7

    .line 186
    .line 187
    :try_start_1
    invoke-static/range {v17 .. v17}, Leco;->h(I)Z

    .line 188
    .line 189
    .line 190
    move-result v5

    .line 191
    if-eqz v5, :cond_6

    .line 192
    .line 193
    move v5, v15

    .line 194
    goto :goto_3

    .line 195
    :cond_6
    move v5, v12

    .line 196
    :cond_7
    :goto_3
    invoke-interface {v0}, Leda;->c()Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 197
    .line 198
    .line 199
    move-result-object v10

    .line 200
    if-lez v15, :cond_11

    .line 201
    .line 202
    if-lez v12, :cond_11

    .line 203
    .line 204
    move-object/from16 v21, v8

    .line 205
    .line 206
    invoke-static/range {v17 .. v17}, Leco;->h(I)Z

    .line 207
    .line 208
    .line 209
    move-result v8

    .line 210
    move-object/from16 v17, v7

    .line 211
    .line 212
    const/4 v7, 0x1

    .line 213
    move/from16 v22, v2

    .line 214
    .line 215
    if-eq v7, v8, :cond_8

    .line 216
    .line 217
    move v2, v12

    .line 218
    goto :goto_4

    .line 219
    :cond_8
    move v2, v15

    .line 220
    :goto_4
    if-eq v7, v8, :cond_9

    .line 221
    .line 222
    move v7, v15

    .line 223
    goto :goto_5

    .line 224
    :cond_9
    move v7, v12

    .line 225
    :goto_5
    invoke-virtual {v9, v7, v2, v14, v5}, Lecl;->a(IIII)F

    .line 226
    .line 227
    .line 228
    move-result v8

    .line 229
    const/16 v23, 0x0

    .line 230
    .line 231
    cmpg-float v23, v8, v23

    .line 232
    .line 233
    if-lez v23, :cond_10

    .line 234
    .line 235
    invoke-virtual {v9, v7, v2, v14, v5}, Lecl;->b(IIII)V

    .line 236
    .line 237
    .line 238
    int-to-float v4, v7

    .line 239
    move/from16 v23, v4

    .line 240
    .line 241
    mul-float v4, v8, v23

    .line 242
    .line 243
    move/from16 v24, v12

    .line 244
    .line 245
    move/from16 v25, v13

    .line 246
    .line 247
    float-to-double v12, v4

    .line 248
    invoke-static {v12, v13}, Leco;->c(D)I

    .line 249
    .line 250
    .line 251
    move-result v4

    .line 252
    int-to-float v12, v2

    .line 253
    mul-float/2addr v8, v12

    .line 254
    move v13, v7

    .line 255
    float-to-double v7, v8

    .line 256
    invoke-static {v7, v8}, Leco;->c(D)I

    .line 257
    .line 258
    .line 259
    move-result v7

    .line 260
    div-int v4, v13, v4

    .line 261
    .line 262
    div-int v7, v2, v7

    .line 263
    .line 264
    invoke-static {v4, v7}, Ljava/lang/Math;->min(II)I

    .line 265
    .line 266
    .line 267
    move-result v4

    .line 268
    invoke-static {v4}, Ljava/lang/Integer;->highestOneBit(I)I

    .line 269
    .line 270
    .line 271
    move-result v4

    .line 272
    const/4 v7, 0x1

    .line 273
    invoke-static {v7, v4}, Ljava/lang/Math;->max(II)I

    .line 274
    .line 275
    .line 276
    move-result v4

    .line 277
    iput v4, v6, Landroid/graphics/BitmapFactory$Options;->inSampleSize:I

    .line 278
    .line 279
    sget-object v7, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->JPEG:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 280
    .line 281
    if-ne v10, v7, :cond_a

    .line 282
    .line 283
    const/16 v2, 0x8

    .line 284
    .line 285
    invoke-static {v4, v2}, Ljava/lang/Math;->min(II)I

    .line 286
    .line 287
    .line 288
    move-result v7

    .line 289
    int-to-float v7, v7

    .line 290
    div-float v8, v23, v7

    .line 291
    .line 292
    float-to-double v10, v8

    .line 293
    invoke-static {v10, v11}, Ljava/lang/Math;->ceil(D)D

    .line 294
    .line 295
    .line 296
    move-result-wide v10

    .line 297
    double-to-int v8, v10

    .line 298
    div-float/2addr v12, v7

    .line 299
    float-to-double v10, v12

    .line 300
    invoke-static {v10, v11}, Ljava/lang/Math;->ceil(D)D

    .line 301
    .line 302
    .line 303
    move-result-wide v10

    .line 304
    double-to-int v7, v10

    .line 305
    div-int/2addr v4, v2

    .line 306
    if-lez v4, :cond_e

    .line 307
    .line 308
    div-int/2addr v8, v4

    .line 309
    div-int/2addr v7, v4

    .line 310
    goto :goto_6

    .line 311
    :cond_a
    sget-object v7, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->PNG:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 312
    .line 313
    if-eq v10, v7, :cond_d

    .line 314
    .line 315
    sget-object v7, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->PNG_A:Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 316
    .line 317
    if-eq v10, v7, :cond_d

    .line 318
    .line 319
    invoke-virtual {v10}, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->isWebp()Z

    .line 320
    .line 321
    .line 322
    move-result v7

    .line 323
    if-eqz v7, :cond_b

    .line 324
    .line 325
    int-to-float v2, v4

    .line 326
    div-float v4, v23, v2

    .line 327
    .line 328
    invoke-static {v4}, Ljava/lang/Math;->round(F)I

    .line 329
    .line 330
    .line 331
    move-result v8

    .line 332
    div-float/2addr v12, v2

    .line 333
    invoke-static {v12}, Ljava/lang/Math;->round(F)I

    .line 334
    .line 335
    .line 336
    move-result v7

    .line 337
    goto :goto_6

    .line 338
    :cond_b
    rem-int v7, v13, v4

    .line 339
    .line 340
    if-nez v7, :cond_c

    .line 341
    .line 342
    rem-int v7, v2, v4

    .line 343
    .line 344
    if-nez v7, :cond_c

    .line 345
    .line 346
    div-int v8, v13, v4

    .line 347
    .line 348
    div-int v7, v2, v4

    .line 349
    .line 350
    goto :goto_6

    .line 351
    :cond_c
    invoke-static {v0, v6, v3, v11}, Leco;->j(Leda;Landroid/graphics/BitmapFactory$Options;Lecn;Ldys;)[I

    .line 352
    .line 353
    .line 354
    move-result-object v2

    .line 355
    aget v8, v2, v16

    .line 356
    .line 357
    const/16 v18, 0x1

    .line 358
    .line 359
    aget v7, v2, v18

    .line 360
    .line 361
    goto :goto_6

    .line 362
    :cond_d
    int-to-float v2, v4

    .line 363
    div-float v4, v23, v2

    .line 364
    .line 365
    float-to-double v7, v4

    .line 366
    invoke-static {v7, v8}, Ljava/lang/Math;->floor(D)D

    .line 367
    .line 368
    .line 369
    move-result-wide v7

    .line 370
    double-to-int v8, v7

    .line 371
    div-float/2addr v12, v2

    .line 372
    float-to-double v10, v12

    .line 373
    invoke-static {v10, v11}, Ljava/lang/Math;->floor(D)D

    .line 374
    .line 375
    .line 376
    move-result-wide v10

    .line 377
    double-to-int v7, v10

    .line 378
    :cond_e
    :goto_6
    invoke-virtual {v9, v8, v7, v14, v5}, Lecl;->a(IIII)F

    .line 379
    .line 380
    .line 381
    move-result v2

    .line 382
    float-to-double v7, v2

    .line 383
    invoke-static {v7, v8}, Leco;->b(D)I

    .line 384
    .line 385
    .line 386
    move-result v2

    .line 387
    int-to-double v9, v2

    .line 388
    mul-double/2addr v9, v7

    .line 389
    invoke-static {v9, v10}, Leco;->c(D)I

    .line 390
    .line 391
    .line 392
    move-result v4

    .line 393
    int-to-float v9, v4

    .line 394
    int-to-float v2, v2

    .line 395
    div-float/2addr v9, v2

    .line 396
    float-to-double v9, v9

    .line 397
    div-double v9, v7, v9

    .line 398
    .line 399
    int-to-double v11, v4

    .line 400
    mul-double/2addr v9, v11

    .line 401
    invoke-static {v9, v10}, Leco;->c(D)I

    .line 402
    .line 403
    .line 404
    move-result v2

    .line 405
    iput v2, v6, Landroid/graphics/BitmapFactory$Options;->inTargetDensity:I

    .line 406
    .line 407
    invoke-static {v7, v8}, Leco;->b(D)I

    .line 408
    .line 409
    .line 410
    move-result v2

    .line 411
    iput v2, v6, Landroid/graphics/BitmapFactory$Options;->inDensity:I

    .line 412
    .line 413
    invoke-static {v6}, Leco;->i(Landroid/graphics/BitmapFactory$Options;)Z

    .line 414
    .line 415
    .line 416
    move-result v2

    .line 417
    if-eqz v2, :cond_f

    .line 418
    .line 419
    const/4 v7, 0x1

    .line 420
    iput-boolean v7, v6, Landroid/graphics/BitmapFactory$Options;->inScaled:Z

    .line 421
    .line 422
    goto :goto_7

    .line 423
    :cond_f
    move/from16 v2, v16

    .line 424
    .line 425
    iput v2, v6, Landroid/graphics/BitmapFactory$Options;->inTargetDensity:I

    .line 426
    .line 427
    iput v2, v6, Landroid/graphics/BitmapFactory$Options;->inDensity:I

    .line 428
    .line 429
    :goto_7
    move/from16 v12, v24

    .line 430
    .line 431
    goto :goto_8

    .line 432
    :cond_10
    move/from16 v24, v12

    .line 433
    .line 434
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 435
    .line 436
    invoke-static {v9}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 437
    .line 438
    .line 439
    move-result-object v2

    .line 440
    new-instance v3, Ljava/lang/StringBuilder;

    .line 441
    .line 442
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 443
    .line 444
    .line 445
    invoke-virtual {v3, v8}, Ljava/lang/StringBuilder;->append(F)Ljava/lang/StringBuilder;

    .line 446
    .line 447
    .line 448
    const-string v4, " from: "

    .line 449
    .line 450
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 451
    .line 452
    .line 453
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 454
    .line 455
    .line 456
    const-string v2, ", source: ["

    .line 457
    .line 458
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 459
    .line 460
    .line 461
    invoke-virtual {v3, v15}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 462
    .line 463
    .line 464
    const/16 v2, 0x78

    .line 465
    .line 466
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 467
    .line 468
    .line 469
    move/from16 v12, v24

    .line 470
    .line 471
    invoke-virtual {v3, v12}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 472
    .line 473
    .line 474
    const-string v4, "], target: ["

    .line 475
    .line 476
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 477
    .line 478
    .line 479
    invoke-virtual {v3, v14}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 480
    .line 481
    .line 482
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 483
    .line 484
    .line 485
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 486
    .line 487
    .line 488
    const/16 v2, 0x5d

    .line 489
    .line 490
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 491
    .line 492
    .line 493
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 494
    .line 495
    .line 496
    move-result-object v2

    .line 497
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 498
    .line 499
    .line 500
    throw v0

    .line 501
    :cond_11
    move/from16 v22, v2

    .line 502
    .line 503
    move-object/from16 v17, v7

    .line 504
    .line 505
    move-object/from16 v21, v8

    .line 506
    .line 507
    move/from16 v25, v13

    .line 508
    .line 509
    :goto_8
    iget-object v2, v1, Leco;->n:Lecx;

    .line 510
    .line 511
    move/from16 v7, v22

    .line 512
    .line 513
    move/from16 v4, v25

    .line 514
    .line 515
    invoke-virtual {v2, v14, v5, v7, v4}, Lecx;->b(IIZZ)Z

    .line 516
    .line 517
    .line 518
    move-result v2

    .line 519
    if-eqz v2, :cond_12

    .line 520
    .line 521
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 522
    .line 523
    .line 524
    move-result-object v2

    .line 525
    iput-object v2, v6, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 526
    .line 527
    const/4 v2, 0x0

    .line 528
    iput-boolean v2, v6, Landroid/graphics/BitmapFactory$Options;->inMutable:Z

    .line 529
    .line 530
    goto :goto_a

    .line 531
    :cond_12
    sget-object v2, Ldvm;->a:Ldvm;

    .line 532
    .line 533
    move-object/from16 v7, v17

    .line 534
    .line 535
    if-ne v7, v2, :cond_13

    .line 536
    .line 537
    sget-object v2, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 538
    .line 539
    iput-object v2, v6, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 540
    .line 541
    goto :goto_a

    .line 542
    :cond_13
    :try_start_2
    invoke-interface {v0}, Leda;->c()Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;

    .line 543
    .line 544
    .line 545
    move-result-object v2

    .line 546
    invoke-virtual {v2}, Lcom/bumptech/glide/load/ImageHeaderParser$ImageType;->hasAlpha()Z

    .line 547
    .line 548
    .line 549
    move-result v2
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 550
    if-eqz v2, :cond_14

    .line 551
    .line 552
    :try_start_3
    sget-object v2, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 553
    .line 554
    goto :goto_9

    .line 555
    :catch_0
    :cond_14
    sget-object v2, Landroid/graphics/Bitmap$Config;->RGB_565:Landroid/graphics/Bitmap$Config;

    .line 556
    .line 557
    :goto_9
    iput-object v2, v6, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 558
    .line 559
    iget-object v2, v6, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 560
    .line 561
    sget-object v4, Landroid/graphics/Bitmap$Config;->RGB_565:Landroid/graphics/Bitmap$Config;

    .line 562
    .line 563
    if-ne v2, v4, :cond_15

    .line 564
    .line 565
    const/4 v7, 0x1

    .line 566
    iput-boolean v7, v6, Landroid/graphics/BitmapFactory$Options;->inDither:Z

    .line 567
    .line 568
    :cond_15
    :goto_a
    const/high16 v2, 0x3f800000    # 1.0f

    .line 569
    .line 570
    if-ltz v15, :cond_16

    .line 571
    .line 572
    if-ltz v12, :cond_16

    .line 573
    .line 574
    if-nez v19, :cond_18

    .line 575
    .line 576
    :cond_16
    invoke-static {v6}, Leco;->i(Landroid/graphics/BitmapFactory$Options;)Z

    .line 577
    .line 578
    .line 579
    move-result v4

    .line 580
    if-eqz v4, :cond_17

    .line 581
    .line 582
    iget v4, v6, Landroid/graphics/BitmapFactory$Options;->inTargetDensity:I

    .line 583
    .line 584
    int-to-float v4, v4

    .line 585
    iget v5, v6, Landroid/graphics/BitmapFactory$Options;->inDensity:I

    .line 586
    .line 587
    int-to-float v5, v5

    .line 588
    div-float/2addr v4, v5

    .line 589
    goto :goto_b

    .line 590
    :cond_17
    move v4, v2

    .line 591
    :goto_b
    iget v5, v6, Landroid/graphics/BitmapFactory$Options;->inSampleSize:I

    .line 592
    .line 593
    int-to-float v7, v15

    .line 594
    int-to-float v5, v5

    .line 595
    div-float/2addr v7, v5

    .line 596
    float-to-double v7, v7

    .line 597
    invoke-static {v7, v8}, Ljava/lang/Math;->ceil(D)D

    .line 598
    .line 599
    .line 600
    move-result-wide v7

    .line 601
    double-to-int v7, v7

    .line 602
    int-to-float v8, v12

    .line 603
    div-float/2addr v8, v5

    .line 604
    float-to-double v8, v8

    .line 605
    invoke-static {v8, v9}, Ljava/lang/Math;->ceil(D)D

    .line 606
    .line 607
    .line 608
    move-result-wide v8

    .line 609
    double-to-int v5, v8

    .line 610
    int-to-float v7, v7

    .line 611
    mul-float/2addr v7, v4

    .line 612
    invoke-static {v7}, Ljava/lang/Math;->round(F)I

    .line 613
    .line 614
    .line 615
    move-result v14

    .line 616
    int-to-float v5, v5

    .line 617
    mul-float/2addr v5, v4

    .line 618
    invoke-static {v5}, Ljava/lang/Math;->round(F)I

    .line 619
    .line 620
    .line 621
    move-result v5

    .line 622
    :cond_18
    if-lez v14, :cond_1b

    .line 623
    .line 624
    if-lez v5, :cond_1b

    .line 625
    .line 626
    iget-object v4, v1, Leco;->l:Ldys;

    .line 627
    .line 628
    iget-object v7, v1, Leco;->j:Llhc;

    .line 629
    .line 630
    iget-object v8, v6, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 631
    .line 632
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m()Landroid/graphics/Bitmap$Config;

    .line 633
    .line 634
    .line 635
    move-result-object v9

    .line 636
    if-eq v8, v9, :cond_1b

    .line 637
    .line 638
    invoke-static {v6}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/Bitmap$Config;

    .line 639
    .line 640
    .line 641
    move-result-object v8

    .line 642
    sget-object v9, Landroid/graphics/Bitmap$Config;->ARGB_8888:Landroid/graphics/Bitmap$Config;

    .line 643
    .line 644
    if-ne v8, v9, :cond_19

    .line 645
    .line 646
    iget-object v9, v6, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 647
    .line 648
    sget-object v10, Landroid/graphics/Bitmap$Config;->RGB_565:Landroid/graphics/Bitmap$Config;

    .line 649
    .line 650
    if-ne v9, v10, :cond_19

    .line 651
    .line 652
    if-eqz v7, :cond_19

    .line 653
    .line 654
    const-class v9, Ldts;

    .line 655
    .line 656
    invoke-virtual {v7, v9}, Llhc;->s(Ljava/lang/Class;)Z

    .line 657
    .line 658
    .line 659
    move-result v7

    .line 660
    if-eqz v7, :cond_19

    .line 661
    .line 662
    sget-object v8, Landroid/graphics/Bitmap$Config;->RGB_565:Landroid/graphics/Bitmap$Config;

    .line 663
    .line 664
    :cond_19
    if-nez v8, :cond_1a

    .line 665
    .line 666
    iget-object v8, v6, Landroid/graphics/BitmapFactory$Options;->inPreferredConfig:Landroid/graphics/Bitmap$Config;

    .line 667
    .line 668
    :cond_1a
    invoke-interface {v4, v14, v5, v8}, Ldys;->b(IILandroid/graphics/Bitmap$Config;)Landroid/graphics/Bitmap;

    .line 669
    .line 670
    .line 671
    move-result-object v4

    .line 672
    iput-object v4, v6, Landroid/graphics/BitmapFactory$Options;->inBitmap:Landroid/graphics/Bitmap;

    .line 673
    .line 674
    :cond_1b
    if-eqz v21, :cond_1e

    .line 675
    .line 676
    sget v4, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 677
    .line 678
    const/16 v5, 0x1c

    .line 679
    .line 680
    if-lt v4, v5, :cond_1d

    .line 681
    .line 682
    sget-object v4, Ldwc;->b:Ldwc;

    .line 683
    .line 684
    move-object/from16 v8, v21

    .line 685
    .line 686
    if-ne v8, v4, :cond_1c

    .line 687
    .line 688
    invoke-static {v6}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/ColorSpace;

    .line 689
    .line 690
    .line 691
    move-result-object v4

    .line 692
    if-eqz v4, :cond_1c

    .line 693
    .line 694
    invoke-static {v6}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/BitmapFactory$Options;)Landroid/graphics/ColorSpace;

    .line 695
    .line 696
    .line 697
    move-result-object v4

    .line 698
    invoke-static {v4}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/ColorSpace;)Z

    .line 699
    .line 700
    .line 701
    move-result v4

    .line 702
    if-eqz v4, :cond_1c

    .line 703
    .line 704
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$9()Landroid/graphics/ColorSpace$Named;

    .line 705
    .line 706
    .line 707
    move-result-object v4

    .line 708
    goto :goto_c

    .line 709
    :cond_1c
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/graphics/ColorSpace$Named;

    .line 710
    .line 711
    .line 712
    move-result-object v4

    .line 713
    :goto_c
    invoke-static {v4}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/ColorSpace$Named;)Landroid/graphics/ColorSpace;

    .line 714
    .line 715
    .line 716
    move-result-object v4

    .line 717
    invoke-static {v6, v4}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/BitmapFactory$Options;Landroid/graphics/ColorSpace;)V

    .line 718
    .line 719
    .line 720
    goto :goto_d

    .line 721
    :cond_1d
    invoke-static {}, Lck$$ExternalSyntheticApiModelOutline1;->m$1()Landroid/graphics/ColorSpace$Named;

    .line 722
    .line 723
    .line 724
    move-result-object v4

    .line 725
    invoke-static {v4}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/ColorSpace$Named;)Landroid/graphics/ColorSpace;

    .line 726
    .line 727
    .line 728
    move-result-object v4

    .line 729
    invoke-static {v6, v4}, Lck$$ExternalSyntheticApiModelOutline1;->m(Landroid/graphics/BitmapFactory$Options;Landroid/graphics/ColorSpace;)V

    .line 730
    .line 731
    .line 732
    :cond_1e
    :goto_d
    iget-object v4, v1, Leco;->l:Ldys;

    .line 733
    .line 734
    invoke-static {v0, v6, v3, v4}, Leco;->d(Leda;Landroid/graphics/BitmapFactory$Options;Lecn;Ldys;)Landroid/graphics/Bitmap;

    .line 735
    .line 736
    .line 737
    move-result-object v7

    .line 738
    invoke-interface {v3, v4, v7}, Lecn;->a(Ldys;Landroid/graphics/Bitmap;)V

    .line 739
    .line 740
    .line 741
    if-eqz v7, :cond_20

    .line 742
    .line 743
    iget-object v0, v1, Leco;->m:Landroid/util/DisplayMetrics;

    .line 744
    .line 745
    iget v0, v0, Landroid/util/DisplayMetrics;->densityDpi:I

    .line 746
    .line 747
    invoke-virtual {v7, v0}, Landroid/graphics/Bitmap;->setDensity(I)V

    .line 748
    .line 749
    .line 750
    invoke-static/range {p4 .. p4}, Ledk;->f(I)Z

    .line 751
    .line 752
    .line 753
    move-result v0

    .line 754
    if-nez v0, :cond_1f

    .line 755
    .line 756
    move-object v0, v7

    .line 757
    goto :goto_f

    .line 758
    :cond_1f
    new-instance v12, Landroid/graphics/Matrix;

    .line 759
    .line 760
    invoke-direct {v12}, Landroid/graphics/Matrix;-><init>()V

    .line 761
    .line 762
    .line 763
    const/high16 v0, -0x3d4c0000    # -90.0f

    .line 764
    .line 765
    const/high16 v3, 0x42b40000    # 90.0f

    .line 766
    .line 767
    const/high16 v5, 0x43340000    # 180.0f

    .line 768
    .line 769
    const/high16 v8, -0x40800000    # -1.0f

    .line 770
    .line 771
    packed-switch p4, :pswitch_data_1

    .line 772
    .line 773
    .line 774
    goto :goto_e

    .line 775
    :pswitch_3
    invoke-virtual {v12, v0}, Landroid/graphics/Matrix;->setRotate(F)V

    .line 776
    .line 777
    .line 778
    goto :goto_e

    .line 779
    :pswitch_4
    invoke-virtual {v12, v0}, Landroid/graphics/Matrix;->setRotate(F)V

    .line 780
    .line 781
    .line 782
    invoke-virtual {v12, v8, v2}, Landroid/graphics/Matrix;->postScale(FF)Z

    .line 783
    .line 784
    .line 785
    goto :goto_e

    .line 786
    :pswitch_5
    invoke-virtual {v12, v3}, Landroid/graphics/Matrix;->setRotate(F)V

    .line 787
    .line 788
    .line 789
    goto :goto_e

    .line 790
    :pswitch_6
    invoke-virtual {v12, v3}, Landroid/graphics/Matrix;->setRotate(F)V

    .line 791
    .line 792
    .line 793
    invoke-virtual {v12, v8, v2}, Landroid/graphics/Matrix;->postScale(FF)Z

    .line 794
    .line 795
    .line 796
    goto :goto_e

    .line 797
    :pswitch_7
    invoke-virtual {v12, v5}, Landroid/graphics/Matrix;->setRotate(F)V

    .line 798
    .line 799
    .line 800
    invoke-virtual {v12, v8, v2}, Landroid/graphics/Matrix;->postScale(FF)Z

    .line 801
    .line 802
    .line 803
    goto :goto_e

    .line 804
    :pswitch_8
    invoke-virtual {v12, v5}, Landroid/graphics/Matrix;->setRotate(F)V

    .line 805
    .line 806
    .line 807
    goto :goto_e

    .line 808
    :pswitch_9
    invoke-virtual {v12, v8, v2}, Landroid/graphics/Matrix;->setScale(FF)V

    .line 809
    .line 810
    .line 811
    :goto_e
    invoke-virtual {v7}, Landroid/graphics/Bitmap;->getWidth()I

    .line 812
    .line 813
    .line 814
    move-result v10

    .line 815
    invoke-virtual {v7}, Landroid/graphics/Bitmap;->getHeight()I

    .line 816
    .line 817
    .line 818
    move-result v11

    .line 819
    const/4 v13, 0x1

    .line 820
    const/4 v8, 0x0

    .line 821
    const/4 v9, 0x0

    .line 822
    invoke-static/range {v7 .. v13}, Landroid/graphics/Bitmap;->createBitmap(Landroid/graphics/Bitmap;IIIILandroid/graphics/Matrix;Z)Landroid/graphics/Bitmap;

    .line 823
    .line 824
    .line 825
    move-result-object v0

    .line 826
    :goto_f
    invoke-virtual {v7, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 827
    .line 828
    .line 829
    move-result v2

    .line 830
    if-nez v2, :cond_21

    .line 831
    .line 832
    invoke-interface {v4, v7}, Ldys;->d(Landroid/graphics/Bitmap;)V

    .line 833
    .line 834
    .line 835
    goto :goto_10

    .line 836
    :cond_20
    const/4 v0, 0x0

    .line 837
    :cond_21
    :goto_10
    invoke-static {v0, v4}, Ledc;->g(Landroid/graphics/Bitmap;Ldys;)Ledc;

    .line 838
    .line 839
    .line 840
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 841
    invoke-static {v6}, Leco;->f(Landroid/graphics/BitmapFactory$Options;)V

    .line 842
    .line 843
    .line 844
    iget-object v1, v1, Leco;->i:Ldyz;

    .line 845
    .line 846
    move-object/from16 v5, v20

    .line 847
    .line 848
    invoke-virtual {v1, v5}, Ldyz;->c(Ljava/lang/Object;)V

    .line 849
    .line 850
    .line 851
    return-object v0

    .line 852
    :catchall_0
    move-exception v0

    .line 853
    move-object/from16 v5, v20

    .line 854
    .line 855
    goto :goto_11

    .line 856
    :catchall_1
    move-exception v0

    .line 857
    :goto_11
    invoke-static {v6}, Leco;->f(Landroid/graphics/BitmapFactory$Options;)V

    .line 858
    .line 859
    .line 860
    iget-object v1, v1, Leco;->i:Ldyz;

    .line 861
    .line 862
    invoke-virtual {v1, v5}, Ldyz;->c(Ljava/lang/Object;)V

    .line 863
    .line 864
    .line 865
    throw v0

    .line 866
    nop

    .line 867
    :pswitch_data_0
    .packed-switch 0x3
        :pswitch_2
        :pswitch_2
        :pswitch_1
        :pswitch_1
        :pswitch_0
        :pswitch_0
    .end packed-switch

    .line 868
    .line 869
    .line 870
    .line 871
    .line 872
    .line 873
    .line 874
    .line 875
    .line 876
    .line 877
    .line 878
    .line 879
    .line 880
    .line 881
    .line 882
    .line 883
    :pswitch_data_1
    .packed-switch 0x2
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
    .end packed-switch
.end method
