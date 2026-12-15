.class final Lfgs;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lfgt;


# direct methods
.method public constructor <init>(Lfgt;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lfgs;->a:Lfgt;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final c()V
    .locals 0

    .line 1
    iget-object p0, p0, Lfgs;->a:Lfgt;

    .line 2
    .line 3
    invoke-static {p0}, Lfgt;->c(Lfgt;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method

.method public final d(Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    sget-object p2, Lfgt;->a:Lrfe;

    .line 2
    .line 3
    invoke-static {p1}, Lodi;->n(Landroid/view/inputmethod/EditorInfo;)Ljava/lang/String;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p2, p1}, Lrfh;->k(Ljava/lang/Object;)Z

    .line 8
    .line 9
    .line 10
    move-result p1

    .line 11
    iget-object p0, p0, Lfgs;->a:Lfgt;

    .line 12
    .line 13
    iput-boolean p1, p0, Lfgt;->d:Z

    .line 14
    .line 15
    if-eqz p1, :cond_0

    .line 16
    .line 17
    new-instance p1, Landroid/os/Bundle;

    .line 18
    .line 19
    invoke-direct {p1}, Landroid/os/Bundle;-><init>()V

    .line 20
    .line 21
    .line 22
    const/4 p2, 0x1

    .line 23
    const-string p3, "SIGNBOARD_ENABLED"

    .line 24
    .line 25
    invoke-virtual {p1, p3, p2}, Landroid/os/Bundle;->putBoolean(Ljava/lang/String;Z)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Lfgt;->b:Lffr;

    .line 29
    .line 30
    invoke-virtual {p0}, Lojv;->aj()Loki;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    invoke-static {p0}, Lpjh;->G(Loki;)Lpfg;

    .line 35
    .line 36
    .line 37
    move-result-object p0

    .line 38
    invoke-interface {p0, p3, p1}, Lpfg;->A(Ljava/lang/String;Landroid/os/Bundle;)V

    .line 39
    .line 40
    .line 41
    :cond_0
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lfgs;->a:Lfgt;

    .line 2
    .line 3
    iget-boolean p1, p0, Lfgt;->i:Z

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-static {p0}, Lfgt;->c(Lfgt;)V

    .line 8
    .line 9
    .line 10
    invoke-virtual {p0}, Lfgt;->a()V

    .line 11
    .line 12
    .line 13
    :cond_0
    return-void
.end method
