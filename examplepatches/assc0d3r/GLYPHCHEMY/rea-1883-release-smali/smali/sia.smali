.class public final Lsia;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lsia;


# instance fields
.field public b:J

.field public c:J

.field private d:I

.field private e:Laayf;

.field private f:Laayf;

.field private g:Laayf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lsia;

    .line 2
    .line 3
    invoke-direct {v0}, Lsia;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsia;->a:Lsia;

    .line 7
    .line 8
    const-class v1, Lsia;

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
    iput-object v0, p0, Lsia;->e:Laayf;

    .line 7
    .line 8
    iput-object v0, p0, Lsia;->f:Laayf;

    .line 9
    .line 10
    iput-object v0, p0, Lsia;->g:Laayf;

    .line 11
    .line 12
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
    const-class p0, Lsia;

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
    sget-object p0, Lsia;->a:Lsia;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lsia;->a:Lsia;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lsia;

    .line 39
    .line 40
    invoke-direct {p0}, Lsia;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->i:Laazq;

    .line 45
    .line 46
    sget-object v3, Laazq;->e:Laazq;

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    invoke-static {v4}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v5

    .line 53
    new-instance v6, Lzxb;

    .line 54
    .line 55
    const-string v7, ""

    .line 56
    .line 57
    invoke-direct {v6, p1, v7, v3, v5}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    const/16 p1, 0x9

    .line 61
    .line 62
    new-array p1, p1, [Ljava/lang/Object;

    .line 63
    .line 64
    aput-object v6, p1, v1

    .line 65
    .line 66
    new-instance v1, Lzxb;

    .line 67
    .line 68
    invoke-direct {v1, v3, v5, v3, v5}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    aput-object v1, p1, p0

    .line 72
    .line 73
    new-instance p0, Lzxb;

    .line 74
    .line 75
    invoke-direct {p0, v3, v5, v3, v5}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    const-string v1, "d"

    .line 79
    .line 80
    aput-object v1, p1, v4

    .line 81
    .line 82
    const-string v1, "b"

    .line 83
    .line 84
    const/4 v3, 0x1

    .line 85
    aput-object v1, p1, v3

    .line 86
    .line 87
    const-string v1, "e"

    .line 88
    .line 89
    aput-object v1, p1, v2

    .line 90
    .line 91
    const-string v1, "c"

    .line 92
    .line 93
    aput-object v1, p1, v0

    .line 94
    .line 95
    const-string v0, "f"

    .line 96
    .line 97
    aput-object v0, p1, p2

    .line 98
    .line 99
    const-string p2, "g"

    .line 100
    .line 101
    const/4 v0, 0x7

    .line 102
    aput-object p2, p1, v0

    .line 103
    .line 104
    const/16 p2, 0x8

    .line 105
    .line 106
    aput-object p0, p1, p2

    .line 107
    .line 108
    sget-object p0, Lsia;->a:Lsia;

    .line 109
    .line 110
    new-instance p2, Laays;

    .line 111
    .line 112
    const-string v0, "\u0004\u0005\u0000\u0001\u0001\u0005\u0005\u0003\u0000\u0000\u0001\u1002\u0000\u00022\u0003\u1002\u0001\u00042\u00052"

    .line 113
    .line 114
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    move-object p0, p2

    .line 118
    :goto_0
    return-object p0
.end method
