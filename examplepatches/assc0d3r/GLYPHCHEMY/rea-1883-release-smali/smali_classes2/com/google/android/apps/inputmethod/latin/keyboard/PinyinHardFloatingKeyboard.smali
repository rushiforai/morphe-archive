.class public final Lcom/google/android/apps/inputmethod/latin/keyboard/PinyinHardFloatingKeyboard;
.super Lcom/google/android/apps/inputmethod/latin/keyboard/PageablePrimeKeyboard;
.source "PG"


# direct methods
.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V
    .locals 0

    .line 1
    invoke-direct/range {p0 .. p5}, Lcom/google/android/apps/inputmethod/latin/keyboard/PageablePrimeKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method


# virtual methods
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
    invoke-super {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/PageablePrimeKeyboard;->m(Lojj;)Z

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
    invoke-super {p0, p1}, Lcom/google/android/apps/inputmethod/latin/keyboard/PageablePrimeKeyboard;->m(Lojj;)Z

    .line 64
    .line 65
    .line 66
    move-result v1

    .line 67
    :cond_5
    :goto_1
    return v1
.end method
