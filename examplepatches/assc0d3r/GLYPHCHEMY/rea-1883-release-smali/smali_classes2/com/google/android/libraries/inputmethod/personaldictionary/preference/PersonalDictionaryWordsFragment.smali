.class public Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;
.super Lac;
.source "PG"

# interfaces
.implements Lnco;


# static fields
.field private static final b:Lxhg;


# instance fields
.field final a:Lcdr;

.field private ai:Lskw;

.field private final aj:Ljava/util/concurrent/Executor;

.field private final ak:Lrni;

.field private c:Lqug;

.field private d:Lqtt;

.field private e:Landroid/support/v7/widget/RecyclerView;

.field private f:Landroid/widget/TextView;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->b:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lac;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    invoke-virtual {v0}, Lnqa;->d()Lycf;

    .line 9
    .line 10
    .line 11
    move-result-object v0

    .line 12
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->aj:Ljava/util/concurrent/Executor;

    .line 13
    .line 14
    new-instance v0, Lrni;

    .line 15
    .line 16
    const/4 v1, 0x1

    .line 17
    invoke-direct {v0, p0, v1}, Lrni;-><init>(Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;I)V

    .line 18
    .line 19
    .line 20
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ak:Lrni;

    .line 21
    .line 22
    new-instance v0, Lcdr;

    .line 23
    .line 24
    invoke-direct {v0}, Lcdo;-><init>()V

    .line 25
    .line 26
    .line 27
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->a:Lcdr;

    .line 28
    .line 29
    return-void
.end method

.method private final n()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->e:Landroid/support/v7/widget/RecyclerView;

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->f:Landroid/widget/TextView;

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-virtual {v0}, Lqug;->gJ()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->e:Landroid/support/v7/widget/RecyclerView;

    .line 18
    .line 19
    const/4 v2, 0x0

    .line 20
    if-nez v0, :cond_0

    .line 21
    .line 22
    const/4 v0, 0x4

    .line 23
    invoke-virtual {v1, v0}, Landroid/support/v7/widget/RecyclerView;->setVisibility(I)V

    .line 24
    .line 25
    .line 26
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->f:Landroid/widget/TextView;

    .line 27
    .line 28
    invoke-virtual {p0, v2}, Landroid/widget/TextView;->setVisibility(I)V

    .line 29
    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_0
    invoke-virtual {v1, v2}, Landroid/support/v7/widget/RecyclerView;->setVisibility(I)V

    .line 33
    .line 34
    .line 35
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->f:Landroid/widget/TextView;

    .line 36
    .line 37
    const/16 v0, 0x8

    .line 38
    .line 39
    invoke-virtual {p0, v0}, Landroid/widget/TextView;->setVisibility(I)V

    .line 40
    .line 41
    .line 42
    :cond_1
    :goto_0
    return-void
.end method


