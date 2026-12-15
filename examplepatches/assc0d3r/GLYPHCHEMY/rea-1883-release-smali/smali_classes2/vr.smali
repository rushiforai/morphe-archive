.class public final synthetic Lvr;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lasp;


# instance fields
.field public final synthetic a:Lvu;

.field public final synthetic b:Landroid/util/Size;

.field public final synthetic c:Lalf;


# direct methods
.method public synthetic constructor <init>(Lvu;Landroid/util/Size;Lalf;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvr;->a:Lvu;

    .line 5
    .line 6
    iput-object p2, p0, Lvr;->b:Landroid/util/Size;

    .line 7
    .line 8
    iput-object p3, p0, Lvr;->c:Lalf;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Lasu;)V
    .locals 1

    .line 1
    const-string v0, "<unused var>"

    .line 2
    .line 3
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 4
    .line 5
    .line 6
    iget-object p1, p0, Lvr;->a:Lvu;

    .line 7
    .line 8
    iget-object v0, p0, Lvr;->b:Landroid/util/Size;

    .line 9
    .line 10
    iget-object p0, p0, Lvr;->c:Lalf;

    .line 11
    .line 12
    invoke-virtual {p1, v0, p0}, Lvu;->g(Landroid/util/Size;Lalf;)Lasn;

    .line 13
    .line 14
    .line 15
    move-result-object p0

    .line 16
    invoke-virtual {p0}, Lasn;->a()Lasu;

    .line 17
    .line 18
    .line 19
    move-result-object p0

    .line 20
    invoke-static {p0}, Lzws;->aj(Ljava/lang/Object;)Ljava/util/List;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    invoke-virtual {p1, p0}, Lans;->P(Ljava/util/List;)V

    .line 25
    .line 26
    .line 27
    invoke-virtual {p1}, Lans;->K()V

    .line 28
    .line 29
    .line 30
    return-void
.end method
