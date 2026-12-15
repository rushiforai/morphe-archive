.class final Ldg;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lfo;


# instance fields
.field final synthetic a:Ldh;

.field private b:Z


# direct methods
.method public constructor <init>(Ldh;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ldg;->a:Ldh;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Lfe;Z)V
    .locals 1

    .line 1
    iget-boolean p2, p0, Ldg;->b:Z

    .line 2
    .line 3
    if-nez p2, :cond_0

    .line 4
    .line 5
    const/4 p2, 0x1

    .line 6
    iput-boolean p2, p0, Ldg;->b:Z

    .line 7
    .line 8
    iget-object p2, p0, Ldg;->a:Ldh;

    .line 9
    .line 10
    iget-object v0, p2, Ldh;->c:Llu;

    .line 11
    .line 12
    invoke-virtual {v0}, Llu;->c()V

    .line 13
    .line 14
    .line 15
    iget-object p2, p2, Ldh;->a:Landroid/view/Window$Callback;

    .line 16
    .line 17
    const/16 v0, 0x6c

    .line 18
    .line 19
    invoke-interface {p2, v0, p1}, Landroid/view/Window$Callback;->onPanelClosed(ILandroid/view/Menu;)V

    .line 20
    .line 21
    .line 22
    const/4 p1, 0x0

    .line 23
    iput-boolean p1, p0, Ldg;->b:Z

    .line 24
    .line 25
    :cond_0
    return-void
.end method

.method public final b(Lfe;)Z
    .locals 1

    .line 1
    iget-object p0, p0, Ldg;->a:Ldh;

    .line 2
    .line 3
    iget-object p0, p0, Ldh;->a:Landroid/view/Window$Callback;

    .line 4
    .line 5
    const/16 v0, 0x6c

    .line 6
    .line 7
    invoke-interface {p0, v0, p1}, Landroid/view/Window$Callback;->onMenuOpened(ILandroid/view/Menu;)Z

    .line 8
    .line 9
    .line 10
    const/4 p0, 0x1

    .line 11
    return p0
.end method