# virtual methods
.method public final J(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;
    .locals 2

    .line 1
    invoke-super {p0, p1, p2, p3}, Lac;->J(Landroid/view/LayoutInflater;Landroid/view/ViewGroup;Landroid/os/Bundle;)Landroid/view/View;

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lac;->E()Laf;

    .line 5
    .line 6
    .line 7
    move-result-object p3

    .line 8
    const v0, 0x7f0e0605

    .line 9
    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-virtual {p1, v0, p2, v1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p1

    .line 16
    const p2, 0x7f0b0634

    .line 17
    .line 18
    .line 19
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    check-cast p2, Landroid/support/v7/widget/RecyclerView;

    .line 24
    .line 25
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->e:Landroid/support/v7/widget/RecyclerView;

    .line 26
    .line 27
    new-instance v0, Landroid/support/v7/widget/LinearLayoutManager;

    .line 28
    .line 29
    const/4 v1, 0x1

    .line 30
    invoke-direct {v0, v1}, Landroid/support/v7/widget/LinearLayoutManager;-><init>(I)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {p2, v0}, Landroid/support/v7/widget/RecyclerView;->ai(Lkd;)V

    .line 34
    .line 35
    .line 36
    const p2, 0x7f0b2a03

    .line 37
    .line 38
    .line 39
    invoke-virtual {p1, p2}, Landroid/view/View;->findViewById(I)Landroid/view/View;

    .line 40
    .line 41
    .line 42
    move-result-object p2

    .line 43
    check-cast p2, Landroid/widget/TextView;

    .line 44
    .line 45
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->f:Landroid/widget/TextView;

    .line 46
    .line 47
    const v0, 0x7f140882

    .line 48
    .line 49
    .line 50
    invoke-virtual {p2, v0}, Landroid/widget/TextView;->setText(I)V

    .line 51
    .line 52
    .line 53
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->e:Landroid/support/v7/widget/RecyclerView;

    .line 54
    .line 55
    new-instance v0, Lim;

    .line 56
    .line 57
    invoke-direct {v0, p3}, Lim;-><init>(Landroid/content/Context;)V

    .line 58
    .line 59
    .line 60
    invoke-virtual {p2, v0}, Landroid/support/v7/widget/RecyclerView;->aG(Ljz;)V

    .line 61
    .line 62
    .line 63
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 64
    .line 65
    if-nez p2, :cond_0

    .line 66
    .line 67
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 68
    .line 69
    .line 70
    move-result-object p2

    .line 71
    sget v0, Lqtt;->c:I

    .line 72
    .line 73
    new-instance v0, Lqtw;

    .line 74
    .line 75
    invoke-direct {v0, p2}, Lqtw;-><init>(Landroid/content/Context;)V

    .line 76
    .line 77
    .line 78
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 79
    .line 80
    :cond_0
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 81
    .line 82
    if-nez p2, :cond_1

    .line 83
    .line 84
    new-instance p2, Lqug;

    .line 85
    .line 86
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 87
    .line 88
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 89
    .line 90
    invoke-virtual {v0, v1}, Lqtt;->d(Lskw;)Lqtr;

    .line 91
    .line 92
    .line 93
    move-result-object v0

    .line 94
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 95
    .line 96
    invoke-static {p3, v1}, Lqtm;->a(Landroid/content/Context;Lskw;)Lqtl;

    .line 97
    .line 98
    .line 99
    move-result-object v1

    .line 100
    invoke-direct {p2, v0, v1, p0}, Lqug;-><init>(Lqtr;Lqtl;Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;)V

    .line 101
    .line 102
    .line 103
    iput-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 104
    .line 105
    :cond_1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->e:Landroid/support/v7/widget/RecyclerView;

    .line 106
    .line 107
    invoke-virtual {v0, p2}, Landroid/support/v7/widget/RecyclerView;->af(Ljx;)V

    .line 108
    .line 109
    .line 110
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->n()V

    .line 111
    .line 112
    .line 113
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->e:Landroid/support/v7/widget/RecyclerView;

    .line 114
    .line 115
    const/16 p2, 0x207

    .line 116
    .line 117
    invoke-static {p0, p3, p2}, Lrfl;->y(Landroid/view/ViewGroup;Landroid/app/Activity;I)V

    .line 118
    .line 119
    .line 120
    return-object p1
.end method

.method public final X(IILandroid/content/Intent;)V
    .locals 7

    .line 1
    invoke-super {p0, p1, p2, p3}, Lac;->X(IILandroid/content/Intent;)V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    if-ne p2, v0, :cond_5

    .line 6
    .line 7
    if-eqz p3, :cond_5

    .line 8
    .line 9
    const/4 p2, 0x2

    .line 10
    const/4 v0, 0x1

    .line 11
    if-ne p1, v0, :cond_0

    .line 12
    .line 13
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 14
    .line 15
    if-eqz p1, :cond_5

    .line 16
    .line 17
    iget-object p1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 18
    .line 19
    if-eqz p1, :cond_5

    .line 20
    .line 21
    const-string p1, "EXTRA_KEY_UPDATE_TYPE"

    .line 22
    .line 23
    const/4 v1, 0x0

    .line 24
    invoke-virtual {p3, p1, v1}, Landroid/content/Intent;->getIntExtra(Ljava/lang/String;I)I

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    invoke-static {p1}, Lxto;->b(I)Lxto;

    .line 29
    .line 30
    .line 31
    move-result-object p1

    .line 32
    const/4 p3, 0x4

    .line 33
    new-array p3, p3, [Ljava/lang/Object;

    .line 34
    .line 35
    aput-object p1, p3, v1

    .line 36
    .line 37
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->n()V

    .line 38
    .line 39
    .line 40
    invoke-static {}, Lqht;->b()Lqhw;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    sget-object v1, Lque;->b:Lque;

    .line 45
    .line 46
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 47
    .line 48
    iget-object v3, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 49
    .line 50
    invoke-virtual {v3}, Lqug;->z()I

    .line 51
    .line 52
    .line 53
    move-result v3

    .line 54
    invoke-static {v3}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 55
    .line 56
    .line 57
    move-result-object v3

    .line 58
    aput-object v3, p3, p2

    .line 59
    .line 60
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 61
    .line 62
    invoke-virtual {p0}, Lqug;->y()I

    .line 63
    .line 64
    .line 65
    move-result p0

    .line 66
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    aput-object v2, p3, v0

    .line 71
    .line 72
    const/4 p2, 0x3

    .line 73
    aput-object p0, p3, p2

    .line 74
    .line 75
    invoke-interface {p1, v1, p3}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 76
    .line 77
    .line 78
    return-void

    .line 79
    :cond_0
    if-ne p1, p2, :cond_5

    .line 80
    .line 81
    invoke-virtual {p3}, Landroid/content/Intent;->getData()Landroid/net/Uri;

    .line 82
    .line 83
    .line 84
    move-result-object p1

    .line 85
    if-eqz p1, :cond_5

    .line 86
    .line 87
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 88
    .line 89
    const-string p3, "readDictionary"

    .line 90
    .line 91
    const-string v0, "com/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment"

    .line 92
    .line 93
    const-string v5, "PersonalDictionaryWordsFragment.java"

    .line 94
    .line 95
    if-eqz p2, :cond_4

    .line 96
    .line 97
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 98
    .line 99
    if-eqz p2, :cond_4

    .line 100
    .line 101
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 102
    .line 103
    .line 104
    move-result-object p2

    .line 105
    invoke-virtual {p2}, Landroid/content/Context;->getContentResolver()Landroid/content/ContentResolver;

    .line 106
    .line 107
    .line 108
    move-result-object v1

    .line 109
    invoke-virtual {v1, p1}, Landroid/content/ContentResolver;->getType(Landroid/net/Uri;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    if-nez v1, :cond_3

    .line 114
    .line 115
    invoke-virtual {p1}, Landroid/net/Uri;->getPath()Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object v1

    .line 119
    invoke-static {v1}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    sget-object v2, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 124
    .line 125
    invoke-virtual {v1, v2}, Ljava/lang/String;->toLowerCase(Ljava/util/Locale;)Ljava/lang/String;

    .line 126
    .line 127
    .line 128
    move-result-object v1

    .line 129
    const-string v2, ".zip"

    .line 130
    .line 131
    invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    if-eqz v2, :cond_1

    .line 136
    .line 137
    const-string v1, "application/zip"

    .line 138
    .line 139
    goto :goto_0

    .line 140
    :cond_1
    const-string v2, ".txt"

    .line 141
    .line 142
    invoke-virtual {v1, v2}, Ljava/lang/String;->endsWith(Ljava/lang/String;)Z

    .line 143
    .line 144
    .line 145
    move-result v1

    .line 146
    if-eqz v1, :cond_2

    .line 147
    .line 148
    const-string v1, "text/plain"

    .line 149
    .line 150
    goto :goto_0

    .line 151
    :cond_2
    sget-object p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->b:Lxhg;

    .line 152
    .line 153
    sget-object p1, Lood;->a:Lood;

    .line 154
    .line 155
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    const/16 p1, 0x183

    .line 160
    .line 161
    invoke-interface {p0, v0, p3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 162
    .line 163
    .line 164
    move-result-object p0

    .line 165
    check-cast p0, Lxhd;

    .line 166
    .line 167
    const-string p1, "Getting mimeType from uri failed"

    .line 168
    .line 169
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    goto :goto_1

    .line 173
    :cond_3
    :goto_0
    :try_start_0
    invoke-static {p2, p1}, Lvht;->a(Landroid/content/Context;Landroid/net/Uri;)Ljava/io/InputStream;

    .line 174
    .line 175
    .line 176
    move-result-object p1
    :try_end_0
    .catch Ljava/io/IOException; {:try_start_0 .. :try_end_0} :catch_0

    .line 177
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->aj:Ljava/util/concurrent/Executor;

    .line 178
    .line 179
    new-instance p3, Lqum;

    .line 180
    .line 181
    new-instance v0, Lqud;

    .line 182
    .line 183
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 184
    .line 185
    invoke-direct {v0, v2}, Lqud;-><init>(Lqtt;)V

    .line 186
    .line 187
    .line 188
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->a:Lcdr;

    .line 189
    .line 190
    invoke-direct {p3, v0, p1, v1, p0}, Lqum;-><init>(Lqud;Ljava/io/InputStream;Ljava/lang/String;Lcdr;)V

    .line 191
    .line 192
    .line 193
    invoke-interface {p2, p3}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 194
    .line 195
    .line 196
    goto :goto_1

    .line 197
    :catch_0
    move-exception v0

    .line 198
    move-object v6, v0

    .line 199
    sget-object p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->b:Lxhg;

    .line 200
    .line 201
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 202
    .line 203
    .line 204
    move-result-object v1

    .line 205
    const-string v3, "readDictionary"

    .line 206
    .line 207
    const/16 v4, 0x18c

    .line 208
    .line 209
    const-string v2, "com/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment"

    .line 210
    .line 211
    invoke-static/range {v1 .. v6}, Ldkc;->g(Lxhu;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 212
    .line 213
    .line 214
    goto :goto_1

    .line 215
    :cond_4
    sget-object p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->b:Lxhg;

    .line 216
    .line 217
    sget-object p1, Lood;->a:Lood;

    .line 218
    .line 219
    invoke-virtual {p0, p1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 220
    .line 221
    .line 222
    move-result-object p0

    .line 223
    const/16 p1, 0x175

    .line 224
    .line 225
    invoke-interface {p0, v0, p3, p1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 226
    .line 227
    .line 228
    move-result-object p0

    .line 229
    check-cast p0, Lxhd;

    .line 230
    .line 231
    const-string p1, "Import failed. PersonalDictionaryWordsFragment is invalid state."

    .line 232
    .line 233
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 234
    .line 235
    .line 236
    :cond_5
    :goto_1
    return-void
.end method

.method public final Y(Landroid/view/Menu;Landroid/view/MenuInflater;)V
    .locals 1

    .line 1
    invoke-interface {p1}, Landroid/view/Menu;->clear()V

    .line 2
    .line 3
    .line 4
    const v0, 0x7f100004

    .line 5
    .line 6
    .line 7
    invoke-virtual {p2, v0, p1}, Landroid/view/MenuInflater;->inflate(ILandroid/view/Menu;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    invoke-static {p0, p1}, Lslw;->w(Landroid/content/Context;Landroid/view/Menu;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final Z()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, v0, Lqug;->a:Lqtr;

    .line 6
    .line 7
    invoke-virtual {v0}, Lqtr;->close()V

    .line 8
    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 11
    .line 12
    iget-object v0, v0, Lqug;->d:Lqtl;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Lqtk;->close()V

    .line 17
    .line 18
    .line 19
    :cond_0
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 20
    .line 21
    if-eqz v0, :cond_1

    .line 22
    .line 23
    invoke-virtual {v0}, Lqtt;->close()V

    .line 24
    .line 25
    .line 26
    :cond_1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ak:Lrni;

    .line 27
    .line 28
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 29
    .line 30
    .line 31
    move-result-object v1

    .line 32
    const-class v2, Lqun;

    .line 33
    .line 34
    invoke-virtual {v1, v0, v2}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-static {v0}, Lqtx;->c(Landroid/content/Context;)V

    .line 42
    .line 43
    .line 44
    invoke-super {p0}, Lac;->Z()V

    .line 45
    .line 46
    .line 47
    return-void
.end method

.method public final a()V
    .locals 4

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->d:Lqtt;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 6
    .line 7
    if-eqz v1, :cond_1

    .line 8
    .line 9
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 10
    .line 11
    invoke-virtual {v0, v1}, Lqtt;->d(Lskw;)Lqtr;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 20
    .line 21
    invoke-static {v1, v2}, Lqtm;->a(Landroid/content/Context;Lskw;)Lqtl;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->c:Lqug;

    .line 26
    .line 27
    iget-object v3, v2, Lqug;->a:Lqtr;

    .line 28
    .line 29
    invoke-virtual {v3}, Lqtr;->close()V

    .line 30
    .line 31
    .line 32
    iput-object v0, v2, Lqug;->a:Lqtr;

    .line 33
    .line 34
    iget-object v0, v2, Lqug;->d:Lqtl;

    .line 35
    .line 36
    if-eqz v0, :cond_0

    .line 37
    .line 38
    invoke-virtual {v0}, Lqtl;->close()V

    .line 39
    .line 40
    .line 41
    :cond_0
    iput-object v1, v2, Lqug;->d:Lqtl;

    .line 42
    .line 43
    invoke-virtual {v2}, Ljx;->gO()V

    .line 44
    .line 45
    .line 46
    invoke-direct {p0}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->n()V

    .line 47
    .line 48
    .line 49
    :cond_1
    return-void
.end method

.method public final aH()Ljava/lang/CharSequence;
    .locals 2

    .line 1
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {v1}, Lpiq;->F(Landroid/content/Context;)Lpiq;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 14
    .line 15
    invoke-static {v0, v1, p0}, Lqto;->b(Landroid/content/Context;Lphq;Lskw;)Ljava/lang/CharSequence;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final ab()V
    .locals 0

    .line 1
    invoke-super {p0}, Lac;->ab()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->a()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final at(Landroid/view/MenuItem;)Z
    .locals 10

    .line 1
    invoke-interface {p1}, Landroid/view/MenuItem;->getItemId()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, 0x7f0b00c5

    .line 6
    .line 7
    .line 8
    const/4 v2, 0x1

    .line 9
    if-ne v0, v1, :cond_0

    .line 10
    .line 11
    new-instance p1, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/GboardPersonalDictionaryWordEditFragment;

    .line 12
    .line 13
    invoke-direct {p1}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/GboardPersonalDictionaryWordEditFragment;-><init>()V

    .line 14
    .line 15
    .line 16
    new-instance v3, Lqtn;

    .line 17
    .line 18
    iget-object v8, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 19
    .line 20
    const-string v6, ""

    .line 21
    .line 22
    const-string v7, ""

    .line 23
    .line 24
    const-wide/16 v4, -0x1

    .line 25
    .line 26
    const-string v9, ""

    .line 27
    .line 28
    invoke-direct/range {v3 .. v9}, Lqtn;-><init>(JLjava/lang/String;Ljava/lang/String;Lskw;Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    invoke-virtual {p0, p1, v3}, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->m(Lac;Lqtn;)V

    .line 32
    .line 33
    .line 34
    goto :goto_0

    .line 35
    :cond_0
    invoke-interface {p1}, Landroid/view/MenuItem;->getItemId()I

    .line 36
    .line 37
    .line 38
    move-result v0

    .line 39
    const v1, 0x7f0b00d3

    .line 40
    .line 41
    .line 42
    const/4 v3, 0x0

    .line 43
    if-ne v0, v1, :cond_1

    .line 44
    .line 45
    invoke-virtual {p0}, Lac;->x()Landroid/content/Context;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object p1

    .line 53
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->aj:Ljava/util/concurrent/Executor;

    .line 54
    .line 55
    new-instance v1, Lqul;

    .line 56
    .line 57
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 58
    .line 59
    invoke-direct {v1, p1, p0, v3}, Lqul;-><init>(Landroid/content/Context;Lskw;I)V

    .line 60
    .line 61
    .line 62
    invoke-interface {v0, v1}, Ljava/util/concurrent/Executor;->execute(Ljava/lang/Runnable;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_1
    invoke-interface {p1}, Landroid/view/MenuItem;->getItemId()I

    .line 67
    .line 68
    .line 69
    move-result p1

    .line 70
    const v0, 0x7f0b00d6

    .line 71
    .line 72
    .line 73
    if-ne p1, v0, :cond_2

    .line 74
    .line 75
    new-instance p1, Landroid/content/Intent;

    .line 76
    .line 77
    const-string v0, "android.intent.action.OPEN_DOCUMENT"

    .line 78
    .line 79
    invoke-direct {p1, v0}, Landroid/content/Intent;-><init>(Ljava/lang/String;)V

    .line 80
    .line 81
    .line 82
    const-string v0, "*/*"

    .line 83
    .line 84
    invoke-virtual {p1, v0}, Landroid/content/Intent;->setType(Ljava/lang/String;)Landroid/content/Intent;

    .line 85
    .line 86
    .line 87
    const-string v0, "text/plain"

    .line 88
    .line 89
    const-string v1, "application/zip"

    .line 90
    .line 91
    filled-new-array {v0, v1}, [Ljava/lang/String;

    .line 92
    .line 93
    .line 94
    move-result-object v0

    .line 95
    const-string v1, "android.intent.extra.MIME_TYPES"

    .line 96
    .line 97
    invoke-virtual {p1, v1, v0}, Landroid/content/Intent;->putExtra(Ljava/lang/String;[Ljava/lang/String;)Landroid/content/Intent;

    .line 98
    .line 99
    .line 100
    const/4 v0, 0x2

    .line 101
    const/4 v1, 0x0

    .line 102
    invoke-virtual {p0, p1, v0, v1}, Lac;->ao(Landroid/content/Intent;ILandroid/os/Bundle;)V

    .line 103
    .line 104
    .line 105
    goto :goto_0

    .line 106
    :cond_2
    move v2, v3

    .line 107
    :goto_0
    return v2
.end method

.method public final e(Landroid/os/Bundle;)V
    .locals 3

    .line 1
    invoke-super {p0, p1}, Lac;->e(Landroid/os/Bundle;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lac;->z()Landroid/os/Bundle;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    const-string v0, "ARG_KEY_LANGUAGE_TAG"

    .line 9
    .line 10
    invoke-virtual {p1, v0}, Landroid/os/Bundle;->getParcelable(Ljava/lang/String;)Landroid/os/Parcelable;

    .line 11
    .line 12
    .line 13
    move-result-object p1

    .line 14
    check-cast p1, Lskw;

    .line 15
    .line 16
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ai:Lskw;

    .line 17
    .line 18
    invoke-virtual {p0}, Lac;->aw()V

    .line 19
    .line 20
    .line 21
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->ak:Lrni;

    .line 26
    .line 27
    const-class v1, Lqun;

    .line 28
    .line 29
    sget-object v2, Lnqi;->b:Lnqi;

    .line 30
    .line 31
    invoke-virtual {p1, v0, v1, v2}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 32
    .line 33
    .line 34
    new-instance p1, Laui;

    .line 35
    .line 36
    const/4 v0, 0x3

    .line 37
    invoke-direct {p1, p0, v0}, Laui;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/personaldictionary/preference/PersonalDictionaryWordsFragment;->a:Lcdr;

    .line 41
    .line 42
    invoke-virtual {v0, p0, p1}, Lcdo;->f(Lcdh;Lcds;)V

    .line 43
    .line 44
    .line 45
    return-void
.end method

.method public final m(Lac;Lqtn;)V
    .locals 1

    .line 1
    new-instance v0, Landroid/os/Bundle;

    .line 2
    .line 3
    invoke-direct {v0}, Landroid/os/Bundle;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p2, v0}, Lqtn;->a(Landroid/os/Bundle;)V

    .line 7
    .line 8
    .line 9
    invoke-virtual {p1, v0}, Lac;->ag(Landroid/os/Bundle;)V

    .line 10
    .line 11
    .line 12
    const/4 p2, 0x1

    .line 13
    invoke-virtual {p1, p0, p2}, Lac;->am(Lac;I)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p0}, Lac;->E()Laf;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lrad;

    .line 21
    .line 22
    invoke-virtual {p0, p1}, Lnex;->I(Lac;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method
