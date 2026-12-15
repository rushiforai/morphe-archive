.class public final enum Labnc;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Labnc;

.field public static final enum b:Labnc;

.field public static final enum c:Labnc;

.field public static final enum d:Labnc;

.field private static final synthetic e:[Labnc;


# instance fields
.field private final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Labnc;

    .line 2
    .line 3
    const-string v1, "NAME_DETECTION_METHOD_UNSPECIFIED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Labnc;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Labnc;->a:Labnc;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Labnc;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Labnc;

    .line 17
    .line 18
    const-string v2, "NAME_DETECTION_METHOD_NOT_A_NAME"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Labnc;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Labnc;->b:Labnc;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Labnc;

    .line 29
    .line 30
    const-string v2, "NAME_DETECTION_METHOD_PREFIXES"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Labnc;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Labnc;->c:Labnc;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Labnc;

    .line 41
    .line 42
    const-string v2, "NAME_DETECTION_METHOD_TCLIB_NER"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3, v3}, Labnc;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Labnc;->d:Labnc;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    sput-object v1, Labnc;->e:[Labnc;

    .line 53
    .line 54
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Labnc;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Labnc;
    .locals 1

    .line 1
    if-eqz p0, :cond_3

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    if-eq p0, v0, :cond_2

    .line 5
    .line 6
    const/4 v0, 0x2

    .line 7
    if-eq p0, v0, :cond_1

    .line 8
    .line 9
    const/4 v0, 0x3

    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/4 p0, 0x0

    .line 13
    goto :goto_0

    .line 14
    :cond_0
    sget-object p0, Labnc;->d:Labnc;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_1
    sget-object p0, Labnc;->c:Labnc;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_2
    sget-object p0, Labnc;->b:Labnc;

    .line 21
    .line 22
    goto :goto_0

    .line 23
    :cond_3
    sget-object p0, Labnc;->a:Labnc;

    .line 24
    .line 25
    :goto_0
    return-object p0
.end method

.method public static values()[Labnc;
    .locals 1

    .line 1
    sget-object v0, Labnc;->e:[Labnc;

    .line 2
    .line 3
    invoke-virtual {v0}, [Labnc;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Labnc;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Labnc;->f:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Labnc;->f:I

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
