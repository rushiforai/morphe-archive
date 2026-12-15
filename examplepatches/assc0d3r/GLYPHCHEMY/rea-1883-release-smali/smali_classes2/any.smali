.class public final enum Lany;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lany;

.field public static final enum b:Lany;

.field public static final enum c:Lany;

.field public static final enum d:Lany;

.field public static final enum e:Lany;

.field public static final enum f:Lany;

.field private static final synthetic h:[Lany;


# instance fields
.field public final g:Ljava/lang/Class;


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lany;

    .line 2
    .line 3
    const-string v1, "PREVIEW"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-class v3, Landroid/view/SurfaceHolder;

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lany;-><init>(Ljava/lang/String;ILjava/lang/Class;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lany;->a:Lany;

    .line 12
    .line 13
    const/4 v1, 0x6

    .line 14
    new-array v1, v1, [Lany;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lany;

    .line 19
    .line 20
    const-string v2, "IMAGE_CAPTURE"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const/4 v4, 0x0

    .line 24
    invoke-direct {v0, v2, v3, v4}, Lany;-><init>(Ljava/lang/String;ILjava/lang/Class;)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Lany;->b:Lany;

    .line 28
    .line 29
    aput-object v0, v1, v3

    .line 30
    .line 31
    new-instance v0, Lany;

    .line 32
    .line 33
    const-string v2, "IMAGE_ANALYSIS"

    .line 34
    .line 35
    const/4 v3, 0x2

    .line 36
    invoke-direct {v0, v2, v3, v4}, Lany;-><init>(Ljava/lang/String;ILjava/lang/Class;)V

    .line 37
    .line 38
    .line 39
    sput-object v0, Lany;->c:Lany;

    .line 40
    .line 41
    aput-object v0, v1, v3

    .line 42
    .line 43
    new-instance v0, Lany;

    .line 44
    .line 45
    const-string v2, "VIDEO_CAPTURE"

    .line 46
    .line 47
    const/4 v3, 0x3

    .line 48
    const-class v5, Landroid/media/MediaCodec;

    .line 49
    .line 50
    invoke-direct {v0, v2, v3, v5}, Lany;-><init>(Ljava/lang/String;ILjava/lang/Class;)V

    .line 51
    .line 52
    .line 53
    sput-object v0, Lany;->d:Lany;

    .line 54
    .line 55
    aput-object v0, v1, v3

    .line 56
    .line 57
    new-instance v0, Lany;

    .line 58
    .line 59
    const-string v2, "STREAM_SHARING"

    .line 60
    .line 61
    const/4 v3, 0x4

    .line 62
    const-class v5, Landroid/graphics/SurfaceTexture;

    .line 63
    .line 64
    invoke-direct {v0, v2, v3, v5}, Lany;-><init>(Ljava/lang/String;ILjava/lang/Class;)V

    .line 65
    .line 66
    .line 67
    sput-object v0, Lany;->e:Lany;

    .line 68
    .line 69
    aput-object v0, v1, v3

    .line 70
    .line 71
    new-instance v0, Lany;

    .line 72
    .line 73
    const-string v2, "UNDEFINED"

    .line 74
    .line 75
    const/4 v3, 0x5

    .line 76
    invoke-direct {v0, v2, v3, v4}, Lany;-><init>(Ljava/lang/String;ILjava/lang/Class;)V

    .line 77
    .line 78
    .line 79
    sput-object v0, Lany;->f:Lany;

    .line 80
    .line 81
    aput-object v0, v1, v3

    .line 82
    .line 83
    sput-object v1, Lany;->h:[Lany;

    .line 84
    .line 85
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 86
    .line 87
    .line 88
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/Class;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lany;->g:Ljava/lang/Class;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lany;
    .locals 1

    .line 1
    sget-object v0, Lany;->h:[Lany;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lany;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 1

    .line 1
    invoke-virtual {p0}, Lany;->ordinal()I

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_5

    .line 6
    .line 7
    const/4 v0, 0x1

    .line 8
    if-eq p0, v0, :cond_4

    .line 9
    .line 10
    const/4 v0, 0x2

    .line 11
    if-eq p0, v0, :cond_3

    .line 12
    .line 13
    const/4 v0, 0x3

    .line 14
    if-eq p0, v0, :cond_2

    .line 15
    .line 16
    const/4 v0, 0x4

    .line 17
    if-eq p0, v0, :cond_1

    .line 18
    .line 19
    const/4 v0, 0x5

    .line 20
    if-ne p0, v0, :cond_0

    .line 21
    .line 22
    const-string p0, "Undefined"

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-instance p0, Lacti;

    .line 26
    .line 27
    invoke-direct {p0}, Lacti;-><init>()V

    .line 28
    .line 29
    .line 30
    throw p0

    .line 31
    :cond_1
    const-string p0, "StreamSharing"

    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_2
    const-string p0, "VideoCapture"

    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_3
    const-string p0, "ImageAnalysis"

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_4
    const-string p0, "ImageCapture"

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_5
    const-string p0, "Preview"

    .line 44
    .line 45
    :goto_0
    return-object p0
.end method
