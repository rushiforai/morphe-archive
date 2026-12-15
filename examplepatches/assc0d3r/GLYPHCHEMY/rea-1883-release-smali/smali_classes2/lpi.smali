.class public final synthetic Llpi;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lllv;


# instance fields
.field public final synthetic a:Llpq;

.field public final synthetic b:Ljava/util/concurrent/atomic/AtomicReference;

.field public final synthetic c:Llox;

.field public final synthetic d:Llpf;

.field public final synthetic e:Llyr;


# direct methods
.method public synthetic constructor <init>(Llpq;Ljava/util/concurrent/atomic/AtomicReference;Llox;Llpf;Llyr;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llpi;->a:Llpq;

    .line 5
    .line 6
    iput-object p2, p0, Llpi;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 7
    .line 8
    iput-object p3, p0, Llpi;->c:Llox;

    .line 9
    .line 10
    iput-object p4, p0, Llpi;->d:Llpf;

    .line 11
    .line 12
    iput-object p5, p0, Llpi;->e:Llyr;

    .line 13
    .line 14
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Ljava/lang/Object;)V
    .locals 4

    .line 1
    iget-object v0, p0, Llpi;->b:Ljava/util/concurrent/atomic/AtomicReference;

    .line 2
    .line 3
    check-cast p1, Llpr;

    .line 4
    .line 5
    new-instance v1, Llpo;

    .line 6
    .line 7
    check-cast p2, Llhc;

    .line 8
    .line 9
    iget-object v2, p0, Llpi;->a:Llpq;

    .line 10
    .line 11
    iget-object v3, p0, Llpi;->c:Llox;

    .line 12
    .line 13
    invoke-direct {v1, v2, v0, p2, v3}, Llpo;-><init>(Llpq;Ljava/util/concurrent/atomic/AtomicReference;Llhc;Llox;)V

    .line 14
    .line 15
    .line 16
    invoke-virtual {p1}, Llmj;->u()Landroid/os/IInterface;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    check-cast p1, Llph;

    .line 21
    .line 22
    iget-object p2, p0, Llpi;->d:Llpf;

    .line 23
    .line 24
    iget-object p0, p0, Llpi;->e:Llyr;

    .line 25
    .line 26
    invoke-virtual {p1, v1, p2, p0}, Llph;->e(Llpg;Llpf;Llyr;)V

    .line 27
    .line 28
    .line 29
    return-void
.end method
