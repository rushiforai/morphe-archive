.class public final Llce;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Llcs;

.field public final b:Llct;

.field public final c:Lyco;


# direct methods
.method public constructor <init>(Llcs;Llct;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Llce;->a:Llcs;

    .line 5
    .line 6
    iput-object p2, p0, Llce;->b:Llct;

    .line 7
    .line 8
    new-instance p1, Lyco;

    .line 9
    .line 10
    invoke-direct {p1}, Lyco;-><init>()V

    .line 11
    .line 12
    .line 13
    iput-object p1, p0, Llce;->c:Lyco;

    .line 14
    .line 15
    return-void
.end method

.method public static b(Lycb;Llxg;)V
    .locals 2

    .line 1
    invoke-static {p0}, Lybv;->v(Lycb;)Lybv;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    new-instance v0, Llcq;

    .line 6
    .line 7
    const/4 v1, 0x0

    .line 8
    invoke-direct {v0, p1, v1}, Llcq;-><init>(Llxg;I)V

    .line 9
    .line 10
    .line 11
    sget-object p1, Lyav;->a:Lyav;

    .line 12
    .line 13
    invoke-static {p0, v0, p1}, Lxku;->au(Lycb;Lybn;Ljava/util/concurrent/Executor;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method


# virtual methods
.method public final a(Landroid/os/Bundle;)V
    .locals 0

    .line 1
    iget-object p0, p0, Llce;->c:Lyco;

    .line 2
    .line 3
    invoke-static {p1}, Lkvl;->d(Landroid/os/Bundle;)Ljava/lang/Throwable;

    .line 4
    .line 5
    .line 6
    move-result-object p1

    .line 7
    invoke-virtual {p0, p1}, Lyco;->o(Ljava/lang/Throwable;)Z

    .line 8
    .line 9
    .line 10
    return-void
.end method
