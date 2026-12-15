.class public final enum Lqir;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lqir;

.field public static final enum b:Lqir;

.field public static final enum c:Lqir;

.field public static final enum d:Lqir;

.field public static final enum e:Lqir;

.field public static final enum f:Lqir;

.field public static final enum g:Lqir;

.field public static final enum h:Lqir;

.field public static final enum i:Lqir;

.field private static final synthetic j:[Lqir;


# instance fields
.field private final k:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lqir;

    .line 2
    .line 3
    const-string v1, "UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Lqir;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lqir;->a:Lqir;

    .line 10
    .line 11
    const/16 v1, 0x9

    .line 12
    .line 13
    new-array v1, v1, [Lqir;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lqir;

    .line 18
    .line 19
    const-string v2, "NATIVE_LIB_LOAD_FAILED"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3}, Lqir;-><init>(Ljava/lang/String;I)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lqir;->b:Lqir;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lqir;

    .line 30
    .line 31
    const-string v2, "NATIVE_LIB_UNZIP_LOAD"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    const-string v4, "NativeLib.UnzipLoad"

    .line 35
    .line 36
    invoke-direct {v0, v2, v3, v4}, Lqir;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 37
    .line 38
    .line 39
    sput-object v0, Lqir;->c:Lqir;

    .line 40
    .line 41
    aput-object v0, v1, v3

    .line 42
    .line 43
    new-instance v0, Lqir;

    .line 44
    .line 45
    const-string v2, "NATIVE_LIB_RELINKER"

    .line 46
    .line 47
    const/4 v3, 0x3

    .line 48
    const-string v4, "NativeLib.Relinker"

    .line 49
    .line 50
    invoke-direct {v0, v2, v3, v4}, Lqir;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 51
    .line 52
    .line 53
    sput-object v0, Lqir;->d:Lqir;

    .line 54
    .line 55
    aput-object v0, v1, v3

    .line 56
    .line 57
    new-instance v0, Lqir;

    .line 58
    .line 59
    const-string v2, "BACKGROUND_CRASH"

    .line 60
    .line 61
    const/4 v3, 0x4

    .line 62
    invoke-direct {v0, v2, v3}, Lqir;-><init>(Ljava/lang/String;I)V

    .line 63
    .line 64
    .line 65
    sput-object v0, Lqir;->e:Lqir;

    .line 66
    .line 67
    aput-object v0, v1, v3

    .line 68
    .line 69
    new-instance v0, Lqir;

    .line 70
    .line 71
    const-string v2, "INPUT_METHOD_PICKER_SHOWN"

    .line 72
    .line 73
    const/4 v3, 0x5

    .line 74
    invoke-direct {v0, v2, v3}, Lqir;-><init>(Ljava/lang/String;I)V

    .line 75
    .line 76
    .line 77
    sput-object v0, Lqir;->f:Lqir;

    .line 78
    .line 79
    aput-object v0, v1, v3

    .line 80
    .line 81
    new-instance v0, Lqir;

    .line 82
    .line 83
    const-string v2, "SWITCH_TO_NEXT_LANGUAGE"

    .line 84
    .line 85
    const/4 v3, 0x6

    .line 86
    invoke-direct {v0, v2, v3}, Lqir;-><init>(Ljava/lang/String;I)V

    .line 87
    .line 88
    .line 89
    sput-object v0, Lqir;->g:Lqir;

    .line 90
    .line 91
    aput-object v0, v1, v3

    .line 92
    .line 93
    new-instance v0, Lqir;

    .line 94
    .line 95
    const-string v2, "PERIODIC_TASK_SERVICE_RUN"

    .line 96
    .line 97
    const/4 v3, 0x7

    .line 98
    invoke-direct {v0, v2, v3}, Lqir;-><init>(Ljava/lang/String;I)V

    .line 99
    .line 100
    .line 101
    sput-object v0, Lqir;->h:Lqir;

    .line 102
    .line 103
    aput-object v0, v1, v3

    .line 104
    .line 105
    new-instance v0, Lqir;

    .line 106
    .line 107
    const-string v2, "CONFIGURATION_CHANGE"

    .line 108
    .line 109
    const/16 v3, 0x8

    .line 110
    .line 111
    invoke-direct {v0, v2, v3}, Lqir;-><init>(Ljava/lang/String;I)V

    .line 112
    .line 113
    .line 114
    sput-object v0, Lqir;->i:Lqir;

    .line 115
    .line 116
    aput-object v0, v1, v3

    .line 117
    .line 118
    sput-object v1, Lqir;->j:[Lqir;

    .line 119
    .line 120
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;I)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    const-string p1, ""

    .line 5
    .line 6
    iput-object p1, p0, Lqir;->k:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 9
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    iput-object p3, p0, Lqir;->k:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lqir;
    .locals 1

    .line 1
    sget-object v0, Lqir;->j:[Lqir;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lqir;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lqir;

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
    iget-object p0, p0, Lqir;->k:Ljava/lang/String;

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
