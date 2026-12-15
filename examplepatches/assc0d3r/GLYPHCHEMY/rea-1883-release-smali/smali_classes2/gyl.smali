.class public final enum Lgyl;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Lgym;


# static fields
.field public static final enum a:Lgyl;

.field public static final enum b:Lgyl;

.field public static final enum c:Lgyl;

.field public static final enum d:Lgyl;

.field public static final enum e:Lgyl;

.field public static final enum f:Lgyl;

.field public static final enum g:Lgyl;

.field public static final enum h:Lgyl;

.field private static final synthetic i:[Lgyl;


# instance fields
.field private final j:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lgyl;

    .line 2
    .line 3
    const-string v1, "TASK_FINISHED_SUCCESS"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x1

    .line 7
    invoke-direct {v0, v1, v2, v3}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Lgyl;->a:Lgyl;

    .line 11
    .line 12
    const/16 v1, 0x8

    .line 13
    .line 14
    new-array v4, v1, [Lgyl;

    .line 15
    .line 16
    aput-object v0, v4, v2

    .line 17
    .line 18
    new-instance v0, Lgyl;

    .line 19
    .line 20
    const-string v2, "TASK_FINISHED_FAILURE"

    .line 21
    .line 22
    const/4 v5, 0x2

    .line 23
    invoke-direct {v0, v2, v3, v5}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lgyl;->b:Lgyl;

    .line 27
    .line 28
    aput-object v0, v4, v3

    .line 29
    .line 30
    new-instance v0, Lgyl;

    .line 31
    .line 32
    const-string v2, "TASK_STARTED"

    .line 33
    .line 34
    const/4 v3, 0x3

    .line 35
    invoke-direct {v0, v2, v5, v3}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 36
    .line 37
    .line 38
    sput-object v0, Lgyl;->c:Lgyl;

    .line 39
    .line 40
    aput-object v0, v4, v5

    .line 41
    .line 42
    new-instance v0, Lgyl;

    .line 43
    .line 44
    const-string v2, "TASK_SCHEDULED_FAILURE"

    .line 45
    .line 46
    const/4 v5, 0x4

    .line 47
    invoke-direct {v0, v2, v3, v5}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 48
    .line 49
    .line 50
    sput-object v0, Lgyl;->d:Lgyl;

    .line 51
    .line 52
    aput-object v0, v4, v3

    .line 53
    .line 54
    new-instance v0, Lgyl;

    .line 55
    .line 56
    const-string v2, "TASK_RESCHEDULED_SCREEN_ON"

    .line 57
    .line 58
    const/4 v3, 0x5

    .line 59
    invoke-direct {v0, v2, v5, v3}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 60
    .line 61
    .line 62
    sput-object v0, Lgyl;->e:Lgyl;

    .line 63
    .line 64
    aput-object v0, v4, v5

    .line 65
    .line 66
    new-instance v0, Lgyl;

    .line 67
    .line 68
    const-string v2, "TASK_SKIPPED"

    .line 69
    .line 70
    const/4 v5, 0x6

    .line 71
    invoke-direct {v0, v2, v3, v5}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 72
    .line 73
    .line 74
    sput-object v0, Lgyl;->f:Lgyl;

    .line 75
    .line 76
    aput-object v0, v4, v3

    .line 77
    .line 78
    new-instance v0, Lgyl;

    .line 79
    .line 80
    const-string v2, "TASK_CANCELLED"

    .line 81
    .line 82
    const/4 v3, 0x7

    .line 83
    invoke-direct {v0, v2, v5, v3}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 84
    .line 85
    .line 86
    sput-object v0, Lgyl;->g:Lgyl;

    .line 87
    .line 88
    aput-object v0, v4, v5

    .line 89
    .line 90
    new-instance v0, Lgyl;

    .line 91
    .line 92
    const-string v2, "TASK_CANCEL_FAILURE"

    .line 93
    .line 94
    invoke-direct {v0, v2, v3, v1}, Lgyl;-><init>(Ljava/lang/String;II)V

    .line 95
    .line 96
    .line 97
    sput-object v0, Lgyl;->h:Lgyl;

    .line 98
    .line 99
    aput-object v0, v4, v3

    .line 100
    .line 101
    sput-object v4, Lgyl;->i:[Lgyl;

    .line 102
    .line 103
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lgyl;->j:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lgyl;
    .locals 1

    .line 1
    sget-object v0, Lgyl;->i:[Lgyl;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lgyl;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lgyl;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lgyl;->j:I

    .line 2
    .line 3
    return p0
.end method
