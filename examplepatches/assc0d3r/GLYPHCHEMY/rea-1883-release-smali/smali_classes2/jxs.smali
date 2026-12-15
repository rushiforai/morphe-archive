.class public final synthetic Ljxs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Loaf;


# instance fields
.field public final synthetic a:Ljxt;

.field public final synthetic b:Landroid/app/Dialog;


# direct methods
.method public synthetic constructor <init>(Ljxt;Landroid/app/Dialog;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljxs;->a:Ljxt;

    .line 5
    .line 6
    iput-object p2, p0, Ljxs;->b:Landroid/app/Dialog;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/List;I)V
    .locals 2

    .line 1
    iget-object v0, p0, Ljxs;->a:Ljxt;

    .line 2
    .line 3
    iget-object v0, v0, Ljxt;->a:Ljxu;

    .line 4
    .line 5
    iget-object p0, p0, Ljxs;->b:Landroid/app/Dialog;

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    invoke-virtual {v0, p0, p1, p2, v1}, Ljxu;->b(Landroid/app/Dialog;Ljava/util/List;IZ)V

    .line 9
    .line 10
    .line 11
    return-void
.end method
