.class public abstract Lhko;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lhlg;


# static fields
.field private static final l:Lxhg;

.field private static final m:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

.field private static final n:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

.field private static final o:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

.field private static final z:Ldis;


# instance fields
.field public a:I

.field public b:I

.field public c:Z

.field public d:Z

.field public e:Ljava/lang/String;

.field public f:I

.field public volatile g:Z

.field public h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

.field public final i:Ljava/util/ArrayList;

.field public j:Lhlh;

.field public final k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

.field private p:Z

.field private q:Z

.field private r:Z

.field private s:Ljava/util/ArrayList;

.field private final t:Ljava/util/ArrayList;

.field private final u:Ljava/util/List;

.field private final v:Ljava/util/BitSet;

.field private w:I

.field private final x:Lozj;

.field private final y:[Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/hmm/AbstractHmmEngineWrapper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lhko;->l:Lxhg;

    .line 8
    .line 9
    new-instance v0, Ldis;

    .line 10
    .line 11
    const-string v1, ""

    .line 12
    .line 13
    const/4 v2, 0x0

    .line 14
    invoke-direct {v0, v1, v2}, Ldis;-><init>(Ljava/lang/Object;[B)V

    .line 15
    .line 16
    .line 17
    sput-object v0, Lhko;->z:Ldis;

    .line 18
    .line 19
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 20
    .line 21
    const/16 v1, 0x7fff

    .line 22
    .line 23
    invoke-direct {v0, v1, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 24
    .line 25
    .line 26
    sput-object v0, Lhko;->m:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 27
    .line 28
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 29
    .line 30
    const/4 v1, -0x1

    .line 31
    invoke-direct {v0, v1, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 32
    .line 33
    .line 34
    sput-object v0, Lhko;->n:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 35
    .line 36
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 37
    .line 38
    const/4 v1, 0x0

    .line 39
    invoke-direct {v0, v1, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 40
    .line 41
    .line 42
    sput-object v0, Lhko;->o:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 43
    .line 44
    return-void
.end method

.method public constructor <init>(Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;)V
    .locals 3

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, -0x1

    .line 5
    iput v0, p0, Lhko;->a:I

    .line 6
    .line 7
    iput v0, p0, Lhko;->b:I

    .line 8
    .line 9
    const/4 v1, 0x1

    .line 10
    iput-boolean v1, p0, Lhko;->c:Z

    .line 11
    .line 12
    iput-boolean v1, p0, Lhko;->d:Z

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    iput-boolean v2, p0, Lhko;->g:Z

    .line 16
    .line 17
    new-instance v2, Ljava/util/ArrayList;

    .line 18
    .line 19
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 20
    .line 21
    .line 22
    iput-object v2, p0, Lhko;->i:Ljava/util/ArrayList;

    .line 23
    .line 24
    new-instance v2, Ljava/util/ArrayList;

    .line 25
    .line 26
    invoke-direct {v2}, Ljava/util/ArrayList;-><init>()V

    .line 27
    .line 28
    .line 29
    iput-object v2, p0, Lhko;->t:Ljava/util/ArrayList;

    .line 30
    .line 31
    new-instance v2, Ljava/util/LinkedList;

    .line 32
    .line 33
    invoke-direct {v2}, Ljava/util/LinkedList;-><init>()V

    .line 34
    .line 35
    .line 36
    iput-object v2, p0, Lhko;->u:Ljava/util/List;

    .line 37
    .line 38
    new-instance v2, Ljava/util/BitSet;

    .line 39
    .line 40
    invoke-direct {v2}, Ljava/util/BitSet;-><init>()V

    .line 41
    .line 42
    .line 43
    iput-object v2, p0, Lhko;->v:Ljava/util/BitSet;

    .line 44
    .line 45
    iput v0, p0, Lhko;->w:I

    .line 46
    .line 47
    new-instance v0, Lozj;

    .line 48
    .line 49
    invoke-direct {v0}, Lozj;-><init>()V

    .line 50
    .line 51
    .line 52
    iput-object v0, p0, Lhko;->x:Lozj;

    .line 53
    .line 54
    new-array v0, v1, [Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;

    .line 55
    .line 56
    iput-object v0, p0, Lhko;->y:[Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;

    .line 57
    .line 58
    iput-object p1, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 59
    .line 60
    return-void
.end method

.method public static G(Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;JZ)Lhld;
    .locals 9

    .line 1
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->y(J)Z

    .line 2
    .line 3
    .line 4
    move-result v5

    .line 5
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->v(J)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eqz v5, :cond_0

    .line 10
    .line 11
    move-object v2, v1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 14
    .line 15
    invoke-virtual {v0}, Lnjw;->a()J

    .line 16
    .line 17
    .line 18
    move-result-wide v2

    .line 19
    invoke-static {v2, v3, p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetTokenConfidentString(JJ)Ljava/lang/String;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    move-object v2, v0

    .line 24
    :goto_0
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->u(J)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object v3

    .line 28
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->h(J)I

    .line 29
    .line 30
    .line 31
    move-result v4

    .line 32
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->z(J)Z

    .line 33
    .line 34
    .line 35
    move-result v6

    .line 36
    invoke-virtual {p0, p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->m(J)Lhlj;

    .line 37
    .line 38
    .line 39
    move-result-object v8

    .line 40
    new-instance v0, Lhld;

    .line 41
    .line 42
    move v7, p3

    .line 43
    invoke-direct/range {v0 .. v8}, Lhld;-><init>(Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;IZZZLhlj;)V

    .line 44
    .line 45
    .line 46
    return-object v0
.end method

.method private final L()I
    .locals 2

    .line 1
    iget-object v0, p0, Lhko;->t:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lhko;->f:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-static {v0}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 17
    .line 18
    iget p0, p0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 19
    .line 20
    :goto_0
    return p0
.end method

.method private final M()I
    .locals 2

    .line 1
    iget-object v0, p0, Lhko;->i:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    iget p0, p0, Lhko;->f:I

    .line 10
    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-static {v0}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 17
    .line 18
    iget p0, p0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 19
    .line 20
    :goto_0
    return p0
.end method

.method private static N(Ljava/util/ArrayList;)Ljava/lang/Object;
    .locals 1

    .line 1
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    add-int/lit8 v0, v0, -0x1

    .line 6
    .line 7
    invoke-virtual {p0, v0}, Ljava/util/ArrayList;->remove(I)Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    return-object p0
.end method

.method private final O()V
    .locals 7

    .line 1
    iget-boolean v0, p0, Lhko;->g:Z

    .line 2
    .line 3
    if-nez v0, :cond_2

    .line 4
    .line 5
    iget-boolean v0, p0, Lhko;->p:Z

    .line 6
    .line 7
    if-nez v0, :cond_2

    .line 8
    .line 9
    const/4 v0, 0x1

    .line 10
    iput-boolean v0, p0, Lhko;->p:Z

    .line 11
    .line 12
    iget-object v0, p0, Lhko;->e:Ljava/lang/String;

    .line 13
    .line 14
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 15
    .line 16
    .line 17
    move-result v0

    .line 18
    if-nez v0, :cond_2

    .line 19
    .line 20
    iget-object v0, p0, Lhko;->e:Ljava/lang/String;

    .line 21
    .line 22
    const/4 v1, 0x0

    .line 23
    move v2, v1

    .line 24
    :goto_0
    invoke-virtual {v0}, Ljava/lang/String;->length()I

    .line 25
    .line 26
    .line 27
    move-result v3

    .line 28
    if-ge v2, v3, :cond_1

    .line 29
    .line 30
    invoke-virtual {v0, v2}, Ljava/lang/String;->codePointAt(I)I

    .line 31
    .line 32
    .line 33
    move-result v3

    .line 34
    invoke-static {v3}, Ljava/lang/Character;->charCount(I)I

    .line 35
    .line 36
    .line 37
    move-result v3

    .line 38
    iget-object v4, p0, Lhko;->y:[Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;

    .line 39
    .line 40
    add-int/2addr v3, v2

    .line 41
    new-instance v5, Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;

    .line 42
    .line 43
    invoke-virtual {v0, v2, v3}, Ljava/lang/String;->substring(II)Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    const/4 v6, 0x0

    .line 48
    invoke-direct {v5, v2, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;-><init>(Ljava/lang/String;F)V

    .line 49
    .line 50
    .line 51
    aput-object v5, v4, v1

    .line 52
    .line 53
    iget-object v2, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 54
    .line 55
    sget-object v5, Lhlj;->c:Lhlj;

    .line 56
    .line 57
    invoke-virtual {v2, v4, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a([Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;Lhlj;)I

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-lez v2, :cond_0

    .line 62
    .line 63
    move v2, v3

    .line 64
    goto :goto_0

    .line 65
    :cond_0
    invoke-virtual {p0}, Lhko;->t()V

    .line 66
    .line 67
    .line 68
    goto :goto_1

    .line 69
    :cond_1
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 70
    .line 71
    sget-object v1, Lhlr;->b:Lhlr;

    .line 72
    .line 73
    const/16 v2, 0x7fff

    .line 74
    .line 75
    invoke-virtual {v0, v2, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->A(ILhlr;)Z

    .line 76
    .line 77
    .line 78
    iget-boolean p0, p0, Lhko;->r:Z

    .line 79
    .line 80
    if-eqz p0, :cond_2

    .line 81
    .line 82
    sget-object p0, Lhlr;->c:Lhlr;

    .line 83
    .line 84
    invoke-virtual {v0, v2, p0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->A(ILhlr;)Z

    .line 85
    .line 86
    .line 87
    :cond_2
    :goto_1
    return-void
.end method

.method private final P(I)V
    .locals 4

    .line 1
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->b()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-ge p1, v1, :cond_3

    .line 8
    .line 9
    iget-object v1, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 10
    .line 11
    invoke-virtual {v1}, Lnjw;->a()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    invoke-static {v1, v2, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetCandidateRange(JI)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 16
    .line 17
    .line 18
    move-result-object v1

    .line 19
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 20
    .line 21
    invoke-virtual {v0}, Lnjw;->a()J

    .line 22
    .line 23
    .line 24
    move-result-wide v2

    .line 25
    invoke-static {v2, v3, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeSelectCandidate(JI)Z

    .line 26
    .line 27
    .line 28
    move-result p1

    .line 29
    if-eqz p1, :cond_2

    .line 30
    .line 31
    iget-object p1, p0, Lhko;->t:Ljava/util/ArrayList;

    .line 32
    .line 33
    invoke-virtual {p1, v1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 34
    .line 35
    .line 36
    iget-object p1, p0, Lhko;->i:Ljava/util/ArrayList;

    .line 37
    .line 38
    invoke-virtual {p1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 39
    .line 40
    .line 41
    move-result v0

    .line 42
    if-nez v0, :cond_0

    .line 43
    .line 44
    iget v0, v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 45
    .line 46
    invoke-static {p1}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 47
    .line 48
    .line 49
    move-result-object p1

    .line 50
    check-cast p1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 51
    .line 52
    iget p1, p1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 53
    .line 54
    if-gt v0, p1, :cond_0

    .line 55
    .line 56
    invoke-virtual {p0}, Lhko;->x()V

    .line 57
    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_0
    invoke-virtual {p0, v1}, Lhko;->k(Lcom/google/android/apps/inputmethod/libs/hmm/Range;)V

    .line 61
    .line 62
    .line 63
    :goto_0
    iget-object p0, p0, Lhko;->j:Lhlh;

    .line 64
    .line 65
    if-eqz p0, :cond_1

    .line 66
    .line 67
    const/4 p1, 0x3

    .line 68
    iget v0, v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 69
    .line 70
    invoke-interface {p0, p1, v0}, Lhlh;->I(II)V

    .line 71
    .line 72
    .line 73
    :cond_1
    return-void

    .line 74
    :cond_2
    new-instance p0, Lhky;

    .line 75
    .line 76
    invoke-direct {p0}, Lhky;-><init>()V

    .line 77
    .line 78
    .line 79
    throw p0

    .line 80
    :cond_3
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 81
    .line 82
    sget-object v1, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 83
    .line 84
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 85
    .line 86
    .line 87
    move-result-object p1

    .line 88
    const/4 v2, 0x2

    .line 89
    new-array v2, v2, [Ljava/lang/Object;

    .line 90
    .line 91
    const/4 v3, 0x0

    .line 92
    aput-object p1, v2, v3

    .line 93
    .line 94
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->b()I

    .line 95
    .line 96
    .line 97
    move-result p1

    .line 98
    invoke-static {p1}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 99
    .line 100
    .line 101
    move-result-object p1

    .line 102
    const/4 v0, 0x1

    .line 103
    aput-object p1, v2, v0

    .line 104
    .line 105
    const-string p1, "candidate index: %d, which is >= CandidateCount %d"

    .line 106
    .line 107
    invoke-static {v1, p1, v2}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 108
    .line 109
    .line 110
    move-result-object p1

    .line 111
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 112
    .line 113
    .line 114
    throw p0
.end method

.method private final Q()V
    .locals 4

    .line 1
    iget-boolean v0, p0, Lhko;->p:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean v0, p0, Lhko;->q:Z

    .line 6
    .line 7
    if-nez v0, :cond_1

    .line 8
    .line 9
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 10
    .line 11
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->n()Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 12
    .line 13
    .line 14
    move-result-object v1

    .line 15
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->a()Z

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    if-nez v2, :cond_0

    .line 20
    .line 21
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 22
    .line 23
    invoke-virtual {v0}, Lnjw;->a()J

    .line 24
    .line 25
    .line 26
    move-result-wide v2

    .line 27
    invoke-static {v2, v3, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeSelectRange(JLcom/google/android/apps/inputmethod/libs/hmm/Range;)Z

    .line 28
    .line 29
    .line 30
    move-result v0

    .line 31
    if-nez v0, :cond_0

    .line 32
    .line 33
    invoke-virtual {p0}, Lhko;->t()V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    const/4 v0, 0x1

    .line 38
    iput-boolean v0, p0, Lhko;->q:Z

    .line 39
    .line 40
    iget v0, v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 41
    .line 42
    iput v0, p0, Lhko;->f:I

    .line 43
    .line 44
    :cond_1
    :goto_0
    return-void
.end method

.method private final R(Ljava/lang/String;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 4
    .line 5
    invoke-virtual {v0}, Lnjw;->a()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    invoke-static {v0, v1, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetDataSourceIndex(JLjava/lang/String;)I

    .line 10
    .line 11
    .line 12
    move-result p1

    .line 13
    if-ltz p1, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lhko;->v:Ljava/util/BitSet;

    .line 16
    .line 17
    invoke-virtual {p0, p1}, Ljava/util/BitSet;->set(I)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method private final S()V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lhko;->s:Ljava/util/ArrayList;

    .line 3
    .line 4
    iget-boolean v0, p0, Lhko;->d:Z

    .line 5
    .line 6
    if-eqz v0, :cond_1

    .line 7
    .line 8
    iget-boolean v0, p0, Lhko;->g:Z

    .line 9
    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    invoke-direct {p0}, Lhko;->L()I

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    invoke-direct {p0}, Lhko;->M()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    invoke-static {v0, v1}, Ljava/lang/Math;->max(II)I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    new-instance v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 25
    .line 26
    invoke-virtual {p0}, Lhko;->a()I

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    invoke-direct {v1, v0, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 31
    .line 32
    .line 33
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->a()Z

    .line 34
    .line 35
    .line 36
    move-result v0

    .line 37
    if-nez v0, :cond_1

    .line 38
    .line 39
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 40
    .line 41
    iget-object v2, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 42
    .line 43
    invoke-virtual {v2}, Lnjw;->a()J

    .line 44
    .line 45
    .line 46
    move-result-wide v2

    .line 47
    invoke-static {v2, v3, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeFillTokenCandidateList(JLcom/google/android/apps/inputmethod/libs/hmm/Range;)Z

    .line 48
    .line 49
    .line 50
    move-result v1

    .line 51
    if-eqz v1, :cond_1

    .line 52
    .line 53
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->f()I

    .line 54
    .line 55
    .line 56
    move-result v1

    .line 57
    invoke-static {v1}, Lwcs;->ab(I)Ljava/util/ArrayList;

    .line 58
    .line 59
    .line 60
    move-result-object v2

    .line 61
    iput-object v2, p0, Lhko;->s:Ljava/util/ArrayList;

    .line 62
    .line 63
    const/4 v2, 0x0

    .line 64
    :goto_0
    if-ge v2, v1, :cond_1

    .line 65
    .line 66
    iget-object v3, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 67
    .line 68
    invoke-virtual {v3}, Lnjw;->a()J

    .line 69
    .line 70
    .line 71
    move-result-wide v3

    .line 72
    invoke-static {v3, v4, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetTokenCandidateString(JI)Ljava/lang/String;

    .line 73
    .line 74
    .line 75
    move-result-object v3

    .line 76
    iget-object v4, p0, Lhko;->s:Ljava/util/ArrayList;

    .line 77
    .line 78
    iget-object v5, p0, Lhko;->x:Lozj;

    .line 79
    .line 80
    invoke-virtual {v5}, Lozj;->c()V

    .line 81
    .line 82
    .line 83
    iput-object v3, v5, Lozj;->b:Ljava/lang/CharSequence;

    .line 84
    .line 85
    iget-object v6, p0, Lhko;->j:Lhlh;

    .line 86
    .line 87
    if-eqz v6, :cond_0

    .line 88
    .line 89
    invoke-interface {v6, v3}, Lhlh;->ao(Ljava/lang/String;)Ljava/lang/String;

    .line 90
    .line 91
    .line 92
    move-result-object v3

    .line 93
    :cond_0
    iput-object v3, v5, Lozj;->c:Ljava/lang/String;

    .line 94
    .line 95
    sget-object v3, Lozl;->e:Lozl;

    .line 96
    .line 97
    iput-object v3, v5, Lozj;->e:Lozl;

    .line 98
    .line 99
    invoke-static {v2}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 100
    .line 101
    .line 102
    move-result-object v3

    .line 103
    iput-object v3, v5, Lozj;->m:Ljava/lang/Object;

    .line 104
    .line 105
    iput v2, v5, Lozj;->k:I

    .line 106
    .line 107
    invoke-virtual {v5}, Lozj;->a()Lozm;

    .line 108
    .line 109
    .line 110
    move-result-object v3

    .line 111
    invoke-virtual {v4, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 112
    .line 113
    .line 114
    add-int/lit8 v2, v2, 0x1

    .line 115
    .line 116
    goto :goto_0

    .line 117
    :cond_1
    return-void
.end method

.method private final T(I)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 2
    .line 3
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->r(I)Lhlr;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lhlr;->b:Lhlr;

    .line 8
    .line 9
    invoke-virtual {p0, p1}, Lhlr;->compareTo(Ljava/lang/Enum;)I

    .line 10
    .line 11
    .line 12
    move-result p0

    .line 13
    if-ltz p0, :cond_0

    .line 14
    .line 15
    const/4 p0, 0x1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    const/4 p0, 0x0

    .line 18
    :goto_0
    return p0
.end method


# virtual methods
.method public final A()Z
    .locals 10

    .line 1
    iget-boolean v0, p0, Lhko;->g:Z

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_2

    .line 5
    .line 6
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 7
    .line 8
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->d()I

    .line 9
    .line 10
    .line 11
    move-result v2

    .line 12
    move v3, v1

    .line 13
    :goto_0
    if-ge v3, v2, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0, v3}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->j(I)J

    .line 16
    .line 17
    .line 18
    move-result-wide v4

    .line 19
    invoke-virtual {v0, v4, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->p(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 20
    .line 21
    .line 22
    move-result-object v6

    .line 23
    iget v6, v6, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 24
    .line 25
    iget v7, p0, Lhko;->f:I

    .line 26
    .line 27
    if-lt v6, v7, :cond_0

    .line 28
    .line 29
    invoke-virtual {v0, v4, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->e(J)I

    .line 30
    .line 31
    .line 32
    move-result v6

    .line 33
    move v7, v1

    .line 34
    :goto_1
    if-ge v7, v6, :cond_0

    .line 35
    .line 36
    invoke-virtual {v0, v4, v5, v7}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->k(JI)J

    .line 37
    .line 38
    .line 39
    move-result-wide v8

    .line 40
    invoke-virtual {v0, v8, v9}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->m(J)Lhlj;

    .line 41
    .line 42
    .line 43
    move-result-object v8

    .line 44
    sget-object v9, Lhlj;->b:Lhlj;

    .line 45
    .line 46
    if-ne v8, v9, :cond_2

    .line 47
    .line 48
    add-int/lit8 v7, v7, 0x1

    .line 49
    .line 50
    goto :goto_1

    .line 51
    :cond_0
    add-int/lit8 v3, v3, 0x1

    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_1
    const/4 v1, 0x1

    .line 55
    :cond_2
    return v1
.end method

.method public final B(Z)Z
    .locals 4

    .line 1
    invoke-direct {p0}, Lhko;->L()I

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    invoke-virtual {p0}, Lhko;->a()I

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-lt v0, v1, :cond_0

    .line 10
    .line 11
    const/4 p1, 0x1

    .line 12
    goto :goto_1

    .line 13
    :cond_0
    iget-object p0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 14
    .line 15
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->d()I

    .line 16
    .line 17
    .line 18
    move-result v0

    .line 19
    add-int/lit8 v0, v0, -0x1

    .line 20
    .line 21
    :goto_0
    if-ltz v0, :cond_3

    .line 22
    .line 23
    invoke-virtual {p0, v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->j(I)J

    .line 24
    .line 25
    .line 26
    move-result-wide v1

    .line 27
    invoke-virtual {p0, v1, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->x(J)Z

    .line 28
    .line 29
    .line 30
    move-result v3

    .line 31
    if-eqz v3, :cond_1

    .line 32
    .line 33
    invoke-virtual {p0, v1, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->w(J)Z

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    goto :goto_1

    .line 38
    :cond_1
    if-nez p1, :cond_2

    .line 39
    .line 40
    const/4 p1, 0x0

    .line 41
    goto :goto_1

    .line 42
    :cond_2
    add-int/lit8 v0, v0, -0x1

    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_3
    :goto_1
    return p1
.end method

.method public final C(Lozm;)Z
    .locals 2

    .line 1
    iget-object v0, p1, Lozm;->e:Lozl;

    .line 2
    .line 3
    sget-object v1, Lozl;->a:Lozl;

    .line 4
    .line 5
    if-eq v0, v1, :cond_0

    .line 6
    .line 7
    sget-object v1, Lozl;->h:Lozl;

    .line 8
    .line 9
    if-ne v0, v1, :cond_1

    .line 10
    .line 11
    :cond_0
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 12
    .line 13
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->b()I

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    invoke-virtual {p0, p1, v0}, Lhko;->D(Lozm;I)Z

    .line 18
    .line 19
    .line 20
    move-result p0

    .line 21
    if-eqz p0, :cond_1

    .line 22
    .line 23
    const/4 p0, 0x1

    .line 24
    goto :goto_0

    .line 25
    :cond_1
    const/4 p0, 0x0

    .line 26
    :goto_0
    return p0
.end method

.method public final D(Lozm;I)Z
    .locals 1

    .line 1
    iget-boolean p0, p0, Lhko;->c:Z

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-eqz p0, :cond_0

    .line 5
    .line 6
    if-eqz p1, :cond_0

    .line 7
    .line 8
    iget-object p0, p1, Lozm;->m:Ljava/lang/Object;

    .line 9
    .line 10
    instance-of p1, p0, Ljava/lang/Integer;

    .line 11
    .line 12
    if-eqz p1, :cond_0

    .line 13
    .line 14
    check-cast p0, Ljava/lang/Integer;

    .line 15
    .line 16
    invoke-virtual {p0}, Ljava/lang/Integer;->intValue()I

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-ltz p0, :cond_0

    .line 21
    .line 22
    if-ge p0, p2, :cond_0

    .line 23
    .line 24
    const/4 v0, 0x1

    .line 25
    :cond_0
    return v0
.end method

.method public final E()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lhko;->t:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_1

    .line 8
    .line 9
    iget-boolean v1, p0, Lhko;->c:Z

    .line 10
    .line 11
    if-eqz v1, :cond_1

    .line 12
    .line 13
    invoke-static {v0}, Lhko;->N(Ljava/util/ArrayList;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 18
    .line 19
    iget-object v1, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 20
    .line 21
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 22
    .line 23
    invoke-virtual {v1}, Lnjw;->a()J

    .line 24
    .line 25
    .line 26
    move-result-wide v1

    .line 27
    invoke-static {v1, v2, v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeUnconvertSegments(JLcom/google/android/apps/inputmethod/libs/hmm/Range;)Z

    .line 28
    .line 29
    .line 30
    iget-object v1, p0, Lhko;->i:Ljava/util/ArrayList;

    .line 31
    .line 32
    invoke-virtual {v1}, Ljava/util/ArrayList;->isEmpty()Z

    .line 33
    .line 34
    .line 35
    move-result v2

    .line 36
    if-nez v2, :cond_0

    .line 37
    .line 38
    iget v2, v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 39
    .line 40
    invoke-static {v1}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 41
    .line 42
    .line 43
    move-result-object v1

    .line 44
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 45
    .line 46
    iget v1, v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 47
    .line 48
    if-gt v2, v1, :cond_0

    .line 49
    .line 50
    invoke-virtual {p0}, Lhko;->x()V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    invoke-virtual {p0, v0}, Lhko;->k(Lcom/google/android/apps/inputmethod/libs/hmm/Range;)V

    .line 55
    .line 56
    .line 57
    :goto_0
    const/4 p0, 0x1

    .line 58
    goto :goto_1

    .line 59
    :cond_1
    const/4 p0, 0x0

    .line 60
    :goto_1
    return p0
.end method

.method public final F()Z
    .locals 4

    .line 1
    iget-object v0, p0, Lhko;->i:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    if-nez v1, :cond_0

    .line 8
    .line 9
    invoke-direct {p0}, Lhko;->L()I

    .line 10
    .line 11
    .line 12
    move-result v1

    .line 13
    invoke-static {v0}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v2

    .line 17
    check-cast v2, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 18
    .line 19
    iget v2, v2, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 20
    .line 21
    if-gt v1, v2, :cond_0

    .line 22
    .line 23
    invoke-static {v0}, Lwcs;->az(Ljava/lang/Iterable;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    move-result-object v1

    .line 27
    check-cast v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 28
    .line 29
    invoke-static {v0}, Lhko;->N(Ljava/util/ArrayList;)Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 33
    .line 34
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 35
    .line 36
    invoke-virtual {v0}, Lnjw;->a()J

    .line 37
    .line 38
    .line 39
    move-result-wide v2

    .line 40
    invoke-static {v2, v3, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeUnselectTokens(JLcom/google/android/apps/inputmethod/libs/hmm/Range;)Z

    .line 41
    .line 42
    .line 43
    invoke-virtual {p0, v1}, Lhko;->k(Lcom/google/android/apps/inputmethod/libs/hmm/Range;)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {p0}, Lhko;->q()V

    .line 47
    .line 48
    .line 49
    const/4 p0, 0x1

    .line 50
    goto :goto_0

    .line 51
    :cond_0
    const/4 p0, 0x0

    .line 52
    :goto_0
    return p0
.end method

.method public final H(IILqey;Lhlj;)V
    .locals 8

    .line 1
    iget-object p3, p3, Lqey;->e:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-virtual {p0}, Lhko;->a()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz p3, :cond_0

    .line 8
    .line 9
    iget-object v1, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 10
    .line 11
    new-instance v6, Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;

    .line 12
    .line 13
    invoke-virtual {p3}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p3

    .line 17
    const/4 v2, 0x0

    .line 18
    invoke-direct {v6, p3, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;-><init>(Ljava/lang/String;F)V

    .line 19
    .line 20
    .line 21
    iget-object p3, v1, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 22
    .line 23
    invoke-virtual {p3}, Lnjw;->a()J

    .line 24
    .line 25
    .line 26
    move-result-wide v2

    .line 27
    invoke-virtual {p4}, Lhlj;->ordinal()I

    .line 28
    .line 29
    .line 30
    move-result v7

    .line 31
    move v4, p1

    .line 32
    move v5, p2

    .line 33
    invoke-static/range {v2 .. v7}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeAddInputEdge(JIILcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;I)I

    .line 34
    .line 35
    .line 36
    move-result p1

    .line 37
    if-lez p1, :cond_0

    .line 38
    .line 39
    const/4 p1, 0x0

    .line 40
    iput-object p1, p0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 41
    .line 42
    invoke-virtual {p0}, Lhko;->x()V

    .line 43
    .line 44
    .line 45
    iget-object p0, p0, Lhko;->j:Lhlh;

    .line 46
    .line 47
    if-eqz p0, :cond_0

    .line 48
    .line 49
    const/4 p1, 0x1

    .line 50
    invoke-interface {p0, p1, v0}, Lhlh;->I(II)V

    .line 51
    .line 52
    .line 53
    :cond_0
    return-void
.end method

.method public final I([Lqey;[F)Z
    .locals 9

    .line 1
    if-eqz p1, :cond_4

    .line 2
    .line 3
    if-eqz p2, :cond_4

    .line 4
    .line 5
    array-length v0, p1

    .line 6
    if-eqz v0, :cond_4

    .line 7
    .line 8
    array-length v1, p2

    .line 9
    if-ne v0, v1, :cond_4

    .line 10
    .line 11
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 12
    .line 13
    .line 14
    move-result-wide v1

    .line 15
    invoke-direct {p0}, Lhko;->O()V

    .line 16
    .line 17
    .line 18
    invoke-direct {p0}, Lhko;->Q()V

    .line 19
    .line 20
    .line 21
    new-array v3, v0, [Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;

    .line 22
    .line 23
    const/4 v4, 0x0

    .line 24
    move v5, v4

    .line 25
    :goto_0
    if-ge v5, v0, :cond_1

    .line 26
    .line 27
    aget-object v6, p1, v5

    .line 28
    .line 29
    iget-object v6, v6, Lqey;->e:Ljava/lang/Object;

    .line 30
    .line 31
    if-nez v6, :cond_0

    .line 32
    .line 33
    const-string v6, ""

    .line 34
    .line 35
    goto :goto_1

    .line 36
    :cond_0
    invoke-virtual {v6}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 37
    .line 38
    .line 39
    move-result-object v6

    .line 40
    :goto_1
    new-instance v7, Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;

    .line 41
    .line 42
    aget v8, p2, v5

    .line 43
    .line 44
    invoke-direct {v7, v6, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;-><init>(Ljava/lang/String;F)V

    .line 45
    .line 46
    .line 47
    aput-object v7, v3, v5

    .line 48
    .line 49
    add-int/lit8 v5, v5, 0x1

    .line 50
    .line 51
    goto :goto_0

    .line 52
    :cond_1
    invoke-virtual {p0}, Lhko;->a()I

    .line 53
    .line 54
    .line 55
    move-result p1

    .line 56
    iget-object p2, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 57
    .line 58
    sget-object v0, Lhlj;->a:Lhlj;

    .line 59
    .line 60
    invoke-virtual {p2, v3, v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a([Lcom/google/android/apps/inputmethod/libs/hmm/ScoredInput;Lhlj;)I

    .line 61
    .line 62
    .line 63
    move-result p2

    .line 64
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 65
    .line 66
    .line 67
    move-result-wide v5

    .line 68
    sub-long/2addr v5, v1

    .line 69
    sget-object v0, Lhlc;->a:Lhlc;

    .line 70
    .line 71
    invoke-virtual {p0, v0, v5, v6}, Lhko;->r(Lqif;J)V

    .line 72
    .line 73
    .line 74
    const/4 v0, 0x1

    .line 75
    if-lez p2, :cond_2

    .line 76
    .line 77
    const/4 v1, 0x0

    .line 78
    iput-object v1, p0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 79
    .line 80
    invoke-virtual {p0}, Lhko;->x()V

    .line 81
    .line 82
    .line 83
    iget-object p0, p0, Lhko;->j:Lhlh;

    .line 84
    .line 85
    if-eqz p0, :cond_2

    .line 86
    .line 87
    invoke-interface {p0, v0, p1}, Lhlh;->I(II)V

    .line 88
    .line 89
    .line 90
    :cond_2
    if-lez p2, :cond_3

    .line 91
    .line 92
    move v4, v0

    .line 93
    :cond_3
    return v4

    .line 94
    :cond_4
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 95
    .line 96
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 97
    .line 98
    .line 99
    throw p0
.end method

.method public final J()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-boolean v0, p0, Lhko;->d:Z

    .line 3
    .line 4
    invoke-direct {p0}, Lhko;->S()V

    .line 5
    .line 6
    .line 7
    return-void
.end method

.method public final K(Lhle;)Ldis;
    .locals 24

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    move-object/from16 v1, p1

    .line 4
    .line 5
    invoke-interface {v1}, Lhle;->d()V

    .line 6
    .line 7
    .line 8
    iget-boolean v2, v0, Lhko;->g:Z

    .line 9
    .line 10
    if-nez v2, :cond_0

    .line 11
    .line 12
    sget-object v0, Lhko;->z:Ldis;

    .line 13
    .line 14
    return-object v0

    .line 15
    :cond_0
    iget-object v2, v0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 16
    .line 17
    invoke-virtual {v2}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->d()I

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    const/4 v4, 0x0

    .line 22
    move v5, v4

    .line 23
    move v6, v5

    .line 24
    :goto_0
    if-ge v5, v3, :cond_11

    .line 25
    .line 26
    invoke-virtual {v2, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->j(I)J

    .line 27
    .line 28
    .line 29
    move-result-wide v7

    .line 30
    invoke-virtual {v2, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->p(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 31
    .line 32
    .line 33
    move-result-object v9

    .line 34
    iget v9, v9, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 35
    .line 36
    iget v10, v0, Lhko;->f:I

    .line 37
    .line 38
    if-lt v9, v10, :cond_10

    .line 39
    .line 40
    invoke-virtual {v2, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->w(J)Z

    .line 41
    .line 42
    .line 43
    move-result v6

    .line 44
    const/4 v9, 0x2

    .line 45
    if-eqz v6, :cond_1

    .line 46
    .line 47
    move v6, v4

    .line 48
    goto :goto_1

    .line 49
    :cond_1
    invoke-virtual {v2, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->x(J)Z

    .line 50
    .line 51
    .line 52
    move-result v6

    .line 53
    if-eqz v6, :cond_2

    .line 54
    .line 55
    const/4 v6, 0x1

    .line 56
    goto :goto_1

    .line 57
    :cond_2
    move v6, v9

    .line 58
    :goto_1
    iget-object v11, v2, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 59
    .line 60
    invoke-virtual {v11}, Lnjw;->a()J

    .line 61
    .line 62
    .line 63
    move-result-wide v11

    .line 64
    invoke-static {v11, v12, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeIsSegmentTargeted(JJ)Z

    .line 65
    .line 66
    .line 67
    move-result v11

    .line 68
    invoke-interface {v1, v6, v11}, Lhle;->m(IZ)I

    .line 69
    .line 70
    .line 71
    move-result v12

    .line 72
    if-nez v12, :cond_3

    .line 73
    .line 74
    move/from16 v20, v3

    .line 75
    .line 76
    move v6, v4

    .line 77
    goto/16 :goto_9

    .line 78
    .line 79
    :cond_3
    invoke-virtual {v2, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->e(J)I

    .line 80
    .line 81
    .line 82
    move-result v13

    .line 83
    if-eqz v13, :cond_f

    .line 84
    .line 85
    and-int/lit8 v14, v12, 0x1

    .line 86
    .line 87
    if-eqz v14, :cond_4

    .line 88
    .line 89
    if-eq v6, v9, :cond_4

    .line 90
    .line 91
    new-instance v14, Laave;

    .line 92
    .line 93
    invoke-direct {v14}, Ljava/lang/Object;-><init>()V

    .line 94
    .line 95
    .line 96
    iget-object v15, v2, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 97
    .line 98
    move/from16 v17, v11

    .line 99
    .line 100
    invoke-virtual {v15}, Lnjw;->a()J

    .line 101
    .line 102
    .line 103
    move-result-wide v10

    .line 104
    invoke-static {v10, v11, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetSegmentConvertedString(JJ)Ljava/lang/String;

    .line 105
    .line 106
    .line 107
    move-result-object v10

    .line 108
    iput-object v10, v14, Laave;->e:Ljava/lang/Object;

    .line 109
    .line 110
    invoke-virtual {v2, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->e(J)I

    .line 111
    .line 112
    .line 113
    move-result v10

    .line 114
    iput v10, v14, Laave;->b:I

    .line 115
    .line 116
    invoke-virtual {v2, v7, v8, v4}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->k(JI)J

    .line 117
    .line 118
    .line 119
    move-result-wide v10

    .line 120
    invoke-virtual {v2, v10, v11}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->h(J)I

    .line 121
    .line 122
    .line 123
    move-result v10

    .line 124
    iput v10, v14, Laave;->a:I

    .line 125
    .line 126
    add-int/lit8 v10, v13, -0x1

    .line 127
    .line 128
    invoke-virtual {v2, v7, v8, v10}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->k(JI)J

    .line 129
    .line 130
    .line 131
    move-result-wide v10

    .line 132
    invoke-virtual {v2, v10, v11}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->h(J)I

    .line 133
    .line 134
    .line 135
    move-result v10

    .line 136
    iput v10, v14, Laave;->c:I

    .line 137
    .line 138
    iget-object v10, v2, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 139
    .line 140
    invoke-virtual {v10}, Lnjw;->a()J

    .line 141
    .line 142
    .line 143
    move-result-wide v10

    .line 144
    invoke-static {v10, v11, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeIsSegmentTokenFullyMatched(JJ)Z

    .line 145
    .line 146
    .line 147
    move-result v10

    .line 148
    iput-boolean v10, v14, Laave;->d:Z

    .line 149
    .line 150
    invoke-interface {v1, v14}, Lhle;->o(Laave;)V

    .line 151
    .line 152
    .line 153
    goto :goto_2

    .line 154
    :cond_4
    move/from16 v17, v11

    .line 155
    .line 156
    :goto_2
    and-int/lit8 v10, v12, 0x2

    .line 157
    .line 158
    if-eqz v10, :cond_5

    .line 159
    .line 160
    if-eq v6, v9, :cond_5

    .line 161
    .line 162
    const/4 v6, 0x1

    .line 163
    goto :goto_3

    .line 164
    :cond_5
    move v6, v4

    .line 165
    :goto_3
    and-int/lit8 v12, v12, 0x4

    .line 166
    .line 167
    if-eqz v12, :cond_6

    .line 168
    .line 169
    const/4 v9, 0x1

    .line 170
    goto :goto_4

    .line 171
    :cond_6
    move v9, v4

    .line 172
    :goto_4
    if-nez v6, :cond_7

    .line 173
    .line 174
    if-nez v9, :cond_7

    .line 175
    .line 176
    move/from16 v16, v4

    .line 177
    .line 178
    goto :goto_5

    .line 179
    :cond_7
    const/16 v16, 0x1

    .line 180
    .line 181
    :goto_5
    if-nez v6, :cond_8

    .line 182
    .line 183
    if-eqz v9, :cond_e

    .line 184
    .line 185
    :cond_8
    move v10, v4

    .line 186
    :goto_6
    if-ge v10, v13, :cond_e

    .line 187
    .line 188
    invoke-virtual {v2, v7, v8, v10}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->k(JI)J

    .line 189
    .line 190
    .line 191
    move-result-wide v11

    .line 192
    invoke-virtual {v2, v11, v12}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->q(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 193
    .line 194
    .line 195
    move-result-object v14

    .line 196
    iget v14, v14, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 197
    .line 198
    invoke-direct {v0, v14}, Lhko;->T(I)Z

    .line 199
    .line 200
    .line 201
    move-result v14

    .line 202
    if-eqz v14, :cond_9

    .line 203
    .line 204
    invoke-interface {v1}, Lhle;->n()V

    .line 205
    .line 206
    .line 207
    :cond_9
    move/from16 v14, v17

    .line 208
    .line 209
    if-eqz v6, :cond_a

    .line 210
    .line 211
    invoke-static {v2, v11, v12, v14}, Lhko;->G(Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;JZ)Lhld;

    .line 212
    .line 213
    .line 214
    move-result-object v15

    .line 215
    invoke-interface {v1, v15}, Lhle;->c(Lhld;)V

    .line 216
    .line 217
    .line 218
    :cond_a
    if-eqz v9, :cond_d

    .line 219
    .line 220
    invoke-virtual {v2, v11, v12}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->g(J)I

    .line 221
    .line 222
    .line 223
    move-result v15

    .line 224
    :goto_7
    if-ge v4, v15, :cond_d

    .line 225
    .line 226
    move/from16 v18, v5

    .line 227
    .line 228
    move/from16 v19, v6

    .line 229
    .line 230
    invoke-virtual {v2, v11, v12, v4}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->l(JI)J

    .line 231
    .line 232
    .line 233
    move-result-wide v5

    .line 234
    move/from16 v20, v3

    .line 235
    .line 236
    invoke-virtual {v2, v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->o(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 237
    .line 238
    .line 239
    move-result-object v3

    .line 240
    if-lez v4, :cond_b

    .line 241
    .line 242
    iget v3, v3, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 243
    .line 244
    invoke-direct {v0, v3}, Lhko;->T(I)Z

    .line 245
    .line 246
    .line 247
    move-result v3

    .line 248
    if-eqz v3, :cond_b

    .line 249
    .line 250
    invoke-interface {v1}, Lhle;->n()V

    .line 251
    .line 252
    .line 253
    :cond_b
    new-instance v3, Lmhr;

    .line 254
    .line 255
    invoke-direct {v3}, Ljava/lang/Object;-><init>()V

    .line 256
    .line 257
    .line 258
    move/from16 v21, v4

    .line 259
    .line 260
    iget-object v4, v2, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 261
    .line 262
    move-wide/from16 v22, v7

    .line 263
    .line 264
    invoke-virtual {v4}, Lnjw;->a()J

    .line 265
    .line 266
    .line 267
    move-result-wide v7

    .line 268
    invoke-static {v7, v8, v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeIsInputUnitConfident(JJ)Z

    .line 269
    .line 270
    .line 271
    move-result v4

    .line 272
    invoke-virtual {v2, v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->t(J)Ljava/lang/String;

    .line 273
    .line 274
    .line 275
    move-result-object v7

    .line 276
    iput-object v7, v3, Lmhr;->b:Ljava/lang/Object;

    .line 277
    .line 278
    if-eqz v4, :cond_c

    .line 279
    .line 280
    iget-object v4, v3, Lmhr;->b:Ljava/lang/Object;

    .line 281
    .line 282
    goto :goto_8

    .line 283
    :cond_c
    iget-object v4, v2, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 284
    .line 285
    invoke-virtual {v4}, Lnjw;->a()J

    .line 286
    .line 287
    .line 288
    move-result-wide v7

    .line 289
    invoke-static {v7, v8, v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetInputUnitConfidentString(JJ)Ljava/lang/String;

    .line 290
    .line 291
    .line 292
    move-result-object v4

    .line 293
    :goto_8
    iput-object v4, v3, Lmhr;->a:Ljava/lang/Object;

    .line 294
    .line 295
    invoke-interface {v1, v3}, Lhle;->g(Lmhr;)V

    .line 296
    .line 297
    .line 298
    add-int/lit8 v4, v21, 0x1

    .line 299
    .line 300
    move/from16 v5, v18

    .line 301
    .line 302
    move/from16 v6, v19

    .line 303
    .line 304
    move/from16 v3, v20

    .line 305
    .line 306
    move-wide/from16 v7, v22

    .line 307
    .line 308
    goto :goto_7

    .line 309
    :cond_d
    move/from16 v20, v3

    .line 310
    .line 311
    move/from16 v18, v5

    .line 312
    .line 313
    move/from16 v19, v6

    .line 314
    .line 315
    move-wide/from16 v22, v7

    .line 316
    .line 317
    add-int/lit8 v10, v10, 0x1

    .line 318
    .line 319
    move/from16 v17, v14

    .line 320
    .line 321
    move/from16 v5, v18

    .line 322
    .line 323
    move/from16 v6, v19

    .line 324
    .line 325
    move/from16 v3, v20

    .line 326
    .line 327
    move-wide/from16 v7, v22

    .line 328
    .line 329
    const/4 v4, 0x0

    .line 330
    goto/16 :goto_6

    .line 331
    .line 332
    :cond_e
    move/from16 v20, v3

    .line 333
    .line 334
    move/from16 v18, v5

    .line 335
    .line 336
    move/from16 v6, v16

    .line 337
    .line 338
    goto :goto_a

    .line 339
    :cond_f
    new-instance v0, Lhky;

    .line 340
    .line 341
    const-string v1, "tokenCount is 0"

    .line 342
    .line 343
    invoke-direct {v0, v1}, Lhky;-><init>(Ljava/lang/String;)V

    .line 344
    .line 345
    .line 346
    throw v0

    .line 347
    :cond_10
    move/from16 v20, v3

    .line 348
    .line 349
    :goto_9
    move/from16 v18, v5

    .line 350
    .line 351
    :goto_a
    add-int/lit8 v5, v18, 0x1

    .line 352
    .line 353
    move/from16 v3, v20

    .line 354
    .line 355
    const/4 v4, 0x0

    .line 356
    goto/16 :goto_0

    .line 357
    .line 358
    :cond_11
    if-eqz v6, :cond_12

    .line 359
    .line 360
    invoke-virtual {v0}, Lhko;->a()I

    .line 361
    .line 362
    .line 363
    move-result v2

    .line 364
    invoke-direct {v0, v2}, Lhko;->T(I)Z

    .line 365
    .line 366
    .line 367
    move-result v0

    .line 368
    if-eqz v0, :cond_12

    .line 369
    .line 370
    invoke-interface {v1}, Lhle;->n()V

    .line 371
    .line 372
    .line 373
    :cond_12
    invoke-interface {v1}, Lhle;->a()Ljava/lang/CharSequence;

    .line 374
    .line 375
    .line 376
    move-result-object v0

    .line 377
    new-instance v1, Ldis;

    .line 378
    .line 379
    invoke-interface {v0}, Ljava/lang/CharSequence;->length()I

    .line 380
    .line 381
    .line 382
    const/4 v2, 0x0

    .line 383
    invoke-direct {v1, v0, v2}, Ldis;-><init>(Ljava/lang/Object;[B)V

    .line 384
    .line 385
    .line 386
    move-object v0, v1

    .line 387
    return-object v0
.end method

.method public final a()I
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhko;->g:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 6
    .line 7
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->n()Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    iget p0, p0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    iget p0, p0, Lhko;->f:I

    .line 15
    .line 16
    :goto_0
    return p0
.end method

.method public final b()I
    .locals 0

    .line 1
    iget-object p0, p0, Lhko;->t:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result p0

    .line 7
    return p0
.end method

.method public final c(JLhlf;)Lcom/google/android/apps/inputmethod/libs/hmm/Range;
    .locals 6

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    cmp-long v0, p1, v0

    .line 4
    .line 5
    if-eqz v0, :cond_5

    .line 6
    .line 7
    invoke-direct {p0}, Lhko;->O()V

    .line 8
    .line 9
    .line 10
    invoke-direct {p0}, Lhko;->Q()V

    .line 11
    .line 12
    .line 13
    sget-object v0, Lhlf;->a:Lhlf;

    .line 14
    .line 15
    if-ne p3, v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Lhko;->m:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 18
    .line 19
    goto :goto_0

    .line 20
    :cond_0
    iget-object v0, p0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 21
    .line 22
    if-nez v0, :cond_1

    .line 23
    .line 24
    sget-object v0, Lhko;->m:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    iget v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 28
    .line 29
    new-instance v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 30
    .line 31
    const/16 v2, 0x7fff

    .line 32
    .line 33
    invoke-direct {v1, v0, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 34
    .line 35
    .line 36
    move-object v0, v1

    .line 37
    :goto_0
    iget-object v1, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 38
    .line 39
    iget-object v1, v1, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 40
    .line 41
    invoke-virtual {v1}, Lnjw;->a()J

    .line 42
    .line 43
    .line 44
    move-result-wide v1

    .line 45
    invoke-static {v1, v2, p1, p2, v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeBulkInputWithNativePointer(JJLcom/google/android/apps/inputmethod/libs/hmm/Range;)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 46
    .line 47
    .line 48
    move-result-object p1

    .line 49
    if-eqz p1, :cond_2

    .line 50
    .line 51
    sget-object p2, Lhko;->n:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 52
    .line 53
    invoke-virtual {p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->equals(Ljava/lang/Object;)Z

    .line 54
    .line 55
    .line 56
    move-result p2

    .line 57
    if-nez p2, :cond_2

    .line 58
    .line 59
    sget-object p2, Lhko;->o:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 60
    .line 61
    invoke-virtual {p1, p2}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->equals(Ljava/lang/Object;)Z

    .line 62
    .line 63
    .line 64
    move-result p2

    .line 65
    if-eqz p2, :cond_4

    .line 66
    .line 67
    :cond_2
    sget-object p2, Lhko;->l:Lxhg;

    .line 68
    .line 69
    invoke-virtual {p2}, Lxgw;->c()Lxhu;

    .line 70
    .line 71
    .line 72
    move-result-object p2

    .line 73
    check-cast p2, Lxhd;

    .line 74
    .line 75
    const/16 v0, 0x2a5

    .line 76
    .line 77
    const-string v1, "AbstractHmmEngineWrapper.java"

    .line 78
    .line 79
    const-string v2, "com/google/android/apps/inputmethod/libs/hmm/AbstractHmmEngineWrapper"

    .line 80
    .line 81
    const-string v3, "bulkInputWithNativePointerImpl"

    .line 82
    .line 83
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    move-object v0, p2

    .line 88
    check-cast v0, Lxhd;

    .line 89
    .line 90
    invoke-static {p1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 91
    .line 92
    .line 93
    move-result-object v3

    .line 94
    iget-object p0, p0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 95
    .line 96
    if-eqz p0, :cond_3

    .line 97
    .line 98
    invoke-virtual {p0}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->toString()Ljava/lang/String;

    .line 99
    .line 100
    .line 101
    move-result-object p0

    .line 102
    goto :goto_1

    .line 103
    :cond_3
    const-string p0, "empty"

    .line 104
    .line 105
    :goto_1
    move-object v4, p0

    .line 106
    const-string v1, "BulkInput failed: operation: %s, ret: %s, lastRange: %s, input: %s"

    .line 107
    .line 108
    const/4 v5, 0x0

    .line 109
    move-object v2, p3

    .line 110
    invoke-interface/range {v0 .. v5}, Lxhd;->P(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 111
    .line 112
    .line 113
    const/4 p1, 0x0

    .line 114
    :cond_4
    return-object p1

    .line 115
    :cond_5
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 116
    .line 117
    const-string p1, "Invalid bulk input operation."

    .line 118
    .line 119
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    throw p0
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lhko;->t()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 5
    .line 6
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final d(Lozm;)Ljava/lang/String;
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object p1, p1, Lozm;->m:Ljava/lang/Object;

    .line 4
    .line 5
    instance-of v0, p1, Ljava/lang/Integer;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    check-cast p1, Ljava/lang/Integer;

    .line 10
    .line 11
    iget-object p0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-virtual {p0, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->s(I)Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0

    .line 22
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 23
    .line 24
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 25
    .line 26
    .line 27
    throw p0
.end method

.method public final e()Ljava/lang/String;
    .locals 11

    .line 1
    iget-boolean v0, p0, Lhko;->g:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const-string p0, ""

    .line 6
    .line 7
    goto :goto_2

    .line 8
    :cond_0
    new-instance v0, Ljava/lang/StringBuilder;

    .line 9
    .line 10
    invoke-direct {v0}, Ljava/lang/StringBuilder;-><init>()V

    .line 11
    .line 12
    .line 13
    iget-object v1, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 14
    .line 15
    invoke-virtual {v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->d()I

    .line 16
    .line 17
    .line 18
    move-result v2

    .line 19
    const/4 v3, 0x0

    .line 20
    move v4, v3

    .line 21
    :goto_0
    if-ge v4, v2, :cond_2

    .line 22
    .line 23
    invoke-virtual {v1, v4}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->j(I)J

    .line 24
    .line 25
    .line 26
    move-result-wide v5

    .line 27
    invoke-virtual {v1, v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->p(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 28
    .line 29
    .line 30
    move-result-object v7

    .line 31
    iget v7, v7, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 32
    .line 33
    iget v8, p0, Lhko;->f:I

    .line 34
    .line 35
    if-lt v7, v8, :cond_1

    .line 36
    .line 37
    invoke-virtual {v1, v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->e(J)I

    .line 38
    .line 39
    .line 40
    move-result v7

    .line 41
    move v8, v3

    .line 42
    :goto_1
    if-ge v8, v7, :cond_1

    .line 43
    .line 44
    invoke-virtual {v1, v5, v6, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->k(JI)J

    .line 45
    .line 46
    .line 47
    move-result-wide v9

    .line 48
    invoke-virtual {v1, v9, v10}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->v(J)Ljava/lang/String;

    .line 49
    .line 50
    .line 51
    move-result-object v9

    .line 52
    invoke-virtual {v0, v9}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 53
    .line 54
    .line 55
    add-int/lit8 v8, v8, 0x1

    .line 56
    .line 57
    goto :goto_1

    .line 58
    :cond_1
    add-int/lit8 v4, v4, 0x1

    .line 59
    .line 60
    goto :goto_0

    .line 61
    :cond_2
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    :goto_2
    return-object p0
.end method

.method public final f()Ljava/util/Iterator;
    .locals 5

    .line 1
    iget-boolean v0, p0, Lhko;->c:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x0

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 8
    .line 9
    iget-object v1, p0, Lhko;->v:Ljava/util/BitSet;

    .line 10
    .line 11
    new-instance v2, Lhkx;

    .line 12
    .line 13
    iget-object v3, p0, Lhko;->j:Lhlh;

    .line 14
    .line 15
    iget v4, p0, Lhko;->a:I

    .line 16
    .line 17
    invoke-direct {v2, v0, v1, v3, v4}, Lhkx;-><init>(Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;Ljava/util/BitSet;Lhlh;I)V

    .line 18
    .line 19
    .line 20
    invoke-virtual {p0, v4}, Lhko;->l(I)V

    .line 21
    .line 22
    .line 23
    move-object p0, v2

    .line 24
    :goto_0
    return-object p0
.end method

.method public final g()Ljava/util/List;
    .locals 9

    .line 1
    iget-boolean v0, p0, Lhko;->g:Z

    .line 2
    .line 3
    if-nez v0, :cond_3

    .line 4
    .line 5
    iget-object v0, p0, Lhko;->e:Ljava/lang/String;

    .line 6
    .line 7
    if-nez v0, :cond_0

    .line 8
    .line 9
    sget-object p0, Lxed;->a:Lwyx;

    .line 10
    .line 11
    return-object p0

    .line 12
    :cond_0
    invoke-direct {p0}, Lhko;->O()V

    .line 13
    .line 14
    .line 15
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 16
    .line 17
    .line 18
    move-result-wide v0

    .line 19
    new-instance v2, Lwys;

    .line 20
    .line 21
    const/4 v3, 0x4

    .line 22
    invoke-direct {v2, v3}, Lwym;-><init>(I)V

    .line 23
    .line 24
    .line 25
    iget-object v3, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 26
    .line 27
    iget-object v4, v3, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 28
    .line 29
    invoke-virtual {v4}, Lnjw;->a()J

    .line 30
    .line 31
    .line 32
    move-result-wide v4

    .line 33
    invoke-static {v4, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeFillPredictionCandidateList(J)Z

    .line 34
    .line 35
    .line 36
    move-result v4

    .line 37
    if-eqz v4, :cond_2

    .line 38
    .line 39
    iget-object v4, v3, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 40
    .line 41
    invoke-virtual {v4}, Lnjw;->a()J

    .line 42
    .line 43
    .line 44
    move-result-wide v4

    .line 45
    invoke-static {v4, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetPredictionCandidateCount(J)I

    .line 46
    .line 47
    .line 48
    move-result v4

    .line 49
    const/16 v5, 0x32

    .line 50
    .line 51
    invoke-static {v4, v5}, Ljava/lang/Math;->min(II)I

    .line 52
    .line 53
    .line 54
    move-result v4

    .line 55
    const/4 v5, 0x0

    .line 56
    :goto_0
    if-ge v5, v4, :cond_2

    .line 57
    .line 58
    iget-object v6, v3, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 59
    .line 60
    invoke-virtual {v6}, Lnjw;->a()J

    .line 61
    .line 62
    .line 63
    move-result-wide v6

    .line 64
    invoke-static {v6, v7, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetPredictionCandidateString(JI)Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v6

    .line 68
    iget-object v7, p0, Lhko;->j:Lhlh;

    .line 69
    .line 70
    if-eqz v7, :cond_1

    .line 71
    .line 72
    const/4 v8, 0x0

    .line 73
    invoke-interface {v7, v6, v8}, Lhlh;->A(Ljava/lang/String;[Ljava/lang/String;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v7

    .line 77
    iget-object v8, p0, Lhko;->j:Lhlh;

    .line 78
    .line 79
    invoke-interface {v8, v6}, Lhlh;->z(Ljava/lang/String;)Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object v6

    .line 83
    goto :goto_1

    .line 84
    :cond_1
    move-object v7, v6

    .line 85
    :goto_1
    iget-object v8, p0, Lhko;->x:Lozj;

    .line 86
    .line 87
    invoke-virtual {v8}, Lozj;->c()V

    .line 88
    .line 89
    .line 90
    iput-object v6, v8, Lozj;->a:Ljava/lang/CharSequence;

    .line 91
    .line 92
    iput-object v7, v8, Lozj;->c:Ljava/lang/String;

    .line 93
    .line 94
    sget-object v6, Lozl;->c:Lozl;

    .line 95
    .line 96
    iput-object v6, v8, Lozj;->e:Lozl;

    .line 97
    .line 98
    invoke-static {v5}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 99
    .line 100
    .line 101
    move-result-object v6

    .line 102
    iput-object v6, v8, Lozj;->m:Ljava/lang/Object;

    .line 103
    .line 104
    iput v5, v8, Lozj;->k:I

    .line 105
    .line 106
    iget-object v6, v3, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 107
    .line 108
    invoke-virtual {v6}, Lnjw;->a()J

    .line 109
    .line 110
    .line 111
    move-result-wide v6

    .line 112
    invoke-static {v6, v7, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetPredictionCandidateDataSourceMask(JI)I

    .line 113
    .line 114
    .line 115
    move-result v6

    .line 116
    iput v6, v8, Lozj;->q:I

    .line 117
    .line 118
    iget-object v6, v3, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 119
    .line 120
    invoke-virtual {v6}, Lnjw;->a()J

    .line 121
    .line 122
    .line 123
    move-result-wide v6

    .line 124
    invoke-static {v6, v7, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetPredictionCandidateContextLength(JI)I

    .line 125
    .line 126
    .line 127
    move-result v6

    .line 128
    iput v6, v8, Lozj;->r:I

    .line 129
    .line 130
    iget-object v6, v3, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 131
    .line 132
    invoke-virtual {v6}, Lnjw;->a()J

    .line 133
    .line 134
    .line 135
    move-result-wide v6

    .line 136
    invoke-static {v6, v7, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetPredictionCandidateContextWordCount(JI)I

    .line 137
    .line 138
    .line 139
    move-result v6

    .line 140
    iput v6, v8, Lozj;->s:I

    .line 141
    .line 142
    invoke-virtual {v8}, Lozj;->a()Lozm;

    .line 143
    .line 144
    .line 145
    move-result-object v6

    .line 146
    invoke-virtual {v2, v6}, Lwys;->h(Ljava/lang/Object;)V

    .line 147
    .line 148
    .line 149
    add-int/lit8 v5, v5, 0x1

    .line 150
    .line 151
    goto :goto_0

    .line 152
    :cond_2
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 153
    .line 154
    .line 155
    move-result-wide v3

    .line 156
    sub-long/2addr v3, v0

    .line 157
    sget-object v0, Lhlc;->c:Lhlc;

    .line 158
    .line 159
    invoke-virtual {p0, v0, v3, v4}, Lhko;->r(Lqif;J)V

    .line 160
    .line 161
    .line 162
    invoke-virtual {v2}, Lwys;->g()Lwyx;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    invoke-virtual {p0, v0}, Lhko;->p(Ljava/util/List;)V

    .line 167
    .line 168
    .line 169
    move-object p0, v0

    .line 170
    return-object p0

    .line 171
    :cond_3
    new-instance p0, Lhky;

    .line 172
    .line 173
    invoke-direct {p0}, Lhky;-><init>()V

    .line 174
    .line 175
    .line 176
    throw p0
.end method

.method public final h()Ljava/util/List;
    .locals 1

    .line 1
    iget-boolean v0, p0, Lhko;->d:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lhko;->s:Ljava/util/ArrayList;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return-object p0
.end method

.method public final i(Ljava/lang/String;)V
    .locals 1

    .line 1
    if-eqz p1, :cond_0

    .line 2
    .line 3
    iget-object v0, p0, Lhko;->u:Ljava/util/List;

    .line 4
    .line 5
    invoke-interface {v0, p1}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    invoke-direct {p0, p1}, Lhko;->R(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    :cond_0
    return-void
.end method

.method public final j(Lozm;)V
    .locals 2

    .line 1
    if-eqz p1, :cond_1

    .line 2
    .line 3
    iget-object p1, p1, Lozm;->m:Ljava/lang/Object;

    .line 4
    .line 5
    instance-of v0, p1, Ljava/lang/Integer;

    .line 6
    .line 7
    if-eqz v0, :cond_1

    .line 8
    .line 9
    check-cast p1, Ljava/lang/Integer;

    .line 10
    .line 11
    iget-boolean v0, p0, Lhko;->c:Z

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 16
    .line 17
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 18
    .line 19
    .line 20
    move-result p1

    .line 21
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 22
    .line 23
    invoke-virtual {v0}, Lnjw;->a()J

    .line 24
    .line 25
    .line 26
    move-result-wide v0

    .line 27
    invoke-static {v0, v1, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeDeleteCandidate(JI)Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_0

    .line 32
    .line 33
    invoke-virtual {p0}, Lhko;->x()V

    .line 34
    .line 35
    .line 36
    return-void

    .line 37
    :cond_0
    new-instance p0, Lhky;

    .line 38
    .line 39
    invoke-direct {p0}, Lhky;-><init>()V

    .line 40
    .line 41
    .line 42
    throw p0

    .line 43
    :cond_1
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 44
    .line 45
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 46
    .line 47
    .line 48
    throw p0
.end method

.method public final k(Lcom/google/android/apps/inputmethod/libs/hmm/Range;)V
    .locals 16

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Lhko;->g:Z

    .line 4
    .line 5
    if-eqz v1, :cond_9

    .line 6
    .line 7
    iget-object v1, v0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 8
    .line 9
    if-eqz v1, :cond_9

    .line 10
    .line 11
    move-object/from16 v2, p1

    .line 12
    .line 13
    iget v2, v2, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 14
    .line 15
    iget v3, v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 16
    .line 17
    if-le v2, v3, :cond_9

    .line 18
    .line 19
    iget v1, v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 20
    .line 21
    if-ge v2, v1, :cond_9

    .line 22
    .line 23
    new-instance v1, Ljava/util/LinkedList;

    .line 24
    .line 25
    invoke-direct {v1}, Ljava/util/LinkedList;-><init>()V

    .line 26
    .line 27
    .line 28
    iget-object v2, v0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 29
    .line 30
    if-nez v2, :cond_0

    .line 31
    .line 32
    const/4 v4, 0x0

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    iget v4, v2, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 35
    .line 36
    :goto_0
    iget-object v5, v0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 37
    .line 38
    invoke-virtual {v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->d()I

    .line 39
    .line 40
    .line 41
    move-result v6

    .line 42
    add-int/lit8 v6, v6, -0x1

    .line 43
    .line 44
    const/4 v7, 0x0

    .line 45
    :goto_1
    if-ltz v6, :cond_6

    .line 46
    .line 47
    invoke-virtual {v5, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->j(I)J

    .line 48
    .line 49
    .line 50
    move-result-wide v8

    .line 51
    invoke-virtual {v5, v8, v9}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->e(J)I

    .line 52
    .line 53
    .line 54
    move-result v10

    .line 55
    invoke-virtual {v5, v8, v9}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->w(J)Z

    .line 56
    .line 57
    .line 58
    move-result v11

    .line 59
    add-int/lit8 v10, v10, -0x1

    .line 60
    .line 61
    :goto_2
    if-ltz v10, :cond_5

    .line 62
    .line 63
    invoke-virtual {v5, v8, v9, v10}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->k(JI)J

    .line 64
    .line 65
    .line 66
    move-result-wide v12

    .line 67
    invoke-virtual {v5, v12, v13}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->q(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 68
    .line 69
    .line 70
    move-result-object v14

    .line 71
    if-eqz v2, :cond_1

    .line 72
    .line 73
    iget v15, v14, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 74
    .line 75
    iget v3, v2, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 76
    .line 77
    if-lt v15, v3, :cond_6

    .line 78
    .line 79
    :cond_1
    if-nez v7, :cond_3

    .line 80
    .line 81
    if-nez v11, :cond_2

    .line 82
    .line 83
    invoke-virtual {v5, v12, v13}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->z(J)Z

    .line 84
    .line 85
    .line 86
    move-result v3

    .line 87
    if-eqz v3, :cond_3

    .line 88
    .line 89
    :cond_2
    iget v4, v14, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 90
    .line 91
    const/4 v3, 0x1

    .line 92
    move v7, v3

    .line 93
    :cond_3
    if-eqz v7, :cond_4

    .line 94
    .line 95
    invoke-virtual {v5, v12, v13}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->v(J)Ljava/lang/String;

    .line 96
    .line 97
    .line 98
    move-result-object v3

    .line 99
    invoke-virtual {v1, v3}, Ljava/util/LinkedList;->addFirst(Ljava/lang/Object;)V

    .line 100
    .line 101
    .line 102
    :cond_4
    add-int/lit8 v10, v10, -0x1

    .line 103
    .line 104
    goto :goto_2

    .line 105
    :cond_5
    add-int/lit8 v6, v6, -0x1

    .line 106
    .line 107
    goto :goto_1

    .line 108
    :cond_6
    iget v2, v0, Lhko;->w:I

    .line 109
    .line 110
    const-wide/16 v6, 0x0

    .line 111
    .line 112
    if-ne v4, v2, :cond_7

    .line 113
    .line 114
    move-wide v1, v6

    .line 115
    goto :goto_3

    .line 116
    :cond_7
    const/4 v2, 0x0

    .line 117
    new-array v2, v2, [Ljava/lang/String;

    .line 118
    .line 119
    invoke-virtual {v1, v2}, Ljava/util/LinkedList;->toArray([Ljava/lang/Object;)[Ljava/lang/Object;

    .line 120
    .line 121
    .line 122
    move-result-object v1

    .line 123
    check-cast v1, [Ljava/lang/String;

    .line 124
    .line 125
    iput v4, v0, Lhko;->w:I

    .line 126
    .line 127
    iget-object v2, v0, Lhko;->j:Lhlh;

    .line 128
    .line 129
    invoke-interface {v2, v1}, Lhlh;->am([Ljava/lang/String;)J

    .line 130
    .line 131
    .line 132
    move-result-wide v1

    .line 133
    :goto_3
    cmp-long v3, v1, v6

    .line 134
    .line 135
    if-eqz v3, :cond_9

    .line 136
    .line 137
    new-instance v3, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 138
    .line 139
    iget v4, v0, Lhko;->w:I

    .line 140
    .line 141
    const/16 v6, 0x7fff

    .line 142
    .line 143
    invoke-direct {v3, v4, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 144
    .line 145
    .line 146
    invoke-virtual {v5, v3}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->C(Lcom/google/android/apps/inputmethod/libs/hmm/Range;)V

    .line 147
    .line 148
    .line 149
    sget-object v3, Lhlf;->a:Lhlf;

    .line 150
    .line 151
    invoke-virtual {v0, v1, v2, v3}, Lhko;->c(JLhlf;)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 152
    .line 153
    .line 154
    move-result-object v1

    .line 155
    if-eqz v1, :cond_8

    .line 156
    .line 157
    iget-object v2, v0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 158
    .line 159
    if-eqz v2, :cond_9

    .line 160
    .line 161
    iget v1, v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 162
    .line 163
    iget v2, v2, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 164
    .line 165
    new-instance v3, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 166
    .line 167
    invoke-direct {v3, v2, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 168
    .line 169
    .line 170
    iput-object v3, v0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 171
    .line 172
    goto :goto_4

    .line 173
    :cond_8
    new-instance v0, Lhky;

    .line 174
    .line 175
    const-string v1, "Failed to filter bulk input"

    .line 176
    .line 177
    invoke-direct {v0, v1}, Lhky;-><init>(Ljava/lang/String;)V

    .line 178
    .line 179
    .line 180
    throw v0

    .line 181
    :cond_9
    :goto_4
    invoke-virtual {v0}, Lhko;->x()V

    .line 182
    .line 183
    .line 184
    return-void
.end method

.method public final l(I)V
    .locals 2

    .line 1
    iget v0, p0, Lhko;->b:I

    .line 2
    .line 3
    if-eq p1, v0, :cond_1

    .line 4
    .line 5
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 6
    .line 7
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 8
    .line 9
    invoke-virtual {v0}, Lnjw;->a()J

    .line 10
    .line 11
    .line 12
    move-result-wide v0

    .line 13
    invoke-static {v0, v1, p1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeHighlightCandidate(JI)Z

    .line 14
    .line 15
    .line 16
    move-result v0

    .line 17
    if-eqz v0, :cond_0

    .line 18
    .line 19
    iput p1, p0, Lhko;->b:I

    .line 20
    .line 21
    goto :goto_0

    .line 22
    :cond_0
    new-instance p0, Lhky;

    .line 23
    .line 24
    invoke-direct {p0}, Lhky;-><init>()V

    .line 25
    .line 26
    .line 27
    throw p0

    .line 28
    :cond_1
    :goto_0
    return-void
.end method

.method public final m(Lozm;)V
    .locals 1

    .line 1
    iget-object p1, p1, Lozm;->m:Ljava/lang/Object;

    .line 2
    .line 3
    instance-of v0, p1, Ljava/lang/Integer;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Ljava/lang/Integer;

    .line 8
    .line 9
    iget-boolean v0, p0, Lhko;->c:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-virtual {p0, p1}, Lhko;->l(I)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 22
    .line 23
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 24
    .line 25
    .line 26
    throw p0
.end method

.method protected n(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method protected o(I)V
    .locals 0

    .line 1
    return-void
.end method

.method protected abstract p(Ljava/util/List;)V
.end method

.method protected q()V
    .locals 0

    .line 1
    return-void
.end method

.method public abstract r(Lqif;J)V
.end method

.method public final s()V
    .locals 2

    .line 1
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 4
    .line 5
    invoke-virtual {v0}, Lnjw;->a()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    invoke-static {v0, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeRefreshData(J)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lhko;->v:Ljava/util/BitSet;

    .line 13
    .line 14
    invoke-virtual {v0}, Ljava/util/BitSet;->clear()V

    .line 15
    .line 16
    .line 17
    iget-object v0, p0, Lhko;->u:Ljava/util/List;

    .line 18
    .line 19
    invoke-interface {v0}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-eqz v1, :cond_0

    .line 28
    .line 29
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 30
    .line 31
    .line 32
    move-result-object v1

    .line 33
    check-cast v1, Ljava/lang/String;

    .line 34
    .line 35
    invoke-direct {p0, v1}, Lhko;->R(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_0
    return-void
.end method

.method public final t()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 4
    .line 5
    invoke-virtual {v0}, Lnjw;->a()J

    .line 6
    .line 7
    .line 8
    move-result-wide v0

    .line 9
    invoke-static {v0, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeReset(J)V

    .line 10
    .line 11
    .line 12
    const/4 v0, -0x1

    .line 13
    iput v0, p0, Lhko;->b:I

    .line 14
    .line 15
    iput v0, p0, Lhko;->a:I

    .line 16
    .line 17
    const/4 v1, 0x0

    .line 18
    iput-boolean v1, p0, Lhko;->p:Z

    .line 19
    .line 20
    iput-boolean v1, p0, Lhko;->q:Z

    .line 21
    .line 22
    iput v1, p0, Lhko;->f:I

    .line 23
    .line 24
    iput-boolean v1, p0, Lhko;->g:Z

    .line 25
    .line 26
    const/4 v1, 0x0

    .line 27
    iput-object v1, p0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 28
    .line 29
    iget-object v2, p0, Lhko;->i:Ljava/util/ArrayList;

    .line 30
    .line 31
    invoke-virtual {v2}, Ljava/util/ArrayList;->clear()V

    .line 32
    .line 33
    .line 34
    iput-object v1, p0, Lhko;->s:Ljava/util/ArrayList;

    .line 35
    .line 36
    iget-object v1, p0, Lhko;->t:Ljava/util/ArrayList;

    .line 37
    .line 38
    invoke-virtual {v1}, Ljava/util/ArrayList;->clear()V

    .line 39
    .line 40
    .line 41
    iput v0, p0, Lhko;->w:I

    .line 42
    .line 43
    return-void
.end method

.method public final u(Lozm;)V
    .locals 1

    .line 1
    iget-object p1, p1, Lozm;->m:Ljava/lang/Object;

    .line 2
    .line 3
    instance-of v0, p1, Ljava/lang/Integer;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    check-cast p1, Ljava/lang/Integer;

    .line 8
    .line 9
    iget-boolean v0, p0, Lhko;->c:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p1}, Ljava/lang/Integer;->intValue()I

    .line 14
    .line 15
    .line 16
    move-result p1

    .line 17
    invoke-direct {p0, p1}, Lhko;->P(I)V

    .line 18
    .line 19
    .line 20
    return-void

    .line 21
    :cond_0
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 22
    .line 23
    invoke-direct {p0}, Ljava/lang/IllegalArgumentException;-><init>()V

    .line 24
    .line 25
    .line 26
    throw p0
.end method

.method public final v()V
    .locals 2

    .line 1
    iget v0, p0, Lhko;->b:I

    .line 2
    .line 3
    const/4 v1, -0x1

    .line 4
    if-eq v0, v1, :cond_0

    .line 5
    .line 6
    iget-boolean v1, p0, Lhko;->c:Z

    .line 7
    .line 8
    if-eqz v1, :cond_0

    .line 9
    .line 10
    invoke-direct {p0, v0}, Lhko;->P(I)V

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0, v0}, Lhko;->o(I)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final w(Ljava/lang/String;Z)V
    .locals 0

    .line 1
    iput-object p1, p0, Lhko;->e:Ljava/lang/String;

    .line 2
    .line 3
    iput-boolean p2, p0, Lhko;->r:Z

    .line 4
    .line 5
    return-void
.end method

.method public final x()V
    .locals 3

    .line 1
    iget-object v0, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 2
    .line 3
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->n()Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->a()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x0

    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    iget v0, v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 15
    .line 16
    iget v1, p0, Lhko;->f:I

    .line 17
    .line 18
    if-le v0, v1, :cond_0

    .line 19
    .line 20
    const/4 v2, 0x1

    .line 21
    :cond_0
    iput-boolean v2, p0, Lhko;->g:Z

    .line 22
    .line 23
    invoke-direct {p0}, Lhko;->S()V

    .line 24
    .line 25
    .line 26
    invoke-virtual {p0}, Lhko;->y()V

    .line 27
    .line 28
    .line 29
    return-void
.end method

.method public final y()V
    .locals 6

    .line 1
    iget-boolean v0, p0, Lhko;->c:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v0, -0x1

    .line 6
    iput v0, p0, Lhko;->a:I

    .line 7
    .line 8
    iput v0, p0, Lhko;->b:I

    .line 9
    .line 10
    iget-boolean v0, p0, Lhko;->g:Z

    .line 11
    .line 12
    if-eqz v0, :cond_0

    .line 13
    .line 14
    new-instance v0, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 15
    .line 16
    invoke-direct {p0}, Lhko;->L()I

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    invoke-virtual {p0}, Lhko;->a()I

    .line 21
    .line 22
    .line 23
    move-result v2

    .line 24
    invoke-direct {v0, v1, v2}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {v0}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->a()Z

    .line 28
    .line 29
    .line 30
    move-result v1

    .line 31
    if-nez v1, :cond_0

    .line 32
    .line 33
    iget-object v1, p0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 34
    .line 35
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 36
    .line 37
    .line 38
    move-result-wide v2

    .line 39
    iget-object v4, v1, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 40
    .line 41
    invoke-virtual {v4}, Lnjw;->a()J

    .line 42
    .line 43
    .line 44
    move-result-wide v4

    .line 45
    invoke-static {v4, v5, v0}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeFillCandidateList(JLcom/google/android/apps/inputmethod/libs/hmm/Range;)Z

    .line 46
    .line 47
    .line 48
    move-result v0

    .line 49
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 50
    .line 51
    .line 52
    move-result-wide v4

    .line 53
    sub-long/2addr v4, v2

    .line 54
    sget-object v2, Lhlc;->d:Lhlc;

    .line 55
    .line 56
    invoke-virtual {p0, v2, v4, v5}, Lhko;->r(Lqif;J)V

    .line 57
    .line 58
    .line 59
    if-eqz v0, :cond_0

    .line 60
    .line 61
    iget-object v0, v1, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 62
    .line 63
    invoke-virtual {v0}, Lnjw;->a()J

    .line 64
    .line 65
    .line 66
    move-result-wide v0

    .line 67
    invoke-static {v0, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeGetHighlightedCandidate(J)I

    .line 68
    .line 69
    .line 70
    move-result v0

    .line 71
    iput v0, p0, Lhko;->b:I

    .line 72
    .line 73
    iput v0, p0, Lhko;->a:I

    .line 74
    .line 75
    :cond_0
    return-void
.end method

.method public final z(Z)Z
    .locals 19

    .line 1
    move-object/from16 v0, p0

    .line 2
    .line 3
    iget-boolean v1, v0, Lhko;->g:Z

    .line 4
    .line 5
    if-eqz v1, :cond_8

    .line 6
    .line 7
    invoke-virtual {v0}, Lhko;->a()I

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-direct {v0, v1}, Lhko;->T(I)Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    iget-object v3, v0, Lhko;->k:Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;

    .line 16
    .line 17
    if-nez v1, :cond_e

    .line 18
    .line 19
    invoke-virtual {v3}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->d()I

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    add-int/lit8 v1, v1, -0x1

    .line 24
    .line 25
    const/4 v5, 0x1

    .line 26
    const/4 v6, 0x0

    .line 27
    :goto_0
    if-ltz v1, :cond_5

    .line 28
    .line 29
    invoke-virtual {v3, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->j(I)J

    .line 30
    .line 31
    .line 32
    move-result-wide v7

    .line 33
    invoke-virtual {v3, v7, v8}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->e(J)I

    .line 34
    .line 35
    .line 36
    move-result v9

    .line 37
    add-int/lit8 v9, v9, -0x1

    .line 38
    .line 39
    :goto_1
    if-ltz v9, :cond_4

    .line 40
    .line 41
    invoke-virtual {v3, v7, v8, v9}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->k(JI)J

    .line 42
    .line 43
    .line 44
    move-result-wide v10

    .line 45
    invoke-virtual {v3, v10, v11}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->m(J)Lhlj;

    .line 46
    .line 47
    .line 48
    move-result-object v12

    .line 49
    sget-object v13, Lhlj;->d:Lhlj;

    .line 50
    .line 51
    invoke-virtual {v3, v10, v11}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->g(J)I

    .line 52
    .line 53
    .line 54
    move-result v14

    .line 55
    add-int/lit8 v14, v14, -0x1

    .line 56
    .line 57
    :goto_2
    if-ltz v14, :cond_3

    .line 58
    .line 59
    move/from16 v16, v5

    .line 60
    .line 61
    invoke-virtual {v3, v10, v11, v14}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->l(JI)J

    .line 62
    .line 63
    .line 64
    move-result-wide v4

    .line 65
    if-ne v12, v13, :cond_0

    .line 66
    .line 67
    invoke-virtual {v3, v10, v11}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->q(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 68
    .line 69
    .line 70
    move-result-object v17

    .line 71
    goto :goto_3

    .line 72
    :cond_0
    invoke-virtual {v3, v4, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->o(J)Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 73
    .line 74
    .line 75
    move-result-object v17

    .line 76
    :goto_3
    move-object/from16 v15, v17

    .line 77
    .line 78
    iget-object v2, v3, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->a:Lnjw;

    .line 79
    .line 80
    move/from16 v18, v1

    .line 81
    .line 82
    invoke-virtual {v2}, Lnjw;->a()J

    .line 83
    .line 84
    .line 85
    move-result-wide v1

    .line 86
    invoke-static {v1, v2, v4, v5}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->nativeIsInputUnitEmpty(JJ)Z

    .line 87
    .line 88
    .line 89
    move-result v1

    .line 90
    if-nez v1, :cond_1

    .line 91
    .line 92
    if-nez v16, :cond_6

    .line 93
    .line 94
    new-instance v1, Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 95
    .line 96
    iget v2, v15, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 97
    .line 98
    invoke-direct {v1, v2, v6}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;-><init>(II)V

    .line 99
    .line 100
    .line 101
    move-object v15, v1

    .line 102
    goto :goto_4

    .line 103
    :cond_1
    if-eqz v16, :cond_2

    .line 104
    .line 105
    iget v6, v15, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->endVertexIndex:I

    .line 106
    .line 107
    :cond_2
    add-int/lit8 v14, v14, -0x1

    .line 108
    .line 109
    move/from16 v1, v18

    .line 110
    .line 111
    const/4 v5, 0x0

    .line 112
    goto :goto_2

    .line 113
    :cond_3
    add-int/lit8 v9, v9, -0x1

    .line 114
    .line 115
    goto :goto_1

    .line 116
    :cond_4
    move/from16 v18, v1

    .line 117
    .line 118
    add-int/lit8 v1, v18, -0x1

    .line 119
    .line 120
    goto :goto_0

    .line 121
    :cond_5
    sget-object v15, Lhko;->n:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 122
    .line 123
    :cond_6
    :goto_4
    sget-object v1, Lhko;->n:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 124
    .line 125
    invoke-virtual {v15, v1}, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->equals(Ljava/lang/Object;)Z

    .line 126
    .line 127
    .line 128
    move-result v1

    .line 129
    if-nez v1, :cond_d

    .line 130
    .line 131
    :goto_5
    invoke-direct {v0}, Lhko;->L()I

    .line 132
    .line 133
    .line 134
    move-result v1

    .line 135
    iget v2, v15, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 136
    .line 137
    const-string v4, "deleteInputRange"

    .line 138
    .line 139
    const-string v5, "com/google/android/apps/inputmethod/libs/hmm/AbstractHmmEngineWrapper"

    .line 140
    .line 141
    const-string v6, "AbstractHmmEngineWrapper.java"

    .line 142
    .line 143
    if-gt v1, v2, :cond_b

    .line 144
    .line 145
    :goto_6
    invoke-direct {v0}, Lhko;->M()I

    .line 146
    .line 147
    .line 148
    move-result v1

    .line 149
    iget v2, v15, Lcom/google/android/apps/inputmethod/libs/hmm/Range;->startVertexIndex:I

    .line 150
    .line 151
    if-le v1, v2, :cond_9

    .line 152
    .line 153
    if-eqz p1, :cond_7

    .line 154
    .line 155
    invoke-virtual {v0}, Lhko;->F()Z

    .line 156
    .line 157
    .line 158
    move-result v1

    .line 159
    if-eqz v1, :cond_7

    .line 160
    .line 161
    goto :goto_6

    .line 162
    :cond_7
    sget-object v0, Lhko;->l:Lxhg;

    .line 163
    .line 164
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 165
    .line 166
    .line 167
    move-result-object v0

    .line 168
    check-cast v0, Lxhd;

    .line 169
    .line 170
    const/16 v1, 0x3f6

    .line 171
    .line 172
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 173
    .line 174
    .line 175
    move-result-object v0

    .line 176
    check-cast v0, Lxhd;

    .line 177
    .line 178
    const-string v1, "Unable to delete selected token"

    .line 179
    .line 180
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 181
    .line 182
    .line 183
    :cond_8
    const/4 v2, 0x0

    .line 184
    goto :goto_8

    .line 185
    :cond_9
    invoke-virtual {v3, v15}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->C(Lcom/google/android/apps/inputmethod/libs/hmm/Range;)V

    .line 186
    .line 187
    .line 188
    const/4 v1, 0x0

    .line 189
    iput-object v1, v0, Lhko;->h:Lcom/google/android/apps/inputmethod/libs/hmm/Range;

    .line 190
    .line 191
    invoke-virtual {v0}, Lhko;->x()V

    .line 192
    .line 193
    .line 194
    iget-boolean v1, v0, Lhko;->g:Z

    .line 195
    .line 196
    if-nez v1, :cond_a

    .line 197
    .line 198
    invoke-virtual {v0}, Lhko;->t()V

    .line 199
    .line 200
    .line 201
    const/4 v1, 0x1

    .line 202
    invoke-virtual {v0, v1}, Lhko;->n(Z)V

    .line 203
    .line 204
    .line 205
    goto :goto_7

    .line 206
    :cond_a
    const/4 v1, 0x1

    .line 207
    const/4 v2, 0x0

    .line 208
    invoke-virtual {v0, v2}, Lhko;->n(Z)V

    .line 209
    .line 210
    .line 211
    goto :goto_7

    .line 212
    :cond_b
    const/4 v2, 0x0

    .line 213
    if-eqz p1, :cond_c

    .line 214
    .line 215
    invoke-virtual {v0}, Lhko;->E()Z

    .line 216
    .line 217
    .line 218
    move-result v7

    .line 219
    if-eqz v7, :cond_c

    .line 220
    .line 221
    goto :goto_5

    .line 222
    :cond_c
    sget-object v0, Lhko;->l:Lxhg;

    .line 223
    .line 224
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    check-cast v0, Lxhd;

    .line 229
    .line 230
    const/16 v1, 0x3ee

    .line 231
    .line 232
    invoke-interface {v0, v5, v4, v1, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 233
    .line 234
    .line 235
    move-result-object v0

    .line 236
    check-cast v0, Lxhd;

    .line 237
    .line 238
    const-string v1, "Unable to delete converted segment"

    .line 239
    .line 240
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 241
    .line 242
    .line 243
    goto :goto_8

    .line 244
    :cond_d
    new-instance v0, Lhky;

    .line 245
    .line 246
    const-string v1, "Invalid range to delete."

    .line 247
    .line 248
    invoke-direct {v0, v1}, Lhky;-><init>(Ljava/lang/String;)V

    .line 249
    .line 250
    .line 251
    throw v0

    .line 252
    :cond_e
    const/4 v1, 0x1

    .line 253
    invoke-virtual {v0}, Lhko;->a()I

    .line 254
    .line 255
    .line 256
    move-result v2

    .line 257
    sget-object v4, Lhlr;->a:Lhlr;

    .line 258
    .line 259
    invoke-virtual {v3, v2, v4}, Lcom/google/android/apps/inputmethod/libs/hmm/HmmEngineInterfaceImpl;->A(ILhlr;)Z

    .line 260
    .line 261
    .line 262
    invoke-virtual {v0}, Lhko;->x()V

    .line 263
    .line 264
    .line 265
    :goto_7
    move v2, v1

    .line 266
    :goto_8
    return v2
.end method
