.class public final enum Ladaz;
.super Ljava/lang/Enum;
.source "PG"


# static fields
.field public static final enum a:Ladaz;

.field public static final enum b:Ladaz;

.field public static final enum c:Ladaz;

.field public static final enum d:Ladaz;

.field public static final enum e:Ladaz;

.field public static final enum f:Ladaz;

.field public static final enum g:Ladaz;

.field private static final synthetic i:[Ladaz;


# instance fields
.field public final h:I


# direct methods
.method static constructor <clinit>()V
    .locals 6

    .line 1
    new-instance v0, Ladaz;

    .line 2
    .line 3
    const-string v1, "IGNORE_CASE"

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x2

    .line 7
    invoke-direct {v0, v1, v2, v3}, Ladaz;-><init>(Ljava/lang/String;II)V

    .line 8
    .line 9
    .line 10
    sput-object v0, Ladaz;->a:Ladaz;

    .line 11
    .line 12
    const/4 v1, 0x7

    .line 13
    new-array v1, v1, [Ladaz;

    .line 14
    .line 15
    aput-object v0, v1, v2

    .line 16
    .line 17
    new-instance v0, Ladaz;

    .line 18
    .line 19
    const/16 v2, 0x8

    .line 20
    .line 21
    const-string v4, "MULTILINE"

    .line 22
    .line 23
    const/4 v5, 0x1

    .line 24
    invoke-direct {v0, v4, v5, v2}, Ladaz;-><init>(Ljava/lang/String;II)V

    .line 25
    .line 26
    .line 27
    sput-object v0, Ladaz;->b:Ladaz;

    .line 28
    .line 29
    aput-object v0, v1, v5

    .line 30
    .line 31
    new-instance v0, Ladaz;

    .line 32
    .line 33
    const-string v2, "LITERAL"

    .line 34
    .line 35
    const/16 v4, 0x10

    .line 36
    .line 37
    invoke-direct {v0, v2, v3, v4}, Ladaz;-><init>(Ljava/lang/String;II)V

    .line 38
    .line 39
    .line 40
    sput-object v0, Ladaz;->c:Ladaz;

    .line 41
    .line 42
    aput-object v0, v1, v3

    .line 43
    .line 44
    new-instance v0, Ladaz;

    .line 45
    .line 46
    const-string v2, "UNIX_LINES"

    .line 47
    .line 48
    const/4 v3, 0x3

    .line 49
    invoke-direct {v0, v2, v3, v5}, Ladaz;-><init>(Ljava/lang/String;II)V

    .line 50
    .line 51
    .line 52
    sput-object v0, Ladaz;->d:Ladaz;

    .line 53
    .line 54
    aput-object v0, v1, v3

    .line 55
    .line 56
    new-instance v0, Ladaz;

    .line 57
    .line 58
    const-string v2, "COMMENTS"

    .line 59
    .line 60
    const/4 v3, 0x4

    .line 61
    invoke-direct {v0, v2, v3, v3}, Ladaz;-><init>(Ljava/lang/String;II)V

    .line 62
    .line 63
    .line 64
    sput-object v0, Ladaz;->e:Ladaz;

    .line 65
    .line 66
    aput-object v0, v1, v3

    .line 67
    .line 68
    new-instance v0, Ladaz;

    .line 69
    .line 70
    const/16 v2, 0x20

    .line 71
    .line 72
    const-string v3, "DOT_MATCHES_ALL"

    .line 73
    .line 74
    const/4 v4, 0x5

    .line 75
    invoke-direct {v0, v3, v4, v2}, Ladaz;-><init>(Ljava/lang/String;II)V

    .line 76
    .line 77
    .line 78
    sput-object v0, Ladaz;->f:Ladaz;

    .line 79
    .line 80
    aput-object v0, v1, v4

    .line 81
    .line 82
    new-instance v0, Ladaz;

    .line 83
    .line 84
    const/16 v2, 0x80

    .line 85
    .line 86
    const-string v3, "CANON_EQ"

    .line 87
    .line 88
    const/4 v4, 0x6

    .line 89
    invoke-direct {v0, v3, v4, v2}, Ladaz;-><init>(Ljava/lang/String;II)V

    .line 90
    .line 91
    .line 92
    sput-object v0, Ladaz;->g:Ladaz;

    .line 93
    .line 94
    aput-object v0, v1, v4

    .line 95
    .line 96
    sput-object v1, Ladaz;->i:[Ladaz;

    .line 97
    .line 98
    invoke-static {v1}, Lzws;->z([Ljava/lang/Enum;)Lacwt;

    .line 99
    .line 100
    .line 101
    return-void
.end method

.method private constructor <init>(Ljava/lang/String;II)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2}, Ljava/lang/Enum;-><init>(Ljava/lang/String;I)V

    .line 2
    .line 3
    .line 4
    iput p3, p0, Ladaz;->h:I

    .line 5
    .line 6
    return-void
.end method

.method public static values()[Ladaz;
    .locals 1

    .line 1
    sget-object v0, Ladaz;->i:[Ladaz;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/lang/Object;->clone()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, [Ladaz;

    .line 8
    .line 9
    return-object v0
.end method
