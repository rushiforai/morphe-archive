.class public final enum Lkyw;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lkyw;

.field public static final enum b:Lkyw;

.field public static final enum c:Lkyw;

.field public static final enum d:Lkyw;

.field public static final enum e:Lkyw;

.field public static final enum f:Lkyw;

.field public static final enum g:Lkyw;

.field public static final enum h:Lkyw;

.field public static final enum i:Lkyw;

.field private static final synthetic j:[Lkyw;


# instance fields
.field private final k:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lkyw;

    .line 2
    .line 3
    const-string v1, "LP_DOWNLOAD_STATUS_UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lkyw;->a:Lkyw;

    .line 10
    .line 11
    const/16 v1, 0x9

    .line 12
    .line 13
    new-array v1, v1, [Lkyw;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lkyw;

    .line 18
    .line 19
    const-string v2, "LP_DOWNLOAD_FINISHED_SUCCESS"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lkyw;->b:Lkyw;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lkyw;

    .line 30
    .line 31
    const-string v2, "LP_DOWNLOAD_FINISHED_FAILURE"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lkyw;->c:Lkyw;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lkyw;

    .line 42
    .line 43
    const-string v2, "LP_DOWNLOAD_FAILED_TO_START_TIMEOUT"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v3}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lkyw;->d:Lkyw;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lkyw;

    .line 54
    .line 55
    const-string v2, "LP_DOWNLOAD_FAILED_TO_START_ALREADY_INSTALLED"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    invoke-direct {v0, v2, v3, v3}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lkyw;->e:Lkyw;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lkyw;

    .line 66
    .line 67
    const-string v2, "LP_DOWNLOAD_FAILED_TO_START_UNSUPPORTED"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3, v3}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lkyw;->f:Lkyw;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lkyw;

    .line 78
    .line 79
    const-string v2, "LP_DOWNLOAD_FAILED_TO_START_UNKNOWN_ERROR"

    .line 80
    .line 81
    const/4 v3, 0x6

    .line 82
    invoke-direct {v0, v2, v3, v3}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lkyw;->g:Lkyw;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lkyw;

    .line 90
    .line 91
    const-string v2, "LP_DOWNLOAD_FAILED_LOST_CONNECTION"

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v2, v3, v3}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lkyw;->h:Lkyw;

    .line 98
    .line 99
    aput-object v0, v1, v3

    .line 100
    .line 101
    new-instance v0, Lkyw;

    .line 102
    .line 103
    const/4 v2, -0x1

    .line 104
    const-string v3, "UNRECOGNIZED"

    .line 105
    .line 106
    const/16 v4, 0x8

    .line 107
    .line 108
    invoke-direct {v0, v3, v4, v2}, Lkyw;-><init>(Ljava/lang/String;II)V

    .line 109
    .line 110
    .line 111
    sput-object v0, Lkyw;->i:Lkyw;

    .line 112
    .line 113
    aput-object v0, v1, v4

    .line 114
    .line 115
    sput-object v1, Lkyw;->j:[Lkyw;

    .line 116
    .line 117
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lkyw;->k:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lkyw;
    .locals 1

    .line 1
    sget-object v0, Lkyw;->j:[Lkyw;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lkyw;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lkyw;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Lkyw;->i:Lkyw;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Laaxv;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p0, Lkyw;->k:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lkyw;->k:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
