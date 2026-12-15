.class public final enum Lpef;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Lpef;

.field public static final enum b:Lpef;

.field public static final enum c:Lpef;

.field public static final enum d:Lpef;

.field private static final synthetic e:[Lpef;


# instance fields
.field private final f:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lpef;

    .line 2
    .line 3
    const-string v1, "ACTIVATE_KEYBOARD_TO_KEYBOARD_VIEW_SHOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "ActivateKeyboard.internel-time"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lpef;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lpef;->a:Lpef;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    new-array v1, v1, [Lpef;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lpef;

    .line 19
    .line 20
    const-string v2, "ACTIVATE_KEYBOARD_TO_KEYBOARD_READY"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "ActivateKeyboard.Ready-time"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lpef;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lpef;->b:Lpef;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lpef;

    .line 33
    .line 34
    const-string v2, "REQUEST_KEYBOARD_TO_KEYBOARD_READY"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "RequestKeyboard.Ready-time"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lpef;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lpef;->c:Lpef;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lpef;

    .line 47
    .line 48
    const-string v2, "REQUEST_KEYBOARD_TO_KEYBOARD_VIEW_SHOWN"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "RequestKeyboard.Shown-time"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lpef;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lpef;->d:Lpef;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    sput-object v1, Lpef;->e:[Lpef;

    .line 61
    .line 62
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lpef;->f:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lpef;
    .locals 1

    .line 1
    sget-object v0, Lpef;->e:[Lpef;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lpef;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lpef;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final synthetic a()I
    .locals 0

    .line 1
    const/4 p0, -0x1

    .line 2
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lpef;->f:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic c()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
