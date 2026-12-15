.class public final Lema;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lema;


# instance fields
.field public b:I

.field public c:Ljava/lang/Object;

.field private d:I

.field private e:Laazd;

.field private f:Lely;

.field private g:Lemg;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lema;

    .line 2
    .line 3
    invoke-direct {v0}, Lema;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lema;->a:Lema;

    .line 7
    .line 8
    const-class v1, Lema;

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
    iput v0, p0, Lema;->b:I

    .line 6
    .line 7
    sget-object p0, Laawg;->d:Laawg;

    .line 8
    .line 9
    sget-object p0, Laayr;->a:Laayr;

    .line 10
    .line 11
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
    const-class p0, Lema;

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
    sget-object p0, Lema;->a:Lema;

    .line 28
    .line 29
    return-object p0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lema;->a:Lema;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    return-object p0

    .line 38
    :cond_3
    new-instance p0, Lema;

    .line 39
    .line 40
    invoke-direct {p0}, Lema;-><init>()V

    .line 41
    .line 42
    .line 43
    return-object p0

    .line 44
    :cond_4
    const/16 p1, 0x18

    .line 45
    .line 46
    new-array p1, p1, [Ljava/lang/Object;

    .line 47
    .line 48
    const-string v3, "c"

    .line 49
    .line 50
    const/4 v4, 0x0

    .line 51
    aput-object v3, p1, v4

    .line 52
    .line 53
    const-string v3, "b"

    .line 54
    .line 55
    const/4 v4, 0x1

    .line 56
    aput-object v3, p1, v4

    .line 57
    .line 58
    const-string v3, "d"

    .line 59
    .line 60
    aput-object v3, p1, v2

    .line 61
    .line 62
    const-class v2, Lell;

    .line 63
    .line 64
    aput-object v2, p1, v1

    .line 65
    .line 66
    const-class v1, Lelt;

    .line 67
    .line 68
    aput-object v1, p1, v0

    .line 69
    .line 70
    const-class v0, Lelw;

    .line 71
    .line 72
    aput-object v0, p1, p2

    .line 73
    .line 74
    const-class p2, Lelr;

    .line 75
    .line 76
    aput-object p2, p1, p0

    .line 77
    .line 78
    const-class p0, Laazd;

    .line 79
    .line 80
    const/4 p2, 0x7

    .line 81
    aput-object p0, p1, p2

    .line 82
    .line 83
    const-string p0, "e"

    .line 84
    .line 85
    const/16 p2, 0x8

    .line 86
    .line 87
    aput-object p0, p1, p2

    .line 88
    .line 89
    const-class p0, Lelq;

    .line 90
    .line 91
    const/16 p2, 0x9

    .line 92
    .line 93
    aput-object p0, p1, p2

    .line 94
    .line 95
    const-class p0, Lelm;

    .line 96
    .line 97
    const/16 p2, 0xa

    .line 98
    .line 99
    aput-object p0, p1, p2

    .line 100
    .line 101
    const-class p0, Lemd;

    .line 102
    .line 103
    const/16 p2, 0xb

    .line 104
    .line 105
    aput-object p0, p1, p2

    .line 106
    .line 107
    const-class p0, Lemc;

    .line 108
    .line 109
    const/16 p2, 0xc

    .line 110
    .line 111
    aput-object p0, p1, p2

    .line 112
    .line 113
    const-class p0, Lelz;

    .line 114
    .line 115
    const/16 p2, 0xd

    .line 116
    .line 117
    aput-object p0, p1, p2

    .line 118
    .line 119
    const-class p0, Lely;

    .line 120
    .line 121
    const/16 p2, 0xe

    .line 122
    .line 123
    aput-object p0, p1, p2

    .line 124
    .line 125
    const-class p0, Lelx;

    .line 126
    .line 127
    const/16 p2, 0xf

    .line 128
    .line 129
    aput-object p0, p1, p2

    .line 130
    .line 131
    const-class p0, Lelu;

    .line 132
    .line 133
    const/16 p2, 0x10

    .line 134
    .line 135
    aput-object p0, p1, p2

    .line 136
    .line 137
    const-class p0, Lemh;

    .line 138
    .line 139
    const/16 p2, 0x11

    .line 140
    .line 141
    aput-object p0, p1, p2

    .line 142
    .line 143
    const-class p0, Lemi;

    .line 144
    .line 145
    const/16 p2, 0x12

    .line 146
    .line 147
    aput-object p0, p1, p2

    .line 148
    .line 149
    const-string p0, "f"

    .line 150
    .line 151
    const/16 p2, 0x13

    .line 152
    .line 153
    aput-object p0, p1, p2

    .line 154
    .line 155
    const-class p0, Lelp;

    .line 156
    .line 157
    const/16 p2, 0x14

    .line 158
    .line 159
    aput-object p0, p1, p2

    .line 160
    .line 161
    const-class p0, Leln;

    .line 162
    .line 163
    const/16 p2, 0x15

    .line 164
    .line 165
    aput-object p0, p1, p2

    .line 166
    .line 167
    const-string p0, "g"

    .line 168
    .line 169
    const/16 p2, 0x16

    .line 170
    .line 171
    aput-object p0, p1, p2

    .line 172
    .line 173
    const-class p0, Lelv;

    .line 174
    .line 175
    const/16 p2, 0x17

    .line 176
    .line 177
    aput-object p0, p1, p2

    .line 178
    .line 179
    sget-object p0, Lema;->a:Lema;

    .line 180
    .line 181
    new-instance p2, Laays;

    .line 182
    .line 183
    const-string v0, "\u0000\u0016\u0001\u0001\u00020\u0016\u0000\u0000\u0000\u0002\u023b\u0000\u0003<\u0000\u0004<\u0000\u0005<\u0000\u0006<\u0000\u0007<\u0000\u0008\u1009\u0000\t<\u0000\n<\u0000\u000f<\u0000\u0011<\u0000\u0012<\u0000\u0016<\u0000\u0018<\u0000\u0019<\u0000\u001a<\u0000\u001b<\u0000\u001f\u1009\u0008\"<\u0000%<\u0000*\u1009\n0<\u0000"

    .line 184
    .line 185
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 186
    .line 187
    .line 188
    move-object p0, p2

    .line 189
    return-object p0
.end method
