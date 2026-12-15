.class public final synthetic Lvse;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lvsz;


# instance fields
.field public final synthetic a:Lvsi;

.field public final synthetic b:Labfv;


# direct methods
.method public synthetic constructor <init>(Lvsi;Labfv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lvse;->a:Lvsi;

    .line 5
    .line 6
    iput-object p2, p0, Lvse;->b:Labfv;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final a(Lni;)V
    .locals 3

    .line 1
    iget-object v0, p0, Lvse;->a:Lvsi;

    .line 2
    .line 3
    iput-object p1, v0, Lvsi;->n:Lni;

    .line 4
    .line 5
    invoke-virtual {v0}, Lvsi;->a()Lvqs;

    .line 6
    .line 7
    .line 8
    move-result-object v1

    .line 9
    if-eqz v1, :cond_0

    .line 10
    .line 11
    sget-object v2, Lswj;->a:Lacjv;

    .line 12
    .line 13
    invoke-static {v2, v1}, Lacjv;->m(Lacjv;Lvqs;)V

    .line 14
    .line 15
    .line 16
    :cond_0
    iget p1, p1, Lni;->b:I

    .line 17
    .line 18
    const/4 v1, 0x4

    .line 19
    if-ne p1, v1, :cond_1

    .line 20
    .line 21
    const/4 p0, 0x1

    .line 22
    invoke-virtual {v0, p0}, Lvsi;->f(Z)V

    .line 23
    .line 24
    .line 25
    goto :goto_0

    .line 26
    :cond_1
    iget-object p0, p0, Lvse;->b:Labfv;

    .line 27
    .line 28
    invoke-virtual {v0, p0}, Lvsi;->g(Labfv;)V

    .line 29
    .line 30
    .line 31
    :goto_0
    return-void
.end method
