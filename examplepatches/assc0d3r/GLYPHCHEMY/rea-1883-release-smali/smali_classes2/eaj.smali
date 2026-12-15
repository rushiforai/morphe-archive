.class public final Leaj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ldwk;


# instance fields
.field private final synthetic $cid:I

.field private a:Ljava/lang/Object;

.field private final b:Ljava/lang/Object;

.field private final c:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Landroid/net/Uri;Lcsv;I)V
    .locals 0

    .line 1
    iput p3, p0, Leaj;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Leaj;->c:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Leaj;->b:Ljava/lang/Object;

    .line 9
    .line 10
    return-void
.end method

.method public constructor <init>(Ljava/io/File;Leak;I)V
    .locals 0

    .line 11
    iput p3, p0, Leaj;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Leaj;->b:Ljava/lang/Object;

    iput-object p2, p0, Leaj;->c:Ljava/lang/Object;

    return-void
.end method

.method public static b(Landroid/content/Context;Landroid/net/Uri;Ldxd;)Leaj;
    .locals 3

    .line 1
    invoke-static {p0}, Ldtn;->b(Landroid/content/Context;)Ldtn;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v0, v0, Ldtn;->d:Ldyz;

    .line 6
    .line 7
    new-instance v1, Lcsv;

    .line 8
    .line 9
    invoke-static {p0}, Ldtn;->b(Landroid/content/Context;)Ldtn;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-virtual {v2}, Ldtn;->c()Lduq;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    invoke-virtual {v2}, Lduq;->b()Ljava/util/List;

    .line 18
    .line 19
    .line 20
    move-result-object v2

    .line 21
    invoke-virtual {p0}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    invoke-direct {v1, v2, p2, v0, p0}, Lcsv;-><init>(Ljava/util/List;Ldxd;Ldyz;Landroid/content/ContentResolver;)V

    .line 26
    .line 27
    .line 28
    new-instance p0, Leaj;

    .line 29
    .line 30
    const/4 p2, 0x1

    .line 31
    invoke-direct {p0, p1, v1, p2}, Leaj;-><init>(Landroid/net/Uri;Lcsv;I)V

    .line 32
    .line 33
    .line 34
    return-object p0
.end method


# virtual methods
.method public final a()Ljava/lang/Class;
    .locals 1

    .line 1
    iget v0, p0, Leaj;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const-class p0, Ljava/io/InputStream;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    iget-object p0, p0, Leaj;->c:Ljava/lang/Object;

    .line 9
    .line 10
    invoke-interface {p0}, Leak;->a()Ljava/lang/Class;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    return-object p0
.end method

.method public final d()V
    .locals 2

    .line 1
    iget v0, p0, Leaj;->$cid:I

    .line 2
    .line 3
    iget-object v1, p0, Leaj;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    :try_start_0
    check-cast v1, Ljava/io/InputStream;

    .line 10
    .line 11
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V

    .line 12
    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    if-eqz v1, :cond_1

    .line 16
    .line 17
    iget-object p0, p0, Leaj;->c:Ljava/lang/Object;

    .line 18
    .line 19
    invoke-interface {p0, v1}, Leak;->c(Ljava/lang/Object;)V
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 20
    .line 21
    .line 22
    :catch_0
    :cond_1
    :goto_0
    return-void
.end method

.method public final eo()V
    .locals 0

    .line 1
    return-void
.end method

