.class public final enum Loss;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Loss;

.field public static final enum b:Loss;

.field public static final enum c:Loss;

.field public static final enum d:Loss;

.field private static final synthetic f:[Loss;


# instance fields
.field public final e:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Loss;

    .line 2
    .line 3
    const-string v1, "REQUEST"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "LLM.Request"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Loss;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Loss;->a:Loss;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    new-array v1, v1, [Loss;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Loss;

    .line 19
    .line 20
    const-string v2, "REQUEST_CACHE"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "LLM.RequestCache"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Loss;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Loss;->b:Loss;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Loss;

    .line 33
    .line 34
    const-string v2, "PI_ASTREA_CONNECTION"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "Pi.AstreaConnection"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Loss;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Loss;->c:Loss;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Loss;

    .line 47
    .line 48
    invoke-direct {v0}, Loss;-><init>()V

    .line 49
    .line 50
    .line 51
    sput-object v0, Loss;->d:Loss;

    .line 52
    .line 53
    const/4 v2, 0x3

    .line 54
    aput-object v0, v1, v2

    .line 55
    .line 56
    sput-object v1, Loss;->f:[Loss;

    .line 57
    .line 58
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    const-string v0, "INFERENCE_START"

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    invoke-direct {p0, v0, v1}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 5
    .line 6
    .line 7
    const-string v0, ""

    .line 8
    .line 9
    iput-object v0, p0, Loss;->e:Ljava/lang/String;

    .line 10
    .line 11
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 12
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    iput-object p3, p0, Loss;->e:Ljava/lang/String;

    return-void
.end method

.method public static values()[Loss;
    .locals 1

    .line 1
    sget-object v0, Loss;->f:[Loss;

    .line 2
    .line 3
    invoke-virtual {v0}, [Loss;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Loss;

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
    iget-object p0, p0, Loss;->e:Ljava/lang/String;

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
