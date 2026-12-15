.class public final Lonq;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lonq;


# instance fields
.field public b:I

.field public c:Ljava/lang/String;

.field public d:Lonr;

.field public e:Laayf;

.field public f:Laaxl;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lonq;

    .line 2
    .line 3
    invoke-direct {v0}, Lonq;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lonq;->a:Lonq;

    .line 7
    .line 8
    const-class v1, Lonq;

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
    iput-object v0, p0, Lonq;->e:Laayf;

    .line 7
    .line 8
    const-string v0, ""

    .line 9
    .line 10
    iput-object v0, p0, Lonq;->c:Ljava/lang/String;

    .line 11
    .line 12
    sget-object v0, Laaxf;->a:Laaxf;

    .line 13
    .line 14
    iput-object v0, p0, Lonq;->f:Laaxl;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 8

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
    const-class p0, Lonq;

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
    sget-object p0, Lonq;->a:Lonq;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lonq;->a:Lonq;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lonq;

    .line 39
    .line 40
    invoke-direct {p0}, Lonq;-><init>()V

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
    sget-object v5, Laazq;->k:Laazq;

    .line 52
    .line 53
    sget-object v6, Lonr;->a:Lonr;

    .line 54
    .line 55
    new-instance v7, Lzxb;

    .line 56
    .line 57
    invoke-direct {v7, p1, v4, v5, v6}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    const/4 p1, 0x7

    .line 61
    new-array p1, p1, [Ljava/lang/Object;

    .line 62
    .line 63
    aput-object v7, p1, v0

    .line 64
    .line 65
    const-string v0, "b"

    .line 66
    .line 67
    aput-object v0, p1, v3

    .line 68
    .line 69
    const-string v0, "c"

    .line 70
    .line 71
    const/4 v3, 0x1

    .line 72
    aput-object v0, p1, v3

    .line 73
    .line 74
    const-string v0, "d"

    .line 75
    .line 76
    aput-object v0, p1, v2

    .line 77
    .line 78
    const-string v0, "e"

    .line 79
    .line 80
    aput-object v0, p1, v1

    .line 81
    .line 82
    const-string v0, "f"

    .line 83
    .line 84
    aput-object v0, p1, p2

    .line 85
    .line 86
    sget-object p2, Lmlj;->r:Laaxj;

    .line 87
    .line 88
    aput-object p2, p1, p0

    .line 89
    .line 90
    sget-object p0, Lonq;->a:Lonq;

    .line 91
    .line 92
    new-instance p2, Laays;

    .line 93
    .line 94
    const-string v0, "\u0004\u0004\u0000\u0001\u0001\u0004\u0004\u0001\u0001\u0000\u0001\u1008\u0000\u0002\u1009\u0001\u00032\u0004\u082c"

    .line 95
    .line 96
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 97
    .line 98
    .line 99
    move-object p0, p2

    .line 100
    :goto_0
    return-object p0
.end method
