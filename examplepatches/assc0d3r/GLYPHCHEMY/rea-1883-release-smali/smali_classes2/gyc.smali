.class public final enum Lgyc;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lgym;


# static fields
.field public static final enum a:Lgyc;

.field public static final enum b:Lgyc;

.field public static final enum c:Lgyc;

.field public static final enum d:Lgyc;

.field public static final enum e:Lgyc;

.field public static final enum f:Lgyc;

.field public static final enum g:Lgyc;

.field private static final synthetic h:[Lgyc;


# instance fields
.field private final i:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lgyc;

    .line 2
    .line 3
    const-string v1, "FEATURE_SPLIT_MODULE_IS_READY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lgyc;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lgyc;->a:Lgyc;

    .line 11
    .line 12
    const/4 v1, 0x7

    .line 13
    new-array v4, v1, [Lgyc;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lgyc;

    .line 18
    .line 19
    const-string v2, "FEATURE_SPLIT_MODULE_IS_NOT_READY"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lgyc;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lgyc;->b:Lgyc;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lgyc;

    .line 30
    .line 31
    const-string v2, "FEATURE_SPLIT_MODULE_IS_NOT_ENABLED"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lgyc;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lgyc;->c:Lgyc;

    .line 38
    .line 39
    aput-object v0, v4, v5

    .line 40
    .line 41
    new-instance v0, Lgyc;

    .line 42
    .line 43
    const-string v2, "DYNAMIC_ART_INFORMATION_IS_NOT_PRESENT"

    .line 44
    .line 45
    const/4 v5, 0x4

    .line 46
    invoke-direct {v0, v2, v3, v5}, Lgyc;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lgyc;->d:Lgyc;

    .line 50
    .line 51
    aput-object v0, v4, v3

    .line 52
    .line 53
    new-instance v0, Lgyc;

    .line 54
    .line 55
    const-string v2, "DYNAMIC_ART_IS_NOT_ENABLED"

    .line 56
    .line 57
    const/4 v3, 0x5

    .line 58
    invoke-direct {v0, v2, v5, v3}, Lgyc;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lgyc;->e:Lgyc;

    .line 62
    .line 63
    aput-object v0, v4, v5

    .line 64
    .line 65
    new-instance v0, Lgyc;

    .line 66
    .line 67
    const-string v2, "EDITOR_MIME_TYPE_IS_NOT_PNG"

    .line 68
    .line 69
    const/4 v5, 0x6

    .line 70
    invoke-direct {v0, v2, v3, v5}, Lgyc;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lgyc;->f:Lgyc;

    .line 74
    .line 75
    aput-object v0, v4, v3

    .line 76
    .line 77
    new-instance v0, Lgyc;

    .line 78
    .line 79
    const-string v2, "SUPPORTED"

    .line 80
    .line 81
    invoke-direct {v0, v2, v5, v1}, Lgyc;-><init>(Ljava/lang/String;II)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Lgyc;->g:Lgyc;

    .line 85
    .line 86
    aput-object v0, v4, v5

    .line 87
    .line 88
    sput-object v4, Lgyc;->h:[Lgyc;

    .line 89
    .line 90
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lgyc;->i:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lgyc;
    .locals 1

    .line 1
    sget-object v0, Lgyc;->h:[Lgyc;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lgyc;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lgyc;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lgyc;->i:I

    .line 2
    .line 3
    return p0
.end method
