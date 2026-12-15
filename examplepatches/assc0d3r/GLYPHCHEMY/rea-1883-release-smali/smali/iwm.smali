.class public final Liwm;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Liwm;


# instance fields
.field private b:Laayf;

.field private c:Laayf;

.field private d:Laayf;

.field private e:Laayf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Liwm;

    .line 2
    .line 3
    invoke-direct {v0}, Liwm;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Liwm;->a:Liwm;

    .line 7
    .line 8
    const-class v1, Liwm;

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
    iput-object v0, p0, Liwm;->b:Laayf;

    .line 7
    .line 8
    iput-object v0, p0, Liwm;->c:Laayf;

    .line 9
    .line 10
    iput-object v0, p0, Liwm;->d:Laayf;

    .line 11
    .line 12
    iput-object v0, p0, Liwm;->e:Laayf;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 9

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
    const-class p0, Liwm;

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
    sget-object p0, Liwm;->a:Liwm;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Liwm;->a:Liwm;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Liwm;

    .line 39
    .line 40
    invoke-direct {p0}, Liwm;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->i:Laazq;

    .line 45
    .line 46
    sget-object v3, Laazq;->b:Laazq;

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    new-instance v5, Lzxb;

    .line 54
    .line 55
    const-string v6, ""

    .line 56
    .line 57
    invoke-direct {v5, p1, v6, v3, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    const/16 v7, 0x8

    .line 61
    .line 62
    new-array v7, v7, [Ljava/lang/Object;

    .line 63
    .line 64
    const/4 v8, 0x1

    .line 65
    aput-object v5, v7, v8

    .line 66
    .line 67
    new-instance v5, Lzxb;

    .line 68
    .line 69
    invoke-direct {v5, p1, v6, v3, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    aput-object v5, v7, v1

    .line 73
    .line 74
    new-instance v1, Lzxb;

    .line 75
    .line 76
    invoke-direct {v1, p1, v6, v3, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    aput-object v1, v7, p2

    .line 80
    .line 81
    new-instance p2, Lzxb;

    .line 82
    .line 83
    invoke-direct {p2, p1, v6, v3, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    const-string p1, "b"

    .line 87
    .line 88
    const/4 v1, 0x0

    .line 89
    aput-object p1, v7, v1

    .line 90
    .line 91
    const-string p1, "c"

    .line 92
    .line 93
    aput-object p1, v7, v2

    .line 94
    .line 95
    const-string p1, "d"

    .line 96
    .line 97
    aput-object p1, v7, v0

    .line 98
    .line 99
    const-string p1, "e"

    .line 100
    .line 101
    aput-object p1, v7, p0

    .line 102
    .line 103
    const/4 p0, 0x7

    .line 104
    aput-object p2, v7, p0

    .line 105
    .line 106
    sget-object p0, Liwm;->a:Liwm;

    .line 107
    .line 108
    new-instance p1, Laays;

    .line 109
    .line 110
    const-string p2, "\u0004\u0004\u0000\u0000\u0002\u0005\u0004\u0004\u0000\u0000\u00022\u00032\u00042\u00052"

    .line 111
    .line 112
    invoke-direct {p1, p0, p2, v7}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    move-object p0, p1

    .line 116
    :goto_0
    return-object p0
.end method
