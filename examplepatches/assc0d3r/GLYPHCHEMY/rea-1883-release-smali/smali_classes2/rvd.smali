.class public final synthetic Lrvd;
.super Ljava/lang/Object;
.source "PG"

# interfaces
.implements Ljava/util/function/Consumer;


# instance fields
.field public final synthetic a:Landroid/graphics/RectF;

.field public final synthetic b:F

.field public final synthetic c:Lrvh;


# direct methods
.method public synthetic constructor <init>(Landroid/graphics/RectF;FLrvh;)V
    .locals 0

    .line 1
    invoke-direct {p0}, Ljava/lang/Object;-><init>()V

    .line 2
    .line 3
    .line 4
    iput-object p1, p0, Lrvd;->a:Landroid/graphics/RectF;

    .line 5
    .line 6
    iput p2, p0, Lrvd;->b:F

    .line 7
    .line 8
    iput-object p3, p0, Lrvd;->c:Lrvh;

    .line 9
    .line 10
    return-void
.end method


# virtual methods
.method public final accept(Ljava/lang/Object;)V
    .locals 2

    .line 1
    check-cast p1, Landroid/graphics/Canvas;

    .line 2
    .line 3
    sget v0, Lrvi;->i:I

    .line 4
    .line 5
    iget-object v0, p0, Lrvd;->a:Landroid/graphics/RectF;

    .line 6
    .line 7
    iget v1, p0, Lrvd;->b:F

    .line 8
    .line 9
    iget-object p0, p0, Lrvd;->c:Lrvh;

    .line 10
    .line 11
    iget-object p0, p0, Lrvh;->c:Landroid/graphics/Paint;

    .line 12
    .line 13
    invoke-virtual {p1, v0, v1, v1, p0}, Landroid/graphics/Canvas;->drawRoundRect(Landroid/graphics/RectF;FFLandroid/graphics/Paint;)V

    .line 14
    .line 15
    .line 16
    return-void
.end method

.method public final synthetic andThen(Ljava/util/function/Consumer;)Ljava/util/function/Consumer;
    .locals 0

    .line 1
    invoke-static {p0, p1}, Lj$/util/function/Consumer$-CC;->$default$andThen(Ljava/util/function/Consumer;Ljava/util/function/Consumer;)Ljava/util/function/Consumer;

    .line 2
    .line 3
    .line 4
    move-result-object p0

    .line 5
    return-object p0
.end method
