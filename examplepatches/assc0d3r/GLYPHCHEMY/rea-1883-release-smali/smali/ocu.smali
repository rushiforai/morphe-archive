.class final Locu;
.super Lpmi;
.source "PG"


# instance fields
.field final synthetic a:Lodb;


# direct methods
.method public constructor <init>(Lodb;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Locu;->a:Lodb;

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
    iget-object p0, p0, Locu;->a:Lodb;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    iput-object v0, p0, Lodb;->k:Lj$/time/Instant;

    .line 5
    .line 6
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    iget-object p0, p0, Locu;->a:Lodb;

    .line 2
    .line 3
    invoke-virtual {p0}, Lodb;->e()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lodb;->b()V

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lodb;->i:Landroid/view/inputmethod/EditorInfo;

    .line 11
    .line 12
    iput-object v0, p0, Lodb;->h:Locz;

    .line 13
    .line 14
    return-void
.end method

.method public final d(Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    sget-object p2, Lodi;->a:Landroid/view/inputmethod/EditorInfo;

    .line 2
    .line 3
    iget p2, p1, Landroid/view/inputmethod/EditorInfo;->inputType:I

    .line 4
    .line 5
    iget-object p3, p0, Locu;->a:Lodb;

    .line 6
    .line 7
    if-nez p2, :cond_0

    .line 8
    .line 9
    invoke-static {p3}, Lodb;->k(Lodb;)V

    .line 10
    .line 11
    .line 12
    invoke-virtual {p0}, Lpmi;->c()V

    .line 13
    .line 14
    .line 15
    goto :goto_1

    .line 16
    :cond_0
    invoke-virtual {p3}, Lodb;->e()V

    .line 17
    .line 18
    .line 19
    iput-object p1, p3, Lodb;->i:Landroid/view/inputmethod/EditorInfo;

    .line 20
    .line 21
    iget-boolean p0, p3, Lodb;->l:Z

    .line 22
    .line 23
    if-eqz p0, :cond_1

    .line 24
    .line 25
    invoke-static {p3}, Lodb;->k(Lodb;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p3, Lodb;->b:Lphq;

    .line 29
    .line 30
    invoke-interface {p0}, Lphq;->b()Lpix;

    .line 31
    .line 32
    .line 33
    move-result-object p0

    .line 34
    goto :goto_0

    .line 35
    :cond_1
    const/4 p0, 0x0

    .line 36
    :goto_0
    iget-object p2, p3, Lodb;->j:Ljava/lang/String;

    .line 37
    .line 38
    invoke-virtual {p3, p1, p2, p0}, Lodb;->j(Landroid/view/inputmethod/EditorInfo;Ljava/lang/String;Lpix;)V

    .line 39
    .line 40
    .line 41
    :goto_1
    return-void
.end method

.method public final hw(Landroid/view/inputmethod/EditorInfo;Landroid/view/inputmethod/EditorInfo;ZZ)V
    .locals 0

    .line 1
    iget-object p0, p0, Locu;->a:Lodb;

    .line 2
    .line 3
    invoke-static {}, Lj$/time/Instant;->now()Lj$/time/Instant;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    iput-object p1, p0, Lodb;->k:Lj$/time/Instant;

    .line 8
    .line 9
    return-void
.end method
