.class public final Lshy;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lshy;


# instance fields
.field public b:J

.field public c:J

.field private d:I

.field private e:Laayf;

.field private f:Laayf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lshy;

    .line 2
    .line 3
    invoke-direct {v0}, Lshy;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lshy;->a:Lshy;

    .line 7
    .line 8
    const-class v1, Lshy;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Laayf;->a:Laayf;

    .line 5
    .line 6
    iput-object v0, p0, Lshy;->e:Laayf;

    .line 7
    .line 8
    iput-object v0, p0, Lshy;->f:Laayf;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 7

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    const/4 p0, 0x6

    .line 4
    const/4 p2, 0x5

    .line 5
    const/4 v0, 0x4

    .line 6
    const/4 v1, 0x3

    .line 7
    const/4 v2, 0x2

    .line 8
    if-eq p1, v2, :cond_4

    .line 9
    .line 10
    if-eq p1, v1, :cond_3

    .line 11
    .line 12
    if-eq p1, v0, :cond_2

    .line 13
    .line 14
    if-eq p1, p2, :cond_1

    .line 15
    .line 16
    if-eq p1, p0, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const-class p0, Lshy;

    .line 21
    .line 22
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    goto :goto_0

    .line 27
    :cond_1
    sget-object p0, Lshy;->a:Lshy;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lshy;->a:Lshy;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lshy;

    .line 39
    .line 40
    invoke-direct {p0}, Lshy;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->e:Laazq;

    .line 45
    .line 46
    const/4 v3, 0x0

    .line 47
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v4

    .line 51
    new-instance v5, Lzxb;

    .line 52
    .line 53
    invoke-direct {v5, p1, v4, p1, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    const/4 v6, 0x7

    .line 57
    new-array v6, v6, [Ljava/lang/Object;

    .line 58
    .line 59
    aput-object v5, v6, v0

    .line 60
    .line 61
    new-instance v0, Lzxb;

    .line 62
    .line 63
    invoke-direct {v0, p1, v4, p1, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    const-string p1, "d"

    .line 67
    .line 68
    aput-object p1, v6, v3

    .line 69
    .line 70
    const-string p1, "b"

    .line 71
    .line 72
    const/4 v3, 0x1

    .line 73
    aput-object p1, v6, v3

    .line 74
    .line 75
    const-string p1, "c"

    .line 76
    .line 77
    aput-object p1, v6, v2

    .line 78
    .line 79
    const-string p1, "e"

    .line 80
    .line 81
    aput-object p1, v6, v1

    .line 82
    .line 83
    const-string p1, "f"

    .line 84
    .line 85
    aput-object p1, v6, p2

    .line 86
    .line 87
    aput-object v0, v6, p0

    .line 88
    .line 89
    sget-object p0, Lshy;->a:Lshy;

    .line 90
    .line 91
    new-instance p1, Laays;

    .line 92
    .line 93
    const-string p2, "\u0004\u0004\u0000\u0001\u0001\u0004\u0004\u0002\u0000\u0000\u0001\u1002\u0000\u0002\u1002\u0001\u00032\u00042"

    .line 94
    .line 95
    invoke-direct {p1, p0, p2, v6}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    move-object p0, p1

    .line 99
    :goto_0
    return-object p0
.end method
