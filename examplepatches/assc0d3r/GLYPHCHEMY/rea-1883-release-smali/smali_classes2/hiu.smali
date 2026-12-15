.class public final Lhiu;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lhit;

.field private final c:Lfyq;

.field private final d:Ljava/util/function/Supplier;

.field private final f:Lhin;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingSlicingStrategy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhiu;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lhit;Lhin;Lfyq;Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lhiu;->b:Lhit;

    .line 5
    .line 6
    iput-object p2, p0, Lhiu;->f:Lhin;

    .line 7
    .line 8
    iput-object p3, p0, Lhiu;->c:Lfyq;

    .line 9
    .line 10
    iput-object p4, p0, Lhiu;->d:Ljava/util/function/Supplier;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Luhz;Lukc;Lucn;)Luhw;
    .locals 11

    .line 1
    const-string p3, "useForeground"

    .line 2
    .line 3
    const/4 v0, 0x1

    .line 4
    invoke-virtual {p2, p3, v0}, Lukc;->e(Ljava/lang/String;Z)Z

    .line 5
    .line 6
    .line 7
    move-result p2

    .line 8
    sget-object p3, Lhiu;->a:Lxhg;

    .line 9
    .line 10
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    check-cast v1, Lxhd;

    .line 15
    .line 16
    const/16 v2, 0x2c

    .line 17
    .line 18
    const-string v3, "com/google/android/apps/inputmethod/libs/handwriting/superpacks/HandwritingSlicingStrategy"

    .line 19
    .line 20
    const-string v4, "getSlices"

    .line 21
    .line 22
    const-string v5, "HandwritingSlicingStrategy.java"

    .line 23
    .line 24
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Lxhd;

    .line 29
    .line 30
    const-string v2, "getSlices(): %s useForeground=%b"

    .line 31
    .line 32
    invoke-interface {v1, v2, p1, p2}, Lxhd;->J(Ljava/lang/String;Ljava/lang/Object;Z)V

    .line 33
    .line 34
    .line 35
    iget-object v1, p0, Lhiu;->c:Lfyq;

    .line 36
    .line 37
    invoke-interface {v1}, Lfyq;->a()Z

    .line 38
    .line 39
    .line 40
    move-result v1

    .line 41
    const/4 v2, 0x2

    .line 42
    if-eqz v1, :cond_0

    .line 43
    .line 44
    if-nez p2, :cond_0

    .line 45
    .line 46
    move v6, v0

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    move v6, v2

    .line 49
    :goto_0
    if-eqz v1, :cond_1

    .line 50
    .line 51
    if-nez p2, :cond_2

    .line 52
    .line 53
    move v0, v2

    .line 54
    goto :goto_1

    .line 55
    :cond_1
    const/4 v0, 0x0

    .line 56
    :cond_2
    :goto_1
    iget-object p2, p0, Lhiu;->f:Lhin;

    .line 57
    .line 58
    invoke-static {}, Luhw;->e()Luhv;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    new-instance v7, Ljava/util/HashSet;

    .line 63
    .line 64
    invoke-direct {v7}, Ljava/util/HashSet;-><init>()V

    .line 65
    .line 66
    .line 67
    invoke-virtual {p1}, Luhz;->j()Ljava/util/Set;

    .line 68
    .line 69
    .line 70
    move-result-object v8

    .line 71
    check-cast v8, Lxeg;

    .line 72
    .line 73
    invoke-virtual {v8}, Lxeg;->k()Lxfo;

    .line 74
    .line 75
    .line 76
    move-result-object v8

    .line 77
    :goto_2
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 78
    .line 79
    .line 80
    move-result v9

    .line 81
    if-eqz v9, :cond_3

    .line 82
    .line 83
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v9

    .line 87
    check-cast v9, Ljava/lang/String;

    .line 88
    .line 89
    invoke-virtual {v7, v9}, Ljava/util/HashSet;->add(Ljava/lang/Object;)Z

    .line 90
    .line 91
    .line 92
    goto :goto_2

    .line 93
    :cond_3
    invoke-static {v7}, Lhjc;->d(Ljava/util/Set;)Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v7

    .line 97
    if-eqz v7, :cond_4

    .line 98
    .line 99
    invoke-static {}, Luls;->g()Lulr;

    .line 100
    .line 101
    .line 102
    move-result-object v8

    .line 103
    invoke-virtual {p1, v7}, Luhz;->h(Ljava/lang/String;)Lulo;

    .line 104
    .line 105
    .line 106
    move-result-object v7

    .line 107
    invoke-virtual {v8, v7}, Lulr;->f(Lulo;)V

    .line 108
    .line 109
    .line 110
    invoke-virtual {v8, v2}, Lulr;->d(I)V

    .line 111
    .line 112
    .line 113
    invoke-virtual {v8, v0}, Lulr;->g(I)V

    .line 114
    .line 115
    .line 116
    invoke-virtual {v8}, Lulr;->a()Luls;

    .line 117
    .line 118
    .line 119
    move-result-object v2

    .line 120
    invoke-virtual {v1, v2}, Luhv;->c(Luls;)V

    .line 121
    .line 122
    .line 123
    :cond_4
    new-instance v2, Ljava/util/HashSet;

    .line 124
    .line 125
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 126
    .line 127
    .line 128
    iget-object v7, p0, Lhiu;->d:Ljava/util/function/Supplier;

    .line 129
    .line 130
    invoke-static {v7}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object v7

    .line 134
    check-cast v7, Ljava/util/Set;

    .line 135
    .line 136
    invoke-interface {v7}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 137
    .line 138
    .line 139
    move-result-object v7

    .line 140
    :goto_3
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result v8

    .line 144
    if-eqz v8, :cond_8

    .line 145
    .line 146
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object v8

    .line 150
    check-cast v8, Lskw;

    .line 151
    .line 152
    iget-object v9, p0, Lhiu;->b:Lhit;

    .line 153
    .line 154
    invoke-virtual {v9, v8}, Lhix;->h(Lskw;)Lhjh;

    .line 155
    .line 156
    .line 157
    move-result-object v9

    .line 158
    if-nez v9, :cond_5

    .line 159
    .line 160
    invoke-virtual {p3}, Lxgw;->c()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object v9

    .line 164
    check-cast v9, Lxhd;

    .line 165
    .line 166
    const/16 v10, 0x55

    .line 167
    .line 168
    invoke-interface {v9, v3, v4, v10, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v9

    .line 172
    check-cast v9, Lxhd;

    .line 173
    .line 174
    const-string v10, "getSlices(): packMapping unavailable for %s"

    .line 175
    .line 176
    invoke-interface {v9, v10, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 177
    .line 178
    .line 179
    goto :goto_5

    .line 180
    :cond_5
    new-instance v8, Ljava/util/HashSet;

    .line 181
    .line 182
    invoke-direct {v8}, Ljava/util/HashSet;-><init>()V

    .line 183
    .line 184
    .line 185
    invoke-virtual {p2, v9, v8, v8}, Lhin;->a(Lhjh;Ljava/util/Set;Ljava/util/Set;)V

    .line 186
    .line 187
    .line 188
    invoke-interface {v8}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 189
    .line 190
    .line 191
    move-result-object v8

    .line 192
    :goto_4
    invoke-interface {v8}, Ljava/util/Iterator;->hasNext()Z

    .line 193
    .line 194
    .line 195
    move-result v9

    .line 196
    if-eqz v9, :cond_7

    .line 197
    .line 198
    invoke-interface {v8}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    move-result-object v9

    .line 202
    check-cast v9, Ljava/lang/String;

    .line 203
    .line 204
    invoke-virtual {p1}, Luhz;->j()Ljava/util/Set;

    .line 205
    .line 206
    .line 207
    move-result-object v10

    .line 208
    invoke-interface {v10, v9}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 209
    .line 210
    .line 211
    move-result v10

    .line 212
    if-eqz v10, :cond_6

    .line 213
    .line 214
    invoke-interface {v2, v9}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 215
    .line 216
    .line 217
    move-result v10

    .line 218
    if-eqz v10, :cond_6

    .line 219
    .line 220
    invoke-static {}, Luls;->g()Lulr;

    .line 221
    .line 222
    .line 223
    move-result-object v10

    .line 224
    invoke-virtual {p1, v9}, Luhz;->h(Ljava/lang/String;)Lulo;

    .line 225
    .line 226
    .line 227
    move-result-object v9

    .line 228
    invoke-virtual {v10, v9}, Lulr;->f(Lulo;)V

    .line 229
    .line 230
    .line 231
    invoke-virtual {v10, v6}, Lulr;->d(I)V

    .line 232
    .line 233
    .line 234
    invoke-virtual {v10, v0}, Lulr;->g(I)V

    .line 235
    .line 236
    .line 237
    invoke-virtual {v10}, Lulr;->a()Luls;

    .line 238
    .line 239
    .line 240
    move-result-object v9

    .line 241
    invoke-virtual {v1, v9}, Luhv;->c(Luls;)V

    .line 242
    .line 243
    .line 244
    :cond_6
    goto :goto_4

    .line 245
    :cond_7
    :goto_5
    goto :goto_3

    .line 246
    :cond_8
    invoke-virtual {v1}, Luhv;->a()Luhw;

    .line 247
    .line 248
    .line 249
    move-result-object p0

    .line 250
    invoke-virtual {p3}, Lxgw;->b()Lxhu;

    .line 251
    .line 252
    .line 253
    move-result-object p1

    .line 254
    check-cast p1, Lxhd;

    .line 255
    .line 256
    const/16 p2, 0x67

    .line 257
    .line 258
    invoke-interface {p1, v3, v4, p2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 259
    .line 260
    .line 261
    move-result-object p1

    .line 262
    check-cast p1, Lxhd;

    .line 263
    .line 264
    const-string p2, "getSlices(): result %s"

    .line 265
    .line 266
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 267
    .line 268
    .line 269
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "HWSlicingStrategy"

    .line 2
    .line 3
    return-object p0
.end method
