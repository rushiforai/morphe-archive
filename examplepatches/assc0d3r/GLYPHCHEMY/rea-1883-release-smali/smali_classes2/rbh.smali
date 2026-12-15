.class public final enum Lrbh;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lrbh;

.field public static final enum b:Lrbh;

.field public static final enum c:Lrbh;

.field public static final enum d:Lrbh;

.field private static final synthetic f:[Lrbh;


# instance fields
.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lrbh;

    .line 2
    .line 3
    const-string v1, "HEADER"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lrbh;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lrbh;->a:Lrbh;

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    new-array v4, v1, [Lrbh;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lrbh;

    .line 18
    .line 19
    const-string v2, "WIDGET_CANDIDATES_BY_CLICK"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lrbh;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lrbh;->b:Lrbh;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lrbh;

    .line 30
    .line 31
    const-string v2, "FLOATING_CANDIDATES_BY_CLICK"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lrbh;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lrbh;->c:Lrbh;

    .line 38
    .line 39
    aput-object v0, v4, v5

    .line 40
    .line 41
    new-instance v0, Lrbh;

    .line 42
    .line 43
    const-string v2, "FLOATING_CANDIDATES_BY_PK_ENTER"

    .line 44
    .line 45
    invoke-direct {v0, v2, v3, v1}, Lrbh;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lrbh;->d:Lrbh;

    .line 49
    .line 50
    aput-object v0, v4, v3

    .line 51
    .line 52
    sput-object v4, Lrbh;->f:[Lrbh;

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
    iput p3, p0, Lrbh;->e:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lrbh;
    .locals 1

    .line 1
    sget-object v0, Lrbh;->f:[Lrbh;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lrbh;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lrbh;

    .line 8
    .line 9
    return-object v0
.end method
