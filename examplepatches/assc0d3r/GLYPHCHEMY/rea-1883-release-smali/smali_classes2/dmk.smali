.class public final enum Ldmk;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ldmk;

.field public static final enum b:Ldmk;

.field public static final enum c:Ldmk;

.field private static final synthetic e:[Ldmk;


# instance fields
.field public final d:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Ldmk;

    .line 2
    .line 3
    const/high16 v1, 0x40000000    # 2.0f

    .line 4
    .line 5
    const-string v2, "EXACTLY"

    .line 6
    .line 7
    const/4 v3, 0x0

    .line 8
    invoke-direct {v0, v2, v3, v1}, Ldmk;-><init>(Ljava/lang/String;II)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Ldmk;->a:Ldmk;

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    new-array v1, v1, [Ldmk;

    .line 15
    .line 16
    aput-object v0, v1, v3

    .line 17
    .line 18
    new-instance v0, Ldmk;

    .line 19
    .line 20
    const/high16 v2, -0x80000000

    .line 21
    .line 22
    const-string v4, "AT_MOST"

    .line 23
    .line 24
    const/4 v5, 0x1

    .line 25
    invoke-direct {v0, v4, v5, v2}, Ldmk;-><init>(Ljava/lang/String;II)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Ldmk;->b:Ldmk;

    .line 29
    .line 30
    aput-object v0, v1, v5

    .line 31
    .line 32
    new-instance v0, Ldmk;

    .line 33
    .line 34
    const-string v2, "UNSPECIFIED"

    .line 35
    .line 36
    const/4 v4, 0x2

    .line 37
    invoke-direct {v0, v2, v4, v3}, Ldmk;-><init>(Ljava/lang/String;II)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Ldmk;->c:Ldmk;

    .line 41
    .line 42
    aput-object v0, v1, v4

    .line 43
    .line 44
    sput-object v1, Ldmk;->e:[Ldmk;

    .line 45
    .line 46
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Ldmk;->d:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ldmk;
    .locals 1

    .line 1
    sget-object v0, Ldmk;->e:[Ldmk;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ldmk;

    .line 8
    .line 9
    return-object v0
.end method
