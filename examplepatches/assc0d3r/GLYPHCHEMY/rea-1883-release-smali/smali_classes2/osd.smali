.class public final enum Losd;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Losd;

.field public static final enum b:Losd;

.field public static final enum c:Losd;

.field public static final enum d:Losd;

.field public static final enum e:Losd;

.field public static final enum f:Losd;

.field public static final enum g:Losd;

.field private static final synthetic h:[Losd;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Losd;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Losd;->a:Losd;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    new-array v1, v1, [Losd;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Losd;

    .line 17
    .line 18
    const-string v2, "READY"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Losd;->b:Losd;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Losd;

    .line 29
    .line 30
    const-string v2, "AI_CORE_CONNECTION_ERROR"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Losd;->c:Losd;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Losd;

    .line 41
    .line 42
    const-string v2, "AI_CORE_MODEL_NOT_FOUND"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Losd;->d:Losd;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    new-instance v0, Losd;

    .line 53
    .line 54
    const-string v2, "AI_CORE_MODEL_DOWNLOADABLE"

    .line 55
    .line 56
    const/4 v3, 0x4

    .line 57
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Losd;->e:Losd;

    .line 61
    .line 62
    aput-object v0, v1, v3

    .line 63
    .line 64
    new-instance v0, Losd;

    .line 65
    .line 66
    const-string v2, "AI_CORE_MODEL_DOWNLOADING"

    .line 67
    .line 68
    const/4 v3, 0x5

    .line 69
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 70
    .line 71
    .line 72
    sput-object v0, Losd;->f:Losd;

    .line 73
    .line 74
    aput-object v0, v1, v3

    .line 75
    .line 76
    new-instance v0, Losd;

    .line 77
    .line 78
    const-string v2, "HYBRID_MODEL_TEMPORARILY_UNAVAILABLE"

    .line 79
    .line 80
    const/4 v3, 0x6

    .line 81
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Losd;->g:Losd;

    .line 85
    .line 86
    aput-object v0, v1, v3

    .line 87
    .line 88
    sput-object v1, Losd;->h:[Losd;

    .line 89
    .line 90
    return-void
.end method

.method public static values()[Losd;
    .locals 1

    .line 1
    sget-object v0, Losd;->h:[Losd;

    .line 2
    .line 3
    invoke-virtual {v0}, [Losd;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Losd;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()Z
    .locals 1

    .line 1
    sget-object v0, Losd;->b:Losd;

    .line 2
    .line 3
    if-eq p0, v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Losd;->g:Losd;

    .line 6
    .line 7
    if-eq p0, v0, :cond_0

    .line 8
    .line 9
    sget-object v0, Losd;->f:Losd;

    .line 10
    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    sget-object v0, Losd;->e:Losd;

    .line 14
    .line 15
    if-eq p0, v0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x0

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x1

    .line 20
    :goto_0
    return p0
.end method

.method public final b()Z
    .locals 1

    .line 1
    sget-object v0, Losd;->b:Losd;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method
