.class public final enum Lxqw;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lxqw;

.field public static final enum b:Lxqw;

.field public static final enum c:Lxqw;

.field public static final enum d:Lxqw;

.field public static final enum e:Lxqw;

.field private static final synthetic g:[Lxqw;


# instance fields
.field public final f:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lxqw;

    .line 2
    .line 3
    const-string v1, "FREE_CURSOR_SWIPE_DIRECTION_UNSPECIFIED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lxqw;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lxqw;->a:Lxqw;

    .line 10
    .line 11
    const/4 v1, 0x5

    .line 12
    new-array v1, v1, [Lxqw;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lxqw;

    .line 17
    .line 18
    const-string v2, "FREE_CURSOR_SWIPE_DIRECTION_LEFT"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Lxqw;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lxqw;->b:Lxqw;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lxqw;

    .line 29
    .line 30
    const-string v2, "FREE_CURSOR_SWIPE_DIRECTION_RIGHT"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Lxqw;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lxqw;->c:Lxqw;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    new-instance v0, Lxqw;

    .line 41
    .line 42
    const-string v2, "FREE_CURSOR_SWIPE_DIRECTION_UP"

    .line 43
    .line 44
    const/4 v3, 0x3

    .line 45
    invoke-direct {v0, v2, v3, v3}, Lxqw;-><init>(Ljava/lang/String;II)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lxqw;->d:Lxqw;

    .line 49
    .line 50
    aput-object v0, v1, v3

    .line 51
    .line 52
    new-instance v0, Lxqw;

    .line 53
    .line 54
    const-string v2, "FREE_CURSOR_SWIPE_DIRECTION_DOWN"

    .line 55
    .line 56
    const/4 v3, 0x4

    .line 57
    invoke-direct {v0, v2, v3, v3}, Lxqw;-><init>(Ljava/lang/String;II)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lxqw;->e:Lxqw;

    .line 61
    .line 62
    aput-object v0, v1, v3

    .line 63
    .line 64
    sput-object v1, Lxqw;->g:[Lxqw;

    .line 65
    .line 66
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lxqw;->f:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lxqw;
    .locals 1

    .line 1
    sget-object v0, Lxqw;->g:[Lxqw;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lxqw;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lxqw;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lxqw;->f:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lxqw;->f:I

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
