.class public final synthetic Lgcd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Function;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:I


# direct methods
.method public synthetic constructor <init>(II)V
    .locals 0

    .line 1
    iput p2, p0, Lgcd;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput p1, p0, Lgcd;->a:I

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final synthetic andThen(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lgcd;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$andThen(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    :goto_0
    return-object p0

    .line 51
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget v0, p0, Lgcd;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    const/4 v2, 0x4

    .line 5
    const/4 v3, 0x1

    .line 6
    packed-switch v0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Labhv;

    .line 10
    .line 11
    iget p0, p0, Lgcd;->a:I

    .line 12
    .line 13
    neg-int p0, p0

    .line 14
    invoke-static {p1, v1, p0}, Lssd;->f(Labhv;II)Labhv;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0

    .line 19
    :pswitch_0
    check-cast p1, Labhv;

    .line 20
    .line 21
    iget p0, p0, Lgcd;->a:I

    .line 22
    .line 23
    invoke-static {p1, v1, p0}, Lssd;->f(Labhv;II)Labhv;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    return-object p0

    .line 28
    :pswitch_1
    check-cast p1, Lipr;

    .line 29
    .line 30
    const-string v0, "state"

    .line 31
    .line 32
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    iget p0, p0, Lgcd;->a:I

    .line 36
    .line 37
    invoke-virtual {p1, p0}, Lipr;->i(I)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :pswitch_2
    check-cast p1, Lipr;

    .line 42
    .line 43
    iget p0, p0, Lgcd;->a:I

    .line 44
    .line 45
    invoke-virtual {p1, p0}, Lipr;->d(I)V

    .line 46
    .line 47
    .line 48
    goto :goto_0

    .line 49
    :pswitch_3
    check-cast p1, Lipr;

    .line 50
    .line 51
    iget p0, p0, Lgcd;->a:I

    .line 52
    .line 53
    invoke-virtual {p1, p0}, Lipr;->i(I)V

    .line 54
    .line 55
    .line 56
    goto :goto_0

    .line 57
    :pswitch_4
    check-cast p1, Lipr;

    .line 58
    .line 59
    iget p0, p0, Lgcd;->a:I

    .line 60
    .line 61
    invoke-virtual {p1, p0}, Lipr;->d(I)V

    .line 62
    .line 63
    .line 64
    :goto_0
    move-object p0, p1

    .line 65
    return-object p0

    .line 66
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 67
    .line 68
    sget-object v0, Lgnl;->a:Lgnl;

    .line 69
    .line 70
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 71
    .line 72
    .line 73
    move-result-object v0

    .line 74
    invoke-virtual {v0}, Laawz;->O()V

    .line 75
    .line 76
    .line 77
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 78
    .line 79
    check-cast v1, Lgnl;

    .line 80
    .line 81
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    iput-object p1, v1, Lgnl;->b:Ljava/lang/String;

    .line 85
    .line 86
    invoke-virtual {v0}, Laawz;->O()V

    .line 87
    .line 88
    .line 89
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 90
    .line 91
    check-cast p1, Lgnl;

    .line 92
    .line 93
    iget p0, p0, Lgcd;->a:I

    .line 94
    .line 95
    iput p0, p1, Lgnl;->c:I

    .line 96
    .line 97
    invoke-virtual {v0}, Laawz;->O()V

    .line 98
    .line 99
    .line 100
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 101
    .line 102
    check-cast p0, Lgnl;

    .line 103
    .line 104
    invoke-static {v2}, La;->aq(I)I

    .line 105
    .line 106
    .line 107
    move-result p1

    .line 108
    iput p1, p0, Lgnl;->d:I

    .line 109
    .line 110
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    check-cast p0, Lgnl;

    .line 115
    .line 116
    return-object p0

    .line 117
    :pswitch_6
    check-cast p1, Lgaf;

    .line 118
    .line 119
    sget-object v0, Lgai;->c:Lomh;

    .line 120
    .line 121
    iget-object v0, p1, Lgaf;->o:Lybv;

    .line 122
    .line 123
    new-instance v1, Lepm;

    .line 124
    .line 125
    const/16 v2, 0x14

    .line 126
    .line 127
    invoke-direct {v1, p1, v2}, Lepm;-><init>(Ljava/lang/Object;I)V

    .line 128
    .line 129
    .line 130
    iget-object v2, p1, Lgaf;->e:Lyce;

    .line 131
    .line 132
    invoke-virtual {v0, v1, v2}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 133
    .line 134
    .line 135
    move-result-object v0

    .line 136
    iget p0, p0, Lgcd;->a:I

    .line 137
    .line 138
    new-instance v1, Ljsf;

    .line 139
    .line 140
    invoke-direct {v1, p1, p0, v3}, Ljsf;-><init>(Ljava/lang/Object;II)V

    .line 141
    .line 142
    .line 143
    invoke-virtual {v0, v1, v2}, Lybv;->w(Lwqz;Ljava/util/concurrent/Executor;)Lybv;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    goto :goto_1

    .line 148
    :pswitch_7
    check-cast p1, Lzeo;

    .line 149
    .line 150
    sget-object v0, Lzeo;->a:Lzeo;

    .line 151
    .line 152
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    iget v1, p1, Lzeo;->c:I

    .line 157
    .line 158
    iget p0, p0, Lgcd;->a:I

    .line 159
    .line 160
    add-int/2addr v1, p0

    .line 161
    invoke-virtual {v0}, Laawz;->O()V

    .line 162
    .line 163
    .line 164
    iget-object v4, v0, Laawz;->b:Laaxe;

    .line 165
    .line 166
    check-cast v4, Lzeo;

    .line 167
    .line 168
    iget v5, v4, Lzeo;->b:I

    .line 169
    .line 170
    or-int/2addr v5, v3

    .line 171
    iput v5, v4, Lzeo;->b:I

    .line 172
    .line 173
    iput v1, v4, Lzeo;->c:I

    .line 174
    .line 175
    iget v1, p1, Lzeo;->d:I

    .line 176
    .line 177
    add-int/2addr v1, p0

    .line 178
    invoke-virtual {v0}, Laawz;->O()V

    .line 179
    .line 180
    .line 181
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 182
    .line 183
    check-cast p0, Lzeo;

    .line 184
    .line 185
    iget v4, p0, Lzeo;->b:I

    .line 186
    .line 187
    or-int/lit8 v4, v4, 0x2

    .line 188
    .line 189
    iput v4, p0, Lzeo;->b:I

    .line 190
    .line 191
    iput v1, p0, Lzeo;->d:I

    .line 192
    .line 193
    iget p0, p1, Lzeo;->e:I

    .line 194
    .line 195
    invoke-static {p0}, Lxku;->O(I)I

    .line 196
    .line 197
    .line 198
    move-result p0

    .line 199
    if-eqz p0, :cond_0

    .line 200
    .line 201
    move v3, p0

    .line 202
    :cond_0
    invoke-virtual {v0}, Laawz;->O()V

    .line 203
    .line 204
    .line 205
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 206
    .line 207
    check-cast p0, Lzeo;

    .line 208
    .line 209
    add-int/lit8 v3, v3, -0x1

    .line 210
    .line 211
    iput v3, p0, Lzeo;->e:I

    .line 212
    .line 213
    iget v1, p0, Lzeo;->b:I

    .line 214
    .line 215
    or-int/2addr v1, v2

    .line 216
    iput v1, p0, Lzeo;->b:I

    .line 217
    .line 218
    iget-object p0, p1, Lzeo;->f:Ljava/lang/String;

    .line 219
    .line 220
    invoke-virtual {v0}, Laawz;->O()V

    .line 221
    .line 222
    .line 223
    iget-object p1, v0, Laawz;->b:Laaxe;

    .line 224
    .line 225
    check-cast p1, Lzeo;

    .line 226
    .line 227
    invoke-static {p0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    iget v1, p1, Lzeo;->b:I

    .line 231
    .line 232
    or-int/lit8 v1, v1, 0x8

    .line 233
    .line 234
    iput v1, p1, Lzeo;->b:I

    .line 235
    .line 236
    iput-object p0, p1, Lzeo;->f:Ljava/lang/String;

    .line 237
    .line 238
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    check-cast p0, Lzeo;

    .line 243
    .line 244
    :goto_1
    return-object p0

    .line 245
    :pswitch_data_0
    .packed-switch 0x0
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

.method public final synthetic compose(Ljava/util/function/Function;)Ljava/util/function/Function;
    .locals 1

    .line 1
    iget v0, p0, Lgcd;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    goto :goto_0

    .line 11
    :pswitch_0
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    goto :goto_0

    .line 16
    :pswitch_1
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    goto :goto_0

    .line 21
    :pswitch_2
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    goto :goto_0

    .line 26
    :pswitch_3
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    goto :goto_0

    .line 31
    :pswitch_4
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    goto :goto_0

    .line 36
    :pswitch_5
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    goto :goto_0

    .line 41
    :pswitch_6
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    goto :goto_0

    .line 46
    :pswitch_7
    invoke-static {p0, p1}, Lj$/util/function/Function$-CC;->$default$compose(Ljava/util/function/Function;Ljava/util/function/Function;)Ljava/util/function/Function;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    :goto_0
    return-object p0

    .line 51
    :pswitch_data_0
    .packed-switch 0x0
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
