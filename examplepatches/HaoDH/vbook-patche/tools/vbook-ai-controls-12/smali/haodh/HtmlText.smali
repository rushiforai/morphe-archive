.class public final Lhaodh/HtmlText;
.super Ljava/lang/Object;

.method public static D(Ljava/lang/String;)Lzn5;
    .locals 3

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    new-instance v0, Lxg8;

    .line 5
    .line 6
    invoke-direct {v0}, Lxg8;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Ljava/io/StringReader;

    .line 10
    .line 11
    invoke-direct {v1, p0}, Ljava/io/StringReader;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    new-instance p0, Lded;

    .line 15
    .line 16
    invoke-direct {p0, v0}, Lded;-><init>(Loqj;)V

    .line 17
    .line 18
    .line 19
    const-string v2, ""

    .line 20
    .line 21
    invoke-virtual {v0, v1, v2, p0}, Loqj;->q(Ljava/io/StringReader;Ljava/lang/String;Lded;)Lzn5;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public static H(Ltd0;)Ltd0;
    .locals 12

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    iget-object v0, p0, Ltd0;->b:Ljava/lang/String;

    .line 5
    .line 6
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    new-array v2, v1, [C

    .line 11
    .line 12
    const/4 v3, 0x0

    .line 13
    move v4, v3

    .line 14
    :goto_0
    if-ge v4, v1, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0, v4}, Ljava/lang/String;->charAt(I)C

    .line 17
    .line 18
    .line 19
    move-result v5

    .line 20
    aput-char v5, v2, v4

    .line 21
    .line 22
    add-int/lit8 v4, v4, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    new-array v0, v1, [Z

    .line 26
    .line 27
    move v4, v3

    .line 28
    :goto_1
    const/4 v5, 0x1

    .line 29
    if-ge v4, v1, :cond_1

    .line 30
    .line 31
    aput-boolean v5, v0, v4

    .line 32
    .line 33
    add-int/lit8 v4, v4, 0x1

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_1
    move v4, v3

    .line 37
    move v6, v4

    .line 38
    :goto_2
    if-ge v4, v1, :cond_2

    .line 39
    .line 40
    aget-char v6, v2, v4

    .line 41
    .line 42
    invoke-static {v6}, Lj8g;->t0(C)Z

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    if-eqz v6, :cond_3

    .line 47
    .line 48
    aput-boolean v3, v0, v4

    .line 49
    .line 50
    add-int/lit8 v6, v4, 0x1

    .line 51
    .line 52
    move v11, v6

    .line 53
    move v6, v4

    .line 54
    move v4, v11

    .line 55
    goto :goto_2

    .line 56
    :cond_2
    move v4, v6

    .line 57
    :cond_3
    add-int/lit8 v6, v1, -0x1

    .line 58
    .line 59
    const/4 v7, -0x1

    .line 60
    move v8, v7

    .line 61
    :goto_3
    if-ge v7, v6, :cond_4

    .line 62
    .line 63
    aget-char v8, v2, v6

    .line 64
    .line 65
    invoke-static {v8}, Lj8g;->t0(C)Z

    .line 66
    .line 67
    .line 68
    move-result v8

    .line 69
    if-eqz v8, :cond_5

    .line 70
    .line 71
    aput-boolean v3, v0, v6

    .line 72
    .line 73
    add-int/lit8 v8, v6, -0x1

    .line 74
    .line 75
    move v11, v8

    .line 76
    move v8, v6

    .line 77
    move v6, v11

    .line 78
    goto :goto_3

    .line 79
    :cond_4
    move v6, v8

    .line 80
    :cond_5
    move v7, v4

    .line 81
    :goto_4
    if-gt v7, v6, :cond_a

    .line 82
    .line 83
    aget-boolean v8, v0, v7

    .line 84
    .line 85
    if-eqz v8, :cond_9

    .line 86
    .line 87
    aget-char v8, v2, v7

    .line 88
    .line 89
    const/16 v9, 0xa

    .line 90
    .line 91
    if-eq v8, v9, :cond_6

    .line 92
    .line 93
    const/16 v10, 0xd

    .line 94
    .line 95
    if-ne v8, v10, :cond_9

    .line 96
    .line 97
    :cond_6
    aput-char v9, v2, v7

    .line 98
    .line 99
    add-int/lit8 v8, v7, -0x1

    .line 100
    .line 101
    if-gt v4, v8, :cond_7

    .line 102
    .line 103
    :goto_5
    aget-boolean v9, v0, v8

    .line 104
    .line 105
    if-eqz v9, :cond_7

    .line 106
    .line 107
    aget-char v9, v2, v8

    .line 108
    .line 109
    invoke-static {v9}, Lj8g;->t0(C)Z

    .line 110
    .line 111
    .line 112
    move-result v9

    .line 113
    if-eqz v9, :cond_7

    .line 114
    .line 115
    aput-boolean v3, v0, v8

    .line 116
    .line 117
    if-eq v8, v4, :cond_7

    .line 118
    .line 119
    add-int/lit8 v8, v8, -0x1

    .line 120
    .line 121
    goto :goto_5

    .line 122
    :cond_7
    add-int/lit8 v8, v7, 0x1

    .line 123
    .line 124
    if-gt v8, v6, :cond_9

    .line 125
    .line 126
    :goto_6
    aget-boolean v9, v0, v8

    .line 127
    .line 128
    if-eqz v9, :cond_8

    .line 129
    .line 130
    aget-char v9, v2, v8

    .line 131
    .line 132
    invoke-static {v9}, Lj8g;->t0(C)Z

    .line 133
    .line 134
    .line 135
    move-result v9

    .line 136
    if-eqz v9, :cond_8

    .line 137
    .line 138
    aput-boolean v3, v0, v8

    .line 139
    .line 140
    if-eq v8, v6, :cond_9

    .line 141
    .line 142
    add-int/lit8 v8, v8, 0x1

    .line 143
    .line 144
    goto :goto_6

    .line 145
    :cond_8
    add-int/lit8 v7, v8, -0x1

    .line 146
    .line 147
    :cond_9
    add-int/2addr v7, v5

    .line 148
    goto :goto_4

    .line 149
    :cond_a
    move v4, v3

    .line 150
    move v5, v4

    .line 151
    :goto_7
    if-ge v4, v1, :cond_c

    .line 152
    .line 153
    aget-boolean v6, v0, v4

    .line 154
    .line 155
    if-eqz v6, :cond_b

    .line 156
    .line 157
    add-int/lit8 v5, v5, 0x1

    .line 158
    .line 159
    :cond_b
    add-int/lit8 v4, v4, 0x1

    .line 160
    .line 161
    goto :goto_7

    .line 162
    :cond_c
    new-instance v4, Ljava/util/ArrayList;

    .line 163
    .line 164
    invoke-direct {v4, v5}, Ljava/util/ArrayList;-><init>(I)V

    .line 165
    .line 166
    .line 167
    :goto_8
    if-ge v3, v1, :cond_e

    .line 168
    .line 169
    aget-boolean v5, v0, v3

    .line 170
    .line 171
    if-eqz v5, :cond_d

    .line 172
    .line 173
    new-instance v5, La3e;

    .line 174
    .line 175
    aget-char v6, v2, v3

    .line 176
    .line 177
    invoke-direct {v5, v6, v3}, La3e;-><init>(CI)V

    .line 178
    .line 179
    .line 180
    invoke-virtual {v4, v5}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 181
    .line 182
    .line 183
    :cond_d
    add-int/lit8 v3, v3, 0x1

    .line 184
    .line 185
    goto :goto_8

    .line 186
    :cond_e
    new-instance v0, Lped;

    .line 187
    .line 188
    invoke-direct {v0, v4}, Lped;-><init>(Ljava/util/List;)V

    .line 189
    .line 190
    .line 191
    invoke-virtual {v0, p0}, Lped;->f(Ltd0;)Ltd0;

    .line 192
    .line 193
    .line 194
    move-result-object p0

    .line 195
    return-object p0
.end method

.method public static w(Ljava/lang/String;)Ljava/lang/String;
    .locals 10

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 5
    .line 6
    .line 7
    move-result v0

    .line 8
    const/4 v1, 0x0

    .line 9
    move v2, v1

    .line 10
    move v3, v2

    .line 11
    :goto_0
    const/16 v4, 0x27

    .line 12
    .line 13
    const/16 v5, 0x26

    .line 14
    .line 15
    const/16 v6, 0x3e

    .line 16
    .line 17
    const/16 v7, 0x3c

    .line 18
    .line 19
    const/16 v8, 0x22

    .line 20
    .line 21
    if-ge v2, v0, :cond_2

    .line 22
    .line 23
    invoke-virtual {p0, v2}, Ljava/lang/String;->charAt(I)C

    .line 24
    .line 25
    .line 26
    move-result v9

    .line 27
    if-eq v9, v8, :cond_0

    .line 28
    .line 29
    if-eq v9, v7, :cond_0

    .line 30
    .line 31
    if-eq v9, v6, :cond_0

    .line 32
    .line 33
    if-eq v9, v5, :cond_0

    .line 34
    .line 35
    if-ne v9, v4, :cond_1

    .line 36
    .line 37
    :cond_0
    const/4 v3, 0x1

    .line 38
    :cond_1
    if-nez v3, :cond_2

    .line 39
    .line 40
    add-int/lit8 v2, v2, 0x1

    .line 41
    .line 42
    goto :goto_0

    .line 43
    :cond_2
    if-nez v3, :cond_3

    .line 44
    .line 45
    return-object p0

    .line 46
    :cond_3
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 47
    .line 48
    .line 49
    move-result v0

    .line 50
    add-int/lit8 v0, v0, 0x10

    .line 51
    .line 52
    new-instance v2, Ljava/lang/StringBuilder;

    .line 53
    .line 54
    invoke-direct {v2, v0}, Ljava/lang/StringBuilder;-><init>(I)V

    .line 55
    .line 56
    .line 57
    invoke-virtual {p0}, Ljava/lang/String;->length()I

    .line 58
    .line 59
    .line 60
    move-result v0

    .line 61
    :goto_1
    if-ge v1, v0, :cond_9

    .line 62
    .line 63
    invoke-virtual {p0, v1}, Ljava/lang/String;->charAt(I)C

    .line 64
    .line 65
    .line 66
    move-result v3

    .line 67
    if-eq v3, v8, :cond_8

    .line 68
    .line 69
    if-eq v3, v7, :cond_7

    .line 70
    .line 71
    if-eq v3, v6, :cond_6

    .line 72
    .line 73
    if-eq v3, v5, :cond_5

    .line 74
    .line 75
    if-eq v3, v4, :cond_4

    .line 76
    .line 77
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 78
    .line 79
    .line 80
    goto :goto_2

    .line 81
    :cond_4
    const-string v3, "&#39;"

    .line 82
    .line 83
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    goto :goto_2

    .line 87
    :cond_5
    const-string v3, "&amp;"

    .line 88
    .line 89
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    goto :goto_2

    .line 93
    :cond_6
    const-string v3, "&gt;"

    .line 94
    .line 95
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    goto :goto_2

    .line 99
    :cond_7
    const-string v3, "&lt;"

    .line 100
    .line 101
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    goto :goto_2

    .line 105
    :cond_8
    const-string v3, "&quot;"

    .line 106
    .line 107
    invoke-virtual {v2, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 108
    .line 109
    .line 110
    :goto_2
    add-int/lit8 v1, v1, 0x1

    .line 111
    .line 112
    goto :goto_1

    .line 113
    :cond_9
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 114
    .line 115
    .line 116
    move-result-object p0

    .line 117
    return-object p0
.end method

.method public static x(Lx66;Z)Ltd0;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 2
    .line 3
    .line 4
    new-instance v0, Lmf8;

    .line 5
    .line 6
    invoke-direct {v0, p1}, Lmf8;-><init>(Z)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lmf8;->g(Lx66;)Ltd0;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method