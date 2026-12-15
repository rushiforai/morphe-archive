.class public final synthetic Lzsd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxx;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;

.field public final synthetic b:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p3, p0, Lzsd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lzsd;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Lzsd;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public synthetic constructor <init>(Lzsh;Ljava/lang/String;I)V
    .locals 0

    .line 11
    iput p3, p0, Lzsd;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lzsd;->a:Ljava/lang/Object;

    iput-object p2, p0, Lzsd;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lzsd;->$cid:I

    .line 2
    .line 3
    const-string v1, "e1"

    .line 4
    .line 5
    const-string v2, "s1"

    .line 6
    .line 7
    const/4 v3, 0x1

    .line 8
    if-eqz v0, :cond_5

    .line 9
    .line 10
    const-string v4, "e2"

    .line 11
    .line 12
    const-string v5, "<unused var>"

    .line 13
    .line 14
    if-eq v0, v3, :cond_4

    .line 15
    .line 16
    const/4 v3, 0x2

    .line 17
    if-eq v0, v3, :cond_2

    .line 18
    .line 19
    const/4 v3, 0x3

    .line 20
    if-eq v0, v3, :cond_1

    .line 21
    .line 22
    const/4 v4, 0x4

    .line 23
    if-eq v0, v4, :cond_0

    .line 24
    .line 25
    check-cast p1, Ljava/lang/Throwable;

    .line 26
    .line 27
    check-cast p3, Lacwc;

    .line 28
    .line 29
    iget-object p1, p0, Lzsd;->a:Ljava/lang/Object;

    .line 30
    .line 31
    iget-object p0, p0, Lzsd;->b:Ljava/lang/Object;

    .line 32
    .line 33
    invoke-static {p0, p1, p3}, Lzzd;->c(Lacxs;Ljava/lang/Object;Lacwc;)V

    .line 34
    .line 35
    .line 36
    sget-object p0, Lactx;->a:Lactx;

    .line 37
    .line 38
    return-object p0

    .line 39
    :cond_0
    check-cast p1, Lactk;

    .line 40
    .line 41
    check-cast p2, Lzsl;

    .line 42
    .line 43
    check-cast p3, Lzsl;

    .line 44
    .line 45
    const-string v0, "v1"

    .line 46
    .line 47
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-static {p2, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 51
    .line 52
    .line 53
    invoke-static {p3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 54
    .line 55
    .line 56
    iget-object v0, p0, Lzsd;->a:Ljava/lang/Object;

    .line 57
    .line 58
    check-cast v0, Lzso;

    .line 59
    .line 60
    iget-object v0, v0, Lzso;->a:Lzsh;

    .line 61
    .line 62
    iget-object p0, p0, Lzsd;->b:Ljava/lang/Object;

    .line 63
    .line 64
    check-cast p0, Ljava/lang/String;

    .line 65
    .line 66
    invoke-virtual {v0, p0, p3}, Lzsh;->b(Ljava/lang/String;Lzsl;)Lzvx;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    new-instance p3, Lzsd;

    .line 71
    .line 72
    invoke-direct {p3, p1, p2, v3}, Lzsd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 73
    .line 74
    .line 75
    invoke-static {p0, p3}, Lzsi;->i(Lzvx;Lacxx;)Lzvx;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    return-object p0

    .line 80
    :cond_1
    check-cast p2, Lzsl;

    .line 81
    .line 82
    check-cast p3, Lzsl;

    .line 83
    .line 84
    invoke-static {p2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 85
    .line 86
    .line 87
    invoke-static {p3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    iget-object p2, p0, Lzsd;->b:Ljava/lang/Object;

    .line 91
    .line 92
    new-instance v0, Lzsg;

    .line 93
    .line 94
    new-instance v1, Lactp;

    .line 95
    .line 96
    check-cast p2, Lactk;

    .line 97
    .line 98
    iget-object v2, p2, Lactk;->b:Ljava/lang/Object;

    .line 99
    .line 100
    iget-object p2, p2, Lactk;->a:Ljava/lang/Object;

    .line 101
    .line 102
    invoke-direct {v1, p2, v2, p1}, Lactp;-><init>(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 103
    .line 104
    .line 105
    iget-object p0, p0, Lzsd;->a:Ljava/lang/Object;

    .line 106
    .line 107
    check-cast p0, Lzsl;

    .line 108
    .line 109
    invoke-direct {v0, v1, p0, p3}, Lzsg;-><init>(Ljava/lang/Object;Lzsl;Lzsl;)V

    .line 110
    .line 111
    .line 112
    move-object p0, v0

    .line 113
    goto :goto_0

    .line 114
    :cond_2
    check-cast p2, Lzsl;

    .line 115
    .line 116
    check-cast p3, Lzsl;

    .line 117
    .line 118
    const-string v0, "start"

    .line 119
    .line 120
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    const-string v0, "end"

    .line 124
    .line 125
    invoke-static {p3, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 126
    .line 127
    .line 128
    iget-object v0, p0, Lzsd;->a:Ljava/lang/Object;

    .line 129
    .line 130
    :try_start_0
    new-instance v1, Lzsg;

    .line 131
    .line 132
    move-object v2, v0

    .line 133
    check-cast v2, Lzsn;

    .line 134
    .line 135
    iget-object v2, v2, Lzsn;->a:Lacxs;

    .line 136
    .line 137
    invoke-interface {v2, p1}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 138
    .line 139
    .line 140
    move-result-object p1

    .line 141
    invoke-direct {v1, p1, p2, p3}, Lzsg;-><init>(Ljava/lang/Object;Lzsl;Lzsl;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 142
    .line 143
    .line 144
    move-object p0, v1

    .line 145
    goto :goto_0

    .line 146
    :catch_0
    move-exception p1

    .line 147
    iget-object p0, p0, Lzsd;->b:Ljava/lang/Object;

    .line 148
    .line 149
    invoke-virtual {p1}, Ljava/lang/Exception;->getMessage()Ljava/lang/String;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    if-nez p1, :cond_3

    .line 154
    .line 155
    const-string p1, "Exception while parsing"

    .line 156
    .line 157
    :cond_3
    check-cast p0, Ljava/lang/String;

    .line 158
    .line 159
    check-cast v0, Lzsh;

    .line 160
    .line 161
    invoke-static {v0, p1, p0, p2}, Lzvx;->g(Lzsh;Ljava/lang/String;Ljava/lang/String;Lzsl;)Lzsf;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    invoke-virtual {p0, v0}, Lzsf;->a(Lzsh;)Lzsf;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    goto :goto_0

    .line 170
    :cond_4
    check-cast p2, Lzsl;

    .line 171
    .line 172
    check-cast p3, Lzsl;

    .line 173
    .line 174
    invoke-static {p2, v5}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 175
    .line 176
    .line 177
    invoke-static {p3, v4}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    new-instance p2, Lzsg;

    .line 181
    .line 182
    new-instance v0, Lactk;

    .line 183
    .line 184
    iget-object v1, p0, Lzsd;->b:Ljava/lang/Object;

    .line 185
    .line 186
    invoke-direct {v0, v1, p1}, Lactk;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 187
    .line 188
    .line 189
    iget-object p0, p0, Lzsd;->a:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast p0, Lzsl;

    .line 192
    .line 193
    invoke-direct {p2, v0, p0, p3}, Lzsg;-><init>(Ljava/lang/Object;Lzsl;Lzsl;)V

    .line 194
    .line 195
    .line 196
    move-object p0, p2

    .line 197
    goto :goto_0

    .line 198
    :cond_5
    check-cast p2, Lzsl;

    .line 199
    .line 200
    check-cast p3, Lzsl;

    .line 201
    .line 202
    invoke-static {p2, v2}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 203
    .line 204
    .line 205
    invoke-static {p3, v1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 206
    .line 207
    .line 208
    iget-object v0, p0, Lzsd;->a:Ljava/lang/Object;

    .line 209
    .line 210
    check-cast v0, Lzse;

    .line 211
    .line 212
    iget-object v0, v0, Lzse;->a:Lzsh;

    .line 213
    .line 214
    iget-object p0, p0, Lzsd;->b:Ljava/lang/Object;

    .line 215
    .line 216
    check-cast p0, Ljava/lang/String;

    .line 217
    .line 218
    invoke-virtual {v0, p0, p3}, Lzsh;->b(Ljava/lang/String;Lzsl;)Lzvx;

    .line 219
    .line 220
    .line 221
    move-result-object p0

    .line 222
    new-instance p3, Lzsd;

    .line 223
    .line 224
    invoke-direct {p3, p1, p2, v3}, Lzsd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 225
    .line 226
    .line 227
    invoke-static {p0, p3}, Lzsi;->i(Lzvx;Lacxx;)Lzvx;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    :goto_0
    return-object p0
.end method
