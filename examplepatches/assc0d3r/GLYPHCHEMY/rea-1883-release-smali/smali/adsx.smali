.class public final enum Ladsx;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ladsx;

.field public static final enum b:Ladsx;

.field public static final enum c:Ladsx;

.field public static final enum d:Ladsx;

.field public static final enum e:Ladsx;

.field public static final enum f:Ladsx;

.field public static final enum g:Ladsx;

.field private static final synthetic i:[Ladsx;


# instance fields
.field public final h:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Ladsx;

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
    invoke-direct {v0, v1, v2, v3}, Ladsx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Ladsx;->a:Ladsx;

    .line 12
    .line 13
    const/4 v1, 0x7

    .line 14
    new-array v1, v1, [Ladsx;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Ladsx;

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
    invoke-direct {v0, v2, v3, v4}, Ladsx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Ladsx;->b:Ladsx;

    .line 29
    .line 30
    aput-object v0, v1, v3

    .line 31
    .line 32
    new-instance v0, Ladsx;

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
    invoke-direct {v0, v2, v3, v4}, Ladsx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Ladsx;->c:Ladsx;

    .line 43
    .line 44
    aput-object v0, v1, v3

    .line 45
    .line 46
    new-instance v0, Ladsx;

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
    invoke-direct {v0, v2, v3, v4}, Ladsx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Ladsx;->d:Ladsx;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Ladsx;

    .line 61
    .line 62
    const-string v2, "H2_PRIOR_KNOWLEDGE"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v4, "h2_prior_knowledge"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v4}, Ladsx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Ladsx;->e:Ladsx;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    new-instance v0, Ladsx;

    .line 75
    .line 76
    const-string v2, "QUIC"

    .line 77
    .line 78
    const/4 v3, 0x5

    .line 79
    const-string v4, "quic"

    .line 80
    .line 81
    invoke-direct {v0, v2, v3, v4}, Ladsx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Ladsx;->f:Ladsx;

    .line 85
    .line 86
    aput-object v0, v1, v3

    .line 87
    .line 88
    new-instance v0, Ladsx;

    .line 89
    .line 90
    const-string v2, "HTTP_3"

    .line 91
    .line 92
    const/4 v3, 0x6

    .line 93
    const-string v4, "h3"

    .line 94
    .line 95
    invoke-direct {v0, v2, v3, v4}, Ladsx;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 96
    .line 97
    .line 98
    sput-object v0, Ladsx;->g:Ladsx;

    .line 99
    .line 100
    aput-object v0, v1, v3

    .line 101
    .line 102
    sput-object v1, Ladsx;->i:[Ladsx;

    .line 103
    .line 104
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 105
    .line 106
    .line 107
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Ladsx;->h:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ladsx;
    .locals 1

    .line 1
    sget-object v0, Ladsx;->i:[Ladsx;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ladsx;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Ladsx;->h:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method
