.class public final Lsjp;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lsjp;


# instance fields
.field public b:I

.field public c:Ljava/lang/Object;

.field public d:I

.field public e:Laaxu;

.field public f:Z

.field public g:Laaxu;

.field private h:I

.field private i:B


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lsjp;

    .line 2
    .line 3
    invoke-direct {v0}, Lsjp;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsjp;->a:Lsjp;

    .line 7
    .line 8
    const-class v1, Lsjp;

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
    const/4 v0, 0x0

    .line 5
    iput v0, p0, Lsjp;->b:I

    .line 6
    .line 7
    const/4 v0, 0x2

    .line 8
    iput-byte v0, p0, Lsjp;->i:B

    .line 9
    .line 10
    sget-object v0, Laayr;->a:Laayr;

    .line 11
    .line 12
    iput-object v0, p0, Lsjp;->e:Laaxu;

    .line 13
    .line 14
    iput-object v0, p0, Lsjp;->g:Laaxu;

    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 7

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
    const/4 v2, 0x6

    .line 8
    const/4 v3, 0x5

    .line 9
    const/4 v4, 0x4

    .line 10
    const/4 v5, 0x3

    .line 11
    const/4 v6, 0x2

    .line 12
    if-eq p1, v6, :cond_5

    .line 13
    .line 14
    if-eq p1, v5, :cond_4

    .line 15
    .line 16
    if-eq p1, v4, :cond_3

    .line 17
    .line 18
    if-eq p1, v3, :cond_2

    .line 19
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
    iput-byte v0, p0, Lsjp;->i:B

    .line 26
    .line 27
    const/4 p0, 0x0

    .line 28
    goto :goto_0

    .line 29
    :cond_1
    const-class p0, Lsjp;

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
    sget-object p0, Lsjp;->a:Lsjp;

    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_3
    new-instance p0, Laawz;

    .line 40
    .line 41
    sget-object p1, Lsjp;->a:Lsjp;

    .line 42
    .line 43
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_4
    new-instance p0, Lsjp;

    .line 48
    .line 49
    invoke-direct {p0}, Lsjp;-><init>()V

    .line 50
    .line 51
    .line 52
    goto :goto_0

    .line 53
    :cond_5
    const/16 p0, 0x10

    .line 54
    .line 55
    new-array p0, p0, [Ljava/lang/Object;

    .line 56
    .line 57
    const-string p1, "c"

    .line 58
    .line 59
    aput-object p1, p0, v1

    .line 60
    .line 61
    const-string p1, "b"

    .line 62
    .line 63
    aput-object p1, p0, v0

    .line 64
    .line 65
    const-string p1, "h"

    .line 66
    .line 67
    aput-object p1, p0, v6

    .line 68
    .line 69
    const-string p1, "d"

    .line 70
    .line 71
    aput-object p1, p0, v5

    .line 72
    .line 73
    const-string p1, "e"

    .line 74
    .line 75
    aput-object p1, p0, v4

    .line 76
    .line 77
    const-class p1, Lsjj;

    .line 78
    .line 79
    aput-object p1, p0, v3

    .line 80
    .line 81
    const-string p1, "f"

    .line 82
    .line 83
    aput-object p1, p0, v2

    .line 84
    .line 85
    const-string p1, "g"

    .line 86
    .line 87
    const/4 p2, 0x7

    .line 88
    aput-object p1, p0, p2

    .line 89
    .line 90
    const-class p1, Lsho;

    .line 91
    .line 92
    const/16 p2, 0x8

    .line 93
    .line 94
    aput-object p1, p0, p2

    .line 95
    .line 96
    const-class p1, Lsht;

    .line 97
    .line 98
    const/16 p2, 0x9

    .line 99
    .line 100
    aput-object p1, p0, p2

    .line 101
    .line 102
    const-class p1, Lshp;

    .line 103
    .line 104
    const/16 p2, 0xa

    .line 105
    .line 106
    aput-object p1, p0, p2

    .line 107
    .line 108
    const-class p1, Lqsn;

    .line 109
    .line 110
    const/16 p2, 0xb

    .line 111
    .line 112
    aput-object p1, p0, p2

    .line 113
    .line 114
    const-class p1, Lshu;

    .line 115
    .line 116
    const/16 p2, 0xc

    .line 117
    .line 118
    aput-object p1, p0, p2

    .line 119
    .line 120
    const-class p1, Lshs;

    .line 121
    .line 122
    const/16 p2, 0xd

    .line 123
    .line 124
    aput-object p1, p0, p2

    .line 125
    .line 126
    const-class p1, Lshq;

    .line 127
    .line 128
    const/16 p2, 0xe

    .line 129
    .line 130
    aput-object p1, p0, p2

    .line 131
    .line 132
    const-class p1, Lshr;

    .line 133
    .line 134
    const/16 p2, 0xf

    .line 135
    .line 136
    aput-object p1, p0, p2

    .line 137
    .line 138
    sget-object p1, Lsjp;->a:Lsjp;

    .line 139
    .line 140
    new-instance p2, Laays;

    .line 141
    .line 142
    const-string v0, "\u0004\u000c\u0001\u0001\u0001\u0011\u000c\u0000\u0002\u0001\u0001\u100c\u0000\u0002\u001b\u0003\u1007\u0001\u0004\u001a\n<\u0000\u000b<\u0000\u000c<\u0000\r<\u0000\u000e\u043c\u0000\u000f<\u0000\u0010<\u0000\u0011<\u0000"

    .line 143
    .line 144
    invoke-direct {p2, p1, v0, p0}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    move-object p0, p2

    .line 148
    goto :goto_0

    .line 149
    :cond_6
    iget-byte p0, p0, Lsjp;->i:B

    .line 150
    .line 151
    invoke-static {p0}, Ljava/lang/Byte;->valueOf(B)Ljava/lang/Byte;

    .line 152
    .line 153
    .line 154
    move-result-object p0

    .line 155
    :goto_0
    return-object p0
.end method
