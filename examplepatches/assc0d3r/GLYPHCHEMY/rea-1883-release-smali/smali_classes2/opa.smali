.class public final Lopa;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Landroid/view/View;

.field public final b:Landroid/view/View;

.field final synthetic c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

.field private final d:Lacth;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;)V
    .locals 3

    .line 1
    const-string v0, "keyboardView"

    .line 2
    .line 3
    invoke-static {p2, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lopa;->c:Lcom/google/android/libraries/inputmethod/freecursor/FreeCursorKeyboard;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    const v0, 0x7f0b04f9

    .line 12
    .line 13
    .line 14
    invoke-virtual {p2, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 15
    .line 16
    .line 17
    move-result-object v0

    .line 18
    iput-object v0, p0, Lopa;->a:Landroid/view/View;

    .line 19
    .line 20
    const v0, 0x7f0b0500

    .line 21
    .line 22
    .line 23
    invoke-virtual {p2, v0}, Lcom/google/android/libraries/inputmethod/widgets/SoftKeyboardView;->findViewById(I)Landroid/view/View;

    .line 24
    .line 25
    .line 26
    move-result-object v0

    .line 27
    iput-object v0, p0, Lopa;->b:Landroid/view/View;

    .line 28
    .line 29
    new-instance v0, Lcuk;

    .line 30
    .line 31
    const/4 v1, 0x2

    .line 32
    const/4 v2, 0x0

    .line 33
    invoke-direct {v0, p1, v1, v2}, Lcuk;-><init>(Ljava/lang/Object;I[C)V

    .line 34
    .line 35
    .line 36
    const p1, 0x7f0b0363

    .line 37
    .line 38
    .line 39
    invoke-static {p2, p1, v0}, Lswq;->c(Landroid/view/ViewGroup;ILacxs;)Lacth;

    .line 40
    .line 41
    .line 42
    move-result-object p1

    .line 43
    iput-object p1, p0, Lopa;->d:Lacth;

    .line 44
    .line 45
    return-void
.end method


# virtual methods
.method public final a()Looz;
    .locals 0

    .line 1
    iget-object p0, p0, Lopa;->d:Lacth;

    .line 2
    .line 3
    invoke-interface {p0}, Lacth;->a()Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Looz;

    .line 8
    .line 9
    return-object p0
.end method

.method public final b()Looz;
    .locals 0

    .line 1
    iget-object p0, p0, Lopa;->d:Lacth;

    .line 2
    .line 3
    invoke-static {p0}, Lswq;->a(Lacth;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    check-cast p0, Looz;

    .line 8
    .line 9
    return-object p0
.end method
