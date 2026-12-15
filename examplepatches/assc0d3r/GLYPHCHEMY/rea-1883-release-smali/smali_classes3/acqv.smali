.class public final enum Lacqv;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lacqv;

.field public static final enum b:Lacqv;

.field public static final enum c:Lacqv;

.field public static final enum d:Lacqv;

.field public static final enum e:Lacqv;

.field private static final synthetic g:[Lacqv;


# instance fields
.field final f:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lacqv;

    .line 2
    .line 3
    const-string v1, "TLS_1_3"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "TLSv1.3"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lacqv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lacqv;->a:Lacqv;

    .line 12
    .line 13
    const/4 v1, 0x5

    .line 14
    new-array v1, v1, [Lacqv;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Lacqv;

    .line 19
    .line 20
    const-string v2, "TLS_1_2"

    .line 21
    .line 22
    const/4 v3, 0x1

    .line 23
    const-string v4, "TLSv1.2"

    .line 24
    .line 25
    invoke-direct {v0, v2, v3, v4}, Lacqv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Lacqv;->b:Lacqv;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Lacqv;

    .line 33
    .line 34
    const-string v2, "TLS_1_1"

    .line 35
    .line 36
    const/4 v3, 0x2

    .line 37
    const-string v4, "TLSv1.1"

    .line 38
    .line 39
    invoke-direct {v0, v2, v3, v4}, Lacqv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lacqv;->c:Lacqv;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Lacqv;

    .line 47
    .line 48
    const-string v2, "TLS_1_0"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v4, "TLSv1"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v4}, Lacqv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Lacqv;->d:Lacqv;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Lacqv;

    .line 61
    .line 62
    const-string v2, "SSL_3_0"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v4, "SSLv3"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v4}, Lacqv;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Lacqv;->e:Lacqv;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    sput-object v1, Lacqv;->g:[Lacqv;

    .line 75
    .line 76
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lacqv;->f:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lacqv;
    .locals 1

    .line 1
    sget-object v0, Lacqv;->g:[Lacqv;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lacqv;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lacqv;

    .line 8
    .line 9
    return-object v0
.end method
