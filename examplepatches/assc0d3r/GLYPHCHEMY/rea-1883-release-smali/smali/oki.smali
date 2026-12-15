.class public final Loki;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpnq;
.implements Lokp;
.implements Lnzh;
.implements Lmre;
.implements Lngu;


# static fields
.field public static final a:Lxhg;


# instance fields
.field public final c:Lcom/google/android/libraries/inputmethod/module/ModuleManager;

.field public final d:Lqhw;

.field public final e:Lokd;

.field public final f:Ljava/lang/Class;

.field public final g:I

.field public h:Lqkk;

.field public i:Lojw;

.field public j:Lpfs;

.field public k:Z

.field public l:Z

.field public m:Z

.field public final n:Lokc;

.field private o:Landroid/view/inputmethod/EditorInfo;

.field private p:Z


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Loki;->a:Lxhg;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/module/ModuleManager;Lqhw;Lokd;Lokc;Ljava/lang/Class;I)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Loki;->c:Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 5
    .line 6
    iput-object p2, p0, Loki;->d:Lqhw;

    .line 7
    .line 8
    iput-object p3, p0, Loki;->e:Lokd;

    .line 9
    .line 10
    iput-object p4, p0, Loki;->n:Lokc;

    .line 11
    .line 12
    iput-object p5, p0, Loki;->f:Ljava/lang/Class;

    .line 13
    .line 14
    iput p6, p0, Loki;->g:I

    .line 15
    .line 16
    return-void
.end method

.method public static aB(Lqkk;Loki;)V
    .locals 1

    .line 1
    instance-of v0, p0, Lokn;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p0, Lokn;

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lokn;->ac(Loki;)V

    .line 8
    .line 9
    .line 10
    goto :goto_0

    .line 11
    :cond_0
    instance-of v0, p0, Lokk;

    .line 12
    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    check-cast p0, Lokk;

    .line 16
    .line 17
    invoke-interface {p0, p1}, Lokk;->hG(Loki;)V

    .line 18
    .line 19
    .line 20
    :cond_1
    :goto_0
    return-void
.end method

.method private final aC(Lpfs;Z)V
    .locals 1

    .line 1
    iput-object p1, p0, Loki;->j:Lpfs;

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    invoke-interface {p1}, Lpfs;->getCurrentInputEditorInfo()Landroid/view/inputmethod/EditorInfo;

    .line 6
    .line 7
    .line 8
    move-result-object v0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 v0, 0x0

    .line 11
    :goto_0
    iput-object v0, p0, Loki;->o:Landroid/view/inputmethod/EditorInfo;

    .line 12
    .line 13
    if-eqz p1, :cond_1

    .line 14
    .line 15
    if-nez v0, :cond_1

    .line 16
    .line 17
    new-instance p0, Ljava/lang/IllegalArgumentException;

    .line 18
    .line 19
    const-string p1, "A non-null EditorInfo is expected."

    .line 20
    .line 21
    invoke-direct {p0, p1}, Ljava/lang/IllegalArgumentException;-><init>(Ljava/lang/String;)V

    .line 22
    .line 23
    .line 24
    throw p0

    .line 25
    :cond_1
    iget-object p0, p0, Loki;->e:Lokd;

    .line 26
    .line 27
    invoke-interface {p0, p1, p2}, Lokd;->ab(Lpfs;Z)V

    .line 28
    .line 29
    .line 30
    return-void
.end method

.method private final aD()Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Loki;->aq()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 p0, 0x1

    .line 8
    goto :goto_0

    .line 9
    :cond_0
    sget-object v0, Loki;->a:Lxhg;

    .line 10
    .line 11
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 12
    .line 13
    .line 14
    move-result-object v0

    .line 15
    check-cast v0, Lxhd;

    .line 16
    .line 17
    sget-object v1, Lxii;->b:Lxii;

    .line 18
    .line 19
    invoke-interface {v0, v1}, Lxhd;->k(Lxii;)Lxhu;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Lxhd;

    .line 24
    .line 25
    const/16 v1, 0x449

    .line 26
    .line 27
    const-string v2, "ExtensionWrapper.java"

    .line 28
    .line 29
    const-string v3, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 30
    .line 31
    const-string v4, "checkIsActivatedExtension"

    .line 32
    .line 33
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 34
    .line 35
    .line 36
    move-result-object v0

    .line 37
    check-cast v0, Lxhd;

    .line 38
    .line 39
    iget-object v1, p0, Loki;->f:Ljava/lang/Class;

    .line 40
    .line 41
    iget-object p0, p0, Loki;->n:Lokc;

    .line 42
    .line 43
    iget-object p0, p0, Lokc;->h:Loki;

    .line 44
    .line 45
    const-string v2, "Extension %s is not activated, the current one is: %s."

    .line 46
    .line 47
    invoke-interface {v0, v2, v1, p0}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 48
    .line 49
    .line 50
    const/4 p0, 0x0

    .line 51
    :goto_0
    return p0
.end method

