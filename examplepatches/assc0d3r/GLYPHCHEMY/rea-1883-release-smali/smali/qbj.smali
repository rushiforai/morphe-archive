.class public final Lqbj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwsj;


# static fields
.field public static final a:Lxhg;

.field public static final b:Lomh;


# instance fields
.field public final c:Lwsj;

.field private final d:Lwsj;


# direct methods
.method static constructor <clinit>()V
    .locals 2

    .line 1
    const-string v0, "com/google/android/libraries/inputmethod/mdd/CronetWithOkhttpFallbackFileDownloaderSupplier"

    .line 2
    .line 3
    invoke-static {v0}, Lxhg;->i(Ljava/lang/String;)Lxhg;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    sput-object v0, Lqbj;->a:Lxhg;

    .line 8
    .line 9
    const-string v0, "enable_mdd_downloader2"

    .line 10
    .line 11
    const/4 v1, 0x0

    .line 12
    invoke-static {v0, v1}, Lomk;->a(Ljava/lang/String;Z)Lomh;

    .line 13
    .line 14
    .line 15
    move-result-object v0

    .line 16
    sput-object v0, Lqbj;->b:Lomh;

    .line 17
    .line 18
    return-void
.end method

.method public constructor <init>(Landroid/content/Context;Lycf;Lysr;Ludo;Lvon;)V
    .locals 7

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    new-instance v2, Lqbg;

    .line 5
    .line 6
    invoke-direct {v2, p1}, Lqbg;-><init>(Landroid/content/Context;)V

    .line 7
    .line 8
    .line 9
    new-instance v4, Lwrt;

    .line 10
    .line 11
    invoke-direct {v4, p4}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 12
    .line 13
    .line 14
    new-instance v0, Ltzs;

    .line 15
    .line 16
    const/4 v6, 0x0

    .line 17
    move-object v3, p1

    .line 18
    move-object v1, p2

    .line 19
    move-object v5, p3

    .line 20
    invoke-direct/range {v0 .. v6}, Ltzs;-><init>(Ljava/util/concurrent/Executor;Labso;Landroid/content/Context;Lwrk;Lysr;I)V

    .line 21
    .line 22
    .line 23
    move-object v2, v3

    .line 24
    move-object v4, v5

    .line 25
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 26
    .line 27
    .line 28
    move-result-object p1

    .line 29
    new-instance p2, Lwrt;

    .line 30
    .line 31
    invoke-direct {p2, p4}, Lwrt;-><init>(Ljava/lang/Object;)V

    .line 32
    .line 33
    .line 34
    sget-wide v5, Ltzu;->a:J

    .line 35
    .line 36
    new-instance p3, Ltzt;

    .line 37
    .line 38
    invoke-direct {p3, v1, v2, p2, v4}, Ltzt;-><init>(Ljava/util/concurrent/Executor;Landroid/content/Context;Lwrk;Lysr;)V

    .line 39
    .line 40
    .line 41
    invoke-static {p3}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 42
    .line 43
    .line 44
    move-result-object p2

    .line 45
    new-instance p3, Lnxt;

    .line 46
    .line 47
    const/4 v0, 0x3

    .line 48
    invoke-direct {p3, p1, p2, v0}, Lnxt;-><init>(Ljava/lang/Object;Ljava/lang/Object;I)V

    .line 49
    .line 50
    .line 51
    invoke-static {p3}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 52
    .line 53
    .line 54
    move-result-object p1

    .line 55
    iput-object p1, p0, Lqbj;->c:Lwsj;

    .line 56
    .line 57
    new-instance v0, Lqbh;

    .line 58
    .line 59
    move-object v5, p4

    .line 60
    move-object v6, p5

    .line 61
    move-object v3, v1

    .line 62
    move-object v1, p0

    .line 63
    invoke-direct/range {v0 .. v6}, Lqbh;-><init>(Lqbj;Landroid/content/Context;Lycf;Lysr;Ludo;Lvon;)V

    .line 64
    .line 65
    .line 66
    invoke-static {v0}, Lwcs;->bc(Lwsj;)Lwsj;

    .line 67
    .line 68
    .line 69
    move-result-object p0

    .line 70
    iput-object p0, v1, Lqbj;->d:Lwsj;

    .line 71
    .line 72
    return-void
.end method


# virtual methods
.method public final a()Ltzg;
    .locals 2

    .line 1
    iget-object v0, p0, Lqbj;->d:Lwsj;

    .line 2
    .line 3
    iget-object p0, p0, Lqbj;->c:Lwsj;

    .line 4
    .line 5
    if-nez v0, :cond_0

    .line 6
    .line 7
    invoke-interface {p0}, Lwsj;->get()Ljava/lang/Object;

    .line 8
    .line 9
    .line 10
    move-result-object p0

    .line 11
    check-cast p0, Ltzg;

    .line 12
    .line 13
    goto :goto_0

    .line 14
    :cond_0
    new-instance v1, Lqbi;

    .line 15
    .line 16
    invoke-direct {v1, p0, v0}, Lqbi;-><init>(Lwsj;Lwsj;)V

    .line 17
    .line 18
    .line 19
    move-object p0, v1

    .line 20
    :goto_0
    return-object p0
.end method

.method public final bridge synthetic get()Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-virtual {p0}, Lqbj;->a()Ltzg;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
