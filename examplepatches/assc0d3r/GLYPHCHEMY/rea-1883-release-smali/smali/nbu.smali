.class public final enum Lnbu;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lnbu;

.field public static final enum b:Lnbu;

.field public static final enum c:Lnbu;

.field public static final enum d:Lnbu;

.field public static final enum e:Lnbu;

.field public static final enum f:Lnbu;

.field public static final enum g:Lnbu;

.field public static final enum h:Lnbu;

.field private static final synthetic i:[Lnbu;


# instance fields
.field private final j:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lnbu;

    .line 2
    .line 3
    const-string v1, "GET_ACCOUNTS_FAILED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "GAC.GetAccounts.Failed"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lnbu;->a:Lnbu;

    .line 12
    .line 13
    const/16 v1, 0x8

    .line 14
    .line 15
    new-array v1, v1, [Lnbu;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Lnbu;

    .line 20
    .line 21
    const-string v2, "GET_GOOGLE_ACCOUNTS_FAILED"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "GAC.GetAccounts.Google.Failed"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lnbu;->b:Lnbu;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Lnbu;

    .line 34
    .line 35
    const-string v2, "GET_DASHER_ACCOUNTS_FAILED"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "GAC.GetAccounts.Dasher.Failed"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lnbu;->c:Lnbu;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Lnbu;

    .line 48
    .line 49
    const-string v2, "GET_GRIFFIN_ACCOUNTS_FAILED"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "GAC.GetAccounts.Griffin.Failed"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lnbu;->d:Lnbu;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Lnbu;

    .line 62
    .line 63
    const-string v2, "GET_UNICORN_ACCOUNTS_FAILED"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "GAC.GetAccounts.Unicorn.Failed"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lnbu;->e:Lnbu;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Lnbu;

    .line 76
    .line 77
    const-string v2, "HAS_ADULT_CAPABILITIES_FAILED"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "GAC.HasCapabilities.Failed"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lnbu;->f:Lnbu;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lnbu;

    .line 90
    .line 91
    const-string v2, "HAS_AOC_CAPABILITIES_FAILED"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "GAC.HasCapabilities.Aoc.Failed"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lnbu;->g:Lnbu;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Lnbu;

    .line 104
    .line 105
    const-string v2, "SEND_REQUEST_FAILED"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v4, "GAC.Request.Failed"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v4}, Lnbu;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Lnbu;->h:Lnbu;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    sput-object v1, Lnbu;->i:[Lnbu;

    .line 118
    .line 119
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 120
    .line 121
    .line 122
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lnbu;->j:Ljava/lang/String;

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lnbu;
    .locals 1

    .line 1
    sget-object v0, Lnbu;->i:[Lnbu;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lnbu;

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
    iget-object p0, p0, Lnbu;->j:Ljava/lang/String;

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
