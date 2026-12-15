.class public final synthetic Lksi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroid/content/DialogInterface$OnClickListener;


# instance fields
.field public final synthetic a:Lksj;

.field public final synthetic b:Z

.field public final synthetic c:Lqey;


# direct methods
.method public synthetic constructor <init>(Lksj;ZLqey;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lksi;->a:Lksj;

    .line 5
    .line 6
    iput-boolean p2, p0, Lksi;->b:Z

    .line 7
    .line 8
    iput-object p3, p0, Lksi;->c:Lqey;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final onClick(Landroid/content/DialogInterface;I)V
    .locals 0

    .line 1
    iget-object p1, p0, Lksi;->a:Lksj;

    .line 2
    .line 3
    iget-object p1, p1, Lksj;->c:Lksk;

    .line 4
    .line 5
    iget-boolean p2, p0, Lksi;->b:Z

    .line 6
    .line 7
    iget-object p0, p0, Lksi;->c:Lqey;

    .line 8
    .line 9
    invoke-virtual {p1, p2, p0}, Lksk;->a(ZLqey;)V

    .line 10
    .line 11
    .line 12
    return-void
.end method
