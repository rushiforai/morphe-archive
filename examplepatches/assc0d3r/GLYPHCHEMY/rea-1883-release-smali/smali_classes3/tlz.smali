.class public final enum Ltlz;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ltlz;

.field public static final enum b:Ltlz;

.field public static final enum c:Ltlz;

.field public static final enum d:Ltlz;

.field private static final synthetic f:[Ltlz;


# instance fields
.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Ltlz;

    .line 2
    .line 3
    const-string v1, "AVAILABLE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Ltlz;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Ltlz;->a:Ltlz;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Ltlz;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Ltlz;

    .line 17
    .line 18
    const-string v2, "CONNECTED"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Ltlz;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Ltlz;->b:Ltlz;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Ltlz;

    .line 29
    .line 30
    const-string v2, "TIMEOUT"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Ltlz;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Ltlz;->c:Ltlz;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Ltlz;

    .line 41
    .line 42
    const-string v2, "FAILED"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3, v3}, Ltlz;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Ltlz;->d:Ltlz;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    sput-object v1, Ltlz;->f:[Ltlz;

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
    iput p3, p0, Ltlz;->e:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ltlz;
    .locals 1

    .line 1
    sget-object v0, Ltlz;->f:[Ltlz;

    .line 2
    .line 3
    invoke-virtual {v0}, [Ltlz;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ltlz;

    .line 8
    .line 9
    return-object v0
.end method
