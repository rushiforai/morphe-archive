.class final Lnzc;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcdf;


# instance fields
.field final synthetic a:Lcda;

.field final synthetic b:Lacyx;

.field final synthetic c:Ladci;

.field final synthetic d:Lcda;

.field final synthetic e:Ladbr;

.field final synthetic f:Lacxw;

.field final synthetic g:Ladno;


# direct methods
.method public constructor <init>(Lcda;Lacyx;Ladci;Lcda;Ladbr;Ladno;Lacxw;)V
    .locals 0

    .line 1
    iput-object p1, p0, Lnzc;->a:Lcda;

    .line 2
    .line 3
    iput-object p2, p0, Lnzc;->b:Lacyx;

    .line 4
    .line 5
    iput-object p3, p0, Lnzc;->c:Ladci;

    .line 6
    .line 7
    iput-object p4, p0, Lnzc;->d:Lcda;

    .line 8
    .line 9
    iput-object p5, p0, Lnzc;->e:Ladbr;

    .line 10
    .line 11
    iput-object p6, p0, Lnzc;->g:Ladno;

    .line 12
    .line 13
    iput-object p7, p0, Lnzc;->f:Lacxw;

    .line 14
    .line 15
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 16
    .line 17
    .line 18
    return-void
.end method


# virtual methods
.method public final du(Lcdh;Lcda;)V
    .locals 3

    .line 1
    iget-object p1, p0, Lnzc;->a:Lcda;

    .line 2
    .line 3
    const/4 v0, 0x0

    .line 4
    if-ne p2, p1, :cond_0

    .line 5
    .line 6
    iget-object p1, p0, Lnzc;->b:Lacyx;

    .line 7
    .line 8
    iget-object p2, p0, Lnzc;->c:Ladci;

    .line 9
    .line 10
    iget-object v1, p0, Lnzc;->g:Ladno;

    .line 11
    .line 12
    iget-object p0, p0, Lnzc;->f:Lacxw;

    .line 13
    .line 14
    new-instance v2, Lnzb;

    .line 15
    .line 16
    invoke-direct {v2, v1, p0, v0}, Lnzb;-><init>(Ladno;Lacxw;Lacvx;)V

    .line 17
    .line 18
    .line 19
    const/4 p0, 0x3

    .line 20
    const/4 v1, 0x0

    .line 21
    invoke-static {p2, v0, v1, v2, p0}, Lacyz;->n(Ladci;Lacwc;ILacxw;I)Ladds;

    .line 22
    .line 23
    .line 24
    move-result-object p0

    .line 25
    iput-object p0, p1, Lacyx;->a:Ljava/lang/Object;

    .line 26
    .line 27
    goto :goto_0

    .line 28
    :cond_0
    iget-object p1, p0, Lnzc;->d:Lcda;

    .line 29
    .line 30
    if-ne p2, p1, :cond_2

    .line 31
    .line 32
    iget-object p1, p0, Lnzc;->b:Lacyx;

    .line 33
    .line 34
    iget-object v1, p1, Lacyx;->a:Ljava/lang/Object;

    .line 35
    .line 36
    check-cast v1, Ladds;

    .line 37
    .line 38
    if-eqz v1, :cond_1

    .line 39
    .line 40
    invoke-interface {v1, v0}, Ladds;->t(Ljava/util/concurrent/CancellationException;)V

    .line 41
    .line 42
    .line 43
    :cond_1
    iput-object v0, p1, Lacyx;->a:Ljava/lang/Object;

    .line 44
    .line 45
    :cond_2
    sget-object p1, Lcda;->ON_DESTROY:Lcda;

    .line 46
    .line 47
    if-ne p2, p1, :cond_3

    .line 48
    .line 49
    iget-object p0, p0, Lnzc;->e:Ladbr;

    .line 50
    .line 51
    sget-object p1, Lactx;->a:Lactx;

    .line 52
    .line 53
    invoke-interface {p0, p1}, Lacvx;->dp(Ljava/lang/Object;)V

    .line 54
    .line 55
    .line 56
    :cond_3
    :goto_0
    return-void
.end method
