.class public final synthetic Lfbn;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Llp;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Ldh;I)V
    .locals 0

    .line 1
    iput p2, p0, Lfbn;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Lfbn;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Lfbs;I)V
    .locals 0

    .line 9
    iput p2, p0, Lfbn;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Lfbn;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final a(Landroid/view/MenuItem;)Z
    .locals 2

    .line 1
    iget v0, p0, Lfbn;->$cid:I

    .line 2
    .line 3
    const/4 v1, 0x0

    .line 4
    if-eqz v0, :cond_0

    .line 5
    .line 6
    iget-object p0, p0, Lfbn;->a:Ljava/lang/Object;

    .line 7
    .line 8
    check-cast p0, Ldh;

    .line 9
    .line 10
    iget-object p0, p0, Ldh;->a:Landroid/view/Window$Callback;

    .line 11
    .line 12
    invoke-interface {p0, v1, p1}, Landroid/view/Window$Callback;->onMenuItemSelected(ILandroid/view/MenuItem;)Z

    .line 13
    .line 14
    .line 15
    move-result v1

    .line 16
    goto :goto_0

    .line 17
    :cond_0
    check-cast p1, Lfg;

    .line 18
    .line 19
    iget p1, p1, Lfg;->a:I

    .line 20
    .line 21
    const/4 v0, 0x1

    .line 22
    if-ne p1, v0, :cond_1

    .line 23
    .line 24
    iget-object p0, p0, Lfbn;->a:Ljava/lang/Object;

    .line 25
    .line 26
    check-cast p0, Lfbs;

    .line 27
    .line 28
    invoke-virtual {p0}, Lfbs;->aC()V

    .line 29
    .line 30
    .line 31
    move v1, v0

    .line 32
    :cond_1
    :goto_0
    return v1
.end method
