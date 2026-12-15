.class public final Lqbs;
.super Ljava/lang/Object;
.source "PG"


# instance fields
.field public final a:Ljava/lang/String;

.field public final b:Lqbp;

.field public final c:Lqbp;

.field public final d:Ljava/util/function/Consumer;

.field public e:Lycb;

.field f:Lycb;

.field g:Lomf;

.field public final h:Lona;

.field public final i:Lwqz;

.field public final j:Lqbt;


# direct methods
.method public constructor <init>(Ljava/lang/String;Lona;Lqbp;Lqbp;Lqbt;Ljava/util/function/Consumer;Lwqz;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqbs;->a:Ljava/lang/String;

    .line 5
    .line 6
    iput-object p3, p0, Lqbs;->b:Lqbp;

    .line 7
    .line 8
    iput-object p4, p0, Lqbs;->c:Lqbp;

    .line 9
    .line 10
    iput-object p6, p0, Lqbs;->d:Ljava/util/function/Consumer;

    .line 11
    .line 12
    iput-object p2, p0, Lqbs;->h:Lona;

    .line 13
    .line 14
    iput-object p5, p0, Lqbs;->j:Lqbt;

    .line 15
    .line 16
    iput-object p7, p0, Lqbs;->i:Lwqz;

    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final a()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqbs;->f:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lqbs;->f:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method

.method final b()V
    .locals 2

    .line 1
    iget-object v0, p0, Lqbs;->e:Lycb;

    .line 2
    .line 3
    if-eqz v0, :cond_0

    .line 4
    .line 5
    const/4 v1, 0x0

    .line 6
    invoke-interface {v0, v1}, Lycb;->cancel(Z)Z

    .line 7
    .line 8
    .line 9
    const/4 v0, 0x0

    .line 10
    iput-object v0, p0, Lqbs;->e:Lycb;

    .line 11
    .line 12
    :cond_0
    return-void
.end method
