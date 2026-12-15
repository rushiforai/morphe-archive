.class public final Lkix;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field public static final synthetic a:I

.field private static final b:Lxhg;

.field private static final c:Lzmz;


# instance fields
.field private final d:Lsda;

.field private final e:Ljava/util/Set;

.field private f:Lzmx;

.field private g:Lscx;

.field private final h:Lscn;

.field private final i:Lkvl;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/trainingcache/ramblermaterializer/RamblerVoiceMaterializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lkix;->b:Lxhg;

    .line 8
    .line 9
    sget-object v0, Lzmz;->a:Lzmz;

    .line 10
    .line 11
    sput-object v0, Lkix;->c:Lzmz;

    .line 12
    .line 13
    return-void
.end method

.method public constructor <init>(Lscn;Lmph;)V
    .locals 2

    .line 1
    new-instance v0, Lkvl;

    .line 2
    .line 3
    invoke-direct {v0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    new-instance v1, Ljava/util/HashSet;

    .line 10
    .line 11
    invoke-direct {v1}, Ljava/util/HashSet;-><init>()V

    .line 12
    .line 13
    .line 14
    iput-object v1, p0, Lkix;->e:Ljava/util/Set;

    .line 15
    .line 16
    sget-object v1, Lzmx;->a:Lzmx;

    .line 17
    .line 18
    iput-object v1, p0, Lkix;->f:Lzmx;

    .line 19
    .line 20
    iput-object p1, p0, Lkix;->h:Lscn;

    .line 21
    .line 22
    new-instance p1, Lsda;

    .line 23
    .line 24
    invoke-direct {p1, p2}, Lscd;-><init>(Lmph;)V

    .line 25
    .line 26
    .line 27
    iput-object p1, p0, Lkix;->d:Lsda;

    .line 28
    .line 29
    iput-object v0, p0, Lkix;->i:Lkvl;

    .line 30
    .line 31
    return-void
.end method

.method private static f(Laawg;)Lzmx;
    .locals 7

    .line 1
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    sget-object v1, Lzmx;->a:Lzmx;

    .line 6
    .line 7
    invoke-static {v1, p0, v0}, Laaxe;->v(Laaxe;Laawg;Laawt;)Laaxe;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Lzmx;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :catch_0
    move-exception v0

    .line 15
    move-object p0, v0

    .line 16
    move-object v6, p0

    .line 17
    sget-object p0, Lkix;->b:Lxhg;

    .line 18
    .line 19
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    const/16 v4, 0x16b

    .line 24
    .line 25
    const-string v5, "RamblerVoiceMaterializer.java"

    .line 26
    .line 27
    const-string v1, "Failed to parse RamblerVoiceCriteria, using defaults."

    .line 28
    .line 29
    const-string v2, "com/google/android/apps/inputmethod/libs/trainingcache/ramblermaterializer/RamblerVoiceMaterializer"

    .line 30
    .line 31
    const-string v3, "parseCriteriaValue"

    .line 32
    .line 33
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 34
    .line 35
    .line 36
    sget-object p0, Lzmx;->a:Lzmx;

    .line 37
    .line 38
    :goto_0
    return-object p0
.end method

.method private static g(Lzmy;)Ljava/lang/String;
    .locals 3

    .line 1
    iget-object v0, p0, Lzmy;->g:Ljava/lang/String;

    .line 2
    .line 3
    iget-object v1, p0, Lzmy;->h:Ljava/lang/String;

    .line 4
    .line 5
    iget-object p0, p0, Lzmy;->i:Ljava/lang/String;

    .line 6
    .line 7
    new-instance v2, Ljava/lang/StringBuilder;

    .line 8
    .line 9
    invoke-direct {v2}, Ljava/lang/StringBuilder;-><init>()V

    .line 10
    .line 11
    .line 12
    invoke-virtual {v2, v0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 13
    .line 14
    .line 15
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2, p0}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 19
    .line 20
    .line 21
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method private final h(J)Ljava/util/List;
    .locals 4

    .line 1
    :try_start_0
    iget-object p0, p0, Lkix;->h:Lscn;

    .line 2
    .line 3
    sget-object v0, Lsac;->e:Lsac;

    .line 4
    .line 5
    invoke-virtual {p0, v0, p1, p2}, Lscn;->j(Lrdg;J)Ljava/util/List;

    .line 6
    .line 7
    .line 8
    move-result-object p0
    :try_end_0
    .catch Landroid/database/sqlite/SQLiteBlobTooBigException; {:try_start_0 .. :try_end_0} :catch_0

    .line 9
    goto :goto_0

    .line 10
    :catch_0
    move-exception p0

    .line 11
    sget-object v0, Lkix;->b:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lxhd;

    .line 18
    .line 19
    invoke-interface {v0, p0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    check-cast p0, Lxhd;

    .line 24
    .line 25
    const/16 v0, 0x10e

    .line 26
    .line 27
    const-string v1, "RamblerVoiceMaterializer.java"

    .line 28
    .line 29
    const-string v2, "com/google/android/apps/inputmethod/libs/trainingcache/ramblermaterializer/RamblerVoiceMaterializer"

    .line 30
    .line 31
    const-string v3, "getInputActionCollections"

    .line 32
    .line 33
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p0

    .line 37
    check-cast p0, Lxhd;

    .line 38
    .line 39
    const-string v0, "Skipping session %d: its input_action_collection row is too big to read."

    .line 40
    .line 41
    invoke-interface {p0, v0, p1, p2}, Lxhd;->v(Ljava/lang/String;J)V

    .line 42
    .line 43
    .line 44
    sget-object p0, Lxed;->a:Lwyx;

    .line 45
    .line 46
    :goto_0
    return-object p0
.end method

.method private static i(Ljava/lang/String;)Laeir;
    .locals 2

    .line 1
    sget-object v0, Laeir;->a:Laeir;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Laeio;->a:Laeio;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-static {p0}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    invoke-virtual {v1, p0}, Laawz;->dd(Laawg;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Laawz;->O()V

    .line 21
    .line 22
    .line 23
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 24
    .line 25
    check-cast p0, Laeir;

    .line 26
    .line 27
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 28
    .line 29
    .line 30
    move-result-object v1

    .line 31
    check-cast v1, Laeio;

    .line 32
    .line 33
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 34
    .line 35
    .line 36
    iput-object v1, p0, Laeir;->c:Ljava/lang/Object;

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    iput v1, p0, Laeir;->b:I

    .line 40
    .line 41
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    check-cast p0, Laeir;

    .line 46
    .line 47
    return-object p0
.end method

.method private static j(J)Laeir;
    .locals 2

    .line 1
    sget-object v0, Laeir;->a:Laeir;

    .line 2
    .line 3
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sget-object v1, Laeiw;->a:Laeiw;

    .line 8
    .line 9
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 10
    .line 11
    .line 12
    move-result-object v1

    .line 13
    invoke-virtual {v1, p0, p1}, Laawz;->dh(J)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0}, Laawz;->O()V

    .line 17
    .line 18
    .line 19
    iget-object p0, v0, Laawz;->b:Laaxe;

    .line 20
    .line 21
    check-cast p0, Laeir;

    .line 22
    .line 23
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    check-cast p1, Laeiw;

    .line 28
    .line 29
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iput-object p1, p0, Laeir;->c:Ljava/lang/Object;

    .line 33
    .line 34
    const/4 p1, 0x3

    .line 35
    iput p1, p0, Laeir;->b:I

    .line 36
    .line 37
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    check-cast p0, Laeir;

    .line 42
    .line 43
    return-object p0
.end method

.method private static final k(JLjava/util/List;)Ljava/lang/String;
    .locals 6

    .line 1
    const-string v0, "applyInputActions"

    .line 2
    .line 3
    const-string v1, "com/google/android/apps/inputmethod/libs/trainingcache/ramblermaterializer/RamblerVoiceMaterializer"

    .line 4
    .line 5
    sget-object v2, Lzcn;->a:Lzcn;

    .line 6
    .line 7
    invoke-virtual {v2}, Laaxe;->n()Laawz;

    .line 8
    .line 9
    .line 10
    move-result-object v2

    .line 11
    invoke-virtual {v2}, Laawz;->O()V

    .line 12
    .line 13
    .line 14
    iget-object v3, v2, Laawz;->b:Laaxe;

    .line 15
    .line 16
    check-cast v3, Lzcn;

    .line 17
    .line 18
    iget v4, v3, Lzcn;->b:I

    .line 19
    .line 20
    or-int/lit8 v4, v4, 0x1

    .line 21
    .line 22
    iput v4, v3, Lzcn;->b:I

    .line 23
    .line 24
    iput-wide p0, v3, Lzcn;->c:J

    .line 25
    .line 26
    invoke-virtual {v2, p2}, Laawz;->bO(Ljava/lang/Iterable;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {v2}, Laawz;->J()Laaxe;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    check-cast p2, Lzcn;

    .line 34
    .line 35
    const-string v2, "RamblerVoiceMaterializer.java"

    .line 36
    .line 37
    const/4 v3, 0x0

    .line 38
    :try_start_0
    invoke-virtual {p2}, Laavp;->j()[B

    .line 39
    .line 40
    .line 41
    move-result-object p2

    .line 42
    invoke-static {p2}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nativeutils/InputProcessUtils;->applyInputActions([B)[B

    .line 43
    .line 44
    .line 45
    move-result-object p2

    .line 46
    if-eqz p2, :cond_3

    .line 47
    .line 48
    array-length v4, p2

    .line 49
    if-eqz v4, :cond_3

    .line 50
    .line 51
    invoke-static {}, Laawt;->a()Laawt;

    .line 52
    .line 53
    .line 54
    move-result-object v4

    .line 55
    sget-object v5, Lzcp;->a:Lzcp;

    .line 56
    .line 57
    invoke-static {v5, p2, v4}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 58
    .line 59
    .line 60
    move-result-object p2

    .line 61
    check-cast p2, Lzcp;

    .line 62
    .line 63
    iget-object v4, p2, Lzcp;->b:Lzcu;

    .line 64
    .line 65
    if-nez v4, :cond_0

    .line 66
    .line 67
    sget-object v4, Lzcu;->a:Lzcu;

    .line 68
    .line 69
    :cond_0
    iget-boolean v4, v4, Lzcu;->b:Z

    .line 70
    .line 71
    if-eqz v4, :cond_1

    .line 72
    .line 73
    iget-object v3, p2, Lzcp;->c:Ljava/lang/String;

    .line 74
    .line 75
    goto :goto_1

    .line 76
    :cond_1
    sget-object v4, Lkix;->b:Lxhg;

    .line 77
    .line 78
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 79
    .line 80
    .line 81
    move-result-object v4

    .line 82
    check-cast v4, Lxhd;

    .line 83
    .line 84
    const/16 v5, 0x191

    .line 85
    .line 86
    invoke-interface {v4, v1, v0, v5, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 87
    .line 88
    .line 89
    move-result-object v4

    .line 90
    check-cast v4, Lxhd;

    .line 91
    .line 92
    const-string v5, "Failed to apply input actions for session %d: %s"

    .line 93
    .line 94
    iget-object p2, p2, Lzcp;->b:Lzcu;

    .line 95
    .line 96
    if-nez p2, :cond_2

    .line 97
    .line 98
    sget-object p2, Lzcu;->a:Lzcu;

    .line 99
    .line 100
    :cond_2
    iget-object p2, p2, Lzcu;->c:Ljava/lang/String;

    .line 101
    .line 102
    invoke-interface {v4, v5, p0, p1, p2}, Lxhd;->E(Ljava/lang/String;JLjava/lang/Object;)V
    :try_end_0
    .catch Ljava/lang/NoSuchMethodException; {:try_start_0 .. :try_end_0} :catch_2
    .catch Ljava/lang/LinkageError; {:try_start_0 .. :try_end_0} :catch_1
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 103
    .line 104
    .line 105
    goto :goto_1

    .line 106
    :catch_0
    move-exception p2

    .line 107
    goto :goto_0

    .line 108
    :catch_1
    move-exception p2

    .line 109
    goto :goto_0

    .line 110
    :catch_2
    move-exception p2

    .line 111
    :goto_0
    sget-object v4, Lkix;->b:Lxhg;

    .line 112
    .line 113
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 114
    .line 115
    .line 116
    move-result-object v4

    .line 117
    check-cast v4, Lxhd;

    .line 118
    .line 119
    invoke-interface {v4, p2}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 120
    .line 121
    .line 122
    move-result-object p2

    .line 123
    check-cast p2, Lxhd;

    .line 124
    .line 125
    const/16 v4, 0x195

    .line 126
    .line 127
    invoke-interface {p2, v1, v0, v4, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 128
    .line 129
    .line 130
    move-result-object p2

    .line 131
    check-cast p2, Lxhd;

    .line 132
    .line 133
    const-string v0, "Failed to apply input actions for session %d"

    .line 134
    .line 135
    invoke-interface {p2, v0, p0, p1}, Lxhd;->v(Ljava/lang/String;J)V

    .line 136
    .line 137
    .line 138
    :cond_3
    :goto_1
    return-object v3
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 28

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    :goto_0
    iget-object v0, v1, Lkix;->g:Lscx;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    const/4 v3, 0x4

    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    :goto_1
    invoke-interface {v0}, Lscx;->hasNext()Z

    .line 10
    .line 11
    .line 12
    move-result v5

    .line 13
    if-eqz v5, :cond_4

    .line 14
    .line 15
    invoke-interface {v0}, Lscx;->next()Ljava/lang/Object;

    .line 16
    .line 17
    .line 18
    move-result-object v5

    .line 19
    check-cast v5, Lscw;

    .line 20
    .line 21
    iget-object v6, v5, Lscw;->d:Lrdp;

    .line 22
    .line 23
    const-string v7, "__input_view_session_id"

    .line 24
    .line 25
    const-wide/16 v8, 0x0

    .line 26
    .line 27
    invoke-virtual {v6, v7, v8, v9}, Lrdp;->a(Ljava/lang/String;J)J

    .line 28
    .line 29
    .line 30
    move-result-wide v10

    .line 31
    cmp-long v6, v10, v8

    .line 32
    .line 33
    if-nez v6, :cond_0

    .line 34
    .line 35
    iget-wide v5, v5, Lscw;->b:J

    .line 36
    .line 37
    new-instance v0, Lkiw;

    .line 38
    .line 39
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 40
    .line 41
    .line 42
    move-result-object v5

    .line 43
    invoke-static {v5}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 44
    .line 45
    .line 46
    move-result-object v5

    .line 47
    invoke-direct {v0, v8, v9, v5}, Lkiw;-><init>(JLwyx;)V

    .line 48
    .line 49
    .line 50
    move-object v5, v0

    .line 51
    goto :goto_4

    .line 52
    :cond_0
    iget-object v6, v1, Lkix;->e:Ljava/util/Set;

    .line 53
    .line 54
    invoke-static {v10, v11}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 55
    .line 56
    .line 57
    move-result-object v8

    .line 58
    invoke-interface {v6, v8}, Ljava/util/Set;->add(Ljava/lang/Object;)Z

    .line 59
    .line 60
    .line 61
    move-result v6

    .line 62
    if-eqz v6, :cond_3

    .line 63
    .line 64
    new-instance v0, Lwys;

    .line 65
    .line 66
    invoke-direct {v0, v3}, Lwym;-><init>(I)V

    .line 67
    .line 68
    .line 69
    iget-object v6, v1, Lkix;->h:Lscn;

    .line 70
    .line 71
    sget-object v8, Lsac;->k:Lsac;

    .line 72
    .line 73
    sget-object v9, Lrdz;->a:Lrdz;

    .line 74
    .line 75
    invoke-static {v10, v11}, Ljava/lang/String;->valueOf(J)Ljava/lang/String;

    .line 76
    .line 77
    .line 78
    move-result-object v12

    .line 79
    filled-new-array {v12}, [Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v12

    .line 83
    invoke-static {v7, v9, v12}, Lrea;->b(Ljava/lang/String;Lrdz;[Ljava/lang/String;)Laalq;

    .line 84
    .line 85
    .line 86
    move-result-object v7

    .line 87
    invoke-virtual {v7, v2}, Laalq;->j(Z)V

    .line 88
    .line 89
    .line 90
    new-instance v9, Lrea;

    .line 91
    .line 92
    invoke-direct {v9, v7}, Lrea;-><init>(Laalq;)V

    .line 93
    .line 94
    .line 95
    invoke-virtual {v6, v8, v9}, Lscn;->f(Lrdg;Lrea;)Lscx;

    .line 96
    .line 97
    .line 98
    move-result-object v6

    .line 99
    :goto_2
    :try_start_0
    invoke-interface {v6}, Lscx;->hasNext()Z

    .line 100
    .line 101
    .line 102
    move-result v7

    .line 103
    if-eqz v7, :cond_1

    .line 104
    .line 105
    invoke-interface {v6}, Lscx;->next()Ljava/lang/Object;

    .line 106
    .line 107
    .line 108
    move-result-object v7

    .line 109
    check-cast v7, Lscw;

    .line 110
    .line 111
    iget-wide v7, v7, Lscw;->b:J

    .line 112
    .line 113
    invoke-static {v7, v8}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 114
    .line 115
    .line 116
    move-result-object v7

    .line 117
    invoke-virtual {v0, v7}, Lwys;->h(Ljava/lang/Object;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 118
    .line 119
    .line 120
    goto :goto_2

    .line 121
    :cond_1
    invoke-interface {v6}, Lscx;->close()V

    .line 122
    .line 123
    .line 124
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 125
    .line 126
    .line 127
    move-result-object v0

    .line 128
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 129
    .line 130
    .line 131
    move-result v6

    .line 132
    if-eqz v6, :cond_2

    .line 133
    .line 134
    iget-wide v5, v5, Lscw;->b:J

    .line 135
    .line 136
    invoke-static {v5, v6}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 141
    .line 142
    .line 143
    move-result-object v0

    .line 144
    :cond_2
    new-instance v5, Lkiw;

    .line 145
    .line 146
    invoke-direct {v5, v10, v11, v0}, Lkiw;-><init>(JLwyx;)V

    .line 147
    .line 148
    .line 149
    goto :goto_4

    .line 150
    :catchall_0
    move-exception v0

    .line 151
    move-object v1, v0

    .line 152
    :try_start_1
    invoke-interface {v6}, Lscx;->close()V
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_1

    .line 153
    .line 154
    .line 155
    goto :goto_3

    .line 156
    :catchall_1
    move-exception v0

    .line 157
    invoke-virtual {v1, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 158
    .line 159
    .line 160
    :goto_3
    throw v1

    .line 161
    :cond_3
    goto/16 :goto_1

    .line 162
    .line 163
    :cond_4
    const/4 v5, 0x0

    .line 164
    :goto_4
    if-eqz v5, :cond_16

    .line 165
    .line 166
    new-instance v6, Lwys;

    .line 167
    .line 168
    invoke-direct {v6, v3}, Lwym;-><init>(I)V

    .line 169
    .line 170
    .line 171
    new-instance v7, Ljava/util/ArrayList;

    .line 172
    .line 173
    invoke-direct {v7}, Ljava/util/ArrayList;-><init>()V

    .line 174
    .line 175
    .line 176
    move v0, v2

    .line 177
    :goto_5
    iget-object v8, v5, Lkiw;->b:Lwyx;

    .line 178
    .line 179
    move-object v9, v8

    .line 180
    check-cast v9, Lxed;

    .line 181
    .line 182
    iget v9, v9, Lxed;->d:I

    .line 183
    .line 184
    if-ge v0, v9, :cond_5

    .line 185
    .line 186
    invoke-interface {v8, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 187
    .line 188
    .line 189
    move-result-object v8

    .line 190
    check-cast v8, Ljava/lang/Long;

    .line 191
    .line 192
    invoke-virtual {v8}, Ljava/lang/Long;->longValue()J

    .line 193
    .line 194
    .line 195
    move-result-wide v8

    .line 196
    iget-object v10, v1, Lkix;->h:Lscn;

    .line 197
    .line 198
    new-instance v11, Ljava/util/ArrayList;

    .line 199
    .line 200
    sget-object v12, Lsac;->j:Lsac;

    .line 201
    .line 202
    invoke-virtual {v10, v12, v8, v9}, Lscn;->j(Lrdg;J)Ljava/util/List;

    .line 203
    .line 204
    .line 205
    move-result-object v8

    .line 206
    invoke-direct {v11, v8}, Ljava/util/ArrayList;-><init>(Ljava/util/Collection;)V

    .line 207
    .line 208
    .line 209
    new-instance v8, Lgbz;

    .line 210
    .line 211
    const/4 v9, 0x7

    .line 212
    invoke-direct {v8, v9}, Lgbz;-><init>(I)V

    .line 213
    .line 214
    .line 215
    invoke-static {v8}, Lj$/util/Comparator$-CC;->comparingInt(Ljava/util/function/ToIntFunction;)Ljava/util/Comparator;

    .line 216
    .line 217
    .line 218
    move-result-object v8

    .line 219
    new-instance v9, Lkdb;

    .line 220
    .line 221
    const/16 v10, 0x10

    .line 222
    .line 223
    invoke-direct {v9, v10}, Lkdb;-><init>(I)V

    .line 224
    .line 225
    .line 226
    invoke-static {v8, v9}, Lj$/util/Comparator$-EL;->thenComparing(Ljava/util/Comparator;Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 227
    .line 228
    .line 229
    move-result-object v8

    .line 230
    invoke-static {v11, v8}, Lj$/util/List$-EL;->sort(Ljava/util/List;Ljava/util/Comparator;)V

    .line 231
    .line 232
    .line 233
    invoke-interface {v7, v11}, Ljava/util/List;->addAll(Ljava/util/Collection;)Z

    .line 234
    .line 235
    .line 236
    add-int/lit8 v0, v0, 0x1

    .line 237
    .line 238
    goto :goto_5

    .line 239
    :cond_5
    invoke-interface {v7}, Ljava/util/List;->isEmpty()Z

    .line 240
    .line 241
    .line 242
    move-result v0

    .line 243
    if-eqz v0, :cond_6

    .line 244
    .line 245
    sget-object v0, Lxed;->a:Lwyx;

    .line 246
    .line 247
    goto/16 :goto_10

    .line 248
    .line 249
    :cond_6
    new-instance v10, Lwys;

    .line 250
    .line 251
    invoke-direct {v10, v3}, Lwym;-><init>(I)V

    .line 252
    .line 253
    .line 254
    move v0, v2

    .line 255
    :goto_6
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 256
    .line 257
    .line 258
    move-result v11

    .line 259
    if-ge v0, v11, :cond_14

    .line 260
    .line 261
    invoke-interface {v7, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 262
    .line 263
    .line 264
    move-result-object v11

    .line 265
    check-cast v11, Lscw;

    .line 266
    .line 267
    add-int/lit8 v12, v0, 0x1

    .line 268
    .line 269
    invoke-interface {v7}, Ljava/util/List;->size()I

    .line 270
    .line 271
    .line 272
    move-result v13

    .line 273
    if-ge v12, v13, :cond_7

    .line 274
    .line 275
    invoke-interface {v7, v12}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 276
    .line 277
    .line 278
    move-result-object v13

    .line 279
    check-cast v13, Lscw;

    .line 280
    .line 281
    invoke-virtual {v13}, Lscw;->b()Laayi;

    .line 282
    .line 283
    .line 284
    move-result-object v13

    .line 285
    check-cast v13, Lzmy;

    .line 286
    .line 287
    invoke-static {v13}, Lkix;->g(Lzmy;)Ljava/lang/String;

    .line 288
    .line 289
    .line 290
    move-result-object v13

    .line 291
    const/4 v3, 0x3

    .line 292
    goto/16 :goto_b

    .line 293
    .line 294
    :cond_7
    iget-wide v2, v11, Lscw;->b:J

    .line 295
    .line 296
    add-int/lit8 v16, v9, -0x1

    .line 297
    .line 298
    move/from16 v13, v16

    .line 299
    .line 300
    :goto_7
    if-ltz v13, :cond_b

    .line 301
    .line 302
    invoke-virtual {v8, v13}, Lwyx;->get(I)Ljava/lang/Object;

    .line 303
    .line 304
    .line 305
    move-result-object v16

    .line 306
    check-cast v16, Ljava/lang/Long;

    .line 307
    .line 308
    invoke-virtual/range {v16 .. v16}, Ljava/lang/Long;->longValue()J

    .line 309
    .line 310
    .line 311
    move-result-wide v14

    .line 312
    new-instance v4, Ljava/util/ArrayList;

    .line 313
    .line 314
    invoke-direct {v4}, Ljava/util/ArrayList;-><init>()V

    .line 315
    .line 316
    .line 317
    invoke-direct {v1, v14, v15}, Lkix;->h(J)Ljava/util/List;

    .line 318
    .line 319
    .line 320
    move-result-object v17

    .line 321
    invoke-interface/range {v17 .. v17}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 322
    .line 323
    .line 324
    move-result-object v17

    .line 325
    :goto_8
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->hasNext()Z

    .line 326
    .line 327
    .line 328
    move-result v18

    .line 329
    if-eqz v18, :cond_9

    .line 330
    .line 331
    invoke-interface/range {v17 .. v17}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 332
    .line 333
    .line 334
    move-result-object v18

    .line 335
    check-cast v18, Lscw;

    .line 336
    .line 337
    invoke-virtual/range {v18 .. v18}, Lscw;->b()Laayi;

    .line 338
    .line 339
    .line 340
    move-result-object v18

    .line 341
    move-wide/from16 v19, v2

    .line 342
    .line 343
    move-object/from16 v2, v18

    .line 344
    .line 345
    check-cast v2, Lzct;

    .line 346
    .line 347
    iget-object v2, v2, Lzct;->b:Laaxu;

    .line 348
    .line 349
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 350
    .line 351
    .line 352
    move-result-object v2

    .line 353
    :goto_9
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 354
    .line 355
    .line 356
    move-result v3

    .line 357
    if-eqz v3, :cond_8

    .line 358
    .line 359
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 360
    .line 361
    .line 362
    move-result-object v3

    .line 363
    check-cast v3, Lzcs;

    .line 364
    .line 365
    iget-object v3, v3, Lzcs;->c:Laawg;

    .line 366
    .line 367
    invoke-interface {v4, v3}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 368
    .line 369
    .line 370
    goto :goto_9

    .line 371
    :cond_8
    move-wide/from16 v2, v19

    .line 372
    .line 373
    goto :goto_8

    .line 374
    :cond_9
    move-wide/from16 v19, v2

    .line 375
    .line 376
    invoke-interface {v4}, Ljava/util/List;->isEmpty()Z

    .line 377
    .line 378
    .line 379
    move-result v2

    .line 380
    if-nez v2, :cond_a

    .line 381
    .line 382
    invoke-static {v14, v15, v4}, Lkix;->k(JLjava/util/List;)Ljava/lang/String;

    .line 383
    .line 384
    .line 385
    move-result-object v2

    .line 386
    if-nez v2, :cond_c

    .line 387
    .line 388
    :cond_a
    cmp-long v2, v14, v19

    .line 389
    .line 390
    if-eqz v2, :cond_b

    .line 391
    .line 392
    add-int/lit8 v13, v13, -0x1

    .line 393
    .line 394
    move-wide/from16 v2, v19

    .line 395
    .line 396
    goto :goto_7

    .line 397
    :cond_b
    const/4 v2, 0x0

    .line 398
    :cond_c
    if-nez v2, :cond_d

    .line 399
    .line 400
    const/4 v3, 0x2

    .line 401
    goto :goto_a

    .line 402
    :cond_d
    const/4 v3, 0x4

    .line 403
    :goto_a
    invoke-static {v2}, Lwcs;->bF(Ljava/lang/String;)Ljava/lang/String;

    .line 404
    .line 405
    .line 406
    move-result-object v13

    .line 407
    :goto_b
    iget-wide v14, v5, Lkiw;->a:J

    .line 408
    .line 409
    invoke-virtual {v11}, Lscw;->b()Laayi;

    .line 410
    .line 411
    .line 412
    move-result-object v2

    .line 413
    check-cast v2, Lzmy;

    .line 414
    .line 415
    iget-object v4, v2, Lzmy;->g:Ljava/lang/String;

    .line 416
    .line 417
    invoke-virtual {v4}, Ljava/lang/String;->length()I

    .line 418
    .line 419
    .line 420
    move-result v4

    .line 421
    move/from16 v17, v3

    .line 422
    .line 423
    iget-object v3, v2, Lzmy;->h:Ljava/lang/String;

    .line 424
    .line 425
    invoke-virtual {v3}, Ljava/lang/String;->length()I

    .line 426
    .line 427
    .line 428
    move-result v3

    .line 429
    add-int/2addr v3, v4

    .line 430
    sget-object v18, Laeiu;->a:Laeiu;

    .line 431
    .line 432
    move-object/from16 v19, v5

    .line 433
    .line 434
    invoke-virtual/range {v18 .. v18}, Laaxe;->n()Laawz;

    .line 435
    .line 436
    .line 437
    move-result-object v5

    .line 438
    move-object/from16 v18, v7

    .line 439
    .line 440
    sget-object v7, Lkix;->c:Lzmz;

    .line 441
    .line 442
    move-object/from16 v20, v8

    .line 443
    .line 444
    iget-object v8, v7, Lzmz;->b:Ljava/lang/String;

    .line 445
    .line 446
    invoke-static {v14, v15}, Lkix;->j(J)Laeir;

    .line 447
    .line 448
    .line 449
    move-result-object v14

    .line 450
    invoke-virtual {v5, v8, v14}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 451
    .line 452
    .line 453
    iget-object v8, v7, Lzmz;->c:Ljava/lang/String;

    .line 454
    .line 455
    int-to-long v14, v0

    .line 456
    invoke-static {v14, v15}, Lkix;->j(J)Laeir;

    .line 457
    .line 458
    .line 459
    move-result-object v0

    .line 460
    invoke-virtual {v5, v8, v0}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 461
    .line 462
    .line 463
    iget-object v0, v7, Lzmz;->d:Ljava/lang/String;

    .line 464
    .line 465
    invoke-static {v2}, Lkix;->g(Lzmy;)Ljava/lang/String;

    .line 466
    .line 467
    .line 468
    move-result-object v8

    .line 469
    invoke-static {v8}, Lkix;->i(Ljava/lang/String;)Laeir;

    .line 470
    .line 471
    .line 472
    move-result-object v8

    .line 473
    invoke-virtual {v5, v0, v8}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 474
    .line 475
    .line 476
    iget-object v0, v7, Lzmz;->e:Ljava/lang/String;

    .line 477
    .line 478
    int-to-long v14, v4

    .line 479
    invoke-static {v14, v15}, Lkix;->j(J)Laeir;

    .line 480
    .line 481
    .line 482
    move-result-object v4

    .line 483
    invoke-virtual {v5, v0, v4}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 484
    .line 485
    .line 486
    iget-object v0, v7, Lzmz;->f:Ljava/lang/String;

    .line 487
    .line 488
    int-to-long v3, v3

    .line 489
    invoke-static {v3, v4}, Lkix;->j(J)Laeir;

    .line 490
    .line 491
    .line 492
    move-result-object v3

    .line 493
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 494
    .line 495
    .line 496
    iget-object v0, v7, Lzmz;->g:Ljava/lang/String;

    .line 497
    .line 498
    iget-object v3, v2, Lzmy;->f:Ljava/lang/String;

    .line 499
    .line 500
    invoke-static {v3}, Lkix;->i(Ljava/lang/String;)Laeir;

    .line 501
    .line 502
    .line 503
    move-result-object v3

    .line 504
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 505
    .line 506
    .line 507
    iget-object v0, v7, Lzmz;->h:Ljava/lang/String;

    .line 508
    .line 509
    iget v3, v2, Lzmy;->e:I

    .line 510
    .line 511
    int-to-long v3, v3

    .line 512
    invoke-static {v3, v4}, Lkix;->j(J)Laeir;

    .line 513
    .line 514
    .line 515
    move-result-object v3

    .line 516
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 517
    .line 518
    .line 519
    iget-object v0, v7, Lzmz;->i:Ljava/lang/String;

    .line 520
    .line 521
    iget-object v3, v2, Lzmy;->m:Ljava/lang/String;

    .line 522
    .line 523
    invoke-static {v3}, Lkix;->i(Ljava/lang/String;)Laeir;

    .line 524
    .line 525
    .line 526
    move-result-object v3

    .line 527
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 528
    .line 529
    .line 530
    iget-object v0, v7, Lzmz;->k:Ljava/lang/String;

    .line 531
    .line 532
    iget-object v3, v2, Lzmy;->d:Ljava/lang/String;

    .line 533
    .line 534
    invoke-static {v3}, Lkix;->i(Ljava/lang/String;)Laeir;

    .line 535
    .line 536
    .line 537
    move-result-object v3

    .line 538
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 539
    .line 540
    .line 541
    iget-object v0, v7, Lzmz;->l:Ljava/lang/String;

    .line 542
    .line 543
    invoke-static {v13}, Lkix;->i(Ljava/lang/String;)Laeir;

    .line 544
    .line 545
    .line 546
    move-result-object v3

    .line 547
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 548
    .line 549
    .line 550
    iget-object v0, v7, Lzmz;->m:Ljava/lang/String;

    .line 551
    .line 552
    invoke-static/range {v17 .. v17}, La;->ap(I)I

    .line 553
    .line 554
    .line 555
    move-result v3

    .line 556
    int-to-long v3, v3

    .line 557
    invoke-static {v3, v4}, Lkix;->j(J)Laeir;

    .line 558
    .line 559
    .line 560
    move-result-object v3

    .line 561
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 562
    .line 563
    .line 564
    iget-object v0, v7, Lzmz;->n:Ljava/lang/String;

    .line 565
    .line 566
    iget v3, v2, Lzmy;->o:I

    .line 567
    .line 568
    invoke-static {v3}, La;->au(I)I

    .line 569
    .line 570
    .line 571
    move-result v3

    .line 572
    const/4 v4, 0x1

    .line 573
    if-nez v3, :cond_e

    .line 574
    .line 575
    move v3, v4

    .line 576
    :cond_e
    invoke-static {v3}, La;->ap(I)I

    .line 577
    .line 578
    .line 579
    move-result v3

    .line 580
    int-to-long v7, v3

    .line 581
    invoke-static {v7, v8}, Lkix;->j(J)Laeir;

    .line 582
    .line 583
    .line 584
    move-result-object v3

    .line 585
    invoke-virtual {v5, v0, v3}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 586
    .line 587
    .line 588
    iget-object v0, v11, Lscw;->a:Lj$/time/Instant;

    .line 589
    .line 590
    invoke-static {v5, v0}, Lsdb;->i(Laawz;Lj$/time/Instant;)V

    .line 591
    .line 592
    .line 593
    iget-object v0, v1, Lkix;->f:Lzmx;

    .line 594
    .line 595
    iget-boolean v0, v0, Lzmx;->d:Z

    .line 596
    .line 597
    if-eqz v0, :cond_11

    .line 598
    .line 599
    iget v0, v2, Lzmy;->n:I

    .line 600
    .line 601
    invoke-static {v0}, La;->au(I)I

    .line 602
    .line 603
    .line 604
    move-result v0

    .line 605
    if-eqz v0, :cond_11

    .line 606
    .line 607
    const/4 v2, 0x3

    .line 608
    if-ne v0, v2, :cond_11

    .line 609
    .line 610
    :try_start_2
    iget-object v0, v11, Lscw;->e:Ljava/lang/String;

    .line 611
    .line 612
    invoke-static {v0}, Lwcs;->bG(Ljava/lang/String;)Z

    .line 613
    .line 614
    .line 615
    move-result v2

    .line 616
    if-eqz v2, :cond_f

    .line 617
    .line 618
    const/4 v2, 0x0

    .line 619
    goto :goto_c

    .line 620
    :cond_f
    new-instance v2, Ljava/io/FileInputStream;

    .line 621
    .line 622
    new-instance v3, Ljava/io/File;

    .line 623
    .line 624
    invoke-direct {v3, v0}, Ljava/io/File;-><init>(Ljava/lang/String;)V

    .line 625
    .line 626
    .line 627
    invoke-direct {v2, v3}, Ljava/io/FileInputStream;-><init>(Ljava/io/File;)V
    :try_end_2
    .catch Ljava/io/IOException; {:try_start_2 .. :try_end_2} :catch_0

    .line 628
    .line 629
    .line 630
    :goto_c
    if-nez v2, :cond_10

    .line 631
    .line 632
    const/4 v0, 0x0

    .line 633
    goto :goto_d

    .line 634
    :cond_10
    :try_start_3
    invoke-static {v2}, Laawg;->C(Ljava/io/InputStream;)Laawg;

    .line 635
    .line 636
    .line 637
    move-result-object v0
    :try_end_3
    .catchall {:try_start_3 .. :try_end_3} :catchall_2

    .line 638
    :goto_d
    if-eqz v2, :cond_12

    .line 639
    .line 640
    :try_start_4
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_4
    .catch Ljava/io/IOException; {:try_start_4 .. :try_end_4} :catch_0

    .line 641
    .line 642
    .line 643
    goto :goto_f

    .line 644
    :catchall_2
    move-exception v0

    .line 645
    move-object v3, v0

    .line 646
    :try_start_5
    invoke-virtual {v2}, Ljava/io/FileInputStream;->close()V
    :try_end_5
    .catchall {:try_start_5 .. :try_end_5} :catchall_3

    .line 647
    .line 648
    .line 649
    goto :goto_e

    .line 650
    :catchall_3
    move-exception v0

    .line 651
    :try_start_6
    invoke-virtual {v3, v0}, Ljava/lang/Throwable;->addSuppressed(Ljava/lang/Throwable;)V

    .line 652
    .line 653
    .line 654
    :goto_e
    throw v3
    :try_end_6
    .catch Ljava/io/IOException; {:try_start_6 .. :try_end_6} :catch_0

    .line 655
    :catch_0
    move-exception v0

    .line 656
    move-object/from16 v27, v0

    .line 657
    .line 658
    sget-object v0, Lkix;->b:Lxhg;

    .line 659
    .line 660
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 661
    .line 662
    .line 663
    move-result-object v21

    .line 664
    const/16 v25, 0x146

    .line 665
    .line 666
    const-string v26, "RamblerVoiceMaterializer.java"

    .line 667
    .line 668
    const-string v22, "Failed to read the audio of a Rambler voice turn."

    .line 669
    .line 670
    const-string v23, "com/google/android/apps/inputmethod/libs/trainingcache/ramblermaterializer/RamblerVoiceMaterializer"

    .line 671
    .line 672
    const-string v24, "readAudio"

    .line 673
    .line 674
    invoke-static/range {v21 .. v27}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 675
    .line 676
    .line 677
    :cond_11
    const/4 v0, 0x0

    .line 678
    :cond_12
    :goto_f
    if-eqz v0, :cond_13

    .line 679
    .line 680
    sget-object v2, Lkix;->c:Lzmz;

    .line 681
    .line 682
    iget-object v2, v2, Lzmz;->j:Ljava/lang/String;

    .line 683
    .line 684
    sget-object v3, Laeir;->a:Laeir;

    .line 685
    .line 686
    invoke-virtual {v3}, Laaxe;->n()Laawz;

    .line 687
    .line 688
    .line 689
    move-result-object v3

    .line 690
    sget-object v7, Laeio;->a:Laeio;

    .line 691
    .line 692
    invoke-virtual {v7}, Laaxe;->n()Laawz;

    .line 693
    .line 694
    .line 695
    move-result-object v7

    .line 696
    invoke-virtual {v7, v0}, Laawz;->dd(Laawg;)V

    .line 697
    .line 698
    .line 699
    invoke-virtual {v3}, Laawz;->O()V

    .line 700
    .line 701
    .line 702
    iget-object v0, v3, Laawz;->b:Laaxe;

    .line 703
    .line 704
    check-cast v0, Laeir;

    .line 705
    .line 706
    invoke-virtual {v7}, Laawz;->J()Laaxe;

    .line 707
    .line 708
    .line 709
    move-result-object v7

    .line 710
    check-cast v7, Laeio;

    .line 711
    .line 712
    invoke-static {v7}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 713
    .line 714
    .line 715
    iput-object v7, v0, Laeir;->c:Ljava/lang/Object;

    .line 716
    .line 717
    iput v4, v0, Laeir;->b:I

    .line 718
    .line 719
    invoke-virtual {v3}, Laawz;->J()Laaxe;

    .line 720
    .line 721
    .line 722
    move-result-object v0

    .line 723
    check-cast v0, Laeir;

    .line 724
    .line 725
    invoke-virtual {v5, v2, v0}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 726
    .line 727
    .line 728
    :cond_13
    sget-object v0, Laeip;->a:Laeip;

    .line 729
    .line 730
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 731
    .line 732
    .line 733
    move-result-object v0

    .line 734
    invoke-virtual {v0}, Laawz;->O()V

    .line 735
    .line 736
    .line 737
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 738
    .line 739
    check-cast v2, Laeip;

    .line 740
    .line 741
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 742
    .line 743
    .line 744
    move-result-object v3

    .line 745
    check-cast v3, Laeiu;

    .line 746
    .line 747
    invoke-static {v3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 748
    .line 749
    .line 750
    iput-object v3, v2, Laeip;->c:Laeiu;

    .line 751
    .line 752
    iget v3, v2, Laeip;->b:I

    .line 753
    .line 754
    or-int/2addr v3, v4

    .line 755
    iput v3, v2, Laeip;->b:I

    .line 756
    .line 757
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 758
    .line 759
    .line 760
    move-result-object v0

    .line 761
    check-cast v0, Laeip;

    .line 762
    .line 763
    invoke-virtual {v10, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 764
    .line 765
    .line 766
    move v0, v12

    .line 767
    move-object/from16 v7, v18

    .line 768
    .line 769
    move-object/from16 v5, v19

    .line 770
    .line 771
    move-object/from16 v8, v20

    .line 772
    .line 773
    goto/16 :goto_6

    .line 774
    .line 775
    :cond_14
    invoke-virtual {v10}, Lwys;->g()Lwyx;

    .line 776
    .line 777
    .line 778
    move-result-object v0

    .line 779
    :goto_10
    const/4 v2, 0x0

    .line 780
    :goto_11
    move-object v3, v0

    .line 781
    check-cast v3, Lxed;

    .line 782
    .line 783
    iget v3, v3, Lxed;->d:I

    .line 784
    .line 785
    if-ge v2, v3, :cond_15

    .line 786
    .line 787
    invoke-interface {v0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 788
    .line 789
    .line 790
    move-result-object v3

    .line 791
    check-cast v3, Laeip;

    .line 792
    .line 793
    new-instance v4, Lryf;

    .line 794
    .line 795
    invoke-virtual {v3}, Laavp;->j()[B

    .line 796
    .line 797
    .line 798
    move-result-object v3

    .line 799
    const/4 v5, 0x0

    .line 800
    invoke-direct {v4, v5, v3}, Lryf;-><init>([B[B)V

    .line 801
    .line 802
    .line 803
    invoke-virtual {v6, v4}, Lwys;->h(Ljava/lang/Object;)V

    .line 804
    .line 805
    .line 806
    add-int/lit8 v2, v2, 0x1

    .line 807
    .line 808
    goto :goto_11

    .line 809
    :cond_15
    invoke-virtual {v6}, Lwys;->g()Lwyx;

    .line 810
    .line 811
    .line 812
    move-result-object v0

    .line 813
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 814
    .line 815
    .line 816
    move-result v2

    .line 817
    if-eqz v2, :cond_17

    .line 818
    .line 819
    goto/16 :goto_0

    .line 820
    .line 821
    :cond_16
    sget-object v0, Lxed;->a:Lwyx;

    .line 822
    .line 823
    :cond_17
    return-object v0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 7

    .line 1
    iget-object p1, p0, Lkix;->g:Lscx;

    .line 2
    .line 3
    invoke-static {p1}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    const-string v5, "RamblerVoiceMaterializer.java"

    .line 7
    .line 8
    array-length p1, p2

    .line 9
    if-nez p1, :cond_0

    .line 10
    .line 11
    sget-object p1, Lzmx;->a:Lzmx;

    .line 12
    .line 13
    goto/16 :goto_0

    .line 14
    .line 15
    :cond_0
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 16
    .line 17
    .line 18
    move-result-object p1

    .line 19
    sget-object p3, Laavs;->a:Laavs;

    .line 20
    .line 21
    invoke-static {p3, p2, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 22
    .line 23
    .line 24
    move-result-object p1

    .line 25
    check-cast p1, Laavs;

    .line 26
    .line 27
    iget-object p3, p1, Laavs;->b:Ljava/lang/String;

    .line 28
    .line 29
    const-string v0, "type.googleapis.com/keyboard.nebulae.RamblerVoiceCriteria"

    .line 30
    .line 31
    invoke-virtual {p3, v0}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 32
    .line 33
    .line 34
    move-result p3

    .line 35
    if-eqz p3, :cond_1

    .line 36
    .line 37
    iget-object p1, p1, Laavs;->c:Laawg;

    .line 38
    .line 39
    invoke-static {p1}, Lkix;->f(Laawg;)Lzmx;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    goto :goto_0

    .line 44
    :cond_1
    iget-object p3, p1, Laavs;->b:Ljava/lang/String;

    .line 45
    .line 46
    const-string v0, "type.googleapis.com/"

    .line 47
    .line 48
    invoke-virtual {p3, v0}, Ljava/lang/String;->startsWith(Ljava/lang/String;)Z

    .line 49
    .line 50
    .line 51
    move-result p3

    .line 52
    if-eqz p3, :cond_2

    .line 53
    .line 54
    sget-object p3, Lkix;->b:Lxhg;

    .line 55
    .line 56
    invoke-virtual {p3}, Lxgw;->d()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p3

    .line 60
    check-cast p3, Lxhd;

    .line 61
    .line 62
    const-string v0, "com/google/android/apps/inputmethod/libs/trainingcache/ramblermaterializer/RamblerVoiceMaterializer"

    .line 63
    .line 64
    const-string v1, "parseCriteria"

    .line 65
    .line 66
    const/16 v2, 0x155

    .line 67
    .line 68
    invoke-interface {p3, v0, v1, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p3

    .line 72
    check-cast p3, Lxhd;

    .line 73
    .line 74
    const-string v0, "Unexpected criteria type URL %s, using defaults."

    .line 75
    .line 76
    iget-object p1, p1, Laavs;->b:Ljava/lang/String;

    .line 77
    .line 78
    invoke-interface {p3, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 79
    .line 80
    .line 81
    sget-object p1, Lzmx;->a:Lzmx;

    .line 82
    .line 83
    goto :goto_0

    .line 84
    :cond_2
    iget-object p3, p1, Laavs;->b:Ljava/lang/String;

    .line 85
    .line 86
    invoke-virtual {p3}, Ljava/lang/String;->isEmpty()Z

    .line 87
    .line 88
    .line 89
    move-result p3

    .line 90
    if-eqz p3, :cond_3

    .line 91
    .line 92
    iget-object p3, p1, Laavs;->c:Laawg;

    .line 93
    .line 94
    invoke-virtual {p3}, Laawg;->y()Z

    .line 95
    .line 96
    .line 97
    move-result p3

    .line 98
    if-nez p3, :cond_3

    .line 99
    .line 100
    iget-object p1, p1, Laavs;->c:Laawg;

    .line 101
    .line 102
    invoke-static {p1}, Lkix;->f(Laawg;)Lzmx;

    .line 103
    .line 104
    .line 105
    move-result-object p1
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 106
    goto :goto_0

    .line 107
    :catch_0
    :cond_3
    :try_start_1
    invoke-static {}, Laawt;->a()Laawt;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    sget-object p3, Lzmx;->a:Lzmx;

    .line 112
    .line 113
    invoke-static {p3, p2, p1}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 114
    .line 115
    .line 116
    move-result-object p1

    .line 117
    check-cast p1, Lzmx;
    :try_end_1
    .catch Laaya; {:try_start_1 .. :try_end_1} :catch_1

    .line 118
    .line 119
    goto :goto_0

    .line 120
    :catch_1
    move-exception v0

    .line 121
    move-object p1, v0

    .line 122
    move-object v6, p1

    .line 123
    sget-object p1, Lkix;->b:Lxhg;

    .line 124
    .line 125
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 126
    .line 127
    .line 128
    move-result-object v0

    .line 129
    const-string v3, "parseCriteria"

    .line 130
    .line 131
    const/16 v4, 0x162

    .line 132
    .line 133
    const-string v1, "Failed to parse RamblerVoiceCriteria, using defaults."

    .line 134
    .line 135
    const-string v2, "com/google/android/apps/inputmethod/libs/trainingcache/ramblermaterializer/RamblerVoiceMaterializer"

    .line 136
    .line 137
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 138
    .line 139
    .line 140
    sget-object p1, Lzmx;->a:Lzmx;

    .line 141
    .line 142
    :goto_0
    iput-object p1, p0, Lkix;->f:Lzmx;

    .line 143
    .line 144
    iget-object p1, p0, Lkix;->e:Ljava/util/Set;

    .line 145
    .line 146
    invoke-interface {p1}, Ljava/util/Set;->clear()V

    .line 147
    .line 148
    .line 149
    iget-object p1, p0, Lkix;->f:Lzmx;

    .line 150
    .line 151
    iget p2, p1, Lzmx;->b:I

    .line 152
    .line 153
    and-int/lit8 p2, p2, 0x1

    .line 154
    .line 155
    iget-object p3, p0, Lkix;->h:Lscn;

    .line 156
    .line 157
    if-eqz p2, :cond_5

    .line 158
    .line 159
    sget-object p2, Lsac;->k:Lsac;

    .line 160
    .line 161
    iget-object p1, p1, Lzmx;->c:Lznh;

    .line 162
    .line 163
    if-nez p1, :cond_4

    .line 164
    .line 165
    sget-object p1, Lznh;->a:Lznh;

    .line 166
    .line 167
    :cond_4
    iget-object v0, p0, Lkix;->d:Lsda;

    .line 168
    .line 169
    invoke-virtual {p3, p2, p1, v0}, Lscn;->n(Lrdg;Laayi;Lscd;)Lscx;

    .line 170
    .line 171
    .line 172
    move-result-object p1

    .line 173
    goto :goto_1

    .line 174
    :cond_5
    sget-object p1, Lsac;->k:Lsac;

    .line 175
    .line 176
    invoke-virtual {p3, p1}, Lscn;->a(Lrdg;)Lscx;

    .line 177
    .line 178
    .line 179
    move-result-object p1

    .line 180
    :goto_1
    iput-object p1, p0, Lkix;->g:Lscx;

    .line 181
    .line 182
    return-void
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lkix;->g:Lscx;

    .line 2
    .line 3
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-object v0, p0, Lkix;->g:Lscx;

    .line 8
    .line 9
    iget-object p0, p0, Lkix;->e:Ljava/util/Set;

    .line 10
    .line 11
    invoke-interface {p0}, Ljava/util/Set;->clear()V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final d()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final synthetic e(Ljava/lang/String;[B[BLsbo;)V
    .locals 0

    .line 1
    invoke-interface {p0, p1, p2, p3}, Lryg;->c(Ljava/lang/String;[B[B)V

    .line 2
    .line 3
    .line 4
    return-void
.end method
