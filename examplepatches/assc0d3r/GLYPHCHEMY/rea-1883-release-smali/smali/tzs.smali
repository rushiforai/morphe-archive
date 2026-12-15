.class public final synthetic Ltzs;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# instance fields
.field private final synthetic $cid:I

.field public final synthetic a:Landroid/content/Context;

.field public final synthetic b:Ljava/lang/Object;

.field public final synthetic c:Ljava/lang/Object;

.field public final synthetic d:Ljava/lang/Object;

.field public final synthetic e:Ljava/lang/Object;


# direct methods
.method public synthetic constructor <init>(Ljava/util/concurrent/Executor;Labso;Landroid/content/Context;Lwrk;Lysr;I)V
    .locals 0

    .line 1
    iput p6, p0, Ltzs;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Ltzs;->b:Ljava/lang/Object;

    .line 7
    .line 8
    iput-object p2, p0, Ltzs;->c:Ljava/lang/Object;

    .line 9
    .line 10
    iput-object p3, p0, Ltzs;->a:Landroid/content/Context;

    .line 11
    .line 12
    iput-object p4, p0, Ltzs;->d:Ljava/lang/Object;

    .line 13
    .line 14
    iput-object p5, p0, Ltzs;->e:Ljava/lang/Object;

    .line 15
    .line 16
    return-void
.end method

.method public synthetic constructor <init>(Lsml;Landroid/content/Context;Lsmh;Lsmo;Lwsj;I)V
    .locals 0

    .line 17
    iput p6, p0, Ltzs;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    iput-object p1, p0, Ltzs;->d:Ljava/lang/Object;

    iput-object p2, p0, Ltzs;->a:Landroid/content/Context;

    iput-object p3, p0, Ltzs;->e:Ljava/lang/Object;

    iput-object p4, p0, Ltzs;->c:Ljava/lang/Object;

    iput-object p5, p0, Ltzs;->b:Ljava/lang/Object;

    return-void
.end method


# virtual methods
.method public final get()Ljava/lang/Object;
    .locals 4

    .line 1
    iget v0, p0, Ltzs;->$cid:I

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    iget-object v0, p0, Ltzs;->b:Ljava/lang/Object;

    .line 6
    .line 7
    iget-object v1, p0, Ltzs;->c:Ljava/lang/Object;

    .line 8
    .line 9
    iget-object v2, p0, Ltzs;->e:Ljava/lang/Object;

    .line 10
    .line 11
    iget-object v3, p0, Ltzs;->a:Landroid/content/Context;

    .line 12
    .line 13
    iget-object p0, p0, Ltzs;->d:Ljava/lang/Object;

    .line 14
    .line 15
    invoke-interface {p0, v3, v2, v1, v0}, Lsml;->a(Landroid/content/Context;Lsmh;Lsmo;Lwsj;)Lsmk;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    goto :goto_0

    .line 20
    :cond_0
    new-instance v0, Ltzr;

    .line 21
    .line 22
    iget-object v1, p0, Ltzs;->b:Ljava/lang/Object;

    .line 23
    .line 24
    invoke-direct {v0, v1}, Ltzr;-><init>(Ljava/util/concurrent/Executor;)V

    .line 25
    .line 26
    .line 27
    iget-object v1, p0, Ltzs;->c:Ljava/lang/Object;

    .line 28
    .line 29
    new-instance v2, Luri;

    .line 30
    .line 31
    invoke-interface {v1}, Labso;->get()Ljava/lang/Object;

    .line 32
    .line 33
    .line 34
    move-result-object v1

    .line 35
    invoke-static {v1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 36
    .line 37
    .line 38
    new-instance v3, Ladxy;

    .line 39
    .line 40
    invoke-direct {v3, v1}, Ladxy;-><init>(Ljava/lang/Object;)V

    .line 41
    .line 42
    .line 43
    invoke-direct {v2, v3}, Luri;-><init>(Ladxy;)V

    .line 44
    .line 45
    .line 46
    iget-object v1, p0, Ltzs;->a:Landroid/content/Context;

    .line 47
    .line 48
    new-instance v3, Lurx;

    .line 49
    .line 50
    invoke-direct {v3, v2, v1, v0}, Lurx;-><init>(Lury;Landroid/content/Context;Ljava/util/concurrent/Executor;)V

    .line 51
    .line 52
    .line 53
    iget-object v0, p0, Ltzs;->d:Ljava/lang/Object;

    .line 54
    .line 55
    check-cast v0, Lwrt;

    .line 56
    .line 57
    iget-object v0, v0, Lwrt;->a:Ljava/lang/Object;

    .line 58
    .line 59
    invoke-virtual {v3, v0}, Lurx;->h(Luru;)V

    .line 60
    .line 61
    .line 62
    iget-object p0, p0, Ltzs;->e:Ljava/lang/Object;

    .line 63
    .line 64
    new-instance v0, Ltzp;

    .line 65
    .line 66
    check-cast p0, Lysr;

    .line 67
    .line 68
    invoke-direct {v0, v1, v3, p0}, Ltzp;-><init>(Landroid/content/Context;Lurx;Lysr;)V

    .line 69
    .line 70
    .line 71
    move-object p0, v0

    .line 72
    :goto_0
    return-object p0
.end method
