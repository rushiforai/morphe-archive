.class public final synthetic Loej;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwrm;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Loej;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Z
    .locals 3

    .line 1
    iget p0, p0, Loej;->$cid:I

    .line 2
    .line 3
    const/4 v0, 0x2

    .line 4
    const/4 v1, 0x0

    .line 5
    const/4 v2, 0x1

    .line 6
    packed-switch p0, :pswitch_data_0

    .line 7
    .line 8
    .line 9
    check-cast p1, Lxwy;

    .line 10
    .line 11
    sget p0, Lunn;->a:I

    .line 12
    .line 13
    iget p0, p1, Lxwy;->b:I

    .line 14
    .line 15
    invoke-static {p0}, Lswy;->b(I)I

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    if-nez p0, :cond_a

    .line 20
    .line 21
    goto/16 :goto_1

    .line 22
    .line 23
    :pswitch_0
    check-cast p1, Ltxn;

    .line 24
    .line 25
    iget p0, p1, Ltxn;->m:I

    .line 26
    .line 27
    invoke-static {p0}, La;->aH(I)I

    .line 28
    .line 29
    .line 30
    move-result p0

    .line 31
    if-eqz p0, :cond_c

    .line 32
    .line 33
    if-ne p0, v0, :cond_c

    .line 34
    .line 35
    goto/16 :goto_1

    .line 36
    .line 37
    :pswitch_1
    check-cast p1, Lpho;

    .line 38
    .line 39
    invoke-static {p1}, Lj$/util/Objects;->nonNull(Ljava/lang/Object;)Z

    .line 40
    .line 41
    .line 42
    move-result v1

    .line 43
    return v1

    .line 44
    :pswitch_2
    check-cast p1, Landroid/view/inputmethod/InputMethodSubtype;

    .line 45
    .line 46
    invoke-virtual {p1}, Landroid/view/inputmethod/InputMethodSubtype;->isAuxiliary()Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-nez p0, :cond_c

    .line 51
    .line 52
    goto/16 :goto_1

    .line 53
    .line 54
    :pswitch_3
    sget p0, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 55
    .line 56
    check-cast p1, Landroid/view/inputmethod/InputMethodInfo;

    .line 57
    .line 58
    const/16 v0, 0x1f

    .line 59
    .line 60
    if-lt p0, v0, :cond_b

    .line 61
    .line 62
    invoke-static {p1}, Lht$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InputMethodInfo;)Z

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    if-eqz p0, :cond_c

    .line 67
    .line 68
    goto/16 :goto_1

    .line 69
    .line 70
    :pswitch_4
    sget-object p0, Lqzm;->a:Lxhg;

    .line 71
    .line 72
    instance-of v1, p1, Ljava/lang/String;

    .line 73
    .line 74
    return v1

    .line 75
    :pswitch_5
    check-cast p1, Ljava/lang/String;

    .line 76
    .line 77
    sget-object p0, Lcom/google/android/libraries/inputmethod/ondevicemetricaggregation/OnDeviceMetricAggregationProcessor;->a:Lxhg;

    .line 78
    .line 79
    move p0, v1

    .line 80
    :goto_0
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 81
    .line 82
    .line 83
    move-result v0

    .line 84
    if-ge p0, v0, :cond_c

    .line 85
    .line 86
    invoke-virtual {p1, p0}, Ljava/lang/String;->charAt(I)C

    .line 87
    .line 88
    .line 89
    move-result v0

    .line 90
    invoke-static {v0}, Ljava/lang/Character;->isLetterOrDigit(C)Z

    .line 91
    .line 92
    .line 93
    move-result v0

    .line 94
    if-nez v0, :cond_b

    .line 95
    .line 96
    add-int/lit8 p0, p0, 0x1

    .line 97
    .line 98
    goto :goto_0

    .line 99
    :pswitch_6
    check-cast p1, Ljava/lang/String;

    .line 100
    .line 101
    invoke-static {p1}, Lslv;->j(Ljava/lang/CharSequence;)Z

    .line 102
    .line 103
    .line 104
    move-result v1

    .line 105
    return v1

    .line 106
    :pswitch_7
    if-nez p1, :cond_c

    .line 107
    .line 108
    goto/16 :goto_1

    .line 109
    .line 110
    :pswitch_8
    check-cast p1, Lpho;

    .line 111
    .line 112
    invoke-static {p1}, Lj$/util/Objects;->nonNull(Ljava/lang/Object;)Z

    .line 113
    .line 114
    .line 115
    move-result v1

    .line 116
    return v1

    .line 117
    :pswitch_9
    check-cast p1, Lpgt;

    .line 118
    .line 119
    iget-object p0, p1, Lpgt;->a:Lpgz;

    .line 120
    .line 121
    sget-object p1, Lpgz;->d:Lpgz;

    .line 122
    .line 123
    if-ne p0, p1, :cond_c

    .line 124
    .line 125
    goto/16 :goto_1

    .line 126
    .line 127
    :pswitch_a
    sget-object p0, Lorm;->a:Lxhg;

    .line 128
    .line 129
    if-eqz p1, :cond_b

    .line 130
    .line 131
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 132
    .line 133
    .line 134
    instance-of p0, p1, Ljava/lang/CharSequence;

    .line 135
    .line 136
    if-eqz p0, :cond_0

    .line 137
    .line 138
    check-cast p1, Ljava/lang/CharSequence;

    .line 139
    .line 140
    invoke-interface {p1}, Ljava/lang/CharSequence;->length()I

    .line 141
    .line 142
    .line 143
    move-result p0

    .line 144
    if-nez p0, :cond_c

    .line 145
    .line 146
    goto/16 :goto_1

    .line 147
    .line 148
    :cond_0
    instance-of p0, p1, Ljava/lang/Iterable;

    .line 149
    .line 150
    if-eqz p0, :cond_1

    .line 151
    .line 152
    check-cast p1, Ljava/lang/Iterable;

    .line 153
    .line 154
    invoke-static {p1}, Lwcs;->aG(Ljava/lang/Iterable;)Z

    .line 155
    .line 156
    .line 157
    move-result v1

    .line 158
    goto :goto_2

    .line 159
    :cond_1
    instance-of p0, p1, [Ljava/lang/Object;

    .line 160
    .line 161
    if-eqz p0, :cond_2

    .line 162
    .line 163
    check-cast p1, [Ljava/lang/Object;

    .line 164
    .line 165
    array-length p0, p1

    .line 166
    if-nez p0, :cond_c

    .line 167
    .line 168
    goto/16 :goto_1

    .line 169
    .line 170
    :cond_2
    instance-of p0, p1, [B

    .line 171
    .line 172
    if-eqz p0, :cond_3

    .line 173
    .line 174
    check-cast p1, [B

    .line 175
    .line 176
    array-length p0, p1

    .line 177
    if-nez p0, :cond_c

    .line 178
    .line 179
    goto :goto_1

    .line 180
    :cond_3
    instance-of p0, p1, [S

    .line 181
    .line 182
    if-eqz p0, :cond_4

    .line 183
    .line 184
    check-cast p1, [S

    .line 185
    .line 186
    array-length p0, p1

    .line 187
    if-nez p0, :cond_c

    .line 188
    .line 189
    goto :goto_1

    .line 190
    :cond_4
    instance-of p0, p1, [I

    .line 191
    .line 192
    if-eqz p0, :cond_5

    .line 193
    .line 194
    check-cast p1, [I

    .line 195
    .line 196
    array-length p0, p1

    .line 197
    if-nez p0, :cond_c

    .line 198
    .line 199
    goto :goto_1

    .line 200
    :cond_5
    instance-of p0, p1, [J

    .line 201
    .line 202
    if-eqz p0, :cond_6

    .line 203
    .line 204
    check-cast p1, [J

    .line 205
    .line 206
    array-length p0, p1

    .line 207
    if-nez p0, :cond_c

    .line 208
    .line 209
    goto :goto_1

    .line 210
    :cond_6
    instance-of p0, p1, [C

    .line 211
    .line 212
    if-eqz p0, :cond_7

    .line 213
    .line 214
    check-cast p1, [C

    .line 215
    .line 216
    array-length p0, p1

    .line 217
    if-nez p0, :cond_c

    .line 218
    .line 219
    goto :goto_1

    .line 220
    :cond_7
    instance-of p0, p1, [F

    .line 221
    .line 222
    if-eqz p0, :cond_8

    .line 223
    .line 224
    check-cast p1, [F

    .line 225
    .line 226
    array-length p0, p1

    .line 227
    if-nez p0, :cond_c

    .line 228
    .line 229
    goto :goto_1

    .line 230
    :cond_8
    instance-of p0, p1, [D

    .line 231
    .line 232
    if-eqz p0, :cond_9

    .line 233
    .line 234
    check-cast p1, [D

    .line 235
    .line 236
    array-length p0, p1

    .line 237
    if-nez p0, :cond_c

    .line 238
    .line 239
    goto :goto_1

    .line 240
    :cond_9
    instance-of p0, p1, [Z

    .line 241
    .line 242
    if-eqz p0, :cond_c

    .line 243
    .line 244
    check-cast p1, [Z

    .line 245
    .line 246
    array-length p0, p1

    .line 247
    if-nez p0, :cond_c

    .line 248
    .line 249
    goto :goto_1

    .line 250
    :pswitch_b
    check-cast p1, Ljava/lang/Integer;

    .line 251
    .line 252
    goto :goto_1

    .line 253
    :pswitch_c
    check-cast p1, Lnod;

    .line 254
    .line 255
    goto :goto_2

    .line 256
    :pswitch_d
    check-cast p1, Loeq;

    .line 257
    .line 258
    iget p0, p1, Loeq;->b:I

    .line 259
    .line 260
    if-ne p0, v0, :cond_c

    .line 261
    .line 262
    goto :goto_1

    .line 263
    :cond_a
    if-eq p0, v0, :cond_c

    .line 264
    .line 265
    :cond_b
    :goto_1
    move v1, v2

    .line 266
    :cond_c
    :goto_2
    return v1

    .line 267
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
