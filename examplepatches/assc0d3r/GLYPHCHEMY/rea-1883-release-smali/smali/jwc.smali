.class public final Ljwc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loht;
.implements Lkbl;
.implements Lqkk;


# static fields
.field private static final n:Lxhg;


# instance fields
.field public final a:Landroid/content/Context;

.field public final b:Lqhw;

.field public final c:Lgsq;

.field public final d:Ljvn;

.field public final e:Lhac;

.field public final f:Loee;

.field public final g:Loia;

.field public final h:Lgto;

.field public final i:Lgtt;

.field public final j:Lgtt;

.field public final k:Lycf;

.field public l:Lohs;

.field public final m:Lnyp;

.field private final o:Ljfa;

.field private p:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/apps/inputmethod/libs/search/superinsert/ExpressionQueryResultsSuperInsertItemProvider"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Ljwc;->n:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lqhw;Landroid/content/Context;)V
    .locals 6

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Ljwc;->p:Z

    .line 6
    .line 7
    iput-object p2, p0, Ljwc;->a:Landroid/content/Context;

    .line 8
    .line 9
    iput-object p1, p0, Ljwc;->b:Lqhw;

    .line 10
    .line 11
    new-instance v0, Ljff;

    .line 12
    .line 13
    new-instance v1, Ljfc;

    .line 14
    .line 15
    sget-object v2, Ljfd;->b:Ljfd;

    .line 16
    .line 17
    invoke-direct {v1, v2}, Ljfc;-><init>(Ljfd;)V

    .line 18
    .line 19
    .line 20
    invoke-direct {v0, p2, v1, p1}, Ljff;-><init>(Landroid/content/Context;Ljfc;Lqhw;)V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Ljwc;->o:Ljfa;

    .line 24
    .line 25
    invoke-static {p2}, Lgta;->a(Landroid/content/Context;)Lgta;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    iget-object v0, v0, Lgta;->e:Lgsq;

    .line 30
    .line 31
    iput-object v0, p0, Ljwc;->c:Lgsq;

    .line 32
    .line 33
    invoke-static {p2}, Lhac;->c(Landroid/content/Context;)Lhac;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    iput-object v0, p0, Ljwc;->e:Lhac;

    .line 38
    .line 39
    invoke-virtual {v0}, Lhac;->d()Loee;

    .line 40
    .line 41
    .line 42
    move-result-object v0

    .line 43
    iput-object v0, p0, Ljwc;->f:Loee;

    .line 44
    .line 45
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 46
    .line 47
    .line 48
    move-result-object v0

    .line 49
    iget-object v4, v0, Lnqa;->b:Lycf;

    .line 50
    .line 51
    invoke-static {}, Loia;->a()Loia;

    .line 52
    .line 53
    .line 54
    move-result-object v2

    .line 55
    sget-object v0, Lohu;->instance:Lohu;

    .line 56
    .line 57
    iget-object v3, v0, Lohu;->i:Lohs;

    .line 58
    .line 59
    new-instance v0, Ljvn;

    .line 60
    .line 61
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 62
    .line 63
    .line 64
    move-result-object v1

    .line 65
    iget-object v5, v1, Lnqa;->c:Lycf;

    .line 66
    .line 67
    move-object v1, p2

    .line 68
    invoke-direct/range {v0 .. v5}, Ljvn;-><init>(Landroid/content/Context;Loia;Lohs;Lycf;Lycf;)V

    .line 69
    .line 70
    .line 71
    iput-object v0, p0, Ljwc;->d:Ljvn;

    .line 72
    .line 73
    iput-object v2, p0, Ljwc;->g:Loia;

    .line 74
    .line 75
    iput-object v3, p0, Ljwc;->l:Lohs;

    .line 76
    .line 77
    const-string p2, "recent_sticker_shared"

    .line 78
    .line 79
    invoke-static {v1, p2}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 80
    .line 81
    .line 82
    move-result-object p2

    .line 83
    iput-object p2, p0, Ljwc;->i:Lgtt;

    .line 84
    .line 85
    const-string p2, "recent_gifs_shared"

    .line 86
    .line 87
    invoke-static {v1, p2}, Lgtt;->a(Landroid/content/Context;Ljava/lang/String;)Lgtt;

    .line 88
    .line 89
    .line 90
    move-result-object p2

    .line 91
    iput-object p2, p0, Ljwc;->j:Lgtt;

    .line 92
    .line 93
    new-instance p2, Lgto;

    .line 94
    .line 95
    invoke-direct {p2, v1, p1}, Lgto;-><init>(Landroid/content/Context;Lqhw;)V

    .line 96
    .line 97
    .line 98
    iput-object p2, p0, Ljwc;->h:Lgto;

    .line 99
    .line 100
    new-instance p1, Lnyp;

    .line 101
    .line 102
    const/4 p2, 0x0

    .line 103
    invoke-direct {p1, v1, p2}, Lnyp;-><init>(Landroid/content/Context;[C)V

    .line 104
    .line 105
    .line 106
    iput-object p1, p0, Ljwc;->m:Lnyp;

    .line 107
    .line 108
    iput-object v4, p0, Ljwc;->k:Lycf;

    .line 109
    .line 110
    return-void
.end method

.method public static b(Lkbf;Lj$/util/Optional;Lj$/util/Optional;Ljava/lang/String;)Lwyx;
    .locals 3

    .line 1
    new-instance v0, Lwys;

    .line 2
    .line 3
    const/4 v1, 0x4

    .line 4
    invoke-direct {v0, v1}, Lwym;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    const/4 v2, 0x1

    .line 12
    if-nez v1, :cond_0

    .line 13
    .line 14
    invoke-virtual {p2}, Lj$/util/Optional;->isPresent()Z

    .line 15
    .line 16
    .line 17
    move-result v1

    .line 18
    if-nez v1, :cond_0

    .line 19
    .line 20
    const/4 v2, 0x0

    .line 21
    :cond_0
    invoke-interface {p0}, Lkbf;->j()Z

    .line 22
    .line 23
    .line 24
    move-result p0

    .line 25
    if-nez p0, :cond_1

    .line 26
    .line 27
    if-eqz v2, :cond_1

    .line 28
    .line 29
    new-instance p0, Lkbi;

    .line 30
    .line 31
    new-instance v1, Lkdj;

    .line 32
    .line 33
    invoke-direct {v1, p3}, Lkdj;-><init>(Ljava/lang/String;)V

    .line 34
    .line 35
    .line 36
    invoke-direct {p0, v1, p3}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    :cond_1
    invoke-virtual {p1}, Lj$/util/Optional;->isPresent()Z

    .line 43
    .line 44
    .line 45
    move-result p0

    .line 46
    if-eqz p0, :cond_2

    .line 47
    .line 48
    invoke-virtual {p1}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 53
    .line 54
    .line 55
    :cond_2
    invoke-virtual {p2}, Lj$/util/Optional;->isPresent()Z

    .line 56
    .line 57
    .line 58
    move-result p0

    .line 59
    if-eqz p0, :cond_3

    .line 60
    .line 61
    invoke-virtual {p2}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 62
    .line 63
    .line 64
    move-result-object p0

    .line 65
    invoke-virtual {v0, p0}, Lwys;->h(Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    :cond_3
    invoke-virtual {v0}, Lwys;->g()Lwyx;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    return-object p0
.end method

.method public static o(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z
    .locals 4

    .line 1
    sget-object v0, Lhaa;->a:Lhaa;

    .line 2
    .line 3
    sget-object v0, Lojp;->c:Lomh;

    .line 4
    .line 5
    invoke-interface {v0}, Lomh;->g()Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    check-cast v0, Ljava/lang/Boolean;

    .line 10
    .line 11
    invoke-virtual {v0}, Ljava/lang/Boolean;->booleanValue()Z

    .line 12
    .line 13
    .line 14
    move-result v0

    .line 15
    const/4 v1, 0x0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    invoke-static {p0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->getInstance(Landroid/content/Context;)Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 19
    .line 20
    .line 21
    move-result-object p0

    .line 22
    const-class v0, Lcom/google/android/apps/inputmethod/libs/expression/extension/IGifKeyboardExtension;

    .line 23
    .line 24
    invoke-virtual {p0, v0}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->l(Ljava/lang/Class;)Z

    .line 25
    .line 26
    .line 27
    move-result p0

    .line 28
    if-eqz p0, :cond_1

    .line 29
    .line 30
    sget-object p0, Lojo;->a:Lwyx;

    .line 31
    .line 32
    invoke-virtual {p0}, Lwyx;->isEmpty()Z

    .line 33
    .line 34
    .line 35
    move-result v0

    .line 36
    if-nez v0, :cond_0

    .line 37
    .line 38
    invoke-static {p1, p0}, Lodi;->s(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Iterable;)Z

    .line 39
    .line 40
    .line 41
    move-result p0

    .line 42
    if-eqz p0, :cond_2

    .line 43
    .line 44
    :cond_0
    const/4 v1, 0x1

    .line 45
    goto :goto_0

    .line 46
    :cond_1
    sget-object p0, Ljwc;->n:Lxhg;

    .line 47
    .line 48
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    check-cast p0, Lxhd;

    .line 53
    .line 54
    const/16 p1, 0x295

    .line 55
    .line 56
    const-string v0, "ExpressionQueryResultsSuperInsertItemProvider.java"

    .line 57
    .line 58
    const-string v2, "com/google/android/apps/inputmethod/libs/search/superinsert/ExpressionQueryResultsSuperInsertItemProvider"

    .line 59
    .line 60
    const-string v3, "isGifSupported"

    .line 61
    .line 62
    invoke-interface {p0, v2, v3, p1, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 63
    .line 64
    .line 65
    move-result-object p0

    .line 66
    check-cast p0, Lxhd;

    .line 67
    .line 68
    const-string p1, "The gif is not enabled"

    .line 69
    .line 70
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 71
    .line 72
    .line 73
    :cond_2
    :goto_0
    return v1
.end method

.method public static p(I)Lxqo;
    .locals 1

    .line 1
    const/4 v0, 0x2

    .line 2
    if-ne p0, v0, :cond_0

    .line 3
    .line 4
    sget-object p0, Lxqo;->c:Lxqo;

    .line 5
    .line 6
    goto :goto_0

    .line 7
    :cond_0
    sget-object p0, Lxqo;->b:Lxqo;

    .line 8
    .line 9
    :goto_0
    return-object p0
.end method

.method private static s(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;Ljava/lang/String;)Lj$/util/Optional;
    .locals 2

    .line 1
    invoke-virtual {p3}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_3

    .line 10
    .line 11
    new-instance v0, Lxad;

    .line 12
    .line 13
    invoke-direct {v0}, Lxad;-><init>()V

    .line 14
    .line 15
    .line 16
    invoke-static {p0, p1}, Ljwc;->o(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 17
    .line 18
    .line 19
    move-result v1

    .line 20
    if-eqz v1, :cond_0

    .line 21
    .line 22
    sget-object v1, Ljwi;->b:Ljwi;

    .line 23
    .line 24
    invoke-virtual {v0, v1}, Lxad;->h(Ljava/lang/Object;)V

    .line 25
    .line 26
    .line 27
    :cond_0
    invoke-static {p1}, Ljwc;->t(Landroid/view/inputmethod/EditorInfo;)Z

    .line 28
    .line 29
    .line 30
    move-result p1

    .line 31
    if-eqz p1, :cond_1

    .line 32
    .line 33
    sget-object p1, Ljwi;->a:Ljwi;

    .line 34
    .line 35
    invoke-virtual {v0, p1}, Lxad;->h(Ljava/lang/Object;)V

    .line 36
    .line 37
    .line 38
    :cond_1
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 39
    .line 40
    .line 41
    move-result-object p1

    .line 42
    invoke-virtual {p1}, Lxaf;->isEmpty()Z

    .line 43
    .line 44
    .line 45
    move-result p1

    .line 46
    if-eqz p1, :cond_2

    .line 47
    .line 48
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 49
    .line 50
    .line 51
    move-result-object p0

    .line 52
    goto :goto_0

    .line 53
    :cond_2
    new-instance p1, Ljwj;

    .line 54
    .line 55
    invoke-virtual {v0}, Lxad;->g()Lxaf;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    invoke-direct {p1, p2, p3, v0}, Ljwj;-><init>(Lkbf;Ljava/lang/String;Lxaf;)V

    .line 60
    .line 61
    .line 62
    new-instance p2, Lkbi;

    .line 63
    .line 64
    const p3, 0x7f1403b1

    .line 65
    .line 66
    .line 67
    invoke-virtual {p0, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 68
    .line 69
    .line 70
    move-result-object p0

    .line 71
    invoke-direct {p2, p1, p0}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 72
    .line 73
    .line 74
    invoke-static {p2}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 75
    .line 76
    .line 77
    move-result-object p0

    .line 78
    goto :goto_0

    .line 79
    :cond_3
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    :goto_0
    return-object p0
.end method

.method private static t(Landroid/view/inputmethod/EditorInfo;)Z
    .locals 5

    .line 1
    sget-object v0, Lhaa;->a:Lhaa;

    .line 2
    .line 3
    invoke-virtual {v0}, Lhaa;->b()Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_0

    .line 9
    .line 10
    sget-object p0, Ljwc;->n:Lxhg;

    .line 11
    .line 12
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lxhd;

    .line 17
    .line 18
    const/16 v0, 0x2a0

    .line 19
    .line 20
    const-string v2, "ExpressionQueryResultsSuperInsertItemProvider.java"

    .line 21
    .line 22
    const-string v3, "com/google/android/apps/inputmethod/libs/search/superinsert/ExpressionQueryResultsSuperInsertItemProvider"

    .line 23
    .line 24
    const-string v4, "isStickerSupported"

    .line 25
    .line 26
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 27
    .line 28
    .line 29
    move-result-object p0

    .line 30
    check-cast p0, Lxhd;

    .line 31
    .line 32
    const-string v0, "The sticker is not supported"

    .line 33
    .line 34
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 35
    .line 36
    .line 37
    goto :goto_0

    .line 38
    :cond_0
    sget-object v0, Lojo;->b:Lwyx;

    .line 39
    .line 40
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 41
    .line 42
    .line 43
    move-result v2

    .line 44
    if-nez v2, :cond_1

    .line 45
    .line 46
    invoke-static {p0, v0}, Lodi;->s(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Iterable;)Z

    .line 47
    .line 48
    .line 49
    move-result p0

    .line 50
    if-eqz p0, :cond_2

    .line 51
    .line 52
    :cond_1
    const/4 v1, 0x1

    .line 53
    :cond_2
    :goto_0
    return v1
.end method


# virtual methods
.method public final a(Lwyx;I)Lwyx;
    .locals 2

    .line 1
    invoke-static {p1}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Ljhj;

    .line 6
    .line 7
    const/4 v1, 0x7

    .line 8
    invoke-direct {v0, p0, v1}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p1, v0}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    int-to-long p1, p2

    .line 16
    invoke-interface {p0, p1, p2}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    sget-object p1, Lwwd;->a:Lj$/util/stream/Collector;

    .line 21
    .line 22
    invoke-interface {p0, p1}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lwyx;

    .line 27
    .line 28
    return-object p0
.end method

.method public final c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z
    .locals 3

    .line 1
    iget-boolean p0, p0, Ljwc;->p:Z

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-nez p0, :cond_0

    .line 5
    .line 6
    sget-object p0, Ljwc;->n:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0x28c

    .line 15
    .line 16
    const-string p2, "ExpressionQueryResultsSuperInsertItemProvider.java"

    .line 17
    .line 18
    const-string v1, "com/google/android/apps/inputmethod/libs/search/superinsert/ExpressionQueryResultsSuperInsertItemProvider"

    .line 19
    .line 20
    const-string v2, "isEmojiSupported"

    .line 21
    .line 22
    invoke-interface {p0, v1, v2, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "The emoji engine is not ready yet"

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    if-eqz p2, :cond_1

    .line 35
    .line 36
    invoke-static {p1, p2}, Lojo;->b(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 37
    .line 38
    .line 39
    move-result p0

    .line 40
    if-eqz p0, :cond_2

    .line 41
    .line 42
    :cond_1
    const/4 v0, 0x1

    .line 43
    :cond_2
    :goto_0
    return v0
.end method

.method public final d(Landroid/content/Context;)Lkbh;
    .locals 2

    .line 1
    new-instance p0, Lkbh;

    .line 2
    .line 3
    const v0, 0x7f1403a9

    .line 4
    .line 5
    .line 6
    invoke-virtual {p1, v0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 7
    .line 8
    .line 9
    move-result-object p1

    .line 10
    const v0, 0x7f080574

    .line 11
    .line 12
    .line 13
    const-string v1, "expressions"

    .line 14
    .line 15
    invoke-direct {p0, v0, v1, p1}, Lkbh;-><init>(ILjava/lang/String;Ljava/lang/String;)V

    .line 16
    .line 17
    .line 18
    return-object p0
.end method

.method public final synthetic dump(Landroid/util/Printer;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    .line 2
    return-void
.end method

.method public final e(Ljava/lang/Throwable;)V
    .locals 7

    .line 1
    sget-object p0, Ljwc;->n:Lxhg;

    .line 2
    .line 3
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    const/16 v4, 0x2cf

    .line 8
    .line 9
    const-string v5, "ExpressionQueryResultsSuperInsertItemProvider.java"

    .line 10
    .line 11
    const-string v1, "EmojiCompat compat metadata failed"

    .line 12
    .line 13
    const-string v2, "com/google/android/apps/inputmethod/libs/search/superinsert/ExpressionQueryResultsSuperInsertItemProvider"

    .line 14
    .line 15
    const-string v3, "onFailed"

    .line 16
    .line 17
    move-object v6, p1

    .line 18
    invoke-static/range {v0 .. v6}, La;->cs(Lxhu;Ljava/lang/String;Ljava/lang/String;Ljava/lang/String;CLjava/lang/String;Ljava/lang/Throwable;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final f()V
    .locals 0

    .line 1
    return-void
.end method

.method public final g(Lkbj;Lkbf;Landroid/view/ViewGroup;Z)Lycb;
    .locals 13

    .line 1
    iget-object v2, p0, Ljwc;->a:Landroid/content/Context;

    .line 2
    .line 3
    iget-object v7, p1, Lkbj;->c:Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    invoke-virtual {p0, v2, v7}, Ljwc;->c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 6
    .line 7
    .line 8
    move-result v3

    .line 9
    if-nez v3, :cond_0

    .line 10
    .line 11
    invoke-static {v2, v7}, Ljwc;->o(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 12
    .line 13
    .line 14
    move-result v3

    .line 15
    if-nez v3, :cond_0

    .line 16
    .line 17
    invoke-static {v7}, Ljwc;->t(Landroid/view/inputmethod/EditorInfo;)Z

    .line 18
    .line 19
    .line 20
    move-result v3

    .line 21
    if-nez v3, :cond_0

    .line 22
    .line 23
    sget-object v0, Lxed;->a:Lwyx;

    .line 24
    .line 25
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 26
    .line 27
    .line 28
    move-result-object v0

    .line 29
    return-object v0

    .line 30
    :cond_0
    iget-object v0, p1, Lkbj;->a:Ljava/lang/String;

    .line 31
    .line 32
    invoke-static {v0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 33
    .line 34
    .line 35
    move-result v3

    .line 36
    const/4 v4, 0x0

    .line 37
    const/4 v5, 0x1

    .line 38
    const/4 v6, 0x2

    .line 39
    if-eqz v3, :cond_4

    .line 40
    .line 41
    move v3, v6

    .line 42
    invoke-virtual/range {p3 .. p3}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 43
    .line 44
    .line 45
    move-result-object v6

    .line 46
    move v8, v3

    .line 47
    invoke-static {v8}, Lkvl;->Q(I)I

    .line 48
    .line 49
    .line 50
    move-result v3

    .line 51
    invoke-virtual {p0, v6, v7}, Ljwc;->c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_1

    .line 56
    .line 57
    iget-object v0, p0, Ljwc;->c:Lgsq;

    .line 58
    .line 59
    shl-int/lit8 v2, v3, 0x1

    .line 60
    .line 61
    int-to-long v9, v2

    .line 62
    invoke-virtual {v0, v9, v10}, Lgsq;->b(J)Lorm;

    .line 63
    .line 64
    .line 65
    move-result-object v0

    .line 66
    goto :goto_0

    .line 67
    :cond_1
    sget-object v0, Lxed;->a:Lwyx;

    .line 68
    .line 69
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 70
    .line 71
    .line 72
    move-result-object v0

    .line 73
    :goto_0
    move-object v2, v0

    .line 74
    invoke-static {v6, v7}, Ljwc;->o(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 75
    .line 76
    .line 77
    move-result v0

    .line 78
    if-eqz v0, :cond_2

    .line 79
    .line 80
    iget-object v0, p0, Ljwc;->j:Lgtt;

    .line 81
    .line 82
    invoke-virtual {v0}, Lgtt;->b()Lorm;

    .line 83
    .line 84
    .line 85
    move-result-object v0

    .line 86
    goto :goto_1

    .line 87
    :cond_2
    sget-object v0, Lxed;->a:Lwyx;

    .line 88
    .line 89
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 90
    .line 91
    .line 92
    move-result-object v0

    .line 93
    :goto_1
    invoke-static {v7}, Ljwc;->t(Landroid/view/inputmethod/EditorInfo;)Z

    .line 94
    .line 95
    .line 96
    move-result v9

    .line 97
    if-eqz v9, :cond_3

    .line 98
    .line 99
    iget-object v9, p0, Ljwc;->i:Lgtt;

    .line 100
    .line 101
    invoke-virtual {v9}, Lgtt;->b()Lorm;

    .line 102
    .line 103
    .line 104
    move-result-object v9

    .line 105
    goto :goto_2

    .line 106
    :cond_3
    sget-object v9, Lxed;->a:Lwyx;

    .line 107
    .line 108
    invoke-static {v9}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 109
    .line 110
    .line 111
    move-result-object v9

    .line 112
    :goto_2
    const/4 v10, 0x3

    .line 113
    new-array v10, v10, [Lycb;

    .line 114
    .line 115
    aput-object v2, v10, v4

    .line 116
    .line 117
    aput-object v0, v10, v5

    .line 118
    .line 119
    aput-object v9, v10, v8

    .line 120
    .line 121
    invoke-static {v10}, Lorm;->L([Lycb;)Llut;

    .line 122
    .line 123
    .line 124
    move-result-object v10

    .line 125
    move-object v4, v0

    .line 126
    new-instance v0, Ljvw;

    .line 127
    .line 128
    move-object v1, p0

    .line 129
    move-object v8, p2

    .line 130
    move-object v5, v9

    .line 131
    invoke-direct/range {v0 .. v8}, Ljvw;-><init>(Ljwc;Lorm;ILorm;Lorm;Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;)V

    .line 132
    .line 133
    .line 134
    sget-object v1, Lnqi;->b:Lnqi;

    .line 135
    .line 136
    invoke-virtual {v10, v0, v1}, Llut;->m(Lyag;Ljava/util/concurrent/Executor;)Lorm;

    .line 137
    .line 138
    .line 139
    move-result-object v0

    .line 140
    goto :goto_3

    .line 141
    :cond_4
    move v8, v6

    .line 142
    invoke-virtual/range {p3 .. p3}, Landroid/view/ViewGroup;->getContext()Landroid/content/Context;

    .line 143
    .line 144
    .line 145
    move-result-object v3

    .line 146
    invoke-virtual {p0, v3, v7}, Ljwc;->c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 147
    .line 148
    .line 149
    move-result v9

    .line 150
    if-nez v9, :cond_6

    .line 151
    .line 152
    invoke-static {v3, v7, p2, v0}, Ljwc;->s(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;Ljava/lang/String;)Lj$/util/Optional;

    .line 153
    .line 154
    .line 155
    move-result-object v0

    .line 156
    invoke-virtual {v0}, Lj$/util/Optional;->isPresent()Z

    .line 157
    .line 158
    .line 159
    move-result v1

    .line 160
    if-ne v5, v1, :cond_5

    .line 161
    .line 162
    invoke-virtual {v0}, Lj$/util/Optional;->get()Ljava/lang/Object;

    .line 163
    .line 164
    .line 165
    move-result-object v0

    .line 166
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 167
    .line 168
    .line 169
    move-result-object v0

    .line 170
    invoke-static {v0}, Lj$/util/Optional;->ofNullable(Ljava/lang/Object;)Lj$/util/Optional;

    .line 171
    .line 172
    .line 173
    move-result-object v0

    .line 174
    :cond_5
    sget-object v1, Lxed;->a:Lwyx;

    .line 175
    .line 176
    invoke-virtual {v0, v1}, Lj$/util/Optional;->orElse(Ljava/lang/Object;)Ljava/lang/Object;

    .line 177
    .line 178
    .line 179
    move-result-object v0

    .line 180
    check-cast v0, Lwyx;

    .line 181
    .line 182
    invoke-static {v0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 183
    .line 184
    .line 185
    move-result-object v0

    .line 186
    goto :goto_3

    .line 187
    :cond_6
    invoke-static {v8}, Lkvl;->Q(I)I

    .line 188
    .line 189
    .line 190
    move-result v9

    .line 191
    iget-object v10, p0, Ljwc;->o:Ljfa;

    .line 192
    .line 193
    invoke-static {v0}, Lwyx;->q(Ljava/lang/Object;)Lwyx;

    .line 194
    .line 195
    .line 196
    move-result-object v11

    .line 197
    sget-object v12, Ljfa;->a:Ljex;

    .line 198
    .line 199
    invoke-interface {v10, v2, v11, v12}, Ljfa;->b(Landroid/content/Context;Ljava/util/List;Ljex;)Lorm;

    .line 200
    .line 201
    .line 202
    move-result-object v2

    .line 203
    invoke-static {v3, v7, p2, v0}, Ljwc;->s(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;Ljava/lang/String;)Lj$/util/Optional;

    .line 204
    .line 205
    .line 206
    move-result-object v7

    .line 207
    invoke-static {v7}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 208
    .line 209
    .line 210
    move-result-object v7

    .line 211
    new-array v8, v8, [Lycb;

    .line 212
    .line 213
    aput-object v2, v8, v4

    .line 214
    .line 215
    aput-object v7, v8, v5

    .line 216
    .line 217
    invoke-static {v8}, Lorm;->L([Lycb;)Llut;

    .line 218
    .line 219
    .line 220
    move-result-object v10

    .line 221
    move-object v4, v7

    .line 222
    move-object v7, v0

    .line 223
    new-instance v0, Ljwa;

    .line 224
    .line 225
    const/4 v8, 0x0

    .line 226
    move-object v1, p0

    .line 227
    move-object v6, p2

    .line 228
    move-object v5, v3

    .line 229
    move v3, v9

    .line 230
    invoke-direct/range {v0 .. v8}, Ljwa;-><init>(Ljwc;Lorm;ILorm;Landroid/content/Context;Lkbf;Ljava/lang/String;I)V

    .line 231
    .line 232
    .line 233
    sget-object v1, Lnqi;->b:Lnqi;

    .line 234
    .line 235
    invoke-virtual {v10, v0, v1}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 236
    .line 237
    .line 238
    move-result-object v0

    .line 239
    :goto_3
    return-object v0
.end method

.method public final gb(Landroid/content/Context;Lqkv;)V
    .locals 0

    .line 1
    const-string p0, "ExpressionQueryResultsSuperInsertItemProvider.onCreate"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final gc()V
    .locals 0

    .line 1
    const-string p0, "ExpressionQueryResultsSuperInsertItemProvider.onDestroy"

    .line 2
    .line 3
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final synthetic getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lrfl;->B(Lobz;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final h(Lkbj;Lkbf;Landroid/view/ViewParent;)Lycb;
    .locals 9

    .line 1
    iget-object p3, p0, Ljwc;->a:Landroid/content/Context;

    .line 2
    .line 3
    iget-object v0, p1, Lkbj;->c:Landroid/view/inputmethod/EditorInfo;

    .line 4
    .line 5
    invoke-virtual {p0, p3, v0}, Ljwc;->c(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;)Z

    .line 6
    .line 7
    .line 8
    move-result p3

    .line 9
    if-eqz p3, :cond_3

    .line 10
    .line 11
    iget-object p1, p1, Lkbj;->b:Lpfx;

    .line 12
    .line 13
    if-nez p1, :cond_0

    .line 14
    .line 15
    const-string p1, ""

    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    invoke-virtual {p1}, Lpfx;->i()Ljava/lang/CharSequence;

    .line 19
    .line 20
    .line 21
    move-result-object p1

    .line 22
    invoke-interface {p1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 23
    .line 24
    .line 25
    move-result-object p1

    .line 26
    invoke-virtual {p1}, Ljava/lang/String;->trim()Ljava/lang/String;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    :goto_0
    const/4 p3, 0x1

    .line 31
    invoke-static {p3}, Lkvl;->Q(I)I

    .line 32
    .line 33
    .line 34
    move-result v5

    .line 35
    new-instance v6, Ljvu;

    .line 36
    .line 37
    const/4 v0, 0x0

    .line 38
    invoke-direct {v6, v5, v0, p3}, Ljvu;-><init>(IZZ)V

    .line 39
    .line 40
    .line 41
    invoke-static {p1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 42
    .line 43
    .line 44
    move-result v1

    .line 45
    const/4 v2, 0x2

    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    sget-object p1, Lxed;->a:Lwyx;

    .line 49
    .line 50
    invoke-static {p1}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    goto :goto_2

    .line 55
    :cond_1
    iget-object v1, p0, Ljwc;->d:Ljvn;

    .line 56
    .line 57
    iget-object v3, v1, Ljvn;->c:Ljava/util/concurrent/atomic/AtomicReference;

    .line 58
    .line 59
    invoke-virtual {v3}, Ljava/util/concurrent/atomic/AtomicReference;->get()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v3

    .line 63
    check-cast v3, Lzzx;

    .line 64
    .line 65
    if-eqz v3, :cond_2

    .line 66
    .line 67
    invoke-static {v3}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 68
    .line 69
    .line 70
    move-result-object v3

    .line 71
    goto :goto_1

    .line 72
    :cond_2
    new-instance v3, Liuo;

    .line 73
    .line 74
    const/4 v4, 0x6

    .line 75
    invoke-direct {v3, v1, v4}, Liuo;-><init>(Ljava/lang/Object;I)V

    .line 76
    .line 77
    .line 78
    iget-object v4, v1, Ljvn;->f:Lycf;

    .line 79
    .line 80
    invoke-static {v3, v4}, Lorm;->n(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 81
    .line 82
    .line 83
    move-result-object v3

    .line 84
    new-instance v4, Ljfh;

    .line 85
    .line 86
    const/16 v7, 0x11

    .line 87
    .line 88
    invoke-direct {v4, v1, v7}, Ljfh;-><init>(Ljava/lang/Object;I)V

    .line 89
    .line 90
    .line 91
    iget-object v7, v1, Ljvn;->e:Lycf;

    .line 92
    .line 93
    invoke-virtual {v3, v4, v7}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 94
    .line 95
    .line 96
    move-result-object v3

    .line 97
    :goto_1
    new-instance v4, Ljvm;

    .line 98
    .line 99
    invoke-direct {v4, v1, p1, v5, v2}, Ljvm;-><init>(Ljava/lang/Object;Ljava/lang/Object;II)V

    .line 100
    .line 101
    .line 102
    iget-object v7, v1, Ljvn;->f:Lycf;

    .line 103
    .line 104
    invoke-virtual {v3, v4, v7}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 105
    .line 106
    .line 107
    move-result-object v3

    .line 108
    new-instance v4, Ljvm;

    .line 109
    .line 110
    invoke-direct {v4, v1, v5, p1, v0}, Ljvm;-><init>(Ljava/lang/Object;ILjava/lang/String;I)V

    .line 111
    .line 112
    .line 113
    iget-object p1, v1, Ljvn;->e:Lycf;

    .line 114
    .line 115
    invoke-virtual {v3, v4, p1}, Lorm;->s(Lwqz;Ljava/util/concurrent/Executor;)Lorm;

    .line 116
    .line 117
    .line 118
    move-result-object p1

    .line 119
    :goto_2
    move-object v3, p1

    .line 120
    iget-object p1, p0, Ljwc;->c:Lgsq;

    .line 121
    .line 122
    shl-int/lit8 v1, v5, 0x1

    .line 123
    .line 124
    int-to-long v7, v1

    .line 125
    invoke-virtual {p1, v7, v8}, Lgsq;->b(J)Lorm;

    .line 126
    .line 127
    .line 128
    move-result-object v4

    .line 129
    new-array p1, v2, [Lycb;

    .line 130
    .line 131
    aput-object v3, p1, v0

    .line 132
    .line 133
    aput-object v4, p1, p3

    .line 134
    .line 135
    invoke-static {p1}, Lorm;->L([Lycb;)Llut;

    .line 136
    .line 137
    .line 138
    move-result-object p1

    .line 139
    new-instance v0, Ljvz;

    .line 140
    .line 141
    move-object v1, p0

    .line 142
    move-object v2, p2

    .line 143
    invoke-direct/range {v0 .. v6}, Ljvz;-><init>(Ljwc;Lkbf;Lorm;Lorm;ILjvu;)V

    .line 144
    .line 145
    .line 146
    sget-object p0, Lnqi;->b:Lnqi;

    .line 147
    .line 148
    invoke-virtual {p1, v0, p0}, Llut;->l(Ljava/util/concurrent/Callable;Ljava/util/concurrent/Executor;)Lorm;

    .line 149
    .line 150
    .line 151
    move-result-object p0

    .line 152
    goto :goto_3

    .line 153
    :cond_3
    sget-object p0, Lxed;->a:Lwyx;

    .line 154
    .line 155
    invoke-static {p0}, Lorm;->l(Ljava/lang/Object;)Lorm;

    .line 156
    .line 157
    .line 158
    move-result-object p0

    .line 159
    :goto_3
    return-object p0
.end method

.method public final hm(Lohs;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ljwc;->l:Lohs;

    .line 2
    .line 3
    iget-object p0, p0, Ljwc;->d:Ljvn;

    .line 4
    .line 5
    iput-object p1, p0, Ljvn;->g:Lohs;

    .line 6
    .line 7
    return-void
.end method

.method public final synthetic j()Ljava/lang/String;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final k(Landroid/content/Context;)Ljava/lang/String;
    .locals 0

    .line 1
    const p0, 0x7f1410bc

    .line 2
    .line 3
    .line 4
    invoke-virtual {p1, p0}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final l()V
    .locals 2

    .line 1
    iget-object v0, p0, Ljwc;->o:Ljfa;

    .line 2
    .line 3
    invoke-interface {v0}, Ljfa;->f()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    iput-boolean v1, p0, Ljwc;->p:Z

    .line 8
    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    iget-object v1, p0, Ljwc;->a:Landroid/content/Context;

    .line 12
    .line 13
    invoke-interface {v0, v1}, Ljfa;->d(Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    sget-object v0, Lohu;->instance:Lohu;

    .line 17
    .line 18
    invoke-virtual {v0, p0}, Lohu;->d(Loht;)V

    .line 19
    .line 20
    .line 21
    return-void
.end method

.method public final m()V
    .locals 1

    .line 1
    iget-object v0, p0, Ljwc;->o:Ljfa;

    .line 2
    .line 3
    invoke-interface {v0}, Ljfa;->e()V

    .line 4
    .line 5
    .line 6
    const/4 v0, 0x0

    .line 7
    iput-boolean v0, p0, Ljwc;->p:Z

    .line 8
    .line 9
    sget-object v0, Lohu;->instance:Lohu;

    .line 10
    .line 11
    invoke-virtual {v0, p0}, Lohu;->e(Loht;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method

.method public final synthetic n()Z
    .locals 0

    .line 1
    const/4 p0, 0x1

    .line 2
    return p0
.end method

.method public final q(Landroid/content/Context;Lkbf;Lwyx;Ljava/lang/String;ILjvu;)Lj$/util/Optional;
    .locals 7

    .line 1
    invoke-virtual {p3}, Lwyx;->isEmpty()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v2, p0, Ljwc;->e:Lhac;

    .line 13
    .line 14
    new-instance v0, Ljvv;

    .line 15
    .line 16
    new-instance v6, Ljwb;

    .line 17
    .line 18
    invoke-direct {v6, p0, p2, p5, p4}, Ljwb;-><init>(Ljwc;Lkbf;ILjava/lang/String;)V

    .line 19
    .line 20
    .line 21
    move-object v1, p2

    .line 22
    move-object v3, p3

    .line 23
    move-object v4, p4

    .line 24
    move-object v5, p6

    .line 25
    invoke-direct/range {v0 .. v6}, Ljvv;-><init>(Lkbf;Lhac;Lwyx;Ljava/lang/String;Ljvu;Ljwb;)V

    .line 26
    .line 27
    .line 28
    new-instance p0, Lkbi;

    .line 29
    .line 30
    const p2, 0x7f140316

    .line 31
    .line 32
    .line 33
    invoke-virtual {p1, p2}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 34
    .line 35
    .line 36
    move-result-object p1

    .line 37
    invoke-direct {p0, v0, p1}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 38
    .line 39
    .line 40
    invoke-static {p0}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    :goto_0
    return-object p0
.end method

.method public final r(Landroid/content/Context;Landroid/view/inputmethod/EditorInfo;Lkbf;Ljava/util/List;Ljava/util/List;Ljwf;)Lj$/util/Optional;
    .locals 3

    .line 1
    const/4 v0, 0x2

    .line 2
    new-array v0, v0, [Lj$/util/stream/Stream;

    .line 3
    .line 4
    invoke-static {p4}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 5
    .line 6
    .line 7
    move-result-object p4

    .line 8
    new-instance v1, Ljqh;

    .line 9
    .line 10
    const/4 v2, 0x7

    .line 11
    invoke-direct {v1, v2}, Ljqh;-><init>(I)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p4, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 15
    .line 16
    .line 17
    move-result-object p4

    .line 18
    const/4 v1, 0x0

    .line 19
    aput-object p4, v0, v1

    .line 20
    .line 21
    invoke-static {p5}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 22
    .line 23
    .line 24
    move-result-object p4

    .line 25
    new-instance p5, Ljqh;

    .line 26
    .line 27
    const/16 v1, 0x8

    .line 28
    .line 29
    invoke-direct {p5, v1}, Ljqh;-><init>(I)V

    .line 30
    .line 31
    .line 32
    invoke-interface {p4, p5}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 33
    .line 34
    .line 35
    move-result-object p4

    .line 36
    const/4 p5, 0x1

    .line 37
    aput-object p4, v0, p5

    .line 38
    .line 39
    invoke-static {v0}, Lxlq;->b([Lj$/util/stream/Stream;)Lj$/util/stream/Stream;

    .line 40
    .line 41
    .line 42
    move-result-object p4

    .line 43
    new-instance p5, Ljqh;

    .line 44
    .line 45
    const/16 v0, 0x9

    .line 46
    .line 47
    invoke-direct {p5, v0}, Ljqh;-><init>(I)V

    .line 48
    .line 49
    .line 50
    invoke-static {p5}, Lj$/util/Comparator$-CC;->comparing(Ljava/util/function/Function;)Ljava/util/Comparator;

    .line 51
    .line 52
    .line 53
    move-result-object p5

    .line 54
    invoke-static {p5}, Lj$/util/Comparator$-EL;->reversed(Ljava/util/Comparator;)Ljava/util/Comparator;

    .line 55
    .line 56
    .line 57
    move-result-object p5

    .line 58
    invoke-interface {p4, p5}, Lj$/util/stream/Stream;->sorted(Ljava/util/Comparator;)Lj$/util/stream/Stream;

    .line 59
    .line 60
    .line 61
    move-result-object p4

    .line 62
    const-wide/16 v0, 0x4

    .line 63
    .line 64
    invoke-interface {p4, v0, v1}, Lj$/util/stream/Stream;->limit(J)Lj$/util/stream/Stream;

    .line 65
    .line 66
    .line 67
    move-result-object p4

    .line 68
    sget-object p5, Lwwd;->a:Lj$/util/stream/Collector;

    .line 69
    .line 70
    invoke-interface {p4, p5}, Lj$/util/stream/Stream;->collect(Lj$/util/stream/Collector;)Ljava/lang/Object;

    .line 71
    .line 72
    .line 73
    move-result-object p4

    .line 74
    check-cast p4, Lwyx;

    .line 75
    .line 76
    invoke-virtual {p4}, Lwyx;->isEmpty()Z

    .line 77
    .line 78
    .line 79
    move-result p5

    .line 80
    if-eqz p5, :cond_0

    .line 81
    .line 82
    invoke-static {}, Lj$/util/Optional;->empty()Lj$/util/Optional;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    goto :goto_0

    .line 87
    :cond_0
    move-object p5, p0

    .line 88
    new-instance p0, Ljwh;

    .line 89
    .line 90
    if-nez p2, :cond_1

    .line 91
    .line 92
    new-instance p2, Landroid/view/inputmethod/EditorInfo;

    .line 93
    .line 94
    invoke-direct {p2}, Landroid/view/inputmethod/EditorInfo;-><init>()V

    .line 95
    .line 96
    .line 97
    :cond_1
    move-object v0, p4

    .line 98
    move-object p4, p3

    .line 99
    new-instance p3, Ljvx;

    .line 100
    .line 101
    invoke-direct {p3, p5, p2, p4}, Ljvx;-><init>(Ljwc;Landroid/view/inputmethod/EditorInfo;Lkbf;)V

    .line 102
    .line 103
    .line 104
    move-object p5, p6

    .line 105
    move-object p2, v0

    .line 106
    invoke-direct/range {p0 .. p5}, Ljwh;-><init>(Landroid/content/Context;Lwyx;Ljava/util/function/BiConsumer;Lkbf;Ljwf;)V

    .line 107
    .line 108
    .line 109
    new-instance p2, Lkbi;

    .line 110
    .line 111
    const p3, 0x7f1403a8

    .line 112
    .line 113
    .line 114
    invoke-virtual {p1, p3}, Landroid/content/Context;->getString(I)Ljava/lang/String;

    .line 115
    .line 116
    .line 117
    move-result-object p1

    .line 118
    invoke-direct {p2, p0, p1}, Lkbi;-><init>(Lkbk;Ljava/lang/String;)V

    .line 119
    .line 120
    .line 121
    invoke-static {p2}, Lj$/util/Optional;->of(Ljava/lang/Object;)Lj$/util/Optional;

    .line 122
    .line 123
    .line 124
    move-result-object p0

    .line 125
    :goto_0
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
