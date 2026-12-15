.class public Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;
.super Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;
.source "PG"


# instance fields
.field public final a:Lpnk;

.field public b:Z

.field private final c:Lpvx;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V
    .locals 0

    .line 1
    invoke-direct/range {p0 .. p5}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 2
    .line 3
    .line 4
    new-instance p2, Lfai;

    .line 5
    .line 6
    const/4 p4, 0x0

    .line 7
    invoke-direct {p2, p0, p4}, Lfai;-><init>(Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;I)V

    .line 8
    .line 9
    .line 10
    iput-object p2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->c:Lpvx;

    .line 11
    .line 12
    invoke-virtual {p0}, Ljava/lang/Object;->getClass()Ljava/lang/Class;

    .line 13
    .line 14
    .line 15
    move-result-object p2

    .line 16
    new-instance p4, Leyj;

    .line 17
    .line 18
    invoke-virtual {p2}, Ljava/lang/Class;->getSimpleName()Ljava/lang/String;

    .line 19
    .line 20
    .line 21
    const/4 p2, 0x1

    .line 22
    invoke-direct {p4, p0, p1, p3, p2}, Leyj;-><init>(Lpnj;Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Z)V

    .line 23
    .line 24
    .line 25
    iput-object p4, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->a:Lpnk;

    .line 26
    .line 27
    return-void
.end method


# virtual methods
.method public final b()Lqec;
    .locals 0

    .line 1
    sget-object p0, Lqec;->c:Lqec;

    .line 2
    .line 3
    return-object p0
.end method

.method public final c(Ljava/util/List;Lozm;Z)V
    .locals 1

    .line 1
    iget-boolean v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->b:Z

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->a:Lpnk;

    .line 6
    .line 7
    invoke-interface {v0, p1, p2, p3}, Lpnk;->b(Ljava/util/List;Lozm;Z)V

    .line 8
    .line 9
    .line 10
    :cond_0
    invoke-super {p0, p1, p2, p3}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;->c(Ljava/util/List;Lozm;Z)V

    .line 11
    .line 12
    .line 13
    return-void
.end method

.method public final close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 1

    .line 1
    invoke-super {p0, p1, p2}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;->e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeKeyboard;->eO()Lpvz;

    .line 5
    .line 6
    .line 7
    move-result-object p1

    .line 8
    sget-object p2, Lqgi;->d:Lqgi;

    .line 9
    .line 10
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->c:Lpvx;

    .line 11
    .line 12
    invoke-interface {p1, p2, v0}, Lpvz;->h(Lqgi;Lpvx;)Z

    .line 13
    .line 14
    .line 15
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->a:Lpnk;

    .line 16
    .line 17
    invoke-interface {p0}, Lpnk;->q()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final f()V
    .locals 3

    .line 1
    iget-object v0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->a:Lpnk;

    .line 2
    .line 3
    invoke-interface {v0}, Lpnk;->eP()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeKeyboard;->eO()Lpvz;

    .line 7
    .line 8
    .line 9
    move-result-object v0

    .line 10
    sget-object v1, Lqgi;->d:Lqgi;

    .line 11
    .line 12
    iget-object v2, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->c:Lpvx;

    .line 13
    .line 14
    invoke-interface {v0, v1, v2}, Lpvz;->r(Lqgi;Lpvx;)V

    .line 15
    .line 16
    .line 17
    invoke-super {p0}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;->f()V

    .line 18
    .line 19
    .line 20
    return-void
.end method

.method public final l(Z)V
    .locals 1

    .line 1
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;->l(Z)V

    .line 2
    .line 3
    .line 4
    if-eqz p1, :cond_0

    .line 5
    .line 6
    invoke-static {}, Lmtq;->x()Z

    .line 7
    .line 8
    .line 9
    move-result v0

    .line 10
    if-nez v0, :cond_1

    .line 11
    .line 12
    :cond_0
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->a:Lpnk;

    .line 13
    .line 14
    invoke-interface {p0, p1}, Lpnk;->a(Z)I

    .line 15
    .line 16
    .line 17
    :cond_1
    return-void
.end method

.method public final m(Lojj;)Z
    .locals 8

    .line 1
    iget-wide v0, p0, Lcom/google/android/libraries/inputmethod/keyboard/impl/Keyboard;->E:J

    .line 2
    .line 3
    invoke-static {v0, v1}, Lqev;->w(J)Z

    .line 4
    .line 5
    .line 6
    move-result v0

    .line 7
    if-eqz v0, :cond_4

    .line 8
    .line 9
    invoke-virtual {p1}, Lojj;->g()Lqey;

    .line 10
    .line 11
    .line 12
    move-result-object v0

    .line 13
    const/4 v1, 0x0

    .line 14
    if-eqz v0, :cond_5

    .line 15
    .line 16
    iget v2, v0, Lqey;->c:I

    .line 17
    .line 18
    const/16 v3, 0x45

    .line 19
    .line 20
    if-ne v2, v3, :cond_0

    .line 21
    .line 22
    const/16 v2, 0x15

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_0
    const/16 v3, 0x46

    .line 26
    .line 27
    if-ne v2, v3, :cond_1

    .line 28
    .line 29
    const/16 v2, 0x16

    .line 30
    .line 31
    goto :goto_0

    .line 32
    :cond_1
    move v2, v1

    .line 33
    :goto_0
    if-eqz v2, :cond_2

    .line 34
    .line 35
    iget-object v3, p1, Lojj;->b:[Lqey;

    .line 36
    .line 37
    iget-object v4, v0, Lqey;->d:Lqex;

    .line 38
    .line 39
    iget-object v5, v0, Lqey;->e:Ljava/lang/Object;

    .line 40
    .line 41
    new-instance v6, Lqey;

    .line 42
    .line 43
    const v7, 0x7fffffff

    .line 44
    .line 45
    .line 46
    invoke-direct {v6, v2, v4, v5, v7}, Lqey;-><init>(ILqex;Ljava/lang/Object;I)V

    .line 47
    .line 48
    .line 49
    aput-object v6, v3, v1

    .line 50
    .line 51
    :cond_2
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;->m(Lojj;)Z

    .line 52
    .line 53
    .line 54
    move-result p0

    .line 55
    if-eqz v2, :cond_3

    .line 56
    .line 57
    iget-object p1, p1, Lojj;->b:[Lqey;

    .line 58
    .line 59
    aput-object v0, p1, v1

    .line 60
    .line 61
    :cond_3
    move v1, p0

    .line 62
    goto :goto_1

    .line 63
    :cond_4
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;->m(Lojj;)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    :cond_5
    :goto_1
    return v1
.end method

.method public final q(Lqgi;)Z
    .locals 1

    .line 1
    sget-object v0, Lqgi;->d:Lqgi;

    .line 2
    .line 3
    if-ne p1, v0, :cond_0

    .line 4
    .line 5
    iget-object p0, p0, Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardKeyboard;->a:Lpnk;

    .line 6
    .line 7
    invoke-interface {p0, p1}, Lpnk;->m(Lqgi;)Z

    .line 8
    .line 9
    .line 10
    move-result p0

    .line 11
    goto :goto_0

    .line 12
    :cond_0
    invoke-super {p0, p1}, Lcom/google/android/libraries/inputmethod/keyboard/impl/PrimeHardKeyboard;->q(Lqgi;)Z

    .line 13
    .line 14
    .line 15
    move-result p0

    .line 16
    :goto_0
    return p0
.end method
