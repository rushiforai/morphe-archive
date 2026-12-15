.class public final enum Ltln;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ltln;

.field public static final enum b:Ltln;

.field public static final enum c:Ltln;

.field public static final enum d:Ltln;

.field public static final enum e:Ltln;

.field public static final enum f:Ltln;

.field private static final synthetic i:[Ltln;


# instance fields
.field public final g:Ljava/lang/String;

.field public final h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 7

    .line 1
    new-instance v0, Ltln;

    .line 2
    .line 3
    const-string v1, "SMART_DICTATION"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const-string v3, "SD"

    .line 7
    .line 8
    invoke-direct {v0, v1, v2, v3, v2}, Ltln;-><init>(Ljava/lang/String;ILjava/lang/String;Z)V

    .line 9
    .line 10
    .line 11
    sput-object v0, Ltln;->a:Ltln;

    .line 12
    .line 13
    const/4 v1, 0x6

    .line 14
    new-array v1, v1, [Ltln;

    .line 15
    .line 16
    aput-object v0, v1, v2

    .line 17
    .line 18
    new-instance v0, Ltln;

    .line 19
    .line 20
    const-string v3, "REGULAR_DICTATION"

    .line 21
    .line 22
    const/4 v4, 0x1

    .line 23
    const-string v5, "RD"

    .line 24
    .line 25
    invoke-direct {v0, v3, v4, v5, v2}, Ltln;-><init>(Ljava/lang/String;ILjava/lang/String;Z)V

    .line 26
    .line 27
    .line 28
    sput-object v0, Ltln;->b:Ltln;

    .line 29
    .line 30
    aput-object v0, v1, v4

    .line 31
    .line 32
    new-instance v0, Ltln;

    .line 33
    .line 34
    const-string v3, "AG_STACK"

    .line 35
    .line 36
    const/4 v5, 0x2

    .line 37
    const-string v6, "AG"

    .line 38
    .line 39
    invoke-direct {v0, v3, v5, v6, v2}, Ltln;-><init>(Ljava/lang/String;ILjava/lang/String;Z)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Ltln;->c:Ltln;

    .line 43
    .line 44
    aput-object v0, v1, v5

    .line 45
    .line 46
    new-instance v0, Ltln;

    .line 47
    .line 48
    const-string v2, "RAMBLER_BASE"

    .line 49
    .line 50
    const/4 v3, 0x3

    .line 51
    const-string v5, "Rambler Base"

    .line 52
    .line 53
    invoke-direct {v0, v2, v3, v5, v4}, Ltln;-><init>(Ljava/lang/String;ILjava/lang/String;Z)V

    .line 54
    .line 55
    .line 56
    sput-object v0, Ltln;->d:Ltln;

    .line 57
    .line 58
    aput-object v0, v1, v3

    .line 59
    .line 60
    new-instance v0, Ltln;

    .line 61
    .line 62
    const-string v2, "RAMBLER_S"

    .line 63
    .line 64
    const/4 v3, 0x4

    .line 65
    const-string v5, "Rambler S"

    .line 66
    .line 67
    invoke-direct {v0, v2, v3, v5, v4}, Ltln;-><init>(Ljava/lang/String;ILjava/lang/String;Z)V

    .line 68
    .line 69
    .line 70
    sput-object v0, Ltln;->e:Ltln;

    .line 71
    .line 72
    aput-object v0, v1, v3

    .line 73
    .line 74
    new-instance v0, Ltln;

    .line 75
    .line 76
    const-string v2, "RAMBLER_LITE"

    .line 77
    .line 78
    const/4 v3, 0x5

    .line 79
    const-string v5, "Rambler Lite"

    .line 80
    .line 81
    invoke-direct {v0, v2, v3, v5, v4}, Ltln;-><init>(Ljava/lang/String;ILjava/lang/String;Z)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Ltln;->f:Ltln;

    .line 85
    .line 86
    aput-object v0, v1, v3

    .line 87
    .line 88
    sput-object v1, Ltln;->i:[Ltln;

    .line 89
    .line 90
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 91
    .line 92
    .line 93
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;ILjava/lang/String;Z)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Ltln;->g:Ljava/lang/String;

    .line 5
    .line 6
    iput-boolean p4, p0, Ltln;->h:Z

    .line 7
    .line 8
    return-void
.end method

.method public static values()[Ltln;
    .locals 1

    .line 1
    sget-object v0, Ltln;->i:[Ltln;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ltln;

    .line 8
    .line 9
    return-object v0
.end method
