.class public final synthetic Ltoo;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/DialogInterface$OnDismissListener;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(Lq;I)V
    .locals 0

    .line 1
    iput p2, p0, Ltoo;->$cid:I

    .line 2
    .line 3
    iput-object p1, p0, Ltoo;->a:Ljava/lang/Object;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method

.method public synthetic constructor <init>(Ltoq;I)V
    .locals 0

    .line 9
    iput p2, p0, Ltoo;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltoo;->a:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final onDismiss(Landroid/content/DialogInterface;)V
    .locals 0

    .line 1
    iget p1, p0, Ltoo;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Ltoo;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz p1, :cond_0

    .line 6
    .line 7
    check-cast p0, Lq;

    .line 8
    .line 9
    iget-object p1, p0, Lq;->e:Landroid/app/Dialog;

    .line 10
    .line 11
    if-eqz p1, :cond_1

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Lq;->onDismiss(Landroid/content/DialogInterface;)V

    .line 14
    .line 15
    .line 16
    goto :goto_0

    .line 17
    :cond_0
    check-cast p0, Ltoq;

    .line 18
    .line 19
    iget-object p0, p0, Ltoq;->g:Lriv;

    .line 20
    .line 21
    invoke-virtual {p0}, Lriv;->f()V

    .line 22
    .line 23
    .line 24
    :cond_1
    :goto_0
    return-void
.end method
