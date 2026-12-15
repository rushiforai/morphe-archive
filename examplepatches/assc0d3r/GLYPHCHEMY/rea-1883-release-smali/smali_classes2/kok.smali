.class public final enum Lkok;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Lkok;

.field public static final enum b:Lkok;

.field public static final enum c:Lkok;

.field public static final enum d:Lkok;

.field public static final enum e:Lkok;

.field public static final enum f:Lkok;

.field public static final enum g:Lkok;

.field private static final synthetic i:[Lkok;


# instance fields
.field public final h:Z


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lkok;

    .line 2
    .line 3
    const-string v1, "EMPTY"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lkok;-><init>(Ljava/lang/String;IZ)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lkok;->a:Lkok;

    .line 10
    .line 11
    const/4 v1, 0x7

    .line 12
    new-array v1, v1, [Lkok;

    .line 13
    .line 14
    aput-object v0, v1, v2

    .line 15
    .line 16
    new-instance v0, Lkok;

    .line 17
    .line 18
    const-string v3, "APPEARING"

    .line 19
    .line 20
    const/4 v4, 0x1

    .line 21
    invoke-direct {v0, v3, v4, v4}, Lkok;-><init>(Ljava/lang/String;IZ)V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lkok;->b:Lkok;

    .line 25
    .line 26
    aput-object v0, v1, v4

    .line 27
    .line 28
    new-instance v0, Lkok;

    .line 29
    .line 30
    const-string v3, "THINKING_LOOP"

    .line 31
    .line 32
    const/4 v5, 0x2

    .line 33
    invoke-direct {v0, v3, v5, v4}, Lkok;-><init>(Ljava/lang/String;IZ)V

    .line 34
    .line 35
    .line 36
    sput-object v0, Lkok;->c:Lkok;

    .line 37
    .line 38
    aput-object v0, v1, v5

    .line 39
    .line 40
    new-instance v0, Lkok;

    .line 41
    .line 42
    const-string v3, "ENTERING_LABEL"

    .line 43
    .line 44
    const/4 v5, 0x3

    .line 45
    invoke-direct {v0, v3, v5, v4}, Lkok;-><init>(Ljava/lang/String;IZ)V

    .line 46
    .line 47
    .line 48
    sput-object v0, Lkok;->d:Lkok;

    .line 49
    .line 50
    aput-object v0, v1, v5

    .line 51
    .line 52
    new-instance v0, Lkok;

    .line 53
    .line 54
    const-string v3, "EXITING_LABEL"

    .line 55
    .line 56
    const/4 v5, 0x4

    .line 57
    invoke-direct {v0, v3, v5, v4}, Lkok;-><init>(Ljava/lang/String;IZ)V

    .line 58
    .line 59
    .line 60
    sput-object v0, Lkok;->e:Lkok;

    .line 61
    .line 62
    aput-object v0, v1, v5

    .line 63
    .line 64
    new-instance v0, Lkok;

    .line 65
    .line 66
    const-string v3, "SHOWING_STATIC_DEFAULT_DOTS"

    .line 67
    .line 68
    const/4 v4, 0x5

    .line 69
    invoke-direct {v0, v3, v4, v2}, Lkok;-><init>(Ljava/lang/String;IZ)V

    .line 70
    .line 71
    .line 72
    sput-object v0, Lkok;->f:Lkok;

    .line 73
    .line 74
    aput-object v0, v1, v4

    .line 75
    .line 76
    new-instance v0, Lkok;

    .line 77
    .line 78
    const-string v3, "SHOWING_LABEL"

    .line 79
    .line 80
    const/4 v4, 0x6

    .line 81
    invoke-direct {v0, v3, v4, v2}, Lkok;-><init>(Ljava/lang/String;IZ)V

    .line 82
    .line 83
    .line 84
    sput-object v0, Lkok;->g:Lkok;

    .line 85
    .line 86
    aput-object v0, v1, v4

    .line 87
    .line 88
    sput-object v1, Lkok;->i:[Lkok;

    .line 89
    .line 90
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;IZ)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput-boolean p3, p0, Lkok;->h:Z

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lkok;
    .locals 1

    .line 1
    sget-object v0, Lkok;->i:[Lkok;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lkok;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lkok;

    .line 8
    .line 9
    return-object v0
.end method
