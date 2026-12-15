.class public final Lacm;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:Ljava/lang/Object;

.field b:Ljava/lang/Object;

.field c:I

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Laalt;Lacvx;I)V
    .locals 0

    .line 1
    iput p3, p0, Lacm;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lacm;->d:Ljava/lang/Object;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lwk;Lacvx;I)V
    .locals 0

    .line 10
    iput p3, p0, Lacm;->$cid:I

    iput-object p1, p0, Lacm;->d:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget v0, p0, Lacm;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p1, Ladci;

    .line 6
    .line 7
    check-cast p2, Lacvx;

    .line 8
    .line 9
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    sget-object p1, Lactx;->a:Lactx;

    .line 14
    .line 15
    check-cast p0, Lacm;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Lacm;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    check-cast p1, Ladci;

    .line 23
    .line 24
    check-cast p2, Lacvx;

    .line 25
    .line 26
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    sget-object p1, Lactx;->a:Lactx;

    .line 31
    .line 32
    check-cast p0, Lacm;

    .line 33
    .line 34
    invoke-virtual {p0, p1}, Lacm;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lacm;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x1

    .line 5
    if-eqz v0, :cond_3

    .line 6
    .line 7
    sget-object v0, Lacwf;->a:Lacwf;

    .line 8
    .line 9
    iget v3, p0, Lacm;->c:I

    .line 10
    .line 11
    if-eqz v3, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Lacm;->b:Ljava/lang/Object;

    .line 14
    .line 15
    iget-object p0, p0, Lacm;->a:Ljava/lang/Object;

    .line 16
    .line 17
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 18
    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 22
    .line 23
    .line 24
    iget-object p1, p0, Lacm;->d:Ljava/lang/Object;

    .line 25
    .line 26
    move-object v3, p1

    .line 27
    check-cast v3, Lwk;

    .line 28
    .line 29
    iget-object v3, v3, Lwk;->e:Ladno;

    .line 30
    .line 31
    iput-object v3, p0, Lacm;->a:Ljava/lang/Object;

    .line 32
    .line 33
    iput-object p1, p0, Lacm;->b:Ljava/lang/Object;

    .line 34
    .line 35
    iput v2, p0, Lacm;->c:I

    .line 36
    .line 37
    invoke-virtual {v3, p0}, Ladno;->b(Lacvx;)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    if-eq p0, v0, :cond_9

    .line 42
    .line 43
    move-object v0, p1

    .line 44
    move-object p0, v3

    .line 45
    :goto_0
    :try_start_0
    move-object p1, v0

    .line 46
    check-cast p1, Lwk;

    .line 47
    .line 48
    iget-object p1, p1, Lwk;->d:Ljava/util/LinkedList;

    .line 49
    .line 50
    invoke-interface {p1}, Ljava/util/Collection;->isEmpty()Z

    .line 51
    .line 52
    .line 53
    move-result v2

    .line 54
    if-nez v2, :cond_2

    .line 55
    .line 56
    invoke-virtual {p1}, Ljava/util/LinkedList;->poll()Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object p1

    .line 60
    check-cast p1, Lwe;

    .line 61
    .line 62
    if-eqz p1, :cond_1

    .line 63
    .line 64
    iget-object p1, p1, Lwe;->d:Ladby;

    .line 65
    .line 66
    new-instance v2, Lamf;

    .line 67
    .line 68
    const-string v3, "Capture request is cancelled due to a reset"

    .line 69
    .line 70
    const/4 v4, 0x3

    .line 71
    invoke-direct {v2, v4, v3, v1}, Lamf;-><init>(ILjava/lang/String;Ljava/lang/Throwable;)V

    .line 72
    .line 73
    .line 74
    invoke-virtual {p1, v2}, Ladby;->c(Ljava/lang/Throwable;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 75
    .line 76
    .line 77
    :cond_1
    goto :goto_0

    .line 78
    :cond_2
    check-cast p0, Ladno;

    .line 79
    .line 80
    invoke-virtual {p0}, Ladno;->d()V

    .line 81
    .line 82
    .line 83
    sget-object v0, Lactx;->a:Lactx;

    .line 84
    .line 85
    return-object v0

    .line 86
    :catchall_0
    move-exception p1

    .line 87
    check-cast p0, Ladno;

    .line 88
    .line 89
    invoke-virtual {p0}, Ladno;->d()V

    .line 90
    .line 91
    .line 92
    throw p1

    .line 93
    :cond_3
    sget-object v0, Lacwf;->a:Lacwf;

    .line 94
    .line 95
    iget v3, p0, Lacm;->c:I

    .line 96
    .line 97
    if-eqz v3, :cond_5

    .line 98
    .line 99
    if-eq v3, v2, :cond_4

    .line 100
    .line 101
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 102
    .line 103
    .line 104
    goto/16 :goto_3

    .line 105
    .line 106
    :cond_4
    iget-object v3, p0, Lacm;->b:Ljava/lang/Object;

    .line 107
    .line 108
    iget-object v4, p0, Lacm;->a:Ljava/lang/Object;

    .line 109
    .line 110
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    goto :goto_2

    .line 114
    :cond_5
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 115
    .line 116
    .line 117
    iget-object p1, p0, Lacm;->d:Ljava/lang/Object;

    .line 118
    .line 119
    move-object v3, p1

    .line 120
    check-cast v3, Laalt;

    .line 121
    .line 122
    iget-object v3, v3, Laalt;->a:Ljava/lang/Object;

    .line 123
    .line 124
    monitor-enter v3

    .line 125
    :try_start_1
    check-cast p1, Laalt;

    .line 126
    .line 127
    iget-object p1, p1, Laalt;->c:Ljava/lang/Object;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 128
    .line 129
    monitor-exit v3

    .line 130
    invoke-interface {p1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 131
    .line 132
    .line 133
    move-result-object p1

    .line 134
    move-object v4, p1

    .line 135
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 136
    .line 137
    .line 138
    move-result p1

    .line 139
    if-eqz p1, :cond_7

    .line 140
    .line 141
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 142
    .line 143
    .line 144
    move-result-object p1

    .line 145
    move-object v3, p1

    .line 146
    check-cast v3, Lyw;

    .line 147
    .line 148
    invoke-static {v3}, Ljava/util/Objects;->toString(Ljava/lang/Object;)Ljava/lang/String;

    .line 149
    .line 150
    .line 151
    iput-object v4, p0, Lacm;->a:Ljava/lang/Object;

    .line 152
    .line 153
    iput-object v3, p0, Lacm;->b:Ljava/lang/Object;

    .line 154
    .line 155
    iput v2, p0, Lacm;->c:I

    .line 156
    .line 157
    invoke-interface {v3, p0}, Lyw;->a(Lacvx;)Ljava/lang/Object;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    if-eq p1, v0, :cond_9

    .line 162
    .line 163
    :goto_2
    check-cast p1, Ljava/lang/Boolean;

    .line 164
    .line 165
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 166
    .line 167
    .line 168
    move-result p1

    .line 169
    if-nez p1, :cond_6

    .line 170
    .line 171
    const/16 p1, 0x21

    .line 172
    .line 173
    const-string v5, "Failed to await closure from "

    .line 174
    .line 175
    invoke-static {p1, v3, v5}, La;->ck(BLjava/lang/Object;Ljava/lang/String;)Ljava/lang/String;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    const-string v3, "CXCP"

    .line 180
    .line 181
    invoke-static {v3, p1}, Landroid/util/Log;->w(Ljava/lang/String;Ljava/lang/String;)I

    .line 182
    .line 183
    .line 184
    :cond_6
    goto :goto_1

    .line 185
    :cond_7
    iget-object p1, p0, Lacm;->d:Ljava/lang/Object;

    .line 186
    .line 187
    check-cast p1, Laalt;

    .line 188
    .line 189
    iget-object p1, p1, Laalt;->f:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast p1, Laee;

    .line 192
    .line 193
    iget-object v2, p1, Laee;->b:Lafu;

    .line 194
    .line 195
    iget-object v2, v2, Lafu;->a:Laeu;

    .line 196
    .line 197
    iget-object v2, v2, Laeu;->c:Ladby;

    .line 198
    .line 199
    sget-object v3, Lactx;->a:Lactx;

    .line 200
    .line 201
    invoke-virtual {v2, v3}, Ladef;->S(Ljava/lang/Object;)Z

    .line 202
    .line 203
    .line 204
    new-instance v2, Lafp;

    .line 205
    .line 206
    invoke-direct {v2}, Lafp;-><init>()V

    .line 207
    .line 208
    .line 209
    iget-object p1, p1, Laee;->c:Lagb;

    .line 210
    .line 211
    invoke-virtual {p1, v2}, Lagb;->h(Ljava/lang/Object;)Z

    .line 212
    .line 213
    .line 214
    move-result p1

    .line 215
    if-nez p1, :cond_8

    .line 216
    .line 217
    const-string p1, "CXCP"

    .line 218
    .line 219
    const-string v4, "Camera close all request failed!"

    .line 220
    .line 221
    invoke-static {p1, v4}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 222
    .line 223
    .line 224
    iget-object p1, v2, Lafp;->a:Ladby;

    .line 225
    .line 226
    invoke-virtual {p1, v3}, Ladef;->S(Ljava/lang/Object;)Z

    .line 227
    .line 228
    .line 229
    :cond_8
    iget-object p1, v2, Lafp;->a:Ladby;

    .line 230
    .line 231
    iput-object v1, p0, Lacm;->a:Ljava/lang/Object;

    .line 232
    .line 233
    iput-object v1, p0, Lacm;->b:Ljava/lang/Object;

    .line 234
    .line 235
    const/4 v1, 0x2

    .line 236
    iput v1, p0, Lacm;->c:I

    .line 237
    .line 238
    invoke-virtual {p1, p0}, Ladef;->C(Lacvx;)Ljava/lang/Object;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    if-eq p0, v0, :cond_9

    .line 243
    .line 244
    :goto_3
    sget-object v0, Lactx;->a:Lactx;

    .line 245
    .line 246
    :cond_9
    return-object v0

    .line 247
    :catchall_1
    move-exception p0

    .line 248
    monitor-exit v3

    .line 249
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    iget p1, p0, Lacm;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lacm;->d:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    new-instance p1, Lacm;

    .line 8
    .line 9
    check-cast p0, Lwk;

    .line 10
    .line 11
    const/4 v0, 0x1

    .line 12
    invoke-direct {p1, p0, p2, v0}, Lacm;-><init>(Lwk;Lacvx;I)V

    .line 13
    .line 14
    .line 15
    goto :goto_0

    .line 16
    :cond_0
    new-instance p1, Lacm;

    .line 17
    .line 18
    check-cast p0, Laalt;

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    invoke-direct {p1, p0, p2, v0}, Lacm;-><init>(Laalt;Lacvx;I)V

    .line 22
    .line 23
    .line 24
    :goto_0
    return-object p1
.end method
