.class public final enum Lnie;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lnie;

.field public static final enum b:Lnie;

.field public static final enum c:Lnie;

.field public static final enum d:Lnie;

.field public static final enum e:Lnie;

.field public static final enum f:Lnie;

.field public static final enum g:Lnie;

.field private static final synthetic h:[Lnie;


# instance fields
.field private final i:J


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lnie;

    .line 2
    .line 3
    const-wide/16 v1, 0x1

    .line 4
    .line 5
    const-string v3, "BYTES"

    .line 6
    .line 7
    const/4 v4, 0x0

    .line 8
    invoke-direct {v0, v3, v4, v1, v2}, Lnie;-><init>(Ljava/lang/String;IJ)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lnie;->a:Lnie;

    .line 12
    .line 13
    const/4 v1, 0x7

    .line 14
    new-array v1, v1, [Lnie;

    .line 15
    .line 16
    aput-object v0, v1, v4

    .line 17
    .line 18
    new-instance v0, Lnie;

    .line 19
    .line 20
    const-wide/16 v2, 0x3e8

    .line 21
    .line 22
    const-string v4, "KILOBYTES"

    .line 23
    .line 24
    const/4 v5, 0x1

    .line 25
    invoke-direct {v0, v4, v5, v2, v3}, Lnie;-><init>(Ljava/lang/String;IJ)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lnie;->b:Lnie;

    .line 29
    .line 30
    aput-object v0, v1, v5

    .line 31
    .line 32
    new-instance v0, Lnie;

    .line 33
    .line 34
    const-wide/32 v2, 0xf4240

    .line 35
    .line 36
    .line 37
    const-string v4, "MEGABYTES"

    .line 38
    .line 39
    const/4 v5, 0x2

    .line 40
    invoke-direct {v0, v4, v5, v2, v3}, Lnie;-><init>(Ljava/lang/String;IJ)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lnie;->c:Lnie;

    .line 44
    .line 45
    aput-object v0, v1, v5

    .line 46
    .line 47
    new-instance v0, Lnie;

    .line 48
    .line 49
    const-wide/32 v2, 0x3b9aca00

    .line 50
    .line 51
    .line 52
    const-string v4, "GIGABYTES"

    .line 53
    .line 54
    const/4 v5, 0x3

    .line 55
    invoke-direct {v0, v4, v5, v2, v3}, Lnie;-><init>(Ljava/lang/String;IJ)V

    .line 56
    .line 57
    .line 58
    sput-object v0, Lnie;->d:Lnie;

    .line 59
    .line 60
    aput-object v0, v1, v5

    .line 61
    .line 62
    new-instance v0, Lnie;

    .line 63
    .line 64
    const-wide/16 v2, 0x400

    .line 65
    .line 66
    const-string v4, "KIBIBYTES"

    .line 67
    .line 68
    const/4 v5, 0x4

    .line 69
    invoke-direct {v0, v4, v5, v2, v3}, Lnie;-><init>(Ljava/lang/String;IJ)V

    .line 70
    .line 71
    .line 72
    sput-object v0, Lnie;->e:Lnie;

    .line 73
    .line 74
    aput-object v0, v1, v5

    .line 75
    .line 76
    new-instance v0, Lnie;

    .line 77
    .line 78
    const-wide/32 v2, 0x100000

    .line 79
    .line 80
    .line 81
    const-string v4, "MEBIBYTES"

    .line 82
    .line 83
    const/4 v5, 0x5

    .line 84
    invoke-direct {v0, v4, v5, v2, v3}, Lnie;-><init>(Ljava/lang/String;IJ)V

    .line 85
    .line 86
    .line 87
    sput-object v0, Lnie;->f:Lnie;

    .line 88
    .line 89
    aput-object v0, v1, v5

    .line 90
    .line 91
    new-instance v0, Lnie;

    .line 92
    .line 93
    const-wide/32 v2, 0x40000000

    .line 94
    .line 95
    .line 96
    const-string v4, "GIBIBYTES"

    .line 97
    .line 98
    const/4 v5, 0x6

    .line 99
    invoke-direct {v0, v4, v5, v2, v3}, Lnie;-><init>(Ljava/lang/String;IJ)V

    .line 100
    .line 101
    .line 102
    sput-object v0, Lnie;->g:Lnie;

    .line 103
    .line 104
    aput-object v0, v1, v5

    .line 105
    .line 106
    sput-object v1, Lnie;->h:[Lnie;

    .line 107
    .line 108
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IJ)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-wide p3, p0, Lnie;->i:J

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lnie;
    .locals 1

    .line 1
    sget-object v0, Lnie;->h:[Lnie;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lnie;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lnie;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a(J)J
    .locals 4

    .line 1
    iget-wide v0, p0, Lnie;->i:J

    .line 2
    .line 3
    sget-object p0, Lnie;->a:Lnie;

    .line 4
    .line 5
    const-wide v2, 0x7fffffffffffffffL

    .line 6
    .line 7
    .line 8
    .line 9
    .line 10
    div-long/2addr v2, v0

    .line 11
    iget-wide v2, p0, Lnie;->i:J

    .line 12
    .line 13
    mul-long/2addr p1, v0

    .line 14
    div-long/2addr p1, v2

    .line 15
    return-wide p1
.end method
