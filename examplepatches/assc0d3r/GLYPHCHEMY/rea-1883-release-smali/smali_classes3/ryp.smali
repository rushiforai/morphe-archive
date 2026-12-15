.class final Lryp;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field static final a:Lomh;

.field static final b:Lomh;

.field static final c:Lomh;

.field static final d:Lomh;

.field private static final e:Lxhg;

.field private static final f:Lrcp;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/conversation/ConversationIteratorUtils"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lryp;->e:Lxhg;

    .line 8
    .line 9
    new-instance v0, Lrcp;

    .line 10
    .line 11
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 12
    .line 13
    .line 14
    sput-object v0, Lryp;->f:Lrcp;

    .line 15
    .line 16
    const-string v0, "skip_context_change_only_sessions"

    .line 17
    .line 18
    const/4 v1, 0x1

    .line 19
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lryp;->a:Lomh;

    .line 24
    .line 25
    const-string v0, "enable_auto_split_for_android_messenger"

    .line 26
    .line 27
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    sput-object v0, Lryp;->b:Lomh;

    .line 32
    .line 33
    const-string v0, "filter_non_opt_in_session"

    .line 34
    .line 35
    const/4 v2, 0x0

    .line 36
    invoke-static {v0, v2}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    sput-object v0, Lryp;->c:Lomh;

    .line 41
    .line 42
    const-string v0, "filter_rambler_contributed_input_view_session"

    .line 43
    .line 44
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    sput-object v0, Lryp;->d:Lomh;

    .line 49
    .line 50
    return-void
.end method

