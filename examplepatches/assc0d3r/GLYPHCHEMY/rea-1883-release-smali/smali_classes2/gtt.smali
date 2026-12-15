.class public final Lgtt;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwsg;

.field private static final c:Lomh;

.field private static final d:Ljava/util/Map;

.field private static final e:Lwrg;

.field private static final f:Lwrg;

.field private static final g:Lwsg;


# instance fields
.field private final h:Landroid/content/Context;

.field private final i:Lqzm;

.field private final j:I

.field private final k:Ljava/util/Map;

.field private final l:Ljava/util/Map;

.field private final m:Ljava/lang/String;

.field private final n:Landroid/app/backup/BackupManager;


# direct methods
.method static constructor <clinit>()V
    .locals 4

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lgtt;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "recent_content_suggestion_share_max_count"

    .line 10
    .line 11
    const-wide/16 v1, 0xa

    .line 12
    .line 13
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    sput-object v0, Lgtt;->c:Lomh;

    .line 18
    .line 19
    new-instance v0, Lazo;

    .line 20
    .line 21
    invoke-direct {v0}, Lazo;-><init>()V

    .line 22
    .line 23
    .line 24
    sput-object v0, Lgtt;->d:Ljava/util/Map;

    .line 25
    .line 26
    new-instance v0, Lwrg;

    .line 27
    .line 28
    const-string v1, ","

    .line 29
    .line 30
    invoke-direct {v0, v1}, Lwrg;-><init>(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    new-instance v2, Lwrd;

    .line 34
    .line 35
    const-string v3, "null"

    .line 36
    .line 37
    invoke-direct {v2, v0, v0, v3}, Lwrd;-><init>(Lwrg;Lwrg;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    sput-object v2, Lgtt;->e:Lwrg;

    .line 41
    .line 42
    invoke-static {v1}, Lwsg;->d(Ljava/lang/String;)Lwsg;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    sput-object v0, Lgtt;->b:Lwsg;

    .line 47
    .line 48
    const/16 v0, 0x23

    .line 49
    .line 50
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    new-instance v2, Lwrd;

    .line 55
    .line 56
    invoke-direct {v2, v1, v1, v3}, Lwrd;-><init>(Lwrg;Lwrg;Ljava/lang/String;)V

    .line 57
    .line 58
    .line 59
    sput-object v2, Lgtt;->f:Lwrg;

    .line 60
    .line 61
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    sput-object v0, Lgtt;->g:Lwsg;

    .line 66
    .line 67
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Ljava/lang/String;)V
    .locals 8

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 5
    .line 6
    .line 7
    move-result-object v0

    .line 8
    iput-object v0, p0, Lgtt;->h:Landroid/content/Context;

    .line 9
    .line 10
    iput-object p2, p0, Lgtt;->m:Ljava/lang/String;

    .line 11
    .line 12
    invoke-virtual {p2}, Ljava/lang/String;->hashCode()I

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    const v2, 0x5f0d37d6

    .line 17
    .line 18
    .line 19
    const/16 v3, 0xa

    .line 20
    .line 21
    if-ne v1, v2, :cond_0

    .line 22
    .line 23
    const-string v1, "recent_content_suggestion_shared"

    .line 24
    .line 25
    invoke-virtual {p2, v1}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    sget-object v1, Lgtt;->c:Lomh;

    .line 32
    .line 33
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    move-result-object v2

    .line 37
    check-cast v2, Ljava/lang/Long;

    .line 38
    .line 39
    invoke-virtual {v2}, Ljava/lang/Long;->longValue()J

    .line 40
    .line 41
    .line 42
    move-result-wide v4

    .line 43
    const-wide/16 v6, 0x0

    .line 44
    .line 45
    cmp-long v2, v4, v6

    .line 46
    .line 47
    if-ltz v2, :cond_0

    .line 48
    .line 49
    invoke-interface {v1}, Lomh;->g()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    check-cast v1, Ljava/lang/Long;

    .line 54
    .line 55
    invoke-virtual {v1}, Ljava/lang/Long;->intValue()I

    .line 56
    .line 57
    .line 58
    move-result v3

    .line 59
    :cond_0
    iput v3, p0, Lgtt;->j:I

    .line 60
    .line 61
    new-instance v1, Landroid/app/backup/BackupManager;

    .line 62
    .line 63
    invoke-direct {v1, v0}, Landroid/app/backup/BackupManager;-><init>(Landroid/content/Context;)V

    .line 64
    .line 65
    .line 66
    iput-object v1, p0, Lgtt;->n:Landroid/app/backup/BackupManager;

    .line 67
    .line 68
    const/4 v0, 0x0

    .line 69
    invoke-static {p1, v0}, Lqzm;->H(Landroid/content/Context;Ljava/lang/String;)Lqzm;

    .line 70
    .line 71
    .line 72
    move-result-object p1

    .line 73
    iput-object p1, p0, Lgtt;->i:Lqzm;

    .line 74
    .line 75
    new-instance v0, Ljava/util/ArrayList;

    .line 76
    .line 77
    new-instance v1, Ljava/util/LinkedHashSet;

    .line 78
    .line 79
    invoke-direct {v1}, Ljava/util/LinkedHashSet;-><init>()V

    .line 80
    .line 81
    .line 82
    invoke-virtual {p1, p2, v1}, Lcgm;->e(Ljava/lang/String;Ljava/util/Set;)Ljava/util/Set;

    .line 83
    .line 84
    .line 85
    move-result-object p1

    .line 86
    invoke-direct {v0, p1}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 87
    .line 88
    .line 89
    new-instance p1, Lobo;

    .line 90
    .line 91
    const/4 p2, 0x1

    .line 92
    invoke-direct {p1, p2}, Lobo;-><init>(I)V

    .line 93
    .line 94
    .line 95
    invoke-static {p1}, Lj$/util/Comparator$-CC;->comparingLong(Ljava/util/function/ToLongFunction;)Ljava/util/Comparator;

    .line 96
    .line 97
    .line 98
    move-result-object p1

    .line 99
    invoke-static {v0, p1}, Ljava/util/Collections;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 100
    .line 101
    .line 102
    new-instance p1, Lazo;

    .line 103
    .line 104
    invoke-direct {p1}, Lazo;-><init>()V

    .line 105
    .line 106
    .line 107
    iput-object p1, p0, Lgtt;->l:Ljava/util/Map;

    .line 108
    .line 109
    new-instance p1, Lskn;

    .line 110
    .line 111
    invoke-direct {p1}, Lskn;-><init>()V

    .line 112
    .line 113
    .line 114
    invoke-virtual {p1}, Lskn;->b()V

    .line 115
    .line 116
    .line 117
    iput v3, p1, Lskn;->a:I

    .line 118
    .line 119
    invoke-virtual {p1}, Lskn;->c()V

    .line 120
    .line 121
    .line 122
    invoke-virtual {p1}, Lskn;->a()Lsko;

    .line 123
    .line 124
    .line 125
    move-result-object p1

    .line 126
    iput-object p1, p0, Lgtt;->k:Ljava/util/Map;

    .line 127
    .line 128
    invoke-interface {v0}, Ljava/util/List;->size()I

    .line 129
    .line 130
    .line 131
    move-result p1

    .line 132
    const/4 p2, 0x0

    .line 133
    :goto_0
    if-ge p2, p1, :cond_2

    .line 134
    .line 135
    invoke-interface {v0, p2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 136
    .line 137
    .line 138
    move-result-object v1

    .line 139
    check-cast v1, Ljava/lang/String;

    .line 140
    .line 141
    sget-object v2, Lgtt;->b:Lwsg;

    .line 142
    .line 143
    invoke-virtual {v2, v1}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 144
    .line 145
    .line 146
    move-result-object v2

    .line 147
    invoke-static {v2}, Lgtt;->l(Ljava/util/List;)Lgtr;

    .line 148
    .line 149
    .line 150
    move-result-object v3

    .line 151
    if-nez v3, :cond_1

    .line 152
    .line 153
    sget-object v1, Lgtt;->a:Lxhg;

    .line 154
    .line 155
    invoke-virtual {v1}, Lxgw;->c()Lxhu;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    check-cast v1, Lxhd;

    .line 160
    .line 161
    const/16 v3, 0xb7

    .line 162
    .line 163
    const-string v4, "RecentImages.java"

    .line 164
    .line 165
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 166
    .line 167
    const-string v6, "<init>"

    .line 168
    .line 169
    invoke-interface {v1, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 170
    .line 171
    .line 172
    move-result-object v1

    .line 173
    check-cast v1, Lxhd;

    .line 174
    .line 175
    const-string v3, "Remove invalid recent %s"

    .line 176
    .line 177
    invoke-interface {v1, v3, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 178
    .line 179
    .line 180
    goto :goto_1

    .line 181
    :cond_1
    iget-object v2, v3, Lgtr;->a:Lozf;

    .line 182
    .line 183
    iget-object v3, p0, Lgtt;->k:Ljava/util/Map;

    .line 184
    .line 185
    iget-object v4, v2, Lozf;->j:Landroid/net/Uri;

    .line 186
    .line 187
    invoke-virtual {v4}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 188
    .line 189
    .line 190
    move-result-object v4

    .line 191
    invoke-interface {v3, v4, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 192
    .line 193
    .line 194
    iget-object v1, p0, Lgtt;->l:Ljava/util/Map;

    .line 195
    .line 196
    iget-object v3, v2, Lozf;->j:Landroid/net/Uri;

    .line 197
    .line 198
    invoke-virtual {v3}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 199
    .line 200
    .line 201
    move-result-object v3

    .line 202
    iget-object v2, v2, Lozf;->u:Lwze;

    .line 203
    .line 204
    invoke-virtual {v2}, Lwze;->d()Lwyn;

    .line 205
    .line 206
    .line 207
    move-result-object v2

    .line 208
    invoke-interface {v1, v3, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 209
    .line 210
    .line 211
    :goto_1
    add-int/lit8 p2, p2, 0x1

    .line 212
    .line 213
    goto :goto_0

    .line 214
    :cond_2
    return-void
.end method

.method public static a(Landroid/content/Context;Ljava/lang/String;)Lgtt;
    .locals 4

    .line 1
    const-class v0, Lgtt;

    .line 2
    .line 3
    monitor-enter v0

    .line 4
    :try_start_0
    sget-object v1, Lgtt;->d:Ljava/util/Map;

    .line 5
    .line 6
    new-instance v2, Labs;

    .line 7
    .line 8
    const/16 v3, 0x9

    .line 9
    .line 10
    invoke-direct {v2, p0, v3}, Labs;-><init>(Ljava/lang/Object;I)V

    .line 11
    .line 12
    .line 13
    invoke-static {v1, p1, v2}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    check-cast p0, Lgtt;

    .line 18
    .line 19
    monitor-exit v0

    .line 20
    return-object p0

    .line 21
    :goto_0
    monitor-exit v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 22
    throw p0

    .line 23
    :catchall_0
    move-exception p0

    .line 24
    goto :goto_0
.end method

.method static c(Ljava/util/List;I)Ljava/lang/Integer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lxku;->aI(Ljava/lang/String;)Ljava/lang/Integer;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return-object p0
.end method

.method static d(Ljava/util/List;I)Ljava/lang/String;
    .locals 2

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    if-ge p1, v0, :cond_0

    .line 7
    .line 8
    invoke-interface {p0, p1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Ljava/lang/String;

    .line 13
    .line 14
    const-string p1, "null"

    .line 15
    .line 16
    invoke-static {p0, p1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result p1

    .line 20
    if-nez p1, :cond_0

    .line 21
    .line 22
    move-object v1, p0

    .line 23
    :cond_0
    return-object v1
.end method

.method public static k(Ljava/util/List;)J
    .locals 4

    .line 1
    const/16 v0, 0xf

    .line 2
    .line 3
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    if-eqz p0, :cond_0

    .line 8
    .line 9
    :try_start_0
    invoke-static {p0}, Ljava/lang/Long;->parseLong(Ljava/lang/String;)J

    .line 10
    .line 11
    .line 12
    move-result-wide v0
    :try_end_0
    .catch Ljava/lang/NumberFormatException; {:try_start_0 .. :try_end_0} :catch_0

    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception p0

    .line 15
    sget-object v0, Lgtt;->a:Lxhg;

    .line 16
    .line 17
    sget-object v1, Lood;->a:Lood;

    .line 18
    .line 19
    invoke-virtual {v0, v1}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    check-cast p0, Lxhd;

    .line 28
    .line 29
    const/16 v0, 0x2c1

    .line 30
    .line 31
    const-string v1, "RecentImages.java"

    .line 32
    .line 33
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 34
    .line 35
    const-string v3, "getFieldLongOrZero"

    .line 36
    .line 37
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Lxhd;

    .line 42
    .line 43
    const-string v0, "Error while retrieving field long"

    .line 44
    .line 45
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 46
    .line 47
    .line 48
    :cond_0
    const-wide/16 v0, 0x0

    .line 49
    .line 50
    :goto_0
    return-wide v0
.end method

.method private static l(Ljava/util/List;)Lgtr;
    .locals 10

    .line 1
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/16 v1, 0x11

    .line 6
    .line 7
    const/4 v2, 0x0

    .line 8
    if-gt v0, v1, :cond_b

    .line 9
    .line 10
    const/4 v0, 0x0

    .line 11
    invoke-static {p0, v0}, Lgtt;->c(Ljava/util/List;I)Ljava/lang/Integer;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    const/4 v1, 0x1

    .line 16
    invoke-static {p0, v1}, Lgtt;->c(Ljava/util/List;I)Ljava/lang/Integer;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    const-string v3, "getRecentImageFromSerialization"

    .line 21
    .line 22
    const-string v4, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 23
    .line 24
    const-string v5, "RecentImages.java"

    .line 25
    .line 26
    if-eqz v0, :cond_a

    .line 27
    .line 28
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 29
    .line 30
    .line 31
    move-result v6

    .line 32
    if-ltz v6, :cond_a

    .line 33
    .line 34
    if-eqz v1, :cond_a

    .line 35
    .line 36
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 37
    .line 38
    .line 39
    move-result v6

    .line 40
    if-ltz v6, :cond_a

    .line 41
    .line 42
    const/4 v6, 0x4

    .line 43
    invoke-static {p0, v6}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v6

    .line 47
    invoke-static {v6}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 48
    .line 49
    .line 50
    move-result v7

    .line 51
    if-eqz v7, :cond_0

    .line 52
    .line 53
    sget-object p0, Lgtt;->a:Lxhg;

    .line 54
    .line 55
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p0

    .line 59
    check-cast p0, Lxhd;

    .line 60
    .line 61
    const/16 v0, 0x240

    .line 62
    .line 63
    invoke-interface {p0, v4, v3, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    check-cast p0, Lxhd;

    .line 68
    .line 69
    const-string v0, "Serialized image is missing image url."

    .line 70
    .line 71
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    return-object v2

    .line 75
    :cond_0
    const/16 v7, 0x9

    .line 76
    .line 77
    invoke-static {p0, v7}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v7

    .line 81
    sget-object v8, Lozf;->a:Lxhg;

    .line 82
    .line 83
    if-eqz v7, :cond_9

    .line 84
    .line 85
    sget-object v8, Lozf;->b:Lxaf;

    .line 86
    .line 87
    invoke-virtual {v8, v7}, Lxaf;->contains(Ljava/lang/Object;)Z

    .line 88
    .line 89
    .line 90
    move-result v8

    .line 91
    if-eqz v8, :cond_9

    .line 92
    .line 93
    const/16 v8, 0xe

    .line 94
    .line 95
    invoke-static {p0, v8}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v8

    .line 99
    if-nez v8, :cond_1

    .line 100
    .line 101
    invoke-static {v7}, Lgtt;->m(Ljava/lang/String;)Lxri;

    .line 102
    .line 103
    .line 104
    move-result-object v8

    .line 105
    goto :goto_0

    .line 106
    :cond_1
    invoke-static {v8}, Lxku;->aI(Ljava/lang/String;)Ljava/lang/Integer;

    .line 107
    .line 108
    .line 109
    move-result-object v8

    .line 110
    if-eqz v8, :cond_2

    .line 111
    .line 112
    invoke-virtual {v8}, Ljava/lang/Integer;->intValue()I

    .line 113
    .line 114
    .line 115
    move-result v8

    .line 116
    invoke-static {v8}, Lxri;->b(I)Lxri;

    .line 117
    .line 118
    .line 119
    move-result-object v8

    .line 120
    if-nez v8, :cond_3

    .line 121
    .line 122
    :cond_2
    move-object v8, v2

    .line 123
    goto :goto_0

    .line 124
    :cond_3
    sget-object v9, Lxri;->a:Lxri;

    .line 125
    .line 126
    if-ne v8, v9, :cond_4

    .line 127
    .line 128
    invoke-static {v7}, Lgtt;->m(Ljava/lang/String;)Lxri;

    .line 129
    .line 130
    .line 131
    move-result-object v8

    .line 132
    :cond_4
    :goto_0
    if-nez v8, :cond_5

    .line 133
    .line 134
    sget-object p0, Lgtt;->a:Lxhg;

    .line 135
    .line 136
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    check-cast p0, Lxhd;

    .line 141
    .line 142
    const/16 v0, 0x24a

    .line 143
    .line 144
    invoke-interface {p0, v4, v3, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 145
    .line 146
    .line 147
    move-result-object p0

    .line 148
    check-cast p0, Lxhd;

    .line 149
    .line 150
    const-string v0, "Serialized image is has an invalid content type."

    .line 151
    .line 152
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 153
    .line 154
    .line 155
    return-object v2

    .line 156
    :cond_5
    invoke-static {}, Lozf;->a()Loze;

    .line 157
    .line 158
    .line 159
    move-result-object v2

    .line 160
    invoke-virtual {v0}, Ljava/lang/Integer;->intValue()I

    .line 161
    .line 162
    .line 163
    move-result v0

    .line 164
    invoke-virtual {v2, v0}, Loze;->v(I)V

    .line 165
    .line 166
    .line 167
    invoke-virtual {v1}, Ljava/lang/Integer;->intValue()I

    .line 168
    .line 169
    .line 170
    move-result v0

    .line 171
    invoke-virtual {v2, v0}, Loze;->j(I)V

    .line 172
    .line 173
    .line 174
    invoke-static {v6}, Landroid/net/Uri;->parse(Ljava/lang/String;)Landroid/net/Uri;

    .line 175
    .line 176
    .line 177
    move-result-object v0

    .line 178
    invoke-virtual {v2, v0}, Loze;->l(Landroid/net/Uri;)V

    .line 179
    .line 180
    .line 181
    const/4 v0, 0x5

    .line 182
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    iput-object v0, v2, Loze;->c:Ljava/lang/String;

    .line 187
    .line 188
    const/4 v0, 0x6

    .line 189
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 190
    .line 191
    .line 192
    move-result-object v0

    .line 193
    iput-object v0, v2, Loze;->d:Ljava/lang/String;

    .line 194
    .line 195
    const/16 v0, 0x8

    .line 196
    .line 197
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    iput-object v0, v2, Loze;->e:Ljava/lang/String;

    .line 202
    .line 203
    const/16 v0, 0xa

    .line 204
    .line 205
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 206
    .line 207
    .line 208
    move-result-object v0

    .line 209
    invoke-static {v0}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 210
    .line 211
    .line 212
    move-result-object v0

    .line 213
    invoke-virtual {v2, v0}, Loze;->k(Ljava/lang/String;)V

    .line 214
    .line 215
    .line 216
    sget-object v0, Lqnz;->c:Lqnz;

    .line 217
    .line 218
    iput-object v0, v2, Loze;->f:Lqnz;

    .line 219
    .line 220
    invoke-virtual {v2, v7}, Loze;->s(Ljava/lang/String;)V

    .line 221
    .line 222
    .line 223
    invoke-virtual {v2, v8}, Loze;->g(Lxri;)V

    .line 224
    .line 225
    .line 226
    const/4 v0, 0x7

    .line 227
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v0

    .line 231
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 232
    .line 233
    .line 234
    move-result v1

    .line 235
    if-nez v1, :cond_6

    .line 236
    .line 237
    invoke-virtual {v2, v0}, Loze;->d(Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    :cond_6
    const/16 v0, 0xb

    .line 241
    .line 242
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 243
    .line 244
    .line 245
    move-result-object v0

    .line 246
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 247
    .line 248
    .line 249
    move-result v1

    .line 250
    if-nez v1, :cond_7

    .line 251
    .line 252
    invoke-virtual {v2, v0}, Loze;->d(Ljava/lang/String;)V

    .line 253
    .line 254
    .line 255
    :cond_7
    const/16 v0, 0x10

    .line 256
    .line 257
    invoke-static {p0, v0}, Lgtt;->d(Ljava/util/List;I)Ljava/lang/String;

    .line 258
    .line 259
    .line 260
    move-result-object v0

    .line 261
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 262
    .line 263
    .line 264
    move-result v1

    .line 265
    if-nez v1, :cond_8

    .line 266
    .line 267
    sget-object v1, Lgtt;->g:Lwsg;

    .line 268
    .line 269
    invoke-virtual {v1, v0}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 270
    .line 271
    .line 272
    move-result-object v0

    .line 273
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 274
    .line 275
    .line 276
    move-result-object v0

    .line 277
    invoke-virtual {v2, v0}, Loze;->t(Lwyx;)V

    .line 278
    .line 279
    .line 280
    :cond_8
    invoke-static {p0}, Lgtt;->k(Ljava/util/List;)J

    .line 281
    .line 282
    .line 283
    move-result-wide v0

    .line 284
    new-instance p0, Lgtr;

    .line 285
    .line 286
    invoke-virtual {v2}, Loze;->a()Lozf;

    .line 287
    .line 288
    .line 289
    move-result-object v2

    .line 290
    invoke-static {v0, v1}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 291
    .line 292
    .line 293
    move-result-object v0

    .line 294
    invoke-direct {p0, v2, v0}, Lgtr;-><init>(Lozf;Lj$/time/Instant;)V

    .line 295
    .line 296
    .line 297
    move-object v2, p0

    .line 298
    goto :goto_1

    .line 299
    :cond_9
    sget-object p0, Lgtt;->a:Lxhg;

    .line 300
    .line 301
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 302
    .line 303
    .line 304
    move-result-object p0

    .line 305
    check-cast p0, Lxhd;

    .line 306
    .line 307
    const/16 v0, 0x245

    .line 308
    .line 309
    invoke-interface {p0, v4, v3, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 310
    .line 311
    .line 312
    move-result-object p0

    .line 313
    check-cast p0, Lxhd;

    .line 314
    .line 315
    const-string v0, "Serialized image is has an invalid tag."

    .line 316
    .line 317
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    goto :goto_1

    .line 321
    :cond_a
    sget-object p0, Lgtt;->a:Lxhg;

    .line 322
    .line 323
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 324
    .line 325
    .line 326
    move-result-object p0

    .line 327
    check-cast p0, Lxhd;

    .line 328
    .line 329
    const/16 v0, 0x23b

    .line 330
    .line 331
    invoke-interface {p0, v4, v3, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 332
    .line 333
    .line 334
    move-result-object p0

    .line 335
    check-cast p0, Lxhd;

    .line 336
    .line 337
    const-string v0, "Serialized image has invalid width or height."

    .line 338
    .line 339
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 340
    .line 341
    .line 342
    :cond_b
    :goto_1
    return-object v2
.end method

.method private static m(Ljava/lang/String;)Lxri;
    .locals 2

    .line 1
    invoke-virtual {p0}, Ljava/lang/String;->hashCode()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const v1, -0x565c663b

    .line 6
    .line 7
    .line 8
    if-eq v0, v1, :cond_1

    .line 9
    .line 10
    const v1, 0x18fc4

    .line 11
    .line 12
    .line 13
    if-eq v0, v1, :cond_0

    .line 14
    .line 15
    const v1, 0x47278057

    .line 16
    .line 17
    .line 18
    if-ne v0, v1, :cond_2

    .line 19
    .line 20
    const-string v0, "curated_gif"

    .line 21
    .line 22
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 23
    .line 24
    .line 25
    move-result p0

    .line 26
    if-eqz p0, :cond_2

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    const-string v0, "gif"

    .line 30
    .line 31
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-eqz p0, :cond_2

    .line 36
    .line 37
    sget-object p0, Lxri;->j:Lxri;

    .line 38
    .line 39
    goto :goto_1

    .line 40
    :cond_1
    const-string v0, "tenor_gif"

    .line 41
    .line 42
    invoke-virtual {p0, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-eqz p0, :cond_2

    .line 47
    .line 48
    :goto_0
    sget-object p0, Lxri;->k:Lxri;

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_2
    sget-object p0, Lxri;->a:Lxri;

    .line 52
    .line 53
    :goto_1
    return-object p0
.end method

.method private static n(Lozf;J)Ljava/lang/String;
    .locals 13

    .line 1
    iget-object v0, p0, Lozf;->j:Landroid/net/Uri;

    .line 2
    .line 3
    invoke-virtual {v0}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lozf;->o:Ljava/lang/String;

    .line 8
    .line 9
    const/4 v2, 0x0

    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    const/16 v3, 0x2c

    .line 13
    .line 14
    const/16 v4, 0x20

    .line 15
    .line 16
    invoke-virtual {v1, v3, v4}, Ljava/lang/String;->replace(CC)Ljava/lang/String;

    .line 17
    .line 18
    .line 19
    move-result-object v1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    move-object v1, v2

    .line 22
    :goto_0
    invoke-virtual {p0}, Lozf;->r()Ljava/io/File;

    .line 23
    .line 24
    .line 25
    move-result-object v3

    .line 26
    iget-object v4, p0, Lozf;->u:Lwze;

    .line 27
    .line 28
    const-string v5, "image/webp.wasticker"

    .line 29
    .line 30
    invoke-virtual {v4, v5}, Lwze;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v4

    .line 34
    check-cast v4, Ljava/io/File;

    .line 35
    .line 36
    if-eqz v3, :cond_1

    .line 37
    .line 38
    invoke-virtual {v3}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v3

    .line 42
    goto :goto_1

    .line 43
    :cond_1
    move-object v3, v2

    .line 44
    :goto_1
    if-eqz v4, :cond_2

    .line 45
    .line 46
    invoke-virtual {v4}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v4

    .line 50
    goto :goto_2

    .line 51
    :cond_2
    move-object v4, v2

    .line 52
    :goto_2
    iget-object v5, p0, Lozf;->x:Lwyx;

    .line 53
    .line 54
    sget-object v6, Lgtt;->f:Lwrg;

    .line 55
    .line 56
    invoke-static {v5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 57
    .line 58
    .line 59
    move-result-object v5

    .line 60
    new-instance v7, Lgja;

    .line 61
    .line 62
    const/16 v8, 0xe

    .line 63
    .line 64
    invoke-direct {v7, v8}, Lgja;-><init>(I)V

    .line 65
    .line 66
    .line 67
    invoke-interface {v5, v7}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 68
    .line 69
    .line 70
    move-result-object v5

    .line 71
    new-instance v7, Lgts;

    .line 72
    .line 73
    const/4 v9, 0x0

    .line 74
    invoke-direct {v7, v9}, Lgts;-><init>(I)V

    .line 75
    .line 76
    .line 77
    invoke-interface {v5, v7}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 78
    .line 79
    .line 80
    move-result-object v5

    .line 81
    invoke-interface {v5}, Lj$/util/stream/Stream;->toArray()[Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v5

    .line 85
    invoke-virtual {v6, v5}, Lwrg;->f([Ljava/lang/Object;)Ljava/lang/String;

    .line 86
    .line 87
    .line 88
    move-result-object v5

    .line 89
    const/16 v6, 0x11

    .line 90
    .line 91
    new-array v7, v6, [Ljava/lang/Object;

    .line 92
    .line 93
    const/16 v10, 0x10

    .line 94
    .line 95
    aput-object v5, v7, v10

    .line 96
    .line 97
    iget v5, p0, Lozf;->f:I

    .line 98
    .line 99
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 100
    .line 101
    .line 102
    move-result-object v5

    .line 103
    aput-object v5, v7, v9

    .line 104
    .line 105
    iget v5, p0, Lozf;->g:I

    .line 106
    .line 107
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 108
    .line 109
    .line 110
    move-result-object v5

    .line 111
    const/4 v10, 0x1

    .line 112
    aput-object v5, v7, v10

    .line 113
    .line 114
    invoke-static {v9}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 115
    .line 116
    .line 117
    move-result-object v5

    .line 118
    const/4 v10, 0x2

    .line 119
    aput-object v5, v7, v10

    .line 120
    .line 121
    const/4 v10, 0x3

    .line 122
    aput-object v5, v7, v10

    .line 123
    .line 124
    iget-object v5, p0, Lozf;->m:Ljava/lang/String;

    .line 125
    .line 126
    iget-object v10, p0, Lozf;->n:Ljava/lang/String;

    .line 127
    .line 128
    iget-object v11, p0, Lozf;->p:Ljava/lang/String;

    .line 129
    .line 130
    iget-object v12, p0, Lozf;->h:Ljava/lang/String;

    .line 131
    .line 132
    iget-object p0, p0, Lozf;->q:Lxri;

    .line 133
    .line 134
    iget p0, p0, Lxri;->s:I

    .line 135
    .line 136
    invoke-static {p0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 137
    .line 138
    .line 139
    move-result-object p0

    .line 140
    aput-object p0, v7, v8

    .line 141
    .line 142
    invoke-static {p1, p2}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 143
    .line 144
    .line 145
    move-result-object p0

    .line 146
    const/4 p1, 0x4

    .line 147
    aput-object v0, v7, p1

    .line 148
    .line 149
    const/4 p1, 0x5

    .line 150
    aput-object v5, v7, p1

    .line 151
    .line 152
    const/4 p1, 0x6

    .line 153
    aput-object v10, v7, p1

    .line 154
    .line 155
    const/4 p1, 0x7

    .line 156
    aput-object v3, v7, p1

    .line 157
    .line 158
    const/16 p1, 0x8

    .line 159
    .line 160
    aput-object v1, v7, p1

    .line 161
    .line 162
    const/16 p1, 0x9

    .line 163
    .line 164
    aput-object v11, v7, p1

    .line 165
    .line 166
    const/16 p1, 0xa

    .line 167
    .line 168
    aput-object v12, v7, p1

    .line 169
    .line 170
    const/16 p1, 0xb

    .line 171
    .line 172
    aput-object v4, v7, p1

    .line 173
    .line 174
    const/16 p1, 0xc

    .line 175
    .line 176
    aput-object v2, v7, p1

    .line 177
    .line 178
    const/16 p1, 0xd

    .line 179
    .line 180
    aput-object v2, v7, p1

    .line 181
    .line 182
    const/16 p1, 0xf

    .line 183
    .line 184
    aput-object p0, v7, p1

    .line 185
    .line 186
    :goto_3
    if-ge v9, v6, :cond_4

    .line 187
    .line 188
    aget-object p0, v7, v9

    .line 189
    .line 190
    if-eqz p0, :cond_3

    .line 191
    .line 192
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    const-string p1, ","

    .line 197
    .line 198
    invoke-virtual {p0, p1}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 199
    .line 200
    .line 201
    move-result p0

    .line 202
    if-eqz p0, :cond_3

    .line 203
    .line 204
    sget-object p0, Lgtt;->a:Lxhg;

    .line 205
    .line 206
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 207
    .line 208
    .line 209
    move-result-object p0

    .line 210
    check-cast p0, Lxhd;

    .line 211
    .line 212
    const/16 p1, 0x22b

    .line 213
    .line 214
    const-string p2, "RecentImages.java"

    .line 215
    .line 216
    const-string v0, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 217
    .line 218
    const-string v1, "validateAndJoin"

    .line 219
    .line 220
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 221
    .line 222
    .line 223
    move-result-object p0

    .line 224
    check-cast p0, Lxhd;

    .line 225
    .line 226
    const-string p1, "Index %s cannot be serialized"

    .line 227
    .line 228
    invoke-interface {p0, p1, v9}, Lxhd;->u(Ljava/lang/String;I)V

    .line 229
    .line 230
    .line 231
    goto :goto_4

    .line 232
    :cond_3
    add-int/lit8 v9, v9, 0x1

    .line 233
    .line 234
    goto :goto_3

    .line 235
    :cond_4
    sget-object p0, Lgtt;->e:Lwrg;

    .line 236
    .line 237
    invoke-virtual {p0, v7}, Lwrg;->f([Ljava/lang/Object;)Ljava/lang/String;

    .line 238
    .line 239
    .line 240
    move-result-object v2

    .line 241
    :goto_4
    return-object v2
.end method

.method private static o(Ljava/io/File;Lwyx;)V
    .locals 2

    .line 1
    new-instance v0, Lhdr;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, p0, v1}, Lhdr;-><init>(Ljava/lang/Object;I)V

    .line 5
    .line 6
    .line 7
    invoke-static {p1, v0}, Lwcs;->aE(Ljava/lang/Iterable;Lwrm;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    if-eqz p1, :cond_0

    .line 12
    .line 13
    sget-object p1, Lskp;->b:Lskp;

    .line 14
    .line 15
    const/4 v0, 0x0

    .line 16
    invoke-virtual {p1, p0, v0}, Lskp;->e(Ljava/io/File;Ljava/io/FileFilter;)Z

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method private final p(Ljava/util/List;Ljava/util/List;)V
    .locals 7

    .line 1
    new-instance v0, Ljava/util/HashSet;

    .line 2
    .line 3
    iget-object v1, p0, Lgtt;->l:Ljava/util/Map;

    .line 4
    .line 5
    invoke-interface {v1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-direct {v0, v2}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 10
    .line 11
    .line 12
    iget-object v2, p0, Lgtt;->k:Ljava/util/Map;

    .line 13
    .line 14
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 15
    .line 16
    .line 17
    move-result-object v2

    .line 18
    invoke-interface {v0, v2}, Ljava/util/Set;->removeAll(Ljava/util/Collection;)Z

    .line 19
    .line 20
    .line 21
    iget-object p0, p0, Lgtt;->h:Landroid/content/Context;

    .line 22
    .line 23
    new-instance v2, Ljava/io/File;

    .line 24
    .line 25
    new-instance v3, Ljava/io/File;

    .line 26
    .line 27
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 28
    .line 29
    .line 30
    move-result-object v4

    .line 31
    invoke-virtual {v4}, Landroid/content/Context;->getCacheDir()Ljava/io/File;

    .line 32
    .line 33
    .line 34
    move-result-object v4

    .line 35
    const-string v5, "share_content"

    .line 36
    .line 37
    invoke-direct {v3, v4, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    const-string v4, "contentsuggestion"

    .line 41
    .line 42
    invoke-direct {v2, v3, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 43
    .line 44
    .line 45
    new-instance v3, Ljava/io/File;

    .line 46
    .line 47
    new-instance v6, Ljava/io/File;

    .line 48
    .line 49
    invoke-virtual {p0}, Landroid/content/Context;->getApplicationContext()Landroid/content/Context;

    .line 50
    .line 51
    .line 52
    move-result-object p0

    .line 53
    invoke-virtual {p0}, Landroid/content/Context;->getFilesDir()Ljava/io/File;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    invoke-direct {v6, p0, v5}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 58
    .line 59
    .line 60
    invoke-direct {v3, v6, v4}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V

    .line 61
    .line 62
    .line 63
    invoke-static {v2, v3}, Lwyx;->r(Ljava/lang/Object;Ljava/lang/Object;)Lwyx;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 68
    .line 69
    .line 70
    move-result-object v0

    .line 71
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 72
    .line 73
    .line 74
    move-result v2

    .line 75
    if-eqz v2, :cond_2

    .line 76
    .line 77
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v2

    .line 81
    check-cast v2, Ljava/lang/String;

    .line 82
    .line 83
    invoke-interface {v1, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 84
    .line 85
    .line 86
    move-result-object v3

    .line 87
    check-cast v3, Lwyx;

    .line 88
    .line 89
    if-nez v3, :cond_0

    .line 90
    .line 91
    sget-object v2, Lgtt;->a:Lxhg;

    .line 92
    .line 93
    sget-object v3, Lood;->a:Lood;

    .line 94
    .line 95
    invoke-virtual {v2, v3}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 96
    .line 97
    .line 98
    move-result-object v2

    .line 99
    const/16 v3, 0x1c9

    .line 100
    .line 101
    const-string v4, "RecentImages.java"

    .line 102
    .line 103
    const-string v5, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 104
    .line 105
    const-string v6, "maybeDeleteOldFiles"

    .line 106
    .line 107
    invoke-interface {v2, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 108
    .line 109
    .line 110
    move-result-object v2

    .line 111
    check-cast v2, Lxhd;

    .line 112
    .line 113
    const-string v3, "Error in maybeDeleteOldFiles - unexpectedly null file path list."

    .line 114
    .line 115
    invoke-interface {v2, v3}, Lxhd;->t(Ljava/lang/String;)V

    .line 116
    .line 117
    .line 118
    goto :goto_2

    .line 119
    :cond_0
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 120
    .line 121
    .line 122
    move-result v4

    .line 123
    const/4 v5, 0x0

    .line 124
    :goto_1
    if-ge v5, v4, :cond_1

    .line 125
    .line 126
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 127
    .line 128
    .line 129
    move-result-object v6

    .line 130
    check-cast v6, Ljava/io/File;

    .line 131
    .line 132
    invoke-static {v6, p0}, Lgtt;->o(Ljava/io/File;Lwyx;)V

    .line 133
    .line 134
    .line 135
    add-int/lit8 v5, v5, 0x1

    .line 136
    .line 137
    goto :goto_1

    .line 138
    :cond_1
    invoke-interface {v1, v2}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 139
    .line 140
    .line 141
    :goto_2
    goto :goto_0

    .line 142
    :cond_2
    if-eqz p2, :cond_5

    .line 143
    .line 144
    invoke-interface {p2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 145
    .line 146
    .line 147
    move-result-object p2

    .line 148
    :goto_3
    invoke-interface {p2}, Ljava/util/Iterator;->hasNext()Z

    .line 149
    .line 150
    .line 151
    move-result v0

    .line 152
    if-eqz v0, :cond_5

    .line 153
    .line 154
    invoke-interface {p2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 155
    .line 156
    .line 157
    move-result-object v0

    .line 158
    check-cast v0, Ljava/io/File;

    .line 159
    .line 160
    if-eqz p1, :cond_3

    .line 161
    .line 162
    invoke-interface {p1, v0}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 163
    .line 164
    .line 165
    move-result v1

    .line 166
    if-nez v1, :cond_4

    .line 167
    .line 168
    :cond_3
    invoke-static {v0, p0}, Lgtt;->o(Ljava/io/File;Lwyx;)V

    .line 169
    .line 170
    .line 171
    :cond_4
    goto :goto_3

    .line 172
    :cond_5
    return-void
.end method

.method private final q(Z)V
    .locals 3

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    new-instance v0, Ljava/util/LinkedHashSet;

    .line 3
    .line 4
    iget-object v1, p0, Lgtt;->k:Ljava/util/Map;

    .line 5
    .line 6
    invoke-interface {v1}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 7
    .line 8
    .line 9
    move-result-object v1

    .line 10
    invoke-direct {v0, v1}, Ljava/util/LinkedHashSet;-><init>(Ljava/util/Collection;)V

    .line 11
    .line 12
    .line 13
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 14
    iget-object v1, p0, Lgtt;->i:Lqzm;

    .line 15
    .line 16
    iget-object v2, p0, Lgtt;->m:Ljava/lang/String;

    .line 17
    .line 18
    invoke-virtual {v1, v2, v0}, Lcgm;->j(Ljava/lang/String;Ljava/util/Set;)V

    .line 19
    .line 20
    .line 21
    if-eqz p1, :cond_0

    .line 22
    .line 23
    iget-object p0, p0, Lgtt;->n:Landroid/app/backup/BackupManager;

    .line 24
    .line 25
    invoke-virtual {p0}, Landroid/app/backup/BackupManager;->dataChanged()V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void

    .line 29
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 30
    throw p1

    .line 31
    :catchall_0
    move-exception p1

    .line 32
    goto :goto_0
.end method


# virtual methods
.method public final b()Lorm;
    .locals 2

    .line 1
    new-instance v0, Ldef;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Ldef;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    iget-object p0, p0, Lnqa;->c:Lycf;

    .line 13
    .line 14
    invoke-static {v0, p0}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    return-object p0
.end method

.method public final e(Z)Ljava/util/List;
    .locals 1
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    invoke-virtual {p0, p1}, Lgtt;->f(Z)Ljava/util/List;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-static {p0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    new-instance p1, Lgja;

    .line 10
    .line 11
    const/16 v0, 0xd

    .line 12
    .line 13
    invoke-direct {p1, v0}, Lgja;-><init>(I)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    new-instance p1, Lfcm;

    .line 21
    .line 22
    const/16 v0, 0x8

    .line 23
    .line 24
    invoke-direct {p1, v0}, Lfcm;-><init>(I)V

    .line 25
    .line 26
    .line 27
    invoke-static {p1}, Lj$/util/stream/Collectors;->toCollection(Ljava/util/function/Supplier;)Lj$/util/stream/Collector;

    .line 28
    .line 29
    .line 30
    move-result-object p1

    .line 31
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Ljava/util/List;

    .line 36
    .line 37
    return-object p0
.end method

.method public final f(Z)Ljava/util/List;
    .locals 16

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    new-instance v0, Ljava/util/ArrayList;

    .line 4
    .line 5
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 6
    .line 7
    .line 8
    monitor-enter p0

    .line 9
    :try_start_0
    iget-object v2, v1, Lgtt;->k:Ljava/util/Map;

    .line 10
    .line 11
    invoke-interface {v2}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 12
    .line 13
    .line 14
    move-result-object v2

    .line 15
    invoke-static {v2}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 16
    .line 17
    .line 18
    move-result-object v2

    .line 19
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_2

    .line 20
    new-instance v3, Lazo;

    .line 21
    .line 22
    invoke-direct {v3}, Lazo;-><init>()V

    .line 23
    .line 24
    .line 25
    invoke-virtual {v2}, Lwyx;->a()Lwyx;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    invoke-interface {v2}, Ljava/util/List;->size()I

    .line 30
    .line 31
    .line 32
    move-result v4

    .line 33
    const/4 v5, 0x0

    .line 34
    move v6, v5

    .line 35
    :goto_0
    if-ge v6, v4, :cond_3

    .line 36
    .line 37
    invoke-interface {v2, v6}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 38
    .line 39
    .line 40
    move-result-object v7

    .line 41
    check-cast v7, Ljava/lang/String;

    .line 42
    .line 43
    sget-object v8, Lgtt;->b:Lwsg;

    .line 44
    .line 45
    invoke-virtual {v8, v7}, Lwsg;->l(Ljava/lang/CharSequence;)Ljava/util/List;

    .line 46
    .line 47
    .line 48
    move-result-object v8

    .line 49
    invoke-static {v8}, Lgtt;->l(Ljava/util/List;)Lgtr;

    .line 50
    .line 51
    .line 52
    move-result-object v9

    .line 53
    const-string v10, "RecentImages.java"

    .line 54
    .line 55
    if-nez v9, :cond_0

    .line 56
    .line 57
    sget-object v7, Lgtt;->a:Lxhg;

    .line 58
    .line 59
    invoke-virtual {v7}, Lxgw;->d()Lxhu;

    .line 60
    .line 61
    .line 62
    move-result-object v7

    .line 63
    check-cast v7, Lxhd;

    .line 64
    .line 65
    const-string v9, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 66
    .line 67
    const-string v11, "getRecentImagesInternal"

    .line 68
    .line 69
    const/16 v12, 0x129

    .line 70
    .line 71
    invoke-interface {v7, v9, v11, v12, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 72
    .line 73
    .line 74
    move-result-object v7

    .line 75
    check-cast v7, Lxhd;

    .line 76
    .line 77
    const-string v9, "Ignoring invalid recent %s"

    .line 78
    .line 79
    invoke-interface {v7, v9, v8}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 80
    .line 81
    .line 82
    goto/16 :goto_3

    .line 83
    .line 84
    :cond_0
    iget-object v8, v9, Lgtr;->a:Lozf;

    .line 85
    .line 86
    invoke-virtual {v8}, Lozf;->r()Ljava/io/File;

    .line 87
    .line 88
    .line 89
    move-result-object v11

    .line 90
    if-eqz p1, :cond_2

    .line 91
    .line 92
    if-eqz v11, :cond_2

    .line 93
    .line 94
    iget-object v12, v1, Lgtt;->h:Landroid/content/Context;

    .line 95
    .line 96
    invoke-virtual {v11}, Ljava/io/File;->exists()Z

    .line 97
    .line 98
    .line 99
    move-result v13

    .line 100
    const-string v14, "ShareContentUtils.java"

    .line 101
    .line 102
    if-nez v13, :cond_1

    .line 103
    .line 104
    sget-object v9, Lgtv;->a:Lxhg;

    .line 105
    .line 106
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 107
    .line 108
    .line 109
    move-result-object v9

    .line 110
    check-cast v9, Lxhd;

    .line 111
    .line 112
    const-string v11, "com/google/android/apps/inputmethod/libs/expression/image/ShareContentUtils"

    .line 113
    .line 114
    const-string v12, "isFileShareable"

    .line 115
    .line 116
    const/16 v13, 0x41

    .line 117
    .line 118
    invoke-interface {v9, v11, v12, v13, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 119
    .line 120
    .line 121
    move-result-object v9

    .line 122
    check-cast v9, Lxhd;

    .line 123
    .line 124
    const-string v11, "File doesn\'t exist"

    .line 125
    .line 126
    invoke-interface {v9, v11}, Lxhd;->t(Ljava/lang/String;)V

    .line 127
    .line 128
    .line 129
    goto :goto_1

    .line 130
    :cond_1
    :try_start_1
    invoke-static {v12, v11}, Lgtv;->a(Landroid/content/Context;Ljava/io/File;)Landroid/net/Uri;
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 131
    .line 132
    .line 133
    goto :goto_2

    .line 134
    :catchall_0
    sget-object v9, Lgtv;->a:Lxhg;

    .line 135
    .line 136
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 137
    .line 138
    .line 139
    move-result-object v9

    .line 140
    check-cast v9, Lxhd;

    .line 141
    .line 142
    const-string v12, "com/google/android/apps/inputmethod/libs/expression/image/ShareContentUtils"

    .line 143
    .line 144
    const-string v13, "isFileShareable"

    .line 145
    .line 146
    const/16 v15, 0x48

    .line 147
    .line 148
    invoke-interface {v9, v12, v13, v15, v14}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 149
    .line 150
    .line 151
    move-result-object v9

    .line 152
    check-cast v9, Lxhd;

    .line 153
    .line 154
    invoke-virtual {v11}, Ljava/io/File;->getAbsolutePath()Ljava/lang/String;

    .line 155
    .line 156
    .line 157
    move-result-object v11

    .line 158
    const-string v12, "File does not below to Gboard\'s ContentProvider %s"

    .line 159
    .line 160
    invoke-interface {v9, v12, v11}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 161
    .line 162
    .line 163
    :goto_1
    sget-object v9, Lgtt;->a:Lxhg;

    .line 164
    .line 165
    invoke-virtual {v9}, Lxgw;->d()Lxhu;

    .line 166
    .line 167
    .line 168
    move-result-object v9

    .line 169
    check-cast v9, Lxhd;

    .line 170
    .line 171
    const-string v11, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 172
    .line 173
    const-string v12, "getRecentImagesInternal"

    .line 174
    .line 175
    const/16 v13, 0x133

    .line 176
    .line 177
    invoke-interface {v9, v11, v12, v13, v10}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 178
    .line 179
    .line 180
    move-result-object v9

    .line 181
    check-cast v9, Lxhd;

    .line 182
    .line 183
    invoke-virtual {v8}, Lozf;->r()Ljava/io/File;

    .line 184
    .line 185
    .line 186
    move-result-object v10

    .line 187
    const-string v11, "Skipped and removing invalid recent image at cache path %s"

    .line 188
    .line 189
    invoke-interface {v9, v11, v10}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 190
    .line 191
    .line 192
    iget-object v8, v8, Lozf;->j:Landroid/net/Uri;

    .line 193
    .line 194
    invoke-virtual {v8}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 195
    .line 196
    .line 197
    move-result-object v8

    .line 198
    invoke-interface {v3, v8, v7}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 199
    .line 200
    .line 201
    goto :goto_3

    .line 202
    :cond_2
    :goto_2
    invoke-virtual {v0, v9}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 203
    .line 204
    .line 205
    :goto_3
    add-int/lit8 v6, v6, 0x1

    .line 206
    .line 207
    goto/16 :goto_0

    .line 208
    .line 209
    :cond_3
    invoke-interface {v3}, Ljava/util/Map;->isEmpty()Z

    .line 210
    .line 211
    .line 212
    move-result v2

    .line 213
    if-nez v2, :cond_6

    .line 214
    .line 215
    monitor-enter p0

    .line 216
    :try_start_2
    invoke-interface {v3}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 217
    .line 218
    .line 219
    move-result-object v2

    .line 220
    invoke-interface {v2}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 221
    .line 222
    .line 223
    move-result-object v2

    .line 224
    move v3, v5

    .line 225
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 226
    .line 227
    .line 228
    move-result v4

    .line 229
    if-eqz v4, :cond_4

    .line 230
    .line 231
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 232
    .line 233
    .line 234
    move-result-object v4

    .line 235
    check-cast v4, Ljava/util/Map$Entry;

    .line 236
    .line 237
    iget-object v6, v1, Lgtt;->k:Ljava/util/Map;

    .line 238
    .line 239
    invoke-interface {v4}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 240
    .line 241
    .line 242
    move-result-object v7

    .line 243
    invoke-interface {v4}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 244
    .line 245
    .line 246
    move-result-object v4

    .line 247
    invoke-static {v6, v7, v4}, Lj$/util/Map$-EL;->remove(Ljava/util/Map;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 248
    .line 249
    .line 250
    move-result v4

    .line 251
    or-int/2addr v3, v4

    .line 252
    goto :goto_4

    .line 253
    :cond_4
    if-eqz v3, :cond_5

    .line 254
    .line 255
    const/4 v2, 0x0

    .line 256
    invoke-direct {v1, v2, v2}, Lgtt;->p(Ljava/util/List;Ljava/util/List;)V

    .line 257
    .line 258
    .line 259
    invoke-direct {v1, v5}, Lgtt;->q(Z)V

    .line 260
    .line 261
    .line 262
    :cond_5
    monitor-exit p0

    .line 263
    goto :goto_6

    .line 264
    :goto_5
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_1

    .line 265
    throw v0

    .line 266
    :catchall_1
    move-exception v0

    .line 267
    goto :goto_5

    .line 268
    :cond_6
    :goto_6
    return-object v0

    .line 269
    :goto_7
    :try_start_3
    monitor-exit p0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 270
    throw v0

    .line 271
    :catchall_2
    move-exception v0

    .line 272
    goto :goto_7
.end method

.method public final declared-synchronized g()V
    .locals 2
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgtt;->k:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v1

    .line 8
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 9
    .line 10
    .line 11
    const/4 v0, 0x0

    .line 12
    invoke-direct {p0, v0, v0}, Lgtt;->p(Ljava/util/List;Ljava/util/List;)V

    .line 13
    .line 14
    .line 15
    iget-object v0, p0, Lgtt;->l:Ljava/util/Map;

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 18
    .line 19
    .line 20
    xor-int/lit8 v1, v1, 0x1

    .line 21
    .line 22
    invoke-direct {p0, v1}, Lgtt;->q(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 23
    .line 24
    .line 25
    monitor-exit p0

    .line 26
    return-void

    .line 27
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 28
    throw v0

    .line 29
    :catchall_0
    move-exception v0

    .line 30
    goto :goto_0
.end method

.method public final declared-synchronized h(Lozf;)V
    .locals 5
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 3
    .line 4
    .line 5
    move-result-object v0

    .line 6
    invoke-virtual {v0}, Lj$/time/Instant;->toEpochMilli()J

    .line 7
    .line 8
    .line 9
    move-result-wide v0

    .line 10
    invoke-static {p1, v0, v1}, Lgtt;->n(Lozf;J)Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    if-nez v0, :cond_0

    .line 15
    .line 16
    sget-object v0, Lgtt;->a:Lxhg;

    .line 17
    .line 18
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    check-cast v0, Lxhd;

    .line 23
    .line 24
    const-string v1, "com/google/android/apps/inputmethod/libs/expression/image/RecentImages"

    .line 25
    .line 26
    const-string v2, "putImage"

    .line 27
    .line 28
    const-string v3, "RecentImages.java"

    .line 29
    .line 30
    const/16 v4, 0x171

    .line 31
    .line 32
    invoke-interface {v0, v1, v2, v4, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object v0

    .line 36
    check-cast v0, Lxhd;

    .line 37
    .line 38
    const-string v1, "Failed to serialize image to recents cache %s"

    .line 39
    .line 40
    invoke-interface {v0, v1, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 41
    .line 42
    .line 43
    monitor-exit p0

    .line 44
    goto :goto_0

    .line 45
    :cond_0
    :try_start_1
    iget-object v1, p1, Lozf;->u:Lwze;

    .line 46
    .line 47
    invoke-virtual {v1}, Lwze;->d()Lwyn;

    .line 48
    .line 49
    .line 50
    move-result-object v1

    .line 51
    invoke-static {v1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 52
    .line 53
    .line 54
    move-result-object v1

    .line 55
    new-instance v2, Lgts;

    .line 56
    .line 57
    const/4 v3, 0x2

    .line 58
    invoke-direct {v2, v3}, Lgts;-><init>(I)V

    .line 59
    .line 60
    .line 61
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    sget-object v2, Lwwd;->a:Lj$/util/stream/Collector;

    .line 66
    .line 67
    invoke-interface {v1, v2}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 68
    .line 69
    .line 70
    move-result-object v1

    .line 71
    check-cast v1, Lwyx;

    .line 72
    .line 73
    iget-object v2, p0, Lgtt;->l:Ljava/util/Map;

    .line 74
    .line 75
    iget-object p1, p1, Lozf;->j:Landroid/net/Uri;

    .line 76
    .line 77
    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 78
    .line 79
    .line 80
    move-result-object v3

    .line 81
    invoke-interface {v2, v3, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 82
    .line 83
    .line 84
    move-result-object v2

    .line 85
    check-cast v2, Lwyx;

    .line 86
    .line 87
    iget-object v3, p0, Lgtt;->k:Ljava/util/Map;

    .line 88
    .line 89
    invoke-virtual {p1}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object p1

    .line 93
    invoke-interface {v3, p1, v0}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 94
    .line 95
    .line 96
    invoke-direct {p0, v1, v2}, Lgtt;->p(Ljava/util/List;Ljava/util/List;)V

    .line 97
    .line 98
    .line 99
    const/4 p1, 0x1

    .line 100
    invoke-direct {p0, p1}, Lgtt;->q(Z)V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 101
    .line 102
    .line 103
    monitor-exit p0

    .line 104
    :goto_0
    return-void

    .line 105
    :goto_1
    :try_start_2
    monitor-exit p0
    :try_end_2
    .catchall {:try_start_2 .. :try_end_2} :catchall_0

    .line 106
    throw p1

    .line 107
    :catchall_0
    move-exception p1

    .line 108
    goto :goto_1
.end method

.method public final declared-synchronized i(Ljava/util/List;)V
    .locals 6
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgtt;->k:Ljava/util/Map;

    .line 3
    .line 4
    new-instance v1, Ljava/util/LinkedHashMap;

    .line 5
    .line 6
    invoke-direct {v1, v0}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

    .line 7
    .line 8
    .line 9
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 10
    .line 11
    .line 12
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    invoke-interface {v1}, Ljava/util/Map;->size()I

    .line 17
    .line 18
    .line 19
    move-result v3

    .line 20
    iget v4, p0, Lgtt;->j:I

    .line 21
    .line 22
    sub-int/2addr v4, v3

    .line 23
    invoke-static {v2, v4}, Ljava/lang/Math;->min(II)I

    .line 24
    .line 25
    .line 26
    move-result v2

    .line 27
    goto :goto_1

    .line 28
    :goto_0
    if-ltz v2, :cond_1

    .line 29
    .line 30
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 31
    .line 32
    .line 33
    move-result-object v3

    .line 34
    check-cast v3, Lozf;

    .line 35
    .line 36
    const-wide/16 v4, 0x0

    .line 37
    .line 38
    invoke-static {v3, v4, v5}, Lgtt;->n(Lozf;J)Ljava/lang/String;

    .line 39
    .line 40
    .line 41
    move-result-object v4

    .line 42
    if-eqz v4, :cond_0

    .line 43
    .line 44
    iget-object v3, v3, Lozf;->j:Landroid/net/Uri;

    .line 45
    .line 46
    invoke-virtual {v3}, Landroid/net/Uri;->toString()Ljava/lang/String;

    .line 47
    .line 48
    .line 49
    move-result-object v3

    .line 50
    invoke-interface {v0, v3, v4}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 51
    .line 52
    .line 53
    :cond_0
    :goto_1
    add-int/lit8 v2, v2, -0x1

    .line 54
    .line 55
    goto :goto_0

    .line 56
    :cond_1
    invoke-interface {v0, v1}, Ljava/util/Map;->putAll(Ljava/util/Map;)V

    .line 57
    .line 58
    .line 59
    const/4 p1, 0x0

    .line 60
    invoke-direct {p0, p1}, Lgtt;->q(Z)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 61
    .line 62
    .line 63
    monitor-exit p0

    .line 64
    return-void

    .line 65
    :goto_2
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 66
    throw p1

    .line 67
    :catchall_0
    move-exception p1

    .line 68
    goto :goto_2
.end method

.method public final declared-synchronized j()Z
    .locals 1
    .annotation runtime Ljava/lang/Deprecated;
    .end annotation

    .line 1
    monitor-enter p0

    .line 2
    :try_start_0
    iget-object v0, p0, Lgtt;->k:Ljava/util/Map;

    .line 3
    .line 4
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 5
    .line 6
    .line 7
    move-result v0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 8
    monitor-exit p0

    .line 9
    return v0

    .line 10
    :goto_0
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 11
    throw v0

    .line 12
    :catchall_0
    move-exception v0

    .line 13
    goto :goto_0
.end method
