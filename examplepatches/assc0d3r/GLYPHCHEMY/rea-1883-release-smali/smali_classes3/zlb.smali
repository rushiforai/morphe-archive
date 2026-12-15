.class public final Lzlb;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lzlb;


# instance fields
.field public b:I

.field public c:Laaxu;

.field public d:I

.field public e:I

.field public f:Z

.field public g:Z

.field public h:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lzlb;

    .line 2
    .line 3
    invoke-direct {v0}, Lzlb;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lzlb;->a:Lzlb;

    .line 7
    .line 8
    const-class v1, Lzlb;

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
    iput-object v0, p0, Lzlb;->c:Laaxu;

    .line 7
    .line 8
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
    if-eq p1, v2, :cond_3

    .line 9
    .line 10
    if-eq p1, v1, :cond_2

    .line 11
    .line 12
    const/4 v1, 0x0

    .line 13
    if-eq p1, v0, :cond_1

    .line 14
    .line 15
    if-eq p1, p2, :cond_0

    .line 16
    .line 17
    if-ne p1, p0, :cond_4

    .line 18
    .line 19
    const-class p0, Lzlb;

    .line 20
    .line 21
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    goto :goto_0

    .line 26
    :cond_0
    sget-object v1, Lzlb;->a:Lzlb;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    new-instance p0, Laawz;

    .line 30
    .line 31
    invoke-direct {p0, v1, v1}, Laawz;-><init>([[[F[C)V

    .line 32
    .line 33
    .line 34
    move-object v1, p0

    .line 35
    goto :goto_0

    .line 36
    :cond_2
    new-instance v1, Lzlb;

    .line 37
    .line 38
    invoke-direct {v1}, Lzlb;-><init>()V

    .line 39
    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_3
    const/16 p1, 0x9

    .line 43
    .line 44
    new-array p1, p1, [Ljava/lang/Object;

    .line 45
    .line 46
    const-string v3, "b"

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    aput-object v3, p1, v4

    .line 50
    .line 51
    const-string v3, "c"

    .line 52
    .line 53
    const/4 v4, 0x1

    .line 54
    aput-object v3, p1, v4

    .line 55
    .line 56
    const-string v3, "d"

    .line 57
    .line 58
    aput-object v3, p1, v2

    .line 59
    .line 60
    sget-object v2, Lzky;->c:Laaxj;

    .line 61
    .line 62
    aput-object v2, p1, v1

    .line 63
    .line 64
    const-string v1, "e"

    .line 65
    .line 66
    aput-object v1, p1, v0

    .line 67
    .line 68
    aput-object v2, p1, p2

    .line 69
    .line 70
    const-string p2, "f"

    .line 71
    .line 72
    aput-object p2, p1, p0

    .line 73
    .line 74
    const-string p0, "g"

    .line 75
    .line 76
    const/4 p2, 0x7

    .line 77
    aput-object p0, p1, p2

    .line 78
    .line 79
    const-string p0, "h"

    .line 80
    .line 81
    const/16 p2, 0x8

    .line 82
    .line 83
    aput-object p0, p1, p2

    .line 84
    .line 85
    sget-object p0, Lzlb;->a:Lzlb;

    .line 86
    .line 87
    new-instance v1, Laays;

    .line 88
    .line 89
    const-string p2, "\u0004\u0006\u0000\u0001\u0001\u0008\u0006\u0000\u0001\u0000\u0001\u001a\u0002\u180c\u0000\u0003\u180c\u0001\u0006\u1007\u0004\u0007\u1007\u0005\u0008\u100b\u0006"

    .line 90
    .line 91
    invoke-direct {v1, p0, p2, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 92
    .line 93
    .line 94
    :cond_4
    :goto_0
    return-object v1
.end method
