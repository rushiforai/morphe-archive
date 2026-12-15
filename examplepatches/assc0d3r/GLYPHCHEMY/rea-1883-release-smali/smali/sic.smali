.class public final Lsic;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lsic;


# instance fields
.field public b:Laaxu;

.field public c:J

.field public d:Laaxu;

.field public e:Laaxu;

.field public f:Lsia;

.field public g:Lshy;

.field public h:Laayf;

.field public i:Laaxu;

.field public j:Laaxu;

.field private k:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lsic;

    .line 2
    .line 3
    invoke-direct {v0}, Lsic;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lsic;->a:Lsic;

    .line 7
    .line 8
    const-class v1, Lsic;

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
    iput-object v0, p0, Lsic;->h:Laayf;

    .line 7
    .line 8
    sget-object v0, Laayr;->a:Laayr;

    .line 9
    .line 10
    iput-object v0, p0, Lsic;->b:Laaxu;

    .line 11
    .line 12
    iput-object v0, p0, Lsic;->d:Laaxu;

    .line 13
    .line 14
    iput-object v0, p0, Lsic;->e:Laaxu;

    .line 15
    .line 16
    iput-object v0, p0, Lsic;->i:Laaxu;

    .line 17
    .line 18
    iput-object v0, p0, Lsic;->j:Laaxu;

    .line 19
    .line 20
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
    const-class p0, Lsic;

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
    sget-object p0, Lsic;->a:Lsic;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lsic;->a:Lsic;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lsic;

    .line 39
    .line 40
    invoke-direct {p0}, Lsic;-><init>()V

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
    sget-object v4, Lshx;->a:Lshx;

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
    const/16 p1, 0x10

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
    const-string v3, "k"

    .line 66
    .line 67
    const/4 v4, 0x0

    .line 68
    aput-object v3, p1, v4

    .line 69
    .line 70
    const-string v3, "b"

    .line 71
    .line 72
    const/4 v4, 0x1

    .line 73
    aput-object v3, p1, v4

    .line 74
    .line 75
    const-class v3, Lsib;

    .line 76
    .line 77
    aput-object v3, p1, v2

    .line 78
    .line 79
    const-string v2, "c"

    .line 80
    .line 81
    aput-object v2, p1, v1

    .line 82
    .line 83
    const-string v1, "d"

    .line 84
    .line 85
    aput-object v1, p1, v0

    .line 86
    .line 87
    aput-object v3, p1, p2

    .line 88
    .line 89
    const-string p2, "e"

    .line 90
    .line 91
    aput-object p2, p1, p0

    .line 92
    .line 93
    const/4 p0, 0x7

    .line 94
    aput-object v3, p1, p0

    .line 95
    .line 96
    const-string p0, "f"

    .line 97
    .line 98
    const/16 p2, 0x8

    .line 99
    .line 100
    aput-object p0, p1, p2

    .line 101
    .line 102
    const-string p0, "g"

    .line 103
    .line 104
    const/16 p2, 0x9

    .line 105
    .line 106
    aput-object p0, p1, p2

    .line 107
    .line 108
    const-string p0, "h"

    .line 109
    .line 110
    const/16 p2, 0xa

    .line 111
    .line 112
    aput-object p0, p1, p2

    .line 113
    .line 114
    const-string p0, "i"

    .line 115
    .line 116
    const/16 p2, 0xc

    .line 117
    .line 118
    aput-object p0, p1, p2

    .line 119
    .line 120
    const/16 p0, 0xd

    .line 121
    .line 122
    aput-object v3, p1, p0

    .line 123
    .line 124
    const-string p0, "j"

    .line 125
    .line 126
    const/16 p2, 0xe

    .line 127
    .line 128
    aput-object p0, p1, p2

    .line 129
    .line 130
    const/16 p0, 0xf

    .line 131
    .line 132
    aput-object v3, p1, p0

    .line 133
    .line 134
    sget-object p0, Lsic;->a:Lsic;

    .line 135
    .line 136
    new-instance p2, Laays;

    .line 137
    .line 138
    const-string v0, "\u0004\t\u0000\u0001\u0001\n\t\u0001\u0005\u0000\u0001\u001b\u0002\u1002\u0000\u0003\u001b\u0004\u001b\u0005\u1009\u0001\u0006\u1009\u0002\u00072\t\u001b\n\u001b"

    .line 139
    .line 140
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 141
    .line 142
    .line 143
    move-object p0, p2

    .line 144
    :goto_0
    return-object p0
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lsic;->b:Laaxu;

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
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lsic;->b:Laaxu;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final c()V
    .locals 2

    .line 1
    iget-object v0, p0, Lsic;->d:Laaxu;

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
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lsic;->d:Laaxu;

    .line 14
    .line 15
    :cond_0
    return-void
.end method

.method public final d()V
    .locals 2

    .line 1
    iget-object v0, p0, Lsic;->j:Laaxu;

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
    invoke-static {v0}, Laaxe;->E(Laaxu;)Laaxu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    iput-object v0, p0, Lsic;->j:Laaxu;

    .line 14
    .line 15
    :cond_0
    return-void
.end method
