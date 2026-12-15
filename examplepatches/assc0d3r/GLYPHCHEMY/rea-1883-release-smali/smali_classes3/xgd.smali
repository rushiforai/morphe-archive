.class final Lxgd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lxgv;


# instance fields
.field final synthetic a:Lwqz;


# direct methods
.method public constructor <init>(Lwqz;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lxgd;->a:Lwqz;

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;Lxgu;)V
    .locals 1

    .line 1
    sget-object v0, Lxgo;->c:Lxgv;

    .line 2
    .line 3
    iget-object p0, p0, Lxgd;->a:Lwqz;

    .line 4
    .line 5
    invoke-interface {p0, p1}, Lwqz;->apply(Ljava/lang/Object;)Ljava/lang/Object;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    check-cast p0, Lxyw;

    .line 10
    .line 11
    invoke-interface {v0, p0, p2}, Lxgv;->a(Ljava/lang/Object;Lxgu;)V

    .line 12
    .line 13
    .line 14
    return-void
.end method
