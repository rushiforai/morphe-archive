.class public final enum Lzea;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lzea;

.field public static final enum b:Lzea;

.field public static final enum c:Lzea;

.field public static final enum d:Lzea;

.field private static final synthetic e:[Lzea;


# instance fields
.field private final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lzea;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lzea;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lzea;->a:Lzea;

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    new-array v4, v1, [Lzea;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lzea;

    .line 18
    .line 19
    const-string v2, "SEGMENTATION_FAULT"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lzea;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lzea;->b:Lzea;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lzea;

    .line 30
    .line 31
    const-string v2, "ABORT"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lzea;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lzea;->c:Lzea;

    .line 38
    .line 39
    aput-object v0, v4, v5

    .line 40
    .line 41
    new-instance v0, Lzea;

    .line 42
    .line 43
    const-string v2, "ANR"

    .line 44
    .line 45
    invoke-direct {v0, v2, v3, v1}, Lzea;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lzea;->d:Lzea;

    .line 49
    .line 50
    aput-object v0, v4, v3

    .line 51
    .line 52
    sput-object v4, Lzea;->e:[Lzea;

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
    iput p3, p0, Lzea;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static b(I)Lzea;
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, v0, :cond_3

    .line 3
    .line 4
    const/4 v0, 0x2

    .line 5
    if-eq p0, v0, :cond_2

    .line 6
    .line 7
    const/4 v0, 0x3

    .line 8
    if-eq p0, v0, :cond_1

    .line 9
    .line 10
    const/4 v0, 0x4

    .line 11
    if-eq p0, v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object p0, Lzea;->d:Lzea;

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_1
    sget-object p0, Lzea;->c:Lzea;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_2
    sget-object p0, Lzea;->b:Lzea;

    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_3
    sget-object p0, Lzea;->a:Lzea;

    .line 25
    .line 26
    :goto_0
    return-object p0
.end method

.method public static values()[Lzea;
    .locals 1

    .line 1
    sget-object v0, Lzea;->e:[Lzea;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lzea;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lzea;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lzea;->f:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lzea;->f:I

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
