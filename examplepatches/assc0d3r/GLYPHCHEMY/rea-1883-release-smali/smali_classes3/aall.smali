.class public final enum Laall;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lytu;


# static fields
.field public static final enum a:Laall;

.field public static final enum b:Laall;

.field public static final enum c:Laall;

.field public static final enum d:Laall;

.field public static final enum e:Laall;

.field public static final enum f:Laall;

.field public static final enum g:Laall;

.field public static final enum h:Laall;

.field public static final enum i:Laall;

.field public static final enum j:Laall;

.field private static final synthetic k:[Laall;


# instance fields
.field private final l:I


# direct methods
.method static constructor <clinit>()V
    .locals 8

    .line 1
    new-instance v0, Laall;

    .line 2
    .line 3
    const-string v1, "UNKNOWN_FORMAT"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Laall;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Laall;->a:Laall;

    .line 10
    .line 11
    const/16 v1, 0xa

    .line 12
    .line 13
    new-array v1, v1, [Laall;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Laall;

    .line 18
    .line 19
    const-string v2, "NV16"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Laall;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Laall;->b:Laall;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Laall;

    .line 30
    .line 31
    const-string v2, "NV21"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Laall;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Laall;->c:Laall;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Laall;

    .line 42
    .line 43
    const-string v2, "YV12"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3, v3}, Laall;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Laall;->d:Laall;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Laall;

    .line 54
    .line 55
    const-string v2, "YUV_420_888"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    const/4 v4, 0x7

    .line 59
    invoke-direct {v0, v2, v3, v4}, Laall;-><init>(Ljava/lang/String;II)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Laall;->e:Laall;

    .line 63
    .line 64
    aput-object v0, v1, v3

    .line 65
    .line 66
    new-instance v0, Laall;

    .line 67
    .line 68
    const-string v2, "JPEG"

    .line 69
    .line 70
    const/4 v5, 0x5

    .line 71
    const/16 v6, 0x8

    .line 72
    .line 73
    invoke-direct {v0, v2, v5, v6}, Laall;-><init>(Ljava/lang/String;II)V

    .line 74
    .line 75
    .line 76
    sput-object v0, Laall;->f:Laall;

    .line 77
    .line 78
    aput-object v0, v1, v5

    .line 79
    .line 80
    new-instance v0, Laall;

    .line 81
    .line 82
    const-string v2, "BITMAP"

    .line 83
    .line 84
    const/4 v7, 0x6

    .line 85
    invoke-direct {v0, v2, v7, v3}, Laall;-><init>(Ljava/lang/String;II)V

    .line 86
    .line 87
    .line 88
    sput-object v0, Laall;->g:Laall;

    .line 89
    .line 90
    aput-object v0, v1, v7

    .line 91
    .line 92
    new-instance v0, Laall;

    .line 93
    .line 94
    const-string v2, "CM_SAMPLE_BUFFER_REF"

    .line 95
    .line 96
    invoke-direct {v0, v2, v4, v5}, Laall;-><init>(Ljava/lang/String;II)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Laall;->h:Laall;

    .line 100
    .line 101
    aput-object v0, v1, v4

    .line 102
    .line 103
    new-instance v0, Laall;

    .line 104
    .line 105
    const-string v2, "UI_IMAGE"

    .line 106
    .line 107
    invoke-direct {v0, v2, v6, v7}, Laall;-><init>(Ljava/lang/String;II)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Laall;->i:Laall;

    .line 111
    .line 112
    aput-object v0, v1, v6

    .line 113
    .line 114
    new-instance v0, Laall;

    .line 115
    .line 116
    const-string v2, "CV_PIXEL_BUFFER_REF"

    .line 117
    .line 118
    const/16 v3, 0x9

    .line 119
    .line 120
    invoke-direct {v0, v2, v3, v3}, Laall;-><init>(Ljava/lang/String;II)V

    .line 121
    .line 122
    .line 123
    sput-object v0, Laall;->j:Laall;

    .line 124
    .line 125
    aput-object v0, v1, v3

    .line 126
    .line 127
    sput-object v1, Laall;->k:[Laall;

    .line 128
    .line 129
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Laall;->l:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Laall;
    .locals 1

    .line 1
    sget-object v0, Laall;->k:[Laall;

    .line 2
    .line 3
    invoke-virtual {v0}, [Laall;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Laall;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Laall;->l:I

    .line 2
    .line 3
    return p0
.end method
