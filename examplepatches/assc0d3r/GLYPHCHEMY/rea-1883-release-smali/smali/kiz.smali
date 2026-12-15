.class public final Lkiz;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqkl;


# instance fields
.field private final synthetic $cid:I

.field private final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lmph;I)V
    .locals 0

    .line 11
    iput p2, p0, Lkiz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkiz;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>(Lsgf;I)V
    .locals 0

    .line 10
    iput p2, p0, Lkiz;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lkiz;->a:Ljava/lang/Object;

    return-void
.end method

.method public constructor <init>([BI)V
    .locals 0

    .line 1
    iput p2, p0, Lkiz;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    const/4 p1, 0x0

    .line 7
    iput-object p1, p0, Lkiz;->a:Ljava/lang/Object;

    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a(Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;)Lqkk;
    .locals 2

    .line 1
    iget v0, p0, Lkiz;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_1

    .line 7
    .line 8
    const/4 p0, 0x2

    .line 9
    if-eq v0, p0, :cond_0

    .line 10
    .line 11
    new-instance p0, Ltmw;

    .line 12
    .line 13
    invoke-direct {p0}, Ltmw;-><init>()V

    .line 14
    .line 15
    .line 16
    goto :goto_1

    .line 17
    :cond_0
    new-instance p0, Lnti;

    .line 18
    .line 19
    invoke-virtual {p1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager$ModuleInfo;->getMetrics()Lqhw;

    .line 20
    .line 21
    .line 22
    move-result-object p1

    .line 23
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iget-object v0, v0, Lnqa;->c:Lycf;

    .line 28
    .line 29
    invoke-direct {p0, p1, v0}, Lnti;-><init>(Lqhw;Lycf;)V

    .line 30
    .line 31
    .line 32
    goto :goto_1

    .line 33
    :cond_1
    iget-object p0, p0, Lkiz;->a:Ljava/lang/Object;

    .line 34
    .line 35
    new-instance p1, Lhxd;

    .line 36
    .line 37
    check-cast p0, Lsgf;

    .line 38
    .line 39
    invoke-direct {p1, p0}, Lhxd;-><init>(Lsgf;)V

    .line 40
    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    iget-object p0, p0, Lkiz;->a:Ljava/lang/Object;

    .line 44
    .line 45
    new-instance p1, Lkiy;

    .line 46
    .line 47
    invoke-direct {p1, p0}, Lkiy;-><init>(Lmph;)V

    .line 48
    .line 49
    .line 50
    :goto_0
    move-object p0, p1

    .line 51
    :goto_1
    return-object p0
.end method

.method public final getModuleDef(Landroid/content/Context;)Lqkv;
    .locals 5

    .line 1
    iget p0, p0, Lkiz;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    if-eqz p0, :cond_2

    .line 6
    .line 7
    if-eq p0, v1, :cond_1

    .line 8
    .line 9
    const/4 v2, 0x2

    .line 10
    if-eq p0, v2, :cond_0

    .line 11
    .line 12
    const-class p0, Ltmw;

    .line 13
    .line 14
    sget-object p1, Lqku;->a:Lqku;

    .line 15
    .line 16
    new-instance v2, Lqkt;

    .line 17
    .line 18
    const/16 v3, 0x74

    .line 19
    .line 20
    invoke-direct {v2, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 21
    .line 22
    .line 23
    sget-object p0, Lqkq;->a:Lxhg;

    .line 24
    .line 25
    new-instance p0, Lqkn;

    .line 26
    .line 27
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 28
    .line 29
    .line 30
    new-array p1, v1, [Lqpc;

    .line 31
    .line 32
    sget-object v1, Lpiq;->c:Lqpc;

    .line 33
    .line 34
    aput-object v1, p1, v0

    .line 35
    .line 36
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 37
    .line 38
    .line 39
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 40
    .line 41
    new-instance p0, Lqkv;

    .line 42
    .line 43
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 44
    .line 45
    .line 46
    return-object p0

    .line 47
    :cond_0
    sget-object p0, Lqkq;->a:Lxhg;

    .line 48
    .line 49
    new-instance p0, Lqkn;

    .line 50
    .line 51
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 52
    .line 53
    .line 54
    const/4 v3, 0x4

    .line 55
    new-array v3, v3, [Lqpc;

    .line 56
    .line 57
    sget-object v4, Lpmd;->b:Lqpc;

    .line 58
    .line 59
    aput-object v4, v3, v0

    .line 60
    .line 61
    sget-object v0, Lskh;->b:Lqpc;

    .line 62
    .line 63
    aput-object v0, v3, v1

    .line 64
    .line 65
    sget-object v0, Lrjp;->a:Lrjp;

    .line 66
    .line 67
    aput-object v0, v3, v2

    .line 68
    .line 69
    const/4 v0, 0x3

    .line 70
    sget-object v1, Lpiy;->a:Lpiy;

    .line 71
    .line 72
    aput-object v1, v3, v0

    .line 73
    .line 74
    invoke-virtual {p0, v3}, Lqkn;->h([Lqpc;)V

    .line 75
    .line 76
    .line 77
    sget-object v0, Lojp;->c:Lomh;

    .line 78
    .line 79
    invoke-virtual {p0, v0}, Lqkn;->k(Lomh;)V

    .line 80
    .line 81
    .line 82
    sget-object v0, Lnul;->b:Lona;

    .line 83
    .line 84
    new-instance v1, Lhff;

    .line 85
    .line 86
    const/16 v2, 0xa

    .line 87
    .line 88
    invoke-direct {v1, v2}, Lhff;-><init>(I)V

    .line 89
    .line 90
    .line 91
    invoke-virtual {p0, v0, v1}, Lqkn;->c(Lomh;Loms;)V

    .line 92
    .line 93
    .line 94
    sget-object v0, Lojp;->b:Lomh;

    .line 95
    .line 96
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v0

    .line 100
    check-cast v0, Ljava/lang/Long;

    .line 101
    .line 102
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 103
    .line 104
    .line 105
    move-result-wide v0

    .line 106
    iput-wide v0, p0, Lqkn;->f:J

    .line 107
    .line 108
    const v0, 0x7f14093a

    .line 109
    .line 110
    .line 111
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 112
    .line 113
    .line 114
    move-result-object p1

    .line 115
    invoke-virtual {p0, p1}, Lqkn;->f(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    const-class p1, Lnth;

    .line 119
    .line 120
    const-class v0, Lnti;

    .line 121
    .line 122
    sget-object v1, Lqku;->c:Lqku;

    .line 123
    .line 124
    new-instance v2, Lqkt;

    .line 125
    .line 126
    const/16 v3, 0x81

    .line 127
    .line 128
    invoke-direct {v2, v3, p1, v0, v1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 129
    .line 130
    .line 131
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 132
    .line 133
    new-instance p0, Lqkv;

    .line 134
    .line 135
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 136
    .line 137
    .line 138
    goto :goto_0

    .line 139
    :cond_1
    const-class p0, Lhxd;

    .line 140
    .line 141
    sget-object p1, Lqku;->b:Lqku;

    .line 142
    .line 143
    new-instance v2, Lqkt;

    .line 144
    .line 145
    const/16 v3, 0x187

    .line 146
    .line 147
    invoke-direct {v2, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 148
    .line 149
    .line 150
    sget-object p0, Lqkq;->a:Lxhg;

    .line 151
    .line 152
    new-instance p0, Lqkn;

    .line 153
    .line 154
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 155
    .line 156
    .line 157
    new-array p1, v1, [Lqpc;

    .line 158
    .line 159
    sget-object v1, Lpmd;->c:Lqpc;

    .line 160
    .line 161
    aput-object v1, p1, v0

    .line 162
    .line 163
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 164
    .line 165
    .line 166
    sget-object p1, Lhwk;->a:Lomh;

    .line 167
    .line 168
    invoke-virtual {p0, p1}, Lqkn;->k(Lomh;)V

    .line 169
    .line 170
    .line 171
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 172
    .line 173
    new-instance p0, Lqkv;

    .line 174
    .line 175
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 176
    .line 177
    .line 178
    goto :goto_0

    .line 179
    :cond_2
    const-class p0, Lkiy;

    .line 180
    .line 181
    sget-object p1, Lqku;->a:Lqku;

    .line 182
    .line 183
    new-instance v2, Lqkt;

    .line 184
    .line 185
    const/16 v3, 0x197

    .line 186
    .line 187
    invoke-direct {v2, v3, p0, p0, p1}, Lqkt;-><init>(ILjava/lang/Class;Ljava/lang/Class;Lqku;)V

    .line 188
    .line 189
    .line 190
    sget-object p0, Lqkq;->a:Lxhg;

    .line 191
    .line 192
    new-instance p0, Lqkn;

    .line 193
    .line 194
    invoke-direct {p0}, Lqkn;-><init>()V

    .line 195
    .line 196
    .line 197
    new-array p1, v1, [Lqpc;

    .line 198
    .line 199
    sget-object v1, Lnfk;->b:Lnfj;

    .line 200
    .line 201
    aput-object v1, p1, v0

    .line 202
    .line 203
    invoke-virtual {p0, p1}, Lqkn;->h([Lqpc;)V

    .line 204
    .line 205
    .line 206
    new-instance p1, Lidn;

    .line 207
    .line 208
    const/16 v0, 0x13

    .line 209
    .line 210
    invoke-direct {p1, v0}, Lidn;-><init>(I)V

    .line 211
    .line 212
    .line 213
    iput-object p1, p0, Lqkn;->n:Ljava/util/function/Predicate;

    .line 214
    .line 215
    iput-object p0, v2, Lqkt;->f:Lqkn;

    .line 216
    .line 217
    new-instance p0, Lqkv;

    .line 218
    .line 219
    invoke-direct {p0, v2}, Lqkv;-><init>(Lqkt;)V

    .line 220
    .line 221
    .line 222
    :goto_0
    return-object p0
.end method
