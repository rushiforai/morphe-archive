.class public final synthetic Lqbv;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lqbv;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    iget p0, p0, Lqbv;->$cid:I

    .line 2
    .line 3
    const-string v0, ""

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    const/4 v2, 0x0

    .line 7
    packed-switch p0, :pswitch_data_0

    .line 8
    .line 9
    .line 10
    check-cast p1, Lzcs;

    .line 11
    .line 12
    iget-object p0, p1, Lzcs;->c:Laawg;

    .line 13
    .line 14
    return-object p0

    .line 15
    :pswitch_0
    check-cast p1, Lzcs;

    .line 16
    .line 17
    iget-object p0, p1, Lzcs;->c:Laawg;

    .line 18
    .line 19
    return-object p0

    .line 20
    :pswitch_1
    check-cast p1, Lscn;

    .line 21
    .line 22
    sget-object p0, Lrye;->a:Lxhg;

    .line 23
    .line 24
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 25
    .line 26
    .line 27
    const/4 p0, 0x0

    .line 28
    return-object p0

    .line 29
    :pswitch_2
    check-cast p1, Lqnx;

    .line 30
    .line 31
    sget-object p0, Lxed;->a:Lwyx;

    .line 32
    .line 33
    new-instance v0, Lrqa;

    .line 34
    .line 35
    invoke-direct {v0, p0, p1}, Lrqa;-><init>(Lwyx;Lqnx;)V

    .line 36
    .line 37
    .line 38
    move-object p0, v0

    .line 39
    return-object p0

    .line 40
    :pswitch_3
    check-cast p1, Lqnx;

    .line 41
    .line 42
    new-instance p0, Lrpz;

    .line 43
    .line 44
    invoke-direct {p0, v1}, Lrpz;-><init>(I)V

    .line 45
    .line 46
    .line 47
    new-instance v0, Lqbv;

    .line 48
    .line 49
    const/16 v1, 0xc

    .line 50
    .line 51
    invoke-direct {v0, v1}, Lqbv;-><init>(I)V

    .line 52
    .line 53
    .line 54
    invoke-static {p1, p0, v0}, Lpjh;->ck(Lqnx;Lqnj;Lwqz;)Lqnk;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    check-cast p0, Lrpa;

    .line 59
    .line 60
    invoke-static {p0}, Lpjh;->cl(Lqnk;)Z

    .line 61
    .line 62
    .line 63
    move-result p1

    .line 64
    if-nez p1, :cond_1

    .line 65
    .line 66
    new-instance p1, Lqnl;

    .line 67
    .line 68
    invoke-direct {p1, p0}, Lqnl;-><init>(Lqnk;)V

    .line 69
    .line 70
    .line 71
    throw p1

    .line 72
    :pswitch_4
    check-cast p1, Lqnx;

    .line 73
    .line 74
    new-instance p0, Lrpz;

    .line 75
    .line 76
    invoke-direct {p0, v2}, Lrpz;-><init>(I)V

    .line 77
    .line 78
    .line 79
    new-instance v0, Lqbv;

    .line 80
    .line 81
    const/16 v1, 0x11

    .line 82
    .line 83
    invoke-direct {v0, v1}, Lqbv;-><init>(I)V

    .line 84
    .line 85
    .line 86
    invoke-static {p1, p0, v0}, Lpjh;->ck(Lqnx;Lqnj;Lwqz;)Lqnk;

    .line 87
    .line 88
    .line 89
    move-result-object p0

    .line 90
    check-cast p0, Lrqa;

    .line 91
    .line 92
    invoke-static {p0}, Lpjh;->cl(Lqnk;)Z

    .line 93
    .line 94
    .line 95
    move-result p1

    .line 96
    if-eqz p1, :cond_0

    .line 97
    .line 98
    iget-object p0, p0, Lrqa;->a:Lwyx;

    .line 99
    .line 100
    return-object p0

    .line 101
    :cond_0
    new-instance p1, Lqnl;

    .line 102
    .line 103
    invoke-direct {p1, p0}, Lqnl;-><init>(Lqnk;)V

    .line 104
    .line 105
    .line 106
    throw p1

    .line 107
    :pswitch_5
    check-cast p1, Lrpk;

    .line 108
    .line 109
    sget-object p0, Lrpk;->a:Lrpk;

    .line 110
    .line 111
    iget-object p0, p1, Lrpk;->g:Ljava/lang/String;

    .line 112
    .line 113
    goto :goto_0

    .line 114
    :pswitch_6
    check-cast p1, Lqnx;

    .line 115
    .line 116
    new-instance p0, Lrph;

    .line 117
    .line 118
    sget-object v1, Lxed;->a:Lwyx;

    .line 119
    .line 120
    invoke-direct {p0, v0, v1, p1}, Lrph;-><init>(Ljava/lang/String;Lwyx;Lqnx;)V

    .line 121
    .line 122
    .line 123
    goto :goto_0

    .line 124
    :pswitch_7
    check-cast p1, Lqnx;

    .line 125
    .line 126
    sget-object p0, Lxed;->a:Lwyx;

    .line 127
    .line 128
    invoke-static {v0, p0, p1}, Lrpa;->r(Ljava/lang/String;Lwyx;Lqnx;)Lrpa;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    goto :goto_0

    .line 133
    :pswitch_8
    check-cast p1, Lrhn;

    .line 134
    .line 135
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 136
    .line 137
    goto :goto_0

    .line 138
    :pswitch_9
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 139
    .line 140
    .line 141
    move-result-object p0

    .line 142
    goto :goto_0

    .line 143
    :pswitch_a
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    goto :goto_0

    .line 148
    :pswitch_b
    check-cast p1, Landroid/view/View;

    .line 149
    .line 150
    new-instance p0, Lrez;

    .line 151
    .line 152
    new-instance v0, Ljst;

    .line 153
    .line 154
    const/4 v1, 0x7

    .line 155
    invoke-direct {v0, v1}, Ljst;-><init>(I)V

    .line 156
    .line 157
    .line 158
    invoke-direct {p0, p1, v0, v2, v2}, Lrez;-><init>(Landroid/view/View;Ljava/util/function/BiConsumer;ZZ)V

    .line 159
    .line 160
    .line 161
    goto :goto_0

    .line 162
    :pswitch_c
    check-cast p1, Lreq;

    .line 163
    .line 164
    iget-object p0, p1, Lreq;->a:Ljava/lang/Object;

    .line 165
    .line 166
    goto :goto_0

    .line 167
    :pswitch_d
    check-cast p1, Lreq;

    .line 168
    .line 169
    iget-object p0, p1, Lreq;->a:Ljava/lang/Object;

    .line 170
    .line 171
    goto :goto_0

    .line 172
    :pswitch_e
    check-cast p1, Laalq;

    .line 173
    .line 174
    new-instance p0, Lrea;

    .line 175
    .line 176
    invoke-direct {p0, p1}, Lrea;-><init>(Laalq;)V

    .line 177
    .line 178
    .line 179
    goto :goto_0

    .line 180
    :pswitch_f
    check-cast p1, Labbk;

    .line 181
    .line 182
    new-instance p0, Lcom/google/research/scam/android/Partitioner;

    .line 183
    .line 184
    invoke-direct {p0, p1}, Lcom/google/research/scam/android/Partitioner;-><init>(Labbk;)V

    .line 185
    .line 186
    .line 187
    new-instance v0, Lcom/google/research/scam/android/Scorer;

    .line 188
    .line 189
    invoke-direct {v0, p1}, Lcom/google/research/scam/android/Scorer;-><init>(Labbk;)V

    .line 190
    .line 191
    .line 192
    new-instance p1, Lqrv;

    .line 193
    .line 194
    invoke-direct {p1, v0, p0}, Lqrv;-><init>(Lcom/google/research/scam/android/Scorer;Lcom/google/research/scam/android/Partitioner;)V

    .line 195
    .line 196
    .line 197
    move-object p0, p1

    .line 198
    goto :goto_0

    .line 199
    :pswitch_10
    check-cast p1, Lwze;

    .line 200
    .line 201
    invoke-virtual {p1}, Lwze;->d()Lwyn;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    invoke-virtual {p0}, Lwyn;->g()Lwyx;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    goto :goto_0

    .line 210
    :pswitch_11
    check-cast p1, Lskw;

    .line 211
    .line 212
    iget-object p0, p1, Lskw;->n:Ljava/lang/String;

    .line 213
    .line 214
    goto :goto_0

    .line 215
    :pswitch_12
    check-cast p1, Ljava/lang/Void;

    .line 216
    .line 217
    sget-object p0, Lqbo;->a:Lxhg;

    .line 218
    .line 219
    sget-object p0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 220
    .line 221
    goto :goto_0

    .line 222
    :pswitch_13
    check-cast p1, Ljava/lang/Void;

    .line 223
    .line 224
    new-instance p0, Lcvw;

    .line 225
    .line 226
    invoke-direct {p0}, Lcvw;-><init>()V

    .line 227
    .line 228
    .line 229
    :cond_1
    :goto_0
    return-object p0

    .line 230
    nop

    .line 231
    :pswitch_data_0
    .packed-switch 0x0
        :pswitch_13
        :pswitch_12
        :pswitch_11
        :pswitch_10
        :pswitch_f
        :pswitch_e
        :pswitch_d
        :pswitch_c
        :pswitch_b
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
