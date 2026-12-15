.class public final Lrzj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lryg;


# static fields
.field public static final a:Ljava/lang/String;

.field public static final b:Ljava/lang/String;

.field public static final c:Ljava/lang/String;

.field public static final d:Ljava/lang/String;

.field public static final e:Ljava/lang/String;

.field public static final f:Ljava/lang/String;

.field public static final g:Ljava/lang/String;

.field public static final h:Ljava/lang/String;

.field public static final i:Ljava/lang/String;

.field public static final j:Ljava/lang/String;

.field public static final k:Ljava/lang/String;

.field public static final l:Ljava/lang/String;

.field public static final m:Ljava/lang/String;

.field public static final n:Ljava/lang/String;

.field private static final o:Lxhg;

.field private static final p:Lj$/time/Duration;

.field private static final q:Lzll;

.field private static final r:Lzlo;

.field private static final s:Lzbr;

.field private static final t:Lwrg;


# instance fields
.field private final u:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;

.field private final v:Lrzc;

.field private final w:Ljava/util/ArrayDeque;

.field private x:I

.field private final y:Lscn;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/EmojiPredictionEvalMaterializer"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lrzj;->o:Lxhg;

    .line 8
    .line 9
    const-wide/16 v0, 0x1

    .line 10
    .line 11
    invoke-static {v0, v1}, Lj$/time/Duration;->ofHours(J)Lj$/time/Duration;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    sput-object v0, Lrzj;->p:Lj$/time/Duration;

    .line 16
    .line 17
    sget-object v1, Lzll;->a:Lzll;

    .line 18
    .line 19
    invoke-virtual {v1}, Laaxe;->n()Laawz;

    .line 20
    .line 21
    .line 22
    move-result-object v1

    .line 23
    invoke-static {v0}, Laatr;->f(Lj$/time/Duration;)Laawq;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    invoke-virtual {v1}, Laawz;->O()V

    .line 28
    .line 29
    .line 30
    iget-object v2, v1, Laawz;->b:Laaxe;

    .line 31
    .line 32
    check-cast v2, Lzll;

    .line 33
    .line 34
    invoke-static {v0}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 35
    .line 36
    .line 37
    iput-object v0, v2, Lzll;->d:Laawq;

    .line 38
    .line 39
    iget v0, v2, Lzll;->b:I

    .line 40
    .line 41
    or-int/lit8 v0, v0, 0x2

    .line 42
    .line 43
    iput v0, v2, Lzll;->b:I

    .line 44
    .line 45
    invoke-virtual {v1}, Laawz;->O()V

    .line 46
    .line 47
    .line 48
    iget-object v0, v1, Laawz;->b:Laaxe;

    .line 49
    .line 50
    check-cast v0, Lzll;

    .line 51
    .line 52
    iget v2, v0, Lzll;->b:I

    .line 53
    .line 54
    or-int/lit8 v2, v2, 0x4

    .line 55
    .line 56
    iput v2, v0, Lzll;->b:I

    .line 57
    .line 58
    const/4 v2, 0x0

    .line 59
    iput v2, v0, Lzll;->e:I

    .line 60
    .line 61
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 62
    .line 63
    .line 64
    move-result-object v0

    .line 65
    check-cast v0, Lzll;

    .line 66
    .line 67
    sput-object v0, Lrzj;->q:Lzll;

    .line 68
    .line 69
    sget-object v0, Lzlo;->a:Lzlo;

    .line 70
    .line 71
    sput-object v0, Lrzj;->r:Lzlo;

    .line 72
    .line 73
    iget-object v1, v0, Lzlo;->b:Ljava/lang/String;

    .line 74
    .line 75
    sput-object v1, Lrzj;->a:Ljava/lang/String;

    .line 76
    .line 77
    iget-object v1, v0, Lzlo;->c:Ljava/lang/String;

    .line 78
    .line 79
    sput-object v1, Lrzj;->b:Ljava/lang/String;

    .line 80
    .line 81
    iget-object v1, v0, Lzlo;->d:Ljava/lang/String;

    .line 82
    .line 83
    sput-object v1, Lrzj;->c:Ljava/lang/String;

    .line 84
    .line 85
    iget-object v1, v0, Lzlo;->e:Ljava/lang/String;

    .line 86
    .line 87
    sput-object v1, Lrzj;->d:Ljava/lang/String;

    .line 88
    .line 89
    iget-object v1, v0, Lzlo;->f:Ljava/lang/String;

    .line 90
    .line 91
    sput-object v1, Lrzj;->e:Ljava/lang/String;

    .line 92
    .line 93
    iget-object v1, v0, Lzlo;->g:Ljava/lang/String;

    .line 94
    .line 95
    sput-object v1, Lrzj;->f:Ljava/lang/String;

    .line 96
    .line 97
    iget-object v1, v0, Lzlo;->h:Ljava/lang/String;

    .line 98
    .line 99
    sput-object v1, Lrzj;->g:Ljava/lang/String;

    .line 100
    .line 101
    iget-object v1, v0, Lzlo;->i:Ljava/lang/String;

    .line 102
    .line 103
    sput-object v1, Lrzj;->h:Ljava/lang/String;

    .line 104
    .line 105
    iget-object v1, v0, Lzlo;->j:Ljava/lang/String;

    .line 106
    .line 107
    sput-object v1, Lrzj;->i:Ljava/lang/String;

    .line 108
    .line 109
    iget-object v1, v0, Lzlo;->k:Ljava/lang/String;

    .line 110
    .line 111
    sput-object v1, Lrzj;->j:Ljava/lang/String;

    .line 112
    .line 113
    iget-object v1, v0, Lzlo;->l:Ljava/lang/String;

    .line 114
    .line 115
    sput-object v1, Lrzj;->k:Ljava/lang/String;

    .line 116
    .line 117
    iget-object v1, v0, Lzlo;->m:Ljava/lang/String;

    .line 118
    .line 119
    sput-object v1, Lrzj;->l:Ljava/lang/String;

    .line 120
    .line 121
    iget-object v1, v0, Lzlo;->n:Ljava/lang/String;

    .line 122
    .line 123
    sput-object v1, Lrzj;->m:Ljava/lang/String;

    .line 124
    .line 125
    iget-object v0, v0, Lzlo;->o:Ljava/lang/String;

    .line 126
    .line 127
    sput-object v0, Lrzj;->n:Ljava/lang/String;

    .line 128
    .line 129
    sget-object v0, Lzbr;->a:Lzbr;

    .line 130
    .line 131
    sput-object v0, Lrzj;->s:Lzbr;

    .line 132
    .line 133
    const/16 v0, 0x2c

    .line 134
    .line 135
    invoke-static {v0}, Lwrg;->d(C)Lwrg;

    .line 136
    .line 137
    .line 138
    move-result-object v0

    .line 139
    sput-object v0, Lrzj;->t:Lwrg;

    .line 140
    .line 141
    return-void