.method static a(JLjava/util/List;Z)Lwyx;
    .locals 7

    .line 1
    sget-object v0, Lzcn;->a:Lzcn;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Laawz;->O()V

    .line 8
    .line 9
    .line 10
    iget-object v1, v0, Laawz;->b:Laaxe;

    .line 11
    .line 12
    check-cast v1, Lzcn;

    .line 13
    .line 14
    iget v2, v1, Lzcn;->b:I

    .line 15
    .line 16
    or-int/lit8 v2, v2, 0x1

    .line 17
    .line 18
    iput v2, v1, Lzcn;->b:I

    .line 19
    .line 20
    iput-wide p0, v1, Lzcn;->c:J

    .line 21
    .line 22
    invoke-virtual {v0, p2}, Laawz;->bO(Ljava/lang/Iterable;)V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v0}, Laawz;->O()V

    .line 26
    .line 27
    .line 28
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 29
    .line 30
    check-cast p0, Lzcn;

    .line 31
    .line 32
    iget p1, p0, Lzcn;->b:I

    .line 33
    .line 34
    or-int/lit8 p1, p1, 0x8

    .line 35
    .line 36
    iput p1, p0, Lzcn;->b:I

    .line 37
    .line 38
    iput-boolean p3, p0, Lzcn;->f:Z

    .line 39
    .line 40
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    check-cast p0, Lzcn;

    .line 45
    .line 46
    sget-object p1, Lryp;->f:Lrcp;

    .line 47
    .line 48
    sget-object p2, Lzcp;->a:Lzcp;

    .line 49
    .line 50
    const-class p2, Lzcp;

    .line 51
    .line 52
    invoke-static {p2}, Laaxe;->H(Ljava/lang/Class;)Laayo;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    invoke-virtual {p0}, Laavp;->j()[B

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    :try_start_0
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/InputProcessUtils;->applyInputActions([B)[B

    .line 61
    .line 62
    .line 63
    move-result-object p0
    :try_end_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_0

    .line 64
    goto :goto_0

    .line 65
    :catch_0
    move-exception v0

    .line 66
    move-object v6, v0

    .line 67
    sget-object p0, Lryp;->e:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    const/16 v4, 0x9c

    .line 74
    .line 75
    const-string v5, "ConversationIteratorUtils.java"

    .line 76
    .line 77
    const-string v1, "InputProcessUtils is not enabled."

    .line 78
    .line 79
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/conversation/ConversationIteratorUtils"

    .line 80
    .line 81
    const-string v3, "applyInputActions"

    .line 82
    .line 83
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 84
    .line 85
    .line 86
    const/4 p0, 0x0

    .line 87
    new-array p0, p0, [B

    .line 88
    .line 89
    :goto_0
    invoke-virtual {p1, p2, p0}, Lrcp;->a(Laayo;[B)Laayi;

    .line 90
    .line 91
    .line 92
    move-result-object p0

    .line 93
    check-cast p0, Lzcp;

    .line 94
    .line 95
    if-nez p0, :cond_0

    .line 96
    .line 97
    sget-object p0, Lxed;->a:Lwyx;

    .line 98
    .line 99
    goto :goto_2

    .line 100
    :cond_0
    if-eqz p3, :cond_4

    .line 101
    .line 102
    iget-object p1, p0, Lzcp;->e:Laaxu;

    .line 103
    .line 104
    invoke-interface {p1}, Ljava/util/List;->isEmpty()Z

    .line 105
    .line 106
    .line 107
    move-result p1

    .line 108
    if-nez p1, :cond_4

    .line 109
    .line 110
    new-instance p1, Lwys;

    .line 111
    .line 112
    const/4 p2, 0x4

    .line 113
    invoke-direct {p1, p2}, Lwym;-><init>(I)V

    .line 114
    .line 115
    .line 116
    iget-object p0, p0, Lzcp;->e:Laaxu;

    .line 117
    .line 118
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 119
    .line 120
    .line 121
    move-result-object p0

    .line 122
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 123
    .line 124
    .line 125
    move-result p2

    .line 126
    if-eqz p2, :cond_3

    .line 127
    .line 128
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object p2

    .line 132
    check-cast p2, Lzco;

    .line 133
    .line 134
    sget-object p3, Lryp;->a:Lomh;

    .line 135
    .line 136
    invoke-interface {p3}, Lomh;->g()Ljava/lang/Object;

    .line 137
    .line 138
    .line 139
    move-result-object p3

    .line 140
    check-cast p3, Ljava/lang/Boolean;

    .line 141
    .line 142
    invoke-virtual {p3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 143
    .line 144
    .line 145
    move-result p3

    .line 146
    if-eqz p3, :cond_1

    .line 147
    .line 148
    iget-boolean p3, p2, Lzco;->c:Z

    .line 149
    .line 150
    if-nez p3, :cond_2

    .line 151
    .line 152
    :cond_1
    iget-object p3, p2, Lzco;->b:Ljava/lang/String;

    .line 153
    .line 154
    invoke-virtual {p3}, Ljava/lang/String;->isEmpty()Z

    .line 155
    .line 156
    .line 157
    move-result p3

    .line 158
    if-nez p3, :cond_2

    .line 159
    .line 160
    iget-object p2, p2, Lzco;->b:Ljava/lang/String;

    .line 161
    .line 162
    invoke-virtual {p1, p2}, Lwys;->h(Ljava/lang/Object;)V

    .line 163
    .line 164
    .line 165
    :cond_2
    goto :goto_1

    .line 166
    :cond_3
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 167
    .line 168
    .line 169
    move-result-object p0

    .line 170
    goto :goto_2

    .line 171
    :cond_4
    sget-object p1, Lryp;->a:Lomh;

    .line 172
    .line 173
    invoke-interface {p1}, Lomh;->g()Ljava/lang/Object;

    .line 174
    .line 175
    .line 176
    move-result-object p1

    .line 177
    check-cast p1, Ljava/lang/Boolean;

    .line 178
    .line 179
    invoke-virtual {p1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 180
    .line 181
    .line 182
    move-result p1

    .line 183
    if-eqz p1, :cond_5

    .line 184
    .line 185
    iget-boolean p1, p0, Lzcp;->d:Z

    .line 186
    .line 187
    if-eqz p1, :cond_5

    .line 188
    .line 189
    sget-object p0, Lxed;->a:Lwyx;

    .line 190
    .line 191
    goto :goto_2

    .line 192
    :cond_5
    iget-object p1, p0, Lzcp;->c:Ljava/lang/String;

    .line 193
    .line 194
    invoke-virtual {p1}, Ljava/lang/String;->isEmpty()Z

    .line 195
    .line 196
    .line 197
    move-result p1

    .line 198
    if-eqz p1, :cond_6

    .line 199
    .line 200
    sget-object p0, Lxed;->a:Lwyx;

    .line 201
    .line 202
    goto :goto_2

    .line 203
    :cond_6
    iget-object p0, p0, Lzcp;->c:Ljava/lang/String;

    .line 204
    .line 205
    invoke-static {p0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 206
    .line 207
    .line 208
    move-result-object p0

    .line 209
    :goto_2
    return-object p0
.end method

.method static b(Ljava/util/List;)Ljava/util/List;
    .locals 10

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/util/HashSet;-><init>()V

    .line 4
    .line 5
    .line 6
    sget-object v1, Lryp;->d:Lomh;

    .line 7
    .line 8
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object v1

    .line 12
    check-cast v1, Ljava/lang/Boolean;

    .line 13
    .line 14
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    const-string v2, "__input_view_session_id"

    .line 19
    .line 20
    const-wide/16 v3, 0x0

    .line 21
    .line 22
    if-eqz v1, :cond_1

    .line 23
    .line 24
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 29
    .line 30
    .line 31
    move-result v5

    .line 32
    if-eqz v5, :cond_1

    .line 33
    .line 34
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    move-result-object v5

    .line 38
    check-cast v5, Lscw;

    .line 39
    .line 40
    iget-object v6, v5, Lscw;->d:Lrdp;

    .line 41
    .line 42
    invoke-virtual {v6, v2, v3, v4}, Lrdp;->a(Ljava/lang/String;J)J

    .line 43
    .line 44
    .line 45
    move-result-wide v6

    .line 46
    cmp-long v8, v6, v3

    .line 47
    .line 48
    if-eqz v8, :cond_0

    .line 49
    .line 50
    invoke-virtual {v5}, Lscw;->b()Laayi;

    .line 51
    .line 52
    .line 53
    move-result-object v5

    .line 54
    check-cast v5, Lzli;

    .line 55
    .line 56
    iget-boolean v5, v5, Lzli;->A:Z

    .line 57
    .line 58
    if-eqz v5, :cond_0

    .line 59
    .line 60
    invoke-static {v6, v7}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 61
    .line 62
    .line 63
    move-result-object v5

    .line 64
    invoke-interface {v0, v5}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 65
    .line 66
    .line 67
    :cond_0
    goto :goto_0

    .line 68
    :cond_1
    new-instance v1, Ljava/util/ArrayList;

    .line 69
    .line 70
    invoke-direct {v1}, Ljava/util/ArrayList;-><init>()V

    .line 71
    .line 72
    .line 73
    new-instance v5, Ljava/util/HashSet;

    .line 74
    .line 75
    invoke-direct {v5}, Ljava/util/HashSet;-><init>()V

    .line 76
    .line 77
    .line 78
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 79
    .line 80
    .line 81
    move-result-object p0

    .line 82
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 83
    .line 84
    .line 85
    move-result v6

    .line 86
    if-eqz v6, :cond_5

    .line 87
    .line 88
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 89
    .line 90
    .line 91
    move-result-object v6

    .line 92
    check-cast v6, Lscw;

    .line 93
    .line 94
    sget-object v7, Lryp;->c:Lomh;

    .line 95
    .line 96
    invoke-interface {v7}, Lomh;->g()Ljava/lang/Object;

    .line 97
    .line 98
    .line 99
    move-result-object v7

    .line 100
    check-cast v7, Ljava/lang/Boolean;

    .line 101
    .line 102
    invoke-virtual {v7}, Ljava/lang/Boolean;->booleanValue()Z

    .line 103
    .line 104
    .line 105
    move-result v7

    .line 106
    if-eqz v7, :cond_2

    .line 107
    .line 108
    invoke-virtual {v6}, Lscw;->b()Laayi;

    .line 109
    .line 110
    .line 111
    move-result-object v7

    .line 112
    check-cast v7, Lzli;

    .line 113
    .line 114
    iget-boolean v7, v7, Lzli;->z:Z

    .line 115
    .line 116
    if-eqz v7, :cond_4

    .line 117
    .line 118
    :cond_2
    iget-object v7, v6, Lscw;->d:Lrdp;

    .line 119
    .line 120
    invoke-virtual {v7, v2, v3, v4}, Lrdp;->a(Ljava/lang/String;J)J

    .line 121
    .line 122
    .line 123
    move-result-wide v7

    .line 124
    cmp-long v9, v7, v3

    .line 125
    .line 126
    if-eqz v9, :cond_3

    .line 127
    .line 128
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 129
    .line 130
    .line 131
    move-result-object v7

    .line 132
    invoke-interface {v5, v7}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 133
    .line 134
    .line 135
    move-result v8

    .line 136
    if-eqz v8, :cond_4

    .line 137
    .line 138
    invoke-interface {v0, v7}, Ljava/util/Set;->contains(Ljava/lang/Object;)Z

    .line 139
    .line 140
    .line 141
    move-result v7

    .line 142
    if-nez v7, :cond_4

    .line 143
    .line 144
    :cond_3
    invoke-interface {v1, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 145
    .line 146
    .line 147
    :cond_4
    goto :goto_1

    .line 148
    :cond_5
    return-object v1
.end method

.method static c(Ljava/util/List;Lryt;)V
    .locals 2

    .line 1
    sget-object v0, Lryt;->a:Lryt;

    .line 2
    .line 3
    const/4 v1, 0x2

    .line 4
    if-ne p1, v0, :cond_0

    .line 5
    .line 6
    new-instance p1, Lryb;

    .line 7
    .line 8
    invoke-direct {p1, v1}, Lryb;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p1}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    invoke-static {p0, p1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 16
    .line 17
    .line 18
    goto :goto_0

    .line 19
    :cond_0
    new-instance p1, Lryb;

    .line 20
    .line 21
    invoke-direct {p1, v1}, Lryb;-><init>(I)V

    .line 22
    .line 23
    .line 24
    invoke-static {p1}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 25
    .line 26
    .line 27
    move-result-object p1

    .line 28
    invoke-static {p1}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    invoke-static {p0, p1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 33
    .line 34
    .line 35
    :goto_0
    return-void
.end method

.method static d(Lscn;Lrdg;J)Ljava/util/List;
    .locals 4

    .line 1
    :try_start_0
    invoke-virtual {p0, p1, p2, p3}, Lscn;->j(Lrdg;J)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0
    :try_end_0
    .catch Landroid/database/sqlite/SQLiteBlobTooBigException; {:try_start_0 .. :try_end_0} :catch_0

    .line 5
    goto :goto_0

    .line 6
    :catch_0
    move-exception p0

    .line 7
    sget-object v0, Lryp;->e:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    check-cast p0, Lxhd;

    .line 20
    .line 21
    const/16 v0, 0x79

    .line 22
    .line 23
    const-string v1, "ConversationIteratorUtils.java"

    .line 24
    .line 25
    const-string v2, "com/google/android/libraries/inputmethod/trainingcache/conversation/ConversationIteratorUtils"

    .line 26
    .line 27
    const-string v3, "getDataBySessionOrEmpty"

    .line 28
    .line 29
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    invoke-interface {p1}, Lrdg;->d()Ljava/lang/String;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    const-string v0, "Skipping session %d: its %s row is too big to read."

    .line 40
    .line 41
    invoke-interface {p0, v0, p2, p3, p1}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Lxed;->a:Lwyx;

    .line 45
    .line 46
    :goto_0
    return-object p0
.end method

.method static e(Lscn;Lscw;Ljava/util/List;Lrys;Lryo;)V
    .locals 9

    .line 1
    sget-object v0, Lsac;->e:Lsac;

    .line 2
    .line 3
    iget-wide v1, p1, Lscw;->b:J

    .line 4
    .line 5
    invoke-static {p0, v0, v1, v2}, Lryp;->d(Lscn;Lrdg;J)Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 10
    .line 11
    .line 12
    move-result v3

    .line 13
    const/4 v4, 0x1

    .line 14
    if-le v3, v4, :cond_0

    .line 15
    .line 16
    sget-object v3, Lryp;->e:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v3}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v3

    .line 22
    check-cast v3, Lxhd;

    .line 23
    .line 24
    const/16 v5, 0x88

    .line 25
    .line 26
    const-string v6, "ConversationIteratorUtils.java"

    .line 27
    .line 28
    const-string v7, "com/google/android/libraries/inputmethod/trainingcache/conversation/ConversationIteratorUtils"

    .line 29
    .line 30
    const-string v8, "getSerializedInputActions"

    .line 31
    .line 32
    invoke-interface {v3, v7, v8, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Lxhd;

    .line 37
    .line 38
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    const-string v5, "Abnormal count of input action collections: %d, should be <= 1."

    .line 43
    .line 44
    invoke-interface {v3, v5, v0}, Lxhd;->u(Ljava/lang/String;I)V

    .line 45
    .line 46
    .line 47
    const/4 v0, 0x0

    .line 48
    goto :goto_0

    .line 49
    :cond_0
    invoke-static {v0}, Lwcs;->aJ(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Lscw;

    .line 54
    .line 55
    :goto_0
    if-eqz v0, :cond_1

    .line 56
    .line 57
    invoke-virtual {v0}, Lscw;->b()Laayi;

    .line 58
    .line 59
    .line 60
    move-result-object v0

    .line 61
    check-cast v0, Lzct;

    .line 62
    .line 63
    iget-object v0, v0, Lzct;->b:Laaxu;

    .line 64
    .line 65
    new-instance v3, Lqbv;

    .line 66
    .line 67
    const/16 v5, 0x13

    .line 68
    .line 69
    invoke-direct {v3, v5}, Lqbv;-><init>(I)V

    .line 70
    .line 71
    .line 72
    invoke-static {v0, v3}, Lwcs;->ad(Ljava/util/List;Lwqz;)Ljava/util/List;

    .line 73
    .line 74
    .line 75
    move-result-object v0

    .line 76
    goto :goto_1

    .line 77
    :cond_1
    sget-object v0, Lxed;->a:Lwyx;

    .line 78
    .line 79
    :goto_1
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 80
    .line 81
    .line 82
    move-result v3

    .line 83
    if-nez v3, :cond_5

    .line 84
    .line 85
    sget-object v3, Lryp;->b:Lomh;

    .line 86
    .line 87
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 88
    .line 89
    .line 90
    move-result-object v3

    .line 91
    check-cast v3, Ljava/lang/Boolean;

    .line 92
    .line 93
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 94
    .line 95
    .line 96
    move-result v3

    .line 97
    const/4 v5, 0x0

    .line 98
    if-eqz v3, :cond_2

    .line 99
    .line 100
    invoke-virtual {p1}, Lscw;->b()Laayi;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Lzli;

    .line 105
    .line 106
    iget-object v3, v3, Lzli;->l:Ljava/lang/String;

    .line 107
    .line 108
    const-string v6, "com.google.android.apps.messaging"

    .line 109
    .line 110
    invoke-virtual {v3, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 111
    .line 112
    .line 113
    move-result v3

    .line 114
    if-nez v3, :cond_3

    .line 115
    .line 116
    :cond_2
    move v4, v5

    .line 117
    :cond_3
    invoke-interface {p4, v1, v2, v0, v4}, Lryo;->a(JLjava/util/List;Z)Lwyx;

    .line 118
    .line 119
    .line 120
    move-result-object p4

    .line 121
    :goto_2
    move-object v0, p4

    .line 122
    check-cast v0, Lxed;

    .line 123
    .line 124
    iget v0, v0, Lxed;->d:I

    .line 125
    .line 126
    if-ge v5, v0, :cond_5

    .line 127
    .line 128
    invoke-virtual {p4, v5}, Lwyx;->get(I)Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v0

    .line 132
    check-cast v0, Ljava/lang/String;

    .line 133
    .line 134
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 135
    .line 136
    .line 137
    move-result v3

    .line 138
    if-nez v3, :cond_4

    .line 139
    .line 140
    iget-object v3, p1, Lscw;->a:Lj$/time/Instant;

    .line 141
    .line 142
    int-to-long v6, v5

    .line 143
    new-instance v4, Lryr;

    .line 144
    .line 145
    invoke-virtual {v3, v6, v7}, Lj$/time/Instant;->plusMillis(J)Lj$/time/Instant;

    .line 146
    .line 147
    .line 148
    move-result-object v3

    .line 149
    invoke-direct {v4, v0, v3, p3}, Lryr;-><init>(Ljava/lang/String;Lj$/time/Instant;Lrys;)V

    .line 150
    .line 151
    .line 152
    invoke-interface {p2, v4}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 153
    .line 154
    .line 155
    :cond_4
    add-int/lit8 v5, v5, 0x1

    .line 156
    .line 157
    goto :goto_2

    .line 158
    :cond_5
    sget-object p1, Lsac;->i:Lsac;

    .line 159
    .line 160
    invoke-static {p0, p1, v1, v2}, Lryp;->d(Lscn;Lrdg;J)Ljava/util/List;

    .line 161
    .line 162
    .line 163
    move-result-object p0

    .line 164
    new-instance p1, Ljava/util/ArrayList;

    .line 165
    .line 166
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 167
    .line 168
    .line 169
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 170
    .line 171
    .line 172
    move-result-object p0

    .line 173
    const-string p4, ""

    .line 174
    .line 175
    move-object v0, p4

    .line 176
    :goto_3
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 177
    .line 178
    .line 179
    move-result v1

    .line 180
    if-eqz v1, :cond_16

    .line 181
    .line 182
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 183
    .line 184
    .line 185
    move-result-object v1

    .line 186
    check-cast v1, Lscw;

    .line 187
    .line 188
    invoke-virtual {v1}, Lscw;->b()Laayi;

    .line 189
    .line 190
    .line 191
    move-result-object v2

    .line 192
    check-cast v2, Lmlf;

    .line 193
    .line 194
    new-instance v3, Ljava/lang/StringBuilder;

    .line 195
    .line 196
    invoke-direct {v3}, Ljava/lang/StringBuilder;-><init>()V

    .line 197
    .line 198
    .line 199
    iget-object v2, v2, Lmlf;->b:Laaxu;

    .line 200
    .line 201
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 202
    .line 203
    .line 204
    move-result-object v2

    .line 205
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 206
    .line 207
    .line 208
    move-result v4

    .line 209
    if-eqz v4, :cond_14

    .line 210
    .line 211
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 212
    .line 213
    .line 214
    move-result-object v4

    .line 215
    check-cast v4, Lmkt;

    .line 216
    .line 217
    iget v5, v4, Lmkt;->b:I

    .line 218
    .line 219
    and-int/lit8 v5, v5, 0x2

    .line 220
    .line 221
    if-eqz v5, :cond_13

    .line 222
    .line 223
    iget-object v5, v4, Lmkt;->d:Lmli;

    .line 224
    .line 225
    if-nez v5, :cond_6

    .line 226
    .line 227
    sget-object v5, Lmli;->a:Lmli;

    .line 228
    .line 229
    :cond_6
    iget v5, v5, Lmli;->b:I

    .line 230
    .line 231
    and-int/lit8 v5, v5, 0x8

    .line 232
    .line 233
    if-eqz v5, :cond_e

    .line 234
    .line 235
    iget-object v5, v4, Lmkt;->d:Lmli;

    .line 236
    .line 237
    if-nez v5, :cond_7

    .line 238
    .line 239
    sget-object v5, Lmli;->a:Lmli;

    .line 240
    .line 241
    :cond_7
    iget-object v5, v5, Lmli;->e:Lmlo;

    .line 242
    .line 243
    if-nez v5, :cond_8

    .line 244
    .line 245
    sget-object v5, Lmlo;->a:Lmlo;

    .line 246
    .line 247
    :cond_8
    iget-object v5, v5, Lmlo;->c:Ljava/lang/String;

    .line 248
    .line 249
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 250
    .line 251
    .line 252
    move-result v5

    .line 253
    if-nez v5, :cond_e

    .line 254
    .line 255
    new-instance v5, Ljava/lang/StringBuilder;

    .line 256
    .line 257
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 258
    .line 259
    .line 260
    iget-object v6, v4, Lmkt;->d:Lmli;

    .line 261
    .line 262
    if-nez v6, :cond_9

    .line 263
    .line 264
    sget-object v6, Lmli;->a:Lmli;

    .line 265
    .line 266
    :cond_9
    iget-object v6, v6, Lmli;->e:Lmlo;

    .line 267
    .line 268
    if-nez v6, :cond_a

    .line 269
    .line 270
    sget-object v6, Lmlo;->a:Lmlo;

    .line 271
    .line 272
    :cond_a
    iget-object v6, v6, Lmlo;->c:Ljava/lang/String;

    .line 273
    .line 274
    invoke-virtual {v5, v6}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 275
    .line 276
    .line 277
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object v5

    .line 281
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 282
    .line 283
    .line 284
    move-result v6

    .line 285
    if-eqz v6, :cond_d

    .line 286
    .line 287
    iget-object v5, v4, Lmkt;->d:Lmli;

    .line 288
    .line 289
    if-nez v5, :cond_b

    .line 290
    .line 291
    sget-object v5, Lmli;->a:Lmli;

    .line 292
    .line 293
    :cond_b
    iget-object v5, v5, Lmli;->e:Lmlo;

    .line 294
    .line 295
    if-nez v5, :cond_c

    .line 296
    .line 297
    sget-object v5, Lmlo;->a:Lmlo;

    .line 298
    .line 299
    :cond_c
    iget-object v5, v5, Lmlo;->c:Ljava/lang/String;

    .line 300
    .line 301
    :cond_d
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 302
    .line 303
    .line 304
    move-result v6

    .line 305
    if-nez v6, :cond_e

    .line 306
    .line 307
    invoke-virtual {v3, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 308
    .line 309
    .line 310
    move-object v0, p4

    .line 311
    :cond_e
    iget-object v5, v4, Lmkt;->d:Lmli;

    .line 312
    .line 313
    if-nez v5, :cond_f

    .line 314
    .line 315
    sget-object v5, Lmli;->a:Lmli;

    .line 316
    .line 317
    :cond_f
    iget v5, v5, Lmli;->b:I

    .line 318
    .line 319
    and-int/lit8 v5, v5, 0x10

    .line 320
    .line 321
    if-eqz v5, :cond_13

    .line 322
    .line 323
    new-instance v0, Ljava/lang/StringBuilder;

    .line 324
    .line 325
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 326
    .line 327
    .line 328
    iget-object v4, v4, Lmkt;->d:Lmli;

    .line 329
    .line 330
    if-nez v4, :cond_10

    .line 331
    .line 332
    sget-object v4, Lmli;->a:Lmli;

    .line 333
    .line 334
    :cond_10
    iget-object v4, v4, Lmli;->f:Lmll;

    .line 335
    .line 336
    if-nez v4, :cond_11

    .line 337
    .line 338
    sget-object v4, Lmll;->a:Lmll;

    .line 339
    .line 340
    :cond_11
    iget-object v4, v4, Lmll;->c:Laaxu;

    .line 341
    .line 342
    invoke-interface {v4}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 343
    .line 344
    .line 345
    move-result-object v4

    .line 346
    :goto_5
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 347
    .line 348
    .line 349
    move-result v5

    .line 350
    if-eqz v5, :cond_12

    .line 351
    .line 352
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 353
    .line 354
    .line 355
    move-result-object v5

    .line 356
    check-cast v5, Lmlk;

    .line 357
    .line 358
    iget-object v5, v5, Lmlk;->c:Ljava/lang/String;

    .line 359
    .line 360
    invoke-virtual {v0, v5}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 361
    .line 362
    .line 363
    goto :goto_5

    .line 364
    :cond_12
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 365
    .line 366
    .line 367
    move-result-object v0

    .line 368
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 369
    .line 370
    .line 371
    move-result v4

    .line 372
    if-eqz v4, :cond_13

    .line 373
    .line 374
    move-object v0, p4

    .line 375
    :cond_13
    goto/16 :goto_4

    .line 376
    .line 377
    :cond_14
    invoke-virtual {v3, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 378
    .line 379
    .line 380
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->length()I

    .line 381
    .line 382
    .line 383
    move-result v2

    .line 384
    if-lez v2, :cond_15

    .line 385
    .line 386
    new-instance v2, Lryr;

    .line 387
    .line 388
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 389
    .line 390
    .line 391
    move-result-object v3

    .line 392
    iget-object v1, v1, Lscw;->a:Lj$/time/Instant;

    .line 393
    .line 394
    invoke-direct {v2, v3, v1, p3}, Lryr;-><init>(Ljava/lang/String;Lj$/time/Instant;Lrys;)V

    .line 395
    .line 396
    .line 397
    invoke-interface {p1, v2}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 398
    .line 399
    .line 400
    :cond_15
    goto/16 :goto_3

    .line 401
    .line 402
    :cond_16
    invoke-interface {p2, p1}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 403
    .line 404
    .line 405
    return-void
.end method
