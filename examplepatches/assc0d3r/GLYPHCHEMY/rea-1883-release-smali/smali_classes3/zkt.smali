.class public final Lzkt;
.super Laaxe;
.source "PG"

# interfaces
.implements Laayj;


# static fields
.field public static final a:Lzkt;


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

.field public p:Ljava/lang/String;

.field public q:Ljava/lang/String;

.field public r:Ljava/lang/String;

.field public s:Ljava/lang/String;

.field public t:Ljava/lang/String;

.field public u:Ljava/lang/String;

.field public v:Ljava/lang/String;

.field public w:Ljava/lang/String;

.field public x:Ljava/lang/String;

.field private y:I


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lzkt;

    .line 2
    .line 3
    invoke-direct {v0}, Lzkt;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lzkt;->a:Lzkt;

    .line 7
    .line 8
    const-class v1, Lzkt;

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
    const-string v0, "conversation_id"

    .line 5
    .line 6
    iput-object v0, p0, Lzkt;->b:Ljava/lang/String;

    .line 7
    .line 8
    const-string v0, "total_message_count"

    .line 9
    .line 10
    iput-object v0, p0, Lzkt;->c:Ljava/lang/String;

    .line 11
    .line 12
    const-string v0, "emoji_message_count"

    .line 13
    .line 14
    iput-object v0, p0, Lzkt;->d:Ljava/lang/String;

    .line 15
    .line 16
    const-string v0, "emoji_tokens"

    .line 17
    .line 18
    iput-object v0, p0, Lzkt;->e:Ljava/lang/String;

    .line 19
    .line 20
    const-string v0, "emoji_counts"

    .line 21
    .line 22
    iput-object v0, p0, Lzkt;->f:Ljava/lang/String;

    .line 23
    .line 24
    const-string v0, "emoji_msg_counts"

    .line 25
    .line 26
    iput-object v0, p0, Lzkt;->g:Ljava/lang/String;

    .line 27
    .line 28
    const-string v0, "once_emojis"

    .line 29
    .line 30
    iput-object v0, p0, Lzkt;->h:Ljava/lang/String;

    .line 31
    .line 32
    const-string v0, "stacked_message_count"

    .line 33
    .line 34
    iput-object v0, p0, Lzkt;->i:Ljava/lang/String;

    .line 35
    .line 36
    const-string v0, "stack_size_p25"

    .line 37
    .line 38
    iput-object v0, p0, Lzkt;->j:Ljava/lang/String;

    .line 39
    .line 40
    const-string v0, "stack_size_p75"

    .line 41
    .line 42
    iput-object v0, p0, Lzkt;->k:Ljava/lang/String;

    .line 43
    .line 44
    const-string v0, "top_stacks"

    .line 45
    .line 46
    iput-object v0, p0, Lzkt;->l:Ljava/lang/String;

    .line 47
    .line 48
    const-string v0, "repeat_emojis"

    .line 49
    .line 50
    iput-object v0, p0, Lzkt;->m:Ljava/lang/String;

    .line 51
    .line 52
    const-string v0, "repeat_lengths"

    .line 53
    .line 54
    iput-object v0, p0, Lzkt;->n:Ljava/lang/String;

    .line 55
    .line 56
    const-string v0, "repeat_shares_pct"

    .line 57
    .line 58
    iput-object v0, p0, Lzkt;->o:Ljava/lang/String;

    .line 59
    .line 60
    const-string v0, "never_repeat"

    .line 61
    .line 62
    iput-object v0, p0, Lzkt;->p:Ljava/lang/String;

    .line 63
    .line 64
    const-string v0, "position_codes"

    .line 65
    .line 66
    iput-object v0, p0, Lzkt;->q:Ljava/lang/String;

    .line 67
    .line 68
    const-string v0, "position_counts"

    .line 69
    .line 70
    iput-object v0, p0, Lzkt;->r:Ljava/lang/String;

    .line 71
    .line 72
    const-string v0, "top_combos"

    .line 73
    .line 74
    iput-object v0, p0, Lzkt;->s:Ljava/lang/String;

    .line 75
    .line 76
    const-string v0, "top_combo_counts"

    .line 77
    .line 78
    iput-object v0, p0, Lzkt;->t:Ljava/lang/String;

    .line 79
    .line 80
    const-string v0, "skin_tone_code"

    .line 81
    .line 82
    iput-object v0, p0, Lzkt;->u:Ljava/lang/String;

    .line 83
    .line 84
    const-string v0, "kind_codes"

    .line 85
    .line 86
    iput-object v0, p0, Lzkt;->v:Ljava/lang/String;

    .line 87
    .line 88
    const-string v0, "kind_emojis"

    .line 89
    .line 90
    iput-object v0, p0, Lzkt;->w:Ljava/lang/String;

    .line 91
    .line 92
    const-string v0, "numbered_messages"

    .line 93
    .line 94
    iput-object v0, p0, Lzkt;->x:Ljava/lang/String;

    .line 95
    .line 96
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
    const-class p0, Lzkt;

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
    sget-object p0, Lzkt;->a:Lzkt;

    .line 28
    .line 29
    return-object p0

    .line 30
    :cond_2
    new-instance p0, Laawz;

    .line 31
    .line 32
    sget-object p1, Lzkt;->a:Lzkt;

    .line 33
    .line 34
    invoke-direct {p0, p1}, Laawz;-><init>(Laaxe;)V

    .line 35
    .line 36
    .line 37
    return-object p0

    .line 38
    :cond_3
    new-instance p0, Lzkt;

    .line 39
    .line 40
    invoke-direct {p0}, Lzkt;-><init>()V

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
    const-string v3, "y"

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
    const-string p0, "p"

    .line 126
    .line 127
    const/16 p2, 0xf

    .line 128
    .line 129
    aput-object p0, p1, p2

    .line 130
    .line 131
    const-string p0, "q"

    .line 132
    .line 133
    const/16 p2, 0x10

    .line 134
    .line 135
    aput-object p0, p1, p2

    .line 136
    .line 137
    const-string p0, "r"

    .line 138
    .line 139
    const/16 p2, 0x11

    .line 140
    .line 141
    aput-object p0, p1, p2

    .line 142
    .line 143
    const-string p0, "s"

    .line 144
    .line 145
    const/16 p2, 0x12

    .line 146
    .line 147
    aput-object p0, p1, p2

    .line 148
    .line 149
    const-string p0, "t"

    .line 150
    .line 151
    const/16 p2, 0x13

    .line 152
    .line 153
    aput-object p0, p1, p2

    .line 154
    .line 155
    const-string p0, "u"

    .line 156
    .line 157
    const/16 p2, 0x14

    .line 158
    .line 159
    aput-object p0, p1, p2

    .line 160
    .line 161
    const-string p0, "v"

    .line 162
    .line 163
    const/16 p2, 0x15

    .line 164
    .line 165
    aput-object p0, p1, p2

    .line 166
    .line 167
    const-string p0, "w"

    .line 168
    .line 169
    const/16 p2, 0x16

    .line 170
    .line 171
    aput-object p0, p1, p2

    .line 172
    .line 173
    const-string p0, "x"

    .line 174
    .line 175
    const/16 p2, 0x17

    .line 176
    .line 177
    aput-object p0, p1, p2

    .line 178
    .line 179
    sget-object p0, Lzkt;->a:Lzkt;

    .line 180
    .line 181
    new-instance p2, Laays;

    .line 182
    .line 183
    const-string v0, "\u0004\u0017\u0000\u0001\u0001\u0017\u0017\u0000\u0000\u0000\u0001\u1208\u0000\u0002\u1208\u0001\u0003\u1208\u0002\u0004\u1208\u0003\u0005\u1208\u0004\u0006\u1208\u0005\u0007\u1208\u0006\u0008\u1208\u0007\t\u1208\u0008\n\u1208\t\u000b\u1208\n\u000c\u1208\u000b\r\u1208\u000c\u000e\u1208\r\u000f\u1208\u000e\u0010\u1208\u000f\u0011\u1208\u0010\u0012\u1208\u0011\u0013\u1208\u0012\u0014\u1208\u0013\u0015\u1208\u0014\u0016\u1208\u0015\u0017\u1208\u0016"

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