.method private final aE()Z
    .locals 5

    .line 1
    invoke-virtual {p0}, Loki;->ar()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Loki;->aq()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    sget-object v0, Loki;->a:Lxhg;

    .line 16
    .line 17
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    const/16 v1, 0x439

    .line 24
    .line 25
    const-string v2, "ExtensionWrapper.java"

    .line 26
    .line 27
    const-string v3, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 28
    .line 29
    const-string v4, "checkIsCurrentOpenableAndActivatedExtension"

    .line 30
    .line 31
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 32
    .line 33
    .line 34
    move-result-object v0

    .line 35
    check-cast v0, Lxhd;

    .line 36
    .line 37
    iget-object v1, p0, Loki;->f:Ljava/lang/Class;

    .line 38
    .line 39
    invoke-virtual {p0}, Loki;->aq()Z

    .line 40
    .line 41
    .line 42
    move-result v2

    .line 43
    invoke-static {v2}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 44
    .line 45
    .line 46
    move-result-object v2

    .line 47
    iget-object p0, p0, Loki;->n:Lokc;

    .line 48
    .line 49
    iget-object p0, p0, Lokc;->h:Loki;

    .line 50
    .line 51
    const-string v3, "%s is not the current activated extension, activated: %b, the current on is: %s."

    .line 52
    .line 53
    invoke-interface {v0, v3, v1, v2, p0}, Lxhd;->O(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    const/4 p0, 0x0

    .line 57
    :goto_0
    return p0
.end method


# virtual methods
.method public final A()Lpvz;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dJ()Lpvz;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final synthetic B()Lqge;
    .locals 0

    .line 1
    invoke-virtual {p0}, Loki;->C()Lqgf;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Lqgf;->a:Lqge;

    .line 8
    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final C()Lqgf;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->X()Lqgf;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final D()Lqhw;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dK()Lqhw;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final E()Lqxf;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dL()Lqxf;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final F()Lrrc;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dM()Lrrc;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final G(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 6

    .line 1
    iget-object v0, p0, Loki;->h:Lqkk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Loki;->c:Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 6
    .line 7
    iget-object v1, p0, Loki;->f:Ljava/lang/Class;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->b(Ljava/lang/Class;)Lqkk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0, p0}, Loki;->aB(Lqkk;Loki;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Loki;->h:Lqkk;

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    sget-object v0, Loki;->a:Lxhg;

    .line 21
    .line 22
    invoke-virtual {v0}, Lxgw;->c()Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object v0

    .line 26
    check-cast v0, Lxhd;

    .line 27
    .line 28
    const/16 v2, 0x406

    .line 29
    .line 30
    const-string v3, "ExtensionWrapper.java"

    .line 31
    .line 32
    const-string v4, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 33
    .line 34
    const-string v5, "getInstance"

    .line 35
    .line 36
    invoke-interface {v0, v4, v5, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object v0

    .line 40
    check-cast v0, Lxhd;

    .line 41
    .line 42
    const-string v2, "Load extension %s failed"

    .line 43
    .line 44
    invoke-interface {v0, v2, v1}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :cond_0
    iget-object v0, p0, Loki;->h:Lqkk;

    .line 48
    .line 49
    if-eqz v0, :cond_1

    .line 50
    .line 51
    invoke-virtual {p1, v0}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 52
    .line 53
    .line 54
    move-result v0

    .line 55
    if-eqz v0, :cond_1

    .line 56
    .line 57
    iget-object p0, p0, Loki;->h:Lqkk;

    .line 58
    .line 59
    invoke-virtual {p1, p0}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 60
    .line 61
    .line 62
    move-result-object p0

    .line 63
    goto :goto_0

    .line 64
    :cond_1
    const/4 p0, 0x0

    .line 65
    :goto_0
    return-object p0
.end method

.method public final H(Ljava/lang/Class;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Loki;->h:Lqkk;

    .line 2
    .line 3
    if-nez v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Loki;->c:Lcom/google/android/libraries/inputmethod/module/ModuleManager;

    .line 6
    .line 7
    iget-object v1, p0, Loki;->f:Ljava/lang/Class;

    .line 8
    .line 9
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/module/ModuleManager;->a(Ljava/lang/Class;)Lqkk;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    invoke-static {v0, p0}, Loki;->aB(Lqkk;Loki;)V

    .line 14
    .line 15
    .line 16
    iput-object v0, p0, Loki;->h:Lqkk;

    .line 17
    .line 18
    :cond_0
    if-eqz v0, :cond_1

    .line 19
    .line 20
    invoke-virtual {p1, v0}, Ljava/lang/Class;->isInstance(Ljava/lang/Object;)Z

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    if-eqz v0, :cond_1

    .line 25
    .line 26
    iget-object p0, p0, Loki;->h:Lqkk;

    .line 27
    .line 28
    invoke-virtual {p1, p0}, Ljava/lang/Class;->cast(Ljava/lang/Object;)Ljava/lang/Object;

    .line 29
    .line 30
    .line 31
    move-result-object p0

    .line 32
    goto :goto_0

    .line 33
    :cond_1
    const/4 p0, 0x0

    .line 34
    :goto_0
    return-object p0
.end method

.method public final I()Ljava/util/List;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dO()Ljava/util/List;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final K(Lqgi;Lpnu;)V
    .locals 2

    .line 1
    const-string p0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Loki;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0x2a4

    .line 15
    .line 16
    const-string p2, "ExtensionWrapper.java"

    .line 17
    .line 18
    const-string v0, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 19
    .line 20
    const-string v1, "addKeyboardViewSwitchAnimator"

    .line 21
    .line 22
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "Unexpected method call."

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final L()V
    .locals 2

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Loki;->o:Landroid/view/inputmethod/EditorInfo;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    iget-boolean v0, p0, Loki;->m:Z

    .line 17
    .line 18
    if-nez v0, :cond_0

    .line 19
    .line 20
    const/4 v0, 0x0

    .line 21
    const/4 v1, 0x0

    .line 22
    invoke-direct {p0, v0, v1}, Loki;->aC(Lpfs;Z)V

    .line 23
    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final M()V
    .locals 3

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    invoke-virtual {p0}, Loki;->au()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_1

    .line 17
    .line 18
    iget-object v0, p0, Loki;->n:Lokc;

    .line 19
    .line 20
    const/4 v1, 0x0

    .line 21
    iput-object v1, v0, Lokc;->k:Loki;

    .line 22
    .line 23
    iput-object v1, v0, Lokc;->l:Lojw;

    .line 24
    .line 25
    invoke-virtual {v0, p0}, Lokc;->f(Loki;)V

    .line 26
    .line 27
    .line 28
    invoke-virtual {v0, p0}, Lokc;->g(Loki;)V

    .line 29
    .line 30
    .line 31
    iget-object v2, v0, Lokc;->h:Loki;

    .line 32
    .line 33
    if-nez v2, :cond_0

    .line 34
    .line 35
    iget-object v2, v0, Lokc;->i:Loki;

    .line 36
    .line 37
    if-nez v2, :cond_0

    .line 38
    .line 39
    const/4 v2, 0x1

    .line 40
    invoke-virtual {v0, v1, v2}, Lokc;->s(Landroid/view/View;Z)V

    .line 41
    .line 42
    .line 43
    :cond_0
    invoke-virtual {v0, p0}, Lokc;->e(Loki;)V

    .line 44
    .line 45
    .line 46
    goto :goto_0

    .line 47
    :cond_1
    invoke-virtual {p0}, Loki;->S()V

    .line 48
    .line 49
    .line 50
    :cond_2
    :goto_0
    return-void
.end method

.method final N()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Loki;->au()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Loki;->aq()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Loki;->s()Lokn;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-interface {p0}, Lokn;->y()V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final O(Lojj;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Lokd;->dQ(Lojj;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method final Q()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Loki;->l:Z

    .line 3
    .line 4
    return-void
.end method

.method public final R()V
    .locals 4

    .line 1
    invoke-virtual {p0}, Loki;->ar()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    const/4 v1, 0x0

    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-boolean v0, p0, Loki;->k:Z

    .line 10
    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    iget-object v0, p0, Loki;->n:Lokc;

    .line 14
    .line 15
    const/4 v3, 0x1

    .line 16
    invoke-virtual {v0, v2, v3}, Lokc;->s(Landroid/view/View;Z)V

    .line 17
    .line 18
    .line 19
    iput-boolean v1, p0, Loki;->k:Z

    .line 20
    .line 21
    :cond_0
    iget-object v0, p0, Loki;->o:Landroid/view/inputmethod/EditorInfo;

    .line 22
    .line 23
    if-eqz v0, :cond_1

    .line 24
    .line 25
    invoke-direct {p0, v2, v1}, Loki;->aC(Lpfs;Z)V

    .line 26
    .line 27
    .line 28
    :cond_1
    return-void
.end method

.method final S()V
    .locals 5

    .line 1
    invoke-virtual {p0}, Loki;->aq()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    sget-object v0, Loki;->a:Lxhg;

    .line 8
    .line 9
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    check-cast v0, Lxhd;

    .line 14
    .line 15
    const/16 v1, 0x10b

    .line 16
    .line 17
    const-string v2, "ExtensionWrapper.java"

    .line 18
    .line 19
    const-string v3, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 20
    .line 21
    const-string v4, "onDeactivate"

    .line 22
    .line 23
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    check-cast v0, Lxhd;

    .line 28
    .line 29
    iget-object p0, p0, Loki;->f:Ljava/lang/Class;

    .line 30
    .line 31
    const-string v1, "Extension %s is not activated yet."

    .line 32
    .line 33
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 34
    .line 35
    .line 36
    goto :goto_0

    .line 37
    :cond_0
    invoke-virtual {p0}, Loki;->q()Lokk;

    .line 38
    .line 39
    .line 40
    move-result-object v0

    .line 41
    if-eqz v0, :cond_1

    .line 42
    .line 43
    new-instance v1, Lokf;

    .line 44
    .line 45
    invoke-direct {v1, v0}, Lokf;-><init>(Lokk;)V

    .line 46
    .line 47
    .line 48
    const/4 v2, 0x2

    .line 49
    invoke-virtual {p0, v1, v0, v2}, Loki;->az(Lokh;Lokk;I)Z

    .line 50
    .line 51
    .line 52
    :cond_1
    const/4 v1, 0x0

    .line 53
    iput-object v1, p0, Loki;->i:Lojw;

    .line 54
    .line 55
    instance-of v1, v0, Lojl;

    .line 56
    .line 57
    if-eqz v1, :cond_2

    .line 58
    .line 59
    move-object v1, v0

    .line 60
    check-cast v1, Lojl;

    .line 61
    .line 62
    invoke-virtual {p0, v1}, Loki;->ak(Lojl;)V

    .line 63
    .line 64
    .line 65
    :cond_2
    instance-of v1, v0, Lojm;

    .line 66
    .line 67
    if-eqz v1, :cond_3

    .line 68
    .line 69
    check-cast v0, Lojm;

    .line 70
    .line 71
    invoke-virtual {p0, v0}, Loki;->al(Lojm;)V

    .line 72
    .line 73
    .line 74
    :cond_3
    invoke-virtual {p0}, Loki;->R()V

    .line 75
    .line 76
    .line 77
    invoke-virtual {p0}, Loki;->ar()Z

    .line 78
    .line 79
    .line 80
    move-result v0

    .line 81
    if-eqz v0, :cond_4

    .line 82
    .line 83
    iget-boolean v0, p0, Loki;->k:Z

    .line 84
    .line 85
    if-eqz v0, :cond_4

    .line 86
    .line 87
    invoke-virtual {p0}, Loki;->aj()V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Loki;->e:Lokd;

    .line 91
    .line 92
    invoke-interface {p0}, Lokd;->dD()Lokq;

    .line 93
    .line 94
    .line 95
    move-result-object p0

    .line 96
    if-eqz p0, :cond_4

    .line 97
    .line 98
    const/4 v0, 0x0

    .line 99
    invoke-interface {p0, v0}, Lokq;->f(I)V

    .line 100
    .line 101
    .line 102
    :cond_4
    :goto_0
    return-void
.end method

.method public final T(JJ)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Loki;->r()Lokk;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0, p1, p2, p3, p4}, Lokk;->gd(JJ)V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method

.method public final U(Lqgi;)V
    .locals 2

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Loki;->aE()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    invoke-virtual {p0}, Loki;->s()Lokn;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    invoke-interface {v0}, Lokn;->D()Lpnp;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    if-eqz v0, :cond_0

    .line 23
    .line 24
    iget-object v1, p0, Loki;->n:Lokc;

    .line 25
    .line 26
    invoke-interface {v0, p1}, Lpnp;->eW(Lqgi;)Landroid/view/View;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iget-boolean p0, p0, Loki;->p:Z

    .line 31
    .line 32
    invoke-virtual {v1, p1, p0}, Lokc;->s(Landroid/view/View;Z)V

    .line 33
    .line 34
    .line 35
    :cond_0
    return-void
.end method

.method final V(Landroid/view/inputmethod/EditorInfo;Z)V
    .locals 1

    .line 1
    invoke-virtual {p0}, Loki;->r()Lokk;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-interface {v0, p1, p2}, Lokk;->k(Landroid/view/inputmethod/EditorInfo;Z)V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-object p2, p0, Loki;->o:Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    if-eq p2, p1, :cond_1

    .line 13
    .line 14
    const/4 p1, 0x0

    .line 15
    iput-object p1, p0, Loki;->o:Landroid/view/inputmethod/EditorInfo;

    .line 16
    .line 17
    iput-object p1, p0, Loki;->j:Lpfs;

    .line 18
    .line 19
    :cond_1
    return-void
.end method

.method final W()V
    .locals 1

    .line 1
    invoke-virtual {p0}, Loki;->au()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Loki;->aq()Z

    .line 8
    .line 9
    .line 10
    move-result v0

    .line 11
    if-eqz v0, :cond_0

    .line 12
    .line 13
    invoke-virtual {p0}, Loki;->s()Lokn;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    if-eqz p0, :cond_0

    .line 18
    .line 19
    invoke-interface {p0}, Lokn;->W()V

    .line 20
    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final X()V
    .locals 5

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Loki;->e:Lokd;

    .line 13
    .line 14
    invoke-interface {p0}, Lokd;->Y()V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object v0, Loki;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object v0

    .line 24
    check-cast v0, Lxhd;

    .line 25
    .line 26
    const/16 v1, 0x3f0

    .line 27
    .line 28
    const-string v2, "ExtensionWrapper.java"

    .line 29
    .line 30
    const-string v3, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 31
    .line 32
    const-string v4, "reactivateKeyboard"

    .line 33
    .line 34
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object v0

    .line 38
    check-cast v0, Lxhd;

    .line 39
    .line 40
    iget-object p0, p0, Loki;->f:Ljava/lang/Class;

    .line 41
    .line 42
    const-string v1, "%s is not activate"

    .line 43
    .line 44
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method public final Y(Lojl;I)V
    .locals 2

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object v0, p0, Loki;->n:Lokc;

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Lokc;->t(Lojl;)V

    .line 15
    .line 16
    .line 17
    new-instance v1, Lokb;

    .line 18
    .line 19
    invoke-direct {v1, p1, p0, p2}, Lokb;-><init>(Lojl;Loki;I)V

    .line 20
    .line 21
    .line 22
    iget-object p0, v0, Lokc;->f:Ljava/util/Map;

    .line 23
    .line 24
    invoke-interface {p0, p1, v1}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    iget-object p0, v0, Lokc;->d:Ljava/util/TreeSet;

    .line 28
    .line 29
    invoke-virtual {p0, v1}, Ljava/util/TreeSet;->add(Ljava/lang/Object;)Z

    .line 30
    .line 31
    .line 32
    invoke-static {p0}, Lwyx;->n(Ljava/util/Collection;)Lwyx;

    .line 33
    .line 34
    .line 35
    move-result-object p0

    .line 36
    iput-object p0, v0, Lokc;->e:Lwyx;

    .line 37
    .line 38
    :cond_0
    return-void
.end method

.method public final Z(Lqxg;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Lokd;->dW(Lqxg;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final a(Lpou;Landroid/view/ViewGroup;I)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;
    .locals 0

    .line 1
    const-string p1, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p1}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->T()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-nez p2, :cond_0

    .line 13
    .line 14
    new-instance p2, Landroid/widget/FrameLayout;

    .line 15
    .line 16
    invoke-direct {p2, p0}, Landroid/widget/FrameLayout;-><init>(Landroid/content/Context;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    invoke-static {p0}, Landroid/view/LayoutInflater;->from(Landroid/content/Context;)Landroid/view/LayoutInflater;

    .line 20
    .line 21
    .line 22
    move-result-object p0

    .line 23
    const/4 p1, 0x0

    .line 24
    invoke-virtual {p0, p3, p2, p1}, Landroid/view/LayoutInflater;->inflate(ILandroid/view/ViewGroup;Z)Landroid/view/View;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;

    .line 29
    .line 30
    return-object p0
.end method

.method public final aA()V
    .locals 3

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Loki;->n:Lokc;

    .line 7
    .line 8
    iget-boolean v1, v0, Lokc;->m:Z

    .line 9
    .line 10
    if-eqz v1, :cond_0

    .line 11
    .line 12
    sget-object v1, Lojw;->a:Lojw;

    .line 13
    .line 14
    const/4 v2, 0x0

    .line 15
    invoke-virtual {v0, p0, v1, v2}, Lokc;->w(Loki;Lojw;Ljava/util/Map;)Z

    .line 16
    .line 17
    .line 18
    :cond_0
    return-void
.end method

.method public final aa(Lqgi;Lpnu;)V
    .locals 2

    .line 1
    const-string p0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Loki;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0x2ab

    .line 15
    .line 16
    const-string p2, "ExtensionWrapper.java"

    .line 17
    .line 18
    const-string v0, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 19
    .line 20
    const-string v1, "removeKeyboardViewSwitchAnimator"

    .line 21
    .line 22
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "Unexpected method call."

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final ab(IZ)V
    .locals 2

    .line 1
    const-string p0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Loki;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0x329

    .line 15
    .line 16
    const-string p2, "ExtensionWrapper.java"

    .line 17
    .line 18
    const-string v0, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 19
    .line 20
    const-string v1, "requestCandidates"

    .line 21
    .line 22
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "Unexpected method call."

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final ac(Lqge;Lpdx;)V
    .locals 3

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Loki;->e:Lokd;

    .line 13
    .line 14
    invoke-interface {p0, p1, p2}, Lokd;->Z(Lqge;Lpdx;)V

    .line 15
    .line 16
    .line 17
    goto :goto_0

    .line 18
    :cond_0
    sget-object p1, Loki;->a:Lxhg;

    .line 19
    .line 20
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    check-cast p1, Lxhd;

    .line 25
    .line 26
    const/16 p2, 0x3b6

    .line 27
    .line 28
    const-string v0, "ExtensionWrapper.java"

    .line 29
    .line 30
    const-string v1, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 31
    .line 32
    const-string v2, "requestKeyboard"

    .line 33
    .line 34
    invoke-interface {p1, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 35
    .line 36
    .line 37
    move-result-object p1

    .line 38
    check-cast p1, Lxhd;

    .line 39
    .line 40
    iget-object p0, p0, Loki;->f:Ljava/lang/Class;

    .line 41
    .line 42
    const-string p2, "%s is not activate"

    .line 43
    .line 44
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 45
    .line 46
    .line 47
    :goto_0
    return-void
.end method

.method public final ad(Lozm;Z)V
    .locals 2

    .line 1
    const-string p0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Loki;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0x311

    .line 15
    .line 16
    const-string p2, "ExtensionWrapper.java"

    .line 17
    .line 18
    const-string v0, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 19
    .line 20
    const-string v1, "selectTextCandidate"

    .line 21
    .line 22
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "Unexpected method call."

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    return-void
.end method

.method public final ae(Landroid/view/View;Z)V
    .locals 5

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    invoke-virtual {p0}, Loki;->au()Z

    .line 13
    .line 14
    .line 15
    move-result v0

    .line 16
    if-eqz v0, :cond_2

    .line 17
    .line 18
    iget-object v0, p0, Loki;->n:Lokc;

    .line 19
    .line 20
    iget-object v1, v0, Lokc;->i:Loki;

    .line 21
    .line 22
    if-ne v1, p0, :cond_2

    .line 23
    .line 24
    if-eq v1, p0, :cond_0

    .line 25
    .line 26
    sget-object v0, Lokc;->a:Lxhg;

    .line 27
    .line 28
    invoke-virtual {v0}, Lxgw;->d()Lxhu;

    .line 29
    .line 30
    .line 31
    move-result-object v0

    .line 32
    check-cast v0, Lxhd;

    .line 33
    .line 34
    const/16 v1, 0x442

    .line 35
    .line 36
    const-string v2, "ExtensionManager.java"

    .line 37
    .line 38
    const-string v3, "com/google/android/libraries/inputmethod/extension/ExtensionManager"

    .line 39
    .line 40
    const-string v4, "setCurrentOpenableExtensionWrapper"

    .line 41
    .line 42
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 43
    .line 44
    .line 45
    move-result-object v0

    .line 46
    check-cast v0, Lxhd;

    .line 47
    .line 48
    const-string v1, "%s is not the pending openable extension"

    .line 49
    .line 50
    invoke-interface {v0, v1, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 51
    .line 52
    .line 53
    goto :goto_0

    .line 54
    :cond_0
    const/4 v1, 0x0

    .line 55
    iput-object v1, v0, Lokc;->i:Loki;

    .line 56
    .line 57
    iget-object v1, v0, Lokc;->h:Loki;

    .line 58
    .line 59
    iput-object v1, v0, Lokc;->j:Loki;

    .line 60
    .line 61
    if-eqz v1, :cond_1

    .line 62
    .line 63
    invoke-virtual {v1}, Loki;->S()V

    .line 64
    .line 65
    .line 66
    :cond_1
    iput-object p0, v0, Lokc;->h:Loki;

    .line 67
    .line 68
    iget-object v0, p0, Loki;->f:Ljava/lang/Class;

    .line 69
    .line 70
    invoke-virtual {p0}, Loki;->p()Lojw;

    .line 71
    .line 72
    .line 73
    move-result-object v1

    .line 74
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 75
    .line 76
    .line 77
    move-result-object v2

    .line 78
    new-instance v3, Lojy;

    .line 79
    .line 80
    invoke-direct {v3, v0, v1}, Lojy;-><init>(Ljava/lang/Class;Lojw;)V

    .line 81
    .line 82
    .line 83
    const-string v0, "CurrentOpenableExtensionNotification.notifyExtensionOpened->NotificationCenter.notify"

    .line 84
    .line 85
    invoke-static {v0}, Landroid/os/Trace;->beginSection(Ljava/lang/String;)V

    .line 86
    .line 87
    .line 88
    :try_start_0
    invoke-virtual {v2, v3}, Lqpm;->k(Lqph;)Z
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 89
    .line 90
    .line 91
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 92
    .line 93
    .line 94
    goto :goto_0

    .line 95
    :catchall_0
    move-exception p0

    .line 96
    invoke-static {}, Landroid/os/Trace;->endSection()V

    .line 97
    .line 98
    .line 99
    throw p0

    .line 100
    :cond_2
    :goto_0
    invoke-direct {p0}, Loki;->aE()Z

    .line 101
    .line 102
    .line 103
    move-result v0

    .line 104
    if-eqz v0, :cond_5

    .line 105
    .line 106
    iput-boolean p2, p0, Loki;->p:Z

    .line 107
    .line 108
    iget-object v0, p0, Loki;->n:Lokc;

    .line 109
    .line 110
    invoke-virtual {v0, p1, p2}, Lokc;->s(Landroid/view/View;Z)V

    .line 111
    .line 112
    .line 113
    iget-boolean p2, p0, Loki;->k:Z

    .line 114
    .line 115
    const/4 v0, 0x0

    .line 116
    if-eqz p2, :cond_3

    .line 117
    .line 118
    if-nez p1, :cond_3

    .line 119
    .line 120
    invoke-virtual {p0}, Loki;->aj()V

    .line 121
    .line 122
    .line 123
    iget-object p2, p0, Loki;->e:Lokd;

    .line 124
    .line 125
    invoke-interface {p2}, Lokd;->dD()Lokq;

    .line 126
    .line 127
    .line 128
    move-result-object p2

    .line 129
    if-eqz p2, :cond_3

    .line 130
    .line 131
    invoke-interface {p2, v0}, Lokq;->f(I)V

    .line 132
    .line 133
    .line 134
    :cond_3
    if-eqz p1, :cond_4

    .line 135
    .line 136
    const/4 v0, 0x1

    .line 137
    :cond_4
    iput-boolean v0, p0, Loki;->k:Z

    .line 138
    .line 139
    :cond_5
    return-void
.end method

.method public final af(Z)V
    .locals 4

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_1

    .line 11
    .line 12
    iget-object p0, p0, Loki;->e:Lokd;

    .line 13
    .line 14
    invoke-interface {p0}, Lokd;->V()Lokj;

    .line 15
    .line 16
    .line 17
    move-result-object p0

    .line 18
    check-cast p0, Lpks;

    .line 19
    .line 20
    iput-boolean p1, p0, Lpks;->g:Z

    .line 21
    .line 22
    iget-object v0, p0, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 23
    .line 24
    if-eqz v0, :cond_2

    .line 25
    .line 26
    iget-boolean p0, p0, Lpks;->f:Z

    .line 27
    .line 28
    const/16 v1, 0x8

    .line 29
    .line 30
    if-eqz p0, :cond_0

    .line 31
    .line 32
    if-eqz p1, :cond_0

    .line 33
    .line 34
    const/4 v1, 0x0

    .line 35
    :cond_0
    invoke-virtual {v0, v1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;->setVisibility(I)V

    .line 36
    .line 37
    .line 38
    goto :goto_0

    .line 39
    :cond_1
    sget-object p1, Loki;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Lxhd;

    .line 46
    .line 47
    const/16 v0, 0x3ca

    .line 48
    .line 49
    const-string v1, "ExtensionWrapper.java"

    .line 50
    .line 51
    const-string v2, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 52
    .line 53
    const-string v3, "setExtensionViewVisibility"

    .line 54
    .line 55
    invoke-interface {p1, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Lxhd;

    .line 60
    .line 61
    iget-object p0, p0, Loki;->f:Ljava/lang/Class;

    .line 62
    .line 63
    const-string v0, "%s is not activate"

    .line 64
    .line 65
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 66
    .line 67
    .line 68
    :cond_2
    :goto_0
    return-void
.end method

.method public final ag(Z)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Loki;->aE()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iput-boolean p1, p0, Loki;->p:Z

    .line 13
    .line 14
    iget-object p0, p0, Loki;->e:Lokd;

    .line 15
    .line 16
    invoke-interface {p0}, Lokd;->V()Lokj;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    check-cast p0, Lpks;

    .line 21
    .line 22
    iput-boolean p1, p0, Lpks;->h:Z

    .line 23
    .line 24
    sget-object p1, Lqgi;->a:Lqgi;

    .line 25
    .line 26
    invoke-virtual {p0, p1}, Lpks;->h(Lqgi;)V

    .line 27
    .line 28
    .line 29
    :cond_0
    return-void
.end method

.method public final ah(Lqgi;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final ai(ZLqgi;)V
    .locals 3

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Loki;->e:Lokd;

    .line 13
    .line 14
    xor-int/lit8 p1, p1, 0x1

    .line 15
    .line 16
    invoke-interface {p0}, Lokd;->V()Lokj;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-virtual {p2}, Lqgi;->ordinal()I

    .line 21
    .line 22
    .line 23
    move-result v0

    .line 24
    check-cast p0, Lpks;

    .line 25
    .line 26
    iget-object v1, p0, Lpks;->i:[Z

    .line 27
    .line 28
    aput-boolean p1, v1, v0

    .line 29
    .line 30
    invoke-virtual {p0, p2}, Lpks;->h(Lqgi;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    sget-object p1, Loki;->a:Lxhg;

    .line 35
    .line 36
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 37
    .line 38
    .line 39
    move-result-object p1

    .line 40
    check-cast p1, Lxhd;

    .line 41
    .line 42
    const/16 p2, 0x3c0

    .line 43
    .line 44
    const-string v0, "ExtensionWrapper.java"

    .line 45
    .line 46
    const-string v1, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 47
    .line 48
    const-string v2, "setKeyboardViewVisibility"

    .line 49
    .line 50
    invoke-interface {p1, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 51
    .line 52
    .line 53
    move-result-object p1

    .line 54
    check-cast p1, Lxhd;

    .line 55
    .line 56
    iget-object p0, p0, Loki;->f:Ljava/lang/Class;

    .line 57
    .line 58
    const-string p2, "%s is not activate"

    .line 59
    .line 60
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 61
    .line 62
    .line 63
    :goto_0
    return-void
.end method

.method public final aj()V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Loki;->aD()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Loki;->e:Lokd;

    .line 13
    .line 14
    invoke-interface {p0}, Lokd;->aa()V

    .line 15
    .line 16
    .line 17
    :cond_0
    return-void
.end method

.method public final ak(Lojl;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->n:Lokc;

    .line 7
    .line 8
    invoke-virtual {p0, p1}, Lokc;->t(Lojl;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final al(Lojm;)V
    .locals 2

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->n:Lokc;

    .line 7
    .line 8
    iget-object v0, p0, Lokc;->g:Lwze;

    .line 9
    .line 10
    invoke-virtual {v0, p1}, Lwze;->containsKey(Ljava/lang/Object;)Z

    .line 11
    .line 12
    .line 13
    move-result v0

    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    new-instance v0, Ljava/util/LinkedHashMap;

    .line 17
    .line 18
    iget-object v1, p0, Lokc;->g:Lwze;

    .line 19
    .line 20
    invoke-direct {v0, v1}, Ljava/util/LinkedHashMap;-><init>(Ljava/util/Map;)V

    .line 21
    .line 22
    .line 23
    invoke-interface {v0, p1}, Ljava/util/Map;->remove(Ljava/lang/Object;)Ljava/lang/Object;

    .line 24
    .line 25
    .line 26
    invoke-static {v0}, Lwze;->i(Ljava/util/Map;)Lwze;

    .line 27
    .line 28
    .line 29
    move-result-object p1

    .line 30
    iput-object p1, p0, Lokc;->g:Lwze;

    .line 31
    .line 32
    :cond_0
    return-void
.end method

.method public final am(Lqxg;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Lokd;->eb(Lqxg;)V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public final an(Lpfs;Z)V
    .locals 3

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-direct {p0}, Loki;->aD()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_2

    .line 11
    .line 12
    if-nez p1, :cond_0

    .line 13
    .line 14
    iget-object v0, p0, Loki;->o:Landroid/view/inputmethod/EditorInfo;

    .line 15
    .line 16
    if-eqz v0, :cond_0

    .line 17
    .line 18
    iget-boolean v0, p0, Loki;->m:Z

    .line 19
    .line 20
    if-eqz v0, :cond_0

    .line 21
    .line 22
    iget-object p1, p0, Loki;->j:Lpfs;

    .line 23
    .line 24
    if-eqz p1, :cond_2

    .line 25
    .line 26
    invoke-interface {p1}, Lpfs;->dU()V

    .line 27
    .line 28
    .line 29
    const/4 p1, 0x0

    .line 30
    iput-object p1, p0, Loki;->j:Lpfs;

    .line 31
    .line 32
    goto :goto_0

    .line 33
    :cond_0
    if-nez p1, :cond_1

    .line 34
    .line 35
    iget-object v0, p0, Loki;->o:Landroid/view/inputmethod/EditorInfo;

    .line 36
    .line 37
    if-nez v0, :cond_1

    .line 38
    .line 39
    sget-object p1, Loki;->a:Lxhg;

    .line 40
    .line 41
    invoke-virtual {p1}, Lxgw;->d()Lxhu;

    .line 42
    .line 43
    .line 44
    move-result-object p1

    .line 45
    check-cast p1, Lxhd;

    .line 46
    .line 47
    const/16 p2, 0x210

    .line 48
    .line 49
    const-string v0, "ExtensionWrapper.java"

    .line 50
    .line 51
    const-string v1, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 52
    .line 53
    const-string v2, "updateInputConnectionProvider"

    .line 54
    .line 55
    invoke-interface {p1, v1, v2, p2, v0}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 56
    .line 57
    .line 58
    move-result-object p1

    .line 59
    check-cast p1, Lxhd;

    .line 60
    .line 61
    const-string p2, "%s cannot clear focus not owned by itself."

    .line 62
    .line 63
    invoke-interface {p1, p2, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 64
    .line 65
    .line 66
    goto :goto_0

    .line 67
    :cond_1
    invoke-direct {p0, p1, p2}, Loki;->aC(Lpfs;Z)V

    .line 68
    .line 69
    .line 70
    :cond_2
    :goto_0
    return-void
.end method

.method public final ao(Lpvj;)V
    .locals 0

    .line 1
    iget-object p0, p0, Loki;->e:Lokd;

    .line 2
    .line 3
    invoke-interface {p0, p1}, Lokd;->G(Lpvj;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final ap()Z
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->I()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public final aq()Z
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->i:Lojw;

    .line 7
    .line 8
    if-eqz p0, :cond_0

    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p0, 0x0

    .line 13
    :goto_0
    return p0
.end method

.method public final ar()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Loki;->au()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Loki;->n:Lokc;

    .line 8
    .line 9
    iget-object v0, v0, Lokc;->h:Loki;

    .line 10
    .line 11
    if-ne v0, p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final as()Z
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->isFullscreenMode()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public final at()Z
    .locals 0

    .line 1
    const-string p0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    return p0
.end method

.method public final au()Z
    .locals 1

    .line 1
    iget p0, p0, Loki;->g:I

    .line 2
    .line 3
    const/4 v0, 0x3

    .line 4
    if-ne p0, v0, :cond_0

    .line 5
    .line 6
    const/4 p0, 0x1

    .line 7
    goto :goto_0

    .line 8
    :cond_0
    const/4 p0, 0x0

    .line 9
    :goto_0
    return p0
.end method

.method public final av(Lqge;)Z
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Lokd;->ac(Lqge;)Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method final aw()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Loki;->r()Lokk;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    if-eqz p0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0}, Lokk;->n()Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    if-eqz p0, :cond_0

    .line 12
    .line 13
    const/4 p0, 0x1

    .line 14
    goto :goto_0

    .line 15
    :cond_0
    const/4 p0, 0x0

    .line 16
    :goto_0
    return p0
.end method

.method public final ax(Lqge;Lqgi;)Z
    .locals 2

    .line 1
    const-string p0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p0, Loki;->a:Lxhg;

    .line 7
    .line 8
    invoke-virtual {p0}, Lxgw;->c()Lxhu;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    check-cast p0, Lxhd;

    .line 13
    .line 14
    const/16 p1, 0x2dc

    .line 15
    .line 16
    const-string p2, "ExtensionWrapper.java"

    .line 17
    .line 18
    const-string v0, "com/google/android/libraries/inputmethod/extension/ExtensionWrapper"

    .line 19
    .line 20
    const-string v1, "shouldShowKeyboardView"

    .line 21
    .line 22
    invoke-interface {p0, v0, v1, p1, p2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 23
    .line 24
    .line 25
    move-result-object p0

    .line 26
    check-cast p0, Lxhd;

    .line 27
    .line 28
    const-string p1, "Unexpected method call."

    .line 29
    .line 30
    invoke-interface {p0, p1}, Lxhd;->t(Ljava/lang/String;)V

    .line 31
    .line 32
    .line 33
    const/4 p0, 0x0

    .line 34
    return p0
.end method

.method public final ay()Z
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->N()Z

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public final az(Lokh;Lokk;I)Z
    .locals 4

    .line 1
    instance-of v0, p2, Loko;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    check-cast p2, Loko;

    .line 6
    .line 7
    invoke-interface {p2, p3}, Loko;->aa(I)Lqif;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 p2, 0x0

    .line 13
    :goto_0
    if-nez p2, :cond_1

    .line 14
    .line 15
    invoke-interface {p1}, Lokh;->a()Z

    .line 16
    .line 17
    .line 18
    move-result p0

    .line 19
    goto :goto_1

    .line 20
    :cond_1
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 21
    .line 22
    .line 23
    move-result-wide v0

    .line 24
    invoke-interface {p1}, Lokh;->a()Z

    .line 25
    .line 26
    .line 27
    move-result p1

    .line 28
    iget-object p0, p0, Loki;->d:Lqhw;

    .line 29
    .line 30
    invoke-static {}, Landroid/os/SystemClock;->elapsedRealtime()J

    .line 31
    .line 32
    .line 33
    move-result-wide v2

    .line 34
    sub-long/2addr v2, v0

    .line 35
    invoke-interface {p0, p2, v2, v3}, Lqhw;->p(Lqif;J)V

    .line 36
    .line 37
    .line 38
    move p0, p1

    .line 39
    :goto_1
    return p0
.end method

.method public final b(Lnzf;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dC()Lnzh;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0, p1}, Lnzh;->b(Lnzf;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final c(Lnzf;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dC()Lnzh;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0, p1}, Lnzh;->c(Lnzf;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final d(Lnzf;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dC()Lnzh;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0, p1}, Lnzh;->d(Lnzf;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final dB()Lmrd;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dB()Lmrd;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    if-nez p0, :cond_0

    .line 13
    .line 14
    sget-object p0, Lmrd;->c:Lmrd;

    .line 15
    .line 16
    :cond_0
    return-object p0
.end method

.method public final dD()Lokq;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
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

.method public final e()F
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->a()F

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public final ea(Lngt;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->n:Lokc;

    .line 7
    .line 8
    iget-object p0, p0, Lokc;->b:Lokd;

    .line 9
    .line 10
    invoke-interface {p0, p1}, Lokd;->ea(Lngt;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final eh(Lngt;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Loki;->aq()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-eqz v0, :cond_0

    .line 11
    .line 12
    iget-object p0, p0, Loki;->n:Lokc;

    .line 13
    .line 14
    iget-object p0, p0, Lokc;->b:Lokd;

    .line 15
    .line 16
    invoke-interface {p0, p1}, Lokd;->eh(Lngt;)V

    .line 17
    .line 18
    .line 19
    :cond_0
    return-void
.end method

.method public final f()I
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->b()I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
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

.method public final h()I
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->S()I

    .line 9
    .line 10
    .line 11
    move-result p0

    .line 12
    return p0
.end method

.method public final hn(Lnzf;)V
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dC()Lnzh;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0, p1}, Lnzh;->hn(Lnzf;)V

    .line 13
    .line 14
    .line 15
    return-void
.end method

.method public final synthetic i()J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    return-wide v0
.end method

.method public final j()Landroid/content/Context;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->T()Landroid/content/Context;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final k()Landroid/view/View;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->V()Lokj;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Lokj;->d()Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final l()Landroid/view/View;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->V()Lokj;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    invoke-interface {p0}, Lokj;->a()Landroid/view/View;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    return-object p0
.end method

.method public final m(Lqgi;Z)Landroid/view/ViewGroup;
    .locals 0

    .line 1
    const-string p2, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p2}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    sget-object p2, Lqgi;->a:Lqgi;

    .line 7
    .line 8
    if-ne p1, p2, :cond_0

    .line 9
    .line 10
    iget-object p0, p0, Loki;->e:Lokd;

    .line 11
    .line 12
    invoke-interface {p0}, Lokd;->V()Lokj;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    check-cast p0, Lpks;

    .line 17
    .line 18
    iget-object p0, p0, Lpks;->e:Lcom/google/android/libraries/inputmethod/keyboard/impl/KeyboardViewHolder;

    .line 19
    .line 20
    goto :goto_0

    .line 21
    :cond_0
    const/4 p0, 0x0

    .line 22
    :goto_0
    return-object p0
.end method

.method public final n()Landroid/view/inputmethod/EditorInfo;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->U()Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final o()Landroid/view/inputmethod/EditorInfo;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dA()Landroid/view/inputmethod/EditorInfo;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method final p()Lojw;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->i:Lojw;

    .line 7
    .line 8
    return-object p0
.end method

.method public final q()Lokk;
    .locals 1

    .line 1
    const-class v0, Lokk;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Loki;->G(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lokk;

    .line 8
    .line 9
    return-object p0
.end method

.method public final r()Lokk;
    .locals 1

    .line 1
    const-class v0, Lokk;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Loki;->H(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lokk;

    .line 8
    .line 9
    return-object p0
.end method

.method public final s()Lokn;
    .locals 1

    .line 1
    const-class v0, Lokn;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Loki;->G(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lokn;

    .line 8
    .line 9
    return-object p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t()Lokn;
    .locals 1

    .line 1
    const-class v0, Lokn;

    .line 2
    .line 3
    invoke-virtual {p0, v0}, Loki;->H(Ljava/lang/Class;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Lokn;

    .line 8
    .line 9
    return-object p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 9

    .line 1
    sget-object v0, Ljava/util/Locale;->US:Ljava/util/Locale;

    .line 2
    .line 3
    iget-object v1, p0, Loki;->h:Lqkk;

    .line 4
    .line 5
    if-eqz v1, :cond_0

    .line 6
    .line 7
    invoke-interface {v1}, Lqkk;->getDumpableTag()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    const/4 v1, 0x0

    .line 13
    :goto_0
    iget v2, p0, Loki;->g:I

    .line 14
    .line 15
    const/4 v3, 0x3

    .line 16
    const/4 v4, 0x2

    .line 17
    if-eq v2, v4, :cond_2

    .line 18
    .line 19
    if-eq v2, v3, :cond_1

    .line 20
    .line 21
    const-string v2, "BASIC"

    .line 22
    .line 23
    goto :goto_1

    .line 24
    :cond_1
    const-string v2, "OPENABLE"

    .line 25
    .line 26
    goto :goto_1

    .line 27
    :cond_2
    const-string v2, "BASIC_EVENT_CONSUMER"

    .line 28
    .line 29
    :goto_1
    iget-object v5, p0, Loki;->i:Lojw;

    .line 30
    .line 31
    iget-object v6, p0, Loki;->f:Ljava/lang/Class;

    .line 32
    .line 33
    iget-object p0, p0, Loki;->h:Lqkk;

    .line 34
    .line 35
    const/4 v7, 0x5

    .line 36
    new-array v7, v7, [Ljava/lang/Object;

    .line 37
    .line 38
    const/4 v8, 0x0

    .line 39
    aput-object v1, v7, v8

    .line 40
    .line 41
    const/4 v1, 0x1

    .line 42
    aput-object v2, v7, v1

    .line 43
    .line 44
    aput-object v5, v7, v4

    .line 45
    .line 46
    aput-object v6, v7, v3

    .line 47
    .line 48
    const/4 v1, 0x4

    .line 49
    aput-object p0, v7, v1

    .line 50
    .line 51
    const-string p0, "{tag=%s, type=%s, activationSource=%s, class=%s, instance=%s}"

    .line 52
    .line 53
    invoke-static {v0, p0, v7}, Ljava/lang/String;->format(Ljava/util/Locale;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;

    .line 54
    .line 55
    .line 56
    move-result-object p0

    .line 57
    return-object p0
.end method

.method final u()Lokn;
    .locals 1

    .line 1
    invoke-virtual {p0}, Loki;->au()Z

    .line 2
    .line 3
    .line 4
    move-result v0

    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    iget-object p0, p0, Loki;->h:Lqkk;

    .line 8
    .line 9
    check-cast p0, Lokn;

    .line 10
    .line 11
    return-object p0

    .line 12
    :cond_0
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 13
    .line 14
    const-string v0, "Not an openable extension"

    .line 15
    .line 16
    invoke-direct {p0, v0}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 17
    .line 18
    .line 19
    throw p0
.end method

.method public final w(Lpgc;)Lpfg;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0, p1}, Lokd;->W(Lpgc;)Lpfg;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final x(Lpgc;)Lpfg;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    const/4 v0, 0x1

    .line 9
    invoke-interface {p0, p1, v0}, Lokd;->dF(Lpgc;Z)Lpfg;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    return-object p0
.end method

.method public final y()Lpho;
    .locals 1

    .line 1
    const-string v0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {v0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Loki;->e:Lokd;

    .line 7
    .line 8
    invoke-interface {p0}, Lokd;->dG()Lpho;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final z()Lpnt;
    .locals 0

    .line 1
    const-string p0, "Expected in UI thread, but not."

    .line 2
    .line 3
    invoke-static {p0}, Lpjh;->aC(Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    const/4 p0, 0x0

    .line 7
    return-object p0
.end method
