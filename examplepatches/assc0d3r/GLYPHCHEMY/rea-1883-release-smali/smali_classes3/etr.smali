.class public final Letr;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Letr;


# instance fields
.field public b:Z

.field public c:Z

.field public d:Z

.field public e:Z

.field public f:Z

.field public g:Z

.field public h:Z

.field public i:Z

.field public j:Z

.field public k:I

.field public l:I

.field public m:Z

.field public n:Z

.field public o:Z

.field public p:Z

.field private q:Laayf;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Letr;

    .line 2
    .line 3
    invoke-direct {v0}, Letr;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Letr;->a:Letr;

    .line 7
    .line 8
    const-class v1, Letr;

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
    iput-object v0, p0, Letr;->q:Laayf;

    .line 7
    .line 8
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
    return-object p0

    .line 20
    :cond_0
    const-class p0, Letr;

    .line 21
    .line 22
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    return-object p0

    .line 27
    :cond_1
    sget-object p0, Letr;->a:Letr;

    .line 28
    .line 29
    return-object p0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Letr;->a:Letr;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Letr;

    .line 39
    .line 40
    invoke-direct {p0}, Letr;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    sget-object p1, Laazq;->i:Laazq;

    .line 45
    .line 46
    sget-object v3, Laazq;->b:Laazq;

    .line 47
    .line 48
    const/4 v4, 0x0

    .line 49
    invoke-static {v4}, Ljava/lang/Float;->valueOf(F)Ljava/lang/Float;

    .line 50
    .line 51
    .line 52
    move-result-object v4

    .line 53
    new-instance v5, Lzxb;

    .line 54
    .line 55
    const-string v6, ""

    .line 56
    .line 57
    invoke-direct {v5, p1, v6, v3, v4}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 58
    .line 59
    .line 60
    const/16 p1, 0x11

    .line 61
    .line 62
    new-array p1, p1, [Ljava/lang/Object;

    .line 63
    .line 64
    aput-object v5, p1, v0

    .line 65
    .line 66
    const-string v0, "b"

    .line 67
    .line 68
    const/4 v3, 0x0

    .line 69
    aput-object v0, p1, v3

    .line 70
    .line 71
    const-string v0, "d"

    .line 72
    .line 73
    const/4 v3, 0x1

    .line 74
    aput-object v0, p1, v3

    .line 75
    .line 76
    const-string v0, "f"

    .line 77
    .line 78
    aput-object v0, p1, v2

    .line 79
    .line 80
    const-string v0, "q"

    .line 81
    .line 82
    aput-object v0, p1, v1

    .line 83
    .line 84
    const-string v0, "j"

    .line 85
    .line 86
    aput-object v0, p1, p2

    .line 87
    .line 88
    const-string p2, "k"

    .line 89
    .line 90
    aput-object p2, p1, p0

    .line 91
    .line 92
    const-string p0, "g"

    .line 93
    .line 94
    const/4 p2, 0x7

    .line 95
    aput-object p0, p1, p2

    .line 96
    .line 97
    const-string p0, "c"

    .line 98
    .line 99
    const/16 p2, 0x8

    .line 100
    .line 101
    aput-object p0, p1, p2

    .line 102
    .line 103
    const-string p0, "e"

    .line 104
    .line 105
    const/16 p2, 0x9

    .line 106
    .line 107
    aput-object p0, p1, p2

    .line 108
    .line 109
    const-string p0, "h"

    .line 110
    .line 111
    const/16 p2, 0xa

    .line 112
    .line 113
    aput-object p0, p1, p2

    .line 114
    .line 115
    const-string p0, "i"

    .line 116
    .line 117
    const/16 p2, 0xb

    .line 118
    .line 119
    aput-object p0, p1, p2

    .line 120
    .line 121
    const-string p0, "l"

    .line 122
    .line 123
    const/16 p2, 0xc

    .line 124
    .line 125
    aput-object p0, p1, p2

    .line 126
    .line 127
    const-string p0, "m"

    .line 128
    .line 129
    const/16 p2, 0xd

    .line 130
    .line 131
    aput-object p0, p1, p2

    .line 132
    .line 133
    const-string p0, "n"

    .line 134
    .line 135
    const/16 p2, 0xe

    .line 136
    .line 137
    aput-object p0, p1, p2

    .line 138
    .line 139
    const-string p0, "o"

    .line 140
    .line 141
    const/16 p2, 0xf

    .line 142
    .line 143
    aput-object p0, p1, p2

    .line 144
    .line 145
    const-string p0, "p"

    .line 146
    .line 147
    const/16 p2, 0x10

    .line 148
    .line 149
    aput-object p0, p1, p2

    .line 150
    .line 151
    sget-object p0, Letr;->a:Letr;

    .line 152
    .line 153
    new-instance p2, Laays;

    .line 154
    .line 155
    const-string v0, "\u0004\u0010\u0000\u0000\u0001\u0017\u0010\u0001\u0000\u0000\u0001\u0007\u0002\u0007\u0003\u0007\u00082\n\u0007\u000b\u0004\u000c\u0007\r\u0007\u000e\u0007\u000f\u0007\u0010\u0007\u0011\u0004\u0014\u0007\u0015\u0007\u0016\u0007\u0017\u0007"

    .line 156
    .line 157
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    move-object p0, p2

    .line 161
    :goto_0
    return-object p0
.end method
