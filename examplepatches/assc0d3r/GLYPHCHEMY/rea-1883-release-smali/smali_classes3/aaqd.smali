.class public final enum Laaqd;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lytu;


# static fields
.field public static final enum a:Laaqd;

.field public static final enum b:Laaqd;

.field public static final enum c:Laaqd;

.field private static final synthetic d:[Laaqd;


# instance fields
.field private final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Laaqd;

    .line 2
    .line 3
    const-string v1, "INPUT_TYPE_UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Laaqd;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Laaqd;->a:Laaqd;

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    new-array v1, v1, [Laaqd;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Laaqd;

    .line 17
    .line 18
    const-string v2, "INPUT_TYPE_KEYBOARD"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3, v3}, Laaqd;-><init>(Ljava/lang/String;II)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Laaqd;->b:Laaqd;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Laaqd;

    .line 29
    .line 30
    const-string v2, "INPUT_TYPE_VOICE"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    invoke-direct {v0, v2, v3, v3}, Laaqd;-><init>(Ljava/lang/String;II)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Laaqd;->c:Laaqd;

    .line 37
    .line 38
    aput-object v0, v1, v3

    .line 39
    .line 40
    sput-object v1, Laaqd;->d:[Laaqd;

    .line 41
    .line 42
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Laaqd;->e:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Laaqd;
    .locals 1

    .line 1
    sget-object v0, Laaqd;->d:[Laaqd;

    .line 2
    .line 3
    invoke-virtual {v0}, [Laaqd;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Laaqd;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Laaqd;->e:I

    .line 2
    .line 3
    return p0
.end method
