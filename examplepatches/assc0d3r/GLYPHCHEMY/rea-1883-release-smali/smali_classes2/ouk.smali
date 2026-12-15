.class public final enum Louk;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Louk;

.field public static final enum b:Louk;

.field public static final enum c:Louk;

.field public static final enum d:Louk;

.field public static final enum e:Louk;

.field public static final enum f:Louk;

.field private static final synthetic g:[Louk;


# instance fields
.field private final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Louk;

    .line 2
    .line 3
    const-string v1, "INSTRUCTION_CLASS_UNSPECIFIED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Louk;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Louk;->a:Louk;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    new-array v1, v1, [Louk;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Louk;

    .line 17
    .line 18
    const-string v2, "INSTRUCTION_CLASS_COMPOSITION"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Louk;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Louk;->b:Louk;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Louk;

    .line 29
    .line 30
    const-string v2, "INSTRUCTION_CLASS_MODIFICATION"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Louk;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Louk;->c:Louk;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Louk;

    .line 41
    .line 42
    const-string v2, "INSTRUCTION_CLASS_USER_COMPOSED"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3, v3}, Louk;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Louk;->d:Louk;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    new-instance v0, Louk;

    .line 53
    .line 54
    const/16 v2, 0x64

    .line 55
    .line 56
    const-string v3, "INSTRUCTION_CLASS_INVALID"

    .line 57
    .line 58
    const/4 v4, 0x4

    .line 59
    invoke-direct {v0, v3, v4, v2}, Louk;-><init>(Ljava/lang/String;II)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Louk;->e:Louk;

    .line 63
    .line 64
    aput-object v0, v1, v4

    .line 65
    .line 66
    new-instance v0, Louk;

    .line 67
    .line 68
    const/4 v2, -0x1

    .line 69
    const-string v3, "UNRECOGNIZED"

    .line 70
    .line 71
    const/4 v4, 0x5

    .line 72
    invoke-direct {v0, v3, v4, v2}, Louk;-><init>(Ljava/lang/String;II)V

    .line 73
    .line 74
    .line 75
    sput-object v0, Louk;->f:Louk;

    .line 76
    .line 77
    aput-object v0, v1, v4

    .line 78
    .line 79
    sput-object v1, Louk;->g:[Louk;

    .line 80
    .line 81
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Louk;->h:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Louk;
    .locals 1

    .line 1
    sget-object v0, Louk;->g:[Louk;

    .line 2
    .line 3
    invoke-virtual {v0}, [Louk;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Louk;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Louk;->f:Louk;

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
    iget p0, p0, Louk;->h:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Louk;->h:I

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
