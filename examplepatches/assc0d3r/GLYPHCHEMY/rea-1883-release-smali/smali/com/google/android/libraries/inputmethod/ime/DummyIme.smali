.class public Lcom/google/android/libraries/inputmethod/ime/DummyIme;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lozy;


# instance fields
.field private final a:Lpac;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    const/4 v0, 0x0

    .line 5
    iput-object v0, p0, Lcom/google/android/libraries/inputmethod/ime/DummyIme;->a:Lpac;

    .line 6
    .line 7
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lcom/google/android/libraries/inputmethod/metadata/ImeDef;Lpac;)V
    .locals 0

    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p3, p0, Lcom/google/android/libraries/inputmethod/ime/DummyIme;->a:Lpac;

    return-void
.end method


# virtual methods
.method public final synthetic a()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic b(Lojj;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic close()V
    .locals 0

    .line 1
    invoke-static {p0}, Lpjh;->cn(Lqlj;)V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final fI(Lpgc;)Lpfg;
    .locals 0

    .line 1
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/ime/DummyIme;->a:Lpac;

    .line 2
    .line 3
    if-eqz p0, :cond_0

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lpac;->P(Lpgc;)Lpfg;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    goto :goto_0

    .line 10
    :cond_0
    const/4 p0, 0x0

    .line 11
    :goto_0
    return-object p0
.end method

.method public final synthetic fJ(Lozm;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fK(Landroid/view/inputmethod/EditorInfo;ZLqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fL(Lqec;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fM(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fN()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fO([Landroid/view/inputmethod/CompletionInfo;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fP(Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fQ(Lqge;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fR(JJ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fS(Lpgc;IIII)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic fT(Ljava/lang/Runnable;)V
    .locals 0

    .line 1
    invoke-interface {p1}, Ljava/lang/Runnable;->run()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final synthetic fU(Lozm;I)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic l(IZ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final onClosing()V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic p(Lojj;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic s(Lozm;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic t(Lozm;Z)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic u(Lozm;ZZ)V
    .locals 0

    .line 1
    return-void
.end method

.method public final synthetic v()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method

.method public final synthetic w()Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    return p0
.end method
