.class public final Laajw;
.super Ljava/lang/Object;
.source "PG"


# direct methods
.method public static final a(Ljava/lang/reflect/Type;)Ljava/lang/Class;
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p0, :cond_5

    .line 3
    .line 4
    instance-of v1, p0, Ljava/lang/Class;

    .line 5
    .line 6
    if-eqz v1, :cond_0

    .line 7
    .line 8
    check-cast p0, Ljava/lang/Class;

    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    instance-of v1, p0, Ljava/lang/reflect/ParameterizedType;

    .line 12
    .line 13
    if-eqz v1, :cond_1

    .line 14
    .line 15
    check-cast p0, Ljava/lang/reflect/ParameterizedType;

    .line 16
    .line 17
    invoke-interface {p0}, Ljava/lang/reflect/ParameterizedType;->getRawType()Ljava/lang/reflect/Type;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const-string v0, "null cannot be cast to non-null type java.lang.Class<*>"

    .line 22
    .line 23
    invoke-static {p0, v0}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    check-cast p0, Ljava/lang/Class;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_1
    instance-of v1, p0, Ljava/lang/reflect/GenericArrayType;

    .line 30
    .line 31
    const/4 v2, 0x0

    .line 32
    if-eqz v1, :cond_2

    .line 33
    .line 34
    check-cast p0, Ljava/lang/reflect/GenericArrayType;

    .line 35
    .line 36
    invoke-interface {p0}, Ljava/lang/reflect/GenericArrayType;->getGenericComponentType()Ljava/lang/reflect/Type;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    invoke-static {p0}, Laajw;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    invoke-static {p0, v2}, Ljava/lang/reflect/Array;->newInstance(Ljava/lang/Class;I)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    move-result-object p0

    .line 48
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    goto :goto_0

    .line 53
    :cond_2
    instance-of v1, p0, Ljava/lang/reflect/TypeVariable;

    .line 54
    .line 55
    if-eqz v1, :cond_3

    .line 56
    .line 57
    const-class p0, Ljava/lang/Object;

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_3
    instance-of v1, p0, Ljava/lang/reflect/WildcardType;

    .line 61
    .line 62
    if-eqz v1, :cond_4

    .line 63
    .line 64
    check-cast p0, Ljava/lang/reflect/WildcardType;

    .line 65
    .line 66
    invoke-interface {p0}, Ljava/lang/reflect/WildcardType;->getUpperBounds()[Ljava/lang/reflect/Type;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    aget-object p0, p0, v2

    .line 71
    .line 72
    invoke-static {p0}, Laajw;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 73
    .line 74
    .line 75
    move-result-object p0

    .line 76
    :goto_0
    return-object p0

    .line 77
    :cond_4
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 78
    .line 79
    .line 80
    move-result-object v1

    .line 81
    if-eqz v1, :cond_5

    .line 82
    .line 83
    invoke-virtual {v1}, Ljava/lang/Class;->getName()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object v1

    .line 87
    if-eqz v1, :cond_5

    .line 88
    .line 89
    move-object v0, v1

    .line 90
    :cond_5
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 91
    .line 92
    new-instance v2, Ljava/lang/StringBuilder;

    .line 93
    .line 94
    const-string v3, "Expected a Class, ParameterizedType, or GenericArrayType, but <"

    .line 95
    .line 96
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 97
    .line 98
    .line 99
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    const-string p0, "> is of type "

    .line 103
    .line 104
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 105
    .line 106
    .line 107
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 111
    .line 112
    .line 113
    move-result-object p0

    .line 114
    invoke-direct {v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    throw v1
.end method

.method public static final b(Ljava/lang/reflect/Type;)Ljava/lang/reflect/GenericArrayType;
    .locals 1

    .line 1
    const-string v0, "componentType"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget v0, Labsg;->a:I

    .line 7
    .line 8
    invoke-static {p0}, Laajy;->a(Ljava/lang/reflect/Type;)Labsg;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public static final varargs c(Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Ljava/lang/reflect/ParameterizedType;
    .locals 1

    .line 1
    sget v0, Labsi;->b:I

    .line 2
    .line 3
    array-length v0, p1

    .line 4
    invoke-static {p1, v0}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    check-cast p1, [Ljava/lang/reflect/Type;

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-static {v0, p0, p1}, Laajz;->a(Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;[Ljava/lang/reflect/Type;)Labsi;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public static final d(Ljava/lang/reflect/Type;Ljava/lang/Class;)Ljava/lang/reflect/Type;
    .locals 1

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-class v0, Ljava/util/Collection;

    .line 7
    .line 8
    invoke-static {p0, p1, v0}, Laajw;->e(Ljava/lang/reflect/Type;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/reflect/Type;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    instance-of p1, p0, Ljava/lang/reflect/WildcardType;

    .line 13
    .line 14
    const/4 v0, 0x0

    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    check-cast p0, Ljava/lang/reflect/WildcardType;

    .line 18
    .line 19
    invoke-interface {p0}, Ljava/lang/reflect/WildcardType;->getUpperBounds()[Ljava/lang/reflect/Type;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    aget-object p0, p0, v0

    .line 24
    .line 25
    :cond_0
    instance-of p1, p0, Ljava/lang/reflect/ParameterizedType;

    .line 26
    .line 27
    if-eqz p1, :cond_1

    .line 28
    .line 29
    check-cast p0, Ljava/lang/reflect/ParameterizedType;

    .line 30
    .line 31
    invoke-interface {p0}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    aget-object p0, p0, v0

    .line 36
    .line 37
    invoke-static {p0}, Lacyo;->c(Ljava/lang/Object;)V

    .line 38
    .line 39
    .line 40
    goto :goto_0

    .line 41
    :cond_1
    const-class p0, Ljava/lang/Object;

    .line 42
    .line 43
    :goto_0
    return-object p0
.end method

.method public static final e(Ljava/lang/reflect/Type;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/reflect/Type;
    .locals 1

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p0, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const-string v0, "contextRawType"

    .line 7
    .line 8
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {p2, p1}, Ljava/lang/Class;->isAssignableFrom(Ljava/lang/Class;)Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    invoke-static {p0, p1, p2}, Labsj;->h(Ljava/lang/reflect/Type;Ljava/lang/Class;Ljava/lang/Class;)Ljava/lang/reflect/Type;

    .line 18
    .line 19
    .line 20
    move-result-object p2

    .line 21
    invoke-static {p2, p0, p1}, Labsj;->i(Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;Ljava/lang/Class;)Ljava/lang/reflect/Type;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0

    .line 26
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 27
    .line 28
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 29
    .line 30
    .line 31
    throw p0
.end method

.method public static final f(Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;)Z
    .locals 10

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_11

    .line 3
    .line 4
    const/4 v1, 0x0

    .line 5
    if-eqz p0, :cond_10

    .line 6
    .line 7
    instance-of v2, p0, Ljava/lang/Class;

    .line 8
    .line 9
    const-string v3, "getActualTypeArguments(...)"

    .line 10
    .line 11
    const-string v4, "getTypeParameters(...)"

    .line 12
    .line 13
    if-eqz v2, :cond_3

    .line 14
    .line 15
    instance-of v0, p1, Ljava/lang/reflect/GenericArrayType;

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    check-cast p0, Ljava/lang/Class;

    .line 20
    .line 21
    invoke-virtual {p0}, Ljava/lang/Class;->getComponentType()Ljava/lang/Class;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    check-cast p1, Ljava/lang/reflect/GenericArrayType;

    .line 26
    .line 27
    invoke-interface {p1}, Ljava/lang/reflect/GenericArrayType;->getGenericComponentType()Ljava/lang/reflect/Type;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-static {p0, p1}, Laajw;->f(Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    return v0

    .line 36
    :cond_0
    instance-of v0, p1, Ljava/lang/reflect/ParameterizedType;

    .line 37
    .line 38
    if-eqz v0, :cond_2

    .line 39
    .line 40
    invoke-static {p0}, Laajx;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 41
    .line 42
    .line 43
    move-result-object v0

    .line 44
    move-object v2, p1

    .line 45
    check-cast v2, Ljava/lang/reflect/ParameterizedType;

    .line 46
    .line 47
    invoke-interface {v2}, Ljava/lang/reflect/ParameterizedType;->getRawType()Ljava/lang/reflect/Type;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    invoke-static {v0, v5}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_2

    .line 56
    .line 57
    check-cast p0, Ljava/lang/Class;

    .line 58
    .line 59
    invoke-virtual {p0}, Ljava/lang/Class;->getTypeParameters()[Ljava/lang/reflect/TypeVariable;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    invoke-static {p0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 64
    .line 65
    .line 66
    new-instance p1, Ljava/util/ArrayList;

    .line 67
    .line 68
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 69
    .line 70
    .line 71
    array-length v0, p0

    .line 72
    :goto_0
    if-ge v1, v0, :cond_1

    .line 73
    .line 74
    aget-object v4, p0, v1

    .line 75
    .line 76
    invoke-interface {v4}, Ljava/lang/reflect/TypeVariable;->getBounds()[Ljava/lang/reflect/Type;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    const-string v5, "getBounds(...)"

    .line 81
    .line 82
    invoke-static {v4, v5}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 83
    .line 84
    .line 85
    invoke-static {v4}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 86
    .line 87
    .line 88
    move-result-object v4

    .line 89
    invoke-static {p1, v4}, Lzws;->aC(Ljava/util/Collection;Ljava/lang/Iterable;)V

    .line 90
    .line 91
    .line 92
    add-int/lit8 v1, v1, 0x1

    .line 93
    .line 94
    goto :goto_0

    .line 95
    :cond_1
    invoke-interface {v2}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 96
    .line 97
    .line 98
    move-result-object p0

    .line 99
    invoke-static {p0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 100
    .line 101
    .line 102
    invoke-static {p0}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 103
    .line 104
    .line 105
    move-result-object p0

    .line 106
    invoke-static {p1, p0}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 107
    .line 108
    .line 109
    move-result v0

    .line 110
    return v0

    .line 111
    :cond_2
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    move-result v0

    .line 115
    return v0

    .line 116
    :cond_3
    instance-of v2, p0, Ljava/lang/reflect/ParameterizedType;

    .line 117
    .line 118
    if-eqz v2, :cond_c

    .line 119
    .line 120
    instance-of v2, p1, Ljava/lang/Class;

    .line 121
    .line 122
    if-eqz v2, :cond_9

    .line 123
    .line 124
    move-object v2, p0

    .line 125
    check-cast v2, Ljava/lang/reflect/ParameterizedType;

    .line 126
    .line 127
    invoke-interface {v2}, Ljava/lang/reflect/ParameterizedType;->getRawType()Ljava/lang/reflect/Type;

    .line 128
    .line 129
    .line 130
    move-result-object v5

    .line 131
    invoke-static {p1}, Laajx;->a(Ljava/lang/reflect/Type;)Ljava/lang/Class;

    .line 132
    .line 133
    .line 134
    move-result-object v6

    .line 135
    invoke-static {v5, v6}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v5

    .line 139
    if-eqz v5, :cond_9

    .line 140
    .line 141
    check-cast p1, Ljava/lang/Class;

    .line 142
    .line 143
    invoke-virtual {p1}, Ljava/lang/Class;->getTypeParameters()[Ljava/lang/reflect/TypeVariable;

    .line 144
    .line 145
    .line 146
    move-result-object p0

    .line 147
    invoke-static {p0, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    new-instance p1, Ljava/util/ArrayList;

    .line 151
    .line 152
    array-length v0, p0

    .line 153
    invoke-direct {p1, v0}, Ljava/util/ArrayList;-><init>(I)V

    .line 154
    .line 155
    .line 156
    move v4, v1

    .line 157
    :goto_1
    if-ge v4, v0, :cond_4

    .line 158
    .line 159
    aget-object v5, p0, v4

    .line 160
    .line 161
    invoke-interface {v5}, Ljava/lang/reflect/TypeVariable;->getBounds()[Ljava/lang/reflect/Type;

    .line 162
    .line 163
    .line 164
    move-result-object v5

    .line 165
    invoke-interface {p1, v5}, Ljava/util/Collection;->add(Ljava/lang/Object;)Z

    .line 166
    .line 167
    .line 168
    add-int/lit8 v4, v4, 0x1

    .line 169
    .line 170
    goto :goto_1

    .line 171
    :cond_4
    new-array p0, v1, [[Ljava/lang/reflect/Type;

    .line 172
    .line 173
    invoke-interface {p1, p0}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object p0

    .line 177
    check-cast p0, [[Ljava/lang/Object;

    .line 178
    .line 179
    const-string p1, "<this>"

    .line 180
    .line 181
    invoke-static {p0, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 182
    .line 183
    .line 184
    array-length p1, p0

    .line 185
    const-wide/16 v4, 0x0

    .line 186
    .line 187
    move v0, v1

    .line 188
    move-wide v6, v4

    .line 189
    :goto_2
    if-ge v0, p1, :cond_5

    .line 190
    .line 191
    aget-object v8, p0, v0

    .line 192
    .line 193
    array-length v8, v8

    .line 194
    int-to-long v8, v8

    .line 195
    add-long/2addr v6, v8

    .line 196
    add-int/lit8 v0, v0, 0x1

    .line 197
    .line 198
    goto :goto_2

    .line 199
    :cond_5
    cmp-long v0, v6, v4

    .line 200
    .line 201
    if-nez v0, :cond_6

    .line 202
    .line 203
    sget-object p0, Lacuo;->a:Lacuo;

    .line 204
    .line 205
    goto :goto_4

    .line 206
    :cond_6
    const-wide/32 v4, 0x7fffffff

    .line 207
    .line 208
    .line 209
    cmp-long v0, v6, v4

    .line 210
    .line 211
    if-gtz v0, :cond_8

    .line 212
    .line 213
    long-to-int v0, v6

    .line 214
    new-array v5, v0, [Ljava/lang/Object;

    .line 215
    .line 216
    move v6, v1

    .line 217
    :goto_3
    if-ge v1, p1, :cond_7

    .line 218
    .line 219
    aget-object v4, p0, v1

    .line 220
    .line 221
    const/4 v8, 0x0

    .line 222
    const/16 v9, 0xc

    .line 223
    .line 224
    const/4 v7, 0x0

    .line 225
    invoke-static/range {v4 .. v9}, Lacsp;->D([Ljava/lang/Object;[Ljava/lang/Object;IIII)V

    .line 226
    .line 227
    .line 228
    array-length v0, v4

    .line 229
    add-int/2addr v6, v0

    .line 230
    add-int/lit8 v1, v1, 0x1

    .line 231
    .line 232
    goto :goto_3

    .line 233
    :cond_7
    invoke-static {v5}, Lacsp;->g([Ljava/lang/Object;)Ljava/util/List;

    .line 234
    .line 235
    .line 236
    move-result-object p0

    .line 237
    const-string p1, "null cannot be cast to non-null type kotlin.collections.List<T of kotlin.collections.ArraysKt__ArraysKt.flatten>"

    .line 238
    .line 239
    invoke-static {p0, p1}, Lacyo;->d(Ljava/lang/Object;Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    :goto_4
    invoke-interface {v2}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 243
    .line 244
    .line 245
    move-result-object p1

    .line 246
    invoke-static {p1, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    invoke-static {p1}, Lacsp;->s([Ljava/lang/Object;)Ljava/util/List;

    .line 250
    .line 251
    .line 252
    move-result-object p1

    .line 253
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 254
    .line 255
    .line 256
    move-result v0

    .line 257
    return v0

    .line 258
    :cond_8
    const-string p0, "Sum of all arrays lengths ("

    .line 259
    .line 260
    const-string p1, ") exceeds maximum list size (2147483647)"

    .line 261
    .line 262
    invoke-static {v6, v7, p0, p1}, La;->cp(JLjava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 263
    .line 264
    .line 265
    move-result-object p0

    .line 266
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 267
    .line 268
    invoke-direct {p1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 269
    .line 270
    .line 271
    throw p1

    .line 272
    :cond_9
    instance-of v2, p1, Ljava/lang/reflect/ParameterizedType;

    .line 273
    .line 274
    if-eqz v2, :cond_10

    .line 275
    .line 276
    instance-of v2, p0, Labsi;

    .line 277
    .line 278
    if-eqz v2, :cond_a

    .line 279
    .line 280
    move-object v2, p0

    .line 281
    check-cast v2, Labsi;

    .line 282
    .line 283
    iget-object v2, v2, Labsi;->a:[Ljava/lang/reflect/Type;

    .line 284
    .line 285
    goto :goto_5

    .line 286
    :cond_a
    move-object v2, p0

    .line 287
    check-cast v2, Ljava/lang/reflect/ParameterizedType;

    .line 288
    .line 289
    invoke-interface {v2}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 290
    .line 291
    .line 292
    move-result-object v2

    .line 293
    :goto_5
    instance-of v3, p1, Labsi;

    .line 294
    .line 295
    if-eqz v3, :cond_b

    .line 296
    .line 297
    move-object v3, p1

    .line 298
    check-cast v3, Labsi;

    .line 299
    .line 300
    iget-object v3, v3, Labsi;->a:[Ljava/lang/reflect/Type;

    .line 301
    .line 302
    goto :goto_6

    .line 303
    :cond_b
    move-object v3, p1

    .line 304
    check-cast v3, Ljava/lang/reflect/ParameterizedType;

    .line 305
    .line 306
    invoke-interface {v3}, Ljava/lang/reflect/ParameterizedType;->getActualTypeArguments()[Ljava/lang/reflect/Type;

    .line 307
    .line 308
    .line 309
    move-result-object v3

    .line 310
    :goto_6
    check-cast p0, Ljava/lang/reflect/ParameterizedType;

    .line 311
    .line 312
    invoke-interface {p0}, Ljava/lang/reflect/ParameterizedType;->getOwnerType()Ljava/lang/reflect/Type;

    .line 313
    .line 314
    .line 315
    move-result-object v4

    .line 316
    check-cast p1, Ljava/lang/reflect/ParameterizedType;

    .line 317
    .line 318
    invoke-interface {p1}, Ljava/lang/reflect/ParameterizedType;->getOwnerType()Ljava/lang/reflect/Type;

    .line 319
    .line 320
    .line 321
    move-result-object v5

    .line 322
    invoke-static {v4, v5}, Laajw;->f(Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;)Z

    .line 323
    .line 324
    .line 325
    move-result v4

    .line 326
    if-eqz v4, :cond_10

    .line 327
    .line 328
    invoke-interface {p0}, Ljava/lang/reflect/ParameterizedType;->getRawType()Ljava/lang/reflect/Type;

    .line 329
    .line 330
    .line 331
    move-result-object p0

    .line 332
    invoke-interface {p1}, Ljava/lang/reflect/ParameterizedType;->getRawType()Ljava/lang/reflect/Type;

    .line 333
    .line 334
    .line 335
    move-result-object p1

    .line 336
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 337
    .line 338
    .line 339
    move-result p0

    .line 340
    if-eqz p0, :cond_10

    .line 341
    .line 342
    invoke-static {v2, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 343
    .line 344
    .line 345
    move-result p0

    .line 346
    if-eqz p0, :cond_10

    .line 347
    .line 348
    goto :goto_7

    .line 349
    :cond_c
    instance-of v2, p0, Ljava/lang/reflect/GenericArrayType;

    .line 350
    .line 351
    if-eqz v2, :cond_e

    .line 352
    .line 353
    instance-of v0, p1, Ljava/lang/Class;

    .line 354
    .line 355
    if-eqz v0, :cond_d

    .line 356
    .line 357
    check-cast p1, Ljava/lang/Class;

    .line 358
    .line 359
    invoke-virtual {p1}, Ljava/lang/Class;->getComponentType()Ljava/lang/Class;

    .line 360
    .line 361
    .line 362
    move-result-object p1

    .line 363
    check-cast p0, Ljava/lang/reflect/GenericArrayType;

    .line 364
    .line 365
    invoke-interface {p0}, Ljava/lang/reflect/GenericArrayType;->getGenericComponentType()Ljava/lang/reflect/Type;

    .line 366
    .line 367
    .line 368
    move-result-object p0

    .line 369
    invoke-static {p1, p0}, Laajw;->f(Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;)Z

    .line 370
    .line 371
    .line 372
    move-result v0

    .line 373
    goto :goto_7

    .line 374
    :cond_d
    instance-of v0, p1, Ljava/lang/reflect/GenericArrayType;

    .line 375
    .line 376
    if-eqz v0, :cond_10

    .line 377
    .line 378
    check-cast p0, Ljava/lang/reflect/GenericArrayType;

    .line 379
    .line 380
    invoke-interface {p0}, Ljava/lang/reflect/GenericArrayType;->getGenericComponentType()Ljava/lang/reflect/Type;

    .line 381
    .line 382
    .line 383
    move-result-object p0

    .line 384
    check-cast p1, Ljava/lang/reflect/GenericArrayType;

    .line 385
    .line 386
    invoke-interface {p1}, Ljava/lang/reflect/GenericArrayType;->getGenericComponentType()Ljava/lang/reflect/Type;

    .line 387
    .line 388
    .line 389
    move-result-object p1

    .line 390
    invoke-static {p0, p1}, Laajw;->f(Ljava/lang/reflect/Type;Ljava/lang/reflect/Type;)Z

    .line 391
    .line 392
    .line 393
    move-result v0

    .line 394
    goto :goto_7

    .line 395
    :cond_e
    instance-of v2, p0, Ljava/lang/reflect/WildcardType;

    .line 396
    .line 397
    if-eqz v2, :cond_f

    .line 398
    .line 399
    instance-of v2, p1, Ljava/lang/reflect/WildcardType;

    .line 400
    .line 401
    if-eqz v2, :cond_10

    .line 402
    .line 403
    check-cast p0, Ljava/lang/reflect/WildcardType;

    .line 404
    .line 405
    invoke-interface {p0}, Ljava/lang/reflect/WildcardType;->getUpperBounds()[Ljava/lang/reflect/Type;

    .line 406
    .line 407
    .line 408
    move-result-object v2

    .line 409
    check-cast p1, Ljava/lang/reflect/WildcardType;

    .line 410
    .line 411
    invoke-interface {p1}, Ljava/lang/reflect/WildcardType;->getUpperBounds()[Ljava/lang/reflect/Type;

    .line 412
    .line 413
    .line 414
    move-result-object v3

    .line 415
    invoke-static {v2, v3}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 416
    .line 417
    .line 418
    move-result v2

    .line 419
    if-eqz v2, :cond_10

    .line 420
    .line 421
    invoke-interface {p0}, Ljava/lang/reflect/WildcardType;->getLowerBounds()[Ljava/lang/reflect/Type;

    .line 422
    .line 423
    .line 424
    move-result-object p0

    .line 425
    invoke-interface {p1}, Ljava/lang/reflect/WildcardType;->getLowerBounds()[Ljava/lang/reflect/Type;

    .line 426
    .line 427
    .line 428
    move-result-object p1

    .line 429
    invoke-static {p0, p1}, Ljava/util/Arrays;->equals([Ljava/lang/Object;[Ljava/lang/Object;)Z

    .line 430
    .line 431
    .line 432
    move-result p0

    .line 433
    if-eqz p0, :cond_10

    .line 434
    .line 435
    goto :goto_7

    .line 436
    :cond_f
    instance-of v2, p0, Ljava/lang/reflect/TypeVariable;

    .line 437
    .line 438
    if-eqz v2, :cond_10

    .line 439
    .line 440
    instance-of v2, p1, Ljava/lang/reflect/TypeVariable;

    .line 441
    .line 442
    if-eqz v2, :cond_10

    .line 443
    .line 444
    check-cast p0, Ljava/lang/reflect/TypeVariable;

    .line 445
    .line 446
    invoke-interface {p0}, Ljava/lang/reflect/TypeVariable;->getGenericDeclaration()Ljava/lang/reflect/GenericDeclaration;

    .line 447
    .line 448
    .line 449
    move-result-object v2

    .line 450
    check-cast p1, Ljava/lang/reflect/TypeVariable;

    .line 451
    .line 452
    invoke-interface {p1}, Ljava/lang/reflect/TypeVariable;->getGenericDeclaration()Ljava/lang/reflect/GenericDeclaration;

    .line 453
    .line 454
    .line 455
    move-result-object v3

    .line 456
    if-ne v2, v3, :cond_10

    .line 457
    .line 458
    invoke-interface {p0}, Ljava/lang/reflect/TypeVariable;->getName()Ljava/lang/String;

    .line 459
    .line 460
    .line 461
    move-result-object p0

    .line 462
    invoke-interface {p1}, Ljava/lang/reflect/TypeVariable;->getName()Ljava/lang/String;

    .line 463
    .line 464
    .line 465
    move-result-object p1

    .line 466
    invoke-static {p0, p1}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 467
    .line 468
    .line 469
    move-result p0

    .line 470
    if-nez p0, :cond_11

    .line 471
    .line 472
    :cond_10
    move v0, v1

    .line 473
    :cond_11
    :goto_7
    return v0
.end method

.method public static g(JLjava/lang/String;)V
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long p0, p0, v0

    .line 4
    .line 5
    if-ltz p0, :cond_0

    .line 6
    .line 7
    return-void

    .line 8
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 9
    .line 10
    invoke-direct {p0, p2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    throw p0
.end method

.method public static h(DII)Z
    .locals 2

    .line 1
    int-to-double v0, p2

    .line 2
    cmpl-double p2, p0, v0

    .line 3
    .line 4
    if-ltz p2, :cond_0

    .line 5
    .line 6
    int-to-double p2, p3

    .line 7
    cmpg-double p0, p0, p2

    .line 8
    .line 9
    if-gez p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public static i(Ljava/lang/Boolean;)I
    .locals 0

    .line 1
    if-nez p0, :cond_0

    .line 2
    .line 3
    const/4 p0, 0x1

    .line 4
    goto :goto_0

    .line 5
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_1

    .line 10
    .line 11
    const/4 p0, 0x2

    .line 12
    goto :goto_0

    .line 13
    :cond_1
    const/4 p0, 0x3

    .line 14
    :goto_0
    return p0
.end method
