.class public final Lzjp;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lzjp;


# instance fields
.field public b:Laaxu;

.field public c:Ljava/lang/String;

.field public d:I

.field public e:Laaxu;

.field public f:Laaxl;

.field public g:Laaxl;

.field private h:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lzjp;

    .line 2
    .line 3
    invoke-direct {v0}, Lzjp;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lzjp;->a:Lzjp;

    .line 7
    .line 8
    const-class v1, Lzjp;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Laayr;->a:Laayr;

    .line 5
    .line 6
    iput-object v0, p0, Lzjp;->b:Laaxu;

    .line 7
    .line 8
    const-string v1, ""

    .line 9
    .line 10
    iput-object v1, p0, Lzjp;->c:Ljava/lang/String;

    .line 11
    .line 12
    iput-object v0, p0, Lzjp;->e:Laaxu;

    .line 13
    .line 14
    sget-object v0, Laaxf;->a:Laaxf;

    .line 15
    .line 16
    iput-object v0, p0, Lzjp;->f:Laaxl;

    .line 17
    .line 18
    iput-object v0, p0, Lzjp;->g:Laaxl;

    .line 19
    .line 20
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
    const-class p0, Lzjp;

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
    sget-object p0, Lzjp;->a:Lzjp;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lzjp;->a:Lzjp;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lzjp;

    .line 39
    .line 40
    invoke-direct {p0}, Lzjp;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    const/4 p1, 0x7

    .line 45
    new-array p1, p1, [Ljava/lang/Object;

    .line 46
    .line 47
    const-string v3, "h"

    .line 48
    .line 49
    const/4 v4, 0x0

    .line 50
    aput-object v3, p1, v4

    .line 51
    .line 52
    const-string v3, "b"

    .line 53
    .line 54
    const/4 v4, 0x1

    .line 55
    aput-object v3, p1, v4

    .line 56
    .line 57
    const-string v3, "c"

    .line 58
    .line 59
    aput-object v3, p1, v2

    .line 60
    .line 61
    const-string v2, "d"

    .line 62
    .line 63
    aput-object v2, p1, v1

    .line 64
    .line 65
    const-string v1, "e"

    .line 66
    .line 67
    aput-object v1, p1, v0

    .line 68
    .line 69
    const-string v0, "f"

    .line 70
    .line 71
    aput-object v0, p1, p2

    .line 72
    .line 73
    const-string p2, "g"

    .line 74
    .line 75
    aput-object p2, p1, p0

    .line 76
    .line 77
    sget-object p0, Lzjp;->a:Lzjp;

    .line 78
    .line 79
    new-instance p2, Laays;

    .line 80
    .line 81
    const-string v0, "\u0004\u0006\u0000\u0001\u0002\u0007\u0006\u0000\u0004\u0000\u0002\u001a\u0003\u1008\u0001\u0004\u1004\u0002\u0005\u001a\u0006\'\u0007\'"

    .line 82
    .line 83
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    move-object p0, p2

    .line 87
    :goto_0
    return-object p0
.end method
