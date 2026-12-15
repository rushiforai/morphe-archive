.class public final synthetic Lalj;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lasp;


# instance fields
.field public final synthetic a:Lalq;

.field public final synthetic b:Lals;


# direct methods
.method public synthetic constructor <init>(Lalq;Lals;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lalj;->a:Lalq;

    .line 5
    .line 6
    iput-object p2, p0, Lalj;->b:Lals;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lasu;)V
    .locals 1

    .line 1
    iget-object p1, p0, Lalj;->a:Lalq;

    .line 2
    .line 3
    invoke-virtual {p1}, Lans;->C()Laqf;

    .line 4
    .line 5
    .line 6
    move-result-object v0

    .line 7
    if-eqz v0, :cond_0

    .line 8
    .line 9
    iget-object p0, p0, Lalj;->b:Lals;

    .line 10
    .line 11
    invoke-virtual {p1}, Lalq;->i()V

    .line 12
    .line 13
    .line 14
    invoke-virtual {p0}, Lals;->d()V

    .line 15
    .line 16
    .line 17
    invoke-virtual {p1}, Lans;->F()Ljava/lang/String;

    .line 18
    .line 19
    .line 20
    iget-object p0, p1, Lans;->j:Latk;

    .line 21
    .line 22
    check-cast p0, Larm;

    .line 23
    .line 24
    iget-object v0, p1, Lans;->k:Lasz;

    .line 25
    .line 26
    invoke-static {v0}, Lbou;->m(Ljava/lang/Object;)V

    .line 27
    .line 28
    .line 29
    invoke-virtual {p1, p0, v0}, Lalq;->n(Larm;Lasz;)Lasn;

    .line 30
    .line 31
    .line 32
    move-result-object p0

    .line 33
    iput-object p0, p1, Lalq;->e:Lasn;

    .line 34
    .line 35
    iget-object p0, p1, Lalq;->e:Lasn;

    .line 36
    .line 37
    invoke-virtual {p0}, Lasn;->a()Lasu;

    .line 38
    .line 39
    .line 40
    move-result-object p0

    .line 41
    invoke-static {p0}, Laakf;->r(Ljava/lang/Object;)Ljava/util/List;

    .line 42
    .line 43
    .line 44
    move-result-object p0

    .line 45
    invoke-virtual {p1, p0}, Lans;->P(Ljava/util/List;)V

    .line 46
    .line 47
    .line 48
    invoke-virtual {p1}, Lans;->K()V

    .line 49
    .line 50
    .line 51
    :cond_0
    return-void
.end method
