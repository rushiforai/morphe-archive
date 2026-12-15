.class final Lwgv;
.super Lwgo;
.source "PG"


# instance fields
.field final synthetic b:Lwgw;


# direct methods
.method public constructor <init>(Lwgw;)V
    .locals 0

    .line 1
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lwgv;->b:Lwgw;

    .line 5
    .line 6
    invoke-direct {p0}, Lwgo;-><init>()V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final b()V
    .locals 4

    .line 1
    const/4 v0, 0x0

    .line 2
    new-array v1, v0, [Ljava/lang/Object;

    .line 3
    .line 4
    iget-object p0, p0, Lwgv;->b:Lwgw;

    .line 5
    .line 6
    iget-object p0, p0, Lwgw;->a:Lwgx;

    .line 7
    .line 8
    iget-object v2, p0, Lwgx;->m:Lcdy;

    .line 9
    .line 10
    const-string v3, "unlinkToDeath"

    .line 11
    .line 12
    invoke-virtual {v2, v3, v1}, Lcdy;->y(Ljava/lang/String;[Ljava/lang/Object;)V

    .line 13
    .line 14
    .line 15
    iget-object v1, p0, Lwgx;->l:Landroid/os/IInterface;

    .line 16
    .line 17
    check-cast v1, Lemk;

    .line 18
    .line 19
    iget-object v1, v1, Lemk;->a:Landroid/os/IBinder;

    .line 20
    .line 21
    iget-object v2, p0, Lwgx;->i:Landroid/os/IBinder$DeathRecipient;

    .line 22
    .line 23
    invoke-interface {v1, v2, v0}, Landroid/os/IBinder;->unlinkToDeath(Landroid/os/IBinder$DeathRecipient;I)Z

    .line 24
    .line 25
    .line 26
    const/4 v0, 0x0

    .line 27
    iput-object v0, p0, Lwgx;->l:Landroid/os/IInterface;

    .line 28
    .line 29
    invoke-static {p0}, Lwgx;->d(Lwgx;)V

    .line 30
    .line 31
    .line 32
    return-void
.end method
