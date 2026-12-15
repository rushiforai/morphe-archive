.class public final Lphx;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lpho;


# static fields
.field private static final e:Lskw;


# instance fields
.field public final a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

.field public final b:Lskw;

.field public final c:Ljava/lang/String;

.field public final d:Z

.field private final f:Lphw;

.field private final g:Ltuy;


# direct methods
.method static constructor <clinit>()V
    .locals 1

    .line 1
    const-string v0, "zz"

    .line 2
    .line 3
    invoke-static {v0}, Lskw;->g(Ljava/lang/String;)Lskw;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lphx;->e:Lskw;

    .line 8
    .line 9
    return-void
.end method

.method public constructor <init>(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lskw;Ljava/lang/String;ZLtuy;Lphw;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 5
    .line 6
    iput-object p2, p0, Lphx;->b:Lskw;

    .line 7
    .line 8
    iput-object p3, p0, Lphx;->c:Ljava/lang/String;

    .line 9
    .line 10
    iput-boolean p4, p0, Lphx;->d:Z

    .line 11
    .line 12
    new-instance p2, Ltuy;

    .line 13
    .line 14
    invoke-direct {p2, p5}, Ltuy;-><init>(Ltuy;)V

    .line 15
    .line 16
    .line 17
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 18
    .line 19
    iget-boolean p3, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->l:Z

    .line 20
    .line 21
    iget-boolean p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->k:Z

    .line 22
    .line 23
    iget-object p4, p2, Ltuy;->a:Ljava/util/SortedMap;

    .line 24
    .line 25
    const-string p5, "keyboard_mode"

    .line 26
    .line 27
    invoke-interface {p4, p5}, Ljava/util/SortedMap;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 28
    .line 29
    .line 30
    move-result-object p4

    .line 31
    check-cast p4, Ltva;

    .line 32
    .line 33
    if-nez p4, :cond_0

    .line 34
    .line 35
    iget-object p4, p2, Ltuy;->b:Landroid/content/Context;

    .line 36
    .line 37
    invoke-static {p4, p3, p1}, Lpvr;->f(Landroid/content/Context;ZZ)I

    .line 38
    .line 39
    .line 40
    move-result p1

    .line 41
    invoke-virtual {p2, p1}, Ltuy;->d(I)V

    .line 42
    .line 43
    .line 44
    goto :goto_0

    .line 45
    :cond_0
    iget-object p5, p4, Ltva;->b:Ljava/lang/String;

    .line 46
    .line 47
    const-string v0, "one_handed"

    .line 48
    .line 49
    invoke-virtual {v0, p5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 50
    .line 51
    .line 52
    move-result v0

    .line 53
    if-eqz v0, :cond_1

    .line 54
    .line 55
    if-eqz p3, :cond_2

    .line 56
    .line 57
    :cond_1
    const-string p3, "split"

    .line 58
    .line 59
    invoke-virtual {p3, p5}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 60
    .line 61
    .line 62
    move-result p3

    .line 63
    if-eqz p3, :cond_3

    .line 64
    .line 65
    if-nez p1, :cond_3

    .line 66
    .line 67
    :cond_2
    new-instance p1, Ltva;

    .line 68
    .line 69
    iget-object p3, p4, Ltva;->a:Ljava/lang/String;

    .line 70
    .line 71
    const-string p4, "normal"

    .line 72
    .line 73
    invoke-direct {p1, p3, p4}, Ltva;-><init>(Ljava/lang/String;Ljava/lang/String;)V

    .line 74
    .line 75
    .line 76
    move-object p4, p1

    .line 77
    :cond_3
    invoke-virtual {p2, p4}, Ltuy;->b(Ltuh;)V

    .line 78
    .line 79
    .line 80
    :goto_0
    iput-object p2, p0, Lphx;->g:Ltuy;

    .line 81
    .line 82
    iput-object p6, p0, Lphx;->f:Lphw;

    .line 83
    .line 84
    return-void
.end method


# virtual methods
.method public final A()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 4
    .line 5
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->l:Z

    .line 6
    .line 7
    return p0
.end method

.method public final synthetic B()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->h(Lpho;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final C()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 4
    .line 5
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->k:Z

    .line 6
    .line 7
    return p0
.end method

.method public final synthetic D()Z
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->i(Lpho;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final E()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->w:Z

    .line 4
    .line 5
    return p0
.end method

.method public final F()Z
    .locals 7

    .line 1
    invoke-static {}, Lphn;->a()Lwyx;

    .line 2
    .line 3
    .line 4
    move-result-object v0

    .line 5
    iget-object v1, p0, Lphx;->b:Lskw;

    .line 6
    .line 7
    iget-object v2, p0, Lphx;->c:Ljava/lang/String;

    .line 8
    .line 9
    iget-object p0, p0, Lphx;->f:Lphw;

    .line 10
    .line 11
    const/4 v3, 0x1

    .line 12
    const/4 v4, 0x0

    .line 13
    if-eqz v0, :cond_1

    .line 14
    .line 15
    invoke-virtual {v0}, Lwyx;->isEmpty()Z

    .line 16
    .line 17
    .line 18
    move-result v5

    .line 19
    if-nez v5, :cond_1

    .line 20
    .line 21
    invoke-static {v0, v1, v2}, Lpiq;->C(Ljava/util/Collection;Lskw;Ljava/lang/String;)Lpho;

    .line 22
    .line 23
    .line 24
    move-result-object v0

    .line 25
    if-nez v0, :cond_0

    .line 26
    .line 27
    sget-object p0, Lpiq;->a:Lxhg;

    .line 28
    .line 29
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    check-cast p0, Lxhd;

    .line 34
    .line 35
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 36
    .line 37
    const-string v3, "isMultilingualActivated"

    .line 38
    .line 39
    const/16 v5, 0x953

    .line 40
    .line 41
    const-string v6, "InputMethodEntryManager.java"

    .line 42
    .line 43
    invoke-interface {p0, v0, v3, v5, v6}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 44
    .line 45
    .line 46
    move-result-object p0

    .line 47
    check-cast p0, Lxhd;

    .line 48
    .line 49
    const-string v0, "No activated InputMethodEntry for %s %s"

    .line 50
    .line 51
    invoke-interface {p0, v0, v1, v2}, Lxhd;->I(Ljava/lang/String;Ljava/lang/Object;Ljava/lang/Object;)V

    .line 52
    .line 53
    .line 54
    goto :goto_0

    .line 55
    :cond_0
    check-cast p0, Lpiq;

    .line 56
    .line 57
    invoke-virtual {p0, v0}, Lpiq;->w(Lpho;)Lxaf;

    .line 58
    .line 59
    .line 60
    move-result-object p0

    .line 61
    invoke-virtual {p0}, Lxaf;->isEmpty()Z

    .line 62
    .line 63
    .line 64
    move-result p0

    .line 65
    if-eqz p0, :cond_3

    .line 66
    .line 67
    goto :goto_0

    .line 68
    :cond_1
    check-cast p0, Lpiq;

    .line 69
    .line 70
    iget-object p0, p0, Lpiq;->i:Lbar;

    .line 71
    .line 72
    monitor-enter p0

    .line 73
    :try_start_0
    new-instance v0, Lpix;

    .line 74
    .line 75
    invoke-direct {v0, v1, v2}, Lpix;-><init>(Lskw;Ljava/lang/String;)V

    .line 76
    .line 77
    .line 78
    invoke-virtual {p0, v0}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 79
    .line 80
    .line 81
    move-result-object v0

    .line 82
    check-cast v0, Lxaf;

    .line 83
    .line 84
    monitor-exit p0
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 85
    if-eqz v0, :cond_2

    .line 86
    .line 87
    invoke-virtual {v0}, Lxaf;->isEmpty()Z

    .line 88
    .line 89
    .line 90
    move-result p0

    .line 91
    if-eqz p0, :cond_3

    .line 92
    .line 93
    :cond_2
    :goto_0
    move v3, v4

    .line 94
    :cond_3
    return v3

    .line 95
    :goto_1
    :try_start_1
    monitor-exit p0
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 96
    throw v0

    .line 97
    :catchall_0
    move-exception v0

    .line 98
    goto :goto_1
.end method

.method public final a()Landroid/content/Context;
    .locals 6

    .line 1
    iget-object v0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object v0, v0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->A:Lskw;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    iget-object v0, p0, Lphx;->b:Lskw;

    .line 8
    .line 9
    :cond_0
    move-object v3, v0

    .line 10
    invoke-static {}, Lqpm;->c()Lqpm;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    const-class v1, Lphf;

    .line 15
    .line 16
    invoke-virtual {v0, v1}, Lqpm;->b(Ljava/lang/Class;)Lqpi;

    .line 17
    .line 18
    .line 19
    move-result-object v0

    .line 20
    check-cast v0, Lphf;

    .line 21
    .line 22
    if-eqz v0, :cond_1

    .line 23
    .line 24
    iget-object v0, v0, Lphf;->a:Lpho;

    .line 25
    .line 26
    goto :goto_0

    .line 27
    :cond_1
    const/4 v0, 0x0

    .line 28
    :goto_0
    iget-object v1, p0, Lphx;->f:Lphw;

    .line 29
    .line 30
    invoke-virtual {p0, v0}, Ljava/lang/Object;->equals(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    move-result v5

    .line 34
    iget-boolean v4, p0, Lphx;->d:Z

    .line 35
    .line 36
    check-cast v1, Lpiq;

    .line 37
    .line 38
    iget-object p0, v1, Lpiq;->x:Lnxw;

    .line 39
    .line 40
    iget-object v0, p0, Lnxw;->e:Lnxv;

    .line 41
    .line 42
    iget-object v1, p0, Lnxw;->c:Lrrd;

    .line 43
    .line 44
    iget-object v2, p0, Lnxw;->d:Lnxx;

    .line 45
    .line 46
    invoke-virtual/range {v0 .. v5}, Lnxv;->a(Lrrd;Lnxx;Lskw;ZZ)Landroid/content/Context;

    .line 47
    .line 48
    .line 49
    move-result-object v1

    .line 50
    iget-object p0, p0, Lnxw;->e:Lnxv;

    .line 51
    .line 52
    if-eq v0, p0, :cond_2

    .line 53
    .line 54
    sget-object p0, Lnxw;->a:Lxhg;

    .line 55
    .line 56
    invoke-virtual {p0}, Lxgw;->d()Lxhu;

    .line 57
    .line 58
    .line 59
    move-result-object p0

    .line 60
    check-cast p0, Lxhd;

    .line 61
    .line 62
    const/16 v0, 0x9c

    .line 63
    .line 64
    const-string v2, "KeyboardContextProvider.java"

    .line 65
    .line 66
    const-string v3, "com/google/android/libraries/inputmethod/context/KeyboardContextProvider"

    .line 67
    .line 68
    const-string v4, "get"

    .line 69
    .line 70
    invoke-interface {p0, v3, v4, v0, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 71
    .line 72
    .line 73
    move-result-object p0

    .line 74
    check-cast p0, Lxhd;

    .line 75
    .line 76
    const-string v0, "Keyboard context is invalid during #get method is called"

    .line 77
    .line 78
    invoke-interface {p0, v0}, Lxhd;->t(Ljava/lang/String;)V

    .line 79
    .line 80
    .line 81
    :cond_2
    return-object v1
.end method

.method public final b()Lysr;
    .locals 2

    .line 1
    new-instance v0, Ltuy;

    .line 2
    .line 3
    iget-object v1, p0, Lphx;->g:Ltuy;

    .line 4
    .line 5
    invoke-direct {v0, v1}, Ltuy;-><init>(Ltuy;)V

    .line 6
    .line 7
    .line 8
    const-string v1, "enable_multilingual_typing"

    .line 9
    .line 10
    invoke-virtual {p0}, Lphx;->F()Z

    .line 11
    .line 12
    .line 13
    move-result p0

    .line 14
    invoke-virtual {v0, v1, p0}, Ltuy;->c(Ljava/lang/String;Z)V

    .line 15
    .line 16
    .line 17
    invoke-virtual {v0}, Ltuy;->f()Lysr;

    .line 18
    .line 19
    .line 20
    move-result-object p0

    .line 21
    return-object p0
.end method

.method public final c(Lcom/google/android/libraries/inputmethod/metadata/ImeDef;I)Lysr;
    .locals 2

    .line 1
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 2
    .line 3
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->o:Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;

    .line 4
    .line 5
    iget-object p1, p1, Lcom/google/android/libraries/inputmethod/metadata/OverrideKeyboardXmlConditionsDef;->a:Lwyx;

    .line 6
    .line 7
    new-instance v0, Ltuy;

    .line 8
    .line 9
    iget-object v1, p0, Lphx;->g:Ltuy;

    .line 10
    .line 11
    invoke-direct {v0, v1}, Ltuy;-><init>(Ltuy;)V

    .line 12
    .line 13
    .line 14
    invoke-interface {p1}, Ljava/util/List;->iterator()Ljava/util/Iterator;

    .line 15
    .line 16
    .line 17
    move-result-object p1

    .line 18
    :goto_0
    invoke-interface {p1}, Ljava/util/Iterator;->hasNext()Z

    .line 19
    .line 20
    .line 21
    move-result v1

    .line 22
    if-eqz v1, :cond_0

    .line 23
    .line 24
    invoke-interface {p1}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 25
    .line 26
    .line 27
    move-result-object v1

    .line 28
    check-cast v1, Ltuh;

    .line 29
    .line 30
    invoke-virtual {v0, v1}, Ltuy;->b(Ltuh;)V

    .line 31
    .line 32
    .line 33
    goto :goto_0

    .line 34
    :cond_0
    invoke-virtual {p0}, Lphx;->F()Z

    .line 35
    .line 36
    .line 37
    move-result p0

    .line 38
    const-string p1, "enable_multilingual_typing"

    .line 39
    .line 40
    invoke-virtual {v0, p1, p0}, Ltuy;->c(Ljava/lang/String;Z)V

    .line 41
    .line 42
    .line 43
    invoke-virtual {v0, p2}, Ltuy;->d(I)V

    .line 44
    .line 45
    .line 46
    invoke-virtual {v0}, Ltuy;->f()Lysr;

    .line 47
    .line 48
    .line 49
    move-result-object p0

    .line 50
    return-object p0
.end method

.method public final d()I
    .locals 2

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    check-cast v0, Lpiq;

    .line 4
    .line 5
    iget-object v0, v0, Lpiq;->g:Ljava/util/concurrent/CopyOnWriteArrayList;

    .line 6
    .line 7
    invoke-virtual {v0}, Ljava/util/concurrent/CopyOnWriteArrayList;->iterator()Ljava/util/Iterator;

    .line 8
    .line 9
    .line 10
    move-result-object v0

    .line 11
    :goto_0
    invoke-interface {v0}, Ljava/util/Iterator;->hasNext()Z

    .line 12
    .line 13
    .line 14
    move-result v1

    .line 15
    if-eqz v1, :cond_0

    .line 16
    .line 17
    invoke-interface {v0}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 18
    .line 19
    .line 20
    move-result-object v1

    .line 21
    check-cast v1, Llhc;

    .line 22
    .line 23
    invoke-virtual {v1, p0}, Llhc;->n(Lpho;)I

    .line 24
    .line 25
    .line 26
    move-result v1

    .line 27
    if-gtz v1, :cond_1

    .line 28
    .line 29
    goto :goto_0

    .line 30
    :cond_0
    const/4 v1, 0x0

    .line 31
    :cond_1
    return v1
.end method

.method public final dump(Landroid/util/Printer;Z)V
    .locals 2

    .line 1
    iget-object p2, p0, Lphx;->b:Lskw;

    .line 2
    .line 3
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p2

    .line 7
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object p2

    .line 11
    const-string v0, "languageTag = "

    .line 12
    .line 13
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 14
    .line 15
    .line 16
    move-result-object p2

    .line 17
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    const-string p2, "variant = "

    .line 21
    .line 22
    iget-object v0, p0, Lphx;->c:Ljava/lang/String;

    .line 23
    .line 24
    invoke-virtual {p2, v0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 25
    .line 26
    .line 27
    move-result-object p2

    .line 28
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 29
    .line 30
    .line 31
    new-instance p2, Ljava/lang/StringBuilder;

    .line 32
    .line 33
    const-string v0, "hasLocalizedResources = "

    .line 34
    .line 35
    invoke-direct {p2, v0}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 36
    .line 37
    .line 38
    iget-boolean v0, p0, Lphx;->d:Z

    .line 39
    .line 40
    invoke-virtual {p2, v0}, Ljava/lang/StringBuilder;->append(Z)Ljava/lang/StringBuilder;

    .line 41
    .line 42
    .line 43
    invoke-virtual {p2}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 44
    .line 45
    .line 46
    move-result-object p2

    .line 47
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 48
    .line 49
    .line 50
    iget-object p2, p0, Lphx;->g:Ltuy;

    .line 51
    .line 52
    invoke-virtual {p2}, Ltuy;->a()Ljava/lang/String;

    .line 53
    .line 54
    .line 55
    move-result-object p2

    .line 56
    const-string v0, "conditionCacheKey = "

    .line 57
    .line 58
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 59
    .line 60
    .line 61
    move-result-object p2

    .line 62
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 63
    .line 64
    .line 65
    invoke-static {p0}, Lpix;->a(Lpho;)Lpix;

    .line 66
    .line 67
    .line 68
    move-result-object p2

    .line 69
    invoke-virtual {p2}, Ljava/lang/Object;->hashCode()I

    .line 70
    .line 71
    .line 72
    move-result p2

    .line 73
    new-instance v0, Ljava/lang/StringBuilder;

    .line 74
    .line 75
    const-string v1, "subtypeHashCode = "

    .line 76
    .line 77
    invoke-direct {v0, v1}, Ljava/lang/StringBuilder;-><init>(Ljava/lang/String;)V

    .line 78
    .line 79
    .line 80
    invoke-virtual {v0, p2}, Ljava/lang/StringBuilder;->append(I)Ljava/lang/StringBuilder;

    .line 81
    .line 82
    .line 83
    invoke-virtual {v0}, Ljava/lang/StringBuilder;->toString()Ljava/lang/String;

    .line 84
    .line 85
    .line 86
    move-result-object p2

    .line 87
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 88
    .line 89
    .line 90
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 91
    .line 92
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 93
    .line 94
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 95
    .line 96
    .line 97
    move-result-object p2

    .line 98
    const-string v0, "imeDef.stringId = "

    .line 99
    .line 100
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 101
    .line 102
    .line 103
    move-result-object p2

    .line 104
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 105
    .line 106
    .line 107
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->d:Ljava/lang/String;

    .line 108
    .line 109
    invoke-static {p2}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 110
    .line 111
    .line 112
    move-result-object p2

    .line 113
    const-string v0, "imeDef.className = "

    .line 114
    .line 115
    invoke-virtual {v0, p2}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 116
    .line 117
    .line 118
    move-result-object p2

    .line 119
    invoke-interface {p1, p2}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 120
    .line 121
    .line 122
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 123
    .line 124
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 125
    .line 126
    .line 127
    move-result-object p0

    .line 128
    invoke-static {p0}, Ljava/lang/String;->valueOf(Ljava/lang/Object;)Ljava/lang/String;

    .line 129
    .line 130
    .line 131
    move-result-object p0

    .line 132
    const-string p2, "imeDef.languageTag = "

    .line 133
    .line 134
    invoke-virtual {p2, p0}, Ljava/lang/String;->concat(Ljava/lang/String;)Ljava/lang/String;

    .line 135
    .line 136
    .line 137
    move-result-object p0

    .line 138
    invoke-interface {p1, p0}, Landroid/util/Printer;->println(Ljava/lang/String;)V

    .line 139
    .line 140
    .line 141
    return-void
.end method

.method public final synthetic dump(Loby;Landroid/util/Printer;Z)V
    .locals 0

    const/4 p1, 0x0

    .line 142
    invoke-interface {p0, p2, p1}, Lobz;->dump(Landroid/util/Printer;Z)V

    return-void
.end method

.method public final e()I
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->y:I

    .line 4
    .line 5
    return p0
.end method

.method public final equals(Ljava/lang/Object;)Z
    .locals 4

    .line 1
    const/4 v0, 0x1

    .line 2
    if-eq p0, p1, :cond_1

    .line 3
    .line 4
    instance-of v1, p1, Lphx;

    .line 5
    .line 6
    const/4 v2, 0x0

    .line 7
    if-eqz v1, :cond_0

    .line 8
    .line 9
    check-cast p1, Lphx;

    .line 10
    .line 11
    iget-object v1, p0, Lphx;->b:Lskw;

    .line 12
    .line 13
    iget-object v3, p1, Lphx;->b:Lskw;

    .line 14
    .line 15
    invoke-virtual {v1, v3}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    if-eqz v1, :cond_0

    .line 20
    .line 21
    iget-object v1, p0, Lphx;->c:Ljava/lang/String;

    .line 22
    .line 23
    iget-object v3, p1, Lphx;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v1, v3}, Ljava/lang/String;->equals(Ljava/lang/Object;)Z

    .line 26
    .line 27
    .line 28
    move-result v1

    .line 29
    if-eqz v1, :cond_0

    .line 30
    .line 31
    iget-object v1, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 32
    .line 33
    iget-object v3, p1, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 34
    .line 35
    invoke-static {v1, v3}, Lj$/util/Objects;->equals(Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 36
    .line 37
    .line 38
    move-result v1

    .line 39
    if-eqz v1, :cond_0

    .line 40
    .line 41
    iget-boolean p0, p0, Lphx;->d:Z

    .line 42
    .line 43
    iget-boolean p1, p1, Lphx;->d:Z

    .line 44
    .line 45
    if-eq p0, p1, :cond_1

    .line 46
    .line 47
    :cond_0
    move v0, v2

    .line 48
    :cond_1
    return v0
.end method

.method public final f()Landroid/view/inputmethod/InputMethodSubtype;
    .locals 4

    .line 1
    iget-object v0, p0, Lphx;->b:Lskw;

    .line 2
    .line 3
    sget-object v1, Lphx;->e:Lskw;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lskw;->equals(Ljava/lang/Object;)Z

    .line 6
    .line 7
    .line 8
    move-result v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    sget-object v0, Lskw;->d:Lskw;

    .line 12
    .line 13
    :cond_0
    new-instance v1, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 14
    .line 15
    invoke-direct {v1}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;-><init>()V

    .line 16
    .line 17
    .line 18
    invoke-static {p0}, Lpix;->a(Lpho;)Lpix;

    .line 19
    .line 20
    .line 21
    move-result-object v2

    .line 22
    invoke-virtual {v2}, Ljava/lang/Object;->hashCode()I

    .line 23
    .line 24
    .line 25
    move-result v2

    .line 26
    invoke-virtual {v1, v2}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;->setSubtypeId(I)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 27
    .line 28
    .line 29
    move-result-object v1

    .line 30
    invoke-virtual {v0}, Lskw;->t()Ljava/util/Locale;

    .line 31
    .line 32
    .line 33
    move-result-object v2

    .line 34
    invoke-virtual {v2}, Ljava/util/Locale;->toString()Ljava/lang/String;

    .line 35
    .line 36
    .line 37
    move-result-object v2

    .line 38
    invoke-virtual {v1, v2}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;->setSubtypeLocale(Ljava/lang/String;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 39
    .line 40
    .line 41
    move-result-object v1

    .line 42
    const-string v2, "keyboard"

    .line 43
    .line 44
    invoke-virtual {v1, v2}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;->setSubtypeMode(Ljava/lang/String;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 45
    .line 46
    .line 47
    move-result-object v1

    .line 48
    const-string v2, "TrySuppressingImeSwitcher"

    .line 49
    .line 50
    invoke-virtual {v1, v2}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;->setSubtypeExtraValue(Ljava/lang/String;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 51
    .line 52
    .line 53
    move-result-object v1

    .line 54
    invoke-virtual {p0}, Lphx;->u()Z

    .line 55
    .line 56
    .line 57
    move-result v2

    .line 58
    invoke-virtual {v1, v2}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;->setIsAsciiCapable(Z)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 59
    .line 60
    .line 61
    move-result-object v1

    .line 62
    iget-object v0, v0, Lskw;->n:Ljava/lang/String;

    .line 63
    .line 64
    invoke-static {v1, v0}, Lk$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;Ljava/lang/String;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 65
    .line 66
    .line 67
    move-result-object v0

    .line 68
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 69
    .line 70
    const/16 v2, 0x22

    .line 71
    .line 72
    if-lt v1, v2, :cond_6

    .line 73
    .line 74
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 75
    .line 76
    const/16 v2, 0x24

    .line 77
    .line 78
    if-lt v1, v2, :cond_2

    .line 79
    .line 80
    const/4 v1, 0x1

    .line 81
    invoke-virtual {p0, v1}, Lphx;->n(I)Ljava/lang/CharSequence;

    .line 82
    .line 83
    .line 84
    move-result-object v1

    .line 85
    iget-object v2, p0, Lphx;->f:Lphw;

    .line 86
    .line 87
    invoke-interface {v2, p0}, Lphw;->z(Lpho;)Z

    .line 88
    .line 89
    .line 90
    move-result v2

    .line 91
    if-eqz v2, :cond_3

    .line 92
    .line 93
    const/4 v2, 0x2

    .line 94
    invoke-virtual {p0, v2}, Lphx;->n(I)Ljava/lang/CharSequence;

    .line 95
    .line 96
    .line 97
    move-result-object v2

    .line 98
    sget-object v3, Lpie;->e:Lomh;

    .line 99
    .line 100
    invoke-interface {v3}, Lomh;->g()Ljava/lang/Object;

    .line 101
    .line 102
    .line 103
    move-result-object v3

    .line 104
    check-cast v3, Ljava/lang/Boolean;

    .line 105
    .line 106
    invoke-virtual {v3}, Ljava/lang/Boolean;->booleanValue()Z

    .line 107
    .line 108
    .line 109
    move-result v3

    .line 110
    if-nez v3, :cond_1

    .line 111
    .line 112
    invoke-interface {v2}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 113
    .line 114
    .line 115
    move-result-object v2

    .line 116
    :cond_1
    invoke-static {v0, v2}, La$$ExternalSyntheticApiModelOutline4;->m(Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;Ljava/lang/CharSequence;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 117
    .line 118
    .line 119
    goto :goto_0

    .line 120
    :cond_2
    const/4 v1, 0x3

    .line 121
    invoke-virtual {p0, v1}, Lphx;->n(I)Ljava/lang/CharSequence;

    .line 122
    .line 123
    .line 124
    move-result-object v1

    .line 125
    :cond_3
    :goto_0
    sget-object v2, Lpie;->e:Lomh;

    .line 126
    .line 127
    invoke-interface {v2}, Lomh;->g()Ljava/lang/Object;

    .line 128
    .line 129
    .line 130
    move-result-object v2

    .line 131
    check-cast v2, Ljava/lang/Boolean;

    .line 132
    .line 133
    invoke-virtual {v2}, Ljava/lang/Boolean;->booleanValue()Z

    .line 134
    .line 135
    .line 136
    move-result v2

    .line 137
    if-nez v2, :cond_4

    .line 138
    .line 139
    invoke-interface {v1}, Ljava/lang/CharSequence;->toString()Ljava/lang/String;

    .line 140
    .line 141
    .line 142
    move-result-object v1

    .line 143
    :cond_4
    invoke-static {v0, v1}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;Ljava/lang/CharSequence;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 144
    .line 145
    .line 146
    iget-object v1, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 147
    .line 148
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 149
    .line 150
    iget-object v1, v1, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->e:Ljava/lang/String;

    .line 151
    .line 152
    invoke-static {v1}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 153
    .line 154
    .line 155
    move-result v2

    .line 156
    if-eqz v2, :cond_5

    .line 157
    .line 158
    const/4 v1, 0x0

    .line 159
    goto :goto_1

    .line 160
    :cond_5
    new-instance v2, Landroid/icu/util/ULocale;

    .line 161
    .line 162
    invoke-direct {v2, v1}, Landroid/icu/util/ULocale;-><init>(Ljava/lang/String;)V

    .line 163
    .line 164
    .line 165
    move-object v1, v2

    .line 166
    :goto_1
    invoke-static {p0}, Lpit;->a(Lpho;)Ljava/lang/String;

    .line 167
    .line 168
    .line 169
    move-result-object v2

    .line 170
    invoke-static {v0, v1, v2}, Low$$ExternalSyntheticApiModelOutline1;->m(Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;Landroid/icu/util/ULocale;Ljava/lang/String;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;

    .line 171
    .line 172
    .line 173
    :cond_6
    sget v1, Landroid/os/Build$VERSION;->SDK_INT:I

    .line 174
    .line 175
    const/16 v2, 0x25

    .line 176
    .line 177
    if-lt v1, v2, :cond_7

    .line 178
    .line 179
    invoke-static {p0}, Lpjh;->e(Lpho;)Ljava/lang/String;

    .line 180
    .line 181
    .line 182
    move-result-object p0

    .line 183
    invoke-static {p0}, Landroid/text/TextUtils;->isEmpty(Ljava/lang/CharSequence;)Z

    .line 184
    .line 185
    .line 186
    move-result v1

    .line 187
    if-nez v1, :cond_7

    .line 188
    .line 189
    :try_start_0
    invoke-static {v0, p0}, Lvj$$ExternalSyntheticApiModelOutline0;->m(Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;Ljava/lang/CharSequence;)Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;
    :try_end_0
    .catch Ljava/lang/NoSuchMethodError; {:try_start_0 .. :try_end_0} :catch_0

    .line 190
    .line 191
    .line 192
    :catch_0
    :cond_7
    invoke-virtual {v0}, Landroid/view/inputmethod/InputMethodSubtype$InputMethodSubtypeBuilder;->build()Landroid/view/inputmethod/InputMethodSubtype;

    .line 193
    .line 194
    .line 195
    move-result-object p0

    .line 196
    return-object p0
.end method

.method public final g()Lcom/google/android/libraries/inputmethod/metadata/ImeDef;
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    return-object p0
.end method

.method public final getDumpableTag()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, "InputMethodEntry"

    .line 2
    .line 3
    return-object p0
.end method

.method public final h()Lskw;
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 4
    .line 5
    return-object p0
.end method

.method public final hashCode()I
    .locals 5

    .line 1
    iget-object v0, p0, Lphx;->b:Lskw;

    .line 2
    .line 3
    iget-object v1, p0, Lphx;->c:Ljava/lang/String;

    .line 4
    .line 5
    iget-object v2, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 6
    .line 7
    iget-boolean p0, p0, Lphx;->d:Z

    .line 8
    .line 9
    invoke-static {p0}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    const/4 v3, 0x4

    .line 14
    new-array v3, v3, [Ljava/lang/Object;

    .line 15
    .line 16
    const/4 v4, 0x0

    .line 17
    aput-object v0, v3, v4

    .line 18
    .line 19
    const/4 v0, 0x1

    .line 20
    aput-object v1, v3, v0

    .line 21
    .line 22
    const/4 v0, 0x2

    .line 23
    aput-object v2, v3, v0

    .line 24
    .line 25
    const/4 v0, 0x3

    .line 26
    aput-object p0, v3, v0

    .line 27
    .line 28
    invoke-static {v3}, Lj$/util/Objects;->hash([Ljava/lang/Object;)I

    .line 29
    .line 30
    .line 31
    move-result p0

    .line 32
    return p0
.end method

.method public final i()Lskw;
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->b:Lskw;

    .line 2
    .line 3
    return-object p0
.end method

.method public final j()Lxaf;
    .locals 1

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Lphw;->w(Lpho;)Lxaf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final k()Lxaf;
    .locals 1

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    invoke-interface {v0, p0}, Lphw;->x(Lpho;)Lxaf;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    return-object p0
.end method

.method public final l()Lycb;
    .locals 5

    .line 1
    sget-object v0, Lpiq;->a:Lxhg;

    .line 2
    .line 3
    invoke-virtual {v0}, Lxgw;->b()Lxhu;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    check-cast v0, Lxhd;

    .line 8
    .line 9
    const/16 v1, 0xa0f

    .line 10
    .line 11
    const-string v2, "InputMethodEntryManager.java"

    .line 12
    .line 13
    const-string v3, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 14
    .line 15
    const-string v4, "getAdditionalImeDefs"

    .line 16
    .line 17
    invoke-interface {v0, v3, v4, v1, v2}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 18
    .line 19
    .line 20
    move-result-object v0

    .line 21
    check-cast v0, Lxhd;

    .line 22
    .line 23
    iget-object v1, p0, Lphx;->f:Lphw;

    .line 24
    .line 25
    check-cast v1, Lpiq;

    .line 26
    .line 27
    iget-boolean v2, v1, Lpiq;->z:Z

    .line 28
    .line 29
    const-string v3, "getAdditionalImeDefs() called, flag enabled: %b, isUserUnlocked: %b"

    .line 30
    .line 31
    const/4 v4, 0x1

    .line 32
    invoke-interface {v0, v3, v4, v2}, Lxhd;->N(Ljava/lang/String;ZZ)V

    .line 33
    .line 34
    .line 35
    iget-boolean v0, v1, Lpiq;->z:Z

    .line 36
    .line 37
    sget-object v2, Lpiq;->f:Lyce;

    .line 38
    .line 39
    invoke-static {}, Lnqa;->a()Lnqa;

    .line 40
    .line 41
    .line 42
    move-result-object v2

    .line 43
    iget-object v2, v2, Lnqa;->b:Lycf;

    .line 44
    .line 45
    iget-object v1, v1, Lpiq;->R:Lphc;

    .line 46
    .line 47
    invoke-virtual {v1, p0, v0, v2}, Lphc;->c(Lpho;ZLyce;)Lycb;

    .line 48
    .line 49
    .line 50
    move-result-object p0

    .line 51
    return-object p0
.end method

.method public final m(Ljava/lang/String;)Lycb;
    .locals 2

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    check-cast v0, Lpiq;

    .line 4
    .line 5
    iget-object v1, p0, Lphx;->b:Lskw;

    .line 6
    .line 7
    invoke-virtual {v0, v1, p1}, Lpiq;->h(Lskw;Ljava/lang/String;)Lycb;

    .line 8
    .line 9
    .line 10
    move-result-object p1

    .line 11
    new-instance v0, Locl;

    .line 12
    .line 13
    const/16 v1, 0x10

    .line 14
    .line 15
    invoke-direct {v0, p0, v1}, Locl;-><init>(Ljava/lang/Object;I)V

    .line 16
    .line 17
    .line 18
    sget-object p0, Lyav;->a:Lyav;

    .line 19
    .line 20
    invoke-static {p1, v0, p0}, Lyab;->f(Lycb;Lwqz;Ljava/util/concurrent/Executor;)Lycb;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    return-object p0
.end method

.method public final n(I)Ljava/lang/CharSequence;
    .locals 2

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    invoke-interface {v0, p0, p1, v1}, Lphw;->y(Lpho;IZ)Ljava/lang/CharSequence;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final o(I)Ljava/lang/CharSequence;
    .locals 2

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    const/4 v1, 0x1

    .line 4
    invoke-interface {v0, p0, p1, v1}, Lphw;->y(Lpho;IZ)Ljava/lang/CharSequence;

    .line 5
    .line 6
    .line 7
    move-result-object p0

    .line 8
    return-object p0
.end method

.method public final synthetic p()Ljava/lang/String;
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->e(Lpho;)Ljava/lang/String;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final q()Ljava/lang/String;
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->c:Ljava/lang/String;

    .line 2
    .line 3
    return-object p0
.end method

.method public final synthetic r()Ljava/util/Locale;
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->f(Lpho;)Ljava/util/Locale;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method

.method public final s(Ljava/util/Collection;)V
    .locals 9

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    move-object v1, v0

    .line 4
    check-cast v1, Lpiq;

    .line 5
    .line 6
    iget-boolean v2, v1, Lpiq;->u:Z

    .line 7
    .line 8
    if-eqz v2, :cond_4

    .line 9
    .line 10
    invoke-virtual {v1, p0}, Lpiq;->s(Lpho;)Z

    .line 11
    .line 12
    .line 13
    move-result v2

    .line 14
    if-nez v2, :cond_0

    .line 15
    .line 16
    sget-object p1, Lpiq;->a:Lxhg;

    .line 17
    .line 18
    sget-object v0, Lood;->a:Lood;

    .line 19
    .line 20
    invoke-virtual {p1, v0}, Lxhg;->h(Ljava/util/logging/Level;)Lxhd;

    .line 21
    .line 22
    .line 23
    move-result-object p1

    .line 24
    const-string v0, "com/google/android/libraries/inputmethod/inputmethodentry/InputMethodEntryManager"

    .line 25
    .line 26
    const-string v1, "updateMultilingualSetting"

    .line 27
    .line 28
    const/16 v2, 0x9b0

    .line 29
    .line 30
    const-string v3, "InputMethodEntryManager.java"

    .line 31
    .line 32
    invoke-interface {p1, v0, v1, v2, v3}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 33
    .line 34
    .line 35
    move-result-object p1

    .line 36
    check-cast p1, Lxhd;

    .line 37
    .line 38
    const-string v0, "Entry %s is not enabled"

    .line 39
    .line 40
    invoke-interface {p1, v0, p0}, Lxhd;->w(Ljava/lang/String;Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    goto :goto_2

    .line 44
    :cond_0
    invoke-virtual {v1, p0}, Lpiq;->x(Lpho;)Lxaf;

    .line 45
    .line 46
    .line 47
    move-result-object v2

    .line 48
    invoke-virtual {v2}, Lxaf;->isEmpty()Z

    .line 49
    .line 50
    .line 51
    move-result v3

    .line 52
    const/4 v4, 0x1

    .line 53
    const/4 v5, 0x0

    .line 54
    const/4 v6, 0x2

    .line 55
    if-nez v3, :cond_3

    .line 56
    .line 57
    new-instance v3, Lxad;

    .line 58
    .line 59
    invoke-direct {v3}, Lxad;-><init>()V

    .line 60
    .line 61
    .line 62
    invoke-virtual {v2}, Lxaf;->k()Lxfo;

    .line 63
    .line 64
    .line 65
    move-result-object v2

    .line 66
    :goto_0
    invoke-interface {v2}, Ljava/util/Iterator;->hasNext()Z

    .line 67
    .line 68
    .line 69
    move-result v7

    .line 70
    if-eqz v7, :cond_2

    .line 71
    .line 72
    invoke-interface {v2}, Ljava/util/Iterator;->next()Ljava/lang/Object;

    .line 73
    .line 74
    .line 75
    move-result-object v7

    .line 76
    check-cast v7, Lpho;

    .line 77
    .line 78
    invoke-interface {v7}, Lpho;->h()Lskw;

    .line 79
    .line 80
    .line 81
    move-result-object v7

    .line 82
    invoke-interface {p1, v7}, Ljava/util/Collection;->contains(Ljava/lang/Object;)Z

    .line 83
    .line 84
    .line 85
    move-result v8

    .line 86
    if-eqz v8, :cond_1

    .line 87
    .line 88
    invoke-virtual {v3, v7}, Lxad;->h(Ljava/lang/Object;)V

    .line 89
    .line 90
    .line 91
    :cond_1
    goto :goto_0

    .line 92
    :cond_2
    invoke-virtual {v3}, Lxad;->g()Lxaf;

    .line 93
    .line 94
    .line 95
    move-result-object p1

    .line 96
    invoke-static {p0}, Lpix;->a(Lpho;)Lpix;

    .line 97
    .line 98
    .line 99
    move-result-object v2

    .line 100
    iget-object v3, v1, Lpiq;->i:Lbar;

    .line 101
    .line 102
    monitor-enter v3

    .line 103
    :try_start_0
    invoke-virtual {v3, v2, p1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 104
    .line 105
    .line 106
    check-cast v0, Lpiq;

    .line 107
    .line 108
    iget-object v0, v0, Lpiq;->n:Lpid;

    .line 109
    .line 110
    invoke-virtual {v0, v2, p1}, Lpid;->i(Lpix;Ljava/util/Collection;)V

    .line 111
    .line 112
    .line 113
    monitor-exit v3
    :try_end_0
    .catchall {:try_start_0 .. :try_end_0} :catchall_0

    .line 114
    iget-object v0, v1, Lpiq;->l:Lqhw;

    .line 115
    .line 116
    sget-object v1, Lpir;->e:Lpir;

    .line 117
    .line 118
    new-array v2, v6, [Ljava/lang/Object;

    .line 119
    .line 120
    aput-object p0, v2, v5

    .line 121
    .line 122
    aput-object p1, v2, v4

    .line 123
    .line 124
    invoke-interface {v0, v1, v2}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 125
    .line 126
    .line 127
    goto :goto_2

    .line 128
    :goto_1
    :try_start_1
    monitor-exit v3
    :try_end_1
    .catchall {:try_start_1 .. :try_end_1} :catchall_0

    .line 129
    throw p0

    .line 130
    :catchall_0
    move-exception p0

    .line 131
    goto :goto_1

    .line 132
    :cond_3
    iget-object p1, v1, Lpiq;->l:Lqhw;

    .line 133
    .line 134
    sget-object v0, Lpir;->e:Lpir;

    .line 135
    .line 136
    new-array v1, v6, [Ljava/lang/Object;

    .line 137
    .line 138
    aput-object p0, v1, v5

    .line 139
    .line 140
    const/4 p0, 0x0

    .line 141
    aput-object p0, v1, v4

    .line 142
    .line 143
    invoke-interface {p1, v0, v1}, Lqhw;->n(Lqic;[Ljava/lang/Object;)V

    .line 144
    .line 145
    .line 146
    :goto_2
    return-void

    .line 147
    :cond_4
    new-instance p0, Ljava/lang/IllegalStateException;

    .line 148
    .line 149
    const-string p1, "updateMultilingualSetting is called before initialized"

    .line 150
    .line 151
    invoke-direct {p0, p1}, Ljava/lang/IllegalStateException;-><init>(Ljava/lang/String;)V

    .line 152
    .line 153
    .line 154
    throw p0
.end method

.method public final synthetic supportDumpOnWorkerThread()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final t()Z
    .locals 0

    .line 1
    iget-boolean p0, p0, Lphx;->d:Z

    .line 2
    .line 3
    return p0
.end method

.method public final toString()Ljava/lang/String;
    .locals 3

    .line 1
    new-instance v0, Lwrj;

    .line 2
    .line 3
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    invoke-virtual {v1}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {v0, v1}, Lwrj;-><init>(Ljava/lang/String;)V

    .line 12
    .line 13
    .line 14
    const-string v1, "languageTag"

    .line 15
    .line 16
    iget-object v2, p0, Lphx;->b:Lskw;

    .line 17
    .line 18
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 19
    .line 20
    .line 21
    const-string v1, "variant"

    .line 22
    .line 23
    iget-object v2, p0, Lphx;->c:Ljava/lang/String;

    .line 24
    .line 25
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    const-string v1, "hasLocalizedResources"

    .line 29
    .line 30
    iget-boolean v2, p0, Lphx;->d:Z

    .line 31
    .line 32
    invoke-virtual {v0, v1, v2}, Lwrj;->h(Ljava/lang/String;Z)V

    .line 33
    .line 34
    .line 35
    const-string v1, "conditionCacheKey"

    .line 36
    .line 37
    iget-object v2, p0, Lphx;->g:Ltuy;

    .line 38
    .line 39
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 40
    .line 41
    .line 42
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 43
    .line 44
    const-string v1, "imeDef.stringId"

    .line 45
    .line 46
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->c:Ljava/lang/String;

    .line 47
    .line 48
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 49
    .line 50
    .line 51
    const-string v1, "imeDef.className"

    .line 52
    .line 53
    iget-object v2, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->d:Ljava/lang/String;

    .line 54
    .line 55
    invoke-virtual {v0, v1, v2}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 56
    .line 57
    .line 58
    const-string v1, "imeDef.languageTag"

    .line 59
    .line 60
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->f:Lskw;

    .line 61
    .line 62
    invoke-virtual {v0, v1, p0}, Lwrj;->b(Ljava/lang/String;Ljava/lang/Object;)V

    .line 63
    .line 64
    .line 65
    invoke-virtual {v0}, Lwrj;->toString()Ljava/lang/String;

    .line 66
    .line 67
    .line 68
    move-result-object p0

    .line 69
    return-object p0
.end method

.method public final u()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->u:Z

    .line 4
    .line 5
    return p0
.end method

.method public final v()Z
    .locals 1

    .line 1
    invoke-virtual {p0}, Lphx;->h()Lskw;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    invoke-virtual {p0}, Lskw;->a()I

    .line 6
    .line 7
    .line 8
    move-result p0

    .line 9
    const/4 v0, 0x1

    .line 10
    if-eq p0, v0, :cond_0

    .line 11
    .line 12
    const/4 v0, 0x0

    .line 13
    :cond_0
    return v0
.end method

.method public final w()Z
    .locals 1

    .line 1
    iget-object v0, p0, Lphx;->f:Lphw;

    .line 2
    .line 3
    check-cast v0, Lpiq;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lpiq;->ao(Lpho;)Llhc;

    .line 6
    .line 7
    .line 8
    move-result-object p0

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

.method public final x()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->h:Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;

    .line 4
    .line 5
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/KeyboardGroupDef;->m:Z

    .line 6
    .line 7
    return p0
.end method

.method public final synthetic y(Lpho;)Z
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lpjh;->g(Lpho;Lpho;)Z

    .line 2
    .line 3
    .line 4
    move-result p0

    .line 5
    return p0
.end method

.method public final z()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lphx;->a:Lcom/google/android/libraries/inputmethod/metadata/ImeDef;

    .line 2
    .line 3
    iget-boolean p0, p0, Lcom/google/android/libraries/inputmethod/metadata/ImeDef;->B:Z

    .line 4
    .line 5
    return p0
.end method
