.class public final enum Lntw;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lntr;


# static fields
.field public static final enum a:Lntw;

.field public static final enum b:Lntw;

.field public static final enum c:Lntw;

.field public static final enum d:Lntw;

.field private static final synthetic e:[Lntw;


# instance fields
.field private final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lntw;

    .line 2
    .line 3
    const-string v1, "STARTED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lntw;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lntw;->a:Lntw;

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    new-array v4, v1, [Lntw;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lntw;

    .line 18
    .line 19
    const-string v2, "STOPPED_SUCCESSFULLY"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lntw;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lntw;->b:Lntw;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lntw;

    .line 30
    .line 31
    const-string v2, "STOPPED_FAILED"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lntw;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lntw;->c:Lntw;

    .line 38
    .line 39
    aput-object v0, v4, v5

    .line 40
    .line 41
    new-instance v0, Lntw;

    .line 42
    .line 43
    const-string v2, "CANCELLED"

    .line 44
    .line 45
    invoke-direct {v0, v2, v3, v1}, Lntw;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lntw;->d:Lntw;

    .line 49
    .line 50
    aput-object v0, v4, v3

    .line 51
    .line 52
    sput-object v4, Lntw;->e:[Lntw;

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
    iput p3, p0, Lntw;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lntw;
    .locals 1

    .line 1
    sget-object v0, Lntw;->e:[Lntw;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lntw;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lntw;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lntw;->f:I

    .line 2
    .line 3
    return p0
.end method
