.class public final enum Lghn;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lghn;

.field public static final enum b:Lghn;

.field public static final enum c:Lghn;

.field public static final enum d:Lghn;

.field private static final synthetic e:[Lghn;


# instance fields
.field private final f:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lghn;

    .line 2
    .line 3
    const-string v1, "START_TRACKING"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Lghn;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lghn;->a:Lghn;

    .line 10
    .line 11
    const/4 v1, 0x4

    .line 12
    new-array v1, v1, [Lghn;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lghn;

    .line 17
    .line 18
    const-string v2, "STOP_TRACKING"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Lghn;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lghn;->b:Lghn;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lghn;

    .line 29
    .line 30
    const-string v2, "UNDO_RATE"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    const-string v4, "PCv2.Undo.Rate"

    .line 34
    .line 35
    invoke-direct {v0, v2, v3, v4}, Lghn;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lghn;->c:Lghn;

    .line 39
    .line 40
    aput-object v0, v1, v3

    .line 41
    .line 42
    new-instance v0, Lghn;

    .line 43
    .line 44
    const-string v2, "UNDO_AND_EDIT_RATE"

    .line 45
    .line 46
    const/4 v3, 0x3

    .line 47
    const-string v4, "PCv2.UndoEdit.Rate"

    .line 48
    .line 49
    invoke-direct {v0, v2, v3, v4}, Lghn;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 50
    .line 51
    .line 52
    sput-object v0, Lghn;->d:Lghn;

    .line 53
    .line 54
    aput-object v0, v1, v3

    .line 55
    .line 56
    sput-object v1, Lghn;->e:[Lghn;

    .line 57
    .line 58
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    const-string p1, ""

    .line 5
    .line 6
    iput-object p1, p0, Lghn;->f:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 9
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    iput-object p3, p0, Lghn;->f:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lghn;
    .locals 1

    .line 1
    sget-object v0, Lghn;->e:[Lghn;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lghn;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lghn;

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

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lghn;->f:Ljava/lang/String;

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
