.class final Lglc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Lgld;

.field final synthetic b:Lglf;


# direct methods
.method public constructor <init>(Lglf;Lgld;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lglc;->a:Lgld;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lglc;->b:Lglf;

    .line 7
    .line 8
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lglc;->b:Lglf;

    .line 2
    .line 3
    iget-object p1, p1, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 4
    .line 5
    iget-object p0, p0, Lglc;->a:Lgld;

    .line 6
    .line 7
    sget-object v0, Lglf;->b:Lgld;

    .line 8
    .line 9
    invoke-static {p1, p0, v0}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 10
    .line 11
    .line 12
    return-void
.end method

.method public final synthetic b(Ljava/lang/Object;)V
    .locals 4

    .line 1
    check-cast p1, Lgma;

    .line 2
    .line 3
    new-instance v0, Lgld;

    .line 4
    .line 5
    sget-object v1, Lgle;->c:Lgle;

    .line 6
    .line 7
    invoke-direct {v0, v1, p1}, Lgld;-><init>(Lgle;Lgma;)V

    .line 8
    .line 9
    .line 10
    iget-object v1, p0, Lglc;->b:Lglf;

    .line 11
    .line 12
    iget-object v1, v1, Lglf;->e:Ljava/util/concurrent/atomic/AtomicReference;

    .line 13
    .line 14
    iget-object p0, p0, Lglc;->a:Lgld;

    .line 15
    .line 16
    invoke-static {v1, p0, v0}, La;->m(Ljava/util/concurrent/atomic/AtomicReference;Ljava/lang/Object;Ljava/lang/Object;)Z

    .line 17
    .line 18
    .line 19
    move-result p0

    .line 20
    if-eqz p0, :cond_0

    .line 21
    .line 22
    sget-object p0, Lglf;->a:Lxhg;

    .line 23
    .line 24
    invoke-virtual {p0}, Lxgw;->b()Lxhu;

    .line 25
    .line 26
    .line 27
    move-result-object p0

    .line 28
    check-cast p0, Lxhd;

    .line 29
    .line 30
    const/16 v0, 0x157

    .line 31
    .line 32
    const-string v1, "ContentCacheModule.java"

    .line 33
    .line 34
    const-string v2, "com/google/android/apps/inputmethod/libs/expression/contentcache/ContentCacheModule$2"

    .line 35
    .line 36
    const-string v3, "onSuccess"

    .line 37
    .line 38
    invoke-interface {p0, v2, v3, v0, v1}, Lxhd;->j(Ljava/lang/String;Ljava/lang/String;ILjava/lang/String;)Lxhu;

    .line 39
    .line 40
    .line 41
    move-result-object p0

    .line 42
    check-cast p0, Lxhd;

    .line 43
    .line 44
    iget-object v0, p1, Lgma;->c:Lwyz;

    .line 45
    .line 46
    iget v0, v0, Lwzu;->size:I

    .line 47
    .line 48
    iget-object p1, p1, Lgma;->b:Lwze;

    .line 49
    .line 50
    invoke-virtual {p1}, Lwze;->size()I

    .line 51
    .line 52
    .line 53
    move-result p1

    .line 54
    const-string v1, "Loaded %d keyword --> image mappings and %d keyword --> timestamp mappings"

    .line 55
    .line 56
    invoke-interface {p0, v1, v0, p1}, Lxhd;->z(Ljava/lang/String;II)V

    .line 57
    .line 58
    .line 59
    :cond_0
    return-void
.end method
