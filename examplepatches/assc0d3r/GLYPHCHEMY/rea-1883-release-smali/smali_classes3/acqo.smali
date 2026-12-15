.class public final Lacqo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljavax/net/ssl/HostnameVerifier;


# static fields
.field public static final a:Lacqo;

.field private static final b:Ljava/util/regex/Pattern;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lacqo;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lacqo;->a:Lacqo;

    .line 7
    .line 8
    const-string v0, "([0-9a-fA-F]*:[0-9a-fA-F:.]*)|([\\d.]+)"

    .line 9
    .line 10
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Lacqo;->b:Ljava/util/regex/Pattern;

    .line 15
    .line 16
    return-void
.end method

.method private static a(Ljava/security/cert/X509Certificate;I)Ljava/util/List;
    .locals 4

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    :try_start_0
    invoke-virtual {p0}, Ljava/security/cert/X509Certificate;->getSubjectAlternativeNames()Ljava/util/Collection;

    .line 7
    .line 8
    .line 9
    move-result-object p0

    .line 10
    if-nez p0, :cond_0

    .line 11
    .line 12
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 13
    .line 14
    goto :goto_1

    .line 15
    :cond_0
    invoke-interface {p0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    if-eqz v1, :cond_2

    .line 24
    .line 25
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    check-cast v1, Ljava/util/List;

    .line 30
    .line 31
    if-eqz v1, :cond_1

    .line 32
    .line 33
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 34
    .line 35
    .line 36
    move-result v2

    .line 37
    const/4 v3, 0x2

    .line 38
    if-lt v2, v3, :cond_1

    .line 39
    .line 40
    const/4 v2, 0x0

    .line 41
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 42
    .line 43
    .line 44
    move-result-object v2

    .line 45
    check-cast v2, Ljava/lang/Integer;

    .line 46
    .line 47
    if-eqz v2, :cond_1

    .line 48
    .line 49
    invoke-virtual {v2}, Ljava/lang/Integer;->intValue()I

    .line 50
    .line 51
    .line 52
    move-result v2

    .line 53
    if-ne v2, p1, :cond_1

    .line 54
    .line 55
    const/4 v2, 0x1

    .line 56
    invoke-interface {v1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 57
    .line 58
    .line 59
    move-result-object v1

    .line 60
    check-cast v1, Ljava/lang/String;

    .line 61
    .line 62
    if-eqz v1, :cond_1

    .line 63
    .line 64
    invoke-interface {v0, v1}, Ljava/util/List;->add(Ljava/lang/Object;)Z
    :try_end_0
    .catch Ljava/security/cert/CertificateParsingException; {:try_start_0 .. :try_end_0} :catch_0

    .line 65
    .line 66
    .line 67
    :cond_1
    goto :goto_0

    .line 68
    :catch_0
    sget-object v0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 69
    .line 70
    :cond_2
    :goto_1
    return-object v0
.end method

.method private static final b(Ljava/lang/String;Ljava/lang/String;)Z
    .locals 6

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_4

    .line 3
    .line 4
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    if-eqz v1, :cond_4

    .line 9
    .line 10
    const-string v1, "."

    .line 11
    .line 12
    invoke-virtual {p0, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-nez v2, :cond_4

    .line 17
    .line 18
    const-string v2, ".."

    .line 19
    .line 20
    invoke-virtual {p0, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 21
    .line 22
    .line 23
    move-result v3

    .line 24
    if-nez v3, :cond_4

    .line 25
    .line 26
    if-eqz p1, :cond_4

    .line 27
    .line 28
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 29
    .line 30
    .line 31
    move-result v3

    .line 32
    if-eqz v3, :cond_4

    .line 33
    .line 34
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    if-nez v3, :cond_4

    .line 39
    .line 40
    invoke-virtual {p1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-nez v2, :cond_4

    .line 45
    .line 46
    invoke-virtual {p0, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 47
    .line 48
    .line 49
    move-result v2

    .line 50
    if-nez v2, :cond_0

    .line 51
    .line 52
    invoke-virtual {p0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p0

    .line 56
    :cond_0
    invoke-virtual {p1, v1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-nez v2, :cond_1

    .line 61
    .line 62
    invoke-virtual {p1, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    :cond_1
    invoke-static {p1}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object p1

    .line 70
    const-string v1, "*"

    .line 71
    .line 72
    invoke-virtual {p1, v1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 73
    .line 74
    .line 75
    move-result v1

    .line 76
    if-nez v1, :cond_2

    .line 77
    .line 78
    invoke-virtual {p0, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 79
    .line 80
    .line 81
    move-result v0

    .line 82
    goto :goto_0

    .line 83
    :cond_2
    const-string v1, "*."

    .line 84
    .line 85
    invoke-virtual {p1, v1}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 86
    .line 87
    .line 88
    move-result v2

    .line 89
    if-eqz v2, :cond_4

    .line 90
    .line 91
    const/16 v2, 0x2a

    .line 92
    .line 93
    const/4 v3, 0x1

    .line 94
    invoke-virtual {p1, v2, v3}, Ljava/lang/String;->indexOf(II)I

    .line 95
    .line 96
    .line 97
    move-result v2

    .line 98
    const/4 v4, -0x1

    .line 99
    if-ne v2, v4, :cond_4

    .line 100
    .line 101
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 102
    .line 103
    .line 104
    move-result v2

    .line 105
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 106
    .line 107
    .line 108
    move-result v5

    .line 109
    if-lt v2, v5, :cond_4

    .line 110
    .line 111
    invoke-virtual {v1, p1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v1

    .line 115
    if-nez v1, :cond_4

    .line 116
    .line 117
    invoke-virtual {p1, v3}, Ljava/lang/String;->substring(I)Ljava/lang/String;

    .line 118
    .line 119
    .line 120
    move-result-object p1

    .line 121
    invoke-virtual {p0, p1}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 122
    .line 123
    .line 124
    move-result v1

    .line 125
    if-eqz v1, :cond_4

    .line 126
    .line 127
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 128
    .line 129
    .line 130
    move-result v1

    .line 131
    invoke-virtual {p1}, Ljava/lang/String;->length()I

    .line 132
    .line 133
    .line 134
    move-result p1

    .line 135
    sub-int/2addr v1, p1

    .line 136
    if-lez v1, :cond_3

    .line 137
    .line 138
    const/16 p1, 0x2e

    .line 139
    .line 140
    add-int/2addr v1, v4

    .line 141
    invoke-virtual {p0, p1, v1}, Ljava/lang/String;->lastIndexOf(II)I

    .line 142
    .line 143
    .line 144
    move-result p0

    .line 145
    if-ne p0, v4, :cond_4

    .line 146
    .line 147
    :cond_3
    move v0, v3

    .line 148
    :cond_4
    :goto_0
    return v0
.end method


# virtual methods
.method public final verify(Ljava/lang/String;Ljavax/net/ssl/SSLSession;)Z
    .locals 16

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    invoke-static {v0}, Lswq;->p(Ljava/lang/CharSequence;)I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    const/4 v3, 0x0

    .line 12
    if-ne v1, v2, :cond_1d

    .line 13
    .line 14
    :try_start_0
    invoke-interface/range {p2 .. p2}, Ljavax/net/ssl/SSLSession;->getPeerCertificates()[Ljava/security/cert/Certificate;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    aget-object v1, v1, v3

    .line 19
    .line 20
    check-cast v1, Ljava/security/cert/X509Certificate;

    .line 21
    .line 22
    sget-object v2, Lacqo;->b:Ljava/util/regex/Pattern;

    .line 23
    .line 24
    invoke-virtual {v2, v0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    invoke-virtual {v2}, Ljava/util/regex/Matcher;->matches()Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    const/4 v2, 0x7

    .line 35
    invoke-static {v1, v2}, Lacqo;->a(Ljava/security/cert/X509Certificate;I)Ljava/util/List;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    move v5, v3

    .line 44
    :goto_0
    if-ge v5, v2, :cond_1e

    .line 45
    .line 46
    invoke-interface {v1, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v6

    .line 50
    check-cast v6, Ljava/lang/String;

    .line 51
    .line 52
    invoke-virtual {v0, v6}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 53
    .line 54
    .line 55
    move-result v6

    .line 56
    if-nez v6, :cond_1

    .line 57
    .line 58
    add-int/lit8 v5, v5, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_0
    invoke-static {v0}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    const/4 v2, 0x2

    .line 66
    invoke-static {v1, v2}, Lacqo;->a(Ljava/security/cert/X509Certificate;I)Ljava/util/List;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    move v6, v3

    .line 75
    move v7, v6

    .line 76
    :goto_1
    if-ge v6, v5, :cond_3

    .line 77
    .line 78
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v7

    .line 82
    check-cast v7, Ljava/lang/String;

    .line 83
    .line 84
    invoke-static {v0, v7}, Lacqo;->b(Ljava/lang/String;Ljava/lang/String;)Z

    .line 85
    .line 86
    .line 87
    move-result v7

    .line 88
    if-eqz v7, :cond_2

    .line 89
    .line 90
    :cond_1
    const/4 v3, 0x1

    .line 91
    return v3

    .line 92
    :cond_2
    add-int/lit8 v6, v6, 0x1

    .line 93
    .line 94
    const/4 v7, 0x1

    .line 95
    goto :goto_1

    .line 96
    :cond_3
    if-nez v7, :cond_1d

    .line 97
    .line 98
    invoke-virtual {v1}, Ljava/security/cert/X509Certificate;->getSubjectX500Principal()Ljavax/security/auth/x500/X500Principal;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    new-instance v2, Lacqn;

    .line 103
    .line 104
    invoke-direct {v2, v1}, Lacqn;-><init>(Ljavax/security/auth/x500/X500Principal;)V

    .line 105
    .line 106
    .line 107
    const-string v1, "cn"

    .line 108
    .line 109
    iput v3, v2, Lacqn;->c:I

    .line 110
    .line 111
    iput v3, v2, Lacqn;->d:I

    .line 112
    .line 113
    iput v3, v2, Lacqn;->e:I

    .line 114
    .line 115
    iput v3, v2, Lacqn;->f:I

    .line 116
    .line 117
    iget-object v5, v2, Lacqn;->a:Ljava/lang/String;

    .line 118
    .line 119
    invoke-virtual {v5}, Ljava/lang/String;->toCharArray()[C

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    iput-object v6, v2, Lacqn;->g:[C

    .line 124
    .line 125
    invoke-virtual {v2}, Lacqn;->c()Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v6

    .line 129
    if-eqz v6, :cond_16

    .line 130
    .line 131
    :goto_2
    const-string v8, ""

    .line 132
    .line 133
    iget v9, v2, Lacqn;->c:I

    .line 134
    .line 135
    iget v10, v2, Lacqn;->b:I

    .line 136
    .line 137
    if-eq v9, v10, :cond_16

    .line 138
    .line 139
    iget-object v11, v2, Lacqn;->g:[C

    .line 140
    .line 141
    aget-char v11, v11, v9
    :try_end_0
    .catch Ljavax/net/ssl/SSLException; {:try_start_0 .. :try_end_0} :catch_0

    .line 142
    .line 143
    const/16 v12, 0x5c

    .line 144
    .line 145
    const/16 v13, 0x22

    .line 146
    .line 147
    const-string v14, "Unexpected end of DN: "

    .line 148
    .line 149
    const/16 v15, 0x3b

    .line 150
    .line 151
    const/16 v3, 0x2c

    .line 152
    .line 153
    const/16 p2, 0x1

    .line 154
    .line 155
    const/16 v4, 0x2b

    .line 156
    .line 157
    const/16 v7, 0x20

    .line 158
    .line 159
    if-eq v11, v13, :cond_12

    .line 160
    .line 161
    const/16 v13, 0x23

    .line 162
    .line 163
    if-eq v11, v13, :cond_a

    .line 164
    .line 165
    if-eq v11, v4, :cond_14

    .line 166
    .line 167
    if-eq v11, v3, :cond_14

    .line 168
    .line 169
    if-eq v11, v15, :cond_14

    .line 170
    .line 171
    :try_start_1
    iput v9, v2, Lacqn;->d:I

    .line 172
    .line 173
    iput v9, v2, Lacqn;->e:I

    .line 174
    .line 175
    :goto_3
    iget v8, v2, Lacqn;->c:I

    .line 176
    .line 177
    if-lt v8, v10, :cond_4

    .line 178
    .line 179
    new-instance v8, Ljava/lang/String;

    .line 180
    .line 181
    iget-object v7, v2, Lacqn;->g:[C

    .line 182
    .line 183
    iget v9, v2, Lacqn;->d:I

    .line 184
    .line 185
    iget v11, v2, Lacqn;->e:I

    .line 186
    .line 187
    sub-int/2addr v11, v9

    .line 188
    invoke-direct {v8, v7, v9, v11}, Ljava/lang/String;-><init>([CII)V

    .line 189
    .line 190
    .line 191
    goto/16 :goto_b

    .line 192
    .line 193
    :cond_4
    iget-object v9, v2, Lacqn;->g:[C

    .line 194
    .line 195
    aget-char v11, v9, v8

    .line 196
    .line 197
    if-eq v11, v7, :cond_7

    .line 198
    .line 199
    if-eq v11, v15, :cond_6

    .line 200
    .line 201
    if-eq v11, v12, :cond_5

    .line 202
    .line 203
    if-eq v11, v4, :cond_6

    .line 204
    .line 205
    if-eq v11, v3, :cond_6

    .line 206
    .line 207
    iget v13, v2, Lacqn;->e:I

    .line 208
    .line 209
    add-int/lit8 v14, v13, 0x1

    .line 210
    .line 211
    iput v14, v2, Lacqn;->e:I

    .line 212
    .line 213
    aput-char v11, v9, v13

    .line 214
    .line 215
    add-int/lit8 v8, v8, 0x1

    .line 216
    .line 217
    iput v8, v2, Lacqn;->c:I

    .line 218
    .line 219
    goto :goto_5

    .line 220
    :cond_5
    iget v8, v2, Lacqn;->e:I

    .line 221
    .line 222
    add-int/lit8 v11, v8, 0x1

    .line 223
    .line 224
    iput v11, v2, Lacqn;->e:I

    .line 225
    .line 226
    invoke-virtual {v2}, Lacqn;->a()C

    .line 227
    .line 228
    .line 229
    move-result v11

    .line 230
    aput-char v11, v9, v8

    .line 231
    .line 232
    iget v8, v2, Lacqn;->c:I

    .line 233
    .line 234
    add-int/lit8 v8, v8, 0x1

    .line 235
    .line 236
    iput v8, v2, Lacqn;->c:I

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_6
    new-instance v8, Ljava/lang/String;

    .line 240
    .line 241
    iget v7, v2, Lacqn;->d:I

    .line 242
    .line 243
    iget v11, v2, Lacqn;->e:I

    .line 244
    .line 245
    sub-int/2addr v11, v7

    .line 246
    invoke-direct {v8, v9, v7, v11}, Ljava/lang/String;-><init>([CII)V

    .line 247
    .line 248
    .line 249
    goto/16 :goto_b

    .line 250
    .line 251
    :cond_7
    iget v11, v2, Lacqn;->e:I

    .line 252
    .line 253
    iput v11, v2, Lacqn;->f:I

    .line 254
    .line 255
    add-int/lit8 v8, v8, 0x1

    .line 256
    .line 257
    iput v8, v2, Lacqn;->c:I

    .line 258
    .line 259
    add-int/lit8 v8, v11, 0x1

    .line 260
    .line 261
    iput v8, v2, Lacqn;->e:I

    .line 262
    .line 263
    aput-char v7, v9, v11

    .line 264
    .line 265
    :goto_4
    iget v8, v2, Lacqn;->c:I

    .line 266
    .line 267
    if-ge v8, v10, :cond_8

    .line 268
    .line 269
    iget-object v9, v2, Lacqn;->g:[C

    .line 270
    .line 271
    aget-char v11, v9, v8

    .line 272
    .line 273
    if-ne v11, v7, :cond_8

    .line 274
    .line 275
    iget v11, v2, Lacqn;->e:I

    .line 276
    .line 277
    add-int/lit8 v13, v11, 0x1

    .line 278
    .line 279
    iput v13, v2, Lacqn;->e:I

    .line 280
    .line 281
    aput-char v7, v9, v11

    .line 282
    .line 283
    add-int/lit8 v8, v8, 0x1

    .line 284
    .line 285
    iput v8, v2, Lacqn;->c:I

    .line 286
    .line 287
    goto :goto_4

    .line 288
    :cond_8
    if-eq v8, v10, :cond_9

    .line 289
    .line 290
    iget-object v9, v2, Lacqn;->g:[C

    .line 291
    .line 292
    aget-char v8, v9, v8

    .line 293
    .line 294
    if-eq v8, v3, :cond_9

    .line 295
    .line 296
    if-eq v8, v4, :cond_9

    .line 297
    .line 298
    if-eq v8, v15, :cond_9

    .line 299
    .line 300
    :goto_5
    goto :goto_3

    .line 301
    :cond_9
    new-instance v8, Ljava/lang/String;

    .line 302
    .line 303
    iget-object v7, v2, Lacqn;->g:[C

    .line 304
    .line 305
    iget v9, v2, Lacqn;->d:I

    .line 306
    .line 307
    iget v11, v2, Lacqn;->f:I

    .line 308
    .line 309
    sub-int/2addr v11, v9

    .line 310
    invoke-direct {v8, v7, v9, v11}, Ljava/lang/String;-><init>([CII)V

    .line 311
    .line 312
    .line 313
    goto/16 :goto_b

    .line 314
    .line 315
    :cond_a
    add-int/lit8 v8, v9, 0x4

    .line 316
    .line 317
    if-ge v8, v10, :cond_11

    .line 318
    .line 319
    iput v9, v2, Lacqn;->d:I

    .line 320
    .line 321
    add-int/lit8 v9, v9, 0x1

    .line 322
    .line 323
    iput v9, v2, Lacqn;->c:I

    .line 324
    .line 325
    :goto_6
    iget v8, v2, Lacqn;->c:I

    .line 326
    .line 327
    if-eq v8, v10, :cond_d

    .line 328
    .line 329
    iget-object v9, v2, Lacqn;->g:[C

    .line 330
    .line 331
    aget-char v11, v9, v8

    .line 332
    .line 333
    if-eq v11, v4, :cond_d

    .line 334
    .line 335
    if-eq v11, v3, :cond_d

    .line 336
    .line 337
    if-eq v11, v15, :cond_d

    .line 338
    .line 339
    if-ne v11, v7, :cond_b

    .line 340
    .line 341
    iput v8, v2, Lacqn;->e:I

    .line 342
    .line 343
    add-int/lit8 v8, v8, 0x1

    .line 344
    .line 345
    iput v8, v2, Lacqn;->c:I

    .line 346
    .line 347
    :goto_7
    iget v8, v2, Lacqn;->c:I

    .line 348
    .line 349
    if-ge v8, v10, :cond_e

    .line 350
    .line 351
    iget-object v9, v2, Lacqn;->g:[C

    .line 352
    .line 353
    aget-char v9, v9, v8

    .line 354
    .line 355
    if-ne v9, v7, :cond_e

    .line 356
    .line 357
    add-int/lit8 v8, v8, 0x1

    .line 358
    .line 359
    iput v8, v2, Lacqn;->c:I

    .line 360
    .line 361
    goto :goto_7

    .line 362
    :cond_b
    const/16 v12, 0x41

    .line 363
    .line 364
    if-lt v11, v12, :cond_c

    .line 365
    .line 366
    const/16 v12, 0x46

    .line 367
    .line 368
    if-gt v11, v12, :cond_c

    .line 369
    .line 370
    add-int/lit8 v11, v11, 0x20

    .line 371
    .line 372
    int-to-char v11, v11

    .line 373
    aput-char v11, v9, v8

    .line 374
    .line 375
    :cond_c
    add-int/lit8 v8, v8, 0x1

    .line 376
    .line 377
    iput v8, v2, Lacqn;->c:I

    .line 378
    .line 379
    goto :goto_6

    .line 380
    :cond_d
    iput v8, v2, Lacqn;->e:I

    .line 381
    .line 382
    :cond_e
    iget v7, v2, Lacqn;->e:I

    .line 383
    .line 384
    iget v8, v2, Lacqn;->d:I

    .line 385
    .line 386
    sub-int/2addr v7, v8

    .line 387
    const/4 v9, 0x5

    .line 388
    if-lt v7, v9, :cond_10

    .line 389
    .line 390
    and-int/lit8 v9, v7, 0x1

    .line 391
    .line 392
    if-eqz v9, :cond_10

    .line 393
    .line 394
    shr-int/lit8 v9, v7, 0x1

    .line 395
    .line 396
    new-array v11, v9, [B

    .line 397
    .line 398
    add-int/lit8 v8, v8, 0x1

    .line 399
    .line 400
    const/4 v12, 0x0

    .line 401
    :goto_8
    if-ge v12, v9, :cond_f

    .line 402
    .line 403
    invoke-virtual {v2, v8}, Lacqn;->b(I)I

    .line 404
    .line 405
    .line 406
    move-result v13

    .line 407
    int-to-byte v13, v13

    .line 408
    aput-byte v13, v11, v12

    .line 409
    .line 410
    add-int/lit8 v12, v12, 0x1

    .line 411
    .line 412
    add-int/lit8 v8, v8, 0x2

    .line 413
    .line 414
    goto :goto_8

    .line 415
    :cond_f
    new-instance v8, Ljava/lang/String;

    .line 416
    .line 417
    iget-object v9, v2, Lacqn;->g:[C

    .line 418
    .line 419
    iget v11, v2, Lacqn;->d:I

    .line 420
    .line 421
    invoke-direct {v8, v9, v11, v7}, Ljava/lang/String;-><init>([CII)V

    .line 422
    .line 423
    .line 424
    goto :goto_b

    .line 425
    :cond_10
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 426
    .line 427
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 428
    .line 429
    .line 430
    move-result-object v1

    .line 431
    invoke-virtual {v14, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 432
    .line 433
    .line 434
    move-result-object v1

    .line 435
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    throw v0

    .line 439
    :cond_11
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 440
    .line 441
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 442
    .line 443
    .line 444
    move-result-object v1

    .line 445
    invoke-virtual {v14, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 446
    .line 447
    .line 448
    move-result-object v1

    .line 449
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 450
    .line 451
    .line 452
    throw v0

    .line 453
    :cond_12
    add-int/lit8 v9, v9, 0x1

    .line 454
    .line 455
    iput v9, v2, Lacqn;->c:I

    .line 456
    .line 457
    iput v9, v2, Lacqn;->d:I

    .line 458
    .line 459
    iput v9, v2, Lacqn;->e:I

    .line 460
    .line 461
    :goto_9
    iget v8, v2, Lacqn;->c:I

    .line 462
    .line 463
    if-eq v8, v10, :cond_1c

    .line 464
    .line 465
    iget-object v9, v2, Lacqn;->g:[C

    .line 466
    .line 467
    aget-char v11, v9, v8

    .line 468
    .line 469
    if-ne v11, v13, :cond_1a

    .line 470
    .line 471
    add-int/lit8 v8, v8, 0x1

    .line 472
    .line 473
    iput v8, v2, Lacqn;->c:I

    .line 474
    .line 475
    :goto_a
    iget v8, v2, Lacqn;->c:I

    .line 476
    .line 477
    if-ge v8, v10, :cond_13

    .line 478
    .line 479
    iget-object v9, v2, Lacqn;->g:[C

    .line 480
    .line 481
    aget-char v9, v9, v8

    .line 482
    .line 483
    if-ne v9, v7, :cond_13

    .line 484
    .line 485
    add-int/lit8 v8, v8, 0x1

    .line 486
    .line 487
    iput v8, v2, Lacqn;->c:I

    .line 488
    .line 489
    goto :goto_a

    .line 490
    :cond_13
    new-instance v8, Ljava/lang/String;

    .line 491
    .line 492
    iget-object v7, v2, Lacqn;->g:[C

    .line 493
    .line 494
    iget v9, v2, Lacqn;->d:I

    .line 495
    .line 496
    iget v11, v2, Lacqn;->e:I

    .line 497
    .line 498
    sub-int/2addr v11, v9

    .line 499
    invoke-direct {v8, v7, v9, v11}, Ljava/lang/String;-><init>([CII)V

    .line 500
    .line 501
    .line 502
    :cond_14
    :goto_b
    invoke-virtual {v1, v6}, Ljava/lang/String;->equalsIgnoreCase(Ljava/lang/String;)Z

    .line 503
    .line 504
    .line 505
    move-result v6

    .line 506
    if-eqz v6, :cond_15

    .line 507
    .line 508
    move-object v7, v8

    .line 509
    goto :goto_c

    .line 510
    :cond_15
    iget v6, v2, Lacqn;->c:I

    .line 511
    .line 512
    if-lt v6, v10, :cond_17

    .line 513
    .line 514
    :cond_16
    const/4 v7, 0x0

    .line 515
    :goto_c
    if-eqz v7, :cond_1d

    .line 516
    .line 517
    invoke-static {v0, v7}, Lacqo;->b(Ljava/lang/String;Ljava/lang/String;)Z

    .line 518
    .line 519
    .line 520
    move-result v3

    .line 521
    goto :goto_e

    .line 522
    :cond_17
    iget-object v7, v2, Lacqn;->g:[C

    .line 523
    .line 524
    aget-char v7, v7, v6
    :try_end_1
    .catch Ljavax/net/ssl/SSLException; {:try_start_1 .. :try_end_1} :catch_0

    .line 525
    .line 526
    const-string v8, "Malformed DN: "

    .line 527
    .line 528
    if-eq v7, v3, :cond_18

    .line 529
    .line 530
    if-eq v7, v15, :cond_18

    .line 531
    .line 532
    if-eq v7, v4, :cond_18

    .line 533
    .line 534
    :try_start_2
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 535
    .line 536
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 537
    .line 538
    .line 539
    move-result-object v1

    .line 540
    invoke-virtual {v8, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 541
    .line 542
    .line 543
    move-result-object v1

    .line 544
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 545
    .line 546
    .line 547
    throw v0

    .line 548
    :cond_18
    add-int/lit8 v6, v6, 0x1

    .line 549
    .line 550
    iput v6, v2, Lacqn;->c:I

    .line 551
    .line 552
    invoke-virtual {v2}, Lacqn;->c()Ljava/lang/String;

    .line 553
    .line 554
    .line 555
    move-result-object v6

    .line 556
    if-eqz v6, :cond_19

    .line 557
    .line 558
    goto/16 :goto_2

    .line 559
    .line 560
    :cond_19
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 561
    .line 562
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 563
    .line 564
    .line 565
    move-result-object v1

    .line 566
    invoke-virtual {v8, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 567
    .line 568
    .line 569
    move-result-object v1

    .line 570
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 571
    .line 572
    .line 573
    throw v0

    .line 574
    :cond_1a
    iget v8, v2, Lacqn;->e:I

    .line 575
    .line 576
    if-ne v11, v12, :cond_1b

    .line 577
    .line 578
    invoke-virtual {v2}, Lacqn;->a()C

    .line 579
    .line 580
    .line 581
    move-result v11

    .line 582
    aput-char v11, v9, v8

    .line 583
    .line 584
    goto :goto_d

    .line 585
    :cond_1b
    aput-char v11, v9, v8

    .line 586
    .line 587
    :goto_d
    iget v8, v2, Lacqn;->c:I

    .line 588
    .line 589
    add-int/lit8 v8, v8, 0x1

    .line 590
    .line 591
    iput v8, v2, Lacqn;->c:I

    .line 592
    .line 593
    iget v8, v2, Lacqn;->e:I

    .line 594
    .line 595
    add-int/lit8 v8, v8, 0x1

    .line 596
    .line 597
    iput v8, v2, Lacqn;->e:I

    .line 598
    .line 599
    goto/16 :goto_9

    .line 600
    .line 601
    :cond_1c
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 602
    .line 603
    invoke-static {v5}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 604
    .line 605
    .line 606
    move-result-object v1

    .line 607
    invoke-virtual {v14, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 608
    .line 609
    .line 610
    move-result-object v1

    .line 611
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 612
    .line 613
    .line 614
    throw v0
    :try_end_2
    .catch Ljavax/net/ssl/SSLException; {:try_start_2 .. :try_end_2} :catch_0

    .line 615
    :catch_0
    :cond_1d
    const/4 v3, 0x0

    .line 616
    :cond_1e
    :goto_e
    return v3
.end method
