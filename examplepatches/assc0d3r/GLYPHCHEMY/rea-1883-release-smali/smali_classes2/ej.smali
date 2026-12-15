.class public final Lej;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Leg;


# instance fields
.field public final a:Landroid/view/ActionMode$Callback;

.field public final b:Landroid/content/Context;

.field final c:Ljava/util/ArrayList;

.field final d:Lbar;


# direct methods
.method public constructor <init>(Landroid/content/Context;Landroid/view/ActionMode$Callback;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lej;->b:Landroid/content/Context;

    .line 5
    .line 6
    iput-object p2, p0, Lej;->a:Landroid/view/ActionMode$Callback;

    .line 7
    .line 8
    new-instance p1, Ljava/util/ArrayList;

    .line 9
    .line 10
    invoke-direct {p1}, Ljava/util/ArrayList;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Lej;->c:Ljava/util/ArrayList;

    .line 14
    .line 15
    new-instance p1, Lbar;

    .line 16
    .line 17
    const/4 p2, 0x0

    .line 18
    invoke-direct {p1, p2}, Lbar;-><init>(I)V

    .line 19
    .line 20
    .line 21
    iput-object p1, p0, Lej;->d:Lbar;

    .line 22
    .line 23
    return-void
.end method


# virtual methods
.method public final a(Leh;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final b(Leh;Landroid/view/MenuItem;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final c(Leh;Landroid/view/Menu;)Z
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final d(Leh;Landroid/view/Menu;)V
    .locals 0

    .line 1
    const/4 p0, 0x0

    .line 2
    throw p0
.end method

.method public final e(Leh;)Landroid/view/ActionMode;
    .locals 5

    .line 1
    iget-object v0, p0, Lej;->c:Ljava/util/ArrayList;

    .line 2
    .line 3
    invoke-virtual {v0}, Ljava/util/ArrayList;->size()I

    .line 4
    .line 5
    .line 6
    move-result v1

    .line 7
    const/4 v2, 0x0

    .line 8
    :goto_0
    if-ge v2, v1, :cond_1

    .line 9
    .line 10
    invoke-virtual {v0, v2}, Ljava/util/ArrayList;->get(I)Ljava/lang/Object;

    .line 11
    .line 12
    .line 13
    move-result-object v3

    .line 14
    check-cast v3, Lek;

    .line 15
    .line 16
    if-eqz v3, :cond_0

    .line 17
    .line 18
    iget-object v4, v3, Lek;->b:Leh;

    .line 19
    .line 20
    if-eq v4, p1, :cond_2

    .line 21
    .line 22
    :cond_0
    add-int/lit8 v2, v2, 0x1

    .line 23
    .line 24
    goto :goto_0

    .line 25
    :cond_1
    iget-object p0, p0, Lej;->b:Landroid/content/Context;

    .line 26
    .line 27
    new-instance v3, Lek;

    .line 28
    .line 29
    invoke-direct {v3, p0, p1}, Lek;-><init>(Landroid/content/Context;Leh;)V

    .line 30
    .line 31
    .line 32
    invoke-virtual {v0, v3}, Ljava/util/ArrayList;->add(Ljava/lang/Object;)Z

    .line 33
    .line 34
    .line 35
    :cond_2
    return-object v3
.end method

.method public final f(Landroid/view/Menu;)Landroid/view/Menu;
    .locals 2

    .line 1
    iget-object v0, p0, Lej;->d:Lbar;

    .line 2
    .line 3
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    move-result-object v1

    .line 7
    check-cast v1, Landroid/view/Menu;

    .line 8
    .line 9
    if-nez v1, :cond_0

    .line 10
    .line 11
    iget-object p0, p0, Lej;->b:Landroid/content/Context;

    .line 12
    .line 13
    new-instance v1, Lfs;

    .line 14
    .line 15
    invoke-direct {v1, p0, p1}, Lfs;-><init>(Landroid/content/Context;Lblm;)V

    .line 16
    .line 17
    .line 18
    invoke-virtual {v0, p1, v1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 19
    .line 20
    .line 21
    :cond_0
    return-object v1
.end method
