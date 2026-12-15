.class public final Lqyk;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lqyk;


# instance fields
.field public b:Laaxu;

.field public c:Laaxu;

.field public d:Laaxu;

.field public e:Laaxu;

.field public f:Laaxu;

.field public g:Laaxu;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqyk;

    .line 2
    .line 3
    invoke-direct {v0}, Lqyk;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lqyk;->a:Lqyk;

    .line 7
    .line 8
    const-class v1, Lqyk;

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
    sget-object v0, Laayr;->a:Laayr;

    .line 5
    .line 6
    iput-object v0, p0, Lqyk;->b:Laaxu;

    .line 7
    .line 8
    iput-object v0, p0, Lqyk;->c:Laaxu;

    .line 9
    .line 10
    iput-object v0, p0, Lqyk;->d:Laaxu;

    .line 11
    .line 12
    iput-object v0, p0, Lqyk;->e:Laaxu;

    .line 13
    .line 14
    iput-object v0, p0, Lqyk;->f:Laaxu;

    .line 15
    .line 16
    iput-object v0, p0, Lqyk;->g:Laaxu;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 5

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
    const-class p0, Lqyk;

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
    sget-object p0, Lqyk;->a:Lqyk;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lqyk;->a:Lqyk;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lqyk;

    .line 39
    .line 40
    invoke-direct {p0}, Lqyk;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    const/16 p1, 0xc

    .line 45
    .line 46
    new-array p1, p1, [Ljava/lang/Object;

    .line 47
    .line 48
    const-string v3, "b"

    .line 49
    .line 50
    const/4 v4, 0x0

    .line 51
    aput-object v3, p1, v4

    .line 52
    .line 53
    const-class v3, Lqzg;

    .line 54
    .line 55
    const/4 v4, 0x1

    .line 56
    aput-object v3, p1, v4

    .line 57
    .line 58
    const-string v4, "c"

    .line 59
    .line 60
    aput-object v4, p1, v2

    .line 61
    .line 62
    aput-object v3, p1, v1

    .line 63
    .line 64
    const-string v1, "d"

    .line 65
    .line 66
    aput-object v1, p1, v0

    .line 67
    .line 68
    aput-object v3, p1, p2

    .line 69
    .line 70
    const-string p2, "e"

    .line 71
    .line 72
    aput-object p2, p1, p0

    .line 73
    .line 74
    const/4 p0, 0x7

    .line 75
    aput-object v3, p1, p0

    .line 76
    .line 77
    const-string p0, "f"

    .line 78
    .line 79
    const/16 p2, 0x8

    .line 80
    .line 81
    aput-object p0, p1, p2

    .line 82
    .line 83
    const/16 p0, 0x9

    .line 84
    .line 85
    aput-object v3, p1, p0

    .line 86
    .line 87
    const-string p0, "g"

    .line 88
    .line 89
    const/16 p2, 0xa

    .line 90
    .line 91
    aput-object p0, p1, p2

    .line 92
    .line 93
    const/16 p0, 0xb

    .line 94
    .line 95
    aput-object v3, p1, p0

    .line 96
    .line 97
    sget-object p0, Lqyk;->a:Lqyk;

    .line 98
    .line 99
    new-instance p2, Laays;

    .line 100
    .line 101
    const-string v0, "\u0004\u0006\u0000\u0000\u0001\u0006\u0006\u0000\u0006\u0000\u0001\u001b\u0002\u001b\u0003\u001b\u0004\u001b\u0005\u001b\u0006\u001b"

    .line 102
    .line 103
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 104
    .line 105
    .line 106
    move-object p0, p2

    .line 107
    :goto_0
    return-object p0
.end method
