.class public final Lmoh;
.super Lmnv;
.source "PG"


# static fields
.field private static final c:Ljava/util/regex/Pattern;

.field private static final d:Ljava/util/regex/Pattern;

.field private static final e:Ljava/util/regex/Pattern;

.field private static final f:Lxaf;


# direct methods
.method static constructor <clinit>()V
    .locals 31

    .line 1
    const-string v0, "^[a-zA-Z_][a-zA-Z0-9_]*$"

    .line 2
    .line 3
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmoh;->c:Ljava/util/regex/Pattern;

    .line 8
    .line 9
    const-string v0, "^([a-zA-Z_][a-zA-Z0-9_]*)\\s+(?:(?:=|==|!=|<>|<=|<|>=|>|(?i:LIKE|GLOB)|(?i:IS(?:\\s+NOT)?))\\s*\\?|(?i:IS(?:\\s+NOT)?\\s+NULL)|(?i:(?:NOT\\s+)?IN)\\s*\\(\\s*\\?(?:\\s*,\\s*\\?)*\\s*\\))$"

    .line 10
    .line 11
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lmoh;->d:Ljava/util/regex/Pattern;

    .line 16
    .line 17
    const-string v0, "(?i)\\s+(?:AND|OR)\\s+"

    .line 18
    .line 19
    invoke-static {v0}, Ljava/util/regex/Pattern;->compile(Ljava/lang/String;)Ljava/util/regex/Pattern;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lmoh;->e:Ljava/util/regex/Pattern;

    .line 24
    .line 25
    const-string v29, "current_date"

    .line 26
    .line 27
    const-string v30, "current_timestamp"

    .line 28
    .line 29
    const-string v1, "insert"

    .line 30
    .line 31
    const-string v2, "update"

    .line 32
    .line 33
    const-string v3, "replace"

    .line 34
    .line 35
    const-string v4, "alter"

    .line 36
    .line 37
    const-string v5, "create"

    .line 38
    .line 39
    const-string v6, "attach"

    .line 40
    .line 41
    const-string v7, "detach"

    .line 42
    .line 43
    const-string v8, "pragma"

    .line 44
    .line 45
    const-string v9, "exists"

    .line 46
    .line 47
    const-string v10, "union"

    .line 48
    .line 49
    const-string v11, "values"

    .line 50
    .line 51
    const-string v12, "with"

    .line 52
    .line 53
    const-string v13, "case"

    .line 54
    .line 55
    const-string v14, "when"

    .line 56
    .line 57
    const-string v15, "then"

    .line 58
    .line 59
    const-string v16, "else"

    .line 60
    .line 61
    const-string v17, "end"

    .line 62
    .line 63
    const-string v18, "null"

    .line 64
    .line 65
    const-string v19, "true"

    .line 66
    .line 67
    const-string v20, "false"

    .line 68
    .line 69
    const-string v21, "not"

    .line 70
    .line 71
    const-string v22, "and"

    .line 72
    .line 73
    const-string v23, "or"

    .line 74
    .line 75
    const-string v24, "in"

    .line 76
    .line 77
    const-string v25, "is"

    .line 78
    .line 79
    const-string v26, "like"

    .line 80
    .line 81
    const-string v27, "glob"

    .line 82
    .line 83
    const-string v28, "current_time"

    .line 84
    .line 85
    filled-new-array/range {v1 .. v30}, [Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v6

    .line 89
    const-string v4, "delete"

    .line 90
    .line 91
    const-string v5, "drop"

    .line 92
    .line 93
    const-string v0, "android_metadata"

    .line 94
    .line 95
    const-string v1, "select"

    .line 96
    .line 97
    const-string v2, "from"

    .line 98
    .line 99
    const-string v3, "where"

    .line 100
    .line 101
    invoke-static/range {v0 .. v6}, Lxaf;->u(Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;[Ljava/lang/Object;)Lxaf;

    .line 102
    .line 103
    .line 104
    move-result-object v0

    .line 105
    sput-object v0, Lmoh;->f:Lxaf;

    .line 106
    .line 107
    return-void
.end method

.method public constructor <init>()V
    .locals 3

    .line 1
    sget-object v0, Lldk;->p:Lldk;

    .line 2
    .line 3
    const-wide/16 v1, 0xa

    .line 4
    .line 5
    invoke-direct {p0, v0, v1, v2}, Lmnv;-><init>(Lldk;J)V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method private static c(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/List;)V
    .locals 4

    .line 1
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lldn;

    .line 16
    .line 17
    iget-object v1, v0, Lldn;->c:Ljava/lang/String;

    .line 18
    .line 19
    iget-object v2, v0, Lldn;->d:Laaxu;

    .line 20
    .line 21
    const/4 v3, 0x0

    .line 22
    new-array v3, v3, [Ljava/lang/String;

    .line 23
    .line 24
    invoke-interface {v2, v3}, Ljava/util/List;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v2

    .line 28
    check-cast v2, [Ljava/lang/String;

    .line 29
    .line 30
    :try_start_0
    iget-object v3, v0, Lldn;->b:Ljava/lang/String;

    .line 31
    .line 32
    invoke-virtual {p0, v3, v1, v2}, Landroid/database/sqlite/SQLiteDatabase;->delete(Ljava/lang/String;Ljava/lang/String;[Ljava/lang/String;)I
    :try_end_0
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 33
    .line 34
    .line 35
    goto :goto_0

    .line 36
    :catch_0
    move-exception p0

    .line 37
    iget-object p1, v0, Lldn;->b:Ljava/lang/String;

    .line 38
    .line 39
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    const-string v0, "DELETE_SQL_FIX"

    .line 44
    .line 45
    const-string v1, "Unable to execute delete on table "

    .line 46
    .line 47
    invoke-virtual {v1, p1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 48
    .line 49
    .line 50
    move-result-object p1

    .line 51
    invoke-static {v0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 52
    .line 53
    .line 54
    throw p0

    .line 55
    :cond_0
    return-void
.end method

.method private static d(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/List;)V
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-eqz v0, :cond_0

    .line 10
    .line 11
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lldo;

    .line 16
    .line 17
    iget-object v0, v0, Lldo;->b:Ljava/lang/String;

    .line 18
    .line 19
    invoke-static {v0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    const-string v1, "DROP TABLE IF EXISTS "

    .line 24
    .line 25
    invoke-virtual {v1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    :try_start_0
    invoke-virtual {p0, v0}, Landroid/database/sqlite/SQLiteDatabase;->execSQL(Ljava/lang/String;)V
    :try_end_0
    .catch Landroid/database/sqlite/SQLiteException; {:try_start_0 .. :try_end_0} :catch_0

    .line 30
    .line 31
    .line 32
    goto :goto_0

    .line 33
    :catch_0
    move-exception p0

    .line 34
    const-string p1, "Unable to execute query "

    .line 35
    .line 36
    invoke-virtual {p1, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    const-string v0, "DELETE_SQL_FIX"

    .line 41
    .line 42
    invoke-static {v0, p1}, Landroid/util/Log;->e(Ljava/lang/String;Ljava/lang/String;)I

    .line 43
    .line 44
    .line 45
    throw p0

    .line 46
    :cond_0
    return-void
.end method

.method private static e(Ljava/lang/String;Ljava/lang/String;)V
    .locals 3

    .line 1
    const-string v0, ": "

    .line 2
    .line 3
    if-eqz p0, :cond_1

    .line 4
    .line 5
    sget-object v1, Lmoh;->c:Ljava/util/regex/Pattern;

    .line 6
    .line 7
    invoke-virtual {v1, p0}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-virtual {v1}, Ljava/util/regex/Matcher;->matches()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_1

    .line 16
    .line 17
    invoke-static {p0}, Lwcs;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    const-string v2, "sqlite_"

    .line 22
    .line 23
    invoke-virtual {v1, v2}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    if-nez v2, :cond_0

    .line 28
    .line 29
    sget-object v2, Lmoh;->f:Lxaf;

    .line 30
    .line 31
    invoke-virtual {v2, v1}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result v1

    .line 35
    if-nez v1, :cond_0

    .line 36
    .line 37
    return-void

    .line 38
    :cond_0
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 39
    .line 40
    const-string v2, "Disallowed "

    .line 41
    .line 42
    invoke-static {p0, p1, v2, v0}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object p0

    .line 46
    invoke-direct {v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    throw v1

    .line 50
    :cond_1
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 51
    .line 52
    const-string v2, "Invalid "

    .line 53
    .line 54
    invoke-static {p0, p1, v2, v0}, La;->cu(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-direct {v1, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 59
    .line 60
    .line 61
    throw v1
.end method


# virtual methods
.method public final a(Lmoa;Lwrk;)Lmoa;
    .locals 16

    .line 1
    move-object/from16 v0, p1

    .line 2
    .line 3
    invoke-virtual/range {p2 .. p2}, Lwrk;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_18

    .line 8
    .line 9
    invoke-virtual/range {p2 .. p2}, Lwrk;->b()Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    check-cast v1, Lleb;

    .line 14
    .line 15
    iget v1, v1, Lleb;->c:I

    .line 16
    .line 17
    const/16 v2, 0xd

    .line 18
    .line 19
    if-ne v1, v2, :cond_18

    .line 20
    .line 21
    iget-object v1, v0, Lmoa;->b:Landroid/content/Context;

    .line 22
    .line 23
    invoke-virtual/range {p2 .. p2}, Lwrk;->b()Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v3

    .line 27
    check-cast v3, Lleb;

    .line 28
    .line 29
    iget v4, v3, Lleb;->c:I

    .line 30
    .line 31
    if-ne v4, v2, :cond_0

    .line 32
    .line 33
    iget-object v2, v3, Lleb;->d:Ljava/lang/Object;

    .line 34
    .line 35
    check-cast v2, Lldp;

    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget-object v2, Lldp;->a:Lldp;

    .line 39
    .line 40
    :goto_0
    iget-object v3, v2, Lldp;->c:Ljava/lang/String;

    .line 41
    .line 42
    if-eqz v3, :cond_17

    .line 43
    .line 44
    invoke-virtual {v3}, Ljava/lang/String;->isEmpty()Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    if-nez v4, :cond_17

    .line 49
    .line 50
    const-string v4, "."

    .line 51
    .line 52
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 53
    .line 54
    .line 55
    move-result v4

    .line 56
    if-nez v4, :cond_17

    .line 57
    .line 58
    const-string v4, ".."

    .line 59
    .line 60
    invoke-virtual {v3, v4}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    if-nez v4, :cond_17

    .line 65
    .line 66
    sget-char v4, Ljava/io/File;->separatorChar:C

    .line 67
    .line 68
    invoke-virtual {v3, v4}, Ljava/lang/String;->indexOf(I)I

    .line 69
    .line 70
    .line 71
    move-result v4

    .line 72
    const/4 v5, -0x1

    .line 73
    if-ne v4, v5, :cond_17

    .line 74
    .line 75
    const/4 v4, 0x0

    .line 76
    invoke-virtual {v3, v4}, Ljava/lang/String;->indexOf(I)I

    .line 77
    .line 78
    .line 79
    move-result v6

    .line 80
    if-ne v6, v5, :cond_17

    .line 81
    .line 82
    iget-boolean v3, v2, Lldp;->e:Z

    .line 83
    .line 84
    if-eqz v3, :cond_1

    .line 85
    .line 86
    invoke-static {v1}, La$$ExternalSyntheticApiModelOutline1;->m(Landroid/content/Context;)Landroid/content/Context;

    .line 87
    .line 88
    .line 89
    move-result-object v1

    .line 90
    :cond_1
    iget-object v3, v2, Lldp;->c:Ljava/lang/String;

    .line 91
    .line 92
    invoke-virtual {v1, v3}, Landroid/content/Context;->getDatabasePath(Ljava/lang/String;)Ljava/io/File;

    .line 93
    .line 94
    .line 95
    move-result-object v3

    .line 96
    invoke-virtual {v3}, Ljava/io/File;->exists()Z

    .line 97
    .line 98
    .line 99
    move-result v6

    .line 100
    if-eqz v6, :cond_15

    .line 101
    .line 102
    invoke-virtual {v3}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 103
    .line 104
    .line 105
    move-result-object v3

    .line 106
    const/4 v6, 0x0

    .line 107
    invoke-static {v3, v6, v4}, Landroid/database/sqlite/SQLiteDatabase;->openDatabase(Ljava/lang/String;Landroid/database/sqlite/SQLiteDatabase$CursorFactory;I)Landroid/database/sqlite/SQLiteDatabase;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    :try_start_0
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->getVersion()I

    .line 112
    .line 113
    .line 114
    move-result v6

    .line 115
    iget v7, v2, Lldp;->d:I

    .line 116
    .line 117
    if-eqz v7, :cond_2

    .line 118
    .line 119
    if-ne v7, v6, :cond_14

    .line 120
    .line 121
    :cond_2
    iget v6, v2, Lldp;->b:I

    .line 122
    .line 123
    invoke-static {v6}, La;->aw(I)I

    .line 124
    .line 125
    .line 126
    move-result v6
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 127
    const/4 v7, 0x1

    .line 128
    if-nez v6, :cond_3

    .line 129
    .line 130
    move v6, v7

    .line 131
    :cond_3
    add-int/lit8 v6, v6, -0x2

    .line 132
    .line 133
    if-eq v6, v7, :cond_13

    .line 134
    .line 135
    const/4 v1, 0x2

    .line 136
    const-string v8, "table name"

    .line 137
    .line 138
    if-eq v6, v1, :cond_7

    .line 139
    .line 140
    const/4 v1, 0x3

    .line 141
    if-ne v6, v1, :cond_6

    .line 142
    .line 143
    :try_start_1
    iget-object v1, v2, Lldp;->h:Laaxu;

    .line 144
    .line 145
    iget-boolean v2, v2, Lldp;->f:Z

    .line 146
    .line 147
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 148
    .line 149
    .line 150
    move-result v4

    .line 151
    xor-int/2addr v4, v7

    .line 152
    const-string v5, "No drop commands provided"

    .line 153
    .line 154
    invoke-static {v4, v5}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 155
    .line 156
    .line 157
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 158
    .line 159
    .line 160
    move-result-object v4

    .line 161
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 162
    .line 163
    .line 164
    move-result v5

    .line 165
    if-eqz v5, :cond_4

    .line 166
    .line 167
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 168
    .line 169
    .line 170
    move-result-object v5

    .line 171
    check-cast v5, Lldo;

    .line 172
    .line 173
    iget-object v5, v5, Lldo;->b:Ljava/lang/String;

    .line 174
    .line 175
    invoke-static {v5, v8}, Lmoh;->e(Ljava/lang/String;Ljava/lang/String;)V

    .line 176
    .line 177
    .line 178
    goto :goto_1

    .line 179
    :cond_4
    if-eqz v2, :cond_5

    .line 180
    .line 181
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->beginTransaction()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 182
    .line 183
    .line 184
    :try_start_2
    invoke-static {v3, v1}, Lmoh;->d(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/List;)V

    .line 185
    .line 186
    .line 187
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->setTransactionSuccessful()V
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 188
    .line 189
    .line 190
    :try_start_3
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 191
    .line 192
    .line 193
    goto/16 :goto_5

    .line 194
    .line 195
    :catchall_0
    move-exception v0

    .line 196
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 197
    .line 198
    .line 199
    throw v0

    .line 200
    :cond_5
    invoke-static {v3, v1}, Lmoh;->d(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/List;)V

    .line 201
    .line 202
    .line 203
    goto/16 :goto_5

    .line 204
    .line 205
    :cond_6
    new-instance v0, Ljava/lang/UnsupportedOperationException;

    .line 206
    .line 207
    const-string v1, "This command type is not supported"

    .line 208
    .line 209
    invoke-direct {v0, v1}, Ljava/lang/UnsupportedOperationException;-><init>(Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    throw v0

    .line 213
    :cond_7
    iget-object v1, v2, Lldp;->g:Laaxu;

    .line 214
    .line 215
    iget-boolean v2, v2, Lldp;->f:Z

    .line 216
    .line 217
    invoke-interface {v1}, Ljava/util/List;->isEmpty()Z

    .line 218
    .line 219
    .line 220
    move-result v6

    .line 221
    xor-int/2addr v6, v7

    .line 222
    const-string v9, "No delete commands provided"

    .line 223
    .line 224
    invoke-static {v6, v9}, Lwcs;->bi(ZLjava/lang/Object;)V

    .line 225
    .line 226
    .line 227
    invoke-interface {v1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 228
    .line 229
    .line 230
    move-result-object v6

    .line 231
    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 232
    .line 233
    .line 234
    move-result v9

    .line 235
    if-eqz v9, :cond_11

    .line 236
    .line 237
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 238
    .line 239
    .line 240
    move-result-object v9

    .line 241
    check-cast v9, Lldn;

    .line 242
    .line 243
    iget-object v10, v9, Lldn;->b:Ljava/lang/String;

    .line 244
    .line 245
    invoke-static {v10, v8}, Lmoh;->e(Ljava/lang/String;Ljava/lang/String;)V

    .line 246
    .line 247
    .line 248
    iget-object v10, v9, Lldn;->c:Ljava/lang/String;

    .line 249
    .line 250
    iget-object v9, v9, Lldn;->d:Laaxu;

    .line 251
    .line 252
    invoke-interface {v9}, Laaxu;->size()I

    .line 253
    .line 254
    .line 255
    move-result v9

    .line 256
    if-ltz v9, :cond_10

    .line 257
    .line 258
    const/16 v11, 0x29

    .line 259
    .line 260
    if-eqz v10, :cond_d

    .line 261
    .line 262
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 263
    .line 264
    .line 265
    move-result v12

    .line 266
    if-nez v12, :cond_d

    .line 267
    .line 268
    invoke-virtual {v10}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 269
    .line 270
    .line 271
    move-result-object v10

    .line 272
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 273
    .line 274
    .line 275
    move-result v12

    .line 276
    if-nez v12, :cond_c

    .line 277
    .line 278
    sget-object v12, Lmoh;->e:Ljava/util/regex/Pattern;

    .line 279
    .line 280
    invoke-virtual {v12, v10, v5}, Ljava/util/regex/Pattern;->split(Ljava/lang/CharSequence;I)[Ljava/lang/String;

    .line 281
    .line 282
    .line 283
    move-result-object v12

    .line 284
    array-length v13, v12

    .line 285
    move v14, v4

    .line 286
    :goto_3
    if-ge v14, v13, :cond_9

    .line 287
    .line 288
    aget-object v15, v12, v14

    .line 289
    .line 290
    sget-object v4, Lmoh;->d:Ljava/util/regex/Pattern;

    .line 291
    .line 292
    invoke-virtual {v15}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v5

    .line 296
    invoke-virtual {v4, v5}, Ljava/util/regex/Pattern;->matcher(Ljava/lang/CharSequence;)Ljava/util/regex/Matcher;

    .line 297
    .line 298
    .line 299
    move-result-object v4

    .line 300
    invoke-virtual {v4}, Ljava/util/regex/Matcher;->matches()Z

    .line 301
    .line 302
    .line 303
    move-result v5

    .line 304
    if-eqz v5, :cond_8

    .line 305
    .line 306
    invoke-virtual {v4, v7}, Ljava/util/regex/Matcher;->group(I)Ljava/lang/String;

    .line 307
    .line 308
    .line 309
    move-result-object v4

    .line 310
    invoke-static {v4}, Lwcs;->bA(Ljava/lang/Object;)V

    .line 311
    .line 312
    .line 313
    const-string v5, "column name"

    .line 314
    .line 315
    invoke-static {v4, v5}, Lmoh;->e(Ljava/lang/String;Ljava/lang/String;)V

    .line 316
    .line 317
    .line 318
    add-int/lit8 v14, v14, 0x1

    .line 319
    .line 320
    goto :goto_3

    .line 321
    :cond_8
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 322
    .line 323
    const-string v1, "Disallowed where_clause predicate: "

    .line 324
    .line 325
    invoke-static {v15}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 326
    .line 327
    .line 328
    move-result-object v2

    .line 329
    invoke-virtual {v1, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 330
    .line 331
    .line 332
    move-result-object v1

    .line 333
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 334
    .line 335
    .line 336
    throw v0

    .line 337
    :cond_9
    const/4 v4, 0x0

    .line 338
    const/4 v5, 0x0

    .line 339
    :goto_4
    invoke-virtual {v10}, Ljava/lang/String;->length()I

    .line 340
    .line 341
    .line 342
    move-result v12

    .line 343
    if-ge v4, v12, :cond_b

    .line 344
    .line 345
    invoke-virtual {v10, v4}, Ljava/lang/String;->charAt(I)C

    .line 346
    .line 347
    .line 348
    move-result v12

    .line 349
    const/16 v13, 0x3f

    .line 350
    .line 351
    if-ne v12, v13, :cond_a

    .line 352
    .line 353
    add-int/lit8 v5, v5, 0x1

    .line 354
    .line 355
    :cond_a
    add-int/lit8 v4, v4, 0x1

    .line 356
    .line 357
    goto :goto_4

    .line 358
    :cond_b
    if-eq v5, v9, :cond_e

    .line 359
    .line 360
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 361
    .line 362
    new-instance v1, Ljava/lang/StringBuilder;

    .line 363
    .line 364
    invoke-direct {v1}, Ljava/lang/StringBuilder;-><init>()V

    .line 365
    .line 366
    .line 367
    const-string v2, "Placeholder count ("

    .line 368
    .line 369
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 370
    .line 371
    .line 372
    invoke-virtual {v1, v5}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 373
    .line 374
    .line 375
    const-string v2, ") does not match where_args count ("

    .line 376
    .line 377
    invoke-virtual {v1, v2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 378
    .line 379
    .line 380
    invoke-virtual {v1, v9}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 381
    .line 382
    .line 383
    invoke-virtual {v1, v11}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 384
    .line 385
    .line 386
    invoke-virtual {v1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 387
    .line 388
    .line 389
    move-result-object v1

    .line 390
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 391
    .line 392
    .line 393
    throw v0

    .line 394
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 395
    .line 396
    const-string v1, "Blank where_clause is not allowed"

    .line 397
    .line 398
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 399
    .line 400
    .line 401
    throw v0

    .line 402
    :cond_d
    if-nez v9, :cond_f

    .line 403
    .line 404
    :cond_e
    const/4 v4, 0x0

    .line 405
    const/4 v5, -0x1

    .line 406
    goto/16 :goto_2

    .line 407
    .line 408
    :cond_f
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 409
    .line 410
    const-string v1, "where_args provided without a where_clause (count="

    .line 411
    .line 412
    invoke-static {v11, v9, v1}, La;->cm(BILjava/lang/String;)Ljava/lang/String;

    .line 413
    .line 414
    .line 415
    move-result-object v1

    .line 416
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 417
    .line 418
    .line 419
    throw v0

    .line 420
    :cond_10
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 421
    .line 422
    const-string v1, "Negative argCount: "

    .line 423
    .line 424
    invoke-static {v9, v1}, La;->cd(ILjava/lang/String;)Ljava/lang/String;

    .line 425
    .line 426
    .line 427
    move-result-object v1

    .line 428
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 429
    .line 430
    .line 431
    throw v0

    .line 432
    :cond_11
    if-eqz v2, :cond_12

    .line 433
    .line 434
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->beginTransaction()V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 435
    .line 436
    .line 437
    :try_start_4
    invoke-static {v3, v1}, Lmoh;->c(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/List;)V

    .line 438
    .line 439
    .line 440
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->setTransactionSuccessful()V
    :try_end_4
    .catchall {:try_start_4 .. :try_end_4} :catchall_1

    .line 441
    .line 442
    .line 443
    :try_start_5
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 444
    .line 445
    .line 446
    goto :goto_5

    .line 447
    :catchall_1
    move-exception v0

    .line 448
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->endTransaction()V

    .line 449
    .line 450
    .line 451
    throw v0

    .line 452
    :cond_12
    invoke-static {v3, v1}, Lmoh;->c(Landroid/database/sqlite/SQLiteDatabase;Ljava/util/List;)V

    .line 453
    .line 454
    .line 455
    goto :goto_5

    .line 456
    :cond_13
    iget-object v2, v2, Lldp;->c:Ljava/lang/String;

    .line 457
    .line 458
    invoke-virtual {v1, v2}, Landroid/content/Context;->deleteDatabase(Ljava/lang/String;)Z
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_2

    .line 459
    .line 460
    .line 461
    :cond_14
    :goto_5
    if-eqz v3, :cond_15

    .line 462
    .line 463
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->close()V

    .line 464
    .line 465
    .line 466
    :cond_15
    return-object v0

    .line 467
    :catchall_2
    move-exception v0

    .line 468
    move-object v1, v0

    .line 469
    if-eqz v3, :cond_16

    .line 470
    .line 471
    :try_start_6
    invoke-virtual {v3}, Landroid/database/sqlite/SQLiteDatabase;->close()V
    :try_end_6
    .catchall {:try_start_6 .. :try_end_6} :catchall_3

    .line 472
    .line 473
    .line 474
    goto :goto_6

    .line 475
    :catchall_3
    move-exception v0

    .line 476
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 477
    .line 478
    .line 479
    :cond_16
    :goto_6
    throw v1

    .line 480
    :cond_17
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 481
    .line 482
    .line 483
    move-result-object v0

    .line 484
    new-instance v1, Ljava/lang/IllegalArgumentException;

    .line 485
    .line 486
    const-string v2, "Invalid database name: "

    .line 487
    .line 488
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v0

    .line 492
    invoke-direct {v1, v0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 493
    .line 494
    .line 495
    throw v1

    .line 496
    :cond_18
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 497
    .line 498
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 499
    .line 500
    .line 501
    throw v0
.end method

.method public final b()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "DELETE_SQL_FIX"

    .line 2
    .line 3
    return-object p0
.end method
