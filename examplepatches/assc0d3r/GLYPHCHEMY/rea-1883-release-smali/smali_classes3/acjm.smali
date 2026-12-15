.class final Lacjm;
.super Laciq;
.source "PG"


# instance fields
.field final synthetic a:Lachd;

.field final synthetic b:Lacjn;


# direct methods
.method public constructor <init>(Lacjn;Lachd;)V
    .locals 0

    .line 1
    iput-object p2, p0, Lacjm;->a:Lachd;

    .line 2
    .line 3
    invoke-static {p1}, Lj$/util/Objects;->requireNonNull(Ljava/lang/Object;)Ljava/lang/Object;

    .line 4
    .line 5
    .line 6
    iput-object p1, p0, Lacjm;->b:Lacjn;

    .line 7
    .line 8
    invoke-direct {p0}, Laciq;-><init>()V

    .line 9
    .line 10
    .line 11
    return-void
.end method


# virtual methods
.method public final a(Lacdg;Lachc;Lacca;)V
    .locals 2

    .line 1
    iget-object v0, p0, Lacjm;->b:Lacjn;

    .line 2
    .line 3
    iget-object v0, v0, Lacjn;->b:Lacjo;

    .line 4
    .line 5
    iget-object v0, v0, Lacjo;->a:Lacgr;

    .line 6
    .line 7
    invoke-virtual {p1}, Lacdg;->g()Z

    .line 8
    .line 9
    .line 10
    move-result v1

    .line 11
    invoke-virtual {v0, v1}, Lacgr;->a(Z)V

    .line 12
    .line 13
    .line 14
    iget-object p0, p0, Lacjm;->a:Lachd;

    .line 15
    .line 16
    invoke-interface {p0, p1, p2, p3}, Lachd;->a(Lacdg;Lachc;Lacca;)V

    .line 17
    .line 18
    .line 19
    return-void
.end method

.method protected final b()Lachd;
    .locals 0

    .line 1
    iget-object p0, p0, Lacjm;->a:Lachd;

    .line 2
    .line 3
    return-object p0
.end method
