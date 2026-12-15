.class public final Lvif;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lvif;


# instance fields
.field public b:I

.field public c:I

.field public d:Z

.field private e:Laayf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lvif;

    .line 2
    .line 3
    invoke-direct {v0}, Lvif;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lvif;->a:Lvif;

    .line 7
    .line 8
    const-class v1, Lvif;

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
    iput-object v0, p0, Lvif;->e:Laayf;

    .line 7
    .line 8
    sget-object p0, Laaxf;->a:Laaxf;

    .line 9
    .line 10
    sget-object p0, Laayr;->a:Laayr;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 5

    .line 1
    add-int/lit8 p1, p1, -0x1

    .line 2
    .line 3
    const/4 p0, 0x5

    .line 4
    const/4 p2, 0x4

    .line 5
    const/4 v0, 0x3

    .line 6
    const/4 v1, 0x2

    .line 7
    if-eq p1, v1, :cond_4

    .line 8
    .line 9
    if-eq p1, v0, :cond_3

    .line 10
    .line 11
    if-eq p1, p2, :cond_2

    .line 12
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
    const-class p0, Lvif;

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
    sget-object p0, Lvif;->a:Lvif;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lvif;->a:Lvif;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lvif;

    .line 39
    .line 40
    invoke-direct {p0}, Lvif;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->e:Laazq;

    .line 45
    .line 46
    const/4 v2, 0x0

    .line 47
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 48
    .line 49
    .line 50
    move-result-object v3

    .line 51
    new-instance v4, Lzxb;

    .line 52
    .line 53
    invoke-direct {v4, p1, v3, p1, v3}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    new-array p0, p0, [Ljava/lang/Object;

    .line 57
    .line 58
    const-string p1, "b"

    .line 59
    .line 60
    aput-object p1, p0, v2

    .line 61
    .line 62
    const-string p1, "c"

    .line 63
    .line 64
    const/4 v2, 0x1

    .line 65
    aput-object p1, p0, v2

    .line 66
    .line 67
    const-string p1, "d"

    .line 68
    .line 69
    aput-object p1, p0, v1

    .line 70
    .line 71
    const-string p1, "e"

    .line 72
    .line 73
    aput-object p1, p0, v0

    .line 74
    .line 75
    aput-object v4, p0, p2

    .line 76
    .line 77
    sget-object p1, Lvif;->a:Lvif;

    .line 78
    .line 79
    new-instance p2, Laays;

    .line 80
    .line 81
    const-string v0, "\u0004\u0003\u0000\u0001\u0004\u0013\u0003\u0001\u0000\u0000\u0004\u1004\u0001\u0005\u1007\u0008\u00132"

    .line 82
    .line 83
    invoke-direct {p2, p1, v0, p0}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    move-object p0, p2

    .line 87
    :goto_0
    return-object p0
.end method
