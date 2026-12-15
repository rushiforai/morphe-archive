.class final Lffm;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lffr;


# direct methods
.method public constructor <init>(Lffr;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lffm;->a:Lffr;

    .line 5
    .line 6
    invoke-direct {p0}, Lpmi;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 1

    .line 1
    iget-object p0, p0, Lffm;->a:Lffr;

    .line 2
    .line 3
    iget-object v0, p0, Lffr;->f:Lfgp;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    invoke-virtual {v0}, Lfgp;->p()V

    .line 8
    .line 9
    .line 10
    :cond_0
    iget-boolean v0, p0, Lffr;->m:Z

    .line 11
    .line 12
    if-eqz v0, :cond_1

    .line 13
    .line 14
    invoke-virtual {p0}, Lffr;->B()V

    .line 15
    .line 16
    .line 17
    :cond_1
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Lffm;->a:Lffr;

    .line 2
    .line 3
    iget-boolean p1, p0, Lffr;->m:Z

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    invoke-virtual {p0}, Lffr;->B()V

    .line 8
    .line 9
    .line 10
    :cond_0
    return-void
.end method
