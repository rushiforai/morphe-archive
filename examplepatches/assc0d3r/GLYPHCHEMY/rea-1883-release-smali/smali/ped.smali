.class public final Lped;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpdu;
.implements Lobz;


# static fields
.field protected static final b:Locc;

.field static final c:Lomh;

.field public static final synthetic f:I

.field private static final g:Lxhg;


# instance fields
.field public final d:Ljava/util/ArrayList;

.field public e:Lqge;

.field private final h:Lpec;

.field private final i:Ljava/util/Map;

.field private final j:Ljava/util/List;

.field private final k:Ljava/util/Map;

.field private l:Lpea;

.field private m:Landroid/view/inputmethod/EditorInfo;

.field private n:Z

.field private o:Z

.field private final p:Lazo;

.field private final q:Lazo;

.field private r:Lj$/time/Instant;

.field private s:Ljava/lang/String;

.field private t:Lqgf;

.field private u:Lqgf;

.field private final v:Lqpl;

.field private w:Landroid/view/inputmethod/EditorInfo;

.field private final x:Lrig;


# direct methods
.method static constructor <clinit>()V
    .locals 3

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/inputbundle/InputBundleManager"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lped;->g:Lxhg;

    .line 8
    .line 9
    new-instance v0, Locc;

    .line 10
    .line 11
    const-string v1, "InputBundleManager"

    .line 12
    .line 13
    invoke-direct {v0, v1}, Locc;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    sput-object v0, Lped;->b:Locc;

    .line 17
    .line 18
    const-string v0, "time_to_restore_keyboard_when_screen_rotating"

    .line 19
    .line 20
    const-wide/16 v1, 0x0

    .line 21
    .line 22
    invoke-static {v0, v1, v2}, Lomk;->c(Ljava/lang/String;J)Lomh;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    sput-object v0, Lped;->c:Lomh;

    .line 27
    .line 28
    return-void
.end method

.method public constructor <init>(Lpec;Lrig;)V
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
    iput-object v0, p0, Lped;->d:Ljava/util/ArrayList;

    .line 10
    .line 11
    new-instance v0, Lazo;

    .line 12
    .line 13
    invoke-direct {v0}, Lazo;-><init>()V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Lped;->i:Ljava/util/Map;

    .line 17
    .line 18
    new-instance v0, Ljava/util/ArrayList;

    .line 19
    .line 20
    invoke-direct {v0}, Ljava/util/ArrayList;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v0, p0, Lped;->j:Ljava/util/List;

    .line 24
    .line 25
    new-instance v0, Lazo;

    .line 26
    .line 27
    invoke-direct {v0}, Lazo;-><init>()V

    .line 28
    .line 29
    .line 30
    iput-object v0, p0, Lped;->k:Ljava/util/Map;

    .line 31
    .line 32
    sget-object v0, Lqge;->b:Lqge;

    .line 33
    .line 34
    iput-object v0, p0, Lped;->e:Lqge;

    .line 35
    .line 36
    new-instance v0, Lazo;

    .line 37
    .line 38
    invoke-direct {v0}, Lazo;-><init>()V

    .line 39
    .line 40
    .line 41
    iput-object v0, p0, Lped;->p:Lazo;

    .line 42
    .line 43
    new-instance v0, Lazo;

    .line 44
    .line 45
    invoke-direct {v0}, Lazo;-><init>()V

    .line 46
    .line 47
    .line 48
    iput-object v0, p0, Lped;->q:Lazo;

    .line 49
    .line 50
    new-instance v0, Lizi;

    .line 51
    .line 52
    const/4 v1, 0x3

    .line 53
    invoke-direct {v0, p0, v1}, Lizi;-><init>(Ljava/lang/Object;I)V

    .line 54
    .line 55
    .line 56
    iput-object v0, p0, Lped;->v:Lqpl;

    .line 57
    .line 58
    iput-object p1, p0, Lped;->h:Lpec;

    .line 59
    .line 60
    iput-object p2, p0, Lped;->x:Lrig;

    .line 61
    .line 62
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 63
    .line 64
    .line 65
    move-result-object p1

    .line 66
    const-class p2, Lrjo;

    .line 67
    .line 68
    sget-object v1, Lnqi;->a:Lnqi;

    .line 69
    .line 70
    invoke-virtual {p1, v0, p2, v1}, Lqpm;->a(Lqpl;Ljava/lang/Class;Ljava/util/concurrent/Executor;)Lqph;

    .line 71
    .line 72
    .line 73
    sget-object p1, Lobw;->b:Lobw;

    .line 74
    .line 75
    invoke-virtual {p1, p0}, Lobw;->a(Lobz;)V

    .line 76
    .line 77
    .line 78
    return-void
.end method

