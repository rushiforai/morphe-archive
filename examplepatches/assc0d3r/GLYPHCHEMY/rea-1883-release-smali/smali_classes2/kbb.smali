.class final Lkbb;
.super Lphe;
.source "PG"


# instance fields
.field final synthetic a:Lkbe;


# direct methods
.method public constructor <init>(Lkbe;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkbb;->a:Lkbe;

    .line 5
    .line 6
    invoke-direct {p0}, Lphe;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final d(Lpho;)V
    .locals 1

    .line 1
    sget-object p1, Lmsa;->a:Lmsa;

    .line 2
    .line 3
    invoke-static {p1}, Lmtq;->r(Lmsa;)Z

    .line 4
    .line 5
    .line 6
    move-result p1

    .line 7
    if-eqz p1, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lkbb;->a:Lkbe;

    .line 10
    .line 11
    iget-object p1, p0, Lkbe;->e:Lkao;

    .line 12
    .line 13
    invoke-static {}, Lpmj;->a()Landroid/view/inputmethod/EditorInfo;

    .line 14
    .line 15
    .line 16
    move-result-object v0

    .line 17
    iget-boolean p0, p0, Lkbe;->k:Z

    .line 18
    .line 19
    invoke-virtual {p1, v0, p0}, Lkao;->o(Landroid/view/inputmethod/EditorInfo;Z)Z

    .line 20
    .line 21
    .line 22
    move-result p0

    .line 23
    if-nez p0, :cond_0

    .line 24
    .line 25
    invoke-static {}, Lmtq;->i()V

    .line 26
    .line 27
    .line 28
    :cond_0
    return-void
.end method
