.class public final synthetic Lkrt;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lkti;


# instance fields
.field public final synthetic a:Lkrx;

.field public final synthetic b:Lkti;


# direct methods
.method public synthetic constructor <init>(Lkrx;Lkti;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lkrt;->a:Lkrx;

    .line 5
    .line 6
    iput-object p2, p0, Lkrt;->b:Lkti;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lktn;)V
    .locals 3

    .line 1
    new-instance v0, Lkru;

    .line 2
    .line 3
    iget-object v1, p0, Lkrt;->b:Lkti;

    .line 4
    .line 5
    const/4 v2, 0x0

    .line 6
    invoke-direct {v0, v1, p1, v2}, Lkru;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 7
    .line 8
    .line 9
    iget-object p0, p0, Lkrt;->a:Lkrx;

    .line 10
    .line 11
    iget-object p0, p0, Lkrx;->c:Lycf;

    .line 12
    .line 13
    invoke-interface {p0, v0}, Lycf;->execute(Ljava/lang/Runnable;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method
