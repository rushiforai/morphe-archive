.class public final Lshv;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lshv;


# instance fields
.field private b:Laayf;

.field private c:Laayf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lshv;

    .line 2
    .line 3
    invoke-direct {v0}, Lshv;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lshv;->a:Lshv;

    .line 7
    .line 8
    const-class v1, Lshv;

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
    iput-object v0, p0, Lshv;->b:Laayf;

    .line 7
    .line 8
    iput-object v0, p0, Lshv;->c:Laayf;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    const/4 p0, 0x4

    .line 4
    const/4 p2, 0x3

    .line 5
    const/4 v0, 0x2

    .line 6
    if-eq p1, v0, :cond_4

    .line 7
    .line 8
    if-eq p1, p2, :cond_3

    .line 9
    .line 10
    if-eq p1, p0, :cond_2

    .line 11
    .line 12
    const/4 p0, 0x5

    .line 13
    if-eq p1, p0, :cond_1

    .line 14
    .line 15
    const/4 p0, 0x6

    .line 16
    if-eq p1, p0, :cond_0

    .line 17
    .line 18
    const/4 p0, 0x0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    const-class p0, Lshv;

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
    sget-object p0, Lshv;->a:Lshv;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lshv;->a:Lshv;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lshv;

    .line 39
    .line 40
    invoke-direct {p0}, Lshv;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->i:Laazq;

    .line 45
    .line 46
    sget-object v1, Laazq;->e:Laazq;

    .line 47
    .line 48
    const/4 v2, 0x0

    .line 49
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 50
    .line 51
    .line 52
    move-result-object v3

    .line 53
    new-instance v4, Lzxb;

    .line 54
    .line 55
    const-string v5, ""

    .line 56
    .line 57
    invoke-direct {v4, p1, v5, v1, v3}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    new-array p0, p0, [Ljava/lang/Object;

    .line 61
    .line 62
    const/4 v1, 0x1

    .line 63
    aput-object v4, p0, v1

    .line 64
    .line 65
    sget-object v1, Laazq;->b:Laazq;

    .line 66
    .line 67
    const/4 v3, 0x0

    .line 68
    invoke-static {v3}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 69
    .line 70
    .line 71
    move-result-object v3

    .line 72
    new-instance v4, Lzxb;

    .line 73
    .line 74
    invoke-direct {v4, p1, v5, v1, v3}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    const-string p1, "b"

    .line 78
    .line 79
    aput-object p1, p0, v2

    .line 80
    .line 81
    const-string p1, "c"

    .line 82
    .line 83
    aput-object p1, p0, v0

    .line 84
    .line 85
    aput-object v4, p0, p2

    .line 86
    .line 87
    sget-object p1, Lshv;->a:Lshv;

    .line 88
    .line 89
    new-instance p2, Laays;

    .line 90
    .line 91
    const-string v0, "\u0004\u0002\u0000\u0000\u0002\u0003\u0002\u0002\u0000\u0000\u00022\u00032"

    .line 92
    .line 93
    invoke-direct {p2, p1, v0, p0}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 94
    .line 95
    .line 96
    move-object p0, p2

    .line 97
    :goto_0
    return-object p0
.end method