.method public final f(Lduk;Ldwj;)V
    .locals 7

    .line 1
    iget p1, p0, Leaj;->$cid:I

    .line 2
    .line 3
    if-eqz p1, :cond_8

    .line 4
    .line 5
    :try_start_0
    iget-object p1, p0, Leaj;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v0, p0, Leaj;->c:Ljava/lang/Object;
    :try_end_0
    .catch Ljava/io/FileNotFoundException; {:try_start_0 .. :try_end_0} :catch_7

    .line 8
    .line 9
    const/4 v1, 0x0

    .line 10
    :try_start_1
    move-object v2, p1

    .line 11
    check-cast v2, Lcsv;

    .line 12
    .line 13
    iget-object v2, v2, Lcsv;->d:Ljava/lang/Object;

    .line 14
    .line 15
    move-object v3, v0

    .line 16
    check-cast v3, Landroid/net/Uri;

    .line 17
    .line 18
    invoke-interface {v2, v3}, Ldxd;->a(Landroid/net/Uri;)Landroid/database/Cursor;

    .line 19
    .line 20
    .line 21
    move-result-object v2
    :try_end_1
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_0
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 22
    if-eqz v2, :cond_2

    .line 23
    .line 24
    :try_start_2
    invoke-interface {v2}, Landroid/database/Cursor;->moveToFirst()Z

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-eqz v3, :cond_1

    .line 29
    .line 30
    const/4 v3, 0x0

    .line 31
    invoke-interface {v2, v3}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v3
    :try_end_2
    .catch Ljava/lang/SecurityException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 35
    :try_start_3
    invoke-interface {v2}, Landroid/database/Cursor;->close()V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    move-object v1, v2

    .line 41
    goto :goto_0

    .line 42
    :catchall_1
    move-exception p0

    .line 43
    :goto_0
    if-eqz v1, :cond_0

    .line 44
    .line 45
    invoke-interface {v1}, Landroid/database/Cursor;->close()V

    .line 46
    .line 47
    .line 48
    :cond_0
    throw p0

    .line 49
    :catch_0
    move-object v2, v1

    .line 50
    :catch_1
    if-eqz v2, :cond_2

    .line 51
    .line 52
    :cond_1
    invoke-interface {v2}, Landroid/database/Cursor;->close()V

    .line 53
    .line 54
    .line 55
    :cond_2
    move-object v3, v1

    .line 56
    :goto_1
    invoke-static {v3}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 57
    .line 58
    .line 59
    move-result v2

    .line 60
    if-nez v2, :cond_3

    .line 61
    .line 62
    new-instance v2, Ljava/io/File;

    .line 63
    .line 64
    invoke-direct {v2, v3}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 65
    .line 66
    .line 67
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 68
    .line 69
    .line 70
    move-result v3

    .line 71
    if-eqz v3, :cond_3

    .line 72
    .line 73
    invoke-virtual {v2}, Ljava/io/File;->length()J

    .line 74
    .line 75
    .line 76
    move-result-wide v3

    .line 77
    const-wide/16 v5, 0x0

    .line 78
    .line 79
    cmp-long v3, v3, v5

    .line 80
    .line 81
    if-lez v3, :cond_3

    .line 82
    .line 83
    invoke-static {v2}, Landroid/net/Uri;->fromFile(Ljava/io/File;)Landroid/net/Uri;

    .line 84
    .line 85
    .line 86
    move-result-object v2
    :try_end_3
    .catch Ljava/io/FileNotFoundException; {:try_start_3 .. :try_end_3} :catch_7

    .line 87
    :try_start_4
    check-cast p1, Lcsv;

    .line 88
    .line 89
    iget-object p1, p1, Lcsv;->b:Ljava/lang/Object;

    .line 90
    .line 91
    check-cast p1, Landroid/content/ContentResolver;

    .line 92
    .line 93
    invoke-virtual {p1, v2}, Landroid/content/ContentResolver;->openInputStream(Landroid/net/Uri;)Ljava/io/InputStream;

    .line 94
    .line 95
    .line 96
    move-result-object p1
    :try_end_4
    .catch Ljava/lang/NullPointerException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/io/FileNotFoundException; {:try_start_4 .. :try_end_4} :catch_7

    .line 97
    goto :goto_2

    .line 98
    :catch_2
    move-exception p0

    .line 99
    :try_start_5
    new-instance p1, Ljava/io/FileNotFoundException;

    .line 100
    .line 101
    const-string v1, "NPE opening uri: "

    .line 102
    .line 103
    const-string v3, " -> "

    .line 104
    .line 105
    invoke-static {v2, v0, v1, v3}, La;->cw(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v0

    .line 109
    invoke-direct {p1, v0}, Ljava/io/FileNotFoundException;-><init>(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    invoke-virtual {p1, p0}, Ljava/io/FileNotFoundException;->initCause(Ljava/lang/Throwable;)Ljava/lang/Throwable;

    .line 113
    .line 114
    .line 115
    move-result-object p0

    .line 116
    check-cast p0, Ljava/io/FileNotFoundException;

    .line 117
    .line 118
    throw p0

    .line 119
    :cond_3
    move-object p1, v1

    .line 120
    :goto_2
    const/4 v0, -0x1

    .line 121
    if-eqz p1, :cond_5

    .line 122
    .line 123
    iget-object v2, p0, Leaj;->b:Ljava/lang/Object;

    .line 124
    .line 125
    iget-object v3, p0, Leaj;->c:Ljava/lang/Object;
    :try_end_5
    .catch Ljava/io/FileNotFoundException; {:try_start_5 .. :try_end_5} :catch_7

    .line 126
    .line 127
    :try_start_6
    move-object v4, v2

    .line 128
    check-cast v4, Lcsv;

    .line 129
    .line 130
    iget-object v4, v4, Lcsv;->b:Ljava/lang/Object;

    .line 131
    .line 132
    check-cast v4, Landroid/content/ContentResolver;

    .line 133
    .line 134
    check-cast v3, Landroid/net/Uri;

    .line 135
    .line 136
    invoke-virtual {v4, v3}, Landroid/content/ContentResolver;->openInputStream(Landroid/net/Uri;)Ljava/io/InputStream;

    .line 137
    .line 138
    .line 139
    move-result-object v1

    .line 140
    move-object v3, v2

    .line 141
    check-cast v3, Lcsv;

    .line 142
    .line 143
    iget-object v3, v3, Lcsv;->c:Ljava/lang/Object;

    .line 144
    .line 145
    check-cast v2, Lcsv;

    .line 146
    .line 147
    iget-object v2, v2, Lcsv;->a:Ljava/lang/Object;

    .line 148
    .line 149
    check-cast v2, Ldyz;

    .line 150
    .line 151
    invoke-static {v3, v1, v2}, Lfhf;->S(Ljava/util/List;Ljava/io/InputStream;Ldyz;)I

    .line 152
    .line 153
    .line 154
    move-result v2
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_4
    .catch Ljava/lang/NullPointerException; {:try_start_6 .. :try_end_6} :catch_4
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 155
    if-eqz v1, :cond_6

    .line 156
    .line 157
    :try_start_7
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_7
    .catch Ljava/io/IOException; {:try_start_7 .. :try_end_7} :catch_6

    .line 158
    .line 159
    .line 160
    goto :goto_3

    .line 161
    :catchall_2
    move-exception p0

    .line 162
    if-eqz v1, :cond_4

    .line 163
    .line 164
    :try_start_8
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_8
    .catch Ljava/io/IOException; {:try_start_8 .. :try_end_8} :catch_3

    .line 165
    .line 166
    .line 167
    :catch_3
    :cond_4
    :try_start_9
    throw p0
    :try_end_9
    .catch Ljava/io/FileNotFoundException; {:try_start_9 .. :try_end_9} :catch_7

    .line 168
    :catch_4
    if-eqz v1, :cond_5

    .line 169
    .line 170
    :try_start_a
    invoke-virtual {v1}, Ljava/io/InputStream;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_5

    .line 171
    .line 172
    .line 173
    :catch_5
    :cond_5
    move v2, v0

    .line 174
    :catch_6
    :cond_6
    :goto_3
    if-eq v2, v0, :cond_7

    .line 175
    .line 176
    :try_start_b
    new-instance v0, Ldwq;

    .line 177
    .line 178
    invoke-direct {v0, p1, v2}, Ldwq;-><init>(Ljava/io/InputStream;I)V

    .line 179
    .line 180
    .line 181
    move-object p1, v0

    .line 182
    :cond_7
    iput-object p1, p0, Leaj;->a:Ljava/lang/Object;

    .line 183
    .line 184
    invoke-interface {p2, p1}, Ldwj;->b(Ljava/lang/Object;)V
    :try_end_b
    .catch Ljava/io/FileNotFoundException; {:try_start_b .. :try_end_b} :catch_7

    .line 185
    .line 186
    .line 187
    goto :goto_4

    .line 188
    :catch_7
    move-exception p0

    .line 189
    invoke-interface {p2, p0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 190
    .line 191
    .line 192
    goto :goto_4

    .line 193
    :cond_8
    :try_start_c
    iget-object p1, p0, Leaj;->c:Ljava/lang/Object;

    .line 194
    .line 195
    iget-object v0, p0, Leaj;->b:Ljava/lang/Object;

    .line 196
    .line 197
    check-cast v0, Ljava/io/File;

    .line 198
    .line 199
    invoke-interface {p1, v0}, Leak;->b(Ljava/io/File;)Ljava/lang/Object;

    .line 200
    .line 201
    .line 202
    move-result-object p1

    .line 203
    iput-object p1, p0, Leaj;->a:Ljava/lang/Object;

    .line 204
    .line 205
    invoke-interface {p2, p1}, Ldwj;->b(Ljava/lang/Object;)V
    :try_end_c
    .catch Ljava/io/FileNotFoundException; {:try_start_c .. :try_end_c} :catch_8

    .line 206
    .line 207
    .line 208
    goto :goto_4

    .line 209
    :catch_8
    move-exception p0

    .line 210
    invoke-interface {p2, p0}, Ldwj;->e(Ljava/lang/Exception;)V

    .line 211
    .line 212
    .line 213
    :goto_4
    return-void
.end method

.method public final g()I
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method
