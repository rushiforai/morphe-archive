.class public final Lsjq;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lsjq;


# instance fields
.field public b:Laaxu;

.field private c:B


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lsjq;

    .line 2
    .line 3
    invoke-direct {v0}, Lsjq;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsjq;->a:Lsjq;

    .line 7
    .line 8
    const-class v1, Lsjq;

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
    const/4 v0, 0x2

    .line 5
    iput-byte v0, p0, Lsjq;->c:B

    .line 6
    .line 7
    sget-object v0, Laayr;->a:Laayr;

    .line 8
    .line 9
    iput-object v0, p0, Lsjq;->b:Laaxu;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    if-eqz p1, :cond_6

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    const/4 v1, 0x0

    .line 7
    const/4 v2, 0x2

    .line 8
    if-eq p1, v2, :cond_5

    .line 9
    .line 10
    const/4 v2, 0x3

    .line 11
    if-eq p1, v2, :cond_4

    .line 12
    .line 13
    const/4 v2, 0x4

    .line 14
    if-eq p1, v2, :cond_3

    .line 15
    .line 16
    const/4 v2, 0x5

    .line 17
    if-eq p1, v2, :cond_2

    .line 18
    .line 19
    const/4 v2, 0x6

    .line 20
    if-eq p1, v2, :cond_1

    .line 21
    .line 22
    if-nez p2, :cond_0

    .line 23
    .line 24
    move v0, v1

    .line 25
    :cond_0
    iput-byte v0, p0, Lsjq;->c:B

    .line 26
    .line 27
    const/4 p0, 0x0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const-class p0, Lsjq;

    .line 30
    .line 31
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :cond_2
    sget-object p0, Lsjq;->a:Lsjq;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_3
    new-instance p0, Laawz;

    .line 40
    .line 41
    sget-object p1, Lsjq;->a:Lsjq;

    .line 42
    .line 43
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_4
    new-instance p0, Lsjq;

    .line 48
    .line 49
    invoke-direct {p0}, Lsjq;-><init>()V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_5
    new-array p0, v2, [Ljava/lang/Object;

    .line 54
    .line 55
    const-string p1, "b"

    .line 56
    .line 57
    aput-object p1, p0, v1

    .line 58
    .line 59
    const-class p1, Lsjp;

    .line 60
    .line 61
    aput-object p1, p0, v0

    .line 62
    .line 63
    sget-object p1, Lsjq;->a:Lsjq;

    .line 64
    .line 65
    new-instance p2, Laays;

    .line 66
    .line 67
    const-string v0, "\u0004\u0001\u0000\u0000\u0001\u0001\u0001\u0000\u0001\u0001\u0001\u041b"

    .line 68
    .line 69
    invoke-direct {p2, p1, v0, p0}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    move-object p0, p2

    .line 73
    goto :goto_0

    .line 74
    :cond_6
    iget-byte p0, p0, Lsjq;->c:B

    .line 75
    .line 76
    invoke-static {p0}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lsjq;->b:Laaxu;

    .line 2
    .line 3
    invoke-interface {v0}, Laaxu;->c()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lsjq;->b:Laaxu;

    .line 14
    .line 15
    :cond_0
    return-void
.end method
