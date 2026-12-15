.class public final enum Ldpo;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ldpo;

.field public static final enum b:Ldpo;

.field public static final enum c:Ldpo;

.field public static final enum d:Ldpo;

.field public static final enum e:Ldpo;

.field public static final synthetic f:Lacwt;

.field private static final synthetic h:[Ldpo;


# instance fields
.field public final g:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Ldpo;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "unknown"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Ldpo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Ldpo;->a:Ldpo;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    new-array v1, v1, [Ldpo;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Ldpo;

    .line 19
    .line 20
    const-string v2, "REMINDER"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "reminder"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Ldpo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Ldpo;->b:Ldpo;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Ldpo;

    .line 33
    .line 34
    const-string v2, "LIST"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "list"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Ldpo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Ldpo;->c:Ldpo;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Ldpo;

    .line 47
    .line 48
    const-string v2, "CALENDAR"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "calendar"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Ldpo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Ldpo;->d:Ldpo;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Ldpo;

    .line 61
    .line 62
    const-string v2, "TASKS"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v4, "tasks"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v4}, Ldpo;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Ldpo;->e:Ldpo;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    sput-object v1, Ldpo;->h:[Ldpo;

    .line 75
    .line 76
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 77
    .line 78
    .line 79
    move-result-object v0

    .line 80
    sput-object v0, Ldpo;->f:Lacwt;

    .line 81
    .line 82
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Ldpo;->g:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ldpo;
    .locals 1

    .line 1
    sget-object v0, Ldpo;->h:[Ldpo;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ldpo;

    .line 8
    .line 9
    return-object v0
.end method
