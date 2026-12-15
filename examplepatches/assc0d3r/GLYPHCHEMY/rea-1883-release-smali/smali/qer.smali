.class public final Lqer;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqeo;
.implements Lqem;
.implements Ltuw;


# static fields
.field public static final A:Lqev;


# instance fields
.field public B:Lysr;

.field private final C:Lqfz;

.field public final a:Ljava/util/ArrayList;

.field public b:Ljava/lang/String;

.field public c:Ljava/lang/String;

.field public d:Ljava/lang/String;

.field public e:I

.field public f:Ljava/lang/String;

.field public g:Z

.field public h:Z

.field public i:Z

.field public j:I

.field public k:I

.field public l:Ljava/lang/String;

.field public m:Z

.field public n:I

.field public o:I

.field public p:Z

.field public q:Z

.field public r:Z

.field public final s:Ljava/util/Map;

.field public t:I

.field public v:Z

.field public w:Ljava/lang/String;

.field public x:Z

.field public final y:Lqek;

.field public final z:Lqgo;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    new-instance v0, Lqev;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-direct {v0, v1}, Lqev;-><init>([B)V

    .line 5
    .line 6
    .line 7
    sput-object v0, Lqer;->A:Lqev;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lqer;->a:Ljava/util/ArrayList;

    .line 10
    .line 11
    const-string v0, "IME_STRING_ID"

    .line 12
    .line 13
    iput-object v0, p0, Lqer;->b:Ljava/lang/String;

    .line 14
    .line 15
    const-string v0, "com.google.android.libraries.inputmethod.ime.DummyIme"

    .line 16
    .line 17
    iput-object v0, p0, Lqer;->c:Ljava/lang/String;

    .line 18
    .line 19
    const-string v0, "und"

    .line 20
    .line 21
    iput-object v0, p0, Lqer;->d:Ljava/lang/String;

    .line 22
    .line 23
    const/4 v0, 0x1

    .line 24
    iput-boolean v0, p0, Lqer;->g:Z

    .line 25
    .line 26
    const/16 v1, 0x1002

    .line 27
    .line 28
    iput v1, p0, Lqer;->n:I

    .line 29
    .line 30
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 31
    .line 32
    invoke-direct {v1}, Ljava/util/LinkedHashMap;-><init>()V

    .line 33
    .line 34
    .line 35
    iput-object v1, p0, Lqer;->s:Ljava/util/Map;

    .line 36
    .line 37
    iput-boolean v0, p0, Lqer;->v:Z

    .line 38
    .line 39
    new-instance v0, Lqek;

    .line 40
    .line 41
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 42
    .line 43
    .line 44
    iput-object v0, p0, Lqer;->y:Lqek;

    .line 45
    .line 46
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;->a:Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;

    .line 47
    .line 48
    new-instance v0, Lqgo;

    .line 49
    .line 50
    invoke-direct {v0}, Lqgo;-><init>()V

    .line 51
    .line 52
    .line 53
    iput-object v0, p0, Lqer;->z:Lqgo;

    .line 54
    .line 55
    sget-object v0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->a:Lxhg;

    .line 56
    .line 57
    new-instance v0, Lqfz;

    .line 58
    .line 59
    invoke-direct {v0}, Lqfz;-><init>()V

    .line 60
    .line 61
    .line 62
    iput-object v0, p0, Lqer;->C:Lqfz;

    .line 63
    .line 64
    return-void
.end method


# virtual methods
.method public final a(Ltux;)V
    .locals 4

    .line 1
    invoke-static {p1, p0}, Lqen;->a(Ltux;Lqem;)Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_6

    .line 6
    .line 7
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x0

    .line 12
    if-eqz v0, :cond_8

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/lang/String;->hashCode()I

    .line 15
    .line 16
    .line 17
    move-result v2

    .line 18
    const v3, -0x2e1efbd9

    .line 19
    .line 20
    .line 21
    if-eq v2, v3, :cond_1

    .line 22
    .line 23
    const v3, 0x192a4621

    .line 24
    .line 25
    .line 26
    if-eq v2, v3, :cond_0

    .line 27
    .line 28
    const v3, 0x58b25431

    .line 29
    .line 30
    .line 31
    if-ne v2, v3, :cond_7

    .line 32
    .line 33
    const-string v2, "extra_values"

    .line 34
    .line 35
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    if-eqz v0, :cond_7

    .line 40
    .line 41
    iget-object p0, p0, Lqer;->y:Lqek;

    .line 42
    .line 43
    invoke-virtual {p0, p1}, Lqek;->e(Ltux;)V

    .line 44
    .line 45
    .line 46
    goto :goto_2

    .line 47
    :cond_0
    const-string v2, "processors"

    .line 48
    .line 49
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_7

    .line 54
    .line 55
    iget-object p0, p0, Lqer;->z:Lqgo;

    .line 56
    .line 57
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 58
    .line 59
    .line 60
    goto :goto_2

    .line 61
    :cond_1
    const-string v2, "keyboard_group"

    .line 62
    .line 63
    invoke-virtual {v0, v2}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 64
    .line 65
    .line 66
    move-result v0

    .line 67
    if-eqz v0, :cond_7

    .line 68
    .line 69
    iget-object v0, p0, Lqer;->C:Lqfz;

    .line 70
    .line 71
    invoke-virtual {v0}, Lqfz;->f()V

    .line 72
    .line 73
    .line 74
    invoke-virtual {v0, p1}, Lqfz;->e(Ltux;)V

    .line 75
    .line 76
    .line 77
    new-instance p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 78
    .line 79
    invoke-direct {p1, v0}, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;-><init>(Lqfz;)V

    .line 80
    .line 81
    .line 82
    iget-object p0, p0, Lqer;->a:Ljava/util/ArrayList;

    .line 83
    .line 84
    invoke-virtual {p0}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 85
    .line 86
    .line 87
    move-result-object v0

    .line 88
    const-string v2, "iterator(...)"

    .line 89
    .line 90
    invoke-static {v0, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 91
    .line 92
    .line 93
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 94
    .line 95
    .line 96
    move-result v2

    .line 97
    if-eqz v2, :cond_3

    .line 98
    .line 99
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v2

    .line 103
    const-string v3, "next(...)"

    .line 104
    .line 105
    invoke-static {v2, v3}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 106
    .line 107
    .line 108
    check-cast v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 109
    .line 110
    iget-object v2, v2, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 111
    .line 112
    iget-object v3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 113
    .line 114
    invoke-static {v2, v3}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 115
    .line 116
    .line 117
    move-result v2

    .line 118
    if-nez v2, :cond_2

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_2
    const-string p0, "Duplicated keyboard group: "

    .line 122
    .line 123
    invoke-virtual {p0, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 124
    .line 125
    .line 126
    move-result-object p0

    .line 127
    new-instance p1, Lwsr;

    .line 128
    .line 129
    invoke-direct {p1, p0}, Lwsr;-><init>(Ljava/lang/String;)V

    .line 130
    .line 131
    .line 132
    throw p1

    .line 133
    :cond_3
    iget v0, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->j:I

    .line 134
    .line 135
    if-lez v0, :cond_5

    .line 136
    .line 137
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 138
    .line 139
    .line 140
    move-result v2

    .line 141
    :goto_1
    if-ge v1, v2, :cond_5

    .line 142
    .line 143
    invoke-virtual {p0, v1}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 144
    .line 145
    .line 146
    move-result-object v3

    .line 147
    check-cast v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 148
    .line 149
    iget v3, v3, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->j:I

    .line 150
    .line 151
    if-ge v0, v3, :cond_4

    .line 152
    .line 153
    invoke-virtual {p0, v1, p1}, Ljava/util/ArrayList;->add(ILjava/lang/Object;)V

    .line 154
    .line 155
    .line 156
    goto :goto_2

    .line 157
    :cond_4
    add-int/lit8 v1, v1, 0x1

    .line 158
    .line 159
    goto :goto_1

    .line 160
    :cond_5
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 161
    .line 162
    .line 163
    :cond_6
    :goto_2
    return-void

    .line 164
    :cond_7
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 165
    .line 166
    .line 167
    move-result-object p0

    .line 168
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 169
    .line 170
    .line 171
    move-result-object p0

    .line 172
    new-array v0, v1, [Ljava/lang/Object;

    .line 173
    .line 174
    const-string v1, "Unexpected xml node:"

    .line 175
    .line 176
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 177
    .line 178
    .line 179
    move-result-object p0

    .line 180
    invoke-virtual {p1, p0, v0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 181
    .line 182
    .line 183
    move-result-object p0

    .line 184
    throw p0

    .line 185
    :cond_8
    invoke-virtual {p1}, Ltux;->c()Ljava/lang/String;

    .line 186
    .line 187
    .line 188
    move-result-object p0

    .line 189
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object p0

    .line 193
    new-array v0, v1, [Ljava/lang/Object;

    .line 194
    .line 195
    const-string v1, "Unexpected xml node: "

    .line 196
    .line 197
    invoke-virtual {v1, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object p0

    .line 201
    invoke-virtual {p1, p0, v0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 202
    .line 203
    .line 204
    move-result-object p0

    .line 205
    throw p0
.end method

.method public final b(Ljava/lang/String;)Lcom/google/android/libraries/inputmethod/metadata/ImeDef;
    .locals 28

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    iget-object v2, v0, Lqer;->d:Ljava/lang/String;

    .line 6
    .line 7
    invoke-static {v2}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 8
    .line 9
    .line 10
    move-result v2

    .line 11
    if-nez v2, :cond_7

    .line 12
    .line 13
    new-instance v2, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 14
    .line 15
    iget-object v3, v0, Lqer;->b:Ljava/lang/String;

    .line 16
    .line 17
    move-object v4, v2

    .line 18
    iget-object v2, v0, Lqer;->c:Ljava/lang/String;

    .line 19
    .line 20
    move-object v5, v3

    .line 21
    iget-object v3, v0, Lqer;->d:Ljava/lang/String;

    .line 22
    .line 23
    invoke-static {v3}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 24
    .line 25
    .line 26
    move-result-object v6

    .line 27
    if-nez v6, :cond_0

    .line 28
    .line 29
    new-instance v6, Lsku;

    .line 30
    .line 31
    invoke-direct {v6}, Lsku;-><init>()V

    .line 32
    .line 33
    .line 34
    invoke-virtual {v6, v3}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 35
    .line 36
    .line 37
    move-result-object v6

    .line 38
    :cond_0
    const-string v7, "fromString(...)"

    .line 39
    .line 40
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 41
    .line 42
    .line 43
    move-object v7, v5

    .line 44
    iget v5, v0, Lqer;->e:I

    .line 45
    .line 46
    iget-object v8, v0, Lqer;->a:Ljava/util/ArrayList;

    .line 47
    .line 48
    invoke-virtual {v8}, Ljava/util/ArrayList;->isEmpty()Z

    .line 49
    .line 50
    .line 51
    move-result v9

    .line 52
    const/4 v10, 0x0

    .line 53
    if-eqz v9, :cond_1

    .line 54
    .line 55
    sget-object v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->b:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    if-eqz v1, :cond_3

    .line 59
    .line 60
    invoke-virtual {v8}, Ljava/util/ArrayList;->iterator()Ljava/util/Iterator;

    .line 61
    .line 62
    .line 63
    move-result-object v9

    .line 64
    const-string v11, "iterator(...)"

    .line 65
    .line 66
    invoke-static {v9, v11}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 67
    .line 68
    .line 69
    :goto_0
    invoke-interface {v9}, Ljava/util/Iterator;->hasNext()Z

    .line 70
    .line 71
    .line 72
    move-result v11

    .line 73
    if-eqz v11, :cond_3

    .line 74
    .line 75
    invoke-interface {v9}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 76
    .line 77
    .line 78
    move-result-object v11

    .line 79
    const-string v12, "next(...)"

    .line 80
    .line 81
    invoke-static {v11, v12}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 82
    .line 83
    .line 84
    check-cast v11, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 85
    .line 86
    iget-object v12, v11, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->c:Ljava/lang/String;

    .line 87
    .line 88
    invoke-static {v1, v12}, Lacyo;->k(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 89
    .line 90
    .line 91
    move-result v12

    .line 92
    if-eqz v12, :cond_2

    .line 93
    .line 94
    move-object v8, v7

    .line 95
    move-object v1, v11

    .line 96
    goto :goto_2

    .line 97
    :cond_2
    goto :goto_0

    .line 98
    :cond_3
    invoke-virtual {v8, v10}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 99
    .line 100
    .line 101
    move-result-object v1

    .line 102
    const-string v8, "get(...)"

    .line 103
    .line 104
    invoke-static {v1, v8}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    check-cast v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 108
    .line 109
    :goto_1
    move-object v8, v7

    .line 110
    :goto_2
    iget-object v7, v0, Lqer;->f:Ljava/lang/String;

    .line 111
    .line 112
    move-object v9, v4

    .line 113
    move-object v4, v6

    .line 114
    move-object v6, v1

    .line 115
    move-object v1, v8

    .line 116
    iget-boolean v8, v0, Lqer;->g:Z

    .line 117
    .line 118
    move-object v11, v9

    .line 119
    iget-boolean v9, v0, Lqer;->h:Z

    .line 120
    .line 121
    iget-boolean v12, v0, Lqer;->i:Z

    .line 122
    .line 123
    move-object v13, v11

    .line 124
    iget v11, v0, Lqer;->j:I

    .line 125
    .line 126
    move v14, v12

    .line 127
    iget v12, v0, Lqer;->k:I

    .line 128
    .line 129
    move-object v15, v13

    .line 130
    iget-object v13, v0, Lqer;->l:Ljava/lang/String;

    .line 131
    .line 132
    move/from16 v16, v14

    .line 133
    .line 134
    iget-boolean v14, v0, Lqer;->m:Z

    .line 135
    .line 136
    iget-object v10, v0, Lqer;->y:Lqek;

    .line 137
    .line 138
    move-object/from16 p1, v1

    .line 139
    .line 140
    iget-object v1, v0, Lqer;->z:Lqgo;

    .line 141
    .line 142
    iget-object v1, v1, Lqgo;->a:Ljava/util/List;

    .line 143
    .line 144
    invoke-virtual {v10}, Lqek;->b()Lqel;

    .line 145
    .line 146
    .line 147
    move-result-object v10

    .line 148
    invoke-interface {v1}, Ljava/util/Collection;->isEmpty()Z

    .line 149
    .line 150
    .line 151
    move-result v18

    .line 152
    if-nez v18, :cond_4

    .line 153
    .line 154
    move-object/from16 v18, v2

    .line 155
    .line 156
    new-instance v2, Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;

    .line 157
    .line 158
    move-object/from16 v19, v3

    .line 159
    .line 160
    const/4 v3, 0x0

    .line 161
    new-array v3, v3, [Ljava/lang/String;

    .line 162
    .line 163
    invoke-interface {v1, v3}, Ljava/util/Collection;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 164
    .line 165
    .line 166
    move-result-object v1

    .line 167
    check-cast v1, [Ljava/lang/String;

    .line 168
    .line 169
    invoke-direct {v2, v1}, Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;-><init>([Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    goto :goto_3

    .line 173
    :cond_4
    move-object/from16 v18, v2

    .line 174
    .line 175
    move-object/from16 v19, v3

    .line 176
    .line 177
    sget-object v2, Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;->a:Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;

    .line 178
    .line 179
    :goto_3
    if-eqz v2, :cond_6

    .line 180
    .line 181
    iget v1, v0, Lqer;->n:I

    .line 182
    .line 183
    iget v3, v0, Lqer;->o:I

    .line 184
    .line 185
    move/from16 v17, v1

    .line 186
    .line 187
    iget-boolean v1, v0, Lqer;->p:Z

    .line 188
    .line 189
    move/from16 v20, v1

    .line 190
    .line 191
    iget-boolean v1, v0, Lqer;->q:Z

    .line 192
    .line 193
    move/from16 v21, v1

    .line 194
    .line 195
    iget-boolean v1, v0, Lqer;->r:Z

    .line 196
    .line 197
    move/from16 v22, v1

    .line 198
    .line 199
    iget-object v1, v0, Lqer;->s:Ljava/util/Map;

    .line 200
    .line 201
    invoke-static {v1}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 202
    .line 203
    .line 204
    move-result-object v1

    .line 205
    move-object/from16 v23, v2

    .line 206
    .line 207
    const-string v2, "copyOf(...)"

    .line 208
    .line 209
    invoke-static {v1, v2}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 210
    .line 211
    .line 212
    iget v2, v0, Lqer;->t:I

    .line 213
    .line 214
    move-object/from16 v24, v1

    .line 215
    .line 216
    iget-boolean v1, v0, Lqer;->v:Z

    .line 217
    .line 218
    move/from16 v25, v1

    .line 219
    .line 220
    iget-object v1, v0, Lqer;->w:Ljava/lang/String;

    .line 221
    .line 222
    const/16 v26, 0x0

    .line 223
    .line 224
    if-eqz v1, :cond_5

    .line 225
    .line 226
    invoke-interface {v1}, Ljava/lang/CharSequence;->length()I

    .line 227
    .line 228
    .line 229
    move-result v1

    .line 230
    if-eqz v1, :cond_5

    .line 231
    .line 232
    iget-object v1, v0, Lqer;->w:Ljava/lang/String;

    .line 233
    .line 234
    invoke-static {v1}, Lskw;->h(Ljava/lang/String;)Lskw;

    .line 235
    .line 236
    .line 237
    move-result-object v26

    .line 238
    if-nez v26, :cond_5

    .line 239
    .line 240
    move/from16 v27, v2

    .line 241
    .line 242
    new-instance v2, Lsku;

    .line 243
    .line 244
    invoke-direct {v2}, Lsku;-><init>()V

    .line 245
    .line 246
    .line 247
    invoke-virtual {v2, v1}, Lsku;->b(Ljava/lang/String;)Lskw;

    .line 248
    .line 249
    .line 250
    move-result-object v26

    .line 251
    goto :goto_4

    .line 252
    :cond_5
    move/from16 v27, v2

    .line 253
    .line 254
    :goto_4
    iget-boolean v0, v0, Lqer;->x:Z

    .line 255
    .line 256
    move-object/from16 v1, p1

    .line 257
    .line 258
    move-object/from16 v2, v18

    .line 259
    .line 260
    move/from16 v18, v3

    .line 261
    .line 262
    move-object/from16 v3, v19

    .line 263
    .line 264
    move/from16 v19, v20

    .line 265
    .line 266
    move/from16 v20, v21

    .line 267
    .line 268
    move/from16 v21, v22

    .line 269
    .line 270
    move-object/from16 v22, v24

    .line 271
    .line 272
    move/from16 v24, v25

    .line 273
    .line 274
    move-object/from16 v25, v26

    .line 275
    .line 276
    move/from16 v26, v0

    .line 277
    .line 278
    move-object v0, v15

    .line 279
    move-object v15, v10

    .line 280
    move/from16 v10, v16

    .line 281
    .line 282
    move-object/from16 v16, v23

    .line 283
    .line 284
    move/from16 v23, v27

    .line 285
    .line 286
    invoke-direct/range {v0 .. v26}, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;Lskw;ILcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;Ljava/lang/String;ZZZIILjava/lang/String;ZLqel;Lcom/google/android/libraries/inputmethod/metadata/ProcessorsDef;IIZZZLwze;IZLskw;Z)V

    .line 287
    .line 288
    .line 289
    move-object v15, v0

    .line 290
    return-object v15

    .line 291
    :cond_6
    new-instance v0, Ljava/lang/IllegalStateException;

    .line 292
    .line 293
    const-string v1, "processorsBuilder.build() must not be null"

    .line 294
    .line 295
    invoke-direct {v0, v1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 296
    .line 297
    .line 298
    throw v0

    .line 299
    :cond_7
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 300
    .line 301
    const-string v1, "language is empty"

    .line 302
    .line 303
    invoke-direct {v0, v1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 304
    .line 305
    .line 306
    throw v0
.end method

.method public final c(Ljava/util/Map;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "processedConditions"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lqer;->s:Ljava/util/Map;

    .line 9
    .line 10
    invoke-interface {p0, p1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final synthetic d()Ljava/lang/Object;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e(Ltux;)V
    .locals 0

    .line 1
    invoke-virtual {p0, p1}, Lqer;->h(Ltux;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Ltux;->h(Ltuw;)V

    .line 5
    .line 6
    .line 7
    iget-object p1, p1, Ltux;->c:Ljava/util/Map;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lqer;->c(Ljava/util/Map;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final f(Landroid/content/Context;I)V
    .locals 3

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "context"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    :try_start_0
    iget-object v0, p0, Lqer;->B:Lysr;

    .line 9
    .line 10
    new-instance v1, Lqeq;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-direct {v1, p0, v2}, Lqeq;-><init>(Ljava/lang/Object;I)V

    .line 14
    .line 15
    .line 16
    invoke-static {p1, p2, v0, v1}, Ltux;->i(Landroid/content/Context;ILysr;Ltuw;)V
    :try_end_0
    .catch Lorg/xmlpull/v1/XmlPullParserException; {:try_start_0 .. :try_end_0} :catch_1
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 17
    .line 18
    .line 19
    return-void

    .line 20
    :catch_0
    move-exception p0

    .line 21
    new-instance p1, Lwsr;

    .line 22
    .line 23
    invoke-direct {p1, p0}, Lwsr;-><init>(Ljava/lang/Throwable;)V

    .line 24
    .line 25
    .line 26
    throw p1

    .line 27
    :catch_1
    move-exception p0

    .line 28
    new-instance p1, Lwsr;

    .line 29
    .line 30
    invoke-direct {p1, p0}, Lwsr;-><init>(Ljava/lang/Throwable;)V

    .line 31
    .line 32
    .line 33
    throw p1
.end method

.method public final g()V
    .locals 4

    .line 1
    const-string v0, "IME_STRING_ID"

    .line 2
    .line 3
    iput-object v0, p0, Lqer;->b:Ljava/lang/String;

    .line 4
    .line 5
    const-string v0, "com.google.android.libraries.inputmethod.ime.DummyIme"

    .line 6
    .line 7
    iput-object v0, p0, Lqer;->c:Ljava/lang/String;

    .line 8
    .line 9
    const-string v0, "und"

    .line 10
    .line 11
    iput-object v0, p0, Lqer;->d:Ljava/lang/String;

    .line 12
    .line 13
    const/4 v0, 0x0

    .line 14
    iput v0, p0, Lqer;->e:I

    .line 15
    .line 16
    iget-object v1, p0, Lqer;->a:Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 19
    .line 20
    .line 21
    const/4 v1, 0x0

    .line 22
    iput-object v1, p0, Lqer;->f:Ljava/lang/String;

    .line 23
    .line 24
    const/4 v2, 0x1

    .line 25
    iput-boolean v2, p0, Lqer;->g:Z

    .line 26
    .line 27
    iput-boolean v0, p0, Lqer;->h:Z

    .line 28
    .line 29
    iput-boolean v0, p0, Lqer;->i:Z

    .line 30
    .line 31
    iput v0, p0, Lqer;->j:I

    .line 32
    .line 33
    iput v0, p0, Lqer;->k:I

    .line 34
    .line 35
    iput-object v1, p0, Lqer;->l:Ljava/lang/String;

    .line 36
    .line 37
    iput-boolean v0, p0, Lqer;->m:Z

    .line 38
    .line 39
    const/16 v3, 0x1002

    .line 40
    .line 41
    iput v3, p0, Lqer;->n:I

    .line 42
    .line 43
    iput v0, p0, Lqer;->o:I

    .line 44
    .line 45
    iput-boolean v0, p0, Lqer;->p:Z

    .line 46
    .line 47
    iput-boolean v0, p0, Lqer;->q:Z

    .line 48
    .line 49
    iput-boolean v0, p0, Lqer;->r:Z

    .line 50
    .line 51
    iget-object v3, p0, Lqer;->s:Ljava/util/Map;

    .line 52
    .line 53
    invoke-interface {v3}, Ljava/util/Map;->clear()V

    .line 54
    .line 55
    .line 56
    iget-object v3, p0, Lqer;->y:Lqek;

    .line 57
    .line 58
    invoke-virtual {v3}, Lqek;->f()V

    .line 59
    .line 60
    .line 61
    iget-object v3, p0, Lqer;->z:Lqgo;

    .line 62
    .line 63
    iget-object v3, v3, Lqgo;->a:Ljava/util/List;

    .line 64
    .line 65
    invoke-interface {v3}, Ljava/util/List;->clear()V

    .line 66
    .line 67
    .line 68
    iget-object v3, p0, Lqer;->C:Lqfz;

    .line 69
    .line 70
    invoke-virtual {v3}, Lqfz;->f()V

    .line 71
    .line 72
    .line 73
    iput v0, p0, Lqer;->t:I

    .line 74
    .line 75
    iput-boolean v2, p0, Lqer;->v:Z

    .line 76
    .line 77
    iput-object v1, p0, Lqer;->w:Ljava/lang/String;

    .line 78
    .line 79
    iput-boolean v0, p0, Lqer;->x:Z

    .line 80
    .line 81
    return-void
.end method

.method public final h(Ltux;)V
    .locals 8

    .line 1
    invoke-virtual {p1}, Ltux;->a()Landroid/util/AttributeSet;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const-string v1, "getAttributeSet(...)"

    .line 6
    .line 7
    invoke-static {v0, v1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 8
    .line 9
    .line 10
    invoke-interface {v0}, Landroid/util/AttributeSet;->getAttributeCount()I

    .line 11
    .line 12
    .line 13
    move-result v1

    .line 14
    const/4 v2, 0x0

    .line 15
    move v3, v2

    .line 16
    :goto_0
    if-ge v3, v1, :cond_6

    .line 17
    .line 18
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeName(I)Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v4

    .line 22
    if-eqz v4, :cond_5

    .line 23
    .line 24
    invoke-virtual {v4}, Ljava/lang/String;->hashCode()I

    .line 25
    .line 26
    .line 27
    move-result v5

    .line 28
    const-string v6, "getAttributeValue(...)"

    .line 29
    .line 30
    const/4 v7, 0x1

    .line 31
    sparse-switch v5, :sswitch_data_0

    .line 32
    .line 33
    .line 34
    goto/16 :goto_4

    .line 35
    .line 36
    :sswitch_0
    const-string v5, "display_app_completions"

    .line 37
    .line 38
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 39
    .line 40
    .line 41
    move-result v5

    .line 42
    if-eqz v5, :cond_5

    .line 43
    .line 44
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 45
    .line 46
    .line 47
    move-result v4

    .line 48
    iput-boolean v4, p0, Lqer;->m:Z

    .line 49
    .line 50
    goto/16 :goto_3

    .line 51
    .line 52
    :sswitch_1
    const-string v5, "is_unicode"

    .line 53
    .line 54
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    move-result v5

    .line 58
    if-eqz v5, :cond_5

    .line 59
    .line 60
    invoke-interface {v0, v3, v7}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 61
    .line 62
    .line 63
    move-result v4

    .line 64
    iput-boolean v4, p0, Lqer;->v:Z

    .line 65
    .line 66
    goto/16 :goto_3

    .line 67
    .line 68
    :sswitch_2
    const-string v5, "localization_language"

    .line 69
    .line 70
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 71
    .line 72
    .line 73
    move-result v5

    .line 74
    if-eqz v5, :cond_5

    .line 75
    .line 76
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v4

    .line 80
    iput-object v4, p0, Lqer;->w:Ljava/lang/String;

    .line 81
    .line 82
    goto/16 :goto_3

    .line 83
    .line 84
    :sswitch_3
    const-string v5, "ascii_capable"

    .line 85
    .line 86
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 87
    .line 88
    .line 89
    move-result v5

    .line 90
    if-eqz v5, :cond_5

    .line 91
    .line 92
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 93
    .line 94
    .line 95
    move-result v4

    .line 96
    iput-boolean v4, p0, Lqer;->p:Z

    .line 97
    .line 98
    goto/16 :goto_3

    .line 99
    .line 100
    :sswitch_4
    const-string v5, "use_ascii_password_keyboard"

    .line 101
    .line 102
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 103
    .line 104
    .line 105
    move-result v5

    .line 106
    if-eqz v5, :cond_5

    .line 107
    .line 108
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 109
    .line 110
    .line 111
    move-result v4

    .line 112
    iput-boolean v4, p0, Lqer;->r:Z

    .line 113
    .line 114
    goto/16 :goto_3

    .line 115
    .line 116
    :sswitch_5
    const-string v5, "always_show_suggestions"

    .line 117
    .line 118
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 119
    .line 120
    .line 121
    move-result v5

    .line 122
    if-eqz v5, :cond_5

    .line 123
    .line 124
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 125
    .line 126
    .line 127
    move-result v4

    .line 128
    iput-boolean v4, p0, Lqer;->q:Z

    .line 129
    .line 130
    goto/16 :goto_3

    .line 131
    .line 132
    :sswitch_6
    const-string v5, "announce_auto_selected_candidate"

    .line 133
    .line 134
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 135
    .line 136
    .line 137
    move-result v5

    .line 138
    if-eqz v5, :cond_5

    .line 139
    .line 140
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 141
    .line 142
    .line 143
    move-result v4

    .line 144
    iput-boolean v4, p0, Lqer;->i:Z

    .line 145
    .line 146
    goto/16 :goto_3

    .line 147
    .line 148
    :sswitch_7
    const-string v5, "language_specific_settings"

    .line 149
    .line 150
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 151
    .line 152
    .line 153
    move-result v5

    .line 154
    if-eqz v5, :cond_5

    .line 155
    .line 156
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 157
    .line 158
    .line 159
    move-result v4

    .line 160
    iput v4, p0, Lqer;->o:I

    .line 161
    .line 162
    goto/16 :goto_3

    .line 163
    .line 164
    :sswitch_8
    const-string v5, "label"

    .line 165
    .line 166
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 167
    .line 168
    .line 169
    move-result v5

    .line 170
    if-eqz v5, :cond_5

    .line 171
    .line 172
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 173
    .line 174
    .line 175
    move-result v4

    .line 176
    iput v4, p0, Lqer;->e:I

    .line 177
    .line 178
    goto/16 :goto_3

    .line 179
    .line 180
    :sswitch_9
    const-string v5, "class"

    .line 181
    .line 182
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 183
    .line 184
    .line 185
    move-result v5

    .line 186
    if-eqz v5, :cond_5

    .line 187
    .line 188
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 189
    .line 190
    .line 191
    move-result-object v4

    .line 192
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 193
    .line 194
    .line 195
    iput-object v4, p0, Lqer;->c:Ljava/lang/String;

    .line 196
    .line 197
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 198
    .line 199
    .line 200
    move-result v4

    .line 201
    if-eqz v4, :cond_4

    .line 202
    .line 203
    const-string v4, "com.google.android.libraries.inputmethod.ime.DummyIme"

    .line 204
    .line 205
    iput-object v4, p0, Lqer;->c:Ljava/lang/String;

    .line 206
    .line 207
    goto/16 :goto_3

    .line 208
    .line 209
    :sswitch_a
    const-string v5, "string_id"

    .line 210
    .line 211
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 212
    .line 213
    .line 214
    move-result v5

    .line 215
    if-eqz v5, :cond_5

    .line 216
    .line 217
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 218
    .line 219
    .line 220
    move-result-object v4

    .line 221
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 222
    .line 223
    .line 224
    iput-object v4, p0, Lqer;->b:Ljava/lang/String;

    .line 225
    .line 226
    goto/16 :goto_3

    .line 227
    .line 228
    :sswitch_b
    const-string v5, "indicator_label"

    .line 229
    .line 230
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 231
    .line 232
    .line 233
    move-result v5

    .line 234
    if-eqz v5, :cond_5

    .line 235
    .line 236
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 237
    .line 238
    .line 239
    move-result-object v4

    .line 240
    iput-object v4, p0, Lqer;->l:Ljava/lang/String;

    .line 241
    .line 242
    goto/16 :goto_3

    .line 243
    .line 244
    :sswitch_c
    const-string v5, "supports_inline_suggestion"

    .line 245
    .line 246
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 247
    .line 248
    .line 249
    move-result v5

    .line 250
    if-eqz v5, :cond_5

    .line 251
    .line 252
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 253
    .line 254
    .line 255
    move-result v4

    .line 256
    iput-boolean v4, p0, Lqer;->x:Z

    .line 257
    .line 258
    goto/16 :goto_3

    .line 259
    .line 260
    :sswitch_d
    const-string v5, "status_icon"

    .line 261
    .line 262
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 263
    .line 264
    .line 265
    move-result v5

    .line 266
    if-eqz v5, :cond_5

    .line 267
    .line 268
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 269
    .line 270
    .line 271
    move-result v4

    .line 272
    iput v4, p0, Lqer;->j:I

    .line 273
    .line 274
    goto/16 :goto_3

    .line 275
    .line 276
    :sswitch_e
    const-string v5, "unacceptable_meta_keys"

    .line 277
    .line 278
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 279
    .line 280
    .line 281
    move-result v5

    .line 282
    if-eqz v5, :cond_5

    .line 283
    .line 284
    sget-object v4, Lqfa;->a:Lqez;

    .line 285
    .line 286
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 287
    .line 288
    .line 289
    move-result-object v4

    .line 290
    invoke-static {v4}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 291
    .line 292
    .line 293
    move-result v5

    .line 294
    if-eqz v5, :cond_0

    .line 295
    .line 296
    move v5, v2

    .line 297
    goto :goto_2

    .line 298
    :cond_0
    sget-object v5, Lqfa;->f:Lwsg;

    .line 299
    .line 300
    if-nez v4, :cond_1

    .line 301
    .line 302
    invoke-static {}, Lacyo;->g()V

    .line 303
    .line 304
    .line 305
    :cond_1
    sget-object v6, Ljava/util/Locale;->ROOT:Ljava/util/Locale;

    .line 306
    .line 307
    invoke-virtual {v4, v6}, Ljava/lang/String;->toUpperCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v4

    .line 311
    const-string v6, "toUpperCase(...)"

    .line 312
    .line 313
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 314
    .line 315
    .line 316
    invoke-virtual {v5, v4}, Lwsg;->j(Ljava/lang/CharSequence;)Ljava/lang/Iterable;

    .line 317
    .line 318
    .line 319
    move-result-object v4

    .line 320
    invoke-interface {v4}, Ljava/lang/Iterable;->iterator()Ljava/util/Iterator;

    .line 321
    .line 322
    .line 323
    move-result-object v4

    .line 324
    move v5, v2

    .line 325
    :goto_1
    invoke-interface {v4}, Ljava/util/Iterator;->hasNext()Z

    .line 326
    .line 327
    .line 328
    move-result v6

    .line 329
    if-eqz v6, :cond_3

    .line 330
    .line 331
    invoke-interface {v4}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v6

    .line 335
    const-string v7, "next(...)"

    .line 336
    .line 337
    invoke-static {v6, v7}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 338
    .line 339
    .line 340
    check-cast v6, Ljava/lang/String;

    .line 341
    .line 342
    sget-object v7, Lqfa;->g:Lbar;

    .line 343
    .line 344
    invoke-virtual {v7, v6}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 345
    .line 346
    .line 347
    move-result-object v6

    .line 348
    check-cast v6, Ljava/lang/Integer;

    .line 349
    .line 350
    if-eqz v6, :cond_2

    .line 351
    .line 352
    invoke-virtual {v6}, Ljava/lang/Integer;->intValue()I

    .line 353
    .line 354
    .line 355
    move-result v6

    .line 356
    or-int/2addr v5, v6

    .line 357
    :cond_2
    goto :goto_1

    .line 358
    :cond_3
    :goto_2
    iput v5, p0, Lqer;->n:I

    .line 359
    .line 360
    goto :goto_3

    .line 361
    :sswitch_f
    const-string v5, "indicator_icon"

    .line 362
    .line 363
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 364
    .line 365
    .line 366
    move-result v5

    .line 367
    if-eqz v5, :cond_5

    .line 368
    .line 369
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeResourceValue(II)I

    .line 370
    .line 371
    .line 372
    move-result v4

    .line 373
    iput v4, p0, Lqer;->k:I

    .line 374
    .line 375
    goto :goto_3

    .line 376
    :sswitch_10
    const-string v5, "keyevent_interpreter"

    .line 377
    .line 378
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 379
    .line 380
    .line 381
    move-result v5

    .line 382
    if-eqz v5, :cond_5

    .line 383
    .line 384
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 385
    .line 386
    .line 387
    move-result-object v4

    .line 388
    iput-object v4, p0, Lqer;->f:Ljava/lang/String;

    .line 389
    .line 390
    goto :goto_3

    .line 391
    :sswitch_11
    const-string v5, "language"

    .line 392
    .line 393
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 394
    .line 395
    .line 396
    move-result v5

    .line 397
    if-eqz v5, :cond_5

    .line 398
    .line 399
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 400
    .line 401
    .line 402
    move-result-object v4

    .line 403
    invoke-static {v4, v6}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 404
    .line 405
    .line 406
    iput-object v4, p0, Lqer;->d:Ljava/lang/String;

    .line 407
    .line 408
    goto :goto_3

    .line 409
    :sswitch_12
    const-string v5, "auto_capital"

    .line 410
    .line 411
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 412
    .line 413
    .line 414
    move-result v5

    .line 415
    if-eqz v5, :cond_5

    .line 416
    .line 417
    invoke-interface {v0, v3, v2}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 418
    .line 419
    .line 420
    move-result v4

    .line 421
    iput-boolean v4, p0, Lqer;->h:Z

    .line 422
    .line 423
    goto :goto_3

    .line 424
    :sswitch_13
    const-string v5, "inline_composing"

    .line 425
    .line 426
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 427
    .line 428
    .line 429
    move-result v5

    .line 430
    if-eqz v5, :cond_5

    .line 431
    .line 432
    invoke-interface {v0, v3, v7}, Landroid/util/AttributeSet;->getAttributeBooleanValue(IZ)Z

    .line 433
    .line 434
    .line 435
    move-result v4

    .line 436
    iput-boolean v4, p0, Lqer;->g:Z

    .line 437
    .line 438
    goto :goto_3

    .line 439
    :sswitch_14
    const-string v5, "language_tag"

    .line 440
    .line 441
    invoke-virtual {v4, v5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 442
    .line 443
    .line 444
    move-result v5

    .line 445
    if-eqz v5, :cond_5

    .line 446
    .line 447
    invoke-interface {v0, v3}, Landroid/util/AttributeSet;->getAttributeValue(I)Ljava/lang/String;

    .line 448
    .line 449
    .line 450
    :cond_4
    :goto_3
    add-int/lit8 v3, v3, 0x1

    .line 451
    .line 452
    goto/16 :goto_0

    .line 453
    .line 454
    :cond_5
    :goto_4
    new-array p0, v2, [Ljava/lang/Object;

    .line 455
    .line 456
    const-string v0, "Unexpected attribute: "

    .line 457
    .line 458
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 459
    .line 460
    .line 461
    move-result-object v1

    .line 462
    invoke-virtual {v0, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 463
    .line 464
    .line 465
    move-result-object v0

    .line 466
    invoke-virtual {p1, v0, p0}, Ltux;->f(Ljava/lang/String;[Ljava/lang/Object;)Lorg/xmlpull/v1/XmlPullParserException;

    .line 467
    .line 468
    .line 469
    move-result-object p0

    .line 470
    throw p0

    .line 471
    :cond_6
    return-void

    .line 472
    nop

    .line 473
    :sswitch_data_0
    .sparse-switch
        -0x7ca9e9cd -> :sswitch_14
        -0x61339c57 -> :sswitch_13
        -0x60bcd928 -> :sswitch_12
        -0x602d6ca8 -> :sswitch_11
        -0x5e75042a -> :sswitch_10
        -0x5c645757 -> :sswitch_f
        -0x4766fd96 -> :sswitch_e
        -0x3523b35a -> :sswitch_d
        -0x3348a191 -> :sswitch_c
        -0x2ffd673c -> :sswitch_b
        -0xb4833f7 -> :sswitch_a
        0x5a5a978 -> :sswitch_9
        0x61f7ef4 -> :sswitch_8
        0xc3f9369 -> :sswitch_7
        0xd983f99 -> :sswitch_6
        0x127a6cdd -> :sswitch_5
        0x1464d4e5 -> :sswitch_4
        0x188b513e -> :sswitch_3
        0x1f215a3e -> :sswitch_2
        0x485164c8 -> :sswitch_1
        0x65b9f17c -> :sswitch_0
    .end sparse-switch
.end method

.method public final i(Ljava/lang/String;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "className"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput-object p1, p0, Lqer;->c:Ljava/lang/String;

    .line 9
    .line 10
    return-void
.end method

.method public final j(Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "def"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lqer;->a:Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-virtual {p0}, Ljava/util/ArrayList;->clear()V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final k(Ljava/lang/String;)V
    .locals 0

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string p1, "und"

    .line 4
    .line 5
    :cond_0
    iput-object p1, p0, Lqer;->d:Ljava/lang/String;

    .line 6
    .line 7
    return-void
.end method

.method public final l(Ljava/lang/String;)V
    .locals 1

    .line 1
    if-nez p1, :cond_0

    .line 2
    .line 3
    const-string v0, "id"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    iput-object p1, p0, Lqer;->b:Ljava/lang/String;

    .line 9
    .line 10
    return-void
.end method

.method public final bridge synthetic t(Ltux;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method
