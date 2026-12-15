.class public final Lrbj;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lacxh;

.field public b:Lacxh;

.field public c:Lacxh;

.field public d:Lacxh;

.field public e:Lacxh;

.field public f:Lacxh;

.field private g:Ljava/lang/String;

.field private h:Lrbl;

.field private i:Ljava/util/List;

.field private j:Z


# direct methods
.method public constructor <init>()V
    .locals 2

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lrbi;

    .line 5
    .line 6
    const/4 v1, 0x0

    .line 7
    invoke-direct {v0, v1}, Lrbi;-><init>(I)V

    .line 8
    .line 9
    .line 10
    iput-object v0, p0, Lrbj;->a:Lacxh;

    .line 11
    .line 12
    new-instance v0, Lrbi;

    .line 13
    .line 14
    const/4 v1, 0x2

    .line 15
    invoke-direct {v0, v1}, Lrbi;-><init>(I)V

    .line 16
    .line 17
    .line 18
    iput-object v0, p0, Lrbj;->b:Lacxh;

    .line 19
    .line 20
    new-instance v0, Lrbi;

    .line 21
    .line 22
    const/4 v1, 0x3

    .line 23
    invoke-direct {v0, v1}, Lrbi;-><init>(I)V

    .line 24
    .line 25
    .line 26
    iput-object v0, p0, Lrbj;->c:Lacxh;

    .line 27
    .line 28
    new-instance v0, Lrbi;

    .line 29
    .line 30
    const/4 v1, 0x4

    .line 31
    invoke-direct {v0, v1}, Lrbi;-><init>(I)V

    .line 32
    .line 33
    .line 34
    iput-object v0, p0, Lrbj;->d:Lacxh;

    .line 35
    .line 36
    new-instance v0, Lrbi;

    .line 37
    .line 38
    const/4 v1, 0x5

    .line 39
    invoke-direct {v0, v1}, Lrbi;-><init>(I)V

    .line 40
    .line 41
    .line 42
    iput-object v0, p0, Lrbj;->e:Lacxh;

    .line 43
    .line 44
    new-instance v0, Lrbi;

    .line 45
    .line 46
    const/4 v1, 0x6

    .line 47
    invoke-direct {v0, v1}, Lrbi;-><init>(I)V

    .line 48
    .line 49
    .line 50
    iput-object v0, p0, Lrbj;->f:Lacxh;

    .line 51
    .line 52
    return-void
.end method


# virtual methods
.method public final a()Lrbk;
    .locals 12

    .line 1
    new-instance v0, Lrbk;

    .line 2
    .line 3
    iget-object v1, p0, Lrbj;->g:Ljava/lang/String;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    if-nez v1, :cond_0

    .line 7
    .line 8
    const-string v1, "source"

    .line 9
    .line 10
    invoke-static {v1}, Lacyo;->j(Ljava/lang/String;)V

    .line 11
    .line 12
    .line 13
    move-object v1, v2

    .line 14
    :cond_0
    iget-object v3, p0, Lrbj;->h:Lrbl;

    .line 15
    .line 16
    if-nez v3, :cond_1

    .line 17
    .line 18
    const-string v3, "category"

    .line 19
    .line 20
    invoke-static {v3}, Lacyo;->j(Ljava/lang/String;)V

    .line 21
    .line 22
    .line 23
    goto :goto_0

    .line 24
    :cond_1
    move-object v2, v3

    .line 25
    :goto_0
    iget-object v3, p0, Lrbj;->i:Ljava/util/List;

    .line 26
    .line 27
    iget-object v4, p0, Lrbj;->a:Lacxh;

    .line 28
    .line 29
    iget-object v5, p0, Lrbj;->b:Lacxh;

    .line 30
    .line 31
    iget-object v6, p0, Lrbj;->c:Lacxh;

    .line 32
    .line 33
    iget-object v7, p0, Lrbj;->d:Lacxh;

    .line 34
    .line 35
    iget-object v8, p0, Lrbj;->e:Lacxh;

    .line 36
    .line 37
    iget-object v9, p0, Lrbj;->f:Lacxh;

    .line 38
    .line 39
    iget-boolean v10, p0, Lrbj;->j:Z

    .line 40
    .line 41
    const/4 v11, 0x1

    .line 42
    invoke-direct/range {v0 .. v11}, Lrbk;-><init>(Ljava/lang/String;Lrbl;Ljava/util/List;Lacxh;Lacxh;Lacxh;Lacxh;Lacxh;Lacxh;ZZ)V

    .line 43
    .line 44
    .line 45
    return-object v0
.end method

.method public final b(Lrbl;)V
    .locals 1

    .line 1
    const-string v0, "category"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrbj;->h:Lrbl;

    .line 7
    .line 8
    return-void
.end method

.method public final c()V
    .locals 1

    .line 1
    const/4 v0, 0x1

    .line 2
    iput-boolean v0, p0, Lrbj;->j:Z

    .line 3
    .line 4
    return-void
.end method

.method public final d(Ljava/lang/String;)V
    .locals 1

    .line 1
    const-string v0, "source"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrbj;->g:Ljava/lang/String;

    .line 7
    .line 8
    return-void
.end method

.method public final e(Ljava/util/List;)V
    .locals 1

    .line 1
    const-string v0, "suggestionViews"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lrbj;->i:Ljava/util/List;

    .line 7
    .line 8
    return-void
.end method
