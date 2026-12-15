.class public final Lbta;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field private final synthetic $cid:I

.field a:I

.field final synthetic b:Ljava/lang/Object;

.field final synthetic c:Ljava/lang/Object;

.field final synthetic d:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ladhd;Lacxw;Ladjd;Lacvx;I)V
    .locals 0

    .line 1
    iput p5, p0, Lbta;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lbta;->c:Ljava/lang/Object;

    .line 4
    .line 5
    iput-object p2, p0, Lbta;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iput-object p3, p0, Lbta;->d:Ljava/lang/Object;

    .line 8
    .line 9
    const/4 p1, 0x2

    .line 10
    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Ladjt;Ladhe;Ljava/lang/Object;Lacvx;I)V
    .locals 0

    .line 14
    iput p5, p0, Lbta;->$cid:I

    iput-object p1, p0, Lbta;->d:Ljava/lang/Object;

    iput-object p2, p0, Lbta;->c:Ljava/lang/Object;

    iput-object p3, p0, Lbta;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lbua;Lair;Lbup;Lacvx;I)V
    .locals 0

    .line 15
    iput p5, p0, Lbta;->$cid:I

    iput-object p1, p0, Lbta;->b:Ljava/lang/Object;

    iput-object p2, p0, Lbta;->d:Ljava/lang/Object;

    iput-object p3, p0, Lbta;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lbua;Lvet;Lair;Lacvx;I)V
    .locals 0

    .line 16
    iput p5, p0, Lbta;->$cid:I

    iput-object p1, p0, Lbta;->b:Ljava/lang/Object;

    iput-object p2, p0, Lbta;->c:Ljava/lang/Object;

    iput-object p3, p0, Lbta;->d:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lcyp;Lcvx;Lcvq;Lacvx;I)V
    .locals 0

    .line 17
    iput p5, p0, Lbta;->$cid:I

    iput-object p1, p0, Lbta;->d:Ljava/lang/Object;

    iput-object p2, p0, Lbta;->c:Ljava/lang/Object;

    iput-object p3, p0, Lbta;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Llut;Ldbg;Lcze;Lacvx;I)V
    .locals 0

    .line 18
    iput p5, p0, Lbta;->$cid:I

    iput-object p1, p0, Lbta;->c:Ljava/lang/Object;

    iput-object p2, p0, Lbta;->d:Ljava/lang/Object;

    iput-object p3, p0, Lbta;->b:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method

.method public constructor <init>(Lsyv;Ljava/util/Locale;Ljava/lang/String;Lacvx;I)V
    .locals 0

    .line 19
    iput p5, p0, Lbta;->$cid:I

    iput-object p1, p0, Lbta;->b:Ljava/lang/Object;

    iput-object p2, p0, Lbta;->d:Ljava/lang/Object;

    iput-object p3, p0, Lbta;->c:Ljava/lang/Object;

    const/4 p1, 0x2

    invoke-direct {p0, p1, p4}, Lacws;-><init>(ILacvx;)V

    return-void
.end method


