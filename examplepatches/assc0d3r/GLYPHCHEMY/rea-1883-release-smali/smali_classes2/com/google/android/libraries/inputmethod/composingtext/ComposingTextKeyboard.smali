.class public final Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;
.super Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;
.source "PG"

# interfaces
.implements Lpnl;


# instance fields
.field public a:Lnpk;

.field private final b:Lpvx;


# direct methods
.method public constructor <init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V
    .locals 0

    .line 1
    invoke-direct/range {p0 .. p5}, Lcom/google/android/libraries/inputmethod/keyboard/impl/AbstractKeyboard;-><init>(Landroid/content/Context;Lpnq;Lcom/google/android/libraries/inputmethod/metadata/KeyboardDef;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lqge;)V

    .line 2
    .line 3
    .line 4
    new-instance p1, Lnpf;

    .line 5
    .line 6
    const/4 p2, 0x0

    .line 7
    invoke-direct {p1, p0, p2}, Lnpf;-><init>(Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;I)V

    .line 8
    .line 9
    .line 10
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->b:Lpvx;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final e(Landroid/view/inputmethod/EditorInfo;Ljava/lang/Object;)V
    .locals 2

    .line 1
    new-instance p1, Lnpk;

    .line 2
    .line 3
    iget-object p2, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->z:Lpnq;

    .line 4
    .line 5
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->y:Landroid/content/Context;

    .line 6
    .line 7
    invoke-interface {p2}, Lpnq;->E()Lqxf;

    .line 8
    .line 9
    .line 10
    move-result-object v1

    .line 11
    invoke-direct {p1, v0, v1}, Lnpk;-><init>(Landroid/content/Context;Lqxf;)V

    .line 12
    .line 13
    .line 14
    iput-object p1, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->a:Lnpk;

    .line 15
    .line 16
    invoke-interface {p2}, Lpnq;->A()Lpvz;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->b:Lpvx;

    .line 21
    .line 22
    invoke-interface {p1, p0}, Lpvz;->l(Lpvx;)V

    .line 23
    .line 24
    .line 25
    return-void
.end method

.method public final eB()Ljava/lang/String;
    .locals 0

    .line 1
    const-string p0, ""

    .line 2
    .line 3
    return-object p0
.end method

.method public final eD()V
    .locals 0

    .line 1
    return-void
.end method

.method public final eE(JZ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final eF(Lqgi;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final eG()V
    .locals 0

    .line 1
    return-void
.end method

.method public final eJ()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->a:Lnpk;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    const/4 p0, 0x1

    .line 6
    goto :goto_0

    .line 7
    :cond_0
    const/4 p0, 0x0

    .line 8
    :goto_0
    return p0
.end method

.method public final eK(J)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final eL(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final eW(Lqgi;)Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final ex()J
    .locals 2

    .line 1
    const-wide/16 v0, 0x0

    .line 2
    .line 3
    return-wide v0
.end method

.method public final ey(Lqgi;)Landroid/view/View;
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return-object p0
.end method

.method public final f()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->z:Lpnq;

    .line 2
    .line 3
    invoke-interface {v0}, Lpnq;->A()Lpvz;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->b:Lpvx;

    .line 8
    .line 9
    invoke-interface {v0, v1}, Lpvz;->q(Lpvx;)V

    .line 10
    .line 11
    .line 12
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->a:Lnpk;

    .line 13
    .line 14
    if-eqz v0, :cond_0

    .line 15
    .line 16
    invoke-virtual {v0}, Lnpk;->a()V

    .line 17
    .line 18
    .line 19
    const/4 v0, 0x0

    .line 20
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->a:Lnpk;

    .line 21
    .line 22
    :cond_0
    return-void
.end method

.method public final q(Lqgi;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final u(Lqgi;Landroid/view/View;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final w(Ljava/lang/CharSequence;)Z
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/composingtext/ComposingTextKeyboard;->a:Lnpk;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0, p1}, Lnpk;->e(Ljava/lang/CharSequence;)V

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return p0
.end method