.end method

.method public constructor <init>(Lscn;Landroid/content/Context;Lqhw;)V
    .locals 1

    .line 1
    new-instance v0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;

    .line 2
    .line 3
    invoke-direct {v0, p1, p2, p3}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;-><init>(Lscn;Landroid/content/Context;Lqhw;)V

    .line 4
    .line 5
    .line 6
    new-instance p2, Lrzi;

    .line 7
    .line 8
    const/4 p3, 0x0

    .line 9
    invoke-direct {p2, p3}, Lrzi;-><init>(I)V

    .line 10
    .line 11
    .line 12
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 13
    .line 14
    .line 15
    new-instance p3, Ljava/util/ArrayDeque;

    .line 16
    .line 17
    invoke-direct {p3}, Ljava/util/ArrayDeque;-><init>()V

    .line 18
    .line 19
    .line 20
    iput-object p3, p0, Lrzj;->w:Ljava/util/ArrayDeque;

    .line 21
    .line 22
    iput-object p1, p0, Lrzj;->y:Lscn;

    .line 23
    .line 24
    iput-object v0, p0, Lrzj;->u:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;

    .line 25
    .line 26
    iput-object p2, p0, Lrzj;->v:Lrzc;

    .line 27
    .line 28
    return-void
.end method

.method private static g(Laeiu;Ljava/lang/String;)Lwyx;
    .locals 1

    .line 1
    iget-object p0, p0, Laeiu;->b:Laayf;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Laeir;

    .line 12
    .line 13
    if-eqz p0, :cond_2

    .line 14
    .line 15
    iget p1, p0, Laeir;->b:I

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    if-ne p1, v0, :cond_2

    .line 19
    .line 20
    if-ne p1, v0, :cond_0

    .line 21
    .line 22
    iget-object p0, p0, Laeir;->c:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Laeio;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p0, Laeio;->a:Laeio;

    .line 28
    .line 29
    :goto_0
    iget-object p0, p0, Laeio;->b:Laaxu;

    .line 30
    .line 31
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    invoke-static {p1}, Lwyx;->f(I)Lwys;

    .line 36
    .line 37
    .line 38
    move-result-object p1

    .line 39
    invoke-interface {p0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 40
    .line 41
    .line 42
    move-result-object p0

    .line 43
    :goto_1
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 44
    .line 45
    .line 46
    move-result v0

    .line 47
    if-eqz v0, :cond_1

    .line 48
    .line 49
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 50
    .line 51
    .line 52
    move-result-object v0

    .line 53
    check-cast v0, Laawg;

    .line 54
    .line 55
    invoke-virtual {v0}, Laawg;->w()Ljava/lang/String;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-virtual {p1, v0}, Lwys;->h(Ljava/lang/Object;)V

    .line 60
    .line 61
    .line 62
    goto :goto_1

    .line 63
    :cond_1
    invoke-virtual {p1}, Lwys;->g()Lwyx;

    .line 64
    .line 65
    .line 66
    move-result-object p0

    .line 67
    goto :goto_2

    .line 68
    :cond_2
    sget-object p0, Lxed;->a:Lwyx;

    .line 69
    .line 70
    :goto_2
    return-object p0
.end method

.method private static h(Laeiu;Ljava/lang/String;)Ljava/lang/String;
    .locals 1

    .line 1
    iget-object p0, p0, Laeiu;->b:Laayf;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Laeir;

    .line 12
    .line 13
    if-eqz p0, :cond_2

    .line 14
    .line 15
    iget p1, p0, Laeir;->b:I

    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    if-ne p1, v0, :cond_2

    .line 19
    .line 20
    if-ne p1, v0, :cond_0

    .line 21
    .line 22
    iget-object p1, p0, Laeir;->c:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p1, Laeio;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p1, Laeio;->a:Laeio;

    .line 28
    .line 29
    :goto_0
    iget-object p1, p1, Laeio;->b:Laaxu;

    .line 30
    .line 31
    invoke-interface {p1}, Laaxu;->size()I

    .line 32
    .line 33
    .line 34
    move-result p1

    .line 35
    if-eqz p1, :cond_2

    .line 36
    .line 37
    iget p1, p0, Laeir;->b:I

    .line 38
    .line 39
    if-ne p1, v0, :cond_1

    .line 40
    .line 41
    iget-object p0, p0, Laeir;->c:Ljava/lang/Object;

    .line 42
    .line 43
    check-cast p0, Laeio;

    .line 44
    .line 45
    goto :goto_1

    .line 46
    :cond_1
    sget-object p0, Laeio;->a:Laeio;

    .line 47
    .line 48
    :goto_1
    iget-object p0, p0, Laeio;->b:Laaxu;

    .line 49
    .line 50
    const/4 p1, 0x0

    .line 51
    invoke-interface {p0, p1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 52
    .line 53
    .line 54
    move-result-object p0

    .line 55
    check-cast p0, Laawg;

    .line 56
    .line 57
    invoke-virtual {p0}, Laawg;->w()Ljava/lang/String;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    goto :goto_2

    .line 62
    :cond_2
    const-string p0, ""

    .line 63
    .line 64
    :goto_2
    return-object p0
.end method

.method private static i(Laeiu;Ljava/lang/String;)Ljava/util/List;
    .locals 1

    .line 1
    iget-object p0, p0, Laeiu;->b:Laayf;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Laeir;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    iget p1, p0, Laeir;->b:I

    .line 16
    .line 17
    const/4 v0, 0x3

    .line 18
    if-ne p1, v0, :cond_1

    .line 19
    .line 20
    if-ne p1, v0, :cond_0

    .line 21
    .line 22
    iget-object p0, p0, Laeir;->c:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Laeiw;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p0, Laeiw;->a:Laeiw;

    .line 28
    .line 29
    :goto_0
    iget-object p0, p0, Laeiw;->b:Laaxo;

    .line 30
    .line 31
    goto :goto_1

    .line 32
    :cond_1
    sget-object p0, Lxed;->a:Lwyx;

    .line 33
    .line 34
    :goto_1
    return-object p0
.end method

.method private final j()V
    .locals 1

    .line 1
    iget-object v0, p0, Lrzj;->w:Ljava/util/ArrayDeque;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->clear()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput v0, p0, Lrzj;->x:I

    .line 8
    .line 9
    return-void
.end method

.method private static k(Laeiu;Ljava/lang/String;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Laeiu;->b:Laayf;

    .line 2
    .line 3
    invoke-static {p0}, Lj$/util/DesugarCollections;->unmodifiableMap(Ljava/util/Map;)Ljava/util/Map;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Laeir;

    .line 12
    .line 13
    if-eqz p0, :cond_1

    .line 14
    .line 15
    iget p1, p0, Laeir;->b:I

    .line 16
    .line 17
    const/4 v0, 0x3

    .line 18
    if-ne p1, v0, :cond_1

    .line 19
    .line 20
    if-ne p1, v0, :cond_0

    .line 21
    .line 22
    iget-object p0, p0, Laeir;->c:Ljava/lang/Object;

    .line 23
    .line 24
    check-cast p0, Laeiw;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_0
    sget-object p0, Laeiw;->a:Laeiw;

    .line 28
    .line 29
    :goto_0
    iget-object p0, p0, Laeiw;->b:Laaxo;

    .line 30
    .line 31
    invoke-interface {p0}, Laaxo;->size()I

    .line 32
    .line 33
    .line 34
    move-result p0

    .line 35
    if-lez p0, :cond_1

    .line 36
    .line 37
    const/4 p0, 0x1

    .line 38
    goto :goto_1

    .line 39
    :cond_1
    const/4 p0, 0x0

    .line 40
    :goto_1
    return p0
.end method

.method private static l(Laawz;Ljava/lang/String;Ljava/lang/String;)V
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
    invoke-static {p2}, Laawg;->u(Ljava/lang/String;)Laawg;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-virtual {v1, p2}, Laawz;->dd(Laawg;)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {v0}, Laawz;->O()V

    .line 21
    .line 22
    .line 23
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 24
    .line 25
    check-cast p2, Laeir;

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
    iput-object v1, p2, Laeir;->c:Ljava/lang/Object;

    .line 37
    .line 38
    const/4 v1, 0x1

    .line 39
    iput v1, p2, Laeir;->b:I

    .line 40
    .line 41
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    check-cast p2, Laeir;

    .line 46
    .line 47
    invoke-virtual {p0, p1, p2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 48
    .line 49
    .line 50
    return-void
.end method

.method private static m(Laawz;Ljava/lang/String;J)V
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
    invoke-virtual {v1, p2, p3}, Laawz;->dh(J)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {v0}, Laawz;->O()V

    .line 17
    .line 18
    .line 19
    iget-object p2, v0, Laawz;->b:Laaxe;

    .line 20
    .line 21
    check-cast p2, Laeir;

    .line 22
    .line 23
    invoke-virtual {v1}, Laawz;->J()Laaxe;

    .line 24
    .line 25
    .line 26
    move-result-object p3

    .line 27
    check-cast p3, Laeiw;

    .line 28
    .line 29
    invoke-static {p3}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iput-object p3, p2, Laeir;->c:Ljava/lang/Object;

    .line 33
    .line 34
    const/4 p3, 0x3

    .line 35
    iput p3, p2, Laeir;->b:I

    .line 36
    .line 37
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 38
    .line 39
    .line 40
    move-result-object p2

    .line 41
    check-cast p2, Laeir;

    .line 42
    .line 43
    invoke-virtual {p0, p1, p2}, Laawz;->de(Ljava/lang/String;Laeir;)V

    .line 44
    .line 45
    .line 46
    return-void
.end method


# virtual methods
.method public final a()Lwyx;
    .locals 4

    .line 1
    iget-object v0, p0, Lrzj;->u:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->f:Lrzu;

    .line 4
    .line 5
    iget v1, p0, Lrzj;->x:I

    .line 6
    .line 7
    new-instance v2, Lrzh;

    .line 8
    .line 9
    invoke-direct {v2, p0}, Lrzh;-><init>(Lrzj;)V

    .line 10
    .line 11
    .line 12
    iget-object v3, p0, Lrzj;->w:Ljava/util/ArrayDeque;

    .line 13
    .line 14
    invoke-static {v3, v0, v1, v2}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->f(Ljava/util/ArrayDeque;Lrzu;ILrzt;)Lwyx;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iget v1, p0, Lrzj;->x:I

    .line 19
    .line 20
    invoke-virtual {v0}, Lwyx;->size()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    add-int/2addr v1, v2

    .line 25
    iput v1, p0, Lrzj;->x:I

    .line 26
    .line 27
    return-object v0
.end method

.method public final b(I)V
    .locals 0

    .line 1
    if-lez p1, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lrzj;->f(I)V

    .line 4
    .line 5
    .line 6
    :cond_0
    return-void
.end method

.method public final c(Ljava/lang/String;[B[B)V
    .locals 2

    .line 1
    invoke-direct {p0}, Lrzj;->j()V

    .line 2
    .line 3
    .line 4
    if-nez p3, :cond_0

    .line 5
    .line 6
    sget-object p3, Lnih;->a:[B

    .line 7
    .line 8
    :cond_0
    iget-object p0, p0, Lrzj;->u:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;

    .line 9
    .line 10
    const-string v0, "/native/emoji_candidate"

    .line 11
    .line 12
    invoke-virtual {p0, v0, p2, p3}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->c(Ljava/lang/String;[B[B)V

    .line 13
    .line 14
    .line 15
    sget-object p0, Lrzj;->o:Lxhg;

    .line 16
    .line 17
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    check-cast p0, Lxhd;

    .line 22
    .line 23
    const/16 p2, 0x80

    .line 24
    .line 25
    const-string p3, "EmojiPredictionEvalMaterializer.java"

    .line 26
    .line 27
    const-string v0, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/EmojiPredictionEvalMaterializer"

    .line 28
    .line 29
    const-string v1, "start"

    .line 30
    .line 31
    invoke-interface {p0, v0, v1, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object p0

    .line 35
    check-cast p0, Lxhd;

    .line 36
    .line 37
    const-string p2, "[EmojiPredictionEvalMaterializer] Started for collection: %s"

    .line 38
    .line 39
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-direct {p0}, Lrzj;->j()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lrzj;->u:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;

    .line 5
    .line 6
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->close()V

    .line 7
    .line 8
    .line 9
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

.method public final f(I)V
    .locals 28

    .line 1
    move-object/from16 v1, p0

    .line 2
    .line 3
    :goto_0
    iget-object v0, v1, Lrzj;->w:Ljava/util/ArrayDeque;

    .line 4
    .line 5
    invoke-virtual {v0}, Ljava/util/ArrayDeque;->size()I

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    move/from16 v2, p1

    .line 10
    .line 11
    if-ge v0, v2, :cond_11

    .line 12
    .line 13
    iget-object v0, v1, Lrzj;->u:Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;

    .line 14
    .line 15
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->e:Lscx;

    .line 16
    .line 17
    if-eqz v3, :cond_0

    .line 18
    .line 19
    invoke-interface {v3}, Lscx;->hasNext()Z

    .line 20
    .line 21
    .line 22
    move-result v3

    .line 23
    if-eqz v3, :cond_0

    .line 24
    .line 25
    iget-object v3, v0, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->e:Lscx;

    .line 26
    .line 27
    invoke-interface {v3}, Lscx;->next()Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object v3

    .line 31
    goto :goto_1

    .line 32
    :cond_0
    const/4 v3, 0x0

    .line 33
    :goto_1
    if-eqz v3, :cond_11

    .line 34
    .line 35
    check-cast v3, Lscw;

    .line 36
    .line 37
    invoke-virtual {v0, v3}, Lcom/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/NebulaeMaterializerV2;->l(Lscw;)Ljava/util/List;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    invoke-interface {v0}, Ljava/util/List;->isEmpty()Z

    .line 42
    .line 43
    .line 44
    move-result v5

    .line 45
    if-nez v5, :cond_10

    .line 46
    .line 47
    invoke-virtual {v3}, Lscw;->b()Laayi;

    .line 48
    .line 49
    .line 50
    move-result-object v5

    .line 51
    check-cast v5, Lzli;

    .line 52
    .line 53
    iget-object v5, v5, Lzli;->w:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v5}, Ljava/lang/String;->isEmpty()Z

    .line 56
    .line 57
    .line 58
    move-result v6

    .line 59
    const-string v7, ""

    .line 60
    .line 61
    if-nez v6, :cond_1

    .line 62
    .line 63
    const-string v6, "global"

    .line 64
    .line 65
    invoke-virtual {v5, v6}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 66
    .line 67
    .line 68
    move-result v5

    .line 69
    if-nez v5, :cond_1

    .line 70
    .line 71
    iget-object v5, v1, Lrzj;->v:Lrzc;

    .line 72
    .line 73
    iget-object v6, v1, Lrzj;->y:Lscn;

    .line 74
    .line 75
    iget-wide v8, v3, Lscw;->b:J

    .line 76
    .line 77
    sget-object v10, Lrzj;->q:Lzll;

    .line 78
    .line 79
    invoke-static {v5, v6, v8, v9, v10}, Lrze;->f(Lrzc;Lscn;JLzll;)Lrzd;

    .line 80
    .line 81
    .line 82
    move-result-object v5

    .line 83
    if-eqz v5, :cond_10

    .line 84
    .line 85
    iget-object v5, v5, Lrzd;->a:Ljava/lang/String;

    .line 86
    .line 87
    goto :goto_2

    .line 88
    :cond_1
    move-object v5, v7

    .line 89
    :goto_2
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 90
    .line 91
    .line 92
    move-result-object v6

    .line 93
    :goto_3
    invoke-interface {v6}, Ljava/util/Iterator;->hasNext()Z

    .line 94
    .line 95
    .line 96
    move-result v0

    .line 97
    if-eqz v0, :cond_10

    .line 98
    .line 99
    invoke-interface {v6}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 100
    .line 101
    .line 102
    move-result-object v0

    .line 103
    check-cast v0, Lryf;

    .line 104
    .line 105
    iget-object v8, v0, Lryf;->c:Ljava/lang/Object;

    .line 106
    .line 107
    :try_start_0
    invoke-static {}, Laawt;->a()Laawt;

    .line 108
    .line 109
    .line 110
    move-result-object v9

    .line 111
    sget-object v10, Laeip;->a:Laeip;

    .line 112
    .line 113
    check-cast v8, [B

    .line 114
    .line 115
    invoke-static {v10, v8, v9}, Laaxe;->x(Laaxe;[BLaawt;)Laaxe;

    .line 116
    .line 117
    .line 118
    move-result-object v8

    .line 119
    check-cast v8, Laeip;
    :try_end_0
    .catch Laaya; {:try_start_0 .. :try_end_0} :catch_0

    .line 120
    .line 121
    iget-object v8, v8, Laeip;->c:Laeiu;

    .line 122
    .line 123
    if-nez v8, :cond_2

    .line 124
    .line 125
    sget-object v8, Laeiu;->a:Laeiu;

    .line 126
    .line 127
    :cond_2
    sget-object v9, Lrzj;->s:Lzbr;

    .line 128
    .line 129
    iget-object v10, v9, Lzbr;->f:Ljava/lang/String;

    .line 130
    .line 131
    invoke-static {v8, v10}, Lrzj;->g(Laeiu;Ljava/lang/String;)Lwyx;

    .line 132
    .line 133
    .line 134
    move-result-object v10

    .line 135
    invoke-virtual {v10}, Lwyx;->isEmpty()Z

    .line 136
    .line 137
    .line 138
    move-result v11

    .line 139
    if-eqz v11, :cond_3

    .line 140
    .line 141
    move-object/from16 v23, v0

    .line 142
    .line 143
    move-object v1, v5

    .line 144
    move-object/from16 v21, v6

    .line 145
    .line 146
    move-object/from16 v20, v7

    .line 147
    .line 148
    const/4 v0, 0x0

    .line 149
    goto/16 :goto_b

    .line 150
    .line 151
    :cond_3
    iget-object v11, v9, Lzbr;->g:Ljava/lang/String;

    .line 152
    .line 153
    invoke-static {v8, v11}, Lrzj;->i(Laeiu;Ljava/lang/String;)Ljava/util/List;

    .line 154
    .line 155
    .line 156
    move-result-object v11

    .line 157
    iget-object v12, v9, Lzbr;->h:Ljava/lang/String;

    .line 158
    .line 159
    invoke-static {v8, v12}, Lrzj;->i(Laeiu;Ljava/lang/String;)Ljava/util/List;

    .line 160
    .line 161
    .line 162
    move-result-object v12

    .line 163
    iget-object v13, v9, Lzbr;->i:Ljava/lang/String;

    .line 164
    .line 165
    invoke-static {v8, v13}, Lrzj;->k(Laeiu;Ljava/lang/String;)Z

    .line 166
    .line 167
    .line 168
    move-result v14

    .line 169
    const/4 v15, 0x3

    .line 170
    const/4 v4, 0x0

    .line 171
    if-nez v14, :cond_4

    .line 172
    .line 173
    const-wide/16 v13, -0x1

    .line 174
    .line 175
    goto :goto_5

    .line 176
    :cond_4
    invoke-static {v13}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    iget-object v14, v8, Laeiu;->b:Laayf;

    .line 180
    .line 181
    invoke-interface {v14, v13}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 182
    .line 183
    .line 184
    move-result-object v13

    .line 185
    check-cast v13, Laeir;

    .line 186
    .line 187
    if-eqz v13, :cond_e

    .line 188
    .line 189
    iget v14, v13, Laeir;->b:I

    .line 190
    .line 191
    if-ne v14, v15, :cond_5

    .line 192
    .line 193
    iget-object v13, v13, Laeir;->c:Ljava/lang/Object;

    .line 194
    .line 195
    check-cast v13, Laeiw;

    .line 196
    .line 197
    goto :goto_4

    .line 198
    :cond_5
    sget-object v13, Laeiw;->a:Laeiw;

    .line 199
    .line 200
    :goto_4
    iget-object v13, v13, Laeiw;->b:Laaxo;

    .line 201
    .line 202
    invoke-interface {v13, v4}, Laaxo;->a(I)J

    .line 203
    .line 204
    .line 205
    move-result-wide v13

    .line 206
    :goto_5
    const-wide/16 v16, 0x0

    .line 207
    .line 208
    cmp-long v18, v13, v16

    .line 209
    .line 210
    if-ltz v18, :cond_6

    .line 211
    .line 212
    move-object v15, v10

    .line 213
    check-cast v15, Lxed;

    .line 214
    .line 215
    iget v15, v15, Lxed;->d:I

    .line 216
    .line 217
    move-object/from16 v19, v5

    .line 218
    .line 219
    int-to-long v4, v15

    .line 220
    cmp-long v4, v13, v4

    .line 221
    .line 222
    if-gez v4, :cond_7

    .line 223
    .line 224
    long-to-int v4, v13

    .line 225
    invoke-virtual {v10, v4}, Lwyx;->get(I)Ljava/lang/Object;

    .line 226
    .line 227
    .line 228
    move-result-object v4

    .line 229
    check-cast v4, Ljava/lang/String;

    .line 230
    .line 231
    goto :goto_6

    .line 232
    :cond_6
    move-object/from16 v19, v5

    .line 233
    .line 234
    :cond_7
    move-object v4, v7

    .line 235
    :goto_6
    new-instance v5, Ljava/util/HashSet;

    .line 236
    .line 237
    invoke-direct {v5, v10}, Ljava/util/HashSet;-><init>(Ljava/util/Collection;)V

    .line 238
    .line 239
    .line 240
    invoke-virtual {v5}, Ljava/util/HashSet;->size()I

    .line 241
    .line 242
    .line 243
    move-result v5

    .line 244
    move-object v15, v6

    .line 245
    int-to-long v5, v5

    .line 246
    iget-object v2, v9, Lzbr;->d:Ljava/lang/String;

    .line 247
    .line 248
    invoke-static {v8, v2}, Lrzj;->h(Laeiu;Ljava/lang/String;)Ljava/lang/String;

    .line 249
    .line 250
    .line 251
    move-result-object v2

    .line 252
    move-object/from16 v20, v7

    .line 253
    .line 254
    iget-object v7, v9, Lzbr;->e:Ljava/lang/String;

    .line 255
    .line 256
    invoke-static {v8, v7}, Lrzj;->h(Laeiu;Ljava/lang/String;)Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v7

    .line 260
    move-object/from16 v21, v15

    .line 261
    .line 262
    iget-object v15, v9, Lzbr;->b:Ljava/lang/String;

    .line 263
    .line 264
    invoke-static {v8, v15}, Lrzj;->g(Laeiu;Ljava/lang/String;)Lwyx;

    .line 265
    .line 266
    .line 267
    move-result-object v15

    .line 268
    invoke-virtual {v15}, Lwyx;->isEmpty()Z

    .line 269
    .line 270
    .line 271
    move-result v22

    .line 272
    if-eqz v22, :cond_8

    .line 273
    .line 274
    move-object/from16 v15, v20

    .line 275
    .line 276
    goto :goto_7

    .line 277
    :cond_8
    invoke-static {v15}, La;->c(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 278
    .line 279
    .line 280
    move-result-object v15

    .line 281
    invoke-virtual {v15}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 282
    .line 283
    .line 284
    move-result-object v15

    .line 285
    :goto_7
    invoke-virtual {v3}, Lscw;->b()Laayi;

    .line 286
    .line 287
    .line 288
    move-result-object v22

    .line 289
    move-object/from16 v23, v0

    .line 290
    .line 291
    move-object/from16 v0, v22

    .line 292
    .line 293
    check-cast v0, Lzli;

    .line 294
    .line 295
    iget-object v0, v0, Lzli;->m:Ljava/lang/String;

    .line 296
    .line 297
    invoke-virtual {v0}, Ljava/lang/String;->isEmpty()Z

    .line 298
    .line 299
    .line 300
    move-result v22

    .line 301
    if-eqz v22, :cond_9

    .line 302
    .line 303
    invoke-virtual {v3}, Lscw;->b()Laayi;

    .line 304
    .line 305
    .line 306
    move-result-object v22

    .line 307
    move-object/from16 v24, v0

    .line 308
    .line 309
    move-object/from16 v0, v22

    .line 310
    .line 311
    check-cast v0, Lzli;

    .line 312
    .line 313
    iget-object v0, v0, Lzli;->p:Laaxu;

    .line 314
    .line 315
    invoke-interface {v0}, Laaxu;->size()I

    .line 316
    .line 317
    .line 318
    move-result v0

    .line 319
    if-lez v0, :cond_a

    .line 320
    .line 321
    invoke-virtual {v3}, Lscw;->b()Laayi;

    .line 322
    .line 323
    .line 324
    move-result-object v0

    .line 325
    check-cast v0, Lzli;

    .line 326
    .line 327
    iget-object v0, v0, Lzli;->p:Laaxu;

    .line 328
    .line 329
    const/4 v1, 0x0

    .line 330
    invoke-interface {v0, v1}, Laaxu;->get(I)Ljava/lang/Object;

    .line 331
    .line 332
    .line 333
    move-result-object v0

    .line 334
    check-cast v0, Ljava/lang/String;

    .line 335
    .line 336
    goto :goto_8

    .line 337
    :cond_9
    move-object/from16 v24, v0

    .line 338
    .line 339
    :cond_a
    move-object/from16 v0, v24

    .line 340
    .line 341
    :goto_8
    invoke-virtual {v3}, Lscw;->b()Laayi;

    .line 342
    .line 343
    .line 344
    move-result-object v1

    .line 345
    check-cast v1, Lzli;

    .line 346
    .line 347
    iget-object v1, v1, Lzli;->l:Ljava/lang/String;

    .line 348
    .line 349
    sget-object v22, Laeiu;->a:Laeiu;

    .line 350
    .line 351
    move-wide/from16 v24, v5

    .line 352
    .line 353
    invoke-virtual/range {v22 .. v22}, Laaxe;->n()Laawz;

    .line 354
    .line 355
    .line 356
    move-result-object v5

    .line 357
    move-wide/from16 v26, v13

    .line 358
    .line 359
    iget-wide v13, v3, Lscw;->b:J

    .line 360
    .line 361
    sget-object v6, Lrzj;->a:Ljava/lang/String;

    .line 362
    .line 363
    invoke-static {v5, v6, v13, v14}, Lrzj;->m(Laawz;Ljava/lang/String;J)V

    .line 364
    .line 365
    .line 366
    sget-object v6, Lrzj;->b:Ljava/lang/String;

    .line 367
    .line 368
    invoke-static {v5, v6, v0}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 369
    .line 370
    .line 371
    sget-object v0, Lrzj;->c:Ljava/lang/String;

    .line 372
    .line 373
    invoke-static {v5, v0, v1}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 374
    .line 375
    .line 376
    iget-object v0, v3, Lscw;->a:Lj$/time/Instant;

    .line 377
    .line 378
    iget-object v1, v9, Lzbr;->c:Ljava/lang/String;

    .line 379
    .line 380
    invoke-static {v8, v1}, Lrzj;->k(Laeiu;Ljava/lang/String;)Z

    .line 381
    .line 382
    .line 383
    move-result v1

    .line 384
    if-eqz v1, :cond_d

    .line 385
    .line 386
    iget-object v1, v9, Lzbr;->c:Ljava/lang/String;

    .line 387
    .line 388
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 389
    .line 390
    .line 391
    iget-object v6, v8, Laeiu;->b:Laayf;

    .line 392
    .line 393
    invoke-interface {v6, v1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 394
    .line 395
    .line 396
    move-result-object v1

    .line 397
    check-cast v1, Laeir;

    .line 398
    .line 399
    if-eqz v1, :cond_c

    .line 400
    .line 401
    iget v6, v1, Laeir;->b:I

    .line 402
    .line 403
    const/4 v8, 0x3

    .line 404
    if-ne v6, v8, :cond_b

    .line 405
    .line 406
    iget-object v1, v1, Laeir;->c:Ljava/lang/Object;

    .line 407
    .line 408
    check-cast v1, Laeiw;

    .line 409
    .line 410
    goto :goto_9

    .line 411
    :cond_b
    sget-object v1, Laeiw;->a:Laeiw;

    .line 412
    .line 413
    :goto_9
    iget-object v1, v1, Laeiw;->b:Laaxo;

    .line 414
    .line 415
    const/4 v6, 0x0

    .line 416
    invoke-interface {v1, v6}, Laaxo;->a(I)J

    .line 417
    .line 418
    .line 419
    move-result-wide v8

    .line 420
    sget-object v1, Lrzj;->d:Ljava/lang/String;

    .line 421
    .line 422
    invoke-static {v5, v1, v8, v9}, Lrzj;->m(Laawz;Ljava/lang/String;J)V

    .line 423
    .line 424
    .line 425
    cmp-long v1, v8, v16

    .line 426
    .line 427
    if-lez v1, :cond_d

    .line 428
    .line 429
    invoke-static {v8, v9}, Lj$/time/Instant;->ofEpochMilli(J)Lj$/time/Instant;

    .line 430
    .line 431
    .line 432
    move-result-object v0

    .line 433
    goto :goto_a

    .line 434
    :cond_c
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 435
    .line 436
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 437
    .line 438
    .line 439
    throw v0

    .line 440
    :cond_d
    :goto_a
    invoke-virtual {v3}, Lscw;->b()Laayi;

    .line 441
    .line 442
    .line 443
    move-result-object v1

    .line 444
    check-cast v1, Lzli;

    .line 445
    .line 446
    invoke-static {v0, v1}, Lsdb;->d(Lj$/time/Instant;Lzli;)Ljava/lang/String;

    .line 447
    .line 448
    .line 449
    move-result-object v0

    .line 450
    invoke-static {v5, v0}, Lsdb;->j(Laawz;Ljava/lang/String;)V

    .line 451
    .line 452
    .line 453
    sget-object v0, Lrzj;->e:Ljava/lang/String;

    .line 454
    .line 455
    move-object/from16 v1, v19

    .line 456
    .line 457
    invoke-static {v5, v0, v1}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 458
    .line 459
    .line 460
    sget-object v0, Lrzj;->f:Ljava/lang/String;

    .line 461
    .line 462
    invoke-static {v5, v0, v15}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 463
    .line 464
    .line 465
    sget-object v0, Lrzj;->g:Ljava/lang/String;

    .line 466
    .line 467
    invoke-static {v5, v0, v2}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 468
    .line 469
    .line 470
    sget-object v0, Lrzj;->h:Ljava/lang/String;

    .line 471
    .line 472
    invoke-static {v5, v0, v7}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 473
    .line 474
    .line 475
    sget-object v0, Lrzj;->i:Ljava/lang/String;

    .line 476
    .line 477
    sget-object v2, Lrzj;->t:Lwrg;

    .line 478
    .line 479
    invoke-virtual {v2, v10}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 480
    .line 481
    .line 482
    move-result-object v6

    .line 483
    invoke-static {v5, v0, v6}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 484
    .line 485
    .line 486
    sget-object v0, Lrzj;->j:Ljava/lang/String;

    .line 487
    .line 488
    invoke-virtual {v2, v11}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 489
    .line 490
    .line 491
    move-result-object v6

    .line 492
    invoke-static {v5, v0, v6}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 493
    .line 494
    .line 495
    sget-object v0, Lrzj;->k:Ljava/lang/String;

    .line 496
    .line 497
    invoke-virtual {v2, v12}, Lwrg;->b(Ljava/lang/Iterable;)Ljava/lang/String;

    .line 498
    .line 499
    .line 500
    move-result-object v2

    .line 501
    invoke-static {v5, v0, v2}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 502
    .line 503
    .line 504
    sget-object v0, Lrzj;->l:Ljava/lang/String;

    .line 505
    .line 506
    invoke-static {v5, v0, v4}, Lrzj;->l(Laawz;Ljava/lang/String;Ljava/lang/String;)V

    .line 507
    .line 508
    .line 509
    sget-object v0, Lrzj;->m:Ljava/lang/String;

    .line 510
    .line 511
    move-wide/from16 v13, v26

    .line 512
    .line 513
    invoke-static {v5, v0, v13, v14}, Lrzj;->m(Laawz;Ljava/lang/String;J)V

    .line 514
    .line 515
    .line 516
    sget-object v0, Lrzj;->n:Ljava/lang/String;

    .line 517
    .line 518
    move-wide/from16 v6, v24

    .line 519
    .line 520
    invoke-static {v5, v0, v6, v7}, Lrzj;->m(Laawz;Ljava/lang/String;J)V

    .line 521
    .line 522
    .line 523
    sget-object v0, Laeip;->a:Laeip;

    .line 524
    .line 525
    invoke-virtual {v0}, Laaxe;->n()Laawz;

    .line 526
    .line 527
    .line 528
    move-result-object v0

    .line 529
    invoke-virtual {v0}, Laawz;->O()V

    .line 530
    .line 531
    .line 532
    iget-object v2, v0, Laawz;->b:Laaxe;

    .line 533
    .line 534
    check-cast v2, Laeip;

    .line 535
    .line 536
    invoke-virtual {v5}, Laawz;->J()Laaxe;

    .line 537
    .line 538
    .line 539
    move-result-object v4

    .line 540
    check-cast v4, Laeiu;

    .line 541
    .line 542
    invoke-static {v4}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 543
    .line 544
    .line 545
    iput-object v4, v2, Laeip;->c:Laeiu;

    .line 546
    .line 547
    iget v4, v2, Laeip;->b:I

    .line 548
    .line 549
    or-int/lit8 v4, v4, 0x1

    .line 550
    .line 551
    iput v4, v2, Laeip;->b:I

    .line 552
    .line 553
    invoke-virtual {v0}, Laawz;->J()Laaxe;

    .line 554
    .line 555
    .line 556
    move-result-object v0

    .line 557
    check-cast v0, Laeip;

    .line 558
    .line 559
    :goto_b
    move-object/from16 v2, p0

    .line 560
    .line 561
    if-eqz v0, :cond_f

    .line 562
    .line 563
    iget-object v4, v2, Lrzj;->w:Ljava/util/ArrayDeque;

    .line 564
    .line 565
    new-instance v5, Lryf;

    .line 566
    .line 567
    move-object/from16 v6, v23

    .line 568
    .line 569
    iget-object v6, v6, Lryf;->b:Ljava/lang/Object;

    .line 570
    .line 571
    invoke-virtual {v0}, Laavp;->j()[B

    .line 572
    .line 573
    .line 574
    move-result-object v0

    .line 575
    check-cast v6, [B

    .line 576
    .line 577
    invoke-direct {v5, v6, v0}, Lryf;-><init>([B[B)V

    .line 578
    .line 579
    .line 580
    invoke-virtual {v4, v5}, Ljava/util/ArrayDeque;->add(Ljava/lang/Object;)Z

    .line 581
    .line 582
    .line 583
    goto :goto_c

    .line 584
    :cond_e
    new-instance v0, Ljava/lang/IllegalArgumentException;

    .line 585
    .line 586
    invoke-direct {v0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 587
    .line 588
    .line 589
    throw v0

    .line 590
    :catch_0
    move-exception v0

    .line 591
    move-object v2, v1

    .line 592
    move-object v1, v5

    .line 593
    move-object/from16 v21, v6

    .line 594
    .line 595
    move-object/from16 v20, v7

    .line 596
    .line 597
    sget-object v4, Lrzj;->o:Lxhg;

    .line 598
    .line 599
    invoke-virtual {v4}, Lxgw;->d()Lxhu;

    .line 600
    .line 601
    .line 602
    move-result-object v4

    .line 603
    check-cast v4, Lxhd;

    .line 604
    .line 605
    invoke-interface {v4, v0}, Lxhd;->i(Ljava/lang/Throwable;)Lxhu;

    .line 606
    .line 607
    .line 608
    move-result-object v0

    .line 609
    check-cast v0, Lxhd;

    .line 610
    .line 611
    const/16 v4, 0xcc

    .line 612
    .line 613
    const-string v5, "EmojiPredictionEvalMaterializer.java"

    .line 614
    .line 615
    const-string v6, "com/google/android/libraries/inputmethod/trainingcache/impls/nebulaematerializer/EmojiPredictionEvalMaterializer"

    .line 616
    .line 617
    const-string v7, "fillResults"

    .line 618
    .line 619
    invoke-interface {v0, v6, v7, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 620
    .line 621
    .line 622
    move-result-object v0

    .line 623
    check-cast v0, Lxhd;

    .line 624
    .line 625
    iget-wide v4, v3, Lscw;->b:J

    .line 626
    .line 627
    const-string v6, "[EmojiPredictionEvalMaterializer] Failed to parse native emoji_candidate Example for session %d."

    .line 628
    .line 629
    invoke-interface {v0, v6, v4, v5}, Lxhd;->v(Ljava/lang/String;J)V

    .line 630
    .line 631
    .line 632
    :cond_f
    :goto_c
    move-object v5, v1

    .line 633
    move-object v1, v2

    .line 634
    move-object/from16 v7, v20

    .line 635
    .line 636
    move-object/from16 v6, v21

    .line 637
    .line 638
    goto/16 :goto_3

    .line 639
    .line 640
    :cond_10
    move-object v2, v1

    .line 641
    move-object v1, v2

    .line 642
    goto/16 :goto_0

    .line 643
    .line 644
    :cond_11
    return-void
.end method
