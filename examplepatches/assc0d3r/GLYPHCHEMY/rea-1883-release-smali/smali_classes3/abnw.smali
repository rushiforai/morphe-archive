.class public final Labnw;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Labnw;


# instance fields
.field public b:I

.field public c:I

.field public d:Labnu;

.field public e:Ljava/lang/String;

.field public f:Laayf;

.field private g:I

.field private h:Laayf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Labnw;

    .line 2
    .line 3
    invoke-direct {v0}, Labnw;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Labnw;->a:Labnw;

    .line 7
    .line 8
    const-class v1, Labnw;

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
    iput-object v0, p0, Labnw;->f:Laayf;

    .line 7
    .line 8
    iput-object v0, p0, Labnw;->h:Laayf;

    .line 9
    .line 10
    sget-object v0, Laayr;->a:Laayr;

    .line 11
    .line 12
    const-string v0, ""

    .line 13
    .line 14
    iput-object v0, p0, Labnw;->e:Ljava/lang/String;

    .line 15
    .line 16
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
    const-class p0, Labnw;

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
    sget-object p0, Labnw;->a:Labnw;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Labnw;->a:Labnw;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Labnw;

    .line 39
    .line 40
    invoke-direct {p0}, Labnw;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->m:Laazq;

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
    sget-object v6, Labnv;->a:Labnv;

    .line 54
    .line 55
    new-instance v7, Lzxb;

    .line 56
    .line 57
    invoke-direct {v7, p1, v4, v5, v6}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    const/16 v8, 0x9

    .line 61
    .line 62
    new-array v8, v8, [Ljava/lang/Object;

    .line 63
    .line 64
    aput-object v7, v8, p0

    .line 65
    .line 66
    new-instance p0, Lzxb;

    .line 67
    .line 68
    invoke-direct {p0, p1, v4, v5, v6}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    const-string p1, "g"

    .line 72
    .line 73
    aput-object p1, v8, v3

    .line 74
    .line 75
    const-string p1, "b"

    .line 76
    .line 77
    const/4 v3, 0x1

    .line 78
    aput-object p1, v8, v3

    .line 79
    .line 80
    const-string p1, "c"

    .line 81
    .line 82
    aput-object p1, v8, v2

    .line 83
    .line 84
    const-string p1, "d"

    .line 85
    .line 86
    aput-object p1, v8, v1

    .line 87
    .line 88
    const-string p1, "e"

    .line 89
    .line 90
    aput-object p1, v8, v0

    .line 91
    .line 92
    const-string p1, "f"

    .line 93
    .line 94
    aput-object p1, v8, p2

    .line 95
    .line 96
    const-string p1, "h"

    .line 97
    .line 98
    const/4 p2, 0x7

    .line 99
    aput-object p1, v8, p2

    .line 100
    .line 101
    const/16 p1, 0x8

    .line 102
    .line 103
    aput-object p0, v8, p1

    .line 104
    .line 105
    sget-object p0, Labnw;->a:Labnw;

    .line 106
    .line 107
    new-instance p1, Laays;

    .line 108
    .line 109
    const-string p2, "\u0000\u0006\u0000\u0001\u0001\u0019\u0006\u0002\u0000\u0000\u0001\u000c\u0006\u000b\n\u1009\u0000\u000e\u0208\u00102\u00192"

    .line 110
    .line 111
    invoke-direct {p1, p0, p2, v8}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 112
    .line 113
    .line 114
    move-object p0, p1

    .line 115
    :goto_0
    return-object p0
.end method
