.class public final enum Lpir;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lqic;


# static fields
.field public static final enum a:Lpir;

.field public static final enum b:Lpir;

.field public static final enum c:Lpir;

.field public static final enum d:Lpir;

.field public static final enum e:Lpir;

.field public static final enum f:Lpir;

.field public static final enum g:Lpir;

.field private static final synthetic h:[Lpir;


# instance fields
.field private final i:Ljava/lang/String;


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lpir;

    .line 2
    .line 3
    const-string v1, "INPUT_METHOD_ENTRY_CHANGED"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2}, Lpir;-><init>(Ljava/lang/String;I)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lpir;->a:Lpir;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    new-array v1, v1, [Lpir;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lpir;

    .line 17
    .line 18
    const-string v2, "INPUT_METHOD_ENTRY_CHANGED_FOR_CONDITION"

    .line 19
    .line 20
    const/4 v3, 0x1

    .line 21
    invoke-direct {v0, v2, v3}, Lpir;-><init>(Ljava/lang/String;I)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lpir;->b:Lpir;

    .line 25
    .line 26
    aput-object v0, v1, v3

    .line 27
    .line 28
    new-instance v0, Lpir;

    .line 29
    .line 30
    const-string v2, "LOAD_INPUT_METHOD_ENTRY_ERROR"

    .line 31
    .line 32
    const/4 v3, 0x2

    .line 33
    const-string v4, "LoadInputMethodEntry.errors"

    .line 34
    .line 35
    invoke-direct {v0, v2, v3, v4}, Lpir;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lpir;->c:Lpir;

    .line 39
    .line 40
    aput-object v0, v1, v3

    .line 41
    .line 42
    new-instance v0, Lpir;

    .line 43
    .line 44
    const-string v2, "SWITCH_TO_OTHER_IMES_BY_GLOBE_KEY"

    .line 45
    .line 46
    const/4 v3, 0x3

    .line 47
    const-string v4, "Input.Globe.SwitchToOtherImes"

    .line 48
    .line 49
    invoke-direct {v0, v2, v3, v4}, Lpir;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 50
    .line 51
    .line 52
    sput-object v0, Lpir;->d:Lpir;

    .line 53
    .line 54
    aput-object v0, v1, v3

    .line 55
    .line 56
    new-instance v0, Lpir;

    .line 57
    .line 58
    const-string v2, "UPDATE_MULTILINGUAL_SETTING"

    .line 59
    .line 60
    const/4 v3, 0x4

    .line 61
    invoke-direct {v0, v2, v3}, Lpir;-><init>(Ljava/lang/String;I)V

    .line 62
    .line 63
    .line 64
    sput-object v0, Lpir;->e:Lpir;

    .line 65
    .line 66
    aput-object v0, v1, v3

    .line 67
    .line 68
    new-instance v0, Lpir;

    .line 69
    .line 70
    const-string v2, "INPUT_METHOD_ENTRY_CHANGED_FOR_DEBUG"

    .line 71
    .line 72
    const/4 v3, 0x5

    .line 73
    invoke-direct {v0, v2, v3}, Lpir;-><init>(Ljava/lang/String;I)V

    .line 74
    .line 75
    .line 76
    sput-object v0, Lpir;->f:Lpir;

    .line 77
    .line 78
    aput-object v0, v1, v3

    .line 79
    .line 80
    new-instance v0, Lpir;

    .line 81
    .line 82
    const-string v2, "FAILED_TO_GET_ADDITIONAL_IME_DEFS"

    .line 83
    .line 84
    const/4 v3, 0x6

    .line 85
    const-string v4, "AdditionalImeDefCache.UnexpectedFailure"

    .line 86
    .line 87
    invoke-direct {v0, v2, v3, v4}, Lpir;-><init>(Ljava/lang/String;ILjava/lang/String;)V

    .line 88
    .line 89
    .line 90
    sput-object v0, Lpir;->g:Lpir;

    .line 91
    .line 92
    aput-object v0, v1, v3

    .line 93
    .line 94
    sput-object v1, Lpir;->h:[Lpir;

    .line 95
    .line 96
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
    iput-object p1, p0, Lpir;->i:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;)V
    .locals 0

    .line 9
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    iput-object p3, p0, Lpir;->i:Ljava/lang/String;

    return-void
.end method

.method public static values()[Lpir;
    .locals 1

    .line 1
    sget-object v0, Lpir;->h:[Lpir;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lpir;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lpir;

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
    iget-object p0, p0, Lpir;->i:Ljava/lang/String;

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
