.class public final Lnkp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lmzz;


# instance fields
.field final synthetic a:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;


# direct methods
.method public constructor <init>(Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lnkp;->a:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final a()Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;
    .locals 1

    .line 1
    iget-object p0, p0, Lnkp;->a:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 2
    .line 3
    iget-object v0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->b:Lmzq;

    .line 4
    .line 5
    invoke-virtual {v0, p0}, Lmzq;->e(Landroid/view/ViewGroup;)Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    return-object p0
.end method

.method public final b(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;I)V
    .locals 2

    .line 1
    iget-object p0, p0, Lnkp;->a:Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;

    .line 2
    .line 3
    iget-object p3, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->a:Lwqz;

    .line 4
    .line 5
    const/4 v0, 0x0

    .line 6
    if-eqz p3, :cond_0

    .line 7
    .line 8
    sget-object p3, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;

    .line 9
    .line 10
    iget-object v1, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->a:Lwqz;

    .line 11
    .line 12
    invoke-interface {v1, p2}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 13
    .line 14
    .line 15
    move-result-object v1

    .line 16
    invoke-virtual {p3, v1}, Ljava/lang/Boolean;->equals(Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result p3

    .line 20
    if-eqz p3, :cond_0

    .line 21
    .line 22
    const/4 v0, 0x1

    .line 23
    :cond_0
    iget-object p0, p0, Lcom/google/android/libraries/inputmethod/companionwidget/WidgetAccessPointsPanel;->b:Lmzq;

    .line 24
    .line 25
    invoke-virtual {p0, p2, v0}, Lmzq;->c(Lmvd;Z)Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;

    .line 26
    .line 27
    .line 28
    move-result-object p0

    .line 29
    invoke-static {p1, p2, p0}, Lmug;->g(Lcom/google/android/libraries/inputmethod/widgets/SoftKeyView;Lmvd;Lcom/google/android/libraries/inputmethod/metadata/SoftKeyDef;)V

    .line 30
    .line 31
    .line 32
    return-void
.end method
