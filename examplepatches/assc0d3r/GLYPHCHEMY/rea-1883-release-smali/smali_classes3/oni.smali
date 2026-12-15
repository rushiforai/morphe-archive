.class public final synthetic Loni;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Loni;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Loni;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 5

    .line 1
    iget v0, p0, Loni;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    const/4 v2, 0x0

    .line 5
    packed-switch v0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    check-cast p1, Ljava/util/zip/ZipEntry;

    .line 9
    .line 10
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 11
    .line 12
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    new-instance v0, Ltmu;

    .line 17
    .line 18
    const/4 v1, 0x3

    .line 19
    invoke-direct {v0, p1, v1}, Ltmu;-><init>(Ljava/lang/Object;I)V

    .line 20
    .line 21
    .line 22
    invoke-interface {p0, v0}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 23
    .line 24
    .line 25
    move-result v1

    .line 26
    return v1

    .line 27
    :pswitch_0
    check-cast p1, Ltxu;

    .line 28
    .line 29
    sget v0, Ludb;->b:I

    .line 30
    .line 31
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 32
    .line 33
    check-cast p0, Ltxu;

    .line 34
    .line 35
    iget-object v0, p0, Ltxu;->c:Ltxx;

    .line 36
    .line 37
    if-nez v0, :cond_0

    .line 38
    .line 39
    sget-object v0, Ltxx;->a:Ltxx;

    .line 40
    .line 41
    :cond_0
    iget-object v3, p1, Ltxu;->c:Ltxx;

    .line 42
    .line 43
    if-nez v3, :cond_1

    .line 44
    .line 45
    sget-object v3, Ltxx;->a:Ltxx;

    .line 46
    .line 47
    :cond_1
    invoke-virtual {v0, v3}, Laaxe;->equals(Ljava/lang/Object;)Z

    .line 48
    .line 49
    .line 50
    move-result v0

    .line 51
    if-eqz v0, :cond_3

    .line 52
    .line 53
    iget v0, p0, Ltxu;->f:I

    .line 54
    .line 55
    iget v3, p1, Ltxu;->f:I

    .line 56
    .line 57
    if-ne v0, v3, :cond_3

    .line 58
    .line 59
    iget-wide v3, p0, Ltxu;->d:J

    .line 60
    .line 61
    iget-wide p0, p1, Ltxu;->d:J

    .line 62
    .line 63
    cmp-long p0, v3, p0

    .line 64
    .line 65
    if-nez p0, :cond_3

    .line 66
    .line 67
    return v1

    .line 68
    :pswitch_1
    check-cast p1, Ljava/util/Map$Entry;

    .line 69
    .line 70
    invoke-interface {p1}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p1

    .line 74
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 75
    .line 76
    check-cast p0, Ljava/lang/String;

    .line 77
    .line 78
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result p0

    .line 82
    if-nez p0, :cond_3

    .line 83
    .line 84
    return v1

    .line 85
    :pswitch_2
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 86
    .line 87
    check-cast p0, Ljava/lang/Class;

    .line 88
    .line 89
    invoke-virtual {p0, p1}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    move-result v1

    .line 93
    return v1

    .line 94
    :pswitch_3
    check-cast p1, Lreq;

    .line 95
    .line 96
    iget-object p1, p1, Lreq;->a:Ljava/lang/Object;

    .line 97
    .line 98
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 99
    .line 100
    invoke-virtual {p1, p0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    return v1

    .line 105
    :pswitch_4
    check-cast p1, Lskw;

    .line 106
    .line 107
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 108
    .line 109
    check-cast p0, Lpiq;

    .line 110
    .line 111
    const/4 v0, 0x0

    .line 112
    invoke-virtual {p0, p1, v0}, Lpiq;->ak(Lskw;Ljava/lang/String;)Z

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    if-nez p0, :cond_3

    .line 117
    .line 118
    return v1

    .line 119
    :pswitch_5
    check-cast p1, Lpho;

    .line 120
    .line 121
    sget-object v0, Lpiq;->a:Lxhg;

    .line 122
    .line 123
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 124
    .line 125
    invoke-interface {p0, p1}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result p0

    .line 129
    if-nez p0, :cond_3

    .line 130
    .line 131
    goto :goto_1

    .line 132
    :pswitch_6
    check-cast p1, Lpix;

    .line 133
    .line 134
    sget-object v0, Lpiq;->a:Lxhg;

    .line 135
    .line 136
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 137
    .line 138
    check-cast p0, Lwyx;

    .line 139
    .line 140
    invoke-virtual {p0, p1}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-nez p0, :cond_3

    .line 145
    .line 146
    goto :goto_1

    .line 147
    :pswitch_7
    check-cast p1, Lpho;

    .line 148
    .line 149
    sget-object v0, Lpiq;->a:Lxhg;

    .line 150
    .line 151
    invoke-static {p1}, Lpix;->a(Lpho;)Lpix;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 156
    .line 157
    invoke-interface {p0, p1}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 158
    .line 159
    .line 160
    move-result p0

    .line 161
    if-nez p0, :cond_3

    .line 162
    .line 163
    goto :goto_1

    .line 164
    :pswitch_8
    check-cast p1, Lskw;

    .line 165
    .line 166
    sget-object v0, Lpiq;->a:Lxhg;

    .line 167
    .line 168
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 169
    .line 170
    check-cast p0, Lxaf;

    .line 171
    .line 172
    invoke-virtual {p0, p1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 173
    .line 174
    .line 175
    move-result p0

    .line 176
    if-nez p0, :cond_3

    .line 177
    .line 178
    goto :goto_1

    .line 179
    :pswitch_9
    check-cast p1, Ljava/lang/Integer;

    .line 180
    .line 181
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 182
    .line 183
    check-cast p0, Lj$/util/Optional;

    .line 184
    .line 185
    invoke-virtual {p0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Lzzx;

    .line 190
    .line 191
    iget-object p0, p0, Lzzx;->b:Ljava/lang/Object;

    .line 192
    .line 193
    check-cast p0, Lwyx;

    .line 194
    .line 195
    invoke-virtual {p0, p1}, Lwyx;->contains(Ljava/lang/Object;)Z

    .line 196
    .line 197
    .line 198
    move-result v1

    .line 199
    goto :goto_1

    .line 200
    :pswitch_a
    check-cast p1, Lomh;

    .line 201
    .line 202
    const-string v0, "flag"

    .line 203
    .line 204
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 205
    .line 206
    .line 207
    iget-object p0, p0, Loni;->a:Ljava/lang/Object;

    .line 208
    .line 209
    instance-of v0, p0, Ljava/util/Collection;

    .line 210
    .line 211
    if-eqz v0, :cond_2

    .line 212
    .line 213
    invoke-interface {p0}, Ljava/util/Collection;->isEmpty()Z

    .line 214
    .line 215
    .line 216
    move-result v0

    .line 217
    if-nez v0, :cond_3

    .line 218
    .line 219
    :cond_2
    invoke-interface {p0}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 224
    .line 225
    .line 226
    move-result v0

    .line 227
    if-eqz v0, :cond_3

    .line 228
    .line 229
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object v0

    .line 233
    check-cast v0, Laday;

    .line 234
    .line 235
    invoke-interface {p1}, Lomh;->h()Ljava/lang/String;

    .line 236
    .line 237
    .line 238
    move-result-object v3

    .line 239
    const-string v4, "getName(...)"

    .line 240
    .line 241
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 242
    .line 243
    .line 244
    invoke-virtual {v0, v3}, Laday;->d(Ljava/lang/CharSequence;)Z

    .line 245
    .line 246
    .line 247
    move-result v0

    .line 248
    if-nez v0, :cond_4

    .line 249
    .line 250
    goto :goto_0

    .line 251
    :cond_3
    move v1, v2

    .line 252
    :cond_4
    :goto_1
    return v1

    .line 253
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_a
        :pswitch_9
        :pswitch_8
        :pswitch_7
        :pswitch_6
        :pswitch_5
        :pswitch_4
        :pswitch_3
        :pswitch_2
        :pswitch_1
        :pswitch_0
    .end packed-switch
.end method
