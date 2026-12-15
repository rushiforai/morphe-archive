.class public final enum Lacqu;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lacqu;

.field public static final enum b:Lacqu;

.field public static final enum c:Lacqu;

.field public static final enum d:Lacqu;

.field private static final synthetic f:[Lacqu;


# instance fields
.field public final e:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lacqu;

    .line 2
    .line 3
    const-string v1, "HTTP_1_0"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "http/1.0"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lacqu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lacqu;->a:Lacqu;

    .line 12
    .line 13
    const/4 v1, 0x4

    .line 14
    new-array v1, v1, [Lacqu;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lacqu;

    .line 19
    .line 20
    const-string v2, "HTTP_1_1"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "http/1.1"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lacqu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lacqu;->b:Lacqu;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lacqu;

    .line 33
    .line 34
    const-string v2, "SPDY_3"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "spdy/3.1"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lacqu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lacqu;->c:Lacqu;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lacqu;

    .line 47
    .line 48
    const-string v2, "HTTP_2"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "h2"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lacqu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lacqu;->d:Lacqu;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    sput-object v1, Lacqu;->f:[Lacqu;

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
    iput-object p3, p0, Lacqu;->e:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lacqu;
    .locals 1

    .line 1
    sget-object v0, Lacqu;->f:[Lacqu;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lacqu;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lacqu;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lacqu;->e:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
