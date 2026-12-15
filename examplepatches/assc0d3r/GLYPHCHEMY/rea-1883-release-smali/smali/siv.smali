.class public final Lsiv;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lsiv;


# instance fields
.field public b:Lsil;

.field public c:Lsip;

.field public d:Lsin;

.field private e:I

.field private f:Laayf;

.field private g:Lsio;

.field private h:Laayf;

.field private i:Lsik;

.field private j:Lsiq;

.field private k:Laayf;

.field private l:Lsiq;

.field private m:Laayf;

.field private n:Lsir;

.field private o:Lsis;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lsiv;

    .line 2
    .line 3
    invoke-direct {v0}, Lsiv;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsiv;->a:Lsiv;

    .line 7
    .line 8
    const-class v1, Lsiv;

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
    iput-object v0, p0, Lsiv;->f:Laayf;

    .line 7
    .line 8
    iput-object v0, p0, Lsiv;->h:Laayf;

    .line 9
    .line 10
    iput-object v0, p0, Lsiv;->k:Laayf;

    .line 11
    .line 12
    iput-object v0, p0, Lsiv;->m:Laayf;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method protected final a(ILjava/lang/Object;)Ljava/lang/Object;
    .locals 10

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
    const-class p0, Lsiv;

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
    sget-object p0, Lsiv;->a:Lsiv;

    .line 28
    .line 29
    return-object p0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lsiv;->a:Lsiv;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    return-object p0

    .line 38
    :cond_3
    new-instance p0, Lsiv;

    .line 39
    .line 40
    invoke-direct {p0}, Lsiv;-><init>()V

    .line 41
    .line 42
    .line 43
    return-object p0

    .line 44
    :cond_4
    sget-object p1, Laazq;->c:Laazq;

    .line 45
    .line 46
    const-wide/16 v3, 0x0

    .line 47
    .line 48
    invoke-static {v3, v4}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 49
    .line 50
    .line 51
    move-result-object v3

    .line 52
    sget-object v4, Laazq;->k:Laazq;

    .line 53
    .line 54
    sget-object v5, Lsiq;->a:Lsiq;

    .line 55
    .line 56
    new-instance v6, Lzxb;

    .line 57
    .line 58
    invoke-direct {v6, p1, v3, v4, v5}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    const/16 v7, 0x12

    .line 62
    .line 63
    new-array v7, v7, [Ljava/lang/Object;

    .line 64
    .line 65
    aput-object v6, v7, v2

    .line 66
    .line 67
    sget-object v2, Laazq;->e:Laazq;

    .line 68
    .line 69
    const/4 v6, 0x0

    .line 70
    invoke-static {v6}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 71
    .line 72
    .line 73
    move-result-object v8

    .line 74
    new-instance v9, Lzxb;

    .line 75
    .line 76
    invoke-direct {v9, v2, v8, p1, v3}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 77
    .line 78
    .line 79
    aput-object v9, v7, v0

    .line 80
    .line 81
    new-instance v0, Lzxb;

    .line 82
    .line 83
    invoke-direct {v0, p1, v3, v4, v5}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 84
    .line 85
    .line 86
    const/16 v2, 0x8

    .line 87
    .line 88
    aput-object v0, v7, v2

    .line 89
    .line 90
    sget-object v0, Lsit;->a:Lsit;

    .line 91
    .line 92
    new-instance v2, Lzxb;

    .line 93
    .line 94
    invoke-direct {v2, p1, v3, v4, v0}, Lzxb;-><init>(Laazq;Ljava/lang/Object;Laazq;Ljava/lang/Object;)V

    .line 95
    .line 96
    .line 97
    const/16 p1, 0xc

    .line 98
    .line 99
    aput-object v2, v7, p1

    .line 100
    .line 101
    const-string p1, "e"

    .line 102
    .line 103
    aput-object p1, v7, v6

    .line 104
    .line 105
    const-string p1, "f"

    .line 106
    .line 107
    const/4 v0, 0x1

    .line 108
    aput-object p1, v7, v0

    .line 109
    .line 110
    const-string p1, "h"

    .line 111
    .line 112
    aput-object p1, v7, v1

    .line 113
    .line 114
    const-string p1, "i"

    .line 115
    .line 116
    aput-object p1, v7, p2

    .line 117
    .line 118
    const-string p1, "j"

    .line 119
    .line 120
    aput-object p1, v7, p0

    .line 121
    .line 122
    const-string p0, "k"

    .line 123
    .line 124
    const/4 p1, 0x7

    .line 125
    aput-object p0, v7, p1

    .line 126
    .line 127
    const-string p0, "l"

    .line 128
    .line 129
    const/16 p1, 0x9

    .line 130
    .line 131
    aput-object p0, v7, p1

    .line 132
    .line 133
    const-string p0, "b"

    .line 134
    .line 135
    const/16 p1, 0xa

    .line 136
    .line 137
    aput-object p0, v7, p1

    .line 138
    .line 139
    const-string p0, "m"

    .line 140
    .line 141
    const/16 p1, 0xb

    .line 142
    .line 143
    aput-object p0, v7, p1

    .line 144
    .line 145
    const-string p0, "c"

    .line 146
    .line 147
    const/16 p1, 0xd

    .line 148
    .line 149
    aput-object p0, v7, p1

    .line 150
    .line 151
    const-string p0, "g"

    .line 152
    .line 153
    const/16 p1, 0xe

    .line 154
    .line 155
    aput-object p0, v7, p1

    .line 156
    .line 157
    const-string p0, "d"

    .line 158
    .line 159
    const/16 p1, 0xf

    .line 160
    .line 161
    aput-object p0, v7, p1

    .line 162
    .line 163
    const-string p0, "n"

    .line 164
    .line 165
    const/16 p1, 0x10

    .line 166
    .line 167
    aput-object p0, v7, p1

    .line 168
    .line 169
    const-string p0, "o"

    .line 170
    .line 171
    const/16 p1, 0x11

    .line 172
    .line 173
    aput-object p0, v7, p1

    .line 174
    .line 175
    sget-object p0, Lsiv;->a:Lsiv;

    .line 176
    .line 177
    new-instance p1, Laays;

    .line 178
    .line 179
    const-string p2, "\u0004\r\u0000\u0001\u0001\u000e\r\u0004\u0000\u0000\u00012\u00022\u0003\u1009\u0001\u0004\u1009\u0002\u00052\u0006\u1009\u0003\u0007\u1009\u0004\u00082\t\u1009\u0005\n\u1009\u0000\u000c\u1009\u0006\r\u1009\u0007\u000e\u1009\u0008"

    .line 180
    .line 181
    invoke-direct {p1, p0, p2, v7}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 182
    .line 183
    .line 184
    move-object p0, p1

    .line 185
    return-object p0
.end method
