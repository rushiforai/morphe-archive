.class public final Lj$/time/format/q;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/time/format/e;


# instance fields
.field public final a:Lj$/time/temporal/m;

.field public final b:Lj$/time/format/TextStyle;

.field public final c:Lj$/time/format/z;

.field public volatile d:Lj$/time/format/i;


# direct methods
.method public constructor <init>(Lj$/time/temporal/m;Lj$/time/format/TextStyle;Lj$/time/format/z;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 5
    .line 6
    iput-object p2, p0, Lj$/time/format/q;->b:Lj$/time/format/TextStyle;

    .line 7
    .line 8
    iput-object p3, p0, Lj$/time/format/q;->c:Lj$/time/format/z;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final h(Lj$/time/format/x;Ljava/lang/StringBuilder;)Z
    .locals 9

    .line 1
    iget-object v0, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lj$/time/format/x;->a(Lj$/time/temporal/m;)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p1, Lj$/time/format/x;->b:Lj$/time/format/DateTimeFormatter;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    goto :goto_1

    .line 13
    :cond_0
    iget-object v2, p1, Lj$/time/format/x;->a:Lj$/time/temporal/TemporalAccessor;

    .line 14
    .line 15
    sget-object v3, Lj$/time/temporal/n;->b:Lj$/desugar/sun/nio/fs/n;

    .line 16
    .line 17
    invoke-interface {v2, v3}, Lj$/time/temporal/TemporalAccessor;->x(Lj$/time/temporal/TemporalQuery;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    move-object v3, v2

    .line 22
    check-cast v3, Lj$/time/chrono/a;

    .line 23
    .line 24
    if-eqz v3, :cond_1

    .line 25
    .line 26
    sget-object v2, Lj$/time/chrono/r;->c:Lj$/time/chrono/r;

    .line 27
    .line 28
    if-eq v3, v2, :cond_1

    .line 29
    .line 30
    iget-object v2, p0, Lj$/time/format/q;->c:Lj$/time/format/z;

    .line 31
    .line 32
    iget-object v4, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 33
    .line 34
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 35
    .line 36
    .line 37
    move-result-wide v5

    .line 38
    iget-object v7, p0, Lj$/time/format/q;->b:Lj$/time/format/TextStyle;

    .line 39
    .line 40
    iget-object v8, v1, Lj$/time/format/DateTimeFormatter;->b:Ljava/util/Locale;

    .line 41
    .line 42
    invoke-virtual/range {v2 .. v8}, Lj$/time/format/z;->b(Lj$/time/chrono/a;Lj$/time/temporal/m;JLj$/time/format/TextStyle;Ljava/util/Locale;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    goto :goto_0

    .line 47
    :cond_1
    iget-object v2, p0, Lj$/time/format/q;->c:Lj$/time/format/z;

    .line 48
    .line 49
    iget-object v3, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 50
    .line 51
    invoke-virtual {v0}, Ljava/lang/Long;->longValue()J

    .line 52
    .line 53
    .line 54
    move-result-wide v4

    .line 55
    iget-object v6, p0, Lj$/time/format/q;->b:Lj$/time/format/TextStyle;

    .line 56
    .line 57
    iget-object v7, v1, Lj$/time/format/DateTimeFormatter;->b:Ljava/util/Locale;

    .line 58
    .line 59
    invoke-virtual/range {v2 .. v7}, Lj$/time/format/z;->c(Lj$/time/temporal/m;JLj$/time/format/TextStyle;Ljava/util/Locale;)Ljava/lang/String;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    :goto_0
    const/4 v1, 0x1

    .line 64
    if-nez v0, :cond_3

    .line 65
    .line 66
    iget-object v0, p0, Lj$/time/format/q;->d:Lj$/time/format/i;

    .line 67
    .line 68
    if-nez v0, :cond_2

    .line 69
    .line 70
    new-instance v0, Lj$/time/format/i;

    .line 71
    .line 72
    iget-object v2, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 73
    .line 74
    const/16 v3, 0x13

    .line 75
    .line 76
    sget-object v4, Lj$/time/format/d0;->NORMAL:Lj$/time/format/d0;

    .line 77
    .line 78
    invoke-direct {v0, v2, v1, v3, v4}, Lj$/time/format/i;-><init>(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    .line 79
    .line 80
    .line 81
    iput-object v0, p0, Lj$/time/format/q;->d:Lj$/time/format/i;

    .line 82
    .line 83
    :cond_2
    iget-object p0, p0, Lj$/time/format/q;->d:Lj$/time/format/i;

    .line 84
    .line 85
    invoke-virtual {p0, p1, p2}, Lj$/time/format/i;->h(Lj$/time/format/x;Ljava/lang/StringBuilder;)Z

    .line 86
    .line 87
    .line 88
    move-result p0

    .line 89
    goto :goto_1

    .line 90
    :cond_3
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 91
    .line 92
    .line 93
    move p0, v1

    .line 94
    :goto_1
    return p0
.end method

.method public final i(Lj$/time/format/v;Ljava/lang/CharSequence;I)I
    .locals 11

    .line 1
    iget-object v0, p0, Lj$/time/format/q;->c:Lj$/time/format/z;

    .line 2
    .line 3
    iget-object v1, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 4
    .line 5
    invoke-interface {p2}, Ljava/lang/CharSequence;->length()I

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-ltz p3, :cond_a

    .line 10
    .line 11
    if-gt p3, v2, :cond_a

    .line 12
    .line 13
    iget-boolean v2, p1, Lj$/time/format/v;->c:Z

    .line 14
    .line 15
    iget-object v3, p1, Lj$/time/format/v;->a:Lj$/time/format/DateTimeFormatter;

    .line 16
    .line 17
    if-eqz v2, :cond_0

    .line 18
    .line 19
    iget-object v2, p0, Lj$/time/format/q;->b:Lj$/time/format/TextStyle;

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    const/4 v2, 0x0

    .line 23
    :goto_0
    invoke-virtual {p1}, Lj$/time/format/v;->c()Lj$/time/format/b0;

    .line 24
    .line 25
    .line 26
    move-result-object v4

    .line 27
    iget-object v4, v4, Lj$/time/format/b0;->c:Lj$/time/chrono/a;

    .line 28
    .line 29
    if-nez v4, :cond_1

    .line 30
    .line 31
    iget-object v4, p1, Lj$/time/format/v;->a:Lj$/time/format/DateTimeFormatter;

    .line 32
    .line 33
    iget-object v4, v4, Lj$/time/format/DateTimeFormatter;->e:Lj$/time/chrono/r;

    .line 34
    .line 35
    if-nez v4, :cond_1

    .line 36
    .line 37
    sget-object v4, Lj$/time/chrono/r;->c:Lj$/time/chrono/r;

    .line 38
    .line 39
    :cond_1
    if-eqz v4, :cond_2

    .line 40
    .line 41
    sget-object v5, Lj$/time/chrono/r;->c:Lj$/time/chrono/r;

    .line 42
    .line 43
    if-eq v4, v5, :cond_2

    .line 44
    .line 45
    iget-object v3, v3, Lj$/time/format/DateTimeFormatter;->b:Ljava/util/Locale;

    .line 46
    .line 47
    invoke-virtual {v0, v4, v1, v2, v3}, Lj$/time/format/z;->d(Lj$/time/chrono/a;Lj$/time/temporal/m;Lj$/time/format/TextStyle;Ljava/util/Locale;)Ljava/util/Iterator;

    .line 48
    .line 49
    .line 50
    move-result-object v0

    .line 51
    goto :goto_1

    .line 52
    :cond_2
    iget-object v3, v3, Lj$/time/format/DateTimeFormatter;->b:Ljava/util/Locale;

    .line 53
    .line 54
    invoke-virtual {v0, v1, v2, v3}, Lj$/time/format/z;->e(Lj$/time/temporal/m;Lj$/time/format/TextStyle;Ljava/util/Locale;)Ljava/util/Iterator;

    .line 55
    .line 56
    .line 57
    move-result-object v0

    .line 58
    :goto_1
    if-eqz v0, :cond_7

    .line 59
    .line 60
    :goto_2
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 61
    .line 62
    .line 63
    move-result v2

    .line 64
    if-eqz v2, :cond_4

    .line 65
    .line 66
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 67
    .line 68
    .line 69
    move-result-object v2

    .line 70
    check-cast v2, Ljava/util/Map$Entry;

    .line 71
    .line 72
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    move-object v6, v3

    .line 77
    check-cast v6, Ljava/lang/String;

    .line 78
    .line 79
    const/4 v7, 0x0

    .line 80
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 81
    .line 82
    .line 83
    move-result v10

    .line 84
    move-object v5, p1

    .line 85
    move-object v8, p2

    .line 86
    move v9, p3

    .line 87
    invoke-virtual/range {v5 .. v10}, Lj$/time/format/v;->g(Ljava/lang/CharSequence;ILjava/lang/CharSequence;II)Z

    .line 88
    .line 89
    .line 90
    move-result p1

    .line 91
    if-eqz p1, :cond_3

    .line 92
    .line 93
    move-object v3, v6

    .line 94
    iget-object v6, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 95
    .line 96
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object p0

    .line 100
    check-cast p0, Ljava/lang/Long;

    .line 101
    .line 102
    invoke-virtual {p0}, Ljava/lang/Long;->longValue()J

    .line 103
    .line 104
    .line 105
    move-result-wide v7

    .line 106
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 107
    .line 108
    .line 109
    move-result p0

    .line 110
    add-int v10, p0, v9

    .line 111
    .line 112
    invoke-virtual/range {v5 .. v10}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 113
    .line 114
    .line 115
    move-result p0

    .line 116
    goto :goto_4

    .line 117
    :cond_3
    move-object p1, v5

    .line 118
    move-object p2, v8

    .line 119
    move p3, v9

    .line 120
    goto :goto_2

    .line 121
    :cond_4
    move-object v5, p1

    .line 122
    move-object v8, p2

    .line 123
    move v9, p3

    .line 124
    sget-object p1, Lj$/time/temporal/a;->ERA:Lj$/time/temporal/a;

    .line 125
    .line 126
    if-ne v1, p1, :cond_6

    .line 127
    .line 128
    iget-boolean p1, v5, Lj$/time/format/v;->c:Z

    .line 129
    .line 130
    if-nez p1, :cond_6

    .line 131
    .line 132
    invoke-virtual {v4}, Lj$/time/chrono/a;->D()Ljava/util/List;

    .line 133
    .line 134
    .line 135
    move-result-object p1

    .line 136
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 137
    .line 138
    .line 139
    move-result-object p1

    .line 140
    :goto_3
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 141
    .line 142
    .line 143
    move-result p2

    .line 144
    if-eqz p2, :cond_6

    .line 145
    .line 146
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 147
    .line 148
    .line 149
    move-result-object p2

    .line 150
    check-cast p2, Lj$/time/chrono/l;

    .line 151
    .line 152
    invoke-virtual {p2}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v6

    .line 156
    const/4 v7, 0x0

    .line 157
    invoke-virtual {v6}, Ljava/lang/String;->length()I

    .line 158
    .line 159
    .line 160
    move-result v10

    .line 161
    invoke-virtual/range {v5 .. v10}, Lj$/time/format/v;->g(Ljava/lang/CharSequence;ILjava/lang/CharSequence;II)Z

    .line 162
    .line 163
    .line 164
    move-result p3

    .line 165
    if-eqz p3, :cond_5

    .line 166
    .line 167
    move-object p3, v6

    .line 168
    iget-object v6, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 169
    .line 170
    invoke-interface {p2}, Lj$/time/chrono/l;->getValue()I

    .line 171
    .line 172
    .line 173
    move-result p0

    .line 174
    int-to-long v7, p0

    .line 175
    invoke-virtual {p3}, Ljava/lang/String;->length()I

    .line 176
    .line 177
    .line 178
    move-result p0

    .line 179
    add-int v10, p0, v9

    .line 180
    .line 181
    invoke-virtual/range {v5 .. v10}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 182
    .line 183
    .line 184
    move-result p0

    .line 185
    goto :goto_4

    .line 186
    :cond_5
    goto :goto_3

    .line 187
    :cond_6
    iget-boolean p1, v5, Lj$/time/format/v;->c:Z

    .line 188
    .line 189
    if-eqz p1, :cond_8

    .line 190
    .line 191
    not-int p0, v9

    .line 192
    goto :goto_4

    .line 193
    :cond_7
    move-object v5, p1

    .line 194
    move-object v8, p2

    .line 195
    move v9, p3

    .line 196
    :cond_8
    iget-object p1, p0, Lj$/time/format/q;->d:Lj$/time/format/i;

    .line 197
    .line 198
    if-nez p1, :cond_9

    .line 199
    .line 200
    new-instance p1, Lj$/time/format/i;

    .line 201
    .line 202
    iget-object p2, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 203
    .line 204
    const/16 p3, 0x13

    .line 205
    .line 206
    sget-object v0, Lj$/time/format/d0;->NORMAL:Lj$/time/format/d0;

    .line 207
    .line 208
    const/4 v1, 0x1

    .line 209
    invoke-direct {p1, p2, v1, p3, v0}, Lj$/time/format/i;-><init>(Lj$/time/temporal/m;IILj$/time/format/d0;)V

    .line 210
    .line 211
    .line 212
    iput-object p1, p0, Lj$/time/format/q;->d:Lj$/time/format/i;

    .line 213
    .line 214
    :cond_9
    iget-object p0, p0, Lj$/time/format/q;->d:Lj$/time/format/i;

    .line 215
    .line 216
    invoke-virtual {p0, v5, v8, v9}, Lj$/time/format/i;->i(Lj$/time/format/v;Ljava/lang/CharSequence;I)I

    .line 217
    .line 218
    .line 219
    move-result p0

    .line 220
    :goto_4
    return p0

    .line 221
    :cond_a
    new-instance p0, Ljava/lang/IndexOutOfBoundsException;

    .line 222
    .line 223
    invoke-direct {p0}, Ljava/lang/IndexOutOfBoundsException;-><init>()V

    .line 224
    .line 225
    .line 226
    throw p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 4

    .line 1
    sget-object v0, Lj$/time/format/TextStyle;->FULL:Lj$/time/format/TextStyle;

    .line 2
    .line 3
    const-string v1, ")"

    .line 4
    .line 5
    const-string v2, "Text("

    .line 6
    .line 7
    iget-object v3, p0, Lj$/time/format/q;->b:Lj$/time/format/TextStyle;

    .line 8
    .line 9
    iget-object p0, p0, Lj$/time/format/q;->a:Lj$/time/temporal/m;

    .line 10
    .line 11
    if-ne v3, v0, :cond_0

    .line 12
    .line 13
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-static {v2, p0, v1}, Lj$/desugar/sun/nio/fs/h;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    goto :goto_0

    .line 22
    :cond_0
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    new-instance v3, Ljava/lang/StringBuilder;

    .line 31
    .line 32
    invoke-direct {v3, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 33
    .line 34
    .line 35
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 36
    .line 37
    .line 38
    const-string p0, ","

    .line 39
    .line 40
    invoke-virtual {v3, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 44
    .line 45
    .line 46
    invoke-virtual {v3, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 47
    .line 48
    .line 49
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    :goto_0
    return-object p0
.end method
