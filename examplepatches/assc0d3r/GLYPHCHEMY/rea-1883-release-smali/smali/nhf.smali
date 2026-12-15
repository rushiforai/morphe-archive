.class public final enum Lnhf;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lnhf;

.field public static final enum b:Lnhf;

.field public static final enum c:Lnhf;

.field public static final enum d:Lnhf;

.field public static final enum e:Lnhf;

.field public static final enum f:Lnhf;

.field public static final enum g:Lnhf;

.field public static final enum h:Lnhf;

.field public static final enum i:Lnhf;

.field public static final enum j:Lnhf;

.field private static final synthetic k:[Lnhf;


# instance fields
.field private final l:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lnhf;

    .line 2
    .line 3
    const-string v1, "BACKUP_EVENT"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lnhf;->a:Lnhf;

    .line 10
    .line 11
    const/16 v1, 0xa

    .line 12
    .line 13
    new-array v1, v1, [Lnhf;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lnhf;

    .line 18
    .line 19
    const-string v2, "BACKUP_RESTORE_ERROR"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lnhf;->b:Lnhf;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lnhf;

    .line 30
    .line 31
    const-string v2, "RESTORE_TIMES"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lnhf;->c:Lnhf;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lnhf;

    .line 42
    .line 43
    const-string v2, "RESTORE_RETRY_POSTPONED_HOURS"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lnhf;->d:Lnhf;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lnhf;

    .line 54
    .line 55
    invoke-direct {v0}, Lnhf;-><init>()V

    .line 56
    .line 57
    .line 58
    sput-object v0, Lnhf;->e:Lnhf;

    .line 59
    .line 60
    const/4 v2, 0x4

    .line 61
    aput-object v0, v1, v2

    .line 62
    .line 63
    new-instance v0, Lnhf;

    .line 64
    .line 65
    const-string v2, "BACKUP_FILES_SIZE"

    .line 66
    .line 67
    const/4 v3, 0x5

    .line 68
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 69
    .line 70
    .line 71
    sput-object v0, Lnhf;->f:Lnhf;

    .line 72
    .line 73
    aput-object v0, v1, v3

    .line 74
    .line 75
    new-instance v0, Lnhf;

    .line 76
    .line 77
    const-string v2, "BACKUP_FILES_COMPRESSION_RATIO_PERCENT"

    .line 78
    .line 79
    const/4 v3, 0x6

    .line 80
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 81
    .line 82
    .line 83
    sput-object v0, Lnhf;->g:Lnhf;

    .line 84
    .line 85
    aput-object v0, v1, v3

    .line 86
    .line 87
    new-instance v0, Lnhf;

    .line 88
    .line 89
    const-string v2, "BACKUP_RESTORE_INTERVAL"

    .line 90
    .line 91
    const/4 v3, 0x7

    .line 92
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 93
    .line 94
    .line 95
    sput-object v0, Lnhf;->h:Lnhf;

    .line 96
    .line 97
    aput-object v0, v1, v3

    .line 98
    .line 99
    new-instance v0, Lnhf;

    .line 100
    .line 101
    const-string v2, "CLIENT_SIDE_ENCRYPTION"

    .line 102
    .line 103
    const/16 v3, 0x8

    .line 104
    .line 105
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 106
    .line 107
    .line 108
    sput-object v0, Lnhf;->i:Lnhf;

    .line 109
    .line 110
    aput-object v0, v1, v3

    .line 111
    .line 112
    new-instance v0, Lnhf;

    .line 113
    .line 114
    const-string v2, "DEVICE_TO_DEVICE_TRANSFER"

    .line 115
    .line 116
    const/16 v3, 0x9

    .line 117
    .line 118
    invoke-direct {v0, v2, v3}, Lnhf;-><init>(Ljava/lang/String;I)V

    .line 119
    .line 120
    .line 121
    sput-object v0, Lnhf;->j:Lnhf;

    .line 122
    .line 123
    aput-object v0, v1, v3

    .line 124
    .line 125
    sput-object v1, Lnhf;->k:[Lnhf;

    .line 126
    .line 127
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    const-string v0, "BACKUP_FILES_READY"

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {p0, v0, v1}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 5
    .line 6
    .line 7
    const-string v0, "BackupAgent.backupFilesReady"

    .line 8
    .line 9
    iput-object v0, p0, Lnhf;->l:Ljava/lang/String;

    .line 10
    .line 11
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 12
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    const-string p1, ""

    iput-object p1, p0, Lnhf;->l:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lnhf;
    .locals 1

    .line 1
    sget-object v0, Lnhf;->k:[Lnhf;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lnhf;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lnhf;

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
    iget-object p0, p0, Lnhf;->l:Ljava/lang/String;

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
