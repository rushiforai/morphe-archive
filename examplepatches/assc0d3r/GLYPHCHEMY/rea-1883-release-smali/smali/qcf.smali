.class public final enum Lqcf;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lqcf;

.field public static final enum b:Lqcf;

.field public static final enum c:Lqcf;

.field public static final enum d:Lqcf;

.field public static final enum e:Lqcf;

.field public static final enum f:Lqcf;

.field private static final synthetic g:[Lqcf;


# instance fields
.field private final h:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lqcf;

    .line 2
    .line 3
    const-string v1, "MDD_DOWNLOAD_REQUESTED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Lqcf;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lqcf;->a:Lqcf;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    new-array v1, v1, [Lqcf;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lqcf;

    .line 17
    .line 18
    const-string v2, "MDD_DOWNLOAD_STARTED"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Lqcf;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lqcf;->b:Lqcf;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lqcf;

    .line 29
    .line 30
    const-string v2, "MDD_DOWNLOAD_FAILED"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3}, Lqcf;-><init>(Ljava/lang/String;I)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lqcf;->c:Lqcf;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lqcf;

    .line 41
    .line 42
    const-string v2, "MDD_DOWNLOAD_FINISHED"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3}, Lqcf;-><init>(Ljava/lang/String;I)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lqcf;->d:Lqcf;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    new-instance v0, Lqcf;

    .line 53
    .line 54
    const-string v2, "MDD_DOWNLOAD_CANCELLED"

    .line 55
    .line 56
    const/4 v3, 0x4

    .line 57
    invoke-direct {v0, v2, v3}, Lqcf;-><init>(Ljava/lang/String;I)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lqcf;->e:Lqcf;

    .line 61
    .line 62
    aput-object v0, v1, v3

    .line 63
    .line 64
    new-instance v0, Lqcf;

    .line 65
    .line 66
    invoke-direct {v0}, Lqcf;-><init>()V

    .line 67
    .line 68
    .line 69
    sput-object v0, Lqcf;->f:Lqcf;

    .line 70
    .line 71
    const/4 v2, 0x5

    .line 72
    aput-object v0, v1, v2

    .line 73
    .line 74
    sput-object v1, Lqcf;->g:[Lqcf;

    .line 75
    .line 76
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    const-string v0, "MDD_METADATA_CLEANUP_RESULT"

    .line 2
    .line 3
    const/4 v1, 0x5

    .line 4
    invoke-direct {p0, v0, v1}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 5
    .line 6
    .line 7
    const-string v0, "MddMetadataCleanup.Result"

    .line 8
    .line 9
    iput-object v0, p0, Lqcf;->h:Ljava/lang/String;

    .line 10
    .line 11
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 12
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    const-string p1, ""

    iput-object p1, p0, Lqcf;->h:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lqcf;
    .locals 1

    .line 1
    sget-object v0, Lqcf;->g:[Lqcf;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lqcf;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lqcf;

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
    iget-object p0, p0, Lqcf;->h:Ljava/lang/String;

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
