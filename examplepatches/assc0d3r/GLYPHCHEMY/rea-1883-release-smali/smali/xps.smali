.class public final Lxps;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lxps;


# instance fields
.field public b:I

.field public c:I

.field public d:I

.field public e:I

.field public f:I

.field public g:I

.field public h:I

.field public i:I

.field public j:I

.field public k:I

.field public l:I

.field public m:I

.field public n:I

.field public o:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lxps;

    .line 2
    .line 3
    invoke-direct {v0}, Laaxe;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lxps;->a:Lxps;

    .line 7
    .line 8
    const-class v1, Lxps;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private constructor <init>()V
    .locals 0

    .line 1
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 2
    .line 3
    .line 4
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
    return-object p0

    .line 20
    :cond_0
    const-class p0, Lxps;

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
    sget-object p0, Lxps;->a:Lxps;

    .line 28
    .line 29
    return-object p0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lxps;->a:Lxps;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    return-object p0

    .line 38
    :cond_3
    new-instance p0, Lxps;

    .line 39
    .line 40
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 41
    .line 42
    .line 43
    return-object p0

    .line 44
    :cond_4
    const/16 p1, 0x1b

    .line 45
    .line 46
    new-array p1, p1, [Ljava/lang/Object;

    .line 47
    .line 48
    const/4 v3, 0x0

    .line 49
    const-string v4, "b"

    .line 50
    .line 51
    aput-object v4, p1, v3

    .line 52
    .line 53
    const/4 v3, 0x1

    .line 54
    const-string v4, "c"

    .line 55
    .line 56
    aput-object v4, p1, v3

    .line 57
    .line 58
    sget-object v3, Ltxp;->j:Laaxj;

    .line 59
    .line 60
    const/16 v4, 0x1a

    .line 61
    .line 62
    aput-object v3, p1, v4

    .line 63
    .line 64
    const/16 v4, 0x18

    .line 65
    .line 66
    aput-object v3, p1, v4

    .line 67
    .line 68
    const/16 v4, 0x16

    .line 69
    .line 70
    aput-object v3, p1, v4

    .line 71
    .line 72
    const/16 v4, 0x14

    .line 73
    .line 74
    aput-object v3, p1, v4

    .line 75
    .line 76
    const/16 v4, 0x12

    .line 77
    .line 78
    aput-object v3, p1, v4

    .line 79
    .line 80
    const/16 v4, 0x10

    .line 81
    .line 82
    aput-object v3, p1, v4

    .line 83
    .line 84
    const/16 v4, 0xe

    .line 85
    .line 86
    aput-object v3, p1, v4

    .line 87
    .line 88
    const/16 v4, 0xc

    .line 89
    .line 90
    aput-object v3, p1, v4

    .line 91
    .line 92
    const/16 v4, 0xa

    .line 93
    .line 94
    aput-object v3, p1, v4

    .line 95
    .line 96
    const/16 v4, 0x8

    .line 97
    .line 98
    aput-object v3, p1, v4

    .line 99
    .line 100
    aput-object v3, p1, p0

    .line 101
    .line 102
    aput-object v3, p1, v0

    .line 103
    .line 104
    aput-object v3, p1, v2

    .line 105
    .line 106
    const-string p0, "d"

    .line 107
    .line 108
    aput-object p0, p1, v1

    .line 109
    .line 110
    const-string p0, "e"

    .line 111
    .line 112
    aput-object p0, p1, p2

    .line 113
    .line 114
    const/4 p0, 0x7

    .line 115
    const-string p2, "f"

    .line 116
    .line 117
    aput-object p2, p1, p0

    .line 118
    .line 119
    const/16 p0, 0x9

    .line 120
    .line 121
    const-string p2, "g"

    .line 122
    .line 123
    aput-object p2, p1, p0

    .line 124
    .line 125
    const/16 p0, 0xb

    .line 126
    .line 127
    const-string p2, "h"

    .line 128
    .line 129
    aput-object p2, p1, p0

    .line 130
    .line 131
    const/16 p0, 0xd

    .line 132
    .line 133
    const-string p2, "i"

    .line 134
    .line 135
    aput-object p2, p1, p0

    .line 136
    .line 137
    const/16 p0, 0xf

    .line 138
    .line 139
    const-string p2, "j"

    .line 140
    .line 141
    aput-object p2, p1, p0

    .line 142
    .line 143
    const/16 p0, 0x11

    .line 144
    .line 145
    const-string p2, "k"

    .line 146
    .line 147
    aput-object p2, p1, p0

    .line 148
    .line 149
    const/16 p0, 0x13

    .line 150
    .line 151
    const-string p2, "l"

    .line 152
    .line 153
    aput-object p2, p1, p0

    .line 154
    .line 155
    const/16 p0, 0x15

    .line 156
    .line 157
    const-string p2, "m"

    .line 158
    .line 159
    aput-object p2, p1, p0

    .line 160
    .line 161
    const/16 p0, 0x17

    .line 162
    .line 163
    const-string p2, "n"

    .line 164
    .line 165
    aput-object p2, p1, p0

    .line 166
    .line 167
    const/16 p0, 0x19

    .line 168
    .line 169
    const-string p2, "o"

    .line 170
    .line 171
    aput-object p2, p1, p0

    .line 172
    .line 173
    sget-object p0, Lxps;->a:Lxps;

    .line 174
    .line 175
    new-instance p2, Laays;

    .line 176
    .line 177
    const-string v0, "\u0001\r\u0000\u0001\u0004\u0014\r\u0000\u0000\u0000\u0004\u180c\u0003\u0006\u180c\u0005\t\u180c\u0008\u000b\u180c\n\u000c\u180c\u000b\r\u180c\u000c\u000e\u180c\r\u000f\u180c\u000e\u0010\u180c\u000f\u0011\u180c\u0010\u0012\u180c\u0011\u0013\u180c\u0012\u0014\u180c\u0013"

    .line 178
    .line 179
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 180
    .line 181
    .line 182
    move-object p0, p2

    .line 183
    return-object p0
.end method
