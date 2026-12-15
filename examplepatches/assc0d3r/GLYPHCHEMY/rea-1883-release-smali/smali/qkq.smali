.class public final Lqkq;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;

.field public static final b:Lwsg;

.field public static final c:Lxaf;


# instance fields
.field public final d:Lxaf;

.field public final e:Lwze;

.field public final f:Lwze;

.field public final g:I

.field public final h:I

.field public final i:J

.field public final j:Lwyx;

.field public final k:Lwyx;

.field public final l:Lwyx;

.field public final m:Lwyx;

.field public final n:Lwyx;

.field public final o:Ljava/util/function/Predicate;

.field public final p:Ljava/util/function/Predicate;

.field public final q:Ljava/util/function/Predicate;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/module/InitializationDependencyDef"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqkq;->a:Lxhg;

    .line 8
    .line 9
    const/16 v0, 0x2c

    .line 10
    .line 11
    invoke-static {v0}, Lwsg;->b(C)Lwsg;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    invoke-virtual {v0}, Lwsg;->h()Lwsg;

    .line 16
    .line 17
    .line 18
    move-result-object v0

    .line 19
    invoke-virtual {v0}, Lwsg;->a()Lwsg;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    sput-object v0, Lqkq;->b:Lwsg;

    .line 24
    .line 25
    sget-object v0, Lnfk;->a:Lqpc;

    .line 26
    .line 27
    new-instance v1, Lxev;

    .line 28
    .line 29
    invoke-direct {v1, v0}, Lxev;-><init>(Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    sput-object v1, Lqkq;->c:Lxaf;

    .line 33
    .line 34
    return-void
.end method

.method public constructor <init>(Lqkn;)V
    .locals 3

    .line 1
    const-string v0, "Duplicate keys detected. Consider using a Predicate"

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p1, Lqkn;->a:Lxaf;

    .line 7
    .line 8
    iput-object v1, p0, Lqkq;->d:Lxaf;

    .line 9
    .line 10
    :try_start_0
    iget-object v1, p1, Lqkn;->b:Lwza;

    .line 11
    .line 12
    const/4 v2, 0x1

    .line 13
    invoke-virtual {v1, v2}, Lwza;->f(Z)Lwze;

    .line 14
    .line 15
    .line 16
    move-result-object v1

    .line 17
    iput-object v1, p0, Lqkq;->e:Lwze;
    :try_end_0
    .catch Ljava/lang/IllegalArgumentException; {:try_start_0 .. :try_end_0} :catch_1

    .line 18
    .line 19
    :try_start_1
    iget-object v1, p1, Lqkn;->c:Lwza;

    .line 20
    .line 21
    invoke-virtual {v1, v2}, Lwza;->f(Z)Lwze;

    .line 22
    .line 23
    .line 24
    move-result-object v1

    .line 25
    iput-object v1, p0, Lqkq;->f:Lwze;
    :try_end_1
    .catch Ljava/lang/IllegalArgumentException; {:try_start_1 .. :try_end_1} :catch_0

    .line 26
    .line 27
    iget v0, p1, Lqkn;->d:I

    .line 28
    .line 29
    iput v0, p0, Lqkq;->g:I

    .line 30
    .line 31
    iget v0, p1, Lqkn;->e:I

    .line 32
    .line 33
    iput v0, p0, Lqkq;->h:I

    .line 34
    .line 35
    iget-wide v0, p1, Lqkn;->f:J

    .line 36
    .line 37
    iput-wide v0, p0, Lqkq;->i:J

    .line 38
    .line 39
    iget-object v0, p1, Lqkn;->g:Lwyx;

    .line 40
    .line 41
    iput-object v0, p0, Lqkq;->j:Lwyx;

    .line 42
    .line 43
    iget-object v0, p1, Lqkn;->h:Ljava/util/List;

    .line 44
    .line 45
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    iput-object v0, p0, Lqkq;->k:Lwyx;

    .line 50
    .line 51
    iget-object v0, p1, Lqkn;->i:Ljava/util/List;

    .line 52
    .line 53
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 54
    .line 55
    .line 56
    move-result-object v0

    .line 57
    iput-object v0, p0, Lqkq;->l:Lwyx;

    .line 58
    .line 59
    iget-object v0, p1, Lqkn;->j:Ljava/util/List;

    .line 60
    .line 61
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    iput-object v0, p0, Lqkq;->m:Lwyx;

    .line 66
    .line 67
    iget-object v0, p1, Lqkn;->k:Ljava/util/List;

    .line 68
    .line 69
    invoke-static {v0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    iput-object v0, p0, Lqkq;->n:Lwyx;

    .line 74
    .line 75
    iget-object v0, p1, Lqkn;->l:Ljava/util/function/Predicate;

    .line 76
    .line 77
    iput-object v0, p0, Lqkq;->o:Ljava/util/function/Predicate;

    .line 78
    .line 79
    iget-object v0, p1, Lqkn;->m:Ljava/util/function/Predicate;

    .line 80
    .line 81
    iput-object v0, p0, Lqkq;->p:Ljava/util/function/Predicate;

    .line 82
    .line 83
    iget-object p1, p1, Lqkn;->n:Ljava/util/function/Predicate;

    .line 84
    .line 85
    iput-object p1, p0, Lqkq;->q:Ljava/util/function/Predicate;

    .line 86
    .line 87
    return-void

    .line 88
    :catch_0
    move-exception p0

    .line 89
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 90
    .line 91
    invoke-direct {p1, v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 92
    .line 93
    .line 94
    throw p1

    .line 95
    :catch_1
    move-exception p0

    .line 96
    new-instance p1, Ljava/lang/IllegalArgumentException;

    .line 97
    .line 98
    invoke-direct {p1, v0, p0}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;Ljava/lang/Throwable;)V

    .line 99
    .line 100
    .line 101
    throw p1
.end method

.method public static a(Ljava/util/List;Lwyx;)Z
    .locals 12

    .line 1
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    move v2, v1

    .line 7
    move v3, v2

    .line 8
    move v4, v3

    .line 9
    :goto_0
    const/4 v5, 0x1

    .line 10
    if-ge v2, v0, :cond_8

    .line 11
    .line 12
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v6

    .line 16
    check-cast v6, Lqko;

    .line 17
    .line 18
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 19
    .line 20
    .line 21
    move-result-object v7

    .line 22
    :goto_1
    invoke-interface {v7}, Ljava/util/Iterator;->hasNext()Z

    .line 23
    .line 24
    .line 25
    move-result v8

    .line 26
    if-eqz v8, :cond_3

    .line 27
    .line 28
    invoke-interface {v7}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v8

    .line 32
    check-cast v8, Lpho;

    .line 33
    .line 34
    iget-object v9, v6, Lqko;->a:Lxaf;

    .line 35
    .line 36
    invoke-virtual {v9}, Lxaf;->isEmpty()Z

    .line 37
    .line 38
    .line 39
    move-result v10

    .line 40
    if-nez v10, :cond_0

    .line 41
    .line 42
    invoke-interface {v8}, Lpho;->i()Lskw;

    .line 43
    .line 44
    .line 45
    move-result-object v10

    .line 46
    invoke-virtual {v10, v9}, Lskw;->i(Ljava/util/Collection;)Lskw;

    .line 47
    .line 48
    .line 49
    move-result-object v9

    .line 50
    if-nez v9, :cond_0

    .line 51
    .line 52
    move v9, v1

    .line 53
    goto :goto_2

    .line 54
    :cond_0
    move v9, v5

    .line 55
    :goto_2
    iget-object v10, v6, Lqko;->b:Ljava/lang/String;

    .line 56
    .line 57
    invoke-virtual {v10}, Ljava/lang/String;->isEmpty()Z

    .line 58
    .line 59
    .line 60
    move-result v11

    .line 61
    if-nez v11, :cond_1

    .line 62
    .line 63
    invoke-interface {v8}, Lpho;->q()Ljava/lang/String;

    .line 64
    .line 65
    .line 66
    move-result-object v8

    .line 67
    invoke-virtual {v10, v8}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v8

    .line 71
    if-nez v8, :cond_1

    .line 72
    .line 73
    move v8, v1

    .line 74
    goto :goto_3

    .line 75
    :cond_1
    move v8, v5

    .line 76
    :goto_3
    if-eqz v9, :cond_2

    .line 77
    .line 78
    if-eqz v8, :cond_2

    .line 79
    .line 80
    move v7, v5

    .line 81
    goto :goto_4

    .line 82
    :cond_2
    goto :goto_1

    .line 83
    :cond_3
    move v7, v1

    .line 84
    :goto_4
    iget-boolean v8, v6, Lqko;->c:Z

    .line 85
    .line 86
    if-nez v8, :cond_5

    .line 87
    .line 88
    add-int/lit8 v3, v3, 0x1

    .line 89
    .line 90
    if-nez v4, :cond_4

    .line 91
    .line 92
    if-nez v7, :cond_4

    .line 93
    .line 94
    move v4, v1

    .line 95
    goto :goto_5

    .line 96
    :cond_4
    move v4, v5

    .line 97
    :cond_5
    :goto_5
    if-eqz v8, :cond_6

    .line 98
    .line 99
    if-nez v7, :cond_a

    .line 100
    .line 101
    move v7, v1

    .line 102
    :cond_6
    iget-boolean v5, v6, Lqko;->d:Z

    .line 103
    .line 104
    if-eqz v5, :cond_7

    .line 105
    .line 106
    if-eqz v7, :cond_a

    .line 107
    .line 108
    :cond_7
    add-int/lit8 v2, v2, 0x1

    .line 109
    .line 110
    goto :goto_0

    .line 111
    :cond_8
    if-eqz v3, :cond_9

    .line 112
    .line 113
    if-eqz v4, :cond_a

    .line 114
    .line 115
    :cond_9
    move v1, v5

    .line 116
    :cond_a
    return v1
.end method
