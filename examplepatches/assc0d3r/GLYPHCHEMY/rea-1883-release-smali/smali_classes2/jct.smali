.class public final synthetic Ljct;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lwqz;


# instance fields
.field public final synthetic a:Ladci;

.field public final synthetic b:Ljdn;

.field public final synthetic c:Lpnq;

.field public final synthetic d:Ljava/util/function/Supplier;


# direct methods
.method public synthetic constructor <init>(Ladci;Ljdn;Lpnq;Ljava/util/function/Supplier;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Ljct;->a:Ladci;

    .line 5
    .line 6
    iput-object p2, p0, Ljct;->b:Ljdn;

    .line 7
    .line 8
    iput-object p3, p0, Ljct;->c:Lpnq;

    .line 9
    .line 10
    iput-object p4, p0, Ljct;->d:Ljava/util/function/Supplier;

    .line 11
    .line 12
    return-void
.end method


# virtual methods
.method public final apply(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 6

    .line 1
    move-object v1, p1

    .line 2
    check-cast v1, Landroid/view/View;

    .line 3
    .line 4
    const-string p1, "view"

    .line 5
    .line 6
    invoke-static {v1, p1}, Lacyo;->f(Ljava/lang/Object;Ljava/lang/String;)V

    .line 7
    .line 8
    .line 9
    new-instance v0, Ljdj;

    .line 10
    .line 11
    new-instance v4, Lirf;

    .line 12
    .line 13
    iget-object p1, p0, Ljct;->c:Lpnq;

    .line 14
    .line 15
    const/16 v2, 0x14

    .line 16
    .line 17
    invoke-direct {v4, p1, v2}, Lirf;-><init>(Ljava/lang/Object;I)V

    .line 18
    .line 19
    .line 20
    iget-object v2, p0, Ljct;->a:Ladci;

    .line 21
    .line 22
    iget-object v3, p0, Ljct;->b:Ljdn;

    .line 23
    .line 24
    iget-object v5, p0, Ljct;->d:Ljava/util/function/Supplier;

    .line 25
    .line 26
    invoke-direct/range {v0 .. v5}, Ljdj;-><init>(Landroid/view/View;Ladci;Ljdn;Ljava/util/function/Consumer;Ljava/util/function/Supplier;)V

    .line 27
    .line 28
    .line 29
    return-object v0
.end method
