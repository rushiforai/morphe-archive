.class public final Lfzx;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lfzx;


# instance fields
.field public b:Ljava/lang/String;

.field public c:I

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public f:I

.field public g:I

.field public h:I

.field public i:I

.field public j:Laaxu;

.field public k:Ljava/lang/String;

.field public l:Laayf;

.field public m:Laaxu;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lfzx;

    .line 2
    .line 3
    invoke-direct {v0}, Lfzx;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lfzx;->a:Lfzx;

    .line 7
    .line 8
    const-class v1, Lfzx;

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
    sget-object v0, Laayf;->a:Laayf;

    .line 5
    .line 6
    iput-object v0, p0, Lfzx;->l:Laayf;

    .line 7
    .line 8
    const-string v0, ""

    .line 9
    .line 10
    iput-object v0, p0, Lfzx;->b:Ljava/lang/String;

    .line 11
    .line 12
    iput-object v0, p0, Lfzx;->d:Ljava/lang/String;

    .line 13
    .line 14
    iput-object v0, p0, Lfzx;->e:Ljava/lang/String;

    .line 15
    .line 16
    sget-object v1, Laayr;->a:Laayr;

    .line 17
    .line 18
    iput-object v1, p0, Lfzx;->j:Laaxu;

    .line 19
    .line 20
    iput-object v0, p0, Lfzx;->k:Ljava/lang/String;

    .line 21
    .line 22
    iput-object v1, p0, Lfzx;->m:Laaxu;

    .line 23
    .line 24
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 7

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
    const-class p0, Lfzx;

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
    sget-object p0, Lfzx;->a:Lfzx;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lfzx;->a:Lfzx;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lfzx;

    .line 39
    .line 40
    invoke-direct {p0}, Lfzx;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->i:Laazq;

    .line 45
    .line 46
    sget-object v3, Laazq;->k:Laazq;

    .line 47
    .line 48
    sget-object v4, Lfzw;->a:Lfzw;

    .line 49
    .line 50
    new-instance v5, Lzxb;

    .line 51
    .line 52
    const-string v6, ""

    .line 53
    .line 54
    invoke-direct {v5, p1, v6, v3, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 55
    .line 56
    .line 57
    const/16 p1, 0xd

    .line 58
    .line 59
    new-array p1, p1, [Ljava/lang/Object;

    .line 60
    .line 61
    const/16 v3, 0xb

    .line 62
    .line 63
    aput-object v5, p1, v3

    .line 64
    .line 65
    const-string v3, "b"

    .line 66
    .line 67
    const/4 v4, 0x0

    .line 68
    aput-object v3, p1, v4

    .line 69
    .line 70
    const-string v3, "c"

    .line 71
    .line 72
    const/4 v4, 0x1

    .line 73
    aput-object v3, p1, v4

    .line 74
    .line 75
    const-string v3, "d"

    .line 76
    .line 77
    aput-object v3, p1, v2

    .line 78
    .line 79
    const-string v2, "e"

    .line 80
    .line 81
    aput-object v2, p1, v1

    .line 82
    .line 83
    const-string v1, "f"

    .line 84
    .line 85
    aput-object v1, p1, v0

    .line 86
    .line 87
    const-string v0, "g"

    .line 88
    .line 89
    aput-object v0, p1, p2

    .line 90
    .line 91
    const-string p2, "h"

    .line 92
    .line 93
    aput-object p2, p1, p0

    .line 94
    .line 95
    const-string p0, "i"

    .line 96
    .line 97
    const/4 p2, 0x7

    .line 98
    aput-object p0, p1, p2

    .line 99
    .line 100
    const-string p0, "j"

    .line 101
    .line 102
    const/16 p2, 0x8

    .line 103
    .line 104
    aput-object p0, p1, p2

    .line 105
    .line 106
    const-string p0, "k"

    .line 107
    .line 108
    const/16 p2, 0x9

    .line 109
    .line 110
    aput-object p0, p1, p2

    .line 111
    .line 112
    const-string p0, "l"

    .line 113
    .line 114
    const/16 p2, 0xa

    .line 115
    .line 116
    aput-object p0, p1, p2

    .line 117
    .line 118
    const-string p0, "m"

    .line 119
    .line 120
    const/16 p2, 0xc

    .line 121
    .line 122
    aput-object p0, p1, p2

    .line 123
    .line 124
    sget-object p0, Lfzx;->a:Lfzx;

    .line 125
    .line 126
    new-instance p2, Laays;

    .line 127
    .line 128
    const-string v0, "\u0004\u000c\u0000\u0000\u0001\u000c\u000c\u0001\u0002\u0000\u0001\u0208\u0002\u0004\u0003\u0208\u0004\u0208\u0005\u0004\u0006\u0004\u0007\u0004\u0008\u0004\t\u021a\n\u0208\u000b2\u000c\u021a"

    .line 129
    .line 130
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 131
    .line 132
    .line 133
    move-object p0, p2

    .line 134
    :goto_0
    return-object p0
.end method