.method private static u(Ljava/util/Map;Z)Ljava/lang/String;
    .locals 3

    .line 1
    if-eqz p1, :cond_2

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/Map;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-nez p1, :cond_2

    .line 8
    .line 9
    new-instance p1, Ljava/lang/StringBuilder;

    .line 10
    .line 11
    const-string v0, "{"

    .line 12
    .line 13
    invoke-direct {p1, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 14
    .line 15
    .line 16
    invoke-interface {p0}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-interface {p0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    const/4 v0, 0x1

    .line 25
    move v1, v0

    .line 26
    :goto_0
    invoke-interface {p0}, Ljava/util/Iterator;->hasNext()Z

    .line 27
    .line 28
    .line 29
    move-result v2

    .line 30
    if-eqz v2, :cond_1

    .line 31
    .line 32
    invoke-interface {p0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v2

    .line 36
    check-cast v2, Ljava/util/Map$Entry;

    .line 37
    .line 38
    if-nez v1, :cond_0

    .line 39
    .line 40
    const-string v1, ", "

    .line 41
    .line 42
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 43
    .line 44
    .line 45
    :cond_0
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 46
    .line 47
    .line 48
    move-result-object v1

    .line 49
    check-cast v1, Ljava/lang/String;

    .line 50
    .line 51
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 52
    .line 53
    .line 54
    const/16 v1, 0x3d

    .line 55
    .line 56
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 57
    .line 58
    .line 59
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object v1

    .line 63
    check-cast v1, Lqgf;

    .line 64
    .line 65
    invoke-static {v1, v0}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object v1

    .line 69
    invoke-virtual {p1, v1}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 70
    .line 71
    .line 72
    const/4 v1, 0x0

    .line 73
    goto :goto_0

    .line 74
    :cond_1
    const/16 p0, 0x7d

    .line 75
    .line 76
    invoke-virtual {p1, p0}, Ljava/lang/StringBuilder;->append(C)Ljava/lang/StringBuilder;

    .line 77
    .line 78
    .line 79
    invoke-virtual {p1}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 80
    .line 81
    .line 82
    move-result-object p0

    .line 83
    goto :goto_1

    .line 84
    :cond_2
    invoke-virtual {p0}, Ljava/lang/Object;->toString()Ljava/lang/String;

    .line 85
    .line 86
    .line 87
    move-result-object p0

    .line 88
    :goto_1
    return-object p0
.end method

.method private final v(Lpea;Lqgf;)V
    .locals 1

    .line 1
    iget-object p0, p0, Lped;->h:Lpec;

    .line 2
    .line 3
    invoke-interface {p0}, Lpec;->eg()V

    .line 4
    .line 5
    .line 6
    const-string p0, "InputBundle.activate"

    .line 7
    .line 8
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    :try_start_0
    iput-object p0, p1, Lpea;->x:Lqgf;

    .line 13
    .line 14
    iget-object v0, p2, Lqgf;->a:Lqge;

    .line 15
    .line 16
    invoke-virtual {p1, v0}, Lpea;->r(Lqge;)V

    .line 17
    .line 18
    .line 19
    iget-object v0, p1, Lpea;->x:Lqgf;

    .line 20
    .line 21
    if-eqz v0, :cond_0

    .line 22
    .line 23
    iput-object p0, p1, Lpea;->x:Lqgf;

    .line 24
    .line 25
    move-object p2, v0

    .line 26
    :cond_0
    invoke-virtual {p1, p2}, Lpea;->s(Lqgf;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 27
    .line 28
    .line 29
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 30
    .line 31
    .line 32
    return-void

    .line 33
    :catchall_0
    move-exception p0

    .line 34
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    throw p0
.end method

.method private final w()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lped;->u:Lqgf;

    .line 3
    .line 4
    return-void
.end method

.method private final x()V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lped;->r:Lj$/time/Instant;

    .line 3
    .line 4
    iput-object v0, p0, Lped;->s:Ljava/lang/String;

    .line 5
    .line 6
    iput-object v0, p0, Lped;->t:Lqgf;

    .line 7
    .line 8
    return-void
.end method

.method private final y(Lpea;)V
    .locals 2

    .line 1
    const-string v0, "InputBundleManager.switchToInputBundle"

    .line 2
    .line 3
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    :try_start_0
    iget-object v0, p0, Lped;->l:Lpea;

    .line 7
    .line 8
    if-eq p1, v0, :cond_0

    .line 9
    .line 10
    invoke-virtual {p1}, Lpea;->p()Ljava/lang/String;

    .line 11
    .line 12
    .line 13
    invoke-virtual {p0}, Lped;->t()V

    .line 14
    .line 15
    .line 16
    iput-object p1, p0, Lped;->l:Lpea;

    .line 17
    .line 18
    if-eqz p1, :cond_0

    .line 19
    .line 20
    iget-boolean v0, p0, Lped;->n:Z

    .line 21
    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    new-instance v0, Lqgf;

    .line 25
    .line 26
    iget-object v1, p0, Lped;->e:Lqge;

    .line 27
    .line 28
    invoke-direct {v0, v1}, Lqgf;-><init>(Lqge;)V

    .line 29
    .line 30
    .line 31
    invoke-direct {p0, p1, v0}, Lped;->v(Lpea;Lqgf;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 32
    .line 33
    .line 34
    :cond_0
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 35
    .line 36
    .line 37
    return-void

    .line 38
    :catchall_0
    move-exception p0

    .line 39
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 40
    .line 41
    .line 42
    throw p0
.end method

.method private final z(Lqge;)Z
    .locals 2

    .line 1
    iget-object v0, p0, Lped;->e:Lqge;

    .line 2
    .line 3
    sget-object v1, Lqge;->b:Lqge;

    .line 4
    .line 5
    if-ne v0, v1, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lped;->l:Lpea;

    .line 8
    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lpea;->O(Lqge;)Z

    .line 12
    .line 13
    .line 14
    move-result p0

    .line 15
    if-eqz p0, :cond_0

    .line 16
    .line 17
    const/4 p0, 0x1

    .line 18
    goto :goto_0

    .line 19
    :cond_0
    const/4 p0, 0x0

    .line 20
    :goto_0
    return p0
.end method


# virtual methods
.method public final a()Lpea;
    .locals 0

    .line 1
    iget-object p0, p0, Lped;->l:Lpea;

    .line 2
    .line 3
    return-object p0
.end method

.method public final b(Lpea;)V
    .locals 2

    .line 1
    new-instance v0, Lipx;

    .line 2
    .line 3
    const/16 v1, 0xd

    .line 4
    .line 5
    invoke-direct {v0, p0, v1}, Lipx;-><init>(Ljava/lang/Object;I)V

    .line 6
    .line 7
    .line 8
    iput-object v0, p1, Lpea;->v:Ljava/util/function/Supplier;

    .line 9
    .line 10
    iget-object p0, p0, Lped;->d:Ljava/util/ArrayList;

    .line 11
    .line 12
    invoke-virtual {p0, p1}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final c(Z)V
    .locals 7

    .line 1
    const/4 v0, 0x0

    .line 2
    if-eqz p1, :cond_1

    .line 3
    .line 4
    iget-object p1, p0, Lped;->d:Ljava/util/ArrayList;

    .line 5
    .line 6
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 7
    .line 8
    .line 9
    move-result v1

    .line 10
    move v2, v0

    .line 11
    :goto_0
    if-ge v2, v1, :cond_2

    .line 12
    .line 13
    invoke-interface {p1, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object v3

    .line 17
    check-cast v3, Lpea;

    .line 18
    .line 19
    invoke-virtual {v3}, Lpea;->m()Lqgf;

    .line 20
    .line 21
    .line 22
    move-result-object v4

    .line 23
    if-eqz v4, :cond_0

    .line 24
    .line 25
    iget-object v5, p0, Lped;->p:Lazo;

    .line 26
    .line 27
    invoke-virtual {v3}, Lpea;->p()Ljava/lang/String;

    .line 28
    .line 29
    .line 30
    move-result-object v6

    .line 31
    invoke-virtual {v5, v6, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    iget-object v4, v3, Lpea;->w:Lqgf;

    .line 35
    .line 36
    if-eqz v4, :cond_0

    .line 37
    .line 38
    iget-object v5, p0, Lped;->q:Lazo;

    .line 39
    .line 40
    invoke-virtual {v3}, Lpea;->p()Ljava/lang/String;

    .line 41
    .line 42
    .line 43
    move-result-object v3

    .line 44
    invoke-virtual {v5, v3, v4}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 45
    .line 46
    .line 47
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    iget-object p1, p0, Lped;->p:Lazo;

    .line 51
    .line 52
    invoke-virtual {p1}, Lbar;->clear()V

    .line 53
    .line 54
    .line 55
    iget-object p1, p0, Lped;->q:Lazo;

    .line 56
    .line 57
    invoke-virtual {p1}, Lbar;->clear()V

    .line 58
    .line 59
    .line 60
    :cond_2
    invoke-virtual {p0}, Lped;->t()V

    .line 61
    .line 62
    .line 63
    iput-boolean v0, p0, Lped;->n:Z

    .line 64
    .line 65
    iget-object p1, p0, Lped;->d:Ljava/util/ArrayList;

    .line 66
    .line 67
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 68
    .line 69
    .line 70
    move-result v1

    .line 71
    :goto_1
    if-ge v0, v1, :cond_3

    .line 72
    .line 73
    invoke-interface {p1, v0}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 74
    .line 75
    .line 76
    move-result-object v2

    .line 77
    check-cast v2, Lpea;

    .line 78
    .line 79
    invoke-static {v2}, Lpjh;->cn(Lqlj;)V

    .line 80
    .line 81
    .line 82
    add-int/lit8 v0, v0, 0x1

    .line 83
    .line 84
    goto :goto_1

    .line 85
    :cond_3
    invoke-virtual {p1}, Ljava/util/ArrayList;->clear()V

    .line 86
    .line 87
    .line 88
    iget-object p1, p0, Lped;->k:Ljava/util/Map;

    .line 89
    .line 90
    invoke-interface {p1}, Ljava/util/Map;->clear()V

    .line 91
    .line 92
    .line 93
    iget-object p1, p0, Lped;->i:Ljava/util/Map;

    .line 94
    .line 95
    invoke-interface {p1}, Ljava/util/Map;->clear()V

    .line 96
    .line 97
    .line 98
    iget-object p1, p0, Lped;->j:Ljava/util/List;

    .line 99
    .line 100
    invoke-interface {p1}, Ljava/util/List;->clear()V

    .line 101
    .line 102
    .line 103
    const/4 p1, 0x0

    .line 104
    iput-object p1, p0, Lped;->l:Lpea;

    .line 105
    .line 106
    return-void
.end method

.method public final d()V
    .locals 3

    .line 1
    iget-object v0, p0, Lped;->v:Lqpl;

    .line 2
    .line 3
    const-class v1, Lrjo;

    .line 4
    .line 5
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 6
    .line 7
    .line 8
    move-result-object v2

    .line 9
    invoke-virtual {v2, v0, v1}, Lqpm;->g(Lqpl;Ljava/lang/Class;)V

    .line 10
    .line 11
    .line 12
    sget-object v0, Lobw;->b:Lobw;

    .line 13
    .line 14
    invoke-virtual {v0, p0}, Lobw;->c(Lobz;)V

    .line 15
    .line 16
    .line 17
    return-void
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 7

    .line 1
    iget-object v0, p0, Lped;->k:Ljava/util/Map;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lbar;

    .line 5
    .line 6
    iget v1, v1, Lbar;->d:I

    .line 7
    .line 8
    new-instance v2, Ljava/lang/StringBuilder;

    .line 9
    .line 10
    const-string v3, "enabledInputBundles size: "

    .line 11
    .line 12
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 13
    .line 14
    .line 15
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 16
    .line 17
    .line 18
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    move-result-object v1

    .line 22
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 23
    .line 24
    .line 25
    iget-object v1, p0, Lped;->i:Ljava/util/Map;

    .line 26
    .line 27
    move-object v2, v1

    .line 28
    check-cast v2, Lbar;

    .line 29
    .line 30
    iget v2, v2, Lbar;->d:I

    .line 31
    .line 32
    new-instance v3, Ljava/lang/StringBuilder;

    .line 33
    .line 34
    const-string v4, "enabledInputBundlesByLanguage size: "

    .line 35
    .line 36
    invoke-direct {v3, v4}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 37
    .line 38
    .line 39
    invoke-virtual {v3, v2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 40
    .line 41
    .line 42
    invoke-virtual {v3}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 43
    .line 44
    .line 45
    move-result-object v2

    .line 46
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 47
    .line 48
    .line 49
    invoke-interface {v1}, Ljava/util/Map;->entrySet()Ljava/util/Set;

    .line 50
    .line 51
    .line 52
    move-result-object v1

    .line 53
    invoke-interface {v1}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 54
    .line 55
    .line 56
    move-result-object v1

    .line 57
    :goto_0
    invoke-interface {v1}, Ljava/util/Iterator;->hasNext()Z

    .line 58
    .line 59
    .line 60
    move-result v2

    .line 61
    if-eqz v2, :cond_1

    .line 62
    .line 63
    invoke-interface {v1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 64
    .line 65
    .line 66
    move-result-object v2

    .line 67
    check-cast v2, Ljava/util/Map$Entry;

    .line 68
    .line 69
    invoke-interface {v2}, Ljava/util/Map$Entry;->getKey()Ljava/lang/Object;

    .line 70
    .line 71
    .line 72
    move-result-object v3

    .line 73
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 74
    .line 75
    .line 76
    move-result-object v3

    .line 77
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 78
    .line 79
    .line 80
    move-result-object v4

    .line 81
    check-cast v4, Ljava/util/List;

    .line 82
    .line 83
    invoke-interface {v4}, Ljava/util/List;->size()I

    .line 84
    .line 85
    .line 86
    move-result v4

    .line 87
    new-instance v5, Ljava/lang/StringBuilder;

    .line 88
    .line 89
    const-string v6, "  language: "

    .line 90
    .line 91
    invoke-direct {v5, v6}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 92
    .line 93
    .line 94
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 95
    .line 96
    .line 97
    const-string v3, ", count: "

    .line 98
    .line 99
    invoke-virtual {v5, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 100
    .line 101
    .line 102
    invoke-virtual {v5, v4}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 103
    .line 104
    .line 105
    invoke-virtual {v5}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 106
    .line 107
    .line 108
    move-result-object v3

    .line 109
    invoke-interface {p1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 110
    .line 111
    .line 112
    invoke-interface {v2}, Ljava/util/Map$Entry;->getValue()Ljava/lang/Object;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    check-cast v2, Ljava/util/List;

    .line 117
    .line 118
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 119
    .line 120
    .line 121
    move-result-object v2

    .line 122
    :goto_1
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 123
    .line 124
    .line 125
    move-result v3

    .line 126
    if-eqz v3, :cond_0

    .line 127
    .line 128
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 129
    .line 130
    .line 131
    move-result-object v3

    .line 132
    check-cast v3, Lpea;

    .line 133
    .line 134
    invoke-virtual {v3}, Lpea;->p()Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object v3

    .line 138
    invoke-static {v3}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 139
    .line 140
    .line 141
    move-result-object v3

    .line 142
    const-string v4, "    bundle: "

    .line 143
    .line 144
    invoke-virtual {v4, v3}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 145
    .line 146
    .line 147
    move-result-object v3

    .line 148
    invoke-interface {p1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 149
    .line 150
    .line 151
    goto :goto_1

    .line 152
    :cond_0
    goto :goto_0

    .line 153
    :cond_1
    iget-object v1, p0, Lped;->p:Lazo;

    .line 154
    .line 155
    invoke-static {v1, p2}, Lped;->u(Ljava/util/Map;Z)Ljava/lang/String;

    .line 156
    .line 157
    .line 158
    move-result-object v1

    .line 159
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 160
    .line 161
    .line 162
    move-result-object v1

    .line 163
    const-string v2, "keyboardTypeBackupMap: "

    .line 164
    .line 165
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 166
    .line 167
    .line 168
    move-result-object v1

    .line 169
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 170
    .line 171
    .line 172
    iget-object v1, p0, Lped;->q:Lazo;

    .line 173
    .line 174
    invoke-static {v1, p2}, Lped;->u(Ljava/util/Map;Z)Ljava/lang/String;

    .line 175
    .line 176
    .line 177
    move-result-object v1

    .line 178
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 179
    .line 180
    .line 181
    move-result-object v1

    .line 182
    const-string v2, "topLevelKeyboardTypeBackupMap: "

    .line 183
    .line 184
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 185
    .line 186
    .line 187
    move-result-object v1

    .line 188
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 189
    .line 190
    .line 191
    iget-object v1, p0, Lped;->r:Lj$/time/Instant;

    .line 192
    .line 193
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 194
    .line 195
    .line 196
    move-result-object v1

    .line 197
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 198
    .line 199
    .line 200
    move-result-object v1

    .line 201
    const-string v2, "timeStampOfScreenOrientation: "

    .line 202
    .line 203
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 208
    .line 209
    .line 210
    iget-object v1, p0, Lped;->s:Ljava/lang/String;

    .line 211
    .line 212
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 213
    .line 214
    .line 215
    move-result-object v1

    .line 216
    const-string v2, "screenRotatingInputBundleId: "

    .line 217
    .line 218
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 219
    .line 220
    .line 221
    move-result-object v1

    .line 222
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 223
    .line 224
    .line 225
    iget-object v1, p0, Lped;->t:Lqgf;

    .line 226
    .line 227
    invoke-static {v1, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 228
    .line 229
    .line 230
    move-result-object v1

    .line 231
    const-string v2, "screenRotatingKeyboardType: "

    .line 232
    .line 233
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 234
    .line 235
    .line 236
    move-result-object v1

    .line 237
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 238
    .line 239
    .line 240
    iget-object v1, p0, Lped;->j:Ljava/util/List;

    .line 241
    .line 242
    invoke-interface {v1}, Ljava/util/List;->size()I

    .line 243
    .line 244
    .line 245
    move-result v1

    .line 246
    new-instance v2, Ljava/lang/StringBuilder;

    .line 247
    .line 248
    const-string v3, "enabledPrimeLanguages size: "

    .line 249
    .line 250
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 251
    .line 252
    .line 253
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 254
    .line 255
    .line 256
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 257
    .line 258
    .line 259
    move-result-object v1

    .line 260
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 261
    .line 262
    .line 263
    iget-boolean v1, p0, Lped;->n:Z

    .line 264
    .line 265
    new-instance v2, Ljava/lang/StringBuilder;

    .line 266
    .line 267
    const-string v3, "inputStarted: "

    .line 268
    .line 269
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 270
    .line 271
    .line 272
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 273
    .line 274
    .line 275
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 276
    .line 277
    .line 278
    move-result-object v1

    .line 279
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 280
    .line 281
    .line 282
    iget-boolean v1, p0, Lped;->o:Z

    .line 283
    .line 284
    new-instance v2, Ljava/lang/StringBuilder;

    .line 285
    .line 286
    const-string v3, "shouldResetKeyboardType: "

    .line 287
    .line 288
    invoke-direct {v2, v3}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 289
    .line 290
    .line 291
    invoke-virtual {v2, v1}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 292
    .line 293
    .line 294
    invoke-virtual {v2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 295
    .line 296
    .line 297
    move-result-object v1

    .line 298
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 299
    .line 300
    .line 301
    iget-object v1, p0, Lped;->e:Lqge;

    .line 302
    .line 303
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 304
    .line 305
    .line 306
    move-result-object v1

    .line 307
    invoke-static {v1}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 308
    .line 309
    .line 310
    move-result-object v1

    .line 311
    const-string v2, "initialKeyboardType: "

    .line 312
    .line 313
    invoke-virtual {v2, v1}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 314
    .line 315
    .line 316
    move-result-object v1

    .line 317
    invoke-interface {p1, v1}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 318
    .line 319
    .line 320
    iget-object v1, p0, Lped;->l:Lpea;

    .line 321
    .line 322
    if-eqz v1, :cond_2

    .line 323
    .line 324
    invoke-virtual {v1}, Lpea;->p()Ljava/lang/String;

    .line 325
    .line 326
    .line 327
    move-result-object v2

    .line 328
    goto :goto_2

    .line 329
    :cond_2
    const-string v2, "null"

    .line 330
    .line 331
    :goto_2
    const-string v3, "currentInputBundle id: "

    .line 332
    .line 333
    invoke-static {v2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 334
    .line 335
    .line 336
    move-result-object v2

    .line 337
    invoke-virtual {v3, v2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 338
    .line 339
    .line 340
    move-result-object v2

    .line 341
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 342
    .line 343
    .line 344
    if-eqz v1, :cond_3

    .line 345
    .line 346
    const-string v2, "currentInputBundle details:"

    .line 347
    .line 348
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 349
    .line 350
    .line 351
    new-instance v2, Loca;

    .line 352
    .line 353
    invoke-direct {v2, p1}, Loca;-><init>(Landroid/util/Printer;)V

    .line 354
    .line 355
    .line 356
    invoke-virtual {v1, v2, p2}, Lpea;->dump(Landroid/util/Printer;Z)V

    .line 357
    .line 358
    .line 359
    :cond_3
    invoke-interface {v0}, Ljava/util/Map;->values()Ljava/util/Collection;

    .line 360
    .line 361
    .line 362
    move-result-object v0

    .line 363
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 364
    .line 365
    .line 366
    move-result-object v0

    .line 367
    :goto_3
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 368
    .line 369
    .line 370
    move-result v2

    .line 371
    if-eqz v2, :cond_6

    .line 372
    .line 373
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 374
    .line 375
    .line 376
    move-result-object v2

    .line 377
    check-cast v2, Lpea;

    .line 378
    .line 379
    invoke-static {v2, v1}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 380
    .line 381
    .line 382
    move-result v3

    .line 383
    if-nez v3, :cond_5

    .line 384
    .line 385
    iget-object v3, v2, Lpea;->s:Lpdy;

    .line 386
    .line 387
    sget-object v4, Lpdy;->a:Lpdy;

    .line 388
    .line 389
    if-ne v3, v4, :cond_4

    .line 390
    .line 391
    iget-object v3, v2, Lpea;->k:Lpep;

    .line 392
    .line 393
    iget-object v3, v3, Lpep;->c:Lpeo;

    .line 394
    .line 395
    iget-object v4, v3, Lpeo;->b:Lbar;

    .line 396
    .line 397
    invoke-virtual {v4}, Lbar;->isEmpty()Z

    .line 398
    .line 399
    .line 400
    move-result v4

    .line 401
    if-eqz v4, :cond_4

    .line 402
    .line 403
    iget-object v3, v3, Lpeo;->c:Lbar;

    .line 404
    .line 405
    invoke-virtual {v3}, Lbar;->isEmpty()Z

    .line 406
    .line 407
    .line 408
    move-result v3

    .line 409
    if-eqz v3, :cond_4

    .line 410
    .line 411
    sget-object v3, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 412
    .line 413
    invoke-virtual {v2}, Lpea;->p()Ljava/lang/String;

    .line 414
    .line 415
    .line 416
    move-result-object v4

    .line 417
    const/4 v5, 0x2

    .line 418
    new-array v5, v5, [Ljava/lang/Object;

    .line 419
    .line 420
    const/4 v6, 0x0

    .line 421
    aput-object v4, v5, v6

    .line 422
    .line 423
    iget-object v2, v2, Lpea;->s:Lpdy;

    .line 424
    .line 425
    const/4 v4, 0x1

    .line 426
    aput-object v2, v5, v4

    .line 427
    .line 428
    const-string v2, "inactiveInputBundle [%s]: imeStatus=%s, cachedKeyboards=0, loadingKeyboards=0"

    .line 429
    .line 430
    invoke-static {v3, v2, v5}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 431
    .line 432
    .line 433
    move-result-object v2

    .line 434
    invoke-interface {p1, v2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 435
    .line 436
    .line 437
    goto :goto_4

    .line 438
    :cond_4
    invoke-virtual {v2}, Lpea;->p()Ljava/lang/String;

    .line 439
    .line 440
    .line 441
    move-result-object v3

    .line 442
    new-instance v4, Ljava/lang/StringBuilder;

    .line 443
    .line 444
    const-string v5, "inactiveInputBundle ["

    .line 445
    .line 446
    invoke-direct {v4, v5}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 447
    .line 448
    .line 449
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 450
    .line 451
    .line 452
    const-string v3, "] details:"

    .line 453
    .line 454
    invoke-virtual {v4, v3}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 455
    .line 456
    .line 457
    invoke-virtual {v4}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 458
    .line 459
    .line 460
    move-result-object v3

    .line 461
    invoke-interface {p1, v3}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 462
    .line 463
    .line 464
    new-instance v3, Loca;

    .line 465
    .line 466
    invoke-direct {v3, p1}, Loca;-><init>(Landroid/util/Printer;)V

    .line 467
    .line 468
    .line 469
    iget-object v4, v2, Lpea;->s:Lpdy;

    .line 470
    .line 471
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 472
    .line 473
    .line 474
    move-result-object v4

    .line 475
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 476
    .line 477
    .line 478
    move-result-object v4

    .line 479
    const-string v5, "imeStatus = "

    .line 480
    .line 481
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 482
    .line 483
    .line 484
    move-result-object v4

    .line 485
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 486
    .line 487
    .line 488
    iget v4, v2, Lpea;->y:I

    .line 489
    .line 490
    invoke-static {v4}, Lpjh;->t(I)Ljava/lang/String;

    .line 491
    .line 492
    .line 493
    move-result-object v4

    .line 494
    const-string v5, "composingStatus = "

    .line 495
    .line 496
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 497
    .line 498
    .line 499
    move-result-object v4

    .line 500
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 501
    .line 502
    .line 503
    iget-object v4, v2, Lpea;->w:Lqgf;

    .line 504
    .line 505
    invoke-static {v4, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 506
    .line 507
    .line 508
    move-result-object v4

    .line 509
    const-string v5, "savedTopLevelKeyboardTypeAndPayload = "

    .line 510
    .line 511
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 512
    .line 513
    .line 514
    move-result-object v4

    .line 515
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 516
    .line 517
    .line 518
    iget-object v4, v2, Lpea;->x:Lqgf;

    .line 519
    .line 520
    invoke-static {v4, p2}, Lqgf;->a(Lqgf;Z)Ljava/lang/String;

    .line 521
    .line 522
    .line 523
    move-result-object v4

    .line 524
    const-string v5, "toBeActivatedKeyboardTypeAndPayload = "

    .line 525
    .line 526
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 527
    .line 528
    .line 529
    move-result-object v4

    .line 530
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 531
    .line 532
    .line 533
    iget-object v4, v2, Lpea;->r:Lozy;

    .line 534
    .line 535
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 536
    .line 537
    .line 538
    move-result-object v4

    .line 539
    invoke-static {v4}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 540
    .line 541
    .line 542
    move-result-object v4

    .line 543
    const-string v5, "ime = "

    .line 544
    .line 545
    invoke-virtual {v5, v4}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 546
    .line 547
    .line 548
    move-result-object v4

    .line 549
    invoke-interface {v3, v4}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 550
    .line 551
    .line 552
    iget-object v2, v2, Lpea;->k:Lpep;

    .line 553
    .line 554
    invoke-virtual {v2, v3, p2}, Lpep;->dump(Landroid/util/Printer;Z)V

    .line 555
    .line 556
    .line 557
    :cond_5
    :goto_4
    goto/16 :goto_3

    .line 558
    .line 559
    :cond_6
    iget-object p2, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 560
    .line 561
    if-eqz p2, :cond_7

    .line 562
    .line 563
    iget-object p2, p2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 564
    .line 565
    iget-object p0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 566
    .line 567
    iget p0, p0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 568
    .line 569
    new-instance v0, Ljava/lang/StringBuilder;

    .line 570
    .line 571
    const-string v1, "currentEditorInfo packageName: "

    .line 572
    .line 573
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 574
    .line 575
    .line 576
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 577
    .line 578
    .line 579
    const-string p2, ", inputType: "

    .line 580
    .line 581
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(Ljava/lang/String;)Ljava/lang/StringBuilder;

    .line 582
    .line 583
    .line 584
    invoke-virtual {v0, p0}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 585
    .line 586
    .line 587
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 588
    .line 589
    .line 590
    move-result-object p0

    .line 591
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 592
    .line 593
    .line 594
    :cond_7
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 595
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()V
    .locals 12

    .line 1
    iget-object p0, p0, Lped;->d:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-interface {p0}, Ljava/util/List;->size()I

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    move v2, v1

    .line 9
    :goto_0
    if-ge v2, v0, :cond_2

    .line 10
    .line 11
    invoke-interface {p0, v2}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object v3

    .line 15
    check-cast v3, Lpea;

    .line 16
    .line 17
    iget-object v3, v3, Lpea;->k:Lpep;

    .line 18
    .line 19
    iget-object v3, v3, Lpep;->c:Lpeo;

    .line 20
    .line 21
    iget-object v3, v3, Lpeo;->b:Lbar;

    .line 22
    .line 23
    iget v4, v3, Lbar;->d:I

    .line 24
    .line 25
    move v5, v1

    .line 26
    :goto_1
    if-ge v5, v4, :cond_1

    .line 27
    .line 28
    invoke-virtual {v3, v5}, Lbar;->g(I)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object v6

    .line 32
    check-cast v6, Lpnv;

    .line 33
    .line 34
    if-eqz v6, :cond_0

    .line 35
    .line 36
    invoke-static {}, Lqgi;->values()[Lqgi;

    .line 37
    .line 38
    .line 39
    move-result-object v7

    .line 40
    array-length v8, v7

    .line 41
    move v9, v1

    .line 42
    :goto_2
    if-ge v9, v8, :cond_0

    .line 43
    .line 44
    aget-object v10, v7, v9

    .line 45
    .line 46
    iget-object v11, v6, Lpnv;->a:Lpnp;

    .line 47
    .line 48
    invoke-interface {v11, v10}, Lpnp;->eF(Lqgi;)V

    .line 49
    .line 50
    .line 51
    add-int/lit8 v9, v9, 0x1

    .line 52
    .line 53
    goto :goto_2

    .line 54
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 55
    .line 56
    goto :goto_1

    .line 57
    :cond_1
    add-int/lit8 v2, v2, 0x1

    .line 58
    .line 59
    goto :goto_0

    .line 60
    :cond_2
    return-void
.end method

.method public final f(Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lped;->t()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-boolean v0, p0, Lped;->n:Z

    .line 6
    .line 7
    iput-boolean p1, p0, Lped;->o:Z

    .line 8
    .line 9
    return-void
.end method

.method public final g()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lped;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    sget-object v0, Lped;->g:Lxhg;

    .line 6
    .line 7
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    check-cast v0, Lxhd;

    .line 12
    .line 13
    const/16 v1, 0x2f8

    .line 14
    .line 15
    const-string v2, "InputBundleManager.java"

    .line 16
    .line 17
    const-string v3, "com/google/android/libraries/inputmethod/inputbundle/InputBundleManager"

    .line 18
    .line 19
    const-string v4, "onLanguageVariantChanged"

    .line 20
    .line 21
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    check-cast v0, Lxhd;

    .line 26
    .line 27
    const-string v1, "language variant changed"

    .line 28
    .line 29
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 30
    .line 31
    .line 32
    iget-object v0, p0, Lped;->l:Lpea;

    .line 33
    .line 34
    if-eqz v0, :cond_0

    .line 35
    .line 36
    invoke-virtual {v0}, Lpea;->m()Lqgf;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    if-eqz v0, :cond_0

    .line 41
    .line 42
    iget-object v1, p0, Lped;->h:Lpec;

    .line 43
    .line 44
    iget-object v2, v0, Lqgf;->a:Lqge;

    .line 45
    .line 46
    invoke-interface {v1, v2}, Lpec;->dH(Lqge;)Lpns;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    if-eqz v1, :cond_0

    .line 51
    .line 52
    invoke-interface {v1, v2}, Lpns;->hi(Lqge;)Z

    .line 53
    .line 54
    .line 55
    move-result v1

    .line 56
    if-eqz v1, :cond_0

    .line 57
    .line 58
    iput-object v0, p0, Lped;->u:Lqgf;

    .line 59
    .line 60
    :cond_0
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

.method public final h()V
    .locals 5

    .line 1
    iget-boolean v0, p0, Lped;->n:Z

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    iput-object v0, p0, Lped;->r:Lj$/time/Instant;

    .line 10
    .line 11
    sget-object v0, Lped;->g:Lxhg;

    .line 12
    .line 13
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    check-cast v0, Lxhd;

    .line 18
    .line 19
    const/16 v1, 0x2e5

    .line 20
    .line 21
    const-string v2, "InputBundleManager.java"

    .line 22
    .line 23
    const-string v3, "com/google/android/libraries/inputmethod/inputbundle/InputBundleManager"

    .line 24
    .line 25
    const-string v4, "onScreenOrientationChanged"

    .line 26
    .line 27
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    check-cast v0, Lxhd;

    .line 32
    .line 33
    const-string v1, "Screen rotation started"

    .line 34
    .line 35
    invoke-interface {v0, v1}, Lxhd;->t(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-object v0, p0, Lped;->l:Lpea;

    .line 39
    .line 40
    if-eqz v0, :cond_1

    .line 41
    .line 42
    invoke-virtual {v0}, Lpea;->m()Lqgf;

    .line 43
    .line 44
    .line 45
    move-result-object v1

    .line 46
    if-eqz v1, :cond_1

    .line 47
    .line 48
    iget-object v2, p0, Lped;->h:Lpec;

    .line 49
    .line 50
    iget-object v3, v1, Lqgf;->a:Lqge;

    .line 51
    .line 52
    invoke-interface {v2, v3}, Lpec;->dH(Lqge;)Lpns;

    .line 53
    .line 54
    .line 55
    move-result-object v2

    .line 56
    if-eqz v2, :cond_0

    .line 57
    .line 58
    invoke-interface {v2, v3}, Lpns;->H(Lqge;)Z

    .line 59
    .line 60
    .line 61
    move-result v2

    .line 62
    if-eqz v2, :cond_1

    .line 63
    .line 64
    :cond_0
    invoke-virtual {v0}, Lpea;->p()Ljava/lang/String;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    iput-object v0, p0, Lped;->s:Ljava/lang/String;

    .line 69
    .line 70
    iput-object v1, p0, Lped;->t:Lqgf;

    .line 71
    .line 72
    :cond_1
    return-void
.end method

.method public final i()V
    .locals 1

    .line 1
    iget-object v0, p0, Lped;->l:Lpea;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    iget-boolean p0, p0, Lped;->n:Z

    .line 6
    .line 7
    if-eqz p0, :cond_1

    .line 8
    .line 9
    const-string p0, "InputBundle.reactivateIme"

    .line 10
    .line 11
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :try_start_0
    invoke-virtual {v0}, Lpea;->w()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lpea;->i()Lqge;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    if-eqz p0, :cond_0

    .line 22
    .line 23
    invoke-virtual {v0}, Lpea;->i()Lqge;

    .line 24
    .line 25
    .line 26
    move-result-object p0

    .line 27
    goto :goto_0

    .line 28
    :cond_0
    invoke-virtual {v0}, Lpea;->j()Lqge;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    :goto_0
    invoke-virtual {v0, p0}, Lpea;->r(Lqge;)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 33
    .line 34
    .line 35
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 36
    .line 37
    .line 38
    goto :goto_1

    .line 39
    :catchall_0
    move-exception p0

    .line 40
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 41
    .line 42
    .line 43
    throw p0

    .line 44
    :cond_1
    :goto_1
    return-void
.end method

.method public final j(Ljava/lang/Runnable;)V
    .locals 6

    .line 1
    sget-object v0, Lped;->g:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const-string v2, "com/google/android/libraries/inputmethod/inputbundle/InputBundleManager"

    .line 10
    .line 11
    const-string v3, "reactivateKeyboard"

    .line 12
    .line 13
    const/16 v4, 0x2bf

    .line 14
    .line 15
    const-string v5, "InputBundleManager.java"

    .line 16
    .line 17
    invoke-interface {v1, v2, v3, v4, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    invoke-interface {v1}, Lxhd;->r()V

    .line 24
    .line 25
    .line 26
    iget-object v1, p0, Lped;->l:Lpea;

    .line 27
    .line 28
    if-nez v1, :cond_0

    .line 29
    .line 30
    invoke-virtual {p0}, Lped;->e()V

    .line 31
    .line 32
    .line 33
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-virtual {v1}, Lpea;->m()Lqgf;

    .line 38
    .line 39
    .line 40
    move-result-object v3

    .line 41
    invoke-virtual {v1}, Lpea;->x()V

    .line 42
    .line 43
    .line 44
    invoke-virtual {p0}, Lped;->e()V

    .line 45
    .line 46
    .line 47
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 48
    .line 49
    .line 50
    iget-object p1, p0, Lped;->l:Lpea;

    .line 51
    .line 52
    if-eq p1, v1, :cond_1

    .line 53
    .line 54
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 55
    .line 56
    .line 57
    move-result-object p1

    .line 58
    check-cast p1, Lxhd;

    .line 59
    .line 60
    const-string v0, "maybeCrashInDebugBuild"

    .line 61
    .line 62
    const/16 v1, 0x2dd

    .line 63
    .line 64
    invoke-interface {p1, v2, v0, v1, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 65
    .line 66
    .line 67
    move-result-object p1

    .line 68
    check-cast p1, Lxhd;

    .line 69
    .line 70
    const-string v0, "%s"

    .line 71
    .line 72
    const-string v1, "Current input bundle is changed"

    .line 73
    .line 74
    invoke-interface {p1, v0, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 75
    .line 76
    .line 77
    iget-object v1, p0, Lped;->l:Lpea;

    .line 78
    .line 79
    if-eqz v1, :cond_2

    .line 80
    .line 81
    :cond_1
    if-eqz v3, :cond_2

    .line 82
    .line 83
    invoke-virtual {v1, v3}, Lpea;->s(Lqgf;)V

    .line 84
    .line 85
    .line 86
    :cond_2
    :goto_0
    return-void
.end method

.method public final k()V
    .locals 10

    .line 1
    iget-object v0, p0, Lped;->k:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/util/Map;->clear()V

    .line 4
    .line 5
    .line 6
    iget-object v1, p0, Lped;->i:Ljava/util/Map;

    .line 7
    .line 8
    invoke-interface {v1}, Ljava/util/Map;->clear()V

    .line 9
    .line 10
    .line 11
    iget-object v2, p0, Lped;->j:Ljava/util/List;

    .line 12
    .line 13
    invoke-interface {v2}, Ljava/util/List;->clear()V

    .line 14
    .line 15
    .line 16
    iget-object v3, p0, Lped;->d:Ljava/util/ArrayList;

    .line 17
    .line 18
    invoke-interface {v3}, Ljava/util/List;->size()I

    .line 19
    .line 20
    .line 21
    move-result v4

    .line 22
    const/4 v5, 0x0

    .line 23
    :goto_0
    if-ge v5, v4, :cond_1

    .line 24
    .line 25
    invoke-interface {v3, v5}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v6

    .line 29
    check-cast v6, Lpea;

    .line 30
    .line 31
    invoke-virtual {v6}, Lpea;->p()Ljava/lang/String;

    .line 32
    .line 33
    .line 34
    move-result-object v7

    .line 35
    invoke-interface {v0, v7, v6}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    invoke-virtual {v6}, Lpea;->o()Lskw;

    .line 39
    .line 40
    .line 41
    move-result-object v7

    .line 42
    new-instance v8, Ljjr;

    .line 43
    .line 44
    const/4 v9, 0x7

    .line 45
    invoke-direct {v8, v9}, Ljjr;-><init>(I)V

    .line 46
    .line 47
    .line 48
    invoke-static {v1, v7, v8}, Lj$/util/Map$-EL;->computeIfAbsent(Ljava/util/Map;Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;

    .line 49
    .line 50
    .line 51
    move-result-object v7

    .line 52
    check-cast v7, Ljava/util/List;

    .line 53
    .line 54
    invoke-interface {v7, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 55
    .line 56
    .line 57
    invoke-virtual {v6}, Lpea;->o()Lskw;

    .line 58
    .line 59
    .line 60
    move-result-object v6

    .line 61
    invoke-virtual {v6}, Lskw;->H()Z

    .line 62
    .line 63
    .line 64
    move-result v7

    .line 65
    if-nez v7, :cond_0

    .line 66
    .line 67
    invoke-interface {v2, v6}, Ljava/util/List;->contains(Ljava/lang/Object;)Z

    .line 68
    .line 69
    .line 70
    move-result v7

    .line 71
    if-nez v7, :cond_0

    .line 72
    .line 73
    invoke-interface {v2, v6}, Ljava/util/List;->add(Ljava/lang/Object;)Z

    .line 74
    .line 75
    .line 76
    :cond_0
    add-int/lit8 v5, v5, 0x1

    .line 77
    .line 78
    goto :goto_0

    .line 79
    :cond_1
    invoke-virtual {p0}, Lped;->s()Lpea;

    .line 80
    .line 81
    .line 82
    move-result-object v0

    .line 83
    if-eqz v0, :cond_2

    .line 84
    .line 85
    invoke-direct {p0, v0}, Lped;->y(Lpea;)V

    .line 86
    .line 87
    .line 88
    :cond_2
    return-void
.end method

.method public final synthetic l(Landroid/view/inputmethod/EditorInfo;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    invoke-interface {p0, p1, v0}, Lpdu;->m(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 3
    .line 4
    .line 5
    return-void
.end method

.method public final m(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 11

    .line 1
    sget-object v0, Lped;->g:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Lxhd;

    .line 8
    .line 9
    const/16 v2, 0x169

    .line 10
    .line 11
    const-string v3, "com/google/android/libraries/inputmethod/inputbundle/InputBundleManager"

    .line 12
    .line 13
    const-string v4, "startInput"

    .line 14
    .line 15
    const-string v5, "InputBundleManager.java"

    .line 16
    .line 17
    invoke-interface {v1, v3, v4, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Lxhd;

    .line 22
    .line 23
    invoke-static {p2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 24
    .line 25
    .line 26
    move-result-object v2

    .line 27
    const-string v6, "startInput2 restarting=%s"

    .line 28
    .line 29
    invoke-interface {v1, v6, v2}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 30
    .line 31
    .line 32
    sget-object v1, Lped;->b:Locc;

    .line 33
    .line 34
    invoke-virtual {v1, v6, v2}, Locc;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 35
    .line 36
    .line 37
    invoke-virtual {p0}, Lped;->t()V

    .line 38
    .line 39
    .line 40
    const/4 v1, 0x0

    .line 41
    iput-boolean v1, p0, Lped;->n:Z

    .line 42
    .line 43
    iget-object v2, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 44
    .line 45
    const/4 v6, 0x0

    .line 46
    if-eqz p1, :cond_0

    .line 47
    .line 48
    invoke-virtual {p0, p1, v6}, Lped;->o(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)V

    .line 49
    .line 50
    .line 51
    :cond_0
    const/4 p1, 0x1

    .line 52
    iput-boolean p1, p0, Lped;->n:Z

    .line 53
    .line 54
    iget-object p1, p0, Lped;->l:Lpea;

    .line 55
    .line 56
    if-eqz p1, :cond_e

    .line 57
    .line 58
    iget-object v7, p0, Lped;->r:Lj$/time/Instant;

    .line 59
    .line 60
    if-eqz v7, :cond_2

    .line 61
    .line 62
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 63
    .line 64
    .line 65
    move-result-object v8

    .line 66
    iget-object v9, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 67
    .line 68
    invoke-static {v9}, Lodi;->Y(Landroid/view/inputmethod/EditorInfo;)Z

    .line 69
    .line 70
    .line 71
    move-result v9

    .line 72
    if-eqz v9, :cond_1

    .line 73
    .line 74
    iput-object v8, p0, Lped;->r:Lj$/time/Instant;

    .line 75
    .line 76
    move-object v7, v8

    .line 77
    :cond_1
    sget-object v9, Lped;->c:Lomh;

    .line 78
    .line 79
    invoke-interface {v9}, Lomh;->g()Ljava/lang/Object;

    .line 80
    .line 81
    .line 82
    move-result-object v9

    .line 83
    check-cast v9, Ljava/lang/Long;

    .line 84
    .line 85
    invoke-virtual {v9}, Ljava/lang/Long;->longValue()J

    .line 86
    .line 87
    .line 88
    move-result-wide v9

    .line 89
    invoke-virtual {v7, v9, v10}, Lj$/time/Instant;->plusMillis(J)Lj$/time/Instant;

    .line 90
    .line 91
    .line 92
    move-result-object v7

    .line 93
    invoke-virtual {v8, v7}, Lj$/time/Instant;->isAfter(Lj$/time/Instant;)Z

    .line 94
    .line 95
    .line 96
    move-result v7

    .line 97
    if-eqz v7, :cond_2

    .line 98
    .line 99
    invoke-direct {p0}, Lped;->x()V

    .line 100
    .line 101
    .line 102
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 103
    .line 104
    .line 105
    move-result-object v7

    .line 106
    check-cast v7, Lxhd;

    .line 107
    .line 108
    const-string v8, "checkScreenRotation"

    .line 109
    .line 110
    const/16 v9, 0x1f5

    .line 111
    .line 112
    invoke-interface {v7, v3, v8, v9, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 113
    .line 114
    .line 115
    move-result-object v7

    .line 116
    check-cast v7, Lxhd;

    .line 117
    .line 118
    const-string v8, "Screen rotation timeout"

    .line 119
    .line 120
    invoke-interface {v7, v8}, Lxhd;->t(Ljava/lang/String;)V

    .line 121
    .line 122
    .line 123
    :cond_2
    iget-object v7, p0, Lped;->t:Lqgf;

    .line 124
    .line 125
    const-string v8, "getKeyboardTypeToActive"

    .line 126
    .line 127
    if-eqz v7, :cond_3

    .line 128
    .line 129
    invoke-virtual {p1}, Lpea;->p()Ljava/lang/String;

    .line 130
    .line 131
    .line 132
    move-result-object v9

    .line 133
    iget-object v10, p0, Lped;->s:Ljava/lang/String;

    .line 134
    .line 135
    invoke-virtual {v9, v10}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 136
    .line 137
    .line 138
    move-result v9

    .line 139
    if-eqz v9, :cond_3

    .line 140
    .line 141
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 142
    .line 143
    .line 144
    move-result-object p2

    .line 145
    check-cast p2, Lxhd;

    .line 146
    .line 147
    const/16 v2, 0x1be

    .line 148
    .line 149
    invoke-interface {p2, v3, v8, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 150
    .line 151
    .line 152
    move-result-object p2

    .line 153
    check-cast p2, Lxhd;

    .line 154
    .line 155
    const-string v2, "Screen rotating, keyboard type to be activated: %s"

    .line 156
    .line 157
    invoke-interface {p2, v2, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 158
    .line 159
    .line 160
    goto/16 :goto_2

    .line 161
    .line 162
    :cond_3
    iget-object v7, p0, Lped;->u:Lqgf;

    .line 163
    .line 164
    if-eqz v7, :cond_4

    .line 165
    .line 166
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 167
    .line 168
    .line 169
    move-result-object p2

    .line 170
    check-cast p2, Lxhd;

    .line 171
    .line 172
    const/16 v2, 0x1c3

    .line 173
    .line 174
    invoke-interface {p2, v3, v8, v2, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 175
    .line 176
    .line 177
    move-result-object p2

    .line 178
    check-cast p2, Lxhd;

    .line 179
    .line 180
    const-string v2, "Language switching, keyboard type to be activated: %s"

    .line 181
    .line 182
    invoke-interface {p2, v2, v7}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 183
    .line 184
    .line 185
    invoke-direct {p0}, Lped;->w()V

    .line 186
    .line 187
    .line 188
    goto/16 :goto_2

    .line 189
    .line 190
    :cond_4
    iget-object v7, p0, Lped;->p:Lazo;

    .line 191
    .line 192
    invoke-virtual {p1}, Lpea;->p()Ljava/lang/String;

    .line 193
    .line 194
    .line 195
    move-result-object v8

    .line 196
    invoke-virtual {v7, v8}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 197
    .line 198
    .line 199
    move-result-object v7

    .line 200
    check-cast v7, Lqgf;

    .line 201
    .line 202
    if-nez v7, :cond_5

    .line 203
    .line 204
    invoke-virtual {p1}, Lpea;->m()Lqgf;

    .line 205
    .line 206
    .line 207
    move-result-object v7

    .line 208
    :cond_5
    if-nez v7, :cond_6

    .line 209
    .line 210
    new-instance v7, Lqgf;

    .line 211
    .line 212
    iget-object p2, p0, Lped;->e:Lqge;

    .line 213
    .line 214
    invoke-direct {v7, p2}, Lqgf;-><init>(Lqge;)V

    .line 215
    .line 216
    .line 217
    goto :goto_2

    .line 218
    :cond_6
    iget-object v8, p0, Lped;->q:Lazo;

    .line 219
    .line 220
    invoke-virtual {p1}, Lpea;->p()Ljava/lang/String;

    .line 221
    .line 222
    .line 223
    move-result-object v9

    .line 224
    invoke-virtual {v8, v9}, Lbar;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v8

    .line 228
    check-cast v8, Lqgf;

    .line 229
    .line 230
    if-eqz v8, :cond_7

    .line 231
    .line 232
    invoke-virtual {p1, v8}, Lpea;->G(Lqgf;)V

    .line 233
    .line 234
    .line 235
    goto :goto_0

    .line 236
    :cond_7
    iget-object v8, p1, Lpea;->w:Lqgf;

    .line 237
    .line 238
    :goto_0
    if-nez p2, :cond_8

    .line 239
    .line 240
    iget-boolean p2, p0, Lped;->o:Z

    .line 241
    .line 242
    if-eqz p2, :cond_d

    .line 243
    .line 244
    :cond_8
    if-nez v2, :cond_9

    .line 245
    .line 246
    move-object p2, v6

    .line 247
    goto :goto_1

    .line 248
    :cond_9
    iget-object p2, v2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 249
    .line 250
    :goto_1
    iget-object v2, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 251
    .line 252
    if-eqz v2, :cond_a

    .line 253
    .line 254
    iget-object v6, v2, Landroid/view/inputmethod/EditorInfo;->packageName:Ljava/lang/String;

    .line 255
    .line 256
    :cond_a
    invoke-static {p2, v6}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 257
    .line 258
    .line 259
    move-result p2

    .line 260
    iget-object v2, v7, Lqgf;->a:Lqge;

    .line 261
    .line 262
    invoke-direct {p0, v2}, Lped;->z(Lqge;)Z

    .line 263
    .line 264
    .line 265
    move-result v2

    .line 266
    if-eqz v2, :cond_b

    .line 267
    .line 268
    if-nez p2, :cond_d

    .line 269
    .line 270
    move p2, v1

    .line 271
    :cond_b
    if-eqz v8, :cond_c

    .line 272
    .line 273
    iget-object v2, v8, Lqgf;->a:Lqge;

    .line 274
    .line 275
    invoke-direct {p0, v2}, Lped;->z(Lqge;)Z

    .line 276
    .line 277
    .line 278
    move-result v2

    .line 279
    if-eqz v2, :cond_c

    .line 280
    .line 281
    if-eqz p2, :cond_c

    .line 282
    .line 283
    move-object v7, v8

    .line 284
    goto :goto_2

    .line 285
    :cond_c
    new-instance v7, Lqgf;

    .line 286
    .line 287
    iget-object p2, p0, Lped;->e:Lqge;

    .line 288
    .line 289
    invoke-direct {v7, p2}, Lqgf;-><init>(Lqge;)V

    .line 290
    .line 291
    .line 292
    :cond_d
    :goto_2
    invoke-direct {p0, p1, v7}, Lped;->v(Lpea;Lqgf;)V

    .line 293
    .line 294
    .line 295
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 296
    .line 297
    .line 298
    move-result-object p2

    .line 299
    check-cast p2, Lxhd;

    .line 300
    .line 301
    const/16 v0, 0x179

    .line 302
    .line 303
    invoke-interface {p2, v3, v4, v0, v5}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 304
    .line 305
    .line 306
    move-result-object p2

    .line 307
    check-cast p2, Lxhd;

    .line 308
    .line 309
    invoke-virtual {p1}, Lpea;->m()Lqgf;

    .line 310
    .line 311
    .line 312
    move-result-object p1

    .line 313
    const-string v0, "startInput() with %s"

    .line 314
    .line 315
    invoke-interface {p2, v0, p1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 316
    .line 317
    .line 318
    :cond_e
    iput-boolean v1, p0, Lped;->o:Z

    .line 319
    .line 320
    return-void
.end method

.method public final n(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Lqgf;)V
    .locals 1

    .line 1
    iget-object v0, p0, Lped;->l:Lpea;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lped;->o(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lped;->l:Lpea;

    .line 7
    .line 8
    if-eqz p1, :cond_2

    .line 9
    .line 10
    iget-boolean p2, p0, Lped;->n:Z

    .line 11
    .line 12
    if-eqz p2, :cond_0

    .line 13
    .line 14
    if-ne p1, v0, :cond_1

    .line 15
    .line 16
    :cond_0
    iget-object p0, p0, Lped;->h:Lpec;

    .line 17
    .line 18
    invoke-interface {p0}, Lpec;->eg()V

    .line 19
    .line 20
    .line 21
    :cond_1
    invoke-virtual {p1, p3}, Lpea;->J(Lqgf;)V

    .line 22
    .line 23
    .line 24
    :cond_2
    return-void
.end method

.method public final o(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lped;->w:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    if-eqz v0, :cond_1

    .line 4
    .line 5
    invoke-static {v0}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    invoke-static {p1}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 10
    .line 11
    .line 12
    move-result-object v2

    .line 13
    invoke-static {v1, v2}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 14
    .line 15
    .line 16
    move-result v1

    .line 17
    if-eqz v1, :cond_0

    .line 18
    .line 19
    iget v1, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 20
    .line 21
    if-eqz v1, :cond_1

    .line 22
    .line 23
    iget v1, p1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 24
    .line 25
    if-eqz v1, :cond_1

    .line 26
    .line 27
    iget v1, v0, Landroid/view/inputmethod/EditorInfo;->fieldId:I

    .line 28
    .line 29
    iget v2, p1, Landroid/view/inputmethod/EditorInfo;->fieldId:I

    .line 30
    .line 31
    if-ne v1, v2, :cond_0

    .line 32
    .line 33
    iget v0, v0, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 34
    .line 35
    iget v1, p1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 36
    .line 37
    if-eq v0, v1, :cond_1

    .line 38
    .line 39
    :cond_0
    invoke-direct {p0}, Lped;->x()V

    .line 40
    .line 41
    .line 42
    invoke-direct {p0}, Lped;->w()V

    .line 43
    .line 44
    .line 45
    :cond_1
    iput-object p1, p0, Lped;->w:Landroid/view/inputmethod/EditorInfo;

    .line 46
    .line 47
    if-eqz p2, :cond_2

    .line 48
    .line 49
    move-object p1, p2

    .line 50
    :cond_2
    iput-object p1, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 51
    .line 52
    invoke-virtual {p0}, Lped;->s()Lpea;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    iget-object v0, p0, Lped;->l:Lpea;

    .line 57
    .line 58
    if-eq v0, p2, :cond_4

    .line 59
    .line 60
    if-eqz p2, :cond_3

    .line 61
    .line 62
    invoke-direct {p0, p2}, Lped;->y(Lpea;)V

    .line 63
    .line 64
    .line 65
    goto :goto_0

    .line 66
    :cond_3
    sget-object p0, Lped;->g:Lxhg;

    .line 67
    .line 68
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 69
    .line 70
    .line 71
    move-result-object p0

    .line 72
    check-cast p0, Lxhd;

    .line 73
    .line 74
    const/16 p2, 0x193

    .line 75
    .line 76
    const-string v0, "InputBundleManager.java"

    .line 77
    .line 78
    const-string v1, "com/google/android/libraries/inputmethod/inputbundle/InputBundleManager"

    .line 79
    .line 80
    const-string v2, "updateEditorInfo"

    .line 81
    .line 82
    invoke-interface {p0, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 83
    .line 84
    .line 85
    move-result-object p0

    .line 86
    check-cast p0, Lxhd;

    .line 87
    .line 88
    iget p1, p1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 89
    .line 90
    const-string p2, "Ime is not available for EditorInfo, inputType=%d"

    .line 91
    .line 92
    invoke-interface {p0, p2, p1}, Lxhd;->u(Ljava/lang/String;I)V

    .line 93
    .line 94
    .line 95
    :cond_4
    :goto_0
    return-void
.end method

.method public final p()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lped;->n:Z

    .line 2
    .line 3
    return p0
.end method

.method public final q(Lqge;)Z
    .locals 4

    .line 1
    iget-object v0, p0, Lped;->e:Lqge;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eq v0, p1, :cond_1

    .line 5
    .line 6
    iput-object p1, p0, Lped;->e:Lqge;

    .line 7
    .line 8
    iget-object p1, p0, Lped;->d:Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-interface {p1}, Ljava/util/List;->size()I

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    :goto_0
    if-ge v1, v0, :cond_0

    .line 15
    .line 16
    invoke-interface {p1, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 17
    .line 18
    .line 19
    move-result-object v2

    .line 20
    check-cast v2, Lpea;

    .line 21
    .line 22
    const/4 v3, 0x0

    .line 23
    invoke-virtual {v2, v3}, Lpea;->G(Lqgf;)V

    .line 24
    .line 25
    .line 26
    add-int/lit8 v1, v1, 0x1

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    invoke-direct {p0}, Lped;->x()V

    .line 30
    .line 31
    .line 32
    invoke-direct {p0}, Lped;->w()V

    .line 33
    .line 34
    .line 35
    const/4 v1, 0x1

    .line 36
    :cond_1
    return v1
.end method

.method public final r(Ljava/lang/String;)Lpea;
    .locals 0

    .line 1
    iget-object p0, p0, Lped;->k:Ljava/util/Map;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lpea;

    .line 8
    .line 9
    return-object p0
.end method

.method public final s()Lpea;
    .locals 7

    .line 1
    iget-object v0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    invoke-static {v0}, Lodi;->X(Landroid/view/inputmethod/EditorInfo;)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    const/4 v1, 0x0

    .line 8
    if-nez v0, :cond_4

    .line 9
    .line 10
    iget-object v0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    invoke-static {v0}, Lodi;->Y(Landroid/view/inputmethod/EditorInfo;)Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-nez v0, :cond_4

    .line 17
    .line 18
    iget-object v0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 19
    .line 20
    invoke-static {v0}, Lodi;->P(Landroid/view/inputmethod/EditorInfo;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_0

    .line 25
    .line 26
    sget-object v0, Lski;->f:Lskw;

    .line 27
    .line 28
    goto :goto_0

    .line 29
    :cond_0
    iget-object v0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 30
    .line 31
    invoke-static {v0}, Lodi;->N(Landroid/view/inputmethod/EditorInfo;)Z

    .line 32
    .line 33
    .line 34
    move-result v0

    .line 35
    if-eqz v0, :cond_1

    .line 36
    .line 37
    sget-object v0, Lski;->e:Lskw;

    .line 38
    .line 39
    goto :goto_0

    .line 40
    :cond_1
    iget-object v0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 41
    .line 42
    invoke-static {v0}, Lodi;->S(Landroid/view/inputmethod/EditorInfo;)Z

    .line 43
    .line 44
    .line 45
    move-result v0

    .line 46
    if-eqz v0, :cond_2

    .line 47
    .line 48
    sget-object v0, Lski;->g:Lskw;

    .line 49
    .line 50
    goto :goto_0

    .line 51
    :cond_2
    iget-object v0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 52
    .line 53
    invoke-static {v0}, Lodi;->D(Landroid/view/inputmethod/EditorInfo;)Z

    .line 54
    .line 55
    .line 56
    move-result v0

    .line 57
    if-eqz v0, :cond_3

    .line 58
    .line 59
    sget-object v0, Lski;->h:Lskw;

    .line 60
    .line 61
    goto :goto_0

    .line 62
    :cond_3
    move-object v0, v1

    .line 63
    goto :goto_0

    .line 64
    :cond_4
    iget-object v0, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 65
    .line 66
    invoke-static {v0}, Lodi;->F(Landroid/view/inputmethod/EditorInfo;)Z

    .line 67
    .line 68
    .line 69
    move-result v0

    .line 70
    if-eqz v0, :cond_5

    .line 71
    .line 72
    sget-object v0, Lski;->d:Lskw;

    .line 73
    .line 74
    goto :goto_0

    .line 75
    :cond_5
    sget-object v0, Lski;->c:Lskw;

    .line 76
    .line 77
    :goto_0
    if-nez v0, :cond_6

    .line 78
    .line 79
    iget-object v0, p0, Lped;->h:Lpec;

    .line 80
    .line 81
    iget-object v2, p0, Lped;->m:Landroid/view/inputmethod/EditorInfo;

    .line 82
    .line 83
    invoke-interface {v0, v2}, Lpec;->dN(Landroid/view/inputmethod/EditorInfo;)Lskw;

    .line 84
    .line 85
    .line 86
    move-result-object v0

    .line 87
    :cond_6
    if-eqz v0, :cond_8

    .line 88
    .line 89
    invoke-virtual {v0}, Lskw;->H()Z

    .line 90
    .line 91
    .line 92
    move-result v2

    .line 93
    if-eqz v2, :cond_8

    .line 94
    .line 95
    iget-object v2, p0, Lped;->i:Ljava/util/Map;

    .line 96
    .line 97
    invoke-interface {v2, v0}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 98
    .line 99
    .line 100
    move-result v3

    .line 101
    if-eqz v3, :cond_7

    .line 102
    .line 103
    move-object v2, v0

    .line 104
    goto :goto_1

    .line 105
    :cond_7
    invoke-interface {v2}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 106
    .line 107
    .line 108
    move-result-object v2

    .line 109
    invoke-virtual {v0, v2}, Lskw;->k(Ljava/util/Collection;)Lskw;

    .line 110
    .line 111
    .line 112
    move-result-object v2

    .line 113
    goto :goto_1

    .line 114
    :cond_8
    move-object v2, v1

    .line 115
    :goto_1
    if-nez v2, :cond_10

    .line 116
    .line 117
    if-eqz v0, :cond_9

    .line 118
    .line 119
    sget-object v2, Lski;->c:Lskw;

    .line 120
    .line 121
    invoke-virtual {v0, v2}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 122
    .line 123
    .line 124
    move-result v2

    .line 125
    if-eqz v2, :cond_a

    .line 126
    .line 127
    iget-object v2, p0, Lped;->i:Ljava/util/Map;

    .line 128
    .line 129
    sget-object v3, Lski;->d:Lskw;

    .line 130
    .line 131
    invoke-interface {v2, v3}, Ljava/util/Map;->containsKey(Ljava/lang/Object;)Z

    .line 132
    .line 133
    .line 134
    move-result v2

    .line 135
    if-nez v2, :cond_f

    .line 136
    .line 137
    goto :goto_2

    .line 138
    :cond_9
    move-object v0, v1

    .line 139
    :cond_a
    :goto_2
    if-nez v0, :cond_b

    .line 140
    .line 141
    move-object v0, v1

    .line 142
    goto :goto_3

    .line 143
    :cond_b
    iget-object v0, v0, Lskw;->g:Ljava/lang/String;

    .line 144
    .line 145
    :goto_3
    iget-object v2, p0, Lped;->j:Ljava/util/List;

    .line 146
    .line 147
    invoke-interface {v2}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 148
    .line 149
    .line 150
    move-result-object v2

    .line 151
    move-object v3, v1

    .line 152
    :goto_4
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 153
    .line 154
    .line 155
    move-result v4

    .line 156
    if-eqz v4, :cond_e

    .line 157
    .line 158
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 159
    .line 160
    .line 161
    move-result-object v4

    .line 162
    check-cast v4, Lskw;

    .line 163
    .line 164
    if-eqz v0, :cond_c

    .line 165
    .line 166
    iget-object v5, v4, Lskw;->g:Ljava/lang/String;

    .line 167
    .line 168
    invoke-static {v5, v0}, Landroid/text/TextUtils;->equals(Ljava/lang/CharSequence;Ljava/lang/CharSequence;)Z

    .line 169
    .line 170
    .line 171
    move-result v5

    .line 172
    if-eqz v5, :cond_c

    .line 173
    .line 174
    move-object v2, v4

    .line 175
    goto :goto_5

    .line 176
    :cond_c
    if-nez v3, :cond_d

    .line 177
    .line 178
    move-object v3, v4

    .line 179
    :cond_d
    goto :goto_4

    .line 180
    :cond_e
    if-nez v3, :cond_f

    .line 181
    .line 182
    sget-object v2, Lskw;->d:Lskw;

    .line 183
    .line 184
    goto :goto_5

    .line 185
    :cond_f
    move-object v2, v3

    .line 186
    :cond_10
    :goto_5
    iget-object v0, p0, Lped;->i:Ljava/util/Map;

    .line 187
    .line 188
    invoke-interface {v0, v2}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 189
    .line 190
    .line 191
    move-result-object v0

    .line 192
    check-cast v0, Ljava/util/List;

    .line 193
    .line 194
    if-eqz v0, :cond_11

    .line 195
    .line 196
    const/4 v1, 0x0

    .line 197
    invoke-interface {v0, v1}, Ljava/util/List;->get(I)Ljava/lang/Object;

    .line 198
    .line 199
    .line 200
    move-result-object v0

    .line 201
    check-cast v0, Lpea;

    .line 202
    .line 203
    invoke-virtual {v0}, Lpea;->p()Ljava/lang/String;

    .line 204
    .line 205
    .line 206
    move-result-object v1

    .line 207
    goto :goto_6

    .line 208
    :cond_11
    iget-object v0, p0, Lped;->k:Ljava/util/Map;

    .line 209
    .line 210
    invoke-interface {v0}, Ljava/util/Map;->isEmpty()Z

    .line 211
    .line 212
    .line 213
    move-result v3

    .line 214
    if-nez v3, :cond_12

    .line 215
    .line 216
    invoke-interface {v0}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 217
    .line 218
    .line 219
    move-result-object v0

    .line 220
    invoke-interface {v0}, Ljava/util/Set;->iterator()Ljava/util/Iterator;

    .line 221
    .line 222
    .line 223
    move-result-object v0

    .line 224
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 225
    .line 226
    .line 227
    move-result-object v0

    .line 228
    move-object v1, v0

    .line 229
    check-cast v1, Ljava/lang/String;

    .line 230
    .line 231
    :cond_12
    :goto_6
    sget-object v0, Lped;->g:Lxhg;

    .line 232
    .line 233
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 234
    .line 235
    .line 236
    move-result-object v0

    .line 237
    check-cast v0, Lxhd;

    .line 238
    .line 239
    const/16 v3, 0x23a

    .line 240
    .line 241
    const-string v4, "InputBundleManager.java"

    .line 242
    .line 243
    const-string v5, "com/google/android/libraries/inputmethod/inputbundle/InputBundleManager"

    .line 244
    .line 245
    const-string v6, "loadActiveInputBundleId"

    .line 246
    .line 247
    invoke-interface {v0, v5, v6, v3, v4}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 248
    .line 249
    .line 250
    move-result-object v0

    .line 251
    check-cast v0, Lxhd;

    .line 252
    .line 253
    const-string v3, "loadActiveInputBundleId: %s, %s"

    .line 254
    .line 255
    invoke-interface {v0, v3, v2, v1}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 256
    .line 257
    .line 258
    invoke-virtual {p0, v1}, Lped;->r(Ljava/lang/String;)Lpea;

    .line 259
    .line 260
    .line 261
    move-result-object p0

    .line 262
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t()V
    .locals 6

    .line 1
    iget-object v0, p0, Lped;->l:Lpea;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    iget-boolean p0, p0, Lped;->n:Z

    .line 6
    .line 7
    if-eqz p0, :cond_2

    .line 8
    .line 9
    const-string p0, "InputBundle.deactivate"

    .line 10
    .line 11
    invoke-static {p0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    :try_start_0
    invoke-virtual {v0}, Lpea;->x()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Lpea;->w()V

    .line 18
    .line 19
    .line 20
    iget-object p0, v0, Lpea;->k:Lpep;

    .line 21
    .line 22
    iget-object p0, p0, Lpep;->c:Lpeo;

    .line 23
    .line 24
    iget-object p0, p0, Lpeo;->b:Lbar;

    .line 25
    .line 26
    iget v0, p0, Lbar;->d:I

    .line 27
    .line 28
    const/4 v1, 0x0

    .line 29
    move v2, v1

    .line 30
    :goto_0
    if-ge v2, v0, :cond_1

    .line 31
    .line 32
    invoke-virtual {p0, v2}, Lbar;->g(I)Ljava/lang/Object;

    .line 33
    .line 34
    .line 35
    move-result-object v3

    .line 36
    check-cast v3, Lpnv;

    .line 37
    .line 38
    if-eqz v3, :cond_0

    .line 39
    .line 40
    iget-object v3, v3, Lpnv;->a:Lpnp;

    .line 41
    .line 42
    const-wide/16 v4, -0x1

    .line 43
    .line 44
    invoke-interface {v3, v4, v5, v1}, Lpnp;->eE(JZ)V
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 45
    .line 46
    .line 47
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 48
    .line 49
    goto :goto_0

    .line 50
    :cond_1
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 51
    .line 52
    .line 53
    goto :goto_1

    .line 54
    :catchall_0
    move-exception p0

    .line 55
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 56
    .line 57
    .line 58
    throw p0

    .line 59
    :cond_2
    :goto_1
    return-void
.end method
