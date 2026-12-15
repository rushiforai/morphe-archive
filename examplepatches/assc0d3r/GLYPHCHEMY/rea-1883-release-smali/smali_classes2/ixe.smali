.class public final Lixe;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lcdh;


# instance fields
.field private final synthetic $cid:I

.field public final a:Ljava/lang/Object;


# direct methods
.method public constructor <init>(I)V
    .locals 1

    .line 44
    iput p1, p0, Lixe;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Lcdc;

    invoke-direct {p1, p0}, Lcdc;-><init>(Lcdh;)V

    iput-object p1, p0, Lixe;->a:Ljava/lang/Object;

    sget-object p0, Lcdb;->e:Lcdb;

    move-object v0, p1

    check-cast v0, Lcdc;

    .line 45
    invoke-virtual {p1, p0}, Lcdc;->d(Lcdb;)V

    return-void
.end method

.method public constructor <init>(I[B)V
    .locals 0

    .line 46
    iput p1, p0, Lixe;->$cid:I

    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    new-instance p1, Lcdc;

    invoke-direct {p1, p0}, Lcdc;-><init>(Lcdh;)V

    iput-object p1, p0, Lixe;->a:Ljava/lang/Object;

    sget-object p0, Lcdb;->e:Lcdb;

    move-object p2, p1

    check-cast p2, Lcdc;

    .line 47
    invoke-virtual {p1, p0}, Lcdc;->d(Lcdb;)V

    return-void
.end method

.method public constructor <init>(Ladci;Ladil;I)V
    .locals 1

    .line 1
    iput p3, p0, Lixe;->$cid:I

    .line 2
    .line 3
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 4
    .line 5
    .line 6
    new-instance p3, Lqao;

    .line 7
    .line 8
    invoke-direct {p3}, Lqao;-><init>()V

    .line 9
    .line 10
    .line 11
    iput-object p3, p0, Lixe;->a:Ljava/lang/Object;

    .line 12
    .line 13
    move-object v0, p3

    .line 14
    check-cast v0, Lqao;

    .line 15
    .line 16
    invoke-virtual {p3}, Lqao;->a()V

    .line 17
    .line 18
    .line 19
    invoke-interface {p2}, Ladil;->b()Ladjb;

    .line 20
    .line 21
    .line 22
    move-result-object p2

    .line 23
    new-instance p3, Lbsx;

    .line 24
    .line 25
    const/4 v0, 0x6

    .line 26
    invoke-direct {p3, p2, v0}, Lbsx;-><init>(Ljava/lang/Object;I)V

    .line 27
    .line 28
    .line 29
    invoke-static {p3}, Ladhi;->a(Ladhd;)Ladhd;

    .line 30
    .line 31
    .line 32
    move-result-object p2

    .line 33
    new-instance p3, Lacs;

    .line 34
    .line 35
    const/16 v0, 0x9

    .line 36
    .line 37
    invoke-direct {p3, p0, v0}, Lacs;-><init>(Ljava/lang/Object;I)V

    .line 38
    .line 39
    .line 40
    invoke-static {p2, p1, p3}, Lpjh;->P(Ladhd;Ladci;Ladhe;)Ladds;

    .line 41
    .line 42
    .line 43
    return-void
.end method


# virtual methods
.method public final M()Lcdc;
    .locals 2

    .line 1
    iget v0, p0, Lixe;->$cid:I

    .line 2
    .line 3
    iget-object p0, p0, Lixe;->a:Ljava/lang/Object;

    .line 4
    .line 5
    if-eqz v0, :cond_0

    .line 6
    .line 7
    const/4 v1, 0x1

    .line 8
    if-eq v0, v1, :cond_0

    .line 9
    .line 10
    check-cast p0, Lqao;

    .line 11
    .line 12
    iget-object p0, p0, Lqao;->a:Lcdc;

    .line 13
    .line 14
    goto :goto_0

    .line 15
    :cond_0
    check-cast p0, Lcdc;

    .line 16
    .line 17
    :goto_0
    return-object p0
.end method
