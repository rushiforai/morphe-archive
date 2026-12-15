.class public final enum Lqsv;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lqsv;

.field public static final enum b:Lqsv;

.field public static final enum c:Lqsv;

.field private static final synthetic e:[Lqsv;


# instance fields
.field public final d:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lqsv;

    .line 2
    .line 3
    const-string v1, "SLOW_OPEN_KEYBOARD_COLD"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "slow-open-keyboard-cold"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lqsv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lqsv;->a:Lqsv;

    .line 12
    .line 13
    const/4 v1, 0x3

    .line 14
    new-array v1, v1, [Lqsv;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lqsv;

    .line 19
    .line 20
    const-string v2, "SLOW_OPEN_KEYBOARD_POST_TRIM"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "slow-open-keyboard-post-trim"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lqsv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lqsv;->b:Lqsv;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lqsv;

    .line 33
    .line 34
    const-string v2, "SLOW_OPEN_KEYBOARD_HOT"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "slow-open-keyboard-hot"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lqsv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lqsv;->c:Lqsv;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    sput-object v1, Lqsv;->e:[Lqsv;

    .line 47
    .line 48
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lqsv;->d:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lqsv;
    .locals 1

    .line 1
    sget-object v0, Lqsv;->e:[Lqsv;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lqsv;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lqsv;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/16 p0, 0x3e8

    .line 2
    .line 3
    return p0
.end method

.method public final synthetic b()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, ""

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
