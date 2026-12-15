.class public final Ltli;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Ljava/util/Set;

.field public static final c:Ljava/util/concurrent/atomic/AtomicBoolean;

.field public static final d:Ljava/util/concurrent/atomic/AtomicInteger;

.field public static volatile e:Ltln;

.field public static volatile f:Ljava/lang/String;

.field public static volatile g:Ljava/lang/String;

.field public static final h:Ljava/util/concurrent/Executor;

.field public static final u:Lswn;

.field private static final v:Ltlf;


# instance fields
.field public final i:Landroid/content/Context;

.field public j:Ljava/io/OutputStream;

.field public k:Ljava/io/OutputStream;

.field public l:Ljava/io/File;

.field public m:Ljava/io/File;

.field public n:J

.field public final o:Ljava/util/List;

.field public final p:Ljava/util/List;

.field public final q:Ljava/util/List;

.field public final r:Ljava/util/List;

.field public volatile s:Ltlg;

.field public t:Lj$/time/Instant;

.field private volatile w:Z


# direct methods
.method static constructor <clinit>()V
    .locals 5

    .line 1
    new-instance v0, Lswn;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    sput-object v0, Ltli;->u:Lswn;

    .line 7
    .line 8
    const-string v0, "com/google/android/libraries/inputmethod/voice/utils/DictationDebugAudioDumper"

    .line 9
    .line 10
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    sput-object v0, Ltli;->a:Lxhg;

    .line 15
    .line 16
    const-string v0, ".oga"

    .line 17
    .line 18
    const-string v1, ".m4a"

    .line 19
    .line 20
    const-string v2, ".wav"

    .line 21
    .line 22
    const-string v3, ".opus"

    .line 23
    .line 24
    const-string v4, ".ogg"

    .line 25
    .line 26
    filled-new-array {v2, v3, v4, v0, v1}, [Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    invoke-static {v0}, Lzws;->T([Ljava/lang/Object;)Ljava/util/Set;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    sput-object v0, Ltli;->b:Ljava/util/Set;

    .line 35
    .line 36
    new-instance v0, Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicBoolean;-><init>(Z)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Ltli;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 43
    .line 44
    new-instance v0, Ljava/util/concurrent/atomic/AtomicInteger;

    .line 45
    .line 46
    invoke-direct {v0, v1}, Ljava/util/concurrent/atomic/AtomicInteger;-><init>(I)V

    .line 47
    .line 48
    .line 49
    sput-object v0, Ltli;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 50
    .line 51
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 52
    .line 53
    .line 54
    move-result-object v0

    .line 55
    invoke-virtual {v0}, Lnqa;->c()Lycf;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    sput-object v0, Ltli;->h:Ljava/util/concurrent/Executor;

    .line 60
    .line 61
    new-instance v1, Ltlf;

    .line 62
    .line 63
    invoke-direct {v1}, Ljava/lang/Object;-><init>()V

    .line 64
    .line 65
    .line 66
    sput-object v1, Ltli;->v:Ltlf;

    .line 67
    .line 68
    invoke-virtual {v1, v0}, Lpmi;->f(Ljava/util/concurrent/Executor;)V

    .line 69
    .line 70
    .line 71
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 2

    .line 1
    const-string v0, "context"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p1, p0, Ltli;->i:Landroid/content/Context;

    .line 10
    .line 11
    new-instance p1, Ljava/util/ArrayList;

    .line 12
    .line 13
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Ltli;->o:Ljava/util/List;

    .line 17
    .line 18
    new-instance p1, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object p1, p0, Ltli;->p:Ljava/util/List;

    .line 24
    .line 25
    new-instance p1, Ljava/util/ArrayList;

    .line 26
    .line 27
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object p1, p0, Ltli;->q:Ljava/util/List;

    .line 31
    .line 32
    new-instance p1, Ljava/util/ArrayList;

    .line 33
    .line 34
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 35
    .line 36
    .line 37
    iput-object p1, p0, Ltli;->r:Ljava/util/List;

    .line 38
    .line 39
    new-instance p1, Ltlg;

    .line 40
    .line 41
    const/4 v0, 0x0

    .line 42
    const/4 v1, 0x0

    .line 43
    invoke-direct {p1, v0, v1}, Ltlg;-><init>(Lpgo;Z)V

    .line 44
    .line 45
    .line 46
    iput-object p1, p0, Ltli;->s:Ltlg;

    .line 47
    .line 48
    return-void
.end method

.method public static final e()Z
    .locals 1

    .line 1
    sget-object v0, Ltli;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/concurrent/atomic/AtomicBoolean;->get()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    return v0
.end method


# virtual methods
.method public final a(Z)Lycb;
    .locals 2

    .line 1
    iget-boolean v0, p0, Ltli;->w:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lybx;->a:Lycb;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 v0, 0x0

    .line 9
    iput-boolean v0, p0, Ltli;->w:Z

    .line 10
    .line 11
    new-instance v0, Lefj;

    .line 12
    .line 13
    const/16 v1, 0xf

    .line 14
    .line 15
    invoke-direct {v0, p0, p1, v1}, Lefj;-><init>(Ljava/lang/Object;ZI)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Ltli;->h:Ljava/util/concurrent/Executor;

    .line 19
    .line 20
    invoke-static {v0, p0}, Lxku;->al(Ljava/lang/Runnable;Ljava/util/concurrent/Executor;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    :goto_0
    return-object p0
.end method

.method public final b(Lpgo;Z)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Ltli;->w:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Ltli;->h:Ljava/util/concurrent/Executor;

    .line 6
    .line 7
    new-instance v1, Lfjf;

    .line 8
    .line 9
    const/16 v2, 0xf

    .line 10
    .line 11
    invoke-direct {v1, p0, p1, p2, v2}, Lfjf;-><init>(Ljava/lang/Object;Ljava/lang/Object;ZI)V

    .line 12
    .line 13
    .line 14
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final c(Ljava/lang/String;Ltln;)V
    .locals 3

    .line 1
    invoke-static {}, Lpmj;->c()Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v1, p0, Ltli;->i:Landroid/content/Context;

    .line 8
    .line 9
    invoke-static {v1, v0}, Lodi;->I(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    if-eqz v1, :cond_0

    .line 14
    .line 15
    sget-object p0, Ltli;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    const/16 p1, 0x98

    .line 22
    .line 23
    const-string p2, "DictationDebugAudioDumper.kt"

    .line 24
    .line 25
    const-string v0, "com/google/android/libraries/inputmethod/voice/utils/DictationDebugAudioDumper"

    .line 26
    .line 27
    const-string v1, "startIfEnabled"

    .line 28
    .line 29
    invoke-interface {p0, v0, v1, p1, p2}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const-string p1, "SAK feedback: DictationDebugAudioDumper: startIfEnabled() returned early because internal field is active"

    .line 36
    .line 37
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    goto :goto_1

    .line 41
    :cond_0
    sget-object v1, Ltli;->c:Ljava/util/concurrent/atomic/AtomicBoolean;

    .line 42
    .line 43
    const/4 v2, 0x1

    .line 44
    invoke-virtual {v1, v2}, Ljava/util/concurrent/atomic/AtomicBoolean;->getAndSet(Z)Z

    .line 45
    .line 46
    .line 47
    move-result v1

    .line 48
    xor-int/2addr v1, v2

    .line 49
    sput-object p2, Ltli;->e:Ltln;

    .line 50
    .line 51
    invoke-virtual {p0}, Ltli;->f()Z

    .line 52
    .line 53
    .line 54
    move-result p2

    .line 55
    if-eqz p2, :cond_2

    .line 56
    .line 57
    iput-boolean v2, p0, Ltli;->w:Z

    .line 58
    .line 59
    if-eqz v0, :cond_1

    .line 60
    .line 61
    iget-object p2, v0, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 62
    .line 63
    goto :goto_0

    .line 64
    :cond_1
    const/4 p2, 0x0

    .line 65
    :goto_0
    sget-object v0, Ltli;->h:Ljava/util/concurrent/Executor;

    .line 66
    .line 67
    new-instance v2, Ltle;

    .line 68
    .line 69
    invoke-direct {v2, v1, p0, p1, p2}, Ltle;-><init>(ZLtli;Ljava/lang/String;Ljava/lang/String;)V

    .line 70
    .line 71
    .line 72
    invoke-interface {v0, v2}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 73
    .line 74
    .line 75
    :cond_2
    :goto_1
    return-void
.end method

.method public final d(Z)V
    .locals 26

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    iget-object v2, v1, Ltli;->l:Ljava/io/File;

    .line 4
    .line 5
    iget-object v3, v1, Ltli;->m:Ljava/io/File;

    .line 6
    .line 7
    iget-object v0, v1, Ltli;->j:Ljava/io/OutputStream;

    .line 8
    .line 9
    iget-object v4, v1, Ltli;->k:Ljava/io/OutputStream;

    .line 10
    .line 11
    if-nez v0, :cond_0

    .line 12
    .line 13
    if-eqz v4, :cond_12

    .line 14
    .line 15
    :cond_0
    sget-object v5, Ltli;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v6

    .line 21
    const/16 v7, 0x12e

    .line 22
    .line 23
    const-string v8, "com/google/android/libraries/inputmethod/voice/utils/DictationDebugAudioDumper"

    .line 24
    .line 25
    const-string v9, "stopInternal"

    .line 26
    .line 27
    const-string v10, "DictationDebugAudioDumper.kt"

    .line 28
    .line 29
    invoke-interface {v6, v8, v9, v7, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v6

    .line 33
    check-cast v6, Lxhd;

    .line 34
    .line 35
    const-string v7, "Stopping audio dumper."

    .line 36
    .line 37
    invoke-interface {v6, v7}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    if-nez p1, :cond_8

    .line 41
    .line 42
    if-eqz v3, :cond_8

    .line 43
    .line 44
    if-eqz v4, :cond_8

    .line 45
    .line 46
    :try_start_0
    iget-object v14, v1, Ltli;->q:Ljava/util/List;

    .line 47
    .line 48
    iget-object v15, v1, Ltli;->s:Ltlg;

    .line 49
    .line 50
    iget-object v15, v15, Ltlg;->a:Lpgo;

    .line 51
    .line 52
    iget-object v7, v1, Ltli;->s:Ltlg;

    .line 53
    .line 54
    iget-boolean v7, v7, Ltlg;->b:Z

    .line 55
    .line 56
    sget-object v17, Ltli;->d:Ljava/util/concurrent/atomic/AtomicInteger;

    .line 57
    .line 58
    invoke-virtual/range {v17 .. v17}, Ljava/util/concurrent/atomic/AtomicInteger;->get()I

    .line 59
    .line 60
    .line 61
    move-result v11

    .line 62
    iget-object v12, v1, Ltli;->t:Lj$/time/Instant;

    .line 63
    .line 64
    iget-object v13, v1, Ltli;->o:Ljava/util/List;

    .line 65
    .line 66
    iget-object v6, v1, Ltli;->p:Ljava/util/List;

    .line 67
    .line 68
    move-object/from16 v19, v0

    .line 69
    .line 70
    iget-object v0, v1, Ltli;->r:Ljava/util/List;

    .line 71
    .line 72
    sget-object v20, Ltlx;->a:Ltlx;

    .line 73
    .line 74
    if-eqz v12, :cond_1

    .line 75
    .line 76
    const-string v20, "yyyy-MM-dd HH:mm:ss.SSS Z"

    .line 77
    .line 78
    move-object/from16 v21, v0

    .line 79
    .line 80
    invoke-static/range {v20 .. v20}, Lj$/time/format/DateTimeFormatter;->ofPattern(Ljava/lang/String;)Lj$/time/format/DateTimeFormatter;

    .line 81
    .line 82
    .line 83
    move-result-object v0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 84
    move-object/from16 v20, v3

    .line 85
    .line 86
    :try_start_1
    invoke-static {}, Lj$/time/ZoneId;->systemDefault()Lj$/time/ZoneId;

    .line 87
    .line 88
    .line 89
    move-result-object v3

    .line 90
    invoke-virtual {v0, v3}, Lj$/time/format/DateTimeFormatter;->withZone(Lj$/time/ZoneId;)Lj$/time/format/DateTimeFormatter;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    invoke-virtual {v0, v12}, Lj$/time/format/DateTimeFormatter;->format(Lj$/time/temporal/TemporalAccessor;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object v0

    .line 98
    goto :goto_0

    .line 99
    :cond_1
    move-object/from16 v21, v0

    .line 100
    .line 101
    move-object/from16 v20, v3

    .line 102
    .line 103
    const/4 v0, 0x0

    .line 104
    :goto_0
    new-instance v3, Lorg/json/JSONObject;

    .line 105
    .line 106
    invoke-direct {v3}, Lorg/json/JSONObject;-><init>()V

    .line 107
    .line 108
    .line 109
    const-string v12, "id"

    .line 110
    .line 111
    invoke-virtual {v3, v12, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;I)Lorg/json/JSONObject;

    .line 112
    .line 113
    .line 114
    if-eqz v7, :cond_2

    .line 115
    .line 116
    if-eqz v15, :cond_3

    .line 117
    .line 118
    const-string v7, "textBeforeCursor"

    .line 119
    .line 120
    invoke-virtual {v15}, Lpgo;->o()Ljava/lang/CharSequence;

    .line 121
    .line 122
    .line 123
    move-result-object v11

    .line 124
    invoke-virtual {v11}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object v11

    .line 128
    invoke-virtual {v3, v7, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 129
    .line 130
    .line 131
    const-string v7, "textSelected"

    .line 132
    .line 133
    invoke-virtual {v15}, Lpgo;->m()Ljava/lang/CharSequence;

    .line 134
    .line 135
    .line 136
    move-result-object v11

    .line 137
    invoke-virtual {v11}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 138
    .line 139
    .line 140
    move-result-object v11

    .line 141
    invoke-virtual {v3, v7, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 142
    .line 143
    .line 144
    const-string v7, "textAfterCursor"

    .line 145
    .line 146
    invoke-virtual {v15}, Lpgo;->n()Ljava/lang/CharSequence;

    .line 147
    .line 148
    .line 149
    move-result-object v11

    .line 150
    invoke-virtual {v11}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 151
    .line 152
    .line 153
    move-result-object v11

    .line 154
    invoke-virtual {v3, v7, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 155
    .line 156
    .line 157
    goto :goto_1

    .line 158
    :cond_2
    if-eqz v15, :cond_3

    .line 159
    .line 160
    const-string v7, "surroundingText"

    .line 161
    .line 162
    iget-object v11, v15, Lpgo;->b:Ljava/lang/CharSequence;

    .line 163
    .line 164
    invoke-virtual {v11}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object v11

    .line 168
    invoke-virtual {v3, v7, v11}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 169
    .line 170
    .line 171
    :cond_3
    :goto_1
    if-eqz v0, :cond_4

    .line 172
    .line 173
    const-string v7, "session_start_timestamp"

    .line 174
    .line 175
    invoke-virtual {v3, v7, v0}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 176
    .line 177
    .line 178
    :cond_4
    const-string v0, "recognized_segments"

    .line 179
    .line 180
    invoke-static {v14}, Ltlx;->a(Ljava/util/List;)Lorg/json/JSONArray;

    .line 181
    .line 182
    .line 183
    move-result-object v7

    .line 184
    invoke-virtual {v3, v0, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 185
    .line 186
    .line 187
    invoke-interface {v13}, Ljava/util/Collection;->isEmpty()Z

    .line 188
    .line 189
    .line 190
    move-result v0

    .line 191
    if-nez v0, :cond_5

    .line 192
    .line 193
    const-string v0, "unbiased_segments"

    .line 194
    .line 195
    invoke-static {v13}, Ltlx;->a(Ljava/util/List;)Lorg/json/JSONArray;

    .line 196
    .line 197
    .line 198
    move-result-object v7

    .line 199
    invoke-virtual {v3, v0, v7}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 200
    .line 201
    .line 202
    :cond_5
    invoke-interface {v6}, Ljava/util/Collection;->isEmpty()Z

    .line 203
    .line 204
    .line 205
    move-result v0

    .line 206
    if-nez v0, :cond_6

    .line 207
    .line 208
    const-string v0, "biased_segments"

    .line 209
    .line 210
    invoke-static {v6}, Ltlx;->a(Ljava/util/List;)Lorg/json/JSONArray;

    .line 211
    .line 212
    .line 213
    move-result-object v6

    .line 214
    invoke-virtual {v3, v0, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 215
    .line 216
    .line 217
    :cond_6
    invoke-interface/range {v21 .. v21}, Ljava/util/Collection;->isEmpty()Z

    .line 218
    .line 219
    .line 220
    move-result v0

    .line 221
    if-nez v0, :cond_7

    .line 222
    .line 223
    const-string v0, "personalized_segments"

    .line 224
    .line 225
    invoke-static/range {v21 .. v21}, Ltlx;->a(Ljava/util/List;)Lorg/json/JSONArray;

    .line 226
    .line 227
    .line 228
    move-result-object v6

    .line 229
    invoke-virtual {v3, v0, v6}, Lorg/json/JSONObject;->put(Ljava/lang/String;Ljava/lang/Object;)Lorg/json/JSONObject;

    .line 230
    .line 231
    .line 232
    :cond_7
    const/4 v0, 0x2

    .line 233
    invoke-virtual {v3, v0}, Lorg/json/JSONObject;->toString(I)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v3

    .line 237
    const-string v0, "toString(...)"

    .line 238
    .line 239
    invoke-static {v3, v0}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 240
    .line 241
    .line 242
    sget-object v0, Ljava/nio/charset/StandardCharsets;->UTF_8:Ljava/nio/charset/Charset;

    .line 243
    .line 244
    const-string v6, "UTF_8"

    .line 245
    .line 246
    invoke-static {v0, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 247
    .line 248
    .line 249
    invoke-virtual {v3, v0}, Ljava/lang/String;->getBytes(Ljava/nio/charset/Charset;)[B

    .line 250
    .line 251
    .line 252
    move-result-object v0

    .line 253
    const-string v3, "getBytes(...)"

    .line 254
    .line 255
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {v4, v0}, Ljava/io/OutputStream;->write([B)V

    .line 259
    .line 260
    .line 261
    goto :goto_2

    .line 262
    :catch_0
    move-exception v0

    .line 263
    move-object/from16 v20, v3

    .line 264
    .line 265
    goto/16 :goto_5

    .line 266
    .line 267
    :cond_8
    move-object/from16 v19, v0

    .line 268
    .line 269
    move-object/from16 v20, v3

    .line 270
    .line 271
    :goto_2
    if-eqz v19, :cond_9

    .line 272
    .line 273
    invoke-virtual/range {v19 .. v19}, Ljava/io/OutputStream;->close()V

    .line 274
    .line 275
    .line 276
    :cond_9
    if-eqz v4, :cond_a

    .line 277
    .line 278
    invoke-virtual {v4}, Ljava/io/OutputStream;->close()V

    .line 279
    .line 280
    .line 281
    :cond_a
    if-eqz p1, :cond_d

    .line 282
    .line 283
    invoke-virtual {v5}, Lxgw;->b()Lxhu;

    .line 284
    .line 285
    .line 286
    move-result-object v0

    .line 287
    const/16 v3, 0x142

    .line 288
    .line 289
    invoke-interface {v0, v8, v9, v3, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 290
    .line 291
    .line 292
    move-result-object v0

    .line 293
    check-cast v0, Lxhd;

    .line 294
    .line 295
    const-string v3, "Audio dumper stopped due to error, deleting files."

    .line 296
    .line 297
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 298
    .line 299
    .line 300
    if-eqz v2, :cond_b

    .line 301
    .line 302
    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    .line 303
    .line 304
    .line 305
    :cond_b
    if-eqz v20, :cond_c

    .line 306
    .line 307
    invoke-virtual/range {v20 .. v20}, Ljava/io/File;->delete()Z
    :try_end_1
    .catch Ljava/io/IOException; {:try_start_1 .. :try_end_1} :catch_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_2

    .line 308
    .line 309
    .line 310
    :cond_c
    const/4 v2, 0x0

    .line 311
    iput-object v2, v1, Ltli;->j:Ljava/io/OutputStream;

    .line 312
    .line 313
    iput-object v2, v1, Ltli;->k:Ljava/io/OutputStream;

    .line 314
    .line 315
    const-wide/16 v3, 0x0

    .line 316
    .line 317
    iput-wide v3, v1, Ltli;->n:J

    .line 318
    .line 319
    iget-object v0, v1, Ltli;->o:Ljava/util/List;

    .line 320
    .line 321
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 322
    .line 323
    .line 324
    iget-object v0, v1, Ltli;->p:Ljava/util/List;

    .line 325
    .line 326
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 327
    .line 328
    .line 329
    iget-object v0, v1, Ltli;->q:Ljava/util/List;

    .line 330
    .line 331
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 332
    .line 333
    .line 334
    iget-object v0, v1, Ltli;->r:Ljava/util/List;

    .line 335
    .line 336
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 337
    .line 338
    .line 339
    iput-object v2, v1, Ltli;->l:Ljava/io/File;

    .line 340
    .line 341
    iput-object v2, v1, Ltli;->m:Ljava/io/File;

    .line 342
    .line 343
    new-instance v0, Ltlg;

    .line 344
    .line 345
    const/4 v3, 0x0

    .line 346
    invoke-direct {v0, v2, v3}, Ltlg;-><init>(Lpgo;Z)V

    .line 347
    .line 348
    .line 349
    goto/16 :goto_7

    .line 350
    .line 351
    :cond_d
    if-eqz v2, :cond_f

    .line 352
    .line 353
    if-eqz v19, :cond_f

    .line 354
    .line 355
    :try_start_2
    invoke-virtual {v2}, Ljava/io/File;->getName()Ljava/lang/String;

    .line 356
    .line 357
    .line 358
    move-result-object v0

    .line 359
    const-string v3, "getName(...)"

    .line 360
    .line 361
    invoke-static {v0, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 362
    .line 363
    .line 364
    const-string v3, ".wav"

    .line 365
    .line 366
    const/4 v6, 0x0

    .line 367
    invoke-static {v0, v3, v6}, Lacyo;->W(Ljava/lang/String;Ljava/lang/String;Z)Z

    .line 368
    .line 369
    .line 370
    move-result v0

    .line 371
    if-eqz v0, :cond_e

    .line 372
    .line 373
    iget-wide v6, v1, Ltli;->n:J

    .line 374
    .line 375
    const-wide/16 v11, 0x24

    .line 376
    .line 377
    add-long/2addr v11, v6

    .line 378
    long-to-int v0, v11

    .line 379
    int-to-byte v0, v0

    .line 380
    const/16 v3, 0x8

    .line 381
    .line 382
    shr-long v13, v11, v3

    .line 383
    .line 384
    long-to-int v13, v13

    .line 385
    int-to-byte v13, v13

    .line 386
    const/16 v14, 0x10

    .line 387
    .line 388
    move/from16 p1, v3

    .line 389
    .line 390
    move-object v15, v4

    .line 391
    shr-long v3, v11, v14

    .line 392
    .line 393
    long-to-int v3, v3

    .line 394
    int-to-byte v3, v3

    .line 395
    const/16 v4, 0x18

    .line 396
    .line 397
    shr-long/2addr v11, v4

    .line 398
    long-to-int v11, v11

    .line 399
    int-to-byte v11, v11

    .line 400
    long-to-int v12, v6

    .line 401
    int-to-byte v12, v12

    .line 402
    move/from16 v21, v4

    .line 403
    .line 404
    move-object/from16 v19, v5

    .line 405
    .line 406
    shr-long v4, v6, p1

    .line 407
    .line 408
    long-to-int v4, v4

    .line 409
    int-to-byte v4, v4

    .line 410
    move v5, v14

    .line 411
    move-object/from16 v22, v15

    .line 412
    .line 413
    shr-long v14, v6, v5

    .line 414
    .line 415
    long-to-int v14, v14

    .line 416
    int-to-byte v14, v14

    .line 417
    shr-long v6, v6, v21

    .line 418
    .line 419
    long-to-int v6, v6

    .line 420
    int-to-byte v6, v6

    .line 421
    const/16 v7, 0x2c

    .line 422
    .line 423
    new-array v15, v7, [B

    .line 424
    .line 425
    const/16 v23, 0x52

    .line 426
    .line 427
    const/16 v16, 0x0

    .line 428
    .line 429
    aput-byte v23, v15, v16

    .line 430
    .line 431
    const/16 v23, 0x1

    .line 432
    .line 433
    const/16 v24, 0x49

    .line 434
    .line 435
    aput-byte v24, v15, v23

    .line 436
    .line 437
    const/16 v24, 0x46

    .line 438
    .line 439
    const/16 v18, 0x2

    .line 440
    .line 441
    aput-byte v24, v15, v18

    .line 442
    .line 443
    const/16 v25, 0x3

    .line 444
    .line 445
    aput-byte v24, v15, v25

    .line 446
    .line 447
    const/16 v24, 0x4

    .line 448
    .line 449
    aput-byte v0, v15, v24

    .line 450
    .line 451
    const/4 v0, 0x5

    .line 452
    aput-byte v13, v15, v0

    .line 453
    .line 454
    const/4 v0, 0x6

    .line 455
    aput-byte v3, v15, v0

    .line 456
    .line 457
    const/4 v0, 0x7

    .line 458
    aput-byte v11, v15, v0

    .line 459
    .line 460
    const/16 v0, 0x57

    .line 461
    .line 462
    aput-byte v0, v15, p1

    .line 463
    .line 464
    const/16 v0, 0x9

    .line 465
    .line 466
    const/16 v3, 0x41

    .line 467
    .line 468
    aput-byte v3, v15, v0

    .line 469
    .line 470
    const/16 v0, 0xa

    .line 471
    .line 472
    const/16 v3, 0x56

    .line 473
    .line 474
    aput-byte v3, v15, v0

    .line 475
    .line 476
    const/16 v0, 0xb

    .line 477
    .line 478
    const/16 v3, 0x45

    .line 479
    .line 480
    aput-byte v3, v15, v0

    .line 481
    .line 482
    const/16 v0, 0xc

    .line 483
    .line 484
    const/16 v3, 0x66

    .line 485
    .line 486
    aput-byte v3, v15, v0

    .line 487
    .line 488
    const/16 v0, 0xd

    .line 489
    .line 490
    const/16 v3, 0x6d

    .line 491
    .line 492
    aput-byte v3, v15, v0

    .line 493
    .line 494
    const/16 v0, 0xe

    .line 495
    .line 496
    const/16 v3, 0x74

    .line 497
    .line 498
    aput-byte v3, v15, v0

    .line 499
    .line 500
    const/16 v0, 0xf

    .line 501
    .line 502
    const/16 v11, 0x20

    .line 503
    .line 504
    aput-byte v11, v15, v0

    .line 505
    .line 506
    aput-byte v5, v15, v5

    .line 507
    .line 508
    const/16 v0, 0x11

    .line 509
    .line 510
    const/16 v16, 0x0

    .line 511
    .line 512
    aput-byte v16, v15, v0

    .line 513
    .line 514
    const/16 v0, 0x12

    .line 515
    .line 516
    aput-byte v16, v15, v0

    .line 517
    .line 518
    const/16 v0, 0x13

    .line 519
    .line 520
    aput-byte v16, v15, v0

    .line 521
    .line 522
    const/16 v0, 0x14

    .line 523
    .line 524
    aput-byte v23, v15, v0

    .line 525
    .line 526
    const/16 v0, 0x15

    .line 527
    .line 528
    aput-byte v16, v15, v0

    .line 529
    .line 530
    const/16 v0, 0x16

    .line 531
    .line 532
    aput-byte v23, v15, v0

    .line 533
    .line 534
    const/16 v0, 0x17

    .line 535
    .line 536
    aput-byte v16, v15, v0

    .line 537
    .line 538
    const/16 v0, -0x80

    .line 539
    .line 540
    aput-byte v0, v15, v21

    .line 541
    .line 542
    const/16 v0, 0x19

    .line 543
    .line 544
    const/16 v13, 0x3e

    .line 545
    .line 546
    aput-byte v13, v15, v0

    .line 547
    .line 548
    const/16 v0, 0x1a

    .line 549
    .line 550
    aput-byte v16, v15, v0

    .line 551
    .line 552
    const/16 v0, 0x1b

    .line 553
    .line 554
    aput-byte v16, v15, v0

    .line 555
    .line 556
    const/16 v0, 0x1c

    .line 557
    .line 558
    aput-byte v16, v15, v0

    .line 559
    .line 560
    const/16 v0, 0x1d

    .line 561
    .line 562
    const/16 v13, 0x7d

    .line 563
    .line 564
    aput-byte v13, v15, v0

    .line 565
    .line 566
    const/16 v0, 0x1e

    .line 567
    .line 568
    aput-byte v16, v15, v0

    .line 569
    .line 570
    const/16 v0, 0x1f

    .line 571
    .line 572
    aput-byte v16, v15, v0

    .line 573
    .line 574
    const/16 v18, 0x2

    .line 575
    .line 576
    aput-byte v18, v15, v11

    .line 577
    .line 578
    const/16 v0, 0x21

    .line 579
    .line 580
    aput-byte v16, v15, v0

    .line 581
    .line 582
    const/16 v0, 0x22

    .line 583
    .line 584
    aput-byte v5, v15, v0

    .line 585
    .line 586
    const/16 v0, 0x23

    .line 587
    .line 588
    aput-byte v16, v15, v0

    .line 589
    .line 590
    const/16 v0, 0x24

    .line 591
    .line 592
    const/16 v5, 0x64

    .line 593
    .line 594
    aput-byte v5, v15, v0

    .line 595
    .line 596
    const/16 v0, 0x25

    .line 597
    .line 598
    const/16 v5, 0x61

    .line 599
    .line 600
    aput-byte v5, v15, v0

    .line 601
    .line 602
    const/16 v0, 0x26

    .line 603
    .line 604
    aput-byte v3, v15, v0

    .line 605
    .line 606
    const/16 v0, 0x27

    .line 607
    .line 608
    aput-byte v5, v15, v0

    .line 609
    .line 610
    const/16 v0, 0x28

    .line 611
    .line 612
    aput-byte v12, v15, v0

    .line 613
    .line 614
    const/16 v0, 0x29

    .line 615
    .line 616
    aput-byte v4, v15, v0

    .line 617
    .line 618
    const/16 v0, 0x2a

    .line 619
    .line 620
    aput-byte v14, v15, v0

    .line 621
    .line 622
    const/16 v0, 0x2b

    .line 623
    .line 624
    aput-byte v6, v15, v0

    .line 625
    .line 626
    new-instance v3, Ljava/io/RandomAccessFile;

    .line 627
    .line 628
    const-string v0, "rw"

    .line 629
    .line 630
    invoke-direct {v3, v2, v0}, Ljava/io/RandomAccessFile;-><init>(Ljava/io/File;Ljava/lang/String;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_1
    .catchall {:try_start_2 .. :try_end_2} :catchall_2

    .line 631
    .line 632
    .line 633
    const-wide/16 v4, 0x0

    .line 634
    .line 635
    :try_start_3
    invoke-virtual {v3, v4, v5}, Ljava/io/RandomAccessFile;->seek(J)V

    .line 636
    .line 637
    .line 638
    const/4 v6, 0x0

    .line 639
    invoke-virtual {v3, v15, v6, v7}, Ljava/io/RandomAccessFile;->write([BII)V
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_0

    .line 640
    .line 641
    .line 642
    const/4 v4, 0x0

    .line 643
    :try_start_4
    invoke-static {v3, v4}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_1
    .catchall {:try_start_4 .. :try_end_4} :catchall_2

    .line 644
    .line 645
    .line 646
    goto :goto_3

    .line 647
    :catchall_0
    move-exception v0

    .line 648
    move-object v4, v0

    .line 649
    :try_start_5
    throw v4
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_1

    .line 650
    :catchall_1
    move-exception v0

    .line 651
    :try_start_6
    invoke-static {v3, v4}, Lzws;->x(Ljava/io/Closeable;Ljava/lang/Throwable;)V

    .line 652
    .line 653
    .line 654
    throw v0

    .line 655
    :cond_e
    move-object/from16 v22, v4

    .line 656
    .line 657
    move-object/from16 v19, v5

    .line 658
    .line 659
    :goto_3
    invoke-virtual/range {v19 .. v19}, Lxgw;->b()Lxhu;

    .line 660
    .line 661
    .line 662
    move-result-object v0

    .line 663
    const/16 v3, 0x152

    .line 664
    .line 665
    invoke-interface {v0, v8, v9, v3, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 666
    .line 667
    .line 668
    move-result-object v0

    .line 669
    check-cast v0, Lxhd;

    .line 670
    .line 671
    const-string v3, "Audio dumper stopped, file finalized: %s"

    .line 672
    .line 673
    invoke-virtual {v2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 674
    .line 675
    .line 676
    move-result-object v4

    .line 677
    invoke-interface {v0, v3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 678
    .line 679
    .line 680
    goto :goto_4

    .line 681
    :cond_f
    move-object/from16 v22, v4

    .line 682
    .line 683
    move-object/from16 v19, v5

    .line 684
    .line 685
    :goto_4
    if-eqz v20, :cond_11

    .line 686
    .line 687
    if-eqz v22, :cond_11

    .line 688
    .line 689
    invoke-virtual/range {v19 .. v19}, Lxgw;->b()Lxhu;

    .line 690
    .line 691
    .line 692
    move-result-object v0

    .line 693
    const/16 v3, 0x157

    .line 694
    .line 695
    invoke-interface {v0, v8, v9, v3, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 696
    .line 697
    .line 698
    move-result-object v0

    .line 699
    check-cast v0, Lxhd;

    .line 700
    .line 701
    const-string v3, "Transcription dumper stopped, file finalized: %s"

    .line 702
    .line 703
    invoke-virtual/range {v20 .. v20}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 704
    .line 705
    .line 706
    move-result-object v4

    .line 707
    invoke-interface {v0, v3, v4}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_1
    .catchall {:try_start_6 .. :try_end_6} :catchall_2

    .line 708
    .line 709
    .line 710
    goto :goto_6

    .line 711
    :catch_1
    move-exception v0

    .line 712
    :goto_5
    :try_start_7
    sget-object v3, Ltli;->a:Lxhg;

    .line 713
    .line 714
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 715
    .line 716
    .line 717
    move-result-object v3

    .line 718
    check-cast v3, Lxhd;

    .line 719
    .line 720
    invoke-interface {v3, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 721
    .line 722
    .line 723
    move-result-object v0

    .line 724
    const/16 v3, 0x15d

    .line 725
    .line 726
    invoke-interface {v0, v8, v9, v3, v10}, Lxhu;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 727
    .line 728
    .line 729
    move-result-object v0

    .line 730
    check-cast v0, Lxhd;

    .line 731
    .line 732
    const-string v3, "Failed to stop audio dumper."

    .line 733
    .line 734
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 735
    .line 736
    .line 737
    if-eqz v2, :cond_10

    .line 738
    .line 739
    invoke-virtual {v2}, Ljava/io/File;->delete()Z

    .line 740
    .line 741
    .line 742
    :cond_10
    if-eqz v20, :cond_11

    .line 743
    .line 744
    invoke-virtual/range {v20 .. v20}, Ljava/io/File;->delete()Z
    :try_end_7
    .catchall {:try_start_7 .. :try_end_7} :catchall_2

    .line 745
    .line 746
    .line 747
    goto :goto_6

    .line 748
    :catchall_2
    move-exception v0

    .line 749
    const/4 v2, 0x0

    .line 750
    iput-object v2, v1, Ltli;->j:Ljava/io/OutputStream;

    .line 751
    .line 752
    iput-object v2, v1, Ltli;->k:Ljava/io/OutputStream;

    .line 753
    .line 754
    const-wide/16 v3, 0x0

    .line 755
    .line 756
    iput-wide v3, v1, Ltli;->n:J

    .line 757
    .line 758
    iget-object v3, v1, Ltli;->o:Ljava/util/List;

    .line 759
    .line 760
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 761
    .line 762
    .line 763
    iget-object v3, v1, Ltli;->p:Ljava/util/List;

    .line 764
    .line 765
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 766
    .line 767
    .line 768
    iget-object v3, v1, Ltli;->q:Ljava/util/List;

    .line 769
    .line 770
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 771
    .line 772
    .line 773
    iget-object v3, v1, Ltli;->r:Ljava/util/List;

    .line 774
    .line 775
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 776
    .line 777
    .line 778
    iput-object v2, v1, Ltli;->l:Ljava/io/File;

    .line 779
    .line 780
    iput-object v2, v1, Ltli;->m:Ljava/io/File;

    .line 781
    .line 782
    new-instance v3, Ltlg;

    .line 783
    .line 784
    const/4 v6, 0x0

    .line 785
    invoke-direct {v3, v2, v6}, Ltlg;-><init>(Lpgo;Z)V

    .line 786
    .line 787
    .line 788
    iput-object v3, v1, Ltli;->s:Ltlg;

    .line 789
    .line 790
    iput-object v2, v1, Ltli;->t:Lj$/time/Instant;

    .line 791
    .line 792
    throw v0

    .line 793
    :cond_11
    :goto_6
    const/4 v2, 0x0

    .line 794
    iput-object v2, v1, Ltli;->j:Ljava/io/OutputStream;

    .line 795
    .line 796
    iput-object v2, v1, Ltli;->k:Ljava/io/OutputStream;

    .line 797
    .line 798
    const-wide/16 v3, 0x0

    .line 799
    .line 800
    iput-wide v3, v1, Ltli;->n:J

    .line 801
    .line 802
    iget-object v0, v1, Ltli;->o:Ljava/util/List;

    .line 803
    .line 804
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 805
    .line 806
    .line 807
    iget-object v0, v1, Ltli;->p:Ljava/util/List;

    .line 808
    .line 809
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 810
    .line 811
    .line 812
    iget-object v0, v1, Ltli;->q:Ljava/util/List;

    .line 813
    .line 814
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 815
    .line 816
    .line 817
    iget-object v0, v1, Ltli;->r:Ljava/util/List;

    .line 818
    .line 819
    invoke-interface {v0}, Ljava/util/List;->clear()V

    .line 820
    .line 821
    .line 822
    iput-object v2, v1, Ltli;->l:Ljava/io/File;

    .line 823
    .line 824
    iput-object v2, v1, Ltli;->m:Ljava/io/File;

    .line 825
    .line 826
    new-instance v0, Ltlg;

    .line 827
    .line 828
    const/4 v6, 0x0

    .line 829
    invoke-direct {v0, v2, v6}, Ltlg;-><init>(Lpgo;Z)V

    .line 830
    .line 831
    .line 832
    :goto_7
    iput-object v0, v1, Ltli;->s:Ltlg;

    .line 833
    .line 834
    iput-object v2, v1, Ltli;->t:Lj$/time/Instant;

    .line 835
    .line 836
    :cond_12
    return-void
.end method

.method public final f()Z
    .locals 0

    .line 1
    iget-object p0, p0, Ltli;->i:Landroid/content/Context;

    .line 2
    .line 3
    invoke-static {p0}, Lswn;->g(Landroid/content/Context;)Z

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final g([BI)V
    .locals 3

    .line 1
    iget-boolean v0, p0, Ltli;->w:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    invoke-static {p1, v0, p2}, Lacsp;->i([BII)[B

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    sget-object v0, Ltli;->h:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    new-instance v1, Lpfn;

    .line 13
    .line 14
    const/16 v2, 0x8

    .line 15
    .line 16
    invoke-direct {v1, p0, p1, p2, v2}, Lpfn;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 17
    .line 18
    .line 19
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final h(Ljava/util/List;II)V
    .locals 7

    .line 1
    const-string v0, "resultSpans"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-boolean v0, p0, Ltli;->w:Z

    .line 7
    .line 8
    if-eqz v0, :cond_0

    .line 9
    .line 10
    sget-object v0, Ltli;->h:Ljava/util/concurrent/Executor;

    .line 11
    .line 12
    new-instance v1, Lpao;

    .line 13
    .line 14
    const/4 v6, 0x3

    .line 15
    move-object v2, p0

    .line 16
    move-object v3, p1

    .line 17
    move v5, p2

    .line 18
    move v4, p3

    .line 19
    invoke-direct/range {v1 .. v6}, Lpao;-><init>(Ljava/lang/Object;Ljava/lang/Object;III)V

    .line 20
    .line 21
    .line 22
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method
