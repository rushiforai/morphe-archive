.class public final enum Ladbc;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ladbc;

.field public static final enum b:Ladbc;

.field public static final enum c:Ladbc;

.field public static final enum d:Ladbc;

.field public static final enum e:Ladbc;

.field public static final enum f:Ladbc;

.field public static final enum g:Ladbc;

.field private static final synthetic i:[Ladbc;


# instance fields
.field public final h:Ljava/util/concurrent/TimeUnit;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Ladbc;

    .line 2
    .line 3
    sget-object v1, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 4
    .line 5
    const-string v2, "NANOSECONDS"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v0, v2, v3, v1}, Ladbc;-><init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Ladbc;->a:Ladbc;

    .line 12
    .line 13
    const/4 v1, 0x7

    .line 14
    new-array v1, v1, [Ladbc;

    .line 15
    .line 16
    aput-object v0, v1, v3

    .line 17
    .line 18
    new-instance v0, Ladbc;

    .line 19
    .line 20
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MICROSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 21
    .line 22
    const-string v3, "MICROSECONDS"

    .line 23
    .line 24
    const/4 v4, 0x1

    .line 25
    invoke-direct {v0, v3, v4, v2}, Ladbc;-><init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Ladbc;->b:Ladbc;

    .line 29
    .line 30
    aput-object v0, v1, v4

    .line 31
    .line 32
    new-instance v0, Ladbc;

    .line 33
    .line 34
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MILLISECONDS:Ljava/util/concurrent/TimeUnit;

    .line 35
    .line 36
    const-string v3, "MILLISECONDS"

    .line 37
    .line 38
    const/4 v4, 0x2

    .line 39
    invoke-direct {v0, v3, v4, v2}, Ladbc;-><init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Ladbc;->c:Ladbc;

    .line 43
    .line 44
    aput-object v0, v1, v4

    .line 45
    .line 46
    new-instance v0, Ladbc;

    .line 47
    .line 48
    sget-object v2, Ljava/util/concurrent/TimeUnit;->SECONDS:Ljava/util/concurrent/TimeUnit;

    .line 49
    .line 50
    const-string v3, "SECONDS"

    .line 51
    .line 52
    const/4 v4, 0x3

    .line 53
    invoke-direct {v0, v3, v4, v2}, Ladbc;-><init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Ladbc;->d:Ladbc;

    .line 57
    .line 58
    aput-object v0, v1, v4

    .line 59
    .line 60
    new-instance v0, Ladbc;

    .line 61
    .line 62
    sget-object v2, Ljava/util/concurrent/TimeUnit;->MINUTES:Ljava/util/concurrent/TimeUnit;

    .line 63
    .line 64
    const-string v3, "MINUTES"

    .line 65
    .line 66
    const/4 v4, 0x4

    .line 67
    invoke-direct {v0, v3, v4, v2}, Ladbc;-><init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Ladbc;->e:Ladbc;

    .line 71
    .line 72
    aput-object v0, v1, v4

    .line 73
    .line 74
    new-instance v0, Ladbc;

    .line 75
    .line 76
    sget-object v2, Ljava/util/concurrent/TimeUnit;->HOURS:Ljava/util/concurrent/TimeUnit;

    .line 77
    .line 78
    const-string v3, "HOURS"

    .line 79
    .line 80
    const/4 v4, 0x5

    .line 81
    invoke-direct {v0, v3, v4, v2}, Ladbc;-><init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Ladbc;->f:Ladbc;

    .line 85
    .line 86
    aput-object v0, v1, v4

    .line 87
    .line 88
    new-instance v0, Ladbc;

    .line 89
    .line 90
    sget-object v2, Ljava/util/concurrent/TimeUnit;->DAYS:Ljava/util/concurrent/TimeUnit;

    .line 91
    .line 92
    const-string v3, "DAYS"

    .line 93
    .line 94
    const/4 v4, 0x6

    .line 95
    invoke-direct {v0, v3, v4, v2}, Ladbc;-><init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V

    .line 96
    .line 97
    .line 98
    sput-object v0, Ladbc;->g:Ladbc;

    .line 99
    .line 100
    aput-object v0, v1, v4

    .line 101
    .line 102
    sput-object v1, Ladbc;->i:[Ladbc;

    .line 103
    .line 104
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 105
    .line 106
    .line 107
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/util/concurrent/TimeUnit;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Ladbc;->h:Ljava/util/concurrent/TimeUnit;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ladbc;
    .locals 1

    .line 1
    sget-object v0, Ladbc;->i:[Ladbc;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ladbc;

    .line 8
    .line 9
    return-object v0
.end method
