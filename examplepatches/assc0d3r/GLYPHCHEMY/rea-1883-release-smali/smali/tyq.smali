.class public final Ltyq;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lybn;


# instance fields
.field final synthetic a:Z

.field final synthetic b:Ljava/lang/String;

.field final synthetic c:Ltyt;


# direct methods
.method public constructor <init>(Ltyt;ZLjava/lang/String;)V
    .locals 0

    .line 1
    iput-boolean p2, p0, Ltyq;->a:Z

    .line 2
    .line 3
    iput-object p3, p0, Ltyq;->b:Ljava/lang/String;

    .line 4
    .line 5
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    iput-object p1, p0, Ltyq;->c:Ltyt;

    .line 9
    .line 10
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 11
    .line 12
    .line 13
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Throwable;)V
    .locals 0

    .line 1
    iget-boolean p1, p0, Ltyq;->a:Z

    .line 2
    .line 3
    if-eqz p1, :cond_0

    .line 4
    .line 5
    iget-object p1, p0, Ltyq;->c:Ltyt;

    .line 6
    .line 7
    iget-object p0, p0, Ltyq;->b:Ljava/lang/String;

    .line 8
    .line 9
    iget-object p1, p1, Ltyt;->f:Lwrk;

    .line 10
    .line 11
    invoke-virtual {p1}, Lwrk;->b()Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p1

    .line 15
    check-cast p1, Ludo;

    .line 16
    .line 17
    invoke-virtual {p1, p0}, Ludo;->h(Ljava/lang/String;)V

    .line 18
    .line 19
    .line 20
    :cond_0
    return-void
.end method

.method public final bridge synthetic b(Ljava/lang/Object;)V
    .locals 0

    .line 1
    check-cast p1, Ltwi;

    .line 2
    .line 3
    return-void
.end method
