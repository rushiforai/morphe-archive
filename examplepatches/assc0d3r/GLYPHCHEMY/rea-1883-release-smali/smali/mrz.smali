.class public final Lmrz;
.super Ljava/lang/Object;
.source "PG"


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final b:Lazq;

.field public final c:Ljava/util/HashMap;

.field public final d:Lpgx;

.field public e:Z

.field public f:Landroid/view/inputmethod/EditorInfo;

.field public g:Lpho;

.field public h:Z

.field private final i:Lqzm;

.field private final j:Ljava/util/function/Predicate;

.field private k:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/accessory/PkModeUpdater"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lmrz;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;)V
    .locals 3

    .line 1
    new-instance v0, Lncd;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-direct {v0, v1}, Lncd;-><init>(I)V

    .line 5
    .line 6
    .line 7
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 8
    .line 9
    .line 10
    new-instance v1, Lazq;

    .line 11
    .line 12
    const/4 v2, 0x0

    .line 13
    invoke-direct {v1, v2}, Lazq;-><init>(I)V

    .line 14
    .line 15
    .line 16
    iput-object v1, p0, Lmrz;->b:Lazq;

    .line 17
    .line 18
    new-instance v2, Ljava/util/HashMap;

    .line 19
    .line 20
    invoke-direct {v2}, Ljava/util/HashMap;-><init>()V

    .line 21
    .line 22
    .line 23
    iput-object v2, p0, Lmrz;->c:Ljava/util/HashMap;

    .line 24
    .line 25
    new-instance v2, Lmry;

    .line 26
    .line 27
    invoke-direct {v2, p0}, Lmry;-><init>(Lmrz;)V

    .line 28
    .line 29
    .line 30
    iput-object v2, p0, Lmrz;->d:Lpgx;

    .line 31
    .line 32
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    iput-object p1, p0, Lmrz;->i:Lqzm;

    .line 37
    .line 38
    iput-object v0, p0, Lmrz;->j:Ljava/util/function/Predicate;

    .line 39
    .line 40
    invoke-virtual {v1}, Lazq;->clear()V

    .line 41
    .line 42
    .line 43
    const-string p0, "show_vk_devices_names"

    .line 44
    .line 45
    sget-object v0, Lxej;->a:Lxej;

    .line 46
    .line 47
    invoke-virtual {p1, p0, v0}, Lcgm;->e(Ljava/lang/String;Ljava/util/Set;)Ljava/util/Set;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    invoke-virtual {v1, p0}, Lazq;->addAll(Ljava/util/Collection;)Z

    .line 52
    .line 53
    .line 54
    sget-object p0, Lnqi;->a:Lnqi;

    .line 55
    .line 56
    invoke-virtual {v2, p0}, Lpgx;->e(Ljava/util/concurrent/Executor;)V

    .line 57
    .line 58
    .line 59
    return-void
.end method


