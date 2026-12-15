.class public final synthetic Ltyp;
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
    iput p1, p0, Ltyp;->$cid:I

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
    .locals 4

    .line 1
    iget p0, p0, Ltyp;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, -0x1

    .line 5
    invoke-static {v1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    const/4 v2, 0x1

    .line 10
    const/4 v3, 0x0

    .line 11
    packed-switch p0, :pswitch_data_0

    .line 12
    .line 13
    .line 14
    check-cast p1, Ltxv;

    .line 15
    .line 16
    iget-object v1, p1, Ltxv;->d:Laaxu;

    .line 17
    .line 18
    return-object v1

    .line 19
    :pswitch_0
    check-cast p1, Ljava/io/IOException;

    .line 20
    .line 21
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 22
    .line 23
    return-object v1

    .line 24
    :pswitch_1
    check-cast p1, Ljava/lang/Void;

    .line 25
    .line 26
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 27
    .line 28
    return-object v1

    .line 29
    :pswitch_2
    check-cast p1, Ltxv;

    .line 30
    .line 31
    invoke-virtual {p1}, Laaxe;->q()Laawz;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    invoke-virtual {p0}, Laawz;->R()V

    .line 36
    .line 37
    .line 38
    invoke-virtual {p0}, Laawz;->J()Laaxe;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    move-object v1, p0

    .line 43
    check-cast v1, Ltxv;

    .line 44
    .line 45
    return-object v1

    .line 46
    :pswitch_3
    check-cast p1, Ljava/lang/Void;

    .line 47
    .line 48
    sput-boolean v2, Lubk;->a:Z

    .line 49
    .line 50
    goto/16 :goto_1

    .line 51
    .line 52
    :pswitch_4
    check-cast p1, Ljava/util/List;

    .line 53
    .line 54
    sget-boolean p0, Lubk;->a:Z

    .line 55
    .line 56
    new-instance v1, Ljava/util/ArrayList;

    .line 57
    .line 58
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 59
    .line 60
    .line 61
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 66
    .line 67
    .line 68
    move-result p1

    .line 69
    if-eqz p1, :cond_5

    .line 70
    .line 71
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object p1

    .line 75
    check-cast p1, Luce;

    .line 76
    .line 77
    iget-object v0, p1, Luce;->b:Ltxq;

    .line 78
    .line 79
    iget-object v0, v0, Ltxq;->c:Ltxo;

    .line 80
    .line 81
    if-nez v0, :cond_0

    .line 82
    .line 83
    sget-object v0, Ltxo;->a:Ltxo;

    .line 84
    .line 85
    :cond_0
    iget-boolean v0, v0, Ltxo;->h:Z

    .line 86
    .line 87
    if-nez v0, :cond_1

    .line 88
    .line 89
    invoke-interface {v1, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    :cond_1
    goto :goto_0

    .line 93
    :pswitch_5
    check-cast p1, Lwrk;

    .line 94
    .line 95
    sget-boolean p0, Lubk;->a:Z

    .line 96
    .line 97
    invoke-virtual {p1}, Lwrk;->f()Z

    .line 98
    .line 99
    .line 100
    move-result p0

    .line 101
    if-eqz p0, :cond_5

    .line 102
    .line 103
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    move-result-object p0

    .line 107
    check-cast p0, Ljava/lang/Integer;

    .line 108
    .line 109
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 110
    .line 111
    .line 112
    move-result p1

    .line 113
    if-ltz p1, :cond_5

    .line 114
    .line 115
    move-object v1, p0

    .line 116
    return-object v1

    .line 117
    :pswitch_6
    check-cast p1, Ljava/io/IOException;

    .line 118
    .line 119
    sget-boolean p0, Lubk;->a:Z

    .line 120
    .line 121
    sget p0, Lucy;->a:I

    .line 122
    .line 123
    invoke-static {v1}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 124
    .line 125
    .line 126
    move-result-object v1

    .line 127
    goto :goto_2

    .line 128
    :pswitch_7
    check-cast p1, Lwze;

    .line 129
    .line 130
    sget-boolean p0, Lubk;->a:Z

    .line 131
    .line 132
    if-eqz p1, :cond_2

    .line 133
    .line 134
    new-instance v1, Ltxb;

    .line 135
    .line 136
    invoke-direct {v1, p1}, Ltxb;-><init>(Lwze;)V

    .line 137
    .line 138
    .line 139
    goto :goto_2

    .line 140
    :cond_2
    new-instance p0, Ljava/lang/NullPointerException;

    .line 141
    .line 142
    const-string p1, "Null backgroundTaskLastRunTimestamps"

    .line 143
    .line 144
    invoke-direct {p0, p1}, Ljava/lang/NullPointerException;-><init>(Ljava/lang/String;)V

    .line 145
    .line 146
    .line 147
    throw p0

    .line 148
    :pswitch_8
    check-cast p1, Ljava/lang/Boolean;

    .line 149
    .line 150
    sget-boolean p0, Lubk;->a:Z

    .line 151
    .line 152
    goto :goto_1

    .line 153
    :pswitch_9
    check-cast p1, Ltxq;

    .line 154
    .line 155
    invoke-static {p1}, Lubk;->f(Ltxq;)Lycb;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    goto :goto_2

    .line 160
    :pswitch_a
    check-cast p1, Ljava/lang/Exception;

    .line 161
    .line 162
    new-instance v1, Ludg;

    .line 163
    .line 164
    invoke-direct {v1, v0, v3, p1}, Ludg;-><init>(ZLjava/lang/Object;Ljava/lang/Object;)V

    .line 165
    .line 166
    .line 167
    goto :goto_2

    .line 168
    :pswitch_b
    new-instance v1, Ludg;

    .line 169
    .line 170
    invoke-direct {v1, v2, p1, v3}, Ludg;-><init>(ZLjava/lang/Object;Ljava/lang/Object;)V

    .line 171
    .line 172
    .line 173
    goto :goto_2

    .line 174
    :pswitch_c
    check-cast p1, Ljava/lang/Exception;

    .line 175
    .line 176
    new-instance v1, Ludg;

    .line 177
    .line 178
    invoke-direct {v1, v0, v3, p1}, Ludg;-><init>(ZLjava/lang/Object;Ljava/lang/Object;)V

    .line 179
    .line 180
    .line 181
    goto :goto_2

    .line 182
    :pswitch_d
    new-instance v1, Ludg;

    .line 183
    .line 184
    invoke-direct {v1, v2, p1, v3}, Ludg;-><init>(ZLjava/lang/Object;Ljava/lang/Object;)V

    .line 185
    .line 186
    .line 187
    goto :goto_2

    .line 188
    :pswitch_e
    check-cast p1, Ltxq;

    .line 189
    .line 190
    invoke-static {p1}, Lwrk;->h(Ljava/lang/Object;)Lwrk;

    .line 191
    .line 192
    .line 193
    move-result-object v1

    .line 194
    goto :goto_2

    .line 195
    :pswitch_f
    check-cast p1, Ljava/lang/Boolean;

    .line 196
    .line 197
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 198
    .line 199
    .line 200
    move-result p0

    .line 201
    if-eqz p0, :cond_3

    .line 202
    .line 203
    sget-object v1, Luas;->d:Luas;

    .line 204
    .line 205
    goto :goto_2

    .line 206
    :cond_3
    sget-object v1, Luas;->e:Luas;

    .line 207
    .line 208
    goto :goto_2

    .line 209
    :pswitch_10
    check-cast p1, Ljava/lang/Boolean;

    .line 210
    .line 211
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 212
    .line 213
    .line 214
    move-result p0

    .line 215
    if-nez p0, :cond_4

    .line 216
    .line 217
    const-string p0, "%s: Failed to remove expired groups!"

    .line 218
    .line 219
    const-string p1, "ExpirationHandler"

    .line 220
    .line 221
    invoke-static {p0, p1}, Lucy;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 222
    .line 223
    .line 224
    goto :goto_1

    .line 225
    :pswitch_11
    check-cast p1, Labso;

    .line 226
    .line 227
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 228
    .line 229
    .line 230
    move-result-object p0

    .line 231
    move-object v1, p0

    .line 232
    check-cast v1, Lya;

    .line 233
    .line 234
    goto :goto_2

    .line 235
    :pswitch_12
    check-cast p1, Ltxe;

    .line 236
    .line 237
    :cond_4
    :goto_1
    move-object v1, v3

    .line 238
    goto :goto_2

    .line 239
    :pswitch_13
    move-object v1, p1

    .line 240
    check-cast v1, Ltwi;

    .line 241
    .line 242
    invoke-static {v1}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 243
    .line 244
    .line 245
    :cond_5
    :goto_2
    return-object v1

    .line 246
    nop

    .line 247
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
