.class public final synthetic Llxk;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/os/IBinder$DeathRecipient;


# instance fields
.field public final synthetic a:Llxo;

.field public final synthetic b:Lyco;


# direct methods
.method public synthetic constructor <init>(Llxo;Lyco;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llxk;->a:Llxo;

    .line 5
    .line 6
    iput-object p2, p0, Llxk;->b:Lyco;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final binderDied()V
    .locals 3

    .line 1
    sget-object v0, Llxo;->a:Luey;

    .line 2
    .line 3
    const-string v1, "Binder died"

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Luey;->h(Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Llxk;->a:Llxo;

    .line 9
    .line 10
    iget-object v0, v0, Llxo;->i:Llug;

    .line 11
    .line 12
    sget-object v1, Lufj;->cp:Lufj;

    .line 13
    .line 14
    invoke-interface {v0, v1}, Llug;->e(Lufj;)V

    .line 15
    .line 16
    .line 17
    const/4 v0, 0x1

    .line 18
    invoke-static {v0}, Ljava/lang/Integer;->valueOf(I)Ljava/lang/Integer;

    .line 19
    .line 20
    .line 21
    move-result-object v0

    .line 22
    new-instance v1, Lwrl;

    .line 23
    .line 24
    const/4 v2, 0x0

    .line 25
    invoke-direct {v1, v2, v0}, Lwrl;-><init>(Ljava/lang/Object;Ljava/lang/Object;)V

    .line 26
    .line 27
    .line 28
    iget-object p0, p0, Llxk;->b:Lyco;

    .line 29
    .line 30
    invoke-virtual {p0, v1}, Lyco;->n(Ljava/lang/Object;)Z

    .line 31
    .line 32
    .line 33
    return-void
.end method
