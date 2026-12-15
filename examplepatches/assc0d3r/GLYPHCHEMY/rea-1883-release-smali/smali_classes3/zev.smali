.class public final Lzev;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lzev;


# instance fields
.field public b:I

.field public c:I

.field public d:Z

.field public e:Laayf;

.field public f:Laaxu;

.field private g:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lzev;

    .line 2
    .line 3
    invoke-direct {v0}, Lzev;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lzev;->a:Lzev;

    .line 7
    .line 8
    const-class v1, Lzev;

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
    iput-object v0, p0, Lzev;->e:Laayf;

    .line 7
    .line 8
    sget-object v0, Laayr;->a:Laayr;

    .line 9
    .line 10
    iput-object v0, p0, Lzev;->f:Laaxu;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 6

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
    const-class p0, Lzev;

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
    sget-object p0, Lzev;->a:Lzev;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lzev;->a:Lzev;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lzev;

    .line 39
    .line 40
    invoke-direct {p0}, Lzev;-><init>()V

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
    const/16 p1, 0x8

    .line 57
    .line 58
    new-array p1, p1, [Ljava/lang/Object;

    .line 59
    .line 60
    aput-object v5, p1, p2

    .line 61
    .line 62
    const-string p2, "g"

    .line 63
    .line 64
    aput-object p2, p1, v3

    .line 65
    .line 66
    const-string p2, "b"

    .line 67
    .line 68
    const/4 v3, 0x1

    .line 69
    aput-object p2, p1, v3

    .line 70
    .line 71
    const-string p2, "c"

    .line 72
    .line 73
    aput-object p2, p1, v2

    .line 74
    .line 75
    const-string p2, "d"

    .line 76
    .line 77
    aput-object p2, p1, v1

    .line 78
    .line 79
    const-string p2, "e"

    .line 80
    .line 81
    aput-object p2, p1, v0

    .line 82
    .line 83
    const-string p2, "f"

    .line 84
    .line 85
    aput-object p2, p1, p0

    .line 86
    .line 87
    const-class p0, Lzew;

    .line 88
    .line 89
    const/4 p2, 0x7

    .line 90
    aput-object p0, p1, p2

    .line 91
    .line 92
    sget-object p0, Lzev;->a:Lzev;

    .line 93
    .line 94
    new-instance p2, Laays;

    .line 95
    .line 96
    const-string v0, "\u0004\u0005\u0000\u0001\u0002\u0007\u0005\u0001\u0001\u0000\u0002\u1004\u0000\u0003\u1004\u0001\u0004\u1007\u0002\u00062\u0007\u001b"

    .line 97
    .line 98
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 99
    .line 100
    .line 101
    move-object p0, p2

    .line 102
    :goto_0
    return-object p0
.end method
