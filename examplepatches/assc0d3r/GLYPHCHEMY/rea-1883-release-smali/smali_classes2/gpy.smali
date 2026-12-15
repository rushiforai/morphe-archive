.class public final synthetic Lgpy;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Lgqk;

.field public final synthetic b:Ljava/util/function/Function;

.field public final synthetic c:Ljava/util/function/BiFunction;


# direct methods
.method public synthetic constructor <init>(Lgqk;Ljava/util/function/Function;Ljava/util/function/BiFunction;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lgpy;->a:Lgqk;

    .line 5
    .line 6
    iput-object p2, p0, Lgpy;->b:Ljava/util/function/Function;

    .line 7
    .line 8
    iput-object p3, p0, Lgpy;->c:Ljava/util/function/BiFunction;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 3

    .line 1
    check-cast p1, Landroid/view/View;

    .line 2
    .line 3
    sget v0, Lner;->y:I

    .line 4
    .line 5
    new-instance v0, Lneq;

    .line 6
    .line 7
    invoke-direct {v0}, Lneq;-><init>()V

    .line 8
    .line 9
    .line 10
    iput-object p1, v0, Lneq;->a:Landroid/view/View;

    .line 11
    .line 12
    new-instance v1, Lgaz;

    .line 13
    .line 14
    const/16 v2, 0xf

    .line 15
    .line 16
    invoke-direct {v1, v2}, Lgaz;-><init>(I)V

    .line 17
    .line 18
    .line 19
    iput-object v1, v0, Lneq;->c:Lwqz;

    .line 20
    .line 21
    new-instance v1, Lgpx;

    .line 22
    .line 23
    iget-object v2, p0, Lgpy;->b:Ljava/util/function/Function;

    .line 24
    .line 25
    invoke-direct {v1, v2, p1}, Lgpx;-><init>(Ljava/util/function/Function;Landroid/view/View;)V

    .line 26
    .line 27
    .line 28
    iput-object v1, v0, Lneq;->d:Ljava/util/function/BiConsumer;

    .line 29
    .line 30
    iget-object p1, p0, Lgpy;->c:Ljava/util/function/BiFunction;

    .line 31
    .line 32
    iput-object p1, v0, Lneq;->e:Ljava/util/function/BiFunction;

    .line 33
    .line 34
    iget-object p0, p0, Lgpy;->a:Lgqk;

    .line 35
    .line 36
    iget-object p0, p0, Lgqk;->v:Lnyp;

    .line 37
    .line 38
    iput-object p0, v0, Lneq;->g:Lnyp;

    .line 39
    .line 40
    invoke-virtual {v0}, Lneq;->a()Lner;

    .line 41
    .line 42
    .line 43
    move-result-object p0

    .line 44
    return-object p0
.end method
