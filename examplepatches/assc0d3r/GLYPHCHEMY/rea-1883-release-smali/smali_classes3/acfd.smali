.class final Lacfd;
.super Lacfe;
.source "PG"


# instance fields
.field private final b:Lacce;

.field private final c:Lacca;

.field private final d:Lacoc;


# direct methods
.method public constructor <init>(Lacej;ILacce;Lacca;Lacoc;)V
    .locals 0

    .line 1
    invoke-direct {p0, p1, p2, p5}, Lacfe;-><init>(Lacej;ILacoc;)V

    .line 2
    .line 3
    .line 4
    iput-object p3, p0, Lacfd;->b:Lacce;

    .line 5
    .line 6
    iput-object p4, p0, Lacfd;->c:Lacca;

    .line 7
    .line 8
    iput-object p5, p0, Lacfd;->d:Lacoc;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method protected final a(Landroid/os/Parcel;)I
    .locals 11

    .line 1
    iget-object v0, p0, Lacfd;->b:Lacce;

    .line 2
    .line 3
    iget-object v1, v0, Lacce;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-virtual {p1, v1}, Landroid/os/Parcel;->writeString(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v1, p0, Lacfd;->c:Lacca;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    if-eqz v1, :cond_0

    .line 12
    .line 13
    sget-object v3, Lacam;->a:Ljava/nio/charset/Charset;

    .line 14
    .line 15
    iget v3, v1, Lacca;->f:I

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    move v3, v2

    .line 19
    :goto_0
    if-nez v3, :cond_1

    .line 20
    .line 21
    invoke-virtual {p1, v2}, Landroid/os/Parcel;->writeInt(I)V

    .line 22
    .line 23
    .line 24
    goto/16 :goto_5

    .line 25
    .line 26
    :cond_1
    sget-object v4, Lacam;->a:Ljava/nio/charset/Charset;

    .line 27
    .line 28
    invoke-virtual {v1}, Lacca;->a()I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    new-array v4, v4, [Ljava/lang/Object;

    .line 33
    .line 34
    move v5, v2

    .line 35
    :goto_1
    iget v6, v1, Lacca;->f:I

    .line 36
    .line 37
    if-ge v5, v6, :cond_3

    .line 38
    .line 39
    invoke-virtual {v1, v5}, Lacca;->g(I)[B

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    shl-int/lit8 v7, v5, 0x1

    .line 44
    .line 45
    aput-object v6, v4, v7

    .line 46
    .line 47
    add-int/lit8 v7, v7, 0x1

    .line 48
    .line 49
    invoke-virtual {v1, v5}, Lacca;->c(I)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v6

    .line 53
    instance-of v8, v6, [B

    .line 54
    .line 55
    if-nez v8, :cond_2

    .line 56
    .line 57
    check-cast v6, Lacbx;

    .line 58
    .line 59
    invoke-virtual {v6}, Lacbx;->b()Ljava/io/InputStream;

    .line 60
    .line 61
    .line 62
    move-result-object v6

    .line 63
    :cond_2
    aput-object v6, v4, v7

    .line 64
    .line 65
    add-int/lit8 v5, v5, 0x1

    .line 66
    .line 67
    goto :goto_1

    .line 68
    :cond_3
    invoke-virtual {p1, v3}, Landroid/os/Parcel;->writeInt(I)V

    .line 69
    .line 70
    .line 71
    move v1, v2

    .line 72
    :goto_2
    if-ge v1, v3, :cond_9

    .line 73
    .line 74
    shl-int/lit8 v5, v1, 0x1

    .line 75
    .line 76
    aget-object v6, v4, v5

    .line 77
    .line 78
    check-cast v6, [B

    .line 79
    .line 80
    array-length v7, v6

    .line 81
    invoke-virtual {p1, v7}, Landroid/os/Parcel;->writeInt(I)V

    .line 82
    .line 83
    .line 84
    invoke-virtual {p1, v6}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 85
    .line 86
    .line 87
    add-int/lit8 v5, v5, 0x1

    .line 88
    .line 89
    aget-object v5, v4, v5

    .line 90
    .line 91
    instance-of v6, v5, [B

    .line 92
    .line 93
    if-eqz v6, :cond_4

    .line 94
    .line 95
    check-cast v5, [B

    .line 96
    .line 97
    array-length v6, v5

    .line 98
    invoke-virtual {p1, v6}, Landroid/os/Parcel;->writeInt(I)V

    .line 99
    .line 100
    .line 101
    invoke-virtual {p1, v5}, Landroid/os/Parcel;->writeByteArray([B)V

    .line 102
    .line 103
    .line 104
    goto :goto_4

    .line 105
    :cond_4
    instance-of v6, v5, Lacfg;

    .line 106
    .line 107
    const/4 v7, -0x1

    .line 108
    if-eqz v6, :cond_5

    .line 109
    .line 110
    invoke-virtual {p1, v7}, Landroid/os/Parcel;->writeInt(I)V

    .line 111
    .line 112
    .line 113
    check-cast v5, Lacfg;

    .line 114
    .line 115
    invoke-virtual {v5, p1}, Lacfg;->a(Landroid/os/Parcel;)I

    .line 116
    .line 117
    .line 118
    goto :goto_4

    .line 119
    :cond_5
    invoke-static {}, Lacel;->b()[B

    .line 120
    .line 121
    .line 122
    move-result-object v6

    .line 123
    :try_start_0
    check-cast v5, Ljava/io/InputStream;

    .line 124
    .line 125
    move v8, v2

    .line 126
    :goto_3
    array-length v9, v6

    .line 127
    if-ge v8, v9, :cond_6

    .line 128
    .line 129
    sub-int v10, v9, v8

    .line 130
    .line 131
    invoke-virtual {v5, v6, v8, v10}, Ljava/io/InputStream;->read([BII)I

    .line 132
    .line 133
    .line 134
    move-result v10

    .line 135
    if-eq v10, v7, :cond_6

    .line 136
    .line 137
    add-int/2addr v8, v10

    .line 138
    goto :goto_3

    .line 139
    :cond_6
    if-eq v8, v9, :cond_8

    .line 140
    .line 141
    invoke-virtual {p1, v8}, Landroid/os/Parcel;->writeInt(I)V

    .line 142
    .line 143
    .line 144
    if-lez v8, :cond_7

    .line 145
    .line 146
    invoke-virtual {p1, v6, v2, v8}, Landroid/os/Parcel;->writeByteArray([BII)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 147
    .line 148
    .line 149
    :cond_7
    invoke-static {v6}, Lacel;->a([B)V

    .line 150
    .line 151
    .line 152
    :goto_4
    add-int/lit8 v1, v1, 0x1

    .line 153
    .line 154
    goto :goto_2

    .line 155
    :cond_8
    :try_start_1
    sget-object p0, Lacdg;->h:Lacdg;

    .line 156
    .line 157
    const-string p1, "Metadata value too large"

    .line 158
    .line 159
    invoke-virtual {p0, p1}, Lacdg;->e(Ljava/lang/String;)Lacdg;

    .line 160
    .line 161
    .line 162
    move-result-object p0

    .line 163
    new-instance p1, Lacdh;

    .line 164
    .line 165
    const/4 v0, 0x0

    .line 166
    invoke-direct {p1, p0, v0}, Lacdh;-><init>(Lacdg;Lacca;)V

    .line 167
    .line 168
    .line 169
    throw p1
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 170
    :catchall_0
    move-exception p0

    .line 171
    invoke-static {v6}, Lacel;->a([B)V

    .line 172
    .line 173
    .line 174
    throw p0

    .line 175
    :cond_9
    :goto_5
    iget-object p0, p0, Lacfd;->d:Lacoc;

    .line 176
    .line 177
    invoke-virtual {p0}, Lacoc;->a()V

    .line 178
    .line 179
    .line 180
    iget-object p0, v0, Lacce;->a:Laccd;

    .line 181
    .line 182
    sget-object p1, Laccd;->a:Laccd;

    .line 183
    .line 184
    if-eq p0, p1, :cond_a

    .line 185
    .line 186
    sget-object p1, Laccd;->b:Laccd;

    .line 187
    .line 188
    if-ne p0, p1, :cond_b

    .line 189
    .line 190
    :cond_a
    const/16 v2, 0x10

    .line 191
    .line 192
    :cond_b
    return v2
.end method

.method final b(Labzr;)V
    .locals 3

    .line 1
    iget-object p0, p0, Lacfd;->c:Lacca;

    .line 2
    .line 3
    sget-object v0, Lacjc;->a:Lacbv;

    .line 4
    .line 5
    invoke-virtual {p0, v0}, Lacca;->d(Lacbv;)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Ljava/util/concurrent/TimeUnit;->NANOSECONDS:Ljava/util/concurrent/TimeUnit;

    .line 9
    .line 10
    invoke-virtual {p1, v1}, Labzr;->b(Ljava/util/concurrent/TimeUnit;)J

    .line 11
    .line 12
    .line 13
    move-result-wide v1

    .line 14
    invoke-static {v1, v2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    invoke-virtual {p0, v0, p1}, Lacca;->f(Lacbv;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method
