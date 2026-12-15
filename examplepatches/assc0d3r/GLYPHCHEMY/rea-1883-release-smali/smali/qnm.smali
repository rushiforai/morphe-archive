.class public final Lqnm;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lqno;


# instance fields
.field private final a:Lorm;

.field private final b:Lwsj;


# direct methods
.method public constructor <init>(Lorm;Lwsj;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lqnm;->a:Lorm;

    .line 5
    .line 6
    iput-object p2, p0, Lqnm;->b:Lwsj;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final c(Lqnu;)Lycb;
    .locals 1

    .line 1
    iget-object v0, p0, Lqnm;->a:Lorm;

    .line 2
    .line 3
    invoke-virtual {v0}, Lorm;->x()Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lqnm;->b:Lwsj;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lwrk;->c(Lwsj;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lqno;

    .line 14
    .line 15
    invoke-interface {p0, p1}, Lqno;->c(Lqnu;)Lycb;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method

.method public final d(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Lacbh;
    .locals 1

    .line 1
    iget-object v0, p0, Lqnm;->a:Lorm;

    .line 2
    .line 3
    invoke-virtual {v0}, Lorm;->x()Lwrk;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    iget-object p0, p0, Lqnm;->b:Lwsj;

    .line 8
    .line 9
    invoke-virtual {v0, p0}, Lwrk;->c(Lwsj;)Ljava/lang/Object;

    .line 10
    .line 11
    .line 12
    move-result-object p0

    .line 13
    check-cast p0, Lqno;

    .line 14
    .line 15
    invoke-interface {p0, p1, p2, p3}, Lqno;->d(Landroid/content/Context;Ljava/lang/String;Ljava/util/List;)Lacbh;

    .line 16
    .line 17
    .line 18
    move-result-object p0

    .line 19
    return-object p0
.end method
