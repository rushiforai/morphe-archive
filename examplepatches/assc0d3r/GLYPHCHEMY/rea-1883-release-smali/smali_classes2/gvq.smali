.class public final Lgvq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field private static final d:Lgqi;


# instance fields
.field public final a:Landroid/content/Context;

.field private final b:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

.field private final c:Lmbk;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    new-instance v0, Lgqi;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Lgvq;->d:Lgqi;

    .line 7
    .line 8
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;Lmbk;)V
    .locals 1

    .line 1
    const-string v0, "imageFileDatabase"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Lgvq;->a:Landroid/content/Context;

    .line 10
    .line 11
    iput-object p2, p0, Lgvq;->b:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 12
    .line 13
    iput-object p3, p0, Lgvq;->c:Lmbk;

    .line 14
    .line 15
    return-void
.end method


# virtual methods
.method public final a(Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;
    .locals 6

    .line 1
    instance-of v0, p2, Lgvm;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p2

    .line 6
    check-cast v0, Lgvm;

    .line 7
    .line 8
    iget v1, v0, Lgvm;->d:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lgvm;->d:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lgvm;

    .line 21
    .line 22
    invoke-direct {v0, p0, p2}, Lgvm;-><init>(Lgvq;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p2, v0, Lgvm;->b:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lgvm;->d:I

    .line 30
    .line 31
    const-string v3, "unexpected interruption"

    .line 32
    .line 33
    const/4 v4, 0x2

    .line 34
    const/4 v5, 0x1

    .line 35
    if-eqz v2, :cond_3

    .line 36
    .line 37
    if-eq v2, v5, :cond_2

    .line 38
    .line 39
    if-ne v2, v4, :cond_1

    .line 40
    .line 41
    iget-object p0, v0, Lgvm;->a:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Lgvr;

    .line 44
    .line 45
    :try_start_0
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Lgvs; {:try_start_0 .. :try_end_0} :catch_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0

    .line 46
    .line 47
    .line 48
    goto :goto_2

    .line 49
    :catch_0
    move-exception p1

    .line 50
    goto :goto_3

    .line 51
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 52
    .line 53
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 54
    .line 55
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 56
    .line 57
    .line 58
    throw p0

    .line 59
    :cond_2
    iget-object p1, v0, Lgvm;->e:Lgvr;

    .line 60
    .line 61
    iget-object v2, v0, Lgvm;->a:Ljava/lang/Object;

    .line 62
    .line 63
    check-cast v2, Lj$/nio/file/Path;

    .line 64
    .line 65
    :try_start_1
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_1
    .catch Lgvs; {:try_start_1 .. :try_end_1} :catch_9
    .catch Ljava/util/concurrent/CancellationException; {:try_start_1 .. :try_end_1} :catch_8
    .catch Ljava/lang/InterruptedException; {:try_start_1 .. :try_end_1} :catch_7
    .catch Ljava/lang/Exception; {:try_start_1 .. :try_end_1} :catch_1

    .line 66
    .line 67
    .line 68
    move-object p1, v2

    .line 69
    goto :goto_1

    .line 70
    :catch_1
    move-exception p0

    .line 71
    goto :goto_5

    .line 72
    :cond_3
    invoke-static {p2}, Lacsp;->P(Ljava/lang/Object;)V

    .line 73
    .line 74
    .line 75
    const-string p2, "backup cannot run on UI thread"

    .line 76
    .line 77
    invoke-static {p2}, Lpjh;->aB(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    sget-object p2, Lgvv;->a:Lomh;

    .line 81
    .line 82
    sget-object p2, Lgvr;->e:Lgvr;

    .line 83
    .line 84
    :try_start_2
    iget-object v2, p0, Lgvq;->b:Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 85
    .line 86
    iput-object p1, v0, Lgvm;->a:Ljava/lang/Object;

    .line 87
    .line 88
    iput-object p2, v0, Lgvm;->e:Lgvr;

    .line 89
    .line 90
    iput v5, v0, Lgvm;->d:I

    .line 91
    .line 92
    invoke-virtual {v2, v0}, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;->D(Lacvx;)Ljava/lang/Object;

    .line 93
    .line 94
    .line 95
    move-result-object p2
    :try_end_2
    .catch Lgvs; {:try_start_2 .. :try_end_2} :catch_9
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_8
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_7
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_6

    .line 96
    if-eq p2, v1, :cond_5

    .line 97
    .line 98
    :goto_1
    check-cast p2, Lgwo;

    .line 99
    .line 100
    iget-object v2, p2, Lgwo;->a:Ljava/util/List;

    .line 101
    .line 102
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 103
    .line 104
    .line 105
    move-result v2

    .line 106
    if-eqz v2, :cond_4

    .line 107
    .line 108
    iget-object v2, p2, Lgwo;->b:Ljava/util/List;

    .line 109
    .line 110
    invoke-interface {v2}, Ljava/util/List;->isEmpty()Z

    .line 111
    .line 112
    .line 113
    move-result v2

    .line 114
    if-eqz v2, :cond_4

    .line 115
    .line 116
    sget-object v1, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 117
    .line 118
    goto :goto_4

    .line 119
    :cond_4
    sget-object v2, Lgvv;->a:Lomh;

    .line 120
    .line 121
    sget-object v2, Lgvr;->f:Lgvr;

    .line 122
    .line 123
    :try_start_3
    iput-object v2, v0, Lgvm;->a:Ljava/lang/Object;

    .line 124
    .line 125
    const/4 v5, 0x0

    .line 126
    iput-object v5, v0, Lgvm;->e:Lgvr;

    .line 127
    .line 128
    iput v4, v0, Lgvm;->d:I

    .line 129
    .line 130
    invoke-virtual {p0, p2, p1, v0}, Lgvq;->c(Lgwo;Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;

    .line 131
    .line 132
    .line 133
    move-result-object p0
    :try_end_3
    .catch Lgvs; {:try_start_3 .. :try_end_3} :catch_5
    .catch Ljava/util/concurrent/CancellationException; {:try_start_3 .. :try_end_3} :catch_4
    .catch Ljava/lang/InterruptedException; {:try_start_3 .. :try_end_3} :catch_3
    .catch Ljava/lang/Exception; {:try_start_3 .. :try_end_3} :catch_2

    .line 134
    if-eq p0, v1, :cond_5

    .line 135
    .line 136
    :goto_2
    sget-object v1, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 137
    .line 138
    goto :goto_4

    .line 139
    :catch_2
    move-exception p0

    .line 140
    move-object p1, p0

    .line 141
    move-object p0, v2

    .line 142
    :goto_3
    new-instance p2, Lgvs;

    .line 143
    .line 144
    invoke-direct {p2, p0, p1}, Lgvs;-><init>(Lgvr;Ljava/lang/Throwable;)V

    .line 145
    .line 146
    .line 147
    throw p2

    .line 148
    :catch_3
    move-exception p0

    .line 149
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 150
    .line 151
    .line 152
    move-result-object p1

    .line 153
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 154
    .line 155
    .line 156
    invoke-static {v3, p0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 157
    .line 158
    .line 159
    move-result-object p0

    .line 160
    throw p0

    .line 161
    :catch_4
    move-exception p0

    .line 162
    throw p0

    .line 163
    :catch_5
    move-exception p0

    .line 164
    throw p0

    .line 165
    :cond_5
    :goto_4
    return-object v1

    .line 166
    :catch_6
    move-exception p0

    .line 167
    move-object p1, p2

    .line 168
    :goto_5
    new-instance p2, Lgvs;

    .line 169
    .line 170
    invoke-direct {p2, p1, p0}, Lgvs;-><init>(Lgvr;Ljava/lang/Throwable;)V

    .line 171
    .line 172
    .line 173
    throw p2

    .line 174
    :catch_7
    move-exception p0

    .line 175
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 176
    .line 177
    .line 178
    move-result-object p1

    .line 179
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 180
    .line 181
    .line 182
    invoke-static {v3, p0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 183
    .line 184
    .line 185
    move-result-object p0

    .line 186
    throw p0

    .line 187
    :catch_8
    move-exception p0

    .line 188
    throw p0

    .line 189
    :catch_9
    move-exception p0

    .line 190
    throw p0
.end method

.method public final b(Lxnu;Lgwo;Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;
    .locals 5

    .line 1
    instance-of v0, p4, Lgvo;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p4

    .line 6
    check-cast v0, Lgvo;

    .line 7
    .line 8
    iget v1, v0, Lgvo;->e:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lgvo;->e:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lgvo;

    .line 21
    .line 22
    invoke-direct {v0, p0, p4}, Lgvo;-><init>(Lgvq;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p4, v0, Lgvo;->c:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lgvo;->e:I

    .line 30
    .line 31
    const/4 v3, 0x0

    .line 32
    const/4 v4, 0x1

    .line 33
    if-eqz v2, :cond_2

    .line 34
    .line 35
    if-ne v2, v4, :cond_1

    .line 36
    .line 37
    iget-object p1, v0, Lgvo;->b:Ljava/lang/Object;

    .line 38
    .line 39
    iget-object p3, v0, Lgvo;->a:Ljava/lang/Object;

    .line 40
    .line 41
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    goto :goto_1

    .line 45
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 46
    .line 47
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 48
    .line 49
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 50
    .line 51
    .line 52
    throw p0

    .line 53
    :cond_2
    invoke-static {p4}, Lacsp;->P(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    iget-object p4, p0, Lgvq;->c:Lmbk;

    .line 57
    .line 58
    const/4 v2, 0x0

    .line 59
    invoke-virtual {p4, v2}, Lmbk;->s(Lj$/nio/file/Path;)Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;

    .line 60
    .line 61
    .line 62
    move-result-object p4

    .line 63
    new-instance v2, Lgvn;

    .line 64
    .line 65
    invoke-direct {v2, p4, v4}, Lgvn;-><init>(Ljava/lang/Object;I)V

    .line 66
    .line 67
    .line 68
    invoke-virtual {p1, v2}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 69
    .line 70
    .line 71
    new-instance v2, Lgvn;

    .line 72
    .line 73
    invoke-direct {v2, p0, v3}, Lgvn;-><init>(Ljava/lang/Object;I)V

    .line 74
    .line 75
    .line 76
    invoke-virtual {p1, v2}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 77
    .line 78
    .line 79
    iput-object p3, v0, Lgvo;->a:Ljava/lang/Object;

    .line 80
    .line 81
    iput-object p4, v0, Lgvo;->b:Ljava/lang/Object;

    .line 82
    .line 83
    iput v4, v0, Lgvo;->e:I

    .line 84
    .line 85
    invoke-virtual {p4, p2, v0}, Lcom/google/android/apps/inputmethod/libs/expression/image/storage/ImageFileDatabase;->C(Lgwo;Lacvx;)Ljava/lang/Object;

    .line 86
    .line 87
    .line 88
    move-result-object p1

    .line 89
    if-eq p1, v1, :cond_3

    .line 90
    .line 91
    move-object p1, p4

    .line 92
    :goto_1
    check-cast p1, Lcig;

    .line 93
    .line 94
    invoke-virtual {p1}, Lcig;->d()Lcld;

    .line 95
    .line 96
    .line 97
    move-result-object p1

    .line 98
    invoke-interface {p1}, Lcld;->b()Lckz;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    const-string p2, "VACUUM"

    .line 103
    .line 104
    invoke-interface {p1, p2}, Lckz;->g(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    iget-object p0, p0, Lgvq;->a:Landroid/content/Context;

    .line 108
    .line 109
    const-string p1, "backup-image-file-database.db"

    .line 110
    .line 111
    invoke-virtual {p0, p1}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 112
    .line 113
    .line 114
    move-result-object p0

    .line 115
    invoke-static {p0}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 116
    .line 117
    .line 118
    move-result-object p0

    .line 119
    const-string p1, "toPath(...)"

    .line 120
    .line 121
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 122
    .line 123
    .line 124
    new-array p1, v3, [Lj$/nio/file/CopyOption;

    .line 125
    .line 126
    invoke-static {p1, v3}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object p1

    .line 130
    check-cast p1, [Lj$/nio/file/CopyOption;

    .line 131
    .line 132
    invoke-static {p0, p3, p1}, Lj$/nio/file/Files;->copy(Lj$/nio/file/Path;Lj$/nio/file/Path;[Lj$/nio/file/CopyOption;)Lj$/nio/file/Path;

    .line 133
    .line 134
    .line 135
    move-result-object p0

    .line 136
    const-string p1, "copy(...)"

    .line 137
    .line 138
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    sget-object v1, Lactx;->a:Lactx;

    .line 142
    .line 143
    :cond_3
    return-object v1
.end method

.method public final c(Lgwo;Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;
    .locals 10

    .line 1
    instance-of v0, p3, Lgvp;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    move-object v0, p3

    .line 6
    check-cast v0, Lgvp;

    .line 7
    .line 8
    iget v1, v0, Lgvp;->g:I

    .line 9
    .line 10
    const/high16 v2, -0x80000000

    .line 11
    .line 12
    and-int v3, v1, v2

    .line 13
    .line 14
    if-eqz v3, :cond_0

    .line 15
    .line 16
    sub-int/2addr v1, v2

    .line 17
    iput v1, v0, Lgvp;->g:I

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Lgvp;

    .line 21
    .line 22
    invoke-direct {v0, p0, p3}, Lgvp;-><init>(Lgvq;Lacvx;)V

    .line 23
    .line 24
    .line 25
    :goto_0
    iget-object p3, v0, Lgvp;->e:Ljava/lang/Object;

    .line 26
    .line 27
    sget-object v1, Lacwf;->a:Lacwf;

    .line 28
    .line 29
    iget v2, v0, Lgvp;->g:I

    .line 30
    .line 31
    const-string v3, "unexpected interruption"

    .line 32
    .line 33
    const-string v4, "resolve(...)"

    .line 34
    .line 35
    const/4 v5, 0x1

    .line 36
    const/4 v6, 0x0

    .line 37
    if-eqz v2, :cond_2

    .line 38
    .line 39
    if-ne v2, v5, :cond_1

    .line 40
    .line 41
    iget-object p0, v0, Lgvp;->d:Ljava/lang/Object;

    .line 42
    .line 43
    iget-object p1, v0, Lgvp;->i:Lgvr;

    .line 44
    .line 45
    iget-object p2, v0, Lgvp;->c:Ljava/lang/Object;

    .line 46
    .line 47
    iget-object v1, v0, Lgvp;->b:Ljava/lang/Object;

    .line 48
    .line 49
    iget-object v2, v0, Lgvp;->j:Lxnu;

    .line 50
    .line 51
    iget-object v7, v0, Lgvp;->a:Ljava/lang/Object;

    .line 52
    .line 53
    iget-object v0, v0, Lgvp;->h:Lgwo;

    .line 54
    .line 55
    :try_start_0
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V
    :try_end_0
    .catch Lgvs; {:try_start_0 .. :try_end_0} :catch_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_0 .. :try_end_0} :catch_3
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/Exception; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 56
    .line 57
    .line 58
    move-object p1, v0

    .line 59
    goto :goto_1

    .line 60
    :catch_0
    move-exception p0

    .line 61
    goto/16 :goto_5

    .line 62
    .line 63
    :cond_1
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 64
    .line 65
    const-string p1, "call to \'resume\' before \'invoke\' with coroutine"

    .line 66
    .line 67
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 68
    .line 69
    .line 70
    throw p0

    .line 71
    :cond_2
    invoke-static {p3}, Lacsp;->P(Ljava/lang/Object;)V

    .line 72
    .line 73
    .line 74
    new-instance v2, Lxnu;

    .line 75
    .line 76
    invoke-direct {v2}, Lxnu;-><init>()V

    .line 77
    .line 78
    .line 79
    :try_start_1
    iget-object p3, p0, Lgvq;->a:Landroid/content/Context;

    .line 80
    .line 81
    invoke-static {p3}, Lgqi;->m(Landroid/content/Context;)Lj$/nio/file/Path;

    .line 82
    .line 83
    .line 84
    move-result-object v7

    .line 85
    invoke-static {p3}, Lgqi;->n(Landroid/content/Context;)Lj$/nio/file/Path;

    .line 86
    .line 87
    .line 88
    move-result-object p3

    .line 89
    sget-object v8, Lgvv;->a:Lomh;

    .line 90
    .line 91
    sget-object v8, Lgvr;->i:Lgvr;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 92
    .line 93
    :try_start_2
    new-array v9, v6, [Lj$/nio/file/attribute/FileAttribute;

    .line 94
    .line 95
    invoke-static {v7, v9}, Lacxe;->e(Lj$/nio/file/Path;[Lj$/nio/file/attribute/FileAttribute;)Lj$/nio/file/Path;

    .line 96
    .line 97
    .line 98
    move-result-object v7
    :try_end_2
    .catch Lgvs; {:try_start_2 .. :try_end_2} :catch_8
    .catch Ljava/util/concurrent/CancellationException; {:try_start_2 .. :try_end_2} :catch_7
    .catch Ljava/lang/InterruptedException; {:try_start_2 .. :try_end_2} :catch_6
    .catch Ljava/lang/Exception; {:try_start_2 .. :try_end_2} :catch_5
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 99
    :try_start_3
    new-instance v8, Lgvn;

    .line 100
    .line 101
    const/4 v9, 0x2

    .line 102
    invoke-direct {v8, v7, v9}, Lgvn;-><init>(Ljava/lang/Object;I)V

    .line 103
    .line 104
    .line 105
    invoke-virtual {v2, v8}, Lxnu;->c(Ljava/io/Closeable;)V

    .line 106
    .line 107
    .line 108
    const-string v8, "backup-image-file-database.db"

    .line 109
    .line 110
    invoke-interface {v7, v8}, Lj$/nio/file/Path;->resolve(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 111
    .line 112
    .line 113
    move-result-object v8

    .line 114
    invoke-static {v8, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    sget-object v9, Lgvr;->g:Lgvr;
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 118
    .line 119
    :try_start_4
    iput-object p1, v0, Lgvp;->h:Lgwo;

    .line 120
    .line 121
    iput-object p2, v0, Lgvp;->a:Ljava/lang/Object;

    .line 122
    .line 123
    iput-object v2, v0, Lgvp;->j:Lxnu;

    .line 124
    .line 125
    iput-object p3, v0, Lgvp;->b:Ljava/lang/Object;

    .line 126
    .line 127
    iput-object v8, v0, Lgvp;->c:Ljava/lang/Object;

    .line 128
    .line 129
    iput-object v9, v0, Lgvp;->i:Lgvr;

    .line 130
    .line 131
    iput-object v7, v0, Lgvp;->d:Ljava/lang/Object;

    .line 132
    .line 133
    iput v5, v0, Lgvp;->g:I

    .line 134
    .line 135
    invoke-virtual {p0, v2, p1, v8, v0}, Lgvq;->b(Lxnu;Lgwo;Lj$/nio/file/Path;Lacvx;)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object p0
    :try_end_4
    .catch Lgvs; {:try_start_4 .. :try_end_4} :catch_4
    .catch Ljava/util/concurrent/CancellationException; {:try_start_4 .. :try_end_4} :catch_3
    .catch Ljava/lang/InterruptedException; {:try_start_4 .. :try_end_4} :catch_2
    .catch Ljava/lang/Exception; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 139
    if-eq p0, v1, :cond_6

    .line 140
    .line 141
    move-object v1, p3

    .line 142
    move-object p0, v7

    .line 143
    move-object v7, p2

    .line 144
    move-object p2, v8

    .line 145
    :goto_1
    :try_start_5
    const-string p3, "backup-image-file-database.db.zip"

    .line 146
    .line 147
    invoke-interface {p0, p3}, Lj$/nio/file/Path;->resolve(Ljava/lang/String;)Lj$/nio/file/Path;

    .line 148
    .line 149
    .line 150
    move-result-object p3

    .line 151
    invoke-static {p3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    new-instance v0, Ljava/util/zip/ZipOutputStream;

    .line 155
    .line 156
    new-array v3, v6, [Lj$/nio/file/OpenOption;

    .line 157
    .line 158
    invoke-static {v3, v6}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v3

    .line 162
    check-cast v3, [Lj$/nio/file/OpenOption;

    .line 163
    .line 164
    invoke-static {p3, v3}, Lj$/nio/file/Files;->newOutputStream(Lj$/nio/file/Path;[Lj$/nio/file/OpenOption;)Ljava/io/OutputStream;

    .line 165
    .line 166
    .line 167
    move-result-object v3

    .line 168
    const-string v4, "newOutputStream(...)"

    .line 169
    .line 170
    invoke-static {v3, v4}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 171
    .line 172
    .line 173
    instance-of v4, v3, Ljava/io/BufferedOutputStream;

    .line 174
    .line 175
    if-eqz v4, :cond_3

    .line 176
    .line 177
    check-cast v3, Ljava/io/BufferedOutputStream;

    .line 178
    .line 179
    goto :goto_2

    .line 180
    :cond_3
    new-instance v4, Ljava/io/BufferedOutputStream;

    .line 181
    .line 182
    const/16 v8, 0x2000

    .line 183
    .line 184
    invoke-direct {v4, v3, v8}, Ljava/io/BufferedOutputStream;-><init>(Ljava/io/OutputStream;I)V

    .line 185
    .line 186
    .line 187
    move-object v3, v4

    .line 188
    :goto_2
    invoke-direct {v0, v3}, Ljava/util/zip/ZipOutputStream;-><init>(Ljava/io/OutputStream;)V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 189
    .line 190
    .line 191
    const/16 v3, 0x9

    .line 192
    .line 193
    :try_start_6
    invoke-virtual {v0, v3}, Ljava/util/zip/ZipOutputStream;->setLevel(I)V

    .line 194
    .line 195
    .line 196
    invoke-static {v0, p2, p0}, Lgqi;->p(Ljava/util/zip/ZipOutputStream;Lj$/nio/file/Path;Lj$/nio/file/Path;)V

    .line 197
    .line 198
    .line 199
    invoke-virtual {p1}, Lgwo;->a()Ladah;

    .line 200
    .line 201
    .line 202
    move-result-object p0

    .line 203
    invoke-interface {p0}, Ladah;->a()Ljava/util/Iterator;

    .line 204
    .line 205
    .line 206
    move-result-object p0

    .line 207
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 208
    .line 209
    .line 210
    move-result p1

    .line 211
    if-eqz p1, :cond_5

    .line 212
    .line 213
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 214
    .line 215
    .line 216
    move-result-object p1

    .line 217
    check-cast p1, Lgvl;

    .line 218
    .line 219
    iget-object p1, p1, Lgvl;->c:Lj$/nio/file/Path;

    .line 220
    .line 221
    new-array p2, v6, [Lj$/nio/file/LinkOption;

    .line 222
    .line 223
    invoke-static {p2, v6}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 224
    .line 225
    .line 226
    move-result-object p2

    .line 227
    check-cast p2, [Lj$/nio/file/LinkOption;

    .line 228
    .line 229
    invoke-static {p1, p2}, Lj$/nio/file/Files;->exists(Lj$/nio/file/Path;[Lj$/nio/file/LinkOption;)Z

    .line 230
    .line 231
    .line 232
    move-result p2

    .line 233
    if-eqz p2, :cond_4

    .line 234
    .line 235
    invoke-static {v0, p1, v1}, Lgqi;->p(Ljava/util/zip/ZipOutputStream;Lj$/nio/file/Path;Lj$/nio/file/Path;)V

    .line 236
    .line 237
    .line 238
    goto :goto_3

    .line 239
    :cond_4
    new-instance p0, Lgvs;

    .line 240
    .line 241
    sget-object p2, Lgvr;->h:Lgvr;

    .line 242
    .line 243
    new-instance p3, Lacxc;

    .line 244
    .line 245
    invoke-interface {p1}, Lj$/nio/file/Path;->toFile()Ljava/io/File;

    .line 246
    .line 247
    .line 248
    move-result-object p1

    .line 249
    const-string v1, "toFile(...)"

    .line 250
    .line 251
    invoke-static {p1, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 252
    .line 253
    .line 254
    invoke-direct {p3, p1}, Lacxc;-><init>(Ljava/io/File;)V

    .line 255
    .line 256
    .line 257
    invoke-direct {p0, p2, p3}, Lgvs;-><init>(Lgvr;Ljava/lang/Throwable;)V

    .line 258
    .line 259
    .line 260
    throw p0
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_0

    .line 261
    :cond_5
    const/4 p0, 0x0

    .line 262
    :try_start_7
    invoke-static {v0, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 263
    .line 264
    .line 265
    new-array p1, v6, [Lj$/nio/file/attribute/FileAttribute;

    .line 266
    .line 267
    invoke-static {v7, p1}, Lacxe;->d(Lj$/nio/file/Path;[Lj$/nio/file/attribute/FileAttribute;)V

    .line 268
    .line 269
    .line 270
    new-array p1, v5, [Lj$/nio/file/CopyOption;

    .line 271
    .line 272
    sget-object p2, Lj$/nio/file/StandardCopyOption;->REPLACE_EXISTING:Lj$/nio/file/StandardCopyOption;

    .line 273
    .line 274
    aput-object p2, p1, v6

    .line 275
    .line 276
    invoke-static {p1, v5}, Ljava/util/Arrays;->copyOf([Ljava/lang/Object;I)[Ljava/lang/Object;

    .line 277
    .line 278
    .line 279
    move-result-object p1

    .line 280
    check-cast p1, [Lj$/nio/file/CopyOption;

    .line 281
    .line 282
    invoke-static {p3, v7, p1}, Lj$/nio/file/Files;->move(Lj$/nio/file/Path;Lj$/nio/file/Path;[Lj$/nio/file/CopyOption;)Lj$/nio/file/Path;

    .line 283
    .line 284
    .line 285
    move-result-object p1

    .line 286
    const-string p2, "move(...)"

    .line 287
    .line 288
    invoke-static {p1, p2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 289
    .line 290
    .line 291
    invoke-static {v2, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 292
    .line 293
    .line 294
    sget-object v1, Lactx;->a:Lactx;

    .line 295
    .line 296
    goto :goto_4

    .line 297
    :catchall_0
    move-exception p0

    .line 298
    :try_start_8
    throw p0
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_1

    .line 299
    :catchall_1
    move-exception p1

    .line 300
    :try_start_9
    invoke-static {v0, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 301
    .line 302
    .line 303
    throw p1

    .line 304
    :cond_6
    :goto_4
    return-object v1

    .line 305
    :catch_1
    move-exception p0

    .line 306
    move-object p1, v9

    .line 307
    :goto_5
    new-instance p2, Lgvs;

    .line 308
    .line 309
    invoke-direct {p2, p1, p0}, Lgvs;-><init>(Lgvr;Ljava/lang/Throwable;)V

    .line 310
    .line 311
    .line 312
    throw p2

    .line 313
    :catch_2
    move-exception p0

    .line 314
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 315
    .line 316
    .line 317
    move-result-object p1

    .line 318
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 319
    .line 320
    .line 321
    invoke-static {v3, p0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    throw p0

    .line 326
    :catch_3
    move-exception p0

    .line 327
    throw p0

    .line 328
    :catch_4
    move-exception p0

    .line 329
    throw p0

    .line 330
    :catch_5
    move-exception p0

    .line 331
    new-instance p1, Lgvs;

    .line 332
    .line 333
    invoke-direct {p1, v8, p0}, Lgvs;-><init>(Lgvr;Ljava/lang/Throwable;)V

    .line 334
    .line 335
    .line 336
    throw p1

    .line 337
    :catch_6
    move-exception p0

    .line 338
    invoke-static {}, Ljava/lang/Thread;->currentThread()Ljava/lang/Thread;

    .line 339
    .line 340
    .line 341
    move-result-object p1

    .line 342
    invoke-virtual {p1}, Ljava/lang/Thread;->interrupt()V

    .line 343
    .line 344
    .line 345
    invoke-static {v3, p0}, Lzyt;->c(Ljava/lang/String;Ljava/lang/Throwable;)Ljava/util/concurrent/CancellationException;

    .line 346
    .line 347
    .line 348
    move-result-object p0

    .line 349
    throw p0

    .line 350
    :catch_7
    move-exception p0

    .line 351
    throw p0

    .line 352
    :catch_8
    move-exception p0

    .line 353
    throw p0
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 354
    :catchall_2
    move-exception p0

    .line 355
    :try_start_a
    throw p0
    :try_end_a
    .catchall {:try_start_a .. :try_end_a} :catchall_3

    .line 356
    :catchall_3
    move-exception p1

    .line 357
    invoke-static {v2, p0}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 358
    .line 359
    .line 360
    throw p1
.end method
