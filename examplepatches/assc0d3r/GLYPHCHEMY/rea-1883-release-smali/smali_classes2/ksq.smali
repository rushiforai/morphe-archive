.class public final Lksq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Luhx;


# static fields
.field private static final a:Lxhg;


# instance fields
.field private final b:Lfyq;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackSlicingStrategy"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lksq;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lfyq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lksq;->b:Lfyq;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final b(Luhz;Lukc;Lucn;)Luhw;
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    const-string v2, "LANGUAGE_TAGS"

    .line 6
    .line 7
    invoke-virtual {v1, v2}, Lukc;->c(Ljava/lang/String;)Ljava/util/List;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-static {v2}, Lpjh;->aZ(Ljava/util/Collection;)Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    const-string v4, "getSlices"

    .line 16
    .line 17
    const-string v5, "com/google/android/apps/inputmethod/libs/voiceime/backend/SpeechPackSlicingStrategy"

    .line 18
    .line 19
    const-string v6, "SpeechPackSlicingStrategy.java"

    .line 20
    .line 21
    if-eqz v3, :cond_0

    .line 22
    .line 23
    sget-object v0, Lksq;->a:Lxhg;

    .line 24
    .line 25
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    check-cast v0, Lxhd;

    .line 30
    .line 31
    const/16 v1, 0x2d

    .line 32
    .line 33
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    const-string v1, "getSlices() : Received null or empty languageTags."

    .line 40
    .line 41
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 42
    .line 43
    .line 44
    sget-object v0, Luhw;->d:Luhw;

    .line 45
    .line 46
    return-object v0

    .line 47
    :cond_0
    const-string v3, "FORCE_UPDATES"

    .line 48
    .line 49
    const/4 v7, 0x0

    .line 50
    invoke-virtual {v1, v3, v7}, Lukc;->e(Ljava/lang/String;Z)Z

    .line 51
    .line 52
    .line 53
    move-result v8

    .line 54
    sget-object v9, Lksq;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object v10

    .line 60
    check-cast v10, Lxhd;

    .line 61
    .line 62
    const/16 v11, 0x32

    .line 63
    .line 64
    invoke-interface {v10, v5, v4, v11, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object v10

    .line 68
    check-cast v10, Lxhd;

    .line 69
    .line 70
    const-string v11, "getSlices() : ForceUpdates = %b : LanguageTags = %s"

    .line 71
    .line 72
    invoke-interface {v10, v11, v8, v2}, Lxhd;->M(Ljava/lang/String;ZLjava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    invoke-static {}, Luhw;->e()Luhv;

    .line 76
    .line 77
    .line 78
    move-result-object v8

    .line 79
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 80
    .line 81
    .line 82
    move-result-object v2

    .line 83
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 84
    .line 85
    .line 86
    move-result v10

    .line 87
    if-eqz v10, :cond_7

    .line 88
    .line 89
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 90
    .line 91
    .line 92
    move-result-object v10

    .line 93
    check-cast v10, Lskw;

    .line 94
    .line 95
    invoke-virtual/range {p1 .. p1}, Luhz;->i()Ljava/util/Collection;

    .line 96
    .line 97
    .line 98
    move-result-object v11

    .line 99
    invoke-static {v11, v10}, Lksr;->b(Ljava/util/Collection;Lskw;)Lulo;

    .line 100
    .line 101
    .line 102
    move-result-object v11

    .line 103
    if-nez v11, :cond_1

    .line 104
    .line 105
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 106
    .line 107
    .line 108
    move-result-object v11

    .line 109
    check-cast v11, Lxhd;

    .line 110
    .line 111
    const/16 v12, 0x3b

    .line 112
    .line 113
    invoke-interface {v11, v5, v4, v12, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v11

    .line 117
    check-cast v11, Lxhd;

    .line 118
    .line 119
    const-string v12, "getSlices() : No pack manifest found for %s"

    .line 120
    .line 121
    invoke-interface {v11, v12, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 122
    .line 123
    .line 124
    goto :goto_4

    .line 125
    :cond_1
    invoke-static {}, Luls;->g()Lulr;

    .line 126
    .line 127
    .line 128
    move-result-object v10

    .line 129
    invoke-virtual {v10, v11}, Lulr;->f(Lulo;)V

    .line 130
    .line 131
    .line 132
    invoke-virtual {v1, v3, v7}, Lukc;->e(Ljava/lang/String;Z)Z

    .line 133
    .line 134
    .line 135
    move-result v11

    .line 136
    const/4 v12, 0x2

    .line 137
    const/4 v13, 0x1

    .line 138
    if-eqz v11, :cond_3

    .line 139
    .line 140
    iget-object v11, v0, Lksq;->b:Lfyq;

    .line 141
    .line 142
    invoke-interface {v11}, Lfyq;->a()Z

    .line 143
    .line 144
    .line 145
    move-result v11

    .line 146
    if-eq v13, v11, :cond_2

    .line 147
    .line 148
    move v13, v12

    .line 149
    :cond_2
    move v11, v13

    .line 150
    move v13, v12

    .line 151
    goto :goto_3

    .line 152
    :cond_3
    const-string v11, "FOREGROUND"

    .line 153
    .line 154
    invoke-virtual {v1, v11, v7}, Lukc;->e(Ljava/lang/String;Z)Z

    .line 155
    .line 156
    .line 157
    move-result v11

    .line 158
    if-eqz v11, :cond_4

    .line 159
    .line 160
    iget-object v11, v0, Lksq;->b:Lfyq;

    .line 161
    .line 162
    invoke-interface {v11}, Lfyq;->a()Z

    .line 163
    .line 164
    .line 165
    move-result v11

    .line 166
    if-eqz v11, :cond_4

    .line 167
    .line 168
    move v11, v13

    .line 169
    goto :goto_1

    .line 170
    :cond_4
    move v11, v12

    .line 171
    :goto_1
    const-string v14, "WIFI_ONLY"

    .line 172
    .line 173
    invoke-virtual {v1, v14, v13}, Lukc;->e(Ljava/lang/String;Z)Z

    .line 174
    .line 175
    .line 176
    move-result v14

    .line 177
    if-eq v13, v14, :cond_5

    .line 178
    .line 179
    move v14, v12

    .line 180
    goto :goto_2

    .line 181
    :cond_5
    move v14, v13

    .line 182
    :goto_2
    const-string v15, "CHARGING_ONLY"

    .line 183
    .line 184
    invoke-virtual {v1, v15, v13}, Lukc;->e(Ljava/lang/String;Z)Z

    .line 185
    .line 186
    .line 187
    move-result v15

    .line 188
    if-eq v13, v15, :cond_6

    .line 189
    .line 190
    move v13, v12

    .line 191
    :cond_6
    move v12, v14

    .line 192
    :goto_3
    invoke-virtual {v10, v11}, Lulr;->g(I)V

    .line 193
    .line 194
    .line 195
    invoke-virtual {v10, v12}, Lulr;->d(I)V

    .line 196
    .line 197
    .line 198
    invoke-virtual {v10, v13}, Lulr;->c(I)V

    .line 199
    .line 200
    .line 201
    invoke-virtual {v10}, Lulr;->a()Luls;

    .line 202
    .line 203
    .line 204
    move-result-object v10

    .line 205
    invoke-virtual {v8, v10}, Luhv;->c(Luls;)V

    .line 206
    .line 207
    .line 208
    :goto_4
    goto :goto_0

    .line 209
    :cond_7
    invoke-virtual {v8}, Luhv;->a()Luhw;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 214
    .line 215
    .line 216
    move-result-object v1

    .line 217
    check-cast v1, Lxhd;

    .line 218
    .line 219
    const/16 v2, 0x44

    .line 220
    .line 221
    invoke-interface {v1, v5, v4, v2, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object v1

    .line 225
    check-cast v1, Lxhd;

    .line 226
    .line 227
    const-string v2, "getSlices(): slicing result: %s"

    .line 228
    .line 229
    invoke-interface {v1, v2, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    return-object v0
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "SpeechPackStrategy"

    .line 2
    .line 3
    return-object p0
.end method
