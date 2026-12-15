.class public Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;
.super Lwjg;
.source "PG"


# static fields
.field public static final a:Lomh;

.field public static final b:Lfcz;

.field private static final d:Lxhg;


# instance fields
.field public c:Lwze;

.field private final e:Lwyx;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->d:Lxhg;

    .line 8
    .line 9
    const-string v0, "enable_settings_search"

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
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->a:Lomh;

    .line 17
    .line 18
    new-instance v0, Lfcz;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 21
    .line 22
    .line 23
    sput-object v0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->b:Lfcz;

    .line 24
    .line 25
    return-void
.end method

.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Lwjg;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;

    .line 5
    .line 6
    invoke-direct {v0}, Lcom/google/android/apps/inputmethod/latin/preference/SettingsActivity;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Lcom/google/android/apps/inputmethod/latin/spelling/LatinSpellCheckerSettingsActivity;

    .line 10
    .line 11
    invoke-direct {v1}, Lcom/google/android/apps/inputmethod/latin/spelling/LatinSpellCheckerSettingsActivity;-><init>()V

    .line 12
    .line 13
    .line 14
    invoke-static {v0, v1}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->e:Lwyx;

    .line 19
    .line 20
    return-void
.end method

.method public static a(Landroidx/preference/Preference;)Z
    .locals 2

    .line 1
    invoke-virtual {p0}, Landroidx/preference/Preference;->ab()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-object p0, p0, Landroidx/preference/Preference;->u:Landroid/os/Bundle;

    .line 9
    .line 10
    if-eqz p0, :cond_0

    .line 11
    .line 12
    const-string v0, "NON_INDEXABLE"

    .line 13
    .line 14
    invoke-virtual {p0, v0}, Landroid/os/Bundle;->containsKey(Ljava/lang/String;)Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    if-nez p0, :cond_1

    .line 19
    .line 20
    :cond_0
    const/4 v1, 0x1

    .line 21
    :cond_1
    return v1
.end method


