.class public final Lvdt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lvdt;


# instance fields
.field public final b:Lxaq;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lvdt;

    .line 2
    .line 3
    sget-object v1, Lxek;->c:Lxek;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Lvdt;-><init>(Lxaq;)V

    .line 6
    .line 7
    .line 8
    sput-object v0, Lvdt;->a:Lvdt;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Lxaq;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvdt;->b:Lxaq;

    .line 5
    .line 6
    return-void
.end method

.method public static a(Laawj;)Lvdt;
    .locals 19

    .line 1
    invoke-virtual/range {p0 .. p0}, Laawj;->k()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-ltz v0, :cond_b

    .line 6
    .line 7
    new-instance v1, Lxao;

    .line 8
    .line 9
    sget-object v2, Lxdu;->a:Lxdu;

    .line 10
    .line 11
    invoke-direct {v1, v2}, Lxao;-><init>(Ljava/util/Comparator;)V

    .line 12
    .line 13
    .line 14
    const-wide/16 v2, 0x0

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    move-wide v5, v2

    .line 18
    :goto_0
    if-ge v4, v0, :cond_a

    .line 19
    .line 20
    invoke-virtual/range {p0 .. p0}, Laawj;->s()J

    .line 21
    .line 22
    .line 23
    move-result-wide v7

    .line 24
    long-to-int v9, v7

    .line 25
    const/4 v10, 0x3

    .line 26
    ushr-long/2addr v7, v10

    .line 27
    cmp-long v11, v7, v2

    .line 28
    .line 29
    if-nez v11, :cond_0

    .line 30
    .line 31
    invoke-virtual/range {p0 .. p0}, Laawj;->x()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    move-wide v12, v2

    .line 36
    move-object v14, v7

    .line 37
    goto :goto_1

    .line 38
    :cond_0
    add-long/2addr v7, v5

    .line 39
    const-wide v11, 0x1fffffffffffffffL

    .line 40
    .line 41
    .line 42
    .line 43
    .line 44
    cmp-long v11, v7, v11

    .line 45
    .line 46
    if-gtz v11, :cond_9

    .line 47
    .line 48
    const/4 v11, 0x0

    .line 49
    move-wide v12, v7

    .line 50
    move-object v14, v11

    .line 51
    :goto_1
    and-int/lit8 v15, v9, 0x7

    .line 52
    .line 53
    if-eqz v15, :cond_7

    .line 54
    .line 55
    const/4 v7, 0x1

    .line 56
    if-eq v15, v7, :cond_7

    .line 57
    .line 58
    const/4 v7, 0x2

    .line 59
    if-eq v15, v7, :cond_6

    .line 60
    .line 61
    if-eq v15, v10, :cond_5

    .line 62
    .line 63
    const/4 v7, 0x4

    .line 64
    if-eq v15, v7, :cond_4

    .line 65
    .line 66
    const/4 v7, 0x5

    .line 67
    if-ne v15, v7, :cond_3

    .line 68
    .line 69
    move-object/from16 v7, p0

    .line 70
    .line 71
    check-cast v7, Laawi;

    .line 72
    .line 73
    invoke-virtual {v7}, Laawi;->k()I

    .line 74
    .line 75
    .line 76
    move-result v8

    .line 77
    iget v9, v7, Laawi;->c:I

    .line 78
    .line 79
    iget v10, v7, Laawi;->d:I

    .line 80
    .line 81
    sub-int/2addr v9, v10

    .line 82
    if-gt v8, v9, :cond_1

    .line 83
    .line 84
    if-lez v8, :cond_1

    .line 85
    .line 86
    iget-object v9, v7, Laawi;->b:[B

    .line 87
    .line 88
    add-int v11, v10, v8

    .line 89
    .line 90
    invoke-static {v9, v10, v11}, Ljava/util/Arrays;->copyOfRange([BII)[B

    .line 91
    .line 92
    .line 93
    move-result-object v9

    .line 94
    iget v10, v7, Laawi;->d:I

    .line 95
    .line 96
    add-int/2addr v10, v8

    .line 97
    iput v10, v7, Laawi;->d:I

    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_1
    if-ltz v8, :cond_2

    .line 101
    .line 102
    invoke-virtual {v7, v8}, Laawi;->I(I)[B

    .line 103
    .line 104
    .line 105
    move-result-object v9

    .line 106
    :goto_2
    move-object/from16 v18, v9

    .line 107
    .line 108
    new-instance v11, Lvds;

    .line 109
    .line 110
    const-wide/16 v16, 0x0

    .line 111
    .line 112
    invoke-direct/range {v11 .. v18}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 113
    .line 114
    .line 115
    goto :goto_3

    .line 116
    :cond_2
    new-instance v0, Laaya;

    .line 117
    .line 118
    const-string v1, "CodedInputStream encountered an embedded string or message which claimed to have negative size."

    .line 119
    .line 120
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw v0

    .line 124
    :cond_3
    new-instance v0, Laaya;

    .line 125
    .line 126
    const-string v1, "Unrecognized flag type "

    .line 127
    .line 128
    invoke-static {v15, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object v1

    .line 132
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 133
    .line 134
    .line 135
    throw v0

    .line 136
    :cond_4
    invoke-virtual/range {p0 .. p0}, Laawj;->x()Ljava/lang/String;

    .line 137
    .line 138
    .line 139
    move-result-object v18

    .line 140
    new-instance v11, Lvds;

    .line 141
    .line 142
    const-wide/16 v16, 0x0

    .line 143
    .line 144
    invoke-direct/range {v11 .. v18}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 145
    .line 146
    .line 147
    goto :goto_3

    .line 148
    :cond_5
    new-instance v11, Lvds;

    .line 149
    .line 150
    invoke-virtual/range {p0 .. p0}, Laawj;->b()D

    .line 151
    .line 152
    .line 153
    move-result-wide v7

    .line 154
    invoke-static {v7, v8}, Ljava/lang/Double;->doubleToRawLongBits(D)J

    .line 155
    .line 156
    .line 157
    move-result-wide v16

    .line 158
    const/16 v18, 0x0

    .line 159
    .line 160
    invoke-direct/range {v11 .. v18}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    goto :goto_3

    .line 164
    :cond_6
    new-instance v11, Lvds;

    .line 165
    .line 166
    invoke-virtual/range {p0 .. p0}, Laawj;->s()J

    .line 167
    .line 168
    .line 169
    move-result-wide v16

    .line 170
    const/16 v18, 0x0

    .line 171
    .line 172
    invoke-direct/range {v11 .. v18}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 173
    .line 174
    .line 175
    goto :goto_3

    .line 176
    :cond_7
    new-instance v11, Lvds;

    .line 177
    .line 178
    const-wide/16 v16, 0x0

    .line 179
    .line 180
    const/16 v18, 0x0

    .line 181
    .line 182
    invoke-direct/range {v11 .. v18}, Lvds;-><init>(JLjava/lang/String;IJLjava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    :goto_3
    iget-wide v7, v11, Lvds;->a:J

    .line 186
    .line 187
    cmp-long v9, v7, v2

    .line 188
    .line 189
    if-eqz v9, :cond_8

    .line 190
    .line 191
    move-wide v5, v7

    .line 192
    :cond_8
    invoke-virtual {v1, v11}, Lxao;->m(Ljava/lang/Object;)V

    .line 193
    .line 194
    .line 195
    add-int/lit8 v4, v4, 0x1

    .line 196
    .line 197
    goto/16 :goto_0

    .line 198
    .line 199
    :cond_9
    new-instance v0, Laaya;

    .line 200
    .line 201
    const-string v1, "Flag name larger than max size"

    .line 202
    .line 203
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 204
    .line 205
    .line 206
    throw v0

    .line 207
    :cond_a
    new-instance v0, Lvdt;

    .line 208
    .line 209
    invoke-virtual {v1}, Lxao;->l()Lxaq;

    .line 210
    .line 211
    .line 212
    move-result-object v1

    .line 213
    invoke-direct {v0, v1}, Lvdt;-><init>(Lxaq;)V

    .line 214
    .line 215
    .line 216
    return-object v0

    .line 217
    :cond_b
    new-instance v0, Laaya;

    .line 218
    .line 219
    const-string v1, "Negative number of flags"

    .line 220
    .line 221
    invoke-direct {v0, v1}, Laaya;-><init>(Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    throw v0
.end method


# virtual methods
.method public final equals(Ljava/lang/Object;)Z
    .locals 1

    .line 1
    instance-of v0, p1, Lvdt;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lvdt;->b:Lxaq;

    .line 6
    .line 7
    check-cast p1, Lvdt;

    .line 8
    .line 9
    iget-object p1, p1, Lvdt;->b:Lxaq;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lxaf;->equals(Ljava/lang/Object;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    goto :goto_0

    .line 16
    :cond_0
    const/4 p0, 0x0

    .line 17
    :goto_0
    return p0
.end method

.method public final hashCode()I
    .locals 0

    .line 1
    iget-object p0, p0, Lvdt;->b:Lxaq;

    .line 2
    .line 3
    invoke-static {p0}, Lxku;->k(Ljava/util/Set;)I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method
