.class final Lclt;
.super Lclx;
.source "PG"


# instance fields
.field private final a:Lclp;


# direct methods
.method public constructor <init>(Lckz;Ljava/lang/String;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "sql"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-direct {p0, p1, p2}, Lclx;-><init>(Lckz;Ljava/lang/String;)V

    .line 9
    .line 10
    .line 11
    invoke-interface {p1, p2}, Lckz;->m(Ljava/lang/String;)Lclp;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    iput-object p1, p0, Lclt;->a:Lclp;

    .line 16
    .line 17
    return-void
.end method


# virtual methods
.method public final a(I)D
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    const/16 p0, 0x15

    .line 5
    .line 6
    const-string p1, "no row"

    .line 7
    .line 8
    invoke-static {p0, p1}, Lbqh;->i(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Lactg;

    .line 12
    .line 13
    invoke-direct {p0}, Lactg;-><init>()V

    .line 14
    .line 15
    .line 16
    throw p0
.end method

.method public final b()I
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    const/4 p0, 0x0

    .line 5
    return p0
.end method

.method public final c(I)J
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    const/16 p0, 0x15

    .line 5
    .line 6
    const-string p1, "no row"

    .line 7
    .line 8
    invoke-static {p0, p1}, Lbqh;->i(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Lactg;

    .line 12
    .line 13
    invoke-direct {p0}, Lactg;-><init>()V

    .line 14
    .line 15
    .line 16
    throw p0
.end method

.method public final close()V
    .locals 1

    .line 1
    iget-object v0, p0, Lclt;->a:Lclp;

    .line 2
    .line 3
    invoke-virtual {v0}, Lclo;->close()V

    .line 4
    .line 5
    .line 6
    invoke-virtual {p0}, Lclx;->q()V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final d(I)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    const/16 p0, 0x15

    .line 5
    .line 6
    const-string p1, "no row"

    .line 7
    .line 8
    invoke-static {p0, p1}, Lbqh;->i(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Lactg;

    .line 12
    .line 13
    invoke-direct {p0}, Lactg;-><init>()V

    .line 14
    .line 15
    .line 16
    throw p0
.end method

.method public final e(I)Ljava/lang/String;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    const/16 p0, 0x15

    .line 5
    .line 6
    const-string p1, "no row"

    .line 7
    .line 8
    invoke-static {p0, p1}, Lbqh;->i(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Lactg;

    .line 12
    .line 13
    invoke-direct {p0}, Lactg;-><init>()V

    .line 14
    .line 15
    .line 16
    throw p0
.end method

.method public final f(I[B)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "value"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lclx;->p()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lclt;->a:Lclp;

    .line 12
    .line 13
    invoke-virtual {p0, p1, p2}, Lclo;->a(I[B)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final g(ID)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lclt;->a:Lclp;

    .line 5
    .line 6
    invoke-virtual {p0, p1, p2, p3}, Lclo;->b(ID)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final h(IJ)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lclt;->a:Lclp;

    .line 5
    .line 6
    invoke-virtual {p0, p1, p2, p3}, Lclo;->c(IJ)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final i(I)V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lclt;->a:Lclp;

    .line 5
    .line 6
    invoke-virtual {p0, p1}, Lclo;->d(I)V

    .line 7
    .line 8
    .line 9
    return-void
.end method

.method public final j(ILjava/lang/String;)V
    .locals 1

    .line 1
    if-nez p2, :cond_0

    .line 2
    .line 3
    const-string v0, "value"

    .line 4
    .line 5
    invoke-static {v0}, Lacyo;->i(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    :cond_0
    invoke-virtual {p0}, Lclx;->p()V

    .line 9
    .line 10
    .line 11
    iget-object p0, p0, Lclt;->a:Lclp;

    .line 12
    .line 13
    invoke-virtual {p0, p1, p2}, Lclo;->e(ILjava/lang/String;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final k()V
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    return-void
.end method

.method public final l(I)Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    const/16 p0, 0x15

    .line 5
    .line 6
    const-string p1, "no row"

    .line 7
    .line 8
    invoke-static {p0, p1}, Lbqh;->i(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Lactg;

    .line 12
    .line 13
    invoke-direct {p0}, Lactg;-><init>()V

    .line 14
    .line 15
    .line 16
    throw p0
.end method

.method public final m()Z
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    iget-object p0, p0, Lclt;->a:Lclp;

    .line 5
    .line 6
    iget-object p0, p0, Lclp;->a:Landroid/database/sqlite/SQLiteStatement;

    .line 7
    .line 8
    invoke-virtual {p0}, Landroid/database/sqlite/SQLiteStatement;->execute()V

    .line 9
    .line 10
    .line 11
    const/4 p0, 0x0

    .line 12
    return p0
.end method

.method public final n(I)[B
    .locals 0

    .line 1
    invoke-virtual {p0}, Lclx;->p()V

    .line 2
    .line 3
    .line 4
    const/16 p0, 0x15

    .line 5
    .line 6
    const-string p1, "no row"

    .line 7
    .line 8
    invoke-static {p0, p1}, Lbqh;->i(ILjava/lang/String;)V

    .line 9
    .line 10
    .line 11
    new-instance p0, Lactg;

    .line 12
    .line 13
    invoke-direct {p0}, Lactg;-><init>()V

    .line 14
    .line 15
    .line 16
    throw p0
.end method