# virtual methods
.method public final b()Landroid/database/Cursor;
    .locals 13

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v2

    .line 5
    new-instance v6, Landroid/database/MatrixCursor;

    .line 6
    .line 7
    sget-object v0, Lwjf;->c:[Ljava/lang/String;

    .line 8
    .line 9
    invoke-direct {v6, v0}, Landroid/database/MatrixCursor;-><init>([Ljava/lang/String;)V

    .line 10
    .line 11
    .line 12
    sget-object v0, Lnfk;->b:Lnfj;

    .line 13
    .line 14
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    const-string v3, "SettingsSearchIndexablesProvider.java"

    .line 19
    .line 20
    const-string v4, "com/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider"

    .line 21
    .line 22
    const/4 v7, 0x0

    .line 23
    const/4 v5, 0x0

    .line 24
    const/4 v8, 0x1

    .line 25
    if-nez v1, :cond_0

    .line 26
    .line 27
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 32
    .line 33
    .line 34
    move-result-wide v9

    .line 35
    new-instance v1, Ljava/util/concurrent/CountDownLatch;

    .line 36
    .line 37
    invoke-direct {v1, v8}, Ljava/util/concurrent/CountDownLatch;-><init>(I)V

    .line 38
    .line 39
    .line 40
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    new-instance v11, Lfcw;

    .line 44
    .line 45
    invoke-direct {v11, v1, v5}, Lfcw;-><init>(Ljava/lang/Object;I)V

    .line 46
    .line 47
    .line 48
    invoke-static {v11, v7, v0}, Lqpg;->c(Ljava/lang/Runnable;Ljava/lang/Runnable;Lqpc;)Lqpd;

    .line 49
    .line 50
    .line 51
    move-result-object v11

    .line 52
    sget-object v0, Lyav;->a:Lyav;

    .line 53
    .line 54
    invoke-virtual {v11, v0}, Lqpd;->e(Ljava/util/concurrent/Executor;)V

    .line 55
    .line 56
    .line 57
    :try_start_0
    invoke-virtual {v1}, Ljava/util/concurrent/CountDownLatch;->await()V
    :try_end_0
    .catch Ljava/lang/InterruptedException; {:try_start_0 .. :try_end_0} :catch_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 58
    .line 59
    .line 60
    invoke-virtual {v11}, Lqpd;->g()V

    .line 61
    .line 62
    .line 63
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->d:Lxhg;

    .line 64
    .line 65
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 66
    .line 67
    .line 68
    move-result-object v0

    .line 69
    check-cast v0, Lxhd;

    .line 70
    .line 71
    const-string v1, "waitAppUserUnlocked"

    .line 72
    .line 73
    const/16 v11, 0x163

    .line 74
    .line 75
    invoke-interface {v0, v4, v1, v11, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 76
    .line 77
    .line 78
    move-result-object v0

    .line 79
    check-cast v0, Lxhd;

    .line 80
    .line 81
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    invoke-virtual {v1}, Lj$/time/Instant;->toEpochMilli()J

    .line 86
    .line 87
    .line 88
    move-result-wide v11

    .line 89
    sub-long/2addr v11, v9

    .line 90
    const-string v1, "wait %s ms for App user unlocked"

    .line 91
    .line 92
    invoke-interface {v0, v1, v11, v12}, Lxhd;->v(Ljava/lang/String;J)V

    .line 93
    .line 94
    .line 95
    :cond_0
    move v0, v8

    .line 96
    goto :goto_0

    .line 97
    :catchall_0
    move-exception v0

    .line 98
    move-object p0, v0

    .line 99
    invoke-virtual {v11}, Lqpd;->g()V

    .line 100
    .line 101
    .line 102
    throw p0

    .line 103
    :catch_0
    invoke-virtual {v11}, Lqpd;->g()V

    .line 104
    .line 105
    .line 106
    move v0, v5

    .line 107
    :goto_0
    sget-object v1, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->a:Lomh;

    .line 108
    .line 109
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 110
    .line 111
    .line 112
    move-result-object v1

    .line 113
    check-cast v1, Ljava/lang/Boolean;

    .line 114
    .line 115
    invoke-virtual {v1}, Ljava/lang/Boolean;->booleanValue()Z

    .line 116
    .line 117
    .line 118
    move-result v1

    .line 119
    if-eqz v0, :cond_1

    .line 120
    .line 121
    if-nez v1, :cond_2

    .line 122
    .line 123
    :cond_1
    move v8, v5

    .line 124
    :cond_2
    if-nez v8, :cond_3

    .line 125
    .line 126
    sget-object v9, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->d:Lxhg;

    .line 127
    .line 128
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 129
    .line 130
    .line 131
    move-result-object v9

    .line 132
    check-cast v9, Lxhd;

    .line 133
    .line 134
    const-string v10, "queryNonIndexableKeys"

    .line 135
    .line 136
    const/16 v11, 0xfc

    .line 137
    .line 138
    invoke-interface {v9, v4, v10, v11, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    check-cast v3, Lxhd;

    .line 143
    .line 144
    const-string v4, "Settings search is disabled, unlocked=%b, flag=%b"

    .line 145
    .line 146
    invoke-interface {v3, v4, v0, v1}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 147
    .line 148
    .line 149
    :cond_3
    iget-object v9, p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->e:Lwyx;

    .line 150
    .line 151
    move v10, v5

    .line 152
    :goto_1
    move-object v0, v9

    .line 153
    check-cast v0, Lxed;

    .line 154
    .line 155
    iget v0, v0, Lxed;->d:I

    .line 156
    .line 157
    if-ge v10, v0, :cond_5

    .line 158
    .line 159
    invoke-interface {v9, v10}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 160
    .line 161
    .line 162
    move-result-object v0

    .line 163
    move-object v11, v0

    .line 164
    check-cast v11, Lqzu;

    .line 165
    .line 166
    new-instance v4, Ljava/util/ArrayList;

    .line 167
    .line 168
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 169
    .line 170
    .line 171
    if-eqz v8, :cond_4

    .line 172
    .line 173
    invoke-virtual {v11, v2, v4}, Lqzu;->y(Landroid/content/Context;Ljava/util/Collection;)V

    .line 174
    .line 175
    .line 176
    :cond_4
    new-instance v0, Lfcy;

    .line 177
    .line 178
    move-object v5, v2

    .line 179
    move-object v1, p0

    .line 180
    move v3, v8

    .line 181
    invoke-direct/range {v0 .. v6}, Lfcy;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;Landroid/content/Context;ZLjava/util/ArrayList;Landroid/content/Context;Landroid/database/MatrixCursor;)V

    .line 182
    .line 183
    .line 184
    invoke-virtual {v11}, Lnex;->u()I

    .line 185
    .line 186
    .line 187
    move-result p0

    .line 188
    invoke-virtual {v0, v7, p0}, Lrah;->f(Landroidx/preference/Preference;I)V

    .line 189
    .line 190
    .line 191
    add-int/lit8 v10, v10, 0x1

    .line 192
    .line 193
    move-object p0, v1

    .line 194
    goto :goto_1

    .line 195
    :cond_5
    return-object v6
.end method

.method public final c()Landroid/database/Cursor;
    .locals 8

    .line 1
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->d:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0x96

    .line 10
    .line 11
    const-string v2, "SettingsSearchIndexablesProvider.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider"

    .line 14
    .line 15
    const-string v4, "queryRawData"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    invoke-interface {v0, v4}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->getContext()Landroid/content/Context;

    .line 27
    .line 28
    .line 29
    move-result-object v2

    .line 30
    new-instance v3, Landroid/database/MatrixCursor;

    .line 31
    .line 32
    sget-object v0, Lwjf;->b:[Ljava/lang/String;

    .line 33
    .line 34
    invoke-direct {v3, v0}, Landroid/database/MatrixCursor;-><init>([Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    new-instance v5, Ljava/lang/StringBuilder;

    .line 38
    .line 39
    invoke-direct {v5}, Ljava/lang/StringBuilder;-><init>()V

    .line 40
    .line 41
    .line 42
    invoke-static {}, Lskm;->p()Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_0

    .line 47
    .line 48
    const/16 v0, 0x200f

    .line 49
    .line 50
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 51
    .line 52
    .line 53
    :cond_0
    invoke-static {v2}, Lpjh;->aN(Landroid/content/Context;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    invoke-virtual {v5, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 58
    .line 59
    .line 60
    iget-object v6, p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->e:Lwyx;

    .line 61
    .line 62
    const/4 v0, 0x0

    .line 63
    move v7, v0

    .line 64
    :goto_0
    move-object v0, v6

    .line 65
    check-cast v0, Lxed;

    .line 66
    .line 67
    iget v0, v0, Lxed;->d:I

    .line 68
    .line 69
    if-ge v7, v0, :cond_1

    .line 70
    .line 71
    invoke-interface {v6, v7}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 72
    .line 73
    .line 74
    move-result-object v0

    .line 75
    move-object v4, v0

    .line 76
    check-cast v4, Lqzu;

    .line 77
    .line 78
    new-instance v0, Lfcx;

    .line 79
    .line 80
    move-object v1, p0

    .line 81
    invoke-direct/range {v0 .. v5}, Lfcx;-><init>(Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;Landroid/content/Context;Landroid/database/MatrixCursor;Lqzu;Ljava/lang/StringBuilder;)V

    .line 82
    .line 83
    .line 84
    const/4 p0, 0x0

    .line 85
    invoke-virtual {v4}, Lnex;->u()I

    .line 86
    .line 87
    .line 88
    move-result v4

    .line 89
    invoke-virtual {v0, p0, v4}, Lrah;->f(Landroidx/preference/Preference;I)V

    .line 90
    .line 91
    .line 92
    add-int/lit8 v7, v7, 0x1

    .line 93
    .line 94
    move-object p0, v1

    .line 95
    goto :goto_0

    .line 96
    :cond_1
    return-object v3
.end method

.method public final d()Landroid/database/Cursor;
    .locals 4

    .line 1
    sget-object p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->d:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lxhd;

    .line 8
    .line 9
    const/16 v0, 0x8f

    .line 10
    .line 11
    const-string v1, "SettingsSearchIndexablesProvider.java"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider"

    .line 14
    .line 15
    const-string v3, "queryXmlResources"

    .line 16
    .line 17
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    invoke-interface {p0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 24
    .line 25
    .line 26
    new-instance p0, Landroid/database/MatrixCursor;

    .line 27
    .line 28
    sget-object v0, Lwjf;->a:[Ljava/lang/String;

    .line 29
    .line 30
    invoke-direct {p0, v0}, Landroid/database/MatrixCursor;-><init>([Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    return-object p0
.end method

.method public final onCreate()Z
    .locals 12

    .line 1
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->getContext()Landroid/content/Context;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    new-instance v1, Lwza;

    .line 6
    .line 7
    const/4 v2, 0x4

    .line 8
    invoke-direct {v1, v2}, Lwza;-><init>(I)V

    .line 9
    .line 10
    .line 11
    invoke-virtual {v0}, Landroid/content/Context;->getResources()Landroid/content/res/Resources;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    const v3, 0x7f03009f

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2, v3}, Landroid/content/res/Resources;->obtainTypedArray(I)Landroid/content/res/TypedArray;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    :try_start_0
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->length()I

    .line 23
    .line 24
    .line 25
    move-result v3

    .line 26
    rem-int/lit8 v4, v3, 0x2
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    const-string v5, "onCreate"

    .line 29
    .line 30
    const-string v6, "com/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider"

    .line 31
    .line 32
    const-string v7, "SettingsSearchIndexablesProvider.java"

    .line 33
    .line 34
    if-eqz v4, :cond_0

    .line 35
    .line 36
    :try_start_1
    sget-object v0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->d:Lxhg;

    .line 37
    .line 38
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object v0

    .line 42
    check-cast v0, Lxhd;

    .line 43
    .line 44
    const/16 v3, 0x78

    .line 45
    .line 46
    invoke-interface {v0, v6, v5, v3, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 47
    .line 48
    .line 49
    move-result-object v0

    .line 50
    check-cast v0, Lxhd;

    .line 51
    .line 52
    const-string v3, "Preference keywords map array has an odd number of items!"

    .line 53
    .line 54
    invoke-interface {v0, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 55
    .line 56
    .line 57
    goto :goto_2

    .line 58
    :cond_0
    const/4 v4, 0x0

    .line 59
    move v8, v4

    .line 60
    :goto_0
    if-ge v8, v3, :cond_2

    .line 61
    .line 62
    invoke-virtual {v2, v8, v4}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 63
    .line 64
    .line 65
    move-result v9

    .line 66
    add-int/lit8 v10, v8, 0x1

    .line 67
    .line 68
    invoke-virtual {v2, v10, v4}, Landroid/content/res/TypedArray;->getResourceId(II)I

    .line 69
    .line 70
    .line 71
    move-result v11

    .line 72
    if-eqz v9, :cond_1

    .line 73
    .line 74
    if-eqz v11, :cond_1

    .line 75
    .line 76
    invoke-virtual {v0, v9}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 77
    .line 78
    .line 79
    move-result-object v9

    .line 80
    invoke-static {v11}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 81
    .line 82
    .line 83
    move-result-object v10

    .line 84
    invoke-virtual {v1, v9, v10}, Lwza;->a(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 85
    .line 86
    .line 87
    goto :goto_1

    .line 88
    :cond_1
    sget-object v9, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->d:Lxhg;

    .line 89
    .line 90
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 91
    .line 92
    .line 93
    move-result-object v9

    .line 94
    check-cast v9, Lxhd;

    .line 95
    .line 96
    const/16 v11, 0x80

    .line 97
    .line 98
    invoke-interface {v9, v6, v5, v11, v7}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 99
    .line 100
    .line 101
    move-result-object v9

    .line 102
    check-cast v9, Lxhd;

    .line 103
    .line 104
    const-string v11, "Invalid resource ID in preference_keywords_map at index %d or %d"

    .line 105
    .line 106
    invoke-interface {v9, v11, v8, v10}, Lxhd;->z(Ljava/lang/String;II)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 107
    .line 108
    .line 109
    :goto_1
    add-int/lit8 v8, v8, 0x2

    .line 110
    .line 111
    goto :goto_0

    .line 112
    :cond_2
    :goto_2
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    .line 113
    .line 114
    .line 115
    const/4 v0, 0x1

    .line 116
    invoke-virtual {v1, v0}, Lwza;->f(Z)Lwze;

    .line 117
    .line 118
    .line 119
    move-result-object v1

    .line 120
    iput-object v1, p0, Lcom/google/android/apps/inputmethod/latin/preference/SettingsSearchIndexablesProvider;->c:Lwze;

    .line 121
    .line 122
    return v0

    .line 123
    :catchall_0
    move-exception p0

    .line 124
    invoke-virtual {v2}, Landroid/content/res/TypedArray;->recycle()V

    .line 125
    .line 126
    .line 127
    throw p0
.end method
