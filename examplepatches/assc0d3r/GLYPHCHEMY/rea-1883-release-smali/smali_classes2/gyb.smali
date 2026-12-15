.class public final enum Lgyb;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lgym;


# static fields
.field public static final enum a:Lgyb;

.field public static final enum b:Lgyb;

.field public static final enum c:Lgyb;

.field public static final enum d:Lgyb;

.field public static final enum e:Lgyb;

.field private static final synthetic f:[Lgyb;


# instance fields
.field private final g:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lgyb;

    .line 2
    .line 3
    const-string v1, "RENDER_SUCCESS"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lgyb;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lgyb;->a:Lgyb;

    .line 11
    .line 12
    const/4 v1, 0x5

    .line 13
    new-array v4, v1, [Lgyb;

    .line 14
    .line 15
    aput-object v0, v4, v2

    .line 16
    .line 17
    new-instance v0, Lgyb;

    .line 18
    .line 19
    const-string v2, "RENDER_REQUEST_FAILURE"

    .line 20
    .line 21
    const/4 v5, 0x2

    .line 22
    invoke-direct {v0, v2, v3, v5}, Lgyb;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lgyb;->b:Lgyb;

    .line 26
    .line 27
    aput-object v0, v4, v3

    .line 28
    .line 29
    new-instance v0, Lgyb;

    .line 30
    .line 31
    const-string v2, "LOAD_LIBRARY_FAILURE"

    .line 32
    .line 33
    const/4 v3, 0x3

    .line 34
    invoke-direct {v0, v2, v5, v3}, Lgyb;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lgyb;->c:Lgyb;

    .line 38
    .line 39
    aput-object v0, v4, v5

    .line 40
    .line 41
    new-instance v0, Lgyb;

    .line 42
    .line 43
    const-string v2, "DIR_FAILURE"

    .line 44
    .line 45
    const/4 v5, 0x4

    .line 46
    invoke-direct {v0, v2, v3, v5}, Lgyb;-><init>(Ljava/lang/String;II)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lgyb;->d:Lgyb;

    .line 50
    .line 51
    aput-object v0, v4, v3

    .line 52
    .line 53
    new-instance v0, Lgyb;

    .line 54
    .line 55
    const-string v2, "RENDER_FAILURE"

    .line 56
    .line 57
    invoke-direct {v0, v2, v5, v1}, Lgyb;-><init>(Ljava/lang/String;II)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lgyb;->e:Lgyb;

    .line 61
    .line 62
    aput-object v0, v4, v5

    .line 63
    .line 64
    sput-object v4, Lgyb;->f:[Lgyb;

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
    iput p3, p0, Lgyb;->g:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lgyb;
    .locals 1

    .line 1
    sget-object v0, Lgyb;->f:[Lgyb;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lgyb;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lgyb;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lgyb;->g:I

    .line 2
    .line 3
    return p0
.end method
