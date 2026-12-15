.class public final synthetic Lcst;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Landroidx/window/reflection/Consumer2;


# instance fields
.field public final synthetic a:Lcsx;

.field public final synthetic b:Lcsv;


# direct methods
.method public synthetic constructor <init>(Lcsx;Lcsv;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lcst;->a:Lcsx;

    .line 5
    .line 6
    iput-object p2, p0, Lcst;->b:Lcsv;

    .line 7
    .line 8
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 1

    .line 1
    check-cast p1, Ljava/util/List;

    .line 2
    .line 3
    const-string v0, "splitInfoList"

    .line 4
    .line 5
    invoke-static {p1, v0}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 6
    .line 7
    .line 8
    iget-object v0, p0, Lcst;->b:Lcsv;

    .line 9
    .line 10
    iget-object v0, v0, Lcsv;->b:Ljava/lang/Object;

    .line 11
    .line 12
    check-cast v0, Lcse;

    .line 13
    .line 14
    invoke-virtual {v0, p1}, Lcse;->b(Ljava/util/List;)V

    .line 15
    .line 16
    .line 17
    iget-object p0, p0, Lcst;->a:Lcsx;

    .line 18
    .line 19
    invoke-interface {p0}, Lcsx;->b()V

    .line 20
    .line 21
    .line 22
    return-void
.end method
