.class Leu;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field final a:Landroid/content/Context;

.field public b:Lbar;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Leu;->a:Landroid/content/Context;

    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method final a(Landroid/view/MenuItem;)Landroid/view/MenuItem;
    .locals 2

    .line 1
    instance-of v0, p1, Lbln;

    .line 2
    .line 3
    if-eqz v0, :cond_2

    .line 4
    .line 5
    check-cast p1, Lbln;

    .line 6
    .line 7
    iget-object v0, p0, Leu;->b:Lbar;

    .line 8
    .line 9
    if-nez v0, :cond_0

    .line 10
    .line 11
    new-instance v0, Lbar;

    .line 12
    .line 13
    const/4 v1, 0x0

    .line 14
    invoke-direct {v0, v1}, Lbar;-><init>(I)V

    .line 15
    .line 16
    .line 17
    iput-object v0, p0, Leu;->b:Lbar;

    .line 18
    .line 19
    :cond_0
    invoke-virtual {v0, p1}, Lbar;->get(Ljava/lang/Object;)Ljava/lang/Object;

    .line 20
    .line 21
    .line 22
    move-result-object v0

    .line 23
    check-cast v0, Landroid/view/MenuItem;

    .line 24
    .line 25
    if-nez v0, :cond_1

    .line 26
    .line 27
    iget-object v0, p0, Leu;->a:Landroid/content/Context;

    .line 28
    .line 29
    new-instance v1, Lfl;

    .line 30
    .line 31
    invoke-direct {v1, v0, p1}, Lfl;-><init>(Landroid/content/Context;Lbln;)V

    .line 32
    .line 33
    .line 34
    iget-object p0, p0, Leu;->b:Lbar;

    .line 35
    .line 36
    invoke-virtual {p0, p1, v1}, Lbar;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

    .line 37
    .line 38
    .line 39
    move-object p1, v1

    .line 40
    goto :goto_0

    .line 41
    :cond_1
    move-object p1, v0

    .line 42
    :cond_2
    :goto_0
    return-object p1
.end method
