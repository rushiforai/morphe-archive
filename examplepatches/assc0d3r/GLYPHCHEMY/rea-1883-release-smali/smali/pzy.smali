.class public final enum Lpzy;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Lpzy;

.field public static final enum b:Lpzy;

.field public static final enum c:Lpzy;

.field public static final enum d:Lpzy;

.field public static final enum e:Lpzy;

.field private static final synthetic f:[Lpzy;


# instance fields
.field private final g:Ljava/lang/String;

.field private final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lpzy;

    .line 2
    .line 3
    const-string v1, "INIT"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "CrashProtector.Init"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lpzy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lpzy;->a:Lpzy;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    new-array v1, v1, [Lpzy;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lpzy;

    .line 19
    .line 20
    const-string v2, "INIT_ON_VERSION_CHANGE"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "CrashProtector.InitOnVersionChange"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lpzy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lpzy;->b:Lpzy;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lpzy;

    .line 33
    .line 34
    const-string v2, "READ_DATA"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "CrashProtector.ReadData"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lpzy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lpzy;->c:Lpzy;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lpzy;

    .line 47
    .line 48
    const-string v2, "READ_NATIVE_ANR"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "CrashProtector.ReadNativeAnr"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lpzy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lpzy;->d:Lpzy;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Lpzy;

    .line 61
    .line 62
    const-string v2, "SAVE_NATIVE_CRASH"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v4, "CrashProtector.SaveNativeCrash"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v4}, Lpzy;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Lpzy;->e:Lpzy;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    sput-object v1, Lpzy;->f:[Lpzy;

    .line 75
    .line 76
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lpzy;->g:Ljava/lang/String;

    .line 5
    .line 6
    const/16 p1, 0x3e8

    .line 7
    .line 8
    iput p1, p0, Lpzy;->h:I

    .line 9
    .line 10
    return-void
.end method

.method public static values()[Lpzy;
    .locals 1

    .line 1
    sget-object v0, Lpzy;->f:[Lpzy;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lpzy;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lpzy;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lpzy;->h:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpzy;->g:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