# virtual methods
.method public final a(Lpho;Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;Landroid/content/Context;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    if-ne p2, p3, :cond_0

    .line 3
    .line 4
    const/4 p3, 0x1

    .line 5
    goto :goto_0

    .line 6
    :cond_0
    move p3, v0

    .line 7
    :goto_0
    iput-boolean p3, p0, Lmrz;->e:Z

    .line 8
    .line 9
    iput-object p2, p0, Lmrz;->f:Landroid/view/inputmethod/EditorInfo;

    .line 10
    .line 11
    iget-object p2, p0, Lmrz;->i:Lqzm;

    .line 12
    .line 13
    const p3, 0x7f140a46

    .line 14
    .line 15
    .line 16
    invoke-virtual {p2, p3, v0}, Lcgm;->x(IZ)Z

    .line 17
    .line 18
    .line 19
    move-result p2

    .line 20
    iput-boolean p2, p0, Lmrz;->k:Z

    .line 21
    .line 22
    invoke-virtual {p0, p1, p4}, Lmrz;->e(Lpho;Landroid/content/Context;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lmrz;->i:Lqzm;

    .line 2
    .line 3
    const-string v1, "show_vk_devices_names"

    .line 4
    .line 5
    iget-object p0, p0, Lmrz;->b:Lazq;

    .line 6
    .line 7
    invoke-virtual {v0, v1, p0}, Lcgm;->j(Ljava/lang/String;Ljava/util/Set;)V

    .line 8
    .line 9
    .line 10
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Lmrz;->i()Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    sget-object p0, Lmsa;->b:Lmsa;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    sget-object p0, Lmsa;->g:Lmsa;

    .line 11
    .line 12
    :goto_0
    const/4 v0, 0x1

    .line 13
    invoke-static {p0, v0}, Lmtq;->l(Lmsa;Z)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method final d()V
    .locals 4

    .line 1
    iget-object v0, p0, Lmrz;->c:Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    invoke-interface {v0}, Ljava/util/Collection;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    const/4 v1, 0x0

    .line 12
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 13
    .line 14
    .line 15
    move-result v2

    .line 16
    if-eqz v2, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    check-cast v2, Lpgt;

    .line 23
    .line 24
    iget-object v3, p0, Lmrz;->b:Lazq;

    .line 25
    .line 26
    iget-object v2, v2, Lpgt;->d:Ljava/lang/String;

    .line 27
    .line 28
    invoke-virtual {v3, v2}, Lazq;->add(Ljava/lang/Object;)Z

    .line 29
    .line 30
    .line 31
    move-result v2

    .line 32
    or-int/2addr v1, v2

    .line 33
    goto :goto_0

    .line 34
    :cond_0
    if-eqz v1, :cond_1

    .line 35
    .line 36
    invoke-virtual {p0}, Lmrz;->b()V

    .line 37
    .line 38
    .line 39
    :cond_1
    return-void
.end method

.method public final e(Lpho;Landroid/content/Context;)V
    .locals 4

    .line 1
    iput-object p1, p0, Lmrz;->g:Lpho;

    .line 2
    .line 3
    iget-object v0, p0, Lmrz;->j:Ljava/util/function/Predicate;

    .line 4
    .line 5
    invoke-static {p2}, Lnig;->e(Landroid/content/Context;)Landroid/view/Display;

    .line 6
    .line 7
    .line 8
    move-result-object p2

    .line 9
    invoke-static {v0, p2}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Predicate;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    move-result p2

    .line 13
    iput-boolean p2, p0, Lmrz;->h:Z

    .line 14
    .line 15
    invoke-virtual {p0}, Lmrz;->h()Z

    .line 16
    .line 17
    .line 18
    move-result p2

    .line 19
    if-eqz p2, :cond_0

    .line 20
    .line 21
    invoke-virtual {p0}, Lmrz;->f()Z

    .line 22
    .line 23
    .line 24
    move-result p2

    .line 25
    if-eqz p2, :cond_0

    .line 26
    .line 27
    invoke-virtual {p0}, Lmrz;->c()V

    .line 28
    .line 29
    .line 30
    goto :goto_0

    .line 31
    :cond_0
    sget-object p2, Lmrz;->a:Lxhg;

    .line 32
    .line 33
    invoke-virtual {p2}, Lxgw;->b()Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object p2

    .line 37
    check-cast p2, Lxhd;

    .line 38
    .line 39
    const/16 v0, 0x61

    .line 40
    .line 41
    const-string v1, "PkModeUpdater.java"

    .line 42
    .line 43
    const-string v2, "com/google/android/libraries/inputmethod/accessory/PkModeUpdater"

    .line 44
    .line 45
    const-string v3, "updateInputMethodEntry"

    .line 46
    .line 47
    invoke-interface {p2, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 48
    .line 49
    .line 50
    move-result-object p2

    .line 51
    check-cast p2, Lxhd;

    .line 52
    .line 53
    iget-boolean v0, p0, Lmrz;->k:Z

    .line 54
    .line 55
    invoke-static {v0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 56
    .line 57
    .line 58
    move-result-object v0

    .line 59
    iget-object p0, p0, Lmrz;->f:Landroid/view/inputmethod/EditorInfo;

    .line 60
    .line 61
    const-string v1, "End PK mode: disablePkMode=%b, entry=%s, appEditorInfo=%s"

    .line 62
    .line 63
    invoke-interface {p2, v1, v0, p1, p0}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    invoke-static {}, Lmtq;->f()V

    .line 67
    .line 68
    .line 69
    :goto_0
    return-void
.end method

.method public final f()Z
    .locals 3

    .line 1
    iget-object v0, p0, Lmrz;->c:Ljava/util/HashMap;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/HashMap;->isEmpty()Z

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    if-nez v1, :cond_0

    .line 9
    .line 10
    invoke-virtual {v0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    new-instance v1, Lmrx;

    .line 19
    .line 20
    invoke-direct {v1, v2}, Lmrx;-><init>(I)V

    .line 21
    .line 22
    .line 23
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    new-instance v1, Ljhj;

    .line 28
    .line 29
    const/16 v2, 0x14

    .line 30
    .line 31
    invoke-direct {v1, p0, v2}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 32
    .line 33
    .line 34
    invoke-interface {v0, v1}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 35
    .line 36
    .line 37
    move-result v2

    .line 38
    :cond_0
    return v2
.end method

.method public final g()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lmrz;->g:Lpho;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0}, Lpho;->B()Z

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    if-eqz p0, :cond_0

    .line 10
    .line 11
    const/4 p0, 0x1

    .line 12
    goto :goto_0

    .line 13
    :cond_0
    const/4 p0, 0x0

    .line 14
    :goto_0
    return p0
.end method

.method public final h()Z
    .locals 1

    .line 1
    iget-boolean v0, p0, Lmrz;->k:Z

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    invoke-static {}, Lmtw;->a()Z

    .line 6
    .line 7
    .line 8
    move-result v0

    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    iget-object v0, p0, Lmrz;->g:Lpho;

    .line 12
    .line 13
    if-eqz v0, :cond_0

    .line 14
    .line 15
    iget-object p0, p0, Lmrz;->f:Landroid/view/inputmethod/EditorInfo;

    .line 16
    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    const/4 p0, 0x1

    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return p0
.end method

.method public final i()Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Lmrz;->g()Z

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
    iget-object v0, p0, Lmrz;->f:Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    invoke-static {v0}, Lodi;->Q(Landroid/view/inputmethod/EditorInfo;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    const/4 v2, 0x1

    .line 15
    if-eqz v0, :cond_0

    .line 16
    .line 17
    sget-object v0, Lrjb;->b:Lqpc;

    .line 18
    .line 19
    invoke-static {v0}, Lqpg;->f(Lqpc;)Z

    .line 20
    .line 21
    .line 22
    move-result v0

    .line 23
    if-eqz v0, :cond_0

    .line 24
    .line 25
    iget-object v0, p0, Lmrz;->c:Ljava/util/HashMap;

    .line 26
    .line 27
    invoke-virtual {v0}, Ljava/util/HashMap;->values()Ljava/util/Collection;

    .line 28
    .line 29
    .line 30
    move-result-object v0

    .line 31
    invoke-static {v0}, Lj$/util/Collection$-EL;->stream(Ljava/util/Collection;)Lj$/util/stream/Stream;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    new-instance v3, Lkam;

    .line 36
    .line 37
    const/4 v4, 0x7

    .line 38
    invoke-direct {v3, v4}, Lkam;-><init>(I)V

    .line 39
    .line 40
    .line 41
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->filter(Ljava/util/function/Predicate;)Lj$/util/stream/Stream;

    .line 42
    .line 43
    .line 44
    move-result-object v0

    .line 45
    new-instance v3, Lmrx;

    .line 46
    .line 47
    invoke-direct {v3, v1}, Lmrx;-><init>(I)V

    .line 48
    .line 49
    .line 50
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->map(Ljava/util/function/Function;)Lj$/util/stream/Stream;

    .line 51
    .line 52
    .line 53
    move-result-object v0

    .line 54
    new-instance v3, Ljhj;

    .line 55
    .line 56
    const/16 v4, 0x13

    .line 57
    .line 58
    invoke-direct {v3, p0, v4}, Ljhj;-><init>(Ljava/lang/Object;I)V

    .line 59
    .line 60
    .line 61
    invoke-interface {v0, v3}, Lj$/util/stream/Stream;->anyMatch(Ljava/util/function/Predicate;)Z

    .line 62
    .line 63
    .line 64
    move-result v0

    .line 65
    if-nez v0, :cond_0

    .line 66
    .line 67
    iget-boolean p0, p0, Lmrz;->h:Z

    .line 68
    .line 69
    if-eqz p0, :cond_1

    .line 70
    .line 71
    :cond_0
    move v1, v2

    .line 72
    :cond_1
    return v1
.end method
