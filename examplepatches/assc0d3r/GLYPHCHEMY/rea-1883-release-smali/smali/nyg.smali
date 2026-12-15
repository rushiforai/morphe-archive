.class public final enum Lnyg;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lnyg;

.field public static final enum b:Lnyg;

.field public static final enum c:Lnyg;

.field public static final enum d:Lnyg;

.field public static final enum e:Lnyg;

.field public static final enum f:Lnyg;

.field public static final enum g:Lnyg;

.field public static final enum h:Lnyg;

.field public static final enum i:Lnyg;

.field private static final synthetic j:[Lnyg;


# instance fields
.field private final k:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lnyg;

    .line 2
    .line 3
    const-string v1, "RECEIVED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "ConvId.Received"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lnyg;->a:Lnyg;

    .line 12
    .line 13
    const/16 v1, 0x9

    .line 14
    .line 15
    new-array v1, v1, [Lnyg;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Lnyg;

    .line 20
    .line 21
    const-string v2, "EXIT_CONVERSATION"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "ConvId.ExitConv"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lnyg;->b:Lnyg;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Lnyg;

    .line 34
    .line 35
    const-string v2, "LANGUAGE_AUTO_SWITCH"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "ConvId.AutoSwitch"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lnyg;->c:Lnyg;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Lnyg;

    .line 48
    .line 49
    const-string v2, "BIND_SUCCESS"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "ConvId.BindSuccess"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lnyg;->d:Lnyg;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Lnyg;

    .line 62
    .line 63
    const-string v2, "BIND_FAILURE"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "ConvId.BindFailure"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lnyg;->e:Lnyg;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Lnyg;

    .line 76
    .line 77
    const-string v2, "BIND_RETRIED"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "ConvId.BindRetried"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lnyg;->f:Lnyg;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lnyg;

    .line 90
    .line 91
    const-string v2, "LISTENER_REGISTER_FAILURE"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "ConvId.RegFail"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lnyg;->g:Lnyg;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Lnyg;

    .line 104
    .line 105
    const-string v2, "UNAVAILABLE_SERVICE"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v4, "ConvId.Unavail"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v4}, Lnyg;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Lnyg;->h:Lnyg;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    new-instance v0, Lnyg;

    .line 118
    .line 119
    invoke-direct {v0}, Lnyg;-><init>()V

    .line 120
    .line 121
    .line 122
    sput-object v0, Lnyg;->i:Lnyg;

    .line 123
    .line 124
    const/16 v2, 0x8

    .line 125
    .line 126
    aput-object v0, v1, v2

    .line 127
    .line 128
    sput-object v1, Lnyg;->j:[Lnyg;

    .line 129
    .line 130
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    const-string v0, "ENTERED_CONVERSATION"

    .line 2
    .line 3
    const/16 v1, 0x8

    .line 4
    .line 5
    invoke-direct {p0, v0, v1}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 6
    .line 7
    .line 8
    const-string v0, ""

    .line 9
    .line 10
    iput-object v0, p0, Lnyg;->k:Ljava/lang/String;

    .line 11
    .line 12
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 13
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    iput-object p3, p0, Lnyg;->k:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lnyg;
    .locals 1

    .line 1
    sget-object v0, Lnyg;->j:[Lnyg;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lnyg;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lnyg;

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
    iget-object p0, p0, Lnyg;->k:Ljava/lang/String;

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
