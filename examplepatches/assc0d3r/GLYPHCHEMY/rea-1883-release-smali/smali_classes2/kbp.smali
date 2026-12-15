.class public final Lkbp;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqtc;


# instance fields
.field public final a:Landroid/content/Context;

.field public b:Lwyx;

.field public final c:Lqte;

.field public final d:Lqzm;


# direct methods
.method public constructor <init>(Landroid/content/Context;)V
    .locals 1

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    sget-object v0, Lxed;->a:Lwyx;

    .line 5
    .line 6
    iput-object v0, p0, Lkbp;->b:Lwyx;

    .line 7
    .line 8
    iput-object p1, p0, Lkbp;->a:Landroid/content/Context;

    .line 9
    .line 10
    invoke-static {p1}, Lqte;->e(Landroid/content/Context;)Lqte;

    .line 11
    .line 12
    .line 13
    move-result-object v0

    .line 14
    iput-object v0, p0, Lkbp;->c:Lqte;

    .line 15
    .line 16
    invoke-static {p1}, Lqzm;->I(Landroid/content/Context;)Lqzm;

    .line 17
    .line 18
    .line 19
    move-result-object p1

    .line 20
    iput-object p1, p0, Lkbp;->d:Lqzm;

    .line 21
    .line 22
    return-void
.end method


# virtual methods
.method public final a(Ljava/util/Map;)V
    .locals 2

    .line 1
    invoke-interface {p1}, Ljava/util/Map;->keySet()Ljava/util/Set;

    .line 2
    .line 3
    .line 4
    move-result-object p1

    .line 5
    new-instance v0, Lkak;

    .line 6
    .line 7
    const/4 v1, 0x2

    .line 8
    invoke-direct {v0, p0, v1}, Lkak;-><init>(Ljava/lang/Object;I)V

    .line 9
    .line 10
    .line 11
    invoke-static {p1, v0}, Lj$/lang/Iterable$-EL;->forEach(Ljava/lang/Iterable;Ljava/util/function/Consumer;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
