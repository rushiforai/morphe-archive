.class public final enum Lacob;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lacie;


# static fields
.field public static final enum a:Lacob;

.field public static final enum b:Lacob;

.field public static final enum c:Lacob;

.field public static final enum d:Lacob;

.field public static final enum e:Lacob;

.field public static final enum f:Lacob;

.field private static final synthetic g:[Lacob;


# instance fields
.field private final h:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lacob;

    .line 2
    .line 3
    const-string v1, "SUBCHANNEL_SHUTDOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "subchannel shutdown"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lacob;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lacob;->a:Lacob;

    .line 12
    .line 13
    const/4 v1, 0x6

    .line 14
    new-array v1, v1, [Lacob;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lacob;

    .line 19
    .line 20
    const-string v2, "CONNECTION_RESET"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "connection reset"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lacob;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lacob;->b:Lacob;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lacob;

    .line 33
    .line 34
    const-string v2, "CONNECTION_TIMED_OUT"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "connection timed out"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lacob;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lacob;->c:Lacob;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lacob;

    .line 47
    .line 48
    const-string v2, "CONNECTION_ABORTED"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "connection aborted"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lacob;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lacob;->d:Lacob;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Lacob;

    .line 61
    .line 62
    const-string v2, "SOCKET_ERROR"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v4, "socket error"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v4}, Lacob;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Lacob;->e:Lacob;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    new-instance v0, Lacob;

    .line 75
    .line 76
    const-string v2, "UNKNOWN"

    .line 77
    .line 78
    const/4 v3, 0x5

    .line 79
    const-string v4, "unknown"

    .line 80
    .line 81
    invoke-direct {v0, v2, v3, v4}, Lacob;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Lacob;->f:Lacob;

    .line 85
    .line 86
    aput-object v0, v1, v3

    .line 87
    .line 88
    sput-object v1, Lacob;->g:[Lacob;

    .line 89
    .line 90
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lacob;->h:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lacob;
    .locals 1

    .line 1
    sget-object v0, Lacob;->g:[Lacob;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lacob;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lacob;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lacob;->h:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
