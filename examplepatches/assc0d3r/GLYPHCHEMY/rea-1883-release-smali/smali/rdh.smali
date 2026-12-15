.class public final Lrdh;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lrdf;


# static fields
.field public static final a:Lxhg;

.field private static final g:Lxaf;


# instance fields
.field public final b:Lwze;

.field public final c:Landroid/database/sqlite/SQLiteDatabase;

.field public final d:Ljava/io/File;

.field public final e:Ljava/io/File;

.field public volatile f:J

.field private final h:Lrda;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrdh;->a:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lxev;

    .line 10
    .line 11
    const-string v1, "android_metadata"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lrdh;->g:Lxaf;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lrda;Lmph;Landroid/database/sqlite/SQLiteDatabase;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p2

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    const-wide/16 v2, -0x1

    .line 9
    .line 10
    iput-wide v2, v0, Lrdh;->f:J

    .line 11
    .line 12
    move-object/from16 v5, p4

    .line 13
    .line 14
    iput-object v5, v0, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 15
    .line 16
    iput-object v1, v0, Lrdh;->h:Lrda;

    .line 17
    .line 18
    new-instance v2, Ljava/io/File;

    .line 19
    .line 20
    invoke-virtual {v5}, Landroid/database/sqlite/SQLiteDatabase;->getPath()Ljava/lang/String;

    .line 21
    .line 22
    .line 23
    move-result-object v3

    .line 24
    invoke-direct {v2, v3}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 25
    .line 26
    .line 27
    iput-object v2, v0, Lrdh;->d:Ljava/io/File;

    .line 28
    .line 29
    new-instance v10, Ljava/io/File;

    .line 30
    .line 31
    new-instance v2, Ljava/io/File;

    .line 32
    .line 33
    invoke-virtual/range {p1 .. p1}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 34
    .line 35
    .line 36
    move-result-object v3

    .line 37
    const-string v4, "protoxdb"

    .line 38
    .line 39
    invoke-direct {v2, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 40
    .line 41
    .line 42
    iget-object v3, v1, Lrda;->a:Ljava/lang/String;

    .line 43
    .line 44
    const-string v4, ".db"

    .line 45
    .line 46
    invoke-virtual {v3, v4}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 47
    .line 48
    .line 49
    move-result v4

    .line 50
    const/4 v6, 0x0

    .line 51
    if-eqz v4, :cond_0

    .line 52
    .line 53
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 54
    .line 55
    .line 56
    move-result v4

    .line 57
    const/4 v7, 0x3

    .line 58
    if-le v4, v7, :cond_0

    .line 59
    .line 60
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    add-int/lit8 v4, v4, -0x3

    .line 65
    .line 66
    invoke-virtual {v3, v6, v4}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 67
    .line 68
    .line 69
    move-result-object v3

    .line 70
    :cond_0
    invoke-direct {v10, v2, v3}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    iput-object v10, v0, Lrdh;->e:Ljava/io/File;

    .line 74
    .line 75
    new-instance v11, Lwza;

    .line 76
    .line 77
    const/4 v2, 0x4

    .line 78
    invoke-direct {v11, v2}, Lwza;-><init>(I)V

    .line 79
    .line 80
    .line 81
    iget-object v12, v1, Lrda;->b:Lwyx;

    .line 82
    .line 83
    move-object v2, v12

    .line 84
    check-cast v2, Lxed;

    .line 85
    .line 86
    iget v13, v2, Lxed;->d:I

    .line 87
    .line 88
    move v14, v6

    .line 89
    :goto_0
    if-ge v14, v13, :cond_1

    .line 90
    .line 91
    invoke-interface {v12, v14}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 92
    .line 93
    .line 94
    move-result-object v2

    .line 95
    move-object v3, v2

    .line 96
    check-cast v3, Lrdm;

    .line 97
    .line 98
    iget-object v2, v3, Lrdm;->a:Lrdg;

    .line 99
    .line 100
    invoke-interface {v2}, Lrdg;->d()Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object v15

    .line 104
    new-instance v2, Lrdn;

    .line 105
    .line 106
    iget-object v6, v1, Lrda;->c:Lwze;

    .line 107
    .line 108
    iget-object v7, v1, Lrda;->d:Lxaf;

    .line 109
    .line 110
    iget-boolean v8, v3, Lrdm;->c:Z

    .line 111
    .line 112
    new-instance v9, Ljava/io/File;

    .line 113
    .line 114
    invoke-direct {v9, v10, v15}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 115
    .line 116
    .line 117
    move-object/from16 v4, p3

    .line 118
    .line 119
    invoke-direct/range {v2 .. v9}, Lrdn;-><init>(Lrdm;Lmph;Landroid/database/sqlite/SQLiteDatabase;Lwze;Lxaf;ZLjava/io/File;)V

    .line 120
    .line 121
    .line 122
    invoke-virtual {v11, v15, v2}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 123
    .line 124
    .line 125
    add-int/lit8 v14, v14, 0x1

    .line 126
    .line 127
    move-object/from16 v5, p4

    .line 128
    .line 129
    goto :goto_0

    .line 130
    :cond_1
    const/4 v1, 0x1

    .line 131
    invoke-virtual {v11, v1}, Lwza;->f(Z)Lwze;

    .line 132
    .line 133
    .line 134
    move-result-object v1

    .line 135
    iput-object v1, v0, Lrdh;->b:Lwze;

    .line 136
    .line 137
    return-void
.end method

.method public static f(Ljava/io/File;)J
    .locals 5

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    invoke-virtual {p0}, Ljava/io/File;->exists()Z

    .line 6
    .line 7
    .line 8
    move-result v2

    .line 9
    if-eqz v2, :cond_1

    .line 10
    .line 11
    invoke-virtual {p0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    if-eqz p0, :cond_1

    .line 16
    .line 17
    const/4 v2, 0x0

    .line 18
    :goto_0
    array-length v3, p0

    .line 19
    if-ge v2, v3, :cond_1

    .line 20
    .line 21
    aget-object v3, p0, v2

    .line 22
    .line 23
    invoke-virtual {v3}, Ljava/io/File;->isDirectory()Z

    .line 24
    .line 25
    .line 26
    move-result v4

    .line 27
    if-eqz v4, :cond_0

    .line 28
    .line 29
    invoke-static {v3}, Lrdh;->f(Ljava/io/File;)J

    .line 30
    .line 31
    .line 32
    move-result-wide v3

    .line 33
    goto :goto_1

    .line 34
    :cond_0
    invoke-virtual {v3}, Ljava/io/File;->length()J

    .line 35
    .line 36
    .line 37
    move-result-wide v3

    .line 38
    :goto_1
    add-long/2addr v0, v3

    .line 39
    add-int/lit8 v2, v2, 0x1

    .line 40
    .line 41
    goto :goto_0

    .line 42
    :cond_1
    return-wide v0
.end method

.method private final h(Z)V
    .locals 7

    .line 1
    iget-object p0, p0, Lrdh;->b:Lwze;

    .line 2
    .line 3
    invoke-virtual {p0}, Lwze;->d()Lwyn;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lwyx;

    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    invoke-virtual {p0, v0}, Lwyx;->E(I)Lxfp;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-eqz v0, :cond_0

    .line 19
    .line 20
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lrdn;

    .line 25
    .line 26
    :try_start_0
    invoke-virtual {v0, p1}, Lrdn;->l(Z)V
    :try_end_0
    .catch Ljava/lang/RuntimeException; {:try_start_0 .. :try_end_0} :catch_0

    .line 27
    .line 28
    .line 29
    goto :goto_1

    .line 30
    :catch_0
    move-exception v0

    .line 31
    move-object v6, v0

    .line 32
    sget-object v0, Lrdh;->a:Lxhg;

    .line 33
    .line 34
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    const/16 v4, 0x172

    .line 39
    .line 40
    const-string v5, "ProtoxDb.java"

    .line 41
    .line 42
    const-string v1, "Failed to sweep orphaned files."

    .line 43
    .line 44
    const-string v2, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 45
    .line 46
    const-string v3, "sweepPendingOrphanFiles"

    .line 47
    .line 48
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 49
    .line 50
    .line 51
    :goto_1
    goto :goto_0

    .line 52
    :cond_0
    return-void
.end method

.method private final i()V
    .locals 9

    .line 1
    iget-object p0, p0, Lrdh;->e:Ljava/io/File;

    .line 2
    .line 3
    new-instance v0, Ljava/io/File;

    .line 4
    .line 5
    const-string v1, "_tmp"

    .line 6
    .line 7
    invoke-direct {v0, p0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    if-eqz p0, :cond_1

    .line 15
    .line 16
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    const-wide/32 v1, 0x1b7740

    .line 21
    .line 22
    .line 23
    invoke-virtual {v0, v1, v2}, Lj$/time/Instant;->minusMillis(J)Lj$/time/Instant;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 28
    .line 29
    .line 30
    move-result-wide v0

    .line 31
    const/4 v2, 0x0

    .line 32
    :goto_0
    array-length v3, p0

    .line 33
    if-ge v2, v3, :cond_1

    .line 34
    .line 35
    aget-object v3, p0, v2

    .line 36
    .line 37
    invoke-virtual {v3}, Ljava/io/File;->isFile()Z

    .line 38
    .line 39
    .line 40
    move-result v4

    .line 41
    if-eqz v4, :cond_0

    .line 42
    .line 43
    invoke-virtual {v3}, Ljava/io/File;->lastModified()J

    .line 44
    .line 45
    .line 46
    move-result-wide v4

    .line 47
    cmp-long v4, v4, v0

    .line 48
    .line 49
    if-gez v4, :cond_0

    .line 50
    .line 51
    invoke-virtual {v3}, Ljava/io/File;->delete()Z

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    if-nez v4, :cond_0

    .line 56
    .line 57
    sget-object v4, Lrdh;->a:Lxhg;

    .line 58
    .line 59
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v4

    .line 63
    check-cast v4, Lxhd;

    .line 64
    .line 65
    const/16 v5, 0x191

    .line 66
    .line 67
    const-string v6, "ProtoxDb.java"

    .line 68
    .line 69
    const-string v7, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 70
    .line 71
    const-string v8, "sweepStaleTempFiles"

    .line 72
    .line 73
    invoke-interface {v4, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 74
    .line 75
    .line 76
    move-result-object v4

    .line 77
    check-cast v4, Lxhd;

    .line 78
    .line 79
    const-string v5, "Failed to delete stale temp file: %s"

    .line 80
    .line 81
    invoke-interface {v4, v5, v3}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 82
    .line 83
    .line 84
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 85
    .line 86
    goto :goto_0

    .line 87
    :cond_1
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/String;Lrea;)Lrdc;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b(Ljava/lang/String;)Lwze;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final declared-synchronized c(Ljava/util/Collection;)V
    .locals 27

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    invoke-interface/range {p1 .. p1}, Ljava/util/Collection;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_6

    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    monitor-exit p0

    .line 11
    return-void

    .line 12
    :cond_0
    :try_start_1
    new-instance v2, Ljava/util/HashSet;

    .line 13
    .line 14
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 15
    .line 16
    .line 17
    iget-object v0, v1, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 18
    .line 19
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->beginTransaction()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_6

    .line 20
    .line 21
    .line 22
    const/4 v5, 0x0

    .line 23
    :try_start_2
    invoke-interface/range {p1 .. p1}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 24
    .line 25
    .line 26
    move-result-object v6

    .line 27
    :goto_0
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    const-wide/16 v7, 0x0

    .line 32
    .line 33
    if-eqz v0, :cond_13

    .line 34
    .line 35
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    move-object v9, v0

    .line 40
    check-cast v9, Lrcu;

    .line 41
    .line 42
    iget-object v0, v1, Lrdh;->b:Lwze;

    .line 43
    .line 44
    iget-object v10, v9, Lrcu;->a:Ljava/lang/String;

    .line 45
    .line 46
    invoke-virtual {v0, v10}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    move-object v11, v0

    .line 51
    check-cast v11, Lrdn;

    .line 52
    .line 53
    if-eqz v11, :cond_12

    .line 54
    .line 55
    const-string v12, "TableSchema.java"

    .line 56
    .line 57
    iget-object v0, v11, Lrdn;->c:Ljava/lang/String;

    .line 58
    .line 59
    invoke-virtual {v10, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result v10

    .line 63
    if-nez v10, :cond_1

    .line 64
    .line 65
    sget-object v7, Lrdn;->a:Lxhg;

    .line 66
    .line 67
    sget-object v8, Lood;->a:Lood;

    .line 68
    .line 69
    invoke-virtual {v7, v8}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 70
    .line 71
    .line 72
    move-result-object v7

    .line 73
    const-string v8, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 74
    .line 75
    const-string v10, "addDataItem"

    .line 76
    .line 77
    const/16 v13, 0xe2

    .line 78
    .line 79
    invoke-interface {v7, v8, v10, v13, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 80
    .line 81
    .line 82
    move-result-object v7

    .line 83
    check-cast v7, Lxhd;

    .line 84
    .line 85
    const-string v8, "Table name mismatch. this table name: %s, data item table name: %s"

    .line 86
    .line 87
    iget-object v10, v9, Lrcu;->a:Ljava/lang/String;

    .line 88
    .line 89
    invoke-interface {v7, v8, v0, v10}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 90
    .line 91
    .line 92
    iget-object v0, v9, Lrcu;->e:Ljava/io/File;

    .line 93
    .line 94
    invoke-static {v0}, Lrdn;->h(Ljava/io/File;)V

    .line 95
    .line 96
    .line 97
    goto/16 :goto_1

    .line 98
    .line 99
    :cond_1
    iget-object v10, v9, Lrcu;->f:Ljava/lang/String;

    .line 100
    .line 101
    invoke-static {v10}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 102
    .line 103
    .line 104
    move-result v10

    .line 105
    if-eqz v10, :cond_11

    .line 106
    .line 107
    iget-object v10, v9, Lrcu;->b:Lrdp;

    .line 108
    .line 109
    const-string v13, "_file_id_"

    .line 110
    .line 111
    sget-object v14, Laayc;->g:Laayc;

    .line 112
    .line 113
    invoke-virtual {v10, v13, v14}, Lrdp;->c(Ljava/lang/String;Laayc;)Z

    .line 114
    .line 115
    .line 116
    move-result v13

    .line 117
    if-nez v13, :cond_11

    .line 118
    .line 119
    const-string v13, "_file_size_"

    .line 120
    .line 121
    sget-object v14, Laayc;->c:Laayc;

    .line 122
    .line 123
    invoke-virtual {v10, v13, v14}, Lrdp;->c(Ljava/lang/String;Laayc;)Z

    .line 124
    .line 125
    .line 126
    move-result v10

    .line 127
    if-nez v10, :cond_11

    .line 128
    .line 129
    iget-object v10, v9, Lrcu;->e:Ljava/io/File;

    .line 130
    .line 131
    const/4 v13, 0x0

    .line 132
    if-eqz v10, :cond_4

    .line 133
    .line 134
    iget-object v7, v11, Lrdn;->d:Lrdm;

    .line 135
    .line 136
    iget-boolean v7, v7, Lrdm;->g:Z

    .line 137
    .line 138
    if-nez v7, :cond_2

    .line 139
    .line 140
    invoke-static {v10}, Lrdn;->h(Ljava/io/File;)V

    .line 141
    .line 142
    .line 143
    sget-object v7, Lrdn;->a:Lxhg;

    .line 144
    .line 145
    invoke-virtual {v7}, Lxgw;->c()Lxhu;

    .line 146
    .line 147
    .line 148
    move-result-object v7

    .line 149
    check-cast v7, Lxhd;

    .line 150
    .line 151
    const-string v8, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 152
    .line 153
    const-string v9, "addDataItem"

    .line 154
    .line 155
    const/16 v10, 0x106

    .line 156
    .line 157
    invoke-interface {v7, v8, v9, v10, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 158
    .line 159
    .line 160
    move-result-object v7

    .line 161
    check-cast v7, Lxhd;

    .line 162
    .line 163
    const-string v8, "Table %s does not have file storage enabled; skipping addDataItem."

    .line 164
    .line 165
    invoke-interface {v7, v8, v0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 166
    .line 167
    .line 168
    goto :goto_1

    .line 169
    :cond_2
    invoke-virtual {v10}, Ljava/io/File;->exists()Z

    .line 170
    .line 171
    .line 172
    move-result v0

    .line 173
    if-eqz v0, :cond_3

    .line 174
    .line 175
    invoke-virtual {v10}, Ljava/io/File;->isFile()Z

    .line 176
    .line 177
    .line 178
    move-result v0

    .line 179
    if-eqz v0, :cond_3

    .line 180
    .line 181
    invoke-static {}, Ljava/util/UUID;->randomUUID()Ljava/util/UUID;

    .line 182
    .line 183
    .line 184
    move-result-object v0

    .line 185
    invoke-virtual {v0}, Ljava/util/UUID;->toString()Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object v0

    .line 189
    invoke-virtual {v10}, Ljava/io/File;->length()J

    .line 190
    .line 191
    .line 192
    move-result-wide v7

    .line 193
    new-instance v14, Ljava/io/File;

    .line 194
    .line 195
    iget-object v15, v11, Lrdn;->f:Ljava/io/File;

    .line 196
    .line 197
    invoke-direct {v14, v15, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 198
    .line 199
    .line 200
    move-wide/from16 v16, v7

    .line 201
    .line 202
    move-object v8, v14

    .line 203
    move-wide/from16 v14, v16

    .line 204
    .line 205
    move-object v7, v0

    .line 206
    goto :goto_2

    .line 207
    :cond_3
    sget-object v0, Lrdn;->a:Lxhg;

    .line 208
    .line 209
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    check-cast v0, Lxhd;

    .line 214
    .line 215
    const-string v7, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 216
    .line 217
    const-string v8, "addDataItem"

    .line 218
    .line 219
    const/16 v9, 0x10b

    .line 220
    .line 221
    invoke-interface {v0, v7, v8, v9, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 222
    .line 223
    .line 224
    move-result-object v0

    .line 225
    check-cast v0, Lxhd;

    .line 226
    .line 227
    const-string v7, "Temp file does not exist: %s"

    .line 228
    .line 229
    invoke-interface {v0, v7, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 230
    .line 231
    .line 232
    invoke-static {v10}, Lrdn;->h(Ljava/io/File;)V

    .line 233
    .line 234
    .line 235
    :goto_1
    move-object/from16 p1, v6

    .line 236
    .line 237
    goto/16 :goto_a

    .line 238
    .line 239
    :cond_4
    move-wide v14, v7

    .line 240
    move-object v7, v13

    .line 241
    move-object v8, v7

    .line 242
    :goto_2
    const-wide/16 v16, -0x1

    .line 243
    .line 244
    new-instance v3, Landroid/content/ContentValues;

    .line 245
    .line 246
    invoke-direct {v3}, Landroid/content/ContentValues;-><init>()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_5

    .line 247
    .line 248
    .line 249
    :try_start_3
    const-string v23, "TableSchema.java"

    .line 250
    .line 251
    iget-object v0, v9, Lrcu;->c:Laayi;

    .line 252
    .line 253
    if-nez v0, :cond_5

    .line 254
    .line 255
    iget-object v4, v9, Lrcu;->d:[B

    .line 256
    .line 257
    if-nez v4, :cond_5

    .line 258
    .line 259
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 260
    .line 261
    const-string v2, "message and protoBytes should not be null at the same time."

    .line 262
    .line 263
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 264
    .line 265
    .line 266
    throw v0

    .line 267
    :cond_5
    iget-object v4, v11, Lrdn;->g:Lwze;

    .line 268
    .line 269
    invoke-virtual {v4}, Lwze;->isEmpty()Z

    .line 270
    .line 271
    .line 272
    move-result v4

    .line 273
    if-nez v4, :cond_8

    .line 274
    .line 275
    iget-object v4, v9, Lrcu;->d:[B

    .line 276
    .line 277
    if-eqz v0, :cond_6

    .line 278
    .line 279
    iget-object v4, v11, Lrdn;->d:Lrdm;

    .line 280
    .line 281
    iget-object v4, v4, Lrdm;->a:Lrdg;

    .line 282
    .line 283
    invoke-interface {v4}, Lrdg;->a()Lrde;

    .line 284
    .line 285
    .line 286
    move-result-object v4

    .line 287
    invoke-interface {v4, v0}, Lrde;->b(Laayi;)Lrdd;

    .line 288
    .line 289
    .line 290
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_4

    .line 291
    goto :goto_3

    .line 292
    :cond_6
    if-eqz v4, :cond_7

    .line 293
    .line 294
    :try_start_4
    iget-object v0, v11, Lrdn;->d:Lrdm;

    .line 295
    .line 296
    iget-object v0, v0, Lrdm;->a:Lrdg;

    .line 297
    .line 298
    invoke-interface {v0}, Lrdg;->a()Lrde;

    .line 299
    .line 300
    .line 301
    move-result-object v0

    .line 302
    invoke-interface {v0, v4}, Lrde;->a([B)Lrdd;

    .line 303
    .line 304
    .line 305
    move-result-object v0
    :try_end_4
    .catch Laaya; {:try_start_4 .. :try_end_4} :catch_0
    .catchall {:try_start_4 .. :try_end_4} :catchall_4

    .line 306
    goto :goto_3

    .line 307
    :catch_0
    move-exception v0

    .line 308
    move-object/from16 v24, v0

    .line 309
    .line 310
    :try_start_5
    sget-object v0, Lrdn;->a:Lxhg;

    .line 311
    .line 312
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 313
    .line 314
    .line 315
    move-result-object v18

    .line 316
    const-string v20, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 317
    .line 318
    const-string v21, "extractFieldsFromProto"

    .line 319
    .line 320
    const-string v19, "Failed to create proto adapter from byte array"

    .line 321
    .line 322
    const/16 v22, 0x394

    .line 323
    .line 324
    invoke-static/range {v18 .. v24}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 325
    .line 326
    .line 327
    :cond_7
    move-object v0, v13

    .line 328
    :goto_3
    if-eqz v0, :cond_8

    .line 329
    .line 330
    iget-object v4, v11, Lrdn;->g:Lwze;

    .line 331
    .line 332
    invoke-static {v3, v4, v0, v5}, Lrdn;->i(Landroid/content/ContentValues;Ljava/util/Map;Lrdv;Z)V

    .line 333
    .line 334
    .line 335
    :cond_8
    iget-object v0, v9, Lrcu;->d:[B

    .line 336
    .line 337
    if-nez v0, :cond_9

    .line 338
    .line 339
    iget-object v0, v9, Lrcu;->c:Laayi;

    .line 340
    .line 341
    if-eqz v0, :cond_a

    .line 342
    .line 343
    invoke-interface {v0}, Laayi;->j()[B

    .line 344
    .line 345
    .line 346
    move-result-object v0

    .line 347
    :cond_9
    const-string v4, "_blob_"

    .line 348
    .line 349
    invoke-virtual {v3, v4, v0}, Landroid/content/ContentValues;->put(Ljava/lang/String;[B)V

    .line 350
    .line 351
    .line 352
    const-string v4, "_hash_"

    .line 353
    .line 354
    invoke-static {v0}, Ljava/util/Arrays;->hashCode([B)I

    .line 355
    .line 356
    .line 357
    move-result v0

    .line 358
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 359
    .line 360
    .line 361
    move-result-object v0

    .line 362
    invoke-virtual {v3, v4, v0}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Integer;)V

    .line 363
    .line 364
    .line 365
    :cond_a
    if-eqz v7, :cond_b

    .line 366
    .line 367
    const-string v0, "_file_id_"

    .line 368
    .line 369
    invoke-virtual {v3, v0, v7}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/String;)V

    .line 370
    .line 371
    .line 372
    const-string v0, "_file_size_"

    .line 373
    .line 374
    invoke-static {v14, v15}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 375
    .line 376
    .line 377
    move-result-object v4

    .line 378
    invoke-virtual {v3, v0, v4}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Long;)V

    .line 379
    .line 380
    .line 381
    :cond_b
    iget-object v0, v11, Lrdn;->h:Lwze;

    .line 382
    .line 383
    iget-object v4, v9, Lrcu;->b:Lrdp;

    .line 384
    .line 385
    invoke-static {v3, v0, v4, v5}, Lrdn;->i(Landroid/content/ContentValues;Ljava/util/Map;Lrdv;Z)V

    .line 386
    .line 387
    .line 388
    iget-object v0, v11, Lrdn;->d:Lrdm;

    .line 389
    .line 390
    iget-object v7, v0, Lrdm;->b:Lwze;

    .line 391
    .line 392
    const/4 v9, 0x1

    .line 393
    invoke-static {v3, v7, v4, v9}, Lrdn;->i(Landroid/content/ContentValues;Ljava/util/Map;Lrdv;Z)V

    .line 394
    .line 395
    .line 396
    const-string v7, "_timestamp_"

    .line 397
    .line 398
    const-string v14, "_timestamp_"

    .line 399
    .line 400
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 401
    .line 402
    .line 403
    move-result-object v15

    .line 404
    move-object/from16 p1, v6

    .line 405
    .line 406
    invoke-virtual {v15}, Lj$/time/Instant;->toEpochMilli()J

    .line 407
    .line 408
    .line 409
    move-result-wide v5

    .line 410
    invoke-virtual {v4, v14, v5, v6}, Lrdp;->a(Ljava/lang/String;J)J

    .line 411
    .line 412
    .line 413
    move-result-wide v4

    .line 414
    invoke-static {v4, v5}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 415
    .line 416
    .line 417
    move-result-object v4

    .line 418
    invoke-virtual {v3, v7, v4}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Long;)V

    .line 419
    .line 420
    .line 421
    iget-object v4, v11, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 422
    .line 423
    iget-object v5, v11, Lrdn;->c:Ljava/lang/String;

    .line 424
    .line 425
    iget-object v0, v0, Lrdm;->e:Lrdl;

    .line 426
    .line 427
    sget-object v6, Lrcy;->a:Lwrg;

    .line 428
    .line 429
    if-eqz v0, :cond_c

    .line 430
    .line 431
    invoke-virtual {v0}, Lrdl;->ordinal()I

    .line 432
    .line 433
    .line 434
    move-result v0

    .line 435
    if-eqz v0, :cond_e

    .line 436
    .line 437
    if-eq v0, v9, :cond_d

    .line 438
    .line 439
    :cond_c
    const/4 v0, 0x0

    .line 440
    goto :goto_4

    .line 441
    :cond_d
    const/4 v0, 0x5

    .line 442
    goto :goto_4

    .line 443
    :cond_e
    const/4 v0, 0x4

    .line 444
    :goto_4
    invoke-virtual {v4, v5, v13, v3, v0}, Landroid/database/sqlite/SQLiteDatabase;->insertWithOnConflict(Ljava/lang/String;Ljava/lang/String;Landroid/content/ContentValues;I)J

    .line 445
    .line 446
    .line 447
    move-result-wide v3

    .line 448
    cmp-long v0, v3, v16

    .line 449
    .line 450
    if-eqz v0, :cond_10

    .line 451
    .line 452
    if-eqz v10, :cond_10

    .line 453
    .line 454
    const-string v25, "TableSchema.java"
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_4

    .line 455
    .line 456
    :try_start_6
    invoke-virtual {v10, v8}, Ljava/io/File;->renameTo(Ljava/io/File;)Z

    .line 457
    .line 458
    .line 459
    move-result v0

    .line 460
    if-nez v0, :cond_f

    .line 461
    .line 462
    new-instance v5, Ljava/io/FileInputStream;

    .line 463
    .line 464
    invoke-direct {v5, v10}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_2
    .catchall {:try_start_6 .. :try_end_6} :catchall_4

    .line 465
    .line 466
    .line 467
    :try_start_7
    new-instance v6, Ljava/io/FileOutputStream;

    .line 468
    .line 469
    invoke-direct {v6, v8}, Ljava/io/FileOutputStream;-><init>(Ljava/io/File;)V
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 470
    .line 471
    .line 472
    :try_start_8
    invoke-static {v5, v6}, Lxns;->b(Ljava/io/InputStream;Ljava/io/OutputStream;)J
    :try_end_8
    .catchall {:try_start_8 .. :try_end_8} :catchall_0

    .line 473
    .line 474
    .line 475
    :try_start_9
    invoke-virtual {v6}, Ljava/io/FileOutputStream;->close()V
    :try_end_9
    .catchall {:try_start_9 .. :try_end_9} :catchall_2

    .line 476
    .line 477
    .line 478
    :try_start_a
    invoke-virtual {v5}, Ljava/io/FileInputStream;->close()V
    :try_end_a
    .catch Ljava/io/IOException; {:try_start_a .. :try_end_a} :catch_2
    .catchall {:try_start_a .. :try_end_a} :catchall_4

    .line 479
    .line 480
    .line 481
    goto :goto_7

    .line 482
    :catchall_0
    move-exception v0

    .line 483
    move-object v7, v0

    .line 484
    :try_start_b
    invoke-virtual {v6}, Ljava/io/FileOutputStream;->close()V
    :try_end_b
    .catchall {:try_start_b .. :try_end_b} :catchall_1

    .line 485
    .line 486
    .line 487
    goto :goto_5

    .line 488
    :catchall_1
    move-exception v0

    .line 489
    :try_start_c
    invoke-virtual {v7, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 490
    .line 491
    .line 492
    :goto_5
    throw v7
    :try_end_c
    .catchall {:try_start_c .. :try_end_c} :catchall_2

    .line 493
    :catchall_2
    move-exception v0

    .line 494
    move-object v6, v0

    .line 495
    :try_start_d
    invoke-virtual {v5}, Ljava/io/FileInputStream;->close()V
    :try_end_d
    .catchall {:try_start_d .. :try_end_d} :catchall_3

    .line 496
    .line 497
    .line 498
    goto :goto_6

    .line 499
    :catchall_3
    move-exception v0

    .line 500
    :try_start_e
    invoke-virtual {v6, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 501
    .line 502
    .line 503
    :goto_6
    throw v6
    :try_end_e
    .catch Ljava/io/IOException; {:try_start_e .. :try_end_e} :catch_2
    .catchall {:try_start_e .. :try_end_e} :catchall_4

    .line 504
    :cond_f
    :goto_7
    :try_start_f
    invoke-static {v8}, Lj$/io/FileRetargetClass;->toPath(Ljava/io/File;)Lj$/nio/file/Path;

    .line 505
    .line 506
    .line 507
    move-result-object v0

    .line 508
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 509
    .line 510
    .line 511
    move-result-object v3

    .line 512
    invoke-virtual {v3}, Lj$/time/Instant;->toEpochMilli()J

    .line 513
    .line 514
    .line 515
    move-result-wide v3

    .line 516
    invoke-static {v3, v4}, Lj$/nio/file/attribute/FileTime;->fromMillis(J)Lj$/nio/file/attribute/FileTime;

    .line 517
    .line 518
    .line 519
    move-result-object v3

    .line 520
    invoke-static {v0, v3}, Lj$/nio/file/Files;->setLastModifiedTime(Lj$/nio/file/Path;Lj$/nio/file/attribute/FileTime;)Lj$/nio/file/Path;
    :try_end_f
    .catch Ljava/io/IOException; {:try_start_f .. :try_end_f} :catch_1
    .catchall {:try_start_f .. :try_end_f} :catchall_4

    .line 521
    .line 522
    .line 523
    goto :goto_8

    .line 524
    :catch_1
    move-exception v0

    .line 525
    :try_start_10
    sget-object v3, Lrdn;->a:Lxhg;

    .line 526
    .line 527
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 528
    .line 529
    .line 530
    move-result-object v3

    .line 531
    check-cast v3, Lxhd;

    .line 532
    .line 533
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 534
    .line 535
    .line 536
    move-result-object v0

    .line 537
    check-cast v0, Lxhd;

    .line 538
    .line 539
    const-string v3, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 540
    .line 541
    const-string v4, "addDataItem"

    .line 542
    .line 543
    const/16 v5, 0x141

    .line 544
    .line 545
    invoke-interface {v0, v3, v4, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 546
    .line 547
    .line 548
    move-result-object v0

    .line 549
    check-cast v0, Lxhd;

    .line 550
    .line 551
    const-string v3, "Failed to update lastModifiedTime for file: %s"

    .line 552
    .line 553
    invoke-interface {v0, v3, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 554
    .line 555
    .line 556
    :goto_8
    iget-object v0, v11, Lrdn;->d:Lrdm;

    .line 557
    .line 558
    iget-object v0, v0, Lrdm;->e:Lrdl;

    .line 559
    .line 560
    sget-object v3, Lrdl;->b:Lrdl;

    .line 561
    .line 562
    if-ne v0, v3, :cond_10

    .line 563
    .line 564
    const/4 v3, 0x0

    .line 565
    invoke-virtual {v11, v3}, Lrdn;->j(Z)V

    .line 566
    .line 567
    .line 568
    goto :goto_9

    .line 569
    :catch_2
    move-exception v0

    .line 570
    move-object/from16 v26, v0

    .line 571
    .line 572
    sget-object v0, Lrdn;->a:Lxhg;

    .line 573
    .line 574
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 575
    .line 576
    .line 577
    move-result-object v19

    .line 578
    const-string v22, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 579
    .line 580
    const-string v23, "moveTempFileToTarget"

    .line 581
    .line 582
    const-string v20, "Failed to move temp file for table %s"

    .line 583
    .line 584
    iget-object v0, v11, Lrdn;->c:Ljava/lang/String;

    .line 585
    .line 586
    const/16 v24, 0x3da

    .line 587
    .line 588
    move-object/from16 v21, v0

    .line 589
    .line 590
    invoke-static/range {v19 .. v26}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 591
    .line 592
    .line 593
    iget-object v5, v11, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 594
    .line 595
    const-string v6, "_id_ = ?"

    .line 596
    .line 597
    invoke-static {v3, v4}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 598
    .line 599
    .line 600
    move-result-object v3

    .line 601
    filled-new-array {v3}, [Ljava/lang/String;

    .line 602
    .line 603
    .line 604
    move-result-object v3

    .line 605
    invoke-virtual {v5, v0, v6, v3}, Landroid/database/sqlite/SQLiteDatabase;->delete(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I
    :try_end_10
    .catchall {:try_start_10 .. :try_end_10} :catchall_4

    .line 606
    .line 607
    .line 608
    :cond_10
    :goto_9
    :try_start_11
    invoke-static {v10}, Lrdn;->h(Ljava/io/File;)V

    .line 609
    .line 610
    .line 611
    goto :goto_a

    .line 612
    :catchall_4
    move-exception v0

    .line 613
    invoke-static {v10}, Lrdn;->h(Ljava/io/File;)V

    .line 614
    .line 615
    .line 616
    throw v0

    .line 617
    :cond_11
    move-object/from16 p1, v6

    .line 618
    .line 619
    iget-object v0, v9, Lrcu;->e:Ljava/io/File;

    .line 620
    .line 621
    invoke-static {v0}, Lrdn;->h(Ljava/io/File;)V

    .line 622
    .line 623
    .line 624
    sget-object v0, Lrdn;->a:Lxhg;

    .line 625
    .line 626
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 627
    .line 628
    .line 629
    move-result-object v0

    .line 630
    check-cast v0, Lxhd;

    .line 631
    .line 632
    const-string v3, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 633
    .line 634
    const-string v4, "addDataItem"

    .line 635
    .line 636
    const/16 v5, 0xf2

    .line 637
    .line 638
    invoke-interface {v0, v3, v4, v5, v12}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 639
    .line 640
    .line 641
    move-result-object v0

    .line 642
    check-cast v0, Lxhd;

    .line 643
    .line 644
    const-string v3, "Setting filePath, _file_id_, or _file_size_ directly on DataItem for addDataItem is forbidden; skipping addDataItem."

    .line 645
    .line 646
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 647
    .line 648
    .line 649
    :goto_a
    invoke-interface {v2, v11}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 650
    .line 651
    .line 652
    goto :goto_b

    .line 653
    :cond_12
    move-object/from16 p1, v6

    .line 654
    .line 655
    :goto_b
    move-object/from16 v6, p1

    .line 656
    .line 657
    const/4 v5, 0x0

    .line 658
    goto/16 :goto_0

    .line 659
    .line 660
    :cond_13
    const-wide/16 v16, -0x1

    .line 661
    .line 662
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 663
    .line 664
    .line 665
    move-result-object v0

    .line 666
    :goto_c
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 667
    .line 668
    .line 669
    move-result v2

    .line 670
    if-eqz v2, :cond_16

    .line 671
    .line 672
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 673
    .line 674
    .line 675
    move-result-object v2

    .line 676
    check-cast v2, Lrdn;

    .line 677
    .line 678
    iget-object v3, v2, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 679
    .line 680
    iget-object v4, v2, Lrdn;->c:Ljava/lang/String;

    .line 681
    .line 682
    invoke-static {v3, v4}, Landroid/database/DatabaseUtils;->queryNumEntries(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;)J

    .line 683
    .line 684
    .line 685
    move-result-wide v4

    .line 686
    iget-object v6, v2, Lrdn;->d:Lrdm;

    .line 687
    .line 688
    iget-object v9, v6, Lrdm;->f:Lrcx;

    .line 689
    .line 690
    iget v10, v9, Lrcx;->d:I

    .line 691
    .line 692
    if-lez v10, :cond_14

    .line 693
    .line 694
    int-to-long v10, v10

    .line 695
    cmp-long v4, v4, v10

    .line 696
    .line 697
    if-ltz v4, :cond_14

    .line 698
    .line 699
    invoke-virtual {v2}, Lrdn;->m()V

    .line 700
    .line 701
    .line 702
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->inTransaction()Z

    .line 703
    .line 704
    .line 705
    move-result v4

    .line 706
    if-nez v4, :cond_14

    .line 707
    .line 708
    const/4 v4, 0x0

    .line 709
    invoke-virtual {v2, v4}, Lrdn;->l(Z)V

    .line 710
    .line 711
    .line 712
    :cond_14
    iget-wide v4, v9, Lrcx;->f:J

    .line 713
    .line 714
    iget-boolean v6, v6, Lrdm;->g:Z

    .line 715
    .line 716
    if-eqz v6, :cond_15

    .line 717
    .line 718
    cmp-long v6, v4, v7

    .line 719
    .line 720
    if-lez v6, :cond_15

    .line 721
    .line 722
    invoke-virtual {v2}, Lrdn;->b()J

    .line 723
    .line 724
    .line 725
    move-result-wide v9

    .line 726
    cmp-long v4, v9, v4

    .line 727
    .line 728
    if-ltz v4, :cond_15

    .line 729
    .line 730
    invoke-virtual {v2, v9, v10}, Lrdn;->a(J)I

    .line 731
    .line 732
    .line 733
    move-result v4

    .line 734
    if-lez v4, :cond_15

    .line 735
    .line 736
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->inTransaction()Z

    .line 737
    .line 738
    .line 739
    move-result v3

    .line 740
    if-nez v3, :cond_15

    .line 741
    .line 742
    const/4 v3, 0x0

    .line 743
    invoke-virtual {v2, v3}, Lrdn;->l(Z)V

    .line 744
    .line 745
    .line 746
    :cond_15
    goto :goto_c

    .line 747
    :cond_16
    iget-object v0, v1, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 748
    .line 749
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->setTransactionSuccessful()V
    :try_end_11
    .catchall {:try_start_11 .. :try_end_11} :catchall_5

    .line 750
    .line 751
    .line 752
    :try_start_12
    iget-object v0, v1, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 753
    .line 754
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 755
    .line 756
    .line 757
    const/4 v3, 0x0

    .line 758
    invoke-direct {v1, v3}, Lrdh;->h(Z)V

    .line 759
    .line 760
    .line 761
    move-wide/from16 v2, v16

    .line 762
    .line 763
    iput-wide v2, v1, Lrdh;->f:J
    :try_end_12
    .catchall {:try_start_12 .. :try_end_12} :catchall_6

    .line 764
    .line 765
    monitor-exit p0

    .line 766
    return-void

    .line 767
    :catchall_5
    move-exception v0

    .line 768
    :try_start_13
    iget-object v2, v1, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 769
    .line 770
    invoke-virtual {v2}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 771
    .line 772
    .line 773
    iget-object v2, v1, Lrdh;->b:Lwze;

    .line 774
    .line 775
    invoke-virtual {v2}, Lwze;->d()Lwyn;

    .line 776
    .line 777
    .line 778
    move-result-object v2

    .line 779
    check-cast v2, Lwyx;

    .line 780
    .line 781
    const/4 v3, 0x0

    .line 782
    invoke-virtual {v2, v3}, Lwyx;->E(I)Lxfp;

    .line 783
    .line 784
    .line 785
    move-result-object v2

    .line 786
    :goto_d
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 787
    .line 788
    .line 789
    move-result v4

    .line 790
    if-eqz v4, :cond_17

    .line 791
    .line 792
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 793
    .line 794
    .line 795
    move-result-object v4

    .line 796
    check-cast v4, Lrdn;

    .line 797
    .line 798
    invoke-virtual {v4, v3}, Lrdn;->j(Z)V

    .line 799
    .line 800
    .line 801
    goto :goto_d

    .line 802
    :cond_17
    invoke-direct {v1, v3}, Lrdh;->h(Z)V

    .line 803
    .line 804
    .line 805
    const-wide/16 v2, -0x1

    .line 806
    .line 807
    iput-wide v2, v1, Lrdh;->f:J

    .line 808
    .line 809
    throw v0

    .line 810
    :goto_e
    monitor-exit p0
    :try_end_13
    .catchall {:try_start_13 .. :try_end_13} :catchall_6

    .line 811
    throw v0

    .line 812
    :catchall_6
    move-exception v0

    .line 813
    goto :goto_e
.end method

.method public final declared-synchronized close()V
    .locals 1

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 3
    .line 4
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->close()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 5
    .line 6
    .line 7
    monitor-exit p0

    .line 8
    return-void

    .line 9
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 10
    throw v0

    .line 11
    :catchall_0
    move-exception v0

    .line 12
    goto :goto_0
.end method

.method public final declared-synchronized d()V
    .locals 14

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 3
    .line 4
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->beginTransaction()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    const-wide/16 v1, -0x1

    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    :try_start_1
    iget-object v4, p0, Lrdh;->b:Lwze;

    .line 11
    .line 12
    invoke-virtual {v4}, Lwze;->d()Lwyn;

    .line 13
    .line 14
    .line 15
    move-result-object v4

    .line 16
    check-cast v4, Lwyx;

    .line 17
    .line 18
    const/4 v5, 0x0

    .line 19
    invoke-virtual {v4, v5}, Lwyx;->E(I)Lxfp;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    if-eqz v6, :cond_3

    .line 28
    .line 29
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v6

    .line 33
    check-cast v6, Lrdn;

    .line 34
    .line 35
    iget-object v7, v6, Lrdn;->d:Lrdm;

    .line 36
    .line 37
    iget-object v8, v7, Lrdm;->f:Lrcx;

    .line 38
    .line 39
    iget-object v9, v8, Lrcx;->b:Lj$/time/Duration;

    .line 40
    .line 41
    invoke-virtual {v9}, Lj$/time/Duration;->isZero()Z

    .line 42
    .line 43
    .line 44
    move-result v10

    .line 45
    if-nez v10, :cond_0

    .line 46
    .line 47
    invoke-virtual {v9}, Lj$/time/Duration;->isNegative()Z

    .line 48
    .line 49
    .line 50
    move-result v10

    .line 51
    if-nez v10, :cond_0

    .line 52
    .line 53
    iget-object v10, v6, Lrdn;->b:Lmph;

    .line 54
    .line 55
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 56
    .line 57
    .line 58
    move-result-object v10

    .line 59
    invoke-virtual {v10, v9}, Lj$/time/Instant;->minus(Lj$/time/temporal/TemporalAmount;)Lj$/time/Instant;

    .line 60
    .line 61
    .line 62
    move-result-object v9

    .line 63
    invoke-virtual {v9}, Lj$/time/Instant;->toEpochMilli()J

    .line 64
    .line 65
    .line 66
    move-result-wide v9

    .line 67
    iget-object v11, v6, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 68
    .line 69
    iget-object v12, v6, Lrdn;->c:Ljava/lang/String;

    .line 70
    .line 71
    const-string v13, "_timestamp_ < ?"

    .line 72
    .line 73
    invoke-static {v9, v10}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v9

    .line 77
    filled-new-array {v9}, [Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v9

    .line 81
    invoke-virtual {v11, v12, v13, v9}, Landroid/database/sqlite/SQLiteDatabase;->delete(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I

    .line 82
    .line 83
    .line 84
    move-result v9

    .line 85
    if-lez v9, :cond_0

    .line 86
    .line 87
    invoke-virtual {v6, v5}, Lrdn;->j(Z)V

    .line 88
    .line 89
    .line 90
    :cond_0
    invoke-virtual {v6}, Lrdn;->m()V

    .line 91
    .line 92
    .line 93
    iget-boolean v7, v7, Lrdm;->g:Z

    .line 94
    .line 95
    if-eqz v7, :cond_1

    .line 96
    .line 97
    iget-wide v7, v8, Lrcx;->e:J

    .line 98
    .line 99
    const-wide/16 v9, 0x0

    .line 100
    .line 101
    cmp-long v7, v7, v9

    .line 102
    .line 103
    if-lez v7, :cond_1

    .line 104
    .line 105
    invoke-virtual {v6}, Lrdn;->b()J

    .line 106
    .line 107
    .line 108
    move-result-wide v7

    .line 109
    invoke-virtual {v6, v7, v8}, Lrdn;->a(J)I

    .line 110
    .line 111
    .line 112
    :cond_1
    invoke-virtual {v6, v5}, Lrdn;->j(Z)V

    .line 113
    .line 114
    .line 115
    iget-object v7, v6, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 116
    .line 117
    invoke-virtual {v7}, Landroid/database/sqlite/SQLiteDatabase;->inTransaction()Z

    .line 118
    .line 119
    .line 120
    move-result v7

    .line 121
    if-nez v7, :cond_2

    .line 122
    .line 123
    invoke-virtual {v6}, Lrdn;->k()V

    .line 124
    .line 125
    .line 126
    :cond_2
    goto :goto_0

    .line 127
    :cond_3
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->setTransactionSuccessful()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 128
    .line 129
    .line 130
    :try_start_2
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 131
    .line 132
    .line 133
    invoke-direct {p0, v3}, Lrdh;->h(Z)V

    .line 134
    .line 135
    .line 136
    iput-wide v1, p0, Lrdh;->f:J

    .line 137
    .line 138
    invoke-direct {p0}, Lrdh;->i()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 139
    .line 140
    .line 141
    monitor-exit p0

    .line 142
    return-void

    .line 143
    :catchall_0
    move-exception v0

    .line 144
    :try_start_3
    iget-object v4, p0, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 145
    .line 146
    invoke-virtual {v4}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 147
    .line 148
    .line 149
    invoke-direct {p0, v3}, Lrdh;->h(Z)V

    .line 150
    .line 151
    .line 152
    iput-wide v1, p0, Lrdh;->f:J

    .line 153
    .line 154
    throw v0

    .line 155
    :goto_1
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 156
    throw v0

    .line 157
    :catchall_1
    move-exception v0

    .line 158
    goto :goto_1
.end method

.method public final declared-synchronized e()V
    .locals 10

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 3
    .line 4
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->beginTransaction()V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_1

    .line 5
    .line 6
    .line 7
    const-wide/16 v1, -0x1

    .line 8
    .line 9
    const/4 v3, 0x1

    .line 10
    :try_start_1
    iget-object v4, p0, Lrdh;->b:Lwze;

    .line 11
    .line 12
    invoke-virtual {v4}, Lwze;->d()Lwyn;

    .line 13
    .line 14
    .line 15
    move-result-object v4

    .line 16
    check-cast v4, Lwyx;

    .line 17
    .line 18
    const/4 v5, 0x0

    .line 19
    invoke-virtual {v4, v5}, Lwyx;->E(I)Lxfp;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    :goto_0
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v6

    .line 27
    if-eqz v6, :cond_1

    .line 28
    .line 29
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v6

    .line 33
    check-cast v6, Lrdn;

    .line 34
    .line 35
    iget-object v7, v6, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 36
    .line 37
    iget-object v8, v6, Lrdn;->c:Ljava/lang/String;

    .line 38
    .line 39
    sget-object v9, Lrcy;->a:Lwrg;

    .line 40
    .line 41
    const/4 v9, 0x0

    .line 42
    invoke-virtual {v7, v8, v9, v9}, Landroid/database/sqlite/SQLiteDatabase;->delete(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I

    .line 43
    .line 44
    .line 45
    invoke-virtual {v6, v3}, Lrdn;->j(Z)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {v7}, Landroid/database/sqlite/SQLiteDatabase;->inTransaction()Z

    .line 49
    .line 50
    .line 51
    move-result v7

    .line 52
    if-nez v7, :cond_0

    .line 53
    .line 54
    invoke-virtual {v6, v5}, Lrdn;->l(Z)V

    .line 55
    .line 56
    .line 57
    :cond_0
    goto :goto_0

    .line 58
    :cond_1
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->setTransactionSuccessful()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 59
    .line 60
    .line 61
    :try_start_2
    invoke-virtual {v0}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 62
    .line 63
    .line 64
    invoke-direct {p0, v3}, Lrdh;->h(Z)V

    .line 65
    .line 66
    .line 67
    iput-wide v1, p0, Lrdh;->f:J

    .line 68
    .line 69
    iget-object v0, p0, Lrdh;->e:Ljava/io/File;

    .line 70
    .line 71
    new-instance v1, Ljava/io/File;

    .line 72
    .line 73
    const-string v2, "_tmp"

    .line 74
    .line 75
    invoke-direct {v1, v0, v2}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-static {v1}, Lrdn;->g(Ljava/io/File;)V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 79
    .line 80
    .line 81
    monitor-exit p0

    .line 82
    return-void

    .line 83
    :catchall_0
    move-exception v0

    .line 84
    :try_start_3
    iget-object v4, p0, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 85
    .line 86
    invoke-virtual {v4}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 87
    .line 88
    .line 89
    invoke-direct {p0, v3}, Lrdh;->h(Z)V

    .line 90
    .line 91
    .line 92
    iput-wide v1, p0, Lrdh;->f:J

    .line 93
    .line 94
    throw v0

    .line 95
    :goto_1
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 96
    throw v0

    .line 97
    :catchall_1
    move-exception v0

    .line 98
    goto :goto_1
.end method

.method final declared-synchronized g()V
    .locals 18

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    monitor-enter p0

    .line 4
    :try_start_0
    iget-object v0, v1, Lrdh;->b:Lwze;

    .line 5
    .line 6
    invoke-virtual {v0}, Lwze;->d()Lwyn;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    check-cast v0, Lwyx;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-virtual {v0, v2}, Lwyx;->E(I)Lxfp;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-eqz v3, :cond_13

    .line 22
    .line 23
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Lrdn;

    .line 28
    .line 29
    iget-object v4, v3, Lrdn;->e:Landroid/database/sqlite/SQLiteDatabase;

    .line 30
    .line 31
    invoke-static {v4}, Lrcy;->a(Landroid/database/sqlite/SQLiteDatabase;)Lxaf;

    .line 32
    .line 33
    .line 34
    move-result-object v5

    .line 35
    iget-object v6, v3, Lrdn;->c:Ljava/lang/String;

    .line 36
    .line 37
    invoke-virtual {v5, v6}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 38
    .line 39
    .line 40
    move-result v5

    .line 41
    const/4 v7, 0x1

    .line 42
    if-nez v5, :cond_0

    .line 43
    .line 44
    invoke-virtual {v3}, Lrdn;->f()V

    .line 45
    .line 46
    .line 47
    move/from16 v17, v2

    .line 48
    .line 49
    goto/16 :goto_5

    .line 50
    .line 51
    :cond_0
    new-array v5, v7, [Ljava/lang/Object;

    .line 52
    .line 53
    aput-object v6, v5, v2

    .line 54
    .line 55
    const-string v8, "PRAGMA TABLE_INFO(%s)"

    .line 56
    .line 57
    invoke-static {v8, v5}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object v5

    .line 61
    const/4 v8, 0x0

    .line 62
    invoke-virtual {v4, v5, v8}, Landroid/database/sqlite/SQLiteDatabase;->rawQuery(Ljava/lang/String;[Ljava/lang/String;)Landroid/database/Cursor;

    .line 63
    .line 64
    .line 65
    move-result-object v5
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 66
    :try_start_1
    new-instance v9, Lwza;

    .line 67
    .line 68
    const/4 v10, 0x4

    .line 69
    invoke-direct {v9, v10}, Lwza;-><init>(I)V

    .line 70
    .line 71
    .line 72
    invoke-interface {v5}, Landroid/database/Cursor;->moveToFirst()Z

    .line 73
    .line 74
    .line 75
    move-result v10

    .line 76
    const/4 v11, 0x3

    .line 77
    const/4 v12, 0x2

    .line 78
    if-eqz v10, :cond_4

    .line 79
    .line 80
    :goto_1
    invoke-interface {v5, v7}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 81
    .line 82
    .line 83
    move-result-object v10

    .line 84
    invoke-interface {v5, v12}, Landroid/database/Cursor;->getString(I)Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object v13

    .line 88
    invoke-interface {v5, v11}, Landroid/database/Cursor;->getInt(I)I

    .line 89
    .line 90
    .line 91
    move-result v14

    .line 92
    if-nez v14, :cond_1

    .line 93
    .line 94
    move v14, v7

    .line 95
    goto :goto_2

    .line 96
    :cond_1
    move v14, v2

    .line 97
    :goto_2
    const/4 v15, 0x5

    .line 98
    invoke-interface {v5, v15}, Landroid/database/Cursor;->getInt(I)I

    .line 99
    .line 100
    .line 101
    move-result v15

    .line 102
    if-eqz v15, :cond_2

    .line 103
    .line 104
    move v15, v7

    .line 105
    goto :goto_3

    .line 106
    :cond_2
    move v15, v2

    .line 107
    :goto_3
    sget-object v16, Lrct;->a:Lwyl;

    .line 108
    .line 109
    move/from16 v17, v2

    .line 110
    .line 111
    move-object/from16 v2, v16

    .line 112
    .line 113
    check-cast v2, Lxec;

    .line 114
    .line 115
    iget-object v2, v2, Lxec;->d:Lxec;

    .line 116
    .line 117
    move/from16 v16, v12

    .line 118
    .line 119
    invoke-static {v13}, Lwcs;->A(Ljava/lang/String;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v12

    .line 123
    invoke-virtual {v2, v12}, Lwyl;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 124
    .line 125
    .line 126
    move-result-object v2

    .line 127
    check-cast v2, Lrcs;

    .line 128
    .line 129
    if-eqz v2, :cond_3

    .line 130
    .line 131
    new-instance v12, Lrcr;

    .line 132
    .line 133
    invoke-direct {v12, v2, v15, v14}, Lrcr;-><init>(Lrcs;ZZ)V

    .line 134
    .line 135
    .line 136
    invoke-virtual {v9, v10, v12}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 137
    .line 138
    .line 139
    invoke-interface {v5}, Landroid/database/Cursor;->moveToNext()Z

    .line 140
    .line 141
    .line 142
    move-result v2

    .line 143
    if-eqz v2, :cond_5

    .line 144
    .line 145
    move/from16 v12, v16

    .line 146
    .line 147
    move/from16 v2, v17

    .line 148
    .line 149
    goto :goto_1

    .line 150
    :cond_3
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 151
    .line 152
    const-string v2, "No matching type for given type name: "

    .line 153
    .line 154
    invoke-static {v13}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v3

    .line 158
    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 159
    .line 160
    .line 161
    move-result-object v2

    .line 162
    invoke-direct {v0, v2}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    throw v0

    .line 166
    :cond_4
    move/from16 v17, v2

    .line 167
    .line 168
    move/from16 v16, v12

    .line 169
    .line 170
    :cond_5
    invoke-virtual {v9, v7}, Lwza;->f(Z)Lwze;

    .line 171
    .line 172
    .line 173
    move-result-object v2
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 174
    if-eqz v5, :cond_6

    .line 175
    .line 176
    :try_start_2
    invoke-interface {v5}, Landroid/database/Cursor;->close()V

    .line 177
    .line 178
    .line 179
    :cond_6
    invoke-static {v4, v6, v7}, Lrcy;->b(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;Z)Lxaf;

    .line 180
    .line 181
    .line 182
    move-result-object v5

    .line 183
    invoke-virtual {v5}, Lxaf;->size()I

    .line 184
    .line 185
    .line 186
    move-result v9

    .line 187
    if-le v9, v7, :cond_7

    .line 188
    .line 189
    sget-object v9, Lrdn;->a:Lxhg;

    .line 190
    .line 191
    sget-object v10, Lood;->a:Lood;

    .line 192
    .line 193
    invoke-virtual {v9, v10}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 194
    .line 195
    .line 196
    move-result-object v9

    .line 197
    const-string v10, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 198
    .line 199
    const-string v12, "maintainSchema"

    .line 200
    .line 201
    const-string v13, "TableSchema.java"

    .line 202
    .line 203
    const/16 v14, 0x345

    .line 204
    .line 205
    invoke-interface {v9, v10, v12, v14, v13}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object v9

    .line 209
    check-cast v9, Lxhd;

    .line 210
    .line 211
    const-string v10, "ProtoxDb tables only support one unique field, but table [%s] has: %s"

    .line 212
    .line 213
    invoke-interface {v9, v10, v6, v5}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    :cond_7
    invoke-interface {v5}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 217
    .line 218
    .line 219
    move-result-object v5

    .line 220
    invoke-static {v5, v8}, Lwcs;->al(Ljava/util/Iterator;Ljava/lang/Object;)Ljava/lang/Object;

    .line 221
    .line 222
    .line 223
    move-result-object v5

    .line 224
    check-cast v5, Ljava/lang/String;

    .line 225
    .line 226
    iget-object v9, v3, Lrdn;->d:Lrdm;

    .line 227
    .line 228
    iget-object v10, v9, Lrdm;->d:Ljava/lang/String;

    .line 229
    .line 230
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 231
    .line 232
    .line 233
    move-result v12

    .line 234
    if-nez v12, :cond_8

    .line 235
    .line 236
    invoke-static {v5, v10}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 237
    .line 238
    .line 239
    move-result v12

    .line 240
    if-nez v12, :cond_8

    .line 241
    .line 242
    invoke-static {v4, v6}, Lrcy;->f(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;)V

    .line 243
    .line 244
    .line 245
    iget-object v2, v3, Lrdn;->f:Ljava/io/File;

    .line 246
    .line 247
    invoke-static {v2}, Lrdn;->g(Ljava/io/File;)V

    .line 248
    .line 249
    .line 250
    invoke-virtual {v3}, Lrdn;->f()V

    .line 251
    .line 252
    .line 253
    goto/16 :goto_5

    .line 254
    .line 255
    :cond_8
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 256
    .line 257
    .line 258
    move-result v12

    .line 259
    if-nez v12, :cond_9

    .line 260
    .line 261
    invoke-static {v10}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 262
    .line 263
    .line 264
    move-result v10

    .line 265
    if-eqz v10, :cond_9

    .line 266
    .line 267
    invoke-static {v4, v6, v5}, Lrcy;->e(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;Ljava/lang/String;)V

    .line 268
    .line 269
    .line 270
    :cond_9
    iget-boolean v5, v9, Lrdm;->g:Z

    .line 271
    .line 272
    if-nez v5, :cond_b

    .line 273
    .line 274
    const-string v5, "_file_id_"

    .line 275
    .line 276
    invoke-virtual {v2, v5}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 277
    .line 278
    .line 279
    move-result v5

    .line 280
    if-eqz v5, :cond_b

    .line 281
    .line 282
    new-instance v5, Landroid/content/ContentValues;

    .line 283
    .line 284
    invoke-direct {v5}, Landroid/content/ContentValues;-><init>()V

    .line 285
    .line 286
    .line 287
    const-string v9, "_file_id_"

    .line 288
    .line 289
    invoke-virtual {v5, v9}, Landroid/content/ContentValues;->putNull(Ljava/lang/String;)V

    .line 290
    .line 291
    .line 292
    const-string v9, "_file_size_"

    .line 293
    .line 294
    invoke-virtual {v2, v9}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 295
    .line 296
    .line 297
    move-result v9

    .line 298
    if-eqz v9, :cond_a

    .line 299
    .line 300
    const-string v9, "_file_size_"

    .line 301
    .line 302
    const-wide/16 v12, 0x0

    .line 303
    .line 304
    invoke-static {v12, v13}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 305
    .line 306
    .line 307
    move-result-object v10

    .line 308
    invoke-virtual {v5, v9, v10}, Landroid/content/ContentValues;->put(Ljava/lang/String;Ljava/lang/Long;)V

    .line 309
    .line 310
    .line 311
    :cond_a
    const-string v9, "_file_id_ IS NOT NULL"

    .line 312
    .line 313
    invoke-virtual {v4, v6, v5, v9, v8}, Landroid/database/sqlite/SQLiteDatabase;->update(Ljava/lang/String;Landroid/content/ContentValues;Ljava/lang/String;[Ljava/lang/String;)I

    .line 314
    .line 315
    .line 316
    :cond_b
    iget-object v5, v3, Lrdn;->i:Lwze;

    .line 317
    .line 318
    invoke-virtual {v5}, Lwze;->js()Lxaf;

    .line 319
    .line 320
    .line 321
    move-result-object v5

    .line 322
    invoke-virtual {v2}, Lwze;->js()Lxaf;

    .line 323
    .line 324
    .line 325
    move-result-object v2

    .line 326
    new-instance v8, Lxes;

    .line 327
    .line 328
    invoke-direct {v8, v5, v2}, Lxes;-><init>(Ljava/util/Set;Ljava/util/Set;)V

    .line 329
    .line 330
    .line 331
    invoke-virtual {v8}, Lxeu;->isEmpty()Z

    .line 332
    .line 333
    .line 334
    move-result v2

    .line 335
    if-eqz v2, :cond_c

    .line 336
    .line 337
    invoke-virtual {v3}, Lrdn;->e()V

    .line 338
    .line 339
    .line 340
    goto :goto_5

    .line 341
    :cond_c
    invoke-virtual {v8}, Lxeu;->c()Lxfo;

    .line 342
    .line 343
    .line 344
    move-result-object v2

    .line 345
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 346
    .line 347
    .line 348
    move-result v5

    .line 349
    if-eqz v5, :cond_e

    .line 350
    .line 351
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 352
    .line 353
    .line 354
    move-result-object v5

    .line 355
    check-cast v5, Ljava/util/Map$Entry;

    .line 356
    .line 357
    invoke-interface {v5}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 358
    .line 359
    .line 360
    move-result-object v8

    .line 361
    check-cast v8, Ljava/lang/String;

    .line 362
    .line 363
    invoke-interface {v5}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 364
    .line 365
    .line 366
    move-result-object v5

    .line 367
    check-cast v5, Lrcr;

    .line 368
    .line 369
    new-instance v9, Ljava/lang/StringBuilder;

    .line 370
    .line 371
    iget-object v10, v5, Lrcr;->a:Lrcs;

    .line 372
    .line 373
    invoke-static {v10}, Lrct;->b(Lrcs;)Ljava/lang/String;

    .line 374
    .line 375
    .line 376
    move-result-object v12

    .line 377
    new-array v13, v11, [Ljava/lang/Object;

    .line 378
    .line 379
    aput-object v6, v13, v17

    .line 380
    .line 381
    aput-object v8, v13, v7

    .line 382
    .line 383
    aput-object v12, v13, v16

    .line 384
    .line 385
    const-string v8, "ALTER TABLE %s ADD COLUMN %s %s"

    .line 386
    .line 387
    invoke-static {v8, v13}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 388
    .line 389
    .line 390
    move-result-object v8

    .line 391
    invoke-direct {v9, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 392
    .line 393
    .line 394
    iget-boolean v5, v5, Lrcr;->c:Z

    .line 395
    .line 396
    if-nez v5, :cond_d

    .line 397
    .line 398
    invoke-static {v9, v10}, Lrcy;->c(Ljava/lang/StringBuilder;Lrcs;)V

    .line 399
    .line 400
    .line 401
    :cond_d
    invoke-virtual {v9}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 402
    .line 403
    .line 404
    move-result-object v5

    .line 405
    invoke-virtual {v4, v5}, Landroid/database/sqlite/SQLiteDatabase;->execSQL(Ljava/lang/String;)V

    .line 406
    .line 407
    .line 408
    goto :goto_4

    .line 409
    :cond_e
    invoke-virtual {v3}, Lrdn;->e()V

    .line 410
    .line 411
    .line 412
    :goto_5
    iput-boolean v7, v3, Lrdn;->m:Z

    .line 413
    .line 414
    iget-object v2, v3, Lrdn;->d:Lrdm;

    .line 415
    .line 416
    iget-boolean v2, v2, Lrdm;->g:Z

    .line 417
    .line 418
    const-string v4, "TableSchema.java"

    .line 419
    .line 420
    if-eqz v2, :cond_10

    .line 421
    .line 422
    iget-object v2, v3, Lrdn;->f:Ljava/io/File;

    .line 423
    .line 424
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 425
    .line 426
    .line 427
    move-result v5

    .line 428
    if-nez v5, :cond_f

    .line 429
    .line 430
    invoke-virtual {v2}, Ljava/io/File;->mkdirs()Z

    .line 431
    .line 432
    .line 433
    move-result v5

    .line 434
    if-nez v5, :cond_f

    .line 435
    .line 436
    sget-object v5, Lrdn;->a:Lxhg;

    .line 437
    .line 438
    invoke-virtual {v5}, Lxgw;->c()Lxhu;

    .line 439
    .line 440
    .line 441
    move-result-object v5

    .line 442
    check-cast v5, Lxhd;

    .line 443
    .line 444
    const-string v6, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 445
    .line 446
    const-string v7, "initialize"

    .line 447
    .line 448
    const/16 v8, 0xcf

    .line 449
    .line 450
    invoke-interface {v5, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 451
    .line 452
    .line 453
    move-result-object v4

    .line 454
    check-cast v4, Lxhd;

    .line 455
    .line 456
    const-string v5, "Failed to create table files directory: %s"

    .line 457
    .line 458
    invoke-interface {v4, v5, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 459
    .line 460
    .line 461
    :cond_f
    invoke-virtual {v3}, Lrdn;->k()V

    .line 462
    .line 463
    .line 464
    goto :goto_6

    .line 465
    :cond_10
    iget-object v2, v3, Lrdn;->f:Ljava/io/File;

    .line 466
    .line 467
    invoke-virtual {v2}, Ljava/io/File;->exists()Z

    .line 468
    .line 469
    .line 470
    move-result v5

    .line 471
    if-eqz v5, :cond_11

    .line 472
    .line 473
    invoke-static {v2}, Lrdn;->g(Ljava/io/File;)V

    .line 474
    .line 475
    .line 476
    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    .line 477
    .line 478
    .line 479
    move-result v5

    .line 480
    if-nez v5, :cond_11

    .line 481
    .line 482
    sget-object v5, Lrdn;->a:Lxhg;

    .line 483
    .line 484
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 485
    .line 486
    .line 487
    move-result-object v5

    .line 488
    check-cast v5, Lxhd;

    .line 489
    .line 490
    const-string v6, "com/google/android/libraries/inputmethod/protoxdb/TableSchema"

    .line 491
    .line 492
    const-string v7, "initialize"

    .line 493
    .line 494
    const/16 v8, 0xd5

    .line 495
    .line 496
    invoke-interface {v5, v6, v7, v8, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 497
    .line 498
    .line 499
    move-result-object v4

    .line 500
    check-cast v4, Lxhd;

    .line 501
    .line 502
    const-string v5, "Failed to delete disabled table files directory: %s"

    .line 503
    .line 504
    invoke-interface {v4, v5, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 505
    .line 506
    .line 507
    :cond_11
    :goto_6
    iget-boolean v2, v3, Lrdn;->m:Z
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 508
    .line 509
    move/from16 v2, v17

    .line 510
    .line 511
    goto/16 :goto_0

    .line 512
    .line 513
    :catchall_0
    move-exception v0

    .line 514
    move-object v2, v0

    .line 515
    if-eqz v5, :cond_12

    .line 516
    .line 517
    :try_start_3
    invoke-interface {v5}, Landroid/database/Cursor;->close()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_1

    .line 518
    .line 519
    .line 520
    goto :goto_7

    .line 521
    :catchall_1
    move-exception v0

    .line 522
    :try_start_4
    invoke-virtual {v2, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 523
    .line 524
    .line 525
    :cond_12
    :goto_7
    throw v2

    .line 526
    :cond_13
    move/from16 v17, v2

    .line 527
    .line 528
    new-instance v0, Ljava/util/HashSet;

    .line 529
    .line 530
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 531
    .line 532
    .line 533
    new-instance v2, Ljava/util/HashSet;

    .line 534
    .line 535
    invoke-direct {v2}, Ljava/util/HashSet;-><init>()V

    .line 536
    .line 537
    .line 538
    iget-object v3, v1, Lrdh;->h:Lrda;

    .line 539
    .line 540
    iget-object v3, v3, Lrda;->b:Lwyx;

    .line 541
    .line 542
    move-object v4, v3

    .line 543
    check-cast v4, Lxed;

    .line 544
    .line 545
    iget v4, v4, Lxed;->d:I

    .line 546
    .line 547
    move/from16 v5, v17

    .line 548
    .line 549
    :goto_8
    if-ge v5, v4, :cond_15

    .line 550
    .line 551
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 552
    .line 553
    .line 554
    move-result-object v6

    .line 555
    check-cast v6, Lrdm;

    .line 556
    .line 557
    iget-object v7, v6, Lrdm;->a:Lrdg;

    .line 558
    .line 559
    invoke-interface {v7}, Lrdg;->d()Ljava/lang/String;

    .line 560
    .line 561
    .line 562
    move-result-object v7

    .line 563
    invoke-interface {v0, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 564
    .line 565
    .line 566
    iget-boolean v6, v6, Lrdm;->g:Z

    .line 567
    .line 568
    if-eqz v6, :cond_14

    .line 569
    .line 570
    invoke-interface {v2, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 571
    .line 572
    .line 573
    :cond_14
    add-int/lit8 v5, v5, 0x1

    .line 574
    .line 575
    goto :goto_8

    .line 576
    :cond_15
    iget-object v3, v1, Lrdh;->c:Landroid/database/sqlite/SQLiteDatabase;

    .line 577
    .line 578
    invoke-static {v3}, Lrcy;->a(Landroid/database/sqlite/SQLiteDatabase;)Lxaf;

    .line 579
    .line 580
    .line 581
    move-result-object v4

    .line 582
    invoke-static {v4, v0}, Lxku;->l(Ljava/util/Set;Ljava/util/Set;)Lxeu;

    .line 583
    .line 584
    .line 585
    move-result-object v0

    .line 586
    invoke-virtual {v0}, Lxeu;->c()Lxfo;

    .line 587
    .line 588
    .line 589
    move-result-object v0

    .line 590
    :goto_9
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 591
    .line 592
    .line 593
    move-result v4

    .line 594
    if-eqz v4, :cond_17

    .line 595
    .line 596
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 597
    .line 598
    .line 599
    move-result-object v4

    .line 600
    check-cast v4, Ljava/lang/String;

    .line 601
    .line 602
    sget-object v5, Lrdh;->g:Lxaf;

    .line 603
    .line 604
    invoke-virtual {v5, v4}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 605
    .line 606
    .line 607
    move-result v5

    .line 608
    if-nez v5, :cond_16

    .line 609
    .line 610
    invoke-static {v3, v4}, Lrcy;->f(Landroid/database/sqlite/SQLiteDatabase;Ljava/lang/String;)V

    .line 611
    .line 612
    .line 613
    :cond_16
    goto :goto_9

    .line 614
    :cond_17
    iget-object v0, v1, Lrdh;->e:Ljava/io/File;

    .line 615
    .line 616
    invoke-virtual {v0}, Ljava/io/File;->listFiles()[Ljava/io/File;

    .line 617
    .line 618
    .line 619
    move-result-object v0

    .line 620
    if-eqz v0, :cond_19

    .line 621
    .line 622
    move/from16 v3, v17

    .line 623
    .line 624
    :goto_a
    array-length v4, v0

    .line 625
    if-ge v3, v4, :cond_19

    .line 626
    .line 627
    aget-object v4, v0, v3

    .line 628
    .line 629
    invoke-virtual {v4}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 630
    .line 631
    .line 632
    move-result-object v5

    .line 633
    const-string v6, "_tmp"

    .line 634
    .line 635
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 636
    .line 637
    .line 638
    move-result v6

    .line 639
    if-nez v6, :cond_18

    .line 640
    .line 641
    invoke-interface {v2, v5}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 642
    .line 643
    .line 644
    move-result v5

    .line 645
    if-nez v5, :cond_18

    .line 646
    .line 647
    invoke-static {v4}, Lrdn;->g(Ljava/io/File;)V

    .line 648
    .line 649
    .line 650
    invoke-virtual {v4}, Ljava/io/File;->delete()Z

    .line 651
    .line 652
    .line 653
    move-result v5

    .line 654
    if-nez v5, :cond_18

    .line 655
    .line 656
    sget-object v5, Lrdh;->a:Lxhg;

    .line 657
    .line 658
    invoke-virtual {v5}, Lxgw;->d()Lxhu;

    .line 659
    .line 660
    .line 661
    move-result-object v5

    .line 662
    check-cast v5, Lxhd;

    .line 663
    .line 664
    const-string v6, "com/google/android/libraries/inputmethod/protoxdb/ProtoxDb"

    .line 665
    .line 666
    const-string v7, "sweepUnregisteredTableDirs"

    .line 667
    .line 668
    const-string v8, "ProtoxDb.java"

    .line 669
    .line 670
    const/16 v9, 0x181

    .line 671
    .line 672
    invoke-interface {v5, v6, v7, v9, v8}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 673
    .line 674
    .line 675
    move-result-object v5

    .line 676
    check-cast v5, Lxhd;

    .line 677
    .line 678
    const-string v6, "Failed to delete unregistered table directory: %s"

    .line 679
    .line 680
    invoke-interface {v5, v6, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 681
    .line 682
    .line 683
    :cond_18
    add-int/lit8 v3, v3, 0x1

    .line 684
    .line 685
    goto :goto_a

    .line 686
    :cond_19
    invoke-direct {v1}, Lrdh;->i()V

    .line 687
    .line 688
    .line 689
    const-wide/16 v2, -0x1

    .line 690
    .line 691
    iput-wide v2, v1, Lrdh;->f:J
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 692
    .line 693
    monitor-exit p0

    .line 694
    return-void

    .line 695
    :goto_b
    :try_start_5
    monitor-exit p0
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 696
    throw v0

    .line 697
    :catchall_2
    move-exception v0

    .line 698
    goto :goto_b
.end method
