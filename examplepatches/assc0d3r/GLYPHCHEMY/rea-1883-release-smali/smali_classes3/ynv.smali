.class public final enum Lynv;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lynv;

.field public static final enum b:Lynv;

.field public static final enum c:Lynv;

.field public static final enum d:Lynv;

.field public static final enum e:Lynv;

.field public static final enum f:Lynv;

.field private static final synthetic g:[Lynv;


# instance fields
.field private final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lynv;

    .line 2
    .line 3
    const-string v1, "UNKNOWN_CURVE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lynv;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lynv;->a:Lynv;

    .line 10
    .line 11
    const/4 v1, 0x6

    .line 12
    new-array v1, v1, [Lynv;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lynv;

    .line 17
    .line 18
    const-string v2, "NIST_P256"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    const/4 v4, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v4}, Lynv;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lynv;->b:Lynv;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lynv;

    .line 30
    .line 31
    const-string v2, "NIST_P384"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v4, v3}, Lynv;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lynv;->c:Lynv;

    .line 38
    .line 39
    aput-object v0, v1, v4

    .line 40
    .line 41
    new-instance v0, Lynv;

    .line 42
    .line 43
    const-string v2, "NIST_P521"

    .line 44
    .line 45
    const/4 v4, 0x4

    .line 46
    invoke-direct {v0, v2, v3, v4}, Lynv;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lynv;->d:Lynv;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lynv;

    .line 54
    .line 55
    const-string v2, "CURVE25519"

    .line 56
    .line 57
    const/4 v3, 0x5

    .line 58
    invoke-direct {v0, v2, v4, v3}, Lynv;-><init>(Ljava/lang/String;II)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lynv;->e:Lynv;

    .line 62
    .line 63
    aput-object v0, v1, v4

    .line 64
    .line 65
    new-instance v0, Lynv;

    .line 66
    .line 67
    const-string v2, "UNRECOGNIZED"

    .line 68
    .line 69
    const/4 v4, -0x1

    .line 70
    invoke-direct {v0, v2, v3, v4}, Lynv;-><init>(Ljava/lang/String;II)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lynv;->f:Lynv;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    sput-object v1, Lynv;->g:[Lynv;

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
    iput p3, p0, Lynv;->h:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Lynv;
    .locals 1

    .line 1
    if-eqz p0, :cond_4

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    if-eq p0, v0, :cond_3

    .line 5
    .line 6
    const/4 v0, 0x3

    .line 7
    if-eq p0, v0, :cond_2

    .line 8
    .line 9
    const/4 v0, 0x4

    .line 10
    if-eq p0, v0, :cond_1

    .line 11
    .line 12
    const/4 v0, 0x5

    .line 13
    if-eq p0, v0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x0

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    sget-object p0, Lynv;->e:Lynv;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_1
    sget-object p0, Lynv;->d:Lynv;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_2
    sget-object p0, Lynv;->c:Lynv;

    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_3
    sget-object p0, Lynv;->b:Lynv;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_4
    sget-object p0, Lynv;->a:Lynv;

    .line 30
    .line 31
    :goto_0
    return-object p0
.end method

.method public static values()[Lynv;
    .locals 1

    .line 1
    sget-object v0, Lynv;->g:[Lynv;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lynv;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lynv;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 1

    .line 1
    sget-object v0, Lynv;->f:Lynv;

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
    iget p0, p0, Lynv;->h:I

    .line 11
    .line 12
    :goto_0
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lynv;->h:I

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
