.class public final Lzli;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lzli;


# instance fields
.field public A:Z

.field public B:Ljava/lang/String;

.field public C:I

.field public b:I

.field public c:J

.field public d:J

.field public e:J

.field public f:J

.field public g:J

.field public h:I

.field public i:Ljava/lang/String;

.field public j:I

.field public k:Ljava/lang/String;

.field public l:Ljava/lang/String;

.field public m:Ljava/lang/String;

.field public n:Ljava/lang/String;

.field public o:I

.field public p:Laaxu;

.field public q:I

.field public r:I

.field public s:Laaxu;

.field public t:Laaxo;

.field public u:J

.field public v:Laaxu;

.field public w:Ljava/lang/String;

.field public x:Z

.field public y:Z

.field public z:Z


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lzli;

    .line 2
    .line 3
    invoke-direct {v0}, Lzli;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lzli;->a:Lzli;

    .line 7
    .line 8
    const-class v1, Lzli;

    .line 9
    .line 10
    invoke-static {v1, v0}, Laaxe;->L(Ljava/lang/Class;Laaxe;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method private constructor <init>()V
    .locals 3

    .line 1
    invoke-direct {p0}, Laaxe;-><init>()V

    .line 2
    .line 3
    .line 4
    const-string v0, ""

    .line 5
    .line 6
    iput-object v0, p0, Lzli;->i:Ljava/lang/String;

    .line 7
    .line 8
    iput-object v0, p0, Lzli;->k:Ljava/lang/String;

    .line 9
    .line 10
    iput-object v0, p0, Lzli;->l:Ljava/lang/String;

    .line 11
    .line 12
    iput-object v0, p0, Lzli;->m:Ljava/lang/String;

    .line 13
    .line 14
    iput-object v0, p0, Lzli;->n:Ljava/lang/String;

    .line 15
    .line 16
    sget-object v1, Laayr;->a:Laayr;

    .line 17
    .line 18
    iput-object v1, p0, Lzli;->p:Laaxu;

    .line 19
    .line 20
    iput-object v1, p0, Lzli;->s:Laaxu;

    .line 21
    .line 22
    sget-object v2, Laaye;->a:Laaye;

    .line 23
    .line 24
    iput-object v2, p0, Lzli;->t:Laaxo;

    .line 25
    .line 26
    iput-object v1, p0, Lzli;->v:Laaxu;

    .line 27
    .line 28
    iput-object v0, p0, Lzli;->w:Ljava/lang/String;

    .line 29
    .line 30
    iput-object v0, p0, Lzli;->B:Ljava/lang/String;

    .line 31
    .line 32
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
    const-class p0, Lzli;

    .line 20
    .line 21
    invoke-static {p0}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    return-object v1

    .line 26
    :cond_0
    sget-object v1, Lzli;->a:Lzli;

    .line 27
    .line 28
    return-object v1

    .line 29
    :cond_1
    new-instance p0, Laawz;

    .line 30
    .line 31
    invoke-direct {p0, v1, v1}, Laawz;-><init>([[S[C)V

    .line 32
    .line 33
    .line 34
    move-object v1, p0

    .line 35
    return-object v1

    .line 36
    :cond_2
    new-instance v1, Lzli;

    .line 37
    .line 38
    invoke-direct {v1}, Lzli;-><init>()V

    .line 39
    .line 40
    .line 41
    return-object v1

    .line 42
    :cond_3
    const/16 p1, 0x1c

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
    const-string v2, "e"

    .line 61
    .line 62
    aput-object v2, p1, v1

    .line 63
    .line 64
    const-string v1, "h"

    .line 65
    .line 66
    aput-object v1, p1, v0

    .line 67
    .line 68
    const-string v0, "i"

    .line 69
    .line 70
    aput-object v0, p1, p2

    .line 71
    .line 72
    const-string p2, "k"

    .line 73
    .line 74
    aput-object p2, p1, p0

    .line 75
    .line 76
    const-string p0, "l"

    .line 77
    .line 78
    const/4 p2, 0x7

    .line 79
    aput-object p0, p1, p2

    .line 80
    .line 81
    const-string p0, "m"

    .line 82
    .line 83
    const/16 p2, 0x8

    .line 84
    .line 85
    aput-object p0, p1, p2

    .line 86
    .line 87
    const-string p0, "n"

    .line 88
    .line 89
    const/16 p2, 0x9

    .line 90
    .line 91
    aput-object p0, p1, p2

    .line 92
    .line 93
    const-string p0, "o"

    .line 94
    .line 95
    const/16 p2, 0xa

    .line 96
    .line 97
    aput-object p0, p1, p2

    .line 98
    .line 99
    const-string p0, "p"

    .line 100
    .line 101
    const/16 p2, 0xb

    .line 102
    .line 103
    aput-object p0, p1, p2

    .line 104
    .line 105
    const-string p0, "q"

    .line 106
    .line 107
    const/16 p2, 0xc

    .line 108
    .line 109
    aput-object p0, p1, p2

    .line 110
    .line 111
    const-string p0, "r"

    .line 112
    .line 113
    const/16 p2, 0xd

    .line 114
    .line 115
    aput-object p0, p1, p2

    .line 116
    .line 117
    const-string p0, "s"

    .line 118
    .line 119
    const/16 p2, 0xe

    .line 120
    .line 121
    aput-object p0, p1, p2

    .line 122
    .line 123
    const-string p0, "u"

    .line 124
    .line 125
    const/16 p2, 0xf

    .line 126
    .line 127
    aput-object p0, p1, p2

    .line 128
    .line 129
    const-string p0, "t"

    .line 130
    .line 131
    const/16 p2, 0x10

    .line 132
    .line 133
    aput-object p0, p1, p2

    .line 134
    .line 135
    const-string p0, "v"

    .line 136
    .line 137
    const/16 p2, 0x11

    .line 138
    .line 139
    aput-object p0, p1, p2

    .line 140
    .line 141
    const-string p0, "f"

    .line 142
    .line 143
    const/16 p2, 0x12

    .line 144
    .line 145
    aput-object p0, p1, p2

    .line 146
    .line 147
    const-string p0, "j"

    .line 148
    .line 149
    const/16 p2, 0x13

    .line 150
    .line 151
    aput-object p0, p1, p2

    .line 152
    .line 153
    const-string p0, "g"

    .line 154
    .line 155
    const/16 p2, 0x14

    .line 156
    .line 157
    aput-object p0, p1, p2

    .line 158
    .line 159
    const-string p0, "w"

    .line 160
    .line 161
    const/16 p2, 0x15

    .line 162
    .line 163
    aput-object p0, p1, p2

    .line 164
    .line 165
    const-string p0, "x"

    .line 166
    .line 167
    const/16 p2, 0x16

    .line 168
    .line 169
    aput-object p0, p1, p2

    .line 170
    .line 171
    const-string p0, "y"

    .line 172
    .line 173
    const/16 p2, 0x17

    .line 174
    .line 175
    aput-object p0, p1, p2

    .line 176
    .line 177
    const-string p0, "z"

    .line 178
    .line 179
    const/16 p2, 0x18

    .line 180
    .line 181
    aput-object p0, p1, p2

    .line 182
    .line 183
    const-string p0, "A"

    .line 184
    .line 185
    const/16 p2, 0x19

    .line 186
    .line 187
    aput-object p0, p1, p2

    .line 188
    .line 189
    const-string p0, "B"

    .line 190
    .line 191
    const/16 p2, 0x1a

    .line 192
    .line 193
    aput-object p0, p1, p2

    .line 194
    .line 195
    const-string p0, "C"

    .line 196
    .line 197
    const/16 p2, 0x1b

    .line 198
    .line 199
    aput-object p0, p1, p2

    .line 200
    .line 201
    sget-object p0, Lzli;->a:Lzli;

    .line 202
    .line 203
    new-instance v1, Laays;

    .line 204
    .line 205
    const-string p2, "\u0004\u001b\u0000\u0001\u0001\u001b\u001b\u0000\u0004\u0000\u0001\u1002\u0000\u0002\u1002\u0001\u0003\u1002\u0002\u0004\u1004\u0005\u0005\u1008\u0006\u0006\u1008\u0008\u0007\u1008\t\u0008\u1008\n\t\u1008\u000b\n\u1004\u000c\u000b\u001a\u000c\u1004\r\r\u1004\u000e\u000e\u001a\u000f\u1002\u000f\u0010%\u0011\u001a\u0012\u1002\u0003\u0013\u1004\u0007\u0014\u1002\u0004\u0015\u1008\u0010\u0016\u1007\u0011\u0017\u1007\u0012\u0018\u1007\u0013\u0019\u1007\u0014\u001a\u1008\u0015\u001b\u1004\u0016"

    .line 206
    .line 207
    invoke-direct {v1, p0, p2, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 208
    .line 209
    .line 210
    :cond_4
    return-object v1
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lzli;->p:Laaxu;

    .line 2
    .line 3
    invoke-interface {v0}, Laaxu;->c()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-interface {v0}, Laaxu;->size()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    shl-int/lit8 v1, v1, 0x1

    .line 14
    .line 15
    invoke-interface {v0, v1}, Laaxu;->e(I)Laaxu;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    iput-object v0, p0, Lzli;->p:Laaxu;

    .line 20
    .line 21
    :cond_0
    return-void
.end method
