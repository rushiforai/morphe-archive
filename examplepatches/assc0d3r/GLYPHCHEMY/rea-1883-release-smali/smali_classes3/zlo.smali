.class public final Lzlo;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lzlo;


# instance fields
.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/String;

.field public e:Ljava/lang/String;

.field public f:Ljava/lang/String;

.field public g:Ljava/lang/String;

.field public h:Ljava/lang/String;

.field public i:Ljava/lang/String;

.field public j:Ljava/lang/String;

.field public k:Ljava/lang/String;

.field public l:Ljava/lang/String;

.field public m:Ljava/lang/String;

.field public n:Ljava/lang/String;

.field public o:Ljava/lang/String;

.field private p:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lzlo;

    .line 2
    .line 3
    invoke-direct {v0}, Lzlo;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lzlo;->a:Lzlo;

    .line 7
    .line 8
    const-class v1, Lzlo;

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
    const-string v0, "session_id"

    .line 5
    .line 6
    iput-object v0, p0, Lzlo;->b:Ljava/lang/String;

    .line 7
    .line 8
    const-string v0, "locale"

    .line 9
    .line 10
    iput-object v0, p0, Lzlo;->c:Ljava/lang/String;

    .line 11
    .line 12
    const-string v0, "package_name"

    .line 13
    .line 14
    iput-object v0, p0, Lzlo;->d:Ljava/lang/String;

    .line 15
    .line 16
    const-string v0, "timestamp_millis"

    .line 17
    .line 18
    iput-object v0, p0, Lzlo;->e:Ljava/lang/String;

    .line 19
    .line 20
    const-string v0, "conversation_context"

    .line 21
    .line 22
    iput-object v0, p0, Lzlo;->f:Ljava/lang/String;

    .line 23
    .line 24
    const-string v0, "context_text"

    .line 25
    .line 26
    iput-object v0, p0, Lzlo;->g:Ljava/lang/String;

    .line 27
    .line 28
    const-string v0, "raw_text"

    .line 29
    .line 30
    iput-object v0, p0, Lzlo;->h:Ljava/lang/String;

    .line 31
    .line 32
    const-string v0, "committed_text"

    .line 33
    .line 34
    iput-object v0, p0, Lzlo;->i:Ljava/lang/String;

    .line 35
    .line 36
    const-string v0, "candidate_emojis"

    .line 37
    .line 38
    iput-object v0, p0, Lzlo;->j:Ljava/lang/String;

    .line 39
    .line 40
    const-string v0, "candidate_scores"

    .line 41
    .line 42
    iput-object v0, p0, Lzlo;->k:Ljava/lang/String;

    .line 43
    .line 44
    const-string v0, "candidate_sources"

    .line 45
    .line 46
    iput-object v0, p0, Lzlo;->l:Ljava/lang/String;

    .line 47
    .line 48
    const-string v0, "selected_emoji"

    .line 49
    .line 50
    iput-object v0, p0, Lzlo;->m:Ljava/lang/String;

    .line 51
    .line 52
    const-string v0, "picked_emoji_index"

    .line 53
    .line 54
    iput-object v0, p0, Lzlo;->n:Ljava/lang/String;

    .line 55
    .line 56
    const-string v0, "distinct_candidate_count"

    .line 57
    .line 58
    iput-object v0, p0, Lzlo;->o:Ljava/lang/String;

    .line 59
    .line 60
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
    goto :goto_0

    .line 20
    :cond_0
    const-class p0, Lzlo;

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
    sget-object p0, Lzlo;->a:Lzlo;

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lzlo;->a:Lzlo;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_3
    new-instance p0, Lzlo;

    .line 39
    .line 40
    invoke-direct {p0}, Lzlo;-><init>()V

    .line 41
    .line 42
    .line 43
    goto :goto_0

    .line 44
    :cond_4
    const/16 p1, 0xf

    .line 45
    .line 46
    new-array p1, p1, [Ljava/lang/Object;

    .line 47
    .line 48
    const-string v3, "p"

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
    const-string v3, "c"

    .line 59
    .line 60
    aput-object v3, p1, v2

    .line 61
    .line 62
    const-string v2, "d"

    .line 63
    .line 64
    aput-object v2, p1, v1

    .line 65
    .line 66
    const-string v1, "e"

    .line 67
    .line 68
    aput-object v1, p1, v0

    .line 69
    .line 70
    const-string v0, "f"

    .line 71
    .line 72
    aput-object v0, p1, p2

    .line 73
    .line 74
    const-string p2, "g"

    .line 75
    .line 76
    aput-object p2, p1, p0

    .line 77
    .line 78
    const-string p0, "h"

    .line 79
    .line 80
    const/4 p2, 0x7

    .line 81
    aput-object p0, p1, p2

    .line 82
    .line 83
    const-string p0, "i"

    .line 84
    .line 85
    const/16 p2, 0x8

    .line 86
    .line 87
    aput-object p0, p1, p2

    .line 88
    .line 89
    const-string p0, "j"

    .line 90
    .line 91
    const/16 p2, 0x9

    .line 92
    .line 93
    aput-object p0, p1, p2

    .line 94
    .line 95
    const-string p0, "k"

    .line 96
    .line 97
    const/16 p2, 0xa

    .line 98
    .line 99
    aput-object p0, p1, p2

    .line 100
    .line 101
    const-string p0, "l"

    .line 102
    .line 103
    const/16 p2, 0xb

    .line 104
    .line 105
    aput-object p0, p1, p2

    .line 106
    .line 107
    const-string p0, "m"

    .line 108
    .line 109
    const/16 p2, 0xc

    .line 110
    .line 111
    aput-object p0, p1, p2

    .line 112
    .line 113
    const-string p0, "n"

    .line 114
    .line 115
    const/16 p2, 0xd

    .line 116
    .line 117
    aput-object p0, p1, p2

    .line 118
    .line 119
    const-string p0, "o"

    .line 120
    .line 121
    const/16 p2, 0xe

    .line 122
    .line 123
    aput-object p0, p1, p2

    .line 124
    .line 125
    sget-object p0, Lzlo;->a:Lzlo;

    .line 126
    .line 127
    new-instance p2, Laays;

    .line 128
    .line 129
    const-string v0, "\u0004\u000e\u0000\u0001\u0001\u000e\u000e\u0000\u0000\u0000\u0001\u1008\u0000\u0002\u1008\u0001\u0003\u1008\u0002\u0004\u1008\u0003\u0005\u1008\u0004\u0006\u1008\u0005\u0007\u1008\u0006\u0008\u1008\u0007\t\u1008\u0008\n\u1008\t\u000b\u1008\n\u000c\u1008\u000b\r\u1008\u000c\u000e\u1008\r"

    .line 130
    .line 131
    invoke-direct {p2, p0, v0, p1}, Laays;-><init>(Laayi;Ljava/lang/String;[Ljava/lang/Object;)V

    .line 132
    .line 133
    .line 134
    move-object p0, p2

    .line 135
    :goto_0
    return-object p0
.end method
