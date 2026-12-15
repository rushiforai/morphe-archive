.class public final synthetic Lyfu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lyku;


# instance fields
.field private final synthetic $cid:I


# direct methods
.method public synthetic constructor <init>(I)V
    .locals 0

    .line 1
    iput p1, p0, Lyfu;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lyds;)Lzzx;
    .locals 3

    .line 1
    iget p0, p0, Lyfu;->$cid:I

    .line 2
    .line 3
    packed-switch p0, :pswitch_data_0

    .line 4
    .line 5
    .line 6
    check-cast p1, Lymf;

    .line 7
    .line 8
    iget-object p0, p1, Lymf;->c:Lyme;

    .line 9
    .line 10
    invoke-static {p0}, Lymm;->a(Lyme;)Lydv;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    sget-object v0, Lynz;->a:Lynz;

    .line 15
    .line 16
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    invoke-static {p1}, Lymm;->c(Lymf;)Lyoa;

    .line 21
    .line 22
    .line 23
    move-result-object v1

    .line 24
    invoke-virtual {v0}, Laawz;->O()V

    .line 25
    .line 26
    .line 27
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 28
    .line 29
    check-cast v2, Lynz;

    .line 30
    .line 31
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iput-object v1, v2, Lynz;->c:Lyoa;

    .line 35
    .line 36
    iget v1, v2, Lynz;->b:I

    .line 37
    .line 38
    or-int/lit8 v1, v1, 0x1

    .line 39
    .line 40
    iput v1, v2, Lynz;->b:I

    .line 41
    .line 42
    iget p1, p1, Lymf;->a:I

    .line 43
    .line 44
    invoke-virtual {v0}, Laawz;->O()V

    .line 45
    .line 46
    .line 47
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 48
    .line 49
    check-cast v1, Lynz;

    .line 50
    .line 51
    iput p1, v1, Lynz;->d:I

    .line 52
    .line 53
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 54
    .line 55
    .line 56
    move-result-object p1

    .line 57
    check-cast p1, Lynz;

    .line 58
    .line 59
    invoke-virtual {p1}, Laavp;->h()Laawg;

    .line 60
    .line 61
    .line 62
    move-result-object p1

    .line 63
    const-string v0, "type.googleapis.com/google.crypto.tink.HmacKey"

    .line 64
    .line 65
    invoke-static {v0, p0, p1}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    return-object p0

    .line 70
    :pswitch_0
    check-cast p1, Lylx;

    .line 71
    .line 72
    iget-object p0, p1, Lylx;->c:Lylw;

    .line 73
    .line 74
    invoke-static {p0}, Lymk;->a(Lylw;)Lydv;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    sget-object v0, Lymw;->a:Lymw;

    .line 79
    .line 80
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 81
    .line 82
    .line 83
    move-result-object v0

    .line 84
    invoke-static {p1}, Lymk;->c(Lylx;)Lymx;

    .line 85
    .line 86
    .line 87
    move-result-object v1

    .line 88
    invoke-virtual {v0}, Laawz;->O()V

    .line 89
    .line 90
    .line 91
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 92
    .line 93
    check-cast v2, Lymw;

    .line 94
    .line 95
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 96
    .line 97
    .line 98
    iput-object v1, v2, Lymw;->d:Lymx;

    .line 99
    .line 100
    iget v1, v2, Lymw;->b:I

    .line 101
    .line 102
    or-int/lit8 v1, v1, 0x1

    .line 103
    .line 104
    iput v1, v2, Lymw;->b:I

    .line 105
    .line 106
    iget p1, p1, Lylx;->a:I

    .line 107
    .line 108
    invoke-virtual {v0}, Laawz;->O()V

    .line 109
    .line 110
    .line 111
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 112
    .line 113
    check-cast v1, Lymw;

    .line 114
    .line 115
    iput p1, v1, Lymw;->c:I

    .line 116
    .line 117
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    check-cast p1, Lymw;

    .line 122
    .line 123
    invoke-virtual {p1}, Laavp;->h()Laawg;

    .line 124
    .line 125
    .line 126
    move-result-object p1

    .line 127
    const-string v0, "type.googleapis.com/google.crypto.tink.AesCmacKey"

    .line 128
    .line 129
    invoke-static {v0, p0, p1}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 130
    .line 131
    .line 132
    move-result-object p0

    .line 133
    return-object p0

    .line 134
    :pswitch_1
    check-cast p1, Lykj;

    .line 135
    .line 136
    iget-object p0, p1, Lykj;->a:Lzzx;

    .line 137
    .line 138
    return-object p0

    .line 139
    :pswitch_2
    check-cast p1, Lyhw;

    .line 140
    .line 141
    invoke-static {p1}, Lyix;->a(Lyhw;)Lzzx;

    .line 142
    .line 143
    .line 144
    move-result-object p0

    .line 145
    return-object p0

    .line 146
    :pswitch_3
    check-cast p1, Lyie;

    .line 147
    .line 148
    invoke-static {p1}, Lyjq;->a(Lyie;)Lzzx;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    goto :goto_0

    .line 153
    :pswitch_4
    check-cast p1, Lyhj;

    .line 154
    .line 155
    invoke-static {p1}, Lyho;->c(Lyhj;)Lzzx;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    goto :goto_0

    .line 160
    :pswitch_5
    check-cast p1, Lygi;

    .line 161
    .line 162
    invoke-static {p1}, Lyhb;->a(Lygi;)Lzzx;

    .line 163
    .line 164
    .line 165
    move-result-object p0

    .line 166
    goto :goto_0

    .line 167
    :pswitch_6
    check-cast p1, Lyge;

    .line 168
    .line 169
    invoke-static {p1}, Lyha;->a(Lyge;)Lzzx;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    goto :goto_0

    .line 174
    :pswitch_7
    check-cast p1, Lyfi;

    .line 175
    .line 176
    invoke-static {p1}, Lygr;->a(Lyfi;)Lzzx;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    goto :goto_0

    .line 181
    :pswitch_8
    check-cast p1, Lyfe;

    .line 182
    .line 183
    invoke-static {p1}, Lygp;->a(Lyfe;)Lzzx;

    .line 184
    .line 185
    .line 186
    move-result-object p0

    .line 187
    goto :goto_0

    .line 188
    :pswitch_9
    check-cast p1, Lyfa;

    .line 189
    .line 190
    invoke-static {p1}, Lygn;->a(Lyfa;)Lzzx;

    .line 191
    .line 192
    .line 193
    move-result-object p0

    .line 194
    goto :goto_0

    .line 195
    :pswitch_a
    check-cast p1, Lyev;

    .line 196
    .line 197
    invoke-static {p1}, Lygk;->a(Lyev;)Lzzx;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    goto :goto_0

    .line 202
    :pswitch_b
    check-cast p1, Lyer;

    .line 203
    .line 204
    invoke-static {p1}, Lygj;->a(Lyer;)Lzzx;

    .line 205
    .line 206
    .line 207
    move-result-object p0

    .line 208
    goto :goto_0

    .line 209
    :pswitch_c
    check-cast p1, Lyfo;

    .line 210
    .line 211
    iget-object p0, p1, Lyfo;->b:Lyfn;

    .line 212
    .line 213
    invoke-static {p0}, Lyfp;->a(Lyfn;)Lydv;

    .line 214
    .line 215
    .line 216
    move-result-object p0

    .line 217
    sget-object v0, Lyop;->a:Lyop;

    .line 218
    .line 219
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 220
    .line 221
    .line 222
    move-result-object v0

    .line 223
    iget-object p1, p1, Lyfo;->a:Ljava/lang/String;

    .line 224
    .line 225
    invoke-virtual {v0}, Laawz;->O()V

    .line 226
    .line 227
    .line 228
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 229
    .line 230
    check-cast v1, Lyop;

    .line 231
    .line 232
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 233
    .line 234
    .line 235
    iput-object p1, v1, Lyop;->b:Ljava/lang/String;

    .line 236
    .line 237
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 238
    .line 239
    .line 240
    move-result-object p1

    .line 241
    check-cast p1, Lyop;

    .line 242
    .line 243
    invoke-virtual {p1}, Laavp;->h()Laawg;

    .line 244
    .line 245
    .line 246
    move-result-object p1

    .line 247
    const-string v0, "type.googleapis.com/google.crypto.tink.KmsAeadKey"

    .line 248
    .line 249
    invoke-static {v0, p0, p1}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 250
    .line 251
    .line 252
    move-result-object p0

    .line 253
    goto :goto_0

    .line 254
    :pswitch_d
    check-cast p1, Lyft;

    .line 255
    .line 256
    iget-object p0, p1, Lyft;->a:Lyfs;

    .line 257
    .line 258
    invoke-static {p0}, Lyfy;->a(Lyfs;)Lydv;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    invoke-static {p1}, Lyfy;->c(Lyft;)Lyor;

    .line 263
    .line 264
    .line 265
    move-result-object p1

    .line 266
    invoke-virtual {p1}, Laavp;->h()Laawg;

    .line 267
    .line 268
    .line 269
    move-result-object p1

    .line 270
    const-string v0, "type.googleapis.com/google.crypto.tink.KmsEnvelopeAeadKey"

    .line 271
    .line 272
    invoke-static {v0, p0, p1}, Lzzx;->j(Ljava/lang/String;Lydv;Laawg;)Lzzx;

    .line 273
    .line 274
    .line 275
    move-result-object p0

    .line 276
    :goto_0
    return-object p0

    .line 277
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
