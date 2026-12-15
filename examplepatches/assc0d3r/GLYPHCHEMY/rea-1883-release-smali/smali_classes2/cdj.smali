.class public Lcdj;
.super Landroid/app/Service;
.source "PG"

# interfaces
.implements Lcdh;


# instance fields
.field private final a:Lvlw;


# direct methods
.method public constructor <init>()V
    .locals 1

    .line 1
    invoke-direct {p0}, Landroid/app/Service;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v0, Lvlw;

    .line 5
    .line 6
    invoke-direct {v0, p0}, Lvlw;-><init>(Lcdh;)V

    .line 7
    .line 8
    .line 9
    iput-object v0, p0, Lcdj;->a:Lvlw;

    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final M()Lcdc;
    .locals 0

    .line 1
    iget-object p0, p0, Lcdj;->a:Lvlw;

    .line 2
    .line 3
    iget-object p0, p0, Lvlw;->a:Ljava/lang/Object;

    .line 4
    .line 5
    check-cast p0, Lcdc;

    .line 6
    .line 7
    return-object p0
.end method

.method public final onBind(Landroid/content/Intent;)Landroid/os/IBinder;
    .locals 1

    .line 1
    const-string v0, "intent"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lcdj;->a:Lvlw;

    .line 7
    .line 8
    sget-object p1, Lcda;->ON_START:Lcda;

    .line 9
    .line 10
    invoke-virtual {p0, p1}, Lvlw;->i(Lcda;)V

    .line 11
    .line 12
    .line 13
    const/4 p0, 0x0

    .line 14
    return-object p0
.end method

.method public onCreate()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcdj;->a:Lvlw;

    .line 2
    .line 3
    sget-object v1, Lcda;->ON_CREATE:Lcda;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lvlw;->i(Lcda;)V

    .line 6
    .line 7
    .line 8
    invoke-super {p0}, Landroid/app/Service;->onCreate()V

    .line 9
    .line 10
    .line 11
    return-void
.end method

.method public onDestroy()V
    .locals 2

    .line 1
    iget-object v0, p0, Lcdj;->a:Lvlw;

    .line 2
    .line 3
    sget-object v1, Lcda;->ON_STOP:Lcda;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lvlw;->i(Lcda;)V

    .line 6
    .line 7
    .line 8
    sget-object v1, Lcda;->ON_DESTROY:Lcda;

    .line 9
    .line 10
    invoke-virtual {v0, v1}, Lvlw;->i(Lcda;)V

    .line 11
    .line 12
    .line 13
    invoke-super {p0}, Landroid/app/Service;->onDestroy()V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final onStart(Landroid/content/Intent;I)V
    .locals 2

    .line 1
    iget-object v0, p0, Lcdj;->a:Lvlw;

    .line 2
    .line 3
    sget-object v1, Lcda;->ON_START:Lcda;

    .line 4
    .line 5
    invoke-virtual {v0, v1}, Lvlw;->i(Lcda;)V

    .line 6
    .line 7
    .line 8
    invoke-super {p0, p1, p2}, Landroid/app/Service;->onStart(Landroid/content/Intent;I)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