# virtual methods
.method public final synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget v0, p0, Lbta;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_5

    .line 4
    .line 5
    const/4 v1, 0x1

    .line 6
    if-eq v0, v1, :cond_4

    .line 7
    .line 8
    const/4 v1, 0x2

    .line 9
    if-eq v0, v1, :cond_3

    .line 10
    .line 11
    const/4 v1, 0x3

    .line 12
    if-eq v0, v1, :cond_2

    .line 13
    .line 14
    const/4 v1, 0x4

    .line 15
    if-eq v0, v1, :cond_1

    .line 16
    .line 17
    const/4 v1, 0x5

    .line 18
    if-eq v0, v1, :cond_0

    .line 19
    .line 20
    check-cast p1, Ladci;

    .line 21
    .line 22
    check-cast p2, Lacvx;

    .line 23
    .line 24
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    sget-object p1, Lactx;->a:Lactx;

    .line 29
    .line 30
    check-cast p0, Lbta;

    .line 31
    .line 32
    invoke-virtual {p0, p1}, Lbta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    goto :goto_0

    .line 37
    :cond_0
    check-cast p1, Ladci;

    .line 38
    .line 39
    check-cast p2, Lacvx;

    .line 40
    .line 41
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    sget-object p1, Lactx;->a:Lactx;

    .line 46
    .line 47
    check-cast p0, Lbta;

    .line 48
    .line 49
    invoke-virtual {p0, p1}, Lbta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    goto :goto_0

    .line 54
    :cond_1
    check-cast p1, Ladci;

    .line 55
    .line 56
    check-cast p2, Lacvx;

    .line 57
    .line 58
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 59
    .line 60
    .line 61
    move-result-object p0

    .line 62
    sget-object p1, Lactx;->a:Lactx;

    .line 63
    .line 64
    check-cast p0, Lbta;

    .line 65
    .line 66
    invoke-virtual {p0, p1}, Lbta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    goto :goto_0

    .line 71
    :cond_2
    check-cast p1, Ladci;

    .line 72
    .line 73
    check-cast p2, Lacvx;

    .line 74
    .line 75
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 76
    .line 77
    .line 78
    move-result-object p0

    .line 79
    sget-object p1, Lactx;->a:Lactx;

    .line 80
    .line 81
    check-cast p0, Lbta;

    .line 82
    .line 83
    invoke-virtual {p0, p1}, Lbta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object p0

    .line 87
    goto :goto_0

    .line 88
    :cond_3
    check-cast p1, Ladci;

    .line 89
    .line 90
    check-cast p2, Lacvx;

    .line 91
    .line 92
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    sget-object p1, Lactx;->a:Lactx;

    .line 97
    .line 98
    check-cast p0, Lbta;

    .line 99
    .line 100
    invoke-virtual {p0, p1}, Lbta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object p0

    .line 104
    goto :goto_0

    .line 105
    :cond_4
    check-cast p1, Ladci;

    .line 106
    .line 107
    check-cast p2, Lacvx;

    .line 108
    .line 109
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 110
    .line 111
    .line 112
    move-result-object p0

    .line 113
    sget-object p1, Lactx;->a:Lactx;

    .line 114
    .line 115
    check-cast p0, Lbta;

    .line 116
    .line 117
    invoke-virtual {p0, p1}, Lbta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 118
    .line 119
    .line 120
    move-result-object p0

    .line 121
    goto :goto_0

    .line 122
    :cond_5
    check-cast p1, Ladci;

    .line 123
    .line 124
    check-cast p2, Lacvx;

    .line 125
    .line 126
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 127
    .line 128
    .line 129
    move-result-object p0

    .line 130
    sget-object p1, Lactx;->a:Lactx;

    .line 131
    .line 132
    check-cast p0, Lbta;

    .line 133
    .line 134
    invoke-virtual {p0, p1}, Lbta;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    :goto_0
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 10

    .line 1
    iget v0, p0, Lbta;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x3

    .line 4
    const/4 v2, 0x2

    .line 5
    const/4 v3, 0x1

    .line 6
    if-eqz v0, :cond_12

    .line 7
    .line 8
    const/4 v4, 0x0

    .line 9
    if-eq v0, v3, :cond_11

    .line 10
    .line 11
    if-eq v0, v2, :cond_e

    .line 12
    .line 13
    if-eq v0, v1, :cond_c

    .line 14
    .line 15
    const/4 v5, 0x4

    .line 16
    const/4 v6, 0x0

    .line 17
    if-eq v0, v5, :cond_a

    .line 18
    .line 19
    const/4 v5, 0x5

    .line 20
    if-eq v0, v5, :cond_1

    .line 21
    .line 22
    sget-object v0, Lacwf;->a:Lacwf;

    .line 23
    .line 24
    iget v1, p0, Lbta;->a:I

    .line 25
    .line 26
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    if-nez v1, :cond_0

    .line 30
    .line 31
    iget-object p1, p0, Lbta;->d:Ljava/lang/Object;

    .line 32
    .line 33
    iget-object v1, p0, Lbta;->c:Ljava/lang/Object;

    .line 34
    .line 35
    iget-object v2, p0, Lbta;->b:Ljava/lang/Object;

    .line 36
    .line 37
    iput v3, p0, Lbta;->a:I

    .line 38
    .line 39
    check-cast p1, Ladjt;

    .line 40
    .line 41
    iget-object p1, p1, Ladjt;->e:Lacxx;

    .line 42
    .line 43
    invoke-interface {p1, v1, v2, p0}, Lacxx;->a(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    if-eq p0, v0, :cond_10

    .line 48
    .line 49
    :cond_0
    sget-object p1, Lactx;->a:Lactx;

    .line 50
    .line 51
    return-object p1

    .line 52
    :cond_1
    sget-object v5, Lacwf;->a:Lacwf;

    .line 53
    .line 54
    iget v0, p0, Lbta;->a:I

    .line 55
    .line 56
    if-eqz v0, :cond_3

    .line 57
    .line 58
    if-eq v0, v3, :cond_2

    .line 59
    .line 60
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    goto/16 :goto_2

    .line 64
    .line 65
    :cond_2
    :try_start_0
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 66
    .line 67
    .line 68
    goto :goto_0

    .line 69
    :cond_3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 70
    .line 71
    .line 72
    :try_start_1
    iget-object p1, p0, Lbta;->b:Ljava/lang/Object;

    .line 73
    .line 74
    check-cast p1, Lsyv;

    .line 75
    .line 76
    iget-object p1, p1, Lsyv;->b:Labso;

    .line 77
    .line 78
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object p1

    .line 82
    check-cast p1, Lspq;

    .line 83
    .line 84
    iget-object v0, p0, Lbta;->d:Ljava/lang/Object;

    .line 85
    .line 86
    if-nez v0, :cond_4

    .line 87
    .line 88
    const-string v7, "locale"

    .line 89
    .line 90
    invoke-static {v7}, Lacyo;->i(Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    :cond_4
    iget-object v7, p1, Lspq;->d:Ladci;

    .line 94
    .line 95
    new-instance v8, Lspp;

    .line 96
    .line 97
    check-cast v0, Ljava/util/Locale;

    .line 98
    .line 99
    invoke-direct {v8, p1, v0, v4}, Lspp;-><init>(Lspq;Ljava/util/Locale;Lacvx;)V

    .line 100
    .line 101
    .line 102
    invoke-static {v7, v6, v8, v1}, Lacyz;->t(Ladci;ILacxw;I)Lycb;

    .line 103
    .line 104
    .line 105
    move-result-object p1

    .line 106
    const-string v0, "requestDownload(...)"

    .line 107
    .line 108
    invoke-static {p1, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 109
    .line 110
    .line 111
    iput v3, p0, Lbta;->a:I

    .line 112
    .line 113
    invoke-static {p1, p0}, Lacyz;->q(Lycb;Lacvx;)Ljava/lang/Object;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    if-eq p1, v5, :cond_8

    .line 118
    .line 119
    :goto_0
    check-cast p1, Ljava/lang/Boolean;
    :try_end_1
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_0

    .line 120
    .line 121
    goto :goto_1

    .line 122
    :catch_0
    move-exception v0

    .line 123
    move-object p1, v0

    .line 124
    sget-object v0, Lsyv;->a:Lxhg;

    .line 125
    .line 126
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 127
    .line 128
    .line 129
    move-result-object v0

    .line 130
    check-cast v0, Lxhd;

    .line 131
    .line 132
    invoke-interface {v0, p1}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    const/16 v0, 0x1f6

    .line 137
    .line 138
    const-string v1, "EligibilityChecker.kt"

    .line 139
    .line 140
    const-string v3, "com/google/android/libraries/inputmethod/voice/smartdictation/service/keyboardstate/EligibilityChecker"

    .line 141
    .line 142
    const-string v4, "checkModelsEligibility$<anonymous>"

    .line 143
    .line 144
    invoke-interface {p1, v3, v4, v0, v1}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p1

    .line 148
    check-cast p1, Lxhd;

    .line 149
    .line 150
    iget-object v0, p0, Lbta;->c:Ljava/lang/Object;

    .line 151
    .line 152
    const-string v1, "Failed to request download of data files for %s [SD]"

    .line 153
    .line 154
    invoke-interface {p1, v1, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    sget-object p1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 158
    .line 159
    :goto_1
    if-nez p1, :cond_5

    .line 160
    .line 161
    invoke-static {}, Lacyo;->g()V

    .line 162
    .line 163
    .line 164
    :cond_5
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 165
    .line 166
    .line 167
    move-result p1

    .line 168
    if-eqz p1, :cond_9

    .line 169
    .line 170
    iget-object p1, p0, Lbta;->b:Ljava/lang/Object;

    .line 171
    .line 172
    check-cast p1, Lsyv;

    .line 173
    .line 174
    iget-object p1, p1, Lsyv;->d:Labso;

    .line 175
    .line 176
    invoke-interface {p1}, Labso;->get()Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    check-cast p1, Lsl;

    .line 181
    .line 182
    iput v2, p0, Lbta;->a:I

    .line 183
    .line 184
    iget-object p1, p1, Lsl;->a:Ljava/lang/Object;

    .line 185
    .line 186
    check-cast p1, Lsxq;

    .line 187
    .line 188
    invoke-virtual {p1}, Lsxq;->a()Lsxo;

    .line 189
    .line 190
    .line 191
    move-result-object p1

    .line 192
    if-eqz p1, :cond_6

    .line 193
    .line 194
    invoke-virtual {p1, p0}, Lsxo;->a(Lacvx;)Ljava/lang/Object;

    .line 195
    .line 196
    .line 197
    move-result-object p0

    .line 198
    sget-object p1, Lacwf;->a:Lacwf;

    .line 199
    .line 200
    if-eq p0, p1, :cond_7

    .line 201
    .line 202
    :cond_6
    sget-object p0, Lactx;->a:Lactx;

    .line 203
    .line 204
    :cond_7
    if-ne p0, v5, :cond_9

    .line 205
    .line 206
    :cond_8
    move-object p1, v5

    .line 207
    return-object p1

    .line 208
    :cond_9
    :goto_2
    sget-object p1, Lactx;->a:Lactx;

    .line 209
    .line 210
    return-object p1

    .line 211
    :cond_a
    sget-object v0, Lacwf;->a:Lacwf;

    .line 212
    .line 213
    iget v1, p0, Lbta;->a:I

    .line 214
    .line 215
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    if-nez v1, :cond_b

    .line 219
    .line 220
    iget-object p1, p0, Lbta;->c:Ljava/lang/Object;

    .line 221
    .line 222
    iget-object v1, p0, Lbta;->b:Ljava/lang/Object;

    .line 223
    .line 224
    new-instance v2, Lnyu;

    .line 225
    .line 226
    invoke-direct {v2, v1, v4}, Lnyu;-><init>(Lacxw;Lacvx;)V

    .line 227
    .line 228
    .line 229
    sget v1, Ladhz;->a:I

    .line 230
    .line 231
    new-instance v1, Ladjt;

    .line 232
    .line 233
    invoke-direct {v1, v2, p1}, Ladjt;-><init>(Lacxx;Ladhd;)V

    .line 234
    .line 235
    .line 236
    sget-object p1, Ladcx;->b:Ladcf;

    .line 237
    .line 238
    invoke-static {v1, p1}, Laegz;->x(Ladhd;Lacwc;)Ladhd;

    .line 239
    .line 240
    .line 241
    move-result-object p1

    .line 242
    iget-object v1, p0, Lbta;->d:Ljava/lang/Object;

    .line 243
    .line 244
    new-instance v2, Lnyv;

    .line 245
    .line 246
    invoke-direct {v2, v1, v6}, Lnyv;-><init>(Ljava/lang/Object;I)V

    .line 247
    .line 248
    .line 249
    iput v3, p0, Lbta;->a:I

    .line 250
    .line 251
    invoke-interface {p1, v2, p0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 252
    .line 253
    .line 254
    move-result-object p0

    .line 255
    if-eq p0, v0, :cond_10

    .line 256
    .line 257
    :cond_b
    sget-object p1, Lactx;->a:Lactx;

    .line 258
    .line 259
    return-object p1

    .line 260
    :cond_c
    sget-object v0, Lacwf;->a:Lacwf;

    .line 261
    .line 262
    iget v1, p0, Lbta;->a:I

    .line 263
    .line 264
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 265
    .line 266
    .line 267
    if-nez v1, :cond_d

    .line 268
    .line 269
    iget-object p1, p0, Lbta;->c:Ljava/lang/Object;

    .line 270
    .line 271
    iget-object v1, p0, Lbta;->d:Ljava/lang/Object;

    .line 272
    .line 273
    iget-object v2, p0, Lbta;->b:Ljava/lang/Object;

    .line 274
    .line 275
    check-cast v1, Ldbg;

    .line 276
    .line 277
    check-cast p1, Llut;

    .line 278
    .line 279
    invoke-virtual {p1, v1}, Llut;->M(Ldbg;)Ladhd;

    .line 280
    .line 281
    .line 282
    move-result-object p1

    .line 283
    new-instance v4, Lsfj;

    .line 284
    .line 285
    invoke-direct {v4, v2, v1, v3}, Lsfj;-><init>(Lcze;Ldbg;I)V

    .line 286
    .line 287
    .line 288
    iput v3, p0, Lbta;->a:I

    .line 289
    .line 290
    invoke-interface {p1, v4, p0}, Ladhd;->jS(Ladhe;Lacvx;)Ljava/lang/Object;

    .line 291
    .line 292
    .line 293
    move-result-object p0

    .line 294
    if-eq p0, v0, :cond_10

    .line 295
    .line 296
    :cond_d
    sget-object p1, Lactx;->a:Lactx;

    .line 297
    .line 298
    return-object p1

    .line 299
    :cond_e
    sget-object v0, Lacwf;->a:Lacwf;

    .line 300
    .line 301
    iget v1, p0, Lbta;->a:I

    .line 302
    .line 303
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 304
    .line 305
    .line 306
    if-eqz v1, :cond_f

    .line 307
    .line 308
    if-ne v1, v3, :cond_1a

    .line 309
    .line 310
    move-object v9, p0

    .line 311
    goto :goto_3

    .line 312
    :cond_f
    iget-object p1, p0, Lbta;->d:Ljava/lang/Object;

    .line 313
    .line 314
    iget-object v1, p0, Lbta;->c:Ljava/lang/Object;

    .line 315
    .line 316
    iget-object v7, p0, Lbta;->b:Ljava/lang/Object;

    .line 317
    .line 318
    iput v3, p0, Lbta;->a:I

    .line 319
    .line 320
    check-cast p1, Lcyp;

    .line 321
    .line 322
    iget-object v8, p1, Lcyp;->l:Lvet;

    .line 323
    .line 324
    iget-object v5, p1, Lcyp;->a:Ldbg;

    .line 325
    .line 326
    iget-object v4, p1, Lcyp;->b:Landroid/content/Context;

    .line 327
    .line 328
    move-object v6, v1

    .line 329
    check-cast v6, Lcvx;

    .line 330
    .line 331
    move-object v9, p0

    .line 332
    invoke-static/range {v4 .. v9}, Ldcm;->a(Landroid/content/Context;Ldbg;Lcvx;Lcvq;Lvet;Lacvx;)Ljava/lang/Object;

    .line 333
    .line 334
    .line 335
    move-result-object p0

    .line 336
    if-eq p0, v0, :cond_10

    .line 337
    .line 338
    :goto_3
    sget-object p0, Lcyr;->a:Ljava/lang/String;

    .line 339
    .line 340
    invoke-static {}, Lcvy;->b()V

    .line 341
    .line 342
    .line 343
    iget-object p0, v9, Lbta;->c:Ljava/lang/Object;

    .line 344
    .line 345
    check-cast p0, Lcvx;

    .line 346
    .line 347
    invoke-virtual {p0}, Lcvx;->b()Lycb;

    .line 348
    .line 349
    .line 350
    move-result-object p1

    .line 351
    const-string v1, "startWork(...)"

    .line 352
    .line 353
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 354
    .line 355
    .line 356
    iput v2, v9, Lbta;->a:I

    .line 357
    .line 358
    invoke-static {p1, p0, v9}, Lcyr;->a(Lycb;Lcvx;Lacvx;)Ljava/lang/Object;

    .line 359
    .line 360
    .line 361
    move-result-object p1

    .line 362
    if-ne p1, v0, :cond_1a

    .line 363
    .line 364
    :cond_10
    move-object p1, v0

    .line 365
    return-object p1

    .line 366
    :cond_11
    move-object v9, p0

    .line 367
    sget-object p0, Lacwf;->a:Lacwf;

    .line 368
    .line 369
    iget v0, v9, Lbta;->a:I

    .line 370
    .line 371
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 372
    .line 373
    .line 374
    if-nez v0, :cond_1a

    .line 375
    .line 376
    iget-object p1, v9, Lbta;->c:Ljava/lang/Object;

    .line 377
    .line 378
    iget-object v0, v9, Lbta;->b:Ljava/lang/Object;

    .line 379
    .line 380
    new-instance v1, Lbts;

    .line 381
    .line 382
    check-cast v0, Lbua;

    .line 383
    .line 384
    check-cast p1, Lbup;

    .line 385
    .line 386
    invoke-direct {v1, p1, v0, v4, v3}, Lbts;-><init>(Lbup;Lbua;Lacvx;I)V

    .line 387
    .line 388
    .line 389
    iput v3, v9, Lbta;->a:I

    .line 390
    .line 391
    invoke-static {v1, v9}, Lccz;->m(Lacxs;Lacvx;)Ljava/lang/Object;

    .line 392
    .line 393
    .line 394
    move-result-object p1

    .line 395
    if-ne p1, p0, :cond_1a

    .line 396
    .line 397
    goto/16 :goto_5

    .line 398
    .line 399
    :cond_12
    move-object v9, p0

    .line 400
    sget-object p0, Lacwf;->a:Lacwf;

    .line 401
    .line 402
    iget v0, v9, Lbta;->a:I

    .line 403
    .line 404
    if-eqz v0, :cond_14

    .line 405
    .line 406
    if-eq v0, v3, :cond_13

    .line 407
    .line 408
    if-ne v0, v2, :cond_13

    .line 409
    .line 410
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 411
    .line 412
    .line 413
    goto :goto_4

    .line 414
    :cond_13
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 415
    .line 416
    .line 417
    goto :goto_6

    .line 418
    :cond_14
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 419
    .line 420
    .line 421
    iget-object p1, v9, Lbta;->b:Ljava/lang/Object;

    .line 422
    .line 423
    check-cast p1, Lbua;

    .line 424
    .line 425
    iget-object v0, p1, Lbua;->i:Llhc;

    .line 426
    .line 427
    invoke-virtual {v0}, Llhc;->v()Lbut;

    .line 428
    .line 429
    .line 430
    move-result-object v0

    .line 431
    instance-of v4, v0, Lbsi;

    .line 432
    .line 433
    if-eqz v4, :cond_15

    .line 434
    .line 435
    iget-object v0, v9, Lbta;->c:Ljava/lang/Object;

    .line 436
    .line 437
    iget-object v1, v9, Lbta;->d:Ljava/lang/Object;

    .line 438
    .line 439
    iput v3, v9, Lbta;->a:I

    .line 440
    .line 441
    check-cast v0, Lvet;

    .line 442
    .line 443
    iget-object v2, v0, Lvet;->b:Ljava/lang/Object;

    .line 444
    .line 445
    iget-object v0, v0, Lvet;->e:Ljava/lang/Object;

    .line 446
    .line 447
    check-cast v1, Lair;

    .line 448
    .line 449
    invoke-virtual {p1, v0, v2, v1, v9}, Lbua;->l(Lacxw;Lacwc;Lair;Lacvx;)Ljava/lang/Object;

    .line 450
    .line 451
    .line 452
    move-result-object p1

    .line 453
    if-ne p1, p0, :cond_1a

    .line 454
    .line 455
    goto :goto_5

    .line 456
    :cond_15
    instance-of v3, v0, Lbun;

    .line 457
    .line 458
    if-nez v3, :cond_18

    .line 459
    .line 460
    instance-of v3, v0, Lbuw;

    .line 461
    .line 462
    if-nez v3, :cond_18

    .line 463
    .line 464
    instance-of p0, v0, Lbul;

    .line 465
    .line 466
    if-nez p0, :cond_17

    .line 467
    .line 468
    instance-of p0, v0, Lbum;

    .line 469
    .line 470
    if-eqz p0, :cond_16

    .line 471
    .line 472
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 473
    .line 474
    const-string p1, "This is a bug in DataStore. Please file a bug at: https://issuetracker.google.com/issues/new?component=907884&template=1466542"

    .line 475
    .line 476
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 477
    .line 478
    .line 479
    throw p0

    .line 480
    :cond_16
    new-instance p0, Lacti;

    .line 481
    .line 482
    invoke-direct {p0}, Lacti;-><init>()V

    .line 483
    .line 484
    .line 485
    throw p0

    .line 486
    :cond_17
    check-cast v0, Lbul;

    .line 487
    .line 488
    iget-object p0, v0, Lbul;->a:Ljava/lang/Throwable;

    .line 489
    .line 490
    throw p0

    .line 491
    :cond_18
    iget-object v3, v9, Lbta;->c:Ljava/lang/Object;

    .line 492
    .line 493
    check-cast v3, Lvet;

    .line 494
    .line 495
    iget-object v3, v3, Lvet;->d:Ljava/lang/Object;

    .line 496
    .line 497
    if-ne v0, v3, :cond_1b

    .line 498
    .line 499
    iput v2, v9, Lbta;->a:I

    .line 500
    .line 501
    invoke-virtual {p1, v9}, Lbua;->j(Lacvx;)Ljava/lang/Object;

    .line 502
    .line 503
    .line 504
    move-result-object p1

    .line 505
    if-eq p1, p0, :cond_19

    .line 506
    .line 507
    :goto_4
    iget-object p1, v9, Lbta;->b:Ljava/lang/Object;

    .line 508
    .line 509
    iget-object v0, v9, Lbta;->c:Ljava/lang/Object;

    .line 510
    .line 511
    iget-object v2, v9, Lbta;->d:Ljava/lang/Object;

    .line 512
    .line 513
    iput v1, v9, Lbta;->a:I

    .line 514
    .line 515
    check-cast v0, Lvet;

    .line 516
    .line 517
    iget-object v1, v0, Lvet;->b:Ljava/lang/Object;

    .line 518
    .line 519
    iget-object v0, v0, Lvet;->e:Ljava/lang/Object;

    .line 520
    .line 521
    check-cast v2, Lair;

    .line 522
    .line 523
    check-cast p1, Lbua;

    .line 524
    .line 525
    invoke-virtual {p1, v0, v1, v2, v9}, Lbua;->l(Lacxw;Lacwc;Lair;Lacvx;)Ljava/lang/Object;

    .line 526
    .line 527
    .line 528
    move-result-object p1

    .line 529
    if-ne p1, p0, :cond_1a

    .line 530
    .line 531
    :cond_19
    :goto_5
    move-object p1, p0

    .line 532
    :cond_1a
    :goto_6
    return-object p1

    .line 533
    :cond_1b
    check-cast v0, Lbun;

    .line 534
    .line 535
    iget-object p0, v0, Lbun;->a:Ljava/lang/Throwable;

    .line 536
    .line 537
    throw p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 6

    .line 1
    iget p1, p0, Lbta;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_5

    .line 4
    .line 5
    const/4 v0, 0x1

    .line 6
    if-eq p1, v0, :cond_4

    .line 7
    .line 8
    const/4 v0, 0x2

    .line 9
    if-eq p1, v0, :cond_3

    .line 10
    .line 11
    const/4 v0, 0x3

    .line 12
    if-eq p1, v0, :cond_2

    .line 13
    .line 14
    const/4 v0, 0x4

    .line 15
    if-eq p1, v0, :cond_1

    .line 16
    .line 17
    const/4 v0, 0x5

    .line 18
    if-eq p1, v0, :cond_0

    .line 19
    .line 20
    iget-object p1, p0, Lbta;->d:Ljava/lang/Object;

    .line 21
    .line 22
    iget-object v2, p0, Lbta;->c:Ljava/lang/Object;

    .line 23
    .line 24
    iget-object v3, p0, Lbta;->b:Ljava/lang/Object;

    .line 25
    .line 26
    new-instance v0, Lbta;

    .line 27
    .line 28
    move-object v1, p1

    .line 29
    check-cast v1, Ladjt;

    .line 30
    .line 31
    const/4 v5, 0x6

    .line 32
    move-object v4, p2

    .line 33
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Ladjt;Ladhe;Ljava/lang/Object;Lacvx;I)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    move-object v4, p2

    .line 38
    iget-object p1, p0, Lbta;->b:Ljava/lang/Object;

    .line 39
    .line 40
    iget-object p2, p0, Lbta;->d:Ljava/lang/Object;

    .line 41
    .line 42
    iget-object p0, p0, Lbta;->c:Ljava/lang/Object;

    .line 43
    .line 44
    new-instance v0, Lbta;

    .line 45
    .line 46
    move-object v3, p0

    .line 47
    check-cast v3, Ljava/lang/String;

    .line 48
    .line 49
    move-object v2, p2

    .line 50
    check-cast v2, Ljava/util/Locale;

    .line 51
    .line 52
    move-object v1, p1

    .line 53
    check-cast v1, Lsyv;

    .line 54
    .line 55
    const/4 v5, 0x5

    .line 56
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Lsyv;Ljava/util/Locale;Ljava/lang/String;Lacvx;I)V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_1
    move-object v4, p2

    .line 61
    new-instance v0, Lbta;

    .line 62
    .line 63
    iget-object v1, p0, Lbta;->c:Ljava/lang/Object;

    .line 64
    .line 65
    iget-object v2, p0, Lbta;->b:Ljava/lang/Object;

    .line 66
    .line 67
    iget-object p0, p0, Lbta;->d:Ljava/lang/Object;

    .line 68
    .line 69
    move-object v3, p0

    .line 70
    check-cast v3, Ladjd;

    .line 71
    .line 72
    const/4 v5, 0x4

    .line 73
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Ladhd;Lacxw;Ladjd;Lacvx;I)V

    .line 74
    .line 75
    .line 76
    goto :goto_0

    .line 77
    :cond_2
    move-object v4, p2

    .line 78
    iget-object p1, p0, Lbta;->c:Ljava/lang/Object;

    .line 79
    .line 80
    iget-object p2, p0, Lbta;->d:Ljava/lang/Object;

    .line 81
    .line 82
    iget-object v3, p0, Lbta;->b:Ljava/lang/Object;

    .line 83
    .line 84
    new-instance v0, Lbta;

    .line 85
    .line 86
    move-object v2, p2

    .line 87
    check-cast v2, Ldbg;

    .line 88
    .line 89
    move-object v1, p1

    .line 90
    check-cast v1, Llut;

    .line 91
    .line 92
    const/4 v5, 0x3

    .line 93
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Llut;Ldbg;Lcze;Lacvx;I)V

    .line 94
    .line 95
    .line 96
    goto :goto_0

    .line 97
    :cond_3
    move-object v4, p2

    .line 98
    iget-object p1, p0, Lbta;->d:Ljava/lang/Object;

    .line 99
    .line 100
    iget-object p2, p0, Lbta;->c:Ljava/lang/Object;

    .line 101
    .line 102
    iget-object v3, p0, Lbta;->b:Ljava/lang/Object;

    .line 103
    .line 104
    new-instance v0, Lbta;

    .line 105
    .line 106
    move-object v2, p2

    .line 107
    check-cast v2, Lcvx;

    .line 108
    .line 109
    move-object v1, p1

    .line 110
    check-cast v1, Lcyp;

    .line 111
    .line 112
    const/4 v5, 0x2

    .line 113
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Lcyp;Lcvx;Lcvq;Lacvx;I)V

    .line 114
    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_4
    move-object v4, p2

    .line 118
    iget-object p1, p0, Lbta;->b:Ljava/lang/Object;

    .line 119
    .line 120
    iget-object p2, p0, Lbta;->d:Ljava/lang/Object;

    .line 121
    .line 122
    iget-object p0, p0, Lbta;->c:Ljava/lang/Object;

    .line 123
    .line 124
    new-instance v0, Lbta;

    .line 125
    .line 126
    move-object v3, p0

    .line 127
    check-cast v3, Lbup;

    .line 128
    .line 129
    move-object v2, p2

    .line 130
    check-cast v2, Lair;

    .line 131
    .line 132
    move-object v1, p1

    .line 133
    check-cast v1, Lbua;

    .line 134
    .line 135
    const/4 v5, 0x1

    .line 136
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Lbua;Lair;Lbup;Lacvx;I)V

    .line 137
    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_5
    move-object v4, p2

    .line 141
    iget-object p1, p0, Lbta;->b:Ljava/lang/Object;

    .line 142
    .line 143
    iget-object p2, p0, Lbta;->c:Ljava/lang/Object;

    .line 144
    .line 145
    iget-object p0, p0, Lbta;->d:Ljava/lang/Object;

    .line 146
    .line 147
    new-instance v0, Lbta;

    .line 148
    .line 149
    move-object v3, p0

    .line 150
    check-cast v3, Lair;

    .line 151
    .line 152
    move-object v2, p2

    .line 153
    check-cast v2, Lvet;

    .line 154
    .line 155
    move-object v1, p1

    .line 156
    check-cast v1, Lbua;

    .line 157
    .line 158
    const/4 v5, 0x0

    .line 159
    invoke-direct/range {v0 .. v5}, Lbta;-><init>(Lbua;Lvet;Lair;Lacvx;I)V

    .line 160
    .line 161
    .line 162
    :goto_0
    return-object v0
.end method
