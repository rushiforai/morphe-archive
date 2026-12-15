.class public final enum Lbyr;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lbyr;

.field public static final enum b:Lbyr;

.field public static final enum c:Lbyr;

.field public static final enum d:Lbyr;

.field public static final enum e:Lbyr;

.field public static final enum f:Lbyr;

.field public static final enum g:Lbyr;

.field public static final enum h:Lbyr;

.field public static final enum i:Lbyr;

.field private static final synthetic j:[Lbyr;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    new-instance v0, Lbyr;

    .line 2
    .line 3
    const-string v1, "PENALTY_LOG"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lbyr;->a:Lbyr;

    .line 10
    .line 11
    const/16 v1, 0x9

    .line 12
    .line 13
    new-array v1, v1, [Lbyr;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lbyr;

    .line 18
    .line 19
    const-string v2, "PENALTY_DEATH"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lbyr;->b:Lbyr;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lbyr;

    .line 30
    .line 31
    const-string v2, "DETECT_FRAGMENT_REUSE"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lbyr;->c:Lbyr;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lbyr;

    .line 42
    .line 43
    const-string v2, "DETECT_FRAGMENT_TAG_USAGE"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Lbyr;->d:Lbyr;

    .line 50
    .line 51
    aput-object v0, v1, v3

    .line 52
    .line 53
    new-instance v0, Lbyr;

    .line 54
    .line 55
    const-string v2, "DETECT_WRONG_NESTED_HIERARCHY"

    .line 56
    .line 57
    const/4 v3, 0x4

    .line 58
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 59
    .line 60
    .line 61
    sput-object v0, Lbyr;->e:Lbyr;

    .line 62
    .line 63
    aput-object v0, v1, v3

    .line 64
    .line 65
    new-instance v0, Lbyr;

    .line 66
    .line 67
    const-string v2, "DETECT_RETAIN_INSTANCE_USAGE"

    .line 68
    .line 69
    const/4 v3, 0x5

    .line 70
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 71
    .line 72
    .line 73
    sput-object v0, Lbyr;->f:Lbyr;

    .line 74
    .line 75
    aput-object v0, v1, v3

    .line 76
    .line 77
    new-instance v0, Lbyr;

    .line 78
    .line 79
    const-string v2, "DETECT_SET_USER_VISIBLE_HINT"

    .line 80
    .line 81
    const/4 v3, 0x6

    .line 82
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 83
    .line 84
    .line 85
    sput-object v0, Lbyr;->g:Lbyr;

    .line 86
    .line 87
    aput-object v0, v1, v3

    .line 88
    .line 89
    new-instance v0, Lbyr;

    .line 90
    .line 91
    const-string v2, "DETECT_TARGET_FRAGMENT_USAGE"

    .line 92
    .line 93
    const/4 v3, 0x7

    .line 94
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lbyr;->h:Lbyr;

    .line 98
    .line 99
    aput-object v0, v1, v3

    .line 100
    .line 101
    new-instance v0, Lbyr;

    .line 102
    .line 103
    const-string v2, "DETECT_WRONG_FRAGMENT_CONTAINER"

    .line 104
    .line 105
    const/16 v3, 0x8

    .line 106
    .line 107
    invoke-direct {v0, v2, v3}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Lbyr;->i:Lbyr;

    .line 111
    .line 112
    aput-object v0, v1, v3

    .line 113
    .line 114
    sput-object v1, Lbyr;->j:[Lbyr;

    .line 115
    .line 116
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 117
    .line 118
    .line 119
    return-void
.end method

.method public static values()[Lbyr;
    .locals 1

    .line 1
    sget-object v0, Lbyr;->j:[Lbyr;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lbyr;

    .line 8
    .line 9
    return-object v0
.end method
