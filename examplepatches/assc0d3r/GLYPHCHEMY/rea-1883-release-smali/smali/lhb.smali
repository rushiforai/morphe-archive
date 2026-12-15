.class public final enum Llhb;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Llhb;

.field public static final enum b:Llhb;

.field public static final enum c:Llhb;

.field public static final enum d:Llhb;

.field private static final synthetic f:[Llhb;


# instance fields
.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Llhb;

    .line 2
    .line 3
    const-string v1, "ZWIEBACK"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    invoke-direct {v0, v1, v2, v3}, Llhb;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Llhb;->a:Llhb;

    .line 11
    .line 12
    const/4 v1, 0x4

    .line 13
    new-array v4, v1, [Llhb;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Llhb;

    .line 18
    .line 19
    const-string v2, "ANDROID_ID"

    .line 20
    .line 21
    const/4 v5, 0x1

    .line 22
    invoke-direct {v0, v2, v5, v1}, Llhb;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Llhb;->b:Llhb;

    .line 26
    .line 27
    aput-object v0, v4, v5

    .line 28
    .line 29
    new-instance v0, Llhb;

    .line 30
    .line 31
    const-string v1, "GAIA"

    .line 32
    .line 33
    const/16 v2, 0x8

    .line 34
    .line 35
    invoke-direct {v0, v1, v3, v2}, Llhb;-><init>(Ljava/lang/String;II)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Llhb;->c:Llhb;

    .line 39
    .line 40
    aput-object v0, v4, v3

    .line 41
    .line 42
    new-instance v0, Llhb;

    .line 43
    .line 44
    const/16 v1, 0x10

    .line 45
    .line 46
    const-string v2, "ACCOUNT_NAME"

    .line 47
    .line 48
    const/4 v3, 0x3

    .line 49
    invoke-direct {v0, v2, v3, v1}, Llhb;-><init>(Ljava/lang/String;II)V

    .line 50
    .line 51
    .line 52
    sput-object v0, Llhb;->d:Llhb;

    .line 53
    .line 54
    aput-object v0, v4, v3

    .line 55
    .line 56
    sput-object v4, Llhb;->f:[Llhb;

    .line 57
    .line 58
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Llhb;->e:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Llhb;
    .locals 1

    .line 1
    sget-object v0, Llhb;->f:[Llhb;

    .line 2
    .line 3
    invoke-virtual {v0}, [Llhb;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Llhb;

    .line 8
    .line 9
    return-object v0
.end method
