.class public final enum Lata;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lata;

.field public static final enum b:Lata;

.field public static final enum c:Lata;

.field public static final enum d:Lata;

.field public static final enum e:Lata;

.field public static final enum f:Lata;

.field public static final enum g:Lata;

.field private static final synthetic i:[Lata;


# instance fields
.field public final h:J


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lata;

    .line 2
    .line 3
    const-string v1, "DEFAULT"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lata;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lata;->a:Lata;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    new-array v1, v1, [Lata;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lata;

    .line 17
    .line 18
    const-string v2, "PREVIEW"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Lata;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lata;->b:Lata;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lata;

    .line 29
    .line 30
    const-string v2, "VIDEO_RECORD"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    const/4 v4, 0x3

    .line 34
    invoke-direct {v0, v2, v3, v4}, Lata;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lata;->c:Lata;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lata;

    .line 42
    .line 43
    const-string v2, "STILL_CAPTURE"

    .line 44
    .line 45
    invoke-direct {v0, v2, v4, v3}, Lata;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lata;->d:Lata;

    .line 49
    .line 50
    aput-object v0, v1, v4

    .line 51
    .line 52
    new-instance v0, Lata;

    .line 53
    .line 54
    const-string v2, "VIDEO_CALL"

    .line 55
    .line 56
    const/4 v3, 0x4

    .line 57
    const/4 v4, 0x5

    .line 58
    invoke-direct {v0, v2, v3, v4}, Lata;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lata;->e:Lata;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lata;

    .line 66
    .line 67
    const-string v2, "PREVIEW_VIDEO_STILL"

    .line 68
    .line 69
    invoke-direct {v0, v2, v4, v3}, Lata;-><init>(Ljava/lang/String;II)V

    .line 70
    .line 71
    .line 72
    sput-object v0, Lata;->f:Lata;

    .line 73
    .line 74
    aput-object v0, v1, v4

    .line 75
    .line 76
    new-instance v0, Lata;

    .line 77
    .line 78
    const-string v2, "CROPPED_RAW"

    .line 79
    .line 80
    const/4 v3, 0x6

    .line 81
    invoke-direct {v0, v2, v3, v3}, Lata;-><init>(Ljava/lang/String;II)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Lata;->g:Lata;

    .line 85
    .line 86
    aput-object v0, v1, v3

    .line 87
    .line 88
    sput-object v1, Lata;->i:[Lata;

    .line 89
    .line 90
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 91
    .line 92
    .line 93
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    int-to-long p1, p3

    .line 5
    iput-wide p1, p0, Lata;->h:J

    .line 6
    .line 7
    return-void
.end method

.method public static values()[Lata;
    .locals 1

    .line 1
    sget-object v0, Lata;->i:[Lata;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lata;

    .line 8
    .line 9
    return-object v0
.end method
