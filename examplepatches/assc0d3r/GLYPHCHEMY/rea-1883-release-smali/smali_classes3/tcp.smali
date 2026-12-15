.class final Ltcp;
.super Lacws;
.source "PG"

# interfaces
.implements Lacxw;


# instance fields
.field final synthetic a:Ltcr;

.field final synthetic b:Ltbx;


# direct methods
.method public constructor <init>(Ltcr;Ltbx;Lacvx;)V
    .locals 0

    .line 1
    iput-object p1, p0, Ltcp;->a:Ltcr;

    .line 2
    .line 3
    iput-object p2, p0, Ltcp;->b:Ltbx;

    .line 4
    .line 5
    const/4 p1, 0x2

    .line 6
    invoke-direct {p0, p1, p3}, Lacws;-><init>(ILacvx;)V

    .line 7
    .line 8
    .line 9
    return-void
.end method


# virtual methods
.method public final bridge synthetic a(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    check-cast p1, Ladci;

    .line 2
    .line 3
    check-cast p2, Lacvx;

    .line 4
    .line 5
    invoke-virtual {p0, p1, p2}, Lacwm;->c(Ljava/lang/Object;Lacvx;)Lacvx;

    .line 6
    .line 7
    .line 8
    move-result-object p0

    .line 9
    sget-object p1, Lactx;->a:Lactx;

    .line 10
    .line 11
    check-cast p0, Ltcp;

    .line 12
    .line 13
    invoke-virtual {p0, p1}, Ltcp;->b(Ljava/lang/Object;)Ljava/lang/Object;

    .line 14
    .line 15
    .line 16
    move-result-object p0

    .line 17
    return-object p0
.end method

.method public final b(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 0

    .line 1
    invoke-static {p1}, Lacsp;->P(Ljava/lang/Object;)V

    .line 2
    .line 3
    .line 4
    iget-object p1, p0, Ltcp;->a:Ltcr;

    .line 5
    .line 6
    iget-object p0, p0, Ltcp;->b:Ltbx;

    .line 7
    .line 8
    invoke-virtual {p1, p0}, Ltcr;->d(Ltbx;)Lwyx;

    .line 9
    .line 10
    .line 11
    move-result-object p0

    .line 12
    return-object p0
.end method

.method public final c(Ljava/lang/Object;Lacvx;)Lacvx;
    .locals 1

    .line 1
    new-instance p1, Ltcp;

    .line 2
    .line 3
    iget-object v0, p0, Ltcp;->a:Ltcr;

    .line 4
    .line 5
    iget-object p0, p0, Ltcp;->b:Ltbx;

    .line 6
    .line 7
    invoke-direct {p1, v0, p0, p2}, Ltcp;-><init>(Ltcr;Ltbx;Lacvx;)V

    .line 8
    .line 9
    .line 10
    return-object p1
.end method
