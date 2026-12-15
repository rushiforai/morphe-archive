.class public final Lkeh;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field static final b:Lomh;

.field static final c:Lomh;

.field public static final d:Ljava/util/Set;


# instance fields
.field public final e:Landroid/content/Context;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkeh;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "report_decoder_state_to_better_bug"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lkeh;->b:Lomh;

    .line 17
    .line 18
    const-string v0, "report_decoder_state_to_feedback"

    .line 19
    .line 20
    const/4 v1, 0x1

    .line 21
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    sput-object v0, Lkeh;->c:Lomh;

    .line 26
    .line 27
    invoke-static {}, Lj$/util/concurrent/ConcurrentHashMap;->newKeySet()Lj$/util/concurrent/ConcurrentHashMap$KeySetView;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lkeh;->d:Ljava/util/Set;

    .line 32
    .line 33
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkeh;->e:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method

.method private final h(Landroid/content/ClipData;Ljava/io/File;)Landroid/content/ClipData;
    .locals 1

    .line 1
    if-eqz p2, :cond_1

    .line 2
    .line 3
    invoke-virtual {p0, p2}, Lkeh;->a(Ljava/io/File;)Landroid/net/Uri;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    new-instance p2, Landroid/content/ClipData$Item;

    .line 8
    .line 9
    invoke-direct {p2, p0}, Landroid/content/ClipData$Item;-><init>(Landroid/net/Uri;)V

    .line 10
    .line 11
    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    new-instance p1, Landroid/content/ClipData;

    .line 15
    .line 16
    const-string p0, "text/uri-list"

    .line 17
    .line 18
    filled-new-array {p0}, [Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-string v0, "URIs"

    .line 23
    .line 24
    invoke-direct {p1, v0, p0, p2}, Landroid/content/ClipData;-><init>(Ljava/lang/CharSequence;[Ljava/lang/String;Landroid/content/ClipData$Item;)V

    .line 25
    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {p1, p2}, Landroid/content/ClipData;->addItem(Landroid/content/ClipData$Item;)V

    .line 29
    .line 30
    .line 31
    :cond_1
    :goto_0
    return-object p1
.end method

.method private static i()Ljava/lang/String;
    .locals 2

    .line 1
    invoke-static {}, Lpgm;->a()Lpfx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    const-string v0, ""

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    invoke-virtual {v0}, Lpfx;->k()Ljava/lang/CharSequence;

    .line 11
    .line 12
    .line 13
    move-result-object v1

    .line 14
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 15
    .line 16
    .line 17
    move-result-object v1

    .line 18
    invoke-virtual {v0}, Lpfx;->h()Ljava/lang/CharSequence;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    invoke-interface {v0}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    invoke-static {v1, v0}, Lnrp;->au(Ljava/lang/String;Ljava/lang/String;)Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object v0

    .line 30
    :goto_0
    return-object v0
.end method

.method private static j(Ljava/util/List;)V
    .locals 2

    .line 1
    new-instance v0, Lkam;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lkam;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p0, v0}, Lj$/util/Collection$-EL;->removeIf(Ljava/util/Collection;Ljava/util/function/Predicate;)Z

    .line 8
    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method final a(Ljava/io/File;)Landroid/net/Uri;
    .locals 1

    .line 1
    iget-object p0, p0, Lkeh;->e:Landroid/content/Context;

    .line 2
    .line 3
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    const-string v0, ".swissarmyknifefileprovider"

    .line 8
    .line 9
    invoke-static {p0, v0}, Lslw;->u(Landroid/content/Context;Ljava/lang/String;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {p0, v0, p1}, Lbkk;->a(Landroid/content/Context;Ljava/lang/String;Ljava/io/File;)Landroid/net/Uri;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method final b(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;
    .locals 12

    .line 1
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const-string v1, "getFileFromProductSpecificBinaryData"

    .line 6
    .line 7
    const-string v2, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 8
    .line 9
    const/4 v3, 0x0

    .line 10
    const-string v4, "QualityBugReporter.java"

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lkeh;->a:Lxhg;

    .line 15
    .line 16
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lxhd;

    .line 21
    .line 22
    const/16 p1, 0x1fb

    .line 23
    .line 24
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const-string p1, "getFileFromProductSpecificBinaryData: psdb is empty, %s"

    .line 31
    .line 32
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 33
    .line 34
    .line 35
    return-object v3

    .line 36
    :cond_0
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 41
    .line 42
    .line 43
    move-result v0

    .line 44
    if-eqz v0, :cond_4

    .line 45
    .line 46
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Llso;

    .line 51
    .line 52
    invoke-virtual {v0}, Llso;->a()Landroid/util/Pair;

    .line 53
    .line 54
    .line 55
    move-result-object v0

    .line 56
    iget-object v5, v0, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 57
    .line 58
    invoke-virtual {p2, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v5

    .line 62
    if-eqz v5, :cond_3

    .line 63
    .line 64
    iget-object p1, v0, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 65
    .line 66
    check-cast p1, Landroid/util/Pair;

    .line 67
    .line 68
    iget-object p1, p1, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 69
    .line 70
    check-cast p1, [B

    .line 71
    .line 72
    if-eqz p1, :cond_5

    .line 73
    .line 74
    array-length p2, p1

    .line 75
    if-eqz p2, :cond_5

    .line 76
    .line 77
    :try_start_0
    iget-object p0, p0, Lkeh;->e:Landroid/content/Context;

    .line 78
    .line 79
    new-instance p2, Ljava/io/File;

    .line 80
    .line 81
    invoke-virtual {p0}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 82
    .line 83
    .line 84
    move-result-object p0

    .line 85
    const-string v0, "swissarmyknife"

    .line 86
    .line 87
    invoke-direct {p2, p0, v0}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    invoke-virtual {p2}, Ljava/io/File;->exists()Z

    .line 91
    .line 92
    .line 93
    move-result p0

    .line 94
    if-nez p0, :cond_1

    .line 95
    .line 96
    invoke-virtual {p2}, Ljava/io/File;->mkdirs()Z

    .line 97
    .line 98
    .line 99
    move-result p0

    .line 100
    if-nez p0, :cond_1

    .line 101
    .line 102
    new-instance p0, Ljava/io/IOException;

    .line 103
    .line 104
    const-string p1, "Cannot create temporary directory \"%s\"."

    .line 105
    .line 106
    invoke-virtual {p2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 107
    .line 108
    .line 109
    move-result-object p2

    .line 110
    const/4 v0, 0x1

    .line 111
    new-array v0, v0, [Ljava/lang/Object;

    .line 112
    .line 113
    const/4 v1, 0x0

    .line 114
    aput-object p2, v0, v1

    .line 115
    .line 116
    invoke-static {p1, v0}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 117
    .line 118
    .line 119
    move-result-object p1

    .line 120
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    throw p0

    .line 124
    :cond_1
    invoke-virtual {p2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    new-instance p2, Ljava/io/File;

    .line 129
    .line 130
    invoke-direct {p2, p0, p3}, Ljava/io/File;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 131
    .line 132
    .line 133
    sget-object v0, Lskp;->b:Lskp;

    .line 134
    .line 135
    invoke-static {p0, p3}, Lskp;->m(Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 136
    .line 137
    .line 138
    invoke-virtual {p2}, Ljava/io/File;->exists()Z

    .line 139
    .line 140
    .line 141
    move-result p0

    .line 142
    if-eqz p0, :cond_2

    .line 143
    .line 144
    invoke-virtual {v0, p1, p2}, Lskp;->j([BLjava/io/File;)Z

    .line 145
    .line 146
    .line 147
    move-object v3, p2

    .line 148
    goto :goto_1

    .line 149
    :cond_2
    new-instance p0, Ljava/io/IOException;

    .line 150
    .line 151
    invoke-virtual {p2}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 152
    .line 153
    .line 154
    move-result-object p1

    .line 155
    const-string p2, " doesn\'t exist"

    .line 156
    .line 157
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 158
    .line 159
    .line 160
    move-result-object p1

    .line 161
    invoke-virtual {p1, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 162
    .line 163
    .line 164
    move-result-object p1

    .line 165
    invoke-direct {p0, p1}, Ljava/io/IOException;-><init>(Ljava/lang/String;)V

    .line 166
    .line 167
    .line 168
    throw p0
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 169
    :catch_0
    move-exception v0

    .line 170
    move-object p0, v0

    .line 171
    move-object v11, p0

    .line 172
    sget-object p0, Lkeh;->a:Lxhg;

    .line 173
    .line 174
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 175
    .line 176
    .line 177
    move-result-object v4

    .line 178
    const/16 v9, 0x23c

    .line 179
    .line 180
    const-string v10, "QualityBugReporter.java"

    .line 181
    .line 182
    const-string v5, "Error while dumping file object %s"

    .line 183
    .line 184
    const-string v7, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 185
    .line 186
    const-string v8, "fillDataToFile"

    .line 187
    .line 188
    move-object v6, p3

    .line 189
    invoke-static/range {v4 .. v11}, La;->cl(Lxhu;Ljava/lang/String;Ljava/lang/Object;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 190
    .line 191
    .line 192
    goto :goto_1

    .line 193
    :cond_3
    goto/16 :goto_0

    .line 194
    .line 195
    :cond_4
    sget-object p0, Lkeh;->a:Lxhg;

    .line 196
    .line 197
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    check-cast p0, Lxhd;

    .line 202
    .line 203
    const/16 p1, 0x204

    .line 204
    .line 205
    invoke-interface {p0, v2, v1, p1, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    check-cast p0, Lxhd;

    .line 210
    .line 211
    const-string p1, "getFileFromProductSpecificBinaryData: file not found, %s"

    .line 212
    .line 213
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 214
    .line 215
    .line 216
    :cond_5
    :goto_1
    return-object v3
.end method

.method final c(Ljava/util/List;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_1

    .line 11
    .line 12
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Llso;

    .line 27
    .line 28
    invoke-virtual {v2}, Llso;->a()Landroid/util/Pair;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    iget-object v3, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 35
    .line 36
    if-eqz v3, :cond_0

    .line 37
    .line 38
    iget-object v3, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v3, Ljava/lang/String;

    .line 41
    .line 42
    const-string v4, "audio_dump_"

    .line 43
    .line 44
    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-eqz v3, :cond_0

    .line 49
    .line 50
    iget-object v3, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v3, Ljava/lang/String;

    .line 53
    .line 54
    const-string v5, "gboard_dictation_debug_"

    .line 55
    .line 56
    invoke-virtual {v3, v4, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    iget-object v2, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v2, Ljava/lang/String;

    .line 63
    .line 64
    invoke-virtual {p0, p1, v2, v3}, Lkeh;->b(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    if-eqz v2, :cond_0

    .line 69
    .line 70
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    :cond_0
    goto :goto_0

    .line 74
    :cond_1
    return-object v0
.end method

.method final d(Ljava/util/List;)Ljava/util/List;
    .locals 6

    .line 1
    new-instance v0, Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    if-nez v1, :cond_1

    .line 11
    .line 12
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 17
    .line 18
    .line 19
    move-result v2

    .line 20
    if-eqz v2, :cond_1

    .line 21
    .line 22
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object v2

    .line 26
    check-cast v2, Llso;

    .line 27
    .line 28
    invoke-virtual {v2}, Llso;->a()Landroid/util/Pair;

    .line 29
    .line 30
    .line 31
    move-result-object v2

    .line 32
    if-eqz v2, :cond_0

    .line 33
    .line 34
    iget-object v3, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 35
    .line 36
    if-eqz v3, :cond_0

    .line 37
    .line 38
    iget-object v3, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 39
    .line 40
    check-cast v3, Ljava/lang/String;

    .line 41
    .line 42
    const-string v4, "transcription_dump_"

    .line 43
    .line 44
    invoke-virtual {v3, v4}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 45
    .line 46
    .line 47
    move-result v3

    .line 48
    if-eqz v3, :cond_0

    .line 49
    .line 50
    iget-object v3, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 51
    .line 52
    check-cast v3, Ljava/lang/String;

    .line 53
    .line 54
    const-string v5, "gboard_dictation_debug_"

    .line 55
    .line 56
    invoke-virtual {v3, v4, v5}, Ljava/lang/String;->replace(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Ljava/lang/String;

    .line 57
    .line 58
    .line 59
    move-result-object v3

    .line 60
    iget-object v2, v2, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 61
    .line 62
    check-cast v2, Ljava/lang/String;

    .line 63
    .line 64
    invoke-virtual {p0, p1, v2, v3}, Lkeh;->b(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 65
    .line 66
    .line 67
    move-result-object v2

    .line 68
    if-eqz v2, :cond_0

    .line 69
    .line 70
    invoke-interface {v0, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    :cond_0
    goto :goto_0

    .line 74
    :cond_1
    return-object v0
.end method

.method final e(Lwys;Ljava/lang/String;Ljava/io/File;)V
    .locals 5

    .line 1
    sget-object v0, Lkeh;->a:Lxhg;

    .line 2
    .line 3
    const-string v1, "addUriForFile"

    .line 4
    .line 5
    const-string v2, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 6
    .line 7
    const-string v3, "QualityBugReporter.java"

    .line 8
    .line 9
    if-nez p3, :cond_0

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    check-cast p0, Lxhd;

    .line 16
    .line 17
    const/16 p1, 0x194

    .line 18
    .line 19
    invoke-interface {p0, v2, v1, p1, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const-string p1, "addUriForFile %s: file is null"

    .line 26
    .line 27
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    const/16 v4, 0x197

    .line 38
    .line 39
    invoke-interface {v0, v2, v1, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    check-cast v0, Lxhd;

    .line 44
    .line 45
    invoke-virtual {p3}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    const-string v2, "addUriForFile %s: %s"

    .line 50
    .line 51
    invoke-interface {v0, v2, p2, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    invoke-virtual {p0, p3}, Lkeh;->a(Ljava/io/File;)Landroid/net/Uri;

    .line 55
    .line 56
    .line 57
    move-result-object p0

    .line 58
    invoke-virtual {p1, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 59
    .line 60
    .line 61
    :goto_0
    return-void
.end method

.method public final f(Ljava/util/List;Ljava/util/List;)V
    .locals 12

    .line 1
    sget-object v0, Lkeh;->c:Lomh;

    .line 2
    .line 3
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Ljava/lang/Boolean;

    .line 8
    .line 9
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 10
    .line 11
    .line 12
    move-result v0

    .line 13
    const-string v1, "reportIssueViaFeedbackOrEmail"

    .line 14
    .line 15
    const/4 v2, 0x1

    .line 16
    const/4 v3, 0x0

    .line 17
    const-string v4, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 18
    .line 19
    const-string v5, "QualityBugReporter.java"

    .line 20
    .line 21
    if-nez v0, :cond_6

    .line 22
    .line 23
    iget-object p1, p0, Lkeh;->e:Landroid/content/Context;

    .line 24
    .line 25
    new-instance v0, Landroid/content/Intent;

    .line 26
    .line 27
    const-class v6, Lcom/google/android/apps/inputmethod/libs/swissarmyknife/DecoderStateReportActivity;

    .line 28
    .line 29
    invoke-direct {v0, p1, v6}, Landroid/content/Intent;-><init>(Landroid/content/Context;Ljava/lang/Class;)V

    .line 30
    .line 31
    .line 32
    const v6, 0x10808000

    .line 33
    .line 34
    .line 35
    invoke-virtual {v0, v6}, Landroid/content/Intent;->setFlags(I)Landroid/content/Intent;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    invoke-static {}, Lkeh;->i()Ljava/lang/String;

    .line 40
    .line 41
    .line 42
    move-result-object v6

    .line 43
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v6

    .line 47
    const-string v7, "state_report_description"

    .line 48
    .line 49
    const-string v8, ""

    .line 50
    .line 51
    invoke-virtual {v8, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 52
    .line 53
    .line 54
    move-result-object v6

    .line 55
    invoke-virtual {v0, v7, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 56
    .line 57
    .line 58
    const-string v6, "decoder_report"

    .line 59
    .line 60
    const-string v7, "state_report.rawproto"

    .line 61
    .line 62
    invoke-virtual {p0, p2, v6, v7}, Lkeh;->b(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 63
    .line 64
    .line 65
    move-result-object v6

    .line 66
    const/4 v7, 0x0

    .line 67
    const-string v8, "reportIssueViaGmail"

    .line 68
    .line 69
    if-eqz v6, :cond_0

    .line 70
    .line 71
    invoke-direct {p0, v7, v6}, Lkeh;->h(Landroid/content/ClipData;Ljava/io/File;)Landroid/content/ClipData;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    sget-object v9, Lkeh;->a:Lxhg;

    .line 76
    .line 77
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 78
    .line 79
    .line 80
    move-result-object v10

    .line 81
    check-cast v10, Lxhd;

    .line 82
    .line 83
    const/16 v11, 0x1a7

    .line 84
    .line 85
    invoke-interface {v10, v4, v8, v11, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 86
    .line 87
    .line 88
    move-result-object v10

    .line 89
    check-cast v10, Lxhd;

    .line 90
    .line 91
    const-string v11, "stateReportFile: %s"

    .line 92
    .line 93
    invoke-virtual {v6}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 94
    .line 95
    .line 96
    move-result-object v6

    .line 97
    invoke-interface {v10, v11, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 98
    .line 99
    .line 100
    goto :goto_0

    .line 101
    :cond_0
    sget-object v9, Lkeh;->a:Lxhg;

    .line 102
    .line 103
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 104
    .line 105
    .line 106
    move-result-object v6

    .line 107
    check-cast v6, Lxhd;

    .line 108
    .line 109
    const/16 v10, 0x1a9

    .line 110
    .line 111
    invoke-interface {v6, v4, v8, v10, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 112
    .line 113
    .line 114
    move-result-object v6

    .line 115
    check-cast v6, Lxhd;

    .line 116
    .line 117
    const-string v10, "stateReportFile: null"

    .line 118
    .line 119
    invoke-interface {v6, v10}, Lxhd;->t(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    :goto_0
    const-string v6, "gims_dump"

    .line 123
    .line 124
    const-string v10, "gboard_dump.info"

    .line 125
    .line 126
    invoke-virtual {p0, p2, v6, v10}, Lkeh;->b(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 127
    .line 128
    .line 129
    move-result-object v6

    .line 130
    if-eqz v6, :cond_1

    .line 131
    .line 132
    invoke-direct {p0, v7, v6}, Lkeh;->h(Landroid/content/ClipData;Ljava/io/File;)Landroid/content/ClipData;

    .line 133
    .line 134
    .line 135
    move-result-object v7

    .line 136
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    check-cast v9, Lxhd;

    .line 141
    .line 142
    const/16 v10, 0x1af

    .line 143
    .line 144
    invoke-interface {v9, v4, v8, v10, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object v8

    .line 148
    check-cast v8, Lxhd;

    .line 149
    .line 150
    const-string v9, "dumpFile: %s"

    .line 151
    .line 152
    invoke-virtual {v6}, Ljava/io/File;->getPath()Ljava/lang/String;

    .line 153
    .line 154
    .line 155
    move-result-object v6

    .line 156
    invoke-interface {v8, v9, v6}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 157
    .line 158
    .line 159
    goto :goto_1

    .line 160
    :cond_1
    invoke-virtual {v9}, Lxgw;->b()Lxhu;

    .line 161
    .line 162
    .line 163
    move-result-object v6

    .line 164
    check-cast v6, Lxhd;

    .line 165
    .line 166
    const/16 v9, 0x1b1

    .line 167
    .line 168
    invoke-interface {v6, v4, v8, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 169
    .line 170
    .line 171
    move-result-object v6

    .line 172
    check-cast v6, Lxhd;

    .line 173
    .line 174
    const-string v8, "dumpFile: null"

    .line 175
    .line 176
    invoke-interface {v6, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 177
    .line 178
    .line 179
    :goto_1
    invoke-virtual {p0, p2}, Lkeh;->c(Ljava/util/List;)Ljava/util/List;

    .line 180
    .line 181
    .line 182
    move-result-object v6

    .line 183
    invoke-interface {v6}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 184
    .line 185
    .line 186
    move-result-object v6

    .line 187
    :goto_2
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 188
    .line 189
    .line 190
    move-result v8

    .line 191
    if-eqz v8, :cond_2

    .line 192
    .line 193
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 194
    .line 195
    .line 196
    move-result-object v8

    .line 197
    check-cast v8, Ljava/io/File;

    .line 198
    .line 199
    invoke-direct {p0, v7, v8}, Lkeh;->h(Landroid/content/ClipData;Ljava/io/File;)Landroid/content/ClipData;

    .line 200
    .line 201
    .line 202
    move-result-object v7

    .line 203
    goto :goto_2

    .line 204
    :cond_2
    invoke-virtual {p0, p2}, Lkeh;->d(Ljava/util/List;)Ljava/util/List;

    .line 205
    .line 206
    .line 207
    move-result-object p2

    .line 208
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 209
    .line 210
    .line 211
    move-result-object p2

    .line 212
    :goto_3
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 213
    .line 214
    .line 215
    move-result v6

    .line 216
    if-eqz v6, :cond_3

    .line 217
    .line 218
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 219
    .line 220
    .line 221
    move-result-object v6

    .line 222
    check-cast v6, Ljava/io/File;

    .line 223
    .line 224
    invoke-direct {p0, v7, v6}, Lkeh;->h(Landroid/content/ClipData;Ljava/io/File;)Landroid/content/ClipData;

    .line 225
    .line 226
    .line 227
    move-result-object v7

    .line 228
    goto :goto_3

    .line 229
    :cond_3
    if-eqz v7, :cond_4

    .line 230
    .line 231
    invoke-virtual {v0, v7}, Landroid/content/Intent;->setClipData(Landroid/content/ClipData;)V

    .line 232
    .line 233
    .line 234
    :cond_4
    invoke-virtual {p1}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 235
    .line 236
    .line 237
    move-result-object p0

    .line 238
    invoke-virtual {p0, v0, v3}, Landroid/content/pm/PackageManager;->queryIntentActivities(Landroid/content/Intent;I)Ljava/util/List;

    .line 239
    .line 240
    .line 241
    move-result-object p0

    .line 242
    invoke-interface {p0}, Ljava/util/List;->isEmpty()Z

    .line 243
    .line 244
    .line 245
    move-result p0

    .line 246
    if-nez p0, :cond_5

    .line 247
    .line 248
    invoke-virtual {p1, v0}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V

    .line 249
    .line 250
    .line 251
    goto :goto_4

    .line 252
    :cond_5
    move v2, v3

    .line 253
    :goto_4
    sget-object p0, Lkeh;->a:Lxhg;

    .line 254
    .line 255
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 256
    .line 257
    .line 258
    move-result-object p0

    .line 259
    check-cast p0, Lxhd;

    .line 260
    .line 261
    const/16 p1, 0x11f

    .line 262
    .line 263
    invoke-interface {p0, v4, v1, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 264
    .line 265
    .line 266
    move-result-object p0

    .line 267
    check-cast p0, Lxhd;

    .line 268
    .line 269
    const-string p1, "Report decoder report via gmail: %s"

    .line 270
    .line 271
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 272
    .line 273
    .line 274
    move-result-object p2

    .line 275
    invoke-interface {p0, p1, p2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 276
    .line 277
    .line 278
    goto :goto_5

    .line 279
    :cond_6
    invoke-static {p2}, Lkeh;->j(Ljava/util/List;)V

    .line 280
    .line 281
    .line 282
    iget-object p0, p0, Lkeh;->e:Landroid/content/Context;

    .line 283
    .line 284
    invoke-static {p0, v3, v2}, Lkwf;->y(Landroid/content/Context;ZZ)Llsl;

    .line 285
    .line 286
    .line 287
    move-result-object v0

    .line 288
    invoke-virtual {p0}, Landroid/content/Context;->getPackageName()Ljava/lang/String;

    .line 289
    .line 290
    .line 291
    move-result-object v2

    .line 292
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 293
    .line 294
    .line 295
    move-result-object v2

    .line 296
    const-string v3, ".DECODER_REPORT"

    .line 297
    .line 298
    invoke-virtual {v2, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 299
    .line 300
    .line 301
    move-result-object v2

    .line 302
    iput-object v2, v0, Llsl;->b:Ljava/lang/String;

    .line 303
    .line 304
    const-string v2, "gboard_feedback_trigger_id"

    .line 305
    .line 306
    iput-object v2, v0, Llsl;->d:Ljava/lang/String;

    .line 307
    .line 308
    new-instance v2, Lkeg;

    .line 309
    .line 310
    invoke-direct {v2, p1, p2}, Lkeg;-><init>(Ljava/util/List;Ljava/util/List;)V

    .line 311
    .line 312
    .line 313
    invoke-virtual {v0, v2}, Llsl;->b(Lppj;)V

    .line 314
    .line 315
    .line 316
    invoke-static {p0, v0}, Lkwf;->z(Landroid/content/Context;Llsl;)V

    .line 317
    .line 318
    .line 319
    sget-object p0, Lkeh;->a:Lxhg;

    .line 320
    .line 321
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 322
    .line 323
    .line 324
    move-result-object p0

    .line 325
    check-cast p0, Lxhd;

    .line 326
    .line 327
    const/16 p1, 0x11b

    .line 328
    .line 329
    invoke-interface {p0, v4, v1, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 330
    .line 331
    .line 332
    move-result-object p0

    .line 333
    check-cast p0, Lxhd;

    .line 334
    .line 335
    const-string p1, "Report decoder report via user feedback."

    .line 336
    .line 337
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    :goto_5
    return-void
.end method

.method public final g(ZLjava/util/List;Ljava/util/List;)V
    .locals 26

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    move-object/from16 v2, p2

    .line 4
    .line 5
    move-object/from16 v3, p3

    .line 6
    .line 7
    invoke-interface {v3}, Ljava/util/List;->isEmpty()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    const-string v4, "reportQualityStateInternal"

    .line 12
    .line 13
    const-string v5, "com/google/android/apps/inputmethod/libs/swissarmyknife/QualityBugReporter"

    .line 14
    .line 15
    const-string v6, "QualityBugReporter.java"

    .line 16
    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    sget-object v0, Lkeh;->a:Lxhg;

    .line 20
    .line 21
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    const/16 v1, 0xe6

    .line 28
    .line 29
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object v0

    .line 33
    check-cast v0, Lxhd;

    .line 34
    .line 35
    const-string v1, "Failed to get decoder report."

    .line 36
    .line 37
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    return-void

    .line 41
    :cond_0
    invoke-interface {v3}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 46
    .line 47
    .line 48
    move-result v7

    .line 49
    if-eqz v7, :cond_1

    .line 50
    .line 51
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object v7

    .line 55
    check-cast v7, Llso;

    .line 56
    .line 57
    invoke-virtual {v7}, Llso;->a()Landroid/util/Pair;

    .line 58
    .line 59
    .line 60
    move-result-object v7

    .line 61
    sget-object v8, Lkeh;->a:Lxhg;

    .line 62
    .line 63
    invoke-virtual {v8}, Lxgw;->b()Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object v8

    .line 67
    check-cast v8, Lxhd;

    .line 68
    .line 69
    const/16 v9, 0xec

    .line 70
    .line 71
    invoke-interface {v8, v5, v4, v9, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v8

    .line 75
    check-cast v8, Lxhd;

    .line 76
    .line 77
    iget-object v9, v7, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 78
    .line 79
    iget-object v7, v7, Landroid/util/Pair;->second:Ljava/lang/Object;

    .line 80
    .line 81
    check-cast v7, Landroid/util/Pair;

    .line 82
    .line 83
    iget-object v7, v7, Landroid/util/Pair;->first:Ljava/lang/Object;

    .line 84
    .line 85
    const-string v10, "reportQualityStateInternal: %s, %s"

    .line 86
    .line 87
    invoke-interface {v8, v10, v9, v7}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 88
    .line 89
    .line 90
    goto :goto_0

    .line 91
    :cond_1
    if-nez p1, :cond_2

    .line 92
    .line 93
    new-instance v0, Lkam;

    .line 94
    .line 95
    const/4 v4, 0x5

    .line 96
    invoke-direct {v0, v4}, Lkam;-><init>(I)V

    .line 97
    .line 98
    .line 99
    invoke-static {v3, v0}, Lj$/util/Collection$-EL;->removeIf(Ljava/util/Collection;Ljava/util/function/Predicate;)Z

    .line 100
    .line 101
    .line 102
    :cond_2
    invoke-static {v3}, Lkeh;->j(Ljava/util/List;)V

    .line 103
    .line 104
    .line 105
    sget-object v0, Lkeh;->b:Lomh;

    .line 106
    .line 107
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 108
    .line 109
    .line 110
    move-result-object v0

    .line 111
    check-cast v0, Ljava/lang/Boolean;

    .line 112
    .line 113
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 114
    .line 115
    .line 116
    move-result v0

    .line 117
    if-eqz v0, :cond_1c

    .line 118
    .line 119
    invoke-virtual {v1, v3}, Lkeh;->c(Ljava/util/List;)Ljava/util/List;

    .line 120
    .line 121
    .line 122
    move-result-object v0

    .line 123
    invoke-virtual {v1, v3}, Lkeh;->d(Ljava/util/List;)Ljava/util/List;

    .line 124
    .line 125
    .line 126
    move-result-object v4

    .line 127
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 128
    .line 129
    .line 130
    move-result v5

    .line 131
    const-string v6, ""

    .line 132
    .line 133
    if-nez v5, :cond_3

    .line 134
    .line 135
    sget-object v5, Ltli;->e:Ltln;

    .line 136
    .line 137
    if-eqz v5, :cond_3

    .line 138
    .line 139
    new-instance v7, Ljava/lang/StringBuilder;

    .line 140
    .line 141
    const-string v8, "["

    .line 142
    .line 143
    invoke-direct {v7, v8}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 144
    .line 145
    .line 146
    iget-object v5, v5, Ltln;->g:Ljava/lang/String;

    .line 147
    .line 148
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 149
    .line 150
    .line 151
    const-string v5, "] "

    .line 152
    .line 153
    invoke-virtual {v7, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 154
    .line 155
    .line 156
    invoke-virtual {v7}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 157
    .line 158
    .line 159
    move-result-object v5

    .line 160
    goto :goto_1

    .line 161
    :cond_3
    move-object v5, v6

    .line 162
    :goto_1
    new-instance v7, Lnip;

    .line 163
    .line 164
    invoke-direct {v7}, Ljava/lang/Object;-><init>()V

    .line 165
    .line 166
    .line 167
    iput-object v6, v7, Lnip;->a:Ljava/lang/String;

    .line 168
    .line 169
    const-wide/16 v8, 0x0

    .line 170
    .line 171
    invoke-virtual {v7, v8, v9}, Lnip;->b(J)V

    .line 172
    .line 173
    .line 174
    sget-object v10, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 175
    .line 176
    invoke-virtual {v7, v10}, Lnip;->c(Lj$/time/Instant;)V

    .line 177
    .line 178
    .line 179
    iput-object v6, v7, Lnip;->d:Ljava/lang/String;

    .line 180
    .line 181
    const/4 v10, 0x0

    .line 182
    invoke-virtual {v7, v10}, Lnip;->d(Z)V

    .line 183
    .line 184
    .line 185
    sget-object v11, Lxed;->a:Lwyx;

    .line 186
    .line 187
    invoke-virtual {v7, v11}, Lnip;->a(Lwyx;)V

    .line 188
    .line 189
    .line 190
    sget-object v11, Lxyx;->a:Lxyx;

    .line 191
    .line 192
    iput-object v11, v7, Lnip;->g:Lxyx;

    .line 193
    .line 194
    iput-object v6, v7, Lnip;->h:Ljava/lang/String;

    .line 195
    .line 196
    iput-object v6, v7, Lnip;->i:Ljava/lang/String;

    .line 197
    .line 198
    invoke-static {}, Lkeh;->i()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v6

    .line 202
    const/4 v11, 0x1

    .line 203
    new-array v12, v11, [Ljava/lang/Object;

    .line 204
    .line 205
    aput-object v6, v12, v10

    .line 206
    .line 207
    const-string v6, "Gboard bug on \"%s\""

    .line 208
    .line 209
    invoke-static {v6, v12}, Ljava/lang/String;->format(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v6

    .line 213
    const/4 v12, 0x0

    .line 214
    invoke-static {v12}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 215
    .line 216
    .line 217
    move-result-object v13

    .line 218
    invoke-static {v6}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v6

    .line 222
    invoke-virtual {v5, v6}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 223
    .line 224
    .line 225
    move-result-object v5

    .line 226
    iput-object v5, v7, Lnip;->a:Ljava/lang/String;

    .line 227
    .line 228
    iput-object v13, v7, Lnip;->i:Ljava/lang/String;

    .line 229
    .line 230
    new-instance v5, Lxyx;

    .line 231
    .line 232
    new-array v6, v11, [J

    .line 233
    .line 234
    const-wide/32 v13, 0x3176e9

    .line 235
    .line 236
    .line 237
    aput-wide v13, v6, v10

    .line 238
    .line 239
    invoke-direct {v5, v6}, Lxyx;-><init>([J)V

    .line 240
    .line 241
    .line 242
    iput-object v5, v7, Lnip;->g:Lxyx;

    .line 243
    .line 244
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 245
    .line 246
    .line 247
    move-result-object v5

    .line 248
    invoke-virtual {v7, v5}, Lnip;->c(Lj$/time/Instant;)V

    .line 249
    .line 250
    .line 251
    const-string v5, "Quality issue"

    .line 252
    .line 253
    iput-object v5, v7, Lnip;->h:Ljava/lang/String;

    .line 254
    .line 255
    invoke-virtual {v7, v11}, Lnip;->d(Z)V

    .line 256
    .line 257
    .line 258
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 259
    .line 260
    .line 261
    move-result v5

    .line 262
    if-nez v5, :cond_4

    .line 263
    .line 264
    const-wide/32 v5, 0x1fe0ed

    .line 265
    .line 266
    .line 267
    invoke-virtual {v7, v5, v6}, Lnip;->b(J)V

    .line 268
    .line 269
    .line 270
    const-string v5, "kb-voice-triage@google.com"

    .line 271
    .line 272
    iput-object v5, v7, Lnip;->d:Ljava/lang/String;

    .line 273
    .line 274
    goto :goto_2

    .line 275
    :cond_4
    const-wide/32 v5, 0xe5e34

    .line 276
    .line 277
    .line 278
    invoke-virtual {v7, v5, v6}, Lnip;->b(J)V

    .line 279
    .line 280
    .line 281
    const-string v5, "kb-typing-quality-triage@google.com"

    .line 282
    .line 283
    iput-object v5, v7, Lnip;->d:Ljava/lang/String;

    .line 284
    .line 285
    :goto_2
    new-instance v5, Lwys;

    .line 286
    .line 287
    const/4 v6, 0x4

    .line 288
    invoke-direct {v5, v6}, Lwym;-><init>(I)V

    .line 289
    .line 290
    .line 291
    const-string v6, "decoder_report"

    .line 292
    .line 293
    const-string v13, "state_report.rawproto"

    .line 294
    .line 295
    invoke-virtual {v1, v3, v6, v13}, Lkeh;->b(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 296
    .line 297
    .line 298
    move-result-object v6

    .line 299
    const-string v13, "state_report"

    .line 300
    .line 301
    invoke-virtual {v1, v5, v13, v6}, Lkeh;->e(Lwys;Ljava/lang/String;Ljava/io/File;)V

    .line 302
    .line 303
    .line 304
    const-string v6, "gims_dump"

    .line 305
    .line 306
    const-string v13, "gboard_dump.info"

    .line 307
    .line 308
    invoke-virtual {v1, v3, v6, v13}, Lkeh;->b(Ljava/util/List;Ljava/lang/String;Ljava/lang/String;)Ljava/io/File;

    .line 309
    .line 310
    .line 311
    move-result-object v6

    .line 312
    const-string v13, "gboard_dump"

    .line 313
    .line 314
    invoke-virtual {v1, v5, v13, v6}, Lkeh;->e(Lwys;Ljava/lang/String;Ljava/io/File;)V

    .line 315
    .line 316
    .line 317
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 318
    .line 319
    .line 320
    move-result-object v0

    .line 321
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 322
    .line 323
    .line 324
    move-result v6

    .line 325
    if-eqz v6, :cond_5

    .line 326
    .line 327
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 328
    .line 329
    .line 330
    move-result-object v6

    .line 331
    check-cast v6, Ljava/io/File;

    .line 332
    .line 333
    const-string v13, "audio_dump"

    .line 334
    .line 335
    invoke-virtual {v1, v5, v13, v6}, Lkeh;->e(Lwys;Ljava/lang/String;Ljava/io/File;)V

    .line 336
    .line 337
    .line 338
    goto :goto_3

    .line 339
    :cond_5
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 340
    .line 341
    .line 342
    move-result-object v0

    .line 343
    :goto_4
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 344
    .line 345
    .line 346
    move-result v4

    .line 347
    if-eqz v4, :cond_6

    .line 348
    .line 349
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 350
    .line 351
    .line 352
    move-result-object v4

    .line 353
    check-cast v4, Ljava/io/File;

    .line 354
    .line 355
    const-string v6, "transcription_dump"

    .line 356
    .line 357
    invoke-virtual {v1, v5, v6, v4}, Lkeh;->e(Lwys;Ljava/lang/String;Ljava/io/File;)V

    .line 358
    .line 359
    .line 360
    goto :goto_4

    .line 361
    :cond_6
    invoke-virtual {v5}, Lwys;->g()Lwyx;

    .line 362
    .line 363
    .line 364
    move-result-object v0

    .line 365
    invoke-virtual {v7, v0}, Lnip;->a(Lwyx;)V

    .line 366
    .line 367
    .line 368
    iget-object v0, v1, Lkeh;->e:Landroid/content/Context;

    .line 369
    .line 370
    iget-byte v4, v7, Lnip;->j:B

    .line 371
    .line 372
    const/4 v5, 0x3

    .line 373
    if-ne v4, v5, :cond_12

    .line 374
    .line 375
    iget-object v14, v7, Lnip;->a:Ljava/lang/String;

    .line 376
    .line 377
    if-eqz v14, :cond_12

    .line 378
    .line 379
    iget-object v4, v7, Lnip;->c:Lj$/time/Instant;

    .line 380
    .line 381
    if-eqz v4, :cond_12

    .line 382
    .line 383
    iget-object v5, v7, Lnip;->d:Ljava/lang/String;

    .line 384
    .line 385
    if-eqz v5, :cond_12

    .line 386
    .line 387
    iget-object v6, v7, Lnip;->f:Lwyx;

    .line 388
    .line 389
    if-eqz v6, :cond_12

    .line 390
    .line 391
    iget-object v13, v7, Lnip;->g:Lxyx;

    .line 392
    .line 393
    if-eqz v13, :cond_12

    .line 394
    .line 395
    iget-object v15, v7, Lnip;->h:Ljava/lang/String;

    .line 396
    .line 397
    if-eqz v15, :cond_12

    .line 398
    .line 399
    move-wide/from16 v24, v8

    .line 400
    .line 401
    iget-object v8, v7, Lnip;->i:Ljava/lang/String;

    .line 402
    .line 403
    if-eqz v8, :cond_12

    .line 404
    .line 405
    move-object/from16 v21, v13

    .line 406
    .line 407
    new-instance v13, Lniq;

    .line 408
    .line 409
    move-object v9, v13

    .line 410
    iget-wide v12, v7, Lnip;->b:J

    .line 411
    .line 412
    iget-boolean v7, v7, Lnip;->e:Z

    .line 413
    .line 414
    move-object/from16 v17, v4

    .line 415
    .line 416
    move-object/from16 v18, v5

    .line 417
    .line 418
    move-object/from16 v20, v6

    .line 419
    .line 420
    move/from16 v19, v7

    .line 421
    .line 422
    move-object/from16 v23, v8

    .line 423
    .line 424
    move-object/from16 v22, v15

    .line 425
    .line 426
    move-wide v15, v12

    .line 427
    move-object v13, v9

    .line 428
    invoke-direct/range {v13 .. v23}, Lniq;-><init>(Ljava/lang/String;JLj$/time/Instant;Ljava/lang/String;ZLwyx;Lxyx;Ljava/lang/String;Ljava/lang/String;)V

    .line 429
    .line 430
    .line 431
    new-instance v4, Landroid/content/Intent;

    .line 432
    .line 433
    const-string v5, "com.google.android.apps.betterbug.intent.FILE_BUG_DEEPLINK"

    .line 434
    .line 435
    invoke-direct {v4, v5}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 436
    .line 437
    .line 438
    const/high16 v5, 0x10000000

    .line 439
    .line 440
    invoke-virtual {v4, v5}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 441
    .line 442
    .line 443
    move-result-object v4

    .line 444
    const-string v5, "EXTRA_DEEPLINK"

    .line 445
    .line 446
    invoke-virtual {v4, v5, v11}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 447
    .line 448
    .line 449
    move-result-object v4

    .line 450
    const-string v5, "EXTRA_SKIP_DEEPLINK_INTERMEDIATE_SCREEN"

    .line 451
    .line 452
    invoke-virtual {v4, v5, v11}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 453
    .line 454
    .line 455
    move-result-object v4

    .line 456
    iget-boolean v5, v13, Lniq;->e:Z

    .line 457
    .line 458
    const-string v6, "EXTRA_REQUIRE_BUGREPORT"

    .line 459
    .line 460
    invoke-virtual {v4, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Z)Landroid/content/Intent;

    .line 461
    .line 462
    .line 463
    move-result-object v4

    .line 464
    iget-object v5, v13, Lniq;->a:Ljava/lang/String;

    .line 465
    .line 466
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 467
    .line 468
    .line 469
    move-result v6

    .line 470
    if-nez v6, :cond_7

    .line 471
    .line 472
    const-string v6, "EXTRA_ISSUE_TITLE"

    .line 473
    .line 474
    invoke-virtual {v4, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 475
    .line 476
    .line 477
    :cond_7
    iget-wide v5, v13, Lniq;->b:J

    .line 478
    .line 479
    cmp-long v7, v5, v24

    .line 480
    .line 481
    if-lez v7, :cond_8

    .line 482
    .line 483
    const-string v7, "EXTRA_COMPONENT_ID"

    .line 484
    .line 485
    invoke-virtual {v4, v7, v5, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    .line 486
    .line 487
    .line 488
    :cond_8
    iget-object v5, v13, Lniq;->c:Lj$/time/Instant;

    .line 489
    .line 490
    sget-object v6, Lj$/time/Instant;->EPOCH:Lj$/time/Instant;

    .line 491
    .line 492
    invoke-virtual {v5, v6}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 493
    .line 494
    .line 495
    move-result v6

    .line 496
    if-eqz v6, :cond_9

    .line 497
    .line 498
    invoke-virtual {v5}, Lj$/time/Instant;->toEpochMilli()J

    .line 499
    .line 500
    .line 501
    move-result-wide v5

    .line 502
    const-string v7, "EXTRA_HAPPENED_TIME"

    .line 503
    .line 504
    invoke-virtual {v4, v7, v5, v6}, Landroid/content/Intent;->putExtra(Ljava/lang/String;J)Landroid/content/Intent;

    .line 505
    .line 506
    .line 507
    :cond_9
    iget-object v5, v13, Lniq;->d:Ljava/lang/String;

    .line 508
    .line 509
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 510
    .line 511
    .line 512
    move-result v6

    .line 513
    if-nez v6, :cond_a

    .line 514
    .line 515
    const-string v6, "EXTRA_BUG_ASSIGNEE"

    .line 516
    .line 517
    invoke-virtual {v4, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 518
    .line 519
    .line 520
    :cond_a
    iget-object v5, v13, Lniq;->g:Lxyx;

    .line 521
    .line 522
    invoke-virtual {v5}, Lxyx;->b()Z

    .line 523
    .line 524
    .line 525
    move-result v6

    .line 526
    if-nez v6, :cond_b

    .line 527
    .line 528
    invoke-virtual {v5}, Lxyx;->c()[J

    .line 529
    .line 530
    .line 531
    move-result-object v5

    .line 532
    const-string v6, "EXTRA_HOTLIST_ID_LIST"

    .line 533
    .line 534
    invoke-virtual {v4, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[J)Landroid/content/Intent;

    .line 535
    .line 536
    .line 537
    :cond_b
    iget-object v5, v13, Lniq;->f:Lwyx;

    .line 538
    .line 539
    invoke-virtual {v5}, Lwyx;->isEmpty()Z

    .line 540
    .line 541
    .line 542
    move-result v6

    .line 543
    if-nez v6, :cond_e

    .line 544
    .line 545
    move-object v6, v5

    .line 546
    check-cast v6, Lxed;

    .line 547
    .line 548
    iget v6, v6, Lxed;->d:I

    .line 549
    .line 550
    move v7, v10

    .line 551
    const/4 v12, 0x0

    .line 552
    :goto_5
    if-ge v7, v6, :cond_d

    .line 553
    .line 554
    invoke-interface {v5, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 555
    .line 556
    .line 557
    move-result-object v8

    .line 558
    check-cast v8, Landroid/net/Uri;

    .line 559
    .line 560
    new-instance v9, Landroid/content/ClipData$Item;

    .line 561
    .line 562
    invoke-direct {v9, v8}, Landroid/content/ClipData$Item;-><init>(Landroid/net/Uri;)V

    .line 563
    .line 564
    .line 565
    if-nez v12, :cond_c

    .line 566
    .line 567
    new-instance v12, Landroid/content/ClipData;

    .line 568
    .line 569
    const-string v14, "text/uri-list"

    .line 570
    .line 571
    filled-new-array {v14}, [Ljava/lang/String;

    .line 572
    .line 573
    .line 574
    move-result-object v14

    .line 575
    const-string v15, "URIs"

    .line 576
    .line 577
    invoke-direct {v12, v15, v14, v9}, Landroid/content/ClipData;-><init>(Ljava/lang/CharSequence;[Ljava/lang/String;Landroid/content/ClipData$Item;)V

    .line 578
    .line 579
    .line 580
    goto :goto_6

    .line 581
    :cond_c
    invoke-virtual {v12, v9}, Landroid/content/ClipData;->addItem(Landroid/content/ClipData$Item;)V

    .line 582
    .line 583
    .line 584
    :goto_6
    const-string v9, "com.google.android.apps.internal.betterbug"

    .line 585
    .line 586
    invoke-virtual {v0, v9, v8, v11}, Landroid/content/Context;->grantUriPermission(Ljava/lang/String;Landroid/net/Uri;I)V

    .line 587
    .line 588
    .line 589
    add-int/lit8 v7, v7, 0x1

    .line 590
    .line 591
    goto :goto_5

    .line 592
    :cond_d
    if-eqz v12, :cond_e

    .line 593
    .line 594
    invoke-virtual {v4, v12}, Landroid/content/Intent;->setClipData(Landroid/content/ClipData;)V

    .line 595
    .line 596
    .line 597
    invoke-virtual {v4, v11}, Landroid/content/Intent;->addFlags(I)Landroid/content/Intent;

    .line 598
    .line 599
    .line 600
    :cond_e
    iget-object v5, v13, Lniq;->h:Ljava/lang/String;

    .line 601
    .line 602
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 603
    .line 604
    .line 605
    move-result v6

    .line 606
    if-nez v6, :cond_f

    .line 607
    .line 608
    const-string v6, "EXTRA_ANDROID_ISSUE_CATEGORY"

    .line 609
    .line 610
    invoke-virtual {v4, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 611
    .line 612
    .line 613
    :cond_f
    iget-object v5, v13, Lniq;->i:Ljava/lang/String;

    .line 614
    .line 615
    invoke-static {v5}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 616
    .line 617
    .line 618
    move-result v6

    .line 619
    if-nez v6, :cond_10

    .line 620
    .line 621
    const-string v6, "EXTRA_ADDITIONAL_COMMENT"

    .line 622
    .line 623
    invoke-virtual {v4, v6, v5}, Landroid/content/Intent;->putExtra(Ljava/lang/String;Ljava/lang/String;)Landroid/content/Intent;

    .line 624
    .line 625
    .line 626
    :cond_10
    invoke-virtual {v0}, Landroid/content/Context;->getPackageManager()Landroid/content/pm/PackageManager;

    .line 627
    .line 628
    .line 629
    move-result-object v5

    .line 630
    invoke-virtual {v5, v4, v10}, Landroid/content/pm/PackageManager;->queryIntentActivities(Landroid/content/Intent;I)Ljava/util/List;

    .line 631
    .line 632
    .line 633
    move-result-object v5

    .line 634
    invoke-interface {v5}, Ljava/util/List;->isEmpty()Z

    .line 635
    .line 636
    .line 637
    move-result v5

    .line 638
    const-string v11, "BetterBugUtils.java"

    .line 639
    .line 640
    if-eqz v5, :cond_11

    .line 641
    .line 642
    sget-object v0, Lnir;->a:Lxhg;

    .line 643
    .line 644
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 645
    .line 646
    .line 647
    move-result-object v0

    .line 648
    check-cast v0, Lxhd;

    .line 649
    .line 650
    const-string v4, "reportIssueToBetterBug"

    .line 651
    .line 652
    const/16 v5, 0x2f

    .line 653
    .line 654
    const-string v6, "com/google/android/libraries/inputmethod/betterbug/BetterBugUtils"

    .line 655
    .line 656
    invoke-interface {v0, v6, v4, v5, v11}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 657
    .line 658
    .line 659
    move-result-object v0

    .line 660
    check-cast v0, Lxhd;

    .line 661
    .line 662
    const-string v4, "No matching activities, probably better bug is not installed on device."

    .line 663
    .line 664
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 665
    .line 666
    .line 667
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 668
    .line 669
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 670
    .line 671
    .line 672
    move-result-object v0

    .line 673
    goto :goto_7

    .line 674
    :cond_11
    :try_start_0
    invoke-virtual {v0, v4}, Landroid/content/Context;->startActivity(Landroid/content/Intent;)V
    :try_end_0
    .catch Ljava/lang/SecurityException; {:try_start_0 .. :try_end_0} :catch_0

    .line 675
    .line 676
    .line 677
    sget-object v0, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 678
    .line 679
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 680
    .line 681
    .line 682
    move-result-object v0

    .line 683
    goto :goto_7

    .line 684
    :catch_0
    move-exception v0

    .line 685
    move-object v12, v0

    .line 686
    sget-object v0, Lnir;->a:Lxhg;

    .line 687
    .line 688
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 689
    .line 690
    .line 691
    move-result-object v6

    .line 692
    const-string v9, "reportIssueToBetterBug"

    .line 693
    .line 694
    const/16 v10, 0x38

    .line 695
    .line 696
    const-string v7, "Failed to report issue to BetterBug"

    .line 697
    .line 698
    const-string v8, "com/google/android/libraries/inputmethod/betterbug/BetterBugUtils"

    .line 699
    .line 700
    invoke-static/range {v6 .. v12}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 701
    .line 702
    .line 703
    sget-object v0, Ljava/lang/Boolean;->FALSE:Ljava/lang/Boolean;

    .line 704
    .line 705
    invoke-static {v0}, Lxku;->ai(Ljava/lang/Object;)Lycb;

    .line 706
    .line 707
    .line 708
    move-result-object v0

    .line 709
    :goto_7
    new-instance v4, Lfir;

    .line 710
    .line 711
    const/16 v5, 0x11

    .line 712
    .line 713
    invoke-direct {v4, v1, v2, v3, v5}, Lfir;-><init>(Lkeh;Ljava/util/List;Ljava/util/List;I)V

    .line 714
    .line 715
    .line 716
    sget-object v1, Lyav;->a:Lyav;

    .line 717
    .line 718
    invoke-static {v0, v4, v1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 719
    .line 720
    .line 721
    goto :goto_8

    .line 722
    :cond_12
    new-instance v0, Ljava/lang/StringBuilder;

    .line 723
    .line 724
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 725
    .line 726
    .line 727
    iget-object v1, v7, Lnip;->a:Ljava/lang/String;

    .line 728
    .line 729
    if-nez v1, :cond_13

    .line 730
    .line 731
    const-string v1, " issueTitle"

    .line 732
    .line 733
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 734
    .line 735
    .line 736
    :cond_13
    iget-byte v1, v7, Lnip;->j:B

    .line 737
    .line 738
    and-int/2addr v1, v11

    .line 739
    if-nez v1, :cond_14

    .line 740
    .line 741
    const-string v1, " componentId"

    .line 742
    .line 743
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 744
    .line 745
    .line 746
    :cond_14
    iget-object v1, v7, Lnip;->c:Lj$/time/Instant;

    .line 747
    .line 748
    if-nez v1, :cond_15

    .line 749
    .line 750
    const-string v1, " happenedTime"

    .line 751
    .line 752
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 753
    .line 754
    .line 755
    :cond_15
    iget-object v1, v7, Lnip;->d:Ljava/lang/String;

    .line 756
    .line 757
    if-nez v1, :cond_16

    .line 758
    .line 759
    const-string v1, " bugAssignee"

    .line 760
    .line 761
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 762
    .line 763
    .line 764
    :cond_16
    iget-byte v1, v7, Lnip;->j:B

    .line 765
    .line 766
    and-int/lit8 v1, v1, 0x2

    .line 767
    .line 768
    if-nez v1, :cond_17

    .line 769
    .line 770
    const-string v1, " requireBugReport"

    .line 771
    .line 772
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 773
    .line 774
    .line 775
    :cond_17
    iget-object v1, v7, Lnip;->f:Lwyx;

    .line 776
    .line 777
    if-nez v1, :cond_18

    .line 778
    .line 779
    const-string v1, " clipDatas"

    .line 780
    .line 781
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 782
    .line 783
    .line 784
    :cond_18
    iget-object v1, v7, Lnip;->g:Lxyx;

    .line 785
    .line 786
    if-nez v1, :cond_19

    .line 787
    .line 788
    const-string v1, " hotListIds"

    .line 789
    .line 790
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 791
    .line 792
    .line 793
    :cond_19
    iget-object v1, v7, Lnip;->h:Ljava/lang/String;

    .line 794
    .line 795
    if-nez v1, :cond_1a

    .line 796
    .line 797
    const-string v1, " issueCategory"

    .line 798
    .line 799
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 800
    .line 801
    .line 802
    :cond_1a
    iget-object v1, v7, Lnip;->i:Ljava/lang/String;

    .line 803
    .line 804
    if-nez v1, :cond_1b

    .line 805
    .line 806
    const-string v1, " additionalComments"

    .line 807
    .line 808
    invoke-virtual {v0, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 809
    .line 810
    .line 811
    :cond_1b
    new-instance v1, Ljava/lang/IllegalStateException;

    .line 812
    .line 813
    invoke-virtual {v0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 814
    .line 815
    .line 816
    move-result-object v0

    .line 817
    const-string v2, "Missing required properties:"

    .line 818
    .line 819
    invoke-virtual {v2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 820
    .line 821
    .line 822
    move-result-object v0

    .line 823
    invoke-direct {v1, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 824
    .line 825
    .line 826
    throw v1

    .line 827
    :cond_1c
    invoke-virtual {v1, v2, v3}, Lkeh;->f(Ljava/util/List;Ljava/util/List;)V

    .line 828
    .line 829
    .line 830
    :goto_8
    return-void
.end method
