.class public final Lyzm;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final a:Ljava/util/regex/Pattern;

.field private static final b:Ljava/util/regex/Pattern;

.field private static final c:Ljava/util/regex/Pattern;

.field private static final d:Ljava/util/regex/Pattern;

.field private static final e:Lwze;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "\\p{Punct}"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lyzm;->a:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    const-string v0, "\\p{C}"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lyzm;->b:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "\\s{2,}"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lyzm;->c:Ljava/util/regex/Pattern;

    .line 24
    .line 25
    const-string v0, "[.\\-_]"

    .line 26
    .line 27
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lyzm;->d:Ljava/util/regex/Pattern;

    .line 32
    .line 33
    const-string v0, "(.)\\1+"

    .line 34
    .line 35
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 36
    .line 37
    .line 38
    new-instance v0, Lwza;

    .line 39
    .line 40
    const/4 v1, 0x4

    .line 41
    invoke-direct {v0, v1}, Lwza;-><init>(I)V

    .line 42
    .line 43
    .line 44
    const/16 v1, 0x40

    .line 45
    .line 46
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    const/16 v2, 0x61

    .line 51
    .line 52
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 57
    .line 58
    .line 59
    const/16 v1, 0x34

    .line 60
    .line 61
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    const/16 v1, 0x33

    .line 69
    .line 70
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    const/16 v2, 0x65

    .line 75
    .line 76
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 77
    .line 78
    .line 79
    move-result-object v2

    .line 80
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 81
    .line 82
    .line 83
    const/16 v1, 0x31

    .line 84
    .line 85
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 86
    .line 87
    .line 88
    move-result-object v1

    .line 89
    const/16 v2, 0x69

    .line 90
    .line 91
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 96
    .line 97
    .line 98
    const/16 v1, 0x21

    .line 99
    .line 100
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 101
    .line 102
    .line 103
    move-result-object v1

    .line 104
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 105
    .line 106
    .line 107
    const/16 v1, 0x30

    .line 108
    .line 109
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    const/16 v2, 0x6f

    .line 114
    .line 115
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 116
    .line 117
    .line 118
    move-result-object v2

    .line 119
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 120
    .line 121
    .line 122
    const/16 v1, 0x24

    .line 123
    .line 124
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 125
    .line 126
    .line 127
    move-result-object v1

    .line 128
    const/16 v2, 0x73

    .line 129
    .line 130
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 131
    .line 132
    .line 133
    move-result-object v2

    .line 134
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 135
    .line 136
    .line 137
    const/16 v1, 0x35

    .line 138
    .line 139
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    const/16 v1, 0x37

    .line 147
    .line 148
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 149
    .line 150
    .line 151
    move-result-object v1

    .line 152
    const/16 v2, 0x74

    .line 153
    .line 154
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 155
    .line 156
    .line 157
    move-result-object v2

    .line 158
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 159
    .line 160
    .line 161
    const/16 v1, 0x2b

    .line 162
    .line 163
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 168
    .line 169
    .line 170
    const/16 v1, 0x28

    .line 171
    .line 172
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 173
    .line 174
    .line 175
    move-result-object v1

    .line 176
    const/16 v2, 0x63

    .line 177
    .line 178
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 179
    .line 180
    .line 181
    move-result-object v2

    .line 182
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    const/16 v1, 0x5b

    .line 186
    .line 187
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 188
    .line 189
    .line 190
    move-result-object v1

    .line 191
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 192
    .line 193
    .line 194
    const/16 v1, 0x38

    .line 195
    .line 196
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 197
    .line 198
    .line 199
    move-result-object v1

    .line 200
    const/16 v3, 0x62

    .line 201
    .line 202
    invoke-static {v3}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 203
    .line 204
    .line 205
    move-result-object v3

    .line 206
    invoke-virtual {v0, v1, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 207
    .line 208
    .line 209
    const/16 v1, 0x3c

    .line 210
    .line 211
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 212
    .line 213
    .line 214
    move-result-object v1

    .line 215
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 216
    .line 217
    .line 218
    const/16 v1, 0x7b

    .line 219
    .line 220
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 221
    .line 222
    .line 223
    move-result-object v1

    .line 224
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    const/16 v1, 0x36

    .line 228
    .line 229
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 230
    .line 231
    .line 232
    move-result-object v1

    .line 233
    invoke-virtual {v0, v1, v3}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 234
    .line 235
    .line 236
    const/16 v1, 0x39

    .line 237
    .line 238
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 239
    .line 240
    .line 241
    move-result-object v1

    .line 242
    const/16 v2, 0x67

    .line 243
    .line 244
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 245
    .line 246
    .line 247
    move-result-object v2

    .line 248
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 249
    .line 250
    .line 251
    const/16 v1, 0x32

    .line 252
    .line 253
    invoke-static {v1}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 254
    .line 255
    .line 256
    move-result-object v1

    .line 257
    const/16 v2, 0x7a

    .line 258
    .line 259
    invoke-static {v2}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 260
    .line 261
    .line 262
    move-result-object v2

    .line 263
    invoke-virtual {v0, v1, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 264
    .line 265
    .line 266
    const/4 v1, 0x1

    .line 267
    invoke-virtual {v0, v1}, Lwza;->f(Z)Lwze;

    .line 268
    .line 269
    .line 270
    move-result-object v0

    .line 271
    sput-object v0, Lyzm;->e:Lwze;

    .line 272
    .line 273
    return-void
.end method

.method public static a(Ljava/lang/String;ZZ)Ljava/lang/String;
    .locals 25

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    new-instance v6, Ljava/lang/StringBuilder;

    .line 4
    .line 5
    invoke-direct {v6}, Ljava/lang/StringBuilder;-><init>()V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lxnh;->a:Lwqk;

    .line 9
    .line 10
    sget-object v1, Lxed;->a:Lwyx;

    .line 11
    .line 12
    const/4 v7, 0x1

    .line 13
    new-array v1, v7, [Lxlq;

    .line 14
    .line 15
    sget-object v2, Lxnh;->f:Lxlq;

    .line 16
    .line 17
    const/4 v8, 0x0

    .line 18
    aput-object v2, v1, v8

    .line 19
    .line 20
    invoke-static {v1}, Lwcs;->aa([Ljava/lang/Object;)Ljava/util/ArrayList;

    .line 21
    .line 22
    .line 23
    move-result-object v9

    .line 24
    new-instance v10, Ljava/util/LinkedList;

    .line 25
    .line 26
    invoke-direct {v10}, Ljava/util/LinkedList;-><init>()V

    .line 27
    .line 28
    .line 29
    sget v11, Lxng;->a:I

    .line 30
    .line 31
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 32
    .line 33
    .line 34
    move-result v12

    .line 35
    const v1, 0x7fffffff

    .line 36
    .line 37
    .line 38
    invoke-static {v1, v12}, Ljava/lang/Math;->min(II)I

    .line 39
    .line 40
    .line 41
    move-result v1

    .line 42
    if-le v1, v7, :cond_0

    .line 43
    .line 44
    add-int/lit8 v2, v1, -0x1

    .line 45
    .line 46
    invoke-virtual {v0, v2}, Ljava/lang/String;->charAt(I)C

    .line 47
    .line 48
    .line 49
    move-result v3

    .line 50
    invoke-static {v3}, Ljava/lang/Character;->isHighSurrogate(C)Z

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    if-eqz v3, :cond_0

    .line 55
    .line 56
    move v13, v2

    .line 57
    goto :goto_0

    .line 58
    :cond_0
    move v13, v1

    .line 59
    :goto_0
    move v1, v8

    .line 60
    move v14, v1

    .line 61
    move v2, v11

    .line 62
    :goto_1
    if-ge v14, v12, :cond_4f

    .line 63
    .line 64
    if-nez v1, :cond_4f

    .line 65
    .line 66
    add-int/lit8 v1, v2, -0x1

    .line 67
    .line 68
    const-string v4, "<?"

    .line 69
    .line 70
    const-string v5, "<!"

    .line 71
    .line 72
    const-string v15, "</"

    .line 73
    .line 74
    const-string v3, "<!--"

    .line 75
    .line 76
    const/4 v8, -0x1

    .line 77
    if-eqz v1, :cond_43

    .line 78
    .line 79
    const/16 v2, 0x3e

    .line 80
    .line 81
    move/from16 v18, v7

    .line 82
    .line 83
    if-eq v1, v7, :cond_12

    .line 84
    .line 85
    const/4 v7, 0x2

    .line 86
    if-eq v1, v7, :cond_5

    .line 87
    .line 88
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 89
    .line 90
    .line 91
    move-result v1

    .line 92
    add-int/2addr v1, v8

    .line 93
    invoke-interface {v10, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    move-result-object v1

    .line 97
    check-cast v1, Lxna;

    .line 98
    .line 99
    iget-object v7, v1, Lxna;->a:Lxmv;

    .line 100
    .line 101
    sget-object v1, Lxmw;->c:Lxmv;

    .line 102
    .line 103
    invoke-virtual {v1, v7}, Lxmv;->equals(Ljava/lang/Object;)Z

    .line 104
    .line 105
    .line 106
    move-result v1

    .line 107
    if-nez v1, :cond_1

    .line 108
    .line 109
    sget-object v1, Lxmw;->d:Lxmv;

    .line 110
    .line 111
    invoke-virtual {v1, v7}, Lxmv;->equals(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v1

    .line 115
    if-nez v1, :cond_1

    .line 116
    .line 117
    const/4 v1, 0x0

    .line 118
    goto :goto_2

    .line 119
    :cond_1
    move/from16 v1, v18

    .line 120
    .line 121
    :goto_2
    invoke-static {v1}, Lwcs;->bt(Z)V

    .line 122
    .line 123
    .line 124
    move v2, v14

    .line 125
    :goto_3
    if-ge v2, v12, :cond_2

    .line 126
    .line 127
    iget-object v1, v7, Lxmv;->a:Ljava/lang/String;

    .line 128
    .line 129
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v3

    .line 133
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 134
    .line 135
    .line 136
    move-result v5

    .line 137
    invoke-virtual {v15, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v3

    .line 141
    const/4 v4, 0x0

    .line 142
    const/4 v1, 0x1

    .line 143
    invoke-virtual/range {v0 .. v5}, Ljava/lang/String;->regionMatches(ZILjava/lang/String;II)Z

    .line 144
    .line 145
    .line 146
    move-result v1

    .line 147
    if-nez v1, :cond_2

    .line 148
    .line 149
    add-int/lit8 v2, v2, 0x1

    .line 150
    .line 151
    goto :goto_3

    .line 152
    :cond_2
    if-le v2, v14, :cond_3

    .line 153
    .line 154
    invoke-virtual {v0, v14, v2}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v1

    .line 158
    new-instance v3, Lxnd;

    .line 159
    .line 160
    invoke-direct {v3, v1, v1}, Lxnd;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 161
    .line 162
    .line 163
    invoke-interface {v10, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 164
    .line 165
    .line 166
    :cond_3
    sget v1, Lxng;->b:I

    .line 167
    .line 168
    if-gt v2, v14, :cond_4

    .line 169
    .line 170
    sget v3, Lxng;->d:I

    .line 171
    .line 172
    if-ne v1, v3, :cond_4

    .line 173
    .line 174
    const/4 v3, 0x0

    .line 175
    goto :goto_4

    .line 176
    :cond_4
    move/from16 v3, v18

    .line 177
    .line 178
    :goto_4
    invoke-static {v3}, Lwcs;->bt(Z)V

    .line 179
    .line 180
    .line 181
    move v14, v2

    .line 182
    move-object/from16 v22, v6

    .line 183
    .line 184
    move v3, v11

    .line 185
    move v6, v13

    .line 186
    const/4 v7, 0x0

    .line 187
    move v2, v1

    .line 188
    goto/16 :goto_32

    .line 189
    .line 190
    :cond_5
    const/4 v1, 0x4

    .line 191
    const/4 v7, 0x0

    .line 192
    invoke-virtual {v0, v14, v3, v7, v1}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 193
    .line 194
    .line 195
    move-result v16

    .line 196
    if-nez v16, :cond_7

    .line 197
    .line 198
    const/4 v1, 0x2

    .line 199
    invoke-virtual {v0, v14, v5, v7, v1}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 200
    .line 201
    .line 202
    move-result v5

    .line 203
    if-nez v5, :cond_7

    .line 204
    .line 205
    invoke-virtual {v0, v14, v4, v7, v1}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    if-nez v4, :cond_7

    .line 210
    .line 211
    invoke-virtual {v0, v14, v15, v7, v1}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 212
    .line 213
    .line 214
    move-result v1

    .line 215
    if-eqz v1, :cond_6

    .line 216
    .line 217
    add-int/lit8 v1, v14, 0x2

    .line 218
    .line 219
    sget-object v4, Lxnh;->a:Lwqk;

    .line 220
    .line 221
    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    .line 222
    .line 223
    .line 224
    move-result v1

    .line 225
    invoke-virtual {v4, v1}, Lwqk;->c(C)Z

    .line 226
    .line 227
    .line 228
    move-result v1

    .line 229
    if-nez v1, :cond_7

    .line 230
    .line 231
    :cond_6
    const/4 v1, 0x0

    .line 232
    goto :goto_5

    .line 233
    :cond_7
    move/from16 v1, v18

    .line 234
    .line 235
    :goto_5
    invoke-static {v1}, Lwcs;->bh(Z)V

    .line 236
    .line 237
    .line 238
    const/4 v1, 0x4

    .line 239
    const/4 v7, 0x0

    .line 240
    invoke-virtual {v0, v14, v3, v7, v1}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 241
    .line 242
    .line 243
    move-result v1

    .line 244
    if-eqz v1, :cond_9

    .line 245
    .line 246
    add-int/lit8 v1, v14, 0x2

    .line 247
    .line 248
    const-string v2, "-->"

    .line 249
    .line 250
    invoke-virtual {v0, v2, v1}, Ljava/lang/String;->indexOf(Ljava/lang/String;I)I

    .line 251
    .line 252
    .line 253
    move-result v1

    .line 254
    if-eq v1, v8, :cond_8

    .line 255
    .line 256
    add-int/lit8 v1, v1, 0x3

    .line 257
    .line 258
    goto/16 :goto_6

    .line 259
    .line 260
    :cond_8
    move v1, v12

    .line 261
    goto/16 :goto_6

    .line 262
    .line 263
    :cond_9
    add-int/lit8 v1, v14, 0x9

    .line 264
    .line 265
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 266
    .line 267
    .line 268
    move-result v3

    .line 269
    if-lt v3, v1, :cond_10

    .line 270
    .line 271
    add-int/lit8 v3, v14, 0x2

    .line 272
    .line 273
    invoke-virtual {v0, v3, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 274
    .line 275
    .line 276
    move-result-object v3

    .line 277
    const-string v4, "doctype"

    .line 278
    .line 279
    invoke-virtual {v4, v3}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 280
    .line 281
    .line 282
    move-result v3

    .line 283
    if-eqz v3, :cond_10

    .line 284
    .line 285
    if-lt v1, v12, :cond_a

    .line 286
    .line 287
    invoke-static {v14, v12, v0}, Lxnh;->e(IILjava/lang/String;)I

    .line 288
    .line 289
    .line 290
    move-result v1

    .line 291
    goto :goto_6

    .line 292
    :cond_a
    sget-object v3, Lxnh;->a:Lwqk;

    .line 293
    .line 294
    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    .line 295
    .line 296
    .line 297
    move-result v4

    .line 298
    invoke-virtual {v3, v4}, Lwqk;->c(C)Z

    .line 299
    .line 300
    .line 301
    move-result v4

    .line 302
    if-nez v4, :cond_b

    .line 303
    .line 304
    invoke-static {v14, v12, v0}, Lxnh;->e(IILjava/lang/String;)I

    .line 305
    .line 306
    .line 307
    move-result v1

    .line 308
    goto :goto_6

    .line 309
    :cond_b
    invoke-static {v1, v0}, Lxnh;->b(ILjava/lang/String;)I

    .line 310
    .line 311
    .line 312
    move-result v1

    .line 313
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 314
    .line 315
    .line 316
    move-result v4

    .line 317
    add-int/lit8 v5, v1, 0x4

    .line 318
    .line 319
    if-lt v4, v5, :cond_f

    .line 320
    .line 321
    invoke-virtual {v0, v1, v5}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 322
    .line 323
    .line 324
    move-result-object v1

    .line 325
    const-string v4, "html"

    .line 326
    .line 327
    invoke-virtual {v4, v1}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 328
    .line 329
    .line 330
    move-result v1

    .line 331
    if-eqz v1, :cond_f

    .line 332
    .line 333
    if-lt v5, v12, :cond_c

    .line 334
    .line 335
    invoke-static {v14, v12, v0}, Lxnh;->e(IILjava/lang/String;)I

    .line 336
    .line 337
    .line 338
    move-result v1

    .line 339
    goto :goto_6

    .line 340
    :cond_c
    invoke-virtual {v0, v5}, Ljava/lang/String;->charAt(I)C

    .line 341
    .line 342
    .line 343
    move-result v1

    .line 344
    invoke-virtual {v3, v1}, Lwqk;->c(C)Z

    .line 345
    .line 346
    .line 347
    move-result v1

    .line 348
    if-nez v1, :cond_d

    .line 349
    .line 350
    invoke-virtual {v0, v5}, Ljava/lang/String;->charAt(I)C

    .line 351
    .line 352
    .line 353
    move-result v1

    .line 354
    if-eq v1, v2, :cond_d

    .line 355
    .line 356
    invoke-static {v14, v12, v0}, Lxnh;->e(IILjava/lang/String;)I

    .line 357
    .line 358
    .line 359
    move-result v1

    .line 360
    goto :goto_6

    .line 361
    :cond_d
    invoke-static {v5, v0}, Lxnh;->b(ILjava/lang/String;)I

    .line 362
    .line 363
    .line 364
    move-result v1

    .line 365
    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    .line 366
    .line 367
    .line 368
    move-result v3

    .line 369
    if-ne v3, v2, :cond_e

    .line 370
    .line 371
    add-int/lit8 v1, v1, 0x1

    .line 372
    .line 373
    goto :goto_6

    .line 374
    :cond_e
    invoke-static {v14, v12, v0}, Lxnh;->e(IILjava/lang/String;)I

    .line 375
    .line 376
    .line 377
    move-result v1

    .line 378
    goto :goto_6

    .line 379
    :cond_f
    invoke-static {v14, v12, v0}, Lxnh;->e(IILjava/lang/String;)I

    .line 380
    .line 381
    .line 382
    move-result v1

    .line 383
    goto :goto_6

    .line 384
    :cond_10
    invoke-static {v14, v12, v0}, Lxnh;->e(IILjava/lang/String;)I

    .line 385
    .line 386
    .line 387
    move-result v1

    .line 388
    :goto_6
    if-le v1, v14, :cond_11

    .line 389
    .line 390
    move/from16 v2, v18

    .line 391
    .line 392
    goto :goto_7

    .line 393
    :cond_11
    const/4 v2, 0x0

    .line 394
    :goto_7
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 395
    .line 396
    .line 397
    move v14, v1

    .line 398
    move-object/from16 v22, v6

    .line 399
    .line 400
    move v2, v11

    .line 401
    move v3, v2

    .line 402
    move v6, v13

    .line 403
    goto/16 :goto_2c

    .line 404
    .line 405
    :cond_12
    add-int/lit8 v1, v14, 0x1

    .line 406
    .line 407
    invoke-virtual {v0, v14}, Ljava/lang/String;->charAt(I)C

    .line 408
    .line 409
    .line 410
    move-result v3

    .line 411
    const/16 v4, 0x3c

    .line 412
    .line 413
    if-ne v3, v4, :cond_13

    .line 414
    .line 415
    move/from16 v3, v18

    .line 416
    .line 417
    goto :goto_8

    .line 418
    :cond_13
    const/4 v3, 0x0

    .line 419
    :goto_8
    invoke-static {v3}, Lwcs;->bh(Z)V

    .line 420
    .line 421
    .line 422
    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    .line 423
    .line 424
    .line 425
    move-result v3

    .line 426
    const/16 v4, 0x2f

    .line 427
    .line 428
    if-ne v3, v4, :cond_14

    .line 429
    .line 430
    add-int/lit8 v1, v14, 0x2

    .line 431
    .line 432
    move/from16 v3, v18

    .line 433
    .line 434
    goto :goto_9

    .line 435
    :cond_14
    const/4 v3, 0x0

    .line 436
    :goto_9
    move v5, v1

    .line 437
    :goto_a
    if-ge v5, v12, :cond_15

    .line 438
    .line 439
    invoke-virtual {v0, v5}, Ljava/lang/String;->charAt(I)C

    .line 440
    .line 441
    .line 442
    move-result v7

    .line 443
    if-eq v7, v2, :cond_15

    .line 444
    .line 445
    if-eq v7, v4, :cond_15

    .line 446
    .line 447
    sget-object v4, Lxnh;->a:Lwqk;

    .line 448
    .line 449
    invoke-virtual {v4, v7}, Lwqk;->c(C)Z

    .line 450
    .line 451
    .line 452
    move-result v4

    .line 453
    if-nez v4, :cond_15

    .line 454
    .line 455
    add-int/lit8 v5, v5, 0x1

    .line 456
    .line 457
    const/16 v4, 0x2f

    .line 458
    .line 459
    goto :goto_a

    .line 460
    :cond_15
    if-le v5, v1, :cond_16

    .line 461
    .line 462
    move v4, v1

    .line 463
    move v7, v5

    .line 464
    goto :goto_b

    .line 465
    :cond_16
    move v4, v8

    .line 466
    move v7, v4

    .line 467
    :goto_b
    if-eq v4, v8, :cond_17

    .line 468
    .line 469
    if-eq v7, v8, :cond_17

    .line 470
    .line 471
    invoke-virtual {v0, v4, v7}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 472
    .line 473
    .line 474
    move-result-object v4

    .line 475
    goto :goto_c

    .line 476
    :cond_17
    const/4 v4, 0x0

    .line 477
    :goto_c
    if-nez v4, :cond_19

    .line 478
    .line 479
    if-nez v3, :cond_18

    .line 480
    .line 481
    new-instance v2, Lxnd;

    .line 482
    .line 483
    const-string v3, "<"

    .line 484
    .line 485
    const/4 v4, 0x0

    .line 486
    invoke-direct {v2, v3, v4}, Lxnd;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 487
    .line 488
    .line 489
    invoke-interface {v10, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 490
    .line 491
    .line 492
    move-object/from16 v22, v6

    .line 493
    .line 494
    goto/16 :goto_11

    .line 495
    .line 496
    :cond_18
    const/4 v4, 0x0

    .line 497
    goto :goto_e

    .line 498
    :cond_19
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 499
    .line 500
    .line 501
    move-result v1

    .line 502
    invoke-interface {v9, v1}, Ljava/util/List;->listIterator(I)Ljava/util/ListIterator;

    .line 503
    .line 504
    .line 505
    move-result-object v1

    .line 506
    :goto_d
    invoke-interface {v1}, Ljava/util/ListIterator;->hasPrevious()Z

    .line 507
    .line 508
    .line 509
    move-result v7

    .line 510
    if-eqz v7, :cond_1a

    .line 511
    .line 512
    invoke-interface {v1}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    .line 513
    .line 514
    .line 515
    move-result-object v7

    .line 516
    check-cast v7, Lxlq;

    .line 517
    .line 518
    sget-object v7, Lxmw;->a:Ljava/util/HashMap;

    .line 519
    .line 520
    invoke-static {v4}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 521
    .line 522
    .line 523
    move-result-object v15

    .line 524
    invoke-virtual {v7, v15}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 525
    .line 526
    .line 527
    move-result-object v7

    .line 528
    check-cast v7, Lxmv;

    .line 529
    .line 530
    if-nez v7, :cond_1b

    .line 531
    .line 532
    goto :goto_d

    .line 533
    :cond_1a
    const/4 v7, 0x0

    .line 534
    :cond_1b
    move-object v4, v7

    .line 535
    :goto_e
    new-instance v1, Lxnf;

    .line 536
    .line 537
    invoke-direct {v1, v0}, Lxnf;-><init>(Ljava/lang/String;)V

    .line 538
    .line 539
    .line 540
    move v7, v5

    .line 541
    move/from16 v19, v7

    .line 542
    .line 543
    const/4 v15, 0x0

    .line 544
    :goto_f
    if-ge v7, v12, :cond_36

    .line 545
    .line 546
    add-int/lit8 v8, v7, 0x1

    .line 547
    .line 548
    invoke-virtual {v0, v7}, Ljava/lang/String;->charAt(I)C

    .line 549
    .line 550
    .line 551
    move-result v2

    .line 552
    move/from16 v17, v3

    .line 553
    .line 554
    if-ge v8, v12, :cond_1d

    .line 555
    .line 556
    const/16 v3, 0x2f

    .line 557
    .line 558
    if-ne v2, v3, :cond_1d

    .line 559
    .line 560
    invoke-virtual {v0, v8}, Ljava/lang/String;->charAt(I)C

    .line 561
    .line 562
    .line 563
    move-result v2

    .line 564
    const/16 v3, 0x3e

    .line 565
    .line 566
    if-ne v2, v3, :cond_1c

    .line 567
    .line 568
    sget-object v1, Lxnh;->c:Lxaf;

    .line 569
    .line 570
    invoke-virtual {v1, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 571
    .line 572
    .line 573
    move-result v1

    .line 574
    xor-int/lit8 v1, v1, 0x1

    .line 575
    .line 576
    move-object/from16 v22, v6

    .line 577
    .line 578
    move v7, v8

    .line 579
    move/from16 v21, v11

    .line 580
    .line 581
    move/from16 v23, v13

    .line 582
    .line 583
    move/from16 v3, v19

    .line 584
    .line 585
    goto/16 :goto_21

    .line 586
    .line 587
    :cond_1c
    const/16 v2, 0x2f

    .line 588
    .line 589
    goto :goto_10

    .line 590
    :cond_1d
    const/16 v3, 0x3e

    .line 591
    .line 592
    :goto_10
    if-eq v2, v3, :cond_37

    .line 593
    .line 594
    if-eqz v17, :cond_1f

    .line 595
    .line 596
    const/16 v3, 0x3c

    .line 597
    .line 598
    if-ne v2, v3, :cond_1f

    .line 599
    .line 600
    if-eqz v4, :cond_1e

    .line 601
    .line 602
    invoke-static {v4, v14, v0, v10}, Lxnh;->a(Lxmv;ILjava/lang/String;Ljava/util/List;)V

    .line 603
    .line 604
    .line 605
    :cond_1e
    move-object/from16 v22, v6

    .line 606
    .line 607
    move v1, v7

    .line 608
    :goto_11
    move v6, v11

    .line 609
    move/from16 v21, v6

    .line 610
    .line 611
    move/from16 v23, v13

    .line 612
    .line 613
    move/from16 v7, v18

    .line 614
    .line 615
    goto/16 :goto_2a

    .line 616
    .line 617
    :cond_1f
    sget-object v3, Lxnh;->a:Lwqk;

    .line 618
    .line 619
    invoke-virtual {v3, v2}, Lwqk;->c(C)Z

    .line 620
    .line 621
    .line 622
    move-result v2

    .line 623
    if-eqz v2, :cond_20

    .line 624
    .line 625
    move-object/from16 v22, v6

    .line 626
    .line 627
    move/from16 v21, v11

    .line 628
    .line 629
    move/from16 v23, v13

    .line 630
    .line 631
    goto/16 :goto_1f

    .line 632
    .line 633
    :cond_20
    const/4 v2, -0x1

    .line 634
    iput v2, v1, Lxnf;->d:I

    .line 635
    .line 636
    iput v2, v1, Lxnf;->e:I

    .line 637
    .line 638
    iput v2, v1, Lxnf;->f:I

    .line 639
    .line 640
    iput v2, v1, Lxnf;->g:I

    .line 641
    .line 642
    const/4 v2, 0x0

    .line 643
    iput-object v2, v1, Lxnf;->b:Ljava/lang/String;

    .line 644
    .line 645
    iput-object v2, v1, Lxnf;->c:Ljava/lang/String;

    .line 646
    .line 647
    iget-object v2, v1, Lxnf;->a:Ljava/lang/String;

    .line 648
    .line 649
    move/from16 v21, v8

    .line 650
    .line 651
    invoke-virtual {v2, v7}, Ljava/lang/String;->charAt(I)C

    .line 652
    .line 653
    .line 654
    move-result v8

    .line 655
    move-object/from16 v22, v6

    .line 656
    .line 657
    const/16 v6, 0x3e

    .line 658
    .line 659
    if-eq v8, v6, :cond_21

    .line 660
    .line 661
    move/from16 v8, v18

    .line 662
    .line 663
    goto :goto_12

    .line 664
    :cond_21
    const/4 v8, 0x0

    .line 665
    :goto_12
    invoke-static {v8}, Lwcs;->bh(Z)V

    .line 666
    .line 667
    .line 668
    if-ne v7, v12, :cond_22

    .line 669
    .line 670
    move v8, v7

    .line 671
    move/from16 v21, v11

    .line 672
    .line 673
    goto :goto_14

    .line 674
    :cond_22
    move/from16 v8, v21

    .line 675
    .line 676
    :goto_13
    move/from16 v21, v11

    .line 677
    .line 678
    if-ge v8, v12, :cond_23

    .line 679
    .line 680
    invoke-virtual {v2, v8}, Ljava/lang/String;->charAt(I)C

    .line 681
    .line 682
    .line 683
    move-result v11

    .line 684
    if-eq v11, v6, :cond_23

    .line 685
    .line 686
    const/16 v6, 0x3d

    .line 687
    .line 688
    if-eq v11, v6, :cond_23

    .line 689
    .line 690
    const/16 v6, 0x2f

    .line 691
    .line 692
    if-eq v11, v6, :cond_23

    .line 693
    .line 694
    invoke-virtual {v3, v11}, Lwqk;->c(C)Z

    .line 695
    .line 696
    .line 697
    move-result v6

    .line 698
    if-nez v6, :cond_23

    .line 699
    .line 700
    add-int/lit8 v8, v8, 0x1

    .line 701
    .line 702
    move/from16 v11, v21

    .line 703
    .line 704
    const/16 v6, 0x3e

    .line 705
    .line 706
    goto :goto_13

    .line 707
    :cond_23
    iput v7, v1, Lxnf;->d:I

    .line 708
    .line 709
    iput v8, v1, Lxnf;->e:I

    .line 710
    .line 711
    :goto_14
    if-le v8, v7, :cond_24

    .line 712
    .line 713
    move/from16 v6, v18

    .line 714
    .line 715
    goto :goto_15

    .line 716
    :cond_24
    const/4 v6, 0x0

    .line 717
    :goto_15
    invoke-static {v6}, Lwcs;->bt(Z)V

    .line 718
    .line 719
    .line 720
    invoke-virtual {v1}, Lxnf;->b()Ljava/lang/String;

    .line 721
    .line 722
    .line 723
    invoke-virtual {v1, v8, v12}, Lxnf;->a(II)I

    .line 724
    .line 725
    .line 726
    move-result v6

    .line 727
    if-eq v6, v12, :cond_2d

    .line 728
    .line 729
    invoke-virtual {v2, v6}, Ljava/lang/String;->charAt(I)C

    .line 730
    .line 731
    .line 732
    move-result v11

    .line 733
    move/from16 v24, v6

    .line 734
    .line 735
    const/16 v6, 0x3d

    .line 736
    .line 737
    if-ne v11, v6, :cond_2d

    .line 738
    .line 739
    add-int/lit8 v6, v24, 0x1

    .line 740
    .line 741
    invoke-virtual {v1, v6, v12}, Lxnf;->a(II)I

    .line 742
    .line 743
    .line 744
    move-result v6

    .line 745
    if-eq v6, v12, :cond_2c

    .line 746
    .line 747
    invoke-virtual {v2, v6}, Ljava/lang/String;->charAt(I)C

    .line 748
    .line 749
    .line 750
    move-result v8

    .line 751
    sget-object v11, Lxnh;->e:Lwqk;

    .line 752
    .line 753
    invoke-virtual {v11, v8}, Lwqk;->c(C)Z

    .line 754
    .line 755
    .line 756
    move-result v11

    .line 757
    if-eqz v11, :cond_27

    .line 758
    .line 759
    add-int/lit8 v6, v6, 0x1

    .line 760
    .line 761
    move v3, v6

    .line 762
    :goto_16
    if-ge v3, v12, :cond_25

    .line 763
    .line 764
    invoke-virtual {v2, v3}, Ljava/lang/String;->charAt(I)C

    .line 765
    .line 766
    .line 767
    move-result v11

    .line 768
    if-eq v11, v8, :cond_25

    .line 769
    .line 770
    add-int/lit8 v3, v3, 0x1

    .line 771
    .line 772
    goto :goto_16

    .line 773
    :cond_25
    iput v6, v1, Lxnf;->f:I

    .line 774
    .line 775
    iput v3, v1, Lxnf;->g:I

    .line 776
    .line 777
    if-ge v3, v12, :cond_26

    .line 778
    .line 779
    add-int/lit8 v3, v3, 0x1

    .line 780
    .line 781
    :cond_26
    move/from16 v23, v13

    .line 782
    .line 783
    goto :goto_18

    .line 784
    :cond_27
    move v8, v6

    .line 785
    :goto_17
    if-ge v8, v12, :cond_28

    .line 786
    .line 787
    invoke-virtual {v2, v8}, Ljava/lang/String;->charAt(I)C

    .line 788
    .line 789
    .line 790
    move-result v11

    .line 791
    move/from16 v23, v13

    .line 792
    .line 793
    const/16 v13, 0x3e

    .line 794
    .line 795
    if-eq v11, v13, :cond_29

    .line 796
    .line 797
    invoke-virtual {v3, v11}, Lwqk;->c(C)Z

    .line 798
    .line 799
    .line 800
    move-result v11

    .line 801
    if-nez v11, :cond_29

    .line 802
    .line 803
    add-int/lit8 v8, v8, 0x1

    .line 804
    .line 805
    move/from16 v13, v23

    .line 806
    .line 807
    goto :goto_17

    .line 808
    :cond_28
    move/from16 v23, v13

    .line 809
    .line 810
    :cond_29
    iput v6, v1, Lxnf;->f:I

    .line 811
    .line 812
    iput v8, v1, Lxnf;->g:I

    .line 813
    .line 814
    move v3, v8

    .line 815
    :goto_18
    not-int v6, v6

    .line 816
    ushr-int/lit8 v6, v6, 0x1f

    .line 817
    .line 818
    invoke-static {v6}, Lwcs;->bt(Z)V

    .line 819
    .line 820
    .line 821
    iget v6, v1, Lxnf;->g:I

    .line 822
    .line 823
    not-int v6, v6

    .line 824
    ushr-int/lit8 v6, v6, 0x1f

    .line 825
    .line 826
    invoke-static {v6}, Lwcs;->bt(Z)V

    .line 827
    .line 828
    .line 829
    iget v6, v1, Lxnf;->f:I

    .line 830
    .line 831
    iget v8, v1, Lxnf;->g:I

    .line 832
    .line 833
    if-gt v6, v8, :cond_2a

    .line 834
    .line 835
    move/from16 v6, v18

    .line 836
    .line 837
    goto :goto_19

    .line 838
    :cond_2a
    const/4 v6, 0x0

    .line 839
    :goto_19
    invoke-static {v6}, Lwcs;->bt(Z)V

    .line 840
    .line 841
    .line 842
    if-gt v3, v12, :cond_2b

    .line 843
    .line 844
    move/from16 v6, v18

    .line 845
    .line 846
    goto :goto_1a

    .line 847
    :cond_2b
    const/4 v6, 0x0

    .line 848
    :goto_1a
    invoke-static {v6}, Lwcs;->bt(Z)V

    .line 849
    .line 850
    .line 851
    move v8, v3

    .line 852
    goto :goto_1b

    .line 853
    :cond_2c
    move/from16 v23, v13

    .line 854
    .line 855
    move v8, v6

    .line 856
    goto :goto_1b

    .line 857
    :cond_2d
    move/from16 v23, v13

    .line 858
    .line 859
    :goto_1b
    if-eqz v4, :cond_34

    .line 860
    .line 861
    if-nez v15, :cond_2e

    .line 862
    .line 863
    new-instance v15, Ljava/util/ArrayList;

    .line 864
    .line 865
    invoke-direct {v15}, Ljava/util/ArrayList;-><init>()V

    .line 866
    .line 867
    .line 868
    :cond_2e
    move/from16 v3, v19

    .line 869
    .line 870
    if-ge v3, v8, :cond_2f

    .line 871
    .line 872
    move/from16 v3, v18

    .line 873
    .line 874
    goto :goto_1c

    .line 875
    :cond_2f
    const/4 v3, 0x0

    .line 876
    :goto_1c
    invoke-static {v3}, Lwcs;->bh(Z)V

    .line 877
    .line 878
    .line 879
    invoke-virtual {v1}, Lxnf;->b()Ljava/lang/String;

    .line 880
    .line 881
    .line 882
    move-result-object v3

    .line 883
    invoke-interface {v9}, Ljava/util/List;->size()I

    .line 884
    .line 885
    .line 886
    move-result v6

    .line 887
    invoke-interface {v9, v6}, Ljava/util/List;->listIterator(I)Ljava/util/ListIterator;

    .line 888
    .line 889
    .line 890
    move-result-object v6

    .line 891
    :goto_1d
    invoke-interface {v6}, Ljava/util/ListIterator;->hasPrevious()Z

    .line 892
    .line 893
    .line 894
    move-result v11

    .line 895
    if-eqz v11, :cond_30

    .line 896
    .line 897
    invoke-interface {v6}, Ljava/util/ListIterator;->previous()Ljava/lang/Object;

    .line 898
    .line 899
    .line 900
    move-result-object v11

    .line 901
    check-cast v11, Lxlq;

    .line 902
    .line 903
    sget-object v11, Lxmw;->b:Ljava/util/HashMap;

    .line 904
    .line 905
    invoke-static {v3}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 906
    .line 907
    .line 908
    move-result-object v13

    .line 909
    invoke-virtual {v11, v13}, Ljava/util/HashMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 910
    .line 911
    .line 912
    move-result-object v11

    .line 913
    check-cast v11, Lxms;

    .line 914
    .line 915
    if-nez v11, :cond_31

    .line 916
    .line 917
    goto :goto_1d

    .line 918
    :cond_30
    const/4 v11, 0x0

    .line 919
    :cond_31
    iget-object v3, v1, Lxnf;->c:Ljava/lang/String;

    .line 920
    .line 921
    if-nez v3, :cond_32

    .line 922
    .line 923
    iget v3, v1, Lxnf;->f:I

    .line 924
    .line 925
    const/4 v6, -0x1

    .line 926
    if-eq v3, v6, :cond_32

    .line 927
    .line 928
    iget v13, v1, Lxnf;->g:I

    .line 929
    .line 930
    if-eq v13, v6, :cond_32

    .line 931
    .line 932
    invoke-virtual {v2, v3, v13}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 933
    .line 934
    .line 935
    move-result-object v2

    .line 936
    iput-object v2, v1, Lxnf;->c:Ljava/lang/String;

    .line 937
    .line 938
    :cond_32
    iget-object v2, v1, Lxnf;->c:Ljava/lang/String;

    .line 939
    .line 940
    if-nez v2, :cond_33

    .line 941
    .line 942
    const/4 v2, 0x0

    .line 943
    goto :goto_1e

    .line 944
    :cond_33
    invoke-static {v2}, Lxne;->a(Ljava/lang/String;)Ljava/lang/String;

    .line 945
    .line 946
    .line 947
    move-result-object v2

    .line 948
    :goto_1e
    if-eqz v11, :cond_34

    .line 949
    .line 950
    new-instance v3, Lxnb;

    .line 951
    .line 952
    invoke-direct {v3, v11, v2}, Lxnb;-><init>(Lxms;Ljava/lang/String;)V

    .line 953
    .line 954
    .line 955
    invoke-virtual {v15, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 956
    .line 957
    .line 958
    :cond_34
    move/from16 v19, v8

    .line 959
    .line 960
    :goto_1f
    if-le v8, v7, :cond_35

    .line 961
    .line 962
    move/from16 v2, v18

    .line 963
    .line 964
    goto :goto_20

    .line 965
    :cond_35
    const/4 v2, 0x0

    .line 966
    :goto_20
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 967
    .line 968
    .line 969
    move v7, v8

    .line 970
    move/from16 v3, v17

    .line 971
    .line 972
    move/from16 v11, v21

    .line 973
    .line 974
    move-object/from16 v6, v22

    .line 975
    .line 976
    move/from16 v13, v23

    .line 977
    .line 978
    goto/16 :goto_f

    .line 979
    .line 980
    :cond_36
    move/from16 v17, v3

    .line 981
    .line 982
    :cond_37
    move-object/from16 v22, v6

    .line 983
    .line 984
    move/from16 v21, v11

    .line 985
    .line 986
    move/from16 v23, v13

    .line 987
    .line 988
    move/from16 v3, v19

    .line 989
    .line 990
    const/4 v1, 0x0

    .line 991
    :goto_21
    if-ne v7, v12, :cond_38

    .line 992
    .line 993
    move v1, v12

    .line 994
    move/from16 v7, v18

    .line 995
    .line 996
    goto/16 :goto_29

    .line 997
    .line 998
    :cond_38
    invoke-virtual {v0, v7}, Ljava/lang/String;->charAt(I)C

    .line 999
    .line 1000
    .line 1001
    move-result v2

    .line 1002
    const/16 v13, 0x3e

    .line 1003
    .line 1004
    if-ne v2, v13, :cond_39

    .line 1005
    .line 1006
    move/from16 v2, v18

    .line 1007
    .line 1008
    goto :goto_22

    .line 1009
    :cond_39
    const/4 v2, 0x0

    .line 1010
    :goto_22
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 1011
    .line 1012
    .line 1013
    add-int/lit8 v2, v7, 0x1

    .line 1014
    .line 1015
    if-eqz v4, :cond_41

    .line 1016
    .line 1017
    if-eqz v17, :cond_3a

    .line 1018
    .line 1019
    invoke-static {v4, v14, v0, v10}, Lxnh;->a(Lxmv;ILjava/lang/String;Ljava/util/List;)V

    .line 1020
    .line 1021
    .line 1022
    goto :goto_28

    .line 1023
    :cond_3a
    if-nez v1, :cond_3c

    .line 1024
    .line 1025
    sget-object v6, Lxmw;->c:Lxmv;

    .line 1026
    .line 1027
    invoke-virtual {v6, v4}, Lxmv;->equals(Ljava/lang/Object;)Z

    .line 1028
    .line 1029
    .line 1030
    move-result v6

    .line 1031
    if-nez v6, :cond_3b

    .line 1032
    .line 1033
    sget-object v6, Lxmw;->d:Lxmv;

    .line 1034
    .line 1035
    invoke-virtual {v6, v4}, Lxmv;->equals(Ljava/lang/Object;)Z

    .line 1036
    .line 1037
    .line 1038
    move-result v6

    .line 1039
    if-eqz v6, :cond_3c

    .line 1040
    .line 1041
    :cond_3b
    sget v6, Lxng;->d:I

    .line 1042
    .line 1043
    goto :goto_23

    .line 1044
    :cond_3c
    move/from16 v6, v21

    .line 1045
    .line 1046
    :goto_23
    if-ge v14, v5, :cond_3d

    .line 1047
    .line 1048
    move/from16 v7, v18

    .line 1049
    .line 1050
    goto :goto_24

    .line 1051
    :cond_3d
    const/4 v7, 0x0

    .line 1052
    :goto_24
    invoke-static {v7}, Lwcs;->bh(Z)V

    .line 1053
    .line 1054
    .line 1055
    if-gt v5, v3, :cond_3e

    .line 1056
    .line 1057
    move/from16 v5, v18

    .line 1058
    .line 1059
    goto :goto_25

    .line 1060
    :cond_3e
    const/4 v5, 0x0

    .line 1061
    :goto_25
    invoke-static {v5}, Lwcs;->bh(Z)V

    .line 1062
    .line 1063
    .line 1064
    if-gt v3, v2, :cond_3f

    .line 1065
    .line 1066
    move/from16 v3, v18

    .line 1067
    .line 1068
    goto :goto_26

    .line 1069
    :cond_3f
    const/4 v3, 0x0

    .line 1070
    :goto_26
    invoke-static {v3}, Lwcs;->bh(Z)V

    .line 1071
    .line 1072
    .line 1073
    if-eqz v1, :cond_40

    .line 1074
    .line 1075
    new-instance v1, Lxna;

    .line 1076
    .line 1077
    move/from16 v7, v18

    .line 1078
    .line 1079
    invoke-direct {v1, v4, v15, v7}, Lxna;-><init>(Lxmv;Ljava/util/List;Z)V

    .line 1080
    .line 1081
    .line 1082
    goto :goto_27

    .line 1083
    :cond_40
    move/from16 v7, v18

    .line 1084
    .line 1085
    new-instance v1, Lxna;

    .line 1086
    .line 1087
    const/4 v3, 0x0

    .line 1088
    invoke-direct {v1, v4, v15, v3}, Lxna;-><init>(Lxmv;Ljava/util/List;Z)V

    .line 1089
    .line 1090
    .line 1091
    :goto_27
    invoke-interface {v10, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1092
    .line 1093
    .line 1094
    move v1, v2

    .line 1095
    goto :goto_2a

    .line 1096
    :cond_41
    :goto_28
    move/from16 v7, v18

    .line 1097
    .line 1098
    move v1, v2

    .line 1099
    :goto_29
    move/from16 v6, v21

    .line 1100
    .line 1101
    :goto_2a
    if-le v1, v14, :cond_42

    .line 1102
    .line 1103
    move v2, v7

    .line 1104
    goto :goto_2b

    .line 1105
    :cond_42
    const/4 v2, 0x0

    .line 1106
    :goto_2b
    invoke-static {v2}, Lwcs;->bt(Z)V

    .line 1107
    .line 1108
    .line 1109
    move v14, v1

    .line 1110
    move v2, v6

    .line 1111
    move/from16 v3, v21

    .line 1112
    .line 1113
    move/from16 v6, v23

    .line 1114
    .line 1115
    :goto_2c
    const/4 v7, 0x0

    .line 1116
    goto/16 :goto_32

    .line 1117
    .line 1118
    :cond_43
    move-object/from16 v22, v6

    .line 1119
    .line 1120
    move/from16 v21, v11

    .line 1121
    .line 1122
    move v6, v13

    .line 1123
    move v1, v14

    .line 1124
    :goto_2d
    if-ge v1, v6, :cond_49

    .line 1125
    .line 1126
    add-int/lit8 v8, v1, 0x1

    .line 1127
    .line 1128
    invoke-virtual {v0, v1}, Ljava/lang/String;->charAt(I)C

    .line 1129
    .line 1130
    .line 1131
    move-result v11

    .line 1132
    const/16 v13, 0x3c

    .line 1133
    .line 1134
    if-ne v11, v13, :cond_48

    .line 1135
    .line 1136
    if-ge v8, v6, :cond_48

    .line 1137
    .line 1138
    invoke-virtual {v0, v8}, Ljava/lang/String;->charAt(I)C

    .line 1139
    .line 1140
    .line 1141
    move-result v11

    .line 1142
    const/16 v7, 0x2f

    .line 1143
    .line 1144
    if-eq v11, v7, :cond_44

    .line 1145
    .line 1146
    invoke-static {v11}, Ljava/lang/Character;->isLetter(C)Z

    .line 1147
    .line 1148
    .line 1149
    move-result v16

    .line 1150
    if-nez v16, :cond_44

    .line 1151
    .line 1152
    const/16 v7, 0x21

    .line 1153
    .line 1154
    if-eq v11, v7, :cond_44

    .line 1155
    .line 1156
    const/16 v7, 0x3f

    .line 1157
    .line 1158
    if-ne v11, v7, :cond_48

    .line 1159
    .line 1160
    :cond_44
    invoke-static {v10}, Lxnh;->c(Ljava/util/List;)Lxna;

    .line 1161
    .line 1162
    .line 1163
    move-result-object v7

    .line 1164
    if-eqz v7, :cond_45

    .line 1165
    .line 1166
    iget-boolean v7, v7, Lxna;->c:Z

    .line 1167
    .line 1168
    if-nez v7, :cond_45

    .line 1169
    .line 1170
    invoke-static {v10}, Lxnh;->c(Ljava/util/List;)Lxna;

    .line 1171
    .line 1172
    .line 1173
    move-result-object v7

    .line 1174
    invoke-static {v7}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 1175
    .line 1176
    .line 1177
    sget-object v11, Lxnh;->d:Ljava/util/Map;

    .line 1178
    .line 1179
    iget-object v7, v7, Lxna;->a:Lxmv;

    .line 1180
    .line 1181
    invoke-interface {v11, v7}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 1182
    .line 1183
    .line 1184
    move-result-object v7

    .line 1185
    check-cast v7, Ljava/util/regex/Pattern;

    .line 1186
    .line 1187
    invoke-static {v7}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 1188
    .line 1189
    .line 1190
    invoke-virtual {v7, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1191
    .line 1192
    .line 1193
    move-result-object v7

    .line 1194
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1195
    .line 1196
    .line 1197
    move-result v11

    .line 1198
    invoke-virtual {v7, v8, v11}, Ljava/util/regex/Matcher;->region(II)Ljava/util/regex/Matcher;

    .line 1199
    .line 1200
    .line 1201
    move-result-object v7

    .line 1202
    invoke-virtual {v7}, Ljava/util/regex/Matcher;->lookingAt()Z

    .line 1203
    .line 1204
    .line 1205
    move-result v7

    .line 1206
    if-eqz v7, :cond_48

    .line 1207
    .line 1208
    sget v2, Lxng;->b:I

    .line 1209
    .line 1210
    goto :goto_2e

    .line 1211
    :cond_45
    const/4 v2, 0x0

    .line 1212
    const/4 v7, 0x4

    .line 1213
    invoke-virtual {v0, v1, v3, v2, v7}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 1214
    .line 1215
    .line 1216
    move-result v3

    .line 1217
    if-nez v3, :cond_47

    .line 1218
    .line 1219
    const/4 v11, 0x2

    .line 1220
    invoke-virtual {v0, v1, v5, v2, v11}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 1221
    .line 1222
    .line 1223
    move-result v3

    .line 1224
    if-nez v3, :cond_47

    .line 1225
    .line 1226
    invoke-virtual {v0, v1, v4, v2, v11}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 1227
    .line 1228
    .line 1229
    move-result v3

    .line 1230
    if-nez v3, :cond_47

    .line 1231
    .line 1232
    invoke-virtual {v0, v1, v15, v2, v11}, Ljava/lang/String;->regionMatches(ILjava/lang/String;II)Z

    .line 1233
    .line 1234
    .line 1235
    move-result v3

    .line 1236
    if-eqz v3, :cond_46

    .line 1237
    .line 1238
    add-int/lit8 v2, v1, 0x2

    .line 1239
    .line 1240
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1241
    .line 1242
    .line 1243
    move-result v3

    .line 1244
    const/16 v20, -0x1

    .line 1245
    .line 1246
    add-int/lit8 v3, v3, -0x1

    .line 1247
    .line 1248
    if-gt v2, v3, :cond_46

    .line 1249
    .line 1250
    sget-object v3, Lxnh;->a:Lwqk;

    .line 1251
    .line 1252
    invoke-virtual {v0, v2}, Ljava/lang/String;->charAt(I)C

    .line 1253
    .line 1254
    .line 1255
    move-result v2

    .line 1256
    invoke-virtual {v3, v2}, Lwqk;->c(C)Z

    .line 1257
    .line 1258
    .line 1259
    move-result v2

    .line 1260
    if-nez v2, :cond_47

    .line 1261
    .line 1262
    :cond_46
    sget v2, Lxng;->b:I

    .line 1263
    .line 1264
    goto :goto_2e

    .line 1265
    :cond_47
    sget v2, Lxng;->c:I

    .line 1266
    .line 1267
    goto :goto_2e

    .line 1268
    :cond_48
    move v1, v8

    .line 1269
    goto/16 :goto_2d

    .line 1270
    .line 1271
    :cond_49
    :goto_2e
    if-le v1, v14, :cond_4b

    .line 1272
    .line 1273
    invoke-virtual {v0, v14, v1}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1274
    .line 1275
    .line 1276
    move-result-object v3

    .line 1277
    if-ne v1, v6, :cond_4a

    .line 1278
    .line 1279
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1280
    .line 1281
    .line 1282
    move-result v4

    .line 1283
    if-ge v6, v4, :cond_4a

    .line 1284
    .line 1285
    sget-object v4, Lxnh;->b:Ljava/util/regex/Pattern;

    .line 1286
    .line 1287
    invoke-virtual {v4, v3}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1288
    .line 1289
    .line 1290
    move-result-object v4

    .line 1291
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->find()Z

    .line 1292
    .line 1293
    .line 1294
    move-result v5

    .line 1295
    if-eqz v5, :cond_4a

    .line 1296
    .line 1297
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->start()I

    .line 1298
    .line 1299
    .line 1300
    move-result v4

    .line 1301
    add-int v5, v14, v4

    .line 1302
    .line 1303
    const/4 v7, 0x0

    .line 1304
    invoke-virtual {v3, v7, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 1305
    .line 1306
    .line 1307
    move-result-object v3

    .line 1308
    goto :goto_2f

    .line 1309
    :cond_4a
    const/4 v7, 0x0

    .line 1310
    move v5, v1

    .line 1311
    :goto_2f
    if-le v5, v14, :cond_4c

    .line 1312
    .line 1313
    new-instance v4, Lxmy;

    .line 1314
    .line 1315
    invoke-direct {v4, v3}, Lxmy;-><init>(Ljava/lang/String;)V

    .line 1316
    .line 1317
    .line 1318
    invoke-interface {v10, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1319
    .line 1320
    .line 1321
    goto :goto_30

    .line 1322
    :cond_4b
    const/4 v7, 0x0

    .line 1323
    :cond_4c
    :goto_30
    move/from16 v3, v21

    .line 1324
    .line 1325
    if-gt v1, v14, :cond_4d

    .line 1326
    .line 1327
    if-ne v2, v3, :cond_4d

    .line 1328
    .line 1329
    move v4, v7

    .line 1330
    goto :goto_31

    .line 1331
    :cond_4d
    const/4 v4, 0x1

    .line 1332
    :goto_31
    invoke-static {v4}, Lwcs;->bt(Z)V

    .line 1333
    .line 1334
    .line 1335
    move v14, v1

    .line 1336
    :goto_32
    if-lt v14, v6, :cond_4e

    .line 1337
    .line 1338
    if-ge v6, v12, :cond_4e

    .line 1339
    .line 1340
    const/4 v1, 0x1

    .line 1341
    goto :goto_33

    .line 1342
    :cond_4e
    move v1, v7

    .line 1343
    :goto_33
    move v11, v3

    .line 1344
    move v13, v6

    .line 1345
    move v8, v7

    .line 1346
    move-object/from16 v6, v22

    .line 1347
    .line 1348
    const/4 v7, 0x1

    .line 1349
    goto/16 :goto_1

    .line 1350
    .line 1351
    :cond_4f
    move-object/from16 v22, v6

    .line 1352
    .line 1353
    move v7, v8

    .line 1354
    sget-object v0, Lxei;->b:Lwze;

    .line 1355
    .line 1356
    invoke-static {v0}, Lwrk;->i(Ljava/lang/Object;)Lwrk;

    .line 1357
    .line 1358
    .line 1359
    move-result-object v0

    .line 1360
    new-instance v1, Ljava/util/ArrayList;

    .line 1361
    .line 1362
    invoke-interface {v10}, Ljava/util/List;->size()I

    .line 1363
    .line 1364
    .line 1365
    move-result v2

    .line 1366
    invoke-direct {v1, v2}, Ljava/util/ArrayList;-><init>(I)V

    .line 1367
    .line 1368
    .line 1369
    new-instance v2, Ljava/util/LinkedList;

    .line 1370
    .line 1371
    invoke-direct {v2}, Ljava/util/LinkedList;-><init>()V

    .line 1372
    .line 1373
    .line 1374
    invoke-interface {v10}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1375
    .line 1376
    .line 1377
    move-result-object v3

    .line 1378
    :goto_34
    invoke-interface {v3}, Ljava/util/Iterator;->hasNext()Z

    .line 1379
    .line 1380
    .line 1381
    move-result v4

    .line 1382
    if-eqz v4, :cond_51

    .line 1383
    .line 1384
    invoke-interface {v3}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1385
    .line 1386
    .line 1387
    move-result-object v4

    .line 1388
    check-cast v4, Lxmz;

    .line 1389
    .line 1390
    instance-of v5, v4, Lxnc;

    .line 1391
    .line 1392
    if-eqz v5, :cond_50

    .line 1393
    .line 1394
    check-cast v4, Lxnc;

    .line 1395
    .line 1396
    invoke-virtual {v2, v4}, Ljava/util/LinkedList;->add(Ljava/lang/Object;)Z

    .line 1397
    .line 1398
    .line 1399
    goto :goto_35

    .line 1400
    :cond_50
    invoke-static {v2, v1, v0}, Lxnh;->d(Ljava/util/LinkedList;Ljava/util/List;Lwrk;)V

    .line 1401
    .line 1402
    .line 1403
    invoke-interface {v1, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 1404
    .line 1405
    .line 1406
    :goto_35
    goto :goto_34

    .line 1407
    :cond_51
    invoke-static {v2, v1, v0}, Lxnh;->d(Ljava/util/LinkedList;Ljava/util/List;Lwrk;)V

    .line 1408
    .line 1409
    .line 1410
    new-instance v0, Lacjv;

    .line 1411
    .line 1412
    move-object/from16 v2, v22

    .line 1413
    .line 1414
    const/4 v4, 0x0

    .line 1415
    invoke-direct {v0, v2, v4}, Lacjv;-><init>(Ljava/lang/Object;[B)V

    .line 1416
    .line 1417
    .line 1418
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 1419
    .line 1420
    .line 1421
    move-result-object v1

    .line 1422
    :goto_36
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 1423
    .line 1424
    .line 1425
    move-result v3

    .line 1426
    if-eqz v3, :cond_52

    .line 1427
    .line 1428
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 1429
    .line 1430
    .line 1431
    move-result-object v3

    .line 1432
    check-cast v3, Lxmz;

    .line 1433
    .line 1434
    invoke-virtual {v3, v0}, Lxmz;->a(Lacjv;)V

    .line 1435
    .line 1436
    .line 1437
    goto :goto_36

    .line 1438
    :cond_52
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1439
    .line 1440
    .line 1441
    move-result-object v0

    .line 1442
    sget-object v1, Ljava/text/Normalizer$Form;->NFKD:Ljava/text/Normalizer$Form;

    .line 1443
    .line 1444
    invoke-static {v0, v1}, Ljava/text/Normalizer;->normalize(Ljava/lang/CharSequence;Ljava/text/Normalizer$Form;)Ljava/lang/String;

    .line 1445
    .line 1446
    .line 1447
    move-result-object v0

    .line 1448
    const-string v1, "\\p{Mn}+"

    .line 1449
    .line 1450
    const-string v2, ""

    .line 1451
    .line 1452
    invoke-virtual {v0, v1, v2}, Ljava/lang/String;->replaceAll(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 1453
    .line 1454
    .line 1455
    move-result-object v0

    .line 1456
    sget-object v1, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 1457
    .line 1458
    invoke-virtual {v0, v1}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 1459
    .line 1460
    .line 1461
    move-result-object v0

    .line 1462
    sget-object v1, Lyzm;->b:Ljava/util/regex/Pattern;

    .line 1463
    .line 1464
    invoke-virtual {v1, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1465
    .line 1466
    .line 1467
    move-result-object v0

    .line 1468
    const-string v1, " "

    .line 1469
    .line 1470
    invoke-virtual {v0, v1}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 1471
    .line 1472
    .line 1473
    move-result-object v0

    .line 1474
    if-eqz p1, :cond_54

    .line 1475
    .line 1476
    new-instance v3, Ljava/lang/StringBuilder;

    .line 1477
    .line 1478
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 1479
    .line 1480
    .line 1481
    move v8, v7

    .line 1482
    :goto_37
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 1483
    .line 1484
    .line 1485
    move-result v4

    .line 1486
    if-ge v8, v4, :cond_53

    .line 1487
    .line 1488
    invoke-virtual {v0, v8}, Ljava/lang/String;->charAt(I)C

    .line 1489
    .line 1490
    .line 1491
    move-result v4

    .line 1492
    sget-object v5, Lyzm;->e:Lwze;

    .line 1493
    .line 1494
    invoke-static {v4}, Ljava/lang/Character;->valueOf(C)Ljava/lang/Character;

    .line 1495
    .line 1496
    .line 1497
    move-result-object v4

    .line 1498
    invoke-virtual {v5, v4, v4}, Lwze;->getOrDefault(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 1499
    .line 1500
    .line 1501
    move-result-object v4

    .line 1502
    invoke-virtual {v3, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 1503
    .line 1504
    .line 1505
    add-int/lit8 v8, v8, 0x1

    .line 1506
    .line 1507
    goto :goto_37

    .line 1508
    :cond_53
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 1509
    .line 1510
    .line 1511
    move-result-object v0

    .line 1512
    sget-object v3, Lyzm;->d:Ljava/util/regex/Pattern;

    .line 1513
    .line 1514
    invoke-virtual {v3, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1515
    .line 1516
    .line 1517
    move-result-object v0

    .line 1518
    invoke-virtual {v0, v2}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 1519
    .line 1520
    .line 1521
    move-result-object v0

    .line 1522
    :cond_54
    if-nez p2, :cond_55

    .line 1523
    .line 1524
    sget-object v2, Lyzm;->a:Ljava/util/regex/Pattern;

    .line 1525
    .line 1526
    invoke-virtual {v2, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1527
    .line 1528
    .line 1529
    move-result-object v0

    .line 1530
    invoke-virtual {v0, v1}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 1531
    .line 1532
    .line 1533
    move-result-object v0

    .line 1534
    :cond_55
    sget-object v2, Lyzm;->c:Ljava/util/regex/Pattern;

    .line 1535
    .line 1536
    invoke-virtual {v2, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 1537
    .line 1538
    .line 1539
    move-result-object v0

    .line 1540
    invoke-virtual {v0, v1}, Ljava/util/regex/Matcher;->replaceAll(Ljava/lang/String;)Ljava/lang/String;

    .line 1541
    .line 1542
    .line 1543
    move-result-object v0

    .line 1544
    invoke-virtual {v0}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 1545
    .line 1546
    .line 1547
    move-result-object v0

    .line 1548
    return-object v0
.end method
