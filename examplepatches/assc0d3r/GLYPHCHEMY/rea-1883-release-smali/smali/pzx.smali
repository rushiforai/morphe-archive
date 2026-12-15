.class public final enum Lpzx;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lpzx;

.field public static final enum b:Lpzx;

.field public static final enum c:Lpzx;

.field public static final enum d:Lpzx;

.field public static final enum e:Lpzx;

.field private static final synthetic f:[Lpzx;


# instance fields
.field private final g:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lpzx;

    .line 2
    .line 3
    invoke-direct {v0}, Lpzx;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lpzx;->a:Lpzx;

    .line 7
    .line 8
    const/4 v1, 0x5

    .line 9
    new-array v1, v1, [Lpzx;

    .line 10
    .line 11
    const/4 v2, 0x0

    .line 12
    aput-object v0, v1, v2

    .line 13
    .line 14
    new-instance v0, Lpzx;

    .line 15
    .line 16
    const-string v2, "CRASH_IN_FLAG_SAFE_MODE"

    .line 17
    .line 18
    const/4 v3, 0x1

    .line 19
    const-string v4, "CrashProtector.InFlagSafeMode"

    .line 20
    .line 21
    invoke-direct {v0, v2, v3, v4}, Lpzx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lpzx;->b:Lpzx;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lpzx;

    .line 29
    .line 30
    const-string v2, "JAVA_CRASH"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    const-string v4, "CrashProtector.JavaCrash"

    .line 34
    .line 35
    invoke-direct {v0, v2, v3, v4}, Lpzx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lpzx;->c:Lpzx;

    .line 39
    .line 40
    aput-object v0, v1, v3

    .line 41
    .line 42
    new-instance v0, Lpzx;

    .line 43
    .line 44
    const-string v2, "CRASH_RECOVERY_MODE"

    .line 45
    .line 46
    const/4 v3, 0x3

    .line 47
    const-string v4, "CrashProtector.Recovery"

    .line 48
    .line 49
    invoke-direct {v0, v2, v3, v4}, Lpzx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 50
    .line 51
    .line 52
    sput-object v0, Lpzx;->d:Lpzx;

    .line 53
    .line 54
    aput-object v0, v1, v3

    .line 55
    .line 56
    new-instance v0, Lpzx;

    .line 57
    .line 58
    const-string v2, "CLEAR_CACHE_DIR"

    .line 59
    .line 60
    const/4 v3, 0x4

    .line 61
    const-string v4, "Crash.ClearCache"

    .line 62
    .line 63
    invoke-direct {v0, v2, v3, v4}, Lpzx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 64
    .line 65
    .line 66
    sput-object v0, Lpzx;->e:Lpzx;

    .line 67
    .line 68
    aput-object v0, v1, v3

    .line 69
    .line 70
    sput-object v1, Lpzx;->f:[Lpzx;

    .line 71
    .line 72
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    const-string v0, "NATIVE_CRASH"

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {p0, v0, v1}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 5
    .line 6
    .line 7
    const-string v0, ""

    .line 8
    .line 9
    iput-object v0, p0, Lpzx;->g:Ljava/lang/String;

    .line 10
    .line 11
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 12
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    iput-object p3, p0, Lpzx;->g:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lpzx;
    .locals 1

    .line 1
    sget-object v0, Lpzx;->f:[Lpzx;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lpzx;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lpzx;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/16 p0, 0x3e8

    .line 2
    .line 3
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpzx;->g:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
