.class final Lbvb;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field synthetic a:Ljava/lang/Object;

.field final synthetic b:Lbms;


# direct methods
.method public constructor <init>(Lbms;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lbvb;->b:Lbms;

    .line 2
    .line 3
    const/4 p1, 0x2

    .line 4
    invoke-direct {p0, p1, p2}, Lacws;-><init>(ILacvx;)V

    .line 5
    .line 6
    .line 7
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p2, Lacvx;

    .line 2
    .line 3
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 4
    .line 5
    .line 6
    move-result-object p0

    .line 7
    sget-object p1, Lactx;->a:Lactx;

    .line 8
    .line 9
    check-cast p0, Lbvb;

    .line 10
    .line 11
    invoke-virtual {p0, p1}, Lbvb;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 12
    .line 13
    .line 14
    move-result-object p0

    .line 15
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 1

    .line 1
    iget-object v0, p0, Lbvb;->a:Ljava/lang/Object;

    .line 2
    .line 3
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 4
    .line 5
    .line 6
    iget-object p0, p0, Lbvb;->b:Lbms;

    .line 7
    .line 8
    invoke-interface {p0, v0}, Lbms;->a(Ljava/lang/Object;)Ljava/lang/Object;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    const-string p1, "apply(...)"

    .line 13
    .line 14
    invoke-static {p0, p1}, Lacyo;->e(Ljava/lang/Object;Ljava/lang/String;)V

    .line 15
    .line 16
    .line 17
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance v0, Lbvb;

    .line 2
    .line 3
    iget-object p0, p0, Lbvb;->b:Lbms;

    .line 4
    .line 5
    invoke-direct {v0, p0, p2}, Lbvb;-><init>(Lbms;Lacvx;)V

    .line 6
    .line 7
    .line 8
    iput-object p1, v0, Lbvb;->a:Ljava/lang/Object;

    .line 9
    .line 10
    return-object v0
.end method
