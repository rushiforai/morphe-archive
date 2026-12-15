.class public final Lsjb;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lsjb;


# instance fields
.field private b:I

.field private c:Laayf;

.field private d:Laayf;

.field private e:Laayf;

.field private f:Lsja;

.field private g:Lsja;

.field private h:Lsja;

.field private i:Lsja;

.field private j:Lsja;

.field private k:Lsja;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lsjb;

    .line 2
    .line 3
    invoke-direct {v0}, Lsjb;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsjb;->a:Lsjb;

    .line 7
    .line 8
    const-class v1, Lsjb;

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
    iput-object v0, p0, Lsjb;->c:Laayf;

    .line 7
    .line 8
    iput-object v0, p0, Lsjb;->d:Laayf;

    .line 9
    .line 10
    iput-object v0, p0, Lsjb;->e:Laayf;

    .line 11
    .line 12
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
    const-class p0, Lsjb;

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
    sget-object p0, Lsjb;->a:Lsjb;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lsjb;->a:Lsjb;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lsjb;

    .line 39
    .line 40
    invoke-direct {p0}, Lsjb;-><init>()V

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
    sget-object v5, Laazq;->k:Laazq;

    .line 52
    .line 53
    sget-object v6, Lsiz;->a:Lsiz;

    .line 54
    .line 55
    new-instance v7, Lzxb;

    .line 56
    .line 57
    invoke-direct {v7, p1, v4, v5, v6}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    const/16 v8, 0xd

    .line 61
    .line 62
    new-array v8, v8, [Ljava/lang/Object;

    .line 63
    .line 64
    aput-object v7, v8, v2

    .line 65
    .line 66
    new-instance v2, Lzxb;

    .line 67
    .line 68
    invoke-direct {v2, p1, v4, v5, v6}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 69
    .line 70
    .line 71
    aput-object v2, v8, v0

    .line 72
    .line 73
    new-instance v0, Lzxb;

    .line 74
    .line 75
    invoke-direct {v0, p1, v4, v5, v6}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    aput-object v0, v8, p0

    .line 79
    .line 80
    const-string p0, "b"

    .line 81
    .line 82
    aput-object p0, v8, v3

    .line 83
    .line 84
    const-string p0, "c"

    .line 85
    .line 86
    const/4 p1, 0x1

    .line 87
    aput-object p0, v8, p1

    .line 88
    .line 89
    const-string p0, "d"

    .line 90
    .line 91
    aput-object p0, v8, v1

    .line 92
    .line 93
    const-string p0, "e"

    .line 94
    .line 95
    aput-object p0, v8, p2

    .line 96
    .line 97
    const-string p0, "g"

    .line 98
    .line 99
    const/4 p1, 0x7

    .line 100
    aput-object p0, v8, p1

    .line 101
    .line 102
    const-string p0, "h"

    .line 103
    .line 104
    const/16 p1, 0x8

    .line 105
    .line 106
    aput-object p0, v8, p1

    .line 107
    .line 108
    const-string p0, "i"

    .line 109
    .line 110
    const/16 p1, 0x9

    .line 111
    .line 112
    aput-object p0, v8, p1

    .line 113
    .line 114
    const-string p0, "j"

    .line 115
    .line 116
    const/16 p1, 0xa

    .line 117
    .line 118
    aput-object p0, v8, p1

    .line 119
    .line 120
    const-string p0, "k"

    .line 121
    .line 122
    const/16 p1, 0xb

    .line 123
    .line 124
    aput-object p0, v8, p1

    .line 125
    .line 126
    const-string p0, "f"

    .line 127
    .line 128
    const/16 p1, 0xc

    .line 129
    .line 130
    aput-object p0, v8, p1

    .line 131
    .line 132
    sget-object p0, Lsjb;->a:Lsjb;

    .line 133
    .line 134
    new-instance p1, Laays;

    .line 135
    .line 136
    const-string p2, "\u0004\t\u0000\u0001\u0001\n\t\u0003\u0000\u0000\u00012\u00022\u00032\u0005\u1009\u0002\u0006\u1009\u0003\u0007\u1009\u0004\u0008\u1009\u0005\t\u1009\u0006\n\u1009\u0001"

    .line 137
    .line 138
    invoke-direct {p1, p0, p2, v8}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 139
    .line 140
    .line 141
    move-object p0, p1

    .line 142
    :goto_0
    return-object p0
.end method
