.class public final Lkhg;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public a:Lwsj;

.field public b:Landroid/widget/ImageView;

.field public c:Landroid/graphics/drawable/Drawable;

.field public d:Lycb;

.field final synthetic e:Lkhh;


# direct methods
.method public constructor <init>(Lkhh;Lwsj;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkhg;->e:Lkhh;

    .line 5
    .line 6
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 7
    .line 8
    .line 9
    iput-object p2, p0, Lkhg;->a:Lwsj;

    .line 10
    .line 11
    return-void
.end method

.method public static bridge synthetic c(Lkhg;)V
    .locals 1

    .line 1
    const/4 v0, 0x0

    .line 2
    iput-object v0, p0, Lkhg;->d:Lycb;

    .line 3
    .line 4
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lkhg;->d:Lycb;

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    iput-object v1, p0, Lkhg;->d:Lycb;

    .line 5
    .line 6
    if-eqz v0, :cond_0

    .line 7
    .line 8
    const/4 p0, 0x0

    .line 9
    invoke-interface {v0, p0}, Lycb;->cancel(Z)Z

    .line 10
    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method final b()V
    .locals 4

    .line 1
    iget-object v0, p0, Lkhg;->b:Landroid/widget/ImageView;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    invoke-virtual {p0}, Lkhg;->a()V

    .line 6
    .line 7
    .line 8
    const/4 v0, 0x0

    .line 9
    iput-object v0, p0, Lkhg;->c:Landroid/graphics/drawable/Drawable;

    .line 10
    .line 11
    iget-object v0, p0, Lkhg;->e:Lkhh;

    .line 12
    .line 13
    iget-object v1, v0, Lkhh;->e:Lkih;

    .line 14
    .line 15
    invoke-virtual {v1}, Lkih;->q()Z

    .line 16
    .line 17
    .line 18
    move-result v1

    .line 19
    invoke-static {v1}, Lkhh;->a(Z)F

    .line 20
    .line 21
    .line 22
    move-result v1

    .line 23
    iget-object v2, p0, Lkhg;->a:Lwsj;

    .line 24
    .line 25
    invoke-interface {v2}, Lwsj;->get()Ljava/lang/Object;

    .line 26
    .line 27
    .line 28
    move-result-object v2

    .line 29
    check-cast v2, Lrrp;

    .line 30
    .line 31
    iget-object v3, v0, Lkhh;->b:Landroid/content/Context;

    .line 32
    .line 33
    iget v0, v0, Lkhh;->d:I

    .line 34
    .line 35
    invoke-static {v3, v2, v0, v1}, Lkhh;->b(Landroid/content/Context;Lrrp;IF)Lycb;

    .line 36
    .line 37
    .line 38
    move-result-object v0

    .line 39
    iput-object v0, p0, Lkhg;->d:Lycb;

    .line 40
    .line 41
    new-instance v1, Liwe;

    .line 42
    .line 43
    const/4 v2, 0x3

    .line 44
    invoke-direct {v1, p0, v0, v2}, Liwe;-><init>(Lkhg;Lycb;I)V

    .line 45
    .line 46
    .line 47
    sget-object p0, Lnqi;->a:Lnqi;

    .line 48
    .line 49
    invoke-static {v0, v1, p0}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 50
    .line 51
    .line 52
    :cond_0
    return-void
.end method
