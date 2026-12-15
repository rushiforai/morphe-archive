.class final Lgg;
.super Liw;
.source "PG"


# instance fields
.field final synthetic a:Lgh;


# direct methods
.method public constructor <init>(Lgh;Landroid/view/View;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lgg;->a:Lgh;

    .line 2
    .line 3
    invoke-direct {p0, p2}, Liw;-><init>(Landroid/view/View;)V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a()Lft;
    .locals 0

    .line 1
    iget-object p0, p0, Lgg;->a:Lgh;

    .line 2
    .line 3
    iget-object p0, p0, Lgh;->a:Lgj;

    .line 4
    .line 5
    iget-object p0, p0, Lgj;->i:Lgi;

    .line 6
    .line 7
    if-nez p0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Lfn;->a()Lfm;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    :goto_0
    return-object p0
.end method

.method public final b()Z
    .locals 0

    .line 1
    iget-object p0, p0, Lgg;->a:Lgh;

    .line 2
    .line 3
    iget-object p0, p0, Lgh;->a:Lgj;

    .line 4
    .line 5
    invoke-virtual {p0}, Lgj;->m()Z

    .line 6
    .line 7
    .line 8
    const/4 p0, 0x1

    .line 9
    return p0
.end method

.method public final c()Z
    .locals 1

    .line 1
    iget-object p0, p0, Lgg;->a:Lgh;

    .line 2
    .line 3
    iget-object p0, p0, Lgh;->a:Lgj;

    .line 4
    .line 5
    iget-object v0, p0, Lgj;->k:Llkn;

    .line 6
    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    const/4 p0, 0x0

    .line 10
    goto :goto_0

    .line 11
    :cond_0
    invoke-virtual {p0}, Lgj;->k()Z

    .line 12
    .line 13
    .line 14
    const/4 p0, 0x1

    .line 15
    :goto_0
    return p0
.end method
