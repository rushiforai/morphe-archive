.class public final Losk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lotg;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lotg;

.field public final c:Lotg;

.field private final d:Ljava/util/concurrent/Executor;

.field private final e:Z

.field private final f:Lqhw;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/genai/FallbackPrivateInferenceHandler"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Losk;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lotg;Lotg;Ljava/util/concurrent/Executor;Lqhw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Losk;->b:Lotg;

    .line 5
    .line 6
    iput-object p2, p0, Losk;->c:Lotg;

    .line 7
    .line 8
    iput-object p3, p0, Losk;->d:Ljava/util/concurrent/Executor;

    .line 9
    .line 10
    iput-object p4, p0, Losk;->f:Lqhw;

    .line 11
    .line 12
    invoke-static {}, Lotv;->c()Z

    .line 13
    .line 14
    .line 15
    move-result p1

    .line 16
    iput-boolean p1, p0, Losk;->e:Z

    .line 17
    .line 18
    sget-object p0, Losk;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lxhd;

    .line 25
    .line 26
    const/16 p2, 0x35

    .line 27
    .line 28
    const-string p3, "FallbackPrivateInferenceHandler.java"

    .line 29
    .line 30
    const-string p4, "com/google/android/libraries/inputmethod/genai/FallbackPrivateInferenceHandler"

    .line 31
    .line 32
    const-string v0, "<init>"

    .line 33
    .line 34
    invoke-interface {p0, p4, v0, p2, p3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    check-cast p0, Lxhd;

    .line 39
    .line 40
    invoke-static {p1}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 41
    .line 42
    .line 43
    move-result-object p1

    .line 44
    const-string p2, "Initialized FallbackPrivateInferenceHandler. isStaticallyEligible: %b"

    .line 45
    .line 46
    invoke-interface {p0, p2, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 47
    .line 48
    .line 49
    return-void
.end method

.method public static i(Ljava/lang/Throwable;)Z
    .locals 3

    .line 1
    invoke-static {p0}, Lacdg;->c(Ljava/lang/Throwable;)Lacdg;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    const/4 v1, 0x1

    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    iget-object v0, v0, Lacdg;->o:Lacdd;

    .line 9
    .line 10
    sget-object v2, Lacdd;->a:Lacdd;

    .line 11
    .line 12
    if-eq v0, v2, :cond_0

    .line 13
    .line 14
    sget-object v2, Lacdd;->o:Lacdd;

    .line 15
    .line 16
    if-eq v0, v2, :cond_3

    .line 17
    .line 18
    sget-object v2, Lacdd;->h:Lacdd;

    .line 19
    .line 20
    if-eq v0, v2, :cond_3

    .line 21
    .line 22
    sget-object v2, Lacdd;->q:Lacdd;

    .line 23
    .line 24
    if-eq v0, v2, :cond_3

    .line 25
    .line 26
    sget-object v2, Lacdd;->d:Lacdd;

    .line 27
    .line 28
    if-eq v0, v2, :cond_3

    .line 29
    .line 30
    :cond_0
    invoke-virtual {p0}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 31
    .line 32
    .line 33
    move-result-object v0

    .line 34
    if-eqz v0, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Ljava/lang/Throwable;->getCause()Ljava/lang/Throwable;

    .line 37
    .line 38
    .line 39
    move-result-object p0

    .line 40
    :cond_1
    instance-of v0, p0, Ljava/lang/SecurityException;

    .line 41
    .line 42
    if-nez v0, :cond_3

    .line 43
    .line 44
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 45
    .line 46
    .line 47
    move-result-object v0

    .line 48
    if-eqz v0, :cond_2

    .line 49
    .line 50
    invoke-virtual {p0}, Ljava/lang/Throwable;->getMessage()Ljava/lang/String;

    .line 51
    .line 52
    .line 53
    move-result-object p0

    .line 54
    const-string v0, "bindService"

    .line 55
    .line 56
    invoke-virtual {p0, v0}, Ljava/lang/String;->contains(Ljava/lang/CharSequence;)Z

    .line 57
    .line 58
    .line 59
    move-result p0

    .line 60
    if-nez p0, :cond_3

    .line 61
    .line 62
    :cond_2
    const/4 v1, 0x0

    .line 63
    :cond_3
    return v1
.end method

.method private final k(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    iget-boolean v0, p0, Losk;->e:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    sget-object p1, Losb;->a:Losb;

    .line 6
    .line 7
    invoke-virtual {p0, p1}, Losk;->h(Losb;)V

    .line 8
    .line 9
    .line 10
    invoke-static {p2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object p0

    .line 14
    check-cast p0, Lycb;

    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    invoke-static {p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Supplier;)Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object p1

    .line 21
    check-cast p1, Lycb;

    .line 22
    .line 23
    invoke-static {p1}, Lybv;->v(Lycb;)Lybv;

    .line 24
    .line 25
    .line 26
    move-result-object p1

    .line 27
    new-instance v0, Losj;

    .line 28
    .line 29
    invoke-direct {v0, p0, p3, p2}, Losj;-><init>(Losk;Ljava/lang/String;Ljava/util/function/Supplier;)V

    .line 30
    .line 31
    .line 32
    iget-object v1, p0, Losk;->d:Ljava/util/concurrent/Executor;

    .line 33
    .line 34
    invoke-virtual {p1, v0, v1}, Lybv;->x(Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    new-instance v0, Lose;

    .line 39
    .line 40
    invoke-direct {v0, p0, p3, p2}, Lose;-><init>(Losk;Ljava/lang/String;Ljava/util/function/Supplier;)V

    .line 41
    .line 42
    .line 43
    const-class p0, Ljava/lang/Throwable;

    .line 44
    .line 45
    invoke-virtual {p1, p0, v0, v1}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 46
    .line 47
    .line 48
    move-result-object p0

    .line 49
    :goto_0
    return-object p0
.end method


# virtual methods
.method public final a()Lovr;
    .locals 0

    .line 1
    iget-boolean p0, p0, Losk;->e:Z

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object p0, Lovr;->d:Lovr;

    .line 6
    .line 7
    goto :goto_0

    .line 8
    :cond_0
    sget-object p0, Lovr;->e:Lovr;

    .line 9
    .line 10
    :goto_0
    return-object p0
.end method

.method public final b(Landroid/content/Context;)Lycb;
    .locals 3

    .line 1
    iget-boolean v0, p0, Losk;->e:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Losk;->c:Lotg;

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lotg;->b(Landroid/content/Context;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object v0, p0, Losk;->b:Lotg;

    .line 13
    .line 14
    invoke-interface {v0, p1}, Lotg;->b(Landroid/content/Context;)Lycb;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    invoke-static {v0}, Lybv;->v(Lycb;)Lybv;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Llbd;

    .line 23
    .line 24
    const/4 v2, 0x4

    .line 25
    invoke-direct {v1, p0, p1, v2}, Llbd;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Losk;->d:Ljava/util/concurrent/Executor;

    .line 29
    .line 30
    const-class p1, Ljava/lang/Throwable;

    .line 31
    .line 32
    invoke-virtual {v0, p1, v1, p0}, Lybv;->u(Ljava/lang/Class;Lyah;Ljava/util/concurrent/Executor;)Lybv;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    :goto_0
    return-object p0
.end method

.method public final c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;
    .locals 7

    .line 1
    new-instance v0, Losg;

    .line 2
    .line 3
    const/4 v6, 0x1

    .line 4
    move-object v1, p0

    .line 5
    move-object v2, p1

    .line 6
    move-object v3, p2

    .line 7
    move-object v4, p3

    .line 8
    move-object v5, p4

    .line 9
    invoke-direct/range {v0 .. v6}, Losg;-><init>(Losk;Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;I)V

    .line 10
    .line 11
    .line 12
    move-object p0, v0

    .line 13
    new-instance v0, Losg;

    .line 14
    .line 15
    const/4 v6, 0x0

    .line 16
    invoke-direct/range {v0 .. v6}, Losg;-><init>(Losk;Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;I)V

    .line 17
    .line 18
    .line 19
    const-string p1, "generateResponse"

    .line 20
    .line 21
    invoke-direct {v1, p0, v0, p1}, Losk;->k(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/lang/String;)Lycb;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    return-object p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Losk;->b:Lotg;

    .line 2
    .line 3
    invoke-static {v0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Losk;->c:Lotg;

    .line 7
    .line 8
    invoke-static {p0}, Lnia;->a(Ljava/lang/AutoCloseable;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final d(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;)Lycb;
    .locals 8

    .line 1
    if-nez p5, :cond_0

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2, p3, p4}, Losk;->c(Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;)Lycb;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    new-instance v0, Losh;

    .line 9
    .line 10
    const/4 v7, 0x0

    .line 11
    move-object v1, p0

    .line 12
    move-object v2, p1

    .line 13
    move-object v3, p2

    .line 14
    move-object v4, p3

    .line 15
    move-object v5, p4

    .line 16
    move-object v6, p5

    .line 17
    invoke-direct/range {v0 .. v7}, Losh;-><init>(Losk;Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;I)V

    .line 18
    .line 19
    .line 20
    move-object p0, v0

    .line 21
    new-instance v0, Losh;

    .line 22
    .line 23
    const/4 v7, 0x2

    .line 24
    invoke-direct/range {v0 .. v7}, Losh;-><init>(Losk;Landroid/content/Context;Lwyx;Landroid/view/inputmethod/EditorInfo;Lotd;Lote;I)V

    .line 25
    .line 26
    .line 27
    const-string p1, "generateResponse"

    .line 28
    .line 29
    invoke-direct {v1, p0, v0, p1}, Losk;->k(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/lang/String;)Lycb;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    :goto_0
    return-object p0
.end method

.method public final e(Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;)Lycb;
    .locals 12

    .line 1
    new-instance v0, Losf;

    .line 2
    .line 3
    const/4 v10, 0x2

    .line 4
    move-object v1, p0

    .line 5
    move-object v2, p1

    .line 6
    move-object v3, p2

    .line 7
    move-object v4, p3

    .line 8
    move-object/from16 v5, p4

    .line 9
    .line 10
    move-object/from16 v6, p5

    .line 11
    .line 12
    move-object/from16 v7, p6

    .line 13
    .line 14
    move-object/from16 v8, p7

    .line 15
    .line 16
    move-object/from16 v9, p8

    .line 17
    .line 18
    invoke-direct/range {v0 .. v10}, Losf;-><init>(Losk;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;I)V

    .line 19
    .line 20
    .line 21
    move-object v11, v0

    .line 22
    new-instance v0, Losf;

    .line 23
    .line 24
    const/4 v10, 0x3

    .line 25
    invoke-direct/range {v0 .. v10}, Losf;-><init>(Losk;Landroid/content/Context;Ljava/lang/String;Ljava/lang/String;Landroid/view/inputmethod/EditorInfo;Lskw;Lyxf;Lrmc;Lote;I)V

    .line 26
    .line 27
    .line 28
    const-string p1, "proofread"

    .line 29
    .line 30
    invoke-direct {p0, v11, v0, p1}, Losk;->k(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/lang/String;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method

.method public final f(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;)Lycb;
    .locals 11

    .line 1
    new-instance v0, Losi;

    .line 2
    .line 3
    const/4 v9, 0x1

    .line 4
    move-object v1, p0

    .line 5
    move-object v2, p1

    .line 6
    move-object v3, p2

    .line 7
    move-object v4, p3

    .line 8
    move-object v5, p4

    .line 9
    move-object/from16 v6, p5

    .line 10
    .line 11
    move-object/from16 v7, p6

    .line 12
    .line 13
    move-object/from16 v8, p7

    .line 14
    .line 15
    invoke-direct/range {v0 .. v9}, Losi;-><init>(Losk;Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;I)V

    .line 16
    .line 17
    .line 18
    move-object v10, v0

    .line 19
    new-instance v0, Losi;

    .line 20
    .line 21
    const/4 v9, 0x0

    .line 22
    invoke-direct/range {v0 .. v9}, Losi;-><init>(Losk;Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lote;I)V

    .line 23
    .line 24
    .line 25
    const-string p1, "stylization"

    .line 26
    .line 27
    invoke-direct {p0, v10, v0, p1}, Losk;->k(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/lang/String;)Lycb;

    .line 28
    .line 29
    .line 30
    move-result-object p0

    .line 31
    return-object p0
.end method

.method public final g(Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;)Lycb;
    .locals 12

    .line 1
    new-instance v0, Losf;

    .line 2
    .line 3
    const/4 v10, 0x1

    .line 4
    move-object v1, p0

    .line 5
    move-object v2, p1

    .line 6
    move-object v3, p2

    .line 7
    move-object v4, p3

    .line 8
    move-object/from16 v5, p4

    .line 9
    .line 10
    move-object/from16 v6, p5

    .line 11
    .line 12
    move-object/from16 v7, p6

    .line 13
    .line 14
    move-object/from16 v8, p7

    .line 15
    .line 16
    move-object/from16 v9, p8

    .line 17
    .line 18
    invoke-direct/range {v0 .. v10}, Losf;-><init>(Losk;Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;I)V

    .line 19
    .line 20
    .line 21
    move-object v11, v0

    .line 22
    new-instance v0, Losf;

    .line 23
    .line 24
    const/4 v10, 0x0

    .line 25
    invoke-direct/range {v0 .. v10}, Losf;-><init>(Losk;Ljava/lang/String;Lwyx;Landroid/view/inputmethod/EditorInfo;Lyxf;Landroid/content/Context;Lrmc;Lwyx;Lote;I)V

    .line 26
    .line 27
    .line 28
    const-string p1, "stylization"

    .line 29
    .line 30
    invoke-direct {p0, v11, v0, p1}, Losk;->k(Ljava/util/function/Supplier;Ljava/util/function/Supplier;Ljava/lang/String;)Lycb;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    return-object p0
.end method

.method public final h(Losb;)V
    .locals 3

    .line 1
    iget-object p0, p0, Losk;->f:Lqhw;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    sget-object v0, Loss;->c:Loss;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    new-array v1, v1, [Ljava/lang/Object;

    .line 9
    .line 10
    const/4 v2, 0x0

    .line 11
    aput-object p1, v1, v2

    .line 12
    .line 13
    invoke-interface {p0, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    return-void
.end method

.method public final j()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "Fallback Private Inference (Astrea -> AiCore)"

    .line 2
    .line 3
    return-object p0
.end method

.method public final r()V
    .locals 1

    .line 1
    iget-object v0, p0, Losk;->b:Lotg;

    .line 2
    .line 3
    invoke-interface {v0}, Lotg;->r()V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Losk;->c:Lotg;

    .line 7
    .line 8
    invoke-interface {p0}, Lotg;->r()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final s(Landroid/content/Context;)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Losk;->e:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Losk;->b:Lotg;

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lotg;->s(Landroid/content/Context;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    iget-object p0, p0, Losk;->c:Lotg;

    .line 12
    .line 13
    invoke-interface {p0, p1}, Lotg;->s(Landroid/content/Context;)V

    .line 14
    .line 15
    .line 16
    :goto_0
    return-void
.end method

.method public final v()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Losk;->e:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Losk;->b:Lotg;

    .line 6
    .line 7
    invoke-interface {p0}, Lotg;->v()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    iget-object p0, p0, Losk;->c:Lotg;

    .line 13
    .line 14
    invoke-interface {p0}, Lotg;->v()Z

    .line 15
    .line 16
    .line 17
    move-result p0

    .line 18
    :goto_0
    return p0
.end method
