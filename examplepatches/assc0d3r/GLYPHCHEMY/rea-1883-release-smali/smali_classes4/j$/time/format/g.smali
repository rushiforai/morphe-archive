.class public final Lj$/time/format/g;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/time/format/e;


# virtual methods
.method public final h(Lj$/time/format/x;Ljava/lang/StringBuilder;)Z
    .locals 18

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    sget-object v2, Lj$/time/temporal/a;->INSTANT_SECONDS:Lj$/time/temporal/a;

    .line 6
    .line 7
    invoke-virtual {v0, v2}, Lj$/time/format/x;->a(Lj$/time/temporal/m;)Ljava/lang/Long;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    iget-object v0, v0, Lj$/time/format/x;->a:Lj$/time/temporal/TemporalAccessor;

    .line 12
    .line 13
    sget-object v3, Lj$/time/temporal/a;->NANO_OF_SECOND:Lj$/time/temporal/a;

    .line 14
    .line 15
    invoke-interface {v0, v3}, Lj$/time/temporal/TemporalAccessor;->c(Lj$/time/temporal/m;)Z

    .line 16
    .line 17
    .line 18
    move-result v4

    .line 19
    if-eqz v4, :cond_0

    .line 20
    .line 21
    invoke-interface {v0, v3}, Lj$/time/temporal/TemporalAccessor;->v(Lj$/time/temporal/m;)J

    .line 22
    .line 23
    .line 24
    move-result-wide v4

    .line 25
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v0, 0x0

    .line 31
    :goto_0
    const/4 v4, 0x0

    .line 32
    if-eqz v2, :cond_9

    .line 33
    .line 34
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 35
    .line 36
    .line 37
    move-result-wide v5

    .line 38
    const-wide/16 v7, 0x0

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 43
    .line 44
    .line 45
    move-result-wide v9

    .line 46
    goto :goto_1

    .line 47
    :cond_1
    move-wide v9, v7

    .line 48
    :goto_1
    iget-object v0, v3, Lj$/time/temporal/a;->b:Lj$/time/temporal/p;

    .line 49
    .line 50
    invoke-virtual {v0, v9, v10, v3}, Lj$/time/temporal/p;->a(JLj$/time/temporal/m;)I

    .line 51
    .line 52
    .line 53
    move-result v0

    .line 54
    const-wide v2, -0xe79747c00L

    .line 55
    .line 56
    .line 57
    .line 58
    .line 59
    cmp-long v2, v5, v2

    .line 60
    .line 61
    const-string v3, ":00"

    .line 62
    .line 63
    const-wide/16 v9, 0x1

    .line 64
    .line 65
    const/4 v11, 0x1

    .line 66
    const-wide v12, 0xe79747c00L

    .line 67
    .line 68
    .line 69
    .line 70
    .line 71
    const-wide v14, 0x497968bd80L

    .line 72
    .line 73
    .line 74
    .line 75
    .line 76
    if-ltz v2, :cond_3

    .line 77
    .line 78
    const-wide v16, 0x3afff44180L

    .line 79
    .line 80
    .line 81
    .line 82
    .line 83
    sub-long v5, v5, v16

    .line 84
    .line 85
    invoke-static {v5, v6, v14, v15}, Lj$/com/android/tools/r8/c;->C(JJ)J

    .line 86
    .line 87
    .line 88
    move-result-wide v16

    .line 89
    add-long v9, v16, v9

    .line 90
    .line 91
    invoke-static {v5, v6, v14, v15}, Lj$/com/android/tools/r8/c;->M(JJ)J

    .line 92
    .line 93
    .line 94
    move-result-wide v5

    .line 95
    sub-long/2addr v5, v12

    .line 96
    sget-object v2, Lj$/time/ZoneOffset;->UTC:Lj$/time/ZoneOffset;

    .line 97
    .line 98
    invoke-static {v5, v6, v4, v2}, Lj$/time/LocalDateTime;->G(JILj$/time/ZoneOffset;)Lj$/time/LocalDateTime;

    .line 99
    .line 100
    .line 101
    move-result-object v2

    .line 102
    cmp-long v5, v9, v7

    .line 103
    .line 104
    if-lez v5, :cond_2

    .line 105
    .line 106
    const/16 v5, 0x2b

    .line 107
    .line 108
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 109
    .line 110
    .line 111
    invoke-virtual {v1, v9, v10}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 112
    .line 113
    .line 114
    :cond_2
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 115
    .line 116
    .line 117
    iget-object v2, v2, Lj$/time/LocalDateTime;->b:Lj$/time/i;

    .line 118
    .line 119
    iget-byte v2, v2, Lj$/time/i;->c:B

    .line 120
    .line 121
    if-nez v2, :cond_7

    .line 122
    .line 123
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 124
    .line 125
    .line 126
    goto :goto_2

    .line 127
    :cond_3
    add-long/2addr v5, v12

    .line 128
    move-wide/from16 p0, v7

    .line 129
    .line 130
    div-long v7, v5, v14

    .line 131
    .line 132
    rem-long/2addr v5, v14

    .line 133
    sub-long v12, v5, v12

    .line 134
    .line 135
    sget-object v2, Lj$/time/ZoneOffset;->UTC:Lj$/time/ZoneOffset;

    .line 136
    .line 137
    invoke-static {v12, v13, v4, v2}, Lj$/time/LocalDateTime;->G(JILj$/time/ZoneOffset;)Lj$/time/LocalDateTime;

    .line 138
    .line 139
    .line 140
    move-result-object v2

    .line 141
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->length()I

    .line 142
    .line 143
    .line 144
    move-result v12

    .line 145
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/Object;)Ljava/lang/StringBuilder;

    .line 146
    .line 147
    .line 148
    iget-object v13, v2, Lj$/time/LocalDateTime;->b:Lj$/time/i;

    .line 149
    .line 150
    iget-byte v13, v13, Lj$/time/i;->c:B

    .line 151
    .line 152
    if-nez v13, :cond_4

    .line 153
    .line 154
    invoke-virtual {v1, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 155
    .line 156
    .line 157
    :cond_4
    cmp-long v3, v7, p0

    .line 158
    .line 159
    if-gez v3, :cond_7

    .line 160
    .line 161
    iget-object v2, v2, Lj$/time/LocalDateTime;->a:Lj$/time/LocalDate;

    .line 162
    .line 163
    iget v2, v2, Lj$/time/LocalDate;->a:I

    .line 164
    .line 165
    const/16 v3, -0x2710

    .line 166
    .line 167
    if-ne v2, v3, :cond_5

    .line 168
    .line 169
    add-int/lit8 v2, v12, 0x2

    .line 170
    .line 171
    sub-long/2addr v7, v9

    .line 172
    invoke-static {v7, v8}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 173
    .line 174
    .line 175
    move-result-object v3

    .line 176
    invoke-virtual {v1, v12, v2, v3}, Ljava/lang/StringBuilder;->replace(IILjava/lang/String;)Ljava/lang/StringBuilder;

    .line 177
    .line 178
    .line 179
    goto :goto_2

    .line 180
    :cond_5
    cmp-long v2, v5, p0

    .line 181
    .line 182
    if-nez v2, :cond_6

    .line 183
    .line 184
    invoke-virtual {v1, v12, v7, v8}, Ljava/lang/StringBuilder;->insert(IJ)Ljava/lang/StringBuilder;

    .line 185
    .line 186
    .line 187
    goto :goto_2

    .line 188
    :cond_6
    add-int/2addr v12, v11

    .line 189
    invoke-static {v7, v8}, Ljava/lang/Math;->abs(J)J

    .line 190
    .line 191
    .line 192
    move-result-wide v2

    .line 193
    invoke-virtual {v1, v12, v2, v3}, Ljava/lang/StringBuilder;->insert(IJ)Ljava/lang/StringBuilder;

    .line 194
    .line 195
    .line 196
    :cond_7
    :goto_2
    if-lez v0, :cond_8

    .line 197
    .line 198
    const/16 v2, 0x2e

    .line 199
    .line 200
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 201
    .line 202
    .line 203
    const v2, 0x5f5e100

    .line 204
    .line 205
    .line 206
    :goto_3
    if-gtz v0, :cond_a

    .line 207
    .line 208
    rem-int/lit8 v3, v4, 0x3

    .line 209
    .line 210
    if-nez v3, :cond_a

    .line 211
    .line 212
    const/4 v3, -0x2

    .line 213
    if-lt v4, v3, :cond_a

    .line 214
    .line 215
    :cond_8
    const/16 v0, 0x5a

    .line 216
    .line 217
    invoke-virtual {v1, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 218
    .line 219
    .line 220
    move v4, v11

    .line 221
    :cond_9
    return v4

    .line 222
    :cond_a
    div-int v3, v0, v2

    .line 223
    .line 224
    add-int/lit8 v5, v3, 0x30

    .line 225
    .line 226
    int-to-char v5, v5

    .line 227
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 228
    .line 229
    .line 230
    mul-int/2addr v3, v2

    .line 231
    sub-int/2addr v0, v3

    .line 232
    div-int/lit8 v2, v2, 0xa

    .line 233
    .line 234
    add-int/lit8 v4, v4, 0x1

    .line 235
    .line 236
    goto :goto_3
.end method

.method public final i(Lj$/time/format/v;Ljava/lang/CharSequence;I)I
    .locals 16

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    move/from16 v4, p3

    .line 4
    .line 5
    new-instance v1, Lj$/time/format/u;

    .line 6
    .line 7
    invoke-direct {v1}, Lj$/time/format/u;-><init>()V

    .line 8
    .line 9
    .line 10
    sget-object v2, Lj$/time/format/DateTimeFormatter;->ISO_LOCAL_DATE:Lj$/time/format/DateTimeFormatter;

    .line 11
    .line 12
    invoke-virtual {v1, v2}, Lj$/time/format/u;->a(Lj$/time/format/DateTimeFormatter;)V

    .line 13
    .line 14
    .line 15
    const/16 v2, 0x54

    .line 16
    .line 17
    invoke-virtual {v1, v2}, Lj$/time/format/u;->d(C)V

    .line 18
    .line 19
    .line 20
    sget-object v2, Lj$/time/temporal/a;->HOUR_OF_DAY:Lj$/time/temporal/a;

    .line 21
    .line 22
    const/4 v3, 0x2

    .line 23
    invoke-virtual {v1, v2, v3}, Lj$/time/format/u;->m(Lj$/time/temporal/m;I)V

    .line 24
    .line 25
    .line 26
    const/16 v5, 0x3a

    .line 27
    .line 28
    invoke-virtual {v1, v5}, Lj$/time/format/u;->d(C)V

    .line 29
    .line 30
    .line 31
    sget-object v6, Lj$/time/temporal/a;->MINUTE_OF_HOUR:Lj$/time/temporal/a;

    .line 32
    .line 33
    invoke-virtual {v1, v6, v3}, Lj$/time/format/u;->m(Lj$/time/temporal/m;I)V

    .line 34
    .line 35
    .line 36
    invoke-virtual {v1, v5}, Lj$/time/format/u;->d(C)V

    .line 37
    .line 38
    .line 39
    sget-object v5, Lj$/time/temporal/a;->SECOND_OF_MINUTE:Lj$/time/temporal/a;

    .line 40
    .line 41
    invoke-virtual {v1, v5, v3}, Lj$/time/format/u;->m(Lj$/time/temporal/m;I)V

    .line 42
    .line 43
    .line 44
    sget-object v7, Lj$/time/temporal/a;->NANO_OF_SECOND:Lj$/time/temporal/a;

    .line 45
    .line 46
    const/4 v3, 0x0

    .line 47
    const/16 v8, 0x9

    .line 48
    .line 49
    const/4 v9, 0x1

    .line 50
    invoke-virtual {v1, v7, v3, v8, v9}, Lj$/time/format/u;->b(Lj$/time/temporal/a;IIZ)V

    .line 51
    .line 52
    .line 53
    const/16 v8, 0x5a

    .line 54
    .line 55
    invoke-virtual {v1, v8}, Lj$/time/format/u;->d(C)V

    .line 56
    .line 57
    .line 58
    invoke-static {}, Ljava/util/Locale;->getDefault()Ljava/util/Locale;

    .line 59
    .line 60
    .line 61
    move-result-object v8

    .line 62
    sget-object v10, Lj$/time/format/c0;->SMART:Lj$/time/format/c0;

    .line 63
    .line 64
    const/4 v11, 0x0

    .line 65
    invoke-virtual {v1, v8, v10, v11}, Lj$/time/format/u;->r(Ljava/util/Locale;Lj$/time/format/c0;Lj$/time/chrono/r;)Lj$/time/format/DateTimeFormatter;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    iget-object v1, v1, Lj$/time/format/DateTimeFormatter;->a:Lj$/time/format/d;

    .line 70
    .line 71
    iget-boolean v8, v1, Lj$/time/format/d;->b:Z

    .line 72
    .line 73
    if-eqz v8, :cond_0

    .line 74
    .line 75
    new-instance v8, Lj$/time/format/d;

    .line 76
    .line 77
    iget-object v1, v1, Lj$/time/format/d;->a:[Lj$/time/format/e;

    .line 78
    .line 79
    invoke-direct {v8, v1, v3}, Lj$/time/format/d;-><init>([Lj$/time/format/e;Z)V

    .line 80
    .line 81
    .line 82
    move-object v1, v8

    .line 83
    :cond_0
    new-instance v8, Lj$/time/format/v;

    .line 84
    .line 85
    iget-object v10, v0, Lj$/time/format/v;->a:Lj$/time/format/DateTimeFormatter;

    .line 86
    .line 87
    invoke-direct {v8, v10}, Lj$/time/format/v;-><init>(Lj$/time/format/DateTimeFormatter;)V

    .line 88
    .line 89
    .line 90
    iget-boolean v10, v0, Lj$/time/format/v;->b:Z

    .line 91
    .line 92
    iput-boolean v10, v8, Lj$/time/format/v;->b:Z

    .line 93
    .line 94
    iget-boolean v10, v0, Lj$/time/format/v;->c:Z

    .line 95
    .line 96
    iput-boolean v10, v8, Lj$/time/format/v;->c:Z

    .line 97
    .line 98
    move-object/from16 v10, p2

    .line 99
    .line 100
    invoke-virtual {v1, v8, v10, v4}, Lj$/time/format/d;->i(Lj$/time/format/v;Ljava/lang/CharSequence;I)I

    .line 101
    .line 102
    .line 103
    move-result v1

    .line 104
    if-ltz v1, :cond_5

    .line 105
    .line 106
    sget-object v10, Lj$/time/temporal/a;->YEAR:Lj$/time/temporal/a;

    .line 107
    .line 108
    invoke-virtual {v8, v10}, Lj$/time/format/v;->d(Lj$/time/temporal/a;)Ljava/lang/Long;

    .line 109
    .line 110
    .line 111
    move-result-object v10

    .line 112
    invoke-virtual {v10}, Ljava/lang/Long;->longValue()J

    .line 113
    .line 114
    .line 115
    move-result-wide v10

    .line 116
    sget-object v12, Lj$/time/temporal/a;->MONTH_OF_YEAR:Lj$/time/temporal/a;

    .line 117
    .line 118
    invoke-virtual {v8, v12}, Lj$/time/format/v;->d(Lj$/time/temporal/a;)Ljava/lang/Long;

    .line 119
    .line 120
    .line 121
    move-result-object v12

    .line 122
    invoke-virtual {v12}, Ljava/lang/Long;->intValue()I

    .line 123
    .line 124
    .line 125
    move-result v12

    .line 126
    sget-object v13, Lj$/time/temporal/a;->DAY_OF_MONTH:Lj$/time/temporal/a;

    .line 127
    .line 128
    invoke-virtual {v8, v13}, Lj$/time/format/v;->d(Lj$/time/temporal/a;)Ljava/lang/Long;

    .line 129
    .line 130
    .line 131
    move-result-object v13

    .line 132
    invoke-virtual {v13}, Ljava/lang/Long;->intValue()I

    .line 133
    .line 134
    .line 135
    move-result v13

    .line 136
    invoke-virtual {v8, v2}, Lj$/time/format/v;->d(Lj$/time/temporal/a;)Ljava/lang/Long;

    .line 137
    .line 138
    .line 139
    move-result-object v2

    .line 140
    invoke-virtual {v2}, Ljava/lang/Long;->intValue()I

    .line 141
    .line 142
    .line 143
    move-result v2

    .line 144
    invoke-virtual {v8, v6}, Lj$/time/format/v;->d(Lj$/time/temporal/a;)Ljava/lang/Long;

    .line 145
    .line 146
    .line 147
    move-result-object v6

    .line 148
    invoke-virtual {v6}, Ljava/lang/Long;->intValue()I

    .line 149
    .line 150
    .line 151
    move-result v6

    .line 152
    invoke-virtual {v8, v5}, Lj$/time/format/v;->d(Lj$/time/temporal/a;)Ljava/lang/Long;

    .line 153
    .line 154
    .line 155
    move-result-object v5

    .line 156
    invoke-virtual {v8, v7}, Lj$/time/format/v;->d(Lj$/time/temporal/a;)Ljava/lang/Long;

    .line 157
    .line 158
    .line 159
    move-result-object v8

    .line 160
    if-eqz v5, :cond_1

    .line 161
    .line 162
    invoke-virtual {v5}, Ljava/lang/Long;->intValue()I

    .line 163
    .line 164
    .line 165
    move-result v5

    .line 166
    goto :goto_0

    .line 167
    :cond_1
    move v5, v3

    .line 168
    :goto_0
    if-eqz v8, :cond_2

    .line 169
    .line 170
    invoke-virtual {v8}, Ljava/lang/Long;->intValue()I

    .line 171
    .line 172
    .line 173
    move-result v8

    .line 174
    goto :goto_1

    .line 175
    :cond_2
    move v8, v3

    .line 176
    :goto_1
    const/16 v14, 0x18

    .line 177
    .line 178
    if-ne v2, v14, :cond_3

    .line 179
    .line 180
    if-nez v6, :cond_3

    .line 181
    .line 182
    if-nez v5, :cond_3

    .line 183
    .line 184
    if-nez v8, :cond_3

    .line 185
    .line 186
    move v2, v3

    .line 187
    goto :goto_2

    .line 188
    :cond_3
    const/16 v14, 0x17

    .line 189
    .line 190
    if-ne v2, v14, :cond_4

    .line 191
    .line 192
    const/16 v14, 0x3b

    .line 193
    .line 194
    if-ne v6, v14, :cond_4

    .line 195
    .line 196
    const/16 v15, 0x3c

    .line 197
    .line 198
    if-ne v5, v15, :cond_4

    .line 199
    .line 200
    invoke-virtual {v0}, Lj$/time/format/v;->c()Lj$/time/format/b0;

    .line 201
    .line 202
    .line 203
    move-result-object v5

    .line 204
    iput-boolean v9, v5, Lj$/time/format/b0;->d:Z

    .line 205
    .line 206
    move v9, v3

    .line 207
    move v5, v14

    .line 208
    goto :goto_2

    .line 209
    :cond_4
    move v9, v3

    .line 210
    :goto_2
    long-to-int v14, v10

    .line 211
    rem-int/lit16 v14, v14, 0x2710

    .line 212
    .line 213
    :try_start_0
    sget-object v15, Lj$/time/LocalDateTime;->c:Lj$/time/LocalDateTime;

    .line 214
    .line 215
    invoke-static {v14, v12, v13}, Lj$/time/LocalDate;->P(III)Lj$/time/LocalDate;

    .line 216
    .line 217
    .line 218
    move-result-object v12

    .line 219
    invoke-static {v2, v6, v5, v3}, Lj$/time/i;->H(IIII)Lj$/time/i;

    .line 220
    .line 221
    .line 222
    move-result-object v2

    .line 223
    new-instance v3, Lj$/time/LocalDateTime;

    .line 224
    .line 225
    invoke-direct {v3, v12, v2}, Lj$/time/LocalDateTime;-><init>(Lj$/time/LocalDate;Lj$/time/i;)V

    .line 226
    .line 227
    .line 228
    int-to-long v5, v9

    .line 229
    invoke-virtual {v3, v5, v6}, Lj$/time/LocalDateTime;->I(J)Lj$/time/LocalDateTime;

    .line 230
    .line 231
    .line 232
    move-result-object v2

    .line 233
    sget-object v3, Lj$/time/ZoneOffset;->UTC:Lj$/time/ZoneOffset;

    .line 234
    .line 235
    invoke-static {v2, v3}, Lj$/com/android/tools/r8/c;->q(Lj$/time/chrono/e;Lj$/time/ZoneOffset;)J

    .line 236
    .line 237
    .line 238
    move-result-wide v2

    .line 239
    const-wide/16 v5, 0x2710

    .line 240
    .line 241
    div-long/2addr v10, v5

    .line 242
    const-wide v5, 0x497968bd80L

    .line 243
    .line 244
    .line 245
    .line 246
    .line 247
    invoke-static {v10, v11, v5, v6}, Lj$/com/android/tools/r8/c;->O(JJ)J

    .line 248
    .line 249
    .line 250
    move-result-wide v5
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 251
    add-long/2addr v2, v5

    .line 252
    move v5, v1

    .line 253
    sget-object v1, Lj$/time/temporal/a;->INSTANT_SECONDS:Lj$/time/temporal/a;

    .line 254
    .line 255
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 256
    .line 257
    .line 258
    move-result v5

    .line 259
    int-to-long v2, v8

    .line 260
    move-object/from16 v0, p1

    .line 261
    .line 262
    move/from16 v4, p3

    .line 263
    .line 264
    move-object v1, v7

    .line 265
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 266
    .line 267
    .line 268
    move-result v1

    .line 269
    goto :goto_3

    .line 270
    :catch_0
    not-int v1, v4

    .line 271
    :cond_5
    :goto_3
    return v1
.end method

.method public final toString()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "Instant()"

    .line 2
    .line 3
    return-object p0
.end method
