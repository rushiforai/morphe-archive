.class public final synthetic Liav;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Lacxs;


# instance fields
.field public final synthetic a:Lrco;

.field public final synthetic b:Liax;

.field public final synthetic c:Ljava/util/function/Function;


# direct methods
.method public synthetic constructor <init>(Lrco;Liax;Ljava/util/function/Function;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Liav;->a:Lrco;

    .line 5
    .line 6
    iput-object p2, p0, Liav;->b:Liax;

    .line 7
    .line 8
    iput-object p3, p0, Liav;->c:Ljava/util/function/Function;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final a(Ljava/lang/Object;)Ljava/lang/Object;
    .locals 2

    .line 1
    iget-object v0, p0, Liav;->a:Lrco;

    .line 2
    .line 3
    check-cast p1, Landroid/graphics/Bitmap;

    .line 4
    .line 5
    invoke-static {v0, p1}, Libz;->a(Lrco;Landroid/graphics/Bitmap;)Lrco;

    .line 6
    .line 7
    .line 8
    move-result-object p1

    .line 9
    iget-object v0, p0, Liav;->b:Liax;

    .line 10
    .line 11
    iget-object v1, v0, Liax;->e:Liby;

    .line 12
    .line 13
    iget-object v0, v0, Liax;->c:Landroid/content/Context;

    .line 14
    .line 15
    invoke-virtual {v1, v0, p1}, Liby;->e(Landroid/content/Context;Lrco;)V

    .line 16
    .line 17
    .line 18
    iget-object p0, p0, Liav;->c:Ljava/util/function/Function;

    .line 19
    .line 20
    invoke-static {p0, p1}, La$$ExternalSyntheticApiModelOutline1;->m(Ljava/util/function/Function;Ljava/lang/Object;)Ljava/lang/Object;

    .line 21
    .line 22
    .line 23
    move-result-object p0

    .line 24
    check-cast p0, Lycb;

    .line 25
    .line 26
    return-object p0
.end method
