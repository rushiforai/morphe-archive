.class public final synthetic Lhff;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loms;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lhff;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lomh;)Z
    .locals 3

    .line 1
    iget p0, p0, Lhff;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    const/4 v1, 0x1

    .line 5
    packed-switch p0, :pswitch_data_0

    .line 6
    .line 7
    .line 8
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-nez p0, :cond_0

    .line 19
    .line 20
    invoke-interface {p1}, Lomh;->a()I

    .line 21
    .line 22
    .line 23
    move-result p0

    .line 24
    const/4 p1, 0x2

    .line 25
    if-ne p0, p1, :cond_1

    .line 26
    .line 27
    goto/16 :goto_0

    .line 28
    .line 29
    :pswitch_0
    const-string p0, "flag"

    .line 30
    .line 31
    invoke-static {p1, p0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 32
    .line 33
    .line 34
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    const-string p1, "getValue(...)"

    .line 39
    .line 40
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    check-cast p0, Ljava/lang/CharSequence;

    .line 44
    .line 45
    invoke-interface {p0}, Ljava/lang/CharSequence;->length()I

    .line 46
    .line 47
    .line 48
    move-result p0

    .line 49
    if-lez p0, :cond_1

    .line 50
    .line 51
    goto/16 :goto_0

    .line 52
    .line 53
    :pswitch_1
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 54
    .line 55
    const/16 v2, 0x23

    .line 56
    .line 57
    if-ge p0, v2, :cond_0

    .line 58
    .line 59
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    check-cast p0, Ljava/lang/Boolean;

    .line 64
    .line 65
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 66
    .line 67
    .line 68
    move-result p0

    .line 69
    if-eqz p0, :cond_1

    .line 70
    .line 71
    goto/16 :goto_0

    .line 72
    .line 73
    :pswitch_2
    sget-object p0, Lnul;->b:Lona;

    .line 74
    .line 75
    invoke-virtual {p0}, Lona;->l()Laayi;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    check-cast p0, Ltwu;

    .line 80
    .line 81
    invoke-static {p0}, Lnul;->b(Ltwu;)Z

    .line 82
    .line 83
    .line 84
    move-result v0

    .line 85
    return v0

    .line 86
    :pswitch_3
    sget-object p0, Lihw;->bS:Lomh;

    .line 87
    .line 88
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object p0

    .line 92
    check-cast p0, Ljava/lang/Boolean;

    .line 93
    .line 94
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 95
    .line 96
    .line 97
    move-result p0

    .line 98
    if-nez p0, :cond_0

    .line 99
    .line 100
    sget-object p0, Lndf;->aB:Lomh;

    .line 101
    .line 102
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    check-cast p0, Ljava/lang/Boolean;

    .line 107
    .line 108
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 109
    .line 110
    .line 111
    move-result p0

    .line 112
    if-eqz p0, :cond_1

    .line 113
    .line 114
    sget-object p0, Lndf;->a:Lomh;

    .line 115
    .line 116
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 117
    .line 118
    .line 119
    move-result-object p0

    .line 120
    check-cast p0, Ljava/lang/Boolean;

    .line 121
    .line 122
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 123
    .line 124
    .line 125
    move-result p0

    .line 126
    if-eqz p0, :cond_1

    .line 127
    .line 128
    goto/16 :goto_0

    .line 129
    .line 130
    :pswitch_4
    invoke-static {p1}, Ljnp;->b(Lomh;)Z

    .line 131
    .line 132
    .line 133
    move-result v0

    .line 134
    goto :goto_1

    .line 135
    :pswitch_5
    invoke-static {p1}, Ljnp;->b(Lomh;)Z

    .line 136
    .line 137
    .line 138
    move-result v0

    .line 139
    goto :goto_1

    .line 140
    :pswitch_6
    invoke-static {p1}, Ljnp;->b(Lomh;)Z

    .line 141
    .line 142
    .line 143
    move-result v0

    .line 144
    goto :goto_1

    .line 145
    :pswitch_7
    invoke-static {p1}, Ljnp;->b(Lomh;)Z

    .line 146
    .line 147
    .line 148
    move-result v0

    .line 149
    goto :goto_1

    .line 150
    :pswitch_8
    sget-object p0, Ljic;->c:Lona;

    .line 151
    .line 152
    invoke-virtual {p0}, Lona;->l()Laayi;

    .line 153
    .line 154
    .line 155
    move-result-object p0

    .line 156
    check-cast p0, Ltwu;

    .line 157
    .line 158
    invoke-static {p0}, Ljib;->a(Ltwu;)Z

    .line 159
    .line 160
    .line 161
    move-result v0

    .line 162
    goto :goto_1

    .line 163
    :pswitch_9
    sget-object p0, Ljfz;->c:Lona;

    .line 164
    .line 165
    invoke-virtual {p0}, Lona;->l()Laayi;

    .line 166
    .line 167
    .line 168
    move-result-object p0

    .line 169
    check-cast p0, Ltwu;

    .line 170
    .line 171
    new-instance p1, Lipi;

    .line 172
    .line 173
    const/16 v0, 0xb

    .line 174
    .line 175
    invoke-direct {p1, v0}, Lipi;-><init>(I)V

    .line 176
    .line 177
    .line 178
    invoke-static {p0, p1}, Ljws;->d(Ltwu;Ljava/util/function/Predicate;)Z

    .line 179
    .line 180
    .line 181
    move-result v0

    .line 182
    goto :goto_1

    .line 183
    :pswitch_a
    sget-object p0, Ljbh;->c:Lona;

    .line 184
    .line 185
    invoke-virtual {p0}, Lona;->l()Laayi;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    check-cast p0, Ltwu;

    .line 190
    .line 191
    new-instance p1, Lipi;

    .line 192
    .line 193
    const/4 v0, 0x7

    .line 194
    invoke-direct {p1, v0}, Lipi;-><init>(I)V

    .line 195
    .line 196
    .line 197
    invoke-static {p0, p1}, Ljws;->d(Ltwu;Ljava/util/function/Predicate;)Z

    .line 198
    .line 199
    .line 200
    move-result v0

    .line 201
    goto :goto_1

    .line 202
    :pswitch_b
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 203
    .line 204
    .line 205
    move-result-object p0

    .line 206
    check-cast p0, Ljava/lang/Long;

    .line 207
    .line 208
    invoke-virtual {p0}, Ljava/lang/Long;->intValue()I

    .line 209
    .line 210
    .line 211
    move-result p0

    .line 212
    if-lez p0, :cond_1

    .line 213
    .line 214
    goto :goto_0

    .line 215
    :pswitch_c
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 216
    .line 217
    .line 218
    move-result-object p0

    .line 219
    check-cast p0, Ljava/lang/Boolean;

    .line 220
    .line 221
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 222
    .line 223
    .line 224
    move-result p0

    .line 225
    if-nez p0, :cond_0

    .line 226
    .line 227
    sget-object p0, Lovx;->b:Lomh;

    .line 228
    .line 229
    invoke-interface {p0}, Lomh;->g()Ljava/lang/Object;

    .line 230
    .line 231
    .line 232
    move-result-object p0

    .line 233
    check-cast p0, Ljava/lang/Boolean;

    .line 234
    .line 235
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 236
    .line 237
    .line 238
    move-result p0

    .line 239
    if-nez p0, :cond_1

    .line 240
    .line 241
    :cond_0
    :goto_0
    move v0, v1

    .line 242
    :cond_1
    :goto_1
    return v0

    .line 243
    :pswitch_data_0
    .packed-switch 0x0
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
