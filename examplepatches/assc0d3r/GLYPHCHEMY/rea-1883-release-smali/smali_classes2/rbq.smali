.class public final enum Lrbq;
.super Ljava/lang/Enum;
.source "PG"

# interfaces
.implements Laaxi;


# static fields
.field public static final enum a:Lrbq;

.field public static final enum b:Lrbq;

.field public static final enum c:Lrbq;

.field public static final enum d:Lrbq;

.field public static final enum e:Lrbq;

.field public static final enum f:Lrbq;

.field public static final enum g:Lrbq;

.field public static final enum h:Lrbq;

.field public static final enum i:Lrbq;

.field private static final synthetic k:[Lrbq;


# instance fields
.field public final j:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Lrbq;

    .line 2
    .line 3
    const-string v1, "END_OF_UNKNOWN"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, v2, v2}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 7
    .line 8
    .line 9
    sput-object v0, Lrbq;->a:Lrbq;

    .line 10
    .line 11
    const/16 v1, 0x9

    .line 12
    .line 13
    new-array v1, v1, [Lrbq;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Lrbq;

    .line 18
    .line 19
    const-string v2, "END_OF_SENTENCE_TERMINATOR"

    .line 20
    .line 21
    const/4 v3, 0x1

    .line 22
    invoke-direct {v0, v2, v3, v3}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 23
    .line 24
    .line 25
    sput-object v0, Lrbq;->b:Lrbq;

    .line 26
    .line 27
    aput-object v0, v1, v3

    .line 28
    .line 29
    new-instance v0, Lrbq;

    .line 30
    .line 31
    const-string v2, "END_OF_NEXT_WORD_PREDICTION"

    .line 32
    .line 33
    const/4 v3, 0x2

    .line 34
    invoke-direct {v0, v2, v3, v3}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 35
    .line 36
    .line 37
    sput-object v0, Lrbq;->c:Lrbq;

    .line 38
    .line 39
    aput-object v0, v1, v3

    .line 40
    .line 41
    new-instance v0, Lrbq;

    .line 42
    .line 43
    const-string v2, "DELAYED_END_OF_NEXT_WORD_PREDICTION"

    .line 44
    .line 45
    const/4 v3, 0x3

    .line 46
    const/16 v4, 0x8

    .line 47
    .line 48
    invoke-direct {v0, v2, v3, v4}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 49
    .line 50
    .line 51
    sput-object v0, Lrbq;->d:Lrbq;

    .line 52
    .line 53
    aput-object v0, v1, v3

    .line 54
    .line 55
    new-instance v0, Lrbq;

    .line 56
    .line 57
    const-string v2, "END_OF_GESTURE"

    .line 58
    .line 59
    const/4 v5, 0x4

    .line 60
    invoke-direct {v0, v2, v5, v3}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 61
    .line 62
    .line 63
    sput-object v0, Lrbq;->e:Lrbq;

    .line 64
    .line 65
    aput-object v0, v1, v5

    .line 66
    .line 67
    new-instance v0, Lrbq;

    .line 68
    .line 69
    const-string v2, "END_OF_TAP"

    .line 70
    .line 71
    const/4 v3, 0x5

    .line 72
    invoke-direct {v0, v2, v3, v5}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 73
    .line 74
    .line 75
    sput-object v0, Lrbq;->f:Lrbq;

    .line 76
    .line 77
    aput-object v0, v1, v3

    .line 78
    .line 79
    new-instance v0, Lrbq;

    .line 80
    .line 81
    const-string v2, "TEXT_SELECTION"

    .line 82
    .line 83
    const/4 v5, 0x6

    .line 84
    invoke-direct {v0, v2, v5, v3}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 85
    .line 86
    .line 87
    sput-object v0, Lrbq;->g:Lrbq;

    .line 88
    .line 89
    aput-object v0, v1, v5

    .line 90
    .line 91
    new-instance v0, Lrbq;

    .line 92
    .line 93
    const-string v2, "ZERO_STATE"

    .line 94
    .line 95
    const/4 v3, 0x7

    .line 96
    invoke-direct {v0, v2, v3, v5}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 97
    .line 98
    .line 99
    sput-object v0, Lrbq;->h:Lrbq;

    .line 100
    .line 101
    aput-object v0, v1, v3

    .line 102
    .line 103
    new-instance v0, Lrbq;

    .line 104
    .line 105
    const-string v2, "NGA_TEXT_CHANGE"

    .line 106
    .line 107
    invoke-direct {v0, v2, v4, v3}, Lrbq;-><init>(Ljava/lang/String;II)V

    .line 108
    .line 109
    .line 110
    sput-object v0, Lrbq;->i:Lrbq;

    .line 111
    .line 112
    aput-object v0, v1, v4

    .line 113
    .line 114
    sput-object v1, Lrbq;->k:[Lrbq;

    .line 115
    .line 116
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Lrbq;->j:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Lrbq;
    .locals 1

    .line 1
    sget-object v0, Lrbq;->k:[Lrbq;

    .line 2
    .line 3
    invoke-virtual {v0}, [Lrbq;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Lrbq;

    .line 8
    .line 9
    return-object v0
.end method


# virtual methods
.method public final a()I
    .locals 0

    .line 1
    iget p0, p0, Lrbq;->j:I

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    iget p0, p0, Lrbq;->j:I

    .line 2
    .line 3
    invoke-static {p0}, Ljava/lang/Integer;->toString(I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method
