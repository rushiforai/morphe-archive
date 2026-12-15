.class public final Lbzj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lbzw;


# instance fields
.field final synthetic a:Ljava/lang/Runnable;

.field final synthetic b:Lbzl;


# direct methods
.method public constructor <init>(Ljava/lang/Runnable;Lbzl;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbzj;->a:Ljava/lang/Runnable;

    .line 2
    .line 3
    iput-object p2, p0, Lbzj;->b:Lbzl;

    .line 4
    .line 5
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 6
    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lcah;)V
    .locals 0

    .line 1
    return-void
.end method

.method public final b()V
    .locals 1

    .line 1
    iget-object v0, p0, Lbzj;->a:Ljava/lang/Runnable;

    .line 2
    .line 3
    invoke-interface {v0}, Ljava/lang/Runnable;->run()V

    .line 4
    .line 5
    .line 6
    iget-object v0, p0, Lbzj;->b:Lbzl;

    .line 7
    .line 8
    iget-object v0, v0, Lbzl;->l:Lbzy;

    .line 9
    .line 10
    invoke-virtual {v0, p0}, Lbzy;->c(Lbzw;)V

    .line 11
    .line 12
    .line 13
    return-void
.end method
