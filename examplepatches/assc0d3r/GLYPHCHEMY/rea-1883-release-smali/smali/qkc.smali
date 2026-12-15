.class public final enum Lqkc;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqif;


# static fields
.field public static final enum a:Lqkc;

.field public static final enum b:Lqkc;

.field public static final enum c:Lqkc;

.field public static final enum d:Lqkc;

.field public static final enum e:Lqkc;

.field public static final enum f:Lqkc;

.field public static final enum g:Lqkc;

.field public static final enum h:Lqkc;

.field public static final enum i:Lqkc;

.field public static final enum j:Lqkc;

.field private static final synthetic k:[Lqkc;


# instance fields
.field private final l:Ljava/lang/String;

.field private final m:I


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lqkc;

    .line 2
    .line 3
    const-string v1, "FIRST_INSTALL_STARTUP_BEFORE_USER_UNLOCK"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "Startup.FirstInstallBeforeUnlockTime"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Lqkc;->a:Lqkc;

    .line 12
    .line 13
    const/16 v1, 0xa

    .line 14
    .line 15
    new-array v1, v1, [Lqkc;

    .line 16
    .line 17
    aput-object v0, v1, v2

    .line 18
    .line 19
    new-instance v0, Lqkc;

    .line 20
    .line 21
    const-string v2, "FIRST_INSTALL_STARTUP_AFTER_USER_UNLOCK"

    .line 22
    .line 23
    const/4 v3, 0x1

    .line 24
    const-string v4, "Startup.FirstInstallAfterUnlockTime"

    .line 25
    .line 26
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 27
    .line 28
    .line 29
    sput-object v0, Lqkc;->b:Lqkc;

    .line 30
    .line 31
    aput-object v0, v1, v3

    .line 32
    .line 33
    new-instance v0, Lqkc;

    .line 34
    .line 35
    const-string v2, "FIRST_UPGRADE_STARTUP_BEFORE_USER_UNLOCK"

    .line 36
    .line 37
    const/4 v3, 0x2

    .line 38
    const-string v4, "Startup.FirstUpgradeBeforeUnlockTime"

    .line 39
    .line 40
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 41
    .line 42
    .line 43
    sput-object v0, Lqkc;->c:Lqkc;

    .line 44
    .line 45
    aput-object v0, v1, v3

    .line 46
    .line 47
    new-instance v0, Lqkc;

    .line 48
    .line 49
    const-string v2, "FIRST_UPGRADE_STARTUP_AFTER_USER_UNLOCK"

    .line 50
    .line 51
    const/4 v3, 0x3

    .line 52
    const-string v4, "Startup.FirstUpgradeAfterUnlockTime"

    .line 53
    .line 54
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 55
    .line 56
    .line 57
    sput-object v0, Lqkc;->d:Lqkc;

    .line 58
    .line 59
    aput-object v0, v1, v3

    .line 60
    .line 61
    new-instance v0, Lqkc;

    .line 62
    .line 63
    const-string v2, "OS_UPGRADE_STARTUP_BEFORE_USER_UNLOCK"

    .line 64
    .line 65
    const/4 v3, 0x4

    .line 66
    const-string v4, "Startup.OsUpgradeBeforeUnlockTime"

    .line 67
    .line 68
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lqkc;->e:Lqkc;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Lqkc;

    .line 76
    .line 77
    const-string v2, "OS_UPGRADE_STARTUP_AFTER_USER_UNLOCK"

    .line 78
    .line 79
    const/4 v3, 0x5

    .line 80
    const-string v4, "Startup.OsUpgradeAfterUnlockTime"

    .line 81
    .line 82
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lqkc;->f:Lqkc;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lqkc;

    .line 90
    .line 91
    const-string v2, "COLD_STARTUP_BEFORE_USER_UNLOCK"

    .line 92
    .line 93
    const/4 v3, 0x6

    .line 94
    const-string v4, "Startup.ColdBeforeUnlockTime"

    .line 95
    .line 96
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lqkc;->g:Lqkc;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Lqkc;

    .line 104
    .line 105
    const-string v2, "COLD_STARTUP_AFTER_USER_UNLOCK"

    .line 106
    .line 107
    const/4 v3, 0x7

    .line 108
    const-string v4, "Startup.ColdAfterUnlockTime"

    .line 109
    .line 110
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 111
    .line 112
    .line 113
    sput-object v0, Lqkc;->h:Lqkc;

    .line 114
    .line 115
    aput-object v0, v1, v3

    .line 116
    .line 117
    new-instance v0, Lqkc;

    .line 118
    .line 119
    const-string v2, "WARM_STARTUP_BEFORE_USER_UNLOCK"

    .line 120
    .line 121
    const/16 v3, 0x8

    .line 122
    .line 123
    const-string v4, "Startup.WarmBeforeUnlockTime"

    .line 124
    .line 125
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 126
    .line 127
    .line 128
    sput-object v0, Lqkc;->i:Lqkc;

    .line 129
    .line 130
    aput-object v0, v1, v3

    .line 131
    .line 132
    new-instance v0, Lqkc;

    .line 133
    .line 134
    const-string v2, "WARM_STARTUP_AFTER_USER_UNLOCK"

    .line 135
    .line 136
    const/16 v3, 0x9

    .line 137
    .line 138
    const-string v4, "Startup.WarmAfterUnlockTime"

    .line 139
    .line 140
    invoke-direct {v0, v2, v3, v4}, Lqkc;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 141
    .line 142
    .line 143
    sput-object v0, Lqkc;->j:Lqkc;

    .line 144
    .line 145
    aput-object v0, v1, v3

    .line 146
    .line 147
    sput-object v1, Lqkc;->k:[Lqkc;

    .line 148
    .line 149
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lqkc;->l:Ljava/lang/String;

    .line 5
    .line 6
    const/16 p1, 0x3e8

    .line 7
    .line 8
    iput p1, p0, Lqkc;->m:I

    .line 9
    .line 10
    return-void
.end method

.method public static values()[Lqkc;
    .locals 1

    .line 1
    sget-object v0, Lqkc;->k:[Lqkc;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lqkc;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lqkc;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lqkc;->m:I

    .line 2
    .line 3
    return p0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lqkc;->l:Ljava/lang/String;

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
