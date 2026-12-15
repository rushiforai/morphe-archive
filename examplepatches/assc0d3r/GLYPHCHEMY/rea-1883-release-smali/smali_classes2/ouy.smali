.class public final enum Louy;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Louy;

.field public static final enum b:Louy;

.field public static final enum c:Louy;

.field public static final enum d:Louy;

.field public static final enum e:Louy;

.field public static final enum f:Louy;

.field private static final synthetic g:[Louy;


# instance fields
.field private final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Louy;

    .line 2
    .line 3
    const-string v1, "WRITING_TOOLS_V2_BACKEND_TYPE_UNSPECIFIED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Louy;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Louy;->a:Louy;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    new-array v1, v1, [Louy;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Louy;

    .line 17
    .line 18
    const-string v2, "WRITING_TOOLS_V2_BACKEND_TYPE_GBOARD_SERVER"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Louy;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Louy;->b:Louy;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Louy;

    .line 29
    .line 30
    const-string v2, "WRITING_TOOLS_V2_BACKEND_TYPE_PRIVATE_INFERENCE_AICORE"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Louy;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Louy;->c:Louy;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Louy;

    .line 41
    .line 42
    const-string v2, "WRITING_TOOLS_V2_BACKEND_TYPE_PRIVATE_INFERENCE_ASTREA"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3, v3}, Louy;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Louy;->d:Louy;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    new-instance v0, Louy;

    .line 53
    .line 54
    const-string v2, "WRITING_TOOLS_V2_BACKEND_TYPE_PRIVATE_INFERENCE_ASTREA_WITH_AICORE_FALLBACK"

    .line 55
    .line 56
    const/4 v3, 0x4

    .line 57
    invoke-direct {v0, v2, v3, v3}, Louy;-><init>(Ljava/lang/String;II)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Louy;->e:Louy;

    .line 61
    .line 62
    aput-object v0, v1, v3

    .line 63
    .line 64
    new-instance v0, Louy;

    .line 65
    .line 66
    const/4 v2, -0x1

    .line 67
    const-string v3, "UNRECOGNIZED"

    .line 68
    .line 69
    const/4 v4, 0x5

    .line 70
    invoke-direct {v0, v3, v4, v2}, Louy;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Louy;->f:Louy;

    .line 74
    .line 75
    aput-object v0, v1, v4

    .line 76
    .line 77
    sput-object v1, Louy;->g:[Louy;

    .line 78
    .line 79
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Louy;->h:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Louy;
    .locals 1

    .line 1
    if-eqz p0, :cond_4

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_3

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p0, v0, :cond_2

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    if-eq p0, v0, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x4

    .line 13
    if-eq p0, v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object p0, Louy;->e:Louy;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    sget-object p0, Louy;->d:Louy;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_2
    sget-object p0, Louy;->c:Louy;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_3
    sget-object p0, Louy;->b:Louy;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_4
    sget-object p0, Louy;->a:Louy;

    .line 30
    .line 31
    :goto_0
    return-object p0
.end method

.method public static values()[Louy;
    .locals 1

    .line 1
    sget-object v0, Louy;->g:[Louy;

    .line 2
    .line 3
    invoke-virtual {v0}, [Louy;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Louy;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Louy;->f:Louy;

    .line 2
    .line 3
    if-ne p0, v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Laaxv;->b()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    iget p0, p0, Louy;->h:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Louy;->h:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
