.class public final Lujl;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lujl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lujl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lujl;->a:Lujl;

    .line 7
    .line 8
    return-void
.end method

.method public static final d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;
    .locals 5

    .line 1
    invoke-virtual {p0}, Ljava/io/File;->isDirectory()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-string v1, "listFiles"

    .line 6
    .line 7
    const-string v2, "com/google/android/libraries/micore/superpacks/base/FileUtil"

    .line 8
    .line 9
    const-string v3, "FileUtil.java"

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    sget-object p1, Lujt;->a:Lxin;

    .line 14
    .line 15
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    check-cast p1, Lxij;

    .line 20
    .line 21
    const/16 v0, 0x91

    .line 22
    .line 23
    invoke-interface {p1, v2, v1, v0, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Lxij;

    .line 28
    .line 29
    const-string v0, "isDirectory returned false while listing files for %s"

    .line 30
    .line 31
    invoke-interface {p1, v0, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    const/4 p0, 0x0

    .line 35
    goto :goto_1

    .line 36
    :cond_0
    if-eqz p1, :cond_1

    .line 37
    .line 38
    invoke-virtual {p0, p1}, Ljava/io/File;->listFiles(Ljava/io/FilenameFilter;)[Ljava/io/File;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    goto :goto_0

    .line 43
    :cond_1
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 44
    .line 45
    .line 46
    move-result-object p1

    .line 47
    :goto_0
    if-nez p1, :cond_2

    .line 48
    .line 49
    sget-object v0, Lujt;->a:Lxin;

    .line 50
    .line 51
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    check-cast v0, Lxij;

    .line 56
    .line 57
    const/16 v4, 0x97

    .line 58
    .line 59
    invoke-interface {v0, v2, v1, v4, v3}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v0

    .line 63
    check-cast v0, Lxij;

    .line 64
    .line 65
    const-string v1, "Failed to list files for directory %s"

    .line 66
    .line 67
    invoke-interface {v0, v1, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 68
    .line 69
    .line 70
    :cond_2
    move-object p0, p1

    .line 71
    :goto_1
    if-eqz p0, :cond_3

    .line 72
    .line 73
    array-length p1, p0

    .line 74
    if-eqz p1, :cond_3

    .line 75
    .line 76
    invoke-static {p0}, Ljava/util/Arrays;->asList([Ljava/lang/Object;)Ljava/util/List;

    .line 77
    .line 78
    .line 79
    move-result-object p0

    .line 80
    goto :goto_2

    .line 81
    :cond_3
    sget-object p0, Ljava/util/Collections;->EMPTY_LIST:Ljava/util/List;

    .line 82
    .line 83
    :goto_2
    return-object p0
.end method


# virtual methods
.method public final a(Ljava/io/File;)J
    .locals 4

    .line 1
    invoke-virtual {p1}, Ljava/io/File;->isDirectory()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v0, 0x0

    .line 8
    invoke-static {p1, v0}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object p1

    .line 12
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const-wide/16 v0, 0x0

    .line 17
    .line 18
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v2

    .line 22
    if-eqz v2, :cond_1

    .line 23
    .line 24
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, Ljava/io/File;

    .line 29
    .line 30
    invoke-virtual {p0, v2}, Lujl;->a(Ljava/io/File;)J

    .line 31
    .line 32
    .line 33
    move-result-wide v2

    .line 34
    add-long/2addr v0, v2

    .line 35
    goto :goto_0

    .line 36
    :cond_0
    invoke-virtual {p1}, Ljava/io/File;->length()J

    .line 37
    .line 38
    .line 39
    move-result-wide v0

    .line 40
    :cond_1
    return-wide v0
.end method

.method public final b(Ljava/lang/String;Ljava/io/File;Lupn;)Z
    .locals 1

    .line 1
    sget-object v0, Lukq;->a:Lukq;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, v0, p3}, Lujl;->c(Ljava/lang/String;Ljava/io/File;Lukq;Lupn;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method final c(Ljava/lang/String;Ljava/io/File;Lukq;Lupn;)Z
    .locals 9

    .line 1
    const-string v0, "FileUtil.java"

    .line 2
    .line 3
    invoke-virtual {p2}, Ljava/io/File;->exists()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x1

    .line 8
    if-eqz v1, :cond_5

    .line 9
    .line 10
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 11
    .line 12
    .line 13
    move-result-wide v3

    .line 14
    invoke-virtual {p2}, Ljava/io/File;->isDirectory()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-eqz v1, :cond_0

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    invoke-static {p2, v1}, Lujl;->d(Ljava/io/File;Ljava/io/FilenameFilter;)Ljava/util/List;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 26
    .line 27
    .line 28
    move-result-object v1

    .line 29
    move v5, v2

    .line 30
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 31
    .line 32
    .line 33
    move-result v6

    .line 34
    if-eqz v6, :cond_1

    .line 35
    .line 36
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    check-cast v6, Ljava/io/File;

    .line 41
    .line 42
    invoke-virtual {p0, p1, v6, p3, p4}, Lujl;->c(Ljava/lang/String;Ljava/io/File;Lukq;Lupn;)Z

    .line 43
    .line 44
    .line 45
    move-result v6

    .line 46
    and-int/2addr v5, v6

    .line 47
    goto :goto_0

    .line 48
    :cond_0
    move v5, v2

    .line 49
    :cond_1
    invoke-static {p2}, Lulc;->e(Ljava/io/File;)Ljava/lang/String;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    sget-object p3, Lulc;->b:Ljava/lang/Object;

    .line 54
    .line 55
    monitor-enter p3

    .line 56
    :try_start_0
    sget-object v1, Lulc;->a:Ljava/util/Set;

    .line 57
    .line 58
    invoke-interface {v1, p1}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v1

    .line 62
    monitor-exit p3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 63
    if-ne v2, v1, :cond_2

    .line 64
    .line 65
    const-string p0, "redacted"

    .line 66
    .line 67
    :cond_2
    const/4 p3, 0x0

    .line 68
    :try_start_1
    sget-object v1, Lupn;->g:Lupn;

    .line 69
    .line 70
    if-ne p4, v1, :cond_3

    .line 71
    .line 72
    sget-object v1, Lujt;->a:Lxin;

    .line 73
    .line 74
    sget-object v1, Lxil;->b:Lxik;

    .line 75
    .line 76
    goto :goto_1

    .line 77
    :cond_3
    sget-object v1, Lujt;->a:Lxin;

    .line 78
    .line 79
    invoke-virtual {v1}, Lxgw;->b()Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v1

    .line 83
    check-cast v1, Lxij;

    .line 84
    .line 85
    :goto_1
    const-string v6, "com/google/android/libraries/micore/superpacks/base/FileUtil"

    .line 86
    .line 87
    const-string v7, "deleteFile"

    .line 88
    .line 89
    const/16 v8, 0x67

    .line 90
    .line 91
    invoke-interface {v1, v6, v7, v8, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 92
    .line 93
    .line 94
    move-result-object v1

    .line 95
    check-cast v1, Lxij;

    .line 96
    .line 97
    const-string v6, "Deleting file %s, reason: %s"

    .line 98
    .line 99
    invoke-interface {v1, v6, p0, p4}, Lxij;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    invoke-virtual {p2}, Ljava/io/File;->delete()Z

    .line 103
    .line 104
    .line 105
    move-result p2

    .line 106
    if-nez p2, :cond_4

    .line 107
    .line 108
    sget-object p2, Lujt;->a:Lxin;

    .line 109
    .line 110
    invoke-virtual {p2}, Lxgw;->d()Lxhu;

    .line 111
    .line 112
    .line 113
    move-result-object p2

    .line 114
    check-cast p2, Lxij;

    .line 115
    .line 116
    const-string p4, "com/google/android/libraries/micore/superpacks/base/FileUtil"

    .line 117
    .line 118
    const-string v1, "deleteFile"

    .line 119
    .line 120
    const/16 v5, 0x69

    .line 121
    .line 122
    invoke-interface {p2, p4, v1, v5, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 123
    .line 124
    .line 125
    move-result-object p2

    .line 126
    check-cast p2, Lxij;

    .line 127
    .line 128
    const-string p4, "Failed to delete %s"

    .line 129
    .line 130
    invoke-interface {p2, p4, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_1
    .catch Ljava/lang/SecurityException; {:try_start_1 .. :try_end_1} :catch_0

    .line 131
    .line 132
    .line 133
    goto :goto_2

    .line 134
    :catch_0
    move-exception p2

    .line 135
    sget-object p4, Lujt;->a:Lxin;

    .line 136
    .line 137
    invoke-virtual {p4}, Lxgw;->d()Lxhu;

    .line 138
    .line 139
    .line 140
    move-result-object p4

    .line 141
    check-cast p4, Lxij;

    .line 142
    .line 143
    invoke-interface {p4, p2}, Lxij;->i(Ljava/lang/Throwable;)Lxhu;

    .line 144
    .line 145
    .line 146
    move-result-object p2

    .line 147
    check-cast p2, Lxij;

    .line 148
    .line 149
    const-string p4, "com/google/android/libraries/micore/superpacks/base/FileUtil"

    .line 150
    .line 151
    const-string v1, "deleteFile"

    .line 152
    .line 153
    const/16 v5, 0x70

    .line 154
    .line 155
    invoke-interface {p2, p4, v1, v5, v0}, Lxij;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object p2

    .line 159
    check-cast p2, Lxij;

    .line 160
    .line 161
    const-string p4, "Security exception thrown when attempting deletion of %s"

    .line 162
    .line 163
    invoke-interface {p2, p4, p0}, Lxij;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 164
    .line 165
    .line 166
    :goto_2
    move v5, p3

    .line 167
    :cond_4
    sget-object p2, Lujr;->a:Lujr;

    .line 168
    .line 169
    invoke-virtual {p2, p1}, Lujr;->b(Ljava/lang/String;)Lujm;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 174
    .line 175
    .line 176
    move-result-wide v0

    .line 177
    sub-long/2addr v0, v3

    .line 178
    invoke-interface {p1, v0, v1}, Lujm;->e(J)V

    .line 179
    .line 180
    .line 181
    invoke-static {v5}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 182
    .line 183
    .line 184
    move-result-object p2

    .line 185
    const/4 p4, 0x2

    .line 186
    new-array p4, p4, [Ljava/lang/Object;

    .line 187
    .line 188
    aput-object p0, p4, p3

    .line 189
    .line 190
    aput-object p2, p4, v2

    .line 191
    .line 192
    invoke-interface {p1, p4}, Lujm;->d([Ljava/lang/Object;)V

    .line 193
    .line 194
    .line 195
    move v2, v5

    .line 196
    :cond_5
    return v2

    .line 197
    :goto_3
    :try_start_2
    monitor-exit p3
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 198
    throw p0

    .line 199
    :catchall_0
    move-exception p0

    .line 200
    goto :goto_3
.end method
