.class public Lj$/time/format/i;
.super Ljava/lang/Object;
.source "r8-map-id-e330091b53118fb9da5e1fbaad7d132a147a25dc83061139301129787340e069"

# interfaces
.implements Lj$/time/format/e;


# static fields
.field public static final f:[J


# instance fields
.field public final a:Lj$/time/temporal/m;

.field public final b:I

.field public final c:I

.field public final d:Lj$/time/format/d0;

.field public final e:I


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const/16 v0, 0xb

    .line 2
    .line 3
    new-array v0, v0, [J

    .line 4
    .line 5
    fill-array-data v0, :array_0

    .line 6
    .line 7
    .line 8
    sput-object v0, Lj$/time/format/i;->f:[J

    .line 9
    .line 10
    return-void

    .line 11
    :array_0
    .array-data 8
        0x0
        0xa
        0x64
        0x3e8
        0x2710
        0x186a0
        0xf4240
        0x989680
        0x5f5e100
        0x3b9aca00
        0x2540be400L
    .end array-data
.end method

.method public constructor <init>(Lj$/time/temporal/m;IILj$/time/format/d0;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lj$/time/format/i;->a:Lj$/time/temporal/m;

    .line 5
    .line 6
    iput p2, p0, Lj$/time/format/i;->b:I

    .line 7
    .line 8
    iput p3, p0, Lj$/time/format/i;->c:I

    .line 9
    .line 10
    iput-object p4, p0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 11
    .line 12
    const/4 p1, 0x0

    .line 13
    iput p1, p0, Lj$/time/format/i;->e:I

    .line 14
    .line 15
    return-void
.end method

.method public constructor <init>(Lj$/time/temporal/m;IILj$/time/format/d0;I)V
    .locals 0

    .line 16
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 17
    iput-object p1, p0, Lj$/time/format/i;->a:Lj$/time/temporal/m;

    .line 18
    iput p2, p0, Lj$/time/format/i;->b:I

    .line 19
    iput p3, p0, Lj$/time/format/i;->c:I

    .line 20
    iput-object p4, p0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 21
    iput p5, p0, Lj$/time/format/i;->e:I

    return-void
.end method


# virtual methods
.method public a(Lj$/time/format/x;J)J
    .locals 0

    .line 1
    return-wide p2
.end method

.method public b(Lj$/time/format/v;)Z
    .locals 1

    .line 1
    const/4 p1, -0x1

    .line 2
    iget v0, p0, Lj$/time/format/i;->e:I

    .line 3
    .line 4
    if-eq v0, p1, :cond_1

    .line 5
    .line 6
    if-lez v0, :cond_0

    .line 7
    .line 8
    iget p1, p0, Lj$/time/format/i;->b:I

    .line 9
    .line 10
    iget v0, p0, Lj$/time/format/i;->c:I

    .line 11
    .line 12
    if-ne p1, v0, :cond_0

    .line 13
    .line 14
    iget-object p0, p0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 15
    .line 16
    sget-object p1, Lj$/time/format/d0;->NOT_NEGATIVE:Lj$/time/format/d0;

    .line 17
    .line 18
    if-eq p0, p1, :cond_1

    .line 19
    .line 20
    :cond_0
    const/4 p0, 0x0

    .line 21
    goto :goto_0

    .line 22
    :cond_1
    const/4 p0, 0x1

    .line 23
    :goto_0
    return p0
.end method

.method public c(Lj$/time/format/v;JII)I
    .locals 1

    .line 1
    iget-object p0, p0, Lj$/time/format/i;->a:Lj$/time/temporal/m;

    .line 2
    .line 3
    move-object v0, p1

    .line 4
    move-object p1, p0

    .line 5
    move-object p0, v0

    .line 6
    invoke-virtual/range {p0 .. p5}, Lj$/time/format/v;->f(Lj$/time/temporal/m;JII)I

    .line 7
    .line 8
    .line 9
    move-result p0

    .line 10
    return p0
.end method

.method public d()Lj$/time/format/i;
    .locals 6

    .line 1
    iget v0, p0, Lj$/time/format/i;->e:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    new-instance v0, Lj$/time/format/i;

    .line 7
    .line 8
    iget-object v4, p0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 9
    .line 10
    const/4 v5, -0x1

    .line 11
    iget-object v1, p0, Lj$/time/format/i;->a:Lj$/time/temporal/m;

    .line 12
    .line 13
    iget v2, p0, Lj$/time/format/i;->b:I

    .line 14
    .line 15
    iget v3, p0, Lj$/time/format/i;->c:I

    .line 16
    .line 17
    invoke-direct/range {v0 .. v5}, Lj$/time/format/i;-><init>(Lj$/time/temporal/m;IILj$/time/format/d0;I)V

    .line 18
    .line 19
    .line 20
    move-object p0, v0

    .line 21
    :cond_0
    return-object p0
.end method

.method public e(I)Lj$/time/format/i;
    .locals 6

    .line 1
    new-instance v0, Lj$/time/format/i;

    .line 2
    .line 3
    iget v1, p0, Lj$/time/format/i;->e:I

    .line 4
    .line 5
    add-int v5, v1, p1

    .line 6
    .line 7
    iget-object v1, p0, Lj$/time/format/i;->a:Lj$/time/temporal/m;

    .line 8
    .line 9
    iget v2, p0, Lj$/time/format/i;->b:I

    .line 10
    .line 11
    iget v3, p0, Lj$/time/format/i;->c:I

    .line 12
    .line 13
    iget-object v4, p0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 14
    .line 15
    invoke-direct/range {v0 .. v5}, Lj$/time/format/i;-><init>(Lj$/time/temporal/m;IILj$/time/format/d0;I)V

    .line 16
    .line 17
    .line 18
    return-object v0
.end method

.method public h(Lj$/time/format/x;Ljava/lang/StringBuilder;)Z
    .locals 10

    .line 1
    iget-object v0, p0, Lj$/time/format/i;->a:Lj$/time/temporal/m;

    .line 2
    .line 3
    invoke-virtual {p1, v0}, Lj$/time/format/x;->a(Lj$/time/temporal/m;)Ljava/lang/Long;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-eqz v1, :cond_6

    .line 9
    .line 10
    invoke-virtual {v1}, Ljava/lang/Long;->longValue()J

    .line 11
    .line 12
    .line 13
    move-result-wide v3

    .line 14
    invoke-virtual {p0, p1, v3, v4}, Lj$/time/format/i;->a(Lj$/time/format/x;J)J

    .line 15
    .line 16
    .line 17
    move-result-wide v3

    .line 18
    iget-object p1, p1, Lj$/time/format/x;->b:Lj$/time/format/DateTimeFormatter;

    .line 19
    .line 20
    iget-object p1, p1, Lj$/time/format/DateTimeFormatter;->c:Lj$/time/format/a0;

    .line 21
    .line 22
    const-wide/high16 v5, -0x8000000000000000L

    .line 23
    .line 24
    cmp-long v1, v3, v5

    .line 25
    .line 26
    if-nez v1, :cond_0

    .line 27
    .line 28
    const-string v1, "9223372036854775808"

    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-static {v3, v4}, Ljava/lang/Math;->abs(J)J

    .line 32
    .line 33
    .line 34
    move-result-wide v5

    .line 35
    invoke-static {v5, v6}, Ljava/lang/Long;->toString(J)Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object v1

    .line 39
    :goto_0
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 40
    .line 41
    .line 42
    move-result v5

    .line 43
    const-string v6, " cannot be printed as the value "

    .line 44
    .line 45
    const-string v7, "Field "

    .line 46
    .line 47
    iget v8, p0, Lj$/time/format/i;->c:I

    .line 48
    .line 49
    if-gt v5, v8, :cond_7

    .line 50
    .line 51
    invoke-virtual {p1}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 52
    .line 53
    .line 54
    const-wide/16 v8, 0x0

    .line 55
    .line 56
    cmp-long p1, v3, v8

    .line 57
    .line 58
    iget v5, p0, Lj$/time/format/i;->b:I

    .line 59
    .line 60
    const/4 v8, 0x2

    .line 61
    iget-object p0, p0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 62
    .line 63
    const/4 v9, 0x1

    .line 64
    if-ltz p1, :cond_2

    .line 65
    .line 66
    sget-object p1, Lj$/time/format/b;->a:[I

    .line 67
    .line 68
    invoke-virtual {p0}, Ljava/lang/Enum;->ordinal()I

    .line 69
    .line 70
    .line 71
    move-result p0

    .line 72
    aget p0, p1, p0

    .line 73
    .line 74
    const/16 p1, 0x2b

    .line 75
    .line 76
    if-eq p0, v9, :cond_1

    .line 77
    .line 78
    if-ne p0, v8, :cond_4

    .line 79
    .line 80
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    goto :goto_1

    .line 84
    :cond_1
    const/16 p0, 0x13

    .line 85
    .line 86
    if-ge v5, p0, :cond_4

    .line 87
    .line 88
    sget-object p0, Lj$/time/format/i;->f:[J

    .line 89
    .line 90
    aget-wide v6, p0, v5

    .line 91
    .line 92
    cmp-long p0, v3, v6

    .line 93
    .line 94
    if-ltz p0, :cond_4

    .line 95
    .line 96
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 97
    .line 98
    .line 99
    goto :goto_1

    .line 100
    :cond_2
    sget-object p1, Lj$/time/format/b;->a:[I

    .line 101
    .line 102
    invoke-virtual {p0}, Ljava/lang/Enum;->ordinal()I

    .line 103
    .line 104
    .line 105
    move-result p0

    .line 106
    aget p0, p1, p0

    .line 107
    .line 108
    if-eq p0, v9, :cond_3

    .line 109
    .line 110
    if-eq p0, v8, :cond_3

    .line 111
    .line 112
    const/4 p1, 0x3

    .line 113
    if-eq p0, p1, :cond_3

    .line 114
    .line 115
    const/4 p1, 0x4

    .line 116
    if-ne p0, p1, :cond_4

    .line 117
    .line 118
    new-instance p0, Lj$/time/DateTimeException;

    .line 119
    .line 120
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 121
    .line 122
    .line 123
    move-result-object p1

    .line 124
    new-instance p2, Ljava/lang/StringBuilder;

    .line 125
    .line 126
    invoke-direct {p2, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 130
    .line 131
    .line 132
    invoke-virtual {p2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 133
    .line 134
    .line 135
    invoke-virtual {p2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 136
    .line 137
    .line 138
    const-string p1, " cannot be negative according to the SignStyle"

    .line 139
    .line 140
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 141
    .line 142
    .line 143
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 144
    .line 145
    .line 146
    move-result-object p1

    .line 147
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 148
    .line 149
    .line 150
    throw p0

    .line 151
    :cond_3
    const/16 p0, 0x2d

    .line 152
    .line 153
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    :cond_4
    :goto_1
    invoke-virtual {v1}, Ljava/lang/String;->length()I

    .line 157
    .line 158
    .line 159
    move-result p0

    .line 160
    sub-int p0, v5, p0

    .line 161
    .line 162
    if-ge v2, p0, :cond_5

    .line 163
    .line 164
    const/16 p0, 0x30

    .line 165
    .line 166
    invoke-virtual {p2, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 167
    .line 168
    .line 169
    add-int/lit8 v2, v2, 0x1

    .line 170
    .line 171
    goto :goto_1

    .line 172
    :cond_5
    invoke-virtual {p2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 173
    .line 174
    .line 175
    move v2, v9

    .line 176
    :cond_6
    return v2

    .line 177
    :cond_7
    new-instance p0, Lj$/time/DateTimeException;

    .line 178
    .line 179
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object p1

    .line 183
    new-instance p2, Ljava/lang/StringBuilder;

    .line 184
    .line 185
    invoke-direct {p2, v7}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 186
    .line 187
    .line 188
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 189
    .line 190
    .line 191
    invoke-virtual {p2, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 192
    .line 193
    .line 194
    invoke-virtual {p2, v3, v4}, Ljava/lang/StringBuilder;->append(J)Ljava/lang/StringBuilder;

    .line 195
    .line 196
    .line 197
    const-string p1, " exceeds the maximum print width of "

    .line 198
    .line 199
    invoke-virtual {p2, p1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 200
    .line 201
    .line 202
    invoke-virtual {p2, v8}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 203
    .line 204
    .line 205
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object p1

    .line 209
    invoke-direct {p0, p1}, Ljava/lang/RuntimeException;-><init>(Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    throw p0
.end method

.method public i(Lj$/time/format/v;Ljava/lang/CharSequence;I)I
    .locals 26

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    move/from16 v2, p3

    .line 6
    .line 7
    invoke-interface/range {p2 .. p2}, Ljava/lang/CharSequence;->length()I

    .line 8
    .line 9
    .line 10
    move-result v3

    .line 11
    if-eq v2, v3, :cond_7

    .line 12
    .line 13
    invoke-interface/range {p2 .. p3}, Ljava/lang/CharSequence;->charAt(I)C

    .line 14
    .line 15
    .line 16
    move-result v4

    .line 17
    iget-object v5, v1, Lj$/time/format/v;->a:Lj$/time/format/DateTimeFormatter;

    .line 18
    .line 19
    iget-object v6, v5, Lj$/time/format/DateTimeFormatter;->c:Lj$/time/format/a0;

    .line 20
    .line 21
    iget-object v5, v5, Lj$/time/format/DateTimeFormatter;->c:Lj$/time/format/a0;

    .line 22
    .line 23
    invoke-virtual {v5}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 24
    .line 25
    .line 26
    const/16 v5, 0x2b

    .line 27
    .line 28
    const/4 v7, 0x4

    .line 29
    iget v8, v0, Lj$/time/format/i;->c:I

    .line 30
    .line 31
    iget-object v9, v0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 32
    .line 33
    iget v10, v0, Lj$/time/format/i;->b:I

    .line 34
    .line 35
    const/4 v11, 0x0

    .line 36
    const/4 v12, 0x1

    .line 37
    if-ne v4, v5, :cond_3

    .line 38
    .line 39
    iget-boolean v4, v1, Lj$/time/format/v;->c:Z

    .line 40
    .line 41
    if-ne v10, v8, :cond_0

    .line 42
    .line 43
    move v5, v12

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    move v5, v11

    .line 46
    :goto_0
    invoke-virtual {v9}, Ljava/lang/Enum;->ordinal()I

    .line 47
    .line 48
    .line 49
    move-result v13

    .line 50
    if-eqz v13, :cond_1

    .line 51
    .line 52
    if-eq v13, v12, :cond_2

    .line 53
    .line 54
    if-eq v13, v7, :cond_2

    .line 55
    .line 56
    if-nez v4, :cond_7

    .line 57
    .line 58
    if-nez v5, :cond_7

    .line 59
    .line 60
    goto :goto_1

    .line 61
    :cond_1
    if-nez v4, :cond_7

    .line 62
    .line 63
    :cond_2
    :goto_1
    add-int/lit8 v2, v2, 0x1

    .line 64
    .line 65
    move v4, v2

    .line 66
    move v2, v11

    .line 67
    move v5, v12

    .line 68
    goto :goto_3

    .line 69
    :cond_3
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 70
    .line 71
    .line 72
    const/16 v5, 0x2d

    .line 73
    .line 74
    if-ne v4, v5, :cond_6

    .line 75
    .line 76
    iget-boolean v4, v1, Lj$/time/format/v;->c:Z

    .line 77
    .line 78
    if-ne v10, v8, :cond_4

    .line 79
    .line 80
    move v5, v12

    .line 81
    goto :goto_2

    .line 82
    :cond_4
    move v5, v11

    .line 83
    :goto_2
    invoke-virtual {v9}, Ljava/lang/Enum;->ordinal()I

    .line 84
    .line 85
    .line 86
    move-result v13

    .line 87
    if-eqz v13, :cond_5

    .line 88
    .line 89
    if-eq v13, v12, :cond_5

    .line 90
    .line 91
    if-eq v13, v7, :cond_5

    .line 92
    .line 93
    if-nez v4, :cond_7

    .line 94
    .line 95
    if-nez v5, :cond_7

    .line 96
    .line 97
    :cond_5
    add-int/lit8 v2, v2, 0x1

    .line 98
    .line 99
    move v4, v2

    .line 100
    move v5, v11

    .line 101
    move v2, v12

    .line 102
    goto :goto_3

    .line 103
    :cond_6
    sget-object v4, Lj$/time/format/d0;->ALWAYS:Lj$/time/format/d0;

    .line 104
    .line 105
    if-ne v9, v4, :cond_8

    .line 106
    .line 107
    iget-boolean v4, v1, Lj$/time/format/v;->c:Z

    .line 108
    .line 109
    if-eqz v4, :cond_8

    .line 110
    .line 111
    :cond_7
    not-int v0, v2

    .line 112
    return v0

    .line 113
    :cond_8
    move v4, v2

    .line 114
    move v2, v11

    .line 115
    move v5, v2

    .line 116
    :goto_3
    iget-boolean v7, v1, Lj$/time/format/v;->c:Z

    .line 117
    .line 118
    if-nez v7, :cond_9

    .line 119
    .line 120
    invoke-virtual/range {p0 .. p1}, Lj$/time/format/i;->b(Lj$/time/format/v;)Z

    .line 121
    .line 122
    .line 123
    move-result v7

    .line 124
    if-nez v7, :cond_9

    .line 125
    .line 126
    move v7, v12

    .line 127
    goto :goto_4

    .line 128
    :cond_9
    move v7, v10

    .line 129
    :goto_4
    add-int v13, v4, v7

    .line 130
    .line 131
    if-gt v13, v3, :cond_1a

    .line 132
    .line 133
    iget-boolean v14, v1, Lj$/time/format/v;->c:Z

    .line 134
    .line 135
    if-nez v14, :cond_a

    .line 136
    .line 137
    invoke-virtual/range {p0 .. p1}, Lj$/time/format/i;->b(Lj$/time/format/v;)Z

    .line 138
    .line 139
    .line 140
    move-result v14

    .line 141
    if-nez v14, :cond_a

    .line 142
    .line 143
    const/16 v8, 0x9

    .line 144
    .line 145
    :cond_a
    iget v14, v0, Lj$/time/format/i;->e:I

    .line 146
    .line 147
    invoke-static {v14, v11}, Ljava/lang/Math;->max(II)I

    .line 148
    .line 149
    .line 150
    move-result v16

    .line 151
    add-int v16, v16, v8

    .line 152
    .line 153
    :goto_5
    const/4 v8, 0x2

    .line 154
    const-wide/16 v17, 0x0

    .line 155
    .line 156
    const/16 v19, 0x0

    .line 157
    .line 158
    if-ge v11, v8, :cond_13

    .line 159
    .line 160
    add-int v8, v4, v16

    .line 161
    .line 162
    invoke-static {v8, v3}, Ljava/lang/Math;->min(II)I

    .line 163
    .line 164
    .line 165
    move-result v8

    .line 166
    move/from16 v16, v12

    .line 167
    .line 168
    move-wide/from16 v20, v17

    .line 169
    .line 170
    move v12, v4

    .line 171
    :goto_6
    if-ge v12, v8, :cond_10

    .line 172
    .line 173
    add-int/lit8 v22, v12, 0x1

    .line 174
    .line 175
    move-object/from16 v15, p2

    .line 176
    .line 177
    invoke-interface {v15, v12}, Ljava/lang/CharSequence;->charAt(I)C

    .line 178
    .line 179
    .line 180
    move-result v23

    .line 181
    invoke-virtual {v6}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 182
    .line 183
    .line 184
    add-int/lit8 v0, v23, -0x30

    .line 185
    .line 186
    move/from16 v23, v2

    .line 187
    .line 188
    if-ltz v0, :cond_b

    .line 189
    .line 190
    const/16 v2, 0x9

    .line 191
    .line 192
    if-le v0, v2, :cond_c

    .line 193
    .line 194
    :cond_b
    const/4 v0, -0x1

    .line 195
    :cond_c
    if-gez v0, :cond_d

    .line 196
    .line 197
    if-ge v12, v13, :cond_11

    .line 198
    .line 199
    goto/16 :goto_9

    .line 200
    .line 201
    :cond_d
    sub-int v12, v22, v4

    .line 202
    .line 203
    const/16 v2, 0x12

    .line 204
    .line 205
    if-le v12, v2, :cond_f

    .line 206
    .line 207
    if-nez v19, :cond_e

    .line 208
    .line 209
    invoke-static/range {v20 .. v21}, Ljava/math/BigInteger;->valueOf(J)Ljava/math/BigInteger;

    .line 210
    .line 211
    .line 212
    move-result-object v19

    .line 213
    :cond_e
    move-object/from16 v2, v19

    .line 214
    .line 215
    sget-object v12, Ljava/math/BigInteger;->TEN:Ljava/math/BigInteger;

    .line 216
    .line 217
    invoke-virtual {v2, v12}, Ljava/math/BigInteger;->multiply(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 218
    .line 219
    .line 220
    move-result-object v2

    .line 221
    move/from16 v25, v5

    .line 222
    .line 223
    move-object/from16 v24, v6

    .line 224
    .line 225
    int-to-long v5, v0

    .line 226
    invoke-static {v5, v6}, Ljava/math/BigInteger;->valueOf(J)Ljava/math/BigInteger;

    .line 227
    .line 228
    .line 229
    move-result-object v0

    .line 230
    invoke-virtual {v2, v0}, Ljava/math/BigInteger;->add(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 231
    .line 232
    .line 233
    move-result-object v0

    .line 234
    move-object/from16 v19, v0

    .line 235
    .line 236
    goto :goto_7

    .line 237
    :cond_f
    move/from16 v25, v5

    .line 238
    .line 239
    move-object/from16 v24, v6

    .line 240
    .line 241
    const-wide/16 v5, 0xa

    .line 242
    .line 243
    mul-long v20, v20, v5

    .line 244
    .line 245
    int-to-long v5, v0

    .line 246
    add-long v20, v20, v5

    .line 247
    .line 248
    :goto_7
    move/from16 v12, v22

    .line 249
    .line 250
    move/from16 v2, v23

    .line 251
    .line 252
    move-object/from16 v6, v24

    .line 253
    .line 254
    move/from16 v5, v25

    .line 255
    .line 256
    goto :goto_6

    .line 257
    :cond_10
    move/from16 v23, v2

    .line 258
    .line 259
    :cond_11
    move/from16 v25, v5

    .line 260
    .line 261
    move-object/from16 v24, v6

    .line 262
    .line 263
    if-lez v14, :cond_12

    .line 264
    .line 265
    if-nez v11, :cond_12

    .line 266
    .line 267
    sub-int/2addr v12, v4

    .line 268
    sub-int/2addr v12, v14

    .line 269
    invoke-static {v7, v12}, Ljava/lang/Math;->max(II)I

    .line 270
    .line 271
    .line 272
    move-result v0

    .line 273
    add-int/lit8 v11, v11, 0x1

    .line 274
    .line 275
    move/from16 v12, v16

    .line 276
    .line 277
    move/from16 v2, v23

    .line 278
    .line 279
    move-object/from16 v6, v24

    .line 280
    .line 281
    move/from16 v5, v25

    .line 282
    .line 283
    move/from16 v16, v0

    .line 284
    .line 285
    goto/16 :goto_5

    .line 286
    .line 287
    :cond_12
    move v5, v12

    .line 288
    move-wide/from16 v2, v20

    .line 289
    .line 290
    goto :goto_8

    .line 291
    :cond_13
    move/from16 v23, v2

    .line 292
    .line 293
    move/from16 v25, v5

    .line 294
    .line 295
    move/from16 v16, v12

    .line 296
    .line 297
    move v5, v4

    .line 298
    move-wide/from16 v2, v17

    .line 299
    .line 300
    :goto_8
    move-object/from16 v0, v19

    .line 301
    .line 302
    if-eqz v23, :cond_17

    .line 303
    .line 304
    if-eqz v0, :cond_15

    .line 305
    .line 306
    sget-object v6, Ljava/math/BigInteger;->ZERO:Ljava/math/BigInteger;

    .line 307
    .line 308
    invoke-virtual {v0, v6}, Ljava/math/BigInteger;->equals(Ljava/lang/Object;)Z

    .line 309
    .line 310
    .line 311
    move-result v6

    .line 312
    if-eqz v6, :cond_14

    .line 313
    .line 314
    iget-boolean v6, v1, Lj$/time/format/v;->c:Z

    .line 315
    .line 316
    if-nez v6, :cond_18

    .line 317
    .line 318
    :cond_14
    invoke-virtual {v0}, Ljava/math/BigInteger;->negate()Ljava/math/BigInteger;

    .line 319
    .line 320
    .line 321
    move-result-object v0

    .line 322
    goto :goto_a

    .line 323
    :cond_15
    cmp-long v6, v2, v17

    .line 324
    .line 325
    if-nez v6, :cond_16

    .line 326
    .line 327
    iget-boolean v6, v1, Lj$/time/format/v;->c:Z

    .line 328
    .line 329
    if-nez v6, :cond_18

    .line 330
    .line 331
    :cond_16
    neg-long v2, v2

    .line 332
    goto :goto_a

    .line 333
    :cond_17
    sget-object v6, Lj$/time/format/d0;->EXCEEDS_PAD:Lj$/time/format/d0;

    .line 334
    .line 335
    if-ne v9, v6, :cond_1b

    .line 336
    .line 337
    iget-boolean v6, v1, Lj$/time/format/v;->c:Z

    .line 338
    .line 339
    if-eqz v6, :cond_1b

    .line 340
    .line 341
    sub-int v6, v5, v4

    .line 342
    .line 343
    if-eqz v25, :cond_19

    .line 344
    .line 345
    if-gt v6, v10, :cond_1b

    .line 346
    .line 347
    :cond_18
    add-int/lit8 v4, v4, -0x1

    .line 348
    .line 349
    goto :goto_9

    .line 350
    :cond_19
    if-le v6, v10, :cond_1b

    .line 351
    .line 352
    :cond_1a
    :goto_9
    not-int v0, v4

    .line 353
    goto :goto_b

    .line 354
    :cond_1b
    :goto_a
    if-eqz v0, :cond_1d

    .line 355
    .line 356
    invoke-virtual {v0}, Ljava/math/BigInteger;->bitLength()I

    .line 357
    .line 358
    .line 359
    move-result v2

    .line 360
    const/16 v3, 0x3f

    .line 361
    .line 362
    if-le v2, v3, :cond_1c

    .line 363
    .line 364
    sget-object v2, Ljava/math/BigInteger;->TEN:Ljava/math/BigInteger;

    .line 365
    .line 366
    invoke-virtual {v0, v2}, Ljava/math/BigInteger;->divide(Ljava/math/BigInteger;)Ljava/math/BigInteger;

    .line 367
    .line 368
    .line 369
    move-result-object v0

    .line 370
    add-int/lit8 v5, v5, -0x1

    .line 371
    .line 372
    :cond_1c
    invoke-virtual {v0}, Ljava/math/BigInteger;->longValue()J

    .line 373
    .line 374
    .line 375
    move-result-wide v2

    .line 376
    move-object/from16 v0, p0

    .line 377
    .line 378
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/i;->c(Lj$/time/format/v;JII)I

    .line 379
    .line 380
    .line 381
    move-result v0

    .line 382
    goto :goto_b

    .line 383
    :cond_1d
    move-object/from16 v0, p0

    .line 384
    .line 385
    invoke-virtual/range {v0 .. v5}, Lj$/time/format/i;->c(Lj$/time/format/v;JII)I

    .line 386
    .line 387
    .line 388
    move-result v0

    .line 389
    :goto_b
    return v0
.end method

.method public toString()Ljava/lang/String;
    .locals 7

    .line 1
    const/4 v0, 0x1

    .line 2
    const-string v1, ")"

    .line 3
    .line 4
    const-string v2, "Value("

    .line 5
    .line 6
    iget-object v3, p0, Lj$/time/format/i;->a:Lj$/time/temporal/m;

    .line 7
    .line 8
    iget-object v4, p0, Lj$/time/format/i;->d:Lj$/time/format/d0;

    .line 9
    .line 10
    iget v5, p0, Lj$/time/format/i;->c:I

    .line 11
    .line 12
    iget p0, p0, Lj$/time/format/i;->b:I

    .line 13
    .line 14
    if-ne p0, v0, :cond_0

    .line 15
    .line 16
    const/16 v0, 0x13

    .line 17
    .line 18
    if-ne v5, v0, :cond_0

    .line 19
    .line 20
    sget-object v0, Lj$/time/format/d0;->NORMAL:Lj$/time/format/d0;

    .line 21
    .line 22
    if-ne v4, v0, :cond_0

    .line 23
    .line 24
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    invoke-static {v2, p0, v1}, Lj$/desugar/sun/nio/fs/h;->a(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    goto :goto_0

    .line 33
    :cond_0
    const-string v0, ","

    .line 34
    .line 35
    if-ne p0, v5, :cond_1

    .line 36
    .line 37
    sget-object v6, Lj$/time/format/d0;->NOT_NEGATIVE:Lj$/time/format/d0;

    .line 38
    .line 39
    if-ne v4, v6, :cond_1

    .line 40
    .line 41
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 42
    .line 43
    .line 44
    move-result-object v3

    .line 45
    new-instance v4, Ljava/lang/StringBuilder;

    .line 46
    .line 47
    invoke-direct {v4, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    invoke-virtual {v4, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 54
    .line 55
    .line 56
    invoke-virtual {v4, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-virtual {v4, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 60
    .line 61
    .line 62
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    goto :goto_0

    .line 67
    :cond_1
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 72
    .line 73
    .line 74
    move-result-object v4

    .line 75
    new-instance v6, Ljava/lang/StringBuilder;

    .line 76
    .line 77
    invoke-direct {v6, v2}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v6, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 84
    .line 85
    .line 86
    invoke-virtual {v6, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 87
    .line 88
    .line 89
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 90
    .line 91
    .line 92
    invoke-virtual {v6, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 93
    .line 94
    .line 95
    invoke-virtual {v6, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 96
    .line 97
    .line 98
    invoke-virtual {v6, v4}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 99
    .line 100
    .line 101
    invoke-virtual {v6, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 102
    .line 103
    .line 104
    invoke-virtual {v6}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object p0

    .line 108
    :goto_0
    return-object p0
.end method
