.class public final synthetic Lsr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lactd;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/lang/Object;I)V
    .locals 0

    .line 1
    iput p2, p0, Lsr;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lsr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lsr;->$cid:I

    .line 2
    .line 3
    packed-switch v0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 7
    .line 8
    invoke-interface {p0}, Lactd;->get()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lwyx;

    .line 13
    .line 14
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0

    .line 19
    :pswitch_0
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 20
    .line 21
    check-cast p0, Laalh;

    .line 22
    .line 23
    iget-object p0, p0, Laalh;->c:Ljava/lang/Object;

    .line 24
    .line 25
    new-instance v0, Lyvn;

    .line 26
    .line 27
    check-cast p0, Lyut;

    .line 28
    .line 29
    invoke-direct {v0, p0}, Lyvn;-><init>(Lyut;)V

    .line 30
    .line 31
    .line 32
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    return-object p0

    .line 37
    :pswitch_1
    new-instance p0, Lyvp;

    .line 38
    .line 39
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 40
    .line 41
    .line 42
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    return-object p0

    .line 47
    :pswitch_2
    new-instance v0, Lwys;

    .line 48
    .line 49
    const/4 v1, 0x4

    .line 50
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 51
    .line 52
    .line 53
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast p0, Laalh;

    .line 56
    .line 57
    iget-object p0, p0, Laalh;->f:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    if-eqz v1, :cond_0

    .line 68
    .line 69
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v1

    .line 73
    check-cast v1, Lyuw;

    .line 74
    .line 75
    invoke-interface {v1}, Lyuw;->a()Lyvw;

    .line 76
    .line 77
    .line 78
    move-result-object v1

    .line 79
    invoke-virtual {v0, v1}, Lwys;->h(Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto :goto_0

    .line 83
    :cond_0
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    const-string v0, "build(...)"

    .line 88
    .line 89
    invoke-static {p0, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 90
    .line 91
    .line 92
    return-object p0

    .line 93
    :pswitch_3
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 94
    .line 95
    new-instance v0, Lyvi;

    .line 96
    .line 97
    check-cast p0, Lyvh;

    .line 98
    .line 99
    invoke-direct {v0, p0}, Lyvi;-><init>(Lyvh;)V

    .line 100
    .line 101
    .line 102
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    return-object p0

    .line 107
    :pswitch_4
    sget v0, Lkpq;->a:I

    .line 108
    .line 109
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 110
    .line 111
    check-cast p0, Landroid/widget/TextView;

    .line 112
    .line 113
    invoke-virtual {p0}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 118
    .line 119
    .line 120
    move-result p0

    .line 121
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    goto :goto_1

    .line 126
    :pswitch_5
    sget v0, Lkpq;->a:I

    .line 127
    .line 128
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 129
    .line 130
    check-cast p0, Landroid/widget/TextView;

    .line 131
    .line 132
    invoke-virtual {p0}, Landroid/widget/TextView;->getTextColors()Landroid/content/res/ColorStateList;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    invoke-virtual {p0}, Landroid/content/res/ColorStateList;->getDefaultColor()I

    .line 137
    .line 138
    .line 139
    move-result p0

    .line 140
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 141
    .line 142
    .line 143
    move-result-object p0

    .line 144
    goto :goto_1

    .line 145
    :pswitch_6
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 146
    .line 147
    check-cast p0, Ljuf;

    .line 148
    .line 149
    iget v0, p0, Ljuf;->h:I

    .line 150
    .line 151
    iget-object p0, p0, Ljuf;->b:Landroid/content/Context;

    .line 152
    .line 153
    invoke-static {p0, v0}, Lkvl;->U(Landroid/content/Context;I)Landroid/support/v7/widget/GridLayoutManager;

    .line 154
    .line 155
    .line 156
    move-result-object p0

    .line 157
    goto :goto_1

    .line 158
    :pswitch_7
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 159
    .line 160
    check-cast p0, Ljso;

    .line 161
    .line 162
    iget v0, p0, Ljso;->i:I

    .line 163
    .line 164
    iget-object p0, p0, Ljso;->b:Landroid/content/Context;

    .line 165
    .line 166
    invoke-static {p0, v0}, Lkvl;->U(Landroid/content/Context;I)Landroid/support/v7/widget/GridLayoutManager;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    goto :goto_1

    .line 171
    :pswitch_8
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 172
    .line 173
    check-cast p0, Lpbq;

    .line 174
    .line 175
    invoke-virtual {p0}, Lpbq;->d()Lpbo;

    .line 176
    .line 177
    .line 178
    move-result-object p0

    .line 179
    goto :goto_1

    .line 180
    :pswitch_9
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 181
    .line 182
    check-cast p0, Lpbq;

    .line 183
    .line 184
    invoke-virtual {p0}, Lpbq;->c()Lpbo;

    .line 185
    .line 186
    .line 187
    move-result-object p0

    .line 188
    goto :goto_1

    .line 189
    :pswitch_a
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 190
    .line 191
    check-cast p0, Lpbq;

    .line 192
    .line 193
    invoke-virtual {p0}, Lpbq;->a()Lpbo;

    .line 194
    .line 195
    .line 196
    move-result-object p0

    .line 197
    goto :goto_1

    .line 198
    :pswitch_b
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 199
    .line 200
    check-cast p0, Lpbq;

    .line 201
    .line 202
    invoke-virtual {p0}, Lpbq;->b()Lpbo;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    goto :goto_1

    .line 207
    :pswitch_c
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 208
    .line 209
    check-cast p0, Lst;

    .line 210
    .line 211
    iget-object v0, p0, Lst;->d:Lacth;

    .line 212
    .line 213
    invoke-interface {v0}, Lacth;->a()Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object v0

    .line 217
    check-cast v0, Lvm;

    .line 218
    .line 219
    iget-object v0, v0, Lvm;->a:Lzb;

    .line 220
    .line 221
    iget-object p0, p0, Lst;->a:Lacxs;

    .line 222
    .line 223
    invoke-interface {p0, v0}, Lacxs;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object p0

    .line 227
    goto :goto_1

    .line 228
    :pswitch_d
    iget-object p0, p0, Lsr;->a:Ljava/lang/Object;

    .line 229
    .line 230
    check-cast p0, Lst;

    .line 231
    .line 232
    iget-object p0, p0, Lst;->d:Lacth;

    .line 233
    .line 234
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    check-cast p0, Lvm;

    .line 239
    .line 240
    iget-object p0, p0, Lvm;->b:Ljava/util/Map;

    .line 241
    .line 242
    :goto_1
    return-object p0

    .line 243
    :pswitch_data_0
    .packed-switch 0x0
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
